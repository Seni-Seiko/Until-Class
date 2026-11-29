package com.DiceGoddess.UntilClass.world;

import com.DiceGoddess.UntilClass.TestWall;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.PolygonMapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.EarClippingTriangulator;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ShortArray;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

// Storm hazards that only show up on some days, from two Tiled object layers:
//
//   flood_zones  polygons or rectangles of water
//                  days  = 3,5         which days it is there (default: 3,5)
//                  depth = deep        deep = floodwater (very slow, dangerous, goes on the risk log)
//                          shallow     shallow = rain puddle (a little slower)
//   blockers     rectangles you can't walk through (a fallen branch with a wire)
//                  days  = 4,5         which days it is there (default: 4,5)
//
// Nothing is drawn in the map tiles: the game draws the water and the branch itself, only on those days.
public class Hazards {

    private static final String FLOOD_LAYER = "flood_zones";
    private static final String BLOCKER_LAYER = "blockers";
    private static final String DEFAULT_FLOOD_DAYS = "3,5";
    private static final String DEFAULT_BLOCKER_DAYS = "4,5";

    // ---- colors (change to adjust the look) ----
    private static final Color FLOOD = new Color(0.42f, 0.31f, 0.18f, 0.88f);     // muddy brown water
    private static final Color FLOOD_SHINE = new Color(0.62f, 0.5f, 0.32f, 0.5f); // moving lighter streaks
    private static final Color PUDDLE = new Color(0.35f, 0.47f, 0.62f, 0.55f);    // grey-blue
    private static final Color BRANCH = new Color(0.36f, 0.22f, 0.1f, 1f);
    private static final Color BRANCH_DARK = new Color(0.22f, 0.13f, 0.06f, 1f);
    private static final Color LEAVES = new Color(0.2f, 0.45f, 0.18f, 1f);
    // ----------------------------------------------

    private static class Water {
        final WaterZone zone;
        final float[] vertices;
        final short[] triangles;   // for filling the shape
        final HashSet<Integer> days;
        Water(WaterZone zone, float[] vertices, short[] triangles, HashSet<Integer> days) {
            this.zone = zone;
            this.vertices = vertices;
            this.triangles = triangles;
            this.days = days;
        }
    }

    private static class Blocker {
        final Rectangle area;
        final TestWall wall;
        final HashSet<Integer> days;
        Blocker(Rectangle area, HashSet<Integer> days) {
            this.area = area;
            this.wall = new TestWall(area.x, area.y, area.width, area.height);
            this.days = days;
        }
    }

    private final ArrayList<Water> waters = new ArrayList<>();
    private final ArrayList<Blocker> blockers = new ArrayList<>();
    private final ArrayList<Water> todayWater = new ArrayList<>();
    private final ArrayList<Blocker> todayBlockers = new ArrayList<>();
    private final ArrayList<TestWall> todayWalls = new ArrayList<>();
    private final Texture branchPicture;   // hazards/branch.png if it exists
    private float time = 0f;

    // scale = how much bigger the map is drawn than in Tiled (2 in this game)
    public Hazards(TiledMap map, float scale) {
        EarClippingTriangulator triangulator = new EarClippingTriangulator();
        MapLayer floodLayer = layer(map, FLOOD_LAYER);
        if (floodLayer != null) {
            for (MapObject obj : floodLayer.getObjects()) {
                float[] v = vertices(obj, scale);
                if (v == null) continue;
                String depth = text(obj.getProperties().get("depth"));
                WaterType type = depth.equalsIgnoreCase("shallow") ? WaterType.PUDDLE : WaterType.FLOOD;
                ShortArray tri = triangulator.computeTriangles(v);
                waters.add(new Water(new WaterZone(v, type), v, tri.toArray(),
                    days(obj.getProperties().get("days"), DEFAULT_FLOOD_DAYS)));
            }
        }
        MapLayer blockerLayer = layer(map, BLOCKER_LAYER);
        if (blockerLayer != null) {
            for (MapObject obj : blockerLayer.getObjects()) {
                if (!(obj instanceof RectangleMapObject)) continue;
                Rectangle r = ((RectangleMapObject) obj).getRectangle();
                if (r.width <= 0 || r.height <= 0) continue;
                blockers.add(new Blocker(new Rectangle(r.x * scale, r.y * scale, r.width * scale, r.height * scale),
                    days(obj.getProperties().get("days"), DEFAULT_BLOCKER_DAYS)));
            }
        }
        branchPicture = Gdx.files.internal("hazards/branch.png").exists() ? new Texture("hazards/branch.png") : null;
        if (branchPicture != null) branchPicture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        Gdx.app.log("Hazards", "Water shapes: " + waters.size() + ", blockers: " + blockers.size());
    }

