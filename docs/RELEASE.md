# Procedura di rilascio — v2.1.0

La release Android `v2.1.0` (`versionCode = 2100`, `versionName = "2.1.0"`) è pubblicata da [`.github/workflows/android.yml`](../.github/workflows/android.yml). Il workflow costruisce e verifica le varianti debug e release, esegue i test su emulatore e, per i tag annotati `v*` inclusi in `main`, firma la variante production (`com.progressone.nativeapp`) e crea la GitHub Release con SHA-256, `provenance.txt` e attestazione GitHub firmata.

## Highlights (EN)

- **Editorial design system redesign** — neutral dark/light themes, single cobalt accent, flat cards, AA contrast, minimum 48 dp touch targets; glass effects, decorative gradients, and emoji icons removed.
- **Typed navigation and restructured Home** — `AppRoute`-based routing with legacy mapper (widget, notifications, Coach), 3-tab bottom bar (Today / Progress / Modules) with central quick-add FAB; Home consolidated into four blocks: score + streak, daily quote, Coach, and up to three next actions.
- **120 curated bilingual offline daily quotes** — EN + IT, deterministic date/context seed (max 3 per day), toggleable in Settings.
- **Optional external AI Coach** — OpenAI-compatible endpoint, OFF by default; LAN HTTP permitted strictly for private hosts, HTTPS enforced for public hosts; API key excluded from ZIP backups; silent deterministic fallback (`LocalCoachEngine`).
- **Extended Health Connect smartwatch bridge** — read-only sync of sleep, steps, workouts, resting HR, HRV, active/total kcal, and distance with cross-source deduplication (±45 min), watch badges, and 6-hour periodic `JobScheduler` sync.
- **Physique progress photos and workout-plan import/generation** — private storage with explicit consent, opt-in backup, and non-medical disclaimer; offline ML Kit OCR for paper workout sheets; AI vision workout-plan generator with per-action consent and offline template alternative.
- **Docs & Food-101 Q4 consistency fixes** — aligned all docs to `swin_food101_q4.onnx` (`60,448,784` bytes, ~58 MB Q4, SHA-256 `acfbf2d19eed6c5ede07c8d50c08f53efbaf2808ca74c144c154b6ba50db2881`).

## Novità (IT)

- **Ridisegno editoriale del design system** — temi neutri scuro/chiaro, singolo accento cobalto, card piatte, contrasto AA, touch target minimi 48 dp; rimossi effetti glass, gradienti decorativi e icone emoji.
- **Navigazione tipizzata e Home ristrutturata** — routing `AppRoute` con retrocompatibilità (widget, notifiche, Coach), bottom bar a 3 schede (Oggi / Progressi / Moduli) con FAB centrale per aggiunta rapida; Home ridotta a quattro blocchi: punteggio + serie, frase del giorno, Coach e massimo tre prossime azioni.
- **120 citazioni bilingui offline curate** — EN + IT, seed deterministico basato su data e contesto (max 3 al giorno), disattivabile nelle Impostazioni.
- **Coach AI esterno opzionale** — endpoint compatibile OpenAI, spento di default; HTTP consentito solo su LAN privata, HTTPS obbligatorio per host pubblici; chiave API esclusa dai backup ZIP; fallback deterministico silenzioso (`LocalCoachEngine`).
- **Bridge smartwatch esteso con Health Connect** — sincronizzazione in sola lettura di sonno, passi, allenamenti, FC a riposo, HRV, kcal attive/totali e distanza, con deduplica cross-source (±45 min), badge orologio e sync periodica ogni 6 ore via `JobScheduler`.
- **Foto progressi fisico e import/generazione schede** — archiviazione privata con consenso esplicito, backup opt-in e disclaimer non medico; OCR offline ML Kit per schede cartacee; generatore schede AI vision con consenso per singola azione e alternativa template offline.
- **Coerenza documentazione e Food-101 Q4** — allineati tutti i documenti a `swin_food101_q4.onnx` (`60.448.784` byte, ~58 MB Q4, SHA-256 `acfbf2d19eed6c5ede07c8d50c08f53efbaf2808ca74c144c154b6ba50db2881`).

## Trigger della pipeline

| Evento | Test, lint, build ed emulatore | GitHub Release |
|--------|--------------------------------|----------------|
| push a un ramo | sì | no |
| pull request | sì | no |
| esecuzione manuale | sì | no |
| push di un tag annotato `v*` su `main` | sì | sì, solo se non esiste già |

## Asset pubblicati per `v2.1.0`

| Asset | Contenuto |
|-------|-----------|
| `Progress1Percent_v2.1.0.apk` | APK production `com.progressone.nativeapp` (`arm64-v8a`) |
| `Progress1Percent_v2.1.0.apk.sha256` | checksum SHA-256 nel formato `sha256sum` |
| `provenance.txt` | provenienza build, firma, modelli e gate 16 KiB |

Il modello **Food-101 Q4** (`60.448.784` byte, ~58 MB) è compreso nell'APK e scaricato durante la build tramite `./scripts/download_food_model.sh` con verifica SHA-256. Non va mai aggiunto a Git.

## Secret di signing (`production` environment)

- `PROGRESS_RELEASE_KEYSTORE_BASE64`
- `PROGRESS_RELEASE_KEYSTORE_PASSWORD`
- `PROGRESS_RELEASE_KEY_ALIAS`
- `PROGRESS_RELEASE_KEY_PASSWORD`
- `PROGRESS_RELEASE_CERT_SHA256`

Il job di build ha solo `contents: read`; solo il job `release` accede ai secret e alle attestazioni OIDC (`actions/attest-build-provenance`).

## Verifica locale e pubblicazione

```bash
./scripts/download_food_model.sh
./gradlew --no-daemon --dependency-verification strict \
  testDebugUnitTest testReleaseUnitTest lintDebug lintRelease \
  assembleDebug assembleRelease bundleRelease
./gradlew --no-daemon --dependency-verification strict connectedDebugAndroidTest
```

Verifica allineamento 16 KiB e assenza del permesso `CAMERA`:

```bash
BT="$ANDROID_HOME/build-tools/36.0.0"
"$BT/zipalign" -c -P 16 4 app/build/outputs/apk/release/app-release-unsigned.apk
scripts/verify_elf_alignment.sh app/build/outputs/apk/release/app-release-unsigned.apk
"$BT/aapt" dump permissions app/build/outputs/apk/release/app-release-unsigned.apk | grep CAMERA || echo "No CAMERA permission (OK)"
```

## Verifica dell'utente

```bash
sha256sum --check Progress1Percent_v2.1.0.apk.sha256
"$ANDROID_HOME/build-tools/36.0.0/apksigner" verify --verbose --print-certs Progress1Percent_v2.1.0.apk
gh attestation verify Progress1Percent_v2.1.0.apk --repo borghifrancesco11-cell/progress-1-percent
```

## Checklist finale

- [x] `versionName = "2.1.0"` e `versionCode = 2100` allineati tra `app/build.gradle.kts` e `.github/workflows/android.yml`
- [x] Nessun file ONNX grande (`swin_food101_q4.onnx`), keystore o API key tracciato in Git
- [x] `testDebugUnitTest`, `testReleaseUnitTest`, `lintDebug`, `lintRelease`, `assembleDebug`, `assembleRelease`, `bundleRelease` e `connectedDebugAndroidTest` eseguiti
- [x] Gate 16 KiB (`zipalign`, `verify_elf_alignment.sh`) e assenza di `android.permission.CAMERA` verificati
- [x] Documentazione e screenshot rigenerati
