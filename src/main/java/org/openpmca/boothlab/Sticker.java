package org.openpmca.boothlab;

import android.graphics.Canvas;
import android.graphics.Paint;

/**
 * The stickers: BoothLab's own little characters and the things they like, drawn line-art style with
 * one warm outline, centred on the origin about 100 across. On a print each gets a white die-cut edge
 * and a soft shadow, like a sheet of real stickers.
 */
final class Sticker {
    static final String[] NAMES = {"Mochi", "Kuma", "Tama", "Piyo", "Tako", "Strawberry", "Cherries", "Bow", "Daisy",
            "Heart", "Star", "Sparkle", "Yay!", "Cute!", "Tape"};
    static final int MOCHI = 0, KUMA = 1, TAMA = 2, PIYO = 3, TAKO = 4, STRAWBERRY = 5, CHERRY = 6, BOW = 7, DAISY = 8,
            HEART = 9, STAR = 10, SPARKLE = 11, YAY = 12, CUTE = 13, TAPE = 14;
    /** the colours a sticker can take: soft pastels, then caramel and red */
    static final int[] COLOURS = {0xfffffbf5, 0xffffc2d1, 0xffffd2a8, 0xffffe58a, 0xffbfeed6, 0xffbfe0ff, 0xffdccbff,
            0xffd39a6a, 0xffff6b7f};
    static final int CREAM = 0, PINK = 1, PEACH = 2, BUTTER = 3, MINT = 4, SKY = 5, LILAC = 6, CARAMEL = 7, RED = 8;
    /** each sticker's first colour */
    static final int[] FIRST = {CREAM, CARAMEL, CREAM, BUTTER, PINK, RED, RED, PINK, CREAM, PINK, BUTTER, BUTTER, SKY, PINK, MINT};

    /** the outline every drawing shares */
    static final int LINE = 0xff4a3428;
    static final float W = 3.4f;
    private static final int BLUSH = 0x80ff8fa3, WHITE = 0xffffffff;

    private Sticker() {}

    /** a sticker as it sits on paper: shadow, white edge, then the drawing */
    static void die(Ink ink, Canvas c, int type, int colour, int paper) {
        if (type == TAPE) { draw(ink, c, type, colour, false); return; }
        c.save();
        c.translate(2.5f, 4);
        ink.cut = Ink.mix(paper, 0xff2a1a12, 0.16f);
        ink.cutWidth = 17;
        draw(ink, c, type, colour, false);
        c.restore();
        ink.cut = WHITE;
        ink.cutWidth = 15;
        draw(ink, c, type, colour, false);
        ink.cut = 0;
        draw(ink, c, type, colour, false);
    }

    static void draw(Ink ink, Canvas c, int type, int colour, boolean sleepy) {
        switch (type) {
            case MOCHI: case KUMA: case TAMA: case PIYO: case TAKO: character(ink, c, type, colour, true, sleepy); break;
            case STRAWBERRY: strawberry(ink, c, colour); break;
            case CHERRY: cherries(ink, c, colour); break;
            case BOW: bow(ink, c, colour); break;
            case DAISY: daisy(ink, c, colour, 1); break;
            case HEART: heart(ink, c, colour); break;
            case STAR: star(ink, c, 0, 0, 46, colour); break;
            case SPARKLE: sparkle(ink, c, -6, 4, 38, colour); sparkle(ink, c, 30, -30, 14, colour); break;
            case YAY: bubble(ink, c, "yay!", colour); break;
            case CUTE: bubble(ink, c, "cute!", colour); break;
            default: tape(ink, c, colour); break;
        }
    }

    // ------------------------------------------------------------------ helpers

    private static void blob(Ink ink, Canvas c, int fill) {
        ink.shape(c, fill);
        ink.trace(c, LINE, W);
    }

    private static void oval(Ink ink, Canvas c, float l, float t, float r, float b, int fill) {
        ink.rect.set(l, t, r, b);
        c.drawOval(ink.rect, ink.solid(fill));
        ink.rect.set(l, t, r, b);
        c.drawOval(ink.rect, ink.line(LINE, W));
    }

    private static void plainOval(Ink ink, Canvas c, float l, float t, float r, float b, int fill) {
        ink.rect.set(l, t, r, b);
        c.drawOval(ink.rect, ink.solid(fill));
    }

