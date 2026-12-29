<p align="center">
  <img src="docs/assets/banner.svg" alt="Progress 1 Percent — Body, Mind & Life, offline-first" width="100%" />
</p>

<p align="center">
  <a href="https://github.com/borghifrancesco11-cell/progress-1-percent/releases"><img src="https://img.shields.io/github/v/release/borghifrancesco11-cell/progress-1-percent?label=release&color=165C4F&labelColor=0E1312" alt="Latest release" /></a>
  <img src="https://img.shields.io/badge/Kotlin-2.2.21-165C4F?labelColor=0E1312" alt="Kotlin 2.2.21" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-165C4F?labelColor=0E1312" alt="Jetpack Compose Material 3" />
  <img src="https://img.shields.io/badge/minSdk-26-165C4F?labelColor=0E1312" alt="minSdk 26" />
  <img src="https://img.shields.io/badge/EN%20%2F%20IT-offline--first-165C4F?labelColor=0E1312" alt="Bilingual offline-first" />
  <a href="#privacy--data"><img src="https://img.shields.io/badge/account-none-165C4F?labelColor=0E1312" alt="No account required" /></a>
</p>

<p align="center">
  <strong>Progress 1 Percent (v3.0.0)</strong> is a compact, <em>offline-first</em> Android personal growth OS built in Kotlin &amp; Jetpack Compose — available in <strong>English and Italian</strong>.<br />
  Instead of disconnected mini-apps, it unites habits, tasks, nutrition AI, training, sleep recovery, 35 daily micro-lessons with quizzes, PDF audio reading, finance, and wardrobe around a single logo-green <strong>Today</strong> cockpit.
</p>

---

## Visual Tour

| Today Cockpit (Obsidian Pine) | Daily Knowledge Studio | Editorial Reader &amp; Quiz |
| :---: | :---: | :---: |
| <img src="docs/screenshots/screen_today.png" alt="Today daily cockpit dark" width="240" /> | <img src="docs/screenshots/screen_knowledge.png" alt="Daily Knowledge Studio" width="240" /> | <img src="docs/screenshots/screen_lesson_reader.png" alt="Editorial lesson reader and quiz" width="240" /> |

| Body Hub (Pulse + Nutrition) | Life · Annual Heatmap | Today Cockpit (Botanical Paper) |
| :---: | :---: | :---: |
| <img src="docs/screenshots/screen_body.png" alt="Unified Body Hub" width="240" /> | <img src="docs/screenshots/screen_calendar.png" alt="Botanical green annual heatmap" width="240" /> | <img src="docs/screenshots/screen_today_light.png" alt="Today daily cockpit light" width="240" /> |

---

## One Unified OS — Four Cohesive Hubs

Every screen shares the **Obsidian Pine & Logo Mint** visual system (`#07090C` / `#92F8D5` / `#206055` dark and **Botanical Paper** `#F4F7F5` / `#165C4F` light), the signature **270° 1% split-arc gauge**, and a TopBar gear icon for Settings.

| Hub | What Lives Inside | How It Connects |
| --- | --- | --- |
| **Today** | 1% Hero arc, interactive **Daily Rhythm** (1-tap habits & tasks), **Body Pulse Strip**, **Daily Knowledge + Quote** card, local Coach, urgent-only alerts, and subtle optional module chips | Complete cockpit on open — no launcher drawer. Tap Day-1 starter chips to begin in one second |
| **Body** | **Nutrition** (Food-101 Q4 AI, 269 Italian foods, barcode cache) · **Training** (live timer, OCR workout sheets, Physique timeline) · **Sleep** (recovery score + Health Connect watch biometrics) | Shared 1-line **Body Pulse Strip** (`kcal · workout · recovery`) links all three tabs |
| **Mind** | **Knowledge** (35 bilingual Sophia-inspired micro-lessons & quizzes) · **Library** (offline PDF TTS audiobook reader) · **School** (weighted averages & exams) · **Focus** (Digital Wellbeing screen-time limits) | Daily learning streak + distraction-free editorial Serif reader + optional AI Socratic follow-up |
| **Life** | **Calendar** (botanical green annual heatmap) · **Summary** · **Habits** · **Tasks** (reminders & quick actions) · **Challenges** · **Money** (budgets & cashflow) · **Wardrobe** (outfits & weather) | One continuous record feeding Today's score, Coach insights, and ZIP backups |

