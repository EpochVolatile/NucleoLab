# 27.4.0 · 同一间实验室 / One laboratory

Minecraft Java 1.21.1 · NeoForge 21.1.215 · Java 21 · MIT

## 给第一支小队

1. 领队输入 `/nucleolab team create Aurora`，再用 `/nucleolab team invite 玩家名` 邀请同伴。受邀人输入 `/nucleolab team accept Aurora`。独自游玩可以跳过这一步。
2. 每人空手向导师领第一份物资。两项实践可领罗盘，四项可领蓝图和电炉。去学校讲台，或用 `/nucleolab team info` 查看集体进度。把鼠标移到手札首页左上方查看成员贡献与展区。
3. 三人分别做木材、玻璃、铅屏蔽。最后一项完成后全队手札打勾。题目按正确作答的题号合并，换题时优先挑未解题。考场个人连胜、奖章、导师物资和博物馆可消费余额仍各自保存。
4. 退出用 `/nucleolab team leave`。原队保留已完成的成果，离队者带走自己取得的记录。再次加入不会重发物资。旧档成员首次上线时导入实验、核素、答题、学分和馆藏，已经获得的原版进度不改写。

荣誉在 5、20、80 分升至 1、2、3 级。一次实践 5 分，完整实验 2 分，核素和答对的题各 1 分。完成诊疗 4 分，工程和演练每档 3 分。馆藏、工艺、计量每种 2 分。资质提升可减少科学小镇研究线盘交易的绿宝石开销，二级起支援工地。持社区蓝图在讲台签注，同队成员可在讲台给自己的图纸补签。当前村镇是否开放交易仍取决于本地服务。

## 建造与供热

- 先做分离塔和 PGNA 分选工位，再做载具改装坞、中子室、育种室。每次由建造师在施工炮上领新图，按材料清单备齐配套部件，保持工地供电并留出操作席。不同工程第一次从空地完整建成才计晋升。重复同一图纸没有新经验。单机 `install_*` 单据只用于原址补回同型号设备，受伤复训期间可补连续安全记录。没有原址记录的空地请选择首建图。
- 教学池堆用于起步。大型裂变堆控制器放在学校讲台 24 格外。用探测仪先选常规岛汽轮机、DEMO 或高压降压站，再选配电站，最后在锅炉 32 格内右击配电站。长距离用铁塔，熔盐罐可补峰。主力供电认证会过期。普通电池、抽屉和低压线路无法续签。
- 新施工的 HEPS、XFEL 和轨道主控需核对供电。可把运行中的主力电源或降压站接在旁边，或用探测仪在同维度 128 格内接线。施工炮也支持该接线。轨道站可用本地核动力，抽屉单独供电不能代替主力供能。旧控制器保留原接口。
- 拆除尚未正式接管的村庄锅炉会触发抗议。约 200 刻后开始尝试在已加载的原址或邻近空位复建。清洁供暖恢复前交易加价，零碳评级暂停。校医黑板上的患病村民超过 1,200 刻仍未救治，附近工地会减速。完成治疗后等待下一轮检查。
- 感应炉每批基础熔炼 40 刻。清洁电源加工原矿物料且产物为单锭时，默认有 10% 概率多得一锭。未确认来源的外接 FE 没有此收益。

## 堆型与工艺

| 路线 | 在游戏里怎么用 |
|---|---|
| PWR、BWR、整体式 SMR | 接入有效常规岛，按同工况增加 35% FE，适合连续带载。 |
| VHTR、GFR | 模拟出口达到 850 °C，邻接 DAC 处理速度达到基础的三倍。硫碘厂在 16 格内加速，手工投水另得氢电池，可走原有液氢罐配方。 |
| PHWR | 天然铀压力管燃料柱可跳过浓缩。运行进度满 100 后手持青金石、石英或镱靶右击主控，消耗一份游戏材料，交付两份钴-60、钼-99 样品或镥-177 靶囊。临床使用仍须热室、质检与配药。 |
| SFR、LFR、MSR | 运行进度满后以贫铀锭或钍-232 样品换燃料柱。冷却后的乏燃料或次锕系靶可回收为长寿命燃料。原有增殖与处置路线保留。 |
| 聚变 DEMO | 延续氘和包层的供能路线，直接接主力电网，无裂变乏燃料掉落。 |

