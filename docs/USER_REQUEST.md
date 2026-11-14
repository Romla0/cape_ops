# ROLE & OBJECTIVE
You are a Principal Android Architect and Lead Game Engineer (Kotlin + Jetpack Compose).
Your task is to analyze the project documentation in this workspace, establish a strict phased implementation roadmap, and build a complete, 100% playable native Android prototype of **Project: "CAPE-OPS"** (v1.0).

---

## STEP 0: MANDATORY DOCUMENTATION AUDIT & PHASE PLANNING
Before writing any application code, you MUST:
1. Read `game_design_document_project_cape_ops.md` and `ui_ux_spec_project_cape_ops.md` in full.
2. Create an `IMPLEMENTATION_PLAN.md` file in the root directory breaking the work into the **5 sequential phases** defined below, with a checklist of files, formulas, and verification tests for each phase.
3. Execute the phases strictly in order (Phase 1 -> Phase 5). Do NOT advance to the next phase until the verification command for the current phase passes with 0 errors.

---

## HARD ARCHITECTURAL & DESIGN CONSTRAINTS (NON-NEGOTIABLE)
1. **Target Platform & Tech Stack:**
   - **Native Android:** Kotlin 2.0+, Jetpack Compose (Material 3), Coroutines + `StateFlow`, `kotlinx.serialization` (or DataStore/SharedPreferences for persistence), JUnit 5 / JUnit 4 for pure JVM unit tests.
   - **Orientation:** Locked Portrait (`android:screenOrientation="portrait"`), adaptive to `9:16` mobile screens (reference layout `430x932 dp` tested on physical device e.g. Samsung Galaxy S24 FE).
2. **Zero Feature Omission:**
   - Never drop, simplify, or stub out any formula, temperament rule, pairwise synergy, perk, status effect (`Ready`, `Fatigued`, `Injured`, `Stressed`), mission type (`STANDARD`, `URGENT`, `PATROL`, `CHAIN` 2-stage), mid-mission Dilemma, or HQ/Meta upgrade.
3. **Strict 5-Slot Rule (`5-Slot Architecture`):**
   - **Bottom Shift Dock (`HeroDock5Slots`):** Must ALWAYS render a fixed 5-column row (`Row` with 5 equal `weight(1f)` slots, ZERO horizontal scrolling).
   - **Dispatch Modal (`SquadSlotsRow`):** Must ALWAYS render 5 squad slots side-by-side: active slots up to `mission.maxSlots` (`1..5`) and locked slots (`🔒 ЛИМИТ`) for the remaining slots up to 5.
4. **Mandatory Vector Hero Avatars (`HeroAvatar` Composable):**
   - Every hero card in the 5-slot dock (`56.dp`), every squad slot in the Dispatch Modal (`52.dp`), every deployed hero badge in the Dilemma header (`40.dp`), and every card in the Morning Base screen (`64.dp`) MUST render a deterministic multi-layer `Canvas` / vector portrait unique to each `hero.id`.
   - Include live state overlays on the avatar: red medical cross badge for `Injured`, purple pulse border for `Stressed`, dark veil + countdown timer (`08.4s`) for `EN_ROUTE`/`EXECUTING`, and circular green progress arc for `RESTING`.
5. **Anti-Clutter Tactical UI:**
   - Deep dark terminal palette (`#0B0F17` background, `#111928` panels, `#FF3B5C` requirement polygon, `#00E5FF` squad polygon, `#10B981` synergy/telepath, `#F59E0B` warnings/CTA).
   - No fake binary code or decorative noise. Use `fontFeatureSettings = "tnum"` (tabular numbers) on all timers, percentages, and cash counters so text never jitters during `100ms` ticks.
6. **Pure JVM Engine Decoupling:**
   - All math, `WaveDirector`, and simulation tick logic in `com.capeops.engine.*` must have ZERO Android framework imports (`android.*` or `androidx.*`), enabling fast deterministic JVM unit tests (`./gradlew testDebugUnitTest`).

---

## PHASED EXECUTION ROADMAP

