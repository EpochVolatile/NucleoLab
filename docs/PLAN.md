# NucleoLab / 核理视界 — Engineering plan

## 26.0.0 之后的版本队列 / Work after 26.0.0

26.0.0 单独验收专服、访问权限、区块休眠与自动化。以下任务为规划，尚未随 26.0.0 实装。以每一版的实际测试结果决定何时交付。耗时估计不替代实机验证。

Release 26.0.0 covers server operations, access control, chunk lifecycle and automation. The following milestones are outside that release. Each needs its own implementation, bilingual player guidance, visual review, save upgrade and offline rebuild.

| 阶段 / Phase | 版本与目标 / Proposal | 建议实测 / What to demonstrate |
| --- | --- | --- |
| 验收 / Reliability | 26.0.1 八维排雷 / Cross-system regression | 在独立专服、骑缝重载、交互权限、自动化、时钟与维度、客户端重载、16 人压力和双语界面八方面复测。 Reproduce failures in tests before repairs. |
| 城镇电力 / Regional power | 26.1.0 高压输电与储热 / Transmission and thermal storage | 用桁架塔、垂弧导线、变电站和熔盐罐连接异地负载。比较同功率下不同电压的线路损耗，核对断线、重载和调峰前后能量收支。 Compare losses at equal power and verify energy balance through disconnection, reload and peak demand. |
| 城镇电力 / Regional power | 26.2.0 零碳科学小镇 / Science towns | 两村分别跟踪供电、供暖、淡水与医疗。验证路灯、交易和蓝图的解锁、服务中断与恢复，避免重复发奖。 Show independent village progression, service interruptions and one-time rewards. |
| 生存 / Survival | 26.3.0 手札分层投影 / Layered construction previews | 从游戏内同一份图纸生成分层投影、缺料表和错件定位。验证四朝向、边界区块、多人同时查看及纯生存徒手搭建，预览期间不改世界。 Build from the same drawings as the validator in four orientations without preview writes. |
| 远征 / Expeditions | 26.4.0 巡迹号改装与异维前哨 / Rover modules and outposts | 取样臂、隔热屏蔽、天线和助推器分别验证装拆与双人同步。在下界和末地检查微堆、散热翼、储能与维生，明确哪些环境规则来自模组设定。 Test removable modules, two riders and outpost survival across dimensions. Distinguish game environments from measured conditions. |
| 远征 / Expeditions | 26.5.0 工程动画与声场 / Motion and sound | 汽轮机、离心机、塔羽流、排风扇和径迹由设备状态驱动。实测转速插值、关机衰减、光影和多人声源上限，独立审核程序声效。 Compare operation with shutdown, including shaders, motion interpolation, spatial sound and client load. |
| 远征 / Expeditions | 26.6.0 双座破冰科考艇与深海阵列 / Icebreaker and submerged observatory | 船体、声呐、可破冰范围与领地权限联测。布放光学浮标，比较不同水深的探测背景并追踪资源去向。 Check navigation, protected ice, sonar, optical sensors and deep-sea resource use. |
| 生存 / Survival | 26.7.0 安全演练与荣誉馆 / Drills and exhibit cases | 验证主泵停转、氙毒等教学情境的可重复评分，明确游戏评分与现实认证的区别。检查展柜归属、装裱、拆除返还和旧收藏迁移。 Repeat classroom drills and verify ownership and recovery of mounted collections. |
| 发布 / Distribution | 26.8.0 生存与整合包平衡 / Modpack balance | 在原生与联动环境分别记录开荒、能量供需、资源瓶颈和可达性。区分实际游玩时长与加速模拟，逐条复核中英文说明。 Compare standalone and modded progression. Report simulated time separately from player hours. |
| 发布 / Distribution | 27.0.0 大版本整合与商店素材 / Distribution candidate | 验证 25.2.0 经各 26.x 版本迁移、多人长稳、隔离运行和复建。规划中英文商店页、至少 40 张实机图及发布工作流。提交各平台前另核对作者授权、素材来源与平台要求。 Test staged migrations and long-running servers. Prepare store pages, screenshots and a reviewed release workflow before any publication. |

## Historical roadmap

**Status: ALL GRAND ROADMAP MILESTONES COMPLETE (`0.1.0-mvp`–`9.0.0`, `WP-00`–`WP-73`) · Official `9.0.0` Ultimate Edition · MIT License**

Stage 1 (`0.1.0-mvp`), Stage 2 (`0.2.0`), Stage 3 (`1.0.0`), all 13/13 Fission Reactors (`2.1.0`), all 10/10 Grand Fusion Experimental Facilities (`3.0.0`), all 13/13 Three-Generation Detectors (`4.1.0`), Neutron Detection + NIM + Safety-Grade Nuclear I&C (`5.0.0`), Modern Spectrometers / Wearable Dosimetry / 2D Trackers / Upstream Metrology (`5.1.0`), Ionizing Radiation Metrology Primary Standards (`6.0.0`), Realistic Accelerators & Dual-Route Isotopes / Hot Cell / Hadron Clinic (`7.0.0`), Five Non-Fusion Megascience Facilities (`8.0.0`), and Complete Closed Fuel Cycle / Double Containment / Materials PIE / Nuclear Forensics / Dating / Astrophysics / Aerospace SEE & Dual-Beam NDT (`9.0.0` Ultimate Edition) are complete and verified. See [verification results](../PROGRESS.md).

## Grand Roadmap `6.0.0`–`9.0.0` (`WP-51`–`WP-73`, Completed)

### 6.0.0 Ionizing Radiation Metrology & Primary Standards (`WP-51`–`WP-55`)
- **WP-51**: Pure-Java `com.nucleolab.physics.metrology` (`DosimetryStandardsSimulator`, `ActivityStandardsSimulator`, `NeutronStandardsSimulator`, `CalibrationCertificateModel`), core nuclides `mn56`, `cf252`, `eu152` (**40 core nuclides**), and full JUnit suites (`MetrologyPhysicsTest`).
- **WP-52**: Dosimetry Primary Standards Hall — `free_air_ion_chamber` (FAIC + CPE + $k_{TP}/k_{\text{pol}}/k_s$), `graphite_cavity_standard` (Bragg-Gray), `water_calorimeter` (mK thermal dose), `iso_dosimetry_rail` (ISO 4037 track + `30×30×15 cm` Water Slab Phantom for `TLD/OSL` $H_p(10)$ vs free-in-air contrast).
- **WP-53**: Activity Absolute Metrology — `coincidence_4pi_counter` ($4\pi\beta\text{–}\gamma$ efficiency-free $N_0 = N_\beta N_\gamma / N_c$), `tdcr_lsc_counter` (3-PMT TDCR pure-$\beta$/EC absolute activity), `well_dose_calibrator` ($4\pi\gamma$ hospital dose calibrator with wrong-dial & syringe/vial self-absorption faults), and `hpge_efficiency_bench` ($\varepsilon(E)$ efficiency curve + `Co-60` `2505 keV` TCS true-coincidence summing correction).
- **WP-54**: Neutron Metrology Primary Standards — `manganese_bath_tank` ($\text{MnSO}_4$ sphere activating `Mn-56` for `Cf-252`/`Am-Be` emission rate), `shadow_cone_hall_bench` (ISO 8529 low-scatter direct vs Shadow Cone scatter subtraction), and `thermal_graphite_pile` (standard Maxwellian thermal column + bare vs Cd-covered gold-foil Cadmium Ratio $R_{\text{Cd}}$).
- **WP-55**: Persistent ISO/IEC 17025 `calibration_certificate` item/component, `/nucleolab metrology_institute`, Stage 8 `exp_51`–`exp_55` (**55 total**), 44 optional Create/AE2/Tinkers' compat recipes, clean `6.0.0` build + isolated JAR test + source ZIP.

### 7.0.0 Realistic Large Accelerators, Isotope Production & Nuclear Medicine (`WP-56`–`WP-61`)
- **WP-56**: Pure-Java `com.nucleolab.physics.accelerator` (`AcceleratorLadderSimulator`, `IsotopeProductionSimulator`, `RadiotherapySimulator`), medical nuclides `lu177`, `ga68`, `c11`, `at211` (**44 core nuclides**), JUnit suites.
- **WP-57**: 1:1 `tandem_van_de_graaff` (MV terminal + carbon stripper foil) & `superconducting_linac` (Ion Source + RFQ + DTL + 2 K Nb SRF cavities, beam-coupled to `2D MWPC/GEM` & `CVD Diamond`).
- **WP-58**: 1:1 `isochronous_cyclotron` (radial $B(r)$ + spiral-sector focusing), `synchrotron_storage_ring` (ramped $B(t)$–$f_{\text{RF}}(t)$, FODO tune resonance, BLM -> `beam_dump_block`), and `lwfa_plasma_bench` (GeV/m laser wakefield contrast).
- **WP-59**: Dual-Route Isotope Production — Reactor `pneumatic_rabbit_port` (`Mo-99`/`I-131`/`Lu-177`/`Pu-238`) vs Accelerator `high_flux_target_station` (cooling interlock & target window burn-through for `F-18`/`C-11`/`Ga-68`/`At-211`/`Ac-225`).
- **WP-60**: 1:1 Lead-Shielded `hot_cell_workstation` (HEPA negative pressure + tele-manipulator acid dissolution & ion-exchange separation + `6.0.0` QC gate -> `fdg_f18` / `lu177_psma` / `ac225_tat`), `proton_gantry_clinic` (Bragg Peak depth-dose visualization), and `bnct_therapy_bay` (`¹⁰B(n,α)⁷Li`).
- **WP-61**: `/nucleolab accelerator_isotope_center`, Stage 9 `exp_56`–`exp_62` (**62 total**), 52 compat recipes, clean `7.0.0` build + isolated JAR test + source ZIP.

