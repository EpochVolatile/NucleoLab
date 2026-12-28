# 24.22.0 · 从发射场到地下室 / Power, targets and measurement

每格按一米、站立玩家按 1.8 米布置。下面的指令都以 `/nucleolab` 开头。新场地应在空地建造。旧地图保留原建筑、朝向、库存和独立控制台，升级不会在已有建筑上补方块。

## 七处参观路线

| 园区 | 操作与去向 |
| --- | --- |
| `frontier_spaceport full` | 左侧电源台后方是月面微堆。抬头看径向散热片，近看斯特林转换端。在面板运行月夜实验，缺件或转向错误会显示第一个异常坐标。ADS 位于 `gif_park full`。答题区在 `frontier_spaceport` 黄黑线右侧。 |
| `accelerator_isotope_center full` | 用独立靶站完成照射，右键黄色通道上的推车，把一枚有产物的靶盒送入右侧热室。推车上下半部都能操作。热室已有输入、未闭合、缺过滤件、推车或展台缺段时，原物品留在靶站。转运后仍要在热室处理并通过质控。顶部输送管继续服务医用回旋机。 |
| `applied_nuclear_park full` | 测氡台后是可进入的花岗岩房间。先测试一次，稍候复测，拨动右墙拉杆再测。青砖上方是空气采样位置。聊天栏显示房间模型，面板上的密封、排风和热回收开关用于独立的假设情景。背面的铁板仍可测试探伤相机。紧凑版还可近看卧式环境舱前的翅片电源。 |
| `quantum_nuclear_lab full` | 入口的结合能台从铁峰吸能案例开始。切换反应后，右键后排电极、参照点或读出屏，比较 Q 值与带符号的质量差。显示的是所选反应的教学值，屏幕上的凹谷示意飞行时间曲线。 |
| `cosmos_antimatter_dome full` | 从展牌可找到 `quantum_nuclear_lab full` 的 ALPHA-g。紧凑版从左到右是竖直捕获区、正交折臂与分层太阳中微子球。独立教室 `demo alpha_g_tower` 和 `demo ligo_kilonova` 同步更新。延长光臂仍在完整版操作。 |
| `grand_20_sanctuary full` | 氙离子试验舱在 `frontier_spaceport full`，近距离教学舱留在 `grand_20_sanctuary`。 |
| `nuclear_medicine_center full` | 接诊台对面有指路牌。核物理竞答、中子截面实验、应急演练位于 `nuclear_medicine_center`。 |

## 实物依据与取舍

- [NASA 概念比较图，第 33 页](https://ntrs.nasa.gov/api/citations/20150021391/downloads/20150021391.pdf#page=33)中 10 kW 斯特林方案约高 4 m。[飞行概念与地面实验对照](https://ntrs.nasa.gov/api/citations/20240013692/downloads/LCF%20Fast-Fission%20Brief.pdf?attachment=true#page=7)用于区分两者。模型取前者的总高，约 4.8 m 的盘径取自游戏面积参数，扇区、支腿和转换端数量为美术设计。面板沿用原教学参数。
- [NASA 的 MMRTG 资料](https://mars.nasa.gov/files/mep/MMRTG_Jan2008.pdf#page=2)给出翅尖直径约 64 cm、长约 66 cm。紧凑园区复用已有八翅片比例件和独立卧舱图纸，机组外廓约 10 × 11 像素。环境舱尺寸为教学布置。
- [IAEA 的靶室与热室转运章节](https://nucleus.iaea.org/sites/committees/Set%20of%20valid%20safety%20standards%20202409/safety%20standards_%20valid%20set/SSG-59%20Radiation%20Safety%20of%20Accelerator%20Based%20Radioisotope%20Production%20Facilities.pdf#page=41)说明两端的联锁关系。推车与圆靶架没有可核对的统一实物尺寸，采用约 1.1 m 把手和约 1.3 m 展示轴心。游戏中点击即交接，推车不运动。
- [EPA 的地下室示意](https://www.epa.gov/sites/default/files/2014-08/documents/buildradonout.pdf#page=33)用于区分地基、立管和排风。游戏用 7 × 5 格房间和连通空气模型，风机控制换气项，管道为示意。房间数值不能用于判断现实场所。
- [CERN 的离子阱图，第 42 页](https://indico.cern.ch/event/1039388/attachments/2249147/3815429/MKowalska-EP-detector-seminar-21-with-backup-slides.pdf#page=42)标高 6.5 cm。台面中间金点高一像素即 6.25 cm，左侧为放大剖面。[ISOLTRAP](https://isoltrap.web.cern.ch/experiment.html)提供电极与飞行时间读出的参考。
- [ALPHA-g 剖面](https://indico.cern.ch/event/932902/contributions/4922248/attachments/2510884/4315530/20220810_What%27s%20the%20Matter%20with%20Antimatter.pdf#page=77)中的螺线管长 3 m、孔径 50 cm。模型按这两项尺寸画出线圈、上下捕获区及中央分析段，外支架按通道调整。
- [LIGO 的两条真空臂](https://www.ligo.caltech.edu/LA/page/what-is-ligo)各长 4 km、管宽 1.2 m。紧凑馆将轴间距缩到 6 与 3 格，管径约 1.25 格，开槽露出分光位置与反射端。[Borexino 设计图](https://www.lngs.infn.it/images/REIS/Annual_Report/annual_report_2004.pdf#page=6)的钢球、尼龙球直径为 13.7 与 8.5 m，紧凑馆用约 4.5 与 2.75 格的教学剖面表示层次。

## Visitor notes

Use `/nucleolab` with each site name above. Add `full` for the research court. In the spaceport, start the lunar demonstration at the console to locate a missing section. In the isotope centre, run the target station and use the carrier to move one capsule into an empty hot cell. Process and check the batch there. The overhead line still serves the cyclotron.

Compare successive room samples at the applied park before and after switching on the fan on the right. Keep the air above the cyan tile clear. The controls on the desk run a separate scenario. In the quantum lab, select a reaction and use the electrode display to compare the model Q value with the signed mass difference. The gold pixel shows the reference height.

The smaller observatory shows the magnet bore, a shortened interferometer and a cutaway solar neutrino detector. The full observatory points to the quantum lab for ALPHA-g. Visit the spaceport for xenon propulsion and the compact medical centre for the quiz, neutron cross sections and emergency drill. Existing builds keep their original layouts. Dimensions of the cart, basement and service supports are illustrative. All readings are educational simulations.
