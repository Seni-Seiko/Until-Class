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

// "Pack Up Your Bag": the player picks 5 of the items at home before the day starts (the Radio is bought, not at home).
public class GoBagScreen {

    // ---- the items you can pick: every item in ItemCatalog (edit them there) ----
    // everything at home. The Radio is locked (dimmed) until the player has bought one at a store
    private static final Item[] ITEMS = ItemCatalog.all();
    private static final float LOCKED_ALPHA = 0.25f;   // how faded a locked item is
    private static final String RADIO_HINT = "You don't have one yet. Buy a Radio at the Suki Store near home.";

    // ---- change these numbers to adjust the look ----
    private static final float SCREEN_W = 1280f;
    private static final float SCREEN_H = 720f;
    private static final float DARKEN = 0.7f;        // black over the background
    private static final float DIM_ALPHA = 0.3f;     // packed items in the grid are see-through
    private static final float ARROW_SCALE = 3f;

    // ui/gobag_shop_panel.png fills the screen (1280x720): the title, the EQUIPMENT page (left, with the boy and
    // the "EQUIPPED" line) and the ITEMS page (right) are in the picture. Everything below sits on those pages.

    // left page: the 5 bag slots under "EQUIPPED", the 2/5 counter under them
    private static final float LEFT_PAGE_MID_X = 398f;
    private static final float BAG_X = 214f, BAG_Y = 186f;           // bottom-left of the first bag slot (5 slots centred on the page)
    private static final float COUNTER_Y = 152f;                     // top of the counter text

    // right page: item grid under "ITEMS", the item info under it, START DAY / BACK at the bottom
    private static final int GRID_COLS = 4;
    private static final float GRID_X = 732f, GRID_TOP_Y = 522f;     // top-left of the grid
    private static final float GRID_GAP = 16f;
    private static final float INFO_X = 700f, INFO_TOP_Y = 330f, INFO_W = 388f;
    private static final Color PAGE_TEXT = Color.valueOf("3D2A5A");  // dark purple, like the page headers

    // both grid slots and bag slots
    private static final float SLOT_SCALE = 1f;      // the slot pictures (bottom_inventory_...) are 64x64
    private static final float SLOT_GAP = 12f;
    private static final float ICON_SCALE = 1.4f;    // icons fit a 32x32 box at this scale (about 45 px)

    // the START DAY button (ui/button_start_day.png, 416x96) at the bottom of the ITEMS page;
    // it gets darker while the mouse is on it
    private static final float START_X = 759f, START_Y = 138f, START_W = 250f, START_H = 58f;
    private static final float BUTTON_DARK = 0.7f;                   // how dark a pointed-at button gets (1 = not at all)
    // EXIT: a red X in the upper right of the book (same place as the shop's); it goes back, like Esc
    private static final float EXIT_X = 1098f, EXIT_Y = 611f, EXIT_SIZE = 36f;
    private static final Color EXIT_FILL = Color.valueOf("C9483C"), EXIT_EDGE = Color.valueOf("2B2420");
    private static final float MESSAGE_Y = 698f;                     // "Pack your School ID!" above the panel

    private static final float RAIN_SCALE = 4f;
    private static final float RAIN_SPEED_DOWN = 600f, RAIN_SPEED_LEFT = 120f;
    private static final float FAR_SPEED_DOWN = 250f, FAR_SPEED_LEFT = 50f;

    private static final float FLASH_TIME = 0.5f;    // how long the counter flashes red
    private static final float MESSAGE_TIME = 2f;    // how long "Pack your School ID!" stays
    private static final float TIP_Y = 702f;          // the tip line ("Click the School ID...", "Pack a Flashlight!"): top of the text, above the book
    private static final float TIP_SCALE = 1.35f;     // how much bigger the tip is than the other messages

    private static final int FONT_SIZE = 36;
    private static final int SMALL_FONT_SIZE = 24;   // big enough that W does not look like U
    private static final int NAME_FONT_SIZE = 32;    // PixelOperator-Bold, item names
    private static final int DESC_FONT_SIZE = 24;    // PixelOperator, item descriptions
    private static final int TIP_FONT_SIZE = 24;     // VL Gothic Regular, the Day 1 tip under the book
    // --------------------------------------------------

