package com.DiceGoddess.UntilClass;

import com.DiceGoddess.UntilClass.audio.SoundEffect;
import com.DiceGoddess.UntilClass.audio.SoundManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ExtendViewport;

// The OPTIONS window (ui/options_panel.png), in two tabs:
//   AUDIO    = a MUSIC and an SFX slider
//   GRAPHICS = FULLSCREEN on / off (the same as F11, see ScreenMode)
// Drawn on top of whatever is already on screen (the title or the pause menu).
//
// Mouse: click a tab, drag a slider, click the OFF / ON switch, click the red X to close.
// Keys:  TAB (or Q / E) changes tab, W/S or Up/Down picks a row, A/D or Left/Right changes it
//        (ENTER / SPACE flips the switch too), Esc closes.
// The volumes are saved when the window closes; fullscreen is saved as soon as it changes.
public class OptionsPanel {

    // ---- change these numbers to adjust the look ----
    private static final float SCREEN_W = 1280f;
    private static final float SCREEN_H = 720f;
    private static final float PANEL_SCALE = 1f;
    private static final float DARKEN = 0.4f;          // extra dimming behind the window
    private static final int FONT_SIZE = 28;
    private static final float KEY_STEP = 0.1f;        // how much one key press moves a slider

    // spots in options_panel.png, in picture pixels measured from the TOP-LEFT corner
    private static final float CLOSE_LEFT = 549f, CLOSE_RIGHT = 603f, CLOSE_TOP = 42f, CLOSE_BOTTOM = 95f;
    private static final float INNER_LEFT = 49f, INNER_TOP = 109f;
    private static final float INNER_W = 542f;         // width of the inner box (the picture is 640 wide)

    // the two tabs along the top of the inner box (picture pixels from the inner box's top-left)
    private static final float TAB_Y = 50f;            // middle of the tab words
    private static final float TAB_UNDERLINE = 5f;     // the line under the open tab
    private static final float TAB_PAD = 14f;          // how far the line (and the click area) goes past the word

    // rows inside the window (picture pixels from the inner box's top-left)
    private static final float LABEL_X = 40f;
    private static final float TRACK_X = 170f;
    private static final float TRACK_W = 240f;
    private static final float TRACK_H = 12f;
    private static final float KNOB_W = 18f, KNOB_H = 34f;
    private static final float FIRST_ROW_Y = 140f;     // centre of the first row
    private static final float ROW_SPACING = 120f;
    // the OFF / ON switch on the GRAPHICS tab: two halves, the chosen one filled
    private static final float SWITCH_X = 290f, SWITCH_W = 180f, SWITCH_H = 44f, SWITCH_EDGE = 3f;

    private static final Color TEXT = new Color(0.16f, 0.12f, 0.27f, 1f);       // dark purple, like the frame
    private static final Color SELECTED = new Color(0.85f, 0.45f, 0.1f, 1f);     // orange, like the menus
    private static final Color FADED = new Color(0.16f, 0.12f, 0.27f, 0.45f);    // the tab that isn't open
    private static final Color TRACK = new Color(0.66f, 0.61f, 0.5f, 1f);        // the tan of the inner border
    private static final Color FILL = new Color(0.33f, 0.24f, 0.5f, 1f);
    private static final Color KNOB = new Color(0.16f, 0.12f, 0.27f, 1f);
    private static final Color CREAM = new Color(0.95f, 0.92f, 0.83f, 1f);
    // --------------------------------------------------

    private static final int AUDIO = 0, GRAPHICS = 1;
    private static final String[] TABS = {"AUDIO", "GRAPHICS"};
    private static final String[] AUDIO_LABELS = {"MUSIC", "SFX"};
    private static final String[] GRAPHICS_LABELS = {"FULLSCREEN"};

    private final SoundManager sound;
    private final OrthographicCamera camera = new OrthographicCamera();
    private final ExtendViewport viewport = new ExtendViewport(SCREEN_W, SCREEN_H, camera);
    private final SpriteBatch batch = new SpriteBatch();
    private final ShapeRenderer shape = new ShapeRenderer();
    private final Texture panel;
    private final BitmapFont font;
    private final GlyphLayout layout = new GlyphLayout();
    private final Vector3 mouse = new Vector3();

