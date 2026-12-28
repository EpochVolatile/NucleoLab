# 24.9.0 · 七座聚变实验厅 / Seven fusion halls

以一格一米、站立玩家高 1.8 格、眼高 1.62 格为比例基准。四座托卡马克的等离子体参数、真空室与最外层磁体分别标注。尺寸取自公开论文和研究机构的介绍。剖开后的外廓由交付 JAR 的模型测得，包含模型自身的端口和底座，不含建筑、检修平台和外接仪器。

在空地按表中命令建造，命令后加 `size` 可查询预留范围。整园使用 `/nucleolab fusion_park full`，请先加载足够大的平坦场地。控制台和供电单元都在入口。装置异常时按控制台显示的坐标查找缺件。收好原掉落物，挖下的壳体分段会保留页号、槽位和朝向。

| 命令 | 主体与观察位置 | 分段外廓，宽 × 高 × 深（格） |
| --- | --- | --- |
| `/nucleolab scale iter_tokamak` | 在正面看中央螺管与 D 形绕组，后方折返梯可登上侧廊 | 29 × 29 × 29 |
| `/nucleolab scale east_tokamak` | 白色冷屏、蓝色绕组和上、下偏滤器。两侧阶梯可登诊断平台 | 8 × 11 × 7.75 |
| `/nucleolab scale jtext_tokamak` | 低位铜线圈与左侧电源列，正面小窗口可见环内 | 4.25 × 3.5 × 3.875 |
| `/nucleolab scale spherical_tokamak` | 穹顶下的圆柱室、细中心柱和上下展开的排热通道 | 5 × 6 × 4.875 |
| `/nucleolab scale magnetic_mirror` | 从入口左侧的敞开面并排看两端扩张室与长轴 | 2.5 × 3.25 × 13 |
| `/nucleolab scale z_pinch` | 从两侧楼梯上跨桥，俯看环槽、放射状支路与中心负载 | 33 × 6 × 33 |
| `/nucleolab scale craft_platform` | 左侧磁体测试容器，后方 1/8 真空室样段，中间偏滤器试验架，右侧遥操作与包层展示 | 测试容器 6.5 × 9.25 × 6.5，样段带支承高 20 |

## 原型与取舍

### ITER

