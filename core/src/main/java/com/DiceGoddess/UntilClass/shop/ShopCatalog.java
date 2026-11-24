package com.DiceGoddess.UntilClass.shop;

import java.util.HashMap;
import java.util.Map;

// EVERY shop and what it sells lives here.
// The id must match the shop_id property on the rectangle in the Tiled "interactions" layer.
// To add a shop: add(new Shop("id", "TITLE", item(...), ...));
// To add an item: put another item("Name", "Description.", price, "ui/icon.png") in that shop's list.
// A shop screen fits 8 items (4 across, 2 down).
public class ShopCatalog {

    private static final Map<String, Shop> SHOPS = new HashMap<>();

    static {
        add(new Shop("sari_1", "ALING NENA'S STORE",
            item("Water", "Restores stamina when used.", 15, "ui/item_water.png"),
            item("Snack", "Stamina drains slower.", 12, "ui/item_snack.png"),
            item("Raincoat", "Take less damage from the storm.", 40, "ui/item_raincoat.png")
        ));

        add(new Shop("sari_2", "MANG TONYO'S STORE",
            item("Water", "Restores stamina when used.", 15, "ui/item_water.png"),
            item("Flashlight", "Lights up the dark.", 80, "ui/item_flashlight.png"),
            item("Radio", "Warns you about hazards.", 120, "ui/item_radio.png")
        ));

        add(new Shop("sari_3", "CORNER SARI-SARI",
            item("Snack", "Stamina drains slower.", 12, "ui/item_snack.png"),
            item("First Aid", "Restores safety when used.", 60, "ui/item_firstaid.png"),
            item("Whistle", "Call for help.", 20, "ui/item_whistle.png")
        ));

        add(new Shop("sari_5", "TINDAHAN NI LOLA",
            item("Water", "Restores stamina when used.", 15, "ui/item_water.png"),
            item("Snack", "Stamina drains slower.", 12, "ui/item_snack.png"),
            item("First Aid", "Restores safety when used.", 60, "ui/item_firstaid.png")
        ));

        add(new Shop("sari_4", "DALI",
            item("Water", "Restores stamina when used.", 15, "ui/item_water.png"),
            item("Snack", "Stamina drains slower.", 12, "ui/item_snack.png"),
            item("Raincoat", "Take less damage from the storm.", 40, "ui/item_raincoat.png")
        ));

        add(new Shop("sari_7", "O!SAVE",
            item("Water", "Restores stamina when used.", 15, "ui/item_water.png"),
            item("Snack", "Stamina drains slower.", 12, "ui/item_snack.png"),
            item("Flashlight", "Lights up the dark.", 80, "ui/item_flashlight.png")
        ));

        add(new Shop("sari_8", "7/11",
            item("Water", "Restores stamina when used.", 15, "ui/item_water.png"),
            item("Snack", "Stamina drains slower.", 12, "ui/item_snack.png"),
            item("First Aid", "Restores safety when used.", 60, "ui/item_firstaid.png"),
            item("Raincoat", "Take less damage from the storm.", 40, "ui/item_raincoat.png")
        ));

        add(new Shop("sari_9", "CORNER VARIETY",
            item("Snack", "Stamina drains slower.", 12, "ui/item_snack.png"),
            item("Whistle", "Call for help.", 20, "ui/item_whistle.png"),
            item("Radio", "Warns you about hazards.", 120, "ui/item_radio.png")
        ));

        add(new Shop("sari_11", "SUKI STORE",
            item("Water", "Restores stamina when used.", 15, "ui/item_water.png"),
            item("Snack", "Stamina drains slower.", 12, "ui/item_snack.png")
        ));

        // market vendors (NPCs on the Tiled "npcs" layer, shop_id property)
        add(new Shop("market_1", "FRUIT STAND",
            item("Water", "Restores stamina when used.", 15, "ui/item_water.png"),
            item("Snack", "Stamina drains slower.", 12, "ui/item_snack.png")
        ));

        add(new Shop("market_veg_1", "VEGGIE STAND",
            item("Water", "Restores stamina when used.", 15, "ui/item_water.png"),
            item("Snack", "Stamina drains slower.", 12, "ui/item_snack.png")
        ));

        add(new Shop("sari_6", "KANTO STORE",
            item("Raincoat", "Take less damage from the storm.", 40, "ui/item_raincoat.png"),
            item("Flashlight", "Lights up the dark.", 80, "ui/item_flashlight.png"),
            item("Whistle", "Call for help.", 20, "ui/item_whistle.png")
        ));
    }

    // returns null if there is no shop with this id (spaces at the ends are ignored, "sari_8 " = "sari_8")
    public static Shop get(String shopId) {
        return shopId == null ? null : SHOPS.get(shopId.trim());
    }

    private static void add(Shop shop) {
        SHOPS.put(shop.id, shop);
    }

    private static ShopItem item(String name, String description, int price, String iconPath) {
        return new ShopItem(name, description, price, iconPath);
    }
}
