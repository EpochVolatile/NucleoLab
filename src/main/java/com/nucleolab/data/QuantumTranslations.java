package com.nucleolab.data;

import java.util.function.BiConsumer;

/**
 * Complete Bilingual (en_us / zh_cn) Strings for NucleoLab 13.0.0 — Quantum & Precision Nuclear Physics Institute:
 *  - Bethe–Weizsäcker SEMF Nuclear Binding Energy & Iron-Wall Simulator Bench
 *  - 1:1 7x7x7 Superconducting 7-Tesla Cryogenic Penning Trap Mass Spectrometer (Li-11 Halo, Sn-132, p̄ CPT)
 *  - 1:1 7x7x7 1957 Chien-Shiung Wu (吴健雄) 10 mK Co-60 Parity Violation Adiabatic Cryostat
 *  - Survival ALARA Nuclear Emergency Decontamination & KI Medical Kit
 *  - 2 New Core Nuclides (Li-11, Fe-56) -> 60 Total
 *  - 10 New Visible Vanilla Achievements -> 65 Total
 *  - 10 New Physics Quiz Questions (Q51..Q60) -> 60 Total
 *  - Stage 15 Experiments (exp_89..exp_92) -> 92 Total + 4 Encyclopedia Articles
 */
final class QuantumTranslations {
    private final boolean chinese;
    private final BiConsumer<String, String> add;

    QuantumTranslations(boolean chinese, BiConsumer<String, String> add) {
        this.chinese = chinese;
        this.add = add;
    }

    private void pair(String key, String en, String zh) {
        add.accept(key, chinese ? zh : en);
    }

