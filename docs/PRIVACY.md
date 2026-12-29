# Privacy e trattamento dei dati

**Ultima revisione:** 29 dicembre 2026 (v3.1.0)

Questo documento descrive il comportamento di Progress 1 Percent osservabile nel codice dell'applicazione. Si riferisce all'app Android e non ai servizi esterni eventualmente interrogati dall'utente (meteo e barcode alimentare).

## Sintesi

Progress 1 Percent è progettata come applicazione *offline-first*:

- non richiede registrazione, account o chiavi API esterne;
- non contiene telemetria proprietaria, advertising o tracciamento cross-app;
- tutti i moduli principali, il riconoscimento del cibo (`Swin Food-101 Q4` + `Macro Estimator`), la stima macro, l'**importazione di schede di allenamento PDF/cartacee** (`PdfRenderer` + ML Kit OCR locale), il Coach deterministico (`LocalCoachEngine`), la libreria di 120 frasi quotidiane e il **Daily Knowledge Studio** (35 micro-lezioni EN+IT con quiz) funzionano **100% offline**;
- conserva database, foto e preferenze nello spazio privato dell'app (`android:allowBackup="false"`);
- la UI dell'**Assistente AI esterno è stata rimossa in v3.1.0** e `network_security_config.xml` impone esclusivamente HTTPS (`cleartextTrafficPermitted="false"`); eventuali chiavi legacy (`ai_api_key`) restano sempre escluse dai backup ZIP/JSON (`AiSettings.BACKUP_EXCLUDED_KEYS`);
- le **foto dei progressi fisici** restano nello storage privato, richiedono consenso esplicito al primo utilizzo e sono **escluse di default dai backup** (opt-in);
- usa **Open-Meteo** e **Open Food Facts** soltanto per meteo e lookup codice a barre su azione esplicita dell'utente (solo HTTPS);
- integra **Health Connect** (sola lettura, permessi granulari) e **Gadgetbridge** (import locale offline `.db`/`.zip` o cartella SAF) con sincronizzazione periodica opt-in ogni **1 ora**;
- può trasmettere a Google metriche tecniche anonime o pseudonime di diagnostica generate dalle librerie ML Kit, descritte nella sezione dedicata.

## Dati trattati sul dispositivo

| Categoria | Esempi | Finalità |
|-----------|--------|-----------|
| Profilo | nome, peso, altezza, età | BMI, stime porzioni e modelli offline |
| Alimentazione | pasti, porzioni, calorie, macronutrienti, note, foto | diario alimentare, punteggio e catalogo italiano (269 alimenti) |
| Allenamento e schede | workout, serie, ripetizioni, carico, `startTime`, `workout_plan` | progressi, import offline PDF/OCR schede e deduplica orologio |
| Foto fisico (`physique_photo`) | scatti fronte/lato/retro e data | timeline visiva privata e confronto prima/dopo (nessuna stima massa grassa) |
| Sapere quotidiano (`knowledge_progress`) | ID lezione, data completamento, punteggio quiz, segnalibro e nota personale | progresso di apprendimento locale e serie nel Daily Knowledge Studio |
| Sonno e biometria orologio | ore, qualità, FC a riposo (`rhr`), HRV (`hrv`), kcal, distanza | punteggio recupero e storico da Health Connect / Gadgetbridge |
| Scuola, Finanze, Tracker, Impegni, Guardaroba, Cultura, Social | voti, esami, budget, abitudini, PDF letti offline, tempo d'uso social | gestione personale locale |
| Preferenze locali | tema, moduli, lingua, cartella backup/Gadgetbridge SAF | configurazione (`ai_api_key` legacy sempre esclusa dai backup) |

I dati strutturati sono memorizzati in `progress_one.db` (SQLite). Le foto sono salvate nella directory privata dell'app (`files/garments`). I modelli grandi vengono materializzati in `noBackupFilesDir`.

## Schede di allenamento PDF / OCR (100% offline)

L'importazione di schede di allenamento in **Corpo → Allenamento** avviene interamente sul dispositivo tramite `WorkoutPlanOcrParser.extractFromPdf()`:

- usa `PdfRenderer` nativo (API 35+ per testo selezionabile) con fallback OCR locale **Google ML Kit Text Recognition** per PDF scansionati o fotografie;
- **nessun PDF o immagine di scheda viene caricato su server esterni**;
- i dati estratti restano modificabili prima del salvataggio e possono essere applicati come template riutilizzabili (`workout_plan` / `gym_template`).

## Rimozione UI AI esterna e chiavi API

A partire dalla **v3.1.0**, l'interfaccia dell'Assistente AI esterno è stata rimossa da Impostazioni, Knowledge Reader e tab Physique:

- nessuna chiamata verso endpoint LLM esterni viene effettuata dall'app;
- `res/xml/network_security_config.xml` impone `cleartextTrafficPermitted="false"` su tutta l'app;
- la costante `AiSettings.BACKUP_EXCLUDED_KEYS` mantiene l'esclusione permanente di eventuali `ai_api_key` legacy da ogni export/import ZIP o JSON; nessuna chiave API è presente nel repository o nei log.

## Foto fisico (`physique_photo`)

