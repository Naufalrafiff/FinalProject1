package com.groupf.towerdefense.ui;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.groupf.towerdefense.GameManager;
import com.groupf.towerdefense.GameMode;
import com.groupf.towerdefense.assets.GameAssetManager;
import com.groupf.towerdefense.level.LevelDefinition;
import com.groupf.towerdefense.observer.GameEvent;
import com.groupf.towerdefense.observer.GameEventType;
import com.groupf.towerdefense.observer.GameObserver;
import com.groupf.towerdefense.tower.Tower;
import com.groupf.towerdefense.tower.TowerType;
import com.groupf.towerdefense.tower.TowerUpgradeType;

public class Hud implements GameObserver {
    private enum MenuScreen { MAIN, LEVELS }

    private final GameManager manager;
    private final BitmapFont font = new BitmapFont();
    private final Texture pixel;
    private final float screenWidth;
    private final float screenHeight;
    private final Rectangle menuPanel;
    private final Rectangle topBar;
    private final Rectangle levelButton;
    private final Rectangle towerShopPanel;
    private final Rectangle towerStatsPanel;
    private final Rectangle upgradeButtonsPanel;
    private final Rectangle damageUpgradeButton;
    private final Rectangle speedUpgradeButton;
    private final Texture menuBackground;
    private final Texture menuLogo;
    private final Texture levelIcon;
    private final Texture backIcon;
    private final Texture heartIcon;
    private final Texture cashIcon;
    private final Texture upgradePanelBg;
    private final Texture upgradePanelTable;
    private final Texture upgradeButtonTexture;
    private final Texture damageIcon;
    private final Texture speedIcon;
    private final Rectangle backButton;
    private final List<TowerButton> towerButtons = new ArrayList<>();
    private final List<LevelOption> levelOptions = new ArrayList<>();
    private final Map<TowerType, Texture> towerTextures = new EnumMap<>(TowerType.class);
    private final DigitFont digitFont;
    private final UpgradeButton[] upgradeButtons;
    private final GlyphLayout glyphLayout = new GlyphLayout();
    private MenuScreen menuScreen = MenuScreen.MAIN;

    private int score;
    private int lives;
    private int wave;
    private int currency;
    private String stateLabel = "";
    private String modeLabel = "";

