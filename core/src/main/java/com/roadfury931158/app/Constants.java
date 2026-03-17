package com.roadfury931158.app;

public class Constants {

    // World dimensions
    public static final float WORLD_WIDTH  = 480f;
    public static final float WORLD_HEIGHT = 854f;

    // Road layout
    public static final float ROAD_X       = 120f;   // left edge of road
    public static final float ROAD_WIDTH   = 240f;   // road width
    public static final int   LANE_COUNT   = 3;
    public static final float LANE_WIDTH   = ROAD_WIDTH / LANE_COUNT;  // 80f per lane

    // Player car
    public static final float PLAYER_WIDTH  = 48f;
    public static final float PLAYER_HEIGHT = 80f;
    public static final float PLAYER_Y      = 100f;   // distance from bottom

    // Game speeds (world units per second)
    public static final float INITIAL_SCROLL_SPEED = 400f;
    public static final float MAX_SCROLL_SPEED      = 900f;
    public static final float SPEED_INCREMENT       = 10f;  // per second of play
    public static final float LANE_CHANGE_SPEED     = 600f; // horizontal movement speed

    // Enemy / obstacle
    public static final float ENEMY_WIDTH  = 48f;
    public static final float ENEMY_HEIGHT = 80f;
    public static final float ENEMY_SPAWN_INTERVAL_MIN = 0.8f;
    public static final float ENEMY_SPAWN_INTERVAL_MAX = 2.0f;

    // Coins
    public static final float COIN_RADIUS   = 16f;
    public static final int   COIN_VALUE    = 1;
    public static final float COIN_SPAWN_CHANCE = 0.4f;  // probability per spawn cycle

    // Score
    public static final int   SCORE_PER_SECOND     = 10;
    public static final int   SCORE_PER_DODGE       = 50;
    public static final int   COIN_SCORE_VALUE      = 10;

    // Garage / Shop car skins and prices
    public static final int   SKIN_CLASSIC_PRICE    = 0;
    public static final int   SKIN_MIDNIGHT_PRICE   = 500;
    public static final int   SKIN_GOLDEN_PRICE     = 750;
    public static final int   SKIN_EMERALD_PRICE    = 600;
    public static final int   SKIN_CRIMSON_PRICE    = 800;

    // UI sizes
    public static final float BTN_MAIN_W     = 300f;
    public static final float BTN_MAIN_H     = 56f;
    public static final float BTN_SMALL_W    = 200f;
    public static final float BTN_SMALL_H    = 48f;
    public static final float BTN_ICON_SIZE  = 60f;

    // Font sizes
    public static final int FONT_SIZE_TITLE  = 48;
    public static final int FONT_SIZE_HEADER = 40;
    public static final int FONT_SIZE_BODY   = 28;
    public static final int FONT_SIZE_SMALL  = 20;
    public static final int FONT_SIZE_HUD    = 22;

    // SharedPreferences keys
    public static final String PREFS_NAME        = "GamePrefs";
    public static final String PREF_HIGH_SCORE   = "highScore";
    public static final String PREF_COINS        = "coins";
    public static final String PREF_SKIN         = "selectedSkin";
    public static final String PREF_MUSIC        = "musicEnabled";
    public static final String PREF_SFX          = "sfxEnabled";
    public static final String PREF_SKIN_OWNED   = "skinOwned_";   // append skin index
    public static final String PREF_DIFFICULTY   = "difficulty";   // 0=Easy,1=Normal,2=Hard

    // Difficulty multipliers (applied to scroll speed)
    public static final float DIFFICULTY_EASY_MULT   = 0.75f;
    public static final float DIFFICULTY_NORMAL_MULT = 1.0f;
    public static final float DIFFICULTY_HARD_MULT   = 1.4f;

    // Leaderboard
    public static final int   LEADERBOARD_SIZE = 10;
    public static final String PREF_LB_SCORE   = "lb_score_";  // append rank index

    // Parallax scroll layers
    public static final float BG_SCROLL_SPEED_BACK = 0.3f;
    public static final float BG_SCROLL_SPEED_MID  = 0.6f;
    public static final float BG_SCROLL_SPEED_FORE = 1.0f;

    // Pause / swipe input
    public static final float SWIPE_MIN_DIST = 50f;
}