本表是游戏分工。格数、供能倍率、代币配方和时间尺度均不可用于现实工程或医疗判断。

## 展品与计量

| 展区 | 点亮条件 | 收益 |
|---|---|---|
| 粒子 | 标准模型粒子与云室或气泡室径迹 | 对撞事件显示更久，靶站产额提升，自动成像和 HEPS 检查更快 |
| 安全 | S 级演练勋章与奥克洛岩芯 | 提高常规岛单位燃料发电收益，新工程额外经验 |
| 核医 | 仁心锦旗与成功诊疗记录 | 提高热室核药回收率，分析仪内短寿命医用样品衰减放缓 |
| 光源 | SSRF 解晶、HEPS 成功处理、飞秒电影入展 | 提升施工、长晶和包壳加工速度 |
| 远征 | 极境晶板、深海展品与轨道星图 | PGNA、锰结核与育种增产 |

把有采集记录的展品装入展柜，或在展柜中按实测馆藏制版。预置教学展品不计入。已点亮的展区持续生效。对准展柜轮看加成，打开展柜查看团队数据。原有展品如尚未计入，请用原始记录重新入展。

手持矿脉罗盘、伽马寻矿仪或装好已标定探头的手持能谱仪，右击 γ 标准源或就绪的井型活度计。手持 γ 标准源可复核已安装的核素分析仪。有效期为 72,000 游戏刻。复核不会跳过 MCA 双点标定，也不改变实际剂量和联锁。

## English

Use `/nucleolab team create Aurora`, invite a partner with `/nucleolab team invite <player>` and join with `/nucleolab team accept Aurora`. Check the school lectern, hover over the notebook heading or run `/nucleolab team info`. Individual observations can complete a team experiment. Leaving restores your individual view. Starter kits, exam streaks and spendable credits stay personal. Older players import their records on login.

Commission two different complete starter projects, such as separation and PGNA, followed by a dock, neutron chamber and breeding chamber. A replacement order earns no project XP. Use a generating power island or DEMO, or connect a high-voltage receiving station. Select the source with the scanner, then the consumer. Keep fission controllers outside 24 blocks of the lectern. Rebuilt boilers need formal district service. Resolve overdue clinical referrals to restore local benefits.

Water reactors increase grid output. At 850 °C, helium plants accelerate adjacent DAC and nearby hydrogen production. With a full online batch, use lapis, quartz or a Yb target at a PHWR for two Co-60, Mo-99 or Lu-177 products. Fast and salt systems accept depleted uranium, Th-232 samples, cooled spent fuel or minor actinide targets. These are game recipes. Medical batches retain their quality checks.

Mount measured exhibits to improve imaging, power and crew training, medical recovery, precision production or resource yield. Recheck prospecting instruments against a gamma standard or an operational well calibrator. Use the standard on an installed analyzer. The check lasts 72,000 ticks. Clean induction smelting takes 40 ticks with a default 10% extra-ingot chance for eligible raw materials.

## 服务器配置 / Server settings

`nucleolab-server.toml` → `[progression]`。下列布尔值默认开启。先备份世界，客户端和服务器一起升级到 27.4.0，使用相同版本的手札网络协议。

| Key | 作用 / Effect |
|---|---|
| collectiveHonours | 集体账本 / Shared research |
| repairOnly | 原址维修 / Require original site |
| restoreVillageHeating | 断暖与复建 / Heating obligations |
| firmPower | 主力电源认证 / Live utility receipts |
| residentialSetback | 居民防护距 / Residential setback |
| mentorSupplies | 导师改售材料 / Supply trades |
| communityCare | 逾期会诊 / Overdue patients |
| museumBenefits | 展区增益 / Museum effects |
| metrology | 仪器复核 / Instrument checks |
| plantSpecialties | 工艺路线 / Industrial specialties |
| starterTurbine | 教学发电限制 / Starter power cap |
| refiningChance | 额外精炼概率 / Extra ingot probability, 0–1, default 0.10 |
