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
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.utils.ScissorStack;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// End of the day, drawn on ui/panel_end_day.png (the book, 1280x720):
//   left page  = DAY N COMPLETE: arrived (green on time, red late), money spent, hit by cars,
//                and a message about how the day went
//   right page = RISK LOG (time, then what happened; scrolls with the mouse wheel when long),
//                ITEMS THAT HELPED (their icons in inventory slots), and CONTINUE
// CONTINUE (click), SPACE or ENTER goes on.
public class ResultsScreen {

    // ---- change these to adjust the look (y counts up from the bottom of the 1280x720 screen) ----
    private static final float SCREEN_W = 1280f, SCREEN_H = 720f;
    private static final float INPUT_DELAY = 0.6f;   // ignore input for a moment so it isn't skipped by accident

    // page titles ("DAY 3 COMPLETE", "RISK LOG") with pixel arrows on both sides, like the other books
    private static final float LEFT_PAGE_MID = 398f, RIGHT_PAGE_MID = 884f;   // centre of each page
    private static final float TITLE_MID_Y = 570f;                            // middle of the title line
    private static final float ARROW_PIXEL = 4f, ARROW_GAP = 12f;             // arrow blocks, gap to the words
    private static final int TITLE_FONT_SIZE = 48;

    // left page: the four rows (label left, value right) with a thin line under each
    private static final float LEFT_X = 200f, LEFT_RIGHT = 600f;
    private static final float FIRST_ROW_MID = 508f, ROW_GAP = 56f;
    private static final float ROW_ICON = 24f;                          // coin in the money row
    // the message box at the bottom of the left page
    private static final float MSG_X = 196f, MSG_Y = 148f, MSG_W = 408f, MSG_H = 104f;

    // right page
    private static final float RIGHT_X = 680f, RIGHT_W = 408f;
    // risk log box: rows of "time  reason", scrolls when there are too many
    private static final float RISK_TOP = 540f, RISK_BOTTOM = 424f;
    private static final float RISK_PAD = 12f;                          // inside the box
    private static final float TIME_W = 104f;                           // the time column
    private static final float RISK_ROW_GAP = 8f;                       // space between rows
    private static final float SCROLL_SPEED = 30f;                      // pixels per wheel step
    // ITEMS THAT HELPED: the purple strip, then the slots with names under them
    private static final float ITEMS_BAR_TOP = 412f, ITEMS_BAR_H = 34f;
    private static final float SLOT_TOP = 364f, SLOT_SIZE = 96f, SLOT_GAP = 16f;
    private static final float ITEM_ICON = 0.7f;                        // icon size, as a part of the slot
    private static final float ITEM_NAME_GAP = 16f;                     // from the slot's bottom to the name's middle
    // CONTINUE (ui/button_continue.png, 304x76), centred on the right page
    private static final float CONTINUE_W = 304f, CONTINUE_H = 76f, CONTINUE_Y = 138f;
    private static final float HOVER_DARK = 0.7f;

    private static final int FONT_SIZE = 24, SMALL_FONT_SIZE = 16;

    // the message, depending on how the day went (edit the words here)
    private static final String MSG_PERFECT = "Great commute! On time and safe.";
    private static final String MSG_LATE_SAFE = "You were late, but you made safe choices. Leave a little earlier tomorrow.";
    private static final String MSG_ON_TIME_RISKY = "You made it on time... but was it worth the risk?";
    private static final String MSG_LATE_RISKY = "Late AND unsafe. Plan your route and stay off the road.";
    // the summary after the last day: how it ended
    private static final String END_STAYED = "You stayed home and waited for news. That was the right call.";
    private static final String END_TURNED_BACK = "You checked the road and turned back. Smart and safe.";
    private static final String END_WENT = "You risked the storm... for a locked gate. Was it worth it?";
    private static final float SUMMARY_TIME_W = 140f;   // the time column is wider in the summary ("D3 6:56 AM")
    // -------------------------------------------

    private static final Color TITLE = Color.valueOf("3F2A57");         // same as the titles on the other books
    private static final Color TEXT = Color.valueOf("3D2A5A");          // dark purple text
    private static final Color LINE = Color.valueOf("D8CFB2");          // thin lines between rows
    private static final Color GREEN = Color.valueOf("3D7A3A");
    private static final Color ORANGE = Color.valueOf("C77A2A");
    private static final Color RED = Color.valueOf("C9483C");
    private static final Color BOX_FILL = Color.valueOf("EFE6C8");      // message and risk boxes
    private static final Color BOX_EDGE = Color.valueOf("9A9384");
    private static final Color BOX_DARK = Color.valueOf("2B2420");
    private static final Color BAR = Color.valueOf("3F2A57");           // ITEMS THAT HELPED strip
    private static final Color CREAM = Color.valueOf("FFF8D9");

