package org.openpmca.boothlab;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;

/**
 * The frames that come with the app, in collections. Each is composed from the same kit: a paper
 * and its pattern, how the photos are held (a white mat, a border, tape, stamp edges), a few clusters
 * of stickers placed by hand at the corners of the photos, BoothLab's characters sitting on the
 * caption band, and sometimes one larger piece (bunting, a branch, the sea). Drawn at the print's own
 * size, so it stays sharp at any scale.
 */
final class Theme {
    static final String[] COLLECTIONS = {"Cute", "Cool", "Classic", "Seasons", "Celebrate"};
    static final int CUTE = 0, COOL = 1, CLASSIC = 2, SEASONS = 3, CELEBRATE = 4;

    /** how the caption is lettered */
    static final int PLAIN = 0, STICKER = 1, NEON = 2;
    /** patterns on the paper */
    static final int NONE = 0, GINGHAM = 1, DOTS = 2, STRIPES = 3, CHECKER = 4;
    /** how the photos are held */
    static final int MAT = 0, SHADOW = 1, BORDER = 2, BARE = 3, STAMP = 4;
    /** the larger pieces */
    static final int FILM = 1, GLOW = 2, NIGHT = 3, DAISIES = 4, BUNTING = 5, SUNBURST = 6, GOLD_LINES = 7, Y2K = 8,
            ARCADE = 9, SYNTH = 10, MONO = 11, NEWS = 12, POSTMARK = 13, BRANCH = 14, BEACH = 15, SNOW = 16, LACE = 17,
            MOON = 18, FIREWORKS = 19;
    /** what the first character wears */
    static final int HATLESS = 0, PARTY_HAT = 1, GRAD_CAP = 2, SCARF = 3, ASLEEP = 4;
    /** where a cluster of stickers is placed: the corners of the photos, or of the page */
    static final int PHOTOS_TL = 0, PHOTOS_TR = 1, PHOTOS_BL = 2, PHOTOS_BR = 3, PAGE_TL = 4, PAGE_TR = 5, PAGE_BL = 6, PAGE_BR = 7;

    final String id, name;
    final int collection, paper, ink, lettering;
    final Typeface face;
    int pattern = NONE, patternColour;
    float patternSize;
    int mat = MAT, matColour = 0xffffffff;
    int tapeA = -1, tapeB = -1;
    int[] seat;
    int hat = HATLESS;
    /** each {where, sticker, colour, dx, dy, size, angle}, in hundredths of the print's short side */
    float[][] clusters = {};
    int extra;

    private Theme(String id, String name, int collection, int paper, int ink, Typeface face, int lettering) {
        this.id = id; this.name = name; this.collection = collection; this.paper = paper; this.ink = ink;
        this.face = face; this.lettering = lettering;
    }

    private Theme pattern(int type, int colour, float size) { pattern = type; patternColour = colour; patternSize = size; return this; }
    private Theme mat(int type, int colour) { mat = type; matColour = colour; return this; }
    private Theme tape(int a, int b) { tapeA = a; tapeB = b; return this; }
    private Theme seat(int a, int colourA, int b, int colourB) { seat = new int[]{a, colourA, b, colourB}; return this; }
    private Theme hat(int h) { hat = h; return this; }
    private Theme stickers(float[]... c) { clusters = c; return this; }
    private Theme extra(int e) { extra = e; return this; }

    private static float[] at(int where, int sticker, int colour, float dx, float dy, float size, float angle) {
        return new float[]{where, sticker, colour, dx, dy, size, angle};
    }

    private static final Typeface SANS = Typeface.DEFAULT_BOLD, SERIF = Typeface.SERIF, MONOSPACE = Typeface.MONOSPACE;

