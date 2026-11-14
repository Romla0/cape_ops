# CAPE OPS v2 implementation

Authority: the user's four-step upgrade request and the supplied updated v2 Markdown specifications. Existing v1 documents are retained in docs/v1. Exact hero/villain catalog entries take precedence over general reward ranges. Banner height is 108 dp as explicitly requested and specified in section 2.

## Step 1 [COMPLETED] Detailed vector city
- [x] Topography, winding river and bay, distinct district architecture, roads and three lit bridges.
- [x] Octagonal HQ, fading radar sweep, illustrated mission pins, flight jets and readable labels.
- [x] Reserve 58% of the shift height for the map; preserve five fixed dock slots.
- Gate: testDebugUnitTest and assembleDebug; emulator visual QA.

## Step 2 [COMPLETED] Mission scenes
- [x] MissionSceneBanner at the top of Dispatch and Dilemma, 108 dp, tier borders.
- [x] Bank, industrial fire, tanker, monorail and villain scene drawing.
- Gate: testDebugUnitTest and assembleDebug; emulator QA.

## Step 3 [COMPLETED] Hero identity, rarity and signatures
- [x] Exact 12-hero v2 catalog, four rarity prices/salaries, legendary reputation gate and $500 elite scout.
- [x] Twelve independently drawn portraits and rarity frames, with existing live state overlays.
- [x] Every catalog signature, one use per hero per shift; active mission controls and previews use the engine's result.
- [x] V2 passives, including Aegis aura, Lux conflict suppression, Siren rewards and Chronos fatigue grace.
- [x] Keep legacy Oracle saves playable without recruiting a thirteenth canonical hero.
- Gate: testDebugUnitTest and assembleDebug; rarity/economy/power tests and visual QA.

## Step 4 [COMPLETED] Villains
- [x] Four exact villain profiles, fixed 60-second spawns on contract days 3/6/9/12/14 and every third Endless day.
- [x] Five squad slots, aura penalties and suppression by weakness or legendary Chrono/Photon; +15 percentage points.
- [x] Two boss phases, mandatory phase-two dilemma, HP UI and boss visuals.
- [x] Boss radar and headless simulation tests; final APK and save compatibility QA.
- Gate: testDebugUnitTest and assembleDebug.

## Carry-over work
- [x] Finish the previously started campaign archive UI after the four ordered upgrade steps. Its snapshot/persistence foundation is already in the checkout and tested; do not discard it.

## Parameters not defined by v2 sources
Boss wait time and phase durations, Mind Weaver/Omega failure penalties, and the day-12 repeat boss are implementation balance choices. Record their final values here. Hero prices, stats, powers, aura penalties and catalog rewards must use the supplied exact values. Original engine formulas and portrait/five-slot constraints remain in force unless v2 explicitly overrides them.

User steering: city depth enhanced with extruded facades, lit floor grids, cast shadows, raised piers and bridge shadows (vector 2.5D).

Final authored boss parameters: wait 45s, execution phases 22s/26s, on-site stage-two wait 20s; Day 12 repeats Mind Weaver. Mind Weaver failure/ignore costs 20 safety points, Omega 25. Exact catalog rewards override the general range. Siren passive modifies successful payouts; HQ Media and Siren cash multipliers compose multiplicatively. Bosses are compulsory challenges even for underdeveloped rosters; the calendar reserves a suitable squad before 60s and prefers a passable phase-two choice.

## Final verification
- 71 JVM tests: zero failures/errors. `testDebugUnitTest assembleDebug --warning-mode all` passed.
- Emulator: installed final APK; inspected the city, district depth, HUD clipping and five-slot portraits. Full manual interaction coverage of every signature and boss is not claimed; engine coverage is automated.
- Restored the pre-upgrade campaign after the temporary map fixture; verified day, balances, outcome, ALP and owned hero IDs.
- Artifact: CAPE-OPS-v2.0-debug.apk.
