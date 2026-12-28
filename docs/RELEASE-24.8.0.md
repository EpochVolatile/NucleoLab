# 24.8.0 · 走进聚变实验室与核药房

站立玩家高 1.8 格，眼睛高 1.62 格。每格代表 1 m。五座新厅都使用独立图纸。原有紧凑演示、旧版全尺寸大厅与新版大厅可以在同一世界共存。

## 在哪里看

在新空地输入下列命令。末尾加 `size` 可先查范围。控制台朝入口，取景时可沿侧面走到检修区。

| 单独建造 | 观察位置 |
| --- | --- |
| `/nucleolab scale sparc_tokamak` | 从蓝色高架梁下看内侧磁体与腰部窗口。沿侧墙转到后方楼梯，可以登上检修平台。 |
| `/nucleolab scale rfp_ktx` | 站在两组脉冲电源之间观察铜壳和穿过环心的空隙。 |
| `/nucleolab scale stellarator_w7x` | 低处观察扭曲线圈，在支座之间进入中心空井，也可以从上方数五组放射梁。 |
| `/nucleolab scale laser_icf_nif` | 从正面剖口看靶心，沿后方折返梯到中层看光束入口。 |
| `/nucleolab scale medical_cyclotron` | 马蹄形屏蔽墙内的直立磁体略高于玩家。侧方接头朝向靶站。 |

园区使用 `/nucleolab fusion_park full`、`/nucleolab accelerator_isotope_center full` 和 `/nucleolab engineering_frontier_hall full`。同位素中心原有的回旋机、气送管、热室和井型活度计仍在原坐标。旧版 `demo` 与紧凑园区保留较小场地要求。

## 尺寸怎么读

- **SPARC**　[SPARC 设计概述](https://www.cambridge.org/core/journals/journal-of-plasma-physics/article/overview-of-the-sparc-tokamak/DD3C44ECD26F5EACC554811764EF9FF0)给出 18 个环向场线圈。主半径 1.85 m、小半径 0.57 m 用于可视等离子体。以 18 个位置绘制蓝色高场磁体和上下压紧环，正面留剖口。实测剖开后的磁体外廓宽 7.5 格、高 8 格、深 7.25 格，外壳细节按教学视角布置。
- **KTX**　[科大环装置进展报告](https://conferences.iaea.org/event/214/contributions/17012/attachments/10481/14986/Recent_progress_on_KTX_20210425.pdf#page=1)列出 R = 1.4 m、a = 0.4 m。按这两个半径布置低矮环体。支架、铜壳、固定带与端子合计外径 4.75 格，高 2.375 格。毫米级铜壳厚度和密集线束放大表达，保留中心孔。
- **W7-X**　[德国马普等离子体物理研究所资料](https://www.ipp.mpg.de/3766317/W7X_en.pdf#page=2)列出平均主半径 5.5 m、外径 16 m、高 5 m、50 个非平面线圈与 20 个平面线圈。以五周期曲线生成每组十条扭带和四道平面束带。以 16 格为设计包络，剖开后实际占宽 15.25 格、高 5 格、深 15.5 格，支架另计。外层仅保留局部壳段，便于看到非平面绕组。窄带在像素网格上局部相连。
- **NIF**　[劳伦斯利弗莫尔国家实验室介绍](https://lasers.llnl.gov/sites/lasers/files/2024-07/llnl-mi-769577_03_nif-0210-18390r9_what_is_nif.pdf#page=1)给出 10 m 直径靶室、192 束激光和两座激光大厅。参考半径 5 格，按球面两侧各 0.25 格画壳，正面开观察窗，含壳模型宽 10.5 格、高 10.5 格、深 10.25 格。每个可见入口代表四束，共 48 组。支撑梁和三层观察台为游戏布局，场地只展示靶室附近部分。
- **医用回旋机**　[GE PETtrace 800 数据表](https://www.gehealthcare.com/-/media/1596a3cbca534e08bb12e5766c925241.pdf#page=3)的主机宽、长、高为 1200、1330、1910 mm。主机用 19 × 21 × 31 像素表达，对应 1.1875 × 1.3125 × 1.9375 格。侧向适配器、靶站、屏蔽墙和转运管另计。外观参考与游戏中的靶材和产额设定分开。

## 维护和旧存档

聚变大厅以控制台下方的镶嵌块和存档中的图纸信息识别。旧版全尺寸大厅沿用雕纹凝灰岩砖，新版使用雕纹凝灰岩。旧版医用回旋机沿用品红色基座，新版使用白色基座。旧建筑不会自动拆改。建议升级前保留备份。

新机身使用单独的仪器壳体分段，原有仪器弧形护罩仍按原状态加载。曲面分段的掉落物保存具体造型和朝向。请收好原掉落物，按控制台给出的缺件坐标复装，再按复位或启动。普通护罩不能直接替换特定分段。

## English

Build on a clear site with the commands above. Each hall has a distinct silhouette and a working controller. The dimensions refer to plasma radii for SPARC and KTX, the outer envelope for W7-X, the target chamber for NIF and the bare cyclotron for PETtrace. The exposed windings, display windows and service structures are illustrative. Existing worlds keep the original layouts. Save dropped sectors for repairs because they retain their shape and orientation.
