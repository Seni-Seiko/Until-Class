package com.DiceGoddess.UntilClass;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.DiceGoddess.UntilClass.world.World;
import com.DiceGoddess.UntilClass.world.WorldChunk;

public class Main_Library extends ApplicationAdapter {

    private ShapeRenderer shape;
    private Player player;
    private TestWall wall;
    private OrthographicCamera camera;
    private World world;
    private int lastChunkX;
    private int lastChunkY;

    @Override
    public void create() {


        shape = new ShapeRenderer();

        // Create player
        // X position = 100
        // Y position = 100
        // Speed = 200 pixels per second
        player = new Player(100, 100, 200);
        world = new World();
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

    @Override
    public void render() {



        // Amount of real time that passed since the previous frame
        float delta = Gdx.graphics.getDeltaTime();

        // Clear the screen
        ScreenUtils.clear(0.1f, 0.1f, 0.1f, 1);

        // Update player
        player.update(delta, wall);

        world.update(
            player.getX(),
            player.getY()
        );

        System.out.println(world.getActiveChunks().size());

        camera.position.set(
            player.getX(),
            player.getY(),
            0
        );

        camera.update();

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

        // Start drawing
        shape.begin(ShapeRenderer.ShapeType.Filled);

        // Player color
        shape.setColor(Color.BLUE);

        // Draw player
        player.draw(shape);

        shape.setColor(Color.GRAY);

        shape.setColor(Color.GRAY);
        wall.draw(shape);





        // Stop drawing
        shape.end();

        shape.begin(ShapeRenderer.ShapeType.Line);

        world.draw(shape);

        shape.end();

    }





    @Override
    public void dispose() {
        shape.dispose();
    }
}
