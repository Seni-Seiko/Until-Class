
package com.DiceGoddess.UntilClass.interaction;

import com.DiceGoddess.UntilClass.dialogue.DialogueManager;

public class TestInteractable implements Interactable {

    private float x;
    private float y;
    private DialogueManager dialogueManager;
    private boolean visible;

    public TestInteractable(float x, float y, DialogueManager dialogueManager, boolean visible) {
        this.x = x;
        this.y = y;
        this.dialogueManager = dialogueManager;
        this.visible = visible;
    }

    @Override
    public float getInteractionX() {
        return x;
    }

    @Override
    public boolean isVisible() {
        return visible;
    }

    @Override
    public float getInteractionY() {
        return y;
    }

    @Override
    public String getInteractionPrompt() {
        return "E - Interact";
    }

    @Override
    public void interact() {
        dialogueManager.startDialogue(
            "Unknown",
            "Hey! This is a test dialogue. Welcome to Until Class!"
        );
    }
}
