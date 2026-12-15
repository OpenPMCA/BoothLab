package org.openpmca.boothlab;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The whole interface: the frame shelf, the decorator, the countdown over the live view, the print
 * coming out, the prints on the card, and the Wi-Fi inbox. Coordinates are square pixels on a
 * screen 480 high. Time comes in from outside, so every frame of every animation can be drawn on a
 * desktop.
 */
final class Booth {
    static final int HOME = 0, DECORATE = 1, SHOOT = 2, DEVELOP = 3, PRINTS = 4, PRINT = 5, WIFI = 6;
    static final int H = 480;
    static final int FIRST_COUNT = 5, NEXT_COUNT = 3;
    static final long FLASH_MS = 420, PRINT_MS = 2600, FADE_MS = 240, POP_MS = 420, SHEET_MS = 220;

    static final int PINK = 0xffff5c8a, CANDY = 0xffffeef4, PAPER = 0xffffffff, PLUM = 0xff3a2340, MAUVE = 0xff9a7f9f,
            LILAC = 0xfff4e4ff, MINT = 0xff3fcf98, NIGHT = 0xff1d1424;
    static final String[] POSES = {"Big smile!", "Silly face!", "Peace!", "Look surprised!", "Strike a pose!", "Squeeze in!"};
    static final String[] TABS = {"Base", "Stickers", "Caption", "Done"};

    /** what the shelf offers */
    static final int PRINTS_TILE = 0, THEME = 1, DESIGN = 2, PICTURE = 3, MAKE = 4, WIFI_TILE = 5;
    /** the shelf's rows: collections on top, frames in the middle, layouts at the bottom */
    static final int TABS_ROW = 0, FRAMES_ROW = 1, LAYOUTS_ROW = 2;
    /** the collection of things that are not built in: your frames, frames from the card, Wi-Fi and prints */
    static final int MINE = Theme.COLLECTIONS.length;

    /** pictures and prints from the card, null while one is still being read */
    interface Card {
        Bitmap picture(String name);
        Bitmap print(String path, boolean big);
    }

    static final class Item {
        final int kind, index;
        final String name;
        Item(int kind, int index, String name) { this.kind = kind; this.index = index; this.name = name; }
    }

    int screen = HOME;
    long since;
    int layout;
    int collection;
    /** the frame chosen in the current collection */
    int selected;
    /** which row of the shelf the arrows move in */
    int focus = FRAMES_ROW;
    private final int[] picked = new int[MINE + 1];
    final List<Design> designs = new ArrayList<Design>();
    /** PNG frames on the card, by name */
    List<String> pictures = new ArrayList<String>();
    List<String> prints = new ArrayList<String>();
    int print;
    Card card;
    String date = "";
    String error;
    int width = 854;

    // the session being shot
    int shot;
    long countFrom = -10000, flashAt = -10000;
    boolean waiting, wantShutter;
    Bitmap developed;
    String pose = POSES[0];

    // the action sheet on the shelf
    boolean sheet;
    int sheetRow;
    private long sheetAt = -10000;

    // the decorator
    Design editing;
    int editingIndex = -1;
    int tab, row;
    Design.Placed placing;
    private long placedAt = -10000;

    // the Wi-Fi inbox
    String wifiStatus = "", wifiUrl;
    int arrived;
    private long arrivedAt = -10000;

    private float scroll, tabX, tabW, shelfX, shelfW, layoutX;
    private long drawnAt;
    private final Ink ink = new Ink();
    private final Painter painter = new Painter();
    private final Map<String, Bitmap> thumbs = new HashMap<String, Bitmap>();

    // ------------------------------------------------------------------ the shelf

    Layout current() { return Layout.ALL[layout]; }

    static String collectionName(int i) { return i == MINE ? "Mine" : Theme.COLLECTIONS[i]; }

    List<Item> items() {
        List<Item> out = new ArrayList<Item>();
        if (collection < MINE) {
            for (int i : Theme.in(collection)) out.add(new Item(THEME, i, Theme.ALL[i].name));
            return out;
        }
        out.add(new Item(MAKE, 0, "Make your own"));
        for (int i = 0; i < designs.size(); i++) if (designs.get(i).layout == layout) out.add(new Item(DESIGN, i, "My frame " + (i + 1)));
        for (int i = 0; i < pictures.size(); i++) out.add(new Item(PICTURE, i, pictureName(pictures.get(i))));
        out.add(new Item(WIFI_TILE, 0, "Add frames"));
        out.add(new Item(PRINTS_TILE, 0, "Prints"));
        return out;
    }

    /** shows a collection, back on the frame last chosen in it */
    void collection(int to) {
        picked[collection] = selected;
        collection = (to + MINE + 1) % (MINE + 1);
        selected = Math.min(picked[collection], items().size() - 1);
        scroll = selected;
    }

    private static String pictureName(String file) {
        String n = file.endsWith(".png") ? file.substring(0, file.length() - 4) : file;
        return n.length() > 18 ? n.substring(0, 17) + "\u2026" : n;
    }

    Item focused() {
        List<Item> all = items();
        return all.get(Math.max(0, Math.min(all.size() - 1, selected)));
    }

    private void go(int to, long now) { screen = to; since = now; }

    /** pictures that fit the layout are offered; the activity passes the names that do */
    void forget() { thumbs.clear(); }

    // ------------------------------------------------------------------ input

