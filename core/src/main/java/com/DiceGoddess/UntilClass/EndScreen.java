package com.DiceGoddess.UntilClass;

import com.DiceGoddess.UntilClass.audio.SoundEffect;
import com.DiceGoddess.UntilClass.audio.SoundManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

// The very end, after the Day 5 cutscene: ui/panel_end_of_game.png ("Thank you for playing") with two
// buttons on the lower right of the book: EXPLORE MAP (walk around the town freely) and QUIT TO MENU.
public class EndScreen {

    // ---- change these to move the buttons (y counts up from the bottom of the 1280x720 screen) ----
    private static final float SCREEN_W = 1280f, SCREEN_H = 720f;
    private static final float BUTTON_W = 384f, BUTTON_H = 84f;     // ui/explore_map_button.png, quit_to_menu_button.png
    private static final float BUTTON_X = 692f;                      // centred on the right page
    private static final float EXPLORE_Y = 236f, QUIT_Y = 140f;      // bottom of each button
    private static final float HOVER_DARK = 0.7f;                    // a button gets this dark under the mouse
    private static final float INPUT_DELAY = 0.6f;                   // ignore clicks for a moment so it isn't skipped
    // the panel picture is a strip of 1280x720 frames side by side (the rain moves); each shows this long
    private static final float FRAME_TIME = 0.4f;
    // -------------------------------------------

    public static final int NOTHING = 0, EXPLORE = 1, QUIT_TO_MENU = 2;

    private final OrthographicCamera camera = new OrthographicCamera();
    private final FitViewport viewport = new FitViewport(SCREEN_W, SCREEN_H, camera);
    private final SpriteBatch batch = new SpriteBatch();
    private final Texture panel, exploreButton, quitButton;
    private final TextureRegion[] frames;   // the panel's animation frames
    private final Vector3 mouse = new Vector3();
    private float timer = 0f;
    private int lastHovered = NOTHING;

    public EndScreen() {
        panel = load("ui/panel_end_of_game.png");
        exploreButton = load("ui/explore_map_button.png");
        quitButton = load("ui/quit_to_menu_button.png");
        // as many frames as fit across (a single 1280-wide picture is just 1 frame)
        int count = Math.max(1, panel.getWidth() / (int) SCREEN_W);
        int frameW = panel.getWidth() / count;
        frames = new TextureRegion[count];
        for (int i = 0; i < count; i++) frames[i] = new TextureRegion(panel, i * frameW, 0, frameW, panel.getHeight());
    }

    private Texture load(String path) {
        Texture t = new Texture(path);
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return t;
    }

    public void show() {
        timer = 0f;
        lastHovered = NOTHING;
    }

    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    // draws it; returns EXPLORE or QUIT_TO_MENU when one is clicked, otherwise NOTHING
    public int render(float delta) {
        timer += delta;
        viewport.unproject(mouse.set(Gdx.input.getX(), Gdx.input.getY(), 0));
        int hover = on(EXPLORE_Y) ? EXPLORE : on(QUIT_Y) ? QUIT_TO_MENU : NOTHING;
        if (hover != NOTHING && hover != lastHovered) SoundManager.playUi(SoundEffect.HOVER);
        lastHovered = hover;

        draw(hover);
        if (timer < INPUT_DELAY || !Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) return NOTHING;
        return hover;
    }

    private boolean on(float buttonY) {
        return mouse.x >= BUTTON_X && mouse.x <= BUTTON_X + BUTTON_W && mouse.y >= buttonY && mouse.y <= buttonY + BUTTON_H;
    }

    private void draw(int hover) {
        viewport.apply();
        ScreenUtils.clear(0f, 0f, 0f, 1f);
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        batch.draw(frames[(int) (timer / FRAME_TIME) % frames.length], 0, 0, SCREEN_W, SCREEN_H);
        drawButton(exploreButton, EXPLORE_Y, hover == EXPLORE);
        drawButton(quitButton, QUIT_Y, hover == QUIT_TO_MENU);
        batch.end();
    }

    private void drawButton(Texture t, float y, boolean hovered) {
        float shade = hovered ? HOVER_DARK : 1f;
        batch.setColor(shade, shade, shade, timer < INPUT_DELAY ? 0.5f : 1f);
        batch.draw(t, BUTTON_X, y, BUTTON_W, BUTTON_H);
        batch.setColor(Color.WHITE);
    }

    public void dispose() {
        batch.dispose();
        panel.dispose();
        exploreButton.dispose();
        quitButton.dispose();
    }
}
