package com.DiceGoddess.UntilClass;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

// Looping splash drawn at the player's feet while they stand in water.
// Real art: put a horizontal strip at sprites/splash.png (all frames the same width, side by side)
// and set FRAME_COUNT. Without that file, a simple blue ripple is drawn instead.
public class SplashEffect {

    private static final String ART_PATH = "sprites/splash.png";
    private static final int FRAME_COUNT = 4;             // frames in splash.png
    private static final float FRAME_TIME = 0.12f;        // seconds per frame
    private static final float DRAW_WIDTH = 48f;          // size on the map, in game units
    private static final float DRAW_HEIGHT = 24f;
    private static final float OFFSET_Y = -8f;            // move the splash up (+) or down (-) from the feet

    private final Texture texture;
    private final Animation<TextureRegion> animation;
    private float stateTime = 0f;

    public SplashEffect() {
        FileHandle art = Gdx.files.internal(ART_PATH);
        if (art.exists()) {
            texture = new Texture(art);
            int frameWidth = texture.getWidth() / FRAME_COUNT;
            TextureRegion[] frames = TextureRegion.split(texture, frameWidth, texture.getHeight())[0];
            animation = new Animation<>(FRAME_TIME, frames);
        } else {
            texture = makePlaceholder();
            animation = new Animation<>(FRAME_TIME, TextureRegion.split(texture, 24, 12)[0]);
        }
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
    }

    public void update(float delta) {
        stateTime += delta;
    }

    // feetX = middle of the feet, feetY = bottom of the feet; call between batch.begin() and batch.end()
    public void draw(SpriteBatch batch, float feetX, float feetY) {
        TextureRegion frame = animation.getKeyFrame(stateTime, true);
        batch.draw(frame, feetX - DRAW_WIDTH / 2f, feetY + OFFSET_Y, DRAW_WIDTH, DRAW_HEIGHT);
    }

    // 4 frames of 24x12: a ripple ring that widens and fades, with two droplets
    private static Texture makePlaceholder() {
        int fw = 24, fh = 12;
        Pixmap p = new Pixmap(fw * 4, fh, Pixmap.Format.RGBA8888);
        p.setColor(0, 0, 0, 0);
        p.fill();
        for (int f = 0; f < 4; f++) {
            int cx = f * fw + fw / 2;
            int cy = fh / 2 + 1;
            float alpha = 0.9f - f * 0.18f;

            // ripple ring (an ellipse outline), wider each frame
            int rx = 5 + f * 2, ry = 2 + f;
            p.setColor(0.75f, 0.9f, 1f, alpha);
            for (int a = 0; a < 360; a += 6) {
                double t = Math.toRadians(a);
                p.drawPixel(cx + (int) Math.round(Math.cos(t) * rx), cy + (int) Math.round(Math.sin(t) * ry));
            }

            // droplets jumping up and falling back
            int lift = new int[]{3, 5, 4, 1}[f];
            p.setColor(0.85f, 0.95f, 1f, alpha);
            p.fillRectangle(cx - 6, cy - ry - lift, 2, 2);
            p.fillRectangle(cx + 5, cy - ry - lift + 1, 2, 2);
        }
        Texture t = new Texture(p);
        p.dispose();
        return t;
    }

    public void dispose() {
        texture.dispose();
    }
}
