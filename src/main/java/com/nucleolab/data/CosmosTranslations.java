package com.nucleolab.data;

import java.util.function.BiConsumer;

/**
 * Complete Bilingual (en_us / zh_cn) Strings for NucleoLab 18.0.0 — Cosmos, Antimatter & Multimessenger Astrophysics:
 *  - 20 Complete Stages, 120 Visible Achievements, 112 Guided Experiments, 70 Core Nuclides (be7, co56), 30 True 1:1 Monuments!
 *  - 1:1 11x9x11 CERN AD/ELENA & ALPHA-g Antihydrogen Gravity Drop Tower
 *  - 1:1 13x7x13 LIGO Laser Interferometer & GW170817 Kilonova r-Process Observatory
 *  - 1:1 11x9x11 Borexino Solar Core pp-Chain & CNO Catalytic Fusion Observatory
 *  - Survival Magnetic Antimatter Containment Flask + 21-Mode Trophy Pedestal Holograms!
 */
final class CosmosTranslations {
    private final boolean chinese;
    private final BiConsumer<String, String> add;

    CosmosTranslations(boolean chinese, BiConsumer<String, String> add) {
        this.chinese = chinese;
        this.add = add;
    }

    private void pair(String key, String en, String zh) {
        add.accept(key, chinese ? zh : en);
    }

