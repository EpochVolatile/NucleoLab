package com.nucleolab.data;

import java.util.function.BiConsumer;

/**
 * Complete Bilingual (en_us / zh_cn) Strings for NucleoLab 17.0.0 — Precision Quantum Frontier:
 *  - 100/100 Bilingual Quiz Bank (Q91..Q100), 110 Achievements, 108 Guided Experiments (Stage 19), 68 Nuclides (ni58, b10)!
 *  - 1:1 11x7x11 Cold-Neutron SANS & Ni-58 Supermirror Diffractometer
 *  - 1:1 9x9x9 Ultracold Neutron (UCN) Halbach Magnetic Bottle & 10-Second Lifetime Puzzle Lab
 *  - 1:1 11x9x11 Fermilab/BNL Muon (g - 2) 3.094 GeV/c Magic-Momentum Superconducting Storage Ring
 *  - Survival Neutron-Spin Compass + 18-Mode 3D Trophy Pedestal Holograms!
 */
final class PrecisionTranslations {
    private final boolean chinese;
    private final BiConsumer<String, String> add;

    PrecisionTranslations(boolean chinese, BiConsumer<String, String> add) {
        this.chinese = chinese;
        this.add = add;
    }

    private void pair(String key, String en, String zh) {
        add.accept(key, chinese ? zh : en);
    }

