package com.DiceGoddess.UntilClass.world;

// Kinds of water the player can walk through, and how much each one slows them down.
// This is the one place to set water speeds.
// The name must match the "water" property on the shape in the Tiled "water_zones" layer.
public enum WaterType {
    SHALLOW("shallow", 0.55f),
    PUDDLE("puddle", 0.75f),   // rain puddles (flood_zones layer, depth = shallow): a little slower
    FLOOD("flood", 0.35f);     // deep floodwater (flood_zones layer, depth = deep): very slow and dangerous

    private final String tiledName;
    private final float speedMultiplier;

    WaterType(String tiledName, float speedMultiplier) {
        this.tiledName = tiledName;
        this.speedMultiplier = speedMultiplier;
    }

    public float getSpeedMultiplier() {
        return speedMultiplier;
    }

    // the WaterType for a Tiled "water" value (any capitalisation), or null if there is none
    public static WaterType fromTiledName(String name) {
        if (name == null) return null;
        for (WaterType type : values()) {
            if (type.tiledName.equalsIgnoreCase(name.trim())) return type;
        }
        return null;
    }
}