    void addAll() {
        // Items & Blocks
        pair("item.nucleolab.nuclear_emergency_kit", "ALARA Nuclear Emergency & KI Decontamination Kit", "ALARA 核应急洗消与碘化钾 (KI) 急救包");
        pair("item.nucleolab.cmn_cryo_crystal", "CMN Paramagnetic Salt Cryo Crystal", "硝酸镁铈 (CMN) 绝热去磁极低温盐晶");
        pair("block.nucleolab.penning_electrode_ring", "1:1 Gold Hyperbolic Penning Electrode Ring", "1:1 镀金双曲面彭宁离子阱电极环");
        pair("block.nucleolab.adiabatic_cryostat_wall", "1:1 10 mK Adiabatic Demagnetization Cryostat Wall", "1:1 10 mK 绝热去磁低温杜瓦外壁");
        pair("block.nucleolab.binding_energy_bench", "Bethe–Weizsäcker Binding Energy & Iron-Wall Lab", "贝特-魏茨泽克结合能曲线与铁壁模拟台");
        pair("block.nucleolab.penning_trap_spectrometer", "7-Tesla Cryogenic Penning Trap Spectrometer", "7 特斯拉超导彭宁离子阱精密质谱仪");
        pair("block.nucleolab.wu_parity_cryostat", "1957 Chien-Shiung Wu ⁶⁰Co Parity Violation Cryostat", "1957 吴健雄 10 mK 钴-60 宇称不守恒低温装置");

        // Survival ALARA Emergency Kit
        pair("q13.nucleolab.kit.tip", "Right-Click in Survival to wash off contamination & take KI: cuts accumulated radiation dose by 50% + Absorption!", "生存右键实施核洗消并服用碘化钾 (KI)：立即清除 50% 累积辐射剂量并赋予短暂吸收与再生！");
        pair("q13.nucleolab.kit.used", "ALARA Decontamination & KI administered! Remaining dose: %s µSv.", "核应急洗消与 KI 甲状腺阻断已完成！当前剩余累积剂量：%s µSv。");

        // SEMF Binding Energy Screen
        pair("q13.nucleolab.semf.btn_cycle", "Next Channel", "切换核反应");
        pair("q13.nucleolab.semf.btn_dt", "D+T Fusion", "氘氚聚变");
        pair("q13.nucleolab.semf.btn_u235", "U-235 Fission", "铀-235裂变");
        pair("q13.nucleolab.semf.btn_fe56", "Fe+Fe Wall", "铁壁聚变");
        pair("q13.nucleolab.semf.btn_run", "Compute SEMF B/A Curve", "解算结合能与质量亏损");
        pair("q13.nucleolab.semf.ch_dt_fusion", "D + T → ⁴He + n (Fusion Climb)", "D + T → ⁴He + n（轻核聚变爬坡）");
        pair("q13.nucleolab.semf.ch_dhe3_fusion", "D + ³He → ⁴He + p (Aneutronic)", "D + ³He → ⁴He + p（无中子聚变）");
        pair("q13.nucleolab.semf.ch_u235_fission", "²³⁵U + n → Fission Fragments", "²³⁵U + n → 裂变碎片（重核爬坡）");
        pair("q13.nucleolab.semf.ch_iron_wall", "⁵⁶Fe + ⁵⁶Fe (Supernova Iron Wall!)", "⁵⁶Fe + ⁵⁶Fe（超新星吸热铁壁！）");
        pair("q13.nucleolab.semf.qval", "Q = %s MeV · Δm = %s mu", "反应能 %s MeV · Δm = %s mu");
        pair("q13.nucleolab.semf.ba_stat", "Parent B/A = %s MeV/nucleon", "母核比结合能 = %s MeV/核子");
        pair("q13.nucleolab.semf.curve_title", "Bethe–Weizsäcker B/A (A=4..238)", "比结合能曲线（峰值 ⁵⁶Fe）");
        pair("q13.nucleolab.semf.hint", "Both light fusion (D+T→He-4) and heavy fission (U-235) climb UP toward the Fe-56 peak (8.79 MeV/A); fusing Fe-56 absorbs energy, collapsing massive stars!", "轻核聚变与重核裂变均向 ⁵⁶Fe 峰值（8.79 MeV/核子）爬升而放能；一旦聚变至铁核则转为吸热，大质量恒星核心瞬间坍缩爆发超新星！");
        pair("q13.nucleolab.status.q13_semf_dt_fusion_17mev_to_he4", "EXOTHERMIC +17.59 MeV! Huge leap to doubly-magic ⁴He!", "放热 +17.59 MeV！跃向双幻核 ⁴He 释放巨能！");
        pair("q13.nucleolab.status.q13_semf_dhe3_fusion_aneutronic", "EXOTHERMIC +18.35 MeV! Clean charged-product fusion!", "放热 +18.35 MeV！清洁无中子先进聚变通道！");
        pair("q13.nucleolab.status.q13_semf_u235_fission_200mev_climb", "EXOTHERMIC +202.5 MeV! Heavy U-235 climbs toward Fe-56!", "放热 +202.5 MeV！重核裂变爬向铁峰释放核能！");
        pair("q13.nucleolab.status.q13_semf_iron_wall_endothermic_supernova", "ENDOTHERMIC -68.4 MeV! Iron Wall — Core-Collapse Supernova!", "吸热 -68.4 MeV！触及铁壁——触发超新星核坍缩！");

        // Penning Trap Screen
        pair("q13.nucleolab.penning.btn_ion", "Cycle Ion", "切换捕获离子");
        pair("q13.nucleolab.penning.btn_bfield", "B: 7.0/1.5 T", "磁场 7/1.5 T");
        pair("q13.nucleolab.penning.btn_quad", "Quad V₀", "四极静电场");
        pair("q13.nucleolab.penning.btn_uhv", "UHV Cryo", "超高真空泵");
        pair("q13.nucleolab.penning.btn_rf", "RF 0/25 Hz", "射频 0/25Hz");
        pair("q13.nucleolab.penning.btn_weigh", "Weigh Ion f_c", "精密称重共振");
        pair("q13.nucleolab.penning.ion_li11_halo", "¹¹Li⁺ (2-Neutron Halo · 3.12 fm!)", "¹¹Li⁺（双中子晕核 · 半径比肩铅核！）");
        pair("q13.nucleolab.penning.ion_sn132_magic", "¹³²Sn¹⁰⁺ (Doubly Magic Z=50,N=82)", "¹³²Sn¹⁰⁺（双幻数闭壳核 Z=50,N=82）");
        pair("q13.nucleolab.penning.ion_antiproton_cpt", "p̄ Antiproton (BASE CPT Symmetry)", "反质子 p̄（CERN BASE CPT 对称检验）");
        pair("q13.nucleolab.penning.fc_stat", "f_c = %s MHz · B = %s T", "回旋频率 %s MHz · 磁场 %s T");
        pair("q13.nucleolab.penning.ppb_stat", "δm/m = %s ppb · Δf = %s Hz", "相对精度 %s ppb · 失谐 %s Hz");
        pair("q13.nucleolab.penning.tof_title", "TOF-ICR Cyclotron Resonance Dip", "飞行时间回旋共振吸收谷");
        pair("q13.nucleolab.penning.hint", "A 7 T solenoid + gold quadrupole traps a single ion in UHV; measuring f_c = qB/(2πm) to 10⁻⁹ directly weighs E=mc² nuclear binding!", "7 T 超导螺线管配镀金双曲四极场在超高真空中囚禁单离子，以十亿分之一精度测 f_c=qB/(2πm) 直接称出 E=mc² 结合能！");
        pair("q13.nucleolab.status.q13_penning_uhv_vacuum_required", "NO UHV VACUUM! Rest gas neutralized trapped ion!", "缺少超高真空！残余气体撞毁被囚离子！");
        pair("q13.nucleolab.status.q13_penning_axial_quadrupole_off_ion_escaped", "Quadrupole V₀ OFF — Ion escaped along z-axis!", "轴向四极静电场关闭——离子沿磁力线逃逸！");
        pair("q13.nucleolab.status.q13_penning_raise_magnet_to_7t", "Magnetic field too weak — ramp solenoid to 7.0 T!", "磁场偏弱！请将超导螺线管升磁至 7.0 T！");
        pair("q13.nucleolab.status.q13_penning_tune_rf_to_cyclotron_resonance", "RF Detuned — Lock Δf = 0 Hz for TOF Resonance Dip!", "射频失谐！请调至 Δf = 0 Hz 锁定回旋共振谷！");
        pair("q13.nucleolab.status.q13_penning_li11_neutron_halo_weighed", "¹¹Li 2-Neutron Halo Weighed to ppb Precision!", "¹¹Li 奇异双中子晕核十亿分之一称重成功！");
        pair("q13.nucleolab.status.q13_penning_sn132_shell_closure_weighed", "Doubly-Magic ¹³²Sn Shell Closure Weighed!", "双幻核 ¹³²Sn 壳层闭壳结合能跳变精密锁定！");
        pair("q13.nucleolab.status.q13_penning_antiproton_cpt_symmetry_verified", "Antiproton vs Proton CPT Symmetry VERIFIED!", "反质子/质子荷质比 CPT 基本对称性验证通过！");

        // 1957 Wu Parity Violation Screen
        pair("q13.nucleolab.wu.btn_temp", "10 mK / 4.2 K", "10mK / 4.2K");
        pair("q13.nucleolab.wu.btn_flip_b", "Flip B ↑ / ↓", "翻转磁场 ↑/↓");
        pair("q13.nucleolab.wu.btn_boff", "Solenoid ON/OFF", "磁体开关");
        pair("q13.nucleolab.wu.btn_measure", "Count β⁻ & γ", "计数 β⁻ 与 γ");
        pair("q13.nucleolab.wu.header", "T = %s · %s", "温度 %s · %s");
        pair("q13.nucleolab.wu.pol", "Spin P = %s%% · Asym = %s%%", "核自旋极化 %s%% · 不对称 %s%%");
        pair("q13.nucleolab.wu.gamma_iso", "1.17/1.33 MeV γ Ratio = %s (Iso!)", "1.17/1.33 MeV γ 对称比 = %s");
        pair("q13.nucleolab.wu.bars_title", "β⁻ (+z / -z) vs Isotropic γ", "β⁻ 上下不对称 vs 各项同性 γ");
        pair("q13.nucleolab.wu.bar_labels", "β(+z)    β(-z)     γ(EM)", "β(+z)    β(-z)     γ(电磁)");
        pair("q13.nucleolab.wu.hint", "At 10 mK, polarized ⁶⁰Co emits β⁻ OPPOSITE to spin J; flip B ↑ ↔ B ↓ to reverse the β⁻ asymmetry while EM gammas stay symmetric — Parity is VIOLATED!", "10 mK 绝热去磁极化 ⁶⁰Co 后，β⁻ 电子优先背离核自旋飞出；翻转磁场 ↑/↓ 时 β⁻ 计数瞬间倒转而电磁 γ 恒定对称——弱作用宇称不守恒！");
        pair("q13.nucleolab.status.q13_wu_load_co60_source", "Load ⁶⁰Co Sample in Slot 1!", "请在槽 1 装入 ⁶⁰Co 放射源样品！");
        pair("q13.nucleolab.status.q13_wu_enable_polarizing_solenoid", "Solenoid OFF — Enable Polarizing Field B ↑ or B ↓!", "极化线圈未通电——请开启正向或反向磁场！");
        pair("q13.nucleolab.status.q13_wu_cool_to_10mk_adiabatic_demag", "4.2 K Thermal Noise Destroys Polarization — Cool to 10 mK!", "4.2 K 热扰动破坏核极化——请绝热去磁冷却至 10 mK！");
        pair("q13.nucleolab.status.q13_wu_parity_violated_b_up_betas_down", "B ↑ LOCKED: β⁻ Stream DOWN (-z)! Now Flip B ↓!", "B ↑ 锁定：β⁻ 显著朝下（-z）发射！请再翻转 B ↓ 复核！");
        pair("q13.nucleolab.status.q13_wu_parity_violated_b_down_betas_up", "B ↓ REVERSED: β⁻ Flip UP (+z)! PARITY VIOLATION PROVEN!", "B ↓ 反转：β⁻ 瞬间倒转朝上（+z）！1957 宇称不守恒实证完成！");

        // 10 New Visible Achievements (55 -> 65!)
        ach("semf_binding_curve_master", "Master of the Binding Curve", "Analyze exothermic D-T fusion or U-235 fission climbing the Bethe–Weizsäcker B/A curve!", "结合能曲线领航者", "在贝特-魏茨泽克模拟台上解算轻核聚变与重核裂变的比结合能爬坡！");
        ach("iron_peak_supernova_wall", "The Supernova Iron Wall (⁵⁶Fe)", "Prove Fe-56 + Fe-56 fusion is endothermic (Q < 0) and discover Iron-56!", "超新星铁壁（⁵⁶Fe）", "验证 ⁵⁶Fe 聚变吸热铁壁机制并解锁核稳定峰顶核心核素 ⁵⁶Fe！");
        ach("penning_trap_ppb", "Parts-Per-Billion Ion Weigher", "Lock a 7-Tesla Cryogenic Penning Trap cyclotron resonance dip (f_c = qB/2πm)!", "十亿分之一称核师", "在 7 T 超导彭宁离子阱中锁定超高真空回旋共振精密称重！");
        ach("li11_neutron_halo", "Borromean ¹¹Li Neutron Halo", "Weigh exotic 8.75 ms Lithium-11 whose 2-neutron halo rivals Lead-208 in radius!", "博罗米安 ¹¹Li 双中子晕核", "精密称重半衰期仅 8.75 ms、半径堪比铅核的奇异双中子晕核 ¹¹Li！");
        ach("doubly_magic_sn132", "Doubly-Magic ¹³²Sn Shell Closure", "Weigh Z=50, N=82 doubly-magic Tin-132 in the Penning Trap!", "双幻数壳层闭壳 ¹³²Sn", "在彭宁离子阱中验证 Z=50、N=82 双幻核 ¹³²Sn 的额外壳层结合能！");
        ach("antiproton_cpt_symmetry", "Antimatter CPT Mirror Check", "Verify proton vs antiproton charge-to-mass CPT symmetry in the 7 T Penning Trap!", "反质子 CPT 对称性铁证", "复现 CERN BASE 实验，在 7 T 彭宁阱中验证质子与反质子荷质比 CPT 对称！");
        ach("wu_cryo_10mk_spin", "10 Millikelvin Nuclear Polarization", "Cool ⁶⁰Co in CMN crystal to 10 mK and observe β⁻ spin asymmetry!", "10 毫开尔文核自旋极化", "借 CMN 盐晶绝热去磁冷却 ⁶⁰Co 至 10 mK，捕获 β⁻ 发射方向不对称！");
        ach("wu_parity_broken_1957", "1957: Nature Is Left-Handed!", "Reverse the polarizing field B ↑ ↔ B ↓ in Chien-Shiung Wu's Cryostat to prove Weak Parity Violation!", "1957：自然界并非左右对称！", "在吴健雄低温实验装置中翻转磁场 B ↑ ↔ B ↓，亲手重演弱作用宇称不守恒实证！");
        ach("alara_emergency_medic", "ALARA Decontamination Medic", "Use an ALARA Nuclear Emergency & KI Kit in survival to cut accumulated radiation dose!", "ALARA 核应急洗消先锋", "在生存模式中使用核应急洗消与 KI 急救包降低累积辐射剂量！");
        ach("quantum_laureate_92", "Quantum Nuclear Grand Laureate (92/92)", "Complete ALL 92 guided experiments across 15 stages AND discover all 60 core nuclides!", "量子核理终极院士 (92/92)", "通关十五期全部 92 项实验并集齐 60 种核心核素，问鼎核物理之巅！");

        // 10 New Bilingual Physics Quiz Questions (Q51..Q60 -> 60 Total! Exact match to NuclearQuizBank indices!)
        q(51, "Which nuclide region sits at the summit of the nuclear binding energy per nucleon (B/A) curve (~8.79 MeV/nucleon)?",
                "Iron-56 / Nickel-62", "Hydrogen-1", "Uranium-238", "Helium-3",
                "Fe-56 and Ni-62 have the tightest binding per nucleon (~8.79 MeV/A), dividing exothermic fusion (left) from exothermic fission (right)!",
                "哪一核素区位于核子比结合能（B/A）曲线的最高峰（约 8.79 MeV/核子）？",
                "铁-56 / 镍-62 区", "氢-1（单个质子）", "铀-238", "氦-3",
                "铁-56 与镍-62 拥有最高的平均单核子结合能，正好划定了左侧放能聚变与右侧放能裂变的分水岭！");
        q(52, "Why is fusion unable to support the iron core of a massive star indefinitely?",
                "Iron freezes the star's surface", "Iron blocks all gravity", "Fusion beyond the iron peak yields little or no net energy", "Iron turns into dark matter",
                "Binding energy per nucleon is near its maximum. Electron capture and photodisintegration also favor collapse.",
                "大质量恒星的铁核为什么难以靠继续聚变来抵抗坍缩？",
                "铁元素把恒星表面彻底冻僵了", "铁核屏蔽了万有引力", "铁峰附近继续聚变难以释放净能量", "铁原子全部变成了暗物质",
                "铁峰核素的比结合能已很高。电子俘获和光致分解也会促进核心坍缩。");
        q(53, "What physical property explains the extra stability of nuclear magic numbers (2, 8, 20, 28, 50, 82, 126)?",
                "Faster radioactive decay", "Higher liquid temperature", "Stronger Earth gravity", "Completely closed quantum shells of protons or neutrons (Nuclear Shell Model)",
                "Just like noble gases close electron shells, magic proton/neutron numbers close nuclear spin-orbit shells with extra binding energy!",
                "核物理中的“幻数”（2、8、20、28、50、82、126）表现出额外稳定性的物理根源是什么？",
                "它们的放射性衰变速度最快", "它们的液态沸点最高", "地球引力对它们更强", "质子或中子的量子自旋-轨道壳层刚好完全填满（核壳层模型）",
                "如同惰性气体的电子满壳层，核子数满足幻数时量子壳层闭合，赋予原子核显著额外的结合能与高丰度！");
        q(54, "How does a 7-Tesla Cryogenic Penning Trap weigh a single unstable nucleus to 1-part-in-a-billion precision?",
                "Using a spring balance", "Measuring its cyclotron resonance frequency f_c = qB / (2πm) in ultra-high vacuum", "Counting how bright it glows", "Measuring its boiling point",
                "Trapping a single ion in a uniform magnetic field + quadrupole potential turns mass measurement into ultra-precise frequency measurement!",
                "7 特斯拉超导彭宁离子阱如何将单个短寿命不稳定原子核称重精确到十亿分之一？",
                "放在精密弹簧秤上直接称量", "在超高真空强磁场中精确测定其回旋共振频率 f_c = qB/(2πm)", "观察离子发光的明亮程度", "测量单离子的液化沸点",
                "彭宁阱将质量测量转化为极高精度的射频回旋频率测量，直接称出 E=mc² 对应的核结合能质量亏损！");
        q(55, "What makes the exotic 8.75 ms nucleus Lithium-11 (3 protons, 8 neutrons) famous in nuclear structure physics?",
                "Two loosely bound halo neutrons give it a matter radius (~3.1 fm) rivaling heavy Lead-208!", "It is completely stable forever", "It has 11 protons", "It is made only of electrons",
                "Li-11 is a Borromean 2-neutron halo nucleus: removing either neutron unbinds the system, and its dilute neutron cloud swells to Pb-208 size!",
                "半衰期仅 8.75 毫秒的奇异丰中子核锂-11（3 质子 8 中子）为何在核结构物理中举世闻名？",
                "两颗弱束缚晕中子令其物质半径高达 ~3.1 fm，竟堪比 208 个核子的重铅核！", "它是宇宙中最稳定的永久核素", "它含有 11 个质子", "它完全由电子构成",
                "锂-11 是经典的博罗米安双中子晕核：两颗价中子以量子隧穿远远悬浮在 ⁹Li 核心外，造就惊人的超大核半径！");
        q(56, "Which fundamental symmetry of physics does CERN's BASE Penning Trap test by comparing trapped protons and antiprotons?",
                "Thermal equilibrium", "Archimedes buoyancy", "CPT Symmetry (equal and opposite charge-to-mass ratios for matter & antimatter)", "Ohm's law",
                "Measuring p vs p̄ cyclotron frequencies to parts-per-trillion directly tests Charge-Parity-Time (CPT) invariance of quantum field theory!",
                "CERN 的 BASE 彭宁阱通过精密对比囚禁质子与反质子的荷质比，旨在检验物理学哪条最根本的对称性？",
                "热力学第零平衡定律", "阿基米德浮力定律", "CPT 基本对称性（正反物质精确相等的质量与相反电荷）", "欧姆定律",
                "BASE 实验将反质子囚禁数月并以万亿分之一精度比对质子与反质子回旋频率，严苛检验量子场论的 CPT 不变性！");
        q(57, "Why did Chien-Shiung Wu (吴健雄) cool ⁶⁰Co down to ~10 millikelvin via adiabatic demagnetization in her 1957 experiment?",
                "To freeze the beta electrons", "So thermal agitation kT would not scramble the magnetic alignment of ⁶⁰Co nuclear spins!", "To stop radioactive decay", "Because cobalt evaporates at room temperature",
                "Nuclear magnetic moments are tiny; only at ~0.01 K does μB exceed kT enough to strongly align the Co-60 spins along the polarizing solenoid!",
                "1957 年吴健雄为何必须用绝热去磁将 ⁶⁰Co 样品冷却到约 10 毫开尔文（0.01 K）的极低温？",
                "为了把发射出的 β 电子冻成固体", "防止热运动噪声 kT 打乱 ⁶⁰Co 核自旋在磁场中的定向排列！", "为了彻底停止 ⁶⁰Co 的放射性衰变", "因为钴在室温下会瞬间挥发",
                "原子核磁矩极其微弱，唯有冷却至 ~10 mK 使磁能 μB 压倒热扰动 kT，才能实现高比例核自旋定向极化！");
        q(58, "What decisive result did Chien-Shiung Wu observe in 1957 when polarizing ⁶⁰Co nuclei at 10 mK?",
                "Beta decay stopped completely", "Gamma rays vanished", "Half the cobalt turned into gold", "β⁻ electrons emitted preferentially OPPOSITE to nuclear spin — and flipped when B reversed!",
                "Because mirror reflection flips momentum but not axial spin, preferential β⁻ emission opposite to J proved Weak Interaction violates Parity (P)!",
                "1957 年吴健雄在 10 mK 极化 ⁶⁰Co 实验中观测到了哪项轰动物理学界的决定性结果？",
                "低温下 β 衰变完全停止了", "所有 γ 射线凭空消失了", "一半钴核瞬间变成了金核", "β⁻ 电子优先背离核自旋方向飞出——且磁场一翻转，发射优势立刻倒转！",
                "镜像反演会使动量反向但自旋轴矢不变；β⁻ 优先背向自旋发射确凿证明了弱相互作用不守恒空间宇称（P）！");
        q(59, "In Wu's 1957 ⁶⁰Co experiment, why did the 1.17 & 1.33 MeV gamma counters remain symmetric when the polarizing field flipped?",
                "Electromagnetic gamma emission conserves parity — serving as an independent spin thermometer!", "The gamma detectors were unplugged", "Cobalt-60 emits no gamma rays", "Magnets destroy gamma photons",
                "Electromagnetic transitions strictly conserve parity, so the symmetric gamma anisotropy simultaneously monitored nuclear polarization!",
                "在吴健雄 1957 实验中，为何翻转磁场时 1.17 与 1.33 MeV γ 射线计数始终保持镜像对称？",
                "因为电磁相互作用严格遵守宇称守恒——它同时充当了独立核极化温度计！", "因为 γ 探测器忘了插电", "因为钴-60 根本不发 γ 射线", "因为磁场吸收了全部 γ 光子",
                "电磁跃迁严格守恒宇称，因此 ⁶⁰Co 级联 γ 射线的四极分布既排除了仪器伪信号，又实时标定了极低温核极化度！");
        q(60, "How does a Nuclear Emergency Kit with stable Potassium Iodide (KI) and washdown protect operators after an accidental release?",
                "Turns radiation into electricity", "Makes skin bulletproof", "Saturates the thyroid with stable ¹²⁷I (blocking ¹³¹I uptake) and washes off surface contamination!", "Increases radioactive half-life",
                "Timely KI blocks radioactive I-131 from concentrating in the thyroid while decontamination stops prolonged skin & internal ALARA dose!",
                "核应急包中的稳定碘化钾（KI）片与体表洗消如何保护误入辐射污染区的人员？",
                "把电离辐射直接变成电流", "让皮肤变得刀枪不入", "以稳定 ¹²⁷I 饱和甲状腺阻断放射性 ¹³¹I 富集，并洗除体表沾染降低累积剂量！", "延长放射性核素的物理半衰期",
                "及时服用稳定碘片可竞争性饱和甲状腺，阻止裂变产物 ¹³¹I 富集，配合体表洗消能大幅削减 ALARA 累积剂量！");

        // 2 New Core Nuclides (58 -> 60!)
        pair("guide.nucleolab.nuclide.li11", "Lithium-11 · 8.75 ms · 2-Neutron Halo Nucleus", "锂-11 · 8.75 毫秒 · 奇异双中子晕核");
        pair("guide.nucleolab.nuclide.fe56", "Iron-56 · Stable · Peak of Nuclear Binding Curve (8.79 MeV/A)", "铁-56 · 稳定 · 核子比结合能曲线峰顶 (8.79 MeV/核子)");
        pair("guide.nucleolab.stage15", "S15", "十五期");

        // Stage 15 Experiments (exp_89..exp_92) + 4 Encyclopedia Articles
        exp("exp_89_semf_binding_energy_and_iron_wall", "semf_iron_wall",
                "Binding Curve & Iron Wall", "核结合能曲线与超新星铁壁",
                "Analyze exothermic Fusion/Fission AND endothermic ⁵⁶Fe + ⁵⁶Fe fusion on the Bethe–Weizsäcker SEMF Bench.",
                "在贝特-魏茨泽克模拟台上对比放能聚变/裂变与吸热 ⁵⁶Fe 铁壁聚变，解锁核心核素 ⁵⁶Fe。",
                "Visit /nucleolab quantum_nuclear_lab (Left Bay): run D+T Fusion or U-235 Fission (+Q), then test the Fe-56 + Fe-56 Supernova Iron Wall (Q = -68.4 MeV, unlocking Fe-56)!",
                "前往 /nucleolab quantum_nuclear_lab 左区：先解算 D+T 聚变或 U-235 裂变（放能 +Q），再测试 ⁵⁶Fe + ⁵⁶Fe 超新星铁壁（吸热 -68.4 MeV，解锁 ⁵⁶Fe）！",
                "One single curve — B/A peaking at Iron-56 — explains why stars shine, why reactors split uranium, and why supernovae explode!",
                "仅仅一条在 ⁵⁶Fe 登顶的比结合能曲线，便同时道破了恒星发光、核电站裂变发电与超新星剧烈爆发三大宇宙奥秘！",
                "Bethe–Weizsäcker Mass Formula & The Iron Wall", "贝特-魏茨泽克液滴公式与超新星铁壁",
                "The Semi-Empirical Mass Formula sums volume attraction, surface tension, Coulomb repulsion, neutron-proton asymmetry, pairing, and quantum shell magic numbers (2, 8, 20, 28, 50, 82, 126). Nuclei lighter than Fe-56 gain binding energy by fusing; nuclei heavier than Fe-56 gain binding energy by fissioning; Fe-56 itself is nuclear ash!",
                "半经验结合能公式综合了体积能、表面张力、库仑斥力、对称能、对能以及量子壳层幻数（2、8、20、28、50、82、126）。比铁轻的核聚变放能，比铁重的核裂变放能；而铁-56 已登结合能绝顶，是恒星核燃烧无法逾越的终点灰烬！",
                "Notice the sharp doubly-magic jump at He-4 (7.07 MeV/A) — that giant cliff powers every D-T fusion device!",
                "留意曲线起点 ⁴He 双幻核（7.07 MeV/核子）的陡峭跃升——正是这级悬崖赋予氘氚聚变 17.59 MeV 磅礴能量！");
        exp("exp_90_penning_trap_halo_and_cpt", "penning_trap_mass",
                "7 T Penning Trap & ¹¹Li Halo", "7 T 彭宁离子阱与 ¹¹Li 晕核",
                "Weigh Borromean 2-neutron halo ¹¹Li AND doubly-magic ¹³²Sn or antiproton CPT symmetry to ppb precision!",
                "在 1:1 7 特斯拉超导彭宁离子阱中精密称重 ¹¹Li 双中子晕核，并复核 ¹³²Sn 闭壳或反质子 CPT 对称！",
                "At /nucleolab quantum_nuclear_lab Center (1:1 7×7×7 Penning Trap): lock UHV + Quadrupole V₀ + 7.0 T + Δf = 0 Hz, weigh Li-11 Halo (unlocking Li-11), then weigh Sn-132 or Antiproton CPT!",
                "前往 /nucleolab quantum_nuclear_lab 中区 1:1 彭宁离子阱：开启超高真空 + 四极静电场 + 7.0 T + 0 Hz 锁频，先称重 ¹¹Li 晕核（解锁 Li-11），再测 ¹³²Sn 或反质子 CPT！",
                "Frequency metrology inside a 7-Tesla Penning Trap directly weighs Einstein's E = mc² nuclear binding energy!",
                "7 特斯拉超导彭宁阱以十亿分之一级回旋测频精度，直接称量出了爱因斯坦 E = mc² 的原子核结合能！",
                "Penning Trap Mass Spectrometry & Exotic Halo Nuclei", "彭宁离子阱精密质谱与奇异晕核",
                "Hans Dehmelt & Wolfgang Paul (1989 Nobel) showed that combining a strong axial magnetic field with a hyperbolic electrostatic quadrupole traps a single charged ion indefinitely. Facilities like ISOLTRAP, SHIPTRAP, and CERN BASE weigh exotic 2-neutron halo Li-11, doubly-magic Sn-132, and antiprotons to 10⁻⁹–10⁻¹² precision!",
                "德默尔特与保罗（1989 诺奖）利用强轴向磁场叠加双曲面四极静电场长期囚禁单个带电离子。ISOLTRAP 与 CERN BASE 等装置借此以十亿至万亿分之一精度称重 ¹¹Li 双中子晕核、双幻核 ¹³²Sn 与反质子，直接检验 CPT 对称！",
                "Check the 1:1 Penning Trap with your Blueprint Scale Inspector to unlock ×2.5 sub-ppb precision!",
                "用《1:1 建筑比例巡检仪》验收 7×7×7 彭宁阱，见证 1:1 巨型超导螺线管带来的亚 ppb 精度提升！");
        exp("exp_91_wu_1957_parity_violation", "wu_parity_1957",
                "Wu 1957 Parity Violation", "1957 吴健雄钴-60 宇称不守恒",
                "Cool ⁶⁰Co to 10 mK and observe β⁻ spin asymmetry BOTH for B ↑ and reversed B ↓ while gammas stay symmetric!",
                "将 ⁶⁰Co 绝热去磁至 10 mK，分别在 B ↑ 与翻转磁场 B ↓ 下实测 β⁻ 发射方向倒转而电磁 γ 保持对称！",
                "At /nucleolab quantum_nuclear_lab Right (1:1 7×7×7 Wu Cryostat): compare 4.2 K (no polarization!) vs 10 mK; measure at B ↑, then click Flip B ↑/↓ and measure again at B ↓!",
                "前往 /nucleolab quantum_nuclear_lab 右区 1:1 吴健雄低温装置：先对比 4.2 K 热噪零极化与 10 mK 极化，测完 B ↑ 后再点击《翻转磁场 ↑/↓》在 B ↓ 下复测验证反转！",
                "Chien-Shiung Wu's 1957 masterpiece shattered mirror symmetry in the weak force — proving Nature distinguishes left from right!",
                "1957 年吴健雄的绝世实验震碎了弱作用镜像对称神话——雄辩证明大自然本身能分辨“左”与“右”！",
                "1957 Chien-Shiung Wu Experiment: Weak Parity Violation", "1957 吴健雄实验：弱相互作用宇称不守恒",
                "Following T. D. Lee and C. N. Yang's bold 1956 proposal (1957 Nobel), Chien-Shiung Wu and the NBS cryogenics team cooled ⁶⁰Co on a paramagnetic CMN crystal to ~10 mK by adiabatic demagnetization. Beta electrons streamed preferentially opposite to nuclear spin — and flipped immediately upon reversing the magnetic field, while electromagnetic 1.17/1.33 MeV gammas stayed symmetric!",
                "响应李政道与杨振宁 1956 年的惊世预言（1957 诺奖），吴健雄联合美国国家标准局低温团队借 CMN 顺磁盐绝热去磁将 ⁶⁰Co 冷却至 ~10 mK。实验清晰拍到 β⁻ 电子优先背离核自旋飞出，翻转磁场后不对称瞬间倒转，而电磁 γ 射线始终对称——一锤定音改写现代物理学史！",
                "Notice the yellow γ(EM) bar never budges when you flip B ↑ ↔ B ↓ — Electromagnetic interactions strictly conserve parity!",
                "翻转磁场 B ↑ ↔ B ↓ 时留意右侧金色 γ(电磁) 柱纹丝不动——电磁相互作用严格遵守宇称守恒！");
        exp("exp_92_quantum_nuclear_grand_mastery", "quantum_nuclear_synthesis",
                "Quantum Nuclear Grand Mastery", "量子与精密核物理终极总成",
                "Complete SEMF Iron Wall, 7 T Penning Trap, and 1957 Wu Parity Violation across all 15 stages (92/92)!",
                "圆满完成结合能曲线铁壁、7 T 彭宁离子阱与 1957 吴健雄宇称不守恒三大实验，集齐十五期 92/92 全图鉴！",
                "Complete Experiments 89, 90, and 91 in /nucleolab quantum_nuclear_lab, discover Li-11 & Fe-56, and try the Survival ALARA Emergency Kit!",
                "在 /nucleolab quantum_nuclear_lab 通关实验 89、90、91，收集 Li-11 与 Fe-56，并在生存中体验 ALARA 核应急洗消急救包！",
                "92/92 GUIDED EXPERIMENTS, 60/60 CORE NUCLIDES, 17/17 1:1 MONUMENTS & 65/65 ACHIEVEMENTS COMPLETE!",
                "十五期 92/92 实验、60/60 核心核素、17/17 真实比例巨型设施与 65/65 原版成就全部达成！",
                "Quantum Symmetry & Precision Nuclear Physics", "量子对称性与精密核物理的终极乐章",
                "From Bethe–Weizsäcker's liquid-drop iron wall powering stars, to 7-Tesla Penning Traps weighing single halo nuclei to a part per billion, to Chien-Shiung Wu's 10 mK cobalt cryostat exposing the left-handed weak force, precision nuclear physics probes the deepest rules of our Universe.",
                "从决定恒星生死的贝特-魏茨泽克铁壁，到以十亿分之一精度称量奇异晕核与反质子的 7 T 彭宁离子阱，再到吴健雄在 10 mK 极低温下揭晓弱作用左旋本质的传奇实验，精密核物理始终伫立在人类探索宇宙底层规律的最前沿。",
                "Explore all 17 true 1:1 monumental facilities and challenge all 60 Physics Quiz questions!",
                "快去打卡全部 17 座 1:1 真实比例巨型设施，并挑战 60 题核物理全科殿堂考场！");

        // Commands
        pair("command.nucleolab.quantum_nuclear_lab",
                "Walkable 27×10×13 Quantum & Precision Nuclear Physics Institute built! Inspect the Bethe–Weizsäcker SEMF Lab (left), 1:1 7 T Penning Trap (center), and 1:1 1957 Wu 10 mK Co-60 Parity Cryostat + ALARA Emergency Kit Barrel (right) at %s, %s, %s.",
                "27×10×13 量子与精密核物理研究所已建成！左区贝特-魏茨泽克结合能铁壁台、中区 1:1 7 T 超导彭宁离子阱、右区 1:1 1957 吴健雄 10 mK 宇称不守恒低温装置与 ALARA 应急急救包箱，中心位于 %s，%s，%s！");
        pair("command.nucleolab.demo_penning_1to1", "Walkable 1:1 7×7×7 Superconducting 7-Tesla Penning Trap Spectrometer built at %s, %s, %s!", "1:1（7×7×7）7 特斯拉超导彭宁离子阱精密质谱仪大厅已建于 %s，%s，%s！");
        pair("command.nucleolab.demo_wu_1to1", "Walkable 1:1 7×7×7 1957 Chien-Shiung Wu 10 mK Co-60 Parity Cryostat built at %s, %s, %s!", "1:1（7×7×7）1957 吴健雄 10 mK 钴-60 宇称不守恒低温实验厅已建于 %s，%s，%s！");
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
