package com.roadfury931158.app.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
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

/**
 * Pause screen — overlays the game with a semi-transparent panel.
 * Resume returns to the SAME game screen instance (via previousScreen).
 * Restart creates a NEW game screen via the provided restartAction runnable.
 * Main Menu navigates back to the main menu.
 */
public class PauseScreen implements Screen {

    private final MainGame game;
    private final Screen   previousScreen;
    private final Runnable restartAction;

    private OrthographicCamera camera;
    private Viewport viewport;
    private Stage stage;

    private static final String BG_PATH = "backgrounds/game/Day_1.png";

    // Panel geometry
    private static final float PANEL_W = 360f;
    private static final float PANEL_H = 380f;
    private static final float PANEL_X = (Constants.WORLD_WIDTH  - PANEL_W) / 2f;
    private static final float PANEL_Y = (Constants.WORLD_HEIGHT - PANEL_H) / 2f;

    // Button layout inside panel
    private static final float BTN_W   = 280f;
    private static final float BTN_H   = Constants.BTN_MAIN_H;
    private static final float BTN_X   = (Constants.WORLD_WIDTH - BTN_W) / 2f;

    private static final float BTN_RESUME_Y  = PANEL_Y + PANEL_H - 110f;
    private static final float BTN_RESTART_Y = BTN_RESUME_Y  - BTN_H - 18f;
    private static final float BTN_MENU_Y    = BTN_RESTART_Y - BTN_H - 18f;

    private final Rectangle rectResume  = new Rectangle(BTN_X, BTN_RESUME_Y,  BTN_W, BTN_H);
    private final Rectangle rectRestart = new Rectangle(BTN_X, BTN_RESTART_Y, BTN_W, BTN_H);
    private final Rectangle rectMenu    = new Rectangle(BTN_X, BTN_MENU_Y,    BTN_W, BTN_H);

    // Colors
    private static final Color COLOR_BG_OVERLAY   = new Color(0f, 0f, 0f, 0.6f);
    private static final Color COLOR_PANEL_BG      = new Color(0.13f, 0.13f, 0.13f, 0.95f);
    private static final Color COLOR_PANEL_BORDER  = new Color(0xF4 / 255f, 0x43 / 255f, 0x36 / 255f, 1f);
    private static final Color COLOR_TITLE         = new Color(0xF4 / 255f, 0x43 / 255f, 0x36 / 255f, 1f);

    private final GlyphLayout glayout = new GlyphLayout();

    /**
     * @param game           the main game instance
     * @param previousScreen the game screen to resume to (same instance)
     * @param restartAction  runnable that creates and sets a fresh game screen
     */
    public PauseScreen(MainGame game, Screen previousScreen, Runnable restartAction) {
        this.game           = game;
        this.previousScreen = previousScreen;
        this.restartAction  = restartAction;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);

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
                    doResume();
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
        if (rectResume.contains(wx, wy)) {
            playSfx("sounds/sfx/sfx_button_click.ogg");
            doResume();
        } else if (rectRestart.contains(wx, wy)) {
            playSfx("sounds/sfx/sfx_button_click.ogg");
            restartAction.run();
        } else if (rectMenu.contains(wx, wy)) {
            playSfx("sounds/sfx/sfx_button_back.ogg");
            game.setScreen(new MainMenuScreen(game));
        }
    }

    private void doResume() {
        game.setScreen(previousScreen); // calls previousScreen.show() which re-registers input
    }

    private void playSfx(String path) {
        if (game.sfxEnabled) game.manager.get(path, Sound.class).play(1.0f);
    }

    @Override
    public void show() {
        setupInput();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.13f, 0.13f, 0.13f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        viewport.apply();
        game.batch.setProjectionMatrix(camera.combined);
        game.shapeRenderer.setProjectionMatrix(camera.combined);

        // Background (blurred feel — just dark bg + game bg tinted)
        game.batch.begin();
        game.batch.setColor(0.5f, 0.5f, 0.5f, 1f);
        game.batch.draw(game.manager.get(BG_PATH, Texture.class),
                0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        game.batch.setColor(Color.WHITE);
        game.batch.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Full-screen dark overlay
        game.shapeRenderer.setColor(COLOR_BG_OVERLAY);
        game.shapeRenderer.rect(0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);

        // Panel body
        game.shapeRenderer.setColor(COLOR_PANEL_BG);
        game.shapeRenderer.rect(PANEL_X, PANEL_Y, PANEL_W, PANEL_H);

        // Panel border
        float bt = 3f; // border thickness
        game.shapeRenderer.setColor(COLOR_PANEL_BORDER);
        game.shapeRenderer.rect(PANEL_X, PANEL_Y + PANEL_H - bt, PANEL_W, bt);       // top
        game.shapeRenderer.rect(PANEL_X, PANEL_Y, PANEL_W, bt);                       // bottom
        game.shapeRenderer.rect(PANEL_X, PANEL_Y, bt, PANEL_H);                       // left
        game.shapeRenderer.rect(PANEL_X + PANEL_W - bt, PANEL_Y, bt, PANEL_H);       // right

        game.shapeRenderer.end();

        // "PAUSED" title
        game.batch.begin();
        game.fontTitle.setColor(COLOR_TITLE);
        glayout.setText(game.fontTitle, "PAUSED");
        game.fontTitle.draw(game.batch, "PAUSED",
                (Constants.WORLD_WIDTH - glayout.width) / 2f,
                PANEL_Y + PANEL_H - 30f);
        game.batch.end();

        // Buttons
        UiFactory.drawButton(game.shapeRenderer, game.batch, game.fontBody,
                "RESUME",    BTN_X, BTN_RESUME_Y,  BTN_W, BTN_H);
        UiFactory.drawButton(game.shapeRenderer, game.batch, game.fontBody,
                "RESTART",   BTN_X, BTN_RESTART_Y, BTN_W, BTN_H);
        UiFactory.drawButton(game.shapeRenderer, game.batch, game.fontBody,
                "MAIN MENU", BTN_X, BTN_MENU_Y,    BTN_W, BTN_H);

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
