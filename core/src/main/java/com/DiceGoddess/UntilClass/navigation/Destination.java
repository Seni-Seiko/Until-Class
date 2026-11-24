package com.DiceGoddess.UntilClass.navigation;

// A place you can set a GPS route to, from a POINT on the Tiled object layer "destinations".
//   Name    = what the map shows when you hover over it (optional)
//   type    = school / home / lola / store / market / jeepney (picks the icon and color)
//   shop_id = for stores: the name comes from ShopCatalog if Name is empty
public class Destination {

    private final String name;
    private final String type;
    private final float x, y;   // game units (already 2x like the map)

    public Destination(String name, String type, float x, float y) {
        this.name = name;
        this.type = type;
        this.x = x;
        this.y = y;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }
}
