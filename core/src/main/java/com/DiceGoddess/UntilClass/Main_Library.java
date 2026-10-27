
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

public class Main_Library extends ApplicationAdapter {

    private boolean debugMode = false;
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
        float delta = Gdx.graphics.getDeltaTime();

        if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.F3)) {
            debugMode = !debugMode;
        }

        ScreenUtils.clear(0.1f, 0.1f, 0.1f, 1);

        player.update(delta, wall);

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

        world.draw(shape);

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
    }

    @Override
    public void dispose() {
        shape.dispose();
    }
}
