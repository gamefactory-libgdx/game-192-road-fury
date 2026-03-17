package com.roadfury931158.app.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.roadfury931158.app.Constants;
import com.roadfury931158.app.MainGame;
import com.roadfury931158.app.UiFactory;

public class SettingsScreen implements Screen {

    private final MainGame game;
    private OrthographicCamera camera;
    private Viewport viewport;
    private Stage stage;

    private static final String BG_PATH = "backgrounds/game/Day_1.png";

    private static final float BTN_W      = Constants.BTN_MAIN_W;
    private static final float BTN_H      = Constants.BTN_MAIN_H;
    private static final float BTN_X      = (Constants.WORLD_WIDTH - BTN_W) / 2f;
    private static final float TOG_W      = 200f;
    private static final float TOG_H      = 52f;
    private static final float TOG_X      = (Constants.WORLD_WIDTH - TOG_W) / 2f;

    // Layout Y positions
    private static final float MUSIC_LABEL_Y = 560f;
    private static final float MUSIC_BTN_Y   = 500f;
    private static final float SFX_LABEL_Y   = 420f;
    private static final float SFX_BTN_Y     = 360f;
    private static final float MENU_BTN_Y    = 220f;

    private final Rectangle rectMusic = new Rectangle(TOG_X, MUSIC_BTN_Y, TOG_W, TOG_H);
    private final Rectangle rectSfx   = new Rectangle(TOG_X, SFX_BTN_Y,   TOG_W, TOG_H);
    private final Rectangle rectMenu  = new Rectangle(BTN_X, MENU_BTN_Y,  BTN_W, BTN_H);

    // Colors
    private static final Color COLOR_OVERLAY  = new Color(0.13f, 0.13f, 0.13f, 0.72f);
    private static final Color COLOR_ON       = new Color(0xF4 / 255f, 0x43 / 255f, 0x36 / 255f, 1f);
    private static final Color COLOR_OFF      = new Color(0.4f, 0.4f, 0.4f, 1f);
    private static final Color COLOR_ACCENT   = new Color(0xFF / 255f, 0x98 / 255f, 0x00 / 255f, 1f);

    private Preferences prefs;

    public SettingsScreen(MainGame game) {
        this.game = game;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);

        prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        game.musicEnabled = prefs.getBoolean(Constants.PREF_MUSIC, true);
        game.sfxEnabled   = prefs.getBoolean(Constants.PREF_SFX,   true);

        if (!game.manager.isLoaded(BG_PATH)) {
            game.manager.load(BG_PATH, Texture.class);
            game.manager.finishLoading();
        }

