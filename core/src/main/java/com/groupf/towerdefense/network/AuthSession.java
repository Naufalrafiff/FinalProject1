package com.groupf.towerdefense.network;

import java.util.UUID;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;

public final class AuthSession {
    private static final String PREFS_NAME = "towerdefense.backend";
    private static final String KEY_TOKEN = "jwtToken";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_BASE_URL = "baseUrl";

    // Auto-account (device/local) credentials so the game can sign in on startup.
    // This is intentionally separate from the normal username field.
    private static final String KEY_AUTO_USERNAME = "autoUsername";
    private static final String KEY_AUTO_PASSWORD = "autoPassword";

    private static final String KEY_PENDING_SCORE = "pendingScore";
    private static final String KEY_PENDING_WAVE = "pendingWave";

    private final Preferences prefs;

    private String token;
    private String username;

    public AuthSession() {
        this.prefs = Gdx.app.getPreferences(PREFS_NAME);
        refreshFromPrefs();
    }

    private void refreshFromPrefs() {
        // Keep in-memory state in sync with persistent Preferences.
        // This prevents issues where the game doesn't "recognize" login state
        // if a token was saved earlier or by another component.
        this.token = prefs.getString(KEY_TOKEN, "");
        this.username = prefs.getString(KEY_USERNAME, "");
    }

    public boolean isLoggedIn() {
        refreshFromPrefs();
        return token != null && !token.isBlank();
    }

    public String getToken() {
        refreshFromPrefs();
        return token;
    }

    public String getUsername() {
        refreshFromPrefs();
        return username;
    }

    public void setLogin(String username, String token) {
        this.username = username == null ? "" : username;
        this.token = token == null ? "" : token;
        prefs.putString(KEY_USERNAME, this.username);
        prefs.putString(KEY_TOKEN, this.token);
        prefs.flush();
        refreshFromPrefs();
    }

    public void clear() {
        this.username = "";
        this.token = "";
        prefs.remove(KEY_USERNAME);
        prefs.remove(KEY_TOKEN);
        prefs.flush();
        refreshFromPrefs();
    }

    public int getPendingScore() {
        return prefs.getInteger(KEY_PENDING_SCORE, -1);
    }

    public int getPendingWave() {
        return prefs.getInteger(KEY_PENDING_WAVE, -1);
    }

    public void recordPendingScoreIfHigher(int score, int wave) {
        if (score < 0) {
            return;
        }
        int current = getPendingScore();
        if (score > current) {
            prefs.putInteger(KEY_PENDING_SCORE, score);
            prefs.putInteger(KEY_PENDING_WAVE, wave);
            prefs.flush();
        }
    }

    public void clearPendingScore() {
        prefs.remove(KEY_PENDING_SCORE);
        prefs.remove(KEY_PENDING_WAVE);
        prefs.flush();
    }

    public String getBaseUrl() {
        return prefs.getString(KEY_BASE_URL, "http://localhost:8081");
    }

    public void setBaseUrl(String baseUrl) {
        if (baseUrl == null) {
            return;
        }
        prefs.putString(KEY_BASE_URL, baseUrl);
        prefs.flush();
    }

    public String getOrCreateAutoUsername() {
        String existing = prefs.getString(KEY_AUTO_USERNAME, "").trim();
        if (!existing.isBlank()) {
            return existing;
        }

        // Generate a stable, unique username for this device.
        String generated = "player_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        prefs.putString(KEY_AUTO_USERNAME, generated);
        prefs.flush();
        return generated;
    }

    public String getOrCreateAutoPassword() {
        String existing = prefs.getString(KEY_AUTO_PASSWORD, "");
        if (existing != null && !existing.isBlank()) {
            return existing;
        }

        // Random local password (not shown in logs/UI). Stored only to re-login automatically.
        String generated = UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", "");
        prefs.putString(KEY_AUTO_PASSWORD, generated);
        prefs.flush();
        return generated;
    }

    public void resetAutoCredentials() {
        prefs.remove(KEY_AUTO_USERNAME);
        prefs.remove(KEY_AUTO_PASSWORD);
        prefs.flush();
    }
}
