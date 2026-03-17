package com.roadfury931158.app.screens;

import com.badlogic.gdx.graphics.Color;
import com.roadfury931158.app.MainGame;

/** Arctic Freeway — pale icy-blue road surface, night-time background. */
public class ArcticGameScreen extends BaseGameScreen {

    public ArcticGameScreen(MainGame game) {
        super(game);
    }

    @Override
    protected String bgPath() {
        return "backgrounds/game/Night_1.png";
    }

    @Override
    protected Color roadColor() {
        // Pale icy blue road surface
        return new Color(0.78f, 0.88f, 0.93f, 0.92f);
    }

    @Override
    protected Runnable restartAction() {
        MainGame g = game;
        return () -> g.setScreen(new ArcticGameScreen(g));
    }
}
