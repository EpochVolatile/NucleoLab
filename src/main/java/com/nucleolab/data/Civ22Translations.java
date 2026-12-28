package com.nucleolab.data;

import java.util.function.BiConsumer;

/**
 * Complete Bilingual (en_us / zh_cn) Strings for NucleoLab 22.0.0 — Nuclear Civilization & Extreme Frontier Pavilion:
 *  - 24 Stages (exact 4x6 Notebook grid!), EXACT 160 Visible Achievements, 128 Guided Experiments,
 *    EXACT 80 Core Nuclides (h2, he3), EXACT 42 True 1:1 Monuments (Full 6/6 BlueprintView Page 19!),
 *    33-Mode Trophy, 180 Compat Recipes!
 *  - 1:1 11x9x11 Heavy-Water (D2O) Girdler-Sulfide Isotope Separation Tower (32 C / 130 C H2S Exchange!)
 *  - 1:1 11x9x11 Aneutronic D-He3 / p-B11 Field-Reversed Configuration (FRC) & Direct Electrostatic Converter
 *  - 1:1 11x9x11 Nuclear Desalination & Zero-Carbon District-Heating Cogeneration Plant (0.00 Bq/L 3-Loop Barrier!)
 *  - Survival Portable Drinking-Water & Coolant Tritium Quality Tester + Reactor-Grade 99.75% D2O Ampoule
 */
final class Civ22Translations {
    private final boolean chinese;
    private final BiConsumer<String, String> add;

    Civ22Translations(boolean chinese, BiConsumer<String, String> add) {
        this.chinese = chinese;
        this.add = add;
    }

    private void pair(String key, String en, String zh) {
        add.accept(key, chinese ? zh : en);
    }

