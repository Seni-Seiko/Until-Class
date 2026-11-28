package com.DiceGoddess.UntilClass;

import java.util.ArrayList;

// Things the whole game needs to remember, shared between screens.
public class GameState {
    public static final int BAG_SIZE = 5;

    public int day = 1;
    public boolean isFemale = false;
    public ArrayList<Item> bag = new ArrayList<>();
    public int money = 0;           // pesos; carries over to the next day
    public int moneySpentToday = 0; // for the results screen

    // ---- today's record, for the results screen (cleared every morning by newDay()) ----
    public String arrivalTime = "";      // e.g. "7:24 AM", empty until the day's goal is reached
    public boolean arrivedLate = false;
    public int staminaLeftPercent = 100;
    public int carHits = 0;
    public int jeepneyRides = 0;
    public ArrayList<String> riskLog = new ArrayList<>();   // e.g. "7:12 AM  Hit by a car"

    public void newDay() {
        moneySpentToday = 0;
        arrivalTime = "";
        arrivedLate = false;
        staminaLeftPercent = 100;
        carHits = 0;
        jeepneyRides = 0;
        riskLog.clear();
        itemsHelped.clear();
    }

    // something risky happened (time = the clock, e.g. "7:12 AM")
    public void addRisk(String time, String what) {
        riskLog.add(time + "  " + what);
        allRisks.add("D" + day + " " + time + "  " + what);
    }

    // ---- the whole game, for the summary after the last day (cleared by newGame()) ----
    public enum Ending { STAYED_HOME, TURNED_BACK, WENT_TO_SCHOOL }

    public final ArrayList<String> allRisks = new ArrayList<>();   // "D3 6:56 AM  Walked into floodwater"
    public final java.util.LinkedHashSet<String> allItemsHelped = new java.util.LinkedHashSet<>();
    public int daysAtSchool = 0;     // days the player reached school
    public int daysOnTime = 0;       // ...and of those, on time
    public int totalSpent = 0;
    public int totalCarHits = 0;
    public Ending ending = Ending.STAYED_HOME;   // how the last day ended
    public boolean ownsRadio = false;   // bought one: from then on it can be packed in the go-bag every morning

    public void newGame() {
        ownsRadio = false;
        allRisks.clear();
        allItemsHelped.clear();
        daysAtSchool = 0;
        daysOnTime = 0;
        totalSpent = 0;
        totalCarHits = 0;
        ending = Ending.STAYED_HOME;
    }

    // a day is over: add it to the totals. wentHome = the day ended by turning back home (Day 5)
    public void endDay(boolean wentHome) {
        totalSpent += moneySpentToday;
        totalCarHits += carHits;
        allItemsHelped.addAll(itemsHelped);
        boolean atSchool = !arrivalTime.isEmpty() && !wentHome;
        if (atSchool) {
            daysAtSchool++;
            if (!arrivedLate) daysOnTime++;
        }
        ending = wentHome ? Ending.TURNED_BACK : atSchool ? Ending.WENT_TO_SCHOOL : Ending.STAYED_HOME;
    }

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

    // put an item in the bag (Go-Bag screen). returns false if the bag is full or one is already packed
    public boolean pack(Item item) {
        if (bag.size() >= BAG_SIZE || has(item.name)) return false;
        bag.add(item);
        return true;
    }

    // take one item with this name out of the bag (works for bought copies too)
    public void unpack(Item item) {
        for (int i = 0; i < bag.size(); i++) {
            if (bag.get(i).name.equals(item.name)) {
                bag.remove(i);
                return;
            }
        }
    }

    public boolean isPacked(Item item) {
        return has(item.name);
    }

    // items that helped today, for the results screen (e.g. "Water", "Raincoat")
    public java.util.LinkedHashSet<String> itemsHelped = new java.util.LinkedHashSet<>();

    // is an item with this name in the bag? e.g. has("School ID")
    public boolean has(String name) {
        for (Item item : bag) {
            if (item.name.equals(name)) return true;
        }
        return false;
    }
}
