# 26.6.0 · 澄海号的第一次夜航 / A first night on Sounder

## 带两个人，留一张纸

从码头向外开，直到艇底回波显示 **16 米以上**。现在就把艇停稳。先在这片海床取走一枚结核，再把第一条光学线放在这里。向东六格放第二条，回到第一条再向南六格放第三条。回到原点，等三条线开始符合曝光。甲板上就能冲印底片。

### 出发前

| 要准备的东西 | 工作台和用途 |
| --- | --- |
| 澄海号套件 | 反应堆压力容器外壳两件，巨型反应堆容器主控台、U型管蒸汽发生器塔、离心式主循环泵机组、锻钢汽轮机主传动轴、配电干线、橙色染料、铁块各一 |
| 储能电池抽屉与紧凑型舰船核动力燃料柱 | 安装已充电抽屉也能先航行。燃料余量为零后可续装。燃料柱提供最多 96,000 FE 的游戏发电余量，抽屉可存 24,000 FE |
| 测深声呐与采样绞车 | 指南针、紫水晶碎片、铜锭、红石粉、荧光墨囊各一 |
| 每根深海光学探测线 | 三支光电倍增管，加铁栏杆、线、铜锭、玻璃、橙色染料和比较器各一 |
| 观测耗材 | 三枚有余量的镍-63、碳-14 或氚微电池，每根用一枚。另带纸、空玻璃瓶与剪刀。下潜检修前要准备水下呼吸手段 |

在距岸约四格的开阔**水源**上使用套件，船头朝玩家面向的方位。留出至少 3 × 8 格、两格深的水面及桅杆空间。靠近静止的空艇，分别拿抽屉和燃料柱右键装入。空手上艇，先上者掌舵。空艇上潜行空手右键先取抽屉，再次操作可打包剩余燃料和艇体。用团队卡检查权限，潜行使用可切换。重新下水后请复查权限。

### 从甲板操作

| 操作 | 能看到什么 |
| --- | --- |
| 前进、后退和左右方向键，跳跃键刹车 | 两席共享速度、抽屉电量、燃料余量和水深。掌舵者离座立即停艇，另一人接管。潜行下艇 |
| 疾跑键加前进键 | 只在冻海等符合条件的寒冷海域尝试破冰。单层浮冰上方须为空气、下方须为水源，每格 36 FE，恢复水源且无掉落。浮冰以外的致密冰、冰山和受保护区域请绕行 |
| 任一船员手持声呐 | 每 10 刻一次自动测深耗 2 FE。水深超过 4 格时可触发短时探照灯。每个新光斑 10 FE，44 刻后还原水源 |
| 停稳，主手声呐，副手空或拿玻璃瓶 | 空手从合适海床取结核，每个 4 × 4 区域一次，240 FE。玻璃瓶取海样，120 FE。两人共用一次绞车动作，间隔 8 刻 |
| 主手探测线，副手微电池 | 在坚实海床上方下放，需连续 9 格无障碍水源，每根 160 FE。海草、旧装置或生物占位时换个位置 |
| 在已布线的正上方使用声呐 | 副手空着查看读数，拿纸冲印，拿剪刀取出电池，拿新电池为缺电的线补装。下潜后也能在锚座直接操作 |

**小图上北、右东。** 主手持声呐或探测线，靠近已加载的探测阵列时，白点显示艇心与朝向。距离圈半径分别为 4 和 14 格。青色方点表示锚座正在符合曝光或有记录待取，金色表示其他状态。声呐发现前方有冰时先显示冰情。小图只读客户端已有的设备。用准星遥测查看锚座是否缺电、水深不足或尚未成阵。

**怎样拿到第一张底片。** 三边都要在 4 至 14 格之间，投影面积至少 6 格²，任意两座锚的高差不超过 8 格。保持三线有电、完整、加载且有权互联。每根线单独记录 0 到 1,200 点曝光，比较器输出 0 到 15。取走电池会保留已有读数。底片是一条候选事件记录。可配玻璃、金粒和铜锭合成三支标定管。

### 回到岸上

- **锰结核**在分离塔消耗 800 FE。自动化用时 40 刻，得到Ce/La 稀土精矿、高纯稀土/氧化铋原料、镱靶和尾矿。高纯稀土/氧化铋原料加石英、紫水晶碎片得到两份铈掺杂剂。镱靶接原有镥-177 靶站。
- **海水样品**和铁锭进入分离塔，消耗 3,200 FE。自动化用时 160 刻，得到超高纯重水探测介质储罐并退空瓶。重水沿用原有探测路线，也可配玻璃瓶、红石粉和铁锭得到四个氘燃料盒。
- 这两条加工配方均支持数据包。自动化主料槽为 0，辅料槽为 5。供电不足不会先出产物。海水含微量氘，取样深度是任务条件。读数、配方产额和微电池工作阈值见[物理说明](PHYSICS.md)。

