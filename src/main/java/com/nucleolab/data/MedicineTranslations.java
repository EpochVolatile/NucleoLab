package com.nucleolab.data;

import java.util.function.BiConsumer;

/**
 * Complete Bilingual (en_us / zh_cn) Strings for NucleoLab 11.0.0:
 *  - Clinical TOF PET/CT & SPECT Imaging Suite, Neutron Cross-Section & Doppler Lab, Control Room EOP Emergency Drills
 *  - 3 New Core Nuclides (Ac-225, Gd-155, Be-10) -> 55 Total
 *  - 15 New Visible Vanilla Achievements -> 45 Total
 *  - 15 New Interactive Physics Quiz Questions (Q31..Q45) -> 45 Total
 *  - Stage 13 Experiments (exp_81..exp_84) -> 84 Total + 4 Encyclopedia Articles
 */
final class MedicineTranslations {
    private final boolean chinese;
    private final BiConsumer<String, String> add;

    MedicineTranslations(boolean chinese, BiConsumer<String, String> add) {
        this.chinese = chinese;
        this.add = add;
    }

    private void pair(String key, String en, String zh) {
        add.accept(key, chinese ? zh : en);
    }

    void addAll() {
        pair("lab.nucleolab.charge","Use a calibrated proportional tube with a thin alpha source or a calibrated chip with a matching source in a closed lead castle.","闭合铅室。用已标定的正比管与薄 α 源，或已标定的芯片与匹配源。");
        pair("lab.nucleolab.record","#%s · %s","#%s · %s");
        pair("lab.nucleolab.holders","Ni mirror / specimen","镍超镜 / 样品");
        pair("h16.nucleolab.ams.iso_be10","¹⁰Be · quartz","¹⁰Be · 石英");
        pair("h16.nucleolab.status.ams_quartz","¹⁰Be · quartz exposure","¹⁰Be · 石英暴露测年");
        pair("nobel12.nucleolab.bubble.ev_charged_current","Charged current · μ","弱带电流 · μ");
        pair("nobel12.nucleolab.status.bubble_cc","Charged lepton track","带电轻子径迹");
        pair("lab.nucleolab.wu","⁶⁰Co / CMN","⁶⁰Co 源 / CMN 晶体");
        pair("lab.nucleolab.out","γ outside SDD range","γ 超出 SDD 能段");
        pair("lab.nucleolab.preview","Setup only · no record","空载调试 · 不出记录");
        pair("lab.nucleolab.string","⁷⁶Ge · HPGe string","⁷⁶Ge · 高纯锗探测器串");
        pair("lab.nucleolab.bg","Veto lost · high background","防护联锁 · 本底升高");
        pair("facility.nucleolab.btn.25","Stage","换载台");
        pair("facility.nucleolab.btn.27","Wheel","转靶轮");
        pair("facility.nucleolab.btn.28","Replay","回看");
        pair("facility.nucleolab.btn.29","Slide","移滑座");
        pair("facility.nucleolab.btn.33","Wire","装串");
        pair("facility.nucleolab.alarm.21","Load ¹¹Li, ¹³²Sn or p̄","装入锂-11、锡-132 或反质子");
        pair("facility.nucleolab.alarm.22","⁶⁰Co + CMN required","需要 ⁶⁰Co 源和 CMN 晶体");
        pair("facility.nucleolab.alarm.23","Fit blue ice","装入蓝冰冷源");
        pair("facility.nucleolab.alarm.24","Fit antimatter flask","装入反物质约束瓶");
        pair("facility.nucleolab.alarm.25","Glass vial or ¹²C","空载 · 放入玻璃瓶或 ¹²C");
        pair("facility.nucleolab.alarm.26","Align only · fit ²²⁹Th crystal","预调光路 · 待装核钟晶体");
        pair("facility.nucleolab.alarm.27","Tune only · match target","调束 · 靶样与通道不符");
        pair("facility.nucleolab.alarm.28","Fit LH₂ tank","装入液氢罐");
        pair("facility.nucleolab.alarm.29","Ni + honey / Cu / amethyst","镍镜＋蜂蜜、铜或紫晶");
        pair("facility.nucleolab.alarm.30","Apple / vial / paper by mode","按批次装苹果、玻璃瓶或纸");
        pair("facility.nucleolab.alarm.31","Fit a W tile","装入钨装甲试片");
        pair("facility.nucleolab.alarm.32","Fit FLiBe","装入 FLiBe 盐样");
        pair("facility.nucleolab.alarm.33","Load ⁷⁶Ge and wire","放入 ⁷⁶Ge 晶体并装串");
        pair("facility.nucleolab.alarm.34","Batch complete · exchange","批次已完成 · 请取回更换");
        pair("facility.nucleolab.alarm.35","Replace worn tile","更换损毁试片");
        pair("facility.nucleolab.alarm.36","All channels offline","探测通道全断开");
        pair("facility.nucleolab.alarm.10","Close shielding door","治疗屏蔽门未闭合");
        pair("facility.nucleolab.alarm.11","Clear the couch travel path","清理扫描床移动路径");
        pair("facility.nucleolab.alarm.12","Check the target and pneumatic line","核对靶材与气动传输管");
        pair("facility.nucleolab.btn.1","Couch","移床");
        pair("facility.nucleolab.batch.1", "%s · target #%s · t%s", "%s · 靶批 #%s · t%s");
        pair("facility.nucleolab.batch.2", "%s · vial #%s · t%s", "%s · 分装 #%s · t%s");
        pair("facility.nucleolab.batch.3", "%s · checked #%s · t%s", "%s · 已核验 #%s · t%s");
        pair("facility.nucleolab.dry", "Tuning only · no batch", "空载调束 · 不生成批次");
        pair("facility.nucleolab.offline", "Hall offline at %s %s %s", "机房离线，检查 %s %s %s");
        pair("facility.nucleolab.cask", "%s · cask #%s", "%s · 运输容器 #%s");
        pair("facility.nucleolab.alarm.1", "Quench · helium low", "失超告警 · 液氦不足");
        pair("facility.nucleolab.alarm.2", "RF cage open", "射频屏蔽未闭合");
        pair("facility.nucleolab.alarm.3", "Iron in exclusion zone", "禁区内检出铁磁物");
        pair("facility.nucleolab.alarm.4", "Check tracer in the well first", "缺少井型活度计核验的示踪剂");
        pair("facility.nucleolab.alarm.5", "Align the couch", "六维床待对中");
        pair("facility.nucleolab.alarm.6", "Confirm the plan", "床位对中，待确认计划");
        pair("facility.nucleolab.alarm.7", "Start the SRF injector first", "请先启动前级直线注入器");
        pair("facility.nucleolab.alarm.8", "Reactor offline · degraded", "机组离线 · 安全降级");
        pair("facility.nucleolab.alarm.9", "Position crane over cask", "吊车与运输容器未对中");
        pair("facility.nucleolab.btn.3", "Rotate", "转探头");
        pair("facility.nucleolab.btn.4", "Align", "对中");
        pair("facility.nucleolab.btn.confirm", "Confirm", "确认");
        pair("facility.nucleolab.btn.8", "TOF arm", "换束线");
        pair("facility.nucleolab.btn.9", "Station", "换站");
        pair("facility.nucleolab.btn.10", "Unlink", "断开");
        pair("facility.nucleolab.btn.11", "Crane", "吊车");
        pair("facility.nucleolab.info.1", "PET · bed docked", "PET · 扫描床就位");
        pair("facility.nucleolab.info.2", "RF sealed · 4.2 K · Fe clear", "射频门闭合 · 4.2 K · 无铁磁物");
        pair("facility.nucleolab.info.4", "6D aligned · plan confirmed", "床位对中 · 计划已确认");
        pair("facility.nucleolab.info.10", "Local drill · bind with I&C cable", "本地演练 · 可用仪控线接机组");
        pair("facility.nucleolab.info.11", "Cask aligned", "运输容器已对中");
        pair("facility.nucleolab.info.7", "Target %s · tune only if empty", "靶材 %s · 空载仅调束");
        pair("facility.nucleolab.lot", "Lot #%s", "批号 #%s");
        pair("facility.nucleolab.pipe", "Check target, pipe or hot cell inlet", "检查靶材、管路或热室入口");
        pair("facility.nucleolab.cell.vial", "Vial %s", "药瓶活度 %s");
        pair("facility.nucleolab.cell.preview", "Estimate %s", "预计活度 %s");
        pair("facility.nucleolab.cell.empty", "Insert capsule", "等待靶盒");
        pair("facility.nucleolab.cell.ready", "Ready to separate", "可开始分离");
        pair("facility.nucleolab.cell.collect", "Collect released vial", "已放行，请取走药瓶");
        pair("facility.nucleolab.mistake", "Hot cell assembly or QC incomplete", "热室组件或质控条件不全");
        pair("facility.nucleolab.need.pie", "Clear output and load alloy coupon", "清空输出槽并放入辐照试片");
        pair("facility.nucleolab.report.pie", "PIE · %s", "辐照后检验 · %s");
        pair("facility.nucleolab.need.case", "Clear output and load seized sample", "清空输出槽并放入查获的样品");
        pair("facility.nucleolab.report.case", "Isotope fingerprint · %s", "同位素指纹 · %s");
        pair("facility.nucleolab.need.age", "Clear output and load fossil", "清空输出槽并放入化石");
        pair("facility.nucleolab.report.age", "Dating · %s", "测年 · %s");
        pair("facility.nucleolab.need.star", "Clear output and load Ni-56 sample", "清空输出槽并放入Ni-56 样品");
        pair("facility.nucleolab.report.star", "Stellar path · %s", "恒星核合成 · %s");
        pair("facility.nucleolab.need.see", "Clear output and load TMR chip", "清空输出槽并放入抗辐射芯片");
        pair("facility.nucleolab.report.see", "SEE · %s", "单粒子效应 · %s");
        pair("facility.nucleolab.need.ndt", "Clear output and load iron ingot", "清空输出槽并放入铁锭");
        pair("facility.nucleolab.report.ndt", "NDT · %s", "探伤 · %s");
        pair("mega.nucleolab.status.csns_short_path","Flight path too short","飞行路径不足");
        pair("block.nucleolab.spect_camera_console", "Dual-head SPECT camera", "双探头 SPECT 伽马相机");
        // Items & Blocks
        pair("item.nucleolab.ac225_tat_vial", "²²⁵Ac Targeted Alpha Therapy (TAT) Vial", "²²⁵Ac 靶向 α 治疗 (TAT) 临床核药瓶");
        pair("item.nucleolab.operator_license_badge", "Senior Reactor Operator (SRO) License Badge", "核电高级操纵员 (SRO) 执业徽章");
        pair("block.nucleolab.pet_lyso_detector_ring", "1:1 511 keV LYSO(Ce) PET Detector Ring", "1:1 511 keV LYSO(Ce) PET 探测环");
        pair("block.nucleolab.ct_helical_gantry_arch", "1:1 Helical CT Attenuation Gantry Arch", "1:1 螺旋 CT 衰减校正机架拱门");
        pair("block.nucleolab.pet_ct_scanner_console", "Clinical TOF PET/CT & SPECT Tomograph", "临床飞行时间 PET/CT 与 SPECT 断层成像台");
        pair("block.nucleolab.neutron_cross_section_bench", "Neutron Cross-Section & Doppler Lab", "中子截面共振与多普勒展宽实验台");
        pair("block.nucleolab.emergency_drill_console", "Control Room Emergency Drill Simulator", "核电主控室应急规程 (EOP) 演练模拟器");

        // PET/CT & SPECT UI
        pair("met.nucleolab.clin.error", "Relative error %s%%", "相对误差 %s%%");
        pair("met.nucleolab.clin.current", "Ion current %s pA", "电离电流 %s pA");
        pair("met.nucleolab.clin.activity", "Reading %s MBq", "示值 %s MBq");
        pair("met.nucleolab.clin.sum", "2505 keV sum · %s counts", "2505 keV 和峰 · %s 计数");
        pair("met.nucleolab.clin.preview", "Predicted response", "预估响应 · 未核验");
        pair("met.nucleolab.clin.check", "Match the dial to the sample. Measure with a blank certificate, then take the verified sample from the left slot.", "将核素档位调到与样品一致，放入空白证书，点击实测。核验后从左边样品槽取回原样品。");
        pair("met.nucleolab.clin.transfer.f18", "F-18 verified. Take this sample to PET/CT. The separate certificate stays in the output slot.", "氟-18 样品已核验。取出左侧样品，送到 PET/CT。右侧是单独签发的证书。");
        pair("met.nucleolab.clin.transfer.tc99m", "Tc-99m verified. Take this sample to SPECT. Pick up the certificate separately.", "锝-99m 样品已核验。取出左侧样品，送到 SPECT。右侧是单独签发的证书。");
        pair("med11.nucleolab.pet.pending", "Ready to acquire", "参数已就绪 · 等待采集");
        pair("med11.nucleolab.pet.preview", "Model preview · 8×8", "8×8 模型预览");
        pair("med11.nucleolab.pet.on", "On", "开");
        pair("med11.nucleolab.pet.off", "Off", "关");
        pair("med11.nucleolab.pet.f18", "Insert verified F-18 from the well chamber.", "装入井型台核验过的氟-18 样品。");
        pair("med11.nucleolab.pet.tc99m", "Insert verified Tc-99m from the well chamber.", "装入井型台核验过的锝-99m 样品。");
        pair("med11.nucleolab.pet.btn_mod", "PET / SPECT", "切换 PET/SPECT");
        pair("med11.nucleolab.pet.btn_crys", "LYSO / BGO", "晶体 LYSO/BGO");
        pair("med11.nucleolab.pet.btn_ct", "CT μ-Map", "CT 衰减校正");
        pair("med11.nucleolab.pet.btn_coin", "Coinc / Coll", "符合/准直器");
        pair("med11.nucleolab.pet.btn_win", "4.5 / 25 ns", "时间窗 4.5/25ns");
        pair("med11.nucleolab.pet.btn_scan", "Acquire Scan", "采集断层图像");
        pair("med11.nucleolab.pet.header_pet", "TOF PET/CT · 511 keV Coincidence", "飞行时间 PET/CT · 511 keV 符合");
        pair("med11.nucleolab.pet.header_spect", "SPECT · 140 keV Lead Collimator", "SPECT 伽马相机 · 140 keV 铅准直");
        pair("med11.nucleolab.pet.sens", "Sensitivity: %s%%", "系统灵敏度：%s%%");
        pair("med11.nucleolab.pet.fwhm", "FWHM %s mm · TOF ×%s", "空间分辨 %s mm · TOF ×%s");
        pair("med11.nucleolab.pet.contrast", "Contrast %s:1 · Win %s ns", "病灶对比 %s:1 · 窗宽 %s ns");
        pair("med11.nucleolab.pet.flags", "CT μ-Map: %s · Collim/Coinc: %s", "CT 校正：%s · 符合/准直：%s");
        pair("med11.nucleolab.pet.slice_title", "8×8 Axial Tumor Slice", "8×8 轴向断层重建热图");
        pair("med11.nucleolab.pet.hint", "PET uses pairs of 511 keV photons. Compare the model sensitivity with a collimated SPECT scan. Results depend on the detector and settings.", "PET 利用成对的 511 keV 光子符合成像。对比 SPECT 的铅准直模式，观察探测器和设置如何影响模拟灵敏度。");
        pair("med11.nucleolab.status.med11_tof_pet_ct_lyso_diagnostic_locked", "LYSO 220 ps TOF PET/CT LOCKED!", "LYSO 220 ps 飞行时间 PET/CT 诊断清晰！");
        pair("med11.nucleolab.status.med11_bgo_pet_ct_no_tof_qualified", "BGO PET/CT OK (No TOF Gain)", "BGO PET/CT 成像合格（无 TOF 增益）");
        pair("med11.nucleolab.status.med11_spect_collimated_diagnostic_ok", "SPECT Collimated OK (~0.015% Sens)", "SPECT 铅准直成像合格（灵敏度仅 ~0.015%）");
        pair("med11.nucleolab.status.med11_pet_needs_511kev_positron_not_tc99m", "PET needs a positron emitter.", "PET 需要发射正电子的示踪剂。");
        pair("med11.nucleolab.status.med11_load_fdg_f18_positron_vial", "Load a positron emitter such as F-18 or Ga-68.", "可装入氟-18 或镓-68 等正电子示踪剂。");
        pair("med11.nucleolab.status.med11_pet_coincidence_window_off_blurred", "Coincidence OFF — Blurred Single Flood!", "电子符合窗关闭 — 图像完全模糊失效！");
        pair("med11.nucleolab.status.med11_enable_ct_attenuation_mu_map", "Enable CT μ-Map Attenuation Correction!", "请开启 CT 衰减校正消除深部冷伪影！");
        pair("med11.nucleolab.status.med11_coincidence_window_too_wide_randoms", "Window >18 ns — Random Flood!", "符合窗 >18 ns 偶然符合泛滥，请调回 4.5 ns！");
        pair("med11.nucleolab.status.med11_load_tc99m_single_photon_vial", "Load Tc-99m / Lu-177 Vial in Slot 1!", "请在槽 1 装入 Tc-99m 或 Lu-177 单光子示踪剂！");
        pair("med11.nucleolab.status.med11_spect_missing_lead_collimator_washout", "Collimator OFF — Total Washout!", "未装铅准直器 — 伽马射线四散完全无图像！");

        // Neutron Cross-Section & Doppler Lab UI
        pair("med11.nucleolab.xs.btn_iso", "Cycle Isotope", "切换靶核素");
        pair("med11.nucleolab.xs.btn_temp", "Temp +300 K", "温度 +300 K");
        pair("med11.nucleolab.xs.btn_energy", "Probe Energy", "切换探测能点");
        pair("med11.nucleolab.xs.btn_scan", "Measure σ(E) & Doppler", "扫描截面谱与多普勒反馈");
        pair("med11.nucleolab.xs.header", "%s · %s K · E = %s", "%s · %s K · 探测能点 %s");
        pair("med11.nucleolab.xs.stats", "σ = %s b · Δρ_D = %s pcm", "截面 σ = %s 靶 · 多普勒 %s pcm");
        pair("med11.nucleolab.xs.ieff", "Eff. Resonance Integral: %s b", "有效共振积分 I_eff：%s 靶");
        pair("med11.nucleolab.xs.legend", "Cyan=300 K Cold · Amber=Hot Doppler", "青线=300 K 冷态 · 琥珀=高温多普勒展宽");
        pair("med11.nucleolab.xs.hint", "Heating U-238 from 300 K to 1200 K broadens its 6.67 eV resonance, capturing more neutrons and instantly suppressing power (α_D < 0)!", "将 U-238 从 300 K 加热至 1200 K，6.67 eV 尖锐共振峰多普勒展宽吸收更多中子，提供瞬时负温度反馈！");
        pair("med11.nucleolab.status.med11_u238_doppler_negative_feedback_proven", "U-238 Doppler Negative Feedback PROVEN!", "U-238 多普勒展宽瞬时负反馈验证成功！");
        pair("med11.nucleolab.status.med11_heat_u238_to_1200k_for_doppler_broadening", "Raise U-238 Fuel Temp to 1200 K!", "请将 U-238 燃料温度升至 1200 K 观察展宽！");
        pair("med11.nucleolab.status.med11_giant_thermal_poison_resonance_observed", "Giant Thermal Poison Peak Measured!", "已测得百万靶级热中子强毒物共振峰！");
        pair("med11.nucleolab.status.med11_c12_ultra_low_capture_ideal_moderator", "C-12 Ultra-Low Capture (0.0035 b) OK!", "C-12 超低寄生吸收（0.0035 靶）理想慢化剂！");
        pair("med11.nucleolab.status.med11_cross_section_curve_measured", "1/v & Resonance σ(E) Curve Logged!", "1/v 律与共振截面 σ(E) 扫描记录完成！");

        // Emergency Drill UI & 6 Authentic EOP Scenarios
        pair("med11.nucleolab.drill.btn_next", "Next Drill Scenario ↻", "切换下一应急演练场景 ↻");
        pair("med11.nucleolab.drill.banner", "DRILL #%s/%s · SRO Passed: %s/4", "应急演练 #%s/%s · SRO 考核：%s/4");
        pair("med11.nucleolab.drill.pass", "SAFE RESPONSE! +XP Awarded:", "处置正确！已发放经验值：");
        pair("med11.nucleolab.drill.fail", "UNSAFE ACTION! Review Physics EOP:", "处置不当！请复盘核安全物理规程：");
        pair("med11.nucleolab.drill.ready", "Diagnose the live alarm and execute the safe Emergency Operating Procedure!", "请根据左侧实时报警参数，选择符合物理规律的安全应急规程！");
        pair("med11.nucleolab.drill.output", "SRO license", "高级操纵员执照");
        pair("med11.nucleolab.drill.hint", "Pass 4/6 Control Room EOP drills to earn the SRO License Badge; pass all 6 for the Commander Challenge!", "通过 4/6 主控室应急演练赢取高级操纵员 (SRO) 徽章；通关全部 6 项解锁零失误指挥官挑战成就！");
        drill(1, "LARGE-BREAK LOCA · Rapid Depressurization",
                "Primary P dropped 15.5 → 6.2 MPa! Sump rising, core outlet 640 K.",
                "Verify SCRAM + HPSI & Spray", "Pull Rods for Power", "Vent Containment Open", "Turn Off All Pumps",
                "ECCS High-Pressure Safety Injection keeps core submerged while containment spray condenses steam.",
                "大破口失水事故 (LOCA) · 一回路急剧降压",
                "一回路压力从 15.5 骤降至 6.2 MPa！安全壳地坑液位上涨，堆芯出口 640 K。",
                "确认停堆 + 启安注与喷淋", "继续提棒维持发电", "打开安全壳直接泄压", "关闭所有应急水泵",
                "高压安注 (HPSI) 保持堆芯淹没冷却，安全壳喷淋冷凝蒸汽压降。");
        drill(2, "STATION BLACKOUT (SBO) · Zero AC Power",
                "Grid & diesels LOST! Decay heat rising, H₂ trending up inside dome.",
                "Wait for Grid Only", "Flood Turbine Hall", "Engage PRHR + Verify PAR", "Open Vessel Head",
                "Gravity PRHR removes decay heat and platinum PAR plates recombine H₂ with ZERO AC power!",
                "全厂断电事故 (SBO) · 丧失全部交流电源",
                "外部电网与应急柴油机全失！堆芯衰变热积聚，安全壳内氢气浓度攀升。",
                "原地干等电网恢复", "向汽轮机厂房灌水", "投运 PRHR 并核查 PAR", "打开压力容器顶盖",
                "顶置重力 PRHR 导出衰变热，铂钯催化 PAR 零电耗压低氢气浓度！");
        drill(3, "XENON-135 DEAD-TIME PIT After Load Drop",
                "k_eff sinking fast 4 h after power drop; Xe-135 peaking from I-135 decay.",
                "Bypass SCRAM & Pull All", "Hold Safe Margin & Wait", "Drain All Water", "Inject Cold Boron Only",
                "Never bypass safety interlocks to fight a Xenon pit — let Xe-135 decay naturally (T½ = 9.14 h)!",
                "功率骤降后陷入 氙-135 (碘坑) 死区",
                "降功率 4 小时后 k_eff 持续下跌，I-135 衰变导致 Xe-135 毒物快速筑峰。",
                "切除保护联锁强行全提棒", "保持安全裕度耐心待氙衰变", "排空堆芯冷却水", "仅大量注入冷硼水",
                "切尔诺贝利惨痛教训：绝不可切除联锁硬扛碘坑，须静待 9.14 h 半衰期氙峰回落！");
        drill(4, "STEAM GENERATOR TUBE RUPTURE (SGTR)",
                "Secondary loop N-16 & gamma alarm 420 µSv/h on Loop A; primary leaking to SG-A.",
                "Keep SG-A Steaming", "Raise Primary to 18 MPa", "Open Relief to Sky", "Isolate SG-A & Cool Loop B",
                "Isolating the ruptured SG stops radioactive bypass while cooling via the intact loop equalizes pressure.",
                "蒸汽发生器传热管破裂 (SGTR)",
                "A 环路二回路突发 420 µSv/h γ 报警！高压一回路冷却剂正漏入 A 蒸汽发生器。",
                "继续用 A 环路直排发电", "将一回路升压至 18 MPa", "向大气直排主蒸汽", "隔离 A 环路并用 B 环冷却",
                "迅速隔离破损蒸汽发生器切断外泄通道，经完好 B 环路降温降压平衡压差。");
        drill(5, "SYNCHROTRON TUNE RESONANCE (Q = 4.50)",
                "BLM loss monitors spiking 3200 µSv/h! Half-integer resonance Q = 4.50 growing.",
                "Fire BLM Kicker → Dump", "Boost RF Voltage 2×", "Turn Off Dipoles", "Ignore Loss Spikes",
                "Fast BLM abort sends the 12 GeV beam safely into the Lead Beam Dump before superconducting magnet quench!",
                "同步储存环工作点共振告警 (Q = 4.50)",
                "束流损失监测器 BLM 飙升至 3200 µSv/h！半整数工作点共振 Q=4.50 导致束斑发散。",
                "触发快踢磁铁卸束进垃圾桶", "将射频电压翻倍硬推", "直接切断二极弯转磁铁", "忽略局部失束尖峰",
                "BLM 毫秒级触发快踢磁铁将高能束流安全导入重铅束流垃圾桶，避免超导磁体失超！");
        drill(6, "HPGe DEWAR VACUUM BREACH · Crystal Warming",
                "Dewar vacuum degraded to 10⁻² mbar; frost forming, crystal rising toward 108 K!",
                "Raise HV to +5000 V", "Pour Warm Water On", "Ramp HV Bias to 0 V Now", "Shake Cryostat",
                "Warm Ge has tiny 0.67 eV bandgap — thermal leakage current under HV will destroy the cold FET preamp!",
                "高纯锗 (HPGe) 杜瓦高真空失效 · 晶体升温",
                "杜瓦真空恶化至 10⁻² mbar！外壳结霜，锗晶体正从 77 K 升向 108 K！",
                "把高压偏压升至 +5000 V", "用温水浇淋杜瓦除霜", "立即将高压偏压降归 0 V", "剧烈晃动液氮杜瓦",
                "锗禁带仅 0.67 eV，升温后热漏电流暴涨，若不断高压将瞬间烧毁冷端场效应前放！");

        // 15 New Visible Achievements (30 -> 45!)
        ach("pet_ct_tof_radiologist", "511 keV TOF PET/CT Radiologist", "Acquire a 220 ps LYSO Time-of-Flight PET/CT clinical scan with CT μ-map!", "511 keV 飞行时间 PET/CT 医师", "开启 CT 衰减校正与 220 ps LYSO 飞行时间采集高清 PET/CT 断层像！");
        ach("spect_vs_pet_sensitivity", "Electronic vs Lead Collimation", "Contrast SPECT mechanical lead collimation against PET electronic coincidence!", "电子准直 vs 铅准直", "比较 SPECT 铅准直与 PET 电子符合的模拟灵敏度。");
        ach("doppler_negative_feedback", "Doppler Negative Feedback (α_D < 0)", "Heat U-238 to 1200 K to prove 6.67 eV Doppler resonance broadening!", "多普勒瞬时负反馈", "将 U-238 升至 1200 K 实证 6.67 eV 共振峰展宽带来的天然负反应性！");
        ach("xenon_poison_spectrum", "2.65-Million-Barn Xenon Wall", "Measure Xe-135's giant thermal capture peak and fast-spectrum drop.", "两百六十五万靶氙墙", "实测 Xe-135 惊人的热中子共振毒物峰及其在快谱中暴跌百万倍的特性。");
        ach("senior_reactor_operator", "Licensed Senior Reactor Operator", "Pass 4 Control Room Emergency Operating Procedure drills and earn the SRO Badge!", "持证高级核电操纵员 (SRO)", "通过 4 项核电主控室应急规程演练，获颁高级操纵员执业徽章！");
        ach("zero_error_eop_commander", "Zero-Error EOP Chief Commander", "Master ALL 6 Control Room Emergency Drills (LOCA, SBO, Xe-Pit, SGTR, Q=4.5, HPGe)!", "零失误核安全总指挥官", "通关全部 6 项高危主控室应急演练（失水、断电、碘坑、传热管、共振、失冷）！");
        ach("targeted_alpha_therapy", "²²⁵Ac 4-Alpha Magic Bullet", "Discover Actinium-225 for single-cell Targeted Alpha Therapy (TAT)!", "²²⁵Ac 四重 α 精准导弹", "合成并发现用于靶向 α 肿瘤精准治疗的锕-225 同位素！");
        ach("cosmogenic_ice_core_clock", "Cosmogenic ¹⁰Be Ice-Core Clock", "Discover cosmic-ray spallation Beryllium-10 (1.39 Myr chronometer)!", "宇宙成因 ¹⁰Be 冰芯时钟", "发现由高能宇宙线散裂大气生成的百万年冰芯地质时钟铍-10！");
        ach("csns_spallation_director", "CSNS Non-Fission Spallation Director", "Operate a 1.6 GeV Spallation Neutron Source (k_eff=0) with 20 K H₂ TOF!", "散裂中子源靶站主任", "运行零裂变风险（k_eff=0）的 1.6 GeV 散裂中子源与 20 K 液氢 TOF 谱仪！");
        ach("ssrf_xfel_photon_master", "10³³ Coherent X-Ray Photon Master", "Resolve crystal Bragg diffraction with an SSRF Undulator or XFEL beamline!", "10³³ 相干 X 射线大师", "用同步辐射波荡器或自由电子激光 XFEL 解析 Si(111) 布拉格衍射！");
        ach("lhaaso_pevatron_hunter", "LHAASO PeVatron Gamma Hunter", "Reject >99.95% cosmic protons via muon-poor Water Cherenkov veto!", "拉索拍电子伏源猎手", "用海拔 4410 米拉索水切伦科夫贫 μ 否决捕获银河系 PeV γ 射线源！");
        ach("materials_100_dpa_survivor", "100-dpa Fusion First-Wall Survivor", "Qualify ODS Nano-Oxide Steel or SiC/SiC above 80 dpa neutron damage!", "百 dpa 聚变第一壁幸存者", "在热室 PIE 中验证纳米 ODS 钢或 SiC 复合材料扛住 >80 dpa 强中子损伤！");
        ach("tmr_rad_hard_engineer", "Deep-Space TMR Rad-Hard Engineer", "Defeat cosmic heavy-ion SEL latchup with Triple-Modular Redundancy!", "深空三模冗余抗辐照总师", "采用航天三模冗余 TMR 芯片击败宇宙重离子单粒子闩锁烧毁！");
        ach("dual_beam_ndt_inspector", "Neutron Vision Inside Solid Steel", "Image hydrogenous water channels inside thick steel via Thermal Neutron NDT!", "热中子透视厚钢大师", "巧用热中子照相穿透 X 射线盲区的厚钢壳，清晰拍出内部水道！");
        ach("grand_laureate_84", "NucleoLab Grand Laureate (84/84 & 55/55)", "Complete ALL 84 guided experiments across 13 stages AND discover all 55 core nuclides!", "核理视界终身大满贯桂冠 (84/84)", "通关十三期全部 84 项实验并集齐 55 种核心核素，登顶核科学殿堂！");

        // 15 New Bilingual Quiz Questions (Q31..Q45, length-balanced)
        q(31, "Why is PET often more sensitive than mechanically collimated SPECT?",
                "Uses heavier lead walls", "Electronic 511 keV coincidence", "SPECT has no crystals", "PET runs in vacuum space",
                "Coincidence detection avoids mechanical collimator losses. The gain depends on the scanner and acquisition.",
                "与使用机械准直器的 SPECT 相比，PET 为何通常更灵敏？",
                "PET 的外部铅屏蔽体更厚重", "511 keV 电子符合准直", "SPECT 内部没有晶体", "PET 扫描环必须在太空运行",
                "符合探测可减少机械准直带来的损失。具体增益取决于设备和成像条件。");
        q(32, "In 220 ps Time-of-Flight (TOF) PET, how precisely is an annihilation localized along its LOR?",
                "About 50 meters", "Precisely 0.001 mm resolution", "Δx = c·Δt/2 ≈ 3.3 cm", "Provides zero spatial localization",
                "Light travels ~0.03 cm/ps, so a 220 ps coincidence timing resolution pins the vertex within ~3.3 cm!",
                "在 220 ps 飞行时间（TOF）PET 中，正电子湮灭点沿响应线的定位精度 Δx 约为：",
                "沿响应线约 50 米误差范围", "精确到 0.001 毫米以内", "约 3.3 厘米（c·Δt/2）", "飞行时间不提供任何空间定位信息",
                "光速约 0.03 cm/ps，220 ps 时间分辨按 c·Δt/2 即可把湮灭位置锁定在约 3.3 厘米区间内，大幅降噪！");
        q(33, "Why is a helical CT scan paired with PET in modern PET/CT scanners?",
                "Supplies tissue μ-map correction", "Warms the patient", "Replaces injected F-18 tracer", "Generates therapeutic fast neutrons",
                "Deep organ gammas attenuate strongly in tissue; CT Hounsfield units build the exact μ-map for quantitative SUV!",
                "现代 PET/CT 为何必须将螺旋 CT 与 PET 融合在同一机架中？",
                "提供 μ 图校正组织衰减", "用来给患者保暖", "用来替代注射用的 F-18 示踪剂", "用于向病灶发射治疗用快中子",
                "深部病灶发出的 511 keV 光子会被人体组织显著衰减，CT 提供的精确 μ 图用于衰减校正与解剖融合定位。");
        q(34, "Why does heating U-238 fuel to 1200 K immediately reduce reactor reactivity?",
                "Fuel evaporates fast", "Thermal neutrons completely freeze", "U-238 decays instantaneously to Pb", "6.67 eV Doppler resonance widens",
                "Thermal motion broadens U-238's sharp resonances, increasing effective capture and giving instant negative α_D < 0!",
                "为什么将 U-238 燃料加热至 1200 K 会瞬间拉低反应堆反应性？",
                "二氧化铀芯块会瞬间全部蒸发", "堆内所有热中子会彻底停滞", "U-238 会在高温下瞬间变成铅", "6.67 eV 共振峰多普勒展宽",
                "高温原子热运动使 U-238 尖锐共振峰展宽、降低自屏效应，有效俘获积分增大，产生天然瞬时负反馈！");
        q(35, "How does Xe-135's neutron capture cross-section change from thermal (0.025 eV) to fast (2 MeV) reactors?",
                "Rises 100×", "Drops by over 10⁶×", "Remains flat across all energies", "Turns into a negative cross-section",
                "Xe-135's huge capture resonance sits at 0.084 eV; in fast-spectrum reactors (SFR/LFR) xenon poisoning nearly vanishes!",
                "氙-135 的中子俘获截面从热堆（0.025 eV）切换到快堆（2 MeV）时会如何变化？",
                "升高百倍", "暴跌百万倍以上", "在全能段范围内基本保持恒定", "俘获截面数值变成负值",
                "Xe-135 的巨型共振峰位于 0.084 eV，因此在钠冷/铅冷快堆中几乎不存在严重的“碘坑”氙中毒问题！");
        q(36, "Why is high-purity Graphite (¹²C) a superb neutron moderator despite heavier mass than hydrogen?",
                "Tiny 0.0035 b neutron capture", "Absorbs every thermal neutron", "Melts smoothly around 50 °C", "Emits intense prompt beta rays",
                "Pure C-12 scatters neutrons elastically (~4.74 b) while barely capturing any (0.0035 b), preserving neutron economy!",
                "高纯石墨（¹²C）质量比氢大得多，为何依然是极佳的反应堆慢化剂？",
                "吸收截面极小 (0.0035 b)", "能够把全部热中子吸收干净", "在 50 °C 左右就会熔化流动", "会自发释放大量瞬发 β 射线",
                "高纯碳-12 弹性散射截面约 4.74 靶而吸收截面仅 0.0035 靶，慢化比极高，广泛用于高温气冷堆与研究堆。");
        q(37, "Why is Actinium-225 (²²⁵Ac) prized for Targeted Alpha Therapy (TAT) against micrometastases?",
                "Emits penetrating 10 MeV gammas", "Decays over one billion years", "Four short-range α emissions", "Targets tumors without a ligand",
                "The full chain can yield four alpha emissions. Half-life describes a population, not the decay time of an individual nucleus.",
                "为什么锕-225（²²⁵Ac）被誉为靶向 α 抗癌治疗（TAT）的明星核素？",
                "可释放穿透力极强的 10 MeV γ", "物理半衰期长达十亿年以上", "衰变链释 4 颗短程 α", "无需靶向配体即可自动寻癌",
                "完整衰变链可产生四次 α 发射。半衰期描述核素群体的衰减，不能预言单个核的衰变时刻。");
        q(38, "How is cosmogenic Beryllium-10 (¹⁰Be, T½ = 1.39 Myr) formed on Earth?",
                "Sub-bituminous coal combustion", "Deep mantle volcanic eruptions", "High-voltage lightning discharges", "Cosmic spallation of air O & N",
                "Galactic cosmic rays shatter atmospheric oxygen and nitrogen into Be-10, archived in polar ice cores and sediments!",
                "用于测定百万年极地冰芯与古太阳活动的宇宙成因核素铍-10（¹⁰Be）是如何产生的？",
                "工业煤炭火力发电燃烧生成", "深部地幔火山岩浆喷发生成", "强雷电高压劈击地表土壤生成", "宇宙线散裂大气氧氮",
                "银河系宇宙线与高层大气氧/氮核发生散裂生成 ¹⁰Be，随降水沉降于极地冰盖与深海沉积物中。");
        q(39, "Why does the IAEA monitor atmospheric Krypton-85 (⁸⁵Kr, T½ = 10.76 yr) for nuclear safeguards?",
                "Released naturally by pine forests", "Vented when chopping spent fuel", "Added into commercial table salt", "Emitted by offshore wind turbines",
                "Kr-85 is a chemically inert fission product trapped in fuel pins until chemical PUREX shearing releases it!",
                "国际原子能机构（IAEA）为何常通过监测大气中氪-85（⁸⁵Kr）开展核保障核查？",
                "森林树木光合作用天然大量释放", "乏燃料剪切后处理必会逸出", "它是工业精制食盐的常见添加剂", "大型风力发电机组运行大量产生",
                "⁸⁵Kr 是化学惰性裂变产物，平时封存在燃料棒内，一旦开展未申报的乏燃料剪切后处理就会释放进大气。");
        q(40, "During a Large-Break LOCA (rapid primary depressurization), what is the #1 immediate EOP response?",
                "Verify SCRAM + HPSI & Spray", "Withdraw rods to boost pressure", "Open outer containment vent valve", "Shut off emergency core injection",
                "Emergency Core Cooling (HPSI) replaces lost inventory to prevent fuel uncovery while spray condenses steam!",
                "发生大破口失水事故（LOCA，一回路急剧失压）时，主控室首要应急规程（EOP）是？",
                "确认停堆 + 安注与喷淋", "继续提出控制棒抬高一回路压力", "直接打开安全壳外排阀门泄压", "立即手动切断应急堆芯冷却泵",
                "必须确保反应堆紧急停堆，立即投入应急堆芯冷却系统（HPSI）保持堆芯淹没并用喷淋压低安全壳压力。");
        q(41, "In a Steam Generator Tube Rupture (SGTR), how do operators stop primary-to-secondary leakage?",
                "Raise primary coolant pressure", "Run the faulted turbine faster", "Isolate SG & cool intact loop", "Drain both coolant loops empty",
                "Isolating the ruptured SG prevents radioactive release while cooling the intact loop equalizes primary/secondary pressure.",
                "发生蒸汽发生器传热管破裂（SGTR）时，操纵员如何阻断一回路向二回路的放射性泄漏？",
                "大幅提高一回路压力压住破口", "加速运转破损环路的汽轮机组", "隔离破损 SG 并冷完好环路", "彻底排干一二回路全部冷却水",
                "隔离破损蒸汽发生器切断外泄路径，同时通过完好环路降温降压使一二回路压力平衡以止漏。");
        q(42, "When a synchrotron drifts onto half-integer betatron resonance Q = 4.50, what protects the superconducting ring?",
                "Slowly turning off cryo cooling", "BLM fires kicker to Beam Dump", "Opening the main vacuum gate", "Doubling ring injection current",
                "Beam Loss Monitors fire the extraction kicker in microseconds, dumping the GeV beam safely into the shield block!",
                "当同步储存环漂移至半整数工作点共振（Q = 4.50）导致失束时，什么机制保护超导磁铁免于失超？",
                "缓慢关闭整套液氦低温系统", "BLM 触发快踢卸束至垃圾桶", "紧急打开束流管道真空闸板门", "将注入束流强度翻倍稳住轨道",
                "BLM 监测到束损激增后在微秒内触发快踢磁铁，将高能束流安全偏转导入重铅束流垃圾桶吸收。");
        q(43, "If an HPGe detector's Dewar loses high vacuum and warms toward 110 K, what MUST you do immediately?",
                "Raise HV to +6000 V", "Pour tap water onto the cryostat", "Continue taking long gamma runs", "Ramp HV bias down to 0 V",
                "Germanium's tiny 0.67 eV bandgap causes exponential thermal leakage under HV, destroying the cold FET!",
                "当高纯锗（HPGe）杜瓦高真空失效、晶体升温逼近 110 K 时，必须立即执行什么保护动作？",
                "把高压偏压翻倍升至 +6000 V", "往杜瓦外壳泼自来水快速降温", "忽略告警继续长时间采集能谱", "立即将高压偏压降归 0 V",
                "锗禁带仅 0.67 eV，升温后漏电流呈指数飙升，不断开高压会瞬间击毁低温端高灵敏场效应前放！");
        q(44, "For a subcritical ADS core at k_eff = 0.97, what is the source neutron multiplication factor M = 1/(1 - k_eff)?",
                "M ≈ 33.3", "M = 0.97", "M = ∞ (prompt supercritical)", "M = 1.0 (no multiplication)",
                "At k_eff = 0.97, each spallation neutron triggers ~33.3 fission neutrons, yet cutting the beam drops power to 0!",
                "对于 k_eff = 0.97 的次临界 ADS 堆芯，源中子放大倍数 M = 1/(1 - k_eff) 约为多少？",
                "M ≈ 33.3", "M = 0.97", "M = ∞（瞬发超临界）", "M = 1.0（无增殖放大）",
                "k=0.97 时每颗散裂中子被放大约 33.3 倍维持大功率嬗变，而一旦切断质子束功率便瞬间归零。");
        q(45, "Why does a Lead-Borated Exosuit combine heavy Lead with Hydrogen/Boron-10 layers?",
                "Makes the armor lighter than wood", "Causes green glow inside dark caves", "Pb stops γ; H + ¹⁰B stop neutrons", "Charges electric battery packs",
                "Lead alone is poor against fast neutrons; pairing hydrogenous moderator + ¹⁰B (3840 b) with Lead shields BOTH γ and n!",
                "铅硼复合防辐射外骨骼为何要把高原子序数铅层与含氢/硼-10 复合层结合起来？",
                "让外骨骼重量变得比木甲还轻", "让防护装甲在黑暗矿洞发绿光", "铅挡 γ，氢慢化 + ¹⁰B 吸中子", "用来给背包里的电池组充能",
                "纯铅对快中子屏蔽效率有限，而含氢慢化+¹⁰B（3840 靶）俘获与铅层配合即可同步实现 γ 与中子复合防护！");

        // 3 New Core Nuclides (52 -> 55!)
        pair("guide.nucleolab.nuclide.ac225", "Actinium-225 · 9.92 d · 4-α TAT Oncology", "锕-225 · 9.92 天 · 四重 α 靶向肿瘤治疗");
        pair("guide.nucleolab.nuclide.gd155", "Gadolinium-155 · Stable · 60,900 b Poison", "钆-155 · 稳定 · 60,900 靶可燃毒物");
        pair("guide.nucleolab.nuclide.be10", "Beryllium-10 · 1.39 Myr · Cosmogenic Clock", "铍-10 · 139 万年 · 宇宙成因冰芯时钟");
        pair("guide.nucleolab.stage13", "S13", "十三期");

        // Stage 13 Experiments (exp_81..exp_84) + 4 Encyclopedia Articles
        exp("exp_81_pet_ct_and_spect_imaging", "pet_spect_imaging",
                "TOF PET/CT vs SPECT", "飞行时间 PET/CT 与 SPECT",
                "Acquire both a 220 ps LYSO TOF PET/CT scan (with CT μ-map) and a collimated SPECT scan.",
                "在同一核医学系统中完成 220 ps LYSO 飞行时间 PET/CT（含 CT 衰减校正）与铅准直 SPECT 成像对比。",
                "Visit /nucleolab nuclear_medicine_center. Verify F-18 and Tc-99m in the well chamber. Use the F-18 sample at PET/CT and Tc-99m at SPECT.",
                "前往 /nucleolab nuclear_medicine_center。先在井型活度计核验样品，分别用氟-18 做 PET/CT、锝-99m 做 SPECT。",
                "In the model, compare the sensitivity of PET coincidence detection with SPECT mechanical collimation. The ratio depends on instrument settings.",
                "在本模型中比较 PET 的符合探测和 SPECT 的机械准直。灵敏度之比随仪器设置而变化。",
                "Clinical PET/CT & SPECT Imaging", "临床 PET/CT 与 SPECT 核医学成像",
                "A positron emitted by F-18 can annihilate with an electron, producing two nearly opposite 511 keV photons. Coincidence detection locates the line of response. A 220 ps timing resolution corresponds to about 3.3 cm along that line. CT estimates tissue attenuation.",
                "氟-18 发射的正电子与电子湮灭，可产生一对方向近乎相反的 511 keV 光子。PET 通过符合探测确定响应线。220 ps 的时间分辨对应沿线约 3.3 cm 的定位尺度。CT 用于估算组织衰减。",
                "Try turning off CT attenuation correction or widening the coincidence window to 25 ns to witness cold artifacts and random-coincidence noise!",
                "试着关闭 CT 衰减校正或把符合窗拉宽到 25 ns，亲眼对比深部冷伪影与偶然符合噪点！");
        exp("exp_82_neutron_cross_sections_doppler", "doppler_cross_section",
                "σ(E) & Doppler Feedback", "中子截面与多普勒反馈",
                "Prove U-238 6.67 eV Doppler negative reactivity feedback at 1200 K and measure Xe-135's giant thermal peak.",
                "在 1200 K 实证 U-238 的 6.67 eV 共振多普勒负反馈，并测得 Xe-135 的两百六十五万靶热中子毒物峰。",
                "Open the Neutron Cross-Section Lab: heat U-238 from 300 K to 1200 K and scan to see the amber curve broaden; then switch to Xe-135 at 0.025 eV and compare with 2 MeV.",
                "打开中子截面实验台：将 U-238 从 300 K 升温至 1200 K 扫描对比青/琥珀曲线展宽；再切换 Xe-135 对比 0.025 eV 热谱与 2 MeV 快谱。",
                "Thermal Doppler broadening of U-238 gives light-water reactors an automatic, zero-delay physics brake.",
                "U-238 高温多普勒展宽无需任何电子仪表即可为核反应堆提供瞬时物理刹车（α_D < 0）。",
                "Breit-Wigner Resonances & Doppler Broadening", "布赖特-维格纳共振与多普勒展宽",
                "Microscopic neutron cross-sections σ(E) vary across 10 orders of magnitude: 1/v absorption at thermal energies, sharp Breit-Wigner compound-nucleus resonances in the epithermal region (notably U-238 at 6.674 eV), and smooth fast plateaus. Heating UO₂ fuel widens target thermal velocities, broadening the resonance peak and increasing neutron capture in U-238.",
                "微观中子截面 σ(E) 跨越十个数量级：热区遵循 1/v 律，超热区出现尖锐的复合核布赖特-维格纳共振峰（如 U-238 的 6.674 eV 强俘获峰），快区趋于平滑。燃料升温使铀核热运动加剧、共振峰多普勒展宽，俘获中子增多从而瞬间压低反应性。",
                "Also inspect C-12 (0.0035 b) and Gd-155/Gd-157 to see why Graphite moderates cleanly while Gadolinium acts as a burnable poison.",
                "顺便扫描 C-12（0.0035 靶）与 Gd-155/Gd-157，直观理解石墨慢化剂与可燃毒物的本质差异。");
        exp("exp_83_control_room_emergency_drills", "emergency_eop_drills",
                "Control Room EOP Drills", "主控室应急规程演练",
                "Pass at least 4 of the 6 Control Room Emergency Drills to earn your Senior Reactor Operator (SRO) License Badge.",
                "在主控室应急规程模拟器中通过至少 4/6 项高危核安全演练，赢取高级操纵员（SRO）执业徽章。",
                "Open the Control Room Emergency Drill Console, diagnose each alarm (LOCA, SBO, Xenon Pit, SGTR, Synchrotron Q=4.5, HPGe Vacuum), and execute the physically safe mitigation!",
                "打开主控室应急演练模拟器，逐一判读报警参数（大破口失水、全厂断电、碘坑、传热管破裂、储存环共振、杜瓦失冷），执行正确的物理应急规程！",
                "True nuclear safety unites inherent physics (Doppler/PAR/PRHR/subcriticality) with disciplined operator procedures.",
                "真正的核安全将固有物理特性（多普勒/PAR/PRHR/次临界）与严谨规范的操纵员应急规程融为一体。",
                "Emergency Operating Procedures (EOP)", "核电主控室应急规程与纵深防御",
                "Real nuclear power plant and accelerator operators train hundreds of hours on full-scope simulators mastering symptom-based Emergency Operating Procedures: verify reactivity control, restore core cooling, protect containment integrity, and never bypass safety interlocks to override a Xenon-135 pit or warm an energized HPGe crystal.",
                "真实核电站与大科学装置操纵员需在全范围模拟机上接受数百小时基于状态症状的应急规程训练：确认反应性控制、维持堆芯冷却、守住安全壳屏障，绝不违章切除安全联锁硬扛氙坑或在杜瓦失冷时带高压运行高纯锗。",
                "Pass all 6 unique emergency scenarios to unlock the Zero-Error EOP Chief Commander Challenge Achievement!",
                "一次性通关全部 6 项独立应急场景即可解锁《零失误核安全总指挥官》挑战成就！");
        exp("exp_84_clinical_medicine_and_sro_mastery", "grand_laureate_11",
                "Clinical & SRO Mastery", "核医学与核安全大满贯",
                "Complete TOF PET/CT vs SPECT, Neutron Doppler Broadening, and Senior Reactor Operator EOP licensing.",
                "同步完成临床 PET/CT 与 SPECT 成像、中子截面多普勒反馈与高级操纵员 (SRO) 应急执业考核。",
                "Finish Experiments 81, 82, and 83 across /nucleolab nuclear_medicine_center and discover Ac-225, Gd-155, and Be-10.",
                "在 /nucleolab nuclear_medicine_center 完成实验 81、82、83 并解锁 Ac-225、Gd-155 与 Be-10 三种新核素。",
                "Congratulations — you have mastered all 13 stages (84 experiments) and 55 core nuclides of NucleoLab 11.0.0!",
                "恭喜通关《核理视界 11.0.0》全部十三期 84 项引导实验与 55 种核心核素！",
                "Atoms for Peace, Medicine & Discovery", "原子能和平利用：医学、能源与基础前沿",
                "From Henri Becquerel's photographic plates to 220 ps PET/CT cancer scanners, passive Gen-III+/Gen-IV reactors, superconducting fusion, subcritical ADS waste burners, and space nuclear propulsion, nuclear science touches every scale of human endeavor when grounded in honest physics and ALARA safety.",
                "从贝克勒尔的感光底片到 220 ps PET/CT 癌症显像、非能动三/四代安全核电、全超导聚变、次临界 ADS 核废料焚烧与深空核热推进，建立在严谨物理与 ALARA 安全文化之上的核科学技术正服务于人类探索的每一个尺度。",
                "Open the L-key Achievements Hall to inspect all 45 achievements and try all 45 Quiz questions!",
                "按下 L 键打开《核理成就殿堂》检阅全部 45 项成就，并挑战升级后的 45 题核物理考场！");

        // Commands
        pair("command.nucleolab.nuclear_medicine_center",
                "Walkable 27×18×9 Nuclear Medicine, Cross-Section & SRO Training Center built! Explore the 1:1 7×5×9 PET/CT Suite & SPECT Bay (left), Neutron Cross-Section & Doppler Lab (center), and Control Room EOP Drill Simulator (right) at %s, %s, %s.",
                "27×18×9 临床核医学、中子截面与高级操纵员培训中心已建成！左翼 1:1（7×5×9）PET/CT 成像机房与 SPECT 对比台、中区中子截面与多普勒展宽实验室、右翼主控室应急规程模拟机与全息奖杯厅，中心位于 %s，%s，%s！");
        pair("command.nucleolab.demo_pet_ct_1to1",
                "Walkable 1:1 7×5×9 Clinical TOF PET/CT Imaging Suite built at %s, %s, %s (with 511 keV LYSO ring, helical CT arch & motorized couch)!",
                "可步入式 1:1（7×5×9）临床飞行时间 PET/CT 断层成像机房已建于 %s，%s，%s（含 511 keV LYSO 探测环、螺旋 CT 机架与定位床）！");
        pair("ui.nucleolab.quiz_prize", "Prize", "勋章奖品");
    }

    private void ach(String id, String enTitle, String enDesc, String zhTitle, String zhDesc) {
        pair("ach.nucleolab." + id + ".title", enTitle, zhTitle);
        pair("ach.nucleolab." + id + ".desc", enDesc, zhDesc);
    }

    private void drill(int id, String enTitle, String enTel, String ea0, String ea1, String ea2, String ea3, String enDeb,
                       String zhTitle, String zhTel, String za0, String za1, String za2, String za3, String zhDeb) {
        String p = "drill.nucleolab.s" + id + ".";
        pair(p + "title", enTitle, zhTitle);
        pair(p + "telemetry", enTel, zhTel);
        pair(p + "a0", ea0, za0);
        pair(p + "a1", ea1, za1);
        pair(p + "a2", ea2, za2);
        pair(p + "a3", ea3, za3);
        pair(p + "debrief", enDeb, zhDeb);
    }

    private void q(int id, String enP, String ec0, String ec1, String ec2, String ec3, String enE,
                   String zhP, String zc0, String zc1, String zc2, String zc3, String zhE) {
        String prefix = String.format(java.util.Locale.ROOT, "quiz.nucleolab.q%02d.", id);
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
