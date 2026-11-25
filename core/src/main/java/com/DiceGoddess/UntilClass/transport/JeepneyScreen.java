package com.DiceGoddess.UntilClass.transport;

import com.DiceGoddess.UntilClass.DaySettings;
import com.DiceGoddess.UntilClass.GameState;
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
    // ---- look ----
    private static final float SCREEN_W = 1280f, SCREEN_H = 720f;
    private static final float PANEL_W = 760f, PANEL_H = 560f;
    private static final float ROW_H = 46f;
    private static final float BUTTON_W = 220f, BUTTON_H = 56f;
    private static final int MAX_ROWS = 7;
    // ----------------------------------------------

    private static final Color ORANGE = new Color(1f, 0.75f, 0.3f, 1f);
    private static final Color GREY = new Color(0.55f, 0.55f, 0.6f, 1f);
    private static final Color RED = new Color(1f, 0.4f, 0.35f, 1f);
    private static final Color GREEN = new Color(0.45f, 0.9f, 0.4f, 1f);

    private final GameState gameState;
    private final OrthographicCamera camera = new OrthographicCamera();
    private final FitViewport viewport = new FitViewport(SCREEN_W, SCREEN_H, camera);
    private final SpriteBatch batch = new SpriteBatch();
    private final ShapeRenderer shape = new ShapeRenderer();
    private final BitmapFont font, smallFont;
    private final GlyphLayout layout = new GlyphLayout();
    private final Vector3 mouse = new Vector3();
    private final Texture coin;

    private boolean open = false;
    private JeepneyStop here;
    private final ArrayList<JeepneyStop> choices = new ArrayList<>();   // other stops, closest first
    private int selected = -1;
    private DaySettings.Jeepneys service = DaySettings.Jeepneys.RUNNING;
    private int day = 1;
    private String message = "";
    private float messageTimer = 0f;

    // what the player chose (read after update returns RIDE)
    private JeepneyStop rideTo;
    private int rideFare;
    private float rideMinutes;

    public static final int NOTHING = 0, WALK = 1, RIDE = 2;

    public JeepneyScreen(GameState gameState) {
        this.gameState = gameState;
        font = makeFont(28, 2);
        smallFont = makeFont(22, 2);
        coin = new Texture("ui/money_icon.png");
        coin.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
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
        return wait + distance / JEEPNEY_SPEED;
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

    private float panelX() {
        return (SCREEN_W - PANEL_W) / 2f;
    }

    private float panelY() {
        return (SCREEN_H - PANEL_H) / 2f;
    }

    private float rowTop(int i) {
        return panelY() + PANEL_H - 120f - i * ROW_H;
    }

    private float walkX() {
        return panelX() + 40f;
    }

    private float rideX() {
        return panelX() + PANEL_W - 40f - BUTTON_W;
    }

    private float buttonY() {
        return panelY() + 30f;
    }

    private boolean inside(float x, float y, float left, float bottom, float w, float h) {
        return x >= left && x <= left + w && y >= bottom && y <= bottom + h;
    }

    // ---- input: returns NOTHING, WALK (closed) or RIDE (read getRideTo etc.) ----

    public int update(float delta) {
        if (!open) return NOTHING;
        if (messageTimer > 0f) messageTimer -= delta;

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) || Gdx.input.isKeyJustPressed(Input.Keys.E)) return close();

        if (Gdx.input.isKeyJustPressed(Input.Keys.S) || Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            selected = Math.min(choices.size() - 1, selected + 1);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.W) || Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
            selected = Math.max(0, selected - 1);
        }
        boolean ride = Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE);

        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            viewport.unproject(mouse.set(Gdx.input.getX(), Gdx.input.getY(), 0));
            for (int i = 0; i < choices.size(); i++) {
                if (inside(mouse.x, mouse.y, panelX() + 30f, rowTop(i) - ROW_H + 8f, PANEL_W - 60f, ROW_H)) selected = i;
            }
            if (inside(mouse.x, mouse.y, walkX(), buttonY(), BUTTON_W, BUTTON_H)) return close();
            if (inside(mouse.x, mouse.y, rideX(), buttonY(), BUTTON_W, BUTTON_H)) ride = true;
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
        shape.setColor(0f, 0f, 0f, 0.6f);
        shape.rect(0, 0, 1, 1);
        shape.end();
        viewport.apply();

        float px = panelX(), py = panelY();
        shape.setProjectionMatrix(camera.combined);
        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(0.07f, 0.08f, 0.14f, 0.96f);
        shape.rect(px, py, PANEL_W, PANEL_H);
        shape.setColor(1f, 0.85f, 0.3f, 1f);
        shape.rect(px, py + PANEL_H - 4f, PANEL_W, 4f);
        // selected row
        if (selected >= 0) {
            shape.setColor(1f, 0.85f, 0.3f, 0.22f);
            shape.rect(px + 30f, rowTop(selected) - ROW_H + 8f, PANEL_W - 60f, ROW_H);
        }
        // buttons
        boolean canRide = selected >= 0 && running();
        shape.setColor(0.25f, 0.25f, 0.3f, 1f);
        shape.rect(walkX(), buttonY(), BUTTON_W, BUTTON_H);
        shape.setColor(canRide ? new Color(0.2f, 0.55f, 0.25f, 1f) : new Color(0.18f, 0.18f, 0.2f, 1f));
        shape.rect(rideX(), buttonY(), BUTTON_W, BUTTON_H);
        shape.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        font.setColor(ORANGE);
        font.draw(batch, "JEEPNEY STOP", px, py + PANEL_H - 30f, PANEL_W, Align.center, false);
        smallFont.setColor(GREY);
        smallFont.draw(batch, "You are at: " + here.getName() + "     Money: " + gameState.money,
            px, py + PANEL_H - 72f, PANEL_W, Align.center, false);

        if (!running()) {
            font.setColor(RED);
            String why = service == DaySettings.Jeepneys.SUSPENDED ? "NO TRIPS - WEATHER ADVISORY"
                : !hasTrips(here) ? "This stop is flooded. No jeepneys stop here today. Walk to another stop."
                : "No jeepneys today. Drivers are avoiding the roads.";
            font.draw(batch, why, px + 40f, py + PANEL_H / 2f + 20f, PANEL_W - 80f, Align.center, true);
        } else {
            for (int i = 0; i < choices.size(); i++) {
                JeepneyStop s = choices.get(i);
                float d = here.distanceTo(s);
                int price = fare(d);
                float y = rowTop(i);
                boolean affordable = price <= gameState.money;
                if (!hasTrips(s)) {
                    // flooded: greyed out, no time or fare
                    font.setColor(i == selected ? ORANGE : GREY);
                    font.draw(batch, s.getName(), px + 50f, y);
                    smallFont.setColor(RED);
                    smallFont.draw(batch, "FLOODED - no trips", px + 470f, y - 4f);
                    continue;
                }
                font.setColor(i == selected ? ORANGE : Color.WHITE);
                font.draw(batch, s.getName(), px + 50f, y);
                smallFont.setColor(GREY);
                smallFont.draw(batch, "~" + Math.round(minutes(d)) + " min", px + 470f, y - 4f);
                float size = font.getCapHeight() * 1.5f;
                batch.draw(coin, px + PANEL_W - 140f, y - font.getCapHeight() / 2f - size / 2f, size, size);
                font.setColor(affordable ? GREEN : RED);
                font.draw(batch, String.valueOf(price), px + PANEL_W - 140f + size + 8f, y);
            }
            if (service == DaySettings.Jeepneys.DELAYED) {
                smallFont.setColor(ORANGE);
                smallFont.draw(batch, "Rain: jeepneys are slow to come today.", px, buttonY() + BUTTON_H + 36f, PANEL_W, Align.center, false);
            } else if (service == DaySettings.Jeepneys.REROUTED) {
                smallFont.setColor(ORANGE);
                smallFont.draw(batch, "Flooded roads: only some stops are open today.", px, buttonY() + BUTTON_H + 36f, PANEL_W, Align.center, false);
            }
        }

        // buttons: WALK left, RIDE right
        font.setColor(Color.WHITE);
        font.draw(batch, "WALK", walkX(), buttonY() + BUTTON_H / 2f + font.getCapHeight() / 2f, BUTTON_W, Align.center, false);
        font.setColor(canRide ? Color.WHITE : GREY);
        font.draw(batch, "RIDE", rideX(), buttonY() + BUTTON_H / 2f + font.getCapHeight() / 2f, BUTTON_W, Align.center, false);

        if (messageTimer > 0f) {
            smallFont.setColor(RED);
            smallFont.draw(batch, message, px, buttonY() + BUTTON_H + 10f + smallFont.getCapHeight(), PANEL_W, Align.center, false);
        }
        font.setColor(Color.WHITE);
        smallFont.setColor(Color.WHITE);
        batch.end();
    }

    public void dispose() {
        batch.dispose();
        shape.dispose();
        font.dispose();
        smallFont.dispose();
        coin.dispose();
    }
}
