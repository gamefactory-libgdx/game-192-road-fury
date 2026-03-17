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
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.roadfury931158.app.Constants;
import com.roadfury931158.app.MainGame;
import com.roadfury931158.app.UiFactory;

/**
 * Shared top-down racer logic. Subclasses override bgPath(), roadColor(), and restartAction()
 * to produce Desert / Jungle / Arctic variants.
 */
public abstract class BaseGameScreen implements Screen {

    protected final MainGame game;
    protected OrthographicCamera camera;
    protected Viewport viewport;
    protected Stage stage;

    // Lane geometry
    private static final float LANE0_CX = Constants.ROAD_X + Constants.LANE_WIDTH * 0.5f; // 160
    private static final float LANE1_CX = Constants.ROAD_X + Constants.LANE_WIDTH * 1.5f; // 240
    private static final float LANE2_CX = Constants.ROAD_X + Constants.LANE_WIDTH * 2.5f; // 320
    private static final float[] LANE_CENTERS = {LANE0_CX, LANE1_CX, LANE2_CX};

    // Game state
    private int   currentLane;
    private float playerX;
    private float targetX;
    private int   score;
    private int   coinsCollected;
    private float scrollSpeed;
    private float timePlayed;
    private float spawnTimer;
    private float nextSpawnInterval;
    private float obstacleTimer;
    private float nextObstacleInterval;
    private float scoreTimer;
    private boolean gameActive;

    // Entities: each float[] = {x, y, extra}
    private final Array<float[]> enemies   = new Array<>();
    private final Array<float[]> coins     = new Array<>();
    private final Array<float[]> obstacles = new Array<>();

    // Collision rects
    private final Rectangle playerRect = new Rectangle();
    private final Rectangle tempRect   = new Rectangle();

    // Pause button hit area (top-right)
    private final Rectangle pauseRect = new Rectangle(
            Constants.WORLD_WIDTH - 74f, Constants.WORLD_HEIGHT - 74f, 64f, 44f);

    // Input tracking
    private float touchStartX;

    // Difficulty
    private float difficultyMult;

    // Skin
    private int skinIndex;

    // Asset paths (same for all variants)
    private static final String COIN_PATH = "backgrounds/menu/Bonus_Coin.png";
    private static final String OBSTACLE1_PATH = "sprites/vehicle/barrier_red.png";
    private static final String OBSTACLE2_PATH = "sprites/vehicle/cone_straight.png";

    private static final String[] ENEMY_TEX_PATHS = {
            "sprites/vehicle/racer_red.png",
            "sprites/vehicle/racer_blue.png",
            "sprites/vehicle/racer_black.png",
    };

    // Skin index → texture path (must match GarageScreen ordering)
    static final String[] SKIN_TEX_PATHS = {
            "sprites/vehicle/car_yellow_1.png",
            "sprites/vehicle/car_blue_1.png",
            "sprites/vehicle/car_yellow_2.png",
            "sprites/vehicle/car_green_1.png",
            "sprites/vehicle/car_red_1.png",
    };

    // Colors
    private static final Color COLOR_HUD_SCORE = Color.WHITE;
    private static final Color COLOR_HUD_COIN  = new Color(0xFF / 255f, 0x98 / 255f, 0x00 / 255f, 1f);
    private static final Color COLOR_LANE_LINE = new Color(1f, 1f, 1f, 0.55f);
    private static final Color COLOR_ROAD_EDGE = new Color(0f, 0f, 0f, 0.25f);

    // -----------------------------------------------------------------------
    // Subclass overrides
    // -----------------------------------------------------------------------

    protected abstract String   bgPath();
    protected abstract Color    roadColor();
    protected abstract Runnable restartAction();

    // -----------------------------------------------------------------------
    // Constructor
    // -----------------------------------------------------------------------

    protected BaseGameScreen(MainGame game) {
        this.game = game;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);

        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        skinIndex = MathUtils.clamp(prefs.getInteger(Constants.PREF_SKIN, 0), 0, SKIN_TEX_PATHS.length - 1);
        int diff  = prefs.getInteger(Constants.PREF_DIFFICULTY, 1);
        difficultyMult = (diff == 0) ? Constants.DIFFICULTY_EASY_MULT
                       : (diff == 2) ? Constants.DIFFICULTY_HARD_MULT
                       : Constants.DIFFICULTY_NORMAL_MULT;

        loadAssets();
        resetState();

