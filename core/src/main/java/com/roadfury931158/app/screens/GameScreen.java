package com.roadfury931158.app.screens;

import com.badlogic.gdx.Screen;
import com.roadfury931158.app.MainGame;

/**
 * Entry point for the PLAY button.
 * Immediately delegates to LocationSelectScreen so the player can pick
 * Desert, Jungle, or Arctic before the race begins.
 */
public class GameScreen implements Screen {

    public GameScreen(MainGame game) {
        game.setScreen(new LocationSelectScreen(game));
    }

    @Override public void show()               {}
    @Override public void render(float delta)  {}
    @Override public void resize(int w, int h) {}
    @Override public void pause()              {}
    @Override public void resume()             {}
    @Override public void hide()               {}
    @Override public void dispose()            {}
}
