package com.DiceGoddess.UntilClass;

import com.DiceGoddess.UntilClass.audio.SoundEffect;
import com.DiceGoddess.UntilClass.audio.SoundManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Matrix4;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// The bag during gameplay: 5 slots in a row at the bottom middle of the screen
// (ui/bottom_inventory_not selected.png, and ui/bottom_inventory_selected.png for the picked one, which pops up).
//   1-5, the mouse wheel or a click  = pick a slot
//   F, or the picked slot's number again = use the item in it (Water, Snack, First Aid, Radio, Flashlight)
// The picked item's name is shown right of the bar, short messages ("+35 stamina") just above it.
public class InventoryHud {

    // ---- change these numbers to adjust it ----
    private static final float BAR_SCALE = 1.15f;   // the slot pictures are 64x64, drawn this many times bigger
    private static final float BOTTOM = 12f;        // gap from the bottom of the screen
    private static final float ICON_SIZE = 44f;     // item picture inside a slot (before BAR_SCALE)
    private static final float KEY_H = 28f;         // key pictures in the item label ("[F] use")
    private static final float TEXT_GAP = 14f;      // between the slots and the words beside / above them
    private static final float MESSAGE_TIME = 2.2f; // "+35 stamina" etc. stays this long
    private static final float MESSAGE_HEIGHT = 0.62f; // how high it is: 0.5 = middle of the screen (the player), 1 = top
    // the picked slot pops out of the bar
    private static final float SELECTED_GROW = 1.2f;  // 20% bigger than the other slots
    private static final float SELECTED_LIFT = 10f;   // and raised this many pixels
    private static final float POP_BOUNCE = 0.15f;    // right after picking it is this much bigger still...
    private static final float POP_TIME = 0.15f;      // ...shrinking back over this many seconds

    private static final float SLOT_SIZE = 64f;     // size of the slot pictures (before BAR_SCALE)
    private static final float SLOT_GAP = 8f;       // space between two slots (before BAR_SCALE)
    // --------------------------------------------

    private final Texture slot, slotSelected;
    private final Map<String, Texture> icons = new HashMap<>();
    private final GlyphLayout layout = new GlyphLayout();
    private int selected = 0;
    private String message = "";
    private Color messageColor = Color.WHITE;
    private float messageTimer = 0f;
    private int lastSelected = 0;   // to notice a new pick and start the bounce
    private float popTimer = 0f;

    public InventoryHud() {
        slot = load("ui/bottom_inventory_not selected.png");
        slotSelected = load("ui/bottom_inventory_selected.png");
    }

    private static Texture load(String path) {
        Texture t = new Texture(path);
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return t;
    }

    private Texture icon(String path) {
        if (!icons.containsKey(path)) icons.put(path, Gdx.files.internal(path).exists() ? load(path) : null);
        return icons.get(path);
    }

    // ---- where things are on screen (slot 0 on the left) ----

    private float slotW() { return SLOT_SIZE * BAR_SCALE; }
    private float slotH() { return SLOT_SIZE * BAR_SCALE; }

    // the row of 5 slots, centred
    private float barW() { return GameState.BAG_SIZE * slotW() + (GameState.BAG_SIZE - 1) * SLOT_GAP * BAR_SCALE; }
    private float barH() { return slotH(); }
    private float barX(float screenW) { return (screenW - barW()) / 2f; }

    private float slotX(int i, float screenW) {
        return barX(screenW) + i * (slotW() + SLOT_GAP * BAR_SCALE);
    }

    private float slotY() {
        return BOTTOM;   // bottom edge of the slots
    }

    // ---- input ----

