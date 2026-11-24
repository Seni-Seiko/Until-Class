package com.DiceGoddess.UntilClass.traffic;

import com.DiceGoddess.UntilClass.collision.Collidable;
import com.DiceGoddess.UntilClass.collision.Hitbox;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

// A car, jeepney or motorcycle driving along one TrafficLane.
public class Vehicle implements Collidable {

    private static final float MAP_SCALE = 2f;       // pictures are drawn at the map's 2x scale
    public static final float LOOK_AHEAD = 100f;     // how far ahead it checks for the player and brakes, on a dry road (game units)

    private final VehicleType type;
    private final String color;
    private final TrafficLane lane;

    private float distance = 0f;                     // how far along the lane it is
    private Direction direction;
    private final Vector2 center = new Vector2();
    private boolean stopped = false;

    // size along and across the road; the hitbox swaps them when driving up/down
    private final float longSide, shortSide;
    private final Hitbox horizontalHitbox, verticalHitbox;

    public Vehicle(VehicleType type, String color, TrafficLane lane, VehicleArt art) {
        this(type, color, lane, art, 0f);
    }

    // startDistance = how far along the lane it starts (0 = the beginning)
    public Vehicle(VehicleType type, String color, TrafficLane lane, VehicleArt art, float startDistance) {
        this.type = type;
        this.color = color;
        this.lane = lane;
        this.distance = startDistance;
        this.direction = lane.pointAt(startDistance, center);

        Texture right = art.get(type, color, Direction.RIGHT);
        float scale = MAP_SCALE * type.getDrawScale();
        longSide = (right != null ? right.getWidth() : 64) * scale;
        shortSide = (right != null ? right.getHeight() : 32) * scale;
        horizontalHitbox = new Hitbox(0, 0, longSide, shortSide);
        verticalHitbox = new Hitbox(0, 0, shortSide, longSide);
    }

    // moves forward unless blockedAhead; returns false once it has reached the end of the lane
    public boolean update(float delta, boolean blockedAhead) {
        stopped = blockedAhead;
        if (!stopped) {
            distance += lane.getSpeed() * type.getSpeedScale() * delta;
        }
        direction = lane.pointAt(distance, center);
        return distance < lane.getLength();
    }

    public void draw(SpriteBatch batch, VehicleArt art) {
        Texture t = art.get(type, color, direction);
        if (t == null) return;
        Hitbox box = getHitbox();
        batch.draw(t, getX(), getY(), box.getWidth(), box.getHeight());
    }

    // area just in front of the vehicle, written into out
    public Rectangle frontArea(Rectangle out, float lookAhead) {
        float x = getX(), y = getY();
        Hitbox box = getHitbox();
        switch (direction) {
            case RIGHT: return out.set(x + box.getWidth(), y, lookAhead, box.getHeight());
            case LEFT:  return out.set(x - lookAhead, y, lookAhead, box.getHeight());
            case UP:    return out.set(x, y + box.getHeight(), box.getWidth(), lookAhead);
            default:    return out.set(x, y - lookAhead, box.getWidth(), lookAhead);
        }
    }

    public float getDistance() {
        return distance;
    }

    public float getLength() {
        return longSide;
    }

    public TrafficLane getLane() {
        return lane;
    }

    public boolean isStopped() {
        return stopped;
    }

    // driving left/right (true) or up/down (false)
    public boolean isHorizontal() {
        return direction.isHorizontal();
    }

    public float getCenterX() {
        return center.x;
    }

    public float getCenterY() {
        return center.y;
    }

    // bottom-left corner (the lane runs through the middle of the vehicle)
    @Override
    public float getX() {
        return center.x - getHitbox().getWidth() / 2f;
    }

    @Override
    public float getY() {
        return center.y - getHitbox().getHeight() / 2f;
    }

    @Override
    public Hitbox getHitbox() {
        return direction.isHorizontal() ? horizontalHitbox : verticalHitbox;
    }
}
