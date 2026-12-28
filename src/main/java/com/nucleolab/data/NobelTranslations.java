package com.nucleolab.data;

import java.util.function.BiConsumer;

/**
 * Complete Bilingual (en_us / zh_cn) Strings for NucleoLab 12.0.0 — Nobel Hall of Nuclear & Particle Physics:
 *  - 1:1 Liquid-H2 Bubble Chamber, 1:1 Super-K & SNO Cherenkov Tank, 1:1 19 m Pound–Rebka Mössbauer Gravity Tower
 *  - Survival 1:1 Monumental Blueprint & Scale Inspector Tool
 *  - 3 New Core Nuclides (Co-57, Bi-209, Ar-39) -> 58 Total
 *  - 10 New Visible Vanilla Achievements -> 55 Total
 *  - 5 New Physics Quiz Questions (Q46..Q50) -> 50 Total
 *  - Stage 14 Experiments (exp_85..exp_88) -> 88 Total + 4 Encyclopedia Articles
 */
final class NobelTranslations {
    private final boolean chinese;
    private final BiConsumer<String, String> add;

    NobelTranslations(boolean chinese, BiConsumer<String, String> add) {
        this.chinese = chinese;
        this.add = add;
    }

    private void pair(String key, String en, String zh) {
        add.accept(key, chinese ? zh : en);
    }

