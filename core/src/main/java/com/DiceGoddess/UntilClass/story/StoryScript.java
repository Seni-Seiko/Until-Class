package com.DiceGoddess.UntilClass.story;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Reads every story file (assets/story/day1.txt, day2.txt, ...) and keeps each scene by name.
// A scene starts with "# name" and lasts until the next "#". Lines starting with // are notes for
// the team and are skipped, and so are empty lines. See StoryLine for what each line can be.
public class StoryScript {

    private static final int MAX_DAYS = 9;   // looks for day1.txt up to day9.txt

    private final Map<String, List<StoryLine>> scenes = new HashMap<>();

    public StoryScript() {
        for (int day = 1; day <= MAX_DAYS; day++) {
            FileHandle file = Gdx.files.internal("story/day" + day + ".txt");
            if (file.exists()) load(file);
        }
        Gdx.app.log("Story", scenes.size() + " scenes loaded");
    }

    public boolean has(String sceneName) {
        return sceneName != null && scenes.containsKey(sceneName);
    }

    // returns null if there is no scene with this name
    public List<StoryLine> get(String sceneName) {
        return scenes.get(sceneName);
    }

    private void load(FileHandle file) {
        List<StoryLine> current = null;
        String[] rows = file.readString("UTF-8").split("\\r?\\n");

        for (int i = 0; i < rows.length; i++) {
            String row = rows[i].trim();
            if (row.isEmpty() || row.startsWith("//")) continue;

            if (row.startsWith("#")) {
                String name = row.substring(1).trim();
                current = new ArrayList<>();
                if (scenes.containsKey(name)) warn(file, i, "scene '" + name + "' is written twice, the second one wins");
                scenes.put(name, current);
                continue;
            }

            if (current == null) {
                warn(file, i, "line is not inside a scene (add a '# name' line above it)");
                continue;
            }

            StoryLine line = parse(row);
            if (line == null) warn(file, i, "can't understand this line: " + row);
            else current.add(line);
        }
    }

    private StoryLine parse(String row) {
        if (row.startsWith("->")) {
            return StoryLine.jump(row.substring(2).trim());
        }
        if (row.equalsIgnoreCase("end_day")) {
            return StoryLine.endDay();
        }

        int colon = row.indexOf(':');
        if (colon <= 0) return null;

        String key = row.substring(0, colon).trim();
        String value = row.substring(colon + 1).trim();

        switch (key.toLowerCase()) {
            case "bg":
                return StoryLine.background(value);
            case "prompt":
                return StoryLine.prompt(value);
            case "choice":
                return parseChoice(value);
            case "goal":
                return parseGoal(value);
            case "card":
                return StoryLine.card(value);
            case "sound":
                return StoryLine.sound(value);
            default:
                return parseSay(key, value);   // "Lily: Five more minutes..." or "Lily (sleepy): ..."
        }
    }

    // "Lily (sleepy)" -> speaker "Lily", face "sleepy"; "Lily" -> no face
    private StoryLine parseSay(String key, String text) {
        int open = key.indexOf('(');
        if (open > 0 && key.endsWith(")")) {
            String face = key.substring(open + 1, key.length() - 1).trim().toLowerCase().replace(' ', '_');
            return StoryLine.say(key.substring(0, open).trim(), face.isEmpty() ? null : face, text);
        }
        return StoryLine.say(key, text);
    }

    // "Stay home -> day5_stay | Go -> day5_go"
    private StoryLine parseChoice(String value) {
        String[] parts = value.split("\\|");
        String[] options = new String[parts.length];
        String[] targets = new String[parts.length];
        for (int i = 0; i < parts.length; i++) {
            String[] sides = parts[i].split("->");
            if (sides.length != 2) return null;
            options[i] = sides[0].trim();
            targets[i] = sides[1].trim();
        }
        return StoryLine.choice(options, targets);
    }

    // "home -> day5_ending"
    private StoryLine parseGoal(String value) {
        String[] sides = value.split("->");
        if (sides.length != 2) return null;
        return StoryLine.goal(sides[0].trim(), sides[1].trim());
    }

    private void warn(FileHandle file, int row, String message) {
        Gdx.app.error("Story", file.name() + " line " + (row + 1) + ": " + message);
    }
}
