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
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;

public class TitleMenu {

    // ---- change these numbers to adjust the look ----
    private static final float SCREEN_W = 1280f;
    private static final float SCREEN_H = 720f;
    private static final int WAVE_FRAMES = 4;      // how many frames are in wave.png
    private static final float WAVE_SCALE = 4f;
    private static final float LOGO_SCALE = 1.5f;
    private static final float ARROW_SCALE = 3f;
    private static final float LOGO_X = 115f;
    private static final float LOGO_TOP_Y = 660f;
    private static final float MENU_X = 120f;
    private static final float MENU_TOP_Y = 370f;
    private static final float MENU_SPACING = 58f;
    private static final int FONT_SIZE = 36;
    private static final float DARKEN = 0.5f;      // how dark the pause background gets (0 = none, 1 = black)
    // --------------------------------------------------

    private OrthographicCamera camera;
    private ExtendViewport viewport;  // fills the whole window, so there are no black bars
    private SpriteBatch batch;
    private ShapeRenderer shape;
    private Texture logo, arrow, waveTex;
    private TitleBackground titleBackground;  // animated sunny -> cloudy -> rainy background (title only)
    private TextureRegion[] waveFrames;
    private BitmapFont font;
    private Rain rain;
    private float stateTime = 0f;
    private int selected = 0;
    private String[] items;
    private TextureRegion background;  // if set, drawn instead of the title background (used by the pause menu)
    private Color orange = new Color(1f, 0.6f, 0.2f, 1f);
    private GlyphLayout layout = new GlyphLayout();  // used to measure menu words
    private Vector3 mouse = new Vector3();           // mouse position in game coordinates
    private int lastMouseX = -1, lastMouseY = -1;    // mouse position last frame (screen pixels)
    private int lastHovered = -1;                    // word under the mouse last frame (for the hover sound)

    // the main title screen
    public TitleMenu() {
        this(new String[]{"NEW GAME", "HOW TO PLAY", "OPTIONS", "QUIT GAME"});
    }

    // a menu with your own words, e.g. the pause menu
    public TitleMenu(String[] menuItems) {
        items = menuItems;
        camera = new OrthographicCamera();
        viewport = new ExtendViewport(SCREEN_W, SCREEN_H, camera);
        batch = new SpriteBatch();
        shape = new ShapeRenderer();

        logo = loadTexture("ui/logo.png");
        arrow = loadTexture("ui/arrow.png");
        waveTex = loadTexture("ui/wave.png");

        int frameW = waveTex.getWidth() / WAVE_FRAMES;
        waveFrames = new TextureRegion[WAVE_FRAMES];
        for (int i = 0; i < WAVE_FRAMES; i++) {
            waveFrames[i] = new TextureRegion(waveTex, i * frameW, 0, frameW, waveTex.getHeight());
        }

        FreeTypeFontGenerator gen = new FreeTypeFontGenerator(Gdx.files.internal("fonts/menu.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter p = new FreeTypeFontGenerator.FreeTypeFontParameter();
        p.size = FONT_SIZE;
        p.color = Color.WHITE;
        p.borderWidth = 3;
        p.borderColor = Color.BLACK;
        p.minFilter = Texture.TextureFilter.Nearest;
        p.magFilter = Texture.TextureFilter.Nearest;
        font = gen.generateFont(p);
        gen.dispose();

        rain = new Rain(250, SCREEN_W, SCREEN_H);

        // remember where the mouse starts, so it doesn't count as "moved" on frame one
        lastMouseX = Gdx.input.getX();
        lastMouseY = Gdx.input.getY();
    }

    private Texture loadTexture(String path) {
        Texture t = new Texture(path);
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return t;
    }

    // show this picture behind the menu instead of the title background,
    // and start again with the first word selected
    public void setBackground(TextureRegion picture) {
        background = picture;
        selected = 0;
    }

    // change the words (e.g. the title with or without RESUME GAME), with the first one selected
    public void setItems(String[] menuItems) {
        items = menuItems;
        selected = 0;
        lastHovered = -1;
    }

    public void resize(int width, int height) {
        viewport.update(width, height, true);
        // make the rain cover the whole window
        rain = new Rain(250, viewport.getWorldWidth(), viewport.getWorldHeight());
    }

    // if the window is taller than 1280x720, this is the extra space at the top.
    // we add it to the logo and menu heights so they stay near the top-left.
    private float extraTop() {
        return viewport.getWorldHeight() - SCREEN_H;
    }

    // returns -1 normally, or the number of the item the player chose
    public int render(float delta) {
        return render(delta, true);
    }

    // handleInput = false: only draw (e.g. while the Options window is open on top)
    public int render(float delta, boolean handleInput) {
        stateTime += delta;
        rain.update(delta);

        int chosen = -1;
        if (!handleInput) {
            lastMouseX = Gdx.input.getX();
            lastMouseY = Gdx.input.getY();
            draw(delta);
            return -1;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.W) || Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
            selected = (selected + items.length - 1) % items.length;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.S) || Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            selected = (selected + 1) % items.length;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            chosen = selected;
        }

        // mouse: turn the screen position into game coordinates
        mouse.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        viewport.unproject(mouse);
        int hovered = itemUnderMouse(mouse.x, mouse.y);
        if (hovered != -1 && hovered != lastHovered) SoundManager.playUi(SoundEffect.HOVER);
        lastHovered = hovered;

        // only move the selection when the mouse really moved,
        // so the keyboard still works while the mouse sits still
        boolean mouseMoved = Gdx.input.getX() != lastMouseX || Gdx.input.getY() != lastMouseY;
        lastMouseX = Gdx.input.getX();
        lastMouseY = Gdx.input.getY();
        if (mouseMoved && hovered != -1) {
            selected = hovered;
        }

        // left click on a word chooses it, just like Enter
        if (hovered != -1 && Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            selected = hovered;
            chosen = hovered;
        }

        draw(delta);
        return chosen;
    }

