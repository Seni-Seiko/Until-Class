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
//   "Lily (sleepy): ..."  -> assets/story/portraits/lily_sleepy.png (her usual picture if that file is missing)
// Pictures in story/portraits/ are drawn at one shared size (PORTRAIT_SCALE), uncropped, so a chest-up
// picture of Lily and a waist-up one of Andrew keep their heads the same size. Others are fitted to CHARACTER_HEIGHT.
// Anything missing is skipped: a grey screen for a background, just the name for a speaker.
public class CutsceneScreen {

    // ---- change these numbers to adjust the look ----
    private static final float SCREEN_W = 1280f;
    private static final float SCREEN_H = 720f;
    private static final float TYPE_SPEED = 45f;            // letters per second
    private static final float FADE_TIME = 0.4f;            // fade in from black when the background changes
    private static final float INPUT_DELAY = 0.25f;         // ignore clicks right after a scene starts

    // the dialogue box (story/cutscene_dialogue.png, 1664x264, drawn at this size)
    private static final float BOX_X = 40f, BOX_Y = 24f, BOX_W = 1200f, BOX_H = BOX_W * 264f / 1664f;
    private static final float TEXT_PAD = 40f;              // gap between the box edge and the words
    // the nameplate (story/cutscene_nameplate.png, 288x64) on the box's upper left, with the speaker's name
    private static final float NAME_W = 208f, NAME_H = 46f; // same scale as the box; wider for long names
    private static final float NAME_X = BOX_X + 24f;        // left edge of the nameplate
    private static final float NAME_OVERLAP = 8f;           // the nameplate sits this far down over the box's top edge
    private static final float NAME_W_PAD = 18f;            // space left and right of the name

    private static final Color BOX_TEXT = Color.valueOf("3D2A5A");     // dark purple, on the cream box
    private static final Color NARRATOR_TEXT = Color.valueOf("6B5A86");
    private static final Color NAME_TEXT = Color.valueOf("FFF8D9");    // cream, on the purple nameplate
    private static final Color HINT_TEXT = Color.valueOf("8F8D80");    // grey: "What should we do?", the continue hint
    private static final Color PICKED = Color.valueOf("B85C52");       // the choice under the cursor

    private static final float CHARACTER_HEIGHT = 380f;     // older character pictures are drawn this tall (any size works)
    private static final float PORTRAIT_SCALE = 1.4f;       // story/portraits/ pictures: 256x350 Andrew is drawn 358x490
    private static final float CHARACTER_EDGE = 130f;       // gap from the screen side
    private static final float CHARACTER_Y = BOX_Y + BOX_H - 6f; // feet just on top of the box
    private static final float NOT_TALKING = 0.55f;         // the one not talking is darker
    private static final float SHADE_TIME = 0.2f;           // seconds to go darker / lighter when the speaker changes
    private static final float SWAP_TIME = 0.18f;           // seconds a new face / person fades in over the old one
    // which way each character looks in their picture. Everyone not listed looks left (Andrew, Mother...).
    // They are mirrored when needed so the two on screen always face each other.
    private static final String[] FACES_RIGHT = {"lily"};

    private static final int FONT_SIZE = 32;        // PixelOperator, hints and small text
    private static final int LINE_FONT_SIZE = 30;   // VL Gothic Regular, the dialogue lines in the box
    private static final int NAME_FONT_SIZE = 32;   // PixelOperator-Bold, the name on the nameplate
    private static final int CONTINUE_HINT_LINES = 2;   // the "to continue" hint stays for this many lines

