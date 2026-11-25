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
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

// "Pack Up Your Bag": the player picks 4 of the 8 items before the day starts.
public class GoBagScreen {

    // ---- the items you can pick: every item in ItemCatalog (edit them there) ----
    private static final Item[] ITEMS = ItemCatalog.all();

    // ---- change these numbers to adjust the look ----
    private static final float SCREEN_W = 1280f;
    private static final float SCREEN_H = 720f;
    private static final float DARKEN = 0.7f;        // black over the background
    private static final float DIM_ALPHA = 0.3f;     // packed items in the grid are see-through
    private static final float ARROW_SCALE = 3f;

    private static final float TITLE_Y = 615f;

    // left side
    private static final float PORTRAIT_X = 110f, PORTRAIT_TOP_Y = 570f, PORTRAIT_SCALE = 3f;
    private static final float BACKPACK_X = 290f, BACKPACK_Y = 410f, BACKPACK_SCALE = 4f;
    private static final float COUNTER_X = 440f, COUNTER_Y = 490f;
    private static final float BAG_X = 110f, BAG_Y = 290f;           // bottom-left of the first bag slot

    // right side
    private static final int GRID_COLS = 4;
    private static final float GRID_X = 680f, GRID_TOP_Y = 570f;     // top-left of the grid
    private static final float GRID_GAP = 24f;
    private static final float INFO_X = 680f, INFO_TOP_Y = 360f, INFO_W = 500f;

    // both grid slots and bag slots
    private static final float SLOT_SCALE = 2f;
    private static final float SLOT_GAP = 12f;
    private static final float ICON_SCALE = 2f;

    // bottom menu
    private static final float MENU_X = 150f;
    private static final float MENU_TOP_Y = 230f;
    private static final float MENU_SPACING = 58f;
    private static final float MESSAGE_X = 420f, MESSAGE_Y = 172f;

    private static final float RAIN_SCALE = 4f;
    private static final float RAIN_SPEED_DOWN = 600f, RAIN_SPEED_LEFT = 120f;
    private static final float FAR_SPEED_DOWN = 250f, FAR_SPEED_LEFT = 50f;

    private static final float FLASH_TIME = 0.5f;    // how long the counter flashes red
    private static final float MESSAGE_TIME = 2f;    // how long "Pack your School ID!" stays
    private static final float DAY1_TIP_Y = 40f;      // Day 1 tip line ("Click the School ID..."), top of the text from the bottom

    private static final int FONT_SIZE = 36;
    private static final int SMALL_FONT_SIZE = 24;   // big enough that W does not look like U
    // --------------------------------------------------

    private GameState gameState;
    private OrthographicCamera camera;
    private FitViewport viewport;
    private SpriteBatch batch;
    private ShapeRenderer shape;
    private Texture bg, panel, arrow, slot, slotSelected, backpack, portraitFemale, portraitMale;
    private Texture rainTex, rainFarTex;
    private Texture[] icons = new Texture[ITEMS.length];  // same order as ITEMS
    private BitmapFont font, smallFont;
    private float stateTime = 0f;

    private String[] menuItems = {"START DAY", "BACK"};
    private boolean onMenu = false;   // false = cursor is on the item grid, true = on the bottom menu
    private int cursor = 0;           // which grid item the keyboard is on (0 to 7)
    private int selected = 0;         // which menu word is selected
    private float flashTimer = 0f;    // > 0 while the counter is red
    private float messageTimer = 0f;  // > 0 while the School ID message shows

    private Color orange = new Color(1f, 0.6f, 0.2f, 1f);
    private Color red = new Color(1f, 0.25f, 0.25f, 1f);
    private GlyphLayout layout = new GlyphLayout();
    private Vector3 mouse = new Vector3();
    private int lastMouseX = -1, lastMouseY = -1;
    private int lastHovered = -1;   // what was under the mouse last frame (for the hover sound)

