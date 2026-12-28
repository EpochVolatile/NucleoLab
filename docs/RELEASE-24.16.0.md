# 24.16.0 · 打开机房 / Inside the turbine hall

在已加载的平坦空地输入 `/nucleolab scale pwr_plant size` 查询净空，再去掉末尾的 `size` 建造。替换表内的设备名可参观另外十三种机组。沿入口向左走到彩色地线，先看打开展示的部件，绕过它可见检修中的转子，后方是机房。停机、运行和故障定位仍由原控制台负责。

## 比例与原型

1 格约 1 m，站立玩家高 1.8 格。尺寸对应表内指定的部件。游戏列为原有图纸的名义格数，包括半砖取整。弧形外饰、支架和新增展具另占空间，管束数量、螺旋间距和内部颜色均作示意。

| 设备 | 参照物与公开资料 | 游戏内观察点与取舍 |
|---|---|---|
| 压水堆 `pwr_plant` | [AP1000 §2](https://aris.iaea.org/api/DSR/Download?DSRRequestId=4#page=15) 容器芯段内径约 4.04 m，长约 12 m。两回路各有一台蒸汽发生器。 | 保留约 6 × 12 格筒身外廓。展台单独切开一段蒸汽发生器，露出回弯管束、上部筒节和环形支架。 |
| 沸水堆 `bwr_plant` | [英国 ONR 对 ABWR 的评估](https://www.onr.org.uk/media/nv3pdrmg/uk-abwr-gda-dac-assessment.pdf#page=21) 压力容器约 7.4 × 21 m。蒸汽由堆内引出。 | 7 × 21 格。保留顶部蒸汽空间。机房侧以双端水室和水平管束表现凝汽器。 |
| 实验熔盐堆 `msr_plant` | [ORNL-TM-728](https://moltensalt.org/references/static/downloads/pdf/ORNL-TM-0728.pdf#page=41) MSRE 容器约 5 × 8 ft，折合 1.52 × 2.44 m。 | 2 × 2.5 格。保留实验回路与空气散热排，补一台独立风轮剖面，不加发电机。 |
| 钠冷快堆 `sfr_plant` | [Superphénix 报告](https://clis-bure.fr/wp-content/uploads/2026/01/Rapport19-mai2025.pdf#page=87) 池体约 21 × 19 m。[IAEA 设备说明](https://www-pub.iaea.org/MTCD/Publications/PDF/te_1691_web.pdf#page=157) 列出四台主泵和八台中间换热器。 | 21 × 19 格。打开池顶，四座电机外壳和八组换热器端帽沿周边分列。前台直管束可近观。大型场站原有单列汽机仍为缩略展示。 |
| 重水堆 `phwr_plant` | [IAEA 对 CANDU 的说明](https://www-pub.iaea.org/MTCD/Publications/PDF/trs281-64392983.pdf#page=134) 水平容器含端部屏蔽约直径 8 m、长 6 m。 | 8 × 6 格。两端增设圆形检修框，前台展示端面的局部通道阵列。 |
| 高温气冷堆 `vhtr_plant` | [IAEA HTR-PM 表](https://www-pub.iaea.org/MTCD/Publications/PDF/PUB1944_web.pdf#page=105) 单容器内径 5.7 m，高 25 m。 | 两座外廓约 8 × 25 格的模块分别加弧顶，双螺旋管束展件汇入同一横架。机房起拱线最高，表现双模块共用汽机。 |
| 石墨通道堆 `rbmk_plant` | [RBMK-1000 表 6.2](https://www.osti.gov/servlets/purl/1086600.pdf#page=62) 堆芯等效直径约 11.8 m、高 7 m。 | 原堆芯为 11 × 7 格，外围结构另计。作业大厅屋顶升至通道上方，桥架和卷扬轮可从正面开口看见。 |
| 铅冷快堆 `lfr_plant` | [ENEA 公开的 ALFRED 方案](https://www.ricercasistemaelettrico.enea.it/archivio-documenti.html?catid=111&id=3590%3Araccolta-delle-lecture-del-workshop-tematico-lfr-gen-iv-stato-attuale-della-tecnologia-e-prospettive-di-sviluppo&task=download.send#page=39) 容器内径 8 m、高 10.7 m。顶盖支承主要组件。 | 图纸外廓约 10 × 11 格。展示厚盖分层、泵头和带散热筋的电机。数量位置为游戏布局。 |
| 气冷快堆 `gfr_plant` | [OECD/NEA 图 2](https://www.oecd.org/content/dam/oecd/en/publications/reports/2014/01/status-report-on-structural-materials-for-advanced-nuclear-systems_g1g3cc7f/9789264208551-en.pdf#page=17) ALLEGRO 概念图中容器约宽 3.2 m、高 12 m，换热器和循环机另列。[GIF 发电概念](https://www.gen-4.org/generation-iv-criteria-and-technologies/gas-cooled-fast-reactor-gfr) 采用间接联合循环。 | 原有 3 × 14 格布置比该图高，保留旧运行部件。前部回热器、气轮机剖面与风冷端属于发电路线示意，不能据此推断 ALLEGRO 建成配置。 |
| 超临界水堆 `scwr_plant` | [INL 概念方案](https://inldigitallibrary.inl.gov/content/uploads/50/2026/04/2699863.pdf#page=3) 容器外径 6.3 m、总高 12.4 m。 | 名义 6 × 12.5 格，外部直通立管单独架设。保留无独立蒸汽发生器的路线，增加两种透平剖面和跨管格栅平台。 |
| 船用堆 `naval_reactor` | [IAEA 民用 RITM-200](https://aris.iaea.org/Publications/SMR_Book_2020.pdf#page=67) 压力容器直径 3.4 m、高 7.5 m。 | 3 × 7.5 格。四道弧形舱肋、侧通道与短轴电机仅展示局部舱段，未复建整船、整条推进轴或军用设备。 |
| 镁诺克斯堆 `magnox_plant` | [Calder Hall 设备描述](https://www.sciencedirect.com/topics/engineering/reactor-refueling) 容器约 11.3 × 21.6 m。[英国退役资料](https://assets.publishing.service.gov.uk/media/5a7f19f0ed915d74e6228641/Magnox_reactor_dismantling_timing_and_sequencing_strategy__Gate_0_.pdf#page=64) 记录四座机组共十六台外置换热器。 | 11 × 21.5 格。补齐两列共四座外置锅炉的轮廓，用砖柱和暗色屋架区分历史机房。 |
| 小型模块堆 `smr_plant` | [NuScale 参数表](https://www.nuscalepower.com/hubfs/NPM-technical-specifications.pdf?hsLang=en#page=2) 外层容器最大直径 4.6 m，高 23.2 m。[多模块布置图](https://www.nuscalepower.com/hubfs/Website/Files/Technical%20Publications/can-nuclear-energy-and-renewables-be-friends.pdf#page=3) 示出共用水池。 | 5 × 23 格。原单机旁增设同高度半剖壳，底部可见螺旋管束。第二壳体仅供比较，不增加发电量。 |
| 历史生产堆 `production_reactor` | [美国国家公园管理局馆藏](https://www.nps.gov/articles/000/manhattan-project-science-at-hanford.htm) 石墨体约 10.97 × 10.97 × 8.53 m。 | 11 × 11 × 9 格。保留原砖墙及水路，正面补检修台和卷扬展件，无汽轮发电岛。 |

## 还原边界

[Arabelle 的 Hinkley Point C 机组说明](https://www.arabellesolutions.com/en/our-technology/Arabelle-HPC)给出的轴系长度约 70 m，包含高、中压模块和三组低压模块。它提供大型汽机的比例参照，不能套用到全部机组。现有独立场地和园区间距有限，游戏沿用 11–17 格运行轴系，另在检修区以接近人高的叶片表现局部轮级。四种转子按级径变化、外壳切口和轴承区分。冷却塔、管线、厂房和检修展件仍有简化。冷却方式取决于场址。

旧存档不自动改建。新增的剖面、舱肋和吊架属于展示层，碰撞和选取跟随方块形状。原机组故障、库存、热功率及发电逻辑保持不变。原有 `demo` 教学图纸继续可用。

The original operating layouts and repair coordinates remain intact. Build on a clear plot to see the new service bays. Component references, local cutaways and shortened turbine trains have different scales. The second SMR shell is a display, and the two historical heat-only exhibits have no generator.
