package org.openpmca.boothlab;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;

/** The frames that come with the app, drawn at the print's own size so they stay sharp at any scale. */
final class Theme {
    final String id, name;
    final int paper, ink;
    final Typeface face;

    private Theme(String id, String name, int paper, int ink, Typeface face) {
        this.id = id; this.name = name; this.paper = paper; this.ink = ink; this.face = face;
    }

    static final Theme[] ALL = {
        new Theme("classic", "Classic", 0xfffbfaf6, 0xff2b2b2b, Typeface.DEFAULT_BOLD),
        new Theme("bubblegum", "Bubblegum", 0xffffd3e3, 0xffd6336c, Typeface.DEFAULT_BOLD),
        new Theme("film", "Film Strip", 0xff131313, 0xffffb340, Typeface.MONOSPACE),
        new Theme("confetti", "Confetti", 0xfffff8ec, 0xff3d3355, Typeface.DEFAULT_BOLD),
        new Theme("neon", "Neon Night", 0xff140f2e, 0xffff4fb3, Typeface.DEFAULT_BOLD),
        new Theme("clouds", "Kawaii Clouds", 0xffcdeeff, 0xff3f7fbf, Typeface.DEFAULT_BOLD),
        new Theme("retro", "Retro 70s", 0xfffff0d4, 0xff7a3b12, Typeface.SERIF),
        new Theme("starry", "Starry", 0xff2a1650, 0xffffd66b, Typeface.SERIF),
        new Theme("party", "Party", 0xffffe066, 0xff3b2a14, Typeface.DEFAULT_BOLD),
        new Theme("gold", "Gold", 0xfffffdf7, 0xffc19a3e, Typeface.SERIF),
    };

    static int indexOf(String id) {
        for (int i = 0; i < ALL.length; i++) if (ALL[i].id.equals(id)) return i;
        return -1;
    }

    /** the paper and anything under the photos */
    void back(Ink k, Canvas c, Layout l) {
        k.fill(c, 0, 0, l.w, l.h, paper);
        if (id.equals("clouds")) {
            k.fill(c, 0, l.h * 0.55f, l.w, l.h, 0xffe6f6ff);
        } else if (id.equals("retro")) {
            int[] bands = {0xffe8772e, 0xfff2a93b, 0xff8c4a1b};
            float u = Math.min(l.w, l.h) / 60f;
            for (int i = 0; i < 3; i++) k.fill(c, 0, l.caption[1] + (i + 0.6f) * u * 1.4f, l.w, l.caption[1] + (i + 1.6f) * u * 1.4f, bands[i]);
        } else if (id.equals("party")) {
            k.fill(c, 0, 0, l.w, l.h * 0.02f, 0xffff6b6b);
        }
        for (float[] h : l.holes) {
            float u = (h[2] - h[0]) / 100f;
            if (id.equals("classic") || id.equals("gold")) k.fill(c, h[0] + u * 0.8f, h[1] + u * 1.2f, h[2] + u * 0.8f, h[3] + u * 1.2f, 0x22000000);
            if (id.equals("retro")) k.round(c, h[0] - u * 1.6f, h[1] - u * 1.6f, h[2] + u * 1.6f, h[3] + u * 1.6f, u * 4, 0xff7a3b12);
            if (id.equals("bubblegum")) k.round(c, h[0] - u * 1.4f, h[1] - u * 1.4f, h[2] + u * 1.4f, h[3] + u * 1.4f, u * 3, 0xffffffff);
        }
    }

