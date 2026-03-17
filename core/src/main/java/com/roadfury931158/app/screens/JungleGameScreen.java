package com.roadfury931158.app.screens;

import com.badlogic.gdx.graphics.Color;
import com.roadfury931158.app.MainGame;

/** Jungle Road — dark forest-green road surface, lush daytime background. */
public class JungleGameScreen extends BaseGameScreen {

    public JungleGameScreen(MainGame game) {
        super(game);
    }

    @Override
    protected String bgPath() {
        return "backgrounds/game/Day_4.png";
    }

    @Override
    protected Color roadColor() {
        // Dark forest green road
        return new Color(0.18f, 0.32f, 0.09f, 0.92f);
    }

    @Override
    protected Runnable restartAction() {
        MainGame g = game;
        return () -> g.setScreen(new JungleGameScreen(g));
    }
}
