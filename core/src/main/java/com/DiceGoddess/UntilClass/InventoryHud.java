package com.DiceGoddess.UntilClass;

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

// The bag during gameplay: 4 slots stacked in the bottom-right corner.
//   1-4, the mouse wheel or a click  = pick a slot
//   F, or the picked slot's number again = use the item in it (only items like Water; others work by themselves)
public class InventoryHud {

    // ---- change these numbers to adjust it ----
    private static final float SLOT_SIZE = 64f;     // on screen (ui/slot.png is 40x40)
    private static final float ICON_SIZE = 44f;     // item picture inside a slot
    private static final float GAP = 8f;            // between slots
    private static final float MARGIN = 20f;        // from the bottom-right corner
    private static final float MESSAGE_TIME = 2.2f; // "+35 stamina" etc. stays this long
    // --------------------------------------------

    private final Texture slot, slotSelected;
    private final Map<String, Texture> icons = new HashMap<>();
    private final GlyphLayout layout = new GlyphLayout();
    private int selected = 0;
    private String message = "";
    private Color messageColor = Color.WHITE;
    private float messageTimer = 0f;

    public InventoryHud() {
        slot = load("ui/slot.png");
        slotSelected = load("ui/slot_selected.png");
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

    // ---- where the slots are (slot 0 at the top, slot 3 at the bottom) ----

    private float slotX(float screenW) {
        return screenW - MARGIN - SLOT_SIZE;
    }

    private float slotY(int i) {
        return MARGIN + (GameState.BAG_SIZE - 1 - i) * (SLOT_SIZE + GAP);
    }

    // ---- input ----

    // picks slots and returns the slot to use this frame, or -1.
    // scroll = mouse wheel movement this frame (+ = down)
    public int handleInput(float scroll, float screenW, float screenH) {
        int use = -1;
        int[] keys = {Input.Keys.NUM_1, Input.Keys.NUM_2, Input.Keys.NUM_3, Input.Keys.NUM_4};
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
                if (mx >= slotX(screenW) && mx <= slotX(screenW) + SLOT_SIZE && my >= slotY(i) && my <= slotY(i) + SLOT_SIZE) {
                    selected = i;
                }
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
    }

    // ---- drawing (screen pixels) ----

    public void draw(SpriteBatch batch, BitmapFont font, List<Item> bag, float screenW, float screenH) {
        batch.getProjectionMatrix().set(new Matrix4().setToOrtho2D(0, 0, screenW, screenH));
        batch.begin();
        batch.setColor(Color.WHITE);
        float x = slotX(screenW);
        for (int i = 0; i < GameState.BAG_SIZE; i++) {
            float y = slotY(i);
            batch.draw(i == selected ? slotSelected : slot, x, y, SLOT_SIZE, SLOT_SIZE);
            if (i < bag.size()) {
                Texture t = icon(bag.get(i).iconPath);
                if (t != null) {
                    float s = Math.min(ICON_SIZE / t.getWidth(), ICON_SIZE / t.getHeight());   // any picture size fits
                    float w = t.getWidth() * s, h = t.getHeight() * s;
                    batch.draw(t, x + (SLOT_SIZE - w) / 2f, y + (SLOT_SIZE - h) / 2f, w, h);
                }
            }
            font.setColor(1f, 1f, 1f, 0.8f);
            font.draw(batch, String.valueOf(i + 1), x + 4f, y + SLOT_SIZE - 4f);   // slot number
        }

        // name of the picked item, left of its slot ("Water  [F] use")
        float labelY = slotY(selected) + SLOT_SIZE / 2f + font.getCapHeight() / 2f;
        if (selected < bag.size()) {
            Item item = bag.get(selected);
            String label = item.name + (item.active ? "   F: use" : "");
            layout.setText(font, label);
            font.setColor(Color.WHITE);
            font.draw(batch, label, x - 12f - layout.width, labelY);
        }

        // short message above the slots ("+35 stamina")
        if (messageTimer > 0f) {
            layout.setText(font, message);
            font.setColor(messageColor.r, messageColor.g, messageColor.b, Math.min(1f, messageTimer / 0.4f));
            font.draw(batch, message, screenW - MARGIN - layout.width, slotY(0) + SLOT_SIZE + 12f + layout.height);
        }
        font.setColor(Color.WHITE);
        batch.end();
    }

    public void dispose() {
        slot.dispose();
        slotSelected.dispose();
        for (Texture t : icons.values()) if (t != null) t.dispose();
    }
}
