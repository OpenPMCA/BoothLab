package org.openpmca.boothlab;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.SystemClock;
import android.util.Log;
import android.view.KeyEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.widget.FrameLayout;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Connects the keys, the camera, the card and Wi-Fi to {@link Booth}. The card holds BOOTHLAB/FRAMES
 * (PNG frames), BOOTHLAB/PRINTS (the finished prints) and BOOTHLAB/TEMPLATES (blank frames to draw on).
 */
public class MainActivity extends Activity implements SurfaceHolder.Callback, Booth.Card {
    private static final String TAG = "BoothLab";
    private static final int DRAIN_MS = 2000, FIND_MS = 600, FIND_TRIES = 16, STUCK_MS = 8000, WIFI_MS = 1000;

    private final Booth booth = new Booth();
    private final Handler main = new Handler();
    private Handler worker;
    private Sony sony;
    private View view;
    private SurfaceView live;
    private boolean surfaceReady, resumed;
    private float aspect;
    private int screen = Booth.HOME, layout = -1;
    private long exposingSince;

    private File root, frames, printsDir, templates;
    /** JPEGs on the card before the session started */
    private Set<String> before = new HashSet<String>();
    /** each PNG frame's width and height */
    private final Map<String, int[]> sizes = new HashMap<String, int[]>();

    private WifiManager wifi;
    private boolean wifiWas;
    private Inbox inbox;
    private long wifiSince;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        sony = new Sony(getPreferences(MODE_PRIVATE));
        root = new File(Environment.getExternalStorageDirectory(), "BOOTHLAB");
        frames = new File(root, "FRAMES");
        printsDir = new File(root, "PRINTS");
        templates = new File(root, "TEMPLATES");
        booth.card = this;
        booth.date = new SimpleDateFormat("d MMM yyyy", Locale.US).format(new Date());
        for (String line : getPreferences(MODE_PRIVATE).getString("designs", "").split("\n")) {
            Design d = Design.load(line);
            if (d != null) booth.designs.add(d);
        }
        HandlerThread thread = new HandlerThread("card");
        thread.start();
        worker = new Handler(thread.getLooper());
        worker.post(new Runnable() { public void run() { prepareCard(); } });

