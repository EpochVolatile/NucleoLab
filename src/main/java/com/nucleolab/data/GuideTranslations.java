package com.nucleolab.data;

/** All notebook text is emitted into the same two language files as the rest of the mod. */
final class GuideTranslations {
    @FunctionalInterface
    interface Translation {
        void add(String key, String english, String chinese);
    }

    private final Translation out;

    GuideTranslations(Translation out) {
        this.out = out;
    }

    private void pair(String key, String english, String chinese) {
        out.add("guide.nucleolab." + key, english, chinese);
    }

    void generate() {
        pair("plan.back", "Back", "返回");
        pair("plan.layer", "Layer %s/%s   Y %s", "第 %s/%s 层   Y %s");
        pair("plan.list", "Materials    layer / total", "材料清单      本层 / 总计");
        pair("plan.origin", "↑ Forward   + Console   ·   Y relative to console", "↑ 建造方向   + 控制台   ·   Y 相对控制台");
        pair("plan.legend", "Gold: required   Gray: optional", "金色必需   灰色可选");
        pair("plan.cell", "%s   Right %s   Forward %s   Y %s", "%s   向右 %s   向前 %s   高 %s");
        pair("plan.open", "Select a card to view layers", "点击卡片查看分层图");
        pair("sm.tier", "First tier  %s GeV · %s FE", "最低能档  %s GeV · %s FE");
        pair("tab.standard_model", "Standard Model", "标准模型");
        pair("tab.reactor_atlas", "Reactor Atlas", "堆型图谱");
        pair("stage4", "Stage 4", "第四阶段");
        pair("atlas.progress", "Recorded  %s / %s  (All Live)", "已记录  %s / %s（全堆型实装）");
        pair("atlas.col_thermal", "Thermal Spectrum", "热中子谱");
        pair("atlas.col_fast", "Fast Spectrum", "快中子谱");
        pair("atlas.legend_gif", "GIF Gen-IV", "四代堆参考");
        pair("atlas.legend_live", "Recorded", "已运行记录");
        pair("atlas.legend_part2", "Buildable", "全部可搭建");
        pair("atlas.recorded", "Recorded", "已运行");
        pair("atlas.live", "Live", "可搭建");
        pair("atlas.part2", "Part 2", "二期");
        pair("atlas.ref", "Reference: %s", "代表堆型：%s");
        pair("atlas.short.pwr", "PWR", "压水堆 PWR");
        pair("atlas.short.smr_integral", "SMR", "一体化小堆 SMR");
        pair("atlas.short.bwr", "BWR", "沸水堆 BWR");
        pair("atlas.short.phwr", "PHWR", "重水堆 PHWR");
        pair("atlas.short.magnox_agr", "Magnox/AGR", "气冷石墨堆");
        pair("atlas.short.vhtr", "VHTR", "气冷堆 VHTR");
        pair("atlas.short.rbmk", "RBMK", "石墨水冷 RBMK");
        pair("atlas.short.msr_thermal", "TMSR", "热谱熔盐堆");
        pair("atlas.short.scwr", "SCWR", "超临界水堆");
        pair("atlas.short.msr_fast", "MSFR", "快谱熔盐堆");
        pair("atlas.short.sfr", "SFR", "钠冷快堆 SFR");
        pair("atlas.short.lfr", "LFR", "铅冷快堆 LFR");
        pair("atlas.short.gfr", "GFR", "气冷快堆 GFR");
        pair("atlas.axes.pwr", "Light water · 15.5 MPa · Dual loop · LEU", "轻水慢化冷却 · 15.5 MPa · 双回路 · 低浓铀");
        pair("atlas.desc.pwr", "Pressurized water stays liquid inside the vessel (subcooled by the pressurizer) and boils clean secondary steam inside a tall U-tube steam generator.", "加压轻水同时做慢化剂与冷却剂，靠稳压器维持 15.5 MPa 使堆内不沸腾；热量经 U 型管蒸汽发生器传给洁净二回路驱动巨型汽轮机。");
        pair("atlas.safety.pwr", "Dominant global fleet (Hualong One, AP1000). Strong negative void/moderator feedback and a clean, non-radioactive turbine hall.", "全球商用主力（华龙一号、AP1000）。负慢化剂温度系数提供自稳性，二回路汽轮机间保持洁净无放射。");
        pair("atlas.axes.smr_integral", "Integral vessel · Internal SG & Pzr · Natural circulation", "一体化压力容器 · 内置蒸汽发生器与稳压器 · 自然循环");
        pair("atlas.desc.smr_integral", "Places the steam generator and pressurizer dome directly inside a tall, slender 5x13x5 factory-built vessel (ACP100 Linglong One / NuScale), eliminating large external primary coolant pipes.", "把蒸汽发生器与稳压器直接整合进修长型 5×13×5 一体化压力容器（玲龙一号 / NuScale），彻底取消粗大外部主管道。");
        pair("atlas.safety.smr_integral", "Eliminates large-break LOCA pipe ruptures by design and cools the core via passive natural circulation with clean secondary steam.", "从结构上消除大破口失水事故，并可依靠非能动自然循环冷却堆芯，直接输出洁净二回路蒸汽。");
        pair("atlas.axes.magnox_agr", "Graphite · CO₂ gas · Natural U (Magnox) / LEU (AGR)", "大型石墨堆芯 · 二氧化碳气冷 · 天然铀(Magnox)/低浓铀(AGR)");
        pair("atlas.desc.magnox_agr", "Britain's iconic gas-cooled graphite fleet: massive concrete vessels using pressurized CO₂ (2.4–4.0 MPa). Magnox ran on natural uranium (~670 K), while AGR used LEU steel cladding (~900 K).", "英国标志性二氧化碳气冷石墨堆：庞大预应力混凝土容器内以 2.4–4.0 MPa CO₂ 冷却。Magnox 烧天然铀（约 670 K），AGR 改用低浓铀不锈钢包壳（约 900 K）。");
        pair("atlas.safety.magnox_agr", "Supports online refueling like CANDU, but Boudouard graphite-CO₂ corrosion caps temperature below 1040 K—explaining why VHTR switched to inert helium!", "与重水堆一样支持在线换料，但高温下 CO₂ 与石墨发生布多尔腐蚀反应使温度受限，这正是现代 VHTR 改用惰性氦气的原因！");
        pair("atlas.axes.bwr", "Boiling water · 7.0 MPa · Direct single cycle · LEU", "轻水慢化冷却 · 7.0 MPa · 直接单回路 · 低浓铀");
        pair("atlas.desc.bwr", "Water boils directly inside the reactor core, feeding steam straight to the turbine with no steam generator. Changing pump speed controls void fraction and power.", "轻水在堆芯直接沸腾产蒸汽并直通汽轮机，省去蒸汽发生器与稳压器；调节主泵流量可改变堆芯空泡率以调节功率。");
        pair("atlas.safety.bwr", "Direct steam carries 7-second N-16 gamma into the turbine hall during operation, which vanishes within minutes after SCRAM.", "运行时直排蒸汽把半衰期 7 秒的 N-16 高能 γ 带入汽轮机间，停堆数分钟后即迅速衰减归零。");
        pair("atlas.axes.phwr", "Heavy water D₂O · Natural uranium · Online refueling", "重水慢化冷却 · 天然铀 · 在线不停堆换料");
        pair("atlas.desc.phwr", "Heavy water absorbs far fewer neutrons than light water, allowing unenriched natural uranium (0.72% U-235) to reach criticality in pressure-tube channels.", "重水对中子的寄生吸收极低，可直接燃烧天然铀（0.72% U-235），压力管式结构支持运行中在线换料。");
        pair("atlas.safety.phwr", "Attach an Online Refueling Gantry to refresh natural uranium fuel at full power without shutting down!", "给压力容器装上“在线换料机接口”即可在满功率运行时直接在线换料，无需停堆！");
        pair("atlas.axes.vhtr", "Graphite · Helium gas · TRISO pebbles · GIF Gen-IV", "石墨慢化 · 高压氦气冷却 · TRISO 球床 · 四代堆");
        pair("atlas.desc.vhtr", "Chemically inert helium cools ceramic-coated TRISO fuel particles up to 950–1200 K, enabling high-efficiency power and industrial hydrogen/process heat.", "惰性氦气冷却耐高温陶瓷包覆 TRISO 燃料球，出口温度可达 750–950 °C，适合高效发电与工业高温供热制氢。");
        pair("atlas.safety.vhtr", "TRISO ceramic coatings tolerate up to 1520 K; connect a Process Heat Reformer to synthesize clean H₂ cells above 850 K!", "TRISO 陶瓷颗粒耐温高达 1520 K；接入高温制氢重整塔即可在 >850 K 下同步产出核能氢罐 (H₂)！");
        pair("atlas.axes.rbmk", "Graphite moderator · Boiling water coolant · Historical", "石墨慢化 · 轻水冷却 · 历史警示堆型");
        pair("atlas.desc.rbmk", "Decoupling graphite moderation from boiling water cooling means steam voids remove neutron absorption while graphite keeps moderating, producing a positive void coefficient.", "石墨负责慢化、沸水只作冷却：一旦堆芯起泡失水，水对中子的吸收减少而慢化仍在，导致正空泡系数。");
        pair("atlas.safety.rbmk", "Interlock-protected safety lesson: lowering coolant flow spikes void reactivity until automatic SCRAM catches the excursion cleanly.", "受安全联锁保护的物理教学堆：降低主泵流量会引发正空泡功率攀升，并由安全联锁自动 SCRAM 稳妥截停。");
        pair("atlas.axes.msr_thermal", "Graphite · Molten fluoride salt · 0.1 MPa · Th–U · Gen-IV", "石墨慢化 · 氟化熔盐 · 0.1 MPa 常压 · 钍铀循环 · 四代堆");
        pair("atlas.desc.msr_thermal", "Liquid fluoride salt dissolves thorium and fissile U-233 fuel at atmospheric pressure, eliminating high-pressure steam-explosion risks inside the vessel.", "液态氟化熔盐同时做燃料载体与冷却剂，在 0.1 MPa 常压下运行，高温输出且彻底消除容器内高压水蒸气风险。");
        pair("atlas.safety.msr_thermal", "Overheating or power loss melts the bottom freeze plug so fuel salt drains by gravity into a wide underground subcritical tank (k = 0).", "超温或断电时底部冷冻塞自动融化，液态熔盐靠重力排入地下宽平排盐池，中子漏失自然终止链式反应。");
        pair("atlas.axes.msr_fast", "No moderator · Fast molten salt · Th–U breeder · Gen-IV", "无慢化剂 · 快谱液态熔盐 · 钍铀增殖 · 四代堆");
        pair("atlas.desc.msr_fast", "Removing graphite columns shifts the molten salt core into a fast neutron spectrum, improving Th-232 → Pa-233 → U-233 breeding and burning long-lived actinides.", "移除堆芯石墨柱即可把熔盐堆切为快中子谱，提高 Th-232 → Pa-233 → U-233 增殖比并高效焚烧长寿命锕系核素。");
        pair("atlas.safety.msr_fast", "Combines fast-spectrum breeding with atmospheric-pressure molten salt and passive gravity freeze-plug drainage.", "兼顾快谱增殖能力、常压液态盐运行与底部冷冻塞非能动排盐安全特性。");
        pair("atlas.axes.sfr", "No moderator · Liquid Na · 3 loops · Pu-239 breeder · Gen-IV", "无慢化剂 · 液态金属钠 · 三回路 · 钚增殖 · 四代堆");
        pair("atlas.desc.sfr", "Unmoderated fast neutrons in MOX fuel breed more Pu-239 in fertile U-238 blankets than they consume (BR > 1), while minimizing Xe-135 poisoning.", "不设慢化剂保持快中子谱，在易转换包层中将 U-238 增殖为 Pu-239（增殖比 > 1），且几乎不受热谱氙中毒困扰。");
        pair("atlas.safety.sfr", "Because sodium reacts vigorously with water, an Intermediate Sodium Heat Exchanger MUST isolate radioactive primary sodium from the steam generator.", "由于钠遇水剧烈反应，必须用中间热交换器建立三回路隔离放射性一回路钠与水蒸汽发生器。");
        pair("atlas.axes.lfr", "No moderator · Lead-bismuth · Chemically inert · Gen-IV", "无慢化剂 · 液态铅铋 · 化学惰性 · 四代堆");
        pair("atlas.desc.lfr", "Liquid lead or lead-bismuth eutectic provides fast-spectrum cooling with high boiling point (~1943 K) and zero exothermic reaction with air or water.", "液态铅或铅铋合金沸点高达 1670 °C 且不与水或空气剧烈反应，兼顾快谱增殖与固有安全，但需防高熔点凝固。");
        pair("atlas.safety.lfr", "Chemically inert with water (no Intermediate HX needed!), but requires a Lead-Bismuth Freeze-Protection Heater on the primary loop.", "铅铋与水不发生剧烈反应（无需中间热交换器！），但需在一回路安装防凝固电伴热机组防止液态铅铋凝固。");
        pair("atlas.axes.gfr", "No moderator · High-pressure He · Fast breeder · Gen-IV", "无慢化剂 · 高压氦气 · 气冷快堆 · 四代堆");
        pair("atlas.desc.gfr", "Combines fast-neutron breeding and actinide burning with optically transparent, single-phase helium gas cooling and direct Brayton/Rankine power conversion.", "将快中子增殖能力与单相透明惰性氦气冷却结合，可配合高温高效动力循环，挑战在于高功率密度余热排出。");
        pair("atlas.safety.gfr", "Operates unmoderated with MOX + blanket for BR > 1 while simultaneously delivering >950 K helium to a Process Heat Reformer.", "无慢化剂搭配 MOX 与增殖包层实现 BR > 1，同时提供 >950 K 高温氦气驱动重整塔制氢。");
        pair("atlas.axes.scwr", "Supercritical H₂O · 25 MPa · No phase boundary · Gen-IV", "超临界水 · 25 MPa · 无沸腾相变 · 四代堆");
        pair("atlas.desc.scwr", "Above water's critical point (22.1 MPa, 647 K), water transitions smoothly from dense fluid to hot steam without boiling bubbles, pushing Rankine efficiency past 44%.", "在超过水临界点（22.1 MPa、374 °C）的 25 MPa 下，水直接从高密流体平滑过渡为高温蒸汽，无汽液分界面，热效率超 44%。");
        pair("atlas.safety.scwr", "Requires a 25 MPa Pressurizer and drives a direct once-through supercritical turbine with zero boiling void and no steam generator!", "需配备 25 MPa 稳压器，省去蒸汽发生器直接驱动超临界汽轮机，堆内全程零沸腾空泡且热效率最高！");
        pair("exp_18_pwr_secondary_loop.title", "Giant PWR station", "巨型压水堆电站");
        pair("exp_18_pwr_secondary_loop.goal", "Observe a monumental PWR driving a giant rotating turbine at >12 MPa with zero boiling.", "观察巨型压水堆在 >12 MPa 下无沸腾运行，并经二回路驱动巨型汽轮机发电。");
        pair("exp_18_pwr_secondary_loop.steps", "Build a 7x11x7 LEU+water vessel with roof CRDMs, pump, pressurizer, steam generator, 5x5x15 turbine and 15x21x15 cooling tower—or run /nucleolab demo pwr_plant—and inspect the reactor console.", "建造 7×11×7 压水堆、堆顶 CRDM、主泵、稳压器、蒸汽发生器、5×5×15 汽轮机与 15×21×15 冷却塔（或执行 /nucleolab demo pwr_plant），打开主控台观察。");
        pair("exp_18_pwr_secondary_loop.result", "Check the turbine hall and cooling tower with a Geiger counter: both stay clean because the steam generator isolates primary water.", "用盖革计数器测量汽轮机与冷却塔：因蒸汽发生器隔离一回路，二回路与冷却塔白雾均为零放射。");
        pair("exp_19_bwr_direct_cycle.title", "Direct BWR & N-16", "直接沸水堆与 N-16");
        pair("exp_19_bwr_direct_cycle.goal", "Observe a boiling-water core feeding direct steam to a giant turbine with live N-16 gamma.", "观察堆芯直接沸腾并直驱巨型汽轮机的沸水堆，确认汽轮机间存在短寿命 N-16 γ 辐射。");
        pair("exp_19_bwr_direct_cycle.steps", "Connect a BWR vessel directly to a 5x5x15 turbine (no steam generator), or run /nucleolab demo bwr_plant. Inspect the console and turbine, then measure gamma nearby.", "将沸水堆不经蒸汽发生器直接接至 5×5×15 汽轮机（或执行 /nucleolab demo bwr_plant），查看控制台与汽轮机并测 γ 读数。");
        pair("exp_19_bwr_direct_cycle.result", "Press SCRAM and watch the 7-second N-16 turbine radiation drop away rapidly.", "按下紧急停堆，观察半衰期仅 7 秒的 N-16 辐射如何迅速归零。");
        pair("exp_20_msr_freeze_plug.title", "Passive freeze plug", "熔盐堆冷冻塞排盐");
        pair("exp_20_msr_freeze_plug.goal", "Trigger the cryogenic freeze plug on a Thorium MSR and drain fuel salt to k = 0.", "在钍基熔盐堆上触发底部冷冻塞，使液态燃料盐靠重力排入地下排盐池并降至 k = 0。");
        pair("exp_20_msr_freeze_plug.steps", "Run /nucleolab demo msr_plant (or build a thorium salt core over freeze plugs and a 7x4x7 drain tank). Open the console and click Freeze Drain, then inspect the underground hall.", "执行 /nucleolab demo msr_plant（或在冷冻塞与 7×4×7 地下排盐池上建造熔盐堆）。在主控台点击“冷冻塞排盐”并参观地下排盐厅。");
        pair("exp_20_msr_freeze_plug.result", "Try removing the vessel's graphite columns and restarting to convert Thermal TMSR into a Fast MSFR!", "试着拆掉容器内的石墨柱再复位重启，即可亲眼看到热谱熔盐堆切换为快谱熔盐堆 (MSFR)！");
        pair("exp_21_sfr_fast_breeder.title", "Fast sodium breeder", "钠冷快堆增殖");
        pair("exp_21_sfr_fast_breeder.goal", "Operate a 3-loop unmoderated SFR with an Intermediate Sodium HX and breeding ratio > 1.", "运行无慢化剂、配备中间钠热交换器的三回路钠冷快堆，实现增殖比 BR > 1。");
        pair("exp_21_sfr_fast_breeder.steps", "Run /nucleolab demo sfr_plant (or build a MOX + fertile blanket core with Liquid Na, Intermediate HX and Steam Generator). Inspect the console while Pu-239 breeds.", "执行 /nucleolab demo sfr_plant（或用 MOX、增殖包层、液态钠、中间热交换器与蒸汽发生器自建），查看增殖比与增殖进度。");
        pair("exp_21_sfr_fast_breeder.result", "Notice how fast neutrons eliminate thermal Xe-135 poisoning and allow Pu-239 breeding in the outer blanket.", "注意快中子谱几乎不受热谱氙中毒影响，且能在外围包层持续把 U-238 增殖为 Pu-239。");
        pair("article.pwr_bwr.title", "PWR vs BWR loops", "压水堆与沸水堆回路");
        pair("article.pwr_bwr.body", "Both PWR and BWR use light water as moderator and coolant. A PWR keeps the core at 15.5 MPa using a pressurizer so water never boils inside the vessel, transferring heat to a clean secondary loop through a tall steam generator. The condenser removes heat from exhaust steam. Sites may reject that heat through cooling towers or nearby water.", "压水堆与沸水堆同属轻水热中子堆。压水堆靠稳压器维持 15.5 MPa 高压使堆内不沸腾，通过高大蒸汽发生器将热量传给洁净二回路。汽轮机乏汽在凝汽器内凝结，余热可以通过冷却塔或场址附近水体排出。");
        pair("article.pwr_bwr.note", "Reactor taxonomy has orthogonal axes: Neutron Spectrum (thermal vs fast) is independent of Coolant/Fuel form (PWR, BWR, MSR, SFR).", "核反应堆分类存在多个独立维度：按中子能谱分为热堆与快堆，按冷却与燃料形式分为压水堆、沸水堆、熔盐堆、钠冷快堆等，二者并非同一维度。");
        pair("article.bwr_n16.title", "Direct steam & N-16", "直接循环与氮-16");
        pair("article.bwr_n16.body", "In a BWR, boiling happens inside the core at ~7.0 MPa and steam drives the giant turbine directly. Fast fission neutrons trigger O-16(n,p)N-16 in water. Because N-16 has a 7.13-second half-life and emits 6.13 MeV gamma rays, BWR turbine halls are shielded while running.", "沸水堆在约 7.0 MPa 下让堆芯轻水直接沸腾驱动汽轮机。快中子活化水中的氧-16 生成半衰期仅 7.13 秒的氮-16，放出 6.13 MeV γ 射线，因此沸水堆汽轮机间在运行时需要屏蔽防护。");
        pair("article.bwr_n16.note", "Short half-life means rapid clearance: within a few minutes of SCRAM, N-16 decays completely to stable O-16.", "半衰期极短意味着停堆后迅速消退：紧急停堆几分钟内，氮-16 就会完全衰变为稳定的氧-16。");
        pair("article.thorium_msr.title", "Thorium molten salt", "钍基熔盐与冷冻塞");
        pair("article.thorium_msr.body", "Thorium-232 is fertile rather than fissile: neutron capture converts Th-232 → Th-233 → Pa-233 (27 d) → fissile U-233. Dissolving fuel directly in atmospheric-pressure fluoride salt lets MSRs operate hot without thick high-pressure vessels—and run either thermal (with graphite) or fast (without graphite).", "钍-232 本身不可直接裂变，需俘获中子经钍-233、镤-233（27 天）衰变为易裂变的铀-233。将燃料直接溶入常压氟化熔盐中，既可高温输出又免除高压壳体；增减石墨柱即可在热谱与快谱熔盐堆间切换。");
        pair("article.thorium_msr.note", "A cooled salt plug at the vessel bottom acts as a passive fuse: if power fails or temperature exceeds limits, the plug melts and gravity drains the core into a subcritical tank.", "堆底冷冻塞就像非能动保险丝：一旦超温或断电，冷冻塞自然融化，液态燃料盐靠重力排入地下宽平排盐池自动停堆。");
        pair("article.fast_sfr.title", "Fast breeders & Na", "快堆增殖与三回路钠");
        pair("article.fast_sfr.body", "Without a moderator, fission neutrons stay fast (~0.1–2 MeV). At fast energies Pu-239 yields more neutrons per absorption, leaving enough surplus neutrons to convert surrounding U-238 blankets into new Pu-239 (BR > 1). Liquid sodium cools the compact core without slowing neutrons.", "撤去慢化剂后裂变中子保持高能快谱，Pu-239 每次吸收放出的中子数显著提高，多余中子可将外围 U-238 包层增殖为新的 Pu-239（增殖比 > 1）。液态钠导热极佳且几乎不慢化中子。");
        pair("article.fast_sfr.note", "Because sodium reacts exothermically with water, SFRs interpose an Intermediate Sodium Heat Exchanger so radioactive primary sodium never meets steam-generator water.", "由于钠遇水剧烈放热，钠冷快堆采用三回路设计，用中间热交换器将放射性一回路钠与二回路清洁钠隔开，再经蒸汽发生器产汽。");
        pair("exp_22_phwr_natural_uranium.title", "CANDU online refuel", "重水堆在线换料");
        pair("exp_22_phwr_natural_uranium.goal", "Run a Heavy-Water PHWR on natural uranium and trigger Online Refuel without stopping.", "用天然铀与重水运行 PHWR，并在满功率状态下完成一次不停堆在线换料。");
        pair("exp_22_phwr_natural_uranium.steps", "Build a Natural Uranium + D₂O vessel with an Online Refueling Gantry (or run /nucleolab demo phwr_plant), open the console while running, and press Online Refuel.", "建造天然铀+重水容器并装上在线换料机接口（或执行 /nucleolab demo phwr_plant），运行中在主控台点击“在线换料”。");
        pair("exp_22_phwr_natural_uranium.result", "Compare with PWR: natural uranium cannot go critical in light water, yet heavy water sustains criticality and refuels online!", "对比压水堆：天然铀在轻水中无法临界，而重水凭借极低中子吸收不仅能临界，还支持在线不停堆换料！");
        pair("exp_23_vhtr_process_heat.title", "VHTR hydrogen heat", "超高温气冷制氢");
        pair("exp_23_vhtr_process_heat.goal", "Sustain a TRISO pebble-bed VHTR above 950 K helium outlet driving a Process Heat Reformer.", "让 TRISO 球床超高温气冷堆氦气出口超过 950 K，驱动高温重整塔工艺供热制氢。");
        pair("exp_23_vhtr_process_heat.steps", "Run /nucleolab demo vhtr_plant (or pair TRISO + Graphite + Helium Gas with a Process Heat Reformer). Inspect the console above 950 K and right-click the reformer to collect H₂.", "执行 /nucleolab demo vhtr_plant（或用 TRISO、石墨、氦气配高温制氢重整塔），在 >950 K 查看控制台并右击重整塔收取氢罐。");
        pair("exp_23_vhtr_process_heat.result", "Nuclear energy is not only for electricity—VHTR process heat decarbonizes hydrogen and heavy industry!", "核能不仅用于发电——超高温气冷堆的高品位工艺热还能为制氢与重工业深度脱碳！");
        pair("exp_24_rbmk_positive_void.title", "RBMK void safety", "RBMK 正空泡联锁");
        pair("exp_24_rbmk_positive_void.goal", "Observe positive void feedback on an RBMK and verify automatic interlock SCRAM.", "在 RBMK 堆型上观察正空泡反馈并确认安全联锁自动紧急停堆。");
        pair("exp_24_rbmk_positive_void.steps", "Run /nucleolab demo rbmk_plant. Keep Interlock ON, switch Pump to 30%% and withdraw rods slightly until rising steam voids trigger automatic SCRAM.", "执行 /nucleolab demo rbmk_plant。保持安全联锁开启，将主泵降至 30%% 并微提控制棒，观察蒸汽空泡上升触发自动 SCRAM。");
        pair("exp_24_rbmk_positive_void.result", "Modern PWR/BWR reactors use negative void feedback so losing water slows fission automatically.", "现代压水堆与沸水堆采用负空泡系数，失水起泡时自动抑制链式反应，不会像 RBMK 那样功率正反馈激增。");
        pair("exp_25_gen_iv_portfolio.title", "GIF Gen-IV mastery", "集齐四代堆图谱");
        pair("exp_25_gen_iv_portfolio.goal", "Inspect live operating LFR, GFR and SCWR stations to complete all 6 GIF Generation-IV systems.", "依次查看运行中的铅冷快堆 (LFR)、气冷快堆 (GFR) 与超临界水堆 (SCWR)，补全全部六大四代堆。");
        pair("exp_25_gen_iv_portfolio.steps", "Visit /nucleolab demo lfr_plant, gfr_plant and scwr_plant (or /nucleolab gif_park) and inspect each reactor console while generating power.", "参观 /nucleolab demo lfr_plant、gfr_plant 与 scwr_plant（或 /nucleolab gif_park），分别打开运行中的三座主控台。");
        pair("exp_25_gen_iv_portfolio.result", "Open Tab 6 (Reactor Atlas) to compare all 11 real reactor types across Thermal and Fast neutron spectra!", "打开手札第六页签「堆型图谱」，纵览全部 11 种热堆与快堆技术路线！");
        pair("article.phwr_candu.title", "Heavy water & CANDU", "重水堆与在线换料");
        pair("article.phwr_candu.body", "Ordinary hydrogen absorbs a small fraction of thermal neutrons, forcing PWRs to enrich U-235 to 3–5%. Deuterium in heavy water (D₂O) already has a neutron, giving superb neutron economy so unenriched natural uranium (0.72% U-235) reaches criticality.", "普通轻水中的氢核会吸收一部分热中子，因此压水堆必须将铀-235 浓缩至 3%–5%。重水 (D₂O) 中的氘核几乎不寄生吸收中子，中子经济性极高，使未浓缩的天然铀 (0.72%) 也能直接临界。");
        pair("article.phwr_candu.note", "Horizontal pressure tubes allow robotic fueling machines to swap individual fuel bundles at full power without depressurizing the whole vessel.", "卧式压力管结构使双端换料机能在满功率运行状态下逐管更换燃料棒束，无需停堆泄压。");
        pair("article.vhtr_heat.title", "TRISO & process heat", "TRISO 球床与高温制氢");
        pair("article.vhtr_heat.body", "TRISO fuel embeds tiny uranium kernels inside multi-layer pyrolytic carbon and silicon carbide shells—each sphere acts like a microscopic containment vessel withstanding >1600 °C. Chemically inert helium carries heat above 850–950 °C.", "TRISO 燃料把微小铀核包覆在多层热解碳与碳化硅陶瓷壳内，每颗微球都像一座耐温超 1600 °C 的微型安全壳。惰性氦气可将 850–950 °C 以上的高温热量安全带出堆芯。");
        pair("article.vhtr_heat.note", "High-temperature steam electrolysis and thermochemical iodine-sulfur cycles turn VHTR heat into zero-carbon industrial hydrogen alongside electricity.", "高温蒸汽电解与热化学碘硫循环可直接利用 VHTR 的高品位工艺热高效制取零碳工业氢气。");
        pair("article.rbmk_void.title", "Positive void feedback", "正空泡系数与安全教训");
        pair("article.rbmk_void.body", "When water is both moderator and coolant (PWR/BWR), steam bubbles reduce moderation and immediately lower k_eff (negative void coefficient). In graphite-moderated RBMK channels, graphite keeps slowing neutrons while boiling water removes neutron absorption—raising k_eff!", "水同时做慢化剂和冷却剂时，起泡失水会削弱慢化从而压低 k_eff（负空泡系数）。而 RBMK 用石墨慢化、沸水冷却，堆芯起泡减少的是水的吸收而非慢化，反而使 k_eff 升高！");
        pair("article.rbmk_void.note", "Understanding reactivity feedback explains why modern Generation III/IV designs enforce strong inherent negative feedback and automatic SCRAM protection.", "理解反应性反馈机制，就能明白为何三代、四代核电都坚持固有负反馈与多重纵深安全停堆设计。");
        pair("article.gif_gen_iv.title", "Six GIF Gen-IV systems", "第四代六大参考堆型");
        pair("article.gif_gen_iv.body", "The Generation IV International Forum (GIF) selected six next-generation reactor systems: VHTR (ultra-high-temp helium), MSR (atmospheric molten salt), SFR (sodium fast breeder), LFR (chemically inert lead-bismuth fast), GFR (fast helium), and SCWR (25 MPa supercritical water).", "第四代核能系统国际论坛（GIF）遴选出六大参考堆型：超高温气冷堆 VHTR、熔盐堆 MSR、钠冷快堆 SFR、铅冷快堆 LFR、气冷快堆 GFR 与超临界水冷堆 SCWR。");
        pair("article.gif_gen_iv.note", "Together with commercial PWR, BWR, PHWR and naval propulsion, these form the complete orthogonal map of nuclear reactor engineering!", "加上商用压水堆、沸水堆、重水堆与紧凑型舰船核动力，共同构成现代核反应堆工程的完整正交版图！");
        pair("exp_26_magnox_agr_co2.title", "Magnox / AGR CO₂", "英式气冷石墨堆");
        pair("exp_26_magnox_agr_co2.goal", "Run a CO₂-cooled Graphite Magnox/AGR station and trigger Online Refuel at full power.", "运行二氧化碳气冷石墨堆 (Magnox/AGR) 并在满功率状态下完成一次在线换料。");
        pair("exp_26_magnox_agr_co2.steps", "Build a 9x13x9 Graphite + Natural U (or LEU) vessel cooled by CO₂ Gas with an Online Refueler (or run /nucleolab demo magnox_plant) and press Online Refuel.", "建造 9×13×9 石墨+天然铀（或低浓铀）二氧化碳气冷堆并装在线换料机（或执行 /nucleolab demo magnox_plant），运行中点击“在线换料”。");
        pair("exp_26_magnox_agr_co2.result", "Compare CO₂ outlet temperature (~670–900 K) with VHTR's helium (>1050 K): Boudouard C+CO₂ corrosion limits gas temperature!", "对比 CO₂ 出口温度（约 670–900 K）与 VHTR 氦气（>1050 K）：CO₂ 高温腐蚀石墨决定了它无法像氦气那样进入超高温区！");
        pair("exp_27_smr_and_production.title", "SMR & Production pile", "一体化小堆与生产堆");
        pair("exp_27_smr_and_production.goal", "Inspect both a slender Integral SMR (no primary pipes) and a dedicated Pu-239 Production Pile.", "分别查看零外部主管道的一体化小堆 (SMR) 与无汽轮机的专用 Pu-239 生产堆。");
        pair("exp_27_smr_and_production.steps", "Run /nucleolab demo smr_plant (inspect the tall 5x13x5 vessel with internal SG & Pressurizer) and /nucleolab demo production_reactor (inspect the 9x11x9 breeder dumping heat straight to the cooling tower).", "分别执行 /nucleolab demo smr_plant（观察 5×13×5 容器内置蒸汽发生器与稳压器）与 /nucleolab demo production_reactor（观察 9×11×9 生产堆直接向冷却塔排热并产出 Pu-239）。");
        pair("exp_27_smr_and_production.result", "Check Tab 6 (Reactor Atlas) — all 13 real nuclear reactor architectures are now live and comparable!", "打开手札第六页签「堆型图谱」，全部 13 种核反应堆架构与四大用途维度现已完整集齐！");
        pair("article.magnox_agr.title", "CO₂ graphite gas", "二氧化碳气冷石墨堆");
        pair("article.magnox_agr.body", "Calder Hall (1956) became the world's first commercial nuclear power station using natural uranium in magnesium-alloy (Magnox) cladding, huge graphite moderator stacks, and pressurized CO₂ gas. Later AGRs raised efficiency past 40% with enriched UO₂ and stainless steel cladding.", "1956 年英国卡尔德霍尔核电站成为世界首座商用核电站，采用天然铀镁合金包壳 (Magnox)、巨型石墨慢化堆芯与加压 CO₂ 气冷；后继改进型气冷堆 (AGR) 换用低浓铀与不锈钢包壳，热效率突破 40%。");
        pair("article.magnox_agr.note", "Because radiolytic CO₂ corrodes hot graphite (C + CO₂ ⇌ 2CO), later HTGR/VHTR designs adopted chemically inert helium gas instead.", "因辐照高温下 CO₂ 会与石墨发生布多尔腐蚀反应（C + CO₂ ⇌ 2CO），新一代超高温气冷堆才转向完全惰性的氦气。");
        pair("article.smr_production.title", "SMR & production piles", "一体化小堆与生产堆");
        pair("article.smr_production.body", "Integral SMRs (Linglong One / NuScale) tuck the helical steam generator and pressurizer right inside a tall factory-built pressure vessel, eliminating large primary pipe breaks and relying on natural circulation. Dedicated production reactors instead omit power turbines altogether, surrounding a high-flux core with massive U-238 fertile blankets.", "一体化小堆（玲龙一号、NuScale）将蒸汽发生器与稳压器全部内置于修长压力容器内，从设计上消除大破口主管道并依靠自然循环冷却。专用生产堆则彻底省略汽轮发电机，用厚重 U-238 增殖包层围绕高通量堆芯生产 Pu-239 等核素，余热直接排入冷却塔。");
        pair("article.smr_production.note", "Notice how the exact same physics engine classifies utility power, compact naval propulsion, research pools, and fissile production piles purely from your built geometry!", "同一套物理引擎会根据你搭建的真实几何结构，自动区分商用发电、舰船动力、研究试验与核素生产四大工程用途！");
        pair("sm.found", "Identified", "已指认");
        pair("sm.study", "Reference", "待指认");
        pair("sm.progress", "Identified  %s / 17", "已指认  %s / 17");
        pair("sm.mass", "Mass · PDG 2024", "质量 · PDG 2024");
        pair("sm.mix", "Mixture of mass states", "质量本征态的叠加");
        pair("sm.charge", "Charge  %s e", "电荷  %s e");
        pair("sm.spin", "Spin  %s", "自旋  %s");
        pair("sm.year", "Discovery  %s", "发现  %s");
        pair("sm.proposal", "Proposal  %s", "提出  %s");
        pair("sm.evidence", "Scattering evidence  %s", "散射证据  %s");
        pair("sm.forces", "Interactions", "相互作用");
        pair("sm.forces.quark", "Strong · weak · EM", "强 · 弱 · 电磁");
        pair("sm.forces.lepton", "Weak · EM", "弱 · 电磁");
        pair("sm.forces.weak", "Weak", "弱");
        pair("sm.forces.photon", "Electromagnetic", "电磁");
        pair("sm.forces.gluon", "Strong", "强");
        pair("sm.forces.higgs", "Higgs coupling to W, Z and fermions", "与 W、Z 和费米子耦合");
        pair("sm.signature", "Detector signature", "探测器信号");
        pair("sm.quark", "Quarks", "夸克");
        pair("sm.lepton", "Leptons", "轻子");
        pair("sm.gauge", "Gauge bosons", "规范玻色子");
        pair("sm.scalar", "Scalar", "标量玻色子");
        pair("plan.collider", "Collider", "对撞机");
        pair("plan.collider.body", "Face the controller out. Place the chamber opposite it and connect six pipes. Supply FE below. Place the display nearby.", "控制器朝外，对面放探测室，用六块管道闭合环路。下方接电，旁边可放展示墙。");
        pair("exp_16_detector_signatures.title", "Read the detector", "读懂探测器");
        pair("exp_16_detector_signatures.goal", "Identify four different signatures.", "正确指认四类不同的信号。");
        pair("exp_16_detector_signatures.steps", "At 15 GeV, collide and identify a μ or τ track, e or γ shower, quark or gluon jet and a neutrino. Each shot gives one try.", "选 15 GeV 对撞，分别指认 μ 或 τ 径迹、电子或光子簇射、夸克或胶子喷注、中微子。每次对撞可答一次。");
        pair("exp_16_detector_signatures.result", "The wall records each correct particle. Review its signature there.", "展示墙会记录答对的粒子，可点开卡片复习信号。");
        pair("exp_17_higgs_and_standard_model.title", "Find the Higgs", "寻找希格斯");
        pair("exp_17_higgs_and_standard_model.goal", "Identify the Higgs at 250 or 500 GeV.", "在 250 或 500 GeV 档指认希格斯玻色子。");
        pair("exp_17_higgs_and_standard_model.steps", "Look for two photons, no incoming charged tracks and a reconstructed mass of 125.1 GeV. Each tier cycles through its accessible set.", "寻找双光子事例。没有入射带电径迹，重建质量为 125.1 GeV。同一档位每轮会出现所有可达的粒子。");
        pair("exp_17_higgs_and_standard_model.result", "Try 500 GeV for top quarks. Collect all 17 cards.", "换到 500 GeV 寻找顶夸克，集齐 17 张卡片。");
        pair("article.detectors.title", "Detector layers", "探测器分层");
        pair("article.detectors.body", "Charged particles curve in the tracker. Electrons and photons shower in ECAL. Hadrons deposit energy deeper in HCAL. Muons can cross both and reach the outer chambers.", "带电粒子在径迹室的磁场中偏转。电子和光子在电磁量能器中形成簇射，强子在更深处的强子量能器沉积能量。缪子能穿过这两层，到达最外侧的缪子室。");
        pair("article.detectors.note", "A matched track separates an electron from an unconverted photon. Use all layers together.", "检查簇射前是否有配对的带电径迹，就能区分电子和未转化的光子。");
        pair("article.confinement.title", "Color confinement", "色禁闭");
        pair("article.confinement.body", "Quarks and gluons carry color charge. As they separate, energy in the strong field can form new quark pairs. Color-neutral hadrons reach the detector in jets.", "夸克和胶子带色荷。分离过程中，强相互作用场的能量可以产生新的夸克对。到达探测器的是聚成喷注的色中性强子。");
        pair("article.confinement.note", "Tags in the exercise help separate flavours. Jet width alone is a statistical clue.", "教学标签用于区分夸克味。单看喷注宽度只能得到统计线索。");
        pair("article.neutrinos.title", "Invisible recoil", "中微子与反冲");
        pair("article.neutrinos.body", "Sum all visible transverse momenta and reverse the vector. An imbalance can signal escaping neutrinos. Detector losses can also cause it. In W decay a charged lepton can recoil against a neutrino.", "把可见粒子的横向动量相加再反向，得到缺失横向动量。中微子离开探测器或探测器漏测都可能造成不平衡。W 衰变时，带电轻子可以与中微子反冲。");
        pair("article.neutrinos.note", "The exercise supplies a partner tag for flavour. A flavour state mixes several masses.", "题中由伴随轻子标签提示中微子味。一个味态是多个质量本征态的叠加。");
        pair("article.higgs.title", "The Higgs field", "希格斯场");
        pair("article.higgs.body", "The Higgs boson is an excitation of a field. Coupling to this field gives W, Z and charged fermions mass. Most of the proton mass comes from strong interaction dynamics.", "希格斯玻色子是希格斯场的激发。W、Z 和带电费米子通过与这个场耦合获得质量。质子的大部分质量来自强相互作用的动力学。");
        pair("article.higgs.note", "The game fixes a two-photon example at 125.1 GeV. The PDG 2024 average is 125.20 GeV. Real searches compare many events against background.", "游戏把双光子样例设为 125.1 GeV，PDG 2024 汇总值为 125.20 GeV。实际研究需要把许多事例与背景对照。");
        pair("sm.name.up", "Up quark", "上夸克");
        pair("sm.hint.up", "Light hadron jet. The exercise supplies a +2/3 parent charge tag.", "轻强子喷注。教学题另给母粒子电荷 +2/3。");
        pair("sm.name.down", "Down quark", "下夸克");
        pair("sm.hint.down", "Light hadron jet. The exercise supplies a −1/3 parent charge tag.", "轻强子喷注。教学题另给母粒子电荷 −1/3。");
        pair("sm.name.charm", "Charm quark", "粲夸克");
        pair("sm.hint.charm", "Look for a displaced decay vertex from a D meson.", "寻找 D 介子离开碰撞点后留下的衰变顶点。");
        pair("sm.name.strange", "Strange quark", "奇夸克");
        pair("sm.hint.strange", "Kaons in the jet provide a clue. The exercise adds a strangeness tag.", "含 K 介子的喷注提供线索，教学题另给奇异数标签。");
        pair("sm.name.top", "Top quark", "顶夸克");
        pair("sm.hint.top", "A W boson and a b jet. Here the W gives two more jets.", "常见衰变产物是 W 玻色子和 b 喷注。题中 W 再产生两束喷注。");
        pair("sm.name.bottom", "Bottom quark", "底夸克");
        pair("sm.hint.bottom", "A B hadron travels before decaying. Look for a secondary vertex.", "含底夸克的强子飞行一小段后衰变，会形成次级顶点。");
        pair("sm.name.electron", "Electron", "电子");
        pair("sm.hint.electron", "A curved charged track points to an ECAL shower.", "带电粒子的弯曲径迹指向电磁量能器中的簇射。");
        pair("sm.name.muon", "Muon", "缪子");
        pair("sm.hint.muon", "The track reaches the outer muon chambers after crossing the calorimeters.", "穿过量能器，在外层缪子室留下击中信号。");
        pair("sm.name.tau", "Tau", "τ 轻子");
        pair("sm.hint.tau", "This decay gives a narrow jet with a charged prong and missing momentum.", "题中的衰变产生窄喷注，伴有带电径迹和缺失动量。");
        pair("sm.name.electron_neutrino", "Electron neutrino", "电子中微子");
        pair("sm.hint.electron_neutrino", "Invisible recoil with an electron partner tag. Missing momentum alone cannot tell the flavour.", "不可见反冲伴有电子标签。仅凭缺失动量不能确定味。");
        pair("sm.name.muon_neutrino", "Muon neutrino", "缪中微子");
        pair("sm.hint.muon_neutrino", "Invisible recoil with a muon partner tag. Missing momentum alone cannot tell the flavour.", "不可见反冲伴有缪子标签。仅凭缺失动量不能确定味。");
        pair("sm.name.tau_neutrino", "Tau neutrino", "τ 中微子");
        pair("sm.hint.tau_neutrino", "Invisible recoil with a tau partner tag. Missing momentum alone cannot tell the flavour.", "不可见反冲伴有 τ 轻子标签。仅凭缺失动量不能确定味。");
        pair("sm.name.photon", "Photon", "光子");
        pair("sm.hint.photon", "An unconverted photon leaves an ECAL shower with no incoming charged track.", "未转化的光子产生电磁簇射，没有指向它的入射带电径迹。");
        pair("sm.name.gluon", "Gluon", "胶子");
        pair("sm.hint.gluon", "Hadron jets tend to be broader and busier. Real jet widths overlap.", "强子喷注通常更宽、粒子更多。实际喷注宽度有重叠。");
        pair("sm.name.w_boson", "W boson", "W 玻色子");
        pair("sm.hint.w_boson", "A charged lepton recoils against a neutrino. Compare the transverse mass.", "带电轻子与中微子反冲，观察横质量。");
        pair("sm.name.z_boson", "Z boson", "Z 玻色子");
        pair("sm.hint.z_boson", "Two oppositely charged muons reconstruct a mass near 91 GeV.", "两个带相反电荷的缪子重建出约 91 GeV 的质量。");
        pair("sm.name.higgs_boson", "Higgs boson", "希格斯玻色子");
        pair("sm.hint.higgs_boson", "Two photons reconstruct a 125.1 GeV example. Discovery requires many events.", "题中双光子重建质量为 125.1 GeV。实验发现需要大量事例。");
        pair("exp_15_tokamak_breakeven.title", "Fusion gain", "聚变增益");
        pair("exp_15_tokamak_breakeven.goal", "Hold Q ≥ 1 for 5 seconds and check the tokamak console.", "让 Q ≥ 1 持续 5 秒，并查看托卡马克控制台。");
        pair("exp_15_tokamak_breakeven.steps", "Place the three layers. Power the buffer. Load D and T, select 5 T and 20 MW, then start. Watch the dot cross the gold line.", "按图搭好三层，给储能箱充电。放入氘和氚，调到 5 T、20 MW 后启动。看白点越过金线。");
        pair("exp_15_tokamak_breakeven.result", "Stop, select D–³He and try 10 T, 55 MW. Compare the neutron reading.", "停机后换用氘和氦-3，试试 10 T、55 MW。比较中子读数。");
        pair("article.fusion.title", "Fusion & Q", "聚变与增益");
        pair("article.fusion.body", "The triple product multiplies density, temperature and energy confinement time. At Q = 1 fusion balances external plasma heating. At Q ≈ 5 in D–T, alpha heating matches it. Powering the whole plant costs extra.", "劳森三乘积等于密度、温度和能量约束时间的乘积。Q = 1 时，聚变功率等于外部加热功率。氘氚等离子体在 Q 约为 5 时，α 自加热与外部加热相当。整座电站还有其他耗能。");
        pair("article.fusion.note", "D–T sends about 80% of its energy into neutrons. Lithium in the blanket can breed tritium. D–³He mainly gives charged products. Side reactions still emit neutrons.", "氘氚聚变约八成能量由中子带走，含锂包层能增殖氚。氘氦-3 反应主要生成带电粒子，副反应仍会放出中子。");
        pair("plan.fusion_floor", "Base", "底层");
        pair("plan.fusion_ring", "Ring", "磁环");
        pair("plan.fusion_roof", "Lid", "顶盖");
        pair("plan.fusion_floor.body", "Charge the front buffer. Ice touches the coils. Packed ice also works.", "给前方储能箱充电。冰块贴着线圈，浮冰也可用。");
        pair("plan.fusion_ring.body", "Face the console out. Leave eight spaces empty around the central coil.", "控制器朝外，中心线圈周围八格留空。");
        pair("plan.fusion_roof.body", "Close the viewing window. Look down through the glass. Add water or paraffin outside for neutron shielding.", "装好观察窗，从顶部俯视。外侧可加水或石蜡来屏蔽中子。");
        pair("exp_14_xenon_and_fuel_cycle.title",
                "Xenon & fuel",
                "碘坑与燃料");
        pair("exp_14_xenon_and_fuel_cycle.goal",
                "Watch a xenon peak or log all three fuel stations in order.",
                "观察一次氙峰，或按顺序记录燃料循环的三个工位。");
        pair("exp_14_xenon_and_fuel_cycle.steps",
                "Enable Xe on a running pool. At full exposure, SCRAM and watch Xe turn down. Or inspect enrichment, wet cooling and the kiln as each finishes.",
                "运行时开启氙教学。照射进度满后停堆，观察氙浓度转降。也可按顺序查看离心机、水下冷却架、固化炉的处理结果。");
        pair("exp_14_xenon_and_fuel_cycle.result",
                "Read the three notebook pages for exchange, cooling and disposal.",
                "翻阅三页百科，了解换料、冷却与处置。");
        pair("article.xenon.title",
                "The iodine pit",
                "碘坑与氙中毒");
        pair("article.xenon.body",
                "I-135 decays into Xe-135. Xe absorbs neutrons, lowering k. After a power drop fewer neutrons remove Xe, yet iodine still feeds it. Xe can peak after shutdown and then decay.",
                "碘-135 衰变生成氙-135。氙吸收中子，使增殖因子降低。功率下降时，氙因吸收中子而减少的速率变低，碘仍在生成氙。停堆后氙可能先升至峰值，再逐渐衰减。");
        pair("article.xenon.note",
                "The gold line is I, the cyan line Xe. Compare the most negative Δk with the Xe peak. Use the arrow below to read on.",
                "金线是碘，青线是氙。比较氙峰和 Δk 最负的时刻。下方箭头可翻页。");
        pair("article.fuel.title",
                "A fuel batch",
                "燃料与换料");
        pair("article.fuel.body",
                "The two output lots differ in mass. Enrichment raises the U-235 share in the pellet and reduces it in the tails. Total uranium and total U-235 stay constant. Craft a fresh assembly from a pellet and iron bars.",
                "两股产物的质量不同。浓缩让芯块中铀-235 的份额提高，尾料中的份额降低。总铀和铀-235 质量均守恒。芯块加铁栏杆可合成新组件。");
        pair("article.fuel.note",
                "After full exposure and SCRAM, keep a fresh assembly in your inventory and press Exchange to collect hot spent fuel.",
                "照射进度满后停堆，在背包中备好新组件，按换料即可取出热乏燃料。");
        pair("article.waste.title",
                "Heat and isolation",
                "余热与隔离");
        pair("article.waste.body",
                "Fission products still release heat after shutdown. Water removes heat and shields radiation. Put the rack in water with a water source above it. In this game the kiln takes cooled fuel, glass and borax ore.",
                "停堆后，裂变产物仍释放余热。水带走热量并屏蔽辐射。冷却架要含水，且上方有一格水源。游戏中，固化炉接收冷却后的组件、玻璃和硼砂矿石。");
        pair("article.waste.note",
                "Borosilicate glass immobilizes waste. Radioactivity remains. Deep disposal combines a waste form, engineered barriers and rock.",
                "硼硅酸盐玻璃固定废物，放射性仍然存在。深地质处置还需工程屏障和岩层共同隔离。");
        pair("plan.side",
                "Side view · equipment",
                "侧视图 · 设备");
        pair("plan.apps",
                "Uses",
                "应用");
        pair("plan.apps.body",
                "Mo-99 feeds the generator. Load Co-60 and food into the irradiator. Connect the RTG to a buffer.",
                "发生器装钼-99。辐照仪放入钴-60 和食品。温差发电机紧邻储能器。");
        pair("plan.cloud",
                "Tracks",
                "云室");
        pair("plan.cloud.body",
                "Ice goes below the window. Use the lever to power the coil. Compare Sr-90 and Na-22 at one polarity.",
                "冰放在观察窗正下方。用拉杆给线圈通电。固定极性，对比锶-90 和钠-22。");
        pair("plan.beam",
                "Beam",
                "束流");
        pair("plan.beam.body",
                "Supply FE and a target to the cyclotron. Match RF to f_c. At the bench, try U-238 with and without gold.",
                "加速器接电、装靶，调节射频至共振。散射台放铀-238，对比有无金箔。");
        pair("plan.fuel",
                "Fuel",
                "燃料");
        pair("plan.fuel.body",
                "Waterlog the rack and cover it with a source. The kiln needs cooled fuel, glass and borax.",
                "冷却架含水且上方有水源。冷却后加入玻璃和硼砂矿石固化。");
        pair("exp_12_rutherford_nucleus.title",
                "Gold foil",
                "金箔散射");
        pair("exp_12_rutherford_nucleus.goal",
                "Record a forward peak and a deflection past 90° with gold foil.",
                "在金箔实验中记录前向峰和一次超过 90° 的散射。");
        pair("exp_12_rutherford_nucleus.steps",
                "Place U-238 on the left. Fire with an empty right slot, then add a gold ingot and fire again. Changing foil clears the counts.",
                "把铀-238 放入左槽，右槽留空，发射一束。再往右槽放金锭，重新发射。更换薄箔会清零。");
        pair("exp_12_rutherford_nucleus.result",
                "Compare the rare gold bars with the tall forward peak.",
                "比较金色的稀有事件柱与前向峰。");
        pair("article.nucleus.title",
                "A compact nucleus",
                "微小的原子核");
        pair("article.nucleus.body",
                "Geiger and Marsden found that most alpha particles passed through thin foil, yet a few turned back. Rutherford showed in 1911 how a charge concentrated in a small nucleus could explain these large angles.",
                "盖革和马斯登发现大部分 α 粒子穿过薄箔，也有少数折返。1911 年，卢瑟福指出，集中在微小原子核中的电荷能解释这种大角度偏转。");
        pair("article.nucleus.note",
                "Compare equal incident counts. A higher nuclear charge increases scattering. Logarithmic bars keep small counts visible next to the direct beam.",
                "在相同入射数下比较。核电荷数越大，散射越强。对数柱高让前向峰旁的小计数也能看清。");
        pair("exp_13_cyclotron_resonance.title",
                "Resonance",
                "回旋共振");
        pair("exp_13_cyclotron_resonance.goal",
                "Tune a powered cyclotron and collect a new isotope sample.",
                "给回旋加速器供电并调至共振，获得新的同位素样品。");
        pair("exp_13_cyclotron_resonance.steps",
                "Insert an O-18 target and select protons. Match RF to the displayed f_c with ±1 and ±0.05 MHz. Wait for the progress bar.",
                "装入氧-18 靶，选择质子。用 ±1 和 ±0.05 MHz 调节射频，接近显示的共振频率，等待进度条填满。");
        pair("exp_13_cyclotron_resonance.result",
                "Try the F-18 sample in a chilled chamber.",
                "将氟-18 样品放入冷却的云室。");
        pair("article.resonance.title",
                "In step with RF",
                "射频与回旋运动");
        pair("article.resonance.body",
                "A magnetic field turns an ion without doing work. An alternating electric field accelerates it across the gap. As momentum grows, the orbit widens. The timing depends on charge, mass and field.",
                "磁场改变离子方向而不做功。交变电场在狭缝处加速离子，动量增加使轨道半径增大。同步频率取决于电荷、质量和磁场。");
        pair("article.resonance.note",
                "Use protons with O-18 or Ne-22, deuterons with Mo-98 or Co-59. The alpha beam demonstrates resonance only. In-game minimum energies simplify reaction yields.",
                "质子对应氧-18 和氖-22，氘核对应钼-98 和钴-59。α 束只演示共振。游戏用最低能量条件简化反应产额。");
        pair("exp_10_cloud_chamber_tracks.title",
                "Vapor trails",
                "云室径迹");
        pair("exp_10_cloud_chamber_tracks.goal",
                "Observe an alpha particle, an electron and a cosmic muon.",
                "观察 α 粒子、电子和宇宙线 μ 子。");
        pair("exp_10_cloud_chamber_tracks.steps",
                "Set a chamber on blue ice under open sky. Watch U-238 and Sr-90 in turn. A long muon track can enter even with the slot empty.",
                "把云室放在露天蓝冰上。依次观察铀-238 和锶-90。即使样品槽为空，也会有 μ 子长径迹穿过。");
        pair("exp_10_cloud_chamber_tracks.result",
                "Hover over a counter to isolate that kind of track.",
                "悬停计数行，单独查看该类径迹。");
        pair("article.cloud.title",
                "Cloud chamber",
                "云室原理");
        pair("article.cloud.body",
                "Charged particles ionize the gas. Supersaturated vapor condenses on ions and reveals a trail of fine droplets. Alpha tracks are short and dense. Cosmic muons often cross the whole chamber.",
                "带电粒子使气体电离。过饱和蒸气在离子上凝结，形成可见的雾滴径迹。α 粒子的径迹密而短，宇宙线 μ 子常穿过整个云室。");
        pair("article.cloud.note",
                "Ice stands in for the cold plate. The visible trails are droplets. A photon can reveal itself indirectly through a recoil electron.",
                "冰模拟冷板。可见的白线由雾滴组成。光子有时会通过反冲电子间接显现。");
        pair("exp_11_positron_deflection.title",
                "Positive electron",
                "正电子偏转");
        pair("exp_11_positron_deflection.goal",
                "See electrons and positrons bend in opposite senses at the same nonzero field.",
                "在同一非零磁场下，观察电子和正电子向相反方向偏转。");
        pair("exp_11_positron_deflection.steps",
                "Power a coil beside the chamber. Compare Sr-90 with Na-22 or F-18 before flipping the coil. Compare tracks moving away from the same point.",
                "在云室侧面放线圈，接通红石。先后观察锶-90 和钠-22 或氟-18。比较从同一点出发的径迹，再右击线圈反转磁场。");
        pair("exp_11_positron_deflection.result",
                "Reversing B reverses each bend.",
                "翻转磁场，两种粒子的偏转都反向。");
        pair("article.positron.title",
                "Opposite charge",
                "相反电荷");
        pair("article.positron.body",
                "In 1932 Carl Anderson identified a positive electron. A lead plate helped tell which way it traveled because the particle lost momentum and bent more after crossing. Direction matters when inferring charge.",
                "1932 年，卡尔·安德森发现正电子。粒子穿过铅板后损失动量，径迹弯得更厉害，因而能判断运动方向。由偏转判断电荷时必须知道运动方向。");
        pair("article.positron.note",
                "For equal momentum and the same field, opposite charges give equal radii and opposite curvature. The chamber marks where the tracks start.",
                "动量相同、磁场相同时，等量异号电荷的曲率半径相同，弯曲方向相反。窗口内的小方框标出起点。");
        pair("nuclide.pu238",
                "Alpha decay warms a sealed spacecraft power source. A thermocouple converts part of this heat to electricity.",
                "α 衰变加热航天器的密封热源，热电偶将部分热量转为电能。");
        pair("nuclide.sr90",
                "Sr-90 and its daughter Y-90 both emit electrons. Stopping energetic electrons can also produce X-rays.",
                "锶-90 和子体钇-90 都发射电子。高能电子减速时还会产生轫致辐射 X 射线。");
        pair("nuclide.f18",
                "A PET tracer. After the positron slows down, annihilation with an electron usually releases two 511 keV photons.",
                "PET 示踪核素。正电子减速后与电子湮没，通常放出两个 511 keV 光子。");
        pair("nuclide.na22",
                "A positron source for the cloud chamber. Excited Ne-22 also gives a characteristic 1.275 MeV photon.",
                "云室正电子源。激发态氖-22 退激还会发出特征能量约 1.275 MeV 的光子。");
        pair("nuclide.i135",
                "Even after a reactor stops, iodine already in the fuel keeps feeding Xe-135, a strong neutron absorber.",
                "停堆后，燃料中已有的碘-135 继续衰变，产生强烈吸收中子的氙-135。");
        pair("nuclide.pa233",
                "In the thorium cycle, Th-232 captures a neutron to become Th-233 and then Pa-233 before decaying into fissile U-233.",
                "在钍-铀循环中，钍-232 俘获中子经钍-233 变成镤-233，再经 β⁻ 衰变生成易裂变的铀-233。");
        pair("nuclide.u233",
                "Fissile fuel bred from abundant Th-232. Its high neutron yield makes thermal thorium breeding possible in molten salt reactors.",
                "由储量丰富的钍-232 增殖得到的易裂变核素。它在热中子谱下也有较高裂变中子产额，适合钍基熔盐堆。");
        pair("nuclide.n16",
                "Fast neutrons activate O-16 in water into 7-second N-16 with a 6.13 MeV gamma ray, explaining direct-cycle BWR turbine shielding.",
                "快中子活化水中的氧-16 生成半衰期仅 7 秒的氮-16，放出 6.13 MeV 高能 γ 射线，是沸水堆汽轮机间屏蔽的原因。");
        pair("nuclide.h3",
                "Tritium emits ultra-low-energy beta electrons (18.6 keV endpoint) easily stopped by a solid window, making 4π Liquid Scintillation Counting (LSC) essential.",
                "氚放出极低能 β⁻ 电子（最大能量仅 18.6 keV），极易被实体探测窗挡住，因此必须使用 4π 液体闪烁体测量。");
        pair("exp_07_medical_elution.title",
                "Milk the column",
                "洗脱示踪剂");
        pair("exp_07_medical_elution.goal",
                "Collect Tc-99m while leaving Mo-99 in the generator.",
                "在发生器中收集锝-99m，让钼-99 留在母柱上。");
        pair("exp_07_medical_elution.steps",
                "Load Mo-99 on the left. When the daughter count reaches 100, elute. Take the vial and use it on a villager or animal.",
                "把钼-99 装入左槽。子体数达到 100 后按洗脱，取出小瓶，右击村民或动物。");
        pair("exp_07_medical_elution.result",
                "Watch the daughter count start climbing again after collection.",
                "取走示踪剂后，观察子体计数再次上升。");
        pair("article.medicine.title",
                "Medical tracers",
                "核医学示踪");
        pair("article.medicine.body",
                "Mo-99 feeds short-lived Tc-99m. Production first outruns decay, then the daughter activity peaks. Gamma cameras detect its photons. A tracer image maps where the tracer goes.",
                "钼-99 不断生成短寿命的锝-99m。起初生成快于衰变，之后子体活度达到峰值。γ 相机探测光子，显示示踪剂在体内的分布。");
        pair("article.medicine.note",
                "Elution removes the daughter. The 80 s peak uses game time. Glowing and status cures are game effects.",
                "洗脱移走子体。80 秒峰值采用游戏时间。发光和清除异常状态仅是游戏效果。");
        pair("exp_08_gamma_irradiator.title",
                "Photon treatment",
                "光子辐照");
        pair("exp_08_gamma_irradiator.goal",
                "Complete one food or seed cycle and inspect the output.",
                "完成一次食品或种子辐照，并查看产物。");
        pair("exp_08_gamma_irradiator.steps",
                "Load Co-60 and an apple. Close the door. Open it midway to see the beam stop, then resume. Take the apple away from all sources and check the Geiger counter.",
                "装入钴-60 和苹果。关门后中途开门观察停束，再关门继续。取出苹果，远离其他源，用盖革计数器复测。");
        pair("exp_08_gamma_irradiator.result",
                "The meter returns to background. Try wheat seeds for a selected crop.",
                "读数回到本底。换小麦种子试试育种。");
        pair("article.irradiation.title",
                "Photons & seeds",
                "辐照与育种");
        pair("article.irradiation.body",
                "Gamma photons damage microbial DNA. Food absorbs energy without acquiring the source. Irradiation can also create random mutations in seeds. Breeders have to select useful traits.",
                "γ 光子损伤微生物的 DNA。食品吸收能量，放射源仍在装置中。种子受照后可能随机突变，育种者还需筛选有益性状。");
        pair("article.irradiation.note",
                "Here a selected line starts partly grown. Natural K-40 may already exist in food. Treatment adds zero radioactivity.",
                "游戏将筛选简化为提前生长。食品本身可能含天然钾-40，辐照新增的放射性为零。");
        pair("exp_09_rtg_comparison.title",
                "Two RTG cores",
                "比较两种热源");
        pair("exp_09_rtg_comparison.goal",
                "Inspect a Pu-238 RTG and an Sr-90 RTG while they generate power.",
                "分别查看装有钚-238 和锶-90 热源的工作中温差发电机。");
        pair("exp_09_rtg_comparison.steps",
                "Place an energy buffer by the RTG. Insert each cartridge in turn. Compare electrical output and external photons.",
                "在温差发电机旁放能量缓冲器。依次放入两种热源芯，比较电功率和外部光子读数。");
        pair("exp_09_rtg_comparison.result",
                "A higher electrical output need not mean a higher external dose.",
                "电功率更高，外部剂量率未必更高。");
        pair("article.rtg.title",
                "Decay heat",
                "衰变热发电");
        pair("article.rtg.body",
                "A radioisotope thermoelectric generator uses a temperature difference. The sealed Pu-238 source stops its own alpha particles. Sr-90 and Y-90 emit electrons that can generate bremsstrahlung as they slow.",
                "放射性同位素温差发电机利用温差发电。钚-238 热源的密封壳挡住 α 粒子。锶-90 和钇-90 发出的电子减速时会产生轫致辐射。");
        pair("article.rtg.note",
                "The model converts 6.5% of heat to FE. The photon channel includes X-rays. Output falls as the core decays.",
                "模型把 6.5% 热功率转为电功率。光子通道含 X 射线。随热源衰变，输出逐渐下降。");
        pair("intro", "Open the field notes or make your first observation.", "翻开实验手札，或记录第一次观察。");
        pair("tab.experiments", "Experiments", "实验");
        pair("tab.chart", "Nuclide chart", "核素图");
        pair("tab.articles", "Encyclopedia", "百科");
        pair("tab.plans", "Blueprints", "搭建图");
        pair("stage1", "Stage 1", "第一阶段");
        pair("stage2", "Stage 2", "第二阶段");
        pair("stage3", "Stage 3", "第三阶段");
        pair("progress", "Labs %s/%s · Nuclides %s/%s", "实验  %s/%s    ·    核素  %s/%s");
        pair("goal", "Objective", "目标");
        pair("steps", "Method", "步骤");
        pair("result", "Observation", "观察");
        pair("recorded", "Completed", "已完成");
        pair("completed", "Experiment complete  ·  %s", "已完成实验  ·  %s");
        pair("reading", "Read the article  →", "查阅百科  →");
        pair("experiment", "Open experiment  →", "查看实验  →");
        pair("followup", "Complete experiment %s for a field note.", "完成实验 %s 后可解锁观察笔记。");
        pair("chart.found", "Identified", "已鉴定");
        pair("chart.missing", "Reference", "参考资料");
        pair("chart.in", "Zoom in", "放大");
        pair("chart.out", "Overview", "全图");
        pair("chart.hint", "Select a cell · Click again to cycle states", "点击方格查看 · 再次点击切换核态");
        pair("chart.physical", "Physical half-life", "真实半衰期");
        pair("chart.game", "Game half-life", "游戏半衰期");
        pair("chart.stable", "Stable", "稳定");
        pair("chart.numbers", "N %s   Z %s   A %s", "中子 %s   质子 %s   A %s");
        pair("chart.branch", "%s → %s", "%s → %s");
        pair("chart.time", "%s s", "%s 秒");
        pair("chart.legend_it", "IT", "异能跃迁");
        pair("plan.front", "↑  FRONT  ·  TOP VIEW", "↑  前沿  ·  俯视图");
        pair("plan.parts", "Materials", "材料");
        pair("plan.floor", "Base grid", "底层格架");
        pair("plan.core", "Core layer", "堆芯层");
        pair("plan.water", "Open pool", "水层与池沿");
        pair("plan.power", "Power loop", "发电回路");
        pair("plan.floor.body",
                "Lay a solid 3 × 3 floor. Keep the two layers above it clear for the core and pool. The blueprints all face the same way.",
                "先在平地铺满 3 × 3 格架。上方留两层空间，分别搭建堆芯和水池。各图的前沿均朝上。");
        pair("plan.core.body",
                "Place the fuel in the center. Three graphite blocks touch its sides. Put the control rod at the back and seal all four corners.",
                "燃料居中，三个侧面紧贴石墨。后沿中央放控制棒，四角用池壁封闭。");
        pair("plan.water.body",
                "Face the controller out. Finish the rim, pour a water source in the middle and leave the space above the water open.",
                "控制器朝池外，补齐池沿，再向正中倒入一格水源。水面上方保持空旷。");
        pair("plan.power.body",
                "Connect the exchanger in front of the controller. Add one bucket of water. Attach the turbine, then the buffer. Check stored FE by using the buffer.",
                "控制器正面平接换热器，加一桶水。依次接上汽轮机和储能箱。右键储能箱查看已存电量。");
        pair("exp_01_background.title", "Background", "天然本底");
        pair("exp_01_background.goal",
                "Hold a Geiger counter away from all local sources until the display reads Background.",
                "远离附近所有辐射源，手持盖革计数器，等屏幕显示“本底”。");
        pair("exp_01_background.steps",
                "Make one from redstone, copper, glass and iron. Walk at least 25 blocks from the lab. Compare the rate with a K-40 sample in the analyzer.",
                "用红石、铜锭、玻璃和铁锭合成计数器。离开实验区至少 25 格，再和分析仪里的钾-40 样品比较。");
        pair("exp_01_background.result",
                "The quiet reading is a simulated background. K-40 occurs naturally in foods.",
                "安静处的读数代表模拟本底。食物中天然含有钾-40。");
        pair("exp_02_alara_shielding.title", "Three shields", "三种屏蔽");
        pair("exp_02_alara_shielding.goal",
                "Measure each source through its shield from within 5 blocks with a Geiger counter.",
                "手持盖革计数器，站在距校准源 5 格内，隔着对应材料测量。");
        pair("exp_02_alara_shielding.steps",
                "Compare open and shielded views at the same distance. Stand behind wood for α, ordinary glass for β and a lead block for γ.",
                "保持距离不变，比较有无遮挡的读数。依次用木板挡 α、普通玻璃挡 β、铅块挡 γ。");
        pair("exp_02_alara_shielding.result",
                "Watch the individual channels. Other sources can keep the total high.",
                "分通道看读数。即使一个通道降低，其他源也可能让总读数偏高。");
        pair("exp_03_nuclide_chart.title", "First nuclide", "首次鉴定");
        pair("exp_03_nuclide_chart.goal",
                "Identify a sample in a nuclide analyzer to record its place on the chart.",
                "在核素分析仪中鉴定样品，将它记入核素图。");
        pair("exp_03_nuclide_chart.steps",
                "Combine a potato, borax ore and a glass bottle. Place the sample in the left slot and press Identify. Open the chart and select K-40.",
                "把马铃薯、硼砂矿石和玻璃瓶合成样品。放进左侧槽位，点击“鉴定”，再在核素图中选中钾-40。");
        pair("exp_03_nuclide_chart.result",
                "Read N across and Z up. Their sum is the mass number A.",
                "横轴为中子数 N，纵轴为质子数 Z。两者之和是质量数 A。");
        pair("exp_04_half_life.title", "Half-life", "半衰期");
        pair("exp_04_half_life.goal",
                "Observe a daughter when an identified sample has at most 99%% parent left.",
                "观察已鉴定样品，等母体剩余量降至 99%% 或以下并出现子体。");
        pair("exp_04_half_life.steps",
                "Watch the analyzer or use the sample again. Try Tc-99m in Creative. After 30 game seconds about half remains. K-40 takes 600 seconds to halve.",
                "观察分析仪，或再次右键使用样品。创造模式可试锝-99m，30 游戏秒后母体约剩一半。钾-40 则需 600 秒。");
        pair("exp_04_half_life.result",
                "A half-life describes a population. No single nucleus has a countdown.",
                "半衰期描述大量原子核的统计规律，单个核没有固定倒计时。");
        pair("exp_05_criticality.title", "Blue pool", "池中蓝光");
        pair("exp_05_criticality.goal",
                "Stay within 12 blocks of a glowing pool sustaining 0.98 ≤ k ≤ 1.02 for 5 seconds.",
                "在控制器 12 格内观察。让池中有蓝光，且 0.98 ≤ k ≤ 1.02 连续保持 5 秒。");
        pair("exp_05_criticality.steps",
                "Follow the three pool layers in Blueprints. Keep the interlock on. Withdraw rods in steps to 5%% insertion, wait for the glow and watch k.",
                "按图搭好池体三层，保持联锁开启。逐步提棒至插入深度 5%%，等待蓝光出现并观察 k。");
        pair("exp_05_criticality.result",
                "At k = 1, neutron counts balance across generations. The game accepts a wider band.",
                "k = 1 表示相邻两代中子数平衡。游戏给实验留出了容差。");
        pair("exp_06_clean_power.title", "First FE", "首次发电");
        pair("exp_06_clean_power.goal",
                "Observe a working exchanger and turbine generating FE within 12 blocks of the controller.",
                "在控制器 12 格内观察换热器与汽轮机首次发电。");
        pair("exp_06_clean_power.steps",
                "Connect the loop as shown in Blueprints. Add a bucket of water to the exchanger. Start the pool. Read the FE/t meter and check the turbine's stored FE.",
                "按回路图接好设备，给换热器加一桶水，再启动池式堆。查看控制台上的 FE/t，右键汽轮机核对储能。");
        pair("exp_06_clean_power.result",
                "SCRAM stops generation. Stored energy can still be extracted.",
                "紧急停堆后停止发电，原有储能仍可输出。");
        pair("article.background.title", "Banana dose", "香蕉剂量");
        pair("article.background.body",
                "Cosmic rays and rocks contribute to background radiation. Food contains traces of K-40. One banana gives roughly 0.1 µSv, the informal banana equivalent dose. This is a comparison of scale. A meter reading in µSv/h describes a rate.",
                "宇宙射线和岩石都是本底辐射的来源。食物中也有少量钾-40。吃一根香蕉对应的剂量粗估为 0.1 µSv，俗称“香蕉等效剂量”，用来帮助理解量级。仪表上的 µSv/h 表示每小时的剂量率。");
        pair("article.background.note",
                "The counter still clicks away from the lab. The game uses a constant background for comparisons.",
                "离开实验区后，计数器仍偶尔响起。游戏采用固定本底，方便比较不同条件。");
        pair("article.radiations.title", "α, β, γ and n", "α、β、γ 与中子");
        pair("article.radiations.body",
                "An α particle is a helium nucleus. In β decay the nucleus emits an electron or a positron. A γ ray is a photon. Neutrons have no electric charge. Collisions with light nuclei in water or paraffin slow them down.",
                "α 粒子是氦核。β 衰变可放出电子或正电子。γ 射线是光子。中子不带电，和水或石蜡中的轻核碰撞会减速。");
        pair("article.radiations.note",
                "The analyzer groups both β signs together. A γ line can accompany a change of nuclear energy level.",
                "分析仪将两类 β 合并计数。原子核从高能级跃迁到低能级时可能伴随 γ 辐射。");
        pair("article.alara.title", "ALARA", "ALARA 原则");
        pair("article.alara.body",
                "Keep exposure as low as reasonably achievable. Shorter time reduces accumulated dose. More distance lowers the rate from a small source. Choose shielding for the radiation type and energy. The blocks here are illustrations only.",
                "在合理可行的范围内尽量降低照射。缩短时间可减少累积剂量，远离小型源可降低剂量率。屏蔽材料的选择与辐射种类、能量有关。这里的方块仅作示意。");
        pair("article.alara.note",
                "Compare the same channel at the same distance. Attenuation of one channel says little about the others.",
                "固定距离，比较同一通道的变化。某一通道衰减，不能说明其他通道也被同样削弱。");
        pair("article.fission.title", "Fission", "裂变与慢化");
        pair("article.fission.body",
                "A heavy nucleus can split into lighter fragments and release energy and neutrons. Some fragments decay later. In a thermal reactor the moderator slows neutrons, making another fission more likely in some fuels. Rods absorb neutrons.",
                "重核裂变成较轻的碎片，同时释放能量和中子。部分碎片还会继续衰变。在热中子堆中，慢化剂让中子减速，使某些燃料更容易再次发生裂变。控制棒吸收中子。");
        pair("article.fission.note",
                "The sample clock follows radioactive decay. It does not simulate the chain reaction in the pool.",
                "样品计时跟踪放射性衰变。池中的链式裂变由另一套模型演示。");
        pair("article.cherenkov.title", "Blue light", "切伦科夫蓝光");
        pair("article.cherenkov.body",
                "A charged particle can outrun the phase speed of light in water while remaining slower than light in vacuum. The light waves it induces overlap in a cone. More photons are emitted at short visible wavelengths, giving the glow a blue tint.",
                "带电粒子在水中的速度可能超过光在水中的相速度，但仍低于真空光速。它激起的光波沿锥面叠加。可见光中短波段的光子更多，因此呈现蓝色。");
        pair("article.cherenkov.note",
                "The game ties brightness to neutron flux under water. In reality, fast charged particles such as electrons produce the light.",
                "游戏用水下中子通量控制亮度。实际发光的是电子等高速带电粒子。");
        pair("article.defense.title", "Safety layers", "纵深防御");
        pair("article.defense.body",
                "Defense in depth combines prevention, detection, control and mitigation. Independent barriers and procedures limit the consequences if one fails. A shutdown interrupts a chain reaction. Real reactors still require decay heat removal.",
                "纵深防御把预防、监测、控制和后果缓解结合起来。独立的屏障与操作规程可在某一层失效时限制后果。停堆会中断链式反应，真实反应堆仍需排出衰变热。");
        pair("article.defense.note",
                "The pool checks water cover and limits. A trip latches the rods. Repairing a fault does not restart the core.",
                "池式堆会检查水层和运行限值。触发停堆后控制棒锁定，修好故障也不会自行重启。");
        pair("nuclide.u238",
                "This long chain ends at stable Pb-206. Its first step removes two protons and two neutrons.",
                "这条长链最终到达稳定的铅-206。第一步就失去两个质子和两个中子。");
        pair("nuclide.th234",
                "Its main β⁻ branch feeds Pa-234m. The m marks an excited nuclear state.",
                "主要的 β⁻ 分支生成镤-234m。m 表示寿命较长的激发态。");
        pair("nuclide.pa234",
                "This is the ground state. It shares N and Z with Pa-234m but has a different half-life.",
                "这是基态。它与镤-234m 的 N、Z 相同，半衰期却不同。");
        pair("nuclide.u234",
                "Compare U-238. The two have the same proton count, but this nucleus has four fewer neutrons.",
                "与铀-238 相比，质子数相同，中子数少四个。");
        pair("nuclide.th230",
                "Its α decay moves two columns left and two rows down on the chart.",
                "一次 α 衰变让它在图上向左移两格，再向下移两格。");
        pair("nuclide.ra226",
                "Its daughter Rn-222 is a noble gas and can move away from the parent material.",
                "它的子体氡-222 是稀有气体，可以离开母体材料。");
        pair("nuclide.rn222",
                "A gaseous link in the uranium series. Its α decay produces Po-218.",
                "铀系中的气态成员。它经 α 衰变生成钋-218。");
        pair("nuclide.po218",
                "The next main step is Pb-214. Several more steps lead to Pb-210.",
                "主要分支先到铅-214，再经数次衰变到达铅-210。");
        pair("nuclide.pb210",
                "Its β⁻ decay begins the last stretch via Bi-210 and Po-210 to stable lead.",
                "它经 β⁻ 衰变到铋-210，随后经钋-210 到达稳定的铅。");
        pair("nuclide.pb206",
                "This stable endpoint stays in the sample. It has no decay clock.",
                "作为稳定终点，它会留在样品中，不再继续衰变。");
        pair("nuclide.u235",
                "Its own α decay differs from the fission that a neutron can induce.",
                "自发的 α 衰变与中子诱发的裂变是两种不同过程。");
        pair("nuclide.u239",
                "Its mass number stays 239 when a neutron changes into a proton during β⁻ decay.",
                "β⁻ 衰变中一个中子变为质子，质量数仍是 239。");
        pair("nuclide.np239",
                "Compare the three A = 239 cards. Each β⁻ step changes Z by one.",
                "比较三张 A = 239 的卡片。每次 β⁻ 衰变使 Z 增加一。");
        pair("nuclide.pu239",
                "Its α daughter is U-235. Fissile nuclei can also decay without induced fission.",
                "α 衰变子体是铀-235。易裂变核素本身也会自发衰变。");
        pair("nuclide.th232",
                "A separate natural series starts here and ends at stable Pb-208.",
                "它是另一条天然衰变系的起点，终点为稳定的铅-208。");
        pair("nuclide.k40",
                "Most decays lead to Ca-40. Electron capture can instead produce Ar-40 and a γ ray.",
                "大多数衰变生成钙-40。电子俘获分支可生成氩-40，并伴随 γ 射线。");
        pair("nuclide.c14",
                "This carbon isotope decays into nitrogen. Its loss over time enables radiocarbon dating.",
                "这种碳同位素会衰变成氮。放射性碳测年利用其含量随时间减少的规律。");
        pair("nuclide.co60",
                "β⁻ decay often leaves nickel excited. Two characteristic γ rays follow.",
                "β⁻ 衰变后镍核常处于激发态，随后发出两条特征 γ 射线。");
        pair("nuclide.cs137",
                "Most decays feed Ba-137m. That daughter produces the familiar 662 keV γ line.",
                "大多生成钡-137m。常见的约 662 keV γ 谱线来自该子体。");
        pair("nuclide.i131",
                "An iodine nucleus becomes xenon by β⁻ decay. A γ ray often follows.",
                "碘核通过 β⁻ 衰变成为氙核，常伴有 γ 射线。");
        pair("nuclide.xe135",
                "A fission product with a strong tendency to absorb slow neutrons. Its decay makes Cs-135.",
                "这种裂变产物容易吸收慢中子。它经衰变成为铯-135。");
        pair("nuclide.mo99",
                "Most decays populate Tc-99m. The daughter can build up even while it decays.",
                "大部分衰变生成锝-99m。子体自身也在衰变，但总量仍可能先上升。");
        pair("nuclide.tc99m",
                "This excited state shares a square with Tc-99. The main transition changes neither N nor Z.",
                "该激发态与锝-99 共用一格。主要跃迁既不改变 N，也不改变 Z。");
        pair("nuclide.tc99",
                "The ground state lives much longer than Tc-99m. It eventually decays to stable ruthenium.",
                "基态寿命远长于锝-99m，最终衰变为稳定的钌。");
        pair("nuclide.am241",
                "Emits 5.486 MeV alpha particles and a 59.5 keV gamma line; the classic alpha calibration source for surface-barrier and diamond detectors.",
                "发射 5.486 MeV α 粒子与 59.5 keV 低能 γ 射线，是金硅面垒与金刚石探测器的经典 α 刻度源。");
        pair("nuclide.fe55",
                "Decays by pure electron capture to stable Mn-55, emitting a sharp 5.90 keV Mn K-alpha X-ray used to calibrate Silicon PIN and N-type HPGe detectors.",
                "通过纯电子俘获衰变为稳定的锰-55，释放 5.90 keV 锰 K-α 特征 X 射线，专用于硅 PIN 与 N 型薄窗高纯锗刻度。");
        pair("nuclide.au198",
                "Produced by thermal neutron capture Au-197(n,gamma)Au-198 (98.65 b). Its signature 411.8 keV gamma line lets an HPGe spectrometer measure absolute neutron flux!",
                "由天然金-197 俘获热中子生成（98.65 靶），发射标志性 411.8 keV γ 射线，是配合高纯锗反推绝对中子通量的活化金标准！");
        pair("nuclide.la138",
                "Primordial natural isotope (0.09% of La) inside LaBr₃(Ce) crystals! Emits 1435.8 keV (EC) and 788.7 keV (β⁻) intrinsic self-background peaks even inside an empty lead shield.",
                "存在于溴化镧 LaBr₃(Ce) 晶体中的天然长寿命同位素（占天然镧 0.09%），在空铅室中会自发呈现 1435.8 keV 与 788.7 keV 本征自本底双峰！");
        pair("nuclide.mn56",
                "Produced by neutron capture Mn-55(n,gamma)Mn-56 inside a Manganese Sulphate Bath! Counting its 846.8 keV gamma line directly calibrates absolute neutron source emission rate (s⁻¹).",
                "在硫酸锰浴池中由锰-55俘获热中子活化生成！精确测量其 846.8 keV γ 活度即可直接溯源中子源绝对发射率（s⁻¹）。");
        pair("nuclide.cf252",
                "Primary spontaneous-fission neutron metrology standard (2.13 MeV Watt fission spectrum, ~3.76 neutrons/fission). Calibrated in the Manganese Bath and ISO 8529 Shadow Cone Hall.",
                "国际标准自发裂变中子计量基准源（平均能量 2.13 MeV 裂变谱），广泛用于硫酸锰浴池发射率标定与 ISO 8529 影锥校准大厅。");
        pair("nuclide.eu152",
                "The gold-standard multi-line gamma efficiency calibrator (121.8, 344.3, 778.9, 964.1, 1408.0 keV) spanning the full HPGe energy range for log-log efficiency curve fitting.",
                "高纯锗全能峰效率刻度的黄金多线标准源（覆盖 121.8 至 1408.0 keV 五条主峰），专用于宽能区探测效率曲线拟合。");
        pair("nuclide.lu177",
                "Leading reactor-produced theranostic beta emitter (6.65 d, 208 keV γ) powering targeted Lu-177 PSMA & DOTATATE cancer therapy.",
                "核反应堆辐照产出的前沿诊疗一体化核素（6.65 天，β⁻ + 208 keV γ），驱动靶向肿瘤治疗药物 ¹⁷⁷Lu-PSMA。");
        pair("nuclide.ga68",
                "Short-lived 67.7 min positron emitter paired with Lu-177 in theranostic PET imaging to locate tumors before therapy.",
                "短寿命（67.7 分钟）正电子发射核素，常与 Lu-177 组成诊疗一体化“先 PET 定位、后精准杀伤”黄金搭档。");
        pair("nuclide.c11",
                "Ultra-short 20.4 min positron emitter requiring an on-site hospital cyclotron right beside the PET scanner!",
                "超短寿命（20.4 分钟）正电子核素，直观解释为何大型核医学中心必须在 PET 机房旁自建回旋加速器现制现用！");
        pair("nuclide.at211",
                "Cyclotron-produced Targeted Alpha Therapy (TAT) nuclide releasing high-LET 5.87 / 7.45 MeV alphas confined to just a few cancer cells!",
                "回旋加速器打靶制备的靶向 α 治疗核素，释放极高传能线密度（5.87 / 7.45 MeV）α 粒子精准摧毁微小病灶！");
        pair("nuclide.xe136",
                "Ultra-pure noble-gas target filling deep-underground PandaX-4T & XENONnT dual-phase TPCs searching for WIMP dark matter and neutrinoless double-beta decay!",
                "充注锦屏 PandaX-4T 等深地双相时间投影室的超高纯液氙靶材，专用于暗物质核反冲搜寻与无中微子双 β 衰变前沿实验！");
        pair("nuclide.sn132",
                "Extremely neutron-rich doubly magic nucleus (Z = 50, N = 82) isolated at HIAF/FRIB radioactive ion beam separators; key benchmark for r-process nucleosynthesis!",
                "位于双幻数闭壳层（Z=50，N=82）的极丰中子奇异核，在 HIAF/FRIB 放射性核束磁刚度谱仪中分离，是快中子俘获 r-过程核天体物理关键锚点！");
        pair("nuclide.gd157",
                "Possesses an extraordinary 254,000-barn thermal neutron capture cross section! Doped into JUNO/Daya Bay neutrino liquid scintillators for delayed ~8 MeV gamma IBD tagging and used as reactor burnable poison.",
                "拥有高达 254,000 靶的惊人热中子俘获截面！既掺入江门 JUNO/大亚湾液闪捕获反 β 衰变延迟中子（释放 ~8 MeV γ），也广泛用于核反应堆可燃毒物！");
        pair("nuclide.pu240",
                "Even-mass plutonium isotope produced by neutron capture on Pu-239 in power reactors. Its high spontaneous-fission neutron rate lets IAEA safeguards distinguish reactor-grade (>19% Pu-240) from weapons-grade (<7%) plutonium via passive neutron multiplicity!",
                "动力堆中由 Pu-239 俘获中子生成的偶质量钚同位素。因其自发裂变中子率极高，IAEA 核保障借被动中子多重性计数精准区分民用反应堆级（>19% Pu-240）与武器级钚！");
        pair("nuclide.sm149",
                "Stable fission-product neutron poison (40,140 barns) that builds up after shutdown and never decays away — shaping long-term PWR core loading and burnable poison optimization alongside Xe-135!",
                "拥有 40,140 靶热中子截面的稳定裂变产物毒物：停堆后从 Pm-149 持续积累且永不衰变消失，与 Xe-135 共同决定压水堆换料设计与可燃毒物布置！");
        pair("nuclide.ni56",
                "Doubly magic (Z=28, N=28) radioactive nickel forged in silicon-burning Type Ia supernovae! Its decay chain Ni-56 (6.1 d) → Co-56 (77 d) → stable Fe-56 powers supernova light curves for months and produces most iron in our blood!",
                "在 Ia 型超新星硅燃烧爆发中诞生的双幻数（Z=28,N=28）放射性核素！其衰变链 ⁵⁶Ni(6.1天)→⁵⁶Co(77天)→稳定 ⁵⁶Fe 点亮了数月之久的超新星光变曲线，并锻造了宇宙间绝大部分铁元素！");
        pair("nuclide.cm244",
                "Long-lived minor actinide (18.1 a, 5.805 MeV α → Pu-240) driving long-term spent-fuel radiotoxicity — prime target for subcritical ADS fast-neutron transmutation!",
                "长寿命次锕系核素（18.1 年，5.805 MeV α 衰变至 Pu-240），是乏燃料万年放射毒性的主要来源，也是 ADS 次临界快谱嬗变的核心目标！");
        pair("nuclide.kr85",
                "Radioactive fission-product noble gas (10.76 a, 514 keV γ → stable Rb-85) released during spent-fuel chopping and monitored globally by IAEA nuclear safeguards!",
                "乏燃料剪切后处理过程中释放的放射性裂变惰性气体（10.76 年，514 keV γ 衰变至稳定 Rb-85），是 IAEA 国际核保障监测的关键标志核素！");
        pair("tab.fusion_atlas", "Fusion", "聚变图谱");
        pair("stage5", "S5", "五期");
        pair("fatlas.progress", "Fusion Facilities  %s / %s  (%s Live)", "聚变大科学图谱  %s / %s  (已实装 %s)");
        pair("fatlas.col_mcf", "Magnetic (MCF · 7)", "磁约束 (MCF · 7)");
        pair("fatlas.col_other", "ICF & Eng. (3)", "惯性 / 工程 (3)");
        pair("fatlas.legend_mcf", "Magnetic Confinement", "磁约束路线");
        pair("fatlas.legend_icf", "Inertial Confinement", "惯性约束路线");
        pair("fatlas.legend_eng", "Engineering Platform", "聚变工程平台");
        pair("fatlas.legend_recorded", "Observed in World", "已实地观测");
        pair("fatlas.part2", "3.0.0 Pt.2", "3.0二期");
        pair("fatlas.non_commercial", "Scientific / Experimental Device — NOT a Commercial Power Plant", "大科学实验装置 / 工程平台 — 尚未成为商用发电堆");
        pair("fatlas.ref", "Sites · %s", "代表装置 · %s");
        pair("fatlas.site.tokamak_superconducting", "ITER / BEST / HL-3 / EAST / KSTAR / JT-60SA / JET", "ITER / BEST / HL-3 / EAST / KSTAR / JT-60SA / JET");
        pair("fatlas.site.tokamak_hts_compact", "SPARC (CFS · REBCO 12 T)", "SPARC（CFS · REBCO 12 T）");
        pair("fatlas.site.tokamak_copper", "J-TEXT / DIII-D / ASDEX-U / TCV / SUNIST", "J-TEXT / DIII-D / ASDEX-U / TCV / SUNIST");
        pair("fatlas.site.stellarator", "Wendelstein 7-X / LHD", "文德尔施泰因 7-X / LHD");
        pair("fatlas.site.spherical_tokamak", "NSTX-U / MAST-U / EXL-50U", "NSTX-U / MAST-U / EXL-50U");
        pair("fatlas.site.reversed_field_pinch", "KTX / RFX-mod / MST", "KTX（科大一环）/ RFX-mod / MST");
        pair("fatlas.site.magnetic_mirror", "GDT / WHAM", "GDT / WHAM 磁镜");
        pair("fatlas.site.laser_icf", "NIF / Shenguang III / LMJ", "NIF / 神光三号 / LMJ");
        pair("fatlas.site.z_pinch", "Sandia Z / Chinese pulsed-power research", "桑迪亚 Z / 中国电磁驱动聚变平台");
        pair("fatlas.site.craft_engineering", "CRAFT (fusion engineering)", "CRAFT（夸父聚变工程研究设施）");
        pair("atlas.site.pwr", "Hualong One / AP1000", "华龙一号 / AP1000");
        pair("atlas.site.smr_integral", "ACP100 Linglong One / NuScale", "玲龙一号 ACP100 / NuScale");
        pair("fatlas.short.tokamak_superconducting", "Supercond. Tok", "超导托卡马克");
        pair("fatlas.short.tokamak_hts_compact", "HTS SPARC", "高温超导高场");
        pair("fatlas.short.tokamak_copper", "Copper J-TEXT", "铜线圈托卡马克");
        pair("fatlas.short.stellarator", "Stellarator", "仿星器 W7-X");
        pair("fatlas.short.spherical_tokamak", "Spherical ST", "球形环 ST");
        pair("fatlas.short.reversed_field_pinch", "RFP (KTX)", "反场箍缩 RFP");
        pair("fatlas.short.magnetic_mirror", "Mag. Mirror", "串级磁镜");
        pair("fatlas.short.laser_icf", "Laser ICF", "激光惯性约束");
        pair("fatlas.short.z_pinch", "Z-Pinch", "Z-箍缩装置");
        pair("fatlas.short.craft_engineering", "CRAFT Platform", "CRAFT 夸父");
        pair("fatlas.axes.tokamak_superconducting", "MCF · LTS NbTi/Nb3Sn · 15×11×15 · Steady H-Mode / D-T Burn", "磁约束 · 低温超导 · 15×11×15 · 长脉冲稳态 / D-T 燃烧");
        pair("fatlas.desc.tokamak_superconducting", "Mainstream toroidal magnetic confinement using liquid-helium superconducting coils. China's EAST and Korea's KSTAR lead 1000 s+ steady-state H-mode physics; HL-3, JT-60SA, JET, ITER and BEST advance high-parameter D-T burning plasmas.", "最成熟的磁约束主流路线。国内 EAST（东方超环）保持上千秒长脉冲 H 模记录，HL-3（中国环流三号）与在建 BEST 面向燃烧等离子体；国际有 ITER、JT-60SA、KSTAR 与退役的 JET。");
        pair("fatlas.challenge.tokamak_superconducting", "Challenge: Requires 4.2 K cryoplants, massive tungsten divertor exhaust (10+ MW/m²), and disruption avoidance; Q_plasma >> 1 is still distinct from net commercial grid electricity (Q_wall).", "工程门槛：需 4.2 K 液氦制冷、承受高热流的钨偏滤器与破裂防控；物理增益 Q_plasma 不等于整厂商业净发电。");
        pair("fatlas.axes.tokamak_hts_compact", "MCF · HTS REBCO 12 T · 9×7×9 · Compact High-Field", "磁约束 · 高温超导 REBCO 12 T · 9×7×9 · 紧凑高场");
        pair("fatlas.desc.tokamak_hts_compact", "Uses second-generation REBCO high-temperature superconducting magnets to double on-axis field up to 12 T. Because fusion power scales strongly with B^4, SPARC targets Q > 2 in a much smaller footprint than ITER.", "采用 REBCO 高温超导磁体将轴向磁场推升至 12 T。借助聚变功率密度对强磁场的剧烈缩放效应（∝ B⁴），美国 CFS 的 SPARC 目标在远小于 ITER 的体积内实现高增益。");
        pair("fatlas.challenge.tokamak_hts_compact", "Challenge: Extreme electromagnetic Lorentz stresses on compact coils and concentrated first-wall neutron/heat loads; startup prototypes remain under active experimental validation.", "工程门槛：极高洛伦兹电磁应力与紧凑第一壁高热流密度；商业初创原型仍处实验验证阶段。");
        pair("fatlas.axes.tokamak_copper", "MCF · Water-Cooled Copper · 11×7×11 · Cryo-Free Pulse", "磁约束 · 常规铜线圈 · 11×7×11 · 免低温短脉冲实验");
        pair("fatlas.desc.tokamak_copper", "Conventional resistive copper-coil tokamaks such as China's J-TEXT, SUNIST, NCST and international user facilities DIII-D, ASDEX Upgrade, WEST and TCV excel at flexible plasma shaping, divertor physics and disruption control studies.", "华中科大 J-TEXT、SUNIST、NCST 以及国际用户装置 DIII-D、ASDEX Upgrade、WEST、TCV 等中小型/常规磁体装置无需昂贵液氦制冷，擅长等离子体位形、偏滤器与基础控制物理实验。");
        pair("fatlas.challenge.tokamak_copper", "Challenge: Resistive I²R Joule heating rapidly warms copper coils and draws heavy pulsed grid power, strictly limiting discharge pulse duration.", "工程门槛：铜线圈焦耳热（I²R）温升迅速且耗电巨大，仅能进行短脉冲放电，无法直接稳态运行。");
        pair("fatlas.axes.stellarator", "MCF · 3D Twisted Coils · 15×9×15 · Ip = 0 Disruption-Free", "磁约束 · 三维扭曲线圈 · 15×9×15 · 零电流无破裂稳态");
        pair("fatlas.desc.stellarator", "Germany's Wendelstein 7-X and Japan's LHD generate rotational magnetic transform solely with sculpted 3D non-planar external coils — eliminating the central solenoid and net plasma current (Ip = 0).", "德国 W7-X 与日本 LHD 完全依赖精密的三维扭曲外部磁体产生磁面扭转，无需中央螺线管、等离子体净电流为零（Ip = 0），是天然稳态的主流备选路线。");
        pair("fatlas.challenge.stellarator", "Challenge: Immune to current-driven disruptions and naturally steady-state, but demands millimeter-precision 3D coil fabrication and mandatory external RF/NBI heating.", "工程门槛：天然免疫电流驱动大破裂且适合稳态运行，但三维非平面超导磁体加工装配精度要求极高，且无法靠欧姆电流自加热。");
        pair("fatlas.axes.spherical_tokamak", "MCF · Low Aspect Ratio R/a < 1.8 · 11×9×11 · High β (32%)", "磁约束 · 苹果核低纵横比 · 11×9×11 · 超高 β 极限");
        pair("fatlas.desc.spherical_tokamak", "Shaped like a cored apple around a slender central post (NSTX-U, MAST-U, China's EXL-50U), spherical tokamaks sustain plasma pressure ratios (β ~ 20–35%) far above conventional tokamaks (~6%).", "美国 NSTX-U、英国 MAST-U 与国内新奥 EXL-50U 呈紧凑“去核苹果”构型，比压极限（β 可达 20%–35%）远高于常规托卡马克（约 6%），磁能利用效率极高。");
        pair("fatlas.challenge.spherical_tokamak", "Challenge: The narrow central column leaves minimal room for neutron shielding and superconducting coil space, complicating high-flux D-T operation.", "工程门槛：极细中心柱难以容纳厚中子屏蔽与超导磁体，强中子 D-T 燃烧时中心柱辐照与散热压力大。");
        pair("fatlas.axes.reversed_field_pinch", "MCF · Edge Bφ Reversal (F < 0) · 13×5×13 · Dynamo Self-Org", "磁约束 · 边界反场 (F < 0) · 13×5×13 · 磁流体自组织");
        pair("fatlas.desc.reversed_field_pinch", "Devices like China's KTX (USTC), Italy's RFX-mod and USA's MST rely primarily on poloidal field from strong plasma current; self-organized MHD dynamo currents spontaneously reverse the toroidal field at the edge (F < 0).", "中国科大 KTX（科大一环）、意大利 RFX 与美国 MST 主要依靠强等离子体电流产生的极向磁场约束，自组织发电机效应使等离子体边界的环向磁场 Bφ 自动反向（F < 0）。");
        pair("fatlas.challenge.reversed_field_pinch", "Challenge: Compact with modest external magnet requirements and strong ohmic heating, but higher edge magnetic turbulence shortens energy confinement time.", "工程门槛：外部磁体成本低且欧姆加热强，但边界磁流体湍流涨落明显，能量约束时间较托卡马克偏短。");
        pair("fatlas.axes.magnetic_mirror", "MCF · Open Linear Bottle · 7×7×15 · Loss Cone sin²θ = 1/Rm", "磁约束 · 开放线性磁瓶 · 7×7×15 · 损失锥 sin²θ = 1/Rm");
        pair("fatlas.desc.magnetic_mirror", "Open linear magnetic traps (GDT, WHAM) pinch plasma between strong end-plug mirror coils. Particles with pitch angles outside the loss cone reflect back into the central cell without toroidal curvature.", "开放式线性磁镜（如 GDT、WHAM）依靠两端巨型强场端塞线圈形成磁瓶反射带电粒子，结构简单直白、工程可达性好且零净等离子体电流。");
        pair("fatlas.challenge.magnetic_mirror", "Challenge: Particles scattered into the axial loss cone escape out the ends; raising mirror ratio Rm shrinks end losses and requires tandem electrostatic/ambipolar plugging.", "工程门槛：速度方向落入损失锥（sin²θ = 1/Rm）的粒子会从两端泄漏，需不断提升磁镜比与端塞抑制技术。");
        pair("fatlas.axes.laser_icf", "ICF · 10 m Sphere · Indirect Hohlraum · Q_target vs Q_wall", "惯性约束 · 10 米靶室球壳 · 黑腔内爆 · 靶增益 vs 壁插增益");
        pair("fatlas.desc.laser_icf", "USA's NIF, China's Shenguang (神光) laser facilities and France's LMJ converge ultra-high-power laser pulses onto a millimeter gold Hohlraum to implode a cryogenic D-T pellet. NIF achieved Q_target > 1 (~1.54) in Dec 2022.", "美国 NIF、中国神光系列激光装置与法国 LMJ 将数十至上百路强激光汇聚射向毫米级金黑腔，用 X 射线对称压缩低温 DT 靶丸。NIF 已实现科学靶增益 Q_target > 1。");
        pair("fatlas.challenge.laser_icf", "Challenge: Flashlamp-pumped glass lasers convert < 1% of wall-plug electricity into laser light (Q_wall ~ 0.01), and high-repetition target manufacturing remains an active frontier.", "工程门槛：激光系统壁插电光效率不足 1%（整机 Q_wall 约 0.01），更多面向高能量密度与基础聚变物理研究。");
        pair("fatlas.axes.z_pinch", "ICF · 20–26 MA Pulse · Radial Marx Deck · P_B ∝ I²/r²", "惯性约束 · 20–26 MA 脉冲 · 放射状脉冲平台 · P_B ∝ I²/r²");
        pair("fatlas.desc.z_pinch", "Sandia's Z Machine and Chinese electromagnetic-drive platforms discharge > 20 MA in ~100 ns through a central wire array or magnetized liner, generating mega-bar azimuthal magnetic pinch pressures (Bθ = μ₀I/2πr).", "美国桑迪亚 Z 装置与国内大型电磁驱动平台在百纳秒内向中心丝阵/套筒释放 20–26 MA 巨脉冲电流，利用强大角向磁压（P_B ∝ I²/r²）将中心等离子体向内剧烈压缩。");
        pair("fatlas.challenge.z_pinch", "Challenge: Single-shot destructive target hardware must be rebuilt between pulses; excels at intense X-ray generation and extreme high-energy-density physics.", "工程门槛：单发脉冲摧毁中心靶区，重频运行与能量回收仍是长期前沿挑战。");
        pair("fatlas.axes.craft_engineering", "Engineering Testbed · Non-Burning · Magnet / Divertor / Blanket", "聚变工程平台 · 不直接聚变点火 · 磁体 / 偏滤器 / 包层测试");
        pair("fatlas.desc.craft_engineering", "China's CRAFT (夸父, Hefei) is a comprehensive engineering research facility — NOT a plasma-firing tokamak — dedicated to qualifying superconducting TF/CS magnets, 20 MW/m² tungsten divertors, tritium blankets and remote handling.", "合肥 CRAFT（夸父，聚变堆主机关键系统综合研究设施）并非直接放电点火的托卡马克，而是专门攻克超导磁体、20 MW/m² 偏滤器、产氚包层与遥操作维护的国家级工程平台。");
        pair("fatlas.challenge.craft_engineering", "Challenge: Demonstrates that commercial fusion requires solving cryogenic magnet quench, plasma-facing material endurance and tritium self-sufficiency (TBR > 1.05) alongside plasma physics.", "核心科普意义：让参观者明白，从实验聚变走向实用发电，不仅要突破等离子体物理，更要攻克材料、磁体与氚循环工程难关。");

        pair("exp_28_grand_tokamak.title", "Tokamak triad", "托卡马克三路线");
        pair("exp_28_grand_tokamak.goal", "Inspect a 1:1 Superconducting Tokamak (ITER/EAST) and compare with HTS SPARC or Copper J-TEXT.", "实地观测 1:1 超导托卡马克（ITER/EAST），并对比高温超导 SPARC 或铜线圈 J-TEXT。");
        pair("exp_28_grand_tokamak.steps", "Run /nucleolab demo iter_tokamak (or east_tokamak) and open its console, then inspect sparc_tokamak or jtext_tokamak.", "执行 /nucleolab demo iter_tokamak（或 east_tokamak）打开主控台，再对比观测 sparc_tokamak 或 jtext_tokamak。");
        pair("exp_28_grand_tokamak.result", "Compare Q_plasma against wall-plug Q_wall, cryo requirements, and copper coil Joule heating.", "对比物理增益 Q_plasma 与壁插增益 Q_wall、液氦需求及铜线圈焦耳温升极限。");
        pair("article.grand_tokamak.title", "Tokamak magnets", "托卡马克与磁体路线");
        pair("article.grand_tokamak.body", "Tokamaks lead magnetic confinement worldwide, yet differ sharply by magnet technology: copper coils (J-TEXT) skip cryogenics at the cost of short Joule pulses, LTS superconductors (EAST, KSTAR, ITER, BEST) enable steady H-mode, and HTS REBCO coils (SPARC) pack 12 T fields into compact cores.", "托卡马克是投入最多、最成熟的磁约束主线，但不同磁体路线特点迥异：铜线圈（J-TEXT）免低温却受焦耳热限脉冲；低温超导（EAST/KSTAR/ITER/BEST）实现稳态 H 模；高温超导 REBCO（SPARC）则以 12 T 超强磁场换取紧凑体积。");
        pair("article.grand_tokamak.note", "All current tokamaks are experimental devices; even Q_plasma >= 5 burning plasmas must overcome wall-plug conversion, cryoplant and tritium-breeding losses before commercial power.", "现役与在建托卡马克均属科学实验装置；即便物理增益 Q_plasma ≥ 5，走向商用仍需跨越整机壁插损耗、材料耐辐照与氚自持门槛。");

        pair("exp_29_stellarator_and_st.title", "Twist vs apple", "仿星器与球形环");
        pair("exp_29_stellarator_and_st.goal", "Compare a zero-current Stellarator (W7-X) with a high-β Spherical Tokamak (NSTX-U).", "对比零电流无破裂仿星器（W7-X）与高 β 苹果核球形托卡马克（NSTX-U）。");
        pair("exp_29_stellarator_and_st.steps", "Inspect /nucleolab demo stellarator_w7x (note Ip = 0 and 5-fold twisted plasma), then inspect /nucleolab demo spherical_tokamak (note β > 14%).", "观测 /nucleolab demo stellarator_w7x（确认零电流与五周期扭曲等离子体），再观测 /nucleolab demo spherical_tokamak（确认 β > 14%）。");
        pair("exp_29_stellarator_and_st.result", "See how 3D coil shaping removes disruptions while low aspect ratio dramatically raises the β ceiling.", "体会三维扭曲磁体消除大破裂与低纵横比大幅抬高 β 极限两种截然不同的磁约束智慧。");
        pair("article.stellarator_st.title", "Stellarators & STs", "仿星器与球形环");
        pair("article.stellarator_st.body", "Stellarators (W7-X, LHD) eliminate net plasma current with twisted 3D coils, achieving inherent steady-state stability without current disruptions. Spherical tokamaks (NSTX-U, MAST-U, EXL-50U) compress the torus into a cored apple, pushing stable β above 25%.", "仿星器（W7-X、LHD）用精密三维扭曲磁体替代中心螺线管，净电流为零、天然稳态无大破裂；球形环（NSTX-U、MAST-U、EXL-50U）则把环压缩成去核苹果，将稳定比压 β 上限推高至 25%–35%。");
        pair("article.stellarator_st.note", "Both routes highlight engineering trade-offs: millimeter-accurate 3D magnets for stellarators versus tight central-column shielding space for spherical tokamaks.", "两条路线各有取舍：仿星器难在三维超导线圈精密制造，球形环难在细中心柱的散热与中子屏蔽空间。");

        pair("exp_30_rfp_and_mirror.title", "Pinch & mirror", "反场箍缩与磁镜");
        pair("exp_30_rfp_and_mirror.goal", "Observe edge field reversal (F < 0) in an RFP (KTX) and loss-cone trapping in a Magnetic Mirror.", "在反场箍缩（KTX）观测边界反场（F < 0），并在串级磁镜观察损失锥约束。");
        pair("exp_30_rfp_and_mirror.steps", "Inspect /nucleolab demo rfp_ktx and /nucleolab demo magnetic_mirror. Adjust Rm on the mirror console to see loss-cone leakage shrink.", "依次观测 /nucleolab demo rfp_ktx 与 /nucleolab demo magnetic_mirror，并调节磁镜控制台的磁镜比 Rm 观察损失锥变化。");
        pair("exp_30_rfp_and_mirror.result", "Both expand plasma physics intuition beyond mainstream tokamaks.", "两类非主流磁约束构型共同构成了磁约束等离子体物理的完整版图。");
        pair("article.rfp_mirror.title", "RFP & open mirrors", "反场箍缩与开放磁镜");
        pair("article.rfp_mirror.body", "In a Reversed-Field Pinch (KTX, RFX, MST), plasma self-organization reverses the edge toroidal field (F < 0) under strong ohmic current. Tandem Magnetic Mirrors (GDT, WHAM) abandon the torus altogether, trapping plasma between strong end-plug coils governed by the loss cone sin²θ = 1/Rm.", "反场箍缩（KTX、RFX、MST）依靠强等离子体电流自组织使边界环向磁场反向（F < 0）；串级磁镜（GDT、WHAM）则完全放弃环形结构，靠两端强场端塞线圈形成开放磁瓶，粒子约束受损失锥 sin²θ = 1/Rm 支配。");
        pair("article.rfp_mirror.note", "Higher mirror ratios narrow the axial loss cone and raise confinement time, while RFP dynamo fluctuations trade shorter confinement for compact low-field magnets.", "提高磁镜比可收窄两端损失锥并延长约束时间，而反场箍缩则以较轻外部磁体换取自组织欧姆加热，同时伴随更强磁流体涨落。");

        pair("exp_31_laser_icf_ignition.title", "Target vs wall", "激光靶点火与壁插");
        pair("exp_31_laser_icf_ignition.goal", "Achieve scientific target gain Q_target >= 1 inside a 10m Laser ICF sphere and contrast it with Q_wall.", "在 10 米激光靶室球壳内达成科学靶点火 Q_target ≥ 1，并对比整机壁插增益 Q_wall。");
        pair("exp_31_laser_icf_ignition.steps", "Run /nucleolab demo laser_icf_nif, open the console after the 2.05 MJ Gold Hohlraum shot, and compare Direct Drive symmetry.", "执行 /nucleolab demo laser_icf_nif，在 2.05 MJ 金黑腔打靶后打开主控台，并对比直接驱动对称性。");
        pair("exp_31_laser_icf_ignition.result", "Understand why NIF's historic Q_target ~ 1.54 milestone still has Q_wall ~ 0.01.", "真正理解为什么 NIF 著名的 Q_target ≈ 1.54 科学点火距离商用供电（Q_wall）仍有巨大工程跨越。");
        pair("article.laser_icf.title", "Laser ICF & hohlraums", "激光惯性约束与黑腔");
        pair("article.laser_icf.body", "Facilities like NIF, China's Shenguang (神光) and France's LMJ compress a millimeter cryogenic D-T pellet with synchronized nanosecond laser pulses. In indirect drive, UV beams heat a gold Hohlraum cylinder into a uniform X-ray bath that drives a symmetric implosion.", "美国 NIF、中国神光系列与法国 LMJ 用纳秒级高能激光同步压缩毫米级低温 DT 靶丸。间接驱动中，紫外激光先加热金黑腔产生均匀 X 射线辐射场，从而大幅提升内爆对称性。");
        pair("article.laser_icf.note", "Because glass laser amplifiers convert less than 1% of wall-plug electricity into UV light, target ignition (Q_target > 1) is a scientific physics breakthrough rather than a power plant.", "由于玻璃激光放大器壁插效率不足 1%，靶增益大于 1 属于重大基础物理里程碑，而非商用并网发电。");

        pair("exp_32_z_pinch_pressure.title", "Mega-bar pinch", "兆巴电磁 Z-箍缩");
        pair("exp_32_z_pinch_pressure.goal", "Discharge a 20+ MA Z-Pinch pulse exceeding 50 MBar magnetic pinch pressure.", "在放射状 Z-箍缩平台释放 20 MA 以上巨脉冲，达成超过 50 MBar 磁箍缩压。");
        pair("exp_32_z_pinch_pressure.steps", "Run /nucleolab demo z_pinch, open the console, and test how doubling current I or halving radius r quadruples P_B.", "执行 /nucleolab demo z_pinch 打开主控台，验证电流翻倍或压缩半径减半如何让磁压精准放大 4 倍。");
        pair("exp_32_z_pinch_pressure.result", "See Lorentz J × B electromagnetic implosion power extreme X-ray & HEDP research.", "直观体会洛伦兹力 J×B 电磁压缩如何驱动强 X 射线与高能量密度物理实验。");
        pair("article.z_pinch.title", "Z-Pinch pulsed power", "Z-箍缩电磁驱动");
        pair("article.z_pinch.body", "Sandia's Z Machine and Chinese electromagnetic-drive platforms store tens of megajoules in radial Marx banks and discharge > 20 MA in ~100 ns through a central wire array or magnetized liner. The azimuthal magnetic field Bθ = μ₀I/(2πr) generates tens to hundreds of megabars of inward pinch pressure.", "桑迪亚 Z 装置与国内电磁驱动平台在放射状马克思银行中储能数十兆焦，百纳秒内向中心丝阵或磁化套筒释放超 20 MA 电流，产生的角向磁场 Bθ = μ₀I/(2πr) 形成近百兆巴的剧烈径向箍缩压。");
        pair("article.z_pinch.note", "Because pinch pressure scales strictly as I²/r², each shot destroys the central target hardware, making Z-pinches premier single-shot X-ray and high-energy-density facilities.", "由于磁压严格按 I²/r² 缩放，每次放电都会摧毁中心丝阵靶区，使其成为高能量密度物理与强 X 射线研究利器。");

        pair("exp_33_craft_engineering.title", "CRAFT engineering", "夸父工程综合验证");
        pair("exp_33_craft_engineering.goal", "Qualify all three fusion reactor hardware pillars inside the non-burning CRAFT engineering hall.", "在不直接聚变点火的 CRAFT 夸父工程大厅内，同时通过三大关键部件工程验证。");
        pair("exp_33_craft_engineering.steps", "Run /nucleolab demo craft_platform and inspect the console confirming Magnet Quench Margin, Divertor 15 MW/m² survival, and Blanket TBR >= 1.05.", "执行 /nucleolab demo craft_platform 并查看主控台，确认超导磁体失超裕度、偏滤器 15 MW/m² 耐受与产氚包层 TBR ≥ 1.05 全部通过。");
        pair("exp_33_craft_engineering.result", "Recognize that magnets, plasma-facing tungsten and tritium self-sufficiency are as vital as plasma physics.", "认识超导磁体、耐高热流钨偏滤器与氚自持工程对于未来聚变堆的决定性作用。");
        pair("article.craft_platform.title", "CRAFT (KuaFu)", "CRAFT 夸父工程平台");
        pair("article.craft_platform.body", "Located in Hefei, CRAFT (Comprehensive Research Facility for Fusion Technology) is NOT a plasma-firing tokamak. Instead, it tests full-scale superconducting TF/CS coils against quench, subjects tungsten divertor monoblocks to 10-20 MW/m² heat flux, and qualifies lithium tritium-breeding blankets (TBR > 1.05).", "位于合肥的 CRAFT（夸父，聚变堆主机关键系统综合研究设施）并非直接放电点火的托卡马克，而是专门对全尺寸超导磁体失超、10-20 MW/m² 钨偏滤器耐热以及产氚包层（TBR > 1.05）开展工程考核的大科学平台。");
        pair("article.craft_platform.note", "Dedicated engineering testbeds bridge the gap between physics devices like EAST/ITER and future demonstration power stations.", "专用工程验证平台正是连接 EAST/ITER 等科学实验装置与未来示范聚变堆的关键桥梁。");

        // WP-34 Tab 8 Detector Atlas & Stage 6 Experiments (34-37)
        pair("tab.detector_atlas", "Detectors", "探测图谱");
        pair("stage6", "S6", "六期");
        pair("datlas.progress", "Detector Atlas  %s / %s  (%s Live)", "三代探测器图谱  %s / %s  (已实装 %s)");
        pair("datlas.col_scint", "Scint & Gas (%s)", "闪烁与气体 (%s)");
        pair("datlas.col_other", "Other (%s)", "其他探测器 (%s)");
        pair("datlas.part2", "5.0 Next", "5.0 待装");
        pair("datlas.apps", "Use · %s", "用途 · %s");
        pair("datlas.count", "Count only", "仅计数");
        pair("datlas.use.ionization_chamber", "Beam monitoring", "束流监测与剂量基准");
        pair("datlas.use.proportional_counter", "Soft X-rays and α/β counting", "软 X 射线与 α/β 甄别");
        pair("datlas.use.geiger_muller", "Survey meters", "巡测计数");
        pair("datlas.use.plastic_scintillator", "Cosmic-ray timing", "宇宙线定时");
        pair("datlas.use.liquid_scintillator", "Tritium and carbon-14", "氚和碳-14 测量");
        pair("datlas.use.csi_tl", "X-ray inspection", "行李安检与核素识别");
        pair("datlas.use.nai_tl", "SPECT and γ spectra", "SPECT 与 γ 能谱");
        pair("datlas.use.bgo", "PET and calorimeters", "PET 与量能器");
        pair("datlas.use.lyso_ce", "Time-of-flight PET", "飞行时间 PET");
        pair("datlas.use.sbd_silicon", "α and heavy-ion spectra", "α 与重离子能谱");
        pair("datlas.use.si_pin", "Soft X-rays and β rays", "软 X 射线与 β 测量");
        pair("datlas.use.cvd_diamond", "Hot beam monitors", "高温束流监测");
        pair("datlas.use.hpge_semiconductor", "High-resolution γ spectra", "高分辨 γ 能谱");
        pair("datlas.use.he3_proportional", "Thermal neutrons", "热中子计数");
        pair("datlas.use.fission_chamber", "Reactor neutron flux", "堆外中子通量监测");
        pair("datlas.use.clyc_psd", "Neutron/γ separation", "中子与 γ 甄别");
        pair("datlas.use.activation_foil", "Neutron fluence", "中子注量测量");
        pair("datlas.use.labr3_ce", "Fast γ timing", "快速 γ 定时");
        pair("datlas.use.czt_semiconductor", "Portable γ spectra", "便携式 γ 能谱");
        pair("datlas.use.sdd_xrf", "X-ray fluorescence", "X 射线荧光分析");
        pair("datlas.use.tld_osl_dosimeter", "Personal dosimetry", "个人剂量监测");
        pair("datlas.use.mwpc_gem_tracker", "Beam tracking", "束流成像与径迹重建");

        pair("datlas.short.ionization_chamber", "Ion Chamber", "电离室");
        pair("datlas.short.proportional_counter", "Proportional", "正比计数管");
        pair("datlas.short.geiger_muller", "Geiger-Müller", "盖革 G-M 管");
        pair("datlas.short.plastic_scintillator", "Plastic EJ200", "塑料闪烁体");
        pair("datlas.short.liquid_scintillator", "Liquid LSC", "液体闪烁体");
        pair("datlas.short.csi_tl", "CsI(Tl)", "碘化铯 CsI");
        pair("datlas.short.nai_tl", "NaI(Tl)", "碘化钠 NaI");
        pair("datlas.short.bgo", "BGO Crystal", "锗酸铋 BGO");
        pair("datlas.short.lyso_ce", "LYSO(Ce)", "稀土 LYSO");
        pair("datlas.short.sbd_silicon", "Au-Si SBD", "金硅面垒 SBD");
        pair("datlas.short.si_pin", "Si PIN Diode", "硅 PIN 管");
        pair("datlas.short.cvd_diamond", "CVD Diamond", "CVD 金刚石");
        pair("datlas.short.hpge_semiconductor", "HPGe (77 K)", "高纯锗 HPGe");
        pair("datlas.short.he3_proportional", "He-3 / BF₃", "氦-3/BF₃ 中子");
        pair("datlas.short.fission_chamber", "Fission Ch.", "裂变电离室");
        pair("datlas.short.clyc_psd", "CLYC (PSD)", "CLYC 脉冲甄别");
        pair("datlas.short.activation_foil", "Au-197 Foil", "金箔活化/CR39");
        pair("datlas.short.labr3_ce", "LaBr₃(Ce) 2.8%", "溴化镧 LaBr₃");
        pair("datlas.short.czt_semiconductor", "CZT Room-Temp", "碲锌镉 CZT");
        pair("datlas.short.sdd_xrf", "SDD 125eV XRF", "硅漂移 SDD");
        pair("datlas.short.tld_osl_dosimeter", "TLD / OSL", "TLD/OSL 工牌");
        pair("datlas.short.mwpc_gem_tracker", "MWPC / GEM", "多丝室 / GEM");

        pair("datlas.desc.ionization_chamber", "Operates in the unity-gain ion-saturation plateau (100–300 V) without avalanche amplification. Equipotential Guard Ring shunts surface leakage to femtoamperes for dead-time-free metrology.", "工作在无气体倍增的电离饱和坪区（100–300 V），通过等电位保护环分流表面漏电流至飞安级，耐受极高剂量率且无死时间饱和。");
        pair("datlas.risk.ionization_chamber", "Limitation: Tiny unamplified picoampere DC current requires ultra-low-noise electrometers and is ruined by missing Guard Rings, insulation creepage, or electrode burrs.", "局限：无内部放大，输出为微弱直流电流，需低噪声静电计；缺保护环、陶瓷爬电或电极毛刺都会导致漏电流超标。");
        pair("datlas.desc.proportional_counter", "Uses precision P-10 (90% Ar / 10% CH₄) gas multiplication around a centered 25 µm tungsten anode wire so pulse height stays proportional to energy, separating α from β.", "在居中极细钨丝（25 µm）与 P-10（90% Ar / 10% CH₄）混合气中实现可控正比放大，脉冲幅度正比于沉积能量，可区分 α/β 并测软 X 射线。");
        pair("datlas.risk.proportional_counter", "Limitation: Narrow 360–750 V proportional window — wire eccentricity, wrong CH₄ fraction, or skipped vacuum bakeout immediately spoils gain and resolution.", "局限：正比区高压窗口窄（360–750 V），阳极丝偏心、CH₄ 比例偏差或未高温烘烤除气都会导致增益不均与提前放电。");
        pair("datlas.desc.geiger_muller", "Full Townsend avalanche produces uniform loud clicks from any ionizing track. Rugged and inexpensive for survey meters, already playable since Stage 1.", "工作在盖革雪崩区，任何电离事件均触发统一幅度脉冲。坚固便宜，是最经典的环境巡检仪（第一阶段已实装）。");
        pair("datlas.risk.geiger_muller", "Limitation: Destroys all energy information — a G-M tube CANNOT measure γ spectra or distinguish isotopes!", "核心局限：雪崩放电抹除全部能量信息——盖革管无法测 γ 能谱、无法分辨具体核素！");
        pair("datlas.desc.plastic_scintillator", "Polymerized styrene + primary/secondary organic fluors (EJ-200 / BC-408). Cheap, rugged, and ultra-fast (2.1 ns) for cosmic-ray arrays like LHAASO and portal monitors.", "苯乙烯单体加有机荧光溶质除氧聚合退火制成。便宜耐摔、衰减极快（2.1 ns），广泛用于 LHAASO 宇宙线阵列与大面积安检巡检。");
        pair("datlas.risk.plastic_scintillator", "Physics trade-off: Low Z_eff (~5.7) means almost zero photoelectric absorption — γ rays produce a Compton edge (477 keV for Cs-137) with no photopeak!", "物理短板：有效原子序数极低（Z≈5.7），γ 光子几乎不发生光电效应，能谱只见康普顿边而无全能峰；聚合缺除氧会引发氧淬灭。");
        pair("datlas.desc.liquid_scintillator", "Dissolves radioactive samples directly inside a deoxygenated organic solvent + PPO/POPOP fluor cocktail, achieving 4π geometry for ultra-low-energy β emitters like Tritium (H-3, 18.6 keV) and C-14.", "将样品直接混入除氧后的有机溶剂与荧光剂中，实现 4π 无窗探测，专门测量穿不透固体窗口的极低能 β（如氚 H-3 18.6 keV 与碳-14）。");
        pair("datlas.risk.liquid_scintillator", "Risk: Dissolved oxygen or chemical impurities cause strong fluorescence quenching that collapses pulse height.", "关键风险：溶解氧或化学杂质会引起严重荧光淬灭，压低低能 β 计数效率。");
        pair("datlas.desc.csi_tl", "Bridgman-grown alkali halide doped with ~1000 ppm Thallium. Highest light yield (~54,000 ph/MeV) with 550 nm green-yellow emission that pairs ideally with compact SiPM arrays for handheld RIIDs and luggage scanners.", "布里奇曼法生长、约 1000 ppm 铊掺杂单晶。光产额极高（~54,000 ph/MeV），550 nm 黄绿发射峰与紧凑型 SiPM 完美匹配，是便携 γ 谱仪与安检主力。");
        pair("datlas.risk.csi_tl", "Trade-off: Slightly hygroscopic and slow 1000 ns decay (limits ultra-high count rates); mismatched 415 nm bialkali PMTs lose >70% efficiency.", "工艺要点：微吸潮、1000 ns 慢衰减限制极高计数率；若误配 415 nm 双碱 PMT 会因光谱失配严重损失分辨率。");
        pair("datlas.desc.nai_tl", "The classic nuclear-medicine SPECT and lab γ spectroscopy crystal grown by Bridgman lowering (~1000 ppm Tl). 415 nm emission matches bialkali PMTs for ~6.5–7.5% FWHM at 662 keV.", "最经典的实验室标准 γ 谱仪与核医学 SPECT 晶体（布里奇曼法 + 1000 ppm 铊）。415 nm 蓝紫发光完美匹配双碱 PMT，662 keV 分辨率约 6.5%–7.5%。");
        pair("datlas.risk.nai_tl", "CRITICAL RISK: Strongly hygroscopic! Without a hermetic Al/Be window seal, NaI(Tl) rapidly absorbs air moisture, turns opaque white, and fails permanently.", "核心风险：极易潮解！若未做好铝/铍窗气密焊封，暴露空气或雨水中会迅速吸潮发白报废；缺光学硅油会全反射丢光，高压不稳致谱峰漂移。");
        pair("datlas.desc.bgo", "Czochralski-pulled bismuth germanate (Bi₄Ge₃O₁₂) with extreme density (7.13 g/cm³) and Z_eff = 75. Intrinsic luminescence requires no dopant and excels at stopping MeV γ rays in HEP calorimeters and classic PET.", "提拉法生长的锗酸铋高密氧化物单晶（7.13 g/cm³、Z=75），无需掺杂即本征发光。对高能 γ 阻止本领极强，广泛用于高能物理量能器与早期 PET。");
        pair("datlas.risk.bgo", "Trade-off: Low light yield (~8,500 ph/MeV) limits energy resolution to ~10–12% FWHM despite superb high-energy photopeak efficiency.", "物理权衡：虽有极高的 γ 全能峰吸收效率，但光产额偏低（~8,500 ph/MeV），能量分辨率约 10%–12%。");
        pair("datlas.desc.lyso_ce", "High-temperature (~2020 °C) Czochralski-pulled rare-earth silicate doped with ~1500 ppm Cerium. Combines 7.1 g/cm³ density, bright 32,000 ph/MeV yield, and fast 40 ns decay for modern Time-of-Flight (TOF) PET.", "2020 °C 高温提拉法生长的铈掺杂稀土硅酸盐单晶。兼顾 7.1 g/cm³ 高密度、32,000 ph/MeV 高光产额与 40 ns 快衰减，是现代飞行时间 TOF-PET 核心。");
        pair("datlas.risk.lyso_ce", "Hard science note: Natural lutetium contains 2.6% radioactive Lu-176 — even in an empty lead castle, LYSO exhibits intrinsic 202/307 keV self-background peaks!", "硬核科普：天然镥含 2.6% 放射性 Lu-176，即使在空铅室内也能测到 202/307 keV 晶体自本底谱线！且高温提拉工艺窗口极其严苛。");
        pair("datlas.desc.sbd_silicon", "n-type silicon with an ultra-thin (~30 nm) vacuum-evaporated gold barrier layer and Guard Ring. Operates at 30–100 V reverse bias with a Charge-Sensitive Preamplifier (CSPA) for crisp alpha (Am-241 5.49 MeV) & heavy-ion spectroscopy.", "n 型硅衬底真空蒸镀数十纳米极薄金面垒层与保护环，加几十伏反偏压接电荷灵敏前置放大器，专攻 α 粒子（Am-241 5.49 MeV）与重离子高分辨能谱。");
        pair("datlas.risk.sbd_silicon", "Fragility: Bare surface is ruined by oil, touch, or moisture (leakage spikes); gold thicker than ~65 nm absorbs alpha energy; thin silicon cannot stop high-energy gamma.", "致命弱点：金面垒极其脆弱，手触、油污或水汽会令漏电流飙升；蒸金过厚会挡住 α；薄灵敏层不适合测高能 γ。");
        pair("datlas.desc.si_pin", "Planar p+ / high-resistivity intrinsic I-layer / n+ silicon diode sealed with SiO2 surface passivation and Guard Ring. Depletion width scales with sqrt(rho * V), excelling at soft X-rays (Fe-55 5.9 keV) and beta particles.", "p⁺ / 高阻本征 I 层 / n⁺ 结构辅以 SiO₂ 表面钝化与保护环，耗尽层随偏压与电阻率加深，稳定性远超面垒，主打低能 X 射线（Fe-55 5.9 keV）与 β 探测。");
        pair("datlas.risk.si_pin", "Key constraints: Needs high-resistivity silicon and intact SiO2 passivation (damage spikes surface dark current); silicon (1.12 eV bandgap) thermally fails at 450 K and degrades in heavy beams.", "工艺难点：高阻 I 层与 SiO₂ 钝化层不容破损；硅禁带仅 1.12 eV，在 450 K 高温或强束流辐照下会出现热漏电崩盘与晶格损伤。");
        pair("datlas.desc.cvd_diamond", "Microwave-plasma CVD synthetic diamond (5.47 eV ultra-wide bandgap, W = 13.1 eV/pair) with Au/Pt electrodes and Guard Ring. Needs ZERO cryogenics, survives 450 K heat and intense accelerator beams where silicon fails!", "微波等离子体气相沉积（CVD）合成金刚石（5.47 eV 超宽禁带），无需液氮制冷，常温及 450 K 高温暗电流极低，耐强辐照性能远超硅，专用于加速器束流与强辐射场监测。");
        pair("datlas.risk.cvd_diamond", "Difficulty: Single-crystal scCVD achieves >98% charge collection (CCE), whereas polycrystalline grain boundaries or lattice defects trap carriers and slash CCE below 55%.", "核心难点：单晶 scCVD 电荷收集效率超 98%，而多晶晶界与沉积缺陷会严重俘获载流子导致电荷收集大幅劣化。");
        pair("datlas.desc.hpge_semiconductor", "Direct electron-hole pair creation (~2.96 eV/pair) eliminates the noisy optical chain entirely, reaching ~0.19% FWHM — sharp enough to split U-235 (185.7 keV) from Ra-226 (186.2 keV)!", "彻底跳过光学链路，直接以 2.96 eV/对收集电子-空穴对，分辨率高达 ~0.19%，轻松劈开闪烁体分不开的 U-235 (185.7) 与 Ra-226 (186.2 keV) 双峰！");
        pair("datlas.risk.hpge_semiconductor", "Requirement: Small 0.67 eV germanium bandgap demands continuous 77 K liquid-nitrogen Dewar cooling to suppress thermal leakage current.", "苛刻条件：锗禁带仅 0.67 eV，常温热噪声极大，必须由 77 K 液氮杜瓦持续深冷才能工作。");
        pair("datlas.desc.he3_proportional", "High-pressure He-3 (5330 b) or BF3 (B-10 3840 b) neutron proportional tube. Neutrons convert to charged p/alpha; adding 2-12 inch polyethylene Bonner spheres moderates 2 MeV fission or 14.1 MeV D-T fusion neutrons!", "高压氦-3（5330 靶）或三氟化硼中子正比管，借 (n,p)/(n,α) 核反应转化探测中子；外套不同尺寸聚乙烯邦纳球即可反演 2 MeV 裂变与 14.1 MeV 聚变快中子能谱。");
        pair("datlas.risk.he3_proportional", "Trade-off: Bare tube barely sees fast neutrons without a polyethylene moderator; extreme reactor-core gamma fields (>8,000 uSv/h) cause pile-up saturation.", "局限：裸管对快中子几乎盲区，须配聚乙烯慢化球；在极端反应堆强 γ 场中会出现 γ 堆积饱和（须改用裂变室）。");
        pair("datlas.desc.fission_chamber", "Ionization chamber lined with thin U-235. Neutron fission releases ~165 MeV fragments whose huge pulses achieve >10^6:1 gamma rejection — the backbone of Ex-Core Reactor NIS!", "内壁涂覆极薄 U-235 的裂变电离室，~165 MeV 裂变碎片产生巨幅脉冲，实现 >10⁶:1 的超强 γ 抑制比，是核反应堆堆外中间/功率量程核测系统的主力。");
        pair("datlas.risk.fission_chamber", "Trade-off: Lower thermal sensitivity than high-pressure He-3 tubes, so reactors use He-3/BF3 in Source Range before handing off to Fission Chambers.", "权衡：低通量下灵敏度不如高压氦-3 管，因此核电站启动期先用源量程正比管，升功率后再切至裂变电离室。");
        pair("datlas.desc.clyc_psd", "Cs2LiYCl6:Ce dual-mode elpasolite scintillator: fast ~50 ns core-valence luminescence marks gamma rays, while slow ~1000 ns Li-6(n,alpha) tails identify neutrons via Pulse Shape Discrimination (PSD)!", "Cs₂LiYCl₆:Ce 双模闪烁晶体：γ 光子激发 50 ns 快发光，而 ⁶Li(n,α) 中子反应激发 1000 ns 慢尾，通过脉冲形状甄别（PSD）用单块晶体同时测中子与 γ！");
        pair("datlas.risk.clyc_psd", "Risk: Strongly hygroscopic halide requiring hermetic sealing; extreme gamma pile-up degrades the PSD Figure of Merit (FOM).", "要点：卤化物强吸潮需气密封装；极高 γ 计数率下脉冲重叠会降低 PSD 品质因数 FOM。");
        pair("datlas.desc.activation_foil", "Passive Au-197 gold activation foil (and CR-39 track plastic): immune to gamma and EMI inside fierce reactor/fusion bursts! Irradiate in-core, then count induced Au-198 (411.8 keV) in 77 K HPGe to compute absolute flux.", "无源金-197 活化箔与 CR-39 径迹片：完全免疫强 γ 与聚变电磁脉冲干扰！放入堆芯或聚变装置辐照后，取出送入 77 K HPGe 测 411.8 keV Au-198 峰即可精确反算绝对中子通量。");
        pair("datlas.risk.activation_foil", "Limitation: Offline passive method — cannot drive real-time SCRAM interlocks, and Au-198 decays (T1/2 = 2.69 d) if counting is delayed.", "局限：属于离线积分测量，无法驱动实时安全联锁停堆，且辐照后须尽快进谱仪测量。");
        pair("datlas.desc.labr3_ce", "Lanthanum bromide (LaBr₃:Ce) delivers ~2.8% FWHM at 662 keV and ultra-fast 16 ns decay — bridging NaI(Tl) and semiconductors for rapid high-resolution spectroscopy & fast timing.", "溴化镧 LaBr₃(Ce) 商用分辨率达 ~2.8% FWHM 且衰减时间仅 16 ns，是高分辨与超快定时兼具的顶级无机闪烁体。");
        pair("datlas.risk.labr3_ce", "Limitation: Even MORE hygroscopic than NaI(Tl) and contains primordial La-138 producing intrinsic 789 & 1436 keV self-background peaks.", "局限：潮解速度比碘化钠更猛烈，且晶体含天然放射性 La-138，在 789 与 1436 keV 产生明显自本底。");
        pair("datlas.desc.czt_semiconductor", "Wide-bandgap (1.57 eV) CdZnTe compound semiconductor grown by the Traveling Heater Method (THM). Runs at ROOM TEMPERATURE (no LN₂!) with ~1.4% FWHM using Frisch-grid / pixelated small-pixel sensing.", "宽禁带（1.57 eV）碲锌镉化合物半导体，移动加热器法（THM）生长。免液氮常温即可达 ~1.4% FWHM，广泛用于便携核安保谱仪与空间天文望远镜。");
        pair("datlas.risk.czt_semiconductor", "Limitation: Poor hole mobility-lifetime causes severe low-energy hole-tailing on planar electrodes; requires Frisch grid / pixelated electrodes and Te-inclusion annealing.", "局限：空穴迁移率寿命积极差，平面电极会拖出严重低能尾峰，必须做 Frisch 栅或像素化单极性电极，并经退火消除碲夹杂。");
        pair("datlas.desc.sdd_xrf", "Silicon Drift Detector uses concentric field-shaping rings to drift electrons sideways into a tiny ultra-low-capacitance anode under -30 °C Peltier cooling — achieving ~125 eV XRF resolution!", "硅漂移探测器利用同心漂移环电场将电子横向汇入极小低电容阳极，配合 -30 °C 帕尔贴电制冷实现 ~125 eV 超高 XRF 元素荧光分析分辨！");
        pair("datlas.risk.sdd_xrf", "Limitation: Thin silicon limits it to soft X-rays (< 30 keV); failing Peltier cooling or a broken drift-ring divider ladder rapidly degrades FWHM.", "局限：薄硅片仅适于低能 X 射线（< 30 keV）；帕尔贴失冷或漂移环分压梯失效会使噪声骤增。");
        pair("datlas.desc.tld_osl_dosimeter", "Wearable passive personal dosimeters: TLD-100 (LiF:Mg,Ti) emits a 50–350 °C Glow Curve when heated, while OSL (Al₂O₃:C) emits laser-stimulated luminescence without heating — zeroed cleanly in a 300–400 °C annealing oven.", "可佩戴无源个人剂量工牌：热释光 TLD（LiF:Mg,Ti）加热读出辉光曲线（Glow Curve），光释光 OSL（Al₂O₃:C）以绿光激光读数，经 300–400 °C 退火清零复用。");
        pair("datlas.risk.tld_osl_dosimeter", "Limitation: Passive integral dose only (no real-time alarm); incomplete annealing (<250 °C) leaves phantom residual bias, while overheating (>420 °C) permanently ruins luminescence centers!", "局限：仅测累积个人剂量、无法实时报警；退火不彻底（<250 °C）遗留虚假本底，过热（>420 °C）则永久烧毁发光中心。");
        pair("datlas.desc.mwpc_gem_tracker", "2D gas particle trackers & beam profilers: Multi-Wire Proportional Chambers (MWPC) and stacked 70 µm Kapton-Cu Triple-GEM micro-hole foils image 2D accelerator beam profiles at MHz rates!", "二维气体粒子径迹与束流剖面成像器：多丝正比室（MWPC）与三层 70 µm 微孔倍增膜（Triple-GEM）可实时测绘加速器二维束斑与高计数率粒子径迹！");
        pair("datlas.risk.mwpc_gem_tracker", "Limitation: Uneven MWPC wire tension causes inter-wire shorts and space-charge limits >350 kHz; excess GEM foil voltage (>450 V/foil) triggers destructive micro-hole sparks!", "局限：MWPC 丝张力不均易拉弧短路且高通量受空间电荷饱和；Triple-GEM 单层电压超 450 V 会引发微孔打火烧穿！");

        pair("exp_34_plastic_and_lsc.title", "Plastic & LSC β", "塑料与液闪测氚");
        pair("exp_34_plastic_and_lsc.goal", "Test a Plastic EJ-200 probe on Cs-137 (Compton edge only) and measure H-3 or C-14 in a Liquid Scintillation Vial.", "在 MCA 中测试塑料闪烁体（仅现康普顿边），并用低本底液闪瓶测出氚 H-3 或碳-14 低能 β。");
        pair("exp_34_plastic_and_lsc.steps", "Use the Polymerization Bench (or /nucleolab demo detector_lab) with inert Ar/N₂ purge to make a Plastic billet and an LSC vial, then inspect both in the Lead-Shielded MCA.", "在除氧聚合台接入惰性气瓶制得塑料晶坯与液闪瓶（或执行 /nucleolab demo detector_lab），放入铅室 MCA 分别观测。");
        pair("exp_34_plastic_and_lsc.result", "Compare Plastic's 477 keV Compton edge (no photopeak) with LSC's 4π low-energy β spectrum for H-3 (18.6 keV).", "对比低 Z 塑料只见 477 keV 康普顿边，以及液闪 4π 测量 18.6 keV 极低能氚 β 的独特优势。");
        pair("article.plastic_lsc.title", "Organic & LSC", "有机塑料与液闪");
        pair("article.plastic_lsc.body", "Organic plastic scintillators polymerize styrene with primary and wavelength-shifting fluors. They are fast (2.1 ns) and tough, yet their low Z_eff (~5.7) suppresses photoelectric peaks. Liquid Scintillation Counting (LSC) mixes β emitters like Tritium directly into the fluor solvent to avoid dead-layer window absorption.", "有机塑料闪烁体将苯乙烯与荧光溶质除氧热聚合，衰减快（2.1 ns）且耐摔，但低原子序数使其几乎无 γ 光电全能峰。液体闪烁体把氚等低能 β 样品直接溶入闪烁液中，实现 4π 无窗高效率计数。");
        pair("article.plastic_lsc.note", "Always purge organic synthesis with inert Ar/N₂: dissolved oxygen acts as a strong triplet quencher that cuts light output in half.", "有机聚合与液闪配制务必通惰性气体除氧：溶解氧会引发强烈荧光淬灭，让发光产额直接腰斩。");

        pair("exp_35_crystal_growth_and_optics.title", "Grow & couple", "单晶生长与光耦合");
        pair("exp_35_crystal_growth_and_optics.goal", "Grow an inorganic crystal in the 3×5×3 furnace and assemble a complete probe in the Dry Inert Glovebox.", "在 3×5×3 单晶炉拉制无机单晶，并经抛光涂覆后在干燥手套箱完成探头装配。");
        pair("exp_35_crystal_growth_and_optics.steps", "Load halide salt, 1000 ppm Tl dopant and Ar/N₂ into the Bridgman furnace, polish with BaSO₄, then couple to a PMT/SiPM with silicone grease, hermetic window seal and light-tight housing.", "在布里奇曼单晶炉装入高纯卤盐、1000 ppm 铊掺杂与惰气，经抛光台涂硫酸钡后在手套箱涂硅油、气密焊封、装光电器件与暗盒。");
        pair("exp_35_crystal_growth_and_optics.result", "Try previewing the probe WITHOUT silicone grease or testing unsealed NaI in rain to see real optical TIR and deliquescence failures.", "试试在手套箱故意省去光学硅油，或观察未焊封 NaI 吸潮发白，亲眼理解光学链路与防潮封装的重要性。");
        pair("article.crystal_optics.title", "Optical chain", "单晶与光学链路");
        pair("article.crystal_optics.body", "Unlike gas tubes, scintillation detectors depend on an optical chain: high-purity single-crystal growth (exact thermal gradient and ppm doping), mirror polishing, BaSO₄ diffuse reflection, index-matched silicone grease to prevent total internal reflection (TIR), hermetic sealing against NaI deliquescence, and spectral matching to a PMT or SiPM.", "与气体探测器不同，闪烁体探测器成败系于完整光学链路：精准温梯与 ppm 掺杂单晶生长、抛光与硫酸钡反射层、消除空气隙全反射的光学硅油、防 NaI 潮解的气密铝/铍窗，以及与发光波长匹配的 PMT/SiPM。");
        pair("article.crystal_optics.note", "An air gap on NaI (n = 1.85) traps photons beyond the 32.7° critical angle, losing over half the scintillation light and doubling FWHM!", "NaI（n=1.85）若缺少光学硅油，空气隙全反射临界角仅 32.7°，超过一半光子逃不出来，直接导致能量分辨率翻倍恶化。");

        pair("exp_36_mca_calibration_and_id.title", "MCA γ spectrum", "MCA 刻度与核素辨识");
        pair("exp_36_mca_calibration_and_id.goal", "Calibrate an inorganic probe in the 3×3×3 Lead Castle with Cs-137 & Co-60, then identify an unknown γ source.", "在 3×3×3 低本底铅室中用 Cs-137 与 Co-60 完成两点能量刻度，并指认未知 γ 核素。");
        pair("exp_36_mca_calibration_and_id.steps", "Place an uncalibrated NaI(Tl) or CsI(Tl) probe in the MCA. Lock Cal Cs-137 (662 keV), then Cal Co-60 (1332 keV), insert an unknown K-40 or Na-22 sample + blank card, and press Identify & Export.", "在 MCA 装入未刻度 NaI/CsI 探头：先后用 Cs-137 与 Co-60 锁定两点刻度，再换入待测 K-40 或 Na-22 样品与空白数据卡点击识别导出。");
        pair("exp_36_mca_calibration_and_id.result", "Toggle PMT HV +3% drift to see peaks slide off calibration, then try the calibrated probe inside a Handheld RIID!", "调节 PMT 高压 +3% 观察增益漂移导致谱线偏移，再把已刻度探头装进便携式 γ 谱仪 (RIID) 外出实测！");
        pair("article.mca_spectroscopy.title", "Gamma MCA", "多道能谱与刻度");
        pair("article.mca_spectroscopy.body", "A Multi-Channel Analyzer sorts detector pulses by amplitude into 256+ energy bins. Raw bins mean nothing until calibrated with standard sources like Cs-137 (661.7 keV) and Co-60 (1173 / 1332 keV). A 3×3×3 lead castle suppresses room K-40 background by over 90%, revealing photopeaks, Compton edges, and escape peaks.", "多道分析仪（MCA）按脉冲幅度将光子归入数百个能量道。未刻度前横轴只是道址，必须用 Cs-137（661.7 keV）与 Co-60（1173/1332 keV）建立能量刻度曲线。低本底铅室可抑制九成以上环境 K-40 本底。");
        pair("article.mca_spectroscopy.note", "Notice the honest limit of scintillators (~6–8% FWHM): they identify Cs-137, Co-60 and K-40 cleanly, yet cannot split U-235 (185.7 keV) from Ra-226 (186.2 keV) — compare directly with 77 K HPGe in Exp 39!", "闪烁体（FWHM 约 6%–8%）能轻松分辨 Cs-137、Co-60 与 K-40，却分不开仅差 0.5 keV 的 U-235 (185.7) 与 Ra-226 (186.2 keV)——请在实验 39 用 77 K 高纯锗 HPGe 直接对比！");

        pair("exp_37_high_z_lyso_bgo.title", "High-Z LYSO/BGO", "高阶提拉 LYSO 与 BGO");
        pair("exp_37_high_z_lyso_bgo.goal", "Mount a Czochralski Puller Head to grow or measure high-Z LYSO(Ce) or BGO in the MCA.", "在单晶炉顶安装提拉法旋转拉晶头，生长或实测高密度高 Z 的 LYSO(Ce) / BGO 探头。");
        pair("exp_37_high_z_lyso_bgo.steps", "Mount the Crystal Puller Head on top of the 3×5×3 furnace, grow LYSO(Ce) at ~2015 °C with 1500 ppm Ce (or grab the LYSO probe in /nucleolab demo detector_lab), and observe its empty-chamber Lu-176 self-background in the MCA!", "在 3×5×3 单晶炉顶换装旋转拉晶头、2015 °C + 1500 ppm Ce 提拉 LYSO(Ce)（或在 detector_lab 取用），放入空铅室观察天然 Lu-176 自本底双峰！");
        pair("exp_37_high_z_lyso_bgo.result", "Compare LYSO/BGO's strong 1.33 MeV Co-60 photopeaks against NaI(Tl) and Plastic.", "对比高 Z 稀土/氧化物单晶在 1.33 MeV 高能 γ 下的超高全能峰吸收效率与 40 ns 快定时优势。");
        pair("article.lyso_bgo.title", "Czochralski LYSO", "高温提拉与 TOF-PET");
        pair("article.lyso_bgo.body", "Dense oxide scintillators like BGO (7.13 g/cm³, Z = 75) and LYSO(Ce) (7.10 g/cm³, 40 ns decay) melt above 1050–2020 °C and require precision Czochralski seed pulling from iridium crucibles. Their immense photoelectric cross-section makes them indispensable for PET medical scanners and high-energy calorimeters.", "高密度氧化物单晶 BGO（7.13 g/cm³、Z=75）与 LYSO(Ce)（7.10 g/cm³、40 ns 快衰减）熔点高达 1050–2020 °C，必须在铱坩埚内用精密提拉法匀速旋转拉制，是现代 PET 医疗影像与高能物理量能器的核心。");
        pair("article.lyso_bgo.note", "Because natural lutetium includes 2.6% radioactive Lu-176, an empty lead chamber with a LYSO probe naturally shows 202 and 307 keV self-background peaks.", "由于天然镥含 2.6% 放射性 Lu-176，将 LYSO 放入空铅室时无需外部源就会自发呈现 202 与 307 keV 特征本底峰。");

        // WP-37 Stage 6 Part 2 Experiments (38-40): Gas-Filled Triad, 77 K HPGe Doublet Split & Three-Generation Mastery
        pair("exp_38_gas_detectors_and_plateau.title", "Gas HV plateau", "气体探测器与高压坪区");
        pair("exp_38_gas_detectors_and_plateau.goal", "Fabricate, wire, and calibrate all three gas-filled detectors across their distinct HV operating regions.", "完成电离室、正比计数管与盖革-米勒管的真空装配、接线暗电流检测与三区高压坪曲线标定。");
        pair("exp_38_gas_detectors_and_plateau.steps", "Use the Gas Tube Fabricator & Test Bench (or visit /nucleolab detector_park): calibrate an Ion Chamber (Electrometer DC, 180 V, Guard Ring), a P-10 Proportional Counter (Scheme B or A+Cap, 620 V), and a Quenched G-M Tube (1050 V).", "使用气体管装配台与坪曲线测试台（或参观 /nucleolab detector_park）：分别完成电离室（直流静电计+保护环 180 V）、P-10 正比管（620 V）与淬灭 G-M 管（1050 V）的校准。");
        pair("exp_38_gas_detectors_and_plateau.result", "Toggle High Flux (15k cps) to watch G-M dead-time losses climb while the Ion Chamber stays perfectly linear, and test the faulty tubes in the barrel!", "切换高通量（15k cps）对比 G-M 死时间丢计数与电离室零死时间线性响应，再拿箱中故障管验证毛刺、偏心与缺保护环后果！");
        pair("article.gas_detectors.title", "Gas HV regions", "气体探测三区与工艺");
        pair("article.gas_detectors.body", "Raising bias voltage across a gas chamber sweeps through six physical regimes: Recombination, Ionization Saturation (M = 1, DC current with an equipotential Guard Ring suppressing surface leakage to fA), Proportional Multiplication (P-10 Ar/CH₄ on a centered 25 µm tungsten wire), Limited Proportional, Geiger-Müller self-sustaining avalanche (halogen/organic quench gas, wide plateau, finite dead time), and destructive Continuous Breakdown.", "对充气电极腔逐步升高电压，依次经历六个物理区：复合区、电离饱和区（M=1，直流静电计配等电位保护环将表面漏电降至飞安级）、正比放大区（25 µm 居中钨丝 + P-10 混合气，脉冲幅度正比于能量）、有限正比区、G-M 雪崩坪区（需卤素或有机淬灭气体，宽平台但有死时间）及连续击穿放电区。");
        pair("article.gas_detectors.note", "Electrometer DC ion chambers never use a blocking capacitor; pulse tubes choose Scheme A (Anode +HV through a resistor + blocking capacitor) or Scheme B (Cathode -HV with near-ground anode readout), always grounding the outer EMI shield.", "电离室测直流微电流禁止串隔直电容；脉冲管可选方案 A（阳极正高压经限流电阻与隔直电容取出脉冲）或方案 B（阴极负高压、阳极近地读出），且外部屏蔽壳必须可靠接地。");

        pair("exp_39_hpge_cryo_resolution.title", "77 K HPGe split", "77 K 高纯锗劈开双峰");
        pair("exp_39_hpge_cryo_resolution.goal", "Cool a 3×3×4 HPGe Cryostat to 77 K with LN₂, engage +3500 V bias, and split U-235 (185.7 keV) from Ra-226 (186.2 keV).", "用 77 K 液氮深冷 3×3×4 高纯锗低温铅室并接通 +3500 V 偏压，成功区分 U-235 (185.7 keV) 与 Ra-226 (186.2 keV)。");
        pair("exp_39_hpge_cryo_resolution.steps", "Build the 3×3×4 LN₂ Dewar + HPGe Head + Lead Castle (or run /nucleolab detector_park). Load LN₂ canisters until T ≤ 105 K unlocks HV bias, then identify U-235 and Ra-226 and compare with the adjacent NaI(Tl) MCA!", "搭建 3×3×4 液氮杜瓦+同轴高纯锗探头铅室（或执行 /nucleolab detector_park）。灌注液氮冷至 77 K 解锁偏压后，分别识别 U-235 与 Ra-226 并与隔壁 NaI(Tl) 铅室直面对照！");
        pair("exp_39_hpge_cryo_resolution.result", "Look at the 180–192 keV zoomed inset: NaI(Tl)'s wide ~15 keV blob merges both lines completely, while 77 K HPGe carves a razor-sharp ~0.85 keV needle!", "细看 180–192 keV 放大窗：NaI(Tl) 宽达 ~15 keV 的钝峰将两者彻底糊成一团，而 77 K 高纯锗以 ~0.85 keV 的锐利针峰精准劈开 0.5 keV 间距！");
        pair("article.hpge_semiconductor.title", "77 K HPGe physics", "高纯锗深冷超高分辨");
        pair("article.hpge_semiconductor.body", "Scintillators lose statistical precision through light creation, reflection, optical coupling, and PMT photocathode quantum efficiency (~100–300 eV effective per photoelectron). High-Purity Germanium converts γ energy directly into electron-hole pairs at just W = 2.96 eV/pair (Fano factor 0.11), achieving ~0.19% FWHM (~1.3 keV at 662 keV) — over 30× sharper than NaI(Tl)!", "闪烁体历经发光、反射、耦合与光电阴极量子效率多重损失（每光电子需百余电子伏）；高纯锗半导体直接以 W = 2.96 eV/对（法诺因子 0.11）产生电子-空穴对，662 keV 分辨率达 ~0.19%（~1.3 keV），比 NaI(Tl) 锐利 30 倍以上！");
        pair("article.hpge_semiconductor.note", "Germanium's tiny 0.67 eV bandgap causes catastrophic thermal leakage current at room temperature (~295 K), so a mandatory 77 K liquid-nitrogen cryostat interlock protects the detector before +3500 V bias can engage.", "锗禁带宽度仅 0.67 eV，常温热激发暗电流极大，必须依靠 77 K 液氮杜瓦低温联锁深冷后才允许施加 +3500 V 反偏高压。");

        pair("exp_40_three_gen_detector_mastery.title", "Three detector eras", "三代探测技术通史");
        pair("exp_40_three_gen_detector_mastery.goal", "Record at least one Gas-Filled, one Scintillation, and the 77 K HPGe Semiconductor detector in Tab 8 (Detector Atlas).", "在手札第八页签「探测图谱」中同时点亮气体、闪烁体与 77 K 半导体三代辐射探测器。");
        pair("exp_40_three_gen_detector_mastery.steps", "Complete calibrations or measurements across all three families (e.g., Ion Chamber/Proportional/G-M + NaI/CsI/LYSO + 77 K HPGe) and review all 10 live entries in Tab 8.", "分别完成气体探测器、闪烁体探头与 77 K 高纯锗谱仪的实测记录，并打开手札第八页签检阅全部 10/10 实装探测器。");
        pair("exp_40_three_gen_detector_mastery.result", "Every detector occupies an irreplaceable niche: there is no single 'best' detector — only the right physics tool for the measurement!", "每代探测器都有不可替代的工程生态位：科研里没有“唯一最强”，只有针对剂量、计数率、成本与能谱分辨率的最优工具！");
        pair("article.detector_evolution.title", "Detector evolution", "三代辐射探测器谱系");
        pair("article.detector_evolution.body", "Radiation detection evolved along three complementary physical principles: (1) Gas-Filled detectors collect ionized gas electrons/ions (Ion Chambers for high-dose metrology, P-10 Proportional Counters for α/β, G-M tubes for rugged survey); (2) Scintillators convert energy to light and amplify via PMT/SiPM (fast Plastic, 4π LSC for Tritium, NaI/CsI/BGO/LYSO for γ spectroscopy & PET); (3) 77 K HPGe Semiconductors harvest electron-hole pairs directly for ~0.19% forensic γ resolution.", "辐射探测沿三大物理路线演进：（1）气体探测器靠气体电离与雪崩（电离室做高剂量计量、P-10 正比管分 α/β、G-M 管做便携巡检）；（2）闪烁体经光学链路转光电倍增（塑料快定时、液闪 4π 测氚、NaI/CsI/BGO/LYSO 做 γ 谱仪与 PET）；（3）77 K 高纯锗直接收集电子-空穴对，登顶 ~0.19% 超高能谱分辨。");
        pair("article.detector_evolution.note", "Visit /nucleolab detector_park anytime to demonstrate all three generations side by side — from Guard Ring fA leakage and BaSO₄ optical grease to 77 K U-235/Ra-226 doublet splitting!", "随时执行 /nucleolab detector_park 即可在单座展厅内同台演示三代探测物理：从保护环飞安暗电流、光学硅油耦合到 77 K 高纯锗劈开 U-235/Ra-226 双峰！");

        // WP-40 Semiconductor Tech Branch Experiments (41-42)
        pair("exp_41_semiconductor_sbd_pin_diamond.title", "SBD, PIN & Diamond", "面垒、PIN 与 CVD 金刚石");
        pair("exp_41_semiconductor_sbd_pin_diamond.goal", "Calibrate Gold-Silicon SBD (Am-241 α), Silicon PIN (Fe-55 X-ray), and CVD Diamond (450 K / beam) on the CSPA I-V bench.", "在半导体反偏压与电荷前放测试台上依次标定金硅面垒（Am-241 α）、硅 PIN（Fe-55 X 射线）与 CVD 金刚石。");
        pair("exp_41_semiconductor_sbd_pin_diamond.steps", "Grow scCVD diamond in the 3×3×3 MPCVD reactor and fabricate chips on the Cleanroom Fab Bench (or visit /nucleolab detector_park): calibrate SBD @ -60 V, Si PIN @ -160 V, and scCVD Diamond @ -250 V (try 450 K high-temp and 120× beam stress!).", "用 3×3×3 微波 CVD 反应腔与超净封装台制作芯片（或参观 /nucleolab detector_park），依次标定 -60 V SBD、-160 V Si PIN 与 -250 V scCVD 金刚石（可切换 450 K 高温与 120× 强束流对比！）。");
        pair("exp_41_semiconductor_sbd_pin_diamond.result", "Compare Silicon's 1.12 eV thermal collapse at 450 K against Diamond's 5.47 eV stability, and test the faulty chips in the barrel!", "亲眼对比 1.12 eV 硅在 450 K 下的热漏电崩盘与 5.47 eV 金刚石的稳健表现，再拿箱中故障芯片验证表面污染、缺钝化与多晶陷阱！");
        pair("article.semiconductor_triad.title", "SBD, PIN & Diamond", "半导体三阶：SBD/PIN/金刚石");
        pair("article.semiconductor_triad.body", "Semiconductor detectors turn a reverse-biased depletion zone into a solid-state ionization chamber, feeding charge pulses to a Charge-Sensitive Preamplifier (CSPA) while an equipotential Guard Ring shunts surface leakage. Gold-Silicon SBD (30 nm Au) targets alpha particles; SiO₂-passivated high-resistivity Silicon PIN resolves 5.9 keV X-rays and betas; 5.47 eV wide-bandgap CVD Diamond needs zero cryogenics and thrives at 450 K and inside intense accelerator beams.", "半导体探测器利用反向偏压耗尽区作为固态灵敏体积，电荷脉冲经电荷灵敏前置放大器（CSPA）读出，并普遍配备等电位保护环抑制表面漏电流。金硅面垒（~30 nm 薄金）专测 α；SiO₂ 钝化高阻硅 PIN 主打 5.9 keV X 射线与 β；5.47 eV 超宽禁带 CVD 金刚石无需低温即可在 450 K 高温与强束流中稳定工作。");
        pair("article.semiconductor_triad.note", "Difficulty climbs cleanly: SBD < Si PIN < CVD Diamond < 77 K HPGe. Contamination ruins SBD, broken SiO₂ ruins PIN, polycrystalline grain boundaries slash Diamond CCE, and Dewar vacuum loss collapses HPGe!", "科技树难度逐级攀升：金硅面垒 < 硅 PIN < CVD 金刚石 < 高纯锗 HPGe；四大核心失效点分别为面垒污染、钝化破损、多晶载流子俘获与杜瓦真空失效。");

        pair("exp_42_full_semiconductor_and_hpge.title", "All 4 semiconductors", "半导体四阶大满贯");
        pair("exp_42_full_semiconductor_and_hpge.goal", "Record all four semiconductor detectors (SBD, Si PIN, CVD Diamond, and cryogenic HPGe) in Tab 8 Detector Atlas.", "在手札第八页签「探测图谱」中完整点亮全部四代半导体探测器（SBD、硅 PIN、CVD 金刚石与高纯锗 HPGe）。");
        pair("exp_42_full_semiconductor_and_hpge.steps", "Complete calibrations on SBD, Si PIN, and CVD Diamond alongside the 3×3×4 cryogenic HPGe (try both P-Type coaxial and N-Type thin-window on Fe-55, and test Dewar vacuum pumpdown!).", "在完成 SBD、硅 PIN 与 CVD 金刚石标定的同时运行 3×3×4 低温高纯锗（尝试 P 型同轴与 N 型薄窗测 Fe-55，并体验杜瓦抽真空与 95 K 电制冷模式）。");
        pair("exp_42_full_semiconductor_and_hpge.result", "All 13/13 detectors across Gas, Scintillation, and Semiconductor physics are now unified inside your Field Notes!", "至此，气体（3）+ 闪烁体（6）+ 半导体（4）共计 13/13 全谱系辐射探测器已悉数收录进你的《核理实验手札》！");
        pair("article.semiconductor_mastery.title", "P/N HPGe & Dewar", "高纯锗 P/N 型与杜瓦真空");
        pair("article.semiconductor_mastery.body", "At the summit of semiconductor spectroscopy sits 12N zone-refined HPGe mounted on a cold finger inside a high-vacuum insulating Dewar. P-type coaxial crystals excel at MeV gamma rays while N-type thin-window contacts extend sensitivity down to 5.9 keV X-rays. Whether cooled by 77 K liquid nitrogen or a ~95 K mechanical electrocooler, any breach of Dewar vacuum causes rapid frosting, warming, and resolution collapse.", "半导体谱学之巅是置于高真空绝热杜瓦冷指上的 12N 高纯锗单晶。P 型同轴主打高能 γ 谱，N 型薄窗则把灵敏下限延伸至 5.9 keV X 射线。无论采用 77 K 液氮还是约 95 K 电制冷，杜瓦高真空一旦失效，结霜升温都会令暗电流飙升、分辨率彻底崩盘。");
        pair("article.semiconductor_mastery.note", "Across all 13 detectors, notice how the same Guard Ring principle appears from femtoampere Ion Chambers right through SBD, Si PIN, CVD Diamond, and HPGe!", "纵览全部 13 种探测器，从飞安级计量电离室到 SBD、PIN、CVD 金刚石与 HPGe，等电位保护环抑制表面漏电流的工程思想一脉相承！");

        // WP-44 Stage 6 Experiments (43-46): Neutron Detection, NIM Electronics, RPS/PID Safety & Control Room SCADA
        pair("exp_43_neutron_bonner_fission_psd.title", "Neutrons & Au-198", "中子邦纳球与金箔活化");
        pair("exp_43_neutron_bonner_fission_psd.goal", "Moderate fast neutrons with Bonner PE spheres, reject intense γ with Fission/CLYC, and count activated Au-198 in 77 K HPGe.", "用聚乙烯邦纳球慢化快中子、用裂变室或 CLYC 甄别强 γ，并用 77 K 高纯锗测出活化金箔 Au-198 (411.8 keV)。");
        pair("exp_43_neutron_bonner_fission_psd.steps", "Use the Neutron Bench (or /nucleolab ic_campus): measure 2 MeV fission neutrons with He-3 + 5\" PE, pass 25k µSv/h γ with U-235 Fission Chamber (or CLYC PSD), then irradiate Au-197 foil to extract Au-198 and identify it in 77 K HPGe!", "在中子实验台（或 /nucleolab ic_campus）依次完成：³He + 5\" 邦纳球测裂变快中子；裂变室扛 25k µSv/h 强 γ（或 CLYC 脉冲甄别）；活化金箔取出 Au-198 并送入 77 K HPGe 鉴出 411.8 keV 特征峰！");
        pair("exp_43_neutron_bonner_fission_psd.result", "Neutral particles never ionize directly: every neutron detector uses a nuclear reaction (³He, ¹⁰B, ⁶Li, ²³⁵U, or ¹⁹⁷Au)!", "中子不带电、无法直接电离气体或半导体，一切中子探测器本质上都依赖核反应转化为带电粒子或活化 γ！");
        pair("article.neutron_detection.title", "Neutron physics", "中子探测与邦纳慢化");
        pair("article.neutron_detection.body", "Because neutrons carry zero electric charge, detectors convert them via nuclear reactions: ³He(n,p)³H and ¹⁰B(n,α)⁷Li for thermal neutrons, polyethylene Bonner spheres (2–12\") to thermalize MeV fission and 14.1 MeV D-T neutrons, ²³⁵U fission chambers (~165 MeV fragments) to reject intense reactor gamma backgrounds by >10⁶:1, CLYC crystals for single-probe pulse shape discrimination (PSD), and passive Au-197 foils activated to 411.8 keV Au-198.", "中子不带电荷，必须通过核反应间接探测：³He(n,p)³H 与 ¹⁰B(n,α)⁷Li 专攻热中子；2–12 英寸聚乙烯邦纳球负责把裂变与 14.1 MeV 聚变快中子慢化；涂铀-235 裂变室靠 165 MeV 巨大裂变碎片在强 γ 堆芯场中实现百万比一 γ 抑制；CLYC 晶体可单探头脉冲形状甄别（PSD）；金-197 活化箔完全免疫 γ 与电磁干扰，借 411.8 keV Au-198 精准回推绝对中子通量。");
        pair("article.neutron_detection.note", "Notice the Bonner sphere shift: bare 0\" peaks at thermal 0.025 eV, 5\" peaks near 2 MeV fission, and 10–12\" peaks for 14.1 MeV D-T fusion!", "记住邦纳球规律：裸管响应热中子，5 英寸聚乙烯峰对 2 MeV 裂变中子，10–12 英寸大球专攻 14.1 MeV 氘氚聚变快中子！");

        pair("exp_44_nim_shaping_pet_veto.title", "NIM, PET & Veto", "NIM 核电子学与符合");
        pair("exp_44_nim_shaping_pet_veto.goal", "Master Shaping Amplifier τ optimization, PET 511 keV back-to-back LYSO coincidence, and Cosmic Muon Anti-Coincidence Veto.", "在 NIM 模块机箱中依次调通成形放大器最优 τ、PET 511 keV 双 LYSO 符合与宇宙线反符合否决。");
        pair("exp_44_nim_shaping_pet_veto.steps", "Insert HV, Shaping Amp, and Coincidence NIM modules (or inspect the NIM Lab in /nucleolab ic_campus): optimize τ (~2–4 µs), lock Dual LYSO + F-18 PET 511 keV coincidence, and engage HPGe + Plastic paddle cosmic muon veto!", "在 NIM 机箱装入高压、成形主放与符合模块（或参观 /nucleolab ic_campus 右翼 NIM 实验室）：完成 τ 噪声/堆积权衡、双 LYSO + F-18 的 511 keV 符合锁定，以及 HPGe + 塑料闪烁体宇宙线反符合降本底！");
        pair("exp_44_nim_shaping_pet_veto.result", "Try raising τ to 10 µs at 45k cps to watch pulse pile-up soar, or swapping LYSO for slow CsI to see PET random coincidences explode!", "试试在 45k cps 高计数率下把 τ 调大到 10 µs 观察脉冲堆积飙升，或把 LYSO 换成慢衰减 CsI 亲眼见识 PET 偶然符合暴增！");
        pair("article.nim_electronics.title", "NIM electronics", "NIM 核电子学与符合技术");
        pair("article.nim_electronics.body", "A detector is only half the instrument: the Modular NIM crate turns tiny charge pulses into calibrated physics. Shaping time τ balances low-rate electronic noise (ENC) against high-rate pile-up; nanosecond coincidence windows isolate true back-to-back 511 keV positron annihilation pairs for PET (R_acc = 2τ_w R₁R₂, rewarding fast 40 ns LYSO); and anti-coincidence plastic paddles veto penetrating cosmic muons to cut HPGe continuum background by >85%.", "探测器只是仪器的一半，NIM 核电子学链决定最终信噪比。成形时间常数 τ 在低计数电子学噪声（ENC）与高计数脉冲堆积间寻找最优谷点；纳秒级符合电路利用 R_acc = 2τ_w R₁R₂ 筛出 511 keV 正电子背靠背湮没光子（40 ns 快衰减 LYSO 完胜慢晶体）；反符合塑料闪烁体则在宇宙线 μ 子穿顶时瞬时关门否决，将 HPGe 本底压降 85% 以上。");
        pair("article.nim_electronics.note", "Always respect detector HV limits: exceeding silicon or PMT breakdown immediately triggers the NIM HV overcurrent trip interlock!", "严守高压红线：反偏压超过硅芯片或光电倍增管击穿阈值时，NIM 高压电源将立即触发过流保护跳闸！");

        pair("exp_45_rps_2of3_and_pid_control.title", "RPS 2/3 & PID rods", "RPS 三取二与闭环 PID");
        pair("exp_45_rps_2of3_and_pid_control.goal", "Verify 1-of-3 alarm immunity, actuate a real 2-of-3 hardwired RPS SCRAM, and engage closed-loop Auto-CRDM PID on a live reactor.", "在运行反应堆上实测 RPS 1/3 仅报警不误停、2/3 硬接线紧急停堆，并开启带 RWP 保护的 Auto-CRDM 闭环 PID。");
        pair("exp_45_rps_2of3_and_pid_control.steps", "Bind an RPS Cabinet and Auto-CRDM PID to a live Modular Reactor via Shielded I&C Cable (or visit /nucleolab ic_campus): test 1-of-3 trip (reactor keeps running!), test 2-of-3 trip with Ch3 faulted (live SCRAM!), and engage Auto-CRDM PID with an Ex-Core probe.", "用屏蔽仪控线将 RPS 机柜与 Auto-CRDM PID 绑定至运行压水堆（或直接前往 /nucleolab ic_campus 主控台）：依次验证 1/3 仅告警、Ch3 故障下 2/3 仍立刻触发实机停堆，以及堆外核测闭环 PID 自动控棒。");
        pair("exp_45_rps_2of3_and_pid_control.result", "Notice how Rod Withdrawal Prohibit (RWP) clamps rod withdrawal whenever k_eff exceeds 1.006 so closed-loop power maneuvers stay smoothly safe!", "注意 PID 控制器内置的提棒禁止（RWP）限幅：一旦 k_eff > 1.006 即自动禁止继续提棒，让功率调节平稳而不触发超临界停堆！");
        pair("article.nuclear_ic_safety.title", "RPS 2-of-3 & NIS", "核安全仪控：三取二与核测");
        pair("article.nuclear_ic_safety.body", "Nuclear power stations separate normal closed-loop control from safety-grade protection. A 2-out-of-3 Reactor Protection System (RPS) solves both failure modes at once: a single faulty sensor only raises an alarm (preventing costly spurious SCRAMs), while two tripped channels still execute an immediate hardwired SCRAM even if the third channel fails offline. Meanwhile, Ex-Core NIS spans 10 flux decades from He-3 Source Range through Fission Intermediate Range to Ion-Chamber Power Range.", "核电站将正常闭环调节与安全级保护严格解耦。反应堆保护系统（RPS）采用“三取二（2-out-of-3）”表决逻辑，一举消除两类风险：单个探头误报只响告警而不误停堆，而任意两通道超限即便第三通道已故障离线，仍强制硬接线落棒停堆！堆外核测系统（NIS）则用氦-3（源量程）、裂变室（中间量程）与电离室（功率量程）无缝接力横跨 10 个中子通量量级。");
        pair("article.nuclear_ic_safety.note", "You can bind the exact same RPS 2-of-3 Cabinet and Control Room SCADA Console to giant 1:1 Fusion Tokamaks too for fast plasma shutdown!", "同一套 RPS 三取二机柜与主控室 SCADA 大屏同样可用屏蔽仪控线绑定至 1:1 巨型聚变托卡马克，实现等离子体快速保护停机！");

        pair("exp_46_live_facility_ic_mastery.title", "Control Room SCADA", "主控室综合仪控大满贯");
        pair("exp_46_live_facility_ic_mastery.goal", "Operate a live ARM harsh-field beacon, integrate a Main Control Room SCADA Console, and record all 4 detector families (17/17 atlas).", "实测区域辐射监测站（ARM）强场耐受与红石报警、操作主控室综合 SCADA 大屏，并集齐四大探测谱系（17/17 全图谱）。");
        pair("exp_46_live_facility_ic_mastery.steps", "In /nucleolab ic_campus (or your own reactor hall), inspect the ARM CVD Diamond vs Silicon PIN harsh-field beacons, use the Auto-Wired Control Room SCADA Console to export a report or issue Remote SCRAM, and record at least one Gas, Scintillator, Semiconductor, and Neutron detector.", "在 /nucleolab ic_campus（或自建核电站）中查验 ARM 金刚石与硅芯片强场耐受对比报警站，操作已一键组网的主控室 SCADA 大屏导出报告或远程停堆，并在手札第八页签集齐气体、闪烁体、半导体与中子四大探测谱系。");
        pair("exp_46_live_facility_ic_mastery.result", "From radiation shielding and 13 fission reactors to 10 fusion platforms, 17 live detectors, NIM electronics, and live I&C — your NucleoLab 5.0 mastery is complete!", "从辐射屏蔽、13 座巨型裂变堆、10 大聚变装置，到 17/17 实装探测器、NIM 电子学与核安全主控室闭环联动——《核理视界 5.0》核科学与核工程全谱系探索达成！");
        pair("article.control_room_scada.title", "Main Control Room", "核电主控室与抗辐照监测");
        pair("article.control_room_scada.body", "A modern nuclear Main Control Room unifies Ex-Core reactor/fusion telemetry, RPS 2-of-3 protection lamps, closed-loop Auto-CRDM status, and plant-wide Area Radiation Monitors (ARMs) driving real facility alarms. Right inside harsh beamlines and reactor vaults, wide-bandgap CVD Diamond and U-235 Fission Chambers keep reporting accurately long after ordinary silicon diodes suffer lattice displacement damage.", "现代核电主控室（SCADA）将堆芯/聚变功率、RPS 三取二保护母线、Auto-CRDM 闭环棒位与全厂区域辐射监测站（ARM）汇聚于全景监控大屏，并驱动现场声光与红石联锁。在强中子与强 γ 束流区，宽禁带 CVD 金刚石与裂变电离室能长期坚守，而普通硅二极管会因晶格位错损伤迅速失效。");
        pair("article.control_room_scada.note", "Run /nucleolab ic_campus anytime for an immediately playable live Modular PWR coupled to a Main Control Room, Neutron/HPGe Bay, and 3-bench NIM Electronics Lab!", "随时运行 /nucleolab ic_campus，一键体验运行中大型压水堆直连主控室 RPS/PID/ARM、中子-金箔-HPGe 实验室与三台 NIM 核电子学机箱！");

        // WP-49 Stage 7 (5.1.0) Experiments (47-50): 50 Total Guided Experiments!
        pair("stage7", "S7", "七期");
        pair("exp_47_upstream_refining_metrology.title", "12N Ge, FZ & C-V QA", "12N 锗区熔、FZ 硅与 C-V 表征");
        pair("exp_47_upstream_refining_metrology.goal", "Zone-refine 12N Ge (or pull FZ silicon), fabricate a UHV PMT/SiPM, and verify full depletion V_fd or He leak QA.", "完成 12N 锗区熔或 FZ 高阻硅拉制、真空 PMT/SiPM 制造，并通过 C-V 全耗尽或氦质谱检漏质检。");
        pair("exp_47_upstream_refining_metrology.steps", "Visit /nucleolab advanced_lab (Left Wing): run 9 RF sweeps + tail crop on 6N Ge, pull crucible-free FZ silicon, fabricate a clean 10-stage UHV PMT (try toggling leak to see cathode poisoning!), and verify the C-V full-depletion knee V_fd & He leak!", "前往 /nucleolab advanced_lab 左翼：6N 锗经 9 次高频扫熔并切尾获 12N 高纯锗；对比拉制 CZ 与无坩埚 FZ 高阻硅；制造 10 级超高真空 PMT（可切换漏气演示阴极中毒）；并在表征台测量 C-V 拐点 V_fd 与氦质谱检漏！");
        pair("exp_47_upstream_refining_metrology.result", "Compare low-resistivity CZ silicon (15 Ω·cm, undepleted at 200 V) against crucible-free FZ (12,000 Ω·cm, flat plateau past ~105 V)!", "直观对比直拉 CZ 硅（15 Ω·cm、200 V 仍未耗尽）与无坩埚浮区 FZ 硅（12,000 Ω·cm、约 105 V 呈现清晰 C-V 饱和拐点）！");
        pair("article.upstream_metrology.title", "Zone refining & C-V", "12N 区熔、FZ 硅与精密表征");
        pair("article.upstream_metrology.body", "World-class detectors start with extreme material purity: RF zone refining sweeps impurities to the germanium ingot tail (Pfann segregation) until cutting the tail yields 12N (≤10¹⁰ cm⁻³) HPGe; crucible-free Float-Zone melting avoids quartz oxygen so PIN/SDD silicon reaches 12,000 Ω·cm; vacuum PMTs demand UHV alkali-cathode sealing; and C-V (1/C² vs V) curves pinpoint exact full-depletion voltage V_fd alongside ≤10⁻⁹ mbar·L/s helium leak checks.", "顶级探测器的根基在于极限材料纯度与质检：高频区熔借分凝效应把 6N 粗锗杂质赶向锭尾并切尾得到 12N 高纯锗；无坩埚浮区（FZ）避开石英氧污染，使 PIN/SDD 硅阻值飙升至 12,000 Ω·cm；真空 PMT 严防微量空气毒化双碱阴极；C-V 曲线（1/C² 对偏压）精准定位全耗尽电压拐点 V_fd，氦质谱检漏严把 10⁻⁹ mbar·L/s 超高真空关。");
        pair("article.upstream_metrology.note", "Remember why SiPMs trade overvoltage: higher ΔV boosts PDE, yet excess ΔV spikes optical crosstalk and every +8 °C doubles dark count rate (DCR)!", "记住 SiPM 的工程权衡：提高过偏压 ΔV 可增高探测效率 PDE，但超限会引发光学串扰暴增，且温度每升 8 °C 暗计数率（DCR）翻倍！");

        pair("exp_48_czt_labr3_sdd_modern_specs.title", "CZT, LaBr₃ & SDD", "常温 CZT、溴化镧与 SDD");
        pair("exp_48_czt_labr3_sdd_modern_specs.goal", "Resolve Cs-137 with room-temp Frisch CZT (1.45%), detect La-138 in LaBr₃(Ce), and identify an XRF metal with -30 °C SDD.", "用常温 Frisch 栅 CZT 分辨 Cs-137，在溴化镧 LaBr₃(Ce) 检出天然 La-138 自本底，并用 -30 °C SDD 完成 125 eV XRF 元素分析。");
        pair("exp_48_czt_labr3_sdd_modern_specs.steps", "In /nucleolab advanced_lab (Center): compare Planar hole-tailing vs Frisch Grid CZT, check empty-chamber La-138 (789/1436 keV) in LaBr₃(Ce), and resolve Copper/Iron/Gold/Lead K/L X-ray fluorescence with -30 °C Peltier SDD!", "在 /nucleolab advanced_lab 中区：对比 CZT 平面电极空穴拖尾与 Frisch 栅常温 1.45% 锐峰；用溴化镧测出 789/1436 keV 天然 La-138 自本底；再开启 -30 °C 帕尔贴用 SDD 解析铜/铁/金/铅特征 XRF 谱线！");
        pair("exp_48_czt_labr3_sdd_modern_specs.result", "Three modern specialists fill the exact gaps between NaI(Tl) and 77 K HPGe: room-temp CZT (1.4%), ultra-fast LaBr₃ (2.8%/16 ns), and 125 eV XRF SDD!", "三大现代谱仪精准填补了 NaI(Tl) 与 77 K 高纯锗之间的全部生态位：常温 1.4% CZT、超快 2.8%/16 ns 溴化镧与 125 eV 元素荧光 SDD！");
        pair("article.modern_spectrometers.title", "CZT, LaBr₃ & SDD", "现代谱仪：CZT/溴化镧/SDD");
        pair("article.modern_spectrometers.body", "CdZnTe (1.57 eV bandgap) achieves ~1.4% FWHM at room temperature without liquid nitrogen — once Frisch-grid or pixelated electrodes suppress poor hole mobility tailing and THM annealing removes Te inclusions. LaBr₃(Ce) leads commercial scintillators at ~2.8% FWHM and 16 ns timing despite hyper-hygroscopicity and primordial La-138 self-background. Silicon Drift Detectors (SDD) drift electrons into a tiny low-capacitance anode under -30 °C Peltier cooling for ~125 eV XRF spectroscopy.", "碲锌镉 CZT 借 1.57 eV 宽禁带在常温免液氮下即可实现 ~1.4% FWHM，关键在于用 Frisch 栅或像素电极做单极性电子感应以消除空穴拖尾，并经 THM 退火去碲夹杂；溴化镧 LaBr₃(Ce) 以 ~2.8% FWHM 与 16 ns 极快衰减领跑商业闪烁体，但极易潮解且自带 La-138 放射性本底；硅漂移探测器 SDD 靠同心漂移环与 -30 °C 帕尔贴电制冷实现 ~125 eV XRF 元素无损分析。");
        pair("article.modern_spectrometers.note", "Empty-chamber LaBr₃(Ce) automatically unlocks core nuclide La-138 (#37) in your Nuclide Chart!", "用溴化镧 LaBr₃(Ce) 测空腔自本底时，将自动在《核素图》中点亮第 37 号核心核素 La-138！");

        pair("exp_49_tld_osl_personal_dosimetry.title", "TLD/OSL badge loop", "TLD/OSL 个人剂量闭环");
        pair("exp_49_tld_osl_personal_dosimetry.goal", "Read an exposed wearable TLD/OSL personal badge's Glow/OSL curve and cleanly anneal it to zero at 350 °C.", "读取受照佩戴后的 TLD/OSL 个人剂量工牌辉光/光释光曲线，并在 350 °C 退火炉中彻底清零复用。");
        pair("exp_49_tld_osl_personal_dosimetry.steps", "Carry a TLD-100 or OSL badge near any radiation source (or use the exposed badge in /nucleolab advanced_lab), read its Randall-Wilkins Glow Curve in the Dosimetry Reader, test 200 °C incomplete annealing bias vs 350 °C clean zeroing!", "随身佩戴 TLD-100 或 OSL 工牌靠近任意辐射源巡检（或使用 /nucleolab advanced_lab 内的受照工牌），在读出仪中观测 210 °C 辉光主峰，并对比 200 °C 退火不全残余本底、350 °C 完美清零与 460 °C 过热报废！");
        pair("exp_49_tld_osl_personal_dosimetry.result", "Every nuclear worker's lapel badge operates on crystal lattice electron traps emptied by heat (TLD) or green laser light (OSL)!", "每位核工业从业者胸前的无源剂量工牌，本质都是把辐射能量锁在晶格陷阱中，再用加热（TLD）或绿光激光（OSL）定量释放读数！");
        pair("article.passive_dosimetry.title", "TLD & OSL badges", "热释光与光释光个人剂量");
        pair("article.passive_dosimetry.body", "Passive personal dosimeters need no batteries: ionizing radiation traps electrons inside doped crystal defects (TLD-100 LiF:Mg,Ti or OSL Al₂O₃:C). Heating a TLD from 50 to 350 °C releases a characteristic Randall-Wilkins Glow Curve peaking at ~210 °C (Peak 5), whereas OSL stimulates luminescence optically with 532 nm green light allowing re-reads. Controlled 300–400 °C annealing zeroes the traps for reuse; under-annealing leaves phantom background bias and >420 °C permanently damages luminescence centers.", "无源个人剂量工牌无需电池，靠辐照将电子俘获在掺杂晶体缺陷陷阱中：TLD-100（LiF:Mg,Ti）经 50–350 °C 加热释放 210 °C 主峰辉光曲线（Glow Curve）；OSL（Al₂O₃:C）经 532 nm 绿光激发读出且支持重复复测。300–400 °C 规范退火可彻底清零复用；退火温度过低会残留虚假本底，超过 420 °C 则永久烧毁发光中心。");
        pair("article.passive_dosimetry.note", "Carry a TLD or OSL badge while patrolling a live BWR turbine hall or Fusion Park to measure your real in-world tour dose!", "随身携带 TLD 或 OSL 工牌去巡检沸水堆汽轮机间或聚变展园，就能读出真实的实机巡检累积微西弗剂量！");

        pair("exp_50_mwpc_gem_and_22_mastery.title", "2D GEM & 22/22 atlas", "二维 GEM 与 22/22 全谱系");
        pair("exp_50_mwpc_gem_and_22_mastery.goal", "Lock a 2D beam profile with MWPC or Triple-GEM and record all five detector families across the 22/22 Detector Atlas.", "用多丝室 MWPC 或三层 GEM 锁定二维束流剖面，并在 22/22 探测图谱中集齐全部五大辐射探测家族。");
        pair("exp_50_mwpc_gem_and_22_mastery.steps", "In /nucleolab advanced_lab (Right Wing), compare MWPC (wire-tension short & 1.2 MHz space-charge saturation) against Triple-GEM (70 µm MHz profile, >450 V spark limit), and complete all five families (Gas, Scintillator, Semiconductor, Neutron & Dosimetry)!", "在 /nucleolab advanced_lab 右翼对比 MWPC（丝张力短路、1.2 MHz 空间电荷饱和）与 Triple-GEM（70 µm 抗 MHz 束斑、>450 V 微孔打火），并在手札第八页签集齐气体、闪烁体、半导体、中子与个人剂量五大谱系！");
        pair("exp_50_mwpc_gem_and_22_mastery.result", "50/50 Guided Experiments, 37/37 Core Nuclides, 22/22 Live Detectors, 13/13 Fission Reactors, 10/10 Fusion Facilities & Safety-Grade I&C complete!", "50/50 引导实验、37/37 核心核素、22/22 实装探测器、13/13 巨型裂变电站、10/10 聚变大科学装置与核安全仪控全部圆满收官！");
        pair("article.beam_trackers_2d.title", "MWPC & Triple-GEM", "二维径迹：多丝室与 GEM");
        pair("article.beam_trackers_2d.body", "Georges Charpak's Nobel-winning Multi-Wire Proportional Chamber (MWPC) replaced slow photographs with electronic 2D position readout, though uneven wire tension risks shorts and positive ion space charge saturates rates above ~350 kHz. Modern Triple-GEM stacks three copper-clad Kapton foils etched with 70 µm micro-holes, sustaining MHz accelerator beam rates at sub-100 µm precision as long as per-foil voltage stays safely below the ~450 V spark threshold.", "夏帕克获诺贝尔奖的多丝正比室（MWPC）开启了电子化二维径迹时代，但在丝张力不均时易短路且超 350 kHz 后受正离子空间电荷饱和；现代三层 GEM 采用蚀刻 70 µm 微孔的覆铜聚酰亚胺膜级联倍增，在百微米精度下轻松扛住 MHz 级强束流，只要单层膜电压严格控制在 ~450 V 打火红线以下。");
        pair("article.beam_trackers_2d.note", "Link any 2D Beam Profiler directly to a Cyclotron using the Shielded I&C Signal Cable to monitor live accelerator beam alignment!", "用屏蔽核仪控信号线即可把二维束流剖面仪直接接入回旋加速器，实时监控加速器束斑居中与失谐！");

        // 6.0.0 Stage 8: Ionizing Radiation Metrology & Primary Standards (Exp 51-55)
        pair("stage8", "S8", "八期");
        pair("exp_51_dosimetry_primary_standards.title", "Dosimetry primaries", "剂量原级基准 (FAIC/热计)");
        pair("exp_51_dosimetry_primary_standards.goal", "Qualify the Free-Air / Graphite Cavity Air Kerma primary standard and the mK Water Absorbed-Dose Calorimeter.", "完成自由空气/石墨空腔空气比释动能原级基准，以及毫开尔文水吸收剂量量热计标定。");
        pair("exp_51_dosimetry_primary_standards.steps", "Visit /nucleolab metrology_institute (Left Wing): apply k_TP, k_pol·k_s, Guard Ring & CPE on the Free-Air / Graphite Cavity Primary Standard, then switch to Water Calorimeter with H₂-saturated water to measure 0.478 mK per 2 Gy!", "前往 /nucleolab metrology_institute 左翼：在原级剂量基准台开启温压 k_TP、极性复合修正与保护环完成自由空气/石墨空腔标定，再切换水吸收剂量量热计在 H₂ 饱和下实测 2 Gy 对应 0.478 mK 温升！");
        pair("exp_51_dosimetry_primary_standards.result", "Try turning off k_TP at 26 °C / 96 kPa or disabling H₂ saturation to see air-density and O₂ radiolytic heat-defect errors!", "试试在 26 °C / 96 kPa 关闭温压修正或换含氧水，亲眼见识空气密度与辐射化学热缺陷误差！");
        pair("article.dosimetry_standards.title", "Dosimetry primaries", "电离辐射剂量原级基准");
        pair("article.dosimetry_standards.body", "National metrology institutes (BIPM, NIM, NIST, PTB) anchor every dosimeter to three physical primary standards: Free-Air Ionization Chambers (FAIC) enforce Charged Particle Equilibrium for 10–300 kV X-rays with atmospheric k_TP, polarity k_pol, and recombination k_s corrections; Graphite Cavity Chambers realize Co-60 Air Kerma via Bragg-Gray cavity theory; and Water Calorimeters directly measure absorbed dose D_w = c_w·ΔT from sub-millikelvin heating in H₂-saturated pure water.", "国际与国家计量基准院（BIPM / NIM / NIST / PTB）通过三大物理原级基准锚定全球剂量量值：中低能 X 射线采用自由空气电离室（FAIC），借电子平衡（CPE）与温压 k_TP/极性/复合修正建立空气比释动能；Co-60 γ 采用基于 Bragg-Gray 空腔理论的高纯石墨空腔室；医用放疗终极基准则采用水吸收剂量量热计，直接测量纯水受照后的毫开尔文（mK）温升（D_w = c_w·ΔT）！");
        pair("article.dosimetry_standards.note", "1 Gy = 1 J/kg warms pure water by only 0.239 millikelvin — yet modern thermistor bridges resolve it to ±0.4%!", "1 戈瑞（1 J/kg）仅让纯水升温 0.239 毫开尔文，精密热敏电阻电桥却能以 ±0.4% 的扩展不确定度精准测出！");

        pair("exp_52_iso_water_phantom_hp10.title", "ISO 4037 Water Slab", "ISO 4037 水体模 Hp(10)");
        pair("exp_52_iso_water_phantom_hp10.goal", "Calibrate a personal dosimeter badge for Hp(10) on the ISO 4037 Laser Rail with the 30×30×15 cm Water Slab Phantom.", "在 ISO 4037 精密激光导轨上配合 30×30×15 cm 水板体模完成个人剂量牌 Hp(10) 校准并签发证书。");
        pair("exp_52_iso_water_phantom_hp10.steps", "In /nucleolab metrology_institute (Left Wing), first try calibrating a TLD/OSL badge free-in-air (without the Water Slab Phantom) to witness the huge missing-backscatter bias, then mount the ISO Water Slab Phantom and sign an ISO/IEC 17025 Certificate!", "在计量院左翼先尝试移开水板体模悬空校准 TLD/OSL 工牌，见证缺少人体背散射带来的严重偏低，再装回 30×30×15 cm 水板体模签发溯源校准证书！");
        pair("exp_52_iso_water_phantom_hp10.result", "At 100 keV X-rays, the human torso reflects up to 42% extra backscatter into your lapel badge — free-in-air calibration is physically invalid for Hp(10)!", "在 100 keV X 射线场中，人体躯干会向胸前工牌反射高达 42% 的背散射光子——因此 Hp(10) 绝不能悬空校准！");
        pair("article.iso_water_phantom.title", "ISO 4037 & Phantoms", "ISO 4037 校准场与体模背散射");
        pair("article.iso_water_phantom.body", "Secondary Standard Dosimetry Laboratories (SSDLs) transfer primary standards along precision laser-aligned ISO 4037 calibration rails. Because personal dose equivalent Hp(10) is defined at 10 mm depth inside the human body, badges MUST be mounted on a standard 30×30×15 cm PMMA Water Slab Phantom that reproduces real torso backscatter.", "次级标准剂量学实验室（SSDL）借助 ISO 4037 精密激光校准导轨向全国传递量值。由于深部个人剂量当量 Hp(10) 定义在人体组织 10 mm 深度处，校准个人剂量工牌时必须贴附在 30×30×15 cm 标准水板体模正面，以真实复现人体躯干背散射！");
        pair("article.iso_water_phantom.note", "Signed ISO/IEC 17025 certificates record the exact calibration factor N and GUM expanded uncertainty U (k=2)!", "每张签发的 ISO/IEC 17025 证书都会持久记录校准因子 N 与 GUM 扩展不确定度 U（k=2）！");

        pair("exp_53_4pi_coincidence_and_tdcr.title", "4πβ–γ & 3-PMT TDCR", "4πβ–γ 符合与 TDCR 活度");
        pair("exp_53_4pi_coincidence_and_tdcr.goal", "Certify absolute activity (Bq) via efficiency-free 4πβ–γ Coincidence and standard-free 3-PMT TDCR liquid scintillation.", "分别用无效率依赖的 4πβ–γ 符合法与三光电管 TDCR 液闪法完成绝对活度（Bq）标定。");
        pair("exp_53_4pi_coincidence_and_tdcr.steps", "In /nucleolab metrology_institute (Center), vary β/γ efficiencies on the 4πβ–γ Counter to prove N0 = Nβ·Nγ/Nc stays invariant, then switch to 3-PMT TDCR with Tritium (H-3) to derive absolute Bq without any external standard!", "在计量院中区先任意调节 4πβ–γ 符合台的 β/γ 效率验证 N0 = Nβ·Nγ/Nc 始终恒定并签发证书，再切至三管 TDCR 放入氚 H-3 完成无标准源绝对活度标定！");
        pair("exp_53_4pi_coincidence_and_tdcr.result", "That is how national standards laboratories create primary Bq reference sources without falling into a chicken-and-egg efficiency paradox!", "正是这两大绝对测量方法打破了“测活度要先知效率、标效率又要有标准源”的先有鸡还是先有蛋悖论！");
        pair("article.activity_absolute.title", "4πβ–γ & TDCR Bq", "活度原级基准：4πβ–γ 与 TDCR");
        pair("article.activity_absolute.body", "Ordinary counters only report cps; converting to true Becquerels (decays/s) requires absolute efficiency. In 4πβ–γ coincidence counting, simultaneous β (Nβ = N0·εβ), γ (Nγ = N0·εγ), and coincidence (Nc = N0·εβ·εγ) rates cancel both efficiencies identically: N0 = Nβ·Nγ/Nc! For pure β (H-3, C-14) or EC (Fe-55) emitters without γ rays, three symmetric PMTs measure the Triple-to-Double Coincidence Ratio (TDCR = T/D) to invert detection efficiency from first principles.", "普通计数仪只能给每秒计数（cps），而 4πβ–γ 符合绝对测量利用 β 道、γ 道与符合道的比值 N0 = Nβ·Nγ/Nc，在数学上精确消去两路探测器效率！对于无 γ 射线的纯 β（H-3、C-14）或电子俘获核素（Fe-55），三只对称光电倍增管测得三重/二重符合比（TDCR = T/D），即可不依赖外标准源直接反演绝对活度 Bq。");
        pair("article.activity_absolute.note", "Always correct high-rate 4πβ–γ data for dead time and resolving-time accidental coincidences!", "高计数率下运行 4πβ–γ 符合必须开启死时间与分辨时间偶然符合修正！");

        pair("exp_54_well_calibrator_and_hpge_tcs.title", "Well & HPGe TCS", "井型活度计与 HPGe TCS");
        pair("exp_54_well_calibrator_and_hpge_tcs.goal", "Verify a clinical 4πγ Hospital Well Dose Calibrator and correct Co-60 True Coincidence Summing (2505 keV) on HPGe.", "完成 4πγ 医院井型活度计正确核素刻度核验，并用 Eu-152 标定 HPGe 效率曲线修正 Co-60 2505 keV 真符合相加。");
        pair("exp_54_well_calibrator_and_hpge_tcs.steps", "In /nucleolab metrology_institute (Center), test wrong-dial F-18 on Tc-99m setting, then match the dial to pass; next switch to HPGe ε(E)+TCS mode, calibrate efficiency with Eu-152, observe close-shelf Co-60 2505 keV summing loss, and enable TCS correction!", "在计量院中区先在井型活度计用 Tc-99m 挡位错测 F-18 见证 >300% 临床误读，切回 F-18 通过；再切换 HPGe 模式用 Eu-152 标定效率曲线、观察 0 cm 贴测 Co-60 的 2505 keV 假和峰丢计数，并开启 TCS 修正签发证书！");
        pair("exp_54_well_calibrator_and_hpge_tcs.result", "True Coincidence Summing (TCS) is a famous trap in gamma metrology: moving a cascade emitter right onto the HPGe endcap steals >14% of its photopeak!", "级联真符合相加（TCS）是 γ 活度计量最著名的陷阱：把 Co-60 紧贴高纯锗端窗测量，1173 与 1332 keV 同时击中晶体会偷走 14% 以上的全能峰面积！");
        pair("article.well_and_tcs.title", "Well & HPGe TCS", "医院井型活度计与真符合相加");
        pair("article.well_and_tcs.body", "Every hospital radiopharmaceutical syringe passes through a pressurized 4πγ Well Ionization Chamber before patient injection — selecting the wrong nuclide dial or ignoring thick-glass vial self-absorption causes immediate dosing errors. On HPGe spectrometers, multi-line Eu-152 (121.8–1408 keV) calibrates full-energy peak efficiency ε(E), while cascade emitters like Co-60 require True Coincidence Summing (TCS) corrections whenever placed close to the crystal.", "核医学科每支给药注射器都须先过高压 4πγ 井型活度计——选错核素刻度系数或忽略厚玻璃瓶对低能 γ 的自吸收都会造成严重临床误差。在 HPGe 活度测量中，多线标准源 Eu-152 用于拟合宽能区效率曲线 ε(E)，而 Co-60 等级联发射核素贴近晶体时会发生 1173+1332=2505 keV 真符合相加，必须启用 TCS 修正或拉远测距！");
        pair("article.well_and_tcs.note", "Calibrating with Eu-152 automatically records core nuclide Eu-152 (#40) in your Nuclide Chart!", "使用 Eu-152 完成效率标定还会自动点亮《核素图》中的核心核素 Eu-152！");

        pair("exp_55_mnbath_shadow_cone_rcd.title", "MnSO₄, Cone & R_Cd", "锰浴池、影锥与镉差法");
        pair("exp_55_mnbath_shadow_cone_rcd.goal", "Calibrate Cf-252 in the 1 m MnSO₄ Bath, run ISO 8529 Shadow Cone subtraction, and measure Thermal Pile Cadmium Ratio R_Cd.", "在 1 米硫酸锰浴池活化 Mn-56 标定 Cf-252，完成 ISO 8529 影锥散射相减，并测出热中子石墨堆镉比 R_Cd。");
        pair("exp_55_mnbath_shadow_cone_rcd.steps", "In /nucleolab metrology_institute (Right Wing), activate Mn-56 in the MnSO₄ Bath for Cf-252, run ISO 8529 Shadow Cone direct-minus-scatter on a low-scatter grid, then switch to Thermal Pile with Gold-197 + 1 mm Cadmium cover to measure R_Cd!", "在计量院右翼先用 1 米硫酸锰浴池活化 Mn-56 标定 Cf-252 绝对发射率，再在 ISO 8529 架空低散射大厅插影锥相减标定直射中子 H*(10)，最后切至热中子石墨堆放入金箔与 1 mm 镉盒测出镉比 R_Cd！");
        pair("exp_55_mnbath_shadow_cone_rcd.result", "Dosimetry, Activity & Neutron Metrology complete! All 40 core nuclides and 55 guided experiments now anchor to national primary standards!", "剂量、活度、中子三大电离辐射计量基准全线贯通！40 种核心核素与 55 项实验全面接入国家原级基准溯源体系！");
        pair("article.neutron_metrology.title", "Neutron metrology", "中子计量：锰浴池、影锥与镉比");
        pair("article.neutron_metrology.body", "Absolute neutron metrology conquers three hurdles: (1) The 1 m Manganese Sulphate Bath thermalizes all Cf-252/Am-Be neutrons into Mn-55(n,γ)Mn-56 (846.8 keV) to measure source emission rate (s⁻¹); (2) ISO 8529 low-scatter halls insert an Iron + Borated-PE Shadow Cone so subtracting shadowed scatter from unshadowed counts isolates pure direct fluence; and (3) Thermal Graphite Piles compare bare vs 1 mm Cadmium-covered Au-197 foils (Cadmium Ratio R_Cd) to separate pure <0.5 eV thermal neutrons.", "中子计量攻克了三大世界级难题：① 1 米硫酸锰浴池把全部中子慢化并活化 Mn-55→Mn-56（846.8 keV），反推源的绝对中子发射率（s⁻¹）；② ISO 8529 架空低散射大厅用铁+含硼聚乙烯影锥把“直射+房间散射”减去“纯散射”，还原纯净直射 H*(10)；③ 标准热中子石墨堆借裸金箔与 1 mm 镉盒金箔的镉比 R_Cd 剥离超热中子干扰！");
        pair("article.neutron_metrology.note", "Running the Manganese Bath unlocks both Cf-252 (#39) and activated Mn-56 (#38) in your Nuclide Chart!", "运行硫酸锰浴池会自动解锁《核素图》中的 Cf-252 与活化产物 Mn-56！");

        // 7.0.0 Stage 9: Realistic Accelerators, Dual-Route Isotope Production & Nuclear Medicine (Exp 56-62)
        pair("stage9", "S9", "九期");
        pair("exp_56_tandem_and_srf_linac.title", "Tandem & 2 K SRF LINAC", "串列静电与超导 LINAC");
        pair("exp_56_tandem_and_srf_linac.goal", "Extract a charge-stripped Tandem Van de Graaff beam and lock a 2 K Liquid-He Niobium SRF LINAC.", "完成 SF₆ 绝缘串列剥离加速引出，并启动 2 K 液氦超导铌腔直线加速器（LINAC）。");
        pair("exp_56_tandem_and_srf_linac.steps", "Visit /nucleolab accelerator_isotope_center (Left Wing): load the Carbon Stripper Foil with SF₆ ON to get (1+q)V MeV, then switch to 2 K Nb SRF LINAC mode with Niobium SRF Cavities to reach >200 MeV CW!", "前往 /nucleolab accelerator_isotope_center 左翼：装入碳剥离膜并开启 SF₆ 体验 (1+q)V 倍增加速，再切至 2 K 超导铌腔 LINAC 装入铌腔实现 >200 MeV 连续波束流！");
        pair("exp_56_tandem_and_srf_linac.result", "Try turning off SF₆ at 10 MV to see HV arcing, or turning off 2 K Liquid-He to trigger an SRF quench!", "试试在 10 MV 关闭 SF₆ 观察高压拉弧，或在超导模式关闭 2 K 制冷体验射频腔失超！");
        pair("article.tandem_linac.title", "Tandem & SRF LINAC", "串列静电与超导直线加速器");
        pair("article.tandem_linac.body", "Tandem Van de Graaff accelerators use one MV terminal twice: negative ions accelerate toward +V, pass through an ultra-thin carbon stripper foil into +q ions, and repel away to (1+q)V MeV inside pressurized SF₆ gas. Beyond ~30 MeV, Superconducting RF LINACs chain RFQ, DTL (drift tubes growing as βλ/2), and 2 K niobium SRF cavities sustaining 25 MV/m continuous waves.", "串列静电加速器巧借碳剥离膜把同一高压端用两遍：负离子冲向 +V 高压端被剥成 +q 正离子，再被排斥加速至 (1+q)V MeV（须充 SF₆ 防拉弧）。迈向百 MeV 以上则靠超导直线加速器（RFQ → 漂移管 DTL → 2 K 液氦超导铌腔 SRF）持续注入能量。");
        pair("article.tandem_linac.note", "Superconducting LINACs serve as the front-end injector for synchrotrons, spallation neutron sources, and XFELs!", "超导直线加速器正是同步加速器、散裂中子源与自由电子激光的前级发动机！");

        pair("exp_57_isochronous_spiral_cyclotron.title", "Isochronous Cyclotron", "等时性螺旋扇回旋加速器");
        pair("exp_57_isochronous_spiral_cyclotron.goal", "Overcome relativistic mass-increase phase slip using radial B(r) and spiral-sector AVF focusing.", "用径向递增等时性磁场 B(r) 与螺旋扇 AVF 聚焦克服相对论增重导致的射频失步。");
        pair("exp_57_isochronous_spiral_cyclotron.steps", "At the Ring Accelerator Console, try 120 MeV with a flat uniform field (watch RF phase slip past 90°!), then enable Isochronous B(r) + Spiral AVF Focusing to extract a clean 120 MeV beam!", "在环形加速器控制台先用均匀平磁场尝试 120 MeV 见证相对论射频失步，再开启等时性 B(r) 与螺旋扇 AVF 聚焦成功引出 120 MeV 束流！");
        pair("exp_57_isochronous_spiral_cyclotron.result", "Above ~25 MeV, protons gain relativistic mass γ = 1 + E/mc², slowing down unless B(r) increases proportionally with radius!", "质子超过 ~25 MeV 后相对论质量 γ 增大导致回旋变慢，唯有让磁场 B(r) 随半径同步增强并配螺旋扇聚焦才能保持同步！");
        pair("article.isochronous_cyc.title", "Isochronous AVF", "等时性回旋与螺旋扇聚焦");
        pair("article.isochronous_cyc.body", "Classical uniform-field cyclotrons stall near 25 MeV because relativistic γ lowers orbital frequency. Azimuthally Varying Field (AVF) isochronous cyclotrons ramp B(r) = γ(r)·B₀ outward while sculpted spiral hills and valleys restore vertical focusing, powering modern 70–250 MeV isotope and proton-therapy cyclotrons.", "经典均匀磁场回旋加速器受相对论 γ 限制止步于 ~25 MeV；现代等时性螺旋扇（AVF）回旋让磁场 B(r)=γ(r)B₀ 随半径递增，同时用螺旋磁极峰谷提供强轴向聚焦，成为 70–250 MeV 医用与核物理主力。");
        pair("article.isochronous_cyc.note", "Check the edge field readout: at 120 MeV (γ = 1.128), outer B must climb 12.8% above central B₀!", "留意控制台的边缘磁场读数：120 MeV 处（γ=1.128）外缘磁场必须比中心高出 12.8%！");

        pair("exp_58_synchrotron_fodo_and_lwfa.title", "Synchrotron & LWFA", "同步储存环与激光尾波加速");
        pair("exp_58_synchrotron_fodo_and_lwfa.goal", "Store a multi-GeV beam in a FODO Synchrotron Ring with Beam Dump interlock and fire an LWFA plasma wakefield.", "在配束流垃圾桶联锁的 FODO 同步储存环稳定储束，并测试 >50 GeV/m 激光尾波场加速。");
        pair("exp_58_synchrotron_fodo_and_lwfa.steps", "In Synchrotron mode with FODO Quadrupoles & nearby Beam Dump Shield, test half-integer resonance Q=4.50 (BLM aborts to Beam Dump!), tune to safe Q=4.23 to store 12 GeV, then switch to LWFA to compare >50 GeV/m plasma acceleration!", "切至同步储存环装入 FODO 四极磁铁并确认旁侧束流垃圾桶，先试 Q=4.50 半整数共振触发 BLM 紧急卸束，再调至安全工作点 Q=4.23 储存 12 GeV 束流，最后体验 LWFA 激光尾波场！");
        pair("exp_58_synchrotron_fodo_and_lwfa.result", "Synchrotrons scale to TeV energies by ramping dipole B(t) & RF in lockstep; LWFA packs GeV acceleration into millimeters!", "同步加速器靠弯转磁场与射频同步爬坡迈向 GeV–TeV；前沿激光尾波场（LWFA）则能在毫米等离子体中实现 GeV 加速！");
        pair("article.synchrotron_lwfa.title", "FODO Ring & LWFA", "同步环束流光学与尾波加速");
        pair("article.synchrotron_lwfa.body", "Synchrotrons keep a fixed ring radius by synchronously ramping bending dipoles B(t) and RF frequency f_RF(t) as energy climbs. Alternating Focusing/Defocusing (FODO) quadrupoles stabilize orbits so long as the betatron tune Q avoids integer/half-integer resonances, while sextupoles fix chromaticity and Beam Loss Monitors fire an instant dump into a tungsten Beam Dump.", "同步加速器保持恒定轨道半径，随能量同步爬升二极弯转磁场与射频频率。FODO 四极磁铁格实现强聚焦，工作点 Q 必须避开整数/半整数共振线，否则束流损失监测器（BLM）立即将束流安全导入水冷钨铜束流垃圾桶！");
        pair("article.synchrotron_lwfa.note", "Plasma has no metal walls to arc, letting Laser Wakefield Acceleration exceed 2,000× the 25 MV/m Nb SRF gradient!", "等离子体早已电离、不存在金属腔击穿极限，令激光尾波场加速梯度超 2 K 铌腔 2,000 倍以上！");

        pair("exp_59_reactor_rabbit_and_accel_target.title", "Dual-Route Isotopes", "反应堆跑兔与高流强打靶");
        pair("exp_59_reactor_rabbit_and_accel_target.goal", "Produce both a Reactor Rabbit neutron-rich capsule (Lu-177/Mo-99) and an Accelerator charged-particle capsule (F-18/At-211).", "分别通过反应堆气动跑兔（产富中子 Lu-177/Mo-99）与高流强加速器打靶（产缺中子 F-18/At-211）产出辐照靶盒。");
        pair("exp_59_reactor_rabbit_and_accel_target.steps", "At the Isotope Target Station (Center Wing), test uncooled 60 µA F-18 bombardment (Havar window burn-through!), restore water cooling to irradiate F-18, and switch to Reactor Rabbit mode to produce Lu-177!", "在中区同位素打靶站先尝试无冷却 60 µA 轰击 F-18 靶窗见证烧穿联锁，通水冷却成功辐照出 F-18 靶盒，再切至反应堆跑兔路线辐照出 Lu-177 靶盒！");
        pair("exp_59_reactor_rabbit_and_accel_target.result", "Reactors and accelerators are complementary halves of nuclear medicine: reactors make β⁻ therapy isotopes; accelerators make β⁺ PET and α TAT isotopes!", "反应堆与加速器在核医学中优势互补：反应堆专产富中子 β⁻ 治疗核素，加速器专产缺中子 PET 显像与靶向 α 核素！");
        pair("article.dual_isotopes.title", "Dual Isotope Routes", "医用同位素双路线生产");
        pair("article.dual_isotopes.body", "Nuclear medicine relies on two complementary production engines: Reactor irradiation channels & Pneumatic Rabbits add neutrons to yield n-rich β⁻ emitters (Mo-99, I-131, Lu-177, Pu-238), while high-current cyclotrons bombard liquid/gas/solid targets to produce proton-rich PET tracers (F-18, C-11, Ga-68) and Targeted Alpha emitters (At-211) — requiring intense water/helium cooling to prevent target window melt-through.", "现代医用同位素依赖互补双引擎：反应堆辐照孔道与气动跑兔通过中子俘获/裂变生产富中子核素（Mo-99、I-131、Lu-177、Pu-238）；高流强回旋加速器通过质子/α 轰击生产缺中子 PET（F-18、C-11、Ga-68）与靶向 α 核素（At-211），靶窗高热流冷却是关键安全红线。");
        pair("article.dual_isotopes.note", "Ultra-short 20-minute C-11 explains why major PET hospitals install compact cyclotrons right beside their hot cells!", "20 分钟超短半衰期的 C-11 直观解释了为什么大型核医学中心必须在热室旁自建回旋加速器！");

        pair("exp_60_hot_cell_hepa_and_qc.title", "HEPA Hot Cell & QC", "铅玻璃 HEPA 热室与核药放行");
        pair("exp_60_hot_cell_hepa_and_qc.goal", "Separate an irradiated target capsule inside the negative-pressure HEPA Hot Cell with a signed 6.0.0 QC Certificate.", "在负压 HEPA 铅屏蔽热室中经层析柱分离与 6.0.0 质控证书核验，放行临床核药注射液。");
        pair("exp_60_hot_cell_hepa_and_qc.steps", "Load an irradiated F-18 or Lu-177 capsule into the Hot Cell, verify HEPA lockout when negative pressure is off, then engage HEPA + closed Lead Glass + Column + signed 6.0.0 QC Certificate to release ¹⁸F-FDG or ¹⁷⁷Lu-PSMA!", "把已辐照的 F-18 或 Lu-177 靶盒送入铅屏蔽热室，先验证关闭负压 HEPA 的安全锁死，再全开负压 HEPA、闭合铅玻璃、装入层析柱与已签发 6.0.0 证书放行临床核药！");
        pair("exp_60_hot_cell_hepa_and_qc.result", "Your 6.0.0 Metrology Certificate directly unlocks clinical radiopharmaceutical release — closing the loop from physics to hospital safety!", "你在 6.0.0 计量基准院签发的校准质控证书在此成为临床核药放行的强制安全关口！");
        pair("article.hot_cell_qc.title", "Hot Cells & QC", "铅屏蔽热室与核药放化质控");
        pair("article.hot_cell_qc.body", "Freshly irradiated targets contain gigabecquerels of activity and trace impurities. Radiochemists open them remotely via master-slave tele-manipulators behind yellow high-density lead glass inside negative-pressure HEPA hot cells, purify the product on ion-exchange columns, and require verified radiochemical/radionuclidic purity plus 4πγ Well Calibrator QC before releasing clinical vials.", "刚出堆/出靶的辐照盒活度极高，必须置于厚重黄色铅玻璃后的负压 HEPA 热室内，由主从遥控机械手远程开壳、酸溶与离子交换层析纯化，并经 4πγ 井型活度计与 HPGe 核纯度质控合格后方可放行临床！");
        pair("article.hot_cell_qc.note", "Processing Lu-177, Ga-68, C-11, or At-211 capsules automatically unlocks them in your 44-nuclide Chart!", "在热室成功分离 Lu-177、Ga-68、C-11 或 At-211 时，会自动点亮《核素图》对应核心核素！");

        pair("exp_61_proton_carbon_bragg_peak.title", "Proton Bragg Peak", "质子与碳离子布拉格峰放疗");
        pair("exp_61_proton_carbon_bragg_peak.goal", "Compare 6 MV X-rays against Proton / Carbon-12 Bragg Peak depth-dose curves and deliver a zero-exit-dose tumor plan.", "对比 6 MV X 射线与质子/碳-12 深度剂量曲线，执行后端零出射剂量的布拉格峰精准放疗计划。");
        pair("exp_61_proton_carbon_bragg_peak.steps", "In the Hadron Clinic (Right Wing), inspect 6 MV X-ray high entrance/exit dose on the 30 cm depth plot, then switch to 147 MeV Proton (or 285 MeV/u Carbon-12) Bragg Peak to hit the 15 cm tumor with ~0% exit dose behind it!", "前往右翼放疗中心，先在 30 cm 深度剂量图对比 6 MV X 射线的入射与贯穿出射损伤，再切换 147 MeV 质子（或 285 MeV/u 碳-12）布拉格峰，以近乎零出射剂量精准命中 15 cm 深处病灶！");
        pair("exp_61_proton_carbon_bragg_peak.result", "Charged hadrons slow down via Bethe-Bloch 1/β² stopping power, dumping maximum energy right at the end of their range — protecting critical organs behind the tumor!", "带电重粒子按 Bethe-Bloch 公式在射程末端骤增能量沉积形成尖锐布拉格峰，完美保护肿瘤后方的脑干或脊髓！");
        pair("article.hadron_bragg.title", "Bragg Peak therapy", "质子重离子布拉格峰精准放疗");
        pair("article.hadron_bragg.body", "Unlike X-ray photons that attenuate exponentially through the whole body, protons and Carbon-12 ions lose energy inversely with velocity squared (Bethe-Bloch formula), creating a sharp Bragg Peak at an energy-tunable depth followed by virtually zero exit dose. Carbon-12 additionally delivers ~2.8× Relative Biological Effectiveness (RBE) against radioresistant tumors.", "与贯穿全身指数衰减的 X 射线不同，质子和碳-12 离子沿 Bethe-Bloch 阻止本领在射程终点释放绝大部分能量形成布拉格峰，其后剂量断崖归零；碳-12 还具备约 2.8 倍相对生物学效应（RBE），可攻克常规放疗抗拒型肿瘤。");
        pair("article.hadron_bragg.note", "Enable the SOBP (Spread-Out Bragg Peak) range modulator to cover a wider finite tumor volume uniformly!", "开启 SOBP 展宽布拉格峰调制器，可将尖峰叠加展宽以均匀覆盖整个三维肿瘤体积！");

        pair("exp_62_bnct_boron_neutron_capture.title", "BNCT Cellular Kill", "BNCT 硼中子俘获细胞级治疗");
        pair("exp_62_bnct_boron_neutron_capture.goal", "Filter an epithermal neutron beam and deliver selective ¹⁰B(n,α)⁷Li BNCT therapy with >3.5× therapeutic ratio.", "启用超热中子过滤器配合 ¹⁰B 含硼药物，实现 >3.5 倍治疗比的细胞尺度 BNCT 精准杀伤。");
        pair("exp_62_bnct_boron_neutron_capture.steps", "Switch the Radiotherapy Console to BNCT mode with Borax (¹⁰B drug) loaded, observe fast-neutron healthy overdose when unfiltered, then enable the Epithermal Beam Filter to qualify cellular-scale ¹⁰B(n,α)⁷Li therapy!", "将放疗控制台切至 BNCT 模式并装入硼砂（¹⁰B 药物），对比未过滤快中子的正常组织过量，再开启超热中子过滤器达成细胞级精准杀伤！");
        pair("exp_62_bnct_boron_neutron_capture.result", "62/62 Experiments & 44/44 Core Nuclides complete — realistic accelerators, dual-route isotopes, hot cells & nuclear medicine are live!", "62/62 引导实验与 44/44 核心核素全线达成——写实大型加速器、双路线同位素、热室质控与核医学全面贯通！");
        pair("article.bnct_therapy.title", "BNCT therapy", "硼中子俘获治疗 (BNCT)");
        pair("article.bnct_therapy.body", "Boron Neutron Capture Therapy (BNCT) combines tumor-seeking ¹⁰B drugs (like BPA) with an accelerator-driven epithermal neutron beam. When thermalized inside tissue, ¹⁰B(n,α)⁷Li releases a 1.47 MeV α and 0.84 MeV ⁷Li recoil whose tracks are shorter than 9 µm — destroying boron-loaded cancer cells from within while sparing adjacent healthy cells!", "硼中子俘获治疗（BNCT）将选择性富集于肿瘤的 ¹⁰B 药物与加速器超热中子束结合：中子在病灶慢化后诱发 ¹⁰B(n,α)⁷Li 反应，释放的 α 粒子与 ⁷Li 反冲核射程不足 9 微米（恰好一颗细胞直径），实现“定向爆破癌细胞、不伤隔壁健康细胞”！");
        pair("article.bnct_therapy.note", "Without epithermal beam shaping, fast neutrons cause excessive healthy-tissue proton recoil dose!", "必须通过束流整形过滤掉高能快中子，否则快中子质子反冲会严重损伤入口处的健康组织！");

        // 8.0.0 Stage 10: Five Non-Fusion Megascience Facilities (Exp 63-69)
        pair("stage10", "S10", "十期");
        pair("exp_63_csns_spallation_tof.title", "CSNS Spallation TOF", "CSNS 散裂中子源与 TOF 衍射");
        pair("exp_63_csns_spallation_tof.goal", "Generate spallation neutrons on Tungsten with k_eff = 0 and resolve a crystal lattice via 20 K Liquid-H₂ TOF diffraction.", "用 1.6 GeV 质子轰击钨靶在 k_eff=0 下产生散裂中子，经 20 K 液氢慢化完成飞行时间（TOF）晶格衍射。");
        pair("exp_63_csns_spallation_tof.steps", "Visit /nucleolab megascience_park (Left Wing): load the Tungsten Target & Cryo moderator into the CSNS Station, pulse 1.6 GeV protons (~28 n/p), and compare 20 K cold neutron wavelength vs warm fast neutrons!", "前往 /nucleolab megascience_park 左翼：在散裂中子源装入水冷钨靶与低温冷源，启动 1.6 GeV 脉冲散裂（单质子 ~28 中子）并对比 20 K 液氢冷中子 TOF 衍射！");
        pair("exp_63_csns_spallation_tof.result", "Unlike research reactors, a spallation source has zero fissile core (k_eff = 0) — switch off the proton beam and neutrons cease instantly!", "与核反应堆不同，散裂中子源没有易裂变堆芯（k_eff 恒为 0）——一关质子束流，中子发射瞬间归零！");
        pair("article.csns_spallation.title", "CSNS Spallation Source", "散裂中子源 (CSNS/SNS/ESS)");
        pair("article.csns_spallation.body", "Facilities like Dongguan's CSNS (China Spallation Neutron Source), Oak Ridge's SNS, and Europe's ESS accelerate 1.6 GeV proton pulses onto a heavy tungsten target. Each proton knocks ~28 neutrons out of tungsten nuclei via intranuclear cascade with ZERO chain-reaction criticality (k_eff = 0). A 20 K liquid-hydrogen moderator slows neutrons to 3–4 Å wavelengths so Time-of-Flight (TOF) diffractometers probe lithium batteries, jet-engine turbine stress, and magnetic materials.", "东莞中国散裂中子源（CSNS）、美国 SNS 与欧洲 ESS 将 1.6 GeV 强流脉冲质子射向重金属钨靶，每颗质子经核内级联敲出约 28 颗中子且全程无链式裂变（k_eff=0）。20 K 液氢慢化器将中子冷却至 3–4 Å 波长，借飞行时间法（TOF）成为看穿航空发动机应力、锂电池与磁性材料的超级显微镜。");
        pair("article.csns_spallation.note", "Because neutrons are electrically neutral yet carry magnetic moments, they see light hydrogen atoms and magnetism that X-rays miss!", "中子不带电却有磁矩，能清晰穿透厚金属看到 X 射线“看不见”的轻元素氢原子与材料磁结构！");

        pair("exp_64_ssrf_undulator_bragg.title", "SSRF / HEPS & XFEL", "同步辐射光源与自由电子激光");
        pair("exp_64_ssrf_undulator_bragg.goal", "Lock a coherent Undulator or XFEL SASE X-ray beamline through an aligned Si(111) Bragg monochromator.", "用周期波荡器或 XFEL SASE 配合校准后的 Si(111) 双晶布拉格单色器解析单色硬 X 射线束线。");
        pair("exp_64_ssrf_undulator_bragg.steps", "In /nucleolab megascience_park (Left Wing), compare a broad-spectrum Wiggler (K=8.2) against a periodic Undulator (K=1.25) and 8 GeV XFEL SASE (10³³ brilliance!) through the aligned Si(111) crystal monochromator!", "在园区左翼同步辐射光源对比宽谱扭摆器（K=8.2）、相干波荡器（K=1.25）与 8 GeV XFEL 自由电子激光（10³³ 亮度），并旋转 Si(111) 单色器布拉格角解析晶格！");
        pair("exp_64_ssrf_undulator_bragg.result", "From Shanghai SSRF to Beijing's 4th-generation HEPS and XFELs, magnetic undulators turn relativistic electrons into atomic-scale X-ray spotlights!", "从上海光源 SSRF 到北京第四代高能同步辐射光源 HEPS 及 XFEL，周期波荡器把相对论电子束化为洞察蛋白质与芯片结构的超级 X 射线灯塔！");
        pair("article.ssrf_xfel.title", "Synchrotron & XFEL", "同步辐射光源与 XFEL");
        pair("article.ssrf_xfel.body", "When relativistic multi-GeV electrons wiggle through alternating Halbach magnet arrays (Undulators, K ~ 1.2), relativistic Doppler boosting compresses emitted photons into razor-sharp, coherent keV X-ray beams billions of times brighter than hospital X-ray tubes. Linear-accelerator XFELs amplify this further via Self-Amplified Spontaneous Emission (SASE) into femtosecond 10³³-brilliance molecular movies.", "当数 GeV 相对论电子束穿过交替排列的永磁波荡器（K≈1.2）时，相对论多普勒效应将辐射压缩为亮度超医用 X 光机百亿倍的相干硬 X 射线；直线加速器驱动的自由电子激光（XFEL）更经自放大自发辐射（SASE）产出飞秒级 10³³ 亮度超快分子电影。");
        pair("article.ssrf_xfel.note", "Rotating the Si(111) monochromator angle θ_B tunes exact monochromatic X-ray energy via Bragg's Law: E = 12.398 / (2d·sin θ)!", "调节 Si(111) 双晶布拉格角 θ_B，即可按布拉格定律精准选出所需能量的单色 X 射线！");

        pair("exp_65_onion_collider_layers.title", "6-Layer Onion Hall", "1:1 六层洋葱对撞机探测器");
        pair("exp_65_onion_collider_layers.goal", "Assemble all 6 concentric onion detector layers (Vertex, GEM, ECAL, HCAL, 4 T Solenoid, Muon) and reconstruct a full event.", "配齐硅顶点、GEM 径迹、晶体 ECAL、强子 HCAL、4 T 超导螺线管与外层 μ 室全部六层，完成全密封事例重建。");
        pair("exp_65_onion_collider_layers.steps", "At the Center Onion Collider Hall, try toggling HCAL or Muon off to see Top-quark or Z⁰→μμ channels go blind, then install all 6 layers (SDD Vertex + Triple-GEM + Crystal Probe + 4 T Solenoid + HCAL + Muon) to achieve 1.2% invariant mass resolution!", "在中区 1:1 六层洋葱对撞大厅先尝试关闭 HCAL 或 μ 室见证顶夸克与 Z⁰ 双 μ 失明，再配齐 SDD 顶点、三层 GEM、闪烁晶体、4 T 螺线管与 HCAL/μ 室达成 1.2% 全密封重建！");
        pair("exp_65_onion_collider_layers.result", "Every detector technology you built from 4.0 to 5.1 now slots together as one real ATLAS / CMS / BESIII collider onion!", "你在 4.0 至 5.1 亲手制造的每一类探测器，如今像真正的大型对撞机（ATLAS / CMS / BESIII）一样层层嵌套合为一体！");
        pair("article.onion_collider.title", "6-Layer Onion Collider", "六层洋葱对撞机探测器架构");
        pair("article.onion_collider.body", "General-purpose collider experiments (LHC ATLAS/CMS, Beijing BEPC-II BESIII, future CEPC) wrap the beam collision point in six concentric onion layers: (1) Micron-precision Silicon Vertex detectors tag short-lived b-quarks; (2) Gas/Si Trackers bend tracks inside (5) a 4 T superconducting solenoid to measure momentum; (3) High-Z Crystal ECAL stops electrons & Higgs photons; (4) Dense steel/scintillator HCAL absorbs hadron jets; and (6) Outer Muon Chambers track penetrating muons alone.", "大型通用对撞机谱仪（LHC ATLAS/CMS、北京正负电子对撞机 BESIII）把对撞点包裹在六层同心“洋葱”内：① 硅像素顶点层分辨短寿命 b 夸克次级顶点；② 径迹室在 ⑤ 4 T 超导螺线管磁场中测动量；③ 晶体电磁量能器（ECAL）截停电子与希格斯双光子；④ 强子量能器（HCAL）吸收强子喷注；⑥ 最外层穿透铁轭的唯有 μ 子！");
        pair("article.onion_collider.note", "Missing the 4 T solenoid destroys momentum measurement; missing ECAL blinds Higgs H→γγ; missing HCAL breaks Top-quark jet reconstruction!", "缺 4 T 磁场测不出动量，缺晶体 ECAL 看不见希格斯双光子，缺 HCAL 算不准强子喷注与缺失横能！");

        pair("exp_66_juno_reactor_neutrinos.title", "JUNO 53 km Neutrinos", "江门 JUNO 反应堆中微子振荡");
        pair("exp_66_juno_reactor_neutrinos.goal", "Shield cosmic muons under ≥700 m rock and measure 3-flavor reactor anti-neutrino oscillation at 53 km using Gd-157 IBD.", "在 700 米以上岩层屏蔽宇宙线 μ 子，用掺 Gd-157 液闪球在 53 km 基线测出反应堆反中微子振荡信号。");
        pair("exp_66_juno_reactor_neutrinos.steps", "At the Deep Underground Lab (Right Wing) in JUNO mode, compare surface 0 m cosmic-muon flooding against 2400 m rock shielding, load LSC + Gd-157 at 53 km baseline, and capture the Inverse Beta Decay oscillation dip!", "在右翼深地实验室 JUNO 模式下先对比地表 0 米的宇宙线淹没与深地岩层屏蔽，在 53 km 基线装入液闪与 Gd-157 捕获反 β 衰变（IBD）振荡信号！");
        pair("exp_66_juno_reactor_neutrinos.result", "A 35-meter acrylic sphere holding 20,000 tonnes of ultra-pure liquid scintillator watches ~60 ghostlike reactor anti-neutrinos per day!", "直径 35 米、装满两万吨超纯液闪的巨型有机玻璃球，每天从万亿穿过地球的核电站中微子中精选出约 60 例反 β 衰变黄金事例！");
        pair("article.juno_neutrino.title", "JUNO Neutrino Sphere", "江门 JUNO 与中微子振荡");
        pair("article.juno_neutrino.body", "Jiangmen Underground Neutrino Observatory (JUNO) sits 700 m beneath granite hills exactly 53 km equidistant from the Yangjiang and Taishan nuclear power plants. Reactor anti-neutrinos interact via Inverse Beta Decay (ν̄_e + p → e⁺ + n): a prompt positron flash followed microseconds later by neutron capture (enhanced to ~8 MeV γ with Gd-157) tags true neutrinos and resolves the neutrino mass ordering!", "广东江门中微子实验（JUNO）深埋花岗岩 700 米地下，精准选址在距阳江与台山核电站均为 53 公里的振荡极小点。核电站反中微子在 2 万吨液闪中触发反 β 衰变（ν̄_e + p → e⁺ + n），通过“快正电子 + 延迟中子俘获（掺 Gd-157 释放 8 MeV γ）”双符合精准锁定中微子质量顺序！");
        pair("article.juno_neutrino.note", "Running JUNO automatically unlocks core nuclide Gd-157 (#47) in your Nuclide Chart!", "完成江门 JUNO 中微子振荡测量将自动点亮《核素图》核心核素 Gd-157！");

        pair("exp_67_pandax_xenon_dark_matter.title", "CJPL PandaX Xe-136", "锦屏 PandaX 液氙暗物质探测");
        pair("exp_67_pandax_xenon_dark_matter.goal", "Operate a 2400 m deep dual-phase Liquid Xe-136 TPC and separate low-S2/S1 WIMP Nuclear Recoils from ER background.", "在 2400 米锦屏深地运行双相液氙-136 时间投影室，凭低 log10(S2/S1) 分离暗物质核反冲与 γ/β 本底。");
        pair("exp_67_pandax_xenon_dark_matter.steps", "Switch the Deep Underground Lab to PandaX Xe-136 mode at 2400 m Jinping depth, load the Liquid Xe-136 bottle, compare high-S2/S1 γ/β Electronic Recoil background against low-S2/S1 WIMP Nuclear Recoil!", "将深地实验室切换至锦屏 2400 米 PandaX 液氙模式并装入液氙-136 瓶，对比高 S2/S1 电子反冲本底与低 S2/S1 暗物质核反冲信号带！");
        pair("exp_67_pandax_xenon_dark_matter.result", "2400 meters of Jinping marble rock slashes cosmic muons by >10⁶×, and dual-phase S1+S2 electroluminescence rejects >99.5% of remaining γ/β background!", "锦屏山 2400 米厚大理岩将宇宙线 μ 子压低超百万倍，气液双相 S1+S2 电致发光则把残余 γ/β 本底再剔除 99.5% 以上！");
        pair("article.pandax_dark_matter.title", "CJPL & PandaX TPC", "锦屏极深实验室与液氙 TPC");
        pair("article.pandax_dark_matter.body", "China Jinping Underground Laboratory (CJPL, 2400 m rock overburden) is the world's deepest dark-matter sanctuary. Inside PandaX-4T, a WIMP colliding with a Xe-136 nucleus produces a prompt scintillation flash (S1) in liquid xenon and drifted electrons extracted into gas xenon for proportional electroluminescence (S2). Because nuclear recoils recombine far more strongly than electron recoils, their low log10(S2/S1) ratio cleanly separates dark matter candidates!", "四川中国锦屏地下实验室（CJPL）拥有 2400 米世界最深岩石覆盖。PandaX-4T 双相液氙时间投影室中，暗物质撞击氙核产生液相瞬发荧光 S1，电离电子漂移进气相产生电致发光 S2；核反冲电离复合强，因此 log10(S2/S1) 显著低于 γ/β 电子反冲，从而实现极高本底剔除！");
        pair("article.pandax_dark_matter.note", "Running PandaX unlocks ultra-pure noble isotope Xe-136 (#45) in your Nuclide Chart!", "运行锦屏 PandaX 液氙实验将自动点亮《核素图》核心核素 Xe-136！");

        pair("exp_68_lhaaso_pev_cosmic_array.title", "LHAASO PeV Array", "拉索 LHAASO 拍电子伏宇宙线");
        pair("exp_68_lhaaso_pev_cosmic_array.goal", "Reject >99.95% cosmic-ray protons via Water Cherenkov muon veto and pinpoint a Galactic PeVatron gamma-ray source.", "启用拉索 LHAASO 地下缪子水切伦科夫否决剔除 99.95% 质子本底，锁定银河系拍电子伏 γ 源。");
        pair("exp_68_lhaaso_pev_cosmic_array.steps", "At the LHAASO / HIAF Observatory (Right Wing) with ≥8 Scintillator Tiles loaded, compare a muon-rich Hadronic Proton shower against a muon-poor PeV Gamma shower with Water Cherenkov Muon Veto ON!", "在右翼观测站装入 ≥8 块拉索塑料闪烁体模块，开启水切伦科夫 μ 子否决，对比富 μ 质子簇射与贫 μ 拍电子伏 γ 源事例！");
        pair("exp_68_lhaaso_pev_cosmic_array.result", "High on Sichuan's 4410 m Haizi Mountain, LHAASO opened ultra-high-energy (>1 PeV) gamma-ray astronomy by vetoing hadronic muons!", "坐落于四川稻城海拔 4410 米海子山的拉索（LHAASO），凭借“地表闪烁体 + 地下缪子水池”组合叩开了拍电子伏超高能伽马天文学大门！");
        pair("article.lhaaso_eas.title", "LHAASO PeV Observatory", "高海拔宇宙线观测站 LHAASO");
        pair("article.lhaaso_eas.body", "When a PeV (10¹⁵ eV) cosmic photon or proton hits Earth's upper atmosphere, it triggers an Extensive Air Shower (EAS) of billions of particles. At 4410 m altitude, LHAASO combines 5,216 plastic scintillator tiles with buried Water Cherenkov Muon Detectors: hadronic proton showers teem with penetrating muons (~8%), whereas pure electromagnetic gamma showers are nearly muon-free (~0.2%), enabling >4,000× background rejection!", "当拍电子伏（10¹⁵ eV）宇宙线撞击高层大气时会触发包含数十亿粒子的广延大气簇射（EAS）。海拔 4410 米的拉索（LHAASO）用 5,216 台地表塑料闪烁体配合地下缪子水切伦科夫阵列：质子簇射产生大量强穿透 μ 子，而纯电磁 γ 簇射极度贫 μ，借此实现四千倍以上质子本底剔除！");
        pair("article.lhaaso_eas.note", "Unlike charged protons scrambled by Galactic magnetic fields, neutral PeV gamma rays point straight back to their cosmic accelerators!", "带电宇宙线质子会被星际磁场偏转打乱方向，唯有不带电的超高能 γ 光子直指银河系天然粒子加速器（PeVatron）！");

        pair("exp_69_hiaf_rib_and_superheavy.title", "HIAF RIB & Superheavy", "HIAF 奇异核 ¹³²Sn 与超重合成");
        pair("exp_69_hiaf_rib_and_superheavy.goal", "Tune magnetic rigidity Bρ to isolate doubly magic ¹³²Sn and synthesize superheavy Fl-289 (Z=114) or Og-294 (Z=118) with ⁴⁸Ca.", "精密调谐磁刚度 Bρ 分离双幻数奇异核 ¹³²Sn，并用双幻 ⁴⁸Ca 束流合成 114 号鈇或 118 号鿫超重元素。");
        pair("exp_69_hiaf_rib_and_superheavy.steps", "Switch to RIB mode and observe Sn-132 near 5.0 T·m. Producing a sample consumes one Ca-48 capsule in the game. Load another capsule for the Fl-289 or Og-294 simulation near 0.95 T·m.", "切换到放射性核束模式，在约 5.0 T·m 观察锡-132。游戏中领取样品需消耗一枚钙-48 胶囊。另装一枚胶囊可在约 0.95 T·m 模拟鈇-289 或鿫-294。");
        pair("exp_69_hiaf_rib_and_superheavy.result", "69/69 Experiments & 47/47 Core Nuclides complete — all Five Non-Fusion Megascience Facilities are now live in NucleoLab 8.0.0!", "69/69 引导实验与 47/47 核心核素全部达成——五大非聚变大科学装置现已在《核理视界 8.0.0》全线开放！");
        pair("article.hiaf_rib.title", "HIAF RIB & Superheavy", "强流重离子 HIAF 与超重稳定岛");
        pair("article.hiaf_rib.body", "Next-generation heavy-ion complexes like China's HIAF (Huizhou) and USA's FRIB smash intense heavy beams into thin targets to produce exotic radioactive ion beams far from stability. Fragment separators filter exact isotopes by magnetic rigidity Bρ = 3.107·(A/Z)·βγ — isolating doubly magic ¹³²Sn (Z=50, N=82) and fusing doubly magic ⁴⁸Ca with actinide targets to reach the Z=114–118 superheavy Island of Stability!", "惠州强流重离子加速器装置（HIAF）与美国 FRIB 通过强流重离子碎裂产生远离 β 稳定线的奇异放射性核束，借磁刚度谱仪 Bρ = 3.107·(A/Z)·βγ 精准筛选双幻数 ¹³²Sn（Z=50,N=82），并以双幻数 ⁴⁸Ca 束流熔合锕系靶核向 Z=114–118 超重元素“稳定岛”挺进！");
        pair("article.hiaf_rib.note", "Why ⁴⁸Ca? With 20 protons and 28 neutrons, it is extraordinarily neutron-rich and tightly bound — lowering fusion barriers for superheavy synthesis!", "为什么合成超重元素都钟爱 ⁴⁸Ca？因为它是罕见的双幻数富中子稳定核（Z=20,N=28），既能多带中子又能显著降低冷/热熔合势垒！");

        // 9.0.0 Stage 11 Ultimate Edition: Closed Fuel Cycle, Containment, Materials PIE, Forensics & Interdisciplinary Nuclear Science (Exp 70-76)
        pair("stage11", "S11", "终期");
        pair("exp_70_closed_fuel_purex_repository.title", "Closed Fuel & PUREX", "UF₆ 级联、PUREX 与万年处置库");
        pair("exp_70_closed_fuel_purex_repository.goal", "Balance UF₆ centrifuge SWU, recover recycled MOX via PUREX TBP extraction, and qualify a 500 m deep granite repository.", "完成 UF₆ 离心级联 SWU 物料平衡、PUREX 30% TBP 后处理回收 MOX，并验算 500 米深地花岗岩库十万年剂量安全。");
        pair("exp_70_closed_fuel_purex_repository.steps", "Visit /nucleolab nuclear_city (Left Wing): enrich UF₆ at 4.5% LEU, reprocess cooled spent fuel with 30% TBP into recycled MOX pellets, and qualify the 500 m multi-barrier Copper + Bentonite + Borosilicate repository (<0.01 mSv/a)!", "前往 /nucleolab nuclear_city 左翼：先做 4.5% UF₆ 离心级联算 SWU，再用 30% TBP 将冷却乏燃料后处理回收为 MOX 芯块，最后验算 500 米花岗岩+铜罐+膨润土十万年处置安全！");
        pair("exp_70_closed_fuel_purex_repository.result", "Closing the nuclear fuel cycle recovers >99.5% reusable U & Pu while shrinking high-level waste volume by >95%!", "闭合核燃料循环回收超 99.5% 可再利用铀钚资源，同时将需深地处置的高放废物体积压缩 95% 以上！");
        pair("article.closed_fuel_purex.title", "Closed Fuel & PUREX", "闭合核燃料循环与万年地质处置");
        pair("article.closed_fuel_purex.body", "A full closed nuclear fuel cycle spans three engineering pillars: (1) Gas Centrifuge Cascades enrich UF₆ from 0.711% natural U-235 to 4.5% LEU while conserving F·x_f = P·x_p + W·x_w and quantifying Separative Work Units (SWU); (2) PUREX solvent extraction dissolves spent fuel in 3.5 M HNO₃ and uses 30% TBP pulse columns to recover >99.5% U/Pu into MOX fuel; and (3) Deep Geological Repositories isolate vitrified fission products behind copper canisters, swelling bentonite clay, and 500 m granite rock.", "完整的闭合核燃料循环横跨三大工程柱石：① 气体离心级联按严格质量守恒与分离功（SWU）将天然铀浓缩至 4.5% 商用燃料；② PUREX 流程以 3.5 M 硝酸溶解乏燃料并用 30% TBP 脉冲塔回收 >99.5% U/Pu 制成 MOX 再生燃料；③ 最终高放玻璃固化体封入耐蚀铜罐、膨润土与 500 米深地花岗岩库，确保十万年剂量远低于 0.01 mSv/a。");
        pair("article.closed_fuel_purex.note", "Reprocessing + Fast Breeders unlock ~60× more energy from the same mined uranium ore!", "将后处理闭环与快中子增殖堆结合，可将天然铀资源的能量利用率提高约 60 倍！");

        pair("exp_71_containment_par_and_core_fq.title", "Containment & Core F_q", "纵深防御安全壳与堆芯换料优化");
        pair("exp_71_containment_par_and_core_fq.goal", "Pass a Station Blackout passive containment drill (PAR + PRHR + Core Catcher + KI) and flatten 3×3 Core Loading F_q < 1.35.", "在全厂断电下借 PAR 非能动消氢、PRHR、堆芯捕集器与 KI 碘片通过纵深防御演练，并用低泄漏 + Gd-157 将堆芯 F_q 压低至 1.35 以下。");
        pair("exp_71_containment_par_and_core_fq.steps", "In /nucleolab nuclear_city (Left Wing), disable PAR to witness >10% H₂ explosion hazard, then pass SBO with PAR + PRHR + Core Catcher + KI; switch to Core Loading mode and replace hot-center F_q=1.74 with Low-Leakage + Gd-157 (F_q=1.24, unlocking Sm-149)!", "在左翼安全壳控制台先关闭 PAR 见证断电氢气超 10% 爆燃告警，再配齐 PAR + PRHR + 捕集器 + KI 碘片通过演练；切换堆芯换料优化模式，将热点 F_q=1.74 展平至 1.24（同时解锁 Sm-149）！");
        pair("exp_71_containment_par_and_core_fq.result", "Modern Gen-III+ plants (Hualong One / AP1000) rely on gravity, natural convection, and platinum catalytic recombiners requiring ZERO AC electricity!", "现代三代核电（华龙一号、AP1000 等）用重力、自然对流与铂钯催化消氢器实现零外电非能动安全！");
        pair("article.containment_safety.title", "Defense-in-Depth & F_q", "纵深防御安全壳与堆芯物理优化");
        pair("article.containment_safety.body", "Nuclear safety rests on five concentric barriers and passive systems: during a Station Blackout, Passive Residual Heat Removal (PRHR) removes decay heat by natural convection, Passive Autocatalytic Recombiners (PAR) catalytically recombine Zr-H₂O hydrogen well below the 4% flammability limit without electricity, Core Catchers stabilize molten debris, and timely KI tablets saturate the thyroid with stable iodine. In normal operation, low-leakage fuel loading with Gd₂O₃ burnable poison flattens power peaking F_q.", "核安全核心是五层纵深防御与非能动设计：即使全厂断电，PRHR 靠自然循环排走余热，非能动氢复合器（PAR）无须电力即可把氢气浓度控制在 4% 燃爆线以下，堆芯捕集器兜底熔融物，及时服用碘化钾（KI）可饱和甲状腺阻断 95% 以上 I-131；正常运行时则靠低泄漏换料与 Gd₂O₃ 展平堆芯功率峰因子 F_q。");
        pair("article.containment_safety.note", "Running Core Loading optimization automatically unlocks permanent fission-product neutron poison Sm-149 (#49)!", "完成 3×3 堆芯换料功率展平会自动解锁永久裂变毒物核心核素 Sm-149！");

        pair("exp_72_nuclear_materials_dpa_pie.title", "Materials dpa & PIE", "核材料中子辐照损伤 (dpa) 热室");
        pair("exp_72_nuclear_materials_dpa_pie.goal", "Compare Carbon Steel & 316SS failure at 95 dpa against nano-oxide ODS Steel or SiC/SiC survival in the PIE Hot Cell.", "在 PIE 热室对比碳钢与 316 不锈钢在 95 dpa 下的脆变/肿胀失效，并验证 ODS 钢或 SiC/SiC 复合材料扛住强辐照。");
        pair("exp_72_nuclear_materials_dpa_pie.steps", "In /nucleolab nuclear_city (Center Wing), load an Irradiated Alloy Coupon into the PIE Hot Cell: inspect Carbon Steel DBTT brittle fracture and 316SS >10% void swelling at 95 dpa, then qualify ODS Nano-Oxide Steel or SiC/SiC Composite!", "在中区 PIE 材料检验热室装入辐照试样，先查看碳钢在 95 dpa 的韧脆转变脆断与 316 钢空洞肿胀，再切换 ODS 纳米氧化物钢或 SiC/SiC 复合材料通过高 dpa 考核！");
        pair("exp_72_nuclear_materials_dpa_pie.result", "100 dpa means every single atom in the reactor wall has been knocked out of its crystal lattice 100 times by fast neutrons!", "100 dpa 意味着反应堆结构壁中的每一颗金属原子平均已被快中子从晶格位置敲飞并重组了整整 100 遍！");
        pair("article.materials_dpa_pie.title", "Irradiation dpa & PIE", "核材料辐照损伤 dpa 与热室 PIE");
        pair("article.materials_dpa_pie.body", "Fast fission and 14.1 MeV fusion neutrons bombard structural walls, measuring damage in displacements per atom (dpa). Conventional carbon steel suffers severe ductile-to-brittle transition temperature (DBTT) shift after only a few dpa; 316L stainless steel undergoes >10% void swelling past ~60 dpa; and Zircaloy-4 oxidizes exothermically with steam above 1150 K. Next-generation Oxide-Dispersion-Strengthened (ODS) steels and SiC/SiC composites trap vacancies and helium bubbles to endure >100 dpa!", "快堆与 14.1 MeV 聚变中子会剧烈轰击结构晶格，用每原子平均离位次数（dpa）度量：普通碳钢仅数 dpa 便发生韧脆转变（DBTT）脆化；316 不锈钢过 60 dpa 后剧烈空洞肿胀；锆合金超 1150 K 与水蒸气放热产氢；而先进纳米弥散强化 ODS 钢与 SiC/SiC 复合材料通过纳米相界吸收空位与氦泡，可承受 >100 dpa 极限辐照！");
        pair("article.materials_dpa_pie.note", "Post-Irradiation Examination (PIE) hot cells use remote electron microscopes and tensile testers to qualify new Gen-IV and fusion alloys.", "辐照后检验（PIE）热室借助遥控电镜与拉伸试验机，为第四代反应堆与未来聚变堆甄选真正耐辐照的第一壁材料。");

        pair("exp_73_iaea_nuclear_forensics.title", "IAEA Nuclear Forensics", "IAEA 核取证与核保障溯源");
        pair("exp_73_iaea_nuclear_forensics.goal", "Solve a seized nuclear material case via HPGe enrichment, Th-230/U-234 purification age, and Pu-240 neutron multiplicity.", "综合 HPGe 丰度、Th-230/U-234 放射年代与 Pu-240 被动中子多重性计数，成功侦破 IAEA 核保障查获案件。");
        pair("exp_73_iaea_nuclear_forensics.steps", "At the Center IAEA Forensics Bench, load a Sealed Forensic Sample, inspect U-235%, Pu-240%, Th-230/U-234 age, and spontaneous-fission neutron multiplicity cps, and submit the matching origin verdict (unlocking Pu-240)!", "在中区 IAEA 核取证台装入查获样品，综合判读 U-235 丰度、Pu-240 比例、Th-230/U-234 纯化年龄与被动中子多重性计数率，提交准确溯源结论（解锁核心核素 Pu-240）！");
        pair("exp_73_iaea_nuclear_forensics.result", "Nuclear forensics turns decay chains and neutron multiplicity into unforgeable atomic fingerprints guarding nuclear non-proliferation!", "核取证把衰变时钟与中子多重性化为无法伪造的“原子指纹”，守护国际核不扩散与和平利用核能防线！");
        pair("article.nuclear_forensics.title", "IAEA Safeguards", "核取证与 IAEA 国际核保障");
        pair("article.nuclear_forensics.body", "International Atomic Energy Agency (IAEA) inspectors verify peaceful nuclear inventories using three complementary signatures: (1) High-resolution HPGe measures exact U-235/U-238 or Pu-240/Pu-239 ratios; (2) Radiochronometry measures daughter ingrowth (such as Th-230 growing from U-234) to pinpoint the exact calendar year the material was last chemically purified; and (3) Passive Neutron Multiplicity Counting detects coincident spontaneous-fission neutrons from Pu-240!", "国际原子能机构（IAEA）核保障专家凭三大原子指纹查验核材料：① 高纯锗精测 U-235/U-238 与 Pu-240/Pu-239 丰度；② 放射年代学借子体积累（如 U-234 衰变生长的 Th-230）反推材料最后一次化学纯化的精确年份；③ 被动中子多重性计数凭 Pu-240 自发裂变符合中子快速鉴别民用反应堆级与高纯度钚！");
        pair("article.nuclear_forensics.note", "Solving an IAEA case automatically unlocks Reactor-Grade Safeguards benchmark isotope Pu-240 (#48)!", "成功侦破 IAEA 核保障案件将自动解锁《核素图》核心核素 Pu-240！");

        pair("exp_74_radiometric_dating_clocks.title", "Radiometric Clocks", "同位素测年：¹⁴C / K-Ar / U-Pb");
        pair("exp_74_radiometric_dating_clocks.goal", "Measure absolute geological & archaeological ages across C-14 AMS, K-40/Ar-40 basalt, and 4.46 Ga U-238/Pb-206 zircon.", "运用 ¹⁴C 考古、⁴⁰K-⁴⁰Ar 火山岩与 ²³⁸U-²⁰⁶Pb 44.6 亿年古锆石三大放射性时钟测定绝对年代。");
        pair("exp_74_radiometric_dating_clocks.steps", "In /nucleolab nuclear_city (Right Wing), load an Ancient Specimen into the Dating & Astrophysics Lab and run the U-238/Pb-206 Zircon clock (plus compare C-14 3,800 a wood & K-40/Ar-40 145 Ma volcanic rock)!", "前往右翼同位素测年与天体物理实验室，装入古标本分别测试 ¹⁴C 考古木器（~3,800 年）、K-Ar 火山玄武岩（~1.45 亿年）与 U-Pb 古锆石（~44.6 亿年）！");
        pair("exp_74_radiometric_dating_clocks.result", "Nuclear half-lives are completely unaffected by heat, pressure, or chemistry — serving as Earth's most accurate natural chronometers!", "核衰变半衰期完全不受温度、压强与化学反应干扰，是人类丈量考古历史与地球 45 亿年沧桑的最精准天然时钟！");
        pair("article.radiometric_dating.title", "Radiometric Dating", "放射性同位素绝对测年法");
        pair("article.radiometric_dating.body", "Because radioactive decay follows an unalterable exponential law t = ln(1 + D/P)/λ, pairing different half-lives spans all of natural history: ¹⁴C Accelerator Mass Spectrometry (t½ = 5,700 a) dates human artifacts up to 50,000 years; ⁴⁰K–⁴⁰Ar (1.248 Ga) dates volcanic lava and hominin fossils; and ²³⁸U–²⁰⁶Pb (4.468 Ga) inside resilient zircon crystals dates the oldest crust on Earth and solar-system meteorites!", "核衰变严格遵循指数律 t = ln(1+D/P)/λ，选用不同半衰期的核素即可打通从人类文明到地球诞生的时间尺度：¹⁴C 加速器质谱（5,700 年）测定 5 万年内考古遗存；⁴⁰K–⁴⁰Ar（12.48 亿年）测定火山岩与古人类地层；坚固锆石中的 ²³⁸U–²⁰⁶Pb（44.68 亿年）更直接定年地球最古老地壳与陨石！");
        pair("article.radiometric_dating.note", "Why can't ¹⁴C date dinosaur fossils? After 65 million years (>11,000 half-lives), zero original ¹⁴C atoms remain — requiring K-Ar or U-Pb on surrounding volcanic ash!", "为什么碳-14 不能测恐龙化石？6500 万年相当于一万多个碳-14 半衰期，原始 ¹⁴C 早已荡然无存，必须用火山灰里的 K-Ar 或 U-Pb 测年！");

        pair("exp_75_nuclear_astrophysics_ni56.title", "Supernova ⁵⁶Ni Origin", "核天体物理与宇宙元素起源");
        pair("exp_75_nuclear_astrophysics_ni56.goal", "Verify stellar nucleosynthesis pathways from Solar pp-chain & 3α carbon to Type Ia Supernova ⁵⁶Ni and r-process mergers.", "验证从太阳 pp 链、红巨星三 α 造碳，到超新星 ⁵⁶Ni 铁峰与中子星并合 r-过程重元素起源的完整核天体图谱。");
        pair("exp_75_nuclear_astrophysics_ni56.steps", "Switch the Dating & Astrophysics Lab to Stellar Astrophysics mode, cycle through pp-chain, 3α, r-process, and verify Type Ia Supernova ⁵⁶Ni → ⁵⁶Co → ⁵⁶Fe (automatically unlocking our 50th core nuclide Ni-56)!", "将实验室切至核天体物理模式，依次浏览太阳 pp 链、三 α、r-过程，并验证 Ia 型超新星 ⁵⁶Ni→⁵⁶Co→⁵⁶Fe 光变衰变链（解锁第 50 号核心核素 Ni-56！）");
        pair("exp_75_nuclear_astrophysics_ni56.result", "Every carbon atom in DNA, iron atom in blood, and gold/uranium atom in Earth's crust was forged by nuclear reactions inside stars!", "DNA 里的碳、血液里的铁、地壳里的金与铀——我们身体与星球上的每一种重元素，都诞生于恒星与超新星的核反应炉！");
        pair("article.nuclear_astrophysics.title", "Nuclear Astrophysics", "核天体物理：星辰铸元素");
        pair("article.nuclear_astrophysics.body", "The Big Bang made only hydrogen, helium, and traces of lithium. Every heavier element was synthesized by nuclear physics in cosmos: main-sequence stars fuse H → He via pp-chain & CNO; red giants bridge the mass-5/8 gap via triple-alpha (3×⁴He → ¹²C); Type Ia supernovae forge doubly magic ⁵⁶Ni whose decay to ⁵⁶Co and ⁵⁶Fe illuminates galaxies; slow AGB s-process builds Ba/Pb; and rapid neutron-star merger r-process creates gold, platinum, thorium, and uranium!", "宇宙大爆炸只造出了氢、氦与微量锂，其余元素全部源自核天体物理反应：主序星借 pp 链与 CNO 聚变产氦；红巨星借三 α 共振跨越 A=5/8 禁区造碳氧；超新星硅燃烧造出双幻 ⁵⁶Ni 衰变为铁；AGB 恒星慢中子 s-过程造锶钡铅；中子星并合极快中子俘获 r-过程则铸就了金、铂、钍与铀！");
        pair("article.nuclear_astrophysics.note", "Verifying Supernova Ni-56 completes your 50/50 Core Nuclide Chart!", "验证超新星 ⁵⁶Ni 起源将圆满点亮《核素图》全部 50 种核心核素！");

        pair("exp_76_aerospace_see_and_dual_ndt.title", "Aerospace SEE & NDT", "航天抗辐照与中子/X 射线无损检测");
        pair("exp_76_aerospace_see_and_dual_ndt.goal", "Survive 45 MeV·cm²/mg heavy ions with a TMR Rad-Hard chip and image water inside thick steel via Thermal Neutron NDT.", "用三模冗余 TMR 航天芯片扛住 45 MeV·cm²/mg 重离子单粒子闩锁，并用热中子照相穿透厚钢清晰成像内部水道。");
        pair("exp_76_aerospace_see_and_dual_ndt.steps", "At the Aerospace SEE & NDT Bench (Right Wing), remove the TMR Chip to watch commercial CMOS burn out from SEL latchup, reinstall the TMR Chip to survive; then switch to NDT mode, observe X-rays blind to water inside thick steel, and switch to Thermal Neutrons to resolve it!", "在右翼航天 SEE 与工业无损检测台：先取出 TMR 芯片见证普通商用芯片在宇宙重离子下 SEL 闩锁烧毁，装回 TMR 芯片稳健存活；再切换双束 NDT 模式，对比 X 射线被厚钢遮挡看不见水 vs 热中子穿透厚钢清晰成像水道！");
        pair("exp_76_aerospace_see_and_dual_ndt.result", "ALL 76/76 GUIDED EXPERIMENTS & 50/50 CORE NUCLIDES COMPLETE! Welcome to the pinnacle of NucleoLab 9.0.0 Ultimate Edition!", "全部 11 期 76 项核物理与核工程引导实验、50 种核心核素圆满达成！祝贺你走完《核理视界 9.0.0 终极版》全谱系核科学之旅！");
        pair("article.aerospace_ndt.title", "Aerospace SEE & NDT", "航天抗辐照 SEE 与双束工业无损检测");
        pair("article.aerospace_ndt.body", "Nuclear physics protects satellites and factories alike: in space, high-LET galactic cosmic ions trigger Single-Event Upsets (SEU bit-flips) and destructive Latchup (SEL) in ordinary CMOS — solved by Triple Modular Redundancy (TMR) voting and rad-hard silicon-on-insulator chips. In industry, X/γ rays scatter off dense electron clouds (ideal for steel weld cracks) while Thermal Neutrons interact with nuclei (passing right through thick steel to image internal hydrogenous water channels and O-ring seals)!", "核物理同样守护着深空探测与高端制造：太空中高 LET 宇宙重离子会令普通芯片发生单粒子翻转（SEU）与烧毁闩锁（SEL），航天电子须采用三模冗余（TMR）表决与抗辐照加固工艺；工业无损检测中，X/γ 射线靠电子云吸收擅长查厚钢焊缝裂纹，热中子则直接与原子核作用，轻松穿透厚钢清晰拍出内部水道与橡胶密封圈！");
        pair("article.aerospace_ndt.note", "From a wooden plank stopping alpha rays in Exp 01 to 50 nuclides, 13 fission plants, 10 fusion labs, 22 detectors, national metrology, accelerators, megascience & closed fuel cycles — thank you for exploring NucleoLab!", "从实验 01 一块木板挡住 α 粒子起步，到 50 种核素、13 座裂变电站、10 大聚变装置、22 类探测器、国家计量、大型加速器、大科学园区与闭合核能——感谢你探索《核理视界》！");

        // 10.0.0 Stage 12: Space Nuclear Propulsion, ADS Subcritical Transmutation, 1:1 Monuments & Academician Quiz (Exp 77-80)
        pair("stage12", "S12", "十二期");
        pair("exp_77_nerva_nuclear_rocket.title", "NERVA Mars Rocket", "NERVA 核热推进火星火箭");
        pair("exp_77_nerva_nuclear_rocket.goal", "Fire a 1:1 NERVA Nuclear Thermal Rocket with 2700 K Liquid H₂ exceeding 850 s Isp and contrast with CH₄/H₂O.", "在 1:1 试车台点火 2700 K 液氢核热推进火箭达成超 850 秒比冲，并对比甲烷/水蒸气的分子质量影响。");
        pair("exp_77_nerva_nuclear_rocket.steps", "Visit /nucleolab frontier_spaceport (Left Wing): test Methane (CH₄, low Isp ~320 s) first, then switch to Liquid Hydrogen (M=2) at 2700 K with Carbide Fuel & Graphite Bell Nozzle to hit ~910 s Isp (Mars in ~115 days!)", "前往 /nucleolab frontier_spaceport 左翼 1:1 试车台：先测试甲烷（低比冲）再切换 2700 K 液氢（M=2）配合碳化燃料与石墨喷管，见证 ~910 秒比冲把火星航程缩至 ~115 天！");
        pair("exp_77_nerva_nuclear_rocket.result", "Nuclear Thermal Propulsion doubles rocket specific impulse simply by heating ultra-light pure H₂ (M=2) instead of heavy combustion steam (M=18)!", "核热推进无需氧化剂燃烧，直接加热极轻纯氢（M=2）喷出，借 Isp ∝ √(T/M) 一举翻倍化学火箭比冲！");
        pair("article.nerva_rocket.title", "NERVA Nuclear Rocket", "核热推进火箭 (NERVA/DRACO)");
        pair("article.nerva_rocket.body", "Chemical rockets exhaust water vapor (M = 18 g/mol), capping LOX/LH₂ specific impulse near 450 s. A Nuclear Thermal Rocket (NERVA / NASA DRACO) pumps pure cryogenic Liquid Hydrogen (M = 2.016 g/mol) directly through a 2700 K uranium-zirconium carbide fission core and bell nozzle. Because Isp scales as √(T/M), exhaust velocity nearly doubles to ~910 s — slashing crewed Mars transit time and cosmic-ray exposure in half!", "化学火箭燃烧产物水蒸气分子量高达 18，比冲天花板约 450 秒；核热推进火箭（NERVA / DRACO）让低温液氢（M=2）直穿 2700 K 碳化铀锆裂变堆芯，依据热力学公式 Isp ∝ √(T/M) 将比冲推升至 ~910 秒，将载人赴火星航程与宇航员宇宙射线剂量直接砍半！");
        pair("article.nerva_rocket.note", "Keep core temperature below the ~2950 K carbide melting limit, and build the full 9×13×9 thrust stand for full 1:1 supersonic Mach-diamond exhaust!", "堆芯需控制在 ~2950 K 碳化燃料熔点以下；搭建完整 9×13×9 试车台将解锁全尺度马赫环尾焰！");

        pair("exp_78_kilopower_space_reactor.title", "Kilopower Lunar Base", "月球 Kilopower 微堆与 T⁴ 散热");
        pair("exp_78_kilopower_space_reactor.goal", "Deploy umbrella heat-pipe radiators on a Lunar Kilopower micro-reactor to sustain steady vacuum T⁴ cooling.", "在真空月球环境展开千瓦微堆伞形热管散热翼，依 T⁴ 热辐射定律维持月夜稳定发电。");
        pair("exp_78_kilopower_space_reactor.steps", "In /nucleolab frontier_spaceport (Center Wing), try starting Kilopower with folded radiators (instant vacuum overheat!), then deploy the 5-meter golden umbrella radiator canopy with Stirling engines ON!", "在中区先尝试收拢散热翼启动月球微堆见证真空无空气过热，再展开 5 米伞形散热翼开启斯特林发电！");
        pair("exp_78_kilopower_space_reactor.result", "On the Moon (14 Earth-day freezing night!) solar panels fail, while Kilopower runs continuously using Stefan-Boltzmann εσAT⁴ radiative cooling!", "月球黑夜长达 14 个地球日，太阳能板陷入瘫痪，而千瓦核微堆凭借斯特藩-玻尔兹曼 T⁴ 辐射散热持续照亮月球基地！");
        pair("article.kilopower_lunar.title", "Kilopower & T⁴ Cooling", "空间微堆与真空 T⁴ 热辐射");
        pair("article.kilopower_lunar.body", "In the vacuum of space or the lunar surface, there is ZERO air for convective cooling towers. Compact space fission reactors like NASA's Kilopower (KRUSTY) transfer fast-core heat via liquid-sodium heat pipes to Stirling engines and reject waste heat solely via Stefan-Boltzmann thermal radiation (P = εσAT⁴) from large glowing umbrella wings.", "在太空与月球真空中没有任何空气对流，无法建造冷却塔。美国 NASA 的 Kilopower（KRUSTY）等空间裂变微堆靠液钠热管驱动斯特林发电机，再借宽大发光伞形翼板纯粹通过斯特藩-玻尔兹曼热辐射（P = εσAT⁴）将废热排入 3 K 深空！");
        pair("article.kilopower_lunar.note", "Notice the fourth-power T⁴ scaling: doubling radiator temperature multiplies heat rejection by 16×!", "注意四次方 T⁴ 缩放威力：散热翼绝对温度提高一倍，真空散热能力暴涨整整 16 倍！");

        pair("exp_79_ads_subcritical_transmutation.title", "ADS Waste Transmutation", "ADS 次临界嬗变：30 万年变 300 年");
        pair("exp_79_ads_subcritical_transmutation.goal", "Run a 1:1 subcritical ADS (k_eff = 0.97) to transmute Cm-244 minor actinides and verify instant beam-off shutdown.", "运行 1:1 严格次临界 ADS 嬗变堆（k_eff=0.97）焚烧 Cm-244 次锕系核素，并验证断束瞬间零功率安全。");
        pair("exp_79_ads_subcritical_transmutation.steps", "At the Center 9×11×9 ADS Vault, verify unsafe k=0.995 rejection and Beam-Trip instant 0 MW shutdown, then run 5 mA 1 GeV protons at k_eff = 0.97 with Minor Actinides loaded (unlocking Cm-244 & Kr-85)!", "在中区 9×11×9 ADS 嬗变厅先验证 k=0.995 联锁拒绝与断束瞬间归零，再在 k_eff=0.97 下注入 5 mA 1 GeV 质子束焚烧次锕系靶件（解锁 Cm-244 与 Kr-85）！");
        pair("exp_79_ads_subcritical_transmutation.result", "Subcritical multiplication M = 1/(1-k) turns off the millisecond the accelerator beam stops while compressing HLW radiotoxicity from 300,000 years to ~300 years!", "次临界放大倍数 M=1/(1-k) 保证一断质子束瞬间停堆，同时将高放废料毒害时间从 30 万年大幅压缩至约 300 年！");
        pair("article.ads_transmutation.title", "ADS Subcritical Core", "ADS 加速器驱动次临界嬗变");
        pair("article.ads_transmutation.body", "An Accelerator-Driven Subcritical System (like China's CiADS and Europe's MYRRHA) aims a 1 GeV superconducting proton LINAC onto a liquid Lead-Bismuth spallation target inside a fast reactor kept strictly subcritical (k_eff ≈ 0.97). Because M = 1/(1-k) requires external spallation neutrons, tripping the beam shuts fission off instantaneously — allowing safe fast-neutron fission of long-lived minor actinides (Np-237, Am-241, Cm-244)!", "加速器驱动次临界系统（如中国惠州 CiADS、欧洲 MYRRHA）将 1 GeV 超导强流质子束射入液态铅铋散裂靶，驱动严格次临界（k_eff≈0.97）快谱堆芯运行。因为离不开外中子源，切断束流瞬间即停堆，可极其安全地将长寿命次锕系核素（Np-237、Am-241、Cm-244）彻底裂变嬗变！");
        pair("article.ads_transmutation.note", "Operating ADS automatically unlocks Minor Actinide Cm-244 (#51) and reprocessing monitor gas Kr-85 (#52)!", "运行 ADS 嬗变将自动点亮《核素图》第 51 号核素 Cm-244 与第 52 号核素 Kr-85！");

        pair("exp_80_monumental_and_quiz_mastery.title", "1:1 Monuments & Quiz", "1:1 巨型装置与核物理院士考核");
        pair("exp_80_monumental_and_quiz_mastery.goal", "Operate any 1:1 Steve-scale monumental megastructure AND pass the 130-question Nuclear Physics Exam!", "实地操作任一座 1:1 写实巨型核科学装置，并在 130 题互动核物理终端通过院士考核！");
        pair("exp_80_monumental_and_quiz_mastery.steps", "Operate the 1:1 NERVA/ADS stands in /nucleolab frontier_spaceport (or /nucleolab demo onion_collider / containment_dome / proton_gantry / juno_sphere) AND answer ≥3 questions correctly at the Quiz Terminal (5 streak awards an Academician Medallion!)", "操作 /nucleolab frontier_spaceport（或 demo onion_collider / containment_dome / proton_gantry / juno_sphere）中的 1:1 巨型装置，并在互动考试终端答对 ≥3 题（连对 5 题赠院士勋章与 3D 全息奖杯）！");
        int totalExp = com.nucleolab.guide.Experiment.values().length;
        int totalNuclides = com.nucleolab.physics.nuclide.NuclideRegistry.core().size();
        int totalAch = com.nucleolab.guide.NuclearAchievement.values().length;
        pair("exp_80_monumental_and_quiz_mastery.result",
                "Stage 12 Milestone Complete! Keep exploring all " + totalExp + " Guided Experiments, " + totalNuclides + " Core Nuclides & " + totalAch + " Achievements — press L to admire your Hall!",
                "第十二期里程碑达成！继续探索全部 " + totalExp + " 项实验、" + totalNuclides + " 种核心核素与 " + totalAch + " 项成就，按 L 键打开《核理成就殿堂》！");
        pair("article.monumental_mastery.title", "1:1 Scale & Mastery", "真实比例工程与核科学终身成就");
        pair("article.monumental_mastery.body", "Real nuclear and particle physics machines tower over human engineers: 15-meter double concrete containment domes, 11-meter 6-layer collider onions, 3-story rotating proton gantries, 13-meter nuclear rocket test stands, and deep underground neutrino spheres. NucleoLab 10.0 lets you walk inside every one at true 1:1 Steve scale, protect yourself with a Lead-Borated Exosuit, locate hidden ores & sources with the Isotopic Survey Scanner, test your knowledge on 130 physics questions, and display glowing 3D monument trophies!", "真实的核工程与粒子物理装置远远高大于人类身形：15 米双层混凝土安全壳、11 米六层洋葱对撞机大厅、三层楼高旋转质子放疗机架、13 米核火箭试车台与深地液闪中微子球。在《核理视界》中，你可以按 1:1 真实比例漫步其中，穿戴铅硼外骨骼、手持巡检勘探仪、通关 130 题互动竞答并解锁核理成就！");
        pair("article.monumental_mastery.note", "Try /nucleolab demo onion_collider, containment_dome, proton_gantry, juno_sphere, ntr_rocket & ads_transmuter!", "快去体验 /nucleolab demo onion_collider、containment_dome、proton_gantry、juno_sphere、ntr_rocket 与 ads_transmuter！");
    }
}
