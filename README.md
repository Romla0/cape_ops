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

The document defines hero stats, perks and core formulas but does not provide mission or dilemma tables, XP thresholds, starting economy, expansion prices or a detailed scheduler algorithm. This prototype authors 20 missions, eight dilemmas, $2500 starting funds, five initial heroes, 30 XP per level, 10 XP per success, $1000/$2000 expansions and five-axis stat caps of 10. The director budgets hero-seconds per phase and only chooses calls with a feasible squad at 75% or better before availability constraints. It does not guarantee every generated call can be won.

Hero status is a set; Ready means no negative status. Deployment readiness is separate. Perk choices at levels 3/6/9 use all nine specified perks, excluding already owned perks; the source provides no dependency tree. All authored balance lives in SeedDatabase and pure engine files.

## Verification

JUnit covers seven-step radar, travel, temperaments, status/perk stacking, synergy thresholds, critical cap, deterministic persistence, economy, license purchases, capacity, crisis modifiers, overtime, waiting overflow, rest and chain transitions. A greedy bot plays a complete 14-day contract at 0.5-second steps, paying morning treatment and spending earned stat points.

Android emulator smoke testing covers application launch, morning roster, fixed dock, dispatch dialog, mission execution and restoring a saved shift. Physical Samsung Galaxy S24 FE validation remains a device-specific check.

## Version 1.0.1

Mission pins show names, types and countdowns. Tap the HUD menu or press system Back to pause and return to the menu; Resume retains the shift. CHAIN Dispatch distinguishes an immediate on-site start from reinforcements flying from HQ.

Concurrent dilemmas queue without skipping other missions' simulation steps. On-site heroes remain at the mission while reinforcements travel. Fractional countdowns and the 180-second boundary use a floating-point tolerance. Existing 1.0 saves remain readable; new queue and incoming-squad fields have defaults. The test suite now contains 20 tests including deterministic concurrent dilemmas, reinforcement travel, exact overtime timing and queued-save continuation.
