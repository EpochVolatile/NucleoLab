# 24.17.0 · 教学厅剖面 / Classroom cutaways

在平地输入 `/nucleolab demo mri_3t_suite`，站在控制台一侧看床板和孔径。替换下表的标识可参观其余展品。需要大型场站时，使用原有的 `/nucleolab scale <id> size` 查看所需空间。旧场景保留原状，请另选空地生成新版。

## 尺寸依据和取舍

站立玩家高 1.8 格，视线高 1.62 格，按一格一米比较。下表分开列出公开资料中的部件尺寸与游戏剖面。优先让能放进教室的仪器贴近真人尺度。微小试样需要放大，大型厂房需缩短，颜色和运动速度用于教学。七座演示机组保留 7 × 11 × 7 格的工作区，外壳和检修台另外占地。参考容器、堆芯与游戏外壳的尺寸不可直接等同。检修台展示单个部件，控制台仍连接原有机组。

| 演示 | 公开依据 | 本次建模 |
|---|---|---|
| 气泡室 `bubble_chamber` | [CERN BEBC](https://archives.web.cern.ch/CERN_archive/guide/experimental_physics/SPS/isabebc/) 容器约 Ø3.7 × 4 m | 圆筒和双摄影头，支架位于两侧，正面打开。 |
| 潘宁阱 `penning_trap` | [PENTATRAP](https://pure.mpg.de/rest/items/item_3603648_2/component/file_3603649/content?download=true#page=35) 电极塔高 120.605 mm | 层叠环电极放大展示，外围架与低温组件分开。 |
| 吴实验 `wu_cryostat` | [Wu 等原论文](https://www.nssp.uni-saarland.de/lehre/Vorlesung/Kernphysik_SS19/History/Papers/Wu.pdf#page=1) 约 4 ft（1.22 m）导光管 | 杜瓦、长颈、悬架分层，导光段放大，参考 [NBS 照片](https://nvlpubs.nist.gov/nistpubs/Legacy/MP/nbsmiscellaneouspub223.pdf#page=30)。 |
| 同位素电源试验舱 `mmrtg_chamber` | [NASA MMRTG](https://science.nasa.gov/wp-content/uploads/2024/02/mmrtg-factsheet-updated-5-18-20-1.pdf?emrc=668dc462d0809#page=2) 翅片跨度约 0.64 m，高约 0.66 m | 实物尺度附近的电源移到舱外，便于观察径向散热片。卧式环境舱为示意。 |
| 奥克洛 `oklo_reactor` | [SKB](https://www.skb.com/publication/12500/TR96-07_OCR.pdf#page=15) 矿层透镜体横向约 10 m，厚约 10–50 cm | 九格宽阶梯露头、泉眼与薄层剖面，倾角示意。 |
| 太阳中微子 `solar_core_lab` | [Borexino](https://agenda.infn.it/event/1876/contributions/37837/attachments/26234/29999/7-Suvorov.pdf#page=8) 直径 8.5、11.5、13.7 m | 按直径比例缩到约 2.7、3.8、4.5 格。正面切开同心球壳，外壁点阵示意光电探测器。 |
| 医用回旋机 `medical_cyclotron` | [GE PETtrace 800](https://www.gehealthcare.com/-/jssmedia/feature/gehc/products/cyclotrons/pt800-cyclotron-system-data-sheet-rev6.pdf?rev=-1#page=3) 磁体约 1.20 × 1.33 × 1.91 m | 磁体约 19 × 21 × 31 像素，突出接口另计。保留竖直磁极分界。 |
| 偏滤器 `divertor_testbed` | [ITER](https://indico.iter.org/event/35/attachments/309/514/1.1_Technical_-_HCF_overview.pdf#page=11) 盒体约 3.5 × 2.3 × 0.8 m | 每台约 3.5 × 2.31 × 0.75 格。错开三组剖面展示靶板和支承。 |
| 锗阵列 `legend_ge76` | [LEGEND-200](https://legend-exp.org/science/legend-pathway/legend-200) 14 串位置，[早期方案](https://arxiv.org/pdf/1709.01980#page=5)阵列直径约 0.5–0.55 m | 局部放大到约 2.7 格，露出悬挂架与晶体串。 |
| 碎丸注入 `spi_mitigator` | [ITER / KSTAR](https://www.iter.org/node/20687/iter-disruption-mitigation-kstar) 丸径 28.5 mm，长超过 50 mm | 环体与侧向注入器独立，轨迹放大。未按该直径推算整机。 |
| 3 T MRI `mri_3t_suite` | [Siemens MAGNETOM Vida](https://www.siemens-healthineers.com/en-us/magnetic-resonance-imaging/3t-mri-scanner/magnetom-vida) 孔径 70 cm，系统长 1.86 m | 孔径约 0.69 格，筒长约 1.88 格，床高约 0.81 格，留出通孔。 |
| 钍核钟 `th229_nuclear_clock` | [JILA](https://jila.colorado.edu/sites/default/files/2024-09/Th%20nuclear%20clock%202024-Nature.pdf#page=3) 晶体约 1.8 × 0.7 × 1.4 mm | 分为频梳与光学台，光路和晶体标记放大。 |
| 反场构型 `aneutronic_frc` | [TAE Norman](https://power-solutions.tae.com/faq/) 约长 24 m、高 7 m | 长 6.5 格，保留对向形成段、细颈及中心观察窗，参考[设备照片](https://www.columbia.edu/~tq2115/src/13-C2W-Photo.pdf#page=1)。 |
| 核能淡化 `nuclear_desalination` | [IAEA TECDOC-1444](https://www-pub.iaea.org/MTCD/Publications/PDF/te_1444_web.pdf#page=74) 四塔案例约 Ø9 / 11 m、高 39 m | 四塔前后错列，塔身约 Ø1.75 × 5 格，底座形成高差，前剖显示塔内层次。 |
| 压水堆 `pwr_plant` | [IAEA AP1000](https://aris.iaea.org/api/DSR/Download?DSRRequestId=4#page=15) 容器芯段内径约 4.04 m，长约 12 m | 双拱顶、独立蒸汽发生器与回弯管束。 |
| 沸水堆 `bwr_plant` | [英国 ONR ABWR](https://www.onr.org.uk/media/nv3pdrmg/uk-abwr-gda-dac-assessment.pdf#page=21) 压力容器约 Ø7.4 × 21 m | 高位引汽、筒身分段环箍与凝汽器水室。 |
| 重水堆 `phwr_plant` | [IAEA CANDU](https://www-pub.iaea.org/MTCD/Publications/PDF/trs281-64392983.pdf#page=134) 含端屏蔽约 Ø8 × 6 m | 横卧圆筒、装料端面阵列与端板。 |
| 石墨通道堆 `rbmk_plant` | [IAEA RBMK](https://www-pub.iaea.org/MTCD/Publications/PDF/IAEA-THPH_web.pdf#page=196) 堆芯约 Ø11.8 × 7 m | 顶面通道阵列、跨顶吊装架与卷扬轮。 |
| 铅冷快堆 `lfr_plant` | [ENEA ALFRED 概念](https://www.ricercasistemaelettrico.enea.it/archivio-documenti/send/111-report-2015-progetto-b-3-1-lp-2/3590-raccolta-delle-lecture-del-workshop-tematico-lfr-gen-iv-stato-attuale-della-tecnologia-e-prospettive-di-sviluppo.html#page=138) 内径 8 m，高 10.7 m | 多层池盖、泵头及带筋电机。 |
| 气冷快堆 `gfr_plant` | [NEA ALLEGRO 概念](https://www.oecd.org/content/dam/oecd/en/publications/reports/2014/01/status-report-on-structural-materials-for-advanced-nuclear-systems_g1g3cc7f/9789264208551-en.pdf#page=17) 容器图示约 3.2 × 12 m | 双拱回路与回热器。发电段取自 [GIF]( https://www.gen-4.org/generation-iv-criteria-and-technologies/gas-cooled-fast-reactor-gfr ) 路线，实验堆与发电概念分开理解。 |
| 超临界水堆 `scwr_plant` | [INL SCWR 方案](https://inldigitallibrary.inl.gov/content/uploads/50/2026/04/2699863.pdf#page=3) 约 Ø6.3 × 12.4 m | 高位直出管列和汽轮机转子，省去压水堆式侧塔。 |
| 氙离子推力试验舱 `nep_thruster_bay` | [NASA Glenn VF-5](https://www.nasa.gov/glenn/glenn-expertise-labs-and-test-facilities/electric-propulsion-and-power-laboratory/) 约 Ø4.6 × 18.3 m | 卧舱缩至约 Ø2.8 × 6.5 格，天平和推力头另置。与电源试验共用舱壳，仪器各异。 |
| 辐射生物学 `radiobiology_lab` | [Columbia RARAF](https://pmc.ncbi.nlm.nih.gov/articles/PMC5525045/) 毫米级样品区域（约 3 mm） | 显微台、导向段与上方支架分开。样品标记放大。 |
| 重水塔 `heavy_water_tower` | [Dana 厂史](https://www.srs.gov/general/about/50anniv/Chapter%2012.pdf#page=8) 首级塔约 120 ft 高，直径约 11 和 12 ft | 两座 Ø1.75 × 5 格塔体加顶部连桥。与淡化塔共用剖面，数量、布局和管廊不同。 |

LEGEND 的项目说明正文与图注分别提及 12 和 14 串，图中位置按图注理解。实际装载量随运行批次而变。核钟、吴实验和辐射生物学的参照量仅能约束特定零件，无法据此确定实验室的完整尺寸。更大的场站和原型图纸见 [24.14](RELEASE-24.14.0.md)、[24.15](RELEASE-24.15.0.md) 和 [24.16](RELEASE-24.16.0.md)。

## 三座园区

以下命令省略 `/nucleolab`，沿入口从左向右读。

- `grand_20_sanctuary` 展示锗串、氙离子推力头和碎丸注入器。
- `quantum_bio_wing` 展示磁共振、微束显微台和钍钟光学台。
- `civilization_pavilion` 展示成对重水塔、卧式 FRC 与四塔海淡。

新展厅由实际分段方块搭成。模型、碰撞与选取来自同一份体素，旧展厅继续使用原图纸与交互范围。反向安装的分段会触发缺件定位。修复后可在原控制台重启。七座电站的检修样品仅供观察，拆卸它们不会制造第二台工作机组。
