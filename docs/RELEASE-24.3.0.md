# 24.3.0 · 从矿脉到电网

Minecraft Java 1.21.1 · NeoForge 21.1.215 · Java 21 · MIT

## 第一条生产线

1. 合成便携 γ 能谱寻矿仪。铜锭、紫水晶碎片、指南针和红石粉各一。主手持有时每秒刷新。看 ²¹⁴Bi 找铀系，看 ²⁰⁸Tl 找钍系，方向提示指向计数增加最快的坐标轴。矿物重叠时多走几个方向复核。
2. 用寻矿仪、铁锭、绊线钩和望远镜合成中子测井钻机。右键查看正下方每一层。横条长度是教学响应，颜色表示矿层。鼠标悬停读 Y 坐标，滚轮每次移动 12 层。
3. 用酿造台、铜块、漏斗、玻璃和红石粉合成分离塔。相邻有输出的供电设备或外部 FE 接口都可供电。主手持料右键，每批 400 FE，空手看提示。先用现有燃煤机或池堆汽轮机起步。
4. 分离出的尾矿可回到 PGNA 选矿机。每份消耗 600 FE。深板岩和深板岩圆石也可用。漏斗输入 0 号槽，1 号槽出料，满槽时等待。结果为稀土、12N 锗、铀微粒、金锭或砂砾。三份微粒合成一份黄饼。

| 原料与地点 | 产物及用法 |
| --- | --- |
| 河床与沙滩附近的独居石砂矿 | 钍-232 样品、两份 Ce/La 精矿、镱靶。分离塔主手钍样品、副手 FLiBe 可得四根钍盐燃料柱。稀土可做 LYSO 环或 LaBr₃ 探头。镱靶装入同位素靶站，选择 Lu-177 路线并供冷却，后续走[临床流程](RELEASE-24.2.0.md)。 |
| 地下锆英石 | 三份锆合金包壳和一根铪棒。停堆后手持铪棒右键完整池堆控制器，部分插入时增加负反应性。 |
| 地下发光萤石 | 进塔得到教学核光钟晶体，也可配黄饼做 UF₆ 转化料。原离心机仍接受晶质铀矿，产 LEU 和贫铀。新料产 HALEU 和贫铀，可合成延寿组件，或与贫铀混配为三份低浓燃料芯块。贫铀沿用原屏蔽块配方。 |
| 沙漠和恶地的盐湖锂矿 | 一份 ⁶Li 包层、两份 ⁷Li 盐。⁷Li 盐加萤石做 FLiBe。 |

正下方有晶质铀矿时，在抽液井紧邻位置装注液井。手持水桶启动一批，扣 2400 FE，返空桶和三份黄饼。最上方一块铀矿变为深板岩，地表保持原样。这条路线消耗矿床。

## HEPS、探伤与野外发现

- 高地穹顶放有 μ 子记录和密封匣。荒野站有日志、寻矿仪及损坏监测仪。深洞的奥克洛遗迹有古匣、微裂纹组件与可采集岩芯。手持岩芯右键成年村庄导师，换蓝图并完成隐藏研究。蓝图、稀土与金锭可合成稀有元素核心。
- 把密封匣交给 HEPS 任一线站或中子照相室。首次定位暗锁，第二次交回已定位古匣，可得蓝图、核心和两颗钻石。中子照相也能查验活塞和修复监测仪。照相结果以透射读数及物品状态表示。
- HEPS 检查低燃耗组件或新 LEU 组件。拿回带裂纹定位的组件，副手放锆包壳，再次检测并修复。停堆后右键池堆控制器安装。开启氙毒课程，等通量下有效寿期约为原来的 1.82 倍。换料时该批加成结束。HEPS 也能将 12N 锗坯鉴定为 HPGe 晶体核心。
- 既有世界不会自动翻修学校和矿井。请到新生成区块寻找新矿和野外站。所有加工主机均可在生存模式独立合成，大型参观建筑可按喜好搭建。

## 食物、清洁电网与处置

