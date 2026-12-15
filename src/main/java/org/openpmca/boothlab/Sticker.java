package org.openpmca.boothlab;

import android.graphics.Canvas;
import android.graphics.Paint;

/**
 * The stickers: BoothLab's own little characters and the things they like, drawn line-art style with
 * one warm outline, centred on the origin about 100 across. On a print each gets a white die-cut edge
 * and a soft shadow, like a sheet of real stickers.
 */
final class Sticker {
    /** saved frames refer to stickers by number, so new ones only ever go on the end */
    static final String[] NAMES = {"Mochi", "Kuma", "Tama", "Piyo", "Tako", "Strawberry", "Cherries", "Bow", "Daisy",
            "Heart", "Star", "Sparkle", "Yay!", "Cute!", "Tape", "Crown", "Balloon", "Cake", "Boba", "Coffee", "Letter",
            "Grad cap", "Pumpkin", "Bat", "Snowflake", "Maple leaf", "Sakura", "Shell", "Pixel heart"};
    static final int MOCHI = 0, KUMA = 1, TAMA = 2, PIYO = 3, TAKO = 4, STRAWBERRY = 5, CHERRY = 6, BOW = 7, DAISY = 8,
            HEART = 9, STAR = 10, SPARKLE = 11, YAY = 12, CUTE = 13, TAPE = 14, CROWN = 15, BALLOON = 16, CAKE = 17,
            BOBA = 18, COFFEE = 19, LETTER = 20, CAP = 21, PUMPKIN = 22, BAT = 23, SNOWFLAKE = 24, LEAF = 25, SAKURA = 26,
            SHELL = 27, PIXEL = 28;
    /** the order the decorator lists them in */
    static final int[] ORDER = {MOCHI, KUMA, TAMA, PIYO, TAKO, HEART, STAR, SPARKLE, CROWN, BOW, STRAWBERRY, CHERRY, DAISY,
            SAKURA, LEAF, BALLOON, CAKE, BOBA, COFFEE, LETTER, CAP, PUMPKIN, BAT, SNOWFLAKE, SHELL, PIXEL, YAY, CUTE, TAPE};
    /** the colours a sticker can take */
    static final int[] COLOURS = {0xfffffbf5, 0xffffc2d1, 0xffffd2a8, 0xffffe58a, 0xffbfeed6, 0xffbfe0ff, 0xffdccbff,
            0xffd39a6a, 0xffff6b7f, 0xffff9d4d, 0xff8f73d6, 0xff3f4f8f, 0xfff2c14e, 0xff8fd27a, 0xffdfe4ee, 0xff3a3340,
            0xffc9a27e};
    static final int CREAM = 0, PINK = 1, PEACH = 2, BUTTER = 3, MINT = 4, SKY = 5, LILAC = 6, CARAMEL = 7, RED = 8,
            ORANGE = 9, PURPLE = 10, NAVY = 11, GOLD = 12, GREEN = 13, SILVER = 14, INK = 15, TEA = 16;
    /** each sticker's first colour */
    static final int[] FIRST = {CREAM, CARAMEL, CREAM, BUTTER, PINK, RED, RED, PINK, CREAM, PINK, BUTTER, BUTTER, SKY, PINK,
            MINT, GOLD, PINK, CREAM, TEA, CREAM, CREAM, NAVY, ORANGE, PURPLE, SKY, ORANGE, PINK, PEACH, RED};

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
            case TAPE: tape(ink, c, colour); break;
            case CROWN: crown(ink, c, colour); break;
            case BALLOON: balloon(ink, c, colour); break;
            case CAKE: cake(ink, c, colour); break;
            case BOBA: boba(ink, c, colour); break;
            case COFFEE: coffee(ink, c, colour); break;
            case LETTER: letter(ink, c, colour); break;
            case CAP: cap(ink, c, colour); break;
            case PUMPKIN: pumpkin(ink, c, colour); break;
            case BAT: bat(ink, c, colour); break;
            case SNOWFLAKE: snowflake(ink, c, colour); break;
            case LEAF: leaf(ink, c, colour); break;
            case SAKURA: sakura(ink, c, colour); break;
            case SHELL: shell(ink, c, colour); break;
            default: pixelHeart(ink, c, colour); break;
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

