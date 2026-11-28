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
// Page 1 is the story (Andrew and Lily, the five mornings); the controls above are page 2.
// EXIT (top right), Esc or E closes it. The layout is the same as reference/how_to_play_reference.png.
// More pages with BACK / NEXT under the book (or A / D, arrow keys):
//   page 2 = every item and what it does, page 3 = the map places and how waypoints work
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
    // BACK / NEXT buttons under the book, and the page number between them
    private static final float BUTTON_W = 150f, BUTTON_H = 46f, BUTTON_Y = 30f;
    private static final float BACK_X = 410f, NEXT_X = 720f;
    private static final int PAGES = 4;
    // story page (page 1): portraits, a short story, and the five mornings
    private static final float PORTRAIT_H = 150f, PORTRAIT_Y = 360f;   // portrait height, and where their feet are
    private static final String[] STORY_LINES = {
        "Dani walks his little sister Lily to school every day.",
        "Class starts at 7:30. Lily is never in a hurry.",
        "This week, the weather has other plans...",
    };
    // each morning: title, weather (it gets worse down the list)
    private static final String[][] MORNINGS = {
        {"An Ordinary Morning", "Sunny"},
        {"A Change in Weather", "Light rain"},
        {"Finding Another Way", "Floods"},
        {"When the Wind Picks Up", "Strong wind"},
        {"Until Class", "???"},
    };
    // items page: 4 rows a page
    private static final float ITEM_ROW_TOP = 528f, ITEM_ROW_GAP = 98f, ITEM_ICON = 52f, ITEM_TEXT_W = 300f;
    // map page: 6 rows on the left page
    private static final float MAP_ROW_TOP = 528f, MAP_ROW_GAP = 66f, MAP_ICON = 40f;
    private static final float PAGE_SHIFT = 486f;   // right page = left page moved this far right
    // -------------------------------------------

    // every item: picture, name, what it does (short, so it fits two lines)
    private static final String[][] ITEMS = {
        {"ui/item_id.png", "School ID", "REQUIRED. You can't enter school without it."},
        {"ui/item_water.png", "Water", "[F] Drink: gets back some stamina."},
        {"ui/item_snack.png", "Snack", "[F] Eat: lots of stamina, but you stop to eat."},
        {"ui/item_umbrella.png", "Umbrella", "[F] Open / close. Keeps you dry. Useless in strong wind!"},
        {"ui/item_raincoat.png", "Raincoat", "[F] Wear it. Keeps you dry in rain AND wind."},
        {"ui/item_firstaid.png", "First Aid", "[F] Treat yourself after getting hurt."},
        {"ui/item_radio.png", "Radio", "[F] Weather news: shows floods and blocked roads on the map."},
        {"ui/item_flashlight.png", "Flashlight", "[F] On / off. Lights up around you in the dark."},
    };
    // map places: picture (or null = a coloured circle like on the map), circle colour, name, what it means
    private static final Object[][] PLACES = {
        {"ui/boy_map_indicator.png", null, "You", "Where Dani is right now."},
        {"ui/marker_school.png", null, "School", "Your goal. Get there by 7:30!"},
        {null, new Color(0.35f, 0.85f, 0.35f, 1f), "Home", "Where your day starts."},
        {null, new Color(0.65f, 0.45f, 1f, 1f), "Jeepney Stop", "Press [E] to ride. Costs a fare."},
        {null, new Color(1f, 0.95f, 0.3f, 1f), "Store", "Press [E] to buy items."},
        {null, new Color(0.95f, 0.45f, 0.2f, 1f), "Market", "Stalls: buy from the vendors [E]."},
    };
    // waypoint controls on the map page: picture, how tall, words
    private static final String[][] WAYPOINT_ROWS = {
        {"ui/key_m.png", "36", "Open the map"},
        {"ui/mouse_left_click.png", "44", "Click a landmark: track it"},
        {"ui/mouse_wheel.png", "44", "Zoom in / out"},
        {"ui/key_u.png", "36", "Back to Dani"},
    };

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
        {"ui/mouse_wheel.png", "44", "Pick an item  (or 1-5)"},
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
    private final Texture[] itemIcons = new Texture[ITEMS.length];
    private final Texture[] placeIcons = new Texture[PLACES.length];
    private final Texture[] waypointIcons = new Texture[WAYPOINT_ROWS.length];
    private final Texture circle, circleEdge;   // map place dots: white disc (tinted) and its dark outline
    private final com.badlogic.gdx.graphics.g2d.TextureRegion andrew, lily;   // story page portraits (cropped), or null
    private float time = 0f;
    private boolean wasOnExit = false, wasOnBack = false, wasOnNext = false;
    private int page = 0;

    public HowToPlayScreen() {
        titleFont = font("fonts/PixelOperator-Bold.ttf", 48);
        rowFont = font("fonts/PixelOperator-Bold.ttf", 32);
        textFont = font("fonts/PixelOperator.ttf", 24);
        boldFont = font("fonts/PixelOperator-Bold.ttf", 24);
        book = load("ui/panel_end_day.png");
        exit = load("ui/exit_button.png");
        for (int i = 0; i < ROWS.length; i++) rowIcons[i] = load(ROWS[i][0]);
        for (int i = 0; i < STATUSES.length; i++) statusIcons[i] = load(STATUSES[i][0]);
        for (int i = 0; i < ITEMS.length; i++) itemIcons[i] = load(ITEMS[i][0]);
        for (int i = 0; i < PLACES.length; i++) placeIcons[i] = PLACES[i][0] == null ? null : load((String) PLACES[i][0]);
        for (int i = 0; i < WAYPOINT_ROWS.length; i++) waypointIcons[i] = load(WAYPOINT_ROWS[i][0]);
        Pixmap white = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        white.setColor(Color.WHITE);
        white.fill();
        pixel = new Texture(white);
        white.dispose();
        circleEdge = disc(16);
        circle = disc(14);
        andrew = portrait("story/dani.png");
        lily = portrait("story/lily.png");
    }

    // a cutscene portrait cropped to the part that isn't see-through (null if the file is missing)
    private com.badlogic.gdx.graphics.g2d.TextureRegion portrait(String path) {
        if (!Gdx.files.internal(path).exists()) return null;
        Pixmap p = new Pixmap(Gdx.files.internal(path));
        int minX = p.getWidth(), minY = p.getHeight(), maxX = -1, maxY = -1;
        for (int y = 0; y < p.getHeight(); y++) {
            for (int x = 0; x < p.getWidth(); x++) {
                if ((p.getPixel(x, y) & 0xff) > 16) {
                    minX = Math.min(minX, x); maxX = Math.max(maxX, x);
                    minY = Math.min(minY, y); maxY = Math.max(maxY, y);
                }
            }
        }
        Texture t = new Texture(p);
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        p.dispose();
        return maxX < 0 ? new com.badlogic.gdx.graphics.g2d.TextureRegion(t)
            : new com.badlogic.gdx.graphics.g2d.TextureRegion(t, minX, minY, maxX - minX + 1, maxY - minY + 1);
    }

    // a white disc in a 32x32 picture (radius r, centred), for the map place dots
    private Texture disc(int r) {
        Pixmap p = new Pixmap(32, 32, Pixmap.Format.RGBA8888);
        p.setColor(Color.WHITE);
        p.fillCircle(16, 16, r - 1);
        Texture t = new Texture(p);
        p.dispose();
        return t;
    }

    private Texture load(String path) {
        // ui/key_u.png not made yet: use the old key_v.png picture so the game still starts
        if (path.equals("ui/key_u.png") && !Gdx.files.internal(path).exists()) path = "ui/key_v.png";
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
        page = 0;
        wasOnExit = wasOnBack = wasOnNext = false;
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

        // BACK / NEXT (only there when there is a page that way)
        boolean onBack = page > 0 && over(BACK_X, BUTTON_Y, BUTTON_W, BUTTON_H);
        boolean onNext = page < PAGES - 1 && over(NEXT_X, BUTTON_Y, BUTTON_W, BUTTON_H);
        if ((onBack && !wasOnBack) || (onNext && !wasOnNext)) SoundManager.playUi(SoundEffect.HOVER);
        wasOnBack = onBack;
        wasOnNext = onNext;
        boolean click = Gdx.input.isButtonJustPressed(Input.Buttons.LEFT);
        boolean back = (onBack && click) || Gdx.input.isKeyJustPressed(Input.Keys.A) || Gdx.input.isKeyJustPressed(Input.Keys.LEFT);
        boolean next = (onNext && click) || Gdx.input.isKeyJustPressed(Input.Keys.D) || Gdx.input.isKeyJustPressed(Input.Keys.RIGHT);
        if (back && page > 0) {
            page--;
            time = 0f;
            SoundManager.playUi(SoundEffect.BUTTON_PRESS);   // the menu button click
        } else if (next && page < PAGES - 1) {
            page++;
            time = 0f;
            SoundManager.playUi(SoundEffect.BUTTON_PRESS);
        }

        draw(onExit, onBack, onNext);

        return Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) || Gdx.input.isKeyJustPressed(Input.Keys.E)
            || (onExit && Gdx.input.isButtonJustPressed(Input.Buttons.LEFT));
    }

    private boolean over(float x, float y, float w, float h) {
        return mouse.x >= x && mouse.x <= x + w && mouse.y >= y && mouse.y <= y + h;
    }

    private void draw(boolean onExit, boolean onBack, boolean onNext) {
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
        if (page == 0) {
            title("THE STORY", LEFT_MID);
            title("FIVE MORNINGS", RIGHT_MID);
            drawStory();
            drawMornings();
        } else if (page == 1) {
            title("HOW TO PLAY", LEFT_MID);
            title("THE GOAL", RIGHT_MID);
            drawControls();
            drawGoal();
        } else if (page == 2) {
            title("ITEMS", LEFT_MID);
            title("MORE ITEMS", RIGHT_MID);
            drawItems(0, 0f);
            drawItems(4, PAGE_SHIFT);
        } else {
            title("THE MAP", LEFT_MID);
            title("WAYPOINTS", RIGHT_MID);
            drawPlaces();
            drawWaypoints();
        }
        drawPageButtons(onBack, onNext);
        float shade = onExit ? HOVER_DARK : 1f;
        batch.setColor(shade, shade, shade, 1f);
        batch.draw(exit, EXIT_X, EXIT_Y, EXIT_SIZE, EXIT_SIZE);
        batch.setColor(Color.WHITE);
        batch.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    // ---- page 1, left: Andrew and Lily, and the story so far ----
    private void drawStory() {
        // the two of them side by side, gently bobbing (Lily a little after Andrew)
        drawPortrait(andrew, "DANI", "the big brother", LEFT_MID - 100f, 0f);
        drawPortrait(lily, "LILY", "the little sister", LEFT_MID + 100f, 1.3f);
        float y = PORTRAIT_Y - 74f;
        for (int i = 0; i < STORY_LINES.length; i++) {
            boolean last = i == STORY_LINES.length - 1;
            BitmapFont f = last ? boldFont : textFont;
            f.setColor(last ? RED : TEXT);
            layout.setText(f, STORY_LINES[i], f.getColor(), LINE_W, Align.center, true);
            f.draw(batch, layout, LINE_X, y);
            y -= layout.height + 14f;
        }
        textFont.setColor(Color.WHITE);
        boldFont.setColor(Color.WHITE);
    }

    private void drawPortrait(com.badlogic.gdx.graphics.g2d.TextureRegion r, String name, String role, float cx, float phase) {
        float bob = BOB_HEIGHT * (float) Math.sin(time * BOB_SPEED * 0.7f + phase);
        if (r != null) {
            float w = r.getRegionWidth() * PORTRAIT_H / r.getRegionHeight();
            batch.draw(r, cx - w / 2f, PORTRAIT_Y + bob, w, PORTRAIT_H);
        }
        boldFont.setColor(TITLE);
        boldFont.draw(batch, name, cx - 90f, PORTRAIT_Y - 12f, 180f, Align.center, false);
        textFont.setColor(GREY);
        textFont.draw(batch, role, cx - 90f, PORTRAIT_Y - 38f, 180f, Align.center, false);
    }

    // ---- page 1, right: the five mornings, the weather getting worse, and the question ----
    private void drawMornings() {
        float x = 680f, w = 408f, top = 524f, gap = 58f;
        for (int i = 0; i < MORNINGS.length; i++) {
            float mid = top - i * gap - 22f;
            boolean last = i == MORNINGS.length - 1;
            // a little day tag, darker each day
            float dark = 1f - 0.12f * i;
            batch.setColor(TITLE.r * dark + (1 - dark) * 0.1f, TITLE.g * dark, TITLE.b * dark + (1 - dark) * 0.1f, 1f);
            batch.draw(pixel, x, mid - 16f, 78f, 32f);
            batch.setColor(Color.WHITE);
            boldFont.setColor(CREAM);
            boldFont.draw(batch, "DAY " + (i + 1), x, mid + boldFont.getCapHeight() / 2f, 78f, Align.center, false);
            boldFont.setColor(last ? RED : TEXT);
            boldFont.draw(batch, MORNINGS[i][0], x + 92f, mid + 10f + boldFont.getCapHeight() / 2f);
            textFont.setColor(last ? RED : GREY);
            textFont.draw(batch, MORNINGS[i][1], x + 92f, mid - 12f + textFont.getCapHeight() / 2f);
            if (!last) rect(LINE, x, mid - 29f, w, 2f);
        }
        centered(boldFont, "Will you make it to class on time...", TEXT, 214f);
        centered(boldFont, "or will you keep them safe?", RED, 186f);
        centered(textFont, "Press NEXT to learn how to play.", GREY, 150f);
        boldFont.setColor(Color.WHITE);
        textFont.setColor(Color.WHITE);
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

    // ---- page 2: the items, 4 on each page (picture, name, what it does); they bob one after another ----
    private void drawItems(int first, float dx) {
        for (int r = 0; r < 4 && first + r < ITEMS.length; r++) {
            int i = first + r;
            float top = ITEM_ROW_TOP - r * ITEM_ROW_GAP;
            float bob = BOB_HEIGHT * (float) Math.sin(time * BOB_SPEED + i * 0.8f);
            batch.draw(itemIcons[i], ICON_X + dx, top - ITEM_ROW_GAP / 2f - ITEM_ICON / 2f + bob, ITEM_ICON, ITEM_ICON);
            rowFont.setColor(TEXT);
            rowFont.draw(batch, ITEMS[i][1], TEXT_X - 20f + dx, top - 8f);
            String desc = ITEMS[i][2];
            textFont.setColor(desc.startsWith("REQUIRED") ? RED : GREY);
            textFont.draw(batch, desc, TEXT_X - 20f + dx, top - 46f, ITEM_TEXT_W, Align.left, true);
            if (r < 3) rect(LINE, LINE_X + dx, top - ITEM_ROW_GAP, LINE_W, 2f);
        }
        rowFont.setColor(Color.WHITE);
        textFont.setColor(Color.WHITE);
    }

    // ---- page 3, left: the places on the map and what they mean ----
    private void drawPlaces() {
        for (int i = 0; i < PLACES.length; i++) {
            float top = MAP_ROW_TOP - i * MAP_ROW_GAP;
            float mid = top - MAP_ROW_GAP / 2f;
            float cx = ICON_X + 26f;
            Texture icon = placeIcons[i];
            if (icon != null) {
                float fit = MAP_ICON / Math.max(icon.getWidth(), icon.getHeight());
                float w = icon.getWidth() * fit, h = icon.getHeight() * fit;
                batch.draw(icon, cx - w / 2f, mid - h / 2f, w, h);
            } else {
                batch.setColor(BOX_DARK);
                batch.draw(circleEdge, cx - MAP_ICON / 2f, mid - MAP_ICON / 2f, MAP_ICON, MAP_ICON);
                batch.setColor((Color) PLACES[i][1]);
                batch.draw(circle, cx - MAP_ICON / 2f, mid - MAP_ICON / 2f, MAP_ICON, MAP_ICON);
                batch.setColor(Color.WHITE);
            }
            boldFont.setColor(TEXT);
            boldFont.draw(batch, (String) PLACES[i][2], TEXT_X - 20f, mid + boldFont.getCapHeight() + 6f);
            textFont.setColor(GREY);
            textFont.draw(batch, (String) PLACES[i][3], TEXT_X - 20f, mid - 6f);
            if (i < PLACES.length - 1) rect(LINE, LINE_X, top - MAP_ROW_GAP, LINE_W, 2f);
        }
        boldFont.setColor(Color.WHITE);
        textFont.setColor(Color.WHITE);
    }

    // ---- page 3, right: how to set a waypoint and follow it ----
    private void drawWaypoints() {
        float dx = PAGE_SHIFT;
        int pressed = (int) (time / PRESS_TIME) % WAYPOINT_ROWS.length;   // the keys "press" in turn, like page 1
        for (int i = 0; i < WAYPOINT_ROWS.length; i++) {
            float top = ROW_TOP - i * ROW_GAP;
            float mid = top - 24f;
            boolean down = i == pressed;
            Texture icon = waypointIcons[i];
            float h = Float.parseFloat(WAYPOINT_ROWS[i][1]);
            float w = icon.getWidth() * h / icon.getHeight();
            float shade = down ? PRESS_SHADE : 1f;
            batch.setColor(shade, shade, shade, 1f);
            batch.draw(icon, ICON_X + dx, mid - h / 2f - (down ? PRESS_DROP : 0f), w, h);
            batch.setColor(Color.WHITE);
            rowFont.setColor(down ? RED : TEXT);
            rowFont.draw(batch, WAYPOINT_ROWS[i][2], TEXT_X + dx, mid + rowFont.getCapHeight() / 2f);
            rect(LINE, LINE_X + dx, top - 54f, LINE_W, 2f);
        }
        rowFont.setColor(Color.WHITE);
        // what the waypoint does, in a box like the goal
        float x = 680f, w = 408f;
        rect(BOX_EDGE, x, 150f, w, 130f);
        rect(BOX_DARK, x + 4f, 154f, w - 8f, 122f);
        rect(BOX_FILL, x + 6f, 156f, w - 12f, 118f);
        centered(boldFont, "FOLLOW THE ROUTE LINE", TEXT, 252f);
        centered(textFont, "It leads you to your waypoint.", TEXT, 222f);
        centered(textFont, "Road blocked? Find another way!", RED, 194f);
        centered(textFont, "The Radio shows floods on the map.", TEXT, 166f);
        boldFont.setColor(Color.WHITE);
        textFont.setColor(Color.WHITE);
    }

    // BACK / NEXT under the book, like the goal box; the page number between them
    private void drawPageButtons(boolean onBack, boolean onNext) {
        if (page > 0) button("BACK", BACK_X, onBack);
        if (page < PAGES - 1) button("NEXT", NEXT_X, onNext);
        boldFont.setColor(CREAM);
        boldFont.draw(batch, (page + 1) + " / " + PAGES, BACK_X + BUTTON_W, BUTTON_Y + BUTTON_H / 2f + boldFont.getCapHeight() / 2f,
            NEXT_X - BACK_X - BUTTON_W, Align.center, false);
        boldFont.setColor(Color.WHITE);
    }

    private void button(String text, float x, boolean hover) {
        float s = hover ? HOVER_DARK : 1f;
        rectShaded(BOX_EDGE, s, x, BUTTON_Y, BUTTON_W, BUTTON_H);
        rectShaded(BOX_DARK, s, x + 4f, BUTTON_Y + 4f, BUTTON_W - 8f, BUTTON_H - 8f);
        rectShaded(BOX_FILL, s, x + 6f, BUTTON_Y + 6f, BUTTON_W - 12f, BUTTON_H - 12f);
        boldFont.setColor(TEXT);
        boldFont.draw(batch, text, x, BUTTON_Y + BUTTON_H / 2f + boldFont.getCapHeight() / 2f, BUTTON_W, Align.center, false);
        boldFont.setColor(Color.WHITE);
    }

    private void rectShaded(Color c, float shade, float x, float y, float w, float h) {
        batch.setColor(c.r * shade, c.g * shade, c.b * shade, 1f);
        batch.draw(pixel, x, y, w, h);
        batch.setColor(Color.WHITE);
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
        if (andrew != null) andrew.getTexture().dispose();
        if (lily != null) lily.getTexture().dispose();
        pixel.dispose();
        for (Texture t : rowIcons) t.dispose();
        for (Texture t : statusIcons) t.dispose();
        for (Texture t : itemIcons) t.dispose();
        for (Texture t : placeIcons) if (t != null) t.dispose();
        for (Texture t : waypointIcons) t.dispose();
        circle.dispose();
        circleEdge.dispose();
    }
}
