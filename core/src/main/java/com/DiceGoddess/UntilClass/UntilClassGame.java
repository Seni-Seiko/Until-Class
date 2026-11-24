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
import com.DiceGoddess.UntilClass.world.Hazards;
import com.DiceGoddess.UntilClass.world.Weather;
import com.DiceGoddess.UntilClass.npc.Follower;
import com.DiceGoddess.UntilClass.transport.JeepneyScreen;
import com.DiceGoddess.UntilClass.transport.JeepneyStop;
import com.DiceGoddess.UntilClass.npc.NpcManager;
import com.DiceGoddess.UntilClass.navigation.Destination;
import com.DiceGoddess.UntilClass.navigation.GpsRoute;
import com.DiceGoddess.UntilClass.navigation.NavGrid;
import com.DiceGoddess.UntilClass.traffic.TrafficEvent;
import com.DiceGoddess.UntilClass.traffic.TrafficManager;
import com.DiceGoddess.UntilClass.traffic.Vehicle;
import com.DiceGoddess.UntilClass.audio.LoopSound;
import com.DiceGoddess.UntilClass.audio.SoundEffect;
import com.DiceGoddess.UntilClass.audio.SoundManager;
import com.DiceGoddess.UntilClass.story.CutsceneScreen;
import com.DiceGoddess.UntilClass.story.MapTalk;
import com.DiceGoddess.UntilClass.story.StoryLine;
import com.DiceGoddess.UntilClass.story.StoryScript;
import com.DiceGoddess.UntilClass.story.TutorialHints;
import java.util.HashSet;
import java.util.List;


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
    private World world;
    private int lastChunkX;
    private int lastChunkY;
    private TimeManager timeManager;
    private int lastLoggedMinute = -1;
    private float timeMultiplier = 60f;   // game minutes per real minute: 60 = one game minute every real second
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
    private TextureRegion slipFront, slipBack;          // sprites/andrew_slip.png, andrew_slip_back.png
    private static final float SLIP_SPRITE_SIZE = 80f;  // drawn this big (the normal sprite is 64)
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
    private BitmapFont objectiveFont;  // fonts/objective.ttf, for "> Get to school..." under the stamina bar
    // ---- objective text (change these to move/resize it) ----
    private static final int OBJECTIVE_FONT_SIZE = 24;
    private static final float OBJECTIVE_X = 24f;          // from the left edge of the screen
    private static final float OBJECTIVE_FROM_TOP = 95f;   // from the top edge (stamina bar ends at about 60)
    // ---- time reminders under the objective ("10 minutes left!") ----
    // minutes before class (negative = minutes late) when a reminder pops up
    private static final int[] REMINDER_MINUTES = {15, 10, 5, 1, 0, -5, -10, -15, -20, -30};
    private static final float REMINDER_TIME = 3.5f;    // how long it stays (seconds)
    private static final float REMINDER_FLASH = 2f;     // it flashes for this long, then fades out
    private static final float REMINDER_BELOW = 34f;    // this far under the objective
    private final HashSet<Integer> remindersShown = new HashSet<>();
    private String reminderText = "";
    private float reminderTimer = 0f;
    private boolean reminderLate = false;

    // ---- money (coin + amount) right of the stamina bar ----
    private static final float MONEY_ICON_SIZE = 1f;    // coin height compared to the stamina bar (1 = same height)
    private static final float MONEY_GAP = 0.4f;        // space between the bar and the coin (x the bar's height)
    private static final float MONEY_TEXT_GAP = 8f;     // space between the coin and the amount (pixels)
    private Texture moneyIcon;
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
    private NpcManager npcs;               // vendors etc. from the Tiled "npcs" layer
    private Follower lily;                 // walks behind Andrew
    private GpsRoute gps;                  // cyan route to a place picked on the full map
    private Destination mapHover;          // GPS place under the mouse on the full map
    private boolean mapMouseWasDown = false;
    private float mapPressX, mapPressY;    // where the left button went down (screen, y up)
    private boolean mapDragged = false;    // moved too far while held: it was a drag, not a click
    private static final float CLICK_MAX_MOVE = 6f;  // pixels the mouse may move and still count as a click
    private float scrollAmount = 0f;  // wheel movement since last frame, filled in by the input listener
    private float frameScroll = 0f;   // wheel movement for this frame (+ = scrolled down / toward you)
    private static final float MAP_SCROLL_ZOOM = 1.15f;  // how much one wheel notch zooms the full map
    // player icon on the full map
    private static final float MAP_TILE_WORLD = 64f;         // one Tiled tile (32 px) drawn at 2x
    private static final float MAP_INDICATOR_TILES = 3f;     // icon width in tiles (it shrinks with the map as you zoom out)
    private static final float MAP_INDICATOR_ZOOM = 1.8f;    // zooming IN past this: icon stops getting bigger
    private static final float MAP_INDICATOR_STOP_ZOOM = 4f; // zooming OUT past this: icon stops getting smaller (must be bigger than MAP_INDICATOR_ZOOM)

    // ---- story: cutscenes from assets/story/dayN.txt ----
    // A day goes: dayN_morning -> advisory -> go-bag -> dayN_leave -> walk to school
    //             -> dayN_school (or dayN_school_late) -> dayN_evening -> next day.
    // Any scene that is not written is skipped.
    private enum StoryStep { MORNING, LEAVE, SCHOOL, EVENING }
    // start time, spawn point, money and weather of each day: see DaySettings.java
    private static final int CLASS_START = 7 * 60 + 30;    // 7:30 AM: arriving after this is late
    private static final float WALK_SPEED = 180f;          // game units per second (sprint is x1.6, see Player)
    private static final int LAST_DAY = 9;                 // looks for dayN_morning up to this day

    // ---- storm hazards (see world/Hazards.java and world/Weather.java) ----
    private static final float SLIP_CHANCE = 0.25f;        // chance per second of sprinting on a wet road to slip
    private static final float FLOOD_STAMINA_DRAIN = 6f;   // stamina lost per second while wading in floodwater
    private static final float BLOCKER_WARN_DISTANCE = 220f; // Lily says the road is blocked when this close
    private Hazards hazards;
    private NavGrid baseGrid;                               // walkable grid without today's blockers
    private final ArrayList<TestWall> todaySolids = new ArrayList<>();  // walls + today's fallen branches
    private Weather weather = Weather.CLEAR;
    private Rain weatherRain;                               // rain over the game on rainy days
    private static final int RAIN_DROPS = 300;              // how many raindrops on screen in heavy rain
    private boolean wasInFlood = false;
    private int[] mapViewLayers;                            // what the minimap and full map draw (no hazard tiles)
    private int[] mapAllLayers;                             // ...and with the Radio (hazards shown)

    // ---- items (see ItemCatalog.java for the list, InventoryHud.java for the slots) ----
    private static final float WATER_STAMINA = 35f;
    private static final float SNACK_STAMINA = 60f;
    private static final float SNACK_EAT_TIME = 1.5f;       // you stand still this long to eat
    private static final float FLASHLIGHT_DARKNESS = 0.45f; // with a flashlight the dark weather is this much as dark
    private static final Color ITEM_GOOD = new Color(0.45f, 0.95f, 0.45f, 1f);
    private static final Color ITEM_BAD = new Color(1f, 0.4f, 0.35f, 1f);
    private InventoryHud inventory;
    private Texture mapGuide;                               // ui/map_guide_icons.png, left of the full map
    private static final float MAP_GUIDE_PAD = 12f;         // gap around it (pixels)

    // ---- jeepneys (stops = "jeepney" points on the destinations layer; fares in JeepneyScreen.java) ----
    private static final float JEEP_STOP_AREA = 140f;       // stand this close to a stop to press E
    private static final float RIDE_SCREEN_TIME = 2f;       // seconds of "Riding the jeepney..."
    private JeepneyScreen jeepneyScreen;
    private final ArrayList<JeepneyStop> jeepStops = new ArrayList<>();
    private float rideTimer = 0f;
    private JeepneyStop rideTo;
    private float rideMinutes;
    private String rideMessage = "";
    private boolean hadRadio = false;                       // to notice when the Radio is bought or used up
    private boolean itemUsedThisFrame = false;              // for the tutorial tip "press F to use it"
    private static final float GOAL_LEAVE_DISTANCE = 400f;  // "goal: home" counts once you walked this far away...
    private static final float GOAL_REACH_DISTANCE = 150f;  // ...and came back this close
    // screen shake when a vehicle hits the player
    private static final float SHAKE_TIME = 0.35f;      // seconds
    private static final float SHAKE_STRENGTH = 12f;    // how far the camera jumps, in game units
    private float shakeTimer = 0f;

    private StoryScript story;
    private CutsceneScreen cutscene;
    private ResultsScreen resultsScreen;   // end of the day: arrival, money, risks
    private boolean onResults = false;
    // pop-up lines during gameplay: scene "dayN_map_<event>" plays the first time <event> happens that day.
    // Events: start, sprint, store, water, honk, hit
    private MapTalk mapTalk;
    private final HashSet<String> talkPlayed = new HashSet<>();
    private TutorialHints tutorial;   // Day 1 only
    private boolean inCutscene = false;
    private StoryStep storyStep;
    private String objective = "";       // from "prompt:", shown under the stamina bar
    private String goalPlace, goalScene; // from "goal:" (only "home" for now)
    private boolean goalArmed = false;
    private float homeX, homeY;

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
        player = new Player(spawnX, spawnY, WALK_SPEED);
        homeX = spawnX;
        homeY = spawnY;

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
        npcs = new NpcManager(map, 2f);                // people from the Tiled "npcs" layer
        lily = new Follower("lily");                   // sprites/lily_*.png
        lily.placeNextTo(player.getX(), player.getY());
        solids.addAll(npcs.getSolids());               // can't walk through them
        mapInteractions.addAll(npcs.getInteractions()); // E next to a vendor opens their shop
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

        timeManager = new TimeManager(DaySettings.get(1).getStartMinute(), CLASS_START, timeMultiplier);
        story = new StoryScript();
        cutscene = new CutsceneScreen(story);
        mapTalk = new MapTalk(cutscene);
        tutorial = new TutorialHints();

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

        // GPS: walkable grid from every collision rectangle (walls, fences, NPCs), and the places
        baseGrid = new NavGrid(mapWidth, mapHeight, solids);
        gps = new GpsRoute(map, 2f, baseGrid);
        loadJeepneyStops();
        hazards = new Hazards(map, 2f);              // floods and fallen branches, only on their days
        hazards.findDayLayers(map, 2f);              // "hazard..." tile layers: your flood/branch tiles, shown only on their days
        hazards.setDay(1);                           // hide them until the first day starts
        // layers for the minimap and full map: all of them except the hazard tiles
        ArrayList<Integer> viewLayers = new ArrayList<>();
        for (int i = 0; i < map.getLayers().size(); i++) {
            if (!hazards.isHazardLayer(map.getLayers().get(i))) viewLayers.add(i);
        }
        mapViewLayers = new int[viewLayers.size()];
        for (int i = 0; i < mapViewLayers.length; i++) mapViewLayers[i] = viewLayers.get(i);
        mapAllLayers = new int[map.getLayers().size()];
        for (int i = 0; i < mapAllLayers.length; i++) mapAllLayers[i] = i;
        weatherRain = new Rain(RAIN_DROPS, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        todaySolids.addAll(solids);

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
        // slipping (256x256 pictures drawn much smaller, so smooth them instead of sharp pixels)
        slipFront = loadFrame("andrew_slip");
        slipBack = loadFrame("andrew_slip_back");
        slipFront.getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        slipBack.getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);

        walkFront = new Animation<>(0.15f, loadFrame("front1"), frontStand, loadFrame("front2"), frontStand);
        walkBack  = new Animation<>(0.15f, loadFrame("back1"), backStand, loadFrame("back2"), backStand);
        walkRight = new Animation<>(0.15f, loadFrame("right1"), loadFrame("right2"), loadFrame("right3"), rightStand);


        titleMenu = new TitleMenu();
        advisoryScreen = new AdvisoryScreen();
        gameState = new GameState();
        goBagScreen = new GoBagScreen(gameState);
        resultsScreen = new ResultsScreen(gameState);
        jeepneyScreen = new JeepneyScreen(gameState);
        girlIndicator = new Texture("ui/girl_map_indicator.png");
        girlIndicator.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        boyIndicator = new Texture("ui/boy_map_indicator.png");
        boyIndicator.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        pauseMenu = new TitleMenu(new String[]{"RESUME GAME", "NEW GAME", "OPTIONS", "EXIT GAME"});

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

        // objective font: same white with a black outline, different typeface
        FreeTypeFontGenerator objectiveGen = new FreeTypeFontGenerator(Gdx.files.internal("fonts/objective.ttf"));
        p.size = OBJECTIVE_FONT_SIZE;
        objectiveFont = objectiveGen.generateFont(p);
        objectiveGen.dispose();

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
        inventory = new InventoryHud();
        if (Gdx.files.internal("ui/map_guide_icons.png").exists()) {
            mapGuide = new Texture("ui/map_guide_icons.png");
            mapGuide.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);   // drawn smaller: smooth it
        }
        moneyIcon = new Texture("ui/money_icon.png");
        // the 128x128 coin is drawn much smaller, so smooth it (Nearest makes shrunk pixel art jaggy)
        moneyIcon.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);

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
        } else if (mi.type.equalsIgnoreCase("jeepney")) {
            // shopId holds the stop's number in jeepStops
            jeepneyScreen.open(jeepStops.get(Integer.parseInt(mi.shopId)), jeepStops, DaySettings.get(day).getJeepneys());
        } else {
            Gdx.app.log("Interaction", "No action for type '" + mi.type + "'");
        }
    }

    // E key picture floating above the player's head (drawn in world space, over every map layer)
    private void drawMapInteractionPrompt() {
        if (currentInteraction == null || overlayOpen() || showFullMap) return;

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
        if (cutscene != null) cutscene.resize(width, height);
        if (resultsScreen != null) resultsScreen.resize(width, height);
        if (jeepneyScreen != null) jeepneyScreen.resize(width, height);
        if (weatherRain != null && width > 0 && height > 0) weatherRain = new Rain(RAIN_DROPS, width, height);  // rain fills the new size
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
            if (choice == 0) {                       // NEW GAME: Day 1 morning cutscene
                onTitle = false;
                newGame();
            }
            if (choice == 3) Gdx.app.exit();        // QUIT GAME
            return;
        }

        // story cutscene (the clock is stopped while it plays)
        if (inCutscene) {
            if (!cutscene.render(delta)) return;
            inCutscene = false;
            if (cutscene.getPrompt() != null) objective = cutscene.getPrompt();
            if (cutscene.getGoalPlace() != null) {
                goalPlace = cutscene.getGoalPlace();
                goalScene = cutscene.getGoalScene();
                goalArmed = false;
            }
            if (cutscene.isDayOver()) nextDay();
            else afterStory(storyStep);
            return;
        }

        // results of the day (after the school scene, before the evening)
        if (onResults) {
            if (resultsScreen.render(delta)) {
                onResults = false;
                sound.play(SoundEffect.BUTTON_PRESS);
                playStory("day" + day + "_evening", StoryStep.EVENING);
            }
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
            if (choice == 0) {                       // START DAY: leaving scene (if any), then the game starts
                onGoBag = false;
                playStory("day" + day + "_leave", StoryStep.LEAVE);
            }
            if (choice == 1) {                       // BACK to the advisory
                onGoBag = false;
                onAdvisory = true;
            }
            return;
        }

        // riding a jeepney: a short black screen, then you're at the stop you picked
        if (rideTimer > 0f) {
            rideTimer -= delta;
            drawRide();
            if (rideTimer <= 0f) finishRide();
            return;
        }

        // pause menu: the game is frozen while it is open
        if (paused) {
            sound.requestLoop(LoopSound.MENU_MUSIC);   // music while the pause menu is open
            int choice = pauseMenu.render(delta);
            if (choice == 0 || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) paused = false; // RESUME GAME
            if (choice == 1) {                       // NEW GAME: start over from the Day 1 morning
                paused = false;
                newGame();
            }
            // choice 2 is OPTIONS: nothing there yet
            if (choice == 3) Gdx.app.exit();         // EXIT GAME
            return;
        }


        // the clock stops while the full map is open, shopping, or reading a dialogue
        // (the player and the cars are frozen then too)
        if (!showFullMap && !overlayOpen() && !dialogueManager.isActive()) {
            timeManager.update(delta);
            if (reminderTimer > 0f) reminderTimer -= delta;
        }
        checkTimeReminders();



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

        // TESTING ONLY (debug mode, F3 first): F5 skips to the next day's morning
        if (debugMode && Gdx.input.isKeyJustPressed(Input.Keys.F5)) {
            Gdx.app.log("Debug", "F5: skipping Day " + day);
            if (shopScreen.isOpen()) shopScreen.close();
            jeepneyScreen.hide();
            if (dialogueManager.isActive()) dialogueManager.closeDialogue();
            nextDay();
            return;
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
            sound.requestLoop(LoopSound.MAP_MUSIC);   // map music while the full map is open (fades out when closed)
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
        boolean jeepWasOpen = jeepneyScreen.isOpen();   // same for the jeepney stop panel

        if (shopWasOpen) {
            shopScreen.update(delta);  // player is frozen while shopping; E or Esc closes it
            // just left the shop after buying something: Lily's "buy" line
            if (!shopScreen.isOpen() && shopScreen.boughtThisVisit()) talkEvent("buy");
        } else if (jeepWasOpen) {
            if (jeepneyScreen.update(delta) == JeepneyScreen.RIDE) startRide();
        } else if (dialogueManager.isActive()) {
            if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.E)) {
                dialogueManager.closeDialogue();
            }
        } else if (!showFullMap && !arrivalTriggered) {
            // water under the feet slows the player down (map water, and today's puddles and floods)
            Rectangle feet = player.getFeetBounds();
            player.setTerrainSpeedMultiplier(Math.min(waterZones.speedMultiplierAt(feet), hazards.speedMultiplierAt(feet)));
            player.update(delta, wall, world.getBuildings(), todaySolids);
            lily.update(delta, player.getX(), player.getY());   // follows Andrew's footsteps
            if (player.isSprinting()) talkEvent("sprint");
            feet = player.getFeetBounds();
            playerInWater = waterZones.isInWater(feet) || hazards.isInAnyWater(feet);
            if (playerInWater) talkEvent("water");
            updateStormHazards(delta, feet);
            updateItems(delta);
            if (playerInWater) {
                sound.requestLoop(LoopSound.WATER);   // splash, once per step into the water
                // after the splash has finished: steps in water, while walking
                if (sound.isFinished(LoopSound.WATER) && player.isMoving()) {
                    sound.requestLoop(LoopSound.WATER_STEPS);
                }
            }

            TrafficEvent trafficEvent = traffic.update(delta, player);
            if (trafficEvent == TrafficEvent.HONK) {
                sound.play(SoundEffect.CAR_HORN);     // a car had to brake for the player (a warning)
                talkEvent("honk");
            } else if (trafficEvent == TrafficEvent.HIT) {
                hitByVehicle(traffic.getLastHit());
                talkEvent("hit");
            }

            currentInteraction = findCurrentInteraction();
            if (currentInteraction != null && currentInteraction.type.equalsIgnoreCase("shop")) {
                talkEvent("store");
            }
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
            checkGoal();
        }


        gps.update(delta, player.getCoreX(), player.getCoreY());   // route follows the player

        world.update(
            player.getX(),
            player.getY()
        );

        camera.position.set(
            player.getX(),
            player.getY(),
            0
        );

        // screen shake: the camera jumps around a little, less and less until it stops
        if (shakeTimer > 0f) {
            shakeTimer -= delta;
            float strength = SHAKE_STRENGTH * Math.max(0f, shakeTimer / SHAKE_TIME);
            camera.position.x += MathUtils.random(-strength, strength);
            camera.position.y += MathUtils.random(-strength, strength);
        }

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

        // today's floods, puddles and fallen branches, on the ground under everyone
        hazards.draw(shape, delta);

        shape.end();

        //for sprite
        int dx = 0, dy = 0;
        if (Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.A)) dx -= 1;
        if (Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.D)) dx += 1;
        if (Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.W)) dy += 1;
        if (Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.S)) dy -= 1;
        if (shopWasOpen || jeepWasOpen) { dx = 0; dy = 0; }  // WASD moves the panel cursor, not the player
        if (player.isStunned()) { dx = 0; dy = 0; }  // knocked down: no walking animation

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
        hazards.drawPictures(batch);   // hazards/branch.png, if it exists
        traffic.draw(batch);
        npcs.update(player.getCoreX(), player.getCoreY());
        npcs.drawBehind(batch, player.getY());
        // Lily: behind Andrew if she is higher up the screen, in front of him if lower
        boolean lilyBehind = lily.getY() >= player.getY();
        if (lilyBehind) lily.draw(batch);

        // blinks after a hit: hidden every other 0.1 seconds
        boolean blinkHidden = player.isInvulnerable() && (int) (player.getSafeTimer() * 10f) % 2 == 1;
        if (player.isSlipping()) {
            // slip picture: from behind when walking up, otherwise from the front (flipped when facing left).
            // Same feet position as the normal sprite, a bit bigger so the fall is easy to see.
            TextureRegion slip = facingY > 0 ? slipBack : slipFront;
            boolean slipFlip = facingX < 0;
            float s = SLIP_SPRITE_SIZE;
            float left = player.getCoreX() - s / 2f;
            batch.draw(slip, slipFlip ? left + s : left, player.getY() - 16, slipFlip ? -s : s, s);
        } else if (!blinkHidden) {
            batch.draw(frame, player.getX() - 16 + (flip ? 64 : 0), player.getY() - 16, flip ? -64 : 64, 64);
        }
        if (!lilyBehind) lily.draw(batch);
        if (playerInWater) {
            splash.update(delta);
            splash.draw(batch, player.getCoreX(), player.getFeetBounds().y);
        }
        npcs.drawInFront(batch, player.getY());
        batch.end();

        // roofs etc. (layers with drawAbove = true) go over the player
        if (abovePlayerLayers.length > 0) {
            mapRenderer.render(abovePlayerLayers);
        }

        drawWeather(delta);   // darker sky and rain over the world, under the HUD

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
            drawObjective();
        }
        drawInteractionPrompt();
        drawDialogueOverlay();

        if (debugMode) {
            drawDebugInfo();
        }

        staminaBar.draw(batch, shape, player);
        drawMoney();   // always next to the stamina bar, like the bar itself
        if (!showFullMap && !overlayOpen()) {
            inventory.update(delta);
            inventory.draw(batch, objectiveFont, gameState.bag, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        }

        // tutorial hint and pop-up lines (they keep running while you walk; hidden behind the map/shop)
        if (!showFullMap && !overlayOpen()) mapTalk.update(delta);   // paused while hidden, so no line is missed
        tutorial.update(delta, player, showFullMap, overlayOpen(), itemUsedThisFrame);
        itemUsedThisFrame = false;
        if (!showFullMap && !overlayOpen()) {
            float sw = Gdx.graphics.getWidth(), sh = Gdx.graphics.getHeight();
            tutorial.draw(batch, shape, objectiveFont, sw, sh);
            mapTalk.draw(batch, shape, objectiveFont, sw, sh);
        }

        if (showFullMap) {
            drawFullMap();
        }
        shopScreen.draw();
        jeepneyScreen.draw();

        // Escape opens the pause menu (checked last, so the whole frame is already drawn)
        if (!shopWasOpen && !jeepWasOpen && Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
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
            boolean late = timeManager.isLate();
            arrivalMessage = late ? "You arrived late!" : "You arrived on time!";
            System.out.println(arrivalMessage);
            recordArrival(late);

            // the late version of the school scene if it is written, otherwise the normal one
            String lateScene = "day" + day + "_school_late";
            playStory(late && cutscene.has(lateScene) ? lateScene : "day" + day + "_school", StoryStep.SCHOOL);
        }
    }

    // a panel is open over the game (shop or jeepney stop): the player and the clock wait
    private boolean overlayOpen() {
        return shopScreen.isOpen() || jeepneyScreen.isOpen();
    }

    // ---- jeepneys ----

    // every "jeepney" point on the destinations layer becomes a stop you can press E at.
    // Each is named after the closest other place, e.g. "Stop near Dali".
    private void loadJeepneyStops() {
        java.util.List<Destination> places = gps.getDestinations();
        HashSet<String> usedNames = new HashSet<>();
        for (Destination d : places) {
            if (!d.getType().equals("jeepney")) continue;
            Destination closest = null;
            float best = Float.MAX_VALUE;
            for (Destination other : places) {
                if (other.getType().equals("jeepney")) continue;
                float dist = com.badlogic.gdx.math.Vector2.dst(d.getX(), d.getY(), other.getX(), other.getY());
                if (dist < best) {
                    best = dist;
                    closest = other;
                }
            }
            String name = closest == null ? "Jeepney Stop" : "Stop near " + closest.getName();
            String unique = name;
            for (int n = 2; !usedNames.add(unique); n++) unique = name + " " + n;   // two stops near the same place
            int index = jeepStops.size();
            jeepStops.add(new JeepneyStop(unique, d.getX(), d.getY()));
            Rectangle area = new Rectangle(d.getX() - JEEP_STOP_AREA / 2f, d.getY() - JEEP_STOP_AREA / 2f, JEEP_STOP_AREA, JEEP_STOP_AREA);
            mapInteractions.add(new MapInteraction(area, "jeepney", String.valueOf(index)));
        }
        StringBuilder names = new StringBuilder();
        for (JeepneyStop s : jeepStops) names.append(s.getName()).append(" / ");
        Gdx.app.log("Jeepney", "Jeepney stops: " + jeepStops.size() + ": " + names);
    }

    // RIDE was picked: pay (already done by the panel), then the short ride screen
    private void startRide() {
        JeepneyStop to = jeepneyScreen.getRideTo();
        rideMessage = "";
        if (DaySettings.get(day).getJeepneys() == DaySettings.Jeepneys.REROUTED) {
            // flooded roads: the jeepney drops you at the stop closest to the one you picked instead
            JeepneyStop other = null;
            for (JeepneyStop s : jeepStops) {
                if (s == to) continue;
                if (other == null || s.distanceTo(to) < other.distanceTo(to)) other = s;
            }
            if (other != null) {
                rideMessage = "Driver: Sorry, different route today. Some roads are blocked.";
                to = other;
            }
        }
        rideTo = to;
        rideMinutes = jeepneyScreen.getRideMinutes();
        rideTimer = RIDE_SCREEN_TIME;
        gameState.jeepneyRides++;
    }

    // after the ride screen: the clock moved, you and Lily are at the stop
    private void finishRide() {
        timeManager.addMinutes(rideMinutes);
        player.teleport(rideTo.getX() - 16f, rideTo.getY() - 16f);   // the stop point is the middle of the body
        lily.placeNextTo(player.getX(), player.getY());
        gps.refresh(player.getCoreX(), player.getCoreY());
        talkEvent("jeepney");
    }

    private void drawRide() {
        float w = Gdx.graphics.getWidth(), h = Gdx.graphics.getHeight();
        ScreenUtils.clear(0f, 0f, 0f, 1f);
        batch.getProjectionMatrix().setToOrtho2D(0, 0, w, h);
        batch.begin();
        objectiveFont.setColor(1f, 0.85f, 0.3f, 1f);
        objectiveFont.draw(batch, "Riding the jeepney to " + rideTo.getName() + "...", 0, h / 2f + 30f, w, Align.center, false);
        objectiveFont.setColor(Color.WHITE);
        objectiveFont.draw(batch, "+" + Math.round(rideMinutes) + " minutes", 0, h / 2f - 10f, w, Align.center, false);
        if (!rideMessage.isEmpty()) {
            objectiveFont.setColor(1f, 0.5f, 0.4f, 1f);
            objectiveFont.draw(batch, rideMessage, 0, h / 2f - 60f, w, Align.center, false);
            objectiveFont.setColor(Color.WHITE);
        }
        batch.end();
    }

    // ---- items ----

    // picking/using slots, and the items that work by themselves (umbrella, raincoat, radio, flashlight)
    private void updateItems(float delta) {
        int use = inventory.handleInput(frameScroll, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        if (use >= 0) {
            useItem(use);
            itemUsedThisFrame = true;
        }

        // soaked: rain without a raincoat, or with only an umbrella in the wind (it flips inside out)
        boolean raining = weather.getRain() > 0f;
        boolean raincoat = gameState.has(ItemCatalog.RAINCOAT);
        boolean umbrellaWorks = gameState.has(ItemCatalog.UMBRELLA) && !weather.isWindy();
        player.setSoaked(raining && !raincoat && !umbrellaWorks);
        if (raining && raincoat) gameState.itemsHelped.add(ItemCatalog.RAINCOAT);
        else if (raining && umbrellaWorks) gameState.itemsHelped.add(ItemCatalog.UMBRELLA);
        if (raining && weather.isWindy() && gameState.has(ItemCatalog.UMBRELLA) && !raincoat) talkEvent("umbrella");

        if (gameState.has(ItemCatalog.RADIO) && hazards.hasDangerToday()) gameState.itemsHelped.add(ItemCatalog.RADIO);
        if (gameState.has(ItemCatalog.FLASHLIGHT) && weather.getDarkness() > 0.2f) gameState.itemsHelped.add(ItemCatalog.FLASHLIGHT);

        updateGpsGrid();   // only does something when the Radio was just bought (or lost)
    }

    // F (or the slot number again) on a slot
    private void useItem(int slot) {
        if (slot >= gameState.bag.size()) {
            inventory.showMessage("This slot is empty.", Color.WHITE);
            return;
        }
        Item item = gameState.bag.get(slot);
        switch (item.name) {
            case ItemCatalog.WATER:
                player.addStamina(WATER_STAMINA);
                gameState.bag.remove(slot);
                gameState.itemsHelped.add(item.name);
                sound.play(SoundEffect.USED_ITEM);
                inventory.showMessage("+" + (int) WATER_STAMINA + " stamina", ITEM_GOOD);
                break;
            case ItemCatalog.SNACK:
                player.addStamina(SNACK_STAMINA);
                player.freeze(SNACK_EAT_TIME);
                gameState.bag.remove(slot);
                gameState.itemsHelped.add(item.name);
                sound.play(SoundEffect.USED_ITEM);
                inventory.showMessage("Eating... +" + (int) SNACK_STAMINA + " stamina", ITEM_GOOD);
                break;
            case ItemCatalog.FIRST_AID:
                if (!player.isHurt()) {
                    inventory.showMessage("You're not hurt. Keep it for later.", Color.WHITE);
                    break;
                }
                player.setHurt(false);
                gameState.bag.remove(slot);
                gameState.itemsHelped.add(item.name);
                sound.play(SoundEffect.USED_ITEM);
                inventory.showMessage("Treated! Walking normally again.", ITEM_GOOD);
                break;
            default:
                inventory.showMessage(item.name + " works by itself while it's in your bag.", Color.WHITE);
        }
    }

    // today's GPS grid: around fallen branches always, and around floods too if you carry the Radio.
    // Rebuilt only when the Radio comes or goes (it takes a moment).
    private void updateGpsGrid() {
        boolean radio = gameState.has(ItemCatalog.RADIO);
        if (radio == hadRadio) return;
        hadRadio = radio;
        NavGrid todayGrid = baseGrid.copy();
        for (com.badlogic.gdx.math.Polygon branch : hazards.getTodayBlockerShapes()) todayGrid.block(branch);
        if (radio) {
            for (com.badlogic.gdx.math.Polygon flood : hazards.getTodayFloodShapes()) todayGrid.block(flood);
        }
        gps.setGrid(todayGrid);
        gps.refresh(player.getCoreX(), player.getCoreY());   // a tracked route is worked out again on the new grid
    }

    // rain sound, slipping on wet roads, wading in floodwater, and Lily noticing a blocked road
    private void updateStormHazards(float delta, Rectangle feet) {
        if (weather.getRain() > 0f) sound.requestLoop(LoopSound.RAIN);

        // sprinting on a wet road: sometimes you slip
        if (weather.isSlippery() && player.isSprinting() && MathUtils.random() < SLIP_CHANCE * delta) {
            player.slip(facingX, facingY);
            sound.play(SoundEffect.SLIP);
            shakeTimer = SHAKE_TIME * 0.5f;
            gameState.addRisk(clockText(), "Slipped on a wet road (running in the rain)");
            talkEvent("slip");
        }

        // floodwater: very slow (WaterType.FLOOD), tiring, and on the risk log every time you walk in
        boolean inFlood = hazards.isInFlood(feet);
        if (inFlood) {
            player.drainStamina(FLOOD_STAMINA_DRAIN * delta);
            if (!wasInFlood) {
                gameState.addRisk(clockText(), "Walked into floodwater");
                talkEvent("flood");
            }
        }
        wasInFlood = inFlood;

        if (hazards.blockerNear(player.getCoreX(), player.getCoreY(), BLOCKER_WARN_DISTANCE)) talkEvent("blocked");
    }

    // rainy days: a grey-blue layer over the world (darker = worse weather) and falling rain
    private void drawWeather(float delta) {
        if (weather.getDarkness() <= 0f && weather.getRain() <= 0f) return;
        float w = Gdx.graphics.getWidth(), h = Gdx.graphics.getHeight();
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shape.setProjectionMatrix(new com.badlogic.gdx.math.Matrix4().setToOrtho2D(0, 0, w, h));
        if (weather.getDarkness() > 0f) {
            shape.begin(ShapeRenderer.ShapeType.Filled);
            float dark = weather.getDarkness();
            if (gameState.has(ItemCatalog.FLASHLIGHT)) dark *= FLASHLIGHT_DARKNESS;   // the flashlight helps you see
            shape.setColor(0.08f, 0.11f, 0.2f, dark);
            shape.rect(0, 0, w, h);
            shape.end();
        }
        if (weather.getRain() > 0f) {
            if (!showFullMap && !overlayOpen()) weatherRain.update(delta);
            shape.begin(ShapeRenderer.ShapeType.Line);
            weatherRain.draw(shape, weather.getRain());
            shape.end();
        }
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    // a vehicle hit the player: sound, shake, and the player is pushed out sideways from the road
    private void hitByVehicle(Vehicle vehicle) {
        sound.play(SoundEffect.HIT_BY_CAR);
        shakeTimer = SHAKE_TIME;

        // push across the road (away from the vehicle's middle), so he lands off its path
        float awayX = player.getCoreX() - vehicle.getCenterX();
        float awayY = player.getCoreY() - vehicle.getCenterY();
        if (vehicle.isHorizontal()) {
            player.takeHit(0f, awayY >= 0f ? 1f : -1f);
        } else {
            player.takeHit(awayX >= 0f ? 1f : -1f, 0f);
        }
        gameState.carHits++;
        player.setHurt(true);   // walks slower until First Aid
        inventory.showMessage("Hurt! You walk slower. Use First Aid.", ITEM_BAD);
        gameState.addRisk(clockText(), "Hit by a car");
        // TODO (items step): Hurt status
    }

    // the day's goal was reached: remember it for the results screen
    private void recordArrival(boolean late) {
        gameState.arrivalTime = clockText();
        gameState.arrivedLate = late;
        gameState.staminaLeftPercent = Math.round(player.getStamina() / player.getMaxStamina() * 100f);
    }

    // the clock right now, e.g. "7:24 AM"
    private String clockText() {
        int hour = timeManager.getHour();
        int hour12 = hour % 12 == 0 ? 12 : hour % 12;
        return hour12 + ":" + String.format("%02d", timeManager.getMinute()) + (hour < 12 ? " AM" : " PM");
    }

    // "goal: home -> scene": walk away from home, then come back to play the scene
    private void checkGoal() {
        if (!"home".equals(goalPlace)) return;
        float distance = com.badlogic.gdx.math.Vector2.dst(player.getX(), player.getY(), homeX, homeY);
        if (distance > GOAL_LEAVE_DISTANCE) goalArmed = true;
        if (goalArmed && distance < GOAL_REACH_DISTANCE) {
            String scene = goalScene;
            goalPlace = null;
            arrivalTriggered = true;   // stop walking, same as arriving at school
            recordArrival(false);      // going home safely is never "late"
            playStory(scene, StoryStep.SCHOOL);
        }
    }

    // ---- story flow ----

    // a fresh game from Day 1 (title NEW GAME, or NEW GAME in the pause menu)
    private void newGame() {
        if (shopScreen.isOpen()) shopScreen.close();
        jeepneyScreen.hide();
        rideTimer = 0f;
        if (dialogueManager.isActive()) dialogueManager.closeDialogue();
        onAdvisory = false;
        onGoBag = false;
        inCutscene = false;
        onResults = false;
        gameState.isFemale = MathUtils.randomBoolean();  // pick the character once per new game
        gameState.bag.clear();                          // start with an empty bag
        gameState.money = 0;                            // startDay(1) gives Day 1's money
        startDay(1);
    }

    // start of a day: everything back to the morning, then the morning cutscene
    private void startDay(int newDay) {
        day = newDay;
        DaySettings settings = DaySettings.get(newDay);
        gameState.day = newDay;
        gameState.money += settings.getMoney();
        gameState.newDay();   // clears today's record (money spent, arrival, risks)

        // today's weather and storm hazards
        weather = settings.getWeather();
        traffic.setWetRoads(weather.isSlippery());
        hazards.setDay(newDay);
        todaySolids.clear();
        todaySolids.addAll(solids);
        todaySolids.addAll(hazards.getTodayWalls());          // fallen branches can't be walked through
        hadRadio = !gameState.has(ItemCatalog.RADIO);         // forces updateGpsGrid() to run
        updateGpsGrid();
        wasInFlood = false;

        float[] spawn = spawnFor(newDay);
        player.resetForNewDay(spawn[0], spawn[1]);
        lily.placeNextTo(spawn[0], spawn[1]);
        int dayOffset = (newDay - 1) * 1440;   // TimeManager counts minutes from Day 1
        timeManager = new TimeManager(dayOffset + settings.getStartMinute(), dayOffset + CLASS_START, timeMultiplier);
        lastLoggedMinute = -1;

        arrivalTriggered = false;
        showFullMap = false;
        objective = "";
        talkPlayed.clear();
        gps.clear();
        remindersShown.clear();
        reminderTimer = 0f;
        goalPlace = null;
        goalScene = null;
        goalArmed = false;
        advisoryScreen.setDay(newDay);

        playStory("day" + newDay + "_morning", StoryStep.MORNING);
    }

    private float[] spawnFor(int forDay) {
        String name = DaySettings.get(forDay).getSpawn();
        // compare names without spaces at the ends ("spawn_market " in Tiled still counts)
        MapObject point = null;
        for (MapObject obj : map.getLayers().get("objects").getObjects()) {
            if (obj.getName() != null && obj.getName().trim().equals(name)) {
                point = obj;
                break;
            }
        }
        if (point == null) {
            Gdx.app.error("Story", "no spawn point '" + name + "' in the objects layer, starting at home");
            return new float[]{homeX, homeY};
        }
        return new float[]{
            point.getProperties().get("x", Float.class) * 2f,
            point.getProperties().get("y", Float.class) * 2f
        };
    }

    // plays a scene; if it is not written, goes straight to what comes after it
    private void playStory(String scene, StoryStep step) {
        storyStep = step;
        mapTalk.clear();     // a cutscene starts: no pop-up lines or tips over it
        tutorial.stop();
        if (cutscene.has(scene)) {
            cutscene.play(scene);
            inCutscene = true;
        } else {
            afterStory(step);
        }
    }

    // what happens after each part of the day
    private void afterStory(StoryStep step) {
        switch (step) {
            case MORNING:
                onAdvisory = true;                                    // advisory, then go-bag
                break;
            case LEAVE:                                               // play!
                talkEvent("start");
                if (day == 1) tutorial.start(player);
                break;
            case SCHOOL:                                              // results, then the evening
                onResults = true;
                resultsScreen.show();
                break;
            case EVENING:
                nextDay();
                break;
        }
    }

    // the next day that has a morning scene (so a day can be skipped by removing its file)
    private void nextDay() {
        for (int d = day + 1; d <= LAST_DAY; d++) {
            if (cutscene.has("day" + d + "_morning")) {
                startDay(d);
                return;
            }
        }
        // no more days: the end, back to the title
        day = 1;
        onTitle = true;
    }

    // something happened during gameplay: play "dayN_map_<event>" if it is written, once per day
    private void talkEvent(String event) {
        String scene = "day" + day + "_map_" + event;
        if (!talkPlayed.add(scene)) return;   // already played today
        List<StoryLine> lines = story.get(scene);
        if (lines != null) mapTalk.play(lines);
    }

    // the current objective under the stamina bar, and the money under that
    private void drawObjective() {
        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();
        batch.getProjectionMatrix().setToOrtho2D(0, 0, screenWidth, screenHeight);
        batch.begin();
        if (!objective.isEmpty()) {
            objectiveFont.draw(batch, "> " + objective, OBJECTIVE_X, screenHeight - OBJECTIVE_FROM_TOP);
        }

        // time reminder: flashes, then fades out
        if (reminderTimer > 0f) {
            float shown = REMINDER_TIME - reminderTimer;
            if (shown < REMINDER_FLASH) {
                boolean on = (int) (shown * 8f) % 2 == 0;   // switches color 8 times a second
                if (reminderLate) {
                    if (on) objectiveFont.setColor(1f, 0.25f, 0.25f, 1f);   // red
                    else objectiveFont.setColor(Color.WHITE);
                } else {
                    if (on) objectiveFont.setColor(1f, 0.85f, 0.2f, 1f);    // yellow
                    else objectiveFont.setColor(1f, 0.3f, 0.2f, 1f);        // red
                }
            } else {
                float fade = reminderTimer / (REMINDER_TIME - REMINDER_FLASH);
                if (reminderLate) objectiveFont.setColor(1f, 0.25f, 0.25f, fade);
                else objectiveFont.setColor(1f, 0.85f, 0.2f, fade);
            }
            float y = screenHeight - OBJECTIVE_FROM_TOP - (objective.isEmpty() ? 0f : REMINDER_BELOW);
            objectiveFont.draw(batch, reminderText, OBJECTIVE_X, y);
            objectiveFont.setColor(Color.WHITE);
        }
        batch.end();
    }

    // pops up "10 minutes left!" etc. when the clock passes each REMINDER_MINUTES mark (once per day)
    private void checkTimeReminders() {
        if (arrivalTriggered || "home".equals(goalPlace)) return;   // already there, or the goal isn't school
        int minutesLeft = (int) Math.ceil(timeManager.getDeadline() - timeManager.getCurrentTime());
        Integer newest = null;
        for (int mark : REMINDER_MINUTES) {
            if (minutesLeft <= mark && remindersShown.add(mark)) newest = mark;   // the latest mark passed wins
        }
        if (newest == null) return;

        int m = newest;
        if (m > 1) reminderText = m + " minutes left!";
        else if (m == 1) reminderText = "1 minute left!";
        else if (m == 0) reminderText = "Class has started! You're late!";
        else reminderText = "You're " + (-m) + " minutes late!";
        reminderLate = m <= 0;
        reminderTimer = REMINDER_TIME;
        sound.play(m == 0 ? SoundEffect.TIMES_UP : SoundEffect.TIME_LEFT);   // 7:30 gets its own sound
    }

    // coin and amount, right of the stamina bar (call after staminaBar.draw, it says where the bar is)
    private void drawMoney() {
        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();
        float size = staminaBar.getHeight() * MONEY_ICON_SIZE;          // as tall as the bar
        float x = staminaBar.getRight() + staminaBar.getHeight() * MONEY_GAP;
        float y = staminaBar.getY() + (staminaBar.getHeight() - size) / 2f;   // centred on the bar

        batch.getProjectionMatrix().setToOrtho2D(0, 0, screenWidth, screenHeight);
        batch.begin();
        batch.draw(moneyIcon, x, y, size, size);
        String amount = String.valueOf(gameState.money);
        float textY = staminaBar.getY() + staminaBar.getHeight() / 2f + objectiveFont.getCapHeight() / 2f;
        com.badlogic.gdx.graphics.g2d.GlyphLayout amountLayout = new com.badlogic.gdx.graphics.g2d.GlyphLayout(objectiveFont, amount);
        objectiveFont.draw(batch, amount, x + size + MONEY_TEXT_GAP, textY);

        // statuses after the money: HURT (red) and SOAKED (blue), so you know why you're slow or tired
        float statusX = x + size + MONEY_TEXT_GAP + amountLayout.width + 24f;
        if (player.isHurt()) {
            objectiveFont.setColor(1f, 0.35f, 0.3f, 1f);
            objectiveFont.draw(batch, "HURT", statusX, textY);
            statusX += new com.badlogic.gdx.graphics.g2d.GlyphLayout(objectiveFont, "HURT").width + 16f;
        }
        if (player.isSoaked()) {
            objectiveFont.setColor(0.45f, 0.75f, 1f, 1f);
            objectiveFont.draw(batch, "SOAKED", statusX, textY);
        }
        objectiveFont.setColor(Color.WHITE);
        batch.end();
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

        // GPS: a click (press + release without moving) on a place tracks it / stops tracking it.
        // Dragging still moves the map.
        float mouseX = Gdx.input.getX();
        float mouseY = screenH - Gdx.input.getY();
        mapHover = gps.findAt(mapCamera, panelX, panelY, panelW, panelH, mouseX, mouseY);
        boolean down = Gdx.input.isButtonPressed(Input.Buttons.LEFT);
        if (down && !mapMouseWasDown) {
            mapPressX = mouseX;
            mapPressY = mouseY;
            mapDragged = false;
        }
        if (down && com.badlogic.gdx.math.Vector2.dst(mouseX, mouseY, mapPressX, mapPressY) > CLICK_MAX_MOVE) {
            mapDragged = true;
        }
        if (!down && mapMouseWasDown && !mapDragged) {
            Destination clicked = gps.findAt(mapCamera, panelX, panelY, panelW, panelH, mapPressX, mapPressY);
            if (clicked != null) {
                gps.toggle(clicked, player.getCoreX(), player.getCoreY());
                sound.play(SoundEffect.BUTTON_PRESS);
            }
        }
        mapMouseWasDown = down;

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
        // everything except the hazard tiles (a surprise), unless you carry the Radio
        mapRenderer.render(gameState.has(ItemCatalog.RADIO) ? mapAllLayers : mapViewLayers);

        // GPS route and the places (sizes stay the same on screen at any zoom)
        float mapUnitsPerPixel = VIRTUAL_WIDTH * mapCamera.zoom / panelWidth;
        gps.drawRoute(shape, mapCamera, mapUnitsPerPixel);
        gps.drawIcons(shape, mapCamera, mapUnitsPerPixel, mapHover);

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

        // map legend (ui/map_guide_icons.png) in the black area left of the map, top-aligned with it
        if (mapGuide != null) {
            float pad = MAP_GUIDE_PAD;
            float scale = Math.min((panelX - pad * 2) / mapGuide.getWidth(), panelHeight / mapGuide.getHeight());
            if (scale > 0f) {
                float w = mapGuide.getWidth() * scale, h = mapGuide.getHeight() * scale;
                batch.getProjectionMatrix().setToOrtho2D(0, 0, screenWidth, screenHeight);
                batch.begin();
                batch.setColor(Color.WHITE);
                batch.draw(mapGuide, pad, panelY + panelHeight - h, w, h);
                batch.end();
            }
        }

        // (the school is shown by the GPS school pin, ui/marker_school.png)

        // player indicator (always shown, does not blink)
        Gdx.gl.glViewport((int) panelX, (int) panelY, (int) panelWidth, (int) panelHeight);
        // The icon is MAP_INDICATOR_TILES tiles wide, so it shrinks with the map as you zoom out.
        // Zoomed in past MAP_INDICATOR_ZOOM it stops growing; zoomed out past MAP_INDICATOR_STOP_ZOOM it stops shrinking.
        float clampedZoom = MathUtils.clamp(mapCamera.zoom, MAP_INDICATOR_ZOOM, Math.max(MAP_INDICATOR_ZOOM, MAP_INDICATOR_STOP_ZOOM));
        float tileOnScreen = MAP_TILE_WORLD * panelWidth / (VIRTUAL_WIDTH * clampedZoom);
        float indicatorScale = MAP_INDICATOR_TILES * tileOnScreen / girlIndicator.getWidth();
        drawPlayerIndicator(mapCamera, panelX, panelY, panelWidth, panelHeight, indicatorScale);

        // place pictures and names (hovered / tracked) on top
        gps.drawIconPicturesAndLabels(batch, clockFont, mapCamera, panelX, panelY, panelWidth, panelHeight, mapHover, 1f, true);
        Gdx.gl.glViewport(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        // how to use it, under the map
        batch.getProjectionMatrix().setToOrtho2D(0, 0, screenWidth, screenHeight);
        batch.begin();
        clockFont.draw(batch, "Click a place for a route  -  click it again to stop  -  V: back to you",
            0, panelY - 10f, screenWidth, Align.center, false);
        batch.end();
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
        // everything except the hazard tiles (a surprise), unless you carry the Radio
        mapRenderer.render(gameState.has(ItemCatalog.RADIO) ? mapAllLayers : mapViewLayers);

        // GPS route on the minimap too (720 game units across 180 pixels)
        float miniUnitsPerPixel = 720f * minimapCamera.zoom / width;
        gps.drawRoute(shape, minimapCamera, miniUnitsPerPixel * 0.7f);
        gps.drawIcons(shape, minimapCamera, miniUnitsPerPixel * 0.6f, null);



        if (debugMode) {
            shape.setProjectionMatrix(minimapCamera.combined);
            shape.begin(ShapeRenderer.ShapeType.Filled);
            shape.setColor(Color.WHITE);
            shape.circle(player.getCoreX(), player.getCoreY(), 17f);
            shape.end();
        }

        gps.drawIconPicturesAndLabels(batch, clockFont, minimapCamera, x, y, width, height, null, 0.55f, false);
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
        objectiveFont.dispose();
        shopScreen.dispose();
        eKeyTex.dispose();
        staminaBar.dispose();
        moneyIcon.dispose();
        inventory.dispose();
        if (mapGuide != null) mapGuide.dispose();
        jeepneyScreen.dispose();
        splash.dispose();
        traffic.dispose();
        sound.dispose();
        cutscene.dispose();
        resultsScreen.dispose();
        npcs.dispose();
        lily.dispose();
        hazards.dispose();
        gps.dispose();
        mapTalk.dispose();
        tutorial.dispose();
        girlIndicator.dispose();
        boyIndicator.dispose();
        if (pauseSnapshot != null) pauseSnapshot.dispose();
    }
}