    public Hud(GameManager manager) {
        this.manager = manager;
        this.screenWidth = Gdx.graphics.getWidth();
        this.screenHeight = Gdx.graphics.getHeight();
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(1f, 1f, 1f, 1f);
        pixmap.fill();
        this.pixel = new Texture(pixmap);
        pixmap.dispose();

        GameAssetManager assets = GameAssetManager.getInstance();
        this.menuBackground = assets.getTexture("Jungle-GUI-PNG/PNG/menu/bg.png");
        this.menuLogo = assets.getTexture("Jungle-GUI-PNG/PNG/menu/logo.png");
        this.levelIcon = assets.getTexture("Jungle-GUI-PNG/PNG/menu/play.png");
        this.backIcon = assets.getTexture("Jungle-GUI-PNG/PNG/btn/menu.png");
        this.heartIcon = assets.getTexture("Jungle-GUI-PNG/PNG/upgrade/heart.png");
        this.cashIcon = assets.getTexture("money.png");
        this.upgradePanelBg = assets.getTexture("Jungle-GUI-PNG/PNG/upgrade/bg.png");
        this.upgradePanelTable = assets.getTexture("Jungle-GUI-PNG/PNG/upgrade/table.png");
        this.upgradeButtonTexture = assets.getTexture("Jungle-GUI-PNG/PNG/upgrade/btn.png");
        this.damageIcon = assets.getTexture("Jungle-GUI-PNG/PNG/upgrade/star.png");
        this.speedIcon = assets.getTexture("Jungle-GUI-PNG/PNG/upgrade/time.png");

        float topBarHeight = 68f;
        this.topBar = new Rectangle(0f, screenHeight - topBarHeight, screenWidth, topBarHeight);
        float panelWidth = Math.min(screenWidth * 0.48f, 420f);
        float panelHeight = screenHeight * 0.6f;
        float panelX = (screenWidth - panelWidth) / 2f;
        float panelY = (screenHeight - panelHeight) / 2f;
        this.menuPanel = new Rectangle(panelX, panelY, panelWidth, panelHeight);

        float menuButtonWidth = panelWidth - 96f;
        float menuButtonHeight = 76f;
        float menuButtonX = menuPanel.x + (menuPanel.width - menuButtonWidth) / 2f;
        float startY = menuPanel.y + menuPanel.height * 0.16f;
        this.levelButton = new Rectangle(menuButtonX, startY, menuButtonWidth, menuButtonHeight);
        this.backButton = new Rectangle(menuPanel.x + 22f, menuPanel.y + menuPanel.height - 84f, 140f, 68f);

        int idx = 0;
        for (LevelDefinition definition : manager.getLevelDefinitions()) {
            levelOptions.add(new LevelOption(idx++, definition));
        }
        layoutLevelOptions(calculateLevelOptionStartY());

        float rightPanelWidth = Math.min(screenWidth * 0.27f, 250f);
        float rightPanelX = screenWidth - rightPanelWidth - 20f;
        float statsHeight = Math.min(screenHeight * 0.26f, 230f);
        float statsY = topBar.y - statsHeight - 18f;
        this.towerStatsPanel = new Rectangle(rightPanelX, statsY, rightPanelWidth, statsHeight);

        float availableShopHeight = statsY - 48f;
        float desiredShopHeight = Math.min(Math.max(screenHeight * 0.4f, 260f), availableShopHeight);
        float shopHeight = Math.max(Math.min(desiredShopHeight, availableShopHeight), 210f);
        this.towerShopPanel = new Rectangle(rightPanelX, 24f, rightPanelWidth, shopHeight);

        float upgradePanelWidth = Math.min(screenWidth * 0.25f, 236f);
        float upgradeSpacing = 16f;
        float upgradeButtonHeight = 82f;
        float upgradePanelHeight = upgradeButtonHeight * 2f + upgradeSpacing * 3f;
        this.upgradeButtonsPanel = new Rectangle(24f, 24f, upgradePanelWidth, upgradePanelHeight);

        float buttonWidth = towerShopPanel.width - 24f;
        float buttonHeight = 78f;
        float buttonX = towerShopPanel.x + 12f;
        float buttonY = towerShopPanel.y + towerShopPanel.height - buttonHeight - 12f;
        for (TowerType type : TowerType.values()) {
            Rectangle bounds = new Rectangle(buttonX, buttonY, buttonWidth, buttonHeight);
            towerButtons.add(new TowerButton(type, bounds));
            buttonY -= buttonHeight + 14f;
            towerTextures.put(type, assets.getTexture(type.getTexturePath()));
        }

        float upgradeButtonWidth = upgradeButtonsPanel.width - 32f;
        float upgradeButtonX = upgradeButtonsPanel.x + 16f;
        float damageButtonY = upgradeButtonsPanel.y + upgradeButtonsPanel.height - upgradeButtonHeight - upgradeSpacing;
        float speedButtonY = damageButtonY - upgradeButtonHeight - upgradeSpacing;
        this.damageUpgradeButton = new Rectangle(upgradeButtonX, damageButtonY, upgradeButtonWidth, upgradeButtonHeight);
        this.speedUpgradeButton = new Rectangle(upgradeButtonX, speedButtonY, upgradeButtonWidth, upgradeButtonHeight);
        this.upgradeButtons = new UpgradeButton[] {
            new UpgradeButton(TowerUpgradeType.DAMAGE, damageUpgradeButton),
            new UpgradeButton(TowerUpgradeType.SPEED, speedUpgradeButton)
        };

        this.digitFont = new DigitFont(assets);
    }

    public void render(SpriteBatch batch) {
        if (manager.isMenu()) {
            renderMenu(batch);
        } else {
            renderInGame(batch);
        }
    }

