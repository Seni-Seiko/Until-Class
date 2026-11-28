package com.DiceGoddess.UntilClass.transport;

import com.DiceGoddess.UntilClass.DaySettings;
import com.DiceGoddess.UntilClass.GameState;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.DiceGoddess.UntilClass.audio.SoundEffect;
import com.DiceGoddess.UntilClass.audio.SoundManager;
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

import java.util.ArrayList;
import java.util.List;

// The panel at a jeepney stop: every other stop, closest first. Closer = cheaper and quicker.
// Pick a stop (click, or W/S), then RIDE (right button, Enter) or WALK (left button, E or Esc).
public class JeepneyScreen {

    // ---- fares and ride times (change to balance it) ----
    private static final int BASE_FARE = 10;              // every ride costs at least this
    private static final float FARE_PER_1000 = 3f;        // + this much per 1000 game units of distance
    private static final float JEEPNEY_SPEED = 540f;      // game units per game minute (walking is 180: 3x faster)
    private static final float WAIT_MINUTES = 2f;         // waiting for the jeepney to come
    private static final float DELAYED_WAIT = 7f;         // waiting on a DELAYED day (rain)
    // ---- look (ui/panel_jeepney_stops.png fills the 1280x720 screen; y counts up from the bottom) ----
    private static final float SCREEN_W = 1280f, SCREEN_H = 720f;
    private static final float DARKEN = 0.7f;                         // black over the game behind the panel
    // left page (DESTINATION): the table under the STOP / ETA / FARE strip that is in the picture
    private static final float TABLE_X = 188f, TABLE_RIGHT = 608f;    // left and right ends of the strip
    private static final float TABLE_TOP = 496f;                      // bottom of the strip = top of the first row
    private static final float ROW_H = 42f;
    private static final int MAX_ROWS = 7;
    private static final float NAME_X = 200f, NAME_W = 196f;          // STOP column (long names get "...")
    private static final float ETA_MID = 434f;                        // middle of the ETA column
    private static final float FARE_X = 499f;                         // FARE column: coin, then the price
    private static final float ROW_ICON = 20f;                        // coin size in the rows
    // the money row at the bottom of the left page: thin line, "YOUR MONEY", coin + amount
    private static final float MONEY_ROW_Y = 150f;                    // middle of the row
    private static final float MONEY_LINE_ABOVE = 22f;
    private static final float MONEY_ICON = 24f;
    // right page (JEEPNEY STOP): "YOU ARE AT" + the stop name under the title, WALK and RIDE under the line
    private static final float PAGE_R_X = 664f, PAGE_R_W = 440f;      // the right page, for centring
    private static final float HERE_LABEL_Y = 530f;                   // top of "YOU ARE AT"
    private static final float HERE_NAME_Y = 506f;                    // top of the stop name (just above the diamond)
    private static final Color HERE_LABEL = Color.valueOf("8F8D80");  // "YOU ARE AT" in grey, like the line
    // EXIT (ui/exit_button.png) in the upper right of the book, same place as the shop's
    private static final float EXIT_X = 1098f, EXIT_Y = 611f, EXIT_SIZE = 36f;
    private static final float NOTE_Y = 278f;                         // top of the rain / flood note, above the line
    private static final float BUTTON_W = 176f, BUTTON_H = 76f;       // ui/walk_button.png and ride_button.png
    private static final float WALK_X = 696f, RIDE_X = 908f, BUTTON_Y = 150f;
    private static final float HOVER_DARK = 0.7f;                     // buttons get this dark under the mouse
    private static final float MESSAGE_Y = 698f;                      // "Not enough money." etc., above the book
    private static final int TEXT_SIZE = 24, BOLD_SIZE = 24, NOTE_SIZE = 16;
    // ----------------------------------------------

