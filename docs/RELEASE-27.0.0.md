# 27.0.0 · 核工匠心 / The construction crew

Minecraft Java 1.21.1 · NeoForge 21.1.215 · Java 21 · MIT

## 把第一份工单交到村里

在教学池堆旁给储能器充电。带一张核工程绘图台、一块工程委派板、一个工程物料箱和一座双轴蓝图施工炮去村庄。四样都用主世界的普通材料制作。村庄圆顶学校也留出了绘图台的位置。

1. 找一位成年无业村民，让他站在空闲绘图台 8 格内。拿委派板右键绘图台，或者直接右键已有建造师。记住名牌末尾的短编号。安全帽上的条纹表示等级，胸前挂着剂量计。
2. 把施工炮放到工地外侧，上方留一格，后面留出站位和通道。给它接上储能器或外部 FE 供电，把工程物料箱紧贴底座。装入清单上的普通建材。装有物品、改过名字或充过电的方块物品请留在身上。
3. 从手札的全息图纸里选一张图。用 `V` 转向，点地面固定投影。投影原点与炮座应在同一维度，相距至多 32 格。主手切到绑定的委派板，右键炮身或炮头。若只想修复主机，找仪器架里的单机图。
4. 等建造师走到操作席。准星对准炮头或底座看进度，空手点炮读坐标。红石信号暂停，潜行持板点炮撤单。撤单保留已经安装的方块。主手持板潜行点本人可解除自己的委派，先撤销工单、让他下车。
5. 完整装配通过检查后，合格证写入图名、签发人、位置与游戏时刻。校准记录跟随已安装主机，证书可拿去收藏。重放一张已经完成的图不会再扣料、签证或增加经验。

### 第一条晋升路线

| 资质 | 适合接的工单 | 取得条件 |
| --- | --- | --- |
| 可手建 | 教学池堆、换热器、汽轮机、基础化工、通风和初筛、绘图台与炮座 | 直接建，能在开局提供第一批电 |
| 1 级 | 分离塔、PGNA、高压电网、DAC、PET/CT、MRI、SPECT | 签约建造师 |
| 2 级 | 电站反应堆、总装坞、放疗机架、FLASH、医用回旋机、极境微堆 | 2 种图、4 经验、连续安全 2 次 |
| 3 级 | 聚变大厅、DEMO、怀柔 HEPS、CSNS、JUNO、超级神冈与对撞机 | 12 经验、至少 2 种二级及以上工程、连续安全 3 次 |

安全完成分离塔与 PGNA，再交付总装坞、FLASH 和中子照相相关的精密主机，就能取得三级。每种图纸首次竣工可获得工程等级加 1 点经验，例如一级工程给 2 点。受伤会清空连续安全记录。受伤后可通过实际投料的维修积累安全次数，重复图不加经验。资格不足时，先撤销高阶工单，接合适的维修工作，再回来续建。

### 在主世界备料

开局可以用工作台做四件施工工具，直接招募，无需先建完整学校。分离塔需要酿造台，去村庄教堂找。PGNA 用的比较器需要石英，可以通过石匠交易取得石英块，再查模组的石英拆分配方。晋级路线用单机图和 FLASH 图就能走通。先做中子照相机，再从古匣取得稀有核心制作 FLASH 套件。

整座建筑会比单台主机多用装饰材料。下表列出需要格外留意的旧图纸。图名与全息手札的内部编号一致，实际数量以投影清单为准。

| 材料 | 使用它的图纸 |
| --- | --- |
| 诡异木板 | `school` |
| 黑石及磨制、錾制品 | `climate`、`school`、`pwr_plant`、`phwr_plant`、`rbmk_plant`、`scwr_plant`、`production_reactor`、`hall_containment_dome_1to1`、`hall_gamma_bunker_1to1`、`hall_ams_facility_1to1`、`hall_alpha_g_tower_1to1`、`hall_th229_nuclear_clock_1to1`、`class_alpha_g_tower_1to1`、`class_solar_core_1to1` |
| 红色下界砖 | `hall_wu_cryostat_1to1` |
| 末地烛 | `craft_platform`、`hall_alpha_g_tower_1to1`、`heps_ring` |
| 紫珀柱 | `hall_alpha_g_tower_1to1` |
| 沉重核心（主世界试炼密室稀有战利品） | `hall_medical_cyclotron_1to1` |

### 施工中断时怎么查