    private void renderMenu(SpriteBatch batch) {
        batch.setColor(1f, 1f, 1f, 1f);
        batch.draw(menuBackground, 0f, 0f, screenWidth, screenHeight);

        if (menuScreen == MenuScreen.MAIN) {
            renderMainMenuContent(batch);
        } else {
            renderLevelMenuContent(batch);
        }
    }

    private void renderMainMenuContent(SpriteBatch batch) {
        float logoWidth = Math.min(menuPanel.width, screenWidth * 0.95f);
        float logoHeight = logoWidth * (menuLogo.getHeight() / (float) menuLogo.getWidth());
        float maxLogoHeight = menuPanel.height * 0.55f;
        if (logoHeight > maxLogoHeight) {
            float scale = maxLogoHeight / logoHeight;
            logoHeight *= scale;
            logoWidth *= scale;
        }
        float logoX = menuPanel.x + (menuPanel.width - logoWidth) / 2f;
        float logoY = menuPanel.y + menuPanel.height - logoHeight - 2f;
        Rectangle glow = new Rectangle(logoX - 14f, logoY - 14f, logoWidth + 28f, logoHeight + 28f);
        drawRect(batch, glow, 1f, 1f, 1f, 0.22f);
        batch.draw(menuLogo, logoX, logoY, logoWidth, logoHeight);

        float originalScaleX = font.getData().scaleX;
        float originalScaleY = font.getData().scaleY;

        font.getData().setScale(1.35f);
        boolean highlightLevel = manager.getMode() == GameMode.LEVEL || menuScreen == MenuScreen.LEVELS;
        drawMenuButton(batch, levelButton, "Level Mode", levelIcon, highlightLevel);

        font.getData().setScale(1.05f);
        font.draw(batch, modeLabel, menuPanel.x + 36f, levelButton.y + levelButton.height + 36f);
        font.draw(batch, stateLabel, menuPanel.x + 36f, menuPanel.y + 46f);

        font.getData().setScale(originalScaleX, originalScaleY);
    }

    private void renderLevelMenuContent(SpriteBatch batch) {
        float headingHeight = 56f;
        float headingMarginX = 34f;
        float headingX = menuPanel.x + headingMarginX;
        float headingY = backButton.y - headingHeight - 14f;
        Rectangle headingBox = new Rectangle(headingX, headingY, menuPanel.width - headingMarginX * 2f, headingHeight);
        drawRect(batch, headingBox, 0.92f, 0.98f, 0.83f, 0.9f);
        Rectangle headingInner = new Rectangle(headingBox.x + 6f, headingBox.y + 6f, headingBox.width - 12f, headingBox.height - 12f);
        drawRect(batch, headingInner, 0.33f, 0.62f, 0.28f, 0.92f);

        float optionStartY = headingBox.y - 24f;
        layoutLevelOptions(optionStartY);

        float originalScaleX = font.getData().scaleX;
        float originalScaleY = font.getData().scaleY;

        font.getData().setScale(1.2f);
        drawMenuButton(batch, backButton, "Back", backIcon, false);

        font.getData().setScale(1.45f);
        glyphLayout.setText(font, "Select Level");
        float headingTextX = headingInner.x + Math.max(0f, (headingInner.width - glyphLayout.width) / 2f);
        float headingTextY = headingInner.y + headingInner.height / 2f + 18f;
        font.draw(batch, glyphLayout, headingTextX, headingTextY);

        for (LevelOption option : levelOptions) {
            drawLevelOption(batch, option);
        }

        font.getData().setScale(originalScaleX, originalScaleY);
    }

    private void renderInGame(SpriteBatch batch) {
        renderTopBar(batch);
        renderTowerShop(batch);
        renderTowerStatsPanel(batch);
        renderUpgradeButtonsPanel(batch);
    }

