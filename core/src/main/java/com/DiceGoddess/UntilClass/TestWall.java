package com.DiceGoddess.UntilClass;

import com.DiceGoddess.UntilClass.collision.Collidable;
import com.DiceGoddess.UntilClass.collision.Hitbox;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class TestWall implements Collidable {

    private float x;
    private float y;

    private float width;
    private float height;

    private Hitbox hitbox;

    public TestWall(float x, float y, float width, float height) {

        this.x = x;
        this.y = y;

        this.width = width;
        this.height = height;

        hitbox = new Hitbox(
            0,
            0,
            width,
            height
        );
    }

    public void draw(ShapeRenderer shape) {
        shape.rect(x, y, width, height);
    }

    @Override
    public float getX() {
        return x;
    }

    @Override
    public float getY() {
        return y;
    }

    @Override
    public Hitbox getHitbox() {
        return hitbox;
    }
}
