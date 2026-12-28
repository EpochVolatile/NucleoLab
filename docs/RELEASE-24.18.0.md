# 24.18.0 · 从靶室走到激光大厅，从试验台走到装配场

一格约一米。站立玩家高 1.8 格，视线高 1.62 格。站在平地面向空地，从前方第 2 格起保持整个建造区已加载。左右按玩家朝向，前距从脚下起算。

| 新建命令 | 左 / 右 / 高 / 前距（格） | 参观路线 |
|---|---|---|
| `/nucleolab scale laser_icf_nif` | 40 / 40 / 24 / 156 | 先在原控制台看球室。绕到后侧，走中轴通廊，在两侧束线间上楼，从检修走道看镜组和放大段。 |
| `/nucleolab scale craft_platform` | 18 / 43 / 31 / 68 | 先看左侧磁体测试容器和真空室样段。向右进入绕线车间，沿放线盘、辊组和清洗罩走到回转台。向左到转运场，从左侧楼梯观察开盖线圈。 |

在命令末尾加 `size` 只查询空间。空间或加载距离不足时，可在命令末尾加 `core` 建造旧的主机区，或用 `core size` 预览。保留原教学 demo、聚变园区内的核心展位和玩家已建成的装置。新厂房只随新建独立场地出现。存档不会自动换块。

## NIF · 两座激光大厅

- [LLNL 束线传输介绍](https://lmf.llnl.gov/about/how-nif-works/beam-transport)给出每厅长 122 m、96 条束线，预放大支承位于光路下方。两级空间滤波后，转换区将光路分送到球室上下半球。游戏中的两座大厅并排，每侧从纵坐标 35 到 156，含首尾共 122 格。沿束线可见透镜排、放大段、滤波段的收束标记、下部支承和前端分层转向架。
- [LLNL 术语表](https://lmf.llnl.gov/education/glossary)将一组定义为两列四层的八束光，六组构成一簇，每厅两簇。按这个布置画出全部 192 个光路截面。每个方孔宽 6 像素，折合 0.375 m，参照[约 40 cm 的方形光束](https://www.osti.gov/servlets/purl/665643#page=7)。每组断面占 1 × 2 格。
- [LLNL 设施简介](https://lasers.llnl.gov/sites/lasers/files/2024-07/llnl-mi-769577_03_nif-0210-18390r9_what_is_nif.pdf#page=1)与[建筑剖视图](https://www.osti.gov/servlets/purl/1169256#page=4)用于核对 10 m 靶室、双厅及外侧电源设备布局。原球室含壳约 10.5 格宽，48 组入口各代表四束。弧形屋架、中轴通廊、滤波器间距和转向架为游戏设计。远端束线是剖面展示，控制台继续检查原主机 48 组接口，不对 192 条光路逐束追迹或联锁。

## CRAFT · 三个观察位置

- 试验大厅保留[磁体测试容器](https://www.cas.cn/cm/202501/t20250102_5044000.shtml)和[八分之一真空室平台](https://www.hfcas.ac.cn/zhxw/jrtt/202503/t20250310_7551131.html)。前者原型直径 6.5 m、高 9.2 m，后者平台高 20 m、D 形截面高 11 m。新加分段拱顶、高位桥架和吊钩，试验主控仍对应三个原有工位。
- [合肥物质院工程进展](https://www.hfcas.ac.cn/zhxw/jrtt/202301/t20230103_6594844.html)列出 8 号厂房 56 m 绕制线、约 600 m² 的生产线占地及其工序。[8 号厂房工程资料第 8 页](https://www.ipp.cas.cn/ztbxx/xjxx/202302/P020250115791622905202.pdf#page=8)另给出可用区域约 56 × 22 m。游戏按后一组数值布置柱内净宽 22 格、两端轴距 56 格的开放车间。依次示意放线、校直、清洗、弯绕和回转工位，合并了中间工序。车间可用面积与生产线占地是两个量。
- [等离子体所线圈盒资料](https://ipp.cas.cn/xwdt/tpxw/202510/t20251009_780703.html)给出 21 × 12 m 外形，[现场报道](https://ah.anhuinews.com/gdxw/202607/t20260701_9361069.html)给出磁体高 3.3 m。[水平入盒工艺](https://www.ipp.ac.cn/xwdt/kydt/202603/t20260309_825262.html)用于核对卧式方向。采用 21 × 12 × 3.25 格外廓，在直边打开一段盒盖，露出绕组和绝缘层。托架、轮组、吊具、支点数量和剖口为参观需要所作的示意。转运车静态陈列，未模拟起重运动。

两处均保留现有物理模型和主机故障检查。按部件逐项定标，未取得的屋顶和楼间距尺寸没有作为实测值。厂区外墙留开口供参观。所有新增细分模型、碰撞箱和选取形状使用同一套体素。

## English

The standalone NIF command now adds two 122-block laser bays with 96 beam paths per bay. CRAFT adds an open test hall, a winding line and a horizontal coil cutaway on a transport bed. Append `size` to preview the plot or `core` to build the previous compact site. Expansion structures are exhibits. The existing machine controllers, faults and repairs keep their original scope. Existing saves require no conversion.
