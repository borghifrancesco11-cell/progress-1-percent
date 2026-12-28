# Architettura

Progress 1 Percent è un'applicazione Android Kotlin a modulo singolo basata su Jetpack Compose e Material 3. Tutti i dati strutturati sono salvati localmente in SQLite; foto, modelli ONNX e file binari risiedono nello spazio privato dell'app.

## Navigazione tipizzata e shell (v2.2.0)

```text
MainActivity (NavigationBar 3 tab: Today · Progress · Settings + FAB "+" quick-add)
├── TodayScreen (slim 76dp Hero ring, Live Module Hub 2 colonne raggruppato per dominio, Coach, max 2 urgenze, Quote colophon)
├── ProgressHubScreen (tab: Calendar/Heatmap · Summary · Challenges)
├── SettingsScreen (lingua, tema, moduli/preset, AI opzionale, Health Connect, backup opt-in)
├── QuickAddSheet (bottom sheet unificato per i form dei moduli attivi)
└── AppRoute (sealed class tipizzata + mapper da vecchie stringhe route; lastTopLevelTab coerente)
    ├── FoodScreen            foto AI Q4, macro AI, catalogo italiano 269, barcode LRU
    ├── GymScreen             Train (OCR scheda + schede salvate), History, Stats, Physique
    ├── SleepScreen           recupero, biometria orologio (RHR/HRV), badge "From watch"
    ├── LookmaxScreen         Care & Look: routine AM/PM/Weekly, sinergie live, costanza 7g, check-in privati
    ├── CultureScreen         lettore PDF offline con Android TTS
    ├── SocialScreen          monitor Digital Wellbeing + blocker opt-in senza AccessibilityService
    └── SchoolScreen / FinanceScreen / TrackScreen / TasksScreen / WardrobeScreen
```

## Livelli

| Livello | Package | Responsabilità |
|---------|---------|----------------|
| Design System | `ui/Design.kt` | palette editoriale neutra (dark/light), singolo accento cobalto, `Space*`, `Radius*`, zero `Color(0x...)` fuori da `Design.kt` |
| Navigazione | `ui/AppRoute.kt` | `AppRoute` tipizzata, `fromLegacyRoute()` (compatibilità widget, notifiche, Coach), `QuickAddCatalog`, `isAccessible()` |
| AI locale | `foodvision/` | `Food101Classifier` (Swin Q4 ~58 MB), `MacroModel` (~7 MB), `FoodDatabase`, `ItalianFoodCatalog` (269 alimenti) |
| AI esterna (opzionale) | `ai/` | `AiSettings` (default OFF, `ai_api_key` esclusa dai backup), `AiContextBuilder` (JSON minimizzato), `AiClient` (OpenAI-compatible HTTPS / LAN HTTP) |
| Dati | `data/` | `LocalStore` (SQLite), `LocalStoreValidation`, `LocalStoreBackup` (ZIP streamabile, foto fisico opt-in), `HealthConnectSync` + `HealthConnectSyncJobService`, `WorkoutPlanModels` + `WorkoutPlanOcrParser`, `DailyQuotesCatalog` (120 frasi EN+IT) + `DailyQuoteSelector`, `ProgressIntelligence` |
| Piattaforma | `media/`, `reminders/`, `weather/`, `culture/`, `widget/` | `ImageProcessor` (JPEG/PNG atomico, Base64 JPEG vision), promemoria locali, Open-Meteo HTTPS, PDF+TTS, widget nativo |

## Persistenza SQLite

```text
entities(type, id, payload JSON, created_at, updated_at)
entries(owner_id, date, value, status, notes)
settings(key, value)
```

Tipi principali in `LocalStore.TYPES`: `tracker`, `task`, `challenge`, `garment`, `outfit`, `wear`, `subject`, `grade`, `exam`, `transaction`, `packing`, `wishlist`, `journal`, `plan`, `focus_session`, `food`, `sleep`, `gym_template`, `gym_workout`, `pdf_book`, `biometric`, `physique_photo`, `workout_plan`, **`lookmax_item`**, **`lookmax_photo`**.

## Health Connect e recovery score

`HealthConnectSync` importa in sola lettura 8 tipi di dato (`HealthDataType`: Sleep, Steps, Workouts, Resting HR, HRV, Active kcal, Total kcal, Distance).

- **Deduplica cross-source**: `HealthConnectMapper.hasOverlappingEntry()` confronta `hcId` e finestre temporali (±45 minuti), gestendo sia il sonno a cavallo della mezzanotte sia gli allenamenti manuali (`startTime`) rispetto a quelli importati dall'orologio (`startMs`/`endMs`).
- **Recovery score adattato**: `HealthConnectMapper.adjustRecoveryScore()` applica un aggiustamento limitato (`±12` punti) a partire da `RHR` e `HRV` del giorno, condiviso tra `SleepScreen`, `DailyProgressEngine` e `LocalCoachEngine`.
- **Sync periodica**: `HealthConnectSyncJobService` (`JOB_ID = 4108`, ogni 6 ore, opt-in `hc_auto_sync_enabled`) tramite `JobScheduler` nativo (nessuna dipendenza WorkManager).

## Foto fisico e schede allenamento

- Le foto `physique_photo` (`front`/`side`/`back`) sono salvate in locale tramite `ImageProcessor.saveJpeg()`, protette da consenso esplicito (`physique_consent_accepted`), escluse di default dal backup (`backup_include_physique_photos = false`) e cancellate insieme al record.
- Le schede `workout_plan` possono nascere da tre fonti distinte e trasparenti: **AI vision** (con conferma per singola azione e validazione JSON stretta in `WorkoutPlanValidator`), **OCR cartaceo offline** (`WorkoutPlanOcrParser` + ML Kit) oppure **modello offline deterministico** (`GymDefaults` + profilo). Ogni giorno della scheda può essere avviato direttamente in `GymSession`.

## Backlog futuro

- **Wear OS companion app**: non inclusa in v2.1.0; l'integrazione smartwatch attuale usa esclusivamente il ponte standard **Health Connect** (compatibile con Pixel Watch, Galaxy Watch, Garmin, Amazfit e Fitbit senza SDK proprietari).