    private static final Color PAGE_TEXT = Color.valueOf("3D2A5A");   // dark purple, like the page headers
    private static final Color LINE = Color.valueOf("D8CFB2");        // thin lines between rows
    private static final Color PICKED_ROW = Color.valueOf("B85C52");  // the picked stop's row
    private static final Color CREAM = Color.valueOf("FFF8D9");       // text on the picked row
    private static final Color FARE_OK = Color.valueOf("3D7A3A");     // a fare you can pay
    private static final Color RED = Color.valueOf("C9483C");         // a fare you can't pay, flooded, messages
    private static final Color GREY = Color.valueOf("9A9384");        // flooded stops

    private final GameState gameState;
    private final OrthographicCamera camera = new OrthographicCamera();
    private final FitViewport viewport = new FitViewport(SCREEN_W, SCREEN_H, camera);
    private final SpriteBatch batch = new SpriteBatch();
    private final ShapeRenderer shape = new ShapeRenderer();
    private final BitmapFont font, boldFont, noteFont;   // Pixel Operator, no outline
    private final BitmapFont tipFont;                    // messages above the book (outlined, like the shop's)
    private final GlyphLayout layout = new GlyphLayout();
    private final Vector3 mouse = new Vector3();
    private final Texture panel, coin, walkButton, rideButton, exitButton, pixel;
    private int lastHovered = -1;   // row or button under the mouse last frame (for the hover sound)

    private boolean open = false;
    private JeepneyStop here;
    private final ArrayList<JeepneyStop> choices = new ArrayList<>();   // other stops, closest first
    private int selected = -1;
    private DaySettings.Jeepneys service = DaySettings.Jeepneys.RUNNING;
    private int day = 1;
    private String message = "";
    private float messageTimer = 0f;
    // "not enough money" animation on YOUR MONEY: shakes, goes red and pulses, then settles back
    private static final float NO_MONEY_TIME = 1f;      // seconds it lasts
    private static final float NO_MONEY_SHAKE = 6f;     // how far it shakes left/right (pixels)
    private float noMoneyTimer = 0f;

    // what the player chose (read after update returns RIDE)
    private JeepneyStop rideTo;
    private int rideFare;
    private float rideMinutes;

    public static final int NOTHING = 0, WALK = 1, RIDE = 2;

    public JeepneyScreen(GameState gameState) {
        this.gameState = gameState;
        font = makeFont("fonts/PixelOperator.ttf", TEXT_SIZE, 0);
        boldFont = makeFont("fonts/PixelOperator-Bold.ttf", BOLD_SIZE, 0);
        noteFont = makeFont("fonts/PixelOperator.ttf", NOTE_SIZE, 0);
        tipFont = makeFont("fonts/PixelOperator-Bold.ttf", BOLD_SIZE, 2);
        panel = loadTexture("ui/panel_jeepney_stops.png");
        coin = loadTexture("ui/money_icon.png");
        coin.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        walkButton = loadTexture("ui/walk_button.png");
        rideButton = loadTexture("ui/ride_button.png");
        exitButton = loadTexture("ui/exit_button.png");
        Pixmap white = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        white.setColor(Color.WHITE);
        white.fill();
        pixel = new Texture(white);   // 1x1 white, for lines and the picked row
        white.dispose();
    }

    private Texture loadTexture(String path) {
        Texture t = new Texture(path);
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return t;
    }

    // a Pixel Operator font (border 0 = no outline), coloured when drawn
    private BitmapFont makeFont(String path, int size, int border) {
        FreeTypeFontGenerator gen = new FreeTypeFontGenerator(Gdx.files.internal(path));
        FreeTypeFontGenerator.FreeTypeFontParameter p = new FreeTypeFontGenerator.FreeTypeFontParameter();
        p.size = size;
        p.color = Color.WHITE;
        if (border > 0) {
            p.borderWidth = border;
            p.borderColor = Color.BLACK;
        }
        p.minFilter = Texture.TextureFilter.Nearest;
        p.magFilter = Texture.TextureFilter.Nearest;
        BitmapFont f = gen.generateFont(p);
        gen.dispose();
        return f;
    }