    // ------------------------------------------------------------------ more things

    private static void crown(Ink ink, Canvas c, int colour) {
        ink.path.reset();
        ink.path.moveTo(-42, 26);
        ink.path.lineTo(-46, -22);
        ink.path.lineTo(-22, 2);
        ink.path.lineTo(0, -32);
        ink.path.lineTo(22, 2);
        ink.path.lineTo(46, -22);
        ink.path.lineTo(42, 26);
        ink.path.close();
        blob(ink, c, COLOURS[colour]);
        ink.round(c, -42, 20, 42, 32, 5, Ink.mix(COLOURS[colour], 0xff8a5a1a, 0.25f));
        ink.outline(c, -42, 20, 42, 32, 5, LINE, W);
        for (float[] j : new float[][]{{0, -32, 6, 0xffff6b7f}, {-46, -22, 5, 0xff7cc7f0}, {46, -22, 5, 0xff7cc7f0}, {-20, 26, 4, 0xffff6b7f}, {20, 26, 4, 0xffff6b7f}}) {
            ink.dot(c, j[0], j[1], j[2], (int) j[3]);
            ink.ring(c, j[0], j[1], j[2], LINE, 2.4f);
        }
    }

    private static void balloon(Ink ink, Canvas c, int colour) {
        ink.path.reset();
        ink.path.moveTo(0, 22);
        ink.path.quadTo(-8, 34, 2, 42);
        ink.path.quadTo(10, 48, 2, 52);
        ink.trace(c, LINE, 2.4f);
        oval(ink, c, -28, -46, 28, 18, COLOURS[colour]);
        ink.path.reset();
        ink.path.moveTo(-6, 26);
        ink.path.lineTo(6, 26);
        ink.path.lineTo(0, 17);
        ink.path.close();
        blob(ink, c, COLOURS[colour]);
        plainOval(ink, c, -18, -36, -8, -20, 0xb3ffffff);
    }

    private static void cake(Ink ink, Canvas c, int colour) {
        ink.round(c, -40, -6, 40, 38, 8, COLOURS[colour]);
        ink.outline(c, -40, -6, 40, 38, 8, LINE, W);
        ink.path.reset();                                 // pink icing, dripping
        ink.path.moveTo(-40, 4);
        ink.path.lineTo(-40, -4);
        ink.path.quadTo(-40, -10, -34, -10);
        ink.path.lineTo(34, -10);
        ink.path.quadTo(40, -10, 40, -4);
        ink.path.lineTo(40, 8);
        for (int i = 0; i < 5; i++) {
            float x = 40 - i * 16;
            ink.path.quadTo(x - 4, 18, x - 8, 8);
            ink.path.quadTo(x - 12, 0, x - 16, 8);
        }
        ink.path.close();
        blob(ink, c, 0xffff9fb8);
        ink.round(c, -3, -36, 3, -10, 2, 0xff9fd8ff);
        ink.outline(c, -3, -36, 3, -10, 2, LINE, 2.4f);
        ink.path.reset();                                 // the flame
        ink.path.moveTo(0, -52);
        ink.path.quadTo(8, -42, 0, -38);
        ink.path.quadTo(-8, -42, 0, -52);
        blob(ink, c, 0xffffc84d);
        for (int i = 0; i < 3; i++) ink.dot(c, -20 + i * 20, 26, 3, 0xffff6b7f);
    }

    private static void boba(Ink ink, Canvas c, int colour) {
        ink.stroke(c, 6, -54, 12, -20, 0xffff8fb1, 8);
        ink.stroke(c, 6, -54, 12, -20, LINE, 1.6f);
        ink.path.reset();
        ink.path.moveTo(-28, -20);
        ink.path.lineTo(28, -20);
        ink.path.lineTo(22, 44);
        ink.path.quadTo(21, 48, 16, 48);
        ink.path.lineTo(-16, 48);
        ink.path.quadTo(-21, 48, -22, 44);
        ink.path.close();
        blob(ink, c, COLOURS[colour]);
        for (int i = 0; i < 6; i++) ink.dot(c, -14 + (i % 3) * 14, 30 + (i / 3) * 9, 4.5f, 0xff4a3428);
        ink.round(c, -32, -28, 32, -18, 5, 0xffffffff);
        ink.outline(c, -32, -28, 32, -18, 5, LINE, W);
        face(ink, c, 4, 11, false, false);
    }

