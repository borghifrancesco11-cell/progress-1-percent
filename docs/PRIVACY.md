# Privacy e trattamento dei dati

**Ultima revisione:** 29 dicembre 2026 (v3.0.0)

Questo documento descrive il comportamento di Progress 1 Percent osservabile nel codice dell'applicazione. Si riferisce all'app Android e non ai servizi esterni eventualmente configurati o interrogati dall'utente.

## Sintesi

Progress 1 Percent è progettata come applicazione *offline-first*:

- non richiede registrazione o account;
- non contiene telemetria proprietaria, advertising o tracciamento cross-app;
- tutti i moduli principali, il riconoscimento del cibo (`Swin Food-101 Q4` + `Macro Estimator`), la stima macro, l'OCR delle schede cartacee, il Coach deterministico (`LocalCoachEngine`), la libreria di 120 frasi quotidiane e il **Daily Knowledge Studio** (35 micro-lezioni EN+IT con quiz) funzionano **100% offline**;
- conserva database, foto e preferenze nello spazio privato dell'app (`android:allowBackup="false"`);
- l'eventuale **Assistente AI esterno** (`ai/`) è **spento di default** (`ai_enabled = false`), non usa SDK Gemini/Firebase AI, non invia mai dati senza tap esplicito dell'utente ed esclude sempre la chiave API dai backup ZIP/JSON;
- le **foto dei progressi fisici** restano nello storage privato, richiedono consenso esplicito al primo utilizzo, sono **escluse di default dai backup** (opt-in) e non vengono mai inviate a un endpoint AI senza conferma per ogni singola azione;
- usa **Open-Meteo** e **Open Food Facts** soltanto per meteo e lookup codice a barre su azione esplicita dell'utente;
- integra **Health Connect** in sola lettura con permessi granulari per tipo di dato (inclusi FC a riposo, HRV, calorie attive/totali e distanza);
- può trasmettere a Google metriche tecniche anonime o pseudonime di diagnostica generate dalle librerie ML Kit, descritte nella sezione dedicata.

## Dati trattati sul dispositivo

| Categoria | Esempi | Finalità |
|-----------|--------|-----------|
| Profilo | nome, peso, altezza, età | BMI, stime porzioni e modelli offline |
| Alimentazione | pasti, porzioni, calorie, macronutrienti, note, foto | diario alimentare, punteggio e catalogo italiano (269 alimenti) |
| Allenamento e schede | workout, serie, ripetizioni, carico, `startTime`, `workout_plan` | progressi, OCR display/schede e deduplica orologio |
| Foto fisico (`physique_photo`) | scatti fronte/lato/retro e data | timeline visiva privata e confronto prima/dopo (nessuna stima massa grassa) |
| Sapere quotidiano (`knowledge_progress`) | ID lezione, data completamento, punteggio quiz, segnalibro e nota personale | progresso di apprendimento locale e serie nel Daily Knowledge Studio |
| Sonno e biometria orologio | ore, qualità, FC a riposo (`rhr`), HRV (`hrv`), kcal, distanza | punteggio recupero e storico Health Connect |
| Scuola, Finanze, Tracker, Impegni, Guardaroba, Cultura, Social | voti, esami, budget, abitudini, PDF letti offline, tempo d'uso social | gestione personale locale |
| Preferenze e AI opzionale | tema, moduli, lingua, endpoint AI, modello, chiave API locale | configurazione (`ai_api_key` esclusa dai backup) |

I dati strutturati sono memorizzati in `progress_one.db` (SQLite). Le foto sono salvate nella directory privata dell'app (`files/garments`). I modelli grandi vengono materializzati in `noBackupFilesDir`.

## Assistente AI esterno (opzionale, spento di default)

Se l'utente abilita manualmente `AI ASSISTANT (OPTIONAL)` nelle Impostazioni:

