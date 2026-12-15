package org.openpmca.boothlab;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;

/**
 * The frames that come with the app. Each is composed for the print: patterned paper, the photos
 * matted or taped down, and BoothLab's characters sitting on the caption band, leaning on the last
 * photo. Drawn at the print's own size, so they stay sharp at any scale.
 */
final class Theme {
    /** how the caption is lettered */
    static final int PLAIN = 0, STICKER = 1, NEON = 2;

    final String id, name;
    final int paper, ink, lettering;
    final Typeface face;

    private Theme(String id, String name, int paper, int ink, Typeface face, int lettering) {
        this.id = id; this.name = name; this.paper = paper; this.ink = ink; this.face = face; this.lettering = lettering;
    }

    static final Theme[] ALL = {
        new Theme("classic", "Classic", 0xfffbfaf6, 0xff2b2b2b, Typeface.DEFAULT_BOLD, PLAIN),
        new Theme("mochi", "Mochi Picnic", 0xfffff6ea, 0xffe0567a, Typeface.DEFAULT_BOLD, STICKER),
        new Theme("strawberry", "Strawberry Milk", 0xffffe4eb, 0xffd8405f, Typeface.DEFAULT_BOLD, STICKER),
        new Theme("film", "Film Strip", 0xff151311, 0xffffb340, Typeface.MONOSPACE, PLAIN),
        new Theme("neon", "Neon Night", 0xff151033, 0xffff5fbf, Typeface.DEFAULT_BOLD, NEON),
        new Theme("sleepy", "Sleepy Clouds", 0xffcfe6fb, 0xff4a6fa5, Typeface.DEFAULT_BOLD, STICKER),
        new Theme("garden", "Piyo Garden", 0xffeaf6e4, 0xff4c8f4a, Typeface.DEFAULT_BOLD, STICKER),
        new Theme("retro", "Retro 70s", 0xfffff0d4, 0xff7a3b12, Typeface.SERIF, PLAIN),
        new Theme("party", "Tako Party", 0xfffff1b8, 0xff3b2a14, Typeface.DEFAULT_BOLD, STICKER),
        new Theme("gold", "Gold", 0xfffffdf7, 0xffb08a34, Typeface.SERIF, PLAIN),
    };

    /** frames saved by BoothLab 0.1.0 used these names */
    private static final String[][] RENAMED = {{"bubblegum", "strawberry"}, {"confetti", "mochi"}, {"clouds", "sleepy"},
            {"starry", "garden"}};

    static int indexOf(String id) {
        for (String[] r : RENAMED) if (r[0].equals(id)) id = r[1];
        for (int i = 0; i < ALL.length; i++) if (ALL[i].id.equals(id)) return i;
        return -1;
    }

    // ------------------------------------------------------------------ under the photos

