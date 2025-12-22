package com.groupf.towerdefense;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.CopyOnWriteArrayList;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.groupf.towerdefense.assets.GameAssetManager;
import com.groupf.towerdefense.command.GameCommand;
import com.groupf.towerdefense.command.PlaceTowerCommand;
import com.groupf.towerdefense.command.UpgradeTowerCommand;
import com.groupf.towerdefense.entities.Enemy;
import com.groupf.towerdefense.entities.Projectile;
import com.groupf.towerdefense.factory.TowerFactory;
import com.groupf.towerdefense.level.LevelDefinition;
import com.groupf.towerdefense.map.GameMap;
import com.groupf.towerdefense.network.AuthSession;
import com.groupf.towerdefense.network.BackendApi;
import com.groupf.towerdefense.network.MyScore;
import com.groupf.towerdefense.network.NetworkCallback;
import com.groupf.towerdefense.network.NoopCallback;
import com.groupf.towerdefense.observer.GameEvent;
import com.groupf.towerdefense.observer.GameEventType;
import com.groupf.towerdefense.observer.GameObservable;
import com.groupf.towerdefense.observer.GameObserver;
import com.groupf.towerdefense.pool.ProjectilePool;
import com.groupf.towerdefense.state.GameState;
import com.groupf.towerdefense.state.MenuState;
import com.groupf.towerdefense.state.PausedState;
import com.groupf.towerdefense.state.PlayingState;
import com.groupf.towerdefense.tower.Tower;
import com.groupf.towerdefense.tower.TowerType;
import com.groupf.towerdefense.tower.TowerUpgradeType;

public final class GameManager implements GameObservable {
    private static final GameManager INSTANCE = new GameManager();

    private static final long SCORE_SUBMIT_COOLDOWN_MS = 10_000L;

    private final TowerFactory towerFactory = new TowerFactory();
    private final Queue<GameCommand> commandQueue = new ArrayDeque<>();
    private final List<Tower> towers = new ArrayList<>();
    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Projectile> activeProjectiles = new ArrayList<>();
    private final List<GameObserver> observers = new CopyOnWriteArrayList<>();

    private ProjectilePool projectilePool;

    private final GameState menuState = new MenuState();
    private final GameState playingState = new PlayingState();
    private final GameState pausedState = new PausedState();

    private final List<LevelDefinition> levelDefinitions = Arrays.asList(
            new LevelDefinition("Jungle Patrol", 8, 1.0f, 1.0f),
            new LevelDefinition("Temple Siege", 10, 1.2f, 1.3f),
            new LevelDefinition("Obelisk Gauntlet", 12, 1.4f, 1.6f)
    );

    private GameState currentState;
    private GameMap gameMap;

    private GameMode mode = GameMode.NONE;
    private LevelDefinition currentLevel;
    private int currentLevelIndex;

    private int score;
    private int lives;
    private int wave;
    private int currency;

    private int lastSubmittedScore = -1;
    private int lastSubmittedWave = -1;
    private long lastSubmitAttemptMs = 0L;
    private int lastSubmitAttemptScore = -1;
    private int lastSubmitAttemptWave = -1;

    private int targetWaveCount = Integer.MAX_VALUE;
    private float speedMultiplier = 1f;
    private float healthMultiplier = 1f;
    private float endlessDifficultyBonus = 1f;

    private float enemySpawnTimer;
    private int enemiesRemainingToSpawn;
    private boolean waitingForNextWave;
    private float waveCountdown;

    private TowerType selectedTowerType = TowerType.AGIB;
    private Tower selectedTower;

    private AuthSession authSession;
    private BackendApi backendApi;

    private GameManager() {
    }

    public static GameManager getInstance() {
        return INSTANCE;
    }

    public void initialize() {
        GameAssetManager.getInstance().loadAssets();
        GameAssetManager.getInstance().finishLoading();
        gameMap = new GameMap();
        projectilePool = new ProjectilePool(32);

        // Must be created after libGDX App is initialized.
        authSession = new AuthSession();
        backendApi = new BackendApi(authSession);

        // Startup visibility: show whether we have a saved login session.
        // (Do NOT log the token.)
        String user = authSession.getUsername();
        if (user == null || user.isBlank()) {
            user = "<unknown>";
        }
        Gdx.app.log(
                "Backend",
                "Session on start: loggedIn=" + authSession.isLoggedIn()
                        + " username=" + user
                        + " baseUrl=" + authSession.getBaseUrl()
                        + " pendingScore=" + authSession.getPendingScore()
        );

        // If we're not logged in yet, try to sign in automatically using a device-local account.
        ensureAutoSignedIn();

        // If player already has a saved token and a pending score from a previous run,
        // try to upload it immediately.
        flushPendingScoreIfAny();

        changeState(menuState);
    }

