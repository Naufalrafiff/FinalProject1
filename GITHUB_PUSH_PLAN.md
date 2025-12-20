# TowerDefense – 4-Stage GitHub Push Plan (Multi-Person)

This guide explains a simple **4-stage** workflow so multiple people can contribute without stepping on each other.

## Goals

- Push to GitHub **bertahap (4 tahap)** so merges are predictable.
- Reduce merge conflicts by giving each stage a clear scope.
- Ensure every stage builds and runs before merging.

## Repo facts (from this project)

- Gradle multi-module: `core/` (game logic), `lwjgl3/` (desktop launcher)
- Main assets live in `assets/`
- `.gitignore` already excludes build outputs (`build/`, `.gradle/`, etc.)
- `.gitattributes` forces LF line endings (even on Windows)

## Prerequisites (Windows)

- Git installed
- A GitHub repo created (empty, no README/license auto-generated recommended)
- Java + Gradle wrapper works on your machine

Quick smoke commands (PowerShell):

```powershell
# Build
.\gradlew.bat clean build

# Run desktop
.\gradlew.bat lwjgl3:run
```

## What to put on GitHub (apa saja yang di-push)

### Include (Wajib)

- Project config: `build.gradle`, `settings.gradle`, `gradle.properties`
- Gradle wrapper: `gradlew`, `gradlew.bat`, `gradle/wrapper/**`
- Source code:
  - `core/src/main/java/**`
  - `core/src/main/resources/**` (kalau ada)
  - `lwjgl3/src/main/java/**`
  - `lwjgl3/src/main/resources/**` (kalau ada)
- Assets: `assets/**` (game butuh ini untuk jalan)
- Docs: `README.md`, `GITHUB_PUSH_PLAN.md`
- Repo hygiene: `.gitignore`, `.gitattributes`, `.editorconfig`

### Exclude (Jangan di-push)

Sudah di-handle oleh `.gitignore`, tapi pastikan tidak ikut ke-commit:

- `build/`, `core/build/`, `lwjgl3/build/`, `.gradle/`
- IDE folders: `.idea/`, `.vscode/` (kalau tidak ingin dibagi)
- File OS: `Thumbs.db`

### Quick check sebelum commit

```powershell
git status
```

Kalau kamu lihat folder build ikut “staged”, batalkan dulu:

```powershell
git restore --staged build core/build lwjgl3/build .gradle
```

## Push bertahap (bukan langsung jadi)

Kalau maksudmu “upload pelan-pelan”, lakukan **beberapa commit kecil** dan push tiap commit.

Contoh 4 commit (recommended):

```powershell
# 1) Tooling + Gradle wrapper + docs
git add build.gradle settings.gradle gradle.properties README.md GITHUB_PUSH_PLAN.md .gitignore .gitattributes .editorconfig gradlew gradlew.bat gradle/
git commit -m "chore: project scaffolding"
git push -u origin main

# 2) Core game logic (tanpa assets dulu)
git add core/build.gradle core/src/
git commit -m "feat(core): add game module sources"
git push

# 3) Desktop launcher
git add lwjgl3/build.gradle lwjgl3/src/
git commit -m "feat(lwjgl3): add desktop launcher"
git push

# 4) Assets (biasanya paling besar)
git add assets/
git commit -m "chore(assets): add game assets"
git push
```

Catatan:

- Setelah commit #1, repo memang belum “jadi” (belum bisa run) sampai commit berikutnya masuk.
- Kalau kamu ingin `main` selalu buildable, lakukan commit #2–#4 dalam waktu berdekatan, atau pakai branch + PR seperti di bagian selanjutnya.

## Branch + merge rules (simple and safe)

- `main` is always green (builds).
- Each stage is a **separate branch + PR**.
- Merge stages **in order**: Stage 1 → Stage 2 → Stage 3 → Stage 4.
- Before pushing, always update your branch:

```powershell
git fetch origin
git rebase origin/main
```

If you prefer merge instead of rebase:

```powershell
git fetch origin
git merge origin/main
```

## Stage ownership (recommended split)

