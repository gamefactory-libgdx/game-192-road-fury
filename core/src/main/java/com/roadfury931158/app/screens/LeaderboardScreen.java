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

public class LeaderboardScreen implements Screen {

    private final MainGame game;
    private OrthographicCamera camera;
    private Viewport viewport;
    private Stage stage;

    private static final String BG_PATH = "backgrounds/game/Day_1.png";

    private static final float BTN_W    = Constants.BTN_MAIN_W;
    private static final float BTN_H    = Constants.BTN_MAIN_H;
    private static final float BTN_X    = (Constants.WORLD_WIDTH - BTN_W) / 2f;
    private static final float BTN_MENU_Y = 60f;

    private final Rectangle rectMenu = new Rectangle(BTN_X, BTN_MENU_Y, BTN_W, BTN_H);

    private static final Color COLOR_OVERLAY = new Color(0.13f, 0.13f, 0.13f, 0.75f);
    private static final Color COLOR_ACCENT  = new Color(0xFF / 255f, 0x98 / 255f, 0x00 / 255f, 1f);
    private static final Color COLOR_PRIMARY = new Color(0xF4 / 255f, 0x43 / 255f, 0x36 / 255f, 1f);
    private static final Color COLOR_GOLD    = new Color(1f, 0.84f, 0f, 1f);

    private final int[] topScores = new int[Constants.LEADERBOARD_SIZE];

    public LeaderboardScreen(MainGame game) {
        this.game = game;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);

        loadScores();

        if (!game.manager.isLoaded(BG_PATH)) {
            game.manager.load(BG_PATH, Texture.class);
            game.manager.finishLoading();
        }

        game.playMusic("sounds/music/music_menu.ogg");

        setupInput();
    }

    private void loadScores() {
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            topScores[i] = prefs.getInteger(Constants.PREF_LB_SCORE + i, 0);
        }
    }

    /**
     * Inserts a new score into the top-10 leaderboard stored in SharedPreferences.
     * Call this from GameOverScreen after each run.
     */
    public static void addScore(int newScore) {
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int[] scores = new int[Constants.LEADERBOARD_SIZE];
        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            scores[i] = prefs.getInteger(Constants.PREF_LB_SCORE + i, 0);
        }

        // Insert and sort descending
        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            if (newScore > scores[i]) {
                // Shift lower scores down
                for (int j = Constants.LEADERBOARD_SIZE - 1; j > i; j--) {
                    scores[j] = scores[j - 1];
                }
                scores[i] = newScore;
                break;
            }
        }

        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            prefs.putInteger(Constants.PREF_LB_SCORE + i, scores[i]);
        }
        prefs.flush();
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
                if (rectMenu.contains(v.x, v.y)) {
                    playSfx("sounds/sfx/sfx_button_back.ogg");
                    game.setScreen(new MainMenuScreen(game));
                }
                return false;
            }
        }));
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

        // Title
        game.fontTitle.setColor(COLOR_PRIMARY);
        GlyphLayout titleGl = new GlyphLayout(game.fontTitle, "LEADERBOARD");
        game.fontTitle.draw(game.batch, "LEADERBOARD",
                (Constants.WORLD_WIDTH - titleGl.width) / 2f,
                Constants.WORLD_HEIGHT - 60f);

        // Score rows
        float rowStartY = Constants.WORLD_HEIGHT - 140f;
        float rowStep   = 56f;
        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            String rankLabel = "#" + (i + 1);
            String scoreLabel = topScores[i] > 0 ? String.valueOf(topScores[i]) : "---";
            String rowText = rankLabel + "   " + scoreLabel;

            // Gold color for top 3
            if (i == 0) game.fontBody.setColor(COLOR_GOLD);
            else if (i < 3) game.fontBody.setColor(COLOR_ACCENT);
            else game.fontBody.setColor(Color.WHITE);

            GlyphLayout rowGl = new GlyphLayout(game.fontBody, rowText);
            game.fontBody.draw(game.batch, rowText,
                    (Constants.WORLD_WIDTH - rowGl.width) / 2f,
                    rowStartY - i * rowStep);
        }

        game.batch.end();

        // Main Menu button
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
