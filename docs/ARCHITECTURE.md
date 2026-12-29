# Architettura

Progress 1 Percent (`v3.1.0`) è un'applicazione Android Kotlin a modulo singolo basata su Jetpack Compose e Material 3 con tema **AMOLED Black (`#000000`)** e **Botanical Paper** (`#F4F7F5`). Tutti i dati strutturati sono salvati localmente in SQLite; foto, modelli ONNX e file binari risiedono nello spazio privato dell'app.

## Navigazione unificata per Hub (v3.1.0)

```text
MainActivity (NavigationBar AMOLED #000000 adattiva 2–4 tab: Today · Body · Mind · Life + TopBar gear Settings + FAB "+" 16dp)
├── TodayScreen (Cockpit quotidiano essenziale)
│   ├── TodayHeroCard       HeroSurface bilanciato (114.dp), arco spezzato 270° 1%, serie, sintesi e pesi espandibili
│   ├── TodayRhythmCard     check-in live 1-tap abitudini/task + starter chip giorno 1
│   ├── TodayBodyStrip      striscia orizzontale Nutrizione · Allenamento · Recupero
│   └── Chip discreti moduli opzionali (rimossi Sophia e "Log your first meal" dalla Home)
├── BodyHubScreen (Body Pulse Strip + HubTabBar)
│   ├── FoodScreen          foto AI Q4, macro AI, catalogo italiano 269, barcode LRU
│   ├── GymScreen           Train (import offline PDF schede + "Save & apply plan", OCR cartaceo, badge ACTIVE), History, Stats, Physique
│   └── SleepScreen         recupero, biometria orologio (RHR/HRV), badge "From watch" compatti su riga singola
├── MindHubScreen (HubTabBar)
│   ├── KnowledgeScreen     Today's Lesson hero, progress compresso, dropdown "All lessons & quizzes" (35 micro-lezioni EN+IT, 7 discipline), Daily Wisdom
│   ├── CultureScreen       lettore PDF offline con Android TTS
│   ├── SchoolScreen        materie, voti pesati ed esami
│   └── SocialScreen        monitor Digital Wellbeing + blocker opt-in senza AccessibilityService
├── LifeHubScreen (4 tab Material 3 puliti + SegmentedTabRow interno)
│   ├── Routine             Habits (TrackScreen) | Tasks (TasksScreen)
│   ├── History             Calendar (heatmap) | Summary (SummaryScreen) | Challenges (ChallengesScreen)
│   ├── Money               FinanceScreen (budget, spese, grafici)
│   └── Wardrobe            WardrobeScreen (capi, outfit, meteo)
├── KnowledgeReaderScreen   reader editoriale full-screen in sans-serif unificato (quiz 3 domande, nota, nessuna UI AI esterna)
└── SettingsScreen          lingua, tema AMOLED Black / Botanical Paper, moduli/preset, Health Connect & Gadgetbridge (sync 1h), backup opt-in
```

Le route legacy (`food`, `gym`, `sleep`, `culture`, `school`, `social`, `track`, `tasks`, `calendar`, `summary`, `challenges`, `money`, `wardrobe`, `knowledge`, `lookmax` → `Today`) continuano a funzionare tramite `AppRoute.fromLegacyRoute()`. `enum class LifeTab` resta invariato per piena retrocompatibilità delle route.

## Livelli

