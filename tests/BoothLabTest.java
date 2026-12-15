package org.openpmca.boothlab;

import android.graphics.Canvas;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.file.Files;
import java.util.List;

/** Host checks, no test library: run with test.sh. */
public class BoothLabTest {
    private static int checks;

    private static void check(boolean ok, String what) {
        checks++;
        if (!ok) throw new AssertionError(what);
    }

    public static void main(String[] args) throws Exception {
        layouts();
        designs();
        inbox();
        screens();
        System.out.println("OK " + checks + " checks");
    }

    private static void layouts() {
        for (Layout l : Layout.ALL) {
            check(l.shots() >= 1, l.id + " has photos");
            for (int i = 0; i < l.holes.length; i++) {
                float[] h = l.holes[i];
                check(h[0] >= 0 && h[1] >= 0 && h[2] <= l.w && h[3] <= l.h, l.id + " hole inside the print");
                float shape = (h[2] - h[0]) / (h[3] - h[1]);
                check(Math.abs(shape - 1.5f) < 0.01f || (l.id.equals("polaroid") && shape == 1), l.id + " holes are 3:2 like the photos");
                check(h[3] <= l.caption[1] + 0.5f, l.id + " caption below the photos");
                for (int j = 0; j < i; j++) {
                    float[] o = l.holes[j];
                    check(h[0] >= o[2] || h[2] <= o[0] || h[1] >= o[3] || h[3] <= o[1], l.id + " holes do not overlap");
                }
            }
        }
        Layout single = Layout.ALL[Layout.indexOf("single")], strip = Layout.ALL[Layout.indexOf("strip")], grid = Layout.ALL[Layout.indexOf("grid")];
        check(Layout.fits(single, 1500, 1000) && Layout.fits(single, 3000, 2000) && Layout.fits(grid, 1500, 1000), "3:2 fits single and grid");
        check(Layout.fits(strip, 500, 1500) && !Layout.fits(strip, 1500, 1000), "1:3 fits the strip only");
        check(!Layout.fits(single, 1000, 1000) && !Layout.fits(single, 0, 0), "square fits nothing");
        for (Layout a : Layout.ALL)
            for (Layout o : Layout.ALL)
                if (a != o && !(a.aspect() == 1.5f && o.aspect() == 1.5f)) check(!Layout.fits(o, a.w, a.h), a.id + " frames fit " + o.id);
    }

    private static void designs() {
        Design d = new Design(1);
        d.theme = 4;
        d.caption = 2;
        Design.Placed p = d.add(Sticker.KUMA);
        p.x = 0.25f; p.y = 0.75f; p.size = 0.2f; p.angle = 30; p.colour = 3;
        d.add(Sticker.HEART);
        Design back = Design.load(d.save());
        check(back != null && back.save().equals(d.save()), "saved and loaded");
        check(back.layout == 1 && back.theme == 4 && back.stickers.size() == 2, "fields kept");
        check(Design.load("nonsense") == null && Design.load("") == null, "bad saves are dropped");
        check(Design.load("strip classic 0 99,0,0.5,0.5,0.1,0").stickers.isEmpty(), "unknown stickers are skipped");
        check(Design.load("strip classic 0 1,0,7,-3,9,0").stickers.get(0).x == 1, "positions clamped");
        for (int i = 0; i < 20; i++) d.add(Sticker.STAR);
        check(d.stickers.size() == Design.MAX_STICKERS, "16 stickers at most");
        check(new Design(0).captionText("1 Jan 2027").equals("1 Jan 2027"), "date caption by default");
        Design none = new Design(0);
        none.caption = Design.NONE;
        check(none.captionText("x").isEmpty(), "no caption");
        check(Theme.indexOf("bubblegum") == Theme.indexOf("strawberry") && Theme.indexOf("starry") >= 0, "0.1.0 frames still load");
        check(Theme.indexOf("nope") == -1, "unknown themes");
        for (Layout l : Layout.ALL) {
            float[] s = Theme.seats(l);
            check(s[0] - s[3] / 2 >= -1 && s[1] + s[3] / 2 <= l.w + 1 && s[2] + s[3] * 0.5f <= l.h + 1, l.id + " characters sit on the print");
        }
    }

