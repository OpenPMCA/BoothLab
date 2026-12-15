package org.openpmca.boothlab;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * A small web page on the camera's Wi-Fi that takes PNG frames from a phone or computer and puts
 * them in the frames folder. One connection at a time; only while the Wi-Fi screen is open.
 * Takes a form upload from a browser, or a raw PNG body with an X-Name header from a program.
 * No Android here.
 */
final class Inbox implements Runnable {
    static final int PORT = 8080, MAX_FRAME = 4 << 20, MAX_BODY = 9 << 20, MAX_HEAD = 16 << 10;
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1a, '\n'};

    interface Arrival { void arrived(String name); }

    private final File dir;
    private final Arrival arrival;
    private volatile ServerSocket server;
    private volatile boolean running;

    Inbox(File dir, Arrival arrival) { this.dir = dir; this.arrival = arrival; }

    /** listens on the port given, 0 for any; returns the port */
    int start(int port) throws IOException {
        server = new ServerSocket(port);
        server.setSoTimeout(1000);
        running = true;
        Thread t = new Thread(this, "inbox");
        t.setDaemon(true);
        t.start();
        return server.getLocalPort();
    }

    void stop() {
        running = false;
        try { if (server != null) server.close(); } catch (IOException ignored) {}
    }

    public void run() {
        while (running) {
            Socket s = null;
            try {
                s = server.accept();
                s.setSoTimeout(15000);
                serve(s.getInputStream(), s.getOutputStream());
            } catch (SocketTimeoutException idle) {
                // look at running again
            } catch (IOException e) {
                if (!running) return;
            } finally {
                try { if (s != null) s.close(); } catch (IOException ignored) {}
            }
        }
    }

    void serve(InputStream in, OutputStream out) throws IOException {
        byte[] head = readHead(in);
        if (head == null) return;
        String[] lines = new String(head, "ISO-8859-1").split("\r\n");
        String[] request = lines[0].split(" ");
        if (request.length < 2) { respond(out, 400, page("That did not look like a request.")); return; }
        String method = request[0], path = request[1];
        String type = header(lines, "content-type"), name = header(lines, "x-name");
        int length = parse(header(lines, "content-length"));
        if (method.equals("GET") && (path.equals("/") || path.startsWith("/?"))) { respond(out, 200, page(null)); return; }
        if (!method.equals("POST") || !path.equals("/upload")) { respond(out, 404, page("Nothing here.")); return; }
        if (length <= 0 || length > MAX_BODY) { respond(out, 413, page("Too big: frames up to 4 MB.")); return; }
        byte[] body = readBody(in, length);
        List<String> notes = new ArrayList<String>();
        if (type != null && type.toLowerCase(Locale.US).startsWith("image/png")) {
            notes.add(keep(name == null ? "frame.png" : name, body));
        } else {
            String boundary = boundary(type);
            if (boundary == null) { respond(out, 400, page("Send the frame as a form upload.")); return; }
            List<Object[]> parts = parts(body, boundary);
            for (Object[] p : parts) notes.add(keep((String) p[0], (byte[]) p[1]));
            if (parts.isEmpty()) notes.add("No file was chosen.");
        }
        StringBuilder msg = new StringBuilder();
        for (String n : notes) msg.append(n).append("<br>");
        respond(out, 200, page(msg.toString()));
    }

    /** checks a frame and writes it to the folder; returns what happened, for the page */
    String keep(String name, byte[] data) {
        String clean = safeName(name);
        if (data.length > MAX_FRAME) return clean + ": too big, frames up to 4 MB.";
        int[] size = pngSize(data);
        if (size == null) return clean + ": not a PNG.";
        boolean fits = false;
        for (Layout l : Layout.ALL) fits |= Layout.fits(l, size[0], size[1]);
        if (!fits) return clean + ": " + size[0] + "\u00d7" + size[1] + " fits no layout. Use 3:2 or 1:3.";
        if (!dir.isDirectory() && !dir.mkdirs()) return clean + ": the card is not writable.";
        File to = new File(dir, clean);
        for (int i = 2; to.exists(); i++) to = new File(dir, clean.substring(0, clean.length() - 4) + "-" + i + ".png");
        FileOutputStream f = null;
        try {
            f = new FileOutputStream(to);
            f.write(data);
        } catch (IOException e) {
            return clean + ": could not be written.";
        } finally {
            try { if (f != null) f.close(); } catch (IOException ignored) {}
        }
        if (arrival != null) arrival.arrived(to.getName());
        return to.getName() + ": added.";
    }

    /** letters, digits, dash and underscore, ending .png */
    static String safeName(String name) {
        String base = name == null ? "" : name.replace('\\', '/');
        base = base.substring(base.lastIndexOf('/') + 1);
        if (base.toLowerCase(Locale.US).endsWith(".png")) base = base.substring(0, base.length() - 4);
        StringBuilder b = new StringBuilder();
        for (char ch : base.toCharArray()) {
            if (b.length() >= 40) break;
            b.append(Character.isLetterOrDigit(ch) && ch < 128 || ch == '-' || ch == '_' ? ch : '-');
        }
        return (b.length() == 0 ? "frame" : b.toString()) + ".png";
    }

    /** a PNG's width and height from its header, or null when it is not a PNG */
    static int[] pngSize(byte[] d) {
        if (d.length < 24 || !Arrays.equals(Arrays.copyOf(d, 8), PNG)) return null;
        if (d[12] != 'I' || d[13] != 'H' || d[14] != 'D' || d[15] != 'R') return null;
        return new int[]{int32(d, 16), int32(d, 20)};
    }

    private static int int32(byte[] d, int at) {
        return (d[at] & 0xff) << 24 | (d[at + 1] & 0xff) << 16 | (d[at + 2] & 0xff) << 8 | (d[at + 3] & 0xff);
    }

    static String boundary(String type) {
        if (type == null) return null;
        int at = type.indexOf("boundary=");
        if (at < 0) return null;
        String b = type.substring(at + 9).trim();
        if (b.startsWith("\"") && b.endsWith("\"") && b.length() > 1) b = b.substring(1, b.length() - 1);
        int semi = b.indexOf(';');
        return semi >= 0 ? b.substring(0, semi) : b;
    }

    /** each file in a multipart body, as {file name, bytes} */
    static List<Object[]> parts(byte[] body, String boundary) throws IOException {
        List<Object[]> out = new ArrayList<Object[]>();
        byte[] mark = ("--" + boundary).getBytes("ISO-8859-1");
        int at = find(body, mark, 0);
        while (at >= 0) {
            int start = at + mark.length;
            if (start + 1 < body.length && body[start] == '-' && body[start + 1] == '-') break;
            int headEnd = find(body, "\r\n\r\n".getBytes("ISO-8859-1"), start);
            if (headEnd < 0) break;
            String head = new String(body, start, headEnd - start, "ISO-8859-1");
            int next = find(body, ("\r\n--" + boundary).getBytes("ISO-8859-1"), headEnd + 4);
            if (next < 0) break;
            String file = disposition(head, "filename");
            if (file != null && file.length() > 0) out.add(new Object[]{file, Arrays.copyOfRange(body, headEnd + 4, next)});
            at = next + 2;
        }
        return out;
    }

    private static String disposition(String head, String key) {
        int at = head.indexOf(key + "=\"");
        if (at < 0) return null;
        int end = head.indexOf('"', at + key.length() + 2);
        return end < 0 ? null : head.substring(at + key.length() + 2, end);
    }

    static int find(byte[] hay, byte[] needle, int from) {
        outer:
        for (int i = Math.max(0, from); i <= hay.length - needle.length; i++) {
            for (int j = 0; j < needle.length; j++) if (hay[i + j] != needle[j]) continue outer;
            return i;
        }
        return -1;
    }

    private static byte[] readHead(InputStream in) throws IOException {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        int matched = 0, ch;
        while ((ch = in.read()) >= 0) {
            b.write(ch);
            matched = (ch == '\r' && (matched == 0 || matched == 2)) || (ch == '\n' && (matched == 1 || matched == 3)) ? matched + 1 : 0;
            if (matched == 4) return b.toByteArray();
            if (b.size() > MAX_HEAD) return null;
        }
        return null;
    }

    private static byte[] readBody(InputStream in, int length) throws IOException {
        byte[] body = new byte[length];
        int got = 0;
        while (got < length) {
            int n = in.read(body, got, length - got);
            if (n < 0) throw new IOException("short body");
            got += n;
        }
        return body;
    }

    private static String header(String[] lines, String name) {
        for (int i = 1; i < lines.length; i++) {
            int colon = lines[i].indexOf(':');
            if (colon > 0 && lines[i].substring(0, colon).trim().equalsIgnoreCase(name)) return lines[i].substring(colon + 1).trim();
        }
        return null;
    }

    private static int parse(String s) {
        try { return s == null ? -1 : Integer.parseInt(s.trim()); } catch (NumberFormatException e) { return -1; }
    }

    private static void respond(OutputStream out, int code, String html) throws IOException {
        byte[] body = html.getBytes("UTF-8");
        String status = code == 200 ? "OK" : code == 404 ? "Not Found" : code == 413 ? "Too Large" : "Bad Request";
        out.write(("HTTP/1.0 " + code + " " + status + "\r\nContent-Type: text/html; charset=utf-8\r\nContent-Length: "
                + body.length + "\r\nConnection: close\r\n\r\n").getBytes("ISO-8859-1"));
        out.write(body);
        out.flush();
    }

    private String page(String note) {
        StringBuilder frames = new StringBuilder();
        String[] names = dir.list();
        if (names != null) {
            Arrays.sort(names);
            for (String n : names) if (n.toLowerCase(Locale.US).endsWith(".png")) frames.append("<li>").append(n).append("</li>");
        }
        return "<!doctype html><html><head><meta charset=utf-8><meta name=viewport content='width=device-width,initial-scale=1'>"
                + "<title>BoothLab frames</title><style>"
                + "body{font:16px system-ui,sans-serif;background:#fff4f8;color:#3a2340;margin:0;padding:32px 20px;}"
                + "main{max-width:520px;margin:auto;background:#fff;border-radius:24px;padding:28px;box-shadow:0 10px 30px #ff5c8a22}"
                + "h1{margin:0 0 4px;font-size:26px}p{color:#8a6f8f}"
                + "input[type=file]{width:100%;padding:18px;border:2px dashed #ff9cbc;border-radius:16px;background:#fff8fb;box-sizing:border-box}"
                + "button{margin-top:16px;width:100%;padding:14px;border:0;border-radius:14px;background:#ff5c8a;color:#fff;font-size:17px;font-weight:700}"
                + ".note{background:#eafff3;border-radius:12px;padding:12px;margin:16px 0}ul{padding-left:20px;color:#6a5470}"
                + "</style></head><body><main><h1>BoothLab frames</h1>"
                + "<p>PNG with see-through holes, the size of a layout: 1500\u00d71000 Single or Grid, 1050\u00d71250 Polaroid, "
                + "1000\u00d71500 Duo, 500\u00d71500 Strip, 600\u00d71500 Trio, 1500\u00d7900 Six.</p>"
                + (note == null ? "" : "<div class=note>" + note + "</div>")
                + "<form method=post action=/upload enctype=multipart/form-data>"
                + "<input type=file name=frame accept='image/png' multiple><button>Send to camera</button></form>"
                + (frames.length() == 0 ? "" : "<h3>On the card</h3><ul>" + frames + "</ul>")
                + "</main></body></html>";
    }
}
