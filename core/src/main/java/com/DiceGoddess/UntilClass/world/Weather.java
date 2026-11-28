package com.DiceGoddess.UntilClass.world;

// The weather of a day: how much rain falls, how dark the world looks, and what it does to the roads.
// This is the one place to tune each kind of weather.
public enum Weather {
    //            rain   dark   slippery  wind
    CLEAR(        0f,    0f,    false,    false),
    LIGHT_RAIN(   0.5f,  0.15f, true,     false),
    HEAVY_RAIN(   1f,    0.3f,  true,     false),
    WIND(         0.3f,  0.33f, true,     true),    // Day 4: a bit darker than Day 3, it is getting serious
    SEVERE(       1f,    0.4f,  true,     true);

    private final float rain;       // 0 = no rain, 1 = heavy rain
    private final float darkness;   // 0 = normal, 1 = black (a grey-blue layer over the world)
    private final boolean slippery; // sprinting can make you slip, and cars brake later
    private final boolean windy;

    Weather(float rain, float darkness, boolean slippery, boolean windy) {
        this.rain = rain;
        this.darkness = darkness;
        this.slippery = slippery;
        this.windy = windy;
    }

    public float getRain() {
        return rain;
    }

    public float getDarkness() {
        return darkness;
    }

    public boolean isSlippery() {
        return slippery;
    }

    public boolean isWindy() {
        return windy;
    }
}
