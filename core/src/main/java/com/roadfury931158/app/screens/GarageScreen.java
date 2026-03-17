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

/**
 * Garage screen — browse and purchase car skins using accumulated coins.
 * Five skins available; skin 0 is always free (default).
 */
public class GarageScreen implements Screen {

    private final MainGame game;
    private OrthographicCamera camera;
    private Viewport viewport;
    private Stage stage;

    private static final String BG_PATH = "backgrounds/game/Day_1.png";

    // Skin data (must stay aligned with BaseGameScreen.SKIN_TEX_PATHS ordering)
    private static final String[] SKIN_NAMES = {
            "Classic Yellow",
            "Midnight Blue",
            "Golden Lightning",
            "Emerald Racer",
            "Crimson Fury",
    };
    private static final int[] SKIN_PRICES = {
            Constants.SKIN_CLASSIC_PRICE,  // 0
            Constants.SKIN_MIDNIGHT_PRICE, // 500
            Constants.SKIN_GOLDEN_PRICE,   // 750
            Constants.SKIN_EMERALD_PRICE,  // 600
            Constants.SKIN_CRIMSON_PRICE,  // 800
    };
    private static final String[] SKIN_TEX_PATHS = BaseGameScreen.SKIN_TEX_PATHS;
    private static final int SKIN_COUNT = 5;

    // Layout — 5 cards at 102px height each, starting from top
    private static final float HEADER_H = 130f;
    private static final float CARD_W   = 420f;
    private static final float CARD_H   = 100f;
    private static final float CARD_X   = (Constants.WORLD_WIDTH - CARD_W) / 2f;
    private static final float CARD_GAP = 8f;
    private static final float CARDS_TOP_Y = Constants.WORLD_HEIGHT - HEADER_H - CARD_H;

    // Back button at the bottom
    private static final float BTN_W = Constants.BTN_MAIN_W;
    private static final float BTN_H = Constants.BTN_MAIN_H;
    private static final float BTN_X = (Constants.WORLD_WIDTH - BTN_W) / 2f;
    private static final float BTN_BACK_Y = 30f;

    // Hit rects for card action buttons (right side of each card)
    private static final float ACT_BTN_W = 110f;
    private static final float ACT_BTN_H = 40f;

    // Runtime state
    private int   coinsTotal;
    private int   selectedSkin;
    private final boolean[] owned = new boolean[SKIN_COUNT];

    // Per-card button rectangles
    private final Rectangle[] cardRects   = new Rectangle[SKIN_COUNT];
    private final Rectangle   rectBack    = new Rectangle(BTN_X, BTN_BACK_Y, BTN_W, BTN_H);

    // Colors
    private static final Color COLOR_OVERLAY    = new Color(0.13f, 0.13f, 0.13f, 0.7f);
    private static final Color COLOR_CARD_BG    = new Color(0.13f, 0.13f, 0.13f, 0.85f);
    private static final Color COLOR_PRIMARY    = new Color(0xF4 / 255f, 0x43 / 255f, 0x36 / 255f, 1f);
    private static final Color COLOR_OWNED      = new Color(0.1f, 0.74f, 0.61f, 1f);
    private static final Color COLOR_SELECTED   = new Color(0xFF / 255f, 0x98 / 255f, 0x00 / 255f, 1f);
    private static final Color COLOR_COIN       = new Color(0xFF / 255f, 0x98 / 255f, 0x00 / 255f, 1f);

    private final GlyphLayout glayout = new GlyphLayout();

    public GarageScreen(MainGame game) {
        this.game = game;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);

        // Load textures
        loadAssets();

        // Load prefs
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        coinsTotal   = prefs.getInteger(Constants.PREF_COINS, 0);
        selectedSkin = prefs.getInteger(Constants.PREF_SKIN, 0);

        // Skin 0 is always owned; others from prefs
        owned[0] = true;
        for (int i = 1; i < SKIN_COUNT; i++) {
            owned[i] = prefs.getBoolean(Constants.PREF_SKIN_OWNED + i, false);
        }

        // Build card hit rects
        for (int i = 0; i < SKIN_COUNT; i++) {
            float cy = CARDS_TOP_Y - i * (CARD_H + CARD_GAP);
            cardRects[i] = new Rectangle(
                    CARD_X + CARD_W - ACT_BTN_W - 10f,
                    cy + (CARD_H - ACT_BTN_H) / 2f,
                    ACT_BTN_W, ACT_BTN_H);
        }