    public void resetGame() {
        towers.clear();
        enemies.clear();
        if (projectilePool != null) {
            for (Projectile projectile : activeProjectiles) {
                projectilePool.free(projectile);
            }
        }
        activeProjectiles.clear();
        commandQueue.clear();
        score = 0;
        currency = 350;
        lives = 50;
        wave = 0;
        waitingForNextWave = true;
        waveCountdown = 0f;
        enemiesRemainingToSpawn = 0;
        enemySpawnTimer = 0f;
        selectedTower = null;
        selectedTowerType = TowerType.AGIB;

        lastSubmittedScore = -1;
        lastSubmittedWave = -1;
        lastSubmitAttemptMs = 0L;
        lastSubmitAttemptScore = -1;
        lastSubmitAttemptWave = -1;

        notifyScore();
        notifyCurrency();
        notifyLives();
    }

    public void update(float delta) {
        if (currentState != null) {
            currentState.update(this, delta);
        }
    }

    public void render(SpriteBatch batch) {
        if (currentState != null) {
            currentState.render(this, batch);
        }
    }

    public void renderWorld(SpriteBatch batch) {
        if (gameMap != null) {
            gameMap.render(batch);
        }
        for (Tower tower : towers) {
            tower.render(batch);
        }
        for (Enemy enemy : enemies) {
            enemy.render(batch);
        }
        for (Projectile projectile : activeProjectiles) {
            projectile.render(batch);
        }
    }

    public void dispose() {
        if (gameMap != null) {
            gameMap.dispose();
        }
        GameAssetManager.getInstance().dispose();
    }

    public void updateWorld(float delta) {
        processCommands();
        spawnEnemies(delta);
        updateEnemies(delta);
        updateTowers(delta);
        updateProjectiles(delta);
    }

    private void processCommands() {
        while (!commandQueue.isEmpty()) {
            GameCommand command = commandQueue.poll();
            command.execute();
        }
    }

    private void spawnEnemies(float delta) {
        if (enemiesRemainingToSpawn <= 0) {
            return;
        }
        enemySpawnTimer -= delta;
        if (enemySpawnTimer <= 0f) {
            float baseSpeed = 80f + wave * 12f;
            float baseHealth = 70f + wave * 25f;
            float earlyWaveSpeedFactor = wave <= 1 ? 0.6f : 1f;
            float speed = baseSpeed * speedMultiplier * endlessDifficultyBonus * earlyWaveSpeedFactor;
            float earlyWaveHealthFactor;
            if (wave <= 1) {
                earlyWaveHealthFactor = 0.65f;
            } else if (wave == 2) {
                earlyWaveHealthFactor = 0.8f;
            } else {
                earlyWaveHealthFactor = 1f;
            }
            float health = baseHealth * healthMultiplier * endlessDifficultyBonus * earlyWaveHealthFactor;
            Enemy enemy = new Enemy(getEnemyPath(), speed, health);
            enemies.add(enemy);
            enemiesRemainingToSpawn--;
            enemySpawnTimer = Math.max(0.25f, 1.05f - wave * 0.06f);
        }
    }

    private List<Vector2> getEnemyPath() {
        return gameMap != null ? gameMap.getPath() : List.of(new Vector2(0f, 0f));
    }

    private void updateEnemies(float delta) {
        Iterator<Enemy> iterator = enemies.iterator();
        while (iterator.hasNext()) {
            Enemy enemy = iterator.next();
            enemy.update(delta);
            if (enemy.hasReachedGoal()) {
                iterator.remove();
                lives = Math.max(0, lives - 1);
                notifyLives();
                if (lives <= 0) {
                    handleDefeat();
                    return;
                }
            } else if (enemy.isDead()) {
                iterator.remove();
                score += 10;
                changeCurrency(25);
                notifyScore();
            }
        }

        if (enemiesRemainingToSpawn <= 0 && enemies.isEmpty() && !waitingForNextWave) {
            Map<String, Object> payload = new HashMap<>();
            payload.put("wave", wave);
            notifyEvent(GameEventType.WAVE_COMPLETED, payload);

            // Gameplay checkpoint: store progress while playing (not only at game end).
            submitScoreIfLoggedIn(score, false, "wave_completed");

            if (mode == GameMode.LEVEL && wave >= targetWaveCount) {
                handleLevelCompleted();
            } else {
                waitingForNextWave = true;
                waveCountdown = 4f;
            }
        }
    }

