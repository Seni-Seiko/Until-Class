package com.DiceGoddess.UntilClass;

import com.DiceGoddess.UntilClass.audio.SoundEffect;
import com.DiceGoddess.UntilClass.audio.SoundManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;

// HOW TO PLAY (title screen), drawn over the title on the blank book (ui/panel_end_day.png):
//   left page  = the controls, one row each; the key pictures "press" one after another (a little demo)
//   right page = the goal, and the three statuses (Hurt, Soaked, Slowed) gently bobbing
// EXIT (top right), Esc or E closes it. The layout is the same as reference/how_to_play_reference.png.
public class HowToPlayScreen {

    // ---- change these to adjust it (y counts up from the bottom of the 1280x720 screen) ----
    private static final float SCREEN_W = 1280f, SCREEN_H = 720f;
    private static final float DARKEN = 0.7f;                  // black over the title screen behind
    private static final float LEFT_MID = 398f, RIGHT_MID = 884f, TITLE_MID_Y = 570f;
    // left page rows
    private static final float ROW_TOP = 524f, ROW_GAP = 56f;  // top of the first row, and row spacing
    private static final float ICON_X = 204f, TEXT_X = 300f, LINE_X = 200f, LINE_W = 400f;
    private static final float PRESS_TIME = 0.7f;              // each row's key is "pressed" for this long, in turn
    private static final float PRESS_DROP = 4f;                // pixels the pressed key moves down
    private static final float PRESS_SHADE = 0.75f;            // ...and how dark it gets
    // right page
    private static final float BOB_HEIGHT = 4f, BOB_SPEED = 3f;   // the status icons float up and down
    // EXIT (same place as the shop's)
    private static final float EXIT_X = 1098f, EXIT_Y = 611f, EXIT_SIZE = 36f, HOVER_DARK = 0.7f;
    // -------------------------------------------

    private static final Color TEXT = Color.valueOf("3D2A5A");
    private static final Color TITLE = Color.valueOf("3F2A57");
    private static final Color LINE = Color.valueOf("D8CFB2");
    private static final Color BOX_FILL = Color.valueOf("EFE6C8"), BOX_EDGE = Color.valueOf("9A9384"), BOX_DARK = Color.valueOf("2B2420");
    private static final Color CREAM = Color.valueOf("FFF8D9");
    private static final Color RED = Color.valueOf("C9483C");
    private static final Color GREY = Color.valueOf("8F8D80");
    private static final String[] ARROW = {".....#", "...###", "..####", "######", "..####", "...###", ".....#"};

    // the controls: picture, how tall it is drawn, words
    private static final String[][] ROWS = {
        {"ui/wasd_keys.png", "44", "Move"},
        {"ui/key_shift.png", "36", "Run (uses stamina)"},
        {"ui/key_e.png", "36", "Shops, jeepney stops"},
        {"ui/key_m.png", "36", "Open the map"},
        {"ui/mouse_wheel.png", "44", "Pick an item  (or 1-4)"},
        {"ui/key_f.png", "36", "Use / wear the item"},
        {"ui/mouse_left_click.png", "44", "Set a waypoint (map)"},
    };
    private static final String[][] STATUSES = {
        {"ui/hurt.png", "HURT", "Cars"}, {"ui/soaked.png", "SOAKED", "Rain"}, {"ui/icon_slowed.png", "SLOWED", "Floods"},
        {"ui/limited_vision_icon.png", "VISION", "Darkness"},   // LIMITED VISION in the game (short name to fit)
    };

    private final OrthographicCamera camera = new OrthographicCamera();
    private final FitViewport viewport = new FitViewport(SCREEN_W, SCREEN_H, camera);
    private final SpriteBatch batch = new SpriteBatch();
    private final ShapeRenderer shape = new ShapeRenderer();
    private final BitmapFont titleFont, rowFont, textFont, boldFont;
    private final GlyphLayout layout = new GlyphLayout();
    private final Vector3 mouse = new Vector3();
    private final Texture book, exit, pixel;
    private final Texture[] rowIcons = new Texture[ROWS.length];
    private final Texture[] statusIcons = new Texture[STATUSES.length];
    private float time = 0f;
    private boolean wasOnExit = false;

