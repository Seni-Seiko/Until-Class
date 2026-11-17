package com.DiceGoddess.UntilClass;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

public class TitleMenu {

    // ---- change these numbers to adjust the look ----
    private static final float SCREEN_W = 1280f;
    private static final float SCREEN_H = 720f;
    private static final int WAVE_FRAMES = 4;      // how many frames are in wave.png
    private static final float WAVE_SCALE = 4f;
    private static final float LOGO_SCALE = 4f;
    private static final float ARROW_SCALE = 3f;
    private static final float LOGO_X = 115f;
    private static final float LOGO_TOP_Y = 660f;
    private static final float MENU_X = 120f;
    private static final float MENU_TOP_Y = 370f;
    private static final float MENU_SPACING = 58f;
    private static final int FONT_SIZE = 36;
    // --------------------------------------------------

    private OrthographicCamera camera;
    private FitViewport viewport;
    private SpriteBatch batch;
    private ShapeRenderer shape;
    private Texture bg, logo, arrow, waveTex;
    private TextureRegion[] waveFrames;
    private BitmapFont font;
    private Rain rain;
    private float stateTime = 0f;
    private int selected = 0;
    private String[] items = {"NEW GAME", "HOW TO PLAY", "CREDITS", "QUIT GAME"};
    private Color orange = new Color(1f, 0.6f, 0.2f, 1f);

    public TitleMenu() {
        camera = new OrthographicCamera();
        viewport = new FitViewport(SCREEN_W, SCREEN_H, camera);
        batch = new SpriteBatch();
        shape = new ShapeRenderer();

        bg = loadTexture("ui/title_bg.png");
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
    }

    private Texture loadTexture(String path) {
        Texture t = new Texture(path);
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return t;
    }

    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    // returns -1 normally, or the number of the item the player chose
    public int render(float delta) {
        stateTime += delta;
        rain.update(delta);

        int chosen = -1;
        if (Gdx.input.isKeyJustPressed(Input.Keys.W) || Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
            selected = (selected + items.length - 1) % items.length;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.S) || Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            selected = (selected + 1) % items.length;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            chosen = selected;
        }

        ScreenUtils.clear(0f, 0f, 0f, 1f);
        viewport.apply();
        batch.setProjectionMatrix(camera.combined);
        shape.setProjectionMatrix(camera.combined);

        // background
        batch.begin();
        batch.draw(bg, 0, 0, SCREEN_W, SCREEN_H);
        batch.end();

        // rain
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shape.begin(ShapeRenderer.ShapeType.Line);
        rain.draw(shape);
        shape.end();

        batch.begin();

        // waves along the bottom
        TextureRegion frame = waveFrames[(int) (stateTime / 0.2f) % WAVE_FRAMES];
        float waveW = frame.getRegionWidth() * WAVE_SCALE;
        float waveH = frame.getRegionHeight() * WAVE_SCALE;
        for (float wx = 0; wx < SCREEN_W; wx += waveW) {
            batch.draw(frame, wx, 0, waveW, waveH);
        }

        // logo
        float logoW = logo.getWidth() * LOGO_SCALE;
        float logoH = logo.getHeight() * LOGO_SCALE;
        batch.draw(logo, LOGO_X, LOGO_TOP_Y - logoH, logoW, logoH);

        // menu words
        for (int i = 0; i < items.length; i++) {
            float y = MENU_TOP_Y - i * MENU_SPACING;
            font.setColor(i == selected ? orange : Color.WHITE);
            font.draw(batch, items[i], MENU_X, y);
        }
        font.setColor(Color.WHITE);

        // arrow beside the selected word
        float arrowW = arrow.getWidth() * ARROW_SCALE;
        float arrowH = arrow.getHeight() * ARROW_SCALE;
        float arrowY = MENU_TOP_Y - selected * MENU_SPACING - font.getCapHeight() / 2f - arrowH / 2f;
        batch.draw(arrow, MENU_X - arrowW - 15f, arrowY, arrowW, arrowH);

        batch.end();
        return chosen;
    }

    public void dispose() {
        batch.dispose();
        shape.dispose();
        bg.dispose();
        logo.dispose();
        arrow.dispose();
        waveTex.dispose();
        font.dispose();
    }
}
