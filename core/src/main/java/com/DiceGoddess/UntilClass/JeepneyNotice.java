package com.DiceGoddess.UntilClass;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.utils.Align;

// A banner in the same style as "SCHOOL STARTS AT 7:30" (ui/time_reminder3.png): cream box, purple frame,
// an icon on the left, a big dark line and a small red line. Used for "NO JEEPNEYS TODAY" (Day 4):
// a crossed-out jeepney. It is drawn in code, so the words can change without new art.
// Positions are in the 1280x720 screen, like the banner picture, and fitted to the window the same way.
public class JeepneyNotice {

    // ---- change these to adjust it ----
    private static final float SHOW_TIME = 4.5f;        // seconds on screen (same as the school banner)
    private static final float SLIDE = 20f;             // slides down this far as it appears
    private static final float BOX_W = 480f, BOX_H = 104f;
    private static final float BOX_TOP = 150f;          // from the top of the screen (same place as the school banner)
    private static final float ICON_W = 72f, ICON_H = 36f;
    // the colours of ui/time_reminder3.png
    private static final Color OUTLINE = new Color(0.12f, 0.12f, 0.16f, 1f);
    private static final Color PURPLE = new Color(0.36f, 0.25f, 0.55f, 1f);
    private static final Color PURPLE_LIGHT = new Color(0.48f, 0.36f, 0.66f, 1f);
    private static final Color CREAM = new Color(1f, 0.97f, 0.86f, 1f);
    private static final Color TITLE = new Color(0.18f, 0.13f, 0.31f, 1f);
    private static final Color RED = new Color(0.78f, 0.19f, 0.19f, 1f);
    // ------------------------------------

    private static final float SCREEN_W = 1280f, SCREEN_H = 720f;

    private final Texture white, jeepney;
    private final BitmapFont titleFont, subFont;
    private final GlyphLayout layout = new GlyphLayout();
    private String title = "", sub = "";
    private float delay = 0f;    // waits this long first (so it comes after the school banner)
    private float timer = 0f;    // seconds left on screen

    public JeepneyNotice() {
        Pixmap pixel = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixel.setColor(Color.WHITE);
        pixel.fill();
        white = new Texture(pixel);
        pixel.dispose();
        jeepney = new Texture("vehicles/vehicles_all_directions/jeepney_red_right.png");
        jeepney.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        titleFont = makeFont("fonts/menu.ttf", 22);
        subFont = makeFont("fonts/PixelOperator-Bold.ttf", 16);
    }

    private static BitmapFont makeFont(String path, int size) {
        FreeTypeFontGenerator gen = new FreeTypeFontGenerator(Gdx.files.internal(path));
        FreeTypeFontGenerator.FreeTypeFontParameter p = new FreeTypeFontGenerator.FreeTypeFontParameter();
        p.size = size;
        p.color = Color.WHITE;   // tinted with setColor when drawn
        p.minFilter = Texture.TextureFilter.Nearest;
        p.magFilter = Texture.TextureFilter.Nearest;
        BitmapFont font = gen.generateFont(p);
        gen.dispose();
        return font;
    }

    // show it after waiting `delay` seconds
    public void show(String title, String sub, float delay) {
        this.title = title;
        this.sub = sub;
        this.delay = delay;
        timer = SHOW_TIME;
    }

    public void hide() {
        timer = 0f;
        delay = 0f;
    }

