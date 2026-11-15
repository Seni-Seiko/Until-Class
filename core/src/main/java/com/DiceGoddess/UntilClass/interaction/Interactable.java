
package com.DiceGoddess.UntilClass.interaction;

public interface Interactable {

    float getInteractionX();

    float getInteractionY();

    String getInteractionPrompt();

    boolean isVisible();

    void interact();
}
