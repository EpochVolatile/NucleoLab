# 核理视界 23.4.0 · 以站立玩家为尺度

以 1 格约 1 米、站立玩家碰撞高度 1.8 格为参照。42 座大场地装置由世界方块搭成，主体、支架、楼梯和剖面随方块参与碰撞和选取。23 个园区保留原教学区，在左右各设一座独立大装置，用入口步道相连。园区为教学组合，设备间距没有按现实园址测绘。

## 在游戏里使用

- 先备份自己的世界，找有足够净空的平地。拥有二级命令权限的玩家站在入口面向场地，输入 `/nucleolab scale linac_ring size` 查看左右、前后和高度。站在原地，用 `/nucleolab scale linac_ring` 施工。按 Tab 查看名称。表中所有 ID 都按此方式使用。
- 想对照研究型与医用回旋加速器，使用 `/nucleolab scale accelerator_isotope_center`，从入口朝园内看，右侧大场地有研究型磁体，左侧是医用机房。命令会返回控制台坐标。
- 确保整个范围在世界边界内、区块已加载并保持净空。地形、箱子、已放置的建筑或站在工地的生物可能阻止施工。上海光源前方需预留 165 格，大科学装置园区横跨 183 格。远端区块未加载时，先调整服务器视距或请另一位玩家在场外靠近远端，巡检时同样要保持加载。
- 生存搭建可在主控台下放青色带釉陶瓦。放陶瓦时朝向入口，让陶瓦的方块朝向指入设施。用蓝图巡检仪右击主控台，按最低未完工层的方块与世界坐标施工。结构识别可省略装饰地砖和入口台阶，仍需按地形自行铺设通道。大型装置涉及大量材料，指令样板的预置物品不会随生存拼装自动发放。
- 原有 `/nucleolab demo <ID>` 和 `/nucleolab <园区ID>`、原控制器和紧凑结构继续可用。既有存档不会自动扩建。新旧场地可并存。旧蓝图中的“1:1”仍是原有游戏等级，实物尺寸请看下表。

## 42 座装置

表中预留量是含底座、台阶、配套构件的外包尺寸，顺序为宽 × 高 × 前伸，单位为格。基准指选定外形尺寸按米取最近整格或按中心线放样，范围指同类装置的典型大小，局部只对应特定部件，示意采用教学设计。圆周是连续几何的标称值，体素边缘存在离散误差。切口、线圈厚度、接头和通行空间按游戏可读性调整。表中数据仅作比例展示。

