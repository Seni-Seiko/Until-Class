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
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

// The weather advisory, shown every morning after the morning cutscene.
// Shows ui/dayN_advisory.png (a TV, 3 frames) on black, with the advisory sound looping. A click anywhere goes on to the go-bag.
public class AdvisoryScreen {

    // ---- what each day says (index 0 is unused, so day 1 = index 1) ----
    private static final String[] STORM = {"", "Light Rain", "Heavy Rain", "Typhoon"};
    private static final String[] TEMP  = {"", "26C", "25C", "24C"};
    private static final String[][] ADVICE = {
        {},
        {"Some low roads may be wet.", "Stay alert."},
        {"Strong gusts. Floods in low areas.", "Avoid power lines."},
        {"Intense rain and wind.", "Head to the evacuation center."},
    };
    // which hazards are active: {flood, wire, debris}
    private static final boolean[][] HAZARDS = {
        {},
        {true, false, false},
        {true, true, true},
        {true, true, true},
    };

    // ---- change these numbers to adjust the look ----
    private static final float SCREEN_W = 1280f;
    private static final float SCREEN_H = 720f;
    private static final float WEATHER_FRAME_TIME = 0.15f;
    private static final float WARNING_FRAME_TIME = 0.12f;
    private static final int WARNING_FRAMES = 4;
    private static final float WARNING_SCALE = 2f;
    private static final float WEATHER_SCALE = 3f;
    private static final float DARKEN = 0.7f;        // black over the background (0 = none, 1 = black)
    private static final float DIM_ALPHA = 0.3f;     // how see-through inactive hazard icons are
    private static final int TV_FRAMES = 3;          // dayN_advisory.png is this many 1280x720 frames side by side
    private static final float TV_FRAME_TIME = 0.4f; // seconds per frame
    private static final float INPUT_DELAY = 0.3f;   // clicks are ignored this long after the screen comes up
    private static final float HINT_Y = 50f;         // "CLICK TO CONTINUE" (top of the text, from the bottom)

    // positions inside the panel picture, in its own pixels (0,0 = top-left of the picture)
    private static final float HEADER_LEFT = 104, HEADER_RIGHT = 219, HEADER_TOP = 18, HEADER_BOTTOM = 40;
    private static final float CARD_LEFT = 63, CARD_RIGHT = 146, CARD_TOP = 49, CARD_BOTTOM = 133;
    private static final float RIGHT_LEFT = 150, RIGHT_RIGHT = 287;  // the right half of the panel

    // positions on the screen (1280x720) for the right half
    private static final float HAZARD_LABEL_Y = 500f;
    private static final float HAZARD_ICON_GAP = 32f;

    // rain speeds in screen pixels per second
    private static final float RAIN_SCALE = 4f;
    private static final float RAIN_SPEED_DOWN = 600f, RAIN_SPEED_LEFT = 120f;
    private static final float FAR_SPEED_DOWN = 250f, FAR_SPEED_LEFT = 50f;

    private static final int BIG_FONT_SIZE = 48;
    private static final int HEADER_FONT_SIZE = 30; // smaller so it fits in the header strip
    private static final int FONT_SIZE = 36;
    private static final int SMALL_FONT_SIZE = 24;   // big enough that W does not look like U
    // --------------------------------------------------

    private OrthographicCamera camera;
    private FitViewport viewport;
    private SpriteBatch batch;
    private ShapeRenderer shape;
    private Texture bg, panel, card, warningTex, rainTex, rainFarTex;
    private Texture tvTex;                  // ui/dayN_advisory.png for the current day (null if none)
    private TextureRegion[] tvFrames;
    private Texture hazardTvTex;            // ui/dayN_hazards.png, shown after the advisory (null if none)
    private TextureRegion[] hazardTvFrames;
    private boolean onHazardPage = false;
    private Texture[] weatherTex = new Texture[4];       // index 1..3
    private TextureRegion[][] weatherFrames = new TextureRegion[4][];
    private TextureRegion[] warningFrames;
    private Texture[] hazardTex = new Texture[3];        // flood, wire, debris
    private BitmapFont bigFont, headerFont, font, smallFont;
    private float stateTime = 0f;
    private int day = 1;
    private GlyphLayout layout = new GlyphLayout();

