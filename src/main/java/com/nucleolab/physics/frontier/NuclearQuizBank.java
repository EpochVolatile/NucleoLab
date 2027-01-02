package com.nucleolab.physics.frontier;

import java.util.List;
import java.util.Locale;

/**
 * Pure-Java Interactive Nuclear & Particle Physics Quiz Bank (bilingual questions across five tracks).
 * All question & choice strings are resolved via datagen translation keys (quiz.nucleolab.qNN.*) for 100% en_us/zh_cn parity!
 */
public final class NuclearQuizBank {
    private NuclearQuizBank() {}

    public enum Track {
        RADIATION_DECAY("radiation"),
        REACTORS_SAFETY("reactors"),
        FUSION_PLASMA("fusion"),
        DETECTORS_METROLOGY("detectors"),
        ACCELERATORS_FRONTIER("frontier");

        public final String id;
        Track(String id) { this.id = id; }
    }

    public record Question(int id, Track track, int correctIndex) {
        public String promptKey() { return String.format(Locale.ROOT, "quiz.nucleolab.q%02d.prompt", id); }
        public String choiceKey(int idx) { return String.format(Locale.ROOT, "quiz.nucleolab.q%02d.c%d", id, idx); }
        public String explainKey() { return String.format(Locale.ROOT, "quiz.nucleolab.q%02d.explain", id); }
    }