### PHASE 1: Gradle Scaffolding, Domain Models & Seed Databases
**Scope:**
1. Initialize standard single-module Android Gradle project (`app/build.gradle.kts`, `settings.gradle.kts`, `AndroidManifest.xml` with portrait lock).
2. Implement strict immutable Kotlin data classes and enums in `com.capeops.engine.model`:
   - `StatAxis` (`MIGHT`, `AGILITY`, `INTELLECT`, `CHARISMA`, `ENDURANCE`)
   - `Temperament` (`TEAM_PLAYER`, `LONER`, `BERSERKER`, `SKEPTIC`)
   - `HeroStatus` (`FATIGUED`, `INJURED`, `STRESSED`) & `DeploymentState` (`READY`, `EN_ROUTE`, `EXECUTING`, `RETURNING`, `RESTING`, `BENCHED`)
   - `MissionType` (`STANDARD`, `URGENT`, `PATROL`, `CHAIN`), `District` (`DOWNTOWN` 6s, `PORT` 9s, `INDUSTRIAL_ZONE` 11s, `SUBURBS` 14s)
   - `Hero`, `Perk`, `MissionConfig`, `ChainConfig`, `DilemmaConfig`, `ShiftState`, `CampaignState`.
3. Populate `com.capeops.data.SeedDatabase`:
   - All **10 Heroes** (Ranks D, C, B, A: `hero_volt_runner`, `hero_granite`, `hero_whisper`, `hero_blaze_fist`, `hero_cyber_owl`, `hero_paladin_lux`, `hero_wraith_zero`, `hero_titan_rex`, `hero_aegis_prime`, `hero_oracle_x`).
   - All **9 Perks** (`perk_speedster_travel`, `perk_telepathy`, `perk_invulnerable`, `perk_quick_recovery`, `perk_static_shield`, `perk_team_haste`, `perk_solo_surge`, `perk_tactical_genius`, `perk_stress_proof`).
   - At least **16 Missions** across Tiers D–S covering all 4 districts and all 4 mission types (including 2-stage `CHAIN` missions).
   - At least **8 Dilemmas** with stat checks, perk checks, and `isPeacefulOrTactical` locking rules.
**Phase 1 Verification Gate:** Run `./gradlew compileDebugKotlin` and verify zero compilation errors.

---

### PHASE 2: Pure Mathematical Core & 7-Step Radar Engine
**Scope:**
Implement `com.capeops.engine.RadarMath` and `com.capeops.engine.TravelMath`:
1. **Exact 7-Step Radar Calculation:**
   - **Step 1 (`HeroEff` before averaging):** Apply `HQMod`, `PerkMod`, `StateMod` (`Fatigued: -1.5 all`, `Injured: -2.5 Might/Agility`, `Stressed: -2.0 Charisma/Intellect`), `TempSelfMod` (`LONER: +2.5` at $N=1$, $-1.0 \times (N-1)$ at $N \ge 2$; `BERSERKER: +2.0` Might/Endurance when `Injured`; `SKEPTIC: +1.5` Intellect if another `SKEPTIC` is in squad), `TempAuraMod` (`TEAM_PLAYER: +1.0` all axes to all members when $N \ge 3$, non-stacking), and `ConflictMod` (`SKEPTIC` + `BERSERKER` in same squad gives `-1.5` all axes to both, unless hero has `perk_stress_proof`).
   - **Step 2 (`TeamBase`):** Normalized squad average clamped to `[0.0, 10.0]`.
   - **Step 3 (`TeamStat`):** Add pairwise `SynergyBonus` (`Lvl 1: +0.5`, `Lvl 2: +1.0`, `Lvl 3: +1.5`, total cap `+1.5` per axis) AFTER averaging.
   - **Step 4 (`Coverage`) & Step 5 (`SuccessBase`):** Weighted sum across the 5 axes.
   - **Step 6 (`Critical Axis Deficit Cap`):** If `Coverage[criticalAxis] < 0.50` (and not negated by `perk_tactical_genius` on Intellect), clamp `SuccessBase = min(SuccessBase, 0.70)`.
   - **Step 7 (`FinalSuccessPct`):** Clamp `SuccessBase + DilemmaProbMod` to `[0.05, 1.00]` and round to integer percentage `5..100%`.
2. **Flight Duration Formula (`TravelTime_sec`):**
   - `max(2.0, BaseFlight_d * (1.0 - 0.04 * AvgAgility) * M_speedster * M_hq_perk)`.
**Phase 2 Verification Gate:** Write and run `./gradlew testDebugUnitTest` for `RadarMathTest` covering all 7 steps, temperament conflicts, solo vs group Loner math, and the 70% critical deficit cap.

---

### PHASE 3: WaveDirector, Shift State Machine & 14-Day Headless Simulation
**Scope:**
1. Implement `com.capeops.engine.WaveDirector`:
   - Calculate daily capacity `Capacity_day = N_active_heroes * 155.0 * 0.75`.
   - Pre-schedule missions across Phase 1 (`0–50s`, 25%), Phase 2 (`50–130s`, 55%), Phase 3 (`130–155s`, 20%) with the solvability constraint check.
