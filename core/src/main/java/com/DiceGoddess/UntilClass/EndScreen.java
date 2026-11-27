package com.DiceGoddess.UntilClass;

import com.DiceGoddess.UntilClass.audio.SoundEffect;
import com.DiceGoddess.UntilClass.audio.SoundManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

// The very end, after the Day 5 cutscene: ui/panel_end_of_game.png ("Thank you for playing") with three
// buttons on the right page of the book: CHOOSE A DAY, EXPLORE MAP (walk around the town freely) and QUIT TO MENU.
// CHOOSE A DAY swaps the buttons for a row of days (DAY 1 ... DAY 5) and BACK; picking a day plays the game
// again from that day's morning.
//
// CHOOSE A DAY and the day buttons are drawn in code. A picture at ui/choose_day_button.png (same size as
// explore_map_button.png) is used instead for CHOOSE A DAY if it exists.
public class EndScreen {

    // ---- change these to move the buttons (y counts up from the bottom of the 1280x720 screen) ----
    private static final float SCREEN_W = 1280f, SCREEN_H = 720f;
    private static final float BUTTON_W = 310f, BUTTON_H = 68f;     // the pictures are 384x84, drawn a bit smaller so three fit
    private static final float BUTTON_X = 731f;                      // centred on the right page
    private static final float CHOOSE_Y = 284f, EXPLORE_Y = 208f, QUIT_Y = 132f;   // bottom of each button
    // the day picker: a row of square day buttons, the weather of the one under the mouse, and BACK
    private static final float PAGE_CENTER_X = 886f;                 // middle of the right page
    private static final float DAY_SIZE = 72f, DAY_GAP = 10f;
    private static final float DAY_Y = 268f;                         // bottom of the day buttons
    private static final float DAY_INFO_Y = 252f;                    // "LIGHT RAIN" under the row (top of the text)
    private static final float BACK_Y = 132f;
    private static final float HOVER_DARK = 0.7f;                    // a button gets this dark under the mouse
    private static final float INPUT_DELAY = 0.6f;                   // ignore clicks for a moment so it isn't skipped
    // the panel picture is a strip of 1280x720 frames side by side (the rain moves); each shows this long
    private static final float FRAME_TIME = 0.4f;
    // colours of the buttons drawn in code (the green of EXPLORE MAP is the picture's)
    private static final Color BLUE = new Color(0.23f, 0.53f, 0.78f, 1f);   // like the book's ribbon
    private static final Color BORDER = new Color(0.17f, 0.14f, 0.27f, 1f); // like the book's cover
    private static final Color INK = new Color(0.17f, 0.14f, 0.27f, 1f);
    // -------------------------------------------

    public static final int NOTHING = 0, EXPLORE = 1, QUIT_TO_MENU = 2;
    // a day was picked: render() returns DAY_PICKED + the day (e.g. 13 = Day 3)
    public static final int DAY_PICKED = 10;
    private static final int CHOOSE = 3, BACK = 4;   // handled in here

    private final OrthographicCamera camera = new OrthographicCamera();
    private final FitViewport viewport = new FitViewport(SCREEN_W, SCREEN_H, camera);
    private final SpriteBatch batch = new SpriteBatch();
    private final Texture panel, exploreButton, quitButton, chooseButton, white;
    private final TextureRegion[] frames;   // the panel's animation frames
    private final BitmapFont font;
    private final Vector3 mouse = new Vector3();
    private float timer = 0f;
    private int lastHovered = NOTHING;
    private boolean picking = false;        // the day row is showing
    private int[] days = {1, 2, 3, 4, 5};   // the days that can be picked

