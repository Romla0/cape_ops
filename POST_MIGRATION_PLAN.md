# Post-Migration Polish & Visual Parity Plan (`POST_MIGRATION_PLAN.md`)

**Goal:** Bring the Unity 6 Android build of `cape-ops` to full visual, UX, and logic parity with the native Android reference and `UI_UX_CHANGE_SPEC_V2_2.txt`, while keeping all Stage 1–8 engine/save/media/ASTC/release checks green.

---

### [ ] Stage P1 — Android Branding, App Shell & Design System

**Scope:** Launcher icon, app name, shared UI kit, persistent top HUD, and bottom tab navigation.
**Do:**
* Configure Android Adaptive & Legacy launcher icons via Editor script (`PlayerSettings.SetPlatformIcons`) from the original `CAPE OPS` icon asset and set `productName = CAPE OPS` without modifying source files on disk.
* Build a reusable UI style layer:
  * Semantic accents: Red `#EF4444` (penalties/fail/injuries), Green `#10B981` (success/ready/active), Gold/Amber `#F59E0B` (free points/key stats/rewards), Active Zone Cyan `#38BDF8`.
  * Typography & ergonomics: minimum `12pt` for small labels, `14pt` for primary statuses, WCAG AA contrast on dark backgrounds, `8–12px` card padding, and slide-up animation for modals.
* Add persistent top HUD (`ДЕНЬГИ` with coin icon, `РЕПУТАЦИЯ` with star icon) and 3-tab bottom bar (`АГЕНТСТВО`, `ИГРА`, `КОМАНДА`) with active amber underline.
**Verify:** `CapeOpsSmokeSuite.RunAll` passes (exit 0); launcher icon & shell verification passes.

### [ ] Stage P2 — Campaign Hub & Void League (`ИГРА`)

**Scope:** Main `ИГРА` tab, boss roster grid, and boss dossier modal.
**Do:**
* Build `ТЕКУЩАЯ КАМПАНИЯ` card (day counter, status, progress bar to next boss `REP`, squad `X/5`, menu button), `ЛИГА ПУСТОТЫ` banner (`Побеждено X/9 · Разведданные Y/3`), and emerald `► ИГРАТЬ` button.
* Build `ЛИГА ПУСТОТЫ` sub-screen (intro, banner art, 3-column circular boss grid) and Boss Dossier modal (portrait/silhouette, 3 intel fragment cards, `ПРЕДЫСТОРИЯ`).
**Verify:** `CapeOpsSmokeSuite.RunAll` passes (exit 0); Campaign & Void League bindings verified.

### [ ] Stage P3 — Shift Call Map, Squad Carousel & REP Zoning

**Scope:** Active shift map, top controls, squad strip, early-end modal, and REP district progression (`QA-02`, `QA-03`, `QA-06`, `QA-09`–`QA-12`).
**Do:**
* **Map & REP Zoning:** Render isometric district map with 1–2px light contour on active buildings (-20% brightness on decorative buildings). Highlight open districts with `#38BDF8` contour; dim locked sectors by 50–60% with lock icon + REP threshold + preview tooltip. Restrict spawner strictly to open district polygons and keep the starting district playable even at negative REP (anti-softlock).
* **Compact Pins & Bottom Sheet:** Replace overlapping text plates with compact circular pins (progress ring, timer, rank); open event details in a Bottom Sheet on tap (`QA-02`).
* **Top Bar:** Add tap/hold tooltip on the `0%` battery indicator (`QA-06`) and unify Pause (`||`) + Speed (`1x`, `2x`) into a single segmented widget with icons.
* **Squad Strip & Early-End Modal:** Show up to 5 circular hero portraits with strict non-conflicting statuses (`Отдыхает`/`Восстановление`, `На задании`, `Вакант`/`На связи` only when no timer is active — `QA-03`), clickable `!`/`+` attention badges, amber `Завершить день` button, and early-end modal (`X/3`).
**Verify:** `CapeOpsSmokeSuite.RunAll` passes (exit 0); map/status/zoning checks pass.

### [ ] Stage P4 — Mission Dispatch Screen & P0 Requirements Sync

