package com.DiceGoddess.UntilClass.shop;

import com.DiceGoddess.UntilClass.GameState;
import com.DiceGoddess.UntilClass.Item;
import com.DiceGoddess.UntilClass.ItemCatalog;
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
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Sari-sari store window. Same look as "Pack Up Your Bag" (GoBagScreen), drawn over the game:
// left = your portrait and what is in your bag, right = what the store sells, bottom = BUY / LEAVE.
// BUY pays for the item under the cursor and puts it in the bag. E or Esc closes it.
public class ShopScreen {

    // ---- change these numbers to adjust the look (same as GoBagScreen) ----
    private static final float SCREEN_W = 1280f;
    private static final float SCREEN_H = 720f;
    private static final float DARKEN = 0.7f;        // black over the game behind the shop
    private static final float ARROW_SCALE = 3f;

    private static final float TITLE_Y = 615f;

    // left side
    private static final float PORTRAIT_X = 110f, PORTRAIT_TOP_Y = 570f, PORTRAIT_SCALE = 3f;
    private static final float BACKPACK_X = 290f, BACKPACK_Y = 410f, BACKPACK_SCALE = 4f;
    private static final float COUNTER_X = 440f, COUNTER_Y = 490f;
    private static final float MONEY_BELOW_COUNTER = 50f;          // "MONEY: P50" under the 2/4 counter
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

    private static final float MESSAGE_TIME = 2f;    // how long the red message stays

    private static final int FONT_SIZE = 36;
    private static final int SMALL_FONT_SIZE = 24;
    // --------------------------------------------------

    private final GameState gameState;
    private final OrthographicCamera camera;
    private final FitViewport viewport;
    private final SpriteBatch batch;
    private final ShapeRenderer shape;
    private final Texture panel, arrow, slot, slotSelected, backpack, portraitFemale, portraitMale;
    private final Texture rainTex, rainFarTex;
    private final Map<String, Texture> icons = new HashMap<>();  // icon path -> picture, loaded once
    private final BitmapFont font, smallFont;
    private float stateTime = 0f;

    private Shop shop;            // the open shop, or null when closed
    private boolean open = false;

    private final String[] menuItems = {"BUY", "LEAVE"};
    private boolean onMenu = false;   // false = cursor is on the item grid, true = on the bottom menu
    private int cursor = 0;           // which grid item the keyboard is on
    private int selected = 0;         // which menu word is selected
    private float messageTimer = 0f;  // > 0 while the message shows
    private String message = "";
    private boolean boughtThisVisit = false;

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

        panel = loadTexture("ui/gobag_panel.png");
        arrow = loadTexture("ui/arrow.png");
        slot = loadTexture("ui/slot.png");
        slotSelected = loadTexture("ui/slot_selected.png");
        backpack = loadTexture("ui/backpack.png");
        portraitFemale = loadTexture("ui/portrait_female.png");
        portraitMale = loadTexture("ui/portrait_male.png");

