Read the updated `game_design_document_project_cape_ops.md` (v2.0) and `ui_ux_spec_project_cape_ops.md` (v2.0) in the workspace.
We are upgrading the Android application to **v2.0 (Villains, Rarity Tiers, Signature Powers & Real City/Mission Visuals)** and fixing the visual issues from the v1.0 screenshot.

Execute the upgrade in 4 sequential steps and verify with `./gradlew testDebugUnitTest` and `./gradlew assembleDebug`:

### STEP 1: Fix the City Map (`CityMapCanvas.kt`) — NO EMPTY RECTANGLES!
Replace the 4 empty dark boxes on the shift screen with a rich, detailed multi-layer vector city map drawn on Compose `Canvas`:
1. Draw the winding **Central River** (`#072A40` water with `#0EA5E9` neon shoreline) flowing into the **Port Bay** in the bottom-left quadrant, crossed by **3 illuminated bridges** connecting the districts to the central **HQ Island**.
2. Draw distinct architectural vector details inside each of the 4 districts:
   - **ДАУНТАУН (Top-Left):** Street grid, skyscraper blocks with lit window grids, helipads `(H)`.
   - **ПРОМЗОНА (Top-Right):** Factory roofs, paired circular chemical reactor tanks, railway tracks, hazard stripes.
   - **ПОРТ (Bottom-Left):** Concrete piers jutting into the water, shipping container stacks, harbor crane silhouettes.
   - **ПРИГОРОД (Bottom-Right):** Winding suburban roads, green park polygons, residential blocks, highway loop.
3. Draw the central **HQ Octagon Base** with an animated expanding radar sweep circle.
4. Upgrade **Mission Map Pins**: Inside the countdown ring, draw a distinct vector icon per mission type (Bank/Hostage icon, Biohazard/Fire flame, High-voltage lightning, Patrol shield, and a pulsing Red/Gold **Boss Skull Crown** with a 2-phase HP bar for `BOSS_VILLAIN` missions). Draw animated squad flight vectors with a moving jet/avatar token between `HQ` and active pins.

### STEP 2: Add Visual Scene Banners for Every Mission (`MissionSceneBanner.kt`)
Create a `MissionSceneBanner(mission)` Composable (`height = 108.dp`, rounded corners, border colored by mission tier/boss) and place it at the top of `DispatchModal` and `DilemmaModal`:
- Render custom vector scene illustrations matching the mission: Downtown Bank Heist (searchlights, police sirens, pillars), Industrial Chemical Fire (cooling towers, flames, toxic smoke), Port Tanker Crisis (ship silhouette, waves, cranes, sparks), High-Speed Monorail (elevated track, train, lightning), and **Supervillain Boss Raid** (large boss portrait, energy aura, Phase 1/2 HP bar, Boss Aura warning, and Weakness PowerTag badge).

### STEP 3: Distinct Hero Avatars (`HeroAvatar.kt`), 4 Rarity Tiers & Signature Powers
1. **NO CLONE AVATARS:** Completely rewrite `HeroAvatar.kt` so the 12 heroes do NOT share the same generic head with a black rectangular visor. Give every `hero.id` a unique procedural vector face/helmet/silhouette:
   - `hero_volt_runner`: Speedster cowl with yellow lightning ear-wings and glowing blue eyes.
   - `hero_granite`: No visor! Chiseled rock/stone head and jaw with glowing amber magma cracks.
   - `hero_whisper`: Deep mystic hood, lower face mask, glowing purple psionic third-eye crystal on forehead.
   - `hero_blaze_fist`: No helmet/visor! Open fierce face with a brow scar and a crown of living orange/yellow fire hair.
   - `hero_cyber_owl`: Armored owl-shaped helmet with a metal beak, two large round glowing yellow/cyan optical lenses, and ear antennae.
   - `hero_paladin_lux`: White/gold knight helm with a glowing T-visor and a golden halo crest.
   - `hero_cryo_valkyrie`: Silver frost tiara with ice crystal wings, white hair, glowing ice-blue eyes.
   - `hero_wraith_zero`: Asymmetric black ninja cyber-mask with a single crimson targeting eye and purple shadow smoke.
   - `hero_titan_rex`: Heavy jaw-armored exo-helmet with crimson crest and gravity rings.
   - `hero_siren_nova`: Long neon-pink hair, golden acoustic crown headphones, sonic wave rings.
   - `hero_aegis_prime` (`LEGENDARY`): Golden champion crown, glowing golden eyes, red/gold cape, star emblem.
   - `hero_chronos_rex` (`LEGENDARY`): High chrono-collar, golden clockwork mask, floating golden gears/hourglass halo.
2. **Rarity Tiers & Borders:** Add `Rarity` (`COMMON` `#64748B`, `RARE` `#3B82F6`, `EPIC` `#A855F7`, `LEGENDARY` `#F59E0B` with gold glow) to `Hero` model, recruitment market, and 5-slot dock cards.
3. **Individual Signature Powers (`PowerTag` + Active 1/shift ability):** Implement each hero's unique `PowerTag` (`ELECTRIC`, `SEISMIC`, `PSIONIC`, `SOLAR_FIRE`, `CYBER_HACK`, `PHOTON_SHIELD`, `CRYO`, `SHADOW_VOID`, `GRAVITY`, `CHRONO`) and their active 1-per-shift **Signature Ability button** inside `DispatchModal` / active mission view (e.g. Instant Flight Teleport for Volt-Runner, Global Timer Freeze 15s for Cyber-Owl, Auto-Win Dilemma for Whisper, 95% Min Success Floor for Aegis Prime, Failure Rewind for Chronos-Prime).

### STEP 4: Supervillain Boss Battles (`BOSS_VILLAIN`)
1. Add the 4 Supervillains (`villain_dr_overclock`, `villain_magma_colossus`, `villain_mind_weaver`, `villain_omega_zero`) to `SeedDatabase` and `WaveDirector` (spawning on Days 3, 6, 9, 12, 14 at `t = 60s`).
2. Boss missions unlock all **5 squad slots (`maxSlots = 5`)**, apply a `BossAura` stat penalty unless countered by a hero in the squad whose `PowerTag` matches `boss.weaknessPowerTag` (which disables the aura and grants `+15%` success chance), and trigger a 2-phase battle.
3. Write unit tests in `RadarMathTest` and `HeadlessSimulationTest` verifying Boss Aura suppression, Rarity economy, and Signature Powers, then run `./gradlew testDebugUnitTest` and `./gradlew assembleDebug`.