    void addAll() {
        // Items & Blocks
        pair("item.nucleolab.blueprint_scale_inspector", "1:1 Monumental Scale Inspector", "1:1 巨型多方块建筑比例巡检仪");
        pair("item.nucleolab.heavy_water_d2o_drum", "Ultra-Pure Heavy Water (D₂O) Drum", "超高纯重水 (D₂O) 探测介质储罐");
        pair("item.nucleolab.co57_mossbauer_foil", "⁵⁷Co/Rh Mössbauer Gamma Source Foil", "⁵⁷Co/Rh 穆斯堡尔无反冲 γ 源箔");
        pair("block.nucleolab.bubble_chamber_window", "1:1 Superconducting Bubble Chamber Window", "1:1 超导液氢气泡室耐压观察窗");
        pair("block.nucleolab.mossbauer_tower_column", "1:1 Pound–Rebka Gravity Tower Shaft", "1:1 庞德-雷布卡引力红移垂直塔井");
        pair("block.nucleolab.bubble_chamber_console", "Liquid-Hydrogen Bubble Chamber Console", "过热液氢气泡室与弱中性流实验台");
        pair("block.nucleolab.solar_neutrino_observatory", "Super-K & SNO Cherenkov Neutrino Observatory", "超级神冈与 SNO 重水中微子天文台");
        pair("block.nucleolab.mossbauer_gravity_tower", "Mössbauer & Pound–Rebka Gravity Tower", "穆斯堡尔共振与引力红移测量塔主控台");

        // Scale Inspector Tool
        pair("nobel12.nucleolab.inspector.tip", "Right-click a large console to check the in-game build and bonus.", "右键大型装置控制台，检查游戏蓝图完成度与加成。");
        pair("nobel12.nucleolab.inspector.not_monumental", "Point at the main console to check the build.", "请对准大型装置主控台检查结构。");
        pair("nobel12.nucleolab.inspector.full_ok", "Full game model [%s · %s×%s×%s blocks]: %s blocks · %s/%s subsystems · ×%s bonus!", "游戏蓝图已完成 [%s · %s×%s×%s 格]：已识别 %s 块结构 · %s/%s 子系统 · ×%s 精度加成！");
        pair("nobel12.nucleolab.inspector.partial", "Compact/Partial [%s · target %s×%s×%s blocks]: %s blocks · %s/%s subsystems · ×%s bonus.", "紧凑/未完工 [%s · 目标 %s×%s×%s 格]：已识别 %s 块结构 · %s/%s 子系统 · ×%s 加成。");

        // Bubble Chamber UI
        pair("nobel12.nucleolab.bubble.btn_event", "Cycle Event", "切换物理事例");
        pair("nobel12.nucleolab.bubble.btn_piston", "Piston Drop", "活塞降压过热");
        pair("nobel12.nucleolab.bubble.btn_bfield", "B: 2.5 / 0 T", "磁场 2.5/0 T");
        pair("nobel12.nucleolab.bubble.btn_temp", "27 / 35 K", "液氢 27/35 K");
        pair("nobel12.nucleolab.bubble.btn_expand", "Expand & Photograph", "降压膨胀并拍摄径迹");
        pair("nobel12.nucleolab.bubble.ev_pair_ee", "γ → e⁺ + e⁻ Pair Spirals", "γ → e⁺ + e⁻ 正负电子对螺旋");
        pair("nobel12.nucleolab.bubble.ev_lambda_vee", "Λ⁰ → p + π⁻ Neutral Vee", "Λ⁰ → p + π⁻ 中性 V 型衰变");
        pair("nobel12.nucleolab.bubble.ev_gargamelle_nc", "Gargamelle ν_μ + e⁻ (Z⁰ NC)", "加尔加梅勒弱中性流 (Z⁰ 交换)");
        pair("nobel12.nucleolab.bubble.stats", "LH₂ %s K · B = %s T", "液氢 %s K · 超导磁场 %s T");
        pair("nobel12.nucleolab.bubble.radius", "R = %s m · %s bub/cm", "回旋半径 %s m · %s 泡/cm");
        pair("nobel12.nucleolab.bubble.photo_title", "Dark-Field Bubble Photo", "暗场超热气泡径迹实拍");
        pair("nobel12.nucleolab.bubble.hint", "Dropping piston pressure superheats 27 K LH₂; 2.5 T B-field curves e⁺/e⁻ opposite ways as Bethe-Bloch spirals them inward!", "活塞骤降压使 27 K 液氢进入过热亚稳态；2.5 T 磁场令正负电子反向弯转，电离失能绘出经典内旋螺线！");
        pair("nobel12.nucleolab.status.nobel12_bubble_pair_production_spirals_locked", "e⁺e⁻ Pair Production Spirals LOCKED!", "正负电子对反向螺旋径迹拍摄成功！");
        pair("nobel12.nucleolab.status.nobel12_bubble_lambda_neutral_vee_locked", "Neutral Λ⁰ → p + π⁻ Vee DECODED!", "中性超子 Λ⁰ → p + π⁻ V 型衰变解算成功！");
        pair("nobel12.nucleolab.status.nobel12_bubble_gargamelle_z0_nc_discovered", "1973 GARGAMELLE Weak Neutral Current!", "1973 加尔加梅勒弱中性流（Z⁰ 证据）锁定！");
        pair("nobel12.nucleolab.status.nobel12_bubble_load_liquid_hydrogen", "Load Liquid Hydrogen Tank in Slot 1!", "请在槽 1 装入低温液氢储箱！");
        pair("nobel12.nucleolab.status.nobel12_bubble_wrong_temp_hold_27k", "Hold LH₂ at 27 K (Not Boiling >31 K)!", "液氢温度偏离！请稳定控温至 27 K！");
        pair("nobel12.nucleolab.status.nobel12_bubble_drop_piston_pressure_superheat", "Enable Piston Pressure Drop to Superheat!", "请启动活塞骤降压进入过热气泡态！");
        pair("nobel12.nucleolab.status.nobel12_bubble_zero_b_field_no_charge_sign", "B = 0 T! Straight Tracks — No Charge Sign!", "磁场为 0 T！径迹笔直，无法区分正负电荷！");

        // Super-K & SNO UI
        pair("nobel12.nucleolab.sno.btn_mode", "Super-K / SNO", "切换神冈/SNO");
        pair("nobel12.nucleolab.sno.btn_chan", "Ring / CC-NC", "切换环型/CC-NC");
        pair("nobel12.nucleolab.sno.btn_zenith", "Zenith 180°", "天顶角 15/180°");
        pair("nobel12.nucleolab.sno.btn_depth", "Deep / Surf", "深地/地表对比");
        pair("nobel12.nucleolab.sno.btn_run", "Capture Cherenkov Ring", "捕获切伦科夫光环");
        pair("nobel12.nucleolab.sno.mode_super_k_h2o", "Super-Kamiokande · 50 kt H₂O", "超级神冈 · 5 万吨超纯水");
        pair("nobel12.nucleolab.sno.mode_sno_d2o", "SNO · 1 kt Heavy Water D₂O", "SNO 天文台 · 1000 吨重水");
        pair("nobel12.nucleolab.sno.ch_muon_ring", "Sharp μ-Like Cherenkov Ring", "锐利边界 μ 子切伦科夫环");
        pair("nobel12.nucleolab.sno.ch_electron_ring", "Fuzzy e-Like Shower Ring", "模糊簇射电子切伦科夫环");
        pair("nobel12.nucleolab.sno.ch_sno_cc", "SNO CC (ν_e Only ~34%)", "SNO 带电流 CC（仅见 ~34% ν_e）");
        pair("nobel12.nucleolab.sno.ch_sno_nc", "SNO NC (All Flavors 100%!)", "SNO 中性流 NC（全味 100%！）");
        pair("nobel12.nucleolab.sno.angle", "θ_C = %s° · Zenith %s°", "切伦科夫角 %s° · 天顶角 %s°");
        pair("nobel12.nucleolab.sno.flux", "P_surv %s%% · Solar %s%%", "存活率 %s%% · 太阳通量 %s%%");
        pair("nobel12.nucleolab.sno.ring_title", "12×12 PMT Cherenkov Ring", "12×12 光电倍增管切伦科夫环");
        pair("nobel12.nucleolab.sno.hint", "Super-K sees upward ν_μ vanish across Earth (180°); SNO D₂O proves CC=34% while flavor-blind NC=100% — solving Solar Neutrinos!", "超级神冈测出穿地 180° 大气 ν_μ 振荡消失；SNO 重水证明 CC 仅 34% 而中性流 NC 达 100%，彻底破解太阳中微子失踪之谜！");
        pair("nobel12.nucleolab.status.nobel12_superk_atmospheric_numu_oscillation_locked", "Super-K Upward ν_μ Oscillation LOCKED!", "超级神冈穿地大气 ν_μ 振荡消失实证成功！");
        pair("nobel12.nucleolab.status.nobel12_superk_fuzzy_electron_ring_classified", "Fuzzy e-Like Shower Ring Classified!", "模糊边界电子簇射切伦科夫环鉴别完成！");
        pair("nobel12.nucleolab.status.nobel12_sno_neutral_current_100pct_solar_solved", "SNO NC = 100% SOLAR FLUX! Problem Solved!", "SNO 中性流测出 100% 太阳通量！世纪谜题告破！");
        pair("nobel12.nucleolab.status.nobel12_sno_charged_current_34pct_ve_deficit", "SNO CC = 34% ν_e Deficit — Try NC Mode!", "SNO 带电流仅测得 34% ν_e — 切 NC 验证总通量！");
        pair("nobel12.nucleolab.status.nobel12_neutrino_surface_muon_flood_go_deep", "SURFACE MUON FLOOD! Enable Deep Shield!", "地表宇宙线 μ 子泛滥！请切至深地岩层模式！");
        pair("nobel12.nucleolab.status.nobel12_neutrino_fill_ultrapure_water", "Load Water Bucket or D₂O Drum in Slot 1!", "请在槽 1 装入水桶或超高纯重水储罐！");
        pair("nobel12.nucleolab.status.nobel12_superk_point_upward_180deg_through_earth", "Set Zenith 180° (Upward Through Earth)!", "请将天顶角设为 180° 观测穿透地球的中微子！");
        pair("nobel12.nucleolab.status.nobel12_sno_load_heavy_water_d2o", "Load Heavy Water (D₂O) Drum for SNO!", "SNO 重水模式请在槽 1/2 装入重水 (D₂O) 储罐！");

        // Mössbauer & Pound–Rebka Gravity Tower UI
        pair("nobel12.nucleolab.moss.btn_lattice", "Solid / Gas", "晶格/自由气体");
        pair("nobel12.nucleolab.moss.btn_height", "H: 19 / 2 m", "塔高 19/2 米");
        pair("nobel12.nucleolab.moss.btn_piezo", "v: 0.62/0 µm/s", "压电 0.62/0");
        pair("nobel12.nucleolab.moss.btn_zeeman", "GR / Zeeman", "红移/塞曼六线");
        pair("nobel12.nucleolab.moss.btn_measure", "Measure Δf/f = gH/c²", "测量引力红移与共振吸收");
        pair("nobel12.nucleolab.moss.header", "⁵⁷Fe 14.4 keV · H=%sm · v=%sµm/s", "⁵⁷Fe 14.4 keV · 高%s米 · v=%sµm/s");
        pair("nobel12.nucleolab.moss.shift", "Δf/f=%s×10⁻¹⁵ · v_req=%s", "引力红移 %s×10⁻¹⁵ · 需 %sµm/s");
        pair("nobel12.nucleolab.moss.flm", "f_LM = %s · Dip %s%%", "无反冲因子 %s · 共振吸收 %s%%");
        pair("nobel12.nucleolab.moss.spec_gr", "Pound–Rebka Lorentzian Dip", "庞德-雷布卡引力洛伦兹吸收谷");
        pair("nobel12.nucleolab.moss.spec_zeeman", "α-Fe 6-Line Zeeman Sextet", "α-铁超精细磁场塞曼六线谱");
        pair("nobel12.nucleolab.moss.hint", "Free Fe-57 recoils by 1.96 meV (420,000× linewidth Γ!); solid crystal lattice locks recoil so 0.62 µm/s piezo proves Einstein's gH/c²!", "自由铁核反冲失能 1.96 meV（超自然线宽 42 万倍！），固晶无反冲穆斯堡尔效应让 0.62 µm/s 微动直接测出爱因斯坦引力红移！");
        pair("nobel12.nucleolab.status.nobel12_pound_rebka_gravitational_redshift_proven", "POUND–REBKA Δf/f = gH/c² PROVEN!", "庞德-雷布卡广义相对论引力红移实证成功！");
        pair("nobel12.nucleolab.status.nobel12_mossbauer_zeeman_sextet_and_gr_locked", "α-Fe Zeeman Sextet + Gravity Shift LOCKED!", "α-铁塞曼六线谱与引力红移同步锁定！");
        pair("nobel12.nucleolab.status.nobel12_mossbauer_load_co57_source", "Load ⁵⁷Co Mössbauer Foil in Slot 1!", "请在槽 1 装入 ⁵⁷Co 穆斯堡尔 γ 源箔！");
        pair("nobel12.nucleolab.status.nobel12_mossbauer_free_atom_recoil_destroys_resonance", "FREE GAS RECOIL (1.96 meV) — Zero Resonance!", "自由气体核反冲（1.96 meV）彻底摧毁共振！");
        pair("nobel12.nucleolab.status.nobel12_mossbauer_raise_tower_height_19m", "Raise Vertical Shaft to 19 m Tower!", "请将竖井高度调至 19 米实验塔！");
        pair("nobel12.nucleolab.status.nobel12_mossbauer_tune_piezo_velocity_to_gravity", "Tune Piezo Drive to 0.62 µm/s to Match gH/c²!", "请将压电驱动调至 0.62 µm/s 补偿引力红移！");

        // 10 New Visible Achievements (45 -> 55!)
        ach("bubble_pair_spirals", "Opposite Curvature e⁺e⁻ Spirals", "Photograph superheated Liquid-H₂ pair-production spirals in a 2.5 T Bubble Chamber!", "正负电子对反向螺线", "在 2.5 T 过热液氢气泡室中拍下经典正负电子对螺旋径迹！");
        ach("gargamelle_neutral_current", "1973 Gargamelle Weak Neutral Current", "Capture a neutral-current ν_μ + e⁻ scattering event proving Z⁰ exchange!", "1973 加尔加梅勒弱中性流", "在气泡室中捕获纯电弱中性流事例，验证 Z⁰ 玻色子存在！");
        ach("super_k_cherenkov_ring", "Super-Kamiokande 41.4° Ring", "Observe upward-going atmospheric ν_μ disappearance across Earth's diameter!", "超级神冈 41.4° 切伦科夫环", "观测穿透地球直径 180° 上行大气中微子的振荡消失！");
        ach("sno_solar_neutrino_solved", "SNO Heavy-Water Solar Breakthrough", "Measure 100% all-flavor solar flux via SNO D₂O Neutral Current!", "破解太阳中微子失踪之谜", "借 SNO 千吨重水中性流测得 100% 太阳中微子总通量！");
        ach("mossbauer_recoilless_fe57", "Recoilless Mössbauer Resonance", "Eliminate free-atom Fe-57 recoil inside a solid crystal lattice!", "穆斯堡尔无反冲核共振", "利用固体晶格整体承接动量实现 14.41 keV 无反冲 γ 共振！");
        ach("pound_rebka_gravity_shift", "Einstein's Δf/f = gH/c² in 19 Meters", "Measure General Relativity gravitational redshift down the Pound–Rebka Tower!", "19 米塔实测爱因斯坦引力红移", "在庞德-雷布卡实验塔内用 0.62 µm/s 微速测出引力红移！");
        ach("quasistable_bismuth_209", "2×10¹⁹-Year Bismuth-209", "Discover quasi-stable Bi-209, endpoint of the 4n+1 Neptunium chain!", "两千万亿亿年铋-209", "发现 4n+1 镎系终点、半衰期超宇宙年龄十亿倍的 Bi-209！");
        ach("deep_ocean_argon_39", "Deep-Ocean Argon-39 Tracer", "Discover cosmogenic Ar-39 (268 yr) used in oceanography & liquid-Ar dark matter labs!", "深海环流时钟氩-39", "发现用于深海测年与液氩暗物质本底标定的宇宙成因 Ar-39！");
        ach("architect_scale_inspector", "Certified 1:1 Scale Inspector", "Use the 1:1 Monumental Scale Inspector on a verified full-scale megastructure!", "1:1 实景建筑总验收师", "手持建筑比例巡检仪实地验收一座达标的 1:1 巨型核科学设施！");
        ach("nobel_laureate_88", "NucleoLab Nobel Laureate (88/88 & 58/58)", "Complete ALL 88 guided experiments across 14 stages AND discover all 58 core nuclides!", "核理视界诺贝尔终身桂冠 (88/88)", "通关十四期全部 88 项实验并集齐 58 种核心核素，登峰造极！");

        // 5 New Bilingual Physics Quiz Questions (Q46..Q50 -> 50 Total!)
        q(46, "Why do electron/positron tracks spiral inward inside a magnetized Liquid-H₂ Bubble Chamber?",
                "The chamber shrinks over time", "Continuous Bethe-Bloch ionization reduces momentum p so R = p/(0.3B) shrinks", "Gravity pulls them to the center", "Hydrogen freezes solid",
                "As electrons lose kinetic energy ionizing liquid hydrogen, their radius of curvature R ∝ p decreases into tight spirals!",
                "为什么磁场液氢气泡室中电子与正电子的径迹会不断向内收紧成螺线？",
                "气泡室本身在快速缩小", "连续电离失能令动量 p 持续减小，回旋半径 R=p/(0.3B) 随之收缩", "地心引力把粒子拉向圆心", "液氢瞬间结成了冰块",
                "高速电子穿行液氢不断电离丢能、动量持续下降，在恒定强磁场中曲率半径越来越小，形成优美的内旋螺线。");
        q(47, "What historic 1973 discovery did CERN's Gargamelle bubble chamber achieve?",
                "First nuclear fission", "Discovery of the proton", "First X-ray photo", "Weak Neutral Current (Z⁰ exchange without a charged lepton!)",
                "Seeing an isolated recoiling electron struck by an invisible ν_μ proved Electroweak Z⁰ Neutral Currents exist!",
                "1973 年欧洲核子研究中心加尔加梅勒（Gargamelle）气泡室做出了哪项诺奖级历史发现？",
                "首次实现重核裂变", "首次发现质子存在", "拍下首张医用 X 光片", "发现弱中性流（无需带电轻子转换的 Z⁰ 交换！）",
                "加尔加梅勒拍到不可见中微子撞击孤立电子反冲而不产生 μ 子，直接证实了电弱统一理论预言的 Z⁰ 弱中性流！");
        q(48, "How does Super-Kamiokande tell muon neutrinos from electron neutrinos in 50,000 tons of ultra-pure water?",
                "Sharp crisp μ-rings vs fuzzy showering e-rings at the 41.4° Cherenkov cone", "By weighing the water tank", "By measuring water pH", "By color of the steel walls",
                "Electrons trigger electromagnetic showers producing fuzzy Cherenkov rings; heavy penetrating muons draw razor-sharp rings!",
                "超级神冈探测器如何在五万吨超纯水中区分缪中微子（ν_μ）与电子中微子（ν_e）？",
                "41.4° 切伦科夫环形态：锐利清晰 μ 环 vs 模糊电磁簇射 e 环", "称量整座水箱的总重量", "检测超纯水的酸碱度 pH", "观察不锈钢内壁颜色变化",
                "电子在水中迅速引发电磁簇射，切伦科夫环边缘模糊弥散；缪子穿透性强不轻易簇射，投射出极其锐利清晰的蓝光环！");
        q(49, "How did the Sudbury Neutrino Observatory (SNO) solve the 30-year Solar Neutrino Problem using Heavy Water (D₂O)?",
                "Proved the Sun stopped fusing", "Blocked all solar rays", "Measured CC (ν_e only = 34%) vs flavor-blind NC (all flavors = 100%!)", "Heated water to 10,000 K",
                "Deuterium lets SNO measure both ν_e-only CC and flavor-blind NC — proving the missing 2/3 of solar ν_e turned into ν_μ/ν_τ!",
                "加拿大 SNO 天文台如何借一千吨重水（D₂O）彻底破解困扰物理界三十年的“太阳中微子失踪之谜”？",
                "证明太阳内部核聚变已停止", "彻底屏蔽了所有太阳中微子", "同步对比仅见 ν_e 的带电流 CC（34%）与全味中性流 NC（100%！）", "把重水加热至一万开尔文",
                "重水中的氘核既能测仅对 ν_e 敏感的 CC，又能测对 ν_e/ν_μ/ν_τ 一视同仁的 NC，证实“失踪”的 2/3 太阳中微子只是振荡变味了！");
        q(50, "Why does the Pound–Rebka 1959 gravity tower experiment require the solid-lattice Mössbauer effect in ⁵⁷Fe?",
                "Solid iron glows in the dark", "Crystal lattice absorbs recoil so ultra-sharp 4.67 neV linewidth detects Δf/f ≈ 2.5×10⁻¹⁵", "Gas atoms cannot emit gammas", "To double Earth's gravity",
                "Free-atom recoil (~1.96 meV) swamps the 10⁻¹⁵ gravitational shift by a trillion times; recoilless crystal resonance resolves it!",
                "1959 年庞德-雷布卡塔实测广义相对论引力红移为何必须依赖 ⁵⁷Fe 的固体晶格穆斯堡尔效应？",
                "固体铁块在黑暗中会自动发光", "晶格整体吸收反冲，保留 4.67 neV 极窄线宽以分辨 10⁻¹⁵ 级引力频移", "气体原子根本无法发射 γ 射线", "用来把地球重力加速度翻倍",
                "自由核反冲能量高达 1.96 meV，比 10⁻¹⁵ 引力红移大上万亿倍；唯有无反冲穆斯堡尔效应才能以 10⁻¹² 级 Q 值捕获爱因斯坦引力红移！");

        // 3 New Core Nuclides (55 -> 58!)
        pair("guide.nucleolab.nuclide.co57", "Cobalt-57 · 271.7 d · 14.41 keV Mössbauer Source", "钴-57 · 271.7 天 · 14.41 keV 穆斯堡尔 γ 源");
        pair("guide.nucleolab.nuclide.bi209", "Bismuth-209 · 2×10¹⁹ a · 4n+1 Chain Endpoint", "铋-209 · 2×10¹⁹ 年 · 4n+1 镎衰变系终点");
        pair("guide.nucleolab.nuclide.ar39", "Argon-39 · 268 a · Deep-Ocean & Dark-Matter Clock", "氩-39 · 268 年 · 深海环流与液氩暗物质时钟");
        pair("guide.nucleolab.stage14", "S14", "十四期");

        // Stage 14 Experiments (exp_85..exp_88) + 4 Encyclopedia Articles
        exp("exp_85_bubble_chamber_and_gargamelle", "bubble_chamber_nobel",
                "Bubble Chamber & Z⁰ NC", "液氢气泡室与弱中性流",
                "Capture superheated Liquid-H₂ pair-production spirals AND a 1973 Gargamelle Weak Neutral Current event.",
                "在 2.5 T 过热液氢气泡室中捕获正负电子对螺旋径迹，并复现 1973 年加尔加梅勒弱中性流发现。",
                "Visit /nucleolab nobel_hall (Left Wing 1:1 Bubble Chamber): test B=0 T straight tracks, then expand at 27 K / 2.5 T for Pair Production & Gargamelle NC!",
                "前往 /nucleolab nobel_hall 左翼 1:1 气泡室：先对比 B=0 T 直线轨迹，再在 27 K / 2.5 T 下分别触发正负电子对与加尔加梅勒弱中性流！",
                "Bubble chambers turned invisible subatomic particles into razor-sharp photographs that revealed the Z⁰ neutral current.",
                "过热液氢气泡室让不可见的亚原子粒子在强磁场中现形，一举奠定了电弱统一理论的实验基石。",
                "Bubble Chambers & Weak Neutral Currents", "过热液氢气泡室与电弱中性流",
                "Invented by Donald Glaser (1960 Nobel) and scaled to giant Liquid-H₂ detectors by Luis Alvarez (1968 Nobel), bubble chambers suddenly drop pressure via a piston so ionizing tracks nucleate trails of tiny vapor bubbles. In 1973 CERN's Gargamelle chamber spotted an isolated recoiling electron struck by a ν_μ — proving Z⁰ weak neutral currents!",
                "气泡室由格拉泽发明（1960 诺奖）并由阿尔瓦雷茨拓展为大型液氢超导装置（1968 诺奖）：活塞骤降压使液氢处于过热态，带电粒子穿行激发密集气泡轨。1973 年 CERN 加尔加梅勒气泡室拍到孤立电子反冲事例，震撼证实电弱中性流！",
                "Use the 1:1 Monumental Scale Inspector on the Bubble Chamber Console to audit its 7×7×7 superconducting vessel!",
                "手持《1:1 巨型多方块建筑比例巡检仪》右键气泡室主控台，即可实时验收 7×7×7 实景结构！");
        exp("exp_86_super_k_and_sno_neutrinos", "super_k_sno_nobel",
                "Super-K & SNO Neutrinos", "超级神冈与 SNO 重水中微子",
                "Observe Super-Kamiokande upward 180° ν_μ oscillation AND SNO D₂O 100% Neutral Current solar neutrino flux.",
                "分别验证超级神冈穿地 180° 大气中微子振荡，以及 SNO 重水 100% 中性流破解太阳中微子之谜。",
                "At /nucleolab nobel_hall Center Vault: run Super-K at Zenith 180° (sharp μ-ring ~50% survival), then switch to SNO D₂O to contrast CC (~34%) vs NC (~100%, unlocking Ar-39)!",
                "在 /nucleolab nobel_hall 中区巨型 PMT 水箱：先以天顶角 180° 运行超级神冈（锐利 μ 环约 50% 存活），再切 SNO 重水对比 CC 34% 与 NC 100%（解锁 Ar-39）！",
                "Both atmospheric and solar neutrinos oscillate between flavors — proving neutrinos have nonzero mass (2015 Nobel Prize)!",
                "大气与太阳中微子均发生味振荡，确凿证明中微子拥有非零静质量（2015 年诺贝尔物理学奖）！",
                "Super-Kamiokande & SNO Neutrino Oscillations", "超级神冈与 SNO：中微子质量之证",
                "Relativistic charged leptons faster than light in water (c/n) radiate a 41.4° blue Cherenkov cone imaged by thousands of golden 20-inch PMTs. Super-Kamiokande found half of upward-going atmospheric ν_μ vanished traveling 12,742 km through Earth; Canada's SNO heavy-water tank measured ν_e-only CC (~34%) vs all-flavor NC (100%), solving the Solar Neutrino Problem!",
                "水中超光速（>c/n）带电轻子沿 41.4° 圆锥发射切伦科夫蓝光。日本超级神冈用上万支 20 寸黄金 PMT 发现穿地大气 ν_μ 少了一半；加拿大 SNO 借重水同时测出仅含 ν_e 的 CC（34%）与全味 NC（100%），双双摘得 2015 诺奖！",
                "Compare sharp muon rings vs fuzzy showering electron rings on the 12×12 PMT Cherenkov hit display!",
                "在 12×12 光电倍增管切伦科夫图谱上仔细对比锐利 μ 环与模糊电子簇射环的形态区别！");
        exp("exp_87_mossbauer_pound_rebka_gravity", "mossbauer_gravity_nobel",
                "Mössbauer Gravity Tower", "穆斯堡尔与庞德-雷布卡引力塔",
                "Prove Einstein's General Relativity gravitational redshift Δf/f = gH/c² inside a 1:1 19-meter vertical tower!",
                "在 1:1 十九米高的庞德-雷布卡竖井实验塔内，用 ⁵⁷Co/⁵⁷Fe 无反冲共振测出爱因斯坦引力红移 Δf/f = gH/c²！",
                "At /nucleolab nobel_hall Right Wing (19 m Tower): try Free Gas mode (zero resonance due to recoil!), then lock Solid Lattice + 19 m Tower + 0.62 µm/s Piezo velocity (unlocking Co-57 & Bi-209)!",
                "前往 /nucleolab nobel_hall 右翼 19 米高塔：先体验自由气体核反冲致零共振，再锁定固体晶格 + 19 米塔高 + 0.62 µm/s 压电补偿速度（解锁 Co-57 与 Bi-209）！",
                "Nuclear physics achieved a 1-in-10¹⁵ frequency precision capable of measuring Earth's gravity shifting light inside a single building!",
                "核物理无反冲共振实现了 10⁻¹⁵ 级逆天频移精度，在一栋实验楼内便验证了广义相对论引力红移！",
                "Mössbauer Effect & Pound–Rebka Gravitational Redshift", "穆斯堡尔效应与广义相对论引力红移",
                "When a free Fe-57 nucleus emits a 14.41 keV gamma ray, recoil steals 1.96 meV — 420,000 times wider than its 4.67 neV natural linewidth! Rudolf Mössbauer (1961 Nobel) discovered that binding the nucleus in a solid crystal lets the whole lattice absorb recoil, enabling Robert Pound & Glen Rebka (1959) to measure Einstein's Δf/f = gH/c² down Harvard's tower!",
                "自由 ⁵⁷Fe 核发射 14.41 keV γ 光子会因反冲损失 1.96 meV，超出自然线宽 42 万倍！穆斯堡尔（1961 诺奖）发现固体晶格可整体吸收反冲实现无反冲发射；庞德与雷布卡（1959）借此在哈佛实验楼内直接测出爱因斯坦预言的引力红移！",
                "Toggle GR / Zeeman mode to inspect the iconic 6-line α-Fe hyperfine magnetic Zeeman sextet!",
                "点击《红移/塞曼六线》按钮，还可欣赏 α-铁经典 3:2:1:1:2:3 超精细塞曼六线谱！");
        exp("exp_88_nobel_hall_grand_synthesis", "nobel_grand_synthesis",
                "Nobel Hall Grand Synthesis", "诺贝尔核物理殿堂终极融合",
                "Complete Bubble Chamber, Super-K/SNO Neutrinos, and Pound–Rebka Gravity Tower across all 14 stages!",
                "圆满完成气泡室、超级神冈/SNO 与庞德-雷布卡引力塔三大诺奖实验，登顶核理视界十四期全部 88 项实验！",
                "Complete Experiments 85, 86, and 87 in /nucleolab nobel_hall, discover Co-57, Bi-209 & Ar-39, and inspect a 1:1 facility with the Blueprint Scale Inspector!",
                "在 /nucleolab nobel_hall 通关实验 85、86、87，收集 Co-57、Bi-209 与 Ar-39，并用比例巡检仪完成 1:1 验收！",
                "88/88 GUIDED EXPERIMENTS, 58/58 CORE NUCLIDES, 15/15 1:1 MONUMENTS & 55/55 ACHIEVEMENTS COMPLETE!",
                "十四期 88/88 实验、58/58 核心核素、15/15 真实比例巨型建筑与 55/55 原版成就圆满大满贯！",
                "From Quarks to Spacetime: Unity of Nuclear Physics", "从夸克到时空：核物理与粒子物理的大统一",
                "The same nuclear tools that power carbon-free reactors, diagnose cancer via 220 ps PET/CT, and transmute actinide waste also uncovered the Z⁰ weak boson in a bubble chamber, weighed ghostly neutrinos in 50,000 tons of water, and measured Einstein's curvature of spacetime inside a 19-meter tower.",
                "正是同一套核物理与粒子物理工具：既驱动着零碳核电、220 ps PET/CT 癌症显像与次临界核废料嬗变，又在液氢气泡室揭开了 Z⁰ 弱玻色子面纱、在五万吨超纯水中称量了中微子质量、更在十九米高塔内丈量了爱因斯坦弯曲时空。",
                "Try all 15 true 1:1 monumental demos and challenge all 50 Physics Quiz questions!",
                "快去体验全部 15 座 1:1 巨型实景演示指令，并挑战 50 题核物理全能考场！");

        // Commands
        pair("command.nucleolab.nobel_hall",
                "Walkable 29×19×16 Nobel Hall of Nuclear & Particle Physics built! Inspect the 1:1 Bubble Chamber (left), 1:1 Super-K/SNO Golden PMT Cherenkov Vault (center), and 19 m Pound–Rebka Mössbauer Gravity Tower + Scale Inspector Barrel (right) at %s, %s, %s.",
                "29×19×16 诺贝尔核物理与粒子物理殿堂已建成！左翼 1:1 过热液氢气泡室、中区 1:1 超级神冈/SNO 黄金 PMT 切伦科夫水箱、右翼 19 米庞德-雷布卡引力红移塔与 1:1 比例巡检仪箱，中心位于 %s，%s，%s！");
        pair("command.nucleolab.demo_bubble_1to1", "Walkable 1:1 7×7×7 Superconducting Liquid-H₂ Bubble Chamber built at %s, %s, %s!", "1:1（7×7×7）超导过热液氢气泡室大厅已建于 %s，%s，%s！");
        pair("command.nucleolab.demo_superk_1to1", "Walkable 1:1 15×15×15 Super-Kamiokande / SNO Golden PMT Cherenkov Vault built at %s, %s, %s!", "1:1（15×15×15）超级神冈/SNO 黄金光电倍增管切伦科夫水箱已建于 %s，%s，%s！");
        pair("command.nucleolab.demo_pound_rebka_1to1", "Walkable 1:1 7×19×7 Pound–Rebka 19-Meter Gravitational Redshift Mössbauer Tower built at %s, %s, %s!", "1:1（7×19×7）十九米庞德-雷布卡引力红移穆斯堡尔实验塔已建于 %s，%s，%s！");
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