    void addAll() {
        // Items & Blocks
        pair("item.nucleolab.tritium_water_tester", "WHO Drinking-Water & Coolant Tritium Tester", "饮用水与冷却剂氚活度巡检仪 (WHO 10,000 Bq/L)");
        pair("item.nucleolab.deuterated_water_ampoule", "Reactor-Grade 99.75% D₂O Heavy-Water Ampoule", "堆级 99.75% 重水 (D₂O) 安瓿瓶");
        pair("block.nucleolab.girdler_sulfide_column", "1:1 Girdler-Sulfide H₂S/H₂O Exchange Column", "1:1 格德勒-硫化物 (GS) 双温重水交换塔壁");
        pair("block.nucleolab.frc_direct_converter_ring", "1:1 Aneutronic FRC Direct Electrostatic Ring", "1:1 无中子 FRC 直接静电/磁感应能量转换环");
        pair("block.nucleolab.med_desalination_evaporator", "1:1 12-Effect Nuclear MED Desalination Evaporator", "1:1 核能 12 效多效蒸馏 (MED) 海水淡化蒸发器");
        pair("block.nucleolab.heavy_water_tower_console", "Heavy-Water (D₂O) Girdler-Sulfide Tower Console", "重水 (D₂O) 格德勒-硫化物同位素分离塔控制台");
        pair("block.nucleolab.aneutronic_frc_console", "Aneutronic D–³He / p–¹¹B FRC Direct Converter", "无中子 D–³He / p–¹¹B 场反位形 (FRC) 聚变台");
        pair("block.nucleolab.nuclear_cogeneration_console", "Nuclear Desalination & District-Heating CHP Console", "核能海水淡化与零碳城市集中供热联产控制台");

        // Trophy Pedestal New Modes 30, 31, 32 (33 total!)
        pair("frontier.nucleolab.trophy.mode_30", "Hologram #31: Girdler-Sulfide 32 °C / 130 °C D₂O Towers", "全息纪念碑 #31：格德勒-硫化物 32 °C / 130 °C 重水双温塔");
        pair("frontier.nucleolab.trophy.mode_31", "Hologram #32: Aneutronic D–³He / p–¹¹B FRC Direct Converter", "全息纪念碑 #32：无中子 D–³He / p–¹¹B FRC 直接发电装置");
        pair("frontier.nucleolab.trophy.mode_32", "Hologram #33: 0.00 Bq/L Nuclear Desalination & City CHP", "全息纪念碑 #33：零活度三回路核能海水淡化与城市供热中心");

        // BlueprintView Page 19 Final 3 Monuments (#40, #41, #42 -> EXACT 42/42 FULL 6/6 GRID!)
        pair("ui2.nucleolab.mono.heavy_water_tower_1to1", "Girdler-Sulfide D₂O Separation Tower", "格德勒-硫化物重水 (D₂O) 分离塔");
        pair("ui2.nucleolab.mono.aneutronic_frc_1to1", "Aneutronic D–³He / p–¹¹B FRC Direct", "无中子 D–³He / p–¹¹B FRC 聚变台");
        pair("ui2.nucleolab.mono.nuclear_desalination_1to1", "Nuclear Desalination & City CHP", "核能海水淡化与城市零碳供热厂");

        // Survival Drinking-Water & Coolant Tritium Quality Tester
        pair("civ22.nucleolab.tester.tip", "Right-click by water or a CHP controller for a simulated tritium reading. WHO guidance level for drinking water is 10,000 Bq/L.", "在水体或热电联产控制台旁右键查看模拟氚活度浓度。WHO 饮用水氚指导值为 10,000 Bq/L。");
        pair("civ22.nucleolab.tester.med_zero", "Model output for %s working controllers · tritium 0.00 Bq/L", "模拟结果 · %s 座控制台联锁正常，产品水氚活度浓度 0.00 Bq/L");
        pair("civ22.nucleolab.tester.natural_bg", "Simulated water background · tritium %s Bq/L", "水体模拟本底 · 氚活度浓度 %s Bq/L");
        pair("civ22.nucleolab.tester.no_water", "No water or CHP controller nearby.", "附近没有水体或联产控制台。");
        pair("civ22.nucleolab.tester.hold", "Reading unavailable. Check the controller, barrier and monitor.", "读数不可用。请检查控制台、隔离回路和监测仪。");
        pair("civ22.nucleolab.status.teaching_batch", "Teaching batch complete. Build the full tower to reach 99.75%.", "教学批次完成。搭建全尺寸塔可达到 99.75%。");

        // Upgraded Survival Academician's Mastery Medallion (22.1.0)
        pair("civ22.nucleolab.medallion.tip", "Right-Click: Live NucleoLab Mastery Scorecard & Next Experiment · Shift+Right-Click: 60 s Facility Tour Focus (Speed + Night Vision)!", "右键：查看核理视界实时进度总榜与下一项推荐实验 · 潜行+右键：开启 60 秒大型 1:1 设施巡馆专注（速度+夜视）！");
        pair("civ22.nucleolab.medallion.scorecard", "NucleoLab Mastery: Exps %s/%s · Nuclides %s/%s · Achievements %s/%s · StdModel %s/%s · Detectors %s/%s", "核理视界总榜：实验 %s/%s · 核心核素 %s/%s · 成就 %s/%s · 标准模型 %s/%s · 探测器 %s/%s");
        pair("civ22.nucleolab.medallion.next", "Next Recommended Experiment (#%s): %s", "下一项推荐探索实验（#%s）：%s");
        pair("civ22.nucleolab.medallion.complete", "GRAND MASTER! Every single experiment in NucleoLab 22.1 has been completed!", "核科学大宗师！你已通关《核理视界 22.1》全部引导实验！");
        pair("civ22.nucleolab.medallion.focus", "Academician's Facility Tour Focus Active (60 s Speed + Night Vision)!", "院士巡馆专注已激活（60 秒速度 I + 夜视，畅游 1:1 巨型地下与科研场馆）！");

        // 22.2.0 Quiz Anti-Spoiler Fix, Personal OSL Film-Badge & Student Classroom Commands
        pair("civ22.nucleolab.quiz.header", "Q %s/%s · Streak %s · Solved %s", "%s/%s · 连胜 %s · 已解 %s");
        pair("civ22.nucleolab.quiz.no_spoiler", "Select an answer on the left to test your nuclear physics mastery and unlock the detailed explanation!", "请在左侧作答以检验你的核物理功底，提交后将即时解锁完整物理解析（防剧透模式）！");
        pair("civ22.nucleolab.badge.tip", "Use for simulated dose and time to target. Shift-use for ALARA and armor.", "右键查看游戏剂量和目标时间估算，潜行右键查看 ALARA 和护甲屏蔽率。");
        pair("civ22.nucleolab.badge.reading", "Game OSL · after armor %s µSv/h [α %s · β %s · γ %s · n %s] · Today %s/100 µSv · At this rate %s to target", "游戏 OSL · 护甲后 %s µSv/h [α %s · β %s · γ %s · n %s] · 今日 %s/100 µSv · 按当前速率距目标 %s");
        pair("civ22.nucleolab.badge.alara_rules", "ALARA Golden Rules: Time · Distance (1/r²) · Shielding (Paper α / Glass β / Lead γ / Water n) · Lead-Borated Exosuit: %s/4 pcs (γ −%s%% · n −%s%%)", "ALARA 外照射三原则：时间 · 距离 (1/r²) · 屏蔽（纸挡 α / 玻璃挡 β / 铅挡 γ / 水与石蜡慢化中子）· 当前铅硼外骨骼：%s/4 件（γ −%s%% · 中子 −%s%%）");
        pair("nucleolab.build.next", "Keep facing %s · Y relative to console %s · %s ×%s on this layer · Next (%s, %s, %s) · %s left", "保持面向%s · 相对控制台高度 %s · 本层还需 %s ×%s · 下一格 (%s, %s, %s) · 共缺 %s 格");
        pair("nucleolab.build.unloaded", "Unloaded section. Move closer and check again.", "区块未加载，靠近后重新检查。");
        pair("nucleolab.build.south", "south", "南");
        pair("nucleolab.build.north", "north", "北");
        pair("nucleolab.build.east", "east", "东");
        pair("nucleolab.build.west", "west", "西");
        pair("ui.nucleolab.expand_hint", "Hover for experiment notes", "悬停查看实验说明");
        pair("command.nucleolab.handbook_full", "Free an inventory slot to collect a notebook.", "请先腾出一个背包格再领取手札。");
        pair("command.nucleolab.handbook_granted", "Replacement NucleoLab Field Notebook added to your inventory! Open it to explore all 24 stages & 42 1:1 blueprints.", "已为你补发一本《核理实验手札》！打开即可浏览全部 24 期实验与 42 座 1:1 巨型蓝图。");
        pair("command.nucleolab.handbook_owned", "You already carry a NucleoLab Field Notebook in your inventory.", "你的背包中已经携带《核理实验手札》。");

        // 1. Heavy-Water (D2O) Girdler-Sulfide Isotope Separation Tower Console
        pair("civ22.nucleolab.d2o.btn_route", "GS / NH₃ / Elec", "GS/氨交换/电解");
        pair("civ22.nucleolab.d2o.btn_cold", "32 °C Cold", "32°C冷塔富集");
        pair("civ22.nucleolab.d2o.btn_hot", "130 °C Hot", "130°C热塔回流");
        pair("civ22.nucleolab.d2o.btn_h2s", "H₂S Interlock", "H₂S密闭联锁");
        pair("civ22.nucleolab.d2o.btn_dist", "Vacuum Distill", "真空精馏提纯");
        pair("civ22.nucleolab.d2o.btn_run", "Run Separation", "产出99.75%重水");
        pair("civ22.nucleolab.d2o.route.gs_h2s", "Route: Girdler-Sulfide H₂S/H₂O (α=2.33/1.80)", "工艺：格德勒-硫化物双温交换 (α=2.33/1.80)");
        pair("civ22.nucleolab.d2o.route.nh3_h2", "Route: NH₃/H₂ Catalytic Exchange (α=3.60)", "工艺：液氨-氢催化同位素交换 (α=3.60)");
        pair("civ22.nucleolab.d2o.route.electrolysis", "Route: Historic Vemork Electrolysis (α=6.0)", "工艺：历史水电解级联法 (α=6.0 高电耗)");
        pair("civ22.nucleolab.d2o.purity", "Purity: %s%% D₂O · Net α_C/α_H = %s", "重水丰度：%s%% D₂O · 净分离比 %s");
        pair("civ22.nucleolab.d2o.mod", "Moderating Ratio: %s · %s MWh/kg", "慢化比：%s · 能耗 %s MWh/kg");
        pair("civ22.nucleolab.d2o.plot", "Axial Deuterium Enrichment Profile (Cold ↔ Hot)", "塔内轴向氘富集分布曲线（冷塔 ↔ 热塔抽出口）");
        pair("civ22.nucleolab.d2o.hint", "Natural water holds only 0.015% D! Girdler-Sulfide uses 32 °C Cold (α=2.33) + 130 °C Hot (α=1.80) H₂S columns + Vacuum Distillation to reach 99.75% CANDU reactor-grade D₂O!", "天然水中氘仅占 0.015%！格德勒-硫化物法借 32 °C 冷塔富集、130 °C 热塔汽提回流配合真空精馏，将其提纯至 99.75% CANDU 堆级重水！");
        pair("civ22.nucleolab.status.h2s_interlock_trip", "TOXIC H₂S CONTAINMENT OPEN! Interlock Tripped — Close Loop!", "剧毒硫化氢 H₂S 密闭联锁触发！请立即合上全密闭监测回路！");
        pair("civ22.nucleolab.status.no_thermal_gradient", "Zero ΔT Thermal Gradient! Both 32 °C Cold & 130 °C Hot Towers Required!", "缺少冷热温差梯度（α_C/α_H = 1.0）！须同时运行 32 °C 冷塔与 130 °C 热塔！");
        pair("civ22.nucleolab.status.pre_enriched_needs_distill", "Pre-Enriched ~18% D₂O Only — Enable Vacuum Distillation for 99.75%!", "当前仅预富集至 ~18% D₂O — 请开启真空精馏升至 99.75% 堆级纯度！");
        pair("civ22.nucleolab.status.reactor_grade_d2o", "Model target reached · D₂O ≥ 99.75%", "达到模型目标 · 重水纯度 ≥ 99.75%");

        // 2. Aneutronic D-He3 / p-B11 FRC & Direct Electrostatic Converter Console
        pair("civ22.nucleolab.frc.btn_fuel", "D-T / D-³He / p-¹¹B", "切换聚变燃料");
        pair("civ22.nucleolab.frc.btn_beta", "β=0.85 FRC", "高β FRC压缩");
        pair("civ22.nucleolab.frc.btn_dir", "Direct Conv.", "直接静电发电");
        pair("civ22.nucleolab.frc.btn_hoti", "Ti >> Te Mode", "热离子降韧致");
        pair("civ22.nucleolab.frc.btn_run", "Fire FRC Pulse", "触发无中子脉冲");
        pair("civ22.nucleolab.frc.fuel.dt", "Fuel: D + T → ⁴He + n (15 keV · 80% Neutrons)", "燃料：D + T（15 keV · 80% 能量为快中子）");
        pair("civ22.nucleolab.frc.fuel.d_he3", "Fuel: D + ³He → ⁴He + p (60 keV · <5% Neutrons!)", "燃料：D + ³He（60 keV · 95% 带电粒子！）");
        pair("civ22.nucleolab.frc.fuel.p_b11", "Fuel: p + ¹¹B → 3 ⁴He (180 keV · <0.1% Neutrons!)", "燃料：p + ¹¹B → 3α（180 keV · 几近零中子！）");
        pair("civ22.nucleolab.frc.eff", "Electric Eff: %s%% · Neutron Share: %s%%", "发电效率：%s%% · 中子份额：%s%%");
        pair("civ22.nucleolab.frc.brem", "FRC β = %s · P_fusion / P_brem = %s", "FRC 比压 β = %s · 聚变/韧致比 = %s");
        pair("civ22.nucleolab.frc.plot", "Fusion Reactivity vs Bremsstrahlung Margin (10–200 keV)", "聚变反应率 vs 韧致辐射净裕度曲线 (10–200 keV)");
        pair("civ22.nucleolab.frc.hint", "D–³He puts ~95% energy into charged protons & α particles, enabling ~68% direct inductive/electrostatic power! p–¹¹B needs hot-ion (Ti >> Te) decoupling to beat Z_eff² Bremsstrahlung!", "D–³He 聚变将约 95% 能量释放给带电质子与 α，可直接磁感应/静电发电（效率 ~68%）！p–¹¹B 须靠热离子冷电子 (Ti ≫ Te) 突破 Z_eff² 韧致辐射墙！");
        pair("civ22.nucleolab.status.low_beta_loss", "Low-β Confinement Collapsed! Engage Colliding-Plasmoid β≈0.85 FRC!", "低 β 约束塌陷！请启用对撞等离子体团高 β ≈ 0.85 FRC 磁压缩！");
        pair("civ22.nucleolab.status.bremsstrahlung_wall", "p–¹¹B BREMSSTRAHLUNG WALL (P_brem > P_fus)! Enable Ti >> Te Decoupling!", "p–¹¹B 撞上韧致辐射墙（辐射损失大于聚变）！请启用热离子冷电子解耦！");
        pair("civ22.nucleolab.status.dt_neutron_steam_only", "D–T Baseline: 80% 14.1 MeV Neutrons Force 35% Steam — Switch to D–³He / p–¹¹B!", "D–T 基线：80% 能量为 14.1 MeV 快中子仅能 35% 蒸汽发电 — 请换用 D–³He 或 p–¹¹B！");
        pair("civ22.nucleolab.status.steam_limited_no_direct", "Charged Products Wasted as Heat! Enable Direct Electrostatic Converter!", "带电产物白白降级为热能！请开启直接静电/磁感应能量回收器！");
        pair("civ22.nucleolab.status.dhe3_direct_recovery", "D–³He DIRECT RECOVERY LOCKED: ~68% ELECTRIC EFF & <5% NEUTRONS!", "D–³He 直接能量回收锁定：发电效率跃升至 ~68%，中子份额 < 5%！");
        pair("civ22.nucleolab.status.pb11_aneutronic_lock", "p–¹¹B ANEUTRONIC WINDOW UNLOCKED: <0.1% NEUTRONS & BREMSSTRAHLUNG BEATEN!", "p–¹¹B 终极无中子窗口打通：中子 < 0.1%，成功跨越韧致辐射壁垒！");

        // 3. Nuclear Desalination & District-Heating Cogeneration Plant Console
        pair("civ22.nucleolab.chp.btn_mode", "Elec / MED / City", "纯电/淡化/供热");
        pair("civ22.nucleolab.chp.btn_bar", "3-Loop Barrier", "三回路物理屏障");
        pair("civ22.nucleolab.chp.btn_posp", "P_clean > P_steam", "正压差防逆漏");
        pair("civ22.nucleolab.chp.btn_mon", "Online ³H Mon.", "在线氚监测");
        pair("civ22.nucleolab.chp.btn_run", "Dispatch City", "向城市供水供暖");
        pair("civ22.nucleolab.chp.mode.elec_only", "Mode: Electricity Only (67% Heat Rejected)", "模式：纯发电模式（67% 低品位废热排海）");
        pair("civ22.nucleolab.chp.mode.med_desal", "Mode: 12-Effect MED Seawater Desalination", "模式：核能 12 效多效蒸馏 (MED) 海水淡化");
        pair("civ22.nucleolab.chp.mode.city_chp", "Mode: Warm-Nuclear District Heat + MED Desal", "模式：“暖核一号”零碳城市集中供暖 + 海水淡化联产");
        pair("civ22.nucleolab.chp.eff", "CHP Utilization: %s%% · Product: %s Bq/L", "综合热效率：%s%% · 产品水活度：%s Bq/L");
        pair("civ22.nucleolab.chp.output", "Water: %sk m³/day · Heat: %s MWth", "日产淡水：%s 千吨 · 供暖负荷：%s MWth");
        pair("civ22.nucleolab.chp.plot", "12-Effect MED Cumulative Distillate Cascade", "12 效多效蒸馏 (MED) 逐级淡水产率与余热梯级利用");
        pair("civ22.nucleolab.chp.hint", "The model requires a barrier, positive pressure and active monitoring. A simulated zero cannot certify drinking water.", "模型要求隔离回路、正压差和在线监测同时有效。模拟零值无法证明实际饮水安全。");
        pair("civ22.nucleolab.status.elec_only_waste_heat", "Electricity-Only Mode (33% Eff) — Switch to MED Desalination or City CHP!", "当前为纯发电模式（热效率 33%）— 请切换至海水淡化或城市热电水联产！");
        pair("civ22.nucleolab.status.missing_barrier_loop", "INTERLOCK BLOCK: 3-Loop Intermediate Barrier Required Before Municipal Supply!", "安全联锁拒绝供水：向城市供水供暖前必须接入中间第三物理隔离回路！");
        pair("civ22.nucleolab.status.pressure_reversal_interlock", "PRESSURE INTERLOCK: Keep P_clean > P_steam So Radioactivity Can Never Cross!", "正压差联锁阻断：必须保持净水侧压力高于蒸汽侧，从物理上杜绝任何外泄可能！");
        pair("civ22.nucleolab.status.monitor_offline_hold", "Product Held in Buffer Tank — Enable Online Liquid-Scintillation ³H Monitor!", "产品暂存缓冲罐 — 请开启在线液闪氚活度连续监测仪后再外送！");
        pair("civ22.nucleolab.status.safe_zero_bq_delivery", "MUNICIPAL CHP CERTIFIED: 0.00 Bq/L PURE WATER & ZERO-CARBON CITY HEAT!", "和平核能联产达标：0.00 Bq/L 零活度纯净淡水与零碳城市集中供暖稳定外送！");

        // 10 New Visible Vanilla Achievements (150 -> EXACT 160 Achievements!)
        ach("girdler_sulfide_d2o_9975", "Bithermal Alchemy: 99.75% Heavy Water (D₂O)", "Enrich natural 0.015% Deuterium water to 99.75% CANDU reactor-grade D₂O via Girdler-Sulfide & vacuum distillation (unlocks H-2)!", "双温炼金术：99.75% 堆级重水 (D₂O)", "通过 32 °C/130 °C 格德勒-硫化物交换与真空精馏将天然水提纯至 99.75% CANDU 堆级重水（解锁 H-2）！");
        ach("candu_heavy_water_tower", "1:1 Heavy-Water Isotope Architect", "Produce 99.75% D₂O inside a full 1:1 Girdler-Sulfide Heavy-Water Separation Tower!", "1:1 巨型重水同位素分离塔建筑师", "在完整 1:1 格德勒-硫化物重水分离塔内稳定产出 99.75% 堆级重水！");
        ach("dhe3_aneutronic_direct", "68% Direct Power: Aneutronic D–³He FRC", "Fire a high-β D–³He Field-Reversed Configuration with direct electrostatic energy recovery (unlocks He-3)!", "68% 直接发电：无中子 D–³He FRC", "在 1:1 FRC 装置点燃高 β D–³He 聚变并启用直接静电能量回收（解锁 He-3）！");
        ach("pb11_bremsstrahlung_slayer", "Slayer of the Bremsstrahlung Wall: p–¹¹B", "Beat Z_eff² Bremsstrahlung radiation with Ti >> Te hot-ion decoupling to lock <0.1% neutron p–¹¹B fusion!", "突破韧致辐射壁垒：p–¹¹B 无中子聚变", "启用热离子冷电子解耦 (Ti ≫ Te) 克服 Z_eff² 韧致辐射壁垒，点亮中子 <0.1% 的 p–¹¹B 聚变！");
        ach("med_zero_bq_desalination", "0.00 Bq/L Pure Ocean-to-Tap Nuclear Desalination", "Produce 120,000 m³/day drinking water via 12-effect MED with a positive-pressure 3-loop barrier!", "0.00 Bq/L 零活度核能海水淡化", "借助三回路正压物理隔离屏障运行 12 效核能海水淡化，稳定产出 0.00 Bq/L 饮用水！");
        ach("warm_nuclear_city_chp", "Warm Nuclear #1: >80% Zero-Carbon City CHP", "Deliver combined zero-carbon nuclear district heating and freshwater desalination above 80% thermal utilization!", "“暖核一号”：>80% 核能零碳城市热电水联产", "实现核能城市集中供暖与海水淡化联合外送，综合热能利用率突破 80%！");
        ach("who_tritium_water_guardian", "WHO 10,000 Bq/L Water Quality Guardian", "Audit freshwater purity with the Drinking-Water & Coolant Tritium Quality Tester!", "WHO 饮用水核安全守护者", "使用《饮用水与冷却剂氚活度巡检仪》实测核能淡化水与天然水体氚活度！");
        ach("nuclide_cartographer_80", "Grand Sovereign of All 80 Core Nuclides!", "Discover ALL 80 core nuclides including the complete light fusion family (¹H, ²H, ³H, ³He, ⁴He) through ²⁵²Cf!", "80 核心核素全景终极宗师！", "集齐囊括轻核聚变完整家族（¹H、²H、³H、³He、⁴He）直至 ²⁵²Cf 的全部 80 种核心核素！");
        ach("monumental_42_architect", "Architect of 42 Monuments", "Use the Scale Inspector to verify 42 different complete monument designs.", "42 座大型装置建筑师", "用比例巡检仪验收 42 种不同的完整大型装置。");
        ach("nuclear_civilization_160_crown", "NucleoLab 22.0 Supreme 160-Achievement / 128-Exp Legend!", "Complete ALL 128 guided experiments across 24 stages AND all 80 core nuclides — 160/160 Civilization Legend!", "核理视界 22.0：160 成就 × 128 实验核文明无上至尊！", "通关全部 24 期 128 项引导实验与 80 种核心核素，圆满登顶 160/160 成就核文明殿堂！");

        // 2 New Core Nuclides (78 -> EXACT 80!) + Stage 24 Label
        pair("guide.nucleolab.nuclide.h2", "Deuterium (Hydrogen-2 / D) · Stable (0.015% of Water) · Heavy-Water CANDU Moderator (D₂O) & Primary D–T / D–³He Fusion Fuel", "氘（氢-2 / D）· 稳定核（占天然氢 0.015%）· 重水堆慢化剂 (D₂O) 与 D–T / D–³He 核聚变核心燃料");
        pair("guide.nucleolab.nuclide.he3", "Helium-3 · Stable (Tritium Daughter & Lunar Regolith) · Gold-Standard Neutron Detector Gas & Clean Aneutronic D–³He Fusion Fuel", "氦-3 · 稳定核（氚衰变产物与月壤宝藏）· 顶级热中子探测气体与清洁无中子 D–³He 聚变燃料");
        pair("guide.nucleolab.stage24", "S24", "二十四期");

        // Stage 24 Experiments (exp_125..exp_128 -> 128 TOTAL across 24 COMPLETE STAGES!)
        exp("exp_125_heavy_water_girdler_sulfide", "d2o_22",
                "Heavy Water (D₂O) Girdler-Sulfide Tower", "重水 (D₂O) 格德勒-硫化物分离塔",
                "Enrich natural 0.015% Deuterium water to 99.75% reactor-grade D₂O inside a 1:1 Girdler-Sulfide Tower (unlocks H-2)!",
                "在 1:1 格德勒-硫化物双温分离塔中将天然水提纯至 99.75% 堆级重水（解锁 H-2）！",
                "Visit /nucleolab civilization_pavilion Left Wing: keep 32 °C Cold + 130 °C Hot + H₂S Interlock + Vacuum Distill ON, then click Run Separation!",
                "前往 /nucleolab civilization_pavilion 左翼：开启 32 °C 冷塔 + 130 °C 热塔 + H₂S 密闭联锁 + 真空精馏，点击产出 99.75% 重水！",
                "Quantum zero-point energy shifts create α_C = 2.33 at 32 °C vs α_H = 1.80 at 130 °C, driving continuous isotope enrichment without exotic membranes!",
                "氢氘量子零点能差令冷热双塔分离系数分别为 2.33 与 1.80，借温差闭环连续提纯重水！",
                "Heavy Water (D₂O) Engineering: How Quantum Zero-Point Energy Powers CANDU Reactors", "重水工程解密：量子零点能如何造就 99.75% CANDU 堆级重水",
                "Because Deuterium (²H) already carries a neutron, its thermal-neutron absorption cross-section is ~600× lower than ordinary Hydrogen (¹H), giving 99.75% D₂O a moderating ratio of ~5,670 vs ~71 for light water! Industrial plants enrich 150 ppm natural water via the bithermal Girdler-Sulfide H₂S/H₂O exchange between 32 °C cold towers (α=2.33) and 130 °C hot towers (α=1.80) under strict H₂S containment, finished by vacuum distillation!",
                "氘核因已含一颗中子，其热中子吸收截面比普通轻氢低约 600 倍，使 99.75% 重水慢化比高达 ~5,670（轻水仅 ~71），令重水堆可直接烧天然铀！工业上通过严格密闭的 32 °C 冷塔（α=2.33）与 130 °C 热塔（α=1.80）H₂S 格德勒-硫化物双温交换配合真空精馏，将 150 ppm 天然水浓缩至堆级重水！",
                "Try toggling off the 130 °C Hot Tower or H₂S Interlock to experience real bithermal thermodynamics and chemical-plant safety!",
                "试着关闭 130 °C 热塔或 H₂S 密闭联锁，亲历双温热力学失衡与化工安全停机逻辑！");
        exp("exp_126_aneutronic_frc_direct_power", "frc_22",
                "Aneutronic D–³He & p–¹¹B FRC Direct Power", "无中子 D–³He 与 p–¹¹B FRC 直接发电",
                "Lock both D–³He (~68% direct recovery, unlocks He-3) and hot-ion p–¹¹B (<0.1% neutrons) inside the 1:1 FRC Direct Converter!",
                "在 1:1 FRC 装置先后打通 D–³He 直接发电（效率 ~68%，解锁 He-3）与热离子 p–¹¹B 无中子窗口！",
                "At /nucleolab civilization_pavilion Center Wing: fire D–³He with β=0.85 FRC + Direct Converter, then switch to p–¹¹B + Ti >> Te Mode and fire again!",
                "前往 /nucleolab civilization_pavilion 中区：先以高 β FRC + 直接发电点火 D–³He，再切至 p–¹¹B 并启用热离子降韧致模式点火！",
                "Charged fusion products bypass Carnot steam limits via direct inductive/electrostatic conversion, while p–¹¹B demands non-thermal Ti >> Te to beat Bremsstrahlung!",
                "带电聚变产物可绕开卡诺蒸汽机直接电磁发电，而 p–¹¹B 必须依靠非热平衡 Ti ≫ Te 跨越韧致辐射壁垒！",
                "Aneutronic Fusion: Direct Energy Conversion and the Bremsstrahlung Radiation Wall", "无中子聚变：直接能量转换与韧致辐射物理壁垒",
                "While D–T ignites easiest at 15 keV, 80% of its energy escapes in 14.1 MeV neutrons that activate reactor walls and cap steam efficiency near 35%. Advanced D–³He (60 keV) releases 95.8% energy as charged protons and alphas convertible directly at ~68% efficiency in high-β FRC machines. Proton-Boron (p–¹¹B, 180 keV) cuts neutrons below 0.1%, yet higher Z_eff = 2.6 amplifies Bremsstrahlung radiation (∝ Z_eff² √Te), demanding hot-ion / cool-electron (Ti >> Te) physics!",
                "D–T 聚变虽最易在 15 keV 点火，但 80% 能量由 14.1 MeV 快中子带走，不仅活化结构材料还受限于 ~35% 蒸汽效率。D–³He（60 keV）将 95.8% 能量赋予带电质子与 α 粒子，在高 β 场反位形中可借直接电磁/静电回收实现 ~68% 发电效率；p–¹¹B 更可将中子压至 <0.1%，但高有效电荷 Z_eff=2.6 引发剧烈韧致辐射，须借助热离子冷电子非平衡态方能突破！",
                "Toggle Ti >> Te OFF on p–¹¹B to see the famous textbook Rider/Nevins Bremsstrahlung Wall appear live!",
                "试着在 p–¹¹B 模式下关闭热离子解耦，直击核聚变教科书经典的韧致辐射墙！");
        exp("exp_127_nuclear_desalination_chp", "desal_22",
                "0.00 Bq/L Nuclear Desalination & City CHP", "0.00 Bq/L 核能海水淡化与城市零碳供暖",
                "Run both 12-Effect MED Desalination and Warm-Nuclear City CHP above 80% thermal efficiency with strict 0.00 Bq/L 3-loop barrier protection!",
                "在三回路正压屏障守护下分别运行 12 效海水淡化与“暖核一号”城市热电水联产，实现 >80% 综合效率与 0.00 Bq/L 零活度外送！",
                "At /nucleolab civilization_pavilion Right Wing: verify 3-Loop Barrier + P_clean > P_steam + Online ³H Monitor ON, dispatch MED Desalination and City CHP, then audit with the Tritium Water Tester!",
                "前往 /nucleolab civilization_pavilion 右翼：开启三回路屏障 + 正压差 + 在线氚监测，先后外送海水淡化与城市联产，再用氚活度巡检仪现场核验！",
                "A clean tertiary loop kept at higher pressure than secondary steam physically prevents radioactivity from ever reaching drinking water or home radiators!",
                "中间洁净第三回路压力始终高于二回路蒸汽，从物理定律层面彻底隔绝放射性，令核能淡水与暖气保持 0.00 Bq/L！",
                "Peaceful Nuclear Civilization: Seawater Desalination & Zero-Carbon District Heating", "和平核能造福民生：核能海水淡化与“暖核一号”零碳城市供暖",
                "Electricity-only nuclear plants reject ~67% of reactor heat at low condenser temperatures. Extracting 110 °C low-pressure exhaust steam into 12-effect Multi-Effect Distillation (MED) evaporators and municipal heating grids — as demonstrated by China's Haiyang 'Warm Nuclear #1' project — boosts total thermal utilization above 82%! A pressurized intermediate barrier loop (P_clean > P_steam) plus online liquid-scintillation monitoring gives a simulated 0.00 Bq/L tritium reading (WHO guidance level 10,000 Bq/L).",
                "纯发电核电站约有 67% 低品位余热排入大海。像中国海阳“暖核一号”等核能综合利用工程一样，抽取 110 °C 低压抽汽驱动 12 效多效蒸馏海水淡化与城市集中供暖，可将核能综合热利用率从 33% 跃升至 82% 以上！本教学模型在隔离、正压和监测均有效时显示模拟氚浓度 0.00 Bq/L。",
                "Pick up the WHO Tritium Water Tester from the center barrel and right-click near the MED Evaporators to verify 0.00 Bq/L!",
                "从中央补给桶取出《饮用水与冷却剂氚活度巡检仪》，靠近海水淡化蒸发器右键亲自核验 0.00 Bq/L！");
        exp("exp_128_nuclear_civilization_crown", "civ_22_crown",
                "24-Stage · 160-Ach · 42-Monument · 80-Nuclide Crown!", "二十四期 · 160 成就 · 42 建筑 · 80 核素终极皇冠！",
                "Complete Heavy Water D₂O (125), Aneutronic FRC (126), and Nuclear Desalination CHP (127) to crown ALL 24 Stages, 42 Monuments & 160 Achievements!",
                "通关重水分离塔（125）、无中子 FRC（126）与核能海水淡化供热（127），加冕 24 期 128 实验、42 座 1:1 建筑、80 核素与 160 成就大满贯！",
                "Finish Experiments 125–127 at /nucleolab civilization_pavilion and inspect the 33-Mode Trophy Pedestal + complete 19-Page Notebook Blueprint Atlas!",
                "在 /nucleolab civilization_pavilion 完成实验 125–127，欣赏 33 态全息奖杯与完整 19 页 42 座 1:1 实景建筑图鉴！",
                "From background potassium-40 to 1:1 fission fleets, tokamaks, 22 radiation detectors, Th-229 nuclear clocks, aneutronic FRC & zero-carbon nuclear cities — you have mastered the complete arc of nuclear science!",
                "从香蕉里的钾-40 本底出发，历经 1:1 裂变堆谱系、全路线聚变、22 类探测器、²²⁹Th 核钟、无中子聚变与核能零碳城市——你已纵览人类核科学完整星辰大海！",
                "NucleoLab 22.0: 24 Stages, 128 Experiments, 80 Nuclides, 42 True 1:1 Monuments & 160 Achievements", "核理视界 22.0：24 期 128 实验 · 80 核素 · 42 座 1:1 建筑 · 160 成就全景典藏",
                "Every machine in NucleoLab 22.0 pairs pure-Java quantitative physics with true 1:1 Steve-scale architecture, zero mandatory external dependencies, 176 optional Create/AE2/Tinkers' recipes, 130 bilingual quiz questions, and 100% survival obtainability — welcoming students, educators, and builders alike into real nuclear engineering!",
                "核理视界 22.0 将 72 套纯 Java 定量核物理仿真内核与 42 座真实 1:1 史蒂夫比例建筑融为一体，零必选前置依赖、176 条可选机械动力/AE2/匠魂联动配方、130 题无剧透双语考库与 100% 生存可合成——向每一位玩家真实、安全、有趣地呈现核科学与核工程之美！",
                "Check all 19 pages of the Lab Notebook Blueprint Atlas — Pages 13–19 now display all 42/42 True 1:1 Monuments in exact 6-per-page symmetry!",
                "翻开实验记录本《装置图》全部 19 页——第 13 至 19 页现以工整的每页 6 座网格完整收录全部 42 座 1:1 巨型实景建筑！");

        // 10 New Stage-24 Bilingual Nuclear Physics Quiz Questions (120 -> EXACT 130 Questions!)
        q(121, "How does the industrial Girdler-Sulfide process enrich natural 0.015% Deuterium water into Heavy Water (D₂O)?",
                "Bithermal H₂S/H₂O exchange: 32 °C Cold Tower (α=2.33) enriches water while 130 °C Hot Tower (α=1.80) strips D back to gas", "Boiling water in an open pot", "Filtering water through paper", "Freezing water once in a fridge",
                "Quantum zero-point energy shifts create α_C/α_H ≈ 1.294 between 32 °C and 130 °C, driving continuous heavy-water enrichment!",
                "工业格德勒-硫化物 (GS) 法如何将仅含 0.015% 氘的天然水浓缩成重水 (D₂O)？",
                "双温 H₂S/H₂O 交换：32 °C 冷塔（α=2.33）富集入水，130 °C 热塔（α=1.80）汽提回流至气体", "用敞口锅把水烧开", "用滤纸直接过滤", "把水放进冰箱冻一次",
                "氢氘量子零点能差令冷热双塔分离比达 α_C/α_H ≈ 1.294，配合真空精馏直达 99.75% 堆级重水！");
        q(122, "Why can CANDU heavy-water reactors achieve criticality using unenriched natural uranium (0.72% ²³⁵U)?",
                "Heavy water burns like gasoline", "Heavy water has no oxygen atoms", "99.75% D₂O has a ~5,670 moderating ratio (~80× higher than light water) because ²H barely absorbs thermal neutrons!", "CANDU reactors contain no uranium",
                "Because Deuterium already carries a neutron, its capture cross-section is ~600× smaller than ¹H, preserving scarce neutrons!",
                "为何 CANDU 重水堆可直接用未浓缩的天然铀（仅 0.72% ²³⁵U）实现自持临界？",
                "重水像汽油一样可以燃烧", "重水分子里不含氧原子", "99.75% D₂O 慢化比高达 ~5,670（约轻水的 80 倍），因为氘核几乎不吸收热中子！", "重水堆里完全不含铀",
                "氘核热中子吸收截面比普通轻氢低约 600 倍，极致的中子经济性使天然铀即可临界！");
        q(123, "What major chemical safety interlock is mandatory in every industrial Girdler-Sulfide Heavy-Water plant?",
                "Keeping windows wide open", "Strict closed-loop H₂S containment and flare-stack monitoring because hydrogen sulfide gas is acutely toxic!", "Removing all pressure gauges", "Adding chlorine to H₂S",
                "Girdler-Sulfide plants circulate hundreds of tonnes of pressurized H₂S gas, demanding airtight multi-barrier chemical safety!",
                "每一座工业格德勒-硫化物重水工厂都必须强制配备哪项核心化工安全联锁？",
                "把所有厂房窗户全部敞开", "严格的全密闭 H₂S 气体监测与火炬处理联锁，因为硫化氢属于剧毒气体！", "拆除全部压力表", "往硫化氢里混入氯气",
                "双温重水厂循环数百吨高压剧毒 H₂S，全密闭联锁与泄漏预警是重水化工安全生命线！");
        q(124, "Why does the D–³He model include direct energy conversion?",
                "D–³He runs at room temperature", "D–³He produces only water vapor", "Steam turbines cannot spin in vacuum", "The primary reaction produces charged protons and alpha particles",
                "Charged products permit direct conversion in principle. Efficiency here is illustrative and side reactions can produce neutrons.",
                "为何游戏给 D–³He 方案设置了直接能量转换选项？",
                "D–³He 能在室温下发生聚变", "D–³He 只产生水蒸气", "蒸汽轮机不能运转", "主反应产物为带电质子和 α 粒子",
                "带电产物可参与直接能量转换。模型的效率为教学假设，副反应仍可产生中子。");
        q(125, "What fundamental plasma physics barrier makes p–¹¹B (<0.1% neutrons) far harder to ignite than D–T?",
                "Severe Bremsstrahlung radiation (∝ Z_eff² √Te) from Z=5 Boron ions, requiring non-thermal hot-ion / cool-electron (Ti >> Te) decoupling!", "Boron has zero electric charge", "Protons cannot enter magnetic fields", "p–¹¹B releases too many neutrons",
                "At 180 keV, Maxwellian p–¹¹B radiates more Bremsstrahlung X-rays than fusion power unless electrons stay much cooler than ions!",
                "是什么根本等离子体物理壁垒令中子 <0.1% 的 p–¹¹B 聚变比 D–T 难得多？",
                "高电荷硼离子 (Z=5) 引发剧烈韧致辐射 (∝ Z_eff² √Te)，须靠热离子冷电子 (Ti ≫ Te) 解耦方可跨越！", "硼原子不带任何电荷", "质子无法进入磁场", "p–¹¹B 释放了过多快中子",
                "180 keV 高温下热平衡 p–¹¹B 的韧致辐射损失会压过聚变产出，必须维持非平衡热离子态！");
        q(126, "Why are high-beta (β ≈ 0.85) Field-Reversed Configurations (FRC) favored for compact aneutronic fusion?",
                "They use wooden magnets", "They have zero magnetic field", "High plasma-to-magnetic pressure ratio β minimizes synchrotron radiation losses at 60–180 keV temperatures!", "They only burn coal",
                "Low-β tokamaks (β ~ 5%) suffer crippling synchrotron radiation at 60–180 keV; high-β FRC traps expel field from the core!",
                "为何高比压（β ≈ 0.85）场反位形 (FRC) 备受紧凑型无中子聚变路线青睐？",
                "它采用木质磁铁", "它完全不需要磁场", "高比压 β 将磁压排挤出等离子体核心，大幅压低 60–180 keV 高温下的同步辐射损失！", "它仅燃烧煤炭",
                "低 β 装置在超高温下同步辐射损失剧烈，高 β 场反位形极大缓解了高温磁辐射能耗！");
        q(127, "How does the desalination model reduce contamination risk between loops?",
                "By trusting luck with a single pipe", "An intermediate barrier, pressure control and online tritium monitoring", "By boiling water in the reactor core directly", "By adding salt to the radiator",
                "Pressure affects leakage direction and monitoring informs interlocks. A simulated zero cannot certify real water.",
                "本游戏的核能淡化模型怎样降低回路间污染风险？",
                "靠单层水管碰运气", "独立隔离回路、压差保护和在线氚监测", "把自来水直接通进反应堆堆芯", "往暖气片里撒盐",
                "压差影响泄漏方向，监测参与联锁。模型的零读数不能证明真实饮水安全。");
        q(128, "How does adding 12-Effect MED nuclear desalination & district heating change a nuclear plant's total thermal utilization?",
                "It drops efficiency to 5%", "It stays stuck at 33%", "It stops electricity generation completely", "It raises total thermal utilization from ~33% (electricity only) to >82% by harvesting 110 °C low-grade exhaust heat!",
                "Cogeneration (CHP) converts low-grade condenser waste heat into 100,000+ m³/day fresh water and zero-carbon city heating!",
                "耦合 12 效核能海水淡化与城市集中供暖后，核电站综合热能利用率如何变化？",
                "综合效率暴跌至 5%", "依然停留在 33%", "核电站完全不能再发电", "高效回收 110 °C 低品位排汽余热，使综合热利用率从纯发电的 ~33% 跃升至 82% 以上！",
                "热电水联产将原本排海的 67% 低品位余热转化为每日十万吨淡水与零碳城市供暖！");
        q(129, "What is the WHO drinking-water guidance level for tritium?",
                "10,000 Bq/L", "0.0001 Bq/L", "1,000,000,000 Bq/L", "WHO bans all water containing hydrogen",
                "This guidance level informs radiological assessment. Local standards and full water testing still apply.",
                "WHO 饮用水氚活度浓度指导值是多少？",
                "10,000 Bq/L", "0.0001 Bq/L", "十亿 Bq/L", "WHO 禁止饮用含氢的水",
                "该指导值用于饮用水放射性评估。它不能替代当地标准或完整水质检测。");
        q(130, "Which stable nuclide is formed when Tritium (³H, half-life 12.32 yr) undergoes beta-minus decay?",
                "Uranium-235", "Carbon-14", "Helium-3 (³He) — prized both as the gold-standard thermal neutron detector gas and aneutronic fusion fuel!", "Lead-208",
                "³H → ³He + e⁻ + ν̄_e; decaying tritium stockpiles are actually Earth's primary industrial source of precious Helium-3!",
                "氚（³H，半衰期 12.32 年）发生 β⁻ 衰变后会生成哪一种珍贵的稳定核素？",
                "铀-235", "碳-14", "氦-3（³He）—— 既是顶级热中子探测气体，也是清洁无中子聚变的明星燃料！", "铅-208",
                "³H 经 β⁻ 衰变稳定转化为 ³He，目前地球工业用氦-3 的主要来源正是氚衰变收集！");

        // Commands
        pair("command.nucleolab.civilization_pavilion",
                "Walkable 31×11×17 Nuclear Civilization & Extreme Frontier Pavilion built! Explore 1:1 Heavy-Water (D₂O) Girdler-Sulfide Tower (left), 1:1 Aneutronic D–³He/p–¹¹B FRC Direct Converter + 33-Mode Trophy & WHO Water Tester Barrel (center), and 1:1 Nuclear Desalination & City CHP Plant (right) at %s, %s, %s.",
                "31×11×17 核文明与极境前沿馆已建成！左翼 1:1 重水 (D₂O) 格德勒-硫化物分离塔、中区 1:1 无中子 FRC 直接发电装置与 33 态奖杯/饮水氚检仪桶、右翼 1:1 核能海水淡化与零碳城市供热联产中心，中心位于 %s，%s，%s！");
        pair("command.nucleolab.demo_heavy_water_1to1", "Walkable 7×7×5 Heavy-Water (D₂O) Girdler-Sulfide Isotope Separation Tower built at %s, %s, %s!", "塔身 7×7×5 的重水 (D₂O) 格德勒-硫化物双温分离塔已建于 %s，%s，%s！");
        pair("command.nucleolab.demo_aneutronic_frc_1to1", "Classroom FRC at %s, %s, %s. Formation sections shortened. Energy conversion is illustrative. See /nucleolab scale aneutronic_frc.", "课堂场反位形装置位于 %s，%s，%s。两侧形成段缩短，直接发电为教学假设。长轴剖面见 /nucleolab scale aneutronic_frc。");
        pair("command.nucleolab.demo_nuclear_desal_1to1", "Walkable 1:1 11×9×11 Nuclear Desalination & Zero-Carbon City CHP Plant built at %s, %s, %s!", "1:1（11×9×11）核能海水淡化与零碳城市供热联产中心已建于 %s，%s，%s！");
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
