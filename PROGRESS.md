# NucleoLab / 核理视界 — Progress

**27.14.0 · MIT · [WP-255](#wp-255) · local QA, unpublished** · 372 JUnit tests · 533 GameTests · 7,914 bilingual keys · 80 machine processes · 176 optional recipes

<a id="wp-255"></a>
## WP-255 · 27.14.0 补充验收 / Follow-up verification

* [本地验收记录和覆盖范围](docs/QA-27.14.0.md) · 修复建造师治愈后履历丢失、异常病历及剂量读档、药瓶标签读档后物品比较失败。保留原 27.14.0 制品，未发布。
* Infection and curing preserve the engineer's record and supervisor. Invalid readings no longer poison other fields. Checked vials retain stack identity across save and reload.
* Offline Gradle ran data generation, 372 JUnit tests, 533 GameTests and the build. A separate server loaded the packaged JAR and passed all 533 GameTests.

<a id="wp-254"></a>
## WP-254 · 雪地、虚空和熔岩上的蓝图 / Blueprints in snow, void and lava

* [27.14.0](docs/RELEASE-27.14.0.md) A brighter edge separates a control panel from the End sky. A dark inner line keeps the next part visible against snow, even beside a misplaced block.

<a id="wp-253"></a>
## WP-253 · 施工清单、拆除与设备混音 / Construction, dismantling and sound

* [27.13.0](docs/RELEASE-27.13.0.md) Every drawing now checks its bill and final balance in four orientations. A bank of transformers can no longer occupy every continuous plant voice.

<a id="wp-252"></a>
## WP-252 · 长期模拟、存档回读与体征同步 / Long runs, recovery and monitor traffic

* [27.12.0](docs/RELEASE-27.12.0.md) Fixed-size inventories retain their slot layout when older saves omit the size. A malformed team entry no longer prevents the next one from loading. An unknown access policy falls back to private.

<a id="wp-251"></a>
## WP-251 · 跨维度测井与设备菜单 / Survey bounds and menu lifetime

* [27.11.0](docs/RELEASE-27.11.0.md) A log belongs to one operator, one level and one rig. Climate controls also check the viewer, and a dead or removed player loses access to shared machine menus.

<a id="wp-250"></a>
## WP-250 · 新手施工节奏与跨代存档 / Starter construction and save migration

* [27.10.0](docs/RELEASE-27.10.0.md) A small supply now keeps an apprentice moving sooner. Training requirements, upper power tiers and safety stops are unchanged.

<a id="wp-249"></a>
## WP-249 · 仪器权限与联机读数 / Instrument access and telemetry

* [27.9.0](docs/RELEASE-27.9.0.md) A reference head now checks the desk's permissions before moving a sample. Machine sections inherit the controller's access policy and resist fluid replacement. Field panels build their faces on first use in the current resource generation.

<a id="wp-248"></a>
## WP-248 · Clear instruments / 看清仪表

* [27.8.0](docs/RELEASE-27.8.0.md) separates the drill output from backpack slots, keeps atlas cards on screen and pauses advancement banners while a lab screen is open. Live HUD panels share the space below boss bars. Instrument values use the same precision in both languages. An empty area monitor only reports the local field.
* Span bounds govern distant wires. The orbital display uses independent animation phases. Holograms skip hidden faces of solid cubes. One-shot machine audio keeps the originating volume and pitch.
* The old station's near-64 FPS cadence is reproducible on the test PC with coarse timer waits and an 80 FPS cap. The QA observer can change its own process policy. The mod does not touch it or the player's frame settings.

<a id="wp-247"></a>
## WP-247 · Instruments in the field / 从台架到矿洞

* [27.7.0](docs/RELEASE-27.7.0.md) adds bilingual operating notes to process lookup for 184 instrument blocks. Slot examples, construction materials and actual server recipes have separate labels.
* Inspect local storage, the analyzer, heat transfer, individual reactor parts and linked science hardware. Keep tablet counts private and distinguish visible lab benches from active machines.
* Display germanium and badge measurements above 32,000 without clipping. Show quantity-specific units on stored data cards.
* Take a calibrated detector into the field. Bring flight germanium back for a four-point measurement, assemble fuel columns from recovered pellets, and compare a therapy reference with a legitimate scan.
* Display paper originals without issuing fresh archive credits or medals. The museum drawing and previous exhibit IDs are unchanged. The QA archive includes the in-world probe and input tables for [the offline audit](tools/usage_survey.py).

<a id="wp-246"></a>
## WP-246 · Across the river / 把电送过河

* [27.6.0](docs/RELEASE-27.6.0.md) lets engineers step off instrument rims and route around machine stacks, suspended frames and wiring. Added three walking regressions.
* Handle the carbon meter before equipment menus, including the upper half of a cannon. Cover competing menus and a visitor lock. Pass fresh turbine output over a short straight trunk to a complete transformer. Tests remove and restore a segment at three different power stations.
* Separate the provenance of residual transmission stock from the live supply timer. A positive main-grid payment can renew service after an outage, while a pool, anonymous storage or a load alone cannot.
* Change only the new MSR demonstration preset. Verify a complete processing batch, a long run, the automatic drain and the manual drain.

<a id="wp-245"></a>
## WP-245 · First light / 第一支火把

* Escort follow-up. A supervisor carrying the matching work order can keep walking past one minute. The original timeout still ends an interrupted escort without dismissing the engineer. Added a regression for active supervision, a different board, excessive distance and expiry. If a passenger cannot board, return the driver to the original position. Both vehicles have cooldown and retry coverage.

* [27.5.0](docs/RELEASE-27.5.0.md) adds eight field recipes and four extra compass targets. Protect inventory blocks during construction and share the ground-cover rule across previews and installation.
* Restore vanilla torch silhouettes and selection, let mine air pass lit fixtures, fit notebook tabs to rendered widths and fix the meter handling at school.
* Natural survival trials used two clients on seed 42 and a separate forest start on 43. The QA report distinguishes supplies between stages from actions performed by players.

<a id="wp-244"></a>
## WP-244 · 27.4.0 · 同一间实验室 / One laboratory

- 学校、问答、实验分项、核素、演练、展品、诊疗和施工写入个人与团队记录。旧存档按成员进入服务器时导入。领取、个人连胜、临床追溯和工程师履历仍各自保存。
- 维修单与首建分离。村庄检查实际供暖来源、居民防护距与逾期会诊。加上工艺热、在线靶材、回收、计量复核和五组展区收益。
- Separate private claims from shared research. Add origin-aware repairs, grid and care checks, industrial specialties and productive museum exhibits. No new dimension or required library.
- [操作与升级 / Play and upgrade](docs/RELEASE-27.4.0.md) · [模型 / Models](docs/PHYSICS.md)

<a id="wp-243"></a>
## WP-243 · 27.3.0 · 星海核舟 / Asteria

- 新增星海核舟及高空、末地两处选址。总师施工炮安装 5,883 份材料。20 格半径的环廊、透明穹顶、对接泊位、双面散热翼与热管舱共用可检修的四向图纸。
- Five data-driven jobs connect orbital observations, crystal growth, museum displays and working detector chains. A time-resolved six-head gamma survey and an independent charged track can be replayed from the original chart by a read-only visitor.
- 主控按热平衡和氙耗结算。停电时仍可散热，缺区块时整机休眠。保留旧探头和杜瓦结构，航天探头可在原机上复测。新增两种随站演练，真实故障优先。
- [玩法与升级 / Release notes](docs/RELEASE-27.3.0.md) · [物理模型 / Model notes](docs/PHYSICS.md)

<a id="wp-242"></a>
## WP-242 · 27.2.0 · 飞秒之光 / Inside the pulse

- 3 级总师建造 SHINE 教学束线。两侧开放的九单元铌腔、48 米磁段、泵浦探测仪和分片探测屏共享四朝向图纸。主控对 163 个运行位置做联锁，休眠保留进度，缺件须复位。
- New pure Java resonance, gain, brightness and pump–probe kernels. Three acquisitions produce replayable films. GMP target maps, screened sleeves and superconducting tape return the results to working equipment. The legacy three pharmacy slots retain their indices.
- 内置工序增加四条，成就标识、存档和已有装置保持兼容。保留既有 SSRF 和 HEPS 玩法。
- [玩法与升级 / Release notes](docs/RELEASE-27.2.0.md) · [物理模型 / Model notes](docs/PHYSICS.md)

<a id="wp-241"></a>
## WP-241 · 27.1.0 · 纵深防御与荣光殿堂 / A hall of discovery

- 在运主控和既有 EOP 演练台可打开五种独立演练。实时读取机组和已绑定的熔盐罐，结算个人最高分与工地建造师的演练履历。Two players at the same site have separate decisions, charts and scores.
- 科学荣誉馆含 17 个粒子壁龛、8 座展柜和 1 座可换展的星轨投影台。教具、旧藏和当次测量分开标注。A 230th holographic drawing lets crews build the empty rotunda. An archival plate or eight credits makes a display copy. Medals remain unique physical objects.
- 新增展具两种、工序六条、成就三项。覆盖四朝向外形、破拆归还、权限中途变更、旧收藏、实机测量归属与重复领奖。The S grade is local to the game. All three museum options default to on.
- [玩法与升级 / Release notes](docs/RELEASE-27.1.0.md) · [物理模型 / Model notes](docs/PHYSICS.md)

<a id="wp-240"></a>
## WP-240 · 27.0.0 · 核工匠心 / The construction crew

- 建造师通过绘图台入职，按独立竣工、工程难度和连续安全记录晋升。首批工具可手造，41 类精密套件执行现场安装规则。Three engineer grades, a craftable field kit and individual commissioning records preserve the use of existing installations.
- 229 张全息图支持分段装配、缺件提示、物料和电量结算。新合成的巡迹号与澄海号需要总装，旧载具和回收品保留使用方式。The cannon checks protected blocks, people and unloaded chunks. Each paid assembly is checked again before stock is debited.
- 地面施工联动避险、校医会诊、显像治疗与康复返岗。巡迹号和澄海号支持工程师副驾。靠岸时依次尝试空闲的安全落脚点，驾驶员占住第一格时，建造师可从旁边下船。Parked vehicle parts and the elevated ram affect walking routes. Dismount checks include liquid, support and portal tiles.
- 修正临床放行后的障碍绕行和路边候车，统一核素混合物求和次序。Sorted nuclide IDs keep the fractional RTG accumulator reproducible between JVMs.
- 主世界可达性测试同时导出每项物品的一条获取路线，列出校准和晋级条件。The test writes a constructive route for all 594 items, each process and each installed precision kit to `build/reports/survival-routes.tsv`.
- [玩法与升级 / Release notes](docs/RELEASE-27.0.0.md) · [物理模型 / Model notes](docs/PHYSICS.md)

**26.6.0 · MIT · [WP-239](#wp-239)** · 317 JUnit tests · 449 GameTests · 6,836 bilingual keys · 63 machine processes · 176 optional recipes

<a id="wp-239"></a>
## WP-239 · 26.6.0 · 澄海号与深海光学阵列 / Sounder and the deep-sea observatory

- 双座科考艇复用驾驶信道、团队权限和储能抽屉，加入艇艏扫掠、受保护浮冰、停艇绞车、短时水下灯与近距定位。Two seats share one authoritative helm, a limited fuel reserve and a removable drawer.
- 三线布阵要求实际水柱、带原始批号的微电池、几何间距与连接权限。探测线、锚座、电池、记录、采样区块分别核算。The optical array checks real water columns, powered lines, geometry and team policies. No offline catch-up.
- 增加 4 项成就，两种数据包加工和可选的材料转化。以同一条分离塔产物路径进入旧版核药靶站。Four advancements, two data-driven processes and new downstream crafting alternatives reach the existing isotope target station.
- 修复搁浅待机取电、下艇落点和水下供电指示，平滑变电站循环声的接缝。Regression coverage includes stranding, disembarkation, paired controls, protection, power indication and exactly-once recovery.
- [玩法与升级 / Release notes](docs/RELEASE-26.6.0.md) · [物理模型 / Model notes](docs/PHYSICS.md)

**26.5.0 · MIT · [WP-238](#wp-238)** · 312 JUnit tests · 436 GameTests · 6,755 bilingual keys · 61 machine processes · 176 optional recipes

<a id="wp-238"></a>
## WP-238 · 26.5.0 · 转动的机房与可听的事件 / Inside a running plant

- Tie motion to paid work, shaft speed and heat rejection. Stop the drive, plume and load sound on plant disconnect. Keep event envelopes on server time and isolate sound and geometry from dedicated servers.
- Show all three collider channels, four bubble signatures and measured cloud samples in 3D. Protect the frame budget across repeated passes. Expose motion, hologram and per-source gain controls.
- Synthesize eleven original mono effects offline. Check Vorbis framing and subtitles, shaft integration, count statistics, fan and drum gating, replay, expiry and disconnect.
- [玩法与升级 / Release notes](docs/RELEASE-26.5.0.md) · [物理模型 / Model notes](docs/PHYSICS.md)

**26.4.0 · MIT · [WP-237](#wp-237)** · 305 JUnit tests · 430 GameTests · 6,753 bilingual keys · 61 machine processes · 176 optional recipes

<a id="wp-237"></a>
## WP-237 · 26.4.0 · 巡迹号驶向浮岛 / Pathfinder among the islands

- 手札、演示和验收共用一份四向穹顶图。储能抽屉供灯、改装和测点接收，机组按余量与散热面结算。跨区块休眠不补发。
- 四件改装件可拆回。移动、遮挡、装拆、双座防护、岩芯和回传都由专服裁决。下界与末地的实物藏品可携回主世界。
- Added a gray-body heat model and a finite island supply. Projected construction, powered service, telemetry and assembly checks use the same footprint. Sealed exhibits retain their contents in loot and cut actual working costs on both HEPS lines, the collider and selected fusion loads.
- 修复末地首领血条与乘车面板重叠。仪表、剂量读数与准星提示按实际绘制的首领行数避让。
- Regression coverage includes assembly in all four orientations, private access, clearance, auger travel, off-grid accounting, lost or duplicate items, SPARC, collider and hand-fed and automated HEPS scans.
- [玩法与升级 / Release notes](docs/RELEASE-26.4.0.md) · [物理模型 / Model notes](docs/PHYSICS.md)

**26.3.0 · MIT · [WP-236](#wp-236)** · 300 JUnit tests · 423 GameTests · 6,676 bilingual keys · 59 machine processes · 176 optional recipes

<a id="wp-236"></a>
## WP-236 · 26.3.0 · 手札 2.0 · 在地面上展开图纸 / Field Notes 2.0 · Draw on the ground

- 206 张图纸由原有建造和验收代码生成。区分净空、分段与材料，支持旋转、切层、错放定位和背包核算。投影随世界结束，预览不申请区块。
- 合成的空白护罩和壳体支持按图成形。仅真实手动放置时传递一次成形请求，专服复核物品、玩家、位置、可替换性、区块、范围和写权限。
- 补上聚变大厅的供电基座，修复远景只画出半座建筑的问题。小镇测试在采样后恢复每个远端作物点，防止残留耕地影响下一座园区的施工检查。
- Regression coverage includes live SPARC supply, four bearings, paid inverter branches, per-layer accounting, disposable placement hints, inventory and geometry changes, and layout checks at multiple GUI scales.
- Replayed both Iris key conflict and English label clipping before changing the turn key to V and shortening the entry to 3D Plans. Both remain covered by the layout tests.
- [玩法与升级 / Release notes](docs/RELEASE-26.3.0.md) · [物理模型 / Model notes](docs/PHYSICS.md)

**26.2.0 · MIT · [WP-235](#wp-235)** · 295 JUnit tests · 417 GameTests · 6,606 bilingual keys · 59 machine processes · 176 optional recipes

<a id="wp-235"></a>
## WP-235 · 26.2.0 · 等村口那盏灯亮起来 / When the lamps come on

- 接回旧村校、区域供热、可信照明支路、校医与排氡。讲台逐校保存分数。离线暂停，服务中断暂停福利，恢复后重新核验。
- 产业园海水淡化厂成功送水可覆盖多所村校。双语五页施工图册、井盖、路灯、两段式纪念碑和四个成就均支持纯生存。
- 隔离科研交易与原有村民报价。核验商贩占用、权限、距离、双人交易及扣款。常规照明保留对第三方 FE 的支持。
- Regressions cover four orientations, non-sneaking survival assembly and empty-hand inspection, a real chunk boundary, payment provenance and prepayment timing, independent services, renovation without replacement, merchant slots, harvest and municipal delivery.
- [玩法与升级 / Release notes](docs/RELEASE-26.2.0.md) · [物理模型 / Model notes](docs/PHYSICS.md)

**26.1.0 · MIT · [WP-234](#wp-234)** · 292 JUnit tests · 409 GameTests · 6,538 bilingual keys · 59 machine processes · 176 optional recipes

<a id="wp-234"></a>
## WP-234 · 26.1.0 · 跨过山谷的电 / Across the valley

- 16.8 格桁架塔、三层横担、七条弧线、升降压端子与两座圆顶储罐。分块模型、选取和碰撞共用一套尺寸，单个仓储物品安装整机。
- 逐段检查已加载区块、障碍和团队权限，在同一轮内结算多端需求，再用余量充热。已消费的卷轴只在首次断开时退回。区分核能输出与普通外部 FE。
- 两档电压、红石隔离、热量守恒与冷却、双语遥测和三项成就。回归覆盖四向走廊、顶部拆除、跨区块、锁后重试与时钟跳变。
- One dimension-local span ledger, a conservative aggregate line model, heat storage and metered backup. Existing IDs, worlds and low-voltage wiring are retained.
- [玩法与升级 / Release notes](docs/RELEASE-26.1.0.md) · [物理模型 / Model notes](docs/PHYSICS.md)

**26.0.1 · MIT · [WP-233](#wp-233)** · 286 JUnit tests · 404 GameTests · 6,490 bilingual keys · 59 machine processes · 176 optional recipes

<a id="wp-233"></a>
## WP-233 · 26.0.1 · 实验室交接班 / Handing over the lab

- GIF 和仪控园区分开绘制堆区及侧厅，按预算合图并核查全部投建位置，再落下第一个方块。保留同步施工，原地检查后来出现的障碍。
- 修正实验台上半部受水冲刷、排风电费重扣、异常时间戳仍可送样、死亡后仍能提交控制和模拟堆锁区遗漏。保留既有存档格式，补读旧锁区与可选风机时间。
- 增加专服字节码检查、跨区块与断电恢复、权限及自动化矩阵、极值输入、时钟跳变、液体与活塞、窄屏和通知相交的回归测试。客户端重载、进出世界和多人负载另由实机复测。
- Verify compiled server boundaries, machine access, clock discontinuities, automation, fluids and panel layout. Retain the existing save, recipe and progression identifiers.
- [玩法与升级 / Release notes](docs/RELEASE-26.0.1.md) · [物理模型 / Model notes](docs/PHYSICS.md)

**26.0.0 · MIT · [WP-232](#wp-232)** · 281 JUnit tests · 388 GameTests · 6,490 bilingual keys · 59 machine processes · 176 optional recipes

<a id="wp-232"></a>
## WP-232 · 26.0.0 · 共享实验室 / Shared lab operations

- **施工与诊断**　大型图纸分片准备，放置预算由所有维度共享。支持查询、取消、同步施工与六类子系统的滚动计时。HEPS 分帧版与同步方位图逐一核对 120,405 个方块状态。
- **值班与参观**　科研团队、钥匙卡、面板参观、远程主控与巡迹号统一在服务端判断权限。对已打开的容器和缓存的自动化端口重新检查。
- **运行连续性**　核能区块锚按实际供电申请 NeoForge 票据。重启后根据登记和在线成员恢复。对教学版和大型版各 42 座装置开展真实区块卸载测试，覆盖双控制台、样品原批次和错误重启。
- **整合包**　补齐材料形态，开放 14 类机台的工序 JSON、只读图鉴和准星遥测。旧存档默认公开，保留原有实验、成就与建造入口。
- [服主与整合包指南 / Operator and pack guide](docs/RELEASE-26.0.0.md) · [教学数值与时钟 / Model notes](docs/PHYSICS.md)

**25.2.0 · MIT · [WP-231](#wp-231)** · 273 JUnit tests · 365 GameTests · 533 items · 330 blocks · 6,349 bilingual keys · 176 optional recipes

<a id="wp-231"></a>

## WP-231 · 25.2.0 · 巡迹号与长夜值守 / Traverse and the night shift

- [勘测、交接与设备尺寸](docs/RELEASE-25.2.0.md)。手札蓝图第 23 页、四条无序配方、四项个人进度。用 `/nucleolab demo lunar_outpost` 在开阔地建造双层圆顶营地。三处停车带分别演示对照、γ 源和加屏蔽的读数。
- 双人车可使用上一版的实物抽屉和同位素工坊的六种电池。驾驶、换座、移动源、取样耗电、障碍和物品回收均由服务器处理。车轴转向同时更新模型与选取范围。保险杠贴墙时可同时倒车和打方向，车轮移开后会自动转向。远征站背面与底部共用外送限额。离站后按世界刻补算本机，保留实际电池批次和测线。
- 复电后工矿灯与工作灯会争用一次付款，现可提前分次备齐。短暂开屏也能识别连续值守。双人乘车中断连接先记录下车落点，单人仍随车保存。窄车道优先检查有支撑的车头、车尾和车轮间空隙，避开低顶和墙壁。测试覆盖迎面会车、车轮占位、断控停车、双人交接、两类模块的碰撞体、供电中断、重启以及跨越充满和耗尽的长期结算。
- Drive or observe on a two-seat electric rover. Stop three times to sample the shared radiation field. Return a physical slate to an autonomous recorder and compare readings. A charged drawer supports local logging when the site unloads. The analogue camp and its lighting circuit use the same equipment as survival play.

<a id="wp-230"></a>

## WP-230 · 25.1.0 · 孤网试验亭 / Island pavilion

- [接线、停电演练与实物尺寸](docs/RELEASE-25.1.0.md)。五种方块、一种带电量的可拆装抽屉、六条无序配方、十一张 16 × 16 贴图、三项个人目标。手札蓝图第 22 页分五步讲解。试验亭命令为 `/nucleolab demo grid_pavilion`。
- 池堆、换热器和汽轮机给孤网逆变器供电。红路维持工作照明，蓝路只用保留线以上的储能，黄路投光灯随余电切换。模拟过载时可比较电量和放电速率。面板显示三组负荷、损耗、累计送电和关键续航。储能架逐层改变几何、碰撞和选取范围。
- 修正装入当刻多人读表滞后、同一缓冲回接虚增吞吐以及计划内切负载与关键缺电提示混淆。用四朝向接线、同级轮换、临界余量、跨区块重启、失效菜单、拆除与带电回收复验。
- A four-drawer rack supplies an islandable inverter. Wire taps, compare priorities and carry a charged drawer to another site. The pool-powered pavilion demonstrates a real lighting outage, reserve protection and recharging. Its controls and five guide steps are bilingual. One inverter per trunk, no added chunk tickets or required mods.

<a id="wp-229"></a>

## WP-229 · 25.0.0 · 日落以后 / After sundown

- [夜班照明厅与尺寸资料](docs/RELEASE-25.0.0.md)。新增 6 种方块、7 种物品、6 条配方、14 张像素贴图、手札蓝图第 21 页与 3 个个人目标。生存玩家新放普通火把有四档亮度、计时与模拟排放读数。回收空柄后可以重新安装，主副手都能装灯芯。历史火把保留原状。
- 线形工作灯、圆形工矿灯和支架投光灯各用独立灯具、接线口和光学面。供电来自相邻汽轮机、聚变示范电站、同位素底座、燃料发电机、储能器或外部 FE 端口。工坊的电费按灯具已经取得的工作时段计算。支持双电源、红石断电、逐灯开关、比较器和双人查看同一电表。演示命令为 `/nucleolab demo lighting_hall`。
- 解决较晚的旧定时事件遮住熄灭时刻、重载后火光迟滞、拆除增殖木棍、聚变示范电站错标、快速查看漏记成就等问题。检修通道上方重新布线，告示移至支架外侧。测试覆盖五种火把安装方式、回收、取消放置、副手、多人续燃、双路计费、输入权限、超限、接线与真实池堆供电。
- Six blocks and a wick introduce timed survival torches, local lighting circuits and a shared service panel. The old world keeps its existing light sources. Inspect the wick, switch loads and see how a turbine keeps the hall lit. The blueprint, controls and three personal goals are bilingual.

<a id="wp-228"></a>

## WP-228 · 24.31.0 · 一枚电池的来历 / Following a batch

- 独立复建暴露双翼课堂测试只准备了左右各 102 格，直线加速器侧厅已延伸至 104 格。测试按实际图纸加载、清理并复现跨区块边界，先验证最外列的木桶可以拦截施工，再验证清场后能建成。保留游戏本身的区块与占位保护。

- [同位素工坊](docs/RELEASE-24.31.0.md)引入 6 台仪器、8 条核素应用路线、6 种电源、9 条制作配方和 3 项个人进度。手札蓝图第 20 页说明池堆靶盒、核验台、压床、供电与透射测量。新工坊的加工线接实际池堆发电，成品接独立空储能器。老世界保留原有布局与监测站电池。
- 靶盒、密封源和电源沿用同一批号。故障和断电暂停加工，物料仍然衰变。微电池兼容随身仪表与监测站。透射测量需要同批次空程，能用白纸留下材料和相对计数记录。
- Carry a traced batch through the workshop. Use a small cell in a field instrument, send power to an adjacent FE load, or compare materials in the two-block transmission gauge. Existing devices and the core chart retain their original IDs.

<a id="wp-227"></a>

## WP-227 · 24.30.0 · 从整机到样品 / From the instrument to the sample

- 40 个入口采用 29 种可读的对照件。主手空置或拿巡检仪右击可查看原尺寸、放大倍数与示意范围。七座展厅接入课堂图，诺贝尔馆保留池底阵列。超冷中子阱对照碗移至通道右侧。新旧望远镜和磁阱各用对应的修复图。
- 新建两翼课堂增加井型活度计，核验氟-18 后可转运到 PET/CT。预估和采集结果分别标示，直接送检的样品只标核素。另一翼先注入后加速。已有课堂不回填。五处聚变场地增加局部剖面，保留主机。详见[参观路线与尺寸来源](docs/RELEASE-24.30.0.md)。
- Use the inspector or an empty hand to read a cutaway. Follow a checked sample from a classroom well chamber to PET/CT. The ring still needs a live injector. Earlier worlds keep their original layouts, inventory and repair routes.

<a id="wp-226"></a>

## WP-226 · 24.29.0 · 刻度、剖面与厂房 / Scales, cutaways and industrial halls

- 计量院十室增加对照物与刻度。八台仪器重新区分固定支承、活动测头、容器和样品，调整碰撞及选取。中子厅的控制台、罩内探头和两个观察者共享距离。热中子比对期间锁定测距。净直射计数和镉比只在对应测量完成后显示，切换模式或换样要重测。
- 十座大展厅、十座课堂版、两座实验与历史堆、两处野外场地和十个园区入口分别保留原操作与结构识别。区分有动作的吊车与静态吊架、测点间距与塔高、下部泵层与蒸发塔。原建筑不回填。计量口与离子推力舱原有端口采用独立模型名。
- The shielded neutron slide follows the shared distance. Travel invalidates the previous subtraction. A covered track, a scale along the SANS line and two marked redshift heights connect the controls to the scene. Legacy sites keep their original plans. See [room guides and dimensions](docs/RELEASE-24.29.0.md).

<a id="wp-225"></a>

## WP-225 · 24.28.0 · 探测器与样品转运 / Detector halls and sample handoff

- 五座大装置和五座教学台分区展示受光、吊挂、屏蔽、轭铁与尺寸对照。三处教学实验室、五个园区入口和两种控制器补工序细节。保留原有存档的图纸和库存。
- 晶体炉、抛光台和 CVD 反应腔支持双手空置潜行右键取一份成品，手持样品右键对应接收台送样。炉下供电为新建实验台让出操作面。
- The detector line uses the operator’s hand to carry crystals and diamond wafers. Occupied inputs reject delivery. An outward-facing buffer in front of a legacy crystal furnace passes empty-hand clicks to its controller. See [scale notes and controls](docs/RELEASE-24.28.0.md).

<a id="wp-224"></a>

## WP-224 · 24.27.0 · 聚变辅助系统 / Fusion support systems

- `/nucleolab scale neutral_beam` 与完整聚变园末排提供 MITICA 和 ICRH 剖面。空手右键读数，潜行比较第二组工况，后置加热头支持隔离、定位与复位。
- 区分五类课堂托卡马克外部结构，补充 KTX 接线、Z 负载、SPARC 抱架、W7-X 五段承座、GDT 端板、NIF 单束、CRAFT 绕制件及 SPI、偏滤器、FRC 支架。六站小园与十一座主机的完整园保留各自边界。
- Added shared local isolators and independent readings for each visitor. Existing installations retain their original drawings. The classroom, core and extended halls are described in the [field guide](docs/RELEASE-24.27.0.md).

<a id="wp-223"></a>

## WP-223 · 24.26.0 · 阵列与束线 / Arrays and beamlines

- `scale flash` 展示历史版 FLASH1 波荡器并计算共振波长。`scale hiaf` 以铀-238 样品进行锡-132 碎片分离教学。`scale lhaaso` 联动电磁探测器、μ 子水箱和水池剖面。专用控制台按近端设备定位错件。
- 更新 14 处怀柔样品台、7 处上海读出与 7 处散裂源端站。调整 9 个课堂入口、大型束线展厅和园区。保留既有结构识别和库存，客户端按完整状态键缩小大型模型查找范围。
- Dedicated beam stations check local hardware without loading remote chunks. Old drawings, IDs and inventories remain available. See [routes, dimensions and limitations](docs/RELEASE-24.26.0.md).

<a id="wp-222"></a>

## WP-222 · 24.25.0 · 深水池与动力展台 / Pool and power exhibits

- 新增 `scale pool_reactor`、`scale nuclear_apps` 及各自的 `size` 预览。上层池堆连接真实游戏供电回路，下层可以观察堆芯。应用厅前排机器保留原有实验，后排为转运与散热剖面。
- 区分电源舱与推力舱、重水双塔与海淡四塔。更新试车架、船用堆舱门、气候站、示范电网和燃料循环工位。旧版课堂展台按原图检修。
- Added an accessible pool with trip and reset tests and an isotope gallery with a single-output elution test. Separate chamber and tower profiles keep old assemblies serviceable. [Dimensions and scope / 实物依据](docs/RELEASE-24.25.0.md).

<a id="wp-221"></a>

## WP-221 · 24.24.0 · 双列机房与安全壳 / Turbine halls and containment

- 11 座动力岛延长工作轴系，钠冷快堆两列共用一个出口。安全壳增设两层设备门和登高步道，仪控园增加三面可用立柜。[尺寸与操作](docs/RELEASE-24.24.0.md)
- Eleven power islands gain longer working shafts. Two sodium plant trains share one bus. Earlier worlds retain their installed equipment. The containment walk and full control campus now have upper-level access and instrument panels.

<a id="wp-220"></a>

## WP-220 · 24.23.0 · 教学动力岛与仪控柜 / Reactor halls and instruments

- 14 座教学机组按堆型重绘机房、基座及检修剖面。第四代园区保留六个原台架，仪控园新增可操作的投票、驱动与监视柜面。[参观路线和比例依据](docs/RELEASE-24.23.0.md)
- Fourteen classroom halls and six compact pavilions now show distinct heat paths. Three instrument panels open the corresponding original menus. Existing worlds retain their equipment, inventory and bindings.

<a id="wp-219"></a>

## WP-219 · 24.22.0 · 园区展位与跨馆导览 / Linked campus exhibits

- 月面电源可定位缺段，靶站推车向热室交接原靶盒，测氡台区分实际房间模拟与独立情景，结合能台可从电极展位读取所选反应。紧凑园区更新卧式热真空舱、反氢捕获区、短干涉臂及分层球体。[路线与尺寸依据](docs/RELEASE-24.22.0.md)
- Seven pairs of compact and research sites now share operating stations or directions to the corresponding exhibits. New classroom plans keep the original console anchors and the scanner accepts the earlier drawings.

<a id="wp-218"></a>

## WP-218 · 24.21.0 · 临床核医学中心 / Clinical nuclear medicine

- 两座中心增设接诊与质控工位、FLASH 舱。完整版新增带体模测量车的移动电子束研究机及独立 BNCT 固定束口，紧凑馆增加实体双探头与井型活度计。[参观与尺寸](docs/RELEASE-24.21.0.md)
- PET/CT and MRI exhibits gain separate detector readout and coil benches. Existing treatment routes remain available. The new rooms check component orientation and report missing parts before a case proceeds.

<a id="wp-217"></a>

## WP-217 · 24.20.0 · 铜线圈与磁镜 / Copper coils and magnetic mirrors

- J-TEXT 补出双回磁柱、石墨内衬和水冷回路，降低侧廊地台。GDT 按 7 米镜距纵剖，分端展示探针盘和同轴电极。[尺寸与依据](docs/RELEASE-24.20.0.md)
- Standalone halls and the full fusion park share the new drawings. Four-way tests cover console recovery, legacy sections, the left aisle and the end assemblies.

<a id="wp-216"></a>

## WP-216 · 24.19.0 · 磁体剖面与排热区 / Magnet and divertor cutaways

- EAST 内外冷屏错层开窗，MAST-U 上下偏滤器分开挡板与靶瓦，W7-X 的扭曲线圈与平面线圈改用独立径向层。独立机与聚变园共用新图。[原型资料及观察路线](docs/RELEASE-24.19.0.md)
- 新版主机控制台和地面识别块记录所用图纸。旧存档继续识别原分段。四朝向回归覆盖拆换控制台、旧图识别、缺件存档及维修重启。
- New builds use the layered magnet drawings in both standalone halls and the full park. The existing controllers, sections, repair rules and compact classroom builds remain available.

<a id="wp-215"></a>

## WP-215 · 24.18.0 · 激光大厅与环向场磁体装配 / Laser bays and magnet handling

- 独立 NIF 加两座 122 格激光大厅和转向区。CRAFT 增设拱顶试验厅、56 格绕线车间、水平转运台和打开直边的 D 形磁体。详见[尺寸来源及参观路线](docs/RELEASE-24.18.0.md)。
- 保留原主机、控制台坐标和园区布局。两处独立场地均增加 core 与 core size，回归覆盖四向预留、束组、线圈、检修通道及旧场地。
- Two laser bays and a magnet assembly floor extend the standalone exhibits. Add core to build the previous machine-only view. The original interlocks and saved sections stay in place.

<a id="wp-214"></a>

## WP-214 · 24.17.0 · 教学厅剖面 / Classroom cutaways

- 17 个教学演示和三处园区的九间展厅采用分段剖面。七座教学电站分别补上外部回路和检修样品。详见[公开尺寸与模型取舍](docs/RELEASE-24.17.0.md)。
- 旧图纸、控制台和大型场站保留。新增四向错装、定位和修复回归。
- Seventeen compact displays and nine campus bays now use physical sections. Seven teaching plants gain distinct silhouettes and maintenance exhibits. Existing builds keep their layouts.

<a id="wp-213"></a>

## WP-213 · 24.16.0 · 打开机房 / Inside the turbine hall

- 14 座机组的参观路线延伸到冷端和检修区。12 座发电机组增加分高差的汽机房，实验熔盐堆与历史生产堆保持非发电用途。按堆型拆分换热器、端面、池顶、吊装和船舱展示。详见[实物尺寸与比例取舍](docs/RELEASE-24.16.0.md)。
- 追加像素剖面，模型、碰撞和选取共用体素。旧版工作部件和检修坐标保持不变。新增四向分段、通行净空、风机和非发电机组回归。
- Twelve turbine halls and two heat-only exhibits retain the original functional equipment. New cutaways share geometry with their collision and selection shapes. Existing saves need no retrofit.

<a id="wp-212"></a>

## WP-212 · 24.15.0 · 走近实验台 / At the instrument

- 13 项精密仪器和历史展陈，另含 SANS 侧厅。新建展厅在原控制台上增加剖面完整性检查，保留既有图纸、仪表和样品。LIGO 仍按段延伸，第 41 段展示悬镜。
- New GameTests exercise rotation faults, repairs, walkable aisles, the historical balcony and all four orientations of the optional end station. [Dimensions and exhibits / 实物参照](docs/RELEASE-24.15.0.md)

<a id="wp-211"></a>

## WP-211 · 24.14.0 · 从塔底到试验台 / From the pump floor to the test stand

- 燃料峡谷、重水双塔、四塔海淡、低温柱、核热试车台和电推真空舱同步到四处园区。核能城四张样品台增加独立展示件。沿用旧基座和库存。
- Six new cutaway halls share their section geometry with targeting and collision. The new GameTest exercises rotated parts, repair and stair access. [Dimensions and layouts / 实物参照](docs/RELEASE-24.14.0.md)

<a id="wp-210"></a>

## WP-210 · 24.13.0 · 沿束线参观 / Along the beamline

- SRC 六扇区、CSNS 导管扇区、SSRF 插入件、CiADS 低温段、AMS 串列筒体与 HEPS 端站。五种新厅的剖面与控制台缺件检查相连，原基座仍能识别旧图纸。
- Added a rotated-section fault and repair exercise, including the initial CiADS stock. New voxel sections share one geometry for rendering, picking and movement. [Dimensions and layouts / 实物参照](docs/RELEASE-24.13.0.md)

<a id="wp-209"></a>

## WP-209 · 24.12.0 · 粒子探测器剖面 / Inside the detectors

[五座装置的原型、比例与参观指引](docs/RELEASE-24.12.0.md) · JUNO 与超级神冈使用不同受光面，太阳中微子厅分开两层球囊。六层对撞桶展开端盖，锗阵列展示悬挂晶体和光纤罩。五座园区同步更新。

New halls preserve the earlier service drawings. Four GameTests cover optical orientation, interlocks, visitor stairs and clearance for the two LIGO extensions.

<a id="wp-208"></a>

## WP-208 · 24.11.0 · 探测器与核电子学 / Detector stations and nuclear electronics

[实物参考和参观指令](docs/RELEASE-24.11.0.md) · 探测器园的六种夹具、四个 MCA 读出端及仪控园的三种 NIM 模式各有独立外形。谱仪馆分为纵向炉厅、遮光圆厅和平面读出间。

New cutaways use the existing field section registry. The two additional GameTests cover rotated laboratories, removable probes, sample retention and NIM mode changes.

<a id="wp-207"></a>

## WP-207 · 24.10.0 · 碎丸注入、偏滤器与场反位形 / SPI, divertor and FRC

[原型尺寸、六处侧厅与指令](docs/RELEASE-24.10.0.md) · 新增赤道注入架、三盒试验台和双端合并装置。新建侧厅同步单建图纸，旧结构沿用原部件地址和检修规则。

New sectional models share their geometry with collision and selection. The four-direction test covers dropped part state, interlocks, fault location and restart.

<a id="wp-206"></a>

## WP-206 · 24.9.0 · 聚变装置与试验台 / Fusion installations and test bays

[设施尺寸、建造命令和剖面取舍 / References and commands](docs/RELEASE-24.9.0.md) · ITER、EAST、J-TEXT、MAST-U、GDT、Z 机和 CRAFT 采用独立的厅体与分段图纸。原控制台按保存的图纸识别旧设备，紧凑教学场地保留。

The full fusion park and standalone halls use the same seven drawings. Profiles are appended after the 24.8.0 set to retain the page and slot addresses of older parts. The four-direction operating test now checks all eleven fusion halls, including recovery of a dropped sector, a page mismatch, supply loss and restart.

<a id="wp-205"></a>

## WP-205 · 24.8.0 · 聚变与医用回旋机 / Fusion halls and medical cyclotron

[原型、比例及命令 / References and commands](docs/RELEASE-24.8.0.md) · SPARC 高场机厅、KTX 脉冲电源实验室、W7-X 五周期大厅、NIF 靶室和医用回旋机屏蔽室各用独立图纸。新分段同时驱动立体模型、选区、碰撞与控制台校验。

New shell segments use page and slot properties to keep the vanilla block-state transition tables small. Drops carry both indices and facing. Existing controllers keep their previous drawings. The new halls have orientation-sensitive segments and retain the hot-cell transfer interface. Regression tests cover four directions, reload with damaged equipment, service isolation, repair and restart.

<a id="wp-204"></a>

## WP-204 · 24.7.0 · 光源、储存环、真空舱与蒸汽机组 / Beam halls and steam plant

[新图纸、原型尺寸和命令 / Drawings and references](docs/RELEASE-24.7.0.md) · HEPS 增加 14 条切线支路。μ 子环与氙舱用分段曲面构造磁隙和真空腔。发电机露出轴系，村庄锅炉在供热切换时更换前面板和碰撞面。旧版基座继续匹配旧图纸。

New tests cover sector orientation, interlock and restart, four-way orbit clearance, both boiler states and the two HEPS station families. The test JVM has a separate heap allowance for NeoForge discovery.

<a id="wp-203"></a>

## WP-203 · 24.6.0 · 影像与治疗室 / Clinical rooms

[尺寸与建造命令 / Dimensions and commands](docs/RELEASE-24.6.0.md) · MRI、PET/CT、SPECT 与质子治疗机架采用人体尺度床面。PET 床板和 SPECT 探头换位时同步更新模型、碰撞与选区。井架、成像圆厅、处置剖面、μ 子探测架和气象亭各有独立图纸。

New room drawings retain the original console addresses. Magenta and pink plinths keep the previous layouts and motion coordinates. Coverage includes four headings, saved detents, incorrect orientation, manual recovery and ray selection through open bores.

<a id="wp-202"></a>

## WP-202 · 24.5.0 · 独立设备造型 / Equipment silhouettes

[18 件设备与外形参考 / Model notes](docs/RELEASE-24.5.0.md) · 7 组共用造型拆为 18 种几何，沿用原拼装接口。修复高设备侧面越界采样。两台客户端在 24.4.1 测试存档副本逐台同框拍摄，47 种状态的碰撞和选取体积与绘制模型一致。

Thirteen components and five tall stations now have distinct silhouettes. Tests check for duplicate volumes, intersecting parts, disconnected details and out-of-range vertical UVs.

### 21.0.0 历史快照 / Historical snapshot

**OFFICIAL `21.0.0` QUANTUM & BIO-NUCLEAR FRONTIERS EDITION (`WP-00`–`WP-163`) · MIT**

**23 Stages · 124 Guided Experiments · 78 Core Nuclides · 150 Visible Achievements · 120-Question Bilingual Quiz Bank · 39 True 1:1 Steve-Scale Monuments (19-Page Notebook Blueprint Atlas) · 30-Mode Hologram Trophy · 100 Zero-Overlap Screens · 4,879 Matched `en_us`/`zh_cn` Strings · 172 Optional Create / AE2 / Tinkers' Soft-Compat Recipes · Zero Mandatory Dependencies**

All Stage 1–3 COMPLETE · 1.0.0 · MIT

Stage 2 COMPLETE · 0.2.0

Stage 1 MVP COMPLETE · 0.1.0-mvp

See [README.md](README.md) for installation and experiments. Each completed row reports four successful Gradle commands with exit code 0. Stages 2 and 3 also run the Python generator when textures change. Use `git log --oneline --reverse` for the steering commit and one commit per work package. Local validation logs and worlds are excluded from Git.

| WP | Scope | State | runData | test | runGameTestServer | build |
| --- | --- | --- | --- | --- | --- | --- |
| WP-00 | Scaffold | Complete | 4 providers / 0 failures | 3/3 | 1/1 | 9 tasks OK |
| WP-01 | Decay | Complete | 4 providers / 0 failures | 10/10 | 1/1 | 9 tasks OK |
| WP-02 | ALARA and detection | Complete | 8 providers / 0 failures | 15/15 | 6/6 | 9 tasks OK |
| WP-03 | Samples and analyzer | Complete | 9 providers / 0 failures | 19/19 | 8/8 | 9 tasks OK |
| WP-04 | Pool reactor | Complete | 9 providers / 0 failures | 25/25 | 13/13 | 9 tasks OK |
| WP-05 | Console, glow and FE | Complete | 9 providers / 0 failures | 27/27 | 15/15 | 9 tasks OK |
| WP-06 | Field guide | Complete | 9 providers / 0 failures | 31/31 | 19/19 | 9 tasks OK |
| WP-07 | Worldgen, demos and release | Complete | 10 providers / 0 failures | 31/31 | 24/24 | 9 tasks OK |
| WP-08 | Medical generator, irradiation and RTGs | Complete | 10 providers / 229 files | 35/35 | 29/29 | 9 tasks OK |
| WP-09 | Cloud chamber and magnetic deflection | Complete | 10 providers / 244 files | 40/40 | 33/33 | 9 tasks OK |
| WP-10 | Cyclotron and Rutherford scattering | Complete | 10 providers / 270 files | 44/44 | 36/36 | 9 tasks OK |
| WP-11 | Fuel cycle and 0.2.0 release | Complete | 10 providers / 306 files | 51/51 | 44/44 | 9 tasks OK |
| WP-12 | Tokamak and Lawson diagram | Complete | 10 providers / 340 files | 55/55 | 47/47 | 9 tasks OK |
| WP-13 | Collider and Standard Model wall | Complete | 10 providers / 366 files | 60/60 | 50/50 | 9 tasks OK |
| WP-14 | Classroom, benchmark and 1.0.0 | Complete | 10 providers / 367 files | 61/61 | 53/53 | 9 tasks OK |
| WP-15 | Orthogonal reactor physics & 32 nuclides | Complete | 10 providers / 370 files | 67/67 | 53/53 | 9 tasks OK |
| WP-16 | Monumental vessel, CRDM, pipes & pumps | Complete | 10 providers / 479 files | 67/67 | 56/56 | 9 tasks OK |
| WP-17 | Giant 5×5×15 rotating turbine & 15×21×15 tower | Complete | 10 providers / 527 files | 67/67 | 58/58 | 9 tasks OK |
| WP-18 | Four flagship plants, atlas & 2.0.0-alpha | Complete | 10 providers / 531 files | 68/68 | 62/62 | 16 tasks clean OK |
| WP-19 | PHWR/CANDU, VHTR process heat & RBMK | Complete | 10 providers / 562 files | 71/71 | 65/65 | 9 tasks OK |
| WP-20 | LFR, GFR, SCWR & Naval purpose mode | Complete | 10 providers / 574 files | 75/75 | 69/69 | 9 tasks OK |
| WP-21 | 7 Part 2 demos, exp 22–25 & 11/11 Atlas | Complete | 10 providers / 578 files | 75/75 | 77/77 | 9 tasks OK |
| WP-22 | GIF Gen-IV park, 11-plant benchmark & 2.0.0 | Complete | 10 providers / 578 files | 76/76 | 78/78 | 16 tasks clean OK |
| WP-23 | CO2 Magnox/AGR, Integral SMR, Production Pile & 2.1.0 | Complete | 10 providers / 580 files | 79/79 | 82/82 | 16 tasks clean OK |
| WP-24 | Pure-Java Grand Fusion Experimental Physics Kernel | Complete | 10 providers / 580 files | 85/85 | 82/82 | 9 tasks OK |
| WP-25 | 1:1 Monumental Tokamaks (ITER/EAST/SPARC/J-TEXT) & 3D D-Plasma | Complete | 10 providers / 640 files | 85/85 | 85/85 | 9 tasks OK |
| WP-26 | Stellarator, Spherical Tokamak, RFP, Mirror & 3D Renderers | Complete | 10 providers / 640 files | 85/85 | 89/89 | 9 tasks OK |
| WP-27 | 8 MCF Demos, Tab 7 Fusion Atlas, Exp 28–30 & 3.0.0-alpha | Complete | 10 providers / 643 files | 86/86 | 93/93 | 16 tasks clean OK |
| WP-28 | 1:1 11×11×11 Laser ICF Sphere (NIF/SG-III) & 3D Beams | Complete | 10 providers / 673 files | 86/86 | 94/94 | 9 tasks OK |
| WP-29 | 13×7×13 Sandia Z-Pinch Deck & 15×9×13 CRAFT Hall | Complete | 10 providers / 715 files | 86/86 | 96/96 | 9 tasks OK |
| WP-30 | 3 ICF/CRAFT Demos, fusion_park, 10/10 Atlas & 3.0.0 | Complete | 10 providers / 718 files | 86/86 | 99/99 | 16 tasks clean OK |
| WP-31 | Pure-Java Detector & MCA Kernel + Tritium H-3 (33 nuclides) | Complete | 10 providers / 719 files | 90/90 | 99/99 | 9 tasks OK |
| WP-32 | 3×5×3 Crystal Furnaces, Optical Line & NaI Deliquescence | Complete | 10 providers / 802 files | 90/90 | 101/101 | 9 tasks OK |
| WP-33 | 3×3×3 Lead Castle MCA, 3D Renderer & Handheld RIID | Complete | 10 providers / 821 files | 90/90 | 103/103 | 9 tasks OK |
| WP-34 | Soft Compat, Tab 8 Atlas, Exp 34–37, detector_lab & 4.0.0-alpha | Complete | 11 providers / 847 files | 92/92 | 104/104 | 16 tasks clean OK |
| WP-35 | Three-Class Gas Detectors, Guard Ring, Wiring & HV Plateau | Complete | 11 providers / 890 files | 95/95 | 105/105 | 9 tasks OK |
| WP-36 | 3×3×4 77 K LN₂ HPGe Cryostat & U-235/Ra-226 Doublet Split | Complete | 11 providers / 916 files | 96/96 | 106/106 | 9 tasks OK |
| WP-37 | detector_park, 14 Soft-Compat Recipes, Exp 38–40 & 4.0.0 | Complete | 11 providers / 932 files | 96/96 | 107/107 | 16 tasks clean OK |
| WP-38 | Pure-Java Semiconductor Kernel (SBD/PIN/CVD/HPGe) + Am-241/Fe-55 | Complete | 11 providers / 938 files | 100/100 | 107/107 | 9 tasks OK |
| WP-39 | 3×3×3 MPCVD Reactor, Fab/I-V Benches & HPGe Vacuum Upgrade | Complete | 11 providers / 989 files | 100/100 | 108/108 | 9 tasks OK |
| WP-40 | Park Semiconductor Wing, 20 Compat Recipes, Exp 41–42 & 4.1.0 | Complete | 11 providers / 1,003 files | 100/100 | 108/108 | 16 tasks clean OK |
| WP-41 | Pure-Java Neutron, NIM Electronics & Nuclear I&C Kernel + Au-198 | Complete | 11 providers / 1,006 files | 105/105 | 108/108 | 9 tasks OK |
| WP-42..50 | Neutron/NIM/I&C, Modern CZT/LaBr₃/SDD, TLD/OSL, 2D GEM & 5.1.0 | Complete | 11 providers / 1,187 files | 113/113 | 114/114 | 16 tasks clean OK |
| WP-51..55 | Ionizing Radiation Metrology Primary Standards, Certificates & 6.0.0 | Complete | 11 providers / 1,271 files | 118/118 | 115/115 | 16 tasks clean OK |
| WP-56..61 | Realistic Accelerators, Dual-Route Isotopes, Hot Cell, Therapy & 7.0.0 | Complete | 11 providers / 1,360 files | 122/122 | 116/116 | 16 tasks clean OK |
| WP-62..67 | Five Non-Fusion Megascience Facilities (CSNS/SSRF/Onion/JUNO/PandaX/LHAASO/HIAF) & 8.0.0 | Complete | 11 providers / 1,440 files | 126/126 | 117/117 | 16 tasks clean OK |
| WP-68..73 | Closed Fuel/PUREX, Containment, PIE, Forensics, Dating/Astro, SEE/NDT & 9.0.0 Ultimate | Complete | 11 providers / 1,532 files | 132/132 | 118/118 | 16 tasks clean OK |
| WP-74..85 | Frontier Space/ADS, 11/11 1:1 Monuments, 30 Achievements, Sync/Shield Fixes & 10.1.0 | Complete | 12 providers / 1,735 files | 138/138 | 123/123 | 16 tasks clean OK |
| WP-86..92 | Clinical TOF PET/CT, Neutron Cross-Sections, Control Room EOP Drills & 11.0.0 | Complete | 12 providers / 1,818 files | 143/143 | 125/125 | 16 tasks clean OK |
| WP-93..99 | Nobel Hall (Bubble Chamber, Super-K/SNO, 19m Pound-Rebka) & 12.0.0 | Complete | 12 providers / 1,908 files | 148/148 | 127/127 | 16 tasks clean OK |
| WP-100..106 | Quantum Nuclear Lab (SEMF Iron Wall, 7T Penning Trap, 1957 Wu Parity) & 13.0.0 | Complete | 12 providers / 1,990 files | 153/153 | 129/129 | 16 tasks clean OK |
| WP-107..113 | Applied Nuclear Park (Co-60 Maze, Radon ALARA, 77K MMRTG, Ir-192) & 14.0.0 | Complete | 12 providers / 2,074 files | 158/158 | 131/131 | 16 tasks clean OK |
| WP-114..120 | Centennial Pavilion (Cosmic Muography, 24K Tritium Tower, 100 Exps) & 15.0.0 | Complete | 12 providers / 2,143 files | 162/162 | 133/133 | 16 tasks clean OK |
| WP-121..125 | Hardened QA, 43-Screen Dynamic i18n, Cf-252/CVD/Notebook Fixes & 15.1.0 | Complete | 12 providers / 2,143 files | 165/165 | 136/136 | 16 tasks clean OK |
| WP-126..131 | Nuclear History Museum (Oklo 1.7 Ga, CP-1 1942, 5 MV AMS, 100 Ach) & 16.0.0 | Complete | 12 providers / 2,230 files | 169/169 | 138/138 | 16 tasks clean OK |
| WP-132..137 | Precision Frontier (Cold-Neutron SANS, UCN Bottle, Muon g-2, 100 Quiz) & 17.0.0 | Complete | 12 providers / 2,316 files | 173/173 | 140/140 | 16 tasks clean OK |
| WP-138..143 | Cosmos & Antimatter Dome (ALPHA-g, LIGO/GW170817, Solar Core, 30 Monuments) & 18.0.0 | Complete | 12 providers / 2,403 files | 177/177 | 142/142 | 16 tasks clean OK |
| WP-144..145 | 30-Monument Notebook Atlas, Chunk-Guard/i18n Fixes, 360-Item Survival Audit & 18.1.0 | Complete | 12 providers / 2,403 files | 178/178 | 143/143 | 16 tasks clean OK |
| WP-146..151 | Engineering Frontier Hall (18 MeV H⁻ Cyclotron, FLiBe MSR Loop, W-184 Divertor) & 19.0.0 | Complete | 12 providers / 2,481 files | 182/182 | 145/145 | 16 tasks clean OK |
| WP-152..157 | Grand Sanctuary (LEGEND Ge-76 0νββ, 1 MWe NEP Ion, ITER SPI, 120 Exps, 140 Ach, 36 Mon) & 20.0.0 | Complete | 12 providers / 2,562 files | 186/186 | 147/147 | 16 tasks clean OK |
| WP-158..163 | Quantum & Bio-Nuclear Wing (3T MRI, LET Radiobiology, Th-229 Clock, 150 Ach, 120 Quiz, Chunk/NaN Fixes) & 21.0.0 | Complete | 12 providers / 2,643 files | 191/191 | 149/149 | 16 tasks clean OK |

## Verification log

- 2026-12-26 UTC · Bootstrap. The working tree contained only an empty .git directory. Keeping the project in this root. Created the steering files before Java work.

### WP-00

- 2026-12-26 UTC · Microsoft OpenJDK 21.0.13.1, Gradle 8.14.3, ModDevGradle 2.0.147, Minecraft 1.21.1, NeoForge 21.1.215, Python 3.12.14. Generated the badge PNG from standard-library Python. The development JDK and caches are local to this checkout.
- Ran `./gradlew runData` (11s, 7 tasks, 4 files), `./gradlew test` (11s, 3 passed, 0 failed, 0 skipped), `./gradlew runGameTestServer` (16s, All 1 required tests passed), `./gradlew build` (1s, 9 actionable tasks, 1 executed). All four exited 0. Local logs are in `.local/00-*.log`.
- Initial JUnit run reported three `NoSuchFileException` errors for project-relative paths. Passed the actual project root to the NeoForge test JVM and reran all four commands. First GameTest startup reported missing server.properties, created that file and passed the registry and world test.
- Visual review in `runClient` should check the badge and tab label in both languages. Metadata conservatively reserves rights pending a license choice.

### WP-01

- 2026-12-26 UTC · 24 chart entries and 39 additional states keep the major decay chains physically consistent. See [physics notes](docs/PHYSICS.md) for source data and approximations. No client rendering changes.
- Standalone javac with only the JDK succeeded. Across all unstable parents the largest absolute survival-fraction error after one half-life was 2.22×10⁻¹⁶. At 120 game seconds a population of 1000 Mo-99 produced 500 Mo-99, 127.75 Tc-99m, 347.70639 Tc-99 and 24.54361 Ru-99.
- `./gradlew runData` 10s, 7 tasks, 4 files. `./gradlew test` 11s, 10 passed, 0 failed, 0 skipped. `./gradlew runGameTestServer` 14s, All 1 required tests passed. `./gradlew build` 1s, 9 tasks, 1 executed. All exited 0. Logs in `.local/01-*.log`.

### WP-02

- 2026-12-26 UTC · Exact-length DDA, loaded-only source lookup, 10-tick dose sync, instrument components, four suit pieces, 10 blocks, 14 recipes and bilingual assets. Verified one wood reduces alpha by >99%, one glass reduces beta by >99%, and two lead blocks leave <1% of the gamma transmitted by two wood blocks. Corrected the loot provider's wildcard return type after compiling.
- `./gradlew runData` 11s, 7 tasks, 83 files. `./gradlew test` 12s, 15 passed, 0 failed, 0 skipped. `./gradlew runGameTestServer` 14s, All 6 required tests passed. `./gradlew build` 1s, 9 tasks, 1 executed. All exited 0. Logs in `.local/02-*.log`.
- Enlarged and inspected all item and block sprites. In `runClient` check transparent glass, the 64×32 wearable layer layout, HUD placement, and Geiger loudness from background to near-source readings.

### WP-03

- 2026-12-26 UTC · Immutable sample codec and network format, on-demand decay, four unknown sample recipes, 24 reference samples, analyzer with persistent item capability, menu, bilingual screen and discovery advancements. Checked elapsed-time equivalence for every core entry.
- Fixed the initial unsupported `Codec.longRange` call with `Codec.LONG.validate`. GameTest initially failed with `Identification did not unlock discovery` because NeoForge explicitly rejects advancement awards for FakePlayer. A ServerPlayer with an in-memory connection now exercises advancement, rejection at distance, persistence and extraction without changing the assertion.
- `./gradlew runData` 14s, 7 tasks, 122 files. `./gradlew test` 11s, 19 passed, 0 failed, 0 skipped. `./gradlew runGameTestServer` 13s, All 8 required tests passed. `./gradlew build` 976ms, 9 tasks, 1 executed. All exited 0. Logs in `.local/03-*.log`.
- Visual review in `runClient` should check the controls, sample tooltip, chart bars and text at different UI scales.

### WP-04

- 2026-12-26 UTC · Sealed 3–5 block outer cube, open water surface, orientation-aware fault coordinates, persistent controller, latched trips and water-attenuated dynamic source. Six simulator tests cover the five required invariants plus precursor behavior. The in-world tests exercised all three sizes, the actual ticker, high multiplication, manual shutdown, lost cover, persistence and reset.
- A separate 3,600-second run of the withdrawn 3×3 example peaked at 368.27 K and approached 344.02 K. Fully inserted cold k was 0.752. A sweep of 404 cases over two grids, both interlock settings and 101 insertion values ran for 600 simulated seconds per case. Nine automatic trips occurred with no missed enabled limit. These are teaching model results.
- Replaced a deprecated chunk lookup and reran all commands. `./gradlew runData` 10s, 7 tasks, 158 files. `./gradlew test` 11s, 25 passed, 0 failed, 0 skipped. `./gradlew runGameTestServer` 14s, All 13 required tests passed. `./gradlew build` 991ms, 9 tasks, 1 executed. All exited 0. Logs in `.local/04-*.log`.
- Reviewed the generated directional model and sprites. Check controller facing and translated diagnostic readability in `runClient`.

### WP-05

- 2026-12-26 UTC · Validated menu actions, client telemetry, controller screen, submerged glow, filled heat exchanger and output-only turbine. In-world tests also cover simulated FE extraction, actual FE extraction, a dry tank, a trip, saved energy and rejected remote commands.
- Ran development clients in both languages with a temporary QA source set and a separate flat world. The console read 144.8 FE/t while operating and 0.0 FE/t on SCRAM. Identified K-40 from the analyzer button. After inspecting captures, hid the HUD under menus and brightened the surface reflection. A second Chinese run showed the same pool at glow 0.744 and 0.000 after shutdown. Logs in `.local/05-visual.log`, `.local/05-zh.log` and `.local/05-glow.log`. Check Geiger loudness and glow with other graphics settings by ear and eye.
- `./gradlew runData` 12s, 7 tasks, 170 files. `./gradlew test` 11s, 27 passed, 0 failed, 0 skipped. `./gradlew runGameTestServer` 14s, All 15 required tests passed. `./gradlew build` 1s, 9 tasks, 1 executed. All exited 0. Logs in `.local/05-*.log`.

### WP-06

- 2026-12-26 UTC · Four-tab notebook, 198 translations per locale, six generated advancements with server-side criteria and 24 chart entries. Encyclopedia text is readable from the start. Each experiment unlocks a field observation. Shielding checks the actual traversed cells. An identified sample showing a daughter and at most 99% parent earns the decay observation. Criticality requires 100 continuous server ticks with glow, cover and k in [0.98, 1.02]. A separate trigger checks actual energy production.
- The first GameTest pass reported four instances of `Payload nucleolab:discovery may not be sent to the client!` because the in-memory test connection had no negotiated channels. Used NeoForge's `NetworkRegistry.configureMockConnection` for the test player, keeping normal channel validation. Verified the player NBT round trip, revoke handling, timing across shutdown and a working blueprint in all four orientations.
- The first concurrent visual run lost a temporary output directory and reported `NoClassDefFoundError: com/nucleolab/client/NuclideChart`. Isolated the project cache for the QA client. Repeated the notebook interactions in Chinese at 1180×760 and English at 960×720, including the shared Tc-99m/Tc-99 coordinate, all 24 cards and all four layer pages. Reviewed mixed-script wrapping and adjusted the chart axis. The regular JAR contains the notebook and no visual QA class. Logs in `.local/06-zh3.log` and `.local/06-en.log`.
- `./gradlew runData` 11s, 7 tasks, 179 files. `./gradlew test` 12s, 31 passed, 0 failed, 0 skipped. `./gradlew runGameTestServer` 17s, All 19 required tests passed. `./gradlew build` 1s, 9 tasks, 1 executed. All exited 0. Logs in `.local/06-*.log`.
- Additional visual checks can cover alternative fonts and high-DPI displays.

### WP-07

- 2026-12-26 UTC · Version `0.1.0-mvp`. Added three Overworld ore features, a 1,000,000 FE buffer and four player commands requiring permission level 2. Placement rejects obstructed builds before writing blocks. The demonstration warms up through the same simulator as the player-built pool. See the [bilingual guide and screenshots](README.md).
- In a new normal Overworld with seed 42 and structures disabled, counted 81 chunks from (−4, −4) through (4, 4). Uraninite had 1,353 blocks in 81 chunks (Y −58…14), galena had 2,614 in 81 (−31…62) and borax had 3,131 in 80 (−2…71). This is one measured sample. Vein edges extend past placement anchors. Log in `.local/07-natural.log`.
- Corrected an in-world ore test that tried to read an absent world-generation heightmap. It now prepares OCEAN_FLOOR_WG over every chunk touched by the 9×9 test area. Verified both stone and deepslate, tool tiers, 29 loaded workbench recipes, bucket transfer both ways, command permissions, occupied space, six real progress triggers, FE storage, extraction and SCRAM.
- Ran `./gradlew runData` (13s, 10 providers, 195 files, 0 rewritten), `./gradlew test` (11s, 31 passed, 0 failed, 0 skipped), `./gradlew runGameTestServer` (15s, All 24 required tests passed) and `./gradlew build` (1s, 9 tasks, 1 executed). All exited 0. Local logs in `.local/07-*.log`.
- Fresh client worlds in Chinese (1280×820) and English (1200×780) each reached 6/6 experiments before any unlock command. Moved an extra test source outside the background detector radius after an initial 5/6 run. The pool produced 141.0 FE/t at one server sample, with 21,073 FE in the buffer. Clicking the controller from the stairs opened its screen. Clicking SCRAM dropped the display to 0.0 FE/t.
- Reset initially logged duplicate advancement removals as the vanilla client recursively removed a chain. The field notes tab now groups three pairs of experiments and remains visible after reset. In both final clients the unlock command showed 24/24 nuclides. Reset cleared all discovery data, retained six empty goals without warnings about their removal and allowed the background experiment to be earned again. See `.local/07-final-zh.log` and `.local/07-final-en.log`.
- `./gradlew clean runData test runGameTestServer build` exited 0 in 46s, 16 actionable tasks, 16 executed. The clean run reported 195 generated files, 31 JUnit passes with no failures or skips and all 24 required GameTests passed. See `.local/07-clean.log`.
- Inspected the 368,932-byte JAR. Verified 107 compiled classes, all 195 generated files, 206 matching translations in each language and 32 byte-identical regenerated PNGs. No nested libraries or temporary client test classes. The first standalone test launcher omitted the NeoForge game JAR and could not find MinecraftServer.class. Supplied the game and asset JARs on the launcher classpath. The isolated NeoForge GameTest runtime loaded NucleoLab solely from `mods/nucleolab-0.1.0-mvp.jar` and passed 24/24, exit 0. See `.local/07-jarcheck.log`.

### WP-08

- 2026-12-26 UTC · Activated only WP-08–11 in the steering files. Preserved the 24 previous entries and added five reference samples, four daughter states, three experiments and three notebook articles. Added medical, irradiation and thermoelectric workstations and the preloaded `/nucleolab demo nuclear_apps` display. Both faces of demo signs glow.
- `python tools/generate_textures.py` exited 0. All ten new sprites are 16×16. A second generation matched all 42 PNGs byte for byte, including the two original wearable armor sheets. Inspected the development JAR for all 229 data assets, 135 classes and 278 matching keys in each language.
- `./gradlew runData` (12 s, 229 files), `./gradlew test` (12 s, 35 passed, 0 failed, 0 skipped), `./gradlew runGameTestServer` (15 s, 29 passed, 0 failed) and `./gradlew build` (1 s, 9 tasks) all exited 0. See `.local/08-*.log`. An early test compile exposed ambiguous static imports for the RTG and medical goals. Qualifying the experiment IDs fixed the compile.
- The five new world tests cover collection, regrowth, villager interaction, beam interruption, food measured at background, four crops, actual energy transfer, operator demo placement and rejection of out-of-range or stale menu requests. The original 24 GameTests still run. Unlock-all checks the complete set and the original progression still earns exactly its six goals.
- In fresh Chinese and English clients, the demo earned 07–09 without an unlock command. The Chinese Pu display showed 11.99 FE/t and 0.040 simulated µSv/h. The English Sr display showed 7.99 FE/t and 2.996 simulated µSv/h. The small English client showed the F-18 card and red β⁺ cells. See [the generator](docs/images/medical-generator.png) and [the irradiator](docs/images/gamma-irradiator.png).

### WP-09

- 2026-12-26 UTC · Added deterministic transverse tracks, a recessed glass chamber, redstone coils and the `cloud_chamber` demo. Clients rebuild the same geometry from species and seeds. A four-species payload is 34 bytes before framing. Only observers looking through the window or using its live menu receive credit. Experiment 11 requires both charges at the same signed field. Legacy notebook saves start with empty particle and field observations.
- `python tools/generate_textures.py`, `./gradlew runData` (11 s, 244 files), `./gradlew test` (10 s, 40 passed, 0 failed, 0 skipped), `./gradlew runGameTestServer` (22 s, all 33 passed) and `./gradlew build` (1 s, 9 tasks) all exited 0. Logs are in `.local/09-*.log`. JAR inspection found 153 classes, 316 keys per language and 50 reproducible PNGs. Fixed an early compile by using a 32-bit seed and the species width field.
- Four additional GameTests verify cooling, open and covered skies, six-block source radius, both signs of B, unpowered behavior, actual lever operation, the sample barrel and both awards. The packet and notebook tests cover deterministic reconstruction and backward compatibility.
- Replaced independent segment edges with shared edges after the first close-up showed gaps. The [glass window](docs/images/cloud-chamber.png) and [monitor](docs/images/cloud-monitor.png) now show continuous tracks. In a 980×730 Chinese client, the electron and positron arcs traded sides between [+0.5 T](docs/images/cloud-positive.png) and [−0.5 T](docs/images/cloud-negative.png). English and Chinese runs earned both entries and all four particle observations without a command unlock.

### WP-10

- 2026-12-26 UTC · Added four target items, a powered dual-D cyclotron, an alpha scattering bench, a shared FE input and the particle lab demo. Kept the forward beam separate so the atomic number affects the frequency of resolved events. The physics notes distinguish kinematic thresholds from the game minima shown on target tooltips.
- `python tools/generate_textures.py`, `./gradlew runData` (19 s, 270 files), `./gradlew test` (12 s, 44 passed, 0 failed, 0 skipped), `./gradlew runGameTestServer` (15 s, all 36 passed) and `./gradlew build` (1 s, 9 tasks) exited 0. See `.local/10-*.log`. Inspected all 168 classes, 364 translation pairs and 58 byte-identical PNGs. The eight added sprites are 16×16.
- World tests measured 3,200 FE for each of the four products. Unpowered, detuned, mismatched and subthreshold trials retained their targets. A foil change cleared old counts and an 11-pulse histogram survived a save/load cycle with more than 65,535 forward hits.
- Both live clients earned experiments 12 and 13. At 1 T, [15.25 MHz](docs/images/cyclotron.png) gave a [named F-18 sample](docs/images/cyclotron-product.png). A [gold pulse](docs/images/rutherford.png) had 6,689 forward hits, eight above 90° and a maximum of 140°. Reset cleared the plot. The 1000×748 English run also verified the product label and the redrawn orbit inside the two electrodes.

### WP-11

- 2026-12-26 UTC · Released 0.2.0 with 29 core samples, 14 experiments, eight blueprint pages and six flat-world demos. The Xe lesson starts off. It preserves negative feedback, peak history and fuel exposure while enabled. The default path still uses the Stage 1 simulator. The fuel demo has both a running pool and a preloaded cooling tank.
- `python tools/generate_textures.py` and the four individual commands exited 0. `./gradlew runData` produced 306 files in 11 s. `./gradlew test` ran 51 tests in 11 s with no failures or skips. `./gradlew runGameTestServer` passed all 44 in 16 s. `./gradlew build` completed in 1 s with 9 actionable tasks. See `.local/11-*.log`.
- The eight additional GameTests check the Xe toggle, legacy and in-progress saves, both completion routes, one discharge across two open menus, loss of power or water, blocked outputs, enclosure shielding and unobstructed placement. The four-demo test earns all eight Stage 2 experiments on one player without an unlock command. It crafts the actual enriched pellet into a fresh assembly, uses it for a shutdown exchange, and cools and vitrifies the discharged assembly. Separate runs feed the accelerator products to the chamber, generator and irradiator.
- Chinese and English clients completed the three-station path by shift-clicking the same cooled assembly out of the rack and into the kiln. In the 980×730 English client the controls, readings and encyclopedia fit at GUI scale 3. A separate Chinese client completed [experiment 14](docs/images/fuel-experiment.png) through the peak alone. The two measured peaks were 0.17142 and 0.09831 in game units. The [blueprint](docs/images/fuel-blueprint.png) counts water in the rack and the source above it.
- Opened a copy of the final Stage 1 QA world in 0.2.0. Its earned background entry, identified Tc-99m sample and daughters, 23,880 stored FE, assembled pool and [latched SCRAM](docs/images/legacy-pool.png) survived. Xe was off and both new observation sets were empty. The reset button worked. On this copy only, the unlock command then populated the full [14/14 and 29/29 notebook](docs/images/field-notes.png). See `.local/11-legacy.log`.
- Added 12 new sprites. Redrew the two older wearable layers at 16×16 using the normalized armor UVs. Checked the [suit](docs/images/lab-suit.png) from the front, side and back in a live client. The inventory sprites and protection behavior are unchanged.
- `./gradlew clean runData test runGameTestServer build` exited 0 in 43 s with all 16 tasks executed. The clean run generated 306 files, passed 51 JUnit tests with no failures or skips and passed all 44 required GameTests. The four original architecture checks are unchanged. See `.local/11-clean.log`.
- The release JAR contains 193 class files, all 306 generated resources, 444 matched translation keys per language and 70 byte-identical regenerated 16×16 PNGs. No nested libraries or client QA helpers were present. The isolated NeoForge GameTest process loaded the mod entry point and both end-to-end suites from the only mod in `run-jarcheck2/mods/`, a byte-for-byte copy of `build/libs/nucleolab-0.2.0.jar` (674,867 bytes). All 44 passed, exit 0. See `.local/11-jarcheck.log`, `run-jarcheck2/classes.log` and the [reproduction steps](docs/DEVELOPMENT.md).

### WP-12

- Authorized Stage 3 in AGENTS and PLAN before implementation. Added experiment 15, three fusion blueprints, `/nucleolab demo tokamak`, craftable fuel, an FE bus, blanket breeding and the server-side vacuum, cryogenic and pressure interlocks. The Stage 2 run still requires exactly all eight original awards. It now enumerates those eight explicitly as the next stage adds experiments.
- Python regenerated 80 deterministic 16×16 textures. All four Gradle tasks exited 0, including ArchitectureGuardTest. Both locales contain 498 keys. Three new in-world tests covered obstruction, a rotated build, startup from zero, net export, reload, repair, delayed glow decay and local neutron readings with and without paraffin. A partial blanket meter survives a fuel change. The test compares it before and after a D–³He pulse.
- In live Chinese (1280×850) and English (980×730) clients the [D–T ring](docs/images/tokamak.png) turned violet. The [Lawson view](docs/images/lawson.png) reached 16.2 keV, Q 6.22 and +104 FE/t. The notebook awarded experiment 15. A [D–³He pulse](docs/images/helium3.png) reached 60.1 keV, Q 4.11 and +170 FE/t in the Chinese run. Lowering the field tripped the controller without damaging the build. See [the teaching equations](docs/PHYSICS.md).

### WP-13

- Added the three-by-three collider, its [counter-rotating bunches](docs/images/beam-ring.png) and [collision flash](docs/images/beam-flash.png), `/nucleolab demo collider_lab`, the classroom display, notebook tab five, a blueprint, experiments 16–17 and detector, confinement, neutrino and Higgs reading. See [the mass conventions and teaching limits](docs/PHYSICS.md).
- The server draws a balanced sequence for each tier and spends 40–800 FE per event. The six tiers span 0.1–500 GeV. In-world tests went through all tiers, answered the full set without operator grants, tracked four distinct signature families, earned the Higgs entry and reloaded saved results. They also interrupted a pulse, rejected an unpowered shot, persisted an incorrect answer, opened the wall from the block and checked reset and unlock. The notebook codec defaults `standard_model` to the empty set on both older layouts.
- Both live clients recorded 17/17 through the collision buttons. Compare the [missing transverse energy](docs/images/collider.png) of a tagged recoil with a [125.1 GeV diphoton](docs/images/higgs-event.png). The [PDG card](docs/images/standard-model.png) shows 125.20 GeV/c² for H. The English 980×730 run then reset the wall, deliberately misidentified an electron-neutrino exercise as a photon and ended with zero cards and zero awards.
- Python and all four Gradle commands exited 0. All 87 textures regenerated byte-for-byte, both locales had the same 620 keys, and the development JAR contained 232 classes and all 366 generated files. JUnit had no failures or skips. All 50 required GameTests passed. Local logs are `.local/13-*.log`.

### WP-14

- Added `/nucleolab classroom` at player permission level 2. It checks the entire 37×38×9 volume for protected or unloaded space, blocks, fluids and occupants before placing the floor. The [seven stations](docs/images/classroom.png) share equipment and loads with the demos. A starter chest, illuminated bilingual signs, color-coded paths and a gallery connect the [entrance](docs/images/classroom-entry.png) with the rings.
- The three new GameTests cover an occupied aisle and item entity with exact failure coordinates, permission denial, a rotated campus, a Stage 2 player with partial progress, and one student completing all 17 experiments and all 17 particle cards from an empty notebook without operator grants. The chamber test watches the screen for a full sky-muon interval. A single check after 60 ticks missed the 48-tick event during development.
- Compared with the 0.2.0 source archive. All 44 GameTest names, 14 experiment IDs and six demo commands remain. The core registry and all four ArchitectureGuardTest checks are unchanged. The physics packages contain 41 game-independent Java files.
- Reopened a copy of a 0.1.0-mvp world. The assembled pool, latched SCRAM, 23,880 FE, identified Tc-99m and daughters and earned background observation survived. Xenon was off and the wall was empty. See `.local/14-legacy1.log`.
- Created a separate 0.2.0 save with the previous release sources and loaded a copy in 1.0.0. The full inventory and NeoForge player attachments matched on login. With device ticking paused, all 34 block entities had identical serialized data. All 45 NucleoLab advancement records matched after resaving. The [migrated notebook](docs/images/upgrade-stage2.png) showed 29 nuclides and 14 experiments. All 14 articles, four chamber species and two signed bends remained, with zero Standard Model discoveries. The Xe lesson resumed when ticking restarted. No observed loss in these fixtures. Logs are `.local/14-old-world.log` and `.local/14-legacy2-a.log`.
- Python regenerated 87 byte-identical 16×16 textures. Each Gradle command exited 0. The combined `./gradlew clean runData test runGameTestServer build` also exited 0 in 49 seconds with all 16 tasks executed, 367 generated resources, 61 JUnit passes, zero skips and 53 required GameTest passes. The clean simulation workload averaged 0.023789 ms with P95 0.0250 ms. A separate 600-tick live classroom measured 19.999 TPS with mean 1.460 ms and P95 1.833 ms per tick. See [method and limits](docs/PHYSICS.md), `.local/14-clean.log` and `.local/14-campus-b.log`.
- The 853,989-byte JAR includes the [MIT notice](LICENSE), version 1.0.0, 235 class files, 621 translation keys in each language and no test-client helpers or bundled libraries. A byte-identical copy was the sole mod in `run-jarcheck3/mods/`. The loader traced the entry point and all three end-to-end suites to that JAR. All 53 required GameTests passed with exit 0. See `.local/14-jarcheck.log` and `run-jarcheck3/classes.log`.
- Rebuilt the standalone 1.0.0 source archive from a fresh extraction with Python and Gradle `--offline` using the populated dependency cache. JUnit 61/61 and GameTest 53/53 passed. All 693 uncompressed JAR entries and all 454 generated data and texture files matched byte for byte. See [reproduction steps](docs/DEVELOPMENT.md).

### WP-15

- 2026-12-26 UTC · Expanded `NuclideRegistry` cleanly from 29 to 32 core chart entries (`pa233`, fissile `u233`, and short-lived `n16` plus closing daughters `th233`, `th229`→`bi209`, and `o16`) with Z/A conservation verified across all chains.
- Implemented pure-Java `com.nucleolab.physics.plant.*` (`NeutronSpectrum`, `ModeratorType`, `CoolantType`, `FuelRoute`, `LoopTopology`, `ReactorPurpose`, `ReactorArchetype`, `PlantAssemblySpec`, `ClassifiedReactor`, `ReactorClassifier`, `ModularReactorSimulator`, `PowerIslandSimulator`) with realistic monumental Steve-scale vessel bounds (`5–13` wide × `7–17` tall, flagship `7×11×7`).
- Verified `./gradlew runData --offline` (370 files, 0 failures), `./gradlew test --rerun --offline` (67/67 passed, including 6 new `PlantPhysicsTest` suites and `ArchitectureGuardTest`), `./gradlew runGameTestServer --offline` (53/53 passed in 7.3 s), and `./gradlew build --offline` (9 tasks OK). All exited 0.

### WP-16

- 2026-12-26 UTC · Built monumental Steve-scale reactor engineering hardware (`com.nucleolab.plant.*` and pure-NeoForge 3D `BlockEntityRenderer`s under `com.nucleolab.client.*`): `5×7×5`–`13×17×13` (flagship `7×11×7`) modular pressure vessel with volumetric core glow, 4-meter animated roof CRDM control rod towers, transparent color-coded flowing coolant pipes, `3×5×3` spinning-flywheel centrifugal primary pumps, `3×9×3` PWR pressurizer with animated liquid/steam meniscus, `5×11×5` U-tube steam generator & intermediate sodium HX towers, and MSR bottom freeze plug with `7×4×7` underground subcritical drain hall + cascading molten-salt waterfall renderer.
- Generated 24 new deterministic 16×16 industrial PNG textures via `tools/generate_textures.py`, wired 18 new blocks, survival recipes, heavy shielding profiles (`RadiationField`), and `PlantReactorScreen`.
- Added 3 monumental in-world GameTests on `megaplant.snbt` (`48×32×48`) verifying `7×11×7` PWR pressurizer interlock + subcooled operation + live CRDM/pump/pipe sync, `7×11×7` Thorium MSR atmospheric operation + passive freeze-plug drain to `k_eff = 0`, and `7×11×7` Fast SFR sodium-water hazard interlock + 3-loop Pu-239 breeding.
- Verified `python tools/generate_textures.py`, `./gradlew runData --offline` (479 files), `./gradlew test --rerun --offline` (67/67 passed), `./gradlew runGameTestServer --offline` (56/56 passed in 8.4 s), and `./gradlew build --offline` (9 tasks OK). All exited 0.

### WP-17

- 2026-12-26 UTC · Built the monumental Steve-scale power island (`GiantTurbineStructure`, `GiantTurbineControllerBlock/Entity`, `CoolingTowerStructure`, `CondenserBasinBlock/Entity`, `PlantPowerBridge`, `GiantTurbineRenderer`, `CoolingTowerRenderer`, `GiantTurbineScreen`): `5×5×15`–`7×7×21` rotating multi-stage steel/brass blade turbine-generator (0–3600 RPM, NeoForge `Capabilities.EnergyStorage.BLOCK` FE export, direct-cycle BWR `N-16` γ vs clean PWR/MSR/SFR secondary loop) and a true mathematical `15×21×15` curved hyperbolic cooling tower with walkable arched base rain hall and towering clean white water-vapor plume.
- Generated 9 new deterministic 16×16 industrial textures (`tools/generate_textures.py`), added 8 blocks, survival recipes, and `PowerIslandGameTests` (2 monumental GameTests on `megaplant.snbt`). Fixed east-wall coolant port coordinate (`x == 0`) in test helpers so external piping clears the sealed `7×11×7` pressure vessel cleanly.
- Verified `./gradlew runData --offline` (527 files), `./gradlew test --rerun --offline` (67/67 passed), `./gradlew runGameTestServer --offline` (58/58 passed in 9.35 s), and `./gradlew build --offline` (9 tasks OK). All exited 0.

### WP-18

- 2026-12-26 UTC · Released **`2.0.0-alpha`** (Part 1 complete, MIT license, zero external dependencies). Added four monumental Steve-scale walkable flagship power station commands (`/nucleolab demo pwr_plant`, `bwr_plant`, `msr_plant`, `sfr_plant`) with obstruction & cooling-tower open-crown protection, zero free progress during placement, and live warmed-up simulation.
- Expanded the Field Guide to **6 tabs** (adding `ReactorAtlasView` / 「堆型图谱」 cataloging all 11 real-world archetypes by Thermal vs Fast neutron spectrum and GIF Gen-IV status) and **4 stages / 21 experiments** (`exp_18_pwr_secondary_loop`, `exp_19_bwr_direct_cycle`, `exp_20_msr_freeze_plug`, `exp_21_sfr_fast_breeder`), keeping `PlayerDiscoveryData` backward-compatible with `0.1.0-mvp`, `0.2.0`, and `1.0.0` saves (`reactor_archetypes` defaults to empty).
- Added `Part1PlantEndToEndGameTests` (4 monumental in-world tests exercising all four flagship demos, `exp_18`–`exp_21`, `ReactorAtlas` persistence, `1.0.0` legacy upgrade, `unlock_all`, and `reset`) and `PlantPerformanceTest` (4-plant simultaneous warm-JVM benchmark: **mean `0.006242 ms`**, `P50 0.0060 ms`, `P95 0.0068 ms`, `P99 0.0082 ms` over 3,000 steps with exact deterministic replay).
- Full clean verification: `python tools/generate_textures.py` + `./gradlew clean runData test runGameTestServer build --offline` exited 0 in 1m 47s (16/16 tasks executed, 531 generated files, 68/68 JUnit, 62/62 GameTests in 12.51 s).
- Release JAR inspection & isolated runtime verification: `build/libs/nucleolab-2.0.0-alpha.jar` (`1,101,849` bytes, `1,018` entries, `298` classes, `120` deterministic 16×16 PNGs, `803` matched `en_us`/`zh_cn` keys, `META-INF/LICENSE` included) passed all **62/62** GameTests in `5.066 s` (exit 0) as the sole mod under `.local/jarcheck-2a/mods/` with class loading traced directly to `nucleolab-2.0.0-alpha.jar`.

### WP-19

- 2026-12-26 UTC · Authorized 2.0.0 Part 2 (`f184b80`) and implemented the three Part 2 thermal-spectrum archetypes: **PHWR/CANDU** (`fuel_column_natural_u`, `moderator_heavy_water_column`, `online_refuel_machine` for full-power online refueling), **HTGR/VHTR** (`fuel_column_triso`, `HELIUM_GAS`, `process_heat_reformer` synthesizing clean `hydrogen_cell` above 850 K), and **RBMK** (`LEU` + `Graphite` + `BOILING_WATER` authentic positive void reactivity coefficient `+0.024` caught cleanly by the safety interlock SCRAM).
- Generated 8 new deterministic 16×16 textures (`tools/generate_textures.py`), added 5 blocks + 1 item (`hydrogen_cell`), updated `PlantTopologyScanner`, `PlantReactorControllerBlockEntity` (6 active coolants + contextual `Online Refuel` button), `PlantReactorScreen` (`+VOID!` warning indicator), `ModDataGenerators`, and `LabRecipes`.
- Added `Part2ThermalPhysicsTest` (3 JUnit suites) and `Part2ThermalGameTests` (3 monumental `7×11×7` in-world tests on `megaplant.snbt`).
- Verified `python tools/generate_textures.py`, `./gradlew runData --offline` (562 files), `./gradlew test --rerun --offline` (71/71 passed), `./gradlew runGameTestServer --offline` (65/65 passed in 12.14 s), and `./gradlew build --offline` (9 tasks OK). All exited 0.

### WP-20

- 2026-12-26 UTC · Completed all remaining GIF Generation-IV reference systems and purpose modes so **all 11 real-world reactor archetypes and all 8 coolants** are live and buildable: **LFR** (chemically inert direct 2-loop lead-bismuth fast breeder with `coolant_heater_unit` freeze-protection interlock `lfr_needs_heater`), **GFR** (unmoderated fast helium breeder + high-temp process heat), **SCWR** (`25.0 MPa` supercritical water pressurizer interlock `scwr_needs_pressurizer`, zero boiling void at `> 680 K`, direct high-efficiency supercritical turbine), and **Compact Naval Propulsion** (`5×7×5` `fuel_column_naval_compact` -> `ReactorPurpose.POWER_NAVAL_COMPACT` displayed on `PlantReactorScreen`).
- Generated 3 deterministic 16×16 textures (`tools/generate_textures.py`), wired 2 new blocks, survival recipes, bilingual translations, `Part2GenIVPhysicsTest` (4 JUnit suites), and `Part2GenIVGameTests` (4 in-world GameTests on `megaplant.snbt`).
- Verified `python tools/generate_textures.py`, `./gradlew runData --offline` (574 files), `./gradlew test --rerun --offline` (75/75 passed), `./gradlew runGameTestServer --offline` (69/69 passed in 13.23 s), and `./gradlew build --offline` (9 tasks OK). All exited 0.

### WP-21

- 2026-12-26 UTC · Implemented 7 new walkable Part 2 demonstration commands (`/nucleolab demo phwr_plant`, `vhtr_plant`, `rbmk_plant`, `lfr_plant`, `gfr_plant`, `scwr_plant`, `naval_reactor`), expanded the Field Guide to **25 guided experiments** (`exp_22_phwr_natural_uranium`, `exp_23_vhtr_process_heat`, `exp_24_rbmk_positive_void`, `exp_25_gen_iv_portfolio`) and updated Tab 6 (`ReactorAtlasView`) to track all **11/11 live reactor archetypes** across Thermal and Fast spectra.
- Added `Part2DemosEndToEndGameTests` (8 new in-world GameTests on `megaplant.snbt` exercising all 7 new demos plus a single-player multi-criterion completion of `exp_25_gen_iv_portfolio` across LFR, GFR, and SCWR).
- Verified `./gradlew runData --offline` (578 files), `./gradlew test --rerun --offline` (75/75 passed), `./gradlew runGameTestServer --offline` (77/77 passed in 18.23 s), and `./gradlew build --offline` (9 tasks OK). All exited 0.

### WP-22

- 2026-12-26 UTC · Released official **`2.0.0`** (MIT License, zero external dependencies). Added `/nucleolab gif_park` (`GifParkBuilder`), building an illuminated `35×43×16` walkable Generation-IV International Forum Exhibition Park running all **six official GIF Gen-IV systems** (`VHTR`, `MSR`, `SFR`, `LFR`, `GFR`, `SCWR`) live side-by-side with obstruction checks and zero free progress, verified end-to-end in `GifParkGameTests`.
- Added `AllElevenPlantsPerformanceTest`, benchmarking all **11 real-world reactor archetypes + 11 power islands** concurrently for 3,000 timed steps (after 2,000 warm-up steps) with exact deterministic replay: **mean `0.017148 ms`**, `P50 0.0171 ms`, `P95 0.0249 ms`, `P99 0.0649 ms`, `max 0.4017 ms` (`0.050%` of a 50 ms tick budget).
- Full clean offline verification: `python tools/generate_textures.py` + `./gradlew clean runData test runGameTestServer build --offline` exited 0 in 1m 50s (16/16 tasks executed, 578 generated files, 76/76 JUnit, 78/78 GameTests in 18.55 s).
- Release JAR inspection & isolated runtime verification: `build/libs/nucleolab-2.0.0.jar` (`1,175,850` bytes, `1,087` entries, `309` classes, `131` deterministic 16×16 PNGs, `856` matched `en_us`/`zh_cn` keys, `META-INF/LICENSE` included) passed all **78/78** required GameTests in `7.147 s` (exit 0) as the sole mod under `.local/jarcheck-200/mods/`, with class loading traced directly to `nucleolab-2.0.0.jar`. Exported standalone source archive `build/nucleolab-2.0.0-source.zip`.

### WP-23

- 2026-12-26 UTC · Released **`2.1.0`** completing the remaining real-world fission reactor families with authentic nuclear physics and monumental Steve-scale proportions (1 block = 1 m):
  1. **British $\text{CO}_2$-Cooled Graphite Magnox / AGR** (`CoolantType.CARBON_DIOXIDE`, `ReactorArchetype.MAGNOX_AGR`, `/nucleolab demo magnox_plant`): towering `9 × 13 × 9` prestressed vessel + 9 roof CRDM towers (`17 m`), authentic Magnox Natural-U (`670 K / 2.4 MPa / 860 K trip`) vs AGR LEU (`900 K / 4.0 MPa / 1040 K trip`) Boudouard $\text{C}+\text{CO}_2\rightleftharpoons 2\text{CO}$ temperature ceiling, and full-power online refueling. Also corrected `fuelDepletion` to scale with specific power (`thermalMW / (140.0 * scalePowerFactor)`) so giant vessels burn proportionally to fuel volume.
  2. **Integral Small Modular Reactor (SMR)** (`ReactorArchetype.SMR_INTEGRAL`, `LoopTopology.INTEGRAL_PASSIVE`, `/nucleolab demo smr_plant`): slender `5 × 13 × 5` integral pressure vessel housing internal `STEAM_GENERATOR` & `PRESSURIZER` modules above the lower core, zero external primary piping, passive buoyant natural circulation (`0.90` nominal flow, subcooled `15.5 MPa`), routing clean secondary steam directly to a `5 × 5 × 11` turbine and `15 × 21 × 15` cooling tower.
  3. **Dedicated Plutonium / Isotope Production Reactor** (`ReactorPurpose.PRODUCTION_BREEDER`, `/nucleolab demo production_reactor`): monumental `9 × 11 × 9` fast `MOX` + 40-column thick `FERTILE_BLANKET` irradiation pile (`BR > 1.20`), omitting an electrical turbine and rejecting thermal load straight into a `15 × 21 × 15` hyperbolic cooling tower while breeding a `pu239` sample into controller slot 0 alongside a Nuclide Analyzer.
- Expanded Field Notes to **27 guided experiments** (`exp_26_magnox_agr_co2`, `exp_27_smr_and_production`), **9 coolants**, and **13/13 live Reactor Atlas archetypes** (9 Thermal + 4 Fast). Added `MagnoxSmrProductionPhysicsTest` (3 JUnit suites), `MagnoxSmrProductionGameTests` (4 monumental in-world tests on `megaplant.snbt`), and upgraded `AllElevenPlantsPerformanceTest` to benchmark all **13 archetypes + 13 power islands** concurrently: **mean `0.019525 ms`**, `P50 0.0155 ms`, `P95 0.0329 ms`, `P99 0.0616 ms`, `max 0.3276 ms` (`0.066%` of a 50 ms tick).
- Full clean offline verification: `./gradlew clean runData test runGameTestServer build --offline` exited 0 in `1m 51s` (16/16 tasks executed, `580` generated files, **79/79** JUnit, **82/82** GameTests in `17.51 s`).
- Release JAR inspection & isolated runtime verification: `build/libs/nucleolab-2.1.0.jar` (`1,193,328` bytes, `1,090` entries, `310` classes, `131` deterministic 16×16 PNGs, `884` matched `en_us`/`zh_cn` keys, `META-INF/LICENSE` included) passed all **82/82** required GameTests in `7.846 s` (exit 0) as the sole mod under `.local/jarcheck-210/mods/`, with class loading traced directly to `nucleolab-2.1.0.jar`. Exported standalone source archive `build/nucleolab-2.1.0-source.zip`.

### WP-24

- 2026-12-26 UTC · Authorized `3.0.0-alpha` Part 1 (`WP-24`–`WP-27`) and built the pure-Java Grand Fusion Experimental Facility physics kernel (`com.nucleolab.physics.fusionlab.*`: `ConfinementCategory`, `MagnetTechnology`, `FusionPlasmaFuel`, `FusionArchetype`, `McfFacilitySpec`, `McfControlInput`, `McfFacilityState`, `McfFacilitySimulator`, `IcfPulseSimulator`, `CraftTestbedSimulator`).
- Covers all **10 real-world experimental fusion routes** (7 MCF: Superconducting Tokamak, HTS Compact High-Field Tokamak, Copper-Coil Pulsed Tokamak, Stellarator, Spherical Tokamak, Reversed-Field Pinch, Tandem Magnetic Mirror; 2 ICF: Laser ICF & Z-Pinch; 1 Engineering Platform: CRAFT), explicitly distinguishing scientific $Q_{\text{plasma}}$ / $Q_{\text{target}}$ from wall-plug $Q_{\text{wall}}$.
- Verified `./gradlew runData test runGameTestServer build --offline`: `580` generated files, **85/85** JUnit (including 6 new `FusionFacilityPhysicsTest` suites + `ArchitectureGuardTest`), **82/82** GameTests (`18.24 s`), exit 0.

### WP-25

- 2026-12-26 UTC · Implemented 1:1 realistic Steve-scale monumental Tokamak engineering hardware (`com.nucleolab.fusionlab.*`: 10 new blocks — `fusion_facility_controller`, `fusion_cryostat_wall`, `fusion_toroidal_coil`, `hts_rebco_coil`, `copper_tf_coil`, `twisted_stellarator_coil`, `central_solenoid_block`, `tungsten_divertor_block`, `nbi_heating_injector`, `cryo_plant_unit`), `FusionFacilityScanner`, `FusionFacilityControllerBlockEntity`, `FusionFacilityScreen` (Lawson plot + explicit `RESEARCH` experimental badge + dual $Q_{\text{plasma}}$ vs $Q_{\text{wall}}$ + divertor heat flux & coil thermal telemetry), and pure-NeoForge 3D `FusionFacilityRenderer` (Miller D-shaped elongated plasma with $q=3$ helical filaments, glowing tungsten divertor strike ring, and tangential NBI beam).
- Generated 18 deterministic 16×16 industrial textures via `tools/generate_textures.py` (`149` total PNGs), added survival recipes, cryostat shielding profiles, and `GrandTokamakGameTests` (3 monumental in-world tests on `megaplant.snbt` verifying `15×11×15` ITER/EAST cryo interlock + D-T burning plasma $Q_{\text{plasma}} \ge 5$ & $Q_{\text{wall}} < Q_{\text{plasma}}$, `9×7×9` compact 12 T REBCO SPARC $Q_{\text{plasma}} \ge 2$, and `11×7×11` cryo-free Copper-Coil J-TEXT Joule thermal pulse stop).
- Verified `python tools/generate_textures.py` + `./gradlew runData test runGameTestServer build --offline`: `640` generated files, **85/85** JUnit, **85/85** GameTests (`18.99 s`), exit 0.

### WP-26

- 2026-12-26 UTC · Extended `FusionFacilityRenderer` with four authentic pure-NeoForge 3D plasma geometries: **W7-X/LHD 5-fold helical non-planar twisted Stellarator ribbon**, **NSTX-U/MAST-U plump cored-apple Spherical Tokamak ($\kappa=1.92, \delta=0.48$)**, **KTX/RFX Reversed-Field Pinch with counter-rotating edge filaments visualizing $F < 0$**, and **GDT/WHAM Tandem Magnetic Mirror linear spindle pinched at high-field end-plug throats with loss-cone jets**.
- Added `AlternativeMcfGameTests` (4 monumental in-world tests on `megaplant.snbt` verifying `15×9×15` Stellarator external-heating requirement + zero-current disruption immunity, `11×9×11` Spherical Tokamak low aspect ratio & $>14\%$ $\beta$, `13×5×13` RFP edge reversal $F < 0$, and `7×7×15` Tandem Mirror $R_m = 2.5 \to 8.0$ loss-cone & confinement response).
- Verified `./gradlew runData test runGameTestServer build --offline`: `640` generated files, **85/85** JUnit, **89/89** GameTests (`18.45 s`), exit 0.

### WP-27

- 2026-12-26 UTC · Released **`3.0.0-alpha`** (Grand Fusion Part 1 complete, MIT License, zero external dependencies). Added 8 walkable 1:1 MCF flagship demonstration commands (`/nucleolab demo iter_tokamak`, `east_tokamak`, `sparc_tokamak`, `jtext_tokamak`, `stellarator_w7x`, `spherical_tokamak`, `rfp_ktx`, `magnetic_mirror`) with obstruction protection, charged grid FE arrays, glowing signs, and zero free discovery on placement.
- Expanded Field Notes to **7 tabs** (adding Tab 7 `FusionAtlasView` / 「聚变图谱」 covering all 10 real-world fusion routes with domestic & international reference facilities and explicit non-commercial experimental framing) and **5 stages / 30 guided experiments** (`exp_28_grand_tokamak`, `exp_29_stellarator_and_st`, `exp_30_rfp_and_mirror`), keeping `PlayerDiscoveryData` backward-compatible with `0.1.0-mvp`–`2.1.0` saves (`fusion_archetypes` defaults to empty).
- Added `FusionPerformanceTest` (10-fusion-route concurrent warm-JVM benchmark, `n = 3,000` with exact deterministic replay: **mean `0.005382 ms`**, `P50 0.0042 ms`, `P95 0.0074 ms`, `P99 0.0189 ms`, `max 0.1648 ms`) and `FusionPart1EndToEndGameTests` (4 monumental end-to-end tests exercising all 8 MCF demos, `exp_28`–`exp_30`, Tab 7 Fusion Atlas persistence, `unlock_all`, and `reset`).
- Full clean offline verification: `./gradlew clean runData test runGameTestServer build --offline` exited 0 in `1m 59s` (16/16 tasks executed, `643` generated files, **86/86** JUnit, **93/93** GameTests in `22.62 s`).
- Release JAR inspection & isolated runtime verification: `build/libs/nucleolab-3.0.0-alpha.jar` (`1,343,339` bytes, `1,207` entries, `344` classes, `149` deterministic 16×16 PNGs, `1,006` matched `en_us`/`zh_cn` keys, `META-INF/LICENSE` included) passed all **93/93** required GameTests in `9.737 s` (exit 0) as the sole mod under `.local/jarcheck-30a/mods/`, with class loading traced directly to `nucleolab-3.0.0-alpha.jar`. Exported standalone source archive `build/nucleolab-3.0.0-alpha-source.zip`.

### WP-28

- 2026-12-26 UTC · Authorized `3.0.0` Official Part 2 (`WP-28`–`WP-30`) and built the 1:1 realistic Steve-scale **`11×11×11` Laser ICF Target Chamber Sphere** (NIF / 神光 SG-III / LMJ 10-meter chamber scale): 5 new blocks (`laser_icf_controller`, `target_chamber_hull`, `laser_beamline_port`, `hohlraum_target_pedestal`, `pulsed_capacitor_bank`), `LaserIcfScanner`, `LaserIcfControllerBlockEntity`, `LaserIcfScreen` (explicit `Q_target` vs `Q_wall` bars + Indirect Gold Hohlraum vs Direct Drive toggle), and pure-NeoForge 3D `LaserIcfRenderer` (suspended gold Hohlraum + converging 351 nm UV violet laser beams + expanding implosion shockwave flash).
- Generated 8 deterministic 16×16 textures (`tools/generate_textures.py`), added survival recipes, concrete-grade sphere shielding, and `LaserIcfGameTests` verifying Hohlraum interlock, NIF scientific target ignition (`Q_target > 1.2`) vs honest wall-plug reality (`Q_wall < 0.025`, `E_wall > 250 MJ`), transient 14.1 MeV neutron pulse, and Indirect Hohlraum vs Direct Drive symmetry contrast.
- Verified `python tools/generate_textures.py` + `./gradlew runData test runGameTestServer build --offline`: `673` generated files, **86/86** JUnit, **94/94** GameTests (`23.80 s`), exit 0.

### WP-29

- 2026-12-26 UTC · Built the remaining two 1:1 realistic Steve-scale fusion facilities:
  1. **Sandia Z-Pinch Pulsed-Power Deck (`13×7×13`)**: 3 new blocks (`z_pinch_controller`, `marx_transmission_line`, `z_pinch_wire_array`), radial wheel scanner, `ZPinchScreen` reporting exact SI $B_\theta = \mu_0 I / (2\pi r)$ and pinch pressure $P_B$ (MBar), and pure-NeoForge 3D `ZPinchRenderer` animating 12 radial Marx flashover lightning arcs crushing a glowing central cylindrical pinch column.
  2. **CRAFT (夸父) Fusion Engineering Research Hall (`15×9×13`)**: 4 new blocks (`craft_platform_controller`, `magnet_quench_bay`, `divertor_heat_testbed`, `blanket_breeding_rig`), explicitly non-burning (zero `RadiationEmitter`, zero fusion plasma radiation), `CraftPlatformScreen` evaluating all 3 engineering qualification pillars (superconducting magnet quench margin under 4.2 K cryo, tungsten divertor `10–20 MW/m²`, lithium tritium blanket `TBR ≥ 1.05`), and 3D `CraftPlatformRenderer`.
- Generated 12 deterministic 16×16 textures (`tools/generate_textures.py`, `169` total PNGs), added survival recipes, and added `ZPinchAndCraftGameTests` (2 monumental in-world tests verifying exact `4800 T / 91.7 MBar` at `24 MA / 1 mm` + exact `4.0×` $I^2$ scaling, and CRAFT cryo-interlock + 3-pillar pass + zero emitters in the hall).
- Verified `python tools/generate_textures.py` + `./gradlew runData test runGameTestServer build --offline`: `715` generated files, **86/86** JUnit, **96/96** GameTests (`24.18 s`), exit 0.

### WP-30

- 2026-12-26 UTC · Released official **`3.0.0`** (MIT License, zero external dependencies), completing all **10/10 live fusion routes** alongside all **13/13 live fission reactors**!
- Flipped `LASER_ICF`, `Z_PINCH`, and `CRAFT_ENGINEERING` to live in `FusionArchetype`, added 3 walkable 1:1 demos (`/nucleolab demo laser_icf_nif`, `z_pinch`, `craft_platform`), added `/nucleolab fusion_park` (`FusionParkBuilder`, illuminated `35×42×12` exhibition boulevard running 6 live stations across MCF, ICF, and CRAFT with promenade & structure obstruction checks and zero free progress), and completed Stage 5 experiments `exp_31_laser_icf_ignition`, `exp_32_z_pinch_pressure`, and `exp_33_craft_engineering` (**33 total experiments**).
- Added `FusionPart2ReleaseGameTests` (3 monumental end-to-end tests exercising all 3 new demos, `exp_31`–`exp_33`, 10/10 Fusion Atlas, 33/33 `unlock_all`, and `/nucleolab fusion_park` obstruction check & all 6 live exhibition stations).
- Full clean offline verification: `./gradlew clean runData test runGameTestServer build --offline` exited 0 in `2m 8s` (16/16 tasks executed, `718` generated files, **86/86** JUnit, **99/99** GameTests in `29.34 s`).
- Clean-build benchmarks: `FusionPerformanceTest` (10 fusion routes) **mean `0.004440 ms`** (`P95 0.0072 ms`, exact replay); `AllElevenPlantsPerformanceTest` (13 fission stations) **mean `0.027858 ms`** (`P95 0.0377 ms`, exact replay).
- Release JAR inspection & isolated runtime verification: `build/libs/nucleolab-3.0.0.jar` (`1,473,962` bytes, `1,327` entries, `369` classes, `169` deterministic 16×16 PNGs, `1,099` matched `en_us`/`zh_cn` keys, `META-INF/LICENSE` included) passed all **99/99** required GameTests in `11.29 s` (exit 0) as the sole mod under `.local/jarcheck-300/mods/`, with class loading traced directly to `nucleolab-3.0.0.jar`. Exported standalone source archive `build/nucleolab-3.0.0-source.zip`.

### WP-31

- 2026-12-26 UTC · Authorized Milestone `4.0.0` (Unified 3-Generation Radiation Detector & Gamma Spectroscopy Tech Tree: Part 1 `4.0.0-alpha` `WP-31`–`WP-34` Scintillation Detectors + MCA + optional Create/AE2/Tinkers soft compat; Part 2 `4.0.0` `WP-35`–`WP-37` Gas & 77 K HPGe).
- Added Tritium `h3` (`12.32 a`, `5.68 keV` mean β⁻ / `18.6 keV` endpoint → stable `he3`) to `NuclideRegistry` (**33 core nuclides**), complete with bilingual guide notes and discovery advancement.
- Built the 100% pure-Java detector & gamma spectroscopy kernel (`com.nucleolab.physics.detector`: `DetectorFamily`, `GrowthRoute`, `PhotodetectorType`, `DetectorFault`, `DetectorArchetype` [10-entry unified catalog], `CrystalGrowthSimulator`, `OpticalChainModel`, `McaCalibration`, `GammaSpectrumSimulator`) plus comprehensive `DetectorPhysicsTest` verifying all 6 failure mechanisms, spectral PMT/SiPM matching, Fresnel/TIR optical coupling loss, NaI hygroscopic deliquescence, exact `477.3 keV` Compton edge, `Cs-137`+`Co-60` 2-point calibration & unknown isotope identification, `LYSO(Ce)` natural `Lu-176` self-background, and LSC `H-3`/`C-14` counting.
- Verified `./gradlew runData --offline` + `./gradlew test runGameTestServer build --offline`: `719` generated files, **90/90** JUnit (including `ArchitectureGuardTest`), **99/99** GameTests (`21.15 s`), exit 0.

### WP-32

- 2026-12-26 UTC · Built the full Scintillation Detector fabrication & optical assembly pipeline (`com.nucleolab.detector`): 3 persistent item `DataComponentType`s (`ScintillatorCrystalComponent`, `DetectorProbeComponent`, `SpectrumReportComponent`), 17 scientific materials/intermediates/probes/cards, 6 cleanroom & furnace blocks (`crystal_furnace_controller`, `crystal_furnace_casing`, `crystal_puller_head`, `polymerization_bench`, `optical_polishing_bench`, `glovebox_assembly_bench`), 4 interactive consoles, pure-NeoForge 3D `CrystalFurnaceRenderer`, 27 deterministic 16×16 PNGs (`196` total), and live unsealed `NaI(Tl)` moisture deliquescence tracking.
- Added `CrystalFabricationGameTests` (2 end-to-end in-world GameTests verifying organic deoxygenation vs oxygen quenching, LSC vial prep, `3×5×3` Bridgman `NaI(Tl)` growth, off-gradient polycrystal cracking, Czochralski puller-head interlock & `LYSO(Ce)` growth, optical polishing + $\text{BaSO}_4$, glovebox silicone-grease FWHM impact, and unsealed `NaI(Tl)` rain deliquescence ruin vs hermetic survival).
- Verified `python tools/generate_textures.py` + `./gradlew runData --offline` + `./gradlew test runGameTestServer build --offline`: `802` generated files, **90/90** JUnit, **101/101** GameTests (`21.04 s`), exit 0.

### WP-33

- 2026-12-26 UTC · Built the `3×3×3` Low-Background Lead-Shielded Multi-Channel Analyzer (MCA) Gamma Spectrometer (`mca_spectrometer_controller`, `mca_lead_castle`, `McaCastleScanner`, `McaSpectrometerBlockEntity`, live 256-bin Linear/Log `McaSpectrometerScreen`, pure-NeoForge 3D `McaCastleRenderer`) and the portable `handheld_gamma_spectrometer` (RIID) item, plus 4 deterministic 16×16 PNGs (`200` total) and `ShieldingProfile.LEAD` registration for `mca_lead_castle`.
- Added `McaSpectrometerGameTests` (2 end-to-end in-world GameTests verifying `3×3×3` Lead Castle scanning, uncalibrated refusal, mandatory `Cs-137` + `Co-60` 2-point calibration, unknown `K-40` identification & `SpectrumDataCard` export, PMT `+3%` HV drift failure, Plastic `477.3 keV` Compton-edge-only behavior, `LYSO(Ce)` natural `Lu-176` empty-chamber self-background, `LSC` `H-3`/`C-14` counting, and unshielded ambient-light flooding without a light-tight housing).
- Verified `python tools/generate_textures.py` + `./gradlew runData --offline` + `./gradlew test runGameTestServer build --offline`: `821` generated files, **90/90** JUnit, **103/103** GameTests (`19.90 s`), exit 0.

### WP-34

- 2026-12-26 UTC · Released **`4.0.0-alpha`** (Unified 3-Generation Detector Tech Tree Part 1 complete — all 6 scintillation detector routes + MCA spectroscopy + Handheld RIID, MIT License, zero mandatory dependencies).
- Added cross-mod `LabItemTags` (`c:storage_blocks/lead`, `c:ores/lead`, `c:dusts/borax`, `nucleolab:scintillator_probes`, `nucleolab:photodetectors`, `nucleolab:inert_gases`) and 8 `neoforge:mod_loaded` conditional soft-compat recipes (`compat/create/*`, `compat/ae2/*`, `compat/tconstruct/*`), verified to load cleanly without any external mods installed.
- Expanded Field Notes to **8 tabs** (adding Tab 8 `DetectorAtlasView` / 「探测图谱」 covering all 10 detectors across Gas, Scintillator, and 77 K HPGe) and **6 stages / 37 guided experiments** (`exp_34_plastic_and_lsc`, `exp_35_crystal_growth_and_optics`, `exp_36_mca_calibration_and_id`, `exp_37_high_z_lyso_bgo`), keeping `PlayerDiscoveryData` backward-compatible with `0.1.0-mvp`–`3.0.0` saves (`detector_archetypes` defaults to empty).
- Added walkable `/nucleolab demo detector_lab` (`DetectorDemoBuilder`) with obstruction checks, zero free progress, preloaded Bridgman/Czochralski furnaces, cleanroom benches, `3×3×3` Lead Castle MCA, and a comparison barrel containing both calibrated probes and diagnostic faulty probes (uncoupled & open-housing NaI).
- Added `DetectorPerformanceTest` (6 live scintillator 256-bin MCA routes, `n = 3,000`, bit-for-bit exact replay: **mean `0.141205 ms`**, `P50 0.1177 ms`, `P95 0.2961 ms`, `P99 0.4566 ms`, `max 5.7050 ms`) and `DetectorPart1EndToEndGameTests`.
- Full clean offline verification: `./gradlew clean runData test runGameTestServer build --offline` exited 0 in `1m 41s` (`847` generated files, `0` stale, **92/92** JUnit, **104/104** GameTests in `22.27 s`).
- Release JAR inspection & isolated runtime verification: `build/libs/nucleolab-4.0.0-alpha.jar` (`1,735,567` bytes, `1,556` entries, `422` classes, `200` deterministic 16×16 PNGs, `1,316` matched `en_us`/`zh_cn` keys, `META-INF/LICENSE` included) passed all **104/104** required GameTests in `13.95 s` (exit 0) as the sole mod under `.local/jarcheck-40a/mods/`, with class loading traced directly to `nucleolab-4.0.0-alpha.jar`. Exported standalone source archive `build/nucleolab-4.0.0-alpha-source.zip`.

### WP-35

- 2026-12-26 UTC · Built the complete three-class Gas-Filled Detector engineering line (Ionization Chamber, P-10 Proportional Counter, Crafted Halogen/Organic G-M Tube): pure-Java `GasDetectorSimulator` (6-region `0–1500 V` gas multiplication & plateau curve, Guard Ring fA dark current, Scheme A / Scheme B / Electrometer DC wiring, electrode burr, anode eccentricity, vacuum bakeout, leak check, P-10 CH₄ ratio, and dead-time $m = n/(1+n\tau)$ loss), 11 new gas detector items (`GasDetectorComponent`, `GasDetectorItem`), `gas_tube_fabricator` (with `FluidHandler` compat), `gas_detector_test_bench` (live 60-point HV plateau console + 3D `GasBenchRenderer`), and 15 deterministic 16×16 PNGs (`215` total). Flipped `IONIZATION_CHAMBER` and `PROPORTIONAL_COUNTER` to live (`9/10` live Detector Atlas).
- Added `GasDetectorPhysicsTest` (3 JUnit suites) and `GasDetectorGameTests` verifying guarded vs unguarded Ion Chamber fA dark current & zero dead-time, Proportional P-10 Scheme A cap vs Scheme B `-HV`, Halogen G-M plateau & high-flux dead-time loss, and unquenched continuous breakdown.
- Verified `python tools/generate_textures.py` + `./gradlew runData --offline` + `./gradlew test runGameTestServer build --offline`: `890` generated files, **95/95** JUnit, **105/105** GameTests (`27.67 s`), exit 0.

### WP-36

- 2026-12-26 UTC · Built the `3×3×4` **77 K Liquid-Nitrogen Cooled `HPGe` Semiconductor Gamma Spectrometer** (`HpgeDetectorSimulator`, `HpgeCryostatScanner`, `hpge_cryostat_controller`, `ln2_dewar_tank`, `hpge_detector_head`, `liquid_nitrogen_canister`, `hpge_crystal_core`, dual-view `HpgeSpectrometerScreen` with `180–192 keV` HPGe vs NaI doublet zoom, pure-NeoForge 3D `HpgeCryostatRenderer` with frost vapor plume, and 7 deterministic 16×16 PNGs -> `222` total). Flipped `HPGE_SEMICONDUCTOR` to live (**10/10 Live Unified Detector Atlas**!).
- Added `HpgePhysicsTest` and `HpgeSpectrometerGameTests` verifying warm 295 K HV thermal-leakage interlock, LN₂ Dewar cooling to `77.4 K`, `~0.19%` FWHM at `662 keV`, clean `U-235` (`185.7 keV`) vs `Ra-226` (`186.2 keV`) doublet splitting, and `SpectrumDataCard` report export.
- Verified `python tools/generate_textures.py` + `./gradlew runData --offline` + `./gradlew test runGameTestServer build --offline`: `916` generated files, **96/96** JUnit, **106/106** GameTests (`26.80 s`), exit 0.

### WP-37

- 2026-12-26 UTC · Released official **`4.0.0`** (Complete Unified Three-Generation Radiation Detector Tech Tree — all **10/10** detectors live, **40** guided experiments, **33** core nuclides, MIT License, zero mandatory dependencies).
- Added walkable `25 × 20 × 7` `/nucleolab detector_park` (`DetectorParkBuilder`) featuring Wing 1 Gas-Filled Hall (Fabricator + 3 live HV Plateau Benches: Ion Chamber `180 V`, P-10 Proportional `620 V`, Halogen G-M `1050 V` + faulty comparison tubes), Wing 2 Scintillation Foundry (Bridgman & Czochralski `3×5×3` furnaces + Polymerization/Polishing/Glovebox line), and Wing 3 Side-by-Side Resolution Showdown (`3×3×3` Lead Castle `NaI(Tl)` returning `"u235_or_ra226"` right next to `3×3×4` 77 K LN₂ `HPGe` cleanly splitting `U-235 185.7 keV` vs `Ra-226 186.2 keV`).
- Added Stage 6 Part 2 experiments `exp_38_gas_detectors_and_plateau`, `exp_39_hpge_cryo_resolution`, and `exp_40_three_gen_detector_mastery` (**40 total**), 3 bilingual encyclopedia articles, and 6 more `neoforge:mod_loaded` soft-compat recipes (**14 total**: 5 Create + 5 AE2 + 4 Tinkers' Construct).
- Upgraded `DetectorPerformanceTest` to benchmark **all 10/10 live detectors concurrently** (`n = 3,000`, bit-for-bit exact deterministic replay): **mean `0.231788 ms`**, `P50 0.1865 ms`, `P95 0.5229 ms`, `P99 0.7189 ms`, `max 11.1071 ms` (`0.46%` mean / `1.05%` P95 of a 50 ms tick). Also verified `FusionPerformanceTest` (**mean `0.004579 ms`**) and `AllElevenPlantsPerformanceTest` (**mean `0.020922 ms`**).
- Added `DetectorPart2ReleaseGameTests` verifying `/nucleolab detector_park` obstruction check, zero free discoveries, all 3 wings valid, `exp_38`/`exp_39`/`exp_40`, honest `NaI(Tl)` `"u235_or_ra226"` vs `77 K HPGe` `"u235"` & `"ra226"` side-by-side split, `unlock_all` (`40/40` experiments, `10/10` Detector Atlas), and `reset`.
- Full clean offline verification: `./gradlew clean runData test runGameTestServer build --offline` exited 0 in `2m 2s` (`16/16` tasks executed, `932` generated files, `0` stale, **96/96** JUnit, **107/107** GameTests in `26.41 s`).
- Release JAR inspection & isolated runtime verification: `build/libs/nucleolab-4.0.0.jar` (`1,891,528` bytes, `1,692` entries, `452` classes, `222` deterministic 16×16 PNGs, `1,420` matched `en_us`/`zh_cn` keys, `META-INF/LICENSE` included, 14 `neoforge:mod_loaded` compat recipes) passed all **107/107** required GameTests in `10.80 s` (exit 0, `FROM_JAR=360`, `FROM_BUILD_CLASSES=0`) as the sole mod under `.local/jarcheck-400/mods/`. Exported standalone source archive `build/nucleolab-4.0.0-source.zip`.

### WP-38

- 2026-12-26 UTC · Built the pure-Java Semiconductor Detector physics kernel (`com.nucleolab.physics.detector.SemiconductorDetectorSimulator`) covering **Gold-Silicon Surface Barrier (SBD)**, **Silicon PIN Diode**, and **CVD Diamond** (`5.47 eV` wide-bandgap, `450 K` high-temp & `120×` high-fluence radiation hardness, single-crystal `scCVD` vs polycrystalline `pCVD` carrier trapping), plus upgraded `HpgeDetectorSimulator` with **Dewar high-vacuum failure interlock**, **P-Type Coaxial vs N-Type Thin-Window (`5.9 keV Fe-55`)**, and **77 K LN₂ vs 95 K Mechanical Electrocooler** microphonic FWHM trade-off.
- Added **`am241`** (`5.486 MeV` α + `59.5 keV` γ → `np237` → existing `pa233` chain) and **`fe55`** (`5.90 keV` Mn K-α X-ray → stable `mn55`) to `NuclideRegistry` (**35 core nuclides**), expanded `DetectorArchetype` from `10` to **13 unified entries** (`3` Gas + `6` Scintillators + `4` Semiconductors), updated Tab 8 `DetectorAtlasView` row scaling for 7 right-column cards, and added `SemiconductorPhysicsTest` (3 suites) + extended `HpgePhysicsTest`.
- Verified `./gradlew runData --offline` (`938` generated files, `0` stale) + `./gradlew test runGameTestServer build --offline`: **100/100** JUnit, **107/107** GameTests (`28.01 s`), exit 0.

### WP-39

- 2026-12-26 UTC · Built the complete 4-tier Semiconductor Detector fabrication & calibration line (`com.nucleolab.detector`): `SemiconductorDetectorComponent` + `SemiconductorDetectorItem` (with live SBD bare-touch surface contamination demo), 11 semiconductor items (`n_type_silicon_wafer`, `high_resistivity_silicon_wafer`, `gold_evaporation_target`, `sio2_passivation_film`, `dopant_implant_kit`, `methane_hydrogen_gas`, `diamond_seed_substrate`, `sc_cvd_diamond_wafer`, `poly_cvd_diamond_wafer`, `charge_sensitive_preamp`, `semiconductor_detector_assembly`), **`3×3×3` Microwave Plasma CVD Diamond Reactor** (`cvd_reactor_controller`, `cvd_chamber_casing`, `CvdReactorScanner`, `CvdReactorRenderer` with glowing magenta $\text{H}_2/\text{CH}_4$ plasma dome, `CvdReactorScreen`), **Cleanroom Lithography & Fab Bench** (`semiconductor_fab_bench`, `SemiconductorFabScreen`), **Bias, I-V Leakage & CSPA Test Bench** (`semiconductor_test_bench`, `SemiconductorTestBenchScreen`, `SemiconductorBenchRenderer`), and **17 deterministic 16×16 PNGs** (`239` total).
- Upgraded `HpgeCryostatBlockEntity` & `HpgeSpectrometerScreen` with **Dewar high-vacuum integrity & breach interlock**, **P-Type Coaxial vs N-Type Thin-Window (`Fe-55 5.9 keV`)**, and **77 K LN₂ vs 95 K Mechanical Electrocooler** modes. Flipped `SBD_SILICON`, `SI_PIN`, and `CVD_DIAMOND` to `live = true` (**13/13 Live Unified Detector Atlas!**).
- Added `SemiconductorDetectorGameTests` verifying `3×3×3` MPCVD `scCVD` vs `pCVD`, SBD `Am-241` α + CSPA vs DC Electrometer failure, Si PIN `Fe-55` 5.9 keV + missing $\text{SiO}_2$ passivation + 450 K collapse, `scCVD` Diamond 450 K & 120× beam radiation-hardness survival vs `pCVD` traps, and HPGe Dewar vacuum trip / N-Type `Fe-55` / Electrocooler.
- Verified `python tools/generate_textures.py` + `./gradlew runData --offline` (`989` generated files, `0` stale) + `./gradlew test runGameTestServer build --offline`: **100/100** JUnit, **108/108** GameTests (`26.80 s`), exit 0.

### WP-40

- 2026-12-26 UTC · Released official **`4.1.0`** (Complete 13/13 Three-Generation Radiation Detector Tech Tree — 3 Gas + 6 Scintillators + 4 Semiconductors [SBD, Si PIN, CVD Diamond & P/N-Type Dewar-Vacuum HPGe], **42** guided experiments, **35** core nuclides, **20** optional Create/AE2/Tinkers' soft-compat recipes, MIT License, zero mandatory dependencies).
- Expanded `/nucleolab detector_park` (`25 × 20 × 7`) with Wing 4 Semiconductor Cleanroom & CVD Vault (`3×3×3` Microwave Plasma CVD Diamond Reactor + `semiconductor_fab_bench` + 3 live `semiconductor_test_bench` stations: Au-Si SBD `@ -60 V Am-241`, Si PIN `@ -160 V Fe-55`, and scCVD Diamond `@ -250 V 450 K Am-241` + faulty comparison chip barrel).
- Added Stage 6 experiments `exp_41_semiconductor_sbd_pin_diamond` and `exp_42_full_semiconductor_and_hpge` (**42 total**), 2 bilingual encyclopedia articles, and 6 more `neoforge:mod_loaded` soft-compat recipes (**20 total**: 7 Create + 7 AE2 + 6 Tinkers' Construct).
- Upgraded `DetectorPerformanceTest` to benchmark **ALL 13/13 live detectors concurrently** (`n = 3,000`, bit-for-bit exact deterministic replay): **mean `0.242084 ms`**, `P50 0.1933 ms`, `P95 0.5318 ms`, `P99 0.8895 ms`, `max 9.5399 ms` (`0.48%` mean / `1.06%` P95 of a 50 ms tick). Also confirmed `FusionPerformanceTest` (`mean 0.005175 ms`) and `AllElevenPlantsPerformanceTest` (`mean 0.023194 ms`).
- Full clean offline verification: `./gradlew clean runData test runGameTestServer build --offline` exited 0 in `2m 4s` (`16/16` tasks executed, `1,003` generated files, `0` stale, **100/100** JUnit, **108/108** GameTests in `25.87 s`).
- Release JAR inspection & isolated runtime verification: `build/libs/nucleolab-4.1.0.jar` (`2,017,367` bytes, `1,806` entries, `478` classes, `239` deterministic 16×16 PNGs, `1,520` matched `en_us`/`zh_cn` keys, `META-INF/LICENSE` included, 20 `neoforge:mod_loaded` compat recipes) passed all **108/108** required GameTests in `11.73 s` (exit 0, `FROM_JAR=381`, `FROM_BUILD_CLASSES=0`) as the sole mod under `.local/jarcheck-410/mods/`. Exported standalone source archive `build/nucleolab-4.1.0-source.zip`.

### WP-41

- 2026-12-26 UTC · Built the pure-Java `5.0.0` Neutron Detection, NIM Nuclear Electronics, and Safety-Grade Nuclear I&C physics kernel (`com.nucleolab.physics.ic`: `NeutronDetectorSimulator`, `NimElectronicsSimulator`, `NuclearIcControllerSimulator`), expanded `NuclideRegistry` to **36 core nuclides** with **`au198`** (`411.8 keV` γ → stable `hg198` for Gold-Foil Neutron Activation Analysis + `HPGe` peak recognition), and expanded `DetectorArchetype` to **17 unified entries** (adding `he3_proportional`, `fission_chamber`, `clyc_psd`, `activation_foil`, with balanced 9+8 layout in Tab 8 `DetectorAtlasView`).
- Added `NeutronAndNimPhysicsTest` and `NuclearIcPhysicsTest`, verifying Bonner Sphere energy peaks (0"/5"/12" PE), Fission Chamber `>10⁶:1` γ rejection vs `³He` saturation, CLYC PSD FOM `>2.2`, Gold-197 activation flux reconstruction & `HPGe Au-198` ID, NIM shaping time $\tau$ ENC noise minimum vs high-rate pile-up, PET 511 keV LYSO vs CsI True/Random coincidence ratio, Plastic+HPGe `>85%` cosmic veto, safety-grade `2-out-of-3` RPS voting, and closed-loop Auto-CRDM PID with Rod Withdrawal Prohibit (RWP) steering a live `7×11×7` PWR smoothly to `160 MWth` / $k_{\text{eff}} \approx 1.000$.
- Verified `./gradlew runData --offline` (`1,006` generated files, `0` stale) + `./gradlew test runGameTestServer build --offline`: **105/105** JUnit, **108/108** GameTests (`26.60 s`), exit 0.

### WP-42

- 2026-12-26 UTC · Built the playable **Neutron Detection Bench** (`neutron_detector_bench`, `NeutronDetectorBenchBlockEntity`, `NeutronBenchScreen`, 3D `NeutronBenchRenderer` with scalable translucent Bonner polyethylene spheres `0"/2"/5"/10"/12"`), **Modular NIM Nuclear Electronics Crate** (`nim_electronics_crate`, `NimCrateBlockEntity`, `NimCrateScreen`, 3D `NimCrateRenderer`), **Shielded I&C Signal Cable** (`ic_signal_cable`, `IcLinkComponent`), and 10 new neutron/NIM items (`he3_neutron_tube`, `bf3_neutron_tube`, `fission_chamber_probe`, `clyc_psd_probe`, `gold_activation_foil`, `bonner_sphere_pe`, `nim_hv_module`, `nim_shaping_amp_module`, `nim_coincidence_module`, `ic_signal_cable`) + 14 deterministic 16×16 PNGs (`253` total).
- Flipped `HE3_PROPORTIONAL`, `FISSION_CHAMBER`, `CLYC_PSD`, and `ACTIVATION_FOIL` to `live = true` (**ALL 17/17 Unified Detectors Live** across Gas, Scintillation, Semiconductor, and Neutron branches!).
- Added `NeutronAndNimGameTests` proving real in-world Bonner sphere energy shifts (`0"` thermal vs `5"` fission vs `12"` D-T fusion), Fission Chamber `25,000 µSv/h` γ-rejection vs `³He` saturation, `CLYC` dual-mode PSD (`FOM > 2.2`), Gold-197 foil activation extracting live `Au-198` (`411.8 keV`) for `77 K HPGe` counting, and NIM HV trip, Shaping $\tau$ ENC vs pile-up, PET 511 keV `LYSO+F-18` coincidence, and `Plastic+HPGe` cosmic muon veto.
- Verified `python tools/generate_textures.py` + `./gradlew runData --offline` (`1,048` generated files, `0` stale) + `./gradlew test runGameTestServer build --offline`: **105/105** JUnit, **109/109** GameTests (`21.31 s`), exit 0.

### WP-43

- 2026-12-26 UTC · Built the four Safety-Grade Nuclear I&C & Live Facility Coupling modules (`com.nucleolab.ic`) with live hardwired coupling hooks added to `PlantReactorControllerBlockEntity`, `PoolReactorControllerBlockEntity`, and `FusionFacilityControllerBlockEntity`:
  - **`rps_voting_cabinet`** (`RpsVotingCabinetBlockEntity`, `RpsVotingScreen`, 3D `RpsCabinetRenderer`): 3-channel `2-out-of-3` safety voting cabinet (`1-of-3` triggers alarm only, zero false SCRAM; `2-of-3` executes real hardwired SCRAM/Trip on the live bound reactor/fusion facility even when channel 3 is faulted/bypassed).
  - **`auto_crdm_controller`** (`AutoCrdmControllerBlockEntity`, `AutoCrdmScreen`): 10-decade Ex-Core NIS (`Source → Intermediate → Power`) + closed-loop Auto-CRDM PID with Rod Withdrawal Prohibit (RWP) smoothly adjusting live reactor CRDM rods.
  - **`area_radiation_monitor`** (`AreaRadiationMonitorBlock`, `AreaRadiationMonitorBlockEntity`, `ArmMonitorScreen`, 3D `ArmBeaconRenderer`): live 3D `RadiationField.at(...)` monitor emitting real Minecraft Redstone `0–15` alarms and proving live harsh-field endurance (`CVD Diamond`/`Fission Chamber` healthy vs `Silicon PIN/SBD` damaged).
  - **`control_room_console`** (`ControlRoomConsoleBlockEntity`, `ControlRoomScreen`, 3D `ControlRoomRenderer`): Main Control Room SCADA console with one-click Auto-Wire / `ic_signal_cable` binding, unified live telemetry, remote hardwired SCRAM, remote PID toggle, and `SpectrumDataCard` SCADA report export.
- Added 8 deterministic 16×16 PNGs (`261` total), survival recipes, bilingual translations, and `NuclearIcCouplingGameTests` proving all 5 live in-world coupling workflows against a real operating `7×11×7` PWR.
- Verified `python tools/generate_textures.py` + `./gradlew runData --offline` (`1,072` generated files, `0` stale) + `./gradlew test runGameTestServer build --offline`: **105/105** JUnit, **110/110** GameTests (`23.12 s`), exit 0.

### WP-44

- 2026-12-26 UTC · Built the integrated **`/nucleolab ic_campus`** walkable Nuclear Control Room & Diagnostics Campus (`IcCampusBuilder`, `23 × 22 × 13`): live warmed `7×11×7` Modular PWR wired directly to a Main Control Room (`control_room_console`, `rps_voting_cabinet` with 3 fission probes, `auto_crdm_controller` PID, and 2 live `area_radiation_monitor` beacons comparing CVD Diamond vs Silicon PIN with live Redstone Lamps), Left Wing Neutron Diagnostics & `Au-197 -> Au-198` Activation Bay paired with a `3×3×4` `77 K LN₂ HPGe` Cryostat, and Right Wing 3-Station NIM Nuclear Electronics Lab (Shaping Amp $\tau$, PET `511 keV` Dual-LYSO Coincidence, and Plastic+HPGe Cosmic Muon Veto) — granting zero free discoveries on build.
- Added Stage 6 experiments `exp_43_neutron_bonner_fission_psd`, `exp_44_nim_shaping_pet_veto`, `exp_45_rps_2of3_and_pid_control`, and `exp_46_live_facility_ic_mastery` (**46 total**, `stageSix().size() == 13`) with 4 bilingual encyclopedia articles, live `GuideProgress` hooks across all neutron/NIM/I&C machines & `HPGe Au-198`, and 8 more `neoforge:mod_loaded` optional soft-compat recipes (**28 total**: Create ×10, AE2 ×10, Tinkers' Construct ×8).
- Upgraded `DetectorPerformanceTest` to benchmark **ALL 17/17 live detectors + 3 NIM chains + RPS 2-of-3 + Auto-CRDM PID + Ex-Core NIS concurrently** (`n = 3,000`, bit-for-bit deterministic replay): **mean `0.243732 ms`**, `P50 = 0.1951 ms`, `P95 = 0.5037 ms`, `P99 = 0.7539 ms`.
- Added `IcCampusReleaseGameTests` verifying obstruction check, zero free discoveries, live coupled PWR + RPS 1-of-3/2-of-3 SCRAM + Auto-CRDM PID + ARM + SCADA + `Au-197 -> Au-198 -> 77 K HPGe` + 3 NIM crates, earning `exp_43`–`exp_46`, `unlock_all` (`46/46` experiments, `17/17` Detector Atlas, `36/36` core nuclides), and `reset`.
- Verified `./gradlew runData --offline` (`1,092` generated files, `0` stale) + `./gradlew test runGameTestServer build --offline`: **105/105** JUnit, **111/111** GameTests (`29.71 s`), exit 0.

### WP-45

- 2026-12-26 UTC · Released official **`5.0.0`** (Complete **17/17** Unified Radiation Detectors across Gas/Scintillation/Semiconductor/Neutron branches, Modular NIM Nuclear Electronics, Safety-Grade Reactor/Fusion I&C Control Room & Live Facility Coupling, `/nucleolab ic_campus`, **46** guided experiments, **36** core nuclides, **28** optional Create/AE2/Tinkers' soft-compat recipes, MIT License, zero mandatory dependencies).
- Full clean offline verification: `./gradlew clean runData test runGameTestServer build --offline` exited 0 in `2m 17s` (`16/16` tasks executed, `1,092` generated files, `0` stale, **105/105** JUnit, **111/111** GameTests in `28.50 s`).
- Official `5.0.0` clean-build warm-JVM benchmarks (`n = 3,000`, bit-for-bit exact deterministic replay):
  - `DetectorPerformanceTest` (**ALL 17/17 Detectors + 3 NIM chains + RPS 2-of-3 + Auto-CRDM PID + Ex-Core NIS**): **mean `0.237382 ms`**, `P50 = 0.1869 ms`, `P95 = 0.4589 ms`, `P99 = 0.7505 ms`, `max = 19.8489 ms` (`0.47%` mean / `0.92%` P95 of a 50 ms tick).
  - `FusionPerformanceTest` (10 fusion routes): **mean `0.004199 ms`**, `P50 = 0.0039 ms`, `P95 = 0.0051 ms`, `P99 = 0.0089 ms`, `max = 0.2016 ms`.
  - `AllElevenPlantsPerformanceTest` (ALL 13 fission archetypes + 13 turbines): **mean `0.017537 ms`**, `P50 = 0.0146 ms`, `P95 = 0.0219 ms`, `P99 = 0.0323 ms`, `max = 0.2351 ms`.
  - `SimulationPerformanceTest` (100 radiation sources + pool reactor + tokamak): **mean `0.065405 ms`**, `P50 = 0.0581 ms`, `P95 = 0.0955 ms`, `P99 = 0.1131 ms`, `max = 0.3500 ms`.
- Release JAR inspection & isolated runtime verification: `build/libs/nucleolab-5.0.0.jar` (`2,218,513` bytes, `1,966` entries, `525` classes, `261` deterministic 16×16 PNGs, `1,652` matched `en_us`/`zh_cn` keys, `META-INF/LICENSE` included, 28 `neoforge:mod_loaded` compat recipes) passed all **111/111** required GameTests in `12.35 s` (exit 0, `FROM_JAR=415`, `FROM_BUILD_CLASSES=0`) as the sole mod under `.local/jarcheck-500/mods/`. Exported standalone source archive `build/nucleolab-5.0.0-source.zip`.

### WP-46

- 2026-12-26 UTC · Built the pure-Java `5.1.0` Modern Spectroscopy, Passive Personal Dosimetry, 2D Micro-Pattern Beam Tracking, and Upstream Purification/Metrology physics kernel (`com.nucleolab.physics.advanced`: `ModernSpectrometerSimulator`, `PassiveDosimetrySimulator`, `UpstreamProcessSimulator`, `BeamTracker2DSimulator`), expanded `NuclideRegistry` to **37 core nuclides** with primordial **`la138`** (`1435.8 keV` EC → `ba138` & `788.7 keV` β⁻ → `ce138`, the intrinsic self-background of `LaBr₃(Ce)`), and expanded `DetectorArchetype` to **22 unified entries** across 5 families (`11` left + `11` right balanced Tab 8 `DetectorAtlasView`: adding `labr3_ce`, `czt_semiconductor`, `sdd_xrf`, `tld_osl_dosimeter`, `mwpc_gem_tracker`).
- Added `AdvancedDetectorPhysicsTest` and `UpstreamProcessPhysicsTest` verifying `CZT` Frisch Grid `1.45%` vs Planar hole-tailing & Te-inclusion annealing, `LaBr₃(Ce)` `2.8% / 16 ns` + `La-138` self-background + rapid deliquescence, `SDD` `-30 °C` Peltier `125 eV` XRF vs warm/drift-ring faults, `TLD-100` Glow Curve Peak 5 (`~210 °C`) vs `OSL` laser decay + incomplete/overheat annealing faults, `MWPC` wire-tension shorts vs `Triple-GEM` `>450 V` micro-hole sparks & MHz rate handling, `12N` Ge multi-pass zone refining + tail crop, `CZ` vs crucible-free `FZ` silicon, `PMT` cathode leak poisoning & `SiPM` `DCR`/crosstalk, and `C-V` full-depletion knee $V_{\text{fd}}$ / 4-point probe / Helium leak testing.
- Verified `./gradlew runData --offline` (`1,093` generated files, `0` stale) + `./gradlew test runGameTestServer build --offline`: **113/113** JUnit, **111/111** GameTests (`28.36 s`), exit 0.

### WP-47

- 2026-12-26 UTC · Built the upstream detector material purification, optoelectronics fabrication, and precision QA metrology line (`com.nucleolab.advanced`):
  - **`zone_refining_furnace`** (`ZoneRefiningBlockEntity`, `ZoneRefiningScreen`, 3D `ZoneRefiningRenderer` with sweeping glowing RF induction coil): 6N → 12N Germanium Pfann zone refining (`≥8` passes + impure tail crop → `hpge_12n_ingot`) and quartz-crucible `CZ` (`15 Ω·cm`) vs crucible-free `FZ` (`12,000 Ω·cm`) silicon growth fork.
  - **`optoelectronics_fab_bench`** (`OptoelectronicsFabBlockEntity`, `OptoelectronicsFabScreen`): 10-stage vacuum `PMT` fabrication (`>10⁶` gain + vacuum-leak alkali photocathode poisoning) and `SiPM` SPAD lithography (overvoltage PDE vs optical crosstalk & temperature-doubling DCR).
  - **`metrology_characterization_bench`** (`MetrologyBenchBlockEntity`, `MetrologyBenchScreen`): 3-in-1 QA station featuring `C-V` `1/C²` full-depletion knee $V_{\text{fd}}$ plotting, 4-point silicon resistivity sorting (`CZ` vs `FZ`), and Helium Mass-Spectrometer UHV leak testing (`≤ 10⁻⁹ mbar·L/s`) with QA report card export.
- Added 5 upstream items (`raw_ge_6n_ingot`, `hpge_12n_ingot`, `polysilicon_rod`, `dynode_chain_assembly`, `spad_microcell_wafer`), 11 deterministic 16×16 PNGs (`272` total), survival recipes, and `UpstreamMetrologyGameTests`.
- Verified `python tools/generate_textures.py` + `./gradlew runData --offline` (`1,126` generated files, `0` stale) + `./gradlew test runGameTestServer build --offline`: **113/113** JUnit, **112/112** GameTests (`31.85 s`), exit 0.

### WP-48

- 2026-12-26 UTC · Built the playable Modern Room-Temp Spectrometers, Wearable Personal Dosimetry Loop, and 2D Micro-Pattern Beam Profiler (`com.nucleolab.advanced`), flipping **ALL 22/22 Unified Detectors LIVE** in Tab 8 (`11` left + `11` right balanced layout!):
  - **`modern_spectrometer_bench`** (`ModernSpectrometerBlockEntity`, `ModernSpectrometerScreen`): operates room-temp **`CZT`** (`1.45%` FWHM Frisch Grid vs Planar hole-tailing & Te-inclusion anneal), **`LaBr₃(Ce)`** (`2.8% / 16 ns` revealing natural `La-138` `789/1436 keV` self-background & hyper-hygroscopic deliquescence), and **`SDD`** (`-30 °C` Peltier `125 eV` XRF elemental analysis on `Fe-55`/`Fe`/`Cu`/`Au`/`Pb`).
  - **Wearable `tld_badge` (`LiF:Mg,Ti`) & `osl_badge` (`Al₂O₃:C`) + `dosimetry_reader_oven`** (`PassiveBadgeComponent`, `PassiveDosimeterBadgeItem`, `DosimetryReaderBlockEntity`, `DosimetryReaderScreen`): badges continuously accumulate live 3D `RadiationField` dose in player inventory, display live `50–350 °C` TLD-100 Glow Curves or 532 nm OSL laser decay curves, and anneal in the oven (`260–420 °C` zeroed reuse vs `<260 °C` residual trap bias vs `>420 °C` permanent thermal center destruction).
  - **`beam_profiler_2d`** (`BeamProfiler2DBlockEntity`, `BeamProfiler2DScreen`, 3D `BeamProfiler2DRenderer`): `MWPC` wire-tension shorts & `>350 kHz` space-charge saturation vs `Triple-GEM` `70 µm` MHz 2D `8×8` heatmap profiling & `>450 V/foil` micro-hole spark breakdown, bindable to Cyclotrons via `ic_signal_cable`.
- Added 7 items, 13 deterministic 16×16 PNGs (`285` total), survival recipes + `la138` sample, and `ModernDetectorsAndDosimetryGameTests`.
- Verified `python tools/generate_textures.py` + `./gradlew runData --offline` (`1,167` generated files, `0` stale) + `./gradlew test runGameTestServer build --offline`: **113/113** JUnit, **113/113** GameTests (`31.35 s`), exit 0.

### WP-49

- 2026-12-26 UTC · Built the walkable `23 × 18 × 6` **`/nucleolab advanced_lab`** Modern Detector, Dosimetry & Upstream Metrology Laboratory (`AdvancedLabBuilder`: Wing 1 Upstream 12N Ge Zone Refining + PMT/SiPM Opto Fab + C-V/4-Point/He-Leak Metrology, Wing 2 Modern Room-Temp Spectrometers `CZT` / `LaBr₃(Ce)` / `SDD` + Wearable `TLD-100`/`OSL` Reader & Annealing Oven + nearby live `Cs-137` exposure stand, Wing 3 Cyclotron-linked `2D MWPC/Triple-GEM` Beam Profiler) granting zero free discoveries on placement.
- Added Stage 7 (`S1`–`S7` 7-stage `LabNotebookScreen` cleanly splitting Stage 6's 9 classic detector-tree experiments `34–42` from Stage 7's 8 Neutron/NIM/I&C/Modern experiments `43–50`), completing **`exp_47_upstream_refining_metrology`**, **`exp_48_modern_spectrometers_czt_labr3_sdd`**, **`exp_49_tld_osl_personal_dosimetry`**, and **`exp_50_mwpc_gem_and_22_mastery`** (**50 total experiments**!), with 4 bilingual encyclopedia articles, dynamic 5-family detector mastery tracking across all 22 `DetectorArchetype` entries in `GuideProgress`, and 8 more `neoforge:mod_loaded` optional soft-compat recipes (**36 total**: Create ×13, AE2 ×13, Tinkers' Construct ×10).
- Upgraded `DetectorPerformanceTest` to benchmark **ALL 22/22 live detectors + Upstream Zone Refining / Opto / C-V Metrology + 3 NIM chains + RPS 2-of-3 + Auto-CRDM PID + Ex-Core NIS concurrently** (`n = 3,000`, bit-for-bit deterministic replay): **mean `0.273494 ms`**, `P50 = 0.2303 ms`, `P95 = 0.4978 ms`, `P99 = 0.7694 ms`, `max = 29.7820 ms`.
- Added `AdvancedLabReleaseGameTests` verifying obstruction checks, zero free discoveries, live 3-wing lab operation, earning `exp_47`–`exp_50`, `unlock_all` (`50/50` experiments, `22/22` Detector Atlas, `37/37` core nuclides), and `reset`.
- Verified `./gradlew runData --offline` (`1,187` generated files, `0` stale) + `./gradlew test runGameTestServer build --offline`: **113/113** JUnit, **114/114** GameTests (`27.77 s`), exit 0.

### WP-50

- 2026-12-26 UTC · Released official **`5.1.0`** (**ALL 22/22 Unified Radiation Detectors** across 5 families [Gas + Scintillation + Semiconductor + Neutron + Passive Personal Dosimetry], Upstream `12N` Ge Zone Refining / `CZ`/`FZ` Silicon / `PMT`/`SiPM` Opto Fab / `C-V` & He-Leak Metrology, Room-Temp `CZT` / `LaBr₃(Ce)` with `La-138` / Peltier `SDD` XRF, Wearable `TLD-100`/`OSL` Dosimetry Loop, `2D MWPC/Triple-GEM` Beam Profiler, `/nucleolab advanced_lab`, **7-Stage 50 guided experiments**, **37 core nuclides**, **36 optional Create/AE2/Tinkers' soft-compat recipes**, MIT License, zero mandatory dependencies).
- Full clean offline verification: `./gradlew clean runData test runGameTestServer build --offline` exited 0 in `2m 7s` (`16/16` tasks executed, `1,187` generated files, `0` stale, **113/113** JUnit, **114/114** GameTests in `26.12 s`).
- Official `5.1.0` clean-build warm-JVM benchmarks (`n = 3,000`, bit-for-bit exact deterministic replay):
  - `DetectorPerformanceTest` (**ALL 22/22 Detectors + Upstream Zone Refining / Opto / C-V Metrology + 3 NIM Chains + RPS 2-of-3 + Auto-CRDM PID + Ex-Core NIS**): **mean `0.235181 ms`**, `P50 = 0.1892 ms`, `P95 = 0.5126 ms`, `P99 = 0.7679 ms`, `max = 7.7248 ms` (`0.47%` mean / `1.03%` P95 of a 50 ms tick).
  - `FusionPerformanceTest` (10 fusion routes: 8 MCF + ICF + CRAFT): **mean `0.006372 ms`**, `P50 = 0.0043 ms`, `P95 = 0.0071 ms`, `P99 = 0.0247 ms`, `max = 5.0826 ms`.
  - `AllElevenPlantsPerformanceTest` (ALL 13 fission archetypes + 13 turbines): **mean `0.016123 ms`**, `P50 = 0.0152 ms`, `P95 = 0.0207 ms`, `P99 = 0.0434 ms`, `max = 0.2528 ms`.
  - `SimulationPerformanceTest` (100 radiation sources + pool reactor + tokamak): **mean `0.071066 ms`**, `P50 = 0.0651 ms`, `P95 = 0.1045 ms`, `P99 = 0.2048 ms`, `max = 0.4130 ms`.
- Release JAR inspection & isolated runtime verification: `build/libs/nucleolab-5.1.0.jar` (`2,412,825` bytes, `2,135` entries, `573` classes, `285` deterministic 16×16 PNGs, `1,785` matched `en_us`/`zh_cn` keys, `META-INF/LICENSE` included, 36 `neoforge:mod_loaded` compat recipes) passed all **114/114** required GameTests in `11.51 s` (exit 0, `FROM_JAR=453`, `FROM_BUILD_CLASSES=0`) as the sole mod under `.local/jarcheck-510/mods/`. Exported standalone source archive `build/nucleolab-5.1.0-source.zip`.

### WP-51

- 2026-12-27 UTC · Authorized the 4-release Grand Roadmap (`6.0.0`–`9.0.0`, `WP-51`–`WP-73`) in `docs/PLAN.md` and built the pure-Java `6.0.0` Ionizing Radiation Metrology physics kernel (`com.nucleolab.physics.metrology`: `DosimetryStandardsSimulator`, `ActivityStandardsSimulator`, `NeutronStandardsSimulator`, `CalibrationCertificateModel`), expanding `NuclideRegistry` to **40 core nuclides** with **`mn56`** (`846.8 keV` → `fe56`), **`cf252`** (`2.13 MeV` fission neutrons + `4n` chain `cm248 → pu244 → u240 → np240 → pu240 → u236 → th232`), and **`eu152`** (`121.8–1408.0 keV` multi-line HPGe efficiency calibrator → `sm152`/`gd152`).
- Added `MetrologyPhysicsTest` verifying FAIC CPE & $k_{TP}/k_{\text{pol}}/k_s$, Bragg-Gray Graphite Cavity, `mK` Water Calorimeter heat defect, ISO 4037 Water Slab Phantom $H_p(10)$ backscatter, efficiency-free $4\pi\beta\text{–}\gamma$ coincidence $N_0 = N_\beta N_\gamma / N_c$, 3-PMT TDCR standard-free `H-3` Bq, Hospital Well Calibrator wrong-dial & glass-vial self-absorption errors, HPGe `Eu-152` efficiency + `Co-60` `2505 keV` TCS correction, $\text{MnSO}_4$ Bath, ISO 8529 Shadow Cone subtraction, Thermal Graphite Pile Cadmium Ratio $R_{\text{Cd}}$, and ISO/IEC 17025 GUM expanded uncertainty $U\,(k=2)$.
- Verified `./gradlew runData --offline` (`1,190` generated files, `0` stale) + `./gradlew test runGameTestServer build --offline`: **117/117** JUnit, **114/114** GameTests (`12.77 s`), exit 0.

### WP-52 – WP-54

- 2026-12-27 UTC · Built all three Ionizing Radiation Metrology Halls (`com.nucleolab.metrology`: `CalibrationCertificateComponent`, `CalibrationCertificateItem`, 6 accessories/items, 6 primary/secondary benches, 6 interactive UI consoles, 4 pure-NeoForge 3D renderers, 18 deterministic 16×16 PNGs -> `303` total):
  - **Dosimetry Hall (`WP-52`)**: `dosimetry_primary_standard` (FAIC CPE + $k_{TP}/k_{\text{pol}}/k_s$, Bragg-Gray Graphite Cavity, `mK` Water Calorimeter) + `iso_dosimetry_rail` (ISO 4037 Laser Track + `30×30×15 cm` `iso_water_phantom` $H_p(10)$ backscatter contrast).
  - **Activity Hall (`WP-53`)**: `absolute_activity_bench` ($4\pi\beta\text{–}\gamma$ efficiency-free $N_0 = N_\beta N_\gamma / N_c$ + 3-PMT TDCR standard-free `H-3` Bq) + `clinical_calibrator_tcs_bench` ($4\pi\gamma$ Hospital Well Calibrator wrong-dial/vial errors + HPGe `Eu-152` $\varepsilon(E)$ & `Co-60` `2505 keV` TCS correction).
  - **Neutron Hall (`WP-54`)**: `manganese_bath_tank` (`1 m` $\text{MnSO}_4$ Bath activating real `mn56` for `cf252`/`am_be` emission rate) + `neutron_calibration_hall_bench` (ISO 8529 Low-Scatter Shadow Cone subtraction + Standard Thermal Graphite Pile Cadmium Ratio $R_{\text{Cd}}$).
- Built walkable `25 × 18 × 7` **`/nucleolab metrology_institute`**, added Stage 8 experiments `exp_51`–`exp_55` (**55 total**) with a crisp 2-row stage selector in `LabNotebookScreen`, added 8 more `neoforge:mod_loaded` optional soft-compat recipes (**44 total**: Create ×16, AE2 ×16, Tinkers' ×12), and verified `MetrologyInstituteGameTests` & `MetrologyPerformanceTest`.
- Verified `python tools/generate_textures.py` + `./gradlew runData --offline` + `./gradlew test runGameTestServer build --offline`: **118/118** JUnit, **115/115** GameTests (`28.12 s`), exit 0.

### WP-55

- 2026-12-27 UTC · Released official **`6.0.0`** (Ionizing Radiation Metrology & Primary Standards — Dosimetry FAIC/Graphite Cavity/Water Calorimeter/ISO 4037 Water Slab Phantom + Activity $4\pi\beta\text{–}\gamma$/TDCR/Hospital Well/HPGe `Eu-152` TCS + Neutron $\text{MnSO}_4$ Bath/ISO 8529 Shadow Cone/Thermal Pile $R_{\text{Cd}}$, ISO/IEC 17025 Certificates, `/nucleolab metrology_institute`, **55** experiments, **40** core nuclides, **44** optional compat recipes, MIT License, zero mandatory dependencies).
- Full clean offline verification: `./gradlew clean runData test runGameTestServer build --offline` exited 0 in `2m 14s` (`16/16` tasks executed, `1,271` generated files, `0` stale, **118/118** JUnit, **115/115** GameTests in `28.60 s`).
- Clean-build `6.0.0` benchmark: `MetrologyPerformanceTest` (ALL 10 Primary/Secondary Standards, `n = 3,000`, exact replay) **mean `0.002126 ms`**, `P50 = 0.0021 ms`, `P95 = 0.0023 ms`, `P99 = 0.0029 ms`, `max = 0.0558 ms`.
- Release JAR inspection & isolated runtime verification: `build/libs/nucleolab-6.0.0.jar` (`2,595,032` bytes, `2,290` entries, `624` classes, `303` deterministic 16×16 PNGs, `1,891` matched `en_us`/`zh_cn` keys, `META-INF/LICENSE`, 44 `neoforge:mod_loaded` compat recipes) passed all **115/115** required GameTests in `11.91 s` (exit 0, `FROM_JAR=490`, `FROM_BUILD_CLASSES=0`) under `.local/jarcheck-600/mods/`. Exported `build/nucleolab-6.0.0-source.zip`.

### WP-56 – WP-61 (Official `7.0.0` Release)

- 2026-12-27 UTC · Released official **`7.0.0`** (Realistic Large Accelerators × Dual-Route Medical/Industrial Isotope Production × Lead-Glass Negative-Pressure HEPA Hot Cell & Hadron Radiotherapy — **62** guided experiments across 9 stages, **44** core nuclides adding `lu177`, `ga68`, `c11`, `at211`, **52** optional Create/AE2/Tinkers' compat recipes, MIT License, zero mandatory dependencies).
- Built pure-Java `com.nucleolab.physics.accelerator` (`AcceleratorLadderSimulator`, `IsotopeProductionSimulator`, `RadiotherapySimulator`), `com.nucleolab.accelerator` (8 items incl. `carbon_stripper_foil`, `niobium_srf_cavity`, `fodo_quadrupole_magnet`, persistent `irradiated_target_capsule`, `hepa_filter_cartridge`, `fdg_f18_vial`, `lu177_psma_vial`, `at211_tat_vial`; 6 blocks: `tandem_linac_injector`, `ring_accelerator_console`, `isotope_target_station`, `hot_cell_workstation`, `radiotherapy_gantry_console`, `beam_dump_shield`), 5 UI consoles, 4 pure-NeoForge 3D renderers, 19 deterministic 16×16 PNGs (`322` total), `/nucleolab accelerator_isotope_center` (`27 × 18 × 7`, zero free discoveries), Stage 9 `exp_56`–`exp_62`, `AcceleratorPhysicsTest`, `AcceleratorPerformanceTest`, and `AcceleratorIsotopeGameTests`.
- Full clean offline verification: `./gradlew clean runData test runGameTestServer build --offline` exited 0 in `2m 19s` (`16/16` tasks executed, `1,360` generated files, `0` stale, **122/122** JUnit, **116/116** GameTests in `29.20 s`).
- Clean-build `7.0.0` benchmark: `AcceleratorPerformanceTest` (ALL 7.0.0 Accelerators + Isotopes + Bragg/BNCT, `n = 3,000`, exact replay) **mean `0.002333 ms`**, `P50 = 0.0022 ms`, `P95 = 0.0027 ms`, `P99 = 0.0043 ms`, `max = 0.1722 ms`.
- Release JAR inspection & isolated runtime verification: `build/libs/nucleolab-7.0.0.jar` (`2,762,414` bytes, `2,443` entries, `667` classes, `322` deterministic 16×16 PNGs, `2,017` matched `en_us`/`zh_cn` keys, `META-INF/LICENSE`, 52 `neoforge:mod_loaded` compat recipes) passed all **116/116** required GameTests in `11.75 s` (exit 0, `FROM_JAR=524`, `FROM_BUILD_CLASSES=0`) under `.local/jarcheck-700/mods/`. Exported `build/nucleolab-7.0.0-source.zip`.

### WP-62 – WP-67 (Official `8.0.0` Release)

- 2026-12-27 UTC · Released official **`8.0.0`** (Five Non-Fusion Megascience Facilities — CSNS Spallation Neutron Source, SSRF/HEPS/XFEL Synchrotron Light Source, 1:1 Modular 6-Layer Onion Collider Hall, Deep Underground CJPL JUNO & PandaX Xe-136 Lab, LHAASO PeV Array & HIAF/FRIB RIB/Superheavy Separator — **69** guided experiments across 10 stages, **47** core nuclides adding `xe136`, `sn132`, `gd157`, **60** optional Create/AE2/Tinkers' compat recipes, MIT License, zero mandatory dependencies).
- Built pure-Java `com.nucleolab.physics.megascience` (`SpallationSourceSimulator`, `SynchrotronLightSimulator`, `OnionColliderSimulator`, `DeepUndergroundSimulator`, `CosmicAndRibSimulator`), `com.nucleolab.megascience` (6 items + 5 playable stations), 5 UI consoles, 5 pure-NeoForge 3D renderers, 16 deterministic 16×16 PNGs (`338` total), `/nucleolab megascience_park` (`29 × 20 × 8`, zero free discoveries), Stage 10 `exp_63`–`exp_69`, `MegasciencePhysicsTest`, `MegasciencePerformanceTest`, and `MegascienceParkGameTests`.
- Full clean offline verification: `./gradlew clean runData test runGameTestServer build --offline` exited 0 in `2m 18s` (`16/16` tasks executed, `1,440` generated files, `0` stale, **126/126** JUnit, **117/117** GameTests in `29.85 s`).
- Clean-build `8.0.0` benchmark: `MegasciencePerformanceTest` (ALL 5 Megascience Facilities, `n = 3,000`, exact replay) **mean `0.000912 ms`**, `P50 = 0.0008 ms`, `P95 = 0.0019 ms`, `P99 = 0.0025 ms`, `max = 0.0254 ms`.
- Release JAR inspection & isolated runtime verification: `build/libs/nucleolab-8.0.0.jar` (`2,912,584` bytes, `2,581` entries, `338` deterministic 16×16 PNGs, `2,125` matched `en_us`/`zh_cn` keys, `META-INF/LICENSE`, 60 `neoforge:mod_loaded` compat recipes) passed all **117/117** required GameTests in `12.61 s` (exit 0, `FROM_BUILD_CLASSES=0`) as the sole mod under `.local/jarcheck-800/mods/`. Exported `build/nucleolab-8.0.0-source.zip`.

### WP-68 – WP-73 (Official `9.0.0` Ultimate Edition Release)

- 2026-12-27 UTC · Released official **`9.0.0` Ultimate Edition** — completing the entire 4-release Grand Roadmap (`6.0.0` → `7.0.0` → `8.0.0` → `9.0.0`, `WP-00`–`WP-73`): Complete Closed Nuclear Fuel Cycle (`UF₆` SWU Centrifuge Cascade + `PUREX 30% TBP` MOX Reprocessing + `500 m` `100-kyr` Deep Geological Repository), Defense-in-Depth Double Containment Safety (PAR Passive H₂ Recombiner, PRHR, Core Catcher, `KI` Thyroid Blocking) & `3×3` Core Loading $F_q$ Optimizer, Nuclear Materials Irradiation Damage (`dpa` DBTT/Swelling/He) PIE Hot Cell, IAEA Nuclear Forensics & Safeguards, Radiometric Dating (`¹⁴C`/`⁴⁰K–⁴⁰Ar`/`²³⁸U–²⁰⁶Pb`), Nuclear Astrophysics (`⁵⁶Ni` Supernova & `r`-Process), and Aerospace Heavy-Ion SEE (TMR Rad-Hard) & Industrial Dual-Beam X/γ vs Thermal Neutron NDT Radiography — **76** guided experiments across 11 stages, **50** core nuclides adding `pu240`, `sm149`, `ni56`, **68** optional Create/AE2/Tinkers' compat recipes, MIT License, zero mandatory dependencies.
- Built pure-Java `com.nucleolab.physics.advancedeng` (`FuelCascadePurexSimulator`, `ContainmentSafetySimulator`, `MaterialsPieSimulator`, `ForensicsAndInterdisciplinarySimulator`), `com.nucleolab.advancedeng` (8 items + 6 playable stations), 6 UI consoles, 4 pure-NeoForge 3D renderers, 20 deterministic 16×16 PNGs (`358` total), `/nucleolab nuclear_city` (`31 × 20 × 8`, zero free discoveries), Stage 11 `exp_70`–`exp_76`, `AdvancedEngPhysicsTest`, `AdvancedEngPerformanceTest`, and `NuclearCityGameTests`.
- Full clean offline verification: `./gradlew clean runData test runGameTestServer build --offline` exited 0 in `2m 25s` (`16/16` tasks executed, `1,532` generated files, `0` stale, **132/132** JUnit, **118/118** GameTests in `29.18 s`).
- Clean-build `9.0.0` benchmark: `AdvancedEngPerformanceTest` (ALL 9.0.0 Kernels, `n = 3,000`, exact replay) **mean `0.001030 ms`**, `P50 = 0.0010 ms`, `P95 = 0.0016 ms`, `P99 = 0.0043 ms`, `max = 0.0514 ms`.
- Release JAR inspection & isolated runtime verification: `build/libs/nucleolab-9.0.0.jar` (`3,087,537` bytes, `2,743` entries, `358` deterministic 16×16 PNGs, `2,250` matched `en_us`/`zh_cn` keys, `META-INF/LICENSE`, 68 `neoforge:mod_loaded` compat recipes) passed all **118/118** required GameTests in `12.94 s` (exit 0, `FROM_BUILD_CLASSES=0`) as the sole mod under `.local/jarcheck-900/mods/`. Exported `build/nucleolab-9.0.0-source.zip`.

### WP-74 – WP-80 (Official `10.0.0` Frontier, 1:1 Monumental Scale & Achievements Release)

- 2026-12-27 UTC · Released official **`10.0.0`** (True 1:1 Steve-Scale Monumental Multiblocks × Space Nuclear Thermal Propulsion & Lunar Kilopower × Subcritical ADS Transmutation × 30 Visible Vanilla Achievements + Real XP × 30-Question Bilingual Physics Exam × Lead-Borated Exosuit & Isotopic Ore Scanner — **80** guided experiments across 12 stages, **52** core nuclides adding `cm244` & `kr85`, **84** optional Create/AE2/Tinkers' compat recipes, MIT License, zero mandatory dependencies).
- **Bug fixes & radiation physics improvements**: Fixed missing shielding profiles for `beam_dump_shield` (`LEAD`) and 8 new 1:1 monumental shielding blocks in `RadiationField`; wired Lead-Borated Exosuit attenuation (α 100%, β 100%, γ 85%, neutron 75%) in `DoseBreakdown.withAdvancedArmor(...)`; enabled visible advancement toasts (`showToast = true`) for all 80 experiment advancements and built a dedicated 2nd vanilla advancement tab **`nucleolab:achievements/root`** (`30` achievements with `TASK`/`GOAL`/`CHALLENGE` frames, chat fanfare, and `25–1000 XP` rewards).
- **Pure-Java Kernels (`com.nucleolab.physics.frontier`)**: `SpaceNuclearSimulator` (NERVA/DRACO NTR $I_{\text{sp}}\propto\sqrt{T/M}$, `LH₂` `910 s` / Mars `115 d`; Lunar Kilopower $P_{\text{rad}}=\varepsilon\sigma A T^4$), `AdsTransmutationSimulator` (CiADS/MYRRHA `1 GeV` SRF + LBE spallation + strictly subcritical $M=1/(1-k_{\text{eff}})$ cutting radiotoxicity `300,000 yr → ~300 yr`), `MonumentalStructureModel`, and `NuclearQuizBank` (`30` bilingual questions across 5 tracks).
- **Playable Content (`com.nucleolab.frontier`)**: 4-piece `exosuit_*` armor, `isotopic_survey_scanner` (`24 m` source & `14 m` buried ore radar), 4 frontier items, **24 true 1:1 monumental structural blocks**, **5 interactive frontier stations** (`nuclear_rocket_test_stand`, `kilopower_space_reactor`, `ads_transmutation_console`, `nuclear_quiz_terminal`, `nuclear_trophy_pedestal`), chunk-safe `MonumentalScanner`, upgraded 3D renderers & expanded render bounding boxes for `OnionCollider`, `ContainmentSafety`, `Radiotherapy`, `DeepUnderground` + 4 new 3D renderers, 6 standalone 1:1 monumental demos (`/nucleolab demo onion_collider`, `containment_dome`, `proton_gantry`, `juno_sphere`, `ntr_rocket`, `ads_transmuter`), `/nucleolab frontier_spaceport` (`31×20×14`), and 45 new deterministic 16×16 PNGs (`403` total).
- Full clean offline verification: `./gradlew clean runData` + `./gradlew test runGameTestServer build --offline` exited 0 (`1,797` generated files, `0` stale, **138/138** JUnit, **120/120** GameTests in `27.51 s`, `EXACT_MISSING_KEYS=0`, `SCREEN_BTN_OVERLAPS=0`).
- Clean-build `10.0.0` benchmark: `MasterAllSystemsPerformanceTest` (Space NTR/Kilopower + ADS + Monumental, `n = 3,000`, exact replay) **mean `0.000510 ms`**, `P50 = 0.0004 ms`, `P95 = 0.0008 ms`, `P99 = 0.0011 ms`, `max = 0.0287 ms`.
- Release JAR inspection & isolated runtime verification: `build/libs/nucleolab-10.0.0.jar` (`3,364,518` bytes, `3,097` entries, `794` classes, `403` deterministic 16×16 PNGs, `2,604` matched `en_us`/`zh_cn` keys, `META-INF/LICENSE`, 84 `neoforge:mod_loaded` compat recipes, `32` achievement JSONs) passed all **120/120** required GameTests in `13.03 s` (exit 0, `FROM_JAR=622`, `FROM_BUILD_CLASSES=0`) under `.local/jarcheck-1000/mods/`. Exported `build/nucleolab-10.0.0-source.zip`.

### WP-81 – WP-85 (Official `10.1.0` Complete 1:1 Monumental Coverage, Client-Sync Bug Fixes & Full Bilingual UI Polish)

- 2026-12-27 UTC · Released official **`10.1.0`** expanding true 1:1 Steve-scale monumental coverage across ALL remaining large facilities (`11` total `MonumentalKind`s), squashing 6 subtle client-sync/shielding/radius bugs across the entire codebase, and localizing 72 remaining hardcoded English labels across 33 UI Screens (`ScreenUiTranslations`, `2,685` matched `en_us`/`zh_cn` keys).
- **Five New True 1:1 Monumental Facilities + Expanded-AABB 3D Renderers**: `/nucleolab demo linac_ring` (`19×6×19` 2 K SRF LINAC Tunnel + FODO Synchrotron Storage Ring + Klystrons + Beam Dump), `fuel_canyon` (`15×7×13` UF₆ Centrifuge Cascade + PUREX 30% TBP Pulse Canyon), `csns_hall` (`15×8×15` CSNS Spallation Monolith + Radial TOF Beams), `ssrf_ring` (`17×7×17` SSRF/HEPS Undulator Ring + Bragg Hutch), and `metrology_hall` (`17×8×13` ISO 8529 Low-Scatter Elevated Grating Hall + 1 m MnSO₄ Pit); expanded `NuclearTrophyPedestal` from 6 → **10** rotating glowing 3D miniature monument holograms.
- **Six Real Bugs Audited & Fixed**:
  1. Fixed 5 silent client-sync `getUpdateTag` → `loadAdditional` bugs (`HotCellBlockEntity` `Manip`, `OnionColliderBlockEntity` `L`, `IsoDosimetryRailBlockEntity` `Ph`, `ManganeseBathBlockEntity` `Fill`, `NeutronCalibrationBlockEntity` `Cone`) where empty client inventories overwrote synced 3D visual state.
  2. Fixed `RingAcceleratorBlockEntity.hasBeamDumpNearby()` scan radius (`±4 → ±10` with `level.isLoaded` guard) so true 1:1 Synchrotron Rings detect perimeter Beam Dump shields.
  3. Added missing `RadiationField.profile(...)` attenuation for `HOT_CELL_WORKSTATION` (`LEAD_GLASS`), `MANGANESE_BATH_TANK` (`WATER`), and 5 heavy steel/cryomodule monumental blocks (`CONCRETE`).
- Full clean offline verification: `./gradlew clean runData` + `./gradlew test runGameTestServer build --offline` exited 0 (**138/138** JUnit, **123/123** GameTests in `32.43 s`, `EXACT_MISSING_KEYS=0`, `SCREEN_BTN_OVERLAPS=0`, `0` unread `getUpdateTag` keys across all 77 BlockEntities).
- Release JAR inspection & isolated runtime verification: `build/libs/nucleolab-10.1.0.jar` (`3,391,734` bytes, `3,099` entries, `796` classes, `403` deterministic 16×16 PNGs, `2,685` matched `en_us`/`zh_cn` keys, `META-INF/LICENSE`) passed all **123/123** required GameTests in `13.52 s` (exit 0, `FROM_JAR=623`, `FROM_BUILD_CLASSES=0`) under `.local/jarcheck-1010/mods/`. Exported `build/nucleolab-10.1.0-source.zip`.

### WP-86 – WP-92 (Official `11.0.0` Clinical PET/CT, Neutron Cross-Sections, Control Room EOP Drills & 45 Achievements Release)

- 2026-12-27 UTC · Released official **`11.0.0`** — adding Clinical TOF PET/CT & SPECT Nuclear Medicine Tomograph (`7×5×9` 1:1 Clinical Suite #12), Breit-Wigner Neutron Cross-Section & Doppler Broadening Lab (`U-238` `6.67 eV` `300 K → 1200 K` negative feedback $\alpha_D < 0$), Interactive Control Room Emergency Operating Procedure (EOP) Drill Simulator (`6` scenarios + SRO License Badge), **3 new core nuclides (`ac225`, `gd155`, `be10` → 55 total)**, **45 visible vanilla achievements**, **45 bilingual quiz questions**, **Stage 13 experiments (`exp_81`–`exp_84` → 84 total)**, `/nucleolab nuclear_medicine_center`, `/nucleolab demo pet_ct_suite`, **92 optional Create/AE2/Tinkers' compat recipes**, and **10 new deterministic 16×16 PNGs (`413` total)**.
- Full clean offline verification: `./gradlew clean runData` + `./gradlew test runGameTestServer build --offline` exited 0 (**143/143** JUnit, **125/125** GameTests in `29.89 s`, `EXACT_MISSING_KEYS=0`, `SCREEN_BTN_OVERLAPS=0`, `0` unread `getUpdateTag` keys across all 80 BlockEntities).
- Clean-build `11.0.0` benchmark: `MedicinePerformanceTest` (PET/SPECT + Cross-Section + Drill, `n = 3,000`, exact replay) **mean `0.010911 ms`**, `P50 = 0.0084 ms`, `P95 = 0.0164 ms`, `P99 = 0.0243 ms`, `max = 0.3002 ms`.
- Release JAR inspection & isolated runtime verification: `build/libs/nucleolab-11.0.0.jar` (`3,532,704` bytes, `3,214` entries, `821` classes, `413` deterministic 16×16 PNGs, `2,933` matched `en_us`/`zh_cn` keys, `92` compat recipes, `47` achievement JSONs, `META-INF/LICENSE`) passed all **125/125** required GameTests in `13.14 s` (exit 0, `FROM_JAR=641`, `FROM_BUILD_CLASSES=0`) under `.local/jarcheck-1100/mods/`. Exported `build/nucleolab-11.0.0-source.zip`.

### WP-93 – WP-99 (Official `12.0.0` Nobel Hall of Nuclear & Particle Physics, 1:1 Scale Inspector & 55 Achievements Release)

- 2026-12-27 UTC · Released official **`12.0.0`** — Nobel Hall of Nuclear & Particle Physics: 1:1 `7×7×7` Superheated Liquid-H₂ Bubble Chamber (Pair Production spirals, $\Lambda^0$ Vee & 1973 Gargamelle Weak Neutral Current), 1:1 `15×15×15` Super-Kamiokande & SNO Heavy-Water Cherenkov Neutrino Observatory (`41.4°` sharp $\mu$ vs fuzzy $e$ rings, `180°` Earth-crossing $\nu_\mu$ oscillation, SNO CC `34%` vs NC `100%`), 1:1 `7×19×7` Pound–Rebka 19-Meter Mössbauer Gravitational Redshift Tower (`⁵⁷Co/⁵⁷Fe` `14.41 keV`, $\Delta f/f = gH/c^2$, `0.62 µm/s` piezo & α-Fe Zeeman sextet), Survival **1:1 Monumental Scale Inspector (`blueprint_scale_inspector`)** auditing all 15 monumental structures, **3 new core nuclides (`co57`, `bi209`, `ar39` → 58 total)**, **55 visible vanilla achievements**, **50 bilingual quiz questions**, **Stage 14 experiments (`exp_85`–`exp_88` → 88 total)**, `/nucleolab nobel_hall`, 3 new 1:1 demos (`bubble_chamber`, `super_k_tank`, `pound_rebka_tower`), **100 optional Create/AE2/Tinkers' compat recipes**, and **11 new deterministic 16×16 PNGs (`424` total)**.
- Full clean offline verification: `./gradlew clean runData` + `./gradlew test runGameTestServer build --offline` exited 0 (**148/148** JUnit, **127/127** GameTests in `32.91 s`, `EXACT_MISSING_KEYS=0`, `SCREEN_BTN_OVERLAPS=0`, `0` unread `getUpdateTag` keys across all 83 BlockEntities).
- Clean-build `12.0.0` benchmark: `NobelPerformanceTest` (Bubble Chamber + Super-K/SNO + Mössbauer GR, `n = 3,000`, exact replay) **mean `0.017109 ms`**, `P50 = 0.0170 ms`, `P95 = 0.0184 ms`, `P99 = 0.0403 ms`, `max = 0.3645 ms`.
- Release JAR inspection & isolated runtime verification: `build/libs/nucleolab-12.0.0.jar` (`3,664,553` bytes, `3,331` entries, `847` classes, `424` deterministic 16×16 PNGs, `3,090` matched `en_us`/`zh_cn` keys, `100` compat recipes, `57` achievement JSONs, `META-INF/LICENSE`) passed all **127/127** required GameTests in `13.23 s` (exit 0, `FROM_JAR=660`, `FROM_BUILD_CLASSES=0`) under `.local/jarcheck-1200/mods/`. Exported `build/nucleolab-12.0.0-source.zip`.

### WP-100 – WP-106 (Official `13.0.0` Quantum & Precision Nuclear Physics Institute, ALARA Emergency Kit & 65 Achievements Release)

- 2026-12-27 UTC · Released official **`13.0.0`** — Quantum & Precision Nuclear Physics Institute: Bethe–Weizsäcker SEMF Nuclear Binding Energy & Supernova Iron-Wall Simulator Bench (`32`-point live $B/A$ curve, D-T fusion / U-235 fission climb vs endothermic `⁵⁶Fe + ⁵⁶Fe` Iron Wall), 1:1 `7×7×7` Superconducting 7-Tesla Cryogenic Penning Trap Mass Spectrometer (`f_c = qB / (2πm)` ppb weighing of `¹¹Li` 2-neutron halo, doubly-magic `¹³²Sn`, and BASE antiproton CPT symmetry), 1:1 `7×7×7` 1957 Chien-Shiung Wu (吴健雄) `10 mK` Adiabatic Demagnetization `⁶⁰Co` Parity Violation Cryostat (`B ↑ ↔ B ↓` beta asymmetry reversal vs constant isotropic 1.17/1.33 MeV gammas), Survival **ALARA Nuclear Emergency & KI Decontamination Kit (`nuclear_emergency_kit`)** halving cumulative dose, **2 new core nuclides (`li11`, `fe56` → 60 total)**, **65 visible vanilla achievements**, **60 bilingual quiz questions**, **Stage 15 experiments (`exp_89`–`exp_92` → 92 total)**, `/nucleolab quantum_nuclear_lab`, 2 new 1:1 demos (`penning_trap`, `wu_cryostat` → 17/17 total), **108 optional Create/AE2/Tinkers' compat recipes**, and **10 new deterministic 16×16 PNGs (`434` total)**.
- Full clean offline verification: `./gradlew clean runData` + `./gradlew test runGameTestServer build --offline` exited 0 (**153/153** JUnit, **129/129** GameTests in `29.50 s`, `EXACT_MISSING_KEYS=0`, `SCREEN_BTN_OVERLAPS=0`, `0` unread `getUpdateTag` keys across all 86 BlockEntities).
- Clean-build `13.0.0` benchmark: `QuantumPerformanceTest` (SEMF + Penning Trap + Wu 10 mK Parity, `n = 3,000`, exact replay) **mean `0.004789 ms`**, `P50 = 0.0045 ms`, `P95 = 0.0067 ms`, `P99 = 0.0069 ms`, `max = 0.0759 ms`.
- Release JAR inspection & isolated runtime verification: `build/libs/nucleolab-13.0.0.jar` (`3,788,554` bytes, `3,439` entries, `871` classes, `434` deterministic 16×16 PNGs, `3,265` matched `en_us`/`zh_cn` keys, `108` compat recipes, `67` achievement JSONs, `META-INF/LICENSE`) passed all **129/129** required GameTests in `12.55 s` (exit 0, `FROM_JAR=677`, `FROM_BUILD_CLASSES=0`) under `.local/jarcheck-1300/mods/`. Exported `build/nucleolab-13.0.0-source.zip`.

### WP-107 – WP-113 (Official `14.0.0` Applied Nuclear Industry, Radon Safety, Deep-Space MMRTG Bay & 75 Achievements Release)

- 2026-12-27 UTC · Released official **`14.0.0`** — Applied Nuclear Industry, Radon Home Safety & Deep-Space RTG Bay: 1:1 `11×9×11` Industrial Co-60 Panoramic Gamma Sterilization Maze Bunker (`3.5 kGy` food, `25 kGy` ISO 11137 medical sterilization, `55 kGy` polymer cross-linking, proving `0.00 Bq` induced radioactivity), Indoor Radon-222 Mitigation & Lung-Dose ALARA Lab (`WHO 100 / EPA 148 Bq/m³`, >90% dose reduction via Sub-Slab Depressurization + HRV), 1:1 `9×7×9` Interplanetary MMRTG & 26% Free-Piston Stirling `77 K` Thermal-Vacuum Chamber (`Pu-238` Voyager Year 45, `Am-241` ESA, `Sr-90` bremsstrahlung shield rejection, `Po-210`), Survival **Portable `¹⁹²Ir` Industrial Gamma Radiography Camera (`gamma_radiography_camera`)** scanning 6 m behind solid walls, **2 new core nuclides (`po210`, `ir192` → 62 total)**, **75 visible vanilla achievements**, **70 bilingual quiz questions**, **Stage 16 experiments (`exp_93`–`exp_96` → 96 total)**, `/nucleolab applied_nuclear_park`, 2 new 1:1 demos (`gamma_bunker`, `mmrtg_chamber` → 19/19 total), **116 optional Create/AE2/Tinkers' compat recipes**, and **10 new deterministic 16×16 PNGs (`444` total)**.
- Full clean offline verification: `./gradlew clean runData` + `./gradlew test runGameTestServer build --offline` exited 0 (**158/158** JUnit, **131/131** GameTests in `29.42 s`, `EXACT_MISSING_KEYS=0`, `SCREEN_BTN_OVERLAPS=0`, `0` unread `getUpdateTag` keys across all 89 BlockEntities).
- Clean-build `14.0.0` benchmark: `AppliedPerformanceTest` (Gamma Sterilization + Radon + MMRTG, `n = 3,000`, exact replay) **mean `0.001909 ms`**, `P50 = 0.0016 ms`, `P95 = 0.0022 ms`, `P99 = 0.0029 ms`, `max = 0.2295 ms`.
- Release JAR inspection & isolated runtime verification: `build/libs/nucleolab-14.0.0.jar` (`3,918,586` bytes, `3,550` entries, `898` classes, `444` deterministic 16×16 PNGs, `3,444` matched `en_us`/`zh_cn` keys, `116` compat recipes, `77` achievement JSONs, `META-INF/LICENSE`) passed all **131/131** required GameTests in `12.89 s` (exit 0, `FROM_JAR=697`, `FROM_BUILD_CLASSES=0`) under `.local/jarcheck-1400/mods/`. Exported `build/nucleolab-14.0.0-source.zip`.

### WP-114 – WP-120 (Official `15.0.0` Centennial Capstone: 100 Guided Experiments, 64 Core Nuclides, 85 Achievements, 21 1:1 Monuments Release)

- 2026-12-27 UTC · Released official **`15.0.0`** — Centennial Capstone Edition: 1:1 `9×9×9` Cosmic-Ray Muography Pyramid & Volcano Tomography Telescope (3-plane scintillator coincidence, 10×10 tomogram revealing Khufu's 30 m Big Void, volcano magma conduit, and dense `UO₂` corium shadow), 1:1 `9×13×9` Fusion Tritium Breeding (`⁶Li(n,α)T`) & `24 K` Cryogenic Hydrogen-Isotope Distillation Tower (`TBR ≥ 1.05`, Pd-Ag membrane, `H₂/HD/HT/D₂/DT/T₂` separation, ZrCo solid getter safety), Survival **Portable Cosmic-Ray Muon Pocket Hodoscope (`muon_pocket_scanner`)**, upgraded **12-mode Trophy Pedestal**, **2 new core nuclides (`li6`, `he4` → 64 total)**, **85 visible vanilla achievements**, **80 bilingual quiz questions**, **Stage 17 experiments (`exp_97`–`exp_100` → 100 total!)**, `/nucleolab centennial_pavilion`, 2 new 1:1 demos (`muography_telescope`, `tritium_plant` → 21/21 total), **124 optional Create/AE2/Tinkers' compat recipes**, and **8 new deterministic 16×16 PNGs (`452` total)**.
- Full clean offline verification: `./gradlew clean runData` + `./gradlew test runGameTestServer build --offline` exited 0 (**162/162** JUnit, **133/133** GameTests in `30.41 s`, `EXACT_MISSING_KEYS=0`, `SCREEN_BTN_OVERLAPS=0`, `0` unread `getUpdateTag` keys across all 91 BlockEntities, `200/200` blocks with loot & recipes).
- Clean-build `15.0.0` benchmark: `CentennialPerformanceTest` (Muography + 24 K Tritium Fuel Cycle, `n = 3,000`, exact replay) **mean `0.000913 ms`**, `P50 = 0.0009 ms`, `P95 = 0.0011 ms`, `P99 = 0.0013 ms`, `max = 0.0157 ms`.
- Release JAR inspection & isolated runtime verification: `build/libs/nucleolab-15.0.0.jar` (`4,026,981` bytes, `3,644` entries, `916` classes, `452` deterministic 16×16 PNGs, `3,601` matched `en_us`/`zh_cn` keys, `124` compat recipes, `86` achievement JSONs, `META-INF/LICENSE`) passed all **133/133** required GameTests in `13.24 s` (exit 0, `FROM_JAR=710`, `FROM_BUILD_CLASSES=0`) under `.local/jarcheck-1500/mods/`. Exported `build/nucleolab-15.0.0-source.zip`.

### WP-121 – WP-125 (Official `15.1.0` Hardened QA, 43-Screen Dynamic i18n & Bug-Fix Release)

- 2026-12-27 UTC · Released hardened **`15.1.0`** (`276ea2e`):
  1. Fixed `NuclideChart.java` Segre chart bounds (`nRange=150→160, zRange=100→104`) so `Cf-252` (`N=154, Z=98`) is no longer clipped off the chart.
  2. Rewrote `LabNotebookScreen.java` stage bar into a 2-row paginated `< Stage X/N >` + 6-wide pill navigator, eliminating 14 px clipped buttons across 17–20+ stages.
  3. Fixed `CvdReactorBlockEntity.java` energy storage (`maxExtract=0` previously blocked internal `45 FE/t` draw and clamped NBT reload to `2,000 FE`) by replacing it with a dedicated `CvdBattery`.
  4. Guarded `CosmicRibBlockEntity.java` negative `Tgt` NBT ordinal with `Math.floorMod`.
  5. Replaced 174 dynamic UI literals across 43 legacy Screens via `ScreenControlsTranslations` (+258 bilingual keys) and added `AllBlockEntitiesStressGameTests` + `ComprehensiveIntegrityTest`.
- Verified **165/165** JUnit, **136/136** GameTests, isolated JAR (`4,055,917` B, `FROM_JAR=712`, `FROM_BUILD_CLASSES=0`).

### WP-126 – WP-131 (Official `16.0.0` Nuclear History & Deep-Time Museum + 100/100 Achievements)

- 2026-12-27 UTC · Released **`16.0.0`** (`3a8c18c`) — `/nucleolab nuclear_history_museum` (`31×11×17`), 1:1 `11×9×11` Oklo (`1.7 Ga` Gabon Natural Fission Reactor), 1:1 `13×9×13` Chicago Pile-1 (`1942` AGOT Graphite & SCRAM Axe), 1:1 `11×7×9` `5 MV` Tandem AMS, Survival `oklo_geochron_hammer`, **100/100 Achievements**, Stage 18 (`104` exps), `66` core nuclides (`al26`, `pu244`), `24` 1:1 monuments, `90` Quiz Qs, `15-Mode` Trophy, `132` compat recipes.
- Verified **169/169** JUnit, **138/138** GameTests, isolated JAR (`4,194,964` B, `FROM_JAR=730`, `FROM_BUILD_CLASSES=0`).

### WP-132 – WP-137 (Official `17.0.0` Precision Quantum Frontier + 100/100 Quiz Bank)

- 2026-12-27 UTC · Released **`17.0.0`** (`251f6ed`) — `/nucleolab precision_frontier_wing` (`31×11×17`), 1:1 `11×7×11` Cold-Neutron `⁵⁸Ni` Supermirror SANS, 1:1 `9×9×9` Ultracold Neutron Halbach Magnetic Bottle (`877.75 s` vs `887.7 s` lifetime puzzle), 1:1 `11×9×11` Fermilab Muon `g−2` `3.094 GeV/c` Magic-Momentum Ring, Survival `neutron_spin_compass`, **100/100 Bilingual Quiz Bank**, `110` Achievements, Stage 19 (`108` exps), `68` core nuclides (`ni58`, `b10`), `27` 1:1 monuments, `18-Mode` Trophy, `140` compat recipes.
- Verified **173/173** JUnit, **140/140** GameTests, isolated JAR (`4,326,992` B, `FROM_JAR=748`, `FROM_BUILD_CLASSES=0`).

### WP-138 – WP-143 (Official `18.0.0` Cosmos, Antimatter & Multimessenger Dome — 20 Stages, 120 Achievements, 30 1:1 Monuments)

- 2026-12-27 UTC · Released **`18.0.0`** (`eca8424`) — `/nucleolab cosmos_antimatter_dome` (`31×11×17`), 1:1 `11×9×11` CERN AD/ELENA & ALPHA-g Antihydrogen Gravity Drop Tower, 1:1 `13×7×13` LIGO Interferometer & GW170817 Kilonova / SN 1987A Observatory, 1:1 `11×9×11` Borexino Solar Core `pp`/CNO Dome, Survival `antimatter_containment_flask`, **20 Stages**, `112` exps, `120` Achievements, `70` core nuclides (`be7`, `co56`), `30` 1:1 monuments, `21-Mode` Trophy, `148` compat recipes.
- Verified **177/177** JUnit, **142/142** GameTests, isolated JAR (`4,447,333` B, `FROM_JAR=766`, `FROM_BUILD_CLASSES=0`).

### WP-144 – WP-145 (Official `18.1.0` 30-Monument Blueprint Atlas, Deep Survival Obtainability & Bug-Fix Hardening)

- 2026-12-27 UTC · Released **`18.1.0`** — upgraded Survival `BlueprintView` from 12 to **17 pages** documenting all **30/30 True 1:1 Monuments** with exact `W×H×D m` specs & `/nucleolab demo` commands; added missing `level.isLoaded(adj)` chunk-load guard in `CvdReactorBlockEntity`'s neighbor FE loop; added `Math.floorMod` press guard in `CosmicRibBlockEntity`; localized the remaining 10 raw English enum labels in `DatingAstrophysicsScreen` and `NuclearForensicsScreen`; added automated 360-item survival obtainability test (`338` recipes + `3` ores + `19` verified machine outputs, `0` unreachable items) and 100-BE + 7-field-tool stress GameTests.
- Full clean offline verification: `./gradlew clean runData` (`2,403` files) + `./gradlew test runGameTestServer build --offline` exited 0 (**178/178** JUnit, **143/143** GameTests in `40.97 s`).
- Release JAR inspection & isolated runtime verification: `build/libs/nucleolab-18.1.0.jar` (`4,459,150` bytes, `4,001` entries, `995` classes, `485` deterministic 16×16 PNGs, `4,382` matched `en_us`/`zh_cn` keys, `148` compat recipes, `122` achievement JSONs, `113` experiment JSONs, `META-INF/LICENSE`) passed all **143/143** required GameTests in `15.23 s` (exit 0, `FROM_JAR=766`, `FROM_BUILD_CLASSES=0`) under `.local/jarcheck-1810/mods/`. Exported `build/nucleolab-18.1.0-source.zip`.

### WP-146 – WP-151 (Official `19.0.0` Nuclear Engineering Frontier Hall — 21 Stages, 130 Achievements, 72 Nuclides, 33 1:1 Monuments)

- 2026-12-27 UTC · Released **`19.0.0`** — `/nucleolab engineering_frontier_hall` (`31×11×17`), 1:1 `11×9×11` `18 MeV` `H⁻` Stripper-Foil Self-Shielded Medical Cyclotron Vault (`¹⁸F`/`⁶⁸Ga`/`²²⁵Ac`, `99.5%` extraction, `< 2 µSv/h` ALARA), 1:1 `11×9×11` Thorium `99.99% ⁷Li` FLiBe Molten-Salt Redox (`UF₄/UF₃ ≈ 45`) + Online He-Sparging (exact Bateman `I-135 → Xe-135` elimination of the 9-hr PWR iodine pit!) + `²³³Pa` holdup loop, 1:1 `11×9×11` ITER/EAST `W-184` Monoblock Divertor (`N₂`/`Ne` radiative detachment `20 → < 4 MW/m²` + RMP ELM suppression), Survival Digital ALARA Wristwatch Dosimeter (`rad_dosimeter_watch`), **21 Stages**, `116` exps, `130` Achievements, `72` core nuclides (`li7`, `w184`), `33` 1:1 monuments (18-page Notebook Blueprint Atlas), `24-Mode` Trophy, `156` compat recipes, `496` deterministic 16×16 PNGs.
- Full clean offline verification: `./gradlew clean runData` (`2,481` files) + `./gradlew test runGameTestServer build --offline` exited 0 (**182/182** JUnit, **145/145** GameTests in `38.90 s`).
- Release JAR inspection & isolated runtime verification: `build/libs/nucleolab-19.0.0.jar` (`4,584,060` bytes, `4,118` entries, `1,021` classes, `496` deterministic 16×16 PNGs, `4,507` matched `en_us`/`zh_cn` keys, `156` compat recipes, `132` achievement JSONs, `117` experiment JSONs, `META-INF/LICENSE`) passed all **145/145** required GameTests in `14.46 s` (exit 0, `FROM_JAR=785`, `FROM_BUILD_CLASSES=0`) under `.local/jarcheck-1900/mods/`. Exported `build/nucleolab-19.0.0-source.zip`.

### WP-152 – WP-157 (Official `20.0.0` Grand Sanctuary — 22 Stages, 120 Experiments, 140 Achievements, 75 Nuclides, 36/36 1:1 Monuments)

- 2026-12-27 UTC · Released **`20.0.0`** — `/nucleolab grand_20_sanctuary` (`31×11×17`), 1:1 `11×9×11` LEGEND-1000 / CDEX-1T `⁸⁸% ⁷⁶Ge` `0νββ` LAr Veto + PSD Cryostat (`T½ > 10²⁸ yr`, `bg < 10⁻⁴ /keV·kg·yr`), 1:1 `13×9×13` 1 MWe Deep-Space Nuclear Electric Propulsion Xenon Hall/Gridded-Ion Bay (`5,600 s` `I_sp`, `3.2 MWth` closed-Brayton Stefan-Boltzmann `T⁴` radiator tradeoff), 1:1 `11×9×11` ITER `20 K` `300 m/s` `D₂+Ne` Shattered-Pellet Disruption Mitigator (crossing Rosenbluth critical density `n_e/n_crit > 1.2` to kill runaway electrons `< 0.1 MA`), Survival Nuclear Facility Diagnostics Survey Tablet (`radiation_survey_tablet`), **22 Stages**, **EXACT `120` Experiments**, **EXACT `140` Achievements**, **EXACT `75` Core Nuclides (`ge76`, `xe131`, `ca48`)**, **EXACT `36/36` True 1:1 Monuments** (filling Notebook BlueprintView Pages 13–18 `6×6` with zero empty slots), `27-Mode` Trophy, `164` compat recipes, `507` deterministic 16×16 PNGs.
- Full clean offline verification: `./gradlew clean runData` (`2,562` files) + `./gradlew test runGameTestServer build --offline` exited 0 (**186/186** JUnit, **147/147** GameTests in `33.13 s`).
- Release JAR inspection & isolated runtime verification: `build/libs/nucleolab-20.0.0.jar` (`4,708,623` bytes, `4,237` entries, `1,046` classes, `507` deterministic 16×16 PNGs, `4,631` matched `en_us`/`zh_cn` keys, `164` compat recipes, `142` achievement JSONs, `121` experiment JSONs, `META-INF/LICENSE`) passed all **147/147** required GameTests in `14.93 s` (exit 0, `FROM_JAR=803`, `FROM_BUILD_CLASSES=0`) under `.local/jarcheck-2000/mods/`. Exported `build/nucleolab-20.0.0-source.zip`.

### WP-158 – WP-163 (Official `21.0.0` Quantum & Bio-Nuclear Frontiers + Deep Chunk/NaN Hardening — 23 Stages, 150 Achievements, 120 Quiz Qs, 39 1:1 Monuments)

- 2026-12-27 UTC · Released **`21.0.0`** — `/nucleolab quantum_bio_wing` (`31×11×17`), 1:1 `11×9×11` Clinical `3.0 T` Superconducting MRI/NMR Suite (`0.00 µSv` zero ionizing dose, `127.73 MHz` ¹H Larmor, `T₁`/`T₂`, 5-Gauss safety), 1:1 `11×9×11` Heavy-Ion Radiobiology & DNA `LET`/`RBE`/`OER` Microbeam Lab ($S(D)=e^{-\alpha D-\beta D^2}$, `¹²C` defeating hypoxic tumors + `5×2 Gy` fractionation), 1:1 `11×9×11` `²²⁹Th` (`8.3557 eV`, `148.38 nm`) VUV Solid-State Nuclear Optical Clock (`10⁻¹⁹·⁶` stability, sub-mm gravitational redshift), Survival `5-Gauss` Stray-Field Magnetometer Wand (`gauss_magnetometer_wand`), **EXACT `150` Achievements**, **EXACT `120` Bilingual Quiz Questions**, **23 Stages (`124` exps)**, **`78` Core Nuclides (`h1`, `c12`, `th229`)**, **`39` True 1:1 Monuments (19-page Blueprint Atlas)**, **`30-Mode` Trophy**, **`100` zero-overlap Screens**, **`172` compat recipes**, `518` deterministic 16×16 PNGs.
- Hardened fixes included in `21.0.0`:
  1. Guarded 19 cross-chunk `getBlockState`/`getBlockEntity` lookups across `FusionFacilityScanner`, `PlantReactorControllerBlockEntity`, and `PlantContent` (`PlantPowerBridge.Hook`) with `isLoaded(...)`.
  2. Added `UniversalPhysicsFuzzTest` fuzzing all **69** pure-Java `*Simulator` classes across extreme negative/zero/huge inputs, uncovering and fixing division-by-zero `Infinity` in `UpstreamProcessSimulator.evaluateCvCurve` and negative-sqrt `NaN` in `NeutronCrossSectionSimulator.sigmaBarns`.
  3. Caught and resolved a Tinkers' Construct compat recipe collision (`gauss_magnetometer_wand_alloy` vs `neutron_spin_compass_alloy`) via `ComprehensiveIntegrityTest`.
- Full clean offline verification: `./gradlew clean runData` (`2,643` files) + `./gradlew test runGameTestServer build --offline` exited 0 (**191/191** JUnit, **149/149** GameTests in `31.29 s`).
- Release JAR inspection & isolated runtime verification: `build/libs/nucleolab-21.0.0.jar` (`4,854,574` bytes, `4,357` entries, `1,072` classes, `518` deterministic 16×16 PNGs, `4,879` matched `en_us`/`zh_cn` keys, `172` compat recipes, `152` achievement JSONs, `125` experiment JSONs, `META-INF/LICENSE`) passed all **149/149** required GameTests in `14.57 s` (exit 0, `FROM_JAR=822`, `FROM_BUILD_CLASSES=0`) under `.local/jarcheck-2100/mods/`. Exported `build/nucleolab-21.0.0-source.zip`.

### WP-164 – WP-169 (Official `22.0.0` Nuclear Civilization & Extreme Frontier Pavilion — 24 Stages, 128 Exps, 80 Nuclides, 42/42 1:1 Monuments, 160 Achievements)

- 2026-12-27 UTC · Released **`22.0.0`** — `/nucleolab civilization_pavilion` (`31×11×17`), 1:1 `11×9×11` Heavy-Water (`D₂O`) Girdler-Sulfide Isotope Separation Tower (`32 °C` Cold `α=2.33` / `130 °C` Hot `α=1.80` + Vacuum Distillation `99.75% D₂O` + `H₂S` closed-loop interlock, unlocks `h2`), 1:1 `11×9×11` Aneutronic `D–³He` / `p–¹¹B` Field-Reversed Configuration (FRC) & Direct Electrostatic Converter (`~68%` direct recovery `<5%` neutrons for `D–³He`, hot-ion `Ti >> Te` Bremsstrahlung wall solver `<0.1%` neutrons for `p–¹¹B`, unlocks `he3`), 1:1 `11×9×11` Nuclear Desalination & District-Heating Cogeneration Plant (12-effect MED + Warm-Nuclear City CHP `>82%` thermal utilization + 3-loop `P_clean > P_steam` positive-pressure barrier guaranteeing strictly `0.00 Bq/L` drinking water), Survival WHO Drinking-Water & Coolant Tritium Quality Tester (`tritium_water_tester`), **24 Complete Stages (`4×6` exact Notebook grid)**, **`128` Guided Experiments**, **EXACT `80` Core Nuclides (`h2`, `he3`)**, **EXACT `160` Visible Achievements**, **EXACT `42/42` True 1:1 Monuments (exact `6/6` full BlueprintView Page 19)**, **`33-Mode` Trophy**, **`103` zero-overlap Screens**, **`180` compat recipes**, `529` deterministic 16×16 PNGs, **`5,003/5,003` matched bilingual keys**.
- Full clean offline verification: `./gradlew clean runData` (`2,721` files, `0` stale) + `./gradlew test runGameTestServer build --offline` exited 0 (**195/195** JUnit across 68 suites, `UniversalPhysicsFuzzTest` `72` simulators / `137` methods / `817` calls / `0` failures, `22` `*PerformanceTest` microbenchmarks with `< 0.48 ms` summed, **151/151** GameTests in `32.27 s` including all `112` EntityBlocks, `97` Menus, `23` `/nucleolab` campuses, and `42/42` `MonumentalScanner` branches).
- Release JAR inspection & isolated runtime verification: `build/libs/nucleolab-22.0.0.jar` (`4,982,433` bytes, `4,474` entries, `1,098` classes, `529` deterministic 16×16 PNGs, `5,003` matched `en_us`/`zh_cn` keys, `180` compat recipes, `META-INF/LICENSE`) passed all **151/151** required GameTests in `15.43 s` (exit 0, `FROM_JAR=841`, `FROM_BUILD_CLASSES=0`) as the sole mod under `jarcheck22/run/mods/`. Exported `build/nucleolab-22.0.0-source.zip`.

### WP-170 – WP-171 (Official `22.1.0` Forensic Hardening, 130-Question Exam Bank, Academician Medallion & Permanent Asset Guard)

- 2026-12-27 UTC · Released **`22.1.0`** — comprehensive forensic audit & polish pass:
  1. Added `paraffin_block` to `BlockTags.MINEABLE_WITH_SHOVEL` & `BlockTags.MINEABLE_WITH_AXE` (`242/242` blocks — 100% tool-tagged).
  2. Guarded corrupted negative NBT ordinal loads with `Math.floorMod` across 5 legacy BlockEntities (`RingAcceleratorBlockEntity`, `NeutronDetectorBenchBlockEntity`, `OnionColliderBlockEntity`, `IsoDosimetryRailBlockEntity`, `NeutronCalibrationBlockEntity`).
  3. Upgraded `academician_medallion` (`AcademicianMedallionItem`, 100% save-compatible) into a live survival Mastery Scorecard & Next-Experiment Navigator (Right-Click) + 60 s Facility Tour Focus Speed/Night-Vision tool (Shift+Right-Click), verified inside `AllBlockEntitiesStressGameTests`.
  4. Expanded `NuclearQuizBank` from `120` to **EXACT `130` Bilingual Questions** covering Stage 24 (`Girdler-Sulfide D₂O`, `Aneutronic D–³He/p–¹¹B FRC`, `0.00 Bq/L Nuclear Desalination & City CHP`, WHO `10,000 Bq/L` Tritium limit), bringing bilingual coverage to **`5,068/5,068` matched keys**.
  5. Promoted static asset checks into permanent JUnit suite `AssetAndSchemaIntegrityTest` verifying `635` generated models → existing `529` crisp `16×16` PNGs, `242/242` mineable tags, `5,068/5,068` key parity, `130/130` Quiz localizations, and `42/42` Monument entries; updated `docs/PHYSICS.md` through `22.1.0`.
- Full clean offline verification: `./gradlew clean runData` (`2,723` cache entries, `2,722` resource files, `0` stale) + `./gradlew test runGameTestServer build --offline` exited 0 (**198/198** JUnit across 69 suites, **151/151** GameTests in `35.00 s`).
- Release JAR inspection & isolated runtime verification: `build/libs/nucleolab-22.1.0.jar` (`4,996,894` bytes, `4,477` entries, `1,099` classes, `529` deterministic 16×16 PNGs, `5,068` matched `en_us`/`zh_cn` keys, `180` compat recipes, `130` bilingual Quiz Qs, `META-INF/LICENSE`) passed all **151/151** required GameTests in `16.38 s` (exit 0, `FROM_JAR=842`, `FROM_BUILD_CLASSES=0`) as the sole mod under `jarcheck221/run/mods/`. Exported `build/nucleolab-22.1.0-source.zip` and verified offline clean rebuild (`4,354` JAR files byte-for-byte identical, `BYTE_DIFFS=0`, `198/198` JUnit).

### WP-172 (Official `22.2.0` Quiz Anti-Spoiler Fix, Personal OSL Film-Badge, Student Classroom Commands & Save/NBT Regression Suite)

- 2026-12-27 UTC · Released **`22.2.0`**:
  1. Fixed genuine UX/spoiler bug in `NuclearQuizBlockEntity` & `NuclearQuizScreen`: previously the explanation panel spoiled the upcoming question immediately before answering; now `lastExplainedIndex` (`reading(4)`) hides spoilers prior to answering and displays the explanation of the question just answered, plus localized the Quiz header (`5,075/5,075` matched bilingual keys).
  2. Upgraded `nucleolab:lab_badge` (`RadiationSafetyBadgeItem`, 100% save-compatible) into a live Personal OSL Film-Badge & ALARA Pocket Reference Card (Right-Click: real-time 3D `α/β/γ/n` dose breakdown & `100 µSv` ALARA stay-time; Shift+Right-Click: ALARA Golden Rules + live worn Lead-Borated Exosuit γ/n protection `%`).
  3. Opened non-OP student commands `/nucleolab status` and `/nucleolab handbook` (`permission 0`) for multiplayer classrooms while keeping all world-builder & `discovery` subcommands strictly OP-only (`permission 2`).
  4. Added `SaveCompatibilityGameTests` verifying `0.1.0-mvp` legacy save upgrade, `-99` corrupted negative NBT survival across all 5 hardened BlockEntities, Quiz anti-spoiler behavior, `permission 0` vs `permission 2` command separation, and both normal & Shift-use modes of `lab_badge` and `academician_medallion`.
- Full clean offline verification: `./gradlew clean runData` (`2,723` cache entries, `2,722` resource files, `0` stale) + `./gradlew test runGameTestServer build --offline` exited 0 (**198/198** JUnit, **152/152** GameTests in `33.93 s`).
- Release JAR inspection & isolated runtime verification: `build/libs/nucleolab-22.2.0.jar` (`5,009,867` bytes, `4,479` entries, `1,101` classes, `529` deterministic 16×16 PNGs, `5,075` matched `en_us`/`zh_cn` keys, `176` compat recipes [65 Create / 65 AE2 / 46 Tinkers'], `130` bilingual Quiz Qs, `META-INF/LICENSE`) passed all **152/152** required GameTests in `16.18 s` (exit 0, `FROM_JAR=844`, `FROM_BUILD_CLASSES=0`) as the sole mod under `jarcheck222/run/mods/`. Exported `build/nucleolab-22.2.0-source.zip` and verified offline clean rebuild (`4,356` JAR files byte-for-byte identical, `BYTE_DIFFS=0`, `198/198` JUnit).

### WP-173 · 22.2.1 · Classroom and construction repairs

- Protected the occupied floor and planned writes in 14 campus builders and the 42 large demos. All 23 campus commands and the heavy-water demo now have a shared regression with a filled chest at foot height.
- Moved exam state and feedback to persistent player data. Existing terminal inventories and unassigned legacy fields survive. New milestones count distinct correct questions and distinct complete designs inspected by that player. Prior awards are preserved. Full inventories reject handbook claims.
- Reused the rotated construction layouts in the scanner, including campus variants for the NTR stand, Super-K tank and gamma bunker. Corrected the heavy-water shell dimensions. A flat material pile or a missing structural roof no longer earns the full bonus.
- Tracked game-day dose separately from lifetime dose. Both the badge and periodic sample use the same armor model. Updated the bilingual interface, notebook navigation, quiz hints and mod metadata.
- Clean local verification ran 199 JUnit tests and 159 required server GameTests with zero failures. The 22 simulator benchmarks measure distinct workloads. Standalone recipe traversal checks 370 crafting routes given 22 world and machine sources. These checks do not measure whole-server TPS or constitute a complete survival playthrough.
- Release procedure after editing translations or generated assets — run `gradlew.bat --offline clean runData` first, then `gradlew.bat --offline test runGameTestServer build` in a second invocation. The data run itself consumes processed resources, so a single invocation can package translations from before generation.

### WP-174 · 22.2.2 · Survival, classrooms and compatibility

- Replayed 102 concrete screens in two languages and moved captions below the inventory on 60 layouts. The short-window fallback and long button labels have tooltips.
- Added directed inspection hints, protected buried containers, recovered machine contents on removal and isolated item capabilities from direct GUI writes. The rack remains bidirectional and the analyzer releases identified samples.
- Scoped drills and one-time rewards to students. Enforced material accounting on sample and fuel products. Added 25 teaching vial recipes, corrected the 52-entry achievement, and separated teaching results from the full tower target.
- Verified Create, AE2, a community Tinkers port and shaders together. Fixed 45 empty bronze ingredients and a separate quartz recipe collision. No integration is required.
- Local GameTests cover all 80 chart identifications on one survival profile using supplied ingredients. Cross-scenario replay, in-memory load tests and two loopback clients complement those tests. They do not measure a full resource-gathering playthrough or a remote classroom.

### WP-175 · 22.3.0 · Layer plans and compact controls

- Added localized short actions with tooltips, client configuration and an interactive catalog for 42 structures. Both languages traversed 347 layers. The metrology hall has several block entities, so the reference position is selected by controller type.
- Kept compact campuses and save identifiers unchanged. Server regression reconstructs the layer map and checks its controller and totals for each design.

## Open issues

Long remote sessions, third-party automation networks, other shader packs and a continuous unassisted survival run remain unverified.

## WP-176 · 23.0.0 · Instrument rooms

Eleven shared pixel-art models for 101 instruments and controllers, six 16-pixel finishes and faceted volume meshes in 23 renderers. Collision and selection envelopes stay the same. Partial housings allow adjacent faces to remain visible. Eight original effects, per-client level controls, transition-only manual and RPS alarms, particle emitters and nine curved chamber models. The renderer uses the scanner's actual matched anchor and rotation. Tabletop instruments retain compact displays. No new progression, items or save fields.

## WP-177 · 23.1.0 · Instruments and campuses

Added individual models for the remaining 33 full-scale structures, 33 pixel finishes and architecture for all 23 campus builders. The scanner distinguishes campus offsets and dimensions from standalone builds. The client aligns each mesh and existing effects with that match. New construction tests cover an occupied roof position, rotation, headroom and campus anchors. A sandstone sill contains the Oklo spring in both the demo and museum, with a delayed fluid check. Existing sites are left in place.

## WP-178 · 23.2.0 · Physical contact and picking

One set of parts drives the 103 chassis models and their shapes. Client rendering and server contact use the same static geometry for 42 large assemblies and three campus variants. A transient level attachment indexes active controllers. No new saved parts, entities or block states. Added regression coverage for directional controllers, openings, ray casts, swept collisions, control clearance, dismantling and reconstruction.

## WP-179 · 23.2.1 · Survival access

Added entry stairs, service bridges over both storage rings and stairs to the neutron calibration deck. Connected the Gen IV salt reactor landing. Moved fusion signs and lights away from the operating positions and routed three detector park buffers under their machines. Optional access blocks appear in the notebook. Existing saves retain their layouts. Added GameTests for walking, clear sight lines, power and occupied entrances.

## WP-180 · 23.3.0 · Instruments at player scale

Replaced the eleven shared instrument shapes with 101 individual designs. Retained the dedicated cloud chamber and spent fuel rack. Of the new designs, 82 expand on open floors, six have smaller envelopes and thirteen are embedded panels. Local model pieces define both selection and collision in each occupied block. Added placement, inventory, drop, menu, rotation and baked model tests. New PWR and BWR demos have distinct upper assemblies with obstruction checks.

## WP-181 · 23.3.0 · Reactor scale and turbine rotor visibility

Differentiate the remaining twelve reactor demos with upper shells, service bridges, caps and horizontal channel faces. Preserve the simulated volumes. Start panels with no shaft. Check saved dimensions on load, refresh idle assemblies and clear stale rotor geometry on disassembly. Test the bare panel, complete turbine and broken shell.

## WP-182 · 23.4.0 · Human-scale plots and campus extensions

Add separate physical plans for all 42 monuments and two experimental wings per campus. Retain existing classrooms, inventory setup, progress and compact recognition. Check the actual plot before building. Exercise the far end of a 21-block barrel, repair from its original console, and validate the subsystem coverage and footprint of every hall. See [the plot list and references](docs/RELEASE-23.4.0.md).

## WP-183 · 23.5.0 · 实物尺度与堆型展区

- 增加 14 个堆型参照展区，保留独立可操作的教学回路。修正新建熔盐堆展区在施工期间意外触发排空的问题。
- 逐项记录 42 个主展品的尺寸来源和取舍，23 个园区两翼采用对应图纸。干涉仪可在已加载区域逐段延伸至两臂各 4 km。
- 保留青色底座扫描与巡检修补路径。蓝色底座采用新版图纸。增加两种图纸的 GameTest 回归，离线运行 JUnit 与 GameTest。详见 [23.5.0](docs/RELEASE-23.5.0.md)。

## WP-184 · 23.6.0 · 比例堆运行与存档升级

- 14 种实物参照主体接入原有控制器、结构识别、实际管网和教学模拟。13 个发电机组与 1 个散热演示机组。新增旧展品原地升级命令，原右侧机器与旧命令保留。
- 缺件停机、故障位置、手动修复重启与区块暂停。修正连续按键重复结算游戏能量、直连石墨水冷机组无电量和串联换热件识别问题。
- 新增 2 项 GameTest，覆盖 14 套图纸、机组故障与储能结算。离线 JUnit 203 项和 GameTest 188 项通过。详见[版本说明](docs/RELEASE-23.6.0.md)。

## WP-185 · 23.7.0 · 十套装置与十一台控制器

- 扩展十套比例场地的结构细节。两种旧底座保留原图纸，旧建筑无需重铺。单独的教学桌沿用旧玩法。
- 启动前检查、每 5 游戏刻复查、缺件与未加载区分、维修页、独立复位、比较器输出。新建研究加速器增加终止屏蔽，旧版可在第二槽补入。
- 两项新增 GameTest 覆盖十种紧凑演示、十一台面板、无人值守故障、底座转向与状态重载。JUnit 203 项、GameTest 190 项、发行包隔离 GameTest 190 项通过。操作与范围见[版本说明](docs/RELEASE-23.7.0.md)。

## WP-186 · 23.8.0 · 其余 32 套装置的现场联动

- 总计 42 套、43 台控制器接入结构复查和维修流程。新增 32 套配套与现场灯。旧青色、蓝色底座沿用旧图纸。参见[装置说明](docs/RELEASE-23.8.0.md)。
- 三版旧场地各 32 套实测。补件后要求复位，再重新执行。修正急停演示仍可输出、拆除控制台后已加载的现场灯继续亮的问题。
- 紧凑图纸回归扩至全部 42 套，新增芝加哥一号堆的急停、替换保护、重启与拆台测试。203 项 JUnit、191 项 GameTest、191 项独立成品 JAR GameTest、22 项并发性能测试通过。新场地四向拆件、复位、重启、拆台共 128 组通过。

## WP-187 · 23.8.1 · 多人操作与跨区块停机

- 修复尚未取走的燃料批次被第二次请求改判为失败的问题。结构检查优先，缺件照常停机。
- 修复运行灯贴近区块边缘时，熄灯的方块通知会重新加载邻区的问题。未增加存档字段、网络包或必装依赖。
- 42 座独立装置和 23 个比例园区共 91 个控制入口。同刻双人操作、卸载与恢复、23.4 / 23.5 / 23.8 存档副本均逐入口复验。204 项 JUnit、192 项 GameTest、192 项独立 JAR GameTest 和 22 项并发性能用例通过。详见[说明](docs/RELEASE-23.8.1.md)。

## WP-188 · 23.8.2 · 远景与关服

- 在同机位复现可见地面缺块。客户端合并区块到达事件，延后刷新可见范围，持续加载时限制等待时间。新增两项 JUnit 调度测试。
- 重现快速反复强制加载后停服卡在区块卸载队列的问题。只取消已被重新使用或替换的区块对象的过期卸载重试。23 园区循环压测后重开存档，核对保留的强制加载标记、箱内物品与设备结构。
- 23.4.0、23.5.0、23.8.0、23.8.1 测试存档副本共 364 个入口检查通过。光影与双人延迟复验配置见[版本说明](docs/RELEASE-23.8.2.md)。未修改存档格式、注册名、配方、成就、网络协议或物理模型。

## WP-189 · 23.9.0 · 计量院

- 新建比例园区增加 X、γ 独立控制间、设备与备品间及八个专用计量室。低散射厅与 SANS 束线沿用原装置。旧园区与紧凑指令保持不变。
- 服务端记录滑台实位、目标和管位。缺件反馈、占位暂停、装卸体模与仪表、证书输出互斥和重装控制台接入共用同一房间几何。修正井型台误认未知样品及远端读数饱和。
- 新增长轨读数、移动存取、故障恢复、双人发证、设备重装和样品匹配回归测试。见[来源和使用说明](docs/RELEASE-23.9.0.md)。

## WP-190 · 23.10.0 · 八间专用计量室

- 比例计量院的 03 至 10 室采用单独的机头、支架、工作台和服务区。增加八种可合成、拆换的仪器组件，沿用已有材质与纯 Java 物理内核。
- 在机头就位、装样，在控制台采集。换样、缺件、错误朝向、玩家离开和并发启动均由服务器处理。保留 23.9.0 与更早的旧布局及物品栏。
- 新增三项 GameTest，覆盖测头位置存取、流路与半径、拆装中断和多人重复签发。见[说明与资料](docs/RELEASE-23.10.0.md)。

## WP-191 · 23.11.0 · 聚变科学园

- 11 种装置分别绘制，园区六站复用对应的单台图纸。主控读取 15 种立体辅机的安装方向、开关和供电状态，显示故障坐标。旧版自由建造逻辑保留。
- 实测 ITER 与 EAST 地上分别占 992 和 512 格，交集 165 格，同位置同类型 22 格。两翼区分现场结构、样品槽与演示读数。操作与原型资料见[版本说明](docs/RELEASE-23.11.0.md)。
- JUnit 对照图纸与关键部件。四向 GameTest 实测生成、双面牌、地上及地下箱子、拆装、断电、联锁与恢复。用 23.10.0 测试世界副本复查原有 11 座聚变演示装置。

## WP-192 · 23.12.0 · 核电与仪控

- 14 套大型堆体各有剖面和配套设备。新建 MSRE 与历史生产堆只排热，12 套动力机组中气冷快堆走间接气体透平路线。旧机组沿用旧图纸和功率模型。
- GIF 园区六台值班面板读写实际机组。仪控园区的保护柜、自动棒控与主控大屏接入同一座大型压水堆。两台中子检测台共用大厅标定结果，机头拆除后停止记录。
- 实测四个水平朝向、六席逐台启停、投票停堆、调棒、机头拆修与旧版世界重载。详见[操作与依据](docs/RELEASE-23.12.0.md)。

## WP-193 · 23.13.0 · 临床与科研园区

四个园区新增 `full`，保留原教学入口。中庭面板访问机房实体的同一份库存。独立 SPECT 机架、PET/CT 扫描床、MRI 屏蔽门、治疗计划、气动传输和井型活度计参加服务端联锁。散裂束线读取实建长度，上海光源区分 XAS 与 XRD。安全壳支持机组信号，峡谷吊运与四类检测工位有独立输入和报告。详见[操作与依据](docs/RELEASE-23.13.0.md)。

## WP-194 · 23.14.0 · 精密实验室与探测器分馆

原园区指令继续可用。实建版增加六间独立实验室、样品记录、可动滑座和三条探测器测量路线。临床与科研园区恢复弧形机架和围廊。新成就和战役章节未在本版引入。见[操作与参考](docs/RELEASE-23.14.0.md)。

## WP-195 · 23.15.0 · 园区圆厅、弧廊与设备外壳

23 个实建园区按学科重绘地台、围护和穹顶。11 套聚变装置、14 台机组和 12 座重点装置增加弧形外壳与展厅。弧段复用截面、选取和碰撞，厂房施工图与设备检修图分离。原命令与旧档保留，新增七站教学园区和计量院的 `full` 入口。[园区导览](docs/RELEASE-23.15.0.md)

## WP-196 · 24.0.0 · 村庄蓝天课堂

五类村庄的房屋池可抽取两种圆顶学校。学分以玩家为单位，基础工具和设备也能直接合成。接通汽轮机后可改造锅炉、熔矿、制取石墨、捕集并封存碳。世界保存教学大气、区块空气指标与学分。旧村庄不会回填。增加六项进度、手札章节、双语监测屏和四阶气候管理指令。

补充气候内核单元测试与六项 GameTest，覆盖施工避障、导师与寻矿、燃料扣除、温室保护、汽轮机分配与清洁供能恢复。见[操作与配置](docs/RELEASE-24.0.0.md)。

## WP-197 · 24.1.0 · On the service deck / 走上检修层

- Converted all 58 priority fittings plus the divertor and blanket to shared, textured shape drawings. Retained machine inventories, identifiers and the compact teaching installations.
- Added 11 fusion drawings under `scale`, the extended fusion park, maintenance stairs and viewing bays for the 14 stations and nine halls, including a quarter-block pressure canopy. See [dimensions and operating notes](docs/RELEASE-24.1.0.md).
- Added in-world checks for collision, selection, stair clearance and landing widths. Moved the tall station exercise into a taller test volume. The original tests for operation, obstructions and recovery remain in place.
- Offline runData, test, runGameTestServer and build passed with 221 JUnit cases and 231 required GameTests. The release bundle carries the direction, migration, two-player camera, performance, isolated-JAR and independent rebuild records.

## WP-198 · 24.2.0 · 从矿井到随访 / From the mine to follow-up

- 新增可通风的氡室、个人监测仪、校医与会诊委托。风险分接入当地燃煤指数和辐射场。病程与自然事件可单独调整，旧世界按需建立健康档案。
- 打通核药生产、井型核验、GMP 标记、三种实机影像、七条干预路径与康复回报。新增十项双语成就、手札及教学命令。见[操作说明](docs/RELEASE-24.2.0.md)和[物理边界](docs/PHYSICS.md#clinical-242)。
- Five new JUnit cases and six in-world tests cover ventilation, prevention, legacy climate data, school rounds, production, patient-specific imaging, treatment and follow-up. The release report records the four offline Gradle tasks, independent JAR run, old-world reload, two-client photography and source archive rebuild.

## WP-199 · 24.3.0 · 从矿脉到电网 / From ore to grid

- 新增怀柔 HEPS 主环、增强器、两条硬 X 射线站及园区入口。双通道寻矿、井下剖面和四种矿床向分离塔、同位素靶站、燃料、核光钟和聚变电网供料。保留既有矿物和离心机入口。
- 增加高产作物、保鲜口粮、古匣与探伤、氦冷堆液氢、深地多重屏障、微核电池与三类野外奇遇。旧档沿用原有方块、配方、临床记录和进度，新矿床只在新生成区块出现。
- Seven new physics tests and nine GameTests exercise survey signals, materials, imaging, crops, power, barriers, upgrades and rotated plans. See [field guide](docs/RELEASE-24.3.0.md) and [model notes](docs/PHYSICS.md#field-243). Offline task logs, the server migration ledger, isolated JAR run, camera records and independent rebuild belong to the release bundle.

<a id="wp-200"></a>
## WP-200 · 24.4.0 · 从村庄课堂到深地处置 / From school to repository

- 生存图把可选配方与独立路线分开，从主世界物资、矿脉与奇遇库存开始迭代。补入 21 条替代配方。验证七种矿脉的精准采集、时运与重放行为，并核对全部方块掉落表。
- 物理审计覆盖 32 个包的模型索引，扩展 72 个模拟器的输入扫描，修正空样品误放行、非法数值、药瓶半衰期对齐、短时换气及远距离谱窗计算。见[公式、单位与教学参数](docs/PHYSICS.md#audit-244)。
- 设备模型与碰撞沿用同一组几何数据。去除重复面相同的盒体，验证 30 种设备四向交互和回收。长链测试在生存玩家下贯通学分、供电、诊疗、材料、育种、探伤、发电和处置，不调用管理员命令。设备、矿层、初始物料和加速时钟由测试提供。
- Offline clean data generation, 241 JUnit tests, 249 required GameTests and the Gradle build passed. The release bundle records isolated loading, a source rebuild, server migration, multiplayer observations and the simulation benchmark. See [survival routes](docs/RELEASE-24.4.0.md).

<a id="wp-201"></a>
## WP-201 · 24.4.1 · 高设备交互 / Tall equipment

- [13 台设备](docs/RELEASE-24.4.1.md)的上部按原始模型占位并将操作转交主机。辅助方块无独立物品和掉落。旧档只补空格，保留已有建筑与容器。预建园区及野外设施的布置计划同步包含上格。
- [四向回归测试](src/main/java/com/nucleolab/gametest/StationTopGameTests.java)覆盖两种放置顺序、带后墙与空背景的视线、上下两端操作和拆除、已装电池回收、旧箱保留与创意拆除。原设备测试仍检查底座上的实际点击及掉落。
- A single host owns the inventory and processing. The upper cell shares its geometry and delegates interaction. No physics kernel, existing registry ID, advancement or recipe changed.
