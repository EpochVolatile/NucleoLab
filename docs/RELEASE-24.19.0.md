# 24.19.0 · 走近磁体 / Inside the magnets

独立场地与大型聚变园采用同一份图纸。先在平地输入下表命令并在末尾加 `size` 预览，再在空地建造。也可用 `/nucleolab scale fusion_park` 参观三台主机。沿中轴走到第二排大型设备，面向园区深处，从左向右是 W7-X、EAST 和 MAST-U。原来的紧凑教学图和已经放置的主机保留。

| 建造 | 观察位置 |
|---|---|
| `/nucleolab scale east_tokamak` | 先看正面开口，再走右侧楼梯。沿高廊能看到白色外壳、青色外冷屏、铜色线圈和蓝色内冷屏的错层边缘。 |
| `/nucleolab scale spherical_tokamak` | 从操作台沿中轴走近细柱。俯视下端的折返间隙，再向上看对应的挡板和靶面。亮色窄环标出外靶上的示例位置。 |
| `/nucleolab scale stellarator_w7x` | 从控制台偏左向环内看。铜色弯带随截面扭转，外侧青色平面线圈与之分开。后侧保留局部外壳，中央是支撑环。 |

## 尺寸口径

以站高 1.8 格、视线高 1.62 格的玩家作参照，1 格约 1 米。下面的原型尺寸与游戏模型分列，支架、廊道和厂房仅作空间示意。

### EAST

- [Nuclear Science and Techniques的设备介绍](https://www.nst.sinap.ac.cn/article/doi/10.1007/s41365-019-0549-7?tab=2)按主机直径 8 m、高 11 m、16 个 D 形线圈描述。[较早的真空室设计论文](https://www.sciencedirect.com/science/article/abs/pii/S092037960500637X)给出直径 7.6 m、高 10 m，并说明双层 80 K 冷屏与真空室外高 2.63 m。主机沿用前一份资料的外廓，避免把不同年份的数字平均。
- [EAST 低温容器位置监测论文](https://www.sciencedirect.com/science/article/abs/pii/S0920379619300924)给出外冷屏直径 7 m、高 5.6 m，内冷屏直径 6 m、高 3.3 m。游戏分别按半径 3.5 和 3 格裁切，使用 1/8 格网格。内屏包住真空室，外屏在磁体与低温容器之间。为观察内部，在不同方位打开外壳、冷屏与部分线圈。屏厚、色带和窗口是图示。

### MAST Upgrade

- [UKAEA 真空室资料](https://scientific-publications.ukaea.uk/wp-content/uploads/Published/RSIVOL72p421.pdf#page=2)给出直径 4 m、高 4.4 m 的圆柱室。[升级说明](https://scientific-publications.ukaea.uk/wp-content/uploads/Preprints/CCFE-PR1722.pdf#page=2)确认保留真空室。游戏中筒体直径 4 格、高 4.375 格，外部线圈、端盖与支承另计。
- [UKAEA 的改造概述](https://scientific-publications.ukaea.uk/papers/developing-understanding-of-spherical-tokamaks-with-mast-upgrade/)说明 Super-X 的上下对称封闭式偏滤器。[Harrison 等](https://scientific-publications.ukaea.uk/wp-content/uploads/Harrison_2024_Plasma_Phys._Control._Fusion_66_065019-1.pdf#page=3)给出的外打击点大半径约为 0.8–1.45 m。模型取该范围外端作标注，采用 1/16 格网格，分开挡板、靶瓦和背板。窄环只作定位，没有模拟磁力线轨迹或局部热流。

### Wendelstein 7-X

- [马普等离子体物理研究所的设备表](https://www.ipp.mpg.de/3766317/W7X_en.pdf#page=2)给出 16 m 直径、5 m 高度、5.5 m 平均等离子体主半径，以及 50 个非平面线圈和 20 个平面线圈。[装配介绍](https://www.ipp.mpg.de/ippcms/eng/presse/archiv/05_05_pi)给出非平面线圈约 3.5 m 高，并说明真空室位于磁体内部。
- 按五周期生成弯带。每周期有十道弯带和四道平面线圈。标称主机包络 16 × 5 格，采用 1/8 格网格，非平面带相对局部中心的外半径取 1.74 格。向内弯处按角度收窄，平面线圈放到外层，前侧剖开真空室。局部外壳、支撑环、绕组厚度与间隙是观看用近似，未复刻每个工程接口。

## 存档与维修

旧控制台沿用原图。新增主机在原有识别位置用錾制深板岩区分新版磁体。即使拆去识别块再存档，控制台仍保留图纸。完整回收损坏位置的分段方块，按原朝向放回后重启。请保留旧机原有的识别块，换成新块不能转换一整台设备。扫描器按分段检查外形与朝向，模拟仍沿用原教学参数，分段数量不代表线圈数量。

## English

Use the commands above or visit the second equipment row of the full fusion park. From left to right, inspect the two coil families on W7-X, the staggered shields on EAST and the upper and lower exhaust chambers on MAST Upgrade. One block represents roughly one metre. Shield thickness, clearances, cutaways and supports are schematic. Existing machines retain their original drawings. Recover each segment and reinstall it with its original orientation before restarting. Keep the original inlay when replacing a controller.
