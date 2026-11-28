package com.DiceGoddess.UntilClass;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Text with keyboard keys in it: write the key in square brackets, e.g. "Press [F] to use it",
// "[SPACE] / [ENTER] / [CLICK] to continue", "Pick it with [1]-[4]".
//   - a key with its own picture uses it: ui/key_<name>.png (key_e, key_m, key_v, key_shift...),
//     [CLICK] uses ui/mouse_left_click.png and [WHEEL] uses ui/mouse_wheel.png
//   - any other key is drawn as a cream keycap with its name on it (so [F], [1], [ESC] work without art;
//     add ui/key_f.png etc. later and it is used instead)
public final class KeyText {

    private static final Color CAP_FILL = Color.valueOf("F3EBD3");
    private static final Color CAP_SHADE = Color.valueOf("CFC3A3");
    private static final Color CAP_EDGE = Color.valueOf("3A2F24");
    private static final Color CAP_LETTER = Color.valueOf("3A2F24");
    private static final float LETTER_SIZE = 0.45f;   // key letters are this part of the key height
    private static final float GAP = 0.25f;           // space around a key, as a part of the key height

    private static final Map<String, Texture> pictures = new HashMap<>();
    private static Texture capTexture;
    private static NinePatch cap;
    private static final GlyphLayout layout = new GlyphLayout();

    private KeyText() {
    }

    // one piece of the text: plain words, or a key
    private static final class Part {
        final String text;
        final boolean key;
        Part(String text, boolean key) {
            this.text = text;
            this.key = key;
        }
    }

    private static List<Part> split(String text) {
        List<Part> parts = new ArrayList<>();
        int i = 0;
        while (i < text.length()) {
            int open = text.indexOf('[', i);
            int close = open < 0 ? -1 : text.indexOf(']', open);
            if (open < 0 || close < 0) {
                parts.add(new Part(text.substring(i), false));
                break;
            }
            if (open > i) parts.add(new Part(text.substring(i, open), false));
            parts.add(new Part(text.substring(open + 1, close), true));
            i = close + 1;
        }
        return parts;
    }

    // width of the whole line on screen
    public static float width(BitmapFont font, String text, float keyHeight) {
        float w = 0f;
        for (Part p : split(text)) {
            if (p.key) {
                w += keyWidth(font, p.text, keyHeight) + keyHeight * GAP * 2f;
            } else {
                layout.setText(font, p.text);
                w += layout.width;
            }
        }
        return w;
    }

    // draws the line starting at x, with its middle at midY. Uses the font's current colour for the words
    // (and its see-through amount for the keys too). Returns the width drawn.
    public static float draw(SpriteBatch batch, BitmapFont font, String text, float x, float midY, float keyHeight) {
        Color textColor = new Color(font.getColor());
        float textY = midY + font.getCapHeight() / 2f;   // font.draw uses y as the top of the letters
        float cx = x;
        for (Part p : split(text)) {
            if (!p.key) {
                font.setColor(textColor);
                font.draw(batch, p.text, cx, textY);
                layout.setText(font, p.text);
                cx += layout.width;
                continue;
            }
            cx += keyHeight * GAP;
            float kw = keyWidth(font, p.text, keyHeight);
            float ky = midY - keyHeight / 2f;
            Color old = new Color(batch.getColor());
            batch.setColor(1f, 1f, 1f, textColor.a);
            Texture pic = picture(p.text);
            if (pic != null) {
                batch.draw(pic, cx, ky, kw, keyHeight);
            } else {
                capPatch().draw(batch, cx, ky, kw, keyHeight);
                drawCapLetters(batch, font, p.text, cx, ky, kw, keyHeight, textColor.a);
            }
            batch.setColor(old);
            cx += kw + keyHeight * GAP;
        }
        font.setColor(textColor);
        return cx - x;
    }

    private static float keyWidth(BitmapFont font, String key, float keyHeight) {
        Texture pic = picture(key);
        if (pic != null) return pic.getWidth() * (keyHeight / pic.getHeight());
        float letters = lettersWidth(font, key, keyHeight);
        return Math.max(keyHeight, letters + keyHeight * 0.6f);   // square for one letter, wider for SPACE etc.
    }

    private static float lettersWidth(BitmapFont font, String key, float keyHeight) {
        float oldX = font.getData().scaleX, oldY = font.getData().scaleY;
        float s = keyHeight * LETTER_SIZE / font.getCapHeight();
        font.getData().setScale(oldX * s, oldY * s);
        layout.setText(font, key);
        float w = layout.width;
        font.getData().setScale(oldX, oldY);
        return w;
    }

    private static void drawCapLetters(SpriteBatch batch, BitmapFont font, String key, float x, float y, float w, float h, float alpha) {
        float oldX = font.getData().scaleX, oldY = font.getData().scaleY;
        float s = h * LETTER_SIZE / font.getCapHeight();
        font.getData().setScale(oldX * s, oldY * s);
        layout.setText(font, key);
        font.setColor(CAP_LETTER.r, CAP_LETTER.g, CAP_LETTER.b, alpha);
        // a little above the middle, because the bottom of the cap is its darker side
        font.draw(batch, key, x + (w - layout.width) / 2f, y + h * 0.58f + font.getCapHeight() / 2f);
        font.getData().setScale(oldX, oldY);
    }

    // the key's own picture, or null
    private static Texture picture(String key) {
        if (!pictures.containsKey(key)) {
            String path = key.equals("CLICK") ? "ui/mouse_left_click.png"
                : key.equals("WHEEL") ? "ui/mouse_wheel.png"
                : "ui/key_" + key.toLowerCase() + ".png";
            Texture t = null;
            if (Gdx.files.internal(path).exists()) {
                t = new Texture(path);
                t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            }
            pictures.put(key, t);
        }
        return pictures.get(key);
    }

    // a blank 16x16 keycap (dark edge, cream top, darker bottom), stretched without stretching its edges
    private static NinePatch capPatch() {
        if (cap != null) return cap;
        Pixmap p = new Pixmap(16, 16, Pixmap.Format.RGBA8888);
        p.setColor(CAP_EDGE);
        p.fillRectangle(1, 0, 14, 16);
        p.fillRectangle(0, 1, 16, 14);
        p.setColor(CAP_SHADE);
        p.fillRectangle(1, 1, 14, 14);
        p.setColor(CAP_FILL);
        p.fillRectangle(2, 1, 12, 11);
        capTexture = new Texture(p);
        capTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        p.dispose();
        cap = new NinePatch(capTexture, 4, 4, 4, 5);
        return cap;
    }

    public static void dispose() {
        for (Texture t : pictures.values()) if (t != null) t.dispose();
        pictures.clear();
        if (capTexture != null) capTexture.dispose();
        capTexture = null;
        cap = null;
    }
}
