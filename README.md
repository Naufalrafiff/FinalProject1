# JASKOD’S TOWER DEFENSE

A [libGDX](https://libgdx.com/) project generated with [gdx-liftoff](https://github.com/libgdx/gdx-liftoff).

This project was generated with a template including simple application launchers and an `ApplicationAdapter` extension that draws libGDX logo.

## Platforms

- `core`: Main module with the application logic shared by all platforms.
- `lwjgl3`: Primary desktop platform using LWJGL3; was called 'desktop' in older docs.

## Gradle

This project uses [Gradle](https://gradle.org/) to manage dependencies.
The Gradle wrapper was included, so you can run Gradle tasks using `gradlew.bat` or `./gradlew` commands.
Useful Gradle tasks and flags:

- `--continue`: when using this flag, errors will not stop the tasks from running.
- `--daemon`: thanks to this flag, Gradle daemon will be used to run chosen tasks.
- `--offline`: when using this flag, cached dependency archives will be used.
- `--refresh-dependencies`: this flag forces validation of all dependencies. Useful for snapshot versions.
- `build`: builds sources and archives of every project.
- `cleanEclipse`: removes Eclipse project data.
- `cleanIdea`: removes IntelliJ project data.
- `clean`: removes `build` folders, which store compiled classes and built archives.
- `eclipse`: generates Eclipse project data.
- `idea`: generates IntelliJ project data.
- `lwjgl3:jar`: builds application's runnable jar, which can be found at `lwjgl3/build/libs`.
- `lwjgl3:run`: starts the application.
- `test`: runs unit tests (if any).

Note that most tasks that are not specific to a single project can be run with `name:` prefix, where the `name` should be replaced with the ID of a specific project.
For example, `core:clean` removes `build` folder only from the `core` project.

## Core-only GitHub workflow (4 orang, push bertahap)

Bagian ini khusus untuk kerja tim **4 orang** dengan aturan: yang di-push hanya perubahan dari folder `core/`.

### Aturan umum

- Semua orang selalu mulai dari `main` terbaru:

```powershell
git checkout main
git pull
```

- Buat branch masing-masing, kerjakan perubahan **hanya di `core/`**, lalu commit.
- Sebelum commit, cek yang akan ikut:

```powershell
git status
```

- Untuk memastikan yang ke-commit hanya `core/`, gunakan:

```powershell
git add core/
```

- Quick build check sebelum push:

```powershell
.\gradlew.bat -q :core:classes
```

### Pembagian tugas (disarankan)

1) **Orang A — Gameplay & wave logic**
- Fokus file: `core/src/main/java/com/groupf/towerdefense/GameManager.java` + state yang terkait wave
- Contoh task: balancing spawn/health/speed, win/lose flow, currency/reward

2) **Orang B — Enemy/path/map**
- Fokus folder: `core/src/main/java/com/groupf/towerdefense/entities/**`, `core/src/main/java/com/groupf/towerdefense/map/**`
- Contoh task: path movement, enemy update, goal detection, map bounds

3) **Orang C — Tower/upgrade/projectile**
- Fokus folder: `core/src/main/java/com/groupf/towerdefense/tower/**`, `core/src/main/java/com/groupf/towerdefense/command/**`, `core/src/main/java/com/groupf/towerdefense/pool/**`
- Contoh task: tower stats, upgrade cost, projectile behavior

4) **Orang D — UI/HUD & input**
- Fokus folder: `core/src/main/java/com/groupf/towerdefense/ui/**`, `core/src/main/java/com/groupf/towerdefense/input/**`
- Contoh task: layout HUD, teks, tombol, input mapping

### Langkah push untuk setiap orang (template)

Ganti `<branch>` dan `<pesan>` sesuai kerjaanmu.

```powershell
git checkout -b <branch>

# kerjakan perubahan di core/...

.\gradlew.bat -q :core:classes

git add core/
git commit -m "<pesan>"
git push -u origin <branch>
```

Setelah itu buat PR di GitHub: `<branch>` → `main`.

### Supaya terlihat progress bertahap

- Pecah jadi commit kecil (misalnya 2–5 commit) daripada 1 commit besar.
- Satu commit = satu perubahan yang jelas (misal: “fix spawn timing”, “tweak tower cost”, “HUD spacing”).