**Focus Presets** adapt the bottom bar (2–4 tabs, zero empty hubs) without ever deleting saved data: **Essential**, **Fitness & Health**, **Student**, and **Full Suite**. Legacy routes from widgets, notifications, and Coach links continue to resolve seamlessly.

---

## Daily Knowledge Studio (Sophia-Inspired, 100% Offline)

A slow, high-density alternative to noisy feeds — inspired by daily general-knowledge micro-learning and built directly into **Mind**:

- **35 curated bilingual lessons (EN + IT)** across **7 disciplines**: *Philosophy*, *History*, *Science*, *Economics*, *Geopolitics*, *Psychology*, and *Literature & Art*.
- **Structured 4-minute reading flow**: vivid opening hook → 3 crisp insight cards → cross-discipline connection with clickable link to a related lesson → attributed quote → **3-question interactive retention quiz** with instant explanations.
- **Persistent mastery & streak**: completion dates, best quiz scores, discipline mastery bars, bookmarks, and personal takeaway notes saved in SQLite and included in ZIP backups.
- **Integrated quotes**: deterministic selector over 120 curated bilingual quotes (max 3/day).
- **Optional Socratic Deep-Dive**: when external AI is configured by the user (OFF by default), sends *only* the lesson title and discipline to request a modern example and Socratic question.

---

## On-Device AI & Optional External Coach

| # | Component | Runtime | Role |
| - | --------- | ------- | ---- |
| 1 | **Swin Transformer Food-101 Q4** | ONNX Runtime (bundled, ~58 MB, offline) | Meal photo classification across 101 categories |
| 2 | **Macro Estimator MLP** | ONNX Runtime (bundled, ~7 MB, offline) | Calories, macros, and portion estimation |
| 3 | **Local Coach Engine** | Deterministic Kotlin (`ProgressIntelligence`) | Always-available on-device guidance & fallback |
| 4 | **Optional External AI Client** | User-configured OpenAI-compatible API (`ai/`) | **OFF by default**; Coach summaries, Socratic prompts, and consent-gated workout-plan vision drafts |

---

## What's New in v3.0.0

- **Restored Brand Identity (`ui/Design.kt`)**: Replaced generic cobalt blue with **Obsidian Pine** & **Botanical Paper** anchored on the launcher logo (`#92F8D5`, `#206055`, `#E3FFF7`), wired full Material 3 container tokens (eliminating default purple pills app-wide), added `HeroSurface`, `BrandArcMark`, `HubTabBar`, and upgraded `ProgressRing` to the **270° open-bottom 1% split-arc**. Home widget palette synced.
- **Unified Non-Silo Architecture**: Consolidated 11 disconnected screens into **Today**, **Body**, **Mind**, and **Life** hubs with adaptive bottom navigation and Settings moved to the TopBar gear icon.
- **Interactive Today Cockpit**: Live 1-tap habits & tasks directly on Today, Day-1 starter chips, horizontal Body Pulse Strip, integrated Daily Knowledge + Quote + PDF resume card, and quiet optional glance chips.
- **Daily Knowledge Studio**: 35 offline EN+IT micro-lessons across 7 disciplines, interactive 3-question quizzes, streak & mastery bars, bookmarks, notes, and SmartScore integration (`knowledge` 6%, sum `1.00f`).
- **Removed `Care & Look` (`lookmax`)**: Completely removed from UI, routes, scoring, Coach, Settings, and docs — with crash-safe legacy backup import so older v2.2.0 archives (even with opted-in photos) restore cleanly without orphaned files.
- **GitHub Overhaul**: Custom SVG brand banner and 6 populated showcase screenshots (generated via a debug-only `ShowcaseSeeder` excluded from release builds).

See [docs/RELEASE.md](docs/RELEASE.md) for v2.x history.

---

## Privacy & Data

- Local-first `SQLite` + private app files (`android:allowBackup="false"`).
- No account, no ads, no proprietary telemetry, no `android.permission.CAMERA` permission.
- API keys are never committed or exported in ZIP backups.
- Streamable ZIP backups with SHA-256 manifest checksums and optional SAF daily/weekly auto-backup.
- Full details: [docs/PRIVACY.md](docs/PRIVACY.md) · [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) · [docs/AI_MODELS.md](docs/AI_MODELS.md).

---

## Build & Verify

Requires **JDK 21** and Android SDK (`compileSdk 36`, `minSdk 26`):

```bash
./scripts/download_food_model.sh
./gradlew --no-daemon --dependency-verification strict testDebugUnitTest lintDebug assembleDebug
```