    private void renderTopBar(SpriteBatch batch) {
        drawRect(batch, topBar, 0f, 0f, 0f, 0.6f);
        float iconSize = topBar.height - 18f;
        float heartX = topBar.x + 22f;
        float heartY = topBar.y + topBar.height - 9f;
        batch.draw(heartIcon, heartX, heartY - iconSize, iconSize, iconSize);
        float livesTextX = heartX + iconSize + 12f;
        float numberHeight = iconSize * 0.82f;
        String livesText = Integer.toString(lives);
        digitFont.draw(batch, livesText, livesTextX, heartY, numberHeight);

        float cashIconSize = iconSize;
        float cashX = livesTextX + digitFont.width(livesText, numberHeight) + 48f;
        batch.draw(cashIcon, cashX, heartY - cashIconSize, cashIconSize, cashIconSize);
        float currencyTextX = cashX + cashIconSize + 12f;
        String currencyText = Integer.toString(currency);
        digitFont.draw(batch, currencyText, currencyTextX, heartY, numberHeight);

        float barCenterY = topBar.y + topBar.height - 12f;
        float waveLabelX = screenWidth * 0.43f;
        font.getData().setScale(1.1f);
        font.draw(batch, "Wave", waveLabelX, barCenterY);
        float waveNumberX = waveLabelX + 78f;
        String waveValue = Integer.toString(wave);
        digitFont.draw(batch, waveValue, waveNumberX, heartY, numberHeight);
        if (manager.getMode() == GameMode.LEVEL && manager.getTargetWaveCount() > 0) {
            float currentWidth = digitFont.width(waveValue, numberHeight);
            font.getData().setScale(1f);
            font.draw(batch, "/", waveNumberX + currentWidth + 6f, barCenterY);
            float targetX = waveNumberX + currentWidth + 20f;
            digitFont.draw(batch, Integer.toString(manager.getTargetWaveCount()), targetX, heartY, numberHeight);
        }

        float scoreLabelX = screenWidth * 0.68f;
        font.getData().setScale(1.1f);
        font.draw(batch, "Score", scoreLabelX, barCenterY);
        float scoreNumberX = scoreLabelX + 100f;
        digitFont.draw(batch, Integer.toString(score), scoreNumberX, heartY, numberHeight);

        font.getData().setScale(1f);

        // Draw status text (wave/upgrade messages) in a safe region so it never overlaps the
        // left counters (lives/cash) nor the Wave section.
        float leftEdge = currencyTextX + digitFont.width(currencyText, numberHeight) + 24f;
        float rightEdge = waveLabelX - 18f;
        float statusY = topBar.y + 26f;
        if (stateLabel != null && !stateLabel.isBlank() && rightEdge > leftEdge + 40f) {
            float originalScaleX = font.getData().scaleX;
            float originalScaleY = font.getData().scaleY;

            float scale = 1f;
            font.getData().setScale(scale);
            glyphLayout.setText(font, stateLabel);
            float available = rightEdge - leftEdge;
            if (glyphLayout.width > available) {
                scale = Math.max(0.75f, available / glyphLayout.width);
                font.getData().setScale(scale);
                glyphLayout.setText(font, stateLabel);
            }
            float statusX = leftEdge + Math.max(0f, (available - glyphLayout.width) / 2f);
            font.draw(batch, glyphLayout, statusX, statusY);

            font.getData().setScale(originalScaleX, originalScaleY);
        }
    }

    private void renderTowerShop(SpriteBatch batch) {
        drawRect(batch, towerShopPanel, 0f, 0f, 0f, 0.58f);
        float headerY = towerShopPanel.y + towerShopPanel.height - 18f;
        font.getData().setScale(1.05f);
        font.draw(batch, "Towers", towerShopPanel.x + 18f, headerY);
        font.getData().setScale(1f);

        for (TowerButton button : towerButtons) {
            drawTowerShopButton(batch, button);
        }
    }