**Scope:** Mission briefing, squad selection, comparative radar, and P0 logic fix (`QA-01`, `QA-04`, `QA-08`).
**Do:**
* **P0 Blocker (`QA-01`):** Bind the key stat header in `03 / Требования`, radar axis highlight, and check bars to a single mission data source so the key stat always matches the checked attributes.
* **Squad Selection (`02 / Подбор отряда`):** Auto-highlight relevant candidates, add 1.05x scale feedback on slot assignment, and animate requirement bars to turn green (`#10B981`) at 100% (`QA-08`).
* **Comparative Radar (`QA-04`):** Render two overlapping polygons — static translucent gold (`ТРЕБОВАНИЯ`) and dynamic cyan (`ОТРЯД`).
* **Dispatch Button:** Clear active green/gold state for `ОТПРАВИТЬ →` vs 50% opacity gray disabled state when minimum squad conditions are not met.
**Verify:** `CapeOpsSmokeSuite.RunAll` passes (exit 0); P0 requirement-sync verification passes.

### [ ] Stage P5 — Shift Summary (`Итоги смены`) & Localization Cleanup

**Scope:** Post-shift report screen and raw enum localization fixes.
**Do:**
* Rebuild `Итоги смены`: header (`ДЕНЬ N ЗАВЕРШЁН`, early-end time), 3 KPI cards (`Выполнено`, `Провалено`, `Пропущено`), `БАЛАНС АГЕНТСТВА` breakdown (`В начале смены`, `Заработано`, `Зарплаты`), `Репутация` & `Защита города` delta cards, and action buttons (`Прокачать команду`, `Следующий день →`).
* Fix raw enum strings in UI (e.g., `Район: FINANCIAL` -> localized district name in RU/EN).
**Verify:** `CapeOpsSmokeSuite.RunAll` passes (exit 0); `LocalizationVerification.Run` passes.

### [ ] Stage P6 — Team Roster, Hiring Fix & Hero Dossier (`КОМАНДА`)

**Scope:** Team roster, hiring bugfix, and two-sided Hero Dossier (`QA-05`, `QA-07`).
**Do:**
* Rebuild `ВАША КОМАНДА` (5 circular active slots, `ЗАРПЛАТЫ $X/день`, scrollable `НАНЯТЫЕ`/`НЕ НАНЯТЫ` grouped by rarity, hero quick-action modal) and fix the empty `Найм героев` screen.
* Build two-sided Hero Dossier (`ХАРАКТЕРИСТИКИ` with `VideoPlayer` motion preview / portrait fallback + `ДОСЬЕ` / `ЛИЧНОЕ ДЕЛО` tab):
  * Format integer stats without `.0`; show float only when fractional modifiers exist (`QA-05`).
  * Highlight `+` upgrade buttons in pulsing gold when points > 0; gray disabled + `Нет свободных очков` at 0 (`QA-07`).
  * Upgrade radar chart: `12pt Bold` high-contrast axis labels and 25–35% translucent polygon fill.
**Verify:** `CapeOpsSmokeSuite.RunAll` passes (exit 0); roster/dossier checks pass.

### [ ] Stage P7 — Agency Upgrades, HQ & Medkits (`АГЕНТСТВО`)

**Scope:** Illustrated two-tab Agency screen.
**Do:**
* Add 2 icon sub-tabs (`Развитие`, `Штаб и аптечки`): illustrated department cards with segmented level bars (`X/3`), HQ card with level badge, and illustrated `АПТЕЧКИ` card.
**Verify:** `CapeOpsSmokeSuite.RunAll` passes (exit 0); agency UI bindings verified.

### [ ] Stage P8 — Final Release Build & QA Sign-Off (`QA-01`–`QA-12`)

**Scope:** Full regression, release APK build, and device sign-off.
**Do:**
* Run `CapeOps.Editor.CapeOpsSmokeSuite.RunAll` and `CapeOps.Editor.CapeOpsProjectSetup.BuildAndroidReleaseBatch` on host.
* Record final APK metrics under `## Builds` and verify `QA-01` through `QA-12` on Samsung Galaxy S24 FE.
**Verify:** Smoke suite and release APK build exit 0.

---

## Execution Rules

* Single-thread execution only; **NEVER spawn subagents**.
* Work on **one unchecked stage per fresh chat**; do not auto-advance.
* **Never run Unity or Gradle in the sandbox**; finish edits, run `git diff --check`, and output the exact host verification command formatted with `set -o pipefail`, `-quit`, `-logFile -`, and `| grep -E "PASS|FAIL|Exception|error CS|Tundra build"`.
* Treat `rg` exit code 2 on guessed paths as non-fatal (list the directory once).
* **Never delete existing functionality** and **never modify source PNG/WebP/audio/video bytes on disk**.
* Never auto-install APK on device/emulator.