# 25.2.0 · 巡迹号与长夜值守 / Traverse and the night shift

## 带三次读数回家

先把车停在 A 点。抬头看路牌，前面两个白色停车带相隔 16 格。第一次测量时，车上已经带着电池。你觉得读数最高的是哪一处？测完 B 再到 C，比较两个圆筒朝向车道的一侧。

有命令权限时可在开阔平地试用 `/nucleolab demo lunar_outpost`。面朝前方，站在路口，前面留出 45 格，左侧留 16 格，右侧留 6 格。圆顶上方要有 9 格净空。营地会检查建筑和道路的占位，有障碍时移到空地再试。这里是地球上的模拟营地，命令不会把你送往另一个维度。

1. 在圆顶外标着 A → B → C 的木桶取一块记录板，每人一块。用空手点车架、车轮或天线。先上车的人驾驶，第二个人坐观测位。一个人也能完成任务。两人同乘时若驾驶员掉线，车会先停下，由观测员接手。离线者在车旁重新登录。单人驾驶时按原版方式随车保存。
2. 切回记录板，在 A 点停稳后对空使用。用移动键转向、前进或倒退，跳跃键制动，潜行键下车。车上右上角的仪表显示角色、车速、总里程、储能和电池当前输出。车轮着地并停稳后才能记录。狭窄处可以倒车驶出。贴墙时可按住倒车和转向，车轮先回正脱离墙面，再开始转弯。
3. 让车辆中心停在 B、C 各自的白色停车带，再测两次。每个有效测点从车里扣 24 FE。车上两人可各用自己的板。三点须在同一维度，按车辆所在方块的水平坐标两两至少间隔 12 格。升高车道不会产生新的水平间隔。
4. A 为对照站，B 侧放有游戏 γ 校准源，C 在源与车道间加了铅屏。返回圆顶，把满板交给通电的记录终端，空手查看坐标、剂量率和三根比较条。条长以这一趟的最大值为准。若峰值出乎预期，先查停车位置、附近的源和车载电池。取出记录板可在物品提示中查看维度，和纸一起合成会清空全部测点。
5. 试一次夜班。终端设置为暂停外送，等已付费的灯光熄灭，观察本地记录时间是否继续增长。重新外送后等几秒，工作灯和工矿灯会分批亮起。让终端连续记录 1,200 个世界刻，再打开它。

## 生存自建

手札蓝图第 23 页有五张操作卡。以下配方均为无序合成，勘测车和终端出厂为空。

| 产物 | 原料 |
| --- | --- |
| 巡迹号双座勘测车套件 | 矿车、铁栏杆 ×2、皮革 ×2、铜锭、配电干线、指南针、红石粉 |
| 野外测线记录板 | 书、铜锭、红石粉、玻璃板、盖革计数器 |
| 远征站记录终端 | 配电干线、铁栏杆、铁锭、红石比较器、铜锭、时钟、红石粉、玻璃板 |
| 空白记录板 | 任意一块记录板、纸 |

从[孤网储能架](RELEASE-25.1.0.md)取一个有电的抽屉。在干燥的 3 × 5 平地中央对地面使用套件，车头朝你的正前方，四只轮子都要有支撑。将抽屉装进停稳的空车即可出发。再从[同位素工坊](RELEASE-24.31.0.md)带一枚密封电池，车停着也能给抽屉充电。Ni-63、C-14、H-3 使用扁平直转换卡匣，Pu-238、Sr-90、Am-241 使用带散热片的热电模块。低输出型号需要长时间补电。电池和储能抽屉分工不同，单独装电池不能开车。

停车并让两人下车。如果车门两边是墙，系统还会检查保险杠外和前后轮之间能站人的空位。潜行空手逐次操作，依次取回抽屉、电池和车架。电池保留原批号和年龄，抽屉保留整 FE。车辆能越过有净空的一格台阶，转弯时车尾会摆动。遇水、低顶、前车或尚未就绪的区块会停驶。若车辆陷在浅水里，先离座，在有落脚点且车轮着地后回收部件。

给记录终端装一枚电池或一个有电的抽屉。记录仪消耗 0.02 FE/t。满抽屉 24,000 FE 单独足够记录 50 个游戏日。只有装入抽屉才能向外供电。把[照明配电箱](RELEASE-25.0.0.md)设为相邻取电，贴住终端背面或底面，两面合计最多 64 FE/t。默认保留 25% 给记录仪，外部负载无法取得这部分电量。比较器显示抽屉余量。面板的剩余时间只估算记录仪，达到预测上限时显示 100+ d。

区块离开加载范围后，到下一次加载时按经过的世界刻补算本地发电和记录。停服期间不计时。远处不会因此点灯、增加测点或生成出行里程。操作者可取回终端内的实物，联机时请先约定谁来保管。四项成就分别记录驾驶、完成测线、交还记录板、查看连续值守的玩家。

## A three-stop survey