    void left(long now) { step(-1, now); }
    void right(long now) { step(1, now); }

    void step(int by, long now) {
        if (screen == HOME && !sheet) {
            if (focus == TABS_ROW) collection(collection + by);
            else if (focus == LAYOUTS_ROW) changeLayout(by);
            else selected = Math.max(0, Math.min(items().size() - 1, selected + by));
        } else if (screen == DECORATE) {
            if (placing != null) move(by * 0.012f, 0);
            else { tab = (tab + by + TABS.length) % TABS.length; row = 0; }
        } else if ((screen == PRINTS || screen == PRINT) && !prints.isEmpty()) {
            print = Math.max(0, Math.min(prints.size() - 1, print + by));
        }
    }

    void up(long now) {
        if (screen == HOME && sheet) sheetRow = Math.max(0, sheetRow - 1);
        else if (screen == HOME) focus = Math.max(TABS_ROW, focus - 1);
        else if (screen == DECORATE) { if (placing != null) move(0, -0.012f); else row = Math.max(0, row - 1); }
        else if (screen == PRINTS) step(-columns(), now);
    }

    void down(long now) {
        if (screen == HOME && sheet) sheetRow = Math.min(sheetRows().length - 1, sheetRow + 1);
        else if (screen == HOME) focus = Math.min(LAYOUTS_ROW, focus + 1);
        else if (screen == DECORATE) { if (placing != null) move(0, 0.012f); else row = Math.min(rows() - 1, row + 1); }
        else if (screen == PRINTS) step(columns(), now);
    }

    private void changeLayout(int by) {
        layout = (layout + by + Layout.ALL.length) % Layout.ALL.length;
        selected = Math.min(selected, items().size() - 1);
        thumbs.clear();
    }

    /** a dial: on the shelf the frames, while placing a sticker its size or its angle */
    void dial(int by, boolean turn, long now) {
        if (screen == DECORATE && placing != null) {
            if (turn) placing.angle = (placing.angle + by * 15 + 360) % 360;
            else placing.size = Design.clamp(placing.size * (by > 0 ? 1.12f : 1 / 1.12f), 0.03f, 0.6f);
            placedAt = now;
        } else if (screen == HOME && !sheet) {
            selected = Math.max(0, Math.min(items().size() - 1, selected + by));
        } else step(by, now);
    }

    private void move(float dx, float dy) {
        placing.x = Design.clamp(placing.x + dx, 0, 1);
        placing.y = Design.clamp(placing.y + dy * current().aspect(), 0, 1);
    }

    /** centre */
    void enter(long now) {
        if (screen == HOME) {
            Item it = focused();
            if (sheet) { act(sheetRows()[sheetRow], it, now); return; }
            if (focus != FRAMES_ROW) { focus = FRAMES_ROW; return; }
            switch (it.kind) {
                case PRINTS_TILE: print = 0; go(PRINTS, now); break;
                case MAKE: edit(new Design(layout), -1, now); break;
                case WIFI_TILE: arrived = 0; go(WIFI, now); break;
                case DESIGN: case PICTURE: sheet = true; sheetRow = 0; sheetAt = now; break;
                default: start(now);
            }
        } else if (screen == DECORATE) {
            decorate(now);
        } else if (screen == DEVELOP && developed != null && now - since > PRINT_MS) {
            start(now);
        } else if (screen == PRINTS && !prints.isEmpty()) {
            go(PRINT, now);
        } else if (screen == PRINT) {
            go(PRINTS, now);
        }
    }

    String[] sheetRows() {
        return focused().kind == DESIGN ? new String[]{"Shoot", "Edit", "Delete"} : new String[]{"Shoot", "Delete"};
    }

    /** set by the shelf when the photographer deletes a picture; the activity removes the file */
    String deletePicture;

    private void act(String what, Item it, long now) {
        sheet = false;
        sheetAt = now;
        if (what.equals("Shoot")) start(now);
        else if (what.equals("Edit")) edit(Design.load(designs.get(it.index).save()), it.index, now);
        else if (it.kind == DESIGN) { designs.remove(it.index); designsChanged = true; selected = Math.max(0, selected - 1); thumbs.clear(); }
        else { deletePicture = pictures.get(it.index); pictures.remove(it.index); selected = Math.max(0, selected - 1); thumbs.clear(); }
    }

    /** set when designs were added, changed or removed, for the activity to save */
    boolean designsChanged;

    /** MENU. False when there is nowhere left to go back to and the app should close. */
    boolean back(long now) {
        switch (screen) {
            case HOME:
                if (!sheet) return false;
                sheet = false;
                sheetAt = now;
                return true;
            case DECORATE:
                if (placing != null) { placing = null; return true; }
                go(HOME, now);
                return true;
            case PRINT: go(PRINTS, now); return true;
            default:
                go(HOME, now);
                return true;
        }
    }

    // ------------------------------------------------------------------ shooting

    private void start(long now) {
        shot = 0;
        developed = null;
        waiting = false;
        wantShutter = false;
        go(SHOOT, now);
        countFrom = now;
        pose = POSES[(int) (now / 7 % POSES.length)];
    }

    /** seconds left on the current countdown; 0 when it is time to shoot */
    int secondsLeft(long now) {
        int count = shot == 0 ? FIRST_COUNT : NEXT_COUNT;
        long left = count * 1000L - (now - countFrom);
        return left <= 0 ? 0 : (int) Math.ceil(left / 1000.0);
    }

