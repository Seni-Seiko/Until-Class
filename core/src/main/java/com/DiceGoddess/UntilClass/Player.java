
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
    private float staminaLastFrame = 100f;   // stamina at the end of last frame (to see the moment it runs out)
    private static final float SPRINT_RESUME = 20f;   // after running out: stamina needed before you can sprint again
    private boolean needsRest = false;                // ran out, and not back up to SPRINT_RESUME yet


    private float width = 32;
    private float height = 32;

    private float maxStamina = 100f;
    private float stamina = 100f;
    private float sprintDrain = 20f;      // per second while sprinting
    private float staminaRecovery = 15f;  // per second while standing still (up to full)
    private float walkRecovery = 6f;      // per second while walking: set each day from the weather (Weather.java);
                                          // none while Soaked or wading in floodwater
    private boolean walkRegen = true;     // false while in floodwater (the game sets it every frame)
    private static final float SPRINT_MULTIPLIER = 1.6f;   // sprint speed = walk speed x this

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

    // ---- getting hit by a vehicle (change these to tune it) ----
    private static final float HIT_STAMINA_LOSS = 30f;  // stamina lost per hit
    private static final float STUN_TIME = 1f;          // seconds Andrew can't move after a hit
    private static final float BRANCH_STAMINA_LOSS = 15f; // touching the fallen branch (see branchHit)
    private static final float BRANCH_STUN_TIME = 0.5f;
    private static final float SAFE_TIME = 2f;         // seconds after a hit when another hit doesn't count (he blinks)
    private static final float KNOCK_SPEED = 600f;      // how hard he is pushed away (slows down to 0)
    private static final float KNOCK_TIME = 0.3f;       // how long the push lasts
    private static final float SLIP_STUN_TIME = 0.8f;   // slipping on a wet road: shorter than a car hit
    private static final float SLIP_STAMINA_LOSS = 15f;
    private float stunTimer = 0f;
    private boolean slipping = false;   // the current stun is from slipping (not a car)
    private boolean hurt = false;       // hit by a car and not treated yet
    private boolean soaked = false;     // walking in the rain without protection
    public static final float HURT_SPEED = 0.7f;      // hurt: walk at 70% speed
    public static final float SOAKED_SPEED = 0.75f;   // soaked: walk at 75% speed (both: about 53%)
    private float safeTimer = 0f;
    private float knockTimer = 0f;
    private float knockDirX = 0f, knockDirY = 0f;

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

        // lower body: 20 wide (centred like before), from the feet (y - 16) up 20, to about the waist.
        // Was (6, 6, 20, 20), the middle of the sprite: cars only hit once they reached his chest,
        // and his head went into walls above him.
        hitbox = new Hitbox(6, -16, 20, 20);
    }

    // start of a new day: stand at the spawn point, rested
    public void resetForNewDay(float x, float y) {
        this.x = x;
        this.y = y;
        stamina = maxStamina;
        staminaLastFrame = maxStamina;
        exhaustionLocked = false;
        exhaustionTimer = 0f;
        needsRest = false;
        regenDelayTimer = 0f;
        wasSprinting = false;
        moving = false;
        terrainSpeedMultiplier = 1f;
        hurt = false;   // a new day: rested and fine
        stunTimer = 0f;
        safeTimer = 0f;
        knockTimer = 0f;
    }

    // hit by a vehicle: pushed in the direction (dirX, dirY), stunned, loses stamina, then blinks for a bit
    public void takeHit(float dirX, float dirY) {
        knockDown(dirX, dirY, KNOCK_TIME, STUN_TIME, SAFE_TIME, HIT_STAMINA_LOSS);
        slipping = false;
    }

    // touched the fallen branch (and its wire): a small push back, a short stun and some stamina (lighter than a car)
    public void branchHit(float dirX, float dirY) {
        knockDown(dirX, dirY, KNOCK_TIME * 0.5f, BRANCH_STUN_TIME, SAFE_TIME, BRANCH_STAMINA_LOSS);
        slipping = false;
    }

    // slipped on a wet road: a short stun and a small slide forward (weaker than a car hit)
    public void slip(float dirX, float dirY) {
        knockDown(dirX, dirY, KNOCK_TIME * 0.5f, SLIP_STUN_TIME, SLIP_STUN_TIME, SLIP_STAMINA_LOSS);
        slipping = true;
    }

    // on the ground from a slip right now (the game shows the slip picture)
    public boolean isSlipping() {
        return slipping && stunTimer > 0f;
    }

    // pushed in the direction (dirX, dirY) for pushTime, can't move for stunTime, other hits don't count
    // for safeTime, and loses some stamina
    private void knockDown(float dirX, float dirY, float pushTime, float stunTime, float safeTime, float staminaLoss) {
        float length = (float) Math.sqrt(dirX * dirX + dirY * dirY);
        if (length == 0f) {
            dirY = -1f;   // no direction: push down
            length = 1f;
        }
        knockDirX = dirX / length;
        knockDirY = dirY / length;
        knockTimer = pushTime;
        stunTimer = stunTime;
        safeTimer = safeTime;
        stamina = Math.max(0f, stamina - staminaLoss);
        wasSprinting = false;
    }

    // today's walking regen (stamina per second), from the weather
    public void setWalkRecovery(float perSecond) {
        walkRecovery = perSecond;
    }

    // false while wading in floodwater: walking doesn't get stamina back there
    public void setWalkRegen(boolean on) {
        walkRegen = on;
    }

    // lose stamina from outside (e.g. wading through floodwater)
    public void drainStamina(float amount) {
        stamina = Math.max(0f, stamina - amount);
    }

    // move somewhere else instantly (getting off a jeepney); stamina and statuses stay the same
    public void teleport(float newX, float newY) {
        x = newX;
        y = newY;
        knockTimer = 0f;
        stunTimer = 0f;
        moving = false;
    }

    // get stamina back (Water, Snack)
    public void addStamina(float amount) {
        stamina = Math.min(maxStamina, stamina + amount);
        if (stamina > 0f) exhaustionLocked = false;
    }

    // stand still for a moment (eating a snack); no push, no blinking
    public void freeze(float seconds) {
        stunTimer = Math.max(stunTimer, seconds);
        knockTimer = 0f;
        slipping = false;
    }

    // ---- statuses from the items system ----
    // hurt (hit by a car): walks slower until First Aid
    public void setHurt(boolean hurt) {
        this.hurt = hurt;
    }

    public boolean isHurt() {
        return hurt;
    }

    // soaked (rain without umbrella/raincoat): slower, and walking tires you faster
    public void setSoaked(boolean soaked) {
        this.soaked = soaked;
    }

    // how much hurt / soaked slow you down right now (1 = normal); the walk animation uses it too
    public float getStatusSpeed() {
        return (hurt ? HURT_SPEED : 1f) * (soaked ? SOAKED_SPEED : 1f);
    }

    public boolean isSoaked() {
        return soaked;
    }

    // running with SHIFT right now
    public boolean isSprinting() {
        return wasSprinting;
    }

    public boolean isStunned() {
        return stunTimer > 0f;
    }

    // true while blinking after a hit (another hit doesn't count)
    public boolean isInvulnerable() {
        return safeTimer > 0f;
    }

    // for blinking: how much safe time is left
    public float getSafeTimer() {
        return safeTimer;
    }

    // stunned: no walking, just the push (it still stops at walls)
    private void updateStunned(float delta, TestWall wall, ArrayList<Building> buildings, ArrayList<TestWall> solids) {
        stunTimer -= delta;
        moving = false;
        if (knockTimer <= 0f) return;

        float speedNow = KNOCK_SPEED * (knockTimer / KNOCK_TIME);   // slows down to 0
        knockTimer -= delta;
        float stepX = knockDirX * speedNow * delta;
        float stepY = knockDirY * speedNow * delta;

        x += stepX;
        if (isColliding(wall, buildings, solids)) x -= stepX;
        y += stepY;
        if (isColliding(wall, buildings, solids)) y -= stepY;
    }


    public void update(float delta, TestWall wall, ArrayList<Building> buildings, ArrayList<TestWall> solids) {
        if (safeTimer > 0f) safeTimer -= delta;
        if (stunTimer > 0f) {
            updateStunned(delta, wall, buildings, solids);
            return;
        }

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

        // after running out, sprinting stays off until stamina is back up to SPRINT_RESUME (otherwise holding SHIFT
        // would sprint on the first bit of stamina, drain it straight back to 0, and keep you stuck at 0)
        if (needsRest && stamina >= SPRINT_RESUME) needsRest = false;
        boolean sprinting = moving && shiftPressed && !exhaustionLocked && !needsRest && stamina > 0;

        if (!exhaustionLocked) {
            if (wasSprinting && !shiftPressed && stamina > 0) {
                regenDelayTimer = 0.5f;
            }

            if (sprinting) {
                stamina = Math.max(0, stamina - sprintDrain * delta);
            } else if (regenDelayTimer > 0) {
                regenDelayTimer = Math.max(0, regenDelayTimer - delta);   // a moment after sprinting, then it refills
            } else if (moving) {
                // walking gets stamina back too: slower than standing still, and slower the worse the weather.
                // None while Soaked (stay dry with the Umbrella / Raincoat), or wading in floodwater.
                if (walkRegen && !soaked) {
                    stamina = Math.min(maxStamina, stamina + walkRecovery * delta);
                }
            } else {
                stamina = Math.min(maxStamina, stamina + staminaRecovery * delta);
            }

            // exhausted only at the moment stamina RUNS OUT (from above 0, by running or floodwater). Not again
            // straight after, while it sits at 0 with nothing refilling it (Soaked / in floodwater): that used to
            // restart the exhaustion every frame and kept the player stuck exhausted at 0.
            if (stamina <= 0) {
                stamina = 0;
                if (staminaLastFrame > 0f) {
                    exhaustionLocked = true;
                    exhaustionTimer = EXHAUSTION_DURATION;
                    needsRest = true;   // no sprinting until SPRINT_RESUME
                }
            }
        }
        staminaLastFrame = stamina;

        wasSprinting = sprinting;

        if (moving) {
            float length = (float) Math.sqrt(moveX * moveX + moveY * moveY);

            moveX /= length;
            moveY /= length;

            float currentSpeed = speed;

            if (exhaustionLocked) {
                currentSpeed *= 0.85f;
            } else if (sprinting) {
                currentSpeed *= SPRINT_MULTIPLIER;
            }

            currentSpeed *= terrainSpeedMultiplier;
            if (hurt) currentSpeed *= HURT_SPEED;
            if (soaked) currentSpeed *= SOAKED_SPEED;   // wet clothes: heavier, slower steps

            float movementX = moveX * currentSpeed * delta;
            float movementY = moveY * currentSpeed * delta;

            // vehicles are solid too: you can't walk into (or over) one. One you're already touching
            // (it drove into you) doesn't trap you, so you can always step out of it.
            markTouchedVehicles();

            x += movementX;

            if (isColliding(wall, buildings, solids) || walksIntoVehicle()) {
                x -= movementX;
            }

            y += movementY;

            if (isColliding(wall, buildings, solids) || walksIntoVehicle()) {
                y -= movementY;
            }
        }
    }

    // ---- vehicles as obstacles (the game fills vehicleBoxes() every frame, before update) ----
    private final ArrayList<Rectangle> vehicleBoxes = new ArrayList<>();
    private boolean[] touchedBefore = new boolean[0];

    public ArrayList<Rectangle> vehicleBoxes() {
        return vehicleBoxes;
    }

    // which vehicles the body is already overlapping before this step
    private void markTouchedVehicles() {
        if (touchedBefore.length < vehicleBoxes.size()) touchedBefore = new boolean[vehicleBoxes.size() * 2];
        Rectangle body = getBodyBounds();
        for (int i = 0; i < vehicleBoxes.size(); i++) touchedBefore[i] = body.overlaps(vehicleBoxes.get(i));
    }

    // this step makes the body overlap a vehicle it wasn't overlapping before
    private boolean walksIntoVehicle() {
        Rectangle body = getBodyBounds();
        for (int i = 0; i < vehicleBoxes.size(); i++) {
            if (!touchedBefore[i] && body.overlaps(vehicleBoxes.get(i))) return true;
        }
        return false;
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

    // the body box that walls stop (the collision hitbox), in game units (reused Rectangle, don't keep it)
    public Rectangle getBodyBounds() {
        return bodyBounds.set(hitbox.getX(x), hitbox.getY(y), hitbox.getWidth(), hitbox.getHeight());
    }
    private final Rectangle bodyBounds = new Rectangle();

    // the feet area in game units (the same Rectangle is reused, so don't keep it)
    public Rectangle getFeetBounds() {
        return feetBounds.set(getCoreX() - FEET_WIDTH / 2f, y + FEET_OFFSET_Y, FEET_WIDTH, FEET_HEIGHT);
    }

    // multiplier for the ground under the feet, e.g. 0.55 in shallow water
    public void setTerrainSpeedMultiplier(float multiplier) {
        terrainSpeedMultiplier = multiplier;
    }
}