    void back(Ink k, Canvas c, Layout l) {
        float u = Math.min(l.w, l.h) / 100f;
        k.fill(c, 0, 0, l.w, l.h, paper);
        if (id.equals("mochi")) gingham(k, c, l, u * 4.2f, 0x2eff7f9f);
        else if (id.equals("garden")) gingham(k, c, l, u * 3.2f, 0x2a6cbf5f);
        else if (id.equals("strawberry")) dots(k, c, l, u * 6, u * 0.9f, 0xffffffff);
        else if (id.equals("party")) dots(k, c, l, u * 7, u * 0.7f, 0x33ff9f43);
        else if (id.equals("sleepy")) {
            k.fill(c, 0, l.h * 0.5f, l.w, l.h, 0xffdcedfc);
            k.fill(c, 0, l.h * 0.78f, l.w, l.h, 0xffe8f3fd);
        } else if (id.equals("retro")) {
            int[] bands = {0xffe8772e, 0xfff2a93b, 0xff8c4a1b};
            for (int i = 0; i < 3; i++) k.fill(c, 0, l.h - (i + 1) * u * 1.6f, l.w, l.h - i * u * 1.6f, bands[i]);
        }
        for (float[] h : l.holes) {
            float m = (h[2] - h[0]) / 100f;
            if (id.equals("classic") || id.equals("gold")) k.fill(c, h[0] + m * 0.6f, h[1] + m * 1f, h[2] + m * 0.6f, h[3] + m * 1f, 0x1f000000);
            else if (id.equals("retro")) k.round(c, h[0] - m * 1.4f, h[1] - m * 1.4f, h[2] + m * 1.4f, h[3] + m * 1.4f, m * 3.5f, 0xff7a3b12);
            else if (!id.equals("film") && !id.equals("neon")) {           // a white mat with a soft shadow
                k.round(c, h[0] - m * 1.6f + m * 0.5f, h[1] - m * 1.6f + m * 0.9f, h[2] + m * 1.6f + m * 0.5f, h[3] + m * 1.6f + m * 0.9f, m * 1.2f,
                        Ink.mix(paper, 0xff3a2a20, 0.14f));
                k.round(c, h[0] - m * 1.6f, h[1] - m * 1.6f, h[2] + m * 1.6f, h[3] + m * 1.6f, m * 1.2f, 0xffffffff);
            }
        }
    }

    private static void gingham(Ink k, Canvas c, Layout l, float s, int colour) {
        for (float x = 0; x < l.w; x += s * 2) k.fill(c, x, 0, x + s, l.h, colour);
        for (float y = 0; y < l.h; y += s * 2) k.fill(c, 0, y, l.w, y + s, colour);
    }

    private static void dots(Ink k, Canvas c, Layout l, float s, float r, int colour) {
        int row = 0;
        for (float y = s / 2; y < l.h; y += s * 0.87f, row++)
            for (float x = (row % 2) * s / 2; x < l.w + s; x += s) k.dot(c, x, y, r, colour);
    }

    // ------------------------------------------------------------------ over the photos

