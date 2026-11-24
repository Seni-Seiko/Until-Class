package com.DiceGoddess.UntilClass.story;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.Align;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Pop-up lines during gameplay ("Kuya! Watch the cars!"): the speaker's head and their words at the
// bottom of the screen, no box behind them. The player keeps walking. Each line goes away by itself,
// or with SPACE. The lines come from scenes like "# day1_map_honk" in the story files.
//
// Head picture: assets/ui/<name>_head.png (e.g. lily_head.png). Without one, the cutscene picture is used.
public class MapTalk {

    // ---- change these numbers to adjust it ----
    private static final float LINE_TIME = 2.2f;          // every line stays at least this long (seconds)...
    private static final float TIME_PER_LETTER = 0.045f;  // ...plus this much per letter
    private static final float WIDTH = 780f;              // head + text, centred at the bottom
    private static final float BOTTOM = 24f;              // gap from the bottom of the screen
    private static final float HEAD_SIZE = 80f;           // heads are 80x80
    private static final float GAP = 14f;                 // between the head and the words
    // --------------------------------------------

    private final CutsceneScreen portraits;
    private final ArrayDeque<StoryLine> waiting = new ArrayDeque<>();
    private final Map<String, Texture> heads = new HashMap<>();   // null value = no head picture
    private StoryLine current;
    private float timer;

    public MapTalk(CutsceneScreen portraits) {
        this.portraits = portraits;
    }

    // adds the scene's lines (only the "Name: words" lines are used)
    public void play(List<StoryLine> lines) {
        for (StoryLine line : lines) {
            if (line.getType() == StoryLine.Type.SAY) waiting.add(line);
        }
        if (current == null) next();
    }

    public void clear() {
        waiting.clear();
        current = null;
    }

    public boolean isTalking() {
        return current != null;
    }

    public void update(float delta) {
        if (current == null) return;
        timer -= delta;
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) timer = 0f;
        if (timer <= 0f) next();
    }

    private void next() {
        current = waiting.poll();
        if (current != null) timer = LINE_TIME + current.getText().length() * TIME_PER_LETTER;
    }

    // ui/<name>_head.png, loaded once
    private Texture head(String speaker) {
        String name = speaker.trim().toLowerCase().replace(' ', '_');
        if (heads.containsKey(name)) return heads.get(name);
        Texture t = null;
        FileHandle file = Gdx.files.internal("ui/" + name + "_head.png");
        if (file.exists()) {
            t = new Texture(file);
            t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        }
        heads.put(name, t);
        return t;
    }

    // screen-space drawing (0,0 = bottom-left of the window). The font's black outline keeps the words readable.
    public void draw(SpriteBatch batch, BitmapFont font, float screenW, float screenH) {
        if (current == null) return;
        float x = (screenW - WIDTH) / 2f;

        batch.getProjectionMatrix().set(new Matrix4().setToOrtho2D(0, 0, screenW, screenH));
        batch.begin();
        batch.setColor(Color.WHITE);

        float textX = x;
        Texture head = head(current.getSpeaker());
        TextureRegion face = head != null ? new TextureRegion(head) : portraits.getPortrait(current.getSpeaker());
        if (face != null) {
            float scale = Math.min(HEAD_SIZE / face.getRegionWidth(), HEAD_SIZE / face.getRegionHeight());
            float w = face.getRegionWidth() * scale, h = face.getRegionHeight() * scale;
            batch.draw(face, x + (HEAD_SIZE - w) / 2f, BOTTOM, w, h);   // bottom of the head on the bottom line
            textX = x + HEAD_SIZE + GAP;
        }
        float textW = x + WIDTH - textX;
        float top = BOTTOM + HEAD_SIZE - 4f;

        font.setColor(1f, 0.75f, 0.3f, 1f);
        font.draw(batch, current.getSpeaker().toUpperCase(), textX, top);
        font.setColor(Color.WHITE);
        font.draw(batch, current.getText(), textX, top - font.getLineHeight(), textW, Align.left, true);
        batch.end();
    }

    public void dispose() {
        for (Texture t : heads.values()) {
            if (t != null) t.dispose();
        }
    }
}