        FrameLayout layoutRoot = new FrameLayout(this);
        live = new SurfaceView(this);
        live.getHolder().setType(SurfaceHolder.SURFACE_TYPE_PUSH_BUFFERS);
        live.getHolder().addCallback(this);
        layoutRoot.addView(live);
        view = new BoothView(this);
        layoutRoot.addView(view);
        setContentView(layoutRoot);
    }

    @Override
    protected void onResume() {
        super.onResume();
        resumed = true;
        aspect = Sony.displayAspect();
        Sony.announce(this, getClass());
        if (cameraScreen(booth.screen)) openCamera();
        if (booth.screen == Booth.WIFI) wifiOn();
        view.invalidate();
    }

    @Override
    protected void onPause() {
        resumed = false;
        main.removeCallbacksAndMessages(null);
        long drain = DRAIN_MS - (SystemClock.uptimeMillis() - exposingSince);
        if (exposingSince != 0 && drain > 0) SystemClock.sleep(drain);   // releasing while writing hangs the camera
        sony.close();
        wifiOff();
        saveDesigns();
        if (booth.screen == Booth.SHOOT) { booth.back(SystemClock.uptimeMillis()); screen = booth.screen; }
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        worker.getLooper().quit();
        super.onDestroy();
    }

    private static boolean cameraScreen(int s) { return s == Booth.HOME || s == Booth.DECORATE || s == Booth.SHOOT; }

    // ------------------------------------------------------------------ camera

    private void openCamera() {
        if (sony.isOpen()) return;
        try {
            sony.open();
            sony.listen("ShutterListener", new Sony.Heard() {
                public void heard(String m, Object[] a) {
                    final boolean ok = (Integer) a[0] == 0;
                    main.post(new Runnable() { public void run() { shutter(ok); } });
                }
            });
            booth.error = null;
            startPreview();
        } catch (Throwable t) {
            Log.e(TAG, "camera did not open", t);
            booth.error = "Camera unavailable";
        }
    }

    private void closeCamera() {
        long drain = DRAIN_MS - (SystemClock.uptimeMillis() - exposingSince);
        if (exposingSince != 0 && drain > 0) SystemClock.sleep(drain);
        sony.close();
    }

    private void startPreview() {
        if (!surfaceReady || !sony.isOpen()) return;
        try {
            sony.preview(live.getHolder());
        } catch (Exception e) {
            Log.w(TAG, "preview", e);
            main.postDelayed(new Runnable() { public void run() { startPreview(); } }, 250);
        }
    }

    public void surfaceCreated(SurfaceHolder holder) { surfaceReady = true; startPreview(); }
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {}
    public void surfaceDestroyed(SurfaceHolder holder) { surfaceReady = false; }

    private void shutter(boolean ok) {
        main.removeCallbacks(stuck);
        sony.shutterDone();
        if (booth.screen != Booth.SHOOT) return;
        if (!ok) {
            booth.error = "The picture failed";
            booth.back(SystemClock.uptimeMillis());
            sync();
            return;
        }
        exposingSince = SystemClock.uptimeMillis();
        booth.shot(exposingSince);
        sync();
        view.invalidate();
    }

    // ------------------------------------------------------------------ screens

    /** brings camera, card and Wi-Fi in line with the screen */
    private void sync() {
        if (booth.wantShutter) {
            booth.wantShutter = false;
            if (!sony.isOpen() || !sony.burst()) {
                booth.error = "Shutter refused";
                booth.back(SystemClock.uptimeMillis());
            } else {
                main.postDelayed(stuck, STUCK_MS);
            }
        }
        if (booth.deletePicture != null) {
            final File f = new File(frames, booth.deletePicture);
            booth.deletePicture = null;
            worker.post(new Runnable() { public void run() { if (!f.delete()) Log.w(TAG, "not deleted " + f); } });
        }
        if (booth.designsChanged) { booth.designsChanged = false; saveDesigns(); }
        if (booth.layout != layout) { layout = booth.layout; offerPictures(); }
        if (booth.screen == screen) return;
        int from = screen;
        screen = booth.screen;
        main.removeCallbacks(stuck);
        if (screen == Booth.SHOOT) {
            openCamera();
            sony.reviewOff();
            worker.post(new Runnable() { public void run() { before = jpegs(); } });
        }
        if (from == Booth.SHOOT && sony.isOpen()) sony.reviewBack();
        if (screen == Booth.DEVELOP) { closeCamera(); develop(); }
        if (screen == Booth.PRINTS && from != Booth.PRINT) { closeCamera(); listPrints(); }
        if (screen == Booth.WIFI) { closeCamera(); wifiOn(); }
        if (from == Booth.WIFI) wifiOff();
        if (cameraScreen(screen) && resumed) openCamera();
        live.setVisibility(screen == Booth.SHOOT ? View.VISIBLE : View.INVISIBLE);
    }

    private final Runnable stuck = new Runnable() {
        public void run() {
            if (booth.screen != Booth.SHOOT) return;
            booth.error = "The camera did not answer";
            booth.back(SystemClock.uptimeMillis());
            sync();
            view.invalidate();
        }
    };

    private void saveDesigns() {
        StringBuilder b = new StringBuilder();
        for (Design d : booth.designs) b.append(d.save()).append('\n');
        getPreferences(MODE_PRIVATE).edit().putString("designs", b.toString()).commit();
    }

    // ------------------------------------------------------------------ the card

    private void prepareCard() {
        if (!frames.isDirectory()) frames.mkdirs();
        if (!printsDir.isDirectory()) printsDir.mkdirs();
        if (!templates.isDirectory()) templates.mkdirs();
        Painter painter = new Painter();
        for (Layout l : Layout.ALL) {
            File f = new File(templates, l.id + ".png");
            if (f.exists()) continue;
            try {
                Bitmap b = Bitmap.createBitmap(l.w, l.h, Bitmap.Config.ARGB_8888);
                painter.template(new Canvas(b), l);
                save(b, f, Bitmap.CompressFormat.PNG, 100);
                b.recycle();
            } catch (Throwable t) { Log.w(TAG, "template " + l.id, t); }
        }
        measureFrames();
        main.post(new Runnable() { public void run() { offerPictures(); view.invalidate(); } });
    }

    /** the size of every PNG in the frames folder, read from its header only */
    private void measureFrames() {
        String[] names = frames.list();
        if (names == null) return;
        Map<String, int[]> found = new HashMap<String, int[]>();
        for (String n : names) {
            if (!n.toLowerCase(Locale.US).endsWith(".png")) continue;
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(new File(frames, n).getPath(), o);
            if (o.outWidth > 0) found.put(n, new int[]{o.outWidth, o.outHeight});
        }
        synchronized (sizes) { sizes.clear(); sizes.putAll(found); }
    }

    /** the frames on the card that fit the chosen layout */
    private void offerPictures() {
        List<String> fit = new ArrayList<String>();
        synchronized (sizes) {
            for (Map.Entry<String, int[]> e : sizes.entrySet())
                if (Layout.fits(booth.current(), e.getValue()[0], e.getValue()[1])) fit.add(e.getKey());
        }
        java.util.Collections.sort(fit);
        booth.pictures = fit;
        booth.forget();
        view.invalidate();
    }

    private Set<String> jpegs() {
        Set<String> out = new HashSet<String>();
        File[] folders = new File(Environment.getExternalStorageDirectory(), "DCIM").listFiles();
        if (folders == null) return out;
        for (File folder : folders) {
            File[] files = folder.listFiles();
            if (files == null) continue;
            for (File f : files) if (f.getName().toUpperCase(Locale.US).endsWith(".JPG")) out.add(f.getPath());
        }
        return out;
    }

    /** waits for the session's pictures on the card, then lays them out on the print and saves it */
    private void develop() {
        final Layout l = booth.current();
        final Booth.Item look = booth.focused();
        final Design design = look.kind == Booth.DESIGN ? booth.designs.get(look.index) : null;
        final Theme theme = look.kind == Booth.THEME ? Theme.ALL[look.index] : null;
        final String picture = look.kind == Booth.PICTURE ? booth.pictures.get(look.index) : null;
        final String caption = design != null ? design.captionText(booth.date) : booth.date;
        final Set<String> old = before;
        worker.post(new Runnable() {
            int tries;

            public void run() {
                List<String> fresh = new ArrayList<String>();
                for (String p : jpegs()) if (!old.contains(p)) fresh.add(p);
                if (fresh.size() < l.shots() && ++tries < FIND_TRIES) { worker.postDelayed(this, FIND_MS); return; }
                if (fresh.size() < l.shots()) { done(null, "Photos not found on the card"); return; }
                java.util.Collections.sort(fresh);
                fresh = fresh.subList(fresh.size() - l.shots(), fresh.size());
                try {
                    Bitmap out = Bitmap.createBitmap(l.w, l.h, Bitmap.Config.RGB_565);
                    Canvas c = new Canvas(out);
                    Painter painter = new Painter();
                    painter.paper(c, l, theme, design);
                    for (int i = 0; i < l.shots(); i++) {          // one photo at a time, to keep memory low
                        float[] h = l.holes[i];
                        Bitmap photo = decode(fresh.get(i), Math.round(h[2] - h[0]), Bitmap.Config.RGB_565);
                        painter.photo(c, l, i, photo);
                        photo.recycle();
                    }
                    Bitmap frame = picture == null ? null : decode(new File(frames, picture).getPath(), l.w, Bitmap.Config.ARGB_8888);
                    painter.finish(c, l, theme, design, frame, caption);
                    if (frame != null) frame.recycle();
                    File to = new File(printsDir, "BOOTH_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + ".JPG");
                    save(out, to, Bitmap.CompressFormat.JPEG, 92);
                    Bitmap shown = Bitmap.createScaledBitmap(out, l.w / 2, l.h / 2, true);
                    out.recycle();
                    done(shown, null);
                } catch (Throwable t) {                          // including out of memory
                    Log.e(TAG, "develop", t);
                    done(null, "The print could not be made");
                }
            }
        });
    }

    private void done(final Bitmap shown, final String error) {
        main.post(new Runnable() {
            public void run() {
                if (booth.screen != Booth.DEVELOP) return;
                if (error != null) {
                    booth.error = error;
                    booth.back(SystemClock.uptimeMillis());
                    main.postDelayed(new Runnable() { public void run() { booth.error = null; view.invalidate(); } }, 3000);
                    sync();
                } else {
                    booth.developed = shown;
                }
                view.invalidate();
            }
        });
    }

    private static Bitmap decode(String path, int width, Bitmap.Config config) {
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, o);
        o.inSampleSize = 1;
        while (o.outWidth / (o.inSampleSize * 2) >= width) o.inSampleSize *= 2;
        o.inJustDecodeBounds = false;
        o.inPreferredConfig = config;
        Bitmap b = BitmapFactory.decodeFile(path, o);
        if (b == null) throw new IllegalStateException("cannot read " + path);
        return b;
    }

    private static void save(Bitmap b, File to, Bitmap.CompressFormat format, int quality) throws IOException {
        FileOutputStream out = new FileOutputStream(to);
        try { b.compress(format, quality, out); } finally { out.close(); }
    }

    private void listPrints() {
        String[] names = printsDir.list();
        List<String> out = new ArrayList<String>();
        if (names != null) {
            Arrays.sort(names);
            for (int i = names.length - 1; i >= 0; i--)
                if (names[i].toUpperCase(Locale.US).endsWith(".JPG")) out.add(new File(printsDir, names[i]).getPath());
        }
        booth.prints = out;
        booth.print = 0;
    }

    // ------------------------------------------------------------------ pictures for the shelf and the prints

    private final Map<String, Bitmap> cache = new HashMap<String, Bitmap>();
    private final Set<String> reading = new HashSet<String>();

    public Bitmap picture(String name) { return cached("frame:" + name, new File(frames, name).getPath(), 320, Bitmap.Config.ARGB_8888); }

    public Bitmap print(String path, boolean big) {
        return cached((big ? "big:" : "small:") + path, path, big ? 960 : 220, Bitmap.Config.RGB_565);
    }

    private Bitmap cached(final String key, final String path, final int width, final Bitmap.Config config) {
        Bitmap ready = cache.get(key);
        if (ready != null || !reading.add(key)) return ready;
        worker.post(new Runnable() {
            public void run() {
                Bitmap found;
                try { found = decode(path, width, config); }
                catch (Throwable t) { Log.w(TAG, "cannot show " + path, t); found = Bitmap.createBitmap(3, 2, Bitmap.Config.RGB_565); }
                final Bitmap bitmap = found;
                main.post(new Runnable() {
                    public void run() {
                        if (cache.size() > 24) cache.clear();
                        cache.put(key, bitmap);
                        reading.remove(key);
                        booth.forget();
                        view.invalidate();
                    }
                });
            }
        });
        return null;
    }

    // ------------------------------------------------------------------ Wi-Fi

    private void wifiOn() {
        if (wifi == null) wifi = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        if (inbox != null) return;
        wifiWas = wifi.isWifiEnabled();
        wifi.setWifiEnabled(true);
        wifiSince = SystemClock.uptimeMillis();
        booth.wifiUrl = null;
        booth.wifiStatus = "Joining Wi-Fi\u2026";
        inbox = new Inbox(frames, new Inbox.Arrival() {
            public void arrived(final String name) {
                measureFrames();
                main.post(new Runnable() {
                    public void run() {
                        booth.frameArrived(name, SystemClock.uptimeMillis());
                        offerPictures();
                        view.invalidate();
                    }
                });
            }
        });
        main.post(wifiWatch);
    }

    /** waits for an address, then opens the inbox */
    private final Runnable wifiWatch = new Runnable() {
        public void run() {
            if (inbox == null || booth.screen != Booth.WIFI) return;
            int ip = wifi.getConnectionInfo() == null ? 0 : wifi.getConnectionInfo().getIpAddress();
            if (ip != 0 && booth.wifiUrl == null) {
                try {
                    int port = inbox.start(Inbox.PORT);
                    booth.wifiUrl = (ip & 0xff) + "." + (ip >> 8 & 0xff) + "." + (ip >> 16 & 0xff) + "." + (ip >>> 24) + ":" + port;
                } catch (IOException e) {
                    Log.e(TAG, "inbox", e);
                    booth.wifiStatus = "Could not open the inbox";
                }
            } else if (ip == 0 && SystemClock.uptimeMillis() - wifiSince > 20000) {
                booth.wifiStatus = "No network \u2014 press centre for Wi-Fi settings";
            }
            view.invalidate();
            main.postDelayed(this, WIFI_MS);
        }
    };

    private void wifiOff() {
        main.removeCallbacks(wifiWatch);
        if (inbox == null) return;
        inbox.stop();
        inbox = null;
        booth.wifiUrl = null;
        if (!wifiWas) wifi.setWifiEnabled(false);
    }

    // ------------------------------------------------------------------ screen and keys

    private final class BoothView extends View {
        BoothView(Context context) { super(context); }

        @Override
        protected void onDraw(Canvas canvas) {
            float shape = aspect > 0 ? aspect : getWidth() / (float) getHeight();
            booth.width = Math.round(Booth.H * shape);
            canvas.save();
            canvas.scale(getWidth() / (float) booth.width, getHeight() / (float) Booth.H);
            boolean moving = booth.draw(canvas, SystemClock.uptimeMillis());
            canvas.restore();
            if (booth.screen != screen || booth.wantShutter) main.post(new Runnable() { public void run() { sync(); } });
            if (moving) invalidate();
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        long now = SystemClock.uptimeMillis();
        boolean repeat = event.getRepeatCount() > 0;
        int code = event.getScanCode();
        boolean busy = booth.screen == Booth.SHOOT && booth.waiting;
        int dial = Sony.dial(code);
        if (dial != 0) booth.dial(dial, code == 525 || code == 526 || code == 528 || code == 529, now);
        else switch (code) {
            case Sony.LEFT: booth.left(now); break;
            case Sony.RIGHT: booth.right(now); break;
            case Sony.UP: booth.up(now); break;
            case Sony.DOWN: booth.down(now); break;
            case Sony.CENTRE:
                if (repeat) break;
                if (booth.screen == Booth.WIFI && booth.wifiUrl == null) {
                    try { startActivity(new Intent("com.sony.scalar.app.wifisettings.WifiSettings")); }
                    catch (RuntimeException e) { Log.w(TAG, "wifi settings", e); }
                } else booth.enter(now);
                break;
            case Sony.FULL:
                if (!repeat && (booth.screen == Booth.HOME || booth.screen == Booth.DEVELOP)) booth.enter(now);
                break;
            case Sony.TRASH: if (!repeat && booth.screen == Booth.DECORATE) { booth.delete(now); break; }
                // fall through: elsewhere the delete key goes back
            case Sony.MENU: case Sony.SK1: case Sony.SK2:
                if (!repeat && !busy && !booth.back(now)) finish();
                break;
            case Sony.PLAY: if (!repeat) booth.play(now); break;
            default: return super.onKeyDown(keyCode, event);
        }
        sync();
        view.invalidate();
        return true;
    }

    @Override
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        int code = event.getScanCode();
        switch (code) {
            case Sony.LEFT: case Sony.RIGHT: case Sony.UP: case Sony.DOWN: case Sony.CENTRE: case Sony.MENU:
            case Sony.SK1: case Sony.TRASH: case Sony.SK2: case Sony.PLAY: case Sony.HALF: case Sony.FULL:
                return true;
            default: return Sony.dial(code) != 0 || super.onKeyUp(keyCode, event);
        }
    }

    @Override
    public void onBackPressed() {
        if (!booth.back(SystemClock.uptimeMillis())) finish();
        else { sync(); view.invalidate(); }
    }
}
