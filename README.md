# Progress 1 Percent

[![Latest release](https://img.shields.io/github/v/release/borghifrancesco11-cell/progress-1-percent?label=release)](https://github.com/borghifrancesco11-cell/progress-1-percent/releases)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.21-0098D1?logo=kotlin)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=android)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Design-Material%203-6200EE?logo=material-design)](https://m3.material.io/)
[![minSdk](https://img.shields.io/badge/minSdk-26-green)](https://developer.android.com/)
[![Offline first](https://img.shields.io/badge/data-offline%20first-2ea44f)](#privacy--data)

**Progress 1 Percent (v2.0.0)** is a compact (~92 MB, down from ~388 MB), *100% offline-first* Android personal growth app — available in **English and Italian**.
Start with a focused preset (*Essential*, *Fitness & Health*, *Student*, or *Full Suite*) and track habits, nutrition, training, sleep, study, PDF reading, finance, wardrobe, and social screen time in one transparent daily score.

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

## Key Features (v2.0.0)

- **Bilingual UI (English & Italiano)**: Automatic system language detection or manual override in Settings, powered by a reactive `tr()` dictionary (1,000+ entries).
- **Minimal Home, Widget & Quick-Add**: Transparent daily score breakdown, native **Home Screen Widget** (score, streak, tasks, quick launch buttons), and **notification quick-actions** (`Done +1` / `Mark done`).
- **Native Date & Time Pickers**: Material 3 UTC-safe pickers across Food, School, Finance, Sleep, Tasks, and Tracker.
- **Food & Nutrition (100% Offline Photo AI + Italian Catalog)**: Direct one-tap **Snap Meal Photo** & **Gallery AI** using the bundled **Swin Transformer Food-101 Q4** (~58 MB) + local neural macro estimator (`macro_estimator.onnx`), **269 everyday Italian foods** offline search with quick portions, and LRU offline **barcode cache**.
- **Gym & Machine Display OCR**: 3-tab layout (**Train**, **History**, **Stats & PRs**) with **1-tap Photo Workout** and on-device **ML Kit OCR** to extract duration, km, and kcal from gym machine displays.
- **Sleep, Health Connect & Recovery**: Sleep trends, recovery score, and optional read-only **Health Connect** sync (sleep, workouts, and steps with deduplication).
- **Culture (PDF Audio Reader)**: Import PDFs offline and listen in the background with Android **Text-to-Speech** foreground playback, speed controls, and ML Kit OCR fallback for older Android versions.
- **Social Monitor & Opt-In Blocker**: Local Digital Wellbeing screen-time monitoring plus an optional Play-Store-safe real-time cooldown shield (uses `UsageStatsManager` + overlay, no `AccessibilityService`).
- **Manual & Automatic SAF Backup**: Streamable ZIP backup with manifest checksums, atomic import, and scheduled daily/weekly **automatic ZIP backups** to any user-chosen folder (`JobScheduler` + `DocumentsContract`, keeps latest 5).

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
