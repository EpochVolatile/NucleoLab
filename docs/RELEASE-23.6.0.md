# 23.6.0 · 可运行的实物比例教学堆

## 新场地

1. 在平坦空地面对拟建场地，运行 `/nucleolab scale pwr_plant size`。占地以玩家脚下和朝向为准，需保持场地加载。将命令中的 ID 换成下表任一机型。
2. 用 `/nucleolab scale pwr_plant` 建造。正面台阶上方就是唯一的新主控制台，向前 4 格、向上 1 格。左侧为管线和动力设备。建造命令需要相应权限，运行时可以直接用生存角色操作。
3. 右键控制台查看机型、游戏读数和转速。停机、启机、急停、复位等沿用既有界面。具备相应部件的机组另有排空演示或在线换料按钮。型号固定，不能通过切换介质把一座机组变成另一座。
4. 机组每 5 个游戏刻核查主体和连接。缺件时停止，控制台显示所需方块和 XYZ。按原材质与位置补回，等状态更新后手动启动。急停或排空状态需要先复位。区块未加载时暂停，不强制加载。汽轮机与冷却塔也有各自的结构识别，若提示的是控制器或集水池，应一并检查相连结构。

## 已有存档

23.5 的展品、右侧教学回路、原版自由拼装堆与旧演示命令继续可用。打开世界不会搬动建筑或自动覆盖方块。

要升级原展品，回到 **原建造点** 并保持当时朝向，先查询 `size`。原点在入口正中石英台阶向外一格，与台阶底部等高。确认左侧有足够空地后，使用 `/nucleolab scale pwr_plant upgrade`。建议先备份自己的世界。升级会替换原展品对应部件并新增左侧设备，右侧旧回路继续独立工作。若旧展品已改建、区域有障碍、其他生物、容器或未加载区块，命令会拒绝施工并报告位置。也可以直接在新空地建造。

正面控制台下的带釉陶瓦与其后方的涂蜡雕纹铜块共同标识图纸。重放控制台时，面向堆体从入口一侧放置。已绑定的控制台拆掉标识后会报缺件，不会转入普通自由拼装模式。

## 比例及联动范围

以玩家高 1.8 格、每格约 1 m 为参照。以下尺寸只对应指定实物或公开方案的部件。模型在半砖或整格精度下取近似。界面三项尺寸依次表示参考主体的宽、高、深（方块包围范围），不含附加平台、管线和厂房。HTR-PM 标示单模块，屏幕故障坐标使用世界坐标。