    // picks slots and returns the slot to use this frame, or -1.
    // scroll = mouse wheel movement this frame (+ = down)
    public int handleInput(float scroll, float screenW, float screenH) {
        int use = -1;
        int[] keys = {Input.Keys.NUM_1, Input.Keys.NUM_2, Input.Keys.NUM_3, Input.Keys.NUM_4, Input.Keys.NUM_5};
        for (int i = 0; i < keys.length; i++) {
            if (Gdx.input.isKeyJustPressed(keys[i])) {
                if (selected == i) use = i;   // pressing the picked slot again uses it
                selected = i;
            }
        }
        if (scroll > 0) selected = (selected + 1) % GameState.BAG_SIZE;
        if (scroll < 0) selected = (selected + GameState.BAG_SIZE - 1) % GameState.BAG_SIZE;

        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            float mx = Gdx.input.getX(), my = screenH - Gdx.input.getY();
            for (int i = 0; i < GameState.BAG_SIZE; i++) {
                float x = slotX(i, screenW), y = slotY();
                if (mx >= x && mx <= x + slotW() && my >= y && my <= y + slotH()) selected = i;
            }
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.F)) use = selected;
        return use;
    }

    public void showMessage(String text, Color color) {
        message = text;
        messageColor = color;
        messageTimer = MESSAGE_TIME;
    }

    public void update(float delta) {
        if (messageTimer > 0f) messageTimer -= delta;
        if (selected != lastSelected) {   // a new slot was picked (wheel, 1-5 or click): bounce and hover sound
            lastSelected = selected;
            SoundManager.playUi(SoundEffect.HOVER);
            popTimer = POP_TIME;
        }
        if (popTimer > 0f) popTimer = Math.max(0f, popTimer - delta);
    }

    // ---- drawing (screen pixels) ----

    public void draw(SpriteBatch batch, BitmapFont font, List<Item> bag, float screenW, float screenH) {
        batch.getProjectionMatrix().set(new Matrix4().setToOrtho2D(0, 0, screenW, screenH));
        batch.begin();
        batch.setColor(Color.WHITE);

        // the other slots first, the picked one last so its bigger frame goes on top
        for (int i = 0; i < GameState.BAG_SIZE; i++) {
            if (i != selected) drawSlot(batch, font, bag, i, screenW, 1f);
        }
        // picked slot: bigger and lifted up, with a quick bounce right after it is picked
        float bounce = popTimer > 0f ? POP_BOUNCE * (popTimer / POP_TIME) : 0f;
        drawSlot(batch, font, bag, selected, screenW, SELECTED_GROW + bounce);

        float textY = BOTTOM + barH() / 2f + font.getCapHeight() / 2f;   // middle of the bar

        // name of the picked item, right of the bar ("Water   [F] use", with a key picture)
        if (selected < bag.size()) {
            Item item = bag.get(selected);
            String label;
            if (item.name.equals(ItemCatalog.FLASHLIGHT)) {
                label = item.name + (item.on ? " (ON)   [F] turn off" : " (OFF)   [F] turn on");
            } else if (item.name.equals(ItemCatalog.UMBRELLA)) {
                label = item.name + (item.on ? " (OPEN)   [F] close" : "   [F] open");
            } else if (item.name.equals(ItemCatalog.RAINCOAT)) {
                label = item.name + (item.on ? " (WORN)   [F] take off" : "   [F] put on");
            } else {
                label = item.name + (item.active ? "   [F] use" : "");
            }
            font.setColor(Color.WHITE);
            KeyText.draw(batch, font, label, barX(screenW) + barW() + TEXT_GAP, BOTTOM + barH() / 2f, KEY_H);
        }

        // short message, centred a little above the player ("+35 stamina")
        if (messageTimer > 0f) {
            layout.setText(font, message);
            font.setColor(messageColor.r, messageColor.g, messageColor.b, Math.min(1f, messageTimer / 0.4f));
            font.draw(batch, message, (screenW - layout.width) / 2f, screenH * MESSAGE_HEIGHT + layout.height / 2f);
        }
        font.setColor(Color.WHITE);
        batch.end();
    }

    // one slot. grow = 1 normal; bigger for the picked slot, which grows from its bottom edge
    // (so it rises out of the bar) and is lifted by SELECTED_LIFT
    private void drawSlot(SpriteBatch batch, BitmapFont font, List<Item> bag, int i, float screenW, float grow) {
        boolean picked = i == selected;
        float w0 = slotW(), h0 = slotH();
        float w = w0 * grow, h = h0 * grow;
        float x = slotX(i, screenW) - (w - w0) / 2f;
        float y = slotY() + (picked ? SELECTED_LIFT * BAR_SCALE : 0f);

        batch.draw(picked ? slotSelected : slot, x, y, w, h);
        if (i < bag.size()) {
            Texture t = icon(bag.get(i).iconPath);
            if (t != null) {
                float max = ICON_SIZE * BAR_SCALE * grow;
                float s = Math.min(max / t.getWidth(), max / t.getHeight());   // any picture size fits
                float iw = t.getWidth() * s, ih = t.getHeight() * s;
                batch.draw(t, x + (w - iw) / 2f, y + (h - ih) / 2f, iw, ih);
            }
        }
        // slot number in the top-left corner (dark, on the light slot)
        font.setColor(0.25f, 0.2f, 0.15f, picked ? 1f : 0.8f);
        font.draw(batch, String.valueOf(i + 1), x + 6f * BAR_SCALE * grow, y + h - 5f * BAR_SCALE * grow);
    }

    public void dispose() {
        slot.dispose();
        slotSelected.dispose();
        for (Texture t : icons.values()) if (t != null) t.dispose();
    }
}
