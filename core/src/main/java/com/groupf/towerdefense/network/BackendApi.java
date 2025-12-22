package com.groupf.towerdefense.network;

/**
 * Small facade used by gameplay code to access backend auth + score.
 */
public final class BackendApi {
    private final AuthSession session;
    private final BackendClient client;

    public BackendApi(AuthSession session) {
        this.session = session;
        this.client = new BackendClient(session);
    }

    public AuthSession session() {
        return session;
    }

    public void register(String username, String password, NetworkCallback<Void> callback) {
        client.register(username, password, callback);
    }

    public void login(String username, String password, NetworkCallback<Void> callback) {
        client.login(username, password, new NetworkCallback<>() {
            @Override
            public void onSuccess(String token) {
                session.setLogin(username, token);
                callback.onSuccess(null);
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        });
    }

    public void logout() {
        session.clear();
    }

    public void submitScore(int score, NetworkCallback<Void> callback) {
        client.submitScore(score, callback);
    }

    public void getMyScores(NetworkCallback<java.util.List<MyScore>> callback) {
        client.getMyScores(callback);
    }
}
