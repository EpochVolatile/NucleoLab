# 24.30.0 · 站在仪器旁看尺度 / Scale at the workbench

## 先找操作面

走到铜色底座或仪器旁的剖件前，主手空着或拿蓝图巡检仪右击。聊天栏会给出原件尺寸、模型中能数的格子或刻度，以及哪些部分经过放大。对准控制台仍然打开设备。1 格按 1 m 理解，1 个模型像素约为 6.25 cm，站立玩家高约 1.8 格。场地外墙、支架和操作面会给玩家留出空间。不要从建筑总高反推内部样品的尺寸。

- `/nucleolab classroom` 和 `/nucleolab classroom full` 保留七站路线。找出池堆换热管、回旋机的两个 D 形电极、散射台接收屏、教学托卡马克和对撞点。中庭尾部的第六处说明指向两翼版。
- `/nucleolab scale classroom` 的中庭另有一台井型活度计。在同位素台旁找到“先核验再转运”标牌。先在井型台测量，等样品通过核验，再将同一份氟-18 样品移到 PET/CT 并开始扫描。另一侧先开直线注入器，再开环。两名玩家可以分工。旧教室不会被强行加装仪器，可使用原有计量院核验的样品。
- `/nucleolab scale <名称>` 和 `/nucleolab demo <名称>` 的入口共用名称时，前者给出较大的场地，后者保留课堂占地。下面九项都有这两种入口。巡检仪报告的是当前装置需要的部件。取走单独的尺寸参照件不影响主机。构成实际观测面的望远镜或教学磁阱缺件时，需要修复并复位。

### 两翼课堂的测量顺序