    private static MapLayer layer(TiledMap map, String name) {
        for (MapLayer l : map.getLayers()) {
            if (l.getName().equalsIgnoreCase(name)) return l;
        }
        return null;
    }

    private static String text(Object value) {
        return value == null ? "" : value.toString().trim();
    }

    // "3, 5" -> {3, 5}
    private static HashSet<Integer> days(Object value, String fallback) {
        String s = text(value).isEmpty() ? fallback : text(value);
        HashSet<Integer> set = new HashSet<>();
        for (String part : s.split(",")) {
            try {
                set.add(Integer.parseInt(part.trim()));
            } catch (NumberFormatException e) {
                Gdx.app.error("Hazards", "can't read days value '" + s + "'");
            }
        }
        return set;
    }

    private static float[] vertices(MapObject obj, float scale) {
        if (obj instanceof PolygonMapObject) {
            float[] world = ((PolygonMapObject) obj).getPolygon().getTransformedVertices();
            if (world.length < 6) return null;
            float[] v = new float[world.length];
            for (int i = 0; i < world.length; i++) v[i] = world[i] * scale;
            return v;
        }
        if (obj instanceof RectangleMapObject) {
            Rectangle r = ((RectangleMapObject) obj).getRectangle();
            if (r.width <= 0 || r.height <= 0) return null;
            float x = r.x * scale, y = r.y * scale, w = r.width * scale, h = r.height * scale;
            return new float[]{x, y, x + w, y, x + w, y + h, x, y + h};
        }
        return null;
    }

    // ---- today ----

    // ---- hazard TILE layers (your own flood and branch tiles) ----
    // Any tile layer whose name starts with "hazard" (e.g. hazard_flood_3_5, hazard_branch) is a hazard:
    //   - it only shows on its days: the "days" layer property, or the numbers at the end of the name
    //     (hazard_flood_3_5 = days 3 and 5)
    //   - what it does comes from its name: "flood" = deep floodwater, "puddle" = rain puddle,
    //     "branch" or "block" = can't walk through
    //   - every painted tile counts, so paint the whole area (full road width for a branch)
    // When there are hazard tile layers, they are used INSTEAD of the flood_zones / blockers shapes
    // and the game doesn't draw its own water or branches.
    private static class TileHazard {
        final TiledMapTileLayer layer;
        final WaterType water;          // FLOOD or PUDDLE, or null for a branch
        final HashSet<Integer> days;
        TileHazard(TiledMapTileLayer layer, WaterType water, HashSet<Integer> days) {
            this.layer = layer;
            this.water = water;
            this.days = days;
        }
    }

    // ---- day-only OBJECT tile layers (e.g. objects_3_5): plain things that are only there on some days ----
    // A tile layer named "objects_<days>" (objects_3_5 = days 3 and 5, or a "days" layer property) only shows
    // on its days, and every painted tile is solid (can't be walked through), like a wall. Unlike hazards they
    // don't hurt and don't trigger "road blocked" lines. Like hazards, they stay off the minimap and full map until the Radio is used.
    private final ArrayList<TiledMapTileLayer> dayObjectLayers = new ArrayList<>();
    private final ArrayList<HashSet<Integer>> dayObjectDays = new ArrayList<>();
    private final ArrayList<Blocker> dayObjectWalls = new ArrayList<>();
    private final ArrayList<Blocker> todayObjectWalls = new ArrayList<>();

    private final ArrayList<TileHazard> tileHazards = new ArrayList<>();
    private final ArrayList<TileHazard> todayTileWater = new ArrayList<>();
    private final ArrayList<Blocker> tileBlockers = new ArrayList<>();
    private boolean useTiles = false;
    private float tileSize = 64f;     // one map tile in game units (32 px x the 2x scale)

