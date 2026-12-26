# Progress 1 Percent

[![Latest release](https://img.shields.io/github/v/release/borghifrancesco11-cell/progress-1-percent?label=release)](https://github.com/borghifrancesco11-cell/progress-1-percent/releases)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.21-0098D1?logo=kotlin)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=android)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Design-Material%203-6200EE?logo=material-design)](https://m3.material.io/)
[![minSdk](https://img.shields.io/badge/minSdk-26-green)](https://developer.android.com/)
[![Offline first](https://img.shields.io/badge/data-offline%20first-2ea44f)](#privacy--data)

**Progress 1 Percent (v1.6.0)** is a compact (~92 MB, down from ~388 MB), *100% offline-first* Android personal growth app.
Start with a focused preset (*Essential*, *Fitness & Health*, *Student*, or *Full Suite*) and track habits, nutrition, training, sleep, study, finance, wardrobe, and social screen time in one transparent daily score.

No account is required, no cloud AI service is used, and all personal data stays in private on-device storage.

---

## Screenshots

| Focus Onboarding | Home & Score | Food & On-Demand AI |
| :---: | :---: | :---: |
| <img src="docs/screenshots/screen_onboarding.png" alt="Focus presets onboarding" width="240" /> | <img src="docs/screenshots/screen_home.png" alt="Home" width="240" /> | <img src="docs/screenshots/screen_food.png" alt="Food AI & on-demand vision" width="240" /> |

| Social Monitor | Calendar & Streak | Gym & Recovery |
| :---: | :---: | :---: |
| <img src="docs/screenshots/screen_socialblocker.png" alt="Social monitor" width="240" /> | <img src="docs/screenshots/screen_calendar.png" alt="Calendar & streak" width="240" /> | <img src="docs/screenshots/screen_gym.png" alt="Gym & recovery" width="240" /> |

| Sleep | Tracker | Backup ZIP |
| :---: | :---: | :---: |
| <img src="docs/screenshots/screen_sleep.png" alt="Sleep" width="240" /> | <img src="docs/screenshots/screen_tracker.png" alt="Daily tracker" width="240" /> | <img src="docs/screenshots/screen_backup.png" alt="Backup & restore" width="240" /> |

---

## Key Features

- **Minimal Home & Transparent Score**: Daily score counter (`TODAY'S SCORE`, `GOALS`, `TASKS`, `STREAK`) with tap-to-expand per-module weight breakdown, paired with a dynamic horizontal slide bar (`Body`, `Recovery`, `Mind`, `Life`) that adapts to your active modules.
- **Focus Presets**: Pick a focused setup during onboarding (*Essential*, *Fitness & Health*, *Student*, or *Full Suite*) or toggle individual modules anytime without losing data.
- **Food & Nutrition (100% Offline Photo AI)**: Direct one-tap **Snap Meal Photo** & **Gallery AI** using the bundled compact **Swin Transformer Food-101 Q4** (~58 MB, no extra download required) + local neural macro estimation (`macro_estimator.onnx`), barcode lookup, portions, and daily targets.
- **Gym & Photo Workout**: Clean 3-tab layout (**Train**, **History**, **Stats & PRs**) with **1-tap Photo Workout** (snap a machine display, workout sheet, whiteboard, or progress photo to log a session in seconds), free **Open Gym** live sessions with rest timer, and guided templates.
- **Sleep & Recovery**: Sleep duration, quality, recovery score, and weekly trends.
- **Tasks & School**: Daily to-dos with local Android reminders, subjects, weighted grade average, and grade simulator.
- **Finance, Challenges, Wardrobe & Social Monitor**: Offline expense/budget tracking, personal challenges, weather-aware outfit planner, and local Digital Wellbeing screen-time monitoring (tracks installed apps without blocking).
- **Backup & Restore**: Streamable ZIP backup with manifest checksums and atomic import.

---

## On-Device AI & Coach

All intelligence runs locally on your phone with zero API keys or cloud uploads:

| # | Component | Runtime | Purpose |
|---|-----------|---------|---------|
| 1 | **Swin Transformer Food-101 Q4** | ONNX Runtime (bundled, ~58 MB, 100% offline) | Classifies meal photos across 101 Food-101 categories out of the box |
| 2 | **Macro Estimator MLP** | ONNX Runtime (bundled, ~7 MB) | Estimates calories, protein, carbs, fat, and portion size |
| 3 | **Local Coach Engine** | Deterministic Kotlin (`ProgressIntelligence`) | Generates contextual on-device guidance in Food, Gym, and Calendar |

---

## Privacy & Data

- Everything is stored locally on the device (`SQLite` + private app files).
- No account, no ads, no cloud AI.
- Open-Meteo weather lookup and Open Food Facts barcode lookup are strictly optional and on-demand.

---

## Build

Requires **JDK 21** and Android SDK (compileSdk 36, minSdk 26):

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug --no-daemon
```
