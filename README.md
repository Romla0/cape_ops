# CAPE OPS

Native Android tactical dispatch prototype. Kotlin 2.2.21, Compose Material 3, immutable pure JVM engine, StateFlow and JSON persistence. No server or network permission required.

## Build

Use JDK 17 or newer, Android SDK platform 36 and Build Tools installed by Gradle. Configure `local.properties` with `sdk.dir`, or use `ANDROID_HOME`.

```sh
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Play

Start a contract, select exactly five active heroes in the morning, then begin the shift. Tap red mission pins, choose heroes and dispatch. Both the dock and squad bar always contain five fixed slots. Cards and dilemmas pause time automatically. Choose pause, 1× or 2× in the HUD. Fatigued heroes can rest from the dock. CHAIN missions reopen at stage two; dispatch the on-site squad immediately or add ready reinforcements. Evening reports apply salaries, perfect-shift bonuses and win/loss checks. Use morning treatment, recruitment and earned stat/perk points before the next shift.

The menu exposes agency license unlocks and HQ selection. Endless unlocks on victory; the explicit developer switch also enables it. Crimes, technology and media crises enter every three days in a repeating cycle and stack over time.

Progress saves locally every second and after player actions. Leaving the application pauses time. Restoring a save starts paused. Starting a new run replaces the current campaign while retaining license points and purchased unlocks.

## Source authority and balancing

The user's native Android instructions override Part 3 of the attached Word document, which described React. `game_design_document_project_cape_ops.md` and `ui_ux_spec_project_cape_ops.md` contain the extracted Parts 1 and 2. No existing application was present.

The document defines hero stats, perks and core formulas but does not provide mission or dilemma tables, XP thresholds, starting economy, expansion prices or a detailed scheduler algorithm. This prototype authors 20 missions, eight dilemmas, $2500 starting funds, five initial heroes, 30 XP per level, 10 XP per success, $1000/$2000 expansions and five-axis stat caps of 10. The director budgets hero-seconds per phase and builds a deterministic feasibility witness with non-overlapping hero reservations, flights, execution and manual fatigue recovery. Both CHAIN stages must have a forecast of at least 75%. The witness assumes successful outcomes without adverse dilemmas; player decisions and RNG can still make calls fail.

Hero status is a set; Ready means no negative status. Deployment readiness is separate. Perk choices at levels 3/6/9 use all nine specified perks, excluding already owned perks; the source provides no dependency tree. All authored balance lives in SeedDatabase and pure engine files.

## Verification

JUnit covers seven-step radar, travel, temperaments, status/perk stacking, synergy thresholds, critical cap, deterministic persistence, economy, license purchases, capacity, crisis modifiers, overtime, waiting overflow, rest and chain transitions. A greedy bot plays a complete 14-day contract at 0.5-second steps, paying morning treatment and spending earned stat points.

Android emulator smoke testing covers application launch, morning roster, fixed dock, dispatch dialog, mission execution and restoring a saved shift. Physical Samsung Galaxy S24 FE validation remains a device-specific check.

## Version 1.0.1

Mission pins show names, types and countdowns. Tap the HUD menu or press system Back to pause and return to the menu; Resume retains the shift. CHAIN Dispatch distinguishes an immediate on-site start from reinforcements flying from HQ.

Concurrent dilemmas queue without skipping other missions' simulation steps. On-site heroes remain at the mission while reinforcements travel. Fractional countdowns and the 180-second boundary use a floating-point tolerance. Existing 1.0 saves remain readable; new queue and incoming-squad fields have defaults. The test suite now contains 20 tests including deterministic concurrent dilemmas, reinforcement travel, exact overtime timing and queued-save continuation.

## Version 1.0.2

WaveDirector now reserves heroes across the entire shift instead of checking each mission independently. Fatigued heroes receive a possible initial manual rest; heroes are reserved for recovery after two planned deployments. The planner checks conflict-induced stress and both stages of CHAIN calls, rounds time conservatively to half-second simulation ticks, and keeps the specified 25/55/20 phase workload budgets. Calls are spread through each phase. Crime crises increase the actual spawn rate as well as the workload budget.

`WaveDirector.plan` exposes a feasibility witness for diagnostics and tests, without assigning squads for the player. It forecasts successes and manual recovery, not immunity from RNG or failed dilemmas. Tests replay that witness through ShiftSimulator for days 1, 7 and 14, verify budgets and reservations across all 14 days, cover fatigued rosters of one to five heroes and check crisis spawn intervals. All 25 tests pass, including the full greedy-bot contract.

Updated generation applies to newly started shifts. Existing saves retain their current mission schedule.

## Version 1.0.3

The 20 missions now have unique titles and briefings; their district/type combinations cover all 16 pairs. CHAIN stage two can specify a new critical axis, weights and objective title. MissionMath applies that profile consistently to simulation, dispatch previews and wave feasibility checks. Existing saved missions retain their old data.

Eight authored dilemmas have distinct descriptions, checks, perk alternatives and probability modifiers. Applicability filters keep situation selection compatible with the mission type. New dilemmas snapshot their complete content into the save; previously pending dilemmas without a snapshot preserve their original three options.

DilemmaMath supplies the same checks to the engine, UI and greedy bot. Cards show the actual stat/threshold, perk alternative, predicted check result, probability modifier, projected mission chance and status consequences. Telepathy recommends the highest projected mission chance, including stress and the average of possible injury outcomes after a failed force check. The displayed approximation is an expectation when the injured hero is random, not a guaranteed mission result.

All 34 tests pass, including the full 14-day contract. Emulator QA used temporary controlled saves to inspect three available choices, telepath highlighting, blocked peaceful choices and application of an adverse outcome. The original emulator campaign was backed up and restored after testing.

## Version 1.0.4

Morning Base shows daily payroll and the balance remaining after salaries. Candidate comparison displays all five base stats against a selectable roster hero, signed differences, temperament/perk effects, salary difference, hire cost and total payroll after recruitment. Comparisons use base stats explicitly, before status, temperament or HQ modifiers. Morning market portraits use the required 64 dp size.

MarketEngine owns deterministic, atomic market transactions. Paid rerolls replace at least one candidate when alternatives exist. Scouting ranks unhired heroes by the selected stat and costs nothing when the best candidates are already offered. Empty markets and the final three candidates never charge a refresh fee. Hiring checks the actual offer list as well as funds, duplicates and capacity; legacy offers containing owned heroes normalize for free on entering Morning Base. Reopening the base preserves existing valid offers and seed.

Capped stat buttons are disabled without consuming points. Headquarters selection rejects dispatcher-perk keys. Starting a replacement run requests confirmation when campaign progress exists; cancellation preserves the current run, and license points/unlocks remain persistent.

All 42 tests pass, including the 14-day contract. Emulator QA inspected candidate comparison and payroll information, verified new-run cancellation, and restored the exact campaign, shift and screen saved before testing.

## Version 1.0.5

The current shift has a persistent event journal for dispatch, arrival, dilemma choices, CHAIN stage completion, mission outcomes, return and manual rest. Outcome records contain actual integer success chance, RNG roll, money/reputation/safety changes and injury information. Ignored calls distinguish waiting timeout, queue overflow and shift end; failed chains distinguish stage-two timeout from a failed roll. Safety deltas reflect the actual clamped change.

Evening Report separates successful, failed and ignored calls, then reconciles opening cash, mission income, perfect-shift bonus, roster payroll and closing balance. Reputation changes and next-morning treatment costs are visible. ReportMath supplies the same settlement used by CampaignEngine, avoiding a separate UI formula.

Open the journal from Evening Report or the main menu during an active shift. Filters show outcomes, all events or dilemma decisions. Returning to an active shift leaves it paused. Legacy saves reconstruct available outcomes and income without inventing missing timestamps, rolls, reasons or choices. Detailed events are recorded from this version onward. The journal belongs to the current shift and is replaced when the next shift begins.

All 51 tests pass. Emulator QA verified the old-save report/journal and a real new dispatch: Granite completed a 100% call with roll 55.588197661563754, earning $300 and 8 REP. The journal and saved cash ledger agreed; system Back returned to a paused shift. The original pre-QA campaign and screen were restored afterward.

## Version 2.0

Native vector city now uses extruded buildings, lit facades, cast shadows, raised docks and bridges, illustrated incidents and moving flight timers. Five mission scene banners accompany dispatch and dilemmas. The supplied v2 catalog adds 12 distinct hero portraits, rarity economics, once-per-shift signatures and four two-phase villains with auras and mandatory second-phase decisions.

The campaign archive keeps the last 30 settled shift snapshots with read-only reports and journals. Legacy saves retain campaign progress and owned heroes while receiving v2 catalog metadata; historical reports retain their original payroll. Legacy Oracle remains playable.

Validation: 71 passing JVM tests and successful debug APK assembly; final city inspected on an Android emulator. Original emulator campaign restored after visual QA. See V2_IMPLEMENTATION_PLAN.md for authored boss balance parameters and verification limits.

## Version 2.1 — operations desk visual direction

The user's city, mission and hero-profile references now guide the native interface: dark teal monitor, thin metal frames, warm paper dossiers and amber controls. The city is a dense projected wireframe with lit blocks, a canal and industrial/port architecture; mission anchors share its projection. Portrait and landscape layouts are supported with immersive system bars (swipe to reveal).

Dispatch shows a scene and briefing, squad radar/slots, and five numeric requirements. Candidate suggestions calculate the actual post-dispatch squad, including conflict-induced stress, HQ, synergy, boss aura and dilemma modifiers. The hero dossier has Development, Powers and Info tabs, stat upgrades, perks, treatment and a roster strip. Shift cards open a read-only dossier on pause; upgrades remain a morning action.

Validation: 77 passing JVM tests; emulator checks cover map, mission selection/dispatch, dossier tabs and both orientations. Original campaign is backed up and restored after temporary visual-QA fixtures. Portrait artwork remains native vector illustration.

## Version 2.2

A coastal New York inspired miniature city replaces the repeated tower grid. Nine jurisdictions unlock at 50 / 150 / 300 REP, with persistent earned access and a safe starter area at negative REP. Compact clustered pins open bottom-sheet previews. Future calls may move into newly opened districts during the shift.

Rarity frames are grey, blue, purple and gold; cards now have larger portrait plates, explicit statuses, whole-number stat formatting and animated requirement bars. Injured heroes are excluded from deployment/signatures and evacuate on injury. Expired calls disappear while retaining report history. Early day closure resolves unfinished obligations and pays payroll once, with a confirmation explaining the consequences.

Validation: 90 passing JVM tests, successful debug APK assembly and emulator checks for the new map, tooltips, dispatch, injury blocking, expiry, live district unlock, early closure and stat upgrades. See V2_2_IMPLEMENTATION_PLAN.md for exact rules and limits.

Artwork prompts and the remaining hero list are in [docs/HERO_ART_PROMPTS.md](docs/HERO_ART_PROMPTS.md). All 12 user-provided PNG portraits are imported unchanged under app/src/main/res/drawable-nodpi/ with English filenames. Cards, dossiers, avatar slots, the market and mission dialogs share the same ID-to-resource mapping; rarity frames and state overlays remain dynamic. The five supplied generation prompts are preserved verbatim.