    private void drawTowerShopButton(SpriteBatch batch, TowerButton button) {
        boolean selected = manager.getSelectedTowerType() == button.type;
        Rectangle bounds = button.bounds;
        float alpha = selected ? 0.95f : 0.78f;
        drawRect(batch, bounds, 0.2f, 0.3f, 0.2f, alpha);
        Rectangle inner = new Rectangle(bounds.x + 6f, bounds.y + 6f, bounds.width - 12f, bounds.height - 12f);
        drawRect(batch, inner, selected ? 0.46f : 0.35f, 0.6f, 0.28f, 0.95f);
        Texture icon = towerTextures.get(button.type);
        if (icon != null) {
            float iconSize = inner.height - 16f;
            batch.draw(icon, inner.x + 10f, inner.y + 8f, iconSize, iconSize);
        }
        float textAreaX = inner.x + inner.height + 12f;
        float textAreaWidth = inner.width - (inner.height + 24f);

        String displayName = button.type.getDisplayName();
        font.getData().setScale(1.08f);
        glyphLayout.setText(font, displayName);
        float nameX = textAreaX + Math.max(0f, (textAreaWidth - glyphLayout.width) / 2f) - 18f;
        nameX = Math.max(textAreaX, nameX);
        float nameY = inner.y + inner.height - 14f;
        font.draw(batch, glyphLayout, nameX, nameY);

        // Bottom area: digits only (keep it clean and non-overlapping).
        float contentLeft = textAreaX;
        float contentRight = inner.x + inner.width - 12f;

        float costHeight = inner.height * 0.46f;
        String costText = Integer.toString(button.type.getCost());
        float costWidth = digitFont.width(costText, costHeight);
        float costX = Math.max(contentLeft + 8f, contentRight - costWidth);
        float costTopY = inner.y + 10f + costHeight;
        digitFont.draw(batch, costText, costX, costTopY, costHeight);
        font.getData().setScale(1f);
    }

    private void renderTowerStatsPanel(SpriteBatch batch) {
        batch.draw(upgradePanelBg, towerStatsPanel.x, towerStatsPanel.y, towerStatsPanel.width, towerStatsPanel.height);
        batch.draw(upgradePanelTable, towerStatsPanel.x, towerStatsPanel.y, towerStatsPanel.width, towerStatsPanel.height);

        font.getData().setScale(1.05f);
        font.draw(batch, "Tower Stats", towerStatsPanel.x + 32f, towerStatsPanel.y + towerStatsPanel.height - 18f);
        font.getData().setScale(1f);

        Tower selected = manager.getSelectedTower();
        if (selected == null) {
            font.getData().setScale(1.05f);
            font.draw(batch, "Select a tower", towerStatsPanel.x + 32f, towerStatsPanel.y + towerStatsPanel.height - 36f);
            font.getData().setScale(0.95f);
            font.draw(batch, "Tap a tower to view stats", towerStatsPanel.x + 32f, towerStatsPanel.y + towerStatsPanel.height - 66f);
            font.getData().setScale(1f);
            return;
        }

        Texture towerIcon = towerTextures.get(selected.getType());
        float iconSize = Math.min(96f, towerStatsPanel.width * 0.45f);
        float iconX = towerStatsPanel.x + 24f;
        float iconY = towerStatsPanel.y + towerStatsPanel.height - 32f;
        if (towerIcon != null) {
            batch.draw(towerIcon, iconX, iconY - iconSize, iconSize, iconSize);
        }

        float textX = iconX + iconSize + 18f;
        font.getData().setScale(1.1f);
        font.draw(batch, selected.getType().getDisplayName(), textX, iconY - 6f);
        font.getData().setScale(0.95f);
        font.draw(batch, "Mode: " + selected.getTargetModeLabel(), textX, iconY - 34f);
        font.draw(batch, "Damage " + Math.round(selected.getDamage()), textX, iconY - 58f);
        font.draw(batch, "Speed " + String.format(java.util.Locale.US, "%.2f", selected.getFireRate()), textX, iconY - 82f);
        font.getData().setScale(1f);
    }

