# 核理视界 24.29.0 · 刻度、剖面与厂房

## 两个人做一次测量

建造 `/nucleolab metrology_institute full`，前排是 X、γ 两间校准室。沿两条导轨看过去，刻度立在移动台扫掠范围之外。X 厅有四个源端位置，γ 厅沿一条轴线布置。站在导轨上会阻止移动。第二排和第三排共八间，主机旁的剖面用于放大观察。请在控制台上启动测量，右键仪器头操作样品或测量机构。

东侧翼的中子厅也可单独用 `/nucleolab scale metrology_hall` 建造。走到高台上的控制台，选择影锥模式。点击距离键，探头沿玻璃罩内的标尺每次前移 25 cm，从 300 cm 返回 75 cm。两人可以同时开着面板，甲把 150 cm 改到 175 cm，乙再推进至 200 cm。位置、读数和散射扣除状态由服务端维护。切换距离、换探头或取下影锥会清除上次的相减结果。在执行相减之前，右栏只列出模型给出的无遮蔽和散射计数率。净直射计数率与剂量当量率在计算后才显示。切换到热中子比对会收起距离键，镉罩和热柱两行只显示状态。装入金箔与镉罩，点击比对才会给出镉比和热中子注量率。切回影锥模式时保留原轨位。缺少轨道罩时，用巡检仪查坐标，补件并复位，再重新开始。两侧独立的锰浴和剂量轨道各自保留样品与操作。

**Shared neutron range** — Open the central console in `/nucleolab scale metrology_hall`. In shadow-cone mode, advance the detector in 25 cm steps. Both players see the same slide. Repeat the comparison after a move. The net count appears only after subtraction. In thermal mode, insert a gold foil and a cadmium cover, then run the comparison. Changing either input clears the result. Thermal mode has no travel control. Repair the indicated part before resetting a stopped instrument. For X, γ and the eight reference benches, visit `/nucleolab metrology_institute full`. Cutaways beside the benches are visual aids.

## 十间计量室

一格按 1 m，站立玩家约 1.8 m。下表尺寸有明确的对象，可能是极距、机壳或井内空间。摆放间距、支架、灯具、楼面和走道按游戏通行设计。桌面剖件没有独立库存。操作机构的碰撞与选取随位置变化，透明防护罩仍有实体接触面。

