package com.DiceGoddess.UntilClass.shop;

import com.DiceGoddess.UntilClass.GameState;
import com.DiceGoddess.UntilClass.Item;
import com.DiceGoddess.UntilClass.ItemCatalog;
import com.DiceGoddess.UntilClass.KeyText;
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

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Sari-sari store window. Same look as "Pack Up Your Bag" (GoBagScreen), drawn over the game:
// left = what is in your bag, right = what the store sells and your money, top right = EXIT.
// Clicking an item (or Enter on it) buys it: pays and puts it in the bag. EXIT, E or Esc closes it.
// Bag full? Buying asks which bag item to leave at the store (click it or press 1-5; Esc cancels).
// Required items (School ID) can't be left.
public class ShopScreen {

    // ---- change these numbers to adjust the look (same as GoBagScreen) ----
    private static final float SCREEN_W = 1280f;
    private static final float SCREEN_H = 720f;
    private static final float DARKEN = 0.7f;        // black over the game behind the shop
    private static final float ARROW_SCALE = 3f;

    // ui/shop_panel.png fills the screen (1280x720): the same book as the go-bag, for every store and market stall.
    // The store's name goes in the title strip at the top, in VL Gothic Regular, cream like the go-bag title.
    private static final float TITLE_TOP_Y = 632f;                    // top of the store name
    private static final int TITLE_FONT_SIZE = 28;
    private static final Color TITLE_COLOR = Color.valueOf("FFF9D9");
    private static final float BUTTON_DARK = 0.7f;                    // EXIT gets this dark while the mouse is on it
    private static final Color PAGE_TEXT = Color.valueOf("3D2A5A");   // dark purple, like the page headers

    // left page (EQUIPMENT): the 5 bag slots under "EQUIPPED", the 2/5 counter and money under them
    private static final float BAG_X = 214f, BAG_Y = 186f;           // bottom-left of the first bag slot (5 slots centred on the page)
    private static final float COUNTER_Y = 152f;                     // top of the counter / money line

    // right page (ITEMS): what the store sells, the item info, then the money row at the bottom
    private static final int GRID_COLS = 4;
    private static final float GRID_X = 732f, GRID_TOP_Y = 522f;     // top-left of the grid
    private static final float GRID_GAP = 16f;
    private static final float INFO_X = 700f, INFO_TOP_Y = 420f, INFO_W = 388f;   // shops have one row of items, so higher up
    // the money row at the bottom of the ITEMS page: thin line, "MONEY", coin + amount
    private static final float MONEY_ROW_Y = 160f;                   // middle of the row (bottom of the page)
    private static final float MONEY_LINE_ABOVE = 22f;               // the line is this far above the middle
    private static final float MONEY_ICON = 28f;                     // ui/money_icon.png size
    private static final Color MONEY_LINE = Color.valueOf("D8CFB2");
    // the money row's animation when money is spent
    private static final float MONEY_ANIM_TIME = 0.7f;   // seconds
    private static final float MONEY_POP = 0.35f;        // number grows this much at first (0.35 = 35%)
    private static final float MONEY_BOUNCE = 8f;        // coin bounces up this many pixels
    private static final float MONEY_RISE = 30f;         // "-12" floats up this far while fading
    private static final Color MONEY_SPENT = Color.valueOf("C9483C");   // red flash

    // both grid slots and bag slots (ui/slot.png and slot_selected.png, 40x40)
    private static final float SLOT_SCALE = 1f;      // the slot pictures (bottom_inventory_...) are 64x64
    private static final float SLOT_GAP = 12f;
    private static final float ICON_SCALE = 1.4f;    // icons fit a 32x32 box at this scale (about 45 px)

    // EXIT (a red X) in the upper right of the book (there is no BUY button: clicking an item buys it)
    private static final float MONEY_RIGHT = 1084f;                  // right end of the money row
    private static final float EXIT_X = 1098f, EXIT_Y = 611f, EXIT_SIZE = 36f;          // right of the bag tab, on the frame
    private static final Color EXIT_FILL = Color.valueOf("C9483C"), BUTTON_EDGE = Color.valueOf("2B2420");
    private static final float MESSAGE_Y = 698f;                     // messages and the "Bag full!" question, above the book

