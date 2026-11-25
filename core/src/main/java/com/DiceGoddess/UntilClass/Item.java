package com.DiceGoddess.UntilClass;

// One thing the player can pack in their go-bag. Just data, no logic.
public class Item {
    public String name;
    public String description;
    public String iconPath;   // e.g. "ui/item_water.png"
    public boolean required;  // true = must be packed before the day can start
    public boolean active;    // true = used by pressing a number key, false = works by itself (passive)
    public boolean on;        // for items you switch on and off (the Flashlight)

    public Item(String name, String description, String iconPath, boolean required, boolean active) {
        this.name = name;
        this.description = description;
        this.iconPath = iconPath;
        this.required = required;
        this.active = active;
    }
}
