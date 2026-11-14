# CAPE OPS implementation plan

Native Android requirements in the user request override the React instructions in the source DOCX. The two Markdown specifications were extracted in full from Parts 1 and 2 of that source. Part 3 is retained as source context only.

The source does not define mission records, dilemma records, starting funds, XP thresholds, recruitment availability, HQ expansion costs or exact solvability budgeting. These will be explicit, documented balancing choices; the specified formulas remain authoritative.

## Phase 1 [COMPLETED]
- [x] Gradle wrapper, Android application, portrait manifest
- [x] Immutable models in engine/model; ten exact heroes and nine perks
- [x] Sixteen missions across D–S, four districts and types; eight dilemmas
- Gate: `./gradlew compileDebugKotlin`

## Phase 2 [COMPLETED]
- [x] RadarMath: HeroEff, normalized mean, pair synergy, coverage, weighted probability, critical cap, dilemma modifier
- [x] TravelMath: district flight, agility, speedster, helicopter multiplier
- [x] RadarMathTest: each step, all temperaments, state/perk stacking and critical boundaries
- Gate: `./gradlew testDebugUnitTest`

## Phase 3 [COMPLETED]
- [x] WaveDirector capacity N*155*.75, phased schedule and feasible squads
- [x] ShiftSimulator: travel, execution, return, rest, queue, overtime, dilemmas and chains
- [x] Campaign economy, salaries, perfect shift, debt and 14-day outcomes
- [x] HeadlessSimulationTest at dt=.5 through day fourteen
- Gate: `./gradlew testDebugUnitTest`

## Phase 4 [COMPLETED]
- [x] HeroAvatar.kt vector portraits and live overlays
- [x] DualRadarChart.kt five-axis polygons and deficit indicator
- [x] CityMapCanvas.kt four districts, pins, routes and moving markers
- [x] HeroDock5Slots.kt fixed five columns and rest
- [x] DispatchModal.kt and DilemmaModal.kt with five squad slots and choice locking
- Gate: `./gradlew compileDebugKotlin` plus UI inspection

## Phase 5 [COMPLETED]
- [x] MorningBaseScreen.kt roster, treatment, upgrades, recruitment and active selection
- [x] EveningReportScreen.kt and MainMenuScreen.kt
- [x] GameViewModel.kt StateFlow ticker, speeds, auto-pause and persistence
- [x] Contract, Endless crises, ALP unlocks
- Gates: `./gradlew testDebugUnitTest` and `./gradlew assembleDebug`
- [x] Mark completed only after corresponding checks pass

Phase 4 evidence: compileDebugKotlin and assembleDebug passed; map, dock and Dispatch dialog inspected on Android emulator.

## Final verification evidence

- Phase 1: compileDebugKotlin passed before phase 2 began.
- Phase 2: eight RadarMathTest tests passed before phase 3 began.
- Phase 3: all eleven engine tests passed, including the 14-day greedy bot contract, before phase 4 began.
- Phase 4: compileDebugKotlin and assembleDebug passed; fixed dock and Dispatch slots inspected on emulator before phase 5 began.
- Phase 5: `testDebugUnitTest assembleDebug --warning-mode all` passed, 15 tests, zero failures and no warnings in the final build.
- Engine import audit: no android or androidx imports.
- Android emulator: launch, menu, morning roster, recruitment controls, five-slot dock, Dispatch 100% forecast, flight overlay, patrol success, return and cash reward inspected. Force-stop/relaunch restored identical shift time paused.
- Physical Samsung Galaxy S24 FE testing has not been performed. Emulator screen geometry was used for visual checks; physical-device verification remains external validation.

## Balancing decisions

Starting balance $2500, five initial heroes, 30 XP per level, 10 XP per success, expansions $1000/$2000. Missions and dilemmas are original prototype content because no records were supplied. Perk choices at levels 3/6/9 expose the nine specified perks without extra prerequisite nodes, which the source does not define. Endless adds a stacking crisis every three days in a repeating crimes/technology/media cycle.

## Iteration 1.0.1 [COMPLETED]

- [x] Reproduce parallel-dilemma clock skew and CHAIN reinforcement deployment bugs in failing regression tests.
- [x] Advance all missions in the same tick; queue simultaneous dilemmas and preserve the queue in saves.
- [x] Track incoming heroes separately so on-site heroes stay at the mission; calculate flight from the incoming squad.
- [x] Stabilize fractional countdown and the exact 180-second overtime boundary.
- [x] Label city pins with mission title, type and countdown; retain locations through CHAIN transitions and free slots after completion.
- [x] Use Compose click targets for pins instead of restarting the map gesture detector every simulation tick.
- [x] Add HUD menu navigation and system Back handling with paused Resume.
- [x] Display immediate on-site stage-two start versus reinforcement flight in Dispatch.
- [x] `testDebugUnitTest assembleDebug --warning-mode all`: 20 tests, 0 failures; successful build without warnings.
- [x] Emulator: existing v1.0 save restored, day-two map visually inspected, signed pin opened Dispatch, Back dismissed it, HUD menu paused and preserved the shift with Resume available.
- [x] `git diff --check` passed.

