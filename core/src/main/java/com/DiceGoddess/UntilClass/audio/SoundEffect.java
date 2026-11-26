package com.DiceGoddess.UntilClass.audio;

// Short one-shot sounds. To add one: put the file in assets/audio/sfx/ and add a line here.
public enum SoundEffect {
    //            file                              volume  cooldown (seconds before it can play again)
    CAR_HORN(     "audio/sfx/car_horn1.mp3",        0.7f,   3f),
    BUTTON_PRESS( "audio/sfx/button_press1.mp3",    0.8f,   0.05f),   // main menu buttons
    HIT_BY_CAR(   "audio/sfx/hit_by_car.wav",       0.9f,   1f),      // a vehicle hit the player
    TIME_LEFT(    "audio/sfx/time_left.wav",        0.8f,   1f),      // "10 minutes left!" reminders
    TIMES_UP(     "audio/sfx/late_to_school_times_up.wav", 0.9f, 1f),  // 7:30: class has started
    ARRIVED(      "audio/sfx/arrived_at_school.wav", 0.9f,  1f),      // reached school
    DIALOGUE(     "audio/sfx/dialogue_appear_ingame.wav", 0.7f, 0.1f), // a pop-up line appears while playing
    // cutscenes: a voice sound while a line types out (stops when the line is done), and the click to go on
    ANDREW_TALK(  "audio/sfx/andrew_talking_sound.mp3", 0.7f, 0f),
    LILY_TALK(    "audio/sfx/lily_talking_sound.mp3",   0.7f, 0f),
    OTHER_TALK(   "audio/sfx/other_characters_talking.mp3", 0.7f, 0f), // Mother, Lola, teacher, store owner...
    RADIO(        "audio/sfx/radio.mp3",            0.7f,   0f),      // cutscenes: the radio comes on (plays once)
    DIALOGUE_SKIP("audio/sfx/dialogue_skip.mp3",        0.7f,   0.05f),   // clicked / SPACE to skip or go on
    SLIP(         "audio/sfx/slip1.mp3",            0.9f,   0.5f),    // slipped on a wet road
    USED_ITEM(    "audio/sfx/used_item.mp3",        0.8f,   0.2f),    // drank Water, ate a Snack, used First Aid, the Radio
    PURCHASE(     "audio/sfx/power_big_ball.mp3",   0.8f,   0.05f),   // bought an item, or packed one in the go-bag
    MENU_OPEN(    "audio/sfx/menu_open.ogg",        0.8f,   0.1f),    // pressed E at a store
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
