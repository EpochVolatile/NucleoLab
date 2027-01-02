package com.nucleolab.data;

import java.util.function.BiConsumer;

/** Complete bilingual (en_us / zh_cn) strings for NucleoLab 10.0.0: 30 Achievements, 30 Quiz Qs, Space/ADS & 1:1 Monuments. */
final class FrontierTranslations {
    private final boolean chinese;
    private final BiConsumer<String, String> add;

    FrontierTranslations(boolean chinese, BiConsumer<String, String> add) {
        this.chinese = chinese;
        this.add = add;
    }

    private void pair(String key, String en, String zh) {
        add.accept(key, chinese ? zh : en);
    }

    void addAll() {
        // Items, Armor & Scanner
        pair("item.nucleolab.exosuit_helmet", "Lead-Borated Exosuit Visor", "铅硼复合防辐射外骨骼头盔");
        pair("item.nucleolab.exosuit_chestplate", "Lead-Borated Exosuit Cuirass", "铅硼复合防辐射外骨骼胸甲");
        pair("item.nucleolab.exosuit_leggings", "Lead-Borated Exosuit Greaves", "铅硼复合防辐射外骨骼护腿");
        pair("item.nucleolab.exosuit_boots", "Lead-Borated Exosuit Boots", "铅硼复合防辐射外骨骼战靴");
        pair("item.nucleolab.isotopic_survey_scanner", "Isotopic Survey & Ore Scanner", "同位素巡检与核矿勘探仪");
        pair("item.nucleolab.carbide_ntr_fuel_rod", "UC/ZrC Carbide Nuclear Rocket Fuel", "碳化铀锆 (UC/ZrC) 核火箭燃料元件");
        pair("item.nucleolab.liquid_hydrogen_tank", "Cryogenic Liquid Hydrogen (LH₂) Tank", "低温液氢 (LH₂) 推进剂储箱");
        pair("item.nucleolab.minor_actinide_target", "Minor Actinide (Np/Am/Cm) Transmutation Target", "次锕系核素 (Np/Am/Cm) 嬗变靶件");
        pair("item.nucleolab.academician_medallion", "Nuclear Academician Medallion", "核理视界院士勋章");

        // 24 Monumental 1:1 Structural Blocks
        pair("block.nucleolab.vertex_silicon_barrel", "1:1 Silicon Vertex Pixel Barrel", "1:1 硅像素顶点探测器桶层");
        pair("block.nucleolab.gem_tracker_shell", "1:1 Triple-GEM Gas Tracker Shell", "1:1 三层 GEM 径迹探测器壳层");
        pair("block.nucleolab.crystal_ecal_ring", "1:1 Scintillating Crystal ECAL Ring", "1:1 闪烁晶体电磁量能器环层");
        pair("block.nucleolab.hadron_hcal_iron", "1:1 Hadron Calorimeter (HCAL) Iron", "1:1 强子量能器铁吸收体层");
        pair("block.nucleolab.solenoid_cryostat_ring", "1:1 4 T Superconducting Solenoid Ring", "1:1 4 T 超导螺线管低温环层");
        pair("block.nucleolab.muon_chamber_plate", "1:1 Outer Muon Spectrometer Plate", "1:1 最外层缪子谱仪板层");
        pair("block.nucleolab.containment_concrete_dome", "1:1 Reinforced Containment Concrete Dome", "1:1 预应力钢筋混凝土安全壳");
        pair("block.nucleolab.steel_liner_wall", "1:1 Hermetic Steel Containment Liner", "1:1 气密钢衬里内层安全壳");
        pair("block.nucleolab.par_recombiner_unit", "1:1 Passive Autocatalytic Recombiner (PAR)", "1:1 非能动催化消氢器模块 (PAR)");
        pair("block.nucleolab.core_catcher_crucible", "1:1 Sacrificial Molten Core Catcher", "1:1 堆芯熔融物捕集器耐火槽");
        pair("block.nucleolab.prhr_gravity_tank", "1:1 Roof Gravity PRHR Cooling Tank", "1:1 顶置重力非能动冷却水箱 (PRHR)");
        pair("block.nucleolab.srf_cryomodule_block", "1:1 2 K Niobium SRF Cryomodule", "1:1 2 K 超导铌射频低温模组");
        pair("block.nucleolab.fodo_dipole_magnet", "1:1 FODO Synchrotron Bending Dipole", "1:1 同步储存环二极弯转磁铁");
        pair("block.nucleolab.rf_klystron_tower", "1:1 High-Power RF Klystron Amplifier", "1:1 高功率射频速调管功放塔");
        pair("block.nucleolab.gantry_steel_drum", "1:1 Rotating Proton Gantry Steel Drum", "1:1 质子放疗旋转机架巨型钢鼓");
        pair("block.nucleolab.superconducting_bending_magnet", "1:1 Gantry Superconducting Bending Magnet", "1:1 机架超导偏转磁体弯臂");
        pair("block.nucleolab.treatment_couch_block", "1:1 Robotic Patient Treatment Couch", "1:1 六维精密放疗定位治疗床");
        pair("block.nucleolab.acrylic_vessel_shell", "1:1 JUNO Acrylic Liquid-Scintillator Shell", "1:1 江门 JUNO 有机玻璃液闪球壳");
        pair("block.nucleolab.pmt_array_wall", "1:1 20-Inch Golden PMT Array Wall", "1:1 20 英寸黄金光电倍增管阵列墙");
        pair("block.nucleolab.water_shield_veto_wall", "1:1 Water Cherenkov Muon Veto Shield", "1:1 宇宙线缪子水切伦科夫屏蔽墙");
        pair("block.nucleolab.centrifuge_rotor_column", "1:1 Supercritical UF₆ Centrifuge Column", "1:1 超临界 UF₆ 气体离心级联柱");
        pair("block.nucleolab.purex_pulse_column", "1:1 PUREX 30% TBP Pulse Extraction Tower", "1:1 PUREX 30% TBP 脉冲萃取塔柱");
        pair("block.nucleolab.ntr_graphite_nozzle", "1:1 NERVA Graphite Regenerative Bell Nozzle", "1:1 核热火箭石墨再生冷却喷管");
        pair("block.nucleolab.space_radiator_panel", "1:1 Vacuum T⁴ Titanium Heat-Pipe Radiator", "1:1 真空 T⁴ 钛合金热管辐射散热翼");

        // 5 New Playable Frontier Machines
        pair("block.nucleolab.nuclear_rocket_test_stand", "NERVA Nuclear Thermal Rocket Test Stand", "NERVA 核热推进火箭试车主控台");
        pair("block.nucleolab.kilopower_space_reactor", "Kilopower Lunar Fission Micro-Reactor", "千瓦级月球空间裂变微堆 (Kilopower)");
        pair("block.nucleolab.ads_transmutation_console", "ADS Subcritical Minor-Actinide Transmuter", "ADS 加速器驱动次临界核废料嬗变台");
        pair("block.nucleolab.nuclear_quiz_terminal", "Nuclear & Particle Physics Quiz Terminal", "核物理与粒子物理互动竞答考试终端");
        pair("block.nucleolab.nuclear_trophy_pedestal", "Nuclear Monument 3D Hologram Trophy", "核理视界 3D 全息纪念奖杯底座");

        // Scanner, Trophy, Quiz & Frontier UI strings
        pair("frontier.nucleolab.scanner.tip", "Right-Click: Locates live radiation sources (24 m) or buried Uraninite/Galena/Borax ores (14 m)!", "右键扫描：定位 24 格内活动放射源，或探测 14 格内地下铀矿/方铅矿/硼砂矿！");
        pair("frontier.nucleolab.scanner.source", "Scanner: %s source(s) · Nearest %s m [%s] · Field %s µSv/h", "巡检仪：探测到 %s 处放射源 · 最近 %s 米 [%s] · 当前 %s µSv/h");
        pair("frontier.nucleolab.scanner.ore", "Mineral Scan: %s detected %s m [%s] at Y=%s!", "核矿勘探：在 %s 米 [%s]（Y=%s）发现 %s！");
        pair("frontier.nucleolab.scanner.clear", "Survey clear: background level, no active sources or nuclear ores nearby.", "巡检正常：天然本底水平，周围无活动放射源或核矿石。");
        pair("frontier.nucleolab.trophy.mode_0", "Hologram Trophy: Cherenkov Research Pool Core", "全息奖杯：水下切伦科夫蓝光研究堆");
        pair("frontier.nucleolab.trophy.mode_1", "Hologram Trophy: Superconducting Tokamak Plasma Torus", "全息奖杯：全超导托卡马克等离子体环");
        pair("frontier.nucleolab.trophy.mode_2", "Hologram Trophy: 6-Layer Onion Collider Spectrometer", "全息奖杯：六层洋葱大型对撞机谱仪");
        pair("frontier.nucleolab.trophy.mode_3", "Hologram Trophy: Gen-III+ Double Concrete Containment", "全息奖杯：三代双层安全壳纵深防御");
        pair("frontier.nucleolab.trophy.mode_4", "Hologram Trophy: NERVA Nuclear Thermal Mars Rocket", "全息奖杯：NERVA 核热推进火星火箭");
        pair("frontier.nucleolab.trophy.mode_5", "Hologram Trophy: 1:1 FODO Synchrotron Storage Ring", "全息奖杯：1:1 FODO 同步储存环加速器");
        pair("frontier.nucleolab.trophy.mode_6", "Hologram Trophy: CSNS Spallation Monolith & TOF Beams", "全息奖杯：CSNS 散裂中子源靶站与飞行时间谱仪");
        pair("frontier.nucleolab.trophy.mode_7", "Hologram Trophy: Closed Fuel Cycle UF₆ & PUREX Canyon", "全息奖杯：闭合燃料循环 UF₆ 离心与 PUREX 萃取峡谷");
        pair("frontier.nucleolab.trophy.mode_8", "Hologram Trophy: Deep Underground JUNO Neutrino Sphere", "全息奖杯：深地江门 JUNO 有机玻璃中微子探测球");
        pair("frontier.nucleolab.trophy.mode_9", "Hologram Trophy: 52-Nuclide Atomic Orbit Master", "全息奖杯：52 核素原核轨道大师");
        pair("frontier.nucleolab.ntr.btn_fire", "Fire NERVA Static Test", "启动 NERVA 静态试车点火");
        pair("frontier.nucleolab.ntr.hint", "Isp scales as √(T/M): Liquid H₂ (M=2) at 2700 K hits ~910 s — cutting Mars trips from 240 d to ~115 d!", "比冲遵循 √(T/M)：2700 K 液氢（M=2）达 ~910 秒比冲，把火星航程从 240 天砍半至 ~115 天！");
        pair("frontier.nucleolab.kp.btn_run", "Deploy Radiators & Start", "展开散热翼并启动月球核电");
        pair("frontier.nucleolab.kp.hint", "Space has ZERO air convection — heat only leaves via εσAT⁴ thermal radiation! Folded wings overheat instantly.", "太空真空没有空气对流，废热只能靠 εσAT⁴ 热辐射排出！收拢散热翼会立即过热停堆。");
        pair("frontier.nucleolab.ads.btn_run", "Run ADS Transmutation", "启动 ADS 次临界嬗变束流");
        pair("frontier.nucleolab.ads.hint", "Keep k_eff = 0.97 (<1): beam trip shuts power to 0 MW instantly while burning Cm-244/Am-241 from 300 kyr → 300 yr!", "保持 k_eff = 0.97 次临界：断束瞬间功率归零，同时焚烧 Cm-244/Am-241 将高放废料毒害期缩至 300 年！");
        pair("frontier.nucleolab.quiz.btn_skip", "Next Question ↻", "切换下一题 ↻");
        pair("frontier.nucleolab.quiz.ready", "Pass 3 distinct · Medal at 5 in a row", "答对 3 道不同题及格，连对 5 题得勋章");
        pair("frontier.nucleolab.quiz.correct", "CORRECT! XP Awarded — Read Physics Note:", "回答正确！已发放经验值 — 核物理要点：");
        pair("frontier.nucleolab.quiz.wrong", "Not quite! Streak reset — Check Explanation:", "再想想！连胜归零 — 请查阅解析：");
        pair("frontier.nucleolab.quiz.hint", "%s questions · Personal score", "%s 题 · 按个人记录成绩");

        // Frontier Status Codes
        pair("frontier.nucleolab.status.space10_nerva_900s_mars_qualified", "NERVA ~910 s LH₂ Mars Thrust QUALIFIED!", "NERVA 液氢 910 秒高比冲火星推力合格！");
        pair("frontier.nucleolab.status.space10_load_carbide_ntr_fuel", "Load UC/ZrC Carbide Fuel in Slot 1!", "请在槽 1 装入碳化铀锆核火箭燃料！");
        pair("frontier.nucleolab.status.space10_carbide_core_overtemp_trip", "OVERTEMP >2950 K! Carbide Fuel Melt Risk!", "超温 >2950 K！碳化燃料熔毁风险跳闸！");
        pair("frontier.nucleolab.status.space10_mount_ntr_bell_nozzle", "Enable Graphite Bell Nozzle Extension!", "请启用石墨再生冷却钟形喷管！");
        pair("frontier.nucleolab.status.space10_heavy_propellant_low_isp_use_lh2", "High Molar Mass — Switch to Liquid H₂!", "工质分子量过大拉低比冲 — 请换液氢 LH₂！");
        pair("frontier.nucleolab.status.space10_raise_ntr_core_temp_2700k", "Raise Core Temp to ~2700 K for >850 s Isp!", "请将堆芯温度调至 ~2700 K 达成高比冲！");
        pair("frontier.nucleolab.status.space10_kilopower_lunar_night_online", "Kilopower T⁴ Lunar Night Power ONLINE!", "月球千瓦微堆 T⁴ 散热稳态发电上线！");
        pair("frontier.nucleolab.status.space10_vacuum_no_air_deploy_radiators", "OVERHEAT! Deploy T⁴ Umbrella Radiators!", "真空无空气过热！请展开 T⁴ 伞形散热翼！");
        pair("frontier.nucleolab.status.space10_start_stirling_converters", "Enable Stirling Power Converters!", "请启动斯特林热电转换机！");
        pair("frontier.nucleolab.status.ads10_subcritical_transmutation_active", "ADS k=0.97 Transmuting Cm-244 → 300 yr!", "ADS 次临界嬗变运行：核废料毒害缩至 300 年！");
        pair("frontier.nucleolab.status.ads10_unsafe_near_critical_keep_keff_below_0985", "REJECTED: k≥0.99! Keep Strictly Subcritical!", "联锁拒绝：k≥0.99！ADS 必须保持严格次临界！");
        pair("frontier.nucleolab.status.ads10_install_lbe_spallation_target", "Mount Liquid Lead-Bismuth Spallation Target!", "请安装液态铅铋散裂靶！");
        pair("frontier.nucleolab.status.ads10_beam_off_instant_zero_power_safe", "Beam off · source power 0 MW", "已切断质子束，外源功率归零");
        pair("frontier.nucleolab.status.ads10_load_minor_actinide_cm244_am241", "Load Minor Actinide (Cm-244) Target in Slot 1!", "请在槽 1 装入次锕系核素嬗变靶件！");
        pair("frontier.nucleolab.status.ads10_raise_beam_or_keff_097", "Set k_eff = 0.97 & Beam ≥ 3 mA!", "请设定 k_eff = 0.97 且束流 ≥ 3 mA！");

        // Commands
        pair("command.nucleolab.frontier_spaceport",
                "1:1 Frontier Spaceport, ADS Vault & Academician Quiz Plaza built! Inspect the 9×13×9 NERVA Rocket Stand (left), 9×11×9 ADS Transmuter & Kilopower (center), and 130-Q Quiz Hall, 6 Trophies & Exosuit Barrel (right) at %s, %s, %s.",
                "1:1 空间核动力发射场、ADS 嬗变厅与核物理院士广场已建成！左翼 9×13×9 NERVA 核火箭试车台、中区 9×11×9 ADS 嬗变堆与月球微堆、右翼 130 题竞答厅、6 座 3D 全息奖杯与外骨骼装备箱，中心位于 %s，%s，%s！");
        pair("command.nucleolab.demo_onion_1to1", "Walkable 1:1 11×11×13 6-Layer Onion Collider Hall built at %s, %s, %s! Walk inside the cutaway and trigger a collision!", "可步入式 1:1（11×11×13）六层洋葱对撞机探测器大厅已建于 %s，%s，%s！步入内部切口即可观看全尺度对撞重建！");
        pair("command.nucleolab.demo_containment_1to1", "Walkable 1:1 15×17×15 Gen-III+ Double Concrete Containment Dome built at %s, %s, %s (with PRHR roof tank, PAR racks & Core Catcher)!", "可步入式 1:1（15×17×15）三代双层混凝土安全壳穹顶已建于 %s，%s，%s（含顶置 PRHR 水箱、PAR 消氢器与地下堆芯捕集器）！");
        pair("command.nucleolab.demo_gantry_1to1", "Walkable 1:1 11×11×11 Rotating Proton Bragg-Peak Therapy Gantry built at %s, %s, %s!", "可步入式 1:1（11×11×11）三层楼高旋转质子布拉格峰放疗机架室已建于 %s，%s，%s！");
        pair("command.nucleolab.demo_juno_1to1", "Walkable 1:1 11×11×11 Deep Underground JUNO Acrylic Neutrino Sphere Vault built at %s, %s, %s!", "可步入式 1:1（11×11×11）江门 JUNO 有机玻璃液闪中微子球厅已建于 %s，%s，%s！");
        pair("command.nucleolab.demo_ntr_1to1", "Walkable 1:1 9×13×9 NERVA Nuclear Thermal Rocket Thrust Stand built at %s, %s, %s!", "1:1（9×13×9）NERVA 核热推进火箭静态试车台已建于 %s，%s，%s！");
        pair("command.nucleolab.demo_ads_1to1", "Walkable 1:1 9×11×9 CiADS/MYRRHA Subcritical Minor-Actinide Transmuter built at %s, %s, %s!", "1:1（9×11×9）ADS 加速器驱动次临界核废料嬗变反应堆已建于 %s，%s，%s！");
        pair("command.nucleolab.demo_linac_ring_1to1", "Walkable 1:1 19×6×19 2 K SRF LINAC Tunnel & FODO Synchrotron Storage Ring built at %s, %s, %s!", "可步入式 1:1（19×6×19）2 K 超导直线加速器与 FODO 同步储存环大厅已建于 %s，%s，%s！");
        pair("command.nucleolab.demo_fuel_canyon_1to1", "Walkable 1:1 15×7×13 UF₆ Centrifuge Cascade & PUREX 30%% TBP Extraction Canyon built at %s, %s, %s!", "可步入式 1:1（15×7×13）UF₆ 气体离心级联厅与 PUREX 30%% TBP 萃取峡谷已建于 %s，%s，%s！");
        pair("command.nucleolab.demo_csns_1to1", "Walkable 1:1 15×8×15 CSNS Spallation Tungsten Monolith & Radial TOF Beamlines built at %s, %s, %s!", "可步入式 1:1（15×8×15）CSNS 散裂中子源靶站堡垒与多路飞行时间束线大厅已建于 %s，%s，%s！");
        pair("command.nucleolab.demo_ssrf_1to1", "Walkable 1:1 17×7×17 SSRF/HEPS Undulator Storage Ring & Bragg Optics Hutch built at %s, %s, %s!", "可步入式 1:1（17×7×17）SSRF/HEPS 波荡器同步辐射光源储存环与布拉格光学实验棚已建于 %s，%s，%s！");
        pair("command.nucleolab.demo_metrology_1to1", "Walkable 1:1 17×8×13 ISO 8529 Low-Scatter Neutron Calibration Hall & 1 m MnSO₄ Vault built at %s, %s, %s!", "可步入式 1:1（17×8×13）ISO 8529 低散射高架中子计量大厅与 1 米锰浴池库已建于 %s，%s，%s！");

        // 30 Vanilla Visible Achievements (L Key -> "NucleoLab Achievements / 核理成就殿堂")
        pair("ach.nucleolab.root.title", "NucleoLab Achievements", "核理成就殿堂");
        pair("ach.nucleolab.root.desc", "Master real nuclear & particle physics across 12 stages, 52 nuclides & 1:1 monumental facilities!", "跨越十二期 80 项实验、52 种核素与 1:1 写实巨型装置，成为核科学大师！");
        ach("alara_initiate", "ALARA Initiate", "Read ambient natural background far from every source.", "ALARA 启蒙者", "远离所有放射源测得真实的天然环境本底。");
        ach("three_channel_shield", "Wood, Glass & Lead", "Verify alpha, beta & gamma shielding across all three materials.", "木板、玻璃与铅墙", "亲手实测木板挡 α、玻璃挡 β、铅块挡 γ 的三通道屏蔽。");
        ach("nuclide_explorer_25", "Nuclide Explorer (25/52)", "Identify 25 distinct core nuclides on the Chart of Nuclides.", "核素探索者 (25/52)", "在核素图上成功鉴定并记录 25 种核心核素。");
        ach("nuclide_cartographer_52", "Master Nuclide Cartographer (52/52)", "Discover ALL 52 core nuclides from H-3 to Cf-252 and Ni-56!", "全谱系核素制图大师 (52/52)", "集齐从氚 H-3 到 Cf-252 与超新星 Ni-56 的全部 52 种核心核素！");
        ach("exosuit_guardian", "Lead-Borated Exosuit Guardian", "Equip a full 4-piece Lead-Borated Radiation Exosuit for γ/n protection.", "铅硼外骨骼守护者", "穿戴全套 4 件铅硼防辐射外骨骼，获得 γ 与中子复合防护。");
        ach("blue_cherenkov", "Blue Cherenkov Glow", "Sustain a critical research pool reactor glowing with Cherenkov radiation.", "水下切伦科夫蓝光", "稳定运行池式研究堆并观测到迷人的水下切伦科夫蓝光。");
        ach("monumental_pwr_engineer", "Monumental PWR Engineer", "Operate a Steve-scale Pressurized Water Reactor & giant rotating turbine.", "巨型压水堆工程师", "运行写实比例大型压水堆与巨型多级旋转汽轮机并网发电。");
        ach("gen_iv_innovator", "Gen-IV GIF Innovator", "Master all six Generation-IV nuclear reactor concepts (VHTR/MSR/SFR/LFR/GFR/SCWR).", "第四代核能先驱", "完整验证 GIF 第四代六大参考反应堆工程路线。");
        ach("fission_fleet_admiral", "13/13 Fission Fleet Admiral", "Observe and record ALL 13 real-world fission reactor archetypes!", "13/13 全谱系裂变总师", "实地运行并点亮裂变图谱中全部 13 种核反应堆构型！");
        ach("zero_ac_sbo_survivor", "Zero-AC SBO Survivor", "Contain a Station Blackout with passive PAR hydrogen mitigation & KI blocking.", "全厂断电非能动幸存者", "在零外电下凭借非能动消氢 PAR、PRHR 与 KI 碘片通过纵深防御。");
        ach("closed_cycle_purex", "Closed-Cycle PUREX Engineer", "Balance UF₆ SWU, extract MOX via 30% TBP PUREX & qualify a 100-kyr granite vault.", "闭合燃料循环工程师", "打通 UF₆ 级联、PUREX 后处理再生 MOX 与十万年深地花岗岩库。");
        ach("lawson_breakeven", "Lawson Q ≥ 1 Breakeven", "Cross the Lawson ignition curve with sustained tokamak fusion gain.", "跨越劳森 Q≥1 判据", "在托卡马克中实现并维持能量增益 Q ≥ 1 的聚变运行。");
        ach("grand_fusion_pioneer", "10/10 Grand Fusion Pioneer", "Inspect ALL 10 magnetic, inertial & CRAFT fusion science facilities!", "10/10 聚变大科学先驱", "实地观测并点亮全部 10 类磁约束、惯性约束与 CRAFT 聚变装置！");
        ach("mars_in_115_days", "Mars in 115 Days (NERVA)", "Fire a Liquid-H₂ Nuclear Thermal Rocket exceeding 850 s specific impulse!", "115 天直抵火星 (NERVA)", "点火 2700 K 液氢核热推进火箭，达成超 850 秒比冲！");
        ach("lunar_night_kilopower", "Lunar Night Kilopower", "Deploy vacuum T⁴ umbrella radiators to power a Kilopower lunar base.", "月夜千瓦核电灯塔", "在真空中展开 T⁴ 伞形散热翼，点亮月球长夜微堆电力。");
        ach("waste_to_300_years_ads", "300,000 → 300 Years (ADS)", "Transmute minor actinides (Cm-244) in a strictly subcritical ADS core!", "三十万年变三百年 (ADS)", "在严格次临界 ADS 堆中焚烧次锕系核素，大幅缩短高放毒害期！");
        ach("gamma_spectroscopist", "Gamma Spectroscopist", "Calibrate an inorganic scintillator with Cs-137 & Co-60 in a lead castle.", "γ 能谱分析专家", "在低本底铅室中用 Cs-137 与 Co-60 完成闪烁体两点能量刻度。");
        ach("split_u235_ra226_doublet", "Split the 0.5 keV Doublet", "Resolve U-235 (185.7 keV) from Ra-226 (186.2 keV) with 77 K HPGe!", "劈开 0.5 keV 双峰", "用 77 K 高纯锗高分辨能谱精准分开 U-235 与 Ra-226 特征峰！");
        ach("safety_rps_voter", "2-of-3 Safety Voter", "Verify safety-grade 2-of-3 RPS voting and closed-loop Auto-CRDM control.", "三取二核安全守门人", "验证核安全级三取二 RPS 硬接线停堆与闭环自动棒控。");
        ach("all_22_detector_master", "22/22 All-Detector Grandmaster", "Master ALL 22 radiation detectors across all five detection families!", "22/22 全谱系探测宗师", "集齐气体、闪烁体、半导体、中子与个人剂量五大谱系全部 22 类探测器！");
        ach("national_metrologist", "National Primary Metrologist", "Certify dose, activity, or neutron emission traceable to primary standards.", "国家原级计量师", "操作国家原级基准并签发带 GUM 扩展不确定度的 ISO/IEC 17025 证书。");
        ach("bragg_zero_exit_surgeon", "Zero-Exit Bragg Surgeon", "Deliver a Proton or Carbon-12 Bragg Peak therapy plan with ~0% exit dose.", "零出射布拉格峰医师", "执行后端零出射剂量的质子或碳-12 布拉格峰精准放疗。");
        ach("standard_model_17", "Standard Model 17/17 Collector", "Reconstruct and collect EVERY elementary particle of the Standard Model!", "标准模型 17/17 收藏家", "重建并集齐标准模型全部 17 种基本粒子卡片！");
        ach("island_of_stability", "Island of Stability (Z=114/118)", "Isolate doubly magic ¹³²Sn or fuse superheavy elements via magnetic rigidity Bρ!", "登陆超重稳定岛", "借 HIAF 磁刚度分离双幻 ¹³²Sn 或用 ⁴⁸Ca 合成 114/118 号超重元素！");
        ach("deep_underground_hunter", "Deep Underground Ghost Hunter", "Shield cosmic muons under 2400 m rock to catch JUNO neutrinos or PandaX WIMPs.", "深地幽灵粒子猎手", "在 2400 米岩层下捕捉江门反中微子振荡或锦屏液氙暗物质核反冲。");
        ach("iaea_chief_inspector", "IAEA Chief Inspector", "Solve a nuclear forensics case via HPGe, Th-230 age & Pu-240 multiplicity.", "IAEA 首席核查官", "综合丰度、放射年代与 Pu-240 中子多重性侦破核保障案件。");
        ach("four_point_five_gyr", "4.46 Billion Years Old", "Measure Earth's oldest crust using the ²³⁸U–²⁰⁶Pb zircon chronometer.", "丈量地球 44.6 亿年", "利用古锆石 ²³⁸U–²⁰⁶Pb 放射性时钟测出地球最古老年代。");
        ach("monumental_one_to_one", "1:1 Monumental Architect", "Assemble and operate a true Steve-scale 1:1 monumental megastructure!", "1:1 巨型工程建筑师", "搭建并运行真正符合史蒂夫真实比例的 1:1 巨型核科学装置！");
        ach("physics_quiz_champion", "Nuclear Physics Quiz Champion", "Pass the interactive 130-question Nuclear & Particle Physics Exam!", "核物理竞答冠军", "在 130 题互动核物理终端通过考核，赢取经验与院士勋章！");
        ach("nucleolab_academician_80", "NucleoLab Academician (80/80)", "Complete ALL 80 guided experiments across all 12 stages of NucleoLab!", "核理视界终身院士 (80/80)", "通关《核理视界》全部十二期 80 项核科学与核工程引导实验！");

        // 30 Authentic Bilingual Nuclear & Particle Physics Quiz Questions (length-balanced; details in explain)
        q(1, "Which thin barrier completely stops external alpha (α) particles?",
                "Sheet of paper or thin wood", "10 cm lead wall", "Solid 50 cm borated concrete", "Superconducting magnet coil",
                "Alpha particles carry +2 charge and large mass, losing energy in micrometers of paper or wood.",
                "哪种薄材料就能完全挡住外部 α 粒子？",
                "普通纸张或薄木板", "十厘米铅墙", "半米厚的含硼混凝土", "深冷液氮屏蔽套筒",
                "α 粒子带 +2 电荷且质量大，在几十微米纸张或木板内就会损失全部动能。");
        q(2, "How do atomic number Z and mass number A change during alpha (α) decay?",
                "Z+1, A same", "Z decreases by 1, A unchanged", "Z decreases by 2, A by 4", "Z unchanged, A decreases by 2",
                "Emitting a He-4 nucleus removes 2 protons and 2 neutrons, so Z drops by 2 and A drops by 4.",
                "一次 α 衰变会使原子核的质子数 Z 与质量数 A 如何变化？",
                "Z 加 1，A 不变", "Z 减 1 且 A 保持不变", "Z 减 2，A 减 4", "Z 保持不变且 A 减 2",
                "发射一颗氦-4 核带走 2 个质子和 2 个中子，因此 Z 减 2、A 减 4。");
        q(3, "What changes when metastable Tc-99m undergoes Isomeric Transition (IT)?",
                "Transmutes directly into Mo-99", "Emits 140.5 keV γ, same Z/A", "Loses four bound nucleons", "Emits a high-energy positron",
                "The nucleus can de-excite by gamma emission or internal conversion. Neither changes Z or A.",
                "亚稳态锝-99m 发生同核异能跃迁（IT）时发生了什么？",
                "直接嬗变为钼-99 原子核", "发 140.5 keV γ，Z/A 不变", "同时失去四个束缚核子", "向外释放一颗高能正电子",
                "核退激可发射 γ 光子，也可经内转换释放电子。质子数和质量数不变。");
        q(4, "What are the three classic ALARA external radiation protection principles?",
                "Heat, Cold, Vacuum", "Mass, Density, Temperature", "Alpha, Beta, Gamma emission", "Time, Distance, Shielding",
                "Minimize exposure Time, maximize Distance (1/r²), and interpose proper Shielding.",
                "外照射辐射防护 ALARA 的三大经典原则是什么？",
                "加热、制冷、真空", "质量校准、密度与环境温", "α 粒子、β 电子与 γ 射线", "时间、距离、屏蔽",
                "缩短受照时间、增大距离（平方反比衰减）并加装合适屏蔽材料。");
        q(5, "Doubling your distance from a small point gamma source changes dose rate by:",
                "Drops to 1/2", "Drops to 1/4 (1/r²)", "Drops to 1/8 (cubic decay)", "Stays completely unchanged",
                "In open air, geometric flux from a point source follows the inverse-square law 1/r².",
                "与小型点状 γ 放射源的距离增大为原来的 2 倍，剂量率约变为原来的：",
                "降至 1/2", "变为原来的 1/4", "按立方衰减为原来的 1/8", "空气中几乎完全保持不变",
                "点源辐射通量随距离平方反比（1/r²）衰减，距离翻倍剂量率降至四分之一。");
        q(6, "Which two iconic cascade gamma peaks make Co-60 a calibration benchmark?",
                "511 & 1275 keV", "185.7 & 186.2 keV doublet", "1173 & 1332 keV", "59.5 & 661.7 keV pair",
                "Co-60 β⁻ decay cascades through excited Ni-60 states emitting 1173.2 and 1332.5 keV gammas.",
                "钴-60 成为能谱刻度标杆的两条标志性级联 γ 谱峰能量是？",
                "511 与 1275 keV", "185.7 与 186.2 keV 双峰", "1173 与 1332 keV", "59.5 与 661.7 keV 峰对",
                "Co-60 经 β⁻ 衰变至激发态 Ni-60，级联释放 1173.2 与 1332.5 keV 两条 γ 射线。");
        q(7, "How does a Pressurized Water Reactor (PWR) prevent water from boiling in the core?",
                "Chilling below 0 °C", "15.5 MPa primary pressure", "Draining coolant into tanks", "Circulating dry helium gas",
                "Maintaining ~15.5 MPa raises water's boiling point to ~345 °C so the primary loop stays liquid.",
                "压水堆（PWR）如何防止一回路轻水在堆芯内沸腾？",
                "把堆芯冷却至冰点以下运行", "维持 15.5 MPa 高压", "运行前排空堆芯全部冷却水", "改用干燥高压氦气直接冷却",
                "15.5 MPa 高压将水的沸点抬高至约 345 °C，确保堆芯冷却剂保持过冷液态。");
        q(8, "Why does a direct-cycle BWR turbine hall read elevated gamma during operation?",
                "7.1 s N-16 in live steam", "Unclad uranium fuel", "Condenser cooling tower mist", "Focused cosmic muon showers",
                "Fast neutrons activate water oxygen into 7.1 s N-16 (6.13 MeV γ), which decays away fast after SCRAM.",
                "沸水堆（BWR）运行时汽轮机大厅为何能测到较高 γ 辐射？",
                "直排蒸汽携带 7.1 s N-16", "裸露铀燃料颗粒随蒸汽进入", "冷却塔白雾吸附大量放射性", "汽轮机金属聚焦宇宙线 μ 子",
                "快中子经 O-16(n,p) 生成 7.1 秒 N-16 随直排蒸汽进入汽轮机，停堆后几分钟即衰减归零。");
        q(9, "Why can a CANDU Heavy-Water Reactor (PHWR) run on unenriched natural uranium?",
                "Heavy water burns", "Fission needs zero neutrons", "Low D₂O neutron capture", "Core operates above 3000 K",
                "Deuterium has tiny parasitic neutron capture compared to H-1, preserving neutron economy for 0.72% U-235.",
                "重水堆（CANDU）为何可以直接使用未经浓缩的天然铀达到临界？",
                "重水能像煤燃烧", "重水堆临界不需要中子链", "重水寄生吸中子极少", "堆芯温度常年维持三千开尔文",
                "氘核对热中子的寄生吸收远低于普通氢，优异的中子经济性使 0.72% 天然铀即可维持链式反应。");
        q(10, "How do Passive Autocatalytic Recombiners (PAR) prevent hydrogen explosions during blackout?",
                "Diesel exhaust fans", "Cryogenic freezing of containment", "Emergency venting directly to sky", "Zero-power catalytic H₂ burn",
                "Platinum/palladium catalyst plates recombine H₂ + O₂ → H₂O silently without any electricity!",
                "全厂断电时，非能动催化消氢器（PAR）如何防止安全壳氢气爆燃？",
                "启动大功率应急柴油机抽风", "将安全壳内氢气冷冻成固态", "开启顶部阀门将气体直排大气", "零电耗催化复合 H₂ 与 O₂",
                "铂钯催化板无需外部电源即可自发温和地将氢气氧化为水蒸气，将氢浓度压在 4% 燃爆线以下。");
        q(11, "What does the PUREX closed fuel-cycle process extract using 30% TBP solvent?",
                "Reusable U & Pu for MOX", "Liquid helium coolant", "Dissolved gold from seawater", "Natural potassium-40 isotopes",
                "PUREX separates >99.5% U and Pu for recycled MOX fuel while isolating fission products for vitrification.",
                "闭合核燃料循环的 PUREX 流程使用 30% TBP 溶剂主要回收什么？",
                "可循环铀与钚制成 MOX", "超导用液氦", "深海海水中溶解的微量黄金", "天然矿石中的放射性钾-40",
                "PUREX 回收 >99.5% 的 U/Pu 制成再生 MOX 燃料，同时把高放裂变产物送去玻璃固化。");
        q(12, "Why do emergency kits issue stable Potassium Iodide (KI) tablets?",
                "Shields external gamma", "Accelerates bone-marrow recovery", "Blocks thyroid I-131 uptake", "Neutralizes reactor decay heat",
                "Non-radioactive I-127 saturates the thyroid so radioactive I-131 is rejected (>95% block if timely).",
                "核应急预案中发放稳定碘化钾（KI）药片的科学原理是什么？",
                "在皮肤表面形成 γ 射线屏障", "直接加速受损骨髓细胞修复", "饱和甲状腺阻断 I-131", "用于降低反应堆堆芯衰变热",
                "及时服用稳定碘-127 抢先填满甲状腺，可阻断 95% 以上放射性碘-131 的内照射富集。");
        q(13, "Why are large current-driven disruptions less likely in a stellarator?",
                "Operates without magnetic fields", "External 3D coils twist field", "Driven strictly by thermal boilers", "Confines plasma at room temp",
                "The field does not rely on a large toroidal plasma current. Bootstrap currents can still flow.",
                "为何仿星器较少出现由大等离子体电流驱动的破裂？",
                "装置运行时完全不依赖磁场", "外部三维线圈提供扭转", "依靠外部燃煤锅炉直接加热", "等离子体在常温常压下约束",
                "无需大环向等离子体电流维持磁面，但仍可能存在自举电流。");
        q(14, "Why is NIF's historic Laser ICF Q_target > 1 NOT yet a commercial power plant?",
                "Laser beams cool the fuel pellet", "Fusion produces zero fast neutrons", "Gold hohlraums cool the turbines", "Laser wall-plug efficiency <1%",
                "Q_target measures fusion energy vs laser light on target, whereas wall-plug efficiency of glass lasers is <1%.",
                "为何 NIF 著名的激光惯性约束 Q_target > 1 尚不等于商用发电站？",
                "高能激光束会冷却氘氚燃料靶丸", "激光聚变过程完全不产生快中子", "金黑腔会吸收汽轮机全部热能", "玻璃激光壁插效率不足 1%",
                "靶增益只算靶上激光能量，扣掉巨额电网充能与激光转换损耗后整机壁插增益仍远小于 1。");
        q(15, "How does magnetic pinch pressure P_B scale with current I and pinch radius r in a Z-Pinch?",
                "P_B ∝ I² / r²", "Linearly as P_B ∝ I / r", "Inversely as P_B ∝ r² / I", "Independent of drive current",
                "Azimuthal field Bθ = μ₀I/(2πr) gives magnetic pressure Bθ²/(2μ₀) proportional to I²/r².",
                "Z-箍缩装置中，向内压缩的角向磁压 P_B 与脉冲电流 I 及压缩半径 r 如何缩放？",
                "P_B ∝ I² / r²", "按线性关系 P_B ∝ I / r", "按反比关系 P_B ∝ r² / I", "与脉冲驱动电流大小无关",
                "角向磁场 Bθ=μ₀I/(2πr)，磁压 Bθ²/(2μ₀) 严格按电流平方除以半径平方急剧放大。");
        q(16, "What is the primary role of China's CRAFT (KuaFu) facility in Hefei?",
                "Commercial municipal power grid", "Deep-space nuclear launch complex", "Fusion component test platform", "Clinical hospital imaging center",
                "CRAFT qualifies full-scale magnets, 20 MW/m² tungsten divertors, and tritium blankets without plasma burning.",
                "合肥 CRAFT（夸父）大科学设施的核心定位是什么？",
                "向城市电网直供电的商用聚变厂", "深空核热推进火箭综合发射场", "关键部件工程综合验证平台", "大型三甲医院核医学影像中心",
                "CRAFT 专门对全尺寸超导磁体、高热流偏滤器与产氚包层开展工程考核，而非直接放电托卡马克。");
        q(17, "What is a major physics advantage of D–³He fusion over D–T fusion?",
                "Ignites smoothly near 100 °C", "Far fewer 14 MeV neutrons", "Requires zero confining magnets", "Burns ordinary tap water directly",
                "D + ³He → ⁴He + p produces charged particles with far fewer high-energy neutrons, though requiring much higher T.",
                "与 D–T 聚变相比，D–³He 聚变在物理上的一大突出优势是？",
                "在百摄氏度常温附近即可点火", "高能 14 MeV 中子大幅减少", "运行时完全不需要磁场约束", "直接注入普通自来水即可燃烧",
                "D+³He 主要产出带电质子与 α 粒子，大幅减少高能中子活化，但所需点火温度高得多。");
        q(18, "What governs particle end-leakage in an open linear Magnetic Mirror?",
                "Loss cone sin²θ = 1 / R_m", "Earth gravity pulling ions down", "Residual atmospheric wind drag", "Rapid chemical wall oxidation",
                "Particles with pitch angles inside sin²θ < 1/R_m escape through the end mirror plugs.",
                "开放式线性串级磁镜中，决定粒子两端泄漏的核心物理规律是？",
                "损失锥 sin²θ = 1 / R_m", "地球重力向下拉扯带电粒子", "真空室内部空气阻力减速", "等离子体与金属壁剧烈氧化",
                "速度偏角落入损失锥 sin²θ < 1/R_m 的带电粒子无法被端塞反射，会从两端逃逸。");
        q(19, "Why can't an ordinary Geiger-Müller (G-M) tube identify unknown gamma isotopes?",
                "Blind to gamma rays", "Must be cooled in liquid nitrogen", "Full avalanche erases energy info", "Operates only deep underground",
                "Every ionizing event triggers the same saturated avalanche pulse, so G-M tubes count rate without spectroscopy.",
                "为什么普通盖革-米勒（G-M）计数管无法测 γ 能谱、分不清具体核素？",
                "测不到 γ 射线", "需要 77 K 液氮深冷才能工作", "饱和雪崩抹除粒子能量信息", "必须在深地低本底实验室运行",
                "G-M 管无论粒子能量高低都输出统一幅度大脉冲，因此只计数、不分辨能量。");
        q(20, "Why are HPGe gamma detectors normally cooled to cryogenic temperatures?",
                "0.67 eV gap causes high leakage", "Germanium melts at 25 °C", "Cryogens harden the beryllium cap", "Cold walls focus incoming alphas",
                "Cooling suppresses thermal carrier generation across germanium's 0.67 eV bandgap, unlocking ~0.19% FWHM!",
                "为何高纯锗 γ 谱仪通常需要深冷？",
                "窄禁带常温热漏电过大", "锗在 25 °C 熔化", "低温将空气凝结成入射窗口", "低温器壁可以聚焦入射 α 粒子",
                "深冷彻底压低窄禁带锗的热噪声漏电，使其能量分辨率比 NaI(Tl) 锐利三十余倍。");
        q(21, "What is the role of the Equipotential Guard Ring in metrology ion chambers & semiconductors?",
                "Supplies calibration gamma flux", "Chills the crystal", "Reflects scintillation photons", "Shunts surface leakage current",
                "Held at the collector potential, the guard ring intercepts surface creepage before it enters the readout.",
                "计量电离室与半导体探测器中，等电位保护环（Guard Ring）的核心作用是？",
                "提供内置的标准放射性本底", "给晶体降温", "把闪烁光子反射回光电管", "分流表面漏电流",
                "与收集极等电位的保护环截流绝缘表面爬电，保证极微弱信号不被漏电淹没。");
        q(22, "Why can NβNγ/Nc estimate activity in the ideal independent detection model?",
                "Uses empirical tables", "Detector efficiencies cancel", "Measures total sample mass", "Counts with a single G-M tube",
                "For one pair per decay with independent detection, the coincidence rate scales with both efficiencies. Real systems need corrections.",
                "在理想独立探测模型中，为什么 NβNγ/Nc 能估算活度？",
                "查经验表格估算", "两路效率在比值中抵消", "直接精确称量样品原子质量", "仅用单支盖革计数管测计数",
                "对每次衰变都产生一对信号的理想模型，符合率正比于两路效率之积。实测需要修正。");
        q(23, "Why MUST personal dosimeter badges for Hp(10) be calibrated on a 30×30×15 cm Water Slab Phantom?",
                "Cleans badge dust", "Prevents thermal badge overheating", "Mimics human torso backscatter", "Blocks all primary X-ray beams",
                "The human body reflects up to ~40% backscatter photons into your lapel badge; free-in-air misses this!",
                "校准个人剂量工牌深部个人剂量当量 Hp(10) 时，为何必须贴在 30×30×15 cm 水板体模上？",
                "清洗工牌灰尘", "防止高剂量射线把工牌烤热", "复现人体躯干背散射光子", "水体模可彻底挡住全部 X 射线",
                "人体组织会产生显著背散射，悬空校准缺少背散射会导致 Hp(10) 读数严重偏低。");
        q(24, "Why does a CVD Synthetic Diamond detector survive 450 K heat & intense beams where silicon fails?",
                "Wide 5.47 eV gap & tough lattice", "Diamond melts into a cool liquid", "Contains internal liquid nitrogen", "Reflects every incident neutron",
                "Diamond's 5.47 eV bandgap (vs Si 1.12 eV) gives negligible dark current even at 450 K without cooling!",
                "为何 CVD 人工金刚石探测器能在 450 K 高温与强加速器束流中稳健工作，而硅探测器崩盘？",
                "5.47 eV 宽禁带且耐辐照", "金刚石在常温下呈液态循环", "探测器内部自带液氮冷指", "金刚石能反射一切入射中子",
                "相比硅的 1.12 eV 禁带，金刚石 5.47 eV 超宽禁带常温与高温暗电流极低，耐辐照性能极强。");
        q(25, "What gives Proton & Carbon-12 radiotherapy a dramatic advantage over 6 MV X-rays?",
                "Much thinner concrete room walls", "Bragg peak cuts distal dose", "Eliminates all patient imaging", "Operates without wall electricity",
                "Charged particles deposit energy near the end of their range. Carbon fragments can leave a distal dose tail.",
                "质子与碳-12 重离子放疗相比传统 6 MV X 射线最显著的物理优势是什么？",
                "治疗室混凝土屏蔽墙更薄更省", "布拉格峰降低远端剂量", "临床治疗不再需要影像定位", "加速系统完全无需电网供电",
                "带电粒子在射程末端附近集中沉积能量。碳离子产生的碎片可在峰后形成剂量尾。");
        q(26, "How does this model represent a tungsten spallation target without a self-sustaining fission chain?",
                "Fission multiplication set to 0", "Held strictly at k = 1.000", "Driven supercritical above 1.50", "Operated near-critical at 0.99",
                "Incident protons produce spallation neutrons. Zero here means the model omits fission multiplication.",
                "本游戏怎样表示散裂钨靶没有自持裂变链？",
                "裂变增殖项设为 0", "维持在 k = 1.000 临界态", "运行于大于 1.50 超临界区", "维持在 0.99 准临界状态",
                "外来质子可通过散裂产生中子。这里的 0 表示忽略裂变增殖，不表示没有中子。");
        q(27, "Which beam can penetrate thick steel walls to image internal water channels & rubber O-rings?",
                "High-intensity visible laser", "Collimated alpha particle beam", "Low-energy diagnostic X-rays", "Thermal neutron radiography",
                "X-rays are blocked by dense iron electrons, whereas thermal neutrons pass steel easily and scatter off H nuclei!",
                "哪种工业无损检测束流能穿透厚重钢铁，清晰拍出内部水道与橡胶密封圈？",
                "高亮度可见光激光束流", "准直高能 α 粒子束流", "常规低能医用 X 射线束", "热中子照相束流",
                "X 射线被厚钢电子云强烈吸收，而热中子轻松穿钢却与氢核强烈散射，与 X 射线完美互补。");
        q(28, "Why does a Liquid Hydrogen (LH₂) NERVA Nuclear Rocket achieve ~900 s Isp (double chemical)?",
                "Hydrogen combusts with liquid O₂", "Mars orbit eliminates rocket mass", "Low H₂ molecular mass (M=2)", "Solar wind pushes the nozzle",
                "Exhaust velocity scales inversely with √M; heating pure H₂ (M=2) instead of H₂O exhaust (M=18) doubles Isp!",
                "为何液氢 NERVA 核热火箭比冲高达 ~900 秒，几乎是顶级化学火箭的两倍？",
                "液氢在反应堆芯与液氧剧烈燃烧", "火星轨道重力场完全消失为零", "纯氢分子量极轻 (M=2)", "借助太阳风推动喷管持续加速",
                "热核直接加热极轻纯氢（M=2）喷出，避免了化学火箭水蒸气（M=18）分子量过大的物理天花板。");
        q(29, "Why does a Lunar Kilopower micro-reactor need huge glowing umbrella fins?",
                "Shades lunar crew from rainfall", "Vacuum heat rejects via T⁴", "Harvests strong lunar trade winds", "Stores pressurized liquid methane",
                "With no atmosphere for convection, Stefan-Boltzmann radiation P = εσAT⁴ dictates radiator wing area!",
                "为何月球千瓦核微堆（Kilopower）必须展开硕大的伞形发光翼板？",
                "给月球基地宇航员遮风挡雨", "真空只能靠 T⁴ 辐射散热", "收集月球季风驱动涡轮发电", "用来储存高压液态甲烷燃料",
                "太空真空无法靠空气吹风散热，唯有依靠大面积高温翼板按斯特藩-玻尔兹曼 T⁴ 定律向外辐射废热。");
        q(30, "What happens to power after the beam stops in the subcritical ADS model?",
                "Fission drops, decay heat stays", "Switches onto backup dry cells", "Core contains zero nuclear fuel", "Submerged deep inside polar ice",
                "A subcritical chain cannot sustain itself. Delayed neutrons and heat from radioactive decay persist.",
                "次临界 ADS 模型中关闭外部束流后，功率怎样变化？",
                "裂变骤降，仍有衰变热", "自动切换由干电池组供电", "堆芯原本不装任何核燃料", "整座装置深埋于极地冰川下",
                "次临界系统无法自持链式反应。失去外源后仍有缓发中子和放射性衰变产生的热。");
    }

    private void ach(String id, String enTitle, String enDesc, String zhTitle, String zhDesc) {
        pair("ach.nucleolab." + id + ".title", enTitle, zhTitle);
        pair("ach.nucleolab." + id + ".desc", enDesc, zhDesc);
    }

    private void q(int id, String enP, String en0, String en1, String en2, String en3, String enEx,
                   String zhP, String zh0, String zh1, String zh2, String zh3, String zhEx) {
        String base = String.format(java.util.Locale.ROOT, "quiz.nucleolab.q%02d.", id);
        pair(base + "prompt", enP, zhP);
        pair(base + "c0", en0, zh0);
        pair(base + "c1", en1, zh1);
        pair(base + "c2", en2, zh2);
        pair(base + "c3", en3, zh3);
        pair(base + "explain", enEx, zhEx);
    }
}