        rainTex = loadTexture("ui/rain.png");
        rainFarTex = loadTexture("ui/rain_far.png");
        rainTex.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat);
        rainFarTex.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat);

        font = makeFont(FONT_SIZE, 3);
        smallFont = makeFont(SMALL_FONT_SIZE, 2);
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
            layout.setText(font, menuItems[i]);
            float top = MENU_TOP_Y - i * MENU_SPACING;
            if (x >= MENU_X && x <= MENU_X + layout.width && y >= top - layout.height && y <= top) {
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

    // buys the item under the cursor: pays for it and puts it in the bag
    private void tryBuy() {
        if (items().isEmpty()) {
            showMessage("Nothing to buy here!");
            return;
        }
        ShopItem item = items().get(cursor);
        if (gameState.isBagFull()) {
            showMessage("Your bag is full!");
        } else if (!gameState.spend(item.price)) {
            showMessage("Not enough money!");
        } else {
            gameState.bag.add(ItemCatalog.create(item.name));
            boughtThisVisit = true;
            showMessage("Bought " + item.name + "!", green);
        }
    }

    // true if something was bought since the shop was opened (the game plays the "buy" pop-up line)
    public boolean boughtThisVisit() {
        return boughtThisVisit;
    }

    // call once per frame while open (the game is frozen behind it)
    public void update(float delta) {
        if (!open) return;
        stateTime += delta;
        messageTimer -= delta;

        // E or Esc leaves the store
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
        if (enter) {
            if (selected == 0) { tryBuy(); return false; }
            return true;
        }
        return false;
    }

    // returns true if LEAVE was clicked
    private boolean handleMouse() {
        mouse.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        viewport.unproject(mouse);
        int gridHover = gridUnderMouse(mouse.x, mouse.y);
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

        if (!Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) return false;

        if (gridHover != -1) {
            cursor = gridHover;
            onMenu = false;
            tryBuy();
        } else if (menuHover != -1) {
            selected = menuHover;
            onMenu = true;
            if (menuHover == 0) tryBuy();
            else return true;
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

        // panel in the middle, at the biggest whole-number scale that fits
        float s = Math.max(1, (int) Math.min(SCREEN_W / panel.getWidth(), SCREEN_H / panel.getHeight()));
        float panelW = panel.getWidth() * s;
        float panelH = panel.getHeight() * s;
        batch.draw(panel, (SCREEN_W - panelW) / 2f, (SCREEN_H - panelH) / 2f, panelW, panelH);

        String title = shop != null ? shop.title.toUpperCase() : "SARI-SARI STORE";
        font.draw(batch, title, 0, TITLE_Y, SCREEN_W, Align.center, false);

        drawLeftSide();
        drawGrid();
        drawInfo();
        drawMenu();
        drawRain();

        batch.end();
    }

    // portrait, backpack, counter and the 4 bag slots (what you are carrying right now)
    private void drawLeftSide() {
        Texture portrait = gameState.isFemale ? portraitFemale : portraitMale;
        float pw = portrait.getWidth() * PORTRAIT_SCALE;
        float ph = portrait.getHeight() * PORTRAIT_SCALE;
        batch.draw(portrait, PORTRAIT_X, PORTRAIT_TOP_Y - ph, pw, ph);

        batch.draw(backpack, BACKPACK_X, BACKPACK_Y,
            backpack.getWidth() * BACKPACK_SCALE, backpack.getHeight() * BACKPACK_SCALE);

        font.draw(batch, gameState.bag.size() + "/" + GameState.BAG_SIZE, COUNTER_X, COUNTER_Y);

        // money ("P" for pesos: the pixel font has no peso sign)
        smallFont.setColor(orange);
        smallFont.draw(batch, "MONEY: P" + gameState.money, COUNTER_X, COUNTER_Y - MONEY_BELOW_COUNTER);
        smallFont.setColor(Color.WHITE);

        for (int i = 0; i < GameState.BAG_SIZE; i++) {
            batch.draw(slot, bagX(i), BAG_Y, slotSize(), slotSize());
            if (i < gameState.bag.size()) {
                drawIcon(icon(gameState.bag.get(i).iconPath), bagX(i), BAG_Y);
            }
        }
    }

    // what the store sells, 4 across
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

    // name, description and price of the item under the cursor
    // (or the description of a bag item when the mouse is over it)
    private void drawInfo() {
        float y = INFO_TOP_Y;

        if (items().isEmpty()) {
            smallFont.draw(batch, "Nothing for sale yet.", INFO_X, y);
            return;
        }

        int bagHover = bagUnderMouse(mouse.x, mouse.y);
        if (bagHover != -1) {
            Item packed = gameState.bag.get(bagHover);
            font.draw(batch, packed.name.toUpperCase(), INFO_X, y);
            y -= font.getCapHeight() + 24f;
            layout.setText(smallFont, packed.description, Color.WHITE, INFO_W, Align.left, true);
            smallFont.draw(batch, layout, INFO_X, y);
            y -= layout.height + 16f;
            smallFont.draw(batch, "IN YOUR BAG", INFO_X, y);
            return;
        }

        if (onMenu) return;
        ShopItem item = items().get(cursor);

        font.draw(batch, item.name.toUpperCase(), INFO_X, y);
        y -= font.getCapHeight() + 24f;

        layout.setText(smallFont, item.description, Color.WHITE, INFO_W, Align.left, true);
        smallFont.draw(batch, layout, INFO_X, y);
        y -= layout.height + 16f;

        // "P" for pesos: the pixel font has no peso sign
        smallFont.setColor(orange);
        smallFont.draw(batch, "PRICE: P" + item.price, INFO_X, y);
        smallFont.setColor(Color.WHITE);
    }

    // BUY / LEAVE with the arrow, plus the red message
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
            smallFont.setColor(messageColor);
            smallFont.draw(batch, message, MESSAGE_X, MESSAGE_Y);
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
        batch.draw(t, 0, 0, SCREEN_W, SCREEN_H, u, -v + up, u + across, -v);
    }

    public void dispose() {
        batch.dispose();
        shape.dispose();
        panel.dispose();
        arrow.dispose();
        slot.dispose();
        slotSelected.dispose();
        backpack.dispose();
        portraitFemale.dispose();
        portraitMale.dispose();
        rainTex.dispose();
        rainFarTex.dispose();
        for (Texture t : icons.values()) if (t != null) t.dispose();
        font.dispose();
        smallFont.dispose();
    }
}