    /** saved frames refer to themes by id, so ids never change */
    static final Theme[] ALL = {
        // Cute
        new Theme("mochi", "Mochi Picnic", CUTE, 0xfffff6ea, 0xffe0567a, SANS, STICKER).pattern(GINGHAM, 0x2eff7f9f, 4.2f)
                .tape(Sticker.PINK, Sticker.MINT).seat(Sticker.MOCHI, Sticker.CREAM, Sticker.KUMA, Sticker.CARAMEL)
                .stickers(at(PHOTOS_BR, Sticker.DAISY, Sticker.CREAM, -1, -3, 7, 12)),
        new Theme("strawberry", "Strawberry Milk", CUTE, 0xffffe4eb, 0xffd8405f, SANS, STICKER).pattern(DOTS, 0xffffffff, 6)
                .seat(Sticker.MOCHI, Sticker.PINK, Sticker.CHERRY, Sticker.RED)
                .stickers(at(PHOTOS_TR, Sticker.STRAWBERRY, Sticker.RED, -2, 2, 11, 18), at(PHOTOS_TR, Sticker.STRAWBERRY, Sticker.RED, -9.5f, -0.5f, 8, -14),
                        at(PHOTOS_TR, Sticker.DAISY, Sticker.CREAM, 1, 9, 6, 0), at(PHOTOS_TL, Sticker.BOW, Sticker.PINK, 3, 1, 11, -12)),
        new Theme("sleepy", "Sleepy Clouds", CUTE, 0xffcfe6fb, 0xff4a6fa5, SANS, STICKER).extra(NIGHT)
                .seat(Sticker.KUMA, Sticker.CARAMEL, -1, 0).hat(ASLEEP),
        new Theme("garden", "Piyo Garden", CUTE, 0xffeaf6e4, 0xff4c8f4a, SANS, STICKER).pattern(GINGHAM, 0x2a6cbf5f, 3.2f).extra(DAISIES)
                .seat(Sticker.PIYO, Sticker.BUTTER, Sticker.PIYO, Sticker.BUTTER),
        new Theme("boba", "Boba Time", CUTE, 0xfff6ead9, 0xff8a5a3a, SANS, STICKER).pattern(DOTS, 0x2e4a3428, 5)
                .tape(Sticker.TEA, Sticker.PINK).seat(Sticker.KUMA, Sticker.CARAMEL, Sticker.BOBA, Sticker.TEA)
                .stickers(at(PHOTOS_TR, Sticker.BOBA, Sticker.PINK, -3, 4, 12, 14), at(PHOTOS_TR, Sticker.HEART, Sticker.PINK, -12, -1, 6, -10)),
        new Theme("cafe", "Kitty Café", CUTE, 0xffe8f5ee, 0xff3f7f6a, SANS, STICKER).pattern(CHECKER, 0x1f3f7f6a, 4)
                .seat(Sticker.TAMA, Sticker.CREAM, Sticker.COFFEE, Sticker.CREAM)
                .stickers(at(PHOTOS_TL, Sticker.COFFEE, Sticker.PINK, 3, 3, 11, -12), at(PHOTOS_TL, Sticker.SPARKLE, Sticker.BUTTER, 11, -1, 6, 0)),
        // Cool
        new Theme("neon", "Neon Night", COOL, 0xff151033, 0xffff5fbf, SANS, NEON).mat(BARE, 0).extra(GLOW),
        new Theme("film", "Film Strip", COOL, 0xff151311, 0xffffb340, MONOSPACE, PLAIN).mat(BARE, 0).extra(FILM),
        new Theme("y2k", "Y2K Chrome", COOL, 0xffe9e6f7, 0xff6b5bd6, SANS, STICKER).mat(BORDER, 0xffcfd6e6).extra(Y2K)
                .stickers(at(PHOTOS_TR, Sticker.SPARKLE, Sticker.SILVER, -2, 2, 13, 0), at(PHOTOS_TR, Sticker.STAR, Sticker.SKY, -12, -2, 6, 12),
                        at(PHOTOS_BL, Sticker.SPARKLE, Sticker.LILAC, 4, -2, 9, 0), at(PHOTOS_BR, Sticker.HEART, Sticker.SILVER, -4, -3, 8, 12)),
        new Theme("arcade", "Arcade", COOL, 0xff0d0d1a, 0xff7cf5ff, MONOSPACE, PLAIN).mat(BORDER, 0xff7cf5ff).extra(ARCADE)
                .stickers(at(PHOTOS_BR, Sticker.PIXEL, Sticker.RED, -4, -4, 9, 0)),
        new Theme("synth", "Synthwave", COOL, 0xff1a0f33, 0xffff7ad9, SANS, NEON).mat(BORDER, 0xffff7ad9).extra(SYNTH),
        new Theme("mono", "Mono", COOL, 0xffffffff, 0xff111111, SANS, PLAIN).mat(BORDER, 0xff111111).extra(MONO),
        // Classic
        new Theme("classic", "Classic", CLASSIC, 0xfffbfaf6, 0xff2b2b2b, SANS, PLAIN).mat(SHADOW, 0),
        new Theme("gold", "Gold", CLASSIC, 0xfffffdf7, 0xffb08a34, SERIF, PLAIN).mat(SHADOW, 0).extra(GOLD_LINES),
        new Theme("retro", "Retro 70s", CLASSIC, 0xfffff0d4, 0xff7a3b12, SERIF, PLAIN).mat(BORDER, 0xff7a3b12).extra(SUNBURST),
        new Theme("news", "The Daily Booth", CLASSIC, 0xfff3efe6, 0xff222222, SERIF, PLAIN).mat(BORDER, 0xff222222).extra(NEWS),
        new Theme("stamp", "Postage", CLASSIC, 0xfff4ecdc, 0xffb5463c, SERIF, PLAIN).mat(STAMP, 0xffffffff).extra(POSTMARK),
        // Seasons
        new Theme("sakura", "Sakura", SEASONS, 0xfffff0f3, 0xffd0587e, SANS, STICKER).extra(BRANCH)
                .seat(Sticker.MOCHI, Sticker.CREAM, Sticker.SAKURA, Sticker.PINK),
        new Theme("beach", "Summer", SEASONS, 0xffdff3ff, 0xff2f7fb5, SANS, STICKER).extra(BEACH)
                .seat(Sticker.PIYO, Sticker.BUTTER, Sticker.SHELL, Sticker.PEACH)
                .stickers(at(PHOTOS_TL, Sticker.STAR, Sticker.PEACH, 3, 3, 8, -15)),
        new Theme("autumn", "Autumn", SEASONS, 0xfffbf0e0, 0xffb4532a, SANS, STICKER).tape(Sticker.ORANGE, Sticker.GOLD)
                .seat(Sticker.KUMA, Sticker.CARAMEL, Sticker.PUMPKIN, Sticker.ORANGE)
                .stickers(at(PHOTOS_TL, Sticker.LEAF, Sticker.ORANGE, 2, 3, 12, -20), at(PHOTOS_TL, Sticker.LEAF, Sticker.RED, 10.5f, -0.5f, 8, 25),
                        at(PHOTOS_TR, Sticker.LEAF, Sticker.GOLD, -3, 4, 9, 40)),
        new Theme("holly", "Holly Jolly", SEASONS, 0xfffdf3ec, 0xffc0392b, SANS, STICKER).pattern(STRIPES, 0x14c0392b, 3).extra(SNOW)
                .seat(Sticker.KUMA, Sticker.CARAMEL, Sticker.TAMA, Sticker.CREAM).hat(SCARF)
                .stickers(at(PHOTOS_TL, Sticker.LEAF, Sticker.GREEN, 2, 3, 10, -30), at(PHOTOS_TL, Sticker.LEAF, Sticker.GREEN, 9, 1, 9, 35),
                        at(PHOTOS_TL, Sticker.CHERRY, Sticker.RED, 5.5f, 4.5f, 8, 0), at(PHOTOS_TR, Sticker.STAR, Sticker.GOLD, -3, 3, 9, 10)),
        new Theme("snow", "Snow Day", SEASONS, 0xffe6f1fb, 0xff4a6fa5, SANS, STICKER).extra(SNOW)
                .seat(Sticker.KUMA, Sticker.CARAMEL, Sticker.PIYO, Sticker.BUTTER).hat(SCARF),
        // Celebrate
        new Theme("party", "Tako Party", CELEBRATE, 0xfffff1b8, 0xff3b2a14, SANS, STICKER).pattern(DOTS, 0x33ff9f43, 7).extra(BUNTING)
                .seat(Sticker.TAKO, Sticker.PINK, Sticker.YAY, Sticker.SKY).hat(PARTY_HAT),
        new Theme("birthday", "Birthday", CELEBRATE, 0xfffff3f8, 0xffe0567a, SANS, STICKER).pattern(STRIPES, 0x1fff7fa8, 3)
                .seat(Sticker.MOCHI, Sticker.CREAM, Sticker.CAKE, Sticker.CREAM).hat(PARTY_HAT)
                .stickers(at(PHOTOS_TR, Sticker.BALLOON, Sticker.SKY, -12, 5, 11, 10), at(PHOTOS_TR, Sticker.BALLOON, Sticker.PINK, -3, 3, 12, -8),
                        at(PHOTOS_TR, Sticker.BALLOON, Sticker.BUTTER, -7.5f, 11, 10, 0)),
        new Theme("love", "Love Letter", CELEBRATE, 0xffffeef2, 0xffc2456b, SERIF, STICKER).extra(LACE)
                .seat(Sticker.MOCHI, Sticker.CREAM, Sticker.KUMA, Sticker.CARAMEL)
                .stickers(at(PHOTOS_TR, Sticker.LETTER, Sticker.CREAM, -3, 3, 12, 12), at(PHOTOS_TR, Sticker.HEART, Sticker.RED, -12.5f, -1, 7, -14),
                        at(PHOTOS_TL, Sticker.HEART, Sticker.PINK, 2.5f, 2.5f, 6, -10)),
        new Theme("grad", "Graduation", CELEBRATE, 0xff1f2a4d, 0xfff2c14e, SERIF, PLAIN).mat(BORDER, 0xfff2c14e).extra(GOLD_LINES)
                .seat(Sticker.KUMA, Sticker.CARAMEL, -1, 0).hat(GRAD_CAP)
                .stickers(at(PHOTOS_TR, Sticker.CAP, Sticker.INK, -3, 2.5f, 12, 18), at(PHOTOS_TL, Sticker.CAP, Sticker.INK, 3, 3, 9, -16),
                        at(PHOTOS_TR, Sticker.STAR, Sticker.GOLD, -13, 1, 5, 0)),
        new Theme("newyear", "New Year", CELEBRATE, 0xff141a3a, 0xfff2c14e, SERIF, NEON).mat(BORDER, 0xfff2c14e).extra(FIREWORKS)
                .seat(Sticker.TAKO, Sticker.PINK, Sticker.PIYO, Sticker.BUTTER).hat(PARTY_HAT),
        new Theme("spooky", "Spooky", CELEBRATE, 0xff2b2140, 0xffff9d4d, SANS, STICKER).pattern(DOTS, 0x22ff9d4d, 6)
                .mat(BORDER, 0xffff9d4d).extra(MOON).seat(Sticker.TAMA, Sticker.CREAM, Sticker.PUMPKIN, Sticker.ORANGE)
                .stickers(at(PHOTOS_TL, Sticker.BAT, Sticker.PURPLE, 3, 3, 10, -12), at(PHOTOS_TL, Sticker.BAT, Sticker.PURPLE, 12, -1, 7, 10)),
    };

