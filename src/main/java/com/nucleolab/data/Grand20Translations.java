package com.nucleolab.data;

import java.util.function.BiConsumer;

/**
 * Complete Bilingual (en_us / zh_cn) Strings for NucleoLab 20.0.0 — Grand 20.0 Sanctuary:
 *  - 22 Stages, 140 Visible Achievements, 120 Guided Experiments, 75 Core Nuclides (ge76, xe131, ca48),
 *    EXACT 36/36 True 1:1 Monuments (filling BlueprintView Pages 13-18 6x6 completely!), 27-Mode Trophy!
 *  - 1:1 11x9x11 LEGEND-1000 / CDEX-1T 0vbb Neutrinoless Double-Beta Ge-76 LAr Cryostat
 *  - 1:1 13x9x13 Deep-Space 1 MWe Nuclear Electric Propulsion (NEP) Xenon Hall/Ion Thruster Bay
 *  - 1:1 11x9x11 ITER 20 K Shattered-Pellet Disruption & Runaway-Electron Mitigation Bay (SPI)
 *  - Survival Nuclear Facility Diagnostics Survey Tablet
 */
final class Grand20Translations {
    private final boolean chinese;
    private final BiConsumer<String, String> add;

    Grand20Translations(boolean chinese, BiConsumer<String, String> add) {
        this.chinese = chinese;
        this.add = add;
    }

    private void pair(String key, String en, String zh) {
        add.accept(key, chinese ? zh : en);
    }

