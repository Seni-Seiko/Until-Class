package com.DiceGoddess.UntilClass.world;

import java.util.ArrayList;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class World {

    private ArrayList<WorldChunk> activeChunks;

    public World() {
        activeChunks = new ArrayList<>();
    }

    public WorldChunk getChunkAt(float x, float y) {

        int chunkX = (int) Math.floor(x / WorldChunk.SIZE);
        int chunkY = (int) Math.floor(y / WorldChunk.SIZE);

        return new WorldChunk(chunkX, chunkY);
    }

    public void update(float playerX, float playerY) {

        WorldChunk playerChunk = getChunkAt(playerX, playerY);

        activeChunks.clear();

        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {

                activeChunks.add(
                    new WorldChunk(
                        playerChunk.getChunkX() + x,
                        playerChunk.getChunkY() + y
                    )
                );
            }
        }
    }
    public ArrayList<WorldChunk> getActiveChunks() {
        return activeChunks;
    }
    public void draw(ShapeRenderer shape) {

        shape.setColor(Color.WHITE);

        for (WorldChunk chunk : activeChunks) {

            for (int x = 0; x < WorldChunk.TILES_PER_CHUNK; x++) {
                for (int y = 0; y < WorldChunk.TILES_PER_CHUNK; y++) {

                    float tileX = chunk.getWorldX() + x * WorldChunk.TILE_SIZE;
                    float tileY = chunk.getWorldY() + y * WorldChunk.TILE_SIZE;

                    shape.rect(
                        tileX,
                        tileY,
                        WorldChunk.TILE_SIZE,
                        WorldChunk.TILE_SIZE
                    );
                }
            }
        }
    }
}
