package com.DiceGoddess.UntilClass.world;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

// One water shape from the Tiled "water_zones" layer, in game units.
// Works for any polygon shape, including ones that bend inward.
public class WaterZone {

    private final float[] vertices;   // x0, y0, x1, y1, ... in game units
    private final Polygon polygon;
    private final Rectangle bounds;
    private final WaterType type;

    // temporary points so checks don't create new objects every frame
    private final Vector2 a = new Vector2(), b = new Vector2(), c = new Vector2(), d = new Vector2();

    public WaterZone(float[] vertices, WaterType type) {
        this.vertices = vertices;
        this.polygon = new Polygon(vertices);
        this.bounds = polygon.getBoundingRectangle();
        this.type = type;
    }

    public WaterType getType() {
        return type;
    }

    // box around the whole shape
    public Rectangle getBounds() {
        return bounds;
    }

    // is this point inside the shape?
    public boolean contains(float x, float y) {
        return polygon.contains(x, y);
    }

    // true if the rectangle touches this shape at all
    public boolean overlaps(Rectangle r) {
        if (!bounds.overlaps(r)) return false;

        // a corner of the rectangle is inside the shape
        if (polygon.contains(r.x, r.y) || polygon.contains(r.x + r.width, r.y)
            || polygon.contains(r.x, r.y + r.height) || polygon.contains(r.x + r.width, r.y + r.height)) {
            return true;
        }

        // a point of the shape is inside the rectangle
        for (int i = 0; i < vertices.length; i += 2) {
            if (r.contains(vertices[i], vertices[i + 1])) return true;
        }

        // an edge of the shape crosses an edge of the rectangle
        float[] rect = {r.x, r.y, r.x + r.width, r.y, r.x + r.width, r.y + r.height, r.x, r.y + r.height};
        for (int i = 0; i < vertices.length; i += 2) {
            int j = (i + 2) % vertices.length;
            a.set(vertices[i], vertices[i + 1]);
            b.set(vertices[j], vertices[j + 1]);
            for (int k = 0; k < rect.length; k += 2) {
                int m = (k + 2) % rect.length;
                c.set(rect[k], rect[k + 1]);
                d.set(rect[m], rect[m + 1]);
                if (Intersector.intersectSegments(a, b, c, d, null)) return true;
            }
        }
        return false;
    }

    // outline for debug mode; call between shape.begin(Line) and shape.end()
    public void drawDebug(ShapeRenderer shape) {
        shape.polygon(vertices);
    }
}