    /** frames saved by BoothLab 0.1.0 used these names */
    private static final String[][] RENAMED = {{"bubblegum", "strawberry"}, {"confetti", "mochi"}, {"clouds", "sleepy"},
            {"starry", "garden"}};

    static int indexOf(String id) {
        for (String[] r : RENAMED) if (r[0].equals(id)) id = r[1];
        for (int i = 0; i < ALL.length; i++) if (ALL[i].id.equals(id)) return i;
        return -1;
    }

    /** the themes in a collection, as indexes into ALL */
    static int[] in(int collection) {
        int n = 0;
        for (Theme t : ALL) if (t.collection == collection) n++;
        int[] out = new int[n];
        n = 0;
        for (int i = 0; i < ALL.length; i++) if (ALL[i].collection == collection) out[n++] = i;
        return out;
    }

    boolean seated() { return seat != null; }

    // ------------------------------------------------------------------ geometry

    /** the box around all the photos */
    static float[] photos(Layout l) {
        float[] b = {l.w, l.h, 0, 0};
        for (float[] h : l.holes) {
            b[0] = Math.min(b[0], h[0]); b[1] = Math.min(b[1], h[1]);
            b[2] = Math.max(b[2], h[2]); b[3] = Math.max(b[3], h[3]);
        }
        return b;
    }

    /** a caption band wide enough to letter between the two characters; narrow ones put the caption above them */
    static boolean wideBand(Layout l) { return l.caption[2] - l.caption[0] >= 900; }

    /** where the characters sit: x of the first and second, their y, and their size */
    static float[] seats(Layout l) {
        float[] b = l.caption, p = photos(l);
        float band = b[3] - b[1];
        boolean wide = wideBand(l);
        float size = wide ? Math.min(band * 1.35f, l.w * 0.2f) : Math.min(l.w * 0.36f, band * 0.75f);
        float y = b[3] - size * (wide ? 0.53f : 0.56f);
        float inset = size * (wide ? 0.72f : 0.62f);
        return new float[]{p[0] + inset, p[2] - inset, y, size};
    }

    // ------------------------------------------------------------------ under the photos

