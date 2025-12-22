# Tower Defense Backend (Spring Boot)

## Run

From repo root (Windows):

- `gradlew.bat :backend:bootRun`

Backend starts on `http://localhost:8081`.

## API

### Register
- `POST /api/auth/register`
- Body: `{ "username": "alice", "password": "secret123" }`

### Login
- `POST /api/auth/login`
- Body: `{ "username": "alice", "password": "secret123" }`
- Response: `{ "token": "<JWT>" }`

### Submit score (auth required)
- `POST /api/scores`
- Header: `Authorization: Bearer <JWT>`
- Body: `{ "score": 12345 }`

### My scores (auth required)
- `GET /api/scores/me`

### Leaderboard (public)
- `GET /api/scores/leaderboard`

## Notes
- Configure DB and JWT via environment variables (recommended, especially for production):
	- `DATABASE_URL` (JDBC URL)
	- `DATABASE_USERNAME`
	- `DATABASE_PASSWORD`
	- `APP_JWT_SECRET`
- For local dev, defaults are provided in `backend/src/main/resources/application.properties`.
