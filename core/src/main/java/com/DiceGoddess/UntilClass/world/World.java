
package com.DiceGoddess.UntilClass.world;

import java.util.ArrayList;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class World {

    private ArrayList<WorldChunk> activeChunks;
    private ArrayList<Building> buildings;

    public ArrayList<Building> getBuildings() {
        return buildings;
    }

    public World() {
        activeChunks = new ArrayList<>();
        buildings = new ArrayList<>();

        buildings.add(new Building(
            -200f, -100f, 128f, 128f,
            new Color(0.65f, 0.25f, 0.20f, 1f)
        ));

        buildings.add(new Building(
            450f, -100f, 128f, 128f,
            new Color(0.35f, 0.40f, 0.55f, 1f)
        ));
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

    private void drawRoad(ShapeRenderer shape, float x, float y, float width, float height, float rotation) {
        shape.setColor(new Color(0.45f, 0.45f, 0.45f, 1f));

        shape.rect(
            x, y,
            width / 2f, height / 2f,
            width, height,
            1f, 1f,
            rotation
        );

        shape.setColor(new Color(0.22f, 0.22f, 0.22f, 1f));

        shape.rect(
            x, y + 8f,
            width / 2f, (height - 16f) / 2f,
            width, height - 16f,
            1f, 1f,
            rotation
        );
    }



    public void draw(ShapeRenderer shape) {
        for (WorldChunk chunk : activeChunks) {
            for (int x = 0; x < WorldChunk.TILES_PER_CHUNK; x++) {
                for (int y = 0; y < WorldChunk.TILES_PER_CHUNK; y++) {
                    float tileX = chunk.getWorldX() + x * WorldChunk.TILE_SIZE;
                    float tileY = chunk.getWorldY() + y * WorldChunk.TILE_SIZE;

                    TileType type = chunk.getTile(x, y);

                    shape.setColor(getTileColor(type));

                    shape.rect(
                        tileX,
                        tileY,
                        WorldChunk.TILE_SIZE,
                        WorldChunk.TILE_SIZE
                    );

                    for (Building building : buildings) {
                        building.draw(shape);
                    }
                }
            }
        }


    }

    private Color getTileColor(TileType type) {
        switch (type) {
            case GRASS:
                return new Color(0.12f, 0.32f, 0.16f, 1f);
            case LIGHT_GRASS:
                return new Color(0.35f, 0.50f, 0.25f, 1f);
            case DARK_GRASS:
                return new Color(0.08f, 0.22f, 0.12f, 1f);
            case ROAD:
                return new Color(0.40f, 0.40f, 0.40f, 1f);
            case SIDEWALK:
                return new Color(0.65f, 0.65f, 0.60f, 1f);
            default:
                return Color.WHITE;
        }
    }

    public void drawGrid(ShapeRenderer shape) {
        shape.setProjectionMatrix(shape.getProjectionMatrix());

        shape.setColor(new Color(0.65f, 0.65f, 0.65f, 0.55f));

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

        shape.setColor(new Color(0.35f, 0.55f, 0.75f, 0.85f));

        for (WorldChunk chunk : activeChunks) {
            float chunkX = chunk.getWorldX();
            float chunkY = chunk.getWorldY();

            shape.rect(
                chunkX,
                chunkY,
                WorldChunk.SIZE,
                WorldChunk.SIZE
            );
        }
    }



    public void drawPlayerTile(ShapeRenderer shape, float coreX, float coreY) {
        int tileX = (int) Math.floor(coreX / WorldChunk.TILE_SIZE);
        int tileY = (int) Math.floor(coreY / WorldChunk.TILE_SIZE);

        float worldX = tileX * WorldChunk.TILE_SIZE;
        float worldY = tileY * WorldChunk.TILE_SIZE;

        shape.setColor(Color.YELLOW);
        shape.rect(
            worldX,
            worldY,
            WorldChunk.TILE_SIZE,
            WorldChunk.TILE_SIZE
        );
    }



}
