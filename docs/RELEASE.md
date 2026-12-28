# Procedura di rilascio — v2.2.0

La release Android `v2.2.0` (`versionCode = 2200`, `versionName = "2.2.0"`) è pubblicata da [`.github/workflows/android.yml`](../.github/workflows/android.yml). Il workflow costruisce e verifica le varianti debug e release, esegue i test su emulatore e, per i tag annotati `v*` inclusi in `main`, firma la variante production (`com.progressone.nativeapp`) e crea la GitHub Release con SHA-256, `provenance.txt` e attestazione GitHub firmata.

## Highlights (EN)

- **Unified Home Live Module Hub** above the fold: slim 76 dp single-numeral Hero ring, live 2-column grid of all enabled modules grouped into Daily / Body & Care / Mind & Life (adaptive flat layout when ≤ 4 modules, odd-count wide strip promotion = zero orphan rows, disabled modules absent), compact Coach card, urgent-only priorities (max 2), editorial daily quote colophon with Customize link.
- **Balanced 3-tab bottom bar** (`Today` / `Progress` / `Settings`) with unified quick-add FAB; consistent `Back` navigation returning to the originating tab; unified today-due task counts; `pdf_book` loaded into `AppSnapshot` for live Culture progress.
- **New Care & Look (`lookmax`) module**: non-toxic, non-medical daily routine with AM/PM/Weekly checklist (11 defaults, custom steps, ISO-week tracking, streaks), live synergy strip linking Sleep/Gym/Food/Wardrobe, 7-day consistency analytics, and `LocalCoachEngine.lookmax()`.
- **Optional consent-gated private check-in photos** (Front/Side/Posture) excluded from ZIP backups by default (preserved locally on orphan cleanup); zero facial scores, zero external AI uploads.
- **Rebalanced `SmartScoreEngine` weights**: 6% allocated to `lookmax` (exact sum `1.00f`); returns `null` when 0 care steps are logged today so morning scores are never penalized.

## Novità (IT)

- **Hub Moduli Live unificato nella Home sopra la piega**: anello Hero compatto da 76 dp a numero singolo, griglia live a 2 colonne dei moduli attivi raggruppati in Oggi / Corpo e Cura / Mente e Vita (layout piatto adattivo con ≤ 4 moduli, promozione a striscia larga per conteggi dispari = zero righe orfane, moduli disattivati assenti), card Coach compatta, priorità solo urgenti (max 2), citazione editoriale giornaliera con link *Personalizza moduli*.
- **Bottom bar a 3 schede bilanciate** (`Oggi` / `Progressi` / `Impostazioni`) con FAB `+` unificato; navigazione Indietro coerente che ritorna alla scheda di origine; conteggi unificati dei task in scadenza oggi; `pdf_book` caricato in `AppSnapshot` per progressi Cultura live.
- **Nuovo modulo Cura e Look (`lookmax`)**: routine quotidiana non tossica e non medica con checklist AM/PM/Settimanale (11 predefiniti, passi personalizzati, settimana ISO lunedì–domenica, serie), striscia sinergie live collegata a Sonno/Palestra/Alimentazione/Guardaroba, analisi di costanza a 7 giorni e `LocalCoachEngine.lookmax()`.
- **Foto check-in private opzionali con consenso esplicito** (Fronte/Lato/Postura) escluse di default dai backup ZIP (preservate localmente dalla pulizia file orfani); zero punteggi facciali, zero invii ad AI esterne.
- **Pesi `SmartScoreEngine` riequilibrati**: 6% assegnato a `lookmax` (somma esatta `1.00f`); restituisce `null` con 0 passi registrati oggi per evitare penalità mattutine.

## Asset pubblicati per `v2.2.0`

| Asset | Contenuto |
|-------|-----------|
| `Progress1Percent_v2.2.0.apk` | APK production `com.progressone.nativeapp` (`arm64-v8a`) |
| `Progress1Percent_v2.2.0.apk.sha256` | checksum SHA-256 nel formato `sha256sum` |
| `provenance.txt` | provenienza build, firma, modelli e gate 16 KiB |

Il modello **Food-101 Q4** (`60.448.784` byte, ~58 MB, SHA-256 `acfbf2d19eed6c5ede07c8d50c08f53efbaf2808ca74c144c154b6ba50db2881`) è scaricato tramite `./scripts/download_food_model.sh` e non viene mai tracciato in Git.

## Verifica locale

```bash
./scripts/download_food_model.sh
./gradlew --no-daemon --dependency-verification strict \
  testDebugUnitTest testReleaseUnitTest lintDebug lintRelease \
  assembleDebug assembleRelease bundleRelease
./gradlew --no-daemon --dependency-verification strict connectedDebugAndroidTest
```

## Checklist finale

- [x] `versionName = "2.2.0"` e `versionCode = 2200` allineati tra `app/build.gradle.kts` e `.github/workflows/android.yml`
- [x] Nessun file ONNX grande (`swin_food101_q4.onnx`), keystore o API key tracciato in Git
- [x] `testDebugUnitTest`, `testReleaseUnitTest`, `lintDebug`, `lintRelease`, `assembleDebug`, `assembleRelease`, `bundleRelease` e `connectedDebugAndroidTest` eseguiti
- [x] Gate 16 KiB (`zipalign`, `verify_elf_alignment.sh`) e assenza di `android.permission.CAMERA` verificati
- [x] Documentazione e screenshot rigenerati (`screen_home.png`, `screen_lookmax.png`, `screen_settings.png`)
