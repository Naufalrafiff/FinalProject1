package com.groupf.towerdefense.network;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.net.HttpRequestBuilder;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

public final class BackendClient {
    private final AuthSession session;
    private final Json json = new Json();

    public BackendClient(AuthSession session) {
        this.session = session;
    }

    public void register(String username, String password, NetworkCallback<Void> callback) {
        String body = json.toJson(new Credentials(username, password));
        sendJson("POST", "/api/auth/register", body, null,
                (status, responseBody) -> {
                    if (status == 201 || (status >= 200 && status < 300)) {
                        callback.onSuccess(null);
                        return;
                    }
                    String serverMessage = extractServerMessage(responseBody);
                    callback.onError(
                            "Register failed (HTTP " + status + ")"
                                    + (serverMessage.isBlank() ? "" : (": " + serverMessage))
                    );
                },
                callback);
    }

    public void login(String username, String password, NetworkCallback<String> callback) {
        String body = json.toJson(new Credentials(username, password));
        sendJson("POST", "/api/auth/login", body, null,
                (status, responseBody) -> {
                    if (status < 200 || status >= 300) {
                        String serverMessage = extractServerMessage(responseBody);
                        callback.onError(
                                "Login failed (HTTP " + status + ")"
                                        + (serverMessage.isBlank() ? "" : (": " + serverMessage))
                        );
                        return;
                    }

                    try {
                        JsonValue root = new JsonReader().parse(responseBody == null ? "{}" : responseBody);
                        String token = root.getString("token", "");
                        if (token == null || token.isBlank()) {
                            callback.onError("Login failed: token missing");
                            return;
                        }
                        callback.onSuccess(token);
                    } catch (Exception ex) {
                        callback.onError("Login failed: invalid response");
                    }
                },
                callback);
    }

    public void submitScore(int score, NetworkCallback<Void> callback) {
        if (!session.isLoggedIn()) {
            callback.onError("Not logged in");
            return;
        }

        String body = json.toJson(new SubmitScore(score));
        sendJson("POST", "/api/scores", body, session.getToken(),
                status -> {
                    if (status == 201 || (status >= 200 && status < 300)) {
                        callback.onSuccess(null);
                        return;
                    }

                    if (status == 401 || status == 403) {
                        // Token might be expired/invalid (e.g., JWT secret changed). Force re-login.
                        session.clear();
                        callback.onError("Unauthorized (HTTP " + status + ") - please login again");
                        return;
                    }

                    callback.onError("Submit score failed (HTTP " + status + ")");
                },
                callback);
    }

    public void getMyScores(NetworkCallback<List<MyScore>> callback) {
        if (!session.isLoggedIn()) {
            callback.onError("Not logged in");
            return;
        }

        sendJson("GET", "/api/scores/me", null, session.getToken(),
                (status, responseBody) -> {
                    if (status < 200 || status >= 300) {
                        if (status == 401 || status == 403) {
                            session.clear();
                            callback.onError("Unauthorized (HTTP " + status + ") - please login again");
                            return;
                        }
                        callback.onError("Get my scores failed (HTTP " + status + ")");
                        return;
                    }

                    try {
                        JsonValue root = new JsonReader().parse(responseBody == null ? "[]" : responseBody);
                        if (root == null || !root.isArray()) {
                            callback.onError("Get my scores failed: invalid response");
                            return;
                        }

                        List<MyScore> scores = new ArrayList<>();
                        for (JsonValue item = root.child; item != null; item = item.next) {
                            long id = item.getLong("id", 0L);
                            int score = item.getInt("score", 0);
                            String createdAt = item.getString("createdAt", "");
                            scores.add(new MyScore(id, score, createdAt));
                        }

                        callback.onSuccess(scores);
                    } catch (Exception ex) {
                        callback.onError("Get my scores failed: invalid response");
                    }
                },
                callback);
    }

    private void sendJson(
            String method,
            String path,
            String jsonBody,
            String bearerToken,
            StatusHandler statusHandler,
            NetworkCallback<?> callback) {
        sendJson(method, path, jsonBody, bearerToken,
                (status, body) -> statusHandler.handle(status),
                callback);
    }

    private void sendJson(
            String method,
            String path,
            String jsonBody,
            String bearerToken,
            StatusBodyHandler statusHandler,
            NetworkCallback<?> callback) {

        String baseUrl = session.getBaseUrl();
        String url = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) + path : baseUrl + path;

        Net.HttpRequest request = new HttpRequestBuilder()
                .newRequest()
                .method(method)
                .url(url)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .build();

        if (bearerToken != null && !bearerToken.isBlank()) {
            request.setHeader("Authorization", "Bearer " + bearerToken);
        }

        if (jsonBody != null) {
            request.setContent(jsonBody);
        }

        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                int status = httpResponse.getStatus().getStatusCode();
                String responseBody = httpResponse.getResultAsString();
                statusHandler.handle(status, responseBody);
            }

            @Override
            public void failed(Throwable t) {
                Gdx.app.error("BackendClient", "HTTP request failed", t);
                callback.onError("Network error: " + (t == null ? "unknown" : t.getMessage()));
            }

            @Override
            public void cancelled() {
                callback.onError("Request cancelled");
            }
        });
    }

    private String extractServerMessage(String responseBody) {
        if (responseBody == null) {
            return "";
        }
        String trimmed = responseBody.trim();
        if (trimmed.isEmpty()) {
            return "";
        }

        try {
            JsonValue root = new JsonReader().parse(trimmed);
            if (root != null) {
                String error = root.getString("error", "");
                if (error != null && !error.isBlank()) {
                    return error.trim();
                }
                String message = root.getString("message", "");
                if (message != null && !message.isBlank()) {
                    return message.trim();
                }
            }
        } catch (Exception ignored) {
            // Not JSON, fall back to raw snippet.
        }

        if (trimmed.length() > 200) {
            return trimmed.substring(0, 200) + "...";
        }
        return trimmed;
    }

    private record Credentials(String username, String password) {}

    private record SubmitScore(int score) {}

    private interface StatusHandler {
        void handle(int status);
    }

    private interface StatusBodyHandler {
        void handle(int status, String responseBody);
    }
}
