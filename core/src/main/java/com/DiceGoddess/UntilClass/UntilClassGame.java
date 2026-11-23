package com.DiceGoddess.UntilClass;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.DiceGoddess.UntilClass.world.World;
import com.DiceGoddess.UntilClass.world.WorldChunk;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.DiceGoddess.UntilClass.world.WaterZoneManager;
import com.DiceGoddess.UntilClass.traffic.TrafficManager;
import com.DiceGoddess.UntilClass.audio.LoopSound;
import com.DiceGoddess.UntilClass.audio.SoundEffect;
import com.DiceGoddess.UntilClass.audio.SoundManager;


//yaaa
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import java.util.ArrayList;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.math.Rectangle;


//for sprite
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import com.DiceGoddess.UntilClass.interaction.InteractionManager;
import com.DiceGoddess.UntilClass.interaction.TestInteractable;
import com.DiceGoddess.UntilClass.dialogue.DialogueManager;
import com.DiceGoddess.UntilClass.interaction.TileTrigger;
import com.DiceGoddess.UntilClass.interaction.TileTriggerManager;
import com.DiceGoddess.UntilClass.interaction.MapInteraction;
import com.DiceGoddess.UntilClass.shop.ShopScreen;

public class UntilClassGame extends ApplicationAdapter {

    private boolean arrivalTriggered = false;
    private String arrivalMessage = "";

    private Rectangle schoolArrivalArea;

    private float schoolX = -1f;
    private float schoolY = -1f;
    private boolean schoolPositionLoaded = false;



    private boolean debugMode = false;
    private ShapeRenderer shape;
    private Player player;
    private SpriteBatch batch;
    private TestWall wall;
    private OrthographicCamera camera;
    private float schoolMarkerBlinkTimer = 0f;
    private boolean schoolMarkerVisible = true;
    private World world;
    private int lastChunkX;
    private int lastChunkY;
    private TimeManager timeManager;
    private int lastLoggedMinute = -1;
    private float timeMultiplier = 30f;
    private int displayInterval = 10;
    private BitmapFont debugFont;
    private static final float VIRTUAL_WIDTH = 1280f;
    private static final float VIRTUAL_HEIGHT = 720f;
    private Viewport viewport;
    private OrthographicCamera minimapCamera;
    private InteractionManager interactionManager;
    private DialogueManager dialogueManager;
    private TileTriggerManager tileTriggerManager;
    private boolean fullscreen = true;

    //Aya
    private TiledMap map;
    private OrthogonalTiledMapRenderer mapRenderer;
    private ArrayList<TestWall> solids = new ArrayList<>();
    private int[] belowPlayerLayers; // map layer indices drawn before the player
    private int[] abovePlayerLayers; // layers with drawAbove = true, drawn after the player
    private Animation<TextureRegion> walkFront, walkBack, walkRight;
    private TextureRegion frontStand, backStand, rightStand;
    private ArrayList<Texture> spriteTextures = new ArrayList<>();
    private float stateTime = 0f;
    private int facingX = 0;
    private int facingY = -1;

    private boolean showMinimap = true;

    private static final float MINIMAP_MIN_ZOOM = 0.5f;
    private static final float MINIMAP_MAX_ZOOM = 2.0f;
    private static final float MINIMAP_ZOOM_STEP = 0.1f;

    private boolean showFullMap = false;
    private OrthographicCamera mapCamera;

    private float mapWidth;
    private float mapHeight;

    private static final float MAP_MIN_ZOOM = 0.9f;
    private static final float MAP_MAX_ZOOM = 8.0f;
    private static final float MAP_PAN_SPEED = 1000f;
    private TitleMenu titleMenu;
    private boolean onTitle = true;
    private AdvisoryScreen advisoryScreen;
    private boolean onAdvisory = false;
    private int day = 1;
    private GameState gameState;
    private GoBagScreen goBagScreen;
    private boolean onGoBag = false;
    private TitleMenu pauseMenu;
    private boolean paused = false;
    private Texture pauseSnapshot;  // picture of the game, shown behind the pause menu
    private BitmapFont clockFont;   // pixel font for the clock beside the minimap
    private Texture girlIndicator, boyIndicator;  // map markers for the player (pointy end is the top)
    private ArrayList<MapInteraction> mapInteractions = new ArrayList<>(); // from the Tiled "interactions" layer
    private MapInteraction currentInteraction;  // the one the player is standing in, or null
    private ShopScreen shopScreen;
    private Texture eKeyTex;  // "press E" picture shown above the player near an interaction
    private StaminaBar staminaBar;
    private WaterZoneManager waterZones;   // from the Tiled "water_zones" layer
    private SplashEffect splash;
    private boolean playerInWater = false;
    private TrafficManager traffic;        // vehicles on the Tiled "traffic" lanes
    private SoundManager sound;            // all sound effects and loops
    private float scrollAmount = 0f;  // wheel movement since last frame, filled in by the input listener
    private float frameScroll = 0f;   // wheel movement for this frame (+ = scrolled down / toward you)
    private static final float MAP_SCROLL_ZOOM = 1.15f;  // how much one wheel notch zooms the full map
    // player icon on the full map
    private static final float MAP_TILE_WORLD = 64f;         // one Tiled tile (32 px) drawn at 2x
    private static final float MAP_INDICATOR_TILES = 3f;     // icon width in tiles (it shrinks with the map as you zoom out)
    private static final float MAP_INDICATOR_ZOOM = 1.8f;    // zooming IN past this: icon stops getting bigger
    private static final float MAP_INDICATOR_STOP_ZOOM = 4f; // zooming OUT past this: icon stops getting smaller (must be bigger than MAP_INDICATOR_ZOOM)

