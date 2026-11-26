package com.DiceGoddess.UntilClass.story;

import com.DiceGoddess.UntilClass.KeyText;
import com.DiceGoddess.UntilClass.Player;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;

// Day 1 tutorial: one tip at a time ("Hold [SHIFT] to run"), each one stays until the player does it.
// MOVE -> SPRINT -> MAP follow each other by themselves (start()). SHOP and USE only show when the game
// asks for them (showShop() near the Day 1 store, showUse() after buying), so they come at the right moment.
public class TutorialHints {

    // ---- the tips, in order: words before the key picture, the key picture, words after ----
    // (key = null: no picture, just the words; keyHeight = how tall the key picture is drawn)
    private enum Hint {
        MOVE("Use", "ui/wasd_keys.png", 48f, "to move"),
        SPRINT("Hold", "ui/key_shift.png", 32f, "to run (uses stamina)"),
        MAP("Press", "ui/key_m.png", 32f, "to open the map"),
        SHOP("Press", "ui/key_e.png", 32f, "at the store to buy a snack"),
        USE("", null, 32f, "Pick it with [1]-[4] or [WHEEL], press [F] to use it");   // [x] = key picture (KeyText)

        final String before, key, after;
        final float keyHeight;

        Hint(String before, String key, float keyHeight, String after) {
            this.before = before;
            this.key = key;
            this.keyHeight = keyHeight;
            this.after = after;
        }
    }

    // ---- change these numbers to adjust it ----
    private static final float MOVE_DISTANCE = 200f;  // walk this far to finish "WASD to move"
    private static final float SPRINT_TIME = 0.8f;    // sprint this long to finish the SHIFT tip
    private static final float GAP = 0.8f;            // pause before the next tip shows
    private static final float GIVE_UP = 30f;         // a tip goes away after this many seconds anyway
    private static final float BOX_Y = 160f;          // from the bottom of the screen (above the pop-up lines and inventory)
    private static final float TEXT_SCALE = 1.5f;     // the tips are this much bigger than the objective text, to be noticed
    private static final float SPACE = 10f;           // between words and the key picture
    private static final float IN_TEXT_KEY_H = 30f;   // keys written inside the words ("[F]")
    // animation (there is no box, so it moves to catch the eye)
    private static final float POP_SIZE = 0.4f;       // a new tip starts 40% bigger...
    private static final float POP_TIME = 0.3f;       // ...and shrinks to normal over this many seconds
    private static final float BOB_HEIGHT = 5f;       // floats up and down this many pixels
    private static final float BOB_SPEED = 3f;
    private static final float PULSE_SPEED = 4f;      // white <-> yellow
    private static final Color PULSE_COLOR = new Color(1f, 0.85f, 0.25f, 1f);
    // --------------------------------------------

    private final Texture[] keys = new Texture[Hint.values().length];
    private int step = -1;          // index into Hint.values(), -1 = off
    private float gapTimer;
    private float shownTime;
    private float progress;         // distance walked or time sprinted for the current tip
    private float lastX, lastY;
    private boolean basicsDone = false;
    private final GlyphLayout layout = new GlyphLayout();

    public TutorialHints() {
        for (Hint hint : Hint.values()) {
            if (hint.key != null && Gdx.files.internal(hint.key).exists()) {
                Texture t = new Texture(hint.key);
                t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
                keys[hint.ordinal()] = t;
            }
        }
    }

    public void start(Player player) {
        step = 0;
        basicsDone = false;
        gapTimer = GAP;
        shownTime = 0f;
        progress = 0f;
        lastX = player.getX();
        lastY = player.getY();
    }

    public void stop() {
        step = -1;
    }

    // "Press [M] to open the map" again (Day 3: "Let me check the map")
    public void showMap() {
        showOnly(Hint.MAP);
    }

    // "Press [E] at the store to buy a snack" (the Day 1 store is close)
    public void showShop() {
        showOnly(Hint.SHOP);
    }

    // "Pick it with 1-4..., press F to use it" (just bought something)
    public void showUse() {
        showOnly(Hint.USE);
    }

    private void showOnly(Hint hint) {
        step = hint.ordinal();
        gapTimer = GAP;
        shownTime = 0f;
        progress = 0f;
    }

    // a tip is on screen (or about to be)
    public boolean isShowing() {
        return step >= 0 && step < Hint.values().length;
    }