    void back(Ink k, Canvas c, Layout l) {
        float u = Math.min(l.w, l.h) / 100f;
        k.fill(c, 0, 0, l.w, l.h, paper);
        float s = patternSize * u;
        switch (pattern) {
            case GINGHAM:
                for (float x = 0; x < l.w; x += s * 2) k.fill(c, x, 0, x + s, l.h, patternColour);
                for (float y = 0; y < l.h; y += s * 2) k.fill(c, 0, y, l.w, y + s, patternColour);
                break;
            case DOTS: {
                int row = 0;
                for (float y = s / 2; y < l.h; y += s * 0.87f, row++)
                    for (float x = (row % 2) * s / 2; x < l.w + s; x += s) k.dot(c, x, y, s * 0.15f, patternColour);
                break;
            }
            case STRIPES:
                for (float x = 0; x < l.w; x += s * 2) k.fill(c, x, 0, x + s, l.h, patternColour);
                break;
            case CHECKER:
                for (int y = 0; y * s < l.h; y++)
                    for (int x = 0; x * s < l.w; x++) if ((x + y) % 2 == 0) k.fill(c, x * s, y * s, (x + 1) * s, (y + 1) * s, patternColour);
                break;
            default:
        }
        backExtra(k, c, l, u);
        for (float[] h : l.holes) {
            float m = (h[2] - h[0]) / 100f;
            switch (mat) {
                case SHADOW: k.fill(c, h[0] + m * 0.6f, h[1] + m, h[2] + m * 0.6f, h[3] + m, 0x1f000000); break;
                case BORDER: k.round(c, h[0] - m * 1.4f, h[1] - m * 1.4f, h[2] + m * 1.4f, h[3] + m * 1.4f, extra == ARCADE || extra == MONO ? 0 : m * 2.5f, matColour); break;
                case STAMP: stamp(k, c, h, m); break;
                case MAT:
                    k.round(c, h[0] - m * 1.1f, h[1] - m * 0.7f, h[2] + m * 2.1f, h[3] + m * 2.5f, m * 1.2f, Ink.mix(paper, 0xff3a2a20, 0.14f));
                    k.round(c, h[0] - m * 1.6f, h[1] - m * 1.6f, h[2] + m * 1.6f, h[3] + m * 1.6f, m * 1.2f, matColour);
                    break;
                default:
            }
        }
    }

    private void backExtra(Ink k, Canvas c, Layout l, float u) {
        float[] b = l.caption;
        switch (extra) {
            case NIGHT:
                k.fill(c, 0, l.h * 0.5f, l.w, l.h, 0xffdcedfc);
                k.fill(c, 0, l.h * 0.78f, l.w, l.h, 0xffe8f3fd);
                break;
            case SUNBURST: {
                int[] bands = {0xffe8772e, 0xfff2a93b, 0xff8c4a1b};
                for (int i = 0; i < 3; i++) k.fill(c, 0, l.h - (i + 1) * u * 1.6f, l.w, l.h - i * u * 1.6f, bands[i]);
                break;
            }
            case Y2K: {
                int[] tints = {0xffe9e6f7, 0xffe4ecfb, 0xffeee4f7, 0xffe2f1f7};
                float band = l.h / 8f;
                for (int i = 0; i < 8; i++) k.fill(c, 0, i * band, l.w, (i + 1) * band, tints[i % tints.length]);
                break;
            }
            case SYNTH: {
                boolean wide = wideBand(l);
                float band = b[3] - b[1], horizon = b[1] + band * (wide ? 0.55f : 0.72f);
                int[] sky = {0xff1a0f33, 0xff2e1450, 0xff4a1a5e, 0xff6e2266};
                float step = (horizon - b[1] + band * 0.6f) / sky.length, top = horizon - step * sky.length;
                for (int i = 0; i < sky.length; i++) k.fill(c, 0, top + i * step, l.w, top + (i + 1) * step, sky[i]);
                float r = band * (wide ? 0.42f : 0.3f), cx = wide ? l.w * 0.82f : l.w / 2f;
                int[] sun = {0xffffd36e, 0xffffa86e, 0xffff7a9a, 0xffff5fbf};
                for (int i = 0; i < 4; i++) {
                    float from = horizon - r + i * r / 4, to = horizon - r + (i + 1) * r / 4 - (i > 0 ? r * 0.035f * i : 0);
                    c.save();
                    c.clipRect(0, from, l.w, to);
                    k.dot(c, cx, horizon, r, sun[i]);
                    c.restore();
                }
                k.fill(c, 0, horizon, l.w, l.h, 0xff1a0f33);
                c.save();
                c.clipRect(0, horizon, l.w, l.h);
                for (int i = -12; i <= 12; i++) k.stroke(c, l.w / 2f + i * l.w * 0.03f, horizon, l.w / 2f + i * l.w * 0.14f, l.h, 0x99ff5fbf, u * 0.3f);
                for (int i = 1; i < 6; i++) {
                    float y = horizon + (l.h - horizon) * (float) Math.pow(i / 6f, 1.7f);
                    k.stroke(c, 0, y, l.w, y, 0x99ff5fbf, u * 0.3f);
                }
                c.restore();
                break;
            }
            case BEACH: {
                float sea = b[1] + (b[3] - b[1]) * 0.15f;
                int[] waves = {0xff9fd8f5, 0xff7cc4ee, 0xfff6e2b8};
                for (int w = 0; w < 3; w++) {
                    float y = sea + w * (b[3] - b[1]) * 0.3f, r = u * 4;
                    for (float x = -r; x < l.w + r; x += r * 2) k.dot(c, x + (w % 2) * r, y, r, waves[w]);
                    k.fill(c, 0, y, l.w, l.h, waves[w]);
                }
                break;
            }
            default:
        }
    }