    public static final List<Question> QUESTIONS = List.of(
            // Track 1: Radiation & Decay (1..6)
            new Question(1, Track.RADIATION_DECAY, 0),  // Alpha stopped by paper/wood
            new Question(2, Track.RADIATION_DECAY, 2),  // Alpha decay changes Z-2, A-4
            new Question(3, Track.RADIATION_DECAY, 1),  // Tc-99m IT keeps Z & A unchanged
            new Question(4, Track.RADIATION_DECAY, 3),  // ALARA three principles: Time, Distance, Shielding
            new Question(5, Track.RADIATION_DECAY, 1),  // Inverse-square law: 2x distance -> 1/4 intensity
            new Question(6, Track.RADIATION_DECAY, 2),  // Co-60 emits 1173 & 1332 keV cascade gammas
            // Track 2: Reactors & Safety (7..12)
            new Question(7, Track.REACTORS_SAFETY, 1),  // PWR prevents boiling with 15.5 MPa pressurizer
            new Question(8, Track.REACTORS_SAFETY, 0),  // BWR direct steam carries 7.1 s N-16 gamma
            new Question(9, Track.REACTORS_SAFETY, 2),  // Heavy water D2O allows natural uranium criticality
            new Question(10, Track.REACTORS_SAFETY, 3), // PAR catalytic recombiner burns H2 with ZERO AC power
            new Question(11, Track.REACTORS_SAFETY, 0), // PUREX uses 30% TBP to recover U/Pu into MOX
            new Question(12, Track.REACTORS_SAFETY, 2), // KI tablet saturates thyroid against radioactive I-131
            // Track 3: Fusion & Plasma (13..18)
            new Question(13, Track.FUSION_PLASMA, 1),   // Stellarator W7-X runs Ip=0 disruption-free
            new Question(14, Track.FUSION_PLASMA, 3),   // Laser ICF Q_target > 1 vs Q_wall ~ 0.01 glass efficiency
            new Question(15, Track.FUSION_PLASMA, 0),   // Z-Pinch magnetic pressure scales as I^2/r^2
            new Question(16, Track.FUSION_PLASMA, 2),   // CRAFT (KuaFu) is a non-burning engineering platform
            new Question(17, Track.FUSION_PLASMA, 1),   // D-He3 produces far fewer 14 MeV neutrons than D-T
            new Question(18, Track.FUSION_PLASMA, 0),   // Magnetic mirror axial loss cone sin^2(theta) = 1/Rm
            // Track 4: Detectors & Metrology (19..24)
            new Question(19, Track.DETECTORS_METROLOGY, 2), // G-M tube destroys energy info -> no gamma spectrum
            new Question(20, Track.DETECTORS_METROLOGY, 0), // HPGe requires 77 K LN2 due to 0.67 eV Ge bandgap
            new Question(21, Track.DETECTORS_METROLOGY, 3), // Guard ring shunts surface leakage to fA in ion chambers
            new Question(22, Track.DETECTORS_METROLOGY, 1), // 4pi beta-gamma N0 = N_b * N_g / N_c cancels efficiency
            new Question(23, Track.DETECTORS_METROLOGY, 2), // Hp(10) must be calibrated on 30x30x15 cm Water Slab Phantom
            new Question(24, Track.DETECTORS_METROLOGY, 0), // CVD Diamond (5.47 eV) survives 450 K & intense beam
            // Track 5: Accelerators, Megascience & Space (25..30)
            new Question(25, Track.ACCELERATORS_FRONTIER, 1), // Proton Bragg Peak has ~0% exit dose behind tumor
            new Question(26, Track.ACCELERATORS_FRONTIER, 0), // CSNS spallation source has k_eff = 0 (no chain reaction)
            new Question(27, Track.ACCELERATORS_FRONTIER, 3), // Thermal Neutrons see water inside thick steel (X-rays blind)
            new Question(28, Track.ACCELERATORS_FRONTIER, 2), // NERVA LH2 Isp ~ sqrt(T/M) reaches ~900 s (low M=2!)
            new Question(29, Track.ACCELERATORS_FRONTIER, 1), // Kilopower space radiator rejects heat via T^4 radiation (no air!)
            new Question(30, Track.ACCELERATORS_FRONTIER, 0), // ADS subcritical core (k<1) shuts off instantly when beam trips
            // 11.0.0 Expansion: Medicine, Cross-Sections, Safeguards & Emergency Operations (31..45)
            new Question(31, Track.DETECTORS_METROLOGY, 1),   // PET electronic coincidence >150x higher sensitivity than SPECT lead collimator
            new Question(32, Track.DETECTORS_METROLOGY, 2),   // TOF PET LYSO 220 ps localizes annihilation along LOR via Δx = c·Δt/2 (~3.3 cm)
            new Question(33, Track.DETECTORS_METROLOGY, 0),   // CT Hounsfield μ-map corrects deep-tissue 511 keV gamma attenuation in PET/CT
            new Question(34, Track.REACTORS_SAFETY, 3),       // U-238 6.67 eV Doppler broadening increases capture at high T -> instant negative feedback
            new Question(35, Track.REACTORS_SAFETY, 1),       // Xe-135 thermal cross-section (~2.65e6 b) drops >10^5x in fast reactors
            new Question(36, Track.REACTORS_SAFETY, 0),       // C-12 graphite is an ideal moderator due to tiny 0.0035 b capture vs elastic scatter
            new Question(37, Track.RADIATION_DECAY, 2),       // Ac-225 Targeted Alpha Therapy emits 4 short-range alphas (<100 μm) killing tumor cells
            new Question(38, Track.RADIATION_DECAY, 3),       // Be-10 (1.39 Myr) is cosmogenic from cosmic rays hitting atmospheric O/N for ice-core dating
            new Question(39, Track.RADIATION_DECAY, 1),       // Kr-85 (10.76 yr) noble gas release signals spent-fuel PUREX chopping for IAEA safeguards
            new Question(40, Track.REACTORS_SAFETY, 0),       // Large-break LOCA EOP: verify SCRAM + actuate High-Pressure Safety Injection & spray
            new Question(41, Track.REACTORS_SAFETY, 2),       // Steam Generator Tube Rupture EOP: isolate faulted SG & cooldown intact loop
            new Question(42, Track.ACCELERATORS_FRONTIER, 1), // Synchrotron Q=4.50 half-integer resonance -> fire BLM kicker to Beam Dump!
            new Question(43, Track.DETECTORS_METROLOGY, 3),   // HPGe Dewar vacuum breach -> immediately ramp HV bias to 0 V before warming!
            new Question(44, Track.REACTORS_SAFETY, 0),       // ADS subcritical multiplication M = 1 / (1 - k_eff) -> at k=0.97, M ≈ 33.3
            new Question(45, Track.RADIATION_DECAY, 2),       // Lead-Borated Exosuit pairs high-Z Pb (γ) + hydrogen/boron-10 (thermalized n capture)
            // 12.0.0 Nobel Physics Expansion (46..50)
            new Question(46, Track.ACCELERATORS_FRONTIER, 1), // Bubble chamber superheated LH2 spirals inward via Bethe-Bloch + opposite curvature e+e-
            new Question(47, Track.ACCELERATORS_FRONTIER, 3), // Gargamelle 1973 discovered Weak Neutral Current (Z0 exchange without charged lepton!)
            new Question(48, Track.DETECTORS_METROLOGY, 0),   // Super-K distinguishes sharp μ-rings from fuzzy showering e-rings at 41.4° Cherenkov cone
            new Question(49, Track.DETECTORS_METROLOGY, 2),   // SNO heavy water D2O Neutral Current sees 100% solar neutrino flux (CC sees only ~34% ν_e!)
            new Question(50, Track.RADIATION_DECAY, 1),       // Mössbauer solid lattice eliminates Fe-57 recoil so Pound-Rebka measures Δf/f = gH/c²!
            // 13.0.0 Quantum & Precision Nuclear Physics Expansion (51..60)
            new Question(51, Track.REACTORS_SAFETY, 0),       // Fe-56 / Ni-62 sits at the peak of the binding energy per nucleon curve (~8.79 MeV/A)
            new Question(52, Track.FUSION_PLASMA, 2),         // Fusing Fe-56 + Fe-56 is endothermic (Q < 0), triggering massive-star core collapse!
            new Question(53, Track.RADIATION_DECAY, 3),       // Nuclear magic numbers (2, 8, 20, 28, 50, 82, 126) correspond to closed nucleon shells
            new Question(54, Track.DETECTORS_METROLOGY, 1),   // Penning Trap measures cyclotron frequency f_c = qB/(2πm) to weigh nuclear mass defect Δm = B/c²
            new Question(55, Track.ACCELERATORS_FRONTIER, 0), // Li-11 is a 2-neutron halo nucleus whose matter radius (~3.1 fm) rivals heavy Lead-208!
            new Question(56, Track.ACCELERATORS_FRONTIER, 2), // BASE Penning trap compares proton & antiproton q/m to test fundamental CPT symmetry
            new Question(57, Track.RADIATION_DECAY, 1),       // Chien-Shiung Wu cooled Co-60 to ~10 mK so magnetic spin polarization survived thermal noise
            new Question(58, Track.RADIATION_DECAY, 3),       // In Wu's Co-60 experiment, β- electrons emit preferentially OPPOSITE nuclear spin -> Parity Violated!
            new Question(59, Track.RADIATION_DECAY, 0),       // Electromagnetic Co-60 gamma rays stayed symmetric in Wu's cryostat (EM conserves parity!)
            new Question(60, Track.RADIATION_DECAY, 2),       // Taking timely stable KI + decontamination reduces thyroid I-131 uptake & ALARA internal dose
            // 14.0.0 Applied Nuclear Industry, Radon Safety & Deep-Space RTG Expansion (61..70)
            new Question(61, Track.RADIATION_DECAY, 1),       // Co-60 1.17/1.33 MeV gammas induce ZERO radioactivity (far below ~8 MeV photonuclear threshold!)
            new Question(62, Track.RADIATION_DECAY, 0),       // ISO 11137 medical syringe sterilization typically requires ~25 kGy (SAL 10^-6)
            new Question(63, Track.RADIATION_DECAY, 3),       // Concrete labyrinth maze blocks direct line-of-sight gammas via multi-90-deg scattering
            new Question(64, Track.RADIATION_DECAY, 2),       // Indoor Radon-222 lung dose comes mainly from short-lived solid α-progeny (Po-218, Po-214)
            new Question(65, Track.RADIATION_DECAY, 0),       // WHO indoor radon reference level is 100 Bq/m³ (US EPA action level 148 Bq/m³)
            new Question(66, Track.RADIATION_DECAY, 1),       // Sub-slab depressurization fan draws soil radon out below the basement floor (>80% cut!)
            new Question(67, Track.ACCELERATORS_FRONTIER, 3), // Pu-238 (87.7 yr, pure α) powers Voyager & Mars rovers with minimal shielding!
            new Question(68, Track.ACCELERATORS_FRONTIER, 0), // Sr-90 beta decay creates intense bremsstrahlung X-rays requiring heavy shielding (lighthouses)
            new Question(69, Track.ACCELERATORS_FRONTIER, 2), // Free-piston Stirling converters reach ~26% efficiency vs ~6.3% Seebeck thermocouples (4x less Pu-238!)
            new Question(70, Track.DETECTORS_METROLOGY, 1),   // Ir-192 (73.8 d, 316.5 keV γ) is the standard portable source for pipeline/weld gamma radiography!
            // 15.0.0 Centennial Capstone: Muography, Tritium Distillation & Grand Nuclear Synthesis (71..80)
            new Question(71, Track.ACCELERATORS_FRONTIER, 0), // Cosmic-ray muography uses penetrating ~4 GeV atmospheric muons to image hidden chambers inside pyramids/volcanoes
            new Question(72, Track.DETECTORS_METROLOGY, 2),   // A 3-plane scintillator hodoscope coincidence eliminates random background & measures muon entry angle
            new Question(73, Track.ACCELERATORS_FRONTIER, 3), // ScanPyramids (2017) discovered a 30-meter Big Void inside Khufu's Great Pyramid via excess muon transmission!
            new Question(74, Track.FUSION_PLASMA, 1),         // D-T fusion blankets breed tritium via the exothermic 6Li(n,α)T capture reaction (940 b thermal!)
            new Question(75, Track.FUSION_PLASMA, 0),         // Self-sustaining fusion requires Tritium Breeding Ratio TBR >= 1.05 to cover decay & processing losses
            new Question(76, Track.FUSION_PLASMA, 2),         // A Palladium-Silver (Pd-Ag) diffuser selectively permeates hydrogen isotopes while blocking He-4 fusion ash
            new Question(77, Track.FUSION_PLASMA, 3),         // Cryogenic fractional distillation at ~24 K separates H2 (20.3 K), D2 (23.7 K), and T2 (25.0 K) by boiling point!
            new Question(78, Track.FUSION_PLASMA, 1),         // Doubly-magic He-4 (Z=2, N=2) carries 3.5 MeV alpha heating in D-T plasma before exiting via the tungsten divertor
            new Question(79, Track.RADIATION_DECAY, 0),       // Storing tritium inside solid ZrCo metal-hydride getter beds prevents high-pressure gas leaks
            new Question(80, Track.REACTORS_SAFETY, 2),       // Defense-in-Depth combines inherent physics feedback (Doppler), passive safety (PAR/PRHR), and verified 1:1 metrology!
            // 16.0.0 Nuclear History, Natural Reactors & Deep-Time Cosmogenic AMS (81..90)
            new Question(81, Track.REACTORS_SAFETY, 1),       // 1.7 billion years ago natural U-235 enrichment was ~3.1% because U-235 decays 6x faster than U-238!
            new Question(82, Track.REACTORS_SAFETY, 3),       // Oklo self-regulated via negative void feedback: groundwater boiled off, stopping moderation for ~2.5 hr until refill!
            new Question(83, Track.DETECTORS_METROLOGY, 0),   // Missing Nd-142 (shielded by Ce-142 in fission) and depleted U-235 proved Oklo was a natural fission reactor!
            new Question(84, Track.REACTORS_SAFETY, 2),       // Oklo's sandstone/clay matrix immobilized fission products and plutonium within <10 meters for 1.7 billion years!
            new Question(85, Track.REACTORS_SAFETY, 1),       // Chicago Pile-1 (Dec 2, 1942) required Szilard/Fermi ultra-pure AGOT graphite free of neutron-absorbing boron!
            new Question(86, Track.REACTORS_SAFETY, 0),       // Delayed neutrons (~0.65% beta_eff) gave CP-1 a calm ~60-second doubling period rather than a runaway prompt transient!
            new Question(87, Track.REACTORS_SAFETY, 3),       // SCRAM originated at CP-1 as "Safety Control Rod Axe Man" — cutting a rope to gravity-drop a cadmium safety rod!
            new Question(88, Track.ACCELERATORS_FRONTIER, 2), // AMS kills 14N interference automatically at the Cs+ sputter source because the negative ion 14N- is UNSTABLE!
            new Question(89, Track.ACCELERATORS_FRONTIER, 1), // Stripping to q>=+3 in a 5 MV tandem gas stripper Coulomb-explodes all molecular isobars (13CH, 12CH2)!
            new Question(90, Track.RADIATION_DECAY, 0),       // Al-26 (0.72 Ma) melted early Solar System asteroids while Pu-244 (80.8 Ma) traces nearby r-process kilonova mergers!
            // 17.0.0 Precision Quantum Frontier: Cold-Neutron Optics, UCN Lifetime Puzzle & Muon g-2 (91..100 -> EXACT 100 QUIZ QUESTIONS!)
            new Question(91, Track.DETECTORS_METROLOGY, 2),   // Thermal (300 K) neutrons have ~1.8 A de Broglie wavelength while 20 K cold neutrons stretch to ~6.9 A for biomolecules!
            new Question(92, Track.DETECTORS_METROLOGY, 0),   // Neutrons scatter off nuclei (seeing light Hydrogen & Lithium cleanly!) and carry spin-1/2 to probe magnetic vortices!
            new Question(93, Track.ACCELERATORS_FRONTIER, 3), // An m=4 Ni-58/Ti supermirror neutron guide widens total external reflection angle 4x, boosting beam flux ~16x!
            new Question(94, Track.REACTORS_SAFETY, 1),       // Boron-10 (sigma_a = 3835 b!) is the premier thermal neutron absorber for control rods, BNCT therapy, and BF3 counters!
            new Question(95, Track.RADIATION_DECAY, 2),       // Ultracold Neutrons (<300 neV, v < 7.5 m/s) move slower than a jogger and bounce off walls or levitate in magnetic bowls!
            new Question(96, Track.RADIATION_DECAY, 0),       // The Neutron Lifetime Puzzle: UCN magnetic bottles measure ~877.7 s while cold-beam proton traps measure ~887.7 s (~10 s gap)!
            new Question(97, Track.DETECTORS_METROLOGY, 3),   // Halbach permanent-magnet bowls levitate polarized UCNs via mu_n * B (~60 neV/T), eliminating material-wall absorption losses!
            new Question(98, Track.ACCELERATORS_FRONTIER, 1), // At the Magic Momentum p = 3.094 GeV/c (gamma = 29.3), electric focusing quadrupoles cause ZERO muon spin precession shift!
            new Question(99, Track.ACCELERATORS_FRONTIER, 0), // Relativistic time dilation stretches the 2.197 us muon lifetime by gamma = 29.3 to 64.4 us in the g-2 storage ring!
            new Question(100, Track.ACCELERATORS_FRONTIER, 2), // The Muon g-2 'Wiggle Plot' measures anomalous magnetic moment a_mu = (g-2)/2 to 0.20 ppm, probing virtual quantum loops!
            // 21.0.0 Stages 20-23 Expansion (101..120 -> EXACT 120 BILINGUAL QUIZ QUESTIONS!)
            new Question(101, Track.ACCELERATORS_FRONTIER, 1), // CERN ALPHA-g (2023) proved neutral antihydrogen falls DOWNWARD (+0.78 g), ruling out repulsive antigravity!
            new Question(102, Track.ACCELERATORS_FRONTIER, 0), // 243 nm 1S-2S laser spectroscopy confirms antihydrogen matches Hydrogen to 2e-12 (CPT symmetry)!
            new Question(103, Track.RADIATION_DECAY, 2),       // GW170817 neutron-star merger kilonova forged ~10 Earth masses of Gold & Platinum via r-process neutron capture!
            new Question(104, Track.RADIATION_DECAY, 3),       // SN 1987A's 77.2-day exponential light-curve tail is powered by radioactive Cobalt-56 decay!
            new Question(105, Track.FUSION_PLASMA, 1),         // Our 16 MK Sun runs 99% on the pp-chain (proportional to T^4), while massive 24 MK stars roar on CNO (proportional to T^17)!
            new Question(106, Track.ACCELERATORS_FRONTIER, 0), // 18 MeV hospital H- cyclotrons use thin carbon stripper foils (H- -> H+ + 2e-) for 99.5% low-activation extraction!
            new Question(107, Track.REACTORS_SAFETY, 2),       // Molten-salt FLiBe must use 99.99% enriched Li-7 because natural Li's 7.5% Li-6 poisons neutrons and floods tritium!
            new Question(108, Track.REACTORS_SAFETY, 1),       // Continuous Helium-bubble sparging strips gaseous Xe-135 in ~40 s, completely eliminating the 9-hour PWR Iodine Pit!
            new Question(109, Track.REACTORS_SAFETY, 3),       // Holding FLiBe redox ratio UF4/UF3 near ~45 with Beryllium metal prevents Tellurium intergranular cracking of Hastelloy-N!
            new Question(110, Track.FUSION_PLASMA, 0),         // Nitrogen/Neon impurity puffing triggers radiative detachment, cutting 20 MW/m^2 divertor heat load below 4 MW/m^2!
            new Question(111, Track.FUSION_PLASMA, 2),         // Resonant Magnetic Perturbation (RMP) coils suppress violent Type-I ELM bursts protecting 3,422 C W-184 monoblocks!
            new Question(112, Track.DETECTORS_METROLOGY, 1),   // A sharp 2,039 keV 0vbb peak in enriched Ge-76 would prove neutrinos are Majorana fermions (their own antiparticles)!
            new Question(113, Track.DETECTORS_METROLOGY, 3),   // LEGEND-1000 / CDEX-1T combine 2400 m rock + Liquid Argon veto + single-site PSD to push 0vbb background below 10^-4!
            new Question(114, Track.ACCELERATORS_FRONTIER, 0), // 1 MWe Nuclear Electric Xenon Ion thrusters (I_sp ~ 5,600 s) slash propellant via Tsiolkovsky's equation for Jupiter missions!
            new Question(115, Track.REACTORS_SAFETY, 2),       // By Stefan-Boltzmann P = eps*sigma*A*T^4, raising space radiator temperature from 450 K to 900 K shrinks area by 16x!
            new Question(116, Track.FUSION_PLASMA, 1),         // ITER Shattered-Pellet Injection (SPI) drives density past the Rosenbluth threshold (n_e/n_crit > 1.2) to stop runaway electrons!
            new Question(117, Track.DETECTORS_METROLOGY, 0),   // Clinical 3.0 T MRI uses non-ionizing 1H proton Larmor precession (42.58 MHz/T -> 127.7 MHz) with ZERO ionizing radiation!
            new Question(118, Track.DETECTORS_METROLOGY, 3),   // MRI's 5-Gauss (0.5 mT) exclusion line prevents ferromagnetic steel objects from becoming lethal projectiles!
            new Question(119, Track.RADIATION_DECAY, 2),       // High-LET Carbon-12 / alpha tracks (RBE > 3, low OER ~ 1.2) inflict clustered DNA double-strand breaks defeating hypoxic tumors!
            new Question(120, Track.DETECTORS_METROLOGY, 1),   // Thorium-229's unique 8.355 eV (148.38 nm) VUV nuclear isomer transition enables solid-state nuclear clocks at 10^-19 stability!
            // 22.1.0 Stage 24 Nuclear Civilization & Extreme Frontier Capstone (+10 Questions -> EXACT 130 Bilingual Quiz Bank!)
            new Question(121, Track.REACTORS_SAFETY, 0),       // Natural water holds 0.015% Deuterium; Girdler-Sulfide 32 C cold (alpha=2.33) & 130 C hot (alpha=1.80) H2S towers enrich D2O!
            new Question(122, Track.REACTORS_SAFETY, 2),       // 99.75% Heavy Water (D2O) achieves a ~5,670 moderating ratio vs ~71 for light water, enabling natural 0.72% U-235 CANDU reactors!
            new Question(123, Track.REACTORS_SAFETY, 1),       // Girdler-Sulfide D2O plants enforce strict closed-loop containment because H2S gas is highly toxic!
            new Question(124, Track.FUSION_PLASMA, 3),         // D + He-3 -> He-4 + p releases ~95.8% energy in charged particles, enabling ~68% direct inductive/electrostatic power recovery!
            new Question(125, Track.FUSION_PLASMA, 0),         // p + B-11 -> 3 He-4 cuts neutrons below 0.1%, yet Z_eff=2.6 amplifies Bremsstrahlung (Z_eff^2 * sqrt(Te)) requiring Ti >> Te decoupling!
            new Question(126, Track.FUSION_PLASMA, 2),         // High-beta (~0.85) Field-Reversed Configurations (FRC) confine compact colliding plasmoids for advanced aneutronic fuels!
            new Question(127, Track.REACTORS_SAFETY, 1),       // Keeping clean tertiary pressure P_clean > P_steam across a 3-loop barrier guarantees 0.00 Bq/L drinking water & city heating!
            new Question(128, Track.REACTORS_SAFETY, 3),       // Nuclear desalination (12-effect MED) + city district heating ("Warm Nuclear #1") raises total thermal efficiency from 33% to >82%!
            new Question(129, Track.DETECTORS_METROLOGY, 0),   // The WHO drinking-water guideline for Tritium (H-3) is 10,000 Bq/L — thousands of times above natural cosmic-ray rainwater (~1 Bq/L)!
            new Question(130, Track.RADIATION_DECAY, 2)        // Tritium (H-3, 12.32 a) beta-minus decays into stable Helium-3 (He-3), the gold-standard thermal neutron detector gas and clean fusion fuel!
    );

    public record QuizGrade(boolean correct, int nextStreak, int xpAwarded, boolean examPassed) {}

    public static Question byIndex(int index) {
        return QUESTIONS.get(Math.floorMod(index, QUESTIONS.size()));
    }

    public static QuizGrade grade(int questionIndex, int chosenOption, int currentStreak, int totalCorrect) {
        var q = byIndex(questionIndex);
        boolean ok = chosenOption == q.correctIndex();
        int nextStreak = ok ? currentStreak + 1 : 0;
        int nextTotal = ok ? totalCorrect + 1 : totalCorrect;
        int xp = ok ? (15 + Math.min(35, nextStreak * 5)) : 0;
        return new QuizGrade(ok, nextStreak, xp, nextTotal >= 3);
    }
}
