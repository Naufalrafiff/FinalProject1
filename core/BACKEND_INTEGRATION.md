# Backend integration (libGDX core)

## JWT token (cara dapat token)

Token JWT **tidak digenerate di game secara lokal**. Token dibuat oleh backend saat login:

- `POST /api/auth/login` body: `{ "username": "alice", "password": "secret123" }`
- Response: `{ "token": "<JWT>" }`

Di game, token disimpan otomatis ke Preferences setelah login sukses.

## Base URL backend

Default base URL: `http://localhost:8081`

Kamu bisa ubah runtime:

- `GameManager.getInstance().setBackendBaseUrl("http://<ip>:8081");`

## Panggilan dari game

GameManager expose method untuk UI / input:

- `registerUser(username, password, callback)`
- `loginUser(username, password, callback)`
- `logoutUser()`

Contoh:

```java
GameManager gm = GameManager.getInstance();

gm.registerUser("alice", "secret123", new NetworkCallback<>() {
    @Override public void onSuccess(Void result) {
        gm.announceStateLabel("Register OK");
    }
    @Override public void onError(String message) {
        gm.announceStateLabel("Register gagal: " + message);
    }
});

gm.loginUser("alice", "secret123", new NetworkCallback<>() {
    @Override public void onSuccess(Void result) {
        gm.announceStateLabel("Login OK: " + gm.getLoggedInUsername());
    }
    @Override public void onError(String message) {
        gm.announceStateLabel("Login gagal: " + message);
    }
});
```

## Auto-submit score

Saat player **Defeat** atau **Level completed**, game akan memanggil submit score otomatis bila sudah login.

Endpoint:
- `POST /api/scores` dengan header `Authorization: Bearer <JWT>`

Notes:
- Kalau belum login, score tidak dikirim.
- Kalau request gagal, error dicatat via `Gdx.app.log`.
