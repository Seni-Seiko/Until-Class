package com.DiceGoddess.UntilClass.npc;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayDeque;
import java.util.ArrayList;

// Someone who walks behind the player (Lily). She walks along the player's footsteps (a trail of
// points), so she goes around walls the same way the player did and needs no collision of her own.
// Pictures: assets/sprites/<name>_frontstand, _front1, _front2, _backstand, _back1, _back2,
// _right1, _right2, _right3 (48x64, same as the player; left = right flipped).
public class Follower {

    // ---- change these numbers to adjust her ----
    private static final float FOLLOW_DISTANCE = 56f;  // how far behind the player she walks (along the trail)
    private static final float STEP = 8f;              // a footstep is saved every this many units the player moves
    private static final float MAX_SPEED = 420f;       // fastest she walks (faster than the player's sprint, so she keeps up)
    private static final float CATCH_UP = 6f;          // the further behind, the faster: speed = gap x this (up to MAX_SPEED)
    private static final float TOO_FAR = 700f;         // further than this (straight line): she jumps to right behind the player
    private static final float FRAME_TIME = 0.15f;     // same as the player's walk animation
    private static final float DIRECTION_SMOOTH = 10f; // how fast her facing follows a new direction (higher = quicker)
    private static final float TURN_MARGIN = 1.3f;     // the new direction must be this much stronger before she turns
    // --------------------------------------------

    private final ArrayList<Texture> textures = new ArrayList<>();

    // one set of pictures (her normal clothes, or her raincoat)
    private class Outfit {
        final Animation<TextureRegion> walkFront, walkBack, walkRight;
        final TextureRegion frontStand, backStand, rightStand;

        Outfit(String name) {
            frontStand = frame(name + "_frontstand");
            backStand = frame(name + "_backstand");
            rightStand = frame(name + "_right2");
            walkFront = new Animation<>(FRAME_TIME, frame(name + "_front1"), frontStand, frame(name + "_front2"), frontStand);
            walkBack = new Animation<>(FRAME_TIME, frame(name + "_back1"), backStand, frame(name + "_back2"), backStand);
            walkRight = new Animation<>(FRAME_TIME, frame(name + "_right1"), frame(name + "_right2"), frame(name + "_right3"), rightStand);
        }
    }

    private final Outfit normal;
    private final Outfit raincoat;    // sprites/<name>_raincoat_*.png, or null if those pictures don't exist
    private final Outfit umbrella;    // sprites/<name>_umbrella_*.png (96x88, bigger than normal), or null
    private boolean inRaincoat = false;
    private boolean withUmbrella = false;

    // umbrella pictures are 96x88 with her in the same spot as in a 48x64 picture: they reach this far past it
    // (art pixels; same numbers as the player's umbrella pictures)
    private static final float UMBRELLA_PAD_SIDE = 24f, UMBRELLA_PAD_BOTTOM = 6f;

    private final ArrayDeque<Vector2> trail = new ArrayDeque<>();   // the player's footsteps, oldest first
    private float x, y;              // same meaning as Player x/y (picture drawn from x - 16, y - 16)
    private float lastStepX, lastStepY;
    private int facingX = 0, facingY = -1;
    private boolean moving = false;
    private float stateTime = 0f;
    private float smoothDx = 0f, smoothDy = -1f;   // her walking direction, averaged over the last few frames

    public Follower(String name) {
        normal = new Outfit(name);
        boolean hasRaincoat = Gdx.files.internal("sprites/" + name + "_raincoat_frontstand.png").exists();
        raincoat = hasRaincoat ? new Outfit(name + "_raincoat") : null;
        boolean hasUmbrella = Gdx.files.internal("sprites/" + name + "_umbrella_frontstand.png").exists();
        umbrella = hasUmbrella ? new Outfit(name + "_umbrella") : null;
    }

    // she wears her raincoat while the player wears his (back to her normal clothes when he takes it off)
    public void setRaincoat(boolean on) {
        inRaincoat = on;
    }

    // she opens her umbrella while the player has his open
    public void setUmbrella(boolean on) {
        withUmbrella = on;
    }

    private TextureRegion frame(String file) {
        Texture t = new Texture("sprites/" + file + ".png");
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        textures.add(t);
        return new TextureRegion(t);
    }

