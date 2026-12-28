package com.nucleolab.data;

import java.util.function.BiConsumer;

/**
 * Complete Bilingual (en_us / zh_cn) Strings for NucleoLab 21.0.0 — Quantum & Bio-Nuclear Frontiers:
 *  - 23 Stages, 150 Visible Achievements, 124 Guided Experiments, 78 Core Nuclides (h1, c12, th229),
 *    39 True 1:1 Monuments (19-Page Notebook Blueprint Atlas), 30-Mode Trophy, 120-Question Bilingual Exam Bank!
 *  - 1:1 11x9x11 Clinical 3.0 T Superconducting MRI / NMR Scanner Suite (Non-Ionizing 1H Larmor Precession!)
 *  - 1:1 11x9x11 Heavy-Ion Radiobiology & DNA LET/RBE/OER Microbeam Chamber
 *  - 1:1 11x9x11 Thorium-229 (8.3557 eV, 148.38 nm) VUV Solid-State Nuclear Optical Clock
 *  - Survival 5-Gauss Superconducting Stray-Field Magnetometer Wand
 */
final class QuantumBioTranslations {
    private final boolean chinese;
    private final BiConsumer<String, String> add;

    QuantumBioTranslations(boolean chinese, BiConsumer<String, String> add) {
        this.chinese = chinese;
        this.add = add;
    }

    private void pair(String key, String en, String zh) {
        add.accept(key, chinese ? zh : en);
    }