    /** a postage stamp's white paper with a perforated edge */
    private void stamp(Ink k, Canvas c, float[] h, float m) {
        float pad = m * 3, l = h[0] - pad, t = h[1] - pad, r = h[2] + pad, b = h[3] + pad, hole = m * 1.1f;
        k.fill(c, l + m * 0.6f, t + m * 0.9f, r + m * 0.6f, b + m * 0.9f, Ink.mix(paper, 0xff3a2a20, 0.14f));
        k.fill(c, l, t, r, b, matColour);
        int across = Math.max(4, Math.round((r - l) / (hole * 3))), down = Math.max(4, Math.round((b - t) / (hole * 3)));
        for (int i = 0; i <= across; i++) {
            float x = l + (r - l) * i / across;
            k.dot(c, x, t, hole, paper);
            k.dot(c, x, b, hole, paper);
        }
        for (int i = 0; i <= down; i++) {
            float y = t + (b - t) * i / down;
            k.dot(c, l, y, hole, paper);
            k.dot(c, r, y, hole, paper);
        }
        k.outline(c, h[0] - m * 0.8f, h[1] - m * 0.8f, h[2] + m * 0.8f, h[3] + m * 0.8f, 0, Ink.alpha(ink, 0.6f), m * 0.25f);
    }

    // ------------------------------------------------------------------ over the photos

    void front(Ink k, Canvas c, Layout l) {
        float u = Math.min(l.w, l.h) / 100f;
        if (tapeA >= 0)
            for (float[] h : l.holes) {
                tape(k, c, h[0] + u * 2, h[1] + u * 0.5f, -38, u * 11, tapeA);
                tape(k, c, h[2] - u * 2, h[1] + u * 0.5f, 38, u * 11, tapeB);
            }
        frontExtra(k, c, l, u);
        float[] p = photos(l);
        for (float[] s : clusters) {
            int where = (int) s[0];
            float x = where == PHOTOS_TL || where == PHOTOS_BL ? p[0] : where == PHOTOS_TR || where == PHOTOS_BR ? p[2]
                    : where == PAGE_TL || where == PAGE_BL ? 0 : l.w;
            float y = where == PHOTOS_TL || where == PHOTOS_TR ? p[1] : where == PHOTOS_BL || where == PHOTOS_BR ? p[3]
                    : where == PAGE_TL || where == PAGE_TR ? 0 : l.h;
            die(k, c, (int) s[1], (int) s[2], x + s[3] * u, y + s[4] * u, s[5] * u, s[6]);
        }
        if (seat != null) sit(k, c, l);
    }

    private void frontExtra(Ink k, Canvas c, Layout l, float u) {
        float[] p = photos(l), b = l.caption;
        boolean tall = l.h > l.w;
        switch (extra) {
            case FILM: film(k, c, l, u); break;
            case GLOW:
                for (int i = 0; i < l.holes.length; i++) glowRect(k, c, l.holes[i], u, i % 2 == 0 ? 0xffff5fbf : 0xff3de1ff);
                neonHeart(k, c, p[2] - u * 3, p[1] + u * 3, u * 11);
                break;
            case NIGHT:
                clouds(k, c, l, u);
                moon(k, c, l.w - u * (tall ? 12 : 9), u * (tall ? 12 : 10), u * (tall ? 14 : 8));
                float[][] stars = {{0.08f, 0.08f, 2.2f}, {0.2f, 0.03f, 1.4f}, {0.5f, 0.04f, 1.8f}, {0.7f, 0.07f, 1.2f}};
                for (float[] s : stars) Sticker.star(k, c, l.w * s[0], l.h * s[1] * (tall ? 0.4f : 1), u * s[2], 0xfffff1a8);
                break;
            case DAISIES: {
                int n = tall ? 4 : 7;
                for (int i = 0; i < n; i += 2) die(k, c, Sticker.DAISY, Sticker.CREAM, l.w * (i + 0.5f) / n, l.h - u * 3 + (i % 3) * u, u * 6, i * 17);
                sprout(k, c, p[0] + u, p[1] + u * 7, u * 13);
                break;
            }
            case BUNTING: bunting(k, c, l, u); break;
            case SUNBURST: sunburst(k, c, tall ? u * 4 : u * 5, l.h - u * 4.8f, u * (tall ? 22 : 13)); break;
            case GOLD_LINES:
                k.outline(c, u * 2, u * 2, l.w - u * 2, l.h - u * 2, 0, ink, u * 0.3f);
                k.outline(c, u * 2.8f, u * 2.8f, l.w - u * 2.8f, l.h - u * 2.8f, 0, ink, u * 0.15f);
                break;
            case ARCADE: arcade(k, c, l, u); break;
            case MONO:
                k.outline(c, u * 1.5f, u * 1.5f, l.w - u * 1.5f, l.h - u * 1.5f, 0, ink, u * 1.2f);
                Sticker.star(k, c, p[2] - u * 1, p[1] + u * 1, u * 3.5f, 0xff111111);
                Sticker.star(k, c, p[0] + u * 1, p[3] - u * 1, u * 2.5f, 0xff111111);
                break;
            case NEWS:
                k.stroke(c, b[0] + u * 4, b[1] + u * 2, b[2] - u * 4, b[1] + u * 2, ink, u * 0.5f);
                k.stroke(c, b[0] + u * 4, b[1] + u * 3, b[2] - u * 4, b[1] + u * 3, ink, u * 0.2f);
                k.text(c, "THE DAILY BOOTH \u00b7 EXTRA EDITION \u00b7 ONE SMILE", (b[0] + b[2]) / 2, b[3] - u * 2.4f,
                        Math.min(u * 2, (b[2] - b[0]) / 34), Ink.alpha(ink, 0.75f), Paint.Align.CENTER, MONOSPACE);
                break;
            case POSTMARK: postmark(k, c, p[2] - u * 4, p[1] + u * 1, u * 9); break;
            case BRANCH: branch(k, c, l, u); break;
            case BEACH: sun(k, c, l.w - u * (tall ? 10 : 7), u * (tall ? 9 : 6), u * (tall ? 9 : 5)); break;
            case SNOW: snow(k, c, l, u); break;
            case LACE: lace(k, c, l, u); break;
            case MOON: moon(k, c, l.w - u * (tall ? 12 : 8), u * (tall ? 10 : 8), u * (tall ? 10 : 6)); break;
            case FIREWORKS:
                burst(k, c, p[0] + u * 3, p[1] + u * 2, u * 9, 0xfff2c14e);
                burst(k, c, p[2] - u * 5, p[1] + u * 4, u * 12, 0xffff7ab8);
                burst(k, c, p[2] - u * 16, p[1] - u * 0.5f, u * 6, 0xff7cd8ff);
                break;
            default:
        }
    }

