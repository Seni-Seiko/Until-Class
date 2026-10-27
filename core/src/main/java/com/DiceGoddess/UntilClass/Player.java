package com.DiceGoddess.UntilClass;


import com.DiceGoddess.UntilClass.collision.Collidable;
import com.DiceGoddess.UntilClass.collision.CollisionSystem;
import com.DiceGoddess.UntilClass.collision.Hitbox;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;



public class Player implements Collidable{

    private float x;
    private float y;

    private float speed;

    private float width = 32;
    private float height = 32;

    private Hitbox hitbox;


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

        hitbox = new Hitbox(
            6,   // offset X
            6,   // offset Y
            20,  // width
            20   // height
        );
    }




        public void update(float delta, TestWall wall) {

            float moveX = 0;
            float moveY = 0;

            if (Gdx.input.isKeyPressed(Input.Keys.W)) {
                moveY += 1;
            }

            if (Gdx.input.isKeyPressed(Input.Keys.S)) {
                moveY -= 1;
            }

            if (Gdx.input.isKeyPressed(Input.Keys.A)) {
                moveX -= 1;
            }

            if (Gdx.input.isKeyPressed(Input.Keys.D)) {
                moveX += 1;
            }

            if (moveX != 0 || moveY != 0) {

                float length = (float) Math.sqrt(
                    moveX * moveX + moveY * moveY
                );

                moveX /= length;
                moveY /= length;

                float movementX = moveX * speed * delta;
                float movementY = moveY * speed * delta;

                float newX = x + movementX;
                float newY = y + movementY;

                x = newX;

                if (CollisionSystem.overlaps(this, wall)) {
                    x -= movementX;
                }

                y = newY;

                if (CollisionSystem.overlaps(this, wall)) {
                    y -= movementY;
                }
            }
        }


    public void draw(ShapeRenderer shape) {

        shape.rect(
            x,
            y,
            width,
            height
        );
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
}