    /** two eyes with a glint, cheeks and a small mouth, centred on y */
    private static void face(Ink ink, Canvas c, float y, float apart, boolean sleepy, boolean cat) {
        for (int side = -1; side <= 1; side += 2) {
            float x = side * apart;
            if (sleepy) {
                ink.path.reset();
                ink.path.moveTo(x - 5, y - 1);
                ink.path.quadTo(x, y + 4, x + 5, y - 1);
                ink.trace(c, LINE, 2.6f);
            } else {
                ink.dot(c, x, y, 3.8f, LINE);
                ink.dot(c, x + 1.2f, y - 1.4f, 1.3f, WHITE);
            }
            plainOval(ink, c, x + side * 8 - 5, y + 6, x + side * 8 + 5, y + 11, BLUSH);
        }
        ink.path.reset();
        if (cat) {                                       // a cat's little w
            ink.path.moveTo(-5, y + 7);
            ink.path.quadTo(-2.5f, y + 11, 0, y + 7);
            ink.path.quadTo(2.5f, y + 11, 5, y + 7);
        } else {
            ink.path.moveTo(-3.5f, y + 7);
            ink.path.quadTo(0, y + 10.5f, 3.5f, y + 7);
        }
        ink.trace(c, LINE, 2.2f);
    }

    // ------------------------------------------------------------------ the characters

    /**
     * BoothLab's characters: Mochi the rice-cake bunny, Kuma the bear cub, Tama the patched cat,
     * Piyo the chick and Tako the octopus. Whole, they sit; otherwise only the head and paws show,
     * as if peeking over an edge.
     */
    static void character(Ink ink, Canvas c, int kind, int colour, boolean whole, boolean sleepy) {
        int body = COLOURS[colour];
        if (kind == PIYO) { piyo(ink, c, body, whole, sleepy); return; }
        if (kind == TAKO) { tako(ink, c, body, whole, sleepy); return; }
        float headY = whole ? -12 : 0;
        if (whole) {
            oval(ink, c, -27, 4, 27, 46, body);
            oval(ink, c, -24, 36, -8, 48, body);
            oval(ink, c, 8, 36, 24, 48, body);
            if (kind == MOCHI) oval(ink, c, 22, 26, 34, 38, body);           // a round tail
        }
        c.save();
        c.translate(0, headY);
        if (kind == MOCHI) {
            for (int side = -1; side <= 1; side += 2) {
                c.save();
                c.translate(side * 14, -30);
                c.rotate(side * 14);
                oval(ink, c, -8, -20, 8, 18, body);
                plainOval(ink, c, -3.5f, -14, 3.5f, 12, 0xffffc4cf);
                c.restore();
            }
            oval(ink, c, -34, -22, 34, 28, body);
            face(ink, c, 3, 13, sleepy, false);
        } else if (kind == KUMA) {
            for (int side = -1; side <= 1; side += 2) {
                ink.dot(c, side * 25, -19, 11, body);
                ink.ring(c, side * 25, -19, 11, LINE, W);
                ink.dot(c, side * 25, -19, 5, 0xfff3d5b5);
            }
            oval(ink, c, -33, -26, 33, 28, body);
            plainOval(ink, c, -13, 2, 13, 20, 0xfff6e4cf);
            plainOval(ink, c, -4, 5, 4, 10, LINE);
            face(ink, c, -3, 14, sleepy, false);
        } else {                                         // Tama
            for (int side = -1; side <= 1; side += 2) {
                ink.path.reset();
                ink.path.moveTo(side * 30, -10);
                ink.path.lineTo(side * 26, -40);
                ink.path.lineTo(side * 8, -24);
                ink.path.close();
                blob(ink, c, side < 0 ? 0xfff2a65a : body);
            }
            oval(ink, c, -34, -26, 34, 26, body);
            plainOval(ink, c, 4, -22, 26, -4, 0xfff2a65a);                    // the patch
            ink.rect.set(-34, -26, 34, 26);
            c.drawOval(ink.rect, ink.line(LINE, W));
            for (int side = -1; side <= 1; side += 2)
                for (int k = 0; k < 2; k++) ink.stroke(c, side * 26, 8 + k * 5, side * 40, 6 + k * 8, LINE, 1.8f);
            face(ink, c, 0, 13, sleepy, true);
        }
        c.restore();
        if (!whole) {                                     // paws over the edge
            oval(ink, c, -26, 22, -10, 34, body);
            oval(ink, c, 10, 22, 26, 34, body);
        }
    }

