package com.DiceGoddess.UntilClass;

import java.util.LinkedHashMap;
import java.util.Map;

// EVERY item in the game, in one place: its name, what it does, its picture, and whether you use it
// with a key or it works by itself. The Go-Bag screen, the shops and the inventory all use this list.
// What each item actually does is in UntilClassGame (useItem and the "item effects" part).
public class ItemCatalog {

    public static final String SCHOOL_ID = "School ID";
    public static final String WATER = "Water";
    public static final String SNACK = "Snack";
    public static final String UMBRELLA = "Umbrella";
    public static final String RAINCOAT = "Raincoat";
    public static final String FIRST_AID = "First Aid";
    public static final String RADIO = "Radio";
    public static final String FLASHLIGHT = "Flashlight";

    private static final Map<String, Item> ITEMS = new LinkedHashMap<>();

    static {
        //   name        description                                                        picture                     required  use with F
        add(SCHOOL_ID,  "You need it to enter school.",                                     "ui/item_id.png",           true,     false);
        add(WATER,      "Press F to drink: gives back some stamina.",                       "ui/item_water.png",        false,    true);
        add(SNACK,      "Press F to eat: gives back a lot of stamina, but you stop to eat.", "ui/item_snack.png",       false,    true);
        add(UMBRELLA,   "Keeps you dry in the rain. Useless in strong wind!",               "ui/item_umbrella.png",     false,    false);
        add(RAINCOAT,   "Keeps you dry in rain AND wind, and your hands stay free.",         "ui/item_raincoat.png",    false,    false);
        add(FIRST_AID,  "Press F to treat yourself after getting hurt.",                    "ui/item_firstaid.png",     false,    true);
        add(RADIO,      "Weather news: shows floods and blocked roads on your map.",        "ui/item_radio.png",        false,    false);
        add(FLASHLIGHT, "Helps you see when the storm makes it dark.",                      "ui/item_flashlight.png",   false,    false);
    }

    private static void add(String name, String description, String icon, boolean required, boolean usable) {
        ITEMS.put(name, new Item(name, description, icon, required, usable));
    }

    // every item, in the order above (the Go-Bag screen shows them like this)
    public static Item[] all() {
        return ITEMS.values().toArray(new Item[0]);
    }

    // the item with this name (a new copy, so two Waters in the bag are two items), or null
    public static Item create(String name) {
        Item def = ITEMS.get(name);
        return def == null ? null : new Item(def.name, def.description, def.iconPath, def.required, def.active);
    }

    // the item's details without making a copy, or null
    public static Item get(String name) {
        return ITEMS.get(name);
    }
}
