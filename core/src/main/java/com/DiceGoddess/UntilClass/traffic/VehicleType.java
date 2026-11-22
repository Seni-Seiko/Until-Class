package com.DiceGoddess.UntilClass.traffic;

// Every kind of vehicle, its colors (must match the file names) and how big it is drawn.
// Files: vehicles/vehicles_all_directions/<name>_<color>_<up|down|left|right>.png
public enum VehicleType {
    CAR("car", 1f, "blue", "red", "white"),
    JEEPNEY("jeepney", 1f, "red", "teal"),
    MOTORCYCLE("motorcycle", 0.5f, "black", "blue", "red");   // drawn at half size

    private final String fileName;
    private final float drawScale;   // 1 = same scale as the map (2x the picture)
    private final String[] colors;

    VehicleType(String fileName, float drawScale, String... colors) {
        this.fileName = fileName;
        this.drawScale = drawScale;
        this.colors = colors;
    }

    public String getFileName() {
        return fileName;
    }

    public float getDrawScale() {
        return drawScale;
    }

    public String[] getColors() {
        return colors;
    }

    // the VehicleType for a Tiled name like "car" (any capitalisation), or null
    public static VehicleType fromName(String name) {
        for (VehicleType type : values()) {
            if (type.fileName.equalsIgnoreCase(name.trim())) return type;
        }
        return null;
    }
}
