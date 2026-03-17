package com.roadfury931158.app.screens;

import com.badlogic.gdx.graphics.Color;
import com.roadfury931158.app.MainGame;

/** Desert Highway — sandy tan road, daytime city background. */
public class DesertGameScreen extends BaseGameScreen {

    public DesertGameScreen(MainGame game) {
        super(game);
    }

    @Override
    protected String bgPath() {
        return "backgrounds/game/Day_2.png";
    }

    @Override
    protected Color roadColor() {
        // Sandy tan road surface
        return new Color(0.55f, 0.45f, 0.33f, 0.92f);
    }

    @Override
    protected Runnable restartAction() {
        MainGame g = game;
        return () -> g.setScreen(new DesertGameScreen(g));
    }
}
