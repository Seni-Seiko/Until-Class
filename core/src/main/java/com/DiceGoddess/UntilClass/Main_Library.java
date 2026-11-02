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

//yaaa
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import java.util.ArrayList;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.math.Rectangle;

public class Main_Library extends ApplicationAdapter {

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

    //Aya
    private TiledMap map;
    private OrthogonalTiledMapRenderer mapRenderer;
    private ArrayList<TestWall> solids = new ArrayList<>();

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



        //this is for loading collision rectangles From Tiled
        for (MapObject obj : map.getLayers().get("Collision").getObjects()) {
            if (obj instanceof RectangleMapObject) {
                Rectangle r = ((RectangleMapObject) obj).getRectangle();
                solids.add(new TestWall(r.x * 2f, r.y * 2f, r.width * 2f, r.height * 2f));
            }
        }

        world = new World();

        timeManager = new TimeManager(360, 450, timeMultiplier);

        wall = new TestWall(
            300,
            200,
            100,
            100
        );

        camera = new OrthographicCamera(
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );

        camera.position.set(
            player.getX(),
            player.getY(),
            0
        );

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

        debugFont.draw(batch, "Player: " + (int) coreX + ", " + (int) coreY, 20, Gdx.graphics.getHeight() - 20);
        debugFont.draw(batch, "Tile: " + tileX + ", " + tileY, 20, Gdx.graphics.getHeight() - 45);
        debugFont.draw(batch, "Chunk: " + chunk.getChunkX() + ", " + chunk.getChunkY(), 20, Gdx.graphics.getHeight() - 70);

        batch.end();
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

        player.update(delta, wall, world.getBuildings(), solids);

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

        //Aya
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

        //world.draw(shape);   //Aya: covers the Tiled map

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


        Gdx.gl.glDisable(GL20.GL_BLEND);

        if (debugMode) {
            drawDebugInfo();
        }
    }

    @Override
    public void dispose() {

        shape.dispose();
        batch.dispose();
        debugFont.dispose();

        //for tiled
        map.dispose();
        mapRenderer.dispose();
    }
}
