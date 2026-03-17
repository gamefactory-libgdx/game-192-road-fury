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

public class GameOverScreen implements Screen {

    private final MainGame game;
    private OrthographicCamera camera;
    private Viewport viewport;
    private Stage stage;

    private static final String BG_PATH = "backgrounds/game/Day_1.png";

    private final int score;
    private final int coinsEarned;
    private final int highScore;

    private static final float BTN_W     = Constants.BTN_MAIN_W;
    private static final float BTN_H     = Constants.BTN_MAIN_H;
    private static final float BTN_X     = (Constants.WORLD_WIDTH - BTN_W) / 2f;
    private static final float BTN_RETRY_Y = 240f;
    private static final float BTN_MENU_Y  = 240f - Constants.BTN_MAIN_H - 20f;

    private final Rectangle rectRetry = new Rectangle(BTN_X, BTN_RETRY_Y, BTN_W, BTN_H);
    private final Rectangle rectMenu  = new Rectangle(BTN_X, BTN_MENU_Y,  BTN_W, BTN_H);

    // Colors
    private static final Color COLOR_OVERLAY = new Color(0.13f, 0.13f, 0.13f, 0.78f);
    private static final Color COLOR_ACCENT  = new Color(0xFF / 255f, 0x98 / 255f, 0x00 / 255f, 1f);
    private static final Color COLOR_PRIMARY = new Color(0xF4 / 255f, 0x43 / 255f, 0x36 / 255f, 1f);

    /**
     * @param game        the main game instance
     * @param score       score achieved in the run
     * @param coinsEarned coins collected during the run
     */
    public GameOverScreen(MainGame game, int score, int coinsEarned) {
        this.game        = game;
        this.score       = score;
        this.coinsEarned = coinsEarned;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);

        // Persist high score and leaderboard
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int savedHigh = prefs.getInteger(Constants.PREF_HIGH_SCORE, 0);
        if (score > savedHigh) {
            prefs.putInteger(Constants.PREF_HIGH_SCORE, score);
            prefs.flush();
        }
        highScore = Math.max(score, savedHigh);

        // Add to leaderboard
        LeaderboardScreen.addScore(score);

        // Accumulate coins
        int totalCoins = prefs.getInteger(Constants.PREF_COINS, 0) + coinsEarned;
        prefs.putInteger(Constants.PREF_COINS, totalCoins);
        prefs.flush();

        if (!game.manager.isLoaded(BG_PATH)) {
            game.manager.load(BG_PATH, Texture.class);
            game.manager.finishLoading();
        }

        game.playMusicOnce("sounds/music/music_game_over.ogg");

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
        if (rectRetry.contains(wx, wy)) {
            playSfx("sounds/sfx/sfx_button_click.ogg");
            game.setScreen(new GameScreen(game));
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

        // Dark overlay
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        game.shapeRenderer.setColor(COLOR_OVERLAY);
        game.shapeRenderer.rect(0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        game.shapeRenderer.end();

        game.batch.begin();

        // "GAME OVER" title
        game.fontTitle.setColor(COLOR_PRIMARY);
        GlyphLayout goLayout = new GlyphLayout(game.fontTitle, "GAME OVER");
        game.fontTitle.draw(game.batch, "GAME OVER",
                (Constants.WORLD_WIDTH - goLayout.width) / 2f,
                Constants.WORLD_HEIGHT - 100f);

        // Score
        game.fontBody.setColor(Color.WHITE);
        String scoreText = "SCORE: " + score;
        GlyphLayout scoreLayout = new GlyphLayout(game.fontBody, scoreText);
        game.fontBody.draw(game.batch, scoreText,
                (Constants.WORLD_WIDTH - scoreLayout.width) / 2f, 600f);

        // Best score
        game.fontBody.setColor(COLOR_ACCENT);
        String bestText = "BEST: " + highScore;
        GlyphLayout bestLayout = new GlyphLayout(game.fontBody, bestText);
        game.fontBody.draw(game.batch, bestText,
                (Constants.WORLD_WIDTH - bestLayout.width) / 2f, 550f);

        // Coins earned
        game.fontBody.setColor(COLOR_ACCENT);
        String coinsText = "COINS: +" + coinsEarned;
        GlyphLayout coinsLayout = new GlyphLayout(game.fontBody, coinsText);
        game.fontBody.draw(game.batch, coinsText,
                (Constants.WORLD_WIDTH - coinsLayout.width) / 2f, 500f);

        game.batch.end();

        // Buttons
        UiFactory.drawButton(game.shapeRenderer, game.batch, game.fontBody,
                "RETRY", BTN_X, BTN_RETRY_Y, BTN_W, BTN_H);
        UiFactory.drawButton(game.shapeRenderer, game.batch, game.fontBody,
                "MAIN MENU", BTN_X, BTN_MENU_Y, BTN_W, BTN_H);

        stage.act(delta);
        stage.draw();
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