    void addAll() {
        // Items & Blocks
        pair("item.nucleolab.radiation_survey_tablet", "Nuclear Facility Diagnostics Survey Tablet", "核设施全景诊断巡检平板");
        pair("item.nucleolab.enriched_ge76_boule", "88% Enriched ⁷⁶Ge Ultra-Low-Background Boule", "88% 富集 ⁷⁶Ge 极低本底锗单晶棒");
        pair("block.nucleolab.enriched_ge76_cryostat", "1:1 LEGEND/CDEX ⁷⁶Ge Liquid-Argon Veto Cryostat", "1:1 LEGEND/CDEX ⁷⁶Ge 液氩反符合杜瓦壁");
        pair("block.nucleolab.xenon_hall_thruster_ring", "1:1 Deep-Space NEP Xenon Hall/Ion Thruster Ring", "1:1 深空核电推进氙离子/霍尔推力器环");
        pair("block.nucleolab.shattered_pellet_gun_wall", "1:1 ITER 20 K Shattered-Pellet Injector Wall (SPI)", "1:1 ITER 20 K 碎裂弹丸破裂缓解炮壁 (SPI)");
        pair("block.nucleolab.double_beta_console", "LEGEND-1000 / CDEX-1T 0νββ Cryostat Console", "LEGEND-1000 / CDEX-1T 无中微子双 β 衰变控制台");
        pair("block.nucleolab.nep_thruster_console", "1 MWe Nuclear Electric Propulsion (NEP) Console", "1 MWe 深空核电推进与离子推力器控制台");
        pair("block.nucleolab.disruption_spi_console", "ITER Shattered-Pellet Disruption (SPI) Console", "ITER 碎裂弹丸破裂缓解与逃逸电子抑制台");

        // Trophy Pedestal New Modes 24, 25, 26 (27 total!)
        pair("frontier.nucleolab.trophy.mode_24", "Hologram #25: LEGEND-1000 ⁷⁶Ge 0νββ LAr Cryostat", "全息纪念碑 #25：LEGEND-1000 ⁷⁶Ge 无中微子双 β 杜瓦");
        pair("frontier.nucleolab.trophy.mode_25", "Hologram #26: Deep-Space 1 MWe NEP Xenon Ion Thruster", "全息纪念碑 #26：1 MWe 深空核电推进氙离子推力器");
        pair("frontier.nucleolab.trophy.mode_26", "Hologram #27: ITER 20 K Shattered-Pellet Disruption Shield", "全息纪念碑 #27：ITER 20 K 碎裂弹丸破裂缓解盾");

        // BlueprintView Page 18 now holds ALL 6 monuments 31..36 cleanly!
        pair("ui2.nucleolab.mono.legend_ge76_1to1", "LEGEND-1000 ⁷⁶Ge 0νββ Cryostat", "LEGEND ⁷⁶Ge 无中微子双 β 杜瓦");
        pair("ui2.nucleolab.mono.nep_thruster_bay_1to1", "1 MWe NEP Xenon Ion Bay", "1 MWe 深空核电推进试验舱");
        pair("ui2.nucleolab.mono.spi_mitigator_1to1", "ITER SPI Disruption Mitigator", "ITER 碎裂弹丸破裂缓解炮");

        // Survival Nuclear Facility Diagnostics Survey Tablet
        pair("g20.nucleolab.tablet.tip", "Right-Click to run a chunk-safe ±16 m facility audit: counts nearby 1:1 Monument Consoles, NucleoLab Machines, and live µSv/h!", "右键执行 ±16 米区块安全核设施巡检：实时统计附近 1:1 巨型设施、运行机器数与环境剂量率 µSv/h！");
        pair("g20.nucleolab.tablet.read", "Facility Survey (±16 m): %s Monument Consoles · %s Active Machines · Ambient %s µSv/h", "核设施巡检平板（±16 m）：1:1 巨型主控台 %s 座 · 运行仪器 %s 台 · 环境剂量 %s µSv/h");

        // 1. LEGEND-1000 / CDEX-1T 0vbb Cryostat Console
        pair("g20.nucleolab.bb.btn_ge76", "88% ⁷⁶Ge / Nat", "88% ⁷⁶Ge/天然");
        pair("g20.nucleolab.bb.btn_deep", "2400 m CJPL", "2400米深地");
        pair("g20.nucleolab.bb.btn_lar", "LAr Veto", "液氩反符合");
        pair("g20.nucleolab.bb.btn_psd", "PSD Single-Site", "单点脉冲甄别");
        pair("g20.nucleolab.bb.btn_run", "Acquire 0νββ", "采集极低本底谱");
        pair("g20.nucleolab.bb.ge_enr", "Crystal: 88% Enriched ⁷⁶Ge (Q_ββ = 2,039 keV)", "晶体：88% 富集 ⁷⁶Ge（Q_ββ = 2,039 keV）");
        pair("g20.nucleolab.bb.ge_nat", "Crystal: Natural Ge (Only 7.8% ⁷⁶Ge)", "晶体：天然锗（仅含 7.8% ⁷⁶Ge）");
        pair("g20.nucleolab.bb.limit", "T½_0ν > 10^%s yr · m_ββ < %s meV", "半衰期下限 10^%s 年 · m_ββ < %s meV");
        pair("g20.nucleolab.bb.bg", "ROI Background: %s cts/(keV·kg·yr)", "ROI 本底指数：%s /keV·kg·年");
        pair("g20.nucleolab.bb.plot", "2νββ Continuum + 2,039 keV 0νββ ROI Peak", "2νββ 连续谱与 2,039 keV 0νββ 单能峰");
        pair("g20.nucleolab.bb.hint", "Finding a sharp 2,039 keV 0νββ peak in 88% ⁷⁶Ge would prove neutrinos are their own antiparticles (Majorana)! Requires 2400 m rock + LAr veto + PSD single-site cut!", "在 88% 富集 ⁷⁶Ge 中发现 2,039 keV 尖峰即可证伪轻子数守恒、证明中微子是马约拉纳费米子！须同开 2400 米深地 + 液氩反符合 + PSD 单点甄别！");
        pair("g20.nucleolab.status.cosmic_muon_flood", "Surface Cosmic Muons Swamp 2,039 keV ROI! Move to 2400 m Underground!", "地表宇宙线 μ 子淹没 2,039 keV 窗口！请启用 2400 米深地覆盖！");
        pair("g20.nucleolab.status.natural_ge_low_signal", "Natural Ge (7.8% ⁷⁶Ge) Too Weak! Enrich to 88% ⁷⁶Ge!", "天然锗仅含 7.8% ⁷⁶Ge 灵敏度不足！请富集至 88% ⁷⁶Ge！");
        pair("g20.nucleolab.status.external_gamma_leak", "External ²⁰⁸Tl/²¹⁴Bi Gammas Leak Into ROI! Enable Liquid-Argon Veto!", "外部 ²⁰⁸Tl/²¹⁴Bi 伽马渗入窗口！请开启液氩闪烁体反符合！");
        pair("g20.nucleolab.status.multisite_compton_bg", "Multi-Site Compton Scatters Mimic 0νββ! Enable PSD A/E Cut!", "多点康普顿散射伪装双 β 信号！请启用单点脉冲形状甄别 PSD！");
        pair("g20.nucleolab.status.legend_1e28_locked", "LEGEND/CDEX WORLD-CLASS: T½ > 10²⁸ YR & BG < 10⁻⁴ /keV·kg·yr!", "LEGEND/CDEX 世界纪录达标：T½ > 10²⁸ 年且本底 < 10⁻⁴！");

        // 2. 1 MWe Deep-Space NEP Xenon Hall/Ion Thruster Console
        pair("g20.nucleolab.nep.btn_engine", "Chem/Hall/Ion", "化学/霍尔/离子");
        pair("g20.nucleolab.nep.btn_temp", "Rad 450/900/1350", "散热450/900/1350K");
        pair("g20.nucleolab.nep.btn_xe", "¹³¹Xe Propellant", "¹³¹Xe 氙推进剂");
        pair("g20.nucleolab.nep.btn_nozzle", "Magnetic Nozzle", "磁喷嘴约束");
        pair("g20.nucleolab.nep.btn_run", "Test Fire NEP", "执行核电推进试车");
        pair("g20.nucleolab.nep.type.chemical_ref", "Reference: Chemical LOX/LH₂ (I_sp 450 s)", "参照：化学液氢液氧火箭（比冲 450 s）");
        pair("g20.nucleolab.nep.type.hall_xenon", "NEP: 1 MWe Xenon-131 Hall Thruster (3,200 s)", "核电推进：1 MWe 氙-131 霍尔推力器");
        pair("g20.nucleolab.nep.type.gridded_ion_xe", "NEP: 1 MWe Xenon-131 Gridded Ion (5,600 s)", "核电推进：1 MWe 氙-131 栅格离子发动机");
        pair("g20.nucleolab.nep.isp_pay", "I_sp %s s · Payload Fraction %s%%", "比冲 %s 秒 · 有效载荷比 %s%%");
        pair("g20.nucleolab.nep.rad", "Radiator %s K · Area %s m² (∝ T⁻⁴)", "散热翼 %s K · 面积 %s m² (∝ T⁻⁴)");
        pair("g20.nucleolab.nep.plot", "Tsiolkovsky Mass Fraction vs Δv (1–20 km/s)", "齐奥尔科夫斯基载荷比 vs 速度增量 Δv");
        pair("g20.nucleolab.nep.hint", "Nuclear Electric Propulsion turns 1 MWe fission power into 3,200–5,600 s Xe-131 ion thrust, delivering >50% payload to Jupiter while 900 K potassium heat pipes exploit T⁴ radiation!", "深空核电推进以 1 MWe 裂变堆驱动 3,200–5,600 s 高比冲氙离子束，将木星探测载荷比拉升至 >50%，900 K 钾热管借 T⁴ 定律大幅缩小辐射散热翼！");
        pair("g20.nucleolab.status.chemical_propellant_trap", "Chemical I_sp 450 s Burns 97% Mass on Fuel! Switch to Xe-131 Hall/Ion!", "化学比冲 450 s 耗去 97% 火箭质量！请切换 1 MWe 氙离子/霍尔推力器！");
        pair("g20.nucleolab.status.no_xenon_propellant", "No Ion Propellant! Open High-Purity ¹³¹Xe Gas Feed!", "缺少电离推进剂！请开启高纯 ¹³¹Xe 氙气供应阀！");
        pair("g20.nucleolab.status.radiator_alloy_melt", "1,350 K Melts Nb-1Zr Radiator Pipes! Lower Radiator to 900 K!", "1,350 K 超过散热管耐热极限！请将散热翼温控调至 900 K！");
        pair("g20.nucleolab.status.radiator_too_massive", "450 K Needs >2,000 m² Radiator (T⁴ Law)! Raise Radiator to 900 K!", "450 K 散热翼暴涨超 2,000 m²（T⁴ 定律）！请升温至 900 K！");
        pair("g20.nucleolab.status.plume_wall_erosion", "Unconfined Ion Plume Erodes Grid! Enable Magnetic Nozzle!", "发散离子羽流溅射侵蚀栅极！请开启磁喷嘴约束！");
        pair("g20.nucleolab.status.nep_jupiter_qualified", "NEP JUPITER QUALIFIED: >50% PAYLOAD & COMPACT 900 K RADIATOR!", "深空核电推进木星试车合格：载荷比 >50% 且 900 K 紧凑散热！");

        // 3. ITER 20 K Shattered-Pellet Disruption Mitigation (SPI) Console
        pair("g20.nucleolab.spi.btn_mode", "None/MGI/SPI", "无缓解/MGI/SPI");
        pair("g20.nucleolab.spi.btn_cryo", "20 K Pellet", "20K 冷冻弹丸");
        pair("g20.nucleolab.spi.btn_mix", "D₂ + Ne Mix", "D₂+Ne 混合配比");
        pair("g20.nucleolab.spi.btn_trig", "Fast Trigger", "毫秒级快触发");
        pair("g20.nucleolab.spi.btn_run", "Fire Mitigation", "执行破裂缓解测试");
        pair("g20.nucleolab.spi.mode.unmitigated", "System: UNMITIGATED 15 MA Disruption!", "方案：无缓解 15 MA 托卡马克大破裂！");
        pair("g20.nucleolab.spi.mode.massive_gas_mgi", "System: Massive Gas Injection (Edge Stopped)", "方案：大量气体注入 MGI（阻于边界）");
        pair("g20.nucleolab.spi.mode.shattered_pellet_spi", "System: 300 m/s Shattered-Pellet Injection (SPI)", "方案：300 m/s 碎裂弹丸核心注入 (SPI)");
        pair("g20.nucleolab.spi.re_rosen", "Runaway %s MA · n_e/n_crit = %s", "逃逸电子 %s MA · 罗森布鲁斯比 %s");
        pair("g20.nucleolab.spi.rad_force", "Radiated %s%% · Wall Force %s MN", "辐射散能 %s%% · 壳体电磁力 %s MN");
        pair("g20.nucleolab.spi.plot", "15 MA Current Quench & Runaway Plateau (0–40 ms)", "15 MA 电流猝灭与逃逸电子平台曲线 (0–40 ms)");
        pair("g20.nucleolab.spi.hint", "Unmitigated disruptions spawn >8 MA relativistic Runaway Electrons! Firing a 20 K D₂+Ne pellet shattered at 300 m/s penetrates to the core, crossing Rosenbluth density (n_e/n_crit > 1.2) to stop runaways!", "未缓解大破裂会催生超 8 MA 相对论逃逸电子击穿真空室！300 m/s 20 K 碎裂弹丸穿透至核心，越过罗森布鲁斯临界密度（>1.2）彻底扼杀逃逸雪崩！");
        pair("g20.nucleolab.status.trigger_missed_quench", "Missed 1 ms Thermal Quench Window! Arm Fast Trigger!", "错失 1 ms 热猝灭预警窗！请武装毫秒级快触发器！");
        pair("g20.nucleolab.status.runaway_wall_pierce", "DANGER: >9 MA RUNAWAY ELECTRON BEAM PIERCES VESSEL! Select SPI!", "严重危情：超 9 MA 逃逸电子束击穿第一壁！请切换 SPI 碎裂弹丸！");
        pair("g20.nucleolab.status.mgi_edge_stopped", "Slow MGI Gas Ionizes at Plasma Edge! Upgrade to 300 m/s SPI Shards!", "慢速 MGI 气体在边界即被电离阻挡！请升级 300 m/s SPI 碎裂弹丸！");
        pair("g20.nucleolab.status.pellet_not_frozen_20k", "Gas Not Frozen! Cool Barrel to 20 K Cryogenic Pellet!", "弹丸尚未冻结！请启用 20 K 低温冷冻弹丸制备！");
        pair("g20.nucleolab.status.pure_d2_low_radiation", "Pure D₂ Radiates Too Little! Add Neon Impurity Mix!", "纯氘辐射耗能不足！请加入氖气 (D₂+Ne) 混合辐射配比！");
        pair("g20.nucleolab.status.spi_disruption_safe", "ITER SPI PROTECTED: <0.1 MA RUNAWAYS & 94% UNIFORM RADIATION!", "ITER 碎裂弹丸保护成功：逃逸电流 <0.1 MA 且 94% 均匀辐射耗散！");

        // 10 New Visible Vanilla Achievements (130 -> EXACT 140 Achievements!)
        ach("legend_ge76_majorana", "LEGEND-1000: Hunting Majorana Neutrinos (10²⁸ yr)", "Lock a 1:1 ⁷⁶Ge LAr cryostat below 10⁻⁴ background with 2400 m rock + LAr veto + PSD (unlocks Ge-76 & Ca-48)!", "LEGEND-1000：搜寻马约拉纳中微子（10²⁸ 年）", "在 1:1 ⁷⁶Ge 液氩杜瓦集齐深地 + 液氩反符合 + PSD 达 <10⁻⁴ 本底（解锁 Ge-76 与 Ca-48）！");
        ach("cdex_lar_psd_zero_bg", "Zero-Background 2,039 keV ROI Guardian", "Verify a full 1:1 tonne-scale LEGEND/CDEX Ge-76 cryostat eliminating cosmic muons & Compton scatters!", "2,039 keV 零本底窗口守护者", "在完整 1:1 吨级 ⁷⁶Ge 杜瓦彻底消除宇宙线与康普顿散射本底！");
        ach("nep_jupiter_1mwe_hall", "1 MWe Nuclear Electric Propulsion to Jupiter", "Qualify a 1:1 Xenon-131 Hall/Ion thruster with a 900 K T⁴ radiator (>50% payload, unlocks Xe-131)!", "1 MWe 深空核电推进奔赴木星", "在 1:1 核电推进试验舱以 900 K 辐射散热与 ¹³¹Xe 推进剂实现 >50% 木星载荷比（解锁 Xe-131）！");
        ach("nep_gridded_ion_5600s", "5,600 s Gridded Ion Tsiolkovsky Triumph", "Qualify the ultra-high-I_sp 5,600 s Xenon-131 Gridded Ion engine beating chemical rockets by 10×!", "5,600 秒比冲栅格离子发动机胜利", "通过 5,600 秒高比冲 ¹³¹Xe 栅格离子试车，彻底打破化学火箭燃料质量魔咒！");
        ach("iter_spi_disruption_shield", "ITER 300 m/s Shattered-Pellet Shield", "Fire a 20 K cryogenic D₂+Ne shattered pellet to radiate 94% of a 15 MA tokamak disruption harmlessly!", "ITER 300 m/s 碎裂弹丸保护盾", "发射 20 K 低温 D₂+Ne 碎裂弹丸，将 15 MA 托卡马克破裂能量 94% 均匀辐射耗散！");
        ach("rosenbluth_runaway_killer", "Rosenbluth Critical Density: Runaway Killer", "Drive core density past n_e/n_crit > 1.2 in a 1:1 SPI bay to crush relativistic runaway electrons below 0.1 MA!", "越过罗森布鲁斯密度：终结逃逸电子", "在 1:1 SPI 炮室令核心密度越过临界值 1.2 倍，彻底熄灭相对论逃逸电子雪崩！");
        ach("facility_survey_tablet_auditor", "Campus-Wide Diagnostics Tablet Auditor", "Scan a live ±16 m nuclear facility campus with the Nuclear Facility Diagnostics Survey Tablet!", "核科学园区全景平板巡检官", "使用《核设施全景诊断巡检平板》完成 ±16 米园区设施与辐射剂量实测巡检！");
        ach("nuclide_cartographer_75", "Grand Sovereign of All 75 Core Nuclides!", "Discover ALL 75 core nuclides spanning H-3, He-4, Li-7, Ca-48, Ge-76, Xe-131, W-184 & Cf-252!", "75 核心核素全谱系终极宗师！", "点亮涵盖 ⁷⁶Ge、⁴⁸Ca 与 ¹³¹Xe 在内的整整 75 种核心核素完整赛格雷图谱！");
        ach("monumental_36_architect", "Architect of 36 Monuments", "Use the Scale Inspector to verify 36 different complete monument designs.", "36 座大型装置建筑师", "用比例巡检仪验收 36 种不同的完整大型装置。");
        ach("grand_sanctuary_120_laureate", "NucleoLab 20.0 Supreme 120-Experiment / 140-Achievement Laureate!", "Complete ALL 120 guided experiments across 22 stages AND all 75 core nuclides — ultimate mastery of NucleoLab!", "核理视界 20.0：120 实验 × 140 成就无上桂冠！", "通关全部 22 期整整 120 项引导实验与 75 种核心核素，登顶 140 项成就最高殿堂！");

        // 3 New Core Nuclides (72 -> EXACT 75!) + Stage 22 Label
        pair("guide.nucleolab.nuclide.ge76", "Germanium-76 · Primordial 2νββ (1.9×10²¹ a) · Flagship Majorana 0νββ Target (Q_ββ = 2,039 keV)", "锗-76 · 极长寿命双 β 核（1.9×10²¹ 年）· LEGEND/CDEX 搜寻 2,039 keV 无中微子双 β 衰变旗舰靶核");
        pair("guide.nucleolab.nuclide.xe131", "Xenon-131 · Stable (21.2% nat) · Heavy Inert Propellant for Deep-Space Hall & Gridded Ion Thrusters", "氙-131 · 稳定核 · 深空 1 MWe 核电推进霍尔与栅格离子发动机重惰性推进剂");
        pair("guide.nucleolab.nuclide.ca48", "Calcium-48 · Doubly-Magic (Z=20, N=28) · Neutron-Rich Projectile for Synthesizing Superheavy Elements Z=114–118", "钙-48 · 双幻数富中子稳定核（Z=20, N=28）· 合成 114–118 号超重元素岛的黄金炮弹核");
        pair("guide.nucleolab.stage22", "S22", "二十二期");

        // Stage 22 Experiments (exp_117..exp_120 -> EXACT 120 GUIDED EXPERIMENTS across 22 STAGES!)
        exp("exp_117_legend_ge76_double_beta", "legend_20",
                "LEGEND-1000 ⁷⁶Ge 0νββ Cryostat", "LEGEND-1000 ⁷⁶Ge 无中微子双 β 杜瓦",
                "Push a 1:1 ⁷⁶Ge LAr cryostat past T½ > 10²⁸ yr (<10⁻⁴ bg) using 88% ⁷⁶Ge + 2400 m rock + LAr veto + PSD (unlocks Ge-76 & Ca-48)!",
                "在 1:1 ⁷⁶Ge 液氩杜瓦集齐 88% 富集、2400 米深地、液氩反符合与 PSD 达 T½ > 10²⁸ 年（解锁 Ge-76 与 Ca-48）！",
                "Visit /nucleolab grand_20_sanctuary Left Wing: enable 88% ⁷⁶Ge + 2400 m CJPL + LAr Veto + PSD Single-Site Cut, then click Acquire 0νββ!",
                "前往 /nucleolab grand_20_sanctuary 左翼：开启 88% ⁷⁶Ge + 2400 米深地 + 液氩反符合 + 单点 PSD 甄别，点击采集极低本底谱！",
                "Observing a razor-sharp 2,039 keV 0νββ line would solve why matter survived antimatter in the early universe!",
                "若在 2,039 keV 测得尖锐 0νββ 单能峰，即可揭示宇宙正反物质不对称与中微子质量之谜！",
                "Neutrinoless Double-Beta Decay (0νββ): Are Neutrinos Majorana Particles?", "无中微子双 β 衰变：中微子是自己的反粒子吗？",
                "Normal double-beta decay (2νββ) emits two electrons and two antineutrinos, producing a broad continuum below Q_ββ = 2,039 keV in ⁷⁶Ge. If neutrinos are Majorana particles (their own antiparticles), the two neutrinos annihilate virtually and the electrons carry the ENTIRE 2,039 keV energy — a razor-sharp peak! Experiments like LEGEND-1000 and China's CDEX-1T at 2,400 m Jinping immerse enriched ⁷⁶Ge in Liquid Argon with PSD pulse-shape cuts to hunt half-lives beyond 10²⁸ years!",
                "标准双 β 衰变释放两电子两反中微子，电子总能呈连续谱；而若中微子即自身反粒子（马约拉纳费米子），中微子内部湮灭，两电子独享全部 2,039 keV 能量形成尖峰！LEGEND-1000 与锦屏 2400 米 CDEX-1T 将 88% 富集 ⁷⁶Ge 浸入液氩反符合并结合单点 PSD 甄别，向 10²⁸ 年极限发起冲刺！",
                "Both ⁷⁶Ge and doubly-magic ⁴⁸Ca are celebrated 0νββ isotopes — unlocking both brings you to 74/75 core nuclides!",
                "⁷⁶Ge 与双幻 ⁴⁸Ca 皆是著名双 β 候选核，解锁后即可逼近 75 核心核素满图鉴！");
        exp("exp_118_nep_xenon_ion_propulsion", "nep_20",
                "1 MWe Deep-Space NEP Ion Bay", "1 MWe 深空核电推进氙离子舱",
                "Compare Chemical 450 s vs 5,600 s ¹³¹Xe Gridded Ion thrust and optimize the 900 K T⁴ radiator for >50% Jupiter payload (unlocks Xe-131)!",
                "对比 450 s 化学火箭与 5,600 s ¹³¹Xe 栅格离子发动机，优化 900 K T⁴ 散热翼实现 >50% 木星载荷比（解锁 Xe-131）！",
                "At /nucleolab grand_20_sanctuary Center Wing: select Gridded Ion (5,600 s) + 900 K Radiator + ¹³¹Xe Feed + Magnetic Nozzle, then click Test Fire NEP!",
                "前往 /nucleolab grand_20_sanctuary 中区：选定 5,600 s 栅格离子发动机 + 900 K 散热翼 + ¹³¹Xe 供给 + 磁喷嘴，执行核电推进试车！",
                "High-I_sp nuclear electric propulsion conquers Tsiolkovsky's exponential tyranny while T⁴ thermal physics governs spacecraft radiator size!",
                "高比冲核电推进打破齐奥尔科夫斯基指数魔咒，而斯特藩-玻尔兹曼 T⁴ 定律精确决定了深空散热翼尺幅！",
                "Deep-Space Nuclear Electric Propulsion: Tsiolkovsky & Stefan-Boltzmann T⁴", "深空核电推进：齐奥尔科夫斯基方程与 T⁴ 辐射散热",
                "To deliver a heavy orbiter across Δv = 15 km/s to Jupiter, a 450 s chemical rocket expends 97% of its launch mass as propellant. A 1 MWe fast reactor driving 5,600 s Xenon-131 gridded ion thrusters cuts propellant below 25%! Because vacuum allows no convection, waste heat must radiate as P = εσAT⁴: operating potassium heat pipes at 900 K instead of 450 K shrinks radiator area by 16× (2⁴)!",
                "完成 15 km/s 木星轨道转移时，450 s 化学火箭需消耗 97% 质量作燃料；而 1 MWe 快堆驱动 5,600 s 氙-131 离子推力器将燃料占比压至 25% 以下！太空中唯一散热方式是热辐射 P = εσAT⁴，将散热翼从 450 K 提至 900 K 即可令散热面积暴缩 16 倍！",
                "Try switching the radiator to 450 K or 1,350 K to see the exact T⁴ mass vs alloy-melting tradeoff!",
                "试试切换 450 K（面积暴涨）与 1,350 K（管壁熔损），直观体悟深空核反应堆的热力工程平衡！");
        exp("exp_119_iter_spi_disruption_shield", "spi_20",
                "ITER SPI Disruption & Runaway Shield", "ITER 碎裂弹丸破裂缓解与逃逸电子盾",
                "Mitigate a 15 MA tokamak disruption via 300 m/s 20 K D₂+Ne Shattered-Pellet Injection crossing Rosenbluth density (n_e/n_crit > 1.2)!",
                "以 300 m/s 20 K D₂+Ne 碎裂弹丸缓解 15 MA 托卡马克大破裂，越过罗森布鲁斯临界密度彻底扼杀逃逸电子！",
                "At /nucleolab grand_20_sanctuary Right Wing: select SPI (300 m/s) + 20 K Frozen Pellet + D₂+Ne Mix + Fast Trigger, then click Fire Mitigation!",
                "前往 /nucleolab grand_20_sanctuary 右翼：选定 SPI 碎裂弹丸 + 20 K 冷冻弹丸 + D₂+Ne 配比 + 毫秒快触发，点击执行破裂缓解测试！",
                "Shattered cryogenic pellets penetrate where slow gas fails, safely dissipating 350 MJ of magnetic energy in milliseconds without runaway damage!",
                "高速碎裂低温弹丸穿透慢气体止步的边界，在毫秒内将 350 MJ 磁能均匀辐射耗散，彻底护住第一壁！",
                "Tokamak Safety Engineering: Shattered-Pellet Injection & Runaway Electrons", "托卡马克安全工程：碎裂弹丸注入与相对论逃逸电子抑制",
                "When a 15 MA burning tokamak disrupts, the collapsing current induces a huge toroidal electric field that can accelerate an avalanche of 15 MeV relativistic runaway electrons capable of melting vacuum-vessel cooling pipes. ITER's Shattered-Pellet Injector (SPI) fires 20 K frozen D₂+Ne pellets at 300 m/s into a bent shatter tube, spraying core-penetrating shards that radiate 94% of energy evenly and raise electron density above the Rosenbluth avalanche threshold!",
                "15 MA 燃烧等离子体突发破裂时，感生强环向电场会催生 15 MeV 相对论逃逸电子雪崩，足以击穿真空室水冷管！ITER 碎裂弹丸注入系统将 20 K 冷冻 D₂+Ne 弹丸以 300 m/s 撞碎射入核心，均匀辐射 94% 能量并将电子密度推越罗森布鲁斯阈值，令逃逸电子雪崩彻底归零！",
                "Compare Unmitigated, MGI Gas, and SPI on the 0–40 ms quench plot to see the runaway plateau vanish!",
                "在 0–40 ms 猝灭图上对比无缓解、MGI 气体与 SPI 碎裂弹丸，亲眼见证逃逸电流平台彻底消失！");
        exp("exp_120_grand_sanctuary_mastery", "grand_20_crown",
                "22-Stage · 120-Exp · 140-Ach Grand Crown!", "二十二期 · 120 实验 · 140 成就终极满贯！",
                "Complete LEGEND 0νββ (117), NEP Ion Propulsion (118), and ITER SPI (119) to conquer ALL 120 Experiments & 36 True 1:1 Monuments!",
                "通关 LEGEND 双 β（117）、深空核电推进（118）与 ITER SPI（119），圆满登顶整整 120 项实验与 36 座 1:1 巨型实景！",
                "Complete Experiments 117, 118, and 119 inside /nucleolab grand_20_sanctuary, scan the campus with the Survey Tablet, and audit any 1:1 monument!",
                "在 /nucleolab grand_20_sanctuary 完成实验 117、118、119，用全景巡检平板扫描园区并用 1:1 巡检仪验收巨型装置！",
                "22 STAGES · 120 EXPERIMENTS · 140 ACHIEVEMENTS · 100 QUIZ QUESTIONS · 75 CORE NUCLIDES · 36 TRUE 1:1 MONUMENTS (EXACT 6×6 ATLAS)!",
                "22 期宏伟全卷 · 120 项引导实验 · 140 枚原版成就 · 100 道考题 · 75 核心核素 · 36 座 1:1 巨型实景（蓝图 6×6 满页）—— 无上大满贯！",
                "NucleoLab 20.0 Grand Sanctuary: From Background Radiation to the Frontiers of Physics", "《核理视界 20.0》终极殿堂：从天然本底到人类核科学最前沿",
                "Across 22 complete stages, 120 hands-on guided experiments, 140 vanilla achievements, 75 core nuclides, 100 bilingual exam questions, 22/22 radiation detectors, 13/13 fission reactors, 10/10 fusion facilities, and 36 true 1:1 Steve-scale monumental architectures documented across Pages 13–18 of the Lab Notebook, NucleoLab stands as a complete playable interactive museum of nuclear physics and nuclear engineering!",
                "纵览二十二期整整 120 项亲手实验、140 枚原版成就、75 种核心核素、100 道双语考题、22/22 辐射探测器、13/13 核裂变堆、10/10 聚变装置以及《实验手札》第 13–18 页完整收录的 36 座 1:1 真实比例巨型设施，《核理视界》已成为一座可自由探索的现代核物理与核工程交互式科学殿堂！",
                "Open Lab Notebook -> Blueprints Pages 13–18 to browse all 36/36 true 1:1 monuments in a complete 6×6 grid!",
                "打开《实验手札》→ 蓝图第 13–18 页，即可满页浏览全部 36/36 座 1:1 真实比例巨型大科学建筑！");

        // Commands
        pair("command.nucleolab.grand_20_sanctuary",
                "Walkable 31×11×17 Grand 20.0 Nuclear Science Sanctuary built! Explore 1:1 LEGEND-1000 ⁷⁶Ge 0νββ Cryostat (left), 1:1 Deep-Space 1 MWe NEP Xenon Ion Bay + 27-Mode Trophy & Survey Tablet Barrel (center), and 1:1 ITER 20 K SPI Disruption Mitigator (right) at %s, %s, %s.",
                "31×11×17 《核理视界 20.0》终极核科学圣殿已建成！左翼 1:1 LEGEND-1000 ⁷⁶Ge 无中微子双 β 杜瓦、中区 1:1 1 MWe 深空核电推进氙离子舱与 27 态奖杯/巡检平板桶、右翼 1:1 ITER 20 K 碎裂弹丸破裂缓解炮，中心位于 %s，%s，%s！");
        pair("command.nucleolab.demo_legend_ge76_1to1", "Walkable 1:1 11×9×11 LEGEND-1000 / CDEX-1T ⁷⁶Ge 0νββ LAr Cryostat built at %s, %s, %s!", "1:1（11×9×11）LEGEND-1000 / CDEX-1T ⁷⁶Ge 无中微子双 β 液氩杜瓦已建于 %s，%s，%s！");
        pair("command.nucleolab.demo_nep_thruster_1to1", "Walkable 1:1 13×9×13 Deep-Space 1 MWe NEP Xenon Hall/Ion Thruster Bay built at %s, %s, %s!", "1:1（13×9×13）1 MWe 深空核电推进氙离子推力器舱已建于 %s，%s，%s！");
        pair("command.nucleolab.demo_spi_mitigator_1to1", "Classroom SPI at %s, %s, %s. Torus compressed, tubes and pellets enlarged. See /nucleolab scale spi_mitigator for the elevated rack.", "课堂碎丸注入器位于 %s，%s，%s。主环压缩，管道与弹丸放大。高架注入台见 /nucleolab scale spi_mitigator。");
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