    private static void coffee(Ink ink, Canvas c, int colour) {
        for (int k = -1; k <= 1; k += 2) {
            ink.path.reset();
            ink.path.moveTo(k * 8, -26);
            ink.path.quadTo(k * 8 + 6, -36, k * 8, -44);
            ink.path.quadTo(k * 8 - 6, -52, k * 8, -58);
            ink.trace(c, Ink.alpha(LINE, 0.6f), 2.6f);
        }
        ink.ring(c, 32, 4, 11, LINE, W + 7);
        ink.ring(c, 32, 4, 11, COLOURS[colour], 7);
        ink.round(c, -32, -20, 30, 36, 12, COLOURS[colour]);
        ink.outline(c, -32, -20, 30, 36, 12, LINE, W);
        face(ink, c, 6, 11, false, false);
    }

    private static void letter(Ink ink, Canvas c, int colour) {
        ink.round(c, -46, -30, 46, 32, 5, COLOURS[colour]);
        ink.path.reset();
        ink.path.moveTo(-44, -28);
        ink.path.lineTo(0, 6);
        ink.path.lineTo(44, -28);
        ink.trace(c, LINE, 2.6f);
        ink.outline(c, -46, -30, 46, 32, 5, LINE, W);
        c.save();
        c.translate(0, 6);
        c.scale(0.32f, 0.32f);
        heart(ink, c, RED);
        c.restore();
    }

    private static void cap(Ink ink, Canvas c, int colour) {
        int fill = COLOURS[colour];
        ink.path.reset();
        ink.path.moveTo(-26, 0);
        ink.path.lineTo(-24, 22);
        ink.path.quadTo(0, 32, 24, 22);
        ink.path.lineTo(26, 0);
        ink.path.close();
        blob(ink, c, fill);
        ink.path.reset();
        ink.path.moveTo(0, -30);
        ink.path.lineTo(50, -8);
        ink.path.lineTo(0, 14);
        ink.path.lineTo(-50, -8);
        ink.path.close();
        blob(ink, c, fill);
        ink.path.reset();                                 // the tassel
        ink.path.moveTo(0, -8);
        ink.path.lineTo(34, 0);
        ink.path.lineTo(36, 24);
        ink.trace(c, 0xfff2c14e, 3.4f);
        ink.round(c, 32, 22, 40, 36, 3, 0xfff2c14e);
        ink.dot(c, 0, -8, 4, 0xfff2c14e);
    }

    private static void pumpkin(Ink ink, Canvas c, int colour) {
        int fill = COLOURS[colour];
        ink.path.reset();
        ink.path.moveTo(0, -30);
        ink.path.quadTo(2, -40, 8, -46);
        ink.trace(c, 0xff6a8f3a, 6);
        oval(ink, c, -44, -28, -2, 36, fill);
        oval(ink, c, 2, -28, 44, 36, fill);
        oval(ink, c, -24, -32, 24, 38, fill);
        face(ink, c, 2, 11, false, false);
    }

    private static void bat(Ink ink, Canvas c, int colour) {
        int fill = COLOURS[colour];
        for (int side = -1; side <= 1; side += 2) {
            ink.path.reset();
            ink.path.moveTo(side * 12, -10);
            ink.path.quadTo(side * 40, -34, side * 54, -8);
            ink.path.quadTo(side * 44, -6, side * 42, 4);
            ink.path.quadTo(side * 32, -2, side * 28, 10);
            ink.path.quadTo(side * 20, 2, side * 12, 10);
            ink.path.close();
            blob(ink, c, fill);
            ink.path.reset();
            ink.path.moveTo(side * 6, -16);
            ink.path.lineTo(side * 14, -30);
            ink.path.lineTo(side * 18, -12);
            ink.path.close();
            blob(ink, c, fill);
        }
        oval(ink, c, -18, -22, 18, 16, fill);
        ink.dot(c, -7, -4, 3.4f, 0xffffffff);
        ink.dot(c, 7, -4, 3.4f, 0xffffffff);
    }

