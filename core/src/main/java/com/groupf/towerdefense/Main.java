package com.groupf.towerdefense;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.groupf.towerdefense.input.GameInputProcessor;
import com.groupf.towerdefense.ui.Hud;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends ApplicationAdapter {
    private SpriteBatch batch;
    private Hud hud;

    @Override
    public void create() {
        batch = new SpriteBatch();
        GameManager.getInstance().initialize();
        hud = new Hud(GameManager.getInstance());
        GameManager.getInstance().addObserver(hud);
        Gdx.input.setInputProcessor(new GameInputProcessor(hud));
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();
        GameManager.getInstance().update(delta);

        ScreenUtils.clear(0.08f, 0.08f, 0.1f, 1f);
        batch.begin();
        GameManager.getInstance().render(batch);
        hud.render(batch);
        batch.end();
    }

    @Override
    public void dispose() {
        batch.dispose();
        hud.dispose();
        GameManager.getInstance().dispose();
    }
}
