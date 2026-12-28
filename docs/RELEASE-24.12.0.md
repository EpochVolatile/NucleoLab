# 24.12.0 · 探测器剖面 / Inside the detectors

从控制台朝装置看，左、右按玩家的方向计算。用 `/nucleolab scale <名称> size` 查看空地要求，去掉末尾的 `size` 建造。整园用 `/nucleolab <园区名> full`。一格约一米，站立玩家高 1.8 格。尺寸指仪器主体，外侧廊架和展台另计。

## JUNO　`juno_sphere` · 大科学装置园

[中央探测器设计论文](https://link.springer.com/article/10.1140/epjp/s13360-024-05830-8)给出亚克力球内径 35.4 m、壁厚 120 mm 和钢架内径 40.1 m。[高能所介绍](https://english.ihep.cas.cn/juno0815/PPjuno/202508/t20250827_1051453.html)可对照水池与大、小光电管。[运行论文](https://iopscience.iop.org/article/10.1088/1674-1137/ae3dc1/meta)说明了 590 个支承连接点。

沿中央白色阶梯上升 20 格，站在球内看蓝色向心探头。亚克力参考面直径约 35 格，外支承球约 41 格。纬圈、经肋与亮节点展示受力路径，球顶另有三排跟踪器。前方与赤道处剖开，透明带标记内球。仅表现水池下缘和主要受光单元，节点与管数简化。

## 超级神冈　`super_k_tank` · 诺贝尔殿堂

[实验组的探测器说明](https://www-sk.icrr.u-tokyo.ac.jp/en/sk/about/detector/)给出外罐直径 39.3 m、高 41.4 m。[内探测器资料](https://www-sk.icrr.u-tokyo.ac.jp/sk/_pdf/articles/ChristopherRegis_phd.pdf#page=33)给出内径 33.8 m、高 36.2 m，受光面使用直径 50 cm 的光电管。

游戏外罐 39 × 41 格，内光学区约 34 × 36 格。沿桥上行五格，向下看金色碗面，抬头看反向安装的顶阵列。圆筒侧壁只朝水平方向收光。这里展示排空维护状态，开口、贯穿桥和照明用于参观。

## 太阳中微子球　`solar_core_lab` · 宇宙核天体与反物质穹顶

[Borexino 结构图](https://agenda.infn.it/event/1876/contributions/37837/attachments/26234/29999/7-Suvorov.pdf#page=8)给出直径 8.5、11.5 m 的两层尼龙容器及 13.7 m 钢球。钢球上装有 8 英寸光电管。[尼龙容器的支承说明](https://borex.lngs.infn.it/Thesis/A.Pocar_PhD_Thesis.pdf#page=170)展示了约束浮力的绳索。

内外轮廓按上述半径分别绘制，外架约 14 格。入口处看金色内圈与银色外圈的错开剖口，再看轴向灌注管、吊索与小型集光锥。薄膜以开放骨架示意，外侧吊架供展示，不代表原馆建筑。

## 六层对撞桶　`onion_collider` · 大科学装置园、探测器园

[CMS 的尺寸与层序](https://cms.cern/news/cms-publishes-700th-research-paper/)为长 21.6 m、直径 14.6 m。[CERN 分区图](https://cds.cern.ch/record/1196120/files/NOTE2009_008.pdf#page=4)显示五个轮组，每轮十二个方位扇区。

沿光束方向保留长 21 格的原基准，桶径约 14.6 格。近端圆盘抽出并侧移，右上方分段露出径迹层、量能器、磁体和 μ 子系统。左侧的引线与轨道通向后部。原六种教学材料继续参与判定。CMS 中心使用硅径迹器，游戏的 GEM 模块沿用跨实验教学配置。

## 锗阵列　`legend_ge76` · 二十项圣殿

外形参照 [GERDA 水罐](https://www.mpi-hd.mpg.de/gerda/public/2007/c07_baksan_as.pdf#page=6)的直径 10 m、高 9.4 m 和[低温容器](https://www.mpi-hd.mpg.de/gerda/public/2010/t10_berkeley_gerda_sts.pdf#page=47)约 4.2 m 的直径。游戏水罐约 10 × 9 格，低温容器按半径约 2 格布置。站到入口短阶上，能看到铜色吊盘、上下分节的晶体和两圈青色光纤。

[LEGEND-200 项目页](https://legend-exp.org/science/legend-pathway/legend-200)正文提到 12 串，光纤罩图注标注 14 串。本模型采用图注的 14 串配置，不能据此推定某次运行的装载量。[早期设计](https://arxiv.org/pdf/1709.01980#page=5)中的阵列外径约 0.5 至 0.55 m，剖面放大到约 2 m 便于看清。四组可拆铜接头、指示灯及 16 路读数沿用原教学玩法。灵敏度课程仍以吨级目标为背景。

## 展厅与存档

- `megascience_park` 中庭保留 HEPS 的两个实验工位。完整光源另选空地，先用 `/nucleolab scale heps_ring size` 查看范围。
- 新建 `cosmos_antimatter_dome` 将太阳球放在左翼。右侧 LIGO 的两个出口均朝园外。参照 [LIGO 的 4 公里干涉臂](https://www.ligo.caltech.edu/page/ligos-ifo)，保留原 64 格起始段。沿指示牌上的两个方向分别用 `/nucleolab scale ligo_kilonova arm <方向> <转角X> <转角Y> <转角Z> <段号>` 分段延伸。始终使用牌上同一组转角坐标，段号 1–41，逐段到现场加载。第 41 段含端镜和悬挂室。原有场地若被建筑占用，施工会中止。
- 旧装置沿用原底座和检修图。不会自动移动房间、改写库存或补造部件。新版装置的分段朝向和模型都参与结构判定，按巡检提示修好后先复位再开机。

## English field notes

Use `/nucleolab scale <name> size` before building a standalone hall. For a complete campus use `/nucleolab <campus> full`.

| Standalone hall | Campus | Where to look |
|---|---|---|
| juno_sphere | megascience_park | Climb the central stair to see the blue inward-facing tubes and acrylic ribs. |
| super_k_tank | nobel_hall | Compare the horizontal wall tubes with the two opposing end arrays from the service bridge. |
| solar_core_lab | cosmos_antimatter_dome | Follow the separate nylon vessel outlines to the fill axis. |
| onion_collider | megascience_park, detector_park | Walk beside the withdrawn front disk to see the stepped barrel cut. |
| legend_ge76 | grand_20_sanctuary | Compare the enlarged strings and fibre curtains with the four removable readout groups. |

One block represents about one metre. The photographs and drawings show dry cutaways. Sensor counts, supports, cable thicknesses and viewing platforms are illustrative. The Ge installation uses a LEGEND-200 design drawing as a visual reference for the existing tonne-scale lesson. Older installations keep their own repair drawings. Build on a fresh plot to see the new geometry.
