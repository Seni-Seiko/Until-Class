package com.DiceGoddess.UntilClass.story;

import com.DiceGoddess.UntilClass.KeyText;
import com.DiceGoddess.UntilClass.audio.SoundEffect;
import com.DiceGoddess.UntilClass.audio.SoundManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Plays scenes from the story files: background picture, the characters standing on it, and a
// dialogue box. SPACE or a mouse click shows the next line (or finishes the line being typed).
//
// Pictures it looks for (png or jpg):
//   background "kitchen"  -> assets/story/kitchen.png
//   speaker "Lily"        -> assets/story/portraits/lily.png, or assets/story/lily.png
// Anything missing is skipped: a grey screen for a background, just the name for a speaker.
public class CutsceneScreen {

    // ---- change these numbers to adjust the look ----
    private static final float SCREEN_W = 1280f;
    private static final float SCREEN_H = 720f;
    private static final float TYPE_SPEED = 45f;            // letters per second
    private static final float FADE_TIME = 0.4f;            // fade in from black when the background changes
    private static final float INPUT_DELAY = 0.25f;         // ignore clicks right after a scene starts

    private static final float BOX_X = 40f, BOX_Y = 24f, BOX_W = 1200f, BOX_H = 190f;
    private static final float TEXT_PAD = 40f;              // gap between the box edge and the words
    private static final float NAME_W_PAD = 24f, NAME_H = 46f;

    private static final float CHARACTER_HEIGHT = 380f;     // every character is drawn this tall (any picture size works)
    private static final float CHARACTER_EDGE = 130f;       // gap from the screen side
    private static final float CHARACTER_Y = BOX_Y + BOX_H - 6f; // feet just on top of the box
    private static final float NOT_TALKING = 0.55f;         // the one not talking is darker

    private static final int FONT_SIZE = 28;
    private static final int NAME_FONT_SIZE = 30;
    private static final int CONTINUE_HINT_LINES = 2;   // the "to continue" hint stays for this many lines
    // --------------------------------------------------

    private static final String PLAYER_NAME = "andrew";     // stands on the left; everyone else on the right
    private static final String[] NO_PICTURE = {"narrator", "radio"};

    private final StoryScript script;

    private final OrthographicCamera camera = new OrthographicCamera();
    private final FitViewport viewport = new FitViewport(SCREEN_W, SCREEN_H, camera);
    private final SpriteBatch batch = new SpriteBatch();
    private final ShapeRenderer shape = new ShapeRenderer();
    private final BitmapFont font;
    private final BitmapFont nameFont;
    private int continueHintLines = 0;   // lines left to show the "to continue" hint on
    private final GlyphLayout layout = new GlyphLayout();
    private final Vector3 mouse = new Vector3();

    private final Map<String, Texture> pictures = new HashMap<>();   // null value = looked for it, not there
    private final Map<String, TextureRegion> characters = new HashMap<>();  // cropped to the visible part

    // what is playing
    private List<StoryLine> lines;
    private int index;
    private boolean finished = true;
    private float inputDelay;

    private Texture background;
    private String backgroundName = "";
    private float fadeTimer;
    private String leftCharacter, rightCharacter;   // picture names of who is standing there

    private StoryLine saying;      // the line in the box right now
    private float typed;           // how many letters of it are showing

    private StoryLine choosing;    // not null while the player picks an option
    private int hover = 0;
    private int lastMouseX = -1, lastMouseY = -1;
    private int lastHovered = -1;   // what was under the mouse last frame (for the hover sound)

    // results the game reads when the cutscene is finished
    private String prompt;         // the last "prompt:" line, or null
    private String goalPlace;      // from "goal:", or null
    private String goalScene;
    private boolean dayOver;       // "end_day" was reached

    public CutsceneScreen(StoryScript script) {
        this.script = script;
        font = makeFont(FONT_SIZE, 2);
        nameFont = makeFont(NAME_FONT_SIZE, 3);
    }

