> **历史手册 / Historical guide**
>
> 下文按各版发布时的状态保留，旧版文件名和数量仅供回顾。当前版本请从[项目首页](../README.md)下载。<br>
> These notes reflect individual releases. See the [project page](../README.md) for the current build.

# NucleoLab / 核理视界

**24.4.1 · 高设备交互修复 / Tall equipment** · Minecraft Java 1.21.1 · [NeoForge 21.1.215](https://neoforged.net/) · Java 21 · [MIT](../LICENSE)

给[这 13 台设备](../docs/RELEASE-24.4.1.md)留出两格高度。瞄准高出一格的部件即可操作主机。旧档上方原有的方块会保留，腾空后上部自动恢复。

Allow two blocks of height for [these 13 machines](../docs/RELEASE-24.4.1.md). Click the upper parts to operate the base. Existing blocks overhead are preserved. Clearing the space restores the upper section.

### 24.4.0 · 不离开主世界的生存路线 / Overworld survival

先去村庄上课，用碳足迹仪查锅炉。把第一台池堆接到换热器和汽轮机，就能给电炉、石墨化炉和 DAC 供电。需要石英时，找石匠交易石英块。找到封闭古匣后先做中子照相，再用 HEPS 衍射台打开它，收好稀有核心供 FLASH 或 DEMO 使用。七种新生成矿脉支持时运，旧矿石和重新放置的矿石按单份回收。

Start with the village course. Use reactor power for smelting, graphite and carbon capture. Trade for quartz blocks, then image a sealed case and take its scan to HEPS for a rare core. All progression routes have standalone alternatives. Create, AE2 and Tinkers’ Construct remain optional.

[配方、矿石与迁移说明 / Survival and migration](../docs/RELEASE-24.4.0.md) · [32 个物理包和量纲 / Model index](../docs/PHYSICS.md#audit-244) · [开发与验证 / Verification](../PROGRESS.md#wp-200)

### 24.3.0 · 怀柔光源与生存生产 / Huairou and the fuel cycle

从铜锭、紫水晶碎片、指南针和红石粉合成寻矿仪。顺 γ 梯度找矿，用测井剖面确定高度。把锆包壳送到 HEPS，把锂包层送到 DEMO，把乏燃料送去冷却固化。输入 `/nucleolab scale heps_ring size` 查看巨构占地。[生存路线与命令](../docs/RELEASE-24.3.0.md) · [模型与资料](../docs/PHYSICS.md#field-243)

Craft a spectrometer with copper, an amethyst shard, a compass and redstone. Follow the gradient and log the ore column before mining. Use cladding at HEPS, supply a fusion grid and monitor a sealed repository. [English walkthrough](../docs/RELEASE-24.3.0.md#english-walkthrough)

### 24.2.0 · 核医学精准诊疗 / Precision nuclear medicine

在矿井里读氡、风机通电后复测。到学校找校医，手持监测仪护送村民，按影像报告完成对症治疗。用 `/nucleolab oncology` 查看教学入口。[生存配方、机房和配置](../docs/RELEASE-24.2.0.md) · [模型与现实边界](../docs/PHYSICS.md#clinical-242)

Measure radon, ventilate the mine and visit the school physician. Escort a villager with the monitor, scan in a working suite and use the patient’s report for treatment. See the [clinical walkthrough](../docs/RELEASE-24.2.0.md#english-walkthrough).

### 24.1.0 · 从束管到聚变大厅 / From beam pipe to fusion hall

用 `/nucleolab scale iter_tokamak size` 查看占地，`/nucleolab scale iter_tokamak` 建造带五层检修廊的 ITER。沿背面楼梯登高，再到 `/nucleolab scale east_tokamak` 看长脉冲主机。完整园区用 `/nucleolab fusion_park full`。旧入口和存档保留。[尺寸、操作和实物参照](../docs/RELEASE-24.1.0.md)

Preview and build the scaled ITER with the commands above. Climb the rear stairs, compare it with EAST and inspect 60 remodeled fittings up close. The original compact demos remain available. [Scale notes and controls](../docs/RELEASE-24.1.0.md)

### 24.0.0 · 为什么给村庄换锅炉？ / A reason to switch

在新探索的村庄找玻璃圆顶，空手与导师交谈。做完四项实验，按蓝图接好汽轮机和配电站，再给炉子和捕集塔送电。烟囱停冒黑烟后，在监测站观察碳浓度回落。已生成的村庄不会被改建。详见[课堂、生存配方与操作](../docs/RELEASE-24.0.0.md)和[教学模型](../docs/PHYSICS.md)。

Look for a glazed dome in newly generated villages. Meet the mentor empty-handed, learn to locate ores and connect a turbine with the carbon analyzer. Switch the boiler to district heat, smelt with FE, refine coal into graphite and capture carbon until outdoor crops recover. [Controls and server options](../docs/RELEASE-24.0.0.md)

### 23.15.0 · 从计量圆厅到储存环 / Vaulted campuses

站在空地面向园区纵深，先用 `/nucleolab scale metrology_institute size` 查看占地，再用 `/nucleolab metrology_institute full` 建造。沿中央拱廊到金色采光顶下，两侧是 X、γ 校准室，后方是八间基准实验室。原入口和已建建筑保留。[23 个园区与单体导览](../docs/RELEASE-23.15.0.md)

Build a new site with `/nucleolab <campus> full`. Existing structures retain their original hardware checks. See the [site directory](../docs/RELEASE-23.15.0.md) for the seven-station classroom, fusion galleries, power plants and experimental halls.

### 23.14.0 · 圆形机架与精密实验室 / Precision laboratories

以 `/nucleolab scale quantum_nuclear_lab size` 检查空地，再用 `/nucleolab quantum_nuclear_lab full` 进入新版实建园区。六间独立实验室、三种可换探头谱仪、分室探测器馆和样品追踪见[分馆地图与操作说明](../docs/RELEASE-23.14.0.md)。

### 23.13.0 · 临床与科研园区 / Clinical and research campuses

四个园区保留原入口。先用 `/nucleolab scale <园区名> size` 检查占地，再用 `/nucleolab <园区名> full` 建造。可在加速器中心制作游戏批次，经热室和井型活度计核验，带到临床中心做显像。详见[四个园区的指令、操作与边界](../docs/RELEASE-23.13.0.md)。

Use `full` with `nuclear_medicine_center`, `accelerator_isotope_center`, `megascience_park` or `nuclear_city` to build the connected halls. The original commands still build the smaller teaching courts. Use `/nucleolab scale spect_suite` for a standalone dual-head camera.

### 23.12.0 · 核电机组与仪控联动 / Reactor sites and instrumentation

用 `/nucleolab scale pwr_plant` 和 `/nucleolab scale scwr_plant` 对照双回路和直流机组。六堆主控园区用 `/nucleolab gif_park full`，主控室与中子计量大厅用 `/nucleolab ic_campus full`。先用 `/nucleolab scale gif_park size` 或 `/nucleolab scale ic_campus size` 查看完整占地。详见[14 台机组、操作和原型资料](../docs/RELEASE-23.12.0.md)。

New scale builds use fourteen reactor drawings, twelve power trains and two heat-only exhibits. The full GIF court controls six remote units. The full I&C campus links an operating PWR, a control room and two neutron benches to the low-scatter hall. Existing sites retain their original layouts.

### 23.11.0 · 聚变科学园 / Fusion Science Park

用 `/nucleolab fusion_park` 参观六座独立装置，或用 `/nucleolab scale fusion_park` 加建两翼。空手右击辅机切换接通状态，在主控查看在线数和缺件位置。详见[十一种装置、尺寸与维修说明](../docs/RELEASE-23.11.0.md)。

The six-station court and eleven fusion demos now use distinct designs. Use an empty hand to isolate a unit. The console reports faults and their coordinates. Existing builds keep the original scanner.

### 23.10.0 · 八间专用计量室 / Reference laboratories

新建 `/nucleolab scale metrology_institute` 后，03 至 10 室可在机头直接操作。前三间空手右击切换测头位置，后五间在机头装卸样品。回到控制台测量。详见[逐室操作与尺寸出处](../docs/RELEASE-23.10.0.md)。

The eight new rooms have separate instrument heads. Use an empty hand to move a probe or retrieve a sample, then start acquisition at the desk. Existing rooms retain their previous layout and controls.

### 23.9.0 · 电离辐射国家计量基准院 / Ionizing radiation metrology

使用 `/nucleolab scale metrology_institute` 新建两座校准大厅和八间专用计量室。X 厅四管双轴，γ 厅纵向行程 6 m，控制台、体模、仪器和导轨联动。旧园区保持原状。参阅[操作方法与逐室尺寸来源](../docs/RELEASE-23.9.0.md)。

Build the new institute on a fresh site with `/nucleolab scale metrology_institute`. Each central laboratory checks its own hardware. The two positioning tables follow server encoder readings. Existing builds and the compact command keep their previous behaviour.

### 23.8.2 · 远景与区块卸载 / Terrain visibility and shutdown

修复远景地形间歇露出天空、批量切换强制加载后关服卡在保存世界的问题。更新方法及光影组合见[联机复验说明](../docs/RELEASE-23.8.2.md)。

Refresh distant terrain visibility after streaming and discard obsolete chunk unload retries during ticket changes. No world conversion is required.

### 23.8.1 · 联机与跨区块检修 / Multiplayer maintenance

多人同时操作燃料处理装置时，待领取的成品会保留成功状态。远端区块不可用时，边界运行灯不会因熄灭而把邻区重新加载。参见[联机操作与光影说明](../docs/RELEASE-23.8.1.md)。

### 23.8.0 · 42 套大型装置的运行与检修 / Operating and servicing all 42 halls

在空地执行 `/nucleolab scale medical_cyclotron`，右键控制台开始实验。本次新增的 32 套比例场地设有现场运行灯。缺件会停机并显示维修坐标，补齐后需复位再执行。旧场地沿用原图纸。[32 套装置、实例与尺寸来源](../docs/RELEASE-23.8.0.md)

### 23.7.0 · 十套大型装置的实体联动 / Ten operating halls

使用 `/nucleolab scale linac_ring` 建造回旋加速器、直线段与储存环。缺件会显示维修位置，修复后应在对应面板复位并重启。蓝色和青色底座的旧建筑继续按原图纸运行。[十套装置、旧场地及使用说明](../docs/RELEASE-23.7.0.md)

Run the experiment from the console. Repair the indicated block at the displayed XYZ, reset the affected console and run again. Existing halls retain their original layouts.

### 23.6.0 · 14 种可运行的比例堆 / Operating reference plants

在空地用 `/nucleolab scale pwr_plant size` 查询净空，再用 `/nucleolab scale pwr_plant` 建造。正面主控台连接当前堆体与左侧动力设备。升级 23.5 原展品时站回原点，保持原朝向，使用 `/nucleolab scale pwr_plant upgrade`。原右侧回路不变。[查看 14 种机组、尺寸与升级方法](../docs/RELEASE-23.6.0.md)

Use `/nucleolab scale <ID> size` before construction. The front panel now controls the actual section and its left-hand equipment. Run `/nucleolab scale <ID> upgrade` at the original 23.5 entrance and facing to convert an intact exhibit. The original right-hand loop stays independent. Thirteen models generate FE. The historical museum unit demonstrates heat rejection only.

### 23.5.0 · 实物尺度与堆型展区 / Reference dimensions

用 `/nucleolab scale pwr_plant size` 查看占地，再用 `/nucleolab scale pwr_plant` 建造压水堆展区。前方对照实物尺寸，右侧操作教学回路。旧建筑保留原位。新建的蓝色底座采用新版图纸。[逐项查阅 14 种堆型、42 座装置和 23 个园区的尺寸依据与双臂延伸方法](../docs/RELEASE-23.5.0.md)

Run `/nucleolab scale <ID> size` before placing an exhibit. Each of the 14 reactor exhibits pairs a reference vessel or core with a separate working teaching loop. Existing cyan foundations retain their layouts. New blue foundations use the revised plans. The two interferometer arms can each extend to 4 km in loaded sections.

### 23.4.0 · 大场地装置与园区 / Human-scale facilities

用 `/nucleolab scale linac_ring size` 查看预留范围，再用 `/nucleolab scale linac_ring` 建造含 18 格直径研究型回旋加速器的场地。42 座装置和 23 个园区均有独立大场地入口。原建筑保留原位。[按装置查看实物尺寸依据与缩尺范围](../docs/RELEASE-23.4.0.md)

Use `/nucleolab scale <ID> size` to check clearance and `/nucleolab scale <ID>` to place a new facility. All 42 halls and 23 campuses have a large layout. Existing builds and commands remain available.

### 23.3.0 · 人体比例 / Instruments at player scale

103 款仪器和控制台各有独立造型。82 台设备在空地上展开，潜行可紧凑放置。14 座示范堆更新了上部结构或通道端面。[放置方法、比例和旧存档](../docs/RELEASE-23.3.0.md)

All 103 instruments and panels have individual designs. Place 82 floor units in open space to expand them or sneak to keep them compact. Fourteen reactor demos have new upper structures or channel faces. [Placement, dimensions and old saves](../docs/RELEASE-23.3.0.md)

### 23.2.1 · 生存通行 / Survival access

加速器和光源增加跨环检修桥，计量大厅和熔盐堆接通楼梯。聚变园区让出操作视线，探测器园区将炉前供电移到地板下。[参观路线与旧场地补建说明](../docs/RELEASE-23.2.1.md)

Cross the accelerator rings by bridge and use the metrology and salt reactor stairs. Fusion signs and detector park power buffers now leave the panels clear. [Routes and retrofits](../docs/RELEASE-23.2.1.md)

### 23.2.0 · 碰撞与选取 / Physical contact and picking

103 种设备按机身、支腿和开孔选取。42 种完整大装置的固定部件可阻挡移动。准星对准可触及的操作台、箱子或其他方块实体时，外壳让出选取优先权。潜行可越过外壳选择实际方块。外壳不单独掉落，也不能代替控制台远程操作。附近实体外壳在关闭演示特效后依然可见。

All 103 menu blocks use the model geometry for contact. Fixed fittings on 42 full structures now occupy space. Aim at the actual console to operate it. Sneak to target blocks behind the fittings. [Details and compatibility](../docs/RELEASE-23.2.0.md).

### 23.1.0 · 大装置与园区 / Instruments and campuses

新增 33 座大型装置的专属外观，42 座完整结构都能显示立体部件。23 个园区分别加入拱廊、厂房桁架、标尺、玻璃天窗或主题铺地。已建成的完整装置可直接显示新外观。旧园区保留原有建筑，新建筑需在空地生成。可通过客户端 `chamberEffects`、`effectDistance` 和 `effectDetail` 调整显示。[查看说明和造型参考](../docs/RELEASE-23.1.0.md)。

All 42 full-size builds have fitted models. Each of the 23 campus builders now creates distinct architecture. Existing campuses keep their terrain. Use an empty site to visit a new build. No extra dependencies.

### 23.0.0 · 腔体与声场 / Instrument rooms

101 种设备和控制器采用 11 类像素机身。金属散热片、扫描架、磁环和仪表台均使用原版模型。云室和乏燃料架沿用专用外形。碰撞仍按原方块计算。建成后在控制台执行装置操作，服务器会复查结构。MRI、核光钟、FRC、重水塔、μ 子环、反氢塔、氙离子推力舱、碎裂弹丸炮和医用回旋加速器通过校验后会显示曲面部件和腔内演示。演示经过慢放，不能用来判断实验成功或设备安全状态。关闭 `chamberEffects` 可回到台面演示。客户端独立设置 `effectDetail`（1–3）、`effectDistance`（8–96 格）、`ambientParticles`、`geigerEnabled`、`geigerVolume` 与 `facilityVolume`。

Use the console after construction to check the structure. Nine full-size instruments now show curved hardware and time-scaled demonstrations. Read the instrument panel for actual results. Eight original sounds are bundled. No extra runtime dependencies. See [release notes](../docs/RELEASE-23.0.0.md).

### 22.3.0 · 分层施工图 / Layer plans

在手札「搭建图」第 13–19 页点装置，按 Y−、Y+、滚轮或 Page Up / Page Down 切层。图上方向是施工时面朝的方向，金框标出控制台所在的列。悬停方格查看相对控制台的偏移量，悬停材料名高亮同类方块。数量依次为本层和整座建筑的用量，金色必需，灰色可选。短按钮保留悬停全文。客户端配置位于 `config/nucleolab-client.toml`。

Open Plans on notebook pages 13–19. Select a card and use Y− / Y+, the scroll wheel or Page Up / Page Down. Face the top of the plan as you build. The gold outline marks the console column. Hover a cell for offsets or a material to highlight matching cells. Counts show this layer and the whole plan. Gold marks required materials and gray marks decoration.

### 22.2.2 · 生存建造与联机 / Survival and multiplayer

- 在空地放好控制台，面向预定的建筑纵深，手持比例巡检仪右键控制台。按提示的世界坐标、相对层高、方块种类和缺口数量补齐，再按同一朝向复查。换朝向会改变施工提示。成型验收支持四向旋转。
- 核素图鉴的 80 种教学样品都能查到工作台配方。新增的染料代表样品标签。未鉴定的样品留在分析仪里，鉴定后可用漏斗取出。重水教学批次可完成第一步，全尺寸塔才能达到 99.75% 目标。
- 操作演练与答题进度按人保存。奖章与执照每人各发一次，请及时取走共享输出槽中的物品。旧机器缺少操作者记录，无法追溯升级前的个人演练分数和领奖历史，已获成就保留。
- 独立运行无需联动模组。测试组合为 Create 6.0.9、AE2 19.2.20、社区匠魂移植版 3.12.2、Iris 1.8.12、Sodium 0.6.13 和 Complementary Reimagined r5.10.1。光影开启时 Flywheel 报告关闭实例化渲染。
- Place the console first. Face the intended build direction and use the scale inspector repeatedly to find the next missing block. Keep the same heading during construction. Hover over short labels or the help strip to read the full text.
- All 80 chart entries have craftable teaching vials. Dyes represent labels. Pipes can retrieve identified samples and finished products. Drill and quiz awards are personal and issued once per player, with a shared physical output slot. Existing advancements are preserved.

### 22.2.1 · 课堂与建筑修复 / Classroom and building fixes

- 生成园区与大型演示时请预留空地，包括脚部高度的地板层。遇到已有箱子会在施工前拒绝。手札补领需要一个空格。
- 考场按玩家保存题号、连胜、已答对的不同题目与解析。答对 3 道不同题目及格，累计答对至少 5 道不同题目且连对 5 题后，在终端奖品槽领取一次勋章。90 和 100 题成就按本人答对的不同题目计算。旧终端不含答题人身份，旧分数不能转给某位玩家，已获成就保留。
- 大型装置按控制台朝向和蓝图结构方块位置核验，普通装饰可替换。使用比例巡检仪验收不同类型，累计解锁 21 至 42 座建筑成就。同一座反复验收只计一次。
- 徽章显示游戏护甲后的模拟读数。今日剂量从升级后首次采样开始，按主世界日期切换。时间是按当前速率推算到游戏目标的时长，不代表现实安全建议。
- Reserve clear space at foot level for campuses and demos. A replacement handbook requires a free inventory slot. The quiz tracks each player across terminals, with 3 different correct answers to pass and a medal at 5 consecutive correct answers. The 90/100 achievements require distinct correct answers. Existing awards remain intact. Unattributed legacy machine scores do not transfer.
- Inspect complete, rotated structural layouts to count distinct designs toward the 21–42 architecture awards. The badge projects time to a simulated target using armor-adjusted rates and the current overworld day's accumulated dose, starting at upgrade. It is a game mechanic only.


[中文](#中文) · [English](#english) · [22.0.0–22.2.2 核文明与极境前沿馆](#civilization-2200--核文明与极境前沿馆重水双温分离塔无中子-frc-与零活度海水淡化供暖) · [21.0.0 量子精密与生物核医学翼楼](#quantum-bio-2100--量子精密与生物核医学翼楼30-t-超导-mri放射生物学与-229th-核光钟) · [20.0.0 终极核科学圣殿](#grand-sanctuary-2000--终极核科学圣殿legend-无中微子双-β深空核电推进与-iter-碎裂弹丸) · [构建 / Build](#build)

[![七站教学园区俯视图 / Seven teaching stations and the observation deck](../docs/images/classroom.png)](../docs/images/classroom.png)

**开课**　输入 `/nucleolab civilization_pavilion` 漫游 **《核理视界 22.2.2》核文明与极境前沿馆**（左翼 **`7×7×5` 塔身的重水 (D₂O) 格德勒-硫化物双温分离塔**、中区 **1:1 `11×9×11` 无中子 `D–³He` / `p–¹¹B` 高 β 场反位形 (FRC) 直接发电装置 + 33 态纪念奖杯与 WHO 饮用水氚检仪桶**、右翼 **1:1 `11×9×11` 核能 12 效海水淡化与“暖核一号”零碳城市集中供热联产厂**），所有普通玩家（零 OP 权限）均可直接使用 `/nucleolab status` 查看实时学习总榜或 `/nucleolab handbook` 补领《实验手札》，打开 **《实验手札》→ 蓝图 (`Plans`)** 可翻阅工整满格 **19 页（42/42 座 1:1 巨型实景总典）**！现含 **24 阶段 128 项引导实验**、**整整 80 种核心核素**、**22/22 辐射探测器**、**整整 160 项原版可见成就**、**整整 130 题无剧透双语考场**、**42 座 1:1 巨型多方块装置**、**33 态旋转 3D 全息纪念奖杯**、**103 套零重叠交互界面**、**529 张 16×16 贴图**、**5,075 条 100% 对齐双语词条** 与 **176 条可选软兼容配方**（Create ×65 / AE2 ×65 / 匠魂 ×46），零强制第三方依赖。

## Nuclear Civilization Pavilion (22.0.0–22.2.2) / 核文明与极境前沿馆：重水双温分离塔、无中子 FRC 与零活度海水淡化供暖

`22.0.0`–`22.2.2`（24 阶段 128 实验 × 整整 80 核心核素 × 整整 160 项原版可见成就 × 130 题无剧透双语考场 × 整整 42 座 1:1 巨型实景 [蓝图第 19 页精确 6/6 满格] × 33 态奖杯 × 176 条软兼容配方 + 课堂友好化与法医加固，实验 125–128，`/nucleolab civilization_pavilion`）：
- **重水 (`D₂O`) 格德勒-硫化物双温同位素分离塔 (`heavy_water_tower_console`, `/nucleolab demo heavy_water_tower`)**：`7×7×5` 塔身，定量复现天然水 `0.015%` 氘借量子零点能差在 `32 °C` 冷塔（$\alpha_C = 2.33$）富集、`130 °C` 热塔（$\alpha_H = 1.80$）汽提回流，并经真空精馏达 `99.75%` CANDU 堆级重水（慢化比 `~5,670`），内置 `H₂S` 剧毒气体密闭安全联锁（解锁 **`h2`** 氘）。
- **无中子 `D–³He` / `p–¹¹B` 高 β 场反位形 (FRC) 与直接静电发电装置 (`aneutronic_frc_console`, `/nucleolab demo aneutronic_frc`)**：1:1 `11×9×11` 磁压缩室，直面对比 `D–T`（`80%` `14.1 MeV` 中子、`35%` 蒸汽循环）vs `D–³He`（`< 5%` 副反应中子、直接静电/磁感应发电 `~68%` 效率）vs `p–¹¹B`（`< 0.1%` 中子但撞上 $Z_{\text{eff}}^2$ 韧致辐射壁垒，须开启 $T_i \gg T_e$ 热离子解耦方能突破，解锁 **`he3`** 氦-3）。
- **核能 12 效海水淡化与“暖核一号”零碳城市集中供热联产厂 (`nuclear_cogeneration_console`, `/nucleolab demo nuclear_desalination`)**：1:1 `11×9×11` 联产厂房，通过三回路中间物理隔离与正压差保护（$P_{\text{clean}} > P_{\text{steam}}$）加在线液闪氚监测，把综合热利用率由 `33%` 提升至 `> 82%`（日产 `95,000–120,000 m³` 纯净淡水 + `450 MWth` 城市零碳供暖），且产品水放射性严格恒为 **`0.00 Bq/L`**！
- **生存仪具与 `22.1.0`–`22.2.2` 课堂级收官打磨**：新增 **饮用水与冷却剂氚活度巡检仪 (`tritium_water_tester`)**；升级 **《院士勋章》(`academician_medallion`)**（右键实时总榜与下一实验导航、潜行+右键 60 秒巡馆专注）与 **《个人 OSL 剂量徽章》(`lab_badge`)**（右键实时三维 `α/β/γ/n` 剂量与 ALARA 停留时长、潜行+右键 ALARA 三原则与铅硼外骨骼屏蔽率）；开放零 OP 学生指令 `/nucleolab status` 与 `/nucleolab handbook`；修复 **核物理考场未作答即剧透答案解析 Bug** 并扩至 **130 题全双语**；补齐 `paraffin_block` 工具标签（`242/242` 满覆盖）、5 个历史方块实体负值 NBT 防护、新增永久化 `AssetAndSchemaIntegrityTest` 与 `SaveCompatibilityGameTests` 并更新 [`docs/PHYSICS.md`](../docs/PHYSICS.md)。

## Quantum & Bio-Nuclear Frontiers (21.0.0) / 量子精密与生物核医学翼楼：3.0 T 超导 MRI、放射生物学与 ²²⁹Th 核光钟

`21.0.0`（23 阶段 124 实验 × 78 核心核素 × 整整 150 项原版可见成就 × 120 题全谱系考场 × 39 座 1:1 巨型实景 × 30 态奖杯 × 172 条软兼容配方 + 深度底层加固，实验 121–124，`/nucleolab quantum_bio_wing`）：
- **临床 3.0 T 超导核磁共振 MRI/NMR 成像室 (`mri_nmr_console`, `/nucleolab demo mri_3t_suite`)**：1:1 `11×9×11` 磁体室，定量演示 ¹H 质子拉莫尔频率 $f_0 = 42.58\,\text{MHz/T} \times B_0$（`3.0 T → 127.73 MHz`）、`T₁`/`T₂` 脑白质与脑脊液自旋回波对比，**全程电离辐射恒为 `0.00 µSv`**，并还原 4.2 K 液氦失超、铜网法拉第笼与 **5-高斯铁磁抛射安检**（解锁 **`h1`**）。
- **重离子放射生物学与 DNA `LET`/`RBE`/`OER` 微束室 (`radiobiology_lab_console`, `/nucleolab demo radiobiology_lab`)**：1:1 `11×9×11` 细胞微束舱，基于真实线性二次存活律 $S(D)=e^{-\alpha D-\beta D^2}$ 对比低 `LET` X 射线（乏氧 `OER ≈ 2.9` 抵抗）vs 高 `LET` `¹²C` 碳离子（`85 keV/µm`, `RBE ≈ 3.1`, `OER ≈ 1.35` 集群双链断裂）与 `5×2 Gy` 分次 24 小时正常组织修复（解锁 **`c12`**）。
- **钍-229（`8.3557 eV`, `148.38 nm`）真空紫外固体核光钟 (`nuclear_clock_console`, `/nucleolab demo th229_nuclear_clock`)**：1:1 `11×9×11` 光学谐振腔，还原 2024–2026 PTB/TU Wien/JILA 里程碑突破——超高真空（空气 1 mm 即吸收 148 nm）+ 宽禁带 `CaF₂` 晶格 + `148.38 nm` 光梳 + `150 K` 低温锁频，实现 $10^{-19.6}$ 稳定度与亚毫米级引力红移分辨（解锁 **`th229`**）。
- **5-高斯超导杂散磁场巡检仪 (`gauss_magnetometer_wand`)**：生存右键按 $1/r^3$ 偶极衰减实测周边 MRI、托卡马克与对撞机超导磁体杂散场并预警 5-高斯禁区；同步将 **双语核物理考场扩充至 120 题**（补全第 20–23 期全部前沿物理）与 **30 态 3D 纪念奖杯**。
- **底层可靠性深度加固**：修复 `FusionFacilityScanner`、`PlantReactorControllerBlockEntity`、`PlantContent` 中 19 处跨区块同步加载隐患；新增 `UniversalPhysicsFuzzTest` 对全部 **69 个纯 Java 物理模拟器** 执行极限边界模糊测试，并根治 `UpstreamProcessSimulator.evaluateCvCurve` 除零 `Infinity` 与 `NeutronCrossSectionSimulator.sigmaBarns` 负值开方 `NaN` 缺陷。

## Grand Sanctuary (20.0.0) / 终极核科学圣殿：LEGEND 无中微子双 β、深空核电推进与 ITER 碎裂弹丸

`20.0.0`（22 阶段整整 120 项实验 × 75 核心核素 × 140 项原版可见成就 × 36 座 1:1 巨型实景 × 27 态奖杯 × 164 条软兼容配方，实验 117–120，`/nucleolab grand_20_sanctuary`）：
- **LEGEND-1000 / CDEX-1T `⁷⁶Ge` 无中微子双 β 衰变杜瓦 (`double_beta_console`, `/nucleolab demo legend_ge76`)**：1:1 `11×9×11` 液氩反符合杜瓦，直面对比标准模型 `2νββ` 连续谱与 `Q_ββ = 2,039 keV` 尖锐马约拉纳 `0νββ` 单能峰，集齐 `88% ⁷⁶Ge` + `2400 m` 锦屏深地 + 液氩反符合 + 单点 `PSD` 甄别将灵敏度推越 $T_{1/2} > 10^{28}$ 年（解锁 **`ge76`** 与双幻 **`ca48`**）。
- **1 MWe 深空核电推进 `¹³¹Xe` 霍尔/栅格离子舱 (`nep_thruster_console`, `/nucleolab demo nep_thruster_bay`)**：1:1 `13×9×13` 推力器试验舱，量化齐奥尔科夫斯基方程下 `450 s` 化学火箭 vs `3,200 s` 霍尔 / `5,600 s` 栅格离子推进（木星载荷比 >50%），并凭 `1 MWe` 闭式布雷顿 `3.2 MWth` 废热演示斯特藩-玻尔兹曼 $T^4$ 散热翼权衡（`450 K` 逾 `1,000 m²` vs `900 K` 紧凑 `~67 m²` vs `1,350 K` 管壁熔损，解锁 **`xe131`**）。
- **ITER `20 K` 碎裂弹丸破裂缓解与逃逸电子抑制炮 (`disruption_spi_console`, `/nucleolab demo spi_mitigator`)**：1:1 `11×9×11` 低温弹丸炮室，对比无缓解（`>9 MA` 相对论逃逸电子击穿第一壁）、慢速 `MGI` 气体（阻于边界）与 `300 m/s` `20 K` `D₂+Ne` 碎裂弹丸穿透核心、辐射耗散 `94%` 能量并越过罗森布鲁斯临界密度（`n_e/n_crit > 1.2`）彻底扼杀逃逸雪崩。
- **核设施全景诊断巡检平板 (`radiation_survey_tablet`)**：生存右键执行 `±16 m` 区块安全扫描，实时汇总周边 1:1 巨型主控台数量、运行仪器台数与实测环境剂量率 `µSv/h`。

## Engineering Frontier (19.0.0) / 核工程前沿科技大厅：负氢医用回旋、熔盐化学除氙与钨偏滤器脱靶

`19.0.0`（21 阶段 116 实验 × 72 核心核素 × 130 项原版可见成就 × 33 座 1:1 巨型实景 × 24 态奖杯 × 156 条软兼容配方，实验 113–116，`/nucleolab engineering_frontier_hall`）：
- **18 MeV 负氢 (`H⁻`) 医用同位素回旋加速器掩体 (`medical_cyclotron_vault_console`, `/nucleolab demo medical_cyclotron`)**：1:1 `11×9×11` 含硼混凝土自屏蔽掩体，复现超薄碳剥离膜 `99.5%` 低活化引出、`¹⁸O(p,n)¹⁸F` / `⁶⁸Zn(p,n)⁶⁸Ga` / `²²⁶Ra(p,2n)²²⁵Ac` 饱和增长曲线 $(1-e^{-\lambda t})$、靶窗氦水冷却限值与墙外 `< 2 µSv/h` ALARA 防护。
- **钍基 FLiBe 熔盐化学与在线吹氦除氙回路 (`msr_chemistry_console`, `/nucleolab demo msr_chemistry_loop`)**：1:1 `11×9×11` 哈氏合金-N 回路，量化 `99.99% ⁷Li` 富集防产氚、金属铍棒稳控 `UF₄/UF₃ ≈ 45` 抑制碲晶间开裂、连续氦微泡吹脱 `Xe-135` 彻底消灭压水堆 9 小时碘坑（精确 `I-135 → Xe-135` 贝特曼曲线对照）与 27 天 `²³³Pa` 堆外衰变增殖 `²³³U`。
- **托卡马克钨-184 偏滤器辐射脱靶与 ELM 抑制试验台 (`divertor_plasma_console`, `/nucleolab demo divertor_testbed`)**：1:1 `11×9×11` 偏滤器室，演示 `N₂`/`Ne` 辐射杂质注入将堪比火箭喷口的 `20 MW/m²` 刮削层排热降至 `< 4 MW/m²`，并开启 RMP 线圈全面抑制 I 型 ELM 瞬态脉冲守护 `3,422 °C` 钨-184 单块装甲。
- **数字式 ALARA 个人剂量腕表 (`rad_dosimeter_watch`)**（右键读取实测三维环境剂量率 `µSv/h`、累计 `mSv` 及 ICRP `1 mSv`/`20 mSv` 年安全裕度）+ 新增 2 种核心核素 **`li7`** 与 **`w184`**（`70 → 72`）+ 蓝图总典扩至 **18 页（33/33 座 1:1 巨型实景）**。

## Hardened Atlas (18.1.0) / 30 座 1:1 巨型蓝图总典与深度加固

`18.1.0`（全面生存可获取性验证 × 30/30 蓝图总典 × 100-BE 压力测试 × 真实 Bug 根治）：
- **《实验手札》蓝图页升级至 17 页**：新增第 13–17 页 **30/30 座 1:1 巨型建筑总典**，含真实 `W×H×D m` 尺度、关键子系统与一键 `/nucleolab demo <id>` 演示指令。
- **核心代码加固与 Bug 修复**：
  - `CvdReactorBlockEntity` 补齐相邻方块 FE 拉取循环缺失的 `level.isLoaded(adj)` 区块加载防护，防止跨越未加载区块时触发同步区块加载。
  - `CosmicRibBlockEntity.press(...)` 补全 `Math.floorMod` 负序号防护。
  - `DatingAstrophysicsScreen` 与 `NuclearForensicsScreen` 全部 10 个枚举标签彻底双语化（`en_us` / `zh_cn` 达 **4,382/4,382** 严格零缺口）。
- **全量自动化验证**：新增 `ComprehensiveIntegrityTest` 验证全部 **360 种注册物品/方块 100% 生存可获取**（338 直接配方 + 3 矿石生成 + 19 机器产线，零死物）、100/100 考题评分有效、30/30 蓝图词条齐全；`AllBlockEntitiesStressGameTests` 模糊测试全部 **100 种实体方块** 与 **7 种野外生存仪具**。

## Cosmos, Antimatter & Multimessenger Dome (18.0.0) / 宇宙反物质与多信使穹顶

`18.0.0`（20 阶段 112 实验 × 70 核心核素 × 120 项原版可见成就 × 30 座 1:1 巨型实景 × 21 态奖杯 × 148 条软兼容配方，实验 109–112，`/nucleolab cosmos_antimatter_dome`）：
- **CERN AD/ELENA 与 ALPHA-g 反氢引力坠落塔 (`alpha_g_tower`, `/nucleolab demo alpha_g_tower`)**：1:1 `11×9×11` 磁阱与垂直反氢自由落体塔，实时量化 `1.00 g` 向下坠落（排除反重力 `-1 g`）与 CPT `1S–2S` 光谱检验。
- **LIGO 激光干涉仪与 GW170817 千新星 / SN 1987A 多信使天文台 (`ligo_kilonova`, `/nucleolab demo ligo_kilonova`)**：1:1 `13×7×13` L 形 4 km 迈克尔逊干涉臂，复现双中子星并合 `r`-过程合成金/铂重元素与 `SN 1987A` 中微子提前 3 小时到达。
- **Borexino 太阳核心 `pp` 链与 CNO 循环中微子穹顶 (`solar_core_lab`, `/nucleolab demo solar_core_lab`)**：1:1 `11×9×11` 高纯液闪球实时绘制 `pp` / `⁷Be` / `⁸B` / `CNO` 太阳中微子能谱，验证 `99% pp + 1% CNO` 太阳产能机制。
- **便携磁阱反物质容器 (`antimatter_containment_flask`)** + 新增 2 种核心核素 **`be7`** 与 **`co56`**（`68 → 70`）。

## Precision Quantum Frontier (17.0.0) / 精密量子核物理前沿

`17.0.0`（19 阶段 108 实验 × 68 核心核素 × 110 项原版可见成就 × 整整 100/100 双语核物理考场 × 27 座 1:1 巨型实景 × 18 态奖杯，实验 105–108，`/nucleolab precision_frontier_wing`）：
- **冷中子 `⁵⁸Ni` 超镜小角散射衍射仪 (`neutron_sans`, `/nucleolab demo neutron_sans`)**：1:1 `11×7×11` 冷中子导管与二维 `Q`-空间探测器，区分氢/氘负正散射长度衬度匹配。
- **超冷中子 Halbach 磁瓶与中子寿命之谜 (`ucn_bottle`, `/nucleolab demo ucn_bottle`)**：1:1 `9×9×9` 永磁碗阱直面对比磁瓶法 `877.75 s` 与束流法 `887.7 s` 的 `~10 s` 前沿物理悬案！
- **费米实验室 μ 子 `g−2` 魔动量储存环 (`muon_g2_ring`, `/nucleolab demo muon_g2_ring`)**：1:1 `11×9×11` `1.45 T` 超均匀磁环以 `3.094 GeV/c`（$\gamma = 29.3$）魔动量抵消电场进动误差，实时记录 `4.365 µs` 摇摆振荡曲线。
- **生存中子自旋罗盘 (`neutron_spin_compass`)** + 新增 2 种核心核素 **`ni58`** 与 **`b10`**（`66 → 68`）。

## Nuclear History & Deep-Time Museum (16.0.0) / 核科学史与深时博物馆

`16.0.0`（18 阶段 104 实验 × 66 核心核素 × 整整 100/100 成就里程碑 × 24 座 1:1 巨型实景 × 90 题考场 × 15 态奖杯，实验 101–104，`/nucleolab nuclear_history_museum`）：
- **加蓬奥克洛 `17 亿年前` 天然裂变反应堆 (`oklo_reactor`, `/nucleolab demo oklo_reactor`)**：1:1 `11×9×11` 砂岩铀矿层定量复现 `1.7 Ga` 时期 `2.89%` 天然 `U-235` 丰度由地下水间歇慢化自持临界（30 min 沸腾停堆 / 2.5 h 冷却重启）与今日 `0.72%` 绝无可能临界。
- **1942 年芝加哥一号堆 CP-1 (`cp1_pile`, `/nucleolab demo cp1_pile`)**：1:1 `13×9×13` 核纯 AGOT 石墨与天然铀球格阵，严格复现缓发中子窗口（`k_eff ≈ 1.0008 < 1 + β_eff`）与著名“安全斧”悬绳停堆（SCRAM）。
- **5 MV 串列加速器质谱仪 AMS (`ams_facility`, `/nucleolab demo ams_facility`)**：1:1 `11×7×9` 负离子溅射（自然剔除 `¹⁴N⁻` 同量异位素）+ 剥离至 `+3` 价态摧毁 `¹³CH` 分子干扰，实现 `$10^{-15}$` 级超高灵敏度测年。
- **生存地质测年锤 (`oklo_geochron_hammer`)** + 新增 2 种核心核素 **`al26`** 与 **`pu244`**（`64 → 66`）。
- 同步包含 **`15.1.0` 深度质检修复**：修复 `NuclideChart` 截断 `Cf-252 (N=154)` 的坐标范围、重写 `LabNotebookScreen` 分页阶段导航、修复 `CvdReactorBlockEntity` 电池 `maxExtract=0` 与重载钳位 Bug，并将 43 个历史界面 174 处动态文案全量双语化（+258 词条）。

## Centennial Capstone (15.0.0) / 百项实验终极纪念馆：宇宙线 μ 子金字塔透视与 24 K 聚变产氚精馏塔

`15.0.0`（整整 100 项引导实验 × 64 核心核素 × 85 项原版可见成就 × 80 题考场 × 21 座 1:1 巨型实景 × 124 条软兼容配方，实验 97–100）：
- **宇宙线 μ 子透视望远镜 (`muography_scanner_console`, `/nucleolab demo muography_telescope`)**：1:1 `9×9×9` 三层塑料闪烁体定位平面（三符合滤除本底），实时重建 10×10 透视断层图，复现 ScanPyramids 发现胡夫金字塔 30 米大秘室（`+34%` μ 子盈余）、樱岛火山岩浆通道与高密度 `UO₂` 堆芯熔融物阴影（`-38%`）！
- **聚变产氚与 `24 K` 极低温精馏工厂 (`tritium_fuel_plant_console`, `/nucleolab demo tritium_plant`)**：1:1 `9×13×9` 精馏塔闭合完整 D-T 聚变燃料循环——对比天然 `7.5%` ⁶Li（`TBR < 1.0` 不足）vs 80% 富集 ⁶Li（`TBR > 1.15`），配合钯银（Pd-Ag）渗透膜除 ⁴He 聚变灰、`24 K` 六种氢同位素分子精馏与 ZrCo 固态储氚床！
- **便携式宇宙线 μ 子穿透深度探测器 (`muon_pocket_scanner`)**：任意位置右键即统计头顶实心岩层并换算真实米水当量（m.w.e.）与衰减后垂直 μ 子通量，配 **12 态 3D 纪念奖杯底座**（新增胡夫金字塔秘室与百年黄金原子冠冕全息！）。
- **新增 2 种核心核素（`62 → 64`）**：聚变产氚母核 **`li6`** 与双幻数 α 粒子/聚变灰 **`he4`**。

## Applied Nuclear Industry, Radon & MMRTG / 应用核工业、家居降氡与深空 MMRTG 热真空试验舱

`14.0.0`（1:1 工业钴源迷宫灭菌站 × 家居氡-222 降氡实验室 × 1:1 深空 MMRTG/斯特林热真空舱 × 便携 ¹⁹²Ir 探伤机 × 75 项可见成就 × 70 题考场 × 116 条软兼容配方，实验 93–96）：
- **工业 ⁶⁰Co 全景 γ 医疗消毒与食品辐照站 (`industrial_irradiator_console`, `/nucleolab demo gamma_bunker`)**：1:1 `11×9×11` 迷宫防散射混凝土掩体与 6 米深水池源架联锁，精准映射 `3.5 kGy` 食品保鲜、`25 kGy` 一次性医疗器械灭菌（SAL $10^{-6}$）与 `55 kGy` 核级电缆交联，定量证明 `1.17/1.33 MeV` γ 远低于 `~8 MeV` 光核活化阈能，**感生放射性恒为 `0.00 Bq`**！
- **家居室内氡-222 监测与降氡 ALARA 实验室 (`radon_mitigation_bench`)**：模拟含铀花岗岩地下室高达 `680 Bq/m³`（超 WHO `100` / US EPA `148 Bq/m³`）的天然氡气与短寿命 α 子体（`Po-218`/`Po-214`/`Po-210`）肺部剂量，通过封堵地基裂缝 + 底板负压抽氡风机 + HRV 新风将浓度砍降超 90%。
- **深空同位素电源 77 K 热真空试验舱 (`space_rtg_bay_console`, `/nucleolab demo mmrtg_chamber`)**：50 年深空电功率衰变曲线对比旅行者号 `²³⁸Pu`（87.7 年纯 α）、欧空局 `²⁴¹Am`（432 年）、北极灯塔 `⁹⁰Sr`（420 kg 韧致辐射重屏蔽拒收）与 `²¹⁰Po`（138 天短期高功），并对比 `6.3%` 塞贝克温差电偶 vs `26%` 自由活塞斯特林（省 4 倍 `²³⁸Pu`）！
- **便携式 ¹⁹²Ir 工业 γ 射线无损探伤机 (`gamma_radiography_camera`)**：生存右键任意实心方块即可沿法线透视 6 米内部，无需破坏方块即可发现隐藏空腔、暗管与地下矿脉，解锁 **`ir192`** 与《¹⁹²Ir 工业无损探伤师》成就！
- **新增 2 种核心核素（`60 → 62`）**：纯 α 氡子体 **`po210`** 与工业 γ 探伤主力源 **`ir192`**。

## Quantum & Precision Nuclear Physics / 量子与精密核物理研究所：结合能铁壁、7 T 彭宁阱与 1957 吴健雄宇称实验

`13.0.0`（结合能铁壁 × 1:1 7 T 超导彭宁阱 × 1:1 1957 吴健雄 10 mK 宇称不守恒低温装置 × ALARA 急救包 × 65 项可见成就 × 60 题考场 × 108 条软兼容配方，实验 89–92）：
- **贝特-魏茨泽克结合能与超新星铁壁模拟台 (`binding_energy_bench`)**：实时绘制 32 点 $B/A$ 比结合能曲线（体现 `⁴He` 双幻数陡升与 `⁵⁶Fe` 峰顶），定量演示轻核聚变（`+17.59 MeV`）与重核裂变（`+202.5 MeV`）放能爬坡，而 `⁵⁶Fe + ⁵⁶Fe` 吸热（`-68.4 MeV`）直接触发超新星核心坍缩！
- **7 特斯拉超导彭宁离子阱 (`penning_trap_spectrometer`, `/nucleolab demo penning_trap`)**：1:1 `7×7×7` 镀金双曲面四极电极环 + 超导螺线管，开启超高真空与 `7.0 T` 锁频称重 `¹¹Li` 双中子晕核、`¹³²Sn` 双幻闭壳核与 CERN BASE 反质子 `p̄` CPT 对称性。
- **1957 吴健雄 10 mK 宇称不守恒低温装置 (`wu_parity_cryostat`, `/nucleolab demo wu_cryostat`)**：1:1 `7×7×7` CMN 顺磁盐绝热去磁杜瓦，对比 `4.2 K` 热扰动失极化 vs `10 mK` 高极化态，翻转磁场 `B ↑ ↔ B ↓` 实时观测 $\beta^-$ 上下计数瞬间倒转而 `1.17/1.33 MeV` 电磁 $\gamma$ 保持 `1.00` 对称。
- **生存 ALARA 核应急洗消与 KI 急救包 (`nuclear_emergency_kit`)**：生存右键洗消并服用稳定碘化钾，即刻减半累积辐射剂量、赋予吸收与再生，并解锁《ALARA 核应急洗消先锋》成就！
- **新增 2 种核心核素（`58 → 60`）**：博罗米安双中子晕核 **`li11`** 与核结合能峰顶 **`fe56`**。

## Nobel Hall of Nuclear & Particle Physics / 诺贝尔核物理殿堂：液氢气泡室、超级神冈/SNO 与庞德-雷布卡引力塔

`12.0.0`（三大诺贝尔奖经典实验 1:1 巨型复刻 × 生存比例巡检仪 × 55 项可见成就 × 50 题考场 × 100 条软兼容配方，实验 85–88）：
- **过热液氢气泡室 (`bubble_chamber_console`, `/nucleolab demo bubble_chamber`)**：`27 K` 液氢活塞骤降压过热 + `2.5 T` 超导磁场，实时绘制电离内旋螺线（$R = p/(0.3B)$），复刻正负电子对、中性 $\Lambda^0$ V 型衰变与 1973 CERN 加尔加梅勒弱中性流。
- **超级神冈与 SNO 重水中微子天文台 (`solar_neutrino_observatory`, `/nucleolab demo super_k_tank`)**：内置 `12×12` 切伦科夫 PMT 光环图谱，区分锐利 $\mu$ 环与模糊 $e$ 环，验证穿地 `180°` 大气 $\nu_\mu$ 振荡与 SNO 重水 CC（`34%`）vs NC（`100%`）破解太阳中微子失踪之谜。
- **穆斯堡尔共振与 19 米庞德-雷布卡引力塔 (`mossbauer_gravity_tower`, `/nucleolab demo pound_rebka_tower`)**：对比自由气体核反冲（`1.96 meV` 摧毁共振）与固体晶格无反冲（$f_{\text{LM}}\approx 0.8$），在 19 米竖井内以 `0.62 µm/s` 压电微动测出广义相对论引力红移 $\Delta f/f = gH/c^2$，并可切换 α-Fe 超精细塞曼六线谱！
- **生存 1:1 建筑比例巡检仪 (`blueprint_scale_inspector`)**：右键点击全模组任意 15 座巨型设施主控台，实时汇报结构方块数、已匹配子系统数与 1:1 精度加成，验收满分解锁《1:1 实景建筑总验收师》成就！
- **新增 3 种核心核素（`55 → 58`）**：穆斯堡尔源 **`co57`**、4n+1 终点 **`bi209`** 与深海/暗物质时钟 **`ar39`**。

## Clinical PET/CT, Cross-Sections & SRO Drills / 临床 PET/CT、中子截面多普勒反馈与主控室应急演练

`11.0.0`（临床核医学断层成像 × 中子微观截面与多普勒负反馈 × 主控室应急规程演练 × 45 项可见成就 × 45 题物理考场，实验 81–84）：
- **临床 TOF PET/CT 与 SPECT 断层成像台 (`pet_ct_scanner_console`, `/nucleolab demo pet_ct_suite`)**：支持真实 `F-18 FDG` / `Tc-99m` / `²²⁵Ac TAT` 临床核药，内置 8×8 实时轴向肿瘤重建热图，直面对比 PET `511 keV` 电子符合（灵敏度超 SPECT 铅准直器 `>150×`）、`220 ps` LYSO 飞行时间（$\Delta x = c\Delta t/2 \approx 3.3\text{ cm}$）vs 慢速 BGO，以及 CT 衰减校正 $\mu$ 图缺失伪影与 `25 ns` 偶然符合泛滥。
- **中子截面共振与多普勒展宽实验台 (`neutron_cross_section_bench`)**：实时绘制横跨十个数量级（$10^{-3}\text{ eV}$–$10^7\text{ eV}$）的 32 道对数截面谱，同屏叠加 **300 K 冷态** 与 **1200 K 高温** 曲线，验证 `U-238` `6.674 eV` 共振多普勒展宽带来的零延迟负温度反馈（$\alpha_D < 0$），并对比 `Xe-135`（`2.65×10⁶ b`）、`Gd-155/157`、`B-10` 与 `C-12`（`0.0035 b`）。
- **主控室应急规程 (EOP) 演练模拟器 (`emergency_drill_console`)**：6 项真实核安全应急场景（大破口失水 LOCA、全厂断电 SBO、氙-135 碘坑、蒸汽发生器传热管破裂 SGTR、同步储存环 $Q=4.50$ 共振、HPGe 杜瓦失冷），通过 4 项颁发 `operator_license_badge` 与真实 XP，通关全部 6 项解锁《零失误核安全总指挥官》挑战成就！
- **新增 3 种核心核素（`52 → 55`）**：靶向 4 重 $\alpha$ 抗癌核素 **`ac225`**、可燃毒物 **`gd155`** 与宇宙成因百万年冰芯时钟 **`be10`**；原版 `L` 键成就殿堂扩至 **45 项**，物理考场扩至 **45 题**。

## Frontier Space, ADS & 1:1 Monuments / 1:1 写实巨型装置、航天核动力、ADS 嬗变与成就殿堂

`10.0.0`（1:1 写实比例大科学建筑 × 航天核热推进/月球堆 × ADS 次临界嬗变 × 30 项可见成就 × 30 题物理考场，实验 77–80）：
- **真实 1:1 史蒂夫比例巨型多方块体系**（24 种全新结构方块 + `MonumentalScanner` 自动校验 + 巨幅 3D 渲染）：
  - `/nucleolab demo onion_collider`：`15×15×13` 六层同心洋葱对撞机大厅（硅顶点 → GEM → 闪烁晶体 ECAL → 强子 HCAL → 4 T 螺线管 → 外层 μ 室）
  - `/nucleolab demo containment_dome`：`15×17×15` 华龙一号/AP1000 级双层钢筋混凝土安全壳、钢衬里、PAR 消氢阵列、堆芯捕集器与高位 PRHR 重力水箱
  - `/nucleolab demo proton_gantry`：`11×11×11` 重达百吨的 360° 质子治疗旋转机架钢滚筒 + 超导偏转磁铁 + 治疗床
  - `/nucleolab demo juno_sphere`：`15×15×15` 江门 JUNO 透明有机玻璃中心球 + 光电倍增管 PMT 阵列 + 外部水切伦科夫否决墙
  - `/nucleolab demo ntr_rocket` & `ads_transmuter`：9 m 级核热火箭静态试车架与 1 GeV 质子超导直线加速器 + 铅铋靶 ADS 次临界嬗变坑
- **航天核动力与 ADS 次临界核废料嬗变** (`nuclear_rocket_test_stand`, `kilopower_space_reactor`, `ads_transmutation_console`)：NERVA 液氢碳化物核热推进、月球 Kilopower 斯特藩-玻尔兹曼真空辐射散热，以及 CiADS/MYRRHA 束流断电瞬间 `0 MW` 绝对次临界嬗变 `Cm-244`（新增 `cm244` 与 `kr85` → **52 核心核素**）。
- **可玩性与成就系统全面升级**：新增独立原版进度页 **《核理成就殿堂》**（30 项 `TASK`/`GOAL`/`CHALLENGE` 成就，带弹窗、挑战播报与 25–1000 XP 奖励），全部 80 项实验弹窗提示开启；新增 **30 题双语核物理考场终端** (`nuclear_quiz_terminal`)、**6 态旋转全息奖杯底座** (`nuclear_trophy_pedestal`)、**四件套铅硼复合外骨骼**（α/β 100%、γ 85%、中子 75% 衰减）与 **同位素寻矿巡测仪** (`isotopic_survey_scanner`，探测 24 m 放射源与 14 m 地下铀/铅/硼矿脉)。

## Ultimate Nuclear Science City / 闭合核燃料循环、纵深防御与跨学科核科学城

`9.0.0`（终极工程收官与跨学科核科学全谱系，实验 70–76）：
- **闭合核燃料循环与深地地质处置** (`fuel_cascade_purex_bench`)：UF₆ 离心级联精确物料守恒与分离功 SWU、PUREX `30% TBP` 脉冲塔回收 `>99.5%` 铀钚产出再生 `MOX` 芯块，以及 `500 m` 深地花岗岩 + 铜罐 + 膨润土 + 玻璃固化十万年剂量（`<0.01 mSv/a`）。
- **纵深防御双层安全壳与 `3×3` 堆芯换料优化** (`containment_safety_console`)：全厂断电（SBO）下非能动催化消氢器 PAR（零电耗压氢 `<4%`）、PRHR、堆芯捕集器与 `KI` 稳定性碘片；低泄漏 + `Gd-157` 可燃毒物展平堆芯径向功率峰因子 $F_q < 1.35$（解锁永久毒物 `Sm-149`）。
- **核材料中子辐照损伤 (`dpa`) 与热室 PIE** (`materials_pie_hotcell`)：定量对比碳钢 DBTT 脆断、316 不锈钢 `>10%` 空洞肿胀与锆合金高温水蒸气产氢，证明纳米弥散 ODS 钢与 SiC/SiC 复合材料能承受 `>90 dpa` 快堆/聚变第一壁。
- **IAEA 核取证与核保障** (`nuclear_forensics_bench`)：结合 HPGe 丰度、`Th-230/U-234` 纯化年龄与 `Pu-240` 被动中子多重性计数侦破涉核查获案件。
- **同位素绝对测年与核天体物理** (`dating_astrophysics_lab`)：涵盖 `¹⁴C`、`⁴⁰K–⁴⁰Ar` 与 `44.6 亿年` 锆石 `²³⁸U–²⁰⁶Pb` 测年，以及恒星 `pp` 链、`3α`、超新星 `⁵⁶Ni` 光变链与 `r`-过程重元素起源。
- **航天单粒子效应 (SEE) 与双束工业无损检测 (NDT)** (`aerospace_ndt_bench`)：对比商用 CMOS 在 `45 MeV·cm²/mg` 重离子下 SEL 闩锁烧毁 vs 航天三模冗余 TMR 抗辐照芯片稳健存活，并对比 X 射线看钢焊缝裂纹 vs 热中子照相穿透厚钢清晰拍出内部水道！

## Megascience Facilities / 五大非聚变大科学装置

`8.0.0`（五大非聚变大科学装置与前沿粒子天体物理，实验 63–69）：
- **散裂中子源 (CSNS / SNS / ESS)** (`spallation_neutron_source`)：1.6 GeV 脉冲质子轰击水冷钨靶产出 ~28 n/p、全程 `k_eff = 0`（无链式裂变风险），20 K 液氢慢化器支持飞行时间（TOF）晶格衍射。
- **同步辐射光源与自由电子激光 (SSRF / HEPS / XFEL)** (`synchrotron_light_source`)：对比宽谱扭摆器、高亮度周期永磁波荡器与 $10^{33}$ 亮度 XFEL SASE，并配双晶 Si(111) 布拉格单色器。
- **1:1 六层洋葱对撞机大厅 (BEPC-II / LHC)** (`onion_collider_hall`)：将玩家亲手打造的硅顶点、GEM 径迹、闪烁晶体 ECAL、强子 HCAL、4 T 超导螺线管与外层 μ 室嵌套为一体，缺任一层即令对应物理道（$H\to\gamma\gamma$、$Z^0\to\mu\mu$、顶夸克）失明。
- **深地极低本底实验室 (CJPL / JUNO & PandaX)** (`deep_underground_lab`)：2400 m 岩石覆盖压低宇宙线 μ 子超 $10^6$ 倍；江门 JUNO 53 km 基线 + `Gd-157` 液闪捕获反 β 衰变（IBD），锦屏 PandaX-4T 液氙 `Xe-136` 双相 TPC 凭低 $\log_{10}(S2/S1)$ 分离 WIMP 核反冲。
- **拉索 LHAASO 与强流重离子 HIAF/FRIB** (`cosmic_rib_observatory`)：水切伦科夫贫 μ 否决剔除 >99.95% 质子发现银河系拍电子伏 γ 源；磁刚度谱仪 $B\rho$ 分选双幻数奇异核 `Sn-132`，并用双幻 `Ca-48` 合成 `Fl-289 (Z=114)` 与 `Og-294 (Z=118)`。

## Accelerators and Isotopes / 大型加速器与同位素全产线

`7.0.0`（写实加速器阶梯 + 双路线同位素生产 + 铅玻璃 HEPA 热室 + 核医学放疗，实验 56–62）：
- **加速器工程阶梯** (`tandem_linac_injector`, `ring_accelerator_console`, `beam_dump_shield`)：SF₆ 串列剥离加速 $(1+q)V$、2 K 液氦超导铌腔 LINAC、克服相对论失步的等时性螺旋扇回旋、FODO 同步储存环（$Q=4.50$ 共振触发 BLM 束流垃圾桶卸束）与 >50 GeV/m 激光尾波场加速（LWFA）。
- **双路线同位素与热室质控** (`isotope_target_station`, `hot_cell_workstation`)：反应堆跑兔产富中子 `Mo-99`/`I-131`/`Lu-177`/`Pu-238` vs 加速器水冷靶窗产缺中子 `F-18`/`C-11`/`Ga-68`/`At-211`（失冷烧穿联锁）；铅玻璃负压 HEPA 热室经 `6.0.0` 证书放行临床核药。
- **精准放疗临床终端** (`radiotherapy_gantry_console`)：30 cm 深度剂量图直面对比 6 MV X 射线与质子/碳-12 零出射布拉格峰，以及 ¹⁰B(n,α)⁷Li 细胞级 BNCT 治疗。

## Ionizing Radiation Metrology / 电离辐射计量基准体系

`6.0.0`（剂量 × 活度 × 中子三大国家原级基准与 ISO/IEC 17025 量值溯源体系，实验 51–55）：
- **剂量原级基准与 ISO 4037 水体模** (`dosimetry_primary_standard`, `iso_dosimetry_rail`, `iso_water_phantom`)：FAIC 电子平衡与 $k_{TP}/k_{\text{pol}}/k_s$、Bragg-Gray 石墨空腔、$D_w = c_w \Delta T$ 毫开尔文水热计（$\text{O}_2$ 热缺陷对比），以及 `30×30×15 cm` 水板体模 $H_p(10)$ 背散射校准。
- **活度绝对基准与临床质控** (`absolute_activity_bench`, `clinical_calibrator_tcs_bench`)：$4\pi\beta\text{–}\gamma$ 符合 $N_0 = N_\beta N_\gamma / N_c$、三管 TDCR 无源测 `H-3`/`C-14`/`Fe-55`、$4\pi\gamma$ 医院井型活度计选错系数/玻璃瓶自吸收纠错，以及 HPGe `Eu-152` 效率曲线与 `Co-60` `2505 keV` TCS 修正。
- **中子计量基准** (`manganese_bath_tank`, `neutron_calibration_hall_bench`, `shadow_cone_assembly`, `cadmium_foil_cover`)：1 米 $\text{MnSO}_4$ 浴池活化 `Mn-56` 标定 `Cf-252`/`Am-Be` 发射率、ISO 8529 影锥散射相减，以及热中子石墨堆裸/镉盒金箔镉比 $R_{\text{Cd}}$。

## Modern Detectors, Dosimetry & Upstream Metrology / 现代常温谱仪、个人剂量与上游表征

`5.1.0`（上游原料提纯表征 + 现代常温谱仪 + 可佩戴个人剂量闭环 + 二维微结构束流径迹，零强制第三方依赖）将探测图谱补齐至 **五大谱系全部 22/22 探测器实装**，实验手札优雅升级为 **七阶段 50 项实验**（实验 47–50）：

| 系统与设备 / System & Station | 真实物理、工艺与失效机制 / Real Physics, Craft & Failure Modes | 实验 / Exp |
| --- | --- | --- |
| **上游提纯、光电产线与精密表征台** (`zone_refining_furnace`, `optoelectronics_fab_bench`, `metrology_characterization_bench`) | ① **12N 高纯锗多道次区熔提纯炉**（3D 扫掠高频感应线圈，`≥8` 道次 + 切除杂质尾部 → `hpge_12n_ingot`）与 **直拉 CZ（`15 Ω·cm` 氧杂质限制）vs 无坩埚悬浮区熔 FZ（`12,000 Ω·cm`）硅晶圆分叉**；② **光电工艺台**制作 10 级真空 `PMT`（真空泄漏致碱金属光阴极瞬间中毒）与 `SiPM` SPAD 微元阵列（过偏压 PDE vs 光学串扰及每 `+8 °C` 翻倍暗计数 DCR）；③ **三合一精密表征台**完成 **`C-V` `1/C²` 全耗尽拐点 $V_{\text{fd}}$ 扫描**、四探针电阻率分选与 **`≤ 10⁻⁹ mbar·L/s` 氦质谱检漏** | Exp 47 |
| **现代常温高分辨谱仪实验台** (`modern_spectrometer_bench`, `czt_detector_module`, `labr3_scintillator_probe`, `sdd_xrf_detector`) | 一台谱仪对比三大现代主力：**① 室温 `CZT`**（`1.57 eV` 宽禁带，单极弗里希栅 `1.45%` FWHM vs 平面电极空穴拖尾及碲包裹体退火）；**② `LaBr₃(Ce)`**（`2.8% / 16 ns` 顶级快闪烁体，空腔揭示天然原生 **`La-138`（789 / 1436 keV）自本底**，且极度潮解）；**③ `SDD` 硅漂移探测器**（`-30 °C` 帕尔贴制冷 + 同心漂移环实现 **`125 eV` 超锐 XRF 元素荧光分析**，精准识别 `Fe-55`/`Fe`/`Cu`/`Au`/`Pb`） | Exp 48 |
| **可佩戴 `TLD-100`/`OSL` 个人剂量闭环与退火炉** (`tld_badge`, `osl_badge`, `dosimetry_reader_oven`) | 将 **`TLD-100` (`LiF:Mg,Ti`)** 或 **`OSL` (`Al₂O₃:C`)** 剂量牌带在背包中巡检核设施，实时累计三维 `RadiationField` 剂量；放回读出与退火炉扫描真实 **Randall-Wilkins `50–350 °C` 发光曲线（主峰 Peak 5 ~210 °C）** 或 **532 nm 绿光激衰减曲线**，并在 **`260–420 °C`** 窗口干净退火清零复用（`<260 °C` 残留陷阱致虚假本底；`>420 °C` 永久毁坏发光中心！） | Exp 49 |
| **二维微结构束流成像仪** (`beam_profiler_2d`, `mwpc_wire_chamber`, `triple_gem_detector`, `/nucleolab advanced_lab`) | 支持用屏蔽仪控线直连回旋加速器，实时渲染 3D + UI **`8×8` 二维束流剖面热图**：对比 **`MWPC` 多丝正比室**（张力不均致丝间短路、`>350 kHz` 空间电荷饱和）与 **`Triple-GEM` 三层微孔气体电子倍增器**（`70 µm` 孔径从容应对 MHz 高通量束流，`>450 V/层` 发生微孔放电击穿），达成 **五大谱系 22/22 探测器全系大师**！ | Exp 50 |
| **零强制依赖 + 36 条可选软兼容配方** | 原生 100% 完整可玩；通过通用 `c:` 标签、NeoForge 物品/流体/能量/红石/比较器标准接口及 **36 条** `neoforge:mod_loaded` 条件配方，可选软兼容 **机械动力（Create ×13）、AE2（×13）、匠魂（Tinkers' Construct ×10）** | 全线 |

## Nuclear I&C, NIM & Neutrons / 核安全仪控、NIM 与中子探测

`5.0.0`（中子探测 + 模块化 NIM 核电子学 + 核安全级仪控与核装置实机联动，零强制第三方依赖）将 **17/17 全谱系探测器** 与 **13/13 巨型裂变堆、10/10 聚变装置** 真正连通，形成完整「探测 → 核电子学读出 → 核安全仪控 → 主控室闭环」工程体系（实验 43–46）：

| 系统与设备 / System & Station | 真实物理、电路与实机联动亮点 / Real Physics, Electronics & Live Facility Coupling | 实验 / Exp |
| --- | --- | --- |
| **第四谱系 · 中子探测实验台与邦纳球** (`neutron_detector_bench`, `he3_neutron_tube`, `bf3_neutron_tube`, `fission_chamber_probe`, `clyc_psd_probe`, `gold_activation_foil`, `bonner_sphere_pe`) | 补齐 4 类中子探测器（**17/17 全图谱实装**）：① 裸管 vs **`2"/5"/10"/12"` 聚乙烯邦纳球**演示热中子（`0"`）、`2 MeV` 裂变（`5"`）与 `14.1 MeV` 聚变快中子（`10–12"`）慢化峰迁移；② **`²³⁵U` 裂变电离室**在 `25,000 µSv/h` 堆芯强 $\gamma$ 中实现 $>10^6:1$ $\gamma$ 抑制（对比 `³He` 饱和失效）；③ **`CLYC` 单晶体脉冲形状甄别 (PSD)** 实现 `FOM > 2.2` 的 $n/\gamma$ 分离；④ **金-197 活化箔**辐照产出真实 `Au-198` 样品送入 `77 K HPGe` 鉴出 `411.8 keV` 峰反推中子通量！ | Exp 43 |
| **模块化 NIM 核电子学标准机箱** (`nim_electronics_crate`, `nim_hv_module`, `nim_shaping_amp_module`, `nim_coincidence_module`) | 6 槽标准机箱直击三大核心电子学：① **程控高压过流跳闸保护**；② **成形时间常数 $\tau$ 优化**（平衡低计数率 ENC 电子学噪声谷点与 `45,000 cps` 高计数率脉冲堆积损失）；③ **PET 511 keV 背靠背正电子符合**（$R_{\text{acc}} = 2\tau_w R_1 R_2$，展示 `40 ns` 快衰减 `LYSO + F-18` 完胜慢晶体 `CsI`）与 **`Plastic + HPGe` 宇宙线 $\mu$ 子反符合否决**（本底压降 $>85\%$） | Exp 44 |
| **核安全级 RPS 三取二机柜 & Auto-CRDM 闭环 PID** (`rps_voting_cabinet`, `auto_crdm_controller`, `ic_signal_cable`) | 用屏蔽核仪控信号线（最远 48 格）直接绑定运行中的巨型反应堆或聚变装置：**RPS 三取二**保证 `1/3` 单通道触发仅告警绝不误停堆，`2/3` 表决成立（哪怕第 3 通道故障离线！）立即向实机下发硬接线 SCRAM / 等离子体停机；**Auto-CRDM PID** 实时映射 10 量级堆外核测 NIS（源/中间/功率量程），带 **提棒禁止 (RWP)** 限幅平滑闭环驱动实机 CRDM 控制棒稳守设定功率 | Exp 45 |
| **区域辐射监测站 (ARM) & 主控室 SCADA 大屏** (`area_radiation_monitor`, `control_room_console`, `/nucleolab ic_campus`) | **ARM** 实时采测周围三维辐射场并输出真实 Minecraft **0–15 级红石报警信号**，同时现场对比 **CVD 金刚石 / 裂变室抗辐照健康运行** vs **硅 PIN/SBD 强束流辐照损伤**；**主控室 SCADA 大屏**一键组网聚合核设施、RPS、PID 与多台 ARM，支持远程硬接线 SCRAM 与运行日志卡导出 | Exp 46 |
| **零强制依赖 + 28 条可选软兼容配方** | 原生 100% 完整可玩；通过通用 `c:` 标签、NeoForge 物品/流体/能量/红石/比较器标准接口及 **28 条** `neoforge:mod_loaded` 条件配方，可选软兼容 **机械动力（Create ×10）、AE2（×10）、匠魂（Tinkers' Construct ×8）** | 全线 |

## Three-Generation Detectors / 三代辐射探测器与 γ 能谱

`4.1.0`（气体 + 闪烁体 + 半导体四阶总科技树全量完结，零强制第三方依赖）完整构建从 **第一代气体探测器（电离室、正比计数管、G-M 管）**、**第二代闪烁体探测器（塑料 EJ-200、液闪 LSC、`CsI(Tl)`、`NaI(Tl)`、`BGO`、`LYSO(Ce)`）** 到 **第三代四阶半导体探测器（金硅面垒 SBD → 硅 PIN → CVD 金刚石 → P/N 型杜瓦真空高纯锗 `HPGe`）** 的全部 **13/13 辐射探测总科技树**、全工艺失败机制与实验 34–42：

| 代际与设备 / Generation & Station | 关键工艺、接线与物理教学 / Real Craft, Wiring & Failure Modes | 实验 / Exp |
| --- | --- | --- |
| **第一代 · 气体探测器产线与坪曲线台** (`gas_tube_fabricator`, `gas_detector_test_bench`) | 完整复现外壳加工抛光、10–50 µm 居中钨丝、氧化铝陶瓷馈通、**电离室专属等电位保护环（Guard Ring 将表面漏电从 >800 fA 压至 ~4.5 fA）**、高真空烘烤除气、检漏与气体置换（干燥氩气 / **P-10 `90% Ar + 10% CH₄`** / 卤素或有机淬灭气）；支持 **直流静电计、方案 A（阳极正高压+隔直电容）、方案 B（阴极负高压）** 三套接线，实时扫描 `0–1500 V` 六区坪曲线并对比高通量下 G-M 死时间丢计数 vs 电离室零死时间线性响应 | Exp 38 |
| **第二代 · 闪烁体洁净产线、3×5×3 单晶炉与 3×3×3 铅室 MCA** (`polymerization_bench`, `crystal_furnace_controller`, `optical_polishing_bench`, `glovebox_assembly_bench`, `mca_spectrometer_controller`, `handheld_gamma_spectrometer`) | 覆盖 **有机塑料 EJ-200（仅现 477 keV 康普顿边）**、**4π 液闪 LSC（测氚 H-3 18.6 keV）**、布里奇曼单晶 **`CsI(Tl)` / `NaI(Tl)`** 与提拉法高 Z 单晶 **`BGO` / `LYSO(Ce)`（含天然 Lu-176 202/307 keV 自本底）**；完整复现氧淬灭、温梯开裂、掺杂浓度淬灭、缺光学硅油全反射丢光、**未密封 NaI 吸潮发白报废**、PMT $V^7$ 高压漂移及 **`¹³⁷Cs`+`⁶⁰Co` 两点能量刻度** | Exp 34–37 |
| **第三代 · 半导体洁净室、`3×3×3` 微波 CVD 金刚石腔与 I-V/CSPA 测试台** (`cvd_reactor_controller`, `semiconductor_fab_bench`, `semiconductor_test_bench`) | 严格按难度递进：**① 金硅面垒 SBD**（n-Si + 30 nm 极薄蒸金 + 保护环，`-60 V` 测 `Am-241` 5.49 MeV $\alpha$；手触表面污染漏电飙升、95 nm 过厚金膜挡 $\alpha$）→ **② 硅 PIN**（高阻 I 层 + `p⁺/n⁺` 离子注入 + `SiO₂` 钝化，`-160 V` 测 `Fe-55` 5.9 keV X 射线与 $\beta$；缺钝化漏电飙升）→ **③ CVD 金刚石**（`3×3×3` 2.45 GHz $\text{CH}_4/\text{H}_2$ 微波等离子体区分单晶 `scCVD` [CCE >98%] 与多晶 `pCVD` 陷阱；5.47 eV 超宽禁带免低温，**在 450 K 高温与 120× 强束流辐照下仍稳健工作，而 1.12 eV 硅芯片彻底热崩盘与损伤！**）；全系强制**电荷灵敏前置放大器 (CSPA)** 与保护环读出，实时扫描对数 I-V 漏电流曲线与耗尽层深度 | Exp 41 |
| **第三代 · 3×3×4 P/N 型杜瓦真空高纯锗 HPGe** (`hpge_cryostat_controller`, `ln2_dewar_tank`, `hpge_detector_head`) | 12N 高纯锗（$W = 2.96\text{ eV/对}$、**FWHM ~0.19%，比 NaI 锐利 35 倍**），支持 **P 型同轴（高能 $\gamma$）** 与 **N 型薄窗（延伸至 5.9 keV `Fe-55` X 射线）**、**77 K 液氮 vs 95 K 电制冷**及 **杜瓦高真空失效结霜联锁**；`180–192 keV` 放大窗直面对比 `NaI(Tl)` 糊成一团 vs `HPGe` 精准劈开 **`U-235`（185.7 keV）与 `Ra-226`（186.2 keV）双峰** | Exp 39 / 40 / 42 |
| **零强制依赖 + 20 条可选软兼容配方** | 原生 100% 完整可玩；通过通用 `c:` 标签、NeoForge `FluidHandler`/`ItemHandler`/`EnergyStorage`/比较器输出，以及 **20 条** `neoforge:mod_loaded` 条件配方，可选软兼容 **机械动力（Create）、AE2、匠魂（Tinkers' Construct）** | 全线 |

## Grand Fusion Facilities / 聚变大科学实验装置

`3.0.0`（一期 + 二期全量完结，零第三方运行依赖）完整实装按 **磁约束（7 路线）× 惯性约束（2 路线）× 聚变工程平台（CRAFT 夸父）** 组织的 1:1 写实比例聚变科学装置体系，严格区分**科学/实验装置**与**商用发电堆**，控制台真实对照物理/靶增益 $Q_{\text{plasma}}$ / $Q_{\text{target}}$ 与整机壁插增益 $Q_{\text{wall}}$：

| 命令 / Command | 装置路线与尺度 / Route & Scale | 国内外代表装置与真实物理亮点 / Highlights | 实验 / Exp |
| --- | --- | --- | --- |
| `/nucleolab demo iter_tokamak` | **超导燃烧托卡马克**（15×11×15 · D–T） | ITER / BEST / HL-3 / JET 路线：Miller D 形等离子体、4.2 K 液氦联锁、钨偏滤器、$Q_{\text{plasma}} \ge 5$ 与 $Q_{\text{wall}}$ 对照 | Exp 28 |
| `/nucleolab demo east_tokamak` | **全超导长脉冲托卡马克**（15×11×15 · D–D） | EAST（东方超环）/ KSTAR 路线：上千秒长脉冲稳态 H 模运行（无氚 D–D 实验等离子体） | Exp 28 |
| `/nucleolab demo sparc_tokamak` | **高温超导紧凑高场托卡马克**（9×7×9 · 12 T） | SPARC（CFS REBCO）路线：12 T 强场高密度紧凑体积，展现强场 $B^4$ 增益缩放 | Exp 28 |
| `/nucleolab demo jtext_tokamak` | **常规铜线圈脉冲托卡马克**（11×7×11 · 免低温） | J-TEXT / DIII-D / ASDEX-U / TCV 路线：无需液氦制冷，但受铜线圈 $I^2R$ 焦耳热限制为短脉冲 | Exp 28 |
| `/nucleolab demo stellarator_w7x` | **三维扭曲仿星器**（15×9×15 · 五周期螺旋） | 德国 W7-X / 日本 LHD 路线：无中央螺线管、**零净电流 $I_p=0$ 天然无大破裂**、须配 NBI/RF 外部加热 | Exp 29 |
| `/nucleolab demo spherical_tokamak` | **球形环 / 球形托卡马克**（11×9×11 · 苹果核） | NSTX-U / MAST-U / 新奥 EXL-50U 路线：低纵横比 $R/a<1.8$，稳定比压 **$\beta > 14\%$（上限 32%）** | Exp 29 |
| `/nucleolab demo rfp_ktx` | **反场箍缩装置 RFP**（13×5×13 · 纤薄铜环） | 中国科大 KTX（科大一环）/ RFX / MST 路线：自组织发电机效应使**边界环向磁场反向（$F<0$）** | Exp 30 |
| `/nucleolab demo magnetic_mirror` | **串级磁镜**（7×7×15 · 开放线性磁瓶） | GDT / WHAM 路线：两端强场端塞线圈束缚纺锤等离子体，实时调节磁镜比 $R_m$ 缩小**损失锥 $\sin^2\theta = 1/R_m$** | Exp 30 |
| `/nucleolab demo laser_icf_nif` | **激光惯性约束靶室**（11×11×11 · 10 米球壳） | 美国 NIF / 中国神光（SG-III）/ 法国 LMJ：16 路 351 nm 激光汇聚金黑腔内爆，复现 **$Q_{\text{target}} > 1$** 并如实对照 **$Q_{\text{wall}} \approx 0.01$** | Exp 31 |
| `/nucleolab demo z_pinch` | **Z-箍缩脉冲功率平台**（13×7×13 · 放射圆盘） | 桑迪亚 Z 装置 / 中国电磁驱动平台：12 路马克思高压电弧 24 MA 脉冲，精确 SI $B_\theta=4800\,\text{T}$、$P_B=91.7\,\text{MBar}$（严格按 $I^2/r^2$ 缩放） | Exp 32 |
| `/nucleolab demo craft_platform` | **聚变工程研究平台**（15×9×13 · **不聚变点火**） | 合肥 CRAFT（夸父）路线：超导磁体失超台 + 钨偏滤器 $15\,\text{MW/m}^2$ 高热流电子束台 + 产氚包层（$TBR \ge 1.05$）三合一工程考核大厅 | Exp 33 |
| `/nucleolab fusion_park` | **聚变大科学综合展园**（35×42×12 步道展园） | 左翼 3 座磁约束（SPARC/球形环/RFP）+ 右翼 3 座惯性/工程平台（NIF 靶室/Sandia Z/CRAFT 夸父）同场实时运行 | Exp 28–33 |

## Giant Modular Plants / 巨型模块化核电站

`2.1.0`（零第三方模组依赖）完整实装按 **中子能谱（热堆 vs 快堆）× 慢化剂 × 冷却剂（9 种）× 燃料路线 × 回路拓扑 × 工程用途（商业发电 / 舰船核动力 / 研究试验 / 专用生产增殖）** 正交分类的巨型模块化反应堆工程系统，覆盖全部 **13 种核裂变反应堆、6 大 GIF 第四代核能系统、14 座写实示范设施与实验 18–27**：

| 命令 / Command | 堆型与能谱 / Archetype | 关键结构与物理教学 / Highlights | 实验 / Exp |
| --- | --- | --- | --- |
| `/nucleolab demo pwr_plant` | **压水堆 PWR**（热谱 · 15.5 MPa） | 7×11×7 容器、3×9×3 稳压器、蒸汽发生器、5×5×15 旋转汽轮机、15×21×15 双曲线冷却塔（二回路零放射） | Exp 18 |
| `/nucleolab demo bwr_plant` | **沸水堆 BWR**（热谱 · 7.0 MPa） | 堆芯直接沸腾无蒸汽发生器，直排蒸汽驱动 5×5×15 汽轮机，携带 7.1 秒短寿命 **N-16 高能 γ** | Exp 19 |
| `/nucleolab demo msr_plant` | **钍基熔盐堆 TMSR / MSFR**（0.1 MPa 常压 · **GIF IV**） | 3×3 冷冻塞 + 地下 7×4×7 排盐厅，一键触发重力排盐至 $k=0$；拆石墨柱切快谱 MSFR | Exp 20 |
| `/nucleolab demo sfr_plant` | **钠冷快堆 SFR**（快谱 · 三回路 · **GIF IV**） | 无慢化剂 MOX + 增殖包层（$BR>1$ 增殖 Pu-239），配中间钠热交换器隔离钠水反应联锁 | Exp 21 |
| `/nucleolab demo phwr_plant` | **重水堆 PHWR / CANDU**（热谱 · 重水 $\text{D}_2\text{O}$） | 天然铀临界 + 满功率不停堆**在线换料机**，直观展示中子经济性 | Exp 22 |
| `/nucleolab demo vhtr_plant` | **超高温气冷堆 HTGR / VHTR**（热谱 · 氦气 · **GIF IV**） | TRISO 陶瓷球床（>950–1150 K）配**高温制氢重整塔**产出核能工业氢罐 ($\text{H}_2$) | Exp 23 |
| `/nucleolab demo rbmk_plant` | **石墨水冷堆 RBMK**（热谱 · 正空泡教学） | 演示石墨慢化+沸水冷却的**正空泡系数**并由安全联锁自动 SCRAM 截停 | Exp 24 |
| `/nucleolab demo lfr_plant` | **铅冷快堆 LFR**（快谱 · 两回路 · **GIF IV**） | 惰性铅铋直连两回路蒸汽发生器（无需中间换热器）+ **防凝固电伴热机组** | Exp 25 |
| `/nucleolab demo gfr_plant` | **气冷快堆 GFR**（快谱 · 高温氦气 · **GIF IV**） | 兼顾快谱 Pu-239 增殖（$BR>1$）与 >950 K 氦气工艺供热制氢 | Exp 25 |
| `/nucleolab demo scwr_plant` | **超临界水冷堆 SCWR**（25 MPa · **GIF IV**） | 超过水临界点（22.1 MPa）全程零沸腾相变，直驱高效率（>44%）超临界汽轮机 | Exp 25 |
| `/nucleolab demo naval_reactor` | **紧凑型舰船核动力舱**（5×7×5 压水堆） | 展示用途分类维度（`Naval Propulsion`）与紧凑型潜艇/航母堆芯尺寸对比 | 图谱 |
| `/nucleolab demo magnox_plant` | **英式气冷石墨堆 Magnox / AGR**（热谱 · $\text{CO}_2$） | 9×13×9 超巨型容器 + 17 米堆顶 CRDM，演示天然铀 Magnox（~670 K）与 LEU AGR（~900 K）布杜阿尔温限及在线换料 | Exp 26 |
| `/nucleolab demo smr_plant` | **一体化小型模块化堆 SMR**（热谱 · 玲龙一号 / NuScale） | 5×13×5 细长高耸一体容器，内置蒸汽发生器与稳压器，零外部一回路管道、非能动自然循环直驱 5×5×11 汽轮机 | Exp 27 |
| `/nucleolab demo production_reactor` | **专用钚/同位素生产堆**（快谱 · 生产用途 `BR>1.2`） | 9×11×9 厚包层增殖堆，无汽轮机直排冷却塔散热，现场增殖 Pu-239 样品并配旁侧核素分析仪 | Exp 27 |
| `/nucleolab gif_park` | **第四代（GIF）六大堆综合展园** | 35×43×16 步道园区，一次性同场运行全部 6 座 GIF 四代堆（VHTR/MSR/SFR/LFR/GFR/SCWR） | Exp 20/21/23/25 |

| 磁约束聚变 · Fusion | 探测器重建 · Reconstruction |
| --- | --- |
| [![托卡马克内的等离子体环 / A plasma pulse in the tokamak](../docs/images/tokamak.png)](../docs/images/tokamak.png) | [![横向能量缺失 / Missing transverse energy](../docs/images/collider.png)](../docs/images/collider.png) |
| [![实时劳森图 / Live Lawson diagram](../docs/images/lawson.png)](../docs/images/lawson.png) | [![标准模型墙 / The completed wall](../docs/images/standard-model.png)](../docs/images/standard-model.png) |

## Classroom

需要 2 级权限。站在空地边缘，按你的朝向从前方第 2 格开始，左右各 18 格，向前至第 39 格，从脚下高度起留出 9 格净空。整个区域需已加载、可编辑、无方块和实体，包括草、水、掉落物和其他玩家。遇阻时聊天栏会报告首个阻挡位置，园区不会搭一半。超平坦世界最方便。到达[入口](../docs/images/classroom-entry.png)后，沿中路走到尽头的楼梯可登上观景台。

Use a player with permission level 2. The campus needs **37 wide × 38 deep × 9 high**. It starts two blocks ahead at foot level, spans 18 blocks to either side and ends 39 blocks ahead. Use loaded, editable air throughout. Grass, water, dropped items and other players can block construction. The command reports a blocking coordinate before placing anything. A flat world works well. Follow the center walk from the [entrance](../docs/images/classroom-entry.png) up the stairs to the viewing deck.

| 路牌 / Sign | 实验 | 园区内的操作 | At the station |
| --- | --- | --- | --- |
| 01 | 01–02 | 先走出园区测本底，再到木板、玻璃、铅墙前读数 | Walk outside for background first. Return to the three shielding lanes. |
| 02 | 03–04 | 从短寿命样品桶取第一份样品，在中间的分析仪鉴定 | Identify the first sample from the short-lived barrel at the center analyzer. |
| 03 | 05–06 | 沿台阶观察预热池式堆和发电回路 | Climb the steps to inspect the warm pool and FE loop. |
| 04 | 07–09 | 洗脱示踪剂、辐照苹果、比较两台热电机 | Elute the tracer, treat the apple and compare RTGs. |
| 05 | 10–13 | 保持云室面板开启至少 3 秒，再试散射和共振 | Watch the chamber for at least three seconds, then try scattering and resonance. |
| 06 | 14 | 按离心机、湿式冷却架、固化炉顺序查看产物 | Inspect the centrifuge, wet rack and kiln products in order. |
| 07 | 15–17 | 左侧启动托卡马克，右侧对撞并点击展示墙 | Start fusion on the left. Fire the ring and open the wall on the right. |

<details>
<summary>更多实机画面 / Earlier experiments</summary>

[![干冰云室的弯曲径迹 / Opposite arcs in a cloud chamber](../docs/images/cloud-chamber.png)](../docs/images/cloud-chamber.png)

| 核技术应用 · Nuclear applications | 燃料循环 · Fuel cycle |
| --- | --- |
| [![发生器、辐照装置和两台温差发电机](../docs/images/nuclear-apps.png)](../docs/images/nuclear-apps.png) | [![Fuel stations and the optional teaching pool](../docs/images/fuel-cycle.png)](../docs/images/fuel-cycle.png) |
| [![Resonant beam in the cyclotron](../docs/images/cyclotron.png)](../docs/images/cyclotron.png) | [![Gold-foil scattering on the polar ring and histogram](../docs/images/rutherford.png)](../docs/images/rutherford.png) |

| 屏蔽实验区 · Shielding lab | 池式堆与发电回路 · Teaching pool |
| --- | --- |
| [![木板、玻璃、铅墙及仪器木桶](../docs/images/shielding.png)](../docs/images/shielding.png) | [![Open pool, controller, heat exchanger, turbine and energy buffer](../docs/images/pool.png)](../docs/images/pool.png) |
| [![反应堆控制台运行读数](../docs/images/controller-zh.png)](../docs/images/controller-zh.png) | [![N and Z chart with the F-18 detail card](../docs/images/chart-en.png)](../docs/images/chart-en.png) |

</details>

## 中文

手持盖革计数器，比较木板、玻璃和铅块的屏蔽效果。再把样品放进核素分析仪，观察母体逐渐减少、子体逐渐积累。登上池边的台阶，观察水下蓝光。第二阶段可以沿着一份样品追踪它的用途，例如把回旋加速器制得的氟-18 送入云室，寻找正电子。

**安装**　将 `build/libs/nucleolab-9.0.0.jar` 放进游戏实例的 `mods` 目录。多人游戏的服务端和客户端均需安装相同版本。升级前备份世界，然后移走旧 JAR。0.1.0-mvp 至 8.0.0 全部旧版存档均可直接打开，原有实验、核素、标准模型、裂变、聚变与探测器图谱记录全部保留。无需其他模组（安装机械动力 / AE2 / 匠魂时自动启用 68 条可选软兼容配方与管道/数据卡互通）。可在游戏语言设置中切换简体中文和美式英语。

**打开手札**　用书和蓝色染料无序合成《核理实验手札》，或从“核理视界”创造标签页取用。手持手札对空右键。实验和百科按十一阶段分页（`S1`–`S11`），共 **76 个实验**；核素图含 **50 种核心核素（含 `Pu-240`、`Sm-149`、`Ni-56`、`Xe-136`、`Sn-132`、`Gd-157`、`Lu-177`、`At-211`、`Cf-252`、`Eu-152`、`La-138` 等）**；第六页签为 **13/13 裂变堆图谱**，第七页签为 **10/10 聚变大科学图谱**，第八页签为 **五大谱系全部 22/22 辐射探测器图谱**。用 Page Up / Page Down 翻页，按 E 或 Esc 关闭。

### 第一阶段 · 01–06

有权限时，可在平地面向空地执行 `/nucleolab demo shielding_lab`。从最左侧木桶取出仪表、手札和两个待鉴定样品。分析仪就在桶上方。纯生存玩法可按[配方](#crafting)自行制作设备。

1. **天然本底**　手持盖革计数器，离开所有校准源和运行中的池式堆至少 25 格，等左上角显示本底。计数器显示模拟剂量率（µSv/h）。个人剂量计累计剂量（µSv），潜行时对空右键可清零。
2. **三种屏蔽**　手持盖革计数器，另一只手先收起剂量计。依次站到每块标牌正前方约两格，停留一秒。仪表与源相距不超过 5 格，连线需穿过对应材料。用木板挡 α，普通玻璃挡 β，铅块挡 γ。比较各通道，其他源也会影响总读数。
3. **首次鉴定**　把一个样品放入分析仪左槽，点击“鉴定”。在手札里找到该核素，核对 N + Z = A。创造标签页还有 29 份参考样品，同样可通过分析仪记录发现。
4. **半衰期**　观察已鉴定样品，或取出后对空右键刷新。出现子体且母体剩余不超过 99% 即可记录。木桶里第二份样品是锝-99m，经过 30 游戏秒约剩一半。钾-40 的游戏半衰期为 600 秒。
5. **池中蓝光**　换一片空地执行 `/nucleolab demo pool_reactor`，或按[图搭建](#blueprint)。演示堆已预热。沿右侧台阶登高，右击顶面带蓝色波形的控制器。在 12 格内观察，水下蓝光和 0.98 ≤ k_eff ≤ 1.02 需要连续保持 100 个服务器刻。物理临界点是 k_eff = 1。
6. **首次发电**　在控制器 12 格内观察 FE/t 大于零。右键储能箱查看已存的 FE，再按控制台红色“紧急停堆”。发电归零，已有储能保留。两个反应堆实验可按任意顺序完成。

### 第二阶段 · 07–14

可直接从任一演示开始。右击设备查看进度，产物出现后先看一眼面板再取走。演示的木桶里有手札、盖革计数器和备用材料。

7. **医用示踪剂**　执行 `/nucleolab demo nuclear_apps`。打开[医用同位素发生器](../docs/images/medical-generator.png)，待 Tc-99m 计数达到 100 后洗脱。取走示踪剂，观察留下的 Mo-99 再次产生子体。手持示踪剂右击村民或动物可查看状态。
8. **光子辐照**　关闭[辐照装置](../docs/images/gamma-irradiator.png)的门，等待苹果处理完成。中途开门会收回源，照射暂停。取出苹果，远离其他源测本底。小麦种子、胡萝卜、马铃薯和甜菜种子走选育路线。
9. **两种热源**　依次打开 Pu-238 与 [Sr-90 温差发电机](../docs/images/rtg-sr.png)，比较 FE/t 和外部 γ 读数。右击下方储能箱核对储能。
10. **云室径迹**　执行 `/nucleolab demo cloud_chamber`。从上方看玻璃窗或打开[放大视图](../docs/images/cloud-monitor.png)，找到粗短的 α 径迹、细弯的电子径迹和横穿窗口的宇宙线 μ 子。云室正下方需放冰、浮冰、蓝冰或雪块。露天更容易等到 μ 子。
11. **正电子**　演示已装 Na-22，附近还有两个校准源。在同一非零磁场下观察 β⁻ 和 β⁺。右击线圈比较 [正向](../docs/images/cloud-positive.png)和[反向](../docs/images/cloud-negative.png)的弯曲方向，拉杆切断电源。自建时将线圈贴在云室侧面，给它红石信号。可用 Sr-90 与 F-18 依次换样。
12. **金箔散射**　执行 `/nucleolab demo particle_lab`。用装好 α 源和金锭的[散射台](../docs/images/rutherford.png)发射脉冲，记录前向峰和大于 90° 的事件。若未见后向散射，再发一束。再试空槽、铁锭或铜锭。
13. **回旋共振**　打开[回旋加速器](../docs/images/cyclotron.png)，保持 O-18 靶、质子和 1.0 T。从 14 MHz 加 1 MHz，再加五次 0.05 MHz，保持到进度走完。把[氟-18 样品](../docs/images/cyclotron-product.png)送进云室。换用 Ne-22 靶可得 Na-22。切换氘核并在 1.0 T 调到 7.65 MHz，可用 Mo-98 靶或 Co-59 靶分别补充实验 07 或 08 的样品。
14. **碘坑与燃料循环**　执行 `/nucleolab demo fuel_cycle`。以下两条路线任选一条。

    - **观察碘坑**　打开右侧预热堆控制台，开启氙教学，等待照射进度到 100%。按紧急停堆，保持面板打开，等青色 Xe-135 曲线[先升后降](../docs/images/xenon-pit.png)。金色线是 I-135。观察到峰值前不要换料或关闭教学，两者都会清除本次曲线。
    - **走完三站**　先看[气体离心机](../docs/images/centrifuge.png)的两份产物，再看[乏燃料冷却架](../docs/images/spent-fuel.png)。演示架已装热组件。架内含水且正上方有一格水源，累计浸没 20 游戏秒后取出已冷却组件，移到预装玻璃和硼砂矿石的[玻璃固化炉](../docs/images/vitrification.png)。检查产物，[手札显示 3/3](../docs/images/fuel-experiment.png)。离水会暂停冷却进度。
    - **自建时取得热组件**　将晶质铀矿石放入通电的离心机，用芯块和铁栏杆合成低浓铀燃料组件。把新组件带到开启氙教学的堆旁，照射达到 100% 后紧急停堆，点击换料。新旧组件一换一，堆仍处于停堆状态。使用刚卸出的组件完成水冷和固化。

### 第三阶段 · 15–17

15. **聚变增益**　进入第 07 站左侧，或执行 `/nucleolab demo tokamak`。托卡马克已装入氘与氚。按 5 T、20 MW 启动，保持[劳森图](../docs/images/lawson.png)打开。白点越过金线、Q ≥ 1 连续保持 100 刻后记录实验。观察净 FE/t 和氚增殖槽。停机后放入新的氘和氦-3 燃料盒，切到 [D–³He](../docs/images/helium3.png)，试试 10 T、55 MW，比较光色、温度与中子读数。若磁场消失、失冷、真空破坏或 β 超限，装置会锁定停机。修好结构，设好磁场，再复位并重启。
16. **读懂探测器**　进入第 07 站右侧，或执行 `/nucleolab demo collider_lab`。选择 15 GeV，点击“对撞”。[两束脉冲](../docs/images/beam-ring.png)相遇后，阅读圆形探测器并从三项中指认粒子。四类信号各答对一次。μ 或 τ 计入带电径迹，电子或光子计入电磁簇射，夸克或胶子计入强子喷注，中微子计入缺失横能。红箭头表示横向动量不平衡。答错后需重新对撞。
17. **寻找希格斯**　切到 250 或 500 GeV，寻找两个电磁簇射和 [125.1 GeV 双光子事例](../docs/images/higgs-event.png)，正确指认希格斯即可。继续在 500 GeV 档收集顶夸克等粒子。右击展示方块或打开手札第五页签，点已发现的卡片查阅质量、电荷、自旋、相互作用与发现年份。集齐 17 张是独立的收藏目标。

**读数的含义**　游戏分别缩放各核素的时间。剂量、热功率、联锁设定和 FE 换算均为教学模型，不能用于现实中的辐射防护或工程计算。[防护服](../docs/images/lab-suit.png)在游戏中只削弱 α、β 分量。详见[物理模型与数据来源](../docs/PHYSICS.md)。

## English

Measure how a wall changes the reading on a Geiger counter. Watch a daughter nuclide grow in an identified sample. Then climb above the pool, look for blue light under water and compare electrical output with stored energy after a shutdown.

**Install**　Copy `build/libs/nucleolab-9.0.0.jar` into the instance’s `mods` directory. Use the same version on the server and each client. Back up the world and replace the previous JAR. Open any 0.1.0-mvp through 8.0.0 save directly; all prior experiments, nuclides, Standard Model cards, and Fission/Fusion/Detector Atlas discoveries remain intact. No additional mods are required (68 Create, AE2, and Tinkers' Construct optional soft-compat recipes activate automatically when those mods are present). Select English (US) or Simplified Chinese in the language menu.

**Open the field notes**　Craft a book with blue dye or use the NucleoLab creative tab. Right-click in the air with the book. Experiments and Encyclopedia span eleven stages (`S1`–`S11`, **76 experiments** total), the chart tracks **50 core nuclides (incl. Pu-240, Sm-149, Ni-56, Xe-136, Sn-132, Gd-157, Lu-177, At-211, Cf-252, Eu-152, La-138)**, Tab 6 presents the **13/13 Fission Atlas**, Tab 7 presents the **10/10 Live Fusion Facilities Atlas**, and Tab 8 presents **ALL 22/22 Unified Radiation Detectors across 5 families**. Use Page Up / Page Down to browse and E or Esc to close.

### Stage 1 · 01–06

With operator access, face a flat clearing and run `/nucleolab demo shielding_lab`. Take the instruments, book and two unknown samples from the barrel on the left. The analyzer sits on top. For survival, start with the [crafting guide](#crafting).

1. **Background**　Hold the Geiger counter at least 25 blocks from all calibration sources and operating pools. Wait for the HUD to read Background. The counter shows a simulated rate in µSv/h. A personal dosimeter accumulates dose in µSv while carried. Sneak and right-click in the air to reset it.
2. **Three shields**　Hold just the Geiger counter. Stand about two blocks in front of each sign for a second. Line up with the source through wood for α, ordinary glass for β and solid lead for γ. The source must be within five blocks and the path must cross the matching shield. Compare individual channels since neighboring sources also contribute to the total.
3. **First nuclide**　Put one sample in the analyzer’s left slot and click Identify. Find it on the chart and check that N + Z = A. The creative tab also provides 29 reference samples. Run them through Identify to record discoveries.
4. **Half-life**　Watch the identified sample in the analyzer or right-click it in the air to refresh it. A daughter must appear and the parent must fall to 99% or less. The second sample in the barrel is Tc-99m. About half remains after 30 game seconds. K-40 takes 600 game seconds.
5. **Blue pool**　Move to a separate clearing and run `/nucleolab demo pool_reactor` or [build your own](#blueprint). The demo is already warm. Climb the stairs on the right and right-click the blue waveform on the controller. Observe from within 12 blocks. The experiment requires 100 continuous server ticks of underwater glow with 0.98 ≤ k_eff ≤ 1.02. The physical critical point is k_eff = 1.
6. **First FE**　Stay within 12 blocks while the controller shows positive FE/t. Right-click the energy buffer to see stored FE, then press the red SCRAM button on the console. Generation stops and stored energy remains available. The two reactor experiments can finish in either order.

### Stage 2 · 07–14

Start at any of the four new demos. Right-click a machine to watch it. Inspect a finished batch before removing its output. Each supply barrel includes field notes, a Geiger counter and spare materials.

7. **Milk the column**　Run `/nucleolab demo nuclear_apps`. Open the [generator](../docs/images/medical-generator.png) and elute once the Tc-99m count reaches 100. Take the vial and watch the retained Mo-99 produce more Tc-99m. Right-click a villager or animal with the tracer for a status report.
8. **Photon treatment**　Close the [irradiator](../docs/images/gamma-irradiator.png) door to process the apple. Opening it retracts the source and pauses exposure. Check the apple away from other sources. Try wheat seeds, carrots, potatoes or beetroot seeds to obtain selected seeds.
9. **Two RTG cores**　Inspect the Pu-238 and [Sr-90 units](../docs/images/rtg-sr.png). Compare FE/t and external gamma readings. Right-click the buffers below to check stored energy.
10. **Vapor trails**　Run `/nucleolab demo cloud_chamber`. Look down through the window or use the [monitor](../docs/images/cloud-monitor.png). Look for short thick alpha tracks, thin electron tracks and a muon crossing the window. Put ice, packed ice, blue ice or a snow block immediately below the chamber. An open sky gives more muons.
11. **Positive electron**　The demo has Na-22 inside and two nearby calibration sources. Observe both charges in the same nonzero field. Right-click the coil to compare [positive](../docs/images/cloud-positive.png) and [negative](../docs/images/cloud-negative.png) polarity. The lever cuts power. For a custom build, power a horizontally adjacent coil with redstone and try Sr-90 and F-18 in turn.
12. **Gold foil**　Run `/nucleolab demo particle_lab`. The [bench](../docs/images/rutherford.png) has an alpha source and a gold ingot. Fire pulses until you see both the forward peak and a count above 90°. Compare with an empty foil slot, iron and copper.
13. **In step with RF**　Keep the [cyclotron](../docs/images/cyclotron.png) on protons, 1.0 T and the O-18 target. From 14 MHz, press +1 once and +0.05 five times. Hold the setting until an [F-18 sample](../docs/images/cyclotron-product.png) appears. Take it to the cloud chamber. A Ne-22 target yields Na-22. Switch to deuterons at 1.0 T and 7.65 MHz to turn Mo-98 or Co-59 into replenishment samples for 07 or 08.
14. **Xenon and fuel**　Run `/nucleolab demo fuel_cycle`. Either of the following observations completes this experiment.

    - **Iodine pit**　Open the warm pool on the right. Turn on the Xe lesson and wait for 100% fuel exposure. Press SCRAM. Keep watching the cyan Xe-135 curve [rise and fall](../docs/images/xenon-pit.png). The gold line shows I-135. Exchanging fuel or turning the lesson off clears the run.
    - **Three stations**　Inspect both [centrifuge](../docs/images/centrifuge.png) products. Then inspect the [rack](../docs/images/spent-fuel.png), preloaded with a hot assembly. [Waterlog the rack](../docs/images/fuel-blueprint.png) and keep a water source above it for 20 game seconds in total. Removing the water pauses cooling. Transfer the cooled assembly to the [kiln](../docs/images/vitrification.png), already stocked with glass and borax ore. Inspect the finished block for 3/3 in the notebook.
    - **Supplying your own rack**　Power a centrifuge and add uraninite ore. Craft the pellet with iron bars into an LEU fuel assembly. Carry it to a running teaching pool with Xe enabled. At 100% exposure, press SCRAM and then Exchange. One fresh assembly goes in and one hot assembly comes out. The shutdown stays latched. Cool and vitrify the discharged assembly.

### Stage 3 · 15–17

15. **Fusion gain**　Go left at station 07 or run `/nucleolab demo tokamak`. Start the loaded D–T machine at 5 T and 20 MW. Keep the [Lawson diagram](../docs/images/lawson.png) open. Watch the white point cross the gold curve and hold Q ≥ 1 for 100 ticks. Compare net FE/t with the tritium output slot. Stop, add fresh D and helium-3 cells, select [D–³He](../docs/images/helium3.png) and try 10 T and 55 MW. Compare glow, temperature and neutron readings. Field loss, cooling loss, a vacuum breach or excess beta latches a shutdown. Repair the structure, set the field, reset and restart.
16. **Read a detector**　Go right at station 07 or run `/nucleolab demo collider_lab`. Start at 15 GeV and press Collide. After the [two beams](../docs/images/beam-ring.png) meet, read the circular display and pick one of three candidates. Identify one charged track (μ or τ), one electromagnetic shower (electron or photon), one hadron jet (quark or gluon) and one missing-energy event (neutrino). The red arrow indicates a transverse momentum imbalance. A wrong answer closes the event. Fire again to continue.
17. **Find the Higgs**　Select 250 or 500 GeV. Look for two electromagnetic clusters and [a diphoton mass of 125.1 GeV](../docs/images/higgs-event.png). Identifying the Higgs completes the experiment. Continue at 500 GeV for the top quark and the full collection. Right-click the display block or open the fifth notebook tab. Select an unlocked card for its mass, charge, spin, interactions and discovery year. Collecting all 17 cards is a separate goal.

**Interpreting results**　Each nuclide has its own game time scale. The dose, thermal power, trip settings and FE conversion are teaching values. They cannot support real radiation protection or engineering decisions. The [lab suit](../docs/images/lab-suit.png) reduces only the simulated α and β channels. See [physics and sources](../docs/PHYSICS.md).

## Commands

使用命令的玩家需具有 2 级或更高权限。教学园区和八种单项演示都建在玩家前方，建议预留平整空地。遇到障碍物时，先检查提示坐标。

Run as a player with permission level 2 or higher. Face an open, level area. If placement is blocked, check the coordinates in chat.

| 命令 / Command | 作用 | Effect |
| --- | --- | --- |
| `/nucleolab classroom` | 生成[七站园区](#classroom)、补给箱和观景台 | Place the seven stations, starter chest and observation deck |
| `/nucleolab gif_park` | 生成 35×43×16 第四代六大堆展园（VHTR/MSR/SFR/LFR/GFR/SCWR 同场运行） | Place the walkable GIF Generation-IV Park running all 6 Gen-IV systems live |
| `/nucleolab fusion_park` | 生成 35×42×12 聚变大科学综合展园（MCF 3 座 + 激光 ICF + Z-箍缩 + CRAFT 夸父） | Place the walkable Fusion Science Exhibition Park (MCF + ICF + CRAFT live) |
| `/nucleolab nobel_hall` | 生成 29×19×16 诺贝尔核物理殿堂（1:1 液氢气泡室 + 1:1 超级神冈/SNO 黄金 PMT 水箱 + 19 米庞德-雷布卡引力红移塔 + 1:1 比例巡检仪） | Place the 29×19×16 Nobel Hall of Nuclear & Particle Physics |
| `/nucleolab demo bubble_chamber` | 7×7×7 真实 1:1 超导过热液氢气泡室大厅（正负电子对螺旋 + 加尔加梅勒弱中性流） | 7×7×7 True 1:1 Superconducting Liquid-H₂ Bubble Chamber |
| `/nucleolab demo super_k_tank` | 15×15×15 真实 1:1 超级神冈/SNO 黄金光电倍增管切伦科夫水箱 | 15×15×15 True 1:1 Super-Kamiokande / SNO PMT Tank |
| `/nucleolab demo pound_rebka_tower` | 7×19×7 真实 1:1 十九米庞德-雷布卡引力红移穆斯堡尔实验塔 | 7×19×7 True 1:1 19 m Pound–Rebka Gravity Tower |
| `/nucleolab nuclear_medicine_center` | 生成 27×18×9 临床核医学、中子截面与高级操纵员培训中心（1:1 7×5×9 PET/CT 机房 + SPECT + 截面多普勒实验室 + 主控室 EOP 模拟机） | Place the 27×18×9 Nuclear Medicine, Cross-Section & SRO Training Center |
| `/nucleolab demo pet_ct_suite` | 7×5×9 真实 1:1 临床飞行时间 PET/CT 断层成像机房（511 keV LYSO 环 + 螺旋 CT 机架 + 定位床） | 7×5×9 True 1:1 Clinical TOF PET/CT Imaging Suite |
| `/nucleolab frontier_spaceport` | 生成 31×20×14 航天核动力、ADS 嬗变与物理考场园区（NERVA 试车台 + Kilopower 月球堆 + ADS 嬗变堆 + 45 题考场 + 全息奖杯厅） | Place the 31×20×14 Frontier Spaceport, ADS & Quiz Hall |
| `/nucleolab demo onion_collider` | 15×15×13 真实 1:1 六层同心洋葱对撞机大厅（自动多方块校验 + 巨幅 3D 事例可视化） | 15×15×13 True 1:1 6-Layer Onion Collider Hall |
| `/nucleolab demo containment_dome` | 15×17×15 真实 1:1 双层安全壳穹顶、钢衬里、PAR 消氢、堆芯捕集器与高位 PRHR | 15×17×15 True 1:1 Double Containment Dome & Passive Safety Hall |
| `/nucleolab demo proton_gantry` | 11×11×11 真实 1:1 360° 质子治疗旋转机架钢滚筒 + 超导偏转磁铁 + 治疗床 | 11×11×11 True 1:1 360° Proton Radiotherapy Gantry |
| `/nucleolab demo juno_sphere` | 15×15×15 真实 1:1 江门 JUNO 透明有机玻璃中心球 + PMT 阵列 + 水切伦科夫否决墙 | 15×15×15 True 1:1 JUNO Acrylic Sphere & Water Veto Tank |
| `/nucleolab demo ntr_rocket` | 9×13×9 真实 1:1 NERVA/DRACO 核热火箭静态试车台 | 9×13×9 True 1:1 NERVA/DRACO Nuclear Thermal Rocket Test Stand |
| `/nucleolab demo ads_transmuter` | 9×11×9 真实 1:1 CiADS/MYRRHA 超导直线加速器 + 铅铋次临界嬗变堆 | 9×11×9 True 1:1 CiADS/MYRRHA Subcritical ADS Transmutation Hall |
| `/nucleolab demo linac_ring` | 19×6×19 真实 1:1 2 K 超导直线加速器隧道 + FODO 同步储存环 + 速调管塔 + 束流垃圾桶 | 19×6×19 True 1:1 2 K SRF LINAC Tunnel & FODO Synchrotron Ring |
| `/nucleolab demo fuel_canyon` | 15×7×13 真实 1:1 UF₆ 气体离心级联厅 + PUREX 30% TBP 脉冲萃取峡谷与铅玻璃廊道 | 15×7×13 True 1:1 UF₆ Centrifuge Cascade & PUREX Extraction Canyon |
| `/nucleolab demo csns_hall` | 15×8×15 真实 1:1 CSNS 散裂中子源钨靶站堡垒 + 20 K 液氢冷中子源 + 多路 TOF 束线 | 15×8×15 True 1:1 CSNS Spallation Monolith & Radial TOF Beamlines |
| `/nucleolab demo ssrf_ring` | 17×7×17 真实 1:1 SSRF/HEPS 波荡器同步辐射储存环 + 铅玻璃布拉格光学实验棚 | 17×7×17 True 1:1 SSRF/HEPS Undulator Storage Ring & Bragg Hutch |
| `/nucleolab demo metrology_hall` | 17×8×13 真实 1:1 ISO 8529 低散射高架中子计量大厅 + 1 米锰浴池库 + ISO 4037 导轨 | 17×8×13 True 1:1 ISO 8529 Low-Scatter Neutron Hall & 1 m MnSO₄ Vault |
| `/nucleolab nuclear_city` | 生成 31×20×8 终极核科学城（闭合燃料循环 PUREX + 双层安全壳 + dpa PIE 热室 + IAEA 核取证 + 测年/天体 + 航天 SEE/双束 NDT） | Place the 31×20×8 Ultimate Nuclear Science City (Closed Fuel Cycle, Containment, PIE, Forensics, Dating/Astro & SEE/NDT) |
| `/nucleolab megascience_park` | 生成 29×20×8 五大非聚变大科学装置园区（CSNS 散裂中子源 + SSRF/XFEL 光源 + 1:1 六层洋葱对撞大厅 + JUNO/PandaX 深地实验室 + LHAASO/HIAF） | Place the 29×20×8 Five Non-Fusion Megascience Facilities Park |
| `/nucleolab accelerator_isotope_center` | 生成 27×18×7 大型加速器、双路线同位素生产与核医学放疗中心 | Place the 27×18×7 Accelerator, Isotope Production & Hadron Clinic Center |
| `/nucleolab metrology_institute` | 生成 25×18×7 国家电离辐射计量基准院（剂量 FAIC/水热计/水体模 + 活度 4π/TDCR/井型/TCS + 中子锰浴池/影锥/镉比） | Place the 25×18×7 National Ionizing Radiation Metrology Institute |
| `/nucleolab advanced_lab` | 生成 23×18×6 三翼现代探测、个人剂量与上游表征实验室（12N 锗区熔/光电/C-V 表征 + CZT/LaBr₃/SDD/TLD-OSL + 回旋加速器联动 2D MWPC/GEM） | Place the 23×18×6 3-Wing Modern Detector, Dosimetry & Upstream Metrology Lab |
| `/nucleolab ic_campus` | 生成 23×22×13 核电主控室与综合核测仪控园区（运行中 7×11×7 压水堆直连 SCADA/RPS/PID/ARM + 中子/`Au-198`/HPGe + 3 台 NIM 机箱） | Place the 23×22×13 Main Control Room & Nuclear Diagnostics Campus |
| `/nucleolab detector_park` | 生成 25×20×7 三代辐射探测器科普展厅（左翼气体厅 + 后厅闪烁体单晶线 + 右后方半导体 SBD/PIN/CVD 展区 + 右翼 NaI vs 77 K HPGe 同台对比） | Place the walkable 13/13 Detector Park (Gas Hall + Scintillation Foundry + Semiconductor SBD/PIN/CVD Vault + NaI vs 77 K HPGe) |
| `/nucleolab demo detector_lab` | 生成闪烁体单晶洁净实验室（布里奇曼/提拉炉 + 聚合/抛光/手套箱 + 3×3×3 铅室 MCA + 对比故障探头） | Place the Scintillation Crystal Cleanroom & 3×3×3 Lead Castle MCA lab with diagnostic probes |
| `/nucleolab demo shielding_lab` | 前方第 4 至 6 格，宽 12 格，左侧有木桶 | Three labeled lanes and a supply barrel, 12 blocks wide and 4–6 blocks ahead |
| `/nucleolab demo pool_reactor` | 前方预留 5×6 格，净高 4 格 | Warm 3×3 pool, stairs and working FE loop in a 5×6 clearing with four blocks of headroom |
| `/nucleolab demo nuclear_apps` | 发生器、辐照装置、两台温差发电机 | Loaded generator, irradiator and two RTGs |
| `/nucleolab demo cloud_chamber` | 蓝冰、云室、红石线圈和两种校准源 | Blue ice, chamber, powered coil and two calibration sources |
| `/nucleolab demo particle_lab` | 加速器、充电储能箱和散射台 | Cyclotron, charged buffer and scattering bench |
| `/nucleolab demo fuel_cycle` | 预留 13 格宽、6 格深的空地，沿台阶上池顶 | Three fuel stations, a separate warm pool and supplies |
| `/nucleolab demo tokamak` | 带冷却、预充电和燃料的托卡马克 | Cooled, charged D–T machine and a barrel with alternative fuel |
| `/nucleolab demo collider_lab` | 已充电的微型对撞机、展示墙和补给桶 | Powered micro ring, Standard Model display and supplies |
| `/nucleolab demo pwr_plant` | 预留 42×29×24 平地：巨型压水堆、5×5×15 汽轮机与 15×21×15 冷却塔 | Monumental PWR station, 5×5×15 turbine & 15×21×15 hyperbolic cooling tower |
| `/nucleolab demo bwr_plant` | 直接循环沸水堆、5×5×15 汽轮机（含 N-16 γ）与 15×21×15 冷却塔 | Direct-cycle BWR station with live N-16 turbine gamma & cooling tower |
| `/nucleolab demo msr_plant` | 钍基熔盐堆、3×3 冷冻塞、7×4×7 地下排盐厅、汽轮机与冷却塔 | Thorium MSR with underground 7×4×7 freeze-plug drain hall, turbine & tower |
| `/nucleolab demo sfr_plant` | 快谱钠冷快堆、中间钠热交换器、蒸汽发生器、汽轮机与冷却塔 | Fast-spectrum 3-loop SFR breeder with IHX, SG, turbine & cooling tower |
| `/nucleolab demo phwr_plant` | 重水堆 CANDU、天然铀、在线换料机、5×5×15 汽轮机与冷却塔 | Heavy-water CANDU natural-U plant with full-power online refueler |
| `/nucleolab demo vhtr_plant` | 超高温气冷堆 TRISO 球床、高温制氢重整塔、汽轮机与冷却塔 | HTGR/VHTR pebble bed with >950 K process heat hydrogen reformer |
| `/nucleolab demo rbmk_plant` | RBMK 石墨水冷正空泡教学堆、汽轮机与冷却塔 | RBMK positive-void interlock safety teaching station |
| `/nucleolab demo lfr_plant` | 铅冷快堆、防凝固电伴热、直接两回路蒸汽发生器、汽轮机与冷却塔 | Lead-Bismuth fast breeder with freeze heater & direct 2-loop SG |
| `/nucleolab demo gfr_plant` | 气冷快堆、高温制氢重整塔、蒸汽发生器、汽轮机与冷却塔 | Gas-Cooled fast breeder combining Pu-239 breeding & helium process heat |
| `/nucleolab demo scwr_plant` | 超临界水冷堆（25 MPa 稳压器、无蒸汽发生器直驱汽轮机）与冷却塔 | 25 MPa Supercritical Water direct-cycle high-efficiency station |
| `/nucleolab demo naval_reactor` | 紧凑型 5×7×5 舰船核动力舱与 5×5×11 推进汽轮机 | Compact 5×7×5 naval propulsion PWR compartment & 5×5×11 turbine |
| `/nucleolab demo magnox_plant` | 9×13×9 英式 $\text{CO}_2$ 气冷石墨堆（Magnox/AGR）、在线换料机、5×5×15 汽轮机与 15×21×15 冷却塔 | Monumental 9×13×9 $\text{CO}_2$ Magnox/AGR graphite station with online refueler |
| `/nucleolab demo smr_plant` | 5×13×5 一体化 SMR（内置蒸汽发生器/稳压器、零外部主管道）、5×5×11 汽轮机与冷却塔 | Slender 5×13×5 Integral SMR (internal SG/pressurizer, passive circulation) |
| `/nucleolab demo production_reactor` | 9×11×9 厚包层专用钚/同位素生产堆（无汽轮机直排冷却塔 + 核素分析仪） | Monumental 9×11×9 Plutonium/Isotope Production Pile dumping heat to cooling tower |
| `/nucleolab demo iter_tokamak` | 15×11×15 超导燃烧托卡马克（ITER/BEST/HL-3，D–T $Q_{\text{plasma}}\ge 5$） | 15×11×15 Superconducting Burning-Plasma Tokamak (ITER/BEST/HL-3) |
| `/nucleolab demo east_tokamak` | 15×11×15 全超导长脉冲 H 模托卡马克（EAST/KSTAR，1000 s+ D–D 稳态） | 15×11×15 Long-Pulse Steady H-Mode Tokamak (EAST/KSTAR) |
| `/nucleolab demo sparc_tokamak` | 9×7×9 高温超导紧凑高场托卡马克（SPARC 12 T REBCO） | 9×7×9 Compact 12 T HTS REBCO High-Field Tokamak (SPARC) |
| `/nucleolab demo jtext_tokamak` | 11×7×11 常规铜线圈脉冲托卡马克（J-TEXT 免低温焦耳脉冲） | 11×7×11 Cryo-Free Copper-Coil Pulsed Tokamak (J-TEXT) |
| `/nucleolab demo stellarator_w7x` | 15×9×15 五周期三维扭曲仿星器（W7-X/LHD，零电流无破裂） | 15×9×15 5-Fold Twisted Stellarator (W7-X/LHD, Ip=0 disruption-free) |
| `/nucleolab demo spherical_tokamak` | 11×9×11 苹果核高 $\beta$ 球形托卡马克（NSTX-U/MAST-U，$\beta>14\%$） | 11×9×11 Cored-Apple High-Beta Spherical Tokamak (NSTX-U/MAST-U) |
| `/nucleolab demo rfp_ktx` | 13×5×13 纤薄铜环反场箍缩（KTX/RFX，边界反场 $F<0$） | 13×5×13 Slim Copper Reversed-Field Pinch (KTX/RFX, edge reversal F<0) |
| `/nucleolab demo magnetic_mirror` | 7×7×15 开放式串级磁镜（GDT/WHAM，可调磁镜比与损失锥） | 7×7×15 Open Linear Tandem Magnetic Mirror (GDT/WHAM) |
| `/nucleolab demo laser_icf_nif` | 11×11×11 10 米激光惯性约束靶室球壳（NIF/神光，金黑腔靶点火 vs 壁插增益） | 11×11×11 10m Laser ICF Sphere (NIF/SG-III, Hohlraum Q_target vs Q_wall) |
| `/nucleolab demo z_pinch` | 13×7×13 放射状 Z-箍缩脉冲功率圆盘（Sandia Z，24 MA → 91.7 MBar） | 13×7×13 Radial Sandia Z-Pinch Deck (24 MA -> 91.7 MBar magnetic pinch) |
| `/nucleolab demo craft_platform` | 15×9×13 CRAFT 夸父聚变工程研究大厅（磁体/偏滤器/包层三合一验证，不聚变点火） | 15×9×13 CRAFT Engineering Qualification Hall (non-burning testbed) |
| `/nucleolab discovery unlock_all` | 解锁全部 58 核素、88 实验、55 项原版成就、17 粒子、13 裂变堆、10/10 聚变与 22/22 五大谱系辐射探测器图谱 | Grant all 58 nuclides, 88 experiments, 55 achievements, 17 particles, 13 fission, 10/10 fusion & 22/22 detectors |
| `/nucleolab discovery reset` | 清空自己的手札、展示墙和堆型图谱进度，保留物品和配方 | Clear notebook, wall, and Reactor Atlas progress. Keep items and recipes |

重置会在游戏的进度页保留手札入口和 17 个未完成的目标。重置前收起盖革计数器并离开运行中的实验区，否则可能立即重新获得进度。

The Advancements tab stays visible with 17 empty goals after a reset. Put away the Geiger counter and leave active experiments first, or you may immediately earn progress again.

## Crafting

在主世界新生成的区块中寻找三种矿石。下表是矿脉起点的三角分布范围，矿脉边缘可能超出范围。

Look in newly generated Overworld chunks. The triangular ranges below apply to vein origins. Individual blocks may extend beyond them.

| 矿石 / Ore | Y | 最低工具 / Minimum pickaxe |
| --- | --- | --- |
| 晶质铀矿石 / Uraninite | −56 … 16 | 铁 / Iron |
| 方铅矿石 / Galena | −32 … 64 | 石 / Stone |
| 硼砂矿石 / Borax | 0 … 96 | 石 / Stone |

以下为无序配方。完整清单见[配方生成器](../src/main/java/com/nucleolab/data/LabRecipes.java)。样品原料用于选择教学实例。

These recipes are shapeless. See the [recipe provider](../src/main/java/com/nucleolab/data/LabRecipes.java) for the complete list. Sample ingredients select examples for the lesson.

| 产物 / Result | 原料 | Ingredients |
| --- | --- | --- |
| 盖革计数器 / Geiger counter | 红石粉、铜锭、玻璃、铁锭 | Redstone dust, copper ingot, glass, iron ingot |
| 个人剂量计 / Dosimeter | 红石粉、纸、铁粒 | Redstone dust, paper, iron nugget |
| 校准源 / Calibration source | 铜锭、红石粉、染料（黄 α、蓝 β、紫 γ） | Copper ingot, redstone dust, dye (yellow α, blue β, purple γ) |
| 铅块 ×2 / Lead blocks ×2 | 方铅矿石、煤炭 | Galena ore, coal |
| 核素分析仪 / Analyzer | 盖革计数器、铁锭、紫水晶碎片、玻璃 | Geiger counter, iron ingot, amethyst shard, glass |
| K-40 | 玻璃瓶、马铃薯、硼砂矿石 | Glass bottle, potato, borax ore |
| U-238 / U-235 / Th-232 | 玻璃瓶、晶质铀矿石，分别加纸、红石粉或硼砂矿石 | Glass bottle and uraninite ore plus paper, redstone dust or borax ore, respectively |

### 实验设备 / Lab machines

回旋加速器、气体离心机和玻璃固化炉可以从相邻储能箱取电。先用温差发电机或发电回路给储能箱充电。演示区的这三台机器自带已充电的储能箱。以下合成仅适用于游戏。

The cyclotron, centrifuge and kiln draw FE from adjacent buffers. Charge a buffer with an RTG or a turbine first. Demos supply precharged buffers for these machines. The following are game recipes.

| 产物 / Result | 原料 | Ingredients |
| --- | --- | --- |
| 铅玻璃 ×4 / Lead glass ×4 | 铅块、玻璃 ×4 | Lead block, 4 glass |
| 医用同位素发生器 / Medical generator | 铅玻璃、玻璃瓶、漏斗、铁锭 | Lead glass, glass bottle, hopper, iron ingot |
| γ 辐照装置 / Irradiator | 铅块、铅玻璃、铁门、红石比较器 | Lead block, lead glass, iron door, comparator |
| 温差发电机 / RTG | 铅块、铜块、红石粉、铁栏杆 | Lead block, copper block, redstone dust, iron bars |
| Pu-238 / Sr-90 热源芯 / Cartridges | α 校准源、铅块、紫水晶碎片 / β 校准源、铅块、下界石英 | Alpha source, lead block, amethyst shard / beta source, lead block, nether quartz |
| 储能箱 / Energy buffer | 红石块、铜锭、铁锭 | Redstone block, copper ingot, iron ingot |
| 干冰云室 / Chamber | 遮光玻璃、黑色羊毛、铁锭、灯笼 | Tinted glass, black wool, iron ingot, lantern |
| 电磁线圈 / Coil | 铜锭 ×2、铁块、红石粉 | 2 copper ingots, iron block, redstone dust |
| 回旋加速器 / Cyclotron | 线圈 ×2、储能箱、红石比较器、铜块 | 2 coils, buffer, comparator, copper block |
| O-18 / Ne-22 / Mo-98 / Co-59 | 铁粒、玻璃，依次配雪球、荧石粉、紫水晶碎片或青金石 | Iron nugget and glass with a snowball, glowstone dust, amethyst shard or lapis lazuli respectively |
| 卢瑟福散射实验台 / Rutherford bench | 望远镜、铁锭、玻璃、红石粉 | Spyglass, iron ingot, glass, redstone dust |
| 气体离心机 / Centrifuge | 蒸汽轮机、铁块、红石比较器、红石粉 | Steam turbine, iron block, comparator, redstone dust |
| 低浓铀燃料组件 / LEU assembly | 浓缩铀芯块、铁栏杆。第一阶段的配方仍可用 | Enriched pellet, iron bars. The Stage 1 recipe also works |
| 贫铀屏蔽块 / Heavy shield | 贫铀锭 ×2、铁栏杆 | 2 depleted ingots, iron bars |
| U-238 | 贫铀锭、玻璃瓶 | Depleted ingot, glass bottle |
| 乏燃料冷却架 / Rack | 铅块、铁栏杆 ×2、桶 | Lead block, 2 iron bars, bucket |
| 玻璃固化炉 / Kiln | 高炉、铅玻璃、铜块、红石比较器 | Blast furnace, lead glass, copper block, comparator |
| 托卡马克控制器 / Tokamak controller | 储能箱、紫水晶碎片、红石比较器、铅玻璃 | Buffer, amethyst shard, comparator, lead glass |
| 超导线圈 ×4 / Superconducting coils ×4 | 电磁线圈、浮冰、金锭 | Electromagnet coil, packed ice, gold ingot |
| 锂增殖包层 ×4 / Tritium blankets ×4 | 铜锭、红砖、硼砂矿石、铁栏杆 | Copper ingot, brick, borax ore, iron bars |
| 真空室观察窗 ×4 / Vessel windows ×4 | 铅玻璃、铁栏杆、下界石英 | Lead glass, iron bars, nether quartz |
| 氘燃料盒 ×4 / D cells ×4 | 玻璃瓶、雪球、淡蓝色染料 | Glass bottle, snowball, light blue dye |
| 氚燃料盒 ×2 / T cells ×2 | 玻璃瓶、黏液球、品红色染料 | Glass bottle, slimeball, magenta dye |
| 氦-3 燃料盒 ×2 / He-3 cells ×2 | 玻璃瓶、末地石、青色染料 | Glass bottle, end stone, cyan dye |
| 微型对撞机控制器 / Collider controller | 储能箱、电磁线圈、红石比较器、下界石英 | Buffer, electromagnet coil, comparator, nether quartz |
| 束流管道 ×6 / Beam pipes ×6 | 铜锭、铁栏杆、遮光玻璃 | Copper ingot, iron bars, tinted glass |
| 探测室 / Detector | 侦测器、紫水晶碎片、金锭、铅玻璃 | Observer, amethyst shard, gold ingot, lead glass |
| 标准模型展示墙 / Standard Model display | 画、荧光墨囊、书、铜锭 | Painting, glow ink sac, book, copper ingot |

## Blueprint

**俯视，图上方为前沿。** 从左到右逐层搭建。发电回路与水面同高。

**Top view, front rim at the top.** Build left to right. The power loop sits at water level.

```text
  1  Base      2  Core      3  Pool + power
                              .HTB
     ===          #G#         #P#
     ===          GFG         #~#
     ===          #C#         ###
```

| 图例 / Key | 方块 | Blocks |
| --- | --- | --- |
| `=` · `#` | 堆芯格架 ×9，池壁 ×11 | 9 core grids, 11 pool walls |
| `G` · `F` · `C` | 石墨慢化剂 ×3，燃料组件 ×1，控制棒组件 ×1 | 3 graphite moderators, 1 fuel assembly, 1 control rod assembly |
| `P` · `~` · `.` | 控制器朝外，中央放静止水，点号留空 | Outward-facing controller, still water in the center, empty space at the dot |
| `H` · `T` · `B` | 换热器、蒸汽轮机、储能箱各 1 个 | 1 heat exchanger, 1 steam turbine, 1 energy buffer |

站在前沿外侧，面向池内放置控制器。水面正上方留空。用第二桶水右击换热器，注入 1,000 mB 循环水。保持联锁开启，从 100% 开始每次提棒 5 个百分点，直至插入深度为 5%，然后等待蓝光。若 FE/t 为零，检查回路是否相邻、是否已注水、汽轮机和储能箱是否已存满。结构损坏或失水时先修复，再按“全插棒复位”。

Stand outside the front rim facing into the pool when placing the controller. Keep the space directly over the water clear. Right-click the exchanger with a second water bucket to add 1,000 mB to the closed loop. Keep the interlock on. Starting at 100%, click **− Rods** in five-point steps to 5% insertion and wait for the glow. If FE/t stays at zero, check adjacent connections, water in the exchanger and free storage in the turbine and buffer. After loss of cover or structural damage, repair the pool before using **Reset with rods in**.

### 两座环形装置 / Both rings

手札第 9–11 张图从下到上画出 5×3×5 托卡马克，第 12 张图是单层 3×3 对撞机。两台控制器都朝外，下方各放已充电储能箱。`.` 留空，尤其要保持真空室内八格无障碍。线圈要接触冰、浮冰或蓝冰。

Notebook plans 9–11 show the 5×3×5 tokamak from bottom to top. Plan 12 shows the single-layer 3×3 collider. Face both controllers outwards and put a charged buffer below each one. Leave dots open, especially the eight vacuum cells. Each coil needs ice, packed ice or blue ice on an adjacent face.

```text
  Base      Ring      Roof      Collider
  IC+CI     CWPWC     .BWB.       |P|
  CBBBC     W...W     BWWWB       |.|
  BBIBB     W.C.W     WWWWW       |D|
  CBBBC     W...W     BWWWB
  ICBCI     CWWWC     .BWB.
```

`P` 控制器 / controller · `+` 储能箱 / buffer · `I` 冰 / ice · `C` 超导线圈 / superconducting coil · `B` 锂增殖包层 / blanket · `W` 观察窗 / window · `|` 束流管道 / pipe · `D` 探测室 / detector

| 质心能量 √s / GeV | 0.1 | 2 | 15 | 100 | 250 | 500 |
| --- | --- | --- | --- | --- | --- | --- |
| 每次对撞耗能 / FE per shot | 40 | 80 | 160 | 320 | 500 | 800 |

每个能档独立轮换题目。在新对撞机上选择 500 GeV，第一轮 17 题恰好覆盖整面墙。卡片的质量来自 PDG 2024。希格斯卡片标示 125.20 GeV/c²，合成事例使用 125.1 GeV 的重建值。聚变 Q 比较聚变功率和辅助加热功率，游戏净 FE 与现实电站效率无关。

Each tier cycles independently. At 500 GeV a fresh machine presents all 17 species in its first 17 events. Cards use PDG 2024 masses. The Higgs card quotes 125.20 GeV/c² and the synthetic exercise reconstructs 125.1 GeV. Q compares fusion power with auxiliary heating. Game FE cannot predict a plant’s electrical efficiency. See [model assumptions and references](../docs/PHYSICS.md).

## Build

使用 JDK 21 和仓库中的 Gradle 8.14.3 Wrapper。首次构建需要下载依赖。只有重新生成像素画时需要 Python 3。

Use JDK 21 with the included Gradle 8.14.3 wrapper. The first build downloads dependencies. Python 3 is needed only to regenerate pixel art.

```sh
python tools/generate_textures.py
python tools/generate_sounds.py  # Optional asset regeneration with numpy, cffi, SoundFile 0.13.1 and libsndfile 1.2.2
./gradlew runData
./gradlew test
./gradlew runGameTestServer
./gradlew build
```

完整清理验证与客户端预览可分别运行下列命令。

Run the clean verification and interactive client separately.

```sh
./gradlew clean runData test runGameTestServer build
./gradlew runClient
```

构建结果为 `build/libs/nucleolab-21.0.0.jar`。在已缓存依赖的机器上解压独立源码包后，可在项目根目录运行下列命令重建。

The release artifact is `build/libs/nucleolab-21.0.0.jar`. To rebuild from the standalone source ZIP, unpack it and run the following from its root with dependencies, assets and the Gradle distribution cached.

```sh
python tools/generate_textures.py
./gradlew --offline clean runData test runGameTestServer build
```

## License

Copyright (c) 2026 NucleoLab Contributors

本模组使用 [MIT 许可证](../LICENSE)。发布 JAR 内含 `META-INF/LICENSE`。Minecraft 和 NeoForge 各自沿用原有许可。

NucleoLab is available under the [MIT License](../LICENSE). The JAR includes the notice in `META-INF/LICENSE`. Minecraft and NeoForge retain their own terms.

[开发说明 / Development](../docs/DEVELOPMENT.md) · [物理模型 / Physics](../docs/PHYSICS.md) · [验证记录 / Verification](../PROGRESS.md) · [阶段计划 / Roadmap](../docs/PLAN.md)
