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
    RAIN(        "audio/sfx/rain.mp3",               0.5f,   true,   false);  // rainy days (add the file; until then it is skipped)
    // (a .ogg or .mp3 with the same name works too, e.g. view_map.ogg, so big .wav files can be swapped)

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