    /** decorations over the photos' edges and the margins */
    void front(Ink k, Canvas c, Layout l) {
        float u = Math.min(l.w, l.h) / 100f;
        Random r = new Random(id.hashCode() * 31 + l.id.hashCode());
        if (id.equals("bubblegum")) {
            for (int i = 0; i < 46; i++) {
                float x = r.next() * l.w, y = r.next() * l.h;
                if (inside(l, x, y, u * 3)) continue;
                decorate(k, c, Sticker.HEART, x, y, u * (3.5f + r.next() * 4), r.next() * 40 - 20, i % 3 == 0 ? 0xffffffff : 0xffff6fa3);
            }
        } else if (id.equals("film")) {
            boolean tall = l.h > l.w;
            float hole = u * 2.6f, step = hole * 2.2f;
            float length = tall ? l.h : l.w;
            for (float at = step / 2; at < length; at += step) {
                if (tall) {
                    k.round(c, u * 1.2f, at, u * 1.2f + hole * 0.8f, at + hole, u * 0.5f, 0xffe8e2d8);
                    k.round(c, l.w - u * 1.2f - hole * 0.8f, at, l.w - u * 1.2f, at + hole, u * 0.5f, 0xffe8e2d8);
                } else {
                    k.round(c, at, u * 1.0f, at + hole, u * 1.0f + hole * 0.8f, u * 0.5f, 0xffe8e2d8);
                }
            }
            k.text(c, "OPENPMCA 400  \u25b8 " + l.shots() + "A", tall ? u * 6 : u * 3, tall ? l.holes[0][1] - u * 1.2f : l.holes[0][1] - u * 0.9f,
                    u * 2.2f, 0xffff9f1c, Paint.Align.LEFT, Typeface.MONOSPACE);
        } else if (id.equals("confetti")) {
            int[] colours = {0xffff5c8a, 0xffffc93c, 0xff4dc9f6, 0xff69e08f, 0xffb388ff, 0xffff8a3d};
            for (int i = 0; i < 160; i++) {
                float x = r.next() * l.w, y = r.next() * l.h;
                if (inside(l, x, y, -u * 1.5f)) continue;
                int colour = colours[i % colours.length];
                if (i % 2 == 0) k.dot(c, x, y, u * (0.5f + r.next() * 0.8f), colour);
                else {
                    c.save();
                    c.translate(x, y);
                    c.rotate(r.next() * 180);
                    k.round(c, -u * 1.1f, -u * 0.35f, u * 1.1f, u * 0.35f, u * 0.2f, colour);
                    c.restore();
                }
            }
        } else if (id.equals("neon")) {
            for (int i = 0; i < l.holes.length; i++) {
                float[] h = l.holes[i];
                int glow = i % 2 == 0 ? 0xffff4fb3 : 0xff3de1ff;
                for (int g = 4; g >= 1; g--) k.outline(c, h[0], h[1], h[2], h[3], u * 1.5f, Ink.alpha(glow, 0.12f * (5 - g)), u * g * 0.9f);
                k.outline(c, h[0], h[1], h[2], h[3], u * 1.5f, 0xffffffff, u * 0.35f);
            }
            for (int i = 0; i < 40; i++) {
                float x = r.next() * l.w, y = r.next() * l.h;
                if (!inside(l, x, y, u * 2)) Sticker.sparkle(k, c, x, y, u * (0.5f + r.next() * 1.2f), i % 4 == 0 ? 0xff3de1ff : 0xffffffff);
            }
        } else if (id.equals("clouds")) {
            for (int i = 0; i < 14; i++) {
                float x = r.next() * l.w, y = r.next() * l.h;
                if (inside(l, x, y, u * 4)) continue;
                decorate(k, c, Sticker.CLOUD, x, y, u * (10 + r.next() * 10), 0, 0xffffffff);
            }
            float sx = l.w - u * 9, sy = u * 9;
            for (int i = 0; i < 10; i++) {
                c.save();
                c.translate(sx, sy);
                c.rotate(i * 36);
                k.round(c, u * 7, -u * 0.8f, u * 10, u * 0.8f, u * 0.8f, 0xffffc93c);
                c.restore();
            }
            k.dot(c, sx, sy, u * 6, 0xffffd34d);
            k.dot(c, sx - u * 2, sy - u * 1, u * 0.7f, 0xff5a3a1a);
            k.dot(c, sx + u * 2, sy - u * 1, u * 0.7f, 0xff5a3a1a);
            k.path.reset();
            k.path.moveTo(sx - u * 2, sy + u * 1.5f);
            k.path.quadTo(sx, sy + u * 3.4f, sx + u * 2, sy + u * 1.5f);
            k.trace(c, 0xff5a3a1a, u * 0.6f);
        } else if (id.equals("starry")) {
            for (int i = 0; i < 70; i++) {
                float x = r.next() * l.w, y = r.next() * l.h;
                if (inside(l, x, y, u)) continue;
                if (i % 5 == 0) Sticker.sparkle(k, c, x, y, u * (1.2f + r.next() * 1.6f), 0xffffd66b);
                else k.dot(c, x, y, u * (0.15f + r.next() * 0.35f), 0xddffffff);
            }
            decorate(k, c, Sticker.STAR, l.w - u * 7, u * 7, u * 9, 12, 0xffffd66b);
        } else if (id.equals("party")) {
            int[] colours = {0xffff6b6b, 0xff4dc9f6, 0xff69e08f, 0xffb388ff, 0xffff8a3d};
            float flag = u * 5;
            for (int i = 0; i * flag < l.w + flag; i++) {
                float x = i * flag, sag = (float) Math.sin(i * 0.5f) * u * 0.6f;
                k.path.reset();
                k.path.moveTo(x, u * 1.5f + sag);
                k.path.lineTo(x + flag, u * 1.5f + sag);
                k.path.lineTo(x + flag / 2, u * 6 + sag);
                k.path.close();
                k.shape(c, colours[i % colours.length]);
            }
            for (int i = 0; i < 18; i++) {
                float x = r.next() * l.w, y = l.h * 0.15f + r.next() * l.h * 0.85f;
                if (inside(l, x, y, u * 2)) continue;
                k.path.reset();
                k.path.moveTo(x, y);
                k.path.cubicTo(x + u * 2, y - u * 2, x + u * 3, y + u * 2, x + u * 5, y);
                k.trace(c, colours[i % colours.length], u * 0.6f);
            }
        } else if (id.equals("gold")) {
            k.outline(c, u * 2, u * 2, l.w - u * 2, l.h - u * 2, 0, 0xffc19a3e, u * 0.3f);
            k.outline(c, u * 2.8f, u * 2.8f, l.w - u * 2.8f, l.h - u * 2.8f, 0, 0xffc19a3e, u * 0.15f);
            for (float[] h : l.holes) k.outline(c, h[0] - u, h[1] - u, h[2] + u, h[3] + u, 0, 0xffc19a3e, u * 0.2f);
        }
    }

    /** whether a point is within margin of a photo (a negative margin keeps it off the photo's middle only) */
    static boolean inside(Layout l, float x, float y, float margin) {
        for (float[] h : l.holes)
            if (x > h[0] - margin && x < h[2] + margin && y > h[1] - margin && y < h[3] + margin) return true;
        return false;
    }

    /** a sticker about size print pixels across, turned by angle degrees */
    static void decorate(Ink k, Canvas c, int type, float x, float y, float size, float angle, int colour) {
        c.save();
        c.translate(x, y);
        c.rotate(angle);
        c.scale(size / 100, size / 100);
        Sticker.draw(k, c, type, colour);
        c.restore();
    }

    /** the same scatter every time, so a frame looks alike on screen and on paper */
    static final class Random {
        private long seed;
        Random(long seed) { this.seed = seed ^ 0x5DEECE66DL; }
        float next() {
            seed = (seed * 0x5DEECE66DL + 0xBL) & ((1L << 48) - 1);
            return (int) (seed >>> 24) / (float) (1 << 24);
        }
    }
}
