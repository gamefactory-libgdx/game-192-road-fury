package com.roadfury931158.app.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.roadfury931158.app.Constants;
import com.roadfury931158.app.MainGame;
import com.roadfury931158.app.UiFactory;

public class MainMenuScreen implements Screen {

    private final MainGame game;
    private OrthographicCamera camera;
    private Viewport viewport;
    private Stage stage;

    // Background
    private static final String BG_PATH = "backgrounds/game/Day_1.png";

    // Button layout
    private static final float BTN_W   = Constants.BTN_MAIN_W;
    private static final float BTN_H   = Constants.BTN_MAIN_H;
    private static final float BTN_GAP = 20f;
    private static final float BTN_X   = (Constants.WORLD_WIDTH - BTN_W) / 2f;
    private static final float BTN_PLAY_Y  = 430f;
    private static final float BTN_SETTINGS_Y = BTN_PLAY_Y - BTN_H - BTN_GAP;
    private static final float BTN_LB_Y     = BTN_SETTINGS_Y - BTN_H - BTN_GAP;

    // Hit rects for button touch detection
    private final Rectangle rectPlay     = new Rectangle(BTN_X, BTN_PLAY_Y, BTN_W, BTN_H);
    private final Rectangle rectSettings = new Rectangle(BTN_X, BTN_SETTINGS_Y, BTN_W, BTN_H);
    private final Rectangle rectLb       = new Rectangle(BTN_X, BTN_LB_Y, BTN_W, BTN_H);

    private final GlyphLayout titleLayout = new GlyphLayout();

    // Colors
    private static final Color COLOR_BG_OVERLAY = new Color(0.13f, 0.13f, 0.13f, 0.65f);

    public MainMenuScreen(MainGame game) {
        this.game = game;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);

        Gdx.input.setInputProcessor(new InputMultiplexer(stage, new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK) {
                    Gdx.app.exit();
                    return true;
                }
                return false;
            }

            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                float wx = viewport.unproject(new com.badlogic.gdx.math.Vector2(screenX, screenY)).x;
                float wy = viewport.unproject(new com.badlogic.gdx.math.Vector2(screenX, screenY)).y;
                handleTouch(wx, wy);
                return false;
            }
        }));

        if (!game.manager.isLoaded(BG_PATH)) {
            game.manager.load(BG_PATH, Texture.class);
            game.manager.finishLoading();
        }

        game.playMusic("sounds/music/music_menu.ogg");

        titleLayout.setText(game.fontTitle, "ROAD FURY");
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(new InputMultiplexer(stage, new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK) { Gdx.app.exit(); return true; }
                return false;
            }
            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                com.badlogic.gdx.math.Vector2 v = viewport.unproject(
                        new com.badlogic.gdx.math.Vector2(screenX, screenY));
                handleTouch(v.x, v.y);
                return false;
            }
        }));
    }

    private void handleTouch(float wx, float wy) {
        if (rectPlay.contains(wx, wy)) {
            playSfx("sounds/sfx/sfx_button_click.ogg");
            game.setScreen(new GameScreen(game));
        } else if (rectSettings.contains(wx, wy)) {
            playSfx("sounds/sfx/sfx_button_click.ogg");
            game.setScreen(new SettingsScreen(game));
        } else if (rectLb.contains(wx, wy)) {
            playSfx("sounds/sfx/sfx_button_click.ogg");
            game.setScreen(new LeaderboardScreen(game));
        }
    }

    private void playSfx(String path) {
        if (game.sfxEnabled)
            game.manager.get(path, com.badlogic.gdx.audio.Sound.class).play(1.0f);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.13f, 0.13f, 0.13f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        viewport.apply();
        game.batch.setProjectionMatrix(camera.combined);

        // Draw background
        Texture bg = game.manager.get(BG_PATH, Texture.class);
        game.batch.begin();
        game.batch.draw(bg, 0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        game.batch.end();

        // Dark overlay
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        game.shapeRenderer.setProjectionMatrix(camera.combined);
        game.shapeRenderer.begin(com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType.Filled);
        game.shapeRenderer.setColor(COLOR_BG_OVERLAY);
        game.shapeRenderer.rect(0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        game.shapeRenderer.end();

        // Buttons
        UiFactory.drawButton(game.shapeRenderer, game.batch, game.fontBody,
                "PLAY",        BTN_X, BTN_PLAY_Y,     BTN_W, BTN_H);
        UiFactory.drawButton(game.shapeRenderer, game.batch, game.fontBody,
                "SETTINGS",    BTN_X, BTN_SETTINGS_Y,  BTN_W, BTN_H);
        UiFactory.drawButton(game.shapeRenderer, game.batch, game.fontBody,
                "LEADERBOARD", BTN_X, BTN_LB_Y,        BTN_W, BTN_H);

        // Title
        game.batch.begin();
        game.fontTitle.setColor(0xF4 / 255f, 0x43 / 255f, 0x36 / 255f, 1f);
        float tx = (Constants.WORLD_WIDTH - titleLayout.width) / 2f;
        game.fontTitle.draw(game.batch, "ROAD FURY", tx, Constants.WORLD_HEIGHT - 80f);
        game.fontTitle.setColor(Color.WHITE);
        game.batch.end();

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