    /** the picture was taken: the next countdown, or the print */
    void shot(long now) {
        if (screen != SHOOT) return;
        flashAt = now;
        waiting = false;
        shot++;
        if (shot >= current().shots()) {
            go(DEVELOP, now);
        } else {
            countFrom = now + FLASH_MS;
            pose = POSES[(shot + (int) (now / 13)) % POSES.length];
        }
    }

    void tick(long now) {
        if (screen == SHOOT && !waiting && secondsLeft(now) == 0 && now >= countFrom) {
            waiting = true;
            wantShutter = true;
        }
    }

    // ------------------------------------------------------------------ the decorator

    private void edit(Design d, int index, long now) {
        editing = d;
        editingIndex = index;
        tab = 0;
        row = d.theme;
        placing = null;
        go(DECORATE, now);
    }

    int rows() {
        switch (tab) {
            case 0: return Theme.ALL.length;
            case 1: return Sticker.NAMES.length + (editing.stickers.isEmpty() ? 0 : 1);
            case 2: return Design.CAPTIONS.length;
            default: return 2;
        }
    }

    private void decorate(long now) {
        if (placing != null) {                          // centre while placing: the next colour
            placing.colour = (placing.colour + 1) % Sticker.COLOURS.length;
            placedAt = now;
            return;
        }
        switch (tab) {
            case 0: editing.theme = row; break;
            case 1: {
                boolean hasPlaced = !editing.stickers.isEmpty();
                if (hasPlaced && row == 0) placing = editing.stickers.get(editing.stickers.size() - 1);
                else {
                    Design.Placed p = editing.add(Sticker.ORDER[row - (hasPlaced ? 1 : 0)]);
                    if (p != null) {
                        p.x = 0.5f + (editing.stickers.size() % 3 - 1) * 0.12f;
                        p.y = 0.3f;
                        placing = p;
                    } else error = "16 stickers at most";
                }
                placedAt = now;
                break;
            }
            case 2: editing.caption = row; break;
            default:
                if (row == 0) {
                    if (editingIndex >= 0) designs.set(editingIndex, editing);
                    else designs.add(editing);
                    designsChanged = true;
                    thumbs.clear();
                    collection(MINE);
                    focus = FRAMES_ROW;
                    List<Item> all = items();
                    int at = editingIndex >= 0 ? editingIndex : designs.size() - 1;
                    for (int i = 0; i < all.size(); i++) if (all.get(i).kind == DESIGN && all.get(i).index == at) selected = i;
                }
                editing = null;
                go(HOME, now);
        }
    }

    /** the delete key: the sticker being placed */
    void delete(long now) {
        if (screen == DECORATE && placing != null) {
            editing.stickers.remove(placing);
            placing = null;
        }
    }

    /** play while placing: the next sticker on the frame; elsewhere the prints */
    void play(long now) {
        if (screen == DECORATE && placing != null && !editing.stickers.isEmpty()) {
            int i = editing.stickers.indexOf(placing);
            placing = editing.stickers.get((i + 1) % editing.stickers.size());
            placedAt = now;
        } else if (screen == HOME && !sheet) {
            print = 0;
            go(PRINTS, now);
        }
    }

    // ------------------------------------------------------------------ Wi-Fi

    void frameArrived(String name, long now) {
        arrived++;
        arrivedAt = now;
        if (!pictures.contains(name)) pictures.add(name);
        thumbs.clear();
    }

    // ------------------------------------------------------------------ drawing

    /** draws the current screen; true while something is still moving */
    boolean draw(Canvas c, long now) {
        tick(now);
        long dt = Math.min(100, Math.max(0, now - drawnAt));
        drawnAt = now;
        c.drawColor(0, PorterDuff.Mode.CLEAR);
        boolean moving;
        switch (screen) {
            case HOME: moving = home(c, now, dt); break;
            case DECORATE: moving = decorator(c, now, dt); break;
            case SHOOT: moving = shooting(c, now); break;
            case DEVELOP: moving = developing(c, now); break;
            case PRINTS: moving = printsSheet(c, now); break;
            case PRINT: moving = fullPrint(c, now); break;
            default: moving = wifi(c, now); break;
        }
        if (error != null) {
            ink.fill(c, 0, 0, width, 36, 0xf0d6336c);
            ink.text(c, error, width / 2f, 24, 16, PAPER, Paint.Align.CENTER, Ink.BOLD);
        }
        return moving;
    }

