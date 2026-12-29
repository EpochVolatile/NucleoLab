# 26.1.0 · 跨过山谷的电 / Across the valley

Minecraft 1.21.1 · NeoForge 21.1.215 · Java 21 · MIT

## 第一次送电

在一片已加载的空地上执行 `/nucleolab demo hv_corridor`。沿黄色标线步行，经过三座铁塔，从带橙带的升压站走到带蓝带的降压站。电源是左侧池堆，受端有负载箱、照明和一台空罐起步的熔盐储热站。拉杆在升压站后端子旁，接通红石即可断开发送。观察准星读数和两根液位计，最后关掉拉杆恢复线路。

| 纯生存装备 | 工作台材料，顺序不限 |
| --- | --- |
| 双回路钢桁架输电塔 | 铁块、3 铁栏杆、2 红砖、铜锭、配电干线、红石粉 |
| 高压铝绞线卷轴 ×2 | 木棍、2 铁锭、3 照明线管、下界石英 |
| 升压站或降压站 | 铁块、2 铜块、红砖、红石比较器、配电干线，加橙色或蓝色染料 |
| 双罐熔盐储热站 | 2 炼药锅、盐湖锂矿、铜块、铁块、铁栏杆、红石比较器、配电干线、玻璃 |

1. 沿线路方向放置两座塔。塔脚宽约 5 格，横担最宽约 9 格，预留 17 格高度。两塔水平间距 32–48 格，高差不超过 12 格。中继塔两侧各接一档，每线最多 16 座。转弯要在横担可接线的方向内，不能成环。
2. 用卷轴点两塔。潜行使用取消选点。卷轴在第二次点选成功时消耗。拆塔时只返还实际付过的线。点击任一实体部件可检查整机。空手查看运行中的高压线路或放热中的储罐可完成相应成就。
3. 靠近首塔中心底座、同高度相邻一格放升压站，面板朝外。汽轮机或 DEMO 聚变并网单元紧贴后端子侧面。在远端以同样方式安装降压站。每条线只放一台升压站。普通 FE 管道可推入升压端、从降压端抽出。所有 FE 接口均位于放置时的端子格。
4. 远端可直接接微电网逆变器的输入面，或用碳足迹与 PM2.5 检测仪依次点降压站和核能区域供热配电站。只有经发电机直接输入、未混入匿名 FE 的线路能确认核能来源。外部 FE 可供一般负载，混合储能须排空后才会重新判定来源。
5. 从降压端子侧面向外沿直线接 6 格配电干线作母线，在第 7 格放储热站。最多可用 7 格干线，储罐需要约 7 × 5 格空地，高 5 格。热盐橙、冷盐蓝。调峰时先用线电，再从储热补足端子。对储热站端子施加红石可保留库存。
6. 潜行空手使用升压站切换 400 V 旁路。低压大电流会限流，比较时同时记录送出与到达电量。线路中段出现实体障碍、缺区块、权限不足或多电源时暂停。确认沿线区块有玩家或已供能的区块锚，检查支架和团队卡。锁定会关闭匿名端口。

导线是可见的输电路径，没有实体碰撞。服务器沿线检查占用，故障时保留线路，障碍清除后自动重试。几何和电气参数用于教学，靠近带电瓷瓶的提示不能用于判断现实电气安全距离。

## Build it in survival

Run `/nucleolab demo hv_corridor` in loaded open space for a live two-span example. The teaching pool supplies the orange step-up transformer. Follow the path to the blue step-down station, test load and lamps. The salt tanks start cold. Power the lever to isolate the sending end.

| Shapeless craft | Ingredients |
| --- | --- |
| Pylon | Iron block, 3 iron bars, 2 bricks, copper ingot, Power Trunk, redstone |
| Two reels | Stick, 2 iron ingots, 3 Lighting Conduits, quartz |
| Transformer | Iron block, 2 copper blocks, brick, comparator, Power Trunk and orange dye for step-up or blue for step-down |
| Thermal store | 2 cauldrons, Lithium Brine Deposit, copper block, iron block, iron bars, comparator, Power Trunk, glass |

Place towers facing along the route with 17 blocks of headroom. Allow 32–48 blocks horizontally and at most 12 vertically per span. Use a reel on both towers. Sneak-use cancels. A feeder supports up to 16 masts, one incoming and one outgoing span per intermediate mast and one step-up station. Only paid spans refund reels.

Place the rear terminal immediately beside the tower base at the same height, with the panel facing out. Connect a turbine or DEMO generator to its side. At a remote mast place a step-down station and connect the rear terminal to the input face of an inverter. For district heat, select the receiving station with the Carbon & PM2.5 Analyzer and then select the District Heat Substation. Public FE can drive ordinary loads. Mixing it into a verified supply suspends clean credit until the inventory empties.

Run six Power Trunks sideways in a straight line from the receiving terminal and place the thermal store on the seventh block. The maximum is seven trunk blocks. Leave about 7 × 5 blocks clear with five blocks of height. Redstone on the store holds the reserve. Inspect an active line or a discharging store with an empty hand to earn the corresponding advancement. Sneak-use the sending station to compare 400 V and 10 kV.

Wires have no solid collision. Occupied paths, unloaded sections, access conflicts and multiple sources prevent a dispatch. Keep the route loaded with players or powered anchors. Locked equipment closes anonymous ports. All dimensions, electrical limits and the live fitting alert are instructional game settings.

## 更新 / Upgrade

备份世界，关服后在服务端和客户端同时换包。保留配置、配方包和原有世界文件。已有电缆和微电网按原有方式运行，不会自动改生成铁塔。新线路按维度保存。新增配方、方块和成就使用独立 ID。

Back up your world and replace the mod on both sides while stopped. Keep your configs and data packs. Legacy cables and microgrids keep their behavior. Towers require explicit placement. New spans are dimension-local, with new IDs for equipment, recipes and advancements.