    private void renderUpgradeButtonsPanel(SpriteBatch batch) {
        batch.draw(upgradePanelBg, upgradeButtonsPanel.x, upgradeButtonsPanel.y, upgradeButtonsPanel.width, upgradeButtonsPanel.height);
        batch.draw(upgradePanelTable, upgradeButtonsPanel.x, upgradeButtonsPanel.y, upgradeButtonsPanel.width, upgradeButtonsPanel.height);

        font.getData().setScale(1.05f);
        font.draw(batch, "Upgrades", upgradeButtonsPanel.x + 26f, upgradeButtonsPanel.y + upgradeButtonsPanel.height - 18f);

        Tower selected = manager.getSelectedTower();
        if (selected == null) {
            font.getData().setScale(0.95f);
            font.draw(batch, "Select a tower to upgrade", upgradeButtonsPanel.x + 26f, upgradeButtonsPanel.y + upgradeButtonsPanel.height - 40f);
            font.getData().setScale(1f);
            return;
        }

        font.getData().setScale(1f);
        for (UpgradeButton button : upgradeButtons) {
            renderUpgradeButton(batch, button, selected);
        }
    }

    private void renderUpgradeButton(SpriteBatch batch, UpgradeButton button, Tower selected) {
        Rectangle bounds = button.bounds;
        batch.draw(upgradeButtonTexture, bounds.x, bounds.y, bounds.width, bounds.height);

        Texture icon = button.type == TowerUpgradeType.DAMAGE ? damageIcon : speedIcon;
        float iconSize = bounds.height * 0.6f;
        float iconX = bounds.x + 18f;
        float iconY = bounds.y + (bounds.height - iconSize) / 2f;
        batch.draw(icon, iconX, iconY, iconSize, iconSize);

        int level = selected.getUpgradeLevel(button.type);
        boolean maxed = level >= TowerUpgradeType.MAX_LEVEL;
        int cost = selected.getUpgradeCost(button.type);
        boolean affordable = manager.getCurrency() >= cost;

        String label = button.type == TowerUpgradeType.DAMAGE ? "Damage" : "Speed";
        font.getData().setScale(1.05f);
        font.draw(batch, label, iconX + iconSize + 18f, bounds.y + bounds.height - 18f);

        if (maxed) {
            drawRect(batch, bounds, 0f, 0f, 0f, 0.35f);
            font.getData().setScale(0.92f);
            font.draw(batch, "Maxed", iconX + iconSize + 18f, bounds.y + 32f);
        } else {
            if (!affordable) {
                drawRect(batch, bounds, 0f, 0f, 0f, 0.25f);
            }
            float textHeight = bounds.height * 0.32f;
            float padding = 14f;
            String costText = Integer.toString(cost);
            float costWidth = digitFont.width(costText, textHeight);
            float costX = bounds.x + bounds.width - padding - costWidth;
            float costTopY = bounds.y + padding + textHeight;
            digitFont.draw(batch, costText, costX, costTopY, textHeight);
        }

        font.getData().setScale(1f);
    }

    private void layoutLevelOptions(float optionY) {
        float optionWidth = menuPanel.width - 48f;
        float optionHeight = 74f;
        float spacing = 14f;
        float optionX = menuPanel.x + 24f;
        if (levelOptions.isEmpty()) {
            return;
        }
        float topLimit = backButton.y - 10f;
        optionY = Math.min(optionY, topLimit - optionHeight);
        for (LevelOption option : levelOptions) {
            option.bounds.set(optionX, optionY, optionWidth, optionHeight);
            optionY -= optionHeight + spacing;
        }
    }

    private float calculateLevelOptionStartY() {
        return backButton.y - 110f;
    }

    private void drawMenuButton(SpriteBatch batch, Rectangle bounds, String label, Texture icon, boolean highlighted) {
        float outerAlpha = highlighted ? 0.95f : 0.82f;
        drawRect(batch, bounds, 0.92f, 0.98f, 0.83f, outerAlpha);
        Rectangle inner = new Rectangle(bounds.x + 6f, bounds.y + 6f, bounds.width - 12f, bounds.height - 12f);
        float innerGreen = highlighted ? 0.45f : 0.36f;
        drawRect(batch, inner, innerGreen, 0.68f, 0.32f, 0.96f);
        float iconSize = inner.height * 0.6f;
        float iconX = inner.x + 18f;
        float iconY = inner.y + (inner.height - iconSize) / 2f;
        if (icon != null) {
            batch.draw(icon, iconX, iconY, iconSize, iconSize);
        }
        float textX = icon != null ? iconX + iconSize + 22f : inner.x + 20f;
        float textY = inner.y + inner.height / 2f + 18f;
        font.draw(batch, label, textX, textY);
    }

