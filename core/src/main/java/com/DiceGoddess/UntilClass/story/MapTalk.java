package com.DiceGoddess.UntilClass.story;

import com.DiceGoddess.UntilClass.audio.SoundEffect;
import com.DiceGoddess.UntilClass.audio.SoundManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.Align;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Pop-up lines during gameplay ("Kuya! Watch the cars!"): the speaker's head and their words at the
// bottom-left of the screen, on a dark band across the whole bottom (the inventory stays visible on top of it). The player keeps walking. Each line goes away by itself,
// or with SPACE. The lines come from scenes like "# day1_map_honk" in the story files.
//
// Head picture: assets/ui/<name>_head.png (e.g. lily_head.png). Without one, the cutscene picture is used.
public class MapTalk {

    // ---- change these numbers to adjust it ----
    private static final float LINE_TIME = 2.2f;          // every line stays at least this long (seconds)...
    private static final float TIME_PER_LETTER = 0.045f;  // ...plus this much per letter
    private static final float LEFT = 24f;                // head + name + text start this far from the left edge
    private static final float CLEAR_OF_INVENTORY = 200f; // the words stop this far left of the screen middle (the inventory is there)
    private static final float BOTTOM = 24f;              // gap from the bottom of the screen (the inventory is drawn over the band)
    private static final float BAND_ALPHA = 0.85f;        // how solid the dark band along the bottom is
    private static final float TEXT_SCALE = 1.4f;         // the name + words are drawn this much bigger than the font's normal size
    private static final float HEAD_SIZE = 112f;          // heads are 112x112
    private static final float GAP = 18f;                 // between the head and the words
    private static final float BOX_PAD = 12f;             // the box reaches this far past the head and words
    // entry animations
    private static final float BAND_IN_TIME = 0.25f;      // the band slides up from below when a conversation starts
    private static final float LINE_IN_TIME = 0.22f;      // each new line: the head slides in from the left and fades in
    private static final float HEAD_SLIDE = 40f;          // ...from this far left
    private static final float TYPE_SPEED = 50f;          // letters per second as the words type out
    // --------------------------------------------

    private final CutsceneScreen portraits;
    private final ArrayDeque<StoryLine> waiting = new ArrayDeque<>();
    private final Map<String, Texture> heads = new HashMap<>();   // null value = no head picture
    private StoryLine current;
    private final GlyphLayout textLayout = new GlyphLayout();
    private float timer;
    private float lineAge;     // seconds since the current line started (head slide, typing)
    private float bandAge;     // seconds since this conversation started (band slide)

    public MapTalk(CutsceneScreen portraits) {
        this.portraits = portraits;
    }

    // adds the scene's lines (only the "Name: words" lines are used)
    public void play(List<StoryLine> lines) {
        for (StoryLine line : lines) {
            if (line.getType() == StoryLine.Type.SAY) waiting.add(line);
        }
        if (current == null && !held) next();
    }

    // held = a banner is on screen: lines wait (and their sound too) until it is gone
    private boolean held = false;

    public void setHeld(boolean held) {
        this.held = held;
    }

    public void clear() {
        waiting.clear();
        current = null;
    }

    // the words of the line on screen now, or "" (the game reacts to some lines, e.g. "Let me check the map")
    public String currentText() {
        return current == null ? "" : current.getText();
    }

    // a line is on screen, or lines are waiting (held back by a banner)
    public boolean isTalking() {
        return current != null || !waiting.isEmpty();
    }