- Consenso esplicito richiesto al primo ingresso nella tab **Physique** (`physique_consent_accepted`).
- Avviso non medico sempre visibile: solo tracking visivo e organizzazione allenamenti, nessuna stima automatica di massa grassa né giudizi sul corpo.
- L'eliminazione di un record rimuove anche il file immagine corrispondente (se non referenziato altrove).
- **Escluse di default dai backup ZIP/JSON** (`backup_include_physique_photos = false`). Possono essere incluse solo attivando esplicitamente lo switch nelle Impostazioni → Backup. Anche quando escluse dal backup, la pulizia locale (`cleanupOrphanedPhotos`) preserva sempre i file delle foto fisico locali.

## Richieste di rete

| Funzione | Destinatario | Dati trasmessi | Quando avviene |
|----------|--------------|-----------------|----------------|
| Ricerca città | `geocoding-api.open-meteo.com` (HTTPS) | testo città | su ricerca manuale |
| Previsioni meteo | `api.open-meteo.com` (HTTPS) | latitudine/longitudine | cache scaduta o refresh manuale |
| Lookup barcode | `world.openfoodfacts.org` (HTTPS) | codice a barre numerico | su scansione/ricerca utente |
| Diagnostica ML Kit | endpoint Google ML Kit (HTTPS) | metriche tecniche descritte sotto | inizializzazione/uso funzioni ML Kit |

## Smartwatch: Health Connect & Gadgetbridge (sola lettura, sync ogni 1 ora)

- **Health Connect**: ponte in sola lettura (Pixel Watch nativo; Galaxy Watch, Garmin, Amazfit e Fitbit tramite le rispettive app) con permessi granulari (`READ_SLEEP`, `READ_STEPS`, `READ_EXERCISE`, `READ_RESTING_HEART_RATE`, `READ_HEART_RATE_VARIABILITY`, `READ_ACTIVE_CALORIES_BURNED`, `READ_TOTAL_CALORIES_BURNED`, `READ_DISTANCE`). Se non disponibile sul dispositivo, degrada senza crash.
- **Gadgetbridge (100% offline)**: legge in locale database SQLite `.db` o archivi `.zip` esportati dall'utente, oppure monitora una cartella SAF scelta esplicitamente (`GadgetbridgeImporter` + `GadgetbridgeSyncJobService`). Nessun dato viene trasmesso in rete.
- **Frequenza e deduplica**: la sincronizzazione periodica opt-in tramite `JobScheduler` viene eseguita ogni **1 ora** (`3.600.000 ms`, disattivata di default) per entrambe le sorgenti, con deduplica cross-source ±45 minuti per evitare doppioni. Nessun dato biometrico lascia il dispositivo.

## Permessi Android

| Permesso | Uso | Carattere |
|----------|-----|-----------|
| `INTERNET` | meteo Open-Meteo e lookup barcode Open Food Facts (HTTPS) | opzionale |
| `POST_NOTIFICATIONS` | promemoria locali e azioni rapide | richiesto su Android 13+ |
| `RECEIVE_BOOT_COMPLETED` | ripianificazione promemoria, backup automatico e sync smartwatch (1h) | sistema |
| `PACKAGE_USAGE_STATS` | statistiche d'uso locali per Social Detox | accesso speciale opt-in |
| `SYSTEM_ALERT_WINDOW` | schermata di pausa del blocker social opt-in | opzionale |
| `FOREGROUND_SERVICE` / `MEDIA_PLAYBACK` / `SPECIAL_USE` | lettura PDF TTS Cultura e blocker social opt-in | opt-in |
| `android.permission.health.READ_*` | import smartwatch Health Connect in sola lettura | opzionale, granulare |

L'app **non dichiara `android.permission.CAMERA`**: usa il contratto fotocamera di sistema.

## Modelli AI on-device e diagnostica ML Kit

I modelli ONNX `swin_food101_q4.onnx` (~58 MB) e `macro_estimator.onnx` (~7 MB) vengono eseguiti esclusivamente in locale (vedi [AI_MODELS.md](AI_MODELS.md)). Le librerie Google ML Kit (barcode, Subject Segmentation, Text Recognition OCR) elaborano i contenuti localmente ma possono inviare a Google metriche tecniche diagnostiche secondo [l'informativa ML Kit](https://developers.google.com/ml-kit/android-data-disclosure).

## Backup, importazione ed esportazione

I backup ZIP streamabili (`manifest.json`, `data.json`, `photos/`) includono checksum SHA-256 e supportano export manuale e automatico periodico in una cartella SAF scelta dall'utente (`JobScheduler`).

- **`workout_plan`**, **`biometric`** e **`knowledge_progress`**: inclusi nei backup e ripristinati integralmente.
- **`physique_photo`**: **escluse di default**, incluse solo con opt-in esplicito (`backup_include_physique_photos = true`). La pulizia locale (`cleanupOrphanedPhotos`) preserva sempre i file locali anche quando esclusi dal backup.
- **Retrocompatibilità v2.2.0 (`lookmax_item`, `lookmax_photo`)**: il modulo è stato rimosso in v3.0.0; eventuali backup precedenti contenenti questi record (e relative foto) vengono importati senza crash scartando in sicurezza i tipi rimossi e non copiando le foto obsolete nello storage locale.
- **`ai_api_key`**: **mai esportata né importata** nei backup ZIP o JSON.

## Sicurezza e rilascio

- Nessuna password, chiave API, token o keystore nel repository.
- Le release pubbliche (`com.progressone.nativeapp`) sono firmate in CI tramite secret dell'ambiente protetto `production` e verificate con SHA-256, allineamento 16 KiB ZIP/ELF e `actions/attest-build-provenance`.