    public AdvisoryScreen() {
        camera = new OrthographicCamera();
        viewport = new FitViewport(SCREEN_W, SCREEN_H, camera);
        batch = new SpriteBatch();
        shape = new ShapeRenderer();

        bg = loadTexture("ui/title_bg.png");
        panel = loadTexture("ui/advisory_panel.png");
        card = loadTexture("ui/day_card.png");

        // weather sheets: every frame is square, so frames = width / height
        for (int d = 1; d <= 3; d++) {
            weatherTex[d] = loadTexture("ui/weather_day" + d + ".png");
            weatherFrames[d] = splitSquareFrames(weatherTex[d]);
        }

        // warning sheet: 4 equal frames side by side
        warningTex = loadTexture("ui/icon_warning.png");
        int warnW = warningTex.getWidth() / WARNING_FRAMES;
        warningFrames = new TextureRegion[WARNING_FRAMES];
        for (int i = 0; i < WARNING_FRAMES; i++) {
            warningFrames[i] = new TextureRegion(warningTex, i * warnW, 0, warnW, warningTex.getHeight());
        }

        hazardTex[0] = loadTexture("ui/icon_flood.png");
        hazardTex[1] = loadTexture("ui/icon_wire.png");
        hazardTex[2] = loadTexture("ui/icon_debris.png");

        // rain tiles repeat forever, so we can scroll them
        rainTex = loadTexture("ui/rain.png");
        rainFarTex = loadTexture("ui/rain_far.png");
        rainTex.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat);
        rainFarTex.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat);

        bigFont = makeFont(BIG_FONT_SIZE, 3);
        headerFont = makeFont(HEADER_FONT_SIZE, 3);
        font = makeFont(FONT_SIZE, 3);
        smallFont = makeFont(SMALL_FONT_SIZE, 2);

    }

    private Texture loadTexture(String path) {
        Texture t = new Texture(path);
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return t;
    }

    private TextureRegion[] splitSquareFrames(Texture t) {
        int size = t.getHeight();
        int count = t.getWidth() / size;
        TextureRegion[] frames = new TextureRegion[count];
        for (int i = 0; i < count; i++) {
            frames[i] = new TextureRegion(t, i * size, 0, size, size);
        }
        return frames;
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

    // pick which day to show. Uses ui/dayN_advisory.png if it exists (3 frames of 1280x720 side by side),
    // otherwise the old panel (which only knows days 1 to 3)
    public void setDay(int newDay) {
        day = Math.max(1, Math.min(3, newDay));
        if (tvTex != null) tvTex.dispose();
        tvTex = null;
        tvFrames = null;
        String path = "ui/day" + newDay + "_advisory.png";
        if (Gdx.files.internal(path).exists()) {
            tvTex = loadTexture(path);
            tvFrames = splitTv(tvTex);
        }
        // second page: today's hazards (ui/dayN_hazards.png, same 3-frame TV layout), if there is a picture
        if (hazardTvTex != null) hazardTvTex.dispose();
        hazardTvTex = null;
        hazardTvFrames = null;
        String hazardPath = "ui/day" + newDay + "_hazards.png";
        if (Gdx.files.internal(hazardPath).exists()) {
            hazardTvTex = loadTexture(hazardPath);
            hazardTvFrames = splitTv(hazardTvTex);
        }
    }

    private TextureRegion[] splitTv(Texture t) {
        int frameW = t.getWidth() / TV_FRAMES;
        TextureRegion[] frames = new TextureRegion[TV_FRAMES];
        for (int i = 0; i < TV_FRAMES; i++) {
            frames[i] = new TextureRegion(t, i * frameW, 0, frameW, t.getHeight());
        }
        return frames;
    }

    // call when the screen comes up: starts from the advisory page and its first frame
    public void open() {
        stateTime = 0f;
        onHazardPage = false;
    }

    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    // the panel is drawn at a whole-number scale that fits the screen
    private float panelScale() {
        return Math.max(1, (int) Math.min(SCREEN_W / panel.getWidth(), SCREEN_H / panel.getHeight()));
    }

    // turn a pixel inside the panel picture into a screen position
    private float panelX(float px) {
        float s = panelScale();
        return (SCREEN_W - panel.getWidth() * s) / 2f + px * s;
    }

    private float panelY(float py) {
        float s = panelScale();
        float bottom = (SCREEN_H - panel.getHeight() * s) / 2f;
        return bottom + (panel.getHeight() - py) * s;  // picture y goes down, screen y goes up
    }

    // returns true when the player clicked (or pressed Space / Enter) to go on to the go-bag
    public boolean render(float delta) {
        stateTime += delta;

        // a click anywhere goes on (after a short moment, so the click that ended the cutscene doesn't count)
        boolean next = stateTime > INPUT_DELAY && (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)
            || Gdx.input.isKeyJustPressed(Input.Keys.SPACE) || Gdx.input.isKeyJustPressed(Input.Keys.ENTER));
        if (next && !onHazardPage && hazardTvFrames != null) {
            // advisory -> today's hazards page (then the next click goes on to the go-bag)
            onHazardPage = true;
            stateTime = 0f;
            next = false;
            SoundManager.playUi(SoundEffect.BUTTON_PRESS);
        }
        TextureRegion[] pageFrames = onHazardPage ? hazardTvFrames : tvFrames;

        ScreenUtils.clear(0f, 0f, 0f, 1f);
        viewport.apply();
        batch.setProjectionMatrix(camera.combined);
        shape.setProjectionMatrix(camera.combined);

        if (pageFrames == null) {
            // old panel only: rainy background picture with a dark see-through layer over it
            batch.begin();
            batch.draw(bg, 0, 0, SCREEN_W, SCREEN_H);
            batch.end();
            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
            shape.begin(ShapeRenderer.ShapeType.Filled);
            shape.setColor(0f, 0f, 0f, DARKEN);
            shape.rect(0, 0, SCREEN_W, SCREEN_H);
            shape.end();
        }

        batch.begin();

        if (pageFrames != null) {
            // ui/dayN_advisory.png (or dayN_hazards.png) on plain black: the TV picture, its frames one after another
            TextureRegion frame = pageFrames[(int) (stateTime / TV_FRAME_TIME) % pageFrames.length];
            batch.draw(frame, 0, 0, SCREEN_W, SCREEN_H);
        } else {
            // no picture for this day yet: the old panel
            float s = panelScale();
            float panelW = panel.getWidth() * s;
            float panelH = panel.getHeight() * s;
            batch.draw(panel, panelX(0), panelY(panel.getHeight()), panelW, panelH);
            batch.draw(card, panelX(0), panelY(card.getHeight()), card.getWidth() * s, card.getHeight() * s);
            drawHeader();
            drawDayCard();
            drawHazards();
            drawRain();
        }

        // "CLICK TO CONTINUE", gently blinking
        float blink = 0.55f + 0.45f * (float) Math.sin(stateTime * 4f);
        smallFont.setColor(1f, 1f, 1f, blink);
        String hint = "[CLICK] TO CONTINUE";
        KeyText.draw(batch, smallFont, hint, (SCREEN_W - KeyText.width(smallFont, hint, 30f)) / 2f, HINT_Y - smallFont.getCapHeight() / 2f, 30f);
        smallFont.setColor(Color.WHITE);

        batch.end();
        return next;
    }

    // header strip: blinking warning icon on the left, title in the middle
    private void drawHeader() {
        float left = panelX(HEADER_LEFT);
        float right = panelX(HEADER_RIGHT);
        float top = panelY(HEADER_TOP);
        float bottom = panelY(HEADER_BOTTOM);
        float midY = (top + bottom) / 2f;

        TextureRegion warn = warningFrames[(int) (stateTime / WARNING_FRAME_TIME) % WARNING_FRAMES];
        float warnW = warn.getRegionWidth() * WARNING_SCALE;
        float warnH = warn.getRegionHeight() * WARNING_SCALE;
        batch.draw(warn, left + 12f, midY - warnH / 2f, warnW, warnH);

        // text is centered in the space to the right of the icon
        float textLeft = left + 12f + warnW + 8f;
        headerFont.draw(batch, "WEATHER ADVISORY", textLeft, midY + headerFont.getCapHeight() / 2f,
            right - textLeft, Align.center, false);
    }

    // the day card: DAY number, weather picture, temperature, storm, advice
    private void drawDayCard() {
        float left = panelX(CARD_LEFT);
        float right = panelX(CARD_RIGHT);
        float width = right - left;
        float pad = 16f;
        float y = panelY(CARD_TOP) - pad;  // we move this down as we draw each thing

        bigFont.draw(batch, "DAY " + day, left, y, width, Align.center, false);
        y -= bigFont.getCapHeight() + 20f;

        // weather picture on the left, temperature and storm name beside it
        TextureRegion[] frames = weatherFrames[day];
        TextureRegion frame = frames[(int) (stateTime / WEATHER_FRAME_TIME) % frames.length];
        float iconSize = frame.getRegionWidth() * WEATHER_SCALE;
        float iconX = left + pad;
        batch.draw(frame, iconX, y - iconSize, iconSize, iconSize);

        float textX = iconX + iconSize + 12f;
        float iconMid = y - iconSize / 2f;
        font.draw(batch, TEMP[day], textX, iconMid + font.getCapHeight() + 6f);
        smallFont.draw(batch, STORM[day], textX, iconMid - 6f);
        y -= iconSize + 16f;

        // advice lines, wrapped so they stay inside the card
        smallFont.setColor(1f, 0.85f, 0.4f, 1f);
        for (String line : ADVICE[day]) {
            layout.setText(smallFont, line, smallFont.getColor(), width - pad * 2, Align.left, true);
            smallFont.draw(batch, layout, left + pad, y);
            y -= layout.height + 10f;
        }
        smallFont.setColor(Color.WHITE);
    }

    // "HAZARDS" and a row of icons; inactive ones are dimmed
    private void drawHazards() {
        float left = panelX(RIGHT_LEFT);
        float right = panelX(RIGHT_RIGHT);
        float midX = (left + right) / 2f;

        font.draw(batch, "HAZARDS", left, HAZARD_LABEL_Y, right - left, Align.center, false);

        float s = panelScale();
        float iconW = hazardTex[0].getWidth() * s;
        float iconH = hazardTex[0].getHeight() * s;
        float rowW = hazardTex.length * iconW + (hazardTex.length - 1) * HAZARD_ICON_GAP;
        float x = midX - rowW / 2f;
        float y = HAZARD_LABEL_Y - font.getCapHeight() - 30f - iconH;

        for (int i = 0; i < hazardTex.length; i++) {
            Texture t = hazardTex[i];
            batch.setColor(1f, 1f, 1f, HAZARDS[day][i] ? 1f : DIM_ALPHA);
            batch.draw(t, x, y, t.getWidth() * s, t.getHeight() * s);
            x += iconW + HAZARD_ICON_GAP;
        }
        batch.setColor(Color.WHITE);
    }

    // two layers of rain over everything; the far layer is bigger and slower
    private void drawRain() {
        drawRainLayer(rainFarTex, FAR_SPEED_DOWN, FAR_SPEED_LEFT);
        drawRainLayer(rainTex, RAIN_SPEED_DOWN, RAIN_SPEED_LEFT);
    }

    private void drawRainLayer(Texture t, float speedDown, float speedLeft) {
        // how many times the tile fits across and up the screen
        float tileW = t.getWidth() * RAIN_SCALE;
        float tileH = t.getHeight() * RAIN_SCALE;
        float across = SCREEN_W / tileW;
        float up = SCREEN_H / tileH;
        // move the texture coordinates over time (% 1 keeps the numbers small)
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
        card.dispose();
        warningTex.dispose();
        rainTex.dispose();
        rainFarTex.dispose();
        for (int d = 1; d <= 3; d++) weatherTex[d].dispose();
        for (Texture t : hazardTex) t.dispose();
        if (tvTex != null) tvTex.dispose();
        if (hazardTvTex != null) hazardTvTex.dispose();
        bigFont.dispose();
        headerFont.dispose();
        font.dispose();
        smallFont.dispose();
    }
}