    private GameState gameState;
    private OrthographicCamera camera;
    private FitViewport viewport;
    private SpriteBatch batch;
    private ShapeRenderer shape;
    private Texture bg, panel, arrow, slot, slotSelected, startButton;
    private Texture rainTex, rainFarTex;
    private Texture[] icons = new Texture[ITEMS.length];  // same order as ITEMS
    private BitmapFont font, smallFont;
    private BitmapFont nameFont, descFont;   // Pixel Operator (no outline), for the item info
    private BitmapFont tipFont;              // VL Gothic Regular, for the Day 1 tip
    private String lastTip;                  // the tip shown last frame (the tip sound plays when it changes)
    private float stateTime = 0f;

    // one button: START DAY (a picture). Esc still goes BACK.
    private String[] menuItems = {"START DAY"};
    private boolean onMenu = false;   // false = cursor is on the item grid, true = on the bottom menu
    private int cursor = 0;           // which grid item the keyboard is on (0 to 7)
    private int selected = 0;         // which menu word is selected
    private float flashTimer = 0f;    // > 0 while the counter is red
    private float messageTimer = 0f;  // > 0 while the message shows
    private String message = "";      // "Pack your School ID!" or "Buy a Radio at a store first!"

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
        panel = loadTexture("ui/gobag_shop_panel.png");
        arrow = loadTexture("ui/arrow.png");
        slot = loadTexture("ui/bottom_inventory_not selected.png");
        slotSelected = loadTexture("ui/bottom_inventory_selected.png");
        startButton = loadTexture("ui/button_start_day.png");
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
        nameFont = makePixelFont("fonts/PixelOperator-Bold.ttf", NAME_FONT_SIZE);   // item names
        descFont = makePixelFont("fonts/PixelOperator.ttf", DESC_FONT_SIZE);        // item descriptions
        tipFont = makeFontFrom("fonts/VL Gothic regular.ttf", TIP_FONT_SIZE, 2);           // VL Gothic Regular, the Day 1 tip
        tipFont.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);   // smooth font

        lastMouseX = Gdx.input.getX();
        lastMouseY = Gdx.input.getY();
    }

    private Texture loadTexture(String path) {
        Texture t = new Texture(path);
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return t;
    }

    // a Pixel Operator font: no outline, dark text on the light pages (coloured when drawn)
    private BitmapFont makePixelFont(String path, int size) {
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

    private BitmapFont makeFont(int size, int border) {
        return makeFontFrom("fonts/menu.ttf", size, border);
    }

    // white letters with a black outline from any font file
    private BitmapFont makeFontFrom(String path, int size, int border) {
        FreeTypeFontGenerator gen = new FreeTypeFontGenerator(Gdx.files.internal(path));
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
            if (x >= START_X && x <= START_X + START_W && y >= START_Y && y <= START_Y + START_H) {
                return i;
            }
        }
        return -1;
    }

    // ---- actions ----

    // pack the item if it is not in the bag, unpack it if it is
    private boolean locked(Item item) {
        return lockedUntilLater(item) || (item.name.equals(ItemCatalog.RADIO) && !gameState.ownsRadio);
    }

    // not at home yet: it is given in a later day's evening scene (see ItemCatalog.unlockDay)
    private boolean lockedUntilLater(Item item) {
        return gameState.day < ItemCatalog.unlockDay(item.name);
    }

    // came home yesterday evening: today is the first day it can be packed (gets a NEW! tag)
    private boolean newToday(Item item) {
        return gameState.day > 1 && gameState.day == ItemCatalog.unlockDay(item.name);
    }

    private String lockedHint(Item item) {
        return lockedUntilLater(item) ? "Not at home yet. Unlocks on Day " + ItemCatalog.unlockDay(item.name) + "." : RADIO_HINT;
    }

    private void toggle(Item item) {
        if (lockedUntilLater(item)) {
            message = item.name + " unlocks on Day " + ItemCatalog.unlockDay(item.name) + "!";
            messageTimer = MESSAGE_TIME;
            return;
        }
        if (locked(item)) {
            message = "Buy a Radio at a store first!";
            messageTimer = MESSAGE_TIME;
            return;
        }
        if (gameState.isPacked(item)) {
            gameState.unpack(item);
        } else if (!gameState.pack(item)) {
            flashTimer = FLASH_TIME;  // bag is full: flash the counter red
        } else {
            SoundManager.playUi(SoundEffect.PURCHASE);   // packed it
        }
    }

    // returns 0 if the day can start, or -1 if School ID is missing
    private int tryStartDay() {
        if (!gameState.has("School ID")) {
            message = "Pack your School ID!";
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
            int rows = (ITEMS.length + GRID_COLS - 1) / GRID_COLS;   // the last row can be part-full
            if (left) col = (col + GRID_COLS - 1) % GRID_COLS;
            if (right) col = (col + 1) % GRID_COLS;
            if (up && row > 0) row--;
            if (down) {
                if (row < rows - 1) row++;
                else { onMenu = true; selected = 0; }  // down from the bottom row goes to the menu
            }
            cursor = Math.min(row * GRID_COLS + col, ITEMS.length - 1);   // no item there: the last one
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
        boolean exitHover = overExit(mouse.x, mouse.y);
        int hoverNow = gridHover != -1 ? gridHover : menuHover != -1 ? 1000 + menuHover : exitHover ? 2000 : -1;
        if (hoverNow != -1 && hoverNow != lastHovered) SoundManager.playUi(SoundEffect.HOVER);
        lastHovered = hoverNow;

        // only move the cursor when the mouse really moved, so the keyboard still works
        boolean mouseMoved = Gdx.input.getX() != lastMouseX || Gdx.input.getY() != lastMouseY;
        lastMouseX = Gdx.input.getX();
        lastMouseY = Gdx.input.getY();
        if (mouseMoved && gridHover != -1) { cursor = gridHover; onMenu = false; }
        if (mouseMoved && menuHover != -1) { selected = menuHover; onMenu = true; }

        if (!Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) return -1;

        if (exitHover) return 1;   // EXIT: back, same as Esc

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

    private boolean overExit(float x, float y) {
        return x >= EXIT_X && x <= EXIT_X + EXIT_SIZE && y >= EXIT_Y && y <= EXIT_Y + EXIT_SIZE;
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
        // (no rain here: just the book)

        // the book picture fills the screen (title, page headers and the boy are in it)
        batch.draw(panel, 0, 0, SCREEN_W, SCREEN_H);

        drawLeftSide();
        drawGrid();
        drawInfo();
        drawMenu();
        // the tip above the book; a red message ("Pack your School ID!") uses the same spot, so it waits for it
        String tip = tipForToday();
        if (tip != null && messageTimer <= 0) showTip(tip);

        batch.end();
    }

    // what the tip line above the book says today, or null for no tip
    private String tipForToday() {
        if (gameState.day == 1) {   // Day 1: one step at a time
            if (!gameState.has("School ID")) return "Click the School ID to pack it. You need it to enter school!";
            if (!gameState.has("Water")) return "Mom said to bring water. Pack the Water too.";
            return "Only " + GameState.BAG_SIZE + " slots: pack for the weather. Then press START DAY.";
        }
        if (gameState.day == 3 && !gameState.has(ItemCatalog.FLASHLIGHT)) {   // dark storm morning
            return "It's dark out. Pack a Flashlight!";
        }
        return null;
    }

    // draws the tip (the tip sound plays when a new one appears)
    private void showTip(String tip) {
        if (!tip.equals(lastTip)) SoundManager.playUi(SoundEffect.TIP);   // a new tip came up
        lastTip = tip;
        drawTip(tip);
    }

    // one pulsing tip line above the book
    private void drawTip(String tip) {
        float pulse = 0.5f + 0.5f * (float) Math.sin(stateTime * 4f);
        tipFont.setColor(1f, 0.85f + 0.15f * pulse, 0.3f + 0.7f * pulse, 1f);   // yellow <-> white
        float oldX = tipFont.getData().scaleX, oldY = tipFont.getData().scaleY;
        tipFont.getData().setScale(oldX * TIP_SCALE, oldY * TIP_SCALE);   // bigger, so it's noticed
        tipFont.draw(batch, tip, 0, TIP_Y, SCREEN_W, Align.center, false);   // VL Gothic Regular, like the objective
        tipFont.getData().setScale(oldX, oldY);
        tipFont.setColor(Color.WHITE);
    }

    // EQUIPMENT page: the 5 bag slots under "EQUIPPED" and the 2/5 counter under them
    private void drawLeftSide() {
        for (int i = 0; i < GameState.BAG_SIZE; i++) {
            batch.draw(slot, bagX(i), BAG_Y, slotSize(), slotSize());
            if (i < gameState.bag.size()) {
                drawIcon(iconFor(gameState.bag.get(i)), bagX(i), BAG_Y);
            }
        }

        // "BAG 2/5" in Pixel Operator (like the shop); turns red for a moment when the bag is full
        descFont.setColor(flashTimer > 0 ? red : PAGE_TEXT);
        descFont.draw(batch, "BAG " + gameState.bag.size() + "/" + GameState.BAG_SIZE, LEFT_PAGE_MID_X - 100f, COUNTER_Y,
            200f, Align.center, false);
    }

    // ITEMS page: the items at home, 4 across. packed ones are dimmed
    private void drawGrid() {
        for (int i = 0; i < ITEMS.length; i++) {
            boolean isCursor = !onMenu && i == cursor;
            batch.draw(isCursor ? slotSelected : slot, gridX(i), gridY(i), slotSize(), slotSize());
            if (locked(ITEMS[i])) batch.setColor(0.3f, 0.3f, 0.3f, LOCKED_ALPHA);   // not owned yet
            else if (gameState.isPacked(ITEMS[i])) batch.setColor(1f, 1f, 1f, DIM_ALPHA);
            drawIcon(icons[i], gridX(i), gridY(i));
            batch.setColor(Color.WHITE);
            if (newToday(ITEMS[i])) {   // NEW! in the slot's top-left corner, gently pulsing
                float pulse = 0.5f + 0.5f * (float) Math.sin(stateTime * 5f);
                smallFont.setColor(1f, 0.85f + 0.15f * pulse, 0.3f * pulse, 1f);
                smallFont.draw(batch, "NEW!", gridX(i) + 2f, gridY(i) + slotSize() + 6f);
                smallFont.setColor(Color.WHITE);
            }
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

    // name and description of the item under the mouse (or the keyboard cursor), under the grid
    private void drawInfo() {
        Item item = null;
        int bagHover = bagUnderMouse(mouse.x, mouse.y);
        if (bagHover != -1) item = gameState.bag.get(bagHover);
        else if (!onMenu) item = ITEMS[cursor];
        if (item == null) return;

        float y = INFO_TOP_Y;
        String name = item.name.toUpperCase();
        nameFont.setColor(PAGE_TEXT);
        nameFont.draw(batch, name, INFO_X, y);   // Pixel Operator Bold, bigger
        if (item.required) {   // "REQUIRED" beside the name, to save room
            layout.setText(nameFont, name);
            descFont.setColor(red);
            descFont.draw(batch, "REQUIRED", INFO_X + layout.width + 16f, y - 4f);
        }
        y -= nameFont.getCapHeight() + 18f;

        String description = locked(item) ? lockedHint(item) : item.description;   // where to get it / when
        layout.setText(descFont, description, locked(item) ? red : PAGE_TEXT, INFO_W, Align.left, true);   // Pixel Operator
        descFont.draw(batch, layout, INFO_X, y);
    }

    // the START DAY button, plus the School ID warning above the book
    private void drawMenu() {
        // START DAY: darker while the mouse is on it
        boolean pointed = menuUnderMouse(mouse.x, mouse.y) == 0;
        float shade = pointed ? BUTTON_DARK : 1f;
        batch.setColor(shade, shade, shade, 1f);
        batch.draw(startButton, START_X, START_Y, START_W, START_H);
        batch.setColor(Color.WHITE);

        // EXIT: red square with a white X, darker while the mouse is on it
        float exitShade = overExit(mouse.x, mouse.y) ? BUTTON_DARK : 1f;
        batch.end();
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shape.setProjectionMatrix(camera.combined);
        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(EXIT_EDGE);
        shape.rect(EXIT_X, EXIT_Y, EXIT_SIZE, EXIT_SIZE);
        shape.setColor(EXIT_FILL.r * exitShade, EXIT_FILL.g * exitShade, EXIT_FILL.b * exitShade, 1f);
        shape.rect(EXIT_X + 3f, EXIT_Y + 3f, EXIT_SIZE - 6f, EXIT_SIZE - 6f);
        float pad = EXIT_SIZE * 0.28f;
        shape.setColor(exitShade, exitShade, exitShade, 1f);
        shape.rectLine(EXIT_X + pad, EXIT_Y + pad, EXIT_X + EXIT_SIZE - pad, EXIT_Y + EXIT_SIZE - pad, 4f);
        shape.rectLine(EXIT_X + pad, EXIT_Y + EXIT_SIZE - pad, EXIT_X + EXIT_SIZE - pad, EXIT_Y + pad, 4f);
        shape.end();
        batch.begin();

        if (messageTimer > 0) {
            tipFont.setColor(red);   // VL Gothic Regular, like the other tips
            tipFont.draw(batch, message, 0, MESSAGE_Y, SCREEN_W, Align.center, false);
            tipFont.setColor(Color.WHITE);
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
        startButton.dispose();
        rainTex.dispose();
        rainFarTex.dispose();
        for (Texture t : icons) t.dispose();
        font.dispose();
        smallFont.dispose();
        nameFont.dispose();
        descFont.dispose();
        tipFont.dispose();
    }
}