    /** the two characters on the caption band; the first may wear something */
    private void sit(Ink k, Canvas c, Layout l) {
        float[] s = seats(l);
        c.save();
        c.translate(s[0], s[2]);
        c.rotate(-6);
        c.scale(s[3] / 100, s[3] / 100);
        if (hat == ASLEEP) {
            k.cut = 0xffffffff;
            k.cutWidth = 15;
            Sticker.draw(k, c, seat[0], seat[1], true);
            k.cut = 0;
            Sticker.draw(k, c, seat[0], seat[1], true);
            k.text(c, "z", 34, -42, 18, Sticker.LINE, Paint.Align.CENTER, Ink.BOLD);
            k.text(c, "z", 46, -56, 13, Sticker.LINE, Paint.Align.CENTER, Ink.BOLD);
        } else {
            Sticker.die(k, c, seat[0], seat[1], paper);
            wear(k, c, seat[0]);
        }
        c.restore();
        if (seat[2] >= 0) {
            boolean small = seat[2] >= Sticker.STRAWBERRY;
            c.save();
            c.translate(s[1], s[2] + (seat[2] == Sticker.YAY ? -s[3] * 0.2f : 0));
            c.rotate(7);
            float scale = small ? 0.8f : 1;
            c.scale(s[3] / 100 * scale, s[3] / 100 * scale);
            Sticker.die(k, c, seat[2], seat[3], paper);
            c.restore();
        }
    }