    void addAll() {
        // Items & Blocks
        pair("item.nucleolab.antimatter_containment_flask", "Magnetic Penning Antimatter Containment Flask", "彭宁磁悬浮反物质便携储瓶");
        pair("item.nucleolab.rprocess_kilonova_ingot", "GW170817 r-Process Kilonova Gold-Platinum Ingot", "GW170817 千新星 r-过程金铂重元素锭");
        pair("block.nucleolab.antiproton_decelerator_ring", "1:1 CERN AD/ELENA Antiproton Decelerator Ring", "1:1 CERN 反质子减速环 (AD/ELENA)");
        pair("block.nucleolab.ligo_vacuum_beam_tube", "1:1 LIGO 4 km Laser Interferometer Vacuum Tube", "1:1 LIGO 激光干涉仪超高真空臂管");
        pair("block.nucleolab.borexino_scintillator_dome", "1:1 Borexino Ultra-Pure Liquid-Scintillator Dome", "1:1 Borexino 超纯液闪太阳中微子球壳");
        pair("block.nucleolab.antimatter_trap_console", "CERN ALPHA-g Antihydrogen Gravity Drop Console", "CERN ALPHA-g 反氢重力自由落体控制台");
        pair("block.nucleolab.gw_kilonova_console", "LIGO GW170817 Kilonova Multimessenger Console", "LIGO GW170817 引力波千新星多信使控制台");
        pair("block.nucleolab.solar_core_console", "Borexino Solar Core pp-Chain & CNO Observatory", "Borexino 太阳核心 pp 链与 CNO 循环观测台");

        // Trophy Pedestal New Modes 18, 19, 20 (21 total!)
        pair("frontier.nucleolab.trophy.mode_18", "Hologram #19: CERN ALPHA-g Antihydrogen Gravity Tower", "全息纪念碑 #19：CERN ALPHA-g 反氢重力落体塔");
        pair("frontier.nucleolab.trophy.mode_19", "Hologram #20: LIGO Laser Interferometer & GW170817 Kilonova", "全息纪念碑 #20：LIGO 引力波干涉仪与千新星重元素爆发");
        pair("frontier.nucleolab.trophy.mode_20", "Hologram #21: Borexino Solar Core pp/CNO Fusion Sphere", "全息纪念碑 #21：Borexino 太阳核心 pp/CNO 核聚变球");

        // Survival Antimatter Containment Flask
        pair("c18.nucleolab.flask.tip", "Right-Click to audit 4 K Penning-Malmberg magnetic bottle vacuum (<10⁻¹⁴ mbar) and antihydrogen safety margin!", "右键检视 4 K 彭宁磁瓶真空度（<10⁻¹⁴ mbar）、反氢原子囚禁数与 511 keV 湮灭安全裕度！");
        pair("c18.nucleolab.flask.read", "Penning Antimatter Flask: 4.2 K · 10⁻¹⁴ mbar UHV · 1,000 H̄ atoms magnetically levitated safely (zero wall contact)!", "彭宁反物质储瓶状态：4.2 K · 10⁻¹⁴ mbar 超高真空 · 1,000 个反氢原子磁悬浮稳态囚禁（零器壁接触）！");

        // 1. CERN ALPHA-g Antimatter Gravity Drop Console
        pair("c18.nucleolab.alpha.btn_mode", "Gravity / 1S-2S", "重力落体/1S-2S");
        pair("c18.nucleolab.alpha.btn_elena", "ELENA 100 keV", "ELENA 100keV");
        pair("c18.nucleolab.alpha.btn_ioffe", "1 T Ioffe Trap", "1T约飞磁阱");
        pair("c18.nucleolab.alpha.btn_cryo", "4 K UHV Seal", "4K超高真空");
        pair("c18.nucleolab.alpha.btn_run", "Release H̄ Cloud", "释放反氢原子云");
        pair("c18.nucleolab.alpha.mode_drop", "Mode: ALPHA-g Antimatter Gravity Drop (2023)", "模式：ALPHA-g 反氢重力自由落体实验");
        pair("c18.nucleolab.alpha.mode_laser", "Mode: 243 nm 1S–2S Laser CPT Spectroscopy", "模式：243 nm 1S–2S 激光 CPT 对称检验");
        pair("c18.nucleolab.alpha.atoms_g", "Trapped H̄: %s · Measured a_g = %s g", "囚禁反氢：%s 个 · 实测加速度 %s g");
        pair("c18.nucleolab.alpha.down_cpt", "Fell Down %s%% · CPT Match 10^-%s", "向下坠落 %s%% · CPT 吻合 10^-%s");
        pair("c18.nucleolab.alpha.plot_drop", "Vertical Annihilation Height (Bottom ← → Top)", "垂直湮灭位置分布（塔底 ← → 塔顶）");
        pair("c18.nucleolab.alpha.plot_laser", "243 nm Antihydrogen 1S–2S Resonance Line", "243 nm 反氢 1S–2S 激光共振谱线");
        pair("c18.nucleolab.alpha.hint", "ELENA slows p̄ to 100 keV, 4 K UHV & 1 T Ioffe magnetic traps hold neutral H̄, and ALPHA-g (2023) proved ~79% fall DOWN (+0.78 g) — antimatter obeys Einstein gravity!", "ELENA 将反质子减速至 100 keV，4 K 真空与 1 T 约飞磁阱囚禁中性反氢；ALPHA-g (2023) 实证 ~79% 落向塔底（+0.78 g）——反物质同样向下坠落！");
        pair("c18.nucleolab.status.c18_alpha_enable_elena_100kev_decelerator", "5.3 MeV p̄ Too Fast! Enable ELENA 100 keV Decelerator!", "5.3 MeV 反质子过快无法俘获！请启用 ELENA 100 keV 减速环！");
        pair("c18.nucleolab.status.c18_alpha_residual_gas_annihilated_hbar", "Warm Gas Annihilated H̄ Instantly! Enable 4 K UHV!", "残余气体瞬间湮灭反氢！请开启 4 K 超高真空系统！");
        pair("c18.nucleolab.status.c18_alpha_wall_annihilation_enable_ioffe", "H̄ Hit Metal Wall -> 511 keV Flash! Enable 1 T Ioffe Trap!", "反氢撞壁湮灭！请启用 1 T 约飞八极磁阱悬浮囚禁！");
        pair("c18.nucleolab.status.c18_alpha_g_antimatter_falls_down_verified", "ALPHA-g CONFIRMED: ANTIHYDROGEN FALLS DOWN (+0.78 g, NO ANTIGRAVITY)!", "ALPHA-g 实证通过：反氢向下坠落（+0.78 g，排除反重力）！");
        pair("c18.nucleolab.status.c18_alpha_1s2s_cpt_1e12_verified", "1S–2S 243 nm LASER LOCKED: H̄ MATCHES HYDROGEN TO 2×10⁻¹² (CPT)!", "243 nm 激光锁定：反氢光谱与普通氢在 2×10⁻¹² 精度完美一致！");

        // 2. LIGO GW170817 Kilonova Multimessenger Console
        pair("c18.nucleolab.gw.btn_event", "GW170817/SN87A", "千新星/SN1987A");
        pair("c18.nucleolab.gw.btn_seis", "Quad Suspens", "四级减震悬挂");
        pair("c18.nucleolab.gw.btn_sqz", "Quantum Sqz", "量子压缩光");
        pair("c18.nucleolab.gw.btn_ir", "IR Kilonova", "红外光谱联测");
        pair("c18.nucleolab.gw.btn_run", "Lock Event", "锁定多信使信号");
        pair("c18.nucleolab.gw.mode_bns", "Event: GW170817 Neutron-Star Merger (r-Process)", "事件：GW170817 双中子星并合千新星");
        pair("c18.nucleolab.gw.mode_sn", "Event: SN 1987A Supernova (⁵⁶Ni → ⁵⁶Co 77.2 d!)", "事件：SN 1987A 超新星 (⁵⁶Co 77.2 天光变！)");
        pair("c18.nucleolab.gw.strain_snr", "Strain 10^%s · SNR = %s σ", "应变灵敏度 10^%s · 信噪比 %s σ");
        pair("c18.nucleolab.gw.yield", "r-Proc Au: %s M⊕ · ⁵⁶Co t½ = %s d", "锻造黄金 %s 地球质量 · ⁵⁶Co %s 天");
        pair("c18.nucleolab.gw.plot_chirp", "LIGO Gravitational-Wave Inspiral Chirp h(t)", "LIGO 引力波旋进并合“啁啾”波形 h(t)");
        pair("c18.nucleolab.gw.plot_sn", "SN 1987A Exponential ⁵⁶Co Radioactive Tail", "SN 1987A ⁵⁶Co 放射性衰变指数光变曲线");
        pair("c18.nucleolab.gw.hint", "LIGO detects spacetime ripples of 10⁻²¹ (<1/10,000 proton width)! GW170817 proved neutron-star mergers forge Earth's Gold & Platinum via r-process, while ⁵⁶Co powers SN 1987A!", "LIGO 捕获 10⁻²¹ 时空涟漪（不到质子万分之一宽）！GW170817 证实双中子星并合靠 r-过程锻造地球金铂，而 ⁵⁶Co 77.2 天衰变点亮了 SN 1987A 超新星！");
        pair("c18.nucleolab.status.c18_gw_seismic_noise_enable_quad_suspension", "Seismic Tremors Drown Signal! Enable Quadruple Suspension!", "地面微震淹没引力波！请启用四级摆减震悬挂！");
        pair("c18.nucleolab.status.c18_gw_shot_noise_enable_quantum_squeezing", "Quantum Shot Noise Too High! Enable Squeezed Light Injection!", "光子散粒噪声过高！请启用量子压缩光注入降噪！");
        pair("c18.nucleolab.status.c18_gw_enable_ir_spectrograph_for_rprocess", "GW Locked — Enable Optical/IR Spectrograph for Kilonova & ⁵⁶Co!", "引力波已锁定 — 请开启红外光谱仪联测千新星与 ⁵⁶Co！");
        pair("c18.nucleolab.status.c18_gw170817_kilonova_rprocess_gold_locked", "GW170817 MULTIMESSENGER LOCKED! ~10 M⊕ r-PROCESS GOLD CONFIRMED!", "GW170817 多信使锁定！确证千新星 r-过程锻造 ~10 倍地球质量黄金！");
        pair("c18.nucleolab.status.c18_sn1987a_co56_77day_lightcurve_locked", "SN 1987A ⁵⁶Co (77.2 d) RADIOACTIVE LIGHT CURVE LOCKED!", "SN 1987A ⁵⁶Co（77.2 天半衰期）放射性核能光变曲线确证！");

        // 3. Borexino Solar Core pp-Chain & CNO Fusion Observatory
        pair("c18.nucleolab.solar.btn_temp", "Core 16 / 24 MK", "核温16/24MK");
        pair("c18.nucleolab.solar.btn_pure", "10⁻¹⁸ Radiopure", "超纯液闪降本底");
        pair("c18.nucleolab.solar.btn_cno", "C-12 Catalyst", "C-12催化循环");
        pair("c18.nucleolab.solar.btn_run", "Record ν Spectrum", "采集太阳中微子谱");
        pair("c18.nucleolab.solar.t_gamow", "Core T = %s MK · Gamow E_G = %s keV", "核心温度 %s MK · 伽莫夫峰 %s keV");
        pair("c18.nucleolab.solar.pp_cno", "pp-Chain %s%% · CNO Cycle %s%%", "pp 链占比 %s%% · CNO 循环 %s%%");
        pair("c18.nucleolab.solar.be7", "⁷Be 862 keV ν Flux: %s×10⁹ /cm²s", "⁷Be 862 keV 中微子通量：%s×10⁹");
        pair("c18.nucleolab.solar.plot_title", "Borexino Solar ν Spectrum (pp · ⁷Be · CNO)", "Borexino 太阳中微子能谱 (pp · ⁷Be · CNO)");
        pair("c18.nucleolab.solar.hint", "Quantum tunneling at the ~6 keV Gamow Peak lights the Sun! Our 16 MK Sun runs 99% on pp-chain (∝T⁴, sharp ⁷Be line), while massive 24 MK stars roar on CNO (∝T¹⁷)!", "量子隧穿伽莫夫峰（~6 keV）点燃恒星！16 MK 的太阳 99% 靠 pp 链（∝T⁴，含尖锐 ⁷Be 谱线），而 24 MK 大质量恒星由 CNO 催化循环（∝T¹⁷）主宰！");
        pair("c18.nucleolab.status.c18_solar_purify_scintillator_1e18_bg", "U/Th/Bi-210 Background Swamps Solar ν! Enable 10⁻¹⁸ Radiopure Scintillator!", "天然铀钍本底淹没太阳中微子！请启用 10⁻¹⁸ 超纯液闪提纯！");
        pair("c18.nucleolab.status.c18_solar_core_too_cold_raise_15mk", "Core Temperature Too Low for Sustained Hydrogen Fusion!", "恒星核心温度过低，尚不足以点燃持续氢聚变！");
        pair("c18.nucleolab.status.c18_solar_pp_only_add_cno_catalyst", "Pure pp-Chain Active! Add C-12 Catalyst to Enable CNO Cycle!", "纯 pp 链运行中！请加入碳-12 催化剂开启 CNO 催化循环！");
        pair("c18.nucleolab.status.c18_solar_massive_star_cno_t17_dominant", "MASSIVE STAR 24 MK: CNO CYCLE (∝T¹⁷) DOMINATES STELLAR FUSION!", "大质量恒星 24 MK 确证：CNO 催化循环（∝T¹⁷）主宰核聚变！");
        pair("c18.nucleolab.status.c18_solar_borexino_be7_and_cno_verified", "BOREXINO SOLAR CORE LOCKED: 99% pp-CHAIN, ⁷Be 862 keV & 1% CNO!", "Borexino 太阳核心确证：99% pp 链、⁷Be 862 keV 谱线与 1% CNO！");

        // 10 New Visible Vanilla Achievements (110 -> EXACT 120 Achievements!)
        ach("alpha_g_antimatter_falls_down", "ALPHA-g (2023): Antimatter Falls DOWN!", "Synthesize neutral antihydrogen in 1:1 CERN ALPHA-g and prove gravity pulls antimatter downward (+0.78 g)!", "ALPHA-g：反物质同样向下坠落！", "在 1:1 CERN ALPHA-g 合成中性反氢并实证反物质受重力向下坠落（+0.78 g）！");
        ach("antihydrogen_1s2s_cpt", "243 nm Antihydrogen 1S–2S CPT Mirror", "Measure the 1S–2S laser transition of antihydrogen matching Hydrogen to 2×10⁻¹²!", "243 nm 反氢 1S–2S CPT 镜像", "激光精密测量反氢 1S–2S 跃迁，在 2×10⁻¹² 精度验证正反物质 CPT 对称！");
        ach("antimatter_flask_guardian", "4 K Penning Antimatter Flask Keeper", "Inspect trapped antihydrogen vacuum health with the Portable Magnetic Antimatter Containment Flask!", "4 K 彭宁反物质储瓶守护者", "使用便携彭宁反物质储瓶巡检 10⁻¹⁴ mbar 超高真空磁悬浮安全状态！");
        ach("gw170817_kilonova_gold", "GW170817: Neutron Stars Forge Gold!", "Lock a 1:1 LIGO GW170817 chirp + IR kilonova confirming r-process synthesis of Gold & Platinum!", "GW170817：双中子星锻造宇宙黄金！", "在 1:1 LIGO 干涉仪锁定 GW170817 引力波啁啾与红外千新星 r-过程重元素爆发！");
        ach("sn1987a_co56_lightcurve", "SN 1987A: Powered by Cobalt-56 (77.2 d)", "Measure the 77.2-day radioactive supernova light-curve tail and unlock core nuclide Co-56!", "SN 1987A：钴-56 点亮超新星余晖", "测定 77.2 天超新星放射性衰变光变曲线并解锁核心核素 Co-56！");
        ach("borexino_be7_solar_pp", "Borexino: Real-Time Solar ⁷Be Neutrinos", "Detect real-time solar pp-chain and 862 keV ⁷Be neutrinos in a 1:1 Borexino dome (unlocking Be-7)!", "Borexino：实时捕捉太阳 ⁷Be 中微子", "在 1:1 Borexino 超纯液闪球中实时测得太阳 pp 链与 862 keV ⁷Be 中微子并解锁 Be-7！");
        ach("massive_star_cno_t17", "T¹⁷ Roar: Massive Star CNO Fusion", "Raise stellar core temperature to 24 MK to watch the CNO catalytic cycle overtake the pp-chain!", "T¹⁷ 狂飙：大质量恒星 CNO 聚变", "将恒星核心升温至 24 MK，亲见 CNO 催化循环凭借 T¹⁷ 标度超越 pp 链！");
        ach("nuclide_cartographer_70", "Grand Sovereign of All 70 Core Nuclides!", "Discover all 70 core nuclides spanning H-3, He-4, Be-7, Co-56, Ni-58, Al-26, Pu-244 & Cf-252!", "70 核心核素终极全谱系主宰！", "集齐涵盖 ⁷Be 与 ⁵⁶Co 在内的整整 70 种核心核素，点亮终极赛格雷图谱！");
        ach("monumental_30_architect", "Architect of 30 Monuments", "Use the Scale Inspector to verify 30 different complete monument designs.", "30 座大型装置建筑师", "用比例巡检仪验收 30 种不同的完整大型装置。");
        ach("cosmos_supreme_laureate_112", "NucleoLab 18.0 Grand Cosmos Laureate (20 Stages / 120 Achievements!)", "Complete ALL 112 guided experiments across 20 stages AND all 70 core nuclides — absolute pinnacle of nuclear science!", "核理视界 20 期 120 成就宇宙终极桂冠！", "通关全部 20 期 112 项引导实验与 70 种核心核素，登顶 120 项成就终极殿堂！");

        // 2 New Core Nuclides (68 -> EXACT 70!) + Stage 20 Label
        pair("guide.nucleolab.nuclide.be7", "Beryllium-7 · 53.22 d · Solar pp-II 862 keV Neutrino Line & Atmospheric Cosmic Tracer", "铍-7 · 53.22 天 · 太阳 pp-II 链 862 keV 单能中微子与大气宇宙线示踪核");
        pair("guide.nucleolab.nuclide.co56", "Cobalt-56 · 77.24 d · Radioactive Powerhouse of Type-Ia & SN 1987A Supernova Light Curves", "钴-56 · 77.24 天 · 驱动 Ia 型与 SN 1987A 超新星余晖的放射性核能引擎");
        pair("guide.nucleolab.stage20", "S20", "二十期");

        // Stage 20 Experiments (exp_109..exp_112 -> 112 TOTAL across 20 COMPLETE STAGES!) + 4 Encyclopedia Articles
        exp("exp_109_alpha_g_antimatter_gravity", "alpha_g_18",
                "ALPHA-g Antimatter Gravity & CPT", "CERN ALPHA-g 反氢重力与 CPT 镜像",
                "Synthesize neutral antihydrogen to prove antimatter falls DOWN (+0.78 g) AND match Hydrogen 1S–2S to 2×10⁻¹²!",
                "在 1:1 ALPHA-g 合成中性反氢，证明反物质受重力向下坠落并在 2×10⁻¹² 精度验证 1S–2S CPT 对称！",
                "Visit /nucleolab cosmos_antimatter_dome Left Wing (1:1 ALPHA-g Tower): enable ELENA 100 keV + 1 T Ioffe Trap + 4 K UHV, run Gravity Drop, then switch to 1S–2S Laser!",
                "前往 /nucleolab cosmos_antimatter_dome 左翼 1:1 ALPHA-g 塔：启用 ELENA 100 keV + 1 T 约飞磁阱 + 4 K 真空，先测重力自由落体再切 1S–2S 激光谱！",
                "Antimatter obeys Einstein's Weak Equivalence Principle (falling DOWN, not up!) and mirrors Hydrogen's quantum spectrum to 12 digits!",
                "反物质严格遵守爱因斯坦弱等效原理（向下而非向上坠落！），其量子光谱与普通氢在 12 位有效数字内完美镜像对称！",
                "CERN AD/ELENA & ALPHA-g: Weighing Neutral Antihydrogen", "CERN 反物质工厂：为中性反氢原子“称重”",
                "At CERN's Antimatter Factory, ELENA decelerates antiprotons to 100 keV before merging them with positrons inside a 4 K Penning-Malmberg trap to form neutral antihydrogen (H̄). In 2023, ALPHA-g released H̄ vertically inside a superconducting magnetic tower and found ~79% annihilated at the bottom (a_g = +0.75 ± 0.29 g), ruling out repulsive antigravity while 243 nm lasers confirmed CPT symmetry to 2×10⁻¹²!",
                "在欧洲核子研究中心反物质工厂，ELENA 将反质子减速至 100 keV 后与正电子合成为中性反氢并囚禁在 4 K 约飞磁阱中。2023 年 ALPHA-g 释放反氢自由落体，测得约 79% 落向塔底（+0.75 ± 0.29 g），正式排除反重力，同时 243 nm 激光在 2×10⁻¹² 精度确证 CPT 对称！",
                "Carry the Portable Antimatter Flask from the center barrel to monitor 10⁻¹⁴ mbar trap health!",
                "从中央补给桶取出《彭宁磁悬浮反物质储瓶》，随身巡检 10⁻¹⁴ mbar 超高真空囚禁状态！");
        exp("exp_110_gw170817_kilonova_and_sn1987a", "gw170817_18",
                "GW170817 Kilonova & SN 1987A", "GW170817 千新星黄金与 SN 1987A",
                "Lock BOTH a GW170817 neutron-star r-process kilonova AND the SN 1987A ⁵⁶Co 77.2-day light curve (unlocking Co-56)!",
                "在 1:1 LIGO 多信使观测台同时锁定 GW170817 千新星 r-过程锻金与 SN 1987A ⁵⁶Co 77.2 天光变曲线！",
                "At /nucleolab cosmos_antimatter_dome Center Wing (1:1 LIGO Arms): enable Quad Suspension + Quantum Squeezed Light + IR Spectrograph, lock GW170817, then switch to SN 1987A (unlocks Co-56)!",
                "前往 /nucleolab cosmos_antimatter_dome 中区 1:1 LIGO 干涉臂：启用四级减震 + 量子压缩光 + 红外光谱仪，先锁定 GW170817 再切换 SN 1987A（解锁 Co-56）！",
                "Every gold ring on Earth was forged by rapid neutron capture (r-process) inside colliding neutron stars, while ⁵⁶Ni → ⁵⁶Co powers supernovae!",
                "地球上每一枚金戒皆源自双中子星并合千新星的快中子俘获（r-过程），而 ⁵⁶Ni → ⁵⁶Co 衰变点亮了超新星百日余晖！",
                "Multimessenger Nuclear Astrophysics: GW170817 & SN 1987A", "多信使核天体物理：引力波千新星与超新星光变",
                "On August 17, 2017, LIGO/Virgo measured spacetime strain h ~ 10⁻²¹ from two merging neutron stars, followed 1.7 seconds later by a gamma-ray burst and a red lanthanide-rich kilonova glowing from radioactive r-process decay — forging ~10 Earth masses of gold and platinum! Meanwhile, SN 1987A's iconic 77.2-day exponential brightness fade directly proved ⁵⁶Co nuclear decay powers supernova remnants!",
                "2017 年 8 月 17 日，LIGO/Virgo 捕获双中子星并合的 10⁻²¹ 引力波啁啾，1.7 秒后伽马暴与富含镧系重元素的红色千新星相继闪耀，单次并合即锻造出约十倍地球质量的黄金与铂金！而 SN 1987A 标志性的 77.2 天指数光变衰减，直接印证了 ⁵⁶Co 核衰变供能！",
                "Try toggling off Quad Suspension or Squeezed Light to see how earth tremors & shot noise bury a 10⁻²¹ chirp!",
                "试试关闭四级减震或量子压缩光，直观对比地面微震与光子噪声如何瞬间淹没 10⁻²¹ 时空涟漪！");
        exp("exp_111_solar_core_pp_and_cno_fusion", "solar_core_18",
                "Solar Core pp-Chain & CNO Cycle", "太阳核心 pp 链与 CNO 循环中微子",
                "Detect our 16 MK Sun's ⁷Be pp-chain neutrinos (unlocking Be-7) AND crank a massive star to 24 MK for CNO T¹⁷ dominance!",
                "在 1:1 Borexino 球测得 16 MK 太阳 ⁷Be pp 链中微子（解锁 Be-7），再升温至 24 MK 见证大质量恒星 CNO 循环主宰！",
                "At /nucleolab cosmos_antimatter_dome Right Wing (1:1 Borexino Dome): enable 10⁻¹⁸ Radiopure Scintillator + C-12 Catalyst, record 16 MK Sun (pp 99% + Be-7!), then switch to 24 MK Massive Star (CNO >50%)!",
                "前往 /nucleolab cosmos_antimatter_dome 右翼 1:1 Borexino 球：启用 10⁻¹⁸ 超纯液闪 + 碳-12 催化剂，先测 16 MK 太阳（99% pp + ⁷Be！），再切至 24 MK 大质量恒星（CNO 超 50%）！",
                "Quantum tunneling at the ~6 keV Gamow peak lets stars shine for billions of years, while Borexino's real-time neutrinos peer straight into the solar core!",
                "~6 keV 伽莫夫峰量子隧穿让恒星平稳燃烧数十亿年，而 Borexino 实时中微子让我们得以直接透视太阳核心！",
                "How Stars Shine: Gamow Tunneling, pp-Chain (∝T⁴) & CNO Cycle (∝T¹⁷)", "恒星燃烧之谜：伽莫夫隧穿、pp 链与 CNO 催化循环",
                "Classical protons at 15.7 MK lack 100× the energy to climb the 1 MeV Coulomb barrier — only quantum tunneling through the ~6 keV Gamow Peak makes solar fusion possible! Borexino's 10⁻¹⁸ g/g radiopure scintillator measured pp, monoenergetic 862 keV ⁷Be, and (in 2020) the Sun's ~1% CNO neutrinos, confirming the T⁴ vs T¹⁷ stellar transition!",
                "15.7 MK 下经典质子动能连 1 MeV 库仑势垒的百分之一都不到，全靠 ~6 keV 伽莫夫峰量子隧穿才让太阳温柔燃烧！Borexino 借 10⁻¹⁸ g/g 超纯液闪实时测出 pp、862 keV 单能 ⁷Be 以及 2020 年历史性发现太阳 ~1% CNO 中微子，完美印证了 T⁴ 与 T¹⁷ 恒星核聚变机制！",
                "Unlocking Be-7 and Co-56 crowns NucleoLab's complete 70-nuclide core chart!",
                "解锁 ⁷Be 与 ⁵⁶Co 后，你已点亮《核理视界》全部 70 种核心核素完整图鉴！");
        exp("exp_112_cosmos_antimatter_grand_mastery", "cosmos_hall_18",
                "20-Stage · 120-Achievement Cosmos Crown!", "二十期 · 120 成就核理宇宙终极桂冠！",
                "Complete ALPHA-g (109), GW170817/SN 1987A (110), and Borexino Solar Core (111) to complete ALL 20 Stages (112 Experiments)!",
                "通关 ALPHA-g（109）、GW170817/SN 1987A（110）与太阳核心（111），圆满加冕 20 期 112 实验与 120 成就！",
                "Complete Experiments 109, 110, and 111 inside /nucleolab cosmos_antimatter_dome and audit any 1:1 Cosmos Monument with the Scale Inspector!",
                "在 /nucleolab cosmos_antimatter_dome 依次完成实验 109、110、111，并用 1:1 比例巡检仪验收任意终极宇宙实景设施！",
                "20 COMPLETE STAGES · 112 GUIDED EXPERIMENTS · 120 ACHIEVEMENTS · 100 QUIZ QUESTIONS · 70 CORE NUCLIDES · 30 TRUE 1:1 MONUMENTS!",
                "20 期全景长卷 · 112 项引导实验 · 120 枚原版成就 · 100 道双语考题 · 70 核心核素 · 30 座 1:1 巨型实景 —— 登峰造极！",
                "From Subatomic Quarks to Colliding Neutron Stars: The Unity of Nuclear Physics", "从夸克原子核到双中子星并合：核物理的大一统交响",
                "Across 20 stages, 112 hands-on experiments, 30 true 1:1 Steve-scale monuments, 70 core nuclides, 100 bilingual exam questions, and 120 achievements, NucleoLab unites microscopic quantum mechanics with human engineering and cosmic evolution — showing that the same nuclear laws power medical imaging, clean reactors, fusion tokamaks, our Sun, and gold-forging kilonovae!",
                "横跨二十期 112 项亲手实验、30 座 1:1 真实比例大科学实景、70 种核心核素、100 道双语真题与 120 枚荣誉成就，《核理视界》将微观量子力学、现代核工程与宇宙演化融为一体——从医院影像、安全核电与聚变装置，到太阳核心与锻造黄金的双中子星并合，尽在掌握！",
                "Thank you for completing the 20-Stage Grand Edition of NucleoLab / 核理视界!",
                "恭喜圆满走完《核理视界 / NucleoLab》二十期宇宙大满贯全程！");

        // Commands
        pair("command.nucleolab.cosmos_antimatter_dome",
                "Walkable 31×11×17 Cosmos, Antimatter & Multimessenger Dome built! Explore 1:1 CERN ALPHA-g Tower (left), 1:1 LIGO GW170817 Interferometer + 21-Mode Trophy & Flask Barrel (center), and 1:1 Borexino Solar Core Dome (right) at %s, %s, %s.",
                "31×11×17 宇宙核天体与反物质穹顶已建成！左翼 1:1 CERN ALPHA-g 反氢重力塔、中区 1:1 LIGO 引力波千新星干涉仪与 21 态奖杯/反物质储瓶桶、右翼 1:1 Borexino 太阳核心中微子球，中心位于 %s，%s，%s！");
        pair("command.nucleolab.demo_alpha_g_1to1",
                "ALPHA-g exhibit at %s, %s, %s. Compare the 3 m shaft with the enlarged vertical column.",
                "反氢重力塔位于 %s，%s，%s。将 3 米竖井参照件与放大塔架并排比较。");
        pair("command.nucleolab.demo_ligo_1to1", "Walkable 1:1 13×7×13 LIGO Laser Interferometer & GW170817 Kilonova Lab built at %s, %s, %s!", "1:1（13×7×13）LIGO 引力波干涉仪与千新星观测台已建于 %s，%s，%s！");
        pair("command.nucleolab.demo_solar_1to1", "Walkable 1:1 11×9×11 Borexino Solar Core pp/CNO Observatory built at %s, %s, %s!", "1:1（11×9×11）Borexino 太阳核心 pp/CNO 聚变中微子球已建于 %s，%s，%s！");
    }

    private void ach(String id, String enTitle, String enDesc, String zhTitle, String zhDesc) {
        pair("ach.nucleolab." + id + ".title", enTitle, zhTitle);
        pair("ach.nucleolab." + id + ".desc", enDesc, zhDesc);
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
