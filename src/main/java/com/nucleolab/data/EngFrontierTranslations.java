package com.nucleolab.data;

import java.util.function.BiConsumer;

/**
 * Complete Bilingual (en_us / zh_cn) Strings for NucleoLab 19.0.0 — Nuclear Engineering Frontier Hall:
 *  - 21 Stages, 130 Visible Achievements, 116 Guided Experiments, 72 Core Nuclides (li7, w184), 33 True 1:1 Monuments!
 *  - 1:1 11x9x11 18 MeV H- Stripper-Foil Medical Radioisotope Cyclotron Vault
 *  - 1:1 11x9x11 Thorium FLiBe Molten-Salt Redox, Online Xe-135 He-Sparging & Pa-233 Holdup Loop
 *  - 1:1 11x9x11 Tokamak Tungsten Monoblock Divertor Radiative Detachment & RMP ELM Control Testbed
 *  - Survival Digital ALARA Wristwatch Dosimeter + 24-Mode Trophy Holograms + BlueprintView Page 18!
 */
final class EngFrontierTranslations {
    private final boolean chinese;
    private final BiConsumer<String, String> add;

    EngFrontierTranslations(boolean chinese, BiConsumer<String, String> add) {
        this.chinese = chinese;
        this.add = add;
    }

    private void pair(String key, String en, String zh) {
        add.accept(key, chinese ? zh : en);
    }

