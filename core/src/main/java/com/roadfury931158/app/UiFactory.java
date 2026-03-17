package com.roadfury931158.app;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.Gdx;

/**
 * Factory for drawing styled rounded-rectangle buttons.
 * Primary: #F44336  Shadow: black 40% alpha  Text: #FFFFFF
 */
public class UiFactory {

    // Primary button color
    private static final Color COLOR_BTN   = new Color(0xF44336FF);
    private static final Color COLOR_SHADOW = new Color(0f, 0f, 0f, 0.4f);
    private static final Color COLOR_TEXT   = Color.WHITE;

    private static final GlyphLayout layout = new GlyphLayout();

    /**
     * Draws a rounded-rectangle button with a drop shadow.
     *
     * @param sr    ShapeRenderer — must be in FILLED mode and NOT begun (we begin/end internally)
     * @param batch SpriteBatch   — must NOT be begun when this is called (we begin/end internally)
     * @param font  BitmapFont for the label
     * @param label Button text
     * @param x     left edge (world units)
     * @param y     bottom edge (world units)
     * @param w     width (world units)
     * @param h     height (world units)
     */
    public static void drawButton(ShapeRenderer sr, SpriteBatch batch,
                                  BitmapFont font, String label,
                                  float x, float y, float w, float h) {
        float cr = h * 0.35f; // corner radius

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        sr.begin(ShapeRenderer.ShapeType.Filled);

        // --- Drop shadow (offset +3, -3) ---
        sr.setColor(COLOR_SHADOW);
        drawRoundedRect(sr, x + 3, y - 3, w, h, cr);

        // --- Button body ---
        sr.setColor(COLOR_BTN);
        drawRoundedRect(sr, x, y, w, h, cr);

        sr.end();

        // --- Label ---
        font.setColor(COLOR_TEXT);
        layout.setText(font, label);
        float tx = x + (w - layout.width)  / 2f;
        float ty = y + (h + layout.height) / 2f;
        batch.begin();
        font.draw(batch, label, tx, ty);
        batch.end();
    }

    /** Draws a filled rounded rectangle using ShapeRenderer (already begun). */
    private static void drawRoundedRect(ShapeRenderer sr,
                                        float x, float y, float w, float h, float cr) {
        // Centre rectangle
        sr.rect(x + cr, y, w - 2 * cr, h);
        // Left strip
        sr.rect(x, y + cr, cr, h - 2 * cr);
        // Right strip
        sr.rect(x + w - cr, y + cr, cr, h - 2 * cr);
        // Four corner circles
        sr.circle(x + cr,         y + cr,         cr, 20);
        sr.circle(x + w - cr,     y + cr,         cr, 20);
        sr.circle(x + cr,         y + h - cr,     cr, 20);
        sr.circle(x + w - cr,     y + h - cr,     cr, 20);
    }
}
