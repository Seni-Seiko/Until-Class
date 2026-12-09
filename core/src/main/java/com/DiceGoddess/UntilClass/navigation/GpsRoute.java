package com.DiceGoddess.UntilClass.navigation;

import com.DiceGoddess.UntilClass.shop.Shop;
import com.DiceGoddess.UntilClass.shop.ShopCatalog;
import com.DiceGoddess.UntilClass.shop.ShopItem;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// GPS: the places from the Tiled "destinations" layer, and the cyan route to the one you picked.
// Click a place on the full map to track it, click it again to stop. The route follows you as you
// walk, finds a new way if you leave it, and clears itself when you arrive.
public class GpsRoute {

    public static final String LAYER_NAME = "destinations";

    // ---- change these numbers to adjust it ----
    private static final Color ROUTE = new Color(0f, 1f, 1f, 1f);       // cyan
    private static final Color GLOW = new Color(0f, 1f, 1f, 0.3f);
    private static final float LINE_PX = 5f;           // route thickness on screen (pixels)
    private static final float GLOW_PX = 13f;          // glow thickness on screen
    private static final float DOT_SPACING_PX = 30f;   // moving arrows along the route (gap between them)
    private static final float ARROW_LEN_PX = 4.5f;    // arrow: from its middle to the tip (pixels)
    private static final float ARROW_WIDE_PX = 5f;     // arrow: from the middle line to each wing tip
    private static final float ARROW_THICK_PX = 2f;    // arrow: line thickness
    private static final float DOT_SPEED_PX = 40f;     // how fast the arrows move (pixels per second)
    private static final float ICON_PX = 14f;          // icon circle radius on screen (full map; the minimap draws them smaller)
    private static final float MARKER_PX = 64f;        // pin markers (school) drawn this tall on the full map
    private static final float BOB_PX = 6f;            // how high the pin bobs (pixels)
    private static final float BOB_SPEED = 3f;         // how fast it bobs
    private static final float RIPPLE_TIME = 1.4f;     // seconds for one ripple on the ground under the pin
    private static final float CLICK_PX = 22f;         // how close a click must be to an icon
    private static final float ARRIVE = 110f;          // the route clears when you are this close (game units)
    private static final float OFF_ROUTE = 100f;       // further than this from the line: find a new route
    private static final float CHECK_TIME = 0.25f;     // how often the route is checked (seconds)
    private static final float REROUTE_TIME = 0.5f;    // while walking, the best route from where you are is found this often
    private static final float REROUTE_MOVE = 24f;     // ...but only if you moved at least this far since the last one
    // --------------------------------------------

    // icon color for each type
    private static final Map<String, Color> TYPE_COLORS = new HashMap<>();
    private static final Map<String, String> TYPE_NAMES = new HashMap<>();   // name when Name is empty
    private static final Map<String, String> MARKER_PICTURES = new HashMap<>();   // type -> pin picture
    static {
        TYPE_COLORS.put("school", new Color(1f, 0.7f, 0.15f, 1f));
        TYPE_COLORS.put("home", new Color(0.35f, 0.85f, 0.35f, 1f));
        TYPE_COLORS.put("lola", new Color(1f, 0.5f, 0.75f, 1f));
        TYPE_COLORS.put("store", new Color(1f, 0.95f, 0.3f, 1f));
        TYPE_COLORS.put("market", new Color(0.95f, 0.45f, 0.2f, 1f));
        TYPE_COLORS.put("jeepney", new Color(0.65f, 0.45f, 1f, 1f));
        TYPE_NAMES.put("school", "School");
        TYPE_NAMES.put("home", "Home");
        TYPE_NAMES.put("lola", "Lola's House");
        TYPE_NAMES.put("store", "Sari-sari Store");
        TYPE_NAMES.put("market", "Market");
        TYPE_NAMES.put("jeepney", "Jeepney Stop");

        // pin pictures: the tip of the pin points at the place, and it bobs with a ripple under it
        MARKER_PICTURES.put("school", "ui/marker_school.png");
    }

    private NavGrid grid;
    private final ArrayList<Destination> destinations = new ArrayList<>();
    private final Map<String, Texture> icons = new HashMap<>();   // ui/map_<type>.png if it exists
    private final GlyphLayout layout = new GlyphLayout();

