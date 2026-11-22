# Migration plan

### [x] Stage 1 — Verified baseline

**Files:** `README.md`, `MIGRATION_PLAN.md`, `AGENTS.md`, build/test scripts, fixture exporters
**Skills:** `Unity-Technologies/skills`, `dotnet/skills`
**Do:** compile working tree; run asset & 256 forecasts / 5,120 d20 parity checks; regen Android fixtures; record exact build/test CLI commands under `## Commands`; update `README.md`.
**Verify:** build exits 0; parity reports 0 mismatches.

### [x] Stage 2 — Gameplay engine parity

**Files:** `unity/Assets/Scripts/Game/FullGameModel.cs`, gameplay engine & parity tests, Android fixtures
**Skills:** `dotnet/skills`, `chrisbanes/skills`
**Do:** resume from existing uncommitted scenario suite (~45 scenarios, Android snapshots, Unity replay checks, PSI-scan check); validate deterministic Android vs Unity parity for dispatch, travel, phases, dilemmas, powers, fatigue, injuries, rewards, interceptions, and boss settlement.
**Verify:** exact CLI test command from `## Commands` exits 0; 0 diffs vs Android fixtures.

### [x] Stage 3 — Unified state & saving `[NEEDS-APPROVAL]`

**Files:** `unity/Assets/Scripts/Game/FullGameModel.cs`, save layer, `GameSave` tests
**Skills:** `dotnet/skills`
**Do:** make `Campaign`/`Shift`/`GameSave` authoritative; connect versioned saves, backup recovery, and restoration of active missions, dilemmas, dice checks, and boss encounters; implement upgrade path for existing Unity slice saves (`CampaignState`).
**Verify:** save→load roundtrip and old-save upgrade tests exit 0.

### [x] Stage 4 — One playable path (Milestone: First Boss) `[NEEDS-APPROVAL]`

**Files:** `unity/Assets/Scripts/UI/CapeOpsBootstrap.cs`, input/update glue, `unity/Assets/Scripts/Game/FullGameModel.cs`
**Skills:** `Unity-Technologies/skills`
**Do:** connect agency → roster/hiring → shift → mission resolution → report → first boss → next district; adapt update loop to strictly enforce `0 < dt <= 1`.
**Verify:** scripted playthrough reaches next district; build exits 0; no missing bindings.

### [x] Stage 5 — Feature & presentation parity

**Files:** per-feature only (one sub-stage at a time)
**Skills:** `Unity-Technologies/skills`, `chrisbanes/skills`
Sub-stages (one per subagent, auto-advance):

* [x] 5.a agency upgrades

* [x] 5.b medicine

* [x] 5.c progression

* [x] 5.d powers

* [x] 5.e archives

* [x] 5.f all districts

* [x] 5.g tutorial/demo rules

* [x] 5.h RU/EN

* [x] 5.i media vs Android reference
  **Verify:** build exits 0; sub-stage parity verified vs Android reference.

### [x] Stage 6 — Android delivery

**Files:** build config, Android manifest/gradle, ARM64/IL2CPP build script
**Skills:** `Unity-Technologies/skills`, `chrisbanes/skills`
**Do:** build fresh ARM64/IL2CPP APK; append APK path under `Stage 5.e — host verification confirmed PASS by user on 2026-11-22 (exit 0):

```sh
set -o pipefail; /Applications/Unity/Hub/Editor/6000.1.1f1/Unity.app/Contents/MacOS/Unity -batchmode -nographics -projectPath "/Users/roman-melkumov/Documents/repositories/cape-ops/unity" -executeMethod CapeOps.Game.ArchiveVerification.Run -quit -logFile - | grep -E "PASS|FAIL|Exception|error CS|Tundra build"
```

## Stage 6 Build` in `MIGRATION_PLAN.md` (append-only). **Do NOT install, run on device/emulator, or generate a QA checklist.**
**Verify:** APK build command exits 0 and APK file exists.

## Commands

*(Append-only: subagents record verified build/test CLI commands here.)*

Stage 5.c — host verification confirmed PASS by user on 2026-11-22 (Tundra build success; district order, reputation gates, victory targets, loss penalty and cooldown):