    void addAll() {
        // Items & Blocks
        pair("item.nucleolab.neutron_spin_compass", "Portable Magnetic-Field & Neutron-Spin Compass", "便携磁场与中子拉莫尔进动指南仪");
        pair("item.nucleolab.ni58_supermirror_wafer", "⁵⁸Ni / Ti m=4 Neutron Supermirror Wafer", "⁵⁸Ni / Ti (m=4) 中子超镜光学片");
        pair("block.nucleolab.neutron_supermirror_guide", "1:1 Cold-Neutron ⁵⁸Ni Supermirror Beam Guide", "1:1 冷中子 ⁵⁸Ni 超镜束流导管");
        pair("block.nucleolab.ucn_magnetic_trap_coil", "1:1 Halbach Ultracold Neutron Levitation Coil", "1:1 哈尔巴赫超冷中子磁悬浮阱线圈");
        pair("block.nucleolab.muon_storage_magnet", "1:1 Muon (g−2) 1.45 T Superconducting Ring Magnet", "1:1 缪子 (g−2) 1.45 T 超导储存环磁铁");
        pair("block.nucleolab.neutron_diffractometer_console", "Cold-Neutron SANS & Supermirror Diffractometer", "冷中子小角散射与超镜衍射仪主控台");
        pair("block.nucleolab.ucn_lifetime_bottle_console", "Ultracold Neutron (UCN) Magnetic Bottle Console", "超冷中子磁瓶与寿命之谜控制台");
        pair("block.nucleolab.muon_g2_ring_console", "Muon (g−2) Magic-Momentum Storage Ring Console", "缪子 (g−2) 魔幻动量储存环主控台");

        // Trophy Pedestal New Modes 15, 16, 17 (18 total!)
        pair("frontier.nucleolab.trophy.mode_15", "Hologram #16: Cold-Neutron ⁵⁸Ni Supermirror SANS Beamline", "全息纪念碑 #16：冷中子 ⁵⁸Ni 超镜小角衍射束线");
        pair("frontier.nucleolab.trophy.mode_16", "Hologram #17: Ultracold Neutron Halbach Magnetic Bottle", "全息纪念碑 #17：超冷中子哈尔巴赫磁悬浮瓶");
        pair("frontier.nucleolab.trophy.mode_17", "Hologram #18: Fermilab Muon (g−2) Magic Storage Ring", "全息纪念碑 #18：费米实验室缪子 (g−2) 魔幻储存环");

        // Survival Neutron-Spin Compass
        pair("p17.nucleolab.compass.tip", "Right-Click anywhere to measure nearby superconducting magnet fields (T) and neutron Larmor spin precession (MHz)!", "任意位置右键实测周边超导磁体磁场强度 (T) 与中子自旋拉莫尔进动频率 (MHz)！");
        pair("p17.nucleolab.compass.read", "Spin Compass: Local B = %s T → Neutron Larmor f = %s MHz (%s nearby magnet blocks)!", "自旋罗盘：局域磁场 B = %s T → 中子拉莫尔进动频率 %s MHz（周边检测到 %s 块磁体）！");

        // 1. Cold-Neutron SANS Diffractometer Screen
        pair("p17.nucleolab.sans.btn_sample", "Cycle Sample", "切换散射样品");
        pair("p17.nucleolab.sans.btn_temp", "Mod 20 / 300 K", "冷20K/热300K");
        pair("p17.nucleolab.sans.btn_m4", "⁵⁸Ni m=4 Guide", "⁵⁸Ni超镜导轨");
        pair("p17.nucleolab.sans.btn_pol", "Spin Polarizer", "自旋极化器");
        pair("p17.nucleolab.sans.btn_run", "Acquire SANS I(Q)", "采集衍射图谱");
        pair("p17.nucleolab.sans.tgt_enzyme_h", "Target: Protein Hydrogen Bonds (Need 20 K!)", "样品：生物酶氢键定位（需 20 K 冷中子！）");
        pair("p17.nucleolab.sans.tgt_li_battery", "Target: Operando Li-Ion Battery (Sees Li!)", "样品：原位锂离子电池（穿透铝壳看锂！）");
        pair("p17.nucleolab.sans.tgt_mag_spin", "Target: Superconductor Vortex Spins (Polarize!)", "样品：超导磁通涡旋自旋（需自旋极化！）");
        pair("p17.nucleolab.sans.lambda_t", "de Broglie λ = %s Å (@ %s K)", "德布罗意波长 λ = %s Å（%s K）");
        pair("p17.nucleolab.sans.gain_c", "Flux Gain %s× · θ_c = %s mrad", "导束增益 %s 倍 · 临界角 %s mrad");
        pair("p17.nucleolab.sans.plot_title", "Neutron Bragg / SANS Intensity I(Q)", "冷中子布拉格 / 小角散射强度 I(Q)");
        pair("p17.nucleolab.sans.hint", "Cold 20 K neutrons stretch λ to 6.9 Å; ⁵⁸Ni m=4 supermirrors boost flux 16× so neutrons non-destructively image light Hydrogen/Lithium & magnetic spins where X-rays are blind!", "20 K 冷中子德布罗意波长延展至 6.9 Å；⁵⁸Ni m=4 超镜将通量提升 16 倍，无损看清 X 射线难以分辨的氢键、锂离子与超导磁通涡旋！");
        pair("p17.nucleolab.status.p17_sans_install_ni58_m4_supermirror", "Uncoated Guide Loses Beam! Enable ⁵⁸Ni/Ti m=4 Supermirror!", "普通导管中子损失惨重！请启用 ⁵⁸Ni/Ti m=4 超镜导轨！");
        pair("p17.nucleolab.status.p17_sans_cool_moderator_to_20k_cold", "300 K Thermal λ=1.8 Å Too Short! Cool to 20 K Cold Neutrons!", "300 K 热中子波长 1.8 Å 过短！请切至 20 K 液氢冷中子！");
        pair("p17.nucleolab.status.p17_sans_enable_spin_polarizer_for_magnetism", "Unpolarized Beam Blurs Magnetism! Enable Neutron Spin Polarizer!", "非极化束流无法分辨磁序！请开启中子自旋极化器！");
        pair("p17.nucleolab.status.p17_sans_enzyme_hydrogen_bonds_resolved", "ENZYME HYDROGEN BONDS RESOLVED NON-DESTRUCTIVELY AT 6.9 Å!", "6.9 Å 冷中子无损解析生物酶氢键原子坐标成功！");
        pair("p17.nucleolab.status.p17_sans_lithium_battery_operando_imaged", "OPERANDO LITHIUM TRANSPORT IMAGED INSIDE METAL BATTERY CELL!", "原位穿透金属电池壳清晰成像锂离子迁移成功！");
        pair("p17.nucleolab.status.p17_sans_magnetic_vortex_lattice_locked", "POLARIZED NEUTRON SPIN RESOLVED SUPERCONDUCTOR VORTEX LATTICE!", "极化中子自旋清晰解析超导体磁通涡旋晶格！");

        // 2. Ultracold Neutron (UCN) Magnetic Bottle Screen
        pair("p17.nucleolab.ucn.btn_method", "Bottle / Beam", "磁瓶/束流法");
        pair("p17.nucleolab.ucn.btn_energy", "150 / 600 neV", "能量150/600neV");
        pair("p17.nucleolab.ucn.btn_halbach", "Halbach Trap", "哈尔巴赫磁阱");
        pair("p17.nucleolab.ucn.btn_d2", "5 K Solid D₂", "5K固态重氢源");
        pair("p17.nucleolab.ucn.btn_run", "Measure Neutron τ_n", "测定中子寿命τ_n");
        pair("p17.nucleolab.ucn.mode_bottle", "Method: UCNτ Magnetic Bottle (Surviving n)", "方法：UCNτ 磁悬浮瓶（测幸存中子）");
        pair("p17.nucleolab.ucn.mode_beam", "Method: Cold-Beam Proton Trap (Decay p⁺)", "方法：冷束流质子阱（测衰变质子）");
        pair("p17.nucleolab.ucn.vel_h", "v = %s m/s · Gravity Jump %s m", "速度 %s m/s · 重力最大跳高 %s 米");
        pair("p17.nucleolab.ucn.tau_delta", "τ_n = %s s · Puzzle Δ = %s s!", "测得 τ_n = %s 秒 · 寿命之谜差 %s 秒！");
        pair("p17.nucleolab.ucn.plot_title", "Free Neutron β-Decay Curve (0–1800 s)", "自由中子 β 衰变时间曲线 (0–1800 秒)");
        pair("p17.nucleolab.ucn.hint", "Ultracold neutrons (<300 neV, v<7.5 m/s) levitate in a Halbach magnetic bowl! Bottle measures 877.75 s vs Beam 887.7 s — a real unsolved ~10 s (4σ) nuclear physics puzzle!", "超冷中子 (<300 neV，速度 <7.5 m/s) 慢到可悬浮于磁碗！磁瓶法 877.75 秒与束流法 887.7 秒相差约 10 秒（4σ），至今仍是核物理未解之谜！");
        pair("p17.nucleolab.status.p17_ucn_enable_5k_solid_d2_converter", "Enable 5 K Solid-Deuterium Superthermal UCN Converter!", "请启用 5 K 固态重氢超热超冷中子转换器！");
        pair("p17.nucleolab.status.p17_ucn_energy_above_300nev_escapes_trap", "600 neV Too Fast (>300 neV)! Neutrons Leap Out of Magnetic Bowl!", "600 neV 动能过高（>300 neV）！中子跳出磁悬浮碗逃逸！");
        pair("p17.nucleolab.status.p17_ucn_material_wall_loss_enable_halbach", "Material-Wall Upscattering Biases τ_n! Enable Halbach Magnetic Trap!", "器壁碰损导致寿命偏低！请启用无接触哈尔巴赫磁阱！");
        pair("p17.nucleolab.status.p17_ucn_bottle_877_75s_locked", "UCNτ MAGNETIC BOTTLE LOCKED: τ_n = 877.75 ± 0.36 s!", "UCNτ 磁瓶法精准锁定自由中子寿命：τ_n = 877.75 ± 0.36 秒！");
        pair("p17.nucleolab.status.p17_ucn_beam_887_7s_10s_puzzle_confirmed", "COLD-BEAM PROTON TRAP: τ_n = 887.7 s — 10-SECOND PUZZLE CONFIRMED!", "冷束流质子阱测得 887.7 秒 —— 确认约 10 秒中子寿命之谜！");

        // 3. Muon (g - 2) Magic-Momentum Storage Ring Screen
        pair("p17.nucleolab.g2.btn_p", "p 3094 / 2000", "动量3094/2000");
        pair("p17.nucleolab.g2.btn_nmr", "NMR Field Shim", "NMR磁场匀场");
        pair("p17.nucleolab.g2.btn_kick", "Pulsed Kicker", "快脉冲注入踢");
        pair("p17.nucleolab.g2.btn_run", "Fit Wiggle Plot", "拟合进动摇摆图");
        pair("p17.nucleolab.g2.p_gamma", "p = %s MeV/c · γ = %s (Magic=29.3)", "动量 %s MeV/c · 洛伦兹 γ = %s");
        pair("p17.nucleolab.g2.tau_esys", "γτ = %s µs · E-Sys = %s ppm", "膨胀寿命 %s µs · 电场误差 %s ppm");
        pair("p17.nucleolab.g2.amu_ppm", "a_μ = %s×10⁻⁶ (±%s ppm)", "反常磁矩 %s×10⁻⁶ (±%s ppm)");
        pair("p17.nucleolab.g2.wiggle_title", "Muon (g−2) Positron Decay 'Wiggle Plot'", "缪子 (g−2) 正电子计数“摇摆图” N(t)");
        pair("p17.nucleolab.g2.hint", "At the Magic Momentum 3.094 GeV/c (γ=29.3), electric focusing quadrupoles cause ZERO spin shift! Time dilation stretches muon life to 64.4 µs, measuring a_μ to 0.20 ppm!", "在 3.094 GeV/c（γ=29.3）魔幻动量下，聚焦电场对缪子自旋进动干扰精确抵消为零！相对论时间膨胀将寿命延至 64.4 µs，以 0.20 ppm 精度探测真空量子涨落！");
        pair("p17.nucleolab.status.p17_g2_fire_magnetic_kicker_to_store_muons", "Enable Fast Magnetic Kicker to Inject Polarized μ⁺ into Ring!", "请启用快脉冲磁踢器将极化缪子注入 1.45 T 储存环！");
        pair("p17.nucleolab.status.p17_g2_shim_1_45t_magnet_with_nmr_trolley", "1.45 T Field Non-Uniform! Run NMR Trolley Shimming (<0.1 ppm)!", "1.45 T 主磁场不均匀！请启用 NMR 小车完成 <0.1 ppm 匀场！");
        pair("p17.nucleolab.status.p17_g2_tune_magic_momentum_3094_mev", "Off-Magic p=2000 MeV/c! E-Field Shifts Spin >300 ppm — Tune 3094 MeV/c!", "偏离魔幻动量！聚焦电场造成 >300 ppm 进动误差，请调至 3094 MeV/c！");
        pair("p17.nucleolab.status.p17_g2_magic_wiggle_0_20ppm_locked", "MAGIC MOMENTUM WIGGLE PLOT LOCKED: a_μ = 0.0011659206 (±0.20 ppm)!", "魔幻动量摇摆图锁定：a_μ = 0.0011659206（±0.20 ppm 精度）！");

        // 10 New Visible Vanilla Achievements (100 -> 110 Total!)
        ach("cold_neutron_sans_hydrogen", "6.9 Å Cold-Neutron Hydrogen Vision", "Use a 20 K moderator + ⁵⁸Ni m=4 supermirror to resolve non-destructive Hydrogen bonds and unlock Ni-58 & B-10!", "6.9 Å 冷中子氢键透视眼", "启用 20 K 冷慢化器与 ⁵⁸Ni 超镜无损解析氢键并解锁核心核素 Ni-58 与 B-10！");
        ach("polarized_spin_vortex", "Polarized Neutron Magnetic Vortex", "Enable the Neutron Spin Polarizer to image superconducting flux vortices in 1:1 SANS optics!", "极化中子超导磁通涡旋", "开启中子自旋极化器，利用自旋-1/2 磁散射解析超导体磁通涡旋晶格！");
        ach("ucn_bottle_877s", "Ultracold Neutron Magnetic Levitation", "Levitate <300 neV ultracold neutrons in a Halbach bowl and lock the UCNτ bottle lifetime (877.75 s)!", "超冷中子磁碗悬浮", "在 1:1 哈尔巴赫磁碗中悬浮 <300 neV 超冷中子并锁定磁瓶寿命 877.75 秒！");
        ach("neutron_lifetime_10s_puzzle", "The 10-Second Neutron Lifetime Puzzle", "Compare UCN Magnetic Bottle (877.75 s) against Cold-Beam Proton Trap (887.7 s) — reproducing the 4σ mystery!", "十秒自由中子寿命之谜", "同台对比磁瓶法（877.75 秒）与冷束流质子阱法（887.7 秒），亲历 4σ 核物理未解之谜！");
        ach("muon_g2_magic_momentum", "Magic Momentum γ = 29.3 (Muon g−2)", "Lock the 3.094 GeV/c Magic Momentum Wiggle Plot in a 1:1 Muon (g−2) Storage Ring to 0.20 ppm!", "魔幻动量 γ = 29.3 (缪子 g−2)", "在 1:1 缪子 (g−2) 储存环精准调谐 3.094 GeV/c 魔幻动量，以 0.20 ppm 锁定进动摇摆图！");
        ach("neutron_spin_navigator", "Larmor Spin Compass Navigator", "Measure local magnetic field (T) and neutron Larmor precession frequency using the Spin Compass!", "拉莫尔自旋磁场勘测员", "使用便携中子自旋指南仪实地测定超导磁体磁场强度与中子进动频率！");
        ach("nuclide_cartographer_68", "Ultimate Cartographer of All 68 Nuclides", "Discover all 68 core nuclides including supermirror Nickel-58 and neutron-absorbing Boron-10!", "68 核心核素终极图谱宗师", "集齐涵盖 ⁵⁸Ni 与 ¹⁰B 在内的全部 68 种核心核素完整赛格雷图谱！");
        ach("monumental_27_architect", "Architect of 27 Monuments", "Use the Scale Inspector to verify 27 different complete monument designs.", "27 座大型装置建筑师", "用比例巡检仪验收 27 种不同的完整大型装置。");
        ach("quiz_100_centurion", "Nuclear Physics Scholar (100/100)", "Answer 100 different questions correctly on your personal record.", "核物理考场学者（100/100）", "本人累计正确解答 100 道不同的题目。");
        ach("precision_laureate_108", "Precision Frontier Supreme Laureate (108/108!)", "Complete ALL 108 guided experiments across 19 stages AND all 68 core nuclides — supreme mastery of NucleoLab!", "精密量子前沿至尊桂冠 (108/108！)", "通关全部 19 期 108 项引导实验并集齐 68 种核心核素，成就《核理视界》巅峰荣耀！");

        // 10 New Bilingual Physics Quiz Questions (Q91..Q100 -> EXACT 100/100 QUIZ BANK!)
        q(91, "How does cooling neutrons from 300 K (thermal) down to 20 K (liquid-H₂ cold moderator) change their quantum de Broglie wavelength?",
                "It shrinks to zero", "It turns them into X-rays", "λ = h / √(2 m k T) stretches from ~1.8 Å to ~6.9 Å — ideal for imaging large proteins, polymers & battery nanostructures!", "Neutrons have no wavelength",
                "Thermal neutrons (~1.8 Å) match atomic crystals, while cold 20 K neutrons (~6.9 Å) cleanly resolve biomolecular & nanoscale structures!",
                "将中子从 300 K（热中子）冷却至 20 K（液氢冷慢化器），其量子德布罗意波长会发生什么变化？",
                "波长缩减为零", "中子会变成 X 射线", "按 λ ∝ 1/√T 从 ~1.8 Å 延展至 ~6.9 Å，完美适配蛋白质、高分子与电池纳米结构成像！", "中子没有波动性",
                "300 K 热中子（~1.8 Å）匹配晶体晶格，而 20 K 冷中子（~6.9 Å）则是研究生物大分子与纳米结构的利器！");
        q(92, "Why can cold-neutron scattering easily locate Hydrogen atoms in enzymes and Lithium ions inside metal batteries where X-rays struggle?",
                "Neutrons scatter directly off atomic NUCLEI (giving huge H/Li contrast!) and carry spin-1/2 to probe magnetism without ionizing damage!", "Neutrons bounce off electrons only", "Hydrogen has 100 electrons", "X-rays cannot travel in air",
                "X-rays scatter off electron clouds (Z²), making Z=1 Hydrogen nearly invisible — neutrons scatter via the strong nuclear force and see Hydrogen brilliantly!",
                "为何冷中子散射能轻松看清酶中的氢原子和金属电池里的锂离子，而 X 射线却很吃力？",
                "中子直接与原子核散射（对轻核氢、锂对比度极高！）且自带自旋-1/2 可探磁性，还几乎无电离辐射损伤！", "中子只和电子碰撞", "氢原子有 100 个电子", "X 射线无法在空气中传播",
                "X 射线按电子数 Z² 散射导致氢（Z=1）几乎隐身；中子靠核力散射，对轻核氢、锂和同位素（H vs D）极其灵敏！");
        q(93, "What is the purpose of coating a cold-neutron beam guide with an m = 4 multilayer ⁵⁸Ni / Ti supermirror?",
                "To make the tube heavier", "To absorb all neutrons", "To heat the beam to 1000 K", "Multiplying the total external reflection critical angle θ_c by 4× boosts transmitted solid-angle neutron flux by ~16×!",
                "Nickel-58 has one of the highest coherent neutron scattering length densities; alternating Ni/Ti nanolayers create Bragg supermirrors with m = 4!",
                "在冷中子束流导管内壁镀制 m = 4 的 ⁵⁸Ni / Ti 多层中子超镜有何作用？",
                "为了增加管道重量", "为了把中子全部吸收", "为了把束流加热到 1000 K", "将全外反射临界角 θ_c 扩大 4 倍，使束流立体角传输通量暴增约 16 倍！",
                "⁵⁸Ni 拥有极高的相干中子散射长度密度，与钛交替镀膜构成的超镜让中子像光纤导光一样低损耗远距传输！");
        q(94, "Why is Boron-10 (¹⁰B, σ_a = 3,835 barns) indispensable across nuclear control rods, BF₃ neutron counters, and BNCT cancer therapy?",
                "It is the heaviest element", "Its gigantic thermal-neutron ¹⁰B(n,α)⁷Li capture cross-section absorbs neutrons cleanly and releases short-range α+⁷Li ions!", "It melts at 0 °C", "It emits cosmic muons",
                "¹⁰B absorbs thermal neutrons thousands of times more strongly than carbon or zirconium — making it ideal for both reactor safety and cellular BNCT!",
                "为何硼-10（¹⁰B，热中子吸收截面高达 3835 靶）在控制棒、BF₃ 计数管与硼中子俘获抗癌（BNCT）中不可或缺？",
                "因为它是地球上最重的元素", "其巨大的 ¹⁰B(n,α)⁷Li 热中子俘获截面既能高效吸收中子，又释放短程高杀伤 α 与 ⁷Li 粒子！", "因为它在 0 °C 就会熔化", "因为它能发射宇宙线 μ 子",
                "¹⁰B 兼具强中子吸收与短程重带电粒子释放两大优势，一举横跨反应堆控制、中子探测与精准细胞级放疗！");
        q(95, "How slow are Ultracold Neutrons (UCN, kinetic energy < 300 neV) inside a laboratory magnetic bottle?",
                "99% of the speed of light", "Faster than a rifle bullet", "Below about 7.6 m/s, with appreciable gravitational effects", "Completely frozen at 0 m/s",
                "At 300 neV, v = √(2E/m) gives about 7.6 m/s. A vertical trajectory can rise about 2.9 m.",
                "实验室磁瓶中的超冷中子（UCN，动能 < 300 neV）运动速度究竟有多慢？",
                "99% 光速", "比步枪子弹还快", "速度低于约 7.6 m/s，重力影响显著", "完全静止在 0 m/s",
                "由 v = √(2E/m) 可得 300 neV 对应约 7.6 m/s。若竖直上抛，最大高度约 2.9 m。");
        q(96, "What is the famous 'Neutron Lifetime Puzzle' still actively investigated by nuclear physicists worldwide?",
                "UCN magnetic bottles (counting surviving neutrons) measure τ_n ≈ 877.7 s while cold-beam traps (counting decay protons) measure ≈ 887.7 s — a ~10 s (4σ) discrepancy!", "Neutrons never decay", "Neutrons live for 10 billion years", "Protons weigh less than electrons",
                "Whether the ~10-second gap comes from subtle beam systematics or exotic dark decay channels remains one of nuclear physics' biggest open puzzles!",
                "全球核物理学家至今仍在竞相攻关的著名“自由中子寿命之谜”是指什么？",
                "超冷中子磁瓶法（测幸存中子）得 τ_n ≈ 877.7 秒，而冷束流法（测衰变质子）得 ≈ 887.7 秒——存在约 10 秒（4σ）系统差异！", "自由中子永远不会衰变", "自由中子寿命长达百亿年", "质子比电子还轻",
                "这 ~10 秒差值究竟源于精密系统误差还是超越标准模型的新衰变道，至今仍是核物理最迷人的前沿悬案之一！");
        q(97, "Why did the Los Alamos UCNτ experiment levitate ultracold neutrons inside a Halbach permanent-magnet bowl instead of a solid metal cup?",
                "Metal cups are too expensive", "Permanent magnets make neutrons heavier", "To keep them warm", "Because μ_n·B (~60 neV/T) repels low-field-seeking neutron spins with ZERO wall contact, eliminating wall-absorption & upscattering losses!",
                "Magneto-gravitational levitation removes the #1 systematic error of older material bottles, pushing lifetime precision to ±0.36 s!",
                "洛斯阿拉莫斯 UCNτ 实验为何要用哈尔巴赫永磁碗把超冷中子悬浮起来，而不用纯金属杯盛装？",
                "因为金属杯太贵", "永磁体能让中子变重", "为了给中子保温", "利用中子磁矩 μ_n·B（~60 neV/T）实现零接触磁悬浮，彻底消除中子撞击器壁导致的吸收与升温损失！",
                "磁-重力无接触悬浮一举消除了传统材料容器的最大系统误差，将自由中子寿命测量精度推进至 ±0.36 秒！");
        q(98, "Why do the BNL and Fermilab Muon (g−2) storage rings inject muons specifically at the 'Magic Momentum' p = 3.094 GeV/c (γ = 29.3)?",
                "Because 3094 is a lucky number", "At γ = 29.304, the relativistic factor (a_μ − 1/(γ²−1)) vanishes EXACTLY so electrostatic focusing quadrupoles cause ZERO spin-precession shift!", "Because magnets fail above 2 GeV", "To stop muons from decaying forever",
                "This ingenious relativistic cancellation allows electric quadrupoles to focus the beam vertically while leaving ω_a purely proportional to a_μ·B!",
                "布鲁克海文与费米实验室的缪子 (g−2) 储存环为何必须精准设定在 3.094 GeV/c（γ = 29.3）的“魔幻动量”？",
                "因为 3094 是幸运数字", "在 γ = 29.304 处相对论因子 (a_μ − 1/(γ²−1)) 精确归零，使聚焦静电场对缪子自旋进动的干扰彻底消失！", "因为磁铁超过 2 GeV 就失效", "为了让缪子永不衰变",
                "这个精妙的相对论抵消点使垂直聚焦电场不再扰动自旋进动，让测得的 ω_a 纯粹取决于反常磁矩 a_μ 与磁场 B！");
        q(99, "How does Einstein's special relativity help Fermilab observe dozens of muon spin-precession cycles despite a muon's rest lifetime being only 2.20 µs?",
                "Relativistic time dilation at γ = 29.3 stretches the lab-frame muon lifetime 29.3× to 64.4 µs — hundreds of orbits around the 14 m ring!", "Muons slow down inside vacuum", "Gravity reverses time in the ring", "Magnets pause beta decay",
                "Every single Wiggle Plot recorded at Fermilab is simultaneously a textbook precision demonstration of Einstein's time dilation!",
                "缪子静止寿命仅 2.20 微秒，费米实验室如何能在 14 米储存环中观测到数十个完整的自旋进动周期？",
                "γ = 29.3 的相对论时间膨胀将实验室系缪子寿命拉长 29.3 倍至 64.4 微秒，足以绕环飞驰数百圈！", "缪子在真空里会减速", "储存环里的重力会倒流时间", "磁场能暂停衰变",
                "费米实验室采集的每一张摇摆图，同时也是爱因斯坦狭义相对论时间膨胀最震撼的精密实验实证！");
        q(100, "What does the muon g−2 experiment measure using spin precession?",
                "The color of uranium glass", "Weather patterns on Mars", "The muon's anomalous magnetic moment a_μ = (g−2)/2, sensitive to virtual QED, electroweak, hadronic & potential Beyond-Standard-Model quantum loops!", "The speed of sound in graphite",
                "The anomalous magnetic moment tests calculations of electromagnetic, electroweak and hadronic contributions.",
                "缪子 g−2 实验利用自旋进动主要测量什么？",
                "铀玻璃的荧光颜色", "火星上的天气规律", "缪子反常磁矩 a_μ = (g−2)/2——对量子电动力学、电弱、强子乃至潜在超越标准模型虚粒子圈图极度敏感！", "石墨中的声速",
                "反常磁矩可检验量子电动力学、电弱和强子贡献的理论计算。");

        // 2 New Core Nuclides (66 -> 68!) + Stage 19 Label
        pair("guide.nucleolab.nuclide.ni58", "Nickel-58 · Stable · Premier High-Scattering Isotope for m=4 Cold-Neutron Supermirrors", "镍-58 · 稳定 · m=4 冷中子超镜核心高散射同位素");
        pair("guide.nucleolab.nuclide.b10", "Boron-10 · Stable · 3,835 b Thermal Neutron Absorber (Control Rods, BF₃ & BNCT)", "硼-10 · 稳定 · 3835 靶顶级热中子吸收核素（控制棒、BF₃ 与 BNCT）");
        pair("guide.nucleolab.stage19", "S19", "十九期");

        // Stage 19 Experiments (exp_105..exp_108 -> 108 TOTAL!) + 4 Encyclopedia Articles
        exp("exp_105_cold_neutron_sans_optics", "neutron_sans_17",
                "Cold-Neutron SANS & ⁵⁸Ni Optics", "冷中子小角衍射与 ⁵⁸Ni 超镜光学",
                "Resolve Hydrogen bonds at 20 K (6.9 Å) with an m=4 ⁵⁸Ni supermirror AND image superconductor magnetic vortices with spin polarization!",
                "在 1:1 冷中子衍射仪上用 20 K 液氢冷中子与 ⁵⁸Ni 超镜解析氢键，再开启自旋极化成像超导磁通涡旋！",
                "Visit /nucleolab precision_frontier_wing Left Wing (1:1 SANS): enable 20 K Cold + ⁵⁸Ni m=4 Guide to resolve Enzyme Hydrogen Bonds (unlocks Ni-58 & B-10!), then cycle to Superconductor Spin + Polarizer!",
                "前往 /nucleolab precision_frontier_wing 左翼 1:1 冷中子衍射仪：开启 20 K 冷源与 ⁵⁸Ni 超镜解析生物酶氢键（解锁 Ni-58 与 B-10！），再切换超导磁通涡旋并启用自旋极化器！",
                "Neutron wave optics turns thermal/cold neutrons into a non-destructive atomic & magnetic microscope complementary to X-rays!",
                "中子波动光学将冷中子化作与 X 射线完美互补的无损轻核氢键与磁结构显微镜！",
                "Cold-Neutron Wave Optics: de Broglie Wavelength & ⁵⁸Ni Supermirrors", "冷中子波动光学：德布罗意波长与 ⁵⁸Ni 超镜",
                "Cooling neutrons to 20 K stretches their quantum wavelength λ = h/√(2mkT) to 6.9 Å. Because ⁵⁸Ni has an extraordinarily high coherent neutron optical potential, alternating ⁵⁸Ni/Ti nanolayers create m = 4 supermirror guides boosting flux 16× — letting neutrons penetrate metal battery casings and locate Hydrogen atoms and magnetic flux vortices without radiation damage!",
                "将中子冷却至 20 K，其量子德布罗意波长延展至 6.9 Å。依托 ⁵⁸Ni 极高的中子光学势，交替镀制的 m = 4 ⁵⁸Ni/Ti 超镜导轨可将通量放大 16 倍，让中子穿透电池外壳无损看清氢键、锂离子与超导磁通涡旋！",
                "Unlocking Ni-58 and B-10 completes all 68 core nuclides in NucleoLab!",
                "完成本实验将同步解锁 ⁵⁸Ni 与 ¹⁰B，集齐《核理视界》全部 68 种核心核素！");
        exp("exp_106_ucn_magnetic_bottle_puzzle", "ucn_lifetime_17",
                "UCN Bottle & 10 s Lifetime Puzzle", "超冷中子磁瓶与 10 秒寿命之谜",
                "Measure BOTH UCNτ Magnetic Bottle (877.75 s) AND Cold-Beam Proton Trap (887.7 s) to reproduce the famous 10-second Neutron Lifetime Puzzle!",
                "在 1:1 超冷中子磁瓶上分别测定磁瓶法（877.75 秒）与冷束流质子阱法（887.7 秒），亲历 10 秒自由中子寿命之谜！",
                "At /nucleolab precision_frontier_wing Center Wing (1:1 UCN Bottle): enable 5 K Solid D₂ + 150 neV + Halbach Magnetic Trap, measure Bottle (877.75 s), then switch to Beam (887.7 s)!",
                "前往 /nucleolab precision_frontier_wing 中区 1:1 超冷中子磁瓶：启用 5 K 固态重氢源 + 150 neV + 哈尔巴赫磁阱，先测磁瓶法（877.75 秒）再切束流法（887.7 秒）！",
                "Free neutrons decay via n → p + e⁻ + ν̄_e in ~14.7 minutes — yet bottle and beam experiments still disagree by ~10 seconds (4σ)!",
                "自由中子以约 14.7 分钟平均寿命发生 β 衰变 —— 但磁瓶法与束流法之间悬而未决的 ~10 秒（4σ）差值至今激励着全球前沿探索！",
                "Ultracold Neutrons (UCN) & The Neutron Lifetime Puzzle", "超冷中子悬浮与自由中子寿命之谜",
                "Ultracold neutrons (<300 neV) move slower than 7.5 m/s — Earth's gravity holds them below 3 meters and a Halbach magnetic bowl levitates them with zero wall contact! Yet UCNτ bottle measurements (counting surviving neutrons: 877.75 s) and cold-beam traps (counting decay protons: 887.7 s) still differ by ~10 s — a flagship mystery of modern nuclear physics!",
                "动能低于 300 neV 的超冷中子速度不到 7.5 m/s，仅靠地球重力与哈尔巴赫永磁碗即可零接触悬浮囚禁。然而计数幸存中子的磁瓶法（877.75 秒）与计数衰变质子的束流法（887.7 秒）相差整整 ~10 秒，成为当今核物理界最著名的开放悬案！",
                "Try toggling energy to 600 neV to watch neutrons jump straight out of the magnetic bowl!",
                "试试把能量切到 600 neV，看看超冷中子如何跃出磁碗逃逸！");
        exp("exp_107_muon_g2_magic_momentum", "muon_g2_17",
                "Muon (g−2) Magic Storage Ring", "缪子 (g−2) 魔幻动量储存环",
                "Lock the 3.094 GeV/c Magic Momentum (γ = 29.3) Wiggle Plot inside a 1:1 Muon (g−2) Superconducting Storage Ring to 0.20 ppm!",
                "在 1:1 缪子 (g−2) 超导储存环中将动量精准调至 3.094 GeV/c（γ = 29.3），以 0.20 ppm 精度锁定正电子摇摆图！",
                "At /nucleolab precision_frontier_wing Right Wing (1:1 Muon g−2 Ring): test Off-Magic 2000 MeV/c (huge E-field error!), then lock 3094 MeV/c + NMR Shimming + Kicker and fit the Wiggle Plot!",
                "前往 /nucleolab precision_frontier_wing 右翼 1:1 缪子 (g−2) 储存环：先对比偏离动量 2000 MeV/c（巨大电场误差！），再锁定 3094 MeV/c + NMR 匀场 + 磁踢器拟合摇摆图！",
                "Magic gamma = 29.3 cancels electric focusing shifts cleanly while time dilation stretches muon lifetime 29.3× to 64.4 µs!",
                "魔幻 γ = 29.3 精准抵消聚焦电场自旋干扰，相对论时间膨胀将缪子寿命延至 64.4 µs，实现 0.20 ppm 量子真空精密检验！",
                "Fermilab Muon (g−2): Magic Momentum, Time Dilation & Quantum Loops", "费米实验室缪子 (g−2)：魔幻动量、时间膨胀与量子真空圈图",
                "In a uniform 1.45 T superconducting ring, polarized muons precess faster than their orbit frequency by a_μ = (g−2)/2 ≈ 0.0011659206 due to virtual quantum vacuum fluctuations. Choosing p = 3.094 GeV/c (γ = 29.304) sets (a_μ − 1/(γ²−1)) = 0 exactly, eliminating electrostatic quadrupole systematics and yielding the iconic modulated exponential Wiggle Plot!",
                "在 1.45 T 超导均匀磁场环内，受量子真空虚粒子涨落影响，极化缪子的自旋进动快于轨道回旋频率，差值即反常磁矩 a_μ = (g−2)/2。选定 3.094 GeV/c 魔幻动量让静电聚焦项精确抵消为零，从而绘出著名的指数调制“摇摆图”！",
                "Use the Survival Spin Compass beside the ring to measure the live magnetic field & Larmor frequency!",
                "在储存环旁挥动便携中子自旋指南仪，实测周边超导磁场强度与拉莫尔进动频率！");
        exp("exp_108_precision_frontier_mastery", "precision_hall_17",
                "Precision Quantum Frontier Mastery!", "精密量子前沿十九期巅峰大满贯！",
                "Complete Cold-Neutron SANS (105), UCN Lifetime Puzzle (106), and Muon g−2 (107) to master all 19 Stages (108 Experiments)!",
                "通关冷中子衍射（105）、超冷中子寿命之谜（106）与缪子 g−2（107），加冕十九期全部 108 项实验终极荣耀！",
                "Complete Experiments 105, 106, and 107 in /nucleolab precision_frontier_wing and inspect a 1:1 Precision Monument with the Scale Inspector!",
                "在 /nucleolab precision_frontier_wing 依次完成实验 105、106、107，并用 1:1 比例巡检仪验收任意精密前沿巨型装置！",
                "108 GUIDED EXPERIMENTS · 110 ACHIEVEMENTS · 100/100 QUIZ QUESTIONS · 68 CORE NUCLIDES · 27 TRUE 1:1 MONUMENTS · 18-MODE TROPHY!",
                "108 项引导实验 · 110 枚原版成就 · 100/100 双语考题 · 68 核心核素 · 27 座 1:1 巨型实景 · 18 态全息奖杯 —— 核物理科普终极殿堂！",
                "Precision Frontier: Neutrons, Muons & The Edge of the Standard Model", "精密前沿：冷中子、缪子与标准模型最锋利的边界",
                "Modern nuclear and particle physics advances on two twin fronts: giant high-energy colliders and ultra-precision low-energy experiments like cold-neutron optics, ultracold neutron bottles, and Muon (g−2) storage rings — where sub-ppm measurements test the deepest symmetries of nature!",
                "现代核与粒子物理依托“高能量前沿”与“高精度前沿”双轮驱动：除万亿电子伏特对撞机外，冷中子波动光学、超冷中子磁瓶与 0.20 ppm 缪子 (g−2) 储存环正以极致精度叩问自然界最深层的对称性与新物理！",
                "Explore the complete 100-question bilingual Quiz Terminal and all 18 3D Trophy Holograms!",
                "别忘了体验整整 100 题的双语核物理考场终端，以及全部 18 款旋转 3D 全息纪念碑！");

        // Commands
        pair("command.nucleolab.precision_frontier_wing",
                "Walkable 31×11×17 Precision Quantum Frontier Wing built! Explore 1:1 Cold-Neutron SANS Optics (left), 1:1 UCN Magnetic Bottle + 18-Mode Trophy & Field Barrel (center), and 1:1 Muon (g−2) Magic Storage Ring (right) at %s, %s, %s.",
                "31×11×17 精密量子前沿翼楼已建成！左翼 1:1 冷中子超镜小角衍射仪、中区 1:1 超冷中子磁瓶与 18 态奖杯/补给桶、右翼 1:1 缪子 (g−2) 魔幻动量储存环，中心位于 %s，%s，%s！");
        pair("command.nucleolab.demo_sans_1to1", "Walkable 1:1 11×7×11 Cold-Neutron SANS & ⁵⁸Ni Supermirror Diffractometer built at %s, %s, %s!", "1:1（11×7×11）冷中子小角衍射与 ⁵⁸Ni 超镜束线已建于 %s，%s，%s！");
        pair("command.nucleolab.demo_ucn_1to1", "Walkable 1:1 9×9×9 Ultracold Neutron (UCN) Halbach Magnetic Bottle built at %s, %s, %s!", "1:1（9×9×9）超冷中子哈尔巴赫磁悬浮瓶已建于 %s，%s，%s！");
        pair("command.nucleolab.demo_g2_1to1", "Walkable 1:1 11×9×11 Fermilab Muon (g−2) Magic-Momentum Storage Ring built at %s, %s, %s!", "1:1（11×9×11）缪子 (g−2) 魔幻动量超导储存环已建于 %s，%s，%s！");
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
