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
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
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
    // game minutes per real minute: 30 = one game minute every 2 real seconds (6:00 -> 7:30 takes 3 real minutes).
    // Jeepney ride times and the Day 1 clock follow it by themselves.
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

    //Aya
    private TiledMap map;
    private OrthogonalTiledMapRenderer mapRenderer;
    private ArrayList<TestWall> solids = new ArrayList<>();
    private int[] belowPlayerLayers; // map layer indices drawn before the player
    private int[] abovePlayerLayers; // layers with drawAbove = true, drawn after the player
    private Animation<TextureRegion> walkFront, walkBack, walkRight;
    private TextureRegion frontStand, backStand, rightStand;
    private Animation<TextureRegion> coatWalkFront, coatWalkBack, coatWalkRight;   // wearing the raincoat
    private TextureRegion coatFrontStand, coatBackStand, coatRightStand;
    private Animation<TextureRegion> umbWalkFront, umbWalkBack, umbWalkRight, umbWalkLeft;   // umbrella open
    private TextureRegion umbFrontStand, umbBackStand, umbRightStand, umbLeftStand;
    private boolean umbrellaFrame = false;                  // this frame's picture is an umbrella one
    private static final float UMBRELLA_PAD_SIDE = 24f;     // umbrella pictures reach this far past the normal one (art pixels)...
    private static final float UMBRELLA_PAD_BOTTOM = 6f;    // ...and this far below its feet
    private TextureRegion eatingFrame;                      // ui/eating_1.png, while eating a snack
    private float eatTimer = 0f;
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
    private boolean escClosedMap = false;   // this frame's Esc closed the full map (so it doesn't also pause)
    private OrthographicCamera mapCamera;

    private float mapWidth;
    private float mapHeight;

    private static final float MAP_MIN_ZOOM = 0.9f;
    private static final float MAP_MAX_ZOOM = 8.0f;
    private static final float MAP_PAN_SPEED = 1000f;
    private TitleMenu titleMenu;
    private boolean canResume = false;   // left a game through EXIT TO MAIN MENU: the title shows RESUME GAME first
    private static final String[] TITLE_ITEMS = {"NEW GAME", "CHOOSE DAY", "HOW TO PLAY", "OPTIONS", "QUIT GAME"};
    private static final String[] TITLE_ITEMS_RESUME = {"RESUME GAME", "NEW GAME", "CHOOSE DAY", "HOW TO PLAY", "OPTIONS", "QUIT GAME"};
    // CHOOSE DAY: the title menu shows one line per day ("DAY 2: LIGHT RAIN") and BACK instead
    private boolean choosingDay = false;
    private int[] titleDays;   // the days on that list, in order

    private void setCanResume(boolean resume) {
        canResume = resume;
        choosingDay = false;
        titleMenu.setItems(resume ? TITLE_ITEMS_RESUME : TITLE_ITEMS);
    }

    // CHOOSE DAY on the title: the menu becomes the list of days (the ones with a morning scene), then BACK
    private void openTitleDayList() {
        titleDays = playableDays();
        String[] items = new String[titleDays.length + 1];
        for (int i = 0; i < titleDays.length; i++) {
            int d = titleDays[i];
            items[i] = "DAY " + d + ": " + DaySettings.get(d).getWeather().name().replace('_', ' ');
        }
        items[titleDays.length] = "BACK";
        choosingDay = true;
        titleMenu.setItems(items);
    }

    // the day list: picked a day (start it), BACK or Esc (the usual title words again). Returns true if handled.
    private boolean updateTitleDayList(int choice) {
        if (!choosingDay) return false;
        boolean back = choice == titleDays.length || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE);
        if (back) {
            if (choice == -1) sound.play(SoundEffect.BUTTON_PRESS);   // Esc: the click sound too
            setCanResume(canResume);
        } else if (choice >= 0) {
            int d = titleDays[choice];
            setCanResume(false);   // a new run from that day: nothing to resume
            onTitle = false;
            startChapter(d);
        }
        return true;
    }
    private boolean onTitle = true;
    private AdvisoryScreen advisoryScreen;
    private boolean onAdvisory = false;
    private int day = 1;
    private GameState gameState;
    private GoBagScreen goBagScreen;
    private boolean onGoBag = false;
    private TitleMenu pauseMenu;
    private boolean paused = false;
    private OptionsPanel optionsPanel;     // music/SFX sliders, opened from the pause menu
    private boolean showOptions = false;
    private EndScreen endScreen;           // after the last day: "Thank you for playing"
    private JeepneyNotice jeepneyNotice;   // "NO JEEPNEYS TODAY" banner (Day 4), after the school banner
    private HowToPlayScreen howToPlay;     // HOW TO PLAY on the title screen
    private boolean showHowToPlay = false;
    private boolean onEndScreen = false;
    private boolean exploring = false;     // EXPLORE MAP from the end screen: free walk, no clock or hazards
    private boolean wentHome = false;      // today ended by turning back home ("goal: home", Day 5)
    private boolean slowedByWater = false; // water under the feet is slowing the player (SLOWED icon)
    private boolean mapTipAgainShown = false; // Day 3: the [M] map tip already came back today
    private boolean day1StartTalkWaiting = false; // Day 1: the opening lines wait until the tips are done
    private boolean day1CarWarned = false;        // Day 1: the "WATCH OUT FOR CARS" banner was shown
    private boolean day1ClockWaitingForTalk = false;   // Day 1: the tutorial is done, the clock waits for the lines to end
    private float day1FollowStart = -1f;
    private boolean day1ShopOpened = false;      // Day 1: the player already went into the store before the snack part
    private boolean day1ShopWasOpen = false;     // Day 1: the shop was open last frame (to see the moment it opens)
    private boolean day1BoughtEarly = false;     // ...and bought something there
    private boolean day1JeepTipShown = false;    // Day 1: the "Press E at the jeepney stop" tip came up already
    private static final float DAY1_FOLLOW_DISTANCE = 250f;   // walk this much closer to the store to finish that tip
    private static final String DAY1_STORE = "7/11";  // the Day 1 tutorial store: its map name contains this
    private Texture pauseSnapshot;  // picture of the game, shown behind the pause menu
    private Texture resultsSnapshot;          // picture of the map when the day's goal was reached, behind the results
    private boolean takeResultsSnapshot;      // take it this frame, once the map is drawn (before the HUD)
    private BitmapFont clockFont;   // pixel font for the clock beside the minimap
    private BitmapFont staminaFont; // small, for the stamina number inside the bar
    private BitmapFont objectiveFont;  // VL Gothic Regular, for "Objective: Get to school..." under the stamina bar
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
    private static final float REMINDER_DROP = 4f;      // "The clock is running!" / "You're late!" drawn this many pixels lower
    private final HashSet<Integer> remindersShown = new HashSet<>();
    // ---- status icons under the objective (HURT, SOAKED) ----
    private static final float STATUS_FROM_TOP = 170f;     // top of the first icon, from the top edge (below the reminder line)
    private static final float STATUS_ICON_SIZE = 54f;     // hurt.png / soaked.png are 64x64, drawn this big
    private static final float STATUS_GAP = 8f;            // between two icons
    private static final float STATUS_KEY_H = 26f;         // key pictures in the explanation ("First Aid [F]")
    private static final float STATUS_EXPLAIN_TIME = 5f;   // the explanation beside a new icon stays this long...
    private static final float STATUS_FADE = 0.6f;         // ...and fades out over the last part
    private static final String[] STATUS_NAMES = {"HURT", "SOAKED", "SLOWED", "LIMITED VISION"};
    // how Andrew looks while hurt (so it is easy to see, not only the icon)
    private static final float HURT_PULSE_RED = 0.45f;   // how red the hurt pulse gets
    private static final float HURT_PULSE_SPEED = 4f;
    private float hurtPulseTime = 0f;
    private static final String[] STATUS_HELP = {
        "You walk slower. Use First Aid [F] to heal.",
        "You walk slower and tire faster. Put on a Raincoat [F] or open an Umbrella [F].",
        "Water on the road slows you down. Find a way around it!",
        "It's too dark to see far. Pack a Flashlight and turn it on [F]."
    };
    private static final Color[] STATUS_COLORS = {new Color(1f, 0.35f, 0.3f, 1f), new Color(0.45f, 0.75f, 1f, 1f),
        new Color(1f, 0.75f, 0.3f, 1f), new Color(0.75f, 0.7f, 1f, 1f)};
    private static final boolean[] STATUS_EXPLAIN_ONCE = {false, false, true, false};   // SLOWED: explained only the first time in a game
    private Texture[] statusIcons;                          // same order as STATUS_NAMES
    private final boolean[] statusWasOn = new boolean[4];
    private final float[] statusExplain = new float[4];
    private final boolean[] statusExplained = new boolean[4];   // explained at least once this game
    private final float[] statusAge = new float[4];             // seconds since each status started (for the animation)
    private static final float STATUS_POP = 0.5f, STATUS_POP_TIME = 0.3f;   // a new icon starts 50% bigger, shrinks over 0.3 s
    private static final float STATUS_BOB = 3f, STATUS_BOB_SPEED = 3f;      // then floats up and down this many pixels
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
    private final ArrayList<Rectangle> jeepAreasFromMap = new ArrayList<>(); // "jeepney" rectangles, given to stops later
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
    private static final float MINIMAP_SIZE = 230f, MINIMAP_MARGIN = 24f;   // the minimap, top right (screen pixels)
    private static final float MINIMAP_FRAME = 5f;          // yellow frame round it (plus a thin darker gold line inside)
    // the game's yellow: the START DAY / CONTINUE buttons (F7B25E), and a darker gold from the art for the inner line
    private static final Color MINIMAP_FRAME_DARK = Color.valueOf("F7B25E"), MINIMAP_FRAME_LIGHT = Color.valueOf("DAA45E");
    // the deadline: banner when a day's walk begins, and the countdown under the clock
    private static final float GOAL_BANNER_TIME = 4.5f;    // seconds the "SCHOOL STARTS AT 7:30" banner stays
    private static final float GOAL_BANNER_FRAME_TIME = 0.2f;   // ui/time_reminderN.png frames, if there are several
    private static final float GOAL_BANNER_SLIDE = 20f;         // it slides down this many pixels as it appears
    private final ArrayList<Texture> goalBannerFrames = new ArrayList<>();
    private static final int COUNTDOWN_YELLOW = 15, COUNTDOWN_RED = 5;   // minutes left when it turns yellow / red
    private static final float COUNTDOWN_SCALE = 0.8f;     // the countdown under the minimap, a bit smaller than the objective
    private float goalBannerTimer = 0f;
    private static final float RAIN_QUIET = 0.5f;          // rain sound on Days 2-4: half its usual volume (0.3 x 0.5 = 15%)
    private static final float WIND_LOUD = 2.3f;           // wind sound on Day 4: louder than usual (0.3 x 2.3 = 69%)
    private static final float BLOCKER_WARN_DISTANCE = 220f; // Lily says the road is blocked when this close
    private static final float BRANCH_TOUCH_MARGIN = 6f;     // this close to the fallen branch counts as touching it (Hurt)
    private Hazards hazards;
    private NavGrid baseGrid;                               // walkable grid without today's blockers

    // ---- Day 1 guided tutorial (see startDay1Tutorial) ----
    private enum Day1Step { OFF, TO_STOP, SNACK, USE_IT, RIDE, TO_SCHOOL }
    private Day1Step day1Step = Day1Step.OFF;
    private static final float DAY1_NEAR = 260f;            // this close to the stop counts as "at the stop"
    private static final float DAY1_SPARE_MINUTES = 5f;     // only used if riding isn't faster than walking
    private Destination day1StopPlace, day1StorePlace, day1SchoolPlace;
    private JeepneyStop day1RideTo;                          // the stop near school
    private boolean day1Bought = false;                      // left a shop after buying, this frame
    private final ArrayList<TestWall> todaySolids = new ArrayList<>();  // walls + today's fallen branches
    private Weather weather = Weather.CLEAR;
    private Rain weatherRain;                               // rain over the game on rainy days
    private static final int RAIN_DROPS = 300;              // how many raindrops on screen in heavy rain
    private boolean wasInFlood = false;
    private int[] mapViewLayers;                            // what the minimap and full map draw (no hazard or objects_3_5... tiles)
    private int[] mapAllLayers;                             // ...and after the Radio was used (hazards shown)

    // ---- items (see ItemCatalog.java for the list, InventoryHud.java for the slots) ----
    private static final float WATER_STAMINA = 35f;
    private static final float SNACK_STAMINA = 60f;
    private static final float SNACK_EAT_TIME = 1.5f;       // you stand still this long to eat
    private static final float FLASHLIGHT_RADIUS = 300f;   // world units: the clear circle around the player (light on or off)
    private static final float FLASHLIGHT_SOFT_START = 0.6f; // the light starts fading at this part of the radius (1 = hard edge)
    // flashlight OFF or not packed: black outside the circle, the day's darkness times this
    // (Light rain 0.15 -> 0.38, Heavy rain 0.3 -> 0.75, Wind 0.33 -> 0.83, Severe 0.4 -> 0.9)...
    private static final float NO_LIGHT_MULT = 2.5f;
    private static final float NO_LIGHT_MAX = 0.9f;   // ...but never darker than this
    // flashlight ON: outside the circle is just the day's usual weather tint (at most 0.4)
    private static final float DARK_R = 0.08f, DARK_G = 0.11f, DARK_B = 0.2f;   // colour of the dark-weather layer
    private Texture flashlightGlow;                        // soft circle: see-through middle, dark edge (made in create)
    private final Vector3 flashlightPos = new Vector3();
    // the hint row above the full map: [left click] Track Waypoint   [U] Go Back to Andrew
    private static final float MAP_HINT_ICON_H = 32f;     // icons are drawn this tall (screen pixels)
    private static final float MAP_HINT_ICON_GAP = 10f;   // icon to its words
    private static final float MAP_HINT_PAIR_GAP = 48f;   // between the two hints
    private Texture mouseLeftIcon, mouseWheelIcon, keyVIcon;
    private Texture mapExitIcon;                            // ui/exit_button.png, upper right of the full map
    private boolean mapExitHovered = false;                 // for the hover sound
    private static final float MAP_EXIT_SIZE = 44f, MAP_EXIT_INSET = 10f;   // its size, and gap from the map's corner
    private final GlyphLayout hintLayout = new GlyphLayout();
    private boolean radioHeard = false;                    // the Radio was used today: hazards show on the map
    // the days the stores that sell a Radio are marked on the map (ring + radio picture, a reminder on the
    // minimap's edge) with an optional "Buy a Radio" objective, until one is bought. Day 2: you start with 60 and
    // a Radio costs 60. Days 3-4: floods and fallen wires, when it pays off (money carries over, so it can be
    // saved up). Not Day 5: that day is about staying home, not going shopping. Empty = never.
    private static final int[] RADIO_STORE_DAYS = {2, 3, 4};
    private static final int RADIO_PRICE = 60;   // same as in ShopCatalog (for the "buy" or "save up" banner)

    private static boolean isRadioStoreDay(int d) {
        for (int x : RADIO_STORE_DAYS) if (x == d) return true;
        return false;
    }
    private static final Color ITEM_GOOD = new Color(0.45f, 0.95f, 0.45f, 1f);
    private static final Color ITEM_BAD = new Color(1f, 0.4f, 0.35f, 1f);
    private InventoryHud inventory;
    private Texture mapGuide;                               // ui/map_guide_icons.png, left of the full map
    private static final float MAP_GUIDE_PAD = 12f;         // gap around it (pixels)

    // ---- jeepneys (stops = "jeepney" points on the destinations layer; fares in JeepneyScreen.java) ----
    private static final float JEEP_STOP_AREA = 320f;       // the square around a stop where E works (bigger = easier to reach)
    private static final float RIDE_SCREEN_TIME = 2f;       // seconds of "Riding the jeepney..."
    private static final float RIDE_SCREEN_MAX = 10f;       // ...but never longer than this while waiting for car_start
    private float rideScreenAge = 0f;                       // seconds the ride screen has been up
    private static final float RIDE_SKIP_DELAY = 0.3f;      // SPACE / ENTER / click can skip the ride screen after this long
    private JeepneyScreen jeepneyScreen;
    private final ArrayList<JeepneyStop> jeepStops = new ArrayList<>();
    private float rideTimer = 0f;

    // "Day N" loading screen (ui/loading_screen_dayN.png) before each day's morning cutscene
    private static final float LOADING_TIME = 4.4f;        // seconds it stays on screen
    private static final float LOADING_FADE = 0.3f;        // fade in / out at the start and end
    private static final int LOADING_FRAMES = 3;           // the picture is this many frames side by side
    private static final float LOADING_FRAME_TIME = 0.25f; // seconds per frame
    private float loadingTimer = 0f;
    private Texture loadingTexture;
    private TextureRegion[] loadingFrames;
    private JeepneyStop rideTo;
    private float rideMinutes;
    private String rideMessage = "";
    private boolean hadRadio = false;                       // radioHeard last time the GPS grid was built
    private boolean itemUsedThisFrame = false;              // for the tutorial tip "press F to use it"
    private static final float GOAL_LEAVE_DISTANCE = 300f;  // "goal: home" counts once you walked this far away...
    private static final float GOAL_REACH_DISTANCE = 150f;  // ...and came back this close
    private static final float HOME_TRIGGER_DOWN = 5f;      // the "back home" point sits this many pixels below the spawn
    private String homeScenePending;                        // reached home: this cutscene plays after the pop-up lines
    // Day 5, back home: after the lines, Andrew walks to the door and in (Lily follows), then the cutscene
    private static final float HOUSE_DOOR_UP = 60f;         // the doorway is this far above the spawn point (world units)
    private static final float HOUSE_WALK_SPEED = 120f;     // walking in, a bit slower than normal
    private static final float HOUSE_FADE_TIME = 1.2f;      // at the door: Andrew and Lily fade away and the screen
                                                            // fades to black over this long, then the cutscene
    private static final float HOUSE_MAX_TIME = 5f;         // in case Lily gets stuck: the cutscene starts anyway
    private boolean enteringHouse, andrewInside, lilyInside;
    private float enterTimer, insideTimer;
    private int enterDx, enterDy;                           // walking direction, for the animation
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
    private String objective = "";       // from "prompt:" (the bullet list below is what's drawn now)
    private ObjectiveList objectives;    // all of today's objectives as bullets on the left
    private float statusTop;             // where the status icons start (under the objective list), set each frame
    // the free strip at the top middle, between the money (top left) and the clock (top right): the tips go there
    private float hudLeftEdge = 0f, hudRightEdge = 0f;   // set each frame by drawMoney / drawClock
    private String goalPlace, goalScene; // from "goal:" (only "home" for now)
    private boolean goalArmed = false;
    private float homeX, homeY;

    @Override
    public void create() {
        ScreenMode.load();   // fullscreen if it was on last time (Options > GRAPHICS, or F11)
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
        JeepneyScreen.setClockScale(timeMultiplier / 60f);   // ride times follow the clock speed (before logDay1Timing)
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
        logDay1Timing();
        hazards = new Hazards(map, 2f);              // floods and fallen branches, only on their days
        hazards.findDayLayers(map, 2f);              // "hazard..." tile layers: your flood/branch tiles, shown only on their days
        hazards.setDay(1);                           // hide them until the first day starts
        // layers for the minimap and full map: all of them except the hazard tiles and the day-only
        // objects (objects_3_5...). Like the hazards, those show on both maps once the Radio is used.
        ArrayList<Integer> viewLayers = new ArrayList<>();
        for (int i = 0; i < map.getLayers().size(); i++) {
            MapLayer layer = map.getLayers().get(i);
            if (!hazards.isHazardLayer(layer) && !hazards.isDayObjectLayer(layer)) viewLayers.add(i);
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

        // the same with the raincoat on
        coatFrontStand = loadFrame("raincoat_frontstand");
        coatBackStand  = loadFrame("raincoat_backstand");
        coatRightStand = loadFrame("raincoat_right2");
        coatWalkFront = new Animation<>(0.15f, loadFrame("raincoat_front1"), coatFrontStand, loadFrame("raincoat_front2"), coatFrontStand);
        coatWalkBack  = new Animation<>(0.15f, loadFrame("raincoat_back1"), coatBackStand, loadFrame("raincoat_back2"), coatBackStand);
        coatWalkRight = new Animation<>(0.15f, loadFrame("raincoat_right1"), loadFrame("raincoat_right2"), loadFrame("raincoat_right3"), coatRightStand);

        // with the umbrella open (96x88 pictures, the boy in the same spot inside each)
        umbFrontStand = loadFrame("umbrella_frontstand");
        umbBackStand  = loadFrame("umbrella_backstand");
        umbRightStand = loadFrame("umbrella_right2");
        umbLeftStand  = loadFrame("umbrella_left2");
        umbWalkFront = new Animation<>(0.15f, loadFrame("umbrella_front1"), umbFrontStand, loadFrame("umbrella_front2"), umbFrontStand);
        umbWalkBack  = new Animation<>(0.15f, loadFrame("umbrella_back1"), umbBackStand, loadFrame("umbrella_back2"), umbBackStand);
        umbWalkRight = new Animation<>(0.15f, loadFrame("umbrella_right1"), umbRightStand, loadFrame("umbrella_right3"), umbRightStand);   // 1, 2, 3, 2 like the normal walk
        umbWalkLeft  = new Animation<>(0.15f, loadFrame("umbrella_left1"), umbLeftStand, loadFrame("umbrella_left3"), umbLeftStand);

        // eating a snack
        Texture eatTex = new Texture("ui/eating_1.png");
        eatTex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        spriteTextures.add(eatTex);
        eatingFrame = new TextureRegion(eatTex);


        titleMenu = new TitleMenu(TITLE_ITEMS);
        advisoryScreen = new AdvisoryScreen();
        gameState = new GameState();
        goBagScreen = new GoBagScreen(gameState);
        resultsScreen = new ResultsScreen(gameState);
        jeepneyScreen = new JeepneyScreen(gameState);
        girlIndicator = new Texture("ui/girl_map_indicator.png");
        girlIndicator.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        boyIndicator = new Texture("ui/boy_map_indicator.png");
        boyIndicator.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        pauseMenu = new TitleMenu(new String[]{"RESUME GAME", "OPTIONS", "HOW TO PLAY", "EXIT TO MAIN MENU"});
        optionsPanel = new OptionsPanel(sound);
        endScreen = new EndScreen();
        jeepneyNotice = new JeepneyNotice();
        howToPlay = new HowToPlayScreen();
        loadGoalBannerFrames();   // ui/time_reminderN.png
        flashlightGlow = makeFlashlightGlow();
        mouseLeftIcon = new Texture("ui/mouse_left_click.png");
        mouseLeftIcon.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        mouseWheelIcon = new Texture("ui/mouse_wheel.png");   // middle button / wheel: zoom the full map
        mouseWheelIcon.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        mapExitIcon = new Texture("ui/exit_button.png");      // closes the full map
        mapExitIcon.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        // ui/key_u.png (until it exists: the old key_v.png, so the game still starts)
        keyVIcon = new Texture(Gdx.files.internal("ui/key_u.png").exists() ? "ui/key_u.png" : "ui/key_v.png");
        keyVIcon.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        statusIcons = new Texture[]{new Texture("ui/hurt.png"), new Texture("ui/soaked.png"), new Texture("ui/icon_slowed.png"),
            new Texture("ui/limited_vision_icon.png")};
        for (Texture t : statusIcons) t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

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
        // small font for the stamina number inside the bar
        p.size = 14;
        p.borderWidth = 1;
        staminaFont = gen.generateFont(p);
        p.borderWidth = 2;
        gen.dispose();

        // objective font: same white with a black outline, different typeface
        FreeTypeFontGenerator objectiveGen = new FreeTypeFontGenerator(Gdx.files.internal("fonts/VL Gothic regular.ttf"));
        p.size = OBJECTIVE_FONT_SIZE;
        objectiveFont = objectiveGen.generateFont(p);
        objectiveFont.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);   // smooth font
        objectiveGen.dispose();
        objectives = new ObjectiveList();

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
            if (type.equalsIgnoreCase("jeepney")) {
                jeepAreasFromMap.add(area);   // a stop's E area drawn in Tiled: given to the closest stop in loadJeepneyStops
                continue;
            }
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
            sound.play(SoundEffect.MENU_OPEN);
            shopScreen.open(mi.shopId);
        } else if (mi.type.equalsIgnoreCase("jeepney")) {
            sound.play(SoundEffect.MENU_OPEN);   // same sound as opening a shop
            // shopId holds the stop's number in jeepStops
            if (day1ClockHeld()) startDay1Clock();   // went for the jeepney before finishing the tutorial
            JeepneyStop here = jeepStops.get(Integer.parseInt(mi.shopId));
            jeepneyScreen.open(here, jeepStops, DaySettings.get(day).getJeepneys(), day);
            day1CheckFare(here);   // Day 1: no money for any ride from here -> "we'll have to walk"
            if (day1Step != Day1Step.OFF && day1RideTo != null) jeepneyScreen.preselect(day1RideTo);   // Day 1: the stop near school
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
        if (optionsPanel != null) optionsPanel.resize(width, height);
        if (endScreen != null) endScreen.resize(width, height);
        if (howToPlay != null) howToPlay.resize(width, height);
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

        // F11: fullscreen on / off on every screen (the same switch as Options > GRAPHICS)
        if (Gdx.input.isKeyJustPressed(Input.Keys.F11)) ScreenMode.toggle();

        // take this frame's wheel movement (every frame, so scrolling on menus does not pile up)
        frameScroll = scrollAmount;
        scrollAmount = 0f;

        if (onTitle) {
            sound.requestLoop(LoopSound.MENU_MUSIC);   // music while on the title screen
            if (showOptions) {
                // the title stays drawn behind the Options window, but ignores input
                titleMenu.render(delta, false);
                if (optionsPanel.render(delta)) showOptions = false;
                return;
            }
            if (showHowToPlay) {
                // same: the title behind, the How to Play book on top
                titleMenu.render(delta, false);
                if (howToPlay.render(delta)) {
                    showHowToPlay = false;
                    sound.play(SoundEffect.BUTTON_PRESS);
                }
                return;
            }
            int choice = titleMenu.render(delta);
            if (choice != -1) sound.play(SoundEffect.BUTTON_PRESS);   // any main menu button chosen
            if (updateTitleDayList(choice)) return;   // the CHOOSE DAY list is showing
            if (canResume && choice == 0) {          // RESUME GAME: straight back to the map where they left off
                onTitle = false;
                return;
            }
            if (canResume && choice > 0) choice--;   // the rest are the usual buttons, one lower
            if (choice == 0) {                       // NEW GAME: Day 1 morning cutscene
                setCanResume(false);
                onTitle = false;
                newGame();
            }
            if (choice == 1) openTitleDayList();     // CHOOSE DAY: start from any day
            if (choice == 2) {                       // HOW TO PLAY: the controls and the goal
                howToPlay.open();
                showHowToPlay = true;
            }
            if (choice == 3) {                       // OPTIONS: the same window as in the pause menu
                optionsPanel.open();
                showOptions = true;
            }
            if (choice == 4) Gdx.app.exit();        // QUIT GAME
            return;
        }

        // the very end (after the Day 5 cutscene): explore the map, or back to the title
        if (onEndScreen) {
            sound.requestLoop(LoopSound.END_MUSIC);   // the end music (already playing if the summary sound finished)
            int choice = endScreen.render(delta);
            if (choice != EndScreen.NOTHING) sound.play(SoundEffect.BUTTON_PRESS);
            if (choice == EndScreen.EXPLORE) {
                onEndScreen = false;
                startExplore();
            } else if (choice == EndScreen.QUIT_TO_MENU) {
                onEndScreen = false;
                onTitle = true;
                setCanResume(false);   // the game is over: nothing to resume
            } else if (choice > EndScreen.DAY_PICKED) {   // CHOOSE A DAY: play again from that day
                onEndScreen = false;
                startChapter(choice - EndScreen.DAY_PICKED);
            }
            return;
        }

        // "Day N" loading screen before each day, then the morning cutscene
        if (loadingTimer > 0f) {
            sound.requestLoop(LoopSound.loading(day));   // the day's loading music, once
            loadingTimer -= delta;
            drawLoadingScreen();
            if (loadingTimer <= 0f) playStory("day" + day + "_morning", StoryStep.MORNING);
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
            if (resultsScreen.isSummary()) {
                // the whole-game summary: the ending sound once, then the end music (it carries on to the end screen)
                sound.requestLoop(LoopSound.ENDING_SUMMARY);
                if (sound.isFinished(LoopSound.ENDING_SUMMARY)) sound.requestLoop(LoopSound.END_MUSIC);
            }
            if (resultsScreen.render(delta, frameScroll)) {
                onResults = false;
                sound.play(SoundEffect.BUTTON_PRESS);
                if (resultsScreen.isSummary()) {
                    onEndScreen = true;   // after the summary: "Thank you for playing"
                    endScreen.show(playableDays());
                } else {
                    playStory("day" + day + "_evening", StoryStep.EVENING);
                }
            }
            return;
        }

        // weather advisory screen
        if (onAdvisory) {
            sound.requestLoop(LoopSound.ADVISORY);   // loops while the advisory is up, fades out after
            if (advisoryScreen.render(delta)) {     // clicked anywhere: on to the go-bag screen
                sound.play(SoundEffect.BUTTON_PRESS);
                onAdvisory = false;
                onGoBag = true;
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
            sound.requestLoop(LoopSound.game(day));   // the day's music keeps going during the ride
            sound.requestLoop(LoopSound.CAR_START);   // the jeepney sets off (plays once)
            rideTimer -= delta;
            rideScreenAge += delta;
            drawRide();
            // the screen stays at least RIDE_SCREEN_TIME, and until car_start has played to the end
            // (RIDE_SCREEN_MAX: in case the sound never reports it finished)
            boolean soundDone = sound.isFinished(LoopSound.CAR_START);
            if (rideTimer <= 0f && !soundDone && rideScreenAge < RIDE_SCREEN_MAX) rideTimer = 0.0001f;
            // SPACE / ENTER / click skips it (same keys as the dialogue; not in the first moment, so the
            // RIDE click itself doesn't skip it). car_start fades out by itself once it isn't asked for.
            boolean skip = Gdx.input.isKeyJustPressed(Input.Keys.SPACE) || Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
                || Gdx.input.justTouched();
            if (skip && rideScreenAge > RIDE_SKIP_DELAY) {
                sound.play(SoundEffect.DIALOGUE_SKIP);
                rideTimer = 0f;
            }
            if (rideTimer <= 0f) finishRide();
            return;
        }

        // pause menu: the game is frozen while it is open
        if (paused) {
            sound.requestLoop(LoopSound.MENU_MUSIC);   // music while the pause menu is open
            if (showOptions) {
                // the pause menu stays drawn behind the Options window, but ignores input
                pauseMenu.render(delta, false);
                if (optionsPanel.render(delta)) showOptions = false;
                return;
            }
            if (showHowToPlay) {
                // same: the pause menu behind, the How to Play book on top (Esc / E / X closes it, back to the menu)
                pauseMenu.render(delta, false);
                if (howToPlay.render(delta)) {
                    showHowToPlay = false;
                    sound.play(SoundEffect.BUTTON_PRESS);
                }
                return;
            }
            int choice = pauseMenu.render(delta);
            if (choice == 1) {                       // OPTIONS: music and SFX sliders
                sound.play(SoundEffect.BUTTON_PRESS);
                optionsPanel.open();
                showOptions = true;
                return;
            }
            if (choice == 2) {                       // HOW TO PLAY: the controls and the goal
                sound.play(SoundEffect.BUTTON_PRESS);
                howToPlay.open();
                showHowToPlay = true;
                return;
            }
            if (choice == 0 || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) paused = false; // RESUME GAME
            if (choice == 3) {                       // EXIT TO MAIN MENU: back to the title (RESUME GAME there comes back)
                sound.play(SoundEffect.BUTTON_PRESS);
                paused = false;
                onTitle = true;
                setCanResume(true);
            }
            return;
        }


        // the clock stops while the full map is open, shopping, or reading a dialogue
        // (the player and the cars are frozen then too)
        // (exploring after the end: the clock never moves and there are no reminders)
        if (!exploring && !showFullMap && !overlayOpen() && !dialogueManager.isActive() && !day1ClockHeld()) {
            timeManager.update(delta);
            if (reminderTimer > 0f) reminderTimer -= delta;
        }
        if (!exploring) checkTimeReminders();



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

        // TESTING ONLY (debug mode, F3 first): F6 puts Andrew and Lily at school, so the arrival plays
        // (on time / late from the clock as it is now), then the school scene and the rest of the day
        if (debugMode && Gdx.input.isKeyJustPressed(Input.Keys.F6)) {
            if (exploring || "home".equals(goalPlace) || arrivalTriggered || !schoolPositionLoaded) {
                Gdx.app.log("Debug", "F6: no school to arrive at right now");
            } else {
                Gdx.app.log("Debug", "F6: jumping to school on Day " + day);
                if (shopScreen.isOpen()) shopScreen.close();
                jeepneyScreen.hide();
                if (dialogueManager.isActive()) dialogueManager.closeDialogue();
                showFullMap = false;
                player.teleport(schoolX - 16f, schoolY - 16f);   // the school's middle is the middle of the body
                lily.placeNextTo(player.getX(), player.getY());
                checkSchoolArrival();
                return;
            }
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.M)) {
            if (showFullMap) showFullMap = false;
            else openFullMap();
        }
        // Esc closes the full map too (and that press doesn't also open the pause menu)
        escClosedMap = false;
        if (showFullMap && Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            sound.play(SoundEffect.BUTTON_PRESS);
            showFullMap = false;
            mapMouseWasDown = false;
            escClosedMap = true;
        }

        // clicking the minimap (top right) opens the full map too
        if (!showFullMap && showMinimap && !overlayOpen() && Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            float mx = Gdx.input.getX(), my = Gdx.graphics.getHeight() - Gdx.input.getY();
            float left = Gdx.graphics.getWidth() - MINIMAP_SIZE - MINIMAP_MARGIN;
            float bottom = Gdx.graphics.getHeight() - MINIMAP_SIZE - MINIMAP_MARGIN;
            if (mx >= left && mx <= left + MINIMAP_SIZE && my >= bottom && my <= bottom + MINIMAP_SIZE) {
                openFullMap();
                mapMouseWasDown = true;   // this click opened the map: it must not also pick a place on it
                mapDragged = true;
            }
        }


        // the day's music while playing on the map (the full map has its own music instead)
        if (!showFullMap) sound.requestLoop(LoopSound.game(day));
        checkRadioBought();

        if (showFullMap) {
            sound.requestLoop(LoopSound.MAP_MUSIC);   // map music while the full map is open (fades out when closed)
            float deltaTime = Gdx.graphics.getDeltaTime();
            float panAmount = MAP_PAN_SPEED * mapCamera.zoom * deltaTime;

            // U = jump back to the player
            if (Gdx.input.isKeyJustPressed(Input.Keys.U)) {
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
            if (!shopScreen.isOpen() && shopScreen.boughtThisVisit()) {
                talkEvent("buy");
                day1Bought = true;   // for the Day 1 tutorial ("now use it")
            }
        } else if (jeepWasOpen) {
            if (jeepneyScreen.update(delta) == JeepneyScreen.RIDE) startRide();
        } else if (dialogueManager.isActive()) {
            if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.E)) {
                dialogueManager.closeDialogue();
            }
        } else if (!showFullMap && !arrivalTriggered) {
            // water under the feet slows the player down (map water, and today's puddles and floods)
            Rectangle feet = player.getFeetBounds();
            float terrain = Math.min(waterZones.speedMultiplierAt(feet), hazards.speedMultiplierAt(feet));
            player.setTerrainSpeedMultiplier(terrain);
            slowedByWater = terrain < 1f;   // any water that slows you (puddles, floods, map water): the SLOWED icon
            traffic.vehicleBounds(player.vehicleBoxes());   // vehicles are solid: he can't walk into or over them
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
            } else if (trafficEvent == TrafficEvent.HIT && !exploring) {   // exploring: cars can't hurt you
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

            if (!exploring) {   // exploring: there is no school or home to reach
                checkSchoolArrival();
                checkGoal();
            }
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
        if (enteringHouse) { dx = enterDx; dy = enterDy; }  // Day 5: walking into the house by himself

        boolean moving = (dx != 0 || dy != 0);
        if (moving) {
            stateTime += delta * player.getStatusSpeed();   // hurt / soaked: the legs move slower too (heavy steps)
            facingX = dx;
            facingY = dy;
        }

        TextureRegion frame;
        boolean flip = false;

        // umbrella open (F on it): the umbrella sprites (own left pictures, so no flipping).
        // Otherwise wearing the raincoat (F on it): the raincoat sprites. Otherwise the normal ones.
        // (only one of the two is ever on: see swapRainGear)
        boolean coat = raincoatOn() && !umbrellaOn();
        umbrellaFrame = umbrellaOn() && !coat;
        if (umbrellaFrame) {
            if (facingX > 0) {
                frame = moving ? umbWalkRight.getKeyFrame(stateTime, true) : umbRightStand;
            } else if (facingX < 0) {
                frame = moving ? umbWalkLeft.getKeyFrame(stateTime, true) : umbLeftStand;
            } else if (facingY > 0) {
                frame = moving ? umbWalkBack.getKeyFrame(stateTime, true) : umbBackStand;
            } else {
                frame = moving ? umbWalkFront.getKeyFrame(stateTime, true) : umbFrontStand;
            }
        } else if (facingX != 0) {
            frame = moving ? (coat ? coatWalkRight : walkRight).getKeyFrame(stateTime, true) : (coat ? coatRightStand : rightStand);
            flip = facingX < 0;
        } else if (facingY > 0) {
            frame = moving ? (coat ? coatWalkBack : walkBack).getKeyFrame(stateTime, true) : (coat ? coatBackStand : backStand);
        } else {
            frame = moving ? (coat ? coatWalkFront : walkFront).getKeyFrame(stateTime, true) : (coat ? coatFrontStand : frontStand);
        }

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        hazards.drawPictures(batch);   // hazards/branch.png, if it exists
        traffic.draw(batch);
        npcs.update(player.getCoreX(), player.getCoreY());
        npcs.drawBehind(batch, player.getY());
        // Lily: behind Andrew if she is higher up the screen, in front of him if lower
        boolean lilyBehind = lily.getY() >= player.getY();
        lily.setRaincoat(raincoatOn());   // Lily wears her raincoat while Andrew wears his...
        lily.setUmbrella(umbrellaOn());   // ...and opens her umbrella while his is open
        float charAlpha = 1f - houseFade();   // Day 5, going into the house: both fade away
        if (lilyBehind) drawLily(charAlpha);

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
        } else if (!blinkHidden && charAlpha > 0f) {
            Color tint = statusTint();      // hurt: a slow red pulse
            batch.setColor(tint.r, tint.g, tint.b, tint.a * charAlpha);
            if (eatTimer > 0f) {
                // eating a snack: the eating picture until it is done (same size and place as the normal one)
                batch.draw(eatingFrame, player.getX() - 16, player.getY() - 16, 64, 64);
            } else if (umbrellaFrame) {
                // umbrella pictures are bigger (96x88) with the boy in the same spot inside, so they are drawn
                // reaching UMBRELLA_PAD_* art pixels past the normal 48x64 picture (same scale: 64/48 wide, 1 tall)
                float sx = 64f / 48f;
                batch.draw(frame, player.getX() - 16 - UMBRELLA_PAD_SIDE * sx, player.getY() - 16 - UMBRELLA_PAD_BOTTOM,
                    frame.getRegionWidth() * sx, frame.getRegionHeight());
            } else {
                batch.draw(frame, player.getX() - 16 + (flip ? 64 : 0), player.getY() - 16, flip ? -64 : 64, 64);
            }
            batch.setColor(Color.WHITE);
        }
        if (!lilyBehind) drawLily(charAlpha);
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
            // back to map coordinates: drawWeather() (rainy days) leaves shape on screen coordinates,
            // which put every debug line off screen from Day 2 on
            shape.setProjectionMatrix(camera.combined);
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

            // where E works: jeepney stops in cyan, shops and everything else in orange
            for (MapInteraction mi : mapInteractions) {
                if (mi.type.equalsIgnoreCase("jeepney")) shape.setColor(0.2f, 0.9f, 1f, 1f);
                else shape.setColor(1f, 0.6f, 0.1f, 1f);
                shape.rect(mi.area.x, mi.area.y, mi.area.width, mi.area.height);
            }
            // feet box (orange, from above): only for water / puddles
            Rectangle feet = player.getFeetBounds();
            shape.rect(feet.x, feet.y, feet.width, feet.height);
            // body hitbox (magenta): what walls and vehicles really collide with, centred on the sprite
            Rectangle body = player.getBodyBounds();
            shape.setColor(Color.MAGENTA);
            shape.rect(body.x, body.y, body.width, body.height);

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
        if (takeResultsSnapshot) {
            takeResultsSnapshot = false;
            snapshotForResults();   // just the map (the HUD isn't drawn yet)
        }
        if (showMinimap && !showFullMap) {
            drawMinimap();
        }
        if (!showFullMap) {
            // no clock while exploring. During the Day 1 tutorial (tips + store) it shows but stays stopped at 6:00
            if (!exploring) drawClock();
            drawObjective();
            if (!overlayOpen()) {
                drawGoalBanner(delta);
                jeepneyNotice.draw(batch, delta);   // waits until the school banner is gone
            }
            drawStatuses(delta);
            drawSchoolArrow(delta);   // now and then: an arrow around Andrew pointing to school
            drawFloatTexts(delta);   // "+35 stamina", "Soaked! Speed -25%"... above Andrew
        }
        drawInteractionPrompt();
        drawDialogueOverlay();

        if (debugMode) {
            drawDebugInfo();
        }

        staminaBar.draw(batch, shape, player);
        staminaBar.drawNumber(batch, staminaFont, player);   // "73.4 / 100" on the bar (for testing balance)
        drawMoney();   // always next to the stamina bar, like the bar itself
        if (!showFullMap && !overlayOpen()) {
            // pop-up lines first (their band along the bottom), then the inventory on top of the band
            if (!bannerUp()) mapTalk.draw(batch, shape, objectiveFont, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());   // (not under a banner)
            inventory.update(delta);
            inventory.draw(batch, objectiveFont, gameState.bag, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        }

        // tutorial hint and pop-up lines (they keep running while you walk; hidden behind the map/shop)
        mapTalk.setHeld(bannerUp());   // banners first, then the pop-up lines (they never overlap)
        if (!showFullMap && !overlayOpen()) mapTalk.update(delta);   // paused while hidden, so no line is missed
        updateGoingHome(delta);
        if (day1Step != Day1Step.OFF) updateDay1(day1Bought);
        day1ClockAfterTalk();   // Day 1: the clock starts once the "Look at the time!" lines are done
        // Day 3: when Andrew says "Let me check the map", the "Press [M] to open the map" tip comes back (once)
        if (day == 3 && !mapTipAgainShown && mapTalk.currentText().toLowerCase().contains("check the map")) {
            mapTipAgainShown = true;
            if (!showFullMap) tutorial.showMap();
        }
        day1Bought = false;
        tutorial.update(delta, player, showFullMap, overlayOpen(), itemUsedThisFrame, mapTalk.isTalking() || bannerUp());   // tips wait for banners and dialogue
        itemUsedThisFrame = false;
        if (!showFullMap && !overlayOpen()) {
            float sw = Gdx.graphics.getWidth(), sh = Gdx.graphics.getHeight();
            // no clock (exploring): the tips may go up to the minimap, or the screen edge
            float right = !exploring ? hudRightEdge : showMinimap ? sw - MINIMAP_SIZE - MINIMAP_MARGIN - MINIMAP_FRAME : sw;
            float left = Math.max(hudLeftEdge, objectives.getRight());   // clear of the money and the objective list
            tutorial.draw(batch, shape, objectiveFont, sw, sh, left, right);
        }

        if (showFullMap) {
            drawFullMap();
        }
        shopScreen.draw();
        jeepneyScreen.draw();
        drawHouseFade();   // Day 5: going into the house, the screen fades to black before the cutscene

        // Escape opens the pause menu (checked last, so the whole frame is already drawn)
        if (!shopWasOpen && !jeepWasOpen && !escClosedMap && Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            pauseGame();
        }
    }

    // Lily, see-through by this much (1 = normal, 0 = gone)
    private void drawLily(float alpha) {
        if (alpha <= 0f) return;
        batch.setColor(1f, 1f, 1f, alpha);
        lily.draw(batch);
        batch.setColor(Color.WHITE);
    }

    // Day 5, going into the house: the whole screen fades to black (over everything, HUD too)
    private void drawHouseFade() {
        float fade = inCutscene ? 1f : houseFade();   // the cutscene just started this frame: stay black (no flash)
        if (fade <= 0f) return;
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shape.getProjectionMatrix().setToOrtho2D(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(0f, 0f, 0f, fade);
        shape.rect(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        shape.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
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

    // ---- the "this way to school" arrow ----
    // Every SCHOOL_ARROW_EVERY seconds it shows for SCHOOL_ARROW_SHOW seconds: a yellow arrow circling Andrew,
    // pointing at the school, with "SCHOOL" by it. Only while walking to school and the school is off screen.
    private static final float SCHOOL_ARROW_EVERY = 20f;     // seconds from one showing to the next
    private static final float SCHOOL_ARROW_SHOW = 4f;       // seconds it stays up
    private static final float SCHOOL_ARROW_FIRST = 6f;      // the first one, this long after the walk starts
    private static final float SCHOOL_ARROW_RADIUS = 95f;    // pixels from Andrew's middle
    private static final float SCHOOL_ARROW_SIZE = 22f;      // length of the arrow head
    private static final Color SCHOOL_ARROW_COLOR = Color.valueOf("FFD84A");
    private float schoolArrowTimer = SCHOOL_ARROW_FIRST;     // counts down to the next showing; below 0 = on screen
    private final Vector3 schoolArrowPoint = new Vector3();

    private void drawSchoolArrow(float delta) {
        boolean wanted = schoolPositionLoaded && !exploring && !arrivalTriggered && !"home".equals(goalPlace)
            && !inCutscene && !overlayOpen() && !day1ClockHeld();
        if (!wanted) {
            schoolArrowTimer = SCHOOL_ARROW_FIRST;   // starts counting again when the walk (re)starts
            return;
        }
        schoolArrowTimer -= delta;
        if (schoolArrowTimer < -SCHOOL_ARROW_SHOW) schoolArrowTimer = SCHOOL_ARROW_EVERY - SCHOOL_ARROW_SHOW;
        if (schoolArrowTimer > 0f) return;

        float w = Gdx.graphics.getWidth(), h = Gdx.graphics.getHeight();
        // school and Andrew on the screen (pixels)
        viewport.project(schoolArrowPoint.set(schoolArrivalArea.x + schoolArrivalArea.width / 2f,
            schoolArrivalArea.y + schoolArrivalArea.height / 2f, 0f));
        float sx = schoolArrowPoint.x, sy = schoolArrowPoint.y;
        if (sx > 0 && sx < w && sy > 0 && sy < h) return;   // the school is on screen: no need
        viewport.project(schoolArrowPoint.set(player.getCoreX(), player.getCoreY(), 0f));
        float px = schoolArrowPoint.x, py = schoolArrowPoint.y;
        float angle = MathUtils.atan2(sy - py, sx - px);
        float cos = MathUtils.cos(angle), sin = MathUtils.sin(angle);

        // fades in and out, and pulses out a little along its direction
        float shown = -schoolArrowTimer;
        float alpha = Math.min(1f, Math.min(shown / 0.3f, (SCHOOL_ARROW_SHOW - shown) / 0.5f));
        float r = SCHOOL_ARROW_RADIUS + 6f * MathUtils.sin(shown * 6f);
        float tipX = px + cos * (r + SCHOOL_ARROW_SIZE), tipY = py + sin * (r + SCHOOL_ARROW_SIZE);
        float baseX = px + cos * r, baseY = py + sin * r;
        float half = SCHOOL_ARROW_SIZE * 0.7f;
        float lx = baseX - sin * half, ly = baseY + cos * half;   // the two back corners
        float rx = baseX + sin * half, ry = baseY - cos * half;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shape.setProjectionMatrix(new com.badlogic.gdx.math.Matrix4().setToOrtho2D(0, 0, w, h));
        shape.begin(ShapeRenderer.ShapeType.Filled);
        // dark outline: the same triangle a bit bigger behind it
        float o = 3f;
        shape.setColor(0f, 0f, 0f, 0.8f * alpha);
        shape.triangle(tipX + cos * o, tipY + sin * o, lx - cos * o - sin * o, ly - sin * o + cos * o,
            rx - cos * o + sin * o, ry - sin * o - cos * o);
        shape.setColor(SCHOOL_ARROW_COLOR.r, SCHOOL_ARROW_COLOR.g, SCHOOL_ARROW_COLOR.b, alpha);
        shape.triangle(tipX, tipY, lx, ly, rx, ry);
        shape.end();

        // "SCHOOL" just beyond the arrow
        batch.getProjectionMatrix().setToOrtho2D(0, 0, w, h);
        batch.begin();
        float oldX = objectiveFont.getData().scaleX, oldY = objectiveFont.getData().scaleY;
        objectiveFont.getData().setScale(oldX * 0.8f, oldY * 0.8f);
        objectiveFont.setColor(SCHOOL_ARROW_COLOR.r, SCHOOL_ARROW_COLOR.g, SCHOOL_ARROW_COLOR.b, alpha);
        float lxText = px + cos * (r + SCHOOL_ARROW_SIZE + 34f), lyText = py + sin * (r + SCHOOL_ARROW_SIZE + 34f);
        objectiveFont.draw(batch, "SCHOOL", lxText - 60f, lyText + objectiveFont.getCapHeight() / 2f, 120f, Align.center, false);
        objectiveFont.getData().setScale(oldX, oldY);
        objectiveFont.setColor(Color.WHITE);
        batch.end();
    }

    // a picture of the map as drawn so far this frame, for behind the day's results panel
    private void snapshotForResults() {
        if (resultsSnapshot != null) resultsSnapshot.dispose();
        Pixmap picture = Pixmap.createFromFrameBuffer(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
        resultsSnapshot = new Texture(picture);
        picture.dispose();
        TextureRegion region = new TextureRegion(resultsSnapshot);
        region.flip(false, true);  // screen pictures come out upside down
        resultsScreen.setBackground(region);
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

        // right edge of the text: just left of the minimap and its frame
        float rightX = screenWidth - 20f;
        if (showMinimap) {
            rightX = screenWidth - MINIMAP_SIZE - MINIMAP_MARGIN - MINIMAP_FRAME - 10f;
        }
        float topY = screenHeight - 20f;

        batch.getProjectionMatrix().setToOrtho2D(0, 0, screenWidth, screenHeight);
        batch.begin();
        hintLayout.setText(clockFont, dayText);
        float clockW = hintLayout.width;
        hintLayout.setText(clockFont, timeText);
        hudRightEdge = rightX - Math.max(clockW, hintLayout.width);   // the tips stay left of this
        // Align.right makes the text end at rightX (width 0 = no wrapping box)
        clockFont.draw(batch, dayText, rightX, topY, 0, Align.right, false);
        clockFont.draw(batch, timeText, rightX, topY - 28f, 0, Align.right, false);

        // the deadline, small, right under the minimap (under the clock if the minimap is hidden), in the
        // objective font (VL Gothic Regular): "Class at 7:30 - 25 min left" (yellow when short, red when late).
        // Day 5 too (the goal is home, but the clock still counts down to class: for the feels).
        {
            String countdown;
            if (timeManager.isLate()) {
                objectiveFont.setColor(1f, 0.3f, 0.25f, 1f);
                countdown = "Late for class!";
            } else {
                int left = (int) Math.ceil(timeManager.getDeadline() - timeManager.getCurrentTime());
                if (left <= COUNTDOWN_RED) objectiveFont.setColor(1f, 0.3f, 0.25f, 1f);
                else if (left <= COUNTDOWN_YELLOW) objectiveFont.setColor(1f, 0.85f, 0.2f, 1f);
                countdown = left + " min left";
            }
            float oldX = objectiveFont.getData().scaleX, oldY = objectiveFont.getData().scaleY;
            objectiveFont.getData().setScale(oldX * COUNTDOWN_SCALE, oldY * COUNTDOWN_SCALE);
            float right = screenWidth - MINIMAP_MARGIN;
            float top = showMinimap ? screenHeight - MINIMAP_MARGIN - MINIMAP_SIZE - MINIMAP_FRAME - 8f : topY - 56f;
            objectiveFont.draw(batch, countdown, right, top, 0, Align.right, false);
            objectiveFont.getData().setScale(oldX, oldY);
            objectiveFont.setColor(Color.WHITE);
        }
        batch.end();
    }

    // "7:30" (when class starts)
    private String classTimeText() {
        int h = CLASS_START / 60 % 12 == 0 ? 12 : CLASS_START / 60 % 12;
        return h + ":" + String.format("%02d", CLASS_START % 60);
    }

    // a banner is on screen or lined up: "SCHOOL STARTS AT 7:30", "SOME ROADS ARE BLOCKED", "NO JEEPNEYS TODAY"...
    // Pop-up lines and tips wait for it, so nothing overlaps. (No banner pictures = the school one never shows.)
    private boolean bannerUp() {
        return (goalBannerTimer > 0f && !goalBannerFrames.isEmpty()) || jeepneyNotice.isShowing();
    }

    // the big "SCHOOL STARTS AT 7:30" banner in the middle of the screen, when a day's walk begins
    private void showGoalBanner() {
        if ("home".equals(goalPlace) || exploring) return;   // Day 5: the goal is not school
        goalBannerTimer = GOAL_BANNER_TIME;
    }

    // a day with no jeepneys at all (Day 4, strong winds): a banner in the same style, after the school one,
    // so the player knows to walk instead of heading for a stop
    private void showJeepneyNotice() {
        if (exploring || DaySettings.get(day).getJeepneys() != DaySettings.Jeepneys.NONE) return;
        float after = goalBannerTimer > 0f ? GOAL_BANNER_TIME : 0f;
        jeepneyNotice.show("NO JEEPNEYS TODAY", "STRONG WINDS. YOU HAVE TO WALK TO SCHOOL!", after);
    }

    // the day's hazard warning: a banner like the school one, after it (and after "NO JEEPNEYS TODAY" on Day 4)
    private void showDayWarning() {
        if (exploring) return;
        // waits for the school banner, unless the jeepney banner is already waiting for it (it lines up behind that)
        float after = goalBannerTimer > 0f && !jeepneyNotice.isShowing() ? GOAL_BANNER_TIME : 0f;
        switch (day) {
            case 2:
                jeepneyNotice.show("STAY OUT OF FLOOD WATER", "WALKING IN IT SLOWS YOU DOWN!",
                    "ui/icon_flood.png", false, after);
                break;
            case 3:
                jeepneyNotice.show("SOME ROADS ARE BLOCKED", "CHECK THE MAP AND FIND A NEW ROUTE!",
                    "ui/icon_debris.png", false, after);
                break;
            case 4:
                jeepneyNotice.show("FALLEN TREES & POWER LINES", "STAY AWAY FROM THEM. THEY CAN HURT YOU!",
                    "ui/icon_wire.png", false, after);
                break;
            default:
                break;
        }
    }

    // Day 1 and the radio store days: most players never find the Radio, so point them to it (enough money: buy
    // one, the stores are marked on the map; not enough: walk and save the fare for one)
    // (lines up after the banners already waiting). Not shown once they own a Radio.
    // RADIO_STORE_DAYS: mark the stores that sell a Radio, and add "Buy a Radio" (not if there's one at home)
    private void startRadioStores() {
        if (exploring || !isRadioStoreDay(day) || gameState.ownsRadio) return;
        gps.highlightStoresSelling(ItemCatalog.RADIO, "ui/item_radio.png");
        if (gps.hasHighlight()) objectives.addOptionalTask("radio", "Buy a Radio (see map)", "radio");
    }

    // a Radio was just bought: the stores aren't marked anymore and the objective is ticked off
    private void checkRadioBought() {
        if (!gps.hasHighlight() || !gameState.ownsRadio) return;
        gps.clearHighlight();
        objectives.event("radio");
    }

    private void showRadioTip() {
        if (exploring || gameState.ownsRadio || (day != 1 && !isRadioStoreDay(day))) return;
        float after = goalBannerTimer > 0f && !jeepneyNotice.isShowing() ? GOAL_BANNER_TIME : 0f;
        if (gps.hasHighlight() && gameState.money >= RADIO_PRICE) {   // marked on the map today, and affordable
            jeepneyNotice.show("TIP: BUY A RADIO (60)", "LOOK FOR THE RADIO ICON ON YOUR MAP!",
                "ui/item_radio.png", false, after);
            return;
        }
        jeepneyNotice.show("TIP: SAVE 60 FOR A RADIO", "WALK, SKIP THE FARE. RADIOS SHOW FLOODS!",
            "ui/item_radio.png", false, after);
    }

    // Day 1: once the move / run / map tips are done, warn about cars
    private void showCarWarning() {
        jeepneyNotice.show("WATCH OUT FOR CARS", "GETTING HIT SLOWS YOUR WALKING SPEED!",
            "vehicles/vehicles_all_directions/car_red_right.png", false, 0f);
    }

    // ui/time_reminder1.png, 2, 3...: full-screen (1280x720) pictures with the banner drawn where it should be.
    // Several = an animation (each GOAL_BANNER_FRAME_TIME); frames with nothing on them are skipped.
    private void loadGoalBannerFrames() {
        for (int n = 1; n <= 20; n++) {
            String path = "ui/time_reminder" + n + ".png";
            if (!Gdx.files.internal(path).exists()) break;
            Pixmap pixels = new Pixmap(Gdx.files.internal(path));
            boolean empty = true;
            for (int y = 0; y < pixels.getHeight() && empty; y += 2) {
                for (int x = 0; x < pixels.getWidth(); x += 2) {
                    if ((pixels.getPixel(x, y) & 0xff) > 16) { empty = false; break; }   // alpha: something is there
                }
            }
            if (!empty) {
                Texture t = new Texture(pixels);
                t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
                goalBannerFrames.add(t);
            } else {
                Gdx.app.log("Banner", path + " is empty, skipped");
            }
            pixels.dispose();
        }
    }

    // the goal banner: slides down a little and fades in, stays, then fades out
    private void drawGoalBanner(float delta) {
        if (goalBannerTimer <= 0f || goalBannerFrames.isEmpty()) return;
        goalBannerTimer -= delta;
        float shown = GOAL_BANNER_TIME - goalBannerTimer;
        float alpha = Math.min(1f, Math.min(shown / 0.3f, goalBannerTimer / 0.6f));   // fades in, then out at the end
        float slide = GOAL_BANNER_SLIDE * Math.max(0f, 1f - shown / 0.3f);             // comes down from a bit higher
        Texture frame = goalBannerFrames.get((int) (shown / GOAL_BANNER_FRAME_TIME) % goalBannerFrames.size());
        float w = Gdx.graphics.getWidth(), h = Gdx.graphics.getHeight();
        // the picture is 1280x720: fit it to the window (same as the other full-screen pictures)
        float scale = Math.min(w / frame.getWidth(), h / frame.getHeight());
        float fw = frame.getWidth() * scale, fh = frame.getHeight() * scale;
        batch.getProjectionMatrix().setToOrtho2D(0, 0, w, h);
        batch.begin();
        batch.setColor(1f, 1f, 1f, alpha);
        batch.draw(frame, (w - fw) / 2f, (h - fh) / 2f + slide * scale, fw, fh);
        batch.setColor(Color.WHITE);
        batch.end();
    }

    private void checkSchoolArrival() {
        if (arrivalTriggered || !schoolPositionLoaded) {
            return;
        }

        if (schoolArrivalArea.contains(player.getCoreX(), player.getCoreY())) {
            arrivalTriggered = true;
            takeResultsSnapshot = true;   // the school on the map: shown behind "DAY N COMPLETE"
            objectives.finish("school");
            sound.play(SoundEffect.ARRIVED);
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
    // Each uses its Name from Tiled (e.g. "Bayan Terminal"); left as "Jeepney Stop" or empty, it is named
    // after the closest other place, e.g. "Stop near Dali".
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
            // your own name from Tiled wins (anything other than the default "Jeepney Stop");
            // otherwise it is named after the closest place
            String own = d.getName() == null ? "" : d.getName().trim();
            String name;
            if (!own.isEmpty() && !own.equalsIgnoreCase("Jeepney Stop")) name = own;
            else name = closest == null ? "Jeepney Stop" : "Stop near " + closest.getName();
            String unique = name;
            for (int n = 2; !usedNames.add(unique); n++) unique = name + " " + n;   // two stops near the same place
            int index = jeepStops.size();
            jeepStops.add(new JeepneyStop(d.getId(), unique, d.getX(), d.getY()));
        }

        // E areas: rectangles with type "jeepney" on the Tiled "interactions" layer belong to the closest stop.
        // A stop without one gets the old square around its point (JEEP_STOP_AREA).
        boolean[] hasArea = new boolean[jeepStops.size()];
        for (Rectangle area : jeepAreasFromMap) {
            float cx = area.x + area.width / 2f, cy = area.y + area.height / 2f;
            int best = -1;
            float bestDist = Float.MAX_VALUE;
            for (int i = 0; i < jeepStops.size(); i++) {
                float dist = com.badlogic.gdx.math.Vector2.dst(cx, cy, jeepStops.get(i).getX(), jeepStops.get(i).getY());
                if (dist < bestDist) {
                    bestDist = dist;
                    best = i;
                }
            }
            if (best < 0) continue;
            hasArea[best] = true;
            mapInteractions.add(new MapInteraction(area, "jeepney", String.valueOf(best)));
        }
        for (int i = 0; i < jeepStops.size(); i++) {
            if (hasArea[i]) continue;
            JeepneyStop s = jeepStops.get(i);
            Rectangle area = new Rectangle(s.getX() - JEEP_STOP_AREA / 2f, s.getY() - JEEP_STOP_AREA / 2f, JEEP_STOP_AREA, JEEP_STOP_AREA);
            mapInteractions.add(new MapInteraction(area, "jeepney", String.valueOf(i)));
            Gdx.app.log("Jeepney", "'" + s.getName() + "' has no jeepney rectangle in Tiled: using a square around its point");
        }
        StringBuilder names = new StringBuilder();
        for (JeepneyStop s : jeepStops) names.append(s.getName()).append(" / ");
        Gdx.app.log("Jeepney", "Jeepney stops: " + jeepStops.size() + ": " + names);
    }

    // RIDE was picked: pay (already done by the panel), then the short ride screen
    private void startRide() {
        JeepneyStop to = jeepneyScreen.getRideTo();
        rideMessage = "";   // (flooded days: closed stops simply can't be picked, see DaySettings.OPEN_STOPS)
        rideTo = to;
        rideMinutes = jeepneyScreen.getRideMinutes();
        rideTimer = RIDE_SCREEN_TIME;
        rideScreenAge = 0f;
        gameState.jeepneyRides++;
        // Day 1: they're riding now, so stop checking "enough money for the fare?" (the fare was just paid,
        // and the check would otherwise fire right away and play "not enough money" after the ride)
        if (day1Step == Day1Step.RIDE) day1Step = Day1Step.TO_SCHOOL;
        if (day == 1) tutorial.markFollowed();   // made it onto the jeepney: the "follow the arrows" tip is done
    }

    // after the ride screen: the clock moved, you and Lily are at the stop
    private void finishRide() {
        timeManager.addMinutes(rideMinutes);
        player.teleport(rideTo.getX() - 16f, rideTo.getY() - 16f);   // the stop point is the middle of the body
        lily.placeNextTo(player.getX(), player.getY());
        gps.refresh(player.getCoreX(), player.getCoreY());
        talkEvent("jeepney");
        if (day1Step != Day1Step.OFF) day1ToSchool();
    }

    // ---- Day 1 guided tutorial ----
    // The clock waits at 6:00 while the player learns: the WASD, SHIFT, M tips come first (pop-up lines wait),
    // then walk to the store beside the jeepney stop, where Lily asks for a snack (E tip), use it (F tip).
    // Then the clock jumps ahead and starts ("Look at the time!"), and the objective is to ride the jeepney
    // from the stop beside the store to the stop near school.
    // The stop, the store and the school stop are picked from the map: the stop closest to the Day 1 spawn,
    // the store closest to that stop, and the stop closest to school.

    // picks the Day 1 stop (closest to x, y), the store beside it, the school and the stop near school.
    // false if the map has no stops or no school.
    private boolean pickDay1Places(float x, float y) {
        Destination school = null;
        for (Destination d : gps.getDestinations()) {
            if (d.getType().equals("school")) school = d;
        }
        // the Day 1 store is the 7/11 (DAY1_STORE); the stop is the one closest to it.
        // If the map has no such store: the stop closest to home, and the store closest to that stop.
        day1StorePlace = null;
        for (Destination d : gps.getDestinations()) {
            if (d.getType().equals("store") && d.getName().toLowerCase().contains(DAY1_STORE)) day1StorePlace = d;
        }
        if (day1StorePlace != null) {
            day1StopPlace = closestDestination("jeepney", day1StorePlace.getX(), day1StorePlace.getY());
        } else {
            day1StopPlace = closestDestination("jeepney", x, y);
            if (day1StopPlace != null) day1StorePlace = closestDestination("store", day1StopPlace.getX(), day1StopPlace.getY());
        }
        if (day1StopPlace == null || school == null) return false;
        Destination schoolStop = closestDestination("jeepney", school.getX(), school.getY());
        day1SchoolPlace = school;
        day1RideTo = null;
        for (JeepneyStop s : jeepStops) {
            if (s.getX() == schoolStop.getX() && s.getY() == schoolStop.getY()) day1RideTo = s;
        }
        return true;
    }

    // game minutes to school from (px, py): {walking all the way, walking to the Day 1 stop + riding + walking}
    // (ride = MAX_VALUE if there is no ride)
    private float[] day1Minutes(float px, float py) {
        float perSecond = timeMultiplier / 60f;   // game minutes per real second of walking
        float walk = pathLength(px, py, day1SchoolPlace.getX(), day1SchoolPlace.getY()) / WALK_SPEED * perSecond;
        float ride = Float.MAX_VALUE;
        JeepneyStop from = null;
        for (JeepneyStop s : jeepStops) {
            if (s.getX() == day1StopPlace.getX() && s.getY() == day1StopPlace.getY()) from = s;
        }
        if (from != null && day1RideTo != null && from != day1RideTo) {
            ride = pathLength(px, py, from.getX(), from.getY()) / WALK_SPEED * perSecond
                + JeepneyScreen.rideMinutes(from.distanceTo(day1RideTo), DaySettings.get(1).getJeepneys())
                + pathLength(day1RideTo.getX(), day1RideTo.getY(), day1SchoolPlace.getX(), day1SchoolPlace.getY()) / WALK_SPEED * perSecond;
        }
        return new float[]{walk, ride};
    }

    // at start-up: writes the Day 1 route times to the log, to check that riding really saves time
    private void logDay1Timing() {
        float[] spawn = spawnFor(1);
        if (!pickDay1Places(spawn[0] + 16f, spawn[1] + 16f)) return;
        float[] fromStop = day1Minutes(day1StopPlace.getX(), day1StopPlace.getY());
        Gdx.app.log("Day1", String.format("stop at %.0f,%.0f  store %s  ride to %s",
            day1StopPlace.getX(), day1StopPlace.getY(),
            day1StorePlace == null ? "none" : day1StorePlace.getName(),
            day1RideTo == null ? "none" : day1RideTo.getName()));
        Gdx.app.log("Day1", String.format("from the stop: walking %.1f min, riding %.1f min",
            fromStop[0], fromStop[1] == Float.MAX_VALUE ? -1f : fromStop[1]));
    }

    private void startDay1Tutorial() {
        if (!pickDay1Places(player.getCoreX(), player.getCoreY())) {   // map without stops: just the normal tips
            tutorial.start(player, false);
            return;
        }

        day1Step = Day1Step.TO_STOP;
        // first stop: the store beside the jeepney stop (Lily's snack), then the jeepney
        objective = day1StorePlace != null ? "Go to the store to buy a snack" : "Walk to the jeepney stop";
        trackOnly(day1StorePlace != null ? day1StorePlace : day1StopPlace);
        day1FollowStart = -1f;
        day1ShopOpened = false;
        day1ShopWasOpen = false;
        day1BoughtEarly = false;
        day1JeepTipShown = false;
        talkPlayed.add("day1_map_store");   // "Kuya, can we stop there?" never on Day 1: the snack lines are used instead
        tutorial.start(player, day1StorePlace != null);   // with a store: "Follow the arrows on the map to the store"
    }

    // Day 1: the move / run / map tips are still showing. Pop-up lines wait until they are done.
    private boolean day1TipsFirst() {
        return day == 1 && day1Step == Day1Step.TO_STOP && !tutorial.basicsDone();
    }

    // every frame of Day 1 gameplay: moves the tutorial on when the player has done each part
    private void updateDay1(boolean boughtJustNow) {
        day1CutTalkAtShop();
        switch (day1Step) {
            case TO_STOP:
                // already went into the store (E) before the tutorial got there / already bought something
                if (shopScreen.isOpen()) day1ShopOpened = true;
                if (boughtJustNow) day1BoughtEarly = true;
                // "Follow the arrows...": done once the player got DAY1_FOLLOW_DISTANCE closer to the store (or is there)
                if (day1StorePlace != null) checkDay1Follow(day1StorePlace);
                if (day1ShopOpened) tutorial.markFollowed();   // they found the store already
                // the tips are done: now the opening lines ("Do we really have to take this road?")
                if (tutorial.basicsDone() && day1StartTalkWaiting) {
                    day1StartTalkWaiting = false;
                    talkEvent("start");
                }
                if (tutorial.basicsDone() && !day1CarWarned) {   // and the car warning banner
                    day1CarWarned = true;
                    showCarWarning();
                }
                // at the store (or the stop, if there is no store), and the tips are done: Lily wants a snack
                Destination firstPlace = day1StorePlace != null ? day1StorePlace : day1StopPlace;
                boolean atStore = near(firstPlace, DAY1_NEAR) || (day1StorePlace != null && day1ShopOpened);
                if (tutorial.basicsDone() && atStore) {
                    day1Step = Day1Step.SNACK;
                    talkPlayed.add("day1_map_store");   // the snack lines replace the usual store lines today
                    // "Kuya, there's a store right there!" only if they haven't gone in yet
                    if (day1ShopOpened) talkPlayed.add("day1_map_snack");
                    else talkEvent("snack");
                    if (day1StorePlace != null && day1BoughtEarly) {
                        day1Step = Day1Step.USE_IT;     // already bought something: straight to "use it"
                        objective = "Use your snack";
                        trackOnly(day1StorePlace);
                        tutorial.showUse();
                    } else if (day1StorePlace != null) {
                        objective = "Buy a snack at the store";
                        trackOnly(day1StorePlace);
                        tutorial.showShop();
                    } else {
                        startDay1Clock();
                    }
                }
                break;
            case SNACK:
                if (boughtJustNow) {                       // bought something: now use it
                    day1Step = Day1Step.USE_IT;
                    objective = "Use your snack";
                    tutorial.showUse();
                } else if (!tutorial.isShowing() && !overlayOpen()) {
                    // left without buying: the tip comes back, buy something first
                    // (unless buying is impossible: bag full or no money, then don't get stuck here)
                    if (gameState.bag.size() >= GameState.BAG_SIZE || gameState.money <= 0) startDay1Clock();
                    else tutorial.showShop();
                }
                break;
            case USE_IT:
                if (itemUsedThisFrame) {                   // only goes on once an item was really used ([F])
                    objectives.event("used");
                    startDay1Clock();
                }
                break;
            case RIDE:
                checkDay1Follow(day1StopPlace);   // "Follow the arrows to the jeepney stop"
                // standing in a stop's E area: "Press [E] at the jeepney stop to ride" (once)
                if (!day1JeepTipShown && currentInteraction != null && currentInteraction.type.equalsIgnoreCase("jeepney")) {
                    day1JeepTipShown = true;
                    tutorial.markFollowed();   // they found the stop
                    tutorial.showJeep();
                }
                // (no money for the fare: checked when the stop is opened with E, see day1CheckFare)
                break;
            case TO_SCHOOL:
                checkDay1Follow(day1SchoolPlace);   // "Follow the arrows to school on foot" (after no fare)
                break;
            default:
                break;
        }
    }

    // Day 1: the moment the player opens a shop, Lily's pop-up lines stop (the ones playing and the ones waiting),
    // so nothing old plays after the shop is closed and the next tip comes up straight away.
    // The lines that hadn't had their turn yet (the opening lines, "there's a store right there!") are dropped
    // for today, and so is "See? That wasn't so hard." after buying.
    private void day1CutTalkAtShop() {
        boolean open = shopScreen.isOpen();
        boolean justOpened = open && !day1ShopWasOpen;
        day1ShopWasOpen = open;
        if (!justOpened) return;
        mapTalk.clear();
        day1StartTalkWaiting = false;
        talkPlayed.add("day1_map_start");
        talkPlayed.add("day1_map_snack");
        talkPlayed.add("day1_map_buy");
    }

    // a "Follow the arrows..." tip is up: done once the player got DAY1_FOLLOW_DISTANCE closer to target (or is there)
    private void checkDay1Follow(Destination target) {
        if (target == null || !tutorial.isFollowTip()) {
            day1FollowStart = -1f;   // measured again from where the next follow tip comes up
            return;
        }
        float d = com.badlogic.gdx.math.Vector2.dst(player.getCoreX(), player.getCoreY(), target.getX(), target.getY());
        if (day1FollowStart < 0f) day1FollowStart = d;
        if (day1FollowStart - d >= DAY1_FOLLOW_DISTANCE || near(target, DAY1_NEAR)) tutorial.markFollowed();
    }

    // enough money for at least one ride from the Day 1 stop (the cheapest fare to any other stop)?
    // Day 1: the player opened a jeepney stop (E). Not enough money for any ride from it (spent it at the store):
    // Andrew says so, the plan changes to walking, and a tip shows the way
    private void day1CheckFare(JeepneyStop from) {
        if (day != 1 || day1Step != Day1Step.RIDE || canPayFareFrom(from)) return;
        tutorial.markFollowed();             // the "to the jeepney stop" tip is done: they're here
        talkEvent("nofare");                 // plays once the stop panel is closed
        day1Step = Day1Step.TO_SCHOOL;
        objective = "Walk to school on foot";
        if (day1SchoolPlace != null) trackOnly(day1SchoolPlace);
        day1FollowStart = -1f;
        tutorial.showFollowSchool();         // "Follow the arrows to school on foot"
    }

    // enough money for at least one ride from this stop (the cheapest fare to any other stop)?
    private boolean canPayFareFrom(JeepneyStop from) {
        if (from == null) return true;
        int cheapest = Integer.MAX_VALUE;
        for (JeepneyStop s : jeepStops) {
            if (s != from) cheapest = Math.min(cheapest, JeepneyScreen.fare(from.distanceTo(s)));
        }
        return cheapest == Integer.MAX_VALUE || gameState.money >= cheapest;
    }

    // the clock is held at 6:00 until the player has learned the basics
    // ...and after that, until the pop-up lines ("Look at the time!") have finished
    private boolean day1ClockHeld() {
        return day1Step == Day1Step.TO_STOP || day1Step == Day1Step.SNACK || day1Step == Day1Step.USE_IT
            || day1ClockWaitingForTalk;
    }

    // the tutorial is over: the "Look at the time!" lines play, then (day1ClockAfterTalk) the clock starts
    private void startDay1Clock() {
        day1Step = Day1Step.RIDE;
        objectives.skipBefore("ride");   // snack not bought / not used: greyed out, the ride is next
        talkEvent("clock");
        objective = "Ride the jeepney: press [E] at the stop";
        trackOnly(day1StopPlace);
        day1ClockWaitingForTalk = true;
        day1ClockAfterTalk();            // no lines playing: starts right away
    }

    // every frame while waiting: once nobody is talking, the clock starts running
    private void day1ClockAfterTalk() {
        if (!day1ClockWaitingForTalk || mapTalk.isTalking()) return;
        day1ClockWaitingForTalk = false;
        showGoalBanner();   // the clock starts now: "SCHOOL STARTS AT 7:30"
        showRadioTip();     // then: walk and save up for a Radio
        // Day 1 is gentle: the clock simply starts running from 6:00 (no jump ahead), so there is plenty of time.
        // The route times still go to the log, to see how much time is spare.
        float[] minutes = day1Minutes(player.getCoreX(), player.getCoreY());
        Gdx.app.log("Day1", String.format("walk %.1f min, ride %.1f min -> the clock starts at 6:00 with %.1f min left",
            minutes[0], minutes[1] == Float.MAX_VALUE ? -1f : minutes[1], timeManager.getDeadline() - timeManager.getCurrentTime()));

        reminderText = "The clock is running!";
        reminderLate = false;
        reminderTimer = REMINDER_TIME;
        if (day1Step == Day1Step.RIDE) tutorial.showFollowStop();   // "Follow the arrows to the jeepney stop"
        sound.play(SoundEffect.TIME_LEFT);
    }

    // got off the jeepney: last part, walk to school
    private void day1ToSchool() {
        day1Step = Day1Step.TO_SCHOOL;
        objective = "Get to school before class starts";
        if (day1SchoolPlace != null) trackOnly(day1SchoolPlace);
        day1FollowStart = -1f;
        if (day1SchoolPlace != null) tutorial.showFollowAfterRide();   // "Follow the arrows to school"
    }

    // track the school on the GPS (Days 2 and on start with this; click it on the map to turn it off)
    private void trackSchool() {
        for (Destination d : gps.getDestinations()) {
            if (d.getType().equals("school")) {
                trackOnly(d);
                return;
            }
        }
    }

    private void trackOnly(Destination d) {
        gps.clear();
        gps.toggle(d, player.getCoreX(), player.getCoreY());
    }

    private boolean near(Destination d, float distance) {
        return d != null && com.badlogic.gdx.math.Vector2.dst(player.getCoreX(), player.getCoreY(), d.getX(), d.getY()) < distance;
    }

    private Destination closestDestination(String type, float x, float y) {
        Destination best = null;
        float bestDist = Float.MAX_VALUE;
        for (Destination d : gps.getDestinations()) {
            if (!d.getType().equals(type)) continue;
            float dist = com.badlogic.gdx.math.Vector2.dst(x, y, d.getX(), d.getY());
            if (dist < bestDist) {
                bestDist = dist;
                best = d;
            }
        }
        return best;
    }

    // length of the walking route between two points (game units); straight line if there is no route
    private float pathLength(float fromX, float fromY, float toX, float toY) {
        java.util.List<com.badlogic.gdx.math.Vector2> path = baseGrid.findPath(fromX, fromY, toX, toY);
        if (path.isEmpty()) return com.badlogic.gdx.math.Vector2.dst(fromX, fromY, toX, toY);
        float length = com.badlogic.gdx.math.Vector2.dst(fromX, fromY, path.get(0).x, path.get(0).y);
        for (int i = 1; i < path.size(); i++) length += path.get(i - 1).dst(path.get(i));
        return length;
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

    // picking/using slots, and the items that work by themselves (umbrella, raincoat)
    private void updateItems(float delta) {
        if (eatTimer > 0f) eatTimer -= delta;   // eating picture shows until this runs out
        int use = inventory.handleInput(frameScroll, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        if (use >= 0) {
            useItem(use);
            itemUsedThisFrame = true;
        }

        // soaked: rain without a raincoat, or with only an umbrella in the wind (it flips inside out)
        boolean raining = weather.getRain() > 0f;
        boolean raincoat = raincoatOn();   // only helps while worn (F on it)
        boolean umbrellaWorks = umbrellaOn() && !weather.isWindy();   // only while open (F on it), and not in wind
        player.setSoaked(raining && !raincoat && !umbrellaWorks);
        if (raining && raincoat) gameState.itemsHelped.add(ItemCatalog.RAINCOAT);
        else if (raining && umbrellaWorks) gameState.itemsHelped.add(ItemCatalog.UMBRELLA);
        if (raining && weather.isWindy() && umbrellaOn() && !raincoat) talkEvent("umbrella");

        if (flashlightOn() && weather.getDarkness() > 0.2f) gameState.itemsHelped.add(ItemCatalog.FLASHLIGHT);

        updateGpsGrid();   // only does something right after the Radio was used
    }

    // is a Flashlight in the bag switched on?
    private boolean flashlightOn() {
        return itemOn(ItemCatalog.FLASHLIGHT);
    }

    // is Andrew wearing a Raincoat from the bag?
    private boolean raincoatOn() {
        return itemOn(ItemCatalog.RAINCOAT);
    }

    // is Andrew holding an open Umbrella from the bag?
    private boolean umbrellaOn() {
        return itemOn(ItemCatalog.UMBRELLA);
    }

    private boolean itemOn(String name) {
        for (Item item : gameState.bag) {
            if (item.name.equals(name) && item.on) return true;
        }
        return false;
    }

    // opens the full map (M), centred on the player
    private void openFullMap() {
        showFullMap = true;
        objectives.event("map");   // Day 3: "Check the map [M]"
        mapCamera.position.set(player.getCoreX(), player.getCoreY(), 0);
        mapCamera.zoom = 3f;
        mapCamera.update();
    }

    // Umbrella and Raincoat: only one is on at a time. Turning one on takes the other off.
    // Turning it off again leaves both off (the normal sprite): the other one does NOT come back by itself.
    private void swapRainGear(Item item, String otherName) {
        item.on = !item.on;
        if (item.on) {
            for (Item i : gameState.bag) if (i.name.equals(otherName)) i.on = false;
        }
    }

    // stamina an item really gives back: its amount, or less if the bar fills up first
    private static int gained(float missing, float amount) {
        return Math.round(Math.min(missing, amount));
    }

    // F (or the slot number again) on a slot
    private void useItem(int slot) {
        if (slot >= gameState.bag.size()) {
            inventory.showMessage("This slot is empty.", Color.WHITE);
            return;
        }
        Item item = gameState.bag.get(slot);
        objectives.event(ObjectiveList.useEvent(item.name));   // ticks off "Put on your Raincoat [F]" etc.
        // stamina actually missing, so the pop-up shows what you really get back
        float missing = player.getMaxStamina() - player.getStamina();
        // at full stamina Water and Snack stay in the bag (like First Aid when not hurt),
        // except the Day 1 "Use your snack" step, which waits for the snack to be used
        boolean fullStamina = missing < 1f && day1Step != Day1Step.USE_IT;
        switch (item.name) {
            case ItemCatalog.WATER:
                if (fullStamina) {
                    inventory.showMessage("You're not tired. Keep it for later.", Color.WHITE);
                    break;
                }
                player.addStamina(WATER_STAMINA);
                gameState.bag.remove(slot);
                gameState.itemsHelped.add(item.name);
                sound.play(SoundEffect.USED_ITEM);
                floatText("+" + gained(missing, WATER_STAMINA) + " stamina", ITEM_GOOD);
                break;
            case ItemCatalog.SNACK:
                if (fullStamina) {
                    inventory.showMessage("You're not tired. Keep it for later.", Color.WHITE);
                    break;
                }
                player.addStamina(SNACK_STAMINA);
                player.freeze(SNACK_EAT_TIME);
                eatTimer = SNACK_EAT_TIME;   // shows the eating picture meanwhile
                gameState.bag.remove(slot);
                gameState.itemsHelped.add(item.name);
                sound.play(SoundEffect.USED_ITEM);
                inventory.showMessage("Eating...", ITEM_GOOD);   // (the "+60 stamina" floats above Andrew)
                floatText("+" + gained(missing, SNACK_STAMINA) + " stamina", ITEM_GOOD);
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
                break;
            case ItemCatalog.FLASHLIGHT:
                item.on = !item.on;
                sound.play(SoundEffect.FLASHLIGHT);
                inventory.showMessage(item.on ? "Flashlight on" : "Flashlight off", Color.WHITE);
                break;
            case ItemCatalog.UMBRELLA: {
                swapRainGear(item, ItemCatalog.RAINCOAT);
                sound.play(SoundEffect.USED_ITEM);
                inventory.showMessage(item.on ? (weather.isWindy() ? "Umbrella open... the wind is too strong!" : "Umbrella open")
                    : "Umbrella closed", item.on && weather.isWindy() ? ITEM_BAD : Color.WHITE);
                break;
            }
            case ItemCatalog.RAINCOAT: {
                swapRainGear(item, ItemCatalog.UMBRELLA);
                sound.play(SoundEffect.USED_ITEM);
                inventory.showMessage(item.on ? "Raincoat on" : "Raincoat off", Color.WHITE);
                break;
            }
            case ItemCatalog.RADIO:
                // weather news: every flood and blocked road shows on the map for the rest of the day,
                // and the GPS goes around the floods too. The Radio stays in the bag (using it again repeats the news).
                radioHeard = true;
                sound.play(SoundEffect.USED_ITEM);
                if (hazards.hasDangerToday()) {
                    gameState.itemsHelped.add(item.name);
                    inventory.showMessage("Radio: floods and blocked roads are on your map!", ITEM_GOOD);
                } else {
                    inventory.showMessage("Radio: no floods or blocked roads reported today.", Color.WHITE);
                }
                updateGpsGrid();
                openFullMap();
                break;
            default:
                inventory.showMessage(item.name + " works by itself while it's in your bag.", Color.WHITE);
        }
    }

    // today's GPS grid: around fallen branches always, and around floods too once the Radio was used.
    // Rebuilt only when that changes (it takes a moment).
    private void updateGpsGrid() {
        boolean radio = radioHeard;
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
        // rain: quieter on Days 2-4 (Day 4 is about the wind), full on the Day 5 storm.
        // wind: louder on Day 4, the windy day
        if (weather.getRain() > 0f) sound.requestLoop(LoopSound.RAIN, day >= 2 && day <= 4 ? RAIN_QUIET : 1f);
        if (weather.isWindy()) sound.requestLoop(LoopSound.WIND, day == 4 ? WIND_LOUD : 1f);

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
        player.setWalkRegen(!inFlood);   // no getting stamina back while wading
        if (inFlood) {
            player.drainStamina(FLOOD_STAMINA_DRAIN * delta);
            if (!wasInFlood) {
                gameState.addRisk(clockText(), "Walked into floodwater");
                talkEvent("flood");
            }
        }
        wasInFlood = inFlood;

        if (hazards.blockerNear(player.getCoreX(), player.getCoreY(), BLOCKER_WARN_DISTANCE)) talkEvent("blocked");

        // touching the fallen branch (it has a wire on it): Hurt, a small push away from it, some stamina.
        // Uses the body box (the one the branch wall stops), so it works from every side.
        Rectangle body = player.getBodyBounds();
        com.badlogic.gdx.math.Vector2 branch = hazards.branchTouching(body, BRANCH_TOUCH_MARGIN);
        if (branch != null && !player.isInvulnerable()) {
            float cx = body.x + body.width / 2f, cy = body.y + body.height / 2f;
            player.branchHit(cx - branch.x, cy - branch.y);   // pushed away from the closest part of the branch
            player.setHurt(true);
            sound.play(SoundEffect.HIT_BY_CAR);
            shakeTimer = SHAKE_TIME * 0.5f;
            inventory.showMessage("That wire stung! Use First Aid to heal.", ITEM_BAD);
            gameState.addRisk(clockText(), "Touched the fallen branch and wire");
            talkEvent("branch");
        }
    }

    // rainy days: a grey-blue layer over the world (darker = worse weather) and falling rain
    private void drawWeather(float delta) {
        if (weather.getDarkness() <= 0f && weather.getRain() <= 0f) return;
        float w = Gdx.graphics.getWidth(), h = Gdx.graphics.getHeight();
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shape.setProjectionMatrix(new com.badlogic.gdx.math.Matrix4().setToOrtho2D(0, 0, w, h));
        if (weather.getDarkness() > 0f) {
            float dark = weather.getDarkness();
            if (flashlightOn()) {
                // flashlight ON: normal colours around the player, the usual weather tint everywhere else
                drawFlashlight(dark, DARK_R, DARK_G, DARK_B, w, h);
            } else {
                // flashlight OFF (or none packed): you still see around yourself, but further out
                // it goes thick black, so the edges of the screen are hard to make out
                float outside = Math.min(NO_LIGHT_MAX, dark * NO_LIGHT_MULT);
                drawFlashlight(outside, 0f, 0f, 0f, w, h);
            }
        }
        if (weather.getRain() > 0f) {
            if (!showFullMap && !overlayOpen()) weatherRain.update(delta);
            shape.begin(ShapeRenderer.ShapeType.Line);
            weatherRain.draw(shape, weather.getRain());
            shape.end();
        }
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    // a dark layer (colour r0,g0,b0, see-through amount dark) with a soft clear circle around the player:
    // the circle picture over the player,
    // and plain dark rectangles over the rest of the screen
    private void drawFlashlight(float dark, float r0, float g0, float b0, float w, float h) {
        // the player's middle and the light's size in screen pixels
        flashlightPos.set(player.getCoreX() + FLASHLIGHT_RADIUS, player.getCoreY(), 0);
        viewport.project(flashlightPos);
        float edgeX = flashlightPos.x;
        flashlightPos.set(player.getCoreX(), player.getCoreY(), 0);
        viewport.project(flashlightPos);
        float cx = flashlightPos.x, cy = flashlightPos.y;
        float r = Math.abs(edgeX - cx);
        float left = cx - r, right = cx + r, bottom = cy - r, top = cy + r;

        com.badlogic.gdx.math.Matrix4 oldProjection = batch.getProjectionMatrix().cpy();
        batch.getProjectionMatrix().setToOrtho2D(0, 0, w, h);
        batch.begin();
        batch.setColor(r0, g0, b0, dark);
        batch.draw(flashlightGlow, left, bottom, r * 2f, r * 2f);
        batch.setColor(Color.WHITE);
        batch.end();
        batch.setProjectionMatrix(oldProjection);

        Gdx.gl.glEnable(GL20.GL_BLEND);   // batch.end() turned blending off
        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(r0, g0, b0, dark);
        shape.rect(0, top, w, Math.max(0f, h - top));            // above the circle
        shape.rect(0, 0, w, Math.max(0f, bottom));               // below
        shape.rect(0, bottom, Math.max(0f, left), r * 2f);       // left
        shape.rect(right, bottom, Math.max(0f, w - right), r * 2f); // right
        shape.end();
    }

    // white picture whose see-through amount makes the flashlight circle:
    // fully clear in the middle, fading to solid at the edge (tinted dark when drawn)
    private Texture makeFlashlightGlow() {
        int size = 256;
        Pixmap pix = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        pix.setBlending(Pixmap.Blending.None);
        float half = size / 2f;
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                float d = (float) Math.sqrt((x + 0.5f - half) * (x + 0.5f - half) + (y + 0.5f - half) * (y + 0.5f - half)) / half;
                float t = MathUtils.clamp((d - FLASHLIGHT_SOFT_START) / (1f - FLASHLIGHT_SOFT_START), 0f, 1f);
                float alpha = t * t * (3f - 2f * t);   // smooth fade
                pix.drawPixel(x, y, Color.rgba8888(1f, 1f, 1f, alpha));
            }
        }
        Texture t = new Texture(pix);
        t.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pix.dispose();
        return t;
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
        inventory.showMessage("Use First Aid to heal.", ITEM_BAD);   // ("Hurt! Speed -30%" floats above Andrew)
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
        float distance = com.badlogic.gdx.math.Vector2.dst(player.getX(), player.getY(), homeX, homeY - HOME_TRIGGER_DOWN);
        if (distance > GOAL_LEAVE_DISTANCE) goalArmed = true;
        if (goalArmed && distance < GOAL_REACH_DISTANCE) {
            homeScenePending = goalScene;
            goalPlace = null;
            wentHome = true;           // for the end summary: turned back home
            objectives.finish("home");
            arrivalTriggered = true;   // stop walking, same as arriving at school
            takeResultsSnapshot = true;   // home on the map: shown behind the summary
            recordArrival(false);      // going home safely is never "late"
            // back at the door: "dayN_map_home" pop-up lines first (if written), then the cutscene
            mapTalk.clear();
            talkEvent("home");
        }
    }

    // the home pop-up lines are done: walk into the house, then the "goal: home" cutscene
    private void updateGoingHome(float delta) {
        if (homeScenePending == null) return;
        if (!enteringHouse) {
            if (mapTalk.isTalking()) return;   // the lines first
            enteringHouse = true;
            andrewInside = false;
            lilyInside = false;
            enterTimer = 0f;
            insideTimer = 0f;
        }
        enterTimer += delta;
        float doorY = homeY + HOUSE_DOOR_UP;

        // Andrew: line up with the door, then walk up through it (and on a bit, so Lily's trail leads inside)
        float step = HOUSE_WALK_SPEED * delta;
        float px = player.getX(), py = player.getY();
        enterDx = 0;
        enterDy = 0;
        if (Math.abs(px - homeX) > 2f) {
            enterDx = px < homeX ? 1 : -1;
            px += enterDx * Math.min(step, Math.abs(px - homeX));
        } else if (py < doorY + 80f) {
            px = homeX;
            enterDy = 1;
            py += step;
        }
        player.teleport(px, py);
        lily.update(delta, px, py);   // she follows his footsteps in
        if (py >= doorY) andrewInside = true;
        if (lily.getY() >= doorY) lilyInside = true;

        // Andrew is at the door (or it's taking too long): both keep walking in while they fade away and the
        // screen fades to black; then the cutscene fades in from black
        if (andrewInside || enterTimer > HOUSE_MAX_TIME) {
            insideTimer += delta;
            if (insideTimer >= HOUSE_FADE_TIME) {
                String scene = homeScenePending;
                homeScenePending = null;
                enteringHouse = false;
                playStory(scene, StoryStep.SCHOOL);
            }
        }
    }

    // Day 5, walking into the house: 0 = not fading yet ... 1 = gone (characters invisible, screen black)
    private float houseFade() {
        if (!enteringHouse || !(andrewInside || enterTimer > HOUSE_MAX_TIME)) return 0f;
        return Math.min(1f, insideTimer / HOUSE_FADE_TIME);
    }

    // ---- story flow ----

    // a fresh game from Day 1 (title NEW GAME, or NEW GAME in the pause menu)
    private void newGame() {
        exploring = false;
        java.util.Arrays.fill(statusExplained, false);   // a new game explains the status icons again
        gameState.newGame();                              // the all-days totals for the end screen
        if (shopScreen.isOpen()) shopScreen.close();
        jeepneyScreen.hide();
        rideTimer = 0f;
        if (dialogueManager.isActive()) dialogueManager.closeDialogue();
        onAdvisory = false;
        onGoBag = false;
        inCutscene = false;
        onResults = false;
        gameState.isFemale = false;   // the player is always Andrew: the boy marker on the minimap and the map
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
        gameState.bag.clear();   // every morning starts with an empty bag: pack for today's weather on the go-bag screen

        // today's weather and storm hazards
        weather = settings.getWeather();
        player.setWalkRecovery(weather.getWalkRegen());   // worse weather: walking gets less stamina back
        traffic.setWetRoads(weather.isSlippery());
        hazards.setDay(newDay);
        todaySolids.clear();
        todaySolids.addAll(solids);
        todaySolids.addAll(hazards.getTodayWalls());          // fallen branches can't be walked through
        radioHeard = false;                                   // a new day needs new weather news
        gps.clearHighlight();                                 // yesterday's marked stores
        resultsScreen.setBackground(null);                    // no picture from yesterday behind today's results
        hadRadio = !radioHeard;                               // forces updateGpsGrid() to run
        updateGpsGrid();
        wasInFlood = false;

        float[] spawn = spawnFor(newDay);
        player.resetForNewDay(spawn[0], spawn[1]);
        lily.placeNextTo(spawn[0], spawn[1]);
        int dayOffset = (newDay - 1) * 1440;   // TimeManager counts minutes from Day 1
        timeManager = new TimeManager(dayOffset + settings.getStartMinute(), dayOffset + CLASS_START, timeMultiplier);
        lastLoggedMinute = -1;

        arrivalTriggered = false;
        goalBannerTimer = 0f;
        jeepneyNotice.hide();
        day1StartTalkWaiting = false;
        day1CarWarned = false;
        mapTipAgainShown = false;
        wentHome = false;
        slowedByWater = false;
        showFullMap = false;
        objective = "";
        objectives.clear();   // filled when gameplay starts (afterStory LEAVE)
        talkPlayed.clear();
        gps.clear();
        remindersShown.clear();
        day1Step = Day1Step.OFF;   // the guided tutorial starts again only on Day 1 (when gameplay begins)
        day1ClockWaitingForTalk = false;
        resetFloatTexts();   // no "Dry again!" etc. just because a new day started
        tutorial.stop();
        reminderTimer = 0f;
        goalPlace = null;
        goalScene = null;
        goalArmed = false;
        homeScenePending = null;
        enteringHouse = false;
        andrewInside = false;
        lilyInside = false;
        advisoryScreen.setDay(newDay);

        // the "Day N" loading screen first; render() starts the morning cutscene when it is over
        loadLoadingPicture(newDay);
        loadingTimer = LOADING_TIME;
    }

    // ---- "Day N" loading screen ----

    // ui/loading_screen_dayN.png, cut into its frames (null if that day has no picture yet)
    private void loadLoadingPicture(int forDay) {
        if (loadingTexture != null) loadingTexture.dispose();
        loadingTexture = null;
        loadingFrames = null;
        String path = "ui/loading_screen_day" + forDay + ".png";
        if (!Gdx.files.internal(path).exists()) {
            Gdx.app.log("Loading", "no " + path + " yet, showing plain text instead");
            return;
        }
        loadingTexture = new Texture(path);
        loadingTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        int frameW = loadingTexture.getWidth() / LOADING_FRAMES;
        loadingFrames = new TextureRegion[LOADING_FRAMES];
        for (int i = 0; i < LOADING_FRAMES; i++) {
            loadingFrames[i] = new TextureRegion(loadingTexture, i * frameW, 0, frameW, loadingTexture.getHeight());
        }
    }

    private void drawLoadingScreen() {
        float w = Gdx.graphics.getWidth(), h = Gdx.graphics.getHeight();
        ScreenUtils.clear(0f, 0f, 0f, 1f);
        batch.getProjectionMatrix().setToOrtho2D(0, 0, w, h);

        // fades in from black at the start and out to black at the end
        float shown = LOADING_TIME - loadingTimer;
        float alpha = MathUtils.clamp(Math.min(shown, loadingTimer) / LOADING_FADE, 0f, 1f);

        batch.begin();
        if (loadingFrames != null) {
            TextureRegion frame = loadingFrames[(int) (shown / LOADING_FRAME_TIME) % LOADING_FRAMES];
            // fill the whole window without stretching (cuts a little off the top and bottom on wide windows)
            float scale = Math.max(w / frame.getRegionWidth(), h / frame.getRegionHeight());
            float fw = frame.getRegionWidth() * scale, fh = frame.getRegionHeight() * scale;
            batch.setColor(1f, 1f, 1f, alpha);
            batch.draw(frame, (w - fw) / 2f, (h - fh) / 2f, fw, fh);
            batch.setColor(Color.WHITE);
        } else {
            // no picture for this day yet: plain "DAY N"
            objectiveFont.setColor(1f, 1f, 1f, alpha);
            objectiveFont.draw(batch, "DAY " + day, 0, h / 2f + 10f, w, Align.center, false);
            objectiveFont.setColor(Color.WHITE);
        }
        batch.end();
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
            if (scene.equals("day1_morning")) cutscene.showContinueHint();   // the very first lines of the game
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
                advisoryScreen.open();
                break;
            case LEAVE:                                               // play!
                // the flashlight always starts the day switched off (even if it was left on yesterday)
                for (Item item : gameState.bag) {
                    if (item.name.equals(ItemCatalog.FLASHLIGHT)) item.on = false;
                }
                objectives.startDay(day, classTimeText());            // today's bullet list on the left
                startRadioStores();                                   // Day 2: radio stores on the map + optional objective
                if (day == 1) {
                    startDay1Tutorial();                              // guided tutorial, clock held at 6:00 (banner when it starts)
                    if (day1Step == Day1Step.OFF) objectives.skipBefore("cars");   // map without stops: no snack / ride steps
                }
                talkEvent("start");                                   // (Day 1: waits until the tips are done)
                if (day != 1) {
                    trackSchool();                                     // other days: the GPS route to school is already on
                    showGoalBanner();                                  // "SCHOOL STARTS AT 7:30"
                    showJeepneyNotice();                               // Day 4: "NO JEEPNEYS TODAY" right after it
                    showDayWarning();                                  // Day 2-4: the hazard of the day, at the bottom
                    if (isRadioStoreDay(day)) showRadioTip();         // Days 2-4: buy / save up for a Radio (Day 1: when its clock starts)
                }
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
        if (!exploring) gameState.endDay(wentHome);   // today goes into the all-days totals
        for (int d = day + 1; d <= LAST_DAY; d++) {
            if (cutscene.has("day" + d + "_morning")) {
                startDay(d);
                return;
            }
        }
        // no more days: the summary of the whole game (how the last day ended + totals),
        // then the end screen ("Thank you for playing", EXPLORE MAP / QUIT TO MENU)
        onResults = true;
        resultsScreen.showSummary();
    }

    // CHOOSE A DAY (end screen): a fresh game that starts at this day's morning instead of Day 1, then carries
    // on to the next days and the summary as usual. The money is that day's pocket money only, and the bag
    // is packed again on the go-bag screen. A Radio bought in the game just finished is kept, so later days
    // can still use it.
    private void startChapter(int chapterDay) {
        boolean hadBoughtRadio = gameState.ownsRadio;
        newGame();                                // resets everything and starts Day 1...
        gameState.ownsRadio = hadBoughtRadio;
        if (chapterDay != 1) {
            gameState.money = 0;                  // ...so take back Day 1's money
            startDay(chapterDay);                 // and start the picked day instead
        }
    }

    // the days with a morning scene, for the CHOOSE A DAY row
    private int[] playableDays() {
        java.util.ArrayList<Integer> list = new java.util.ArrayList<>();
        for (int d = 1; d <= LAST_DAY; d++) {
            if (cutscene.has("day" + d + "_morning")) list.add(d);
        }
        int[] days = new int[list.size()];
        for (int i = 0; i < days.length; i++) days[i] = list.get(i);
        return days;
    }

    // EXPLORE MAP (end screen): the Day 1 town to walk around freely. No clock, no hazards, clear weather,
    // no cutscenes, pop-up lines or tutorial, and no school to reach. The pause menu still works.
    private void startExplore() {
        newGame();              // a clean Day 1 (resets the player, the bag, the GPS...)
        loadingTimer = 0f;      // ...but no loading screen and no morning cutscene
        exploring = true;
        weather = Weather.CLEAR;
        player.setWalkRecovery(weather.getWalkRegen());
        traffic.setWetRoads(false);
        hazards.setDay(0);      // no day 0 in the hazards list: no floods, puddles or branches
        todaySolids.clear();
        todaySolids.addAll(solids);
        updateGpsGrid();
        objective = "Explore the town!";
        objectives.startExplore();
    }

    // something happened during gameplay: play "dayN_map_<event>" if it is written, once per day
    private void talkEvent(String event) {
        if (exploring) return;   // exploring after the end: no pop-up lines
        objectives.event(event); // ticks off / fails today's bullets (even while the Day 1 tips hold the lines back)
        if (day1TipsFirst()) {
            // Day 1 tips first: the opening lines wait for them; the others can happen again later
            if (event.equals("start")) day1StartTalkWaiting = true;
            return;
        }
        String scene = "day" + day + "_map_" + event;
        if (!talkPlayed.add(scene)) return;   // already played today
        List<StoryLine> lines = story.get(scene);
        if (lines != null) mapTalk.play(lines);
    }

    // "Get to school..." -> "Get to school before 7:30..." (the time class starts), while not late yet.
    // "Get to school before class starts" says the time instead; other objectives are left as they are.
    private String withClassTime(String text) {
        String lower = text.toLowerCase();
        if (!lower.startsWith("get to school") || lower.startsWith("get to school before 7")) return text;
        String time = classTimeText();
        String rest = text.substring("get to school".length());
        if (rest.toLowerCase().startsWith(" before class starts")) rest = rest.substring(" before class starts".length());
        return "Get to school before " + time + rest;
    }

    // today's objective bullets under the stamina bar, and the time reminder under them
    private void drawObjective() {
        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();
        batch.getProjectionMatrix().setToOrtho2D(0, 0, screenWidth, screenHeight);
        batch.begin();
        // today's objectives as bullets (the late text shows on the school bullet once class has started)
        boolean lateForSchool = !exploring && timeManager.isLate() && !arrivalTriggered;
        float listBottom = objectives.draw(batch, OBJECTIVE_X, screenHeight - OBJECTIVE_FROM_TOP, lateForSchool);
        boolean hasList = !objectives.isEmpty();
        float reminderTop = hasList ? listBottom - 6f : screenHeight - OBJECTIVE_FROM_TOP;
        statusTop = screenHeight - Math.max(STATUS_FROM_TOP, screenHeight - reminderTop + REMINDER_BELOW);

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
            objectiveFont.draw(batch, reminderText, OBJECTIVE_X, reminderTop - REMINDER_DROP);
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
        hudLeftEdge = x + size + MONEY_TEXT_GAP + amountLayout.width;   // the tips stay right of this
        batch.end();
    }

    // ---- floating text above Andrew: "+35 stamina", "Soaked! Speed -25%", "Dry again! Speed +25%" ----
    private static final float FLOAT_TIME = 1.8f;       // seconds each one stays (rising and fading)
    private static final float FLOAT_RISE = 46f;        // pixels it rises
    private static final float FLOAT_ABOVE = 96f;       // starts this far above Andrew's feet (world units)
    private static final float FLOAT_STACK = 26f;       // two at once: the newer one sits this much higher
    private static final Color SOAKED_TEXT = new Color(0.55f, 0.8f, 1f, 1f);
    private static final float FLOAT_ICON = 34f;        // status icon beside the text (screen pixels)
    private static final class FloatText {
        final String text;
        final Color color;
        final Texture icon;      // HURT / SOAKED icon in front of the text, or null
        final boolean crossed;   // the status ended: icon greyed out with a line through it
        float age = 0f;
        FloatText(String text, Color color, Texture icon, boolean crossed) {
            this.text = text;
            this.color = new Color(color);
            this.icon = icon;
            this.crossed = crossed;
        }
    }
    private final ArrayList<FloatText> floatTexts = new ArrayList<>();
    private boolean statusWatchReady = false;      // false: the next frame only remembers the statuses (new day)
    private boolean wasHurtShown, wasSoakedShown;

    // 1x1 white picture for lines (made the first time it is needed)
    private Texture whitePixelTex;
    private Texture whitePixel() {
        if (whitePixelTex == null) {
            com.badlogic.gdx.graphics.Pixmap p = new com.badlogic.gdx.graphics.Pixmap(1, 1, com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888);
            p.setColor(Color.WHITE);
            p.fill();
            whitePixelTex = new Texture(p);
            p.dispose();
        }
        return whitePixelTex;
    }

    private void floatText(String text, Color color) {
        floatTexts.add(new FloatText(text, color, null, false));
    }

    // the status icon (statusIcons: 0 = HURT, 1 = SOAKED) and the speed change beside it
    private void floatStatus(int status, boolean ended, String text, Color color) {
        floatTexts.add(new FloatText(text, color, statusIcons[status], ended));
    }

    private static String percent(float speedPart) {
        return Math.round((1f - speedPart) * 100f) + "%";
    }

    // hurt / soaked started or ended (any reason: rain, raincoat, umbrella, First Aid, cars, the branch):
    // say so above Andrew, with what it does to his walking speed
    private void watchStatusChanges() {
        boolean hurt = player.isHurt(), soaked = player.isSoaked();
        if (statusWatchReady && !exploring) {
            if (soaked && !wasSoakedShown) floatStatus(1, false, "Speed -" + percent(Player.SOAKED_SPEED), SOAKED_TEXT);
            if (!soaked && wasSoakedShown) floatStatus(1, true, "Speed +" + percent(Player.SOAKED_SPEED), ITEM_GOOD);
            if (hurt && !wasHurtShown) floatStatus(0, false, "Speed -" + percent(Player.HURT_SPEED), ITEM_BAD);
            if (!hurt && wasHurtShown) floatStatus(0, true, "Speed +" + percent(Player.HURT_SPEED), ITEM_GOOD);
        }
        statusWatchReady = true;
        wasHurtShown = hurt;
        wasSoakedShown = soaked;
    }

    // a new day: no old texts; the day starts as "not soaked, not hurt", so starting soaked in the rain
    // says "Soaked!" (why he is blue), and nothing says "Dry again!" just because the day changed
    private void resetFloatTexts() {
        floatTexts.clear();
        statusWatchReady = true;
        wasHurtShown = false;
        wasSoakedShown = false;
    }

    private void drawFloatTexts(float delta) {
        watchStatusChanges();
        if (floatTexts.isEmpty()) return;
        // Andrew's head on the screen
        Vector3 head = new Vector3(player.getCoreX(), player.getY() + FLOAT_ABOVE, 0f);
        viewport.project(head);
        float sw = Gdx.graphics.getWidth(), sh = Gdx.graphics.getHeight();
        batch.getProjectionMatrix().setToOrtho2D(0, 0, sw, sh);
        batch.begin();
        float oldX = objectiveFont.getData().scaleX, oldY = objectiveFont.getData().scaleY;
        for (int i = floatTexts.size() - 1; i >= 0; i--) {
            FloatText f = floatTexts.get(i);
            f.age += delta;
            if (f.age >= FLOAT_TIME) {
                floatTexts.remove(i);
                continue;
            }
            float t = f.age / FLOAT_TIME;                                   // 0 -> 1
            float pop = 1f + 0.35f * Math.max(0f, 1f - f.age / 0.2f);      // pops in a bit bigger
            float alpha = t < 0.65f ? 1f : 1f - (t - 0.65f) / 0.35f;        // fades out at the end
            int stack = floatTexts.size() - 1 - i;                          // newer ones higher
            objectiveFont.getData().setScale(oldX * pop, oldY * pop);
            float y = head.y + t * FLOAT_RISE + stack * FLOAT_STACK;   // top of the text
            hintLayout.setText(objectiveFont, f.text);
            float icon = f.icon == null ? 0f : FLOAT_ICON * pop;
            float gap = f.icon == null ? 0f : 8f;
            float left = head.x - (icon + gap + hintLayout.width) / 2f;   // icon + text, centred together
            if (f.icon != null) {
                float iy = y - objectiveFont.getCapHeight() / 2f - icon / 2f;
                float shade = f.crossed ? 0.55f : 1f;                    // ended: greyed out...
                batch.setColor(shade, shade, shade, alpha * (f.crossed ? 0.8f : 1f));
                batch.draw(f.icon, left, iy, icon, icon);
                if (f.crossed) {                                         // ...with a line through it
                    batch.setColor(ITEM_BAD.r, ITEM_BAD.g, ITEM_BAD.b, alpha);
                    batch.draw(whitePixel(), left, iy + icon / 2f - 2f, icon, 4f);
                }
                batch.setColor(Color.WHITE);
            }
            objectiveFont.setColor(f.color.r, f.color.g, f.color.b, alpha);
            objectiveFont.draw(batch, f.text, left + icon + gap, y);
        }
        objectiveFont.getData().setScale(oldX, oldY);
        objectiveFont.setColor(Color.WHITE);
        batch.end();
    }

    // Andrew's colour: hurt = a slow red pulse (soaked has no tint: the icon and slower steps show it)
    private final Color statusTintColor = new Color();
    private Color statusTint() {
        statusTintColor.set(Color.WHITE);
        if (player.isHurt()) {
            float pulse = 0.5f + 0.5f * (float) Math.sin(hurtPulseTime * HURT_PULSE_SPEED);   // 0..1
            statusTintColor.g *= 1f - HURT_PULSE_RED * pulse;
            statusTintColor.b *= 1f - HURT_PULSE_RED * pulse;
        }
        hurtPulseTime += Gdx.graphics.getDeltaTime();
        return statusTintColor;
    }

    // status icons on the left, one under the other, under the objective (and its reminder line):
    // ui/hurt.png, ui/soaked.png, ui/icon_slowed.png and ui/limited_vision_icon.png. When a status starts, a short "what it is / how to fix it"
    // line shows beside its icon for a few seconds, then only the icon stays; the mouse on an icon shows it again.
    private void drawStatuses(float delta) {
        // SLOWED = in slowing water; LIMITED VISION = Days 4 and 5 (dark storm days) without a Flashlight switched on
        boolean[] active = {player.isHurt(), player.isSoaked(), slowedByWater && !arrivalTriggered,
            (day == 4 || day == 5) && !exploring && !flashlightOn() && !arrivalTriggered};
        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();
        batch.getProjectionMatrix().setToOrtho2D(0, 0, screenWidth, screenHeight);
        batch.begin();
        float top = statusTop > 0f ? statusTop : screenHeight - STATUS_FROM_TOP;   // top of the next icon (under the list)
        for (int i = 0; i < active.length; i++) {
            // (the explanation no longer pops up by itself when a status starts: it covered the screen.
            //  It only shows while the mouse is on the icon.)
            if (active[i] && !statusWasOn[i]) statusAge[i] = 0f;   // just started: the pop-in plays again
            statusWasOn[i] = active[i];
            if (!active[i]) {
                statusExplain[i] = 0f;
                continue;
            }
            if (statusExplain[i] > 0f) statusExplain[i] = Math.max(0f, statusExplain[i] - delta);

            float y = top - STATUS_ICON_SIZE;
            // animation: pops in big when the status starts, then gently bobs (each icon a little out of step)
            statusAge[i] += delta;
            float pop = 1f + STATUS_POP * Math.max(0f, 1f - statusAge[i] / STATUS_POP_TIME);
            float bob = STATUS_BOB * (float) Math.sin(statusAge[i] * STATUS_BOB_SPEED + i * 1.2f);
            float size = STATUS_ICON_SIZE * pop;
            batch.draw(statusIcons[i], OBJECTIVE_X + (STATUS_ICON_SIZE - size) / 2f, y + (STATUS_ICON_SIZE - size) / 2f + bob, size, size);
            // the mouse on the icon shows what it means again (screen y counts from the bottom here)
            float mx = Gdx.input.getX(), my = screenHeight - Gdx.input.getY();
            boolean hovered = mx >= OBJECTIVE_X && mx <= OBJECTIVE_X + STATUS_ICON_SIZE && my >= y && my <= y + STATUS_ICON_SIZE;
            if (statusExplain[i] > 0f || hovered) {
                float alpha = hovered ? 1f : Math.min(1f, statusExplain[i] / STATUS_FADE);   // fades out at the end
                float textX = OBJECTIVE_X + STATUS_ICON_SIZE + 10f;
                float textY = y + STATUS_ICON_SIZE / 2f + objectiveFont.getCapHeight() / 2f;
                Color c = STATUS_COLORS[i];
                objectiveFont.setColor(c.r, c.g, c.b, alpha);
                objectiveFont.draw(batch, STATUS_NAMES[i], textX, textY);
                hintLayout.setText(objectiveFont, STATUS_NAMES[i] + "  ");
                objectiveFont.setColor(1f, 1f, 1f, alpha);
                KeyText.draw(batch, objectiveFont, STATUS_HELP[i], textX + hintLayout.width, y + STATUS_ICON_SIZE / 2f, STATUS_KEY_H);
                objectiveFont.setColor(Color.WHITE);
            }
            top = y - STATUS_GAP;
        }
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

        KeyText.draw(batch, debugFont, "Press [E] to continue", screenWidth - 220, 45 - debugFont.getCapHeight() / 2f, 24f);

        batch.end();
    }

    // the full map's EXIT button: bottom-left corner of it (screen pixels, y up), inside the map's upper right
    private float mapExitX(float panelX, float panelW) {
        return panelX + panelW - MAP_EXIT_SIZE - MAP_EXIT_INSET;
    }

    private float mapExitY(float panelY, float panelH) {
        return panelY + panelH - MAP_EXIT_SIZE - MAP_EXIT_INSET;
    }

    private boolean overMapExit(float panelX, float panelY, float panelW, float panelH) {
        float mx = Gdx.input.getX(), my = Gdx.graphics.getHeight() - Gdx.input.getY();
        float x = mapExitX(panelX, panelW), y = mapExitY(panelY, panelH);
        return mx >= x && mx <= x + MAP_EXIT_SIZE && my >= y && my <= y + MAP_EXIT_SIZE;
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

        // EXIT (red X) in the upper right corner closes the map, like M
        boolean onExit = overMapExit(panelX, panelY, panelW, panelH);
        if (onExit && !mapExitHovered) sound.play(SoundEffect.HOVER);
        mapExitHovered = onExit;
        if (onExit && Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            sound.play(SoundEffect.BUTTON_PRESS);
            showFullMap = false;
            mapMouseWasDown = false;
            return;
        }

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
        // everything except the hazard tiles (a surprise), unless the Radio was used today
        mapRenderer.render(radioHeard ? mapAllLayers : mapViewLayers);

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

        // how to use it, above the map: [left click] Track Waypoint   [wheel] Zoom   [U] Go Back to Andrew
        batch.getProjectionMatrix().setToOrtho2D(0, 0, screenWidth, screenHeight);
        batch.begin();
        drawMapHints(screenWidth, screenHeight - panelY / 2f);   // above the map
        // EXIT in the upper right of the map: darker under the mouse
        float exitShade = overMapExit(panelX, panelY, panelWidth, panelHeight) ? 0.7f : 1f;
        batch.setColor(exitShade, exitShade, exitShade, 1f);
        batch.draw(mapExitIcon, mapExitX(panelX, panelWidth), mapExitY(panelY, panelHeight), MAP_EXIT_SIZE, MAP_EXIT_SIZE);
        batch.setColor(Color.WHITE);
        batch.end();
    }

    // one row of icon + words pairs, centred across the screen, its middle at midY
    private void drawMapHints(float screenWidth, float midY) {
        Texture[] icons = {mouseLeftIcon, mouseWheelIcon, keyVIcon};
        String[] words = {"Track Waypoint", "Zoom", "Go Back to Andrew"};

        float[] iconW = new float[icons.length];
        float[] wordW = new float[icons.length];
        float total = 0f;
        for (int i = 0; i < icons.length; i++) {
            iconW[i] = icons[i].getWidth() * (MAP_HINT_ICON_H / icons[i].getHeight());   // keep the picture's shape
            hintLayout.setText(clockFont, words[i]);
            wordW[i] = hintLayout.width;
            total += iconW[i] + MAP_HINT_ICON_GAP + wordW[i];
        }
        total += MAP_HINT_PAIR_GAP * (icons.length - 1);

        float x = (screenWidth - total) / 2f;
        float textY = midY + clockFont.getCapHeight() / 2f;   // font.draw uses y as the top of the text
        for (int i = 0; i < icons.length; i++) {
            batch.draw(icons[i], x, midY - MAP_HINT_ICON_H / 2f, iconW[i], MAP_HINT_ICON_H);
            x += iconW[i] + MAP_HINT_ICON_GAP;
            clockFont.draw(batch, words[i], x, textY);
            x += wordW[i] + MAP_HINT_PAIR_GAP;
        }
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

    // Day 2: the closest Radio store is off the minimap: its radio picture sits on the minimap's edge, on the
    // side the store is, pulsing gently (vx/vy/vw/vh = the minimap area; the GL viewport is already set to it)
    private static final float REMINDER_SIZE = 26f;    // the picture, in screen pixels
    private static final float REMINDER_INSET = 6f;    // gap from the minimap's edge
    private void drawStoreReminder(float vx, float vy, float vw, float vh) {
        Destination store = gps.nearestHighlighted(player.getCoreX(), player.getCoreY());
        Texture badge = gps.getHighlightBadge();
        if (store == null || badge == null) return;
        Vector3 p = minimapCamera.project(new Vector3(store.getX(), store.getY(), 0f), vx, vy, vw, vh);
        float px = p.x - vx, py = p.y - vy;
        if (px >= 0f && px <= vw && py >= 0f && py <= vh) return;   // on the minimap: its own picture shows

        // from the middle of the minimap toward the store, stopped just inside the edge
        float cx = vw / 2f, cy = vh / 2f, dx = px - cx, dy = py - cy;
        float half = REMINDER_SIZE / 2f + REMINDER_INSET;
        float t = Math.min((cx - half) / Math.max(Math.abs(dx), 0.001f), (cy - half) / Math.max(Math.abs(dy), 0.001f));
        float ex = cx + dx * t, ey = cy + dy * t;
        float seconds = (System.currentTimeMillis() % 600000L) / 1000f;
        float pulse = 0.5f + 0.5f * MathUtils.sin(seconds * 4f);

        shape.setProjectionMatrix(shape.getProjectionMatrix().setToOrtho2D(0, 0, vw, vh));
        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(1f, 0.55f, 0.2f, 0.5f + 0.4f * pulse);           // orange glow, like the ring on the map
        shape.circle(ex, ey, REMINDER_SIZE * (0.75f + 0.1f * pulse), 20);
        shape.setColor(0f, 0f, 0f, 0.75f);
        shape.circle(ex, ey, REMINDER_SIZE * 0.62f, 20);
        shape.end();
        float h = REMINDER_SIZE, w = h * badge.getWidth() / badge.getHeight();
        batch.getProjectionMatrix().setToOrtho2D(0, 0, vw, vh);
        batch.begin();
        batch.draw(badge, ex - w / 2f, ey - h / 2f, w, h);
        batch.end();
    }

    private void drawMinimap() {
        float width = MINIMAP_SIZE;
        float height = MINIMAP_SIZE;
        float x = Gdx.graphics.getWidth() - width - MINIMAP_MARGIN;
        float y = Gdx.graphics.getHeight() - height - MINIMAP_MARGIN;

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
        // everything except the hazard tiles (a surprise), unless the Radio was used today
        mapRenderer.render(radioHeard ? mapAllLayers : mapViewLayers);

        // GPS route on the minimap too (720 game units across MINIMAP_SIZE pixels)
        float miniUnitsPerPixel = 720f * minimapCamera.zoom / width;
        gps.drawRoute(shape, minimapCamera, miniUnitsPerPixel * 0.7f);
        gps.drawIcons(shape, minimapCamera, miniUnitsPerPixel * 0.39f, null);   // same size as before the full-map icons grew



        if (debugMode) {
            shape.setProjectionMatrix(minimapCamera.combined);
            shape.begin(ShapeRenderer.ShapeType.Filled);
            shape.setColor(Color.WHITE);
            shape.circle(player.getCoreX(), player.getCoreY(), 17f);
            shape.end();
        }

        gps.drawIconPicturesAndLabels(batch, clockFont, minimapCamera, x, y, width, height, null, 0.35f, false);   // (kept small on the minimap)
        drawPlayerIndicator(minimapCamera, x, y, width, height, 1f);
        drawStoreReminder(x, y, width, height);



        Gdx.gl.glViewport(
            0,
            0,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );

        shape.setProjectionMatrix(screenCamera.combined);

        // frame: thick yellow outside (the button yellow), a thin darker gold line against the map
        float f = MINIMAP_FRAME;
        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(MINIMAP_FRAME_DARK);
        shape.rect(x - f, y - f, width + f * 2f, f);           // bottom
        shape.rect(x - f, y + height, width + f * 2f, f);      // top
        shape.rect(x - f, y, f, height);                       // left
        shape.rect(x + width, y, f, height);                   // right
        shape.setColor(MINIMAP_FRAME_LIGHT);
        shape.rect(x, y, width, 2f);
        shape.rect(x, y + height - 2f, width, 2f);
        shape.rect(x, y, 2f, height);
        shape.rect(x + width - 2f, y, 2f, height);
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
        optionsPanel.dispose();
        endScreen.dispose();
        jeepneyNotice.dispose();
        howToPlay.dispose();
        for (Texture t : goalBannerFrames) t.dispose();
        KeyText.dispose();
        flashlightGlow.dispose();
        mouseLeftIcon.dispose();
        mouseWheelIcon.dispose();
        mapExitIcon.dispose();
        keyVIcon.dispose();
        for (Texture t : statusIcons) t.dispose();
        if (loadingTexture != null) loadingTexture.dispose();
        clockFont.dispose();
        objectiveFont.dispose();
        objectives.dispose();
        if (whitePixelTex != null) whitePixelTex.dispose();
        staminaFont.dispose();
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
        if (resultsSnapshot != null) resultsSnapshot.dispose();
    }
}