```sh
set -o pipefail; /Applications/Unity/Hub/Editor/6000.1.1f1/Unity.app/Contents/MacOS/Unity -batchmode -nographics -projectPath "/Users/roman-melkumov/Documents/repositories/cape-ops/unity" -executeMethod CapeOps.Game.ProgressionVerification.Run -quit -logFile - | grep -E "PASS|FAIL|Exception|error CS|Tundra build"
```

Stage 5.e — host verification confirmed PASS by user on 2026-11-22 (exit 0):

```sh
set -o pipefail; /Applications/Unity/Hub/Editor/6000.1.1f1/Unity.app/Contents/MacOS/Unity -batchmode -nographics -projectPath "/Users/roman-melkumov/Documents/repositories/cape-ops/unity" -executeMethod CapeOps.Game.ArchiveVerification.Run -quit -logFile - | grep -E "PASS|FAIL|Exception|error CS|Tundra build"
```

Stage 5.f — host verification confirmed PASS by user on 2026-11-22 (exit 0):

```sh
set -o pipefail; /Applications/Unity/Hub/Editor/6000.1.1f1/Unity.app/Contents/MacOS/Unity -batchmode -nographics -projectPath "/Users/roman-melkumov/Documents/repositories/cape-ops/unity" -executeMethod CapeOps.Game.DistrictVerification.Run -quit -logFile - | grep -E "PASS|FAIL|Exception|error CS|Tundra build"
```

Stage 5.g — host verification confirmed PASS by user on 2026-11-22 (exit 0):

```sh
set -o pipefail; /Applications/Unity/Hub/Editor/6000.1.1f1/Unity.app/Contents/MacOS/Unity -batchmode -nographics -projectPath "/Users/roman-melkumov/Documents/repositories/cape-ops/unity" -executeMethod CapeOps.Game.DemoVerification.Run -quit -logFile - | grep -E "PASS|FAIL|Exception|error CS|Tundra build"
```

Stage 5.h — host verification confirmed PASS by user on 2026-11-22 (exit 0):

```sh
set -o pipefail; /Applications/Unity/Hub/Editor/6000.1.1f1/Unity.app/Contents/MacOS/Unity -batchmode -nographics -projectPath "/Users/roman-melkumov/Documents/repositories/cape-ops/unity" -executeMethod CapeOps.Game.LocalizationVerification.Run -quit -logFile - | grep -E "PASS|FAIL|Exception|error CS|Tundra build"
```

Stage 5.i — host verification confirmed PASS by user on 2026-11-22 (exit 0):

```sh
set -o pipefail; /Applications/Unity/Hub/Editor/6000.1.1f1/Unity.app/Contents/MacOS/Unity -batchmode -nographics -projectPath "/Users/roman-melkumov/Documents/repositories/cape-ops/unity" -executeMethod CapeOps.Game.MediaVerification.Run -quit -logFile - | grep -E "PASS|FAIL|Exception|error CS|Tundra build"
```

Stage 6 — host verification confirmed PASS by user on 2026-11-22 (exit 0; APK exists):

```sh
set -o pipefail; /Applications/Unity/Hub/Editor/6000.1.1f1/Unity.app/Contents/MacOS/Unity -batchmode -nographics -projectPath "/Users/roman-melkumov/Documents/repositories/cape-ops/unity" -executeMethod CapeOps.Editor.CapeOpsProjectSetup.BuildAndroidBatch -quit -logFile - | grep -E "PASS|FAIL|Exception|error CS|Tundra build"
```


Stage 7.a — host verification confirmed PASS by user on 2026-11-22 (exit 0):

```sh
set -o pipefail; /Applications/Unity/Hub/Editor/6000.1.1f1/Unity.app/Contents/MacOS/Unity -batchmode -nographics -projectPath "/Users/roman-melkumov/Documents/repositories/cape-ops/unity" -executeMethod CapeOps.Editor.CapeOpsAtlasSetup.ApplyBatch -quit -logFile - | grep -E "PASS|FAIL|Exception|error CS|Tundra build"
```