    // the MOVE -> SPRINT -> MAP tips are all done
    public boolean basicsDone() {
        return basicsDone;
    }

    // mapOpen / shopOpen: is the full map / a shop open right now
    // itemUsed: an item was used this frame
    public void update(float delta, Player player, boolean mapOpen, boolean shopOpen, boolean itemUsed) {
        if (step < 0 || step >= Hint.values().length) return;

        float moved = (float) Math.hypot(player.getX() - lastX, player.getY() - lastY);
        lastX = player.getX();
        lastY = player.getY();

        if (gapTimer > 0f) {
            gapTimer -= delta;
            return;
        }
        shownTime += delta;

        boolean done;
        switch (Hint.values()[step]) {
            case MOVE:
                progress += moved;
                done = progress >= MOVE_DISTANCE;
                break;
            case SPRINT:
                if (player.isSprinting()) progress += delta;
                done = progress >= SPRINT_TIME;
                break;
            case MAP:
                done = mapOpen;
                break;
            case SHOP:
                done = shopOpen;
                break;
            default: // USE
                done = itemUsed;
                break;
        }

        if (done || shownTime >= GIVE_UP) {
            Hint finished = Hint.values()[step];
            if (finished == Hint.MAP) basicsDone = true;
            // MOVE and SPRINT lead to the next tip; MAP, SHOP and USE end here (the game shows SHOP / USE)
            step = (finished == Hint.MOVE || finished == Hint.SPRINT) ? step + 1 : -1;
            gapTimer = GAP;
            shownTime = 0f;
            progress = 0f;
        }
    }

    public void draw(SpriteBatch batch, ShapeRenderer shape, BitmapFont font, float screenW, float screenH) {
        if (step < 0 || step >= Hint.values().length || gapTimer > 0f) return;
        Hint hint = Hint.values()[step];
        Texture key = keys[step];

        // animation (no box): pops in big, then floats up and down and pulses white <-> yellow
        float pop = TEXT_SCALE * (1f + POP_SIZE * Math.max(0f, 1f - shownTime / POP_TIME));
        float bob = BOB_HEIGHT * (float) Math.sin(shownTime * BOB_SPEED);
        float pulse = 0.5f + 0.5f * (float) Math.sin(shownTime * PULSE_SPEED);   // 0..1
        Color color = new Color(Color.WHITE).lerp(PULSE_COLOR, pulse);

        float oldScaleX = font.getData().scaleX, oldScaleY = font.getData().scaleY;
        font.getData().setScale(oldScaleX * pop, oldScaleY * pop);

        // width of: words + key + words (at the popped size)
        float space = SPACE * pop;
        float beforeW = textWidth(font, hint.before);
        float afterW = KeyText.width(font, hint.after, IN_TEXT_KEY_H * pop);
        float keyH = (key == null ? font.getCapHeight() : hint.keyHeight) * (key == null ? 1f : pop);
        float keyW = key == null ? 0f : key.getWidth() * (keyH / key.getHeight());
        float contentW = beforeW + afterW + keyW;
        if (key != null && !hint.before.isEmpty()) contentW += space;
        if (key != null && !hint.after.isEmpty()) contentW += space;

        float x = (screenW - contentW) / 2f;
        float y = BOX_Y + bob;

        batch.getProjectionMatrix().set(new Matrix4().setToOrtho2D(0, 0, screenW, screenH));
        batch.begin();
        batch.setColor(Color.WHITE);
        font.setColor(color);
        float textY = y + keyH / 2f + font.getCapHeight() / 2f;   // words centred on the key
        float cx = x;
        if (!hint.before.isEmpty()) {
            font.draw(batch, hint.before, cx, textY);
            cx += beforeW + (key != null ? space : 0f);
        }
        if (key != null) {
            batch.draw(key, cx, y, keyW, keyH);
            cx += keyW + (!hint.after.isEmpty() ? space : 0f);
        }
        KeyText.draw(batch, font, hint.after, cx, textY - font.getCapHeight() / 2f, IN_TEXT_KEY_H * pop);
        batch.end();

        font.getData().setScale(oldScaleX, oldScaleY);   // the font is shared: put its size back
        font.setColor(Color.WHITE);
    }

    private float textWidth(BitmapFont font, String text) {
        if (text.isEmpty()) return 0f;
        layout.setText(font, text);
        return layout.width;
    }

    public void dispose() {
        for (Texture t : keys) {
            if (t != null) t.dispose();
        }
    }
}