    private static void snowflake(Ink ink, Canvas c, int colour) {
        int fill = COLOURS[colour];
        for (int pass = 0; pass < 2; pass++) {
            int col = pass == 0 ? LINE : fill;
            float w = pass == 0 ? 10 : 6;
            for (int i = 0; i < 6; i++) {
                c.save();
                c.rotate(i * 60);
                ink.stroke(c, 0, 0, 0, -44, col, w);
                ink.stroke(c, 0, -26, -10, -36, col, w);
                ink.stroke(c, 0, -26, 10, -36, col, w);
                c.restore();
            }
        }
        ink.dot(c, 0, 0, 6, fill);
    }

    private static void leaf(Ink ink, Canvas c, int colour) {
        ink.path.reset();
        float[][] p = {{0, -48}, {10, -24}, {30, -34}, {24, -12}, {46, -6}, {26, 6}, {32, 22}, {8, 16}, {0, 30}, {-8, 16},
                {-32, 22}, {-26, 6}, {-46, -6}, {-24, -12}, {-30, -34}, {-10, -24}};
        ink.path.moveTo(p[0][0], p[0][1]);
        for (int i = 1; i < p.length; i++) ink.path.lineTo(p[i][0], p[i][1]);
        ink.path.close();
        blob(ink, c, COLOURS[colour]);
        ink.stroke(c, 0, 46, 0, -36, LINE, 2.6f);
        ink.stroke(c, 0, 4, 26, -18, Ink.alpha(LINE, 0.5f), 2);
        ink.stroke(c, 0, 4, -26, -18, Ink.alpha(LINE, 0.5f), 2);
    }

    static void sakura(Ink ink, Canvas c, int colour) {
        for (int i = 0; i < 5; i++) {
            c.save();
            c.rotate(i * 72);
            ink.path.reset();
            ink.path.moveTo(0, -6);
            ink.path.cubicTo(-22, -20, -16, -44, -5, -44);
            ink.path.lineTo(0, -38);
            ink.path.lineTo(5, -44);
            ink.path.cubicTo(16, -44, 22, -20, 0, -6);
            blob(ink, c, COLOURS[colour]);
            c.restore();
        }
        for (int i = 0; i < 5; i++) {
            double a = Math.PI * 2 * i / 5 - Math.PI / 2;
            ink.dot(c, (float) Math.cos(a) * 9, (float) Math.sin(a) * 9, 2.6f, 0xffe0567a);
        }
        ink.dot(c, 0, 0, 4, 0xffffd05a);
    }

    private static void shell(Ink ink, Canvas c, int colour) {
        ink.path.reset();
        ink.path.moveTo(0, 34);
        ink.path.lineTo(-40, -6);
        ink.path.quadTo(-30, -40, 0, -42);
        ink.path.quadTo(30, -40, 40, -6);
        ink.path.close();
        blob(ink, c, COLOURS[colour]);
        for (int k = -2; k <= 2; k++) ink.stroke(c, 0, 30, k * 15, -36 + Math.abs(k) * 6, Ink.alpha(LINE, 0.55f), 2.2f);
        ink.round(c, -12, 28, 12, 40, 5, COLOURS[colour]);
        ink.outline(c, -12, 28, 12, 40, 5, LINE, W);
    }

    private static void pixelHeart(Ink ink, Canvas c, int colour) {
        String[] rows = {".XX.XX.", "XXXXXXX", "XXXXXXX", ".XXXXX.", "..XXX..", "...X..."};
        float s = 12, x0 = -3.5f * s, y0 = -3 * s;
        for (int y = 0; y < rows.length; y++)
            for (int x = 0; x < 7; x++)
                if (rows[y].charAt(x) == 'X') ink.fill(c, x0 + x * s, y0 + y * s, x0 + (x + 1) * s + 0.5f, y0 + (y + 1) * s + 0.5f, COLOURS[colour]);
        ink.fill(c, x0 + s, y0 + s, x0 + 2 * s, y0 + 2 * s, 0xccffffff);
    }
}
