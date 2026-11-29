package com.DiceGoddess.UntilClass.story;

// One line of a story file (assets/story/dayN.txt), already understood.
//   bg: kitchen                 -> BACKGROUND (text = "kitchen")
//   Lily: Five more minutes...  -> SAY        (speaker = "Lily", text = the words)
//   prompt: Get to school.      -> PROMPT     (text = the objective shown during gameplay)
//   choice: A -> x | B -> y     -> CHOICE     (options = {"A","B"}, targets = {"x","y"})
//   -> day1_announcement        -> JUMP       (target = the scene to play next)
//   goal: home -> day5_ending   -> GOAL       (target = the scene that plays when the player gets home)
//   end_day                     -> END_DAY    (the day is over: go to the next day)
//   card: Later that evening... -> CARD       (black screen with this text in the middle: a time skip)
//   sound: shop_buy             -> SOUND      (plays that sound, a name from audio/SoundEffect.java)
public class StoryLine {

    public enum Type { BACKGROUND, SAY, PROMPT, CHOICE, JUMP, GOAL, END_DAY, CARD, SOUND }

    private final Type type;
    private final String speaker;
    private final String text;
    private final String target;
    private final String[] options;
    private final String[] targets;

    private StoryLine(Type type, String speaker, String text, String target, String[] options, String[] targets) {
        this.type = type;
        this.speaker = speaker;
        this.text = text;
        this.target = target;
        this.options = options;
        this.targets = targets;
    }

    public static StoryLine background(String name) {
        return new StoryLine(Type.BACKGROUND, null, name, null, null, null);
    }

    public static StoryLine say(String speaker, String text) {
        return new StoryLine(Type.SAY, speaker, text, null, null, null);
    }

    public static StoryLine prompt(String text) {
        return new StoryLine(Type.PROMPT, null, text, null, null, null);
    }

    public static StoryLine choice(String[] options, String[] targets) {
        return new StoryLine(Type.CHOICE, null, null, null, options, targets);
    }

    public static StoryLine jump(String target) {
        return new StoryLine(Type.JUMP, null, null, target, null, null);
    }

    public static StoryLine goal(String place, String target) {
        return new StoryLine(Type.GOAL, null, place, target, null, null);
    }

    public static StoryLine endDay() {
        return new StoryLine(Type.END_DAY, null, null, null, null, null);
    }

    public static StoryLine card(String text) {
        return new StoryLine(Type.CARD, null, text, null, null, null);
    }

    public static StoryLine sound(String name) {
        return new StoryLine(Type.SOUND, null, name, null, null, null);
    }

    public Type getType() {
        return type;
    }

    public String getSpeaker() {
        return speaker;
    }

    public String getText() {
        return text;
    }

    public String getTarget() {
        return target;
    }

    public String[] getOptions() {
        return options;
    }

    public String[] getTargets() {
        return targets;
    }
}
