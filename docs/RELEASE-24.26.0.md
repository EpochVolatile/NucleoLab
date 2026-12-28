# 24.26.0 · 从阵列到束线 / Arrays and beamlines

## 三个独立入口 / Three new sites

在空地使用下列指令。先在末尾加 ` size` 查看占地。坐标以脚下为原点，朝向为前方。施工要求目标区块已加载，遇到方块、受保护位置或占位生物会拒绝施工。不会给远端区块添加常驻加载票。史蒂夫站高约 1.8 格，一格约 1 m。

- `/nucleolab scale lhaaso` 沿台阶进入，前方控制器用闪烁片比较不同簇射和 μ 子反符合。右手是剖开的 μ 子水箱，左后方的水池可以上桥俯视。联动首块电磁探测单元、近端水箱和靠桥的第一格水池。
- `/nucleolab scale hiaf` 向右上台阶。把铀-238 样品放进中间槽，用锡-132 按钮恢复近似磁刚度，运行后从右侧取样。共享控制器只允许一次消耗和一次产出，输出被占用时保留新样品。专用分离线监测中央焦平面前后共 29 格轴段。
- `/nucleolab scale flash` 从直线段中部进入，沿紫色铺装前进 85 格到控制器。首槽使用波荡器磁阵列，调电子总能量并对准轨道，启动后观察波长和光子能量。27 格固定间隙波荡器全段受检。拆件、错向、取走磁阵列或重新调参后，需再按测量按钮。这里的 FLASH 是 DESY 自由电子激光器，与超高剂量率放疗分开。

Add `size` for a non-building preview. Start the array with a scintillator tile. Use the centre slot of the HFRS console for U-238 and collect Sn-132 before repeating. In the FLASH1 hall follow the purple lane 85 blocks forward, fit the undulator array and align the orbit. The display distinguishes a prediction from an active measurement. Inspect the coordinates reported on failure, replace or rotate the section, then repeat. The remote wings illustrate the process and do not need to stay loaded.

## 原型、边界与物理 / References and limits