        game.playMusic("sounds/music/music_gameplay.ogg");
        setupInput();
    }

    // -----------------------------------------------------------------------
    // Asset loading
    // -----------------------------------------------------------------------

    private void loadAssets() {
        String[] paths = {
                bgPath(),
                COIN_PATH,
                OBSTACLE1_PATH,
                OBSTACLE2_PATH,
                SKIN_TEX_PATHS[skinIndex],
                ENEMY_TEX_PATHS[0],
                ENEMY_TEX_PATHS[1],
                ENEMY_TEX_PATHS[2],
        };
        for (String p : paths) {
            if (!game.manager.isLoaded(p)) game.manager.load(p, Texture.class);
        }
        game.manager.finishLoading();
    }

    // -----------------------------------------------------------------------
    // State
    // -----------------------------------------------------------------------

    private void resetState() {
        currentLane        = 1;
        playerX            = LANE_CENTERS[1] - Constants.PLAYER_WIDTH / 2f;
        targetX            = playerX;
        score              = 0;
        coinsCollected     = 0;
        scrollSpeed        = Constants.INITIAL_SCROLL_SPEED * difficultyMult;
        timePlayed         = 0f;
        spawnTimer         = 0f;
        obstacleTimer      = 0f;
        nextSpawnInterval  = MathUtils.random(Constants.ENEMY_SPAWN_INTERVAL_MIN, Constants.ENEMY_SPAWN_INTERVAL_MAX);
        nextObstacleInterval = MathUtils.random(4f, 8f);
        scoreTimer         = 0f;
        gameActive         = true;
        enemies.clear();
        coins.clear();
        obstacles.clear();
    }

    // -----------------------------------------------------------------------
    // Input
    // -----------------------------------------------------------------------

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
                touchStartX = v.x;
                if (gameActive && pauseRect.contains(v.x, v.y)) {
                    playSfx("sounds/sfx/sfx_button_click.ogg");
                    game.setScreen(new PauseScreen(game, BaseGameScreen.this, restartAction()));
                    return true;
                }
                return false;
            }

            @Override
            public boolean touchUp(int screenX, int screenY, int pointer, int button) {
                if (!gameActive) return false;
                Vector2 v = viewport.unproject(new Vector2(screenX, screenY));
                float dx = v.x - touchStartX;
                if (Math.abs(dx) > Constants.SWIPE_MIN_DIST) {
                    if (dx > 0 && currentLane < 2) {
                        currentLane++;
                        targetX = LANE_CENTERS[currentLane] - Constants.PLAYER_WIDTH / 2f;
                    } else if (dx < 0 && currentLane > 0) {
                        currentLane--;
                        targetX = LANE_CENTERS[currentLane] - Constants.PLAYER_WIDTH / 2f;
                    }
                }
                return false;
            }
        }));
    }

    @Override
    public void show() {
        setupInput();
    }

    // -----------------------------------------------------------------------
    // Update
    // -----------------------------------------------------------------------

    private void update(float delta) {
        if (!gameActive) return;

        timePlayed  += delta;
        scrollSpeed  = Math.min(
                Constants.INITIAL_SCROLL_SPEED * difficultyMult + Constants.SPEED_INCREMENT * timePlayed,
                Constants.MAX_SCROLL_SPEED);

        // Score per second
        scoreTimer += delta;
        if (scoreTimer >= 1f) {
            score += Constants.SCORE_PER_SECOND;
            scoreTimer -= 1f;
        }

        // Player lane lerp
        playerX = lerp(playerX, targetX, delta * 10f);

        // Enemy spawn
        spawnTimer += delta;
        if (spawnTimer >= nextSpawnInterval) {
            spawnTimer = 0f;
            nextSpawnInterval = MathUtils.random(
                    Constants.ENEMY_SPAWN_INTERVAL_MIN, Constants.ENEMY_SPAWN_INTERVAL_MAX);
            spawnEnemy();
            if (MathUtils.random() < Constants.COIN_SPAWN_CHANCE) spawnCoin();
        }

        // Obstacle spawn
        obstacleTimer += delta;
        if (obstacleTimer >= nextObstacleInterval) {
            obstacleTimer = 0f;
            nextObstacleInterval = MathUtils.random(4f, 8f);
            spawnObstacle();
        }

        // Move enemies
        for (int i = enemies.size - 1; i >= 0; i--) {
            float[] e = enemies.get(i);
            e[1] -= scrollSpeed * delta;
            if (e[1] < -Constants.ENEMY_HEIGHT) {
                score += Constants.SCORE_PER_DODGE;
                enemies.removeIndex(i);
            }
        }

        // Move coins
        for (int i = coins.size - 1; i >= 0; i--) {
            float[] c = coins.get(i);
            c[1] -= scrollSpeed * delta;
            if (c[1] < -32f) coins.removeIndex(i);
        }

        // Move obstacles (slower)
        for (int i = obstacles.size - 1; i >= 0; i--) {
            float[] o = obstacles.get(i);
            o[1] -= scrollSpeed * 0.6f * delta;
            if (o[1] < -64f) obstacles.removeIndex(i);
        }

        // Player rect (slightly inset for fairness)
        playerRect.set(playerX + 6f, Constants.PLAYER_Y + 4f,
                       Constants.PLAYER_WIDTH - 12f, Constants.PLAYER_HEIGHT - 8f);

        // Collide enemies
        for (float[] e : enemies) {
            tempRect.set(e[0] + 6f, e[1] + 6f, Constants.ENEMY_WIDTH - 12f, Constants.ENEMY_HEIGHT - 12f);
            if (playerRect.overlaps(tempRect)) { triggerGameOver(); return; }
        }

        // Collide obstacles
        for (float[] o : obstacles) {
            float ow = (o[2] == 0f) ? 48f : 24f;
            float oh = (o[2] == 0f) ? 20f : 28f;
            tempRect.set(o[0] + 4f, o[1] + 4f, ow - 8f, oh - 4f);
            if (playerRect.overlaps(tempRect)) { triggerGameOver(); return; }
        }

        // Collect coins
        for (int i = coins.size - 1; i >= 0; i--) {
            float[] c = coins.get(i);
            tempRect.set(c[0], c[1], 24f, 24f);
            if (playerRect.overlaps(tempRect)) {
                coinsCollected += Constants.COIN_VALUE;
                score          += Constants.COIN_SCORE_VALUE;
                playSfx("sounds/sfx/sfx_coin.ogg");
                coins.removeIndex(i);
            }
        }
    }

    private void spawnEnemy() {
        int lane = MathUtils.random(0, 2);
        float ex  = LANE_CENTERS[lane] - Constants.ENEMY_WIDTH / 2f;
        float tex = MathUtils.random(0, ENEMY_TEX_PATHS.length - 1);
        enemies.add(new float[]{ex, Constants.WORLD_HEIGHT + 20f, tex});
    }

    private void spawnCoin() {
        // Prefer lanes without enemies for playability
        int lane = MathUtils.random(0, 2);
        float cx = LANE_CENTERS[lane] - 12f;
        coins.add(new float[]{cx, Constants.WORLD_HEIGHT + 20f});
    }

    private void spawnObstacle() {
        int  lane = MathUtils.random(0, 2);
        float ox  = LANE_CENTERS[lane] - 24f;
        float type = MathUtils.randomBoolean() ? 0f : 1f; // 0=barrier, 1=cone
        obstacles.add(new float[]{ox, Constants.WORLD_HEIGHT + 20f, type});
    }

    private void triggerGameOver() {
        gameActive = false;
        playSfx("sounds/sfx/sfx_hit.ogg");
        game.setScreen(new GameOverScreen(game, score, coinsCollected));
    }

    private float lerp(float a, float b, float t) {
        return a + (b - a) * Math.min(t, 1f);
    }

    private void playSfx(String path) {
        if (game.sfxEnabled) game.manager.get(path, Sound.class).play(1.0f);
    }

    // -----------------------------------------------------------------------
    // Render
    // -----------------------------------------------------------------------

    @Override
    public void render(float delta) {
        update(delta);

        Gdx.gl.glClearColor(0.13f, 0.13f, 0.13f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        viewport.apply();
        game.batch.setProjectionMatrix(camera.combined);
        game.shapeRenderer.setProjectionMatrix(camera.combined);

        // 1. Background
        Texture bg = game.manager.get(bgPath(), Texture.class);
        game.batch.begin();
        game.batch.draw(bg, 0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        game.batch.end();

        // 2. Road surface + lane dividers
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Road body
        game.shapeRenderer.setColor(roadColor());
        game.shapeRenderer.rect(Constants.ROAD_X, 0, Constants.ROAD_WIDTH, Constants.WORLD_HEIGHT);

        // Dark edge strips
        game.shapeRenderer.setColor(COLOR_ROAD_EDGE);
        game.shapeRenderer.rect(Constants.ROAD_X, 0, 4f, Constants.WORLD_HEIGHT);
        game.shapeRenderer.rect(Constants.ROAD_X + Constants.ROAD_WIDTH - 4f, 0, 4f, Constants.WORLD_HEIGHT);

        // Dashed lane dividers
        game.shapeRenderer.setColor(COLOR_LANE_LINE);
        float d1x = Constants.ROAD_X + Constants.LANE_WIDTH - 1.5f;
        float d2x = Constants.ROAD_X + Constants.LANE_WIDTH * 2f - 1.5f;
        for (float y = 0; y < Constants.WORLD_HEIGHT; y += 30f) {
            game.shapeRenderer.rect(d1x, y, 3f, 16f);
            game.shapeRenderer.rect(d2x, y, 3f, 16f);
        }

        // Speed indicator bar (left side, outside road)
        float minSpd = Constants.INITIAL_SCROLL_SPEED * difficultyMult;
        float ratio  = (scrollSpeed - minSpd) / (Constants.MAX_SCROLL_SPEED - minSpd);
        ratio = MathUtils.clamp(ratio, 0f, 1f);
        float barH   = 80f * ratio;
        game.shapeRenderer.setColor(new Color(0xF4 / 255f, 0x43 / 255f, 0x36 / 255f, 0.85f));
        game.shapeRenderer.rect(Constants.ROAD_X - 18f, Constants.WORLD_HEIGHT - 110f, 10f, barH);
        game.shapeRenderer.setColor(new Color(1f, 1f, 1f, 0.2f));
        game.shapeRenderer.rect(Constants.ROAD_X - 18f, Constants.WORLD_HEIGHT - 110f, 10f, 80f);

        game.shapeRenderer.end();

        // 3. Sprites + HUD text
        game.batch.begin();

        // Coins
        Texture coinTex = game.manager.get(COIN_PATH, Texture.class);
        for (float[] c : coins) {
            game.batch.draw(coinTex, c[0], c[1], 24f, 24f);
        }

        // Obstacles
        Texture obs1 = game.manager.get(OBSTACLE1_PATH, Texture.class);
        Texture obs2 = game.manager.get(OBSTACLE2_PATH, Texture.class);
        for (float[] o : obstacles) {
            if (o[2] == 0f) {
                game.batch.draw(obs1, o[0], o[1], 48f, 24f);
            } else {
                game.batch.draw(obs2, o[0] + 8f, o[1], 24f, 32f);
            }
        }

        // Enemy cars
        for (float[] e : enemies) {
            String ep = ENEMY_TEX_PATHS[(int) e[2] % ENEMY_TEX_PATHS.length];
            Texture et = game.manager.get(ep, Texture.class);
            game.batch.draw(et, e[0], e[1], Constants.ENEMY_WIDTH, Constants.ENEMY_HEIGHT);
        }

        // Player car
        Texture playerTex = game.manager.get(SKIN_TEX_PATHS[skinIndex], Texture.class);
        game.batch.draw(playerTex, playerX, Constants.PLAYER_Y,
                        Constants.PLAYER_WIDTH, Constants.PLAYER_HEIGHT);

        // HUD
        game.fontHud.setColor(COLOR_HUD_SCORE);
        game.fontHud.draw(game.batch, "SCORE: " + score, 20f, Constants.WORLD_HEIGHT - 20f);
        game.fontHud.setColor(COLOR_HUD_COIN);
        game.fontHud.draw(game.batch, "COINS: " + coinsCollected, 20f, Constants.WORLD_HEIGHT - 48f);

        game.batch.end();

        // 4. Pause button
        UiFactory.drawButton(game.shapeRenderer, game.batch, game.fontSmall,
                "II", pauseRect.x, pauseRect.y, pauseRect.width, pauseRect.height);

        // 5. Stage
        stage.act(delta);
        stage.draw();
    }

    // -----------------------------------------------------------------------
    // Screen lifecycle
    // -----------------------------------------------------------------------

    @Override public void resize(int w, int h) { viewport.update(w, h, true); }
    @Override public void pause()  {}
    @Override public void resume() {}
    @Override public void hide()   {}

    @Override
    public void dispose() {
        stage.dispose();
    }
}
