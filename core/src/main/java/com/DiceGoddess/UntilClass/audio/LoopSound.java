package com.DiceGoddess.UntilClass.audio;

// Sounds that play while something is going on (walking in water, rain, music...).
// They fade out when nothing asks for them anymore.
// repeat = true:  loops forever while asked for (rain, music)
// repeat = false: plays once from the start each time it is asked for again, then stays quiet
// To add one: put the file in assets/audio/ and add a line here.
public enum LoopSound {
    // music = true: follows the MUSIC slider in Options, false: follows the SFX slider
    //           file                                volume  repeat  music
    WATER(       "audio/sfx/water_fall.mp3",         0.5f,   false,  false),  // once per step into the water
    WATER_STEPS( "audio/sfx/walking_on_water.mp3",   0.5f,   true,   false),  // loops while walking in water, after WATER
    MENU_MUSIC(  "audio/sfx/bg_music_1.mp3",         0.6f,   true,   true),   // title screen and pause menu
    MAP_MUSIC(   "audio/music/view_map.wav",         0.6f,   true,   true),   // while the full map (M) is open
    ADVISORY(    "audio/sfx/waether_advisory.mp3",   0.9f,   true,   true),   // while the weather advisory screen is up
    RAIN(        "audio/sfx/rain_loopable.mp3",      0.3f,   true,   false),  // rainy days, loops quietly under everything
    WIND(        "audio/sfx/wind.mp3",               0.3f,   true,   false),  // windy days (Day 4, and the Day 5 storm)
    ENDING_SUMMARY("audio/sfx/ending_summary.mp3",   0.8f,   false,  true),   // the summary after the last day, once
    CAR_START(   "audio/sfx/car_start.mp3",          0.8f,   false,  false),  // the jeepney sets off: the ride screen waits for it to end
    END_MUSIC(   "audio/music/end_music.mp3",        0.6f,   true,   true),   // after ENDING_SUMMARY, and on the end screen

    // the "DAY N" loading screen before each day: plays once
    DAY1_LOADING("audio/music/day1_loading_screen.mp3", 0.8f, false, true),
    DAY2_LOADING("audio/music/day2_loading_screen.mp3", 0.8f, false, true),
    DAY3_LOADING("audio/music/day3_loading_screen.mp3", 0.8f, false, true),
    DAY4_LOADING("audio/music/day4_loading_screen.mp3", 0.8f, false, true),
    DAY5_LOADING("audio/music/day5_loading_screen.mp3", 0.8f, false, true),

    // music while playing on the map, a different one each day (missing ones are skipped: no music that day)
    DAY1_GAME(   "audio/music/day1music.mp3",        0.25f,  true,   true),   // half the other days' volume, so it stays in the background
    DAY2_GAME(   "audio/music/day2_game_music.mp3",  0.5f,   true,   true),
    DAY3_GAME(   "audio/music/day3_game_music.mp3",  0.5f,   true,   true),
    DAY4_GAME(   "audio/music/day4_game_music.mp3",  0.5f,   true,   true),
    DAY5_GAME(   "audio/music/day5_game_music.mp3",  0.5f,   true,   true);
    // (a .ogg or .mp3 with the same name works too, e.g. view_map.ogg, so big .wav files can be swapped;
    //  a space instead of an underscore works too, e.g. "day2_loading screen.mp3")

    private static final LoopSound[] LOADING = {DAY1_LOADING, DAY2_LOADING, DAY3_LOADING, DAY4_LOADING, DAY5_LOADING};
    private static final LoopSound[] GAME = {DAY1_GAME, DAY2_GAME, DAY3_GAME, DAY4_GAME, DAY5_GAME};

    // the loading screen music for a day (days past the list use the last one)
    public static LoopSound loading(int day) {
        return LOADING[Math.max(1, Math.min(day, LOADING.length)) - 1];
    }

    // the map music for a day (days past the list use the last one)
    public static LoopSound game(int day) {
        return GAME[Math.max(1, Math.min(day, GAME.length)) - 1];
    }

    private final String path;
    private final float volume;
    private final boolean repeat;
    private final boolean music;

    LoopSound(String path, float volume, boolean repeat, boolean music) {
        this.path = path;
        this.volume = volume;
        this.repeat = repeat;
        this.music = music;
    }

    public boolean isMusic() {
        return music;
    }

    public String getPath() {
        return path;
    }

    public float getVolume() {
        return volume;
    }

    public boolean isRepeat() {
        return repeat;
    }
}