井型台在点击实测之前只显示模型预估，取得带核验记录的样品后才显示通过。氟-18 说明核素种类。[氟代脱氧葡萄糖](https://www.cancer.gov/publications/dictionaries/cancer-drug/def/fludeoxyglucose-f-18)和[氟化钠](https://www.cancer.gov/publications/dictionaries/cancer-drug/def/sodium-fluoride-f-18)都可含氟-18。课堂直接核验的样品只标 F-18，原有热室产出的 FDG 保留化合物名。PET/CT 显示核素、批号、模拟活度和经历的游戏时间。更换晶体或取出样品后，切片回到预览。

符合探测对应正电子与电子湮灭产生的光子对。灵敏度与探测器和设置有关，手札与面板不再给出适用于所有仪器的固定倍数。参见 [IAEA 的符合探测说明](https://www-pub.iaea.org/MTCD/Publications/PDF/P1861_web.pdf#page=49)和[灵敏度比较](https://www-pub.iaea.org/MTCD/Publications/PDF/p15002-PUB2065_web.pdf#page=80)。

## 从仪器走向样品

| 名称 | 对照方法与资料 |
|---|---|
| `alpha_g_tower` | [CERN EP 的 ALPHA-g 竖井](https://ep-news.web.cern.ch/alpha-experiment-cern-observes-influence-gravity-antimatter/)约 3 m，[探测筒](https://science.ubc.ca/news/does-antimatter-fall-or-down-physicists-observe-first-gravitational-free-fall-antimatter)长 2.5 m。[Nature 论文中的释放区](https://pure.au.dk/ws/portalfiles/portal/418453790/s41586-023-06527-1.pdf#page=3)长 25.6 cm，内径约 4.4 cm。用 4 像素表示两端间距，塔架放大。 |
| `bubble_chamber` | [CERN BEBC 档案](https://archives.web.cern.ch/CERN_archive/guide/experimental_physics/SPS/isabebc/)的容器直径 3.7 m、高 4 m。对照 4 格立尺与放大的观察窗、摄影头。 |
| `muography_telescope` | [野外望远镜三层探测面](https://doi.org/10.1093/gji/ggad269)各为 80 × 80 cm，相邻面相距 60 cm。约 13 像素见方、沿轴间隔 10 像素。用疏密条纹区分中层和外层。倾角、瞄具与底盘为示意。 |
| `oklo_reactor` | [SKB 报告中的透镜状剖面](https://www.skb.com/publication/12500/TR96-07_OCR.pdf#page=15)可宽约 10 m、厚约 10–50 cm。只展示一段露头，近侧用 2–8 像素表示厚度。`demo oklo_ruins` 也有层厚参照。 |
| `penning_trap` | [PENTATRAP 仪器图](https://pure.mpg.de/rest/items/item_3603648_2/component/file_3603649/content?download=true#page=35)给出的电极塔长 120.605 mm。夹具里的小件约 2 像素，旁边五段剖面放大。 |
| `radiobiology_lab` | 按[Columbia RARAF 回顾](https://pmc.ncbi.nlm.nih.gov/articles/PMC5525045/)中的 3 mm 样品圆片做约 125 倍展示。从十字滑台看物镜，圆片直径与束斑宽度是不同的量。 |
| `th229_nuclear_clock` | [JILA 论文](https://jila.colorado.edu/sites/default/files/2024-09/Th%20nuclear%20clock%202024-Nature.pdf#page=3)中的晶体约 1.8 × 0.7 × 1.4 mm，光斑直径约 0.2 mm。晶体长边放大约 350 倍，沿折叠光路寻找频梳端。 |
| `ucn_bottle` | [Caltech 对 UCNτ 的研究](https://thesis.library.caltech.edu/14347/4/Eric_Fries_thesis.pdf#page=47)描述了两段不同曲率的半环面。碗底到口沿约 50 cm，用 8 像素表示。探头和磁片放大。入口对照碗位于通道右侧。 |
| `wu_cryostat` | [吴等人原文](https://www.nssp.uni-saarland.de/lehre/Vorlesung/Kernphysik_SS19/History/Papers/Wu.pdf#page=1)和[NBS 照片](https://nvlpubs.nist.gov/nistpubs/Legacy/MP/nbsmiscellaneouspub223.pdf#page=30)用于辨认约 1.22 m 的导光管、低温吊架与侧向计数器。冷端约 2 cm 的间隔放大。 |

## 聚变装置的局部剖面

五台主机保留 [24.19.0](RELEASE-24.19.0.md) 与 [24.20.0](RELEASE-24.20.0.md) 的整机图纸。独立场地的参考件用于观察内部层次。线圈接头、护套、底脚与操作空间没有完整制造图。

| `/nucleolab scale` 后接 | 操作与资料 |
|---|---|
| `east_tokamak` | [EAST 冷屏](https://www.sciencedirect.com/science/article/abs/pii/S0920379619300924)外层直径 7 m、高 5.6 m，内层直径 6 m、高 3.3 m。找侧面的嵌套开口。 |
| `jtext_tokamak` | 沿铜色引线找两个回磁柱。[J-TEXT 重建报告](https://www-pub.iaea.org/mtcd/meetings/pdfplus/2010/cn180/cn180_papers/ov_p-8.pdf#page=2)描述铁芯和线圈，[装置参数](https://iopscience.iop.org/article/10.1088/1741-4326/ae4fde)中的等离子体大半径为 1.05 m。 |
| `magnetic_mirror` | [GDT 镜喉间距](https://vant.kipt.kharkov.ua/ARTICLE/VANT_2005_1/article_2005_1_8.pdf#page=3)约 7 m。对照[2006 年同轴电极实验](https://info.fusion.ciemat.es/OCS/EPS2006/pdf/P1_175.pdf#page=1)和[2019 年西端实验图](https://info.fusion.ciemat.es/OCS/EPS2019PAP/pdf/P4.1069.pdf#page=2)，两端代表不同年代的配置。 |
| `spherical_tokamak` | [MAST 真空室](https://scientific-publications.ukaea.uk/wp-content/uploads/Published/RSIVOL72p421.pdf#page=2)直径约 4 m、高约 4.38 m。沿下部找[升级](https://scientific-publications.ukaea.uk/wp-content/uploads/Preprints/CCFE-PR1722.pdf#page=2)后的 [Super-X 排热路径](https://scientific-publications.ukaea.uk/wp-content/uploads/Harrison_2024_Plasma_Phys._Control._Fusion_66_065019-1.pdf#page=3)。 |
| `stellarator_w7x` | 按[IPP 的整机轮廓](https://www.ipp.mpg.de/3766317/W7X_en.pdf#page=2)看五重周期。[W7-X 接管与线圈](https://www.sciencedirect.com/science/article/pii/S0920379611004959)中共有 254 个端口、50 个非平面线圈和 20 个平面线圈。剖件只展示一类接管。 |

## 七座展厅

每行以 `/nucleolab` 开头。紧凑展位采用课堂图，保留原控制器、材料和存档中的布局。

| 入口 | 观察点 |
|---|---|
| `centennial_pavilion` | 左侧沿三层接收面看向瞄具。右侧塔身外圈留检修梯和夹套观察位。 |
| `engineering_frontier_hall` | 回旋机、分格熔盐观察窗与偏滤器并列。 |
| `nobel_hall` | 气泡室摄影头、[超级神冈探测器](https://www-sk.icrr.u-tokyo.ac.jp/en/sk/about/detector/)的池底和侧壁探头、红移塔两个高度标记。原水箱直径 39.3 m、高 41.4 m。这里取局部剖面。 |
| `nuclear_history_museum` | 从左到右看矿层露头、石墨堆台阶和水平串列筒。 |
| `precision_frontier_wing` | 从侧面看小角散射样架，俯看非对称磁阱，再绕向 μ 子环。 |
| `quantum_bio_wing` | 在微束物镜和核钟折叠光路旁比较两个不同的放大倍数。 |
| `quantum_nuclear_lab` | 对照电极夹具、冷端与导光管，中间保留结合能台。 |

## 课堂与野外

- `demo breeding_dome` 用样架、栽培行和育种舱区分尺度。[IAEA 温室规划](https://www.iaea.org/sites/default/files/renual-equipment-requirements-may-2017.pdf#page=3)给出 300 m² 的参考面积，课堂穹顶更小。
- `demo field_dome` 参照[英国气象局的百叶箱](https://weather.metoffice.gov.uk/guides/observations/how-we-measure-temperature)，红色测温点离台面 1.25 m。同位素采样口独立，风杆缩短。`demo muon_dome` 采用三层倾斜望远镜。
- `demo cloud_chamber` 参照[PHYWE 的 45 cm 观察板](https://pro-lehrsysteme.ch/assets/0904693e.pdf.pdf#page=2)。径迹与线圈放大。`demo shielding_lab` 的三种校准源台座也作教学放大。
- `demo tokamak` 保留 5 × 3 × 5 课堂机。[ITER 设备说明](https://www.iter.org/components?id=1)给出的等离子体大半径为 6.2 m。可到 `scale iter_tokamak` 对照。

## English field notes

Use an empty main hand or the blueprint inspector on a scale piece. Chat identifies the original measurement and what is enlarged. A freestanding cutaway can be removed without tripping a console. The three tracking planes and classroom neutron bottle are working assemblies. Replace a missing part and reset the console. Existing buildings retain their original repair plans.

In `/nucleolab scale classroom`, measure the supplied F-18 sample in the well chamber. Take the verified sample to the PET/CT console. On the opposite wing start the linac injector before starting the ring. Previously built classrooms can use a verified sample from the metrology institute. Both compact seven-station routes keep their existing floor plans. The well reports a model preview until it verifies the batch. The isotope label F-18 alone does not identify the compound as FDG. Changing the crystal or removing the tracer clears the scan. All readings are classroom simulations.
