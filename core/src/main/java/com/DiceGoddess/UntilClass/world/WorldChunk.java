package com.DiceGoddess.UntilClass.world;

public class WorldChunk {

    public static final float SIZE = 512;
    public static final float TILE_SIZE = 64;
    public static final int TILES_PER_CHUNK = 8;

    private int chunkX;
    private int chunkY;

    public WorldChunk(int chunkX, int chunkY) {
        this.chunkX = chunkX;
        this.chunkY = chunkY;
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
