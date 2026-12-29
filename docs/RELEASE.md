# Procedura di rilascio — v3.1.0

La release Android `v3.1.0` (`versionCode = 3100`, `versionName = "3.1.0"`) è pubblicata da [`.github/workflows/android.yml`](../.github/workflows/android.yml). Il workflow costruisce e verifica le varianti debug e release, esegue i test su emulatore e, per i tag annotati `v*` inclusi in `main`, firma la variante production (`com.progressone.nativeapp`) e crea la GitHub Release con SHA-256, `provenance.txt` e attestazione GitHub firmata.

## Highlights (EN)

- **Pure AMOLED Black (`#000000`) & Material 3 surfaces (`ui/Design.kt`)**: borderless neutral tonal cards (`#101211` / `#191D1B`), logo-green focal accents (`#92F8D5`, `#206055`, `#E3FFF7`), pure `#000000` bottom navigation bar and widgets, `16.dp` FAB, and the paired **Botanical Paper** light theme (`#F4F7F5` / `#165C4F`).
- **Balanced Home & unified sans-serif typography**: resized horizontal `114.dp` Hero card, removed Sophia and `"Log your first meal"` Coach clutter from Today, applied a single `AppFontFamily = FontFamily.SansSerif` across all 15 `Typography` styles and the lesson reader (`SERIF=0`), and trimmed redundant copy across hubs.
- **Offline PDF workout plan import & apply**: import printed/digital workout sheets directly in **Body → Training** via `WorkoutPlanOcrParser.extractFromPdf()` (`PdfRenderer` API 35+ native text with on-device ML Kit OCR fallback), edit sets/reps/rest, and tap **Save & apply plan** (`WorkoutPlanValidator.applyPlanAsTemplates()`) with `"ACTIVE"` plan badges.
- **External AI Coach UI removed & HTTPS hardened**: removed External AI configuration/buttons from Settings, Knowledge Reader, and Physique, and switched `network_security_config.xml` to `cleartextTrafficPermitted="false"`. Legacy `ai_api_key` remains excluded from all ZIP/JSON backups (`AiSettings.BACKUP_EXCLUDED_KEYS`).
- **Gadgetbridge offline sync + hourly (`1h`) smartwatch interval**: added `GadgetbridgeImporter` + `GadgetbridgeSyncJobService` (`JOB_ID = 4109`) for read-only `.db`/`.zip` SQLite exports and SAF folder auto-sync with ±45-min cross-source deduplication and watch badges. Set periodic background sync to **1 hour** (`3,600,000 ms`) for both Health Connect and Gadgetbridge.
- **3 Home Screen Widgets**: added compact **1% Score** (`ScoreCompactWidgetProvider`, 2×2 Canvas split-arc ring) and interactive **Today's Rhythm** (`RhythmWidgetProvider`, 4×2 1-tap checklist) alongside the upgraded **Daily Dashboard** (`ProgressWidgetProvider`, 4×2).
- **Simpler Mind & 4-tab Life Hub**: collapsed all 35 lessons/quiz filters under **`All lessons & quizzes`** in Mind → Knowledge (auto-expands from discipline bars); reorganized Life into 4 clean Material 3 tabs (**Routine** [`Habits | Tasks`], **History** [`Calendar | Summary | Challenges`], **Money**, **Wardrobe**) preserving full legacy route compatibility.

## Novità (IT)