    public void draw(SpriteBatch batch, float delta) {
        if (timer <= 0f) return;
        if (delay > 0f) {
            delay -= delta;
            return;
        }
        timer -= delta;
        float shown = SHOW_TIME - timer;
        float alpha = Math.max(0f, Math.min(1f, Math.min(shown / 0.3f, timer / 0.6f)));   // fades in, then out
        float slide = SLIDE * Math.max(0f, 1f - shown / 0.3f);

        // the 1280x720 screen, fitted into the window (like the banner pictures)
        float w = Gdx.graphics.getWidth(), h = Gdx.graphics.getHeight();
        float scale = Math.min(w / SCREEN_W, h / SCREEN_H);
        float offX = (w - SCREEN_W * scale) / 2f, offY = (h - SCREEN_H * scale) / 2f;
        batch.getProjectionMatrix().setToOrtho2D(-offX / scale, -offY / scale, w / scale, h / scale);

        float x = (SCREEN_W - BOX_W) / 2f;
        float y = SCREEN_H - BOX_TOP - BOX_H + slide;

        batch.begin();
        // frame: dark outline, purple band with a lighter inner line, dark line, cream inside
        rect(batch, OUTLINE, alpha, x, y, BOX_W, BOX_H);
        rect(batch, PURPLE, alpha, x + 4, y + 4, BOX_W - 8, BOX_H - 8);
        rect(batch, PURPLE_LIGHT, alpha, x + 6, y + 6, BOX_W - 12, BOX_H - 12);
        rect(batch, PURPLE, alpha, x + 8, y + 8, BOX_W - 16, BOX_H - 16);
        rect(batch, OUTLINE, alpha, x + 12, y + 12, BOX_W - 24, BOX_H - 24);
        rect(batch, CREAM, alpha, x + 15, y + 15, BOX_W - 30, BOX_H - 30);
        // the little dark dots in the corners
        float in = 20f, dot = 4f;
        rect(batch, OUTLINE, alpha, x + in, y + BOX_H - in - dot, dot, dot);
        rect(batch, OUTLINE, alpha, x + BOX_W - in - dot, y + BOX_H - in - dot, dot, dot);
        rect(batch, OUTLINE, alpha, x + in, y + in, dot, dot);
        rect(batch, OUTLINE, alpha, x + BOX_W - in - dot, y + in, dot, dot);

        // icon: the jeepney, crossed out in red
        float iconX = x + 34f, iconY = y + (BOX_H - ICON_H) / 2f;
        batch.setColor(1f, 1f, 1f, alpha);
        batch.draw(jeepney, iconX, iconY, ICON_W, ICON_H);
        float len = (float) Math.hypot(ICON_W, ICON_H) + 6f, thick = 6f;
        float angle = (float) Math.toDegrees(Math.atan2(ICON_H, ICON_W));
        float cx = iconX + ICON_W / 2f, cy = iconY + ICON_H / 2f;
        TextureRegion px = new TextureRegion(white);
        batch.setColor(RED.r, RED.g, RED.b, alpha);
        batch.draw(px, cx - len / 2f, cy - thick / 2f, len / 2f, thick / 2f, len, thick, 1f, 1f, angle);
        batch.draw(px, cx - len / 2f, cy - thick / 2f, len / 2f, thick / 2f, len, thick, 1f, 1f, -angle);
        batch.setColor(Color.WHITE);

        // words, right of the icon
        float textX = iconX + ICON_W + 22f, textW = x + BOX_W - 28f - textX;
        // the title shrinks if it would still be wider than the box (so it never crosses the border)
        layout.setText(titleFont, title);
        float fit = Math.min(1f, textW / Math.max(1f, layout.width));
        float oldX = titleFont.getData().scaleX, oldY = titleFont.getData().scaleY;
        titleFont.getData().setScale(oldX * fit, oldY * fit);
        titleFont.setColor(TITLE.r, TITLE.g, TITLE.b, alpha);
        titleFont.draw(batch, title, textX, y + BOX_H / 2f + 20f, textW, Align.left, false);
        titleFont.getData().setScale(oldX, oldY);
        // the red line: one line only, shrunk the same way if it is too long
        layout.setText(subFont, sub);
        float subFit = Math.min(1f, textW / Math.max(1f, layout.width));
        float subX = subFont.getData().scaleX, subY = subFont.getData().scaleY;
        subFont.getData().setScale(subX * subFit, subY * subFit);
        subFont.setColor(RED.r, RED.g, RED.b, alpha);
        subFont.draw(batch, sub, textX, y + BOX_H / 2f - 12f, textW, Align.left, false);
        subFont.getData().setScale(subX, subY);
        titleFont.setColor(Color.WHITE);
        subFont.setColor(Color.WHITE);
        batch.end();
    }

    private void rect(SpriteBatch batch, Color c, float alpha, float x, float y, float w, float h) {
        batch.setColor(c.r, c.g, c.b, alpha);
        batch.draw(white, x, y, w, h);
    }

    public void dispose() {
        white.dispose();
        jeepney.dispose();
        titleFont.dispose();
        subFont.dispose();
    }
}
