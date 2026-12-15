package org.openpmca.boothlab;

import android.graphics.Canvas;

/** The stickers, each drawn centred on the origin about 100 across. */
final class Sticker {
    static final String[] NAMES = {"Heart", "Star", "Sparkle", "Flower", "Bow", "Crown", "Smile", "Cloud", "Bolt", "Note",
            "Cat ears", "Shades"};
    static final int HEART = 0, STAR = 1, SPARKLE = 2, FLOWER = 3, BOW = 4, CROWN = 5, SMILE = 6, CLOUD = 7, BOLT = 8,
            NOTE = 9, EARS = 10, SHADES = 11;
    /** the colours a sticker can take */
    static final int[] COLOURS = {0xffff5c8a, 0xffffc93c, 0xff7ad7f0, 0xffb388ff, 0xff69e08f, 0xffffffff, 0xff1d1d27, 0xffff8a3d};
    /** each sticker's first colour */
    static final int[] FIRST = {0, 1, 1, 0, 0, 1, 1, 5, 1, 3, 6, 6};

    private Sticker() {}

    static void draw(Ink ink, Canvas c, int type, int colour) {
        switch (type) {
            case HEART: heart(ink, c, colour); break;
            case STAR: star(ink, c, 50, 21, colour); break;
            case SPARKLE: sparkle(ink, c, 0, 0, 50, colour); sparkle(ink, c, 36, -34, 16, colour); break;
            case FLOWER: flower(ink, c, colour); break;
            case BOW: bow(ink, c, colour); break;
            case CROWN: crown(ink, c, colour); break;
            case SMILE: smile(ink, c, colour); break;
            case CLOUD: cloud(ink, c, colour); break;
            case BOLT: bolt(ink, c, colour); break;
            case NOTE: note(ink, c, colour); break;
            case EARS: ears(ink, c, colour); break;
            default: shades(ink, c, colour); break;
        }
    }

    static void heart(Ink ink, Canvas c, int colour) {
        ink.path.reset();
        ink.path.moveTo(0, 44);
        ink.path.cubicTo(-30, 22, -52, 4, -52, -18);
        ink.path.cubicTo(-52, -38, -36, -48, -22, -48);
        ink.path.cubicTo(-10, -48, -2, -40, 0, -30);
        ink.path.cubicTo(2, -40, 10, -48, 22, -48);
        ink.path.cubicTo(36, -48, 52, -38, 52, -18);
        ink.path.cubicTo(52, 4, 30, 22, 0, 44);
        ink.shape(c, colour);
        ink.dot(c, -26, -24, 8, 0x66ffffff);
    }

    static void star(Ink ink, Canvas c, float r, float inner, int colour) {
        ink.path.reset();
        for (int i = 0; i < 10; i++) {
            double a = Math.PI / 5 * i - Math.PI / 2;
            float rad = i % 2 == 0 ? r : inner;
            float x = (float) Math.cos(a) * rad, y = (float) Math.sin(a) * rad + 4;
            if (i == 0) ink.path.moveTo(x, y); else ink.path.lineTo(x, y);
        }
        ink.path.close();
        ink.shape(c, colour);
    }

    static void sparkle(Ink ink, Canvas c, float x, float y, float r, int colour) {
        ink.path.reset();
        ink.path.moveTo(x, y - r);
        ink.path.quadTo(x + r * 0.12f, y - r * 0.12f, x + r, y);
        ink.path.quadTo(x + r * 0.12f, y + r * 0.12f, x, y + r);
        ink.path.quadTo(x - r * 0.12f, y + r * 0.12f, x - r, y);
        ink.path.quadTo(x - r * 0.12f, y - r * 0.12f, x, y - r);
        ink.shape(c, colour);
    }

    private static void flower(Ink ink, Canvas c, int colour) {
        for (int i = 0; i < 5; i++) {
            double a = Math.PI * 2 / 5 * i - Math.PI / 2;
            ink.dot(c, (float) Math.cos(a) * 26, (float) Math.sin(a) * 26, 22, colour);
        }
        ink.dot(c, 0, 0, 16, 0xffffd34d);
    }

