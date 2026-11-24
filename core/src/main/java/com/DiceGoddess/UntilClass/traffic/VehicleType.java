package com.DiceGoddess.UntilClass.traffic;

// Every kind of vehicle, its colors (must match the file names), how big it is drawn and how fast it goes.
// Files: vehicles/vehicles_all_directions/<name>_<color>_<up|down|left|right>.png
public enum VehicleType {
    //           file name     size  speed  colors
    CAR(         "car",        1f,   1.0f,  "blue", "red", "white"),
    JEEPNEY(     "jeepney",    1f,   0.85f, "red", "teal"),
    MOTORCYCLE(  "motorcycle", 0.5f, 1.15f, "black", "blue", "red");   // drawn at half size

    private final String fileName;
    private final float drawScale;   // 1 = same scale as the map (2x the picture)
    private final float speedScale;  // x the lane's speed: 1 = lane speed, 0.85 = a bit slower, 1.15 = a bit faster
    private final String[] colors;

    VehicleType(String fileName, float drawScale, float speedScale, String... colors) {
        this.fileName = fileName;
        this.drawScale = drawScale;
        this.speedScale = speedScale;
        this.colors = colors;
    }

    public String getFileName() {
        return fileName;
    }

    public float getDrawScale() {
        return drawScale;
    }

    public float getSpeedScale() {
        return speedScale;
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