        setupInput();
    }

    private void setupInput() {
        Gdx.input.setInputProcessor(new InputMultiplexer(stage, new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK) {
                    game.setScreen(new MainMenuScreen(game));
                    return true;
                }
                return false;
            }

            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                Vector2 v = viewport.unproject(new Vector2(screenX, screenY));
                handleTouch(v.x, v.y);
                return false;
            }
        }));
    }

    private void handleTouch(float wx, float wy) {
        if (rectMusic.contains(wx, wy)) {
            game.musicEnabled = !game.musicEnabled;
            prefs.putBoolean(Constants.PREF_MUSIC, game.musicEnabled);
            prefs.flush();
            if (game.currentMusic != null) {
                if (game.musicEnabled) game.currentMusic.play();
                else                   game.currentMusic.pause();
            }
            playSfx("sounds/sfx/sfx_toggle.ogg");

        } else if (rectSfx.contains(wx, wy)) {
            game.sfxEnabled = !game.sfxEnabled;
            prefs.putBoolean(Constants.PREF_SFX, game.sfxEnabled);
            prefs.flush();
            playSfx("sounds/sfx/sfx_toggle.ogg");

        } else if (rectMenu.contains(wx, wy)) {
            playSfx("sounds/sfx/sfx_button_back.ogg");
            game.setScreen(new MainMenuScreen(game));
        }
    }

    private void playSfx(String path) {
        if (game.sfxEnabled)
            game.manager.get(path, Sound.class).play(1.0f);
    }

    @Override
    public void show() { setupInput(); }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.13f, 0.13f, 0.13f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        viewport.apply();
        game.batch.setProjectionMatrix(camera.combined);
        game.shapeRenderer.setProjectionMatrix(camera.combined);

        // Background
        Texture bg = game.manager.get(BG_PATH, Texture.class);
        game.batch.begin();
        game.batch.draw(bg, 0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        game.batch.end();

        // Overlay
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        game.shapeRenderer.setColor(COLOR_OVERLAY);
        game.shapeRenderer.rect(0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        game.shapeRenderer.end();

        // Title
        game.batch.begin();
        game.fontTitle.setColor(COLOR_ACCENT);
        GlyphLayout gl = new GlyphLayout(game.fontTitle, "SETTINGS");
        game.fontTitle.draw(game.batch, "SETTINGS",
                (Constants.WORLD_WIDTH - gl.width) / 2f, Constants.WORLD_HEIGHT - 70f);

        // Music label
        game.fontBody.setColor(Color.WHITE);
        GlyphLayout mlabel = new GlyphLayout(game.fontBody, "MUSIC");
        game.fontBody.draw(game.batch, "MUSIC",
                (Constants.WORLD_WIDTH - mlabel.width) / 2f, MUSIC_LABEL_Y);

        // SFX label
        GlyphLayout slabel = new GlyphLayout(game.fontBody, "SOUND FX");
        game.fontBody.draw(game.batch, "SOUND FX",
                (Constants.WORLD_WIDTH - slabel.width) / 2f, SFX_LABEL_Y);
        game.batch.end();

        // Music toggle button
        Color musicColor = game.musicEnabled ? COLOR_ON : COLOR_OFF;
        drawToggle(game.musicEnabled ? "ON" : "OFF",
                TOG_X, MUSIC_BTN_Y, TOG_W, TOG_H, musicColor);

        // SFX toggle button
        Color sfxColor = game.sfxEnabled ? COLOR_ON : COLOR_OFF;
        drawToggle(game.sfxEnabled ? "ON" : "OFF",
                TOG_X, SFX_BTN_Y, TOG_W, TOG_H, sfxColor);

        // Main menu button
        UiFactory.drawButton(game.shapeRenderer, game.batch, game.fontBody,
                "MAIN MENU", BTN_X, MENU_BTN_Y, BTN_W, BTN_H);

        stage.act(delta);
        stage.draw();
    }

    private void drawToggle(String label, float x, float y, float w, float h, Color color) {
        float cr = h * 0.35f;
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        game.shapeRenderer.setColor(new Color(0f, 0f, 0f, 0.4f));
        drawRoundedRect(x + 3, y - 3, w, h, cr);
        game.shapeRenderer.setColor(color);
        drawRoundedRect(x, y, w, h, cr);
        game.shapeRenderer.end();

        game.batch.begin();
        game.fontBody.setColor(Color.WHITE);
        GlyphLayout gl = new GlyphLayout(game.fontBody, label);
        game.fontBody.draw(game.batch, label,
                x + (w - gl.width) / 2f, y + (h + gl.height) / 2f);
        game.batch.end();
    }

    private void drawRoundedRect(float x, float y, float w, float h, float cr) {
        game.shapeRenderer.rect(x + cr, y, w - 2 * cr, h);
        game.shapeRenderer.rect(x, y + cr, cr, h - 2 * cr);
        game.shapeRenderer.rect(x + w - cr, y + cr, cr, h - 2 * cr);
        game.shapeRenderer.circle(x + cr,     y + cr,     cr, 20);
        game.shapeRenderer.circle(x + w - cr, y + cr,     cr, 20);
        game.shapeRenderer.circle(x + cr,     y + h - cr, cr, 20);
        game.shapeRenderer.circle(x + w - cr, y + h - cr, cr, 20);
    }

    @Override public void resize(int w, int h) { viewport.update(w, h, true); }
    @Override public void pause()  {}
    @Override public void resume() {}
    @Override public void hide()   {}

    @Override
    public void dispose() {
        stage.dispose();
    }
}
