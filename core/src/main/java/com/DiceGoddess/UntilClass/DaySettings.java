package com.DiceGoddess.UntilClass;

import com.DiceGoddess.UntilClass.world.Weather;

// Everything that is different about each day, in one place.
// Class always starts at 7:30 (CLASS_START in UntilClassGame). Each start time is set so the SAFE
// route (around that day's floods and fallen branch) arrives a few minutes before class.
public class DaySettings {

    // how the jeepneys run that day
    public enum Jeepneys {
        RUNNING,     // normal
        DELAYED,     // you wait longer for one (rain)
        REROUTED,    // flooded roads: only the stops in OPEN_STOPS have trips (the others are closed)
        NONE,        // no jeepney comes (drivers avoid the roads)
        SUSPENDED    // official advisory: no trips
    }

    private static final DaySettings[] DAYS = {
        null,
        //               start          spawn point (Tiled "objects")  money  weather              jeepneys
        new DaySettings(6 * 60,        "player_spawn",                50,    Weather.CLEAR,       Jeepneys.RUNNING),    // Day 1
        new DaySettings(6 * 60,        "spawn_market",                60,    Weather.LIGHT_RAIN,  Jeepneys.DELAYED),    // Day 2: longest walk + shopping
        new DaySettings(6 * 60,        "spawn_lola",                  40,    Weather.HEAVY_RAIN,  Jeepneys.REROUTED),   // Day 3: flood near Lola's
        new DaySettings(6 * 60,        "player_spawn",                30,    Weather.WIND,        Jeepneys.NONE),       // Day 4: fallen branch detour
        new DaySettings(6 * 60,        "player_spawn",                30,    Weather.SEVERE,      Jeepneys.SUSPENDED),  // Day 5: stay home or turn back
    };

    private final int startMinute;   // minutes after midnight, e.g. 6 * 60 + 45 = 6:45 AM
    private final String spawn;
    private final int money;         // given in the morning, added to what is left
    private final Weather weather;
    private final Jeepneys jeepneys;

    private DaySettings(int startMinute, String spawn, int money, Weather weather, Jeepneys jeepneys) {
        this.startMinute = startMinute;
        this.spawn = spawn;
        this.money = money;
        this.weather = weather;
        this.jeepneys = jeepneys;
    }

    public Jeepneys getJeepneys() {
        return jeepneys;
    }

    // which jeepney stops still have trips, by their object ID in Tiled (click a stop in Tiled: "ID" in Properties).
    // null = every stop. The other stops show "FLOODED - no trips" and can't be ridden to or from.
    private static final int[][] OPEN_STOPS = {
        null,
        null,                       // Day 1
        null,                       // Day 2
        {1121, 1122, 1138},         // Day 3: flooded roads, only these stops are open
        null,                       // Day 4 (no jeepneys anyway)
        null,                       // Day 5 (suspended anyway)
    };

    // does this stop have trips today?
    public static boolean isStopOpen(int day, int stopId) {
        int d = Math.max(1, Math.min(day, OPEN_STOPS.length - 1));
        int[] open = OPEN_STOPS[d];
        if (open == null) return true;
        for (int id : open) if (id == stopId) return true;
        return false;
    }

    // settings for a day; days after the last one use the last day's settings
    public static DaySettings get(int day) {
        if (day < 1) day = 1;
        return DAYS[Math.min(day, DAYS.length - 1)];
    }

    public int getStartMinute() {
        return startMinute;
    }

    public String getSpawn() {
        return spawn;
    }

    public int getMoney() {
        return money;
    }

    public Weather getWeather() {
        return weather;
    }
}
