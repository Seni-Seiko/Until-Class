package com.DiceGoddess.UntilClass.world;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.PolygonMapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Rectangle;

import java.util.ArrayList;

// Loads the water shapes from the Tiled object layer "water_zones" and answers
// "is the player in water, and how slow should they be?"
// Each shape can have a string property "water" (see WaterType for the allowed values).
// Shapes without it count as DEFAULT_TYPE.
public class WaterZoneManager {

    public static final String LAYER_NAME = "water_zones";
    private static final WaterType DEFAULT_TYPE = WaterType.SHALLOW;

    private final ArrayList<WaterZone> zones = new ArrayList<>();

    // scale = how much bigger the map is drawn than in Tiled (2 in this game)
    public WaterZoneManager(TiledMap map, float scale) {
        MapLayer layer = null;
        for (MapLayer l : map.getLayers()) {
            if (l.getName().equalsIgnoreCase(LAYER_NAME)) {
                layer = l;
                break;
            }
        }

        if (layer == null) {
            Gdx.app.log("Map", "No " + LAYER_NAME + " object layer");
            return;
        }

        for (MapObject obj : layer.getObjects()) {
            String water = obj.getProperties().get("water", "", String.class);
            // no "water" property (or left empty) = shallow; a typo is still skipped and logged
            WaterType type = water.trim().isEmpty() ? DEFAULT_TYPE : WaterType.fromTiledName(water);
            if (type == null) {
                Gdx.app.log("Map", LAYER_NAME + ": skipped object id " + obj.getProperties().get("id") + ", unknown water value '" + water + "'");
                continue;
            }

            float[] vertices = readVertices(obj, scale);
            if (vertices == null) {
                Gdx.app.log("Map", LAYER_NAME + ": skipped object id " + obj.getProperties().get("id") + ", only polygons and rectangles are supported");
                continue;
            }
            zones.add(new WaterZone(vertices, type));
        }

        Gdx.app.log("Map", "Water zones: " + zones.size());
    }

    // the shape's points in game units, or null if it isn't a polygon or rectangle
    private static float[] readVertices(MapObject obj, float scale) {
        if (obj instanceof PolygonMapObject) {
            float[] world = ((PolygonMapObject) obj).getPolygon().getTransformedVertices();
            if (world.length < 6) return null;   // needs at least 3 points
            float[] scaled = new float[world.length];
            for (int i = 0; i < world.length; i++) scaled[i] = world[i] * scale;
            return scaled;
        }
        if (obj instanceof RectangleMapObject) {
            Rectangle r = ((RectangleMapObject) obj).getRectangle();
            if (r.width <= 0 || r.height <= 0) return null;
            float x = r.x * scale, y = r.y * scale, w = r.width * scale, h = r.height * scale;
            return new float[]{x, y, x + w, y, x + w, y + h, x, y + h};
        }
        return null;
    }

    // speed multiplier for the given feet area: 1 on dry land, the slowest water it touches otherwise
    public float speedMultiplierAt(Rectangle feet) {
        float multiplier = 1f;
        for (WaterZone zone : zones) {
            if (zone.overlaps(feet)) {
                multiplier = Math.min(multiplier, zone.getType().getSpeedMultiplier());
            }
        }
        return multiplier;
    }

    public boolean isInWater(Rectangle feet) {
        for (WaterZone zone : zones) {
            if (zone.overlaps(feet)) return true;
        }
        return false;
    }

    // blue outlines in debug mode; call between shape.begin(Line) and shape.end()
    public void drawDebug(ShapeRenderer shape) {
        shape.setColor(Color.CYAN);
        for (WaterZone zone : zones) {
            zone.drawDebug(shape);
        }
    }
}