    private Destination tracked;
    private List<Vector2> path = new ArrayList<>();
    private float checkTimer = 0f;
    private float rerouteTimer = 0f;
    private float routeFromX, routeFromY;   // where the player was when the route was last worked out
    private float time = 0f;

    // scale = how much bigger the map is drawn than in Tiled (2 in this game)
    public GpsRoute(TiledMap map, float scale, NavGrid grid) {
        this.grid = grid;
        MapLayer layer = null;
        for (MapLayer l : map.getLayers()) {
            if (l.getName().equalsIgnoreCase(LAYER_NAME)) {
                layer = l;
                break;
            }
        }
        if (layer == null) {
            Gdx.app.log("GPS", "No " + LAYER_NAME + " object layer, so no GPS places");
            return;
        }
        for (MapObject obj : layer.getObjects()) {
            MapProperties p = obj.getProperties();
            String type = text(p.get("type")).toLowerCase();
            String name = obj.getName() == null ? "" : obj.getName().trim();
            if (name.isEmpty() && (type.equals("store") || type.equals("market"))) {
                Shop shop = ShopCatalog.get(text(p.get("shop_id")));
                if (shop != null) name = titleCase(shop.title);
            }
            if (name.isEmpty()) name = TYPE_NAMES.getOrDefault(type, "Place");
            Object idProp = p.get("id");
            int id = idProp instanceof Number ? ((Number) idProp).intValue() : -1;   // the object ID in Tiled
            Destination place = new Destination(id, name, type,
                p.get("x", Float.class) * scale, p.get("y", Float.class) * scale);
            place.setShopId(text(p.get("shop_id")));
            destinations.add(place);
        }
        for (String type : TYPE_COLORS.keySet()) {
            String path = MARKER_PICTURES.getOrDefault(type, "ui/map_" + type + ".png");
            if (Gdx.files.internal(path).exists()) {
                Texture t = new Texture(path);
                t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
                icons.put(type, t);
            }
        }
        Gdx.app.log("GPS", "GPS places: " + destinations.size());
    }

    private static String text(Object value) {
        return value == null ? "" : value.toString().trim();
    }

    // "ALING NENA'S STORE" -> "Aling Nena's Store" (names with symbols like 7/11 stay as they are)
    private static String titleCase(String s) {
        StringBuilder out = new StringBuilder();
        boolean start = true;
        for (char ch : s.toCharArray()) {
            out.append(start ? ch : Character.toLowerCase(ch));
            start = ch == ' ';
        }
        return out.toString();
    }

    // ---- highlighted stores (Day 2: the ones that sell a Radio) ----
    // a pulsing ring round each one, and the item's picture bobbing above it, on the full map and the minimap

    private static final Color HIGHLIGHT = new Color(1f, 0.55f, 0.2f, 1f);   // orange ring
    private static final float BADGE_PX = 30f;          // the item picture above the store (full map; minimap smaller)
    private static final float BADGE_MIN_SCALE = 0.6f;  // ...but never smaller than this part of it, so it's seen
    private final Set<Destination> highlighted = new HashSet<>();
    private Texture badge;                              // the item's picture, or null

    // highlight every store on the map that sells this item (a name from ItemCatalog), with this picture
    public void highlightStoresSelling(String itemName, String picture) {
        clearHighlight();
        for (Destination d : destinations) {
            Shop shop = d.getShopId().isEmpty() ? null : ShopCatalog.get(d.getShopId());
            if (shop == null) continue;
            for (ShopItem item : shop.items) {
                if (item.name.equals(itemName)) highlighted.add(d);
            }
        }
        if (!highlighted.isEmpty() && Gdx.files.internal(picture).exists()) {
            badge = new Texture(picture);
            badge.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        }
        Gdx.app.log("GPS", highlighted.size() + " stores sell " + itemName);
    }

    public void clearHighlight() {
        highlighted.clear();
        if (badge != null) badge.dispose();
        badge = null;
    }

    public boolean hasHighlight() {
        return !highlighted.isEmpty();
    }

