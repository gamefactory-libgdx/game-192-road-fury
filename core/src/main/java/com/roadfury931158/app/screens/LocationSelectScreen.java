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
 * Lets the player choose Desert Highway, Jungle Road, or Arctic Freeway
 * before the race begins. Also provides access to the Garage.
 */
public class LocationSelectScreen implements Screen {

    private final MainGame game;
    private OrthographicCamera camera;
    private Viewport viewport;
    private Stage stage;

    private static final String BG_PATH = "backgrounds/game/Day_1.png";

    // Card layout — three location cards stacked vertically
    private static final float CARD_W = 360f;
    private static final float CARD_H = 120f;
    private static final float CARD_X = (Constants.WORLD_WIDTH - CARD_W) / 2f;

    private static final float CARD_DESERT_Y  = 590f;
    private static final float CARD_JUNGLE_Y  = 440f;
    private static final float CARD_ARCTIC_Y  = 290f;

    // Garage + Back buttons
    private static final float BTN_W = Constants.BTN_MAIN_W;
    private static final float BTN_H = Constants.BTN_MAIN_H;
    private static final float BTN_X = (Constants.WORLD_WIDTH - BTN_W) / 2f;

    private static final float BTN_GARAGE_Y = 190f;
    private static final float BTN_BACK_Y   = 110f;

    // Hit rectangles
    private final Rectangle rectDesert  = new Rectangle(CARD_X, CARD_DESERT_Y, CARD_W, CARD_H);
    private final Rectangle rectJungle  = new Rectangle(CARD_X, CARD_JUNGLE_Y, CARD_W, CARD_H);
    private final Rectangle rectArctic  = new Rectangle(CARD_X, CARD_ARCTIC_Y, CARD_W, CARD_H);
    private final Rectangle rectGarage  = new Rectangle(BTN_X, BTN_GARAGE_Y,  BTN_W, BTN_H);
    private final Rectangle rectBack    = new Rectangle(BTN_X, BTN_BACK_Y,    BTN_W, BTN_H);

    // Colors
    private static final Color COLOR_OVERLAY      = new Color(0.13f, 0.13f, 0.13f, 0.65f);
    private static final Color COLOR_CARD_BG      = new Color(0.13f, 0.13f, 0.13f, 0.82f);
    private static final Color COLOR_CARD_BORDER   = new Color(0xF4 / 255f, 0x43 / 255f, 0x36 / 255f, 1f);
    private static final Color COLOR_DESERT_ACCENT = new Color(0xFF / 255f, 0x98 / 255f, 0x00 / 255f, 1f);
    private static final Color COLOR_JUNGLE_ACCENT = new Color(0x18 / 255f, 0xBC / 255f, 0x9C / 255f, 1f);
    private static final Color COLOR_ARCTIC_ACCENT = Color.WHITE;

    private final GlyphLayout glayout = new GlyphLayout();

    public LocationSelectScreen(MainGame game) {
        this.game = game;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);

        if (!game.manager.isLoaded(BG_PATH)) {
            game.manager.load(BG_PATH, Texture.class);
            game.manager.finishLoading();
        }

        game.playMusic("sounds/music/music_menu.ogg");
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
        if (rectDesert.contains(wx, wy)) {
            playSfx("sounds/sfx/sfx_button_click.ogg");
            game.setScreen(new DesertGameScreen(game));
        } else if (rectJungle.contains(wx, wy)) {
            playSfx("sounds/sfx/sfx_button_click.ogg");
            game.setScreen(new JungleGameScreen(game));
        } else if (rectArctic.contains(wx, wy)) {
            playSfx("sounds/sfx/sfx_button_click.ogg");
            game.setScreen(new ArcticGameScreen(game));
        } else if (rectGarage.contains(wx, wy)) {
            playSfx("sounds/sfx/sfx_button_click.ogg");
            game.setScreen(new GarageScreen(game));
        } else if (rectBack.contains(wx, wy)) {
            playSfx("sounds/sfx/sfx_button_back.ogg");
            game.setScreen(new MainMenuScreen(game));
        }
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

        // Background
        game.batch.begin();
        game.batch.draw(game.manager.get(BG_PATH, Texture.class),
                0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        game.batch.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        // Dark overlay
        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        game.shapeRenderer.setColor(COLOR_OVERLAY);
        game.shapeRenderer.rect(0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);

        // Desert card
        drawCard(game.shapeRenderer, CARD_X, CARD_DESERT_Y, CARD_W, CARD_H, COLOR_CARD_BORDER);
        // Jungle card
        drawCard(game.shapeRenderer, CARD_X, CARD_JUNGLE_Y, CARD_W, CARD_H,
                new Color(0.1f, 0.7f, 0.6f, 1f));
        // Arctic card
        drawCard(game.shapeRenderer, CARD_X, CARD_ARCTIC_Y, CARD_W, CARD_H,
                new Color(0.3f, 0.5f, 0.8f, 1f));

        game.shapeRenderer.end();

        // Text labels
        game.batch.begin();

        // Header
        game.fontTitle.setColor(COLOR_CARD_BORDER);
        glayout.setText(game.fontTitle, "SELECT LOCATION");
        game.fontTitle.draw(game.batch, "SELECT LOCATION",
                (Constants.WORLD_WIDTH - glayout.width) / 2f,
                Constants.WORLD_HEIGHT - 55f);

        // Desert card text
        drawCardText("DESERT HIGHWAY", "Medium difficulty",
                COLOR_DESERT_ACCENT, CARD_DESERT_Y);

        // Jungle card text
        drawCardText("JUNGLE ROAD", "Hard difficulty",
                COLOR_JUNGLE_ACCENT, CARD_JUNGLE_Y);

        // Arctic card text
        drawCardText("ARCTIC FREEWAY", "Easy difficulty",
                COLOR_ARCTIC_ACCENT, CARD_ARCTIC_Y);

        game.batch.end();

        // Garage + Back buttons
        UiFactory.drawButton(game.shapeRenderer, game.batch, game.fontBody,
                "GARAGE", BTN_X, BTN_GARAGE_Y, BTN_W, BTN_H);
        UiFactory.drawButton(game.shapeRenderer, game.batch, game.fontBody,
                "MAIN MENU", BTN_X, BTN_BACK_Y, BTN_W, BTN_H);

        stage.act(delta);
        stage.draw();
    }

    private void drawCard(ShapeRenderer sr, float x, float y, float w, float h, Color border) {
        // Card body
        sr.setColor(COLOR_CARD_BG);
        sr.rect(x, y, w, h);
        // Border top
        sr.setColor(border);
        sr.rect(x, y + h - 3f, w, 3f);
        // Border left
        sr.rect(x, y, 3f, h);
        // Border right
        sr.rect(x + w - 3f, y, 3f, h);
        // Border bottom
        sr.rect(x, y, w, 3f);
    }

    private void drawCardText(String title, String subtitle, Color titleColor, float cardY) {
        game.fontBody.setColor(titleColor);
        glayout.setText(game.fontBody, title);
        game.fontBody.draw(game.batch, title,
                CARD_X + 20f,
                cardY + CARD_H - 22f);

        game.fontSmall.setColor(Color.WHITE);
        game.fontSmall.draw(game.batch, subtitle, CARD_X + 20f, cardY + 38f);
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