- **Endpoint**: qualsiasi API compatibile OpenAI (`/v1/chat/completions`), inclusi server LAN locali (es. Ollama o LM Studio su `http://192.168.x.x:11434/v1`).
- **Sicurezza del trasporto**: `res/xml/network_security_config.xml` abilita il traffico cleartext a livello di piattaforma esclusivamente per consentire endpoint LAN privati scelti dall'utente; **a livello di codice**, `AiClient.validateEndpoint()` rifiuta qualsiasi URL `http://` verso host pubblici e accetta `http://` solo verso `localhost`, `127.0.0.1`, `10.0.2.2`, `.local`, `.lan` e reti private RFC 1918 (`10.0.0.0/8`, `172.16.0.0/12`, `192.168.0.0/16`). `WeatherService` e `FoodProductLookup` usano esclusivamente `https://`.
- **Dati inviati dal Coach (`Ask AI`)**: solo quando l'utente tocca esplicitamente *Ask AI*, viene inviato un payload JSON compatto e minimizzato contenente punteggi del giorno, streak, macro aggregati e ultimo workout — **mai foto**, mai nomi di note/transazioni/voti, mai dati grezzi non necessari. Un indicatore visibile mostra l'host di destinazione durante la richiesta. In caso di errore o timeout, l'app ricade silenziosamente sul `LocalCoachEngine` deterministico.
- **Generazione scheda da foto (vision)**: richiede AI attiva **e** una finestra di conferma esplicita per ogni singola azione che nomina l'host di destinazione. Viene inviata una sola volta la foto selezionata (ridimensionata e codificata JPEG) con un prompt che vieta stime di massa grassa o commenti sul corpo e chiede solo struttura JSON della scheda.
- **Chiave API**: salvata solo in `settings` locali, mai stampata nei log, mai committata nel repo e sempre esclusa da export/import ZIP e JSON (`AiSettings.BACKUP_EXCLUDED_KEYS`).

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
| lookup barcode | `world.openfoodfacts.org` (HTTPS) | codice a barre numerico | su scansione/ricerca utente |
| Coach AI esterno | host configurato dall'utente (HTTPS o LAN HTTP) | JSON compatto punteggi/macro/workout | solo su tap *Ask AI* |
| Approfondimento socratico AI | host configurato dall'utente (HTTPS o LAN HTTP) | solo titolo e disciplina della lezione | solo su tap *Ask a Socratic question* |
| Scheda da foto AI | host configurato dall'utente (HTTPS o LAN HTTP) | singola foto selezionata + prompt JSON | solo dopo conferma esplicita per singola azione |
| Diagnostica ML Kit | endpoint Google ML Kit (HTTPS) | metriche tecniche descritte sotto | inizializzazione/uso funzioni ML Kit |

## Health Connect (smartwatch, sola lettura)

L'app usa Health Connect come ponte unico (Pixel Watch nativo; Galaxy Watch, Garmin, Amazfit e Fitbit tramite le loro app). Richiede esclusivamente permessi in **sola lettura** (`READ_SLEEP`, `READ_STEPS`, `READ_EXERCISE`, `READ_RESTING_HEART_RATE`, `READ_HEART_RATE_VARIABILITY`, `READ_ACTIVE_CALORIES_BURNED`, `READ_TOTAL_CALORIES_BURNED`, `READ_DISTANCE`). Supporta concessioni parziali e sincronizzazione periodica opt-in ogni 6 ore (`JobScheduler`, disattivata di default). Nessun dato biometrico viene inviato a server esterni dall'app. Se Health Connect non è disponibile, l'app degrada senza crash.

## Permessi Android

| Permesso | Uso | Carattere |
|----------|-----|-----------|
| `INTERNET` | meteo, barcode e AI opzionale configurata dall'utente | opzionale |
| `POST_NOTIFICATIONS` | promemoria locali e azioni rapide | richiesto su Android 13+ |
| `RECEIVE_BOOT_COMPLETED` | ripianificazione promemoria, backup automatico e sync Health Connect | sistema |
| `PACKAGE_USAGE_STATS` | statistiche d'uso locali per Social Detox | accesso speciale opt-in |
| `SYSTEM_ALERT_WINDOW` | schermata di pausa del blocker social opt-in | opzionale |
| `FOREGROUND_SERVICE` / `MEDIA_PLAYBACK` / `SPECIAL_USE` | lettura PDF TTS Cultura e blocker social opt-in | opt-in |
| `android.permission.health.READ_*` | import smartwatch in sola lettura | opzionale, granulare |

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

- Nessuna password/token/keystore nel repository.
- Le release pubbliche (`com.progressone.nativeapp`) sono firmate in CI tramite secret dell'ambiente protetto `production` e verificate con SHA-256, allineamento 16 KiB ZIP/ELF e `actions/attest-build-provenance`.