    private int tab = AUDIO;
    private int selected = 0;
    private int dragging = -1;      // slider being dragged with the mouse, or -1
    private boolean wasOverClose = false;   // mouse was on the red X last frame
    private int lastHover = -1;     // tab / switch under the mouse last frame (for the hover sound)

    public OptionsPanel(SoundManager sound) {
        this.sound = sound;
        panel = new Texture("ui/options_panel.png");
        panel.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        FreeTypeFontGenerator gen = new FreeTypeFontGenerator(Gdx.files.internal("fonts/menu.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter p = new FreeTypeFontGenerator.FreeTypeFontParameter();
        p.size = FONT_SIZE;
        p.color = Color.WHITE;   // tinted with setColor when drawn
        p.minFilter = Texture.TextureFilter.Nearest;
        p.magFilter = Texture.TextureFilter.Nearest;
        font = gen.generateFont(p);
        gen.dispose();
    }

    // call when the window opens (it always opens on AUDIO)
    public void open() {
        tab = AUDIO;
        selected = 0;
        dragging = -1;
        wasOverClose = true;   // no hover sound if the mouse happens to be on the X as it opens
        lastHover = -1;
    }

    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    // ---- where things are on screen ----
    private float panelW() { return panel.getWidth() * PANEL_SCALE; }
    private float panelH() { return panel.getHeight() * PANEL_SCALE; }
    private float panelX() { return (viewport.getWorldWidth() - panelW()) / 2f; }
    private float panelY() { return (viewport.getWorldHeight() - panelH()) / 2f; }
    // picture pixel (from the top-left) -> screen x / y
    private float sx(float px) { return panelX() + px * PANEL_SCALE; }
    private float sy(float py) { return panelY() + panelH() - py * PANEL_SCALE; }

    private float trackLeft() { return sx(INNER_LEFT + TRACK_X); }
    private float trackWidth() { return TRACK_W * PANEL_SCALE; }
    private float rowY(int row) { return sy(INNER_TOP + FIRST_ROW_Y + row * ROW_SPACING); }

    // middle of tab i: the inner box split in two halves
    private float tabMidX(int i) { return sx(INNER_LEFT + INNER_W * (i + 0.5f) / TABS.length); }
    private float tabY() { return sy(INNER_TOP + TAB_Y); }
    private float tabHalfW(int i) {
        layout.setText(font, TABS[i]);
        return layout.width / 2f + TAB_PAD;
    }

    private float switchLeft() { return sx(INNER_LEFT + SWITCH_X); }
    private float switchW() { return SWITCH_W * PANEL_SCALE; }
    private float switchH() { return SWITCH_H * PANEL_SCALE; }

    private String[] labels() { return tab == AUDIO ? AUDIO_LABELS : GRAPHICS_LABELS; }

    private float getValue(int row) {
        return row == 0 ? sound.getMusicVolume() : sound.getSfxVolume();
    }

    private void setValue(int row, float value) {
        if (row == 0) sound.setMusicVolume(value);
        else sound.setSfxVolume(value);
    }

    private void switchTab(int to) {
        if (to == tab) return;
        tab = to;
        selected = 0;
        dragging = -1;
        sound.play(SoundEffect.BUTTON_PRESS);
    }

    private void setFullscreen(boolean on) {
        if (on == ScreenMode.isFullscreen()) return;
        ScreenMode.set(on);
        sound.play(SoundEffect.BUTTON_PRESS);
    }

    // returns true when the window was closed this frame
    public boolean render(float delta) {
        boolean close = false;
        String[] labels = labels();

        // ---- keyboard ----
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) close = true;
        if (Gdx.input.isKeyJustPressed(Input.Keys.TAB)) switchTab(1 - tab);
        if (Gdx.input.isKeyJustPressed(Input.Keys.Q)) switchTab(AUDIO);
        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) switchTab(GRAPHICS);
        labels = labels();
        if (Gdx.input.isKeyJustPressed(Input.Keys.W) || Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
            selected = (selected + labels.length - 1) % labels.length;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.S) || Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            selected = (selected + 1) % labels.length;
        }
        boolean left = Gdx.input.isKeyJustPressed(Input.Keys.A) || Gdx.input.isKeyJustPressed(Input.Keys.LEFT);
        boolean right = Gdx.input.isKeyJustPressed(Input.Keys.D) || Gdx.input.isKeyJustPressed(Input.Keys.RIGHT);
        if (tab == AUDIO) {
            float step = left ? -KEY_STEP : right ? KEY_STEP : 0f;
            if (step != 0f) {
                // round to whole steps so 10 presses always reach 0 or 100%
                setValue(selected, Math.round((getValue(selected) + step) / KEY_STEP) * KEY_STEP);
                if (selected == 1) sound.play(SoundEffect.BUTTON_PRESS);   // hear the new SFX level
            }
        } else {
            if (left) setFullscreen(false);
            if (right) setFullscreen(true);
            if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
                setFullscreen(!ScreenMode.isFullscreen());
            }
        }

        // ---- mouse ----
        viewport.apply();
        mouse.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        viewport.unproject(mouse);

        // the red X is the exit button: hover sound when the mouse moves onto it
        boolean overClose = mouse.x >= sx(CLOSE_LEFT) && mouse.x <= sx(CLOSE_RIGHT)
            && mouse.y >= sy(CLOSE_BOTTOM) && mouse.y <= sy(CLOSE_TOP);
        if (overClose && !wasOverClose) sound.play(SoundEffect.HOVER);
        wasOverClose = overClose;

        // tabs and the switch: hover sound too
        int hover = tabUnderMouse();
        if (hover == -1 && tab == GRAPHICS && overSwitch()) hover = 10;
        if (hover != -1 && hover != lastHover) sound.play(SoundEffect.HOVER);
        lastHover = hover;

        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            if (overClose) close = true;
            int clickedTab = tabUnderMouse();
            if (clickedTab != -1) {
                switchTab(clickedTab);
            } else if (tab == AUDIO) {
                for (int i = 0; i < AUDIO_LABELS.length; i++) {
                    // the slider row is easy to grab: anywhere from the label to a bit past the track
                    boolean inRow = Math.abs(mouse.y - rowY(i)) <= KNOB_H * PANEL_SCALE;
                    boolean inX = mouse.x >= sx(INNER_LEFT + LABEL_X) && mouse.x <= trackLeft() + trackWidth() + 20f;
                    if (inRow && inX) {
                        dragging = i;
                        selected = i;
                    }
                }
            } else if (overSwitch()) {
                // click the OFF half or the ON half
                setFullscreen(mouse.x >= switchLeft() + switchW() / 2f);
            }
        }
        if (dragging != -1) {
            if (Gdx.input.isButtonPressed(Input.Buttons.LEFT)) {
                setValue(dragging, (mouse.x - trackLeft()) / trackWidth());
            } else {
                if (dragging == 1) sound.play(SoundEffect.BUTTON_PRESS);   // let go: hear the new SFX level
                dragging = -1;
            }
        }

        draw();

        if (close) {
            sound.play(SoundEffect.BUTTON_PRESS);
            sound.saveVolumes();
            dragging = -1;
        }
        return close;
    }

    private int tabUnderMouse() {
        float h = font.getCapHeight() / 2f + 12f;
        for (int i = 0; i < TABS.length; i++) {
            if (Math.abs(mouse.x - tabMidX(i)) <= tabHalfW(i) && Math.abs(mouse.y - tabY()) <= h) return i;
        }
        return -1;
    }

    private boolean overSwitch() {
        float y = rowY(0);
        return mouse.x >= switchLeft() && mouse.x <= switchLeft() + switchW()
            && Math.abs(mouse.y - y) <= switchH() / 2f;
    }

    private void draw() {
        batch.setProjectionMatrix(camera.combined);
        shape.setProjectionMatrix(camera.combined);
        float worldW = viewport.getWorldWidth();
        float worldH = viewport.getWorldHeight();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(0f, 0f, 0f, DARKEN);
        shape.rect(0, 0, worldW, worldH);
        shape.end();

        batch.begin();
        batch.draw(panel, panelX(), panelY(), panelW(), panelH());
        batch.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);   // batch.end() turned blending off
        shape.begin(ShapeRenderer.ShapeType.Filled);
        // red X lights up while the mouse is on it
        if (wasOverClose) {
            shape.setColor(1f, 1f, 1f, 0.3f);
            shape.rect(sx(CLOSE_LEFT), sy(CLOSE_BOTTOM), (CLOSE_RIGHT - CLOSE_LEFT) * PANEL_SCALE,
                (CLOSE_BOTTOM - CLOSE_TOP) * PANEL_SCALE);
        }
        // a line under the open tab, and a thin one across the whole box under both tabs
        float lineY = tabY() - font.getCapHeight() / 2f - 12f;
        shape.setColor(TRACK);
        shape.rect(sx(INNER_LEFT + 20f), lineY, (INNER_W - 40f) * PANEL_SCALE, 2f);
        shape.setColor(SELECTED);
        shape.rect(tabMidX(tab) - tabHalfW(tab), lineY - TAB_UNDERLINE / 2f, tabHalfW(tab) * 2f, TAB_UNDERLINE);

        if (tab == AUDIO) drawSliders();
        else drawSwitch();
        shape.end();

        // words
        batch.begin();
        for (int i = 0; i < TABS.length; i++) {
            font.setColor(i == tab ? SELECTED : FADED);
            font.draw(batch, TABS[i], tabMidX(i) - 150f, tabY() + font.getCapHeight() / 2f, 300f, Align.center, false);
        }
        String[] labels = labels();
        for (int i = 0; i < labels.length; i++) {
            font.setColor(i == selected ? SELECTED : TEXT);
            float textY = rowY(i) + font.getCapHeight() / 2f;   // font.draw uses y as the top of the text
            font.draw(batch, labels[i], sx(INNER_LEFT + LABEL_X), textY);
            if (tab == AUDIO) {
                String percent = Math.round(getValue(i) * 100f) + "%";
                font.draw(batch, percent, trackLeft() + trackWidth() + 30f, textY);
            }
        }
        if (tab == GRAPHICS) {
            boolean on = ScreenMode.isFullscreen();
            float textY = rowY(0) + font.getCapHeight() / 2f;
            float half = switchW() / 2f;
            font.setColor(on ? TEXT : CREAM);
            font.draw(batch, "OFF", switchLeft(), textY, half, Align.center, false);
            font.setColor(on ? CREAM : TEXT);
            font.draw(batch, "ON", switchLeft() + half, textY, half, Align.center, false);
            font.setColor(TEXT);
        }
        font.setColor(TEXT);
        String hint = "[ESC] TO CLOSE";
        float hintW = KeyText.width(font, hint, 30f);
        KeyText.draw(batch, font, hint, panelX() + (panelW() - hintW) / 2f, sy(INNER_TOP + 400f) - font.getCapHeight() / 2f, 30f);
        font.setColor(Color.WHITE);
        batch.end();
    }

    // AUDIO: slider tracks, filled part and knobs
    private void drawSliders() {
        for (int i = 0; i < AUDIO_LABELS.length; i++) {
            float y = rowY(i);
            float h = TRACK_H * PANEL_SCALE;
            float knobW = KNOB_W * PANEL_SCALE, knobH = KNOB_H * PANEL_SCALE;
            float knobX = trackLeft() + getValue(i) * trackWidth();
            shape.setColor(TRACK);
            shape.rect(trackLeft(), y - h / 2f, trackWidth(), h);
            shape.setColor(FILL);
            shape.rect(trackLeft(), y - h / 2f, knobX - trackLeft(), h);
            shape.setColor(i == selected ? SELECTED : KNOB);
            shape.rect(knobX - knobW / 2f, y - knobH / 2f, knobW, knobH);
        }
    }

    // GRAPHICS: the OFF / ON switch, a frame with the chosen half filled
    private void drawSwitch() {
        boolean on = ScreenMode.isFullscreen();
        float x = switchLeft(), w = switchW(), h = switchH(), y = rowY(0) - h / 2f, e = SWITCH_EDGE;
        shape.setColor(selected == 0 ? SELECTED : KNOB);   // frame (orange while picked with the keys)
        shape.rect(x, y, w, h);
        shape.setColor(TRACK);
        shape.rect(x + e, y + e, w - 2 * e, h - 2 * e);
        shape.setColor(FILL);
        float half = (w - 2 * e) / 2f;
        shape.rect(on ? x + e + half : x + e, y + e, half, h - 2 * e);
    }

    public void dispose() {
        batch.dispose();
        shape.dispose();
        panel.dispose();
        font.dispose();
    }
}