    private boolean home(Canvas c, long now, long dt) {
        ink.fill(c, 0, 0, width, H, CANDY);
        for (int i = 0; i < 9; i++) ink.dot(c, (i * 173) % width, 60 + (i * 97) % 380, 3 + i % 3, 0x22ff5c8a);
        boolean moving = collections(c, dt);
        List<Item> all = items();
        float target = selected;
        scroll = Ink.follow(scroll, target, dt, 80);
        moving |= scroll != target;
        float middle = width / 2f, gap = 250;
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < all.size(); i++) {
                float away = i - scroll, near = Math.max(0, 1 - Math.abs(away));
                if ((near > 0.5f) != (pass == 1)) continue;
                float x = middle + away * gap;
                if (x < -gap || x > width + gap) continue;
                tile(c, all.get(i), x, 212 - near * 6, 0.74f + 0.26f * near, near);
            }
        }
        Item it = focused();
        ink.text(c, it.name, middle, 368, 22, PLUM, Paint.Align.CENTER, Ink.BOLD);
        float left = middle - all.size() * 6;
        for (int i = 0; i < all.size(); i++) {
            float k = Math.max(0, 1 - Math.abs(i - scroll));
            ink.round(c, left + i * 12 - k * 4, 382, left + i * 12 + 5 + k * 4, 387, 3, Ink.mix(0xffffc2d6, PINK, k));
        }
        moving |= layouts(c, dt);
        moving |= actionSheet(c, now);
        return moving;
    }

    /** the collections along the top, the chosen one's pill sliding under it; ringed when the arrows move it */
    private boolean collections(Canvas c, long dt) {
        int n = MINE + 1;
        float size = width < 760 ? 13 : 15, words = 0;
        for (int i = 0; i < n; i++) words += ink.width(collectionName(i), size, Ink.BOLD);
        float pad = Math.min(36, (width - 60 - words) / n), total = words + pad * n, at = (width - total) / 2, t = 18;
        boolean on = focus == TABS_ROW;
        ink.round(c, at - 5, t - 5, at + total + 5, t + 37, 21, PAPER);
        if (on) ink.outline(c, at - 5, t - 5, at + total + 5, t + 37, 21, PINK, 2);
        float wantX = at, wantW = 0, x = at;
        for (int i = 0; i < n; i++) {
            float w = ink.width(collectionName(i), size, Ink.BOLD) + pad;
            if (i == collection) { wantX = x; wantW = w; }
            x += w;
        }
        shelfX = Ink.follow(shelfX == 0 ? wantX : shelfX, wantX, dt, 60);
        shelfW = Ink.follow(shelfW == 0 ? wantW : shelfW, wantW, dt, 60);
        ink.round(c, shelfX, t, shelfX + shelfW, t + 32, 16, on ? PINK : 0xffffd0de);
        x = at;
        for (int i = 0; i < n; i++) {
            float w = ink.width(collectionName(i), size, Ink.BOLD) + pad;
            int colour = i == collection ? (on ? PAPER : PINK) : MAUVE;
            ink.text(c, collectionName(i), x + w / 2, t + 21, size, colour, Paint.Align.CENTER, Ink.BOLD);
            x += w;
        }
        return shelfX != wantX || shelfW != wantW;
    }

    /** the layouts along the bottom as little diagrams; the chosen one wider, with its name */
    private boolean layouts(Canvas c, long dt) {
        int n = Layout.ALL.length;
        float chip = 46, wide = 112, gap = 6, total = chip * (n - 1) + wide + gap * (n - 1);
        float at = (width - total) / 2, t = 404, h = 46;
        boolean on = focus == LAYOUTS_ROW;
        float x = at, wantX = at;
        for (int i = 0; i < n; i++) {
            if (i == layout) wantX = x;
            x += (i == layout ? wide : chip) + gap;
        }
        layoutX = Ink.follow(layoutX == 0 ? wantX : layoutX, wantX, dt, 60);
        x = at;
        for (int i = 0; i < n; i++) {
            boolean chosen = i == layout;
            float w = chosen ? wide : chip;
            ink.round(c, x, t, x + w, t + h, 14, chosen ? (on ? PINK : 0xffffd0de) : PAPER);
            if (chosen && on) ink.outline(c, x - 3, t - 3, x + w + 3, t + h + 3, 16, PINK, 2);
            Layout l = Layout.ALL[i];
            float s = Math.min(30f / l.w, 32f / l.h), dw = l.w * s, dh = l.h * s;
            float dx = chosen ? x + 10 : x + (w - dw) / 2, dy = t + (h - dh) / 2;
            int paper = chosen ? (on ? 0xffff8fae : 0xffffb3c8) : 0xffeee3ea, hole = chosen ? (on ? PAPER : PINK) : MAUVE;
            ink.fill(c, dx, dy, dx + dw, dy + dh, paper);
            for (float[] o : l.holes) ink.fill(c, dx + o[0] * s, dy + o[1] * s, dx + o[2] * s, dy + o[3] * s, hole);
            if (chosen) ink.text(c, l.name, dx + dw + 8, t + 29, 14, on ? PAPER : PINK, Paint.Align.LEFT, Ink.BOLD);
            x += w + gap;
        }
        return layoutX != wantX;
    }

    /** one thing on the shelf, centred on (x, y) */
    private void tile(Canvas c, Item it, float x, float y, float scale, float near) {
        Layout l = current();
        float w, h;
        float fit = Math.min(300f / l.w, 250f / l.h);
        w = l.w * fit;
        h = l.h * fit;
        c.save();
        c.translate(x, y);
        c.scale(scale, scale);
        if (it.kind == THEME || it.kind == DESIGN || it.kind == PICTURE) {
            ink.round(c, -w / 2 + 2, -h / 2 + 6, w / 2 + 2, h / 2 + 6, 6, Ink.alpha(0x263a2340, 0.3f + 0.7f * near));
            Bitmap thumb = thumb(it, w, h);
            if (thumb != null) ink.blit(c, thumb, -w / 2, -h / 2, w / 2, h / 2);
            else ink.round(c, -w / 2, -h / 2, w / 2, h / 2, 6, 0xffffffff);
            if (near < 1) ink.fill(c, -w / 2, -h / 2, w / 2, h / 2, Ink.alpha(CANDY, (1 - near) * 0.45f));
        } else {
            float tw = 180, th = 200;
            ink.round(c, -tw / 2, -th / 2, tw / 2, th / 2, 26, Ink.mix(0xfffbe0ea, PAPER, near));
            ink.outline(c, -tw / 2 + 6, -th / 2 + 6, tw / 2 - 6, th / 2 - 6, 20, Ink.alpha(PINK, 0.25f + 0.5f * near), 3);
            int colour = Ink.mix(0xffe3a9bd, PINK, near);
            if (it.kind == MAKE) {
                c.save();
                c.translate(-6, 6);
                c.scale(0.9f, 0.9f);
                Sticker.die(ink, c, Sticker.MOCHI, Sticker.CREAM, Ink.mix(0xfffbe0ea, PAPER, near));
                c.restore();
                ink.dot(c, 44, -46, 17, colour);
                ink.round(c, 36, -48, 52, -44, 2, PAPER);
                ink.round(c, 42, -54, 46, -38, 2, PAPER);
            } else if (it.kind == WIFI_TILE) {
                for (int i = 3; i >= 1; i--) {
                    ink.rect.set(-i * 20, -i * 20 + 20, i * 20, i * 20 + 20);
                    c.drawArc(ink.rect, 225, 90, false, ink.line(colour, 9));
                }
                ink.dot(c, 0, 22, 8, colour);
            } else {
                for (int i = 2; i >= 0; i--) {
                    c.save();
                    c.rotate((i - 1) * 9);
                    ink.round(c, -46, -36, 46, 36, 4, i == 0 ? PAPER : 0xfff3d4df);
                    ink.fill(c, -40, -30, 40, 18, i == 0 ? 0xff9cc7ee : 0xffe7c3d0);
                    c.restore();
                }
                Sticker.heart(ink, c, Sticker.PINK);
            }
        }
        c.restore();
    }

    /** a print drawn once into a bitmap and kept while it is near the middle of the shelf */
    private Bitmap thumb(Item it, float w, float h) {
        String key = layout + ":" + it.kind + ":" + it.index + ":" + (it.kind == PICTURE ? pictures.get(it.index) : "");
        Bitmap b = thumbs.get(key);
        if (b != null) return b;
        Bitmap picture = null;
        if (it.kind == PICTURE) {
            picture = card == null ? null : card.picture(pictures.get(it.index));
            if (picture == null) return null;
        }
        if (thumbs.size() > 6) thumbs.clear();
        Layout l = current();
        b = Bitmap.createBitmap(Math.max(1, Math.round(w)), Math.max(1, Math.round(h)), Bitmap.Config.RGB_565);
        Canvas into = new Canvas(b);
        into.scale(w / l.w, h / l.h);
        painter.paint(into, l, it.kind == THEME ? Theme.ALL[it.index] : null, it.kind == DESIGN ? designs.get(it.index) : null,
                picture, null, it.kind == DESIGN ? designs.get(it.index).captionText(date) : date, -1);
        thumbs.put(key, b);
        return b;
    }

    /** shoot, edit or delete, for frames that are not built in */
    private boolean actionSheet(Canvas c, long now) {
        float k = Ink.out((now - sheetAt) / (float) SHEET_MS);
        float a = sheet ? k : 1 - k;
        if (a <= 0) return false;
        ink.fill(c, 0, 0, width, H, Ink.alpha(0x663a2340, a));
        String[] rows = sheetRows();
        float pw = 260, ph = rows.length * 52 + 24, l = (width - pw) / 2, t = (H - ph) / 2 + (1 - a) * 24;
        ink.round(c, l, t, l + pw, t + ph, 24, Ink.alpha(PAPER, a));
        for (int i = 0; i < rows.length; i++) {
            float y = t + 12 + i * 52;
            boolean on = i == sheetRow;
            if (on) ink.round(c, l + 10, y, l + pw - 10, y + 46, 16, Ink.alpha(rows[i].equals("Delete") ? 0xffffe0e6 : 0xffffeef4, a));
            ink.text(c, rows[i], l + pw / 2, y + 30, 19, Ink.alpha(rows[i].equals("Delete") ? 0xffd6336c : on ? PINK : PLUM, a),
                    Paint.Align.CENTER, Ink.BOLD);
        }
        return k < 1;
    }

    // ------------------------------------------------------------------ the decorator

    private boolean decorator(Canvas c, long now, long dt) {
        ink.fill(c, 0, 0, width, H, CANDY);
        Layout l = current();
        float panel = Math.max(250, width * 0.36f);
        float areaW = width - panel - 40, areaH = H - 60;
        float s = Math.min(areaW / l.w, areaH / l.h);
        float pw = l.w * s, ph = l.h * s, px = 20 + (areaW - pw) / 2, py = 30 + (areaH - ph) / 2;
        ink.round(c, px + 3, py + 7, px + pw + 3, py + ph + 7, 6, 0x263a2340);
        c.save();
        c.translate(px, py);
        c.scale(s, s);
        painter.paint(c, l, null, editing, null, null, editing.captionText(date), -1);
        c.restore();
        boolean moving = false;
        if (placing != null) {                           // the sticker being placed, ringed and breathing
            float sx = px + placing.x * pw, sy = py + placing.y * ph, r = placing.size * pw * 0.62f + 6;
            float pulse = 0.5f + 0.5f * (float) Math.sin(now / 220.0);
            float pop = Ink.bounce((now - placedAt) / (float) POP_MS);
            ink.ring(c, sx, sy, r * (0.9f + 0.1f * pop), Ink.alpha(PINK, 0.5f + 0.5f * pulse), 3);
            moving = true;
            keys(c, new String[]{"Arrows  Move", "Dials  Size, turn", "Centre  Colour", "Delete  Remove", "MENU  Done"}, now);
        }
        // the panel
        float l0 = width - panel - 12, t0 = 16;
        ink.round(c, l0, t0, width - 12, H - 16, 24, PAPER);
        // each tab as wide as its word, the spare room shared out
        float words = 0;
        for (String t : TABS) words += ink.width(t, 13, Ink.BOLD);
        float pad = (panel - 20 - words) / TABS.length, at = l0 + 10, wantX = at, wantW = 0;
        for (int i = 0; i < TABS.length; i++) {
            float w = ink.width(TABS[i], 13, Ink.BOLD) + pad;
            if (i == tab) { wantX = at; wantW = w; }
            at += w;
        }
        tabX = Ink.follow(tabX == 0 ? wantX : tabX, wantX, dt, 60);
        tabW = Ink.follow(tabW == 0 ? wantW : tabW, wantW, dt, 60);
        moving |= tabX != wantX || tabW != wantW;
        ink.round(c, tabX, t0 + 10, tabX + tabW, t0 + 44, 17, PINK);
        at = l0 + 10;
        for (int i = 0; i < TABS.length; i++) {
            float w = ink.width(TABS[i], 13, Ink.BOLD) + pad;
            ink.text(c, TABS[i], at + w / 2, t0 + 32, 13, i == tab ? PAPER : MAUVE, Paint.Align.CENTER, Ink.BOLD);
            at += w;
        }
        float a = placing != null ? 0.35f : 1;
        int n = rows(), visible = 8, first = Math.max(0, Math.min(n - visible, row - visible / 2));
        for (int i = first; i < Math.min(n, first + visible); i++) {
            float y = t0 + 58 + (i - first) * 47;
            boolean on = i == row && placing == null;
            boolean chosen = (tab == 0 && i == editing.theme) || (tab == 2 && i == editing.caption);
            if (on) ink.round(c, l0 + 10, y, width - 22, y + 42, 14, 0xffffeef4);
            float tx = l0 + 26;
            if (tab == 0) {
                ink.round(c, tx, y + 9, tx + 24, y + 33, 7, Theme.ALL[i].paper);
                ink.outline(c, tx, y + 9, tx + 24, y + 33, 7, 0x22000000, 1);
                ink.dot(c, tx + 12, y + 21, 4, Theme.ALL[i].ink);
                tx += 36;
            } else if (tab == 1) {
                boolean placedRow = !editing.stickers.isEmpty() && i == 0;
                int type = placedRow ? editing.stickers.get(editing.stickers.size() - 1).type : Sticker.ORDER[i - (editing.stickers.isEmpty() ? 0 : 1)];
                c.save();
                c.translate(tx + 12, y + 21);
                c.scale(0.22f, 0.22f);
                Sticker.draw(ink, c, type, placedRow ? editing.stickers.get(editing.stickers.size() - 1).colour : Sticker.FIRST[type], false);
                c.restore();
                tx += 36;
            }
            String label = tab == 0 ? Theme.ALL[i].name : tab == 1 ? stickerRow(i) : tab == 2 ? captionRow(i)
                    : i == 0 ? "Save frame" : "Discard";
            ink.text(c, label, tx, y + 27, 16, Ink.alpha(on ? PINK : PLUM, a), Paint.Align.LEFT, Ink.BOLD);
            if (chosen) ink.dot(c, width - 40, y + 21, 5, Ink.alpha(MINT, a));
        }
        return moving;
    }

    private String stickerRow(int i) {
        if (!editing.stickers.isEmpty()) {
            if (i == 0) return "Move placed (" + editing.stickers.size() + ")";
            i--;
        }
        return Sticker.NAMES[Sticker.ORDER[i]];
    }

    private String captionRow(int i) { return i == Design.DATE ? date : Design.CAPTIONS[i]; }

    /** a row of key hints along the bottom */
    private void keys(Canvas c, String[] hints, long now) {
        float x = 20, y = H - 22;
        for (String h : hints) {
            float w = ink.width(h, 13, Ink.BOLD) + 22;
            if (x + w > width - Math.max(250, width * 0.36f) - 20) break;
            ink.round(c, x, y - 17, x + w, y + 7, 12, 0xd93a2340);
            ink.text(c, h, x + 11, y, 13, PAPER, Paint.Align.LEFT, Ink.BOLD);
            x += w + 6;
        }
    }

    // ------------------------------------------------------------------ shooting

    private boolean shooting(Canvas c, long now) {
        Layout l = current();
        int n = l.shots();
        // shot m of n
        String text = "Shot " + Math.min(n, shot + 1) + " of " + n;
        float w = ink.width(text, 17, Ink.BOLD) + 36;
        ink.round(c, (width - w) / 2, 16, (width + w) / 2, 50, 17, 0xd93a2340);
        ink.text(c, text, width / 2f, 39, 17, PAPER, Paint.Align.CENTER, Ink.BOLD);

        miniMap(c, l, now);

        int left = secondsLeft(now);
        boolean counting = now >= countFrom && left > 0;
        if (counting) {
            long within = (now - countFrom) % 1000;
            float pop = Ink.bounce(within / 300f);
            float cx = width / 2f, cy = H / 2f - 10;
            ink.dot(c, cx, cy, 70, 0xb33a2340);
            ink.rect.set(cx - 62, cy - 62, cx + 62, cy + 62);
            c.drawArc(ink.rect, -90, 360 * (1 - within / 1000f), false, ink.line(PINK, 7));
            c.save();
            c.translate(cx, cy + 26);
            float s = 0.6f + 0.4f * pop;
            c.scale(s, s);
            ink.text(c, String.valueOf(left), 0, 0, 76, PAPER, Paint.Align.CENTER, Ink.BOLD);
            c.restore();
            float pa = Ink.out((now - countFrom) / 300f);
            ink.pill(c, pose, cx, cy + 112 + (1 - pa) * 10, 20, Ink.alpha(PAPER, pa), Ink.alpha(PINK, pa));
        }
        long flash = now - flashAt;
        if (flash >= 0 && flash < FLASH_MS) ink.fill(c, 0, 0, width, H, Ink.alpha(0xffffffff, 1 - Ink.out(flash / (float) FLASH_MS)));
        if (now - since < FADE_MS) ink.fill(c, 0, 0, width, H, Ink.alpha(CANDY, 1 - (now - since) / (float) FADE_MS));
        return true;
    }

    /** the whole print in the corner: done holes ticked, the one being shot ringed */
    private void miniMap(Canvas c, Layout l, long now) {
        float maxH = l.h > l.w ? 210 : 120, maxW = 170;
        float s = Math.min(maxW / l.w, maxH / l.h), w = l.w * s, h = l.h * s;
        float x = width - w - 18, y = H - h - 18;
        ink.round(c, x - 6, y - 6, x + w + 6, y + h + 6, 12, 0xd9ffffff);
        Bitmap thumb = thumb(focusedLook(), w, h);
        if (thumb != null) ink.blit(c, thumb, x, y, x + w, y + h);
        for (int i = 0; i < l.holes.length; i++) {
            float[] o = l.holes[i];
            float hl = x + o[0] * s, ht = y + o[1] * s, hr = x + o[2] * s, hb = y + o[3] * s;
            if (i < shot) {
                ink.fill(c, hl, ht, hr, hb, 0xcc3fcf98);
                tick(c, (hl + hr) / 2, (ht + hb) / 2, Math.min(hr - hl, hb - ht) * 0.3f);
            } else if (i == shot) {
                float pulse = 0.5f + 0.5f * (float) Math.sin(now / 200.0);
                ink.outline(c, hl, ht, hr, hb, 2, Ink.alpha(PINK, 0.5f + 0.5f * pulse), 3);
            }
        }
    }

    private Item focusedLook() {
        Item it = focused();
        return it.kind == THEME || it.kind == DESIGN || it.kind == PICTURE ? it : new Item(THEME, 0, "");
    }

    private void tick(Canvas c, float x, float y, float r) {
        ink.path.reset();
        ink.path.moveTo(x - r * 0.6f, y);
        ink.path.lineTo(x - r * 0.15f, y + r * 0.5f);
        ink.path.lineTo(x + r * 0.65f, y - r * 0.45f);
        ink.trace(c, PAPER, Math.max(2, r * 0.3f));
    }

    // ------------------------------------------------------------------ the print

    /** the print comes out of a slot at the top, developing as it goes */
    private boolean developing(Canvas c, long now) {
        ink.fill(c, 0, 0, width, H, NIGHT);
        for (int i = 0; i < 24; i++) Sticker.sparkle(ink, c, (i * 211) % width, (i * 131) % H, 3 + i % 4, 0x33ffffff);
        Layout l = current();
        float maxH = H - 110, maxW = width - 120;
        float s = Math.min(maxW / l.w, maxH / l.h), w = l.w * s, h = l.h * s;
        float t = (now - since) / (float) PRINT_MS;
        float out = Ink.out(t);
        float slotY = 46, x = (width - w) / 2;
        float y = slotY - h + (h + 18) * out;
        c.save();
        c.clipRect(0, slotY, width, H);
        ink.round(c, x + 6, y + 10, x + w + 6, y + h + 10, 6, 0x55000000);
        if (developed != null) {
            ink.blit(c, developed, x, y, x + w, y + h);
            float wet = 1 - Ink.ease((now - since - PRINT_MS * 0.4f) / (PRINT_MS * 0.6f));
            if (wet > 0) ink.fill(c, x, y, x + w, y + h, Ink.alpha(0xff6b5a70, wet * 0.85f));
        } else {
            c.save();
            c.translate(x, y);
            c.scale(s, s);
            painter.paint(c, l, Theme.ALL[0], null, null, null, "", -1);
            c.restore();
            ink.fill(c, x, y, x + w, y + h, 0xd96b5a70);
        }
        c.restore();
        ink.round(c, x - 30, slotY - 16, x + w + 30, slotY + 4, 10, 0xff3a2a44);
        ink.round(c, x - 14, slotY - 3, x + w + 14, slotY + 2, 2, 0xff0d080f);
        boolean ready = developed != null && t >= 1;
        if (ready) {
            float a = Ink.out((now - since - PRINT_MS) / 300f);
            ink.pill(c, "Again", width / 2f - 70, H - 18, 17, Ink.alpha(PINK, a), Ink.alpha(PAPER, a));
            ink.pill(c, "Home", width / 2f + 70, H - 18, 17, Ink.alpha(0xff3a2a44, a), Ink.alpha(PAPER, a));
        }
        return !ready || now - since < PRINT_MS + 400;
    }

    private int columns() { return width >= 800 ? 4 : 3; }

    private boolean printsSheet(Canvas c, long now) {
        ink.fill(c, 0, 0, width, H, CANDY);
        ink.text(c, "Prints", 24, 42, 26, PLUM, Paint.Align.LEFT, Ink.BOLD);
        boolean moving = now - since < FADE_MS;
        if (prints.isEmpty()) {
            for (int i = 0; i < 3; i++) {
                c.save();
                c.translate(width / 2f - 130 + i * 130, 220);
                c.rotate((i - 1) * 6);
                ink.round(c, -50, -36, 50, 36, 6, 0xfff3d4df);
                c.restore();
            }
            ink.text(c, "No prints yet", width / 2f, 316, 20, MAUVE, Paint.Align.CENTER, Ink.BOLD);
        } else {
            ink.text(c, (print + 1) + " / " + prints.size(), width - 24, 40, 17, MAUVE, Paint.Align.RIGHT, Ink.BOLD);
            int cols = columns(), rowsShown = 3;
            float cw = (width - 32) / (float) cols, ch = 136;
            int first = print / cols / rowsShown * cols * rowsShown;
            for (int i = first; i < Math.min(prints.size(), first + cols * rowsShown); i++) {
                float x = 16 + (i - first) % cols * cw, y = 60 + (i - first) / cols * ch;
                boolean on = i == print;
                if (on) ink.round(c, x + 2, y + 2, x + cw - 2, y + ch - 2, 14, PINK);
                ink.round(c, x + 6, y + 6, x + cw - 6, y + ch - 6, 10, PAPER);
                Bitmap thumb = card == null ? null : card.print(prints.get(i), false);
                if (thumb == null) moving = true;
                else ink.fit(c, thumb, x + 12, y + 12, x + cw - 12, y + ch - 12);
            }
        }
        if (now - since < FADE_MS) ink.fill(c, 0, 0, width, H, Ink.alpha(CANDY, 1 - (now - since) / (float) FADE_MS));
        return moving;
    }

    private boolean fullPrint(Canvas c, long now) {
        ink.fill(c, 0, 0, width, H, NIGHT);
        Bitmap full = card == null ? null : card.print(prints.get(print), true);
        if (full != null) ink.fit(c, full, 20, 16, width - 20, H - 16);
        if (now - since < FADE_MS) ink.fill(c, 0, 0, width, H, Ink.alpha(NIGHT, 1 - (now - since) / (float) FADE_MS));
        return full == null || now - since < FADE_MS;
    }

    // ------------------------------------------------------------------ Wi-Fi

    private boolean wifi(Canvas c, long now) {
        ink.fill(c, 0, 0, width, H, LILAC);
        float cx = width / 2f;
        boolean ready = wifiUrl != null;
        for (int i = 3; i >= 1; i--) {
            float wave = ready ? 1 : 0.4f + 0.6f * (0.5f + 0.5f * (float) Math.sin(now / 250.0 - i));
            ink.rect.set(cx - i * 30, 140 - i * 30, cx + i * 30, 140 + i * 30);
            c.drawArc(ink.rect, 225, 90, false, ink.line(Ink.alpha(PINK, wave), 12));
        }
        ink.dot(c, cx, 142, 11, PINK);
        if (ready) {
            ink.text(c, "Open on a phone or computer", cx, 236, 18, MAUVE, Paint.Align.CENTER, Ink.BOLD);
            float w = ink.width(wifiUrl, 30, Ink.BOLD) + 48;
            ink.round(c, cx - w / 2, 254, cx + w / 2, 306, 26, PAPER);
            ink.text(c, wifiUrl, cx, 291, 30, PLUM, Paint.Align.CENTER, Ink.BOLD);
        } else {
            ink.text(c, wifiStatus, cx, 260, 20, PLUM, Paint.Align.CENTER, Ink.BOLD);
        }
        if (arrived > 0) {
            float pop = Ink.bounce((now - arrivedAt) / (float) POP_MS);
            c.save();
            c.translate(cx, 372);
            c.scale(0.8f + 0.2f * pop, 0.8f + 0.2f * pop);
            ink.pill(c, arrived == 1 ? "1 frame added" : arrived + " frames added", 0, 8, 20, MINT, PAPER);
            c.restore();
            for (int i = 0; i < 6 && now - arrivedAt < 900; i++) {
                double a = Math.PI * 2 * i / 6;
                float r = 60 + 80 * Ink.out((now - arrivedAt) / 900f);
                Sticker.sparkle(ink, c, cx + (float) Math.cos(a) * r, 366 + (float) Math.sin(a) * r * 0.5f, 8,
                        Ink.alpha(0xffffc93c, 1 - (now - arrivedAt) / 900f));
            }
        }
        return !ready || now - arrivedAt < 900;
    }
}
