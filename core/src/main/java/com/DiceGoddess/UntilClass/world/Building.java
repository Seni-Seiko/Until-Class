package com.DiceGoddess.UntilClass.world;

import com.DiceGoddess.UntilClass.collision.Collidable;
import com.DiceGoddess.UntilClass.collision.Hitbox;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class Building implements Collidable {

    private float x;
    private float y;
    private float width;
    private float height;

    private Color roofColor;
    private Hitbox hitbox;

    public Building(float x, float y, float width, float height, Color roofColor) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.roofColor = roofColor;

        hitbox = new Hitbox(0, 0, width, height);
    }

    public void draw(ShapeRenderer shape) {
        shape.setColor(0.08f, 0.08f, 0.08f, 0.4f);
        shape.rect(x + 8f, y - 8f, width, height);

        shape.setColor(0.65f, 0.55f, 0.42f, 1f);
        shape.rect(x, y, width, height);

        shape.setColor(roofColor);
        shape.rect(x + 8f, y + 8f, width - 16f, height - 16f);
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