    private static void piyo(Ink ink, Canvas c, int body, boolean whole, boolean sleepy) {
        if (whole) {
            ink.stroke(c, -10, 40, -12, 48, 0xfff29b38, 4);
            ink.stroke(c, 10, 40, 12, 48, 0xfff29b38, 4);
        }
        ink.path.reset();                                 // the tuft
        ink.path.moveTo(-4, -30);
        ink.path.quadTo(-6, -44, 2, -42);
        ink.path.moveTo(2, -30);
        ink.path.quadTo(8, -42, 12, -36);
        ink.trace(c, LINE, 2.6f);
        oval(ink, c, -35, -32, 35, 40, body);
        for (int side = -1; side <= 1; side += 2) {
            ink.path.reset();
            ink.path.moveTo(side * 33, 4);
            ink.path.quadTo(side * 46, 12, side * 32, 22);
            blob(ink, c, body);
        }
        face(ink, c, 0, 14, sleepy, false);
        ink.path.reset();                                 // the beak, over the mouth
        ink.path.moveTo(-5, 4);
        ink.path.lineTo(5, 4);
        ink.path.lineTo(0, 10);
        ink.path.close();
        blob(ink, c, 0xfff29b38);
    }

    private static void tako(Ink ink, Canvas c, int body, boolean whole, boolean sleepy) {
        ink.path.reset();
        ink.path.moveTo(-32, 20);
        ink.path.cubicTo(-38, -38, 38, -38, 32, 20);
        if (whole) {                                      // four short legs
            for (int k = 0; k < 4; k++) {
                float x = 32 - k * 16;
                ink.path.quadTo(x - 2, 36, x - 8, 34);
                ink.path.quadTo(x - 12, 32, x - 16, 22);
            }
            ink.path.close();
        } else ink.path.close();
        blob(ink, c, body);
        plainOval(ink, c, -18, -22, -6, -14, 0xccffffff);
        face(ink, c, 2, 13, sleepy, false);
    }

    // ------------------------------------------------------------------ things

    private static void strawberry(Ink ink, Canvas c, int colour) {
        ink.path.reset();
        ink.path.moveTo(0, 44);
        ink.path.cubicTo(-30, 30, -42, -6, -30, -22);
        ink.path.cubicTo(-18, -36, 18, -36, 30, -22);
        ink.path.cubicTo(42, -6, 30, 30, 0, 44);
        blob(ink, c, COLOURS[colour]);
        float[][] seeds = {{-16, -8}, {0, -12}, {16, -8}, {-20, 8}, {-6, 4}, {8, 4}, {20, 8}, {-10, 20}, {6, 20}, {0, 32}};
        for (float[] s : seeds) plainOval(ink, c, s[0] - 2, s[1] - 3, s[0] + 2, s[1] + 3, 0xfffff2c4);
        ink.path.reset();
        for (int i = 0; i < 5; i++) {
            double a = Math.PI + Math.PI * i / 4;
            float x = (float) Math.cos(a) * 20, y = -30 + (float) Math.sin(a) * 9;
            if (i == 0) ink.path.moveTo(x, y); else ink.path.lineTo(x, y);
            ink.path.lineTo(x * 0.4f + (float) Math.cos(a + 0.4) * 6, -26);
        }
        ink.path.close();
        blob(ink, c, 0xff7cc46a);
        ink.stroke(c, 0, -32, 3, -44, LINE, W);
    }

    private static void cherries(Ink ink, Canvas c, int colour) {
        ink.path.reset();
        ink.path.moveTo(-18, 14);
        ink.path.quadTo(-6, -20, 8, -40);
        ink.path.moveTo(18, 20);
        ink.path.quadTo(14, -14, 8, -40);
        ink.trace(c, LINE, W);
        ink.path.reset();
        ink.path.moveTo(8, -40);
        ink.path.quadTo(30, -48, 36, -30);
        ink.path.quadTo(18, -26, 8, -40);
        blob(ink, c, 0xff7cc46a);
        for (float[] p : new float[][]{{-18, 26}, {18, 32}}) {
            ink.dot(c, p[0], p[1], 17, COLOURS[colour]);
            ink.ring(c, p[0], p[1], 17, LINE, W);
            plainOval(ink, c, p[0] - 10, p[1] - 10, p[0] - 3, p[1] - 3, 0xbfffffff);
        }
    }

    private static void bow(Ink ink, Canvas c, int colour) {
        int fill = COLOURS[colour];
        for (int side = -1; side <= 1; side += 2) {
            ink.path.reset();
            ink.path.moveTo(side * 6, 8);
            ink.path.lineTo(side * 22, 42);
            ink.path.lineTo(side * 14, 38);
            ink.path.lineTo(side * 8, 44);
            ink.path.lineTo(side * 1, 10);
            blob(ink, c, fill);
            ink.path.reset();
            ink.path.moveTo(0, 0);
            ink.path.cubicTo(side * 18, -36, side * 52, -30, side * 46, 0);
            ink.path.cubicTo(side * 52, 30, side * 18, 34, 0, 0);
            blob(ink, c, fill);
            ink.path.reset();
            ink.path.moveTo(side * 12, -4);
            ink.path.quadTo(side * 26, -6, side * 32, -14);
            ink.trace(c, Ink.alpha(LINE, 0.5f), 2);
        }
        oval(ink, c, -9, -10, 9, 10, Ink.mix(fill, 0xffd0607a, 0.25f));
    }