Try `/nucleolab demo lunar_outpost` on clear, flat ground. Allow 45 blocks ahead, 16 to the left, 6 to the right and 9 vertically. This is an Earth analogue. The rover, slate and recorder can also be crafted in survival. See blueprint page 23.

1. Take a slate per person from the barrel beside the hatch. Board empty-handed. The first rider steers. Use movement keys, Jump to brake and Sneak to leave. One player can do both jobs.
2. At rest on the white stripe at A, use the slate in the air. Repeat at B and C. Each accepted reading costs 24 FE. The centre block of the vehicle determines the coordinates. All three stops must share a dimension and each pair must be at least 12 blocks apart horizontally.
3. A is a control. B has a game gamma source. C adds a lead screen. Return to the dome, insert the finished slate into the powered recorder and open it empty-handed. The bars show relative readings within this trip. The field includes the onboard source. The slate keeps the original dimension. Crafting it with paper erases every reading.
4. Pause export, wait for the paid light intervals to end, then resume. The local recorder can stay online throughout. Inspect it after 1,200 consecutive world ticks. Driving 16 m with a generating cell, completing a survey, depositing a slate and checking a long run are four separate personal goals. If the driver disconnects with a passenger aboard, the rover stops and the passenger takes the wheel. When sharing a rover, you log back in beside it. A lone rider saves with the vehicle. Equipment in the shared station can be retrieved by another operator.

| Shapeless craft | Materials |
| --- | --- |
| Rover kit | Minecart, two iron bars, two leather, copper ingot, power trunk, compass and redstone dust |
| Field slate | Book, copper ingot, redstone dust, glass pane and Geiger counter |
| Outpost recorder | Power trunk, iron bars, iron ingot, comparator, copper ingot, clock, redstone dust and glass pane |
| Fresh slate | A slate and paper |

Use the kit on the centre of a dry 3 × 5 pad. Fit a charged drawer from the [island grid](RELEASE-25.1.0.md). Add a sealed direct or thermoelectric cell from the [isotope workshop](RELEASE-24.31.0.md) to recharge while parked. The drawer supplies the motor and the survey. Keep clear of low roofs and water. When backing away from a wall with steering held, the wheels stay straight until the tyres clear the wall. In a narrow bay, the exit search also checks beyond the bumpers and between the tyres. On firm ground, park, vacate both seats and sneak-use an empty hand to recover the drawer, cell and chassis in that order.

The recorder consumes 0.02 FE/t. A full 24,000 FE drawer lasts 50 game days on its own. An installed cell can also run the logger directly. Fit a drawer for export to a [light feeder](RELEASE-25.0.0.md) at the back or underneath. Both ports share 64 FE/t with a default 25% reserve. A comparator reads the drawer. The forecast covers the recorder alone, up to 100 game days. Local generation and logging catch up on return. Remote lights, movement and surveys receive no retroactive credit. A stopped server accrues no time.

## 尺寸与取舍 / Scale and interpretation

| 参照 | 在游戏中怎样使用 |
| --- | --- |
| [NASA 阿波罗月球车](https://nssdc.gsfc.nasa.gov/planetary/lunar/apollo_lrv.html)与[阿波罗 16 号任务资料第 109 页](https://www.nasa.gov/wp-content/uploads/static/apollo50th/pdf/A16_PressKit.pdf#page=109) | 车架长 3.10 m、轴距 2.30 m、轮距 1.80 m、轮径 818 mm、胎宽 230 mm、满载离地 360 mm。车身以 1.14 m 高为参照，座椅上沿取整至 1.153 m，另加后置天线和电源。实际阿波罗车使用电池供电。 |
| [NASA 毅力号动力系统](https://science.nasa.gov/mission/mars-2020-perseverance/rover-components/)与[热电机外廓资料](https://www.nasa.gov/wp-content/uploads/2024/01/dragonfly-final-ea-july-2022.pdf#page=18) | 热电机以约 Ø640 × 660 mm 为外形参照。车辆横放、终端直立。毅力号以充电池缓冲峰值需求，游戏使用可拆装的 [442 × 420 × 161 mm 抽屉](https://en.pylontech.com.cn/products/c23/134.html)。直转换盒、接口与仪表均按游戏操作设计。 |
| [夏威夷 HI-SEAS](https://astrobiology.nasa.gov/nai/annual-reports/2014/uh/executive-summary/index.html)与[场地图](https://ntrs.nasa.gov/api/citations/20240010046/downloads/NASA%20BLiSS%20and%20BioMFG.pdf#page=25) | 36 ft 约合 10.97 m，游戏取外径 11 格。借用圆顶和上下层分区，另设拱形入口、地图夹层、工作台、独立碟形天线和外侧测线。现实模拟站采用太阳能。 |

The chassis follows the Apollo LRV proportions. The rear antenna, isotope power module, site layout and cockpit are original game designs. Perseverance provides the analogy for a steady generator paired with rechargeable storage. The 11-block dome borrows its span from the solar-powered HI-SEAS analogue. The speed, FE values, radiation field and service life are [teaching models](PHYSICS.md), with no conversion to hardware ratings or real exposure limits.