    void front(Ink k, Canvas c, Layout l) {
        float u = Math.min(l.w, l.h) / 100f;
        float[] first = l.holes[0];
        boolean tall = l.h > l.w;
        if (id.equals("mochi")) {
            for (float[] h : l.holes) {
                tape(k, c, h[0] + u * 2, h[1] + u * 0.5f, -38, u * 11, Sticker.PINK);
                tape(k, c, h[2] - u * 2, h[1] + u * 0.5f, 38, u * 11, Sticker.MINT);
            }
            sit(k, c, l, Sticker.MOCHI, Sticker.CREAM, Sticker.KUMA, Sticker.CARAMEL, false);
            die(k, c, Sticker.DAISY, Sticker.CREAM, first[2] - u * 1, first[3] - u * 3, u * 7, 12);
        } else if (id.equals("strawberry")) {
            die(k, c, Sticker.STRAWBERRY, Sticker.RED, first[2] - u * 2, first[1] + u * 2, u * 11, 18);
            die(k, c, Sticker.STRAWBERRY, Sticker.RED, first[2] - u * 9.5f, first[1] - u * 0.5f, u * 8, -14);
            die(k, c, Sticker.DAISY, Sticker.CREAM, first[2] + u * 1, first[1] + u * 9, u * 6, 0);
            die(k, c, Sticker.BOW, Sticker.PINK, first[0] + u * 3, first[1] + u * 1, u * 11, -12);
            sit(k, c, l, Sticker.MOCHI, Sticker.PINK, Sticker.CHERRY, Sticker.RED, false);
        } else if (id.equals("film")) {
            film(k, c, l, u);
        } else if (id.equals("neon")) {
            for (int i = 0; i < l.holes.length; i++) {
                float[] h = l.holes[i];
                glowRect(k, c, h, u, i % 2 == 0 ? 0xffff5fbf : 0xff3de1ff);
            }
            neonHeart(k, c, first[2] - u * 3, first[1] + u * 3, u * 11);
        } else if (id.equals("sleepy")) {
            clouds(k, c, l, u);
            moon(k, c, l.w - u * (tall ? 12 : 9), u * (tall ? 12 : 10), u * (tall ? 14 : 8));
            float[][] stars = {{0.08f, 0.08f, 2.2f}, {0.2f, 0.03f, 1.4f}, {0.5f, 0.04f, 1.8f}, {0.7f, 0.07f, 1.2f}};
            for (float[] s : stars) Sticker.star(k, c, l.w * s[0], l.h * s[1] * (tall ? 0.4f : 1), u * s[2], 0xfffff1a8);
            sit(k, c, l, Sticker.KUMA, Sticker.CARAMEL, -1, 0, true);
        } else if (id.equals("garden")) {
            float y = l.h - u * 3;
            for (int i = 0; i < (tall ? 4 : 7); i++) {
                float x = l.w * (i + 0.5f) / (tall ? 4 : 7);
                if (i % 2 == 0) die(k, c, Sticker.DAISY, Sticker.CREAM, x, y + (i % 3) * u, u * 6, i * 17);
            }
            sprout(k, c, first[0] + u * 1, first[1] + u * 7, u * 13);
            sit(k, c, l, Sticker.PIYO, Sticker.BUTTER, Sticker.PIYO, Sticker.BUTTER, false);
        } else if (id.equals("retro")) {
            sunburst(k, c, tall ? u * 4 : u * 5, l.h - u * 4.8f, u * (tall ? 22 : 13));
        } else if (id.equals("party")) {
            bunting(k, c, l, u);
            sit(k, c, l, Sticker.TAKO, Sticker.PINK, Sticker.YAY, Sticker.SKY, false);
            hat(k, c, l, u);
        } else if (id.equals("gold")) {
            k.outline(c, u * 2, u * 2, l.w - u * 2, l.h - u * 2, 0, ink, u * 0.3f);
            k.outline(c, u * 2.8f, u * 2.8f, l.w - u * 2.8f, l.h - u * 2.8f, 0, ink, u * 0.15f);
            for (float[] h : l.holes) k.outline(c, h[0] - u, h[1] - u, h[2] + u, h[3] + u, 0, ink, u * 0.2f);
        }
    }

    /** where the characters sit: the bottom corners of the caption band, leaning on the last photo */
    static float[] seats(Layout l) {
        float[] b = l.caption;
        boolean tall = l.h > l.w;
        float left = l.w, right = 0;
        for (float[] h : l.holes) { left = Math.min(left, h[0]); right = Math.max(right, h[2]); }
        float size = tall ? l.w * 0.36f : Math.min((b[3] - b[1]) * 1.45f, l.w * 0.16f);
        float y = b[3] - size * (tall ? 0.56f : 0.53f);
        float inset = tall ? size * 0.62f : size * 0.72f;
        return new float[]{left + inset, right - inset, y, size};
    }

    /** two stickers in the caption band's corners; second -1 for none */
    private void sit(Ink k, Canvas c, Layout l, int one, int oneColour, int two, int twoColour, boolean sleepy) {
        float[] s = seats(l);
        c.save();
        c.translate(s[0], s[2]);
        c.rotate(-6);
        c.scale(s[3] / 100, s[3] / 100);
        if (sleepy) sleepy(k, c, one, oneColour);
        else Sticker.die(k, c, one, oneColour, paper);
        c.restore();
        if (two >= 0) {
            c.save();
            c.translate(s[1], s[2] + (two == Sticker.YAY ? -s[3] * 0.2f : 0));
            c.rotate(7);
            float scale = two == Sticker.CHERRY || two == Sticker.YAY ? 0.8f : 1;
            c.scale(s[3] / 100 * scale, s[3] / 100 * scale);
            Sticker.die(k, c, two, twoColour, paper);
            c.restore();
        }
    }

