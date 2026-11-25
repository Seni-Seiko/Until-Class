package com.DiceGoddess.UntilClass;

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
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

// End of the day: arrival time, money spent, stamina left, the risk log and a message about how
// it went. SPACE, ENTER or a click continues.
public class ResultsScreen {

    // ---- change these to adjust the look ----
    private static final float SCREEN_W = 1280f, SCREEN_H = 720f;
    private static final float PANEL_W = 760f, PANEL_H = 560f;
    private static final float LABEL_X = 330f, VALUE_RIGHT = 950f;   // rows: label on the left, value on the right
    private static final float ROW_GAP = 46f;
    private static final int MAX_RISKS_SHOWN = 4;
    private static final float INPUT_DELAY = 0.6f;                   // ignore clicks for a moment so it isn't skipped by accident

    // the message at the bottom, depending on how the day went (edit the words here)
    private static final String MSG_PERFECT = "Great commute! On time and safe.";
    private static final String MSG_LATE_SAFE = "You were late, but you made safe choices. Leave a little earlier tomorrow.";
    private static final String MSG_ON_TIME_RISKY = "You made it on time... but was it worth the risk?";
    private static final String MSG_LATE_RISKY = "Late AND unsafe. Plan your route and stay off the road.";
    // -------------------------------------------

    private static final Color GREEN = new Color(0.45f, 0.9f, 0.4f, 1f);
    private static final Color RED = new Color(1f, 0.35f, 0.35f, 1f);
    private static final Color ORANGE = new Color(1f, 0.75f, 0.3f, 1f);

    private final GameState gameState;
    private final OrthographicCamera camera = new OrthographicCamera();
    private final FitViewport viewport = new FitViewport(SCREEN_W, SCREEN_H, camera);
    private final SpriteBatch batch = new SpriteBatch();
    private final ShapeRenderer shape = new ShapeRenderer();
    private final BitmapFont font, bigFont, smallFont;
    private final GlyphLayout layout = new GlyphLayout();
    private final Texture coin;
    private float timer = 0f;

