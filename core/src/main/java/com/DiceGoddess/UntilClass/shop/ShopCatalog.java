package com.DiceGoddess.UntilClass.shop;

import com.DiceGoddess.UntilClass.Item;
import com.DiceGoddess.UntilClass.ItemCatalog;

import java.util.HashMap;
import java.util.Map;

// EVERY shop and what it sells lives here.
// The id must match the shop_id property on the rectangle in the Tiled "interactions" layer.
// To add a shop: add(new Shop("id", "TITLE", item(...), ...));
// To add an item: put another item("Name", price) in that shop's list. The name must be one in
// ItemCatalog (its description and picture come from there).
// A shop screen fits 8 items (4 across, 2 down).
public class ShopCatalog {

    private static final Map<String, Shop> SHOPS = new HashMap<>();

    static {
        add(new Shop("sari_1", "ALING NENA'S STORE",
            item("Water", 15),
            item("Snack", 12),
            item("Raincoat", 40)
        ));

        add(new Shop("sari_2", "MANG TONYO'S STORE",
            item("Water", 15),
            item("Flashlight", 80),
            item("Radio", 60)
        ));

        add(new Shop("sari_3", "CORNER SARI-SARI",
            item("Snack", 12),
            item("First Aid", 60),
            item("Umbrella", 35)
        ));

        add(new Shop("sari_5", "TINDAHAN NI LOLA",
            item("Water", 15),
            item("Snack", 12),
            item("First Aid", 60)
        ));

        add(new Shop("sari_4", "DALI",
            item("Water", 15),
            item("Snack", 12),
            item("Raincoat", 40)
        ));

        add(new Shop("sari_7", "O!SAVE",
            item("Water", 15),
            item("Snack", 12),
            item("Flashlight", 80)
        ));

        add(new Shop("sari_8", "7/11 CONVENIENCE STORE",
            item("Water", 15),
            item("Snack", 12),
            item("First Aid", 60),
            item("Raincoat", 40)
        ));

        add(new Shop("sari_9", "CORNER VARIETY",
            item("Snack", 12),
            item("Umbrella", 35),
            item("Radio", 60)
        ));

        add(new Shop("sari_11", "SUKI STORE",
            item("Water", 15),
            item("Snack", 12),
            item("Radio", 60)    // one of the stores closest to home, so the Radio is easy to find
        ));

        // market vendors (NPCs on the Tiled "npcs" layer, shop_id property)
        add(new Shop("market_1", "FRUIT STAND",
            item("Water", 15),
            item("Snack", 12)
        ));

        add(new Shop("market_veg_1", "VEGGIE STAND",
            item("Water", 15),
            item("Snack", 12)
        ));

        add(new Shop("sari_6", "KANTO STORE",
            item("Raincoat", 40),
            item("Flashlight", 80),
            item("Umbrella", 35)
        ));
    }

    // returns null if there is no shop with this id (spaces at the ends are ignored, "sari_8 " = "sari_8")
    public static Shop get(String shopId) {
        return shopId == null ? null : SHOPS.get(shopId.trim());
    }

    private static void add(Shop shop) {
        SHOPS.put(shop.id, shop);
    }

    // an item for sale: the description and picture come from ItemCatalog
    private static ShopItem item(String name, int price) {
        Item def = ItemCatalog.get(name);
        if (def == null) throw new IllegalArgumentException("ShopCatalog: '" + name + "' is not in ItemCatalog");
        return new ShopItem(name, def.description, price, def.iconPath);
    }
}
