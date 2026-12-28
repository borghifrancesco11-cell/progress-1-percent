# Progress 1 Percent

[![Latest release](https://img.shields.io/github/v/release/borghifrancesco11-cell/progress-1-percent?label=release)](https://github.com/borghifrancesco11-cell/progress-1-percent/releases)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.21-0098D1?logo=kotlin)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=android)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Design-Material%203-6200EE?logo=material-design)](https://m3.material.io/)
[![minSdk](https://img.shields.io/badge/minSdk-26-green)](https://developer.android.com/)
[![Offline first](https://img.shields.io/badge/data-offline%20first-2ea44f)](#privacy--data)

**Progress 1 Percent (v2.2.0)** is a compact (~92 MB), *offline-first* Android personal growth app — available in **English and Italian**.
Start with a focused preset (*Essential*, *Fitness & Health*, *Student*, or *Full Suite*) and track habits, nutrition, training, physique progress, **Care & Look**, sleep, smartwatch recovery, study, PDF reading, finance, wardrobe, and social screen time from one calm, live Home hub.

No account is required. All core features and bundled AI models run **100% offline** in private on-device storage, with an **optional** OpenAI-compatible external AI Coach turned **OFF by default**.

---

## Screenshots

| Home (Live Module Hub) | Care & Look Routine | Gym, Plans & Physique | Settings & Optional AI |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/screen_home.png" alt="Home live module hub" width="210" /> | <img src="docs/screenshots/screen_lookmax.png" alt="Care and Look routine" width="210" /> | <img src="docs/screenshots/screen_gym.png" alt="Gym, plans & physique" width="210" /> | <img src="docs/screenshots/screen_settings.png" alt="Settings & optional AI" width="210" /> |

| Food & On-Device AI | Focus Onboarding | Social Monitor | Calendar & Streak |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/screen_food.png" alt="Food AI & catalog" width="210" /> | <img src="docs/screenshots/screen_onboarding.png" alt="Focus presets onboarding" width="210" /> | <img src="docs/screenshots/screen_socialblocker.png" alt="Social monitor" width="210" /> | <img src="docs/screenshots/screen_calendar.png" alt="Calendar & streak" width="210" /> |

---

## What's New in v2.2.0

- **Unified Home Live Module Hub**: Slim single-numeral `76 dp` Hero ring + flat 2-column live grid exposing every enabled module in 1 tap above the fold (`DAILY` / `BODY & CARE` / `MIND & LIFE`, adaptive flat layout for ≤ 4 modules, full-width promotion for odd counts so there are zero orphan cells, disabled modules absent). Followed by the Coach card, max 2 urgent-only priorities, daily quote colophon, and quick *Customize modules* link.
- **Balanced Bottom Bar (`Today` / `Progress` / `Settings`) + Quick-Add FAB**: Direct Settings tab replacing the redundant Modules list, consistent `Back` navigation returning to the originating tab, unified today-due task counts, and live Culture PDF progress from `AppSnapshot`.
- **Care & Look (`lookmax`) Module**: Grounded, non-toxic, non-medical daily routine (11 editable AM/PM/Weekly defaults, ISO-week tracking, streaks), live synergy strip linking Sleep/Gym/Food/Wardrobe, 7-day consistency analytics + `LocalCoachEngine.lookmax()`, optional consent-gated private Front/Side/Posture check-in photos excluded from ZIP backups by default (zero facial scores or AI uploads), and balanced `SmartScoreEngine` weights (no morning penalty when 0 steps are logged).

## Previous Highlights (v2.1.0)

- **Editorial Design System (`ui/Design.kt`)**: Neutral OLED dark & refined light themes, single cobalt accent, flat surfaces without decorative glass/gradients/spring-press clutter, AA contrast, minimum `48 dp` touch targets, Material Rounded icons, zero hardcoded `Color(0x...)` outside `Design.kt`.
- **Typed Navigation & 4-Block Home (`ui/AppRoute.kt`)**: 3-tab bottom bar (**Today**, **Progress** hub with Calendar/Summary/Challenges, **Modules**) + central `+` quick-add FAB. Home shows strictly 4 blocks: **hero score + streak**, **daily quote**, **Coach card**, and **max 3 contextual next actions**. Legacy route strings (widget, notifications, Coach) remain fully supported.
- **120 Curated Daily Quotes (EN + IT)**: Offline library with deterministic date + context seed (consistency/restart), max 3 views per day, and a Settings toggle.
- **Optional External AI Coach (`ai/`)**: OFF by default. Supports any OpenAI-compatible HTTPS API or private LAN endpoint (Ollama / LM Studio). Sends only a minimized JSON summary on explicit tap with visible destination indicator and silent fallback to `LocalCoachEngine`. API keys are never committed or exported in ZIP backups.
- **Smartwatch Bridge via Health Connect**: Read-only sync for Sleep, Steps, Workouts, Resting HR, HRV, Active/Total kcal, and Distance. Cross-source overlap deduplication (±45 min), watch badges, adjusted recovery score, per-type permission chips, and opt-in 6h periodic `JobScheduler` sync. *(Wear OS companion app listed in backlog.)*
- **Physique Photos & Workout Plan Generator**: Private Front/Side/Back timeline with explicit consent, Before/After comparison, opt-in backup exclusion (default OFF), and non-medical disclaimer. Import printed workout sheets offline via ML Kit OCR, generate editable plans via AI vision (with per-action confirmation naming target host), or create an offline template plan when AI is off.

## Core Capabilities

- **Bilingual UI (English & Italiano)**: Reactive `tr()` dictionary (1,150+ entries) with placeholder parity tests.
- **Food & Nutrition**: Bundled **Swin Transformer Food-101 Q4** (`60,448,784` bytes, ~58 MB) + **Macro Estimator MLP** (~7 MB), **269 Italian foods** offline catalog, and LRU offline barcode cache.
- **Gym & OCR**: 4 tabs (**Train**, **History**, **Stats**, **Physique**), live workout timer, saved multi-day plans, machine display OCR, and paper plan OCR import.
- **Culture (PDF Audio Reader)**: Offline PDF import with Android Text-to-Speech background playback.
- **Social Monitor & Opt-In Blocker**: Local Digital Wellbeing stats plus optional cooldown shield (no `AccessibilityService`).
- **Manual & Automatic SAF Backup**: Streamable ZIP archive with SHA-256 manifest checksums and optional daily/weekly auto-backup to a user-chosen SAF folder.
- **Home Widget & Notification Quick-Actions**: Editorial palette widget + `Done +1` / `Mark done` notification actions.

---

## AI Architecture

| # | Component | Runtime | Purpose |
|---|-----------|---------|---------|
| 1 | **Swin Transformer Food-101 Q4** | ONNX Runtime (bundled, ~58 MB, offline) | Classifies meal photos across 101 categories |
| 2 | **Macro Estimator MLP** | ONNX Runtime (bundled, ~7 MB, offline) | Estimates calories, macros, and portion size |
| 3 | **Local Coach Engine** | Deterministic Kotlin (`ProgressIntelligence`) | Always-available on-device guidance & fallback |
| 4 | **Optional External AI Client** | User-configured OpenAI-compatible API (`ai/`) | OFF by default; opt-in Coach & vision workout-plan drafts |

---

## Privacy & Data

- Local-first storage (`SQLite` + private app files); `android:allowBackup="false"`.
- No account, no ads, no proprietary telemetry, no `CAMERA` permission.
- See [docs/PRIVACY.md](docs/PRIVACY.md), [docs/AI_MODELS.md](docs/AI_MODELS.md), [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md), and [docs/RELEASE.md](docs/RELEASE.md).

---

## Build & Verify

Requires **JDK 21** and Android SDK (`compileSdk 36`, `minSdk 26`):

```bash
./scripts/download_food_model.sh
./gradlew --no-daemon --dependency-verification strict testDebugUnitTest lintDebug assembleDebug
```