    // the left-pointing title arrow, copied from the other books (# = a 4x4 block); the right one is mirrored
    private static final String[] ARROW = {".....#", "...###", "..####", "######", "..####", "...###", ".....#"};

    private final GameState gameState;
    private final OrthographicCamera camera = new OrthographicCamera();
    private final FitViewport viewport = new FitViewport(SCREEN_W, SCREEN_H, camera);
    private final SpriteBatch batch = new SpriteBatch();
    private final BitmapFont font, smallFont;   // PixelOperator-Bold
    private final BitmapFont textFont;          // PixelOperator (risk reasons)
    private final BitmapFont titleFont;         // PixelOperator-Bold, big (page titles)
    private final GlyphLayout layout = new GlyphLayout();
    private final Vector3 mouse = new Vector3();
    private final Texture panel, coin, slot, continueButton, pixel;
    private final Map<String, Texture> icons = new HashMap<>();   // icon path -> picture (null = missing)
    private float timer = 0f;
    private float scroll = 0f;            // how far the risk log is scrolled down
    private boolean wasOnContinue = false;

    public ResultsScreen(GameState gameState) {
        this.gameState = gameState;
        font = makeFont("fonts/PixelOperator-Bold.ttf", FONT_SIZE);
        smallFont = makeFont("fonts/PixelOperator-Bold.ttf", SMALL_FONT_SIZE);
        textFont = makeFont("fonts/PixelOperator.ttf", FONT_SIZE);
        titleFont = makeFont("fonts/PixelOperator-Bold.ttf", TITLE_FONT_SIZE);
        panel = loadTexture("ui/panel_end_day.png");
        coin = loadTexture("ui/money_icon.png");
        coin.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        slot = loadTexture("ui/bottom_inventory_not selected.png");
        continueButton = loadTexture("ui/button_continue.png");
        Pixmap white = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        white.setColor(Color.WHITE);
        white.fill();
        pixel = new Texture(white);   // 1x1 white, for lines, boxes and the title digit
        white.dispose();
    }

    private Texture loadTexture(String path) {
        Texture t = new Texture(path);
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return t;
    }