    public GoBagScreen(GameState gameState) {
        this.gameState = gameState;
        camera = new OrthographicCamera();
        viewport = new FitViewport(SCREEN_W, SCREEN_H, camera);
        batch = new SpriteBatch();
        shape = new ShapeRenderer();

        bg = loadTexture("ui/title_bg.png");
        panel = loadTexture("ui/gobag_panel.png");
        arrow = loadTexture("ui/arrow.png");
        slot = loadTexture("ui/slot.png");
        slotSelected = loadTexture("ui/slot_selected.png");
        backpack = loadTexture("ui/backpack.png");
        portraitFemale = loadTexture("ui/portrait_female.png");
        portraitMale = loadTexture("ui/portrait_male.png");
        for (int i = 0; i < ITEMS.length; i++) {
            icons[i] = loadTexture(ITEMS[i].iconPath);
        }

        // rain tiles repeat forever, so we can scroll them
        rainTex = loadTexture("ui/rain.png");
        rainFarTex = loadTexture("ui/rain_far.png");
        rainTex.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat);
        rainFarTex.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat);

        font = makeFont(FONT_SIZE, 3);
        smallFont = makeFont(SMALL_FONT_SIZE, 2);

        lastMouseX = Gdx.input.getX();
        lastMouseY = Gdx.input.getY();
    }

    private Texture loadTexture(String path) {
        Texture t = new Texture(path);
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return t;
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

    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    // ---- where things are on the screen ----

    private float slotSize() {
        return slot.getWidth() * SLOT_SCALE;
    }

    // bottom-left corner of grid slot i (4 across, 2 down)
    private float gridX(int i) {
        return GRID_X + (i % GRID_COLS) * (slotSize() + GRID_GAP);
    }

    private float gridY(int i) {
        return GRID_TOP_Y - slotSize() - (i / GRID_COLS) * (slotSize() + GRID_GAP);
    }

    // bottom-left corner of bag slot i
    private float bagX(int i) {
        return BAG_X + i * (slotSize() + SLOT_GAP);
    }

    private boolean inside(float x, float y, float left, float bottom, float size) {
        return x >= left && x <= left + size && y >= bottom && y <= bottom + size;
    }

    private int gridUnderMouse(float x, float y) {
        for (int i = 0; i < ITEMS.length; i++) {
            if (inside(x, y, gridX(i), gridY(i), slotSize())) return i;
        }
        return -1;
    }

    private int bagUnderMouse(float x, float y) {
        for (int i = 0; i < gameState.bag.size(); i++) {
            if (inside(x, y, bagX(i), BAG_Y, slotSize())) return i;
        }
        return -1;
    }

    private int menuUnderMouse(float x, float y) {
        for (int i = 0; i < menuItems.length; i++) {
            layout.setText(font, menuItems[i]);
            float top = MENU_TOP_Y - i * MENU_SPACING;
            if (x >= MENU_X && x <= MENU_X + layout.width && y >= top - layout.height && y <= top) {
                return i;
            }
        }
        return -1;
    }

    // ---- actions ----

    // pack the item if it is not in the bag, unpack it if it is
    private void toggle(Item item) {
        if (gameState.isPacked(item)) {
            gameState.unpack(item);
        } else if (!gameState.pack(item)) {
            flashTimer = FLASH_TIME;  // bag is full: flash the counter red
        }
    }

    // returns 0 if the day can start, or -1 if School ID is missing
    private int tryStartDay() {
        if (!gameState.has("School ID")) {
            messageTimer = MESSAGE_TIME;
            return -1;
        }
        return 0;
    }

    // returns -1 normally, 0 for START DAY, 1 for BACK
    public int render(float delta) {
        stateTime += delta;
        flashTimer -= delta;
        messageTimer -= delta;

        int chosen = handleKeyboard();
        int mouseChoice = handleMouse();
        if (mouseChoice != -1) chosen = mouseChoice;

        // starting or going back: clear the red message for next time
        if (chosen != -1) {
            messageTimer = 0f;
            flashTimer = 0f;
        }

        draw();
        return chosen;
    }

    private int handleKeyboard() {
        boolean up = Gdx.input.isKeyJustPressed(Input.Keys.W) || Gdx.input.isKeyJustPressed(Input.Keys.UP);
        boolean down = Gdx.input.isKeyJustPressed(Input.Keys.S) || Gdx.input.isKeyJustPressed(Input.Keys.DOWN);
        boolean left = Gdx.input.isKeyJustPressed(Input.Keys.A) || Gdx.input.isKeyJustPressed(Input.Keys.LEFT);
        boolean right = Gdx.input.isKeyJustPressed(Input.Keys.D) || Gdx.input.isKeyJustPressed(Input.Keys.RIGHT);
        boolean enter = Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE);

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) return 1;  // BACK

        // Tab jumps between the item grid and the bottom menu
        if (Gdx.input.isKeyJustPressed(Input.Keys.TAB)) {
            onMenu = !onMenu;
            return -1;
        }

        if (!onMenu) {
            int col = cursor % GRID_COLS;
            int row = cursor / GRID_COLS;
            int rows = ITEMS.length / GRID_COLS;
            if (left) col = (col + GRID_COLS - 1) % GRID_COLS;
            if (right) col = (col + 1) % GRID_COLS;
            if (up && row > 0) row--;
            if (down) {
                if (row < rows - 1) row++;
                else { onMenu = true; selected = 0; }  // down from the bottom row goes to the menu
            }
            cursor = row * GRID_COLS + col;
            if (enter) toggle(ITEMS[cursor]);
            return -1;
        }

        // on the bottom menu
        if (up) {
            if (selected == 0) onMenu = false;  // up from the first word goes back to the grid
            else selected--;
        }
        if (down) selected = (selected + 1) % menuItems.length;
        if (enter) {
            if (selected == 0) return tryStartDay();
            return 1;
        }
        return -1;
    }

    private int handleMouse() {
        mouse.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        viewport.unproject(mouse);
        int gridHover = gridUnderMouse(mouse.x, mouse.y);
        int bagHover = bagUnderMouse(mouse.x, mouse.y);
        int menuHover = menuUnderMouse(mouse.x, mouse.y);
        int hoverNow = gridHover != -1 ? gridHover : menuHover != -1 ? 1000 + menuHover : -1;
        if (hoverNow != -1 && hoverNow != lastHovered) SoundManager.playUi(SoundEffect.HOVER);
        lastHovered = hoverNow;

        // only move the cursor when the mouse really moved, so the keyboard still works
        boolean mouseMoved = Gdx.input.getX() != lastMouseX || Gdx.input.getY() != lastMouseY;
        lastMouseX = Gdx.input.getX();
        lastMouseY = Gdx.input.getY();
        if (mouseMoved && gridHover != -1) { cursor = gridHover; onMenu = false; }
        if (mouseMoved && menuHover != -1) { selected = menuHover; onMenu = true; }

        if (!Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) return -1;

        if (gridHover != -1) {
            cursor = gridHover;
            onMenu = false;
            toggle(ITEMS[gridHover]);
        } else if (bagHover != -1) {
            gameState.unpack(gameState.bag.get(bagHover));
        } else if (menuHover != -1) {
            selected = menuHover;
            onMenu = true;
            if (menuHover == 0) return tryStartDay();
            return 1;
        }
        return -1;
    }

    // ---- drawing ----

    private void draw() {
        ScreenUtils.clear(0f, 0f, 0f, 1f);
        viewport.apply();
        batch.setProjectionMatrix(camera.combined);
        shape.setProjectionMatrix(camera.combined);

        // background picture with a dark see-through layer on top
        batch.begin();
        batch.draw(bg, 0, 0, SCREEN_W, SCREEN_H);
        batch.end();
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(0f, 0f, 0f, DARKEN);
        shape.rect(0, 0, SCREEN_W, SCREEN_H);
        shape.end();

        batch.begin();

        // panel in the middle, at the biggest whole-number scale that fits
        float s = Math.max(1, (int) Math.min(SCREEN_W / panel.getWidth(), SCREEN_H / panel.getHeight()));
        float panelW = panel.getWidth() * s;
        float panelH = panel.getHeight() * s;
        batch.draw(panel, (SCREEN_W - panelW) / 2f, (SCREEN_H - panelH) / 2f, panelW, panelH);

        font.draw(batch, "PACK UP YOUR BAG", 0, TITLE_Y, SCREEN_W, Align.center, false);

        drawLeftSide();
        drawGrid();
        drawInfo();
        drawMenu();
        drawRain();
        if (gameState.day == 1) drawDay1Tip();

        batch.end();
    }

    // Day 1 only: one line at the bottom telling the player what to do next
    private void drawDay1Tip() {
        String tip;
        if (!gameState.has("School ID")) tip = "Click the School ID to pack it. You need it to enter school!";
        else if (!gameState.has("Water")) tip = "Mom said to bring water. Pack the Water too.";
        else tip = "Only " + GameState.BAG_SIZE + " slots: pack for the weather. Then press START DAY.";
        float pulse = 0.5f + 0.5f * (float) Math.sin(stateTime * 4f);
        smallFont.setColor(1f, 0.85f + 0.15f * pulse, 0.3f + 0.7f * pulse, 1f);   // yellow <-> white
        smallFont.draw(batch, tip, 0, DAY1_TIP_Y, SCREEN_W, Align.center, false);
        smallFont.setColor(Color.WHITE);
    }

    // portrait, backpack, counter and the 4 bag slots
    private void drawLeftSide() {
        Texture portrait = gameState.isFemale ? portraitFemale : portraitMale;
        float pw = portrait.getWidth() * PORTRAIT_SCALE;
        float ph = portrait.getHeight() * PORTRAIT_SCALE;
        batch.draw(portrait, PORTRAIT_X, PORTRAIT_TOP_Y - ph, pw, ph);

        batch.draw(backpack, BACKPACK_X, BACKPACK_Y,
            backpack.getWidth() * BACKPACK_SCALE, backpack.getHeight() * BACKPACK_SCALE);

        // counter turns red for a moment when the bag is full
        font.setColor(flashTimer > 0 ? red : Color.WHITE);
        font.draw(batch, gameState.bag.size() + "/" + GameState.BAG_SIZE, COUNTER_X, COUNTER_Y);
        font.setColor(Color.WHITE);

        for (int i = 0; i < GameState.BAG_SIZE; i++) {
            batch.draw(slot, bagX(i), BAG_Y, slotSize(), slotSize());
            if (i < gameState.bag.size()) {
                drawIcon(iconFor(gameState.bag.get(i)), bagX(i), BAG_Y);
            }
        }
    }

    // the 8 items, 4 across and 2 down. packed ones are dimmed
    private void drawGrid() {
        for (int i = 0; i < ITEMS.length; i++) {
            boolean isCursor = !onMenu && i == cursor;
            batch.draw(isCursor ? slotSelected : slot, gridX(i), gridY(i), slotSize(), slotSize());
            if (gameState.isPacked(ITEMS[i])) batch.setColor(1f, 1f, 1f, DIM_ALPHA);
            drawIcon(icons[i], gridX(i), gridY(i));
            batch.setColor(Color.WHITE);
        }
    }

    // draw an item icon centered in the slot whose bottom-left is (x, y)
    // any picture size fits: shrunk or grown to the size of a 32x32 icon at ICON_SCALE
    private void drawIcon(Texture icon, float x, float y) {
        if (icon == null) return;
        float box = 32f * ICON_SCALE;
        float scale = Math.min(box / icon.getWidth(), box / icon.getHeight());
        float w = icon.getWidth() * scale;
        float h = icon.getHeight() * scale;
        batch.draw(icon, x + (slotSize() - w) / 2f, y + (slotSize() - h) / 2f, w, h);
    }

    // by name, so bought items (copies) get their picture too
    private Texture iconFor(Item item) {
        for (int i = 0; i < ITEMS.length; i++) {
            if (ITEMS[i].name.equals(item.name)) return icons[i];
        }
        return null;
    }

    // name and description of the item under the mouse (or the keyboard cursor)
    private void drawInfo() {
        Item item = null;
        int bagHover = bagUnderMouse(mouse.x, mouse.y);
        if (bagHover != -1) item = gameState.bag.get(bagHover);
        else if (!onMenu) item = ITEMS[cursor];
        if (item == null) return;

        float y = INFO_TOP_Y;
        font.draw(batch, item.name.toUpperCase(), INFO_X, y);
        y -= font.getCapHeight() + 24f;

        layout.setText(smallFont, item.description, Color.WHITE, INFO_W, Align.left, true);
        smallFont.draw(batch, layout, INFO_X, y);
        y -= layout.height + 16f;

        if (item.required) {
            smallFont.setColor(red);
            smallFont.draw(batch, "REQUIRED", INFO_X, y);
            smallFont.setColor(Color.WHITE);
        }
    }

    // START DAY / BACK with the arrow, plus the School ID warning
    private void drawMenu() {
        for (int i = 0; i < menuItems.length; i++) {
            font.setColor(onMenu && i == selected ? orange : Color.WHITE);
            font.draw(batch, menuItems[i], MENU_X, MENU_TOP_Y - i * MENU_SPACING);
        }
        font.setColor(Color.WHITE);

        if (onMenu) {
            float arrowW = arrow.getWidth() * ARROW_SCALE;
            float arrowH = arrow.getHeight() * ARROW_SCALE;
            float arrowY = MENU_TOP_Y - selected * MENU_SPACING - font.getCapHeight() / 2f - arrowH / 2f;
            batch.draw(arrow, MENU_X - arrowW - 15f, arrowY, arrowW, arrowH);
        }

        if (messageTimer > 0) {
            smallFont.setColor(red);
            smallFont.draw(batch, "Pack your School ID!", MESSAGE_X, MESSAGE_Y);
            smallFont.setColor(Color.WHITE);
        }
    }

    // two layers of rain over everything; the far layer is bigger and slower
    private void drawRain() {
        drawRainLayer(rainFarTex, FAR_SPEED_DOWN, FAR_SPEED_LEFT);
        drawRainLayer(rainTex, RAIN_SPEED_DOWN, RAIN_SPEED_LEFT);
    }

    private void drawRainLayer(Texture t, float speedDown, float speedLeft) {
        float tileW = t.getWidth() * RAIN_SCALE;
        float tileH = t.getHeight() * RAIN_SCALE;
        float across = SCREEN_W / tileW;
        float up = SCREEN_H / tileH;
        float u = (stateTime * speedLeft / tileW) % 1f;
        float v = (stateTime * speedDown / tileH) % 1f;
        // v goes down the picture, so taking it away moves the rain down the screen
        batch.draw(t, 0, 0, SCREEN_W, SCREEN_H, u, -v + up, u + across, -v);
    }

    public void dispose() {
        batch.dispose();
        shape.dispose();
        bg.dispose();
        panel.dispose();
        arrow.dispose();
        slot.dispose();
        slotSelected.dispose();
        backpack.dispose();
        portraitFemale.dispose();
        portraitMale.dispose();
        rainTex.dispose();
        rainFarTex.dispose();
        for (Texture t : icons) t.dispose();
        font.dispose();
        smallFont.dispose();
    }
}
