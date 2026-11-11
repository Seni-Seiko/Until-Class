
package com.DiceGoddess.UntilClass.interaction;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.DiceGoddess.UntilClass.Player;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import java.util.ArrayList;

public class InteractionManager {

    private ArrayList<Interactable> interactables = new ArrayList<>();
    private Interactable nearbyInteractable;

    private float interactionRange = 67f;

    public void update(Player player) {
        nearbyInteractable = null;

        float closestDistance = interactionRange;

        for (Interactable interactable : interactables) {

            float dx = interactable.getInteractionX() - player.getCoreX();
            float dy = interactable.getInteractionY() - player.getCoreY();

            float distance = (float) Math.sqrt(dx * dx + dy * dy);

            if (distance <= closestDistance) {
                closestDistance = distance;
                nearbyInteractable = interactable;
            }
        }

        if (nearbyInteractable != null &&
            Gdx.input.isKeyJustPressed(Input.Keys.E)) {

            nearbyInteractable.interact();
        }
    }

    public void draw(ShapeRenderer shape, boolean debugMode) {
        for (Interactable interactable : interactables) {

            if (interactable.isVisible()) {
                shape.setColor(Color.YELLOW);
                shape.circle(
                    interactable.getInteractionX(),
                    interactable.getInteractionY(),
                    10f
                );
            } else if (debugMode) {
                shape.setColor(Color.BLUE);
                shape.circle(
                    interactable.getInteractionX(),
                    interactable.getInteractionY(),
                    10f
                );
            }
        }
    }

    public void addInteractable(Interactable interactable) {
        interactables.add(interactable);
    }

    public Interactable getNearbyInteractable() {
        return nearbyInteractable;
    }
}
