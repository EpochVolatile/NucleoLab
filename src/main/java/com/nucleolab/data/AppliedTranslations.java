package com.nucleolab.data;

import java.util.function.BiConsumer;

/**
 * Complete Bilingual (en_us / zh_cn) Strings for NucleoLab 14.0.0 — Applied Nuclear Industry, Radon Safety & Deep-Space RTG Bay:
 *  - 1:1 11x9x11 Industrial Co-60 Panoramic Gamma Sterilization Maze Bunker (25 kGy Medical / 3 kGy Food = 0 Bq Induced!)
 *  - Indoor Radon-222 Mitigation & Lung-Dose ALARA Lab (WHO 100 / EPA 148 Bq/m³ & Sub-Slab Depressurization!)
 *  - 1:1 9x7x9 Interplanetary MMRTG & Free-Piston Stirling Thermal-Vacuum Bay (Pu-238 Voyager, Am-241 ESA, Sr-90, Po-210!)
 *  - Survival Handheld Ir-192 Industrial Gamma Radiography Camera
 *  - 2 New Core Nuclides (Po-210, Ir-192) -> 62 Total
 *  - 10 New Visible Vanilla Achievements -> 75 Total
 *  - 10 New Physics Quiz Questions (Q61..Q70) -> 70 Total
 *  - Stage 16 Experiments (exp_93..exp_96) -> 96 Total + 4 Encyclopedia Articles
 */
final class AppliedTranslations {
    private final boolean chinese;
    private final BiConsumer<String, String> add;

    AppliedTranslations(boolean chinese, BiConsumer<String, String> add) {
        this.chinese = chinese;
        this.add = add;
    }

    private void pair(String key, String en, String zh) {
        add.accept(key, chinese ? zh : en);
    }

