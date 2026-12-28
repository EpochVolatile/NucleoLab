# 24.25.0 · 水池、热室与动力展台 / Pool, hot cell and power exhibits

## 参观路线 / Visiting the exhibits

- `/nucleolab scale pool_reactor size` 预览。去掉 `size` 建造。沿左右两侧宽楼梯上楼，朝前端短边找蓝色标识上方的控制器。换热器、汽轮机和储能方块在前一排。走到下层长边能透过剖视窗观察池底。掀开池壁或堵住水面会触发停机。按控制器报告的坐标补齐原件，复位后重新启动。
- `/nucleolab scale nuclear_apps size` 预览同位素应用厅。前排实机用于发生器洗脱、辐照和两台 RTG 发电。后排是剖面展台。洗脱后从输出槽取一支示踪剂，对生物使用。可用 `demo nuclear_apps` 在原来的一排空间完成相同实验。
- Both new rooms support a non-building `size` preview. Take either staircase to the pool controls. The lower windows show the core. Repair the indicated cell and reset after a trip. In the applications room use the front row to elute a tracer, irradiate a sample or run the two RTGs. The rear cutaways are exhibits.

## 尺度与取舍 / Scale and interpretation

以一格约 1 m、站立玩家 1.8 m 为参照。下列尺寸描述具体原型，不代表同类设备的统一规格。手札中的三至五格池堆仍可按原图建造。

| 场地 | 公开依据 | 游戏表现与限制 |
|---|---|---|
| `scale pool_reactor` 与 `demo pool_reactor` | [华盛顿州立大学历史资料](https://content.libraries.wsu.edu/digital/api/collection/powwows/id/19526/download#page=24)记载长 30 ft、宽 12 ft，池上有可移动桥。[校方近年报道](https://cas.wsu.edu/2022/03/01/new-liner-for-research-reactor-pool/)给出约 25 ft 深。 | 水区长 9、宽 4、深 8 格。双轨上有绞车、吊杆和桥架。桥为静态模型。参观窗、架高的水池与拱顶是展厅设计。教学版保留原有水池与台阶，增设侧管和检修台。 |
| `scale nuclear_apps` 与 `demo nuclear_apps` | [美国国家科学院图 2.6](https://www.ncbi.nlm.nih.gov/books/NBK396163/)所列发生器带屏蔽高 25 cm、直径 13.2 cm，顶部 14.2 cm。[NASA MMRTG 资料](https://science.nasa.gov/wp-content/uploads/2024/02/mmrtg-factsheet-updated-5-18-20-1.pdf#page=2)给出翅片跨度 64 cm、高 66 cm。 | 发生器中柱、提柄和剖开外套合为约 9×11 像素的放大模型，便于看清接口。两台教学 RTG 以约 11 像素翅展表现，不将不同热源说成同一飞行型号。柜后有热室转运剖面、独立屏蔽位和带轮试件架。 |
| `demo fuel_cycle` | [IAEA 乏燃料贮存概览](https://www.iaea.org/topics/spent-fuel-management) | 储存架仍在原玻璃水池中。白色工作面、深色弧形护罩和砖砌高温台分区，一格刻度尺供比较。工位间距为课堂尺度。 |
| `mmrtg_chamber` | [NASA Goddard](https://etd.gsfc.nasa.gov/capabilities/facilities-listing/space-environment-simulator/)的立式环境舱内径 27 ft、高 40 ft，穹顶后移后由吊车装卸。 | 大舱保留约 8×12 格内部空间，后移顶盖、滑轨与试件标尺另建。电源与舱体分别取材。小舱现在为立式开口、分段热屏和托架。 |
| `nep_thruster_bay` | [NASA VF-5](https://ntrs.nasa.gov/api/citations/20140017776/downloads/20140017776.pdf#page=6)直径 4.6 m、长 18.3 m，试验端口约 1.8×2.5 m。 | 大舱保留原有推力头和天平，补端口、两侧抽气泵组和支座。小舱改为卧式长筒，端盖、法兰和支腿与电源舱分开。 |
| `ntr_rocket` | [NASA 历史报告](https://ntrs.nasa.gov/api/citations/19920001919/downloads/19920001919.pdf#page=8)发动机长 272 in、直径 102 in，约 6.91×2.59 m。 | 大厅保留约 7 格长的机体，在上部增加横梁、吊挂和斜撑。教学台增加喇叭形剖面和支架。塔架、悬挂件为示意。 |
| `scale naval_reactor` | [IAEA 民用破冰船 RITM-200](https://aris.iaea.org/Publications/SMR_Book_2020.pdf#page=67)容器 3.4×7.5 m。 | 保留原局部舱段与短轴。舱肋前的独立椭圆人孔、踏板与扶栏以玩家通行为准，不推断整船尺寸。 |
| `demo heavy_water_tower` | [美国能源部历史资料](https://www.srs.gov/general/about/50anniv/Chapter%2012.pdf#page=8)记载成对塔高 120 ft，直径 11、12 ft。 | 五格塔身是缩略展品。冷热两塔用不同管色、塔帽、支承和内部层板。 |
| `demo nuclear_desalination` | [IAEA TECDOC-1444](https://www-pub.iaea.org/MTCD/Publications/PDF/te_1444_web.pdf#page=74)示例每单元四塔，直径 9 与 11 m，高 39 m，七效竖排。 | 四座缩略塔分两种直径，前后排有各自端盖和分层管束。保留平台高差，不模拟蒸发过程。 |
| `demo demo_grid` 与 `climate_station` | [Climeworks Orca](https://climeworks.com/plant-orca)的八个集气模块围绕工艺厅布置。 | 保留现有圆形展厅，补捕集床剖面、架空线路、锅炉与供热管路。电网和气候站沿用原有机器接口。外部管线只说明方向。塔形、数量、间距为游戏设计。 |

`grand_20_sanctuary` 和 `civilization_pavilion` 的紧凑展台使用新舱体和塔组。`frontier_spaceport full`、`applied_nuclear_park full` 同步使用更新的大型设施。旧存档不自动替换玩家方块。原小展台的黄绿色底座和新版黄色底座分别按对应形状校验，拆除底座时已绑定控制器保留原图选择。

The water volume is 9 × 4 × 8 blocks. A 3 × 3 teaching grid drives the existing simulation and power loop. The two chambers, engine, turbine and tower displays use separate visual references. Decks, brackets and classroom cutaways are schematic. The older benches and their exact repair requirements remain available. No installed blocks are rewritten.
