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
import com.badlogic.gdx.utils.viewport.ExtendViewport;

// The OPTIONS window (ui/options_panel.png) with a MUSIC and an SFX slider.
// Drawn on top of whatever is already on screen (the pause menu).
//
// Mouse: drag a slider, click the red X to close.
// Keys:  W/S or Up/Down picks a slider, A/D or Left/Right changes it, Esc closes.
// The volumes are saved when the window closes.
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

    // slider layout inside the window (picture pixels from the inner box's top-left)
    private static final float LABEL_X = 40f;
    private static final float TRACK_X = 170f;
    private static final float TRACK_W = 240f;
    private static final float TRACK_H = 12f;
    private static final float KNOB_W = 18f, KNOB_H = 34f;
    private static final float FIRST_ROW_Y = 140f;     // centre of the first slider
    private static final float ROW_SPACING = 120f;

    private static final Color TEXT = new Color(0.16f, 0.12f, 0.27f, 1f);       // dark purple, like the frame
    private static final Color SELECTED = new Color(0.85f, 0.45f, 0.1f, 1f);     // orange, like the menus
    private static final Color TRACK = new Color(0.66f, 0.61f, 0.5f, 1f);        // the tan of the inner border
    private static final Color FILL = new Color(0.33f, 0.24f, 0.5f, 1f);
    private static final Color KNOB = new Color(0.16f, 0.12f, 0.27f, 1f);
    // --------------------------------------------------

    private static final String[] LABELS = {"MUSIC", "SFX"};

    private final SoundManager sound;
    private final OrthographicCamera camera = new OrthographicCamera();
    private final ExtendViewport viewport = new ExtendViewport(SCREEN_W, SCREEN_H, camera);
    private final SpriteBatch batch = new SpriteBatch();
    private final ShapeRenderer shape = new ShapeRenderer();
    private final Texture panel;
    private final BitmapFont font;
    private final GlyphLayout layout = new GlyphLayout();
    private final Vector3 mouse = new Vector3();

    private int selected = 0;
    private int dragging = -1;      // slider being dragged with the mouse, or -1
    private boolean wasOverClose = false;   // mouse was on the red X last frame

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

    // call when the window opens
    public void open() {
        selected = 0;
        dragging = -1;
        wasOverClose = true;   // no hover sound if the mouse happens to be on the X as it opens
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

    private float getValue(int row) {
        return row == 0 ? sound.getMusicVolume() : sound.getSfxVolume();
    }

    private void setValue(int row, float value) {
        if (row == 0) sound.setMusicVolume(value);
        else sound.setSfxVolume(value);
    }

    // returns true when the window was closed this frame
    public boolean render(float delta) {
        boolean close = false;

        // ---- keyboard ----
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) close = true;
        if (Gdx.input.isKeyJustPressed(Input.Keys.W) || Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
            selected = (selected + LABELS.length - 1) % LABELS.length;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.S) || Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            selected = (selected + 1) % LABELS.length;
        }
        float step = 0f;
        if (Gdx.input.isKeyJustPressed(Input.Keys.A) || Gdx.input.isKeyJustPressed(Input.Keys.LEFT)) step = -KEY_STEP;
        if (Gdx.input.isKeyJustPressed(Input.Keys.D) || Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)) step = KEY_STEP;
        if (step != 0f) {
            // round to whole steps so 10 presses always reach 0 or 100%
            setValue(selected, Math.round((getValue(selected) + step) / KEY_STEP) * KEY_STEP);
            if (selected == 1) sound.play(SoundEffect.BUTTON_PRESS);   // hear the new SFX level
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

        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            if (overClose) close = true;
            for (int i = 0; i < LABELS.length; i++) {
                // the slider row is easy to grab: anywhere from the label to a bit past the track
                boolean inRow = Math.abs(mouse.y - rowY(i)) <= KNOB_H * PANEL_SCALE;
                boolean inX = mouse.x >= sx(INNER_LEFT + LABEL_X) && mouse.x <= trackLeft() + trackWidth() + 20f;
                if (inRow && inX) {
                    dragging = i;
                    selected = i;
                }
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

        // red X lights up while the mouse is on it
        if (wasOverClose) {
            Gdx.gl.glEnable(GL20.GL_BLEND);   // batch.end() turned blending off
            shape.begin(ShapeRenderer.ShapeType.Filled);
            shape.setColor(1f, 1f, 1f, 0.3f);
            shape.rect(sx(CLOSE_LEFT), sy(CLOSE_BOTTOM), (CLOSE_RIGHT - CLOSE_LEFT) * PANEL_SCALE,
                (CLOSE_BOTTOM - CLOSE_TOP) * PANEL_SCALE);
            shape.end();
        }

        // slider tracks, filled part and knobs
        shape.begin(ShapeRenderer.ShapeType.Filled);
        for (int i = 0; i < LABELS.length; i++) {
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
        shape.end();

        // labels and percentages
        batch.begin();
        for (int i = 0; i < LABELS.length; i++) {
            font.setColor(i == selected ? SELECTED : TEXT);
            float textY = rowY(i) + font.getCapHeight() / 2f;   // font.draw uses y as the top of the text
            font.draw(batch, LABELS[i], sx(INNER_LEFT + LABEL_X), textY);
            String percent = Math.round(getValue(i) * 100f) + "%";
            layout.setText(font, percent);
            font.draw(batch, percent, trackLeft() + trackWidth() + 30f, textY);
        }
        font.setColor(TEXT);
        String hint = "[ESC] TO CLOSE";
        float hintW = KeyText.width(font, hint, 30f);
        KeyText.draw(batch, font, hint, panelX() + (panelW() - hintW) / 2f, sy(INNER_TOP + 400f) - font.getCapHeight() / 2f, 30f);
        font.setColor(Color.WHITE);
        batch.end();
    }

    public void dispose() {
        batch.dispose();
        shape.dispose();
        panel.dispose();
        font.dispose();
    }
}
