package com.DiceGoddess.UntilClass;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// All of today's objectives as a short bullet list on the left of the screen (like a quest tracker):
//   DAY 2 - A CHANGE IN WEATHER
//   <> Get to school by 7:30      the current task: yellow diamond
//   [] Stay out of puddles        something to avoid: open box (red if it happened)
//   [x] Buy supplies              done: grey and crossed out
// Items finish or fail from game events (the same names as the pop-up lines: "buy", "flood", "branch"...).
public final class ObjectiveList {

    // ---- look (change these to move/resize it) ----
    private static final int TEXT_SIZE = 24;          // PixelOperator (18 was still too small for playtesters)
    private static final float LINE_H = 31f;          // one bullet line
    private static final float HEADER_GAP = 8f;       // extra space under the header
    private static final float MARK = 9f;             // bullet box size
    private static final float MARK_GAP = 12f;        // bullet box to text
    private static final float KEY_H = 26f;           // [M], [E] key pictures in the text
    // see-through dark band behind the list (so the text doesn't mix with the map), fading out to the right
    private static final float BACK_ALPHA = 0.45f;    // how dark it is on the left
    private static final float BACK_PAD = 10f;        // space around the text
    private static final float BACK_FADE = 90f;       // the fade on the right is this wide
    private static final Color HEADER = Color.valueOf("FFD84A");
    private static final Color CURRENT = Color.valueOf("FFE27A");
    private static final Color OPEN = new Color(1f, 1f, 1f, 0.9f);
    private static final Color DONE = new Color(0.65f, 0.65f, 0.65f, 0.75f);
    private static final Color FAILED = Color.valueOf("FF5A4E");

    private enum Kind { TASK, AVOID }
    private enum State { OPEN, DONE, FAILED, SKIPPED }

    private static final class Item {
        final String id;
        final Kind kind;
        final String text;
        final String lateText;          // shown instead once class has started (null = same text)
        final List<String> doneOn;      // events that tick it off
        final List<String> failOn;      // events that fail it
        State state = State.OPEN;
        boolean optional = false;       // nice to do, but the yellow "current" marker skips it

        Item(String id, Kind kind, String text, String lateText, String[] doneOn, String[] failOn) {
            this.id = id;
            this.kind = kind;
            this.text = text;
            this.lateText = lateText;
            this.doneOn = Arrays.asList(doneOn);
            this.failOn = Arrays.asList(failOn);
        }
    }

    private static final String[] NONE = {};
    private static final String[] DAY_TITLES = {"", "AN ORDINARY MORNING", "A CHANGE IN WEATHER",
        "FINDING ANOTHER WAY", "WHEN THE WIND PICKS UP", "UNTIL CLASS"};

    private final List<Item> items = new ArrayList<>();
    private String header = "";
    private final BitmapFont font;
    private final BitmapFont headerFont;
    private final Texture pixel;
    private final TextureRegion pixelRegion;
    private final Texture fade;   // white, opaque on the left -> clear on the right (tinted black when drawn)
    private final GlyphLayout layout = new GlyphLayout();
    private float lastRight = 0f;   // see getRight()