    // ---- what the game calls ----

    public boolean has(String sceneName) {
        return script.has(sceneName);
    }

    // a speaker's picture, cropped (for the pop-up lines during gameplay). null if there is none.
    public TextureRegion getPortrait(String speaker) {
        return character(pictureName(speaker));
    }

    // show "SPACE / ENTER / CLICK to continue" in the box for the first few lines (Day 1 morning)
    public void showContinueHint() {
        continueHintLines = CONTINUE_HINT_LINES;
    }

    public void play(String sceneName) {
        prompt = null;
        goalPlace = null;
        goalScene = null;
        dayOver = false;
        choosing = null;
        saying = null;
        leftCharacter = null;
        rightCharacter = null;
        inputDelay = INPUT_DELAY;
        finished = false;
        startScene(sceneName);
    }

    // draws the cutscene. Returns true once it is over.
    public boolean render(float delta) {
        if (finished) return true;

        inputDelay -= delta;
        fadeTimer = Math.max(0f, fadeTimer - delta);
        if (saying != null) typed += TYPE_SPEED * delta;

        if (choosing != null) updateChoice();
        else if (inputDelay <= 0f && nextPressed()) next();

        if (finished) return true;
        draw();
        return false;
    }

    public String getPrompt() {
        return prompt;
    }

    public String getGoalPlace() {
        return goalPlace;
    }

    public String getGoalScene() {
        return goalScene;
    }

    public boolean isDayOver() {
        return dayOver;
    }

    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    // ---- playing the lines ----

    private void startScene(String sceneName) {
        lines = script.get(sceneName);
        index = 0;
        if (lines == null) {
            Gdx.app.error("Story", "no scene named '" + sceneName + "'");
            finished = true;
            return;
        }
        runUntilSomethingToShow();
    }

    // runs lines that need no click (background, prompt, jump...) until one shows something
    private void runUntilSomethingToShow() {
        saying = null;
        while (index < lines.size()) {
            StoryLine line = lines.get(index++);
            switch (line.getType()) {
                case BACKGROUND:
                    setBackground(line.getText());
                    break;
                case PROMPT:
                    prompt = line.getText();
                    break;
                case GOAL:
                    goalPlace = line.getText();
                    goalScene = line.getTarget();
                    break;
                case END_DAY:
                    dayOver = true;
                    finished = true;
                    return;
                case JUMP:
                    if (script.has(line.getTarget())) {
                        startScene(line.getTarget());
                        return;
                    }
                    Gdx.app.error("Story", "-> " + line.getTarget() + ": no scene with that name, skipped");
                    break;
                case CHOICE:
                    choosing = line;
                    hover = 0;
                    return;
                case SAY:
                    say(line);
                    return;
            }
        }
        finished = true;   // ran out of lines
    }

    private void say(StoryLine line) {
        saying = line;
        typed = 0f;

        String who = pictureName(line.getSpeaker());
        if (character(who) == null) return;   // Radio, Narrator, or no art yet: nobody changes
        if (who.equals(PLAYER_NAME)) leftCharacter = who;
        else rightCharacter = who;
    }

    private void next() {
        if (saying != null && typed < saying.getText().length()) {
            typed = saying.getText().length();   // first click: show the whole line
            return;
        }
        continueHintLines = Math.max(0, continueHintLines - 1);   // one more line read
        runUntilSomethingToShow();
    }

    private void setBackground(String name) {
        if (name.equals(backgroundName)) return;
        backgroundName = name;
        background = picture(name);
        fadeTimer = FADE_TIME;
        leftCharacter = null;    // new place: characters appear again as they talk
        rightCharacter = null;
    }

    private boolean nextPressed() {
        return Gdx.input.isKeyJustPressed(Input.Keys.SPACE) || Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
            || Gdx.input.justTouched();
    }

    // ---- choices ----

