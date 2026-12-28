# 24.13.0 · 沿束线参观 / Along the beamline

以站立玩家 1.8 格为标尺。以下尺寸均以一格约一米换算。参观时从白釉基座开始，沿地面高亮带走。优先保留设施的主要跨度、人体通行空间和可动测点。没有公开尺寸的外壳、支承、绕组、样品台均按展示需要设计，剖口用于观察。

## 实物和图纸

| 独立指令（前加 `/nucleolab `） | 实物依据 | 游戏内的比例和取舍 |
|---|---|---|
| `scale linac_ring` | [理研 SRC](https://www.nishina.riken.jp/facility/SRC_e.html)给出外径 18.4 m、高 7.7 m、六个扇区及两条参考半径。 | 研究回旋机按 0.25 格采样，直径约 18.5 格、高 7.75 格。迎面打开上轭，可以看到六对磁极的下半部、铜色绕组与中平面。邻接的 48 格周长小环与直线段是组合展项，未按理研全园放样。 |
| `scale csns_hall` | [CSNS 加速器](https://apep.csns.ihep.ac.cn/)的快循环环周长 228 m。[BL01](https://english.ihep.cas.cn/csns/fa/in/202109/t20210915_283258.html)采用直线、小角针孔几何。[隧道分段的原始资料](RELEASE-23.5.0.md)列出 42 m、197 m 的设计参照。 | 环按周长换算半径，保留高架穿行段。靶站前侧开窗，七个扇形出口配置弧臂、立柱或圆筒端站。两条飞行路径沿用原操作点。方位与 16、27 格的移动终点是游戏布局。 |
| `scale ssrf_ring` | [上海光源加速器](https://ssrf.sari.ac.cn/dkxzz/tbfs/jsq_gb/)的增强环与储存环周长 180、432 m。20 个双弯铁单元中有 4 段 12 m 长直段和 16 段 6.5 m 标准直段。另见[通用衍射站](https://ssrf.sari.ac.cn/dkxzz/tbfs/gsxz_gb/xzdl_tbfs/bl14b1/xzjs/)。 | 两个环保留圆近似。在四条轴线和十六个中间方位分段绘制腔体、交替磁极与支架，短段按约 7 个采样点表现，桥下及活动束线处让行。七个切线端站和两侧实验间保留各自的位置。 |
| `scale ads_transmuter` | [LINAC 2024 方案图，第 7 页](https://proceedings.jacow.org/linac2024/pdf/TUZA003_talk.pdf#page=7)给出 12.812 m、198.2955 m 及 32 组低温模组。 | 13 格前端和 198 格主段。支脚、端环和两类可见腔体便于区分。模组按展示长度分配。末端圆筒是示意展品，外罩、内部色层及相对位置没有按实物精确还原。 |
| `scale ams_facility` | [LLNL CAMS 图示](https://www.llnl.gov/file-download/download/public/20626#page=3)标示 15 m 的串列加速器。[LLNL 设备介绍](https://contenthub.llnl.gov/sites/contenthub/files/news/2006-04/07_00.2.pdf#page=6)也给出这一长度。 | 15 格横卧筒体，打开近侧可见中心端子与两组绝缘环。八个样位保持原点位，转向磁轭与末端读出器分开。外径、轮盘和弯转半径为示意。 |
| `scale heps_ring` | [高能所](https://english.ihep.cas.cn/heps/ar/vh/202409/t20240920_689836.html)给出主环周长 1360.4 m。[首批线站](https://ihep.cas.cn/dkxzz/HEPS/zzjs/gsxz/)与 [NAMI](https://english.ihep.cas.cn/heps/fa/bl/202112/t20211222_295096.html)、[硬 X 射线成像](https://english.ihep.cas.cn/heps/fa/bl/202112/t20211222_295089.html)说明了聚焦光学和样品成像方式。 | 沿用半径 217 格和三厅。14 条切线站与入口两台设备配上四类台架。样品台面约 0.84 格，细部以 1/16 格为单位，样品放大。保留纳米、衍射两类交互和中继。真实线站的建筑方位、设备数量和仪器尺寸没有逐站复制。 |

## 园区入口与兼容性

- `accelerator_isotope_center full` 前部保留医用机组，在热室上方找橙色转运架。后部是大直径研究机。`scale classroom` 也有研究机侧厅。
- `megascience_park full` 中庭有两台 HEPS 示范仪器，两翼为 CSNS 与反向放置的 SSRF。`nuclear_history_museum full` 中厅展示 AMS。`scale gif_park` 侧厅使用新版 CiADS。
- 原有设施留在原地。旧图纸按既有基座识别，沿用旧维修定位和库存。新建的五种厅使用白釉基座。HEPS 仍是独立仪器组。仪器台架为展示件，不新增反应或测量算法。
- New sections share their pixel geometry with pick and collision shapes. Existing builds keep their original layouts. Generate a new hall on a clear plot to see the new cutaways.