### 8.0.0 Five Non-Fusion Megascience Facilities (`WP-62`–`WP-67`)
- **WP-62**: Pure-Java `com.nucleolab.physics.megascience` (`SpallationSourceSimulator`, `SynchrotronLightSimulator`, `OnionColliderSimulator`, `DeepUndergroundSimulator`, `CosmicAndRibSimulator`), superheavy `fl289`, `og294` + `xe136` (**47 core nuclides**), JUnit suites.
- **WP-63**: `spallation_neutron_source` (CSNS / SNS / ESS: LINAC+RCS -> tungsten spallation target -> liquid-H₂ moderator -> TOF diffraction & neutron imaging beamline).
- **WP-64**: `synchrotron_light_source` (SSRF / HEPS / XFEL: electron storage ring + Undulator/Wiggler + crystal Bragg diffraction beamline).
- **WP-65**: 1:1 `onion_collider_hall` (BEPC-II / LHC / CEPC: modular assembly using real Silicon Pixel, MWPC/Triple-GEM, LYSO/BGO ECAL, HCAL, Solenoid & Muon layers).
- **WP-66**: Deep Underground Low-Background Labs (`juno_neutrino_sphere` detecting reactor $\bar{\nu}_e$ oscillations from nearby PWRs + depth-dependent muon overburden; `pandax_xenon_tpc` dual-phase S1/S2 dark matter), `lhaaso_cosmic_array` (EAS PeV reconstruction), and `hiaf_rib_separator` ($B\rho$ fragment separator synthesizing superheavy elements).
- **WP-67**: `/nucleolab megascience_park`, Stage 10 `exp_63`–`exp_69` (**69 total**), Tab 9 Megascience Atlas, 60 compat recipes, clean `8.0.0` build + isolated JAR test + source ZIP.

### 9.0.0 Closed Fuel Cycle, Defense-in-Depth Containment, PIE, Nuclear Forensics & Interdisciplinary Nuclear Science (`WP-68`–`WP-73`)
- **WP-68**: Pure-Java `com.nucleolab.physics.advancedeng` (`FuelCascadePurexSimulator`, `ContainmentSafetySimulator`, `MaterialsPieSimulator`, `ForensicsAndInterdisciplinarySimulator`) + Multi-stage `uf6_centrifuge_cascade` (SWU plumbing), `heavy_water_enrichment_tower`, `purex_reprocessing_plant` (TBP pulse columns -> recycled MOX) & `deep_geological_repository`.
- **WP-69**: `containment_safety_console` (PRHR, ACC, Spray, **Passive Autocatalytic Recombiner PAR** for Zr-H₂O hydrogen mitigation, Core Catcher), `decontamination_shower`, `ki_iodide_tablet`, and `core_loading_optimizer` (multi-enrichment + `Gd₂O₃` burnable poison flattening power peaking $F_q$).
- **WP-70**: `materials_pie_hotcell` (accumulating real `dpa` in reactors/fusion/spallation across Carbon Steel, 316SS, Zircaloy, ODS Steel, SiC -> DBTT embrittlement, void swelling, He bubble embrittlement).
- **WP-71**: `nuclear_forensics_bench` (IAEA Safeguards mystery sample cases: HPGe enrichment + `Th-230/U-234` radiochronometry purification age + passive neutron multiplicity counting).
- **WP-72**: `radiometric_dating_lab` (`C-14` AMS / `K-40–Ar-40` / `U-238–Pb-206`), `nuclear_astrophysics_table` (pp/CNO/3α/s-process/r-process), `aerospace_see_tester` (heavy-ion SEU/SEL on standard vs TMR hardened circuits), and `ndt_radiography_bench` (X/γ vs Neutron Radiography contrast).
- **WP-73**: `/nucleolab nuclear_city` ultimate showcase campus, Stage 11 `exp_70`–`exp_76` (**76 total**), 68 compat recipes, All-System Master Benchmark, clean `9.0.0` build + isolated JAR test + source ZIP.

## 5.1.0 Modern Room-Temp Spectrometers, Wearable Dosimetry, 2D Beam Trackers & Upstream Metrology (`WP-46`–`WP-50`, Completed)

