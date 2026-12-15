package org.openpmca.boothlab;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;

/**
 * Draws a print at its own size: the frame's paper, the photos in their holes, the decorations and
 * the caption. The same drawing makes the thumbnails, the editor and the saved JPEG.
 */
final class Painter {
    private final Ink ink = new Ink();

    /**
     * One of theme, design or picture is the frame. Photos missing from the array are drawn as a
     * stand-in; highlight marks the hole being shot, -1 for none.
     */
    void paint(Canvas c, Layout l, Theme theme, Design design, Bitmap picture, Bitmap[] photos, String caption, int highlight) {
        paper(c, l, theme, design);
        for (int i = 0; i < l.holes.length; i++) {
            Bitmap photo = photos != null && i < photos.length ? photos[i] : null;
            if (photo != null) photo(c, l, i, photo);
            else standIn(c, l.holes[i], i, i == highlight);
        }
        finish(c, l, theme, design, picture, caption);
    }

    /** the frame's paper and anything under the photos */
    void paper(Canvas c, Layout l, Theme theme, Design design) {
        Theme t = design != null ? Theme.ALL[design.theme] : theme;
        if (t != null) t.back(ink, c, l);
        else ink.fill(c, 0, 0, l.w, l.h, 0xffffffff);
    }

    void photo(Canvas c, Layout l, int hole, Bitmap photo) {
        float[] h = l.holes[hole];
        ink.cover(c, photo, h[0], h[1], h[2], h[3]);
    }

    /** decorations over the photos' edges, stickers and the caption; or the picture frame on top of it all */
    void finish(Canvas c, Layout l, Theme theme, Design design, Bitmap picture, String caption) {
        if (picture != null) { ink.blit(c, picture, 0, 0, l.w, l.h); return; }
        Theme t = design != null ? Theme.ALL[design.theme] : theme;
        if (t != null) t.front(ink, c, l);
        if (design != null) for (Design.Placed p : design.stickers) sticker(c, l, p);
        if (caption != null && caption.length() > 0) {
            float[] b = l.caption;
            float size = Math.min((b[3] - b[1]) * 0.36f, (b[2] - b[0]) * 0.8f / Math.max(4, caption.length()) * 1.8f);
            ink.text(c, caption, (b[0] + b[2]) / 2, (b[1] + b[3]) / 2 + size * 0.36f, size,
                    t != null ? t.ink : 0xff2b2b2b, Paint.Align.CENTER, t != null ? t.face : Ink.BOLD);
        }
    }

    /** a starting point for frames made on a computer: paper with see-through holes and the caption band marked */
    void template(Canvas c, Layout l) {
        ink.path.reset();
        ink.path.setFillType(Path.FillType.EVEN_ODD);
        rect(0, 0, l.w, l.h);
        for (float[] h : l.holes) rect(h[0], h[1], h[2], h[3]);
        ink.shape(c, 0xffffffff);
        ink.path.reset();
        ink.path.setFillType(Path.FillType.WINDING);
        for (float[] h : l.holes) ink.outline(c, h[0], h[1], h[2], h[3], 0, 0x66ff5c8a, 3);
        float[] b = l.caption;
        ink.outline(c, b[0] + 12, b[1] + 12, b[2] - 12, b[3] - 12, 16, 0x33ff5c8a, 3);
        ink.text(c, "BoothLab " + l.name + " " + l.w + "\u00d7" + l.h, (b[0] + b[2]) / 2, (b[1] + b[3]) / 2 + 10,
                Math.min(28, (b[2] - b[0]) / 16), 0x88ff5c8a, Paint.Align.CENTER, Ink.BOLD);
    }

    private void rect(float l, float t, float r, float b) {
        ink.path.moveTo(l, t);
        ink.path.lineTo(r, t);
        ink.path.lineTo(r, b);
        ink.path.lineTo(l, b);
        ink.path.close();
    }

    void sticker(Canvas c, Layout l, Design.Placed p) {
        Theme.decorate(ink, c, p.type, p.x * l.w, p.y * l.h, p.size * l.w, p.angle, Sticker.COLOURS[p.colour]);
    }

    /** a photo yet to be taken: a soft scene with someone in it, or an empty hole while shooting */
    private void standIn(Canvas c, float[] h, int i, boolean next) {
        int[] skies = {0xff9cc7ee, 0xfff6c3a6, 0xffbfa8e8, 0xff9fe0c8};
        float w = h[2] - h[0], ht = h[3] - h[1];
        ink.fill(c, h[0], h[1], h[2], h[3], skies[i % skies.length]);
        ink.fill(c, h[0], h[1] + ht * 0.72f, h[2], h[3], Ink.mix(skies[i % skies.length], 0xff2e4a3a, 0.45f));
        c.save();
        c.clipRect(h[0], h[1], h[2], h[3]);
        float cx = h[0] + w * (0.5f + ((i % 3) - 1) * 0.12f), cy = h[1] + ht * 0.42f;
        ink.dot(c, cx, cy, ht * 0.13f, 0xff4a3a33);
        ink.rect.set(cx - ht * 0.26f, cy + ht * 0.16f, cx + ht * 0.26f, cy + ht * 0.86f);
        c.drawOval(ink.rect, ink.solid(0xffef6f5c));
        c.restore();
        if (next) ink.outline(c, h[0], h[1], h[2], h[3], 0, 0xffffffff, w * 0.012f);
    }
}
