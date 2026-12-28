# 24.24.0 · 双列机房与安全壳 / Turbine halls and containment

用 `/nucleolab scale <id>` 建造。面向主控台，从左侧检修道走向冷端，再绕到后面的汽机厅。入口的第一块牌标出游戏容器外廓，第二块牌标出模型轴系跨度。每格约一米，站立玩家高 1.8 格。表中长度按进汽端至发电机端的占地格数计，含端盖。实际机组的轴长、厂房长度与容器尺寸各有不同边界。

Build with `/nucleolab scale <id>`. Follow the left service aisle to the cooling equipment, then walk around to the machine hall. The first plate gives the model envelope. The second gives the in-game train span including end covers. One block represents about one metre. The standing player is 1.8 blocks tall. The spans below fit the game plots. They are not surveyed shaft lengths.

| 机组 / ID | 公开原型与测量边界 / Reference | 旧 → 新轴系格数 / Blocks | 观察点 / Details |
| --- | --- | --- | --- |
| 压水堆 `pwr_plant` | [AP1000](https://aris.iaea.org/api/DSR/Download?DSRRequestId=4#page=15) 芯段内径 4.039 m，容器长约 12 m | 15 → 37 | 双拱跨、两组分离器剖面和三段凝汽器 / Twin vaults, separator sections and three exhaust bays |
| 沸水堆 `bwr_plant` | [UK ABWR](https://www.onr.org.uk/media/rpxlxefv/uk-abwr-step-3-summary-report.pdf#page=9) 容器直径 7.4 m，高约 21 m | 16 → 38 | 上部蒸汽管、通风天窗和进水廊 / Raised steam lines, roof monitors and intake gallery |
| 熔盐堆 `msr_plant` | [MSRE](https://moltensalt.org/references/static/downloads/pdf/ORNL-TM-0728.pdf#page=41) 实验容器直径 5 ft，高 8 ft，约 1.52 × 2.44 m | — | 实验堆保留散热终端 / Heat rejection only |
| 钠冷快堆 `sfr_plant` | [Superphénix](https://clis-bure.fr/wp-content/uploads/2026/01/Rapport19-mai2025.pdf#page=87) 主容器直径 21 m，高 19 m | 17 → 2 × 53 | 跨列管桥、双拱和独立副轴检查 / Twin arches and a monitored second rotor |
| 重水堆 `phwr_plant` | [CANDU](https://www-pub.iaea.org/MTCD/Publications/PDF/trs281-64392983.pdf#page=134) 含端屏的筒体约直径 8 m、长 6 m | 16 → 37 | 端屏外的两条检修带与横梁 / Transverse service strips and overhead beams |
| 高温气冷堆 `vhtr_plant` | [HTR-PM](https://www-pub.iaea.org/MTCD/Publications/PDF/PUB1944_web.pdf#page=105) 双模块，单台容器内径 5.7 m，高 25 m | 14 → 42 | 两座模块跨管汇至一台汽机 / Paired modules feeding one train |
| 石墨通道堆 `rbmk_plant` | [RBMK](https://pub.iaea.org/MTCD/publications/PDF/Pub913e_web.pdf#page=16) 堆芯等效直径 11.8 m，高 7 m | 17 → 38 | 高窗、桁架与凝汽器组 / Clerestories and condenser sections |
| 铅冷快堆 `lfr_plant` | [ALFRED](https://www.ricercasistemaelettrico.enea.it/archivio-documenti.html?catid=111&id=3590%3Araccolta-delle-lecture-del-workshop-tematico-lfr-gen-iv-stato-attuale-della-tecnologia-e-prospettive-di-sviluppo&task=download.send#page=39) 概念容器内径 8 m，高 10.7 m | 14 → 30 | 分层厚盖剖面和并列风冷单元 / Segmented lid section and paired coolers |
| 气冷快堆 `gfr_plant` | [ALLEGRO](https://www.oecd.org/content/dam/oecd/en/publications/reports/2014/01/status-report-on-structural-materials-for-advanced-nuclear-systems_g1g3cc7f/9789264208551-en.pdf#page=17) 概念图容器约宽 3.2 m、高 12 m | 13 → 21 | 3 × 12 格容器，后方动力段为游戏扩展 / 3 × 12 vessel with an illustrative power extension |
| 超临界水堆 `scwr_plant` | [US SCWR](https://inldigitallibrary.inl.gov/content/uploads/50/2026/04/2699863.pdf#page=3) 概念容器外径 6.3 m，总高 12.4 m | 17 → 37 | 斜顶直通段、架空检修梁，无独立蒸汽发生器 / Raked roof and a once-through route |
| 船用堆 `naval_reactor` | [RITM-200](https://aris.iaea.org/Publications/SMR_Book_2020.pdf#page=67) 民用船堆容器直径 3.4 m，高 7.5 m | 11 | 保留短舱 / Compact shipboard unit retained |
| 镁诺克斯堆 `magnox_plant` | [Calder Hall](https://www.chilton-computing.org.uk/ChiltonCatalog/1988.calder-hall/1988.calder-hall.pdf#page=8) 容器直径约 11.3 m、高 21.5 m，每堆四台换热器 | 14 → 35 | 砖拱跨度和深色连桥 / Brick vaults and a dark link bridge |
| 小型模块堆 `smr_plant` | [NuScale](https://www.nuscalepower.com/hubfs/NPM-technical-specifications.pdf?hsLang=en#page=2) 外部容器最大直径 4.6 m，高 23.2 m | 12 → 22 | 单机运行，副壳作对照 / One active module with a display shell |
| 历史生产堆 `production_reactor` | [Hanford B](https://www.nps.gov/articles/000/manhattan-project-science-at-hanford.htm) 石墨块阵列 10.97 × 10.97 × 8.53 m | — | 保留原散热路线 / Heat rejection only |

## 比例与取舍 / Scale

- [三门和海阳 AP1000 汽机厂房](https://www.mhi.com/technology/review/sites/g/files/jwhtju2326/files/tr/pdf/e574/e574080.pdf#page=3)约 117 × 50 m。现有地块容不下整座建筑，取[三段低压排汽区](https://aris.iaea.org/api/DSR/Download?DSRRequestId=4#page=21)作为辨认重点。压水堆 6 × 12 格包含外层，4.039 m 对应芯段内径。[ABWR](https://nuclear.gepower.com/content/dam/gepower-nuclear/global/en_US/documents/ABWR%20General%20Description%20Book.pdf#page=109)参考串列六排汽结构。冷却塔和进水口服务于教学演示，厂房、吊架、管桥和平台按地块调整。
- [Superphénix](https://clis-bure.fr/wp-content/uploads/2026/01/Rapport19-mai2025.pdf#page=87)有两组汽轮发电机。两列均参与结构检查，共用原发电计算、控制器及一个电力出口。副列缺件也会停机。ALLEGRO 取概念图容器轮廓，原游戏发电回路独立标为设想。
- [AP1000 钢制安全壳](https://aris.iaea.org/api/DSR/Download?DSRRequestId=4#page=21)直径约 39.62 m，总高约 65.63 m，模型主体 40 × 66 格。参考[上下两层 4.9 m 设备舱门](https://aris.iaea.org/api/DSR/Download?DSRRequestId=4#page=22)，把两座圆门移到剖开侧，便于从地面和上层分别观察。楼梯、观察台及贯穿件位置为参观布置。`/nucleolab demo containment_dome` 是缩小课堂剖面。

The AP1000 building reference measures about 117 × 50 m. Only selected bays fit the plot. Boiler, condenser, cooling and crane details illustrate distinct routes. Both Superphénix rows share a single FE calculation and outlet. ALLEGRO supplies the vessel outline only. The 40 × 66 containment keeps the inner dome cut open for two equipment hatches, with stairs and galleries placed for visitors. The classroom dome is smaller.

## 操作 / Operation

`/nucleolab gif_park full` 中六台远程控制器连接各自的装置。用 `/nucleolab ic_campus full` 进入仪控园，投票、驱动与监视三块上屏分别打开下方仪器的菜单。先在左侧中子厅完成一次测量，再返回两座探测台读取同一束场。右侧安全壳可以单独演练。停机后按控制器给出的坐标补件，再按启动。旧存档原位保留短轴、原电口、联锁和仪表。新建整站才会采用新版形体。

The six dispatch desks in the full generation IV park address their own plants. In the full instrumentation campus, use the three tall panels to access voting, drive and monitoring menus. Measure in the neutron hall before reading the two benches. Run the containment drill in the opposite wing. Repair the indicated position, then restart manually. Existing short trains retain their own layouts, controls and energy ports.