    private void updateTowers(float delta) {
        for (Tower tower : towers) {
            tower.update(delta, enemies, activeProjectiles, projectilePool);
        }
    }

    private void updateProjectiles(float delta) {
        Iterator<Projectile> iterator = activeProjectiles.iterator();
        while (iterator.hasNext()) {
            Projectile projectile = iterator.next();
            projectile.update(delta);
            if (!projectile.isActive()) {
                iterator.remove();
                projectilePool.free(projectile);
            }
        }
    }

    public void updateWaveTimer(float delta) {
        if (!waitingForNextWave) {
            return;
        }
        waveCountdown -= delta;
        if (waveCountdown <= 0f) {
            startWave();
        }
    }

    public void startWaveIfNecessary() {
        if (waitingForNextWave) {
            startWave();
        }
    }

    private void startWave() {
        if (mode == GameMode.LEVEL && wave >= targetWaveCount) {
            handleLevelCompleted();
            return;
        }

        waitingForNextWave = false;
        wave++;

        int baseCount = 6 + wave * 2;
        float densityMultiplier = mode == GameMode.ENDLESS ? 1f + wave * 0.06f : 1f;
        enemiesRemainingToSpawn = Math.max(6, Math.round(baseCount * densityMultiplier));
        enemySpawnTimer = 0.4f;

        endlessDifficultyBonus = mode == GameMode.ENDLESS ? (1f + wave * 0.12f) : 1f;

        Map<String, Object> payload = new HashMap<>();
        payload.put("wave", wave);
        notifyEvent(GameEventType.WAVE_STARTED, payload);

        notifyStateLabel("Wave " + wave + (mode == GameMode.LEVEL ? "/" + targetWaveCount : ""));
    }

    public void changeState(GameState newState) {
        if (currentState == newState) {
            return;
        }
        if (currentState != null) {
            currentState.exit(this);
        }
        currentState = newState;
        if (newState != null) {
            newState.enter(this);
        }
    }

    public void togglePause() {
        if (currentState == playingState) {
            changeState(pausedState);
            notifyStateLabel("Paused");
        } else if (currentState == pausedState) {
            changeState(playingState);
            notifyStateLabel("Wave " + wave);
        }
    }

    public void startLevelCampaign() {
        prepareLevel(0);
    }

    public void startLevelCampaign(int levelIndex) {
        prepareLevel(levelIndex);
    }

    public void startEndlessRun() {
        // If there's any pending score from earlier sessions, try sending it before starting a new run.
        flushPendingScoreIfAny();
        resetGame();
        mode = GameMode.ENDLESS;
        currentLevel = null;
        targetWaveCount = Integer.MAX_VALUE;
        speedMultiplier = 1f;
        healthMultiplier = 1f;
        endlessDifficultyBonus = 1f;
        notifyModeSelection("Endless Survival");
        notifyStateLabel("Survive the onslaught");
        changeState(playingState);
    }

    private void prepareLevel(int index) {
        if (index < 0 || index >= levelDefinitions.size()) {
            return;
        }

        // If there's any pending score from earlier sessions, try sending it before starting a new run.
        flushPendingScoreIfAny();
        resetGame();
        mode = GameMode.LEVEL;
        currentLevelIndex = index;
        currentLevel = levelDefinitions.get(index);
        targetWaveCount = currentLevel.getTotalWaves();
        speedMultiplier = currentLevel.getSpeedMultiplier();
        healthMultiplier = currentLevel.getHealthMultiplier();
        endlessDifficultyBonus = 1f;
        notifyModeSelection("Level " + (index + 1) + ": " + currentLevel.getName());
        notifyStateLabel("Level " + (index + 1) + " - Wave 0/" + targetWaveCount);
        changeState(playingState);
    }

    private void handleLevelCompleted() {
        waitingForNextWave = false;
        submitScoreIfLoggedIn(score, true, "level_completed");
        Map<String, Object> payload = new HashMap<>();
        payload.put("label", "Level " + (currentLevelIndex + 1) + " cleared!");
        notifyEvent(GameEventType.STATE_CHANGED, payload);

        int nextIndex = currentLevelIndex + 1;
        if (nextIndex < levelDefinitions.size()) {
            prepareLevel(nextIndex);
        } else {
            mode = GameMode.NONE;
            notifyModeSelection("Campaign Complete");
            changeState(menuState);
        }
    }

