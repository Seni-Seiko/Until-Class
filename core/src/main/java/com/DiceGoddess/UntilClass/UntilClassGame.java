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


//yaaa
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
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

    private static final float MAP_MIN_ZOOM = 0.25f;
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
        MapLayer collisionLayer = map.getLayers().get("Collision");

        if (collisionLayer != null) {
            for (MapObject obj : collisionLayer.getObjects()) {
                if (obj instanceof RectangleMapObject) {
                    Rectangle r = ((RectangleMapObject) obj).getRectangle();
                    solids.add(new TestWall(
                        r.x * 2f,
                        r.y * 2f,
                        r.width * 2f,
                        r.height * 2f
                    ));
                }
            }
        }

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

        camera.update();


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
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();

        if (onTitle) {
            int choice = titleMenu.render(delta);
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


        if (dialogueManager.isActive()) {
            if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.E)) {
                dialogueManager.closeDialogue();
            }
        } else if (!showFullMap && !arrivalTriggered) {
            player.update(delta, wall, world.getBuildings(), solids);
            interactionManager.update(player);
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
        mapRenderer.render();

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
        batch.draw(frame, player.getX() - 16 + (flip ? 64 : 0), player.getY() - 16, flip ? -64 : 64, 64);
        batch.end();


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

        StaminaBar.draw(shape, player);

        if (showFullMap) {
            drawFullMap();
        }
        drawArrivalOverlay();

        // Escape opens the pause menu (checked last, so the whole frame is already drawn)
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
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

        shape.setProjectionMatrix(minimapCamera.combined);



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
        if (pauseSnapshot != null) pauseSnapshot.dispose();
    }
}