    public void update(float delta) {
        if (held) return;                  // a banner is up: everything waits
        if (current == null) {
            if (!waiting.isEmpty()) next();   // lines that were held back start now
            return;
        }
        timer -= delta;
        lineAge += delta;
        bandAge += delta;
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            if (typing()) lineAge = 999f;   // first SPACE: show the whole line
            else timer = 0f;                // then: next line
        }
        if (timer <= 0f) next();
    }

    // the words of the current line are still typing out
    private boolean typing() {
        return current != null && lineAge * TYPE_SPEED < current.getText().length();
    }

    private void next() {
        StoryLine before = current;
        current = waiting.poll();
        if (current != null) {
            SoundManager.playUi(SoundEffect.DIALOGUE);   // every new line, whoever says it
            timer = LINE_TIME + current.getText().length() * TIME_PER_LETTER;
            lineAge = 0f;
            if (before == null) bandAge = 0f;   // a new conversation: the band slides up again
        }
    }

    // 0..1, fast at the start and gentle at the end
    private static float easeOut(float t) {
        t = Math.max(0f, Math.min(1f, t));
        return 1f - (1f - t) * (1f - t) * (1f - t);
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
    public void draw(SpriteBatch batch, ShapeRenderer shape, BitmapFont font, float screenW, float screenH) {
        if (current == null) return;
        // bigger words just for the dialogue (the font is shared, so the old size is put back at the end)
        float oldScaleX = font.getData().scaleX, oldScaleY = font.getData().scaleY;
        font.getData().setScale(oldScaleX * TEXT_SCALE, oldScaleY * TEXT_SCALE);
        float x = LEFT;
        Texture head = head(current.getSpeaker());
        TextureRegion face = head != null ? new TextureRegion(head) : portraits.getPortrait(current.getSpeaker());
        float textX = face != null ? x + HEAD_SIZE + GAP : x;
        float textW = Math.max(160f, screenW / 2f - CLEAR_OF_INVENTORY - textX);   // left side only
        // how tall the words are (name line + wrapped text), so the band grows for long lines
        textLayout.setText(font, current.getText(), Color.WHITE, textW, Align.left, true);
        float contentH = Math.max(HEAD_SIZE, font.getLineHeight() + textLayout.height + 8f);
        Matrix4 screen = new Matrix4().setToOrtho2D(0, 0, screenW, screenH);
        float bandIn = easeOut(bandAge / BAND_IN_TIME);   // 0 -> 1 as the band slides up
        float lineIn = easeOut(lineAge / LINE_IN_TIME);   // 0 -> 1 as the head and name come in

        // band behind the head and words: across the whole bottom of the screen (the inventory is drawn on top of it),
        // dark see-through with a yellow line on top
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shape.setProjectionMatrix(screen);
        shape.begin(ShapeRenderer.ShapeType.Filled);
        float boxW = screenW, boxH = BOTTOM + contentH + BOX_PAD;
        float slide = -(1f - bandIn) * boxH;          // everything starts below the screen and slides up
        float boxX = 0f, boxY = slide;
        shape.setColor(0f, 0f, 0f, BAND_ALPHA * bandIn);
        shape.rect(boxX, boxY, boxW, boxH);
        shape.setColor(1f, 0.85f, 0.3f, 1f);
        shape.rect(boxX, boxY + boxH - 3f, boxW, 3f);
        shape.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.getProjectionMatrix().set(screen);
        batch.begin();
        batch.setColor(Color.WHITE);

        if (face != null) {
            float scale = Math.min(HEAD_SIZE / face.getRegionWidth(), HEAD_SIZE / face.getRegionHeight());
            float w = face.getRegionWidth() * scale, h = face.getRegionHeight() * scale;
            // head: slides in from the left and fades in for every new line
            float headX = x + (HEAD_SIZE - w) / 2f - (1f - lineIn) * HEAD_SLIDE;
            batch.setColor(1f, 1f, 1f, lineIn);
            batch.draw(face, headX, BOTTOM + slide, w, h);   // bottom of the head on the bottom line
            batch.setColor(Color.WHITE);
        }
        float top = BOTTOM + contentH - 4f + slide;

        font.setColor(1f, 0.75f, 0.3f, lineIn);   // name fades in with the head
        font.draw(batch, current.getSpeaker().toUpperCase(), textX, top);
        // words: type out letter by letter
        String text = current.getText();
        int letters = Math.min(text.length(), (int) (lineAge * TYPE_SPEED));
        font.setColor(Color.WHITE);
        font.draw(batch, text.substring(0, letters), textX, top - font.getLineHeight(), textW, Align.left, true);
        batch.end();
        font.getData().setScale(oldScaleX, oldScaleY);
    }

    public void dispose() {
        for (Texture t : heads.values()) {
            if (t != null) t.dispose();
        }
    }
}