    // ---- fares ----

    public static int fare(float distance) {
        return BASE_FARE + Math.round(distance / 1000f * FARE_PER_1000);
    }

    public float minutes(float distance) {
        return rideMinutes(distance, service);
    }

    // waiting + riding, in game minutes, for a ride this long on a day with this service
    public static float rideMinutes(float distance, DaySettings.Jeepneys service) {
        float wait = service == DaySettings.Jeepneys.DELAYED ? DELAYED_WAIT : WAIT_MINUTES;
        return (wait + distance / JEEPNEY_SPEED) * clockScale;   // follows the clock speed, so riding stays 3x walking
    }

    // these ride times were balanced for a clock running 1 game minute per real second. The game sets
    // this to (game minutes per real second), e.g. 0.5 when the clock runs half that fast.
    private static float clockScale = 1f;

    public static void setClockScale(float gameMinutesPerSecond) {
        clockScale = gameMinutesPerSecond;
    }

    private boolean running() {
        return (service == DaySettings.Jeepneys.RUNNING || service == DaySettings.Jeepneys.DELAYED
            || service == DaySettings.Jeepneys.REROUTED) && hasTrips(here);
    }

    // this stop has trips today (on flooded days only some stops do, see DaySettings)
    private boolean hasTrips(JeepneyStop s) {
        return s == null || DaySettings.isStopOpen(day, s.getId());
    }

    // ---- open / close ----

    // day: for which stops have trips today (DaySettings.isStopOpen)
    public void open(JeepneyStop here, List<JeepneyStop> allStops, DaySettings.Jeepneys service, int day) {
        this.here = here;
        this.service = service;
        this.day = day;
        choices.clear();
        for (JeepneyStop s : allStops) if (s != here) choices.add(s);
        choices.sort((a, b) -> Float.compare(here.distanceTo(a), here.distanceTo(b)));
        while (choices.size() > MAX_ROWS) choices.remove(choices.size() - 1);
        selected = -1;
        messageTimer = 0f;
        noMoneyTimer = 0f;
        open = true;
        viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
    }

    // highlight this stop in the list (Day 1 points at the stop near school); does nothing if it isn't listed
    public void preselect(JeepneyStop target) {
        int i = choices.indexOf(target);
        if (i >= 0) selected = i;
    }

    public boolean isOpen() {
        return open;
    }

    // close without choosing (new game, skipping a day)
    public void hide() {
        open = false;
    }

    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    public JeepneyStop getRideTo() {
        return rideTo;
    }

    public int getRideFare() {
        return rideFare;
    }

    public float getRideMinutes() {
        return rideMinutes;
    }

    // ---- where things are ----

    private float rowTop(int i) {
        return TABLE_TOP - i * ROW_H;
    }

    private boolean inside(float x, float y, float left, float bottom, float w, float h) {
        return x >= left && x <= left + w && y >= bottom && y <= bottom + h;
    }

    // the row under the mouse, or -1 (only when the list is showing)
    private int rowUnderMouse() {
        if (!running()) return -1;
        for (int i = 0; i < choices.size(); i++) {
            if (inside(mouse.x, mouse.y, TABLE_X, rowTop(i) - ROW_H, TABLE_RIGHT - TABLE_X, ROW_H)) return i;
        }
        return -1;
    }

    private boolean onWalk() {
        return inside(mouse.x, mouse.y, WALK_X, BUTTON_Y, BUTTON_W, BUTTON_H);
    }

    private boolean onRide() {
        return inside(mouse.x, mouse.y, RIDE_X, BUTTON_Y, BUTTON_W, BUTTON_H);
    }

    private boolean onExit() {
        return inside(mouse.x, mouse.y, EXIT_X, EXIT_Y, EXIT_SIZE, EXIT_SIZE);
    }

