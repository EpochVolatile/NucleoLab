# 23.10.0 · 计量院八间实验室

## 怎么做一次测量

在空地上使用 `/nucleolab scale metrology_institute` 建造新院区，穿过 X 与 γ 两厅之间的连廊。面向院内，第一排从左到右为 03 至 06，第二排为 07 至 10。控制台在入口，机头在室内独立工作台上。

- 03 至 05 用空手右击机头，让电极组、球形电离室或测温组件退出或回到测量位。请看机头的实际位置。纸张只用于记录结果。
- 06 至 10 空手右击取回样品，主手持合适的样品右击装回。直接使用控制台样品槽也可以。机头与控制台只有一份库存。06 还需要锰浴溶液和循环泵。
- 选择适用的修正项，放入空白证书并保持输出槽为空。启动后保持在控制台附近。进度条与机柜指示灯标记 32 个游戏刻的采集过程。换样、移动测头、拆机头或离开操作范围会中止采集。修复后重新启动。中途退出世界后也要重新测量。
- 10 的预建台已建立效率曲线。重新装台后先用 Eu-152 建立曲线，再换 Co-60 测量。点击样品架档位，可对照近架与 15 cm 位置。建立曲线本身不发证。
- 机头可以单独拆换。维修要用同类机头放回原位，保留工作台与配套部件。需要更换控制台时，先把机头按原方向放回，面向室内潜行放置紧凑台。缺件时界面显示方块名称及世界坐标。

## 尺寸和出处

以一格代表一米，测量组件用毫米建模。表中长度对应模型几何，像素显示精度取决于观察距离。参考来源来自不同实验室和厂商。房间净开间按园区通道、设备检修和玩家操作需求设计，未获得同一座国家计量院的八间建筑竣工图。内饰、支架、线缆、透明剖面和运动速度均作游戏化处理。

| 房间与净开间 | 查证的仪器和内部布置 | 游戏中的对应关系 |
|---|---|---|
| 03 自由空气电离室 · 7 × 9 m | [NIST SP 250-58 表 6-2](https://nvlpubs.nist.gov/nistpubs/Legacy/SP/nistspecialpublication250-58.pdf#page=26)的 Wyckoff–Attix 型极板间距 200 mm、高 268 mm，收集极长度 100.80 mm | 横向测量台、极板框和端部光阑分开。按表值设置内表面间距、板高及收集段。移出时电极组向前退出，面板锁定测量 |
| 04 石墨空腔室 · 6 × 8 m | [NBS SP 250-16 表 3-15](https://nvlpubs.nist.gov/nistpubs/Legacy/SP/nbsspecialpublication250-16.pdf#page=53)的 50-1 号球室外径 5.34 cm，净体积 51.634 cm³ | 53.4 mm 球头置于细杆和双轨滑座前端。球壳用低面数近似，未模拟腔体内部全部细节。支架和后方对准台独立布置 |
| 05 水量热计 · 6 × 8 m | [NIST SP 250-74 图 4](https://nvlpubs.nist.gov/nistpubs/Legacy/SP/nistspecialpublication250-74.pdf#page=19)及[密封水量热计原文](https://nvlpubs.nist.gov/nistpubs/jres/099/jresv99n2p121_A1b.pdf#page=2)记录了边长 300 mm 的水箱与长 110 mm、直径 33 mm 的密封容器 | 透明水箱内横置小筒，双测温引线通向上盖。后方设循环配套，左侧留独立读出柜。升降行程为教学演示 |
| 06 锰浴 · 8 × 9 m | [NPL DQL RN 013 第 7 页](https://eprintspublications.npl.co.uk/3330/1/DQL_RN13.pdf#page=7)描述直径 98 cm 的球形浴槽和相邻房间内的两个储液器 | 按 980 mm 球面分层近似，计算使用 49 cm 半径，后侧隔出储液区。泵与溶液同时有效时管路显示流动。Cf-252 或 Am-Be 源装入后，前面板显示中心位置 |
| 07 4π β–γ 符合 · 6 × 8 m | [EML 计数系统说明](https://www.wipp.energy.gov/namp/emllegacy/procman/Sect4/4_5-2.pdf#page=12)列出 7.6 × 12.7 cm 的上下 NaI(Tl) 晶体、直径 3.8 cm 的样品载片和升降机构 | 双柱支架承托两只晶体，按直径 76 mm、长 127 mm 表示。取出 Co-60 时上探头抬起，装片后待机，采集时合拢 |
| 08 TDCR 三管液闪 · 6 × 7 m | [LNHB 的三路光室](https://www.lnhb.fr/home/conferences-publications/icrm_lsc_wg/icrm_lsc_tdcr_method/)以 120° 排列，[NIST 系统](https://www.nist.gov/programs-projects/basic-metrology-advancing-triple-double-coincidence-ratio-liquid-scintillation)使用 20 mL 样品瓶。[Wheaton 20 mL 瓶规格](https://www.fishersci.com/shop/products/liquid-scintillation-vials-glass-20ml-2/p-7111670)含盖外径 28 mm、高 61 mm | 三管沿圆周指向同一个瓶位，采用上述瓶型尺寸。光室开盖展示，管体和外壳尺寸示意。支持 H-3、C-14 和 Fe-55 |
| 09 井型活度计 · 5 × 7 m | [CRC-712MX 手册，第 14 页](https://assets-mirion.mirion.com/prod-20220822/cms4_mirion/files/capintec/PDF/manuals/crc-712mx-dose-calibrator-manual-revision-c.pdf#page=14)给出探头外径 172 mm、高 419 mm，井径 61 mm、深 254 mm，读数器宽 320 mm、高 150 mm、深 460 mm | U 形工作区，分体探头和读数器按标称尺寸绘制。前方剖开展示样品插入位置。支持 Tc-99m、F-18、I-131、Mo-99 和 Co-60，测量时需匹配核素档 |
| 10 HPGe 谱仪 · 8 × 10 m | [Mirion 747 规格图](https://assets-mirion.mirion.com/prod-20220822/cms4_mirion/files/pdf/spec-sheets/86979277_spc-292_model_747_super_spec_sheet.pdf#page=1)给出主体 508 × 635 mm、内腔 279 × 406 mm、底孔直径 121 mm | 主体及内腔按 747 型剖面取值，分立支架和机柜采用园区尺度。开口可见冷指与探头，样品架实际移动 150 mm。效率和符合修正使用原有教学模型 |

## 存档与测量边界

23.9.0 的既有园区继续使用原配套方块、原仪器显示及即时流程，不改写玩家建筑。老版锰浴仍取半径 50 cm。更早的紧凑控制台仍保留原来的模式切换。新房间采用独立机头，存档记录机型、朝向和探头位置。旧院可以与新院并存，双方联机需要相同模组版本。

本版实现游戏中的器件、测量与记录联动。场地材料、探测器响应、校准曲线、采集时间和证书仅用于教学，不能用于真实工程设计或计量溯源。