| 编号 | 场景与 ID | 预留 | 依据 | 参照部位 | 参考资料 |
|---|---|---|---|---|---|
| 01 | 六层对撞探测器 `onion_collider` | 25 × 21 × 30 | 基准 | 桶身直径 15 格、轴长 21 格。横截面可看六层，另设独立吊架。 | [CMS 15 × 21 m](https://home.cern/science/experiments/cms) |
| 02 | 核电安全壳 `containment_dome` | 47 × 67 × 52 | 基准 | 钢制安全壳直径 40 格、高 66 格。打开迎面一侧展示内部，比例只对应钢壳。 | [AP1000 39.624 × 65.634 m](https://aris.iaea.org/api/DSR/Download?DSRRequestId=4#page=21) |
| 03 | 质子放疗机架 `proton_gantry` | 19 × 13 × 19 | 范围 | 旋转筒直径 11 格、长 9 格。保留偏心喷嘴和治疗床。 | [质子机架常见直径 10–12 m、长 7–10 m](https://pmc.ncbi.nlm.nih.gov/articles/PMC8885994/) |
| 04 | 江门中微子球 · JUNO `juno_sphere` | 51 × 48 × 54 | 基准 | 内球直径 35 格、外框 41 格。前侧透明剖面展示两层的间隔。 | [JUNO 35.4 / 41.1 m](https://juno.ihep.cas.cn/PPjuno/202412/t20241223_895765.html) |
| 05 | 核热火箭试验台 `ntr_rocket` | 17 × 22 × 18 | 示意 | 试车架高 21 格，发动机和试验台垂直排列，喷管朝下。 | — |
| 06 | 次临界嬗变装置 · CiADS `ads_transmuter` | 31 × 14 × 21 | 示意 | 束线从侧面进入直径 9 格的次临界装置。截取靶区及端站。 | — |
| 07 | 研究型回旋加速器、直线段与储存环 `linac_ring` | 57 × 13 × 42 | 基准 | 研究型回旋加速器主体直径 18 格。另设名义周长 48 格的小型储存环和直线段，组合自不同设施。 | [TRIUMF 18 m](https://triumf.ca/facilities-experiments/520-mev-cyclotron/)、[MLS 48 m](https://www.helmholtz-berlin.de/pubbin/oai_publication?ID=110098&VT=1#page=2) |
| 08 | 燃料循环峡谷 `fuel_canyon` | 25 × 15 × 24 | 示意 | 三列处理设备和双塔设在 14 格高的行车架内。 | — |
| 09 | 散裂中子源 · CSNS `csns_hall` | 85 × 11 × 93 | 局部 | 快循环同步加速器按周长 228 格布置。靶站和七条束线移到环内，省略 240 米直线隧道。 | [CSNS 环周长 228 m](https://www.ihep.cas.cn/kxcb/cmsm/2019/202210/t20221014_6529336.html) |
| 10 | 同步辐射光源环 `ssrf_ring` | 150 × 6 × 165 | 局部 | 储存环中心线按周长 432 格放样。七条切线引出光束，直线段与实验站简化。 | [上海光源一期 432 m](https://www.sinap.cas.cn/kxcb/kpwz/201010/t20101022_2991587.html) |
| 11 | 中子计量大厅 `metrology_hall` | 17 × 7 × 25 | 示意 | 双侧滑轨沿长厅布置，中央有 11 格刻度带和高台。 | — |
| 12 | 临床 PET/CT `pet_ct_suite` | 13 × 5 × 15 | 示意 | 扫描筒外径 3 格、进深 2 格，保留 1 格开孔和检查床。 | — |
| 13 | 液氢气泡室 `bubble_chamber` | 15 × 11 × 16 | 基准 | 气泡室直径取 5 格，两端的磁体直径 7 格。 | [费米实验室 15 英尺气泡室](https://news.fnal.gov/2017/09/month-fermilab-history-september/) |
| 14 | 切伦科夫水箱 `super_k_tank` | 47 × 43 × 50 | 基准 | 钢罐直径 39 格、高 41 格，顶部另有护栏。前侧开口露出光电倍增管阵列。 | [Super-K 39.3 × 41.4 m](https://www-sk.icrr.u-tokyo.ac.jp/en/sk/about/detector/) |
| 15 | 庞德–雷布卡红移塔 `pound_rebka_tower` | 13 × 26 × 14 | 基准 | 上下端点相隔 23 格。外侧支架另有余高。 | [哈佛塔楼 22.5 m](https://www.physics.harvard.edu/sites/g/files/omnuum6476/files/physics/files/2021-pound-rebka.pdf#page=4) |
| 16 | 彭宁离子阱 `penning_trap` | 15 × 6 × 14 | 示意 | 以 11 格长真空束线为主轴，中央磁体两侧连接分析段。 | — |
| 17 | 吴健雄实验低温杜瓦 `wu_cryostat` | 13 × 8 × 16 | 示意 | 低温容器直径 3 格。顶部悬挂机构和底座分开表达。 | — |
| 18 | 工业伽马辐照掩体 `gamma_bunker` | 19 × 8 × 19 | 示意 | 6 格高屏蔽墙构成折返入口，演示观察区和源室的隔离。 | — |
| 19 | 深空热真空舱 `mmrtg_chamber` | 13 × 6 × 16 | 示意 | 热真空试验腔和导轨共同表达工位尺度，中心为小型载荷。 | — |
| 20 | μ 子透视望远镜 `muography_telescope` | 13 × 9 × 14 | 示意 | 四组倾斜排列的探测板，板间错开 2 格，支腿高度逐级变化。 | — |
| 21 | 低温精馏塔 `tritium_plant` | 21 × 21 × 18 | 示意 | 主塔筒身高 14 和 18 格，横向连接管和平台独立分层。 | — |
| 22 | 奥克洛天然堆 `oklo_reactor` | 21 × 9 × 15 | 示意 | 按 17 格宽的岩层剖面展示矿体。地质范围经过压缩。 | — |
| 23 | 芝加哥一号堆 · CP-1 `cp1_pile` | 17 × 8 × 16 | 范围 | 石墨堆体高 6 格，木架另占 1 格。历史资料对堆高记述有差异，取约 20 英尺的描述。 | [阿贡国家实验室 CP-1 回顾](https://www.anl.gov/article/the-physics-experiment-that-changed-the-world) |
| 24 | 加速器质谱仪 · AMS `ams_facility` | 27 × 4 × 16 | 示意 | 23 格直线分析段接偏转支路和末端探测器。 | — |
| 25 | 小角中子散射束线 `neutron_sans` | 37 × 5 × 15 | 基准 | 主束线全长 30 格，右侧为探测筒，样品站在两段之间。 | [NIST 30 m SANS](https://www.nist.gov/ncnr/ngb-30m-sans-small-angle-neutron-scattering) |
| 26 | 超冷中子磁阱 `ucn_bottle` | 15 × 6 × 14 | 示意 | 真空瓶与磁阱沿 7 格长的水平工作台布置。 | — |
| 27 | μ 子 g−2 储存环 `muon_g2_ring` | 25 × 6 × 32 | 基准 | 储存环中心线直径 15.24 格，跨环设检修桥。 | [费米实验室 50 英尺储存环](https://muon-g-2.fnal.gov/key-contribution-from-brookhaven.html) |
| 28 | ALPHA-g 反氢重力塔 `alpha_g_tower` | 13 × 9 × 14 | 示意 | 立式阱穿过上下支架，8 格高门架作为操作空间参照。 | — |
| 29 | 引力波干涉仪 `ligo_kilonova` | 75 × 6 × 78 | 缩尺 | 两臂各 64 格，按长度约 1∶62.5 压缩。端站和玩家按普通格距呈现。 | [LIGO 每臂 4 km](https://www.ligo.caltech.edu/page/what-is-ligo) |
| 30 | 太阳中微子探测器 `solar_core_lab` | 25 × 22 × 27 | 基准 | 外支撑球直径 14 格、内层 9 格。只以外球直径为尺度参照。 | [Borexino 不锈钢球 13.7 m](https://borex.lngs.infn.it/Thesis/Alessandra.Re_PhD_Thesis.pdf#page=54) |
| 31 | 医用回旋加速器 `medical_cyclotron` | 13 × 5 × 15 | 范围 | 医用机保留约 2 格高的主体，屏蔽、外接件和操作间另计。研究型大机见 07。 | [GE PETtrace 裸磁体 1.9 × 1.7 × 2.1 m](https://www.gehealthcare.com/content/dam/gehc/global/support/site-planning/documents/PETtrace-800-series-PETtrace-Kunpeng-Site-Planning-Guide-PIM-2102960-100-29-ds-en.pdf#page=32) |
| 32 | 熔盐化学回路 `msr_chemistry_loop` | 17 × 8 × 16 | 示意 | 双容器直径分别为 5 格和 3 格，回路跨越两层。 | — |
| 33 | 偏滤器试验台 `divertor_testbed` | 15 × 8 × 16 | 范围 | 并列三段偏滤器模块，单段沿排布方向 4 格，高约 2–3 格。 | [ITER 组件示意图约 3.5 × 2.3 m](https://www.iter.org/sites/default/files/media/a1_iter_divertor.pdf#page=1) |
| 34 | 锗探测器阵列 · LEGEND `legend_ge76` | 19 × 16 × 18 | 示意 | 9 格直径的屏蔽外筒包围 5 格直径的探测组件，顶部另有低温颈管。 | — |
| 35 | 氙离子推力试验舱 `nep_thruster_bay` | 17 × 7 × 28 | 基准 | 水平真空舱直径 5 格、长 18 格，推力器位于近端。 | [NASA VF5 4.6 × 18.3 m](https://www.nasa.gov/glenn/glenn-expertise-labs-and-test-facilities/electric-propulsion-and-power-laboratory/) |
| 36 | 碎裂弹丸注入器与托卡马克 `spi_mitigator` | 39 × 30 × 40 | 局部 | 以直径约 30 格、高 29 格的低温容器作参照，开口露出线圈与注入通道。 | [ITER 低温容器约 30 m 级](https://www.iter.org/machine/cryostat) |
| 37 | 3 T 核磁共振室 `mri_3t_suite` | 13 × 5 × 15 | 示意 | 3 格外径的长孔磁体，保留通孔和病床。孔径向上取整以保证可见。 | — |
| 38 | 放射生物学微束室 `radiobiology_lab` | 15 × 5 × 14 | 示意 | 8 格长微束线接样品台和上方成像架。 | — |
| 39 | 钍-229 核光钟 `th229_nuclear_clock` | 15 × 5 × 14 | 示意 | 11 格长光学平台，两侧激光支架和频率基准分开呈现。 | — |
| 40 | 重水生产塔 `heavy_water_tower` | 21 × 35 × 18 | 示意 | 主塔筒身高 32 和 23 格，按楼层分布检修环。 | — |
| 41 | 无中子聚变 · FRC `aneutronic_frc` | 35 × 6 × 16 | 示意 | 29 格长水平真空室，两端小半径磁环与中央大半径环相接。 | — |
| 42 | 核能海水淡化厂 `nuclear_desalination` | 29 × 10 × 20 | 示意 | 五个蒸发效体从 9 格逐级降到 5 格，背面设公用管廊。 | — |

## 23 个园区

以下为从入口向前看的左右关系。命令报告的是保守预留量，中央教学区至少预留 27 格高、前方 49 格，各园区在身后另需 3 格入口步道。遇到不对称区域按命令报告的左右格数选地。

| 编号 | 场景与 ID | 左翼 | 右翼 | 左 / 右 / 高 / 前 |
|---|---|---|---|---|
| 43 | 七站教学园区 `classroom` | 12 临床 PET/CT | 07 研究型回旋加速器、直线段与储存环 | 36 / 80 / 27 / 49 |
| 44 | 第四代核能工业展园 `gif_park` | 32 熔盐化学回路 | 06 次临界嬗变装置 · CiADS | 40 / 54 / 27 / 49 |
| 45 | 聚变科学园 `fusion_park` | 33 偏滤器试验台 | 36 碎裂弹丸注入器与托卡马克 | 38 / 62 / 30 / 49 |
| 46 | 辐射探测器展厅 `detector_park` | 20 μ 子透视望远镜 | 01 六层对撞探测器 | 36 / 48 / 27 / 49 |
| 47 | 核电主控与仪控园区 `ic_campus` | 11 中子计量大厅 | 02 核电安全壳 | 40 / 70 / 67 / 52 |
| 48 | 谱仪与半导体表征馆 `advanced_lab` | 17 吴健雄实验低温杜瓦 | 16 彭宁离子阱 | 36 / 38 / 27 / 49 |
| 49 | 电离辐射计量基准院 `metrology_institute` | 25 小角中子散射束线 | 11 中子计量大厅 | 60 / 40 / 27 / 49 |
| 50 | 加速器与同位素中心 `accelerator_isotope_center` | 31 医用回旋加速器 | 07 研究型回旋加速器、直线段与储存环 | 36 / 80 / 27 / 49 |
| 51 | 大科学装置园区 `megascience_park` | 04 江门中微子球 · JUNO | 09 散裂中子源 · CSNS | 74 / 108 / 48 / 93 |
| 52 | 综合核科学城 `nuclear_city` | 42 核能海水淡化厂 | 02 核电安全壳 | 52 / 70 / 67 / 52 |
| 53 | 空间核动力发射场 `frontier_spaceport` | 35 氙离子推力试验舱 | 05 核热火箭试验台 | 40 / 40 / 27 / 49 |
| 54 | 临床核医学中心 `nuclear_medicine_center` | 37 3 T 核磁共振室 | 03 质子放疗机架 | 36 / 42 / 27 / 49 |
| 55 | 诺贝尔核物理殿堂 `nobel_hall` | 15 庞德–雷布卡红移塔 | 14 切伦科夫水箱 | 36 / 70 / 43 / 50 |
| 56 | 量子与精密核物理研究所 `quantum_nuclear_lab` | 28 ALPHA-g 反氢重力塔 | 16 彭宁离子阱 | 36 / 38 / 27 / 49 |
| 57 | 应用核工业园区 `applied_nuclear_park` | 19 深空热真空舱 | 18 工业伽马辐照掩体 | 36 / 42 / 27 / 49 |
| 58 | 百项实验纪念馆 `centennial_pavilion` | 21 低温精馏塔 | 20 μ 子透视望远镜 | 44 / 36 / 27 / 49 |
| 59 | 核科学历史博物馆 `nuclear_history_museum` | 22 奥克洛天然堆 | 23 芝加哥一号堆 · CP-1 | 44 / 40 / 27 / 49 |
| 60 | 精密量子前沿翼楼 `precision_frontier_wing` | 27 μ 子 g−2 储存环 | 25 小角中子散射束线 | 48 / 60 / 27 / 49 |
| 61 | 宇宙核天体与反物质穹顶 `cosmos_antimatter_dome` | 30 太阳中微子探测器 | 29 引力波干涉仪 | 48 / 98 / 27 / 78 |
| 62 | 核工程前沿大厅 `engineering_frontier_hall` | 33 偏滤器试验台 | 31 医用回旋加速器 | 38 / 36 / 27 / 49 |
| 63 | 核科学圣殿 `grand_20_sanctuary` | 36 碎裂弹丸注入器与托卡马克 | 34 锗探测器阵列 · LEGEND | 62 / 42 / 30 / 49 |
| 64 | 量子与生物核医学翼楼 `quantum_bio_wing` | 38 放射生物学微束室 | 37 3 T 核磁共振室 | 38 / 36 / 27 / 49 |
| 65 | 核文明与极境前沿馆 `civilization_pavilion` | 41 无中子聚变 · FRC | 40 重水生产塔 | 58 / 44 / 35 / 49 |

## English quick start

Stand at the entrance facing the plot. Use `/nucleolab scale <ID> size` to preview clearance and `/nucleolab scale <ID>` to build on loaded, empty land with operator permission level 2. Campus entries require three blocks of clearance behind you. Existing saves, compact demos and classroom commands remain in place. For survival guidance, face the entrance when placing cyan glazed terracotta below the controller. Use the blueprint inspector on the controller for the next missing block.

One block represents about a metre. A standing player is 1.8 blocks tall. The first table lists the entire plot width, height and forward extent. Only the specified components use measured or nominal dimensions. The LIGO arms are shortened to 64 blocks each. The campuses combine teaching courts and separate experimental halls. They do not reproduce geographic site plans.
