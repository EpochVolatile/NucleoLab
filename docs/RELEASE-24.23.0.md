# 24.23.0 · 从堆顶走到机房 / From vessel to machine hall

用 `/nucleolab demo <id>` 建造下表中的教学机组。站在控制器前，沿上部管线找到汽机、检修台或散热端。观察筒、转子和风机剖面没有第二份库存或发电量。站立玩家高 1.8 格，操作区以一格约一米为参照。堆体、冷却塔和机房按课堂场地取舍。表中列出参考对象的尺寸，堆芯、容器内径、外壳和建筑各自有不同边界。

Build a classroom unit with `/nucleolab demo <id>`. Trace the overhead pipes from the original control face. Service exhibits have no output or inventory. The player stands 1.8 blocks tall. Dimensions below describe real reference objects. The classroom keeps its compact scanner grid and working routes. For the separate large exhibits see [the scale gallery](RELEASE-24.16.0.md).

| 入口 / ID | 参照物 / Reference | 观察位置 / What to look for |
| --- | --- | --- |
| 压水堆 `pwr_plant` | [AP1000](https://aris.iaea.org/api/DSR/Download?DSRRequestId=4#page=15) 芯段内径 4.039 m，容器长约 12 m | 蓝色二次侧横管越过检修台，白色穹顶与侧置发生器分开，汽机罩逐段抬高。<br>Blue secondary headers flank the dome. The generator bay has stepped roof ribs. |
| 沸水堆 `bwr_plant` | [UK ABWR](https://www.onr.org.uk/media/rpxlxefv/uk-abwr-step-3-summary-report.pdf#page=9) 容器直径 7.4 m，高约 21 m | 高位引出管转向低矮宽顶汽机房，蓝色双支管接水室一侧。<br>High steam lines lead towards a low, wide turbine shed and twin water headers. |
| 熔盐堆 `msr_plant` | [MSRE](https://moltensalt.org/references/static/downloads/pdf/ORNL-TM-0728.pdf#page=41) 实验容器直径 5 ft，高 8 ft，约 1.52 × 2.44 m | 沿高台侧管找到双风扇和翅片。实验堆以风冷为参照，教学版另保留原发电示例。<br>Twin fans show the experimental heat sink. The existing classroom turbine remains a separate game example. |
| 钠冷快堆 `sfr_plant` | [Superphénix](https://clis-bure.fr/wp-content/uploads/2026/01/Rapport19-mai2025.pdf#page=87) 主容器直径 21 m，高 19 m | 低池盖上交错排列四个驱动头和八个换热位置，黄色支路通往独立检修棚。<br>Four drives alternate with eight exchanger positions. Yellow branches mark the intermediate bay. |
| 重水堆 `phwr_plant` | [CANDU](https://www-pub.iaea.org/MTCD/Publications/PDF/trs281-64392983.pdf#page=134) 含端屏的筒体约直径 8 m、长 6 m | 从左侧对准圆形端屏看水平通道，双轨沿筒轴延伸。游戏判定仍用竖向方格壳。<br>The end shield and service rails show the horizontal axis. The scanner still uses its vertical grid. |
| 高温气冷堆 `vhtr_plant` | [HTR-PM](https://www-pub.iaea.org/MTCD/Publications/PDF/PUB1944_web.pdf#page=105) 双模块，单台容器内径 5.7 m，高 25 m | 双筒顶部以连廊相接，第二筒开窗展示放大的石墨球，另一侧留独立换热管束。<br>Two tall modules share an upper bridge. The second shows enlarged graphite pebbles beside a separate tube bundle. |
| 石墨通道堆 `rbmk_plant` | [RBMK](https://pub.iaea.org/MTCD/publications/PDF/Pub913e_web.pdf#page=16) 堆芯等效直径 11.8 m，高 7 m | 黄色桁架跨越通道阵列，侧厅用三段红砖锯齿顶。<br>A yellow crane spans the channel array. Three sawtooth bays line the brick hall. |
| 铅冷快堆 `lfr_plant` | [ALFRED](https://www.ricercasistemaelettrico.enea.it/archivio-documenti.html?catid=111&id=3590%3Araccolta-delle-lecture-del-workshop-tematico-lfr-gen-iv-stato-attuale-della-tecnologia-e-prospettive-di-sviluppo&task=download.send#page=39) 概念容器内径 8 m，高 10.7 m | 深筒周边布置散热筋，青铜色阶梯盖上伸出带鳍片的驱动头。<br>Vertical ribs and finned drive caps emphasise a deep pool and stepped lid. |
| 气冷快堆 `gfr_plant` | [ALLEGRO](https://www.oecd.org/content/dam/oecd/en/publications/reports/2014/01/status-report-on-structural-materials-for-advanced-nuclear-systems_g1g3cc7f/9789264208551-en.pdf#page=17) 概念图容器约宽 3.2 m、高 12 m | 拱形风道跨越回热器，两段机棚高低错开。发电段取自游戏的气冷快堆情景。<br>An arched gas path frames the recuperator. The two-level power hall belongs to the game scenario. |
| 超临界水堆 `scwr_plant` | [US SCWR](https://inldigitallibrary.inl.gov/content/uploads/50/2026/04/2699863.pdf#page=3) 概念容器外径 6.3 m，总高 12.4 m | 橙色直通立管通往分段透平罩。检修台并排展示两种转子。<br>Orange risers feed split turbine hoods. The two exposed rotors are service cutaways. |
| 船用堆 `naval_reactor` | [RITM-200](https://aris.iaea.org/Publications/SMR_Book_2020.pdf#page=67) 民用船堆容器直径 3.4 m，高 7.5 m | 沿船舱弧肋看短轴和侧甲板，舱外另放传动件。<br>Hull ribs frame a short shaft, side deck and external drive exhibit. |
| 镁诺克斯堆 `magnox_plant` | [Calder Hall](https://www.chilton-computing.org.uk/ChiltonCatalog/1988.calder-hall/1988.calder-hall.pdf#page=8) 容器直径约 11.3 m、高 21.5 m，每堆四台换热器 | 四台外置锅炉开窗展示管排，暗色总管架于红砖柱上。<br>Four external boilers show exposed tubes under a header on brick piers. |
| 小型模块堆 `smr_plant` | [NuScale](https://www.nuscalepower.com/hubfs/NPM-technical-specifications.pdf?hsLang=en#page=2) 外部容器最大直径 4.6 m，高 23.2 m | 后排对照筒取约 4.6 格外径，连顶约 23 格。四分之一开口露出盘管，前排为原运行单元。<br>The rear cutaway shows helical tubes within a roughly 4.6 by 23 block envelope. Operate the front unit. |
| 历史生产堆 `production_reactor` | [Hanford B](https://www.nps.gov/articles/000/manhattan-project-science-at-hanford.htm) 石墨块阵列 10.97 × 10.97 × 8.53 m | 砖墙带窗，后部设卷扬和阶梯看台。原游戏沿用快堆分类，此处仅借用历史展馆轮廓。<br>A windowed brick hall, hoist and stepped gallery evoke a historic building. The legacy fast-reactor classification is fictional. |

前十台原运行壳宽 7 格、高 11 格。船用堆、镁诺克斯堆、小型模块堆、历史生产堆依次为 5×7、9×13、5×13、9×11。外罩、操作层及展件另计。MSRE 的实验用途和 ALLEGRO 的研发性质不能从游戏里的并网机组反推。高温气冷堆的连廊、盘管螺距、管道走向、砖墙和吊车均为辨识与通行设计。

The first ten working grids span 7 × 11 blocks in width and height. The last four span 5 × 7, 9 × 13, 5 × 13 and 9 × 11 respectively. These sizes exclude architectural shells and exhibits. MSRE and ALLEGRO are experimental references. Bridges, tube pitch, visible routing, brickwork and lifting frames are illustrative.

## 两条参观路线 / Two walks

- `/nucleolab gif_park` 左侧依次看双筒、风冷器和低池盖，右侧看铅冷厚盖、气冷拱管和直通立管。六个原台架保留 5×7 运行壳，后方剖面不生成额外透平。 / From the entrance, follow twin stacks, the air cooler and sodium pool on the left. Compare the lead lid, gas arches and straight risers on the right. All six rigs retain their original 5 × 7 grids.
- `/nucleolab ic_campus` 向前依次经过补给箱和操作台。面向堆体时，左、中、右对应投票保护、驱动控制、集中监视。点击柜体打开原菜单，柜段缺失、转向错误或台位不符时从原台面操作。柜面图案表示通道分区，实时值以菜单为准。 / Walk past the supplies to the voting, drive and supervisory desks, left to right. Each complete cabinet opens the original menu with live data. With a missing, rotated or mismatched panel use the original desk.

原世界不会自动施工。旧存档上的运行部件、信号绑定与库存沿用原数据。新版外形在空地新建时出现。 / Existing worlds are left in place. The new drawings apply to new builds only.
