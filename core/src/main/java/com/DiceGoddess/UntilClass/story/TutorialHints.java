package com.DiceGoddess.UntilClass.story;

import com.DiceGoddess.UntilClass.KeyText;
import com.DiceGoddess.UntilClass.Player;
import com.DiceGoddess.UntilClass.audio.SoundEffect;
import com.DiceGoddess.UntilClass.audio.SoundManager;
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
        FOLLOW("", null, 32f, "Follow the arrows on the map to the store"),   // Day 1: done when the player heads there
        FOLLOW_STOP("", null, 32f, "Follow the arrows to the jeepney stop"),  // Day 1: once the clock starts
        JEEP("Press", "ui/key_e.png", 32f, "at the jeepney stop to ride"),    // Day 1: standing at the stop
        FOLLOW_SCHOOL("", null, 32f, "Follow the arrows to school on foot"),  // Day 1: no money left for the fare
        FOLLOW_AFTER_RIDE("", null, 32f, "Follow the arrows to school"),      // Day 1: just got off the jeepney
        WAYPOINT("Lost? Press", "ui/key_m.png", 32f, "and click a place to set a route"),   // Day 1: last tip, goes by itself
        SHOP("Press", "ui/key_e.png", 32f, "at the store to buy a snack"),
        USE("", null, 32f, "Pick it with [1]-[5] or [WHEEL], press [F] to use it");   // [x] = key picture (KeyText)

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
    private static final float GIVE_UP = 30f;         // a tip that is not required (Day 3 map tip) goes away after this long
    private static final float WAYPOINT_TIME = 8f;    // the "Lost? Press M..." hint stays this long (or until the map is opened)
    private boolean required = false;                 // Day 1 tutorial: the tip stays until the player really does it
    private boolean withFollow = false;               // after the map tip: "Follow the arrows..." (Day 1 with a store)
    private boolean followed = false;                 // the game saw the player head toward the store
    private boolean talkingNow = false;               // pop-up lines are playing: no tip is drawn
    private static final float TOP_GAP = 140f;        // the tip hangs this far below the top of the screen (top middle)
    private static final float SIDE_GAP = 24f;        // and keeps this far from the money (left) and the clock (right)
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

    // Day 1: WASD -> SHIFT -> M, each one stays until the player has done it
    // follow = also the "Follow the arrows on the map to the store" tip after the map one
    public void start(Player player, boolean follow) {
        required = true;
        withFollow = follow;
        followed = false;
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

    // the "Follow the arrows..." tip is on screen
    public boolean isFollowTip() {
        return (step == Hint.FOLLOW.ordinal() || step == Hint.FOLLOW_STOP.ordinal()
            || step == Hint.FOLLOW_SCHOOL.ordinal() || step == Hint.FOLLOW_AFTER_RIDE.ordinal()) && gapTimer <= 0f;
    }

    // "Press [E] at the jeepney stop to ride" (Day 1, standing at the stop): stays until the stop panel is opened
    public void showJeep() {
        required = true;
        showOnly(Hint.JEEP);
    }

    // "Follow the arrows to school" (Day 1, just got off the jeepney)
    public void showFollowAfterRide() {
        required = true;
        showOnly(Hint.FOLLOW_AFTER_RIDE);
    }

    // "Follow the arrows to school on foot" (Day 1, no money for the jeepney)
    public void showFollowSchool() {
        required = true;
        showOnly(Hint.FOLLOW_SCHOOL);
    }

    // "Follow the arrows to the jeepney stop": stays until the game says they're heading there (markFollowed)
    public void showFollowStop() {
        required = true;
        showOnly(Hint.FOLLOW_STOP);
    }

    // the player is following the route: the follow tip is done
    public void markFollowed() {
        followed = true;
    }

    // "Press [M] to open the map" again (Day 3: "Let me check the map")
    public void showMap() {
        required = false;   // just a reminder: goes away by itself
        showOnly(Hint.MAP);
    }

    // "Press [E] at the store to buy a snack" (the Day 1 store is close): stays until the shop is opened
    public void showShop() {
        required = true;
        showOnly(Hint.SHOP);
    }

    // "Pick it with 1-4..., press F to use it" (just bought something): stays until an item is used
    public void showUse() {
        required = true;
        showOnly(Hint.USE);
    }

    private void showOnly(Hint hint) {
        step = hint.ordinal();
        followed = false;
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
    // talking = pop-up lines are playing: tips never show on top of them (a new tip waits, one on screen hides
    // and pops in again when the lines are over)
    public void update(float delta, Player player, boolean mapOpen, boolean shopOpen, boolean itemUsed, boolean talking) {
        talkingNow = talking;
        if (step < 0 || step >= Hint.values().length) return;

        float moved = (float) Math.hypot(player.getX() - lastX, player.getY() - lastY);
        lastX = player.getX();
        lastY = player.getY();

        if (talking) {
            if (alreadyDone(mapOpen, shopOpen, itemUsed)) finish();   // done meanwhile: skipped quietly
            else if (gapTimer <= 0f) shownTime = 0f;                  // hidden: pops in again afterwards
            return;
        }

        if (gapTimer > 0f) {
            // a panel is open (shop, jeepney stop, full map): the next tip waits until it is closed.
            // If it is already done meanwhile (e.g. "press E at the store" while in the store), it is skipped.
            if (mapOpen || shopOpen) {
                if (alreadyDone(mapOpen, shopOpen, itemUsed)) finish();
                return;
            }
            gapTimer -= delta;
            if (gapTimer <= 0f) SoundManager.playUi(SoundEffect.TIP);   // the tip appears now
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
            case WAYPOINT:   // just a hint: gone once they open the map, or after a few seconds
                done = mapOpen || shownTime >= WAYPOINT_TIME;
                break;
            case FOLLOW:
            case FOLLOW_STOP:
            case FOLLOW_SCHOOL:
            case FOLLOW_AFTER_RIDE:
                done = followed;
                break;
            case SHOP:
            case JEEP:   // shopOpen = any panel, so the jeepney stop panel too
                done = shopOpen;
                break;
            default: // USE
                done = itemUsed;
                break;
        }

        if (done || (!required && shownTime >= GIVE_UP)) finish();
    }

    // the current tip's action already happened (so it doesn't need to be shown)
    private boolean alreadyDone(boolean mapOpen, boolean shopOpen, boolean itemUsed) {
        Hint h = Hint.values()[step];
        return ((h == Hint.MAP || h == Hint.WAYPOINT) && mapOpen) || ((h == Hint.SHOP || h == Hint.JEEP) && shopOpen)
            || (h == Hint.USE && itemUsed) || (isFollow(h) && followed);
    }

    private static boolean isFollow(Hint h) {
        return h == Hint.FOLLOW || h == Hint.FOLLOW_STOP || h == Hint.FOLLOW_SCHOOL || h == Hint.FOLLOW_AFTER_RIDE;
    }

    // the current tip is done: on to the next one (or none)
    private void finish() {
        {
            Hint finished = Hint.values()[step];
            boolean toFollow = finished == Hint.MAP && required && withFollow;   // Day 1: map -> follow the arrows
            if ((finished == Hint.MAP && !toFollow) || finished == Hint.FOLLOW) basicsDone = true;
            // MOVE -> SPRINT -> MAP (-> FOLLOW) lead on by themselves; the rest end here (the game shows SHOP / USE)
            boolean next = finished == Hint.MOVE || finished == Hint.SPRINT || toFollow;
            step = next ? step + 1 : -1;
            // Day 1, last follow tip (to school) done: "Lost? Press [M] and click a place to set a route"
            if (finished == Hint.FOLLOW_AFTER_RIDE || finished == Hint.FOLLOW_SCHOOL) step = Hint.WAYPOINT.ordinal();
            gapTimer = GAP;
            shownTime = 0f;
            progress = 0f;
        }
    }

    // drawn at the top middle, between leftEdge (the money, top left) and rightEdge (the clock, top right).
    // Centred on the screen; moved over if it would touch either side; made smaller if it is wider than the gap.
    public void draw(SpriteBatch batch, ShapeRenderer shape, BitmapFont font, float screenW, float screenH,
                     float leftEdge, float rightEdge) {
        if (step < 0 || step >= Hint.values().length || gapTimer > 0f || talkingNow) return;   // (not over dialogue)
        Hint hint = Hint.values()[step];
        Texture key = keys[step];

        // animation (no box): pops in big, then floats up and down and pulses white <-> yellow
        float pop = TEXT_SCALE * (1f + POP_SIZE * Math.max(0f, 1f - shownTime / POP_TIME));
        float bob = BOB_HEIGHT * (float) Math.sin(shownTime * BOB_SPEED);
        float pulse = 0.5f + 0.5f * (float) Math.sin(shownTime * PULSE_SPEED);   // 0..1
        Color color = new Color(Color.WHITE).lerp(PULSE_COLOR, pulse);

        float oldScaleX = font.getData().scaleX, oldScaleY = font.getData().scaleY;
        float room = (rightEdge - SIDE_GAP) - (leftEdge + SIDE_GAP);
        float fullW = contentWidth(font, hint, key, pop, oldScaleX, oldScaleY);
        if (fullW > room && room > 0f) pop *= room / fullW * 0.97f;   // too wide for the gap: smaller (a little spare)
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
        x = Math.max(x, leftEdge + SIDE_GAP);                 // not over the money...
        x = Math.min(x, rightEdge - SIDE_GAP - contentW);     // ...nor the clock
        float y = screenH - TOP_GAP - keyH - BOB_HEIGHT + bob;   // its top never goes above TOP_GAP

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

    // how wide the tip is at this size (puts the font size back afterwards)
    private float contentWidth(BitmapFont font, Hint hint, Texture key, float pop, float baseX, float baseY) {
        font.getData().setScale(baseX * pop, baseY * pop);
        float w = textWidth(font, hint.before) + KeyText.width(font, hint.after, IN_TEXT_KEY_H * pop);
        if (key != null) {
            w += key.getWidth() * (hint.keyHeight * pop / key.getHeight());
            if (!hint.before.isEmpty()) w += SPACE * pop;
            if (!hint.after.isEmpty()) w += SPACE * pop;
        }
        font.getData().setScale(baseX, baseY);
        return w;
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