    public void findDayLayers(TiledMap map, float scale) {
        for (MapLayer l : map.getLayers()) {
            if (l instanceof TiledMapTileLayer && l.getName().toLowerCase().startsWith("objects_")) {
                TiledMapTileLayer tiles = (TiledMapTileLayer) l;
                tileSize = tiles.getTileWidth() * scale;
                Object daysProp = l.getProperties().get("days");
                HashSet<Integer> layerDays = daysProp != null ? days(daysProp, "") : daysFromName(l.getName().toLowerCase());
                dayObjectLayers.add(tiles);
                dayObjectDays.add(layerDays);
                addTileWalls(tiles, layerDays, dayObjectWalls);
                Gdx.app.log("Hazards", "object layer '" + l.getName() + "' on days " + layerDays + " (solid)");
                continue;
            }
            if (!(l instanceof TiledMapTileLayer) || !l.getName().toLowerCase().startsWith("hazard")) continue;
            TiledMapTileLayer tiles = (TiledMapTileLayer) l;
            tileSize = tiles.getTileWidth() * scale;
            String name = l.getName().toLowerCase();
            Object daysProp = l.getProperties().get("days");
            HashSet<Integer> layerDays = daysProp != null ? days(daysProp, "") : daysFromName(name);

            if (name.contains("branch") || name.contains("block")) {
                addBranchWalls(tiles, layerDays);
                tileHazards.add(new TileHazard(tiles, null, layerDays));
            } else {
                WaterType water = name.contains("puddle") ? WaterType.PUDDLE : WaterType.FLOOD;
                tileHazards.add(new TileHazard(tiles, water, layerDays));
            }
            Gdx.app.log("Hazards", "tile layer '" + l.getName() + "' on days " + layerDays);
        }
        useTiles = !tileHazards.isEmpty();
        Gdx.app.log("Hazards", useTiles
            ? "using the hazard tile layers (the flood_zones / blockers shapes are ignored)"
            : "no hazard tile layers, using the flood_zones / blockers shapes and drawing them");
    }

    // "hazard_flood_3_5" -> {3, 5}
    private static HashSet<Integer> daysFromName(String name) {
        HashSet<Integer> set = new HashSet<>();
        for (String part : name.split("[^0-9]+")) {
            if (!part.isEmpty()) set.add(Integer.parseInt(part));
        }
        return set;
    }

    // every row of painted branch tiles becomes one wall (tiles side by side are joined)
    private void addBranchWalls(TiledMapTileLayer tiles, HashSet<Integer> layerDays) {
        addTileWalls(tiles, layerDays, tileBlockers);
    }

    // every row of painted tiles becomes one wall in out (tiles side by side are joined)
    private void addTileWalls(TiledMapTileLayer tiles, HashSet<Integer> layerDays, ArrayList<Blocker> out) {
        for (int row = 0; row < tiles.getHeight(); row++) {
            int start = -1;
            for (int col = 0; col <= tiles.getWidth(); col++) {
                boolean painted = col < tiles.getWidth() && tiles.getCell(col, row) != null;
                if (painted && start < 0) start = col;
                if (!painted && start >= 0) {
                    out.add(new Blocker(new Rectangle(start * tileSize, row * tileSize, (col - start) * tileSize, tileSize), layerDays));
                    start = -1;
                }
            }
        }
    }

    // is a tile painted on this layer anywhere under the rectangle?
    private boolean touchesTiles(TiledMapTileLayer layer, Rectangle r) {
        int c0 = (int) Math.floor(r.x / tileSize), c1 = (int) Math.floor((r.x + r.width) / tileSize);
        int r0 = (int) Math.floor(r.y / tileSize), r1 = (int) Math.floor((r.y + r.height) / tileSize);
        for (int row = r0; row <= r1; row++) {
            for (int col = c0; col <= c1; col++) {
                if (layer.getCell(col, row) != null) return true;
            }
        }
        return false;
    }

    // the hazard tile layers, so the minimap and the full map can leave them out (they're a surprise)
    public boolean isHazardLayer(MapLayer layer) {
        for (TileHazard t : tileHazards) if (t.layer == layer) return true;
        return false;
    }

    // the day-only object layers (objects_3_5...), so the minimap can leave them out
    public boolean isDayObjectLayer(MapLayer layer) {
        return dayObjectLayers.contains(layer);
    }

