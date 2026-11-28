package com.DiceGoddess.UntilClass.interaction;

import com.badlogic.gdx.math.Rectangle;

// A rectangle from the Tiled "interactions" object layer. for easy edits acees and open home.tmx on tiled directly and adjsut the interactions layer
// type    = what happens when you press E (right now only "shop")
// shopId  = which shop to open (only used when type is "shop")
public class MapInteraction {
    public final Rectangle area; // in game units (already scaled 2x like the map)
    public final String type;
    public final String shopId;

    public MapInteraction(Rectangle area, String type, String shopId) {
        this.area = area;
        this.type = type;
        this.shopId = shopId;
    }
}