    static void daisy(Ink ink, Canvas c, int colour, float scale) {
        c.save();
        c.scale(scale, scale);
        for (int i = 0; i < 8; i++) {
            c.save();
            c.rotate(i * 45);
            oval(ink, c, -8, -44, 8, -12, COLOURS[colour]);
            c.restore();
        }
        oval(ink, c, -15, -15, 15, 15, 0xffffd05a);
        c.restore();
    }

    static void heart(Ink ink, Canvas c, int colour) {
        ink.path.reset();
        ink.path.moveTo(0, 40);
        ink.path.cubicTo(-28, 22, -46, 4, -46, -14);
        ink.path.cubicTo(-46, -32, -32, -42, -20, -42);
        ink.path.cubicTo(-10, -42, -3, -35, 0, -26);
        ink.path.cubicTo(3, -35, 10, -42, 20, -42);
        ink.path.cubicTo(32, -42, 46, -32, 46, -14);
        ink.path.cubicTo(46, 4, 28, 22, 0, 40);
        blob(ink, c, COLOURS[colour]);
        ink.path.reset();
        ink.path.moveTo(-32, -14);
        ink.path.quadTo(-32, -28, -20, -30);
        ink.trace(c, 0xccffffff, 4.5f);
    }

    static void star(Ink ink, Canvas c, float x, float y, float r, int colour) {
        ink.path.reset();
        for (int i = 0; i <= 10; i++) {
            double a = Math.PI / 5 * i - Math.PI / 2;
            float rad = i % 2 == 0 ? r : r * 0.48f;
            float px = x + (float) Math.cos(a) * rad, py = y + 4 + (float) Math.sin(a) * rad;
            if (i == 0) ink.path.moveTo(px, py); else ink.path.lineTo(px, py);
        }
        ink.path.close();
        blob(ink, c, colour < COLOURS.length && colour >= 0 ? COLOURS[colour] : colour);
    }

    /** a four-pointed twinkle; colour is an index into COLOURS, or a colour itself */
    static void sparkle(Ink ink, Canvas c, float x, float y, float r, int colour) {
        ink.path.reset();
        ink.path.moveTo(x, y - r);
        ink.path.quadTo(x + r * 0.16f, y - r * 0.16f, x + r, y);
        ink.path.quadTo(x + r * 0.16f, y + r * 0.16f, x, y + r);
        ink.path.quadTo(x - r * 0.16f, y + r * 0.16f, x - r, y);
        ink.path.quadTo(x - r * 0.16f, y - r * 0.16f, x, y - r);
        ink.path.close();
        boolean indexed = colour >= 0 && colour < COLOURS.length;
        ink.shape(c, indexed ? COLOURS[colour] : colour);
        if (indexed) ink.trace(c, LINE, Math.min(W, r * 0.12f));
    }

    private static void bubble(Ink ink, Canvas c, String word, int colour) {
        ink.path.reset();
        ink.path.moveTo(-44, -26);
        ink.path.lineTo(44, -26);
        ink.path.quadTo(52, -26, 52, -18);
        ink.path.lineTo(52, 12);
        ink.path.quadTo(52, 20, 44, 20);
        ink.path.lineTo(-6, 20);
        ink.path.lineTo(-22, 36);
        ink.path.lineTo(-20, 20);
        ink.path.lineTo(-44, 20);
        ink.path.quadTo(-52, 20, -52, 12);
        ink.path.lineTo(-52, -18);
        ink.path.quadTo(-52, -26, -44, -26);
        ink.path.close();
        blob(ink, c, COLOURS[colour]);
        ink.text(c, word, 0, 7, 26, LINE, Paint.Align.CENTER, Ink.BOLD);
    }

    /** a strip of washi tape: see-through, with torn ends and a few stripes */
    static void tape(Ink ink, Canvas c, int colour) {
        int fill = Ink.alpha(COLOURS[colour], 0.82f);
        ink.path.reset();
        ink.path.moveTo(-50, -13);
        for (int i = 0; i <= 4; i++) ink.path.lineTo(i % 2 == 0 ? -50 : -46, -13 + i * 6.5f);
        for (int i = 0; i <= 4; i++) ink.path.lineTo(i % 2 == 0 ? 50 : 46, 13 - i * 6.5f);
        ink.path.close();
        ink.shape(c, fill);
        for (int k = -3; k <= 3; k++) ink.stroke(c, k * 13 - 4, -12, k * 13 + 4, 12, 0x55ffffff, 4);
    }
}