    public HowToPlayScreen() {
        titleFont = font("fonts/PixelOperator-Bold.ttf", 48);
        rowFont = font("fonts/PixelOperator-Bold.ttf", 32);
        textFont = font("fonts/PixelOperator.ttf", 24);
        boldFont = font("fonts/PixelOperator-Bold.ttf", 24);
        book = load("ui/panel_end_day.png");
        exit = load("ui/exit_button.png");
        for (int i = 0; i < ROWS.length; i++) rowIcons[i] = load(ROWS[i][0]);
        for (int i = 0; i < STATUSES.length; i++) statusIcons[i] = load(STATUSES[i][0]);
        Pixmap white = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        white.setColor(Color.WHITE);
        white.fill();
        pixel = new Texture(white);
        white.dispose();
    }

    private Texture load(String path) {
        Texture t = new Texture(path);
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return t;
    }

    private BitmapFont font(String path, int size) {
        FreeTypeFontGenerator gen = new FreeTypeFontGenerator(Gdx.files.internal(path));
        FreeTypeFontGenerator.FreeTypeFontParameter p = new FreeTypeFontGenerator.FreeTypeFontParameter();
        p.size = size;
        p.color = Color.WHITE;
        p.minFilter = Texture.TextureFilter.Nearest;
        p.magFilter = Texture.TextureFilter.Nearest;
        BitmapFont f = gen.generateFont(p);
        gen.dispose();
        return f;
    }

