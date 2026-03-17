package com.roadfury931158.app;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.roadfury931158.app.screens.MainMenuScreen;

public class MainGame extends Game {

    public SpriteBatch     batch;
    public ShapeRenderer   shapeRenderer;
    public AssetManager    manager;

    public BitmapFont fontTitle;   // MotionControlBold.otf — titles / score
    public BitmapFont fontBody;    // Born2bSporty.otf — buttons / body
    public BitmapFont fontSmall;   // Born2bSporty.otf small
    public BitmapFont fontHud;     // Born2bSporty.otf HUD

    // Audio state
    public boolean musicEnabled = true;
    public boolean sfxEnabled   = true;
    public Music   currentMusic = null;

    @Override
    public void create() {
        batch         = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        manager       = new AssetManager();

        generateFonts();
        loadAssets();
        manager.finishLoading();

        setScreen(new MainMenuScreen(this));
    }

    private void generateFonts() {
        FreeTypeFontGenerator titleGen = new FreeTypeFontGenerator(
                Gdx.files.internal("fonts/MotionControlBold.otf"));
        FreeTypeFontGenerator bodyGen = new FreeTypeFontGenerator(
                Gdx.files.internal("fonts/Born2bSporty.otf"));

        FreeTypeFontGenerator.FreeTypeFontParameter param =
                new FreeTypeFontGenerator.FreeTypeFontParameter();

        param.size = Constants.FONT_SIZE_TITLE;
        param.color = Color.WHITE;
        fontTitle = titleGen.generateFont(param);

        param.size = Constants.FONT_SIZE_BODY;
        fontBody = bodyGen.generateFont(param);

        param.size = Constants.FONT_SIZE_SMALL;
        fontSmall = bodyGen.generateFont(param);

        param.size = Constants.FONT_SIZE_HUD;
        fontHud = bodyGen.generateFont(param);

        titleGen.dispose();
        bodyGen.dispose();
    }

    private void loadAssets() {
        // Music
        manager.load("sounds/music/music_menu.ogg",      Music.class);
        manager.load("sounds/music/music_gameplay.ogg",  Music.class);
        manager.load("sounds/music/music_game_over.ogg", Music.class);

        // SFX
        manager.load("sounds/sfx/sfx_button_click.ogg",   Sound.class);
        manager.load("sounds/sfx/sfx_button_back.ogg",    Sound.class);
        manager.load("sounds/sfx/sfx_toggle.ogg",         Sound.class);
        manager.load("sounds/sfx/sfx_coin.ogg",           Sound.class);
        manager.load("sounds/sfx/sfx_hit.ogg",            Sound.class);
        manager.load("sounds/sfx/sfx_game_over.ogg",      Sound.class);
    }

    // ---------------------------------------------------------------
    // Music helpers
    // ---------------------------------------------------------------

    public void playMusic(String path) {
        Music requested = manager.get(path, Music.class);
        if (requested == currentMusic && currentMusic.isPlaying()) return;
        if (currentMusic != null) currentMusic.stop();
        currentMusic = requested;
        currentMusic.setLooping(true);
        currentMusic.setVolume(0.7f);
        if (musicEnabled) currentMusic.play();
    }

    public void playMusicOnce(String path) {
        if (currentMusic != null) currentMusic.stop();
        currentMusic = manager.get(path, Music.class);
        currentMusic.setLooping(false);
        currentMusic.setVolume(0.7f);
        if (musicEnabled) currentMusic.play();
    }

    // ---------------------------------------------------------------
    // Dispose
    // ---------------------------------------------------------------

    @Override
    public void dispose() {
        super.dispose();
        batch.dispose();
        shapeRenderer.dispose();
        manager.dispose();
        fontTitle.dispose();
        fontBody.dispose();
        fontSmall.dispose();
        fontHud.dispose();
    }
}