- **Nero AMOLED puro (`#000000`) & Material 3 (`ui/Design.kt`)**: card tonali senza bordi (`#101211` / `#191D1B`), dettagli focali nel verde del logo (`#92F8D5`, `#206055`, `#E3FFF7`), bottom bar e widget `#000000`, FAB da `16.dp` e tema chiaro **Carta Botanica** (`#F4F7F5` / `#165C4F`).
- **Home bilanciata e tipografia sans-serif unificata**: Hero orizzontale ridimensionato (`114.dp`), rimossi Sophia e la card `"Log your first meal"` dalla Home, applicato un unico carattere `AppFontFamily = FontFamily.SansSerif` a tutta l'app incluso il reader lezioni (`SERIF=0`) e ripuliti testi superflui in tutti gli hub.
- **Importazione offline schede PDF e applicazione diretta**: importa la tua scheda PDF in **Corpo → Allenamento** tramite `WorkoutPlanOcrParser.extractFromPdf()` (`PdfRenderer` + fallback OCR ML Kit locale), modifica esercizi/serie/ripetizioni/recuperi e premi **Salva e applica scheda** (`WorkoutPlanValidator.applyPlanAsTemplates()`) con badge `"ATTIVA"`.
- **Rimozione UI AI esterna e solo HTTPS**: rimossa la configurazione AI esterna da Impostazioni, reader Sapere e Physique; impostato `cleartextTrafficPermitted="false"` in `network_security_config.xml`. Eventuali `ai_api_key` legacy restano sempre escluse dai backup (`AiSettings.BACKUP_EXCLUDED_KEYS`).
- **Gadgetbridge offline + sincronizzazione smartwatch ogni ora (`1h`)**: aggiunto `GadgetbridgeImporter` + `GadgetbridgeSyncJobService` (`JOB_ID = 4109`) per importazione `.db`/`.zip` SQLite e cartella SAF automatica in sola lettura, deduplica ±45 min e badge `"da orologio"`. Sync periodica impostata a **1 ora** sia per Health Connect sia per Gadgetbridge.
- **3 widget schermata Home**: nuovi widget **1% Score** (`ScoreCompactWidgetProvider`, 2×2 con anello Canvas) e **Ritmo di oggi** interattivo (`RhythmWidgetProvider`, 4×2 con check-in diretto) insieme al rinnovato **Dashboard giornaliera** (`ProgressWidgetProvider`, 4×2).
- **Mente più pulita e Life a 4 tab**: catalogo delle 35 lezioni e filtri quiz racchiusi nel menu a tendina **`Tutte le lezioni e i quiz`** in Mente → Sapere; hub Vita riorganizzato in 4 tab Material 3 (**Routine** [`Abitudini | Attività`], **Storico** [`Calendario | Riepilogo | Sfide`], **Finanze**, **Guardaroba**) mantenendo tutte le route legacy.

## Cronologia precedente

- **`v3.0.0`** (`versionCode = 3000`): architettura a 4 hub (Today · Body · Mind · Life), tema Obsidian Pine & Botanical Paper, Daily Knowledge Studio (35 micro-lezioni EN+IT con quiz), rimozione modulo `Care & Look` (`lookmax`) con importazione retrocompatibile sicura.
- **`v2.2.0`** (`versionCode = 2200`): hub moduli live in Home e primo modulo Care & Look (rimosso in `v3.0.0`).
- **`v2.1.0`** (`versionCode = 2100`): design system editoriale, bridge Health Connect smartwatch esteso (RHR/HRV/kcal/distanza + deduplica ±45 min), foto fisico + OCR schede cartacee, 120 citazioni offline EN+IT, Culture PDF TTS.

## Asset pubblicati per `v3.1.0`

| Asset | Contenuto |
|-------|-----------|
| `Progress1Percent_v3.1.0.apk` | APK production `com.progressone.nativeapp` (`arm64-v8a`) |
| `Progress1Percent_v3.1.0.apk.sha256` | checksum SHA-256 nel formato `sha256sum` |
| `provenance.txt` | provenienza build, firma, modelli e gate 16 KiB |

Il modello **Food-101 Q4** (`60.448.784` byte, ~58 MB, SHA-256 `acfbf2d19eed6c5ede07c8d50c08f53efbaf2808ca74c144c154b6ba50db2881`) è scaricato tramite `./scripts/download_food_model.sh` e non viene mai tracciato in Git.
