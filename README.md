<p align="center">
  <img src="docs/assets/banner.svg" alt="Progress 1 Percent — AMOLED Material 3, offline-first" width="100%" />
</p>

<p align="center">
  <a href="https://github.com/borghifrancesco11-cell/progress-1-percent/releases"><img src="https://img.shields.io/github/v/release/borghifrancesco11-cell/progress-1-percent?label=release&color=165C4F&labelColor=000000" alt="Latest release" /></a>
  <img src="https://img.shields.io/badge/Kotlin-2.2.21-165C4F?labelColor=000000" alt="Kotlin 2.2.21" />
  <img src="https://img.shields.io/badge/Material%203-AMOLED%20Black-165C4F?labelColor=000000" alt="Material 3 AMOLED Black" />
  <img src="https://img.shields.io/badge/minSdk-26-165C4F?labelColor=000000" alt="minSdk 26" />
  <img src="https://img.shields.io/badge/EN%20%2F%20IT-offline--first-165C4F?labelColor=000000" alt="Bilingual offline-first" />
  <a href="#privacy--data"><img src="https://img.shields.io/badge/API%20keys%20%2F%20account-none-165C4F?labelColor=000000" alt="No account or API keys" /></a>
</p>

<p align="center">
  <strong>Progress 1 Percent (v3.1.0)</strong> is a compact, <em>offline-first</em> Android personal growth OS built in Kotlin &amp; Jetpack Compose — available in <strong>English and Italian</strong>.<br />
  Pure <strong>AMOLED Black (<code>#000000</code>)</strong> Material 3 surfaces, logo-green focal details, unified sans-serif typography, offline PDF workout plans, hourly smartwatch sync via <strong>Health Connect &amp; Gadgetbridge</strong>, and <strong>3 home screen widgets</strong> — with zero accounts and zero external API keys.
</p>

---

## Visual Tour

| Today (AMOLED Black M3) | Mind · Knowledge Dropdown | Unified Sans Reader &amp; Quiz |
| :---: | :---: | :---: |
| <img src="docs/screenshots/screen_today.png" alt="Today AMOLED Black Material 3 cockpit" width="240" /> | <img src="docs/screenshots/screen_knowledge.png" alt="Mind Knowledge with collapsed dropdown" width="240" /> | <img src="docs/screenshots/screen_lesson_reader.png" alt="Unified sans-serif lesson reader and quiz" width="240" /> |

| Body · Training &amp; PDF Plans | Life · 4-Tab Hub &amp; Heatmap | Today (Botanical Paper Light) |
| :---: | :---: | :---: |
| <img src="docs/screenshots/screen_body.png" alt="Body Hub Training with PDF workout plan import" width="240" /> | <img src="docs/screenshots/screen_calendar.png" alt="Life Hub 4 tabs and green annual heatmap" width="240" /> | <img src="docs/screenshots/screen_today_light.png" alt="Today Botanical Paper light theme" width="240" /> |

---

## One Unified OS — Four Cohesive Hubs

Every screen uses **AMOLED Black (`#000000`)** with borderless tonal Material 3 surfaces (`#101211` / `#191D1B`) and logo-green focal details (`#92F8D5`, `#206055`, `#E3FFF7`) — paired with **Botanical Paper** (`#F4F7F5` / `#165C4F`) in light mode — one unified sans-serif typeface (`AppFontFamily`), the signature **270° 1% split-arc gauge**, and a TopBar gear icon for Settings.

| Hub | What Lives Inside | How It Connects |
| --- | --- | --- |
| **Today** | Balanced `114.dp` **1% Hero arc**, interactive **Today's Rhythm** (1-tap habits & tasks), horizontal **Body Pulse Strip**, and quiet optional module chips | Focused daily cockpit with zero Sophia/Coach clutter on open |
| **Body** | **Nutrition** (Food-101 Q4 ONNX, 269 Italian foods, barcode cache) · **Training** (**offline PDF workout plan import & apply**, OCR sheets, Physique timeline) · **Sleep** (recovery score + **Health Connect & Gadgetbridge hourly watch sync**) | Shared 1-line **Body Pulse Strip** (`kcal · workout · recovery`) links all three tabs |
| **Mind** | **Knowledge** (Today's Lesson hero, collapsed progress, **collapsible `All lessons & quizzes` dropdown** over 35 bilingual lessons & quizzes, Daily Wisdom) · **Library** (offline PDF TTS) · **School** · **Focus** | Daily learning streak + distraction-free unified sans reader with 3-question quizzes |
| **Life** | **4 clean Material 3 tabs**: **Routine** (`Habits \| Tasks`) · **History** (`Calendar \| Summary \| Challenges`) · **Money** (budgets & cashflow) · **Wardrobe** (outfits & weather) | One continuous record feeding Today's score, widgets, and ZIP backups |

**Focus Presets** adapt the bottom bar (2–4 tabs, zero empty hubs) without ever deleting saved data: **Essential**, **Fitness & Health**, **Student**, and **Full Suite**. Legacy routes from widgets, notifications, and reminders continue to resolve via `AppRoute.fromLegacyRoute()`.

---

## Smartwatch Sync (Hourly & Offline)

No proprietary vendor SDKs, no cloud accounts, and no double-counted sessions:

- **Health Connect (read-only, granular)**: native bridge for Pixel Watch, Galaxy Watch, Garmin, Amazfit, and Fitbit — reads sleep, steps, workouts, resting HR, HRV, active/total kcal, and distance.
- **Gadgetbridge (100% offline)**: import `.db` / `.zip` SQLite exports directly or select a persistent SAF folder for automatic read-only syncing (`GadgetbridgeImporter` + `GadgetbridgeSyncJobService`).
- **Hourly (`1h`) periodic sync**: opt-in background `JobScheduler` jobs refresh both Health Connect and Gadgetbridge every hour (`3,600,000 ms`), with cross-source ±45-minute deduplication and `"From watch"` badges in Sleep, Training, and Body.

---

## 3 Home Screen Widgets

All widgets share the pure AMOLED `#000000` palette and refresh automatically on state changes and hourly watch syncs:

| Widget | Size | What It Does |
| ------ | ---- | ------------ |
| **1% Score** (`ScoreCompactWidgetProvider`) | 2×2 | Compact 270° split-arc Canvas ring with today's 1% score and streak |
| **Today's Rhythm** (`RhythmWidgetProvider`) | 4×2 | Interactive checklist — tap habits/tasks straight from the home screen |
| **Daily Dashboard** (`ProgressWidgetProvider`) | 4×2 | Score ring, streak, daily summary, and quick-action deep links |

---

## Offline PDF Workout Plans

Import your own printed or exported training plan **100% offline** in **Body → Training**:

- **`WorkoutPlanOcrParser.extractFromPdf()`**: reads native PDF text (`PdfRenderer` API 35+) and falls back to on-device ML Kit OCR for scanned or image-based sheets, handling multi-line tabular exercise/sets/reps layouts and rest syntax (`1'30"`, `90"`).
- **Review, edit & apply**: inspect and tweak every day/exercise before tapping **Save & apply plan** (`WorkoutPlanValidator.applyPlanAsTemplates()`), marking the active plan with an **`ACTIVE`** badge and creating reusable workout templates.

---

## On-Device AI (Zero External API Keys)

| # | Component | Runtime | Role |
| - | --------- | ------- | ---- |
| 1 | **Swin Transformer Food-101 Q4** | ONNX Runtime (bundled, ~58 MB, offline) | Meal photo classification across 101 categories |
| 2 | **Macro Estimator MLP** | ONNX Runtime (bundled, ~7 MB, offline) | Calories, macros, and portion estimation |
| 3 | **ML Kit On-Device** | Play Services (barcode, segmentation, OCR) | Barcode scanning, wardrobe cutouts, workout PDF/sheet OCR |
| 4 | **Local Coach Engine** | Deterministic Kotlin (`ProgressIntelligence`) | Always-available offline guidance |

External AI Coach UI was **removed in v3.1.0**, and `network_security_config.xml` enforces strict HTTPS (`cleartextTrafficPermitted="false"`). Legacy `ai_api_key` values remain permanently excluded from ZIP/JSON backups (`AiSettings.BACKUP_EXCLUDED_KEYS`).

---

## What's New in v3.1.0

- **Pure AMOLED Black (`#000000`) & Material 3**: borderless tonal surfaces (`#101211` / `#191D1B`), logo-green focal accents (`#92F8D5` / `#206055` / `#E3FFF7`), pure `#000000` bottom bar and widgets, and `16.dp` FAB.
- **Balanced Home & Unified Typography**: cleaner `114.dp` horizontal Home Hero, Sophia and `"Log your first meal"` cards removed from Today, single sans-serif `AppFontFamily` across every screen and reader (`SERIF=0`), tightened copy app-wide.
- **Offline PDF Workout Plans & No External AI UI**: import and apply PDF workout plans offline (`PdfRenderer` + ML Kit OCR fallback) with `"Save & apply plan"` and `"ACTIVE"` plan badges; External AI Coach UI removed and cleartext HTTP disabled.
- **Gadgetbridge + Hourly (`1h`) Smartwatch Sync**: offline `.db`/`.zip` & SAF folder importer (`JOB_ID = 4109`) with cross-source ±45-min dedup, watch badges, and **1-hour** periodic sync for both Health Connect and Gadgetbridge.
- **3 Home Screen Widgets**: added compact **1% Score** (2×2) and interactive **Today's Rhythm** (4×2) alongside the refreshed **Daily Dashboard** (4×2).
- **Simpler Mind & Life Hubs**: collapsed all 35 lessons/quiz filters under **`All lessons & quizzes`** in Mind → Knowledge; reorganized Life into **4 clean Material 3 tabs** (`Routine`, `History`, `Money`, `Wardrobe`).

See [docs/RELEASE.md](docs/RELEASE.md) for v3.0.0 and v2.x history.

---

## Privacy & Data

- Local-first `SQLite` + private app files (`android:allowBackup="false"`).
- No account, no ads, no proprietary telemetry, no external AI keys, no `android.permission.CAMERA` permission.
- Strict HTTPS-only network security config (`cleartextTrafficPermitted="false"`).
- Streamable ZIP backups with SHA-256 manifest checksums and optional SAF daily/weekly auto-backup.
- Full details: [docs/PRIVACY.md](docs/PRIVACY.md) · [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) · [docs/AI_MODELS.md](docs/AI_MODELS.md).

---

## Build & Verify

Requires **JDK 21** and Android SDK (`compileSdk 36`, `minSdk 26`):

```bash
./scripts/download_food_model.sh
./gradlew --no-daemon --dependency-verification strict testDebugUnitTest testReleaseUnitTest lintDebug lintRelease assembleDebug assembleRelease
```
