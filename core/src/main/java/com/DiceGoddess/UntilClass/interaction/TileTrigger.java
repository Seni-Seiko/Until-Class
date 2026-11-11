
package com.DiceGoddess.UntilClass.interaction;

import com.DiceGoddess.UntilClass.Player;
import com.DiceGoddess.UntilClass.world.WorldChunk;

public class TileTrigger {

    private int tileX;
    private int tileY;
    private boolean visible;
    private boolean playerWasInside;
    private Runnable action;

    public TileTrigger(int tileX, int tileY, boolean visible, Runnable action) {
        this.tileX = tileX;
        this.tileY = tileY;
        this.visible = visible;
        this.action = action;
    }

    public void update(Player player) {
        int playerTileX = (int) Math.floor(
            player.getCoreX() / WorldChunk.TILE_SIZE
        );

        int playerTileY = (int) Math.floor(
            player.getCoreY() / WorldChunk.TILE_SIZE
        );

        boolean playerInside =
            playerTileX == tileX && playerTileY == tileY;

        if (playerInside && !playerWasInside) {
            action.run();
        }

        playerWasInside = playerInside;
    }

    public int getTileX() {
        return tileX;
    }

    public int getTileY() {
        return tileY;
    }

    public boolean isVisible() {
        return visible;
    }
}
