
package com.DiceGoddess.UntilClass;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.DiceGoddess.UntilClass.world.World;
import com.DiceGoddess.UntilClass.world.WorldChunk;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.DiceGoddess.UntilClass.interaction.InteractionManager;
import com.DiceGoddess.UntilClass.interaction.TestInteractable;
import com.DiceGoddess.UntilClass.dialogue.DialogueManager;
import com.DiceGoddess.UntilClass.interaction.TileTrigger;
import com.DiceGoddess.UntilClass.interaction.TileTriggerManager;

public class UntilClassGame extends ApplicationAdapter {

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
    private float timeMultiplier = 30f;
    private int displayInterval = 10;
    private BitmapFont debugFont;
    private TiledMap tiledMap;
    private OrthogonalTiledMapRenderer mapRenderer;
    private static final float VIRTUAL_WIDTH = 1280f;
    private static final float VIRTUAL_HEIGHT = 720f;
    private Viewport viewport;
    private OrthographicCamera minimapCamera;
    private InteractionManager interactionManager;
    private DialogueManager dialogueManager;
    private TileTriggerManager tileTriggerManager;

    @Override
    public void create() {
        shape = new ShapeRenderer();
        debugFont = new BitmapFont();
        batch = new SpriteBatch();

        player = new Player(100, 100, 240);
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

        tiledMap = new TmxMapLoader().load("maps/home.tmx");
        mapRenderer = new OrthogonalTiledMapRenderer(tiledMap, 2f);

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
        minimapCamera = new OrthographicCamera(1280f, 720f);

        WorldChunk startingChunk = world.getChunkAt(
            player.getX(),
            player.getY()
        );

        lastChunkX = startingChunk.getChunkX();
        lastChunkY = startingChunk.getChunkY();

        camera.update();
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
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();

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

        ScreenUtils.clear(0.1f, 0.1f, 0.1f, 1);

        if (dialogueManager.isActive()) {
            if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.E)) {
                dialogueManager.closeDialogue();
            }
        } else {
            player.update(delta, wall, world.getBuildings());
            interactionManager.update(player);
            tileTriggerManager.update(player);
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

        shape.setColor(Color.BLUE);
        player.draw(shape);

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


        Gdx.gl.glViewport(
            0,
            0,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );
        drawMinimap();
        drawInteractionPrompt();
        drawDialogueOverlay();

        if (debugMode) {
            drawDebugInfo();
        }

        StaminaBar.draw(shape, player);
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


    private void drawMinimap() {
        float width = 220f;
        float height = 124f;
        float x = Gdx.graphics.getWidth() - width - 20f;
        float y = Gdx.graphics.getHeight() - height - 20f;

        minimapCamera.position.set(
            player.getX(),
            player.getY(),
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

        shape.setProjectionMatrix(screenCamera.combined);

        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(Color.BLACK);
        shape.rect(x - 3, y - 3, width + 6, height + 6);
        shape.end();

        Gdx.gl.glViewport(
            (int) x,
            (int) y,
            (int) width,
            (int) height
        );

        mapRenderer.setView(minimapCamera);
        mapRenderer.render();

        shape.setProjectionMatrix(minimapCamera.combined);

        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(Color.YELLOW);
        shape.circle(
            player.getCoreX(),
            player.getCoreY(),
            24f
        );
        shape.end();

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
        tiledMap.dispose();
        mapRenderer.dispose();
    }
}