    // a Pixel Operator font, no outline, coloured when drawn
    private BitmapFont makeFont(String path, int size) {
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

    // an item's icon, loaded the first time; null if there is none
    private Texture icon(String itemName) {
        Item item = ItemCatalog.create(itemName);
        String path = item == null ? null : item.iconPath;
        if (path == null) return null;
        if (!icons.containsKey(path)) icons.put(path, Gdx.files.internal(path).exists() ? loadTexture(path) : null);
        return icons.get(path);
    }

    private boolean summary = false;   // true: the whole game (after the last day), not one day

    // the map where the day ended (usually the school), drawn behind the book; null = plain black
    private TextureRegion background;
    private static final float BACKGROUND_DIM = 0.55f;   // dark layer over it, so the book stands out

    public void setBackground(TextureRegion picture) {
        background = picture;
    }

    // call when the screen opens (one day's results)
    public void show() {
        summary = false;
        timer = 0f;
        scroll = 0f;
        wasOnContinue = false;
    }

    // after the last day: how it ended, and the totals of every day
    public void showSummary() {
        show();
        summary = true;
    }

    public boolean isSummary() {
        return summary;
    }

    private List<String> risks() {
        return summary ? gameState.allRisks : gameState.riskLog;
    }

    private float timeW() {
        return summary ? SUMMARY_TIME_W : TIME_W;
    }

    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    // draws it; wheel = this frame's mouse wheel movement (+ = down). Returns true when the player continues.
    public boolean render(float delta, float wheel) {
        timer += delta;
        viewport.unproject(mouse.set(Gdx.input.getX(), Gdx.input.getY(), 0));

        // scroll the risk log (only when it doesn't fit)
        float maxScroll = Math.max(0f, riskContentHeight() - riskViewHeight());
        scroll = Math.max(0f, Math.min(maxScroll, scroll + wheel * SCROLL_SPEED));

        boolean onContinue = onContinue();
        if (onContinue && !wasOnContinue) SoundManager.playUi(SoundEffect.HOVER);
        wasOnContinue = onContinue;

        draw();
        if (timer < INPUT_DELAY) return false;
        return Gdx.input.isKeyJustPressed(Input.Keys.SPACE)
            || Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
            || (onContinue && Gdx.input.isButtonJustPressed(Input.Buttons.LEFT));
    }

    // which message fits the day
    public String message() {
        if (summary) {
            switch (gameState.ending) {
                case TURNED_BACK: return END_TURNED_BACK;
                case WENT_TO_SCHOOL: return END_WENT;
                default: return END_STAYED;
            }
        }
        boolean risky = !gameState.riskLog.isEmpty();
        if (gameState.arrivedLate) return risky ? MSG_LATE_RISKY : MSG_LATE_SAFE;
        return risky ? MSG_ON_TIME_RISKY : MSG_PERFECT;
    }

    private float continueX() {
        return RIGHT_X + (RIGHT_W - CONTINUE_W) / 2f;
    }

    private boolean onContinue() {
        return mouse.x >= continueX() && mouse.x <= continueX() + CONTINUE_W
            && mouse.y >= CONTINUE_Y && mouse.y <= CONTINUE_Y + CONTINUE_H;
    }

    // ---- drawing ----

    private void draw() {
        ScreenUtils.clear(0f, 0f, 0f, 1f);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        if (background != null) {
            // the whole window (not just the 1280x720 area), then a dark layer over it
            int w = Gdx.graphics.getBackBufferWidth(), h = Gdx.graphics.getBackBufferHeight();
            Gdx.gl.glViewport(0, 0, w, h);
            batch.getProjectionMatrix().setToOrtho2D(0, 0, w, h);
            batch.begin();
            batch.draw(background, 0, 0, w, h);
            batch.setColor(0f, 0f, 0f, BACKGROUND_DIM);
            batch.draw(pixel, 0, 0, w, h);
            batch.setColor(Color.WHITE);
            batch.end();
        }
        viewport.apply();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        batch.draw(panel, 0, 0, SCREEN_W, SCREEN_H);
        drawTitle(summary ? "YOUR WEEK" : "DAY " + gameState.day + " COMPLETE", LEFT_PAGE_MID);
        drawTitle("RISK LOG", RIGHT_PAGE_MID);
        drawStats();
        drawMessage();
        drawRiskLog();
        drawItems();
        drawContinue();
        batch.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    private void rect(Color c, float x, float y, float w, float h) {
        batch.setColor(c);
        batch.draw(pixel, x, y, w, h);
        batch.setColor(Color.WHITE);
    }

    // a page title centred on centerX, with an arrow on each side: "◀ DAY 3 COMPLETE ▶"
    private void drawTitle(String text, float centerX) {
        layout.setText(titleFont, text);
        float textX = centerX - layout.width / 2f;
        titleFont.setColor(TITLE);
        titleFont.draw(batch, text, textX, TITLE_MID_Y + titleFont.getCapHeight() / 2f);
        titleFont.setColor(Color.WHITE);
        float arrowW = ARROW[0].length() * ARROW_PIXEL;
        drawArrow(textX - ARROW_GAP - arrowW, false);
        drawArrow(textX + layout.width + ARROW_GAP, true);
    }

    private void drawArrow(float x, boolean pointsRight) {
        int cols = ARROW[0].length();
        float top = TITLE_MID_Y + ARROW.length * ARROW_PIXEL / 2f;
        for (int r = 0; r < ARROW.length; r++) {
            for (int c = 0; c < cols; c++) {
                char ch = ARROW[r].charAt(pointsRight ? cols - 1 - c : c);
                if (ch == '#') rect(TITLE, x + c * ARROW_PIXEL, top - (r + 1) * ARROW_PIXEL, ARROW_PIXEL, ARROW_PIXEL);
            }
        }
    }

    // ARRIVED / MONEY SPENT / HIT BY CARS
    private void drawStats() {
        if (summary) {
            // every day together
            // of the days you made it to school, how many were before 7:30 (staying home / turning back on
            // Day 5 isn't a school day, so it doesn't count). Never reached school this run: "-"
            int days = gameState.daysAtSchool, onTime = gameState.daysOnTime;
            if (days == 0) {
                statRow(0, "ON TIME TO CLASS", "-", TEXT, false);
            } else {
                String value = onTime + " OF " + days + (days == 1 ? " DAY" : " DAYS");
                statRow(0, "ON TIME TO CLASS", value, onTime == days ? GREEN : onTime == 0 ? RED : ORANGE, false);
            }
            statRow(1, "MONEY SPENT", String.valueOf(gameState.totalSpent), TEXT, true);
            int risks = gameState.allRisks.size();
            statRow(2, "RISKS TAKEN", String.valueOf(risks), risks == 0 ? GREEN : RED, false);
            statRow(3, "HIT BY CARS", String.valueOf(gameState.totalCarHits), gameState.totalCarHits > 0 ? RED : GREEN, false);
            return;
        }
        String arrived = gameState.arrivalTime.isEmpty() ? "-" : gameState.arrivalTime;
        statRow(0, "ARRIVED", arrived, gameState.arrivedLate ? RED : GREEN, false);
        statRow(1, "MONEY SPENT", String.valueOf(gameState.moneySpentToday), TEXT, true);
        statRow(2, "HIT BY CARS", String.valueOf(gameState.carHits), gameState.carHits > 0 ? RED : GREEN, false);
    }

    private void statRow(int i, String label, String value, Color valueColor, boolean withCoin) {
        float mid = FIRST_ROW_MID - i * ROW_GAP;
        float textY = mid + font.getCapHeight() / 2f;
        font.setColor(TEXT);
        font.draw(batch, label, LEFT_X, textY);
        layout.setText(font, value);
        float valueX = LEFT_RIGHT - layout.width;
        font.setColor(valueColor);
        font.draw(batch, value, valueX, textY);
        if (withCoin) batch.draw(coin, valueX - ROW_ICON - 8f, mid - ROW_ICON / 2f, ROW_ICON, ROW_ICON);
        font.setColor(Color.WHITE);
        rect(LINE, LEFT_X, mid - ROW_GAP / 2f, LEFT_RIGHT - LEFT_X, 2f);   // line under the row
    }

    // a box with a grey edge, dark inner line and light fill
    private void box(float x, float y, float w, float h) {
        rect(BOX_EDGE, x, y, w, h);
        rect(BOX_DARK, x + 4f, y + 4f, w - 8f, h - 8f);
        rect(BOX_FILL, x + 6f, y + 6f, w - 12f, h - 12f);
    }

    private void drawMessage() {
        box(MSG_X, MSG_Y, MSG_W, MSG_H);
        String msg = message().toUpperCase();
        layout.setText(font, msg, TEXT, MSG_W - 40f, Align.center, true);
        font.draw(batch, layout, MSG_X + 20f, MSG_Y + MSG_H / 2f + layout.height / 2f);
        font.setColor(Color.WHITE);
    }

    // ---- risk log ----

    // "7:12 AM  Hit by a car" -> {"7:12 AM", "Hit by a car"}
    private static String[] splitRisk(String entry) {
        int at = entry.indexOf("  ");
        if (at < 0) return new String[]{"", entry};
        return new String[]{entry.substring(0, at).trim(), entry.substring(at).trim()};
    }

    private float reasonWidth() {
        return RIGHT_W - RISK_PAD * 2 - timeW() - 14f;   // 14 = the red stripe and the scrollbar
    }

    // heights of each row (the reason can wrap onto more lines)
    private List<Float> riskRowHeights() {
        List<Float> heights = new ArrayList<>();
        for (String entry : risks()) {
            layout.setText(textFont, splitRisk(entry)[1].toUpperCase(), TEXT, reasonWidth(), Align.left, true);
            heights.add(Math.max(layout.height, font.getCapHeight()) + RISK_ROW_GAP * 2);
        }
        return heights;
    }

    private float riskContentHeight() {
        float total = 0f;
        for (float h : riskRowHeights()) total += h;
        return total;
    }

    private float riskViewHeight() {
        return RISK_TOP - RISK_BOTTOM - 12f;   // inside the box's edges
    }

    private void drawRiskLog() {
        float boxH = RISK_TOP - RISK_BOTTOM;
        box(RIGHT_X, RISK_BOTTOM, RIGHT_W, boxH);
        if (risks().isEmpty()) {
            font.setColor(GREEN);
            font.draw(batch, summary ? "NO RISKS TAKEN ALL WEEK!" : "NO RISKS TAKEN TODAY.", RIGHT_X, RISK_BOTTOM + boxH / 2f + font.getCapHeight() / 2f,
                RIGHT_W, Align.center, false);
            font.setColor(Color.WHITE);
            return;
        }
        rect(RED, RIGHT_X + 6f, RISK_BOTTOM + 6f, 6f, boxH - 12f);   // red stripe on the left

        // only draw inside the box (rows scroll under its edges)
        float viewTop = RISK_TOP - 6f, viewBottom = RISK_BOTTOM + 6f;
        batch.flush();
        Rectangle clip = new Rectangle(), area = new Rectangle(RIGHT_X + 12f, viewBottom, RIGHT_W - 18f, viewTop - viewBottom);
        ScissorStack.calculateScissors(camera, viewport.getScreenX(), viewport.getScreenY(),
            viewport.getScreenWidth(), viewport.getScreenHeight(), batch.getTransformMatrix(), area, clip);
        boolean clipped = ScissorStack.pushScissors(clip);

        List<Float> heights = riskRowHeights();
        float top = viewTop + scroll;
        float timeX = RIGHT_X + 12f + RISK_PAD;
        for (int i = 0; i < risks().size(); i++) {
            float h = heights.get(i);
            if (top - h < viewTop && top > viewBottom) {   // on screen
                String[] parts = splitRisk(risks().get(i));
                float textTop = top - RISK_ROW_GAP;
                font.setColor(RED);
                font.draw(batch, parts[0], timeX, textTop);
                textFont.setColor(TEXT);
                textFont.draw(batch, parts[1].toUpperCase(), timeX + timeW(), textTop, reasonWidth(), Align.left, true);
                if (i < risks().size() - 1) rect(LINE, timeX, top - h, RIGHT_W - 12f - RISK_PAD * 2, 2f);
            }
            top -= h;
        }
        font.setColor(Color.WHITE);
        textFont.setColor(Color.WHITE);

        batch.flush();
        if (clipped) ScissorStack.popScissors();

        // scrollbar on the right when it doesn't all fit
        float content = riskContentHeight(), view = viewTop - viewBottom;
        if (content > view) {
            float barH = Math.max(16f, view * view / content);
            float barY = viewTop - barH - (view - barH) * (scroll / (content - view));
            rect(LINE, RIGHT_X + RIGHT_W - 12f, viewBottom, 4f, view);
            rect(BOX_EDGE, RIGHT_X + RIGHT_W - 12f, barY, 4f, barH);
        }
    }

    // ---- items that helped ----

    private void drawItems() {
        rect(BAR, RIGHT_X, ITEMS_BAR_TOP - ITEMS_BAR_H, RIGHT_W, ITEMS_BAR_H);
        font.setColor(CREAM);
        font.draw(batch, "ITEMS THAT HELPED", RIGHT_X + 12f, ITEMS_BAR_TOP - ITEMS_BAR_H / 2f + font.getCapHeight() / 2f);
        font.setColor(Color.WHITE);

        List<String> items = new ArrayList<>(summary ? gameState.allItemsHelped : gameState.itemsHelped);
        if (items.isEmpty()) {
            font.setColor(TEXT);
            font.draw(batch, summary ? "NONE" : "NONE TODAY", RIGHT_X, SLOT_TOP - SLOT_SIZE / 2f + font.getCapHeight() / 2f, RIGHT_W, Align.center, false);
            font.setColor(Color.WHITE);
            return;
        }
        // all in one row, centred; smaller slots (and names) when there are more than fit
        int n = items.size();
        float size = Math.min(SLOT_SIZE, (RIGHT_W - (n - 1) * SLOT_GAP) / n);
        BitmapFont nameFont = size < SLOT_SIZE || n > 3 ? smallFont : font;
        float rowW = n * size + (n - 1) * SLOT_GAP;
        float x = RIGHT_X + (RIGHT_W - rowW) / 2f;
        float y = SLOT_TOP - size;
        for (String name : items) {
            batch.draw(slot, x, y, size, size);
            Texture icon = icon(name);
            if (icon != null) {
                float box = size * ITEM_ICON;
                float scale = Math.min(box / icon.getWidth(), box / icon.getHeight());
                float w = icon.getWidth() * scale, h = icon.getHeight() * scale;
                batch.draw(icon, x + (size - w) / 2f, y + (size - h) / 2f, w, h);
            }
            nameFont.setColor(TEXT);
            nameFont.draw(batch, name.toUpperCase(), x - SLOT_GAP / 2f, y - ITEM_NAME_GAP + nameFont.getCapHeight() / 2f,
                size + SLOT_GAP, Align.center, false);
            nameFont.setColor(Color.WHITE);
            x += size + SLOT_GAP;
        }
    }

    // CONTINUE: darker under the mouse, faded for the first moment (while it can't be pressed yet)
    private void drawContinue() {
        float shade = onContinue() ? HOVER_DARK : 1f;
        batch.setColor(shade, shade, shade, timer < INPUT_DELAY ? 0.5f : 1f);
        batch.draw(continueButton, continueX(), CONTINUE_Y, CONTINUE_W, CONTINUE_H);
        batch.setColor(Color.WHITE);
    }

    public void dispose() {
        batch.dispose();
        font.dispose();
        smallFont.dispose();
        textFont.dispose();
        titleFont.dispose();
        panel.dispose();
        coin.dispose();
        slot.dispose();
        continueButton.dispose();
        pixel.dispose();
        for (Texture t : icons.values()) if (t != null) t.dispose();
    }
}
