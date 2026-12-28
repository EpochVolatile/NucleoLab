# 23.8.0 · 从现场到控制台

本次补齐下表 32 套装置。加上[上版十套](RELEASE-23.7.0.md)，42 种大型装置共用同一套检修流程。研究加速器有两台控制器，因此合计 43 台。以下现场灯只针对本次 32 套新建的比例场地。

## 以医用回旋加速器为例

1. 有建造权限时，在空地朝向设备纵深执行 `/nucleolab scale medical_cyclotron size`，确认范围后在原位执行 `/nucleolab scale medical_cyclotron`。其他场地替换最后的装置 ID。生存玩家可右键操作建成的控制台。
2. 按控制台的实验按钮。结构完整、实验成功后，状态变为“运行中”，现场铜灯亮起，比较器输出 15。改变面板参数后需重新执行。实验按次结算，控制台不会定时重复发放进度或物品。
3. 已绑定设备每 5 游戏刻复查一次，执行前立即再查。缺件、错件或底座转向会使输出归零。右上角也可手动停机。维修页显示当前需要的方块、绝对 XYZ 和相对控制台的偏移。按提示逐一恢复，注意底座朝向。
4. 待显示“停机 · 请手动复位”后点“复位”，再按实验按钮。复位本身只恢复待命。芝加哥一号堆完成急停演示也会停机，复位后应先解除演示选项。拆走主控台时，已加载的现场灯随之熄灭。
5. 如果提示区块未加载，请让队友靠近提示位置或调整视距，再回到控制台核查。离线区块不会被控制台强行加载，也不会收到灯光更新。跨区块时以面板复查结果为准。

## 存档与比例

青色和蓝色带釉陶瓦标记的旧场地继续按旧图纸校验，无需改造。旧场地原本没有现场灯，仍可查看面板和比较器。浅蓝色底座对应新版比例场地。旧存档中未绑定的独立教学桌保留原用法。紧凑演示按其原有结构图纸识别。建议保留原存档副本，另选空地体验新版剖面。

主体以每格约 1 米、站立玩家高 1.8 格为参照。各行沿用 23.5 的尺度资料，注明哪些尺寸来自主体、局部或同类原型。机柜、管线、剖面、亚米级零件和通行间隙按方块可读性取舍。表内数量是控制器实际核对的位置数，含必要配套和底座，装饰性地面等不计入。干涉仪只联锁转角及初始两臂。远端选建的延长段用于展示距离。

