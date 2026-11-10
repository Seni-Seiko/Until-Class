
package com.DiceGoddess.UntilClass;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;

public class StaminaBar {

    private static float flickerTimer = 0;
    private static boolean flickerVisible = true;

    public static void draw(ShapeRenderer shape, Player player) {
        float x = 20;
        float width = 220;
        float height = 16;
        float y = Gdx.graphics.getHeight() - height - 20;

        float percentage = player.getStamina() / player.getMaxStamina();
        percentage = Math.max(0, Math.min(1, percentage));

        boolean exhausted = player.isExhausted();

        if (exhausted) {
            flickerTimer += Gdx.graphics.getDeltaTime();

            if (flickerTimer >= 0.25f) {
                flickerTimer -= 0.25f;
                flickerVisible = !flickerVisible;
            }
        } else {
            flickerTimer = 0;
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

        Matrix4 oldProjection = shape.getProjectionMatrix().cpy();

        shape.setProjectionMatrix(new Matrix4().setToOrtho2D(
            0, 0,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        ));

        shape.begin(ShapeRenderer.ShapeType.Filled);

        shape.setColor(Color.DARK_GRAY);
        shape.rect(x, y, width, height);

        if (percentage > 0) {
            shape.setColor(barColor);
            shape.rect(x, y, width * percentage, height);
        }

        shape.end();

        shape.begin(ShapeRenderer.ShapeType.Line);

        if (exhausted) {
            shape.setColor(flickerVisible ? Color.RED : Color.WHITE);
        } else {
            shape.setColor(Color.WHITE);
        }

        shape.rect(x, y, width, height);

        shape.end();

        shape.setProjectionMatrix(oldProjection);
    }
}