        game.playMusic("sounds/music/music_menu.ogg");
        setupInput();
    }

    private void loadAssets() {
        if (!game.manager.isLoaded(BG_PATH)) {
            game.manager.load(BG_PATH, Texture.class);
        }
        for (String p : SKIN_TEX_PATHS) {
            if (!game.manager.isLoaded(p)) game.manager.load(p, Texture.class);
        }
        game.manager.finishLoading();
    }

    private void setupInput() {
        Gdx.input.setInputProcessor(new InputMultiplexer(stage, new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK) {
                    game.setScreen(new LocationSelectScreen(game));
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
        if (rectBack.contains(wx, wy)) {
            playSfx("sounds/sfx/sfx_button_back.ogg");
            game.setScreen(new LocationSelectScreen(game));
            return;
        }

        for (int i = 0; i < SKIN_COUNT; i++) {
            if (cardRects[i].contains(wx, wy)) {
                if (owned[i]) {
                    // Select this skin
                    selectedSkin = i;
                    saveSelection();
                    playSfx("sounds/sfx/sfx_button_click.ogg");
                } else if (coinsTotal >= SKIN_PRICES[i]) {
                    // Purchase
                    coinsTotal -= SKIN_PRICES[i];
                    owned[i]    = true;
                    selectedSkin = i;
                    saveSelection();
                    playSfx("sounds/sfx/sfx_coin.ogg");
                }
                return;
            }
        }
    }

    private void saveSelection() {
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        prefs.putInteger(Constants.PREF_SKIN, selectedSkin);
        prefs.putInteger(Constants.PREF_COINS, coinsTotal);
        for (int i = 1; i < SKIN_COUNT; i++) {
            prefs.putBoolean(Constants.PREF_SKIN_OWNED + i, owned[i]);
        }
        prefs.flush();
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

        // Draw card backgrounds
        for (int i = 0; i < SKIN_COUNT; i++) {
            float cy    = CARDS_TOP_Y - i * (CARD_H + CARD_GAP);
            Color border = (i == selectedSkin) ? COLOR_SELECTED
                         : (owned[i])          ? COLOR_OWNED
                         : COLOR_PRIMARY;
            drawCardBg(cy, border);
        }

        game.shapeRenderer.end();

        // Text + car previews
        game.batch.begin();

        // Header: GARAGE
        game.fontTitle.setColor(COLOR_PRIMARY);
        glayout.setText(game.fontTitle, "GARAGE");
        game.fontTitle.draw(game.batch, "GARAGE",
                (Constants.WORLD_WIDTH - glayout.width) / 2f,
                Constants.WORLD_HEIGHT - 30f);

        // Coin balance
        game.fontBody.setColor(COLOR_COIN);
        String coinsStr = "COINS: " + coinsTotal;
        glayout.setText(game.fontBody, coinsStr);
        game.fontBody.draw(game.batch, coinsStr,
                (Constants.WORLD_WIDTH - glayout.width) / 2f,
                Constants.WORLD_HEIGHT - 80f);

        // Cards
        for (int i = 0; i < SKIN_COUNT; i++) {
            float cy = CARDS_TOP_Y - i * (CARD_H + CARD_GAP);

            // Car preview (left side)
            Texture carTex = game.manager.get(SKIN_TEX_PATHS[i], Texture.class);
            game.batch.draw(carTex, CARD_X + 10f, cy + (CARD_H - 60f) / 2f, 48f, 60f);

            // Skin name
            game.fontBody.setColor(Color.WHITE);
            game.fontBody.draw(game.batch, SKIN_NAMES[i], CARD_X + 72f, cy + CARD_H - 22f);

            // Price or status
            if (i == selectedSkin) {
                game.fontSmall.setColor(COLOR_SELECTED);
                game.fontSmall.draw(game.batch, "EQUIPPED", CARD_X + 72f, cy + 36f);
            } else if (owned[i]) {
                game.fontSmall.setColor(COLOR_OWNED);
                game.fontSmall.draw(game.batch, "OWNED", CARD_X + 72f, cy + 36f);
            } else {
                game.fontSmall.setColor(coinsTotal >= SKIN_PRICES[i] ? COLOR_COIN : Color.GRAY);
                game.fontSmall.draw(game.batch, SKIN_PRICES[i] + " coins", CARD_X + 72f, cy + 36f);
            }
        }

        game.batch.end();

        // Action buttons (buy / equip / equipped) drawn per card
        for (int i = 0; i < SKIN_COUNT; i++) {
            Rectangle r = cardRects[i];
            String label;
            if (i == selectedSkin)  label = "EQUIPPED";
            else if (owned[i])      label = "EQUIP";
            else                    label = "BUY";
            UiFactory.drawButton(game.shapeRenderer, game.batch, game.fontSmall,
                    label, r.x, r.y, r.width, r.height);
        }

        // Back button
        UiFactory.drawButton(game.shapeRenderer, game.batch, game.fontBody,
                "BACK", BTN_X, BTN_BACK_Y, BTN_W, BTN_H);

        stage.act(delta);
        stage.draw();
    }

    private void drawCardBg(float cy, Color border) {
        // Card body
        game.shapeRenderer.setColor(COLOR_CARD_BG);
        game.shapeRenderer.rect(CARD_X, cy, CARD_W, CARD_H);
        // Colored border (top + left)
        game.shapeRenderer.setColor(border);
        game.shapeRenderer.rect(CARD_X, cy + CARD_H - 3f, CARD_W, 3f);
        game.shapeRenderer.rect(CARD_X, cy, 4f, CARD_H);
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