    private void handleDefeat() {
        submitScoreIfLoggedIn(score, true, "defeat");
        mode = GameMode.NONE;
        notifyStateLabel("Defeat! Returning to menu");
        changeState(menuState);
    }

    private void submitScoreIfLoggedIn(int finalScore, boolean force, String reason) {
        if (backendApi == null || authSession == null) {
            return;
        }

        // Fail-safe: for end-of-run submits (defeat/level complete), persist locally first.
        // This protects against the game exiting before async HTTP callbacks run.
        if (force) {
            authSession.recordPendingScoreIfHigher(finalScore, wave);
        }

        // If not logged in yet, keep the pending score and upload after auto-login.
        if (!authSession.isLoggedIn()) {
            return;
        }

        long nowMs = System.currentTimeMillis();
        if (!force) {
            // Avoid spamming: don't retry the exact same wave/score too often.
            boolean sameAttempt = (finalScore == lastSubmitAttemptScore && wave == lastSubmitAttemptWave);
            if (sameAttempt && (nowMs - lastSubmitAttemptMs) < SCORE_SUBMIT_COOLDOWN_MS) {
                return;
            }

            // If we've already successfully submitted this (or a better) checkpoint for this wave, skip.
            if (wave == lastSubmittedWave && finalScore <= lastSubmittedScore) {
                return;
            }
        }

        lastSubmitAttemptMs = nowMs;
        lastSubmitAttemptScore = finalScore;
        lastSubmitAttemptWave = wave;

        backendApi.submitScore(finalScore, new NetworkCallback<>() {
            @Override
            public void onSuccess(Void result) {
                lastSubmittedScore = Math.max(lastSubmittedScore, finalScore);
                lastSubmittedWave = Math.max(lastSubmittedWave, wave);

                int pending = authSession.getPendingScore();
                if (pending >= 0 && finalScore >= pending) {
                    authSession.clearPendingScore();
                }
                Gdx.app.log("Backend", "Score submitted (" + reason + "): " + finalScore + " wave=" + wave);
            }

            @Override
            public void onError(String message) {
                Gdx.app.log("Backend", "Score submit failed (" + reason + "): " + message);

                // Store best score locally so we can retry later (e.g., after re-login).
                authSession.recordPendingScoreIfHigher(finalScore, wave);
            }
        });
    }

    private void flushPendingScoreIfAny() {
        if (authSession == null || backendApi == null || !authSession.isLoggedIn()) {
            return;
        }

        int pendingScore = authSession.getPendingScore();
        if (pendingScore < 0) {
            return;
        }

        int pendingWave = authSession.getPendingWave();
        Gdx.app.log("Backend", "Retrying pending score: score=" + pendingScore + " wave=" + pendingWave);

        // Force submit so it won't be skipped by checkpoint rate limiting.
        submitScoreIfLoggedIn(pendingScore, true, "pending_retry");
    }

    private void ensureAutoSignedIn() {
        ensureAutoSignedIn(false);
    }

    private void ensureAutoSignedIn(boolean hasRetried) {
        if (backendApi == null || authSession == null) {
            return;
        }
        if (authSession.isLoggedIn()) {
            return;
        }

        String autoUsername = authSession.getOrCreateAutoUsername();
        String autoPassword = authSession.getOrCreateAutoPassword();

        Gdx.app.log("Backend", "Auto-register attempt username=" + autoUsername);
        backendApi.register(autoUsername, autoPassword, new NetworkCallback<>() {
            @Override
            public void onSuccess(Void result) {
                Gdx.app.log("Backend", "Auto-register success; logging in username=" + autoUsername);
                backendApi.login(autoUsername, autoPassword, new NetworkCallback<>() {
                    @Override
                    public void onSuccess(Void result) {
                        Gdx.app.log("Backend", "Auto-login success username=" + autoUsername);
                        flushPendingScoreIfAny();
                    }

                    @Override
                    public void onError(String message) {
                        Gdx.app.log("Backend", "Auto-login after register failed: " + message);
                        if (!hasRetried) {
                            Gdx.app.log("Backend", "Resetting auto credentials and retrying once");
                            authSession.resetAutoCredentials();
                            ensureAutoSignedIn(true);
                        }
                    }
                });
            }

            @Override
            public void onError(String message) {
                // If username already exists, register will fail; then we try login.
                Gdx.app.log("Backend", "Auto-register failed; trying auto-login: " + message);
                backendApi.login(autoUsername, autoPassword, new NetworkCallback<>() {
                    @Override
                    public void onSuccess(Void result) {
                        Gdx.app.log("Backend", "Auto-login success username=" + autoUsername);
                        flushPendingScoreIfAny();
                    }

                    @Override
                    public void onError(String message) {
                        Gdx.app.log("Backend", "Auto-login failed: " + message);
                        if (!hasRetried) {
                            Gdx.app.log("Backend", "Auto-login failed; resetting auto credentials and retrying once");
                            authSession.resetAutoCredentials();
                            ensureAutoSignedIn(true);
                        }
                    }
                });
            }
        });
    }

