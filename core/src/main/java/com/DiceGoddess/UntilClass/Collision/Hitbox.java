package com.DiceGoddess.UntilClass.collision;

public class Hitbox {

    private float offsetX;
    private float offsetY;

    private float width;
    private float height;

    public Hitbox(float offsetX, float offsetY, float width, float height) {
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.width = width;
        this.height = height;
    }

    public float getX(float objectX) {
        return objectX + offsetX;
    }

    public float getY(float objectY) {
        return objectY + offsetY;
    }

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }
}
