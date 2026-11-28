package com.DiceGoddess.UntilClass.shop;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// A shop: its name on screen and what it sells.
public class Shop {
    public final String id;
    public final String title;
    public final List<ShopItem> items;

    public Shop(String id, String title, ShopItem... items) {
        this.id = id;
        this.title = title;
        this.items = new ArrayList<>(Arrays.asList(items));
    }
}
