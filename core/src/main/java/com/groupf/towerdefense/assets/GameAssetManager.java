package com.groupf.towerdefense.assets;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Texture;

public final class GameAssetManager {
    private static final GameAssetManager INSTANCE = new GameAssetManager();

    private final AssetManager assetManager = new AssetManager();

    private GameAssetManager() {
        // Prevent external instantiation
    }

    public static GameAssetManager getInstance() {
        return INSTANCE;
    }

    public void loadAssets() {
        assetManager.load("map.png", Texture.class);
        assetManager.load("agib.png", Texture.class);
        assetManager.load("opam.png", Texture.class);
        assetManager.load("risyad.png", Texture.class);
        assetManager.load("raul.png", Texture.class);
        assetManager.load("Jungle-GUI-PNG/PNG/menu/bg.png", Texture.class);
        assetManager.load("Jungle-GUI-PNG/PNG/menu/logo.png", Texture.class);
        assetManager.load("Jungle-GUI-PNG/PNG/menu/play.png", Texture.class);
        assetManager.load("Jungle-GUI-PNG/PNG/btn/menu.png", Texture.class);
        assetManager.load("Jungle-GUI-PNG/PNG/upgrade/heart.png", Texture.class);
        assetManager.load("money.png", Texture.class);
        assetManager.load("Jungle-GUI-PNG/PNG/upgrade/bg.png", Texture.class);
        assetManager.load("Jungle-GUI-PNG/PNG/upgrade/table.png", Texture.class);
        assetManager.load("Jungle-GUI-PNG/PNG/upgrade/btn.png", Texture.class);
        assetManager.load("Jungle-GUI-PNG/PNG/upgrade/star.png", Texture.class);
        assetManager.load("Jungle-GUI-PNG/PNG/upgrade/time.png", Texture.class);
        assetManager.load("Jungle-GUI-PNG/PNG/bubble/0.png", Texture.class);
        assetManager.load("Jungle-GUI-PNG/PNG/bubble/1.png", Texture.class);
        assetManager.load("Jungle-GUI-PNG/PNG/bubble/2.png", Texture.class);
        assetManager.load("Jungle-GUI-PNG/PNG/bubble/3.png", Texture.class);
        assetManager.load("Jungle-GUI-PNG/PNG/bubble/4.png", Texture.class);
        assetManager.load("Jungle-GUI-PNG/PNG/bubble/5.png", Texture.class);
        assetManager.load("Jungle-GUI-PNG/PNG/bubble/6.png", Texture.class);
        assetManager.load("Jungle-GUI-PNG/PNG/bubble/7.png", Texture.class);
        assetManager.load("Jungle-GUI-PNG/PNG/bubble/8.png", Texture.class);
        assetManager.load("Jungle-GUI-PNG/PNG/bubble/9.png", Texture.class);
    }

    public void finishLoading() {
        assetManager.finishLoading();
    }

    public Texture getTexture(String path) {
        return assetManager.get(path, Texture.class);
    }

    public void dispose() {
        assetManager.dispose();
    }
}