    // stand next to the player (start of a day), facing down
    public void placeNextTo(float playerX, float playerY) {
        x = playerX - 40f;
        y = playerY;
        trail.clear();
        lastStepX = playerX;
        lastStepY = playerY;
        facingX = 0;
        facingY = -1;
        smoothDx = 0f;
        smoothDy = -1f;
        moving = false;
    }

    public void update(float delta, float playerX, float playerY) {
        // remember the player's footsteps
        if (Vector2.dst(playerX, playerY, lastStepX, lastStepY) >= STEP) {
            trail.addLast(new Vector2(playerX, playerY));
            lastStepX = playerX;
            lastStepY = playerY;
        }

        // too far away (knocked back, teleported): appear right behind the player
        if (Vector2.dst(x, y, playerX, playerY) > TOO_FAR) {
            x = playerX;
            y = playerY - 30f;
            trail.clear();
        }

        // how far she is behind, walking along the trail
        float gap = 0f;
        float px = x, py = y;
        for (Vector2 step : trail) {
            gap += Vector2.dst(px, py, step.x, step.y);
            px = step.x;
            py = step.y;
        }
        gap += Vector2.dst(px, py, playerX, playerY);

        float toWalk = Math.min(gap - FOLLOW_DISTANCE, Math.min(MAX_SPEED, gap * CATCH_UP) * delta);
        float startX = x, startY = y;
        while (toWalk > 0f && !trail.isEmpty()) {
            Vector2 next = trail.peekFirst();
            float d = Vector2.dst(x, y, next.x, next.y);
            if (d <= toWalk) {          // reached this footstep: on to the next one
                x = next.x;
                y = next.y;
                toWalk -= d;
                trail.pollFirst();
            } else {                    // part of the way to it
                x += (next.x - x) / d * toWalk;
                y += (next.y - y) / d * toWalk;
                toWalk = 0f;
            }
        }

        // which way she is walking (for the picture). Walking diagonally, the sideways and up/down parts are
        // almost equal, so going by one frame made her flip between pictures every frame. Instead: her
        // direction is averaged over the last few frames, and she only turns when the new way is clearly stronger.
        float dx = x - startX, dy = y - startY;
        moving = dx * dx + dy * dy > 0.01f;
        if (moving) {
            stateTime += delta;
            float blend = Math.min(1f, delta * DIRECTION_SMOOTH);
            smoothDx += (dx - smoothDx) * blend;
            smoothDy += (dy - smoothDy) * blend;
            float ax = Math.abs(smoothDx), ay = Math.abs(smoothDy);
            boolean facingSideways = facingX != 0;
            // keep the current facing unless the other direction wins by TURN_MARGIN
            boolean sideways = facingSideways ? ax * TURN_MARGIN >= ay : ax > ay * TURN_MARGIN;
            if (sideways) {
                facingX = smoothDx > 0 ? 1 : -1;
                facingY = 0;
            } else {
                facingX = 0;
                facingY = smoothDy > 0 ? 1 : -1;
            }
        }
    }

    // drawn exactly like the player: 64x64 from (x - 16, y - 16), flipped when facing left
    public void draw(SpriteBatch batch) {
        boolean big = withUmbrella && umbrella != null;
        Outfit o = big ? umbrella : inRaincoat && raincoat != null ? raincoat : normal;
        TextureRegion frame;
        boolean flip = false;
        if (facingX != 0) {
            frame = moving ? o.walkRight.getKeyFrame(stateTime, true) : o.rightStand;
            flip = facingX < 0;
        } else if (facingY > 0) {
            frame = moving ? o.walkBack.getKeyFrame(stateTime, true) : o.backStand;
        } else {
            frame = moving ? o.walkFront.getKeyFrame(stateTime, true) : o.frontStand;
        }
        if (big) {
            // umbrella pictures: bigger, drawn so she stands where she always does (same scale: 64/48 wide, 1 tall)
            float sx = 64f / 48f;
            float w = frame.getRegionWidth() * sx, h = frame.getRegionHeight();
            float left = x - 16 - UMBRELLA_PAD_SIDE * sx;
            batch.draw(frame, left + (flip ? w : 0), y - 16 - UMBRELLA_PAD_BOTTOM, flip ? -w : w, h);
            return;
        }
        batch.draw(frame, x - 16 + (flip ? 64 : 0), y - 16, flip ? -64 : 64, 64);
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public void dispose() {
        for (Texture t : textures) t.dispose();
    }
}