    public ResultsScreen(GameState gameState) {
        this.gameState = gameState;
        font = makeFont(30, 2);
        bigFont = makeFont(46, 3);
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

    // call when the screen opens
    public void show() {
        timer = 0f;
    }

    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    // draws it; returns true when the player continues
    public boolean render(float delta) {
        timer += delta;
        draw();
        if (timer < INPUT_DELAY) return false;
        return Gdx.input.isKeyJustPressed(Input.Keys.SPACE)
            || Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
            || Gdx.input.justTouched();
    }

    // which message fits the day
    public String message() {
        boolean risky = !gameState.riskLog.isEmpty();
        if (gameState.arrivedLate) return risky ? MSG_LATE_RISKY : MSG_LATE_SAFE;
        return risky ? MSG_ON_TIME_RISKY : MSG_PERFECT;
    }

    private void draw() {
        viewport.apply();
        ScreenUtils.clear(0.03f, 0.03f, 0.06f, 1f);
        batch.setProjectionMatrix(camera.combined);
        shape.setProjectionMatrix(camera.combined);

        float px = (SCREEN_W - PANEL_W) / 2f, py = (SCREEN_H - PANEL_H) / 2f;
        float top = py + PANEL_H;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(0.08f, 0.08f, 0.16f, 0.95f);
        shape.rect(px, py, PANEL_W, PANEL_H);
        shape.setColor(Color.WHITE);
        float t = 3f;
        shape.rect(px, py, PANEL_W, t);
        shape.rect(px, top - t, PANEL_W, t);
        shape.rect(px, py, t, PANEL_H);
        shape.rect(px + PANEL_W - t, py, t, PANEL_H);
        // lines under the title and above the message
        shape.setColor(1f, 1f, 1f, 0.4f);
        shape.rect(px + 40f, top - 110f, PANEL_W - 80f, 2f);
        shape.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.begin();
        bigFont.setColor(ORANGE);
        bigFont.draw(batch, "DAY " + gameState.day + " COMPLETE", 0, top - 40f, SCREEN_W, Align.center, false);
        bigFont.setColor(Color.WHITE);

        float y = top - 140f;
        boolean late = gameState.arrivedLate;
        String arrived = gameState.arrivalTime.isEmpty() ? "-" : gameState.arrivalTime;
        row("Arrived", arrived + (late ? "  LATE" : "  ON TIME"), late ? RED : GREEN, y);
        y -= ROW_GAP;
        moneyRow(y);
        y -= ROW_GAP;
        row("Stamina left", gameState.staminaLeftPercent + "%", Color.WHITE, y);
        y -= ROW_GAP;
        row("Hit by cars", String.valueOf(gameState.carHits), gameState.carHits > 0 ? RED : GREEN, y);
        y -= ROW_GAP + 6f;

        // risk log: what went wrong, with the time
        if (gameState.riskLog.isEmpty()) {
            smallFont.setColor(GREEN);
            smallFont.draw(batch, "No risks taken today.", LABEL_X, y);
            y -= 30f;
        } else {
            smallFont.setColor(RED);
            smallFont.draw(batch, "RISK LOG", LABEL_X, y);
            y -= 30f;
            smallFont.setColor(Color.WHITE);
            int shown = Math.min(MAX_RISKS_SHOWN, gameState.riskLog.size());
            for (int i = 0; i < shown; i++) {
                smallFont.draw(batch, "- " + gameState.riskLog.get(i), LABEL_X + 16f, y);
                y -= 28f;
            }
            if (gameState.riskLog.size() > shown) {
                smallFont.draw(batch, "...and " + (gameState.riskLog.size() - shown) + " more", LABEL_X + 16f, y);
                y -= 28f;
            }
        }
        smallFont.setColor(Color.WHITE);

        // which items helped today (Go-Bag preparation pays off)
        if (!gameState.itemsHelped.isEmpty()) {
            y -= 6f;
            smallFont.setColor(GREEN);
            smallFont.draw(batch, "Items that helped: " + String.join(", ", gameState.itemsHelped), LABEL_X, y);
            smallFont.setColor(Color.WHITE);
        }

        // the message
        font.setColor(ORANGE);
        font.draw(batch, message(), px + 50f, py + 130f, PANEL_W - 100f, Align.center, true);
        font.setColor(Color.WHITE);

        // continue, blinking once it can be pressed
        if (timer >= INPUT_DELAY && (int) (timer * 2f) % 2 == 0) {
            String cont = "CONTINUE  [SPACE] / [CLICK]";
            KeyText.draw(batch, smallFont, cont, (SCREEN_W - KeyText.width(smallFont, cont, 28f)) / 2f, py + 45f - smallFont.getCapHeight() / 2f, 28f);
        }
        batch.end();
    }

    private void row(String label, String value, Color valueColor, float y) {
        font.setColor(Color.WHITE);
        font.draw(batch, label, LABEL_X, y);
        font.setColor(valueColor);
        layout.setText(font, value);
        font.draw(batch, value, VALUE_RIGHT - layout.width, y);
        font.setColor(Color.WHITE);
    }

    // "Money spent        (coin) 27"
    private void moneyRow(float y) {
        font.setColor(Color.WHITE);
        font.draw(batch, "Money spent", LABEL_X, y);
        String value = String.valueOf(gameState.moneySpentToday);
        layout.setText(font, value);
        float size = font.getCapHeight() * 1.6f;
        float textX = VALUE_RIGHT - layout.width;
        batch.draw(coin, textX - size - 8f, y - font.getCapHeight() / 2f - size / 2f, size, size);
        font.draw(batch, value, textX, y);
    }

    public void dispose() {
        batch.dispose();
        shape.dispose();
        font.dispose();
        bigFont.dispose();
        smallFont.dispose();
        coin.dispose();
    }
}
