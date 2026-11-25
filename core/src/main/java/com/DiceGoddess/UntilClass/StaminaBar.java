package com.DiceGoddess.UntilClass;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;

// Stamina bar drawn from ui/stamina_bar.png (the frame + lightning icon).
// The green area of the picture is redrawn each frame so it shrinks and changes color as stamina drops.
public class StaminaBar {

    // ---- the green area inside stamina_bar.png, in image pixels (x from the left, y from the TOP) ----
    // change these if you redraw the picture and the green area moves
    private static final int FILL_X = 37;
    private static final int FILL_Y = 10;
    private static final int FILL_W = 177;   // pixels 37..213
    private static final int FILL_H = 19;    // pixels 10..28

    // ---- change these to adjust the look ----
    private static final float SIZE = 1f;          // 1 = the picture's real size (225 x 40) on a 1280x720 screen
    private static final float MARGIN = 20f;       // gap from the top-left corner of the screen
    private static final float FLICKER_TIME = 0.25f;

    private static final Color FULL = Color.valueOf("5EA93C");   // same green as the picture
    private static final Color MID = Color.valueOf("E8C547");
    private static final Color LOW = Color.valueOf("E8893A");
    private static final Color EMPTY_LOW = Color.valueOf("D9473A");
    private static final Color EMPTY = Color.valueOf("2B2B2B");  // the drained part of the bar

    private final Texture texture;
    private float flickerTimer = 0f;
    private boolean flickerVisible = true;

    public StaminaBar() {
        texture = new Texture("ui/stamina_bar.png");
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
    }

    // where the bar was last drawn (screen pixels), so other HUD parts can sit next to it
    private float lastRight, lastY, lastHeight;
    private float lastFillX, lastFillW, lastFillMidY;   // the coloured part, for the number on top
    private final GlyphLayout numberLayout = new GlyphLayout();

    public float getRight() {
        return lastRight;
    }

    public float getY() {
        return lastY;
    }

    public float getHeight() {
        return lastHeight;
    }

    public void draw(SpriteBatch batch, ShapeRenderer shape, Player player) {
        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();
        float scale = Math.min(screenWidth / 1280f, screenHeight / 720f) * SIZE;

        float width = texture.getWidth() * scale;
        float height = texture.getHeight() * scale;
        float x = MARGIN * scale;
        float y = screenHeight - height - MARGIN * scale;
        lastRight = x + width;
        lastY = y;
        lastHeight = height;

        float percentage = player.getStamina() / player.getMaxStamina();
        percentage = Math.max(0f, Math.min(1f, percentage));

        updateFlicker(player.isExhausted());

        Matrix4 screen = new Matrix4().setToOrtho2D(0, 0, screenWidth, screenHeight);

        // 1. the picture: frame, icon and (full) green bar
        Matrix4 oldBatch = new Matrix4(batch.getProjectionMatrix());
        batch.setProjectionMatrix(screen);
        batch.begin();
        batch.draw(texture, x, y, width, height);
        batch.end();
        batch.setProjectionMatrix(oldBatch);

        // 2. paint over the green area: colored part for the stamina left, dark part for what is used up
        // (the picture counts y from the top, the screen from the bottom)
        float fillX = x + FILL_X * scale;
        float fillY = y + (texture.getHeight() - FILL_Y - FILL_H) * scale;
        float fillW = FILL_W * scale;
        float fillH = FILL_H * scale;
        float filledW = fillW * percentage;

        Matrix4 oldShape = new Matrix4(shape.getProjectionMatrix());
        shape.setProjectionMatrix(screen);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shape.begin(ShapeRenderer.ShapeType.Filled);

        shape.setColor(EMPTY);
        shape.rect(fillX + filledW, fillY, fillW - filledW, fillH);

        if (flickerVisible) {
            shape.setColor(colorFor(percentage));
            shape.rect(fillX, fillY, filledW, fillH);
        } else {
            shape.setColor(EMPTY);
            shape.rect(fillX, fillY, filledW, fillH);
        }

        shape.end();
        shape.setProjectionMatrix(oldShape);

        lastFillX = fillX;
        lastFillW = fillW;
        lastFillMidY = fillY + fillH / 2f;
    }

    // the stamina as numbers ("73.4 / 100") in the middle of the bar. Call after draw().
    public void drawNumber(SpriteBatch batch, BitmapFont font, Player player) {
        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();
        String text = String.format("%.1f / %d", Math.max(0f, player.getStamina()), Math.round(player.getMaxStamina()));
        numberLayout.setText(font, text);

        Matrix4 oldBatch = new Matrix4(batch.getProjectionMatrix());
        batch.setProjectionMatrix(new Matrix4().setToOrtho2D(0, 0, screenWidth, screenHeight));
        batch.begin();
        font.setColor(Color.WHITE);
        font.draw(batch, text, lastFillX + (lastFillW - numberLayout.width) / 2f, lastFillMidY + numberLayout.height / 2f);
        batch.end();
        batch.setProjectionMatrix(oldBatch);
    }

    // exhausted = the filled part blinks
    private void updateFlicker(boolean exhausted) {
        if (exhausted) {
            flickerTimer += Gdx.graphics.getDeltaTime();
            if (flickerTimer >= FLICKER_TIME) {
                flickerTimer = 0f;
                flickerVisible = !flickerVisible;
            }
        } else {
            flickerTimer = 0f;
            flickerVisible = true;
        }
    }

    private Color colorFor(float percentage) {
        if (percentage > 0.75f) return FULL;
        if (percentage > 0.50f) return MID;
        if (percentage > 0.25f) return LOW;
        return EMPTY_LOW;
    }

    public void dispose() {
        texture.dispose();
    }
}