    private static void sleepy(Ink k, Canvas c, int kind, int colour) {
        k.cut = 0xffffffff;
        k.cutWidth = 15;
        Sticker.draw(k, c, kind, colour, true);
        k.cut = 0;
        Sticker.draw(k, c, kind, colour, true);
        k.text(c, "z", 34, -42, 18, Sticker.LINE, Paint.Align.CENTER, Ink.BOLD);
        k.text(c, "z", 46, -56, 13, Sticker.LINE, Paint.Align.CENTER, Ink.BOLD);
    }

    private void die(Ink k, Canvas c, int type, int colour, float x, float y, float size, float angle) {
        c.save();
        c.translate(x, y);
        c.rotate(angle);
        c.scale(size / 100, size / 100);
        Sticker.die(k, c, type, colour, paper);
        c.restore();
    }

    private static void tape(Ink k, Canvas c, float x, float y, float angle, float size, int colour) {
        c.save();
        c.translate(x, y);
        c.rotate(angle);
        c.scale(size / 100, size / 100);
        Sticker.tape(k, c, colour);
        c.restore();
    }

    // ------------------------------------------------------------------ pieces of the themes

    /** sprocket holes, edge printing and frame numbers, as on a real negative */
    private void film(Ink k, Canvas c, Layout l, float u) {
        boolean tall = l.h > l.w;
        float hole = u * 2.4f, step = hole * 2.1f, length = tall ? l.h : l.w;
        int sprocket = 0xffe9e2d6;
        for (float at = step * 0.4f; at < length - hole; at += step) {
            if (tall) {
                k.round(c, u * 1.4f, at, u * 1.4f + hole * 0.75f, at + hole, u * 0.4f, sprocket);
                k.round(c, l.w - u * 1.4f - hole * 0.75f, at, l.w - u * 1.4f, at + hole, u * 0.4f, sprocket);
            } else {
                k.round(c, at, u * 0.9f, at + hole, u * 0.9f + hole * 0.75f, u * 0.4f, sprocket);
                k.round(c, at, l.h - u * 0.9f - hole * 0.75f, at + hole, l.h - u * 0.9f, u * 0.4f, sprocket);
            }
        }
        int orange = 0xffff9f1c;
        for (int i = 0; i < l.holes.length; i++) {
            float[] h = l.holes[i];
            String n = String.valueOf(12 + i * 2);
            if (tall) {
                c.save();
                c.translate(l.w - u * 4.6f, h[1] + u * 2);
                c.rotate(90);
                k.text(c, n + "  \u25b8 " + n + "A", 0, 0, u * 2, orange, Paint.Align.LEFT, Typeface.MONOSPACE);
                c.restore();
            } else {
                k.text(c, n + "  \u25b8 " + n + "A", h[0], l.h - u * 4.6f, u * 2, orange, Paint.Align.LEFT, Typeface.MONOSPACE);
            }
        }
        if (tall) {
            c.save();
            c.translate(u * 3.6f, l.holes[0][1]);
            c.rotate(90);
            k.text(c, "OPENPMCA 400 SAFETY FILM", 0, 0, u * 2, orange, Paint.Align.LEFT, Typeface.MONOSPACE);
            c.restore();
        } else {
            k.text(c, "OPENPMCA 400 SAFETY FILM", l.holes[0][0], u * 5.4f, u * 2, orange, Paint.Align.LEFT, Typeface.MONOSPACE);
            for (int i = 0; i < 12; i++)
                if (i % 3 != 1) k.fill(c, l.w - u * 18 + i * u * 1.2f, u * 3.6f, l.w - u * 18 + i * u * 1.2f + u * 0.7f, u * 5.6f, orange);
        }
    }

    private static void glowRect(Ink k, Canvas c, float[] h, float u, int glow) {
        for (int g = 4; g >= 1; g--) k.outline(c, h[0], h[1], h[2], h[3], u * 1.5f, Ink.alpha(glow, 0.1f * (5 - g)), u * g * 0.9f);
        k.outline(c, h[0], h[1], h[2], h[3], u * 1.5f, Ink.mix(glow, 0xffffffff, 0.6f), u * 0.35f);
    }

