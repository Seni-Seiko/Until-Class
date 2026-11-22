package com.DiceGoddess.UntilClass.traffic;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;

import java.util.ArrayList;
import java.util.HashMap;

// Loads every vehicle picture once and hands out the right one for a type, color and direction.
public class VehicleArt {

    private static final String FOLDER = "vehicles/vehicles_all_directions/";

    private final HashMap<String, Texture> textures = new HashMap<>();
    private final ArrayList<String> missing = new ArrayList<>();

    public VehicleArt() {
        for (VehicleType type : VehicleType.values()) {
            for (String color : type.getColors()) {
                for (Direction dir : Direction.values()) {
                    String path = FOLDER + type.getFileName() + "_" + color + "_" + dir.getFileSuffix() + ".png";
                    if (!Gdx.files.internal(path).exists()) {
                        missing.add(path);
                        continue;
                    }
                    Texture t = new Texture(path);
                    t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
                    textures.put(key(type, color, dir), t);
                }
            }
        }
        Gdx.app.log("Traffic", "Vehicle pictures loaded: " + textures.size()
            + (missing.isEmpty() ? "" : ", missing: " + missing));
    }

    // the picture, or null if that file is missing
    public Texture get(VehicleType type, String color, Direction dir) {
        return textures.get(key(type, color, dir));
    }

    private static String key(VehicleType type, String color, Direction dir) {
        return type.getFileName() + "_" + color + "_" + dir.getFileSuffix();
    }

    public void dispose() {
        for (Texture t : textures.values()) t.dispose();
        textures.clear();
    }
}