    // the highlighted store closest to (x, y), or null
    public Destination nearestHighlighted(float x, float y) {
        Destination best = null;
        float bestDist = Float.MAX_VALUE;
        for (Destination d : highlighted) {
            float dist = Vector2.dst2(x, y, d.getX(), d.getY());
            if (dist < bestDist) {
                bestDist = dist;
                best = d;
            }
        }
        return best;
    }

    public Texture getHighlightBadge() {
        return badge;
    }

    // ---- tracking ----

    // click on a place: track it, or stop tracking if it already is
    public void toggle(Destination d, float playerX, float playerY) {
        if (d == tracked) {
            clear();
        } else {
            tracked = d;
            reroute(playerX, playerY);
        }
    }

    public void clear() {
        tracked = null;
        path = new ArrayList<>();
    }

    // use a different walkable grid (e.g. today's, with the fallen branch blocked)
    public void setGrid(NavGrid grid) {
        this.grid = grid;
    }

    // work the tracked route out again (after the grid changed); does nothing if nothing is tracked
    public void refresh(float playerX, float playerY) {
        if (tracked != null) reroute(playerX, playerY);
    }

    public Destination getTracked() {
        return tracked;
    }

    // every place from the destinations layer
    public List<Destination> getDestinations() {
        return destinations;
    }

    // keeps the route starting at the player; call every frame of gameplay
    public void update(float delta, float playerX, float playerY) {
        time += delta;
        if (tracked == null) return;

        if (Vector2.dst(playerX, playerY, tracked.getX(), tracked.getY()) < ARRIVE) {
            clear();   // arrived
            return;
        }

        // every REROUTE_TIME while walking: the best route from where you are NOW (so taking another
        // street gives a new route from there, instead of pointing back to the old one)
        rerouteTimer -= delta;
        if (rerouteTimer <= 0f && Vector2.dst(playerX, playerY, routeFromX, routeFromY) > REROUTE_MOVE) {
            rerouteTimer = REROUTE_TIME;
            reroute(playerX, playerY);
            return;
        }

        checkTimer -= delta;
        if (checkTimer > 0f) {
            if (!path.isEmpty()) path.get(0).set(playerX, playerY);
            return;
        }
        checkTimer = CHECK_TIME;

        // which part of the line is the player closest to (only the first few parts)?
        int closest = -1;
        float closestDist = Float.MAX_VALUE;
        for (int k = 0; k < Math.min(path.size() - 1, 8); k++) {
            float d = distanceToSegment(playerX, playerY, path.get(k), path.get(k + 1));
            if (d < closestDist) {
                closestDist = d;
                closest = k;
            }
        }
        if (closest < 0 || closestDist > OFF_ROUTE) {
            reroute(playerX, playerY);   // left the route: find a new one
            return;
        }
        // drop the corners already passed, and start the line at the player
        List<Vector2> rest = new ArrayList<>();
        rest.add(new Vector2(playerX, playerY));
        rest.addAll(path.subList(closest + 1, path.size()));
        path = rest;
    }

    private void reroute(float playerX, float playerY) {
        routeFromX = playerX;
        routeFromY = playerY;
        path = grid.findPath(playerX, playerY, tracked.getX(), tracked.getY());
        if (path.isEmpty()) Gdx.app.log("GPS", "no walkable route to " + tracked.getName());
    }

    private static float distanceToSegment(float px, float py, Vector2 a, Vector2 b) {
        float dx = b.x - a.x, dy = b.y - a.y;
        float lengthSq = dx * dx + dy * dy;
        float t = lengthSq == 0f ? 0f : Math.max(0f, Math.min(1f, ((px - a.x) * dx + (py - a.y) * dy) / lengthSq));
        return Vector2.dst(px, py, a.x + t * dx, a.y + t * dy);
    }

    // ---- drawing ----
    // cam = the map camera; the GL viewport must already be the map's area on screen.
    // unitsPerPixel = how many game units one screen pixel covers (keeps sizes the same at any zoom)