    private void draw(float delta) {
        ScreenUtils.clear(0f, 0f, 0f, 1f);
        viewport.apply();
        batch.setProjectionMatrix(camera.combined);
        shape.setProjectionMatrix(camera.combined);

        // the size of the visible area (at least 1280x720, bigger if the window shape is different)
        float worldW = viewport.getWorldWidth();
        float worldH = viewport.getWorldHeight();

        // background
        if (background != null) {
            // pause menu: the game picture (no blending, so it is always fully solid)
            batch.disableBlending();
            batch.begin();
            batch.draw(background, 0, 0, worldW, worldH);
            batch.end();
            batch.enableBlending();
        } else {
            // title: animated weather background (needs blending for the fades).
            // Made the first time the title is drawn, so the pause menu never loads its pictures.
            if (titleBackground == null) {
                titleBackground = new TitleBackground();
                titleBackground.reset();
            }
            batch.begin();
            titleBackground.render(batch, delta, worldW, worldH);
            batch.end();
        }

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        // pause menu: darken the game picture with see-through black
        if (background != null) {
            shape.begin(ShapeRenderer.ShapeType.Filled);
            shape.setColor(0f, 0f, 0f, DARKEN);
            shape.rect(0, 0, worldW, worldH);
            shape.end();
        }

        // rain: on the title it fades in together with the rainy background, in the pause menu it is always on
        float rainAmount = background != null ? 1f : titleBackground.getRainAmount();
        if (rainAmount > 0f) {
            shape.begin(ShapeRenderer.ShapeType.Line);
            rain.draw(shape, rainAmount);
            shape.end();
        }

        batch.begin();

        // waves along the bottom (pause menu only; the title background has its own water)
        if (background != null) {
            TextureRegion frame = waveFrames[(int) (stateTime / 0.2f) % WAVE_FRAMES];
            float waveW = frame.getRegionWidth() * WAVE_SCALE;
            float waveH = frame.getRegionHeight() * WAVE_SCALE;
            for (float wx = 0; wx < worldW; wx += waveW) {
                batch.draw(frame, wx, 0, waveW, waveH);
            }
        }

        // logo
        float logoW = logo.getWidth() * LOGO_SCALE;
        float logoH = logo.getHeight() * LOGO_SCALE;
        batch.draw(logo, LOGO_X, LOGO_TOP_Y + extraTop() - logoH, logoW, logoH);

        // menu words
        float menuTop = MENU_TOP_Y + extraTop();
        for (int i = 0; i < items.length; i++) {
            float y = menuTop - i * MENU_SPACING;
            font.setColor(i == selected ? orange : Color.WHITE);
            font.draw(batch, items[i], MENU_X, y);
        }
        font.setColor(Color.WHITE);

        // arrow beside the selected word
        float arrowW = arrow.getWidth() * ARROW_SCALE;
        float arrowH = arrow.getHeight() * ARROW_SCALE;
        float arrowY = menuTop - selected * MENU_SPACING - font.getCapHeight() / 2f - arrowH / 2f;
        batch.draw(arrow, MENU_X - arrowW - 15f, arrowY, arrowW, arrowH);

        batch.end();
    }

    // returns the number of the menu word at (x, y), or -1 if none
    private int itemUnderMouse(float x, float y) {
        for (int i = 0; i < items.length; i++) {
            layout.setText(font, items[i]);
            // font.draw uses y as the TOP of the text, so the word goes down from there
            float top = MENU_TOP_Y + extraTop() - i * MENU_SPACING;
            float bottom = top - layout.height;
            if (x >= MENU_X && x <= MENU_X + layout.width && y >= bottom && y <= top) {
                return i;
            }
        }
        return -1;
    }

    public void dispose() {
        batch.dispose();
        shape.dispose();
        if (titleBackground != null) titleBackground.dispose();
        logo.dispose();
        arrow.dispose();
        waveTex.dispose();
        font.dispose();
    }
}