    // --- Backend auth API (UI can call these) ---

    public boolean isLoggedIn() {
        return authSession != null && authSession.isLoggedIn();
    }

    public String getLoggedInUsername() {
        return authSession == null ? "" : authSession.getUsername();
    }

    public String getBackendBaseUrl() {
        return authSession == null ? "" : authSession.getBaseUrl();
    }

    public void setBackendBaseUrl(String baseUrl) {
        if (authSession != null) {
            authSession.setBaseUrl(baseUrl);
        }
    }

    public void registerUser(String username, String password, NetworkCallback<Void> callback) {
        if (backendApi == null) {
            (callback == null ? new NoopCallback<>() : callback).onError("Backend not initialized");
            return;
        }
        backendApi.register(username, password, callback == null ? new NoopCallback<>() : callback);
    }

    public void loginUser(String username, String password, NetworkCallback<Void> callback) {
        if (backendApi == null) {
            (callback == null ? new NoopCallback<>() : callback).onError("Backend not initialized");
            return;
        }
        NetworkCallback<Void> safeCallback = callback == null ? new NoopCallback<>() : callback;
        backendApi.login(username, password, new NetworkCallback<>() {
            @Override
            public void onSuccess(Void result) {
                safeCallback.onSuccess(null);
                flushPendingScoreIfAny();
                logMyScoresToConsole();
            }

            @Override
            public void onError(String message) {
                safeCallback.onError(message);
            }
        });
    }

    public void logMyScoresToConsole() {
        if (backendApi == null || authSession == null || !authSession.isLoggedIn()) {
            Gdx.app.log("Backend", "Not logged in; cannot fetch my scores");
            return;
        }

        backendApi.getMyScores(new NetworkCallback<>() {
            @Override
            public void onSuccess(List<MyScore> result) {
                Gdx.app.log("Backend", "My scores for " + authSession.getUsername() + ": " + (result == null ? 0 : result.size()));
                if (result == null) {
                    return;
                }
                for (MyScore s : result) {
                    Gdx.app.log("Backend", "- score=" + s.score() + " createdAt=" + s.createdAt() + " id=" + s.id());
                }
            }

            @Override
            public void onError(String message) {
                Gdx.app.log("Backend", "Get my scores failed: " + message);
            }
        });
    }

    public void logoutUser() {
        if (backendApi != null) {
            backendApi.logout();
        }
    }

    public void queueCommand(GameCommand command) {
        commandQueue.add(command);
    }

    public void placeTower(TowerType type, Vector2 position) {
        if (!canPlaceTower(position)) {
            return;
        }
        int cost = type.getCost();
        if (currency < cost) {
            return;
        }
        changeCurrency(-cost);
        Tower tower = towerFactory.createTower(type, position.cpy());
        towers.add(tower);
        selectedTower = tower;
        Map<String, Object> payload = new HashMap<>();
        payload.put("tower", type.name() + " - " + tower.getTargetModeLabel());
        payload.put("position", new Vector2(position));
        notifyEvent(GameEventType.TOWER_PLACED, payload);
    }

    private boolean canPlaceTower(Vector2 position) {
        if (gameMap == null) {
            return false;
        }
        if (!gameMap.isInsideBounds(position)) {
            return false;
        }
        if (!gameMap.isBuildable(position)) {
            return false;
        }
        for (Tower tower : towers) {
            if (tower.getPosition().dst(position) < 52f) {
                return false;
            }
        }
        return true;
    }

