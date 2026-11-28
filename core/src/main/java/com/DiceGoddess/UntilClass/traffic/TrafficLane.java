package com.DiceGoddess.UntilClass.traffic;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;

import java.util.List;

// One polyline from the Tiled "traffic" layer: the path vehicles drive along, start to end.
public class TrafficLane {

    private final float[] points;        // x0, y0, x1, y1, ... in game units
    private final float[] distanceAt;    // distance along the lane at each point
    private final float length;

    private final List<VehicleType> allowedTypes;
    private final float speed;           // game units per second
    private final float spawnInterval;   // seconds between new vehicles
    private final int maxVehicles;

    public TrafficLane(float[] points, List<VehicleType> allowedTypes, float speed, float spawnInterval, int maxVehicles) {
        this.points = points;
        this.allowedTypes = allowedTypes;
        this.speed = speed;
        this.spawnInterval = spawnInterval;
        this.maxVehicles = maxVehicles;

        int count = points.length / 2;
        distanceAt = new float[count];
        float total = 0f;
        for (int i = 1; i < count; i++) {
            total += Vector2.dst(points[2 * i - 2], points[2 * i - 1], points[2 * i], points[2 * i + 1]);
            distanceAt[i] = total;
        }
        length = total;
    }

    public float getLength() {
        return length;
    }

    public List<VehicleType> getAllowedTypes() {
        return allowedTypes;
    }

    public float getSpeed() {
        return speed;
    }

    public float getSpawnInterval() {
        return spawnInterval;
    }

    public int getMaxVehicles() {
        return maxVehicles;
    }

    // the point at a distance along the lane (written into out), and the direction of travel there
    public Direction pointAt(float distance, Vector2 out) {
        distance = Math.max(0f, Math.min(length, distance));
        int i = 1;
        while (i < distanceAt.length - 1 && distanceAt[i] < distance) i++;

        float x0 = points[2 * i - 2], y0 = points[2 * i - 1];
        float x1 = points[2 * i], y1 = points[2 * i + 1];
        float segment = distanceAt[i] - distanceAt[i - 1];
        float t = segment <= 0f ? 0f : (distance - distanceAt[i - 1]) / segment;

        out.set(x0 + (x1 - x0) * t, y0 + (y1 - y0) * t);
        return Direction.of(x1 - x0, y1 - y0);
    }

    // lane line for debug mode; call between shape.begin(Line) and shape.end()
    public void drawDebug(ShapeRenderer shape) {
        shape.polyline(points);
    }
}
