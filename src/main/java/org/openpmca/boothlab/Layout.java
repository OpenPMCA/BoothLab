package org.openpmca.boothlab;

/** The prints: their size in pixels, where the photos go, and the band for the caption. No Android here. */
public final class Layout {
    public final String id, name;
    public final int w, h;
    /** each photo's hole as left, top, right, bottom; all 3:2 like the camera's pictures */
    public final float[][] holes;
    /** where the caption goes */
    public final float[] caption;

    private Layout(String id, String name, int w, int h, float[] caption, float[]... holes) {
        this.id = id; this.name = name; this.w = w; this.h = h; this.caption = caption; this.holes = holes;
    }

    public int shots() { return holes.length; }

    public float aspect() { return w / (float) h; }

    public static final Layout[] ALL = {
        new Layout("single", "Single", 1500, 1000, new float[]{0, 860, 1500, 1000}, new float[]{150, 60, 1350, 860}),
        new Layout("strip", "Strip", 500, 1500, new float[]{0, 1226, 500, 1500},
                new float[]{40, 40, 460, 320}, new float[]{40, 342, 460, 622},
                new float[]{40, 644, 460, 924}, new float[]{40, 946, 460, 1226}),
        new Layout("grid", "Grid", 1500, 1000, new float[]{0, 860, 1500, 1000},
                new float[]{130, 40, 730, 440}, new float[]{770, 40, 1370, 440},
                new float[]{130, 460, 730, 860}, new float[]{770, 460, 1370, 860}),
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