[ITER 低温恒温器](https://www.iter.org/machine/cryostat)给出的约 30 米宽高和 28 米内径是外层系统的尺度。按[装配剖面](https://www.iter.org/sites/default/files/education/1.IIS2015_Status_of_the_ITER_Project_A_Loarte.pdf#page=5)分出低温容器、六道极向场环、中央螺管和内壁。18 个[环向场线圈](https://www.iter.org/node/20687/toshiba-completes-iter-coil)的位置围绕真空室，[单件高约 17 米](https://www.iter.org/node/20687/japan-delivers-d-shaped-coil)。等离子体采用[设计主半径 6.2 米、小半径 2 米](https://www.iter.org/sites/default/files/education/L06_Tsunematsu.pdf#page=19)。为让地面玩家看到内部，正面移除部分外壳和绕组，五层廊道绕到侧后方。

### EAST

[Nuclear Science and Techniques 的 EAST 论文](https://www.nst.sinap.ac.cn/article/doi/10.1007/s41365-019-0549-7?tab=2)描述直径 8 米、高 11 米的主机和 16 个 D 形线圈。[IAEA 设备调查表 11](https://www-pub.iaea.org/MTCD/publications/PDF/CRCP-FUS-001webRev.pdf#page=42)给出 1.7 米、0.4 米的等离子体半径及双零偏滤器位形。游戏取这组参数，外壳前半部留剖面。冷屏和真空室之间的空间为显示需要加宽。

### J-TEXT

[装置纵场系统论文](https://www.hjby.ac.cn/CN/Y2008/V28/I3/238)给出 16 个近圆形常规铜线圈。[IAEA 会议论文](https://conferences.iaea.org/event/392/papers/35980/files/13445-IAEA2025_Liang_paper.pdf#page=2)给出的主半径为 1.05 米，小半径为 0.25 至 0.29 米。画面采用 0.25 米的小半径，避免把沿等离子体中心线量得的尺寸当成整机直径。支座、引线和诊断口位置为示意，未核实到整机外廓施工图。

### MAST Upgrade

[UKAEA 改造报告](https://scientific-publications.ukaea.uk/wp-content/uploads/Preprints/CCFE-PR1722.pdf#page=2)确认保留原真空室。[MAST 设备资料](https://www.sciencedirect.com/science/article/abs/pii/S0920379699000319)给出圆柱室直径 4 米、高 4.4 米。游戏将其高取到 4.5 格附近，外部加强筋、线圈和支承另计。参考[升级后的物理方案](https://iopscience.iop.org/article/10.1088/1741-4326/ae63e1)布置主半径 0.85 米、小半径 0.65 米的低纵横比等离子体，并在上下端展示向外展开的 Super-X 偏滤器路径。

### GDT

[气体动力学阱综述](https://ufn.ru/ufn17/ufn17_5/ufn175d.pdf#page=10)描述长 7 米的中央螺线管、中段约 1 米直径腔体与两个直径 2.6 米的扩张罐。[IAEA 装置报告](https://nucleus.iaea.org/sites/fusionportal/Shared%20Documents/FEC%202018/fec2018-preprints/preprint0215.pdf#page=2)确认两镜相距 7 米。两个端罐在像素网格上各取直径 2.5 格，端罐长度和接头按教学展示布置。两镜、轴向等离子体和斜入射支臂与装置一同旋转。

### Sandia Z

[美国能源部的设施资料](https://www.energy.gov/sites/default/files/nepapub/nepa_documents/RedDont/EIS-0281-SA-02-2002.pdf#page=3)记载外槽直径 108 英尺、高 20 英尺，约合 32.92 × 6.10 米。[桑迪亚实验室介绍](https://newsreleases.sandia.gov/releases/2005/physics-astron/sanford.html)描述 36 条向中心汇集的支路。游戏中设三圈不同材质、36 个储能位置和 36 条支路，台面开敞。中心负载和闪光为放大示意，桥面供玩家观察。

### CRAFT

[合肥物质院样件介绍](https://www.hfcas.ac.cn/zhxw/jrtt/202301/t20230103_6594844.html)给出 1/8 真空室试验平台高 20 米、D 形截面高 11 米、最大和最小环向直径 19.5 米和 5.7 米。按 45° 切出样段，这两个直径是完整圆环的参考尺寸。[磁体测试系统](https://www.cas.cn/cm/202501/t20250102_5044000.shtml)的容器直径 6.5 米、高 9.2 米。游戏将两者并置，结合[偏滤器与遥操作试验项目](https://www.hfcas.ac.cn/zhxw/kdwx/202512/t20251205_8022718.html)设计起吊架和试验位。原有包层试验玩法继续保留，未复刻整个 CRAFT 园区。

## 存档及教学边界

24.8.0 及更早版本的旧建筑不会自动替换。控制台从存档读取图纸，重放控制台时沿用原基座和镶嵌标记。原有 `demo`、小型聚变园区、课堂微型托卡马克保留紧凑比例。控制台计算继续使用既有教学参数，不据模型放大倍数推演真实功率、材料厚度或安全距离。所有建筑均按游戏通行与展示设计。

## English

On a clear site run one of the seven commands above, or use `/nucleolab fusion_park full`. One block represents one metre and a standing player is 1.8 blocks tall. The table lists the visible meshes, including cutaways. Service buildings and platform spacing are illustrative. The seven installations use different interiors and keep their original teaching controls. Old worlds retain their existing drawings. Keep the exact part dropped during repairs, including its orientation.
