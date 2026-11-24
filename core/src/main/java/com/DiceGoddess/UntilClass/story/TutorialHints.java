package com.DiceGoddess.UntilClass.story;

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
public class TutorialHints {

    // ---- the tips, in order: words before the key picture, the key picture, words after ----
    // (key = null: no picture, just the words; keyHeight = how tall the key picture is drawn)
    private enum Hint {
        MOVE("Use", "ui/wasd_keys.png", 48f, "to move"),
        SPRINT("Hold", "ui/key_shift.png", 32f, "to run (uses stamina)"),
        MAP("Press", "ui/key_m.png", 32f, "to open the map"),
        SHOP("Press", "ui/key_e.png", 32f, "at a store to shop");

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
    private static final float BOX_Y = 140f;          // from the bottom of the screen (above the pop-up lines)
    private static final float SPACE = 10f;           // between words and the key picture
    private static final float PAD_X = 20f, PAD_Y = 12f;
    // --------------------------------------------

    private final Texture[] keys = new Texture[Hint.values().length];
    private int step = -1;          // index into Hint.values(), -1 = off
    private float gapTimer;
    private float shownTime;
    private float progress;         // distance walked or time sprinted for the current tip
    private float lastX, lastY;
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
        gapTimer = GAP;
        shownTime = 0f;
        progress = 0f;
        lastX = player.getX();
        lastY = player.getY();
    }

    public void stop() {
        step = -1;
    }

    // mapOpen / shopOpen: is the full map / a shop open right now
    public void update(float delta, Player player, boolean mapOpen, boolean shopOpen) {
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
            default: // SHOP
                done = shopOpen;
                break;
        }

        if (done || shownTime >= GIVE_UP) {
            step++;
            gapTimer = GAP;
            shownTime = 0f;
            progress = 0f;
        }
    }

    public void draw(SpriteBatch batch, ShapeRenderer shape, BitmapFont font, float screenW, float screenH) {
        if (step < 0 || step >= Hint.values().length || gapTimer > 0f) return;
        Hint hint = Hint.values()[step];
        Texture key = keys[step];

        // width of: words + key + words
        float beforeW = textWidth(font, hint.before);
        float afterW = textWidth(font, hint.after);
        float keyH = key == null ? font.getCapHeight() : hint.keyHeight;
        float keyW = key == null ? 0f : key.getWidth() * (keyH / key.getHeight());
        float contentW = beforeW + afterW + keyW;
        if (key != null && !hint.before.isEmpty()) contentW += SPACE;
        if (key != null && !hint.after.isEmpty()) contentW += SPACE;

        float h = keyH + PAD_Y * 2;
        float w = contentW + PAD_X * 2;
        float x = (screenW - w) / 2f;

        Matrix4 screen = new Matrix4().setToOrtho2D(0, 0, screenW, screenH);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shape.setProjectionMatrix(screen);
        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(0f, 0f, 0f, 0.7f);
        shape.rect(x, BOX_Y, w, h);
        shape.setColor(1f, 0.85f, 0.3f, 1f);   // yellow line on top
        shape.rect(x, BOX_Y + h - 3f, w, 3f);
        shape.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.getProjectionMatrix().set(screen);
        batch.begin();
        batch.setColor(Color.WHITE);
        font.setColor(Color.WHITE);
        float textY = BOX_Y + PAD_Y + keyH / 2f + font.getCapHeight() / 2f;   // words centred on the key
        float cx = x + PAD_X;
        if (!hint.before.isEmpty()) {
            font.draw(batch, hint.before, cx, textY);
            cx += beforeW + (key != null ? SPACE : 0f);
        }
        if (key != null) {
            batch.draw(key, cx, BOX_Y + PAD_Y, keyW, keyH);
            cx += keyW + (!hint.after.isEmpty() ? SPACE : 0f);
        }
        font.draw(batch, hint.after, cx, textY);
        batch.end();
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
