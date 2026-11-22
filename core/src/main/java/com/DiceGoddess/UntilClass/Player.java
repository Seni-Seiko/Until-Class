
package com.DiceGoddess.UntilClass;

import com.DiceGoddess.UntilClass.collision.Collidable;
import com.DiceGoddess.UntilClass.collision.CollisionSystem;
import com.DiceGoddess.UntilClass.collision.Hitbox;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import java.util.ArrayList;
import com.DiceGoddess.UntilClass.world.Building;

public class Player implements Collidable {

    private float x;
    private float y;
    private float regenDelayTimer = 0f;
    private boolean wasSprinting = false;
    private boolean exhaustionLocked = false;
    private float speed;
    private float exhaustionTimer = 0f;
    private static final float EXHAUSTION_DURATION = 2f;


    private float width = 32;
    private float height = 32;

    private float maxStamina = 100f;
    private float stamina = 100f;
    private float sprintDrain = 20f;
    private float staminaRecovery = 15f;

    private Hitbox hitbox;

    private boolean moving = false;   // pressing a movement key this frame

    // ground slowdown (water etc.), set by the game each frame; 1 = normal speed
    private float terrainSpeedMultiplier = 1f;

    // where the feet touch the ground. The sprite is drawn from (x - 16, y - 16), so its bottom
    // edge (the feet) is 16 below y. Only used for ground effects like water, not for collision.
    private static final float FEET_WIDTH = 20f;
    private static final float FEET_HEIGHT = 8f;
    private static final float FEET_OFFSET_Y = -16f;
    private final Rectangle feetBounds = new Rectangle();

    public float getCoreX() {
        return getX() + 16f;
    }

    public float getCoreY() {
        return getY() + 16f;
    }

    public Player(float x, float y, float speed) {
        this.x = x;
        this.y = y;
        this.speed = speed;

        hitbox = new Hitbox(6, 6, 20, 20);
    }


    public void update(float delta, TestWall wall, ArrayList<Building> buildings, ArrayList<TestWall> solids) {
        float moveX = 0;
        float moveY = 0;

        if (Gdx.input.isKeyPressed(Input.Keys.W)) moveY += 1;
        if (Gdx.input.isKeyPressed(Input.Keys.S)) moveY -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.A)) moveX -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.D)) moveX += 1;

        boolean moving = moveX != 0 || moveY != 0;
        this.moving = moving;

        boolean shiftPressed =
            Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) ||
                Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT);






        if (exhaustionLocked) {
            stamina = 0;
            exhaustionTimer -= delta;
            wasSprinting = false;

            if (exhaustionTimer <= 0) {
                exhaustionTimer = 0;
                exhaustionLocked = false;
            }
        }

        boolean sprinting = moving && shiftPressed && !exhaustionLocked && stamina > 0;

        if (!exhaustionLocked) {
            if (wasSprinting && !shiftPressed && stamina > 0) {
                regenDelayTimer = 0.5f;
            }

            if (sprinting) {
                stamina = Math.max(0, stamina - sprintDrain * delta);
            } else if (regenDelayTimer > 0) {
                regenDelayTimer = Math.max(0, regenDelayTimer - delta);
            } else {
                stamina = Math.min(maxStamina, stamina + staminaRecovery * delta);
            }

            if (stamina <= 0) {
                stamina = 0;
                exhaustionLocked = true;
                exhaustionTimer = EXHAUSTION_DURATION;
            }
        }

        wasSprinting = sprinting;

        if (moving) {
            float length = (float) Math.sqrt(moveX * moveX + moveY * moveY);

            moveX /= length;
            moveY /= length;

            float currentSpeed = speed;

            if (exhaustionLocked) {
                currentSpeed *= 0.85f;
            } else if (sprinting) {
                currentSpeed *= 1.5f;
            }

            currentSpeed *= terrainSpeedMultiplier;

            float movementX = moveX * currentSpeed * delta;
            float movementY = moveY * currentSpeed * delta;

            x += movementX;

            if (isColliding(wall, buildings, solids)) {
                x -= movementX;
            }

            y += movementY;

            if (isColliding(wall, buildings, solids)) {
                y -= movementY;
            }
        }
    }
    private boolean isColliding(TestWall wall, ArrayList<Building> buildings, ArrayList<TestWall> solids) {
        if (CollisionSystem.overlaps(this, wall)) {
            return true;
        }

        for (Building building : buildings) {
            if (CollisionSystem.overlaps(this, building)) {
                return true;
            }
        }

        //Aya: Tiled collision rectangles
        for (TestWall s : solids) {
            if (CollisionSystem.overlaps(this, s)) {
                return true;
            }
        }

        return false;
    }

    public void draw(ShapeRenderer shape) {
        shape.rect(x, y, width, height);
    }

    public float getStamina() {
        return stamina;
    }

    public float getMaxStamina() {
        return maxStamina;
    }

    public boolean isExhausted() {
        return exhaustionLocked;
    }

    public boolean isMoving() {
        return moving;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }

    public Hitbox getHitbox() {
        return hitbox;
    }

    // the feet area in game units (the same Rectangle is reused, so don't keep it)
    public Rectangle getFeetBounds() {
        return feetBounds.set(getCoreX() - FEET_WIDTH / 2f, y + FEET_OFFSET_Y, FEET_WIDTH, FEET_HEIGHT);
    }

    // multiplier for the ground under the feet, e.g. 0.55 in shallow water
    public void setTerrainSpeedMultiplier(float multiplier) {
        terrainSpeedMultiplier = multiplier;
    }
}