    private void drawLevelOption(SpriteBatch batch, LevelOption option) {
        Rectangle bounds = option.bounds;
        Rectangle outer = new Rectangle(bounds.x, bounds.y, bounds.width, bounds.height);
        drawRect(batch, outer, 0.92f, 0.98f, 0.83f, 0.88f);
        Rectangle inner = new Rectangle(bounds.x + 6f, bounds.y + 6f, bounds.width - 12f, bounds.height - 12f);
        drawRect(batch, inner, 0.33f, 0.62f, 0.28f, 0.95f);

        float iconSize = inner.height * 0.52f;
        float iconX = inner.x + 18f;
        float iconY = inner.y + (inner.height - iconSize) / 2f;
        batch.draw(levelIcon, iconX, iconY, iconSize, iconSize);

        float textX = iconX + iconSize + 20f;
        float originalScaleX = font.getData().scaleX;
        float originalScaleY = font.getData().scaleY;

        font.getData().setScale(1.05f);
        float titleY = inner.y + inner.height - 14f;
        LevelDefinition def = option.definition;
        font.draw(batch, (option.index + 1) + ". " + def.getName(), textX, titleY);

        font.getData().setScale(0.9f);
        String details = def.getTotalWaves() + " waves  -  Speed x" + def.getSpeedMultiplier() + "  -  Health x" + def.getHealthMultiplier();
        font.draw(batch, details, textX, inner.y + 28f);

        font.getData().setScale(originalScaleX, originalScaleY);
    }

    private void drawRect(SpriteBatch batch, Rectangle rect, float r, float g, float b, float a) {
        batch.setColor(r, g, b, a);
        batch.draw(pixel, rect.x, rect.y, rect.width, rect.height);
        batch.setColor(1f, 1f, 1f, 1f);
    }

    public boolean handleTouchScreen(int screenX, int screenY) {
        float uiX = screenX;
        float uiY = screenToUiY(screenY);

        if (manager.isMenu()) {
            if (menuScreen == MenuScreen.MAIN) {
                if (levelButton.contains(uiX, uiY)) {
                    menuScreen = MenuScreen.LEVELS;
                    return true;
                }
            } else if (menuScreen == MenuScreen.LEVELS) {
                layoutLevelOptions(calculateLevelOptionStartY());
                if (backButton.contains(uiX, uiY)) {
                    menuScreen = MenuScreen.MAIN;
                    return true;
                }
                for (LevelOption option : levelOptions) {
                    if (option.bounds.contains(uiX, uiY)) {
                        menuScreen = MenuScreen.MAIN;
                        manager.startLevelCampaign(option.index);
                        return true;
                    }
                }
            }
            return false;
        }

        if (upgradeButtonsPanel.contains(uiX, uiY)) {
            Tower selected = manager.getSelectedTower();
            if (selected != null) {
                for (UpgradeButton button : upgradeButtons) {
                    if (button.bounds.contains(uiX, uiY)) {
                        manager.queueUpgradeSelectedTower(button.type);
                        return true;
                    }
                }
            }
        }

        if (towerShopPanel.contains(uiX, uiY)) {
            for (TowerButton button : towerButtons) {
                if (button.bounds.contains(uiX, uiY)) {
                    manager.selectTowerType(button.type);
                    return true;
                }
            }
        }

        return false;
    }

    private float screenToUiY(int screenY) {
        return screenHeight - screenY;
    }

