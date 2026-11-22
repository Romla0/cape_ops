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
Sub-stages:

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
**Do:** build fresh ARM64/IL2CPP APK; append APK path under `## Stage 6 Build` in `MIGRATION_PLAN.md` (append-only). **Do NOT install, run on device/emulator, or generate a QA checklist.**
**Verify:** APK build command exits 0 and APK file exists.

### [x] Stage 7 — Android Texture Compression & Sprite Atlases

* [x] **7.a Android ASTC Import Settings**: Configure Android platform texture overrides via Editor script (`CapeOpsAtlasSetup.cs`) without modifying source PNG/WebP files on disk (`ASTC_4x4` UI icons, `ASTC_6x6` medium sprites, `ASTC_8x8` backgrounds; `mipmapEnabled = false`).
* [x] **7.b Sprite Atlas V2 Packing**: Enable `Sprite Atlas V2` in `ProjectSettings/EditorSettings.asset`; configure logical `.spriteatlasv2` groups (`UI`, `Heroes`, `Districts`, `Cards`) with `Allow Rotation = false`, `Tight Packing = false`; preserve existing `Texture2D` imports.
* [x] **7.c Verification & APK Size Check**: Add `CapeOps.Editor.AtlasVerification.Run`, verify atlas packing + 118 ASTC overrides + `MediaVerification.Run`, rebuild ARM64/IL2CPP APK and record size vs Stage 6 baseline.

### [x] Stage 8 — Release Readiness & Unified Verification

* [x] **8.a Unified Smoke Runner**: Add a single Editor batch entry point (`CapeOps.Editor.CapeOpsSmokeSuite.RunAll`) that sequentially runs core verification checks (parity, localization, media, atlas/ASTC) and exits non-zero on first failure.
* [x] **8.b Audio/Video Weight Audit & Compression**: Inspect largest assets inside the 79 MB APK (music/video import settings); apply Android audio compression (Vorbis, `Streaming` load type for music) without modifying source files on disk so `MediaVerification.Run` stays green.
* [x] **8.c Release Build Config (ARM64/IL2CPP + Stripping)**: Add a release build batch method with `Managed Stripping Level = Medium` (with `link.xml` if needed to preserve reflection/serialization), non-development build flags, and record final APK size under `## Builds`.

---

## Commands

*(Append-only: record verified build/test CLI commands here.)*

Stage 5.c — host verification confirmed PASS on 2026-11-22:

```sh
set -o pipefail; /Applications/Unity/Hub/Editor/6000.1.1f1/Unity.app/Contents/MacOS/Unity -batchmode -nographics -projectPath "/Users/roman-melkumov/Documents/repositories/cape-ops/unity" -executeMethod CapeOps.Game.ProgressionVerification.Run -quit -logFile - | grep -E "PASS|FAIL|Exception|error CS|Tundra build"
```

Stage 8.a — host verification confirmed PASS (exit 0) on 2026-11-22:

```sh
set -o pipefail; /Applications/Unity/Hub/Editor/6000.1.1f1/Unity.app/Contents/MacOS/Unity -batchmode -nographics -projectPath "/Users/roman-melkumov/Documents/repositories/cape-ops/unity" -executeMethod CapeOps.Editor.CapeOpsSmokeSuite.RunAll -quit -logFile - | grep -E "PASS|FAIL|Exception|error CS|Tundra build"
```

### Stage 8.b audit (implementation pending host verification)

Existing APK: `build/unity/cape-ops-unity-0.1.0.apk`, 82,645,439 bytes (78.82 MiB).
ZIP compressed entry sizes: `libunity.so` 34,815,604 bytes; `libil2cpp.so` 9,163,464;
music resource `96abfe1ef8cce4186aa389060db3f401.resource` 3,540,128;
`classes.dex` 3,002,552; metadata 1,331,395;
`hero_motion_volt_runner.mp4` 1,284,298; `hero_motion_cyber_owl.mp4` 697,380.
Music source: 4,256,481 bytes; current import has no Android override, decompresses on load,
and uses quality 1. Android policy: Vorbis quality 0.5, Streaming, preserve sample rate,
preload disabled. Apply and verify via `CapeOps.Editor.CapeOpsMediaCompression.ApplyBatch`.
Videos are byte-preserved StreamingAssets, bypassing VideoClipImporter transcoding;
re-encoding them would violate media parity. Source audio/video/images remain untouched.
No rebuilt APK size or compression savings claimed before host verification/build.

Stage 8.b — host verification confirmed PASS (exit 0) on 2026-11-22:

```sh
set -o pipefail; /Applications/Unity/Hub/Editor/6000.1.1f1/Unity.app/Contents/MacOS/Unity -batchmode -nographics -projectPath "/Users/roman-melkumov/Documents/repositories/cape-ops/unity" -executeMethod CapeOps.Editor.CapeOpsMediaCompression.ApplyBatch -quit -logFile - | grep -E "PASS|FAIL|Exception|error CS|Tundra build"
```

Stage 8.c — host verification confirmed PASS (exit 0) on 2026-11-22:

```sh
set -o pipefail; /Applications/Unity/Hub/Editor/6000.1.1f1/Unity.app/Contents/MacOS/Unity -batchmode -nographics -projectPath "/Users/roman-melkumov/Documents/repositories/cape-ops/unity" -executeMethod CapeOps.Editor.CapeOpsProjectSetup.BuildAndroidReleaseBatch -quit -logFile - | grep -E "PASS|FAIL|Exception|error CS|Tundra build"
```

## Builds

Stage 8.c release build pending host verification. The release batch method appends the APK path and measured file size here only after a successful build; Stage 8.c remains unchecked until host confirmation.

Stage 8.c release APK built successfully at 2026-11-22T17:54:51Z: `/Users/roman-melkumov/Documents/repositories/cape-ops/build/unity/cape-ops-unity-0.1.0-release.apk`, 54535527 bytes (52.01 MiB); ARM64/IL2CPP, Medium managed stripping, non-development.

Stage 8.c — host verification confirmed PASS (exit 0) on 2026-11-22; Stage 8 complete.
Release APK: `/Users/roman-melkumov/Documents/repositories/cape-ops/build/unity/cape-ops-unity-0.1.0-release.apk`.
Verified size: 54535527 bytes (52.01 MiB), -90.50% versus Stage 6 baseline 574059783 bytes.

## Stage 6 Build

Final release APK (Stage 8.c, host-confirmed PASS, exit 0, 2026-11-22): `/Users/roman-melkumov/Documents/repositories/cape-ops/build/unity/cape-ops-unity-0.1.0-release.apk`.
Size: 54535527 bytes (52.01 MiB), -90.50% versus Stage 6 baseline 574059783 bytes; ARM64/IL2CPP, Medium managed stripping, non-development.