    private static byte[] png(int w, int h) {
        byte[] d = new byte[40];
        byte[] sig = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1a, '\n', 0, 0, 0, 13, 'I', 'H', 'D', 'R'};
        System.arraycopy(sig, 0, d, 0, sig.length);
        d[16] = (byte) (w >> 24); d[17] = (byte) (w >> 16); d[18] = (byte) (w >> 8); d[19] = (byte) w;
        d[20] = (byte) (h >> 24); d[21] = (byte) (h >> 16); d[22] = (byte) (h >> 8); d[23] = (byte) h;
        return d;
    }

    private static String send(int port, String head, byte[] body) throws Exception {
        Socket s = new Socket("127.0.0.1", port);
        OutputStream out = s.getOutputStream();
        out.write(head.getBytes("ISO-8859-1"));
        if (body != null) out.write(body);
        out.flush();
        InputStream in = s.getInputStream();
        ByteArrayOutputStream got = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        for (int n; (n = in.read(buf)) > 0; ) got.write(buf, 0, n);
        s.close();
        return got.toString("UTF-8");
    }

    private static void inbox() throws Exception {
        check(Inbox.safeName("../../etc/pass wd.PNG").equals("pass-wd.png"), "no paths, no spaces");
        check(Inbox.safeName("C:\\\\frames\\\\Hearts.png").equals("Hearts.png"), "windows paths");
        check(Inbox.safeName("").equals("frame.png") && Inbox.safeName(null).equals("frame.png"), "empty names");
        int[] size = Inbox.pngSize(png(1500, 1000));
        check(size != null && size[0] == 1500 && size[1] == 1000, "png size");
        check(Inbox.pngSize("GIF89a............................".getBytes("ISO-8859-1")) == null, "not a png");
        check("abc".equals(Inbox.boundary("multipart/form-data; boundary=abc")), "boundary");
        check("a b".equals(Inbox.boundary("multipart/form-data; boundary=\"a b\"")), "quoted boundary");

        File dir = Files.createTempDirectory("inbox").toFile();
        final int[] arrived = {0};
        Inbox inbox = new Inbox(new File(dir, "FRAMES"), new Inbox.Arrival() { public void arrived(String name) { arrived[0]++; } });
        int port = inbox.start(0);
        try {
            check(send(port, "GET / HTTP/1.1\r\nHost: x\r\n\r\n", null).startsWith("HTTP/1.0 200"), "page");
            check(send(port, "GET /secret HTTP/1.1\r\n\r\n", null).startsWith("HTTP/1.0 404"), "nothing else");

            ByteArrayOutputStream body = new ByteArrayOutputStream();
            String b = "XyZ";
            body.write(("--" + b + "\r\nContent-Disposition: form-data; name=\"frame\"; filename=\"hearts.png\"\r\nContent-Type: image/png\r\n\r\n").getBytes("ISO-8859-1"));
            body.write(png(1500, 1000));
            body.write(("\r\n--" + b + "\r\nContent-Disposition: form-data; name=\"frame\"; filename=\"square.png\"\r\n\r\n").getBytes("ISO-8859-1"));
            body.write(png(800, 800));
            body.write(("\r\n--" + b + "\r\nContent-Disposition: form-data; name=\"frame\"; filename=\"x.png\"\r\n\r\n").getBytes("ISO-8859-1"));
            body.write("not a png at all".getBytes("ISO-8859-1"));
            body.write(("\r\n--" + b + "--\r\n").getBytes("ISO-8859-1"));
            byte[] bytes = body.toByteArray();
            List<Object[]> parts = Inbox.parts(bytes, b);
            check(parts.size() == 3 && "hearts.png".equals(parts.get(0)[0]) && ((byte[]) parts.get(0)[1]).length == 40, "parts");
            String reply = send(port, "POST /upload HTTP/1.1\r\nContent-Type: multipart/form-data; boundary=" + b
                    + "\r\nContent-Length: " + bytes.length + "\r\n\r\n", bytes);
            check(reply.contains("hearts.png: added"), "frame kept");
            check(reply.contains("fits no layout"), "wrong shape refused");
            check(reply.contains("not a PNG"), "not a png refused");
            check(new File(dir, "FRAMES/hearts.png").length() == 40, "written to the folder");

            byte[] strip = png(500, 1500);
            reply = send(port, "POST /upload HTTP/1.1\r\nContent-Type: image/png\r\nX-Name: hearts.png\r\nContent-Length: "
                    + strip.length + "\r\n\r\n", strip);
            check(reply.contains("hearts-2.png: added"), "raw upload, never overwrites");
            check(arrived[0] == 2, "two arrivals reported");
            check(send(port, "POST /upload HTTP/1.1\r\nContent-Length: 999999999\r\n\r\n", null).startsWith("HTTP/1.0 413"), "too big");
        } finally {
            inbox.stop();
        }
    }

    private static int order(int sticker) {
        for (int i = 0; i < Sticker.ORDER.length; i++) if (Sticker.ORDER[i] == sticker) return i;
        throw new AssertionError("not listed " + sticker);
    }

    private static void themes() {
        Graphics2D g = new BufferedImage(200, 200, BufferedImage.TYPE_INT_RGB).createGraphics();
        Canvas c = new Canvas(g);
        java.util.Set<String> ids = new java.util.HashSet<String>();
        int listed = 0;
        for (int k = 0; k < Theme.COLLECTIONS.length; k++) {
            check(Theme.in(k).length >= 4, Theme.COLLECTIONS[k] + " has frames");
            listed += Theme.in(k).length;
        }
        check(listed == Theme.ALL.length, "every frame is in a collection");
        for (Theme t : Theme.ALL) {
            check(ids.add(t.id), "duplicate " + t.id);
            for (float[] s : t.clusters) check(s[1] >= 0 && s[1] < Sticker.NAMES.length && s[2] < Sticker.COLOURS.length, t.id + " sticker");
            if (t.seat != null) check(t.seat[0] < Sticker.STRAWBERRY, t.id + " a character sits first");
            for (Layout l : Layout.ALL) {
                c.save();
                c.scale(0.1f, 0.1f);
                new Painter().paint(c, l, t, null, null, null, "1 Jan 2027", -1);
                c.restore();
            }
        }
        java.util.Set<Integer> order = new java.util.HashSet<Integer>();
        for (int i : Sticker.ORDER) order.add(i);
        check(order.size() == Sticker.NAMES.length && Sticker.ORDER.length == Sticker.NAMES.length, "the decorator lists every sticker once");
        check(Sticker.FIRST.length == Sticker.NAMES.length, "every sticker has a first colour");
        g.dispose();
    }

    private static void screens() {
        themes();
        Graphics2D g = new BufferedImage(854, Booth.H, BufferedImage.TYPE_INT_RGB).createGraphics();
        Canvas c = new Canvas(g);
        Booth b = new Booth();
        b.date = "1 Jan 2027";
        long t = 1000;
        check(b.collection == Theme.CUTE && b.items().size() == Theme.in(Theme.CUTE).length, "starts on the cute frames");
        b.up(t);
        check(b.focus == Booth.TABS_ROW, "up: the collections");
        b.right(t);
        check(b.collection == Theme.COOL && Theme.ALL[b.focused().index].collection == Theme.COOL, "right: the next collection");
        b.left(t); b.left(t);
        check(b.collection == Booth.MINE, "collections wrap round to mine");
        java.util.List<Booth.Item> mine = b.items();
        check(mine.get(0).kind == Booth.MAKE && mine.get(mine.size() - 1).kind == Booth.PRINTS_TILE, "mine: make first, prints last");
        b.right(t);
        b.down(t); b.down(t); b.down(t);
        check(b.focus == Booth.LAYOUTS_ROW, "down twice: the layouts");
        for (int i = 0; i < Layout.ALL.length; i++) b.right(t);
        check(b.layout == 0, "layouts wrap");
        b.left(t);
        check(b.layout == Layout.ALL.length - 1, "left from the first");
        b.right(t);
        b.enter(t);
        check(b.focus == Booth.FRAMES_ROW && b.screen == Booth.HOME, "centre goes back to the frames");
        for (int i = 0; i < 10; i++) { b.right(t); for (int k = 0; k < 4; k++) b.draw(c, t += 16); }
        check(b.selected == b.items().size() - 1, "the frames stop at the last");
        b.collection(Theme.CLASSIC);
        b.collection(Theme.CUTE);
        check(b.selected == b.items().size() - 1, "a collection remembers its frame");
        for (int k = 0; k <= Booth.MINE; k++) {
            b.collection(k);
            for (int l = 0; l < Layout.ALL.length; l++) {
                b.layout = l;
                for (int f = 0; f < 3; f++) b.draw(c, t += 40);
            }
        }
        b.collection(Theme.CUTE);
        b.layout = 0;
        b.selected = 0;
        b.enter(t);
        check(b.screen == Booth.SHOOT && !b.wantShutter, "a frame starts shooting");
        t += 5000;
        b.tick(t);
        check(b.wantShutter, "the countdown asks for the shutter");
        b.wantShutter = false;
        b.shot(t);
        check(b.screen == Booth.DEVELOP, "one photo for a single print");
        for (int k = 0; k < 20; k++) b.draw(c, t += 16);
        b.back(t);
        b.layout = Layout.indexOf("six");
        b.enter(t);
        for (int i = 0; i < 6; i++) {
            check(b.screen == Booth.SHOOT, "shooting photo " + i);
            t += 6000;
            b.tick(t);
            for (int k = 0; k < 5; k++) b.draw(c, t += 16);
            b.shot(t);
        }
        check(b.screen == Booth.DEVELOP, "six photos for six");
        b.back(t);
        b.layout = Layout.indexOf("strip");
        b.collection(Booth.MINE);
        b.selected = 0;
        b.enter(t);
        check(b.screen == Booth.DECORATE && b.editing.layout == Layout.indexOf("strip"), "make your own on the strip");
        b.tab = 1; b.row = order(Sticker.STAR); b.enter(t);
        check(b.placing != null && b.placing.type == Sticker.STAR, "a sticker to place");
        float x = b.placing.x;
        b.right(t);
        check(b.placing.x > x, "arrows move it");
        float size = b.placing.size;
        b.dial(1, false, t);
        check(b.placing.size > size, "a dial grows it");
        b.dial(1, true, t);
        check(b.placing.angle == 15, "the other turns it");
        b.enter(t);
        check(b.placing.colour != Sticker.FIRST[Sticker.STAR], "centre recolours it");
        for (int k = 0; k < 10; k++) b.draw(c, t += 16);
        b.back(t);
        check(b.placing == null && b.screen == Booth.DECORATE, "menu puts it down");
        b.tab = 1; b.row = 0; b.enter(t);
        check(b.placing != null, "move placed picks it up again");
        b.delete(t);
        check(b.editing.stickers.isEmpty(), "delete removes it");
        b.tab = 1; b.row = order(Sticker.PUMPKIN); b.enter(t); b.back(t);
        check(b.editing.stickers.get(0).type == Sticker.PUMPKIN, "the list maps to the sticker");
        for (int k = 0; k < 10; k++) b.draw(c, t += 16);
        b.tab = 3; b.row = 0; b.enter(t);
        check(b.screen == Booth.HOME && b.designs.size() == 1 && b.designsChanged, "saved to the shelf");
        check(b.collection == Booth.MINE && b.focused().kind == Booth.DESIGN, "and chosen, in mine");
        b.enter(t);
        check(b.sheet && b.sheetRows().length == 3, "my frames get shoot, edit, delete");
        b.down(t); b.enter(t);
        check(b.screen == Booth.DECORATE && b.editingIndex == 0, "edit");
        b.back(t);
        b.selected = 1;
        b.enter(t); b.down(t); b.down(t); b.enter(t);
        check(b.designs.isEmpty(), "delete");
        b.pictures.add("hearts.png");
        b.selected = 1;
        check(b.focused().kind == Booth.PICTURE, "card frames in mine");
        b.enter(t); b.down(t); b.enter(t);
        check("hearts.png".equals(b.deletePicture) && b.pictures.isEmpty(), "card frames can be deleted");
        b.selected = b.items().size() - 2;
        b.enter(t);
        check(b.screen == Booth.WIFI, "wifi screen");
        b.frameArrived("stars.png", t);
        check(b.arrived == 1 && b.pictures.contains("stars.png"), "arrivals go on the shelf");
        for (int k = 0; k < 10; k++) b.draw(c, t += 16);
        check(b.back(t) && b.screen == Booth.HOME && !b.back(t), "back home, then out");
        g.dispose();
    }
}