装置与 ID | 参照范围 | 新增内部与配套 | 核对位置 | 尺度资料
---|---|---|---:|---
核热火箭试验台 `ntr_rocket` | 发动机 · NERVA 资料给出 272 × 102 英寸的包络，折合长 6.91 m、直径 2.59 m。发动机按高 7 格、直径 3 格放在 12 格高的试车架上。 | 推力架顶端加装测力头，底部加入导流面，侧面另设检修柱。 | 193 | [NASA · NERVA](https://ntrs.nasa.gov/api/citations/19920001919/downloads/19920001919.pdf#page=8)
临床 PET/CT `pet_ct_suite` | 孔道 · Biograph mCT 孔径 78 cm，隧道长 135 cm。像素网格取 1 格开孔、1 格扫描段，保留独立床位。房间宽度不是整机宽度。 | 扫描孔后侧分开展示晶体读出端和 CT 机架，床边设辅助柜。 | 159 | [Siemens · mCT](https://www.siemens-healthineers.com/cz/molecular-imaging/pet-ct/biograph-mct)
液氢气泡室 `bubble_chamber` | 基准 · 气泡室直径取 5 格，两端的磁体直径 7 格。 | 在室体上方放置双目相机和压力头，中段保留观察窗。 | 247 | [费米实验室 15 英尺气泡室](https://news.fnal.gov/2017/09/month-fermilab-history-september/)
切伦科夫水箱 `super_k_tank` | 基准 · 钢罐直径 39 格、高 41 格，顶部另有护栏。前侧开口露出光电倍增管阵列。 | 罐内增加两层环形探测面和标定口，前方开口可看见阵列。 | 10,600 | [Super-K 39.3 × 41.4 m](https://www-sk.icrr.u-tokyo.ac.jp/en/sk/about/detector/)
庞德–雷布卡红移塔 `pound_rebka_tower` | 基准 · 上下端点相隔 23 格。外侧支架另有余高。 | 塔脚为驱动端，顶层为接收端，外侧可辨认上下两站。 | 313 | [哈佛塔楼 22.5 m](https://www.physics.harvard.edu/sites/g/files/omnuum6476/files/physics/files/2021-pound-rebka.pdf#page=4)
彭宁离子阱 `penning_trap` | 原型参照 · 用 BASE-STEP 的 195 × 85 × 165 cm 运输框架作参照，重建为 2 × 1 × 2 格。后排是独立机架，未把离子阱放大至房间尺度。 | 电极、低温头与拾取放大器沿工作台分布。 | 83 | [Max Planck · STEP](https://pure.mpg.de/rest/items/item_3697391_2/component/file_3697392/content#page=22)
吴健雄实验低温杜瓦 `wu_cryostat` | 局部示意 · 吴实验史料图给出 41.5 和 46 cm 级的元件间距。缩为桌面工位，以半砖表达亚米级部件。未查得整台杜瓦尺寸，未按运输箱反推。 | 杜瓦旁加接顶部冷头支架与侧向读出窗。 | 95 | [吴实验图](https://indico.cern.ch/event/353123/contributions/833209/attachments/699588/960518/ncp-school2014-part1.pdf#page=10)、[Smithsonian 馆藏](https://www.si.edu/object/wu-experiment-apparatus%3Anmah_700109)
工业伽马辐照掩体 `gamma_bunker` | 房间 · 参考 JMTR 辐照室约 25 m²、高 4.3 m。内室按 5 × 5 格、约 4 格净高设计。折返入口和开顶按参观需要调整。 | 折返入口后有 U 形悬轨和样品架，从上方可看清布局。 | 231 | [IAEA · JMTR](https://www-pub.iaea.org/mtcd/publications/pdf/te-cd-1726/pdf/iaea-tecdoc-cd-1726.pdf#page=40)
深空热真空舱 `mmrtg_chamber` | 原型参照 · 改为立式热真空舱。JPL 测试室圆筒段直径 27 英尺、高 52 英尺，取 Ø8 × 16 格。此为航天环境舱参照，并非特定电源的测试现场。 | 竖舱内增设散热片与热屏，侧面设抽气机组。 | 537 | [NASA · JPL](https://ntrs.nasa.gov/api/citations/19660010341/downloads/19660010341.pdf#page=5)
μ 子透视望远镜 `muography_telescope` | 敏感面 · 火山透视望远镜的 1 m² 有效面取 1 × 1 格。四片面板分别搭在倾斜排列的支架上，层距和框架为教学示意。 | 四片错层探测面通过顶部的符合读出线连接。 | 84 | [Physics Today](https://physicstoday.aip.org/quick-study/looking-at-volcanoes-with-cosmic-ray-muons)
低温精馏塔 `tritium_plant` | 同类参照 · 参考 UKAEA 综述表 8 中 ICIT 试验装置最高 7 m 的低温精馏柱。柱身取 7 格，外框另计，不代表一座完整氚厂。 | 低温塔以剖面展示保温外壳与两层观察口。 | 115 | [UKAEA · 表 8](https://scientific-publications.ukaea.uk/wp-content/uploads/1-S2-0-S0360319923054897-MAIN.PDF#page=14)
奥克洛天然堆 `oklo_reactor` | 地质范围 · 按公开模型的 11–12 m 宽、19–20 m 长、约 1 m 厚矿层，取 12 × 20 × 1 格。坡面与覆盖层为剖视示意。 | 矿层剖面中露出含水夹层，侧面设地质测量架。 | 1,201 | [Oklo 岩层模型](https://atomfizika.elte.hu/akos/orak/modfizszem/cikkek/oklo2.pdf#page=3)
芝加哥一号堆 · CP-1 `cp1_pile` | 范围 · 石墨堆体高 6 格，木架另占 1 格。历史资料对堆高记述有差异，取约 20 英尺的描述。 | 石墨堆旁布置历史展廊护栏、支撑桁架与计数站。完成急停演示后保持停机。 | 348 | [阿贡国家实验室 CP-1 回顾](https://www.anl.gov/article/the-physics-experiment-that-changed-the-world)
加速器质谱仪 · AMS `ams_facility` | 主体 · 参考 LLNL 加速器质谱实验室图示，串列加速器本体取 15 格长。两侧留有独立注入与分析支路。 | 串列筒两侧增加注入支路和分析磁铁。 | 243 | [LLNL · CAMS](https://www.llnl.gov/file-download/download/public/20626#page=3)
小角中子散射束线 `neutron_sans` | 基准 · 主束线全长 30 格，右侧为探测筒，样品站在两段之间。 | 主轴分为准直、样品台、探测器滑座三段，侧面留观察窗。 | 170 | [NIST 30 m SANS](https://www.nist.gov/ncnr/ngb-30m-sans-small-angle-neutron-scattering)
超冷中子磁阱 `ucn_bottle` | 局部示意 · 参考 PSI 的 1 m 长玻璃储存瓶。中间瓶段取 1 格长，读出装置及支架单独表现。细管直径为可见性放大。 | 储存瓶两侧配成对端部组件、支座和观察窗。 | 91 | [PSI 储存实验](https://pmc.ncbi.nlm.nih.gov/articles/PMC9170659/)
μ 子 g−2 储存环 `muon_g2_ring` | 基准 · 储存环中心线直径 15.24 格，跨环设检修桥。 | 储存环内侧增加分布式读出站，跨环桥下保留通路。 | 599 | [费米实验室 50 英尺储存环](https://muon-g-2.fnal.gov/key-contribution-from-brookhaven.html)
ALPHA-g 反氢重力塔 `alpha_g_tower` | 竖直阱 · ALPHA-g 的竖直阱长约 3 m，取连续 3 格。底座、吊架和管口单独计高。 | 竖直阱后方设观察窗，两端布置对称支架。 | 109 | [ALPHA · 实验论文](https://alpha.web.cern.ch/sites/default/files/publication/Thesis_PeterGranum.pdf#page=64)
引力波干涉仪 `ligo_kilonova` | 可延展 · 两条教学臂先建到 64 格。两臂分别追加 41 段，每段延伸 96 格，两个末站的中心距转角各 4,000 格。中间站沿用旧结构。 | 转角光学平台与两臂端部增设悬挂件，联锁覆盖初始两臂。 | 434 | [LIGO 每臂 4 km](https://www.ligo.caltech.edu/page/what-is-ligo)
太阳中微子探测器 `solar_core_lab` | 基准 · 外支撑球直径 14 格、内层 9 格。只以外球直径为尺度参照。 | 外侧支撑拱内可见透明内球与读出支架。 | 1,015 | [Borexino 不锈钢球 13.7 m](https://borex.lngs.infn.it/Thesis/Alessandra.Re_PhD_Thesis.pdf#page=54)
医用回旋加速器 `medical_cyclotron` | 磁体与房间 · PETtrace 裸磁体 1.9 × 1.7 × 2.1 m，按 2 × 2 × 2 格放置。机房净地面按 8 × 6 格，墙高 3.5 格。两旁屏蔽与后排机柜另计。 | 自屏蔽磁体侧面分设靶口和仪器架，留出检修位置。 | 148 | [GE PETtrace 裸磁体 1.9 × 1.7 × 2.1 m](https://www.gehealthcare.com/content/dam/gehc/global/support/site-planning/documents/PETtrace-800-series-PETtrace-Kunpeng-Site-Planning-Guide-PIM-2102960-100-29-ds-en.pdf#page=32)
熔盐化学回路 `msr_chemistry_loop` | 同类参照 · 以 MSRE 小型容器约 1.52 × 2.44 m 和换热器约 8 英尺的筒段为尺度，容器取 2 × 2.5 格，换热段长 3 格，连接关系仅作示意。 | 容器与换热段间补上回路、检视窗和独立柜。 | 74 | [ORNL · 容器](https://www.ornl.gov/wp-content/uploads/2026/10/3445605368241.pdf#page=71)、[ORNL · 换热器图](https://info.ornl.gov/sites/publications/Files/Pub22387.pdf#page=35)
偏滤器试验台 `divertor_testbed` | 局部示意 · 参考 ITER 部件图约 3.5 × 2.3 m 的投影，按 4 格节距、3 格宽的独立模块布置，高 2.5 格。端部升起，非整个环形偏滤器。 | 试验模块增加支脚、倾斜端面和上方扫描头。 | 119 | [ITER 组件示意图约 3.5 × 2.3 m](https://www.iter.org/sites/default/files/media/a1_iter_divertor.pdf#page=1)
锗探测器阵列 · LEGEND `legend_ge76` | 共用设施 · 采用 GERDA 低温系统的公开尺寸，水箱直径 10 m、高 8.3 m，低温筒直径 4 m。取 Ø10 × 8 和 Ø4 格。探测器串作局部示意。 | 观察缝内可见悬挂盖下方成串的探测器。 | 443 | [LNGS · GERDA](https://www.lngs.infn.it/en/gerda)
氙离子推力试验舱 `nep_thruster_bay` | 基准 · 水平真空舱直径 5 格、长 18 格，推力器位于近端。 | 真空舱前端设对称支座，横向筒段增设三排侧支架。 | 362 | [NASA VF5 4.6 × 18.3 m](https://www.nasa.gov/glenn/glenn-expertise-labs-and-test-facilities/electric-propulsion-and-power-laboratory/)
碎裂弹丸注入器与托卡马克 `spi_mitigator` | 局部 · 按 ITER 约 30 m 级低温容器设置 30 格外径、29 格高的开口主体。新增环廊、起吊梁，注入器本身为示意。 | 截面处增设注入端口、诊断头与双支柱。 | 10,728 | [ITER 低温容器约 30 m 级](https://www.iter.org/machine/cryostat)
3 T 核磁共振室 `mri_3t_suite` | 孔道 · MAGNETOM Vida 机罩间长 186 cm，孔径 70 cm。按进深 2 格、孔径 1 格建造。外壳和病床按可见性调整。 | 磁体开口一侧分设梯度柜、服务管线与射频屏。 | 168 | [Siemens · Vida](https://www.siemens-healthineers.com/en-ca/magnetic-resonance-imaging/3t-mri-scanner/magnetom-vida)
放射生物学微束室 `radiobiology_lab` | 竖直束线 · 参考哥伦比亚大学微束装置论文的 4 m 竖直束线，取 4 格。上方样品台另配通行阶梯和显微镜。 | 样品台旁增加立柱、横梁与光学读出窗。 | 110 | [Columbia · 微束装置](https://www.columbia.edu/~gr6/papers/nimb6.pdf#page=1)
钍-229 核光钟 `th229_nuclear_clock` | 同类参照 · 参考 1.2 × 2.5 m 标准光学平台，取 1 × 3 格。样品实际为毫米级，游戏读出件和机柜均为示意，未确认特定实验室全台布局。 | 光学平台上布置端镜与垂直分支，分开样品端和读出端。 | 96 | [Thorlabs 光学台](https://www.thorlabs.com/catalogpages/Obsolete/2016/T48VN.pdf#page=3)、[核钟实验](https://www.nature.com/articles/s41586-026-11084-4)
重水生产塔 `heavy_water_tower` | 双塔 · 按萨凡纳河历史设施首级双塔高 120 英尺，直径分别 11、12 英尺，改为两塔均高 36.5 格，直径 3 和 4 格。 | 双塔中间增加检修井，四层连廊设护栏。 | 1,056 | [Savannah River Site](https://www.srs.gov/general/about/50anniv/Chapter%2012.pdf#page=8)
无中子聚变 · FRC `aneutronic_frc` | 主体 · TAE 的 Norman 公开外包约长 24 m、高 7 m，轴段取 24 格，最高框架 7 格，收窄两端线圈。 | 两个错位注入头接入水平试验舱。 | 373 | [TAE · C-2W](https://tae.com/faq-company/)
核能海水淡化厂 `nuclear_desalination` | 单元 · 参考 IAEA 垂直多效蒸馏塔方案，单元四塔高 39 m，直径 9 / 11 m。按 2 × 2 塔组和两种直径搭建，未铺开完整厂区。 | 四塔中一座开观察窗，显示叠层蒸馏盘。 | 5,754 | [IAEA · VTE-MED](https://www-pub.iaea.org/MTCD/Publications/PDF/te_1444_web.pdf#page=74)

原型对照可另见 [ITER 低温容器](https://www.iter.org/machine/cryostat)、[LIGO 干涉仪](https://www.ligo.caltech.edu/page/ligos-ifo)和 [Fermilab 储存环](https://muon-g-2.fnal.gov/how-does-muon-g-2-work.html)。教学数值的适用范围见[模型说明](PHYSICS.md)。