## 升级已有世界

先备份世界。客户端与服务器各安装一个版本，使用 Minecraft 1.21.1、Java 21 和 NeoForge 21.1.215。没有新增必装模组。原有 ID 和进度保留。海域在探测时读取，无须重生成世界。新放置且触发放置事件的冰会留下保护记录。旧存档和外部编辑器写入的普通冰没有可靠的建造者记录。经过旧冰路或他人建筑时松开疾跑键。对领地插件的兼容取决于插件是否处理对应事件。

科考艇是两人尺度的水面工作艇。设备布局和热电路线取材于民用破冰船。海床线阵以三颗光学球表现多方向取光。真实设施的尺寸、供电与游戏压缩规则分别列在[参考资料](PHYSICS.md)。本版也减小了变电站循环音在游戏解码器中的首尾跳变。

---

## Field guide in English

**Pack for two.** Craft a launch from two vessel hulls, a Modular Reactor Vessel Controller, U-Tube Steam Generator Tower, Centrifugal Primary Coolant Pump, Forged Steel Turbine Main Shaft, Power Trunk, orange dye and iron block. Bring a Battery Drawer and a Compact Naval Propulsion Core Column. A compass, amethyst shard, copper ingot, redstone and glow ink sac make the sounder. Each string needs three photomultiplier tubes, iron bars, string, copper, glass, orange dye and a comparator. Take three charged Ni-63, C-14 or H-3 modules, paper, a bottle and shears.

**Launch and pilot.** Aim at a water source about four blocks from the pier. Allow 3 × 8 blocks of clear water, two blocks of depth and space for the mast. Fit the drawer and fuel to an empty launch. Board empty-handed. The first player steers. Jump brakes and Sneak exits. Changing pilots resets throttle. Sneak-use the empty launch twice to retrieve the drawer and pack the hull with its fuel credit. Check the team card again after relaunching. One fuel column provides up to 96,000 FE. A drawer holds 24,000 FE.

**Read the water.** Each sounding costs 2 FE every ten ticks and checks the keel and six blocks forward. Either player can hold the sounder to light the water. A fresh spot costs 10 FE and expires after 44 ticks. Sprint with Forward attempts to cut eligible cold-ocean surface ice for 36 FE per block. Leave Sprint released around old ice roads. The placement marker covers new placement events and cannot identify every structure imported or built before this update. Claims depend on the server handling protection events.

**Sample.** Stop over at least 16 blocks of water in an ocean. Use the sounder in your main hand. An empty offhand takes one nodule per suitable 4 × 4 sector for 240 FE. A glass bottle takes a seawater sample for 120 FE. The shared winch has an eight-tick cooldown. A powered separation tower uses 800 FE and 40 automation ticks for a nodule, yielding rare-earth material, oxide, a Yb target and tailings. The oxide leads to cerium dopant. Use the Yb target in the existing Lu-177 route. Seawater plus iron costs 3,200 FE and 160 automation ticks for a heavy-water drum and an empty bottle. Pair the drum with a bottle, redstone and iron for four units of deuterium.

**Deploy.** Hold a string in your main hand and a suitable cell in the other. Each deployment costs 160 FE and requires nine unobstructed source blocks above firm ground. Try offsets (0,0), (6,0) and (0,6). The north-up plot shows nearby lines and circles at 4 and 14 blocks. White dots show the bow. Cyan marks an integrating or ready line. An ice warning takes priority. Each side must measure 4–14 blocks. Allow at least 6 square blocks of horizontal area and no more than 8 blocks of elevation difference between any two anchors.

**Retrieve.** Keep three intact, powered, mutually accessible lines loaded. Each stores up to 1,200 exposure units. Return directly above a line and use the sounder with an empty offhand to read progress. Use paper to develop a record, shears to retrieve the original cell or a fresh cell to refill an empty socket. A diver may service the foot directly. A candidate record with glass, a gold nugget and copper yields three calibrated tubes.

**Migration.** Back up the world. Use one matching JAR on both sides with Minecraft 1.21.1, Java 21 and NeoForge 21.1.215. Existing oceans work in place. No mandatory third-party mods were added. The two-person launch and three-node mooring use educational scales. See the [model notes](PHYSICS.md) for reference dimensions, power and exposure assumptions.
