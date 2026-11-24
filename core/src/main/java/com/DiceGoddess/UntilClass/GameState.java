package com.DiceGoddess.UntilClass;

import java.util.ArrayList;

// Things the whole game needs to remember, shared between screens.
public class GameState {
    public static final int BAG_SIZE = 4;

    public int day = 1;
    public boolean isFemale = false;
    public ArrayList<Item> bag = new ArrayList<>();
    public int money = 0;           // pesos; carries over to the next day
    public int moneySpentToday = 0; // for the results screen

    // pay for something. returns false (and pays nothing) if there isn't enough money
    public boolean spend(int amount) {
        if (amount > money) return false;
        money -= amount;
        moneySpentToday += amount;
        return true;
    }

    public boolean isBagFull() {
        return bag.size() >= BAG_SIZE;
    }

    // put an item in the bag. returns false if the bag is full or it is already packed
    public boolean pack(Item item) {
        if (bag.size() >= BAG_SIZE || bag.contains(item)) return false;
        bag.add(item);
        return true;
    }

    // take an item out of the bag
    public void unpack(Item item) {
        bag.remove(item);
    }

    public boolean isPacked(Item item) {
        return bag.contains(item);
    }

    // is an item with this name in the bag? e.g. has("School ID")
    public boolean has(String name) {
        for (Item item : bag) {
            if (item.name.equals(name)) return true;
        }
        return false;
    }
}
