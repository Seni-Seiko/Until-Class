package com.DiceGoddess.UntilClass;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;

// Fullscreen on / off: the GRAPHICS tab in Options and the F11 key both use this.
// On  = a borderless window as big as the screen.
// Off = windowed fullscreen: a normal window (title bar, taskbar still showing) maximized to fill the screen,
//       the same as how the game starts.
// The choice is saved, so the game opens the same way next time.
public final class ScreenMode {

    private static final String PREFS_NAME = "UntilClass";   // same file as the volumes (see SoundManager)
    private static final String KEY = "fullscreen";
    private static final int WINDOW_W = 1280, WINDOW_H = 720;

    private static boolean fullscreen = false;

    // set by the desktop launcher: maximizes the window (the core code can't reach the desktop window itself).
    // Not set (e.g. Android): turning fullscreen off just gives a 1280x720 window.
    public static Runnable maximize;

    private ScreenMode() {
    }

    // call once at startup: goes fullscreen if that was saved last time
    // (otherwise the window stays as the launcher made it)
    public static void load() {
        fullscreen = prefs().getBoolean(KEY, false);
        if (fullscreen) apply();
    }

    public static boolean isFullscreen() {
        return fullscreen;
    }

    public static void toggle() {
        set(!fullscreen);
    }

    public static void set(boolean on) {
        if (on == fullscreen) return;
        fullscreen = on;
        apply();
        Preferences p = prefs();
        p.putBoolean(KEY, fullscreen);
        p.flush();
    }

    private static void apply() {
        if (fullscreen) {
            Gdx.graphics.setUndecorated(true);
            Gdx.graphics.setWindowedMode(Gdx.graphics.getDisplayMode().width, Gdx.graphics.getDisplayMode().height);
        } else {
            Gdx.graphics.setUndecorated(false);
            Gdx.graphics.setWindowedMode(WINDOW_W, WINDOW_H);
            if (maximize != null) maximize.run();   // windowed fullscreen: fill the screen, keep the title bar
        }
    }

    private static Preferences prefs() {
        return Gdx.app.getPreferences(PREFS_NAME);
    }
}