Stage 7.b — host verification confirmed PASS by user on 2026-11-22 (exit 0):

```sh
set -o pipefail; /Applications/Unity/Hub/Editor/6000.1.1f1/Unity.app/Contents/MacOS/Unity -batchmode -nographics -projectPath "/Users/roman-melkumov/Documents/repositories/cape-ops/unity" -executeMethod CapeOps.Editor.CapeOpsAtlasSetup.ApplyAtlasesBatch -quit -logFile - | grep -E "PASS|FAIL|Exception|error CS|Tundra build"
```

## Stage 6 Build

*(Append-only: Stage 6 subagent records final APK path here.)*

Stage 6 build entry point prepared: `CapeOps.Editor.CapeOpsProjectSetup.BuildAndroidBatch` (clean-cache ARM64/IL2CPP APK). Host build pending; final APK path will be recorded after successful host verification.

Stage 6 — host verification confirmed PASS by user on 2026-11-22 (exit 0). Final APK: `/Users/roman-melkumov/Documents/repositories/cape-ops/build/unity/cape-ops-unity-0.1.0.apk` — 574059783 bytes (~547.5 MB).

## Stage 7 — Android Texture Compression & Sprite Atlases

- [x] **7.a Android ASTC Import Settings**: Configure Android platform texture overrides via Editor script (`CapeOpsAtlasSetup.cs`) without modifying source PNG/WebP files on disk:
  - UI icons / small sprites: `ASTC_4x4`, `mipmapEnabled = false`, `maxTextureSize = 1024`.
  - Characters / cards / medium sprites: `ASTC_6x6`, `mipmapEnabled = false`, `maxTextureSize = 1024`.
  - Large backgrounds / district art: `ASTC_8x8`, `mipmapEnabled = false`, `maxTextureSize = 2048`.
- [x] **7.b Sprite Atlas V2 Packing**:
  - Enable `Sprite Atlas V2` in `ProjectSettings/EditorSettings.asset`.
  - Group sprites into logical `.spriteatlasv2` assets (e.g., `UI_Atlas`, `Heroes_Atlas`, `Districts_Atlas`) with Android `ASTC_6x6` (or `8x8` for backgrounds) overrides and `Allow Rotation = false`, `Tight Packing = false` for safe UI UV rendering.
  - Keep existing `Texture2D`/runtime loading intact if assets are not loaded as `Sprite` (do not break existing functionality).
- [ ] **7.c Verification & APK Size Check**:
  - Add `CapeOps.Editor.AtlasVerification.Run` to verify: Sprite Atlas V2 enabled, all atlases pack with 0 errors, Android ASTC overrides active on all imported textures, and `CapeOps.Game.MediaVerification.Run` still passes.
  - Rebuild ARM64/IL2CPP APK via `BuildAndroidBatch` and record the new APK size vs Stage 6 baseline.

## Execution rules

- Pick the first unchecked stage or sub-stage; use one fresh isolated subagent each.
- Routine stages use the fastest economical model; architecture stages 3–4 and retries may use a higher tier.
- On verified pass, Orchestrator checks the stage; auto-advance unless the completed stage has [NEEDS-APPROVAL], then stop for next.
- On fail, stop for retry or instructions; allow one fresh retry, then hard-stop with retry-exhausted.
- Scope verification includes all newly modified files and append-only plan changes.
- Never install anything; Stage 6 produces an APK only.

Stage 7.b implementation: `CapeOps.Editor.CapeOpsAtlasSetup.ApplyAtlasesBatch` creates/updates `Assets/Atlases/{UI,Heroes,Districts,Cards}_Atlas.spriteatlasv2` on the host. Existing non-Sprite art imports remain unchanged; groups may be empty. Host verification pending; 7.b remains unchecked.

Stage 7.c implementation: `CapeOps.Editor.AtlasVerification.Run` verifies atlas configuration and Android packing, all 118 art texture overrides, and media parity, then calls `BuildAndroidBatch`. It logs actual APK bytes and the signed byte/percentage change against the Stage 6 baseline (574059783 bytes). Host verification and new APK size pending; 7.c remains unchecked.
