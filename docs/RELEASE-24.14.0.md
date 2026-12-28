# 24.14.0 · 从塔底到试验台 / From the pump floor to the test stand

每格按 1 m 估算，普通站立玩家高 1.8 m。尺寸指表中列明的对象，栏杆、走道、剖切角度与展架按通行和像素可读性设计。命令前加 `/nucleolab`，在空地新建。

| 独立展厅 | 原型与尺寸依据 | 游戏内看点与取舍 |
|---|---|---|
| `scale fuel_canyon` | [Hanford PUREX 主楼及峡谷](https://www.hanford.gov/page.cfm/purex)约 1,000 × 104 × 62 ft，折合约 305 m 长、32 m 高、19 m 宽，含地下部分。峡谷约 860 ft，分为 11 个单元。[吊车资料](https://pdw.hanford.gov/download/53a50e2e-4443-4a9e-a3bf-08bf7782bf23#page=66) | 保留 305 格主楼，把约 262 m 段表现成 11 个 24 格跨距，分设吊罐、观察窗和换热器展位。前部吊车继续对中和搬运，顶部三组吊车为静态展示。地下部分移到地上，展位内容与编号灯为创作。 |
| `scale heavy_water_tower` | [SRS 历史资料，第 12 章 Dana 厂](https://www.srs.gov/general/about/50anniv/Chapter%2012.pdf#page=8)记载前段成对塔体高 120 ft，直径 11 和 12 ft，约 36.58 × 3.35 / 3.66 m。 | 选一对塔，约 36.5 格高，青色与铜色检修环错层布置。沿前梯登上连桥，透过侧开口看内壁。内部色带只表示层次，未逐层建造塔板或整厂。 |
| `scale nuclear_desalination` | [IAEA-TECDOC-1444，第 74 页起](https://www-pub.iaea.org/MTCD/Publications/PDF/te_1444_web.pdf#page=74)描述的海淡设计采用四塔一组，直径 9 / 11 m，塔高 39 m，平台高 5 m，每塔七效。 | 展示一组四塔，保留平台下的泵层，沿前梯上平台可见七层剖面、管束与两类封头。塔位按参观动线排列，管束放大，未铺开全部四组。 |
| `scale tritium_plant` | [UKAEA 综述，表 8](https://scientific-publications.ukaea.uk/wp-content/uploads/1-S2-0-S0360319923054897-MAIN.PDF#page=14)列出 ICIT 低温试验设施的 7 m 高柱。 | 只取柱高。前部展示夹套、内筒和支撑层，侧边有取样展示台和检修梯。外套宽度、内部配色与走台为示意，未按整栋厂房缩放。 |
| `scale ntr_rocket` | [NASA NERVA 试验发动机](https://ntrs.nasa.gov/api/citations/19920001919/downloads/19920001919.pdf#page=8)的外廓约 272 × 102 in，合 6.91 × 2.59 m。 | 按发动机外廓做竖向悬挂、承力架、收扩喷管与弧形导流槽。两侧梯道通向观察平台。试车架与上部接头的局部尺寸为估计。 |
| `scale nep_thruster_bay` | [NASA Glenn VF-5](https://www.nasa.gov/glenn/glenn-expertise-labs-and-test-facilities/electric-propulsion-and-power-laboratory/)真空舱直径约 4.6 m、长 18.3 m。[NASA X3 试验文献](https://ntrs.nasa.gov/api/citations/20190004993/downloads/20190004993.pdf#page=4)给出约 80 cm 直径和三条同心通道。 | 沿用约 18 格的开剖舱体，新增直径约 13/16 格的三环端面、下方支承与舱外检查架。分别参照舱体与推力器，未断言这两件设备曾在此组合试验。 |

## 园区与存档

- `nuclear_city full` 在峡谷前庭布置试片机械手、转盘谱仪、岩芯与放大镜、C 形检测架。四台操作台及原有样品保持原位。附属展具按手边尺度创作，没有可对应的唯一仪器型号。
- `civilization_pavilion full` 可在双塔和海淡塔之间比较两种塔径。`centennial_pavilion full` 右侧是低温柱。`frontier_spaceport full` 左侧看试车架，右侧看真空舱。
- 旧设施按原基座选择原图纸和维修点，不会自动重建。新厅使用白釉基座。剖面连接原有完整性与停机检查，图形、碰撞和选取来自同一组像素几何。没有改动物理算法和物品配方。
- Existing worlds keep their original layouts and inventories. Build on clear ground to visit the new exhibits. Dimensions refer to the cited component or building. Cutaways, railings, sample displays and access routes are illustrative.