    private void updateChoice() {
        String[] options = choosing.getOptions();

        if (Gdx.input.isKeyJustPressed(Input.Keys.W) || Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
            hover = (hover + options.length - 1) % options.length;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.S) || Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            hover = (hover + 1) % options.length;
        }

        // the mouse only takes over when it moves, so it does not fight the keyboard
        int mx = Gdx.input.getX(), my = Gdx.input.getY();
        int underMouse = optionUnderMouse();
        if (underMouse != -1 && underMouse != lastHovered) SoundManager.playUi(SoundEffect.HOVER);
        lastHovered = underMouse;
        if ((mx != lastMouseX || my != lastMouseY) && underMouse != -1) hover = underMouse;
        lastMouseX = mx;
        lastMouseY = my;

        if (inputDelay > 0f) return;
        boolean pick = Gdx.input.isKeyJustPressed(Input.Keys.SPACE) || Gdx.input.isKeyJustPressed(Input.Keys.ENTER);
        if (Gdx.input.justTouched()) {
            if (underMouse == -1) return;   // clicked beside the options: ignore
            hover = underMouse;
            pick = true;
        }
        if (!pick) return;

        String target = choosing.getTargets()[hover];
        choosing = null;
        startScene(target);
    }

    private float optionY(int i) {
        return BOX_Y + BOX_H - TEXT_PAD - 44f - i * 44f;   // top of option i's text
    }

    private int optionUnderMouse() {
        viewport.unproject(mouse.set(Gdx.input.getX(), Gdx.input.getY(), 0));
        for (int i = 0; i < choosing.getOptions().length; i++) {
            float top = optionY(i);
            if (mouse.x >= BOX_X && mouse.x <= BOX_X + BOX_W && mouse.y <= top + 8f && mouse.y >= top - 36f) return i;
        }
        return -1;
    }

    // ---- drawing ----

    private void draw() {
        viewport.apply();
        ScreenUtils.clear(0f, 0f, 0f, 1f);
        batch.setProjectionMatrix(camera.combined);
        shape.setProjectionMatrix(camera.combined);

        batch.begin();
        drawBackground();
        String talking = saying != null ? pictureName(saying.getSpeaker()) : null;
        drawCharacter(leftCharacter, CHARACTER_EDGE, talking);
        drawCharacter(rightCharacter, SCREEN_W - CHARACTER_EDGE - characterWidth(rightCharacter), talking);
        batch.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shape.begin(ShapeRenderer.ShapeType.Filled);
        if (fadeTimer > 0f) {
            shape.setColor(0f, 0f, 0f, fadeTimer / FADE_TIME);
            shape.rect(0, 0, SCREEN_W, SCREEN_H);
        }
        drawBoxShapes();
        shape.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.begin();
        if (choosing != null) drawChoiceText();
        else drawLineText();
        batch.end();
    }

    // the whole picture, as big as fits, centred (dark bars on the sides if it is not 16:9)
    private void drawBackground() {
        if (background == null) {
            // no art yet: say which picture belongs here
            if (!backgroundName.isEmpty()) {
                font.setColor(0.5f, 0.5f, 0.5f, 1f);
                font.draw(batch, "[ " + backgroundName + " ]", 0, SCREEN_H - 200f, SCREEN_W, Align.center, false);
                font.setColor(Color.WHITE);
            }
            return;
        }
        float scale = Math.min(SCREEN_W / background.getWidth(), SCREEN_H / background.getHeight());
        float w = background.getWidth() * scale;
        float h = background.getHeight() * scale;
        batch.setColor(Color.WHITE);
        batch.draw(background, (SCREEN_W - w) / 2f, (SCREEN_H - h) / 2f, w, h);
    }

    private float characterWidth(String name) {
        TextureRegion r = name == null ? null : character(name);
        return r == null ? 0f : r.getRegionWidth() * CHARACTER_HEIGHT / r.getRegionHeight();
    }

    private void drawCharacter(String name, float x, String talking) {
        if (name == null) return;
        TextureRegion r = character(name);
        if (r == null) return;
        float shade = name.equals(talking) || talking == null ? 1f : NOT_TALKING;
        batch.setColor(shade, shade, shade, 1f);
        batch.draw(r, x, CHARACTER_Y, characterWidth(name), CHARACTER_HEIGHT);
        batch.setColor(Color.WHITE);
    }

    private void drawBoxShapes() {
        shape.setColor(0.06f, 0.06f, 0.12f, 0.88f);
        shape.rect(BOX_X, BOX_Y, BOX_W, BOX_H);

        String name = speakerLabel();
        if (name != null) {
            layout.setText(nameFont, name);
            shape.rect(BOX_X + 20f, BOX_Y + BOX_H, layout.width + NAME_W_PAD * 2, NAME_H);
        }

        // white border
        shape.setColor(Color.WHITE);
        float t = 3f;
        shape.rect(BOX_X, BOX_Y, BOX_W, t);
        shape.rect(BOX_X, BOX_Y + BOX_H - t, BOX_W, t);
        shape.rect(BOX_X, BOX_Y, t, BOX_H);
        shape.rect(BOX_X + BOX_W - t, BOX_Y, t, BOX_H);

        // blinking arrow when the line is done: click for more
        boolean done = choosing == null && saying != null && typed >= saying.getText().length();
        if (done && (System.currentTimeMillis() / 400) % 2 == 0) {
            float ax = BOX_X + BOX_W - 40f, ay = BOX_Y + 26f;
            shape.triangle(ax - 10f, ay + 12f, ax + 10f, ay + 12f, ax, ay);
        }
    }

    private String speakerLabel() {
        if (choosing != null || saying == null) return null;
        String speaker = saying.getSpeaker();
        if (speaker.equalsIgnoreCase("narrator")) return null;
        return speaker.toUpperCase();
    }

    private void drawLineText() {
        if (saying == null) return;

        String name = speakerLabel();
        if (name != null) {
            nameFont.setColor(1f, 0.75f, 0.3f, 1f);
            nameFont.draw(batch, name, BOX_X + 20f + NAME_W_PAD, BOX_Y + BOX_H + NAME_H - 10f);
        }

        String text = saying.getText();
        String shown = text.substring(0, Math.min(text.length(), (int) typed));
        float width = BOX_W - TEXT_PAD * 2;
        boolean narrator = saying.getSpeaker().equalsIgnoreCase("narrator");
        font.setColor(narrator ? new Color(0.85f, 0.85f, 1f, 1f) : Color.WHITE);
        font.draw(batch, shown, BOX_X + TEXT_PAD, BOX_Y + BOX_H - TEXT_PAD, width,
            narrator ? Align.center : Align.left, true);

        // first lines of the game: how to go on, bottom-right of the box (left of the blinking arrow)
        if (continueHintLines > 0) {
            float oldX = font.getData().scaleX, oldY = font.getData().scaleY;
            font.getData().setScale(oldX * 0.7f, oldY * 0.7f);
            font.setColor(1f, 0.85f, 0.4f, 0.9f);
            String hint = "[SPACE] / [ENTER] / [CLICK] to continue";
            float hintW = KeyText.width(font, hint, 26f);
            KeyText.draw(batch, font, hint, BOX_X + BOX_W - 70f - hintW, BOX_Y + 30f, 26f);
            font.getData().setScale(oldX, oldY);
            font.setColor(Color.WHITE);
        }
    }

    private void drawChoiceText() {
        String[] options = choosing.getOptions();
        font.setColor(0.8f, 0.8f, 0.8f, 1f);
        font.draw(batch, "What should we do?", BOX_X + TEXT_PAD, BOX_Y + BOX_H - TEXT_PAD + 4f);
        for (int i = 0; i < options.length; i++) {
            boolean on = i == hover;
            font.setColor(on ? new Color(1f, 0.85f, 0.3f, 1f) : Color.WHITE);
            font.draw(batch, (on ? "> " : "  ") + options[i], BOX_X + TEXT_PAD, optionY(i));
        }
        font.setColor(Color.WHITE);
    }

    // ---- pictures ----

    // "Lily" -> "lily", "Store owner" -> "store_owner"
    private static String pictureName(String speaker) {
        String name = speaker.trim().toLowerCase().replace(' ', '_');
        for (String skip : NO_PICTURE) {
            if (name.equals(skip)) return "";
        }
        return name;
    }

    // the picture file for a name, or null
    private static FileHandle findFile(String name) {
        String[] tries = {
            "story/portraits/" + name + ".png", "story/" + name + ".png",
            "story/" + name + ".jpg", "story/" + name + ".jpeg"
        };
        for (String path : tries) {
            FileHandle file = Gdx.files.internal(path);
            if (file.exists()) return file;
        }
        return null;
    }

    // backgrounds, loaded once. null if the file does not exist.
    private Texture picture(String name) {
        if (name == null || name.isEmpty()) return null;
        if (pictures.containsKey(name)) return pictures.get(name);

        FileHandle file = findFile(name);
        Texture t = null;
        if (file != null) {
            t = new Texture(file);
            t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        } else {
            Gdx.app.log("Story", "no picture for '" + name + "' yet (that's ok)");
        }
        pictures.put(name, t);
        return t;
    }

    // characters, loaded once and cropped to the part that isn't see-through (so a face on a big
    // empty 1280x720 canvas and a tiny 48x64 sprite both end up the same height). null if no file.
    private TextureRegion character(String name) {
        if (name == null || name.isEmpty()) return null;
        if (characters.containsKey(name)) return characters.get(name);

        FileHandle file = findFile(name);
        TextureRegion region = null;
        if (file != null) {
            Pixmap pixels = new Pixmap(file);
            int minX = pixels.getWidth(), minY = pixels.getHeight(), maxX = -1, maxY = -1;
            for (int y = 0; y < pixels.getHeight(); y++) {
                for (int x = 0; x < pixels.getWidth(); x++) {
                    if ((pixels.getPixel(x, y) & 0xff) > 16) {   // alpha: not see-through
                        if (x < minX) minX = x;
                        if (x > maxX) maxX = x;
                        if (y < minY) minY = y;
                        if (y > maxY) maxY = y;
                    }
                }
            }
            Texture t = new Texture(pixels);
            t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            pixels.dispose();
            region = maxX < 0
                ? new TextureRegion(t)                                            // all see-through: use as is
                : new TextureRegion(t, minX, minY, maxX - minX + 1, maxY - minY + 1);
        } else {
            Gdx.app.log("Story", "no picture for '" + name + "' yet (that's ok)");
        }
        characters.put(name, region);
        return region;
    }

    private BitmapFont makeFont(int size, int border) {
        FreeTypeFontGenerator gen = new FreeTypeFontGenerator(Gdx.files.internal("fonts/menu.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter p = new FreeTypeFontGenerator.FreeTypeFontParameter();
        p.size = size;
        p.color = Color.WHITE;
        p.borderWidth = border;
        p.borderColor = Color.BLACK;
        p.minFilter = Texture.TextureFilter.Nearest;
        p.magFilter = Texture.TextureFilter.Nearest;
        BitmapFont f = gen.generateFont(p);
        gen.dispose();
        return f;
    }

    public void dispose() {
        for (Texture t : pictures.values()) {
            if (t != null) t.dispose();
        }
        for (TextureRegion r : characters.values()) {
            if (r != null) r.getTexture().dispose();
        }
        batch.dispose();
        shape.dispose();
        font.dispose();
        nameFont.dispose();
    }
}