    public void open() {
        time = 0f;
        wasOnExit = false;
        viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
    }

    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    // draws it (call after the title screen, so the title shows dimmed behind); returns true when closed
    public boolean render(float delta) {
        time += delta;
        viewport.unproject(mouse.set(Gdx.input.getX(), Gdx.input.getY(), 0));
        boolean onExit = mouse.x >= EXIT_X && mouse.x <= EXIT_X + EXIT_SIZE && mouse.y >= EXIT_Y && mouse.y <= EXIT_Y + EXIT_SIZE;
        if (onExit && !wasOnExit) SoundManager.playUi(SoundEffect.HOVER);
        wasOnExit = onExit;

        draw(onExit);

        return Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) || Gdx.input.isKeyJustPressed(Input.Keys.E)
            || (onExit && Gdx.input.isButtonJustPressed(Input.Buttons.LEFT));
    }

    private void draw(boolean onExit) {
        // darken the whole window over the title screen
        Gdx.gl.glViewport(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shape.setProjectionMatrix(new Matrix4().setToOrtho2D(0, 0, 1, 1));
        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(0f, 0f, 0f, DARKEN);
        shape.rect(0, 0, 1, 1);
        shape.end();
        viewport.apply();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        batch.draw(book, 0, 0, SCREEN_W, SCREEN_H);
        title("HOW TO PLAY", LEFT_MID);
        title("THE GOAL", RIGHT_MID);
        drawControls();
        drawGoal();
        float shade = onExit ? HOVER_DARK : 1f;
        batch.setColor(shade, shade, shade, 1f);
        batch.draw(exit, EXIT_X, EXIT_Y, EXIT_SIZE, EXIT_SIZE);
        batch.setColor(Color.WHITE);
        batch.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    // ---- left page: the controls, the keys pressed one after another ----
    private void drawControls() {
        int pressed = (int) (time / PRESS_TIME) % ROWS.length;   // which row's key is down right now
        for (int i = 0; i < ROWS.length; i++) {
            float top = ROW_TOP - i * ROW_GAP;
            float mid = top - 24f;
            boolean down = i == pressed;
            Texture icon = rowIcons[i];
            float h = Float.parseFloat(ROWS[i][1]);
            float w = icon.getWidth() * h / icon.getHeight();
            float shade = down ? PRESS_SHADE : 1f;
            batch.setColor(shade, shade, shade, 1f);
            batch.draw(icon, ICON_X, mid - h / 2f - (down ? PRESS_DROP : 0f), w, h);
            batch.setColor(Color.WHITE);
            rowFont.setColor(down ? RED : TEXT);   // the row being "pressed" lights up
            rowFont.draw(batch, ROWS[i][2], TEXT_X, mid + rowFont.getCapHeight() / 2f);
            rect(LINE, LINE_X, top - 54f, LINE_W, 2f);
        }
        rowFont.setColor(Color.WHITE);
    }

    // ---- right page: the goal, and what to watch out for ----
    private void drawGoal() {
        float x = 680f, w = 408f;
        // the goal box
        rect(BOX_EDGE, x, 418f, w, 116f);
        rect(BOX_DARK, x + 4f, 422f, w - 8f, 108f);
        rect(BOX_FILL, x + 6f, 424f, w - 12f, 104f);
        centered(boldFont, "GET TO SCHOOL BEFORE 7:30.", TEXT, 506f);
        centered(textFont, "Pack your Go-Bag for the weather.", TEXT, 474f);
        centered(textFont, "Being late is better than being hurt!", RED, 446f);

        // WATCH OUT strip, then the three statuses bobbing (each a little after the other)
        rect(TITLE, x, 366f, w, 34f);
        boldFont.setColor(CREAM);
        boldFont.draw(batch, "WATCH OUT", x + 12f, 383f + boldFont.getCapHeight() / 2f);
        // all the statuses in one row across the page (4 now: a little smaller and closer than 3 would be)
        float gap = w / STATUSES.length;
        for (int i = 0; i < STATUSES.length; i++) {
            float cx = x + gap * (i + 0.5f);
            float bob = BOB_HEIGHT * (float) Math.sin(time * BOB_SPEED + i * 1.2f);
            batch.draw(statusIcons[i], cx - 28f, 290f + bob, 56f, 56f);
            boldFont.setColor(TEXT);
            boldFont.draw(batch, STATUSES[i][1], cx - gap / 2f, 270f, gap, Align.center, false);
            textFont.setColor(GREY);
            textFont.draw(batch, STATUSES[i][2], cx - gap / 2f, 244f, gap, Align.center, false);
        }
        centered(textFont, "Use your items [F] to fix them.", TEXT, 200f);
        centered(textFont, "Check the map [M] for a safe road.", TEXT, 172f);
        boldFont.setColor(Color.WHITE);
        textFont.setColor(Color.WHITE);
    }

    // ---- helpers ----

    private void centered(BitmapFont f, String text, Color c, float midY) {
        f.setColor(c);
        f.draw(batch, text, RIGHT_MID - 220f, midY + f.getCapHeight() / 2f, 440f, Align.center, false);
    }

    private void rect(Color c, float x, float y, float w, float h) {
        batch.setColor(c);
        batch.draw(pixel, x, y, w, h);
        batch.setColor(Color.WHITE);
    }

    // a page title with the ◀ ▶ block arrows on both sides
    private void title(String text, float centerX) {
        layout.setText(titleFont, text);
        float textX = centerX - layout.width / 2f;
        titleFont.setColor(TITLE);
        titleFont.draw(batch, text, textX, TITLE_MID_Y + titleFont.getCapHeight() / 2f);
        titleFont.setColor(Color.WHITE);
        arrow(textX - 12f - 24f, false);
        arrow(textX + layout.width + 12f, true);
    }

    private void arrow(float x, boolean pointsRight) {
        float top = TITLE_MID_Y + 14f;
        for (int r = 0; r < 7; r++) {
            for (int c = 0; c < 6; c++) {
                char ch = ARROW[r].charAt(pointsRight ? 5 - c : c);
                if (ch == '#') rect(TITLE, x + c * 4f, top - (r + 1) * 4f, 4f, 4f);
            }
        }
    }

    public void dispose() {
        batch.dispose();
        shape.dispose();
        titleFont.dispose();
        rowFont.dispose();
        textFont.dispose();
        boldFont.dispose();
        book.dispose();
        exit.dispose();
        pixel.dispose();
        for (Texture t : rowIcons) t.dispose();
        for (Texture t : statusIcons) t.dispose();
    }
}
