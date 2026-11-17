package com.DiceGoddess.UntilClass;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;


public class StaminaBar {
    private static float flickerTimer = 0f;
    private static boolean flickerVisible = true;

    public static void draw(ShapeRenderer shape, Player player) {
        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();

        float scale = Math.min(screenWidth / 1280f, screenHeight / 720f);

        float x = 20f * scale;
        float width = 220f * scale;
        float height = 16f * scale;
        float margin = 20f * scale;
        float y = screenHeight - height - margin;

        float percentage = player.getStamina() / player.getMaxStamina();
        percentage = Math.max(0f, Math.min(1f, percentage));

        if (player.isExhausted()) {
            flickerTimer += Gdx.graphics.getDeltaTime();

            if (flickerTimer >= 0.25f) {
                flickerTimer = 0f;
                flickerVisible = !flickerVisible;
            }
        } else {
            flickerTimer = 0f;
            flickerVisible = true;
        }

        Color barColor;

        if (percentage > 0.75f) {
            barColor = Color.GREEN;
        } else if (percentage > 0.50f) {
            barColor = Color.YELLOW;
        } else if (percentage > 0.25f) {
            barColor = Color.ORANGE;
        } else {
            barColor = Color.RED;
        }

        Matrix4 oldProjection = new Matrix4(shape.getProjectionMatrix());
        shape.setProjectionMatrix(new Matrix4().setToOrtho2D(0, 0, screenWidth, screenHeight));

        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(Color.DARK_GRAY);
        shape.rect(x, y, width, height);

        shape.setColor(barColor);
        shape.rect(x, y, width * percentage, height);
        shape.end();

        shape.begin(ShapeRenderer.ShapeType.Line);

        if (player.isExhausted()) {
            shape.setColor(flickerVisible ? Color.RED : Color.WHITE);
        } else {
            shape.setColor(Color.WHITE);
        }

        shape.rect(x, y, width, height);
        shape.end();

        shape.setProjectionMatrix(oldProjection);
    }
}