| 原型 | 对照尺度 | 展示取舍 |
|---|---|---|
| [DESY FLASH](https://flash.desy.de/accelerator/) 与 [FLASH1 固定间隙参数](https://bib-pubdb1.desy.de/record/193072/files/PUBDB-2014-04503.pdf#page=2) | 历史布局全长 315 m，六段各 4.5 m，周期 27.3 mm，K = 1.23。 | 315 格纵轴、七组加速段和 27 格波荡器。交替磁极和束流间隙被放大。各厅的分界与真空部件间距为教学布置。采用历史参数，不代表升级后现状。 |
| [HIAF 高能碎片分离器](https://english.imp.cas.cn/hiaf/facility/experimental_terminals/202507/t20250731_1048834.html) 与 [近代物理所磁体资料](https://english.imp.cas.cn/research/journals/report/2023AR/20232023nbnbnb/202503/P020250310370994242264.pdf#page=1) | 180 m 飞行路径，设计弯转半径 15.7 m、有效长度 2.74 m。 | 纵向占 180 格，折线只示意色散，11 组各用 3 格安装位。四极磁铁、狭缝、读出器和焦面位置是展陈选择。没有模拟真实光学传输矩阵。 |
| [LHAASO 探测器](https://english.ihep.cas.cn/lhaaso/oy/da/202110/t20211026_286773.html) | ED 有效面积 1 m²，MD 直径 6.8 m、高 1.2 m。WCDA 单元 5 × 5 m，水深采用该页的 4.5 m。 | ED 在地面，MD 移至地上剖展。只截取六个水池单元，用蓝色实体剖面表示水层，底部展示一大一小两个光电倍增管。不同阶段的设计数字有差异，可对照[另一份 4.4 m 资料](https://english.ihep.cas.cn/nw/han/y18/201802/t20180207_298146.html)。 |

The FLASH1 on-axis fundamental uses λ = λᵤ (1 + K²/2) / (2γ²). With total energy 350–1250 MeV the predicted wavelength runs from 51.11 to 4.01 nm. No gain calculation, Bragg result or crystal achievement is implied. HFRS uses the existing rigidity model with the nominal Sn-132 charge and speed. One sample per shot is a game rule. LHAASO uses the existing shower classifier. The water volume, simulated shower and detector counts do not reproduce the observatory's acceptance.

## 怀柔光源 / HEPS

`scale heps_ring` 沿用 217 格半径。右键样品台可读线站和代表部件。以下按游戏中从右侧沿环前行的顺序列出，名称和方向取自[高能所目录](https://ihep.cas.cn/dkxzz/HEPS/zzjs/gsxz/)。台面约 0.875 格高，镜组和样品细节放大。两种原有控制台仍分别执行纳米探针与衍射玩法。线站角度、光路长度、光学间和操作面是展示设计。入口保留两台示范机。ID42 测试线不计入这 14 处。

| 编号 | 线站 | 观察重点 | Exhibit |
|---|---|---|---|
| [ID19](https://ihep.cas.cn/dkxzz/HEPS/zzjs/gsxz/201903/t20190328_5262781.html) | 硬 X 射线纳米探针 | 对置镜组与微动样品台 | Hard X-ray nanoprobe · scan stage and opposing mirrors |
| [ID31](https://ihep.cas.cn/dkxzz/HEPS/zzjs/gsxz/201903/t20190328_5262831.html) | 高压 | 对顶砧与加载架 | High pressure · opposed anvils and load frame |
| [ID21](https://ihep.cas.cn/dkxzz/HEPS/zzjs/gsxz/201903/t20190328_5262832.html) | 硬 X 射线成像 | 旋转台与闪烁屏 | Hard X-ray imaging · rotation table and scintillator screen |
| [ID02](https://ihep.cas.cn/dkxzz/HEPS/zzjs/gsxz/201903/t20190328_5262837.html) | 生物大分子微晶衍射 | 冷流喷嘴与测角头 | Microcrystal diffraction · cryostream and goniometer |
| [ID30](https://ihep.cas.cn/dkxzz/HEPS/zzjs/gsxz/201903/t20190328_5262842.html) | X 射线显微成像 | 立式镜筒与样品升降台 | X-ray microscopy · vertical optics and sample lift |
| [ID07](https://ihep.cas.cn/dkxzz/HEPS/zzjs/gsxz/201903/t20190328_5262778.html) | 工程材料 | 双柱拉伸架与试件 | Engineering materials · tensile specimen under load |
| [ID05](https://ihep.cas.cn/dkxzz/HEPS/zzjs/gsxz/201903/t20190328_5262836.html) | 低维结构探针 | 倾斜样品与分析臂 | Low-dimensional structures · tilted sample and analyzer |
| [ID09](https://ihep.cas.cn/dkxzz/HEPS/zzjs/gsxz/201903/t20190328_5262829.html) | 硬 X 射线相干散射 | 限束孔与面阵探测器 | Coherent scattering · aperture and area detector |
| [ID41](https://ihep.cas.cn/dkxzz/HEPS/zzjs/gsxz/201903/t20190328_5262839.html) | 纳米电子结构 | 半球能量分析器 | Electronic structure · hemispherical analyzer |
| [ID08](https://ihep.cas.cn/dkxzz/HEPS/zzjs/gsxz/201903/t20190328_5262838.html) | 粉光小角散射 | 样品与真空飞行管 | SAXS · sample and evacuated flight tube |
| [BM44](https://ihep.cas.cn/dkxzz/HEPS/zzjs/gsxz/201903/t20190328_5262840.html) | 环境谱学 | 流通池与进出管 | Environmental spectroscopy · flow cell and ports |
| [ID33](https://ihep.cas.cn/dkxzz/HEPS/zzjs/gsxz/201903/t20190328_5262830.html) | 高分辨谱学 | 弧形分析晶体阵列 | High resolution · curved analyzer bank |
| [ID46](https://ihep.cas.cn/dkxzz/HEPS/zzjs/gsxz/201903/t20190328_5262833.html) | 吸收谱学 | 样品前后两级电离室 | Absorption · ion chambers before and after the sample |
| [ID23](https://ihep.cas.cn/dkxzz/HEPS/zzjs/gsxz/202511/t20251124_8016321.html) | 结构动力学 | 泵浦与探测双光路 | Structural dynamics · pump and probe paths |

## 另外两组端站 / Other end stations

右键直立组件可读站名。下表按游戏中七处端点编号配对阅读。两座设施的实验彼此独立。名称见[上海光源目录](https://ssrf.sari.ac.cn/nzzjs/ngsxz/)和[散裂中子源目录](https://english.ihep.cas.cn/csns/fa/in/)。选取研究方向作为外形参考，未按园内实际方位排序，也不据此判断当前投运情况。

| 上海光源 SSRF | 散裂中子源 CSNS |
|---|---|
| BL08U1-A · 软 X 射线显微 · 真空镜柱 | BL18 · 通用粉末衍射 · 管阵列 |
| BL13W1 · 成像 · 相机与转换屏 | BL02 · 多功能反射 · 斜置探测臂 |
| BL14W1 · 吸收精细结构 · 多通道电离室读出 | BL16 · 多物理谱仪 · 样品恒温器 |
| BL14B1 · 衍射 · 测角臂 | BL01 · 小角中子散射 · 分区探测器与轴向挡束块 |
| BL15U1 · 微聚焦 · 双镜调节架 | BL05 · 非弹性散射 · 圆盘斩波器 |
| BL16B1 · 小角散射 · 末端光阑 | BL13 · 能谱分辨中子成像 · 像素屏 |
| BL17U1 · 大分子晶体学 · 低温样品转盘 | BL15 · 高压中子衍射 · 多砧压力机 |

SSRF keeps the 432 m and 180 m circumference references. The CSNS 228 m ring and existing gameplay flights of 16 and 27 blocks are retained. [BL01](https://english.ihep.cas.cn/csns/fa/in/202109/t20210915_283258.html) motivates the axial stop. The seven station pairs are independent visual examples. The readouts do not add fourteen new measurement algorithms.

## 其余展厅与园区 / Additional halls and campuses

| 指令后缀 | 观察位置和比例 |
|---|---|
| `scale ads_transmuter` | 13 + 198 格的两段加速器。终端增加带刻度的参观窗和侧向接口。筒体内部为示意。 |
| `scale ams_facility` | 15 格串列筒两端分别展示样品轮、准直与读出。 |
| `scale linac_ring` | SRC 外径参考 18.4 m，高 7.7 m。六扇区旁展示尺度尺、引出与转弯。邻接小环周长 48 格，三项原型及上海光源、散裂源尺度出处见[束线资料](RELEASE-24.13.0.md)。 |
| `scale muon_g2_ring` | [7.112 m 半径与 24 个内圈读出](RELEASE-24.7.0.md)保留。参考[费米实验室示意图](https://lss.fnal.gov/archive/thesis/2000/fermilab-thesis-2023-27.pdf#page=84)，在注入后约四分之一圈展示三段脉冲磁铁，剖件抬至磁轭上方。 |
| `scale medical_cyclotron` | [PETtrace 主机](RELEASE-24.8.0.md)约 1.2 × 1.33 × 1.91 m。沿出束侧观察法兰、靶位和转运端。 |
| `scale ligo_kilonova` | 两条初始臂各 64 格。沿青色地标找端站和[四级悬挂](https://www.ligo.caltech.edu/LA/page/ligo-evol)剖面。按[分段扩建说明](RELEASE-24.15.0.md)操作，41 次 96 格可延至 4 km。 |
| `demo` 上述六厅及 `ssrf_ring`、`csns_hall`、`particle_lab` | 教学展台。保留原控制台位置，区分立柱和卧筒、扇区磁极、内圈量能器、出束法兰、反射镜与样品端。粒子课给出大机导览。 |
| `megascience_park` 与 `accelerator_isotope_center` | 小园区侧重区分仪器。加上 `full` 后分别参观地面阵列与分离器、医用回旋靶与研究回旋机。其余联动侧厅见 `nuclear_history_museum full`、`scale classroom` 和 `scale gif_park`。 |

The small classrooms are cutaways. Existing saves retain their floor markers, inventories and prior drawings. The four desktop devices share the model source used for picking and collision. New sections follow the last page of the old drawing list. On the client only, a complete field-section variant can resolve to one candidate before the vanilla predicate runs. Other blocks, partial keys and alternate lists retain the original path.

构件的页、槽和朝向仍按原格式存档。服务端和客户端查找下一状态时复用该方块的状态索引，避免每个构件状态单独复制整张翻页表。其他方块继续使用原版路径。

Field sections share their own state definition's canonical lookup for page, slot and facing changes. No save migration is required. Other blocks keep their vanilla transition tables.

高设备上部保持原选取和碰撞轮廓。光照求值使用通光属性，不再从光照工作线程同步查询基座，避免等待正在完成光照的区块。

Upper fittings keep their original outline and collision. They transmit light without asking the lighting worker to load the owner chunk.