    /** a party hat, a graduation cap or a scarf, on a sitting character drawn 100 across */
    private void wear(Ink k, Canvas c, int who) {
        float top = who == Sticker.TAKO ? -24 : who == Sticker.PIYO ? -34 : who == Sticker.MOCHI ? -40 : -36;
        if (hat == PARTY_HAT) {
            c.save();
            c.translate(4, top + 6);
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
        } else if (hat == GRAD_CAP) {
            c.save();
            c.translate(0, top + 2);
            c.rotate(-8);
            c.scale(0.62f, 0.62f);
            Sticker.draw(k, c, Sticker.CAP, Sticker.INK, false);
            c.restore();
        } else if (hat == SCARF) {
            k.round(c, -27, 6, 27, 18, 6, 0xffff6b7f);
            k.outline(c, -27, 6, 27, 18, 6, Sticker.LINE, Sticker.W);
            k.round(c, 10, 12, 22, 36, 4, 0xffff6b7f);
            k.outline(c, 10, 12, 22, 36, 4, Sticker.LINE, Sticker.W);
            for (int i = 0; i < 3; i++) k.stroke(c, -18 + i * 14, 8, -14 + i * 14, 16, 0xccffffff, 3);
        }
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

    // ------------------------------------------------------------------ the larger pieces

    /** sprocket holes, edge printing and frame numbers, as on a real negative */
    private void film(Ink k, Canvas c, Layout l, float u) {
        boolean tall = l.h > l.w;
        float hole = u * 2.4f, step = hole * 2.1f, length = tall ? l.h : l.w;
        int sprocket = 0xffe9e2d6, orange = 0xffff9f1c;
        for (float at = step * 0.4f; at < length - hole; at += step) {
            if (tall) {
                k.round(c, u * 1.4f, at, u * 1.4f + hole * 0.75f, at + hole, u * 0.4f, sprocket);
                k.round(c, l.w - u * 1.4f - hole * 0.75f, at, l.w - u * 1.4f, at + hole, u * 0.4f, sprocket);
            } else {
                k.round(c, at, u * 0.9f, at + hole, u * 0.9f + hole * 0.75f, u * 0.4f, sprocket);
                k.round(c, at, l.h - u * 0.9f - hole * 0.75f, at + hole, l.h - u * 0.9f, u * 0.4f, sprocket);
            }
        }
        for (int i = 0; i < l.holes.length; i++) {
            float[] h = l.holes[i];
            String n = String.valueOf(12 + i * 2);
            if (tall) {
                c.save();
                c.translate(l.w - u * 4.6f, h[1] + u * 2);
                c.rotate(90);
                k.text(c, n + "  \u25b8 " + n + "A", 0, 0, u * 2, orange, Paint.Align.LEFT, MONOSPACE);
                c.restore();
            } else if (h[3] >= photos(l)[3] - 1) {
                k.text(c, n + "  \u25b8 " + n + "A", h[0], l.h - u * 4.6f, u * 2, orange, Paint.Align.LEFT, MONOSPACE);
            }
        }
        if (tall) {
            c.save();
            c.translate(u * 3.6f, l.holes[0][1]);
            c.rotate(90);
            k.text(c, "OPENPMCA 400 SAFETY FILM", 0, 0, u * 2, orange, Paint.Align.LEFT, MONOSPACE);
            c.restore();
        } else {
            k.text(c, "OPENPMCA 400 SAFETY FILM", l.holes[0][0], u * 5.4f, u * 2, orange, Paint.Align.LEFT, MONOSPACE);
        }
    }

    private static void glowRect(Ink k, Canvas c, float[] h, float u, int glow) {
        for (int g = 4; g >= 1; g--) k.outline(c, h[0], h[1], h[2], h[3], u * 1.5f, Ink.alpha(glow, 0.1f * (5 - g)), u * g * 0.9f);
        k.outline(c, h[0], h[1], h[2], h[3], u * 1.5f, Ink.mix(glow, 0xffffffff, 0.6f), u * 0.35f);
    }

    private static void heartPath(Ink k) {
        k.path.reset();
        k.path.moveTo(0, 40);
        k.path.cubicTo(-28, 22, -46, 4, -46, -14);
        k.path.cubicTo(-46, -32, -32, -42, -20, -42);
        k.path.cubicTo(-10, -42, -3, -35, 0, -26);
        k.path.cubicTo(3, -35, 10, -42, 20, -42);
        k.path.cubicTo(32, -42, 46, -32, 46, -14);
        k.path.cubicTo(46, 4, 28, 22, 0, 40);
    }

    private static void neonHeart(Ink k, Canvas c, float x, float y, float size) {
        c.save();
        c.translate(x, y);
        c.rotate(12);
        c.scale(size / 100, size / 100);
        heartPath(k);
        for (int g = 4; g >= 1; g--) k.trace(c, Ink.alpha(0xffff3d8a, 0.12f * (5 - g)), g * 7);
        k.trace(c, 0xffffd1e6, 5);
        c.restore();
    }

    private static void clouds(Ink k, Canvas c, Layout l, float u) {
        float base = l.h - u * 2;
        for (int pass = 0; pass < 2; pass++) {
            int colour = pass == 0 ? 0xffeaf4ff : 0xffffffff;
            float lift = pass == 0 ? u * 3 : 0;
            for (int i = -1; i < 12; i++) {
                float x = l.w * i / 10f + (pass * u * 4), r = u * (5 + (i * 7 + pass * 3 + 40) % 4);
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

    private static void sun(Ink k, Canvas c, float x, float y, float r) {
        for (int i = 0; i < 12; i++) {
            c.save();
            c.translate(x, y);
            c.rotate(i * 30);
            k.round(c, r * 1.25f, -r * 0.12f, r * 1.7f, r * 0.12f, r * 0.12f, 0xffffc84d);
            c.restore();
        }
        k.dot(c, x, y, r, 0xffffd86b);
        k.ring(c, x, y, r, Sticker.LINE, r * 0.06f);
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
        float flag = u * 6, sag = u * 2.2f;
        k.path.reset();
        k.path.moveTo(0, u * 1.5f);
        k.path.quadTo(l.w / 2, u * 1.5f + sag * 2, l.w, u * 1.5f);
        k.trace(c, Sticker.LINE, u * 0.3f);
        int count = Math.max(4, (int) (l.w / flag));
        for (int i = 0; i < count; i++) {
            float x = (i + 0.5f) * l.w / count, t = x / l.w, y = u * 1.5f + sag * 4 * t * (1 - t);
            k.path.reset();
            k.path.moveTo(x - flag * 0.42f, y);
            k.path.lineTo(x + flag * 0.42f, y);
            k.path.lineTo(x, y + flag * 0.9f);
            k.path.close();
            k.shape(c, colours[i % colours.length]);
            k.trace(c, Sticker.LINE, u * 0.25f);
        }
    }

    /** a pixel border, lives and a score, like an old cabinet */
    private void arcade(Ink k, Canvas c, Layout l, float u) {
        float s = u * 1.6f;
        int[] colours = {0xff7cf5ff, 0xffff5fbf, 0xffffe066};
        for (int i = 0; i * s < l.w; i++) {
            int col = colours[i % 3];
            if (i % 2 == 0) { k.fill(c, i * s, 0, i * s + s * 0.8f, s * 0.8f, col); k.fill(c, i * s, l.h - s * 0.8f, i * s + s * 0.8f, l.h, col); }
        }
        for (int i = 0; i * s < l.h; i++) {
            int col = colours[(i + 1) % 3];
            if (i % 2 == 0) { k.fill(c, 0, i * s, s * 0.8f, i * s + s * 0.8f, col); k.fill(c, l.w - s * 0.8f, i * s, l.w, i * s + s * 0.8f, col); }
        }
        float[] b = l.caption;
        float size = Math.min(u * 2.6f, (b[2] - b[0]) / 26);
        k.text(c, "1UP", b[0] + u * 4, b[1] + u * 4.5f, size, 0xffff5fbf, Paint.Align.LEFT, MONOSPACE);
        k.text(c, "HI-SCORE 999999", b[2] - u * 4, b[1] + u * 4.5f, size, 0xffffe066, Paint.Align.RIGHT, MONOSPACE);
        for (int i = 0; i < 3; i++) {
            c.save();
            c.translate(b[0] + u * 5 + i * size * 1.8f, b[3] - u * 4);
            c.scale(size / 80, size / 80);
            Sticker.draw(k, c, Sticker.PIXEL, Sticker.RED, false);
            c.restore();
        }
    }

    /** a round postmark with wavy cancel lines */
    private void postmark(Ink k, Canvas c, float x, float y, float r) {
        int col = Ink.alpha(ink, 0.55f);
        k.ring(c, x, y, r, col, r * 0.06f);
        k.ring(c, x, y, r * 0.8f, col, r * 0.03f);
        k.text(c, "BOOTH", x, y - r * 0.1f, r * 0.32f, col, Paint.Align.CENTER, SERIF);
        k.text(c, "\u2605 OPENPMCA \u2605", x, y + r * 0.35f, r * 0.18f, col, Paint.Align.CENTER, SERIF);
        for (int i = 0; i < 4; i++) {
            k.path.reset();
            float yy = y - r * 0.6f + i * r * 0.4f;
            k.path.moveTo(x - r * 3.2f, yy);
            for (int j = 0; j < 4; j++)
                k.path.quadTo(x - r * 2.8f + j * r * 0.6f, yy + (j % 2 == 0 ? -r * 0.15f : r * 0.15f), x - r * 2.5f + j * r * 0.6f, yy);
            k.trace(c, col, r * 0.05f);
        }
    }

    /** a blossoming branch from the top left, and a few petals on the way down */
    private void branch(Ink k, Canvas c, Layout l, float u) {
        float[] p = photos(l);
        k.path.reset();
        k.path.moveTo(-u * 2, u * 2);
        k.path.quadTo(p[0] + u * 6, u * 1, p[0] + u * 16, p[1] + u * 4);
        k.path.moveTo(p[0] + u * 6, u * 2.5f);
        k.path.quadTo(p[0] + u * 9, p[1] + u * 6, p[0] + u * 5, p[1] + u * 12);
        k.trace(c, 0xff8a5a44, u * 0.9f);
        die(k, c, Sticker.SAKURA, Sticker.PINK, p[0] + u * 16, p[1] + u * 4, u * 9, 10);
        die(k, c, Sticker.SAKURA, Sticker.CREAM, p[0] + u * 5, p[1] + u * 12, u * 7, -20);
        die(k, c, Sticker.SAKURA, Sticker.PINK, p[0] + u * 7, u * 3, u * 6, 30);
        float[][] petals = {{0.62f, 0.05f, 20}, {0.8f, 0.12f, -30}, {0.9f, 0.4f, 60}, {0.06f, 0.55f, -15}, {0.95f, 0.7f, 35}};
        for (float[] q : petals) {
            float x = l.w * q[0], y = l.h * q[1];
            if (x > p[0] && x < p[2] && y > p[1] && y < p[3]) continue;
            c.save();
            c.translate(x, y);
            c.rotate(q[2]);
            k.rect.set(-u * 1.4f, -u * 0.8f, u * 1.4f, u * 0.8f);
            c.drawOval(k.rect, k.solid(0xffffb7c9));
            c.restore();
        }
    }

    /** a firework: rays from the middle with sparks at their ends */
    private static void burst(Ink k, Canvas c, float x, float y, float r, int colour) {
        for (int i = 0; i < 14; i++) {
            double a = Math.PI * 2 * i / 14;
            float cos = (float) Math.cos(a), sin = (float) Math.sin(a), inner = r * (i % 2 == 0 ? 0.3f : 0.45f);
            k.stroke(c, x + cos * inner, y + sin * inner, x + cos * r * 0.85f, y + sin * r * 0.85f, Ink.alpha(colour, 0.85f), r * 0.06f);
            k.dot(c, x + cos * r, y + sin * r, r * 0.06f, colour);
        }
        k.dot(c, x, y, r * 0.08f, 0xffffffff);
    }

    /** snow along the bottom and a few flakes in the margins */
    private void snow(Ink k, Canvas c, Layout l, float u) {
        float base = l.h - u * 1.5f;
        for (int i = -1; i < 12; i++) k.dot(c, l.w * i / 10f, base - u * 2, u * (4 + (i * 5 + 20) % 3), 0xffffffff);
        k.fill(c, 0, base - u * 2, l.w, l.h, 0xffffffff);
        float[] p = photos(l);
        float[][] flakes = {{p[0] - u * 0.5f, p[1] + u * 4, 6, 10}, {p[2] + u * 0.5f, p[1] + u * 9, 5, -10}, {p[2] - u * 6, p[1] - u * 0.5f, 4, 20},
                {p[0] + u * 8, p[1] - u * 0.5f, 3.5f, 0}};
        for (float[] f : flakes) die(k, c, Sticker.SNOWFLAKE, Sticker.SKY, f[0], f[1], f[2] * u, f[3]);
    }

    /** a scalloped paper lace edge all round */
    private void lace(Ink k, Canvas c, Layout l, float u) {
        float r = u * 1.6f;
        for (float x = r; x < l.w; x += r * 2) { k.dot(c, x, 0, r, 0xffffffff); k.dot(c, x, l.h, r, 0xffffffff); }
        for (float y = r; y < l.h; y += r * 2) { k.dot(c, 0, y, r, 0xffffffff); k.dot(c, l.w, y, r, 0xffffffff); }
        for (float x = r; x < l.w; x += r * 2) { k.dot(c, x, r * 0.3f, r * 0.3f, paper); k.dot(c, x, l.h - r * 0.3f, r * 0.3f, paper); }
    }

    // ------------------------------------------------------------------ the caption

    /** the caption, lettered to suit the frame */
    void caption(Ink k, Canvas c, Layout l, String text) {
        if (text == null || text.length() == 0) return;
        float[] b = l.caption;
        boolean wide = wideBand(l), seatedHere = seated();
        float band = b[3] - b[1], room = b[2] - b[0];
        if (seatedHere && wide) room -= seats(l)[3] * 2.6f;
        if (extra == ARCADE) room *= 0.6f;
        float size = Math.min(band * (wide || !seatedHere ? 0.36f : 0.2f), room * 0.9f / Math.max(4, text.length()) * 1.8f);
        float x = (b[0] + b[2]) / 2;
        float y = seatedHere && !wide ? b[1] + band * 0.26f + size * 0.36f : b[1] + band * (extra == NEWS ? 0.46f : 0.5f) + size * 0.36f;
        if (lettering == STICKER) {
            int shade = Ink.mix(paper, 0xff2a1a12, 0.16f);
            k.lettering(c, text, x + size * 0.04f, y + size * 0.08f, size, shade, shade, size * 0.34f, Paint.Align.CENTER, face);
            k.lettering(c, text, x, y, size, ink, 0xffffffff, size * 0.3f, Paint.Align.CENTER, face);
        } else if (lettering == NEON) {
            for (int g = 4; g >= 1; g--)
                k.lettering(c, text, x, y, size, 0x00000000, Ink.alpha(ink, 0.1f * (5 - g)), size * 0.06f * g, Paint.Align.CENTER, face);
            k.text(c, text, x, y, size, Ink.mix(ink, 0xffffffff, 0.65f), Paint.Align.CENTER, face);
        } else {
            k.text(c, text, x, y, size, ink, Paint.Align.CENTER, face);
        }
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