    private static final float RAIN_SCALE = 4f;
    private static final float RAIN_SPEED_DOWN = 600f, RAIN_SPEED_LEFT = 120f;
    private static final float FAR_SPEED_DOWN = 250f, FAR_SPEED_LEFT = 50f;

    private static final float MESSAGE_TIME = 2f;    // how long the red message stays

    private static final int FONT_SIZE = 36;
    private static final int SMALL_FONT_SIZE = 24;
    private static final int NAME_FONT_SIZE = 32;    // PixelOperator-Bold, item names
    private static final int DESC_FONT_SIZE = 24;    // PixelOperator, item descriptions
    // --------------------------------------------------

    private final GameState gameState;
    private final OrthographicCamera camera;
    private final FitViewport viewport;
    private final SpriteBatch batch;
    private final ShapeRenderer shape;
    private final Texture panel, arrow, slot, slotSelected, coin, pixel;
    private final Texture rainTex, rainFarTex;
    private final Map<String, Texture> icons = new HashMap<>();  // icon path -> picture, loaded once
    private final BitmapFont font, smallFont;
    private BitmapFont nameFont, descFont;   // Pixel Operator (no outline), for the item info
    private BitmapFont titleFont;            // VL Gothic Regular, the store name at the top
    private BitmapFont tipFont;              // VL Gothic Regular, the messages ("Bought Water!", "Bag full!...")
    private float stateTime = 0f;

    private Shop shop;            // the open shop, or null when closed
    private boolean open = false;

    private final String[] menuItems = {"EXIT"};   // the only button (the red X)
    private boolean onMenu = false;   // false = cursor is on the item grid, true = on the bottom menu
    private int cursor = 0;           // which grid item the keyboard is on
    private int selected = 0;         // which menu word is selected
    private float messageTimer = 0f;  // > 0 while the message shows
    private String message = "";
    private boolean boughtThisVisit = false;
    private ShopItem swapFor = null;   // bag full: waiting for the player to pick an item to leave for this
    private int lastMoney = 0;          // money last frame (to notice spending)
    private int countFrom = 0;          // the amount before paying (the number counts down from it)
    private int spentAmount = 0;        // for the "-12"
    private float moneyAnim = 0f;       // > 0 while the spend animation plays
    // not enough money: the MONEY row shakes, goes red and pulses (like the jeepney stop), then settles
    private static final float NO_MONEY_TIME = 1f, NO_MONEY_SHAKE = 6f;
    private float noMoneyTimer = 0f;

    private final Color orange = new Color(1f, 0.6f, 0.2f, 1f);
    private final Color red = new Color(1f, 0.25f, 0.25f, 1f);
    private final Color green = new Color(0.45f, 0.9f, 0.4f, 1f);
    private Color messageColor = red;
    private final GlyphLayout layout = new GlyphLayout();
    private final Vector3 mouse = new Vector3();
    private int lastMouseX = -1, lastMouseY = -1;
    private int lastHovered = -1;   // what was under the mouse last frame (for the hover sound)

