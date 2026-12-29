# Progress1Percent — instructions for coding agents

Android personal-growth app: everything revolves around a **single progress percentage on
the home screen** that aggregates the state of every enabled module. All data is stored
**offline-first** in the app's private storage (SQLite) plus files for photos.

## Stack

* Kotlin 2.x, Jetpack Compose (BOM 2025.09.00) + Material 3
* `compileSdk` / `targetSdk` 36, `minSdk` 26, namespace and applicationId
  `com.progressone.nativeapp` (debug builds use the `.debug` suffix)
* `com.microsoft.onnxruntime:onnxruntime-android:1.23.2` for the two on-device AI models
* ML Kit (barcode scanning, subject segmentation, Latin text recognition OCR) — on-device
* Health Connect (`androidx.health.connect:connect-client:1.1.0`) — optional read-only watch bridge
* Compose UI (plus minimal remote-view XML only for the home widget / network security config)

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

## AI Architecture (Offline-First + Optional External AI)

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

### Optional external AI (`ai/`)
* **Offline-first invariant**: external AI is strictly optional and **OFF by default**
  (`ai_enabled = false`). No Gemini/Firebase AI SDK, no mandatory account.
* **No secrets in repo or backups**: never commit API keys, never log keys, and keep
  `ai_api_key` in `AiSettings.BACKUP_EXCLUDED_KEYS` so ZIP/JSON backups never include it.
* **Transport security**: `AiClient.validateEndpoint()` requires HTTPS for public hosts and
  permits HTTP strictly for private LAN/localhost endpoints (Ollama, LM Studio).
* **Explicit user action & deterministic fallback**: no external call fires without a tap;
  physique photo vision calls require per-action confirmation naming the target host.
  `LocalCoachEngine` remains the mandatory deterministic fallback.

## Structure

* `MainActivity.kt` — app shell, adaptive 2–4 tab bottom bar (`Today`, `Body`, `Mind`, `Life`), TopBar Settings gear + central `+` quick-add FAB (`lastTopLevelTab` preserves Back target)
* `ai/` — optional OpenAI-compatible client (`AiClient`: Coach, Socratic deep-dive, vision workout plans), minimized context builder (`AiContextBuilder`), `AiSettings`
* `data/` — `LocalStore` (SQLite), validation, streaming ZIP backup (opt-in physique photos, crash-safe legacy `lookmax_*` import tolerance), `DailyActions`, `KnowledgeCatalog`/`KnowledgeEngine` (35 EN+IT lessons across 7 disciplines), `HealthConnectSync`, `WorkoutPlanModels`, `WorkoutPlanOcrParser`, `DailyQuotesCatalog` (120 quotes), `ProgressIntelligence`
* `foodvision/` — ONNX models, `FoodDatabase`, `ItalianFoodCatalog` (269 foods)
* `media/`, `reminders/`, `weather/`, `culture/`, `widget/` — platform integrations
* `ui/` — Compose screens, unified hubs (`BodyHubScreen`, `MindHubScreen`, `LifeHubScreen`), Daily Knowledge Studio (`KnowledgeScreen`, `KnowledgeReaderScreen`), Obsidian Pine & Botanical Paper design system (`Design.kt`), typed routes (`AppRoute.kt`), Today cockpit (`ui/today/`), `TranslationsIt.kt`
* `src/debug/.../debug/ShowcaseSeeder.kt` — debug-only populated demo dataset (release sourceSet is an empty no-op)

## Conventions

* **Design system**: never write hardcoded `Color(0x...)` outside `ui/Design.kt`; anchor dark/light palettes on the launcher logo green (`#92F8D5`, `#206055`, `#E3FFF7` on `#07090C`; light `#165C4F` on `#F4F7F5`), wire explicit M3 container tokens (`AccentWash`), use `HeroSurface`, `BrandArcMark`, `HubTabBar`, and the 270° split-arc `ProgressRing`, AA contrast, `>= 48.dp` touch targets, Material Rounded icons (no emoji icons).
* **Typed navigation**: use `AppRoute` (`ui/AppRoute.kt`) with `fromLegacyRoute()` so widget, notifications, and Coach routes remain compatible.
* **Today cockpit**: unified live flow (1% Hero arc, interactive Daily Rhythm card with Day-1 starter chips, horizontal Body Pulse Strip, Sophia Daily Knowledge + Quote + PDF resume card, Coach card, max 2 urgent alerts, quiet optional glance chips).
* **Localization**: UI source strings are English; every new user-facing `tr()`/`trf()` literal must have a matching Italian entry in `ui/TranslationsIt.kt` (`LocalizationTest` enforces placeholder parity).
* **Large binaries**: never commit `app/src/main/assets/swin_food101_q4.onnx`; download it via `scripts/download_food_model.sh`.
