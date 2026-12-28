package com.nucleolab.data;

import java.util.function.BiConsumer;

/**
 * Complete Bilingual (en_us / zh_cn) Strings for NucleoLab 16.0.0 — Nuclear History, Natural Reactors & Deep-Time AMS:
 *  - 100/100 Visible Vanilla Achievements, 104 Guided Experiments (Stage 18), 66 Core Nuclides (al26, pu244), 90 Quiz Qs!
 *  - 1:1 11x9x11 Oklo (Gabon, 1.7 Ga) Natural Nuclear Fission Reactor
 *  - 1:1 13x9x13 Chicago Pile-1 (Dec 2, 1942) Historic Graphite-Uranium Pile
 *  - 1:1 11x7x9 5 MV Tandem Accelerator Mass Spectrometry (AMS) Facility
 *  - Survival Oklo Geochronology Rock Hammer + 15-Mode Trophy Pedestal Holograms!
 */
final class HistoryTranslations {
    private final boolean chinese;
    private final BiConsumer<String, String> add;

    HistoryTranslations(boolean chinese, BiConsumer<String, String> add) {
        this.chinese = chinese;
        this.add = add;
    }

    private void pair(String key, String en, String zh) {
        add.accept(key, chinese ? zh : en);
    }

    void addAll() {
        // Items & Blocks
        pair("item.nucleolab.oklo_geochron_hammer", "Geochronology & Oklo Field Rock Hammer", "地质测年与奥克洛天然堆地质锤");
        pair("item.nucleolab.gabon_uraninite_core", "Gabon Francevillian Uraninite Drill Core", "加蓬奥克洛沥青铀矿地质钻芯");
        pair("block.nucleolab.oklo_sandstone_matrix", "1:1 Oklo Uraninite-Bearing Sandstone Matrix", "1:1 奥克洛含铀古砂岩粘土基质");
        pair("block.nucleolab.cp1_graphite_brick", "1:1 Ultra-Pure AGOT Nuclear Graphite Brick", "1:1 芝加哥一号堆超纯 AGOT 石墨砖");
        pair("block.nucleolab.ams_magnet_yoke", "1:1 5 MV Tandem AMS 90° Analyzing Magnet Yoke", "1:1 5 MV 串列加速器质谱 90° 分析磁铁");
        pair("block.nucleolab.oklo_natural_reactor_console", "Oklo 1.7 Ga Natural Fission Reactor Console", "奥克洛 17 亿年前天然核反应堆控制台");
        pair("block.nucleolab.cp1_historic_pile_console", "Chicago Pile-1 (1942) Historic Reactor Console", "芝加哥一号堆 (CP-1, 1942) 历史控制台");
        pair("block.nucleolab.ams_spectrometer_console", "5 MV Tandem AMS Ultratrace Spectrometer", "5 MV 串列加速器质谱仪 (AMS) 主控台");

        // Trophy Pedestal New Modes 12, 13, 14 (15 total!)
        pair("frontier.nucleolab.trophy.mode_12", "Hologram #13: 1.7 Ga Oklo Gabon Natural Fission Geyser Core", "全息纪念碑 #13：17 亿年前加蓬奥克洛天然核反应堆");
        pair("frontier.nucleolab.trophy.mode_13", "Hologram #14: 1942 Chicago Pile-1 Oblate Graphite Pile", "全息纪念碑 #14：1942 芝加哥一号堆 (CP-1) 石墨扁球堆");
        pair("frontier.nucleolab.trophy.mode_14", "Hologram #15: 5 MV Tandem AMS 90° Analyzing Magnet", "全息纪念碑 #15：5 MV 串列加速器质谱仪 (AMS) 磁分析系统");

        // Survival Geochronology Hammer
        pair("h16.nucleolab.hammer.tip", "Right-Click sandstone, granite, deepslate, or Oklo matrix to compute geological era (Ga) and natural U-235 enrichment!", "右键敲击砂岩、花岗岩、深板岩或奥克洛矿脉，现场推算地质年代 (Ga) 与当时天然 ²³⁵U 丰度！");
        pair("h16.nucleolab.hammer.critical_era", "Geochron Assay: ~%s Ga ago → Natural ²³⁵U was %s%% (≥3%%! Light-water natural fission POSSIBLE like Oklo!)", "地质测年：约 %s 亿年前 → 当时天然 ²³⁵U 丰度高达 %s%%（≥3%%！可如奥克洛般在地下水中自然临界！）");
        pair("h16.nucleolab.hammer.modern_era", "Geochron Assay: ~%s Ga ago → Natural ²³⁵U = %s%% (<2.8%%; light-water natural fission IMPOSSIBLE today!)", "地质测年：约 %s 亿年前 → 天然 ²³⁵U 丰度仅 %s%%（低于 2.8%%，当今天然铀无法在轻水中自然临界！）");

        // 1. Oklo Natural Reactor Screen
        pair("h16.nucleolab.oklo.btn_era", "Era 1.7 / 0 Ga", "年代 17亿/现代");
        pair("h16.nucleolab.oklo.btn_h2o", "Groundwater", "地下水慢化");
        pair("h16.nucleolab.oklo.btn_clay", "Clay Seal", "粘土岩封存");
        pair("h16.nucleolab.oklo.btn_run", "Run Oklo Cycle", "模拟天然脉动");
        pair("h16.nucleolab.oklo.era_enr", "Epoch: %s Ga · Nat ²³⁵U = %s%%", "地质年代：%s Ga · 天然 ²³⁵U = %s%%");
        pair("h16.nucleolab.oklo.keff_pwr", "k_eff = %s · Natural Power %s kW", "有效增殖 k_eff = %s · 天然功率 %s kW");
        pair("h16.nucleolab.oklo.nd_mig", "¹⁴²Nd = %s%% · Waste Drift %s m", "¹⁴²Nd 占比 %s%% · 核素迁移 %s 米");
        pair("h16.nucleolab.oklo.pulse_title", "Oklo Natural Geyser Cycle (30m ON / 150m OFF)", "奥克洛天然间歇泉脉冲（30分临界/150分冷却）");
        pair("h16.nucleolab.oklo.hint", "1.7 Ga ago U-235 was 3.11% (same as PWR fuel!). Groundwater moderated fission, boiled dry to shut itself off, and clay kept nuclear waste within <10 m for 1.7 billion years!", "17 亿年前天然 ²³⁵U 丰度达 3.11%（媲美现代压水堆！）。地下水慢化达临界后沸腾蒸发自动停堆，而粘土矿层将裂变产物锁在 10 米内长达 17 亿年！");
        pair("h16.nucleolab.status.h16_oklo_dry_sandstone_boiled_shut", "Groundwater Boiled Dry -> Zero Moderation -> Self-Shutdown!", "地下水沸腾蒸干 → 丧失慢化 → 天然负空泡反馈自动停堆！");
        pair("h16.nucleolab.status.h16_oklo_present_day_072pct_subcritical", "Today's 0.72% U-235 Cannot Go Critical in Light Water! Switch to 1.7 Ga!", "现代 0.72% 天然铀无法在轻水中临界！请切回 17 亿年前 (1.7 Ga)！");
        pair("h16.nucleolab.status.h16_oklo_critical_seal_clay_matrix", "Natural Criticality Reached! Enable Gabon Clay Seal to Retain Waste!", "天然裂变已达临界！请启用加蓬粘土岩封层锁固裂变核素！");
        pair("h16.nucleolab.status.h16_oklo_1_7ga_geyser_reactor_sustained", "OKLO 1.7 Ga NATURAL GEYSER REACTOR & CLAY CONTAINMENT VERIFIED!", "加蓬奥克洛 17 亿年前天然核反应堆间歇脉动与粘土锁固验证成功！");

        // 2. Chicago Pile-1 (1942) Screen
        pair("h16.nucleolab.cp1.btn_graphite", "AGOT / Impure", "AGOT/含硼石墨");
        pair("h16.nucleolab.cp1.btn_rod", "Pull Cd Rod", "抽出镉控制棒");
        pair("h16.nucleolab.cp1.btn_scram", "SCRAM Axe!", "斧砍SCRAM绳!");
        pair("h16.nucleolab.cp1.btn_run", "Log BF₃ Chart", "记录BF₃纸带");
        pair("h16.nucleolab.cp1.agot_pure", "Graphite: Szilard Ultra-Pure AGOT (4.5 mb)", "石墨：西拉德超纯无硼 AGOT（4.5 mb）");
        pair("h16.nucleolab.cp1.boron_impure", "Graphite: Boron-Impure (15 mb -> Poison!)", "石墨：普通含硼工业石墨（15 mb 毒害！）");
        pair("h16.nucleolab.cp1.keff_rod", "k_eff = %s · Cd Rod Out %s cm", "k_eff = %s · 镉棒抽出 %s cm");
        pair("h16.nucleolab.cp1.period_pwr", "Period T = %s s · Power %s W", "堆周期 T = %s 秒 · 功率 %s W");
        pair("h16.nucleolab.cp1.chart_title", "Dec 2, 1942 BF₃ Neutron Strip Chart", "1942年12月2日 BF₃ 中子计数纸带记录");
        pair("h16.nucleolab.cp1.hint", "On Dec 2, 1942, Fermi & Szilard achieved humanity's first self-sustaining chain reaction (0.5 W) using boron-free AGOT graphite, delayed-neutron ~60 s control, and Norman Hilberry's SCRAM axe!", "1942年12月2日，费米与西拉德借无硼 AGOT 石墨与缓发中子 60 秒平稳周期实现人类首次自持链式反应（0.5 W），并首创“安全控制棒斧手”SCRAM 停堆！");
        pair("h16.nucleolab.status.h16_cp1_scram_axe_rope_dropped_rod", "SCRAM AXE CUT ROPE! Gravity-Dropped Cadmium Rod -> Subcritical Safe!", "SCRAM 斧断悬绳！镉安全棒靠重力瞬间落堆停堆！");
        pair("h16.nucleolab.status.h16_cp1_boron_graphite_poisoned_subcritical", "Boron-Contaminated Graphite Absorbs Neutrons (k < 0.95)! Use AGOT!", "含硼杂质石墨强烈吸收热中子（k<0.95）！请换超纯 AGOT 石墨！");
        pair("h16.nucleolab.status.h16_cp1_withdraw_cadmium_rod_to_critical", "Subcritical Plateau — Withdraw Cadmium Vernier Rod to ≥260 cm!", "尚处次临界平台 —— 请将镉控制棒逐步抽出至 ≥260 cm！");
        pair("h16.nucleolab.status.h16_cp1_dec2_1942_first_chain_reaction", "DEC 2, 1942: SELF-SUSTAINING CHAIN REACTION (k=1.0006, 0.5 W)!", "1942年12月2日：人类首次可控自持核链式反应达成（0.5 W）！");

        // 3. 5 MV Tandem AMS Screen
        pair("h16.nucleolab.ams.btn_iso", "Cycle Isotope", "切换超痕核素");
        pair("h16.nucleolab.ams.btn_neg", "Cs⁻ / Pos Ion", "负离子/正源");
        pair("h16.nucleolab.ams.btn_mv", "5 MV / 2 MV", "端压 5/2 MV");
        pair("h16.nucleolab.ams.btn_strip", "Ar Stripper", "氩气剥离器");
        pair("h16.nucleolab.ams.btn_bragg", "ΔE-E Bragg", "ΔE-E布拉格室");
        pair("h16.nucleolab.ams.btn_run", "Run AMS Scan", "启动AMS分析");
        pair("h16.nucleolab.ams.iso_c14", "Target: ¹⁴C Radiocarbon (Kills ¹⁴N⁻!)", "目标：¹⁴C 考古测年（源头消灭 ¹⁴N⁻！）");
        pair("h16.nucleolab.ams.iso_al26", "Target: ²⁶Al Solar Heating (Kills ²⁶Mg⁻!)", "目标：²⁶Al 早期太阳系热源（消灭 ²⁶Mg⁻！）");
        pair("h16.nucleolab.ams.iso_pu244", "Target: ²⁴⁴Pu Deep-Sea Kilonova (10⁻¹⁵!)", "目标：²⁴⁴Pu 深海千新星超痕示踪（10⁻¹⁵！）");
        pair("h16.nucleolab.ams.energy_rej", "E = %s MeV · Isobar Reject 10^%s", "束能 %s MeV · 同量异位素抑制 10^%s");
        pair("h16.nucleolab.ams.speedup", "Ratio %s · %s× vs Decay Count", "丰度比 %s · 比衰变计数快 %s 倍");
        pair("h16.nucleolab.ams.bragg_title", "ΔE-E Bragg Chamber Z-Separation", "ΔE-E 布拉格电离室核电荷 Z 鉴别谱");
        pair("h16.nucleolab.ams.hint", "AMS counts rare atoms directly (10⁶× faster than waiting for decay!): Cs⁺ negative ions kill unstable ¹⁴N⁻/²⁶Mg⁻, 5 MV stripping explodes ¹³CH molecules, and Bragg ΔE-E locks 10⁻¹⁵ sensitivity!", "AMS 直接逐个计数稀有原子（比等衰变快百万倍！）：负离子源靠 ¹⁴N⁻/²⁶Mg⁻ 不稳定消除干扰，5 MV 剥离库仑炸碎分子同量异位素，布拉格室达 10⁻¹⁵ 灵敏度！");
        pair("h16.nucleolab.status.h16_ams_positive_source_swamped_by_isobar", "Positive Ion Source Swamped 10¹²× by Stable Isobars! Switch to Cs⁻!", "正离子源被海量稳定同量异位素淹没！请切 Cs⁺ 负离子溅射源！");
        pair("h16.nucleolab.status.h16_ams_raise_5mv_stripper_shatter_molecules", "Molecular Isobars (¹³CH/¹²CH₂) Survive! Enable 5 MV + Ar Stripper!", "分子同量异位素尚未碎裂！请升至 5 MV 并开启氩气剥离器！");
        pair("h16.nucleolab.status.h16_ams_enable_bragg_deltae_detector", "Enable ΔE-E Bragg Ionization Detector for Atomic-Number Z Gate!", "请开启终端 ΔE-E 布拉格气体电离室以甄别原子序数 Z！");
        pair("h16.nucleolab.status.h16_ams_c14_ultratrace_1e12_locked", "AMS ¹⁴C/¹²C LOCKED AT 10⁻¹² (MILLIGRAM SAMPLE IN MINUTES)!", "AMS ¹⁴C/¹²C 锁定 10⁻¹² 精度（毫克样品数分钟测年完成）！");
        pair("h16.nucleolab.status.h16_ams_al26_early_solar_clock_locked", "AMS ²⁶Al LOCKED! Early Solar System Asteroid Heat Clock Verified!", "AMS ²⁶Al 锁定！太阳系早期行星熔融热引擎核素解码成功！");
        pair("h16.nucleolab.status.h16_ams_pu244_kilonova_1e15_locked", "AMS ²⁴⁴Pu LOCKED AT 10⁻¹⁵! Deep-Sea Neutron-Star Merger Confirmed!", "AMS ²⁴⁴Pu 锁定 10⁻¹⁵ 极限！深海铁锰结壳千新星遗迹确证！");

        // 15 New Visible Vanilla Achievements (85 -> 100/100 EXACT Achievement Hall!)
        ach("oklo_1_7ga_criticality", "Nature's First Nuclear Reactor (1.7 Ga)", "Replicate Oklo Gabon's 1.7-billion-year-old natural 3.11% U-235 light-water criticality!", "大自然的首座核反应堆 (17 亿年前)", "在 1:1 奥克洛控制台重现 17 亿年前 3.11% 天然 ²³⁵U 地下水临界！");
        ach("oklo_geyser_self_regulation", "300,000-Year Geyser Negative Feedback", "Verify Oklo's self-regulating boiling-water geyser cycle (30 min ON / 150 min OFF)!", "三十万年天然间歇泉负反馈", "验证奥克洛天然堆沸腾断水自动停堆、冷却回流重启的三十万年稳态脉动！");
        ach("oklo_clay_containment", "1.7-Billion-Year Clay Waste Vault", "Verify Oklo's Nd-142 fission signature and <10 m natural clay containment of fission products!", "十七亿年粘土岩天然锁固", "验证奥克洛 ¹⁴²Nd 裂变指纹与裂变产物 17 亿年迁移不足 10 米的地质奇迹！");
        ach("geochron_field_hammer", "Deep-Time Nuclear Geologist", "Assay rock strata with the Geochronology Hammer to reveal historical U-235 enrichment!", "深时核地质勘探家", "挥舞地质测年锤敲击矿岩，实测历史地质年代与对应的天然 ²³⁵U 丰度！");
        ach("cp1_agot_pure_graphite", "Szilard's Boron-Free AGOT Graphite", "Contrast boron-poisoned graphite against ultra-pure AGOT graphite (4.5 mb) in Chicago Pile-1!", "西拉德无硼超纯 AGOT 石墨", "在芝加哥一号堆对比含硼工业石墨毒害与超纯 AGOT 石墨（4.5 mb）的决胜差异！");
        ach("cp1_first_chain_reaction", "December 2, 1942: The Italian Navigator", "Achieve humanity's first controlled self-sustaining nuclear chain reaction (k = 1.0006, 0.5 W)!", "1942年12月2日：意大利航海家登岸", "在 1:1 芝加哥一号堆平稳抽出镉棒，点燃人类史上首次可控自持核链式反应！");
        ach("cp1_scram_axe_man", "Safety Control Rod Axe Man (SCRAM!)", "Test Norman Hilberry's historic SCRAM axe rope dropping the cadmium safety rod into CP-1!", "安全控制棒斧手 (SCRAM 起源！)", "拉动芝加哥一号堆历史 SCRAM 砍绳停堆机制，见证重力落棒本质安全！");
        ach("ams_negative_ion_n14_kill", "Negative-Ion ¹⁴N⁻ Eliminator", "Use a Cs⁺ sputter negative-ion source to eliminate interfering ¹⁴N⁻/²⁶Mg⁻ at the AMS ion source!", "负离子源头歼灭 ¹⁴N⁻", "启用 Cs⁺ 负离子溅射源，巧妙利用 ¹⁴N⁻ 电子不稳定从源头消除万亿倍同量异位素！");
        ach("ams_5mv_molecular_shatter", "5 MV Coulomb Molecular Shatter", "Strip tandem ions to q ≥ +3 at 5 MV to Coulomb-explode all ¹³CH / ¹²CH₂ molecular isobars!", "5 MV 剥离库仑炸碎分子干扰", "在 5 MV 串列端压下将离子剥离至 +3/+4 价，彻底炸毁 ¹³CH 与 ¹²CH₂ 分子干扰！");
        ach("ams_al26_early_solar_heat", "²⁶Al: Heat Engine of Baby Planets", "Quantify ultratrace Aluminum-26 (7.17×10⁵ a) by 5 MV AMS and unlock core nuclide Al-26!", "²⁶Al：熔融早期行星的核热引擎", "用 5 MV AMS 测出超痕量 ²⁶Al 丰度并解锁核心核素 Al-26！");
        ach("ams_pu244_kilonova_tracer", "²⁴⁴Pu: Echo of a Nearby Kilonova (10⁻¹⁵)", "Lock 10⁻¹⁵ sensitivity on deep-sea Plutonium-244 (80.8 Ma) to trace r-process neutron-star mergers!", "²⁴⁴Pu：深海千新星遗迹 (10⁻¹⁵)", "以 10⁻¹⁵ 极限灵敏度检出深海 ²⁴⁴Pu，捕获邻近中子星并合千新星证据！");
        ach("nuclide_cartographer_66", "Grand Cartographer of All 66 Nuclides", "Discover all 66 core nuclides including cosmogenic Aluminum-26 and primordial Plutonium-244!", "66 核心核素大满贯制图宗师", "集齐涵盖 ²⁶Al 与 ²⁴⁴Pu 在内的全部 66 种核心核素全谱系图鉴！");
        ach("monumental_24_architect", "Architect of 24 Monuments", "Use the Scale Inspector to verify 24 different complete monument designs.", "24 座大型装置建筑师", "用比例巡检仪验收 24 种不同的完整大型装置。");
        ach("quiz_90_scholar", "Nuclear Physics Scholar (90/90)", "Answer 90 different questions correctly on your personal record.", "核物理考场学者（90/90）", "本人累计正确解答 90 道不同的题目。");
        ach("grand_historian_104", "100/100 Achievements · 104/104 Grand Historian!", "Complete ALL 104 guided experiments across 18 stages AND all 66 core nuclides — absolute perfection!", "百成就·百零四实验 核史终极宗师！", "集齐 18 期全部 104 项引导实验与 66 种核心核素，点亮百项原版成就殿堂！");

        // 10 New Bilingual Physics Quiz Questions (Q81..Q90 -> 90 Total!)
        q(81, "Why could natural uranium go critical in groundwater at Oklo, Gabon 1.7 billion years ago, whereas natural uranium CANNOT today?",
                "Earth had stronger gravity", "²³⁵U (t½ = 0.70 Ga) decays 6× faster than ²³⁸U (4.47 Ga), so natural ²³⁵U was 3.1% back then vs 0.72% today!", "Ancient water was heavy water", "Volcanoes enriched it with lasers",
                "1.7 Ga ago natural ²³⁵U enrichment was 3.11% — identical to modern PWR commercial fuel! Today it has decayed down to 0.72%.",
                "为何 17 亿年前加蓬奥克洛的天然铀能在普通地下水中自然临界，而今天的天然铀却绝无可能？",
                "因为远古地球重力更强", "²³⁵U 半衰期（7.04 亿年）比 ²³⁸U（44.7 亿年）短六倍，17 亿年前天然 ²³⁵U 丰度高达 3.1%（今日仅 0.72%）！", "因为远古地下水全是重水", "因为火山用激光浓缩了铀",
                "17 亿年前天然 ²³⁵U 丰度达 3.11%，与现代商用压水堆燃料相同；经过 17 亿年衰变，如今只剩 0.72%！");
        q(82, "How did the Oklo natural reactor run peacefully for ~300,000 years without melting down or exploding?",
                "Humans dropped steel rods into it", "It had no heat output", "It ran on cold fusion", "Negative void feedback: fission heat boiled away groundwater moderator, shutting fission off for ~2.5 hr until cool water seeped back!",
                "Oklo pulsed like a natural geyser — 30 minutes critical, 150 minutes cooling refill — an iconic demonstration of negative void reactivity feedback!",
                "奥克洛天然核反应堆为何能平稳间歇运行长达 30 万年而从未熔毁或爆炸？",
                "有史前人类插入控制棒", "裂变完全不产热", "它其实是冷核聚变", "天然负空泡反馈：裂变产热将地下水慢化剂煮沸蒸发即自动停堆，冷却 2.5 小时渗水后再重启！",
                "奥克洛如同一座 30 分钟临界、150 分钟冷却的核间歇泉，是轻水负空泡系数本质安全的天然教科书！");
        q(83, "Besides depleted ²³⁵U, what isotopic 'smoking gun' proved to Francis Perrin (1972) that Oklo was a genuine natural fission reactor?",
                "Neodymium-142 (27.2% in natural Nd) was nearly ABSENT in Oklo's fission neodymium because fission chains are shielded by stable ¹⁴²Ce!", "Gold turned into lead", "Carbon-14 was 100%", "The rocks floated in air",
                "Stable ¹⁴²Ce blocks β⁻ decay into ¹⁴²Nd, so fission-produced neodymium has 0% ¹⁴²Nd — an unmistakable nuclear fingerprint!",
                "除了 ²³⁵U 异常偏低外，1972 年法国科学家佩兰凭借哪项同位素“铁证”确证奥克洛发生过天然核裂变？",
                "天然钕中占 27.2% 的 ¹⁴²Nd 在奥克洛裂变钕中几乎消失（裂变 β⁻ 链被稳定 ¹⁴²Ce 截断！）", "岩石里的黄金全变成了铅", "岩石里全是碳-14", "铀矿石能悬浮在空中",
                "裂变链在 A=142 处停在稳定核 ¹⁴²Ce，几乎不生成 ¹⁴²Nd，因此奥克洛异常匮乏 ¹⁴²Nd 成为天然裂变的铁证！");
        q(84, "How far did most plutonium and fission products migrate from the Oklo natural reactor cores over 1.7 billion years?",
                "Across the entire Atlantic Ocean", "10,000 kilometers", "Less than 10 meters — locked tightly inside Gabon's uraninite and illite clay matrix!", "Into lunar orbit",
                "Oklo serves as nature's 1.7-billion-year field validation of deep geological clay-barrier radioactive waste immobilization!",
                "长达 17 亿年间，奥克洛天然反应堆产生的绝大部分钚与裂变产物迁移了多远？",
                "漂洋过海横跨大西洋", "迁移了一万公里", "不足 10 米 —— 被加蓬沥青铀矿与伊利石粘土基质牢牢锁固在原地！", "飞出了月球轨道",
                "奥克洛堪称大自然耗时 17 亿年完成的深地粘土屏障核废料地质处置超长期实证！");
        q(85, "Why did Enrico Fermi & Leo Szilard's Chicago Pile-1 (1942) succeed with graphite where earlier European graphite tests had failed?",
                "They painted the graphite blue", "Szilard traced the neutron poisoning to trace BORON impurity and procured ultra-pure boron-free AGOT graphite (4.5 mb)!", "They used enriched 90% uranium", "They cooled it with liquid helium",
                "Trace boron (σ_a = 3835 b for ¹⁰B!) poisoned commercial graphite (15 mb), dragging k_∞ below 1; removing boron unlocked natural-U criticality!",
                "1942 年费米与西拉德的芝加哥一号堆（CP-1）凭什么用石墨+天然铀成功临界，而此前欧洲石墨测量却失败了？",
                "他们把石墨刷成了蓝色", "西拉德揪出痕量硼（¹⁰B）中子毒害，专门冶炼出超纯无硼 AGOT 石墨（4.5 mb）！", "他们用了 90% 高浓铀", "他们用液氦冷却了反应堆",
                "工业石墨中微量硼杂质（¹⁰B 截面高达 3835 靶！）使吸收翻倍导致无法临界，除硼后的 AGOT 石墨一举突破临界！");
        q(86, "What physical phenomenon kept Chicago Pile-1's power rising on a calm ~60-second doubling period rather than an uncontrollable millisecond spike?",
                "Delayed neutrons (~0.65% β_eff emitted seconds later by fission fragments) stretching the effective generation time!", "Thick concrete walls", "Magnetic levitation", "Atmospheric nitrogen",
                "As long as reactivity ρ stays below β_eff (0.0065), delayed neutrons govern the reactor period, making manual control calm and precise!",
                "是什么物理机制让芝加哥一号堆的功率以舒缓的约 60 秒周期平稳上升，而不会在毫秒内失控飙升？",
                "缓发中子（约 0.65% β_eff，由裂变产物数秒后延迟放出）大幅拉长了有效中子代时间！", "因为墙体非常厚", "因为安装了磁悬浮", "因为空气中的氮气",
                "只要反应性 ρ 严格低于缓发中子份额 β_eff（0.0065），反应堆周期就由缓发中子主导，从而从容可控！");
        q(87, "Which popular expansion of SCRAM is a later backronym?",
                "Super Cool Reactor Automatic Mode", "Slow Control Rod Activation Motor", "Standard Carbon Reactor Alarm Monitor", "Safety Control Rod Axe Man",
                "The axe story is famous, but the NRC historical account identifies the expansion as a later invention.",
                "下列哪一项是后来附会于 SCRAM 的流行说法？",
                "超冷反应堆自动模式", "慢速控制棒驱动电机", "标准碳堆警报监视器", "Safety Control Rod Axe Man（安全控制棒斧手）",
                "斧手故事很有名，但据美国核管会的历史考证，这个缩写是后来附会的。");
        q(88, "How does Accelerator Mass Spectrometry (AMS) eliminate 10¹²× interference from stable atmospheric ¹⁴N when measuring ultratrace ¹⁴C?",
                "By freezing nitrogen into snow", "By shining ultraviolet light", "In the Cs⁺ sputter negative-ion source, ¹⁴C⁻ forms readily while negative ¹⁴N⁻ is electronically UNSTABLE and never forms!", "By waiting 5,730 years",
                "Because N⁻ has negative electron affinity (lifetime <10⁻¹⁵ s), switching to negative ions eliminates atmospheric ¹⁴N at the very first millimeter!",
                "加速器质谱（AMS）测超痕量 ¹⁴C 时，如何消除比 ¹⁴C 多出万亿倍的同量异位素 ¹⁴N 干扰？",
                "把氮气冻成雪花", "用紫外线照射样品", "在 Cs⁺ 负离子溅射源中，¹⁴C⁻ 可稳定生成，而负离子 ¹⁴N⁻ 电子态极不稳定根本无法形成！", "耐心等待 5730 年",
                "氮负离子 ¹⁴N⁻ 几乎无法存在，仅凭“负离子引出”一招就在离子源出口将万亿倍 ¹⁴N 干扰彻底归零！");
        q(89, "Why does an AMS system accelerate negative ions to a 5 MV tandem terminal and strip them to charge state q = +3 or +4 in argon gas?",
                "To make the beam glow brighter", "Stripping 3+ electrons destroys all molecular bonds, Coulomb-exploding interfering molecular isobars (¹³CH, ¹²CH₂)!", "To cool the magnet", "To synthesize new gold atoms",
                "No triply-charged diatomic molecular ion like ¹³CH³⁺ is stable — high-voltage stripping cleanly obliterates every molecular isobar!",
                "AMS 为何要将负离子加速至 5 MV 串列高压端，并在氩气剥离室中剥离成 q = +3 或 +4 价正离子？",
                "为了让离子束更亮", "剥离 3 个以上电子会彻底破坏化学键，借库仑爆炸粉碎 ¹³CH、¹²CH₂ 等分子同量异位素！", "为了给磁铁降温", "为了人工合成黄金",
                "高电荷态下分子离子瞬间库仑爆炸解体，从而与真正的原子核 ¹⁴C³⁺ 彻底分道扬镳！");
        q(90, "What cosmic stories do AMS ultratrace measurements of Aluminum-26 (t½ = 0.72 Ma) and Plutonium-244 (t½ = 80.8 Ma) reveal?",
                "²⁶Al decay heat melted early Solar System asteroids & planetary cores, while deep-sea ²⁴⁴Pu at 10⁻¹⁵ traces recent nearby r-process kilonova mergers!", "Both are made inside household microwaves", "Neither is radioactive", "They only exist on Jupiter",
                "AMS turns tiny milligram meteorite and ocean-crust samples into precision clocks of Solar System birth and nearby neutron-star collisions!",
                "AMS 超痕量测定的铝-26（半衰期 71.7 万年）与钚-244（半衰期 8080 万年）分别揭示了怎样的宇宙传奇？",
                "²⁶Al 衰变热熔融了早期太阳系小行星与行星核，而深海 10⁻¹⁵ 级 ²⁴⁴Pu 则确证了邻近中子星并合千新星 r-过程遗迹！", "两者都是家用微波炉造的", "两者都没有放射性", "它们只存在于木星",
                "AMS 让毫克级陨石与深海结壳化作回望太阳系诞生与邻近千新星爆发的超精密宇宙时钟！");

        // 2 New Core Nuclides (64 -> 66!) + Stage 18 Label
        pair("guide.nucleolab.nuclide.al26", "Aluminum-26 · 7.17×10⁵ a · Early Solar System Melting Heat & Cosmic Exposure Clock", "铝-26 · 71.7 万年 · 太阳系早期行星熔融核热引擎与宇宙线暴露时钟");
        pair("guide.nucleolab.nuclide.pu244", "Plutonium-244 · 8.08×10⁷ a · Longest-Lived Transuranic & Deep-Sea Kilonova Tracer", "钚-244 · 8080 万年 · 最长寿超铀核素与深海中子星并合千新星示踪核");
        pair("guide.nucleolab.stage18", "S18", "十八期");

        // Stage 18 Experiments (exp_101..exp_104 -> 104 TOTAL!) + 4 Encyclopedia Articles
        exp("exp_101_oklo_natural_reactor", "oklo_natural_fission",
                "Oklo 1.7 Ga Natural Reactor", "奥克洛 17 亿年前天然核反应堆",
                "Achieve 1.7 Ga natural 3.11% U-235 groundwater criticality AND verify Oklo's geyser self-regulation & clay waste containment!",
                "在 1:1 奥克洛天然反应堆上重现 17 亿年前 3.11% ²³⁵U 地下水临界，并验证间歇泉负反馈与粘土锁固！",
                "Visit /nucleolab nuclear_history_museum Left Wing (1:1 Oklo Reactor): compare 0.0 Ga Today (subcritical!) vs 1.7 Ga + Groundwater + Clay Seal, and tap Oklo sandstone with the Geochron Hammer!",
                "前往 /nucleolab nuclear_history_museum 左翼 1:1 奥克洛天然堆：先对比现代 0.0 Ga（次临界！）再切至 1.7 Ga + 地下水 + 粘土封层启动脉动，并用地质测年锤敲击矿岩！",
                "1.7 billion years before Fermi, nature built 16 self-regulating light-water fission reactors in Gabon and safely locked their waste in clay!",
                "早在费米之前 17 亿年，大自然已在加蓬建成 16 座自稳态轻水裂变堆，并将核废料安全封存在粘土岩内！",
                "Oklo (Gabon): Earth's 1.7-Billion-Year-Old Natural Fission Reactors", "加蓬奥克洛：地球 17 亿年前的天然核反应堆",
                "In 1972, French physicist Francis Perrin noticed Gabon uranium ore missing ²³⁵U (0.60% instead of 0.720%) and fission-pattern neodymium lacking ¹⁴²Nd. Because ²³⁵U decays 6× faster than ²³⁸U, natural uranium was 3.11% enriched 1.7 Ga ago — identical to modern PWR fuel! Seeping groundwater moderated fission until boiling water shut the reactor off in a gentle 3-hour geyser cycle lasting 300,000 years!",
                "1972 年法国核物理学家佩兰在加蓬铀矿中惊奇发现 ²³⁵U 异常偏低且钕同位素几乎不含 ¹⁴²Nd。因 ²³⁵U 衰变比 ²³⁸U 快六倍，17 亿年前天然铀丰度高达 3.11%，堪比现代压水堆燃料！渗入砂岩的地下水慢化中子达临界，沸腾汽化即负反馈停堆，以约 3 小时周期平稳脉动 30 万年！",
                "Geochemical studies show plutonium and fission products moved less than 10 meters in 1.7 billion years — proving multi-barrier clay disposal!",
                "地球化学测定表明，奥克洛产生的钚与裂变核素在 17 亿年中迁移不足 10 米，为人类深地地质处置库提供了终极天然实证！");
        exp("exp_102_chicago_pile_1942", "chicago_pile_one",
                "Chicago Pile-1 (Dec 2, 1942)", "芝加哥一号堆 (1942 首次链式反应)",
                "Achieve CP-1's historic k = 1.0006 criticality with boron-free AGOT graphite AND test Norman Hilberry's SCRAM axe drop!",
                "在 1:1 芝加哥一号堆用无硼 AGOT 石墨实现人类首次自持临界，并演练传奇 SCRAM 斧砍落棒停堆！",
                "At /nucleolab nuclear_history_museum Center Wing (1:1 CP-1 Pile): compare Boron-Impure Graphite (fails!) vs AGOT Pure Graphite + Cd Rod ≥260 cm (log critical chart!), then toggle SCRAM Axe & log again!",
                "前往 /nucleolab nuclear_history_museum 中区 1:1 CP-1 堆：先对比含硼石墨（无法临界！）再切超纯 AGOT + 抽出镉棒 ≥260 cm 记录临界纸带，最后触发 SCRAM 斧砍停堆并记录！",
                "On December 2, 1942 beneath Stagg Field, Enrico Fermi proved controlled nuclear chain reactions using pure graphite, delayed neutrons, and gravity SCRAM!",
                "1942 年 12 月 2 日芝加哥大学球场看台下，费米与西拉德凭超纯石墨、缓发中子控制与重力 SCRAM 开启了受控核能纪元！",
                "Chicago Pile-1 (1942): Graphite Purity, Delayed Neutrons & SCRAM", "芝加哥一号堆 (1942)：无硼石墨、缓发中子与 SCRAM 起源",
                "Constructed from 40,000 ultra-pure AGOT graphite bricks and 46 tons of natural uranium under Stagg Field, CP-1 taught three timeless reactor physics lessons: (1) trace boron poisons graphite thermal utilization f; (2) the 0.65% delayed-neutron fraction slows criticality to a calm ~60-second doubling period; and (3) Norman Hilberry's axe-cut rope ('Safety Control Rod Axe Man') pioneered gravity-actuated passive SCRAM!",
                "由四万块无硼超纯 AGOT 石墨砖与数十吨天然铀叠筑的 CP-1 浓缩了反应堆物理三大基石：① 痕量硼即可毒毁热中子利用系数 f；② 0.65% 缓发中子将堆周期拉长至从容的约 60 秒；③ 物理学家希尔贝里持斧守绳的“安全控制棒斧手”开创了重力被动 SCRAM 停堆！",
                "Notice how the BF₃ strip chart curves exponentially upward when k_eff = 1.0006, then plunges instantly when the SCRAM rope is cut!",
                "留意右侧 BF₃ 纸带：k_eff = 1.0006 时呈经典指数攀升，一旦触发 SCRAM 斧断悬绳即刻陡降归零！");
        exp("exp_103_ams_ultratrace_isobars", "ams_5mv_ultratrace",
                "5 MV Tandem AMS (²⁶Al & ²⁴⁴Pu)", "5 MV 串列加速器质谱 (²⁶Al 与 ²⁴⁴Pu)",
                "Lock 10⁻¹⁵ AMS sensitivity via negative-ion ¹⁴N⁻ killing + 5 MV molecular stripping, unlocking core nuclides ²⁶Al and ²⁴⁴Pu!",
                "借负离子源与 5 MV 剥离达成 10⁻¹⁵ 超痕 AMS 灵敏度，测定并解锁核心核素 ²⁶Al 与 ²⁴⁴Pu！",
                "At /nucleolab nuclear_history_museum Right Wing (1:1 5 MV AMS): enable Cs⁻ Negative Source + 5 MV + Ar Stripper + ΔE-E Bragg, then run scans on Al-26 and Pu-244!",
                "前往 /nucleolab nuclear_history_museum 右翼 1:1 5 MV AMS：启用 Cs⁺ 负离子源 + 5 MV + 氩气剥离 + 布拉格室，依次扫描 ²⁶Al 与 ²⁴⁴Pu！",
                "Counting single rare nuclei at 10⁻¹⁵ abundance makes AMS a million times faster than decay counting — unlocking meteorite & kilonova history!",
                "以 10⁻¹⁵ 极限逐个计数超痕原子核，使 AMS 比衰变法快百万倍，揭开早期行星熔融与深海千新星爆发的宇宙史诗！",
                "Accelerator Mass Spectrometry (AMS): Atom Counting at 10⁻¹⁵", "加速器质谱术 (AMS)：10⁻¹⁵ 极限的单原子核计数",
                "Waiting for a 10⁶–10⁸ year isotope like ¹⁰Be, ²⁶Al, or ²⁴⁴Pu to decay takes forever. A 5 MV Tandem AMS instead counts every single atom directly: (1) Cs⁺ sputtering forms negative ions, eliminating ¹⁴N⁻ & ²⁶Mg⁻ because they are unbound; (2) 5 MV tandem stripping to q ≥ +3 Coulomb-explodes all molecular isobars (¹³CH, ¹²CH₂); (3) a 90° magnet + ΔE-E Bragg chamber identifies nuclear charge Z to 10⁻¹⁵!",
                "等待半衰期百万至亿年的 ¹⁰Be、²⁶Al 或 ²⁴⁴Pu 衰变几乎不可能。5 MV 串列 AMS 改为直接计数原子核：① 负离子源借 ¹⁴N⁻/²⁶Mg⁻ 不稳定将其源头抹除；② 5 MV 剥离至 +3/+4 价借库仑爆炸炸碎全部干扰分子；③ 90° 分析磁铁与 ΔE-E 布拉格室实现 10⁻¹⁵ 超痕锁定！",
                "Unlocking Al-26 and Pu-244 completes all 66 core nuclides across the entire NucleoLab Segre chart!",
                "锁定 ²⁶Al 与 ²⁴⁴Pu 将点亮《核理视界》全部 66 种核心核素完整赛格雷图谱！");
        exp("exp_104_nuclear_history_mastery", "nuclear_history_hall",
                "Nuclear History & 100 Achievements!", "核史殿堂与百项成就大满贯！",
                "Complete Oklo (101), Chicago Pile-1 (102), and 5 MV AMS (103) to crown all 18 Stages (104 Experiments) & 100/100 Achievements!",
                "圆满通关奥克洛（101）、芝加哥一号堆（102）与 5 MV AMS（103），加冕十八期 104 实验与整整 100 项成就！",
                "Complete Experiments 101, 102, and 103 inside /nucleolab nuclear_history_museum — and inspect any of the 3 new 1:1 monuments with the Scale Inspector!",
                "在 /nucleolab nuclear_history_museum 依次完成实验 101、102、103，并用 1:1 比例巡检仪验收三座核史巨型实景装置！",
                "100/100 VISIBLE ACHIEVEMENTS · 104 GUIDED EXPERIMENTS · 66 CORE NUCLIDES · 24 TRUE 1:1 MONUMENTS · 90 QUIZ QUESTIONS!",
                "100/100 原版成就殿堂 · 104 项引导实验 · 66 核心核素 · 24 座 1:1 巨型实景 · 90 道双语考题 —— 圆满收官！",
                "From 1.7 Ga Oklo & 1942 CP-1 to Modern 5 MV AMS and Fusion", "从 17 亿年前奥克洛、1942 CP-1 到现代 AMS 与核聚变",
                "Nuclear physics spans cosmic deep time — from ²⁶Al melting planetesimals 4.56 Ga ago and Gabon's 1.7 Ga natural fission reactors, through Enrico Fermi's 1942 graphite pile, to 21st-century superconducting tokamaks, precision HPGe metrology, and 10⁻¹⁵ AMS atom counting!",
                "核物理横跨百亿年宇宙深时：从 45.6 亿年前 ²⁶Al 熔融原始行星与 17 亿年前加蓬奥克洛天然反应堆，到 1942 年费米点燃芝加哥一号堆，再到当今超导托卡马克、HPGe 国家计量与 10⁻¹⁵ 极限 AMS —— 物理规律一脉相承！",
                "Open the Vanilla Advancements screen (L key) to admire all 100 NucleoLab Achievements!",
                "按下 L 键打开原版成就殿堂，尽览整整 100 枚《核理视界》荣誉徽章！");

        // Commands
        pair("command.nucleolab.nuclear_history_museum",
                "Walkable 31×11×17 Nuclear History & Deep-Time Museum built! Explore 1:1 Oklo 1.7 Ga Natural Reactor (left), 1:1 1942 Chicago Pile-1 + 15-Mode Trophy & Field Barrel (center), and 1:1 5 MV Tandem AMS Facility (right) at %s, %s, %s.",
                "31×11×17 核科学历史与深时博物馆已建成！左翼 1:1 17 亿年前奥克洛天然核反应堆、中区 1:1 1942 芝加哥一号堆与 15 态奖杯/补给桶、右翼 1:1 5 MV 串列加速器质谱仪 (AMS)，中心位于 %s，%s，%s！");
        pair("command.nucleolab.demo_oklo_1to1", "Walkable 1:1 11×9×11 Oklo (Gabon, 1.7 Ga) Natural Nuclear Fission Reactor built at %s, %s, %s!", "1:1（11×9×11）加蓬奥克洛 17 亿年前天然核反应堆已建于 %s，%s，%s！");
        pair("command.nucleolab.demo_cp1_1to1", "Walkable 1:1 13×9×13 Chicago Pile-1 (Dec 2, 1942) Graphite Pile built at %s, %s, %s!", "1:1（13×9×13）1942 芝加哥一号堆 (CP-1) 石墨扁球堆已建于 %s，%s，%s！");
        pair("command.nucleolab.demo_ams_1to1", "Walkable 1:1 11×7×9 5 MV Tandem AMS Ultratrace Facility built at %s, %s, %s!", "1:1（11×7×9）5 MV 串列加速器质谱仪 (AMS) 已建于 %s，%s，%s！");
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
