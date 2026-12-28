# 23.5.0 · 从玩家身高看科学装置

按站立玩家 1.8 格、1 格约 1 m 比较。以下标注的是有资料可查的主体尺寸，通道、外框、端站和控制柜可能另占空间。英制换算按 1 英尺 = 0.3048 m。圆周以设计中心线计算，方块边缘有台阶。采用半砖或整格近似。没有足够尺寸的项目明确列出参照物与保留的示意部分。

## 使用

- 在平坦空地面对场地纵深，先运行 `/nucleolab scale pwr_plant size` 查询净空，保持地块加载，再用 `/nucleolab scale pwr_plant`。其他场地替换最后的 ID。园区还要在身后预留 3 格。命令需相应权限。
- 42 种大型装置可用蓝色带釉陶瓦放在控制台下方，朝入口摆放，按巡检仪逐件提示搭建。23.4 的青色底座仍用旧版图纸，原有小型结构与控制器继续使用。旧建筑不会自动扩建。新堆型的展品是场景布置，不计入原有堆的运行条件。
- `/nucleolab scale ligo_kilonova` 先造转角及两条 64 格臂。按聊天提示使用 `/nucleolab scale ligo_kilonova arm <方向> <角点X> <角点Y> <角点Z> <序号>`，每条臂从 1 到 41 依次延伸。始终使用首次提示的角点和相应方向，随施工段移动以加载沿线区块。朝北建造时两方向为 north、east。每段 96 格，端站中心到转角为 64 + 41 × 96 = 4,000 格。基础占地提示不含延伸区，沿线另留端站和通道空间。保留旧端站作为中间站，不要求铺完才可使用控制台。

## 14 个堆型展区

正前方按参考尺寸展示主体，沿路向右可操作原型教学台。堆芯、压力容器和安全壳的尺寸不可互换。方案或同类参照不代表已建成实物。游戏参数与真实工程设计分开。