    public ObjectiveList() {
        FreeTypeFontGenerator.FreeTypeFontParameter p = new FreeTypeFontGenerator.FreeTypeFontParameter();
        p.size = TEXT_SIZE;
        p.color = Color.WHITE;
        p.borderWidth = 1;
        p.borderColor = new Color(0f, 0f, 0f, 0.85f);
        p.minFilter = Texture.TextureFilter.Nearest;
        p.magFilter = Texture.TextureFilter.Nearest;
        FreeTypeFontGenerator gen = new FreeTypeFontGenerator(Gdx.files.internal("fonts/PixelOperator.ttf"));
        font = gen.generateFont(p);
        gen.dispose();
        FreeTypeFontGenerator bold = new FreeTypeFontGenerator(Gdx.files.internal("fonts/PixelOperator-Bold.ttf"));
        headerFont = bold.generateFont(p);
        bold.dispose();

        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        pixel = new Texture(pm);
        pm.dispose();
        pixelRegion = new TextureRegion(pixel);

        Pixmap grad = new Pixmap(64, 1, Pixmap.Format.RGBA8888);
        for (int i = 0; i < 64; i++) {
            grad.setColor(1f, 1f, 1f, 1f - i / 63f);
            grad.drawPixel(i, 0);
        }
        fade = new Texture(grad);
        fade.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);   // smooth fade
        grad.dispose();
    }

    // ---- today's list ----

    public void clear() {
        items.clear();
        header = "";
    }

    // classTime: "7:30"
    public void startDay(int day, String classTime) {
        clear();
        header = "DAY " + day + (day < DAY_TITLES.length ? " - " + DAY_TITLES[day] : "");
        String school = "Get to school by " + classTime;
        String late = "Get to school (you're late!)";
        switch (day) {
            case 1:
                task("snack", "Buy Lily a snack", "buy");
                task("use", "Use the snack [F]", "used");
                items.add(new Item("ride", Kind.TASK, "Ride the jeepney [E]", null, new String[]{"jeepney"}, new String[]{"nofare"}));
                avoid("cars", "Watch out for cars", "hit");
                schoolTask(school, late);
                break;
            case 2:
                task("pack", "Pack your Go-Bag").state = State.DONE;   // done on the go-bag screen before this
                task("buy", "Buy supplies at the market (optional)", "buy").optional = true;   // never the current task
                useTip("gear", "Open your Umbrella [F]", ItemCatalog.UMBRELLA, ItemCatalog.RAINCOAT);   // no Raincoat at home before Day 4 (a bought one counts too)
                useTip("tired", "Tired? Drink Water or eat a Snack [F]", ItemCatalog.WATER, ItemCatalog.SNACK);
                avoid("puddles", "Stay out of puddles", "water");
                avoid("run", "Don't run on wet roads", "slip");
                schoolTask(school, late);
                break;
            case 3:
                task("map", "Check the map [M]", "map");
                useTip("gear", "Open your Umbrella [F]", ItemCatalog.UMBRELLA, ItemCatalog.RAINCOAT);   // no Raincoat at home before Day 4 (a bought one counts too)
                useTip("tired", "Tired? Drink Water or eat a Snack [F]", ItemCatalog.WATER, ItemCatalog.SNACK);
                avoid("flood", "Stay out of floodwater", "flood");
                avoid("run", "Don't run on wet roads", "slip");
                schoolTask(school, late);
                break;
            case 4:
                useTip("gear", "Put on your Raincoat [F]", ItemCatalog.RAINCOAT);
                useTip("tired", "Tired? Drink Water or eat a Snack [F]", ItemCatalog.WATER, ItemCatalog.SNACK);
                avoid("wires", "Keep away from trees and wires", "branch");
                avoid("umbrella", "No umbrella in the wind", "umbrella");
                schoolTask(school, late);
                break;
            case 5:
                task("check", "Check the road", "blocked", "flood", "branch");
                useTip("light", "Turn on your Flashlight [F]", ItemCatalog.FLASHLIGHT);
                useTip("gear", "Put on your Raincoat [F]", ItemCatalog.RAINCOAT);
                avoid("flood", "Stay out of floodwater", "flood");
                avoid("wires", "Keep away from wires", "branch");
                task("home", "Turn back home if it's dangerous", "home");
                break;
            default:
                schoolTask(school, late);
                break;
        }
    }

    public void startExplore() {
        clear();
        header = "FREE ROAM";
        task("explore", "Explore the town!");
    }

    private Item task(String id, String text, String... doneOn) {
        Item item = new Item(id, Kind.TASK, text, null, doneOn, NONE);
        items.add(item);
        return item;
    }

    // an optional "use this item" hint (so new players learn the bag items can be used): ticked off when
    // one of these items is used ([F]); never the current task, so it doesn't block anything
    private void useTip(String id, String text, String... itemNames) {
        String[] events = new String[itemNames.length];
        for (int i = 0; i < itemNames.length; i++) events[i] = useEvent(itemNames[i]);
        task(id, text, events).optional = true;
    }

    // the event the game sends when an item is used: "use_Raincoat", "use_Water"...
    public static String useEvent(String itemName) {
        return "use_" + itemName;
    }

    private void avoid(String id, String text, String... failOn) {
        items.add(new Item(id, Kind.AVOID, text, null, NONE, failOn));
    }

    private void schoolTask(String text, String lateText) {
        items.add(new Item("school", Kind.TASK, text, lateText, new String[]{"school"}, NONE));
    }

    // ---- progress ----

    // a game event happened ("buy", "flood", "map", "school"...): ticks off / fails the items that listen for it
    public void event(String event) {
        for (Item item : items) {
            if (item.state != State.OPEN) continue;
            if (item.failOn.contains(event)) item.state = State.FAILED;
            else if (item.doneOn.contains(event)) item.state = State.DONE;
        }
    }

    // adds an optional task (never the current one), just above the first "avoid" line / school, e.g.
    // "Buy a Radio (see map)". Ticked off by any of the doneOn events.
    public void addOptionalTask(String id, String text, String... doneOn) {
        Item item = new Item(id, Kind.TASK, text, null, doneOn, NONE);
        item.optional = true;
        int at = items.size();
        for (int i = 0; i < items.size(); i++) {
            Item other = items.get(i);
            if (other.kind == Kind.AVOID || other.id.equals("school")) {
                at = i;
                break;
            }
        }
        items.add(at, item);
    }

    // the tasks before this one were passed by (Day 1: left the store without buying): greyed out, not done
    public void skipBefore(String id) {
        for (Item item : items) {
            if (item.id.equals(id)) return;
            if (item.kind == Kind.TASK && item.state == State.OPEN) item.state = State.SKIPPED;
        }
    }

    // made it (to school, or back home): everything still to avoid was avoided
    public void finish(String event) {
        event(event);
        for (Item item : items) {
            if (item.kind == Kind.AVOID && item.state == State.OPEN) item.state = State.DONE;
        }
    }

    // right edge of the list's dark band as last drawn (0 if there is no list), so the tips stay clear of it
    public float getRight() {
        return items.isEmpty() ? 0f : lastRight;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    // ---- drawing ----

    // draws the header and bullets from (x, top) downwards (batch already begun). Returns the y under the list.
    public float draw(SpriteBatch batch, float x, float top, boolean late) {
        if (items.isEmpty()) return top;
        drawBackground(batch, x, top, late);
        float y = top;

        // header: small yellow caps with a thin line under it
        headerFont.setColor(HEADER);
        headerFont.draw(batch, header, x, y);
        layout.setText(headerFont, header);
        y -= headerFont.getCapHeight() + 5f;
        batch.setColor(HEADER.r, HEADER.g, HEADER.b, 0.6f);
        batch.draw(pixel, x, y, Math.max(layout.width, 120f), 1f);
        y -= HEADER_GAP;

        boolean currentFound = false;
        for (Item item : items) {
            float mid = y - LINE_H / 2f;
            boolean current = !currentFound && item.kind == Kind.TASK && !item.optional && item.state == State.OPEN;
            if (current) currentFound = true;

            Color c;
            switch (item.state) {
                case DONE: case SKIPPED: c = DONE; break;
                case FAILED: c = FAILED; break;
                default: c = current ? (late && item.lateText != null ? FAILED : CURRENT) : OPEN; break;
            }

            // bullet
            float mx = x + 1f, my = mid - MARK / 2f;
            if (current) {   // diamond: a square turned 45 degrees
                batch.setColor(c);
                batch.draw(pixelRegion, mx, my, MARK / 2f, MARK / 2f, MARK, MARK, 1f, 1f, 45f);
            } else if (item.state == State.DONE || item.state == State.FAILED) {
                batch.setColor(c);
                batch.draw(pixel, mx, my, MARK, MARK);
            } else {         // open box
                batch.setColor(c);
                batch.draw(pixel, mx, my, MARK, 1f);
                batch.draw(pixel, mx, my + MARK - 1f, MARK, 1f);
                batch.draw(pixel, mx, my, 1f, MARK);
                batch.draw(pixel, mx + MARK - 1f, my, 1f, MARK);
            }
            batch.setColor(Color.WHITE);

            // text (with [M], [E]... as key pictures)
            String text = late && item.lateText != null && item.state == State.OPEN ? item.lateText : item.text;
            float tx = x + MARK + MARK_GAP;
            font.setColor(c);
            float width = KeyText.draw(batch, font, text, tx, mid, KEY_H);
            font.setColor(Color.WHITE);

            // crossed out when done / passed by / failed
            if (item.state != State.OPEN) {
                batch.setColor(c.r, c.g, c.b, c.a * 0.8f);
                batch.draw(pixel, tx, mid, Math.max(width, 0f), 1f);
                batch.setColor(Color.WHITE);
            }
            y -= LINE_H;
        }
        return y;
    }

    // the dark band: solid under the widest line, then fading out to the right
    private void drawBackground(SpriteBatch batch, float x, float top, boolean late) {
        layout.setText(headerFont, header);
        float widest = Math.max(layout.width, 120f);
        for (Item item : items) {
            String text = late && item.lateText != null && item.state == State.OPEN ? item.lateText : item.text;
            widest = Math.max(widest, MARK + MARK_GAP + KeyText.width(font, text, KEY_H));
        }
        float height = headerFont.getCapHeight() + 5f + HEADER_GAP + items.size() * LINE_H;
        float left = x - BACK_PAD, bottom = top - height - BACK_PAD;
        float h = height + BACK_PAD * 2f;
        float solid = widest + BACK_PAD * 2f;
        lastRight = left + solid;
        batch.setColor(0f, 0f, 0f, BACK_ALPHA);
        batch.draw(pixel, left, bottom, solid, h);
        batch.draw(fade, left + solid, bottom, BACK_FADE, h);
        batch.setColor(Color.WHITE);
    }

    public void dispose() {
        font.dispose();
        headerFont.dispose();
        pixel.dispose();
        fade.dispose();
    }
}