## Iteration 1.0.2 [COMPLETED]

- [x] Replace isolated mission solvability checks with a deterministic calendar of hero reservations.
- [x] Include travel, both CHAIN stages, initial fatigue recovery, conflict-induced stress and rest after two planned deployments.
- [x] Preserve daily capacity and phase budget shares; spread arrivals through their phase windows.
- [x] Scale actual spawn intervals under the crime crisis.
- [x] Verify non-overlapping reservations and budgets on days 1–14, fatigued rosters of sizes 1–5, and reducer replay of the witness on days 1, 7 and 14.
- [x] All 25 tests pass, including the full 14-day greedy-bot contract.
- [x] `testDebugUnitTest assembleDebug --warning-mode all` passed with no warnings.
- [x] Installed versionCode 3 / versionName 1.0.2 on the emulator; launch restored the menu and Resume for the existing campaign.

The feasibility witness assumes successful calls without adverse dilemma outcomes. It demonstrates a possible dispatch schedule, not a guarantee of player victory. Existing in-progress shifts retain their saved schedule.

## Iteration 1.0.3 [COMPLETED]

- [x] Author 20 unique mission titles/briefings and cover all district/type combinations.
- [x] Give CHAIN stage two its own radar objective, keeping defaults for older saves.
- [x] Author eight distinct dilemmas with mission-type applicability and meaningful check/perk/outcome differences.
- [x] Centralize choice checks and projected outcomes in DilemmaMath; rank telepath recommendations by projected mission success.
- [x] Snapshot new dilemmas in saves; preserve legacy pending options.
- [x] Show stat thresholds, perk alternatives, result forecasts and adverse status effects in three readable cards.
- [x] All 34 tests pass, including the updated greedy bot and the 14-day contract.
- [x] `testDebugUnitTest assembleDebug --warning-mode all` and `git diff --check` pass without warnings/errors.
- [x] Emulator: visually inspect all three cards and locked variants on temporary test saves; apply a failed force choice and verify -20 percentage points, one injured hero and dismissal.
- [x] Restore the original emulator campaign and verify its economy, roster, elapsed shift time and mission IDs.

## Iteration 1.0.4 [COMPLETED]

- [x] Move market transactions into the pure JVM MarketEngine.
- [x] Prevent charges for empty/exhausted markets and unchanged scouting results; guarantee a different paid reroll when alternatives exist.
- [x] Validate hiring against current offers and normalize legacy purchased IDs without charging a refresh.
- [x] Add selectable hero comparison, base-stat differences, perk/temperament context and payroll forecasts.
- [x] Use 64 dp morning-market avatars and disable capped stat allocations.
- [x] Restrict HQ archetype keys and confirm replacement of a run with existing progress.
- [x] All 42 tests pass, including market edge cases, progress detection and the full 14-day contract.
- [x] `testDebugUnitTest assembleDebug --warning-mode all` and `git diff --check` pass without warnings/errors.
- [x] Emulator: inspect comparison; cancel new-run confirmation and verify unchanged campaign/shift; restore the exact pre-QA campaign, shift and screen.

## Iteration 1.0.5 [COMPLETED]

- [x] Add serializable opening balances and typed event records to ShiftState.
- [x] Record dispatch, arrival, choice, CHAIN stage resolution, final outcome, return and rest without extra RNG draws.
- [x] Record actual chance/roll, resolution reasons, clamped safety deltas and injuries.
- [x] Share settlement formulas between CampaignEngine and the expanded Evening Report.
- [x] Add journal filters and paused return navigation; distinguish missing legacy details without fabricating data.
- [x] All 51 tests pass, including financial reconciliation, media/crisis rounding, timeout reasons, CHAIN, rest, serialization and the 14-day contract.
- [x] `testDebugUnitTest assembleDebug --warning-mode all` and `git diff --check` pass without warnings/errors.
- [x] Emulator: inspect legacy report and journal; complete a real new mission, verify recorded chance/roll/reward and cash ledger; return to paused shift.
- [x] Restore original campaign, screen and every prior shift field after QA.

Journal scope is the current shift; it does not yet archive previous days after advancing the campaign.

## Delivered v2.0
Four ordered v2 upgrades and the campaign archive are complete. See V2_IMPLEMENTATION_PLAN.md for scope, balance choices and final verification. 71 unit tests pass; debug APK builds successfully. Final city visually checked on emulator and original campaign restored.

## Delivered v2.1 — user image references
- Dense teal isometric city and thin amber/metal monitor framing.
- Warm paper mission dossier: scene/briefing, radar and five slots, numeric requirements and marginal candidate forecasts.
- Hero dossier: three tabs, large native vector figure, upgrade controls, radar, roster strip and read-only inspection during shifts.
- Responsive portrait/landscape and immersive display.
- Fixed post-dispatch conflict-stress preview and victorious-returning boss health. 77 JVM tests pass.

## Version 2.2
City architecture, nine-region reputation progression, rarity frames and the supplied UI/UX logic changes are implemented. See V2_2_IMPLEMENTATION_PLAN.md. Tests: 90 passing. All 12 hero PNGs are imported unchanged with English resource names; the five supplied generation prompts are documented.
