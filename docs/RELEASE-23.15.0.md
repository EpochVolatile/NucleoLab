# 23.15.0 · 圆厅与弧廊导览 / Campus guide

在已加载的空地面向园区纵深，用 `/nucleolab scale <园区名> size` 看占地，再用 `/nucleolab <园区名> full` 施工。使用有建造权限的角色，留出两侧机房和身后入口。若提示受阻，先核对坐标和区块加载情况。旧世界载入时保持原状，原有无后缀园区指令仍可用。需要新外观时请选择新的空地。

Use `/nucleolab scale <id> size` to check space, then `/nucleolab <id> full` on a new plot. Leave room on both sides and behind the entrance. Saved halls retain their original structures. The new roof and jacket pieces are separate from the instruments' maintenance drawings.

| 园区 ID | 走访路线 |
|---|---|
| metrology_institute | 从 X、γ 筒拱校准厅之间进入，经过金色圆顶到两排基准舱。两翼有中子大厅和散射装置。 |
| fusion_park | 沿铜色拱圈进入双列磁体廊，中央圆厅看六台装置。 |
| gif_park | 从上下两排机组回到六向调度厅，核对主控读数。 |
| ic_campus | 从弧幕控制室看机组，经入口横廊到蓝灰大拱顶中子厅。 |
| classroom | 七站教学路线沿分色拱廊展开，中央是铜边采光井。 |
| quantum_nuclear_lab | 紫色三瓣厅连接潘宁阱、吴实验和反氢塔。 |
| precision_frontier_wing | 蓝灰透镜顶旁有小角散射、超冷中子与 μ 子环。 |
| quantum_bio_wing | 绿色扇面拱廊通向磁共振、放射生物、核钟。 |
| nuclear_history_museum | 砖石拱顶下分路看奥克洛、AMS 和芝加哥一号堆。 |
| nobel_hall | 金白双层圆顶连接水切伦科夫罐、气泡室和引力塔。 |
| engineering_frontier_hall | 深灰交叉拱屋面，橙色横廊接工程实验工位。 |
| advanced_lab | 青色阶梯采光井与分室谱仪展厅。 |
| detector_park | 蓝色鞍形入口接多座圆形展厅。 |
| nuclear_medicine_center | 青白双拱接临床机孔、扫描床和旋转机架。 |
| accelerator_isotope_center | 琥珀色扇面拱顶向加速器与同位素工位展开。 |
| megascience_park | 环拱入口外侧可见上海光源双环、散裂靶站和 JUNO。 |
| nuclear_city | 钢蓝鞍顶与高处安全壳弧肋隔廊相对。 |
| frontier_spaceport | 白色交叉拱与赤色纵轴连接两侧推进装置。 |
| applied_nuclear_park | 黄黑阶梯顶，侧厅保留 γ 屏蔽迷宫。 |
| centennial_pavilion | 红色三瓣厅分向缪子成像和氚工位。 |
| cosmos_antimatter_dome | 紫色环轨和大跨度双拱围合透光穹顶。 |
| grand_20_sanctuary | 深蓝玻璃与金色鼓座叠成两层圆厅。 |
| civilization_pavilion | 砂岩与氧化铜色椭圆顶，侧廊通向重水、淡化和聚变装置。 |

七站园区用 `/nucleolab classroom full size` 预览，再执行 `/nucleolab classroom full`。原来的 `/nucleolab scale classroom` 与对应的 `size` 包含两侧附馆，范围较大。

For the seven-station court, preview with `/nucleolab classroom full size`. The earlier `/nucleolab scale classroom` command and its preview include both annexes.

## 单体入口 / Standalone builds

* 计量院也可用 `/nucleolab scale metrology_institute` 或 `/nucleolab metrology_campus full`。旧 `/nucleolab metrology_institute` 保留教学版。
* 聚变单体用 `/nucleolab demo iter_tokamak` 等。仿星器使用现有 `stellarator_w7x`，两条反向绕带和倾斜线圈表现非平面绕组。没有另设 LHD 控制器。详见[聚变园操作](RELEASE-23.11.0.md)。
* 机组用 `/nucleolab scale pwr_plant` 等。压水堆保留蒸汽发生器，超临界水堆使用开放式立管框架。仅有相应辅机的路线建相应护罩。详见[机组与仪控](RELEASE-23.12.0.md)。
* 用 `/nucleolab scale <id>` 单独建造以下展厅。大环与束线分别为 `ssrf_ring`、`muon_g2_ring`、`linac_ring`。球面与筒体分别为 `juno_sphere`、`super_k_tank`、`containment_dome`。其余为 `metrology_hall`、`gamma_bunker`、`cp1_pile`、`oklo_reactor`、`ams_facility`、`bubble_chamber`。
* 设备外壳沿方块网格分段。直线轨道、机柜、屏蔽迷宫和检修空间保留。操作步骤沿用[临床与科研](RELEASE-23.13.0.md)和[精密实验室](RELEASE-23.14.0.md)。

The institute also accepts `/nucleolab metrology_campus full`. Use `demo` for individual fusion exhibits and `scale` for individual power plants and the twelve listed halls. The non-planar coil display uses the existing W7-X route. LHD has no separate simulation. The buildings illustrate game mechanisms and do not specify real facilities.
