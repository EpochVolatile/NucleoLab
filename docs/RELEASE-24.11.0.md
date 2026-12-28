# 24.11.0 · 从探头到读出 / Detectors and readout

以一格约一米、站立玩家高 1.8 格为参照。仪器网格每像素 6.25 厘米，毫米级电极和芯片在夹具内放大。表内毫米数字来自参考设备。实际对比时要分清敏感区、封装、读出箱和展台的尺寸。

## 探测器园　`/nucleolab detector_park full`

从入口向左看气体台，右侧是半导体台。台面高 0.625 格，探头和夹具在台面上方。读出单元高约 1.19 至 1.44 格。装入探测器时紧凑测试台随探头改变，取出后回到原台面。旁边的读出单元是该工位的固定展陈，操作原方块即可。

| 工位 | 实物尺度 | 识别要点 |
|---|---|---|
| 电离室 | [PTW Farmer 30013](https://www.ptwdosimetry.com/en/products/farmer-ionization-chamber-30013-waterproof) 空腔长 23 mm，半径 3.05 mm | 竖直腔体、绝缘基座、集电极与独立静电计 |
| P-10 正比管 | [LND 4911](https://www.lndinc.com/products/x-ray-proportional-counters/4911/) 最大长度 152.4 mm，有效长度 57.2 mm | 以同类气流计数器为参照，横置剖管、两端接头、阳极丝与脉冲显示。外形改用圆管示意 |
| GM 计数器 | [Ludlum 44-9](https://ludlums.com/component/hikashop/product/model-44-9) 整探头约 4.6 × 6.9 × 27.2 cm | 扁圆探窗、护网、侧柄和圆形计数表 |
| 硅面垒 | [ORTEC 结构分类](https://www.ortec-online.com/resources/selection-guides/si-charged-particles-research)及[α 谱实验](https://www.ortec-online.com/-/media/ametekortec/fourth%20edition%20experiments/fourth-ed-4.pdf?la=en#page=3)中 50 mm² 级敏感面 | 圆形电极、外部保护圈、真空接口。面积作同类对照 |
| 硅 PIN | [Hamamatsu S3590-09](https://hep.hamamatsu.com/jp/en/products/S3590-09.html) 感光面 10 × 10 mm | 方形硅片、陶瓷座、两列焊盘、悬臂探针和显微架 |
| CVD 金刚石 | [PTW microDiamond](https://www.ptwdosimetry.com/en/products/microdiamond) 敏感区半径 1.1 mm、厚 1 µm | 取敏感层作尺寸参照，游戏的加热夹台、铜鳍片和读出器为高温实验示意 |

四处 MCA 沿用原铅室和菜单，在朝向玩家的控制面上分开读出模块。铅室是游戏内三格见方的结构，面板按可读性排版。

- NaI 谱仪显示窗和光电倍增管读出参考 [ORTEC digiBASE](https://www.ortec-online.com/products/electronic-instruments/photomultiplier-tube-bases/digibase) 的一体式管座，约 Ø64 × 80 mm。
- 正比计数的铀样工位采用圆形信号端与分排读数。[Amptek MCA-8000D](https://www.amptek.com/Products/multichannel-overview/mca-8000d) 主机约 125 × 71 × 20 mm，供判断电子学箱体尺度。
- 液闪工位采用遮光抽屉和双侧固定条。[Hidex ULLA](https://www.hidex.com/products/liquid-scintillation-counters/hidex-ulla-ultra-low-level-lsc) 可使用 20 mL 瓶。未将实物的整套计数机构塞入游戏抽屉。
- α 谱工位设置独立的前放和偏置面板。参考 [ORTEC Alpha Mega](https://www.ortec-online.com/products/systems/alpha-spectrometers/alpha-mega) 可容纳的最大样品直径约 106 mm。

## 谱仪与半导体表征馆　`/nucleolab advanced_lab full`

左侧纵向厂房容纳水平区熔舟和立式浮区炉。中厅有遮光挡板、深色圆顶和局部照明。右侧为横向采光的平面读出间。沿用原控制台、样品槽、三种谱仪探头和束斑读出逻辑。后方剖面展示内部结构，未增加物料槽或装配门槛。

| 位置 | 实物资料 | 游戏轮廓与取舍 |
|---|---|---|
| 硅浮区炉 | [PVA TePla FZ-35](https://www.pvatepla.com/products-technologies/crystal-growth/float-zone/fz-35/) 宽 3.80、深 4.05、高 11.55 m，晶体直径上限 200 mm | 分段实测 3.75 × 4 × 11.5625 格。双导柱、上下轴、线圈和熔区开窗。外围辅助系统未按厂区平面复建 |
| 锗区熔 | [APS 锗区熔实验](https://meetings-archive.aps.org/dnp/2011/ea/90/) 约 60 cm 长锗锭平置于石墨舟 | 锭段约 0.625 格。感应圈、支承和导轨一并展出，整台约 2.875 格长 |
| CZT | [Kromek GR1](https://www.kromek.com/images/download1/GR1_User_Guide.pdf#page=2) 晶体 10 × 10 × 10 mm | 方晶、接触片和带孔准直架 |
| LaBr₃ | [Mirion](https://www.mirion.com/products/technologies/spectroscopy-scientific-analysis/gamma-spectroscopy/detectors/scintillation-czt-detectors-accessories/labr3-15-x-15-lanthanum-bromide-scintillation-detector) 晶体直径和长度各为 1.5 英寸 | 横卧闪烁晶体、光学耦合层和开窗倍增管，倍增级简化 |
| SDD | [Amptek FAST SDD](https://www.amptek.com/Products/x-ray-detectors-overview/fastsdd-x-ray-detectors-for-xrf) 可选 25 mm² 芯片 | 冷指、散热片、样品托盘与下视探头。正面仍可换样 |
| 三层 GEM | [CERN 原型](https://indico.cern.ch/event/266823/contributions/596121/attachments/476459/659310/GEM_geom_performance_v3.pdf#page=5) 有效区 10 × 10 cm。[GDD 箔片](https://gdd.web.cern.ch/gem-gettinggems) 用 50 µm 聚酰亚胺，两面各 5 µm 铜 | 分开展示入口、三张孔箔和 XY 读出平面，共 3.5 × 2.625 × 2.5 格。孔距和层距均放大 |

## 仪控园　`/nucleolab ic_campus full`

右侧依次是成形放大、PET 符合和宇宙线反符合。切换模式时，单侧显示、双路探头、上方反符合板和前面板接线随之改变。参考 [ORTEC 4001A/C](https://www.ortec-online.com/products/electronic-instruments/nim-power-supplies-and-bins/4001a-and-4001c) 空箱宽高深约 48.3 × 22.2 × 27.3 cm，中央箱体取 8 × 4 × 5 像素，即 50 × 25 × 31.25 cm。小车、外接探头和示意电缆单算。

## 存档 / Compatibility

原注册名、配方、方块实体及库存格式保留。新的外观属性缺省为旧外壳。已建园区不自动施工，换件或调节模式可刷新对应面板。手动展开的大型落地台和紧凑园区原有场地布局保留。新增剖面沿用既有分段方块，旧页码和槽位保持不变。

Use a fresh site for the new halls. Existing machines retain their inventories. Reference sizes apply to the named components. The silicon tower and NIM chassis use near-life-size envelopes, while the small sensors, internal contacts and foil spacing are enlarged for visibility.
