package com.DiceGoddess.UntilClass.npc;

import com.DiceGoddess.UntilClass.TestWall;
import com.DiceGoddess.UntilClass.interaction.MapInteraction;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Rectangle;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

// People on the map, from POINT objects on the Tiled object layer "npcs".
// Properties on each point:
//   npc_id  = vendor_fruit        who it is (picks the picture, see SPRITES below)
//   facing  = down / left / right which way they look when the player is far away
//   shop_id = market_1            optional: press E next to them to open that shop (see ShopCatalog)
//   sprite  = vendorF             optional: picture to use instead of the one in SPRITES
// Pictures: assets/sprites/<sprite>_front.png, _left.png, _right.png (48x64 like the player)
public class NpcManager {

    public static final String LAYER_NAME = "npcs";

    // ---- which picture each npc_id uses (add a line for a new kind of NPC) ----
    private static final Map<String, String> SPRITES = new HashMap<>();
    static {
        SPRITES.put("vendor_fruit", "vendorF");
        SPRITES.put("vendor_veg", "vendor2");
    }

    private static final float TALK_AREA = 120f;   // stand this close (a square around them) to press E

    private final ArrayList<Npc> npcs = new ArrayList<>();
    private final ArrayList<TestWall> solids = new ArrayList<>();
    private final ArrayList<MapInteraction> interactions = new ArrayList<>();
    private final Map<String, Texture> textures = new HashMap<>();

    // scale = how much bigger the map is drawn than in Tiled (2 in this game)
    public NpcManager(TiledMap map, float scale) {
        MapLayer layer = null;
        for (MapLayer l : map.getLayers()) {
            if (l.getName().equalsIgnoreCase(LAYER_NAME)) {
                layer = l;
                break;
            }
        }
        if (layer == null) {
            Gdx.app.log("NPC", "No " + LAYER_NAME + " object layer, so no NPCs");
            return;
        }

        for (MapObject obj : layer.getObjects()) {
            MapProperties p = obj.getProperties();
            String id = text(p, "npc_id");
            String sprite = text(p, "sprite");
            if (sprite.isEmpty()) sprite = SPRITES.getOrDefault(id, id);

            Texture front = load("sprites/" + sprite + "_front.png");
            if (front == null) {
                Gdx.app.error("NPC", "object " + p.get("id") + " (" + id + "): no picture sprites/" + sprite + "_front.png, skipped");
                continue;
            }
            float x = p.get("x", Float.class) * scale;
            float y = p.get("y", Float.class) * scale;
            Npc npc = new Npc(id, x, y, front,
                load("sprites/" + sprite + "_left.png"), load("sprites/" + sprite + "_right.png"), text(p, "facing"));
            npcs.add(npc);

            // can't walk through them: same body box as the player
            solids.add(new TestWall(x + 6f, y + 6f, 20f, 20f));

            String shopId = text(p, "shop_id");
            if (!shopId.isEmpty()) {
                Rectangle area = new Rectangle(npc.getCoreX() - TALK_AREA / 2f, npc.getCoreY() - TALK_AREA / 2f, TALK_AREA, TALK_AREA);
                interactions.add(new MapInteraction(area, "shop", shopId));
            }
        }
        Gdx.app.log("NPC", "NPCs: " + npcs.size());
    }

    private static String text(MapProperties p, String key) {
        Object value = p.get(key);
        return value == null ? "" : value.toString().trim();
    }

    // loaded once; null if the file is missing
    private Texture load(String path) {
        if (textures.containsKey(path)) return textures.get(path);
        Texture t = null;
        if (Gdx.files.internal(path).exists()) {
            t = new Texture(path);
            t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        }
        textures.put(path, t);
        return t;
    }

    public void update(float playerCoreX, float playerCoreY) {
        for (Npc npc : npcs) npc.update(playerCoreX, playerCoreY);
    }

    // NPCs further up the screen than the player are behind them: draw these before the player...
    public void drawBehind(SpriteBatch batch, float playerY) {
        for (Npc npc : npcs) {
            if (npc.getY() >= playerY) npc.draw(batch);
        }
    }

    // ...and these after the player
    public void drawInFront(SpriteBatch batch, float playerY) {
        for (Npc npc : npcs) {
            if (npc.getY() < playerY) npc.draw(batch);
        }
    }

    public ArrayList<TestWall> getSolids() {
        return solids;
    }

    public ArrayList<MapInteraction> getInteractions() {
        return interactions;
    }

    public void dispose() {
        for (Texture t : textures.values()) {
            if (t != null) t.dispose();
        }
    }
}
