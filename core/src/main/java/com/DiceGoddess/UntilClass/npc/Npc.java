package com.DiceGoddess.UntilClass.npc;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

// One person standing on the map (a vendor...). Placed like the player: (x, y) is the Tiled point, adjust if ganahan i isbog sa tiled,
// and the picture is drawn the same size as the player.
public class Npc {

    private static final float DRAW_SIZE = 64f;     // same as the player
    private static final float DRAW_OFFSET = 16f;   // the player is drawn from (x - 16, y - 16) too
    private static final float LOOK_DISTANCE = 220f; // turns to look at the player when this close

    private final String id;
    private final float x, y;
    private final Texture front, left, right;
    private final Texture defaultFacing;
    private Texture facing;

    public Npc(String id, float x, float y, Texture front, Texture left, Texture right, String facingName) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.front = front;
        this.left = left != null ? left : front;
        this.right = right != null ? right : front;
        switch (facingName == null ? "" : facingName.toLowerCase()) {
            case "left":  defaultFacing = this.left; break;
            case "right": defaultFacing = this.right; break;
            default:      defaultFacing = front;      // down / front / up (no back picture)
        }
        facing = defaultFacing;
    }

    // looks at the player when they are close, otherwise faces the way it was placed in Tiled
    public void update(float playerCoreX, float playerCoreY) {
        float dx = playerCoreX - getCoreX();
        float dy = playerCoreY - getCoreY();
        if (dx * dx + dy * dy > LOOK_DISTANCE * LOOK_DISTANCE) {
            facing = defaultFacing;
        } else if (Math.abs(dx) > Math.abs(dy)) {
            facing = dx < 0 ? left : right;
        } else {
            facing = front;
        }
    }

    public void draw(SpriteBatch batch) {
        batch.draw(facing, x - DRAW_OFFSET, y - DRAW_OFFSET, DRAW_SIZE, DRAW_SIZE);
    }

    public String getId() {
        return id;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    // middle of the body, same as Player.getCoreX/Y
    public float getCoreX() {
        return x + 16f;
    }

    public float getCoreY() {
        return y + 16f;
    }
}