    @Override
    public void onNotify(GameEvent event) {
        Map<String, Object> payload = new HashMap<>(event.getPayload());
        GameEventType type = event.getType();
        if (type == GameEventType.SCORE_CHANGED) {
            score = (Integer) payload.getOrDefault("score", score);
        } else if (type == GameEventType.LIVES_CHANGED) {
            lives = (Integer) payload.getOrDefault("lives", lives);
        } else if (type == GameEventType.WAVE_STARTED) {
            wave = (Integer) payload.getOrDefault("wave", wave);
            stateLabel = "Wave " + wave;
        } else if (type == GameEventType.WAVE_COMPLETED) {
            stateLabel = "Wave " + wave + " cleared!";
        } else if (type == GameEventType.STATE_CHANGED) {
            stateLabel = (String) payload.getOrDefault("label", stateLabel);
        } else if (type == GameEventType.CURRENCY_CHANGED) {
            currency = (Integer) payload.getOrDefault("currency", currency);
        } else if (type == GameEventType.MODE_SELECTED) {
            modeLabel = (String) payload.getOrDefault("label", modeLabel);
            if (manager.isMenu()) {
                menuScreen = MenuScreen.MAIN;
            }
        } else if (type == GameEventType.TOWER_UPGRADED) {
            String upgradeType = (String) payload.get("upgradeType");
            Integer level = (Integer) payload.get("level");
            String towerName = (String) payload.get("towerName");
            if (towerName == null || towerName.isBlank()) {
                towerName = (String) payload.get("tower");
            }
            if (upgradeType != null && level != null) {
                String upgradeLabel = upgradeType.equals("DAMAGE") ? "Damage" : "Speed";
                if (towerName != null && !towerName.isBlank()) {
                    stateLabel = towerName + " " + upgradeLabel + " Lv" + level;
                } else {
                    stateLabel = upgradeLabel + " upgrade Lv" + level;
                }
            }
        }
    }

    public void dispose() {
        font.dispose();
        pixel.dispose();
    }

    private static class LevelOption {
        private final int index;
        private final LevelDefinition definition;
        private final Rectangle bounds;

        private LevelOption(int index, LevelDefinition definition) {
            this.index = index;
            this.definition = definition;
            this.bounds = new Rectangle();
        }
    }

    private static class TowerButton {
        private final TowerType type;
        private final Rectangle bounds;

        private TowerButton(TowerType type, Rectangle bounds) {
            this.type = type;
            this.bounds = bounds;
        }
    }

    private static class UpgradeButton {
        private final TowerUpgradeType type;
        private final Rectangle bounds;

        private UpgradeButton(TowerUpgradeType type, Rectangle bounds) {
            this.type = type;
            this.bounds = bounds;
        }
    }

    private static class DigitFont {
        private final Map<Character, Texture> glyphs = new HashMap<>();

        private DigitFont(GameAssetManager assets) {
            for (char c = '0'; c <= '9'; c++) {
                glyphs.put(c, assets.getTexture("Jungle-GUI-PNG/PNG/bubble/" + c + ".png"));
            }
        }

        void draw(SpriteBatch batch, String value, float x, float topY, float targetHeight) {
            if (value == null || value.isEmpty()) {
                return;
            }
            float cursor = x;
            float spacing = targetHeight * 0.08f;
            for (int i = 0; i < value.length(); i++) {
                char c = value.charAt(i);
                Texture glyph = glyphs.get(c);
                if (glyph == null) {
                    cursor += targetHeight * 0.4f;
                    continue;
                }
                float scale = targetHeight / glyph.getHeight();
                float width = glyph.getWidth() * scale;
                batch.draw(glyph, cursor, topY - targetHeight, width, targetHeight);
                cursor += width + spacing;
            }
        }

        float width(String value, float targetHeight) {
            if (value == null || value.isEmpty()) {
                return 0f;
            }
            float total = 0f;
            float spacing = targetHeight * 0.08f;
            for (int i = 0; i < value.length(); i++) {
                char c = value.charAt(i);
                Texture glyph = glyphs.get(c);
                if (glyph == null) {
                    total += targetHeight * 0.4f;
                    continue;
                }
                float scale = targetHeight / glyph.getHeight();
                total += glyph.getWidth() * scale;
                if (i < value.length() - 1) {
                    total += spacing;
                }
            }
            return total;
        }
    }
}