    public void upgradeTower(Tower tower, TowerUpgradeType upgradeType) {
        if (tower == null) {
            return;
        }
        int cost = tower.getUpgradeCost(upgradeType);
        if (currency < cost) {
            return;
        }
        if (!tower.upgrade(upgradeType)) {
            return;
        }
        changeCurrency(-cost);
        Map<String, Object> payload = new HashMap<>();
        payload.put("tower", tower.getType().name() + " - " + tower.getTargetModeLabel());
        payload.put("towerName", tower.getType().getDisplayName());
        payload.put("mode", tower.getTargetModeLabel());
        payload.put("position", new Vector2(tower.getPosition()));
        payload.put("upgradeType", upgradeType.name());
        payload.put("level", tower.getUpgradeLevel(upgradeType));
        notifyEvent(GameEventType.TOWER_UPGRADED, payload);
    }

    public void selectTowerType(TowerType type) {
        selectedTowerType = type;
    }

    public TowerType getSelectedTowerType() {
        return selectedTowerType;
    }

    public void selectTowerAt(Vector2 position) {
        for (Tower tower : towers) {
            if (tower.getPosition().dst(position) < 36f) {
                selectedTower = tower;
                return;
            }
        }
        selectedTower = null;
    }

    public Tower getSelectedTower() {
        return selectedTower;
    }

    public GameMap getGameMap() {
        return gameMap;
    }

    public List<Tower> getTowers() {
        return towers;
    }

    public List<Enemy> getEnemies() {
        return enemies;
    }

    public int getCurrency() {
        return currency;
    }

    public int getLives() {
        return lives;
    }

    public int getScore() {
        return score;
    }

    public int getWave() {
        return wave;
    }

    public int getTargetWaveCount() {
        return targetWaveCount;
    }

    public GameMode getMode() {
        return mode;
    }

    public LevelDefinition getCurrentLevel() {
        return currentLevel;
    }

    public int getCurrentLevelIndex() {
        return currentLevelIndex;
    }

    public List<LevelDefinition> getLevelDefinitions() {
        return levelDefinitions;
    }

    public boolean isPlaying() {
        return currentState == playingState;
    }

    public boolean isInteractive() {
        return currentState == playingState || currentState == pausedState;
    }

    public boolean isMenu() {
        return currentState == menuState;
    }

    @Override
    public void addObserver(GameObserver observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(GameObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(GameEvent event) {
        for (GameObserver observer : observers) {
            observer.onNotify(event);
        }
    }

    private void notifyEvent(GameEventType type, Map<String, Object> payload) {
        notifyObservers(new GameEvent(type, payload));
    }

    private void notifyScore() {
        Map<String, Object> payload = new HashMap<>();
        payload.put("score", score);
        notifyEvent(GameEventType.SCORE_CHANGED, payload);
    }

    private void notifyLives() {
        Map<String, Object> payload = new HashMap<>();
        payload.put("lives", lives);
        notifyEvent(GameEventType.LIVES_CHANGED, payload);
    }

    private void notifyCurrency() {
        Map<String, Object> payload = new HashMap<>();
        payload.put("currency", currency);
        notifyEvent(GameEventType.CURRENCY_CHANGED, payload);
    }

    private void notifyStateLabel(String label) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("label", label);
        notifyEvent(GameEventType.STATE_CHANGED, payload);
    }

    private void notifyModeSelection(String message) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("label", message);
        notifyEvent(GameEventType.MODE_SELECTED, payload);
    }

    private void changeCurrency(int delta) {
        currency = Math.max(0, currency + delta);
        notifyCurrency();
    }

    public void announceStateLabel(String label) {
        notifyStateLabel(label);
    }

    public void announceModeMessage(String label) {
        notifyModeSelection(label);
    }

    public void queuePlaceTowerCommand(Vector2 location) {
        if (!isInteractive()) {
            return;
        }
        queueCommand(new PlaceTowerCommand(selectedTowerType, location));
    }

    public void queueUpgradeSelectedTower(TowerUpgradeType upgradeType) {
        if (selectedTower != null) {
            queueCommand(new UpgradeTowerCommand(selectedTower, upgradeType));
        }
    }

    public void handleTowerTargetCycle() {
        if (selectedTower != null) {
            selectedTower.cycleTargetMode();
            Map<String, Object> payload = new HashMap<>();
            payload.put("tower", selectedTower.getType().name() + " - " + selectedTower.getTargetModeLabel());
            payload.put("position", new Vector2(selectedTower.getPosition()));
            notifyEvent(GameEventType.TOWER_PLACED, payload);
        }
    }
}
