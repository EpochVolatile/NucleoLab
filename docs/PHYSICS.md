# Physics and interpretation / 物理模型与适用范围

### 27.14.0 · 补充验收 / Save recovery

读档时，负值或非有限的剂量、风险和计时字段按零恢复。若多个有限剂量率相加溢出，则该组剂量率回退到游戏本底，累计剂量单独读取。恢复值仅供游戏继续运行。无效报告和胶片返回解码错误。药瓶标签中的时间改用字符串显示，衰变计算仍读取原有长整数刻数。建造师转化保留履历，旧实体的工位和随行任务失效。

Invalid negative or non-finite dose, risk and duration fields recover as zero on load. An overflowing rate sum restores the in-game background rates independently of cumulative dose. These defaults are for game continuity. Invalid report and film identifiers produce decoding errors. Vial labels use a string for the displayed tick while decay retains the original long timestamp. Conversion preserves the engineer's career and releases assignments tied to the old entity.

### 27.14.0 · 雪地、虚空和熔岩上的蓝图 / Blueprints in snow, void and lava

准星读数采用固定深色底板。缺件与错件分别用金色和红色外框，内侧再画一道暗线。标记仅在客户端绘制，未更改放置、材料统计或碰撞体积。

The telemetry card has a solid dark backing. Gold and red projection outlines have a second, dark inner edge. These client changes leave placement, inventory and collision rules intact.

### 27.13.0 · 施工清单、拆除与设备混音 / Construction, dismantling and sound

在 16 格内按距离选择连续运转的设备音。变电站和汽轮机各最多三路，每类 n 路平分该类线性目标增益。音量渐变仍由客户端处理，发电量和转速模拟保持原样。

The nearest three substations and three turbines share two separate gain budgets. The client fades each loop towards its target. Audio controls never alter energy output.

### 27.12.0 · 长期模拟、存档回读与体征同步 / Long runs, recovery and monitor traffic

气候累计电量和病程序号达到 long 上限后保持上限。气候和房间读档分别最多接受 4,096 条局地记录。体征按原频率采样，有变化时发送，静止时每 200 刻刷新一次。模拟中的病程与环境读数仅用于游戏。

Energy counters and episode numbers saturate at the long limit. Monitor sampling stays independent of network traffic. Unchanged readings refresh every ten seconds at 20 TPS.

### 27.11.0 · 跨维度测井与设备菜单 / Survey bounds and menu lifetime

岩层柱按当前维度的建造高度取样。超出测井列的读数回退为岩石，超出世界的矿点查询返回空。测井结果是打开界面时的快照。重建同坐标钻机须重新打开菜单。

Logging samples the build range of the current dimension. A new rig at the same coordinates requires a new snapshot. Reading a column never extracts ore.

### 27.10.0 · 新手施工节奏与跨代存档 / Starter construction and save migration

一级建造师在 32–1,199 FE 档的常规施工间隔由 8 刻改为 7 刻。30 块面板仍消耗 960 FE。轻症下间隔为 14 刻。医疗停工和避险停工均不扣电。这些参数仅用于游戏节奏。

A first-grade engineer takes seven ticks per volley on starter power. The cost remains 32 FE per panel. Medical and shelter stops draw no construction power.

### 27.9.0 · 仪器权限与联机读数 / Instrument access and telemetry

遥测每四刻最多请求一次，读数保留十六刻。拆换主机后，旧读数立即失效。显示计时不会推进物理模拟。教学设备的 FE 是游戏单位。

Telemetry requests are spaced by four ticks. Readings expire after sixteen ticks or on instrument replacement. Display timing does not advance the simulation.

### 27.8.0 · 读数与动画 / Readings and motion

区域监测仪显示剂量率，单位为 µSv/h。探头槽为空时仍展示教学场读数，只有装入探头才评价其耐受状态。控制室缩略卡与展开读数遵循同一量纲，不能把剂量率当成累计剂量。演示用的轨道晶体转台每 140 个游戏刻转一圈。星图动画按独立相角推进。两者都支持帧间插值，均不改变设备进度。

The crystal carriage and the sky display run on separate visual clocks. One revolution per 140 ticks is an animation choice. Power, growth, assay and transfer stay on server time. The machine volume slider multiplies the requested gain before distance attenuation. Mixer measurements in dBFS describe the recorded signal relative to digital full scale. They do not represent sound pressure at the listener.

### 27.7.0 · 现场测量 / Field measurements

寻矿仪的三轴分量描述游戏矿脉场随位置变化的趋势。对称矿体可以让方向相消，同时提高计数。半导体探头的近距矿物名称来自视线命中的裸露矿石，不能推断岩层背后成分。气体探头复用玩家所在位置的剂量率。三个通道均为教学简化。航天锗与区熔锗在四探针实验中采用相同的参考电阻率，数值不代表真实样品验收标准。表征台电阻率用 Ω·cm，剂量计累计量用 µSv，监测站剂量率用 µSv/h。数据卡按报告类型解释字段，仅在能谱场景使用峰位与能量分辨率。

The secondary field probe does not certify the main meter. The SPECT exercise uses a separate imaging tracer to illustrate a comparison with an astatine-211 therapy reference. No therapeutic vial substitutes for an imaging tracer in that exercise. The game gives no clinical dose recommendations. Fuel-column crafting counts represent gameplay inventory units.

### 27.6.0 · 输电与排盐 / Transmission and salt drainage

The long-distance circuit still pays its existing line loss. The short trunk passes only the unused part of a turbine payment. An open segment breaks the circuit. No cached FE is re-labelled as fresh generation. Trunk length and the supply receipt are gameplay rules.

熔盐堆演示采用新的初始控制量。测试从冷态起算，每步 0.25 游戏模拟秒，共 7,200 步。原来的设定在预热阶段触发自动排盐。新预设能持续运行，手动排盐与过热联锁仍然有效。控制量、FE 与模拟温度均属游戏参数，不是工程运行数据。

### 27.5.0 · 矿道照明与通风 / Mine lighting and ventilation

护送的 1,200 刻是游戏中的中断宽限期。主手持对应委派板、授权有效且距离不超过 32 格时，步行引导会续期。这个数值不代表病程或现实转运时限。

火把的四档亮度与默认 12,000 游戏刻燃期属于玩法参数。点燃时由客户端引用原版模型。燃尽的灯芯仍占用原有支点。通风路径允许穿过普通火把、野外火把和红石粉，其他阻挡仍按原有规则判断。寻矿罗盘只检索已加载的天然矿点。96 格为游戏查询范围，不代表探测器物理量程。

The duct check models connectivity, without fluid dynamics. Readings and compressed burn times serve classroom gameplay only.

### 27.4.0 · 团队与工业分工 / Shared research and industrial roles

团队记录取并集。按学校实践、实验、核心核素、答对的问题、救治、工程、演练等级、馆藏、校准与工艺记录分别去重。实验分项可由不同成员完成。成员离开不扣除已经完成的团队成果，个人记录不吸收其他人的分项。游戏荣誉不兑换为辐射安全资质。