    public EndScreen() {
        panel = load("ui/panel_end_of_game.png");
        exploreButton = load("ui/explore_map_button.png");
        quitButton = load("ui/quit_to_menu_button.png");
        chooseButton = Gdx.files.internal("ui/choose_day_button.png").exists() ? load("ui/choose_day_button.png") : null;
        // as many frames as fit across (a single 1280-wide picture is just 1 frame)
        int count = Math.max(1, panel.getWidth() / (int) SCREEN_W);
        int frameW = panel.getWidth() / count;
        frames = new TextureRegion[count];
        for (int i = 0; i < count; i++) frames[i] = new TextureRegion(panel, i * frameW, 0, frameW, panel.getHeight());

        Pixmap pixel = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixel.setColor(Color.WHITE);
        pixel.fill();
        white = new Texture(pixel);
        pixel.dispose();

        FreeTypeFontGenerator gen = new FreeTypeFontGenerator(Gdx.files.internal("fonts/menu.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter p = new FreeTypeFontGenerator.FreeTypeFontParameter();
        p.size = 26;
        p.color = Color.WHITE;   // tinted with setColor when drawn
        p.minFilter = Texture.TextureFilter.Nearest;
        p.magFilter = Texture.TextureFilter.Nearest;
        font = gen.generateFont(p);
        gen.dispose();
    }

    private Texture load(String path) {
        Texture t = new Texture(path);
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return t;
    }

    // days = the days that can be picked (the ones with a morning scene)
    public void show(int[] days) {
        if (days != null && days.length > 0) this.days = days;
        timer = 0f;
        lastHovered = NOTHING;
        picking = false;
    }

    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    // draws it; returns EXPLORE, QUIT_TO_MENU or DAY_PICKED + day when one is clicked, otherwise NOTHING
    public int render(float delta) {
        timer += delta;
        viewport.unproject(mouse.set(Gdx.input.getX(), Gdx.input.getY(), 0));
        int hover = hovered();
        if (hover != NOTHING && hover != lastHovered) SoundManager.playUi(SoundEffect.HOVER);
        lastHovered = hover;

        draw(hover);
        boolean click = timer >= INPUT_DELAY && Gdx.input.isButtonJustPressed(Input.Buttons.LEFT);
        // Esc in the day row: back to the three buttons
        if (picking && Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            SoundManager.playUi(SoundEffect.BUTTON_PRESS);
            picking = false;
            return NOTHING;
        }
        if (!click) return NOTHING;
        if (hover == CHOOSE || hover == BACK) {
            SoundManager.playUi(SoundEffect.BUTTON_PRESS);
            picking = hover == CHOOSE;
            lastHovered = NOTHING;
            return NOTHING;
        }
        return hover;
    }

    private int hovered() {
        if (picking) {
            for (int i = 0; i < days.length; i++) {
                if (in(dayX(i), DAY_Y, DAY_SIZE, DAY_SIZE)) return DAY_PICKED + days[i];
            }
            return in(BUTTON_X, BACK_Y, BUTTON_W, BUTTON_H) ? BACK : NOTHING;
        }
        if (in(BUTTON_X, CHOOSE_Y, BUTTON_W, BUTTON_H)) return CHOOSE;
        if (in(BUTTON_X, EXPLORE_Y, BUTTON_W, BUTTON_H)) return EXPLORE;
        if (in(BUTTON_X, QUIT_Y, BUTTON_W, BUTTON_H)) return QUIT_TO_MENU;
        return NOTHING;
    }

    // left edge of the i-th day button (the row is centred on the page)
    private float dayX(int i) {
        float rowW = days.length * DAY_SIZE + (days.length - 1) * DAY_GAP;
        return PAGE_CENTER_X - rowW / 2f + i * (DAY_SIZE + DAY_GAP);
    }

    private boolean in(float x, float y, float w, float h) {
        return mouse.x >= x && mouse.x <= x + w && mouse.y >= y && mouse.y <= y + h;
    }

    private void draw(int hover) {
        viewport.apply();
        ScreenUtils.clear(0f, 0f, 0f, 1f);
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        batch.draw(frames[(int) (timer / FRAME_TIME) % frames.length], 0, 0, SCREEN_W, SCREEN_H);
        if (picking) {
            for (int i = 0; i < days.length; i++) {
                int d = days[i];
                drawPlainButton(dayX(i), DAY_Y, DAY_SIZE, DAY_SIZE, "DAY\n" + d, hover == DAY_PICKED + d);
            }
            // the weather of the day under the mouse, so the player knows what they're picking
            if (hover >= DAY_PICKED) {
                font.setColor(INK);
                font.draw(batch, weatherName(hover - DAY_PICKED), PAGE_CENTER_X - 220f, DAY_INFO_Y, 440f, Align.center, false);
                font.setColor(Color.WHITE);
            }
            drawPlainButton(BUTTON_X, BACK_Y, BUTTON_W, BUTTON_H, "BACK", hover == BACK);
        } else {
            if (chooseButton != null) drawButton(chooseButton, CHOOSE_Y, hover == CHOOSE);
            else drawPlainButton(BUTTON_X, CHOOSE_Y, BUTTON_W, BUTTON_H, "CHOOSE A DAY", hover == CHOOSE);
            drawButton(exploreButton, EXPLORE_Y, hover == EXPLORE);
            drawButton(quitButton, QUIT_Y, hover == QUIT_TO_MENU);
        }
        batch.end();
    }

    // "LIGHT_RAIN" -> "DAY 2: LIGHT RAIN"
    private static String weatherName(int day) {
        return "DAY " + day + ": " + DaySettings.get(day).getWeather().name().replace('_', ' ');
    }

    private void drawButton(Texture t, float y, boolean hovered) {
        float shade = hovered ? HOVER_DARK : 1f;
        batch.setColor(shade, shade, shade, timer < INPUT_DELAY ? 0.5f : 1f);
        batch.draw(t, BUTTON_X, y, BUTTON_W, BUTTON_H);
        batch.setColor(Color.WHITE);
    }

    // a blue button with a dark border and white words, in the same pixel style as the pictures
    private void drawPlainButton(float x, float y, float w, float h, String text, boolean hovered) {
        float shade = hovered ? HOVER_DARK : 1f;
        float alpha = timer < INPUT_DELAY ? 0.5f : 1f;
        float b = 4f;   // border thickness
        batch.setColor(BORDER.r, BORDER.g, BORDER.b, alpha);
        batch.draw(white, x, y, w, h);
        batch.setColor(BLUE.r * shade, BLUE.g * shade, BLUE.b * shade, alpha);
        batch.draw(white, x + b, y + b, w - 2 * b, h - 2 * b);
        // a lighter line along the top, like the pictures' bevel
        batch.setColor(Math.min(1f, BLUE.r * shade + 0.15f), Math.min(1f, BLUE.g * shade + 0.15f), Math.min(1f, BLUE.b * shade + 0.15f), alpha);
        batch.draw(white, x + b, y + h - b - 4f, w - 2 * b, 4f);
        batch.setColor(Color.WHITE);

        font.setColor(1f, 1f, 1f, alpha);
        int lines = text.split("\n").length;
        float textH = font.getCapHeight() + (lines - 1) * font.getLineHeight();
        font.draw(batch, text, x, y + h / 2f + textH / 2f, w, Align.center, false);
        font.setColor(Color.WHITE);
    }

    public void dispose() {
        batch.dispose();
        panel.dispose();
        exploreButton.dispose();
        quitButton.dispose();
        if (chooseButton != null) chooseButton.dispose();
        white.dispose();
        font.dispose();
    }
}
