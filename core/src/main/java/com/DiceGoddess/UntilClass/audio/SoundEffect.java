package com.DiceGoddess.UntilClass.audio;

// Short one-shot sounds. To add one: put the file in assets/audio/sfx/ and add a line here.
public enum SoundEffect {
    //            file                              volume  cooldown (seconds before it can play again)
    CAR_HORN(     "audio/sfx/car_horn1.mp3",        0.7f,   3f),
    BUTTON_PRESS( "audio/sfx/button_press1.mp3",    0.8f,   0.05f),   // main menu buttons
    HIT_BY_CAR(   "audio/sfx/hit_by_car.wav",       0.9f,   1f),      // a vehicle hit the player
    TIME_LEFT(    "audio/sfx/time_left.wav",        0.8f,   1f),      // "10 minutes left!" reminders
    TIMES_UP(     "audio/sfx/times_up.mp3",         0.9f,   1f),      // 7:30: class has started
    SLIP(         "audio/sfx/slip1.mp3",            0.9f,   0.5f),    // slipped on a wet road
    USED_ITEM(    "audio/sfx/used_item.mp3",        0.8f,   0.2f),    // drank Water, ate a Snack, used First Aid, the Radio
    HOVER(        "audio/sfx/hover.mp3",            0.6f,   0.03f),   // the mouse moved onto a menu button / choice
    FLASHLIGHT(   "audio/sfx/button_press_in_game2.wav", 0.8f, 0.1f); // flashlight switched on or off

    private final String path;
    private final float volume;
    private final float cooldown;

    SoundEffect(String path, float volume, float cooldown) {
        this.path = path;
        this.volume = volume;
        this.cooldown = cooldown;
    }

    public String getPath() {
        return path;
    }

    public float getVolume() {
        return volume;
    }

    public float getCooldown() {
        return cooldown;
    }
}