机型与 ID | 可核对的尺寸 | 实机表达 | 资料
---|---|---|---
压水堆 `pwr_plant` | AP1000 · 筒身内径约 4.04 m、高约 12 m。4 格净腔，高 12 格。 | 正面剖窗展示分区模块与上部驱动，保留两侧夹套。左边为增压和换热教学回路。 | [AP1000](https://aris.iaea.org/api/DSR/Download?DSRRequestId=4#page=15)
沸水堆 `bwr_plant` | 英国 ABWR · 压力容器约 Ø7.4 × 21 m。Ø7 × 21 格。 | 高筒体内分层展示模块与上部隔板，管道直接连接汽轮机。底层方块尺寸与执行机构作教学简化。 | [英国 ABWR](https://www.onr.org.uk/media/nv3pdrmg/uk-abwr-gda-dac-assessment.pdf#page=21)
熔盐堆 `msr_plant` | 橡树岭 MSRE · 小型实验容器 Ø5 × 8 英尺。Ø2 × 2.5 格，旁配回路架。 | 小型容器带独立支架、排空演示件和接收槽。通过控制台测试排空和复位。 | [橡树岭 MSRE](https://www.ornl.gov/wp-content/uploads/2026/10/3445605368241.pdf#page=71)
钠冷快堆 `sfr_plant` | Superphénix · 池式主容器 Ø21 × 19 m。Ø21 × 19 格。 | 宽池体上部有环形平台与多组顶盖件，剖窗可见纵向模块和侧列。中间换热段连接独立蒸汽发生器。 | [Superphénix](https://clis-bure.fr/wp-content/uploads/2026/01/Rapport19-mai2025.pdf#page=87)
重水堆 `phwr_plant` | CANDU · 含端部屏蔽约 Ø8 m，轴长 6 m。水平布置 Ø8 × 6 格。 | 水平筒体保留端环，剖面展示成组的横向通道。侧方换料设备同步到控制台。 | [CANDU](https://www-pub.iaea.org/MTCD/Publications/PDF/trs281-64392983.pdf#page=134)
高温气冷堆 `vhtr_plant` | HTR-PM · 单压力容器内径 5.7 m，高 25 m。双模块各 6 格净腔，高 25 格。 | 两座立式模块分别检查，共享中部设备和动力岛。任一侧缺件都会中断整台机组，高温工位可接收游戏产物。 | [HTR-PM](https://aris.iaea.org/Publications/SMR_catalogue_2024.pdf#page=159)
石墨通道堆 `rbmk_plant` | RBMK-1000 · 公开图示堆芯 Ø11 × 7 m。Ø11 × 7 格，外围支架另计。 | 短柱体上方是通道盖和检修架，侧面显示堆内模块。修正直连汽轮机已识别却无法发电的问题。 | [RBMK-1000](https://report.rosatom.ru/go_eng/rosenergoatom/go_rosenergoatom_2013/go_rosenergoatom_2013.pdf#page=79)
铅冷快堆 `lfr_plant` | ALFRED 方案 · 主容器内径 8 m，高 10.7 m。8 格净腔，高 11 格。 | 保留池式剖面、顶盖和支承柱，教学回路还会检查加热器是否在位。 | [ALFRED 方案](https://www.ricercasistemaelettrico.enea.it/archivio-documenti/send/111-report-2015-progetto-b-3-1-lp-2/3590-raccolta-delle-lecture-del-workshop-tematico-lfr-gen-iv-stato-attuale-della-tecnologia-e-prospettive-di-sviluppo.html#page=138)
气冷快堆 `gfr_plant` | ALLEGRO 概念图 · 容器 Ø3.2 × 14 m。Ø3 × 14 格。 | 窄高容器配两侧夹套、内部模块、顶置驱动和高温工位。原型属于概念方案。 | [ALLEGRO 概念图](https://nucleus.iaea.org/sites/INPRO/df12/Presentations/011_h._kim_development_and_world_wide_cooperation.pdf#page=20)
超临界水堆 `scwr_plant` | 美国 SCWR 概念设计 · 外径 6.3 m、高 12.4 m。Ø6 × 12.5 格。 | 立式主体、外接立管和增压设备采用分色表达，左边的直连回路通往汽轮机。 | [美国 SCWR 概念设计](https://inldigitallibrary.inl.gov/content/uploads/50/2026/04/2699863.pdf#page=3)
船用反应堆 `naval_reactor` | 民用破冰船 RITM-200 · 压力容器 Ø3.4 × 7.5 m。Ø3 × 7.5 格，仅参照民船外形。 | 按民用破冰船参考外形保留底架和吊梁。运行采用模组的紧凑型教学参数，未复刻实船内部。 | [民用破冰船 RITM-200](https://aris.iaea.org/Publications/SMR_Book_2020.pdf#page=67)
镁诺克斯堆 `magnox_plant` | Calder Hall · 钢质压力容器 Ø11.3 × 21.5 m。Ø11 × 21.5 格。 | 保留两侧高夹套与上跨连接，正面展示内部模块。侧置换料设备可在游戏中操作。 | [Calder Hall](https://www.onr.org.uk/media/s1pgw2yl/stress-tests-301211.pdf#page=25)
小型模块堆 `smr_plant` | NuScale · 模块外层安全容器最大 Ø4.6 × 23.2 m。外包 Ø5 × 23 格。 | 细长一体式壳体内可见换热示意段和顶部组件，使用游戏内自然循环模型，无外置主泵。 | [NuScale](https://www.nuscalepower.com/hubfs/NPM-technical-specifications.pdf?hsLang=en#page=2)
历史生产堆 `production_reactor` | Hanford B 馆藏 · 石墨体宽高 10.97 m，进深 8.53 m。11 × 11 × 9 格，外框另计。 | 保留历史馆藏堆正面纹理和横向通道示意。该机组仅向冷却塔散热，无汽轮机、电力输出或生产工艺模拟。 | [Hanford B 馆藏](https://www.nps.gov/articles/000/manhattan-project-science-at-hanford.htm)

控制台只在已核对的堆体、部件和实际管网连接上推进模拟。13 种机组向左侧汽轮机和储能方块发送游戏能量，历史馆藏堆只显示热量与散热。附属汽轮机沿用 5 × 5 × 15 格教学机组，冷却塔为底部约 15 格、高 21 格的游戏模型。没有为全部原型核实配套厂房、各层内部和管道的实物尺寸。

内部剖面参考了[加拿大核安全委员会对水平通道的介绍](https://www.cnsc-ccsn.gc.ca/eng/resources/fact-sheets/pressure-tubes.cfm)、[国际原子能机构的 HTR-PM 机组条目](https://aris.iaea.org/publications/SMR_Catalogue_2024.pdf#page=159)及[美国国家公园管理局的历史馆藏虚拟参观](https://home.nps.gov/mapr/learn/photosmultimedia/hanford-b-reactor-virtual-tour.htm)。通道、驱动、供热工位与剖面颜色表达教学功能。游戏燃料图标、等效分组、温度、压力、功率和能量属于教学模型，不能据此推断真实设备的工程布局或操作条件。
