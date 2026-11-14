# CAPE OPS 2.2

## User requests and sources

The user asked for a denser New York inspired city, varied architecture, rarity-coloured cards, disappearing expired calls, early day closure, injury exclusion and reputation-based map progression. The supplied change specification is retained as project context in docs/UI_UX_CHANGE_SPEC_V2_2.txt. It is not an agent instruction file.

## Implemented

- Native vector coastal peninsula with nine sectors, mixed U/L courtyard buildings, pitched-roof homes, terraces, towers, a stadium, park, factory/tanks, civic building, piers and bridges. A recorded graphics layer keeps the architecture out of the per-frame drawing path.
- Starter Financial District at all reputation values below 50. At 50: Greenwich, Chinatown and Hell's Kitchen. At 150: Midtown and Park. At 300: West Side, East Side and Harlem. Earned jurisdiction persists through reputation loss; new campaigns reset it.
- Initial queue capacity 3; capacity 4 at 150 REP. Ordinary calls D/C below 50, D/C/B below 300, all tiers above. Scheduled bosses retain the authored day calendar as explicit crisis exceptions to ordinary rank gating.
- New mission records carry their sector and original travel district. All spawns use unlocked sectors. When a REP threshold is reached, only future calls move into newly available sectors; visible calls and active teams keep their location.
- Compact mission icons with timers/ranks, merged groups at close screen positions, and native bottom-sheet previews. Locked-sector and city-safety explanations; grouped playback controls.
- Grey/common, blue/rare, purple/epic and gold/legendary frames. Selected cards retain their rarity border. Larger elemental portrait plates, status badges, explicit injury state, whole-word labels, filled radar and animated requirement bars. The critical stat is first in the numeric list and uses the same config as the radar/header. Whole numbers omit .0; fractional stats remain.
- Injured heroes cannot deploy, reinforce, rest or use signatures. Injury from a dilemma evacuates the victim; losing the last team member fails the mission. Morning treatment or a full reserve day restores eligibility. Legacy active saves are normalized; completed historical shifts are retained.
- Expired waiting calls vanish from the map and cannot be dispatched at zero remaining time. Records remain in the journal/report.
- Early closure has a confirmation and an explanation: all unresolved scheduled calls, including future calls, count as skips; active operations fail; already resolved returning teams are not paid twice. No additional injury is rolled for recall. Payroll is paid in full, pauses/freezes are cleared, and settlement/archive insertion is idempotent.
- Slide/fade entrances and selection haptics; gold pulsing stat points on the morning base. Shift dossiers remain read-only and explicitly explain morning-only development.

## Verification

- JVM tests cover jurisdiction thresholds/persistence, actual scheduling, three/four-slot queues, expiry, injury exclusion/treatment/evacuation, legacy queues, live unlock relocation and early settlement.
- Final count and emulator results are recorded in README after completion.
- The map is a native vector implementation informed by the references. The 12 hero portraits are user-provided PNGs. No third-party map image is embedded in the APK.
- Formal WCAG certification and physical-device performance testing are not claimed.

Final verification: 90 JVM tests passed, debug APK assembled. Emulator verified starter/full jurisdiction, locked/safety tooltips, bottom-sheet preview, injury rejection, agent selection, early-close cancel/confirm, expiry, live unlock relocation and morning stat spending. Original campaign restore is checked before delivery. All 12 user-provided PNG portraits are imported with English names and a SHA-256 manifest. docs/HERO_ART_PROMPTS.md contains the five exact generation prompts and the full catalog.

Portrait QA: all 12 PNGs inspected in three five-hero lineups, dossier view and mission selection; small squad slots use square portraits so captions cannot crop the faces. Source hashes match all 12 catalog IDs.
