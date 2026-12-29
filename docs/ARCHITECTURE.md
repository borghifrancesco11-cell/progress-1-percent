# Architettura

Progress 1 Percent (`v3.0.0`) è un'applicazione Android Kotlin a modulo singolo basata su Jetpack Compose e Material 3. Tutti i dati strutturati sono salvati localmente in SQLite; foto, modelli ONNX e file binari risiedono nello spazio privato dell'app.

## Navigazione unificata per Hub (v3.0.0)

```text
MainActivity (NavigationBar adattiva 2–4 tab: Today · Body · Mind · Life + TopBar gear Settings + FAB "+" quick-add)
├── TodayScreen (Cockpit quotidiano completo)
│   ├── TodayHeroCard       HeroSurface, arco spezzato 270° 1%, serie, sintesi e pesi espandibili
│   ├── TodayRhythmCard     check-in live 1-tap abitudini/task + starter chip giorno 1
│   ├── TodayBodyStrip      striscia orizzontale Nutrizione · Allenamento · Recupero
│   ├── TodayKnowledgeCard  lezione Sophia del giorno + citazione + ripresa PDF TTS
│   └── Coach + max 2 urgenze + chip discreti moduli opzionali
├── BodyHubScreen (Body Pulse Strip + HubTabBar)
│   ├── FoodScreen          foto AI Q4, macro AI, catalogo italiano 269, barcode LRU
│   ├── GymScreen           Train (OCR scheda + schede salvate), History, Stats, Physique
│   └── SleepScreen         recupero, biometria orologio (RHR/HRV), badge "From watch"
├── MindHubScreen (HubTabBar)
│   ├── KnowledgeScreen     Daily Knowledge Studio (35 micro-lezioni EN+IT, 7 discipline, streak)
│   ├── CultureScreen       lettore PDF offline con Android TTS
│   ├── SchoolScreen        materie, voti pesati ed esami
│   └── SocialScreen        monitor Digital Wellbeing + blocker opt-in senza AccessibilityService
├── LifeHubScreen (HubTabBar)
│   └── CalendarScreen / SummaryScreen / TrackScreen / TasksScreen / ChallengesScreen / FinanceScreen / WardrobeScreen
├── KnowledgeReaderScreen   reader editoriale full-screen (Serif, quiz 3 domande, nota, AI socratica opzionale)
└── SettingsScreen          lingua, tema Obsidian Pine / Botanical Paper, moduli/preset, AI opzionale, Health Connect, backup opt-in
```

Le route legacy (`food`, `gym`, `sleep`, `culture`, `school`, `social`, `track`, `tasks`, `calendar`, `summary`, `challenges`, `money`, `wardrobe`, `knowledge`, `lookmax` → `Today`) continuano a funzionare tramite `AppRoute.fromLegacyRoute()`.

## Livelli

| Livello | Package | Responsabilità |
|---------|---------|----------------|
| Design System | `ui/Design.kt` | palette **Obsidian Pine** (dark) e **Botanical Paper** (light) centrata sul verde del logo (`#92F8D5`, `#206055`, `#E3FFF7`), container M3 completi, `HeroSurface`, `BrandArcMark`, `HubTabBar`, `ProgressRing` 270°, zero `Color(0x...)` fuori da `Design.kt` |
| Navigazione | `ui/AppRoute.kt` | `AppRoute` tipizzata a 4 Hub, `visibleTopLevelTabs()`, `fromLegacyRoute()`, `QuickAddCatalog`, `isAccessible()` |
| AI locale | `foodvision/` | `Food101Classifier` (Swin Q4 ~58 MB), `MacroModel` (~7 MB), `FoodDatabase`, `ItalianFoodCatalog` (269 alimenti) |
| AI esterna (opzionale) | `ai/` | `AiSettings` (default OFF, `ai_api_key` esclusa dai backup), `AiContextBuilder` (JSON minimizzato), `AiClient` (`askCoach`, `askSocraticDeepDive`, `sendVisionJsonRequest`) |
| Sapere quotidiano | `data/Knowledge*.kt` | 35 micro-lezioni bilingue EN+IT su 7 discipline, `KnowledgeEngine` (rotazione deterministica, streak, quiz `70..100`, bookmark, note) |
| Dati | `data/` | `LocalStore` (SQLite), `LocalStoreValidation`, `LocalStoreBackup` (ZIP streamabile, import retrocompatibile crash-safe per `lookmax_item`/`lookmax_photo` legacy), `DailyActions`, `HealthConnectSync` + `HealthConnectSyncJobService`, `WorkoutPlanModels` + `WorkoutPlanOcrParser`, `DailyQuotesCatalog` (120 frasi EN+IT), `ProgressIntelligence` |
| Piattaforma | `media/`, `reminders/`, `weather/`, `culture/`, `widget/` | `ImageProcessor` (JPEG/PNG atomico), promemoria locali, Open-Meteo HTTPS, PDF+TTS, widget nativo allineato alla palette Obsidian Pine |
| Showcase debug | `src/debug/.../debug/ShowcaseSeeder.kt` | seeding demo solo in build debug tramite intent extra (`debug_seed_showcase`); no-op vuoto in release |

## Persistenza SQLite

```text
entities(type, id, payload JSON, created_at, updated_at)
entries(owner_id, date, value, status, notes)
settings(key, value)
```

Tipi attivi in `LocalStore.TYPES`: `tracker`, `task`, `challenge`, `garment`, `outfit`, `wear`, `subject`, `grade`, `exam`, `transaction`, `packing`, `wishlist`, `journal`, `plan`, `focus_session`, `food`, `sleep`, `gym_template`, `gym_workout`, `pdf_book`, `biometric`, `physique_photo`, `workout_plan`, `knowledge_progress`.

I tipi rimossi da v2.2.0 (`lookmax_item`, `lookmax_photo`) sono ignorati in sicurezza durante l'importazione di archivi ZIP storici (`LocalStoreBackup.legacyIgnoredTypes`), evitando errori di validazione media e senza copiare foto orfane in storage.

## SmartScoreEngine (`ProgressIntelligence.kt`)

Pesi base (somma esatta `1.00f`; solo moduli attivi con segnale giornaliero contribuiscono, nessuna penalità mattutina):
`track 0.24`, `tasks 0.17`, `food 0.15`, `gym 0.15`, `sleep 0.14`, `knowledge 0.06`, `challenges 0.05`, `social 0.02`, `school 0.01`, `money 0.01`.

## Health Connect e recovery score

`HealthConnectSync` importa in sola lettura 8 tipi di dato (`HealthDataType`: Sleep, Steps, Workouts, Resting HR, HRV, Active kcal, Total kcal, Distance) con deduplica cross-source (±45 min), aggiustamento `±12` punti su `RHR`/`HRV` e sync periodica opt-in ogni 6 ore (`JobScheduler`).

## Backlog futuro

- **Wear OS companion app**: non inclusa in `v3.0.0`; l'integrazione smartwatch attuale usa esclusivamente **Health Connect**.