2. Implement pure reducer `com.capeops.engine.ShiftSimulator.tick(state, dtSeconds)`:
   - Handle `180.0s` shift clock, `155.0s–180.0s` no-spawn wrap-up window, and `180.0s` **Overtime** rule (unassigned `WAITING` missions fail with ignore penalty; active squads finish execution and return to HQ).
   - Enforce max **4 concurrent `WAITING` missions** on map (5th forces oldest to `IGNORED`).
   - Trigger mid-mission **Dilemmas** at 50% execution (`Auto-Pause`), handle choice locking (`Stressed` or `BERSERKER` blocks `isPeacefulOrTactical`), and apply outcomes.
   - Handle **2-Stage `CHAIN` missions** (Stage 1 completion transitions pin in-place to Stage 2 with `stage2WaitTimerSec = 20s`, supporting immediate start with on-site squad or flying in reinforcements).
   - Apply `Fatigued` after 2 consecutive deployments upon return to HQ, `45.0s` (`22.5s` with perk) manual rest recovery during shift, Evening Phase salary upkeep, "Perfect Shift" bonus (`+$500, +15 Rep, clear Fatigued`), and Win/Loss conditions (`14 days + >=250 Rep` vs `CitySafety <= 0%` or `2 consecutive debt days`).
**Phase 3 Verification Gate:** Write and run `HeadlessSimulationTest` in JUnit that simulates a full 14-day Contract run with a greedy dispatcher bot at `dt = 0.5s` steps. Must pass with 0 exceptions and valid economy/state transitions.

---

### PHASE 4: Jetpack Compose UI — Custom Canvas Components & 5-Slot Shift HUD
**Scope:**
1. `HeroAvatar.kt`: Deterministic multi-layer Compose `Canvas` avatar generator (`56.dp` / `52.dp` / `40.dp` / `64.dp`) with unique silhouettes/visors per `hero.id` and status/timer overlays.
2. `DualRadarChart.kt`: Custom Compose `Canvas` 5-axis pentagon radar (`-90°, -18°, +54°, +126°, +198°`) rendering the Red requirement polygon (`#FF3B5C`), animated Cyan squad polygon (`#00E5FF`), critical axis icon, and center `SuccessPct%` readout.
3. `CityMapCanvas.kt`: Interactive 4-district vector map (`Upper 63%`), central `HQ` node, animated flight lines with moving squad markers, and clickable Mission Pins with circular countdown rings.
4. `HeroDock5Slots.kt`: Fixed 5-column bottom dock (`Lower 29%`, `Row` with 5 equal `weight(1f)` cards) showing `<HeroAvatar />`, mini 5-axis radar, status badge, and 1-tap `[Отдых 45с]` action when `Fatigued`.
5. `DispatchModal.kt` & `DilemmaModal.kt`:
   - `DispatchModal` with `<DualRadarChart />`, fixed **5-Slot Squad Bar** (showing assigned heroes, green Synergy connectors, red Conflict lightning lines, and `🔒 ЛИМИТ` slots), and `[ОТПРАВИТЬ ОТРЯД]` button.
   - `DilemmaModal` with deployed squad avatars in header and 3 choice cards (Telepath green highlight, stat check badge, and red padlock on locked peaceful/tactical options).

---

### PHASE 5: Morning Base, Meta-Progression, ViewModel Wiring & Final Build
**Scope:**
1. Implement `MorningBaseScreen.kt` (Roster & Medbay/Therapy instant heal for `$250`, Level-Up `+1 stat` allocation & Perk tree selection at Lvl 3/6/9, Recruitment Market with `$100` Reroll and `$300` Targeted Stat Scout, HQ Slot upgrades `6 -> 9 -> 12` while keeping 5 active shift slots).
2. Implement `EveningReportScreen.kt` and `MainMenuScreen.kt` (Contract 14-Day Mode, Endless Mode with 3-day Crisis Modifiers, Agency License Points `ALP` meta-shop for HQ Archetypes & Dispatcher Perks).
3. Wire everything via `GameViewModel` (`StateFlow` + `100ms` coroutine ticker respecting `0x Pause / 1x / 2x` and `Auto-Pause`).
**Phase 5 Verification Gate:**
- Run `./gradlew testDebugUnitTest` (all unit & headless simulation tests green).
- Run `./gradlew assembleDebug` (APK builds cleanly with 0 warnings/errors).
- Update `IMPLEMENTATION_PLAN.md` marking all 5 phases `[COMPLETED]`.