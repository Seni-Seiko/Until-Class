
package com.DiceGoddess.UntilClass.interaction;

import com.DiceGoddess.UntilClass.Player;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import java.util.ArrayList;

public class TileTriggerManager {

    private ArrayList<TileTrigger> triggers = new ArrayList<>();

    public void addTrigger(TileTrigger trigger) {
        triggers.add(trigger);
    }

    public void update(Player player) {
        for (TileTrigger trigger : triggers) {
            trigger.update(player);
        }
    }

    public void draw(ShapeRenderer shape, boolean debugMode) {
        for (TileTrigger trigger : triggers) {

            float x = trigger.getTileX() * 64f;
            float y = trigger.getTileY() * 64f;

            if (trigger.isVisible()) {
                shape.setColor(Color.GREEN);
                shape.circle(x + 32f, y + 32f, 10f);
            } else if (debugMode) {
                shape.setColor(new Color(0f, 0.7f, 1f, 0.35f));
                shape.rect(x, y, 64f, 64f);
            }
        }
    }
}
