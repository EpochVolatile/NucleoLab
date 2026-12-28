package com.nucleolab.data;

import java.util.function.BiConsumer;

/** Complete bilingual (en_us / zh_cn) chart headers, plot captions, and inline labels across all 50+ UI Screens (10.1.0). */
final class ScreenUiTranslations {
    private final boolean chinese;
    private final BiConsumer<String, String> add;

    ScreenUiTranslations(boolean chinese, BiConsumer<String, String> add) {
        this.chinese = chinese;
        this.add = add;
    }

    private void pair(String key, String en, String zh) {
        add.accept(key, chinese ? zh : en);
    }

    void addAll() {
        pair("ui.nucleolab.tdcr_formula", "3-PMT TDCR = T / D", "三管液闪符合比 TDCR = T / D");
        pair("ui.nucleolab.ads_title", "CiADS / MYRRHA Subcritical", "CiADS / MYRRHA 次临界嬗变");
        pair("ui.nucleolab.ads_hlw_compress", "300,000 yr → ~300 yr HLW!", "高放核废料毒害：30 万年 → ~300 年！");
        pair("ui.nucleolab.aerospace_see", "Deep-Space Heavy-Ion SEE", "深空重离子单粒子效应 (SEE)");
        pair("ui.nucleolab.industrial_ndt", "Dual-Beam Industrial NDT", "X/γ 与热中子双束无损检测 (NDT)");
        pair("ui.nucleolab.arm_live_field", "Live 3D Radiation Field", "实时三维辐射场监测");
        pair("ui.nucleolab.nis_10_decade", "Ex-Core NIS (10-Decade Log)", "堆外核测系统 NIS（10 个量级对数）");
        pair("ui.nucleolab.nis_scale", "Src 10⁰   Int 10⁵   Pwr 10¹⁰", "源量程 10⁰  中间 10⁵  功率 10¹⁰");
        pair("ui.nucleolab.insert_mwpc_gem", "Insert MWPC or Triple-GEM", "请放入多丝正比室或三层 GEM");
        pair("ui.nucleolab.beam_heatmap_8x8", "8×8 2D Beam Profile Heatmap", "8×8 二维束流剖面强度热图");
        pair("ui.nucleolab.clinical_well_title", "4πγ Clinical Dose Calibrator", "4πγ 医院临床井型活度计");
        pair("ui.nucleolab.hpge_eu152_tcs", "Eu-152 ε(E) & 2505 keV TCS", "Eu-152 效率曲线与 2505 keV 级联符合");
        pair("ui.nucleolab.containment_sbo", "Double Containment SBO Drill", "双层安全壳全厂断电 (SBO) 演练");
        pair("ui.nucleolab.containment_par_note", "PAR burns H₂ w/ ZERO AC Power", "PAR 零交流电催化消除安全壳氢气");
        pair("ui.nucleolab.rps_unlinked", "RPS: Unlinked", "RPS 安全表决：未连接");
        pair("ui.nucleolab.crdm_unlinked", "Auto-CRDM: Unlinked", "自动棒控 PID：未连接");
        pair("ui.nucleolab.lhaaso_array", "LHAASO 4410 m PeV Array", "拉索 LHAASO 海拔 4410 米 PeV 阵列");
        pair("ui.nucleolab.radioactive_clocks", "Radioactive Clocks", "放射性同位素绝对测年时钟");
        pair("ui.nucleolab.cosmic_origin", "Cosmic Origin of Elements", "核天体物理与宇宙元素起源");
        pair("ui.nucleolab.juno_osc", "JUNO Reactor ν̄_e Oscillation", "江门 JUNO 反应堆反中微子振荡");
        pair("ui.nucleolab.pandax_tpc", "CJPL PandaX Dual-Phase Xe-136", "锦屏深地 PandaX 双相液氙暗物质 TPC");
        pair("ui.nucleolab.insert_tld_osl", "Insert Worn TLD or OSL Badge", "请放入已佩戴的 TLD 或 OSL 剂量牌");
        pair("ui.nucleolab.anneal_window_warn", "Anneal 300–400°C=Zero · >420°C=Ruined!", "退火 300–400°C 清零 · >420°C 永久毁坏！");
        pair("ui.nucleolab.uf6_cascade", "UF₆ Centrifuge Cascade", "UF₆ 气体离心浓缩级联");
        pair("ui.nucleolab.purex_column", "PUREX 30% TBP Pulse Column", "PUREX 30% TBP 脉冲萃取柱");
        pair("ui.nucleolab.purex_mox_note", "Recovers U/Pu → MOX Fuel", "闭环回收 >99.5% 铀钚 → 再生 MOX 燃料");
        pair("ui.nucleolab.repo_dose_limit", "Limit: < 0.01 mSv/a", "十万年安全限值：< 0.01 mSv/a");
        pair("ui.nucleolab.repo_granite", "500 m Deep Granite Vault", "500 米深地花岗岩高放处置库");
        pair("ui.nucleolab.repo_barriers", "Glass + Cu + Bentonite + Rock", "玻璃固化 + 铜罐 + 膨润土 + 围岩");
        pair("ui.nucleolab.hotcell_qc", "Hot Cell Tele-Manipulator QC", "负压铅玻璃热室机械手核药质控");
        pair("ui.nucleolab.hpge_vs_nai_legend", "Violet=HPGe (0.8keV) · Amber=NaI (22keV)", "紫线=HPGe (0.8keV) · 琥珀=NaI (22keV)");
        pair("ui.nucleolab.hpge_77k_baseline", "77.4 K Ultra-Low-Noise Baseline", "77.4 K 液氮深冷超低噪声基线");
        pair("ui.nucleolab.kilopower_t4", "Vacuum Heat Rejection: εσAT⁴", "真空热辐射散热：P = εσAT⁴");
        pair("ui.nucleolab.pie_dpa_title", "Neutron Displacement (dpa)", "快中子晶格离位损伤 (dpa)");
        pair("ui.nucleolab.insert_wafer_tube", "Insert Wafer or Vacuum Tube", "请放入半导体晶圆或待检真空腔");
        pair("ui.nucleolab.cv_curve_title", "C-V Curve: 1/C² vs Reverse Bias V", "C-V 曲线：1/C² 与反向偏压 V 关系");
        pair("ui.nucleolab.four_point_probe", "4-Point Collinear Wafer Probe", "四探针共线晶圆电阻率分选仪");
        pair("ui.nucleolab.he_leak_log", "Helium Mass-Spec Leak Log10", "氦质谱真空检漏（对数漏率）");
        pair("ui.nucleolab.he_leak_scale", "10⁻¹⁰ (UHV OK)      10⁻⁴ (FAIL)", "10⁻¹⁰（超高真空合格）   10⁻⁴（漏气）");
        pair("ui.nucleolab.insert_modern_spec", "Insert CZT, LaBr₃ or SDD", "请放入常温 CZT、LaBr₃ 或 SDD 探头");
        pair("ui.nucleolab.czt_range", "CZT 0–1600 keV (No LN₂!)", "常温 CZT 0–1600 keV（免液氮制冷！）");
        pair("ui.nucleolab.labr3_self_bg", "La-138 Self-BG: 789 / 1436 keV", "La-138 固有自本底：789 / 1436 keV");
        pair("ui.nucleolab.labr3_range", "LaBr₃(Ce) 0–1600 keV", "LaBr₃(Ce) 快闪烁谱 0–1600 keV");
        pair("ui.nucleolab.sdd_xrf_range", "SDD XRF 0–12.8 keV", "SDD 硅漂移 X 荧光谱 0–12.8 keV");
        pair("ui.nucleolab.clyc_psd_title", "CLYC PSD (γ=0.18 · n=0.64)", "CLYC 脉冲形状甄别 (γ=0.18 · n=0.64)");
        pair("ui.nucleolab.clyc_psd_legend", "Amber=Gamma(50ns) · Green=Neutron(1000ns)", "琥珀=γ 快脉冲(50ns) · 绿=中子慢脉冲(1000ns)");
        pair("ui.nucleolab.thermal_column_ev", "Thermal Column: 0.025 eV", "标准热中子石墨柱：0.025 eV");
        pair("ui.nucleolab.iso8529_shadow", "ISO 8529 Direct − Shadow Cone", "ISO 8529 直照减影锥散射相减法");
        pair("ui.nucleolab.graphite_rcd", "Graphite Pile Cadmium Ratio", "石墨慢化堆金箔镉比 R_Cd 标定");
        pair("ui.nucleolab.nim_tau_title", "Shaping τ: Noise vs Pile-Up", "成形时间常数 τ：电子学噪声 vs 堆积");
        pair("ui.nucleolab.iaea_safeguards", "IAEA Safeguards Signature", "IAEA 核保障与涉核取证特征指纹");
        pair("ui.nucleolab.nerva_isp_formula", "NERVA Isp ∝ √(T / M)", "NERVA 核热推进比冲 Isp ∝ √(T / M)");
        pair("ui.nucleolab.chem_rocket_ref", "Chem LOX/LH₂: 450 s (240 d)", "化学液氧液氢参考：450 s（奔火 240 天）");
        pair("ui.nucleolab.pmt_dynode_title", "10-Stage Dynode Avalanche Cascade", "十级真空倍增极二次电子雪崩倍增");
        pair("ui.nucleolab.sipm_tradeoff", "SiPM SPAD Trade-Off (PDE / DCR / XT)", "SiPM 微元阵列权衡 (探测率 / 暗计数 / 串扰)");
        pair("ui.nucleolab.bnct_cell_kill", "BNCT ¹⁰B(n,α)⁷Li (<9 µm Cell Kill)", "硼中子俘获治疗 ¹⁰B(n,α)⁷Li（<9 µm 细胞杀伤）");
        pair("ui.nucleolab.lwfa_laser", "200 TW Laser", "200 TW 超强飞秒激光");
        pair("ui.nucleolab.lwfa_tajima", "Tajima-Dawson Plasma Wakefield", "田岛-道森等离子体尾波场加速");
        pair("ui.nucleolab.iso_cyclotron_title", "Isochronous Cyclotron B(r)=γB₀", "等时性螺旋扇回旋加速器 B(r)=γB₀");
        pair("ui.nucleolab.fodo_ring_title", "Synchrotron FODO Storage Ring", "FODO 强聚焦同步储存环");
        pair("ui.nucleolab.lwfa_title", "LWFA Plasma Wakefield", "激光尾波场等离子体加速 (LWFA)");
        pair("ui.nucleolab.iv_curve_btn", "I-V Curve", "I-V 漏电曲线");
        pair("ui.nucleolab.log_iv_title", "Log I-V Leakage (0–390V)", "对数 I-V 反向漏电流扫描 (0–390 V)");
        pair("ui.nucleolab.csns_title", "CSNS Pulsed Spallation (Non-Fission!)", "CSNS 脉冲散裂中子源（非裂变！）");
        pair("ui.nucleolab.csns_keff_zero", "Subcritical Safety: k_eff = 0", "零裂变本质安全：k_eff = 0");
        pair("ui.nucleolab.ssrf_beamline", "SSRF / HEPS / XFEL Bragg Beamline", "SSRF / HEPS / XFEL 布拉格光束线");
        pair("ui.nucleolab.tandem_stripper", "Tandem H⁻ → Stripper → H⁺/Ion", "串列静电加速：H⁻ → 碳膜剥离 → 高价正离子");
        pair("ui.nucleolab.linac_srf_stages", "RFQ → DTL (βλ/2) → 2 K Nb SRF", "RFQ → 漂移管 DTL → 2 K 超导铌腔直线段");
        pair("ui.nucleolab.pfann_curve", "Pfann Log10 Impurity (Head->Tail)", "普范区熔偏析对数杂质分布（头端→尾端）");
        pair("ui.nucleolab.cz_vs_fz", "CZ (Quartz) vs FZ (Crucible-Free)", "直拉法 CZ（石英坩埚）vs 悬浮区熔 FZ（无坩埚）");
        pair("ui.nucleolab.cz_grade", "CZ: 15 Ω·cm (SBD)", "CZ 硅：15 Ω·cm（适用面垒）");
        pair("ui.nucleolab.fz_grade", "FZ: 12,000 Ω·cm (PIN/SDD)", "FZ 硅：12,000 Ω·cm（高阻 PIN/SDD）");
    }
}