Pick 4 people (or 1 person doing all stages) and assign ownership like this:

- **Stage 1 (Core gameplay):** game rules, wave logic, enemy/tower logic
- **Stage 2 (UI/HUD):** menus, HUD, layout tweaks, button text, rendering
- **Stage 3 (Assets + content):** `assets/` additions/cleanup, asset references
- **Stage 4 (Polish + balance):** tuning numbers, minor bug fixes, docs updates

If you have 4 people, map them 1:1 to the stages above.

## Stage-by-stage instructions

### Stage 0 — One-time initial push (repo owner)

1. Initialize git (skip if repo already has `.git`):

```powershell
git init
```

2. Add remote:

```powershell
git remote add origin https://github.com/<OWNER>/<REPO>.git
```

3. First commit + push:

```powershell
git add build.gradle settings.gradle gradle.properties README.md GITHUB_PUSH_PLAN.md .gitignore .gitattributes .editorconfig gradlew gradlew.bat gradle/
git commit -m "chore: initial scaffolding"
git branch -M main
git push -u origin main
```

Optional (recommended): enable branch protection on GitHub for `main`:

- Require PRs
- Require status checks (at least `./gradlew clean build`)

---

### Stage 1 — Core gameplay (Person A)

**Scope (touch these):**

- `core/src/main/java/**` (except UI packages if possible)

**Avoid (unless necessary):**

- `assets/`
- UI layout classes (leave for Stage 2)

Steps:

```powershell
git checkout -b stage-1-core
# make changes...
.\gradlew.bat clean build

git add -A
git commit -m "feat(core): <short description>"
git push -u origin stage-1-core
```

Open a PR: `stage-1-core` → `main`.

PR checklist:

- Builds: `./gradlew clean build`
- No generated folders committed (`build/`, `.gradle/`)

---

### Stage 2 — UI/HUD (Person B)

**Scope:**

- `core/src/main/java/**/ui/**`
- Menu/HUD rendering changes

Steps:

```powershell
git checkout main
git pull

git checkout -b stage-2-ui
# make changes...
.\gradlew.bat clean build

git add -A
git commit -m "feat(ui): <short description>"
git push -u origin stage-2-ui
```

Open a PR: `stage-2-ui` → `main`.

Conflict avoidance tips:

- If Stage 1 also touched shared files (e.g., `GameManager`), coordinate before editing.
- Keep UI-only commits focused; don’t mix gameplay tuning here.

---

### Stage 3 — Assets + content (Person C)

**Scope:**

- `assets/**`
- Asset references in code (only what’s needed to load/render new assets)

Steps:

```powershell
git checkout main
git pull

git checkout -b stage-3-assets
# add/update assets...
.\gradlew.bat clean build

git add -A
git commit -m "chore(assets): <short description>"
git push -u origin stage-3-assets
```

Open a PR: `stage-3-assets` → `main`.

Optional (only if assets get big): Git LFS

```powershell
git lfs install
# Example patterns (adjust as needed)
git lfs track "assets/**/*.png" "assets/**/*.jpg" "assets/**/*.mp3" "assets/**/*.wav"
git add .gitattributes
```

---

### Stage 4 — Polish + balance + docs (Person D)

**Scope:**

- Balance numbers (enemy health/speed, lives, costs)
- Minor bug fixes
- Docs update (README, this file)

Steps:

```powershell
git checkout main
git pull

git checkout -b stage-4-polish
# make changes...
.\gradlew.bat clean build

git add -A
git commit -m "chore(polish): <short description>"
git push -u origin stage-4-polish
```

Open a PR: `stage-4-polish` → `main`.

## Commit message style (suggestion)

- `feat(core): ...`
- `feat(ui): ...`
- `chore(assets): ...`
- `chore(polish): ...`
- `fix: ...`

## Quick troubleshooting

- **Line endings look weird on Windows:** this repo enforces LF via `.gitattributes`. Avoid editing via tools that rewrite line endings.
- **Gradle build is slow:** first build downloads dependencies; reruns are faster.
- **Merge conflicts:** stop and coordinate; prefer updating from `main` before changing shared files.
