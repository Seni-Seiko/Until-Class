package com.DiceGoddess.UntilClass.shop;

// One thing a shop sells. Just data, no logic.
public class ShopItem {
    public final String name;
    public final String description;
    public final int price;         // in pesos
    public final String iconPath;   // e.g. "ui/item_water.png"

    public ShopItem(String name, String description, int price, String iconPath) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.iconPath = iconPath;
    }
}