    // turn on the hazards for this day (call at the start of every day)
    public void setDay(int day) {
        todayWater.clear();
        todayBlockers.clear();
        todayWalls.clear();
        todayTileWater.clear();
        todayObjectWalls.clear();

        // day-only objects (objects_3_5...): shown and solid only on their days
        for (int i = 0; i < dayObjectLayers.size(); i++) dayObjectLayers.get(i).setVisible(dayObjectDays.get(i).contains(day));
        for (Blocker b : dayObjectWalls) {
            if (b.days.contains(day)) {
                todayObjectWalls.add(b);
                todayWalls.add(b.wall);
            }
        }

        if (useTiles) {
            for (TileHazard t : tileHazards) {
                boolean today = t.days.contains(day);
                t.layer.setVisible(today);
                if (today && t.water != null) todayTileWater.add(t);
            }
            for (Blocker b : tileBlockers) {
                if (b.days.contains(day)) {
                    todayBlockers.add(b);
                    todayWalls.add(b.wall);
                }
            }
            return;
        }

        for (Water w : waters) if (w.days.contains(day)) todayWater.add(w);
        for (Blocker b : blockers) {
            if (b.days.contains(day)) {
                todayBlockers.add(b);
                todayWalls.add(b.wall);
            }
        }
    }

    // the closest point of today's fallen branch to the box (the player's body), if within margin of it (else null).
    // The game hurts the player there (the branch has a wire on it).
    public Vector2 branchTouching(Rectangle box, float margin) {
        for (Blocker b : todayBlockers) {
            Rectangle a = b.area;
            if (a.x < box.x + box.width + margin && a.x + a.width > box.x - margin
                && a.y < box.y + box.height + margin && a.y + a.height > box.y - margin) {
                float cx = box.x + box.width / 2f, cy = box.y + box.height / 2f;
                return new Vector2(Math.max(a.x, Math.min(cx, a.x + a.width)), Math.max(a.y, Math.min(cy, a.y + a.height)));
            }
        }
        return null;
    }

    // today's blockers as walls (for the player's collision)
    public List<TestWall> getTodayWalls() {
        return todayWalls;
    }

    // today's blockers as shapes (so the GPS goes around them; it does NOT avoid floods on purpose)
    public List<Polygon> getTodayBlockerShapes() {
        ArrayList<Polygon> shapes = new ArrayList<>();
        ArrayList<Blocker> all = new ArrayList<>(todayBlockers);
        all.addAll(todayObjectWalls);   // the GPS goes around today's objects too
        for (Blocker b : all) {
            Rectangle r = b.area;
            shapes.add(new Polygon(new float[]{r.x, r.y, r.x + r.width, r.y, r.x + r.width, r.y + r.height, r.x, r.y + r.height}));
        }
        return shapes;
    }

    // today's deep floodwater as shapes (with the Radio, the GPS goes around them too)
    public List<Polygon> getTodayFloodShapes() {
        ArrayList<Polygon> shapes = new ArrayList<>();
        for (Water w : todayWater) {
            if (w.zone.getType() == WaterType.FLOOD) shapes.add(new Polygon(w.vertices));
        }
        for (TileHazard t : todayTileWater) {
            if (t.water != WaterType.FLOOD) continue;
            for (int row = 0; row < t.layer.getHeight(); row++) {
                for (int col = 0; col < t.layer.getWidth(); col++) {
                    if (t.layer.getCell(col, row) == null) continue;
                    float x = col * tileSize, y = row * tileSize;
                    shapes.add(new Polygon(new float[]{x, y, x + tileSize, y, x + tileSize, y + tileSize, x, y + tileSize}));
                }
            }
        }
        return shapes;
    }

    // are there floods or blocked roads today? (the Radio warns about them)
    public boolean hasDangerToday() {
        if (!todayBlockers.isEmpty()) return true;
        for (Water w : todayWater) if (w.zone.getType() == WaterType.FLOOD) return true;
        for (TileHazard t : todayTileWater) if (t.water == WaterType.FLOOD) return true;
        return false;
    }

    // slowest water speed under the feet today (1 = dry)
    public float speedMultiplierAt(Rectangle feet) {
        float slowest = 1f;
        for (Water w : todayWater) {
            if (w.zone.overlaps(feet)) slowest = Math.min(slowest, w.zone.getType().getSpeedMultiplier());
        }
        for (TileHazard t : todayTileWater) {
            if (touchesTiles(t.layer, feet)) slowest = Math.min(slowest, t.water.getSpeedMultiplier());
        }
        return slowest;
    }

