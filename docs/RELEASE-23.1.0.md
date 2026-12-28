# 23.1.0 · 大装置与园区 / Instruments and campuses

Minecraft Java 1.21.1 · NeoForge 21.1.215 · Java 21

## 进入展区

- 打开实验手札的分层蓝图，在生存模式搭好完整结构。巡检仪可定位缺口。也可在有权限的测试世界中试用 `/nucleolab demo onion_collider` 和 `/nucleolab demo juno_sphere`。
- 装置按扫描到的控制器、方向和结构版本定位。原有 9 座与新增 33 座均可在完整结构上显示外观。大型外壳是客户端绘制的演示部件，选择、碰撞和物料仍以结构方块为准。小型教学模型沿用桌面显示。
- 新园区由原版方块搭建的廊架、灯具、屋顶、铺地等构成，参加施工前的占位检查。请在空地试用 `/nucleolab nuclear_history_museum` 或 `/nucleolab frontier_spaceport`。独立建造的奥克洛展项和历史馆均在泉眼入口增加挡水半砖。已有园区不会自动重建。不要在旧基地上覆盖施工。
- 客户端配置 `nucleolab-client.toml` 中 `chamberEffects` 控制大装置演示，`effectDetail` 可选 1–3，`effectDistance` 可选 8–96 格。降低细节或距离可以减少绘制开销。无需安装光影包。

## 从仪器外形到像素模型

- 碰撞探测器把 [CMS 的筒形磁体与探测层](https://home.cern/science/experiments/cms/) 提炼为开口的同心端盖。光源参考 [ESRF 的储存环和光束线](https://www.esrf.fr/home/education/what-is-the-esrf/how-does-the-esrf-work.html)，用彩色环段和切向支线突出方向。
- [JUNO](https://english.ihep.cas.cn/nw/iitm/202606/t20260612_1161712.html) 的球形探测器在游戏中采用分段经线和金色阵列。[LIGO 干涉仪](https://www.ligo.caltech.edu/page/what-is-interferometer) 的两条垂直臂在俯视下可辨。早期石墨堆参考 [Argonne 的 CP-1 史料](https://www.anl.gov/article/chicago-pile-1-a-bold-nuclear-physics-experiment-with-enduring-impact)，以层叠砌块表现堆体。
- 保留按格施工的蓝图。外形比例、剖口、色彩和动画旨在帮助辨识装置。实验读数以游戏面板为准。历史馆使用砖木三跨屋架，工程馆使用后置行车，生物馆的双带纹饰为仪器留出正面视野。

## Existing worlds

Complete structures acquire their new fittings when loaded. Decorative meshes follow the matched axis and leave the structural recipe, collision and save data intact. Controls, inventory and experiment results remain on the server. Compact teaching models stay compact. Campus architecture uses ordinary blocks with real collision at newly built sites only. Use an empty site for a new campus. No shader pack or other mod is required.