    void addAll() {
        // Items & Blocks
        pair("item.nucleolab.rad_dosimeter_watch", "Digital ALARA Wristwatch Dosimeter", "数字式 ALARA 个人剂量腕表");
        pair("item.nucleolab.flibe_enriched_salt", "99.99% ⁷Li-Enriched FLiBe Molten Salt", "99.99% 富集 ⁷Li FLiBe 熔盐结晶");
        pair("block.nucleolab.cyclotron_self_shield_wall", "1:1 Cyclotron Borated Self-Shielding Bunker Wall", "1:1 医用回旋加速器含硼自屏蔽掩体墙");
        pair("block.nucleolab.hastelloy_salt_vessel", "1:1 Hastelloy-N Molten-Salt Chemistry Vessel", "1:1 哈氏合金-N 熔盐化学回路容器");
        pair("block.nucleolab.tungsten_monoblock_tile", "1:1 ITER Tungsten-184 Monoblock Divertor Armor", "1:1 ITER 钨-184 单块偏滤器第一壁装甲");
        pair("block.nucleolab.medical_cyclotron_vault_console", "18 MeV H⁻ Medical Cyclotron Vault Console", "18 MeV 负氢医用同位素回旋加速器控制台");
        pair("block.nucleolab.msr_chemistry_console", "Thorium FLiBe Redox & Xe-135 Sparging Console", "钍基 FLiBe 熔盐氧化还原与在线吹氦除氙控制台");
        pair("block.nucleolab.divertor_plasma_console", "Tokamak Divertor Detachment & ELM Console", "托卡马克偏滤器辐射脱靶与 ELM 抑制控制台");

        // Trophy Pedestal New Modes 21, 22, 23 (24 total!)
        pair("frontier.nucleolab.trophy.mode_21", "Hologram #22: 18 MeV H⁻ Stripper-Foil Medical Cyclotron", "全息纪念碑 #22：18 MeV 负氢剥离膜医用回旋加速器");
        pair("frontier.nucleolab.trophy.mode_22", "Hologram #23: Thorium FLiBe Molten-Salt He-Sparging Loop", "全息纪念碑 #23：钍基 FLiBe 熔盐在线吹氦除氙回路");
        pair("frontier.nucleolab.trophy.mode_23", "Hologram #24: Tokamak W-184 Divertor Detachment Plume", "全息纪念碑 #24：托卡马克钨-184 偏滤器脱靶缓冲羽流");

        // BlueprintView Page 18 + 3 Monumental Atlas Names (30 -> 33!)
        pair("guide.nucleolab.plan.mono6", "31-36", "大型装置6");
        pair("ui2.nucleolab.mono.medical_cyclotron_1to1", "18 MeV H⁻ Medical Cyclotron", "18 MeV 医用回旋加速器掩体");
        pair("ui2.nucleolab.mono.msr_chemistry_loop_1to1", "MSR FLiBe Chemistry Loop", "熔盐堆 FLiBe 化学除氙回路");
        pair("ui2.nucleolab.mono.divertor_testbed_1to1", "W-184 Divertor Testbed", "钨-184 偏滤器脱靶试验台");

        // Survival Digital ALARA Wristwatch Dosimeter
        pair("e19.nucleolab.watch.tip", "Right-Click to audit live RadiationField dose rate, cumulative mSv, and ICRP public (1 mSv) / occupational (20 mSv) ALARA budget!", "右键实时检视当前环境剂量率、个人累计 mSv 与 ICRP 公众（1 mSv）/ 职业（20 mSv）年剂量安全裕度！");
        pair("e19.nucleolab.watch.read", "ALARA Wristwatch: Ambient %s µSv/h · Cumulative %s mSv · Budget Left: Public %s%% | Occupational %s%%", "ALARA 剂量腕表：当前环境 %s µSv/h · 个人累计 %s mSv · 剩余裕度：公众 %s%% | 职业 %s%%");

        // 1. 18 MeV H- Medical Cyclotron Vault Console
        pair("e19.nucleolab.cyc.btn_target", "¹⁸F/⁶⁸Ga/²²⁵Ac", "¹⁸F/⁶⁸Ga/²²⁵Ac");
        pair("e19.nucleolab.cyc.btn_foil", "H⁻ Stripper", "H⁻碳剥离膜");
        pair("e19.nucleolab.cyc.btn_cool", "He+H₂O Cool", "靶窗氦水双冷");
        pair("e19.nucleolab.cyc.btn_vault", "Vault Shield", "含硼自屏蔽门");
        pair("e19.nucleolab.cyc.btn_beam", "Beam µA +", "调束流 µA +");
        pair("e19.nucleolab.cyc.btn_run", "Run Batch", "启动产药批次");
        pair("e19.nucleolab.cyc.target.f18_fdg", "Target: ¹⁸O(p,n)¹⁸F FDG Liquid (t½ 109.8 m)", "靶室：¹⁸O(p,n)¹⁸F 液态水靶（109.8 分）");
        pair("e19.nucleolab.cyc.target.ga68_solid", "Target: ⁶⁸Zn(p,n)⁶⁸Ga Solid PSMA (t½ 67.7 m)", "靶室：⁶⁸Zn(p,n)⁶⁸Ga 固体靶（67.7 分）");
        pair("e19.nucleolab.cyc.target.ac225_alpha", "Target: ²²⁶Ra(p,2n)²²⁵Ac Alpha (t½ 9.92 d)", "靶室：²²⁶Ra(p,2n)²²⁵Ac 靶向 α 靶（9.92 天）");
        pair("e19.nucleolab.cyc.eff_act", "Extract %s%% · Yield %s GBq", "引出效率 %s%% · 批产活度 %s GBq");
        pair("e19.nucleolab.cyc.temp_dose", "Foil %s °C · Vault %s µSv/h", "靶窗温度 %s °C · 墙外 %s µSv/h");
        pair("e19.nucleolab.cyc.plot", "Saturation Build-Up (1−e^-λt) @ %s µA", "放射性饱和增长曲线 (1−e^-λt) @ %s µA");
        pair("e19.nucleolab.cyc.hint", "H⁻ ions strip 2 electrons on a thin carbon foil for 99.5% extraction (minimal activation), while He+water cools the Havar foil and borated concrete keeps outer dose < 2 µSv/h!", "负氢离子穿过超薄碳剥离膜瞬间变质子，引出率达 99.5% 几乎无内活化；氦气+冷水护靶窗、含硼混凝土将墙外剂量压至 < 2 µSv/h！");
        pair("e19.nucleolab.status.window_burnout", "Havar Target Foil Burnout! Enable He+Water Cooling & Safe µA!", "哈氏合金靶窗过热烧穿！请开启氦水双冷并保持安全束流！");
        pair("e19.nucleolab.status.vault_unshielded", "Vault Door Open (>100 µSv/h)! Close Self-Shielding Bunker!", "自屏蔽门未关闭（墙外超 100 µSv/h）！请闭合含硼屏蔽掩体！");
        pair("e19.nucleolab.status.septum_loss", "Old H⁺ Septum Loses ~28% Beam! Switch to H⁻ Carbon Stripper Foil!", "老式 H⁺ 偏转板损失 ~28% 束流！请切换 H⁻ 碳剥离膜引出！");
        pair("e19.nucleolab.status.clinical_batch_ready", "CLINICAL BATCH READY: 99.5% H⁻ EXTRACTION & < 2 µSv/h ALARA VAULT!", "临床核药批次合格：99.5% 负氢引出且自屏蔽墙外 < 2 µSv/h！");

        // 2. Thorium FLiBe Molten-Salt Chemistry Console
        pair("e19.nucleolab.msr.btn_li7", "99.99% ⁷LiF", "99.99% ⁷LiF");
        pair("e19.nucleolab.msr.btn_redox", "UF₄/UF₃ Be", "Be 棒控氧化还原");
        pair("e19.nucleolab.msr.btn_sparge", "He Sparge", "在线吹氦除氙");
        pair("e19.nucleolab.msr.btn_pa233", "²³³Pa Tank", "²³³Pa 堆外衰变");
        pair("e19.nucleolab.msr.btn_run", "Run Salt Loop", "运行熔盐化学回路");
        pair("e19.nucleolab.msr.redox.oxidizing", "Redox: OXIDIZING (UF₄/UF₃ = 320 — Te Crack!)", "氧化还原：强氧化（320 — 碲晶间开裂！）");
        pair("e19.nucleolab.msr.redox.balanced_be", "Redox: BALANCED Be Rod (UF₄/UF₃ = 45)", "氧化还原：金属铍棒稳控（UF₄/UF₃ = 45）");
        pair("e19.nucleolab.msr.redox.over_reducing", "Redox: OVER-REDUCING (UF₄/UF₃ = 2.5 — U Plate!)", "氧化还原：过还原（2.5 — 金属铀析出！）");
        pair("e19.nucleolab.msr.xe_br", "Xe-135: −%s pcm · Th BR: %s", "氙毒 −%s pcm · 钍增殖比 %s");
        pair("e19.nucleolab.msr.corr_t", "Alloy Loss %s µm/a · T: %s Ci/d", "合金腐蚀 %s µm/年 · 产氚 %s Ci/日");
        pair("e19.nucleolab.msr.plot_sparge", "Post-Shutdown Xe-135 (Zero Iodine Pit!)", "停堆后 Xe-135 曲线（在线吹氦零碘坑！）");
        pair("e19.nucleolab.msr.plot_pit", "Post-Shutdown Xe-135 (9-Hr PWR Iodine Pit!)", "停堆后 Xe-135 曲线（未吹氦暴涨碘坑！）");
        pair("e19.nucleolab.msr.hint", "99.99% ⁷Li prevents ⁶Li tritium flooding; Be-rod redox (UF₄/UF₃≈45) protects Hastelloy-N from Tellurium; online He sparging removes Xe-135 continuously and external ²³³Pa decay breeds ²³³U!", "99.99% 富集 ⁷Li 杜绝 ⁶Li 产氚中毒；铍棒稳控 UF₄/UF₃≈45 保护哈氏合金免受碲腐蚀；吹氦实时排 Xe-135 彻底消灭碘坑，²³³Pa 堆外衰变保障 ²³³U 增殖！");
        pair("e19.nucleolab.status.li6_tritium_poison", "Natural Li (7.5% ⁶Li) Poisons Core & Floods Tritium! Enrich to 99.99% ⁷Li!", "天然锂含 7.5% ⁶Li 强烈吸中子并暴产氚！请改用 99.99% 富集 ⁷Li！");
        pair("e19.nucleolab.status.hastelloy_te_corrosion", "Too Oxidizing! Tellurium Cracks Hastelloy-N (185 µm/a)! Balance Be Redox!", "盐池过氧化！碲晶间攻击哈氏合金（185 µm/年）！请用铍棒控至均衡！");
        pair("e19.nucleolab.status.uranium_precipitation", "Over-Reduced! Metallic Uranium Precipitates on Walls! Balance Redox!", "盐池过还原！金属铀沉积管壁！请回调 UF₄/UF₃ 至安全窗口！");
        pair("e19.nucleolab.status.xenon_pit_active", "Xe-135 Builds to −2,850 pcm Iodine Pit! Enable Online He Sparging!", "未开启吹氦！Xe-135 累积至 −2,850 pcm 形成停堆碘坑！");
        pair("e19.nucleolab.status.pa233_parasitic_loss", "²³³Pa Captures Neutrons In-Core (BR < 1.0)! Route to External Holdup Tank!", "²³³Pa 在堆内误俘获中子损失增殖！请启用 27 天堆外衰变暂存罐！");
        pair("e19.nucleolab.status.flibe_loop_optimal", "FLiBe LOOP OPTIMAL: ZERO IODINE PIT, < 6 µm/a CORROSION & BR > 1.08!", "FLiBe 熔盐化学完美闭环：零碘坑、低腐蚀且钍增殖比 > 1.08！");

        // 3. Tokamak Tungsten Monoblock Divertor Console
        pair("e19.nucleolab.div.btn_gas", "Gas None/N₂/Ne", "辐射气 无/N₂/Ne");
        pair("e19.nucleolab.div.btn_rmp", "RMP ELM Coils", "RMP 抑 ELM 线圈");
        pair("e19.nucleolab.div.btn_water", "H₂O Monoblock", "高压水冷单块");
        pair("e19.nucleolab.div.btn_armor", "W-184 Armor", "钨-184 装甲");
        pair("e19.nucleolab.div.btn_run", "Fire SOL Pulse", "运行偏滤器排热");
        pair("e19.nucleolab.div.gas.none", "Exhaust: ATTACHED PLASMA (No Impurity Puff)", "排热态：附着等离子体（无杂质注入）");
        pair("e19.nucleolab.div.gas.nitrogen_n2", "Exhaust: N₂ Radiative Detachment (~78% Rad)", "排热态：氮气 N₂ 辐射脱靶（~78% 辐射）");
        pair("e19.nucleolab.div.gas.neon_ne", "Exhaust: Ne Radiative Detachment (~82% Rad)", "排热态：氖气 Ne 辐射脱靶（~82% 辐射）");
        pair("e19.nucleolab.div.flux", "Steady %s MW/m² · ELM %s MW/m²", "稳态 %s MW/m² · 峰值 ELM %s");
        pair("e19.nucleolab.div.temp_rad", "W-184 %s °C · Radiated %s%%", "钨靶温 %s °C · 辐射散热 %s%%");
        pair("e19.nucleolab.div.plot", "Target Heat Flux vs 10 MW/m² ITER Limit", "靶板热流分布 vs ITER 10 MW/m² 上限");
        pair("e19.nucleolab.div.hint", "Attached SOL plasma blasts ~20 MW/m² (hotter than a rocket nozzle!). N₂/Ne gas puffing radiates ~80% away as UV photons (detachment < 4 MW/m²), while RMP coils suppress Type-I ELMs!", "附着刮削层热流高达 ~20 MW/m²（超火箭喷口！）。注入 N₂/Ne 触发辐射脱靶将热流砍降至 < 4 MW/m²，RMP 线圈同步抑制 I 型 ELM 瞬态熔蚀！");
        pair("e19.nucleolab.status.cooling_burnout", "CuCrZr Cooling Off -> Monoblock Meltdown! Enable Water Cooling!", "高压水冷关闭导致单块熔毁！请开启偏滤器水冷循环！");
        pair("e19.nucleolab.status.armor_erosion", "Non-Tungsten Wall Erodes & Retains Tritium! Install W-184 Monoblocks!", "非钨壁面剧烈溅射侵蚀并滞留氚！请换装 3,422 °C 钨-184 单块装甲！");
        pair("e19.nucleolab.status.attached_overload", "ATTACHED >18 MW/m² EXCEEDS ITER 10 MW/m² LIMIT! Puff N₂ or Ne Gas!", "附着热流超 18 MW/m² 突破 ITER 上限！请注入 N₂/Ne 触发辐射脱靶！");
        pair("e19.nucleolab.status.type1_elm_damage", "Detached Steady, But Type-I ELMs Spike >35 MW/m²! Enable RMP Coils!", "稳态已脱靶但 I 型 ELM 瞬间暴冲 >35 MW/m²！请开启 RMP 磁扰动线圈！");
        pair("e19.nucleolab.status.detached_elm_free", "DETACHED & ELM-FREE: < 4 MW/m² ON W-184 MONOBLOCKS (ITER/EAST READY)!", "完全辐射脱靶且无 ELM：钨-184 靶板稳守 < 4 MW/m²（ITER/EAST 达标）！");

        // 10 New Visible Vanilla Achievements (120 -> EXACT 130 Achievements!)
        ach("hminus_stripper_cyclotron", "99.5% H⁻ Carbon-Foil Medical Cyclotron", "Produce a shielded ¹⁸F/⁶⁸Ga clinical batch in a 1:1 18 MeV H⁻ medical cyclotron with < 2 µSv/h outer vault dose!", "99.5% 负氢碳膜医用回旋加速器", "在 1:1 18 MeV 负氢回旋加速器完成低活化碳膜引出与 < 2 µSv/h 含硼自屏蔽产药！");
        ach("ac225_alpha_cyclotron", "²²⁶Ra(p,2n)²²⁵Ac Alpha Therapy Run", "Synthesize targeted alpha-therapy ²²⁵Ac safely inside a cooled, shielded medical cyclotron vault!", "²²⁶Ra(p,2n)²²⁵Ac 靶向 α 制药批次", "在全冷却自屏蔽回旋掩体内安全制备靶向 α 抗癌核素 ²²⁵Ac！");
        ach("msr_flibe_redox_master", "99.99% ⁷Li FLiBe & Hastelloy-N Redox", "Stabilize molten-salt UF₄/UF₃ redox with Beryllium & 99.99% enriched ⁷Li (unlocking core nuclide Li-7)!", "99.99% ⁷Li 熔盐氧化还原大师", "以金属铍棒与 99.99% 富集 ⁷Li 稳控 FLiBe 盐池护航哈氏合金-N（解锁 Li-7）！");
        ach("msr_xenon_sparging_zero_pit", "Zero Iodine Pit: Online Xe-135 He Sparging", "Combine continuous Helium sparging with external ²³³Pa decay holdup to eliminate the Xe-135 pit & reach BR > 1.05!", "彻底消灭碘坑：在线吹氦除氙与 ²³³Pa 暂存", "联动在线吹氦排 Xe-135 与 27 天 ²³³Pa 堆外衰变，实现零碘坑且钍增殖比 > 1.05！");
        ach("divertor_radiative_detachment", "Radiative Detachment: Taming 20 MW/m²", "Inject Nitrogen or Neon gas in a 1:1 tokamak divertor to slash 20 MW/m² exhaust below 4 MW/m² (unlocking W-184)!", "辐射脱靶：驯服 20 MW/m² 聚变排热", "在 1:1 偏滤器试验台注入 N₂/Ne 气体将 20 MW/m² 排热压低至 < 4 MW/m²（解锁 W-184）！");
        ach("rmp_elm_suppression_master", "RMP Coils: Type-I ELM Suppression", "Suppress violent Type-I ELM bursts with Resonant Magnetic Perturbation coils on W-184 monoblocks!", "RMP 线圈：全抑制 I 型边缘局域模", "启动共振磁扰动线圈全面抑制 I 型 ELM 瞬态热脉冲，守护钨-184 装甲！");
        ach("alara_wrist_dosimeter", "Personal ALARA Wristwatch Auditor", "Use the Digital ALARA Wristwatch Dosimeter to audit live ambient dose rate and ICRP annual safety budgets!", "随身 ALARA 剂量腕表稽核员", "佩戴并右键读取《数字式 ALARA 个人剂量腕表》，核查实时剂量率与 ICRP 年限值！");
        ach("nuclide_cartographer_72", "Grand Master of All 72 Core Nuclides!", "Discover all 72 core nuclides including FLiBe carrier Li-7 and fusion armor W-184!", "72 核心核素全谱系总师！", "集齐涵盖熔盐载体 ⁷Li 与偏滤器装甲 ¹⁸⁴W 在内的全部 72 种核心核素！");
        ach("monumental_33_architect", "Architect of 33 Monuments", "Use the Scale Inspector to verify 33 different complete monument designs.", "33 座大型装置建筑师", "用比例巡检仪验收 33 种不同的完整大型装置。");
        ach("engineering_supreme_116", "NucleoLab 19.0 Engineering Laureate (21 Stages / 130 Achievements!)", "Complete ALL 116 guided experiments across 21 stages AND all 72 core nuclides!", "核理视界 21 期 130 成就核工程终极桂冠！", "通关全部 21 期 116 项引导实验与 72 种核心核素，加冕 130 项成就最高荣誉！");

        // 2 New Core Nuclides (70 -> 72!) + Stage 21 Label
        pair("guide.nucleolab.nuclide.li7", "Lithium-7 · Stable (92.5% nat) · 99.99%-Enriched FLiBe Molten-Salt Carrier (Tiny 0.045 b Capture)", "锂-7 · 稳定核 · 99.99% 富集用于钍基熔盐堆 FLiBe 载盐（极低中子俘获截面 0.045 b）");
        pair("guide.nucleolab.nuclide.w184", "Tungsten-184 · Stable · 3,422 °C Highest-Melting Plasma-Facing Armor for ITER & EAST Divertors", "钨-184 · 稳定核 · 3,422 °C 超高熔点 ITER / EAST 托卡马克偏滤器第一壁单块装甲");
        pair("guide.nucleolab.stage21", "S21", "二十一期");

        // Stage 21 Experiments (exp_113..exp_116 -> 116 TOTAL across 21 STAGES!)
        exp("exp_113_medical_cyclotron_hminus", "med_cyc_19",
                "18 MeV H⁻ Medical Cyclotron Vault", "18 MeV 负氢医用同位素回旋掩体",
                "Run both an ¹⁸F FDG and a ²²⁵Ac targeted-alpha clinical batch with 99.5% H⁻ stripper extraction and < 2 µSv/h vault ALARA!",
                "在 1:1 自屏蔽负氢回旋加速器中以 99.5% 碳膜引出与 < 2 µSv/h 安全屏蔽完成 ¹⁸F 与 ²²⁵Ac 双批次生产！",
                "Visit /nucleolab engineering_frontier_hall Left Wing: keep H⁻ Stripper + He/H₂O Cooling + Vault Shield ON, run ¹⁸F FDG, then switch to ²²⁵Ac Alpha and run!",
                "前往 /nucleolab engineering_frontier_hall 左翼：开启碳剥离膜 + 氦水双冷 + 含硼屏蔽门，先产 ¹⁸F FDG 再切至 ²²⁵Ac 靶向 α 完成双批！",
                "Carbon stripper foils extract nearly 100% of H⁻ beam without activating the magnet, powering global PET/CT and alpha-therapy supply!",
                "碳剥离膜近乎 100% 引出负氢束流且大幅降低机体内活化，支撑全球临床 PET/CT 与靶向 α 抗癌核药供应！",
                "Hospital H⁻ Cyclotrons: Stripper Foils, Saturation Yield & Self-Shielding", "医院负氢回旋加速器：剥离膜引出、饱和产额与自屏蔽",
                "Modern hospital PET cyclotrons accelerate negative H⁻ ions to 18 MeV. Passing the beam through a micron-thin carbon foil strips both electrons (H⁻ → H⁺ + 2e⁻), reversing curvature so 99.5% exits cleanly into ¹⁸O-water or ²²⁶Ra targets. Activity grows as A(t) = I·Y_sat·(1−e^-λt), while sliding borated-concrete shields cut exterior dose below 2 µSv/h!",
                "现代医用回旋加速器加速负氢离子至 18 MeV，经微米级碳膜剥离双电子瞬间反向弯出（引出率 99.5%），精准轰击 ¹⁸O 富集水靶或 ²²⁶Ra 靶；活度遵循 (1−e^-λt) 饱和规律，含硼自屏蔽将墙外剂量压至 2 µSv/h 以下！",
                "Wear the Digital ALARA Wristwatch from the center barrel to monitor real-time µSv/h and ICRP annual limits!",
                "从中央补给桶取出《数字式 ALARA 个人剂量腕表》，随时核验实测环境剂量率与 ICRP 安全裕度！");
        exp("exp_114_msr_flibe_redox_sparging", "msr_chem_19",
                "FLiBe Redox & Online Xe-135 Sparging", "FLiBe 熔盐化学、除氙与 ²³³Pa 暂存",
                "Optimize 99.99% ⁷Li FLiBe redox (UF₄/UF₃=45), eliminate the Xe-135 Iodine Pit via He sparging, and breed ²³³U (unlocking Li-7)!",
                "稳控 99.99% ⁷Li 熔盐氧化还原、在线吹氦消灭 Xe-135 碘坑并借 ²³³Pa 堆外衰变实现钍增殖（解锁 Li-7）！",
                "At /nucleolab engineering_frontier_hall Center Wing: enable 99.99% ⁷LiF + Balanced Be Redox + Online He Sparging + ²³³Pa Holdup Tank, then click Run Salt Loop!",
                "前往 /nucleolab engineering_frontier_hall 中区：启用 99.99% ⁷LiF + 金属铍棒均衡氧化还原 + 在线吹氦除氙 + ²³³Pa 暂存罐，点击运行熔盐化学回路！",
                "Liquid fuel lets molten-salt reactors strip gaseous Xe-135 continuously — eliminating the 9-hour PWR iodine pit while protecting Hastelloy-N!",
                "液态熔盐燃料允许连续吹氦剥离气态 Xe-135——彻底消除压水堆 9 小时碘坑，同时保护哈氏合金-N 免受碲脆化！",
                "Molten-Salt Chemical Engineering: ⁷Li FLiBe, Redox Potential & Online Processing", "熔盐堆化学工程：⁷Li 富集、氧化还原电位与在线除氙",
                "Running a thorium MSR cleanly is as much chemistry as neutronics: natural lithium's 7.5% ⁶Li must be enriched to 99.99% ⁷Li to prevent neutron poisoning and huge tritium production. Contacting salt with Beryllium metal holds UF₄/UF₃ near 45 so Tellurium cannot crack Hastelloy-N walls, Helium bubbles strip Xe-135 in ~40 s, and a 27-day external holdup lets ²³³Pa decay into fissile ²³³U!",
                "钍基熔盐堆的核心魅力在于化学工程与中子物理深度耦合：必须富集 99.99% ⁷Li 避免 ⁶Li 中毒产氚；借金属铍棒将 UF₄/UF₃ 稳控在 ~45 防止碲腐蚀哈氏合金-N；在线氦微泡 40 秒剥离 Xe-135 根除碘坑，并让 ²³³Pa 在堆外安然衰变为 ²³³U！",
                "Toggle He Sparging OFF briefly to watch the 9-hour −2,850 pcm PWR Iodine Pit reappear on the plot!",
                "试着短暂关闭在线吹氦，亲眼对比 −2,850 pcm 的压水堆 9 小时碘坑曲线立刻重现！");
        exp("exp_115_divertor_detachment_elm", "divertor_19",
                "W-184 Divertor Detachment & RMP ELMs", "钨-184 偏滤器辐射脱靶与 ELM 抑制",
                "Tame 20 MW/m² tokamak exhaust below 4 MW/m² via N₂/Ne radiative detachment AND suppress Type-I ELMs with RMP coils (unlocking W-184)!",
                "通过 N₂/Ne 辐射脱靶将 20 MW/m² 托卡马克排热降至 < 4 MW/m²，并开启 RMP 线圈抑制 I 型 ELM（解锁 W-184）！",
                "At /nucleolab engineering_frontier_hall Right Wing: enable N₂/Ne Gas Puffing + RMP ELM Coils + Water Cooling + W-184 Armor, then fire the SOL exhaust pulse!",
                "前往 /nucleolab engineering_frontier_hall 右翼：启用 N₂/Ne 辐射气 + RMP 抑 ELM 线圈 + 高压水冷 + 钨-184 装甲，点击运行偏滤器排热！",
                "Radiative plasma detachment + RMP coils turn an un-survivable rocket-nozzle exhaust into a steady < 4 MW/m² cushion over W-184 monoblocks!",
                "辐射脱靶与 RMP 线圈将堪比火箭喷口的极端排热驯服为 < 4 MW/m² 温和缓冲层，守护 3,422 °C 钨-184 单块装甲！",
                "Fusion's Toughest Wall: ITER/EAST Tungsten Monoblocks, Detachment & ELMs", "聚变最严酷边界：ITER/EAST 钨单块、辐射脱靶与 ELM 控制",
                "In burning tokamaks like ITER and EAST, magnetic field lines channel megawatts of exhaust onto narrow divertor strike points (>20 MW/m² steady, >45 MW/m² during Type-I ELM bursts). Puffing trace Nitrogen or Neon radiates ~80% of heat isotropically before the target (detachment), while Resonant Magnetic Perturbation (RMP) coils eliminate violent ELMs — protecting water-cooled W-184 monoblocks!",
                "在 ITER 与 EAST 东方超环中，刮削层磁力线将兆瓦级排热聚焦于狭窄偏滤器打击点（稳态超 20 MW/m²，I 型 ELM 脉冲超 45 MW/m²）。微量注入氮/氖气触发辐射脱靶散去 ~80% 能量，RMP 线圈同步抚平 ELM 暴冲，确保水冷钨-184 单块长脉冲完好无损！",
                "Unlocking Li-7 and W-184 completes all 72 core nuclides in NucleoLab 19.0!",
                "解锁 ⁷Li 与 ¹⁸⁴W 后，你将点亮《核理视界 19.0》全部 72 种核心核素！");
        exp("exp_116_engineering_frontier_mastery", "eng_hall_19",
                "21-Stage · 130-Achievement Engineering Crown!", "二十一期 · 130 成就核工程终极桂冠！",
                "Complete Cyclotron (113), FLiBe MSR Chemistry (114), and W-184 Divertor (115) to conquer ALL 21 Stages (116 Experiments)!",
                "通关医用负氢回旋（113）、FLiBe 熔盐化学（114）与钨-184 偏滤器（115），圆满加冕 21 期 116 实验与 130 成就！",
                "Complete Experiments 113, 114, and 115 inside /nucleolab engineering_frontier_hall and inspect any 1:1 Engineering Frontier Monument!",
                "在 /nucleolab engineering_frontier_hall 完成实验 113、114、115，并用 1:1 比例巡检仪验收任意核工程前沿巨型装置！",
                "21 STAGES · 116 GUIDED EXPERIMENTS · 130 ACHIEVEMENTS · 100 QUIZ QUESTIONS · 72 CORE NUCLIDES · 33 TRUE 1:1 MONUMENTS!",
                "21 期全景工程 · 116 项引导实验 · 130 枚原版成就 · 100 道考题 · 72 核心核素 · 33 座 1:1 巨型实景 —— 登顶巅峰！",
                "Where Nuclear Physics Meets Real Engineering: From Hospital PET to ITER Walls", "当核物理走入硬核工程：从医院回旋掩体到聚变第一壁",
                "Real nuclear facilities succeed only when physics, materials, radiochemistry, and ALARA safety work in concert: carbon stripper foils save hospital cyclotrons from self-activation, Beryllium redox chemistry saves molten-salt alloys, and impurity detachment saves fusion tungsten armor. You have mastered all 21 stages of NucleoLab!",
                "真正的核工程奇迹属于物理、材料、放化与 ALARA 防护的精密协奏：碳剥离膜令医用回旋免于内活化，铍棒氧化还原护航哈氏合金熔盐回路，辐射脱靶守护聚变钨第一壁。恭喜通关《核理视界》全部 21 期宏伟工程长卷！",
                "Browse Pages 13–18 of the Lab Notebook Blueprints to revisit all 33 true 1:1 monuments anytime!",
                "随时翻阅《实验手札》蓝图第 13–18 页，即可一键重温全部 33 座 1:1 真实比例大科学装置！");

        // Commands
        pair("command.nucleolab.engineering_frontier_hall",
                "Walkable 31×11×17 Nuclear Engineering Frontier Hall built! Explore 1:1 18 MeV H⁻ Medical Cyclotron Vault (left), 1:1 FLiBe Molten-Salt Chemistry Loop + 24-Mode Trophy & ALARA Wristwatch Barrel (center), and 1:1 W-184 Tokamak Divertor Testbed (right) at %s, %s, %s.",
                "31×11×17 核工程前沿科技大厅已建成！左翼 1:1 18 MeV 负氢医用回旋掩体、中区 1:1 FLiBe 熔盐化学除氙回路与 24 态奖杯/ALARA 腕表桶、右翼 1:1 钨-184 偏滤器脱靶试验台，中心位于 %s，%s，%s！");
        pair("command.nucleolab.demo_medical_cyclotron_1to1", "Walkable 1:1 11×9×11 18 MeV H⁻ Self-Shielded Medical Cyclotron Vault built at %s, %s, %s!", "1:1（11×9×11）18 MeV 负氢自屏蔽医用回旋加速器掩体已建于 %s，%s，%s！");
        pair("command.nucleolab.demo_msr_chemistry_1to1", "Walkable 1:1 11×9×11 Thorium FLiBe Redox & Xe-135 Sparging Loop built at %s, %s, %s!", "1:1（11×9×11）钍基 FLiBe 熔盐氧化还原与吹氦除氙回路已建于 %s，%s，%s！");
        pair("command.nucleolab.demo_divertor_1to1", "Classroom divertor at %s, %s, %s. Compare three cutaways with the 3.5 m cassette in /nucleolab scale divertor_testbed.", "课堂偏滤器位于 %s，%s，%s。三盒剖面前后排列。3.5 米盒体并排展台见 /nucleolab scale divertor_testbed。");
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