    private static void bow(Ink ink, Canvas c, int colour) {
        for (int side = -1; side <= 1; side += 2) {
            ink.path.reset();
            ink.path.moveTo(0, 0);
            ink.path.cubicTo(side * 20, -40, side * 56, -34, side * 50, 0);
            ink.path.cubicTo(side * 56, 34, side * 20, 40, 0, 0);
            ink.shape(c, colour);
            ink.path.reset();
            ink.path.moveTo(side * 6, 6);
            ink.path.lineTo(side * 26, 46);
            ink.path.lineTo(side * 14, 44);
            ink.path.lineTo(side * 2, 10);
            ink.shape(c, colour);
        }
        ink.round(c, -10, -12, 10, 12, 6, Ink.mix(colour, 0xff000000, 0.2f));
    }

    private static void crown(Ink ink, Canvas c, int colour) {
        ink.path.reset();
        ink.path.moveTo(-46, 30);
        ink.path.lineTo(-50, -26);
        ink.path.lineTo(-24, 0);
        ink.path.lineTo(0, -36);
        ink.path.lineTo(24, 0);
        ink.path.lineTo(50, -26);
        ink.path.lineTo(46, 30);
        ink.path.close();
        ink.shape(c, colour);
        ink.round(c, -46, 24, 46, 38, 4, Ink.mix(colour, 0xff000000, 0.18f));
        ink.dot(c, 0, -36, 7, 0xffff5c8a);
        ink.dot(c, -50, -26, 6, 0xff7ad7f0);
        ink.dot(c, 50, -26, 6, 0xff7ad7f0);
    }

    private static void smile(Ink ink, Canvas c, int colour) {
        ink.dot(c, 0, 0, 46, colour);
        int dark = 0xff3a2a1a;
        ink.dot(c, -16, -12, 6, dark);
        ink.dot(c, 16, -12, 6, dark);
        ink.path.reset();
        ink.path.moveTo(-22, 8);
        ink.path.quadTo(0, 34, 22, 8);
        ink.trace(c, dark, 6);
        ink.dot(c, -28, 10, 7, 0x55ff5c8a);
        ink.dot(c, 28, 10, 7, 0x55ff5c8a);
    }

    static void cloud(Ink ink, Canvas c, int colour) {
        ink.dot(c, -24, 8, 22, colour);
        ink.dot(c, 4, -6, 30, colour);
        ink.dot(c, 30, 8, 20, colour);
        ink.round(c, -46, 8, 50, 30, 11, colour);
    }

    private static void bolt(Ink ink, Canvas c, int colour) {
        ink.path.reset();
        ink.path.moveTo(10, -50);
        ink.path.lineTo(-30, 8);
        ink.path.lineTo(-2, 8);
        ink.path.lineTo(-12, 50);
        ink.path.lineTo(30, -10);
        ink.path.lineTo(2, -10);
        ink.path.close();
        ink.shape(c, colour);
    }

    private static void note(Ink ink, Canvas c, int colour) {
        ink.path.reset();
        ink.path.moveTo(-16, 26);
        ink.path.lineTo(-16, -34);
        ink.path.lineTo(34, -46);
        ink.path.lineTo(34, 14);
        ink.trace(c, colour, 8);
        ink.stroke(c, -16, -24, 34, -36, colour, 12);
        ink.rect.set(-40, 14, -10, 38);
        c.drawOval(ink.rect, ink.solid(colour));
        ink.rect.set(10, 2, 40, 26);
        c.drawOval(ink.rect, ink.solid(colour));
    }

    private static void ears(Ink ink, Canvas c, int colour) {
        for (int side = -1; side <= 1; side += 2) {
            ink.path.reset();
            ink.path.moveTo(side * 14, 20);
            ink.path.lineTo(side * 38, -40);
            ink.path.lineTo(side * 56, 20);
            ink.path.close();
            ink.shape(c, colour);
            ink.path.reset();
            ink.path.moveTo(side * 24, 14);
            ink.path.lineTo(side * 38, -22);
            ink.path.lineTo(side * 48, 14);
            ink.path.close();
            ink.shape(c, 0xffffa6c1);
        }
        ink.round(c, -60, 16, 60, 28, 6, colour);
    }

    private static void shades(Ink ink, Canvas c, int colour) {
        ink.round(c, -52, -18, -6, 16, 12, colour);
        ink.round(c, 6, -18, 52, 16, 12, colour);
        ink.stroke(c, -8, -10, 8, -10, colour, 6);
        ink.stroke(c, -52, -12, -62, -18, colour, 5);
        ink.stroke(c, 52, -12, 62, -18, colour, 5);
        ink.stroke(c, -42, -10, -30, 4, 0x66ffffff, 4);
        ink.stroke(c, 16, -10, 28, 4, 0x66ffffff, 4);
    }
}