- 教学池堆换热先折算为原模拟发电量的 90%，再按 600 FE/t 封顶。主力水堆获得 1.35 倍 FE 换算，安全展区另有 1.08 倍。两个系数都不改变模拟热功率、温度、物理热效率或联锁。变电站仅传播有来源的近期供电记录，通用 FE 和抽屉不发放主力认证。24 格居民区边界仅用于游戏评级。
- [GIF 的高温堆介绍](https://www.gen-4.org/generation-iv-criteria-and-technologies/very-high-temperature-reactor-vhtr)与[布鲁斯电力的医用同位素项目](https://www.brucepower.com/isotopes-and-medical-innovation/)提供工艺分工背景。模拟出口温度用 K，工业加速门槛 850 °C 对应 1123.15 K。高温制氢、重水堆生产和快堆回收是简化的游戏路线。青金石与石英只是游戏代币，兑换产物、进度、产率和配方均不代表真实靶材或工厂能力。
- 安全展区增加单位模拟工况的 FE。核医展区使热室回收率乘 1.12，最高 100%。分析仪内指定医用样品每次储存更新按 90% 游戏时长推进，临床药瓶仍依据原批次时间和质控状态判定。仪器复核只影响勘探、能谱和估读，个人剂量、安全联锁与真实半衰期数据不变。

Shared progress is a union of earned records. All FE factors, the residential radius, the two-target reward and the 72,000-tick inspection period are game settings. They carry no real-world certification or siting meaning. Process heat uses simulated outlet temperature. Clinical lots keep their original timestamps and release requirements.

### 27.3.0 · Asteria / 星海核舟

The models in `com.nucleolab.physics.orbital` use SI units with 20 game ticks per model second. **This station is an original game design.** The bridge at Overworld Y ≥ 180, and the End dimension, select an orbital lesson. Neither criterion produces free fall in nature. [NASA Glenn explains microgravity in terms of free fall](https://www.nasa.gov/centers-and-facilities/glenn/what-is-microgravity/). The windows, berth, deck and instrument scale target the 1.8-block player. Asteria occupies 77 × 73 × 18 blocks across, along and up. For context, NASA quotes [109 m across the ISS arrays and 51 m along the modules](https://www.nasa.gov/reference/international-space-station/).

**Power and transport.** The 26.4 outpost keeps its 10 kWe rating. [NASA describes a 1 kW test and 10 kW electric scaling goal for Kilopower](https://ntrs.nasa.gov/api/citations/20200001622/downloads/20200001622.pdf#page=58). Asteria borrows the heat-pipe motif. The separate 1 MWth design exercise, 25% conversion, 250 kWe ceiling and reduced heat capacity of 36 kJ/K are game choices. One FE/t corresponds to 500 W on this bus. The drawer holds 24,000 FE. A fuel element adds 240,000 FE of electricity credit. Hotel load is 24 FE/t and the pair of thrusters adds 28 FE/t during a burn. The generating set throttles to meet load and available storage. If stored plus newly generated energy is insufficient, neither a science step nor a partial propellant debit is committed.

- `HeatLoop` calls `RadiantBus.exchange` for net grey-body radiation. With σ = 5.670374419 × 10⁻⁸ W m⁻² K⁻⁴, ε = 0.88 and 448 two-sided panels of one square metre per side, the heat loss in watts is `εσA(T⁴ − Tₛ⁴) + hA(T − Tₛ)`. The sign reverses below the sink temperature. The teaching pairs (Tₛ in K, h in W m⁻² K⁻¹) are (290, 9) for air, (235, 0) for high orbit and (55, 0) for deep space. See [NASA on spacecraft thermal control](https://www.nasa.gov/smallsat-institute/sst-soa/thermal-control/) for the distinction between internal conduction and exchange with the exterior.
- Each 50 ms step uses `C ΔT / Δt = Pthermal − Pelectric + Pload − Pbeam − Ploss`. Work in the cabin and laboratory returns as heat. Electrical energy in the drawer stays stored or leaves via a docked rover. The ion beam carries kinetic energy out. The temperature limit is 450 K, with reset at or below 420 K. A missing panel or an obstructed upper/lower face trips the physical station on inspection, even at a low indicated temperature. The half-wing comparison in the offline lab separately integrates an interrupted case and a hypothetical continued load. The model omits decay heat, orbital eclipse geometry, plume interception, pressure boundaries and view factors beyond the adjacent cells.
- `StationKeeping` uses a single [NEXT PM1 test point](https://ntrs.nasa.gov/archive/nasa/casi.ntrs.nasa.gov/20080012739.pdf) per engine, 237 mN at 6.9 kW and 4,190 s specific impulse. The two parallel beams give 0.474 N. Using standard gravity 9.80665 m/s², equivalent flow is `F/(Isp g₀)` and ideal beam power is `F Isp g₀/2`. A burn lasts 4 s every 30 s on the game clock. Subtract successive rounded cumulative microgram totals to avoid drift. One burn costs 46,143 μg. A game bottle contributes 1 g of metered propellant. It reuses the existing xenon item without specifying a flight isotope supply. The assumed mass is 108 t. The displayed integrated impulse per mass is distinct from the small speed deviation after cancelling a constant teaching disturbance. There is no propagation of orbital elements. While the station is switched off and loaded, the radiator continues to exchange heat. Idle persistence stops within 0.001 K of the model sink.

**Growth and spectroscopy.** A rotating laboratory would need `a = r(2π rpm/60)²` at the rim. At 20 m and 2 rpm this is 0.08946 g. Projected lights show the rotation above a fixed walkable gallery. The axial furnace uses a residual 10⁻⁶ g. [NASA's materials overview](https://www.nasa.gov/missions/station/applications-within-reach/) describes reduced buoyancy-driven transport. Crystal quality also depends on vibration, interfaces, temperature gradients and the material. The game index `0.12 + 180√(a/g₀) + 48j²` assigns jitter j = 0.55 during propulsion, 0.20 during the 24 settling ticks, 0.028 while coasting and 0.005 for an isolated display specimen while coasting. An index below 0.5 earns the highest visual grade. The animation transmits 16 growth levels and holds position during a burn. No measured defect density or zero-defect manufacturing guarantee follows from the score.

| Teaching comparison | Ground | Flight | Same conditions |
| --- | ---: | ---: | --- |
| LYSO:Ce light yield, photons/MeV | 32,000 | 37,120 | Ideal optical finish, bialkali PMT |
| NaI(Tl) light yield, photons/MeV | 38,000 | 42,560 | Dry, sealed, same readout |
| LYSO:Ce FWHM at 662 keV | 8.0833% | 6.1669% | Same response model |
| NaI(Tl) FWHM at 662 keV | 6.6175% | 5.3392% | Same response model |
| HPGe width near 662 keV | 1.2873 keV | 1.1361 keV | 77.4 K biased Dewar |
| HPGe width near 186 keV | 0.8934 keV | 0.6572 keV | Same cold head fixture |

The ground values draw on [LYSO literature](https://link.springer.com/article/10.1140/epjs/s11734-026-02347-2) and the [NaI(Tl) data sheet](https://luxiumsolutions.com/radiation-detection-scintillators/crystal-scintillators/naitl-scintillation-crystals). Flight yield factors (1.16 and 1.12), intrinsic width factors (0.72 and 0.76) and the selected JFET noise term (0.31 instead of 0.68 keV) are balancing parameters. The hygroscopic raw NaI(Tl) returns in its dry ampoule. Cutting it opens the tube. The glovebox still needs a real window seal. Germanium directly collects charge. Only its electronics term changes, with Fano statistics, thermal leakage, vibration, vacuum and bias interlocks retained. A single observed line and the guide's identification exercise cannot establish that two nearby lines are fully resolved.

**Two observations per watch.** [Atmospheric absorption](https://heasarc.gsfc.nasa.gov/docs/cgro/epo/vu/overview/whatare/whatare.html) motivates the station's direct gamma measurements. Ground observatories can still detect secondary showers. [Fermi GBM](https://fermi.gsfc.nasa.gov/science/instruments/gbm.html) motivates time-resolved observations. Six synthetic opposing count channels give a difference vector from which the game derives right ascension and declination. The light curve is a separate synthetic time series of 64 bins (16 ms or 512 ms), split into soft and hard net counts. The displayed hardness is hard divided by soft. The [Fermi catalog](https://heasarc.gsfc.nasa.gov/w3browse/fermi/fermigbrst.html) defines T90 using the 5% and 95% accumulated fluence times. Our classroom proxy interpolates those percentiles in cumulative net counts, taking the rate within each bin as constant. The flight time of the Minecraft station and the event clock are independent.

Following the [AMS detector principles](https://www.ams02.space/detector), a separate candidate must be incoming, positive in signed rigidity and lepton-like in both the shower and transition-radiation channels. Under the exercise's perpendicular-track assumption `ρ[m] = |R[GV]|/(0.299792458 B[T])` with B = 0.14 T. The atlas plots the signed displacement `x²/(ρ + √(ρ² − x²))` from the initial tangent, using the charge sign. Eight readouts cover x = 0 to 1.4 m, with transverse displacement enlarged 30 times. Together the four selection conditions uniquely select one of four generated tracks. The positron is the antiparticle of the electron. The museum records two observations in the existing photon and electron categories. A shared watch does not establish a common astrophysical origin. All events, backgrounds and diagrams are synthetic.

**中文摘要。** 高度是游戏场景开关。失重来自自由落体，环廊指示灯表现假想旋转，中轴炉按低扰动条件计时。热管舱的 1 MW 是教学热功率，最大电功率 250 kW。完整双翼提供 896 m² 交换面，真空不计外部空气对流。断电不阻止辐射散热。毛坯、仪器收益、扰动和温度阈值均为教学设定。表中闪烁体为相对半高宽，锗探头为绝对半高宽。星图可重放合成事件，读数用净计数近似累积注量，正电子候选与伽马暴独立。

### 27.2.0 · 飞秒之光 / Inside the pulse

**What is being represented.** The hall uses a SHINE FEL-III design option. [The superconducting undulator study](https://www.frontiersin.org/journals/physics/articles/10.3389/fphy.2023.1172368/full) specifies a 16 mm period, 4 m segments and a 10–25 keV goal. The [IPAC cryomodule paper](https://proceedings.jacow.org/ipac2024/pdf/WEPS42.pdf#page=1) describes about 75 modules for an 8 GeV beam and eight 1.3 GHz cavities in a standard module. The [SRF report](https://proceedings.jacow.org/srf2023/talks/moixa01_talk.pdf#page=4) discusses 2 K performance. These are design references. The [Shanghai first-light report](https://stcsm.sh.gov.cn/xwzx/mtjj/20261026/72e6709b750e4dddbc7e6c0e507d9271.html) describes another operating point, 4 GeV with 55 mm periods.

**取舍。** 一米一格，束轴距走道 1.5 米，主控和光学件可伸手操作。三串各八个九单元腔代表全长超导直线加速器，冷却后折算为 75 个等效模组。12 段各 4 米，段间留出连接件。模型每格显示四对放大的交错极，物理内核始终用 16 毫米周期。圆顶、支撑、光路色彩及检测屏均为可进入的教学剖面。没有模拟真实场址的全长、束流屏蔽或安全许可。

**Energy and gain.** `physics.xfel.FreeElectronLaser` takes total beam energy in GeV. The RF ramp interpolates from the 0.1 GeV injector to 8 GeV. In game a warm bath inhibits RF. With γ = E/(0.00051099895 GeV), the on-axis planar fundamental is λ = λᵤ(1 + K²/2)/(2γ²). Photon energy in keV is 1239.841984332 divided by λ in pm.

At fixed transverse size the lesson uses an effective Pierce parameter ρ = 0.00046 (8/E) [(I/1500)(K/1.6)²]^(1/3), with current in A. The power gain length is 1.23 λᵤ/(4π√3 ρ). This estimate omits the planar coupling correction and a full 3D beam solution. The power envelope in GW is (E − 0.00051099895) I ρ / [1 + exp(20 − z/Lg)/19]. Early power increases exponentially and reaches 95% of the limiting power at 20 Lg. This smooth educational curve uses the scale discussed in the [LCLS design report, chapter 4](https://www-ssrl.slac.stanford.edu/lcls/cdr/lcls_cdr-ch04.pdf#page=8). It does not predict shot noise, taper performance or measured saturation length.

For a Gaussian pulse of intensity FWHM τ the photon count is Pₚₑₐₖ τ √(π/(4 ln 2)) / Eγ, using watts, seconds and joules. Peak brightness is the peak photon rate divided by (2π σₓ σₓ′)² and multiplied by min(1, 0.001/(2ρ)). The display assumes a round Gaussian phase space with 26 μm rms size and 2 μrad rms divergence, a uniform spectrum of relative width 2ρ, and reports photons s⁻¹ mm⁻² mrad⁻² per 0.1% bandwidth. These parameters are illustrations.

**电影与工艺。** [泵浦探测实验](https://dataanalysis.pages.xfel.eu/techniques-docs/sqs/pump-probe/)按激发与探测的延迟组合多次曝光。游戏以 15 fs 为步长，从 −60 到 +450 fs 各算一次，共 35 帧。负延迟作对照。激发后用有阻尼的位移模式和高斯脉宽平滑生成二维散射点。三个模型的 155、215、105 fs 周期为游戏参数。每个像素的相对强度为 |Σ fⱼ exp(i q·rⱼ)|² / (Σ fⱼ)²，fⱼ 是示意权重，固定角度下 q 随光子能量变化。画面显示强度的四次方根。现场屏幕抽样同一算法，回放从原片重新计算。展柜公开样品轮廓，具体参数与署名留在展签和原片。

图谱使指定自动化工序的 FE 和刻数分别减半，奇数向上取整。游戏治疗评分中的靶区项乘 1.12、正常组织项乘 0.60，质控、适应路径和有效性检查照常。池堆改性包壳把教学燃耗增量变为 0.55 × 0.70 倍，碘氙演化保持不变。改性带材在工作刻把墙端负载减去其八分之一的整数部分，仍需燃料和供电。材料、时间与药效均为玩法数值，不能据此推断实际诊疗效果或设备寿命。

### 27.1.0 · 纵深防御与科学展签 / Defence in depth and specimen records

**用途。** [IAEA SSR-2/1 (Rev. 1)](https://www-pub.iaea.org/MTCD/Publications/PDF/Pub1715web-46541668.pdf#page=38) 讨论不同防护层次。本作把预防、控制和缓解做成有反馈的课堂选择。B、A、S 是游戏的恢复成绩。[INES](https://www-news.iaea.org/InesScale.aspx) 用来沟通核与辐射事件的安全意义，不给操作员授勋。模型不提供真实机组限值、规程、事故后果或排放预测。

**输入和输出。** 每次开始，从在运主机取热功率（MW）、堆芯温度（K）和压力（MPa），从绑定的储热罐取可用份额。仅读一次作为该轮初值。后续联锁复核机组仍在运行、区块已加载、结构完整且操作权限有效。每位玩家独立拥有一份 `physics.safety.Defence.Trial`，不写回控制棒、热量、电量、源项或村民健康。

- 初始热指标 `h = 0.51 + 0.04 tanh(T/1000) + 0.025 tanh(Pth/1000)`，初始压力指标 `p = 1 + 0.02 tanh(pressure/12)`。系数和分母都为游戏量程。曲线所示 100% 是模型参考值。
- 各工况先求归一化冷热不平衡量 `b` 和压力目标 `q`，再取 `h' = clamp(h + 0.20 b − 0.14 (h−0.54), 0.28, 1.8)` 与 `p' = clamp(0.5 (p+q) + 0.07 (h'−0.54), 0.25, 1.95)`。裕度记作 `1 − max(h)`，压力偏差取 `max |p−1|`。超限标记一经出现便留在本局记录中。
- 机理参考 [IAEA 自然循环和非能动余热排出资料](https://www-pub.iaea.org/MTCD/Publications/PDF/TE_1474_web.pdf#page=15)、[安全壳氢气缓解资料](https://www-pub.iaea.org/MTCD/Publications/PDF/TE_1661_Web.pdf#page=89)。泵跳闸时流量趋向剩余循环份额，微漏工况区分库存和散热。PAR 通道减少氢气指标，喷淋只影响蒸汽压力项。
- [氙 135 的暂态响应](https://www.osti.gov/servlets/purl/10144945/#page=61)用两个相对新平衡态的超额量模拟，`I' = 0.69 I`，`X' = 0.68 X + 0.45 I`。负荷受氙负反应性和玩家补偿共同影响，过度补偿会在氙回落时形成峰值。这些是离散回合值，核素表中的半衰期不变。热浪情景参考 [IAEA 冷端适应性研究](https://www-pub.iaea.org/MTCD/Publications/PDF/P1847_web.pdf#page=43)，储热罐只在模拟中接纳多余热负荷。
- 须满足工况目标，并连续两轮达到 `h ≤ 0.70`、`|p−1| ≤ 0.125`。S 级还要求零模拟释放、裕度至少 21%、压力偏差至多 15.5%、控制偏差至多 14.5%，7 轮内恢复（碘坑 11 轮）。热浪额外要求实际调用正余量。超时未恢复不给学分。回合与现实秒数、限值均无换算关系。

**观测来源。** [CERN 标准模型](https://home.cern/science/physics/standard-model/)区分物质粒子和玻色子。质子束只提示价夸克组成，不声称束流里存在自由夸克。带电粒子的弯曲径迹与中微子事例的间接证据分开展示。[SNO 的反应通道](https://sno.phy.queensu.ca/str/SNO-STR-99-007.pdf#page=3)中，中性流总通量不给单味标签。[KM3NeT](https://www.km3net.org/research/detector/) 的游戏记录用水深与符合计数，深海轨迹记作候选。岩芯沿用[奥克洛教学年代](https://www.ncnr.nist.gov/summerschool/ss12/pdf/SS2012_Williams_NeutronProduction.pdf#page=3)。玻璃中的轨迹、天球、中心原子纹章皆为示意，展签才载明游戏仪器给出的数值。

**Scope.** The five isolated exercises start with one operating snapshot in MW, K and MPa. Every later variable is dimensionless. A step represents one decision. These scores have no regulatory standing or mapping to INES. Signed exhibit labels retain game observations, distinct from schematic animation, legacy objects and untimed teaching models.

### 27.0.0 · 核工匠心 / Field engineering

#### 一张图怎样结算

施工炮的回转轴离地 1.25 格。按 1 格约 1 米的场景比例，操作员能从机头上方看见现场。蓝图的原点取图纸最低一层、沿施工方向的前缘。合成物可能包含多个实体方块，例如一套输电塔展成 190 格。回转角和俯仰角来自炮轴到实付格中心的向量。机械限位内的转轴在前后两次读数间插值，光束从当前炮口指向构件。射线和金色脉冲是装配标记，无辐射剂量和伤害。

- `SiteWork` 将 1 个实体格计为 32 FE。缺口的配套格与主件一次安装，双层台阶耗两份建材，空位检查不耗材。每套新装精密主机另计 160 FE 并签发一份证明。没有新增精密主机、但发生实付施工的工单在竣工时校准一次。已有相符格免收，整图无改动时不发证。两座全新铁塔耗费 `380 × 32 + 2 × 160 = 12,480 FE`。
- 设资质为 `g = 1…3`，按储能低于 1,200、1,200 至不足 12,000、至少 12,000 FE 取供能档 `b = 1, 2, 3`。正常工况的批次间隔为 `11 − g − 2b` 刻，每批目标为 `g × b` 格。成套件不拆批，整套负担不起就等待补电。早期症状使间隔翻倍，康复随访期每批增加 `b` 格。材料费和校准费不随速度改变。FE 和节拍均为游戏设定。
- 每张独立图纸首次实付竣工计 `1 + 工程等级` 点。累计 4 点、2 种竣工图和连续安全 2 次取得二级。累计 12 点、至少 2 种二级以上工程以及连续安全 3 次取得三级。实际受伤清空连续记录，受伤工单本身不计安全。重复维修只在受伤后的复核期间恢复安全次数，不再发经验。
- 村民沿用 24.2 的房间氡读数、PM₂.₅ 和辐射场。每次环境采样推进 5 个游戏秒，临床计时器在 3,600 和 10,800 秒处分段，疗后随访为 600 秒。岗位预警参考模拟场读数 25 µSv/h 与 8 格内可见的敌对生物。工单暂停和转诊时点都是教学规则。没有从玩家游戏时长推算人群患病概率，也不能用来作医疗决策或现场操作依据。

#### 混合核素与发电机余量

同一枚 RTG 芯块可能同时含有几千份母体和不足万亿分之一份的子体。浮点加法会受顺序影响。解码后按核素编号排序再求总量，使相同存档在不同 Java 进程中按同一顺序计算剩余份额。保留每个核素原值、旧的小数余量和整 FE。The inventory now sums populations in nuclide ID order. The decay model, output units and storage format are unchanged.

#### Interpretation

The model separates paid cells, kit counts and commissioning. An installed part survives unloading and is recognised on resurvey. The energy budget uses 32 FE per new solid cell plus 160 FE for each newly commissioned precision unit, or one commissioning fee for a paid job with no new precision unit. A site with no new cells earns nothing. The beam is a placement indicator. The mast pivots at 1.25 blocks above its base. A completed repair can restore an interrupted safety record without minting experience. The health system uses classroom time and synthetic exposure scores. It makes no clinical or occupational risk predictions.

### 26.6.0 · 澄海号与深海光学阵列 / Sounder and the deep-sea observatory

#### 声呐、水柱和线阵 / Sounding, overburden and coincidence

- **测深。** 在艇下和前方 6 格分别向下查找，最大探测距离 80 格。未加载的水柱不给出水深。用代表声速 `c = 1,500 m/s` 和往返时间 `t = 2d/c` 算回波延时，按毫秒取整。实测种子 42 的 23 格站点显示 31 ms。实际声速还受温度、压力等因素影响。[NOAA 的海洋声传播说明](https://oceanservice.noaa.gov/facts/sound.html)
- **深度与本底。** 水下 μ 子强度随覆盖水层增加而降低。参考 [KM3NeT 概念设计报告图 1-3](https://www.km3net.org/wp-content/uploads/2023/05/KM3NeT_DS_2008_002-CDR.pdf#page=17)。游戏按锚座上的连续水柱高度 `D` 取三只模块的代表深度 `d = D − 4`。`B(d) = (1 + d/12)^(-1.7)` 是无量纲教学曲线，显示为 `round(1000 B)‰`。每 20 刻记 `round(100/(1 + 6B))` 点有效曝光，上限 1,200。深度只改变背景筛选效率，不提高中微子通量。模型没有粒子输运、真实光子计时或方向重建。
- **几何。** 每根线要有两条有权限、已加载、供电足够且结构完整的邻线。三条水平边均为 4–14 格，任意两座锚高差至多 8 格，三角形投影面积至少 6 格²。实际 [ARCA 站点](https://www.km3net.org/research/detector/arca-and-orca-detector/) 在约 3,500 米水深处，单线约 700 米高，光学模块竖直间距约 40 米，线间约 100 米。[技术说明](https://www.km3net.org/wp-content/uploads/2021/03/D9.6-KM3NeT-Panel-activities.pdf#page=3)列出每线 18 个模块、每模块 31 支光电倍增管。游戏缩为锚座加 8 格系缆，3 个光学球和 1 个浮体。真实设施通过[海缆与岸站](https://www.km3net.org/research/research-infrastructure/)连接。微电池、指示灯和环形闪光属于玩法与读数提示。
- **供能。** 每根线沿用原封装批次、起点和半衰期。直接转换型微电池按剩余份额计算输出，达到 0.04 FE/刻才能工作。拔下电池保留已记录曝光。后台不积算，重新加载后按当前游戏时间检查电池。艇上两套发电单元合计每刻最多转移 16 FE，受燃料剩余量及储能空间限制，搁浅停发。参考民用 [RITM-200 双堆配置](https://world-nuclear-news.org/articles/first-reactor-unit-launched-on-chukotka-icebreaker)与 [22220 级船体尺度](https://www.world-nuclear-news.org/articles/nuclear-powered-icebreaker-leningrad-launched)。游戏把工程路线缩进两人工作艇，不把热功率直接换算为 FE。
- **海样。** [国际海底管理局的多金属结核介绍](https://isa.org.jm/exploration-contracts/polymetallic-nodules/)提供了矿物背景。[标准平均海水的氢同位素组成](https://ciaaw.org/pubs/EXER-1984.pdf#page=23)说明海水中有微量氘。海样代表一次调查批次。配方中的稀土、镱靶、重水产额与耗电只用于游戏平衡，水深限制表示采样任务条件。

**English.** One block represents a metre for the echo calculation. The vertical sounder samples beneath the launch and six blocks forward. A 23-block column gives 31 ms for a round trip. The depth curve above is a dimensionless classroom index for the penetrating atmospheric muon background. Greater overburden improves the selection of candidates. The model does not change the incident neutrino flux or reconstruct a direction.

A horizontal triangle needs all three sides between 4 and 14 blocks, a projected area of at least 6 square blocks and at most 8 blocks of elevation difference. A powered, intact string integrates once per second of game time when the other two are loaded and accessible. Exposures stop at 1,200. A stored record can be printed once. The lights indicate power and readout state. The full-size ARCA geometry and shore connection are documented above. Three optical nodes per line, sealed cells, two-seat propulsion, fuel credit and product yields are specific to the game. Deep seawater contains trace deuterium like surface water. The sample stands for a batch, with no claim of a higher natural concentration at depth.

### 26.5.0 · 转动的机房与可听的事件 / Inside a running plant

**轴系 / Rotation.** 服务端给出工况。大型汽轮机取动力岛模拟转速，3,600 rpm 映射到画面 58 rpm，便于观察叶片。小汽轮机沿用实际接收的换热发电量，转鼓取加工扣电状态，排氡扇取红石信号或 FE 预付时段，塔内风扇取散热负荷。后四类显示的是等效转速。压缩后的运动不参与能量结算，不应据此校准真实设备。

For display speed `v` in revolutions per minute, held target `u` and elapsed seconds `dt`, take `Δv=(u−v)(1−exp(−dt/τ))`, then advance by `6(u·dt−τ·Δv)` degrees. An extra shadow pass at the same timestamp adds no angle. A large time gap reinitializes the drive. Display response times are 0.12, 0.30, 0.17 and 0.65 s for turbine, drum, fan and tower. The positive load indicator is `clamp(ceil(16√(FE/reference)),1,16)`. Zero delivery sets it to zero. A redstone signal runs the radon fan directly. Without one, 10 FE buys 20 ticks of operation. These bins and pitch shifts are game indicators.

**水和热 / Water and heat.** [蒸发散热与水量 / DOE](https://www.energy.gov/cmei/femp/best-management-practice-10-cooling-tower-management) · [塔型与可见羽流 / Cooling tower report](https://www.energy.gov/sites/default/files/oeprod/DocumentsandMedia/Cooling_Tower_Report.pdf#page=17). 双曲线自然通风塔通常靠浮力抽风。游戏在雨区上方放置辅助通风机，便于同时演示机械通风。白雾表现微小液滴，强度受散热工况控制。The fan-assisted model deliberately combines two teaching views. The visible cloud represents droplets. It carries no source term. Wind, humidity and plume transport are illustrative.

**计数与声场 / Counts and listening.** 按 [NIST 的泊松分布](https://www.itl.nist.gov/div898/handbook/eda/section3/eda366j.htm) 对独立的 50 ms 游戏窗口逆变换抽样。窗口均值 `λ=0.008+0.59·clamp(ln(1+R)/6,0,1)`，R 为游戏剂量率数值。不同探头的能量响应、效率和死时间各异，无法把这个映射当作实测换算。The mixer permits four simultaneous clicks per tick and limits nearby machinery to six loops. The transformer clip uses a 50 Hz fundamental and a strong 100 Hz component. Profiles, durations and spectra are original synthetic cues.

**哪些线能看见 / Reading an event.** [CERN 对探测器的介绍](https://home.cern/science/experiments/how-detector-works/) 和 [事件重建](https://home.cern/science/physics/12-steps-idea-discovery/) 区分带电径迹、量能器簇和缺失动量。金色虚线帮助定位光子方向，中微子不画直接入射线。云室沿用已采样的水平路径，抬升仅为分开各次曝光。The collider and bubble chamber sketches encode the selected event and last recorded field where applicable. The short trail lifetime, axial displacements, colours, multiplicity and curvature are for recognition. They provide no momentum fit.

### 26.4.0 · 巡迹号驶向浮岛 / Pathfinder among the islands

#### 用同一根燃料做散热实验 / One charge, three environments

在真空里，舱内的热量可以靠固体导热传到外翼。翼面对外通过电磁辐射交换热量。周围环境也在向翼面辐射。两侧温度相等时，发射和吸收相抵，净散热为零。温度用开尔文，不能直接把摄氏温度代入四次方。

The lumped gray-body model in `physics.expedition.RadiantBus` uses `P_net = ε σ A (T⁴ − T_sink⁴)` in watts. An isothermal surface sees a uniform effective background. The exchange can be negative. The controller takes no credit for a blocked face and includes neither convection nor thermal inertia. It checks the immediately adjoining cell, with no ray trace to the horizon.

| 量 / Quantity | 来源与解释 / Meaning |
| --- | --- |
| σ | 5.670374419 × 10⁻⁸ W m⁻² K⁻⁴, rounded [NIST CODATA](https://physics.nist.gov/cgi-bin/cuu/Value?sigma%7Csearch_for=stefan+boltzmann) |
| 10 kWe | [NASA Kilopower 概念研究 / study range](https://ntrs.nasa.gov/archive/nasa/casi.ntrs.nasa.gov/20200001569.pdf) 的上端。游戏圆顶、燃料与尺寸均自拟。The in-game dome and rod are fictional. The 10 kWe setting refers to electrical output. |
| A, ε, T | 20 片双面，每可用面计 1 m²，ε = 0.88，翼温上限 450 K。Game parameters. Effective sinks are 290 K, 395 K and 55 K for Overworld, Nether and End. |
| η | 教学设定 25%。10 kW 电功需排出 30 kW 废热。At a given cooling limit, electrical power is capped at `P_net × η / (1 − η)`. |

每 10 游戏刻先核对结构、区块、权限、抽屉和记录终端耗能。按可排废热、额定功率、余量和接收空间的最小值向下取整。满功率每次 200 FE，实际存入后才扣燃料。每个燃料元件封装 240,000 FE 游戏预算。停机、满仓和卸载期间不积攒待发电量。

One settlement represents 0.5 game seconds at 20 TPS. The local scale is 25 J per game FE on this generator only. Recompute the indicated equilibrium temperature from the integer amount delivered. A paused unit shows no steady temperature. The cockpit display uses dose multipliers of 0.05, 0.18, 0.48 and 0.65 for alpha, beta, gamma and neutrons. These are balance factors, unsuitable for predicting material shielding. The dish, short-range ion lift, exotic samples, depositional rule and paired energy savings are fictional gameplay abstractions. 车辆防护只作用于乘员，不降低同一位置的环境场读数。

### 26.3.0 · 手札 2.0 · 在地面上展开图纸 / Field Notes 2.0 · Draw on the ground

投影按原始方块坐标施工。宽、深、高按实体外包格数显示，游戏约定 1 格对应 1 m。净空层有单独的切片和错放检查。教学池堆需要 27 个实体格，池面上方的一格必须留空。进度只统计目标实体格，分母不含净空。未加载或世界范围外的格子不作通过判定。

区分几何和成本。FLASH 的 19 个单元由 1 个套件生成。每个水源格按一份水计，空桶可重复取水。已有形状的弧段按轮廓和朝向抵扣。图纸不发放材料，不填充能量，也不替代主控、屏蔽、冷却或临床联锁。

A metre is the game grid convention. Displayed extents describe the build, including its service structure. Each drawing retains its documented scale. Clearance participates in validation but never inflates progress. The material bill counts placement units. A completed geometry check does not certify operation or real-world suitability.

### 26.2.0 · 等村口那盏灯亮起来 / When the lamps come on

每座主世界村校以讲台为球心，服务半径 16 格。每 40 个游戏刻检查一次居民、已接管的全部锅炉与本地煤电、讲台和居民及锅炉所在区块的颗粒物指标、世界气候、供电的排氡风机或有会诊记录的校医站、已经付费且可追溯的照明。启用气候模拟时要求世界浓度小于 380 游戏 ppm、局地颗粒物游戏指标不超过 5。停炉后按现有 `PM(t)=PM(0) exp(−t/2400)` 消散。称号与指数均为游戏机制，不代表真实零排放认证或空气质量标准。

一次完整巡查通过记 1 分，未通过扣 2 分。范围 0–30。晋级阈值为 6、30，降级条件为低于 20、归零。缺服务立即停发福利。区块不全暂停，重载后最多留 80 刻核对服务。以游戏刻为准，睡觉跳日不补积分。路灯每次预付 40 FE 供 40 刻，只有已核验的连续服务段有效。混入来源不明的电时，对已有余额保守处理，之后核验的新电按实际扣款恢复，匿名 FE 可继续供普通灯。

`TownEvolution` is a classroom scoring rule. A working demonstration village or science town grants a 12% or 25% chance to approve an eligible open-air crop event. A successful full-scale MED delivery to a school within 64 blocks refreshes 24,000 game ticks of irrigation and adds 5 percentage points. Use the greater of the local and global recovery effects. Neighbouring schools never stack. These probabilities describe event decisions, not measured yield gains.

### 26.1.0 · 跨过山谷的电 / Across the valley

**电能账 / Electrical balance**　`Transmission` 取功率因数为 1 的等效回路。每 10 个游戏刻结算一次，1 FE 在本模块按 1 kJ 计，1 刻代表 1 模型秒。P 是线侧功率，I = P/V，电阻损失为 I²R，线路等效电阻 R = 0.005 Ω/m × 弧长。10 kV 模式在送、受两端各乘 0.995。400 V 旁路不计变压损耗。显示的百分数包含变压损耗和电阻损耗，不包含 FE 整数舍入。原有池堆的热功率与 FE 换算仍由 `HeatCycle` 定义。[OpenStax 的变压器说明](https://openstax.org/books/university-physics-volume-2/pages/15-6-transformers)给出了提高电压降低电流和线路损耗的基本关系。

七条线用六根相线和一根架空地线表现。多点分流按所有负载位于线路末端的保守情形估算，长度为沿塔心地面投影和高差求出的各档弧长之和。先限制线侧压降比例到 45% 以下或等于 45%，再求满足需求的最小整笔送出量。输入每轮上限 10,240 FE，输出向下取整。各负载先均分、轮换取余，剩余才供储热。95%–99% 是全额送出的设计范围。小额需求有舍入差，低压旁路还会限流。

**导线 / Conductors**　对水平档距 D、归一化距离 u，弧垂 f = D² / 960，y(u) = (1−u)y₀ + uy₁ − 4fu(1−u)。36 格一跨时，跨中低于两端连线 1.35 格。该式取[威斯康星大学 PSERC 弧垂研究，第 5 章](https://documents.pserc.wisc.edu/documents/publications/papers/2000_general_publications/Instrumentation%20And%20Measurement_Ph.D.-dissertation_April-2001.pdf#page=99)中小弧垂近似的抛物线形式。曲率已为可读性调整。线长分 64 段计算，每根导线沿 192 个间隔采样占用格，客户端用共享端面的 32 段网格绘制。几何模型不含风、覆冰、材料拉力和温度变形。靠近带电瓷瓶的提示只作游戏反馈。

**储热 / Sensible heat**　`SensibleHeat` 采用固定盐总量和冷热互补液位。m = 12,000 kg，cₚ = 1,500 J/(kg·K)，冷端 290 °C，热端 565 °C，Qₘₐₓ = mcₚΔT = 4,950 MJ。热盐份额为 Q/Qₘₐₓ，表盘显示全库存等效均温。每消费 1 FE 增加 960 J，回供 1 FE 扣除 2,500 J。每轮最多吸收 5,120 FE 或放出 2,560 FE。每 10 个加载刻保温后，热量取 Q exp(−10/120000) 的整数下界。停机与失电可以由已存热量补给，库存耗尽或需求超限时会掉电。冷热两罐间转移的原理参照[美国能源部双罐储热说明](https://www.energy.gov/cmei/systems/thermal-storage-system-concentrating-solar-thermal-power-basics)。

The two-terminal equivalent applies I²R at unity power factor before rounding a single dispatch down. A shared line treats all loads as remote. The meter includes both transformers in high-voltage mode. The 400 V bypass can saturate well below the available input. The two salt columns share one inventory. The indicated temperature is the inventory mean. Charge and return cannot occur in the same ten-tick period. FE conversions, conductor resistance, curvature, tower dimensions, warning radius, salt parameters and decay time are game values. None specify actual operating limits or clearance distances.

### 26.0.1 · 实验室交接班 / Handing over the lab

GIF 与仪控园区逐刻排程。大型图纸的绘制动作分开运行，每次合图最多处理 2,048 个位置，每 128 个位置检查一次剩余时间。此处是模拟调度预算，独立于实际方块写入上限。

一台排氡风机一次预付 10 FE，覆盖以当前 `gameTime` 为起点的 20 个游戏刻，截止刻不计入。`fanUntil` 保存绝对截止刻。重启不会重复扣费，区块休眠期间也不会积攒排气次数。旧记录没有截止刻时沿用原有启动行为。FE 是游戏资源，不能直接换算为实际风机的功率或换气量。

药瓶按游戏刻差计算衰变。未来时间戳、差值溢出和非有限活度都不给出可用批次。睡觉与时间指令调整昼夜相位 `dayTime`，不会凭空增加模拟刻。核能区块锚的离线宽限按现实时间计算。

GIF and I&C campus drawings run on separate ticks. Each merge pass visits up to 2,048 positions and checks the time budget every 128 positions. Placement has its own limit.

A fan prepays 10 FE for the half-open interval of 20 game ticks beginning at purchase. A saved expiry survives restarts. No ventilation is banked during chunk sleep. Old records start without a prepaid interval. These are gameplay units. Vial aging uses elapsed game ticks and rejects impossible intervals and non-finite activity. Bed skips and time commands change the solar clock. The anchor's offline grace period uses wall time.

### 26.0.0 · 时间与能量的账本 / Time and energy accounting

FE、工序时间和区块锚功率是游戏平衡参数。批次总耗能 E 在 T 刻内分摊，第 k 刻扣除 ⌊(k+1)E/T⌋ − ⌊kE/T⌋，从 k=0 开始，合计恰为 E。地浸和制氢的水以 mB 结算。供电记录与清洁能源归因分开，外部输入 FE 本身不能证明零碳来源。邻接区块缺失时保留已完成结果，恢复显示不会重复曝光或重算批次。

辐射场沿用各分量的屏蔽模型。每次测量按近邻限制参与计算的辐射源数量，默认上限 256。超限场景可能低估剂量，尤其是远处有强源时。该限制仅控制游戏负载。设备以游戏刻运行，科研团队离线宽限按现实时间，修改昼夜不会替代这两套时钟。

FE prices, process durations and chunk upkeep are game parameters. Integer differences of cumulative costs avoid rounding drift. Imported FE carries no evidence of its origin. Suspending a partial structure preserves its results without replay. The configurable nearest-source cap may undercount a dense field, especially when distant sources are stronger. It is a gameplay approximation. Offline grace uses wall-clock time and is independent of the daylight cycle.

### 24.29.0 · 中子测距与几何参照 / Neutron range and geometric references

影锥台以厘米存储距离，换算为米调用内核。把源强记作 Q（每秒），当 r 用米表示时，直达注量率为 Q / [4π(100r)²]，单位 cm⁻² s⁻¹。从 1.50 m 推到 3.00 m，直达分量降至四分之一。含房间散射的总读数不遵循这个简单比例。房间散射系数、扣除判定和 25 cm 步进为教学值。改变距离、源或地面条件后须重新比对。

The shadow-cone stand sends its distance to the existing pure Java model. Direct fluence scales with inverse distance squared. The room term is separate. The detector travels inside a fixed cover. The 25-block redshift tower marks two centres 22.625 blocks apart. Neither its outside height nor the enlarged classroom sections replace physical constants. See [dimensions and limitations](RELEASE-24.29.0.md).

### 24.28.0 · 光学分区与转运 / Optical partitions and sample handoff

超级神冈内探测器面向水体内部，外探测器的小管及移波板朝外，主要识别穿过边界的粒子。JUNO 与 Borexino 的同心轮廓和支承杆只表达相对位置，采样数量不进入效率或能谱计算。样品转运通过原有物品槽，保留晶体缺陷和表面状态。仅加工、装配或原有老化规则改变样品数据。

The outer veto and the inner light collection surfaces face different volumes. Display tube counts and cutaway apertures have no effect on detector resolution. Sample transfer preserves the original component data. See [instrument dimensions](RELEASE-24.28.0.md).

### 24.27.0 · 加热与隔离 / Auxiliary heating

单电荷负离子束的理想功率 P = |UI|。电压用 MV、电流用 A 时，结果为 MW。教学对照固定 40 A、50% 中性化，1.0 与 0.5 MV 对应中性束 20 和 10 MW。其余离子功率记入收集器。此模型忽略束流散射、再电离和传输损耗。[RFX 试验线](https://www.igi.cnr.it/en/research/negative-ion-neutral-beam-injection/mitica/)和 [ITER 加热系统](https://www.iter.org/machine/supporting-systems/external-heating-systems)给出的每束 16.5 MW 是等离子体入口的设计目标。

The cold bare helium-3 gyrofrequency is f = 2eB/(2πm). The [NIST helion mass](https://physics.nist.gov/cgi-bin/cuu/Value?mh) is 5.0064127862 × 10⁻²⁷ kg. The 5.3 T and 4.2 T examples lie in the 40–55 MHz band. They illustrate resonance only. No coupled power, heating efficiency or real control limits are inferred. [Exhibit references and scale notes](RELEASE-24.27.0.md).

### 24.26.0 · 波荡器共振与束线 / Undulator resonance and beamlines

历史版 FLASH1 的轴上基频满足 λ = λᵤ (1 + K²/2) / (2γ²)。取 λᵤ = 27.3 mm、K = 1.23、γ = E / (0.51099895 MeV)，E 表示电子总能量。光子能量为 1239.84198433 eV·nm 除以波长。1000 MeV 对应 6.26049 nm、198.04 eV。界面把公式预览与硬件检查后的读数分开。没有计算高增益放大、激光功率或放疗剂量。

The dedicated HFRS exhibit uses the existing magnetic rigidity calculation for Sn-132. One U-238 sample per successful run is a teaching exchange, not a fragmentation yield. No real detector acceptance is inferred from the LHAASO cutaway. See [primary references and model boundaries](RELEASE-24.26.0.md).

### 24.25.0 · 参观池与应用展台 / Observation pool and power exhibits

水池的 4 × 9 × 8 格源水是展厅尺寸。底层采用同一个 3 × 3 教学网格，沿用已有的反应性、停堆、散热和发电计算。源位置移到池底，发光在水面以下。观察窗、池底、水面、实体堆芯或水源不完整时禁止继续供电。水深不直接换算成屏蔽剂量或真实堆功率。课堂模型、燃料、配方和旧池宽度判定保持原样。

The gallery checks physical source water, the shell, the teaching grid and free surface. It relocates the visual and radiation origins without deriving power or shielding from the display volume. The heat exchanger, turbine and buffer remain live blocks. Bench props, pumps, bridge and transfer cabinet do not provide additional energy or isotope output. See [reference dimensions](RELEASE-24.25.0.md).

### 24.24.0 · 汽机与安全壳 / Turbines and containment

[轴系格数与参考尺寸](RELEASE-24.24.0.md)分别记录。新增汽机级参与结构检查和转动显示。两列汽机使用同一套热功率与发电计算，第二列没有独立电力接口。气冷快堆的发电部分沿用游戏模型。冷端外罩、空心门框和检修平台不改变热力参数。

The rotor count and the visible casings describe the model layout. The sodium plant checks both rows and computes power once. Its additional train has no electrical capability. The gas fast reactor retains an illustrative power cycle. The cutaway hatches and decks do not change accident calculations.

### 24.23.0 · 教学动力岛 / Classroom power islands

[实物尺寸与参观路线](RELEASE-24.23.0.md)分开标注芯区内径、容器外径及外部尺寸。双筒、风冷器、第二转子和外置锅炉展示不同的热力路线。它们不增加装料、发电或冷却能力。仪控柜按完整性、朝向和台位连接原菜单，数据仍由原方块实体提供。

The classroom geometry illustrates heat paths. Display parts add no generation, cooling or fuel capacity. The upper instrument faces use the existing controllers and their readings. No thermodynamic parameters or save records changed.

### 24.22.0 · 园区读数与比例 / Campus readings and scale

[实物参考和比例说明](RELEASE-24.22.0.md)列出月面电源、阱电极和宇宙馆的取舍。结合能展台读取原教学模型的 Q 与质量差，符号按反应前减反应后。房间测点读取连通空气，打开的门允许空气取样穿过。20 游戏秒对应换气模型一小时。测点和面板假设情景各自计算，风机仅改变房间换气。靶盒交接保留物品数据和原质控流程。

The mass display uses the selected classroom reaction and reports Q and the initial minus final mass difference. A room sample follows connected air through open doors. The local fan changes the simulated exchange term. The carrier transfers one existing capsule with its original components. No new activity, dose or decay law is introduced.

### 24.21.0 · 移动治疗头与固定束口 / Mobile head and fixed port

[设备尺寸与来源](RELEASE-24.21.0.md)区分治疗端的外形和游戏疗程。移动电子束推车读取体模或已有病历，BNCT 定位椅与束口采用固定水平轴。空手测量只显示模拟脉冲。游戏脉冲反馈不表示真实剂量、临床有效性或治疗建议。

Geometry checks cover the installed components and orientation. The pulse and capture routes use the existing educational response model. The cart does not compute absorbed dose or prescribe treatment.

### 24.20.0 · 铜线圈与磁镜 / Copper coils and magnetic mirrors

[原型与图纸](RELEASE-24.20.0.md)分别说明 J-TEXT 等离子体半径和真空室剖面，以及 GDT 镜距和主机全长。两端展示不同年代的电极实验。双色绕组、管路和剖口只用于辨识部件。

J-TEXT plasma radii and GDT mirror spacing describe different physical quantities from the model envelopes. Comparing two end-plate experiments in the same hall leaves the simulation and control rules unchanged.

### 24.19.0 · 低温屏、偏滤器与线圈 / Magnetic systems

[设备参考与剖面](RELEASE-24.19.0.md)分开列出 EAST 主机及两层冷屏、MAST-U 真空室与外靶位置、W7-X 低温容器与线圈高度。靶面上的亮色环是示意位置。改变网格精度会改变方块数，物理内核仍使用既有的教学半径、加热设置与排热面积约定。

A segment is a voxelised part of a drawing. Its count is not a measurement of coil turns or cooling power. The cutaway exposes the inner geometry without changing the teaching model.

### 24.11.0 · 探测器与核电子学 / Detector stations

[探头、机架及硅炉的尺寸口径](RELEASE-24.11.0.md)区分敏感体、封装和整机。展示模型放大了电极、芯片、晶体和倍增结构。谱线计算与读出响应沿用原模型，显示尺寸不参与计数或能量分辨率计算。

The silicon furnace uses a full-size envelope. The gas probes, solid-state sensors and GEM cutaways use enlarged internal features. Their rendered sizes do not change the simulated response.

### 24.10.0 · 等离子体装置 / Plasma installations

[原型出处与模型尺寸](RELEASE-24.10.0.md)分别说明 SPI 管束、偏滤器盒体与 Norman 的尺度。碎丸喷散、靶前指示和 FRC 汇合使用演示时间。FRC 两端的转换模块为教学附件。房间和检修架按玩家通行需要布置。

The reference dimensions apply to the named components. The shot clock and visible plasma paths are illustrative. The teaching equations retain their previous units and presets.

### 24.9.0 · 聚变剖面与比例 / Fusion cutaways

[七处装置的尺寸与来源](RELEASE-24.9.0.md)列出可复核的原型尺寸和实测模型外廓。ITER、EAST、J-TEXT、MAST-U 的画面按等离子体大、小半径定位。真空室、磁体与支架各有独立尺度。GDT 的两镜间距不含两端扩张室。Z 机台面示意 36 条支路，中心放电柱为视觉放大。CRAFT 是多个试验系统，样段外接圆直径不能当作平台占地宽度。

The display uses reference radii and cutaway dimensions. Existing teaching equations and presets remain independent of rendering resolution. Access platforms, open sections and exaggerated port thicknesses illustrate the equipment and are unsuitable for engineering calculations.

### 24.8.0 · 聚变装置的尺度 / Plasma and hardware dimensions

SPARC 和 KTX 的 R、a 分别指等离子体主半径与小半径。W7-X 的平均主半径、线圈高度及低温容器直径属于不同的几何量。NIF 标称直径取靶室的参考球面，外侧还要加上壳体及光束口。医用回旋机的厂家数据只用于主机。壳体分段按体素生成，测量主机时不计外接配管。体素分辨率是显示精度，不能用来推断实际线圈厚度、材料用量或屏蔽能力。详见[24.8.0 尺寸与简化](RELEASE-24.8.0.md)。

These dimensions locate the display meshes and the visible plasma. The pre-existing teaching model still determines plasma performance, heat exhaust, pulses and isotope yield. A finer voxel mesh does not give extra heat removal. NIF uses 48 visual groups for 192 beams. The cutaways show internal parts and cannot serve as engineering or shielding specifications.

### 24.7.0 · 轨道和机械外廓 / Orbits and envelopes

HEPS 用设计周长除以 2π 后取整，游戏中心线半径 217 格。μ 子环用 7.112 m 作为理想轨道半径，以双像素采样磁轭截面。检验对象是轨道周围的狭缝，不能从磁体外径反推束流半径。氙舱的筒壁、外法兰和观察剖口分别处理。详见[尺寸来源与教学简化](RELEASE-24.7.0.md)。

Ring radii describe the orbit. Vacuum vessel dimensions describe the shell. The cutaway, supports, calorimeter spacing on the grid, sample rooms and steam plant illustrate scale and access. Display geometry does not change beam dynamics, thrust, heat, emissions or energy conversion.

### 24.6.0 · 检查床与等中心 / Patient positioning

以 1 格为 1 m，普通站立玩家高 1.8 m。MRI 名义孔径取 11/16 m，PET/CT 取 12/16 m，扫描床垫上表面距完成地面 13/16 m。孔径指中心截面，像素台阶、内衬、头枕和床板会缩小可用截面。SPECT 以 8 × 6 像素表达有效视野，探头壳体更大。质子机架的治疗层抬高 5 格，床面和机架轴线按同一个局部地面定位。详见[尺寸依据与近似](RELEASE-24.6.0.md)。

The table height and travel stops are gameplay choices. The two SPECT views and the PET table positions are discrete states. Neither the clearances nor the indicated motion constitute a clinical installation or safety specification.

### 24.5.0 · 装配部件与尺度 / Component scale

以 1 格约 1 m、站立玩家高 1.8 格为视觉参照。MRI 模块中央横向净宽 11/16 格，约 69 cm，取形参考 [MAGNETOM Vida 的 70 cm 孔径](https://www.siemens-healthineers.com/en-us/magnetic-resonance-imaging/3t-mri-scanner/magnetom-vida)。像素阶梯孔的竖向净高为 10/16 格。人物不能直立穿过该孔。其余取舍见[设备表](RELEASE-24.5.0.md)。

Shells, windings, sample holders and wellheads define visible surfaces and player interaction. Field strength, detection efficiency, shielding and processing rates continue to use the existing simulation models.

### 24.4.1 · 设备上部的几何范围 / Upper equipment geometry

对高度超过 1 格的 13 种设备，以上层方格与原模型盒体的交集作为上部选取和碰撞范围。上部只转发操作。库存、能量、辐射源与物理计算仍归下部主机。The upper cell uses the original body clipped to its own block. It introduces no second inventory, energy store, radiation source or simulation tick.

<a id="audit-244"></a>
## 24.4.0 公式与量纲索引 / Physics map

先查[纯 Java 源码](../src/main/java/com/nucleolab/physics)，再查[对应测试](../src/test/java/com/nucleolab/physics)。下表覆盖 32 个子包。后文按历次版本保留模型的演变过程，早期条目中的核素总数和关卡数只适用于当时版本。游戏中的诊断、放行、康复和设备联锁均用于教学，不提供个人医疗建议或工程许可。

| 子包 | 可核对的关系和单位 | 需要单独解释的游戏量 |
|---|---|---|
| nuclide · radiation · apps | λ = ln 2 / T，A = λN，Bq 为 s⁻¹。剂量率 µSv/h 乘秒数再除以 3600 得 µSv | 样品库存用游戏秒。点源近场用 1/(1+r²) 正则化，沿体素累积光学厚度。通道系数、洗脱和热电产出是示例 |
| reactor · plant · advancedeng | 中子增殖、温度反馈、碘氙母女链、传热和循环功率分别看 k、K、s 和 MW | 控制棒行程、事故时间、燃耗与冷却进度缩时。停堆后氙浓度可以先升后降。湿贮余热每 5 游戏秒减半，干置不计冷却进度 |
| fusion · fusionlab · engfrontier · centennial · civ22 | [劳森三乘积](https://www.iter.org/node/20687/lawsons-magic-formula)用密度、温度和能量约束时间，燃料曲线在各自最优温度达最低要求 | 燃料反应率拟合、磁体脉冲限制、氚周转、热流和发电量各有独立尺度 |
| detector · ic · advanced · metrology | 光子能量 keV，计数率 s⁻¹，活度 Bq 或 MBq，电流 pA。康普顿边与背散射能量之和为入射能量。符合计数要先校正死时间与偶然符合 | 增益、光收集、阈值与井室刻度为仪器示例。无源时四种活度测量均不合格，零读数不代表完成校准 |
| accelerator · medicine · oncology · quantumbio · applied | 物理衰变和生物清除分别计时。质子能量 MeV、射程 cm、吸收剂量 Gy、室内氡浓度 Bq/m³ 不能混用 | 成像对比度、病灶事件、处方匹配、FLASH 脉冲和康复进度是教学情景 |
| climate · field · megascience | 浓度 ppm、强迫 W/m²、储存环能量 GeV、周长 m、发射度 pm·rad。见[矿脉到并网](#field-243) | FE 与 kWh 换算、天气阈值、计数窗、化工产率、育种概率和泄漏指标只用于比较关卡 |
| particle · collider · precision · quantum | 磁刚度、动量、质荷比、寿命与自旋进动 | 屏幕轨迹、触发数、采样时长、事件抽取与图鉴解锁均缩放 |
| history · nobel · grand20 · cosmos · frontier | 相对频移、振荡与衰变、能量和质量收支、巨构参考尺寸 | 岩芯分档、可见气泡数、天体事件频率、推进任务时长和建筑外壳取整服务展示 |

### 可复核的量级

- **气候**　[IPCC AR5 WGIII 附录 III 表 A.III.2](https://www.ipcc.ch/site/assets/uploads/2018/02/ipcc_wg3_ar5_annex-iii.pdf#page=7)中煤电与核电的生命周期排放中位数分别为 820 和 12 g CO₂e/kWh，同电量比值约 68.3。核电在游戏中仍有生命周期记账。模型用[对数近似](https://www.ipcc.ch/site/assets/uploads/2018/07/WGI_AR5.Chap_.8_SM.pdf#page=16) ΔF = 5.35 ln(C/C₀)，浓度翻倍约增加 3.71 W/m²。局部烧煤、树木与 DAC 对 ppm 的改变按游戏世界压缩。
- **通风**　总源项 S 包括室内释放和换气带入的室外氡，单位为 Bq·m⁻³·h⁻¹。令 k 为衰变常数与换气率之和，C(t) = C(0) exp(−kt) + S[1−exp(−kt)]/k。用 expm1 保留短时间步的增量。[WHO 住宅氡参考水平](https://www.who.int/news-room/fact-sheets/detail/radon-and-health)为年均 100 Bq/m³。游戏用它触发提示，单次低值不能证明现实环境安全。
- **核药**　瓶内只按物理半衰期衰减。摄取后的独立指数清除满足 1/T_eff = 1/T_phys + 1/T_bio。注册表和药瓶共用的数值为 [¹⁸F 109.77 min](https://www-pub.iaea.org/MTCD/Publications/PDF/te_1605_web.pdf#page=9)、[⁹⁹ᵐTc 6.0072 h](https://www.nndc.bnl.gov/ensnds/99/Tc/99tc_it_decay_6.0072_h.pdf)、¹³¹I 8.0252 d、¹⁷⁷Lu 6.647 d、²²⁵Ac 9.92 d。后三项可对照 [IAEA 核药资料](https://www-pub.iaea.org/MTCD/publications/PDF/PUB2031_web.pdf#page=17)核查量级，各资料的取舍位数和评估年代有别。生物半衰期另取示例值。
- **束流与尺度**　150 MeV 质子在水中的连续减速近似射程约 15.8 cm，可查 [NIST PSTAR](https://physics.nist.gov/PhysRefData/Star/Text/PSTAR.html) 和 [UCL 射程表](https://www.hep.ucl.ac.uk/pbt/wiki/Proton_ranges)。单测以此核对峰位量级，射程与实际布拉格峰位置有差别。[怀柔 HEPS](https://ihep.cas.cn/dkxzz/HEPS/zzjs/jsq/) 取 6 GeV、1360.4 m、48 个混合七弯铁单元，游戏示例为 58 pm·rad。[上海光源](https://e-ssrf.sari.ac.cn/accelerators/)取 3.5 GeV、432 m 和 3.9 nm·rad。按 1 格约 1 m，等周圆半径分别取整到约 217 和 69 格。建筑网格、内部通道、可交互部件和亮度指标均有简化。

### 边界与证据 / Numerical scope

[跨包不变性测试](../src/test/java/com/nucleolab/physics/EndToEndPhysicsTest.java)检查核素库存、临床时间轴、空样品、分通道剂量、停堆与燃料曲线、光源和生产链。[参数扫描](../src/test/java/com/nucleolab/physics/UniversalPhysicsFuzzTest.java)针对可构造参数的公开静态 Simulator 方法，包含零、负数、极值、NaN 和正负无穷。非法输入可显式拒绝。库存中各项有限也可能使总活度或单通道源强溢出，模型在返回读数前会拒绝这种情况。稳定核素的半衰期、零反应率的劳森门槛、未设脉冲上限的磁体、平行射线的下一网格面与零剂量率的等待时间保留正无穷的数学语义。测试是有限采样，不能推出所有浮点组合都有有限解。

The table maps all 32 subpackages. Reference constants, approximate physical laws and compressed gameplay parameters have different scopes. One block represents about one metre on monument plans. A standing player is 1.8 m tall with a 1.62 m eye height. Reflected test cases cover constructible public static simulator methods. Dose, treatment, energy and containment outputs are for classroom comparison only.

## Nuclides / 核素

The 29 chart entries include all 24 Stage 1 nuclides. The inventory also follows their intermediate and final daughters. The ground state of Pa-234 and the short-lived Pa-234m are separate. Only a path that conserves charge and nucleon number may connect two states. Each alpha decay leaves one tracked residual nucleus and emits a helium nucleus. The sum of residual mass numbers alone therefore decreases by four per alpha. For the A = 99 chain this sum is constant.

核素图有 29 个核心条目，其中保留第一阶段全部 24 项。计算时另行跟踪中间核素和最终子体，区分 Pa-234 与 Pa-234m。α 衰变放出氦核，余核质量数减少 4。质量数为 99 的这条链只涉及 β⁻ 衰变和同核异能跃迁，计算中余核的质量数总和保持不变。

- Real half-lives use a (year), d, h, min and s. The display draws on [IAEA LiveChart, ENSDF](https://www-nds.iaea.org/relnsd/vcharthtml/api_v0_guide.html), including the [ground state table](https://www-nds.iaea.org/relnsd/v1/data?fields=ground_states&nuclides=all), [Pa-234 levels](https://www-nds.iaea.org/relnsd/v1/data?fields=levels&nuclides=234pa) and [Tc-99 gamma data](https://www-nds.iaea.org/relnsd/v1/data?fields=decay_rads&nuclides=99tc&rad_types=g). The displayed C-14 value follows the 5700 a evaluation in that table. Values are rounded and evaluations differ.
- The main series follows the [IAEA uranium-series diagram](https://nucleus.iaea.org/sites/orpnet/orpnet-cp/Shared%20Documents/T2-Shah-Radon-Nepal.pdf#page=12). The Mo-99 model uses the [IAEA branching evaluation](https://www-nds.iaea.org/publications/indc/indc-nds-0717.pdf#page=17) with 87.6% feeding Tc-99m and 12.4% feeding the ground state. Tc-99 eventually produces Ru-99. Stable entries use a zero-rate self transition.
- A small set of representative alpha lines, mean beta energies and prominent photon lines drives channel counts. Line multiplicities are conditional on the chosen branch. Weak branches, spontaneous fission, conversion and atomic relaxation spectra are generally omitted. The retained probabilities are normalized. These values cannot predict a detector spectrum.
- Each isotope has a separate game half-life for playability. Population is the expected number of simulated nuclei. The rate is the population times ln(2) divided by that game half-life. The game uses a continuous-time chain solved by a weighted sum of Poisson transitions and repeated squaring. Half-lives, equilibrium ratios and activities in game time are unsuitable for radiological calculations.

真实半衰期取自上列评价数据，单位 a 表示年。游戏分别缩放各核素的半衰期，显示的是模拟核数期望和游戏时间内的计数率。发射数据只取代表性 α 能量、β 平均能量及部分 γ 谱线，简化了弱分支、内转换和原子退激。游戏中的时间比例、平衡比和剂量均不能用于实际辐射防护计算。

## External fields / 外照射场

The game illustrates [time, distance and shielding](https://www.epa.gov/radiation/protecting-yourself-radiation). Each loaded emitter within 24 blocks contributes its channel strength divided by (1 + r²), multiplied by exp(−Σ μᵢ ℓᵢ). The regularized distance term keeps readings finite inside a source. A three-axis voxel traversal integrates actual path lengths, including partial cells. A small constant simulated background remains when sources are removed. Detection and exposure update every 10 ticks. The detector displays a simulated rate, while a personal dosimeter records its integral.

The example coefficients apply per game block and ignore energy dependence, scattering buildup, activation and internal contamination. The four pieces of clothing reduce the simulated external alpha and beta channels only. A real Geiger counter cannot generally distinguish these channels or infer dose without calibration. The HUD separates them as a teaching aid. Its colors are game feedback only.

本模型用游戏方块为距离单位，按穿越每格的实际长度累计光学厚度。为避免源中心数值发散，距离项采用 1/(1+r²)。探测范围为已加载的 24 格，环境本底单独叠加。每 10 刻刷新一次，个人剂量计累计剂量率随时间的积分。模拟忽略能量依赖、散射积累、活化与内照射。防护服只减小模拟的 α、β 外照射。真实盖革计数器通常不能直接分辨各分量，界面分道与分级仅供教学。

## Samples / 样品

A recipe creates an unidentified sample of 10,000 model nuclei. Ingredients select classroom examples. They do not describe isotope separation or actual yields. The prototype has no world time until it is crafted, used or inserted. The analyzer updates a viewed sample once per second and advances it over the elapsed time after an absence. Right-click to refresh a held sample. A closed container or an unloaded chunk needs no ticking.

Each bar reports expected emitted particles or photons per simulated second. Bars share the scale of the most active channel in the current sample. The fraction refers to the original nuclide. The product line selects the most abundant other nuclide in the mixture. With a stable sample all three bars are empty.

每个配方生成含 10,000 个模拟核的待鉴定样品。原料只用于选择教学实例，不代表实际分离方法或产率。制作、首次使用或放入分析仪时开始计时。打开界面时每秒刷新一次，重新查看时补算间隔内的衰变。手持样品可右键刷新。条形图按最强通道统一缩放，数值表示每个模拟秒内发射粒子或光子的期望数。母体比例以原核素为准，主要子体取混合物中含量最高的其他核素。

## Teaching pool / 池式研究堆

The whole tank measures 3, 4 or 5 blocks on each side. The bottom layer is a sealed core grid. Directly above it, perimeter cells may be wall, graphite or a control assembly. Fuel stays inside. The rest of the enclosed volume above that plane must contain still water. Leave the opening directly above the water clear. The controller sits on the upper front rim, facing out. In a top view with the front rim at the top, use the left of the two middle blocks on an even-width front.

池体外尺寸为 3、4 或 5 格见方。底层全铺格架，其上一层是堆芯层。堆芯层边缘用池壁、石墨或控制棒封闭，燃料只能置于内侧。上方各层四周砌池壁，内部填静止水，水面留空。控制器朝外，位于最上层正面中央。偶数宽度时，在前沿朝上的俯视图中取中央偏左的一格。

The model assigns a neighbor score to moderator and reflector cells. Rod insertion decreases the score, as does rising temperature. These qualitative directions follow the [NRC explanation of absorption](https://www.nrc.gov/education-regulatory-research/glossary/poison-neutron) and [temperature feedback](https://www.nrc.gov/education-regulatory-research/glossary/moderator-temperature-coefficient-of-reactivity). The model uses one effective precursor group with the requested delayed fraction 0.0065. All other coefficients, the compressed time scale and the two trip settings are game choices. There is no reactor-specific prediction, decay-heat model, fuel depletion, coolant phase transition or accident simulation.

The interlock inserts the rods above 520 K or k > 1.015. Loss of a valid water-covered assembly always latches a shutdown during operation. A reset keeps the rods inserted. The [blue light](https://nucleus.iaea.org/sites/naipc/dirsit/Lists/NS%20Glossary/DispForm.aspx?ID=33) represents charged particles outrunning the phase velocity of light in water. The game uses flux as a visual proxy. Neutrons themselves do not produce Cherenkov light directly.

模拟采用邻格慢化与反射评分、控制棒吸收、负温度反馈及一组缓发中子先驱核，缓发中子份额按任务设为 0.0065。功率和温度按游戏节奏缩放，未模拟燃耗、衰变热、沸腾或事故过程。520 K 和 1.015 是教学联锁设定。运行中结构破损或失水会触发停堆，修复后复位仍保持全插棒。蓝光以通量作显示代理，实际发光源是速度超过水中光相速度的带电粒子，中子本身不会直接发出切伦科夫光。

## Energy loop / 发电回路

Put a heat exchanger directly next to the controller, then a turbine directly next to the exchanger. Fill the exchanger with at least one water bucket (1,000 mB). This teaching loop assumes condensate returns to a closed circuit. The coolant in the working loop is separate from the shielding water in the pool.

The core couples to one available circuit at a time. A warm, active core in the classroom's 0.98–1.02 band loses additional heat to the exchanger. The simulation converts the estimated heat removed over that step to FE using a game conversion factor. Space in the turbine limits credited energy. Stopping generation leaves previously stored FE available for extraction. The bar labeled FE/t reports the last production rate, distinct from stored energy.

换热器与控制器相邻，汽轮机与换热器相邻。给换热器加入至少一桶水（1,000 mB）。这里假设蒸汽冷凝后回流，循环水与池内屏蔽水彼此独立。每次只向一条回路供热。模拟按换热器额外带走的热量折算 FE，储能空间限制本步实际发电量。停机后已有电量仍可输出，控制台 FE/t 显示上一步发电速率。

## Field notes / 手札资料

- The [EPA's food example](https://www.epa.gov/radtown/natural-radioactivity-food) uses about 0.1 µSv for a banana. It provides a rough comparison of dose. The simulated HUD displays a rate in µSv/h. Do not compare the two numbers without accounting for time.
- For radiation types see the [EPA overview](https://www.epa.gov/radiation/radiation-basics). For [fission and moderation](https://www.energy.gov/ne/articles/nuclear-101-how-does-nuclear-reactor-work) and [the blue light in water](https://www.energy.gov/ne/articles/cherenkov-radiation-explained) see the US Department of Energy. The guide distinguishes the physical critical point k = 1 from the game's wider achievement interval.
- [IAEA terminology](https://www-pub.iaea.org/MTCD/Publications/PDF/IAEA-NSS-GLOweb.pdf#page=60) describes defense in depth. [NRC training material](https://www.nrc.gov/reading-rm/basic-ref/students/for-educators/03.pdf#page=7) describes why heat removal continues after a reactor shutdown.

香蕉等效剂量只是量级类比，不能把摄入剂量与每小时的剂量率直接相比。物理上的临界是 k = 1。手札中 0.98 到 1.02 是为游戏实验设置的判定范围。控制台联锁独立工作。真实停堆后仍需排出衰变热，游戏只演示缓发中子响应与简化的冷却过程。

## Peaceful applications / 和平利用核技术

### Five additional reference samples / 五个新增参考样品

The links below lead to evaluated IAEA LiveChart / ENSDF data. Times in the last column are independent gameplay choices. Source tables report energies in keV. The kernel stores MeV. Where multiple beta lines feed a daughter, the analyzer uses an intensity-weighted mean energy.

| Parent | Retained channel and source | Physical half-life | Game seconds |
| --- | --- | --- | --- |
| Pu-238 | [α to U-234](https://www-nds.iaea.org/relnsd/v1/data?fields=decay_rads&nuclides=238pu&rad_types=a), then the existing chain to Pb-206 | 87.7 a | 14,400 |
| Sr-90 | [β⁻ to Y-90](https://www-nds.iaea.org/relnsd/v1/data?fields=decay_rads&nuclides=90sr&rad_types=bm), [β⁻ to stable Zr-90](https://www-nds.iaea.org/relnsd/v1/data?fields=decay_rads&nuclides=90y&rad_types=bm) | 28.91 a | 7,200 |
| F-18 | [96.73% β⁺, 3.27% electron capture to O-18](https://www-nds.iaea.org/relnsd/v1/data?fields=decay_rads&nuclides=18f&rad_types=bp) | 109.77 min | 95 |
| Na-22 | [89.955% β⁺, balance electron capture to Ne-22](https://www-nds.iaea.org/relnsd/v1/data?fields=decay_rads&nuclides=22na&rad_types=bp), [1.274537 MeV line](https://www-nds.iaea.org/relnsd/v1/data?fields=decay_rads&nuclides=22na&rad_types=g) | 2.6018 a | 720 |
| I-135 | [β⁻ feeding Xe-135](https://www-nds.iaea.org/relnsd/v1/data?fields=decay_rads&nuclides=135i&rad_types=bm), [representative 1.260409 MeV photon](https://www-nds.iaea.org/relnsd/v1/data?fields=decay_rads&nuclides=135i&rad_types=g) | 6.58 h | 36 |

Both positron branches add two idealized 0.511 MeV annihilation photons per positron. Electron capture adds none of those photons. The Na-22 model groups the weak ground-state branch with the main branch and reproduces the average prompt photon yield of 0.9994. Y-90 has a separate 90 s game half-life. The remaining new daughters are stable.

表中真实半衰期和衰变依据来自 IAEA 核数据中心的 ENSDF 评价数据。最后一列为游戏秒数。两条正电子分支各按一次湮没产生两个 511 keV 光子计。电子俘获不产生这对光子。钠-22 的退激光子按每次衰变平均 0.9994 个计。另加入钇-90、锆-90、氧-18、氖-22 补全衰变链，分别核对各分支的质量数和电荷变化。

### Elution / 洗脱

A fresh Mo-99 column feeds Tc-99m at 87.6% of the parent's decay rate. Tc-99m itself decays faster. Starting with no daughter, its first maximum occurs at ln(λd/λp)/(λd−λp), or 80 game seconds for half-lives of 120 s and 30 s. The live graph projects the next 220 s with the same chain solver. Its height is scaled to the projected maximum. Collecting a vial takes the available Tc-99m once at least 100 modeled nuclei are present. It leaves the parent and all other products in place. This illustrates [transient equilibrium in a generator](https://www-pub.iaea.org/MTCD/Publications/PDF/te_1430_web.pdf#page=59).

钼-99 衰变中有 87.6% 生成锝-99m。子体衰变更快，纯母体起始时，子体在游戏第 80 秒达到第一次峰值。曲线按预计峰值缩放，洗脱后按剩余母柱重新预测。示踪剂只在游戏中短暂标出目标并清除三种异常状态。真实诊断示踪剂用于观察分布，游戏中的治疗奖励没有临床含义。

### Irradiation / 辐照

The two game endpoints (4.0 and 0.4 teaching kGy) are progress scales. The kernel integrates a decaying Co-60 source during loaded ticks only. Opening the door pauses the same load and immediately zeros the beam and external contribution. Replacing the load discards its accumulated dose. The closed cabinet uses a small residual photon term. The interlock, bonus saturation and immediate seed selection are game abstractions. The [FDA explains why irradiating food adds no radioactivity](https://www.fda.gov/food/buy-store-serve-safe-food/food-irradiation-what-you-need-know). This leaves any pre-existing natural activity unchanged. [IAEA plant mutation breeding](https://www.iaea.org/interactive/world-of-na/download/07-plant-mutation-breeding.pdf) requires selection after mutation.

两条剂量终点只用于推进游戏进度，不是工艺参数。开门立即收回源，装置的照射和外泄贡献归零。更换处理物会清除累计剂量。食品可能原本就含天然钾-40，钴-60 光子辐照新增的放射性为零。诱变具有随机性，育种还要经过筛选。选育作物从一半左右的生长期开始，是对筛选过程的简化。

### RTG / 同位素温差发电

[NASA describes Pu-238 heat and thermocouples](https://science.nasa.gov/planetary-science/programs/radioisotope-power-systems/power-radioisotope-thermoelectric-generators/). [IAEA Nuclear Energy Series](https://www-pub.iaea.org/MTCD/Publications/PDF/Pub1657_web.pdf#page=31) documents terrestrial Sr-90 units and secondary bremsstrahlung. The sealed game cartridges start at 12 and 8 FE/t respectively. Each model heat rate is its rated output divided by 0.065, multiplied by the surviving parent fraction. The electrical conversion stays at 6.5%. Fractional FE carries to the next tick. The simplified Sr/Y field uses a single effective parent-dependent response. The photon channel combines gamma and X-rays. Neither FE nor the displayed leakage is a calibrated physical output.

钚芯和锶芯的初始额定输出分别为 12 与 8 FE/t，按母核剩余比例衰减。模型采用固定 6.5% 的热电效率。钚源的 α 粒子被外壳阻挡，锶和钇的 β 粒子减速会产生轫致辐射。这里把次级 X 射线合并到光子通道，外部场强只用于比较。合成配方只代表领取教学芯盒。

## Cloud chamber and magnetic bending / 云室与磁偏转

Charged particles leave ions on which supersaturated vapor can condense. A [cloud chamber teaching example](https://scienceinschool.org/article/2010/cloud/) distinguishes dense, short alpha tracks from thin electron trails and penetrating secondary cosmic rays. A [Fermilab classroom description](https://quarknet.fnal.gov/resources/QN_CloudChamberV1_4.pdf) explains why tracks appear even without a specimen. Ice, packed ice, blue ice or a snow block represents cooling. The simulation does not compute a temperature profile or require real dry ice.

In the model all motion is transverse to B. For rest energy m and kinetic energy T in MeV, p = √(T² + 2Tm) in MeV/c. The signed curvature is approximately 0.3 q B / p in inverse millimetres when B is in tesla and q is in elementary charges. This is the [PDG magnetic tracking relation](https://pdg.lbl.gov/2024/reviews/rpp2024-rev-particle-detectors-accel.pdf#page=109) expressed with MeV and mm. The model uses rounded [CODATA masses](https://physics.nist.gov/cuu/pdf/all.pdf). The positive field points up. For a particle initially traveling east, a positive charge turns south. Each adjacent powered coil contributes ±0.5 T, limited to a total magnitude of 2 T. Only horizontal neighbors count.

| Species / 粒子 | Charge / 电荷 | Representative kinetic energy / 代表动能 (MeV) | Signature / 径迹 |
| --- | --- | --- | --- |
| Alpha / α 粒子 | +2 | 5.0 | Short, dense / 粗短 |
| Electron / 电子 | −1 | 0.50 | Thin, scattered / 细且略有散射 |
| Positron / 正电子 | +1 | 0.50 | Opposite bend / 偏转相反 |
| Cosmic muon / 宇宙线 μ 子 | ±1 | 3000 | Crosses the window / 贯穿窗口 |
| Proton / 质子 | +1 | 6.0 | Heavy charged test particle / 带电重粒子示例 |

One normalized unit spans 12 model millimetres. The solver clips at the edge of [−1, 1]² and adds seeded angular jitter. Width, track length, jitter and brightness are visual choices. Display energies are common examples for comparing charges, independent of the analyzer's decay spectra. The source marker and the direction of track growth remove an ambiguity. A curved path alone cannot determine charge unless the direction of travel is known. [Carl Anderson's Nobel lecture](https://www.nobelprize.org/uploads/2018/06/anderson-lecture.pdf#page=3) describes how a lead plate helped him establish that direction for the 1932 positron observation.

A batch contains at most one example of each visible species. The instrument samples a slot and loaded emitters within six blocks every 12 ticks. This local demonstration uses source channels, without trying to transport an alpha through metres of air. A gamma interaction can yield a secondary electron. No direct photon track is drawn. The open-sky muon interval is 48 ticks, increasing to 576 under cover. These rates and the 63-tick fading time are for playability. Counts indicate simulated events, not a flux or dose measurement.

云室中可见的是离子周围凝结的雾滴。冷却方块代表低温冷板。两个电荷相反的轻粒子取相同的示例动能，便于固定磁场后比较偏转。正磁场向上，向东运动的正电荷偏向南。已通电的水平相邻线圈各贡献 ±0.5 T，叠加后场强上限为 2 T。实验 11 需要同一磁场方向和大小下的两种观察。仅看一段圆弧无法判断电荷符号，还需知道运动方向。安德森利用粒子穿过铅板后的动量损失判断方向，游戏用出发点与径迹生长方向提示。

窗口取归一化平面 [−1, 1]²，单位长度对应模型中的 12 mm。粗细、随机散射、可见长度和淡出时间经过教学缩放。每 12 刻检查一次样品槽与 6 格内已加载的源，每类至多显示一条新径迹。光子只能通过次级电子间接显现。露天每 48 刻示意一条宇宙线 μ 子，遮挡后间隔为 576 刻。计数不代表真实通量或剂量，也不表示 α 粒子能在空气中传播数米。

## Cyclotron / 回旋加速器

In an ideal uniform field, an ion with charge qe and mass m has nonrelativistic frequency f_c = |q|eB / (2πm). The magnetic force turns the particle. An alternating electric field accelerates it across the gap between the two D-shaped electrodes. See [OpenStax, applications of magnetic forces](https://openstax.org/books/university-physics-volume-2/pages/11-7-applications-of-magnetic-forces-and-fields) and [NIST, CODATA constants](https://physics.nist.gov/cuu/pdf/all.pdf). With B in T and R in m, the momentum limit in MeV/c is 299.792458 |q| B R. The model uses E_max = p²/(2m) and E_out = E_max / (1 + ((f_RF − f_c)/Δf)²). R = 0.45 m and the half-width Δf = 0.36 MHz are game choices. At 1 T the ideal proton resonance is 15.245 MHz. The nearest dial position, 15.25 MHz, gives 9.70 MeV. The orbit shows sixteen illustrative half-turns with equal energy gain per crossing. Actual phase stability, relativity, extraction, cross sections and yields are outside this model.

The table uses ground-state mass excesses from [IAEA LiveChart](https://www-nds.iaea.org/relnsd/v1/data?fields=ground_states&nuclides=all). Q is the incoming sum minus the outgoing sum. Atomic electrons cancel when H and D masses are used consistently. The approximate lab threshold is max(0, −Q (1 + A_projectile/A_target)), rounded for display. See [NNDC QCalc](https://www.nndc.bnl.gov/qcalc/) for the distinction between reaction Q and threshold. Positive Q permits a zero kinematic threshold, but charged-particle reactions still encounter a Coulomb barrier. The two extra game minima keep tuning meaningful.

| Reaction / 反应 | Q (MeV) | Approx. threshold / 运动学阈值 (MeV) | Game minimum / 游戏下限 (MeV) |
| --- | ---: | ---: | ---: |
| O-18(p,n)F-18 | −2.438 | 2.574 | 2.574 |
| Ne-22(p,n)Na-22 | −3.626 | 3.790 | 3.790 |
| Mo-98(d,p)Mo-99 | +3.701 | 0 | 3.0 |
| Co-59(d,p)Co-60 | +5.267 | 0 | 3.5 |

匀强磁场改变运动方向，两块 D 形电极之间的交变电场做功。非相对论近似下，回旋频率只取决于荷质比和磁场。失谐会降低示意出射能量。轨迹只示意 16 个半圈，线宽、半径、供电与合成时间都经过游戏化处理。氘核引发的两条放能反应在运动学上没有正阈值，表中的游戏下限不代表实测起反应能量。选择 α 束可以比较共振和轨迹，本版没有对应的合成配方。有效组合每刻用 40 FE，连续完成 80 个有电刻后生成一份带独立衰变时钟的样品。

## Rutherford scattering / 卢瑟福散射

[Geiger and Marsden observed large deflections in 1909](https://physics.aps.org/articles/v2/101). [Rutherford's 1911 interpretation](https://www.aps.org/apsnews/2006/05/rutherford-discovery-atomic-nucleus) placed the scattering charge in a very small region. For a fixed alpha projectile, the Coulomb differential cross section per unit solid angle is proportional to (Z/E)² / sin⁴(θ/2). See [NYU's scattering lab](https://physics.nyu.edu/~physlab/Experimental_Phys/Rutherford-09-10-2013.pdf#page=1). Each polar bin centered at 10°, 20°, …, 170° uses this weight times sin θ for its solid angle. Normalizing just those bins would cancel Z². The model therefore keeps a separate forward bin for unresolved or unscattered particles. It assigns the resolved fraction min(0.8, 0.18 (5/E)²) (Z/79)² for E in MeV. This illustrative exposure regularizes the forward divergence and makes the comparison visible. No foil means every incident particle stays in the forward bin.

The display mirrors polar angles around the beam. The highlighted ray shows the largest angle from the most recent pulse or a populated bin under the cursor. Counts are stored once per angle. The bars use log(1 + N). With 400,000 simulated particles at 5 MeV and seed 1911, the numbers above 90° were 0 with no foil, 4 for Al, 16 for Fe, 21 for Cu and 182 for Au. The playable foils are iron, copper and gold. Aluminum is a model comparison. These counts omit foil thickness, detector acceptance and multiple scattering.

盖革和马斯登在 1909 年观测到大角度散射。卢瑟福于 1911 年提出核式结构模型。多数 α 粒子几乎直穿金箔，少数折返。这说明原子内能引起强烈偏转的电荷高度集中。散射本身还不足以单独确定电荷的正负。按极角统计时，微分截面需乘以立体角权重 sin θ。模型保留前向档，使不同靶材在相同入射数下仍能比较 Z² 效应。每轮入射 8,192 个模拟粒子，背散射只计大于 90° 的事件。圆环两侧示意相同极角，直方图只计一次。更换靶材或源时重新统计。

## Fuel cycle / 燃料循环

### Two material streams / 两股物料

The [NRC entry on natural uranium](https://www.nrc.gov/education-regulatory-research/glossary/natural-uranium) gives about 0.7% U-235 by mass and notes a trace of U-234. The game uses a binary mixture with a fixed 0.72% U-235 share by mass. Each batch yields one pellet at 4.5% U-235 and one depleted lot at 0.25% U-235. **The two items have different masses.** In a batch of 425 arbitrary mass units, 47 enter the pellet and 378 enter the tails. The U-235 balance is 3.060 = 2.115 + 0.945 units. U-238 makes up the remainder in each stream. The test also checks both isotope totals on smaller and larger batches. The centrifuge represents this balance only. Its animation, FE cost and duration are game values.

[IAEA TECDOC 1192](https://www-pub.iaea.org/MTCD/Publications/PDF/te_1192_prn.pdf#page=23) discusses dense materials for photon shielding. The compacted block uses its own game attenuation profile. The bottled U-238 reference is a separate classroom specimen. The real depleted mixture still contains U-235.

本作按二元混合物记账，忽略含量很小的铀-234。进料、芯块和尾料中铀-235 的质量分数分别取 0.72%、4.5% 和 0.25%。一批进料同时产出一个芯块和一枚贫铀锭。物品数量相等，代表的质量分别占进料的 11.06% 和 88.94%。界面用条长表示质量份额，数值保留两位小数，守恒计算使用未舍入的量。贫铀仍含少量铀-235。用贫铀锭领取铀-238 样品是教学配方。模型没有模拟真实设备的分离工艺。

### Xe-135 and the iodine pit / 氙中毒与碘坑

[IAEA TECDOC 2024, Fig. 16 and Eqs. 54–56](https://www-pub.iaea.org/MTCD/Publications/PDF/TE-2024web.pdf#page=108) shows why xenon can keep building up after shutdown. Neutron capture removes less Xe-135 while the accumulated I-135 continues to decay. In the eventual absence of production, both populations fall. How much Xe rises depends on the preceding power history.

For relative flux φ and relative populations I and X, the model integrates

```text
dI/dt = γI φ − λI I
dX/dt = γX φ + λI I − (λX + σX φ) X
ΔkXe  = −0.012 X / (1 + X)
```

The kernel reads λ = ln(2) / T from the chart, using **game** half-lives of 36 s and 50 s. The source and capture coefficients 0.021, 0.001 and 0.058 are invented for this normalized exercise. The negative term is an illustrative change in k, distinct from a formal reactivity calculation. Each update uses the analytic solution at constant flux over at most 0.25 game seconds. The exponential convolution tends to t exp(−λI t) for equal removal rates. The solver uses this limit and `expm1` to avoid subtracting nearly equal exponentials. The reactor applies the resulting ΔkXe in every kinetics substep, including checks for safety trips. With the lesson off, the prior simulator receives zero feedback. Legacy saves have no lesson tag.

One reproducible kernel run at φ = 1 started at equilibrium with I = 1.090677 and X = 0.306138. After the flux went to zero, X peaked at 0.614022 near game second 47 and fell to 0.000988 at 600 s. In the [live pool](images/xenon-pit.png), the initial power history was different. The server recorded X = 0.09038 at SCRAM and a later peak of 0.17142. In another run the player tripped the pool soon after reaching full fuel exposure. X rose from 0.03781 to 0.09831 and then fell. This [completed experiment 14](images/fuel-experiment.png) without the player opening any fuel station. The chart displays the last 120 s observed in the open console. The server saves the populations, previous maximum flux, post-drop maximum, phase and fuel progress. The optional exchange abstracts a whole core as one assembly and restarts this lesson with the shutdown still latched.

碘-135 衰变不断补充氙-135。降功率后氙俘获中子的速率降低，先前积累的碘还在衰变，因此氙可能先增加再减少。氙越多，对增殖因子的负贡献越大。金线表示碘，青线表示氙，两线共用相对量纵轴。峰值提示需要功率下降后实际出现可分辨的上升和回落。冷堆直接停堆不会获得实验记录。两次游戏里的氙峰分别为 0.17142 和 0.09831。两次停堆前的运行时长不同，数值是相对量。停堆后才开启教学时，剩余通量不会补记为先前的运行经历。

教学模式默认关闭。开启后使用核素表中的游戏半衰期，按最多 0.25 游戏秒的时间段耦合到原有反应堆计算。表中真实半衰期与教学时钟分开。照射进度是运行时相对通量的游戏积分，和实际燃耗没有换算关系。换料需先停堆并交入一个新组件，换料不会释放停堆锁。关闭教学模式会清除本次氙和照射记录。真实反应堆的空间分布、重启条件及运行限制超出模型范围。

### Cooling and glass / 水下冷却与玻璃固化

The [NRC overview of spent fuel storage](https://www.nrc.gov/regulations-legislation/fact-sheets-brochures/backgrounder-on-storage-of-spent-nuclear-fuel) distinguishes water cooling and shielding. The item stores a normalized cooling load. It starts at 1 and halves every five submerged game seconds down to a residual 1/16. The rack must be waterlogged with a source block above. Removing the water or taking the item pauses game progress. **Radioactive decay in nature continues outside water.** A single exponential cannot represent the many fission products in real spent fuel. The external photon contribution of a loaded rack is scaled by 0.012 under water, followed by ordinary ray attenuation through surrounding blocks. Only loaded blocks contribute to the field. The model treats items in transit as shielded.

[US DOE, waste vitrification](https://www.energy.gov/srs/liquid-waste-management) describes immobilizing high-level liquid waste in borosilicate glass. The game compresses several distinct steps into one recipe with a cooled assembly, glass and borax ore. It omits waste separation, conditioning and container engineering. The small photon field represents a sealed package. Glass immobilizes material while radioactivity persists. [IAEA waste management](https://gnssn.iaea.org/main/bptc/BPTC%20Module%20Documents/Module19%20Waste%20management.pdf#page=47) describes geological isolation using both engineered barriers and surrounding rock.

水既带走热量又提供屏蔽。冷却架含水且正上方有水源时，每 5 游戏秒把剩余热负荷减半，20 秒后以 6.25% 的残余量标记为已冷却。离水只会暂停游戏进度，现实中的放射性衰变仍在继续。水下架、干架和封装块的 γ 读数只供比较。游戏把装卸中的物品视为处于屏蔽运输状态。

现实中可以用硼硅酸盐玻璃固定特定的高放废液。游戏把多道处理过程压缩成一条合成规则，省略了废物分离、调理和容器工程。玻璃固化改变废物的形态和迁移性，放射性仍然存在。深地质处置还要依靠工程屏障和周围岩层。

## WP-12 · Magnetic confinement and the Lawson diagram / 磁约束与劳森图

### What the curves mean / 曲线的含义

The [ITER glossary](https://www.iter.org/fusion-glossary) and [Wurzel & Hsu, Physics of Plasmas 29, 062103 (2022)](https://pubs.aip.org/aip/pop/article/29/6/062103/2847827/Progress-toward-fusion-energy-breakeven-and-gain) distinguish plasma gain from a power plant's electrical balance. The [live diagram](images/lawson.png) plots temperature T in keV horizontally and the triple product L = n T τ_E vertically on a logarithmic axis. Here n is the numerical density in units of 10²⁰ m⁻³, τ_E is the energy confinement time in seconds and L uses 10²⁰ keV s m⁻³. The white point traces the current pulse. At the same T, going above the gold contour gives Q > 1. The player must observe the console after at least 100 consecutive server ticks at Q ≥ 1 to record experiment 15.

| Reaction / 反应 | Approximate product energies / 产物能量 | Game T₀ / keV | Game L₀ | Game neutron weight |
| --- | --- | ---: | ---: | ---: |
| D + T | ⁴He 3.5 MeV + n 14.1 MeV | 16 | 5.2 | 14.1 / 17.6 |
| D + ³He | ⁴He 3.6 MeV + p 14.7 MeV | 60 | 72 | 0.003 |

The product energies are rounded two-body values. See the [fusion reactions in the MIT PSFC lectures](https://library.psfc.mit.edu/catalog/online_pubs/iap/iap2017/sio.pdf#page=19) and the [D–T energy split](https://farside.ph.utexas.edu/teaching/plasma1/Fusionhtml/node6.html). For D–T the α fraction is about 0.20. With full deposition, α heating equals auxiliary heating at Q ≈ 5. Above this point self-heating dominates. [ITER on burning plasmas](https://www.iter.org/node/20687/what-burning-plasma) explains the distinction from ignition. The game's violet line and `ignited` flag mark Q ≥ 5 for both fuels. The flag is a gameplay milestone. Auxiliary heating remains on. D–³He has a higher Coulomb barrier and mostly charged products, so its physical self-heating crossover differs. A deuterium mixture can also undergo D–D fusion, including a neutron branch. The small residual weight makes that visible and has no quantitative branching interpretation.

劳森三乘积把密度、温度和能量约束时间放在同一张图上。横轴是温度，纵轴每上升一大格，三乘积就增加到原来的十倍。金线表示聚变功率等于外部等离子体加热功率，紫线表示五倍功率。氘氚反应约八成能量由中子带走，剩余的 α 粒子加热在 Q 约为 5 时与外部加热相当。此时仍需外部加热。氘氦-3 反应产物主要带电，不能用同一条紫线判定它何时以自加热为主。游戏里两种燃料都要有电才能冷启动。磁体、低温系统和热电转换的整厂能耗没有进入 Q。

### Reproducing the game response / 复算教学模型

[Bosch & Hale, Nuclear Fusion 32, 611 (1992)](https://doi.org/10.1088/0029-5515/32/4/i07) give empirical cross-section and thermal reactivity fits. We borrow the temperature-dependent tunnelling shape and use a dimensionless response. The constants and the high-temperature roll-off below are game choices. No fitted rates in m³/s are used.

```text
u       = T / T₀
R(T)    = u^(−2/3) exp[9(1 − u^(−1/3)) − (u − 1)/3]    for T > 0
L_Q(T)  = Q L₀ u² / R(T)
τ_E     = 2 (B/5)^1.3
L       = n T τ_E
Q       = L / L_1(T)
P_fus   = Q P_aux
```

At T = 0 the reactivity is zero and the required product diverges. R(T₀) = 1 and the logarithmic slope of R there is 2. Thus T₀ minimizes the required triple product. The maximum of R itself occurs at a higher T. For fixed n and τ_E the actual operating gain also depends on the T in L. The chart's two curves and the simulator call the same function. Only an intact cold ring with positive B has nonzero confinement.

Each game tick is 0.05 s. Longer kernel steps subdivide into equal intervals no longer than a tick. For each interval use A(x, y, s) = x + (y − x)(1 − exp(−Δt/s)). Injection I is fixed at 1 in the controller. The previous gain drives a bounded, illustrative feedback term.

```text
n'   = A(n, I, 0.85)
c    = Q_previous (1 − neutron weight)
T_eq = 0.69 P_aux (B/5)^0.34 [1 + 0.32 c/(1 + c)] / (0.8 + 0.2 n')
T'   = A(T, T_eq, 1.5)
ratio = 0.080535 n' T' / (B² × 0.065)
glow' = A(glow, min(1, 0.18 + 0.52 T'/T₀ + 0.3 min(Q,1)), 0.38)
```

The ratio compares thermal pressure with magnetic pressure under an equal ion and electron temperature approximation. A fixed β ceiling of 6.5% stands in for a stability envelope at fixed geometry. Real normalized β depends on current, field and geometry, as illustrated by [ITER's discussion of the Troyon limit](https://www.iter.org/sites/default/files/education/ITER_Physics_Campbell.pdf#page=37). Exceeding 1, losing field, opening the vessel or losing ice while running latches a shutdown. The next reading has zero output and no source. Light decays as exp(−Δt/0.42) and cuts off below 0.002. Repair, reset and restart are separate actions. The [toroidal glow](images/tokamak.png) and [fuel-dependent color](images/helium3.png) are visual cues.

The controller uses floor(P_fus − P_aux) game FE/t. It draws any deficit before consuming a fuel tick and offers surplus to adjacent stores, then its own store. Excess spills once full. A pair lasts 1,200 loaded ticks. Switching fuels while stopped preserves each reserve. For b blanket blocks the D–T meter gains min(1,b/19) min(1,P_fus/100) / 25 cells per game second and holds at most one pending cell. The [ITER blanket overview](https://www.iter.org/machine/supporting-systems/tritium-breeding) describes neutron interactions with lithium. The cell timing, crafting, ice blocks, FE and dose weights are teaching abstractions. In the shared field the center source has neutron weight 7 P_fus f_n exp(−0.085 b) and gamma weight 0.025 times that value. Ordinary distance and voxel attenuation then apply. The model cannot predict a real dose, confinement limit or fuel balance.

上式中 T₀ 是三乘积门槛最低处的温度，反应性本身在更高温度才达到峰值。氘氦-3 的库仑势垒更高，演示要同时提高加热功率和磁场。β 条显示热压相对教学上限的比例。真空室破损、线圈失冷、磁场消失或压强越限都会切断加热和中子源，光环逐渐消退。修复后需复位并重新启动。每对燃料可运行 60 游戏秒，停机换料会保留各自余量。氘氚运行时包层能积累增殖进度，换成氘氦-3 后暂停。可在相同位置加石蜡或水，比较探测器读数。所有增殖时间、外部读数、能量换算和压强上限仅用于游戏内比较。

## WP-13 · The micro collider / 微型环形对撞机

### Seventeen entries on the wall / 十七张粒子卡片

The [Standard Model wall](images/standard-model.png) groups the three generations of matter into columns. The fourth column contains the four gauge boson types and the single gold tile represents the scalar Higgs boson. The count treats particle and antiparticle as one entry, collects W⁺ and W⁻ together, and groups the gluon color states. It excludes gravity. The interactions on each card summarize characteristic Standard Model couplings. [CERN's introduction](https://home.cern/science/physics/standard-model) explains the field content.

The cards use S. Navas et al. (Particle Data Group), *Phys. Rev. D* **110**, 030001 (2024), [2024 summary tables](https://pdg.lbl.gov/2024/tables/contents_tables.html). These are central values or theoretical assignments. The references carry the uncertainties, schemes and limits. The simulator uses c = 1, while the cards explicitly display mass units with c² in the denominator.

| Source and family / 来源与类别 | Mass values on cards / 卡片质量 | Convention / 约定 |
| --- | --- | --- |
| [Quarks / 夸克](https://pdg.lbl.gov/2024/tables/rpp2024-sum-quarks.pdf) | u 2.16, d 4.70, s 93.5 MeV, c 1.2730, b 4.183, t 172.57 GeV | MS-bar at 2 GeV for u, d, s and at the respective mass for c, b. Direct kinematic result for t. |
| [Charged leptons / 带电轻子](https://pdg.lbl.gov/2024/tables/rpp2024-sum-leptons.pdf) | e 0.51099895000, μ 105.6583755 MeV, τ 1.77693 GeV | Electric charge −e for the negative states. Quarks and leptons have spin ½. |
| [Neutrinos / 中微子](https://pdg.lbl.gov/2024/reviews/rpp2024-rev-neutrino-mixing.pdf) | νe, νμ, ντ are mixtures of mass eigenstates | No single mass is assigned to a flavour. The kernel represents it by an empty optional. |
| [Gauge and Higgs bosons / 规范与希格斯玻色子](https://pdg.lbl.gov/2024/tables/rpp2024-sum-gauge-higgs-bosons.pdf) | γ and g massless in the model, W 80.3692, Z 91.1880, H 125.20 GeV | Spin 1 for the gauge bosons, spin 0 for H. A limit on photon mass is distinct from the theoretical value. |

Years are historical milestones. We use 1968 scattering evidence for the light constituents u and d, 1964 for the proposed strange quark in the quark model, and 1905 for the light quantum proposal. The labels distinguish proposals and evidence from particle discoveries. See the [CERN history timeline](https://hst-archive.web.cern.ch/archiv/HST2003/publish/standard%20model/History/layer1.htm) and [Fermilab discovery chronology](https://www.fnal.gov/pub/science/particle-physics-101/worldwide-discoveries.html). For τ we use [Perl's 1975 first evidence](https://journals.aps.org/prl/edannounce/PhysRevLett.100.070001). For the gluon we use [1979 three-jet evidence at DESY](https://bib-pubdb1.desy.de/record/92607/files/EPJH35.pdf#page=1).

卡片上的 17 项按粒子种类计数。正反粒子合并，W⁺ 和 W⁻ 共用一张卡，胶子的不同色态也合并。上、下夸克年份指散射证据，奇夸克和光子的年份指相关概念的提出。中微子味态是多个质量本征态的叠加，给每个味填一个确定的静质量会误导读者。夸克质量还与定义和能标有关。表中质量用于查阅，题目中另行给出的重建量属于合成事例。

### Energy, inference and reconstruction / 能档与重建

The [micro ring](images/beam-ring.png) uses six beam pipes, one controller and an opposing detector chamber. Each shot spends its FE at launch. For 16 ticks the bunches travel in opposite directions. Breaking the ring in flight discards the sample. The seed and the independent shot counters for the six tiers survive saves. A reproducible shuffle covers every accessible entry once per round. The three shuffled choices contain the correct target and prefer distractors with a similar signature. Each event accepts one answer. Skipping ahead costs another shot. These sampling frequencies deliberately make rare channels accessible.

| √s in GeV | FE per shot / 每次耗电 | Entries added at this tier / 新增粒子 |
| ---: | ---: | --- |
| 0.1 | 40 | e, γ, νe |
| 2 | 80 | μ, νμ, u, d, s, g |
| 15 | 160 | τ, ντ, c, b |
| 100 | 320 | W, Z |
| 250 | 500 | H |
| 500 | 800 | t |

The lowest allowed tier covers one mass for W, Z and H and two masses for the other massive charged targets. The lepton tag in each neutrino question must also be available as a pair. The 2 GeV floor for light hadron exercises is a game cutoff. These are discrete channel choices. Real thresholds depend on the initial state, associated products and accessible hadrons. The simplified top-pair channel requires √s ≥ 2m_t, whereas single-top production is a different process. The collider skips from 100 to 250 GeV. This is why a 125 GeV resonance first appears at 250 GeV.

The [CMS detector overview](https://cmsexperiment.web.cern.ch/news/detector-overview) and [CERN's guide to particle detection](https://home.web.cern.ch/science/experiments/how-detector-works) motivate the concentric display.

- Green arcs mark charged tracks. ECAL towers in gold record electromagnetic showers. An incoming track can distinguish an electron from an unconverted photon. Outer violet hits trace penetrating muons. A narrow, charged decay with missing momentum illustrates one τ channel.
- Orange HCAL towers represent hadronic energy. **Color confinement** means that the detector sees hadrons from fragmentation. No incoming track is assigned to a free quark or gluon. A top quark typically decays before hadronization. The three-jet display shows the hadronic W daughters and a b jet from one side of a pair. Real jet tags involve statistical inference. The parent-charge and strange-particle labels in this exercise supply extra information. See [CERN on hadron formation](https://home.cern/partons-hadrons), [top decay](https://home.cern/elusive-romance-top-quark-pairs-observed-lhc) and [CMS on heavy-flavour tagging](https://cms.cern/node/2157).
- The [red arrow](images/collider.png) represents the negative vector sum of visible transverse momenta. Its magnitude is shown as missing Eₜ. Neutrinos can cause an imbalance. Misreconstruction and acceptance losses can also do so. An auxiliary charged-lepton tag supplies the flavour information in our recoil exercise. We show a visible recoil cluster and no trajectory for the unseen particle. For W → ℓν the observable is transverse mass, m_T² = 2 p_T(ℓ) E_T^miss [1 − cos(Δφ)], under the massless approximation. See [ATLAS on measuring the W mass](https://atlas.cern/updates/briefing/measuring-w-boson-mass).
- The [two-photon event](images/higgs-event.png) uses m² = 2 E₁ E₂ [1 − cos(θ)] for back-to-back photons of 62.55 GeV each. The requested examples use 125.1 GeV for H and 172.7 GeV for t. These example reconstructions differ from the 2024 averages above. Identifying a sample earns a card. Claiming an actual resonance requires many events and background studies, as in the [ATLAS mass measurement](https://atlas.cern/updates/briefing/precise-measurement-higgs-boson-mass/). The Higgs field gives mass to W, Z and charged fermions through their couplings. Most of a proton's mass comes from strong-interaction dynamics. See [CERN on the Higgs field](https://home.cern/science/physics/higgs-boson).

The drawings project illustrative objects into the transverse plane. For nonresonant exercises a representative visible energy is sampled uniformly in [0.34, 0.48) × √s. The τ exercise uses 0.65 of that as missing energy. W events use equal back-to-back transverse momenta sampled in [0.38, 0.50) × m_W. Tower heights compress the energy range logarithmically. Track curvature, multiplicities, relative jet widths, beam speeds, flash duration and FE costs are teaching choices. There is no simulation of a full final state, detector material or detector resolution.

对撞机的六个能档各自记录抽样进度。每轮覆盖该档全部可达粒子，各种粒子的出现频率经过教学调整。顶夸克题采用成对产生的门槛。W、Z、希格斯题采用单共振的质量下限。100 GeV 与 250 GeV 之间没有中间档，所以在 250 GeV 档才会遇到希格斯。真实反应还受初态、伴随粒子和末态强子的限制。

径迹室记录带电轨迹，电磁量能器和强子量能器显示不同的簇射，缪子室捕捉穿透信号。色禁闭使夸克和胶子最终表现为强子喷注。顶夸克通常先衰变。喷注宽度只能提供统计线索，教学题额外给出标签。红箭头表示可见横向动量矢量和的反向。中微子逃逸和漏测都可产生不平衡。W 题使用横质量，双光子题使用不变质量。单个合成事例只能用于练习判读。现实中的粒子发现还要统计大量事例并研究背景。

实验 16 需要各答对一例带电径迹（μ 或 τ）、电磁簇射（电子或光子）、强子喷注（夸克或胶子）和不可见反冲（中微子）。同一个电子不会同时计入两项。实验 17 要在 250 或 500 GeV 档指认希格斯。两项实验可以独立完成，展示墙另记 17 项收藏。

## WP-14 · Classroom and server timing / 园区与刻耗时

The [classroom](images/classroom.png) uses the same sources, shields, device inventories, multiblock patterns and observers as the individual labs. The command warms the pool with the reference control input and supplies startup buffers for the powered stations. Placing it awards no observations. A working pool can earn a nearby player progress while they visit another bench. For experiment 01 take the counter outside the 24-block search radius of **every** source. A low reading behind a barrier still has sources in range.

[园区入口](images/classroom-entry.png)的提示对应游戏内 24 格的探测范围。测本底时，请离开所有源。站在铅墙后方得到的低读数仍可能含有附近源的贡献。建造命令只布置和预热设备，实验记录仍由服务端根据实际观测发放。

### Reproducing the timings / 复测

Measured locally on Windows 11, Intel Core Ultra 7 270K Plus, Java 21.0.13, Minecraft 1.21.1 and NeoForge 21.1.215. Both samples used a nominal 20 ticks per second (50 ms per tick). Durations below are milliseconds. Each percentile uses the nearest rank.

| Workload / 负载 | Count | Mean | P50 | P95 | P99 | Max |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| Warm simulation / 热身后组合计算 | 3,000 | 0.023789 | 0.0212 | 0.0250 | 0.0643 | 4.0670 |
| Integrated server / 园区集成服务器 | 600 | 1.459672 | 1.2859 | 1.8326 | 7.5906 | 12.1107 |

- [SimulationPerformanceTest](../src/test/java/com/nucleolab/physics/SimulationPerformanceTest.java) starts from a warm 3×3 pool and a cold D–T plasma at 5 T and 20 MW. Each step evaluates 100 seeded, multichannel sources against a moving detector with water, concrete, glass and lead along 3D rays. It advances both simulators by 0.05 game seconds. After 2,000 JVM warm-up iterations it restarts the sequence, times each step with `System.nanoTime()` and replays all 3,000 results for exact equality outside the timer. The clean build’s P95 used 0.050% of the nominal tick budget. This measures one detector, with no chunk access, network or rendering. See [the repeat command](DEVELOPMENT.md).
- Live [campus](images/classroom.png) in a fresh flat, peaceful world, one player, view distance 6 and simulation distance 5 chunks. The pool, D–T machine and open-air chamber with a 0.5 T coil were active. The collider was idle. After setup and warm-up, a temporary client-side QA listener sampled the integrated server’s `getTickTimesNanos()[getTickCount() % 100]` on each post-tick event. It measured 600 successive intervals in 30.001488 wall seconds, **19.999 TPS**. No sampled tick took 50 ms. The measurement excludes initial placement and the normal idle wait between ticks. The listener is absent from the mod.

组合测试在同一线程上计算 100 个混合源到一个移动探头的三维屏蔽，并推进池式堆与托卡马克。每次重放逐项对照所有读数。实机测试另用单人超平坦世界，池式堆、氘氚聚变和云室运行，对撞机待机。连续 600 刻用时 30.001488 秒，平均 19.999 TPS。前者用于衡量模拟计算，后者包含已加载世界的服务端处理。两者都不能推算多人服、其他模组组合或区块生成期间的帧率与负载。


## WP-15 · Orthogonal Modular Reactor Taxonomy & Power Island / 巨型模块化堆型与动力岛物理

### Three additional core nuclides (29 → 32) / 新增三种核心核素

- **Pa-233 (`pa233`)**: Z = 91, A = 233, real half-life `26.975 d` (IAEA LiveChart / ENSDF), β⁻ → `u233` with prominent `0.311904 MeV` gamma (`38.5%`). Game half-life `84 s`. Paired with intermediate daughter `th233` (`21.83 min` real, `28 s` game) from `Th-232(n,γ)Th-233`.
- **U-233 (`u233`, fissile)**: Z = 92, A = 233, real half-life `159,200 a`, α → `th229`, closing the `4n + 1` chain through `th229 → ra225 → ac225 → fr221 → at217 → bi213 → (po213 / tl209) → pb209 → bi209`. Real Bi-209 has an ultra-long α half-life (~`2.01 × 10¹⁹ a`); the teaching table treats it as a stable chain endpoint.
- **N-16 (`n16`)**: Z = 7, A = 16, real half-life `7.13 s` (`12 s` game), β⁻ → stable `o16` with signature `6.12863 MeV` (`67.0%`) and `7.11515 MeV` (`4.9%`) gamma rays. Produced by fast-neutron activation `O-16(n,p)N-16` in water-cooled reactors, illustrating why direct-cycle BWR turbine halls require biological shielding during operation yet clear within minutes of shutdown.

### Orthogonal Classification & Multi-Spectrum Kinetics / 正交堆型分类与多能谱动力学

Nuclear reactor architectures are classified along four independent axes rather than a single flat list:
1. **Neutron Spectrum (`NeutronSpectrum`)**: `THERMAL` (moderated by light water, heavy water, or graphite) vs `FAST` (unmoderated; high fission-to-capture ratio enables breeding `BR > 1` with fertile blankets and reduces `Xe-135` poisoning sensitivity to ~6% of thermal values because fast-neutron capture cross-sections on Xe-135 are orders of magnitude lower).
2. **Coolant & Fuel Form (`CoolantType` × `FuelRoute`)**: Pressurized water (`15.5 MPa`, subcooled non-boiling core), Boiling water (`7.0 MPa`, in-core steam void + direct-cycle `N-16`), Heavy water (enables `NATURAL_URANIUM` criticality), Helium gas (HTGR/VHTR & GFR), Liquid sodium (`0.2 MPa`, requires an intermediate sodium loop to prevent exothermic sodium–water reactions in the steam generator), Lead–bismuth (`LFR`, chemically inert with water), Molten fluoride salt (`0.1 MPa` atmospheric pressure, carrier for `Th-232/U-233` cycle with passive `FreezePlug` drainage above `1020 K`), and Supercritical water (`25.0 MPa`, no boiling phase boundary).
3. **Engineering Mission (`ReactorPurpose`)**: Commercial power, compact naval propulsion, research/test, or fissile breeder/production.
4. **Generation IV International Forum (GIF) Reference Systems**: VHTR, MSR (thermal or fast), SFR, LFR, GFR, and SCWR.

### Power Island & Cooling Tower / 动力岛与冷却塔

`PowerIslandSimulator` models primary pump flow (`0–1800 RPM`), multi-stage giant turbine rotational inertia (`0–3600 RPM`, smooth spin-up and coast-down), Carnot-inspired thermal efficiency scaling with outlet temperature and turbine stage count, and condenser cooling tower heat rejection. Adding a hyperbolic cooling tower lowers the condensation sink temperature (`358 K → 308 K` teaching scale), boosting electrical output and emitting clean, non-radioactive white water vapor.


## WP-16 · Monumental Steve-Scale Vessels, Piping & Passive Drain / 写实比例压力容器与管道系统

- **Realistic Steve Scale (1 block = 1 m, Steve = 1.8 m)**: Flagship commercial vessels measure `7 × 11 × 7` blocks plus 4-meter roof-mounted CRDM drive towers (`15 m` total height), paired with `3 × 9 × 3` PWR pressurizers, `3 × 5 × 3` centrifugal primary pumps (with 2.6 m top flywheels), `5 × 11 × 5` U-tube steam generators / intermediate sodium heat exchangers, and `7 × 4 × 7` wide-flat underground MSR salt drain halls.
- **PWR Subcooling Margin**: At nominal `15.5 MPa`, saturation temperature is `618 K` (`345 °C`); the simulator targets `575 K` (`302 °C`) nominal core temperature, maintaining a clear subcooling margin (`voidFraction == 0`) while a missing pressurizer drops pressure and blocks startup (`pwr_needs_pressurizer`).
- **MSR Passive Freeze Plug**: Melting the bottom freeze plug (above `1020 K` or via operator safety test) drains the liquid fuel salt by gravity into the wide underground tank where high neutron leakage terminates fission passively (`k_eff = 0`, zero electric power required).
- **SFR Intermediate Sodium Loop**: `PlantTopologyScanner` traces primary coolant independently from secondary circuits; connecting liquid sodium directly to a water steam generator without an `Intermediate Sodium Heat Exchanger` triggers the `sodium_water_hazard` interlock.

## WP-17 · Giant Multi-Stage Rotating Turbine-Generator & Hyperbolic Cooling Tower / 巨型旋转汽轮机与双曲线冷却塔

- **Monumental Rotating Turbine-Generator (`5 × 5 × 15` to `7 × 7 × 21`)**: Built along a horizontal centerline of forged shafts (`turbine_shaft`), multi-stage angled steel/brass blade wheels (`turbine_blade_rotor`, `3.84 m` rotor diameter inside the `5 × 5 × 15` flagship shell), and rear copper generator stator coils (`generator_coil_block`). Rendered with pure-NeoForge 3D `BlockEntityRenderer` (`GiantTurbineRenderer`) spinning smoothly at `0–3600 RPM` with zero third-party animation or Create dependencies. Exports high-capacity FE via standard NeoForge `Capabilities.EnergyStorage.BLOCK` at both the front controller and rear generator tail.
- **Direct-Cycle BWR vs Isolated Secondary Loop Radiation**: In a direct-cycle BWR (no steam generator), reactor steam enters the turbine directly and carries fast-neutron-activated `N-16` (`t_1/2 = 7.13 s`, `6.13 MeV` γ), creating a live Geiger reading around the turbine hall that decays rapidly after SCRAM. In PWR, MSR, and SFR plants, the steam generator isolates primary radioactivity so the turbine hall and condenser stay at zero reactor gamma.
- **Mathematical Hyperbolic Cooling Tower (`15 × 21 × 15`)**: Constructed using the exact hyperbola $r(y) = 4.4\sqrt{1 + ((y - 14)/11.2)^2}$ with open walkable cardinal colonnade arches (`y = 0..2`) entering the condensation rain hall and an open sky crown at `y = 20`. Connecting exhaust pipes from the turbine to `condenser_basin` drops the condensation sink temperature (`358 K → 308 K` teaching scale), raising Rankine thermal efficiency and emitting a towering 15 m clean white water-vapor cloud plume (strictly non-radioactive).

## WP-18 · Four Monumental Flagship Stations, Reactor Atlas & 4-Plant Benchmark / 四座巨型示范电站、堆型图谱与性能基准

- **Four Walkable Flagship Stations (`/nucleolab demo pwr_plant|bwr_plant|msr_plant|sfr_plant`)**: Each places a full realistic Steve-scale nuclear power station (`7 × 11 × 7` RPV + 5 roof CRDM towers = `15 m`, primary pumps, `3 × 9 × 3` pressurizer or `7 × 4 × 7` underground MSR drain hall, `3 × 11 × 3` SG / IHX towers, `5 × 5 × 15` rotating turbine-generator, rear FE buffer, and `15 × 21 × 15` hyperbolic cooling tower). Placement checks every solid block and the cooling tower's 21 m open sky crown before writing a single block, and awards zero free notebook progress until the player inspects or operates the plant.
- **Orthogonal Reactor Engineering Atlas & Stage 4 Experiments (18–21)**: Expands the notebook to 6 tabs (adding `Reactor Atlas` / `堆型图谱` cataloging all 11 real-world archetypes by Thermal vs Fast neutron spectrum and GIF Gen-IV status) and 21 total experiments (`exp_18`–`exp_21`), while keeping `PlayerDiscoveryData` backward-compatible with `0.1.0-mvp`, `0.2.0`, and `1.0.0` saves (`reactor_archetypes` defaults to empty).
- **4-Plant Warm-JVM Kernel Benchmark (`PlantPerformanceTest`)**: Simultaneously advancing all four monumental flagship reactors (`PWR`, `BWR`, `Thorium MSR`, `Fast SFR`) plus four power islands for 3,000 timed steps (after 2,000 warm-up steps) with exact deterministic replay averaged **0.006242 ms** per step (`P50 = 0.0060 ms`, `P95 = 0.0068 ms`, `P99 = 0.0082 ms` — `< 0.015%` of a 50 ms server tick).

## WP-19 · Thermal Spectrum Expansion: PHWR/CANDU, HTGR/VHTR & RBMK / 热谱拓展：重水堆、超高温气冷堆与 RBMK 正空泡教学

- **PHWR / CANDU Heavy-Water Reactor (`fuel_column_natural_u` + `moderator_heavy_water_column` + `HEAVY_WATER` + `online_refuel_machine`)**: Because heavy water ($\text{D}_2\text{O}$) has orders-of-magnitude lower parasitic neutron capture than light water, unenriched natural uranium (`0.72% U-235`) reaches criticality (`+0.045` heavy-water moderation bonus in `ModularReactorSimulator.coldKeff`), whereas light water + natural uranium is rejected (`natural_u_needs_heavy_water`). Attaching `online_refuel_machine` enables CANDU-style **online refueling at full power**, resetting `fuelDepletion` without stopping the core or tripping SCRAM.
- **HTGR / VHTR TRISO Pebble Bed (`fuel_column_triso` + `moderator_graphite_column` + `HELIUM_GAS` + `process_heat_reformer`)**: Ceramic-coated TRISO fuel sustains a teaching trip ceiling of `1520 K` and nominal helium outlet temperatures above `950–1100 K`, boosting Rankine/Brayton efficiency above `40%` while simultaneously driving `process_heat_reformer` above `850 K` to synthesize clean industrial `hydrogen_cell` canisters.
- **RBMK Graphite-Water Positive-Void Lesson (`fuel_column_leu` + `moderator_graphite_column` + `BOILING_WATER`)**: Decoupling graphite moderation from boiling light-water cooling yields an explicit **positive void reactivity coefficient (`+0.024`)**. Cutting pump flow builds steam voids that raise $k_{\text{eff}}$ instead of damping power; the mandatory safety interlock catches the excursion cleanly (`statusCode = "scram"`) to teach why modern water-moderated LWRs rely on negative void feedback (no destructive explosions).

## WP-20 · Complete GIF Generation-IV Systems & Naval Propulsion / 完备四代堆体系（LFR/GFR/SCWR）与舰船核动力

- **LFR Lead-Bismuth Fast Reactor (`LEAD_BISMUTH` + `MOX` + `FERTILE_BLANKET` + `coolant_heater_unit`)**: Chemically inert liquid lead-bismuth eutectic (`T_boil ≈ 1943 K`) eliminates the sodium–water reaction hazard, allowing a clean **direct 2-loop steam generator** without an intermediate heat exchanger (directly contrasting 3-loop SFR!). Because lead-bismuth melts at `~400 K`, the classifier requires a connected `coolant_heater_unit` freeze-protection trace heater (`lfr_needs_heater` if missing).
- **GFR Gas-Cooled Fast Reactor (`HELIUM_GAS` + `MOX` + `FERTILE_BLANKET`, unmoderated)**: Combines fast-spectrum `Pu-239` breeding (`BR > 1.05`) with chemically inert high-temperature helium cooling (`> 920–1050 K`), driving both high-efficiency turbines and industrial `process_heat_reformer` hydrogen synthesis.
- **SCWR Supercritical Water-Cooled Reactor (`SUPERCRITICAL_WATER` at `25.0 MPa` + `PRESSURIZER`)**: Above water's thermodynamic critical point (`22.1 MPa`, `647 K`), coolant transitions smoothly from dense fluid to supercritical steam with **zero boiling phase boundary** (`voidFraction == 0.0` at `> 680 K`), operating in a direct once-through cycle (no steam generator) with significantly higher Rankine efficiency than subcritical PWRs.
- **Compact Naval Propulsion Purpose (`ReactorPurpose.POWER_NAVAL_COMPACT`)**: Pairing `fuel_column_naval_compact` (`HEU_COMPACT`) inside a compact `5 × 7 × 5` pressurized vessel classifies as submarine/carrier naval nuclear propulsion (`POWER_NAVAL_COMPACT`), contrasting compact power-dense propulsion cores directly against monumental `7 × 11 × 7`–`13 × 17 × 13` commercial utility stations.

## WP-21 · Seven Part 2 Flagship Stations, Experiments 22–25 & Complete 11/11 Reactor Atlas / 二期七座示范电站、实验 22–25 与完备 11/11 堆型图谱

- **Seven Additional Walkable Flagship Demos (`/nucleolab demo phwr_plant|vhtr_plant|rbmk_plant|lfr_plant|gfr_plant|scwr_plant|naval_reactor`)**: All six Part 2 monumental stations (`7 × 11 × 7` vessels + `5 × 5 × 15` turbines + `15 × 21 × 15` hyperbolic cooling towers) plus the compact `5 × 7 × 5` naval propulsion compartment (`5 × 5 × 11` turbine) validate unobstructed space (including open sky crown) before placing a single block and warm up through `ModularReactorSimulator` with zero free progress.
- **25 Guided Experiments & 11/11 Live Reactor Atlas**: Adds `exp_22_phwr_natural_uranium`, `exp_23_vhtr_process_heat`, `exp_24_rbmk_positive_void`, and multi-criterion `exp_25_gen_iv_portfolio` (`lfr` + `gfr` + `scwr`), upgrading Tab 6 (`ReactorAtlasView`) to track all **11/11 live archetypes** across Thermal and Fast neutron spectra.

## WP-22 · GIF Generation-IV Exhibition Park, 11-Plant Benchmark & Official `2.0.0` Release / 四代堆展园、11 堆并发基准与 `2.0.0` 正式版

- **GIF Generation-IV Exhibition Park (`/nucleolab gif_park`)**: Illuminated `35 × 43 × 16` walkable promenade showcasing all **six official GIF Generation-IV reference systems** (`VHTR`, `MSR`, `SFR`, `LFR`, `GFR`, `SCWR`) running live side-by-side with glowing bilingual signs and starter equipment chest. Verifies unobstructed blocks and promenade clearance before editing a single block and grants zero free discovery until inspected.
- **Full 11-Archetype Warm-JVM Kernel Benchmark (`AllElevenPlantsPerformanceTest`)**: Simultaneously stepping **all 11 real-world reactor archetypes** (`PWR`, `BWR`, `PHWR`, `VHTR`, `RBMK`, `TMSR`, `MSFR`, `SFR`, `LFR`, `GFR`, `SCWR`) plus **11 power islands** for 3,000 timed ticks (after 2,000 warm-up ticks) with exact field-by-field deterministic replay measured **mean `0.017148 ms`**, `P50 = 0.0171 ms`, `P95 = 0.0249 ms`, `P99 = 0.0649 ms`, `max = 0.4017 ms` (`0.050%` of a 50 ms server tick).

## WP-23 · Complete Fission Reactor Roster: $\text{CO}_2$ Magnox/AGR, Integral SMR & Production Pile (`2.1.0`) / 裂变全堆型收官：二氧化碳冷石墨堆、一体化 SMR 与专用生产堆

- **British $\text{CO}_2$-Cooled Graphite Magnox / AGR (`CoolantType.CARBON_DIOXIDE` + `MODERATOR_GRAPHITE` -> `ReactorArchetype.MAGNOX_AGR`)**:
  - **Realistic Monumental Vessel (`9 × 13 × 9` + 9 roof CRDM towers = `17 m` tall)**: Reflects the genuinely large core volume required by gas-cooled graphite reactors (Calder Hall / Magnox / AGR prestressed concrete pressure vessels) compared with `7 × 11 × 7` water-cooled commercial LWRs.
  - **Magnox vs AGR Cladding & Boudouard Gas Chemistry**: Pairing `NATURAL_URANIUM` with graphite and $\text{CO}_2$ receives the low-parasitic graphite moderation bonus (`+0.042` in `ModularReactorSimulator.coldKeff`) and models **Magnox** magnesium-alloy cladding operating near **`670 K` (`~397 °C`, `2.4 MPa`, trip `860 K`)**. Upgrading to `LEU` models the **Advanced Gas-Cooled Reactor (AGR)** with stainless-steel cladding operating near **`900 K` (`~627 °C`, `4.0 MPa`, trip `1040 K`)**, still capped below Helium VHTR (`1520 K`) by the graphite–$\text{CO}_2$ Boudouard radiolytic oxidation reaction ($\text{C} + \text{CO}_2 \rightleftharpoons 2\text{CO}$). Both support full-power **online refueling** via `online_refuel_machine`.
  - **Specific Fuel Burnup Scaling**: `fuelDepletion` scales with specific thermal power (`thermalMW / (140.0 * spec.scalePowerFactor())`), ensuring monumental `9 × 13 × 9` stations burn fuel at realistic rates proportional to their larger fuel inventory rather than faster than smaller cores.
- **Integral Small Modular Reactor (`ReactorArchetype.SMR_INTEGRAL`, `LoopTopology.INTEGRAL_PASSIVE`)**:
  - **Realistic Slender Integral Silhouette (`5 × 13 × 5` RPV + 4 m roof CRDM = `17 m` tall)**: Inspired by **ACP100 (Linglong One / 玲龙一号)** and **NuScale**, `PlantTopologyScanner` recognizes `STEAM_GENERATOR` and `PRESSURIZER` modules built directly inside the upper plenum (`y = coreTop+1 .. height-2`) above the compact lower core inside a tall slender vessel (`width == 5`, `height >= 11`).
  - **Zero External Primary Pipes & Passive Natural Circulation**: Because the entire primary loop lives inside the integral vessel, no external primary coolant pump or hot-leg pipe is required; buoyant thermal driving head sustains `0.90` nominal natural-circulation flow with zero subcooled void (`15.5 MPa`), routing clean secondary steam directly to a compact `5 × 5 × 11` turbine-generator and `15 × 21 × 15` cooling tower.
- **Dedicated Plutonium / Isotope Production Pile (`ReactorPurpose.PRODUCTION_BREEDER`, `/nucleolab demo production_reactor`)**:
  - **Monumental `9 × 11 × 9` Irradiation Core**: Surrounds an inner fast `MOX` driver with 40 outer `FERTILE_BLANKET` columns (`BR > 1.20`), deliberately omitting an electrical steam turbine. Primary/intermediate cooling dumps thermal power directly into a `15 × 21 × 15` hyperbolic cooling tower (`PowerIslandSimulator` generates a live cooling-tower vapor plume even when `turbineStageCount == 0`), while breeding a `pu239` sample into controller slot 0 alongside a bedside Nuclide Analyzer.
- **Full 13-Archetype Concurrent Warm-JVM Benchmark (`AllElevenPlantsPerformanceTest`)**: Upgraded to step **all 13 live reactor archetypes** (`PWR`, `BWR`, `SMR_INTEGRAL`, `PHWR`, `VHTR`, `MAGNOX_AGR`, `RBMK`, `TMSR`, `MSFR`, `SFR`, `LFR`, `GFR`, `SCWR`) plus **13 power islands** simultaneously for 3,000 timed steps (after 2,000 warm-up steps) with exact deterministic replay: **mean `0.019525 ms`**, `P50 = 0.0155 ms`, `P95 = 0.0329 ms`, `P99 = 0.0616 ms`, `max = 0.3276 ms` (`0.066%` of a 50 ms tick budget).

## WP-24 · Pure-Java Grand Fusion Experimental Facility Physics Kernel / 聚变大科学装置物理核

All fusion facilities modeled in `com.nucleolab.physics.fusionlab.*` are explicitly classified as **experimental science devices or engineering qualification platforms**, not commercial utility power plants.

- **Scientific Gain vs Wall-Plug Reality ($Q_{\text{plasma}}$ / $Q_{\text{target}}$ vs $Q_{\text{wall}}$)**: Every MCF simulator computes both scientific plasma gain $Q_{\text{plasma}} = P_{\text{fus}} / P_{\text{aux}}$ and engineering wall-plug gain $Q_{\text{wall}} = P_{\text{fus}} / P_{\text{wall}}$ (accounting for `55%` auxiliary heating efficiency plus resistive copper $I^2 R$ or superconducting cryoplant power). Most experimental devices (EAST, HL-3, J-TEXT, W7-X, KSTAR, NSTX-U, KTX, Mirror) primarily run non-tritium **D–D** plasmas ($Q_{\text{plasma}} \ll 1$) for confinement and control physics, whereas burning-plasma experiments (ITER, BEST, SPARC, JET) employ **D–T** fuel.
- **Exact SI Plasma $\beta$ and Route-Specific MHD Limits**: Uses the exact SI pressure ratio $\beta = 0.080535 \cdot n_{20} T_{\text{keV}} / B_T^2$:
  - **Superconducting Tokamak (`ITER`/`EAST`/`HL-3`/`BEST`/`KSTAR`, $\beta_{\lim} = 6.0\%$)**: Requires cryogenics; sustains steady-state H-mode past `1,000 s` with zero coil heating.
  - **Compact HTS High-Field Tokamak (`SPARC`, REBCO up to `12 T`)**: Strong $B$-field scaling raises confinement and $Q_{\text{plasma}} > 2$ inside a compact `9 × 7 × 9` footprint while keeping $\beta$ low.
  - **Copper-Coil Pulsed Tokamak (`J-TEXT`, up to `3.5 T`)**: Operates without cryogenics; resistive Joule heating caps pulse duration cleanly (`copper_overheat`).
  - **Stellarator (`W7-X`/`LHD`, $I_p = 0$)**: Zero net plasma current makes it immune to current-driven disruptions (soft radiative/MHD beta clamping instead of latched disruptions), and strictly requires external RF/NBI heating.
  - **Spherical Tokamak (`NSTX-U`/`MAST-U`/`EXL-50U`, aspect ratio $R/a < 1.8$)**: Cored-apple geometry sustains high $\beta$ up to `32%` without disruption.
  - **Reversed-Field Pinch (`KTX`/`RFX`/`MST`)**: Self-organized dynamo reverses the edge toroidal field ($F = B_\phi(a)/\langle B_\phi \rangle < 0$) at low external field with higher MHD fluctuation transport.
  - **Tandem Magnetic Mirror (`GDT`/`WHAM`)**: Open linear magnetic bottle governed by loss-cone fraction $\sin^2\theta_{\text{loss}} = 1 / R_m$; raising mirror ratio $R_m$ lowers end losses and increases $\tau_E$ and $T$.
- **Inertial Confinement & Engineering Platforms (`IcfPulseSimulator`, `CraftTestbedSimulator`)**:
  - **Laser ICF (`NIF`/`神光`/`LMJ`)**: Reproduces NIF's Dec 2022 scientific target ignition ($Q_{\text{target}} \approx 1.54$ at `2.05 MJ` indirect gold Hohlraum drive) alongside realistic laser wall-plug efficiency (`~0.65%`, $Q_{\text{wall}} \approx 0.01$).
  - **Z-Pinch (`Sandia Z`)**: Exact SI azimuthal field $B_\theta = \mu_0 I / (2\pi r)$ and magnetic pinch pressure $P_B = B_\theta^2 / (2\mu_0) \propto I^2 / r^2$ (`4800 T` and `91.7 MBar` at `24 MA`, `1.0 mm` stagnation radius).
  - **CRAFT Engineering Platform (`夸父`)**: Evaluates superconducting magnet quench margin (`≥ 45 kA` under cryo), tungsten divertor heat flux (`10–20 MW/m²`), and tritium breeding blanket ratio (`TBR ≥ 1.05`) without claiming plasma power generation.

## WP-25 · 1:1 Monumental Tokamaks & D-Shaped Volumetric Plasma / 1:1 写实巨型托卡马克与 D 形等离子体

- **Geometry-Driven Hardware Classification (`FusionFacilityScanner`)**: Scans sealed monumental cryostat structures (`5–19` m wide × `5–15` m tall × `5–21` m deep) and classifies magnet technology directly from physical coils (`fusion_toroidal_coil` LTS, `hts_rebco_coil` 12 T REBCO, `copper_tf_coil` water-cooled copper), requiring external `cryo_plant_unit` blocks for superconducting devices while allowing copper-coil devices (J-TEXT) to operate without cryogenics.
- **Honest Experimental Grid Consumption**: Unlike commercial fission stations, `FusionFacilityControllerBlockEntity` draws wall-plug electrical FE from adjacent/floor-flush energy buffers proportional to `wallPlugInputMW` (`55%` auxiliary heating efficiency + magnet Joule/cryo loads) and displays `Q_plasma` alongside `Q_wall` on `FusionFacilityScreen`.
- **Pure-NeoForge 3D Miller D-Shaped Plasma (`FusionFacilityRenderer`)**: Renders nested translucent flux surfaces following the authentic Miller equilibrium cross-section $R(\theta) = R_0 + a\cos(\theta + \delta\sin\theta)$, $Z(\theta) = \kappa a\sin\theta$ ($\kappa \approx 1.68$, $\delta \approx 0.36$) with animated $q=3$ helical field filaments, glowing tungsten divertor X-point strike ring, and tangential NBI beam glow.

## WP-26 · Non-Conventional Magnetic Confinement Geometries / 仿星器、球形环、反场箍缩与串级磁镜

- **Stellarator (`15 × 9 × 15`, W7-X / LHD)**: Built without a central solenoid using `twisted_stellarator_coil`. `FusionFacilityRenderer` renders a 5-fold pentagonal radial/vertical axis excursion ($R(\phi) = R_0 + 0.38\cos 5\phi$, $Z(\phi) = 0.24\sin 5\phi$) with a rotating elongated bean cross-section twisting by $5\phi/2$. Because $I_p = 0$, ohmic heating is unavailable (`no_heating` without NBI/RF injectors) and extreme plasma pressure saturates softly rather than triggering current-quench disruptions.
- **Spherical Tokamak (`11 × 9 × 11`, NSTX-U / MAST-U / EXL-50U)**: Built around a slender 1×1 `central_solenoid_block` post ($R/a \approx 1.45$). Renders a plump cored-apple plasma ($\kappa = 1.92$, $\delta = 0.48$) and sustains $> 14\%$–$32\%$ $\beta$ stably without disruption.
- **Reversed-Field Pinch (`13 × 5 × 13`, KTX / RFX / MST)**: Slim high-aspect-ratio copper torus without a central solenoid; renders forward-twisting inner core filaments ($+B_\phi$) surrounded by counter-rotating outer edge filaments ($-B_\phi$) whenever the self-organized dynamo yields $F < 0$.
- **Tandem Magnetic Mirror (`7 × 7 × 15`, GDT / WHAM)**: Open linear chamber pinched by heavy end-plug coil rings (`r(s) = r_{\text{mid}} / \sqrt{1 + (R_m - 1) s^4}`) with axial loss-cone end jets whose intensity scales as $1/R_m$.

## WP-27 · Eight Walkable MCF Demos, Tab 7 Fusion Atlas & 10-Route Fusion Benchmark (`3.0.0-alpha`) / 八座磁约束示范装置、聚变图谱与并发基准

- **Eight Walkable 1:1 MCF Flagship Demos**: `/nucleolab demo iter_tokamak`, `east_tokamak`, `sparc_tokamak`, `jtext_tokamak`, `stellarator_w7x`, `spherical_tokamak`, `rfp_ktx`, and `magnetic_mirror` each verify unobstructed air/entities before placing blocks, attach charged external grid FE buffers and glowing bilingual signs, and grant zero free notebook progress until the player inspects the operating facility console.
- **Tab 7 Fusion Atlas & Stage 5 Experiments (28–30)**: Extends `PlayerDiscoveryData` backward-compatibly with `optionalFieldOf("fusion_archetypes", Set.of())`, adds `exp_28_grand_tokamak`, `exp_29_stellarator_and_st`, and `exp_30_rfp_and_mirror`, and catalogs all 10 real-world fusion routes (7 live MCF + 3 Part 2 ICF/CRAFT) with explicit scientific non-commercial framing and real-world domestic & international facility references.
- **10-Fusion-Route Warm-JVM Benchmark (`FusionPerformanceTest`)**: Concurrently stepping all **8 MCF configurations** (`ITER`, `EAST`, `SPARC`, `J-TEXT`, `W7-X`, `NSTX-U`, `KTX`, `GDT Mirror`) plus periodic `Laser ICF`, `Z-Pinch`, and `CRAFT` evaluations for 3,000 timed steps (after 2,000 warm-up steps) with exact deterministic replay measured **mean `0.005382 ms`**, `P50 = 0.0042 ms`, `P95 = 0.0074 ms`, `P99 = 0.0189 ms`, `max = 0.1648 ms` (`0.011%` of a 50 ms server tick).

## WP-28 · 1:1 Laser Inertial Confinement Target Chamber Sphere (`NIF / 神光 / LMJ`) / 激光惯性约束靶室球壳

- **1:1 10-Meter Target Chamber (`11 × 11 × 11` hollow sphere)**: `LaserIcfScanner` verifies a true spherical shell (`R = 5 m`) built from `target_chamber_hull` / `vacuum_vessel_window` containing an open interior, a central `hohlraum_target_pedestal`, at least 4 symmetric `laser_beamline_port`s (`16+` for maximum implosion symmetry), and surrounding `pulsed_capacitor_bank` arrays.
- **Target Gain vs Wall-Plug Reality ($Q_{\text{target}}$ vs $Q_{\text{wall}}$)**: Firing a `2.05 MJ` Indirect Gold Hohlraum D–T shot with 16+ beamlines reproduces NIF's Dec 2022 scientific target ignition (`Q_target ≈ 1.54`, `E_fus > 3 MJ`) while displaying the realistic `~0.65%` flashlamp glass-laser wall-plug efficiency (`E_wall ≈ 315 MJ`, `Q_wall ≈ 0.010`), emitting a transient 14.1 MeV fast-neutron pulse and triggering converging 351 nm UV laser beams plus an expanding implosion flash in `LaserIcfRenderer`.

## WP-29 · Sandia Z-Pinch Pulsed-Power Deck & CRAFT (夸父) Engineering Platform / Z-箍缩脉冲平台与夸父工程设施

- **Radial Z-Pinch Pulsed-Power Deck (`13 × 7 × 13`, Sandia Z / 中国电磁驱动平台)**: Scans a 6 m radius circular deck containing `≥ 12` radial `marx_transmission_line` spokes, `≥ 8` perimeter `pulsed_capacitor_bank` units, and a 3+ m central `z_pinch_wire_array` column. Discharging `10–28 MA` computes exact SI azimuthal field $B_\theta = \mu_0 I / (2\pi r)$ and pinch pressure $P_B = B_\theta^2 / (2\mu_0) \propto I^2 / r^2$ (`4800 T` and `91.7 MBar` at `24 MA`, `1.0 mm` stagnation radius), animating 12 radial Marx surface-flashover arcs and an intense transient X-ray burst.
- **CRAFT (夸父) Fusion Engineering Research Hall (`15 × 9 × 13`)**: Deliberately implements **no** `RadiationEmitter` and performs zero plasma ignition, teaching that commercial fusion requires qualifying hardware engineering pillars alongside plasma physics: (1) superconducting TF/CS magnet quench margin (`≥ 15%` at `≥ 45 kA` under 4.2 K cryo), (2) tungsten divertor high-heat-flux survival (`10–20 MW/m²`, `T_peak ≤ 2150 K`), and (3) lithium tritium-breeding blanket self-sufficiency (`TBR ≥ 1.05`).

## WP-30 · Official `3.0.0` Release: Complete 10/10 Live Fusion Atlas, `/nucleolab fusion_park` & Benchmarks / `3.0.0` 正式版：10/10 聚变图谱、聚变综合展园与全性能基准

- **Complete 10/10 Live Fusion Atlas & 33 Guided Experiments**: Flips `LASER_ICF`, `Z_PINCH`, and `CRAFT_ENGINEERING` to live, adds `/nucleolab demo laser_icf_nif`, `z_pinch`, and `craft_platform`, adds Stage 5 experiments `exp_31_laser_icf_ignition`, `exp_32_z_pinch_pressure`, and `exp_33_craft_engineering`, and adds the illuminated `35 × 42 × 12` walkable `/nucleolab fusion_park` exhibition boulevard running 6 live facilities across MCF, ICF, and CRAFT side-by-side (with full promenade & structure obstruction checks and zero free progress).
- **Official `3.0.0` Clean-Build Warm-JVM Benchmarks**:
  - `FusionPerformanceTest` (8 MCF + Laser ICF + Z-Pinch + CRAFT, `n = 3,000`, exact replay): **mean `0.004440 ms`**, `P50 = 0.0042 ms`, `P95 = 0.0072 ms`, `P99 = 0.0104 ms`, `max = 0.2396 ms` (`0.009%` of a 50 ms tick).
  - `AllElevenPlantsPerformanceTest` (all 13 fission reactors + 13 power islands, `n = 3,000`, exact replay): **mean `0.027858 ms`**, `P50 = 0.0273 ms`, `P95 = 0.0377 ms`, `P99 = 0.0850 ms`, `max = 0.4533 ms` (`0.056%` of a 50 ms tick).

## WP-31 · Pure-Java Three-Generation Detector & Gamma Spectroscopy Kernel + Tritium (`H-3`) / 纯 Java 三代辐射探测器与 γ 能谱物理内核

- **Tritium (`H-3`) Added to Core Nuclide Chart (`33` core nuclides)**: `h3` (`12.32 a` real half-life, `360 s` game half-life, `5.68 keV` mean β⁻ / `18.6 keV` endpoint → stable `he3`) provides the authentic ultra-low-energy beta target that requires 4π Liquid Scintillation Counting (LSC).
- **Unified 10-Entry Detector Taxonomy (`DetectorArchetype`)**: Catalogs Gas-Filled (`ionization_chamber`, `proportional_counter`, `geiger_muller`), Scintillation (`plastic_scintillator`, `liquid_scintillator`, `csi_tl`, `nai_tl`, `bgo`, `lyso_ce`), and 77 K Semiconductor (`hpge_semiconductor`) detectors with real reference densities, effective atomic numbers $Z_{\text{eff}}$, refractive indices, light yields (`ph/MeV`), decay times (`ns`), emission wavelengths (`nm`), hygroscopicity, and natural `Lu-176` intrinsic activity (`LYSO(Ce)`).
- **Crystal Growth & Optical-Chain Failure Physics (`CrystalGrowthSimulator`, `OpticalChainModel`)**:
  - **Organic Polymerization & LSC**: Deoxygenation via inert $\text{Ar}/\text{N}_2$ purge prevents oxygen quenching (`~55%` yield loss); thermal annealing relieves stress.
  - **Bridgman (`NaI(Tl)`, `CsI(Tl)`) & Czochralski (`LYSO(Ce)`, `BGO`)**: Enforces melt temperature, thermal gradient (`K/cm`), pull/lowering speed (`mm/h`), rotation (`rpm`), and ppm dopant windows (`Tl` `1000 ppm`, `Ce` `1500 ppm` with both under-doping and concentration quenching). Off-gradient growth produces cracked polycrystals.
  - **Optical Chain & Readout (`PhotodetectorType`)**: Models $\text{BaSO}_4$/PTFE reflectance, Fresnel + Total Internal Reflection (TIR) air-gap loss when silicone optical coupling grease is omitted (`arcsin(1/n)` loses `>55%` of photons and sharply worsens FWHM), wavelength-dependent QE/PDE matching (`Bialkali PMT` peaking at `415 nm` vs `SiPM` broad `420–550 nm` efficiency), unsealed `NaI(Tl)` hygroscopic deliquescence ruin, ambient-light flooding without a light-tight enclosure, and PMT `V^7` high-voltage gain drift.
- **256-Bin Multi-Channel Analyzer (`GammaSpectrumSimulator`, `McaCalibration`)**: Synthesizes gamma spectra directly from `NuclideRegistry` ENSDF lines (including secular-equilibrium `Cs-137 → Ba-137m 661.657 keV`), combining `3"×3"` effective full-energy photopeaks, exact kinematic Compton edge $E_C = 2E^2 / (511 + 2E)$ (`477.3 keV` for `Cs-137`), backscatter peak ($E - E_C$), pair-production single/double escape peaks ($E - 511 / 1022\text{ keV}$), `LYSO(Ce)` natural `Lu-176` (`202 / 307 keV`) self-background, and 4π LSC low-energy beta distributions (`H-3`, `C-14`). Requires two-point `Cs-137` + `Co-60` calibration and stable HV before identifying unknown isotopes, and honestly reports `u235_or_ra226` ambiguity for scintillators on `185.7` vs `186.2 keV` (reserved for `HPGe` in Part 2).

## WP-32 · 3×5×3 Single-Crystal Furnace & Scintillation Cleanroom Line / 单晶生长炉与光学封装洁净产线

- **3×5×3 Vertical Single-Crystal Furnace (`CrystalFurnaceScanner`, `CrystalFurnaceControllerBlockEntity`, `CrystalFurnaceRenderer`)**: Validates a 3×5×3 vertical thermal-gradient furnace with hollow central shaft and glass viewports. Supports **Bridgman crucible lowering** (`NaI(Tl)`, `CsI(Tl)`) with a standard cap and **Czochralski high-temperature rotary pulling** (`BGO`, `LYSO(Ce)`) strictly interlocked to mounting `crystal_puller_head` on top. Exposes standard NeoForge `ItemHandler`, `EnergyStorage`, `FluidHandler` (accepting inert argon/nitrogen gas pipes in addition to `inert_gas_cylinder`), and analog comparator telemetry (`0–15`).
- **Organic Polymerization, LSC Prep, Optical Polishing & Dry Inert Glovebox**: `polymerization_bench` models oxygen quenching whenever inert purge gas is omitted; `optical_polishing_bench` applies mirror polishing and optional $\text{BaSO}_4$ diffuse reflection; `glovebox_assembly_bench` previews live `OpticalChainModel` resolution and lets players intentionally omit silicone coupling grease, hermetic Al/Be window sealing, or light-tight housing to test real optical/hygroscopic failure physics. Unsealed `NaI(Tl)` billets and probes actively absorb ambient humidity (accelerated `4.5×` in rain) until turning white and permanently ruined.

## WP-33 · Low-Background Lead-Shielded MCA Spectrometer & Handheld RIID / 低本底铅室 MCA γ 能谱仪与便携谱仪

- **3×3×3 Low-Background Lead Castle (`McaCastleScanner`, `McaSpectrometerBlockEntity`, `McaSpectrometerScreen`, `McaCastleRenderer`)**: Surrounding the measurement cavity with `mca_lead_castle` / `lead_block` / `heavy_concrete` (and an optional front `lead_glass` viewing window) suppresses external room `K-40` and continuum background by `94%` while also supplying real `ShieldingProfile.LEAD` attenuation in `RadiationField`.
- **Mandatory Two-Point Calibration & Live 256-Bin Plot**: Displays live 256-channel spectra in Linear or Log scale. Probes cannot identify unknown isotopes until calibrated sequentially with `¹³⁷Cs` (`661.7 keV`) and `⁶⁰Co` (`1332.5 keV`), which stores linear calibration parameters and measured `FWHM @ 662 keV` persistently on the probe item and enables exporting portable `spectrum_data_card` reports. Interactive HV offset (`-4%` to `+4%`) and ripple switches reproduce real PMT $V^7$ gain drift breaking isotope ID, while unshielded light floods probes missing light-tight housings.
- **Portable Handheld Gamma Spectrometer (`handheld_gamma_spectrometer`)**: Accepts calibrated probes (e.g., `CsI(Tl)+SiPM` or `NaI(Tl)+PMT`), upgrading the blind Stage 1 G-M tube into a field Radioisotope Identification Device (RIID) capable of resolving offhand sample photopeaks and reporting local γ dose rate and resolution.

## WP-34 · Optional Soft Compatibility, Tab 8 Detector Atlas, `/nucleolab demo detector_lab` & `4.0.0-alpha` Benchmark / 软兼容、探测图谱与性能基准

- **Zero Mandatory Dependencies + Optional Soft Compatibility**: Registers standard cross-mod `c:` item tags (`LabItemTags`), NeoForge `FluidHandler`/`ItemHandler`/`EnergyStorage` and comparator outputs on furnaces and MCA consoles, plus 8 `neoforge:mod_loaded`-guarded recipes (`compat/create/*`, `compat/ae2/*`, `compat/tconstruct/*`) verified to load cleanly with zero errors in standalone instances.
- **Tab 8 Detector Atlas & Stage 6 Experiments (`exp_34`–`exp_37`)**: Extends `PlayerDiscoveryData` backward-compatibly (`optionalFieldOf("detector_archetypes", Set.of())`), cataloging all 10 unified radiation detector types across Gas-Filled, Scintillation (all 6 live in Part 1), and 77 K HPGe Semiconductor (Part 2), alongside walkable `/nucleolab demo detector_lab` (equipped with both healthy and faulty comparison probes).
- **6-Route 256-Bin MCA Benchmark (`DetectorPerformanceTest`)**: Concurrently evaluating all 6 live scintillation routes (`Plastic`, `LSC`, `CsI(Tl)`, `NaI(Tl)`, `BGO`, `LYSO(Ce)`) through `OpticalChainModel` + 256-bin `GammaSpectrumSimulator` for `n = 3,000` timed steps (after `2,000` warm-up steps) with bit-for-bit exact deterministic replay measured **mean `0.141205 ms`**, `P50 = 0.1177 ms`, `P95 = 0.2961 ms`, `P99 = 0.4566 ms`, `max = 5.7050 ms` (`0.28%` of a 50 ms server tick).

## WP-35 · Complete Three-Class Gas-Filled Detector Craft, Wiring & Plateau Curves / 三类气体探测器全工艺、接线与坪曲线

- **Six-Region Townsend Gas Multiplication (`GasDetectorSimulator`)**: Models the full `0–1500 V` curve spanning Recombination (`<45 V`), Ionization Saturation (`45–340 V`, $M=1$), Proportional (`340–760 V`, $M=10^0\text{–}10^4$), Limited Proportional (`760–920 V`), Geiger-Müller Avalanche Plateau (`920–1240 V`, $M \approx 10^8$), and Continuous Breakdown Discharge.
- **Distinct Hardware & Wiring Topologies**:
  - **Ionization Chamber**: High-purity graphite cathode + **equipotential Guard Ring** shunting surface leakage down to `~4.5 fA` (omitting Guard Ring spikes dark current `>800 fA`), DC electrometer readout **without** a blocking capacitor, and `0 µs` dead time (no high-flux saturation).
  - **Proportional Counter**: Polished metal cylinder + centered `10–50 µm` tungsten anode wire (`≥85%` concentricity), high-vacuum bakeout outgassing, and P-10 (`90% Ar / 10% CH₄`) gas fill; supports both **Scheme A** (Anode `+HV` + blocking capacitor) and **Scheme B** (Cathode `-HV`, near-ground anode readout) with α/β pulse-height discrimination.
  - **G-M Tube (Halogen vs Organic Quench)**: Requires quench gas (`Ar + Halogen` long-life or `Ar + Organic` finite-life) to halt UV secondary discharge; measures plateau width (`≥150 V`) and slope (`≤6%/100 V`), and models real non-paralyzable dead-time count loss $m = n / (1 + n\tau)$ (`160–240 µs`, losing `>60%` of counts at `15,000 cps`).

## WP-36 · 77 K Liquid-Nitrogen Cooled `HPGe` Semiconductor Gamma Spectrometer / 77 K 液氮高纯锗半导体谱仪

- **Direct Electron-Hole Collection (`HpgeDetectorSimulator`)**: Bypassing the optical scintillation chain with $W = 2.96\text{ eV/pair}$ and Fano factor $F = 0.11$ yields `~1.3 keV` (`~0.19%`) FWHM at `662 keV` and `~0.85 keV` at `186 keV` — roughly **35× sharper than `NaI(Tl)`**.
- **0.67 eV Bandgap Thermal Interlock (`3×3×4` LN₂ Cryostat)**: Exponential thermal dark leakage ($I_{\text{leak}} \propto T^{3/2} \exp(-E_g / 2k_B T)$) forces the `3×3×4` `hpge_cryostat_controller` + `ln2_dewar_tank` + `hpge_detector_head` vault to interlock `+3500 V` HV bias OFF above `105 K` until cooled to `77.4 K` with `liquid_nitrogen_canister` (or external LN₂ fluid pipes via `FluidHandler`).
- **Signature Doublet Splitting (`180–192 keV` Zoom Window)**: At `77.4 K`, HPGe cleanly resolves `U-235` (`185.715 keV`) from `Ra-226` (`186.211 keV`) (and mixed `u235+ra226`), overlaid on `HpgeSpectrometerScreen` against a broad `22 keV` `NaI(Tl)` reference envelope. All **10/10** unified detectors are now live.

## WP-37 · Official `4.0.0` Release: `/nucleolab detector_park`, 14 Optional Compat Recipes & All-10 Detector Benchmark / `4.0.0` 正式版：三代探测器展厅与全系性能基准

- **Three-Generation Science Exhibition Hall (`/nucleolab detector_park`)**: Walkable `25 × 20 × 7` illuminated hall displaying all three detector generations side by side — Gas Hall (Ionization Chamber `180 V` + Guard Ring, P-10 Proportional Counter `620 V`, Halogen G-M `1050 V`, plus faulty comparison tubes), Scintillation Cleanroom (Bridgman & Czochralski `3×5×3` furnaces, Polymerization/Polishing/Glovebox line), and the direct resolution showdown placing a `3×3×3` Lead Castle `NaI(Tl)` MCA (`"u235_or_ra226"` unresolved) right beside a `3×3×4` 77 K LN₂ `HPGe` Cryostat cleanly splitting `U-235` (`185.7 keV`) and `Ra-226` (`186.2 keV`). Grants zero free discoveries until operated/calibrated, completing Stage 6 Experiments `exp_38`–`exp_40` (**40 total**) and **10/10** Tab 8 Detector Atlas mastery.
- **Zero Mandatory Dependencies + 14 Optional Soft-Compat Recipes**: Expands `neoforge:mod_loaded` conditional recipes to 14 (5 Create, 5 AE2, 4 Tinkers' Construct) covering crystal pullers, polishing benches, gas fabricators, P-10 valves, MCA/HPGe/gas test benches, SiPM sensors, ceramic feedthroughs, and Guard Rings, while keeping standalone progression 100% playable.
- **Official `4.0.0` Clean-Build Warm-JVM Benchmarks (`n = 3,000`, bit-for-bit exact deterministic replay)**:
  - `DetectorPerformanceTest` (**ALL 10/10 Gas + Scintillator + 77 K HPGe detectors**): **mean `0.231788 ms`**, `P50 = 0.1865 ms`, `P95 = 0.5229 ms`, `P99 = 0.7189 ms`, `max = 11.1071 ms` (`0.46%` mean / `1.05%` P95 of a 50 ms tick).
  - `FusionPerformanceTest` (10 fusion routes: 8 MCF + ICF + CRAFT): **mean `0.004579 ms`**, `P50 = 0.0041 ms`, `P95 = 0.0054 ms`, `P99 = 0.0110 ms`, `max = 0.1612 ms`.
  - `AllElevenPlantsPerformanceTest` (ALL 13 fission archetypes + 13 turbines): **mean `0.020922 ms`**, `P50 = 0.0216 ms`, `P95 = 0.0273 ms`, `P99 = 0.0808 ms`, `max = 0.3496 ms`.
  - `SimulationPerformanceTest` (100 radiation sources + pool reactor + tokamak): **mean `0.071112 ms`**, `P50 = 0.0623 ms`, `P95 = 0.1039 ms`, `P99 = 0.1603 ms`, `max = 5.3352 ms`.

## WP-38 · Pure-Java Semiconductor Detector Kernel (`SBD`, `Si PIN`, `CVD Diamond`, Upgraded `HPGe`) + `Am-241` & `Fe-55` / 半导体探测器物理内核与刻度源

- **Two New Semiconductor Calibration Core Nuclides (`33 → 35` core nuclides)**:
  - **`Am-241` (`am241`)**: `Z = 95, A = 241`, real half-life `432.2 a`, emits `5.4856 MeV` α (`84.8%`) and `59.54 keV` low-energy γ (`35.9%`) → `np237` (`2.144 × 10⁶ a` α → `pa233`, seamlessly extending the `4n + 1` Neptunium decay chain!). Serves as the classic α standard for Gold-Silicon SBD and CVD Diamond.
  - **`Fe-55` (`fe55`)**: `Z = 26, A = 55`, real half-life `2.737 a`, pure Electron Capture → stable `mn55`, emitting the sharp `5.899 keV` Mn K-α X-ray used to calibrate Silicon PIN and N-Type Thin-Window HPGe detectors.
- **Unified Semiconductor Depletion, Leakage & CSPA Physics (`SemiconductorDetectorSimulator`)**:
  - **Shared Principles**: Reverse bias establishes an active depleted sensitive volume ($d \propto \sqrt{\rho V_{\text{rev}}}$ in Si), radiation generates electron-hole pairs ($W_{\text{Si}} = 3.62\text{ eV/pair}$, $W_{\text{Diamond}} = 13.1\text{ eV/pair}$, $W_{\text{Ge}} = 2.96\text{ eV/pair}$), an **equipotential Guard Ring** shunts surface leakage away from the signal electrode, and charge pulses feed a **Charge-Sensitive Preamplifier (CSPA)** rather than a DC electrometer.
  - **Gold-Silicon Surface Barrier (`SBD_SILICON`)**: Ultra-thin `~30 nm` evaporated gold barrier on n-Si at `30–100 V` resolves `Am-241` `5.49 MeV` α (`<1%` FWHM); surface contamination/touch spikes leakage `>30×`, thick gold (`>65 nm`) degrades α energy & straggling, and thin silicon cannot stop MeV γ.
  - **Silicon PIN Diode (`SI_PIN`)**: High-resistivity intrinsic I-layer (`~12 kΩ·cm`) + $\text{SiO}_2$ surface passivation resolves `Fe-55` `5.90 keV` X-rays (`<0.45 keV` FWHM) and β emitters; damaged passivation spikes surface leakage `>500 nA`, and low resistivity leaves incomplete depletion.
  - **CVD Diamond (`CVD_DIAMOND`)**: `5.47 eV` ultra-wide bandgap keeps dark current `<0.03 nA` at `450 K` (`>10⁵×` lower than Boltzmann-collapsed Silicon `>5 µA`) with zero cryogenics, and sustains `>90%` CCE under `120×` high-fluence accelerator beams where silicon suffers radiation damage. Single-crystal `scCVD` (`CCE > 98%`) contrasts sharply against polycrystalline `pCVD` grain-boundary charge trapping (`CCE < 55%`).
  - **Upgraded `HpgeDetectorSimulator`**: Adds Dewar insulating-vacuum integrity check (vacuum breach triggers frost/thermal collapse `>5,000 nA` and HV interlock trip), **P-Type Coaxial vs N-Type Thin-Window** (`0.3 µm` contact extending sensitivity down to `5.9 keV Fe-55`), and **77.4 K LN₂ vs 95 K Mechanical Electrocooler** microphonic FWHM trade-off.

## WP-39 · 3×3×3 Microwave Plasma CVD Reactor, Cleanroom Fab/I-V Benches & HPGe Dewar Vacuum / CVD 金刚石反应腔、半导体洁净线与高纯锗杜瓦真空

- **`3×3×3` Microwave Plasma CVD Diamond Reactor (`CvdReactorScanner`, `CvdReactorBlockEntity`, `CvdReactorRenderer`)**: Runs 2.45 GHz $\text{CH}_4/\text{H}_2$ microwave plasma deposition with NeoForge `EnergyStorage` + `FluidHandler` gas-pipe compatibility. Growing within the optimal `1–4% CH₄`, `800–950 °C` window onto a `diamond_seed_substrate` yields single-crystal `sc_cvd_diamond_wafer` (`CCE > 98%`); omitting the seed or over-enriching methane produces polycrystalline `poly_cvd_diamond_wafer` with charge-trapping grain boundaries (`CCE < 55%`).
- **Cleanroom Fab & I-V / CSPA Stress Bench (`semiconductor_fab_bench`, `semiconductor_test_bench`)**: Fabricates and stress-tests Gold-Silicon SBD (bare-touch contamination, 30 nm vs 95 nm thick Au dead layer), Silicon PIN (high vs low resistivity I-layer, intact vs missing $\text{SiO}_2$ passivation), and CVD Diamond (`295 K` room vs `450 K` high-temp vs `120×` high-fluence accelerator beam), enforcing Guard Ring grounding and Charge-Sensitive Preamplifier (`CSPA`) readout while exporting `SpectrumDataCard` calibration logs.
- **Upgraded `3×3×4` HPGe Cryostat (`HpgeCryostatBlockEntity`, `HpgeSpectrometerScreen`)**: Adds live Dewar high-vacuum pumpdown & vacuum-loss frost interlock, P-Type Coaxial vs N-Type Thin-Window mode (`Fe-55 5.9 keV` X-ray response), and 77 K LN₂ vs 95 K Mechanical Electrocooler mode. All **13/13** detectors across Gas, Scintillation, and Semiconductor generations are now live.

## WP-40 · Official `4.1.0` Release: Complete 13/13 Detector Tech Tree, Semiconductor Wing & All-13 Benchmark / `4.1.0` 正式版：完整 13/13 三代探测体系与全性能基准

- **Expanded 4-Wing `/nucleolab detector_park` & Experiments `exp_41`–`exp_42` (`42` total)**: Adds the Semiconductor Cleanroom & CVD Diamond Wing (`3×3×3` MPCVD Reactor, Cleanroom Fab Bench, and 3 live I-V/CSPA Benches demonstrating Au-Si SBD `@ -60 V Am-241`, Silicon PIN `@ -160 V Fe-55`, and scCVD Diamond `@ -250 V 450 K` + faulty chip comparison barrel) inside the existing `25 × 20 × 7` exhibition hall, plus 20 total `neoforge:mod_loaded` optional soft-compat recipes (Create ×7, AE2 ×7, Tinkers' Construct ×6).
- **Official `4.1.0` Clean-Build Warm-JVM Benchmarks (`n = 3,000`, bit-for-bit exact deterministic replay)**:
  - `DetectorPerformanceTest` (**ALL 13/13 Gas + Scintillator + SBD/PIN/CVD + 77 K HPGe detectors**): **mean `0.242084 ms`**, `P50 = 0.1933 ms`, `P95 = 0.5318 ms`, `P99 = 0.8895 ms`, `max = 9.5399 ms` (`0.48%` mean / `1.06%` P95 of a 50 ms tick).
  - `FusionPerformanceTest` (10 fusion routes: 8 MCF + ICF + CRAFT): **mean `0.005175 ms`**, `P50 = 0.0039 ms`, `P95 = 0.0073 ms`, `P99 = 0.0194 ms`, `max = 0.2953 ms`.
  - `AllElevenPlantsPerformanceTest` (ALL 13 fission archetypes + 13 turbines): **mean `0.023194 ms`**, `P50 = 0.0152 ms`, `P95 = 0.0358 ms`, `P99 = 0.0769 ms`, `max = 0.4029 ms`.
  - `SimulationPerformanceTest` (100 radiation sources + pool reactor + tokamak): **mean `0.068126 ms`**, `P50 = 0.0605 ms`, `P95 = 0.1009 ms`, `P99 = 0.1606 ms`, `max = 0.5046 ms`.

## WP-41 · Pure-Java Neutron Detection, NIM Electronics & Nuclear I&C Control Kernel + `Au-198` / 中子探测、NIM 核电子学与核安全仪控物理内核

- **Gold-198 Activation Standard (`au198`, `36` core nuclides)**: `Z = 79, A = 198`, real half-life `2.694 d` (`70 s` game), `β⁻` + iconic `411.802 keV` (`95.62%`) γ → stable `hg198`, closing the passive **Gold-Foil Neutron Activation (`¹⁹⁷Au(n,γ)¹⁹⁸Au`, $\sigma_{\text{th}} = 98.65\text{ b}$)** loop into our `77 K HPGe` spectrometer.
- **Four Neutron Detection Modalities (`NeutronDetectorSimulator`)**:
  - **`³He` / `BF₃` + Bonner Polyethylene Spheres (`0"/2"/5"/10"/12"`)**: Bare tube responds to thermal neutrons (`0.025 eV`), `5"` PE peaks for `~2 MeV` fission neutrons, and `10–12"` PE moderates `14.1 MeV` D–T fusion neutrons; extreme reactor γ fields (`>8,000 µSv/h`) cause pulse pile-up saturation.
  - **`²³⁵U` Fission Ionization Chamber**: `~165 MeV` fission fragments deliver `>10⁶:1` γ rejection even inside intense reactor-core γ fields (`25,000+ µSv/h`).
  - **`CLYC` Dual-Mode PSD Scintillator**: Fast `~50 ns` γ core-valence luminescence (`Q_tail/Q_total ≈ 0.18`) vs slow `~1000 ns` `⁶Li(n,α)` tail (`≈ 0.64`) achieves `FOM > 2.2` separation in a single crystal.
  - **Passive `Au-197` Foil**: Integrates $A(t) = N \sigma \Phi (1 - e^{-\lambda t})$ immune to γ/EMI, reconstructing incident neutron flux via `411.8 keV` HPGe counting.
- **Modular NIM Electronics (`NimElectronicsSimulator`)**: Models HV overcurrent breakdown protection, Shaping Amplifier time-constant trade-off ($\text{ENC}(\tau) = \sqrt{A/\tau + B + C\tau}$ vs high-rate pile-up $1 - e^{-2R\cdot 2.4\tau}$), **PET 511 keV Back-to-Back Coincidence** ($R_{\text{acc}} = 2\tau_w R_1 R_2$ showing fast `40 ns` LYSO vastly beating `1000 ns` CsI), and **Plastic-Paddle Cosmic Muon Anti-Coincidence Veto** (`>85%` background suppression).
- **Safety-Grade Nuclear I&C (`NuclearIcControllerSimulator`)**: Implements `2-out-of-3` Reactor Protection System (RPS) voting logic (1-of-3 triggers alarm only; 2-of-3 actuates hardwired SCRAM even with the 3rd channel faulted), **Closed-Loop Auto-CRDM PID with Rod Withdrawal Prohibit (RWP)** reactivity limiting, 10-decade Ex-Core Three-Range NIS (`Source → Intermediate → Power`), and harsh-field detector survival (`CVD Diamond` & `Fission Chamber` survive where Silicon suffers radiation damage).

## WP-42 · Neutron Detection Bench, Bonner Spheres, `Au-197` Foil Activation & Modular NIM Crate / 中子探测实验台、邦纳球、金箔活化与 NIM 核电子学机箱

- **Neutron Detection Bench (`neutron_detector_bench`, `NeutronBenchRenderer`)**: Senses live 3D `RadiationField.at(...)` neutron/gamma fields alongside four calibrated reference fields (Thermal `0.025 eV`, `2 MeV` Fission, `14.1 MeV` D–T Fusion, and `25,000 µSv/h` intense reactor-core $\gamma + n$). Mounts `³He`/`BF₃` tubes inside scalable `0"/2"/5"/10"/12"` Bonner polyethylene spheres, demonstrates `²³⁵U` Fission Chamber $\gamma$-rejection and `CLYC` dual-mode PSD (`FOM > 2.2`), and activates `gold_activation_foil` into real `SampleContent.sample("au198")` for `411.8 keV` `77 K HPGe` verification. All **17/17** detectors in Tab 8 are now live.
- **Modular NIM Electronics Crate (`nim_electronics_crate`, `NimCrateRenderer`)**: Six-slot tabletop crate (`HV Supply`, `Shaping Amp`, `Coincidence/Veto`, `Detector 1`, `Detector 2`, `Reference Source`) demonstrating HV breakdown overcurrent trips, Gaussian shaping time constant $\tau$ trade-off between low-rate ENC electronic noise and `45,000 cps` pulse pile-up, PET `511 keV` back-to-back coincidence (`LYSO` vs `CsI` with `F-18`/`Na-22`), and `Plastic + HPGe` cosmic-ray muon anti-coincidence veto (`>85%` background suppression).

## WP-43 · Safety-Grade Nuclear I&C Modules & Live Facility Coupling / 核安全级仪控系统与反应堆/聚变实机联动

- **2-out-of-3 Reactor Protection System (`rps_voting_cabinet`, `RpsCabinetRenderer`)**: Three independent radiation/neutron channels bound via `ic_signal_cable` (or auto-scanned within 24 blocks) to any live Modular Fission Reactor, Pool Reactor, or Fusion Facility. Single-channel trips raise an `ALARM` without causing spurious plant shutdowns; any `2-of-3` vote immediately actuates hardwired `triggerExternalScram()` / `triggerExternalTrip()` even if channel 3 is faulted/bypassed.
- **Closed-Loop Auto-CRDM PID & 10-Decade Ex-Core NIS (`auto_crdm_controller`)**: Maps live reactor power across Source (`He-3/BF₃`), Intermediate (`Fission Chamber`), and Power (`Ion Chamber`) decades while running closed-loop PID rod modulation (`applyAutoCrdmRod`) guarded by Rod Withdrawal Prohibit (RWP) reactivity limiting ($k_{\text{eff}} > 1.006$ inhibits withdrawal; $>1.014$ actively inserts rods).
- **Area Radiation Monitor & Harsh-Field Endurance (`area_radiation_monitor`, `ArmBeaconRenderer`)**: Measures live 3D `RadiationField.at(...)` dose rates, outputs live `0–15` Minecraft Redstone alarm signals, and demonstrates in-world radiation hardness (`CVD Diamond` & `Fission Chamber` survive `260 µSv/h` mixed neutron+$\gamma$ beams where `Silicon PIN/SBD` suffers lattice damage).
- **Main Control Room SCADA Console (`control_room_console`, `ControlRoomRenderer`)**: Aggregates live Facility + RPS + PID + up to 4 ARM stations onto a unified mimic console with remote hardwired SCRAM, remote PID engagement, and `SpectrumDataCard` SCADA telemetry export.

## WP-44 · Integrated `/nucleolab ic_campus`, Experiments 43–46, 28 Soft-Compat Recipes & All-17 + I&C Benchmark / 综合仪控园区、实验 43–46 与全系统基准

- **Walkable Nuclear Control Room & Diagnostics Campus (`/nucleolab ic_campus`)**: `23 × 22 × 13` illuminated compound coupling a live operating `7×11×7` Modular PWR directly to a Main Control Room (`control_room_console`, `rps_voting_cabinet`, `auto_crdm_controller`, and dual CVD Diamond vs Silicon PIN `area_radiation_monitor` beacons with live Redstone Lamps), alongside a Neutron Bonner/`Au-197` + `77 K HPGe` Wing and a 3-Station NIM Electronics Lab (Shaping $\tau$, PET `511 keV` LYSO Coincidence, and Cosmic Muon Veto). Grants zero free discoveries until operated, guiding players through `exp_43`–`exp_46` (**46 total**) and **17/17** Tab 8 Detector Atlas mastery.
- **28 Optional Soft-Compat Recipes (`neoforge:mod_loaded`)**: Zero mandatory third-party dependencies, with 10 Create, 10 AE2, and 8 Tinkers' Construct optional recipes plus standard `c:` tags and NeoForge Item/Fluid/Energy/Redstone/Comparator interfaces.

## WP-45 · Official `5.0.0` Release Benchmarks / `5.0.0` 正式版全系性能基准

- **Official `5.0.0` Clean-Build Warm-JVM Benchmarks (`n = 3,000`, bit-for-bit exact deterministic replay)**:
  - `DetectorPerformanceTest` (**ALL 17/17 Gas + Scintillator + Semiconductor + Neutron Detectors + 3 NIM Chains + RPS 2-of-3 + Auto-CRDM PID + Ex-Core NIS**): **mean `0.237382 ms`**, `P50 = 0.1869 ms`, `P95 = 0.4589 ms`, `P99 = 0.7505 ms`, `max = 19.8489 ms` (`0.47%` mean / `0.92%` P95 of a 50 ms tick).
  - `FusionPerformanceTest` (10 fusion routes: 8 MCF + ICF + CRAFT): **mean `0.004199 ms`**, `P50 = 0.0039 ms`, `P95 = 0.0051 ms`, `P99 = 0.0089 ms`, `max = 0.2016 ms`.
  - `AllElevenPlantsPerformanceTest` (ALL 13 fission archetypes + 13 turbines): **mean `0.017537 ms`**, `P50 = 0.0146 ms`, `P95 = 0.0219 ms`, `P99 = 0.0323 ms`, `max = 0.2351 ms`.
  - `SimulationPerformanceTest` (100 radiation sources + pool reactor + tokamak): **mean `0.065405 ms`**, `P50 = 0.0581 ms`, `P95 = 0.0955 ms`, `P99 = 0.1131 ms`, `max = 0.3500 ms`.

## WP-46 · Pure-Java Modern Spectroscopy, Dosimetry, 2D Trackers & Upstream Purification Kernel + `La-138` / 现代谱仪、个人剂量、二维径迹与上游提纯表征内核

- **Primordial Lanthanum-138 (`la138`, `37` core nuclides)**: `Z = 57, A = 138`, real half-life `1.02 × 10¹¹ a`, `66.4%` EC → stable `ba138` (`1435.8 keV` $\gamma$) + `33.6%` $\beta^-$ → stable `ce138` (`788.7 keV` $\gamma$), modeling the authentic intrinsic self-background of `LaBr₃(Ce)` crystals.
- **Modern Spectrometers (`ModernSpectrometerSimulator`)**: Room-temp **`CZT`** (`1.57 eV` bandgap, THM Te-inclusion annealing, single-polarity Frisch Grid/Pixel `~1.45%` FWHM vs Planar hole-tailing), **`LaBr₃(Ce)`** (`~2.8%` FWHM, `16 ns` decay, `La-138` self-background, hyper-hygroscopic moisture ruin), and **`SDD`** (`-30 °C` Peltier + concentric drift rings achieving `~125 eV` XRF elemental identification).
- **Passive Personal Dosimetry (`PassiveDosimetrySimulator`)**: **`TLD-100` (`LiF:Mg,Ti`)** Randall-Wilkins `50–350 °C` Glow Curve (Peak 5 at `~210 °C`) and **`OSL` (`Al₂O₃:C`)** green-laser decay curve, plus `260–420 °C` annealing (incomplete `<260 °C` leaves phantom trapped-charge bias; overheating `>420 °C` permanently ruins luminescence centers).
- **2D Micro-Pattern Trackers (`BeamTracker2DSimulator`)**: **`MWPC`** (wire-tension shorts & `>350 kHz` space-charge saturation) vs **`Triple-GEM`** (`70 µm` Kapton-Cu avalanche foils surviving MHz rates, failing by micro-hole spark above `450 V/foil`).
- **Upstream Purification, Optoelectronics & Metrology (`UpstreamProcessSimulator`)**: Multi-pass Pfann **12N Ge Zone Refining** (`≥8` passes + impure tail crop), **CZ (`15 Ω·cm` quartz-crucible oxygen) vs Crucible-Free FZ (`12,000 Ω·cm`) Silicon**, **10-stage PMT** (alkali photocathode vacuum-leak poisoning) vs **SiPM SPAD** (`DCR` doubling per `+8 °C`, optical crosstalk), **C-V `1/C²` full-depletion knee $V_{\text{fd}}$**, **4-Point Resistivity Sorter**, and **Helium Mass-Spec Leak Detection (`≤ 10⁻⁹ mbar·L/s`)**.

## WP-47 · Upstream 12N Ge Zone Refining, CZ/FZ Silicon, PMT/SiPM & C-V Metrology Benches / 上游 12N 锗区熔、CZ/FZ 硅、光电器件与精密表征台

- **`zone_refining_furnace` (`ZoneRefiningRenderer`)**: Sweeps a glowing 3D RF induction coil along the quartz tube, requiring `≥8` segregation passes and impure tail cropping to purify `6N` industrial germanium into `12N` HPGe-grade ingots (`hpge_12n_ingot`), and bifurcating polysilicon rods into oxygen-limited `CZ` (`15 Ω·cm` SBD wafers) vs crucible-free `FZ` (`12,000 Ω·cm` PIN/SDD wafers).
- **`optoelectronics_fab_bench` & `metrology_characterization_bench`**: Fabricate vacuum 10-stage `PMT`s and SPAD `SiPM`s under real leak-poisoning / crosstalk constraints, and qualify wafers/seals via live `1/C²(V)` full-depletion knee sweeps, 4-point resistivity sorting, and `≤ 10⁻⁹ mbar·L/s` Helium mass-spectrometer UHV leak checks.

## WP-48 · Modern Room-Temp Spectrometers (`CZT`, `LaBr₃`, `SDD`), Wearable `TLD/OSL` & `2D MWPC/GEM` (`22/22` Live) / 现代常温谱仪、可佩戴个人剂量与二维束流成像

- **`modern_spectrometer_bench`**: Room-temp `CZT` (Frisch Grid `1.45%` vs Planar hole-tailing & Te-inclusion anneal), `LaBr₃(Ce)` (`2.8% / 16 ns`, natural `La-138` `789/1436 keV` self-background discovery, hyper-hygroscopic moisture ruin), and `SDD` (`-30 °C` Peltier `125 eV` XRF identification of `Mn`/`Fe`/`Cu`/`Au`/`Pb`).
- **Wearable `TLD-100` / `OSL` Personal Dosimetry Loop (`dosimetry_reader_oven`)**: Inventory-carried `tld_badge` and `osl_badge` accumulate live 3D `RadiationField` dose during nuclear facility patrols, produce Randall-Wilkins `50–350 °C` Glow Curves or 532 nm OSL decay curves, and enforce `260–420 °C` thermal annealing (`<260 °C` residual trap bias; `>420 °C` permanent center loss).
- **`beam_profiler_2d` (`BeamProfiler2DRenderer`)**: Live `8×8` 2D beam profile heatmap comparing `MWPC` wire-tension shorts & `>350 kHz` space-charge saturation against `Triple-GEM` `70 µm` MHz imaging (`>450 V/foil` spark limit), bindable to live Cyclotrons via `ic_signal_cable`. All **22/22** unified detectors are now live.

## WP-49 · `/nucleolab advanced_lab`, Stage 7 Experiments 47–50 (`50` Total) & 36 Soft-Compat Recipes / 现代探测与上游表征实验室、实验 47–50 与 36 条软兼容配方

- **Walkable 3-Wing Modern Detector & Upstream Lab (`/nucleolab advanced_lab`)**: `23 × 18 × 6` illuminated facility uniting Upstream 12N Ge Zone Refining / Opto Fab / C-V & He-Leak Metrology (Wing 1), Room-Temp `CZT` / `LaBr₃(Ce)` / `SDD` + Wearable `TLD-100`/`OSL` Dosimetry Reader & Annealing Oven (Wing 2), and a Cyclotron-coupled `2D MWPC/Triple-GEM` Beam Profiler (Wing 3), granting zero free discoveries until operated.
- **7-Stage Field Notes (`50` Total Guided Experiments)**: Splits Stage 6 (classic 3-generation Gas/Scintillator/Semiconductor experiments `34–42`) and Stage 7 (Neutron/NIM/I&C + Modern/Upstream/Dosimetry/2D Tracker experiments `43–50`), dynamically checking all 5 detector families across the 22-entry `DetectorArchetype` atlas (`Gas`, `Scintillator`, `Semiconductor`, `Neutron`, `Dosimetry`) and expanding optional `neoforge:mod_loaded` soft-compat recipes to **36** (Create ×13, AE2 ×13, Tinkers' Construct ×10).

## WP-50 · Official `5.1.0` Release Benchmarks / `5.1.0` 正式版全系性能基准

- **Official `5.1.0` Clean-Build Warm-JVM Benchmarks (`n = 3,000`, bit-for-bit exact deterministic replay)**:
  - `DetectorPerformanceTest` (**ALL 22/22 Detectors across 5 Families + Upstream Zone Refining / Opto / C-V Metrology + 3 NIM Chains + RPS 2-of-3 + Auto-CRDM PID + Ex-Core NIS**): **mean `0.235181 ms`**, `P50 = 0.1892 ms`, `P95 = 0.5126 ms`, `P99 = 0.7679 ms`, `max = 7.7248 ms` (`0.47%` mean / `1.03%` P95 of a 50 ms tick).
  - `FusionPerformanceTest` (10 fusion routes: 8 MCF + ICF + CRAFT): **mean `0.006372 ms`**, `P50 = 0.0043 ms`, `P95 = 0.0071 ms`, `P99 = 0.0247 ms`, `max = 5.0826 ms`.
  - `AllElevenPlantsPerformanceTest` (ALL 13 fission archetypes + 13 turbines): **mean `0.016123 ms`**, `P50 = 0.0152 ms`, `P95 = 0.0207 ms`, `P99 = 0.0434 ms`, `max = 0.2528 ms`.
  - `SimulationPerformanceTest` (100 radiation sources + pool reactor + tokamak): **mean `0.071066 ms`**, `P50 = 0.0651 ms`, `P95 = 0.1045 ms`, `P99 = 0.2048 ms`, `max = 0.4130 ms`.

## WP-51 · Pure-Java Ionizing Radiation Metrology Kernel (Dosimetry × Activity × Neutron) + `Mn-56` / `Cf-252` / `Eu-152` / 电离辐射计量原级基准物理内核

- **Three Metrology Core Nuclides (`37 → 40` core nuclides)**: `mn56` (`2.5789 h`, `846.8 keV` → `fe56` for Manganese Bath), `cf252` (`2.645 a`, `2.13 MeV` fission neutrons + `4n` chain closing into `th232`), and `eu152` (`13.517 a`, `121.8–1408.0 keV` multi-line HPGe efficiency calibrator → `sm152`/`gd152`).
- **Dosimetry Primary Standards (`DosimetryStandardsSimulator`)**: Free-Air Ionization Chamber (FAIC, CPE plate spacing + $k_{TP}$, $k_{\text{pol}}$, $k_s$), Bragg-Gray Graphite Cavity Chamber, Water Absorbed-Dose Calorimeter ($D_w = c_w \Delta T / (1 - h)$, `~0.478 mK` per `2 Gy` + $\text{O}_2$ radiolytic heat defect), and ISO 4037 Laser Calibration Rail + `30×30×15 cm` Water Slab Phantom ($H_p(10)$ backscatter factor vs free-in-air bias).
- **Activity Absolute Standards (`ActivityStandardsSimulator`)**: Efficiency-independent $4\pi\beta\text{–}\gamma$ Coincidence ($N_0 = N_\beta N_\gamma / N_c$ with dead-time & accidental correction), 3-PMT TDCR Liquid Scintillation (`TDCR = p/(3 - 2p)` inverting absolute `H-3`/`C-14`/`Fe-55` Bq), $4\pi\gamma$ Hospital Well Dose Calibrator (nuclide dial factor & glass-vial self-absorption), and HPGe `Eu-152` efficiency curve $\varepsilon(E)$ + close-geometry `Co-60` `2505 keV` True Coincidence Summing (TCS) correction.
- **Neutron Primary Standards (`NeutronStandardsSimulator`) & ISO/IEC 17025 GUM (`CalibrationCertificateModel`)**: `1 m` $\text{MnSO}_4$ Bath (`⁵⁵Mn(n,γ)⁵⁶Mn` absolute emission rate $\text{s}^{-1}$), ISO 8529 Low-Scatter Hall + Fe/Borated-PE Shadow Cone direct-minus-scatter subtraction, Standard Thermal Graphite Pile with bare vs Cd-sheathed Gold-197 Cadmium Ratio ($R_{\text{Cd}}$), and GUM Type A/B combined expanded uncertainty $U = 2\sqrt{u_A^2 + u_B^2}$.

## WP-52–54 · Three Metrology Primary Halls, ISO/IEC 17025 Certificates & `/nucleolab metrology_institute` / 三大计量基准厅与溯源证书

- **Six Playable Standards & Four 3D Renderers (`com.nucleolab.metrology`)**: `dosimetry_primary_standard`, `iso_dosimetry_rail` (with translucent `30×30×15 cm` Water Slab Phantom & laser beam), `absolute_activity_bench`, `clinical_calibrator_tcs_bench`, `manganese_bath_tank` (pulsing translucent pink `1 m` $\text{MnSO}_4$ sphere), and `neutron_calibration_hall_bench` (insertable Iron/Borated-PE Shadow Cone).
- **Traceable Certificates & 55 Experiments**: Every qualified measurement signs a persistent `calibration_certificate` recording calibration domain, standard ID, subject, factor $N$, and GUM expanded uncertainty $U\,(k=2)$, showcased in `/nucleolab metrology_institute` (`25 × 18 × 7`, zero free discoveries) alongside Stage 8 Experiments `exp_51`–`exp_55` (**55 total**) and **44** optional soft-compat recipes.
- **Official `6.0.0` Metrology Benchmark (`MetrologyPerformanceTest`)**: Stepping all 10 Primary/Secondary Metrology Standards concurrently (`n = 3,000`, bit-for-bit exact replay) measured **mean `0.002126 ms`**, `P95 = 0.0023 ms`, `max = 0.0558 ms` (`0.004%` of a 50 ms server tick).

## WP-56–61 · Realistic Accelerators, Dual-Route Isotope Production, HEPA Hot Cell & Hadron Therapy (`7.0.0`) / 大型加速器、同位素产线与精准放疗

- **Four Medical/Theranostic Core Nuclides (`40 → 44` core nuclides)**: `lu177` (`6.647 d`, `208.4 keV` → `hf177`), `ga68` (`67.7 min`, $\beta^+$ → `zn68`), `c11` (`20.4 min`, $\beta^+$ → `b11`), and `at211` (`7.21 h`, `5.87 / 7.45 MeV` α TAT → `bi207`/`po211` → `pb207`).
- **Accelerator Engineering Ladder (`AcceleratorLadderSimulator`)**: Tandem Van de Graaff ($E = (1+q)V$, $\text{SF}_6$ HV arc interlock), 2 K Niobium SRF LINAC (`RFQ → DTL βλ/2 → 25 MV/m` CW vs thermal/quench limits), Isochronous Spiral-Sector Cyclotron ($B(r) = \gamma B_0$ overcoming relativistic phase slip), FODO Synchrotron Storage Ring ($B(t)$–$f_{\text{RF}}(t)$ sync ramp, betatron tune $Q$ resonance triggering BLM Beam Dump abort), and LWFA (`>50 GeV/m` plasma wakefield).
- **Dual-Route Isotope Production, Hot Cell & Hadron Therapy (`IsotopeProductionSimulator`, `RadiotherapySimulator`)**: Reactor Pneumatic Rabbit (n-rich `Mo-99`/`I-131`/`Lu-177`/`Pu-238`) vs High-Current Accelerator Target (p/α-rich `F-18`/`C-11`/`Ga-68`/`At-211` with $E\cdot I$ W/cm² Havar window burn-through), Negative-Pressure HEPA Lead-Glass Hot Cell gated by signed `6.0.0` QC Certificates, 30 cm Proton/Carbon-12 Bragg Peak depth-dose (`~0%` exit dose vs 6 MV X-rays), and epithermal BNCT (`¹⁰B(n,α)⁷Li`, `<9 µm` single-cell range).
- **Official `7.0.0` Benchmark (`AcceleratorPerformanceTest`)**: Stepping all 7.0.0 accelerator, isotope, hot-cell, and radiotherapy kernels concurrently (`n = 3,000`, bit-for-bit exact replay) measured **mean `0.002333 ms`**, `P95 = 0.0027 ms`, `max = 0.1722 ms`.

## WP-62–67 · Five Non-Fusion Megascience Facilities (`8.0.0`) / 五大非聚变大科学装置

- **Three Frontier Core Nuclides (`44 → 47` core nuclides)**: `xe136` (stable noble gas target for CJPL PandaX-4T dual-phase dark matter TPC), `sn132` (`39.7 s`, doubly magic `Z=50, N=82` exotic nucleus closing via `sb132 → te132 → i132 → xe132` stable), and `gd157` (stable, `254,000 b` thermal neutron capture cross-section for JUNO/Daya Bay delayed IBD tagging & burnable poison).
- **Five Pure-Java Kernels (`com.nucleolab.physics.megascience`)**:
  1. `SpallationSourceSimulator` (**CSNS / SNS / ESS**): `1.6 GeV` pulsed protons on heavy Tungsten yield `~28 n/p` with strictly subcritical `k_eff = 0.0`, paired with a `20 K` Liquid-H₂ cryogenic moderator (`3.85 Å`) for Time-of-Flight (TOF) lattice Bragg diffraction.
  2. `SynchrotronLightSimulator` (**SSRF / HEPS / XFEL**): Periodic Halbach Undulator (`K ~ 1.25`) vs Wiggler (`K ~ 8.2`) vs `8 GeV` XFEL SASE (`10^33` brilliance) tuned through a double-crystal `Si(111)` Bragg monochromator (`E = 12.3984 / (2 d sin θ)`).
  3. `OnionColliderSimulator` (**BEPC-II / LHC / CEPC**): Modular 6-layer concentric spectrometer (Silicon Vertex, GEM Tracker, Crystal ECAL, HCAL, 4 T Solenoid, Outer Muon Chambers) where omitting any sub-detector blinds its dependent physics channel (`H→γγ`, `Z⁰→μμ`, `tt̄`).
  4. `DeepUndergroundSimulator` (**CJPL / JUNO & PandaX**): Exponential rock overburden muon shielding (`2400 m` Jinping suppresses cosmic muons `>10⁶×`), 3-flavor PDG reactor anti-neutrino oscillation $P(\bar{\nu}_e\to\bar{\nu}_e)$ at `53 km` + `Gd-157` IBD, and dual-phase `Xe-136` TPC $\log_{10}(S2/S1)$ WIMP Nuclear Recoil vs Electronic Recoil background discrimination (`>99.5%` rejection).
  5. `CosmicAndRibSimulator` (**LHAASO & HIAF/FRIB**): Water Cherenkov muon-poor PeV gamma vs proton EAS discrimination (`>4,000×` rejection) and relativistic magnetic rigidity separation $B\rho = 3.107\,(A/Z)\,\beta\gamma$ isolating doubly magic `Sn-132` and fusing doubly magic `Ca-48` into `Fl-289 (Z=114)` and `Og-294 (Z=118)`.
- **Official `8.0.0` Benchmark (`MegasciencePerformanceTest`)**: Stepping all five megascience kernels concurrently (`n = 3,000`, bit-for-bit exact replay) measured **mean `0.000912 ms`**, `P50 = 0.0008 ms`, `P95 = 0.0019 ms`, `P99 = 0.0025 ms`, `max = 0.0254 ms`.

## WP-68–73 · Ultimate Edition: Closed Fuel Cycle, Containment Safety, Materials PIE, Forensics & Interdisciplinary Nuclear Science (`9.0.0`) / 闭合燃料循环、纵深防御、抗辐照材料、核取证与跨学科核科学

- **Final Three Core Nuclides (`47 → 50` core nuclides)**:
  - `pu240` (`6561 a`, α → `u236` → `th232` → … → `pb208`, promoted from `DAUGHTERS` to `CORE` for IAEA Safeguards passive neutron multiplicity distinction between weapons-grade & reactor-grade Pu).
  - `sm149` (stable, `40,140 b` thermal capture cross-section, permanent fission-product neutron poison for core loading physics).
  - `ni56` (`6.075 d`, doubly magic `Z=28, N=28`, EC → `co56` [`77.236 d`, EC/β⁺] → stable `fe56`, powering Type Ia Supernova light curves).
- **Four Pure-Java Kernels (`com.nucleolab.physics.advancedeng`)**:
  1. `FuelCascadePurexSimulator`: Exact `UF₆` mass balance ($F x_f = P x_p + W x_w$) & Value Function SWU $= P V(x_p) + W V(x_w) - F V(x_f)$, `PUREX` `30% TBP` / `3.5 M HNO₃` pulse extraction (`>99.5%` U & Pu recovery → recycled `MOX`, `>95%` HLW volume reduction), and `500 m` deep granite + copper canister + bentonite clay + borosilicate multi-barrier repository (`<0.01 mSv/a` at `100,000 a`).
  2. `ContainmentSafetySimulator`: Station Blackout (SBO) double containment safety with Passive Residual Heat Removal (PRHR), Passive Autocatalytic Recombiner (PAR keeping $\text{H}_2 < 4\%$ with zero AC power), Core Catcher, timely `KI` thyroid blocking (`>95%`), and `3×3` radial power peaking factor $F_q$ optimization (`1.74 → 1.24` with Low-Leakage + `Gd-157`).
  3. `MaterialsPieSimulator`: Neutron irradiation damage (`0–150 dpa`) across Carbon Steel, 316L SS, Zircaloy-4 (`>1150 K` Zr-steam oxidation), ODS Nano-Oxide Steel, and SiC/SiC Ceramic Matrix ($\Delta T_{\text{DBTT}}$, vacancy-window void swelling %, and $(n,\alpha)$ appm He).
  4. `ForensicsAndInterdisciplinarySimulator`: IAEA Nuclear Forensics (HPGe enrichment + `Th-230/U-234` radiochronometry age + `Pu-240` neutron multiplicity), Radiometric Dating (`¹⁴C` AMS, `⁴⁰K–⁴⁰Ar`, `²³⁸U–²⁰⁶Pb` zircon via $t = -\ln(P/P_0)/\lambda$), Stellar Nucleosynthesis (`pp`, `3α`, Supernova `⁵⁶Ni`, `r`-process), Aerospace Heavy-Ion SEE (Commercial CMOS SEU/SEL vs TMR Rad-Hard chip), and Industrial Dual-Beam NDT (X/γ steel weld cracks vs Thermal Neutrons imaging internal hydrogenous water channels inside thick steel).
- **Official `9.0.0` Benchmark (`AdvancedEngPerformanceTest`)**: Stepping all eleven 9.0.0 fuel-cycle, safety, PIE, forensics, dating, astrophysics, SEE, and NDT sub-models concurrently (`n = 3,000`, bit-for-bit exact replay) measured **mean `0.001030 ms`**, `P50 = 0.0010 ms`, `P95 = 0.0016 ms`, `P99 = 0.0043 ms`, `max = 0.0514 ms` (`0.002%` of a 50 ms server tick).

## WP-74–80 · Frontier Space Nuclear Propulsion, Subcritical ADS Transmutation & 1:1 Monumental Multiblocks (`10.0.0`) / 航天核动力、ADS 次临界嬗变与 1:1 真实比例巨型多方块

- **Two Frontier Core Nuclides (`50 → 52` core nuclides)**:
  - `cm244` (`18.11 a`, `5.805 MeV` α → `pu240` → … → `pb208`), long-lived Minor Actinide transmutation target for ADS fast-neutron incineration.
  - `kr85` (`10.756 a`, β⁻ + `514.0 keV` γ → stable `rb85`), noble-gas reprocessing & IAEA nuclear safeguards signature released during spent-fuel chopping/dissolution.
- **Pure-Java Frontier Physics (`com.nucleolab.physics.frontier`)**:
  1. `SpaceNuclearSimulator`: NERVA/DRACO Nuclear Thermal Rocket specific impulse scaling $I_{\text{sp}} \propto \sqrt{T_{\text{chamber}} / M_{\text{propellant}}}$ (`LH₂` `M = 2.016 g/mol` at `2700 K` achieves `~910 s` and `~115 d` Mars transit vs `CH₄`/`H₂O`/chemical `450 s`) + Lunar Kilopower Stirling reactor rejecting heat strictly via vacuum thermal radiation $P_{\text{rad}} = \varepsilon \sigma A (T_{\text{rad}}^4 - T_{\text{sink}}^4)$ (no convective atmosphere).
  2. `AdsTransmutationSimulator`: CiADS/MYRRHA `1 GeV` SRF Proton LINAC striking an LBE spallation target inside a strictly subcritical ($k_{\text{eff}} < 0.99$, amplification $M = 1/(1 - k_{\text{eff}})$) fast core; cutting proton beam instantly drops fission power to `0 MW`, compressing actinide radiotoxicity lifetime from `~300,000 a` down to `~300 a`.
  3. `MonumentalStructureModel` & `NuclearQuizBank`: Geometric validation rules for 8 true 1:1 Steve-scale monumental architectures (Onion Collider `15×15×13`, Double Containment Dome `15×17×15`, Proton Gantry `11×11×11`, JUNO Acrylic Sphere `15×15×15`, NTR Test Stand `9×13×9`, ADS Hall `15×9×11`, plus expandable accelerator/fuel halls) and a 30-question bilingual nuclear & particle physics exam bank.
- **Official `10.0.0` Benchmark (`MasterAllSystemsPerformanceTest`)**: Stepping Space NTR, Lunar Kilopower, Subcritical ADS, and Monumental structure validation concurrently (`n = 3,000`, exact replay) measured **mean `0.000510 ms`**, `P50 = 0.0004 ms`, `P95 = 0.0008 ms`, `P99 = 0.0011 ms`, `max = 0.0287 ms`.

## WP-86–92 · Clinical PET/CT & SPECT Imaging, Neutron Cross-Sections & Control Room Emergency Drills (`11.0.0`) / 临床核医学成像、中子截面共振与主控室应急规程

- **Three New Core Nuclides (`52 → 55` core nuclides)**:
  - `ac225` (`9.920 d`, promoted from `DAUGHTERS` to `CORE`, 4-alpha cascade `ac225 → fr221 → at217 → bi213 → pb209 → bi209` for single-cell Targeted Alpha Therapy).
  - `gd155` (stable, `60,900 b` thermal neutron capture cross-section, natural Gadolinium burnable absorber companion to `Gd-157`).
  - `be10` (`1.387×10⁶ a`, β⁻ `556 keV` → stable `b10`, cosmogenic cosmic-ray spallation chronometer for polar ice cores & geology).
- **Pure-Java `com.nucleolab.physics.medicine` Kernels**:
  1. `PetSpectTomographSimulator`: 511 keV back-to-back positron annihilation coincidence Lines-of-Response (LOR) with `220 ps` LYSO(Ce) Time-of-Flight localization ($\Delta x = c\Delta t / 2 \approx 3.3\text{ cm}$, $\text{SNR}_{\text{TOF}} = \sqrt{D/\Delta x}$) vs slow `BGO`, CT Hounsfield $\mu$-map attenuation correction, and SPECT `140.5 keV` mechanical lead collimator sensitivity (`~0.015%`, `>150×` lower than PET), reconstructing an `8×8` axial tumor heatmap.
  2. `NeutronCrossSectionSimulator`: Energy-dependent $\sigma(E)$ over 10 decades (`10⁻³ eV`–`14.1 MeV`) combining $1/v$ absorption with thermally Doppler-broadened Breit-Wigner resonances ($\Delta = \sqrt{4 E_0 k_B T / A}$), proving that heating `U-238` from `300 K` to `1200 K` widens the `6.674 eV` resonance and increases $I_{\text{eff}}(T) = I_0(1 + \beta(\sqrt{T} - \sqrt{300}))$ for instant negative Doppler feedback ($\alpha_D < 0$).
  3. `EmergencyDrillSimulator`: Six authentic NRC/IAEA symptom-based Emergency Operating Procedure (EOP) scenarios (LOCA, SBO, Xenon-135 Pit, SGTR, Synchrotron $Q = 4.50$ Resonance, HPGe Dewar Vacuum Breach).
- **Official `11.0.0` Benchmark (`MedicinePerformanceTest`)**: Stepping PET/SPECT tomograph reconstruction, 32-bin Doppler cross-section curves, and EOP drill grading concurrently (`n = 3,000`, exact replay) measured **mean `0.010911 ms`**, `P50 = 0.0084 ms`, `P95 = 0.0164 ms`, `P99 = 0.0243 ms`, `max = 0.3002 ms`.

## WP-93–99 · Nobel Hall of Nuclear & Particle Physics (`12.0.0`) / 诺贝尔核物理殿堂

- **Three Nobel Core Nuclides (`55 → 58` core nuclides)**:
  - `co57` (`271.74 d`, EC → stable `fe57`, `122.06 keV` + `14.41 keV` Mössbauer recoilless resonance source).
  - `bi209` (promoted from `DAUGHTERS` to `CORE`, quasi-stable `2.01×10¹⁹ a` endpoint of the `4n + 1` Neptunium decay series).
  - `ar39` (`268 a`, β⁻ → stable `k39`, cosmogenic deep-ocean circulation chronometer & underground liquid-argon dark-matter background benchmark).
- **Pure-Java `com.nucleolab.physics.nobel` Kernels**:
  1. `BubbleChamberSimulator`: Superheated `27 K` Liquid-$\text{H}_2$ piston pressure-drop chamber inside a `2.5 T` magnet computing relativistic gyroradius $R = p / (0.29979 B)$, Bethe-Bloch inward spiraling, $e^+e^-$ pair production V-forks, neutral $\Lambda^0 \to p + \pi^-$ Vee decays, and 1973 CERN Gargamelle Weak Neutral Current ($\nu_\mu + e^- \to \nu_\mu + e^-$).
  2. `SolarNeutrinoSimulator`: Super-Kamiokande `50-kt H₂O` `41.4°` Cherenkov cone ($\cos\theta_C = 1/(n\beta)$) sharp $\mu$-like vs fuzzy $e$-like `12×12` PMT ring classifier and `180°` Earth-crossing atmospheric $\nu_\mu$ disappearance, paired with SNO `1-kt D₂O` Charged-Current (`~34%` $\nu_e$ only) vs Neutral-Current (`100%` all-flavor) solar neutrino proof.
  3. `MossbauerGravitySimulator`: Contrasts free-atom `Fe-57` recoil ($E_R = E_\gamma^2 / (2Mc^2) = 1.956\text{ meV} \gg \Gamma = 4.67\text{ neV}$) against solid-lattice Lamb-Mössbauer recoilless emission ($f_{\text{LM}} \approx 0.78$), computing Pound–Rebka General Relativity gravitational redshift $\Delta f / f = g H / c^2$ (`2.07×10⁻¹⁵` at `19 m`, `2.46×10⁻¹⁵` at `22.5 m`), compensating piezo drive velocity $v = g H / c$, and the 6-line $\alpha$-Fe hyperfine Zeeman sextet.
- **Official `12.0.0` Benchmark (`NobelPerformanceTest`)**: Stepping Bubble Chamber, Super-K/SNO `12×12` PMT rings, and 24-channel Mössbauer gravity spectra concurrently (`n = 3,000`, exact replay) measured **mean `0.017109 ms`**, `P50 = 0.0170 ms`, `P95 = 0.0184 ms`, `P99 = 0.0403 ms`, `max = 0.3645 ms`.

## WP-100–106 · Quantum & Precision Nuclear Physics Institute (`13.0.0`) / 量子与精密核物理研究所

- **Two New Core Nuclides (`58 → 60` core nuclides)**:
  - `li11` (`8.75 ms`, Borromean 2-neutron halo nucleus, $\beta^-$ → `be11` → stable `b11`; RMS matter radius `~3.12 fm` rivaling `Pb-208`).
  - `fe56` (promoted from `DAUGHTERS` to `CORE`, stable peak of the nuclear binding energy per nucleon curve at `~8.79 MeV/nucleon`, endpoint of exothermic stellar nucleosynthesis).
- **Pure-Java `com.nucleolab.physics.quantum` Kernels**:
  1. `BindingEnergySimulator`: Full Bethe–Weizsäcker Semi-Empirical Mass Formula (SEMF) with volume, surface, Coulomb, asymmetry, pairing, and nuclear shell magic numbers (`2, 8, 20, 28, 50, 82, 126`), evaluating 32-point $B/A$ curves across `A = 4..238` and contrasting exothermic `D+T` (`+17.59 MeV`) & `U-235` fission (`+202.5 MeV`) against endothermic `Fe-56 + Fe-56` (`-68.4 MeV`) triggering massive-star core-collapse supernovae.
  2. `PenningTrapSimulator`: `7.0 T` superconducting axial magnetic field + hyperbolic electrostatic quadrupole ($V_0$) in `<10⁻¹¹ mbar` cryo-UHV computing cyclotron frequency $f_c = qB / (2\pi m)$ and Lorentzian TOF-ICR resonance dips at sub-ppb (`0.8 ppb` in 1:1 scale) precision to weigh `Li-11` halo, doubly-magic `Sn-132`, and BASE `p`/`p̄` CPT charge-to-mass symmetry.
  3. `WuParitySimulator`: Models 1957 Chien-Shiung Wu (吴健雄) adiabatic demagnetization of `⁶⁰Co` in paramagnetic CMN crystal down to `10 mK` ($P = \tanh(\mu B / k_B T)$) vs `4.2 K` thermal scrambling, proving $I(\theta) = 1 + A(v/c)P\cos\theta$ ($A = -1$) reverses $\beta^-$ asymmetry cleanly when flipping `B ↑ ↔ B ↓` while electromagnetic `1.17/1.33 MeV` gamma rays remain strictly isotropic (`1.00`).
- **Official `13.0.0` Benchmark (`QuantumPerformanceTest`)**: Stepping SEMF 32-point curve, 7 T Penning Trap, and 10 mK Wu Parity cryostat concurrently (`n = 3,000`, exact replay) measured **mean `0.004789 ms`**, `P50 = 0.0045 ms`, `P95 = 0.0067 ms`, `P99 = 0.0069 ms`, `max = 0.0759 ms`.

## WP-107–113 · Applied Nuclear Industry, Radon Safety & Deep-Space MMRTG Bay (`14.0.0`) / 应用核工业、室内氡安全与深空核电池

- **Two New Core Nuclides (`60 → 62` core nuclides)**:
  - `po210` (promoted from `DAUGHTERS` to `CORE`, `138.376 d`, pure `5.304 MeV` α → stable `pb206`, lung-dose Radon progeny & `140 W/g` short-mission thermal power source).
  - `ir192` (`73.827 d`, `95.24%` β⁻ → stable `pt192` with `316.51 / 468.07 keV` gammas, `4.76%` EC → stable `os192`, worldwide standard for portable pipeline & weld gamma radiography).
- **Pure-Java `com.nucleolab.physics.applied` Kernels**:
  1. `GammaSterilizationSimulator`: Panoramic `⁶⁰Co` industrial irradiator verifying maze-door interlocks, 6 m underwater storage pool, absorbed dose windows (`3.5 kGy` spice/food disinfestation, `25 kGy` ISO 11137 medical sterilization at SAL $10^{-6}$, `55 kGy` polymer cross-linking), Dose Uniformity Ratio (`DUR = 1.18` in 1:1 bunker), and rigorously enforcing `inducedActivityBq == 0.0` because `1.17/1.33 MeV` gammas lie far below the `~8 MeV` $(\gamma, n)$ photonuclear threshold.
  2. `RadonSafetySimulator`: Models bedrock `Rn-222` entry (`680 Bq/m³` uraniferous granite vs `55 Bq/m³` limestone), UNSCEAR lung-dose conversion (`~0.025 mSv/yr` per `Bq/m³` dominated by short-lived solid α progeny `Po-218`/`Po-214`/`Po-210`), WHO (`100 Bq/m³`) & US EPA (`148 Bq/m³`) limits, and >90% reduction via foundation crack sealing + Sub-Slab Depressurization + HRV ventilation.
  3. `RtgThermoelectricSimulator`: Contrasts `Pu-238` (`87.7 a`, pure α, Voyager Year 45+), `Am-241` (`432.2 a`, ESA deep-space), `Sr-90` (`28.91 a`, `420 kg` bremsstrahlung shield rejection for spacecraft), and `Po-210` (`138.4 d`) across Seebeck thermoelectric (`6.3%`) vs Free-Piston Stirling (`26%`) conversion over a 50-year mission power decay curve.
- **Official `14.0.0` Benchmark (`AppliedPerformanceTest`)**: Stepping Gamma Sterilization, Radon Safety, and 50-Year MMRTG curves concurrently (`n = 3,000`, exact replay) measured **mean `0.001909 ms`**, `P50 = 0.0016 ms`, `P95 = 0.0022 ms`, `P99 = 0.0029 ms`, `max = 0.2295 ms`.

## WP-114–120 · Centennial Capstone: Cosmic Muography & 24 K Fusion Tritium Fuel Cycle (`15.0.0`) / 百项实验终极收官：宇宙线 μ 子透视与 24 K 产氚精馏

- **Two New Core Nuclides (`62 → 64` core nuclides)**:
  - `li6` (stable, `940 b` thermal `⁶Li(n,α)³H` reaction cross-section driving self-sustaining fusion tritium breeding).
  - `he4` (stable doubly-magic `Z = 2, N = 2` nucleus, carrying `3.5 MeV` self-heating in D-T fusion plasma before exhausting as ash).
- **Pure-Java `com.nucleolab.physics.centennial` Kernels**:
  1. `MuographyTomographySimulator`: Models ~4 GeV atmospheric cosmic-ray muon attenuation $I = I_0 e^{-\mu \int \rho\,\text{d}s}$ through solid limestone pyramids (`2.35 g/cm³`), volcanic basalt (`2.75 g/cm³`), and high-density reactor corium (`7.80 g/cm³`), requiring 3-plane scintillator hodoscope coincidence and sufficient exposure days ($\ge 5\sigma$) to reconstruct a `10×10` 2D muon transmission tomogram.
  2. `TritiumFuelCycleSimulator`: Closes the complete D-T fusion fuel loop: `⁶Li` blanket enrichment (`7.5%` natural `TBR < 1.0` vs `60–90%` enriched `TBR = 1.15–1.22`), Palladium-Silver (`Pd-Ag`) selective hydrogen permeation stripping `⁴He` ash, `24 K` cryogenic fractional distillation separating `H₂ (20.3 K) / HD / HT / D₂ (23.7 K) / DT / T₂ (25.0 K)`, and solid-state `ZrCo` metal-hydride getter containment.
- **Official `15.0.0` Benchmark (`CentennialPerformanceTest`)**: Stepping 10×10 Muography reconstruction and 24 K Tritium distillation concurrently (`n = 3,000`, exact replay) measured **mean `0.000913 ms`**, `P50 = 0.0009 ms`, `P95 = 0.0011 ms`, `P99 = 0.0013 ms`, `max = 0.0157 ms`.

## WP-126–169 · Frontier Nuclear History, Precision Quantum, Cosmos, Engineering, Grand Sanctuary, Bio-Nuclear & Nuclear Civilization (`16.0.0` – `22.1.0`) / 前沿核史、量子精密、宇宙多信使、核工程与和平核文明

- **Core Nuclide Expansion (`64 → EXACT 80` core nuclides, IAEA LiveChart / ENSDF)**:
  - `16.0.0`: `al26` (`7.17×10⁵ a`, early solar-system planetesimal heat source), `pu244` (`8.08×10⁷ a`, r-process kilonova deep-sea tracer).
  - `17.0.0`: `ni58` (stable, high coherent neutron scattering length `14.4 fm` for cold-neutron supermirror guides), `b10` (stable, `3,840 b` thermal neutron absorber).
  - `18.0.0`: `be7` (`53.22 d`, `477.6 keV` γ, Borexino solar `pp` neutrino anchor), `co56` (`77.24 d`, SN 1987A exponential light-curve driver).
  - `19.0.0`: `li7` (stable, `99.99%` enriched FLiBe salt minimizing parasitic `⁶Li(n,α)³H` tritium), `w184` (stable, `3,422 °C` tokamak monoblock divertor armor).
  - `20.0.0`: `ge76` (quasi-stable `0νββ` `Q_ββ = 2,039 keV` candidate), `xe131` (stable, high-mass ion-thruster propellant), `ca48` (doubly-magic `Z=20, N=28` superheavy-element beam).
  - `21.0.0`: `h1` (stable proton, `42.58 MHz/T` non-ionizing clinical MRI spin), `c12` (stable `12.000000 u` mass standard & high-LET hadron-therapy ion), `th229` (`7,880 a`, unique `8.3557 eV` / `148.38 nm` VUV nuclear optical clock isomer).
  - `22.0.0`: `h2` (Deuterium, `0.015%` natural water, `99.75% D₂O` CANDU moderator), `he3` (promoted to core, tritium β⁻ daughter, neutron detector gas & aneutronic `D–³He` fusion fuel).
- **21 Pure-Java Frontier Simulators (`72` Total Simulators Verified Zero-NaN/Zero-Inf across `817` Fuzz Calls in `UniversalPhysicsFuzzTest`)**:
  - **Nuclear History (`16.0.0`, `com.nucleolab.physics.history`)**: Oklo `1.7 Ga` natural uranium `2.89%` groundwater-moderated geyser reactor (`OkloNaturalReactorSimulator`), 1942 Chicago Pile-1 AGOT graphite delayed-neutron criticality (`ChicagoPileSimulator`), and `5 MV` Tandem AMS negative-ion isobar suppression (`¹⁴N⁻` unstable) + molecular stripping (`AmsSpectrometerSimulator`).
  - **Precision Quantum (`17.0.0`, `com.nucleolab.physics.precision`)**: Cold-neutron `⁵⁸Ni` supermirror SANS (`NeutronOpticsSimulator`), Ultracold Neutron Halbach magnetic bottle `877.75 s` vs beam `887.7 s` lifetime anomaly (`UltracoldNeutronSimulator`), and Fermilab/BNL Muon `g−2` `3.094 GeV/c` magic-momentum ($\gamma = 29.3$) storage ring (`MuonG2RingSimulator`).
  - **Cosmos & Antimatter (`18.0.0`, `com.nucleolab.physics.cosmos`)**: CERN ALPHA-g vertical antihydrogen gravity drop (`+1.00 g` downward, `AntimatterGravitySimulator`), LIGO GW170817 kilonova r-process & SN 1987A 3-hour neutrino precursor (`GravitationalWaveKilonovaSimulator`), and Borexino solar `pp` (`99%`) vs CNO (`1%`) neutrino spectroscopy (`SolarCoreFusionSimulator`).
  - **Nuclear Engineering Frontier (`19.0.0`, `com.nucleolab.physics.engfrontier`)**: `18 MeV` `H⁻` stripper-foil self-shielded medical cyclotron (`MedicalCyclotronSimulator`), FLiBe redox (`UF₄/UF₃ ≈ 45`) + online He-sparging exact Bateman `I-135 → Xe-135` iodine-pit elimination (`MsrChemistrySimulator`), and ITER/EAST `W-184` divertor `N₂`/`Ne` radiative detachment & RMP ELM suppression (`DivertorHeatFluxSimulator`).
  - **Grand Sanctuary (`20.0.0`, `com.nucleolab.physics.grand20`)**: LEGEND-1000 / CDEX-1T `88% ⁷⁶Ge` `0νββ` LAr veto + PSD (`T½ > 10²⁸ yr`, `DoubleBetaDecaySimulator`), `1 MWe` NEP `¹³¹Xe` Hall/Gridded-Ion (`I_sp = 5,600 s`) + `3.2 MWth` closed-Brayton Stefan-Boltzmann $T^4$ radiator scaling (`NuclearElectricPropulsionSimulator`), and ITER `20 K` `300 m/s` Shattered-Pellet Injection crossing Rosenbluth runaway critical density `n_e/n_crit > 1.2` (`DisruptionMitigationSimulator`).
  - **Quantum & Bio-Nuclear (`21.0.0`, `com.nucleolab.physics.quantumbio`)**: Clinical `3.0 T` MRI `¹H` Larmor precession (`127.73 MHz`, `0.00 µSv` zero ionizing dose, `T₁`/`T₂` contrast, 5-Gauss safety, `NuclearMriSimulator`), Linear-Quadratic $S(D)=e^{-\alpha D-\beta D^2}$ high-LET `¹²C` vs hypoxic tumor `OER` & `5×2 Gy` fractionation (`RadiobiologyLetSimulator`), and 2024–2026 `²²⁹Th` `8.3557 eV` (`148.38 nm`) VUV solid-state `CaF₂` nuclear clock (`10⁻¹⁹·⁶`, sub-mm gravitational redshift, `ThoriumNuclearClockSimulator`).
  - **Nuclear Civilization (`22.0.0`, `com.nucleolab.physics.civ22`)**: Bithermal Girdler-Sulfide `32 °C` (`α=2.33`) / `130 °C` (`α=1.80`) `D₂O` heavy-water separation + vacuum finish (`99.75% D₂O`, `H₂S` interlock, `HeavyWaterSeparationSimulator`), high-$\beta$ (`0.85`) aneutronic `D–³He` (`~68%` direct recovery) & `p–¹¹B` ($Z_{\text{eff}}^2$ Bremsstrahlung wall + $T_i \gg T_e$ decoupling, `AneutronicFrcSimulator`), and 3-loop positive-pressure ($P_{\text{clean}} > P_{\text{steam}}$) `0.00 Bq/L` 12-effect MED nuclear desalination + "Warm Nuclear #1" city district heating (`>82%` total thermal utilization, WHO `10,000 Bq/L` tritium standard, `NuclearCogenerationSimulator`).
- The 22 performance suites time different simulator workloads. The sum of their individual means does not measure elapsed server tick time or TPS.

## 22.2.1 · Game measurements and validation

The personal badge samples the same detector position and armor transmission model as the periodic player dose update. The daily counter integrates each sampled rate over the tick interval and starts a new total when the overworld day changes. Existing saves start their daily record on the first sample after upgrade. Lifetime totals remain separate. The displayed time projects the remaining portion of a 100 µSv **game target** at a constant simulated rate. It does not predict future movement, a day change or real-world exposure. A zero rate with budget remaining displays more than 600 hours. A reached target displays zero.

The full structure bonus requires the structural members at their blueprint offsets in one horizontal rotation about the console. Decorative paving does not contribute unless it forms part of a specified subsystem. The NTR stand, Super-K tank and irradiation bunker retain their older campus layouts. The heavy-water tower shell spans 7 × 7 × 5 blocks. Nominal site dimensions, teaching models and game bonuses do not establish real facility dimensions or measured performance.

## WP-174 · 22.2.2 · Measurement and simulation

The analyzer displays a finite physical half-life for four nuclides that remain terminal in the game. Xe-136, Bi-209 and Ca-48 use the [IAEA ground-state data](https://www-nds.iaea.org/relnsd/v1/data?fields=ground_states&nuclides=all). Ge-76 uses the [GERDA two-neutrino measurement](https://arxiv.org/abs/2308.09795). The Be-10 label follows [NUBASE2020](https://www-nds.iaea.org/amdc/ame2020/NUBASE2020.pdf). The teaching clock and saved decay branches are unchanged. Dyes on reference vials, the calcium capsule charge and the compact tower purity penalty are game mechanics.

A compact heavy-water teaching run can earn the initial experiment step. The model reserves the 99.75% milestone for a full tower meeting that displayed purity. The water tester requires a nearby water source or a controller with valid model interlocks. Its simulated output cannot establish potability. The [WHO radionuclide table](https://cdn.who.int/media/docs/default-source/wash-documents/water-safety-and-quality/dwq-guidelines-4/gdwq4-with-add1-annex6.pdf) lists a tritium guidance level of 10,000 Bq/L.

Quiz corrections include delayed heating after a beam trip, internal conversion, the difference between the historic 5-gauss contour and current MRI safety practice, and the SCRAM backronym. See the [ACR safety manual](https://cs.acr.org/-/media/ACR/Files/Radiology-Safety/MR-Safety/Manual-on-MR-Safety.pdf) and [NRC historical account](https://www.nrc.gov/education-regulatory-research/history-101/putting-the-axe-to-the-scram-myth).

## WP-175 · 22.3.0 · Blueprint coordinates

Plan offsets are integer blocks relative to the matching machine console. Local +Z points along the builder's forward direction and +X to the right. Slice counts include optional decoration. Gold entries follow the structural matcher and include the controller. Client settings affect presentation only. No game clock, dose calculation, nuclide or achievement changed.

## WP-176 · 23.0.0 · Display conventions

The MRI arrow denotes transverse precession. Clock comb teeth encode separate spectral components schematically. The FRC, countercurrent loops, muon spin, antihydrogen fall, ion plume, shattered pellet and cyclotron extraction are time-scaled illustrations of the apparatus. They carry no calibrated timing, simulated particle counts or new results. Only the instrument readout reports the model output. Geiger clicks use a logarithmic response with a refractory interval, not a calibrated count rate. RPS voting and SCRAM latching remain server-side.

## 23.1.0 · 外观与读数 / Visual interpretation

大型装置的环段、外壳、桁架和剖面用于识别设备。装置的 1:1 标记沿用游戏内蓝图的方块尺度。可见孔径、颜色和动画速度不能换算为实测参数。请以仪器面板和实验记录为准。

The 1:1 label refers to the block blueprint at player scale. Visible apertures, colours and animation timing are illustrative. Use instrument readings and the lab record for results.

## 23.2.0 · 接触范围 / Contact geometry

碰撞用于确定玩家在游戏中的通行范围。固定外壳使用每格 8 × 8 × 8 的局部体素近似。演示光束、粒子、悬浮读数与运动示意不产生碰撞。辐射屏蔽、物料计数和结构校验继续按真实游戏方块计算。

The collision geometry defines in-game access only. Animated demonstrations are non-solid. Shielding calculations and assembly checks continue to use world blocks.

## 23.2.1 · 检修通道 / Maintenance access

新增台阶和跨环检修桥属于通行设施。它们不参与必需部件计数。磁体、屏蔽层和校准台保留原位。供电方块位置调整不改变设备的能量需求。通行测试仅验证游戏内的移动与交互。

Stairs and service bridges are optional for structural validation. Magnets, shielding and the calibration bench retain their positions. Relocating buffers leaves the energy model unchanged. Access tests cover in-game movement and interaction only.

## 23.3.0 · 人体比例与教学模型 / Player scale

以站立玩家 1.8 格为参照，区分桌面仪器、落地机身和嵌入式操作面板。外壳按像素分格后用于显示、碰撞和选取。新示范站的压水堆封头和沸水堆上段为教学展示结构，原有堆芯扫描、热功率与回路判据保留。模型包围盒不能用于估算屏蔽厚度、真实剂量或工程布置。[比例、来源与限制](RELEASE-23.3.0.md)

The player is the visual reference. Added upper structures illustrate vessel proportions without changing fuel columns, thermal output or loop classification. The model bounds do not specify shielding thickness, dose or engineering clearances.

### WP-181 · 汽轮机显示 / Turbine rotor

高温堆外壳参考石岛湾容器高度。其余示范堆保留教学比例和原有内部判据。主控面板仅在结构完整时显示整根转轴。此项校正不改变发电计算。 The rotor is visible only after a complete assembly scan. Power calculations are unchanged.

## 23.4.0 · Physical display scale / 展示比例

The standing player spans 1.8 blocks. Large plots take one block as approximately one metre. Circular beamlines use the continuous design radius C/(2π) and rasterize the annulus about that centreline. Rounding, visible cutaways, shielding thicknesses and clearance can change the occupied volume. Equipment model dimensions do not change the target masses, flight paths, efficiencies, dose, thermodynamics or precision bonuses used in the teaching simulations. Legacy achievement checks still accept the existing complete teaching plans.

[逐项参照](RELEASE-23.4.0.md)列出了主尺寸、局部借鉴、整格取舍和缩尺范围。建筑大小只影响空间呈现和结构识别。机房、园区和教学设施的摆放不能用作工程设计依据。

## 23.5.0 · 装置几何尺度

游戏中以站立玩家高 1.8 格为参照，1 格对应约 1 m。英制原始资料按每英尺 0.3048 m 换算。直径、半径、净空和外包分别标注。圆环周长取中心线 2πr，方块边界存在栅格误差。干涉臂量至端站中心，64 + 41 × 96 = 4,000 m。展示长度不改变游戏中已有的物理模型。

同一堆型可能采用多种容器设计。展品只对照指定型号的可查部件，参观剖面、支撑件、教学仪表和独立操作回路不能用于推断实物工程布局或性能。参见[逐项尺寸来源与保留的教学简化](RELEASE-23.5.0.md)。

## 23.6.0 · 比例堆与游戏模拟的边界

`WorkingVessel` 先核对实际世界中的外形、剖面模块、驱动、配套设备与图纸标识，再从实际接口查找相连管线、换热设备、汽轮机和散热端。控制台和渲染按实际参照外形显示。旧的自由拼装识别路径与尺寸约束继续保留。

预设机型在完整时使用原课堂模型中的等效分组与尺寸单位，剖窗中的图标数量不参与真实工程计算。高温气冷堆双模块共用一套课堂状态。历史馆藏堆采用简化的石墨水冷散热演示，不模拟原厂工艺。热量、游戏功率、产物与 FE 是模组教学量。直接循环的石墨水冷机组允许已连通的汽轮机取用模拟热量，纯散热机组没有电力输出。只有推进模拟时才结算 FE，重复同步按钮状态不重复发电。

比例、公开资料与操作范围详见[23.6.0](RELEASE-23.6.0.md)。

## WP-185 · 23.7.0 · 实体结构与实验结果

控制器把旋转后的部件坐标按区块分组。结构完整时才调用原实验模型。5 游戏刻为日常复查间隔，执行按钮触发同刻检查。比较器的 15 表示该台上次执行成功且仍在线，0 表示未运行。两者都没有物理单位。一次性测量与产物只在实验动作中结算。多次复位不改变实验产量。实物参照范围与限制见[十套装置](RELEASE-23.7.0.md)。

The comparator reports a latched game state. Its level does not encode beam current, treatment dose, power or reaction rate. Operating a console validates a discrete experiment once. Periodic structure checks never repeat the experiment.

## WP-186 · 23.8.0 · 现场读数与停机

本次 32 套装置将已绑定且结构合格的状态传入各自原有的实验模型。模型按次计算，联锁按游戏刻复查。现场灯和比较器显示上次实验成功后是否仍在线。急停演示可以完成教学目标，同时切断运行输出。现场灯在区块可访问时随主控台状态更新。投影到方块网格的尺度、可见剖面和取整范围见[各装置说明](RELEASE-23.8.0.md)。

The instruments run discrete educational simulations. A field lamp represents an active controller. It carries no calibrated physical quantity. Completing the historical emergency-stop exercise latches the output off. Optional extensions beyond the initial interferometer arms illustrate distance and are outside the local interlock.

## WP-187 · 23.8.1 · 联机运行信号

同一批次只有一次物料结算。若燃料处理装置的成品尚未取走，另一个玩家再次请求时，仍先检查设备完整性，再保留原批次结果。现场灯和控制台比较器是离散的游戏状态指示。区块卸载、跨客户端延迟和光影亮度都不改变科学模型的输入、量纲或物理常数。

An unavailable remote section suspends operation. When changing the pilot light next to an unloaded section, the server updates its lit state without propagating a neighbour update into that section. With adjacent sections available, ordinary updates including comparator notifications are retained.

## WP-188 · 23.8.2 · 可见性与服务器保存

客户端的远景遮挡判断只影响画面。收到区块后重算遮挡不会修改服务器的已加载区块集合、设备几何或材料状态。服务端仅跳过已被撤销的区块卸载重试。有效卸载、联锁、故障复位、剂量和产额的计算方式保持不变。网络往返时间包括客户端帧调度与专服等待，不能用作装置的物理响应时间。

## WP-189 · 23.9.0 · 位置、测量和显示

以桌面中心为坐标原点，由建造朝向决定纵轴。四个 X 射线管位的横向坐标为 −2、−1、1、2 m。γ 台固定在中轴。测量距离取所选发射口到仪器的轴向间隔，单位由服务端的厘米换算成米。每个游戏刻每轴最多移动 5 cm，属于演示动画速度。玩家或生物进入台面、缺件或区块不可用时暂停。客户端插值只用于绘制。

原教学参考场在 1 m 处的空气比释动能率除以以米为单位的距离平方，再按谱质换算为个人剂量当量率。扩大到 7 m 的计算范围让 γ 台全程有对应读数，原小型桌的最大设定仍为 4 m。X 台按 NIST 的测量距离设置 0.60 至 4 m，4.60 m 停放位禁发证。四个管位共用教学谱质库。体模、对准和准直影响读数与发证条件。更换仪表可改变画面与证书对象，各仪表沿用原有教学响应。计量常数及简化见[逐室资料](RELEASE-23.9.0.md)。

## WP-190 · 23.10.0 · 八种参考仪器

校准件与建筑的尺度分开标注。仪器静态机架以毫米描述，姿态跟随操作台的水平朝向。方块模型和选区采用同一组机架构件，细小的活动件另有便于操作的选区。公开设备图和游戏近似见[各室资料](RELEASE-23.10.0.md)。

新球形锰浴的几何直径为 98 cm，对应原有泄漏修正模型的半径输入 49 cm。旧装置继续使用其原参数。测量由服务端计时，32 个游戏刻仅用于课堂操作反馈，不是物理测量时长。配对机头、有效样品、位置和控制台设置共同决定能否完成采集。中断不发证，存取的样品由同一份物品栏管理。

## WP-192 · 大型堆型的能量转换与计量信号

`PlantCycle` 描述每个展项选用的功率路线与末端散热方式。原有 `hasCoolingTower` 字段在新图纸中表示散热路径完整，具体冷端由图纸决定。湿式自然通风塔与风机塔可以显示水雾，河海、池、干冷与空气散热器不使用湿塔水雾。汽轮机沿用课堂相对效率，干冷端提高模型冷端温度。气体透平采用理想气体布雷顿教学关系，效率受模型温差、轴系与损失限制。参数只用于游戏演示。主机转速、FE 与雾量分别积分或计算，启动时允许轴转动而尚无有效温差。直接水循环展示短寿命 N-16 提示，忽略真实输运、管长和屏蔽设计。

大型直流超临界水堆以给水泵组、无独立蒸汽发生器的通路及完整透平识别。旧小型教学方案保留原稳压部件判据。反应堆类别、传热路线、场址选择彼此独立。几何检查采用游戏实物，反应性、热惯性和发电倍率仍用等效参数，不能从积木数量推断原型功率或工程尺寸。

联机计量台的快中子输入取影锥测量模型的直接注量率，热中子输入取裸金与镉包金比较模型的热中子注量率，单位均为 n/(cm²·s)。检测器响应沿用原有离散谱近似，未叠加虚拟伽马背景。大厅停机、探测件不在位或未通过标定时不传输参考场。仪控室的区域监测器另读当地游戏辐射场。详见[各机组和适用范围](RELEASE-23.12.0.md)。

## WP-193 · 23.13.0 · 临床与科研园区

`MedicalCyclotronSimulator.remaining` 采用 A = A₀ 2^(−Δtick / (1200 T))，T 为分钟，按每秒 20 个游戏刻。热室沿用原模拟器的回收率，对生成时刻的活度按相同比例折算，避免在换手时重新起算衰变。影像室只读取井型活度计核验过且核素匹配的样品。物品批号用完整 UUID，显示短码只供辨认。

`SpallationSourceSimulator.flightUs` 的飞行时间为 10⁶ L λ / 3956.0339，单位 µs，输入单位 m 与 Å。分辨率只含 Δλ/λ = Δt/t 的计时贡献，演示脉宽为 50 µs。光源按 I = I₀ exp(−t/τ) 显示储存电流，初值 300 mA，τ 取 1200 个游戏秒。直线注入流强为教学指示值，不用于推算实际装置参数。参考资料与适用范围见[园区操作说明](RELEASE-23.13.0.md)。

## 23.14.0 · 精密实验教学模型

彭宁阱的回旋频率采用 |q|eB/(2π mᵤ A)，用 [CODATA 2022 常数](https://physics.nist.gov/cuu/Constants/Table/allascii.txt)将以 u 表示的质量换算成 kg。忽略电子束缚能和电荷态的质量修正。7 T 下，所设 11.04372 u 的一价离子和 131.93906 u 的十价离子分别约为 9.733389 与 8.147157 MHz。两种中子寿命读数用于展示历史测量方法差异，束流模式不要求瓶内磁悬浮。

SANS 采用 q = 4π sin(atan2(r,L)/2) / λ，两个半径取 0.035 与 0.495 m。波长用 Å，q 用 Å⁻¹。三组曲线为教学形状因子。AMS 用 t = −T½ ln(f)/ln(2)，木炭、石英和其他演示件分别预设剩余比例 0.5、0.875、0.75。该模型不包含生产率、暴露史、储库或污染修正，地质样件读数只展示单一衰变时间尺度。正比管按核素表的 α 线、分支权重和台架峰宽形成 64 道直方图。偏滤器的损伤百分数为游戏累计值，不代表真实材料寿命。

探头、模拟读出与实验边界见[本版说明](RELEASE-23.14.0.md)。

## 23.15.0 · 建筑轮廓与运行判据 / Buildings and operating checks

新建大厅的拱肋、幕墙和采光顶使用局部坐标下的椭圆、椭球截面与筒拱。共享弧段按切线方向和法向偏移选取离散截面，渲染、碰撞和选取使用同一组长方体。圆弧精度受方块网格约束。展示天窗、绕组外罩和汽轮机棚不增加测量项、反应性或功率。仪器的测量头、导轨、冷却回路等原检修点仍参与联锁。整个建筑的外廓不能用来推算真实设备尺寸或屏蔽性能。

The shell is a separate construction layer. The existing equipment plans determine faults and restarts. Quantised tangent pieces share geometry with their pick and collision shapes. Display jackets, roof spans and colours carry no calibrated value. This release changes no solver, source term or experimental constant.

## 24.0.0 · 教学大气与碳收支 / Classroom carbon budget

物理计算集中在 `com.nucleolab.physics.climate.Atmosphere`。浓度 C 用 ppm，取 C₀ = 280 ppm。CO₂ 辐射强迫近似式 ΔF = 5.35 ln(C/C₀) W/m²，见 [IPCC AR5 WGI 第八章补充材料](https://www.ipcc.ch/site/assets/uploads/2018/07/WGI_AR5.Chap_.8_SM.pdf#page=16)。游戏在 (280, 0)、(380, 0.8)、(450, 1.5)、(550, 2.5) 之间按 ΔF 的比例插值，末段向上外推。温升单位为 °C。教学刻度用于安排玩法，不能用来预测地球气温。以未舍入的 C 划分四阶，分界见[操作说明](RELEASE-24.0.0.md)。

[IPCC AR5 WGIII 附录 III 表 A.III.2](https://archive.ipcc.ch/pdf/assessment-report/ar5/wg3/ipcc_wg3_ar5_annex-iii.pdf#page=7) 给出的煤粉发电、核电生命周期排放中位数分别为 820 和 12 g CO₂eq/kWh。它们用于比较路径，核电机组现场不向游戏烟囱排放。发电占比按本模组两类汽轮机和燃煤发电机实际生成的 FE 累计，不推断第三方电力来源。传统炉与供热锅炉不计入发电分母。

- 世界共享有限碳库，初始 360 ppm，限制到 315–900 ppm。10 kg 折合 1 ppm，4,000 FE 折合 1 kWh。倍率同时作用于排放、吸收和颗粒物新增量。全部换算、阈值和产率都是游戏参数。
- 一份煤的发电量为 16,000 FE。燃煤发电机按实际生成量计，满电停烧。原版三炉在扣料时一次记 3,280 g，木炭乘 0.8，煤块按十份。迁移中途已点燃的燃料不追记。加载且运行的老锅炉每 20 刻记 50 g。
- DAC 每轮 32,000 FE，毛捕集 6,000 g，核电路径扣 8 × 12 g 后净移除 5,904 g，即默认减 0.5904 ppm。若同耗能改用煤电会净增 560 g，因此只接可追溯汽轮机。降到下限后停机。储碳块是封存凭证，游戏省略了吸附剂再生细节和矿物原料。邻接运行中的机组且热功率为正、核心温度 ≥ 750 K 时处理时间减半，电费不变。树苗成功长成一次扣 900 g。
- 区块 PM2.5 为无量纲教学指数。增加量为排放克数除 160，上限 160，间隔 t 刻后乘 exp(−t/2400)。保留最近排放的 4,096 个维度区块记录，不加载远处区块。酸雨、热浪和烟霾是教学反馈，CO₂ 浓度无法单独推断真实酸雨或颗粒物浓度。
- 影响露天 CropBlock 的生长尝试。四阶额外阻止概率为 0、12%、32%、60%。受污染后在清净区完成 DAC 移除可触发丰收，22% 的默认生长检查直接通过。温室按实体遮顶判定。寒区仅可在同一次天气调用中撤回新生薄雪或新结冰，1/8 抽样，限每 1,200 刻至多一处。已有雪冰不参与。
- `ClimateData.pm` 可按位置读取区块指数，`basementRadon` 留空，校医角预留。没有新增疾病、诊疗或后续设施。

The logarithmic forcing approximation and lifecycle medians above inform a finite classroom reservoir. FE conversion, temperature interpolation, crop responses and the local particulate index are gameplay parameters. The simulation does not provide forecasts or health assessments.

## 24.1.0 · 空间标尺和可视信号 / Geometry and visible signals

一格代表一米。眼高 1.62 格与站姿碰撞高度 1.8 格分别用于视线和通行检查。方块的外观高度、设备原型尺寸、压缩的物理时间和功率模型各自独立。检修层、冷却塔上段和发电机端盖不参与热平衡。聚变装置沿用原有实验参数和控制器，按实例的图纸判断缺件。详见[原型与教学包络](RELEASE-24.1.0.md)。

蓝色水下粒子提示池内活动或探测事件。束流光点提示脉冲传播方向。仿星器的发光轨迹用于辨识磁面走向。这些颜色、粒子寿命和动画速度均为教学信号，不能从中读出剂量、光子计数、束流速度或等离子体温度。切伦科夫辐射需要带电粒子在介质中的速度超过该介质中的光相速度。

One block represents one metre. Standing height is 1.8 blocks and eye level is 1.62. Platforms, extended tower shells and generator end covers do not alter the energy balance. Each fusion console checks its own installed drawing. Blue pool cues, beam markers and toroidal tracers convey operating state. Their brightness, speed and lifetime are illustrative. Cherenkov emission requires a charged particle to exceed the phase velocity of light in the medium.

<a id="clinical-242"></a>
## WP-198 · 24.2.0 · 氡与临床随访 / Radon and clinical follow-up

### 从矿室到监测仪

`com.nucleolab.physics.oncology.Exposure` 将连通空气看作混合均匀的一室。令源项 S 的单位为 Bq/(m³·h)，换气次数 n 的单位为 h⁻¹，室外浓度 C₀ 取 10 Bq/m³。用 [Rn-222 的约 3.82 天半衰期](https://www.epa.gov/sites/default/files/2018-12/documents/radon-22-decay-chain.pdf) 计算 λ = ln(2)/(3.8235 × 24 h)。从 dC/dt = S + n C₀ − (n + λ) C 得到

`C(t) = C∞ + (C(0) − C∞) exp(−(n + λ)t)`，其中 `C∞ = (S + n C₀)/(n + λ)`。

20 游戏秒折合 1 换气小时。封闭、通向露天、通电排风各用 0.14、4、8 次/小时。源项取 35，低于海平面 20 格再加 28，相邻花岗岩或深板岩每块加 2（最多 40），晶质铀矿每块加 40（最多 120）。这些是关卡参数。现实中 [WHO 的 100 Bq/m³ 住宅参考水平](https://www.who.int/news-room/fact-sheets/detail/radon-and-health) 针对年平均，低于参考线仍有风险。游戏瞬时读数不能用于验收建筑。

每次最多遍历 512 个已加载的连通空气格，小房间以最低角记忆浓度，大洞穴按 8 格分区近似。每维度保留至多 4096 条近期记录。采样间隔用本次风机和开口状态外推，未模拟压差、渗流、气溶胶沉积和氡子体输运。首次访问从室外浓度开始。

### 风险分与症状

[LNT 辐射防护模型](https://www.epa.gov/radiation/radiation-health-effects) 用线性关系描述群体的附加风险。教学剂量代理为 `D = rate × 秒数 / 3600 × exp(−τ)/(1+r²)`，r 以格计，τ 为沿途光学厚度。缩短时间、增加距离或屏蔽都能减小 D。接入实际游戏辐射场时，距离和体素屏蔽已在各通道计算，玩家沿用个人剂量率，避免重复衰减。

每 5 秒取一次样，监测仪每秒更新。以下全部是可逆玩法。令 x⁺ = max(0,x)，C 为氡浓度，P 为 24.0.0 本地燃煤细颗粒物指数（无量纲），H 为游戏外照射率（μSv/h）。

`L = min(1, (C−100)⁺/400 + (P−60)⁺/90 + (H−1)⁺/100)`。

有负荷时每秒加 L/36 分，否则每秒减 1/18 分，限制在 0–100。四舍五入前跨越 50、90 分触发预警。满分每秒增加 1/240 的事件率，可选自然事件率为每秒 1/1,800,000。按 `1 − exp(−总事件率 × 风险倍率 × Δt)` 抽样。病灶类型等权，不能从环境反推肿瘤类型。这个分数没有发病概率或流行病学单位，归零也不会擦除剂量计历史。已形成的病灶需治疗。

默认病程按加载时间满 1、3 小时进入中、晚期。各期暂减生命上限 1、2、3 颗心与玩家挖掘速度 4%、8%、12%，不作周期伤害。康复移除修饰，600 秒内不新发且风险增速乘 0.1。配置及实机路线见[操作说明](RELEASE-24.2.0.md)。

### 体外活度与体内滞留

`Theranostics` 用 `A(t) = A₀ 2^(−t/T物)` 计算瓶中活度，1200 刻为 1 分钟。出热室、过井型台与标记时保留衰变损失。体内单室模型再加入独立清除，`1/T效 = 1/T物 + 1/T生`。下表物理常数取教学精度，生物半衰期为本作示例，实际随载体、器官及患者改变。参见 [IAEA 核数据](https://www-nds.iaea.org/relnsd/vcharthtml/VChartHTML.html) 与 [IAEA 核医学物理教材](https://www-pub.iaea.org/MTCD/Publications/PDF/Pub1648web-19833477.pdf)。

| 核素 | 物理半衰期 | 示例生物半衰期 | 用途 |
| --- | --- | --- | --- |
| ¹⁸F | 109.77 分钟 | 120 分钟 | FDG PET/CT |
| ⁹⁹ᵐTc | 360.4 分钟 | 360 分钟 | 双探头 SPECT |
| ¹³¹I | 8.0252 天 | 120 小时 | 甲状腺病灶 |
| ¹⁷⁷Lu | 6.647 天 | 72 小时 | β⁻ 靶向 |
| ²²⁵Ac | 9.92 天 | 96 小时 | α 靶向 |

PET 报告按 `(1 + 分期) × √对比度` 模拟相对摄取，SPECT 读取相机对比度，MRI 取两种组织信号差的绝对值除以信号和。临床分型来自游戏病例，图像模型不承担自动诊断。靶向药响应取相对活度乘 60 分钟滞留比，锕另乘 3 体现高 LET 的教学权重。真实 [α 核药相对生物效应](https://pmc.ncbi.nlm.nih.gov/articles/PMC10495309/) 会随终点而变。服碘后提示减少近距离接触，现实防护时间遵循[临床团队的个体化指导](https://www.thyroid.org/radioactive-iodine/)。

### 机架与脉冲

- `BeamModels` 与原机架共用 30 个 1 cm 深度区间。质子射程取 0.0022 E^1.77，碳离子取 0.00058 E^1.78（E 为 MeV/u，射程为 cm，限 3–28 cm）。平台叠加高斯峰、远端截断和碳离子碎裂尾。展宽由 σ = 0.75 改为 1.8 cm。峰位与目标相差须在 1.8 cm 内，靶区至少 78%。此参数曲线仅演示[深度剂量分布](https://www.cancer.gov/grants-training/training/resources-trainees/courses-fellowships/traco-radiation-oncology-2022.pdf#page=68)，不用于制定计划。
- [BNCT](https://www-pub.iaea.org/MTCD/Publications/PDF/CRCP-BOR-002_web.pdf#page=44) 区分入射超热中子和组织内慢化后的热中子俘获。¹⁰B(n,α)⁷Li 的短程产物贡献局部剂量。模拟用 42 乘局部热化比例代表有效载硼量，沿用机架双区响应。必须核对本次患者给药记录，硼砂模体不能替代给药。
- FLASH 演示脉冲为 10 Gy / 0.08 s = 125 Gy/s。平均剂量率严格大于 40 Gy/s 且脉宽不超过 100 ms 时，游戏正常组织相对权重由 0.75 降为 0.30。仅游戏中允许全分期快速康复且无附加副作用。[FLASH 研究](https://pubmed.ncbi.nlm.nih.gov/38508786/)仍在评估[组织、时间结构和剂量等条件](https://pubmed.ncbi.nlm.nih.gov/39304401/)，单个阈值不保证临床获益。
- 所有路线均需合适病种、有效报告和合格响应。游戏清除阈值为 0.55 + 0.1 × 分期（1–3），响应与权重均无量纲。以上数值不可用作医疗建议、用药量或照射参数。

### English model notes

The well-mixed room uses exponential removal by decay and ventilation. One air hour lasts 20 game seconds. The WHO line refers to an annual mean. The classroom score combines simulated radon, the local coal index and shielded dose rate. It can fall to zero while the dosimeter retains its history. Disease rolls and stage timers are gameplay choices. They do not predict individual risk.

Vials undergo physical decay. The teaching model adds biological clearance only after uptake. PET uptake and MRI or SPECT contrast illustrate the selected case. The gantry draws a parametric Bragg curve and distinguishes incident epithermal neutrons from thermal capture in tissue. The FLASH pulse, normal-tissue weights, response thresholds and guaranteed recoveries belong to this game. They cannot establish safety, treatment efficacy or a clinical protocol.

<a id="field-243"></a>
## 24.3.0 · 从信号到材料 / From signals to materials

本节对应 `com.nucleolab.physics.field.FieldPhysics`、`XenonPoisonModel` 和旧版气候账本。物理量采用资料注明的单位。所有物品数量、阈值、合成步骤、奖励和时间倍率只适用于游戏，不能用于生产、医疗、辐射防护或地质选址。

### 光源和成像

[高能所的 HEPS 加速器说明](https://ihep.cas.cn/dkxzz/HEPS/zzjs/jsq/)列出 6 GeV、1360.4 m、48 个改进型混合七弯铁消色散单元和水平自然发射度 ≤60 pm·rad。增强器周长约 454.5 m。[装置设计指标](https://ihep.cas.cn/dkxzz/HEPS/gdtp/)中的亮度目标高于 10²² photons/(s·mm²·mrad²·0.1% BW)。[上海光源加速器介绍](https://ssrf.sari.ac.cn/dkxzz/tbfs/jsq_gb/)给出 432 m、20 个 DBA 单元及 3.9–4.2 nm·rad。[上海光源资料](https://sinap.cas.cn/xwzx/cmsm/201510/t20151019_4440655.html)给出 3.5 GeV。

- 取等效半径 C/(2π)，约 216.52 m，按 217 格圆心半径描绘。336 块主环弯铁按 48 组、每组 7 块排布。增强器用两段 177 格直线和两个半径 16 格的半圆表示。按 1 格 1 m 画廊道，用站姿 1.8 格的玩家作标尺。站房、径向束线及增强器形状为展陈布局，未复刻现场土建图。
- 演示选 58 和 3900 pm·rad。固定波长 λ=100 pm、束流和垂直光学，取衍射尺度 d=λ/(4π)，横向相干权重 d/(d+ε)，再除以 ε 构成教学排序指标。它刻意强调发射度，未求解波荡器谱、能散或束线传输。界面比值不能换算成两台装置的实测亮度比。
- 按 [IAEA 中子层析资料](https://nucleus.iaea.org/sites/accelerators/CaseStudies/SiteAssets/Scientific%20Details%20PDF%20files/Rescuing%20ancient%20glazed%20tiles%20using%20neutron%20tomography.pdf)的材料反差，用 exp(−aL−bW) 对比铅和水。L、W 是示意厚度。慢中子系数为 0.08、1.8，X 射线为 2.4、0.09。谱、几何和散射均会改变结果。读数揭示藏品、氢材料或裂纹，修复另耗包壳，已耗尽的燃料不能复原。

### 勘探与分离

[IAEA 放射性测量资料](https://www-pub.iaea.org/MTCD/Publications/PDF/Pub1463_web.pdf#page=50)列出 ²¹⁴Bi 约 1.76 MeV 和 ²⁰⁸Tl 约 2.62 MeV 的谱窗。在放射性平衡等假设下可用于推断铀、钍分布。游戏在每轴 ±8 格的已载入范围对两个通道分别求和 B+ΣA/(1+r²)，用合计的空间梯度指示方向。B 为 2、1，矿块权重见 Layer。此处没有模拟氡迁移、矿物自吸收、计数噪声或仪器刻度。井下剖面使用方块真值和相对响应表，不能从单条中子曲线唯一反演岩性。探矿不会改变辐射场的剂量读数。

[瞬发 γ 活化分析](https://www-pub.iaea.org/MTCD/Publications/PDF/te_1142_prn.pdf#page=15)提供元素信息。分选、提纯和成材合并成一个游戏工序。普通深板岩每批稀土 10%、锗 3%、铀微粒 8%、金 4%，余下为砂砾。尾矿前四项概率加倍。12N 代表提纯后的游戏物品。地浸模型参考[井对示意](https://nucleus.iaea.org/sites/orpnet/orpnet-cp/Shared%20Documents/T2-Alemayehu-ISL-Uranium-Mining-USA.pdf)，只表示井对、循环电耗和地下资源扣减。未评价地下水影响，现实中水本身不能完成整个流程。

独居石给出镱靶，随后调用既有 Lu-177 辐照与热室路线。萤石到核光钟晶体省略掺杂工序，锂矿两支路线省略同位素分离。锆与铪教学产出 3∶1 不代表天然含量。低吸收包壳把氙毒课程的每步磨耗乘 0.55，不改变氙动力学。铪棒把部分插入 x 映射到 x+0.24x(1−x)，两端点保持原值。原有 SCRAM、温度反馈与换料条件继续生效。HALEU、LEU 和贫铀数量均是库存单位。

### 作物与低功率能源

[FAO/IAEA 育种资料](https://www.iaea.org/sites/default/files/18/08/mutation-breeding-for-crop-improvement.pdf)描述辐照、选育和多代繁育。游戏把筛选压缩为 P(u)=0.65 max(0,1−((u−1)/0.75)²)。u 是无量纲档位，普通 1，潜行 0.5。抗旱品系每次有效随机刻长两级，不受本模组露地干旱惩罚。保鲜口粮使用独立加工分支。[FDA 食品辐照说明](https://www.fda.gov/food/buy-store-serve-safe-food/food-irradiation-what-you-need-know)说明规范的食品辐照不会使食物带有放射性。原版食物没有腐败计时器，保鲜收益由营养和饱和度表示。

[镍活化资料](https://www-pub.iaea.org/MTCD/Publications/PDF/TRS389_scr.pdf#page=30)说明 ⁶²Ni 俘获中子形成 ⁶³Ni。用密封源的 β 伏打效应解释低功率供电。靶材、活化时间和电池寿命均作游戏简化。“50 年”表示设计情境。游戏不扣电池寿命，也不允许它向工业 FE 电网供电。

### 发电与废物

- [ITER 包层研究](https://www.iter.org/machine/supporting-systems/tritium-breeding)说明氘氚反应中子在含锂包层中的产氚作用。游戏设 TBR=1.14×覆盖率，装入包层代表满覆盖。每批消耗氘和包层，最多输出 800,000 FE，每刻最多新生成 8,000 FE。清洁电量只在生成时入账。满缓冲暂停，继续供料才能连续发电。该设定不代表 CFETR 或 DEMO 已商业并网。
- [日本原子能研究开发机构](https://www.jaea.go.jp/04/o-arai/en/research/research_03.html)介绍高温气冷堆和硫碘循环。模型检查相邻区域内运行堆型、氦冷、正热功率和出口温度 T。T≥950 K 时显示教学效率 0.52(1−300/T)，否则停产。每批间隔 200 刻。省略热回路能量回扣、液化功与储运。零碳只按游戏燃料使用阶段记账。
- [Posiva 的多屏障说明](https://www.posiva.fi/en/index/responsibility/faq.html)涵盖铸铁内衬、铜壳、膨润土和基岩。其实际方案直接封装乏燃料。游戏把现有玻璃固化路线接到多屏障概念，保留前端湿式冷却。示意泄漏指标 exp(−4C−0.75B−1.2R) 取罐体 C=0 或 1，B、R 是各层合格方块数。仅当两层各九块、Y≤−20、有邻接井且指标低于 10⁻⁶ 时，模型隐藏该罐外照射源并输出正常信号。屏障缺失恢复原固化块的外照射源。该指标不描述放射性核素随地下水迁移，也不预测万年完整性。

### Interpretation

The two light sources use published design parameters with an illustrative coherent brightness index. Ore signatures, separation yields, seed selection and the reactor service-life multiplier are game values. Breeding and thermochemical heat models describe a proposed fuel cycle. Electricity is counted once at generation. The repository checks physical layers and the monitoring well. A clear signal expresses containment in this simulation only.

## WP-209 · Detector cutaways / 受光面与读出

[Dimensions, sources and installation notes / 实物参数和资料](RELEASE-24.12.0.md)

JUNO uses an inward radial optical axis. Super-K uses a horizontal inward axis on its cylindrical wall and opposite vertical normals at the caps. Pixel faces approximate these directions. Angular coverage and tube counts in the cutaways are visual samples and do not alter the event kernels.

Borexino 的两层球囊对应不同缓冲边界。对撞探测器沿用六种教学材料，外形参考 CMS。锗串采用 LEGEND-200 光纤罩图示，四组电子学通道和原吨级灵敏度课程保持独立。切面间距、检修通道和展示照明不参与物理计算。

## WP-210 · Accelerator sections / 加速器剖面

For a circular reference orbit, use r = C / (2π) before rounding coordinates. The quoted circumference belongs to the orbit, not the outer building. For axial lengths we round the end positions, so all 32 display sections together span 198 blocks. Sample pins, coils and optical features are enlarged. Beam behaviour, the two live flight paths and the selection of the eight AMS positions keep the same simulation.

比例标注以参考轨道和设备外形为准。参观剖口与实验室支架经过简化，游戏联锁只代表装置完整程度。[逐台尺寸及依据 / Dimensions and references](RELEASE-24.13.0.md)

## WP-211 · 24.14.0 · 工业展厅的尺度 / Industrial exhibits

以 1 格约 1 m 和 1.8 m 玩家作比例参照。海淡塔约 39 m，塔底另设 5 m 泵层。发动机与真空舱分别按单机外廓、舱体外廓估算。塔内层板、吊具、样品、管束、测量支承和展厅通路用于辨认构造。外观分段不参与热力学计算，不改变原有产率或科学读数。各项引用、测量对象和近似范围见 [尺寸与布局](RELEASE-24.14.0.md)。

These changes affect display geometry and multiblock inspection. Existing numerical models and units are unchanged.

## WP-212 · 24.15.0 · 走近实验台 / At the instrument

按站立玩家 1.8 m 和每格约 1 m 对照实物。实验塔的高差、储存高度和光程均有各自的测量起点。PENTATRAP 电极、微束样品和钍核钟晶体在图中放大，模型上的示意线不代表可见辐射。保留既有物理参数、样品读数和记录格式。[原型、数据与近似范围](RELEASE-24.15.0.md)

The cited dimension belongs to the specified component. Microscale inserts are enlarged for readability. The numerical experiments and saved measurements retain their previous units and behaviour.

## WP-213 · 24.16.0 · 打开机房 / Inside the turbine hall

堆芯等效直径、压力容器内径和安全容器外径分别标注。展厅中的管束、泵头和轮级是局部剖面。操作台仍读取原有机组的热功率、冷却和发电状态。第二座模块外壳、展台转子和风轮均不参与能量计算。[逐台尺寸和原型资料](RELEASE-24.16.0.md)

Equipment cross sections are visual references. Only the installed plant contributes to the simulation. A second module shell adds no power, and a display turbine has no output capability.

## WP-214 · Classroom cutaways / 教学厅剖面

The compact displays use one block per metre where space permits. Tiny samples and electrodes are enlarged. Plant shells, towers and long vacuum vessels are condensed. Beam paths and pulses illustrate positions and timing qualitatively. Display geometry does not change the simulation parameters or the saved reactor state. The same section voxels define the model and both interaction shapes.

尺寸以指定实物部件为准。示意色带、动画和剖面尺寸不参与物理量计算。七座机组沿用原有工作部件和回路。[逐项参照与比例说明](RELEASE-24.17.0.md)

## WP-215 · NIF and CRAFT / 激光大厅与磁体转运场

Each NIF bay has two clusters of six bundles. Each bundle contains eight optical channels, two across and four high. The 48 original chamber ports represent four beams each. Beam paths and the CRAFT winding line and carrier are static teaching sections. No new energy or load calculation is inferred from their geometry.

NIF 两厅共 192 个光路截面，原靶室联锁仍检查 48 组入口。CRAFT 的测试容器、真空室样段和卧式线圈盒是不同部件。新转运工装不参与原有三工位的资格判定。见[原型尺寸与取舍](RELEASE-24.18.0.md)。

The two preview count rates in the neutron hall are simulated. Only the completed open-minus-shadow comparison is labelled as direct. A raw reading or a shadow-only reading is not a net count. The thermal position reports the bare to cadmium-covered activity ratio and a modelled fluence rate after comparison. Changing either input invalidates the previous measurement.

模型中 1 格按 1 m、1 像素按 6.25 cm 读取。三层 μ 子望远镜沿倾斜轴取 10 像素间距，参考值为 60 cm。非对称 UCNτ 磁阱从底到沿取 8 像素，约 50 cm。3 mm 圆片和 1.8 mm 晶体长边分别放大约 125 和 350 倍。对照件用于展示尺寸，不能把模型读数或教学活度当成仪器校准结果。见[各装置尺寸与主要来源](RELEASE-24.30.0.md)。

One model pixel spans 6.25 cm at nominal scale. The classroom chamber applies the existing game assay to the individual F-18 sample. The verified batch travels with that item. The assay alone does not establish a chemical identity. PET/SPECT sensitivity ratios shown by the simulation are model-dependent. Magnified sections, support frames and teaching galleries have no role in calculating activity.

## 24.31.0 · 批次寿命、电源与透射 / Lots, cells and transmission

[同位素工坊](RELEASE-24.31.0.md)区分两类换能。直接换能用 β 粒子产生的载流子形成电流。热电模块利用衰变热维持的温差发电。两条路线都以游戏中的初始出力乘以剩余比例。实物半衰期仅作展示。Ni-63 用约 100 年作展示，10,800 游戏秒作半衰期，沿用独立物品，不改变 80 核素图。另七种沿用核素表。代码中 `SourceModel`、`SourceLot` 及样品分析的职责分别是计算、保存批次、记录物料。

- 批次在经过 Δt 游戏刻后剩余 `f = f₀ · 2^(−Δt/(20 T))`，T 以游戏秒计。核验已有样品时 f₀ 取当刻的母核份额，核验旧镍源或新靶盒时沿用相应入口的记录。箱中、断电、换壳和移交都不会重置批次时钟。区块卸载期间不追发 FE。
- 底座只向外输出，分数 FE 留到下一刻，满载舍弃溢出。`f < 1/64` 为课堂停用阈值。随身负载另要求直接换能出力至少 0.02 FE/t。固定功率、温差恒定、无热惯性、无额外电子器件老化都是课堂近似。
- 空程以批号和当时的 f 标记。比较时按同一批次衰减校正空程计数 I₀，再由两格材料得到 `I ≈ I₀ · exp(−s · (a₁ + a₂))`，各计数取整。s 与 a 为无量纲教学量。显示 T = I/I₀，红石信号为 `1 + round(14 · (1 − T))`，0 留给离线或无效读数。原料和产物槽中的封装件都计入该工作站外场。没有校准剂量、厚度或真实仪器噪声含义。

The game clock follows each lot across transfers. A press preserves the batch ID, start time and original fraction. The power dock accrues fractional FE on loaded ticks only. Its full buffer discards the excess. Beta conversion and thermoelectric conversion share a linear game output curve with independent nominal values. Neither FE nor relative count rates are SI units. Transmission compares the two occupied spaces against an age-corrected open path for the same source. An invalid path gives no signal. See [the routes, scale choices and references](RELEASE-24.31.0.md).

### 25.0.0 · 计时、碳账与用电 / Timed light and metering

`LightCycle` 记录世界刻，不以现实时间、昼夜角度或 FPS 计算。燃料余量从 12,000 降到 2,400、600 和 0 时，亮度依次从 14 降为 10、5 和 0。结算长度受实际已过世界刻和剩余燃料的双重限制。单支默认排放的教学预算为 24 克，结算 n 刻时将 24 × n / 12,000 交给原有气候模型。气候关闭时仍耗时但不入账。每支灯芯保存本次实际计入的模拟克数，装新灯芯归零。倍率以各次结算时的服务器配置为准。每 200 刻以内结算一次，另在读取、拆除或加载时结算。离线服务器没有经过的世界刻。旧世界、创造模式与世界生成的普通火把不启动这个时钟。

配电箱每 10 刻检查可达负荷。每盏请求点亮的灯最多提前 10 刻续约 40 刻的服务，分别消耗 40、80、120 FE。灯上的到期时间对相连的全部电源可见，闭环和双馈只需一次付费。未满一份的电量留在箱内。关灯不会倒拨世界时间或退费。供电中断后，已付时段最多延续 50 刻。面板显示已交付的总 FE、上次来源、灯具额定需求与本地储能。接线数量上限为 128 段及 32 盏灯。遇到未加载区块只服务当前可达部分，返回后重新寻路。发电与排放统计沿用原始电源，灯端不重复记账。机箱、线槽和三种灯的实物参考及游戏尺度见[尺寸说明](RELEASE-25.0.0.md)。

A torch has 12,000 world ticks of fuel. Each accounting step spends the lesser of elapsed ticks and remaining fuel. The shared climate model applies its configured multiplier to a teaching budget of 24 grams per wick. The fixture meter measures FE delivered in 40-tick reservations. Each lamp keeps one expiry for all connected feeds, avoiding duplicate charges. The shortest service includes the full pulse. A disconnected lamp may still have up to 50 ticks of purchased service. FE/t, block light, scaled carbon and torch lifetime are game parameters. They do not predict a real installation's energy, light distribution or emissions.

### 25.1.0 · 孤网调度 / Island dispatch

`Dispatch` 以整 FE 记账。每 10 个世界刻，逆变器先确认干线连通和支路优先级，再读取请求。单轮总预算 1,200 FE，输入缓冲上限 2,400 FE，储能架的每个实物抽屉可装 24,000 FE，最多四个。切断输入时封存缓冲。既有的照明配电箱只申请下一轮需要的照明额，避免空闲箱抢占其他支路的供电。

红路、蓝路、黄路依次报价。同级资源不足时轮换起点。对于一笔已接受的用量，先扣可用进线，再扣储能。红路可用所有剩余储能，蓝路只能用超过容量的 0%、25%、50% 或 75% 保留线的部分，黄路只用进线。单轮累计放电上限 480 FE。模拟报价不产生费用。调用受电端后以对方实际接受量入账。检测到同一个相邻双向缓存既是主动取电来源又是受电端时，暂停整条干线的调度，避免同一批电量循环计入吞吐。

当轮未放电且允许回充时，取未用进线、剩余调度预算、抽屉空间和 360 FE 中的最小值 n 作为充电输入。设上次余数为 r，写入电量为 ⌊(9n + r) / 10⌋，新余数为 (9n + r) mod 10，损失为输入减去写入。余数只影响后续舍入。储能架保存余数，抽屉自带整 FE。无外部拆装时，期初缓冲与储能加上进口量，等于期末缓冲与储能加上负载实收和损失。历史表底不在开关切换时复位。

面板用至多八轮关键请求的平均值向上取整为每刻需求 p。按 20 刻每秒，关键续航约为 ⌊储能 / (20p)⌋ 秒。没有样本负荷、没有抽屉或平均需求超过放电上限时显示横线。该读数只估算关键用电，不预测脉冲峰值、普通支路消耗、停服时间或未来来电。参照[设备尺寸与接线说明](RELEASE-25.1.0.md)。

An island dispatches at most 1,200 FE every ten world ticks. Only actual receipts count. Essential loads may use the entire rack, ordinary loads draw above the selected reserve and surplus taps cannot discharge storage. A single interval can spend up to 480 FE from the rack or send up to 360 FE into the charging stage. Conversion saves nine tenths on average by carrying the rounding remainder. The estimate considers recent essential demand alone at 20 ticks per second. These are game units and a scheduling exercise. They do not represent physical battery ratings or engineering protection settings.

### 25.2.0 · 远征与离站结算 / Field power

[巡迹号与长夜值守](RELEASE-25.2.0.md)使用工坊已有的密封电源批次。下列 FE、游戏半衰期、制动和攀爬费用都是玩法参数。每格按一米比较外形。行驶模型在主世界重力环境中运行，未模拟月壤、真空散热或真实月球车的制动性能。

**同一笔发电只计一次。** 设区间开始时的游戏电功率为 P，单位 FE/t，游戏半衰期 H 的单位为秒。每秒按 20 刻，令 λ = ln(2)/(20H)。经过 n 刻的发电量为 G(n) = P · expm1(−λn) / expm1(−λ)。每刻取该刻开始时的输出。无模块时 G(n) = 0。模块换槽仍沿用原始时间和活度份额。记录仪每刻需要 c = 0.02 FE，车辆待机取 c = 0。装着抽屉时容量 C = 24,000 FE，未装抽屉时 C = 0。

**区间内也会充满。** 在第 i 刻的收入首次低于 c 之前，净余额只升不降。找到这个分界并夹在 [0, n] 内得到 m，扣除溢出量 max(0, S + G(m) − mc − C)。S 为起始余额。这样即使离站时半空、期间充满、返回前又耗尽，也不会把溢出量当成储能。若余电不足，二分确定能足额值守的最后一刻，连续时间归零，已完成的记录时长保留。微小余数保存在当前设备，取出的抽屉只带走整 FE。车与记录仪同样按世界刻补算。停服、离站期间的下游用电、遥测点和驾驶里程都不补记。

两面外送合计限 64 FE/t。内置记录仪先结算，外送可用余额再减去用户选择的保留量。仅由一台远征站直接供电时，配电箱会为将到期的灯提前预留下一次费用，实际取到一部分但还未付足时，五刻后再次核对连线和余量。灯仍按完整的 40 刻时段记账。四盏工作灯与一盏工矿灯每轮分别共需 160 和 80 FE。若已断开支路或无余额，未付的下一轮不会点亮。

**移动与测量。** 前进上限 0.30 格/刻，倒车上限 0.13 格/刻。速度表按 |v| × 20 × 3.6 换算 km/h。车轮转角由实际路程除以 π × 0.818 m 换算，前后转向节采用相反的 14° 偏角。起步时若靠墙一端的轮胎转动会切入障碍，先保持直轮，用实际直行费用驶离，再尝试转向。动力请求按车速、转向与乘员人数收取整 FE，一格上坡另需 12 FE。服务器按座位与输入时效判定驾驶权限。每个有效测点消耗 24 FE，探头位于车辆中心上方 1.5 格。剂量率由共用辐射场计算，车载源与周围实验源同时参与。测点间距只比较方块的 X 和 Z 坐标。记录板的三点值以 µSv/h 表示，供游戏内相对比较。

The game samples the existing cell output at the start of each world tick. It sums the declining rates, clips at the interior peak and counts only fully funded recorder ticks. Returning after a long absence therefore agrees with stepping through the same interval, including spill and later depletion. The forecast assumes a 0.02 FE/t local load and zero export. The recorder and vehicle store actual items. Replacing a module preserves its original game clock. The shared field includes the rover source and any nearby emitters. All rates and endurance estimates are for gameplay.