    private static void neonHeart(Ink k, Canvas c, float x, float y, float size) {
        c.save();
        c.translate(x, y);
        c.rotate(12);
        c.scale(size / 100, size / 100);
        k.path.reset();
        k.path.moveTo(0, 40);
        k.path.cubicTo(-28, 22, -46, 4, -46, -14);
        k.path.cubicTo(-46, -32, -32, -42, -20, -42);
        k.path.cubicTo(-10, -42, -3, -35, 0, -26);
        k.path.cubicTo(3, -35, 10, -42, 20, -42);
        k.path.cubicTo(32, -42, 46, -32, 46, -14);
        k.path.cubicTo(46, 4, 28, 22, 0, 40);
        for (int g = 4; g >= 1; g--) k.trace(c, Ink.alpha(0xffff3d8a, 0.12f * (5 - g)), g * 7);
        k.trace(c, 0xffffd1e6, 5);
        c.restore();
    }

    /** a soft bank of clouds along the bottom, under the caption */
    private static void clouds(Ink k, Canvas c, Layout l, float u) {
        float base = l.h - u * 2;
        for (int pass = 0; pass < 2; pass++) {
            int colour = pass == 0 ? 0xffeaf4ff : 0xffffffff;
            float lift = pass == 0 ? u * 3 : 0;
            for (int i = -1; i < 12; i++) {
                float x = l.w * i / 10f + (pass * u * 4), r = u * (5 + (i * 7 + pass * 3) % 4);
                k.dot(c, x, base - lift - r * 0.4f, r, colour);
            }
            k.fill(c, 0, base - lift, l.w, l.h, colour);
        }
    }

    private static void moon(Ink k, Canvas c, float x, float y, float r) {
        k.path.reset();
        k.path.moveTo(x + r * 0.2f, y - r);
        k.path.cubicTo(x - r * 1.35f, y - r * 0.9f, x - r * 1.35f, y + r * 0.9f, x + r * 0.2f, y + r);
        k.path.cubicTo(x - r * 0.55f, y + r * 0.55f, x - r * 0.55f, y - r * 0.55f, x + r * 0.2f, y - r);
        k.path.close();
        k.shape(c, 0xfffff1a8);
        k.trace(c, Sticker.LINE, r * 0.05f);
    }

    private static void sprout(Ink k, Canvas c, float x, float y, float size) {
        c.save();
        c.translate(x, y);
        c.scale(size / 100, size / 100);
        k.path.reset();
        k.path.moveTo(0, 40);
        k.path.quadTo(-2, 0, 0, -10);
        k.trace(c, Sticker.LINE, Sticker.W);
        for (int side = -1; side <= 1; side += 2) {
            k.path.reset();
            k.path.moveTo(0, -8);
            k.path.quadTo(side * 30, -40, side * 44, -14);
            k.path.quadTo(side * 24, 4, 0, -8);
            k.shape(c, 0xff8fd27a);
            k.trace(c, Sticker.LINE, Sticker.W);
        }
        c.restore();
    }

    private static void sunburst(Ink k, Canvas c, float x, float y, float r) {
        int[] colours = {0xff8c4a1b, 0xffe8772e, 0xfff2a93b, 0xfffff0d4};
        for (int i = 0; i < colours.length; i++) {
            float rr = r * (1 - i * 0.22f);
            k.rect.set(x - rr, y - rr, x + rr, y + rr);
            c.drawArc(k.rect, 180, 180, true, k.solid(colours[i]));
        }
    }

