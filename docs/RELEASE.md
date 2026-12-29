# Procedura di rilascio — v3.0.0

La release Android `v3.0.0` (`versionCode = 3000`, `versionName = "3.0.0"`) è pubblicata da [`.github/workflows/android.yml`](../.github/workflows/android.yml). Il workflow costruisce e verifica le varianti debug e release, esegue i test su emulatore e, per i tag annotati `v*` inclusi in `main`, firma la variante production (`com.progressone.nativeapp`) e crea la GitHub Release con SHA-256, `provenance.txt` e attestazione GitHub firmata.

## Highlights (EN)

- **Obsidian Pine & Logo Mint visual identity (`ui/Design.kt`)**: anchored on the launcher logo (`#92F8D5`, `#206055`, `#E3FFF7` on `#07090C`) plus the paired **Botanical Paper** light theme (`#F4F7F5` / `#165C4F`). Complete Material 3 container tokens eliminate default purple pills across the entire app; upgraded `ProgressRing` to the **270° open-bottom 1% split-arc**; synced home widget palette.
- **Unified non-silo navigation (Today · Body · Mind · Life)**: replaced 11 disconnected mini-app destinations with 4 cohesive hubs, adaptive 2–4 tab bottom bar, and Settings moved to the TopBar gear icon. Full backward compatibility via `AppRoute.fromLegacyRoute()`.
- **Complete interactive Today Cockpit**: Hero 1% arc with streak pill and expandable weights, live 1-tap habits & tasks (`DailyActions`) with Day-1 starter chips, horizontal Body Pulse Strip, integrated Daily Knowledge + Quote + PDF resume card, local Coach, max 2 urgent alerts, and quiet optional glance chips.
- **Sophia-inspired Daily Knowledge Studio**: 35 curated offline bilingual micro-lessons (EN + IT) across 7 disciplines (Philosophy, History, Science, Economics, Geopolitics, Psychology, Literature & Art), distraction-free Serif reader, 3-question interactive retention quizzes, streak & mastery bars, bookmarks, notes, `knowledge_progress` backup round-trip, SmartScore `knowledge` weight (`6%`, sum `1.00f`), and optional AI Socratic Deep-Dive (OFF by default).
- **Removed `Care & Look` (`lookmax`)**: cleanly removed from UI, routes, scoring, Coach, Settings, and docs — with crash-safe legacy ZIP import ignoring `lookmax_item` / `lookmax_photo` and their photos without crashing or creating orphans.
- **Overhauled GitHub showcase**: custom SVG brand banner (`docs/assets/banner.svg`) and 6 populated dark/light screenshots produced via a debug-only `ShowcaseSeeder` (no-op in release builds).

## Novità (IT)

- **Identità visiva Pino Ossidiana & verde del logo (`ui/Design.kt`)**: palette dark `#07090C` / `#92F8D5` / `#206055` / `#E3FFF7` e tema chiaro **Carta Botanica** `#F4F7F5` / `#165C4F`, container Material 3 completi (eliminate le pillole viola di default in tutta l'app), anello `ProgressRing` ad **arco spezzato 1% a 270°**, widget home sincronizzato.
- **Navigazione unificata senza compartimenti stagni (Oggi · Corpo · Mente · Vita)**: 4 hub coerenti con bottom bar adattiva (2–4 tab) e Impostazioni spostate sull'icona ingranaggio nella TopBar. Piena retrocompatibilità tramite `AppRoute.fromLegacyRoute()`.
- **Cockpit Oggi interattivo**: Hero 1% espandibile, check-in 1-tap di abitudini e attività con chip iniziali al giorno 1, striscia orizzontale Corpo, card Sapere + citazione + ripresa PDF, Coach locale, max 2 urgenze e chip discreti per i moduli opzionali.
- **Daily Knowledge Studio (ispirato a Sophia)**: 35 micro-lezioni offline bilingue EN+IT su 7 discipline, reader editoriale Serif senza distrazioni, quiz interattivi da 3 domande con spiegazioni, streak e barre di padronanza, segnalibri, appunti, backup `knowledge_progress`, peso `knowledge` 6% in `SmartScoreEngine` e approfondimento socratico AI opzionale (spento di default).
- **Rimozione di `Care & Look` (`lookmax`)**: rimosso completamente da UI, route, punteggio, Coach, Impostazioni e docs, con importazione retrocompatibile crash-safe dei backup v2.2.0.
- **Restyling pagina GitHub**: banner SVG brand (`docs/assets/banner.svg`) e 6 screenshot popolati (dark + light) generati con `ShowcaseSeeder` solo debug (no-op in release).

## Cronologia precedente (`v2.2.0` / `v2.1.0`)

- `v2.2.0` (`versionCode = 2200`): hub moduli live in Home e primo modulo Care & Look (rimosso in `v3.0.0`).
- `v2.1.0` (`versionCode = 2100`): design system editoriale, AI esterna opzionale OpenAI-compatible, bridge Health Connect smartwatch esteso (RHR/HRV/kcal/distanza + deduplica ±45 min), foto fisico + OCR schede cartacee, 120 citazioni offline EN+IT, Culture PDF TTS.

## Asset pubblicati per `v3.0.0`

| Asset | Contenuto |
|-------|-----------|
| `Progress1Percent_v3.0.0.apk` | APK production `com.progressone.nativeapp` (`arm64-v8a`) |
| `Progress1Percent_v3.0.0.apk.sha256` | checksum SHA-256 nel formato `sha256sum` |
| `provenance.txt` | provenienza build, firma, modelli e gate 16 KiB |

Il modello **Food-101 Q4** (`60.448.784` byte, ~58 MB, SHA-256 `acfbf2d19eed6c5ede07c8d50c08f53efbaf2808ca74c144c154b6ba50db2881`) è scaricato tramite `./scripts/download_food_model.sh` e non viene mai tracciato in Git.
