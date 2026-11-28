package com.DiceGoddess.UntilClass;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

public class Rain {
    private float[] x, y, speed, length;
    private float width, height;

    public Rain(int count, float width, float height) {
        this.width = width;
        this.height = height;
        x = new float[count];
        y = new float[count];
        speed = new float[count];
        length = new float[count];
        for (int i = 0; i < count; i++) {
            x[i] = MathUtils.random(0f, width);
            y[i] = MathUtils.random(0f, height);
            speed[i] = MathUtils.random(600f, 900f);
            length[i] = MathUtils.random(12f, 28f);
        }
    }

    public void update(float delta) {
        for (int i = 0; i < x.length; i++) {
            y[i] -= speed[i] * delta;
            x[i] -= speed[i] * 0.1f * delta;
            if (y[i] < -length[i]) {
                y[i] = height + MathUtils.random(0f, 40f);
                x[i] = MathUtils.random(0f, width + 100f);
            }
        }
    }

    // call between shape.begin(Line) and shape.end()
    public void draw(ShapeRenderer shape) {
        draw(shape, 1f);
    }

    // amount = how much rain shows, 0 (none) to 1 (normal); used to fade the rain in
    public void draw(ShapeRenderer shape, float amount) {
        shape.setColor(0.8f, 0.9f, 1f, 0.45f * amount);
        for (int i = 0; i < x.length; i++) {
            shape.line(x[i], y[i], x[i] + length[i] * 0.1f, y[i] + length[i]);
        }
    }
}
