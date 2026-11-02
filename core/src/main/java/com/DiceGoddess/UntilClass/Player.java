package com.DiceGoddess.UntilClass;


import com.DiceGoddess.UntilClass.collision.Collidable;
import com.DiceGoddess.UntilClass.collision.CollisionSystem;
import com.DiceGoddess.UntilClass.collision.Hitbox;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import java.util.ArrayList;
import com.DiceGoddess.UntilClass.world.Building;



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




    public void update(float delta, TestWall wall, ArrayList<Building> buildings, ArrayList<TestWall> solids) {
        float moveX = 0;
        float moveY = 0;

        if (Gdx.input.isKeyPressed(Input.Keys.W)) moveY += 1;
        if (Gdx.input.isKeyPressed(Input.Keys.S)) moveY -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.A)) moveX -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.D)) moveX += 1;

        if (moveX != 0 || moveY != 0) {
            float length = (float) Math.sqrt(moveX * moveX + moveY * moveY);

            moveX /= length;
            moveY /= length;

            float currentSpeed = speed;

            if (Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) ||
                Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT)) {
                currentSpeed *= 1.5f;
            }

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
