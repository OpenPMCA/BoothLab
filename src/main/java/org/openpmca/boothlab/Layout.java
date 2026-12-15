package org.openpmca.boothlab;

/** The prints: their size in pixels, where the photos go, and the band for the caption. No Android here. */
public final class Layout {
    public final String id, name;
    public final int w, h;
    /** each photo's hole as left, top, right, bottom; 3:2 like the camera's pictures, or square for Polaroid */
    public final float[][] holes;
    /** where the caption goes */
    public final float[] caption;

    private Layout(String id, String name, int w, int h, float[] caption, float[]... holes) {
        this.id = id; this.name = name; this.w = w; this.h = h; this.caption = caption; this.holes = holes;
    }

    public int shots() { return holes.length; }

    public float aspect() { return w / (float) h; }

    /** every layout has a shape of its own, except Single and Grid, so a frame picture fits only where it should */
    public static final Layout[] ALL = {
        new Layout("single", "Single", 1500, 1000, new float[]{0, 860, 1500, 1000}, new float[]{150, 60, 1350, 860}),
        new Layout("polaroid", "Polaroid", 1050, 1250, new float[]{0, 990, 1050, 1250}, new float[]{60, 60, 990, 990}),
        new Layout("duo", "Duo", 1000, 1500, new float[]{0, 1246, 1000, 1500},
                new float[]{70, 70, 930, 643}, new float[]{70, 673, 930, 1246}),
        new Layout("strip", "Strip", 500, 1500, new float[]{0, 1226, 500, 1500},
                new float[]{40, 40, 460, 320}, new float[]{40, 342, 460, 622},
                new float[]{40, 644, 460, 924}, new float[]{40, 946, 460, 1226}),
        new Layout("trio", "Trio", 600, 1500, new float[]{0, 1125, 600, 1500},
                new float[]{40, 40, 560, 387}, new float[]{40, 409, 560, 756}, new float[]{40, 778, 560, 1125}),
        new Layout("grid", "Grid", 1500, 1000, new float[]{0, 860, 1500, 1000},
                new float[]{130, 40, 730, 440}, new float[]{770, 40, 1370, 440},
                new float[]{130, 460, 730, 860}, new float[]{770, 460, 1370, 860}),
        new Layout("six", "Six", 1500, 900, new float[]{0, 648, 1500, 900},
                new float[]{70, 40, 503, 329}, new float[]{533, 40, 966, 329}, new float[]{996, 40, 1429, 329},
                new float[]{70, 359, 503, 648}, new float[]{533, 359, 966, 648}, new float[]{996, 359, 1429, 648}),
    };

    public static int indexOf(String id) {
        for (int i = 0; i < ALL.length; i++) if (ALL[i].id.equals(id)) return i;
        return -1;
    }

    /** whether a frame picture of this size fits the layout: 3:2 pictures fit Single and Grid, 1:3 Strip */
    public static boolean fits(Layout layout, int w, int h) {
        if (w <= 0 || h <= 0) return false;
        return Math.abs(Math.log(w / (float) h / layout.aspect())) < 0.05;
    }
}