    public void drawRoute(ShapeRenderer shape, OrthographicCamera cam, float unitsPerPixel) {
        if (tracked == null || path.size() < 2) return;
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shape.setProjectionMatrix(cam.combined);
        shape.begin(ShapeRenderer.ShapeType.Filled);

        drawLine(shape, GLOW, GLOW_PX * unitsPerPixel);
        drawLine(shape, ROUTE, LINE_PX * unitsPerPixel);

        // white arrows (>) flowing along the line toward the destination
        shape.setColor(1f, 1f, 1f, 0.95f);
        float len = ARROW_LEN_PX * unitsPerPixel, wide = ARROW_WIDE_PX * unitsPerPixel;
        float thick = ARROW_THICK_PX * unitsPerPixel;
        float spacing = DOT_SPACING_PX * unitsPerPixel;
        float offset = (time * DOT_SPEED_PX * unitsPerPixel) % spacing;
        float walked = 0f;
        for (int k = 0; k < path.size() - 1; k++) {
            Vector2 a = path.get(k), b = path.get(k + 1);
            float length = a.dst(b);
            if (length <= 0f) continue;
            float dx = (b.x - a.x) / length, dy = (b.y - a.y) / length;   // direction of travel
            float px = -dy, py = dx;                                        // sideways
            // first arrow on this part: arrows sit at offset, offset + spacing, ... measured from the start
            float first = ((offset - walked) % spacing + spacing) % spacing;
            for (float d = first; d < length; d += spacing) {
                float t = d / length;
                float cx = a.x + (b.x - a.x) * t, cy = a.y + (b.y - a.y) * t;
                float tipX = cx + dx * len, tipY = cy + dy * len;
                float backX = cx - dx * len, backY = cy - dy * len;
                shape.rectLine(backX + px * wide, backY + py * wide, tipX, tipY, thick);
                shape.rectLine(backX - px * wide, backY - py * wide, tipX, tipY, thick);
                shape.circle(tipX, tipY, thick / 2f, 6);   // neat point
            }
            walked += length;
        }
        shape.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    private void drawLine(ShapeRenderer shape, Color color, float width) {
        shape.setColor(color);
        for (int k = 0; k < path.size() - 1; k++) {
            Vector2 a = path.get(k), b = path.get(k + 1);
            shape.rectLine(a, b, width);
            shape.circle(b.x, b.y, width / 2f, 12);   // round corners
        }
        shape.circle(path.get(0).x, path.get(0).y, width / 2f, 12);
    }

    // circles for every place (places with a ui/map_<type>.png picture are drawn by drawIconPictures)
    public void drawIcons(ShapeRenderer shape, OrthographicCamera cam, float unitsPerPixel, Destination hover) {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shape.setProjectionMatrix(cam.combined);
        shape.begin(ShapeRenderer.ShapeType.Filled);
        for (Destination d : destinations) {
            float r = ICON_PX * unitsPerPixel * (d == hover ? 1.3f : 1f);
            if (highlighted.contains(d)) {
                // orange ring that grows and fades, again and again (like the school pin's ripple)
                float phase = (time % RIPPLE_TIME) / RIPPLE_TIME;
                shape.setColor(HIGHLIGHT.r, HIGHLIGHT.g, HIGHLIGHT.b, 0.7f * (1f - phase));
                shape.circle(d.getX(), d.getY(), ICON_PX * unitsPerPixel * (1.2f + 2.4f * phase), 24);
            }
            if (d == tracked) {
                // pulsing cyan ring around the tracked place
                float pulse = 1.6f + 0.4f * (float) Math.sin(time * 5f);
                shape.setColor(GLOW);
                shape.circle(d.getX(), d.getY(), r * pulse * 1.4f, 20);
                shape.setColor(ROUTE);
                shape.circle(d.getX(), d.getY(), r * 1.5f, 20);
            }
            if (isMarker(d) && icons.containsKey(d.getType())) {
                // ripple on the ground under the pin: grows and fades, then starts again
                float phase = (time % RIPPLE_TIME) / RIPPLE_TIME;
                Color c = TYPE_COLORS.getOrDefault(d.getType(), Color.WHITE);
                shape.setColor(c.r, c.g, c.b, 0.55f * (1f - phase));
                shape.circle(d.getX(), d.getY(), ICON_PX * unitsPerPixel * (0.4f + 2.2f * phase), 24);
                continue;
            }
            if (icons.containsKey(d.getType())) continue;
            shape.setColor(Color.BLACK);
            shape.circle(d.getX(), d.getY(), r + 2f * unitsPerPixel, 16);
            shape.setColor(TYPE_COLORS.getOrDefault(d.getType(), Color.WHITE));
            shape.circle(d.getX(), d.getY(), r, 16);
        }
        shape.end();
    }

    private static boolean isMarker(Destination d) {
        return MARKER_PICTURES.containsKey(d.getType());
    }

    // pictures and the name labels, in screen pixels inside the map area (vx, vy, vw, vh).
    // Labels (hovered place, tracked place) only when labels is true. scale = 1 on the full map, smaller on the minimap.
    public void drawIconPicturesAndLabels(SpriteBatch batch, BitmapFont font, OrthographicCamera cam,
                                          float vx, float vy, float vw, float vh, Destination hover,
                                          float scale, boolean labels) {
        batch.getProjectionMatrix().setToOrtho2D(0, 0, vw, vh);
        batch.begin();
        Vector3 p = new Vector3();
        for (Destination d : destinations) {
            Texture icon = icons.get(d.getType());
            if (icon == null) continue;
            cam.project(p.set(d.getX(), d.getY(), 0), vx, vy, vw, vh);
            float grow = d == hover ? 1.3f : 1f;
            if (isMarker(d)) {
                // pin: its tip on the place, bobbing up and down
                float h = MARKER_PX * scale * grow;
                float w = h * icon.getWidth() / icon.getHeight();
                float bob = BOB_PX * scale * Math.abs((float) Math.sin(time * BOB_SPEED));
                batch.draw(icon, p.x - vx - w / 2f, p.y - vy + bob, w, h);
            } else {
                float size = ICON_PX * 2.6f * scale * grow;
                batch.draw(icon, p.x - vx - size / 2f, p.y - vy - size / 2f, size, size);
            }
        }
        // highlighted stores: the item's picture bobbing just above the store
        if (badge != null) {
            float s = Math.max(scale, BADGE_MIN_SCALE);
            float h = BADGE_PX * s;
            float w = h * badge.getWidth() / badge.getHeight();
            float bob = BOB_PX * s * Math.abs((float) Math.sin(time * BOB_SPEED));
            for (Destination d : highlighted) {
                cam.project(p.set(d.getX(), d.getY(), 0), vx, vy, vw, vh);
                batch.draw(badge, p.x - vx - w / 2f, p.y - vy + ICON_PX * scale + bob, w, h);
            }
        }
        if (!labels) {
            batch.end();
            return;
        }
        for (Destination d : destinations) {
            if (d != hover && d != tracked) continue;
            cam.project(p.set(d.getX(), d.getY(), 0), vx, vy, vw, vh);
            String label = d == tracked ? d.getName() + "  (click to stop)" : d.getName();
            if (d == hover && d != tracked) label += "  (click for route)";
            layout.setText(font, label);
            font.setColor(d == tracked ? ROUTE : Color.WHITE);
            float above = isMarker(d) ? MARKER_PX + BOB_PX + 6f : ICON_PX * 2.5f;   // labels go above pins
            font.draw(batch, label, p.x - vx - layout.width / 2f, p.y - vy + above + layout.height);
        }
        font.setColor(Color.WHITE);
        batch.end();
    }

    // the place under a screen point (x, y with y up), or null
    public Destination findAt(OrthographicCamera cam, float vx, float vy, float vw, float vh, float screenX, float screenY) {
        Destination best = null;
        float bestDist = Float.MAX_VALUE;
        Vector3 p = new Vector3();
        for (Destination d : destinations) {
            cam.project(p.set(d.getX(), d.getY(), 0), vx, vy, vw, vh);
            boolean pin = isMarker(d) && icons.containsKey(d.getType());
            float centerY = pin ? p.y + MARKER_PX / 2f : p.y;         // pins: aim at the middle of the pin
            float reach = pin ? MARKER_PX / 2f + 4f : CLICK_PX;       // pins are bigger, so easier to hit
            float dist = Vector2.dst(p.x, centerY, screenX, screenY);
            if (dist < reach && dist < bestDist) {                    // the closest one wins
                bestDist = dist;
                best = d;
            }
        }
        return best;
    }

    public void dispose() {
        for (Texture t : icons.values()) t.dispose();
        clearHighlight();
    }
}
