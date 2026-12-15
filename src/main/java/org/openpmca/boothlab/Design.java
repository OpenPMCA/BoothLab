package org.openpmca.boothlab;

import java.util.ArrayList;
import java.util.List;

/** A frame made on the camera: a theme to start from, stickers, and a caption. No Android here. */
final class Design {
    static final String[] CAPTIONS = {"Best day ever", "Besties", "Love you", "Cheers!", "Happy birthday", "Just married",
            "Good vibes", "Say cheese", "Date", "No caption"};
    static final int DATE = 8, NONE = 9;
    static final int MAX_STICKERS = 16;

    /** one sticker: where it is as a share of the print's width and height, how big as a share of its width */
    static final class Placed {
        int type, colour;
        float x = 0.5f, y = 0.5f, size = 0.12f, angle;

        Placed(int type, int colour) { this.type = type; this.colour = colour; }
    }

    int layout, theme, caption = DATE;
    final List<Placed> stickers = new ArrayList<Placed>();

    Design(int layout) { this.layout = layout; }

    /** the caption as printed, given today's date */
    String captionText(String date) { return caption == DATE ? date : caption == NONE ? "" : CAPTIONS[caption]; }

    Placed add(int type) {
        if (stickers.size() >= MAX_STICKERS) return null;
        Placed p = new Placed(type, Sticker.FIRST[type]);
        p.angle = 0;
        stickers.add(p);
        return p;
    }

    static float clamp(float v, float lo, float hi) { return v < lo ? lo : v > hi ? hi : v; }

    String save() {
        StringBuilder b = new StringBuilder();
        b.append(Layout.ALL[layout].id).append(' ').append(Theme.ALL[theme].id).append(' ').append(caption);
        for (Placed p : stickers)
            b.append(' ').append(p.type).append(',').append(p.colour).append(',').append(p.x).append(',')
                    .append(p.y).append(',').append(p.size).append(',').append(p.angle);
        return b.toString();
    }

    static Design load(String s) {
        try {
            String[] parts = s.trim().split(" ");
            int layout = Layout.indexOf(parts[0]), theme = Theme.indexOf(parts[1]);
            if (layout < 0 || theme < 0) return null;
            Design d = new Design(layout);
            d.theme = theme;
            d.caption = Math.max(0, Math.min(CAPTIONS.length - 1, Integer.parseInt(parts[2])));
            for (int i = 3; i < parts.length && d.stickers.size() < MAX_STICKERS; i++) {
                String[] f = parts[i].split(",");
                int type = Integer.parseInt(f[0]);
                if (type < 0 || type >= Sticker.NAMES.length) continue;
                Placed p = new Placed(type, Math.max(0, Math.min(Sticker.COLOURS.length - 1, Integer.parseInt(f[1]))));
                p.x = clamp(Float.parseFloat(f[2]), 0, 1);
                p.y = clamp(Float.parseFloat(f[3]), 0, 1);
                p.size = clamp(Float.parseFloat(f[4]), 0.03f, 0.6f);
                p.angle = Float.parseFloat(f[5]) % 360;
                d.stickers.add(p);
            }
            return d;
        } catch (RuntimeException e) {
            return null;
        }
    }
}