    void addAll() {
        // Items & Blocks
        pair("item.nucleolab.gauss_magnetometer_wand", "5-Gauss Superconducting Stray-Field Magnetometer", "5-高斯超导杂散磁场巡检仪");
        pair("item.nucleolab.th229_caf2_crystal", "²²⁹Th-Doped CaF₂ VUV Nuclear Clock Crystal", "掺 ²²⁹Th 氟化钙 (CaF₂) 核钟真空紫外晶体");
        pair("block.nucleolab.superconducting_mri_bore", "1:1 3.0 T Superconducting MRI / NMR Magnet Bore", "1:1 3.0 特斯拉超导核磁共振 MRI 磁体孔径");
        pair("block.nucleolab.microbeam_cell_chamber", "1:1 Heavy-Ion Radiobiology Microbeam Cell Chamber", "1:1 重离子放射生物学微束细胞培养舱");
        pair("block.nucleolab.th229_vuv_cavity_wall", "1:1 Thorium-229 148.38 nm VUV Optical Clock Cavity", "1:1 钍-229 148.38 nm 真空紫外核钟谐振腔壁");
        pair("block.nucleolab.mri_nmr_console", "3.0 T Superconducting MRI / NMR Scanner Console", "3.0 T 超导核磁共振 (MRI/NMR) 成像控制台");
        pair("block.nucleolab.radiobiology_lab_console", "Heavy-Ion Radiobiology LET / RBE / OER Console", "放射生物学 LET / RBE / 氧增效比微束实验台");
        pair("block.nucleolab.nuclear_clock_console", "Thorium-229 (8.355 eV) VUV Nuclear Clock Console", "钍-229（8.355 eV）真空紫外固体核钟控制台");

        // Trophy Pedestal New Modes 27, 28, 29 (30 total!)
        pair("frontier.nucleolab.trophy.mode_27", "Hologram #28: 3.0 T Superconducting MRI & ¹H Larmor Spin", "全息纪念碑 #28：3.0 T 超导 MRI 与 ¹H 质子拉莫尔进动");
        pair("frontier.nucleolab.trophy.mode_28", "Hologram #29: Heavy-Ion Radiobiology DNA Double Helix", "全息纪念碑 #29：重离子放射生物学 DNA 双链与布拉格径迹");
        pair("frontier.nucleolab.trophy.mode_29", "Hologram #30: Thorium-229 148.38 nm VUV Nuclear Clock", "全息纪念碑 #30：钍-229 148.38 nm 真空紫外固体核钟");

        // BlueprintView Page 19 (37..39!)
        pair("guide.nucleolab.plan.mono7", "37-42", "大型装置7");
        pair("ui2.nucleolab.mono.mri_3t_suite_1to1", "3.0 T Superconducting MRI Suite", "3.0 T 超导核磁共振 MRI 室");
        pair("ui2.nucleolab.mono.radiobiology_lab_1to1", "Heavy-Ion Radiobiology Lab", "重离子放射生物学微束室");
        pair("ui2.nucleolab.mono.th229_nuclear_clock_1to1", "²²⁹Th VUV Nuclear Optical Clock", "²²⁹Th 真空紫外固体核钟");

        // Survival 5-Gauss Magnetometer Wand
        pair("q21.nucleolab.mag.tip", "Right-Click to measure 1/r³ dipole stray magnetic field (Gauss) around superconducting MRI, tokamak & collider magnets (5-Gauss projectile safety line)!", "右键按 1/r³ 偶极场实时测量 MRI、托卡马克与对撞机超导磁体周围杂散磁场，预警 5-高斯铁磁抛射禁区！");
        pair("q21.nucleolab.mag.warn_5g", "5-GAUSS EXCLUSION ZONE! Stray Field = %s G (>= 5.0 G) — Remove All Ferromagnetic Steel!", "进入 5-高斯强磁禁区！实测杂散场 %s 高斯（≥ 5.0 G）—— 严禁携带任何铁磁性金属！");
        pair("q21.nucleolab.mag.safe", "Magnetometer Clear: Stray Field = %s G (< 5.0 G Safety Boundary · Geomagnetic ~0.5 G)", "磁场安全区：实测杂散场 %s 高斯（< 5.0 G 安全界线 · 地磁本底 ~0.5 G）");

        // 1. 3.0 T Superconducting MRI / NMR Scanner Console
        pair("q21.nucleolab.mri.btn_seq", "T1 / T2 / PD", "T1 / T2 / PD序列");
        pair("q21.nucleolab.mri.btn_field", "1.5 / 3 / 7 T", "场强 1.5/3/7T");
        pair("q21.nucleolab.mri.btn_lhe", "4.2 K LHe Bath", "4.2K液氦超导");
        pair("q21.nucleolab.mri.btn_cage", "RF Faraday Cage", "射频法拉第笼");
        pair("q21.nucleolab.mri.btn_ferro", "5-Gauss Check", "5高斯去铁磁");
        pair("q21.nucleolab.mri.btn_run", "Acquire MRI", "采集零辐射MRI");
        pair("q21.nucleolab.mri.seq.t1_weighted", "Sequence: T1-Weighted (TR 500 / TE 15 ms)", "序列：T1 加权（白质亮 · 脑脊液暗）");
        pair("q21.nucleolab.mri.seq.t2_weighted", "Sequence: T2-Weighted (TR 3500 / TE 100 ms)", "序列：T2 加权（脑脊液与水肿高亮！）");
        pair("q21.nucleolab.mri.seq.proton_density", "Sequence: Proton Density (¹H Density Map)", "序列：质子密度加权（¹H 含量图）");
        pair("q21.nucleolab.mri.larmor", "B₀ = %s T · ¹H f₀ = %s MHz (0.00 µSv!)", "B₀ = %s T · ¹H 拉莫尔 %s MHz (0辐射!)");
        pair("q21.nucleolab.mri.contrast", "White Matter %s%% · CSF Fluid %s%%", "脑白质信号 %s%% · 脑脊液信号 %s%%");
        pair("q21.nucleolab.mri.plot", "¹H Spin-Echo FID Signal Envelope (0–200 ms)", "¹H 质子自旋回波 FID 信号包络 (0–200 ms)");
        pair("q21.nucleolab.mri.hint", "MRI = Nuclear Magnetic Resonance of ¹H protons (f₀ = 42.58 MHz/T) — ZERO ionizing radiation! Needs 4.2 K LHe, RF Faraday cage & strict 5-Gauss ferromagnetic screening!", "核磁共振 MRI 探测 ¹H 质子拉莫尔进动（42.58 MHz/T），完全零电离辐射！须保持 4.2 K 液氦超导、法拉第射频屏蔽与严格 5-高斯无铁磁安检！");
        pair("q21.nucleolab.status.ferromagnetic_missile_hazard", "ABORT: FERROMAGNETIC METAL INSIDE 5-GAUSS ZONE! Clear Room Immediately!", "紧急中止：5-高斯区内检测到铁磁金属抛射风险！请立即清空铁磁物品！");
        pair("q21.nucleolab.status.magnet_quenched_no_lhe", "NbTi Superconducting Magnet QUENCHED! Restore 4.2 K Liquid Helium!", "铌钛超导磁体失超！请恢复 4.2 K 液氦冷却浴！");
        pair("q21.nucleolab.status.rf_cage_interference", "External Radio Noise Buries µV FID Signal! Close Copper RF Faraday Cage!", "外部无线电干扰淹没微伏回波！请关闭铜网法拉第屏蔽室！");
        pair("q21.nucleolab.status.mri_t2_fluid_contrast_ok", "T2-WEIGHTED MRI DIAGNOSTIC: BRIGHT CSF/EDEMA CONTRAST · 0.00 µSv DOSE!", "T2 加权 MRI 合格：脑脊液与水肿清晰高亮 · 零电离辐射！");
        pair("q21.nucleolab.status.mri_zero_dose_diagnostic", "MRI SCAN DIAGNOSTIC: 127.7 MHz ¹H LARMOR LOCK · 0.00 µSv IONIZING DOSE!", "超导 MRI 扫描合格：¹H 质子共振清晰成像 · 0.00 µSv 零电离辐射！");

        // 2. Heavy-Ion Radiobiology LET / RBE / OER Console
        pair("q21.nucleolab.bio.btn_beam", "γ/p/¹²C/α Beam", "γ/质子/¹²C/α束");
        pair("q21.nucleolab.bio.btn_hyp", "Hypoxic Tumor", "乏氧肿瘤核心");
        pair("q21.nucleolab.bio.btn_frac", "5×2 Gy Split", "5×2Gy 分次放疗");
        pair("q21.nucleolab.bio.btn_rep", "24 h Repair", "24小时DNA修复");
        pair("q21.nucleolab.bio.btn_run", "Run Cell Assay", "执行细胞存活测定");
        pair("q21.nucleolab.bio.beam.gamma_xray", "Beam: 6 MV γ/X-Ray (Low LET 0.3 keV/µm)", "束流：6 MV γ/X 射线（低传能线密度）");
        pair("q21.nucleolab.bio.beam.proton_bragg", "Beam: Proton Bragg Peak (LET 12 keV/µm)", "束流：质子布拉格峰（中等 LET）");
        pair("q21.nucleolab.bio.beam.carbon12_ion", "Beam: ¹²C Carbon-Ion Bragg (LET 85 keV/µm)", "束流：¹²C 碳离子布拉格峰（高 LET 集群断链）");
        pair("q21.nucleolab.bio.beam.alpha_225ac", "Beam: ²²⁵Ac Alpha Track (LET 140 keV/µm)", "束流：²²⁵Ac α 粒子径迹（超高 LET）");
        pair("q21.nucleolab.bio.let_rbe", "LET %s · RBE %s · OER %s", "LET %s · RBE %s · 氧增效比 %s");
        pair("q21.nucleolab.bio.surv", "Tumor log₁₀(S) = %s · Healthy %s%%", "肿瘤存活 10^%s · 正常组织存活 %s%%");
        pair("q21.nucleolab.bio.plot", "Linear-Quadratic S(D) = exp(−αD − βD²) Curve", "线性二次细胞存活曲线 S(D) = exp(−αD − βD²)");
        pair("q21.nucleolab.bio.hint", "Low-LET X-rays suffer OER ≈ 2.9 resistance inside hypoxic tumor cores! High-LET ¹²C carbon ions (RBE 3.1, OER 1.35) inflict clustered DNA DSBs while 2 Gy fractionation spares normal cells!", "低 LET X 射线在乏氧肿瘤内杀伤锐减近 3 倍！高 LET ¹²C 碳离子以集群 DNA 双链断裂直击乏氧核心，2 Gy 分次配合 24 小时修复则保护正常组织！");
        pair("q21.nucleolab.status.hypoxic_tumor_radioresistant", "Hypoxic Tumor Survived Low-LET Beam (OER ~2.9)! Switch to ¹²C / α High-LET!", "乏氧肿瘤抵抗低 LET 照射（OER ~2.9）！请改用高 LET ¹²C 碳离子或 α 束！");
        pair("q21.nucleolab.status.normal_tissue_toxicity", "Acute Dose Damaged Normal Tissue! Enable 2 Gy Fractionation + 24 h Repair!", "单次大剂量损伤正常组织！请启用 2 Gy 分次照射与 24 小时 DNA 修复！");
        pair("q21.nucleolab.status.high_let_hypoxia_conquered", "HIGH-LET TRIUMPH: HYPOXIC TUMOR STERILIZED & NORMAL TISSUE SPARED!", "高 LET 放射生物胜利：乏氧肿瘤彻底杀灭且正常组织高度保全！");
        pair("q21.nucleolab.status.fractionated_window_optimal", "THERAPEUTIC WINDOW OPTIMAL: TUMOR KILLED & HEALTHY CELLS REPAIRED!", "分次治疗窗达标：肿瘤有效清除且健康细胞顺利完成亚致死修复！");

        // 3. Thorium-229 VUV Solid-State Nuclear Optical Clock Console
        pair("q21.nucleolab.clk.btn_ref", "Cs / Sr / ²²⁹Th", "铯/锶/²²⁹Th核钟");
        pair("q21.nucleolab.clk.btn_comb", "148.38 nm Comb", "148.38nm光梳");
        pair("q21.nucleolab.clk.btn_uhv", "UHV Vacuum", "超高真空腔");
        pair("q21.nucleolab.clk.btn_caf2", "CaF₂ Host", "CaF₂透明晶体");
        pair("q21.nucleolab.clk.btn_cryo", "150 K Cryo", "150K低温锁频");
        pair("q21.nucleolab.clk.btn_run", "Lock Nuclear", "锁定核钟跃迁");
        pair("q21.nucleolab.clk.ref.cesium_microwave", "Ref: ¹³³Cs Microwave Fountain (10⁻¹⁵·⁸)", "基准：¹³³Cs 铯原子微波喷泉钟 (10⁻¹⁵·⁸)");
        pair("q21.nucleolab.clk.ref.strontium_optical", "Ref: ⁸⁷Sr Optical Lattice Clock (10⁻¹⁸·²)", "基准：⁸⁷Sr 锶原子光晶格钟 (10⁻¹⁸·²)");
        pair("q21.nucleolab.clk.ref.thorium229_nuclear", "Ref: ²²⁹Th Solid-State Nuclear Clock (10⁻¹⁹·⁶!)", "基准：²²⁹Th 固体核光钟 (10⁻¹⁹·⁶！)");
        pair("q21.nucleolab.clk.ev_nm", "E = %s eV · λ = %s nm (VUV)", "跃迁 %s eV · 波长 %s nm (真空紫外)");
        pair("q21.nucleolab.clk.stab", "Stability 10^-%s · Δh_grav = %s mm", "稳定度 10^-%s · 引力红移分辨 %s mm");
        pair("q21.nucleolab.clk.plot", "²²⁹Th CaF₂ Nuclear Quadrupole Quintet (148.38 nm)", "²²⁹Th 氟化钙核电四极五重峰光谱 (148.38 nm)");
        pair("q21.nucleolab.clk.hint", "Unique among 3,300+ nuclides, ²²⁹Th has an 8.3557 eV (148.38 nm) laser-accessible nuclear isomer! Locked in UHV CaF₂ at 150 K, it resolves sub-millimeter Einstein gravitational redshift!", "全核素表独一无二的 8.3557 eV（148.38 nm）激光可激发核同质异能态！在超高真空 150 K 氟化钙晶格锁频后可分辨亚毫米级引力红移！");
        pair("q21.nucleolab.status.atomic_clock_baseline", "Atomic Clock Baseline Active — Switch to ²²⁹Th for 10⁻¹⁹ Nuclear Precision!", "当前为原子钟参照 — 请切换至 ²²⁹Th 解锁 10⁻¹⁹ 级核光钟！");
        pair("q21.nucleolab.status.air_absorbs_148nm_vuv", "Air O₂ Absorbs 148.38 nm VUV in 1 mm! Pump Out UHV Chamber!", "空气氧气在 1 毫米内完全吸收 148.38 nm 真空紫外光！请抽超高真空！");
        pair("q21.nucleolab.status.opaque_host_need_caf2", "Normal Glass Opaque Below 160 nm! Load Wide-Bandgap CaF₂ Crystal!", "普通玻璃在 160 nm 以下完全不透明！请换装宽禁带 CaF₂ 晶体！");
        pair("q21.nucleolab.status.enable_148nm_vuv_comb", "No Excitation Laser! Enable 148.38 nm VUV Frequency Comb!", "缺少激发光！请开启 148.38 nm 真空紫外光学频率梳！");
        pair("q21.nucleolab.status.phonon_broadening_cool_150k", "Thermal Phonons Broaden Nuclear Line! Enable 150 K Cryo Lock!", "晶格声子热展宽降低精度！请启用 150 K 低温锁频！");
        pair("q21.nucleolab.status.th229_nuclear_clock_locked", "²²⁹Th NUCLEAR CLOCK LOCKED: 10⁻¹⁹·⁶ STABILITY & SUB-MM GRAVITY!", "²²⁹Th 固体核钟锁定：10⁻¹⁹·⁶ 稳定度并分辨亚毫米级广义相对论红移！");

        // 10 New Visible Vanilla Achievements (140 -> EXACT 150 Achievements!)
        ach("mri_zero_ionizing_larmor", "Zero-Dose Nuclear Physics: 3.0 T ¹H MRI", "Acquire a diagnostic 127.7 MHz ¹H Larmor MRI scan with 0.00 µSv ionizing radiation (unlocking H-1)!", "零辐射核物理：3.0 T 超导 MRI", "在 1:1 超导 MRI 室以 127.7 MHz ¹H 拉莫尔共振完成 0.00 µSv 零电离辐射诊断扫描（解锁 H-1）！");
        ach("mri_t2_fluid_contrast", "Spin-Echo Master: T1 vs T2 Contrast", "Switch a live 3.0 T MRI scanner to T2-weighted spin-echo contrast lighting up CSF fluid!", "自旋回波大师：T1 与 T2 软组织对比", "在 3.0 T 超导 MRI 切换 T2 加权自旋回波序列，清晰点亮脑脊液与水肿对比！");
        ach("radiobiology_lq_fractionation", "Linear-Quadratic Master: 2 Gy Fractionation", "Pass a radiobiology cell-survival assay balancing tumor sterilization against 24 h normal-tissue repair (unlocks C-12)!", "线性二次模型大师：2 Gy 分次放疗", "在 1:1 放射生物学微束室完成肿瘤清除与 24 小时正常组织修复平衡测定（解锁 C-12）！");
        ach("high_let_hypoxia_conqueror", "Conquering Hypoxia: High-LET ¹²C / α Tracks", "Defeat a radioresistant hypoxic tumor core using high-LET ¹²C carbon ions or α particles (OER ~1.2–1.35)!", "击溃乏氧肿瘤：高 LET ¹²C / α 径迹", "使用高 LET 碳-12 重离子或 α 粒子集群双链断裂突破乏氧肿瘤抗拒！");
        ach("th229_vuv_nuclear_clock", "2024–2026 Breakthrough: ²²⁹Th Nuclear Clock", "Lock the unique 8.3557 eV (148.38 nm) VUV nuclear isomer transition inside UHV CaF₂ (unlocks Th-229)!", "2024–2026 前沿突破：²²⁹Th 固体核光钟", "在超高真空 CaF₂ 晶体中用 148.38 nm 光梳锁定独一无二的 8.3557 eV ²²⁹Th 核钟跃迁（解锁 Th-229）！");
        ach("sub_millimeter_gravity_clock", "Sub-Millimeter Einstein Gravity Ruler", "Achieve 10⁻¹⁹·⁶ nuclear clock stability in a 1:1 Th-229 cavity resolving <1 mm gravitational redshift!", "亚毫米级爱因斯坦引力标尺", "在完整 1:1 ²²⁹Th 核钟腔体实现 10⁻¹⁹·⁶ 稳定度，分辨不足 1 毫米的引力红移！");
        ach("five_gauss_magnet_sentinel", "5-Gauss Superconducting Safety Sentinel", "Measure dipole stray magnetic fields with the 5-Gauss Superconducting Magnetometer Wand!", "5-高斯超导磁场安全哨兵", "使用《5-高斯超导杂散磁场巡检仪》实测超导磁体周边 1/r³ 杂散磁场与安全界线！");
        ach("nuclide_cartographer_78", "Supreme Sovereign of All 78 Core Nuclides!", "Discover ALL 78 core nuclides from fundamental Proton H-1 and Carbon-12 to Th-229 & Cf-252!", "78 核心核素全景终极主宰！", "集齐从质子 ¹H、质量基准 ¹²C 到核钟 ²²⁹Th 与 ²⁵²Cf 的全部 78 种核心核素！");
        ach("monumental_39_architect", "Architect of 39 Monuments", "Use the Scale Inspector to verify 39 different complete monument designs.", "39 座大型装置建筑师", "用比例巡检仪验收 39 种不同的完整大型装置。");
        ach("quantum_bio_150_laureate", "NucleoLab 21.0 Grand 150-Achievement / 124-Experiment Crown!", "Complete ALL 124 guided experiments across 23 stages AND all 78 core nuclides — 150/150 Achievement Legend!", "核理视界 21.0：150 成就 × 124 实验无上传奇！", "通关全部 23 期 124 项引导实验与 78 种核心核素，圆满达成 150/150 成就大满贯传奇！");

        // 3 New Core Nuclides (75 -> EXACT 78!) + Stage 23 Label
        pair("guide.nucleolab.nuclide.h1", "Hydrogen-1 (Proton) · Stable (99.985%) · Fundamental 1-Proton Nucleus Powering Solar Fusion & Zero-Dose Clinical MRI (42.58 MHz/T)", "氢-1（质子）· 稳定核 · 最基础单质子原子核，同时驱动太阳聚变与零电离辐射临床超导 MRI（42.58 MHz/T）");
        pair("guide.nucleolab.nuclide.c12", "Carbon-12 · Stable (12.000000 u Standard) · Hoyle-State Life Anchor & High-LET Hadron-Therapy Heavy Ion", "碳-12 · 稳定核（12.000000 u 原子质量基准）· 霍伊尔态生命之源与高 LET 重离子抗癌治疗主力束流");
        pair("guide.nucleolab.nuclide.th229", "Thorium-229 · 7,880 a · Unique 8.3557 eV (148.38 nm) VUV Nuclear Isomer Enabling 10⁻¹⁹ Solid-State Nuclear Optical Clocks", "钍-229 · 7,880 年 · 全核素表独一无二的 8.3557 eV（148.38 nm）低能核同质异能态，开启 10⁻¹⁹ 固体核光钟纪元");
        pair("guide.nucleolab.stage23", "S23", "二十三期");

        // Stage 23 Experiments (exp_121..exp_124 -> 124 TOTAL across 23 STAGES!)
        exp("exp_121_nuclear_mri_larmor_zero_dose", "mri_21",
                "3.0 T Superconducting MRI & ¹H Larmor", "3.0 T 超导核磁共振 MRI（零电离辐射）",
                "Acquire both T1 and T2 diagnostic scans at 127.7 MHz with 0.00 µSv ionizing dose and strict 5-Gauss safety (unlocks H-1)!",
                "在 1:1 超导 MRI 室以 127.7 MHz 与 0.00 µSv 零辐射完成 T1 与 T2 双序列成像（解锁 H-1）！",
                "Visit /nucleolab quantum_bio_wing Left Wing: keep 4.2 K LHe + RF Faraday Cage + 5-Gauss Check ON, acquire T1, then switch to T2 and acquire!",
                "前往 /nucleolab quantum_bio_wing 左翼：保持 4.2 K 液氦 + 法拉第笼 + 5-高斯清场开启，先采 T1 再切 T2 采集！",
                "'Nuclear' in Nuclear Magnetic Resonance refers to ¹H proton spin precession — completely non-ionizing, 0.00 µSv!",
                "核磁共振里的“核”指 ¹H 氢质子核自旋拉莫尔进动，能量仅为射频波段，完全零电离辐射！",
                "Nuclear Magnetic Resonance (MRI): Non-Ionizing Nuclear Physics in Every Hospital", "核磁共振成像 (MRI)：走进千家万户的零辐射核物理",
                "Every clinical MRI scanner is a triumph of nuclear physics: a 3.0 T superconducting NbTi magnet aligns ¹H protons in body water so they precess at the exact Larmor frequency f₀ = γ·B₀ = 127.73 MHz. Radio pulses tip the spins and measure T1 (fat/white matter) vs T2 (fluid/edema) relaxation with ZERO ionizing radiation — though its 5-Gauss stray field demands strict ferromagnetic exclusion!",
                "临床 MRI 是核物理造福人类最广的零辐射技术：3.0 T 铌钛超导磁体使人体水分中 ¹H 质子以 127.73 MHz 精确进动，射频脉冲借 T1/T2 弛豫时间差异绘出精细软组织图像，完全无电离剂量，但 5-高斯禁区须严格防范铁磁物飞入！",
                "Use the 5-Gauss Magnetometer Wand from the center barrel to walk the 1/r³ stray-field boundary around the MRI bore!",
                "从中央补给桶取出《5-高斯超导杂散磁场巡检仪》，绕行 MRI 磁体亲测 1/r³ 杂散场与 5-高斯安全界线！");
        exp("exp_122_radiobiology_let_rbe_hypoxia", "radiobio_21",
                "Radiobiology: LET, RBE & Hypoxic Tumors", "放射生物学：LET、RBE 与乏氧肿瘤",
                "Compare low-LET X-rays vs high-LET ¹²C carbon ions on a hypoxic tumor core and verify 2 Gy fractionation repair (unlocks C-12)!",
                "在 1:1 微束室对比低 LET X 射线与高 LET ¹²C 碳离子对乏氧肿瘤的杀伤并验证 2 Gy 分次修复（解锁 C-12）！",
                "At /nucleolab quantum_bio_wing Center Wing: try 6 MV γ/X-Ray on Hypoxic Tumor (fails due to OER 2.9!), then switch to ¹²C Carbon-Ion + 5×2 Gy + 24 h Repair!",
                "前往 /nucleolab quantum_bio_wing 中区：先用 6 MV X 射线照乏氧肿瘤（因 OER 2.9 失败！），再换 ¹²C 碳离子 + 分次 + 24h 修复成功！",
                "High-LET carbon ions create dense clustered DNA double-strand breaks that bypass oxygen radioresistance while fractionation spares healthy cells!",
                "高 LET 碳离子产生密集集群 DNA 双链断裂，无需氧气助燃即可击溃乏氧肿瘤，分次照护健康细胞！",
                "Radiation Biology: The Linear-Quadratic Model, LET, RBE & Oxygen Effect", "放射生物学核心定律：线性二次模型、LET、RBE 与氧效应",
                "Cell survival follows S(D) = exp(−αD − βD²). Sparse low-LET X-rays (0.3 keV/µm) rely heavily on oxygen radicals (OER ≈ 2.9), so oxygen-starved tumor cores survive. Dense high-LET ¹²C Bragg peaks (85 keV/µm, RBE ≈ 3.1) directly shatter both DNA strands simultaneously (OER ≈ 1.35), while splitting treatment into 2 Gy daily fractions lets normal tissue repair sublethal single-strand breaks!",
                "细胞存活服从 S(D) = exp(−αD − βD²)。稀疏低 LET X 射线高度依赖氧自由基（OER ≈ 2.9），在乏氧肿瘤内效力骤降；而高 LET 碳-12 离子（85 keV/µm，RBE ≈ 3.1）直接引发难修复的集群 DNA 双链断裂，配合每日 2 Gy 分次令正常组织从容修复！",
                "Unlocking ¹H and ¹²C anchors the Periodic Table of nuclear astrophysics and hadron medicine!",
                "解锁 ¹H 与 ¹²C 为核医学与放射生物学补齐了最根本的质量与质子基石！");
        exp("exp_123_th229_nuclear_optical_clock", "th229_21",
                "²²⁹Th (8.355 eV) VUV Nuclear Clock", "²²⁹Th（8.355 eV）真空紫外固体核光钟",
                "Lock the 148.38 nm VUV frequency comb onto ²²⁹Th in UHV CaF₂ at 150 K to achieve 10⁻¹⁹·⁶ stability & sub-mm gravity sensitivity (unlocks Th-229)!",
                "在 1:1 核钟腔体内用 148.38 nm 真空紫外光梳锁定 150 K 超高真空 CaF₂ 中的 ²²⁹Th 达 10⁻¹⁹·⁶ 稳定度（解锁 Th-229）！",
                "At /nucleolab quantum_bio_wing Right Wing: select ²²⁹Th Nuclear Clock + 148.38 nm VUV Comb + UHV Vacuum + CaF₂ Host + 150 K Cryo, then click Lock Nuclear!",
                "前往 /nucleolab quantum_bio_wing 右翼：选定 ²²⁹Th 核钟 + 148.38 nm 光梳 + 超高真空 + CaF₂ 晶体 + 150 K 低温，点击锁定核钟跃迁！",
                "Nuclei sit 100,000× deeper inside the atom than electron shells — making the ²²⁹Th solid-state nuclear clock the ultimate precision frontier!",
                "原子核比电子壳层小十万倍、对杂散电磁场天然免疫，²²⁹Th 固体核光钟正开启 10⁻¹⁹ 级人类精密测量新纪元！",
                "The Thorium-229 Nuclear Optical Clock: 2024–2026's Greatest Precision Frontier", "钍-229 固体核光钟：2024–2026 核物理最耀眼前沿突破",
                "Nearly every nuclear transition sits at keV–MeV gamma energies far beyond laser reach. Thorium-229 is the lone exception in nature: its first excited nuclear isomer lies at just 8.3557 eV (148.3821 nm VUV)! In 2024, PTB/TU Wien/JILA directly laser-excited ²²⁹Th nuclei doped into transparent CaF₂ with a VUV frequency comb, paving the road to 10⁻¹⁹ clocks sensitive to 1 mm height shifts and dark-matter drifts in fundamental constants!",
                "绝大多数核跃迁高达 keV–MeV 远超激光能量，唯独 ²²⁹Th 拥有低至 8.3557 eV（148.3821 nm 真空紫外）的核同质异能态！2024 年科学家首次用真空紫外光梳在透明 CaF₂ 晶体中直接激发并精密测量 ²²⁹Th 核跃迁，迈向可探测 1 毫米引力红移与精细结构常数漂移的 10⁻¹⁹ 核钟时代！",
                "Try turning off UHV Vacuum to see why 148 nm VUV light requires vacuum — air oxygen absorbs it within a millimeter!",
                "试着关闭超高真空，直观理解为何 148.38 nm 被称为“真空紫外”——空气氧气会在 1 毫米内将其完全吸收！");
        exp("exp_124_quantum_bio_grand_laureate", "qbio_21_crown",
                "23-Stage · 150-Ach · 120-Quiz Legend!", "二十三期 · 150 成就 · 120 考题传奇！",
                "Complete 3.0 T MRI (121), Radiobiology LET/RBE (122), and ²²⁹Th Nuclear Clock (123) to crown ALL 23 Stages & 150 Achievements!",
                "通关 3.0 T 超导 MRI（121）、放射生物学（122）与 ²²⁹Th 核钟（123），登顶 23 期 124 实验、150 成就与 120 考题传奇！",
                "Complete Experiments 121–123 in /nucleolab quantum_bio_wing, test the 5-Gauss Magnetometer Wand, and inspect a 1:1 Monument!",
                "在 /nucleolab quantum_bio_wing 完成实验 121–123，体验 5-高斯磁场巡检仪并用 1:1 巡检仪验收巨型装置！",
                "23 STAGES · 124 EXPERIMENTS · 150 ACHIEVEMENTS · 120 QUIZ QUESTIONS · 78 CORE NUCLIDES · 39 TRUE 1:1 MONUMENTS · 30-MODE TROPHY!",
                "23 期全景长卷 · 124 项实验 · 150 枚成就 · 120 道双语考题 · 78 核心核素 · 39 座 1:1 巨型建筑 · 30 态纪念奖杯 —— 无上传奇！",
                "Nuclear Science for Humanity: From Zero-Dose MRI to 10⁻¹⁹ Nuclear Clocks", "造福人类的核科学：从零辐射 MRI 到 10⁻¹⁹ 核光钟",
                "This final wing closes the circle of public nuclear literacy: 'nuclear' spans far beyond power plants and radiation shielding — embracing non-ionizing proton MRI saving millions daily, precision radiobiology targeting hypoxic cancer, and ²²⁹Th nuclear clocks measuring spacetime itself!",
                "这一前沿翼楼圆满点题核科学科普初心：“核”不仅关乎安全清洁能源与辐射防护，更包含每日守护万千患者的零辐射核磁共振 MRI、精准攻克乏氧肿瘤的放射生物学，以及丈量时空本身的 ²²⁹Th 固体核光钟！",
                "Visit the Nuclear Physics Exam Terminal to challenge all 120 bilingual questions spanning Stages 1 through 23!",
                "快前往《核物理考场终端》，挑战覆盖第 1 至 23 期全部领域的整整 120 道双语真题吧！");

        // 20 New Bilingual Exam Questions (101..120 -> EXACT 120 BILINGUAL QUIZ QUESTIONS!)
        q(101, "What did CERN's ALPHA-g (2023) vertical drop experiment prove about neutral antihydrogen (H̄)?",
                "It floats upward with repulsive antigravity (−1 g)", "It falls DOWNWARD under Earth's gravity (+0.78 g)", "It experiences zero gravitational acceleration", "It instantly converts into dark matter",
                "ALPHA-g measured ~79% of released H̄ annihilating at the bottom of the trap (+0.75 ± 0.29 g), proving antimatter obeys Einstein gravity!",
                "CERN ALPHA-g（2023）垂直坠落实验对中性反氢 (H̄) 得出了什么结论？",
                "受排斥反重力向上飘浮（−1 g）", "受地球引力向下坠落（+0.78 g）", "完全不受万有引力影响", "瞬间转化为暗物质",
                "ALPHA-g 测得约 79% 反氢落向塔底（+0.75 ± 0.29 g），正式排除反重力！");
        q(102, "To what precision did 243 nm 1S–2S laser spectroscopy match Antihydrogen to ordinary Hydrogen?",
                "2 parts in 10⁻¹² (confirming CPT symmetry)", "Only within 10%", "Antihydrogen has no 1S–2S transition", "It differed by a factor of 2",
                "ALPHA's 243 nm laser measurement verified identical 1S–2S frequencies to 2×10⁻¹², one of the sharpest CPT symmetry tests ever performed!",
                "243 nm 1S–2S 激光光谱在何种精度下验证了反氢与普通氢完全一致？",
                "2×10⁻¹²（精密证实 CPT 对称）", "仅在 10% 误差内相近", "反氢不存在 1S–2S 跃迁", "二者频率相差两倍",
                "ALPHA 团队在 2×10⁻¹² 精度测得反氢与普通氢 1S–2S 谱线一致，有力验证 CPT 对称！");
        q(103, "Which cosmic event observed in GW170817 forged ~10 Earth masses of Gold & Platinum via r-process capture?",
                "A solar flare on the Sun", "A quiet red-dwarf planet transit", "A binary neutron-star merger kilonova", "A Type-II comet impact",
                "LIGO/Virgo gravitational waves + IR kilonova spectra proved colliding neutron stars synthesize Earth's heaviest r-process elements!",
                "GW170817 观测到的哪种宇宙事件借 r-过程锻造出约十倍地球质量的黄金与铂金？",
                "太阳耀斑爆发", "红矮星行星凌日", "双中子星并合千新星", "彗星撞击木星",
                "引力波与红外千新星联测证实双中子星并合是宇宙 r-过程重元素的核心熔炉！");
        q(104, "Which radioactive isotope with a 77.2-day half-life powered the iconic exponential glow of Supernova SN 1987A?",
                "Carbon-14", "Potassium-40", "Uranium-238", "Cobalt-56 (daughter of ⁵⁶Ni)",
                "SN 1987A's bolometric light curve decayed strictly with ⁵⁶Co's 77.24-day half-life, directly proving explosive nucleosynthesis!",
                "哪一种半衰期 77.2 天的放射性核素驱动了 SN 1987A 超新星著名的指数余晖？",
                "碳-14", "钾-40", "铀-238", "钴-56（镍-56 衰变子体）",
                "SN 1987A 百日余晖严格按 ⁵⁶Co 77.24 天半衰期衰减，直接证实超新星核合成！");
        q(105, "How does our 16 MK Sun compare to a hotter 24 MK massive star in Hydrogen fusion pathways?",
                "Our Sun runs 99% on CNO while massive stars use pp-chain", "Our Sun runs 99% on pp-chain (∝T⁴), while 24 MK stars run on CNO (∝T¹⁷)", "Both stars fuse only Uranium", "Neither produces neutrinos",
                "Borexino confirmed our Sun is ~99% pp-chain and ~1% CNO, while CNO's steep T¹⁷ scaling overtakes above ~18 MK!",
                "16 MK 的太阳与 24 MK 大质量恒星在氢核聚变路径上有何差异？",
                "太阳 99% 靠 CNO，大质量星靠 pp 链", "太阳 99% 靠 pp 链（∝T⁴），24 MK 大星由 CNO 循环（∝T¹⁷）主宰", "二者都靠裂变供能", "二者均不发射中微子",
                "Borexino 证实太阳 99% 靠 pp 链、仅 1% 靠 CNO，而超 18 MK 后 CNO 凭 T¹⁷ 迅速主宰！");
        q(106, "Why do modern 18 MeV hospital PET cyclotrons accelerate negative H⁻ ions instead of positive protons?",
                "A thin carbon stripper foil (H⁻ → H⁺ + 2e⁻) extracts ~99.5% cleanly with minimal internal activation", "H⁻ ions are heavier than Uranium", "Protons cannot bend in magnets", "H⁻ requires zero vacuum",
                "Stripping both electrons reverses curvature cleanly out of the magnet, slashing internal beam loss and maintenance dose!",
                "为何现代 18 MeV 医院 PET 回旋加速器偏好加速负氢离子 (H⁻) 而非质子？",
                "超薄碳剥离膜（H⁻→H⁺+2e⁻）可实现 ~99.5% 近全引出且大幅降低机体内活化", "负氢质量比铀更重", "质子无法在磁场偏转", "负氢无需真空腔",
                "碳膜剥离双电子瞬间反转偏转方向，引出率近 100%，大幅减少检修人员受照剂量！");
        q(107, "Why must Thorium Molten-Salt FLiBe (LiF–BeF₂) carrier salt be enriched to 99.99% Lithium-7?",
                "Natural ⁷Li is radioactive", "Lithium-6 does not melt", "Natural Li's 7.5% ⁶Li strongly absorbs neutrons (940 b) and floods the core with excess tritium", "⁶Li turns salt into iron",
                "⁶Li(n,α)T destroys neutron economy and multiplies tritium production 100×, whereas ⁷Li has a tiny 0.045 b capture cross-section!",
                "为何钍基熔盐堆 FLiBe 载盐必须将 ⁷Li 富集至 99.99%？",
                "天然 ⁷Li 有强放射性", "⁶Li 无法熔化", "天然锂含 7.5% ⁶Li（940 b）会强烈吸中子并暴产过量氚", "⁶Li 会让盐变成铁",
                "⁶Li(n,α)T 破坏中子经济性并使产氚激增百倍，而 ⁷Li 俘获截面极小（0.045 b）！");
        q(108, "How does the liquid-fuel salt reactor model reduce xenon poisoning?",
                "By freezing the reactor solid", "Online removal of xenon by gas sparging", "By venting steam to the sky", "Xe-135 does not form from fission",
                "Removing xenon reduces neutron absorption. The effect depends on mass transfer and gas handling.",
                "在本模型中，液态燃料熔盐堆怎样减轻氙中毒？",
                "将反应堆瞬间冻成固体", "通过气泡在线移除部分氙", "直接向大气排放蒸汽", "裂变不会产生 Xe-135",
                "移除气态氙可降低中子吸收。实际效果取决于传质和处理能力。");
        q(109, "Why is metallic Beryllium contacted with FLiBe molten salt to hold UF₄/UF₃ near ~45?",
                "To make the salt glow purple", "To increase uranium fission cross-section", "To boil away fluorine gas", "Controlling redox potential prevents Tellurium intergranular cracking of Hastelloy-N walls",
                "If too oxidizing (>200), Te attacks Hastelloy-N grain boundaries; if too reducing (<5), metallic U precipitates out of solution!",
                "为何熔盐堆需用金属铍棒将盐池 UF₄/UF₃ 氧化还原比稳控在 ~45？",
                "让熔盐发出紫色光", "增大铀裂变截面", "煮沸排出氟气", "控制氧化还原电位，防止碲对哈氏合金-N 造成晶间腐蚀开裂",
                "过氧化会引发碲脆化与铬浸出，过还原会导致金属铀析出，~45 是最佳化学安全窗！");
        q(110, "How do ITER and EAST cut brutal ~20 MW/m² tokamak divertor exhaust heat loads down to < 4 MW/m²?",
                "Puffing trace N₂ or Ne impurity gas to trigger radiative plasma detachment before the target", "Opening the vacuum vessel to air", "Turning off all magnets", "Painting tungsten white",
                "Radiative detachment converts ~80% of scrape-off-layer power into isotropic UV photons before hitting the W-184 strike point!",
                "ITER 与 EAST 如何将高达 ~20 MW/m² 的托卡马克偏滤器排热降至 < 4 MW/m²？",
                "注入微量氮/氖气触发辐射脱靶，在击中靶板前散去 ~80% 热流", "打开真空室通入空气", "关闭全部磁场线圈", "将钨板刷成白色",
                "辐射脱靶借 N₂/Ne 将刮削层能量转为各向同性紫外辐射散出，守护钨-184 单块装甲！");
        q(111, "What is the purpose of Resonant Magnetic Perturbation (RMP) coils in burning tokamaks?",
                "To spin the turbine directly", "To pump liquid helium", "To suppress violent Type-I ELM edge heat bursts that would crack or melt tungsten divertors", "To make uranium fuel",
                "Type-I ELMs hurl >45 MW/m² millisecond impulses onto the divertor; RMP coils slightly ergodize the edge to suppress them completely!",
                "燃烧等离子体托卡马克中布置共振磁扰动 (RMP) 线圈的核心目的是什么？",
                "直接带动汽轮机旋转", "抽送液氦冷却剂", "抑制足以熔蚀钨偏滤器的剧烈 I 型 ELM 瞬态热脉冲", "生产浓缩铀燃料",
                "I 型 ELM 瞬态热流超 45 MW/m²，RMP 线圈轻度随机化边界磁面可全面抑制大 ELM！");
        q(112, "What fundamental mystery would a sharp 2,039 keV 0νββ peak in enriched ⁷⁶Ge prove?",
                "That protons are lighter than electrons", "That neutrinos are Majorana fermions (their own antiparticles), violating Lepton Number", "That gravity is repulsive", "That Germanium is a noble gas",
                "Neutrinoless double-beta decay is only possible if neutrino = antineutrino (Majorana), shedding light on cosmic matter-antimatter asymmetry!",
                "若在富集 ⁷⁶Ge 中测得 2,039 keV 尖锐 0νββ 峰，将揭示哪项基本物理奥秘？",
                "质子比电子更轻", "中微子是马约拉纳费米子（自身即反粒子）且破坏轻子数守恒", "引力具有排斥性", "锗属于惰性气体",
                "无中微子双 β 衰变仅在中微子与反中微子全同时发生，是破解宇宙物质起源的关键！");
        q(113, "Which combination can suppress background in an underground germanium double beta decay experiment?",
                "Surface tent + wooden box + candle", "Lead paint + open window + G-M tube", "Warm water + copper wire + air", "Deep overburden, liquid argon veto and pulse shape discrimination",
                "Overburden reduces cosmic flux. Scintillation and pulse shape provide additional event selection.",
                "地下锗双 β 衰变实验可组合哪些方法降低本底？",
                "地表帐篷 + 木箱 + 蜡烛", "铅漆 + 开窗 + G-M 管", "温水 + 铜丝 + 空气", "深地屏蔽、液氩反符合和脉冲形状甄别",
                "岩层降低宇宙线通量，液氩闪烁和脉冲形状提供额外的事例筛选。");
        q(114, "Why does a 1 MWe Xenon-131 Gridded Ion engine (I_sp ~ 5,600 s) beat a 450 s chemical rocket to Jupiter?",
                "By Tsiolkovsky's exponential law exp(−Δv/g₀I_sp), 12× higher I_sp cuts propellant from 97% to <25%!", "Ion engines burn louder in vacuum", "Xenon weighs less than Hydrogen", "Chemical rockets have zero thrust",
                "High specific impulse dramatically raises delivered payload fraction for high-Δv outer-solar-system orbital missions!",
                "为何 1 MWe 氙-131 栅格离子发动机（比冲 5,600 s）奔赴木星完胜 450 s 化学火箭？",
                "按齐奥尔科夫斯基公式 exp(−Δv/g₀I_sp)，12 倍比冲将燃料占比从 97% 砍至 <25%", "离子束在太空声音更响", "氙比氢更轻", "化学火箭毫无推力",
                "超高比冲突破火箭方程指数瓶颈，令深空重型科学载荷高效抵达木星与土星轨道！");
        q(115, "By the Stefan-Boltzmann T⁴ law, how does raising a space nuclear radiator from 450 K to 900 K change its area?",
                "Area doubles (2×)", "Area stays unchanged", "Area shrinks by a factor of 16 (2⁴)!", "Area shrinks by 50%",
                "Because vacuum waste heat radiates strictly as P = εσAT⁴, doubling radiator temperature cuts required wing area by 2⁴ = 16×!",
                "根据斯特藩-玻尔兹曼 T⁴ 定律，将深空核电散热翼温度从 450 K 翻倍至 900 K，面积如何变化？",
                "面积翻倍（2×）", "面积保持不变", "面积缩小为原来的 1/16（2⁴）！", "面积缩小一半",
                "真空唯一散热靠热辐射 P = εσAT⁴，温度翻倍令所需散热面积骤缩 16 倍！");
        q(116, "How does ITER's 20 K Shattered-Pellet Injector (SPI) prevent relativistic runaway electrons during a disruption?",
                "By turning off vacuum pumps", "300 m/s frozen D₂+Ne shards reach the core, pushing density past the Rosenbluth critical threshold (n_e/n_crit > 1.2)", "By opening doors to the sky", "By lowering density to zero",
                "Core-penetrating frozen shards radiate 94% of energy evenly and raise collisional drag above the Rosenbluth avalanche limit!",
                "ITER 20 K 碎裂弹丸注入系统 (SPI) 如何在大破裂中扼杀相对论逃逸电子？",
                "关闭所有真空泵", "300 m/s 低温 D₂+Ne 碎冰穿透至核心，将电子密度推越罗森布鲁斯临界值 (>1.2)", "打开大厅门通风", "把密度降为零",
                "高速碎裂冰晶深入核心均匀辐射 94% 能量，借高碰撞阻力彻底扼杀逃逸电子雪崩！");
        q(117, "What ionizing radiation dose does a patient receive from a clinical 3.0 Tesla superconducting MRI scan?",
                "ZERO (0.00 µSv) — MRI uses non-ionizing 127.7 MHz RF resonance of ¹H proton spins!", "100 mSv of gamma rays", "50 mSv of fast neutrons", "Same dose as 100 chest CT scans",
                "Despite the word 'Nuclear' in NMR/MRI, radiofrequency photons carry ~10⁻¹⁰ the energy needed to ionize DNA!",
                "患者接受一次临床 3.0 特斯拉超导 MRI 核磁共振检查会受到多少电离辐射剂量？",
                "零（0.00 µSv）—— MRI 仅用 127.7 MHz 非电离射频激发 ¹H 质子自旋共振！", "100 mSv 伽马射线", "50 mSv 快中子", "相当于 100 次胸部 CT",
                "核磁共振射频光子能量仅为电离阈值的百亿分之一，完全零电离辐射！");
        q(118, "What does the historical 5 gauss (0.5 mT) contour mark in this simulation?",
                "To block X-rays from leaving the room", "To measure patient temperature", "To boost Wi-Fi speed", "A reminder of possible field effects on some implants",
                "Real zoning depends on current guidance and equipment. A single field contour cannot exclude projectile hazards.",
                "本模拟采用传统 5 高斯（0.5 mT）线标示什么？",
                "阻挡 X 射线泄漏", "测量患者体温", "增强无线网速", "提醒注意杂散磁场对部分植入设备的影响",
                "这是教学标记。实际分区依据现行规范和设备条件，不能用单条等磁场线排除抛射风险。");
        q(119, "Why are high-LET ¹²C carbon ions (RBE ~3.1, OER ~1.35) superior to low-LET X-rays for hypoxic solid tumors?",
                "Carbon ions travel slower than sound", "X-rays cannot enter water", "Dense high-LET tracks inflict clustered DNA double-strand breaks directly without needing oxygen radicals!", "Carbon ions emit radio waves",
                "Hypoxic tumor cores resist low-LET X-rays by nearly 3× (OER ~2.9), whereas clustered high-LET DSBs destroy cells regardless of oxygen!",
                "为何高 LET ¹²C 碳离子（RBE ~3.1，OER ~1.35）治疗乏氧实体肿瘤远胜低 LET X 射线？",
                "碳离子速度比声速慢", "X 射线不能穿透水", "密集高 LET 径迹直接引发难修复集群 DNA 双链断裂，不再依赖氧自由基！", "碳离子发射无线电波",
                "乏氧肿瘤对低 LET X 射线抗拒近 3 倍，高 LET 重离子直接双链断裂彻底击破乏氧壁垒！");
        q(120, "What makes Thorium-229 unique among all ~3,300 known nuclides for building a 10⁻¹⁹ solid-state Nuclear Optical Clock?",
                "It has zero protons", "Its unique 8.3557 eV (148.38 nm) VUV nuclear isomer transition can be directly driven by a frequency-comb laser!", "It glows visibly in darkness", "It melts at room temperature",
                "Exciting a shielded nuclear transition directly with a 148.38 nm VUV laser comb opens 10⁻¹⁹ precision and sub-mm relativistic geodesy!",
                "在全部 3,300 多种已知核素中，是什么令钍-229 成为建造 10⁻¹⁹ 固体核光钟的唯一宠儿？",
                "它不含任何质子", "它拥有独一无二的 8.3557 eV（148.38 nm）低能核同质异能态，可由真空紫外光梳直接激光激发！", "它在黑暗中发可见光", "它在室温下呈液态",
                "148.38 nm 激光直接锁定屏蔽良好的核跃迁，开启 10⁻¹⁹ 级核光钟与亚毫米引力测地时代！");

        // Commands
        pair("command.nucleolab.quantum_bio_wing",
                "Walkable 31×11×17 Quantum & Bio-Nuclear Frontiers Wing built! Explore 1:1 3.0 T Superconducting MRI Suite (left), 1:1 Heavy-Ion Radiobiology Lab + 30-Mode Trophy & 5-Gauss Magnetometer Barrel (center), and 1:1 Thorium-229 VUV Nuclear Clock (right) at %s, %s, %s.",
                "31×11×17 量子精密与生物核医学翼楼已建成！左翼 1:1 3.0 T 超导 MRI 室、中区 1:1 重离子放射生物学微束室与 30 态奖杯/5-高斯巡检仪桶、右翼 1:1 钍-229 真空紫外固体核钟，中心位于 %s，%s，%s！");
        pair("command.nucleolab.demo_mri_3t_1to1", "Walkable 1:1 11×9×11 Clinical 3.0 T Superconducting MRI / NMR Scanner Suite built at %s, %s, %s!", "1:1（11×9×11）临床 3.0 T 超导核磁共振 MRI 成像室已建于 %s，%s，%s！");
        pair("command.nucleolab.demo_radiobiology_1to1", "Walkable 1:1 11×9×11 Heavy-Ion Radiobiology & DNA LET/RBE Microbeam Lab built at %s, %s, %s!", "1:1（11×9×11）重离子放射生物学 LET/RBE 微束实验室已建于 %s，%s，%s！");
        pair("command.nucleolab.demo_th229_clock_1to1", "Walkable 1:1 11×9×11 Thorium-229 (148.38 nm) VUV Nuclear Optical Clock built at %s, %s, %s!", "1:1（11×9×11）钍-229（148.38 nm）真空紫外固体核光钟已建于 %s，%s，%s！");
    }

