# Progress1Percent — instructions for coding agents

Android personal-growth app: everything revolves around a **single progress percentage on
the home screen** that aggregates the state of every enabled module. All data is stored
**offline-first** in the app's private storage (SQLite) plus files for photos.

## Stack

* Kotlin 2.x, Jetpack Compose (BOM 2025.09.00) + Material 3 (**AMOLED Black `#000000`** / **Botanical Paper `#F4F7F5`**)
* `compileSdk` / `targetSdk` 36, `minSdk` 26, namespace and applicationId
  `com.progressone.nativeapp` (debug builds use the `.debug` suffix)
* `com.microsoft.onnxruntime:onnxruntime-android:1.23.2` for the two on-device AI models
* ML Kit (barcode scanning, subject segmentation, Latin text recognition OCR) — on-device
* Health Connect (`androidx.health.connect:connect-client:1.1.0`) + offline Gadgetbridge SQLite importer — read-only watch bridges synced every **1 hour** (`3_600_000L` ms)
* Compose UI (plus minimal remote-view XML only for the 3 home widgets / network security config)

## Commands

```bash
./gradlew :app:assembleDebug          # debug APK
./gradlew :app:assembleRelease        # release APK (unsigned)
./gradlew :app:testDebugUnitTest      # JVM unit tests
./gradlew installDebug                # install on a device/emulator
```

* JDK 21 is required (`JAVA_HOME`).
* `local.properties` holds `sdk.dir` and must never be committed.
* CI enforces `--dependency-verification strict` and 16 KiB ZIP/ELF alignment.

## AI Architecture (100% On-Device as of v3.1.0)

### On-device models (always bundled / offline)
1. `foodvision/Food101Classifier.kt` — Swin Transformer Food-101 **Q4** (`swin_food101_q4.onnx`,
   `60,448,784` bytes, ~58 MB, SHA-256
   `acfbf2d19eed6c5ede07c8d50c08f53efbaf2808ca74c144c154b6ba50db2881`).
   Input `pixel_values [1,3,224,224]`, output `logits [1,101]`.
2. `foodvision/MacroModel.kt` — macro estimator (`macro_estimator.onnx`, `7,398,723` bytes, ~7 MB).
   Input `features [1,2149]`, outputs `nutrition_per100g [1,4]` and `portion_grams [1,1]`.

The feature hashing in `MacroModel.kt` must stay byte-identical to the Python training
pipeline; `MacroModelFeatureTest` enforces that. If a model cannot be loaded, fall back to
`foodvision/FoodDatabase.kt` and `foodvision/ItalianFoodCatalog.kt`.

### Removed External AI Coach UI & Secret Hygiene
* External AI Coach UI was **removed in v3.1.0** from Settings, Knowledge Reader, and Physique.
* `res/xml/network_security_config.xml` enforces strict HTTPS (`cleartextTrafficPermitted="false"`).
* Keep `ai_api_key` in `AiSettings.BACKUP_EXCLUDED_KEYS` so legacy keys are never exported or imported in ZIP/JSON backups.
* Never commit API keys, keystores, or tokens anywhere in the repo.

## Structure

* `MainActivity.kt` — app shell, pure `#000000` adaptive 2–4 tab bottom bar (`Today`, `Body`, `Mind`, `Life`), TopBar Settings gear + `16.dp` central `+` quick-add FAB (`lastTopLevelTab` preserves Back target)
* `ai/` — retained only for `AiSettings.BACKUP_EXCLUDED_KEYS` legacy backup exclusion (UI removed in v3.1.0)
* `data/` — `LocalStore` (SQLite), `LocalStoreValidation` (`gb_auto_sync_enabled`), streaming ZIP backup (opt-in physique photos, crash-safe legacy `lookmax_*` import tolerance), `DailyActions`, `KnowledgeCatalog`/`KnowledgeEngine` (35 EN+IT lessons across 7 disciplines), `HealthConnectSync` + `HealthConnectSyncJobService` (1h), `GadgetbridgeImporter` + `GadgetbridgeSyncJobService` (`JOB_ID = 4109`, 1h, `.db`/`.zip` + SAF), `WorkoutPlanModels`, `WorkoutPlanOcrParser.extractFromPdf()`, `WorkoutPlanValidator.applyPlanAsTemplates()`, `DailyQuotesCatalog` (120 quotes), `ProgressIntelligence`
* `foodvision/` — ONNX models, `FoodDatabase`, `ItalianFoodCatalog` (269 foods)
* `widget/` — `WidgetRenderer` (270° Canvas ring + `WidgetSnapshotBuilder` + `WidgetUpdater`), `ProgressWidgetProvider` (4×2), `ScoreCompactWidgetProvider` (2×2), `RhythmWidgetProvider` (4×2 interactive checklist)
* `media/`, `reminders/`, `weather/`, `culture/` — platform integrations
* `ui/` — Compose screens, unified hubs (`BodyHubScreen`, `MindHubScreen`, 4-tab `LifeHubScreen` with `Routine`/`History`/`Money`/`Wardrobe` + `SegmentedTabRow`), collapsed `All lessons & quizzes` dropdown in `KnowledgeScreen`, `AMOLED Black` & `Botanical Paper` design system (`Design.kt`), typed routes (`AppRoute.kt`), Today cockpit (`ui/today/`), `TranslationsIt.kt`
* `src/debug/.../debug/ShowcaseSeeder.kt` — debug-only populated demo dataset (release sourceSet is an empty no-op)

## Conventions

* **Design system**: never write hardcoded `Color(0x...)` outside `ui/Design.kt`; dark theme is pure **AMOLED Black (`#000000`)** with borderless M3 tonal surfaces (`#101211` / `#191D1B`) and logo-green focal accents (`#92F8D5`, `#206055`, `#E3FFF7`); light theme is **Botanical Paper (`#F4F7F5` / `#165C4F`)**; use a single unified typeface `AppFontFamily = FontFamily.SansSerif` (`SERIF=0`); AA contrast, `>= 48.dp` touch targets, Material Rounded icons (no emoji icons).
* **Typed navigation**: use `AppRoute` (`ui/AppRoute.kt`) with `fromLegacyRoute()` so widgets, notifications, and reminders remain compatible; keep `enum class LifeTab` untouched for route backward compatibility.
* **Today cockpit**: clean balanced `114.dp` horizontal 1% Hero arc, interactive Today's Rhythm card, horizontal Body Pulse Strip, and quiet optional glance chips (no Sophia or Coach clutter on Today).
* **Localization**: UI source strings are English; every new user-facing `tr()`/`trf()` literal must have a matching Italian entry in `ui/TranslationsIt.kt` (`LocalizationTest` enforces placeholder parity).
* **Large binaries**: never commit `app/src/main/assets/swin_food101_q4.onnx`; download it via `scripts/download_food_model.sh`.