    // the choice screen ("WHAT SHOULD WE DO?"): its own moment in the middle of the screen, so it isn't skipped
    private static final float CHOICE_LOCK = 1.2f;          // SPACE / click can't pick for this long (stops skipping past it)
    private static final float CHOICE_FADE = 0.35f;         // the dark layer and the buttons fade in
    private static final float CHOICE_DIM = 0.6f;           // how dark the scene behind gets
    private static final int CHOICE_TITLE_SIZE = 40;        // 04B_30, the big title
    private static final float CHOICE_TITLE_Y = 500f;       // top of the title
    private static final float BUTTON_W = 720f, BUTTON_H = 70f;
    private static final float BUTTON_TOP = 400f;           // top of the first button
    private static final float BUTTON_GAP = 22f;
    private static final float BUTTON_EDGE = 4f;            // border thickness
    private static final Color CHOICE_TITLE = Color.valueOf("FFD84A");   // yellow
    private static final Color BUTTON_FILL = Color.valueOf("F3EBD3");    // cream, like the dialogue box
    private static final Color BUTTON_EDGE_COLOR = Color.valueOf("3D2A5A");

    // the time-skip card ("card: Later that evening..."): black screen, words in the middle
    private static final float CARD_FADE = 0.6f;            // the words fade in (and out at the end)
    private static final float CARD_TIME = 2.6f;            // goes on by itself after this long
    private static final float CARD_SKIP = 0.6f;            // SPACE / click can't skip it before this
    // --------------------------------------------------

    private static final String PLAYER_NAME = "andrew";     // stands on the left; everyone else on the right
    private static final String BEDROOM_LEFT = "lily";      // in the bedroom ("bg: bedroom...") Lily is on the left, Andrew on the right
    private static final float RADIO_FADE_TIME = 0.8f;   // seconds the radio sound takes to fade once someone else talks
    private static final String[] NO_PICTURE = {"narrator", "radio"};

    private final StoryScript script;

    private final OrthographicCamera camera = new OrthographicCamera();
    private final FitViewport viewport = new FitViewport(SCREEN_W, SCREEN_H, camera);
    private final SpriteBatch batch = new SpriteBatch();
    private final ShapeRenderer shape = new ShapeRenderer();
    private final BitmapFont font;
    private final BitmapFont lineFont;   // VL Gothic Regular, the dialogue lines
    private final BitmapFont nameFont;
    private final BitmapFont choiceTitleFont;   // 04B_30, "WHAT SHOULD WE DO?"
    private float choiceTimer;                  // seconds since the choice came up
    private final Texture dialogueBox, nameplate;
    private int continueHintLines = 0;   // lines left to show the "to continue" hint on
    private final GlyphLayout layout = new GlyphLayout();
    private final Vector3 mouse = new Vector3();

    private final Map<String, Texture> pictures = new HashMap<>();   // null value = looked for it, not there
    private final Map<String, TextureRegion> characters = new HashMap<>();  // cropped to the visible part
    private final Map<String, Boolean> portraitScale = new HashMap<>();     // true: from story/portraits/, drawn at PORTRAIT_SCALE

    // what is playing
    private List<StoryLine> lines;
    private int index;
    private boolean finished = true;
    private float inputDelay;

    private Texture background;
    private String backgroundName = "";
    private float fadeTimer;
    // one side of the screen: who stands there, and the picture they had before (fading out)
    private static final class Slot {
        final boolean isLeft;
        String pic, who;           // picture name ("lily_sleepy") and who it is ("lily")
        String oldPic, oldWho;     // the picture before it, fading out on top of the new one
        float swap = 1f;           // 0 -> 1 while the old picture fades out
        float shade = 1f;          // eases toward 1 (talking) or NOT_TALKING
        Slot(boolean isLeft) { this.isLeft = isLeft; }

        void set(String newPic, String newWho) {
            if (newPic.equals(pic)) return;
            oldPic = pic;          // null the first time: they just appear
            oldWho = who;
            pic = newPic;
            who = newWho;
            swap = oldPic == null ? 1f : 0f;
        }

        void clear() {
            pic = who = oldPic = oldWho = null;
            swap = 1f;
            shade = 1f;
        }
    }
    private final Slot left = new Slot(true), right = new Slot(false);

    private StoryLine saying;      // the line in the box right now
    private float typed;           // how many letters of it are showing
    private SoundEffect voice;     // the speaker's talking sound while the line types out, or null
    private boolean radioOn;       // the radio sound already played in this cutscene (once only)

