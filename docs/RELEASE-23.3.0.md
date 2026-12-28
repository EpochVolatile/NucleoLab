# 23.3.0 · 玩家身边的仪器 / Instruments at player scale

## 如何放置

- 82 台落地设备会在空地上展开。物品提示列出所需的宽、高、深。瞄准前排正中的地面，机身向后延伸，面板朝向玩家。潜行放置或空间不足时使用紧凑款。墙体、存储箱和其他玩家占据的空间不会被外壳覆盖。
- 右击任意实体部位都可以打开同一台设备。管线仍接前排正中底部的主机。拆掉一个外壳部件，机器收拢，内部物品保留。拆下主机时外壳一同消失。外壳没有独立掉落物。
- 旧存档和原有园区保留原位紧凑布局。想展开旧设备时，请先收好内容物，拆下主机，再到开阔位置放置。照多方块蓝图施工时用潜行放置控制台，给墙体和管线留出位置。
- 对准设备并潜行，或手持巡检仪对准设备，即可查看可用的教学投影。完整大型结构和运行告警保留各自的显示方式。

## 观察比例

以站立玩家高 1.8 格作为美术参照。以下为放置后实体外接框，顺序是宽、高、深，单位为格。预留空间还包括外形周围不满一格的部分。

| 设备 | 宽 | 高 | 深 |
|---|---:|---:|---:|
| 核素分析仪 | 0.81 | 0.55 | 0.56 |
| 保护系统三取二机柜 | 1.38 | 2.00 | 0.63 |
| 教学回旋加速器 | 2.88 | 2.13 | 2.63 |
| 医用回旋加速器控制台展开模型 | 2.25 | 1.88 | 2.06 |
| PET/CT 机架和床 | 2.25 | 2.13 | 2.50 |
| MRI 磁体和床 | 2.19 | 2.13 | 2.88 |

机型和用途会显著影响实物大小。[IBA Cyclone KIUBE](https://www.iba-radiopharmasolutions.com/en/cyclotrons/cyclone-kiube) 的裸机约 1.9 × 1.9 × 1.8 米，含自屏蔽的机房需要更大空间。[TRIUMF 研究型回旋加速器](https://triumf.ca/facilities-experiments/520-mev-cyclotron/)直径达 18 米。游戏里的两套设备取紧凑型和教学展示的尺度，底座、磁极、引出管和屏蔽罩都占用真实的碰撞空间。体量与细部根据方块网格取整。

新建示范站可以用 `/nucleolab demo pwr_plant` 和 `/nucleolab demo bwr_plant` 对照。压水堆的容器和上封头约高 12 格，驱动机构另计。沸水堆的上段带观察窗，可看到分离器和干燥器示意，整体高 22 格。两者下段都是含外部防护的 7 格宽教学模块。[IAEA 反应堆设计教材](https://gnssn.iaea.org/main/bptc/BPTC%20Module%20Documents/Module04%20Design%20of%20a%20nuclear%20reactor.pdf#page=11)给出了这两类典型容器的高度参考。旧电站无需加盖即可工作。

14 座示范堆使用不同的封头、平台或换料结构。高温气冷堆参考[清华大学石岛湾高温堆资料](https://www.inet.tsinghua.edu.cn/info/1287/1396.htm)的 25 米高度，在游戏中建为 25 格。重水堆的侧面参考 [CANDU 水平通道布置](https://nucleus.iaea.org/sites/INPRO/df7/Session%202/Vendor%205/02Supplement2_Candu_Energy.pdf)。其余堆型按照操作面、检修空间与轮廓估计相对尺寸。汽轮机面板在机壳和主轴组装后才显示转子。

手札中的“1:1”沿用游戏内大型蓝图的名称。13 种嵌入控制器只表示操作位，完整设备还需搭建。大型装置和园区保留原有占地。[江门中微子实验](https://ihep.cas.cn/xwdt2022/rd/202412/t20241218_7499539.html)、[上海光源](https://www.sinap.cas.cn/kxcb/kpwz/201010/t20101022_2991587.html)和 [LIGO](https://www.ligo.caltech.edu/WA/page/what-is-ligo) 等设施仍有明显缩尺。对照[西门子 PET/CT 机架](https://www.siemens-healthineers.com/molecular-imaging/pet-ct/biograph-mct)、[NIST 锰浴](https://www.nist.gov/history/radiation-physics-building/facilities/manganese-bath-facility)和 [ORNL 中子仪器布局](https://neutrons.ornl.gov/sites/default/files/SNS_Instrument_Layout_09-2024.pdf)时，重点观察孔径、支架、测量方向和人员站位。模型未逐件对照厂家尺寸图。

## Placement and interpretation

Place a floor instrument at the front centre of the space shown in its tooltip. Its body extends away from you. Sneak to place a compact unit for a blueprint, or let it fall back to compact mode if the space is occupied. Use any solid part to open the same menu. Connect automation at the anchor. Removing a side folds the machine and preserves the inventory. Removing the anchor clears the body. Old builds stay compact. Empty and re-place an existing machine to expand it.

Aim while sneaking or holding the inspector to view an available teaching projection. The table gives measured width, height and depth in blocks, relative to a standing 1.8-block player. Upper structures and channel faces give the 14 reactor demos different profiles without altering their simulated cores. Integrated panels occupy one block in a larger assembly. The legacy “1:1” blueprint tier includes reduced layouts, especially for observatories and accelerator complexes. Dimensions are educational approximations.