堆型与 ID | 参考物、实物尺寸与游戏表达 | 依据
---|---|---
压水堆 `pwr_plant` | AP1000 · 筒身内径约 4.04 m、高约 12 m。4 格净腔，高 12 格。 | [AP1000](https://aris.iaea.org/api/DSR/Download?DSRRequestId=4#page=15)
沸水堆 `bwr_plant` | 英国 ABWR · 压力容器约 Ø7.4 × 21 m。Ø7 × 21 格。 | [英国 ABWR](https://www.onr.org.uk/media/nv3pdrmg/uk-abwr-gda-dac-assessment.pdf#page=21)
熔盐堆 `msr_plant` | 橡树岭 MSRE · 小型实验容器 Ø5 × 8 英尺。Ø2 × 2.5 格，旁配回路架。 | [橡树岭 MSRE](https://www.ornl.gov/wp-content/uploads/2026/10/3445605368241.pdf#page=71)
钠冷快堆 `sfr_plant` | Superphénix · 池式主容器 Ø21 × 19 m。Ø21 × 19 格。 | [Superphénix](https://clis-bure.fr/wp-content/uploads/2026/01/Rapport19-mai2025.pdf#page=87)
重水堆 `phwr_plant` | CANDU · 含端部屏蔽约 Ø8 m，轴长 6 m。水平布置 Ø8 × 6 格。 | [CANDU](https://www-pub.iaea.org/MTCD/Publications/PDF/trs281-64392983.pdf#page=134)
高温气冷堆 `vhtr_plant` | HTR-PM · 单压力容器内径 5.7 m，高 25 m。双模块各 6 格净腔，高 25 格。 | [HTR-PM](https://aris.iaea.org/Publications/SMR_catalogue_2024.pdf#page=159)
石墨通道堆 `rbmk_plant` | RBMK-1000 · 公开图示堆芯 Ø11 × 7 m。Ø11 × 7 格，外围支架另计。 | [RBMK-1000](https://report.rosatom.ru/go_eng/rosenergoatom/go_rosenergoatom_2013/go_rosenergoatom_2013.pdf#page=79)
铅冷快堆 `lfr_plant` | ALFRED 方案 · 主容器内径 8 m，高 10.7 m。8 格净腔，高 11 格。 | [ALFRED 方案](https://www.ricercasistemaelettrico.enea.it/archivio-documenti/send/111-report-2015-progetto-b-3-1-lp-2/3590-raccolta-delle-lecture-del-workshop-tematico-lfr-gen-iv-stato-attuale-della-tecnologia-e-prospettive-di-sviluppo.html#page=138)
气冷快堆 `gfr_plant` | ALLEGRO 概念图 · 容器 Ø3.2 × 14 m。Ø3 × 14 格。 | [ALLEGRO 概念图](https://nucleus.iaea.org/sites/INPRO/df12/Presentations/011_h._kim_development_and_world_wide_cooperation.pdf#page=20)
超临界水堆 `scwr_plant` | 美国 SCWR 概念设计 · 外径 6.3 m、高 12.4 m。Ø6 × 12.5 格。 | [美国 SCWR 概念设计](https://inldigitallibrary.inl.gov/content/uploads/50/2026/04/2699863.pdf#page=3)
船用反应堆 `naval_reactor` | 民用破冰船 RITM-200 · 压力容器 Ø3.4 × 7.5 m。Ø3 × 7.5 格，仅参照民船外形。 | [民用破冰船 RITM-200](https://aris.iaea.org/Publications/SMR_Book_2020.pdf#page=67)
镁诺克斯堆 `magnox_plant` | Calder Hall · 钢质压力容器 Ø11.3 × 21.5 m。Ø11 × 21.5 格。 | [Calder Hall](https://www.onr.org.uk/media/s1pgw2yl/stress-tests-301211.pdf#page=25)
小型模块堆 `smr_plant` | NuScale · 模块外层安全容器最大 Ø4.6 × 23.2 m。外包 Ø5 × 23 格。 | [NuScale](https://www.nuscalepower.com/hubfs/NPM-technical-specifications.pdf?hsLang=en#page=2)
历史生产堆 `production_reactor` | Hanford B 馆藏 · 石墨体宽高 10.97 m，进深 8.53 m。11 × 11 × 9 格，外框另计。 | [Hanford B 馆藏](https://www.nps.gov/articles/000/manhattan-project-science-at-hanford.htm)

## 42 座大型装置

装置与 ID | 参照范围 | 尺寸与取舍 | 依据
---|---|---|---
六层对撞探测器 `onion_collider` | 基准 | 桶身直径 15 格、轴长 21 格。横截面可看六层，另设独立吊架。 | [CMS 15 × 21 m](https://home.cern/science/experiments/cms)
核电安全壳 `containment_dome` | 基准 | 钢制安全壳直径 40 格、高 66 格。打开迎面一侧展示内部，比例只对应钢壳。 | [AP1000 39.624 × 65.634 m](https://aris.iaea.org/api/DSR/Download?DSRRequestId=4#page=21)
质子放疗机架 `proton_gantry` | 机架 | 把直径 11、筒长 9 格的通用机架改为旋转直径 10 格、筒长 7 格。文献示例为 10.0 × 6.9 m。 | [粒子治疗机架综述](https://pmc.ncbi.nlm.nih.gov/articles/PMC8885994/)
江门中微子球 · JUNO `juno_sphere` | 基准 | 内球直径 35 格、外框 41 格。前侧透明剖面展示两层的间隔。 | [JUNO 35.4 / 41.1 m](https://juno.ihep.cas.cn/PPjuno/202412/t20241223_895765.html)
核热火箭试验台 `ntr_rocket` | 发动机 | NERVA 资料给出 272 × 102 英寸的包络，折合长 6.91 m、直径 2.59 m。发动机按高 7 格、直径 3 格放在 12 格高的试车架上。 | [NASA · NERVA](https://ntrs.nasa.gov/api/citations/19920001919/downloads/19920001919.pdf#page=8)
次临界嬗变装置 · CiADS `ads_transmuter` | 分段 | 按 CiADS 报告图中的 12.812 m 前端和 198.2955 m 超导段，分别铺设 13 格和 198 格。末端靶区用示意剖面，位置按参观路线调整。 | [中国科学院近代物理所报告](https://indico.ihep.ac.cn/event/26212/contributions/195483/attachments/93630/122625/3-%E5%8A%A0%E9%80%9F%E5%99%A8%E9%A9%B1%E5%8A%A8%E7%9A%84%E5%85%88%E8%BF%9B%E6%A0%B8%E8%83%BD%E7%B3%BB%E7%BB%9F.pdf#page=26)
研究型回旋加速器、直线段与储存环 `linac_ring` | 基准 | 研究型回旋加速器主体直径 18 格。另设名义周长 48 格的小型储存环和直线段，组合自不同设施。 | [TRIUMF 18 m](https://triumf.ca/facilities-experiments/520-mev-cyclotron/)、[MLS 48 m](https://www.helmholtz-berlin.de/pubbin/oai_publication?ID=110098&VT=1#page=2)
燃料循环峡谷 `fuel_canyon` | 外包 | 汉福德 PUREX 主楼约长 1,000 英尺、宽 62 英尺、高 104 英尺。外包取 305 × 19 × 32 格。原有约 40 英尺在地下，移到地面展示，红线标出对应地坪。 | [Hanford · PUREX](https://www.hanford.gov/page.cfm/purex)
散裂中子源 · CSNS `csns_hall` | 分段 | 240 格开敞隧道内分别标出约 42 格直线段和 197 格输运线，末端留 1 格。环按周长 228 格放样。实际束线走向及靶位简化，直线长度取项目设计资料。 | [直线段设计](https://proceedings.jacow.org/LINAC2010/talks/tu202_talk.pdf#page=3)、[输运线](https://im.csns.ihep.ac.cn/)、[隧道与环](https://assets.publishing.service.gov.uk/media/5a7f19f0ed915d74e6228641/Magnox_reactor_dismantling_timing_and_sequencing_strategy__Gate_0_.pdf#page=64)
同步辐射光源环 `ssrf_ring` | 双环 | 上海光源的直线段约 20 米，增强器和储存环周长分别为 180 米与 432 米。按 20 格和两个中心线半径 28.65、68.75 格放样。七个端站示意分布。 | [上海光源加速器介绍](https://ssrf.sari.ac.cn/dkxzz/tbfs/jsq_gb/)、[上海应物所](https://www.sinap.cas.cn/kxcb/kpwz/201010/t20101022_2991586.html)
中子计量大厅 `metrology_hall` | 房间 | 参考 NPL 约 17 × 23 m、高 18 m 的低散射室。内净尺寸取 17 × 23 格，门架下高 18 格。保留原计量台及双侧工位。 | [英国 NPL](https://eprintspublications.npl.co.uk/417/1/cira4.pdf#page=5)
临床 PET/CT `pet_ct_suite` | 孔道 | Biograph mCT 孔径 78 cm，隧道长 135 cm。像素网格取 1 格开孔、1 格扫描段，保留独立床位。房间宽度不是整机宽度。 | [Siemens · mCT](https://www.siemens-healthineers.com/cz/molecular-imaging/pet-ct/biograph-mct)
液氢气泡室 `bubble_chamber` | 基准 | 气泡室直径取 5 格，两端的磁体直径 7 格。 | [费米实验室 15 英尺气泡室](https://news.fnal.gov/2017/09/month-fermilab-history-september/)
切伦科夫水箱 `super_k_tank` | 基准 | 钢罐直径 39 格、高 41 格，顶部另有护栏。前侧开口露出光电倍增管阵列。 | [Super-K 39.3 × 41.4 m](https://www-sk.icrr.u-tokyo.ac.jp/en/sk/about/detector/)
庞德–雷布卡红移塔 `pound_rebka_tower` | 基准 | 上下端点相隔 23 格。外侧支架另有余高。 | [哈佛塔楼 22.5 m](https://www.physics.harvard.edu/sites/g/files/omnuum6476/files/physics/files/2021-pound-rebka.pdf#page=4)
彭宁离子阱 `penning_trap` | 原型参照 | 用 BASE-STEP 的 195 × 85 × 165 cm 运输框架作参照，重建为 2 × 1 × 2 格。后排是独立机架，未把离子阱放大至房间尺度。 | [Max Planck · STEP](https://pure.mpg.de/rest/items/item_3697391_2/component/file_3697392/content#page=22)
吴健雄实验低温杜瓦 `wu_cryostat` | 局部示意 | 吴实验史料图给出 41.5 和 46 cm 级的元件间距。缩为桌面工位，以半砖表达亚米级部件。未查得整台杜瓦尺寸，未按运输箱反推。 | [吴实验图](https://indico.cern.ch/event/353123/contributions/833209/attachments/699588/960518/ncp-school2014-part1.pdf#page=10)、[Smithsonian 馆藏](https://www.si.edu/object/wu-experiment-apparatus%3Anmah_700109)
工业伽马辐照掩体 `gamma_bunker` | 房间 | 参考 JMTR 辐照室约 25 m²、高 4.3 m。内室按 5 × 5 格、约 4 格净高设计。折返入口和开顶按参观需要调整。 | [IAEA · JMTR](https://www-pub.iaea.org/mtcd/publications/pdf/te-cd-1726/pdf/iaea-tecdoc-cd-1726.pdf#page=40)
深空热真空舱 `mmrtg_chamber` | 原型参照 | 改为立式热真空舱。JPL 测试室圆筒段直径 27 英尺、高 52 英尺，取 Ø8 × 16 格。此为航天环境舱参照，并非特定电源的测试现场。 | [NASA · JPL](https://ntrs.nasa.gov/api/citations/19660010341/downloads/19660010341.pdf#page=5)
μ 子透视望远镜 `muography_telescope` | 敏感面 | 火山透视望远镜的 1 m² 有效面取 1 × 1 格。四片面板分别搭在倾斜排列的支架上，层距和框架为教学示意。 | [Physics Today](https://physicstoday.aip.org/quick-study/looking-at-volcanoes-with-cosmic-ray-muons)
低温精馏塔 `tritium_plant` | 同类参照 | 参考 UKAEA 综述表 8 中 ICIT 试验装置最高 7 m 的低温精馏柱。柱身取 7 格，外框另计，不代表一座完整氚厂。 | [UKAEA · 表 8](https://scientific-publications.ukaea.uk/wp-content/uploads/1-S2-0-S0360319923054897-MAIN.PDF#page=14)
奥克洛天然堆 `oklo_reactor` | 地质范围 | 按公开模型的 11–12 m 宽、19–20 m 长、约 1 m 厚矿层，取 12 × 20 × 1 格。坡面与覆盖层为剖视示意。 | [Oklo 岩层模型](https://atomfizika.elte.hu/akos/orak/modfizszem/cikkek/oklo2.pdf#page=3)
芝加哥一号堆 · CP-1 `cp1_pile` | 范围 | 石墨堆体高 6 格，木架另占 1 格。历史资料对堆高记述有差异，取约 20 英尺的描述。 | [阿贡国家实验室 CP-1 回顾](https://www.anl.gov/article/the-physics-experiment-that-changed-the-world)
加速器质谱仪 · AMS `ams_facility` | 主体 | 参考 LLNL 加速器质谱实验室图示，串列加速器本体取 15 格长。两侧留有独立注入与分析支路。 | [LLNL · CAMS](https://www.llnl.gov/file-download/download/public/20626#page=3)
小角中子散射束线 `neutron_sans` | 基准 | 主束线全长 30 格，右侧为探测筒，样品站在两段之间。 | [NIST 30 m SANS](https://www.nist.gov/ncnr/ngb-30m-sans-small-angle-neutron-scattering)
超冷中子磁阱 `ucn_bottle` | 局部示意 | 参考 PSI 的 1 m 长玻璃储存瓶。中间瓶段取 1 格长，读出装置及支架单独表现。细管直径为可见性放大。 | [PSI 储存实验](https://pmc.ncbi.nlm.nih.gov/articles/PMC9170659/)
μ 子 g−2 储存环 `muon_g2_ring` | 基准 | 储存环中心线直径 15.24 格，跨环设检修桥。 | [费米实验室 50 英尺储存环](https://muon-g-2.fnal.gov/key-contribution-from-brookhaven.html)
ALPHA-g 反氢重力塔 `alpha_g_tower` | 竖直阱 | ALPHA-g 的竖直阱长约 3 m，取连续 3 格。底座、吊架和管口单独计高。 | [ALPHA · 实验论文](https://alpha.web.cern.ch/sites/default/files/publication/Thesis_PeterGranum.pdf#page=64)
引力波干涉仪 `ligo_kilonova` | 可延展 | 两条教学臂先建到 64 格。两臂分别追加 41 段，每段延伸 96 格，两个末站的中心距转角各 4,000 格。中间站沿用旧结构。 | [LIGO 每臂 4 km](https://www.ligo.caltech.edu/page/what-is-ligo)
太阳中微子探测器 `solar_core_lab` | 基准 | 外支撑球直径 14 格、内层 9 格。只以外球直径为尺度参照。 | [Borexino 不锈钢球 13.7 m](https://borex.lngs.infn.it/Thesis/Alessandra.Re_PhD_Thesis.pdf#page=54)
医用回旋加速器 `medical_cyclotron` | 磁体与房间 | PETtrace 裸磁体 1.9 × 1.7 × 2.1 m，按 2 × 2 × 2 格放置。机房净地面按 8 × 6 格，墙高 3.5 格。两旁屏蔽与后排机柜另计。 | [GE PETtrace 裸磁体 1.9 × 1.7 × 2.1 m](https://www.gehealthcare.com/content/dam/gehc/global/support/site-planning/documents/PETtrace-800-series-PETtrace-Kunpeng-Site-Planning-Guide-PIM-2102960-100-29-ds-en.pdf#page=32)
熔盐化学回路 `msr_chemistry_loop` | 同类参照 | 以 MSRE 小型容器约 1.52 × 2.44 m 和换热器约 8 英尺的筒段为尺度，容器取 2 × 2.5 格，换热段长 3 格，连接关系仅作示意。 | [ORNL · 容器](https://www.ornl.gov/wp-content/uploads/2026/10/3445605368241.pdf#page=71)、[ORNL · 换热器图](https://info.ornl.gov/sites/publications/Files/Pub22387.pdf#page=35)
偏滤器试验台 `divertor_testbed` | 局部示意 | 参考 ITER 部件图约 3.5 × 2.3 m 的投影，按 4 格节距、3 格宽的独立模块布置，高 2.5 格。端部升起，非整个环形偏滤器。 | [ITER 组件示意图约 3.5 × 2.3 m](https://www.iter.org/sites/default/files/media/a1_iter_divertor.pdf#page=1)
锗探测器阵列 · LEGEND `legend_ge76` | 共用设施 | 采用 GERDA 低温系统的公开尺寸，水箱直径 10 m、高 8.3 m，低温筒直径 4 m。取 Ø10 × 8 和 Ø4 格。探测器串作局部示意。 | [LNGS · GERDA](https://www.lngs.infn.it/en/gerda)
氙离子推力试验舱 `nep_thruster_bay` | 基准 | 水平真空舱直径 5 格、长 18 格，推力器位于近端。 | [NASA VF5 4.6 × 18.3 m](https://www.nasa.gov/glenn/glenn-expertise-labs-and-test-facilities/electric-propulsion-and-power-laboratory/)
碎裂弹丸注入器与托卡马克 `spi_mitigator` | 局部 | 按 ITER 约 30 m 级低温容器设置 30 格外径、29 格高的开口主体。新增环廊、起吊梁，注入器本身为示意。 | [ITER 低温容器约 30 m 级](https://www.iter.org/machine/cryostat)
3 T 核磁共振室 `mri_3t_suite` | 孔道 | MAGNETOM Vida 机罩间长 186 cm，孔径 70 cm。按进深 2 格、孔径 1 格建造。外壳和病床按可见性调整。 | [Siemens · Vida](https://www.siemens-healthineers.com/en-ca/magnetic-resonance-imaging/3t-mri-scanner/magnetom-vida)
放射生物学微束室 `radiobiology_lab` | 竖直束线 | 参考哥伦比亚大学微束装置论文的 4 m 竖直束线，取 4 格。上方样品台另配通行阶梯和显微镜。 | [Columbia · 微束装置](https://www.columbia.edu/~gr6/papers/nimb6.pdf#page=1)
钍-229 核光钟 `th229_nuclear_clock` | 同类参照 | 参考 1.2 × 2.5 m 标准光学平台，取 1 × 3 格。样品实际为毫米级，游戏读出件和机柜均为示意，未确认特定实验室全台布局。 | [Thorlabs 光学台](https://www.thorlabs.com/catalogpages/Obsolete/2016/T48VN.pdf#page=3)、[核钟实验](https://www.nature.com/articles/s41586-026-11084-4)
重水生产塔 `heavy_water_tower` | 双塔 | 按萨凡纳河历史设施首级双塔高 120 英尺，直径分别 11、12 英尺，改为两塔均高 36.5 格，直径 3 和 4 格。 | [Savannah River Site](https://www.srs.gov/general/about/50anniv/Chapter%2012.pdf#page=8)
无中子聚变 · FRC `aneutronic_frc` | 主体 | TAE 的 Norman 公开外包约长 24 m、高 7 m，轴段取 24 格，最高框架 7 格，收窄两端线圈。 | [TAE · C-2W](https://tae.com/faq-company/)
核能海水淡化厂 `nuclear_desalination` | 单元 | 参考 IAEA 垂直多效蒸馏塔方案，单元四塔高 39 m，直径 9 / 11 m。按 2 × 2 塔组和两种直径搭建，未铺开完整厂区。 | [IAEA · VTE-MED](https://www-pub.iaea.org/MTCD/Publications/PDF/te_1444_web.pdf#page=74)

## 23 个园区

两翼沿用上表对应装置。中庭保留教学布局，园区道路与建筑间距按游戏通行组织。以下单位为格，左右按建造者面向场地的方向。

园区与 ID | 右翼 | 左翼 | 左 / 右 / 高 / 前
---|---|---|---
七站教学园区 `classroom` | 研究型回旋加速器、直线段与储存环 | 临床 PET/CT | 36 / 80 / 27 / 49
第四代核能工业展园 `gif_park` | 次临界嬗变装置 · CiADS | 熔盐化学回路 | 38 / 245 / 27 / 49
聚变科学园 `fusion_park` | 碎裂弹丸注入器与托卡马克 | 偏滤器试验台 | 40 / 62 / 34 / 49
辐射探测器展厅 `detector_park` | 六层对撞探测器 | μ 子透视望远镜 | 36 / 48 / 27 / 49
核电主控与仪控园区 `ic_campus` | 核电安全壳 | 中子计量大厅 | 46 / 70 / 67 / 52
谱仪与半导体表征馆 `advanced_lab` | 彭宁离子阱 | 吴健雄实验低温杜瓦 | 36 / 36 / 27 / 49
电离辐射计量基准院 `metrology_institute` | 中子计量大厅 | 小角中子散射束线 | 60 / 46 / 27 / 49
加速器与同位素中心 `accelerator_isotope_center` | 研究型回旋加速器、直线段与储存环 | 医用回旋加速器 | 38 / 80 / 27 / 49
大科学装置园区 `megascience_park` | 散裂中子源 · CSNS | 江门中微子球 · JUNO | 74 / 263 / 48 / 93
综合核科学城 `nuclear_city` | 核电安全壳 | 核能海水淡化厂 | 58 / 70 / 67 / 52
空间核动力发射场 `frontier_spaceport` | 核热火箭试验台 | 氙离子推力试验舱 | 40 / 38 / 27 / 49
临床核医学中心 `nuclear_medicine_center` | 质子放疗机架 | 3 T 核磁共振室 | 36 / 40 / 27 / 49
诺贝尔核物理殿堂 `nobel_hall` | 切伦科夫水箱 | 庞德–雷布卡红移塔 | 36 / 70 / 43 / 50
量子与精密核物理研究所 `quantum_nuclear_lab` | 彭宁离子阱 | ALPHA-g 反氢重力塔 | 36 / 36 / 27 / 49
应用核工业园区 `applied_nuclear_park` | 工业伽马辐照掩体 | 深空热真空舱 | 42 / 40 / 27 / 49
百项实验纪念馆 `centennial_pavilion` | μ 子透视望远镜 | 低温精馏塔 | 38 / 36 / 27 / 49
核科学历史博物馆 `nuclear_history_museum` | 芝加哥一号堆 · CP-1 | 奥克洛天然堆 | 44 / 40 / 27 / 49
精密量子前沿翼楼 `precision_frontier_wing` | 小角中子散射束线 | μ 子 g−2 储存环 | 48 / 60 / 27 / 49
宇宙核天体与反物质穹顶 `cosmos_antimatter_dome` | 引力波干涉仪 | 太阳中微子探测器 | 48 / 98 / 27 / 78
核工程前沿大厅 `engineering_frontier_hall` | 医用回旋加速器 | 偏滤器试验台 | 40 / 38 / 27 / 49
核科学圣殿 `grand_20_sanctuary` | 锗探测器阵列 · LEGEND | 碎裂弹丸注入器与托卡马克 | 62 / 42 / 34 / 49
量子与生物核医学翼楼 `quantum_bio_wing` | 3 T 核磁共振室 | 放射生物学微束室 | 36 / 36 / 27 / 49
核文明与极境前沿馆 `civilization_pavilion` | 重水生产塔 | 无中子聚变 · FRC | 54 / 44 / 38 / 49