    private String card;           // not null while a time-skip card is up
    private Texture cardPicture;   // drawn behind the card's words: the "bg:" line just before it, or null (black)
    private float cardTimer;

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
        font = makeFont("fonts/PixelOperator.ttf", FONT_SIZE);
        lineFont = makeFont("fonts/VL Gothic regular.ttf", LINE_FONT_SIZE, Texture.TextureFilter.Linear);   // smooth font: no pixel filter
        nameFont = makeFont("fonts/PixelOperator-Bold.ttf", NAME_FONT_SIZE);
        choiceTitleFont = makeOutlinedFont("fonts/04B_30__.TTF", CHOICE_TITLE_SIZE, 4);
        dialogueBox = new Texture("story/cutscene_dialogue.png");
        dialogueBox.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        nameplate = new Texture("story/cutscene_nameplate.png");
        nameplate.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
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
        card = null;
        radioOn = false;
        clearCharacters();
        inputDelay = INPUT_DELAY;
        finished = false;
        startScene(sceneName);
        fadeTimer = FADE_TIME;   // every cutscene fades in from black (even with the same picture as last time)
    }

    // draws the cutscene. Returns true once it is over.
    public boolean render(float delta) {
        if (finished) return true;

        inputDelay -= delta;
        fadeTimer = Math.max(0f, fadeTimer - delta);
        if (saying != null) {
            typed += TYPE_SPEED * delta;
            if (typed >= saying.getText().length()) stopVoice();   // done typing: the voice stops
        }

        if (choosing != null) {
            choiceTimer += delta;
            updateChoice();
        }
        else if (card != null) {
            cardTimer += delta;
            boolean skip = cardTimer >= CARD_SKIP && inputDelay <= 0f && nextPressed();
            if (skip) SoundManager.playUi(SoundEffect.DIALOGUE_SKIP);
            if (skip || cardTimer >= CARD_TIME) {
                card = null;
                fadeTimer = FADE_TIME;   // the next picture fades in from the black
                runUntilSomethingToShow();
            }
        }
        else if (inputDelay <= 0f && nextPressed()) {
            SoundManager.playUi(SoundEffect.DIALOGUE_SKIP);
            next();
        }

        if (finished) {
            stopVoice();
            stopRadio();
            return true;
        }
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
                    choiceTimer = 0f;
                    SoundManager.playUi(SoundEffect.MENU_OPEN);   // a sound so the player notices
                    return;
                case SAY:
                    say(line);
                    return;
                case CARD:
                    stopRadio();
                    card = line.getText();
                    cardTimer = 0f;
                    // a "bg:" line right before the card is its picture (e.g. day1_later_that_evening); else black
                    boolean bgBefore = index >= 2 && lines.get(index - 2).getType() == StoryLine.Type.BACKGROUND;
                    cardPicture = bgBefore ? background : null;
                    return;
                case SOUND:
                    playSound(line.getText());
                    break;
            }
        }
        finished = true;   // ran out of lines
    }

    private void say(StoryLine line) {
        saying = line;
        typed = 0f;
        startVoice(line.getSpeaker());

        String who = pictureName(line.getSpeaker());
        if (character(who) == null) return;   // Radio, Narrator, or no art yet: nobody changes
        String pic = who;
        if (line.getFace() != null) {
            String withFace = who + "_" + line.getFace();
            if (character(withFace) != null) pic = withFace;   // no picture for that face yet: the usual one
        }
        String leftOne = backgroundName.startsWith("bedroom") ? BEDROOM_LEFT : PLAYER_NAME;
        (who.equals(leftOne) ? left : right).set(pic, who);
    }

    // the speaker's talking sound: Andrew, Lily, or everyone else (Mother, Lola...); Narrator and Radio are quiet
    private void startVoice(String speaker) {
        stopVoice();
        String who = speaker.trim().toLowerCase();
        if (who.equals("radio")) {
            // the radio comes on: its sound plays once (not again for the next Radio lines in this cutscene)
            if (!radioOn) SoundManager.playUi(SoundEffect.RADIO);
            radioOn = true;
            return;
        }
        // someone else is talking now: the radio fades away (it comes on again if the Radio speaks later)
        if (radioOn) {
            SoundManager.fadeOutUi(SoundEffect.RADIO, RADIO_FADE_TIME);
            radioOn = false;
        }
        if (who.equals("narrator")) return;
        voice = who.equals("andrew") ? SoundEffect.ANDREW_TALK
            : who.equals("lily") ? SoundEffect.LILY_TALK
            : SoundEffect.OTHER_TALK;
        SoundManager.playUi(voice);
    }

    // "sound: shop_buy" -> SoundEffect.SHOP_BUY
    private void playSound(String name) {
        try {
            SoundManager.playUi(SoundEffect.valueOf(name.trim().toUpperCase()));
        } catch (IllegalArgumentException e) {
            Gdx.app.error("Story", "sound: " + name + ": no sound with that name (see audio/SoundEffect.java)");
        }
    }

    // the cutscene is over: the radio goes quiet
    private void stopRadio() {
        if (radioOn) SoundManager.stopUi(SoundEffect.RADIO);
        radioOn = false;
    }

    private void stopVoice() {
        if (voice == null) return;
        SoundManager.stopUi(voice);
        voice = null;
    }

    private void next() {
        if (saying != null && typed < saying.getText().length()) {
            typed = saying.getText().length();   // first click: show the whole line
            stopVoice();
            return;
        }
        stopVoice();
        continueHintLines = Math.max(0, continueHintLines - 1);   // one more line read
        runUntilSomethingToShow();
    }

    private void setBackground(String name) {
        if (name.equals(backgroundName)) return;
        backgroundName = name;
        background = picture(name);
        fadeTimer = FADE_TIME;
        clearCharacters();       // new place: characters appear again as they talk
    }

    private void clearCharacters() {
        left.clear();
        right.clear();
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

        if (inputDelay > 0f || choiceTimer < CHOICE_LOCK) return;   // a moment to read it first
        boolean pick = Gdx.input.isKeyJustPressed(Input.Keys.SPACE) || Gdx.input.isKeyJustPressed(Input.Keys.ENTER);
        for (int i = 0; i < options.length && i < 9; i++) {      // [1], [2]: pick that one straight away
            if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1 + i)) {
                hover = i;
                pick = true;
            }
        }
        if (Gdx.input.justTouched()) {
            if (underMouse == -1) return;   // clicked beside the options: ignore
            hover = underMouse;
            pick = true;
        }
        if (!pick) return;

        SoundManager.playUi(SoundEffect.DIALOGUE_SKIP);
        String target = choosing.getTargets()[hover];
        choosing = null;
        startScene(target);
    }

    private float buttonY(int i) {
        return BUTTON_TOP - BUTTON_H - i * (BUTTON_H + BUTTON_GAP);   // bottom of button i
    }

    private int optionUnderMouse() {
        viewport.unproject(mouse.set(Gdx.input.getX(), Gdx.input.getY(), 0));
        float x = (SCREEN_W - BUTTON_W) / 2f;
        for (int i = 0; i < choosing.getOptions().length; i++) {
            float y = buttonY(i);
            if (mouse.x >= x && mouse.x <= x + BUTTON_W && mouse.y >= y && mouse.y <= y + BUTTON_H) return i;
        }
        return -1;
    }

    // ---- drawing ----

    private void draw() {
        viewport.apply();
        ScreenUtils.clear(0f, 0f, 0f, 1f);
        batch.setProjectionMatrix(camera.combined);
        shape.setProjectionMatrix(camera.combined);

        if (card != null) {
            drawCard();
            return;
        }

        batch.begin();
        drawBackground();
        String talking = saying != null ? pictureName(saying.getSpeaker()) : null;
        drawSlot(left, talking);
        drawSlot(right, talking);
        batch.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        if (fadeTimer > 0f) {
            shape.begin(ShapeRenderer.ShapeType.Filled);
            shape.setColor(0f, 0f, 0f, fadeTimer / FADE_TIME);
            shape.rect(0, 0, SCREEN_W, SCREEN_H);
            shape.end();
        }

        if (choosing != null) {
            drawChoiceScreen();
        } else {
            batch.begin();
            drawBox();
            drawLineText();
            batch.end();
        }
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    // the time-skip card: its picture (or black), the words in the middle; both fade in, then out just before
    // it goes on
    private void drawCard() {
        float a = Math.min(1f, cardTimer / CARD_FADE);
        a = Math.min(a, Math.max(0f, (CARD_TIME - cardTimer) / CARD_FADE));
        batch.begin();
        if (cardPicture != null) {
            float scale = Math.min(SCREEN_W / cardPicture.getWidth(), SCREEN_H / cardPicture.getHeight());
            float w = cardPicture.getWidth() * scale, h = cardPicture.getHeight() * scale;
            batch.setColor(a, a, a, 1f);   // fades in from black and back out (like the words)
            batch.draw(cardPicture, (SCREEN_W - w) / 2f, (SCREEN_H - h) / 2f, w, h);
            batch.setColor(Color.WHITE);
        }
        choiceTitleFont.setColor(NAME_TEXT.r, NAME_TEXT.g, NAME_TEXT.b, a);
        choiceTitleFont.draw(batch, card.toUpperCase(), 0, SCREEN_H / 2f + choiceTitleFont.getCapHeight() / 2f,
            SCREEN_W, Align.center, true);
        choiceTitleFont.setColor(Color.WHITE);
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
        return r == null ? 0f : r.getRegionWidth() * characterHeight(name) / r.getRegionHeight();
    }

    private float characterHeight(String name) {
        TextureRegion r = character(name);
        if (r == null) return 0f;
        return Boolean.TRUE.equals(portraitScale.get(name)) ? r.getRegionHeight() * PORTRAIT_SCALE : CHARACTER_HEIGHT;
    }

    // one side: the picture, and the one before it fading out on top (expression or person changed)
    private void drawSlot(Slot slot, String talking) {
        if (slot.pic == null) return;
        float delta = Gdx.graphics.getDeltaTime();
        slot.swap = Math.min(1f, slot.swap + delta / SWAP_TIME);
        float target = talking == null || slot.who.equals(talking) ? 1f : NOT_TALKING;
        float step = delta / SHADE_TIME * (1f - NOT_TALKING);   // dims / lights up gradually
        slot.shade = slot.shade < target ? Math.min(target, slot.shade + step) : Math.max(target, slot.shade - step);

        drawCharacter(slot.pic, slot.who, slot.isLeft, slot.shade, 1f);
        if (slot.swap < 1f && slot.oldPic != null) {
            float t = slot.swap * slot.swap * (3f - 2f * slot.swap);   // smoothstep: eases in and out
            drawCharacter(slot.oldPic, slot.oldWho, slot.isLeft, slot.shade, 1f - t);
        }
    }

    // drawn on its side of the screen, turned to face the middle (toward whoever they're talking to)
    private void drawCharacter(String name, String who, boolean onLeft, float shade, float alpha) {
        TextureRegion r = character(name);
        if (r == null) return;
        float w = characterWidth(name), h = characterHeight(name);
        float x = onLeft ? CHARACTER_EDGE : SCREEN_W - CHARACTER_EDGE - w;
        boolean facesRight = java.util.Arrays.asList(FACES_RIGHT).contains(who);
        boolean flip = onLeft != facesRight;   // on the left it should look right, on the right look left
        batch.setColor(shade, shade, shade, alpha);
        if (flip) batch.draw(r, x + w, CHARACTER_Y, -w, h);   // negative width: mirrored
        else batch.draw(r, x, CHARACTER_Y, w, h);
        batch.setColor(Color.WHITE);
    }

    // the dialogue box picture, and the nameplate on its upper left with the speaker's name
    private void drawBox() {
        batch.setColor(Color.WHITE);
        batch.draw(dialogueBox, BOX_X, BOX_Y, BOX_W, BOX_H);

        String name = speakerLabel();
        if (name != null) {
            layout.setText(nameFont, name);
            float w = Math.max(NAME_W, layout.width + NAME_W_PAD * 2);   // long names stretch the plate
            float y = BOX_Y + BOX_H - NAME_OVERLAP;
            batch.draw(nameplate, NAME_X, y, w, NAME_H);
            nameFont.setColor(NAME_TEXT);
            nameFont.draw(batch, name, NAME_X, y + NAME_H / 2f + nameFont.getCapHeight() / 2f, w, Align.center, false);
            nameFont.setColor(Color.WHITE);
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

        String text = saying.getText();
        String shown = text.substring(0, Math.min(text.length(), (int) typed));
        float width = BOX_W - TEXT_PAD * 2;
        boolean narrator = saying.getSpeaker().equalsIgnoreCase("narrator");
        lineFont.setColor(narrator ? NARRATOR_TEXT : BOX_TEXT);
        lineFont.draw(batch, shown, BOX_X + TEXT_PAD, BOX_Y + BOX_H - TEXT_PAD, width,
            narrator ? Align.center : Align.left, true);

        // first lines of the game: how to go on, bottom-right of the box (left of the blinking arrow)
        if (continueHintLines > 0) {
            float oldX = font.getData().scaleX, oldY = font.getData().scaleY;
            font.getData().setScale(oldX * 0.7f, oldY * 0.7f);
            font.setColor(HINT_TEXT);
            String hint = "[SPACE] / [ENTER] / [CLICK] to continue";
            float hintW = KeyText.width(font, hint, 26f);
            KeyText.draw(batch, font, hint, BOX_X + BOX_W - 70f - hintW, BOX_Y + 30f, 26f);
            font.getData().setScale(oldX, oldY);
            font.setColor(Color.WHITE);
        }
    }

    // the choice: the scene goes dark, a big yellow title, and one big button per option in the middle.
    // The one picked by the mouse / W S is red and gently pulses. SPACE can't pick for the first moment.
    private void drawChoiceScreen() {
        String[] options = choosing.getOptions();
        float in = Math.min(1f, choiceTimer / CHOICE_FADE);         // fade in
        float pulse = 0.5f + 0.5f * (float) Math.sin(choiceTimer * 5f);
        float bx = (SCREEN_W - BUTTON_W) / 2f;

        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(0f, 0f, 0f, CHOICE_DIM * in);
        shape.rect(0, 0, SCREEN_W, SCREEN_H);
        for (int i = 0; i < options.length; i++) {
            boolean on = i == hover;
            float grow = on ? 6f + 3f * pulse : 0f;                 // the picked one is a bit bigger
            float x = bx - grow, y = buttonY(i) - grow / 2f, w = BUTTON_W + grow * 2f, h = BUTTON_H + grow;
            if (on) {   // a glowing yellow frame round it
                shape.setColor(CHOICE_TITLE.r, CHOICE_TITLE.g, CHOICE_TITLE.b, in * (0.45f + 0.55f * pulse));
                shape.rect(x - 4f, y - 4f, w + 8f, h + 8f);
            }
            shape.setColor(BUTTON_EDGE_COLOR.r, BUTTON_EDGE_COLOR.g, BUTTON_EDGE_COLOR.b, in);
            shape.rect(x, y, w, h);
            Color fill = on ? PICKED : BUTTON_FILL;
            shape.setColor(fill.r, fill.g, fill.b, in);
            shape.rect(x + BUTTON_EDGE, y + BUTTON_EDGE, w - BUTTON_EDGE * 2f, h - BUTTON_EDGE * 2f);
        }
        shape.end();

        batch.begin();
        // title, with a little drop-in as it appears
        choiceTitleFont.setColor(CHOICE_TITLE.r, CHOICE_TITLE.g, CHOICE_TITLE.b, in);
        choiceTitleFont.draw(batch, "WHAT SHOULD WE DO?", 0, CHOICE_TITLE_Y + 20f * (1f - in), SCREEN_W, Align.center, false);
        font.setColor(1f, 0.97f, 0.85f, 0.85f * in);
        font.draw(batch, "This choice changes how the day goes.", 0, CHOICE_TITLE_Y - 56f, SCREEN_W, Align.center, false);

        // options: [1] Stay home...   [2] Go, but...
        for (int i = 0; i < options.length; i++) {
            boolean on = i == hover;
            float mid = buttonY(i) + BUTTON_H / 2f;
            String text = (i < 9 ? "[" + (i + 1) + "]  " : "") + options[i];
            Color c = on ? NAME_TEXT : BOX_TEXT;
            nameFont.setColor(c.r, c.g, c.b, in);
            float w = KeyText.width(nameFont, text, 34f);
            KeyText.draw(batch, nameFont, text, (SCREEN_W - w) / 2f, mid, 34f);
        }

        // how to pick: shows once SPACE works
        if (choiceTimer >= CHOICE_LOCK) {
            float a = Math.min(1f, (choiceTimer - CHOICE_LOCK) / 0.3f);
            float oldX = font.getData().scaleX, oldY = font.getData().scaleY;
            font.getData().setScale(oldX * 0.75f, oldY * 0.75f);
            font.setColor(1f, 1f, 1f, 0.8f * a);
            String hint = "[W] / [S] to choose   [SPACE] to confirm";
            float hw = KeyText.width(font, hint, 26f);
            KeyText.draw(batch, font, hint, (SCREEN_W - hw) / 2f, buttonY(options.length - 1) - 50f, 26f);
            font.getData().setScale(oldX, oldY);
        }
        font.setColor(Color.WHITE);
        nameFont.setColor(Color.WHITE);
        choiceTitleFont.setColor(Color.WHITE);
        batch.end();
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
            boolean portrait = file.path().contains("portraits/");
            portraitScale.put(name, portrait);
            region = maxX < 0 || portrait   // portraits: the whole picture, so every face keeps its place
                ? new TextureRegion(t)                                            // all see-through: use as is
                : new TextureRegion(t, minX, minY, maxX - minX + 1, maxY - minY + 1);
        } else {
            Gdx.app.log("Story", "no picture for '" + name + "' yet (that's ok)");
        }
        characters.put(name, region);
        return region;
    }

    // a Pixel Operator font, no outline (dark text on the cream box), coloured when drawn
    private BitmapFont makeFont(String path, int size) {
        return makeFont(path, size, Texture.TextureFilter.Nearest);
    }

    // same, with this texture filter (Nearest for pixel fonts, Linear for smooth ones like VL Gothic)
    private BitmapFont makeFont(String path, int size, Texture.TextureFilter filter) {
        FreeTypeFontGenerator gen = new FreeTypeFontGenerator(Gdx.files.internal(path));
        FreeTypeFontGenerator.FreeTypeFontParameter p = new FreeTypeFontGenerator.FreeTypeFontParameter();
        p.size = size;
        p.color = Color.WHITE;
        p.minFilter = filter;
        p.magFilter = filter;
        BitmapFont f = gen.generateFont(p);
        gen.dispose();
        return f;
    }

    // a font with a dark outline (for text on top of the picture, not on the cream box)
    private BitmapFont makeOutlinedFont(String path, int size, int border) {
        FreeTypeFontGenerator gen = new FreeTypeFontGenerator(Gdx.files.internal(path));
        FreeTypeFontGenerator.FreeTypeFontParameter p = new FreeTypeFontGenerator.FreeTypeFontParameter();
        p.size = size;
        p.color = Color.WHITE;
        p.borderWidth = border;
        p.borderColor = BUTTON_EDGE_COLOR;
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
        lineFont.dispose();
        nameFont.dispose();
        choiceTitleFont.dispose();
        dialogueBox.dispose();
        nameplate.dispose();
    }
}