    public boolean isInFlood(Rectangle feet) {
        for (Water w : todayWater) {
            if (w.zone.getType() == WaterType.FLOOD && w.zone.overlaps(feet)) return true;
        }
        for (TileHazard t : todayTileWater) {
            if (t.water == WaterType.FLOOD && touchesTiles(t.layer, feet)) return true;
        }
        return false;
    }

    public boolean isInAnyWater(Rectangle feet) {
        for (Water w : todayWater) {
            if (w.zone.overlaps(feet)) return true;
        }
        for (TileHazard t : todayTileWater) {
            if (touchesTiles(t.layer, feet)) return true;
        }
        return false;
    }

    // is a blocker within this distance of the point? (for Lily's "Our road's blocked!")
    public boolean blockerNear(float x, float y, float distance) {
        for (Blocker b : todayBlockers) {
            float cx = Math.max(b.area.x, Math.min(x, b.area.x + b.area.width));
            float cy = Math.max(b.area.y, Math.min(y, b.area.y + b.area.height));
            if (Vector2.dst(x, y, cx, cy) < distance) return true;
        }
        return false;
    }

    // ---- drawing (world camera) ----

    // water and branches; call between shape.begin(Filled) and shape.end(), with blending on
    public void draw(ShapeRenderer shape, float delta) {
        time += delta;
        if (useTiles) return;   // the map's own hazard tiles are shown instead
        for (Water w : todayWater) {
            boolean flood = w.zone.getType() == WaterType.FLOOD;
            shape.setColor(flood ? FLOOD : PUDDLE);
            fill(shape, w);
            if (flood) drawShine(shape, w);
        }
        if (branchPicture == null) {
            for (Blocker b : todayBlockers) drawBranchShape(shape, b.area);
        }
    }

    // the branch picture, if there is one; call between batch.begin() and batch.end()
    public void drawPictures(SpriteBatch batch) {
        if (branchPicture == null || useTiles) return;
        for (Blocker b : todayBlockers) {
            batch.draw(branchPicture, b.area.x, b.area.y, b.area.width, b.area.height);
        }
    }

    private void fill(ShapeRenderer shape, Water w) {
        float[] v = w.vertices;
        short[] t = w.triangles;
        for (int i = 0; i + 2 < t.length; i += 3) {
            shape.triangle(v[t[i] * 2], v[t[i] * 2 + 1], v[t[i + 1] * 2], v[t[i + 1] * 2 + 1], v[t[i + 2] * 2], v[t[i + 2] * 2 + 1]);
        }
    }

    // short light streaks drifting across the floodwater, so it looks like it is moving
    private void drawShine(ShapeRenderer shape, Water w) {
        Rectangle box = w.zone.getBounds();
        shape.setColor(FLOOD_SHINE);
        float spacing = 28f;
        int row = 0;
        for (float y = box.y + 10f; y < box.y + box.height; y += spacing, row++) {
            float offset = (time * 30f + row * 47f) % 90f;
            for (float x = box.x - 90f + offset; x < box.x + box.width; x += 90f) {
                if (w.zone.contains(x, y) && w.zone.contains(x + 24f, y)) shape.rectLine(x, y, x + 24f, y + 2f, 3f);
            }
        }
    }

    // a simple log with leaves and a hanging black wire, when there is no hazards/branch.png
    private void drawBranchShape(ShapeRenderer shape, Rectangle r) {
        float h = Math.min(r.height, 40f);
        float y = r.y + (r.height - h) / 2f;
        shape.setColor(BRANCH_DARK);
        shape.rect(r.x, y - 3f, r.width, h + 6f);
        shape.setColor(BRANCH);
        shape.rect(r.x + 3f, y, r.width - 6f, h);
        shape.setColor(LEAVES);
        for (float x = r.x + 20f; x < r.x + r.width - 10f; x += 46f) {
            shape.circle(x, y + h, 14f, 10);
            shape.circle(x + 16f, y + h + 8f, 11f, 10);
        }
        // the dangerous wire across it
        shape.setColor(Color.BLACK);
        shape.rectLine(r.x - 10f, r.y + r.height + 20f, r.x + r.width * 0.6f, y + h / 2f, 3f);
        // a little warning spark that blinks
        if ((int) (time * 4f) % 2 == 0) {
            shape.setColor(1f, 0.9f, 0.2f, 1f);
            shape.circle(r.x + r.width * 0.6f, y + h / 2f, 6f, 8);
        }
    }

    public void dispose() {
        if (branchPicture != null) branchPicture.dispose();
    }
}