    @Override
    public void create() {
        shape = new ShapeRenderer();
        debugFont = new BitmapFont();
        batch = new SpriteBatch();

        //for incorporating TILED and this code
        map = new TmxMapLoader().load("maps/home.tmx");
        mapRenderer = new OrthogonalTiledMapRenderer(map, 2f);
        MapObject spawn = map.getLayers().get("objects").getObjects().get("player_spawn");
        float spawnX = spawn.getProperties().get("x", Float.class) * 2f;
        float spawnY = spawn.getProperties().get("y", Float.class) * 2f;
        player = new Player(spawnX, spawnY, 240);

        RectangleMapObject schoolDestination = (RectangleMapObject) map.getLayers()
            .get("objects")
            .getObjects()
            .get("school_destination");

        Rectangle schoolRect = schoolDestination.getRectangle();

        schoolArrivalArea = new Rectangle(
            schoolRect.x * 2f,
            schoolRect.y * 2f,
            schoolRect.width * 2f,
            schoolRect.height * 2f
        );

        schoolX = schoolArrivalArea.x + schoolArrivalArea.width / 2f;
        schoolY = schoolArrivalArea.y + schoolArrivalArea.height / 2f;

        schoolPositionLoaded = true;



        //this is for loading collision rectangles From Tiled
        // object layer named "collision" (any capitalisation, e.g. "Collision")
        MapLayer collisionLayer = null;
        for (MapLayer layer : map.getLayers()) {
            if (layer.getName().equalsIgnoreCase("collision")) {
                collisionLayer = layer;
                break;
            }
        }

        if (collisionLayer != null) {
            for (MapObject obj : collisionLayer.getObjects()) {
                if (obj instanceof RectangleMapObject) {
                    Rectangle r = ((RectangleMapObject) obj).getRectangle();
                    if (r.width <= 0 || r.height <= 0) continue; // skip accidental point clicks (no size)
                    solids.add(new TestWall(
                        r.x * 2f,
                        r.y * 2f,
                        r.width * 2f,
                        r.height * 2f
                    ));
                }
            }
        }

        Gdx.app.log("Map", collisionLayer != null
            ? "Collision object layer '" + collisionLayer.getName() + "': " + solids.size() + " rectangles"
            : "No collision object layer, using tile-layer `collidable` fallback");

        // tile-layer `collidable` scan only runs if the map has no collision object layer
        loadTileLayerCollisionAndDrawOrder(collisionLayer == null);

        // Every tile on the "fences" layer is solid, even though the map has a Collision layer.
        // Tiles next to each other in a row are joined into one wall.
        addSolidTileLayer("fences");

        loadMapInteractions();
        waterZones = new WaterZoneManager(map, 2f);   // the map is drawn at 2x scale
        splash = new SplashEffect();
        traffic = new TrafficManager(map, 2f);
        sound = new SoundManager();

        world = new World();


        dialogueManager = new DialogueManager();

        tileTriggerManager = new TileTriggerManager();

        tileTriggerManager.addTrigger(
            new TileTrigger(5, 1, true, () -> {
                dialogueManager.startDialogue(
                    "Test Event",
                    "You stepped on a visible trigger tile!"
                );
            })
        );

        tileTriggerManager.addTrigger(
            new TileTrigger(6, 1, false, () -> {
                dialogueManager.startDialogue(
                    "Hidden Event",
                    "You found an invisible trigger tile!"
                );
            })
        );

        interactionManager = new InteractionManager();

        interactionManager.addInteractable(
            new TestInteractable(288f, 96f, dialogueManager, true)
        );

        interactionManager.addInteractable(
            new TestInteractable(544f, 96f, dialogueManager, false)
        );

        timeManager = new TimeManager(360, 450, timeMultiplier);

        wall = new TestWall(
            300,
            200,
            100,
            100
        );



        camera = new OrthographicCamera(
            VIRTUAL_WIDTH,
            VIRTUAL_HEIGHT
        );

        viewport = new ExtendViewport(
            VIRTUAL_WIDTH,
            VIRTUAL_HEIGHT,
            camera
        );

        camera.position.set(
            player.getX(),
            player.getY(),
            0
        );
        minimapCamera = new OrthographicCamera(720f, 720f);
        minimapCamera.zoom = 1f;
        minimapCamera.update();

        int tileWidth = map.getProperties().get("tilewidth", Integer.class);
        int tileHeight = map.getProperties().get("tileheight", Integer.class);
        int mapTilesWide = map.getProperties().get("width", Integer.class);
        int mapTilesHigh = map.getProperties().get("height", Integer.class);

        mapWidth = mapTilesWide * tileWidth * 2f;
        mapHeight = mapTilesHigh * tileHeight * 2f;

        mapCamera = new OrthographicCamera(VIRTUAL_WIDTH, VIRTUAL_HEIGHT);
        mapCamera.position.set(player.getCoreX(), player.getCoreY(), 0);
        mapCamera.zoom = 3f;
        mapCamera.update();

        WorldChunk startingChunk = world.getChunkAt(
            player.getX(),
            player.getY()
        );

        lastChunkX = startingChunk.getChunkX();
        lastChunkY = startingChunk.getChunkY();



        //for sprite
        frontStand = loadFrame("frontstand");
        backStand  = loadFrame("backstand");
        rightStand = loadFrame("right2");

        walkFront = new Animation<>(0.15f, loadFrame("front1"), frontStand, loadFrame("front2"), frontStand);
        walkBack  = new Animation<>(0.15f, loadFrame("back1"), backStand, loadFrame("back2"), backStand);
        walkRight = new Animation<>(0.15f, loadFrame("right1"), loadFrame("right2"), loadFrame("right3"), rightStand);


        titleMenu = new TitleMenu();
        advisoryScreen = new AdvisoryScreen();
        gameState = new GameState();
        goBagScreen = new GoBagScreen(gameState);
        girlIndicator = new Texture("ui/girl_map_indicator.png");
        girlIndicator.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        boyIndicator = new Texture("ui/boy_map_indicator.png");
        boyIndicator.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        pauseMenu = new TitleMenu(new String[]{"RESUME GAME", "OPTIONS", "EXIT GAME"});

        // clock font: same pixel font as the menu, smaller, white with a black outline
        FreeTypeFontGenerator gen = new FreeTypeFontGenerator(Gdx.files.internal("fonts/menu.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter p = new FreeTypeFontGenerator.FreeTypeFontParameter();
        p.size = 20;
        p.color = Color.WHITE;
        p.borderWidth = 2;
        p.borderColor = Color.BLACK;
        p.minFilter = Texture.TextureFilter.Nearest;
        p.magFilter = Texture.TextureFilter.Nearest;
        clockFont = gen.generateFont(p);
        gen.dispose();

        // libGDX only reports the mouse wheel as an event, so remember it for this frame
        Gdx.input.setInputProcessor(new com.badlogic.gdx.InputAdapter() {
            @Override
            public boolean scrolled(float amountX, float amountY) {
                scrollAmount += amountY;
                return true;
            }
        });

        shopScreen = new ShopScreen(gameState);
        eKeyTex = new Texture("ui/e_key.png");
        eKeyTex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        staminaBar = new StaminaBar();

        camera.update();


    }


    // Reads layer properties set in Tiled:
    //  collidable = true -> (fallback only, when useTileCollision is true) every non-empty cell becomes a solid
    //  drawAbove  = true -> layer is drawn after the player, so the player walks behind it
    private void loadTileLayerCollisionAndDrawOrder(boolean useTileCollision) {
        float scale = mapRenderer.getUnitScale();
        ArrayList<Integer> below = new ArrayList<>();
        ArrayList<Integer> above = new ArrayList<>();

        for (int i = 0; i < map.getLayers().getCount(); i++) {
            MapLayer layer = map.getLayers().get(i);

            if (layer.getProperties().get("drawAbove", false, Boolean.class)) {
                above.add(i);
            } else {
                below.add(i);
            }

            if (useTileCollision
                && layer instanceof TiledMapTileLayer
                && layer.getProperties().get("collidable", false, Boolean.class)) {
                TiledMapTileLayer tileLayer = (TiledMapTileLayer) layer;
                float tileW = tileLayer.getTileWidth() * scale;
                float tileH = tileLayer.getTileHeight() * scale;
                int added = 0;

                for (int x = 0; x < tileLayer.getWidth(); x++) {
                    for (int y = 0; y < tileLayer.getHeight(); y++) {
                        if (tileLayer.getCell(x, y) != null) {
                            solids.add(new TestWall(x * tileW, y * tileH, tileW, tileH));
                            added++;
                        }
                    }
                }
                Gdx.app.log("Map", "Collidable layer '" + layer.getName() + "': " + added + " solid tiles");
            }
        }

        belowPlayerLayers = below.stream().mapToInt(Integer::intValue).toArray();
        abovePlayerLayers = above.stream().mapToInt(Integer::intValue).toArray();
    }

    private void addSolidTileLayer(String layerName) {
        // Match by name ignoring emoji/symbols and case, so "🚧fences" or "Fences" still count as "fences"
        MapLayer layer = null;
        for (MapLayer l : map.getLayers()) {
            String clean = l.getName().replaceAll("[^A-Za-z0-9 ]", "").trim();
            if (clean.equalsIgnoreCase(layerName)) {
                layer = l;
                break;
            }
        }

        if (!(layer instanceof TiledMapTileLayer)) {
            System.out.println("Solid tile layer not found: " + layerName);
            return;
        }

        TiledMapTileLayer tileLayer = (TiledMapTileLayer) layer;

        // The map is drawn at 2x scale, so each tile is twice as big in the game
        float tileWidth = tileLayer.getTileWidth() * 2f;
        float tileHeight = tileLayer.getTileHeight() * 2f;

        for (int y = 0; y < tileLayer.getHeight(); y++) {
            int runStart = -1;

            for (int x = 0; x <= tileLayer.getWidth(); x++) {
                boolean hasTile = x < tileLayer.getWidth() && tileLayer.getCell(x, y) != null;

                if (hasTile && runStart == -1) {
                    runStart = x;
                } else if (!hasTile && runStart != -1) {
                    solids.add(new TestWall(
                        runStart * tileWidth,
                        y * tileHeight,
                        (x - runStart) * tileWidth,
                        tileHeight
                    ));
                    runStart = -1;
                }
            }
        }
    }

    // Reads rectangles from the object layer named "interactions" (any capitalisation).
    // Each one has the properties type (e.g. "shop") and shop_id (e.g. "sari_1").
    private void loadMapInteractions() {
        MapLayer layer = null;
        for (MapLayer l : map.getLayers()) {
            if (l.getName().equalsIgnoreCase("interactions")) {
                layer = l;
                break;
            }
        }

        if (layer == null) {
            Gdx.app.log("Map", "No interactions object layer");
            return;
        }

        for (MapObject obj : layer.getObjects()) {
            if (!(obj instanceof RectangleMapObject)) continue;
            Rectangle r = ((RectangleMapObject) obj).getRectangle();
            if (r.width <= 0 || r.height <= 0) continue; // skip accidental point clicks (no size)

            String type = obj.getProperties().get("type", "", String.class);
            String shopId = obj.getProperties().get("shop_id", "", String.class);

            // the map is drawn at 2x scale
            Rectangle area = new Rectangle(r.x * 2f, r.y * 2f, r.width * 2f, r.height * 2f);
            mapInteractions.add(new MapInteraction(area, type, shopId));
        }

        Gdx.app.log("Map", "Interactions: " + mapInteractions.size() + " rectangles");
    }

    // which interaction rectangle the player's hitbox is touching (null if none)
    private MapInteraction findCurrentInteraction() {
        float hx = player.getHitbox().getX(player.getX());
        float hy = player.getHitbox().getY(player.getY());
        float hw = player.getHitbox().getWidth();
        float hh = player.getHitbox().getHeight();

        for (MapInteraction mi : mapInteractions) {
            Rectangle a = mi.area;
            if (hx < a.x + a.width && hx + hw > a.x && hy < a.y + a.height && hy + hh > a.y) {
                return mi;
            }
        }
        return null;
    }

    // what pressing E does for each interaction type
    private void useInteraction(MapInteraction mi) {
        if (mi.type.equalsIgnoreCase("shop")) {
            shopScreen.open(mi.shopId);
        } else {
            Gdx.app.log("Interaction", "No action for type '" + mi.type + "'");
        }
    }

    // E key picture floating above the player's head (drawn in world space, over every map layer)
    private void drawMapInteractionPrompt() {
        if (currentInteraction == null || shopScreen.isOpen() || showFullMap) return;

        float w = eKeyTex.getWidth() * 2f;   // 2x, same as the map
        float h = eKeyTex.getHeight() * 2f;

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        batch.draw(eKeyTex, Math.round(player.getCoreX() - w / 2f), Math.round(player.getY() + 52f), w, h);
        batch.end();
    }

    private TextureRegion loadFrame(String name) {
        Texture t = new Texture("sprites/" + name + ".png");
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        spriteTextures.add(t);
        return new TextureRegion(t);
    }



    private void drawDebugInfo() {
        float coreX = player.getCoreX();
        float coreY = player.getCoreY();

        int tileX = (int) Math.floor(coreX / WorldChunk.TILE_SIZE);
        int tileY = (int) Math.floor(coreY / WorldChunk.TILE_SIZE);

        WorldChunk chunk = world.getChunkAt(coreX, coreY);

        batch.getProjectionMatrix().setToOrtho2D(
            0,
            0,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );

        batch.begin();

        float debugY = Gdx.graphics.getHeight() / 2f + 80;

        debugFont.draw(batch, "Player: " + (int) coreX + ", " + (int) coreY, 20, debugY);
        debugFont.draw(batch, "Tile: " + tileX + ", " + tileY, 20, debugY - 25);
        debugFont.draw(batch, "Chunk: " + chunk.getChunkX() + ", " + chunk.getChunkY(), 20, debugY - 50);

        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        if (titleMenu != null) titleMenu.resize(width, height);
        if (advisoryScreen != null) advisoryScreen.resize(width, height);
        if (goBagScreen != null) goBagScreen.resize(width, height);
        if (pauseMenu != null) pauseMenu.resize(width, height);
        if (shopScreen != null) shopScreen.resize(width, height);
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();

        // sounds: runs cooldowns and fades loops. Runs before the menu screens return, so a loop that
        // nothing asks for anymore (e.g. water while paused) fades out on its own.
        sound.update(delta);

        // take this frame's wheel movement (every frame, so scrolling on menus does not pile up)
        frameScroll = scrollAmount;
        scrollAmount = 0f;

        if (onTitle) {
            sound.requestLoop(LoopSound.MENU_MUSIC);   // music while on the title screen
            int choice = titleMenu.render(delta);
            if (choice != -1) sound.play(SoundEffect.BUTTON_PRESS);   // any main menu button chosen
            if (choice == 0) {                       // NEW GAME: show the weather advisory
                onTitle = false;
                onAdvisory = true;
                advisoryScreen.setDay(day);
                gameState.day = day;
                gameState.isFemale = MathUtils.randomBoolean();  // pick the character once per new game
                gameState.bag.clear();                          // start with an empty bag
            }
            if (choice == 3) Gdx.app.exit();        // QUIT GAME
            return;
        }

        // weather advisory screen
        if (onAdvisory) {
            int choice = advisoryScreen.render(delta);
            if (choice == 0) {                       // PREPARE GO-BAG: show the go-bag screen
                onAdvisory = false;
                onGoBag = true;
            }
            if (choice == 1) {                       // BACK to the title
                onAdvisory = false;
                onTitle = true;
            }
            return;
        }

        // go-bag screen
        if (onGoBag) {
            int choice = goBagScreen.render(delta);
            if (choice == 0) {                       // START DAY: the game starts
                onGoBag = false;
            }
            if (choice == 1) {                       // BACK to the advisory
                onGoBag = false;
                onAdvisory = true;
            }
            return;
        }

        // pause menu: the game is frozen while it is open
        if (paused) {
            sound.requestLoop(LoopSound.MENU_MUSIC);   // music while the pause menu is open
            int choice = pauseMenu.render(delta);
            if (choice == 0 || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) paused = false; // RESUME GAME
            // choice 1 is OPTIONS: nothing there yet
            if (choice == 2) Gdx.app.exit();         // EXIT GAME
            return;
        }


        schoolMarkerBlinkTimer += delta;

        if (schoolMarkerBlinkTimer >= 0.75f) {
            schoolMarkerBlinkTimer = 0f;
        }

        schoolMarkerVisible = schoolMarkerBlinkTimer < 0.375f;

        timeManager.update(delta);



        int currentMinute = (int) timeManager.getCurrentTime();
        int displayedTime = (currentMinute / displayInterval) * displayInterval;

        if (displayedTime != lastLoggedMinute) {
            lastLoggedMinute = displayedTime;

            System.out.printf(
                "Time: %02d:%02d%n",
                displayedTime / 60,
                displayedTime % 60
            );
        }

        if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.F3)) {
            debugMode = !debugMode;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.M)) {
            showFullMap = !showFullMap;

            if (showFullMap) {
                mapCamera.position.set(
                    player.getCoreX(),
                    player.getCoreY(),
                    0
                );

                mapCamera.zoom = 3f;
                mapCamera.update();
            }
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.F11)) {
            fullscreen = !fullscreen;

            if (fullscreen) {
                Gdx.graphics.setUndecorated(true);
                Gdx.graphics.setWindowedMode(
                    Gdx.graphics.getDisplayMode().width,
                    Gdx.graphics.getDisplayMode().height
                );
            } else {
                Gdx.graphics.setUndecorated(false);
                Gdx.graphics.setWindowedMode(1280, 720);
            }
        }

        if (showFullMap) {
            float deltaTime = Gdx.graphics.getDeltaTime();
            float panAmount = MAP_PAN_SPEED * mapCamera.zoom * deltaTime;

            // V = jump back to the player
            if (Gdx.input.isKeyJustPressed(Input.Keys.V)) {
                mapCamera.position.set(player.getCoreX(), player.getCoreY(), 0);
            }

            if (Gdx.input.isKeyPressed(Input.Keys.A)) {
                mapCamera.position.x -= panAmount;
            }
            if (Gdx.input.isKeyPressed(Input.Keys.D)) {
                mapCamera.position.x += panAmount;
            }
            if (Gdx.input.isKeyPressed(Input.Keys.W)) {
                mapCamera.position.y += panAmount;
            }
            if (Gdx.input.isKeyPressed(Input.Keys.S)) {
                mapCamera.position.y -= panAmount;
            }

            float zoomSpeed = 1.5f * deltaTime;

            if (Gdx.input.isKeyPressed(Input.Keys.EQUALS)) {
                mapCamera.zoom -= zoomSpeed;
            }

            if (Gdx.input.isKeyPressed(Input.Keys.MINUS)) {
                mapCamera.zoom += zoomSpeed;
            }

            handleFullMapMouse();

            mapCamera.zoom = Math.max(
                MAP_MIN_ZOOM,
                Math.min(MAP_MAX_ZOOM, mapCamera.zoom)
            );

            mapCamera.update();

            float maxAllowedZoom = Math.min(
                MAP_MAX_ZOOM,
                Math.min(mapWidth / VIRTUAL_WIDTH, mapHeight / VIRTUAL_HEIGHT)
            );

            float minAllowedZoom = Math.min(MAP_MIN_ZOOM, maxAllowedZoom);

            mapCamera.zoom = Math.max(
                minAllowedZoom,
                Math.min(maxAllowedZoom, mapCamera.zoom)
            );

            float halfWidth = VIRTUAL_WIDTH * mapCamera.zoom / 2f;
            float halfHeight = VIRTUAL_HEIGHT * mapCamera.zoom / 2f;

            mapCamera.position.x = Math.max(
                halfWidth,
                Math.min(mapWidth - halfWidth, mapCamera.position.x)
            );

            mapCamera.position.y = Math.max(
                halfHeight,
                Math.min(mapHeight - halfHeight, mapCamera.position.y)
            );

            mapCamera.update();
        }



        ScreenUtils.clear(0.1f, 0.1f, 0.1f, 1);


        // true while the shop was open at the start of this frame, so the Esc that closes it
        // does not also open the pause menu
        boolean shopWasOpen = shopScreen.isOpen();

        if (shopWasOpen) {
            shopScreen.update(delta);  // player is frozen while shopping; E or Esc closes it
        } else if (dialogueManager.isActive()) {
            if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.E)) {
                dialogueManager.closeDialogue();
            }
        } else if (!showFullMap && !arrivalTriggered) {
            // water under the feet slows the player down
            player.setTerrainSpeedMultiplier(waterZones.speedMultiplierAt(player.getFeetBounds()));
            player.update(delta, wall, world.getBuildings(), solids);
            playerInWater = waterZones.isInWater(player.getFeetBounds());
            if (playerInWater) {
                sound.requestLoop(LoopSound.WATER);   // splash, once per step into the water
                // after the splash has finished: steps in water, while walking
                if (sound.isFinished(LoopSound.WATER) && player.isMoving()) {
                    sound.requestLoop(LoopSound.WATER_STEPS);
                }
            }

            if (traffic.update(delta, player)) {
                sound.play(SoundEffect.CAR_HORN);     // a car had to brake for the player, or bumped them
                // TODO: push back + risk log, once the risk log exists
            }

            currentInteraction = findCurrentInteraction();
            if (currentInteraction != null) {
                // standing in a map interaction: E uses it (and not the old test interactables)
                if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
                    useInteraction(currentInteraction);
                }
            } else {
                interactionManager.update(player);
            }
            tileTriggerManager.update(player);

            checkSchoolArrival();
        }


        world.update(
            player.getX(),
            player.getY()
        );

        camera.position.set(
            player.getX(),
            player.getY(),
            0
        );

        camera.update();

        viewport.apply();


        mapRenderer.setView(camera);
        mapRenderer.render(belowPlayerLayers);

        WorldChunk currentChunk = world.getChunkAt(
            player.getX(),
            player.getY()
        );

        if (currentChunk.getChunkX() != lastChunkX ||
            currentChunk.getChunkY() != lastChunkY) {

            lastChunkX = currentChunk.getChunkX();
            lastChunkY = currentChunk.getChunkY();

            System.out.println(
                "Chunk: " +
                    lastChunkX +
                    ", " +
                    lastChunkY
            );
        }

        shape.setProjectionMatrix(camera.combined);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(
            GL20.GL_SRC_ALPHA,
            GL20.GL_ONE_MINUS_SRC_ALPHA
        );

        shape.begin(ShapeRenderer.ShapeType.Filled);

       // world.draw(shape);


        shape.setColor(Color.GRAY);
        wall.draw(shape);

        if (debugMode) {
            shape.setColor(new Color(6f, 6f, 6f, 0.67f));
            shape.circle(
                player.getCoreX(),
                player.getCoreY(),
                2f
            );
        }

        tileTriggerManager.draw(shape, debugMode);
        interactionManager.draw(shape, debugMode);

        shape.end();

        //for sprite
        int dx = 0, dy = 0;
        if (Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.A)) dx -= 1;
        if (Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.D)) dx += 1;
        if (Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.W)) dy += 1;
        if (Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.S)) dy -= 1;
        if (shopWasOpen) { dx = 0; dy = 0; }  // WASD moves the shop cursor, not the player

        boolean moving = (dx != 0 || dy != 0);
        if (moving) {
            stateTime += delta;
            facingX = dx;
            facingY = dy;
        }

        TextureRegion frame;
        boolean flip = false;

        if (facingX != 0) {
            frame = moving ? walkRight.getKeyFrame(stateTime, true) : rightStand;
            flip = facingX < 0;
        } else if (facingY > 0) {
            frame = moving ? walkBack.getKeyFrame(stateTime, true) : backStand;
        } else {
            frame = moving ? walkFront.getKeyFrame(stateTime, true) : frontStand;
        }

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        traffic.draw(batch);
        batch.draw(frame, player.getX() - 16 + (flip ? 64 : 0), player.getY() - 16, flip ? -64 : 64, 64);
        if (playerInWater) {
            splash.update(delta);
            splash.draw(batch, player.getCoreX(), player.getFeetBounds().y);
        }
        batch.end();

        // roofs etc. (layers with drawAbove = true) go over the player
        if (abovePlayerLayers.length > 0) {
            mapRenderer.render(abovePlayerLayers);
        }

        drawMapInteractionPrompt();


        if (debugMode) {
            shape.begin(ShapeRenderer.ShapeType.Line);

            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(
                GL20.GL_SRC_ALPHA,
                GL20.GL_ONE_MINUS_SRC_ALPHA
            );

            world.drawGrid(shape);

            world.drawPlayerTile(
                shape,
                player.getCoreX(),
                player.getCoreY()
            );

            // water zones and the feet area
            waterZones.drawDebug(shape);
            traffic.drawDebug(shape);
            Rectangle feet = player.getFeetBounds();
            shape.rect(feet.x, feet.y, feet.width, feet.height);

            shape.end();

            Gdx.gl.glDisable(GL20.GL_BLEND);
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_0)) {
            showMinimap = !showMinimap;
        }

        float zoomSpeed = 0.8f * Gdx.graphics.getDeltaTime();

        if (Gdx.input.isKeyPressed(Input.Keys.EQUALS)) {
            minimapCamera.zoom = Math.max(
                MINIMAP_MIN_ZOOM,
                minimapCamera.zoom - zoomSpeed
            );
        }

        if (Gdx.input.isKeyPressed(Input.Keys.MINUS)) {
            minimapCamera.zoom = Math.min(
                MINIMAP_MAX_ZOOM,
                minimapCamera.zoom + zoomSpeed
            );
        }


        Gdx.gl.glViewport(
            0,
            0,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );
        if (showMinimap && !showFullMap) {
            drawMinimap();
        }
        if (!showFullMap) {
            drawClock();
        }
        drawInteractionPrompt();
        drawDialogueOverlay();

        if (debugMode) {
            drawDebugInfo();
        }

        staminaBar.draw(batch, shape, player);

        if (showFullMap) {
            drawFullMap();
        }
        drawArrivalOverlay();
        shopScreen.draw();

        // Escape opens the pause menu (checked last, so the whole frame is already drawn)
        if (!shopWasOpen && Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            pauseGame();
        }
    }

    private void pauseGame() {
        // take a picture of the screen as it looks right now, to show behind the menu
        if (pauseSnapshot != null) pauseSnapshot.dispose();
        int w = Gdx.graphics.getBackBufferWidth();
        int h = Gdx.graphics.getBackBufferHeight();
        Pixmap picture = Pixmap.createFromFrameBuffer(0, 0, w, h);
        pauseSnapshot = new Texture(picture);
        picture.dispose();

        TextureRegion region = new TextureRegion(pauseSnapshot);
        region.flip(false, true);  // screen pictures come out upside down
        pauseMenu.setBackground(region);
        paused = true;
    }

    // draws "DAY 1" and the time (e.g. "6:00 AM") in the top-right, beside the minimap
    private void drawClock() {
        int hour = timeManager.getHour();
        int minute = timeManager.getMinute();

        // change 24-hour time into 12-hour time with AM/PM
        String amPm = hour < 12 ? "AM" : "PM";
        int hour12 = hour % 12;
        if (hour12 == 0) hour12 = 12;

        String dayText = "DAY " + timeManager.getDay();
        String timeText = hour12 + ":" + String.format("%02d", minute) + " " + amPm;

        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();

        // right edge of the text: just left of the minimap (180 wide, 20 from the edge)
        float rightX = screenWidth - 20f;
        if (showMinimap) {
            rightX = screenWidth - 180f - 20f - 10f;
        }
        float topY = screenHeight - 20f;

        batch.getProjectionMatrix().setToOrtho2D(0, 0, screenWidth, screenHeight);
        batch.begin();
        // Align.right makes the text end at rightX (width 0 = no wrapping box)
        clockFont.draw(batch, dayText, rightX, topY, 0, Align.right, false);
        clockFont.draw(batch, timeText, rightX, topY - 28f, 0, Align.right, false);
        batch.end();
    }

    private void checkSchoolArrival() {
        if (arrivalTriggered || !schoolPositionLoaded) {
            return;
        }

        if (schoolArrivalArea.contains(player.getCoreX(), player.getCoreY())) {
            arrivalTriggered = true;

            if (timeManager.getCurrentTime() > timeManager.getDeadline()) {
                arrivalMessage = "You arrived late!";
            } else {
                arrivalMessage = "You arrived on time!";
            }

            System.out.println(arrivalMessage);
        }
    }


    private void drawInteractionPrompt() {
        if (interactionManager.getNearbyInteractable() == null) {
            return;
        }

        batch.getProjectionMatrix().setToOrtho2D(
            0,
            0,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );

        batch.begin();

        debugFont.draw(
            batch,
            interactionManager.getNearbyInteractable().getInteractionPrompt(),
            20,
            80
        );

        batch.end();
    }


    private void drawDialogueOverlay() {
        if (!dialogueManager.isActive()) {
            return;
        }

        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();

        shape.setProjectionMatrix(
            new com.badlogic.gdx.math.Matrix4().setToOrtho2D(
                0, 0, screenWidth, screenHeight
            )
        );

        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(0f, 0f, 0f, 0.65f);
        shape.rect(20, 20, screenWidth - 40, 160);
        shape.end();

        batch.getProjectionMatrix().setToOrtho2D(
            0, 0, screenWidth, screenHeight
        );

        batch.begin();

        debugFont.draw(
            batch,
            dialogueManager.getSpeaker(),
            40,
            150
        );

        debugFont.draw(
            batch,
            dialogueManager.getText(),
            40,
            110
        );

        debugFont.draw(
            batch,
            "Press E to continue",
            screenWidth - 200,
            45
        );

        batch.end();
    }

    // Full map mouse controls:
    //  scroll wheel        = zoom in/out, toward whatever is under the cursor
    //  hold left button    = drag the map around
    private void handleFullMapMouse() {
        // same panel as drawFullMap(): 80% of the screen, centered
        float screenW = Gdx.graphics.getWidth();
        float screenH = Gdx.graphics.getHeight();
        float panelW = screenW * 0.8f;
        float panelH = screenH * 0.8f;
        float panelX = (screenW - panelW) / 2f;
        float panelY = (screenH - panelH) / 2f;

        // cursor position measured from the middle of the map panel (y up)
        float fromMidX = Gdx.input.getX() - panelX - panelW / 2f;
        float fromMidY = (screenH - Gdx.input.getY()) - panelY - panelH / 2f;

        // how many world units one screen pixel covers at the current zoom
        float unitsPerPixelX = VIRTUAL_WIDTH * mapCamera.zoom / panelW;
        float unitsPerPixelY = VIRTUAL_HEIGHT * mapCamera.zoom / panelH;

        // drag: move the map with the cursor (screen y goes down, world y goes up)
        if (Gdx.input.isButtonPressed(Input.Buttons.LEFT)) {
            mapCamera.position.x -= Gdx.input.getDeltaX() * unitsPerPixelX;
            mapCamera.position.y += Gdx.input.getDeltaY() * unitsPerPixelY;
        }

        if (frameScroll != 0f) {
            // the map point under the cursor before zooming
            float worldX = mapCamera.position.x + fromMidX * unitsPerPixelX;
            float worldY = mapCamera.position.y + fromMidY * unitsPerPixelY;

            // wheel down = zoom out, wheel up = zoom in (same limits as the + / - keys)
            float maxZoom = Math.min(MAP_MAX_ZOOM, Math.min(mapWidth / VIRTUAL_WIDTH, mapHeight / VIRTUAL_HEIGHT));
            float minZoom = Math.min(MAP_MIN_ZOOM, maxZoom);
            float newZoom = mapCamera.zoom * (float) Math.pow(MAP_SCROLL_ZOOM, frameScroll);
            mapCamera.zoom = Math.max(minZoom, Math.min(maxZoom, newZoom));

            // move the camera so that same point stays under the cursor
            mapCamera.position.x = worldX - fromMidX * VIRTUAL_WIDTH * mapCamera.zoom / panelW;
            mapCamera.position.y = worldY - fromMidY * VIRTUAL_HEIGHT * mapCamera.zoom / panelH;
        }
    }

    private void drawFullMap() {
        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();

        float panelWidth = screenWidth * 0.8f;
        float panelHeight = screenHeight * 0.8f;
        float panelX = (screenWidth - panelWidth) / 2f;
        float panelY = (screenHeight - panelHeight) / 2f;

        OrthographicCamera screenCamera = new OrthographicCamera(
            screenWidth,
            screenHeight
        );
        screenCamera.position.set(screenWidth / 2f, screenHeight / 2f, 0);
        screenCamera.update();

        shape.setProjectionMatrix(screenCamera.combined);
        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(0f, 0f, 0f, 0.75f);
        shape.rect(0, 0, screenWidth, screenHeight);
        shape.setColor(Color.BLACK);
        shape.rect(panelX, panelY, panelWidth, panelHeight);
        shape.end();

        Gdx.gl.glViewport(
            (int) panelX,
            (int) panelY,
            (int) panelWidth,
            (int) panelHeight
        );

        mapRenderer.setView(mapCamera);
        mapRenderer.render();

        Gdx.gl.glViewport(
            0,
            0,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );

        shape.setProjectionMatrix(screenCamera.combined);
        shape.begin(ShapeRenderer.ShapeType.Line);
        shape.setColor(Color.WHITE);
        shape.rect(panelX, panelY, panelWidth, panelHeight);
        shape.end();

        if (schoolPositionLoaded && schoolMarkerVisible) {
            Gdx.gl.glViewport(
                (int) panelX,
                (int) panelY,
                (int) panelWidth,
                (int) panelHeight
            );

            shape.setProjectionMatrix(mapCamera.combined);
            shape.begin(ShapeRenderer.ShapeType.Filled);

            float markerScale = mapCamera.zoom;

            shape.setColor(Color.BLACK);
            shape.circle(schoolX, schoolY, 30f * markerScale);

            shape.setColor(new Color(1f, 0.75f, 0.2f, 1f));
            shape.circle(schoolX, schoolY, 24f * markerScale);

            shape.end();

            Gdx.gl.glViewport(
                0,
                0,
                Gdx.graphics.getWidth(),
                Gdx.graphics.getHeight()
            );
        }

        // player indicator (always shown, does not blink)
        Gdx.gl.glViewport((int) panelX, (int) panelY, (int) panelWidth, (int) panelHeight);
        // The icon is MAP_INDICATOR_TILES tiles wide, so it shrinks with the map as you zoom out.
        // Zoomed in past MAP_INDICATOR_ZOOM it stops growing; zoomed out past MAP_INDICATOR_STOP_ZOOM it stops shrinking.
        float clampedZoom = MathUtils.clamp(mapCamera.zoom, MAP_INDICATOR_ZOOM, Math.max(MAP_INDICATOR_ZOOM, MAP_INDICATOR_STOP_ZOOM));
        float tileOnScreen = MAP_TILE_WORLD * panelWidth / (VIRTUAL_WIDTH * clampedZoom);
        float indicatorScale = MAP_INDICATOR_TILES * tileOnScreen / girlIndicator.getWidth();
        drawPlayerIndicator(mapCamera, panelX, panelY, panelWidth, panelHeight, indicatorScale);
        Gdx.gl.glViewport(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    // Girl/boy indicator at the player's position, its pointy top turned the way they face
    // (facingX/facingY, includes diagonals). scale is in screen pixels per texture pixel.
    // vx/vy/vw/vh is the on-screen area the map is drawn in; set the GL viewport to it first.
    private void drawPlayerIndicator(OrthographicCamera cam, float vx, float vy, float vw, float vh, float scale) {
        Texture tex = gameState.isFemale ? girlIndicator : boyIndicator;
        float w = tex.getWidth() * scale;
        float h = tex.getHeight() * scale;
        // the texture points up (90 degrees), so turn it by the facing angle minus 90
        float rotation = MathUtils.atan2(facingY, facingX) * MathUtils.radiansToDegrees - 90f;

        // where the player is inside the map area, in pixels
        Vector3 p = cam.project(new Vector3(player.getCoreX(), player.getCoreY(), 0), vx, vy, vw, vh);
        float px = Math.round(p.x - vx);
        float py = Math.round(p.y - vy);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        batch.getProjectionMatrix().setToOrtho2D(0, 0, vw, vh);
        batch.begin();
        batch.draw(tex,
            px - w / 2f, py - h / 2f,
            w / 2f, h / 2f, w, h, 1f, 1f, rotation,
            0, 0, tex.getWidth(), tex.getHeight(), false, false);
        batch.end();
    }

    private void drawMinimap() {
        float width = 180f;
        float height = 180f;
        float x = Gdx.graphics.getWidth() - width - 20f;
        float y = Gdx.graphics.getHeight() - height - 20f;

        minimapCamera.position.set(
            player.getCoreX(),
            player.getCoreY(),
            0
        );

        minimapCamera.update();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(
            GL20.GL_SRC_ALPHA,
            GL20.GL_ONE_MINUS_SRC_ALPHA
        );

        OrthographicCamera screenCamera = new OrthographicCamera(
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );
        screenCamera.position.set(
            Gdx.graphics.getWidth() / 2f,
            Gdx.graphics.getHeight() / 2f,
            0
        );
        screenCamera.update();



        Gdx.gl.glViewport(
            (int) x,
            (int) y,
            (int) width,
            (int) height
        );

        mapRenderer.setView(minimapCamera);
        mapRenderer.render();



        if (debugMode) {
            shape.setProjectionMatrix(minimapCamera.combined);
            shape.begin(ShapeRenderer.ShapeType.Filled);
            shape.setColor(Color.WHITE);
            shape.circle(player.getCoreX(), player.getCoreY(), 17f);
            shape.end();
        }

        drawPlayerIndicator(minimapCamera, x, y, width, height, 1f);



        Gdx.gl.glViewport(
            0,
            0,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );

        shape.setProjectionMatrix(screenCamera.combined);

        shape.begin(ShapeRenderer.ShapeType.Line);
        shape.setColor(Color.WHITE);
        shape.rect(x - 2, y - 2, width + 4, height + 4);
        shape.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    private void drawArrivalOverlay() {
        if (!arrivalTriggered) {
            return;
        }

        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();

        shape.setProjectionMatrix(
            new com.badlogic.gdx.math.Matrix4().setToOrtho2D(
                0, 0, screenWidth, screenHeight
            )
        );

        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(0f, 0f, 0f, 0.8f);
        shape.rect(
            screenWidth * 0.2f,
            screenHeight * 0.4f,
            screenWidth * 0.6f,
            screenHeight * 0.2f
        );
        shape.end();

        batch.getProjectionMatrix().setToOrtho2D(
            0, 0, screenWidth, screenHeight
        );

        batch.begin();
        debugFont.draw(
            batch,
            arrivalMessage,
            screenWidth / 2f - 90f,
            screenHeight / 2f + 5f
        );
        batch.end();
    }

    @Override
    public void dispose() {

        shape.dispose();
        batch.dispose();
        debugFont.dispose();

        //for tiled
        map.dispose();
        mapRenderer.dispose();
        //for sprite
        for (Texture t : spriteTextures) t.dispose();

        //loading menu
        titleMenu.dispose();
        advisoryScreen.dispose();
        goBagScreen.dispose();
        pauseMenu.dispose();
        clockFont.dispose();
        shopScreen.dispose();
        eKeyTex.dispose();
        staminaBar.dispose();
        splash.dispose();
        traffic.dispose();
        sound.dispose();
        girlIndicator.dispose();
        boyIndicator.dispose();
        if (pauseSnapshot != null) pauseSnapshot.dispose();
    }
}