    void addAll() {
        // Items & Blocks
        pair("item.nucleolab.gamma_radiography_camera", "Portable ¹⁹²Ir Industrial Gamma Radiography Camera", "便携式 ¹⁹²Ir 工业 γ 射线无损探伤机");
        pair("item.nucleolab.gphs_pu238_module", "GPHS ²³⁸Pu Radioisotope Heat Module", "航天通用 ²³⁸Pu 放射性同位素热源块 (GPHS)");
        pair("block.nucleolab.irradiator_maze_concrete", "1:1 Gamma Irradiator Labyrinth Concrete Wall", "1:1 工业钴源辐照室迷宫防散射混凝土墙");
        pair("block.nucleolab.thermal_vac_chamber_wall", "1:1 77 K Deep-Space Thermal-Vacuum Chamber Wall", "1:1 77 K 深空热真空试验舱冷屏外壁");
        pair("block.nucleolab.industrial_irradiator_console", "Industrial ⁶⁰Co Panoramic Gamma Sterilization Console", "工业 ⁶⁰Co 全景 γ 医疗消毒与食品辐照主控台");
        pair("block.nucleolab.radon_mitigation_bench", "Indoor Radon-222 Mitigation & Lung-Dose ALARA Lab", "室内氡-222 监测与降氡防癌 ALARA 实验室");
        pair("block.nucleolab.space_rtg_bay_console", "Interplanetary MMRTG & Stirling Thermal-Vacuum Bay", "深空同位素温差/斯特林电源热真空试验舱");

        // Portable Ir-192 Gamma Radiography Camera
        pair("app14.nucleolab.camera.tip", "Right-Click any wall to scan 6 m inside using ¹⁹²Ir (316.5 keV γ): spots hidden voids, hollow pipes & ores without mining!", "右键墙体发射 ¹⁹²Ir（316.5 keV γ）透视 6 米内部：无需挖方块即发现隐藏空腔、暗管与矿脉！");
        pair("app14.nucleolab.camera.scan", "¹⁹²Ir Radiography (6 m ray): %s solid blocks · %s hidden air voids · %s ore veins detected!", "¹⁹²Ir 工业探伤（深 6 米）：实心体 %s 块 · 内部空腔 %s 处 · 隐藏矿脉 %s 处！");

        // Industrial Gamma Sterilization Screen
        pair("app14.nucleolab.gamma.btn_batch", "Cycle Batch", "切换辐照品类");
        pair("app14.nucleolab.gamma.btn_rack", "Rack Up/Pool", "源架升起/入水");
        pair("app14.nucleolab.gamma.btn_maze", "Maze Door", "迷宫安全联锁");
        pair("app14.nucleolab.gamma.btn_dwell", "Dwell 0.4/2.5/5.5h", "时长 0.4/2.5/5.5h");
        pair("app14.nucleolab.gamma.btn_run", "Run & Certify Batch", "执行辐照并出具证明");
        pair("app14.nucleolab.gamma.batch_food_3kgy", "Spices / Food (Target 3.5 kGy)", "食品/香料保鲜杀虫（目标 3.5 kGy）");
        pair("app14.nucleolab.gamma.batch_medical_25kgy", "Medical Syringes (ISO 25 kGy)", "一次性医用注射器灭菌（ISO 25 kGy）");
        pair("app14.nucleolab.gamma.batch_polymer_50kgy", "Cable Polymer Cross-Link (55 kGy)", "核级电缆绝缘交联改性（55 kGy）");
        pair("app14.nucleolab.gamma.dose", "Dose = %s kGy · DUR = %s", "吸收剂量 %s kGy · 不均匀度 %s");
        pair("app14.nucleolab.gamma.zero_bq", "Induced Activity = 0.0 Bq · Hall %s µSv/h", "感生放射性 = 0.0 Bq · 厅外 %s µSv/h");
        pair("app14.nucleolab.gamma.map_title", "Target Dose Window (0–80 kGy)", "目标吸收剂量窗（0–80 kGy）");
        pair("app14.nucleolab.gamma.induced_bar", "Induced Radioactivity: 0.00 Bq (1.33 << 8 MeV)", "食品/器械感生放射性：0.00 Bq（绝不带辐射！）");
        pair("app14.nucleolab.gamma.hint", "Co-60 1.17/1.33 MeV gammas sterilize sealed syringes at 25 kGy & food at 3.5 kGy with ZERO induced radioactivity; concrete maze blocks all direct escape!", "⁶⁰Co 的 1.17/1.33 MeV γ 射线远低于 8 MeV 核活化门槛，灭菌 25 kGy 医疗器械与 3.5 kGy 食品均实现零感生放射性；迷宫混凝土折返彻底屏蔽漏射线！");
        pair("app14.nucleolab.status.app14_gamma_maze_door_interlock_rack_dropped", "MAZE DOOR OPEN! Safety interlock dropped Co-60 rack into pool!", "迷宫联锁门未关！安全联锁已瞬间将钴源架降回 6 米水池！");
        pair("app14.nucleolab.status.app14_gamma_rack_safely_in_6m_water_pool", "Co-60 Rack Stored Safely Under 6 m Water — Raise to Irradiate!", "⁶⁰Co 源架正安全潜藏于 6 米深水池底——升起源架开始辐照！");
        pair("app14.nucleolab.status.app14_gamma_underdosed_increase_dwell", "UNDERDOSED! Increase conveyor dwell time for batch target!", "剂量偏低！请延长输送滞留时长达到工艺下限！");
        pair("app14.nucleolab.status.app14_gamma_overdosed_reduce_dwell", "OVERDOSED! Reduce dwell time to avoid product degradation!", "剂量超标！请缩短辐照时长避免材料或食品品质受损！");
        pair("app14.nucleolab.status.app14_gamma_food_3kgy_zero_induced_bq", "FOOD 3.5 kGy CERTIFIED — ZERO INDUCED RADIOACTIVITY!", "食品 3.5 kGy 辐照合格——实证零感生放射性！");
        pair("app14.nucleolab.status.app14_gamma_medical_25kgy_sal_certified", "ISO 11137 MEDICAL 25 kGy STERILE (SAL 10⁻⁶)!", "ISO 11137 医用 25 kGy 无菌保证水平 (10⁻⁶) 达标！");
        pair("app14.nucleolab.status.app14_gamma_polymer_50kgy_crosslinked", "55 kGy POLYMER CROSS-LINKED — Heat-Resistant Cable Ready!", "55 kGy 高分子辐射交联达标——耐高温核级绝缘成型！");

        // Indoor Radon-222 Mitigation Screen
        pair("app14.nucleolab.radon.btn_rock", "Cycle Bedrock", "切换基岩地质");
        pair("app14.nucleolab.radon.btn_seal", "Seal Cracks", "封堵地基裂缝");
        pair("app14.nucleolab.radon.btn_fan", "Sub-Slab Fan", "底板抽负压风机");
        pair("app14.nucleolab.radon.btn_hrv", "HRV Fresh Air", "新风热回收换气");
        pair("app14.nucleolab.radon.btn_test", "Measure Indoor Rn-222", "检测室内氡浓度");
        pair("app14.nucleolab.radon.rock_granite", "Uraniferous Granite Bedrock (High Rn)", "含铀花岗岩基岩（高氡渗出区）");
        pair("app14.nucleolab.radon.rock_shale", "Black Shale Bedrock (Moderate Rn)", "页岩基岩（中等氡渗出区）");
        pair("app14.nucleolab.radon.rock_limestone", "Clean Limestone Bedrock (Low Rn)", "洁净石灰岩基岩（低本底区）");
        pair("app14.nucleolab.radon.bq", "Rn-222 = %s Bq/m³ · %s mSv/yr", "室内氡 %s Bq/m³ · 肺剂量 %s mSv/年");
        pair("app14.nucleolab.radon.limits", "WHO Limit 100 · US EPA 148 Bq/m³", "WHO 限值 100 · EPA 行动值 148 Bq/m³");
        pair("app14.nucleolab.radon.chart_title", "Unmitigated vs Mitigated Bq/m³", "治理前 vs 治理后室内氡浓度");
        pair("app14.nucleolab.radon.bar_labels", "Unmitigated        Current", "未治理基线          当前浓度");
        pair("app14.nucleolab.radon.hint", "Natural granite soil leaks Rn-222 gas into basements; its short-lived α-progeny (Po-218/214/210) irradiate lungs — Sub-Slab Depressurization + HRV slash dose >90%!", "天然花岗岩土壤析出氡气渗入地下室，其短寿命固体 α 子体（Po-218/214/210）沉积肺部；底板负压排氡加新风可削减剂量超 90%！");
        pair("app14.nucleolab.status.app14_radon_exceeds_epa_148_mitigate_now", "HIGH RADON (>148 Bq/m³ EPA)! Enable Sub-Slab Fan + Seal!", "室内氡严重超标（>148 Bq/m³）！请立即封缝并开启底板负压抽氡！");
        pair("app14.nucleolab.status.app14_radon_exceeds_who_100_add_ventilation", "Above WHO 100 Bq/m³ — Add HRV Ventilation or Sub-Slab Fan!", "仍超 WHO 100 Bq/m³ 标准——请加开新风换气或底板风机！");
        pair("app14.nucleolab.status.app14_radon_subslab_mitigated_below_who", "MITIGATED SAFE (<100 Bq/m³ WHO)! Lung dose slashed >90%!", "降氡达标（<100 Bq/m³ WHO）！室内肺部剂量骤降超 90%！");
        pair("app14.nucleolab.status.app14_radon_low_background_safe", "Low Natural Radon (<100 Bq/m³) — Try Granite Basement!", "低本底洁净基岩——试试切换花岗岩地下室演练降氡工程！");

        // Space MMRTG & Stirling Bay Screen
        pair("app14.nucleolab.rtg.btn_iso", "Cycle Isotope", "切换同位素源");
        pair("app14.nucleolab.rtg.btn_conv", "Seebeck/Stirling", "温差/斯特林");
        pair("app14.nucleolab.rtg.btn_vac", "77K Vacuum", "77K 热真空舱");
        pair("app14.nucleolab.rtg.btn_yr", "Year 0/15/45", "任务 0/15/45年");
        pair("app14.nucleolab.rtg.btn_run", "Qualify Space RTG", "执行深空热真空鉴定");
        pair("app14.nucleolab.rtg.iso_pu238", "²³⁸Pu (87.7 a · Voyager / Perseverance)", "²³⁸Pu（87.7 年 · 旅行者/毅力号主力）");
        pair("app14.nucleolab.rtg.iso_am241", "²⁴¹Am (432 a · ESA Multi-Century RTG)", "²⁴¹Am（432 年 · 欧空局超长寿源）");
        pair("app14.nucleolab.rtg.iso_sr90", "⁹⁰Sr (28.9 a · Heavy Bremsstrahlung!)", "⁹⁰Sr（28.9 年 · 强韧致辐射仅限灯塔！）");
        pair("app14.nucleolab.rtg.iso_po210", "²¹⁰Po (138 d · Ultra-High W/g Short!)", "²¹⁰Po（138 天 · 短期高功率月球源）");
        pair("app14.nucleolab.rtg.stats", "Yr %s · %s W_e (η = %s%%)", "第%s年 · 电功率 %s W（效率 %s%%）");
        pair("app14.nucleolab.rtg.shield", "Thermal %s W · Shield Mass %s kg", "热功率 %s W · 屏蔽重 %s kg");
        pair("app14.nucleolab.rtg.curve_title", "50-Year Electric Output Curve", "50 年深空任务电功率衰变曲线");
        pair("app14.nucleolab.rtg.hint", "Pu-238 pure α decay needs almost zero shielding so Voyager still phones home after 45+ yr; Stirling hits 26% (4× less Pu-238!), while Sr-90 β⁻ bremsstrahlung is too heavy for space!", "²³⁸Pu 纯 α 衰变几乎免屏蔽，支撑旅行者号飞越 45 年仍发回信号；自由活塞斯特林效率达 26%（省 4 倍钚！）；⁹⁰Sr 韧致辐射过重不宜航天！");
        pair("app14.nucleolab.status.app14_rtg_load_isotope_source", "Load GPHS ²³⁸Pu Module or Sample in Slot 1!", "请在槽 1 装入 GPHS ²³⁸Pu 热源模块或同位素样品！");
        pair("app14.nucleolab.status.app14_rtg_enable_77k_thermal_vacuum", "Pump 10⁻⁶ mbar & Cool Shroud to 77 K Deep-Space Vacuum!", "请抽至 10⁻⁶ mbar 并开启 77 K 深空热真空冷屏！");
        pair("app14.nucleolab.status.app14_rtg_sr90_bremsstrahlung_too_heavy_for_space", "REJECTED FOR SPACE: ⁹⁰Sr β⁻ Bremsstrahlung needs 420 kg shield!", "航天拒收：⁹⁰Sr 高能 β 产生强韧致 X 射线，屏蔽高达 420 kg！");
        pair("app14.nucleolab.status.app14_rtg_po210_138d_decayed_short_mission_only", "²¹⁰Po (t½=138 d) Decayed After 2 Years — Short Missions Only!", "²¹⁰Po 半衰期仅 138 天，多年深空任务已衰减殆尽！");
        pair("app14.nucleolab.status.app14_rtg_voyager_mmrtg_deep_space_qualified", "MMRTG DEEP-SPACE QUALIFIED! Still Powered at Year 45+!", "深空 MMRTG 鉴定合格！服役 45 年仍稳健供电！");
        pair("app14.nucleolab.status.app14_rtg_stirling_26pct_high_efficiency_qualified", "26% FREE-PISTON STIRLING QUALIFIED! 4× Less Pu-238 Needed!", "26% 自由活塞斯特林电源鉴定通过！节省 4 倍 ²³⁸Pu 燃料！");

        // 10 New Visible Achievements (65 -> 75!)
        ach("food_zero_induced_bq", "Zero Induced Radioactivity!", "Certify 3.5 kGy food/spice gamma irradiation proving 0.00 Bq induced activity!", "零感生放射性实证者", "完成 3.5 kGy 食品辐照保鲜认证，亲证 1.33 MeV γ 绝不令食品带辐射！");
        ach("sterile_25kgy_medical", "ISO 11137 Sterile Medical Supply", "Sterilize medical syringes at 25 kGy inside a 1:1 Co-60 Labyrinth Maze Bunker!", "ISO 11137 无菌医疗保障", "在 1:1 工业钴源迷宫辐照室中完成 25 kGy 医用器械灭菌认证！");
        ach("radon_basement_detective", "Home Radon-222 Detective", "Detect elevated natural Radon-222 (>148 Bq/m³ EPA) inside a granite basement!", "家居氡气侦察员", "在花岗岩地下室场景中检出超标天然室内氡气（>148 Bq/m³ EPA）！");
        ach("subslab_radon_guardian", "Sub-Slab ALARA Lung Guardian", "Slash granite basement Radon-222 below the 100 Bq/m³ WHO limit using Sub-Slab Depressurization!", "底板抽氡呼吸守护者", "利用底板负压排氡与新风将高氡地下室降至 WHO 100 Bq/m³ 安全线以下！");
        ach("po210_alpha_progeny", "Polonium-210: 140 W/g α Progeny", "Discover Polonium-210 (138.4 d, pure 5.3 MeV α) from Radon mitigation!", "钋-210：140 W/g 纯 α 子体", "通过氡子体研究解锁半衰期 138.4 天的纯 α 核素 Po-210！");
        ach("voyager_45yr_mmrtg", "Interstellar Voyager 45-Year Power", "Qualify a ²³⁸Pu MMRTG still delivering power at Mission Year 45 in a 1:1 77 K Thermal-Vacuum Chamber!", "旅行者号 45 年星际供电", "在 1:1 77 K 热真空舱中鉴定服役第 45 年仍持续供电的 ²³⁸Pu MMRTG！");
        ach("stirling_26pct_rtg", "26% Free-Piston Stirling Pioneer", "Qualify a high-efficiency Free-Piston Stirling Radioisotope Generator saving 4× Pu-238!", "26% 自由活塞斯特林先锋", "通过 26% 高效同位素斯特林电源鉴定，将珍贵 ²³⁸Pu 用量缩减四倍！");
        ach("am241_century_battery", "Multi-Century ²⁴¹Am Space Battery", "Qualify a 432-year Americium-241 deep-space radioisotope power source!", "四百年 ²⁴¹Am 深空长寿电池", "完成欧空局超长寿命 ²⁴¹Am 同位素深空电池热真空鉴定！");
        ach("ir192_weld_inspector", "¹⁹²Ir Non-Destructive Pipeline Inspector", "Inspect behind solid walls using the Portable ¹⁹²Ir Industrial Gamma Radiography Camera!", "¹⁹²Ir 工业无损探伤师", "手持便携 ¹⁹²Ir γ 射线探伤机隔墙透视内部空腔与矿脉！");
        ach("applied_laureate_96", "Applied Nuclear Grand Laureate (96/96)", "Complete ALL 96 guided experiments across 16 stages AND discover all 62 core nuclides!", "应用核科学大满贯院士 (96/96)", "通关十六期全部 96 项实验并集齐 62 种核心核素，功德圆满！");

        // 10 New Bilingual Physics Quiz Questions (Q61..Q70 -> 70 Total! Exact match to NuclearQuizBank indices!)
        q(61, "Why does sterilizing sealed food or syringes with ⁶⁰Co gamma rays induce ZERO radioactivity in the product?",
                "Cobalt-60 emits no photons", "Co-60 gammas (1.17/1.33 MeV) are far below the ~8 MeV photonuclear (γ,n) threshold!", "The cardboard boxes block all gammas", "Radioactivity evaporates in air",
                "Breaking atomic nuclei via photonuclear (γ,n) reactions takes ~8–15 MeV; 1.33 MeV Co-60 photons only break microbial DNA, never atomic nuclei!",
                "为何用 ⁶⁰Co γ 射线辐照灭菌密封食品与医疗器械后，产品本身绝不会产生任何感生放射性？",
                "钴-60 根本不发射光子", "⁶⁰Co γ 能量（1.17/1.33 MeV）远低于 ~8 MeV 光核 (γ,n) 活化门槛！", "纸箱完全挡住了所有 γ 射线", "放射性在空气中一秒就蒸发了",
                "只有超过 ~8–15 MeV 的高能射线才可能打碎原子核诱导活化；1.33 MeV 的 ⁶⁰Co γ 只破坏微生物 DNA，绝不活化食品与器械！");
        q(62, "What absorbed gamma dose is the worldwide ISO 11137 benchmark for sterilizing disposable medical syringes (SAL 10⁻⁶)?",
                "~25 kGy", "0.001 Gy", "500,000 kGy", "0.05 kGy",
                "Roughly 40% of the world's single-use medical devices are gamma-sterilized in sealed cartons at ~25 kGy to guarantee 1-in-a-million sterility!",
                "全球一次性医用注射器与手术包采用 γ 辐射灭菌（无菌保证水平 10⁻⁶）的 ISO 11137 经典基准剂量是多少？",
                "约 25 kGy", "0.001 Gy", "500,000 kGy", "0.05 kGy",
                "全球约四成一次性医疗耗材都在密封纸箱内以约 25 kGy 剂量完成 γ 射线彻底灭菌，常温无化学残留！");
        q(63, "How does a thick concrete labyrinth maze let conveyor boxes enter an industrial ⁶⁰Co irradiator without letting γ beams escape?",
                "Concrete absorbs light with mirrors", "Magnetic fields bend the gammas", "Water freezes the photons", "Multiple 90° concrete turns eliminate direct line-of-sight and attenuate Compton scatter by >10⁸!",
                "Gammas travel in straight lines; forcing multiple 90° wall reflections leaves only heavily down-scattered photons that concrete absorbs!",
                "工业 ⁶⁰Co 辐照室的迷宫混凝土通道如何在允许货物进出的同时彻底阻挡 γ 射线泄漏到车间？",
                "混凝土内部贴满了平面镜", "强磁场把 γ 光子吹回了房间", "冷水把 γ 光子冻在原地", "多道 90° 混凝土折返彻底隔绝直线通视，令康普顿散射能量剧降并被墙体吸收！",
                "γ 射线沿直线传播且每次大角度康普顿散射都会大幅丢能，多道 90° 厚重混凝土折返迷宫可将出口漏剂量压低上亿倍！");
        q(64, "Which radioactive species delivers most of the lung radiation dose in an unmitigated high-radon basement?",
                "Noble gas Helium-4", "Potassium-40 in bananas", "Short-lived solid α-emitting progeny (²¹⁸Po, ²¹⁴Po) deposited on lung bronchi!", "Cosmic muons",
                "Chemically inert Rn-222 is mostly exhaled, whereas its electrically charged solid daughters Po-218 & Po-214 stick to dust and emit 6–7.7 MeV α particles in the lungs!",
                "在未治理的高氡地下室中，真正对人体肺部支气管贡献绝大部分辐射剂量的是哪种物质？",
                "惰性气体氦-4", "香蕉里的钾-40", "沉降在肺部气道上的短寿命固体 α 衰变子体（²¹⁸Po、²¹⁴Po）！", "宇宙线 μ 子",
                "氡气本身是惰性气体多半随呼吸排出，但它在空气中衰变生成的带电固体子体 ²¹⁸Po 与 ²¹⁴Po 会附着气溶胶沉积于支气管释放强电离 α！");
        q(65, "What indoor Radon-222 concentration is the World Health Organization (WHO) recommended reference limit?",
                "100 Bq/m³ (US EPA action level 148 Bq/m³)", "10,000 Bq/m³", "1,000,000 Bq/m³", "0.001 Bq/m³",
                "WHO recommends taking radon mitigation action whenever annual average indoor Rn-222 exceeds 100 Bq/m³ (US EPA sets 4 pCi/L = 148 Bq/m³)!",
                "世界卫生组织（WHO）推荐的室内氡-222 浓度参考安全上限是多少？",
                "100 Bq/m³（美国 EPA 行动线 148 Bq/m³）", "10,000 Bq/m³", "1,000,000 Bq/m³", "0.001 Bq/m³",
                "WHO 建议将室内氡浓度控制在 100 Bq/m³ 以下（美国环保署标准为 4 pCi/L ≈ 148 Bq/m³），超标即应采取降氡措施！");
        q(66, "What is the single most effective engineering fix to cut high indoor Radon-222 in a granite-bedrock home by >80%?",
                "Painting the walls yellow", "Active Sub-Slab Depressurization (a fan venting soil gas from beneath the foundation slab!)", "Closing every window tightly", "Turning off all electric lights",
                "Maintaining gentle negative pressure beneath the concrete floor intercepts Rn-222 in the soil and vents it safely above the roofline before it enters the house!",
                "对于花岗岩地基的高氡住宅，能够将室内氡浓度直接砍掉 80% 以上的最有效工程措施是什么？",
                "把墙壁漆成明黄色", "安装底板负压排氡风机（在地下室地板下方抽负压将土壤氡直排屋顶外！）", "把所有门窗死死关紧", "关掉屋内所有照明灯",
                "底板负压抽气系统在地基碎石层形成微负压，在土壤氡气渗入室内前便将其直接抽排至高空大气稀释！");
        q(67, "Why is Plutonium-238 (t½ = 87.7 yr) the unrivaled fuel of Voyager 1/2, Curiosity, and Perseverance Mars rovers?",
                "It glows bright green", "It boils water at 0 °C", "It is mined from seawater", "Pure α decay (0.56 W/g) needs almost zero shielding and lasts for half a century!",
                "A thin foil stops 5.5 MeV alphas, letting Pu-238 MMRTGs power spacecraft billions of kilometers from the Sun with minimal shield mass!",
                "为什么半衰期 87.7 年的钚-238 成为旅行者号、好奇号与毅力号等深空探测器无可替代的核电池主力燃料？",
                "它在太空会发出耀眼绿光", "它能在零度把水烧开", "它直接从海水中打捞", "几乎纯 α 衰变（0.56 W/g），几乎免重屏蔽且可持续供电半个世纪！",
                "钚-238 释放的 α 粒子极易自吸收转化为稳定热能，几乎不产生穿透性 γ/韧致射线，令旅行者号飞越 45 年仍持续工作！");
        q(68, "Why is Strontium-90 (²⁸·⁹ yr β⁻ emitter) used in heavy Arctic lighthouses rather than lightweight planetary spacecraft?",
                "Energetic ⁹⁰Y β⁻ rays create intense bremsstrahlung X-rays demanding hundreds of kg of heavy shielding!", "Strontium-90 freezes in space", "Strontium-90 emits no heat", "Spacecraft forbid metal alloys",
                "Stopping 2.28 MeV Y-90 electrons in metal produces penetrating bremsstrahlung photons requiring thick depleted-uranium/lead casks!",
                "为何半衰期 28.9 年的锶-90 常用于笨重的北极灯塔核电池，却几乎不用于轻量化深空航天器？",
                "其子体 ⁹⁰Y 高能 β⁻ 轰击金属外壳产生极强韧致 X 射线，需数百公斤厚重屏蔽！", "锶-90 一到太空就会冻结停衰变", "锶-90 衰变不产生热量", "航天器禁止携带金属材料",
                "⁹⁰Sr/⁹⁰Y 链发射高达 2.28 MeV 的高速电子，减速制动会产生大量强穿透韧致 X 射线，屏蔽重量远超航天发射载荷容限！");
        q(69, "What huge advantage do Free-Piston Stirling Radioisotope Generators hold over classic Seebeck Thermoelectric MMRTGs?",
                "They require no radioisotope", "They run on solar panels", "Thermal-to-electric efficiency jumps from ~6.3% to ~26%, needing 4× less scarce ²³⁸Pu!", "They work only underwater",
                "Quadrupling conversion efficiency stretches NASA's precious Pu-238 stockpile to fly four times as many outer-planet missions!",
                "相比经典塞贝克温差电偶 MMRTG，新一代自由活塞斯特林同位素电源拥有什么巨大优势？",
                "完全不需要放射性同位素", "靠太阳能板驱动", "热电转换效率由 ~6.3% 跃升至 ~26%，珍贵 ²³⁸Pu 燃料用量锐减四倍！", "只能在深海海底工作",
                "将热电效率提升四倍意味着只需四分之一的 ²³⁸Pu 就能发出同等电力，大幅缓解全球 ²³⁸Pu 产能稀缺瓶颈！");
        q(70, "Which compact gamma emitter (t½ = 73.8 d, 316.5 keV γ) is the worldwide workhorse of portable pipeline & weld radiography?",
                "Hydrogen-3", "Iridium-192 (¹⁹²Ir)", "Carbon-14", "Helium-4",
                "High specific-activity Ir-192 pellets fit inside portable depleted-uranium cameras to radiograph 10–75 mm steel pipeline welds in the field!",
                "哪一种高比活度 γ 源（半衰期 73.8 天、主峰 316.5 keV）是全球石油管道与钢结构现场无损探伤机的绝对主力？",
                "氢-3（氚）", "铱-192（¹⁹²Ir）", "碳-14", "氦-4",
                "¹⁹²Ir 比活度极高、焦点微小且 316.5 keV γ 穿透力正匹配 10–75 mm 工业钢焊缝，广泛装填于便携探伤机！");

        // 2 New Core Nuclides (60 -> 62!)
        pair("guide.nucleolab.nuclide.po210", "Polonium-210 · 138.4 d · 5.30 MeV α Radon Progeny & 140 W/g Heat Source", "钋-210 · 138.4 天 · 5.30 MeV 纯 α 氡子体与高功率热源");
        pair("guide.nucleolab.nuclide.ir192", "Iridium-192 · 73.8 d · 316.5 keV Industrial Gamma Radiography Source", "铱-192 · 73.8 天 · 316.5 keV 工业 γ 射线焊缝探伤主力源");
        pair("guide.nucleolab.stage16", "S16", "十六期");

        // Stage 16 Experiments (exp_93..exp_96) + 4 Encyclopedia Articles
        exp("exp_93_gamma_sterilization_zero_bq", "gamma_sterilization_14",
                "⁶⁰Co Sterilization (0 Bq!)", "⁶⁰Co 工业灭菌与零感生实证",
                "Certify BOTH 3.5 kGy food disinfestation AND 25 kGy ISO 11137 medical sterilization inside a 1:1 Maze Bunker!",
                "在 1:1 工业钴源迷宫辐照室中，分别完成 3.5 kGy 食品保鲜与 25 kGy 医用器械灭菌认证！",
                "Visit /nucleolab applied_nuclear_park (Left Wing 1:1 Bunker): test Maze Door interlock, then certify Spice/Food (3.5 kGy = 0.00 Bq!) AND Medical Syringes (25 kGy)!",
                "前往 /nucleolab applied_nuclear_park 左翼 1:1 辐照室：验证迷宫门联锁后，分别执行食品 3.5 kGy 与医用注射器 25 kGy 辐照认证！",
                "Over 40% of single-use medical supplies are safely gamma-sterilized at 25 kGy with ZERO induced radioactivity!",
                "全球超四成一次性无菌医疗耗材依赖 25 kGy γ 射线安全灭菌，且能量远低于活化门槛、绝无残留放射性！",
                "Industrial Co-60 Gamma Sterilization & Zero Induced Activity", "工业 ⁶⁰Co 全景辐照灭菌与零感生放射性原理",
                "Panoramic Co-60 irradiators house megacurie cobalt pencils submerged under 6 meters of deionized water when workers enter, raising the rack only after concrete labyrinth doors lock. Because Co-60 emits 1.17 and 1.33 MeV gammas — far below the ~8 MeV photonuclear threshold — irradiated food and medical syringes NEVER become radioactive!",
                "工业全景 ⁶⁰Co 辐照站在停机时将数百万居里钴源架安全沉入 6 米深水池；开机前须锁定多折返迷宫混凝土门。因 1.17/1.33 MeV 光子远低于 ~8 MeV 光核活化阈能，被辐照食品与注射器绝不带任何感生放射性！",
                "Use the 1:1 Scale Inspector on the Irradiation Console to inspect the 11×9×11 Concrete Labyrinth Bunker!",
                "手持《1:1 建筑比例巡检仪》验收 11×9×11 迷宫混凝土辐照室，感受工程级安全联锁！");
        exp("exp_94_radon_home_mitigation", "radon_mitigation_14",
                "Indoor Radon-222 ALARA", "家居室内氡-222 监测与降氡",
                "Detect elevated Radon-222 (>148 Bq/m³) on granite bedrock, then slash it below 100 Bq/m³ WHO limit!",
                "先检出花岗岩地下室超标室内氡（>148 Bq/m³），再用底板抽负压与新风将其压至 WHO 100 Bq/m³ 以下！",
                "At /nucleolab applied_nuclear_park Center Bay: test unmitigated Uraniferous Granite (~680 Bq/m³!), then enable Seal Cracks + Sub-Slab Fan + HRV Fresh Air to unlock Po-210!",
                "前往 /nucleolab applied_nuclear_park 中区：先测未治理花岗岩地下室（~680 Bq/m³ 超标！），再启用封缝 + 底板负压风机 + HRV 新风降至安全线并解锁 Po-210！",
                "Radon-222 from natural rock is the largest source of public background radiation — and simple sub-slab ventilation slashes it >90%!",
                "天然岩土析出的氡-222 是公众最大天然辐射来源——而一套简单的底板负压排氡工程即可将肺部剂量砍掉九成以上！",
                "Indoor Radon-222 Progeny & Home Mitigation", "室内氡-222 衰变子体与家居降氡防癌工程",
                "Uranium-238 trace minerals in granite decay through Ra-226 into noble gas Rn-222 (t½ = 3.82 d), which seeps through basement cracks. Inside the lungs, its solid short-lived α daughters (Po-218, Po-214, Po-210) deliver over half of average human natural radiation dose. Active Sub-Slab Depressurization vents soil radon outside before it enters!",
                "花岗岩中微量铀-238 经镭-226 衰变生成惰性氡气（半衰期 3.82 天）渗入底层建筑，其短寿命固体 α 子体（Po-218/214/210）贡献了人类天然本底剂量的一半以上。底板负压抽氡配合新风换气可轻松将其压至 WHO 100 Bq/m³ 以下！",
                "Try the Portable ¹⁹²Ir Gamma Radiography Camera from the Supply Barrel on the iron test wall right behind the Radon bench!",
                "别忘了从补给桶取出《便携式 ¹⁹²Ir 工业探伤机》，右键氡室后方的钢墙透视内部结构并解锁 Ir-192！");
        exp("exp_95_voyager_mmrtg_and_stirling", "mmrtg_stirling_14",
                "Voyager MMRTG & Stirling", "旅行者 MMRTG 与斯特林核电池",
                "Qualify BOTH a 45-year Voyager ²³⁸Pu MMRTG AND a 26% Free-Piston Stirling generator in a 1:1 77 K Chamber!",
                "在 1:1 77 K 热真空舱中，分别完成服役 45 年的旅行者号 ²³⁸Pu MMRTG 与 26% 高效斯特林核电池鉴定！",
                "At /nucleolab applied_nuclear_park Right Wing: compare rejected Sr-90 (420 kg shield!) & decayed Po-210, then qualify Pu-238 Seebeck at Year 45 AND Free-Piston Stirling (26%)!",
                "前往 /nucleolab applied_nuclear_park 右翼 1:1 热真空舱：先对比被拒的 ⁹⁰Sr 与衰变耗尽的 ²¹⁰Po，再分别完成 45 年 ²³⁸Pu 温差电偶与 26% 斯特林电源鉴定！",
                "Radioisotope power lets humanity explore Pluto, Mars dust storms, and interstellar space far beyond solar sunlight!",
                "放射性同位素核电源托举人类穿越火星沙尘暴、飞掠冥王星并驶向太阳系之外的星际深空！",
                "Deep-Space Radioisotope Power: MMRTG vs Free-Piston Stirling", "深空核电池全谱系：从旅行者温差电偶到 26% 斯特林",
                "Beyond Jupiter sunlight drops by 25×–1600×. Pure α-emitting Pu-238 (87.7 yr) generates steady decay heat with minimal shielding, powering Voyager 1 & 2 past 45 years via solid-state Seebeck thermocouples (~6.3%). Next-generation Free-Piston Stirling engines quadruple efficiency to ~26%, while Am-241 (432 yr) offers multi-century missions!",
                "木星轨道之外阳光衰减数十至上千倍。纯 α 衰变的 ²³⁸Pu 几乎免重屏蔽，借无运动部件的塞贝克温差电偶（~6.3%）支撑旅行者号跨越半个世纪；新一代自由活塞斯特林转换效率飙升至 ~26%，而 ²⁴¹Am 则开启四百年级星际续航！",
                "Try switching isotope to Am-241 (432 yr) and running a qualification to unlock the Multi-Century ²⁴¹Am Space Battery achievement!",
                "试试切换核素为 ²⁴¹Am（432 年）并通过鉴定，即可解锁《四百年 ²⁴¹Am 深空长寿电池》成就！");
        exp("exp_96_applied_nuclear_mastery", "applied_nuclear_14",
                "Applied Nuclear Mastery", "应用核科技十六期大满贯",
                "Complete Gamma Sterilization, Radon Mitigation, and Deep-Space MMRTG across all 16 stages (96/96)!",
                "圆满完成工业钴源灭菌、家居降氡 ALARA 与深空 MMRTG/斯特林三大应用实验，集齐十六期 96/96 全图鉴！",
                "Complete Experiments 93, 94, and 95 in /nucleolab applied_nuclear_park, discover Po-210 & Ir-192, and scan a wall with the ¹⁹²Ir Radiography Camera!",
                "在 /nucleolab applied_nuclear_park 通关实验 93、94、95，解锁 Po-210 与 Ir-192，并体验 ¹⁹²Ir 隔墙探伤机！",
                "96/96 GUIDED EXPERIMENTS, 62/62 CORE NUCLIDES, 19/19 1:1 MONUMENTS & 75/75 ACHIEVEMENTS COMPLETE!",
                "十六期 96/96 实验、62/62 核心核素、19/19 真实比例巨型设施与 75/75 原版成就圆满达成！",
                "Nuclear Technology Serving Everyday Life & Deep Space", "核科技惠及民生与星辰大海",
                "Nuclear science is far more than reactors and colliders: Co-60 keeps surgical theaters sterile with zero residual radiation, radon fans silently save tens of thousands of lives in ordinary homes, Ir-192 guards steel pipelines, and Pu-238 carries human spacecraft into interstellar space.",
                "核科学远不止反应堆与对撞机：⁶⁰Co 默默守护全球手术室无菌耗材且零辐射残留，降氡风机在寻常百姓家中护佑肺部健康，¹⁹²Ir 探伤机把关钢铁管道安全，²³⁸Pu 核电池则陪伴人类探测器迈向星际深空。",
                "Check all 19 true 1:1 monumental facilities and test your knowledge across 70 Physics Quiz questions!",
                "打卡全部 19 座 1:1 巨型实景建筑，并向 70 题核物理全能考场发起冲锋！");

        // Commands
        pair("command.nucleolab.applied_nuclear_park",
                "Walkable 29×10×16 Applied Nuclear Industry & Home Safety Park built! Inspect the 1:1 Co-60 Gamma Sterilization Bunker (left), Radon-222 Basement Lab (center), and 1:1 77 K MMRTG Thermal-Vacuum Bay + ¹⁹²Ir Radiography Barrel (right) at %s, %s, %s.",
                "29×10×16 应用核工业与家居核安全园区已建成！左翼 1:1 ⁶⁰Co 迷宫辐照灭菌站、中区家居氡-222 降氡实验室、右翼 1:1 77 K 深空 MMRTG 热真空舱与 ¹⁹²Ir 探伤机箱，中心位于 %s，%s，%s！");
        pair("command.nucleolab.demo_gamma_bunker_1to1", "Walkable 1:1 11×9×11 Industrial ⁶⁰Co Labyrinth Gamma Sterilization Bunker built at %s, %s, %s!", "1:1（11×9×11）工业 ⁶⁰Co 迷宫混凝土全景辐照灭菌室已建于 %s，%s，%s！");
        pair("command.nucleolab.demo_mmrtg_1to1", "Walkable 1:1 9×7×9 Interplanetary MMRTG & Stirling 77 K Thermal-Vacuum Chamber built at %s, %s, %s!", "1:1（9×7×9）深空 MMRTG/斯特林 77 K 热真空试验舱已建于 %s，%s，%s！");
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