    private static void bunting(Ink k, Canvas c, Layout l, float u) {
        int[] colours = {0xffff7a8a, 0xff7cc7f0, 0xffffd05a, 0xff9ad98a, 0xffc7a6ff};
        float flag = u * 6, sagDepth = u * 2.2f;
        k.path.reset();
        k.path.moveTo(0, u * 1.5f);
        k.path.quadTo(l.w / 2, u * 1.5f + sagDepth * 2, l.w, u * 1.5f);
        k.trace(c, Sticker.LINE, u * 0.3f);
        int count = (int) (l.w / flag);
        for (int i = 0; i < count; i++) {
            float x = (i + 0.5f) * l.w / count, t = x / l.w;
            float y = u * 1.5f + sagDepth * 2 * 2 * t * (1 - t);
            k.path.reset();
            k.path.moveTo(x - flag * 0.42f, y);
            k.path.lineTo(x + flag * 0.42f, y);
            k.path.lineTo(x, y + flag * 0.9f);
            k.path.close();
            k.shape(c, colours[i % colours.length]);
            k.trace(c, Sticker.LINE, u * 0.25f);
        }
    }

    /** a striped party hat on the first character's head */
    private static void hat(Ink k, Canvas c, Layout l, float u) {
        float[] s = seats(l);
        c.save();
        c.translate(s[0], s[2]);
        c.rotate(-6);
        c.scale(s[3] / 100, s[3] / 100);
        c.translate(4, -30);
        c.rotate(14);
        k.path.reset();
        k.path.moveTo(-16, 0);
        k.path.lineTo(0, -40);
        k.path.lineTo(16, 0);
        k.path.close();
        k.shape(c, 0xff7cc7f0);
        k.stroke(c, -11, -12, 9, -6, 0xffffffff, 4);
        k.stroke(c, -6, -26, 5, -22, 0xffffffff, 4);
        k.trace(c, Sticker.LINE, Sticker.W);
        k.dot(c, 0, -42, 6, 0xffffd05a);
        k.ring(c, 0, -42, 6, Sticker.LINE, Sticker.W);
        c.restore();
    }

    /** the caption, lettered to suit the frame */
    void caption(Ink k, Canvas c, Layout l, String text, boolean seated) {
        if (text == null || text.length() == 0) return;
        float[] b = l.caption;
        boolean tall = l.h > l.w;
        float room = b[2] - b[0];
        if (seated && !tall) room -= seats(l)[3] * 2.6f;
        float size = Math.min((b[3] - b[1]) * (tall ? 0.2f : 0.36f), room * 0.9f / Math.max(4, text.length()) * 1.8f);
        float x = (b[0] + b[2]) / 2, y = tall && seated ? b[1] + (b[3] - b[1]) * 0.26f + size * 0.36f : (b[1] + b[3]) / 2 + size * 0.36f;
        if (lettering == STICKER) {
            k.lettering(c, text, x + size * 0.04f, y + size * 0.08f, size, Ink.mix(paper, 0xff2a1a12, 0.16f), Ink.mix(paper, 0xff2a1a12, 0.16f),
                    size * 0.34f, Paint.Align.CENTER, face);
            k.lettering(c, text, x, y, size, ink, 0xffffffff, size * 0.3f, Paint.Align.CENTER, face);
        } else if (lettering == NEON) {
            for (int g = 4; g >= 1; g--)
                k.lettering(c, text, x, y, size, 0x00000000, Ink.alpha(ink, 0.1f * (5 - g)), size * 0.06f * g, Paint.Align.CENTER, face);
            k.text(c, text, x, y, size, Ink.mix(ink, 0xffffffff, 0.65f), Paint.Align.CENTER, face);
        } else {
            k.text(c, text, x, y, size, ink, Paint.Align.CENTER, face);
        }
    }

    /** whether characters sit on the caption band */
    boolean seated() {
        return id.equals("mochi") || id.equals("strawberry") || id.equals("sleepy") || id.equals("garden") || id.equals("party");
    }

    /** a sticker about size print pixels across, turned by angle degrees, with its die-cut edge */
    static void decorate(Ink k, Canvas c, int type, float x, float y, float size, float angle, int colour, int paper) {
        c.save();
        c.translate(x, y);
        c.rotate(angle);
        c.scale(size / 100, size / 100);
        Sticker.die(k, c, type, colour, paper);
        c.restore();
    }
}
