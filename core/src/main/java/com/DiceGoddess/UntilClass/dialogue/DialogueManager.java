
package com.DiceGoddess.UntilClass.dialogue;

public class DialogueManager {

    private boolean active;
    private String speaker;
    private String text;

    public void startDialogue(String speaker, String text) {
        this.speaker = speaker;
        this.text = text;
        active = true;
    }

    public void closeDialogue() {
        active = false;
    }

    public boolean isActive() {
        return active;
    }

    public String getSpeaker() {
        return speaker;
    }

    public String getText() {
        return text;
    }
}
