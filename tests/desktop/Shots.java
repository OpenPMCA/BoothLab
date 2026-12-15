package org.openpmca.boothlab;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Draws BoothLab's screens on a desktop, over a drawn scene standing in for the live view. */
public class Shots {
    private static final int W = 854;

    /** a park at golden hour with someone in it */
    static BufferedImage scene() {
        BufferedImage i = new BufferedImage(W, Booth.H, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = i.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setPaint(new GradientPaint(0, 0, new Color(0x6f9fd8), 0, 300, new Color(0xf6c89a)));
        g.fillRect(0, 0, W, Booth.H);
        g.setColor(new Color(0xfff1c8));
        g.fill(new Ellipse2D.Float(600, 150, 90, 90));
        g.setColor(new Color(0x5f7f5a));
        Path2D.Float hill = new Path2D.Float();
        hill.moveTo(0, 330); hill.curveTo(200, 260, 420, 300, 560, 280); hill.curveTo(700, 260, 800, 300, W, 290);
        hill.lineTo(W, Booth.H); hill.lineTo(0, Booth.H); hill.closePath();
        g.fill(hill);
        g.setColor(new Color(0x3e5a3c));
        g.fillRect(0, 380, W, 100);
        g.setColor(new Color(0x2b2724));
        g.fill(new Ellipse2D.Float(330, 150, 80, 92));
        Path2D.Float body = new Path2D.Float();
        body.moveTo(270, 480); body.curveTo(270, 300, 300, 250, 370, 250); body.curveTo(440, 250, 470, 300, 470, 480);
        body.closePath();
        g.setColor(new Color(0xc0533f));
        g.fill(body);
        g.dispose();
        return i;
    }

    private static void save(Booth b, BufferedImage live, long now, File to) throws Exception {
        BufferedImage out = new BufferedImage(W, Booth.H, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        if (live != null) g.drawImage(live, 0, 0, null);
        b.draw(new Canvas(g), now);
        g.dispose();
        ImageIO.write(out, "png", to);
    }

    private static void settle(Booth b, long until) {
        Graphics2D g = new BufferedImage(W, Booth.H, BufferedImage.TYPE_INT_RGB).createGraphics();
        for (long t = until - 1500; t < until; t += 16) b.draw(new Canvas(g), t);
        g.dispose();
    }

    /** a print with the stand-in scene in every hole, as the activity would make one */
    static Bitmap composite(Booth b, BufferedImage live) {
        Layout l = b.current();
        Bitmap out = Bitmap.createBitmap(l.w, l.h, Bitmap.Config.RGB_565);
        Bitmap[] photos = new Bitmap[l.shots()];
        BufferedImage crop = live.getSubimage(67, 0, 720, 480);
        for (int i = 0; i < photos.length; i++) photos[i] = new Bitmap(crop);
        new Painter().paint(new Canvas(out), l, b.focused().kind == Booth.THEME ? Theme.ALL[b.focused().index] : null,
                b.focused().kind == Booth.DESIGN ? b.designs.get(b.focused().index) : null, null, photos, b.date, -1);
        return out;
    }

    private static int order(int sticker) {
        for (int i = 0; i < Sticker.ORDER.length; i++) if (Sticker.ORDER[i] == sticker) return i;
        return 0;
    }

    /** every frame of a collection side by side, named, for the README */
    private static void catalog(File to, int collection, Layout l) throws Exception {
        int[] in = Theme.in(collection);
        int cols = 3, rows = (in.length + cols - 1) / cols;
        float s = 380f / Math.max(l.w, l.h * 1.4f);
        int cw = Math.round(l.w * s) + 40, ch = Math.round(l.h * s) + 70;
        BufferedImage out = new BufferedImage(cw * cols + 40, ch * rows + 90, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        Canvas c = new Canvas(g);
        Ink ink = new Ink();
        ink.fill(c, 0, 0, out.getWidth(), out.getHeight(), Booth.CANDY);
        ink.text(c, Theme.COLLECTIONS[collection], 40, 58, 34, Booth.PLUM, android.graphics.Paint.Align.LEFT, Ink.BOLD);
        for (int i = 0; i < in.length; i++) {
            float x = 40 + (i % cols) * cw, y = 90 + (i / cols) * ch;
            ink.round(c, x + 3, y + 6, x + l.w * s + 3, y + l.h * s + 6, 6, 0x263a2340);
            c.save();
            c.translate(x, y);
            c.scale(s, s);
            new Painter().paint(c, l, Theme.ALL[in[i]], null, null, null, "15 Dec 2026", -1);
            c.restore();
            ink.text(c, Theme.ALL[in[i]].name, x + l.w * s / 2, y + l.h * s + 36, 20, Booth.PLUM, android.graphics.Paint.Align.CENTER, Ink.BOLD);
        }
        g.dispose();
        ImageIO.write(out, "png", to);
    }

    public static void all(File dir, File icon) throws Exception {
        for (int k = 0; k < Theme.COLLECTIONS.length; k++)
            catalog(new File(dir, "catalog-" + Theme.COLLECTIONS[k].toLowerCase(java.util.Locale.US) + ".png"), k, Layout.ALL[0]);
        dir.mkdirs();
        BufferedImage live = scene();
        final Booth b = new Booth();
        b.width = W;
        b.date = "15 Dec 2026";
        long t = 5000;
        for (Theme th : Theme.ALL) {
            int[] in = Theme.in(th.collection);
            b.collection(th.collection);
            for (int i = 0; i < in.length; i++) if (in[i] == Theme.indexOf(th.id)) b.selected = i;
            settle(b, t);
            save(b, null, t, new File(dir, "home-" + th.id + ".png"));
            t += 2000;
        }
        b.collection(Theme.CUTE);
        b.selected = 0;
        String[] shown = {"polaroid", "duo", "strip", "trio", "six"};
        for (String id : shown) {
            b.layout = Layout.indexOf(id);
            settle(b, t);
            save(b, null, t, new File(dir, "home-" + id + ".png"));
            t += 2000;
        }
        b.down(t);
        settle(b, t + 1000);
        save(b, null, t + 1000, new File(dir, "home-layouts.png"));
        b.up(t + 2000); b.up(t + 2000);
        settle(b, t + 3000);
        save(b, null, t + 3000, new File(dir, "home-collections.png"));
        b.down(t + 4000);
        b.layout = 0;
        t += 6000;
        b.collection(Booth.MINE);
        b.selected = 0;
        settle(b, t);
        save(b, null, t, new File(dir, "home-make.png"));
        b.enter(t);
        b.row = Theme.indexOf("mochi"); b.enter(t);
        b.tab = 1; b.row = order(Sticker.MOCHI); b.enter(t + 100);
        b.step(-1, t); b.step(-1, t); b.up(t); b.up(t); b.up(t); b.up(t); b.up(t); b.up(t);
        b.dial(1, false, t); b.dial(1, true, t);
        b.back(t);
        b.row = 1 + order(Sticker.STRAWBERRY); b.enter(t + 200);
        b.step(1, t); b.step(1, t); b.step(1, t); b.up(t); b.up(t); b.up(t); b.up(t); b.up(t); b.up(t); b.up(t);
        b.back(t);
        b.row = 1 + order(Sticker.CUTE); b.enter(t + 300);
        save(b, null, t + 900, new File(dir, "decorate-placing.png"));
        b.back(t + 1000);
        b.tab = 2; b.row = 0; b.enter(t + 1000);
        save(b, null, t + 1500, new File(dir, "decorate.png"));
        b.tab = 3; b.row = 0; b.enter(t + 2000);
        t += 4000;
        settle(b, t);
        save(b, null, t, new File(dir, "home-mine.png"));
        b.enter(t);
        save(b, null, t + 400, new File(dir, "sheet.png"));
        b.back(t + 500);
        t += 2000;
        b.collection(Theme.CUTE);
        b.selected = 0;
        b.enter(t);
        save(b, live, t + 1300, new File(dir, "countdown.png"));
        b.tick(t + 5000);
        b.shot(t + 5100);
        b.shot(t + 9000);
        save(b, live, t + 9100, new File(dir, "flash.png"));
        t += 20000;
        b.collection(Theme.CELEBRATE);
        b.selected = 0;
        b.enter(t);
        for (int i = 0; i < 4; i++) b.shot(t + i * 4000);
        b.developed = composite(b, live);
        long d = t + 12000;
        save(b, null, d + 1100, new File(dir, "printing.png"));
        save(b, null, d + 3200, new File(dir, "printed.png"));
        b.back(d + 4000);
        b.card = new Booth.Card() {
            public Bitmap picture(String name) { return null; }
            public Bitmap print(String path, boolean big) { return composite(b, live); }
        };
        for (int i = 0; i < 7; i++) b.prints.add("/BOOTHLAB/PRINTS/" + i + ".jpg");
        b.play(d + 5000);
        b.step(1, d + 5000);
        save(b, null, d + 6000, new File(dir, "prints.png"));
        b.back(d + 6500);
        b.collection(Booth.MINE);
        b.selected = b.items().size() - 2;
        b.enter(d + 7000);
        b.wifiStatus = "Joining Wi-Fi…";
        save(b, null, d + 7300, new File(dir, "wifi-joining.png"));
        b.wifiUrl = "192.168.1.23:8080";
        b.frameArrived("hearts.png", d + 8000);
        b.frameArrived("stars.png", d + 9000);
        save(b, null, d + 9250, new File(dir, "wifi.png"));

        for (Theme th : Theme.ALL)
            for (Layout l : Layout.ALL) {
                BufferedImage pr = new BufferedImage(l.w / 2, l.h / 2, BufferedImage.TYPE_INT_RGB);
                Graphics2D pg = pr.createGraphics();
                Canvas pc = new Canvas(pg);
                pc.scale(0.5f, 0.5f);
                new Painter().paint(pc, l, th, null, null, null, "15 Dec 2026", -1);
                pg.dispose();
                ImageIO.write(pr, "png", new File(dir, "print-" + th.id + "-" + l.id + ".png"));
            }
        for (Layout l : Layout.ALL) {
            BufferedImage tpl = new BufferedImage(l.w, l.h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D tg = tpl.createGraphics();
            for (int y = 0; y < l.h; y += 40) for (int x = 0; x < l.w; x += 40) {
                tg.setColor(((x + y) / 40) % 2 == 0 ? new java.awt.Color(0xdddddd) : java.awt.Color.WHITE);
                tg.fillRect(x, y, 40, 40);
            }
            new Painter().template(new Canvas(tg), l);
            tg.dispose();
            ImageIO.write(tpl, "png", new File(dir, "template-" + l.id + ".png"));
        }

        BufferedImage i = new BufferedImage(48, 48, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = i.createGraphics();
        Canvas c = new Canvas(g);
        Ink ink = new Ink();
        ink.round(c, 2, 2, 46, 46, 12, Booth.PINK);
        ink.round(c, 15, 6, 33, 42, 3, 0xffffffff);
        for (int k = 0; k < 3; k++) ink.fill(c, 17, 8 + k * 11, 31, 17 + k * 11, new int[]{0xff9cc7ee, 0xfff6c3a6, 0xffbfa8e8}[k]);
        c.translate(36, 36);
        c.scale(0.14f, 0.14f);
        Sticker.heart(ink, c, Sticker.BUTTER);
        g.dispose();
        ImageIO.write(i, "png", icon);
    }
}