- **WP-46 (Pure-Java Advanced Detector & Upstream Physics Kernel + `La-138`)**: Added primordial `la138` (`1435.8 keV` EC → `ba138` & `788.7 keV` β⁻ → `ce138`, **37 core nuclides**), expanded `DetectorArchetype` to **22 unified entries across 5 families** (`11` left + `11` right balanced Tab 8 `DetectorAtlasView`), and built `com.nucleolab.physics.advanced` (`ModernSpectrometerSimulator`, `PassiveDosimetrySimulator`, `UpstreamProcessSimulator`, `BeamTracker2DSimulator`) with full JUnit verification (`AdvancedDetectorPhysicsTest`, `UpstreamProcessPhysicsTest`).
- **WP-47 (Upstream 12N Ge Zone Refining, CZ/FZ Silicon, PMT/SiPM Opto Fab & C-V/He-Leak Metrology)**: Built `zone_refining_furnace` (with 3D sweeping RF induction coil `ZoneRefiningRenderer`), `optoelectronics_fab_bench` (10-stage vacuum PMT & SPAD SiPM), `metrology_characterization_bench` (`C-V` `1/C²` full-depletion knee $V_{\text{fd}}$, 4-point resistivity sorter, He mass-spec leak test `≤ 10⁻⁹ mbar·L/s`), 5 upstream items, 11 PNGs (`272` total), and `UpstreamMetrologyGameTests`.
- **WP-48 (Modern Spectrometers `CZT`/`LaBr₃`/`SDD`, Wearable `TLD`/`OSL` Badges & `2D MWPC/Triple-GEM` Profiler)**: Built `modern_spectrometer_bench`, wearable `tld_badge` & `osl_badge` (`PassiveBadgeComponent`, `PassiveDosimeterBadgeItem` accumulating real 3D `RadiationField` dose in `inventoryTick`) + `dosimetry_reader_oven` (TLD Glow Curve / OSL laser decay & `260–420 °C` annealing), `beam_profiler_2d` (MWPC wire short / MHz saturation vs Triple-GEM `70 µm` 8×8 heatmap + `BeamProfiler2DRenderer` + Cyclotron cable link), 7 items, 13 PNGs (`285` total), flipped **ALL 22/22 detectors live**, and verified `ModernDetectorsAndDosimetryGameTests`.
- **WP-49 (`/nucleolab advanced_lab`, Stage 7 Exp 47–50, 36 Soft-Compat Recipes & All-22 Benchmark)**: Built walkable `23×18×6` 3-wing `/nucleolab advanced_lab`, split `LabNotebookScreen` cleanly into 7 stages (`S1`–`S7`) with **`exp_47`–`exp_50` (50 total experiments)**, expanded optional `neoforge:mod_loaded` recipes to **36** (Create ×13, AE2 ×13, Tinkers' ×10), upgraded `DetectorPerformanceTest` to benchmark **ALL 22/22 detectors + Upstream + NIM + I&C**, and verified `AdvancedLabReleaseGameTests`.
- **WP-50 (Official `5.1.0` Release)**: Clean offline build (`clean runData test runGameTestServer build --offline`), isolated `nucleolab-5.1.0.jar` GameTest verification (`114/114`), docs update, and `nucleolab-5.1.0-source.zip` export.

## 5.0.0 Neutron Detection, Modular NIM Electronics & Safety-Grade Nuclear I&C (`WP-41`–`WP-45`, Completed)

- **WP-41 (Pure-Java Neutron, NIM & I&C Physics Kernel + `Au-198`)**: Added `au198` (`411.8 keV` → `hg198`, 36 core nuclides) + `HPGe` peak recognition, expanded `DetectorArchetype` to **17 unified entries** (+4 Neutron Detectors), balanced 9+8 Tab 8 `DetectorAtlasView`, and built `com.nucleolab.physics.ic` (`NeutronDetectorSimulator`, `NimElectronicsSimulator`, `NuclearIcControllerSimulator` with Rod Withdrawal Prohibit RWP closed-loop PID).
- **WP-42 (Neutron Bench, Bonner Spheres, `Au-197` Foil Activation & Modular NIM Crate)**: Built `neutron_detector_bench` (`NeutronBenchRenderer` scalable Bonner PE spheres), `nim_electronics_crate` (`NimCrateRenderer`), `ic_signal_cable` (`IcLinkComponent`), 10 new neutron/NIM items, 14 PNGs (`253` total), flipped **ALL 17/17 detectors live**, and verified `NeutronAndNimGameTests`.
- **WP-43 (Safety-Grade Nuclear I&C Modules & Live Facility Coupling)**: Added live hardwired SCRAM/PID coupling hooks to `PlantReactorControllerBlockEntity`, `PoolReactorControllerBlockEntity`, and `FusionFacilityControllerBlockEntity`; built `rps_voting_cabinet` (2-of-3 voting + 3D LEDs), `auto_crdm_controller` (10-decade Ex-Core NIS + closed-loop PID), `area_radiation_monitor` (live Redstone `0–15` + CVD Diamond vs Silicon harsh-field test + 3D strobe beacon), `control_room_console` (SCADA wall + Auto-Wire + remote SCRAM + report export), 8 PNGs (`261` total), and `NuclearIcCouplingGameTests`.
- **WP-44 (`/nucleolab ic_campus`, Exp 43–46, 28 Soft-Compat Recipes & All-17 + I&C Benchmark)**: Added walkable `23×22×13` `/nucleolab ic_campus` coupling a live `7×11×7` PWR to Control Room SCADA/RPS/PID/ARMs + Neutron/`Au-198`/`77 K HPGe` + 3 NIM crates, added Stage 6 Experiments `exp_43`–`exp_46` (**46 total**), expanded optional `neoforge:mod_loaded` recipes to **28** (Create ×10, AE2 ×10, Tinkers' ×8), benchmarked **ALL 17/17 detectors + NIM + RPS/PID** (`~0.24 ms` mean), and verified `IcCampusReleaseGameTests`.
- **WP-45 (Official `5.0.0` Release)**: Clean offline build (`clean runData test runGameTestServer build --offline`), isolated `nucleolab-5.0.0.jar` GameTest verification (`111/111`), docs update, and `nucleolab-5.0.0-source.zip` export.

## 4.1.0 Complete Semiconductor Detector Branch (`WP-38`–`WP-40`, Completed)

- **WP-38 (Pure-Java Semiconductor Kernel + `Am-241` & `Fe-55`)**: Expanded `NuclideRegistry` to **35 core nuclides** (`am241 -> np237 -> pa233`, `fe55 -> mn55`), expanded `DetectorArchetype` to **13 entries**, implemented `SemiconductorDetectorSimulator` (SBD α / contamination / thick Au, Si PIN high-resistivity depletion / $\text{SiO}_2$ passivation / `Fe-55` 5.9 keV, CVD Diamond 5.47 eV wide-bandgap 450 K & 120× beam radiation hardness / `scCVD` vs `pCVD`, universal Guard Ring & CSPA), and upgraded `HpgeDetectorSimulator` (Dewar vacuum loss, P/N-type, 77 K LN₂ vs 95 K Electrocooler).
- **WP-39 (`3×3×3` MPCVD Diamond Reactor, Cleanroom Fab & I-V/CSPA Benches, HPGe Vacuum Upgrade)**: Built `cvd_reactor_controller`/`cvd_chamber_casing` + 3D plasma renderer, `semiconductor_fab_bench`, `semiconductor_test_bench` + live log I-V / spectrum / stress-test console + 3D TO-can renderer, 11 semiconductor items, 17 deterministic 16×16 PNGs (`239` total), upgraded `HpgeCryostatBlockEntity`/`Screen`, flipped all 13/13 detectors live, and verified `SemiconductorDetectorGameTests`.
- **WP-40 (4-Wing `/nucleolab detector_park`, 20 Soft-Compat Recipes, Exp 41–42 & `4.1.0` Release)**: Added Semiconductor Cleanroom & CVD Wing to `/nucleolab detector_park`, added Experiments `exp_41`–`exp_42` (42 total), expanded optional `neoforge:mod_loaded` recipes to 20 (Create ×7, AE2 ×7, Tinkers' ×6), upgraded `DetectorPerformanceTest` to all 13/13 detectors concurrently (`0.242 ms` mean), and released verified standalone `nucleolab-4.1.0.jar`.

## 4.0.0 Unified 3-Generation Radiation Detector & Gamma Spectroscopy Tech Tree (`WP-31`–`WP-37`)

Build a scientifically authentic, zero-mandatory-dependency radiation detector engineering tree uniting **Gas-Filled Detectors** (Ionization Chamber, Proportional Counter, G-M Tube), **Scintillation Detectors** (Plastic, Liquid LSC, `CsI(Tl)`, `NaI(Tl)`, `BGO`, `LYSO(Ce)`), and **77 K Semiconductor Spectroscopy** (`HPGe`), complete with authentic crystal-growth & optical-chain failure physics, mandatory `¹³⁷Cs`/`⁶⁰Co` MCA calibration, and optional soft compatibility (`c:` tags, Fluid/Item/Energy capabilities, and `neoforge:mod_loaded` conditional recipes) for Create, AE2, and Tinkers' Construct:

- **Part 1 (`4.0.0-alpha`, `WP-31`–`WP-34`, Completed)**:
  - **WP-31 (Pure-Java Detector & Gamma Spectroscopy Kernel `com.nucleolab.physics.detector` + Tritium `H-3`)**: Add `h3` (Tritium, `12.32 a`, `5.68 keV` mean β⁻ / `18.6 keV` endpoint -> `he3`, 33 core nuclides). Model 10-entry unified `DetectorArchetype` catalog, `PhotodetectorType` (Bialkali PMT vs SiPM spectral matching & $V^7$ HV drift), `CrystalGrowthSimulator` (Organic deoxygenation/annealing, Bridgman gradient/lowering/ppm Tl doping, Czochralski melt/pull/rpm/Ce doping), `OpticalChainModel` (Fresnel/TIR coupling grease loss, $\text{BaSO}_4$ reflection, `NaI(Tl)` hygroscopic deliquescence ruin, ambient light flooding, FWHM), and 256-bin `GammaSpectrumSimulator` (photopeak $\propto Z^{4.2}/E^{3.2}$, Compton edge, backscatter, escape peaks, `LYSO` natural `Lu-176` self-background, LSC low-energy β, 2-point `¹³⁷Cs`/`⁶⁰Co` calibration & unknown nuclide identification).
  - **WP-32 (Crystal Growth Furnace, Optical & Glovebox Pipeline + Failure Modes)**: `3×5×3` Bridgman/Czochralski Single-Crystal Growth Furnace (`CrystalFurnaceRenderer` + `CrystalFurnaceScreen`), Polymerization & LSC Bench, Optical Polishing & $\text{BaSO}_4$ Bench, Inert Glovebox & Optoelectronic Assembly Bench, all raw/purified materials, `scintillator_ingot`, `lsc_vial`, `detector_probe` (with live unsealed `NaI(Tl)` moisture deliquescence ticking), and `CrystalFabricationGameTests`.
  - **WP-33 (Low-Background Lead-Shielded MCA Castle, 3D Renderer & Handheld Spectrometer)**: `3×3×3` Lead-Shielded MCA Gamma Spectrometer (`McaSpectrometerScreen` with live 256-bin spectrum plot, `¹³⁷Cs`/`⁶⁰Co` 2-point calibration workflow, HV ripple toggle, unknown nuclide ID, `spectrum_data_card` export), 3D `McaCastleRenderer`, portable `handheld_gamma_spectrometer` item, and `McaSpectrometerGameTests`.
  - **WP-34 (Optional Create/AE2/Tinkers Soft Compat, Tab 8 Detector Atlas, Exp 34–37, `/nucleolab demo detector_lab` & `4.0.0-alpha` Release)**: Standard `c:` tags, Fluid/Item/Energy/Comparator interop, datagenerated `neoforge:mod_loaded` conditional recipes for Create, AE2, and Tinkers' Construct; Field Notes Tab 8 (`DetectorAtlasView` / 「探测图谱」); Stage 6 experiments `exp_34`–`exp_37` (37 total); walkable `/nucleolab demo detector_lab` cleanroom; `DetectorPerformanceTest`; clean build + isolated `nucleolab-4.0.0-alpha.jar` verification.
- **Part 2 (`4.0.0`, `WP-35`–`WP-37`, Completed)**:
  - **WP-35**: Complete Three-Class Gas-Filled Detector Craft, Wiring & Plateau Curves — Ionization Chamber (Guard Ring fA dark current, zero dead time), P-10 Proportional Counter (centered 25 µm W wire, bakeout), Crafted Halogen/Organic G-M Tube (quench gas, plateau, dead-time loss), Scheme A / Scheme B / Electrometer DC wiring, `gas_tube_fabricator`, and `gas_detector_test_bench`.
  - **WP-36**: `3×3×4` 77 K Liquid-Nitrogen Cooled `HPGe` Semiconductor Gamma Spectrometer (`~0.19%` FWHM resolving `U-235 185.7 keV` vs `Ra-226 186.2 keV` doublet + 0.67 eV thermal dark-current interlock + `180–192 keV` zoom overlay).
  - **WP-37**: `/nucleolab detector_park` 3-generation exhibition hall, 14 optional Create/AE2/Tinkers' soft-compat recipes, 10/10 Live Detector Atlas, Experiments `exp_38`–`exp_40` (40 total), all-10 detector benchmark, and official `4.0.0` release.

## 3.0.0 Grand Fusion Experimental Facilities (`WP-24`–`WP-30`)

Build authentic 1:1 realistic Steve-scale (1 block = 1 m) **Fusion Experimental Science Devices & Engineering Platforms** explicitly distinguished from commercial power plants (`Q_plasma` / `Q_target` vs `Q_wall` wall-plug accounting), with zero third-party dependencies and 100% preservation of the Stage 3 `5×3×5` teaching mini-tokamak and all 13 fission reactors:

- **Part 1 (`3.0.0-alpha`, `WP-24`–`WP-27`, Completed)**:
  - **WP-24 (Pure-Java Fusion Experimental Kernel, `com.nucleolab.physics.fusionlab`)**: Confinement categories (`MAGNETIC`, `INERTIAL`, `ENGINEERING`), 10 fusion facility archetypes, magnet technologies (`COPPER_PULSE`, `LTS_SUPERCONDUCTING`, `HTS_HIGH_FIELD`), `DD`/`DT`/`D_HE3` plasma fuels, `McfFacilitySimulator` (Tokamak $B^4$ & pulse limits, Stellarator $I_p=0$ disruption immunity, Spherical Tokamak high-$\beta$ up to 32%, RFP edge field reversal $F<0$, Magnetic Mirror loss cone $\sin^2\theta=1/R_m$, explicit $Q_{\text{plasma}}$ vs $Q_{\text{wall}}$), `IcfPulseSimulator` (Laser ICF Hohlraum $Q_{\text{target}}$ vs $Q_{\text{wall}}$ & Z-Pinch 20–26 MA $P_B \propto I^2/r^2$), and `CraftTestbedSimulator`.
  - **WP-25 (1:1 Monumental Tokamaks & 3D D-Shaped Plasma)**: `15×11×15` Superconducting Burning-Plasma / Long-Pulse Tokamak (ITER/BEST/HL-3/EAST/KSTAR), `9×7×9` Compact HTS High-Field 12 T Tokamak (SPARC), and `11×7×11` Copper-Coil Pulsed Tokamak (J-TEXT) with central solenoid, tungsten divertor, NBI/RF launcher, cryo-plant blocks, `FusionFacilityScreen` (Lawson plot + $Q_{\text{plasma}}$ vs $Q_{\text{wall}}$ + divertor heat flux), and pure-NeoForge 3D D-shaped helical plasma renderer.
  - **WP-26 (Stellarator, Spherical Tokamak, RFP & Magnetic Mirror)**: `15×9×15` 5-fold twisted Stellarator (W7-X/LHD), `11×9×11` cored-apple high-$\beta$ Spherical Tokamak (NSTX-U/MAST-U/EXL-50U), `13×5×13` counter-helical Reversed-Field Pinch (KTX/RFX/MST), and `7×7×15` linear Tandem Magnetic Mirror (GDT/WHAM) with distinct 3D geometry renderers.
  - **WP-27 (MCF Demos, Tab 7 Fusion Atlas & `3.0.0-alpha` Release)**: `/nucleolab demo iter_tokamak`, `east_tokamak`, `sparc_tokamak`, `jtext_tokamak`, `stellarator_w7x`, `spherical_tokamak`, `rfp_ktx`, `magnetic_mirror`; Field Notes Tab 7 (`Fusion Atlas` / 「聚变图谱」) covering all 10 archetypes and real-world domestic/international facility reference cards; Stage 5 experiments `exp_28`–`exp_30`; clean build + isolated `nucleolab-3.0.0-alpha.jar` verification.
- **Part 2 (`3.0.0`, `WP-28`–`WP-30`, Completed)**:
  - **WP-28**: 1:1 `11×11×11` Laser ICF Target Chamber Sphere (NIF / 神光 / LMJ) with converging laser beamlines, gold Hohlraum implosion flash, and $Q_{\text{target}}$ vs $Q_{\text{wall}}$.
  - **WP-29**: `13×7×13` Radial Z-Pinch Pulsed-Power Deck (Sandia Z / 电磁驱动平台) + `15×9×13` CRAFT (夸父) Fusion Engineering Test Hall (magnet quench, divertor high heat flux, breeding blanket).
  - **WP-30**: `/nucleolab fusion_park`, experiments `exp_31`–`exp_33`, full fusion benchmark, and `3.0.0` official release.

## 2.1.0 Complete Fission Roster (`WP-23`, completed)

- **WP-23 ($\text{CO}_2$ Magnox/AGR, Integral SMR & Dedicated Production Pile)**:
  - **Magnox / AGR (`CARBON_DIOXIDE` + `GRAPHITE`)**: Monumental `9 × 13 × 9` prestressed vessel + 9 roof CRDM towers (`17 m`), Magnox natural-U (`670 K / 2.4 MPa`) vs AGR LEU (`900 K / 4.0 MPa`) Boudouard $\text{C}+\text{CO}_2 \rightleftharpoons 2\text{CO}$ temperature cap, full-power online refueling, `/nucleolab demo magnox_plant`.
  - **Integral SMR (`SMR_INTEGRAL`, `INTEGRAL_PASSIVE`)**: Slender `5 × 13 × 5` integral pressure vessel housing internal `STEAM_GENERATOR` & `PRESSURIZER` above the lower core, zero external primary piping, buoyant passive natural circulation, `/nucleolab demo smr_plant`.
  - **Dedicated Plutonium / Isotope Production Reactor (`PRODUCTION_BREEDER`)**: Monumental `9 × 11 × 9` fast `MOX` + 40-column outer `FERTILE_BLANKET` irradiation pile (`BR > 1.20`), no electrical turbine, rejecting heat directly into a `15 × 21 × 15` cooling tower while breeding `pu239` alongside a Nuclide Analyzer, `/nucleolab demo production_reactor`.
  - Expanded Field Notes to **27 experiments** (`exp_26`–`exp_27`), **9 coolants**, **13/13 live Reactor Atlas archetypes**, 13-plant concurrent benchmark (`0.0195 ms` mean), and official **`2.1.0`** release.

## 2.0.0 Part 2 work order (`WP-19`–`WP-22`, completed)

Complete all 11 real-world nuclear reactor archetypes, all 6 Generation-IV International Forum (GIF) reference systems, reactor engineering purpose modes (Commercial Power, Compact Naval Propulsion, Research/Test, Breeder/Production), realistic monumental Steve-scale demos, and a walkable GIF Gen-IV Exhibition Park — with zero external dependencies and full backward compatibility.

- **WP-19 (Thermal Spectrum Expansion)**: Implement **PHWR/CANDU** (`Natural Uranium` + `Heavy Water` moderator/coolant + `Online Refuel Machine` replenishing reactivity while running), **HTGR/VHTR** (`TRISO Pebble Bed` + `Graphite` + `Helium Gas` up to `1150 K` + `Process Heat Reformer` generating industrial `hydrogen_cell`), and **RBMK** (`LEU` + `Graphite` + `Boiling Water` positive void reactivity teaching case caught cleanly by safety interlock SCRAM).
- **WP-20 (Fast Breeders, Complete GIF Gen-IV & Naval Purpose)**: Implement **LFR** (`Lead-Bismuth` chemically inert fast breeder with direct 2-loop SG + `Coolant Trace Heater` freeze protection), **GFR** (`Helium Gas` unmoderated fast breeder with high-temp efficiency), **SCWR** (`25.0 MPa` Supercritical Water with zero boiling phase boundary and `>44%` Rankine efficiency), and **Compact Naval Propulsion** (`5×7×5` `HEU_COMPACT` pressurized submarine/carrier core). All 8 coolants and all 11 reactor archetypes become 100% live and buildable.
- **WP-21 (Seven Monumental Part 2 Demos, Exp 22–25 & Complete 11/11 Atlas)**: Add `/nucleolab demo phwr_plant`, `vhtr_plant`, `rbmk_plant`, `lfr_plant`, `gfr_plant`, `scwr_plant`, and `naval_reactor`; expand Field Notes to 25 experiments (`exp_22`–`exp_25`) and complete **11/11 live Reactor Atlas**; verify full progression and `2.0.0-alpha -> 2.0.0` save compatibility.
- **WP-22 (GIF Gen-IV Park, 11-Plant Benchmark & `2.0.0` Official Release)**: Add `/nucleolab gif_park` showcasing all 6 official GIF Gen-IV systems (`VHTR`, `MSR`, `SFR`, `LFR`, `GFR`, `SCWR`) running side-by-side; add `AllElevenPlantsPerformanceTest` warm-JVM benchmark; bump to `2.0.0`, run clean offline verification + isolated `nucleolab-2.0.0.jar` GameTest verification + source archive export.

## 2.0.0-alpha Part 1 work order (`WP-15`–`WP-18`, completed)

Build a **standalone, zero-dependency, Create-inspired giant modular nuclear power plant system** featuring visible animated machinery (rising/dropping CRDM control rods, transparent flowing coolant pipes, spinning centrifugal pump impellers, multi-stage giant rotating turbine blades, and clean steam-plume hyperbolic cooling towers) powered by an **orthogonal nuclear-engineering physics & classification engine** (`NeutronSpectrum` × `ModeratorType` × `CoolantType` × `FuelRoute` × `LoopTopology` × `ReactorPurpose` × Gen-IV GIF).

- **WP-15**: Pure-Java orthogonal reactor taxonomy (`com.nucleolab.physics.plant`), multi-spectrum neutronics (`ModularReactorSimulator`), Rankine/Brayton power-island simulation (`PowerIslandSimulator`), and 3 new core nuclides (`pa233`, `u233`, `n16` + daughters `th233`, `o16`, `th229` chain) expanding `NuclideRegistry.core()` from 29 to 32.
- **WP-16**: Giant modular pressure vessel (`5x5x5` to `9x9x9`), animated roof CRDM control rod drive, transparent flowing coolant pipes, spinning impeller coolant pump, pressurizer, steam generator, intermediate sodium HX, MSR freeze plug + underground salt drain tank, topology scanner, and `PlantReactorScreen`.
- **WP-17**: Giant multi-stage rotating turbine-generator (`3x3x7` to `3x3x11` horizontal multiblock with smooth client-only 3D spinning rotor & blades, BWR short-lived `N-16` radiation vs PWR clean secondary steam) and `5x7x5` hyperbolic cooling tower with condenser efficiency boost and clean white water-vapor plume.
- **WP-18**: Four flagship mega-reactor demos (`/nucleolab demo pwr_plant`, `bwr_plant`, `msr_plant`, `sfr_plant`), 4 new guided experiments (`exp_18`–`exp_21`), Reactor Engineering Atlas tab in Field Notes (`PlayerDiscoveryData.reactorArchetypes`), `1.0.0 -> 2.0.0-alpha` save compatibility, performance benchmark, and `2.0.0-alpha` release.
- **Deferred (Part 2, `WP-19`–`WP-22`, targeting `2.0.0`)**: Remaining 6 reactor archetypes (`PHWR/CANDU` with natural U + online refueling, `HTGR/VHTR` pebble bed + hydrogen/process heat, `RBMK` positive void coefficient teaching case, `LFR` lead-bismuth fast, `GFR` gas-cooled fast, `SCWR` supercritical water), naval/production/research purpose modes, and full GIF Gen-IV hall.

---

## Stage 3 work order (completed at 1.0.0)

You are executing the final milestone of **NucleoLab / 核理视界** in the existing `0.2.0` repository (`.`). Stage 1 (`WP-00`–`WP-07`) and Stage 2 (`WP-08`–`WP-11`) are complete and verified. You are now authorized to execute **Stage 3 (`WP-12` through `WP-14`)**, release **`1.0.0`**, and adopt the **MIT License**.

## 0. Continuity, Backward Compatibility & Constitution
1. First update `AGENTS.md` and `docs/PLAN.md` to authorize Stage 3 (`WP-12` through `WP-14`). Keep every architectural rule unchanged and strict:
   - `com.nucleolab.physics.**` MUST remain 100% pure Java 21 (ZERO `net.minecraft.*`, `net.neoforged.*`, `com.mojang.*`, or `org.lwjgl.*` imports).
   - Client-only code (`Screen`, `BlockEntityRenderer`, plasma/beam visuals, HUD) MUST stay strictly under `com.nucleolab.client.**`.
   - All models, blockstates, recipes, loot tables, tags, advancements, and `en_us`/`zh_cn` lang files MUST be generated via `./gradlew runData`.
   - All model-referenced textures MUST be 16x16 PNGs deterministically generated by `tools/generate_textures.py` (Python standard library only) and committed.
   - `ArchitectureGuardTest` MUST remain strict and green; NEVER weaken assertions.
2. **Preserve Full Backward Compatibility (`0.1.0-mvp` & `0.2.0` saves)**:
   - Extend `PlayerDiscoveryData` using `optionalFieldOf("standard_model", Set.of())` so existing Stage 1 and Stage 2 worlds load cleanly with empty Standard Model progress.
   - Keep all 29 core nuclides, all 14 Stage 1–2 experiments, all 6 existing `/nucleolab demo` commands, and all 44 existing GameTests intact and passing.
   - Plug new modules cleanly into `NucleoLab.java` (`FusionContent`, `ColliderContent`), `RadiationEmitter`/`RadiationField`, `GuideProgress`, and `LabCommands`.
3. **Workflow & Verification Gates per WP**:
   - Execute `WP-12` → `WP-13` → `WP-14` strictly in order, one clean git commit per WP including updated `PROGRESS.md` and `docs/PHYSICS.md`.
   - Every WP MUST pass all gates with exit code 0:
     1. `python tools/generate_textures.py` (when textures change)
     2. `./gradlew runData`
     3. `./gradlew test`
     4. `./gradlew runGameTestServer`
     5. `./gradlew build`

---

## Stage 3 Execution Plan (WP-12 to WP-14)

### WP-12: Tokamak Magnetic Confinement Fusion & Lawson Triple Product (`com.nucleolab.physics.fusion` + `com.nucleolab.fusion`)
1. **Pure-Java Fusion Physics Kernel (`com.nucleolab.physics.fusion`)**:
   - `FusionFuel { DT, D_HE3 }`:
     - `DT`: `D + T -> He-4 (3.5 MeV) + n (14.1 MeV)` — lower ignition temperature (~15–20 keV optimal for `Q`), high fast-neutron fraction (80% of energy in 14.1 MeV neutrons -> strong external neutron field via `RadiationEmitter`, requires blanket + water/paraffin shielding; neutrons breed tritium in lithium blanket!).
     - `D_HE3`: `D + He-3 -> He-4 (3.6 MeV) + p (14.7 MeV)` — near-aneutronic (dramatically lower neutron radiation, tiny residual D-D side-reaction neutron term), requires significantly higher plasma temperature (~50–70 keV) and stronger magnetic field `B` to overcome higher Coulomb barrier.
   - `TokamakConfig(int coilCount, int blanketCount, boolean vacuumValid, boolean cryoCooled)`
   - `TokamakControlInput(FusionFuel fuel, double heatingPowerMW, double magneticFieldTesla, double fuelInjection, boolean enabled)`
   - `TokamakState(double temperatureKeV, double density1e20m3, double confinementTimeS, double tripleProduct, double fusionPowerMW, double inputPowerMW, double gainQ, double betaRatio, double plasmaGlow, boolean ignited, boolean disruptionLatched, String statusCode)`
   - `TokamakSimulator`:
     - Smooth Bosch-Hale-inspired reactivity `<sigma*v>(T)` peaking at realistic keV scales for `DT` vs `D_HE3` (document exact formulas, ITER/Lawson references, and teaching scaling clearly in `docs/PHYSICS.md`).
     - Computes Lawson triple product `n * T * tau_E`, plasma gain `Q = P_fusion / P_aux` (`Q >= 1` scientific breakeven; `Q >= 5` burning plasma where alpha/charged-product self-heating dominates), and Troyon/beta stability limit.
     - Exceeding beta stability limit or losing vacuum/cryo triggers a clean latched **magnetic disruption / quench shutdown** (safe educational shutdown, NEVER explodes the player's base).
2. **Compact 5x3x5 Mini-Tokamak Multiblock & Rendering**:
   - Blocks (`com.nucleolab.fusion.FusionContent`):
     - `tokamak_controller` (Block + BE implementing `RadiationEmitter` + `Capabilities.EnergyStorage.BLOCK` for startup auxiliary heating FE input and net fusion FE export when `Q > 1` + Menu + client `TokamakScreen`)
     - `superconducting_coil` (toroidal field magnet blocks; cryo-boosted by adjacent `ICE`/`PACKED_ICE`/`BLUE_ICE`)
     - `tritium_blanket` (lithium first-wall blanket blocks around the ring; slowly breeds `tritium_cell` during `DT` operation)
     - `vacuum_vessel_window` (translucent armored torus viewing ring)
   - Items: `deuterium_cell`, `tritium_cell`, `helium3_cell` (clean survival recipes + lab supply).
   - Client-only `TokamakPlasmaRenderer` (`BlockEntityRenderer`): renders a smooth, softly rotating glowing toroidal plasma ring floating inside the 5x3x5 chamber (`magenta-violet` for `DT`, bright `cyan-white` for high-T `D_HE3`), fading smoothly to zero on shutdown/disruption.
   - Client-only `TokamakScreen`: displays a live **Lawson Diagram** (`T` vs `n*T*tau_E` with `Q = 1` breakeven and `Q = 5` burning-plasma curves + live plasma operating dot), `DT` / `D-He3` fuel selector, `B`-field & heating controls, `Q` & net `FE/t` readouts, reset-after-disruption button, and dynamic bilingual educational callouts.
3. **Field Notes, Demo & Tests**:
   - Add Experiment `exp_15_tokamak_breakeven` (assemble 5x3x5 Tokamak and sustain `Q >= 1` breakeven; also add Fusion encyclopedia article & Tokamak layer blueprint page to `LabNotebookScreen`, cleanly paginated into Stage 1 / Stage 2 / Stage 3!).
   - Add `/nucleolab demo tokamak` (ready-to-operate 5x3x5 Tokamak with blue-ice cryo blocks, pre-charged startup FE buffer, fuel barrel, and glowing signs).
   - JUnit tests: `DT` reaches `Q > 1` at lower `T` than `D_HE3`; `D_HE3` emits far less neutron flux than `DT` at comparable fusion power; `B = 0` or invalid vacuum yields zero confinement; beta overload triggers latched disruption cleanly.
   - GameTest: assemble 5x3x5 Tokamak, power startup, reach `Q >= 1` and export net FE, compare `RadiationField` neutron rate of `DT` vs `D_HE3`, verify vacuum breach triggers disruption, and earn `exp_15`.
   - Pass all 5 gates, update `PROGRESS.md` & `docs/PHYSICS.md`, commit `feat(wp-12): implement tokamak fusion, Lawson criterion, and plasma rendering`.

---

### WP-13: Micro Ring Collider & 17-Particle Standard Model Collection Wall (`com.nucleolab.physics.collider` + `com.nucleolab.collider`)
1. **Pure-Java Standard Model & Detector Reconstruction Kernel (`com.nucleolab.physics.collider`)**:
   - `StandardModelParticle` (ALL **17 elementary particles** with PDG 2024 masses, electric charges, spins, discovery years, and categories):
     - **6 Quarks**: `up`, `down`, `charm`, `strange`, `top`, `bottom`
     - **6 Leptons**: `electron`, `muon`, `tau`, `electron_neutrino`, `muon_neutrino`, `tau_neutrino`
     - **4 Gauge Bosons**: `photon`, `gluon`, `w_boson`, `z_boson`
     - **1 Scalar Boson**: `higgs_boson`
   - `EnergyTier` (center-of-mass `sqrt(s)` tiers in GeV, e.g., `0.1`, `2`, `15`, `100`, `250`, `500` GeV) gating particle accessibility according to real mass thresholds (e.g., `W`/`Z` unlock at `100 GeV`, `Higgs` `125.1 GeV` at `250 GeV`, `Top` `172.7 GeV` at `500 GeV`).
   - `DetectorEvent` & `ColliderSimulator`:
     - Models 5 authentic collider detector channels: **Inner Tracker** (charged vs neutral tracks), **ECAL** (`e±`, `γ` energy spikes), **HCAL** (quark/gluon hadron jets — explicitly explaining **color confinement** in `docs/PHYSICS.md`!), **Muon Chambers** (outer penetrating muon hits), and **Missing Transverse Energy (`missingEtGeV`)** (how colliders infer invisible neutrinos `ν_e`, `ν_μ`, `ν_τ` and `W -> l + ν`!).
     - Produces deterministic seeded `DetectorEvent`s with an invariant-mass / energy readout, visual track/tower geometry, true target `StandardModelParticle`, and 3 candidate choices (1 correct + 2 plausible distractors) for interactive player reconstruction!
2. **In-World Content, Rendering & 5th Notebook Tab**:
   - **Compact 3x1x3 (or 5x1x5) Micro Ring Collider**:
     - `collider_controller` (Block + BE + `Capabilities.EnergyStorage.BLOCK` + Menu + client `ColliderScreen`)
     - `beam_pipe` (ring duct blocks connecting the closed beam loop)
     - `detector_chamber` (central/opposite interaction point block; client-only `ColliderRingRenderer` animates counter-rotating luminous beam pulses and brief collision flash inside the ring when firing!)
     - `standard_model_display` (placeable decorative/interactive block for bases & classrooms; right-clicking opens the Standard Model view directly!)
   - Client-only `ColliderScreen`: LHC-style circular cross-section detector display showing concentric Tracker / ECAL / HCAL / Muon layers + Missing `E_T` arrow + invariant mass readout, `sqrt(s)` energy tier selector, "Collide / 对撞" button (consumes FE scaled by energy tier), and 3 interactive "Identify / 指认粒子" buttons that unlock the particle in `PlayerDiscoveryData.standardModel()` upon correct reconstruction!
   - **5th Tab in `LabNotebookScreen` (`Standard Model / 标准模型`)**:
     - Iconic **4×4 + 1 Standard Model periodic wall** (6 Quarks, 6 Leptons, 4 Gauge Bosons, 1 Higgs) with clear color coding by family, discovered count (`X / 17`), and clickable bilingual PDG detail cards (mass, charge, spin, forces, detector signature, discovery year).
     - Update `GuideProgress.setAll(player, grant)` so `unlock_all` / `reset` also grants/clears all 17 Standard Model particles cleanly.
   - Add Field Notes experiments:
     - `exp_16_detector_signatures`: Correctly reconstruct 4 distinct detector signatures (charged track, ECAL photon/electron, HCAL quark/gluon jet, and Missing `E_T` neutrino).
     - `exp_17_higgs_and_standard_model`: Operate at high energy (`>= 250 GeV`), reconstruct the **Higgs Boson (125.1 GeV)** (plus encyclopedia articles on Detectors, Color Confinement, Neutrinos & the Higgs Field, and Collider Blueprint).
   - Add `/nucleolab demo collider_lab`.
3. **Tests**:
   - JUnit: all 17 particles have valid PDG properties and unique IDs; energy-tier thresholds strictly prevent `higgs_boson` below `250 GeV` and `top` below `500 GeV`; neutrino events always produce `missingEtGeV > 0`; wrong vs right identification behaves deterministically; legacy Stage 1/2 `PlayerDiscoveryData` deserializes with empty `standardModel`.
   - GameTest: assemble collider ring, supply FE, run collisions across energy tiers, reconstruct all 4 signature families and the Higgs boson, verify `exp_16`/`exp_17` and `17`-particle unlock/reset persistence.
   - Pass all 5 gates, update `PROGRESS.md` & `docs/PHYSICS.md`, commit `feat(wp-13): implement micro ring collider and 17-particle Standard Model wall`.

---

### WP-14: Interactive Classroom Campus, TPS Benchmark, MIT License & `1.0.0` Release
1. **One-Click Teaching Campus (`/nucleolab classroom`)**:
   - Add `/nucleolab classroom` (permission level 2) to `LabCommands`:
     - Validates unobstructed clearing before placing any block (reporting exact blocking coordinates if occupied).
     - Builds a clean, navigable, well-lit, walkway-connected **NucleoLab Classroom Campus** integrating all 7 learning stations with glowing bilingual signs and a starter supply chest (`lab_notebook`, `geiger_counter`, `personal_dosimeter`, full lab suit, labeled samples, and fusion/collider supplies):
       1. Shielding & ALARA Lab
       2. Nuclide Analyzer & Decay Desk
       3. Warm 3x3 Cherenkov Pool Reactor + FE Loop
       4. Peaceful Nuclear Applications (Medical Generator, Gamma Irradiator, Pu/Sr RTGs)
       5. Particle Physics Bench (Chilled Cloud Chamber + Electromagnet, Rutherford Bench, Cyclotron)
       6. Fuel Cycle & Wet Spent-Fuel Cooling Tank
       7. Tokamak Fusion & Micro Ring Collider + Standard Model Display
2. **Performance Benchmark & Full Regression Suite**:
   - Add JUnit benchmark test (`SimulationPerformanceTest`) measuring warm-JVM runtime of `DoseCalculator` with 100 simultaneous radiation sources through 3D shielding + `ReactorSimulator` + `TokamakSimulator` ticks, asserting fast deterministic execution well within a single 50 ms server tick budget.
   - Add `Stage3EndToEndGameTests` verifying Tokamak + Collider + Classroom placement + full 17-experiment progression, AND verify upgrading a `0.2.0` save cleanly into `1.0.0` with zero data loss.
3. **MIT License & `1.0.0` Final Release Packaging**:
   - Create root `LICENSE` with standard **MIT License** text (`Copyright (c) 2026 NucleoLab Contributors`).
   - Update `src/main/resources/META-INF/neoforge.mods.toml`: set `license="MIT"` and update bilingual `description` to represent the full `1.0.0` mod.
   - Bump `mod_version=1.0.0` in `gradle.properties`.
   - Capture crisp live-client screenshots in `docs/images/`:
     - `tokamak.png` (5x3x5 Tokamak with glowing toroidal plasma ring and/or Lawson screen)
     - `collider.png` (Collider detector event display reconstructing a Higgs / neutrino event)
     - `standard-model.png` (17-particle Standard Model tab in Field Notes)
     - `classroom.png` (Overview of `/nucleolab classroom` teaching campus)
   - Update `README.md` (complete `1.0.0` bilingual guide covering all 17 experiments, `/nucleolab classroom`, MIT license, build instructions), `docs/PHYSICS.md` (complete Stage 3 citations for ITER/Bosch-Hale/PDG 2024), and `PROGRESS.md` (mark **All Stages COMPLETE · 1.0.0**).
   - Run full clean verification:
     - `python tools/generate_textures.py`
     - `./gradlew clean runData test runGameTestServer build`
     - Isolated JAR test loading ONLY `build/libs/nucleolab-1.0.0.jar` and passing 100% of all Stage 1 + Stage 2 + Stage 3 GameTests!
     - Standalone offline source archive rebuild check.
   - Commit `feat(wp-14): add classroom campus, performance benchmark, MIT license, and release 1.0.0`.

---

## Reporting Format
After each WP (and at final `1.0.0` release), report concisely in Chinese:
1. Completed WP ID & git commit hash
2. Exact verification results (`runData` file count, `JUnit` pass/fail, `GameTest` pass/fail, `build` status, and isolated `1.0.0` JAR test result)
3. Real in-game screenshots (`tokamak.png`, `collider.png`, `standard-model.png`, `classroom.png`), `0.2.0 -> 1.0.0` save migration result, and TPS benchmark numbers.

## Stage 2 work order · completed

You are continuing development of **NucleoLab / 核理视界** in the existing `0.1.0-mvp` repository (`.`). Stage 1 (`WP-00` through `WP-07`) is complete and verified. You are now authorized to execute **Stage 2 (`WP-08` through `WP-11`)** targeting **`0.2.0`**, while keeping Stage 3 (`WP-12` through `WP-14`) strictly deferred.

## 0. Continuity, Compatibility & Steering Updates
1. First update `AGENTS.md` and `docs/PLAN.md` so the active authorized scope is Stage 2 (`WP-08` through `WP-11`) and keep all hard architectural rules unchanged:
   - `com.nucleolab.physics.**` MUST remain 100% pure Java 21 (ZERO `net.minecraft.*`, `net.neoforged.*`, `com.mojang.*`, or `org.lwjgl.*` imports).
   - Client-only code (`Screen`, `BlockEntityRenderer`, HUD, particle visuals) MUST stay strictly under `com.nucleolab.client.**`.
   - All models, blockstates, recipes, loot tables, tags, advancements, and bilingual `en_us`/`zh_cn` translations MUST be generated via `./gradlew runData`.
   - All textures MUST be 16x16 PNGs generated deterministically by `tools/generate_textures.py` (Python standard library only, zero third-party deps) and committed.
   - `ArchitectureGuardTest` MUST stay strict and green; NEVER weaken assertions.
2. **Preserve Stage 1 Backward Compatibility**:
   - Keep all 24 Stage 1 nuclide IDs/chains, all 6 Stage 1 experiments (`exp_01`..`exp_06`), and all existing Stage 1 GameTests working without breaking beginner pool behavior.
   - Reuse existing registration & integration hooks: `NucleoLab` shared registers, `RadiationEmitter` + `RadiationField`, `NuclideRegistry` + `DecayEngine`, `GuideContent`/`GuideProgress`, `LabCommands`/`DemoStructures`.
3. **Workflow per WP**:
   - Execute `WP-08` → `WP-09` → `WP-10` → `WP-11` strictly in order, one clean git commit per WP (including updated `PROGRESS.md` and `docs/PHYSICS.md`).
   - Run all mandatory verification gates after every WP (with exit code 0):
     1. `python tools/generate_textures.py` (when textures change)
     2. `./gradlew runData`
     3. `./gradlew test`
     4. `./gradlew runGameTestServer`
     5. `./gradlew build`
   - As a minor demo polish during Stage 2, enable glowing text on `/nucleolab demo` oak signs so labels remain crisp and readable.

---

## Stage 2 Execution Plan (WP-08 to WP-11)

### WP-08: Peaceful Nuclear Applications Suite (`com.nucleolab.physics.apps` + `com.nucleolab.apps`)
1. **Expand `NuclideRegistry` cleanly (24 → 29 core chart entries)**:
   - Keep all 24 Stage 1 core entries unchanged; add 5 Stage 2 core nuclides (plus any needed daughters to close chains with strict Z/A conservation and IAEA/ENSDF citations in `docs/PHYSICS.md`):
     - `pu238` (α → `u234`, RTG spacecraft power)
     - `sr90` (β⁻ → `y90` → `zr90` stable, terrestrial RTG contrast)
     - `f18` (β⁺ → `o18` stable, PET medical imaging & positron source — lights up the red β⁺ legend on the Nuclide Chart!)
     - `na22` (β⁺ / EC → `ne22` stable, tabletop positron source for cloud chamber)
     - `i135` (β⁻ → `xe135`, iodine-pit precursor for WP-11)
   - Update Stage 1 chart count assertions cleanly to 29 and ensure all 29 have bilingual cards and reference samples.
2. **Pure-Java Physics (`com.nucleolab.physics.apps`)**:
   - `GeneratorElutionModel`: Wraps `DecayEngine` to model `mo99 -> tc99m` transient equilibrium growth and milking/elution (extracts available `tc99m` fraction while preserving remaining `mo99` parent column).
   - `IrradiatorModel`: Models `co60` absorbed dose accumulation (teaching kGy) for food sterilization and seed mutagenesis, plus door-closed heavy lead shielding vs door-open automatic source retraction (interlock safety: zero beam when opened).
   - `RtgModel`: Computes decay thermal power and thermoelectric electrical output (teaching ~6–7% efficiency) and external radiation contrast (`pu238` α-dominant with very low external γ vs `sr90` β⁻ + bremsstrahlung γ).
3. **In-World Content**:
   - `medical_isotope_generator` (Block + BE implementing `RadiationEmitter` + Menu + client Screen): load `mo99` sample, watch `tc99m` grow in, elute `tc99m_tracer` item. Using `tc99m_tracer` on living entities/villagers performs a harmless nuclear-medicine diagnostic scan (brief Glowing + chat status readout + clears Poison/Weakness/Wither or accelerates zombie villager curing).
   - `gamma_irradiator` (Block + BE implementing `RadiationEmitter` + Menu + client Screen): load `co60` source + food/seeds. Sterilized food gains a `DataComponent` (`irradiated_food`) with bonus saturation and explicit bilingual tooltip teaching *"Gamma irradiation sterilizes with photons and leaves ZERO radioactivity in food"* (verified by Geiger counter reading background). Irradiated wheat/carrot/potato/beetroot seeds become `selected_seeds` (or boosted-yield mutagenized seeds) teaching radiation breeding.
   - `rtg_generator` (Block + BE implementing `RadiationEmitter` + `Capabilities.EnergyStorage.BLOCK`): accepts `pu238` or `sr90` core cartridge; generates continuous low-power maintenance-free FE/t (`~12 FE/t` for `pu238`, `~8 FE/t` for `sr90`) slowly tapering with game decay.
   - Extend Field Notes & Advancements with 3 experiments (`exp_07_medical_elution`, `exp_08_gamma_irradiator`, `exp_09_rtg_comparison`) and corresponding bilingual encyclopedia articles (organise Experiments tab cleanly by Stage 1 / Stage 2 pages so layout never crowds).
   - Add `/nucleolab demo nuclear_apps`.
4. **Tests**:
   - JUnit: transient equilibrium peak & parent preservation after elution, irradiator door-open zero-leak interlock, RTG `pu238` vs `sr90` external γ contrast & monotonic power decay, 29-nuclide Z/A conservation.
   - GameTest: elute `tc99m_tracer` from `mo99` generator; irradiate food and assert it carries `irradiated_food` and emits zero radiation; verify `pu238` RTG outputs FE into adjacent energy buffer with lower external γ than `sr90` RTG.
   - Pass all gates, update `PROGRESS.md` & `docs/PHYSICS.md`, commit `feat(wp-08): implement medical generator, gamma irradiator, and RTG`.

---

### WP-09: Dry-Ice Cloud Chamber, Cosmic Rays & Magnetic Lorentz Deflection (`com.nucleolab.physics.particle` + `com.nucleolab.particle`)
1. **Pure-Java Track & Lorentz Physics (`com.nucleolab.physics.particle`)**:
   - `ParticleSpecies { ALPHA, ELECTRON, POSITRON, COSMIC_MUON, PROTON }` with charge `q` (in `e`), rest mass `massMeV`, representative kinetic energy, track visual width, and multiple-scattering jitter.
   - `TrackPoint(double x, double z)` and `ParticleTrack(ParticleSpecies species, List<TrackPoint> points, double signedCurvature, double kineticEnergyMeV, double magneticFieldTesla)`.
   - `CloudChamberTrackSolver`:
     - Computes relativistic momentum `p = sqrt(Ek^2 + 2 * Ek * m)` (MeV/c) and signed Larmor curvature `kappa = 0.3 * q * B / p` (mapped to clear teaching-scale trajectories inside normalized `[-1, 1]` chamber bounds).
     - Enforces physically unmistakable signatures:
       - `ALPHA` (`+2e`, heavy): thick, short, straight track (minimal bending even with B on).
       - `ELECTRON` (`-1e`, light): thin, lightly scattered track, strong curvature in one sense under `+B`.
       - `POSITRON` (`+1e`, light): thin track curving in the **EXACT OPPOSITE** sense under the same `+B` (recreating Carl Anderson's 1932 positron discovery!).
       - `COSMIC_MUON` (`±1e`, high energy): long, straight track traversing the full chamber width even with no nearby source.
2. **In-World Content & Visual Centerpiece**:
   - `cloud_chamber` (Block + BE + Menu + client `CloudChamberScreen` + client-only `CloudChamberRenderer`):
     - Requires cooling block directly underneath (`ICE`, `PACKED_ICE`, `BLUE_ICE`, or `SNOW_BLOCK`) to enter active supersaturated-vapor state.
     - Sources of tracks: internal source slot (`u238`/`ra226` -> α, `sr90`/`cs137` -> β⁻, `na22`/`f18` -> β⁺), nearby loaded `RadiationEmitter`s within 6 blocks, PLUS natural sky-exposed cosmic-ray muons (attenuated underground).
     - Syncs lightweight track batches via `CustomPacketPayload` (`SyncCloudChamberPayload`) to nearby clients.
     - `CloudChamberRenderer` renders fading luminous white/pale-cyan vapor tracks inside the dark-velvet glass top window directly in the 3D world!
     - `CloudChamberScreen` shows a crisp magnified live top-down chamber display, current `B` field (Tesla & polarity arrow), particle species counters, and live bilingual educational callouts explaining why α/β⁻/β⁺/μ look and curve differently.
   - `electromagnet_coil` (Block + BE): place horizontally adjacent to `cloud_chamber`; applies vertical magnetic field (`±0.5 T` per powered coil, capped cleanly) when redstone-powered (or FE-powered); right-click flips polarity (`+B` ↔ `-B`) with clear visual indicator.
   - Extend `PlayerDiscoveryData` cleanly (backward-compatible Codec with default empty set!) with `discoveredParticles` (or track particle observations in discovery data) and add Field Notes experiments:
     - `exp_10_cloud_chamber_tracks`: Observe α, β⁻, and cosmic μ tracks in an active chilled cloud chamber.
     - `exp_11_positron_deflection`: With an active electromagnet, observe β⁺ (`na22` or `f18`) curving opposite to β⁻ — discovering the Positron!
   - Add `/nucleolab demo cloud_chamber` (blue ice base, cloud chamber, redstone-powered electromagnet coil with lever, and supply barrel with `u238`, `sr90`, `na22` samples).
3. **Tests**:
   - JUnit: exact opposite signed curvature for `ELECTRON` vs `POSITRON` at equal `(Ek, B)`, curvature flips sign when `B -> -B`, `|curvature(ALPHA)| << |curvature(ELECTRON)|` at same `B`, `B = 0` gives zero curvature, pure Java check.
   - GameTest: chilled cloud chamber activates over blue ice and stays inactive over stone; detects cosmic muons under open sky; powered electromagnet imparts non-zero `B` and flipping polarity reverses curvature sign on `na22` vs `sr90`; triggers `exp_10` and `exp_11`.
   - Pass all gates, update `PROGRESS.md` & `docs/PHYSICS.md`, commit `feat(wp-09): implement dry-ice cloud chamber, cosmic rays, and Lorentz deflection`.

---

### WP-10: Teaching Cyclotron & Rutherford Gold-Foil Scattering Bench (`com.nucleolab.physics.particle` + `com.nucleolab.particle`)
1. **Pure-Java Accelerator & Scattering Physics (`com.nucleolab.physics.particle`)**:
   - `CyclotronModel`:
     - Resonance frequency `f_c = |q| * B / (2 * pi * m)` in MHz for `PROTON`, `DEUTERON`, `ALPHA` ions (documenting non-relativistic teaching scope in `docs/PHYSICS.md`).
     - Lorentzian resonance factor `eta = 1 / (1 + ((f_rf - f_c) / delta_f)^2)` yielding beam kinetic energy `E_out = E_max(q, B, R) * eta`.
     - Reaction table with threshold energies producing real `NuclideSampleItem` outputs:
       - `O-18(p, n)F-18` (medical PET positron source `f18`)
       - `Ne-22(p, n)Na-22` (cloud chamber positron source `na22`)
       - `Mo-100(p, 2n)Tc-99m` or `Mo-98(d, p)Mo-99` (replenishes `mo99` for Medical Generator!)
       - `Co-59(d, p)Co-60` (produces `co60` for Gamma Irradiator!)
   - `RutherfordScatteringModel`:
     - Exact differential angular weight `w(theta) proportional to (Z_target / E_k)^2 / sin^4(theta / 2)` over discrete angular bins `[10°..170°]`.
     - Deterministic seeded Monte Carlo sampler comparing `GOLD (Z=79)` vs `IRON (Z=26)` vs `ALUMINUM/COPPER` vs `NONE` (pure forward beam): produces overwhelming forward hits plus rare dramatic `> 90°` backscatters proving the dense, compact positively-charged nucleus.
2. **In-World Content**:
   - `cyclotron` (Block + BE + `Capabilities.EnergyStorage.BLOCK` + Menu + client `CyclotronScreen`): accepts target feedstock + FE; player selects beam ion and adjusts `B` (T) and `f_RF` (MHz) with a visual resonance meter and animated dual-D spiral trajectory; when tuned above threshold energy, synthesizes the target radioactive sample!
   - `rutherford_bench` (Block + BE + Menu + client `RutherfordScreen`): accepts an α source + foil target (Gold ingot / Copper ingot / Iron ingot / empty), fires α pulses onto a circular polar-angle scintillation ring display + log-scale angle histogram, highlighting large-angle (`> 90°`) backscatter counts and explaining Rutherford's 1911 discovery!
   - Add Field Notes experiments:
     - `exp_12_rutherford_nucleus`: Run Gold-foil scattering and record both forward peak and a `> 90°` backscatter event.
     - `exp_13_cyclotron_resonance`: Tune the cyclotron to resonance and synthesize a radioactive sample (e.g. `f18` or `mo99`).
   - Add `/nucleolab demo particle_lab` (powered cyclotron + energy buffer + Rutherford bench + supply barrel).
3. **Tests**:
   - JUnit: cyclotron resonance peaks strictly at `f_rf == f_c` and yields zero synthesis below threshold; Rutherford distribution strictly increases backscatter fraction with `Z^2` (`Gold > Iron > None`) and follows `1 / sin^4(theta/2)` monotonic falloff across angle bins.
   - GameTest: powered cyclotron tuned to resonance synthesizes `f18`/`mo99` sample and fails when severely detuned or unpowered; Rutherford bench with gold foil records `> 90°` backscatter and completes `exp_12`/`exp_13`.
   - Pass all gates, update `PROGRESS.md` & `docs/PHYSICS.md`, commit `feat(wp-10): implement teaching cyclotron and Rutherford scattering bench`.

---

### WP-11: Nuclear Fuel Cycle, Xe-135 Xenon Poisoning, Spent Fuel Cooling & Vitrification — `0.2.0` Release
1. **Pure-Java Fuel Cycle & Xenon Physics (`com.nucleolab.physics.reactor`)**:
   - `CentrifugeCascadeModel`: Models uranium enrichment from natural `0.72% U-235` to `4.5%` LEU fuel + `0.25%` depleted `U-238` tails with strict total-mass and `U-235` isotope conservation.
   - `XenonPoisonModel`: Coupled `I-135` / `Xe-135` ODE (`dI/dt = gamma_I * flux - lambda_I * I`, `dX/dt = gamma_X * flux + lambda_I * I - lambda_X * X - sigma_X * flux * X`) computing negative reactivity worth `deltaK_Xe <= 0`. Must demonstrate the authentic **Iodine Pit / 碘坑**: after steady operation followed by sudden power drop/SCRAM, `Xe-135` rises to a temporary peak above equilibrium before decaying away!
   - `DecayHeatModel`: Models spent-fuel decay heat dropping over time while submerged in a cooling pool (`HOT` → `COOLING` → `COOLED`).
2. **In-World Integration (Strict Stage 1 Compatibility)**:
   - Add an **opt-in Xenon Teaching Mode toggle** (default `false` so all Stage 1 pools & tests behave identically!) to `PoolReactorControllerBlockEntity` & `PoolReactorScreen`. When enabled, `XenonPoisonModel` feeds `deltaK_Xe` into `ReactorSimulator` and the console displays live `I-135` / `Xe-135` & xenon reactivity worth so players can witness the iodine pit after a power drop/SCRAM and wait for xenon burnout/decay!
   - `gas_centrifuge` (Block + BE + `Capabilities.EnergyStorage.BLOCK` + Menu + Screen): converts uraninite/natural uranium feedstock into `enriched_uranium_pellet` (craftable into `leu_fuel_assembly`) + `depleted_uranium_ingot` (usable for heavy shielding / `u238` sample).
   - `spent_fuel_assembly` (Item/Block with `DataComponent` tracking remaining decay heat) + `spent_fuel_rack` (Block + BE implementing `RadiationEmitter`): when submerged in water, safely cools hot spent fuel down to `COOLED` state (teaching decay heat & spent fuel pools); emits elevated γ while hot, strongly attenuated by water.
   - `vitrification_kiln` (Block + BE + `Capabilities.EnergyStorage.BLOCK`) + `vitrified_waste_block`: fuses cooled spent fuel + glass/borax into borosilicate `vitrified_waste_block` (low external dose, teaching deep geological disposal).
   - Add Field Notes experiment `exp_14_xenon_and_fuel_cycle` (observe xenon peak after power reduction OR complete enrichment → wet cooling → vitrification) + bilingual encyclopedia articles for all Stage 2 topics + updated Blueprints tab.
   - Add `/nucleolab demo fuel_cycle` and `Stage2EndToEndGameTests` covering WP-08..WP-11 end-to-end.
3. **Stage 2 Release (`0.2.0`)**:
   - Bump `mod_version=0.2.0` in `gradle.properties`.
   - Update `README.md`, `docs/PHYSICS.md`, and `PROGRESS.md`, capture clean in-game screenshots of the **Cloud Chamber tracks (`cloud-chamber.png`)**, **Cyclotron / Rutherford UI**, and **Peaceful Nuclear Apps** in `docs/images/`.
   - Run full clean verification: `./gradlew clean runData test runGameTestServer build` plus isolated JAR verification (all Stage 1 + Stage 2 GameTests passing from `build/libs/nucleolab-0.2.0.jar`).
   - Commit `feat(wp-11): implement fuel cycle, Xe-135 poisoning, vitrification, and release 0.2.0`.

---

## Reporting Format
After each WP (and at final `0.2.0` completion), report concisely in Chinese:
1. Completed WP ID & git commit hash
2. Exact command results (`runData` file count, `JUnit` pass/fail, `GameTest` pass/fail, `build` status)
3. Real in-game screenshots / visual observations and any open items for human inspection before Stage 3.

---

## Historical Stage 1 work order

The original authorization below ended at WP-07. Its architecture and compatibility requirements continue to apply.

You are executing a complete Minecraft mod engineering plan for **NucleoLab / 核理视界**, an edutainment mod teaching nuclear technology, nuclear engineering, and particle physics with intuitive visualization and scientific rigor.

## 0. Workspace Safety & Bootstrap First
- Check the current working directory first.
  - If it is empty, initialize the project here.
  - If it already contains an unrelated repository/files, create a clean directory named `nucleolab/` (and run `git init` inside it) so you NEVER modify unrelated files.
- Before writing any Java code, create and commit three persistent steering files inside the project root:
  1. `AGENTS.md` (containing all Section 1–3 rules below so future sessions stay consistent)
  2. `docs/PLAN.md` (containing the full WP-00..WP-14 plan below)
  3. `PROGRESS.md` (status ledger tracking each WP, verification logs, and open issues)
- Execute **Stage 1 MVP (`WP-00` through `WP-07`) sequentially, one Work Package at a time**, making one clean git commit per completed WP and updating `PROGRESS.md` after every WP.
- Do NOT implement Stage 2/3 features prematurely during Stage 1, and NEVER skip verification gates or weaken test assertions to make a build pass. If blocked after reasonable debugging attempts, document the exact error in `PROGRESS.md` and stop cleanly.

---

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

## 3. Stage 1 MVP Execution Plan (WP-00 to WP-07)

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

---

## 4. Future Roadmap Context (DO NOT implement yet; keep architecture extensible)
- **Stage 2 (`WP-08`~`WP-11`)**: Peaceful nuclear tech (`Mo-99/Tc-99m` medical generator, `Co-60` gamma food/seed irradiator teaching "irradiated food is not radioactive", `Pu-238/Sr-90` RTG); Dry-ice Cloud Chamber rendering real-time α/β/cosmic-μ tracks + electromagnet Lorentz deflection; Small Cyclotron & Rutherford gold-foil scattering bench; Fuel cycle, `Xe-135` xenon poisoning lesson, spent-fuel pool & vitrification.
- **Stage 3 (`WP-12`~`WP-14`)**: Tokamak magnetic confinement fusion (Lawson triple product `n*T*tau_E`); Ring Collider & 17-particle Standard Model collection wall; `/nucleolab classroom` instant interactive physics lab preset.

---

## 5. Reporting Format
After each WP finishes, summarize concisely in Chinese:
1. Completed WP ID & git commit hash
2. Exact command outputs (pass/fail counts for `runData`, `test`, `runGameTestServer`, `build`)
3. Any notable engineering decisions or items needing human visual inspection in `./gradlew runClient`.

## Future package index

These entries map Section 4 in order. They are planning notes only.

| WP | Future scope |
| --- | --- |
| WP-08 | Medical generator, gamma irradiator and RTG |
| WP-09 | Cloud chamber, particle tracks and electromagnetic deflection |
| WP-10 | Cyclotron and Rutherford scattering bench |
| WP-11 | Fuel cycle, xenon poisoning, spent fuel and vitrification |
| WP-12 | Tokamak confinement and Lawson triple product |
| WP-13 | Ring collider and Standard Model collection wall |
| WP-14 | Classroom preset |