- 钴-60 样品装入育种舱，主手投小麦、麦种、胡萝卜、马铃薯或树苗。普通筛选和潜行低剂量筛选概率不同。获得的作物种在耕地、泥土或草方块上，光照至少 9。耐热栎采用短轮伐苗床，成熟收木材。每株成熟收五份产物和可再种植的种苗。面包或熟牛肉可以制成长效口粮。
- 主手氘燃料单元，副手 ⁶Li 包层，右键 DEMO。也可经漏斗向 0、1 槽分别持续供料。每批 800,000 FE，缓冲满时暂停。碳足迹仪先点 DEMO、再点 128 格内的 DAC 或区域电网。相邻消费者也可取电。游戏只计运行排放。
- 在运行中的 HTGR/VHTR 高温堆控制器附近放置硫碘制氢厂。氦气出口达到游戏阈值后，水桶每 10 秒可转换一罐液氢。原版熔炉可以燃烧，旧燃煤发电机也接受液氢并返空桶。配纸得鞘翅助推烟花，配骨粉和海带得绿氨，再转骨粉。所有配方是游戏抽象。
- 在临界教学区间的池堆控制器上使用 ⁶²Ni 靶，获得 ⁶³Ni 密封源。与钻石、比较器合成电池。背包携带时主手寻矿仪免耗耐久，盖革、测氡和碳足迹仪自动读数。把电池装入监测站后，红石 1 表示在线，15 提示高于背景。旧仪器沿用原手动操作。
- 乏燃料在水下贮架冷却，配玻璃和硼砂送入玻璃固化炉。将固化块、铜块、铁块和铜锭合成满罐。处置库坐标 Y≤−20，正下方一层铺满 3×3 膨润土，再下一层铺满 3×3 花岗岩，库旁安装监测井。右键放罐获得“万年守护者”。完整时库输出红石 15，破坏屏障或移走井会掉信号并恢复外照射。拆除库返还罐。露天放置玻璃固化块会提示附近玩家。

## 参观命令

使用有建造权限的玩家账号，朝目标方向站立。所有计划写入的位置必须已加载且为空。装置以玩家脚下高度铺地，四个水平朝向均可。

| 命令 | 参观内容 |
| --- | --- |
| `/nucleolab scale heps_ring size` | 只报告范围。主环直径约 433 格，图纸含前后区域。完整布局建议在视距至少 20 区块的开阔超平坦世界中心建造，区块未加载会返回阻挡坐标。 |
| `/nucleolab scale heps_ring` 或 `/nucleolab megascience_park heps_ring` | 怀柔主环、直线段、增强器和东西两站。沿身后步道前往操作廊。 |
| `/nucleolab megascience_park full` | 保留上海光源与原有各馆，东侧新增两台 HEPS 操作站和完整主环入口说明。 |
| `/nucleolab demo mine_lab` | 钻机、井对、选矿、分离塔。井下矿脉与电力需另配。 |
| `/nucleolab demo breeding_dome` | 玻璃温室与四种作物 |
| `/nucleolab demo imaging_lab` | 中子照相与制氢设备展示，产氢需连接运行中的高温堆 |
| `/nucleolab demo demo_grid` | DEMO 环形机组与 DAC |
| `/nucleolab demo repository` | 洞室剖面。底板应位于 Y≤−22 才可封存。 |
| `/nucleolab demo muon_dome`、`field_dome`、`oklo_ruins` | 三类奇遇的独立演示 |

<a id="english"></a>
## English walkthrough

Follow the handheld Bi/Tl gradient, then log the column from the surface. Hover to read Y and scroll to move by 12 layers. Use 400 FE at the separation column. Monazite gives thorium, rare earths and an Yb target for the existing Lu-177 line. Zircon supplies cladding and hafnium. Brine supplies both blanket and salt. Use fluorite in the clock line or with yellowcake in the centrifuge route. Feed tailings or deepslate to PGNA. The two-well recovery route consumes a buried ore block, water and power.

Inspect a sealed case twice at either X-ray station or the neutron chamber. Map cracks at HEPS, then return with cladding in the offhand. Fit the repaired element or the hafnium rod during shutdown. Take an Oklo core to a village mentor. Install a cobalt sample in the breeder, then try seeds or food. The new crops can thrive on dry dirt.

Feed a deuterium cell and a Li-6 blanket to DEMO. Link DAC via the carbon analyzer. Take water to an iodine plant near a running helium-cooled HTGR. Use liquid hydrogen in a furnace or generator. Irradiate a nickel target at a critical teaching pool, then craft a microbattery for automatic readings. Place the repository at Y −20 or lower over two complete 3×3 layers of bentonite and granite with the granite underneath. Add an adjacent well before depositing a filled canister. The redstone signal drops if a barrier fails.

The commands above require permission level 2 and loaded airspace. The compact survival machines operate independently of the sightseeing halls. Only new chunks generate the new deposits and field sites. See the [physical assumptions](PHYSICS.md#field-243).