| Livello | Package | Responsabilità |
|---------|---------|----------------|
| Design System | `ui/Design.kt` | palette **AMOLED Black** (`#000000`, card tonali senza bordi `#101211` / `#191D1B`, accenti verde logo `#92F8D5`, `#206055`, `#E3FFF7`) e **Botanical Paper** (`#F4F7F5` / `#165C4F`), unico `AppFontFamily = FontFamily.SansSerif` (`SERIF=0`), `HeroSurface`, `BrandArcMark`, `HubTabBar`, `SegmentedTabRow`, `ProgressRing` 270°, zero `Color(0x...)` fuori da `Design.kt` |
| Navigazione | `ui/AppRoute.kt` | `AppRoute` tipizzata a 4 Hub, `visibleTopLevelTabs()`, `fromLegacyRoute()`, `QuickAddCatalog`, `isAccessible()` |
| AI locale | `foodvision/` | `Food101Classifier` (Swin Q4 ~58 MB), `MacroModel` (~7 MB), `FoodDatabase`, `ItalianFoodCatalog` (269 alimenti) |
| Retrocompatibilità AI | `ai/` | UI AI esterna **rimossa in v3.1.0** (`cleartextTrafficPermitted="false"`); `AiSettings.BACKUP_EXCLUDED_KEYS` mantiene l'esclusione permanente di eventuali `ai_api_key` legacy dai backup |
| Sapere quotidiano | `data/Knowledge*.kt` | 35 micro-lezioni bilingue EN+IT su 7 discipline, `KnowledgeEngine` (rotazione deterministica, streak, quiz `70..100`, bookmark, note) |
| Dati & Smartwatch | `data/` | `LocalStore` (SQLite), `LocalStoreValidation` (`gb_auto_sync_enabled`), `LocalStoreBackup` (ZIP streamabile, import crash-safe legacy `lookmax_*`), `DailyActions`, `HealthConnectSync` + `HealthConnectSyncJobService` (sync **1h**), `GadgetbridgeImporter` + `GadgetbridgeSyncJobService` (`JOB_ID = 4109`, `.db`/`.zip` + cartella SAF, sync **1h**, deduplica ±45 min), `WorkoutPlanModels` + `WorkoutPlanOcrParser.extractFromPdf()` + `WorkoutPlanValidator.applyPlanAsTemplates()`, `DailyQuotesCatalog` (120 frasi EN+IT), `ProgressIntelligence` |
| Widget Home (3) | `widget/` | `WidgetRenderer` (bitmap anello 270° Canvas + `WidgetSnapshotBuilder` + `WidgetUpdater`), `ScoreCompactWidgetProvider` (2×2), `RhythmWidgetProvider` (4×2 interattivo `ACTION_TOGGLE_ITEM`), `ProgressWidgetProvider` (4×2 Dashboard) |
| Piattaforma | `media/`, `reminders/`, `weather/`, `culture/` | `ImageProcessor` (JPEG/PNG atomico), promemoria locali, Open-Meteo HTTPS, PDF+TTS |
| Showcase debug | `src/debug/.../debug/ShowcaseSeeder.kt` | seeding demo solo in build debug tramite intent extra (`debug_seed_showcase`); no-op vuoto in release |

## Persistenza SQLite

```text
entities(type, id, payload JSON, created_at, updated_at)
entries(owner_id, date, value, status, notes)
settings(key, value)
```

Tipi attivi in `LocalStore.TYPES`: `tracker`, `task`, `challenge`, `garment`, `outfit`, `wear`, `subject`, `grade`, `exam`, `transaction`, `packing`, `wishlist`, `journal`, `plan`, `focus_session`, `food`, `sleep`, `gym_template`, `gym_workout`, `pdf_book`, `biometric`, `physique_photo`, `workout_plan`, `knowledge_progress`.

I tipi rimossi da v3.0.0 (`lookmax_item`, `lookmax_photo`) sono ignorati in sicurezza durante l'importazione di archivi ZIP storici (`LocalStoreBackup.legacyIgnoredTypes`), evitando errori di validazione media e senza copiare foto orfane in storage.

## SmartScoreEngine (`ProgressIntelligence.kt`)

Pesi base (somma esatta `1.00f`; solo moduli attivi con segnale giornaliero contribuiscono, nessuna penalità mattutina):
`track 0.24`, `tasks 0.17`, `food 0.15`, `gym 0.15`, `sleep 0.14`, `knowledge 0.06`, `challenges 0.05`, `social 0.02`, `school 0.01`, `money 0.01`.

## Smartwatch: Health Connect & Gadgetbridge

- **`HealthConnectSync`** importa in sola lettura 8 tipi di dato (`HealthDataType`: Sleep, Steps, Workouts, Resting HR, HRV, Active kcal, Total kcal, Distance).
- **`GadgetbridgeImporter`** legge offline export SQLite `.db`/`.zip` o cartelle SAF (nomi tabella validati via `Regex("^[A-Za-z0-9_]+$")`, schema dinamico via `PRAGMA table_info`).
- Entrambe le sorgenti condividono deduplica cross-source ±45 min, aggiustamento recupero `±12` punti su `RHR`/`HRV` e sync periodica opt-in ogni **1 ora** (`SYNC_INTERVAL_MS = 3_600_000L`, `JobScheduler`).

## Backlog futuro

- **Wear OS companion app**: non inclusa in `v3.1.0`; l'integrazione smartwatch usa **Health Connect** e **Gadgetbridge**.