    public ShopScreen(GameState gameState) {
        this.gameState = gameState;
        camera = new OrthographicCamera();
        viewport = new FitViewport(SCREEN_W, SCREEN_H, camera);
        batch = new SpriteBatch();
        shape = new ShapeRenderer();

        panel = loadTexture("ui/shop_panel.png");
        coin = loadTexture("ui/money_icon.png");
        Pixmap white = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        white.setColor(Color.WHITE);
        white.fill();
        pixel = new Texture(white);   // 1x1 white, for thin lines
        white.dispose();
        arrow = loadTexture("ui/arrow.png");
        slot = loadTexture("ui/bottom_inventory_not selected.png");
        slotSelected = loadTexture("ui/bottom_inventory_selected.png");

        rainTex = loadTexture("ui/rain.png");
        rainFarTex = loadTexture("ui/rain_far.png");
        rainTex.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat);
        rainFarTex.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat);

        font = makeFont(FONT_SIZE, 3);
        smallFont = makeFont(SMALL_FONT_SIZE, 2);
        nameFont = makePixelFont("fonts/PixelOperator-Bold.ttf", NAME_FONT_SIZE);   // item names
        descFont = makePixelFont("fonts/PixelOperator.ttf", DESC_FONT_SIZE);        // item descriptions
        titleFont = makePixelFont("fonts/VL Gothic regular.ttf", TITLE_FONT_SIZE);         // VL Gothic Regular, the store name (no outline)
        tipFont = makeTipFont();                                                    // VL Gothic Regular with an outline, the messages
        titleFont.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);   // smooth font
        tipFont.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
    }

    private Texture loadTexture(String path) {
        Texture t = new Texture(path);
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return t;
    }

    // icons are loaded the first time they are needed; null if the path is missing or the file does not exist
    private Texture icon(String path) {
        if (path == null) return null;
        if (!icons.containsKey(path)) {
            icons.put(path, Gdx.files.internal(path).exists() ? loadTexture(path) : null);
        }
        return icons.get(path);
    }

    // the tips/messages font: VL Gothic Regular, white with a black outline, coloured when drawn
    private BitmapFont makeTipFont() {
        FreeTypeFontGenerator gen = new FreeTypeFontGenerator(Gdx.files.internal("fonts/VL Gothic regular.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter p = new FreeTypeFontGenerator.FreeTypeFontParameter();
        p.size = 24;
        p.color = Color.WHITE;
        p.borderWidth = 2;
        p.borderColor = Color.BLACK;
        BitmapFont f = gen.generateFont(p);
        gen.dispose();
        return f;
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

    // ---- opening and closing ----

    public void open(String shopId) {
        shop = ShopCatalog.get(shopId);
        if (shop == null) {
            Gdx.app.log("Shop", "No shop with id '" + shopId + "' in ShopCatalog");
        }
        open = true;
        onMenu = false;
        cursor = 0;
        selected = 0;
        messageTimer = 0f;
        boughtThisVisit = false;
        lastMoney = gameState.money;   // no animation for money that changed while the shop was closed
        moneyAnim = 0f;
        noMoneyTimer = 0f;
        swapFor = null;
        viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
        lastMouseX = Gdx.input.getX();
        lastMouseY = Gdx.input.getY();
    }

    public boolean isOpen() {
        return open;
    }

    public void close() {
        open = false;
        shop = null;
    }

    private List<ShopItem> items() {
        return shop != null ? shop.items : java.util.Collections.emptyList();
    }

    // ---- where things are on the screen ----

    private float slotSize() {
        return slot.getWidth() * SLOT_SCALE;
    }

    private float gridX(int i) {
        return GRID_X + (i % GRID_COLS) * (slotSize() + GRID_GAP);
    }

    private float gridY(int i) {
        return GRID_TOP_Y - slotSize() - (i / GRID_COLS) * (slotSize() + GRID_GAP);
    }

    private float bagX(int i) {
        return BAG_X + i * (slotSize() + SLOT_GAP);
    }

    private boolean inside(float x, float y, float left, float bottom, float size) {
        return x >= left && x <= left + size && y >= bottom && y <= bottom + size;
    }

    private int gridUnderMouse(float x, float y) {
        for (int i = 0; i < items().size(); i++) {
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
            float[] r = buttonRect(i);
            if (x >= r[0] && x <= r[0] + r[2] && y >= r[1] && y <= r[1] + r[3]) {
                return i;
            }
        }
        return -1;
    }

    // ---- actions ----

    private void showMessage(String text) {
        showMessage(text, red);
    }

    private void showMessage(String text, Color color) {
        message = text;
        messageColor = color;
        messageTimer = MESSAGE_TIME;
    }

    // tried to buy without enough money: message, the no-money sound, and the MONEY row shakes red
    private void notEnoughMoney() {
        showMessage("Not enough money!");
        SoundManager.playUi(SoundEffect.NO_FARE);   // no_money_for_jeep.ogg, same as the jeepney stop
        noMoneyTimer = NO_MONEY_TIME;
    }

    // buys the item under the cursor: pays for it and puts it in the bag
    private void tryBuy() {
        if (items().isEmpty()) {
            showMessage("Nothing to buy here!");
            return;
        }
        ShopItem item = items().get(cursor);
        // gear is one of each (a second Raincoat does nothing); Water, Snack and First Aid can be stocked up
        if (isGear(item.name) && gameState.has(item.name)) {
            showMessage("You already have a " + item.name + "!");
            return;
        }
        if (item.name.equals(ItemCatalog.RADIO) && gameState.ownsRadio) {
            showMessage("You already have a Radio at home!");
            return;
        }
        if (gameState.isBagFull()) {
            if (gameState.money < item.price) {
                notEnoughMoney();
            } else {
                swapFor = item;   // ask which bag item to leave here (the question is drawn by drawMenu)
                SoundManager.playUi(SoundEffect.HOVER);
            }
        } else if (!gameState.spend(item.price)) {
            notEnoughMoney();
        } else {
            gameState.bag.add(ItemCatalog.create(item.name));
            if (item.name.equals(ItemCatalog.RADIO)) gameState.ownsRadio = true;   // it's at home from now on
            SoundManager.playUi(SoundEffect.SHOP_BUY);   // sell_buy_item.wav
            boughtThisVisit = true;
            showMessage("Bought " + item.name + "!", green);
        }
    }

    // items you only ever need one of
    private static boolean isGear(String name) {
        return name.equals(ItemCatalog.UMBRELLA) || name.equals(ItemCatalog.RAINCOAT)
            || name.equals(ItemCatalog.FLASHLIGHT) || name.equals(ItemCatalog.RADIO);
    }

    // true if something was bought since the shop was opened (the game plays the "buy" pop-up line)
    public boolean boughtThisVisit() {
        return boughtThisVisit;
    }

    // leave bag item i at the store and buy swapFor in its place
    private void swapOut(int i) {
        if (swapFor == null || i < 0 || i >= gameState.bag.size()) return;
        Item leaving = gameState.bag.get(i);
        if (leaving.required) {
            showMessage("You need your " + leaving.name + "!");
            return;
        }
        if (!gameState.spend(swapFor.price)) {
            notEnoughMoney();
            swapFor = null;
            return;
        }
        gameState.bag.set(i, ItemCatalog.create(swapFor.name));
        if (swapFor.name.equals(ItemCatalog.RADIO)) gameState.ownsRadio = true;   // it's at home from now on
        SoundManager.playUi(SoundEffect.SHOP_BUY);   // sell_buy_item.wav
        boughtThisVisit = true;
        showMessage("Left your " + leaving.name + ", bought " + swapFor.name + "!", green);
        swapFor = null;
    }

    // call once per frame while open (the game is frozen behind it)
    public void update(float delta) {
        if (!open) return;
        stateTime += delta;
        messageTimer -= delta;

        // E or Esc: stop picking an item to leave, or leave the store
        if (swapFor != null && (Gdx.input.isKeyJustPressed(Input.Keys.E) || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE))) {
            swapFor = null;
            return;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.E) || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            close();
            return;
        }

        if (handleKeyboard() || handleMouse()) close();  // true = LEAVE was chosen
    }

    // returns true if LEAVE was chosen
    private boolean handleKeyboard() {
        boolean up = Gdx.input.isKeyJustPressed(Input.Keys.W) || Gdx.input.isKeyJustPressed(Input.Keys.UP);
        boolean down = Gdx.input.isKeyJustPressed(Input.Keys.S) || Gdx.input.isKeyJustPressed(Input.Keys.DOWN);
        boolean left = Gdx.input.isKeyJustPressed(Input.Keys.A) || Gdx.input.isKeyJustPressed(Input.Keys.LEFT);
        boolean right = Gdx.input.isKeyJustPressed(Input.Keys.D) || Gdx.input.isKeyJustPressed(Input.Keys.RIGHT);
        boolean enter = Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE);

        // picking an item to leave: 1-5 choose the bag slot
        if (swapFor != null) {
            int[] keys = {Input.Keys.NUM_1, Input.Keys.NUM_2, Input.Keys.NUM_3, Input.Keys.NUM_4, Input.Keys.NUM_5};
            for (int k = 0; k < keys.length; k++) {
                if (Gdx.input.isKeyJustPressed(keys[k])) swapOut(k);
            }
        }

        int count = items().size();

        // Tab jumps between the item grid and the bottom menu
        if (Gdx.input.isKeyJustPressed(Input.Keys.TAB)) {
            onMenu = !onMenu || count == 0;
            return false;
        }

        if (!onMenu && count > 0) {
            int col = cursor % GRID_COLS;
            int row = cursor / GRID_COLS;
            int rows = (count + GRID_COLS - 1) / GRID_COLS;
            if (left) col = (col + GRID_COLS - 1) % GRID_COLS;
            if (right) col = (col + 1) % GRID_COLS;
            if (up && row > 0) row--;
            if (down) {
                if (row < rows - 1) row++;
                else { onMenu = true; selected = 0; }  // down from the bottom row goes to the menu
            }
            cursor = Math.min(row * GRID_COLS + col, count - 1);  // last row may not be full
            if (enter) tryBuy();
            return false;
        }

        onMenu = true;
        if (up) {
            if (selected == 0 && count > 0) onMenu = false;  // up from the first word goes back to the grid
            else if (selected > 0) selected--;
        }
        if (down) selected = (selected + 1) % menuItems.length;
        if (enter) return true;   // EXIT
        return false;
    }

    // returns true if LEAVE was clicked
    private boolean handleMouse() {
        mouse.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        viewport.unproject(mouse);
        int gridHover = gridUnderMouse(mouse.x, mouse.y);
        int menuHover = menuUnderMouse(mouse.x, mouse.y);
        int bagHoverNow = swapFor != null ? bagUnderMouse(mouse.x, mouse.y) : -1;   // bag slots count while choosing
        int hoverNow = gridHover != -1 ? gridHover : menuHover != -1 ? 1000 + menuHover : bagHoverNow != -1 ? 2000 + bagHoverNow : -1;
        if (hoverNow != -1 && hoverNow != lastHovered) SoundManager.playUi(SoundEffect.HOVER);
        lastHovered = hoverNow;

        // only move the cursor when the mouse really moved, so the keyboard still works
        boolean mouseMoved = Gdx.input.getX() != lastMouseX || Gdx.input.getY() != lastMouseY;
        lastMouseX = Gdx.input.getX();
        lastMouseY = Gdx.input.getY();
        if (mouseMoved && gridHover != -1) { cursor = gridHover; onMenu = false; }
        if (mouseMoved && menuHover != -1) { selected = menuHover; onMenu = true; }

        if (!Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) return false;

        if (swapFor != null) {
            if (bagHoverNow != -1) {
                swapOut(bagHoverNow);   // clicked the bag item to leave
                return false;
            }
            swapFor = null;   // clicked somewhere else: stop choosing (buying again asks again)
        }

        if (gridHover != -1) {
            cursor = gridHover;
            onMenu = false;
            tryBuy();
        } else if (menuHover != -1) {
            selected = menuHover;
            onMenu = true;
            return true;   // EXIT
        }
        return false;
    }

    // ---- drawing (call after the game frame, so the game shows dimmed behind it) ----

    public void draw() {
        if (!open) return;

        viewport.apply();
        batch.setProjectionMatrix(camera.combined);
        shape.setProjectionMatrix(camera.combined);

        // darken the whole window (not just the 1280x720 area) over the game
        Gdx.gl.glViewport(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shape.setProjectionMatrix(new Matrix4().setToOrtho2D(0, 0, 1, 1));
        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(0f, 0f, 0f, DARKEN);
        shape.rect(0, 0, 1, 1);
        shape.end();
        viewport.apply();

        batch.begin();

        // the book picture fills the screen, with the store's name in its title strip
        batch.draw(panel, 0, 0, SCREEN_W, SCREEN_H);
        String title = shop != null ? shop.title.toUpperCase() : "SARI-SARI STORE";
        titleFont.setColor(TITLE_COLOR);
        titleFont.draw(batch, title, 0, TITLE_TOP_Y, SCREEN_W, Align.center, false);

        drawLeftSide();
        drawGrid();
        drawInfo();
        drawMoneyRow();
        drawMenu();

        batch.end();
    }

    // EQUIPMENT page: the 5 bag slots (what you are carrying right now), the 2/5 counter and your money
    private void drawLeftSide() {
        // while choosing what to leave: the items you can leave blink reddish, the one under the mouse is
        // highlighted, the School ID is faded (it can't be left), and the slots get their numbers
        int bagHover = swapFor != null ? bagUnderMouse(mouse.x, mouse.y) : -1;
        float pulse = 0.6f + 0.4f * (float) Math.sin(stateTime * 6f);
        for (int i = 0; i < GameState.BAG_SIZE; i++) {
            boolean canLeave = swapFor != null && i < gameState.bag.size() && !gameState.bag.get(i).required;
            if (canLeave) batch.setColor(1f, pulse, pulse, 1f);
            batch.draw(i == bagHover && canLeave ? slotSelected : slot, bagX(i), BAG_Y, slotSize(), slotSize());
            batch.setColor(Color.WHITE);
            if (i < gameState.bag.size()) {
                if (swapFor != null && gameState.bag.get(i).required) batch.setColor(1f, 1f, 1f, 0.4f);
                drawIcon(icon(gameState.bag.get(i).iconPath), bagX(i), BAG_Y);
                batch.setColor(Color.WHITE);
            }
            if (swapFor != null) {
                smallFont.setColor(PAGE_TEXT);
                smallFont.draw(batch, String.valueOf(i + 1), bagX(i) + 6f, BAG_Y + slotSize() - 6f);
                smallFont.setColor(Color.WHITE);
            }
        }

        // "BAG 2/5" under the slots (the money is at the bottom of the ITEMS page)
        float rowLeft = BAG_X, rowRight = bagX(GameState.BAG_SIZE - 1) + slotSize();
        descFont.setColor(PAGE_TEXT);
        descFont.draw(batch, "BAG " + gameState.bag.size() + "/" + GameState.BAG_SIZE, rowLeft, COUNTER_Y,
            rowRight - rowLeft, Align.center, false);
    }

    // the money row at the bottom of the ITEMS page:
    // a thin line, "MONEY" on the left, the coin and the amount on the right (Pixel Operator)
    private void drawMoneyRow() {
        float left = INFO_X, right = MONEY_RIGHT;
        float mid = MONEY_ROW_Y;
        batch.setColor(MONEY_LINE);
        batch.draw(pixel, left, mid + MONEY_LINE_ABOVE, right - left, 2f);   // the thin line above the row
        batch.setColor(Color.WHITE);

        // not enough money: 0..1, strongest right after the try, fading out
        float dtNo = Gdx.graphics.getDeltaTime();
        if (noMoneyTimer > 0f) noMoneyTimer = Math.max(0f, noMoneyTimer - dtNo);
        float k = noMoneyTimer / NO_MONEY_TIME;
        float age = NO_MONEY_TIME - noMoneyTimer;
        float shake = k > 0f ? NO_MONEY_SHAKE * k * (float) Math.sin(age * 45f) : 0f;
        float noPulse = 1f + 0.25f * k * Math.abs((float) Math.sin(age * 9f));
        if (k > 0f) {   // a soft red flash behind the row
            batch.setColor(MONEY_SPENT.r, MONEY_SPENT.g, MONEY_SPENT.b, 0.25f * k);
            batch.draw(pixel, left, mid - 18f, right - left, 36f);
            batch.setColor(Color.WHITE);
        }

        nameFont.setColor(k > 0f ? new Color(PAGE_TEXT).lerp(MONEY_SPENT, k) : PAGE_TEXT);
        nameFont.draw(batch, "MONEY", left + shake * 0.5f, mid + nameFont.getCapHeight() / 2f);
        nameFont.setColor(PAGE_TEXT);

        // money went down (bought something): the number counts down, pops and flashes red, the coin bounces,
        // and "-12" floats up and fades
        float dt = Gdx.graphics.getDeltaTime();
        if (gameState.money < lastMoney) {
            spentAmount = lastMoney - gameState.money;
            countFrom = lastMoney;
            moneyAnim = MONEY_ANIM_TIME;
        }
        lastMoney = gameState.money;
        if (moneyAnim > 0f) moneyAnim = Math.max(0f, moneyAnim - dt);
        float t = moneyAnim / MONEY_ANIM_TIME;                   // 1 just after paying -> 0 when settled
        int shown = Math.round(gameState.money + (countFrom - gameState.money) * t * t);   // counts down quickly, then eases

        float pop = (1f + MONEY_POP * t) * noPulse;
        float oldX = nameFont.getData().scaleX, oldY = nameFont.getData().scaleY;
        nameFont.getData().setScale(oldX * pop, oldY * pop);
        String amount = String.valueOf(shown);
        layout.setText(nameFont, amount);
        float amountX = right - layout.width + shake;
        Color numberColor = new Color(PAGE_TEXT).lerp(MONEY_SPENT, Math.max(t, Math.min(1f, k * 1.5f)));
        nameFont.setColor(numberColor);
        nameFont.draw(batch, amount, amountX, mid + nameFont.getCapHeight() / 2f);
        nameFont.getData().setScale(oldX, oldY);
        nameFont.setColor(PAGE_TEXT);

        // coin: bounces up and down a few times, a little bigger at first
        float bounce = MONEY_BOUNCE * t * Math.abs((float) Math.sin((1f - t) * Math.PI * 3f));
        float size = MONEY_ICON * (1f + MONEY_POP * 0.6f * t) * noPulse;
        if (k > 0f) batch.setColor(1f, 1f - 0.6f * k, 1f - 0.6f * k, 1f);   // the coin goes red too
        batch.draw(coin, amountX - size - 10f, mid - size / 2f + bounce, size, size);
        batch.setColor(Color.WHITE);

        // "-12" rising above the amount and fading out
        if (moneyAnim > 0f) {
            nameFont.setColor(MONEY_SPENT.r, MONEY_SPENT.g, MONEY_SPENT.b, t);
            String minus = "-" + spentAmount;
            layout.setText(nameFont, minus);
            nameFont.draw(batch, minus, right - layout.width, mid + nameFont.getCapHeight() + 14f + (1f - t) * MONEY_RISE);
            nameFont.setColor(PAGE_TEXT);
        }
    }

    // ITEMS page: what the store sells, 4 across
    private void drawGrid() {
        List<ShopItem> list = items();
        for (int i = 0; i < list.size(); i++) {
            boolean isCursor = !onMenu && i == cursor;
            batch.draw(isCursor ? slotSelected : slot, gridX(i), gridY(i), slotSize(), slotSize());
            drawIcon(icon(list.get(i).iconPath), gridX(i), gridY(i));
        }
    }

    private void drawIcon(Texture icon, float x, float y) {
        if (icon == null) return;
        // any picture size fits: shrunk or grown to the size of a 32x32 icon at ICON_SCALE
        float box = 32f * ICON_SCALE;
        float scale = Math.min(box / icon.getWidth(), box / icon.getHeight());
        float w = icon.getWidth() * scale;
        float h = icon.getHeight() * scale;
        batch.draw(icon, x + (slotSize() - w) / 2f, y + (slotSize() - h) / 2f, w, h);
    }

    // name (with the price or "IN YOUR BAG" beside it) and description of the item under the cursor,
    // or of a bag item when the mouse is over it
    private void drawInfo() {
        float y = INFO_TOP_Y;

        if (items().isEmpty()) {
            descFont.setColor(PAGE_TEXT);
            descFont.draw(batch, "Nothing for sale yet.", INFO_X, y);
            return;
        }

        String name, description, side;
        Color sideColor;
        int bagHover = bagUnderMouse(mouse.x, mouse.y);
        if (bagHover != -1) {
            Item packed = gameState.bag.get(bagHover);
            name = packed.name;
            description = packed.description;
            side = "IN YOUR BAG";
            sideColor = PAGE_TEXT;
        } else {
            if (onMenu) return;
            ShopItem item = items().get(cursor);
            name = item.name;
            description = item.description;
            side = "P" + item.price;   // "P" for pesos
            sideColor = orange;
        }

        String upper = name.toUpperCase();
        nameFont.setColor(PAGE_TEXT);
        nameFont.draw(batch, upper, INFO_X, y);   // Pixel Operator Bold, bigger
        layout.setText(nameFont, upper);
        descFont.setColor(sideColor);
        descFont.draw(batch, side, INFO_X + layout.width + 16f, y - 4f);
        y -= nameFont.getCapHeight() + 18f;

        layout.setText(descFont, description, PAGE_TEXT, INFO_W, Align.left, true);   // Pixel Operator
        descFont.draw(batch, layout, INFO_X, y);
    }

    // {x, y, width, height} of the menu button (only EXIT, upper right)
    private float[] buttonRect(int i) {
        return new float[]{EXIT_X, EXIT_Y, EXIT_SIZE, EXIT_SIZE};   // 0 = EXIT, the only button
    }

    // the EXIT button (red X), darker while the mouse is on it
    // is drawn darker. Messages above the book.
    private void drawMenu() {
        int hover = menuUnderMouse(mouse.x, mouse.y);
        float exitShade = hover == 0 ? BUTTON_DARK : 1f;
        batch.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        shape.setProjectionMatrix(camera.combined);
        shape.begin(ShapeRenderer.ShapeType.Filled);
        // EXIT: red square with a white X
        shape.setColor(BUTTON_EDGE);
        shape.rect(EXIT_X, EXIT_Y, EXIT_SIZE, EXIT_SIZE);
        shape.setColor(EXIT_FILL.r * exitShade, EXIT_FILL.g * exitShade, EXIT_FILL.b * exitShade, 1f);
        shape.rect(EXIT_X + 3f, EXIT_Y + 3f, EXIT_SIZE - 6f, EXIT_SIZE - 6f);
        float pad = EXIT_SIZE * 0.28f;
        shape.setColor(exitShade, exitShade, exitShade, 1f);
        shape.rectLine(EXIT_X + pad, EXIT_Y + pad, EXIT_X + EXIT_SIZE - pad, EXIT_Y + EXIT_SIZE - pad, 4f);
        shape.rectLine(EXIT_X + pad, EXIT_Y + EXIT_SIZE - pad, EXIT_X + EXIT_SIZE - pad, EXIT_Y + pad, 4f);
        shape.end();

        batch.begin();

        if (swapFor != null) {
            // the question replaces the message while choosing
            tipFont.setColor(orange);   // VL Gothic Regular, like the other tips
            String question = "Bag full! Leave which item for the " + swapFor.name + "?  [1]-[5]   [ESC] cancel";
            KeyText.draw(batch, tipFont, question, (SCREEN_W - KeyText.width(tipFont, question, 26f)) / 2f,
                MESSAGE_Y - tipFont.getCapHeight() / 2f, 26f);
            tipFont.setColor(Color.WHITE);
        } else if (messageTimer > 0) {
            tipFont.setColor(messageColor);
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
        batch.draw(t, 0, 0, SCREEN_W, SCREEN_H, u, -v + up, u + across, -v);
    }

    public void dispose() {
        batch.dispose();
        shape.dispose();
        panel.dispose();
        arrow.dispose();
        slot.dispose();
        slotSelected.dispose();
        coin.dispose();
        pixel.dispose();
        rainTex.dispose();
        rainFarTex.dispose();
        for (Texture t : icons.values()) if (t != null) t.dispose();
        font.dispose();
        smallFont.dispose();
        nameFont.dispose();
        descFont.dispose();
        titleFont.dispose();
        tipFont.dispose();
    }
}
