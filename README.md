# CAPE OPS

Native Android tactical dispatch prototype. Kotlin 2.2.21, Compose Material 3, immutable pure JVM engine, StateFlow and JSON persistence. No server or network permission required.

## Build

Use JDK 17 or newer, Android SDK platform 36 and Build Tools installed by Gradle. Configure `local.properties` with `sdk.dir`, or use `ANDROID_HOME`.

```sh
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Play — current 2.7.3 rules

2.7.3 adds a prototype burger-menu cheat panel for cash, reputation, all heroes, boss dossiers/battles and any district. Existing hero XP and actual boss victories remain intact. Choose a district between shifts. Build with `-PenableCheats=false` to disable this panel, its handlers and the legacy developer gesture menu; saved lock-bypass flags are ignored in that build. Default is enabled for this prototype. Full commands and behavior: [Cheat build flag](docs/V2_7_3_CHEATS.md).

2.7.2 supersedes earlier rules where they differ: first boss at 100 REP; each victory saves the next target at actual post-victory REP +100 (at least its sequential floor). Boss fights show a live narrative and reactive arena. Successful stages continue automatically with informational phase notices. Hero growth uses five fixed rows with green plus buttons; empty slots filter the existing collection to healthy unassigned hires. Full reset clears agency and hero upgrades. Three manual early closures end the run; ordinary debt/safety failures still do not. Medkits are available on the injured hero's front card and synchronize live shift and saved roster. See [2.7.2 notes](docs/V2_7_2_RELEASE_NOTES.md).

The 2.7.1 interface update uses a single close-up portrait district map, removes resource/journal/call counters from the shift, puts End Day at the top, uses compact agency illustrations and explicit hero info/assignment dialogs. Endless is in the burger; League is only the Game banner. Each result shows one event illustration. Details: [2.7.1 notes](docs/V2_7_1_RELEASE_NOTES.md).

The latest implementation supersedes historical notes below. See [2.7.0 release notes](docs/V2_7_0_RELEASE_NOTES.md) for the complete current behavior.

Only cash and reputation are active currencies. Agency upgrades cost cash. Hire costs by rarity are $150 / $300 / $700 / $1400 / $2800; salaries are $25 / $60 / $120 / $220 / $350. ALP remains serialized only for compatibility. Starter calls pay $80 and 6 REP, increasing by $25 and 2 REP per district. Department tiers cost $100/$250/$500; HQ tiers $300/$700/$1400/$2400. Team bonuses affect actual mission checks.

Exactly one district receives ordinary calls. Defeat its boss to move to the next. A boss pin is always present on the city map, locked until 50/100/150/200/250/300/350/400/450 REP. All five selected heroes must be ready. Boss dossiers cannot start fights. Once eligible with five healthy hired heroes, postponing the challenge by one day makes the boss enraged and suppresses ordinary calls. Loss cooldown permits a recovery shift. Intel missions occasionally reveal three optional clues; full history requires victory.

Journeys can be intercepted only after dispatch, from day three, at a 10% hidden check and at most once per three days. The whole dispatched squad is blocked for 45 seconds; the destination remains open. The interceptor is the current district boss or local bandits. Starter ordinary calls do not injure heroes.

Speed is fixed at 2x. Dispatch selection and mandatory decisions pause time; browsing the foreground game menu does not. Backgrounding the Android app pauses it. Campaign days are unlimited; debt and poor safety do not end the run. Manual reset requires confirmation. Full-team injury recovery avoids a forced reset.

Navigation is Agency / Game / Team, with launch exclusive to Game. Five equal round slots support removal and swapping. Found and grayscale unhired collections are always visible. Currency headers explain acquisition on tap. Agency artwork is enlarged. Event results show specific narratives and artwork; detailed dice calculations stay in statistics. Successful missions retain the existing XP progression. Future hero evolution artwork prompts are in [HERO_EVOLUTION_PROMPTS.md](docs/HERO_EVOLUTION_PROMPTS.md).

All 82 original rasters live in `art/source/`. Gradle builds an updateable lossless asset catalog with stable keys, selecting atlases only when smaller. Current individual WebP packing saves 32% without changing pixels or alpha. See [ART_PIPELINE.md](docs/ART_PIPELINE.md). Install Python Pillow to rebuild artwork.

Progress saves locally each second and after actions. The existing save migrates without deleting heroes, XP, money, agency upgrades or historical reports. Quests remain marked In Development. This release remains the native Android prototype; Unity migration is a subsequent project stage.

## Source authority and balancing

The user's native Android instructions override Part 3 of the attached Word document, which described React. `game_design_document_project_cape_ops.md` and `ui_ux_spec_project_cape_ops.md` contain the extracted Parts 1 and 2. No existing application was present.

The document defines hero stats, perks and core formulas but does not provide mission or dilemma tables, XP thresholds, starting economy, expansion prices or a detailed scheduler algorithm. This prototype authors 20 missions, eight dilemmas, $0 starting funds, three initial heroes, 30 XP per level, 10 XP per success, $1000/$2000 expansions and five-axis stat caps of 10. The live PacingDirector schedules four calls over a 90-second opening shift, five over 105 seconds on day two, and six/seven over 120 seconds later. Legacy WaveDirector feasibility witnesses remain for historical reducer tests. Boss raids are separate pre-shift operations.

Hero status is a set; Ready means no negative status. Deployment readiness is separate. Perk choices at levels 3/6/9 use all nine specified perks, excluding already owned perks; the source provides no dependency tree. All authored balance lives in SeedDatabase and pure engine files.

## Verification

JUnit covers seven-step radar, travel, temperaments, status/perk stacking, synergy thresholds, critical cap, deterministic persistence, economy, license purchases, capacity, crisis modifiers, overtime, waiting overflow, rest and chain transitions. A greedy bot plays a complete 14-day contract at 0.5-second steps, paying morning treatment and spending earned stat points.

Android emulator smoke testing covers application launch, morning roster, fixed dock, dispatch dialog, mission execution and restoring a saved shift. Physical Samsung Galaxy S24 FE validation remains a device-specific check.

## Historical implementation notes

The following version notes describe earlier behavior. Version 2.7.0 rules above take precedence.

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

## Historical version 2.3 verification

119 JVM tests cover d20 distributions, natural criticals, outcome settlement, reroll persistence, single-hero dilemmas, simultaneous completions, the first complete shift, fatigue/refusal, interception, rarity migration, roster limits and camera anchoring. The legacy 14-day bot exercises an equipped team; it is not a claim that the new starter trio wins a full d20 campaign without recruiting. Device instrumentation checks two-versus-three-finger gestures and consuming one Inspiration charge before consequences.

## Version 2.4

See `docs/V2_4_RELEASE_NOTES.md` for current gameplay, migration and verification, and `docs/VOID_LEAGUE_BOSSES.md` for all nine boss character/art briefs. Main menu follows the supplied dashboard reference. Deck uses five columns, shared rarity sorting and an animated green start action. Hero files flip front/back and support landscape. City avatars are round, status bubbles are brief and rate limited, the map needs no panning, and off-screen events have edge indicators.

Boss entry requires five healthy compatible heroes. Losing costs 15 REP and locks retry until one naturally completed normal shift; early closure does not clear it. Boss settlement is idempotent and does not pay payroll or advance the calendar. Current verification: 132 passing JVM tests plus isolated Android UI checks.

Current Android handoff: [2.4.1 release notes](docs/V2_4_1_RELEASE_NOTES.md).

Shift and report readability: [2.4.3 notes](docs/V2_4_3_RELEASE_NOTES.md).

Current build: [2.5.0 notes](docs/V2_5_0_RELEASE_NOTES.md). Art handoff: [all event prompts](docs/EVENT_ART_CATALOG.md), [five headquarters levels](docs/HEADQUARTERS_ART_PROMPTS.md). Eight boss portraits are imported; Chancellor Vex remains awaiting artwork. Validation: 154 passing JVM tests and isolated native UI scenarios.

Version 2.5.1: operations menu uses illustrated, accent-framed buttons for Void League, quests and archive. Native QA verified all three routes and compact-screen layout. Gameplay and saves are unchanged.

Version 2.5.2 imports the supplied Chancellor Vex portrait unchanged. All nine district bosses now have their own art, with the existing silhouette/reveal rules.

Version 2.5.3 restores fixed bottom tabs Agency | Game | Team. The Play action is only on Game, with no duplicate start action on Agency or Team.

Version 2.5.4 imports all five supplied HQ images unchanged as drawable-nodpi/hq_level_1.png through hq_level_5.png. The Game and Agency headquarters illustrations use the current earned HQ level automatically. docs/HQ_ART_MANIFEST.json records the level mapping and original SHA-256 hashes.

Version 2.6.0: [UI and art release notes](docs/V2_6_0_RELEASE_NOTES.md). Supplied agency illustrations replace all six department badges, plus medkits and expansion. Resources have centered icons; League banner is on Game. Agency section buttons are illustrated and the main logo heading is removed. Android launcher now has adaptive and themed icon resources.

Version 2.7.0 uses a generated lossless art catalog for every raster, 20 incident scenes, eight dilemmas, four outcome illustrations, two phases each for Sentinel Zero and Rust Admiral, and eight system scenes. Agency images are large panels; all Team circles share a five-column size. Money, REP and ALP explain themselves on tap. Debt and zero safety no longer end a run before day 14; manual reset is in the operations menu. [Art update workflow](docs/ART_PIPELINE.md), [65 future hero evolution prompts](docs/HERO_EVOLUTION_PROMPTS.md). Current automatic XP/stat-point behavior and character appearances remain unchanged.