    // ---- input: returns NOTHING, WALK (closed) or RIDE (read getRideTo etc.) ----

    public int update(float delta) {
        if (!open) return NOTHING;
        if (messageTimer > 0f) messageTimer -= delta;
        if (noMoneyTimer > 0f) noMoneyTimer = Math.max(0f, noMoneyTimer - delta);

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) || Gdx.input.isKeyJustPressed(Input.Keys.E)) return close();

        if (Gdx.input.isKeyJustPressed(Input.Keys.S) || Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            selected = Math.min(choices.size() - 1, selected + 1);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.W) || Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
            selected = Math.max(0, selected - 1);
        }
        boolean ride = Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE);

        viewport.unproject(mouse.set(Gdx.input.getX(), Gdx.input.getY(), 0));
        int row = rowUnderMouse();
        int hover = row != -1 ? row : onWalk() ? 100 : onRide() ? 101 : onExit() ? 102 : -1;
        if (hover != -1 && hover != lastHovered) SoundManager.playUi(SoundEffect.HOVER);
        lastHovered = hover;

        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            if (row != -1) selected = row;
            if (onWalk() || onExit()) return close();
            if (onRide()) ride = true;
        }

        if (ride) return tryRide();
        return NOTHING;
    }

    private int close() {
        open = false;
        return WALK;
    }

    private int tryRide() {
        if (!running()) {
            showMessage(service == DaySettings.Jeepneys.SUSPENDED ? "No trips today: weather advisory."
                : !hasTrips(here) ? "This stop is flooded. Walk to another stop." : "No jeepney is coming...");
            return NOTHING;
        }
        if (selected < 0) {
            showMessage("Pick a stop first.");
            return NOTHING;
        }
        JeepneyStop to = choices.get(selected);
        if (!hasTrips(to)) {
            showMessage("That stop is flooded. No trips there today.");
            return NOTHING;
        }
        float distance = here.distanceTo(to);
        int price = fare(distance);
        if (!gameState.spend(price)) {
            showMessage("Not enough money.");
            SoundManager.playUi(SoundEffect.NO_FARE);   // no_money_for_jeep.ogg
            noMoneyTimer = NO_MONEY_TIME;               // the money row shakes and goes red
            return NOTHING;
        }
        rideTo = to;
        rideFare = price;
        rideMinutes = minutes(distance);
        open = false;
        return RIDE;
    }

    private void showMessage(String text) {
        message = text;
        messageTimer = 2f;
    }

    // ---- drawing (over the game) ----

    public void draw() {
        if (!open) return;
        viewport.apply();

        // darken the whole window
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
        batch.draw(panel, 0, 0, SCREEN_W, SCREEN_H);   // the book, with the titles, table strip and jeepney in it

        drawTable();
        drawMoneyRow();
        drawRightPage();

        // "Not enough money." and the like, above the book
        if (messageTimer > 0f) {
            tipFont.setColor(RED.r, RED.g, RED.b, Math.min(1f, messageTimer / 0.4f));
            tipFont.draw(batch, message, 0, MESSAGE_Y, SCREEN_W, Align.center, false);
            tipFont.setColor(Color.WHITE);
        }
        batch.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    // DESTINATION page: one row per stop (name, ETA, coin + fare), the picked one in red;
    // or why there are no trips, when there are none
    private void drawTable() {
        if (!running()) {
            String why = service == DaySettings.Jeepneys.SUSPENDED ? "NO TRIPS TODAY.\nWeather advisory: the jeepneys are not running."
                : !hasTrips(here) ? "THIS STOP IS FLOODED.\nNo jeepneys stop here today. Walk to another stop."
                : "NO JEEPNEYS TODAY.\nThe drivers are avoiding the roads.";
            boldFont.setColor(RED);
            boldFont.draw(batch, why, TABLE_X + 12f, TABLE_TOP - 24f, TABLE_RIGHT - TABLE_X - 24f, Align.left, true);
            boldFont.setColor(Color.WHITE);
            return;
        }

        for (int i = 0; i < choices.size(); i++) {
            JeepneyStop s = choices.get(i);
            float top = rowTop(i), bottom = top - ROW_H;
            float textY = bottom + ROW_H / 2f + font.getCapHeight() / 2f;   // text in the middle of the row
            boolean picked = i == selected;

            if (picked) {
                batch.setColor(PICKED_ROW);
                batch.draw(pixel, TABLE_X, bottom + 2f, TABLE_RIGHT - TABLE_X, ROW_H - 2f);
                // small cream triangle at the left end, pointing right
                batch.setColor(CREAM);
                float mid = bottom + ROW_H / 2f + 1f;
                for (int k = 0; k < 5; k++) batch.draw(pixel, TABLE_X + 2f + k * 2f, mid - (10f - k * 2f) / 2f, 2f, 10f - k * 2f);
            } else if (i == lastHovered) {
                batch.setColor(PICKED_ROW.r, PICKED_ROW.g, PICKED_ROW.b, 0.15f);   // faint under the mouse
                batch.draw(pixel, TABLE_X, bottom + 2f, TABLE_RIGHT - TABLE_X, ROW_H - 2f);
            }
            batch.setColor(LINE);
            batch.draw(pixel, TABLE_X, bottom, TABLE_RIGHT - TABLE_X, 2f);   // line under the row
            batch.setColor(Color.WHITE);

            boolean open = hasTrips(s);
            boldFont.setColor(picked ? CREAM : open ? PAGE_TEXT : GREY);
            String name = s.getName().toUpperCase();
            boldFont.draw(batch, name, NAME_X + 8f, textY, 0, name.length(), NAME_W - 8f, Align.left, false, "...");

            if (!open) {
                // flooded: no time or fare
                font.setColor(picked ? CREAM : RED);
                font.draw(batch, "FLOODED", ETA_MID - 40f, textY, TABLE_RIGHT - ETA_MID + 28f, Align.center, false);
                continue;
            }
            float d = here.distanceTo(s);
            int price = fare(d);
            font.setColor(picked ? CREAM : PAGE_TEXT);
            font.draw(batch, Math.round(minutes(d)) + " MIN", ETA_MID - 50f, textY, 100f, Align.center, false);
            batch.draw(coin, FARE_X, bottom + (ROW_H - ROW_ICON) / 2f, ROW_ICON, ROW_ICON);
            boldFont.setColor(picked ? CREAM : price <= gameState.money ? FARE_OK : RED);
            boldFont.draw(batch, String.valueOf(price), FARE_X + ROW_ICON + 8f, textY);
        }
        font.setColor(Color.WHITE);
        boldFont.setColor(Color.WHITE);
    }

    // bottom of the DESTINATION page: a thin line, "YOUR MONEY" on the left, coin and amount on the right
    private void drawMoneyRow() {
        batch.setColor(LINE);
        batch.draw(pixel, TABLE_X, MONEY_ROW_Y + MONEY_LINE_ABOVE, TABLE_RIGHT - TABLE_X, 2f);
        batch.setColor(Color.WHITE);
        float textY = MONEY_ROW_Y + boldFont.getCapHeight() / 2f;

        // not enough money: 0..1, strongest right after the RIDE click, fading out
        float k = noMoneyTimer / NO_MONEY_TIME;
        float age = NO_MONEY_TIME - noMoneyTimer;
        float shake = k > 0f ? NO_MONEY_SHAKE * k * (float) Math.sin(age * 45f) : 0f;
        float pulse = 1f + 0.25f * k * Math.abs((float) Math.sin(age * 9f));   // pops a bit bigger
        if (k > 0f) {   // a soft red flash behind the row
            batch.setColor(RED.r, RED.g, RED.b, 0.25f * k);
            batch.draw(pixel, TABLE_X, MONEY_ROW_Y - 18f, TABLE_RIGHT - TABLE_X, 36f);
            batch.setColor(Color.WHITE);
        }

        boldFont.setColor(k > 0f ? new Color(PAGE_TEXT).lerp(RED, k) : PAGE_TEXT);
        boldFont.draw(batch, "YOUR MONEY", TABLE_X + 8f + shake * 0.5f, textY);

        String amount = String.valueOf(gameState.money);
        float oldX = boldFont.getData().scaleX, oldY = boldFont.getData().scaleY;
        boldFont.getData().setScale(oldX * pulse, oldY * pulse);
        layout.setText(boldFont, amount);
        float amountX = TABLE_RIGHT - 8f - layout.width + shake;
        boldFont.setColor(k > 0f ? new Color(PAGE_TEXT).lerp(RED, Math.min(1f, k * 1.5f)) : PAGE_TEXT);
        boldFont.draw(batch, amount, amountX, MONEY_ROW_Y + boldFont.getCapHeight() / 2f);
        boldFont.getData().setScale(oldX, oldY);

        float icon = MONEY_ICON * pulse;
        if (k > 0f) batch.setColor(1f, 1f - 0.6f * k, 1f - 0.6f * k, 1f);   // the coin goes red too
        batch.draw(coin, amountX - icon - 8f, MONEY_ROW_Y - icon / 2f, icon, icon);
        batch.setColor(Color.WHITE);
        boldFont.setColor(Color.WHITE);
    }

    // JEEPNEY STOP page: where you are, today's note, and the WALK / RIDE buttons
    private void drawRightPage() {
        boldFont.setColor(HERE_LABEL);
        boldFont.draw(batch, "YOU ARE AT", PAGE_R_X, HERE_LABEL_Y, PAGE_R_W, Align.center, false);
        boldFont.setColor(PAGE_TEXT);
        String name = here.getName().toUpperCase();
        boldFont.draw(batch, name, PAGE_R_X + 20f, HERE_NAME_Y, 0, name.length(), PAGE_R_W - 40f, Align.center, false, "...");
        boldFont.setColor(Color.WHITE);

        // rain or flood note, just above the line
        String note = !running() ? ""
            : service == DaySettings.Jeepneys.DELAYED ? "Rain: jeepneys are slow to come today."
            : service == DaySettings.Jeepneys.REROUTED ? "Flooded roads: only some stops are open today." : "";
        if (!note.isEmpty()) {
            noteFont.setColor(RED);
            noteFont.draw(batch, note, PAGE_R_X, NOTE_Y, PAGE_R_W, Align.center, false);
            noteFont.setColor(Color.WHITE);
        }

        // buttons: darker under the mouse; RIDE is faded until a stop is picked (or when there are no trips)
        boolean canRide = selected >= 0 && running();
        float walkShade = onWalk() ? HOVER_DARK : 1f;
        batch.setColor(walkShade, walkShade, walkShade, 1f);
        batch.draw(walkButton, WALK_X, BUTTON_Y, BUTTON_W, BUTTON_H);
        float rideShade = onRide() ? HOVER_DARK : 1f;
        batch.setColor(rideShade, rideShade, rideShade, canRide ? 1f : 0.45f);
        batch.draw(rideButton, RIDE_X, BUTTON_Y, BUTTON_W, BUTTON_H);
        float exitShade = onExit() ? HOVER_DARK : 1f;
        batch.setColor(exitShade, exitShade, exitShade, 1f);
        batch.draw(exitButton, EXIT_X, EXIT_Y, EXIT_SIZE, EXIT_SIZE);
        batch.setColor(Color.WHITE);
    }

    public void dispose() {
        batch.dispose();
        shape.dispose();
        font.dispose();
        boldFont.dispose();
        noteFont.dispose();
        tipFont.dispose();
        panel.dispose();
        coin.dispose();
        walkButton.dispose();
        rideButton.dispose();
        exitButton.dispose();
        pixel.dispose();
    }
}
