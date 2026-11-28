package com.DiceGoddess.UntilClass.transport;

// One jeepney stop (a "jeepney" point on the Tiled destinations layer), with a name to tell it apart:
// the closest landmark, e.g. "Stop near Dali".
public class JeepneyStop {

    private final int id;       // the object ID in Tiled (DaySettings lists open stops by it)
    private final String name;
    private final float x, y;   // game units

    public JeepneyStop(int id, String name, float x, float y) {
        this.id = id;
        this.name = name;
        this.x = x;
        this.y = y;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float distanceTo(JeepneyStop other) {
        return (float) Math.hypot(other.x - x, other.y - y);
    }
}
