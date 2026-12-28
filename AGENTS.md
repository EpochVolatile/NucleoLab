# NucleoLab / 核理视界

Keep work in this project. **ALL Milestones `0.1.0-mvp`–`12.0.0` (`WP-00`–`WP-99`) shipped under the MIT License** — including `10.0.0` 1:1 Monumental Scale / Space NTR / Kilopower / ADS / 30 Achievements / Exosuit (`WP-74`–`WP-80`), `10.1.0` 11/11 Monumentals & Full Bilingual UI (`WP-81`–`WP-85`), `11.0.0` Clinical PET/CT & SPECT / Breit-Wigner Doppler Cross-Sections / Control Room EOP Drills (`WP-86`–`WP-92`), and `12.0.0` Nobel Hall (1:1 Bubble Chamber, Super-K/SNO Neutrino Tank, 19 m Pound–Rebka Mössbauer Gravity Tower, 1:1 Scale Inspector, 55 Achievements, 50 Quiz Qs, 58 Nuclides, 88 Experiments & 100 Compat Recipes, `WP-93`–`WP-99`). Keep clean WP commits including `PROGRESS.md` and `docs/PHYSICS.md`, never weaken assertions, preserve 100% backward compatibility with all prior saves, maintain pure-Java `com.nucleolab.physics.**`, zero mandatory third-party dependencies, deterministic 16×16 PNGs, bilingual parity, full Gradle gates (`runData`, `test`, `runGameTestServer`, `build`), and clean-build + isolated release JAR GameTest checks on every major release.

