package com.DiceGoddess.UntilClass;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

// Animated title background: sunny, then cloudy fades in, then rainy fades in, then it clears up
// back to sunny and loops.
// Each weather is 6 frames (ui/title_<weather>_0.png ... _5.png, converted from the GIFs) that loop.
public class TitleBackground {

    // ---- change these numbers to adjust the look ----
    private static final float FRAME_TIME = 0.15f;         // seconds per animation frame
    private static final int FRAME_COUNT = 6;              // frames per weather
    private static final float CLOUDY_FADE_START = 4f;     // cloudy goes from invisible...
    private static final float CLOUDY_FADE_END = 7f;       // ...to fully visible
    private static final float RAINY_FADE_START = 9f;      // rainy goes from invisible...
    private static final float RAINY_FADE_END = 12f;       // ...to fully visible
    private static final float CLEAR_FADE_START = 18f;     // rainy and cloudy fade back out...
    private static final float CLEAR_FADE_END = 21f;       // ...until it is sunny again
    private static final float LOOP_LENGTH = 21f;          // then everything starts over from 0
    // --------------------------------------------------

    private Texture[] sunny, cloudy, rainy;
    private float timer = 0f;        // time in the current weather loop (0 to LOOP_LENGTH)
    private float frameTimer = 0f;   // time for the frame animation (never resets, so frames don't jump)

    public TitleBackground() {
        sunny = loadFrames("ui/title_sunny");
        cloudy = loadFrames("ui/title_cloudy");
        rainy = loadFrames("ui/title_rainy");
    }

    private Texture[] loadFrames(String prefix) {
        Texture[] frames = new Texture[FRAME_COUNT];
        for (int i = 0; i < FRAME_COUNT; i++) {
            frames[i] = new Texture(prefix + "_" + i + ".png");
            frames[i].setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        }
        return frames;
    }

    // draws the background stretched to w x h. Call between batch.begin() and batch.end(), with blending on.
    public void render(SpriteBatch batch, float delta, float w, float h) {
        timer = (timer + delta) % LOOP_LENGTH;
        frameTimer += delta;
        int frame = (int) (frameTimer / FRAME_TIME) % FRAME_COUNT;

        float cloudyAlpha = fade(CLOUDY_FADE_START, CLOUDY_FADE_END) * clearing();
        float rainyAlpha = getRainAmount();

        batch.setColor(1f, 1f, 1f, 1f);
        batch.draw(sunny[frame], 0, 0, w, h);

        if (cloudyAlpha > 0f) {
            batch.setColor(1f, 1f, 1f, cloudyAlpha);
            batch.draw(cloudy[frame], 0, 0, w, h);
        }
        if (rainyAlpha > 0f) {
            batch.setColor(1f, 1f, 1f, rainyAlpha);
            batch.draw(rainy[frame], 0, 0, w, h);
        }
        batch.setColor(1f, 1f, 1f, 1f);
    }

    // 0 before start, 1 after end, smooth in between
    private float fade(float start, float end) {
        if (timer <= start) return 0f;
        if (timer >= end) return 1f;
        return (timer - start) / (end - start);
    }

    // 1 normally, going down to 0 while the weather clears up at the end of the loop
    private float clearing() {
        return 1f - fade(CLEAR_FADE_START, CLEAR_FADE_END);
    }

    // how rainy the background is right now, 0 to 1 (the title rain fades in and out with it)
    public float getRainAmount() {
        return fade(RAINY_FADE_START, RAINY_FADE_END) * clearing();
    }

    // start again from sunny
    public void reset() {
        timer = 0f;
        frameTimer = 0f;
    }

    public void dispose() {
        for (Texture t : sunny) t.dispose();
        for (Texture t : cloudy) t.dispose();
        for (Texture t : rainy) t.dispose();
    }
}
