package com.DiceGoddess.UntilClass.transport;

// One jeepney stop (a "jeepney" point on the Tiled destinations layer), with a name to tell it apart:
// the closest landmark, e.g. "Stop near Dali".
public class JeepneyStop {

    private final String name;
    private final float x, y;   // game units

    public JeepneyStop(String name, float x, float y) {
        this.name = name;
        this.x = x;
        this.y = y;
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