- **缺料或缺电**　自动化可以向物料箱送入建材，只能抽出空桶。完整套件一次装好，举例说一套输电塔含 190 格，需 6,240 FE。炮座内存 64,000 FE，巨型项目要持续补给。
- **阻挡或未加载**　检查提示坐标。施工会停在玩家方块、人员、越界位置、被占用的工地或不完整套件前。离线、换维度、区块卸载时不补算进度。大型项目需要有人维持炮座、操作员和当前工段加载，可以利用队友或原有区块锚。炮座不会替你强制加载整座园区。
- **健康告警**　工地沿用村庄环境系统，注意通风、空气质量和屏蔽。出现早期提示会减速，进入临床期后停工。查看学校会诊信息，按病灶提示用 PET/CT、MRI 或 SPECT 取得对应患者的报告，再选择游戏内匹配的核药、质子、BNCT 或 FLASH 路线。认准同一位患者、同一次病例，康复后送回操作席。岗位有危险时先排除威胁。游戏分期、时长、数值和治疗结果只用于教学玩法。
- **接送**　主手持绑定的板带路，到停好的双座巡迹号或澄海号旁，让建造师靠到 6 格内，右键载具。驾驶员下船后，建造师会在栈桥旁寻找另一个空位。若唯一落脚点被占，请往旁边走一步。下车前停稳并选平坦、干燥、有净空的出口。水上没有安全码头时建造师会留在船里。驶过传送门后先开出门框。竣工时仍持绑定的板，可以带他返回，暂时带路的时限为 1,200 刻。
- **新载具**　新合成的巡迹号、澄海号套件需要在已校准并接电的载具总装坞装配。分别用 1,600 FE、80 刻与 3,200 FE、140 刻。空手取成品，潜行空手取回投入物。总装坞支持自动输入和成品输出。工序查询器可查这两条配方。

## 旧档和服务端

备份存档，在两端放入同一版 JAR。已经放置的设备、旧档载具及其物品保留使用方式。生存模式重新放置精密设备要用施工图，库存里的旧载具和回收的整车、整船可直接使用。普通玩家不能靠复制他人的委派板接管建造师。创造模式与有权调用的生成命令可直接放置。

在 `nucleolab-server.toml` 的 `[engineering]` 中，`requireEngineerForPrecisionBuilds` 控制精密套件安装及新载具总装要求，`medicalLeave` 控制临床停工，`seekShelter` 控制现场避险。三项默认均为 `true`。既有健康模拟总开关也继续生效。改配置前请备份，在服务器加载更新后的配置后检查开关。

## Field guide in English

Charge a buffer from a hand-built teaching pool. Craft the drafting table, dispatch board, site chest and blueprint cannon from ordinary Overworld supplies. Use the board on a free table near an unemployed adult, or on a construction engineer. Leave the cell above the cannon empty and keep the rear operating position accessible. Place a site chest and power supply directly against the base.

Pin a notebook projection within 32 blocks of the base. Hold the bound board in your main hand and use either half of the cannon. The crosshair readout locates trouble. Redstone pauses the job. Sneak-use the board on the cannon to cancel. Existing parts are retained and checked again on restart. Missing chunks, protected sites, partial kits, obstacles and living occupants pause construction. Keep the operator and the active work area loaded.

Two different safe first-level projects, such as a separation tower and a PGNA sorter, give four points and the second qualification. Try the assembly dock, FLASH and neutron imaging next. Lead engineers need 12 points, two advanced projects and three safe completions. A real injury breaks the safe streak. Paid repairs can rebuild that streak without awarding duplicate experience. Each precision installation carries its own record and yields a signed certificate.

You can hire at a single table and qualify with individual installations. Try the village church for a brewing stand, a mason for quartz blocks and the Overworld quartz recipe for a comparator. Install neutron imaging before FLASH to recover the rare core from an ancient case. Whole buildings can require extra materials. The table above lists plans using warped planks, blackstone, red Nether bricks, end rods, purpur pillars or a heavy core. Allow for travel when collecting decorations.

A hard hat, dosimeter and public status marker identify the crew. Check the school referral board when a specialist needs care. Use the corresponding imaging route and a report for the current patient and episode. Clinical leave pauses the work. After recovery, bring the engineer back to the same station. Health and exposure in this game are fictional educational mechanics.

Hold the bound board to lead the engineer. Use a stopped two-seat rover or vessel within six blocks of the engineer. Find a dry landing and stop before dismounting. The engineer looks for a free spot beside the driver. Step aside on a one-block landing. The passenger stays aboard until a dry space is clear. Keep driving through a portal until the vehicle clears the frame. Newly crafted vehicle kits require a powered assembly dock. Existing vehicles, recovered hulls and pre-upgrade vehicle items remain usable.

Back up your world. Install the same JAR on both sides. Existing installed machines keep their calibration. The three server settings under `[engineering]` default to true. Use `requireEngineerForPrecisionBuilds` to change the installation requirement, `medicalLeave` for clinical work restrictions and `seekShelter` for hazard response. Creative placement and authorised demonstration commands remain available.
