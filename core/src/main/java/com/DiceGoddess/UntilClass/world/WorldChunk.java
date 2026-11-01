package com.DiceGoddess.UntilClass.world;

public class WorldChunk {

    public static final float SIZE = 512;
    public static final float TILE_SIZE = 64;
    public static final int TILES_PER_CHUNK = 8;

    private int chunkX;
    private int chunkY;

    private TileType[][] tiles;

    public WorldChunk(int chunkX, int chunkY) {
        this.chunkX = chunkX;
        this.chunkY = chunkY;

        tiles = new TileType[TILES_PER_CHUNK][TILES_PER_CHUNK];

        for (int x = 0; x < TILES_PER_CHUNK; x++) {
            for (int y = 0; y < TILES_PER_CHUNK; y++) {
                tiles[x][y] = TileType.GRASS;
            }
        }

        if (chunkY == 0) {
            for (int x = 0; x < TILES_PER_CHUNK; x++) {
                tiles[x][3] = TileType.SIDEWALK;
                tiles[x][4] = TileType.ROAD;
                tiles[x][5] = TileType.ROAD;
                tiles[x][6] = TileType.SIDEWALK;
            }
        }


    }

    public TileType getTile(int x, int y) {
        return tiles[x][y];
    }

    public void setTile(int x, int y, TileType type) {
        tiles[x][y] = type;
    }

    public float getWorldX() {
        return chunkX * SIZE;
    }

    public float getWorldY() {
        return chunkY * SIZE;
    }

    public int getChunkX() {
        return chunkX;
    }

    public int getChunkY() {
        return chunkY;
    }
}