| 实验室 | 尺寸依据 | 在场景里看什么 |
|---|---|---|
| 01 X 射线 | [NIST 空气比释动能校准设施](https://www.nist.gov/programs-projects/calibration-services-new-calibration-facility-x-ray-air-kerma)，参考实验室 11 × 7 m | 量程从源端起算，0.60–4.00 m，4.60 m 为停放位。四个源口、横移和纵移各有参照。保留原有游戏房间与轨道空间。 |
| 02 γ 射线 | [UPC / INTE 的 LCD 实验室研究，第 25 至 28 页，表 13](https://upcommons.upc.edu/bitstreams/30bbecdf-e683-4ce5-8f73-672446ccba57/download#page=25)，轨长 8.40 m | 单源端、格栅和 1–7 m 测量位。轨道全长与测量距离分开。对照[ISO 水板体模外形](https://upcommons.upc.edu/bitstreams/30bbecdf-e683-4ce5-8f73-672446ccba57/download#page=20)约 30 × 30 × 15 cm。 |
| 03 自由空气电离室 | [NIST SP 250-58 表 6-2](https://nvlpubs.nist.gov/nistpubs/Legacy/SP/nistspecialpublication250-58.pdf#page=26)，极距 200 mm | 前后端板、护条与测量区分层，端口对着束轴。200 mm 指板间距。 |
| 04 石墨空腔 | [NBS SP 250-16 表 3-15](https://nvlpubs.nist.gov/nistpubs/Legacy/SP/nbsspecialpublication250-16.pdf#page=53)，球形室外径 53.4 mm | 细杆和对中环内是小球，旁边的剖面约放大十倍。小球撤回后原位置可点穿。 |
| 05 水量热计 | [NIST SP 250-74 图 4](https://nvlpubs.nist.gov/nistpubs/Legacy/SP/nistspecialpublication250-74.pdf#page=19)及[密封水量热计原文](https://nvlpubs.nist.gov/nistpubs/jres/099/jresv99n2p121_A1b.pdf#page=2)，300 mm 水箱，内部圆柱约 110 × 33 mm | 保温外套、恒温箱、密封管与传感器。外层支承空间按桌面安排。 |
| 06 硫酸锰浴 | [英国 NPL 的球形浴槽](https://eprintspublications.npl.co.uk/3330/1/DQL_RN13.pdf#page=7)直径 98 cm | 看切开的球面与中心管。回流端和外置泵位于侧后方，保留样品及溶液检测。 |
| 07 符合计数 | [EML 4πβ–4πγ 装置](https://www.wipp.energy.gov/namp/emllegacy/procman/Sect4/4_5-2.pdf#page=12)的两个 NaI(Tl) 晶体约 7.6 × 12.7 cm | 上、下探头夹住样品平面，上探头带导柱，开口朝向操作者。 |
| 08 三路液闪 | [LNHB 的三路光室](https://www.lnhb.fr/home/conferences-publications/icrm_lsc_wg/icrm_lsc_tdcr_method/)、[NIST 系统](https://www.nist.gov/programs-projects/basic-metrology-advancing-triple-double-coincidence-ratio-liquid-scintillation)和[Wheaton 20 mL 瓶规格](https://www.fishersci.com/shop/products/liquid-scintillation-vials-glass-20ml-2/p-7111670)。20 mL 瓶约 Ø28 × 61 mm | 三路光电倍增管绕中心相隔 120°，另设放大观察件。瓶子尺寸不代表探头直径。 |
| 09 参考井 | [CRC-712MX 手册，第 14 页](https://assets-mirion.mirion.com/prod-20220822/cms4_mirion/files/capintec/PDF/manuals/crc-712mx-dose-calibrator-manual-revision-c.pdf#page=14)，外体 Ø172 × 419 mm，井口 Ø61 mm，深 254 mm | 机身前剖，支承、井口、样品架和侧面读出箱分开。与临床台有不同的工作空间。 |
| 10 锗谱仪 | [Mirion 747 规格图](https://assets-mirion.mirion.com/prod-20220822/cms4_mirion/files/pdf/spec-sheets/86979277_spc-292_model_747_super_spec_sheet.pdf#page=1)，屏蔽体 Ø508 × 635 mm，内腔约 Ø279 × 406 mm | 切开的屏蔽体、活动样品架、低温容器。这个直径对应铅室，晶体与制冷管是示意。 |

## 大装置与课堂版

前十项可分别用 `/nucleolab scale 名称` 和 `/nucleolab demo 名称` 对照。课堂版保留早期控制和实验进度。`scale` 表示大场景入口，只有下表指明的尺寸作了定标。

| 名称 | 资料与模型关系 | 观察位置 |
|---|---|---|
| `cp1_pile` | [芝加哥大学馆藏](https://www.lib.uchicago.edu/collex/exhibits/scrcscienceandconscience/constructing-cp-1/)与[历史地理研究](https://www.tandfonline.com/doi/full/10.1080/00167428.2026.2669533)支持削顶的扁球外观。按宽 25 ft、高 20 ft 估算为 7.62 × 6.10 m。[Argonne 历史介绍](https://www.anl.gov/article/chicago-pile-1-a-bold-nuclear-physics-experiment-with-enduring-impact)的两数次序有出入，故标近似。 | 木梁下最宽处约八格、堆身六格，扶架、表盘和看台按参观动线安排。课堂版面向前窗开剖。 |
| `fuel_canyon` | [Hanford PUREX 主楼及峡谷](https://www.hanford.gov/page.cfm/purex)约 305 × 19 m，总高约 32 m，其中地下约 12 m。参考[吊车资料](https://pdw.hanford.gov/download/53a50e2e-4443-4a9e-a3bf-08bf7782bf23#page=66)。 | 为保护原地形，把地下段抬到地上，用 3、6、9、12 m 刻度标原地面。顶上三架为展件，前端吊运仍由控制台操作。课堂版保留原转子故障点，增设夹层与吊篮。 |
| `gamma_bunker` | [IAEA 文献所述的日本高崎辐照室](https://www-pub.iaea.org/mtcd/publications/pdf/te-cd-1726/pdf/iaea-tecdoc-cd-1726.pdf#page=40)面积约 25 m²、高 4.3 m。这组数只适用于文中的辐照室。 | 参照分室和隔墙，保留游戏内加宽的折返路线。入口收发台、样篮、观察窗与顶部指示灯对应。墙厚和灯位是教学设计。 |
| `heavy_water_tower` | [SRS 史料中 Dana 工厂一节](https://sti.srs.gov/fulltext/WSRC-MS-2000-00061.pdf#page=24)记载前段热、冷塔约高 120 ft，直径 12、11 ft，每塔 70 层塔板。 | 保留约 36.5 格高的一对塔，加观察窗与几层放大的交错塔盘。课堂版已有两种塔身，本次补连桥照明、侧柱和地面走线。 |
| `metrology_hall` | [NPL 低散射厅](https://eprintspublications.npl.co.uk/417/1/cira4.pdf#page=5)约 17 × 23 × 18 m。 | 外侧立柱之间按这个量级布置。玻璃探测轨的 0.75–3 m 行程是游戏量程，课堂版保留实长短轨。 |
| `msr_chemistry_loop` | [ORNL 实验回路图](https://moltensalt.org/references/static/downloads/pdf/ORNL-TM-0728.pdf#page=41)用于区分容器和换热部分。没有找到一套与游戏双工位相同的成套尺寸图。 | 采样罐、立柱、读数台分列，保留两侧操作位和指示灯。横向间距按通行调整，整台标为示意。 |
| `neutron_sans` | [NIST 30 m SANS](https://www.nist.gov/ncnr/ngb-30m-sans-small-angle-neutron-scattering)的样品至探测器距离可调，约 1.3–13.1 m。 | 大厅标出三档游戏距离 4、8、12 m，刻度在活动探测器外侧。课堂版用压缩标尺、样品窗和端盘讲解。 |
| `nuclear_desalination` | [IAEA-TECDOC-1444，第 74 页起](https://www-pub.iaea.org/MTCD/Publications/PDF/te_1444_web.pdf#page=74)描述四塔一组，直径 9、11 m，塔高 39 m，每塔七效。 | 把 5 格平台和泵层与塔身分开，在开放面布置效序标号、管束、四台泵与总图。课堂版为四座缩塔和七段灯标。 |
| `pound_rebka_tower` | [MIT 引力红移讲义](https://ocw.mit.edu/courses/8-033-relativity-fall-2006/522e86fce158934916d8574b2b17777c_lecture14_em1.pdf#page=3)给出约 22.6 m 的测点间距。 | 大塔架 25 格。两枚金色标记的中心高差 22.625 格，误差约 2.5 cm。保留课堂版 19 格塔架，重做激励头、接收端及支承。 |
| `tritium_plant` | [UKAEA 综述，表 8](https://scientific-publications.ukaea.uk/wp-content/uploads/1-S2-0-S0360319923054897-MAIN.PDF#page=14)中 ICIT 试验装置最高柱 7 m。 | 只采用柱高。侧窗、跨梁、检修梯、取样展台和夹套为剖面。课堂版压缩厂房、突出内外筒。 |
| `scale msr_plant` | [MSRE 历史报告](https://moltensalt.org/references/static/downloads/pdf/ORNL-TM-0728.pdf#page=41)给出的容器约 Ø1.52 × 2.44 m。[ORNL 的回路说明](https://info.ornl.gov/sites/publications/Files/Pub133245.pdf#page=9)记载两台鼓风机。 | 沿高台看散热排、两个风轮、风道与支座。保留 2 × 3 格游戏容器包络。风轮为静态剖件，大型实验堆只散热。 |
| `scale production_reactor` | [NPS 的 105-B 馆藏记录](https://npgallery.nps.gov/GetAsset/d371136f-3081-4471-84a1-1f813c72a019#page=2)区分主堆外廓约 11.3 × 14.0 × 12.5 m 和石墨体约 11 × 11 × 8.5 m。[NPS 历史资料](https://www.nps.gov/articles/000/manhattan-project-science-at-hanford.htm)说明河水冷却。 | 砖墙、分段天窗、端部检修面与河水端。11 格宽的模型保留原接口，未按主堆每条边重放。面板明确为直流水冷，无汽轮机发电。 |

## 园区和野外展点

- `metrology_institute` 的桌边摆放短标尺和水板体模。`metrology_institute full` 包含上述十间实验室、侧翼中子厅与散射端。
- `nuclear_city` 和 `nuclear_city full` 给转运、样品、岩性和检测工位分别配吊臂、样品托架、岩芯柜与线缆位。展具不转移背包中的物品。
- `centennial_pavilion full` 的缪子望远镜增设外脚和风向杆。低温塔增加检修附件。`civilization_pavilion full` 可对照重水双塔与四塔海淡。`engineering_frontier_hall full` 为熔盐试验台加单独的观察工位。
- `nuclear_history_museum full` 的奥克洛露头参考[IAEA 的天然反应堆介绍](https://www.iaea.org/sites/default/files/publications/magazines/bulletin/bull59-2/5922627.pdf#page=1)，约 20 亿年前。与加速器质谱样品和木架堆展位分区。样品架为创作。
- `precision_frontier_wing full` 用[UCNτ 资料](https://ultracold.web.illinois.edu/sites/default/files/2021-12/dissertation_Adamek.pdf#page=29)约半米深度作高度对照，另一端展示[费米实验室 50 英尺储存环](https://muon-g-2.fnal.gov/key-contribution-from-brookhaven.html)与轨道尺度的区别。`quantum_bio_wing full` 分别加成像端附件、微束样品罩和核钟遮光架。
- `demo mine_lab` 的岩芯架与线缆参考[USGS 的测井示意](https://pubs.usgs.gov/fs/1995/0218/fs19950218.pdf#page=1)。`demo repository` 对照[美国能源部 WIPP 介绍](https://www.energy.gov/em/waste-isolation-pilot-plant-wipp)的 2,150 ft，约 655 m。游戏采用浅层展示剖面，纵深压缩，牌上的数值仅属于这个实例。

## 兼容范围

老建筑按原底座和登记状态继续校验。新增装饰只随新建场地出现，不会在进旧世界时给原有建筑补墙、搬机器或替换玩家物品。原有仪器头沿用注册名，可直接看到新的外形和接触范围。旧存档原有的冷却类型编码、量程、检测物品、证书和成就均保留。新测距操作复用原来的距离字段。两侧仪器不再被当成中子主控初始化。计量立架和氙离子试验舱的进舱口分别命名，旧舱口保持三格高的通孔轮廓。

**Scale and saves** — One block represents roughly one metre. The tables identify the measured quantity for each model. A cutaway can exaggerate internal parts, and a classroom model can compress distance. Existing rooms keep their original assembly checks. Reused instrument blocks gain the revised meshes. New buildings and side exhibits appear when a new layout is placed. The educational measurements have no certification or operational use outside the game.