Preserve all 58 core nuclides and their chains, all 88 experiments across 14 stages, all 55 visible vanilla achievements, the Stage 3 `5×3×5` classroom mini-tokamak, all walkable campuses (`/nucleolab classroom`, `gif_park`, `fusion_park`, `detector_park`, `ic_campus`, `advanced_lab`, `metrology_institute`, `accelerator_isotope_center`, `megascience_park`, `nuclear_city`, `frontier_spaceport`, `nuclear_medicine_center`, `nobel_hall`), all existing demos including all 15 1:1 monumental demos (`onion_collider`, `containment_dome`, `proton_gantry`, `juno_sphere`, `ntr_rocket`, `ads_transmuter`, `linac_ring`, `fuel_canyon`, `csns_hall`, `ssrf_ring`, `metrology_hall`, `pet_ct_suite`, `bubble_chamber`, `super_k_tank`, `pound_rebka_tower`), 17 Standard Model cards, 13/13 Fission Atlas archetypes, 10/10 Fusion Atlas routes, 22/22 Detector Atlas entries, and all 127 GameTests. Load `0.1.0-mvp` through `11.0.0` saves cleanly with full backward compatibility. Use the shared registers, radiation field, nuclide kernel, notebook and demo hooks. Keep zero mandatory third-party runtime dependencies (100 optional soft-compatibility recipes for Create, AE2, and Tinkers' Construct use standard NeoForge tags, capabilities, and `neoforge:mod_loaded` conditional recipes only; all 3D animations are pure NeoForge client `BlockEntityRenderer`s). All textures are deterministic 16×16 PNGs. Run `python tools/generate_textures.py` when art changes and commit the generated textures. Run all four Gradle commands (`runData`, `test`, `runGameTestServer`, `build`) after each package. For releases also run `./gradlew clean runData test runGameTestServer build`, verify all GameTests with the packaged JAR in isolation, and benchmark the concurrent simulation workloads.

## 项目约定

- 默认不新增 hash、冻结 contract、baseline 或 gate。只有能明确说出一个具体失败场景，并逐项说明 Git、版本号、主键、事务、唯一约束、类型和普通测试为什么不足以应对该场景时，才允许加入。
- 不要为了简化而删除已有安全措施。门禁只放在不可逆、跨系统、安全或正式发布边界。前置检查不得挤掉真正的代码执行、模拟或测量。下列四项验证和 ArchitectureGuardTest 是本项目的明确要求。
- 独立核对问题中的前提。区分已确认的事实、合理推测、意见与尚无法验证的信息。尽可能核对来源，说明分歧的理由和风险。
- Separate instructional game values from measured physical data in code and player-facing text. Keep future work in docs/PLAN.md until explicitly requested.

## 1. Tech Stack & Core Identity
- **Mod Name**: NucleoLab / 核理视界
- **Mod ID / Base Package**: `nucleolab` / `com.nucleolab`
- **Target**: Minecraft `1.21.1`, NeoForge `21.1.215` (or latest stable `21.1.x` if unavailable), ModDevGradle `net.neoforged.moddev` `2.0.147` (or latest `2.0.x`), Java `21`, Gradle `8.10+`
- **Third-Party Runtime Dependencies**: **NONE** (standalone; built-in Field Guide GUI, no Patchouli required)
- **Localization**: Full bilingual parity (`zh_cn` and `en_us`) generated via Datagen
- **Educational Tone**: Light realism + intuitive sensory feedback (sound, Cherenkov blue glow, shielding attenuation, interactive charts). Scientifically accurate nuclear physics terminology in both Chinese and English. Never depict radiation as "green glowing magic slime" or random base-destroying explosions; emphasize ALARA (Time, Distance, Shielding) and defense-in-depth safety.

---

## 2. Hard Architectural Rules & NeoForge 1.21.1 API Constitution
1. **Pure Java Physics Kernel (`com.nucleolab.physics.**`)**:
   - MUST have **ZERO** imports from `net.minecraft.*`, `net.neoforged.*`, `com.mojang.*`, or `org.lwjgl.*`.
   - Must be deterministic and covered by JUnit 5 tests in `src/test/java/com/nucleolab/physics/`.
   - Never hardcode physics equations inside `BlockEntity`, `Item`, or `Screen`; always delegate to `com.nucleolab.physics.*`.
2. **Exact NeoForge 1.21.1 APIs (DO NOT use legacy Forge 1.20 or 1.21.4+ APIs)**:
   - Metadata: `META-INF/neoforge.mods.toml` (NOT `mods.toml`).
   - IDs: `ResourceLocation.fromNamespaceAndPath(MODID, path)` (NOT `new ResourceLocation(...)`).
   - Item persistent state: `DataComponentType<T>` + `Codec` + `StreamCodec` via `Registries.DATA_COMPONENT_TYPE` (NOT `ItemStack#getTag()`).
   - Entity/Chunk/Level data: `AttachmentType<T>` via `NeoForgeRegistries.ATTACHMENT_TYPES` (NOT entity `ICapabilityProvider`).
   - Block capabilities: `RegisterCapabilitiesEvent` + `Capabilities.EnergyStorage.BLOCK` / `FluidHandler.BLOCK` / `ItemHandler.BLOCK`.
   - Networking: `CustomPacketPayload` records + `StreamCodec` + `RegisterPayloadHandlersEvent` + `PacketDistributor` (NOT `SimpleChannel`).
   - Datagen: Unified `GatherDataEvent` on the Mod Event Bus (1.21.1 unified event; wire `src/generated/resources` into `sourceSets.main.resources`).
   - Client safety: Strictly isolate `Screen`, `BlockEntityRenderer`, HUD overlays, and `Minecraft.getInstance()` under `com.nucleolab.client.**` so `Dist.DEDICATED_SERVER` never crashes.
3. **100% Datagen-First & Zero Missing Textures**:
   - Generate all blockstates, simple block/item models, recipes, loot tables, tags, worldgen, advancements, and `en_us.json` / `zh_cn.json` via `./gradlew runData`.
   - Create `tools/generate_textures.py` using ONLY Python standard library (`zlib`, `struct`) to deterministically generate crisp 16x16 pixel-art PNG textures under `src/main/resources/assets/nucleolab/textures/`.
   - Enforce an automated `ArchitectureGuardTest` (JUnit 5) that fails if:
     - Any file under `src/main/java/com/nucleolab/physics/` imports Minecraft/NeoForge classes.
     - `en_us.json` and `zh_cn.json` do not have identical key sets.
     - Any texture referenced by generated block/item models is missing on disk.
4. **Four Mandatory Verification Gates (must all exit 0 before closing each WP)**:
   1. `./gradlew runData`
   2. `./gradlew test` (JUnit 5 via `neoForge.unitTest`)
   3. `./gradlew runGameTestServer` (headless in-world Minecraft tests)
   4. `./gradlew build`

---

## 3. Stage 1 MVP Execution Plan (WP-00 to WP-07, completed)

### WP-00: Project Scaffold, Datagen, Texture Pipeline & Quality Gates
- Set up Gradle wrapper, `build.gradle` (ModDevGradle 2.0, Java 21 toolchain, JUnit 5 + `neoForge.unitTest`, `client`/`server`/`data`/`gameTestServer` runs), `settings.gradle`, `gradle.properties`, `META-INF/neoforge.mods.toml`, `pack.mcmeta`.
- Create `NucleoLab` entrypoint, creative tab, `ModDataGenerators`, `tools/generate_textures.py`, `ArchitectureGuardTest`, and a smoke `BootstrapGameTests` (`@GameTestHolder("nucleolab")`).
- Verify all 4 gates pass, update `PROGRESS.md`, commit `feat(wp-00): initialize NeoForge 1.21.1 scaffold and verification gates`.

### WP-01: Pure-Java Nuclide & Decay Physics Engine (`com.nucleolab.physics.nuclide`)
- Implement pure Java types:
  - `RadiationType { ALPHA, BETA_MINUS, BETA_PLUS, GAMMA, NEUTRON }`
  - `DecayMode { STABLE, ALPHA, BETA_MINUS, BETA_PLUS, ELECTRON_CAPTURE, ISOMERIC_TRANSITION, SPONTANEOUS_FISSION }`
  - `RadiationEmission(RadiationType type, double energyMeV, double intensityPerDecay)`
  - `DecayBranch(DecayMode mode, String daughterId, double branchingRatio, List<RadiationEmission> emissions)`
  - `NuclideSpec(String id, int atomicNumberZ, int massNumberA, boolean metastable, String symbol, String realHalfLifeDisplay, double gameHalfLifeSeconds, List<DecayBranch> branches, boolean fissile)`
  - `NuclideRegistry` and `DecayEngine` (`step(Map<String, Double> inventory, double dtSeconds)`, `activityBq`, `instantaneousSourceStrength`).
- Populate 24 core nuclides with physically accurate Z/A conservation and playable scaled `gameHalfLifeSeconds`:
  - Uranium chain: `u238`, `th234`, `pa234`, `u234`, `th230`, `ra226`, `rn222`, `po218`, `pb210`, `pb206` (stable)
  - Nuclear fuel/breeding: `u235`, `u239`, `np239`, `pu239`, `th232`
  - Educational/medical/fission products: `k40`, `c14`, `co60`, `cs137`, `i131`, `xe135`, `mo99`, `tc99m`, `tc99`
- JUnit tests: Z/A conservation on every branch, branching ratios sum to 1.0, exact half-life match (`N0 * 0.5` at `t = T_1/2`), multi-step chain mass conservation (`mo99 -> tc99m -> tc99`), physics purity.
- Verify all gates, update `PROGRESS.md`, commit.

### WP-02: Radiation Field, ALARA Shielding Kernel & Detection Gear
- Implement pure Java `com.nucleolab.physics.radiation`:
  - `Vec3d`, `ShieldingProfile(muAlpha, muBeta, muGamma, muNeutron)`, `PointRadiationSource`, `DoseBreakdown`, `DoseBand { BACKGROUND, ELEVATED, CAUTION, HAZARD, CRITICAL }`, `ShieldingLookup`, `DoseCalculator`.
  - Use inverse-square falloff (`1 / (1 + r^2)`) plus 3D DDA voxel ray-marching exponential attenuation (`exp(-sum(mu_k * dl_k))`) per radiation channel:
    - Air: α short range (`0.8`), β `0.08`, γ `0.005`, n `0.01`
    - Wood/Paper: blocks α (`muAlpha=12.0`), weak γ (`0.05`)
    - Glass/Aluminum: blocks β (`muBeta=8.0`), modest γ (`0.18`)
    - Water/Paraffin: strong neutron moderation/shielding (`muNeutron=1.4`)
    - Concrete/Iron: solid γ (`0.85`)
    - Lead Block / Transparent Lead Glass: strong γ (`2.6` / `1.8`)
- Implement NeoForge content:
  - Ores & blocks: `galena_ore`, `uraninite_ore`, `borax_ore`, `lead_block`, `lead_glass` (translucent), `heavy_concrete`, `paraffin_block`, and calibration test source blocks (`calibration_source_alpha`, `calibration_source_beta`, `calibration_source_gamma`).
  - Items: `geiger_counter`, `personal_dosimeter` (`DataComponent` cumulative μSv, Shift+Right-Click resets), basic lab protective suit.
  - Player radiation `AttachmentType`, `SyncDosePayload` (`CustomPacketPayload`, low-frequency server sync every 5–10 ticks), client-only unobtrusive radiation HUD + rate-driven Geiger click sound.
- Add JUnit tests for DDA ray-marching and inverse-square law, plus `RadiationShieldingGameTests` verifying in-world: distance attenuation, 1 wood blocks >99% α, 1 glass blocks >99% β, 2 lead attenuates γ far stronger than 2 wood.
- Verify all 4 gates, update `PROGRESS.md`, commit.

### WP-03: Nuclide Samples, Lazy Decay & Nuclide Analyzer
- Implement `NuclideSampleComponent(String primaryNuclideId, Map<String, Double> composition, long lastUpdatedGameTime, boolean identified)` as a `DataComponentType` with `Codec` + `StreamCodec`.
- Implement **lazy decay** (NEVER scan all player inventories every tick; update composition on demand using `currentGameTime - lastUpdatedGameTime` via `DecayEngine.step`).
- Implement `NuclideSampleItem` (with rich bilingual educational tooltips once identified), ore-to-sample processing recipes (producing U-238, U-235, Th-232, K-40 samples), and `NuclideAnalyzerBlock` + `BlockEntity` + `Menu` + client `Screen` (shows α/β/γ channel bars, identifies unknown samples, unlocks discovery).
- Add JUnit tests for lazy-decay equivalence and Codec round-trip, plus a GameTest proving sample identification in `NuclideAnalyzer`.
- Verify all 4 gates, update `PROGRESS.md`, commit.

### WP-04: Teaching Pool Research Reactor — Physics Kernel & Multiblock
- Implement pure Java `com.nucleolab.physics.reactor`:
  - `ReactorCellType { EMPTY, WATER_COOLANT, GRAPHITE_MODERATOR, LEU_FUEL_ROD, CONTROL_ROD, REFLECTOR }`
  - `ReactorGrid` (3x3 to 5x5), `ReactorControlInput(controlRodInsertion, scramRequested, safetyInterlockEnabled, coolingRateMWPerK)`, `ReactorState(neutronFlux, delayedPrecursor, keff, coreTempKelvin, thermalPowerMW, cherenkovIntensity, scramActive, waterCovered, statusCode)`, `ReactorSimulator`.
  - Model thermal neutron moderation (neighbor water/graphite), control rod absorption, negative temperature feedback, single-group delayed neutrons (`beta_eff = 0.0065`), automatic SCRAM at `coreTempKelvin > 520K` or `keff > 1.015` when interlock enabled, and Cherenkov intensity when underwater & flux > threshold.
- JUnit tests MUST prove 5 physical invariants:
  1. Unmoderated bare fuel cannot reach criticality (`keff < 0.7`).
  2. `keff` strictly decreases monotonically with `controlRodInsertion` (`1.0` => `keff < 0.85`).
  3. Negative temperature feedback stabilizes operating temperature cleanly.
  4. Safety interlock triggers automatic SCRAM on overheat/supercriticality.
  5. `cherenkovIntensity > 0` strictly requires `waterCovered == true` and active flux.
- Implement open-top Pool Research Reactor blocks (`pool_reactor_controller`, `reactor_pool_wall`, `reactor_core_grid`, `leu_fuel_assembly`, `graphite_moderator`, `control_rod_assembly`), 3x3x3–5x5x5 multiblock validator with clear bilingual diagnostics, and `PoolReactorControllerBlockEntity` emitting water-shielded dynamic radiation.
- Add `PoolReactorGameTests` verifying assembly validation, criticality on rod withdrawal, SCRAM response, and safe shutdown.
- Verify all 4 gates, update `PROGRESS.md`, commit.

### WP-05: Cherenkov Blue Glow Rendering, Reactor Console UI & FE Power Loop
- Implement `SyncReactorTelemetryPayload` and `ReactorControlActionPayload` (`CustomPacketPayload` + server-side validation).
- Implement `PoolReactorMenu` and client-only `PoolReactorScreen`: 2D top-down core grid, `k_eff` gauge (subcritical/critical/supercritical color bands), temperature & thermal power meters, control rod +/- buttons, prominent red SCRAM button, safety interlock toggle, and dynamic one-line bilingual educational explanation of current state.
- Implement client-only `CherenkovPoolRenderer` (`BlockEntityRenderer`) and custom translucent blue underwater glow/particle effect proportional to `cherenkovIntensity`.
- Implement `HeatExchangerBlock` (`Capabilities.FluidHandler.BLOCK` for water) and `SteamTurbineBlock` (`Capabilities.EnergyStorage.BLOCK` outputting standard NeoForge FE).
- Add a GameTest confirming a critical pool reactor connected to heat exchanger + steam turbine generates non-zero FE, and verify dedicated-server safety.
- Verify all 4 gates, update `PROGRESS.md`, commit.

### WP-06: Built-In Bilingual Field Guide ("《核理实验手札》") & Guided Experiments
- Implement `PlayerDiscoveryData(Set<String> discoveredNuclides, Set<String> completedExperiments, Set<String> unlockedArticles)` as a persistent `AttachmentType` + `SyncDiscoveryPayload`.
- Implement `lab_notebook` item and client-only `LabNotebookScreen` with 4 tabs (zero third-party guide dependencies):
  1. **Experiments** (6 guided experiments synced with datagenerated Advancements):
     - `exp_01_background` (Geiger counter & natural background / K-40)
     - `exp_02_alara_shielding` (Wood vs Glass vs Lead for α/β/γ)
     - `exp_03_nuclide_chart` (Identify first nuclide in Analyzer)
     - `exp_04_half_life` (Observe radioactive decay into daughter nuclide)
     - `exp_05_criticality` (Sustain Pool Reactor criticality `0.98 <= k_eff <= 1.02` with Cherenkov glow)
     - `exp_06_clean_power` (Generate first FE via Heat Exchanger & Steam Turbine)
  2. **Interactive Nuclide Chart**: `(N, Z)` plot of the 24 nuclides using standard decay-mode colors (α yellow, β- blue, β+ red, stable black) with clickable detail cards.
  3. **Encyclopedia**: 6 concise, accurate bilingual articles (Background & Banana Equivalent Dose, α/β/γ/n Properties, ALARA Principles, Fission & Moderation, Why Cherenkov Radiation Glows Blue, Defense-in-Depth Nuclear Safety).
  4. **Multiblock Blueprints**: Layer-by-layer visual build guide for the 3x3 Pool Reactor & power loop.
- Add JUnit test asserting all 6 experiments & 24 nuclides have complete `en_us` and `zh_cn` guide entries, plus a GameTest for discovery persistence and experiment triggers.
- Verify all 4 gates, update `PROGRESS.md`, commit.

### WP-07: Stage 1 MVP Polish, Worldgen, Demo Commands & Release (`0.1.0-mvp`)
- Add datagenerated Overworld ore worldgen (`uraninite_ore`, `galena_ore`, `borax_ore` ConfiguredFeature, PlacedFeature, BiomeModifier).
- Add `/nucleolab` commands:
  - `/nucleolab demo pool_reactor` (spawns a complete demonstration 3x3 pool reactor + heat exchanger + turbine + energy buffer)
  - `/nucleolab demo shielding_lab` (spawns side-by-side α/β/γ sources behind wood/glass/lead walls for instant testing)
  - `/nucleolab discovery unlock_all` and `reset` (OP permission)
- Add `EndToEndMvpGameTests` verifying the full Stage 1 progression loop, write a clean bilingual `README.md`, run `./gradlew clean runData test runGameTestServer build`, and mark Stage 1 MVP COMPLETE in `PROGRESS.md`.
