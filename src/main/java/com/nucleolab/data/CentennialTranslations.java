package com.nucleolab.data;

import java.util.function.BiConsumer;

/**
 * Complete Bilingual (en_us / zh_cn) Strings for NucleoLab 15.0.0 — Centennial Capstone Edition:
 *  - 100 Guided Experiments (Stage 17 exp_97..exp_100), 64 Core Nuclides (li6, he4), 85 Visible Achievements, 80 Quiz Qs!
 *  - 1:1 9x9x9 Cosmic-Ray Muography Pyramid & Volcano Tomography Telescope
 *  - 1:1 9x13x9 Fusion Tritium Breeding (6Li(n,α)T) & 24 K Cryogenic Isotope Distillation Tower
 *  - Survival Portable Cosmic-Ray Muon Pocket Hodoscope + 12-Mode Trophy Holograms
 */
final class CentennialTranslations {
    private final boolean chinese;
    private final BiConsumer<String, String> add;

    CentennialTranslations(boolean chinese, BiConsumer<String, String> add) {
        this.chinese = chinese;
        this.add = add;
    }

    private void pair(String key, String en, String zh) {
        add.accept(key, chinese ? zh : en);
    }

    void addAll() {
        // Items & Blocks
        pair("item.nucleolab.muon_pocket_scanner", "Portable Cosmic-Ray Muon Pocket Hodoscope", "便携式宇宙线 μ 子穿透深度探测器");
        pair("item.nucleolab.li6_breeder_pebble", "⁶Li-Enriched Ceramic Tritium Breeder Pebble", "富集 ⁶Li 陶瓷聚变产氚增殖球");
        pair("block.nucleolab.muon_hodoscope_plane", "1:1 Scintillator Muon Hodoscope Tracking Plane", "1:1 塑料闪烁体 μ 子径迹定位平面");
        pair("block.nucleolab.cryo_distillation_column", "1:1 24 K Cryogenic Hydrogen-Isotope Column", "1:1 24 K 极低温氢同位素精馏塔节");
        pair("block.nucleolab.muography_scanner_console", "Cosmic-Ray Muography Tomography Telescope", "宇宙线 μ 子透视成像望远镜主控台");
        pair("block.nucleolab.tritium_fuel_plant_console", "Fusion Tritium Breeding & 24 K Distillation Plant", "聚变产氚与 24 K 低温氢同位素精馏工厂");

        // Trophy Pedestal New Modes 10 & 11 (12 total!)
        pair("frontier.nucleolab.trophy.mode_10", "Hologram #11: Cosmic-Ray Muography Khufu Pyramid Void", "全息纪念碑 #11：宇宙线 μ 子透视胡夫金字塔秘室");
        pair("frontier.nucleolab.trophy.mode_11", "Hologram #12: Centennial 100-Experiment Golden Crown Atom", "全息纪念碑 #12：百项实验百年殿堂黄金原子冠冕");

        // Portable Muon Pocket Scanner
        pair("c15.nucleolab.muon_pocket.tip", "Right-Click anywhere to measure real overhead rock overburden (m.w.e.) and live vertical cosmic muon flux!", "任意位置右键即实测头顶岩土覆盖层（米水当量）与实时宇宙线 μ 子垂直通量！");
        pair("c15.nucleolab.muon_pocket.read", "Cosmic Muon Hodoscope: %s solid blocks overhead (~%s m.w.e.) → vertical flux %s µ/(m²·s)!", "宇宙线 μ 子监测：头顶实心岩层 %s 格（约 %s 米水当量）→ 垂直 μ 子通量 %s 个/(m²·s)！");

        // Muography Telescope Screen
        pair("c15.nucleolab.muon.btn_target", "Cycle Target", "切换透视目标");
        pair("c15.nucleolab.muon.btn_coinc", "3-Plane Coinc", "三平面符合门");
        pair("c15.nucleolab.muon.btn_days", "Exp 1 / 30 d", "曝光 1/30 天");
        pair("c15.nucleolab.muon.btn_run", "Reconstruct Tomogram", "重建 μ 子透视图");
        pair("c15.nucleolab.muon.tgt_khufu_pyramid", "Khufu Great Pyramid (ScanPyramids Void)", "胡夫大金字塔（ScanPyramids 秘室）");
        pair("c15.nucleolab.muon.tgt_volcano_magma", "Sakurajima Volcano Magma Conduit", "樱岛活火山岩浆通道透视");
        pair("c15.nucleolab.muon.tgt_fukushima_corium", "Reactor Vessel Dense Corium Shadow", "核事故堆芯熔融物 μ 子阴影成像");
        pair("c15.nucleolab.muon.stats", "Exposure %s d · Significance %s σ", "积分 %s 天 · 显著度 %s σ");
        pair("c15.nucleolab.muon.excess", "Opacity %s m.w.e. · Flux Δ %s%%", "厚度 %s m.w.e. · 通量变化 %s%%");
        pair("c15.nucleolab.muon.map_title", "10×10 Muon Transmission Tomogram", "10×10 宇宙线 μ 子透视断层图");
        pair("c15.nucleolab.muon.hint", "Natural ~4 GeV cosmic muons pierce 100 m of limestone; 3-plane coincidence eliminates noise so hidden voids glow bright (+34% excess) while dense corium casts dark shadows!", "天然 ~4 GeV 宇宙线 μ 子能穿透百米巨石；三层闪烁体符合滤除本底后，金字塔隐藏秘室呈现 +34% 通量亮斑，而高密度核熔融物则投出清晰暗影！");
        pair("c15.nucleolab.status.c15_muon_enable_3plane_coincidence", "Enable 3-Plane Scintillator Coincidence to Reject Noise!", "请开启三平面闪烁体符合触发以剔除随机噪声！");
        pair("c15.nucleolab.status.c15_muon_extend_exposure_to_5sigma", "Significance < 5σ! Extend Exposure to 30 Days!", "显著度不足 5σ！请将积分曝光延至 30 天！");
        pair("c15.nucleolab.status.c15_muon_khufu_big_void_imaged_5sigma", "KHUFU 30-METER BIG VOID IMAGED AT >5σ!", "胡夫金字塔 30 米隐藏大秘室 >5σ 透视成像成功！");
        pair("c15.nucleolab.status.c15_muon_volcano_magma_conduit_imaged", "VOLCANO MAGMA CONDUIT TOMOGRAM LOCKED!", "活火山内部岩浆管道 μ 子断层图重建完成！");
        pair("c15.nucleolab.status.c15_muon_corium_debris_shadow_mapped", "DENSE UO₂ CORIUM MUON SHADOW MAPPED!", "高密度 UO₂ 堆芯熔融物 μ 子衰减阴影精准定位！");

        // Tritium Breeding & 24 K Distillation Plant Screen
        pair("c15.nucleolab.tritium.btn_li6", "⁶Li: 80% / 7%", "⁶Li 80%/7%");
        pair("c15.nucleolab.tritium.btn_pdag", "Pd-Ag Diffuser", "钯银膜除氦");
        pair("c15.nucleolab.tritium.btn_temp", "Col 24 / 77 K", "塔温 24/77K");
        pair("c15.nucleolab.tritium.btn_zrco", "ZrCo Getter", "ZrCo 固氚床");
        pair("c15.nucleolab.tritium.btn_run", "Close D-T Fuel Cycle", "闭合聚变氘氚循环");
        pair("c15.nucleolab.tritium.enr", "⁶Li Enrich %s%% · Column %s K", "⁶Li 丰度 %s%% · 精馏塔 %s K");
        pair("c15.nucleolab.tritium.tbr", "TBR = %s (≥1.05) · D-T %s%%", "产氚比 TBR=%s · 氘氚纯度 %s%%");
        pair("c15.nucleolab.tritium.yield", "Bred Tritium = %s g/day (DEMO)", "日产氚速率 = %s 克/天 (DEMO级)");
        pair("c15.nucleolab.tritium.col_title", "24 K Isotopologue Separation", "24 K 氢同位素精馏塔分布");
        pair("c15.nucleolab.tritium.iso_labels", "H₂  HD  HT  D₂  DT  T₂", "H₂  HD  HT  D₂  DT  T₂");
        pair("c15.nucleolab.tritium.hint", "Enrich Li-6 to achieve TBR ≥ 1.05 via ⁶Li(n,α)T, strip He-4 ash with a Pd-Ag membrane, distill H₂/D₂/T₂ at 24 K, and lock tritium safely in solid ZrCo hydride!", "富集 ⁶Li 经 ⁶Li(n,α)T 实现自持产氚（TBR≥1.05），借钯银膜滤除 ⁴He 聚变灰，在 24 K 极低温精馏提纯 D-T 并以 ZrCo 金属氢化物零泄漏固储！");
        pair("c15.nucleolab.status.c15_tritium_load_li6_breeder_pebbles", "Load ⁶Li Ceramic Breeder Pebbles in Slot 1!", "请在槽 1 装入富集 ⁶Li 陶瓷增殖球！");
        pair("c15.nucleolab.status.c15_tritium_arm_zrco_getter_containment", "ARM ZrCo Hydride Getter Bed for Zero-Leak Tritium Safety!", "请启用 ZrCo 金属氢化物储氚安全床以防泄漏！");
        pair("c15.nucleolab.status.c15_tritium_enrich_li6_for_tbr_above_105", "Natural 7.5% ⁶Li TBR < 1.05! Switch to 80% Enriched ⁶Li!", "天然 7.5% ⁶Li 产氚比不足 1.05！请切换 80% 富集 ⁶Li！");
        pair("c15.nucleolab.status.c15_tritium_enable_pd_ag_helium_ash_membrane", "Enable Pd-Ag Permeation Diffuser to Strip ⁴He Fusion Ash!", "请开启钯银膜渗透提纯器以分离 ⁴He 聚变灰！");
        pair("c15.nucleolab.status.c15_tritium_hold_cryo_column_24k", "77 K Too Warm! Cool Distillation Column to 24 K Liquid H₂/T₂!", "77 K 温度过高！请将精馏塔冷却至 24 K 液氢温区！");
        pair("c15.nucleolab.status.c15_tritium_dt_fuel_cycle_closed_24k", "D-T FUSION FUEL CYCLE CLOSED! >99.5% Pure D-T at 24 K!", "聚变氘氚燃料循环完美闭合！24 K 提纯纯度 >99.5%！");

        // 10 New Visible Achievements (75 -> 85!)
        ach("scanpyramids_big_void", "ScanPyramids: Khufu's Big Void!", "Image the hidden 30-meter Big Void inside Khufu's Pyramid using 3-plane cosmic-ray muography!", "透视胡夫金字塔秘室！", "用三层宇宙线 μ 子望远镜无损重建胡夫大金字塔 30 米秘室！");
        ach("volcano_corium_muography", "Volcano & Corium Muon X-Ray", "Use cosmic-ray muography to image a volcano magma conduit or dense UO₂ reactor corium!", "火山岩浆与堆芯 μ 子透视", "利用宇宙线 μ 子透视活火山岩浆通道或高密度堆芯熔融物！");
        ach("cosmic_muon_surveyor", "Cosmic Overburden Surveyor", "Measure live rock overburden (m.w.e.) and cosmic muon flux with the Portable Muon Hodoscope!", "宇宙线覆盖层测绘员", "手持便携 μ 子探测器实地测定头顶岩层水当量与垂直 μ 子通量！");
        ach("li6_tritium_breeder", "Self-Sustaining TBR ≥ 1.05", "Breed self-sustaining fusion tritium via enriched ⁶Li(n,α)T and discover Lithium-6!", "聚变自持产氚 (TBR ≥ 1.05)", "通过富集 ⁶Li(n,α)T 反应达成自持产氚并解锁核心核素 Li-6！");
        ach("cryo_24k_distillation", "24 Kelvin Hydrogen Isotope Master", "Operate a 1:1 9×13×9 Cryogenic 24 K Fractional Distillation Tower separating H₂/D₂/T₂!", "24 K 极低温氢同位素精馏大师", "在 1:1 9×13×9 极低温精馏塔中实现 24 K 高纯氘氚分离闭合循环！");
        ach("doubly_magic_he4_ash", "Doubly-Magic ⁴He Fusion Ash", "Purify doubly-magic Helium-4 (Z=2, N=2) fusion ash via a Palladium-Silver membrane!", "双幻核 ⁴He 聚变灰提纯", "借钯银膜分离双幻数 ⁴He 聚变灰并解锁核心核素 He-4！");
        ach("zrco_hydride_safety", "Zero-Leak ZrCo Tritium Vault", "Lock bred fusion tritium safely inside a solid-state ZrCo metal-hydride getter bed!", "零泄漏 ZrCo 固氚卫士", "在产氚全流程中启用 ZrCo 金属氢化物储床确保放射性氚零泄漏！");
        ach("nuclide_cartographer_64", "Master Cartographer of All 64 Nuclides", "Discover all 64 core nuclides spanning Hydrogen-3 and Helium-4 to Californium-252!", "64 核素全谱系制图大师", "在核素分析与实验探索中集齐全部 64 种核心核素，完美满图鉴！");
        ach("monumental_21_architect", "Architect of 21 Monuments", "Use the Scale Inspector to verify 21 different complete monument designs.", "21 座大型装置建筑师", "用比例巡检仪验收 21 种不同的完整大型装置。");
        ach("centennial_100_laureate", "Centennial Grand Laureate (100/100 Experiments!)", "Complete ALL 100 guided experiments across 17 stages AND all 64 core nuclides — ultimate mastery of NucleoLab!", "核理视界百项实验终极桂冠 (100/100！)", "通关十七期整整 100 项核物理引导实验并集齐 64 种核心核素，登峰造极！");

        // 10 New Bilingual Physics Quiz Questions (Q71..Q80 -> 80 Total! Exact match to NuclearQuizBank indices!)
        q(71, "How does Cosmic-Ray Muography image the interior of giant pyramids or volcanoes without drilling a single hole?",
                "High-energy muon transmission depends on mass thickness", "Using ultrasonic loudspeakers", "Bouncing visible laser beams through granite", "Measuring wind speed around the summit",
                "Transmission depends on initial energy and material along the path. Comparing directional fluxes reveals density contrasts.",
                "宇宙线 μ 子透视技术如何在不钻一孔的情况下给百米金字塔或火山内部拍“CT 透视图”？",
                "不同方向穿透岩石的高能 μ 子通量反映沿途质量厚度", "向山体播放超声波", "用可见光激光直接射穿花岗岩", "测量山顶周围风速变化",
                "穿透条件取决于初始能量和沿途物质。比较不同方向的通量可以识别密度差异。");
        q(72, "Why does a Cosmic-Ray Muography Telescope stack three plastic scintillator hodoscope planes in coincidence?",
                "To generate electricity", "To make the detector heavier", "To reject random single-plane noise and trace each muon's exact 3D arrival angle!", "To block sunlight",
                "Requiring all 3 planes to fire within nanoseconds eliminates random radioactivity and defines the straight muon line pointing into the pyramid!",
                "宇宙线 μ 子透视望远镜为何需要串联三层塑料闪烁体定位平面并开启三符合触发？",
                "为了多发一些电", "为了增加设备重量防风", "剔除单层随机本底噪声，并精确重建每颗 μ 子的三维入射轨迹角度！", "为了给仪器遮挡阳光",
                "只有同时穿透三层闪烁体的直行高能 μ 子才能触发纳秒级三符合，既消灭本底又精确反推出它穿过的金字塔方向！");
        q(73, "What remarkable archaeological discovery did the ScanPyramids collaboration announce in 2017 using muography?",
                "Gold buried under the Nile", "Hidden nuclear reactor", "Underground ocean", "A previously unknown 30-meter-long 'Big Void' hidden above Khufu's Grand Gallery!",
                "Three independent cosmic-ray muon detector teams confirmed a >5σ excess muon flux coming through a huge sealed cavity inside the Great Pyramid!",
                "2017 年国际 ScanPyramids 合作组利用宇宙线 μ 子透视在埃及胡夫大金字塔中做出了什么轰动世界的发现？",
                "尼罗河底埋藏黄金", "地下隐藏核反应堆", "金字塔下有地下海", "在大走廊上方发现了一处此前完全未知的 30 米长封闭“大秘室（Big Void）”！",
                "三支独立 μ 子探测团队以超过 5σ 的显著度证实大走廊上方存在显著 μ 子通量盈余，锁定了一处从未被开启的 30 米巨型空腔！");
        q(74, "Which nuclear reaction breeds radioactive Tritium (³H) inside a D-T fusion reactor blanket?",
                "²³⁸U fission", "⁶Li(n, α)³H (940 b thermal capture producing T + ⁴He + 4.78 MeV!)", "¹⁴C beta decay", "Proton-proton fusion",
                "Since natural tritium barely exists on Earth (t½ = 12.3 yr), every D-T fusion plant must surround its plasma with a ⁶Li breeding blanket!",
                "氘氚聚变电站的增殖包层依靠哪一个核反应源源不断地自我生产放射性氚（³H）燃料？",
                "铀-238 裂变", "⁶Li(n, α)³H（940 靶热中子俘获产氚并额外释放 4.78 MeV！）", "碳-14 β 衰变", "质子-质子链聚变",
                "自然界几乎没有现成的氚（半衰期仅 12.3 年），聚变堆必须借助 14.1 MeV 中子轰击 ⁶Li 包层源源不断自我增殖氚燃料！");
        q(75, "Why must a commercial D-T fusion plant achieve a Tritium Breeding Ratio (TBR) of at least ~1.05 rather than 1.00?",
                "To cover radioactive decay (5.5%/yr), processing hold-up, and reserve inventory to start future plants!", "Because neutrons travel backwards", "To cool the magnets", "Because helium absorbs lithium",
                "Even small tritium retention in walls and 12.3-year decay would starve a TBR=1.00 plant; engineering margins require TBR ≥ 1.05 via ⁶Li enrichment!",
                "为何未来商用氘氚聚变电站要求产氚增殖比（TBR）至少达到 ~1.05 而非刚好 1.00？",
                "必须弥补氚的年衰变损耗（5.5%/年）、工艺滞留与新建电站启动库存！", "因为中子会倒着飞行", "为了给超导磁体降温", "因为氦气会吃掉锂",
                "计入氚的放射性衰变、器壁滞留与提纯损耗后，TBR=1.00 将导致燃料枯竭，工程上必须富集 ⁶Li 实现 TBR ≥ 1.05！");
        q(76, "How does a Palladium-Silver (Pd-Ag) alloy membrane purify fusion exhaust gas before cryogenic distillation?",
                "It freezes nitrogen into ice", "It reflects hydrogen back", "Hydrogen isotopes dissociate and permeate selectively through Pd-Ag while ⁴He ash & impurities are 100% blocked!", "It burns oxygen with flames",
                "Pd-Ag diffusers act as atomic-scale sieves that pass ONLY H/D/T isotopes at 99.999% purity while rejecting helium ash and hydrocarbons!",
                "钯银（Pd-Ag）合金渗透膜如何在聚变排灰气进入低温精馏前完成超高纯提纯？",
                "把氮气冻成冰块", "把氢气全部反射回去", "氢同位素离解选择性穿透钯银晶格，而 ⁴He 聚变灰与其他杂质被 100% 拦在膜外！", "用明火烧掉氧气",
                "氢原子可解离渗入钯银合金晶格扩散至另一侧复合，而惰性气体 ⁴He 与碳氮杂质完全无法穿透，一举得到 99.999% 超纯氢同位素！");
        q(77, "Why does the fusion Isotope Separation System operate a towering fractional distillation column at ~24 Kelvin?",
                "To freeze tungsten metal", "To liquefy air", "To match room temperature", "Tiny boiling-point differences (H₂ 20.3 K, D₂ 23.7 K, T₂ 25.0 K) separate the 6 hydrogen isotopologues cleanly!",
                "At ~24 K, lighter H₂/HD boil upward to the top while heavier D₂/DT/T₂ condense downward into pure fusion fuel!",
                "为何聚变同位素分离系统（ISS）需要高耸的 24 K 极低温精馏塔？",
                "为了把钨金属冻硬", "为了液化空气", "为了匹配室温", "利用微小沸点差（H₂ 20.3 K、D₂ 23.7 K、T₂ 25.0 K）将六种氢同位素分子逐级分离！",
                "在 ~24 K 液氢温区，较轻的 H₂/HD 向上挥发排走，较重的 D₂/DT/T₂ 向下冷凝富集，精准回收高纯度聚变燃料！");
        q(78, "What dual role does doubly-magic Helium-4 (⁴He, Z=2, N=2) play inside a burning D-T fusion plasma?",
                "It destroys the vacuum vessel", "Its 3.5 MeV kinetic energy self-heats the plasma, then it becomes 'ash' that must be exhausted by the divertor!", "It splits uranium", "It creates magnetic fields",
                "Alpha self-heating drives fusion ignition, yet accumulated thermalized He-4 dilutes D-T fuel until pumped out through the tungsten divertor!",
                "双幻数氦-4（⁴He，Z=2、N=2）在燃烧氘氚聚变等离子体中扮演什么双重角色？",
                "直接击毁真空室", "初始携带 3.5 MeV 能量实现 α 自持加热，慢化后变成稀释燃料的“聚变灰”需经偏滤器排出！", "用来轰击裂变铀核", "用来产生环形磁场",
                "聚变产生的 3.5 MeV α 粒子留在磁场内把等离子体加热到自持燃烧，能量交完后化作惰性 ⁴He 灰必须及时经偏滤器抽除！");
        q(79, "Why do modern fusion tritium plants store bred tritium inside solid Zirconium-Cobalt (ZrCo) metal-hydride getter beds?",
                "Tritium chemically binds as a solid hydride at room temperature with near-zero vapor pressure (eliminating high-pressure gas leaks)!", "ZrCo turns tritium into gold", "ZrCo cools the room", "Because glass bottles melt",
                "Solid ZrCo hydride locks tritium safely at sub-millibar pressure until gently heated (~600 K) to release pure fuel on demand!",
                "现代聚变产氚工厂为何将制得的放射性氚储存在固态锆钴（ZrCo）金属氢化物储床中？",
                "常温下氚与 ZrCo 化合为固态氢化物、平衡气压近乎为零，彻底杜绝高压泄漏风险！", "ZrCo 能把氚变成黄金", "ZrCo 能给车间降温", "因为普通玻璃瓶会融化",
                "常温下 ZrCo 将氚牢牢锁在晶格内几乎无逸出气压，需要供料时仅需适度加热（~600 K）即可按需可控释放高纯氚气！");
        q(80, "Which principles connect the experiments across NucleoLab?",
                "Guessing without instruments", "Ignoring shielding rules", "Quantitative physics, Defense-in-Depth passive safety, ALARA dose optimization & traceable metrology!", "Running every machine at maximum heat",
                "From Doppler feedback and passive PAR/PRHR to 1:1 shielding, calibrated detectors, and ZrCo containment, real nuclear engineering relies on verifiable physics!",
                "贯穿《核理视界》各阶段实验的共同原则是什么？",
                "凭感觉盲目操作不看仪表", "无视一切辐射屏蔽规范", "定量物理模型、纵深防御非能动安全、ALARA 剂量最优化与可溯源精密计量！", "把所有设备全部开到最高温",
                "无论是多普勒负反馈、非能动安全壳、校准能谱仪还是 1:1 迷宫屏蔽与 ZrCo 固氚，真正的核科学与核工程始终建立在严谨可验证的物理规律之上！");

        // 2 New Core Nuclides (62 -> 64!)
        pair("guide.nucleolab.nuclide.li6", "Lithium-6 · Stable · 940 b ⁶Li(n,α)T Fusion Tritium Breeder", "锂-6 · 稳定 · 940 靶 ⁶Li(n,α)T 聚变自持产氚母核");
        pair("guide.nucleolab.nuclide.he4", "Helium-4 · Stable · Doubly-Magic (Z=2,N=2) α Particle & Fusion Ash", "氦-4 · 稳定 · 双幻核 (Z=2,N=2) α 粒子与聚变灰");
        pair("guide.nucleolab.stage17", "S17", "十七期");

        // Stage 17 Experiments (exp_97..exp_100 -> 100 TOTAL!) + 4 Encyclopedia Articles
        exp("exp_97_cosmic_muography_tomography", "muography_15",
                "Cosmic-Ray Muography", "宇宙线 μ 子金字塔与火山透视",
                "Image BOTH Khufu's Pyramid Big Void AND a Volcano Magma Conduit or Reactor Corium at >5σ using 3-plane muography!",
                "在 1:1 三层闪烁体 μ 子望远镜上，分别以 >5σ 透视成像胡夫金字塔秘室以及火山岩浆/堆芯熔融物！",
                "Visit /nucleolab centennial_pavilion (Left Wing 1:1 Telescope): enable 3-Plane Coincidence + 30 Days exposure, image Khufu Pyramid Void, then cycle to Volcano or Corium!",
                "前往 /nucleolab centennial_pavilion 左翼 1:1 望远镜：开启三平面符合 + 30 天曝光，先成像胡夫金字塔秘室，再切换火山或堆芯熔融物！",
                "Free cosmic-ray muons from the upper atmosphere let physicists see inside pyramids, volcanoes, and damaged reactors without touching them!",
                "来自高层大气的免费宇宙线 μ 子让物理学家得以不损一砖一瓦透视金字塔、活火山与核事故堆芯内部！",
                "Cosmic-Ray Muon Tomography (Muography)", "宇宙线 μ 子透视断层成像技术",
                "Pioneered by Luis Alvarez (1970) in Khafre's pyramid and triumphantly applied by ScanPyramids (2017) to discover the 30-meter Big Void in Khufu's Great Pyramid, muography uses ~4 GeV atmospheric muons whose survival obeys I = I₀ exp(-μ ∫ρ ds). Three-plane scintillator hodoscopes track arrival angles so hidden cavities appear as bright muon excesses!",
                "由诺奖得主阿尔瓦雷茨（1970）首创、并由 ScanPyramids（2017）借之震撼发现胡夫金字塔 30 米大秘室的 μ 子透视术，利用天然 ~4 GeV 宇宙线 μ 子随密度厚度指数衰减的规律，通过三层闪烁体定位平面追踪入射角，让内部空洞或高密度岩浆/堆芯纤毫毕现！",
                "Compare the bright yellow excess (+34%) in Khufu's Pyramid against the dark red shadow (-38%) cast by dense UO₂ reactor corium!",
                "对比胡夫金字塔秘室的明黄通量盈余（+34%）与高密度 UO₂ 堆芯熔融物的深红衰减暗影（-38%）！");
        exp("exp_98_tritium_breeding_and_24k_column", "tritium_cycle_15",
                "⁶Li Breeding & 24 K Tritium", "聚变 ⁶Li 产氚与 24 K 低温精馏",
                "Achieve self-sustaining TBR ≥ 1.05 via enriched ⁶Li(n,α)T AND close the 24 K cryogenic D-T fuel cycle!",
                "通过富集 ⁶Li 实现 TBR ≥ 1.05 自持产氚，并在 1:1 24 K 精馏塔中闭合氘氚聚变燃料循环！",
                "At /nucleolab centennial_pavilion Right Wing (1:1 9×13×9 Tower): contrast Natural 7% Li-6 (TBR < 1.0!) vs 80% Enriched Li-6 + Pd-Ag Membrane + 24 K Column + ZrCo Getter (unlocking Li-6 & He-4)!",
                "前往 /nucleolab centennial_pavilion 右翼 1:1 精馏塔：先对比天然 7% ⁶Li（TBR 不足！）再启用 80% 富集 ⁶Li + 钯银膜 + 24 K 精馏 + ZrCo 固氚床（解锁 Li-6 与 He-4）！",
                "Closing the ⁶Li → ³H → 24 K distillation → ZrCo fuel loop is the engineering key to turning experimental tokamaks into power plants!",
                "打通 ⁶Li 产氚 → 钯银除氦 → 24 K 低温精馏 → ZrCo 固储全链条，正是托卡马克迈向商用聚变电站的必经工程关隘！",
                "Closing the D-T Fusion Fuel Cycle: ⁶Li(n,α)T & 24 K Distillation", "闭合氘氚聚变燃料循环：⁶Li 增殖与 24 K 精馏",
                "A 1 GW fusion station burns ~150 kg of tritium per year, yet Earth's entire inventory is only ~25 kg. Enriching ceramic lithium blankets in ⁶Li enables ⁶Li(n,α)T breeding above TBR = 1.05; Palladium-Silver membranes strip ⁴He ash; 24 K cryogenic distillation separates H₂/HD/HT/D₂/DT/T₂; and solid ZrCo hydride stores tritium safely at sub-millibar pressure!",
                "一座吉瓦级氘氚聚变电站每年消耗上百公斤氚，而地球现存天然氚微乎其微。必须依靠富集 ⁶Li 包层将产氚比 TBR 推过 1.05，借钯银膜剔除 ⁴He 灰，在 24 K 液氢温区精馏分离六种氢同位素，再由固态 ZrCo 储床零泄漏保管！",
                "Notice how both Li-6 (Z=3) and doubly-magic He-4 (Z=2, N=2) complete NucleoLab's 64-nuclide core chart!",
                "完成后将同步解锁 ⁶Li 与双幻核 ⁴He——正式凑齐《核理视界》全部 64 种核心核素图鉴！");
        exp("exp_99_field_muon_and_scale_inspector", "field_tools_15",
                "Field Muon & 1:1 Scale Audit", "野外 μ 子勘测与 1:1 实景总验收",
                "Measure overhead rock overburden with the Portable Muon Hodoscope AND audit a 1:1 monumental facility with the Scale Inspector!",
                "手持便携 μ 子探测器完成头顶岩层覆盖测绘，并用 1:1 比例巡检仪实地验收一座达标巨型核科学设施！",
                "Take the Portable Cosmic-Ray Muon Hodoscope and 1:1 Scale Inspector from /nucleolab centennial_pavilion Center Barrel: right-click the sky, then right-click the Muography or Tritium Console!",
                "从 /nucleolab centennial_pavilion 中央补给桶取出《便携 μ 子探测器》与《1:1 比例巡检仪》：先右键天空测宇宙线覆盖层，再右键左/右翼 1:1 装置主控台完成验收！",
                "Real nuclear physicists pair towering multi-story 1:1 facilities with rugged handheld field instruments!",
                "真正的核物理实践既仰仗数层楼高的 1:1 巨型大科学设施，也离不开随身精准的便携野外探测仪表！",
                "Field Nuclear Instrumentation & True 1:1 Architectural Scale", "便携野外核仪表与 1:1 真实工程比例",
                "Across all 17 stages, NucleoLab builds 21 walkable models at different scales alongside pocketable survival tools: Geiger counter, Handheld RIID, Isotopic Ore Scanner, 1:1 Scale Inspector, ALARA Emergency Kit, Portable Ir-192 Radiography Camera, and Cosmic-Ray Muon Hodoscope!",
                "纵观十七阶段，《核理视界》共构筑了 21 座采用不同缩尺的可步入式科学设施，并配备盖革计数器、手持 γ 谱仪、同位素寻矿仪、比例巡检仪、ALARA 急救包、¹⁹²Ir 探伤机与便携 μ 子探测器全套生存装备！",
                "Right-click the Golden Crown Trophy Pedestal in the center of the pavilion to cycle through all 12 glowing 3D holograms!",
                "右键点击展馆中央的纪念奖杯底座，即可循环欣赏全部 12 款旋转 3D 核科学全息纪念碑！");
        exp("exp_100_centennial_grand_mastery", "centennial_100_15",
                "Centennial 100/100 Mastery!", "百项核物理实验终极殿堂 (100/100！)",
                "Complete Experiments 97, 98, and 99 to crown NucleoLab's Centennial 100 Guided Experiments, 64 Nuclides & 85 Achievements!",
                "圆满通关实验 97、98、99，为《核理视界》整整 100 项引导实验、64 核心核素与 85 项成就加冕封神！",
                "Complete Cosmic Muography (Exp 97), 24 K Tritium Distillation (Exp 98), and Field Muon + 1:1 Scale Audit (Exp 99) in /nucleolab centennial_pavilion!",
                "在 /nucleolab centennial_pavilion 完成 μ 子透视（实验 97）、24 K 产氚精馏（实验 98）与野外工具/比例巡检（实验 99）！",
                "100/100 GUIDED EXPERIMENTS · 64/64 CORE NUCLIDES · 22/22 DETECTORS · 21/21 1:1 MONUMENTS · 85/85 ACHIEVEMENTS · 80 QUIZ QUESTIONS!",
                "100/100 引导实验 · 64/64 核心核素 · 22/22 探测器 · 21/21 1:1 巨型实景 · 85/85 原版成就 · 80 题双语考场——世纪大满贯达成！",
                "One Hundred Experiments: A Complete Journey Through Nuclear & Particle Physics", "百步求索：核物理、粒子物理与核工程的完整交响",
                "From your very first background Geiger tick in Experiment 01 to closing a 24 K fusion tritium fuel cycle and imaging Khufu's Pyramid with cosmic muons in Experiment 100, you have mastered radiation physics, 13 fission reactors, 10 fusion routes, 22 detectors, national metrology, accelerators, nuclear medicine, Nobel landmarks, and everyday nuclear safety!",
                "从实验 01 听见第一声盖革本底滴答，到实验 100 闭合 24 K 聚变产氚循环并用宇宙线 μ 子透视金字塔，你已完整走过电离辐射、13 大裂变堆、10 条聚变路线、22 种探测器、国家计量基准、加速器与大科学装置、临床核医学、诺贝尔经典与核安全科普的全景长卷！",
                "Thank you for exploring nuclear science with rigor, curiosity, and ALARA safety! — NucleoLab 15.0.0 Centennial Capstone.",
                "感谢以严谨、好奇与 ALARA 安全精神走完百项核科学之旅！——《核理视界 15.0.0 百项实验终极版》。");

        // Commands
        pair("command.nucleolab.centennial_pavilion",
                "Walkable 29×14×16 Centennial Pavilion of 100 Experiments built! Inspect the 1:1 Cosmic-Ray Muography Telescope (left), 12-Mode Centennial Golden Crown Trophy & Field Tool Barrel (center), and 1:1 24 K Tritium Distillation Tower (right) at %s, %s, %s.",
                "29×14×16 《核理视界》百项实验终极纪念馆已建成！左翼 1:1 宇宙线 μ 子透视望远镜、中央 12 态百年黄金原子奖杯与野外工具补给箱、右翼 1:1 24 K 聚变产氚精馏塔，中心位于 %s，%s，%s！");
        pair("command.nucleolab.demo_muography_1to1", "Walkable 1:1 9×9×9 Cosmic-Ray Muography 3-Plane Hodoscope Telescope built at %s, %s, %s!", "1:1（9×9×9）宇宙线 μ 子三平面透视望远镜已建于 %s，%s，%s！");
        pair("command.nucleolab.demo_tritium_1to1", "Walkable 1:1 9×13×9 Fusion Tritium Breeding & 24 K Cryogenic Distillation Tower built at %s, %s, %s!", "1:1（9×13×9）聚变 ⁶Li 产氚与 24 K 极低温氢同位素精馏塔已建于 %s，%s，%s！");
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