    private void ach(String id, String enTitle, String enDesc, String zhTitle, String zhDesc) {
        pair("ach.nucleolab." + id + ".title", enTitle, zhTitle);
        pair("ach.nucleolab." + id + ".desc", enDesc, zhDesc);
    }

    private void q(int id, String enP, String ec0, String ec1, String ec2, String ec3, String enE,
                   String zhP, String zc0, String zc1, String zc2, String zc3, String zhE) {
        String prefix = String.format("quiz.nucleolab.q%02d.", id);
        pair(prefix + "prompt", enP, zhP);
        pair(prefix + "c0", ec0, zc0);
        pair(prefix + "c1", ec1, zc1);
        pair(prefix + "c2", ec2, zc2);
        pair(prefix + "c3", ec3, zc3);
        pair(prefix + "explain", enE, zhE);
    }

    private void exp(String expId, String artId,
                     String enT, String zhT, String enG, String zhG, String enS, String zhS, String enR, String zhR,
                     String enAT, String zhAT, String enAB, String zhAB, String enAN, String zhAN) {
        String e = "guide.nucleolab." + expId + ".";
        pair(e + "title", enT, zhT);
        pair(e + "goal", enG, zhG);
        pair(e + "steps", enS, zhS);
        pair(e + "result", enR, zhR);
        String a = "guide.nucleolab.article." + artId + ".";
        pair(a + "title", enAT, zhAT);
        pair(a + "body", enAB, zhAB);
        pair(a + "note", enAN, zhAN);
    }
}
