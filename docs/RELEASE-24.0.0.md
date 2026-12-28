# 蓝天课堂 · 24.0.0

## 在村里开始

平原、热带草原、针叶林、雪原、沙漠的新村庄都可能有圆顶学校。雪原与沙漠使用较小的院落。学校位置由村庄道路和可用地块决定，并非每村必有。旧区块不回填。空手右键青色制服的导师，首次领取手札和检测仪。手持绿宝石可打开交易。

| 实践 | 操作 |
| --- | --- |
| 干冰云室 | 观察短而粗的径迹，再次普通右键选择 α |
| 盖革桌 | 普通右键读本底对照并取表，空手蹲下右键比较铅屏蔽 |
| 核理黑板 | 先读题，再蹲下右键选慢化剂 |
| 锅炉 | 手持碳足迹检测仪右键扫描锅炉 |

回讲台查看进度，找导师领奖。学分和奖励按玩家保存。实习研究员满 2 分晋升初级，领寻矿罗盘和 3 个铅块。满 4 分晋升高级，领蓝图和感应炉。本人还完成供热切换后，再找导师领取 DAC 和 12 枚绿宝石。导师的五级交易还可购买设备。

罗盘对空气蹲下右键轮换晶质铀矿、方铅矿和硼砂矿。普通右键读取坐标、距离与转向角。只查周围横纵各 4 个区块内已加载的矿石，三维距离上限 96 格。走一段再测。检测仪对空气右键查看区块 PM2.5 和 24 格内最多四处运行热源，点火的木柴炉也能被发现，仅煤类扣料计碳。

## 让汽轮机接管供热

1. 按手札建池式堆、换热器和蒸汽轮机，确认有 FE 输出。大型汽轮机控制器也可接线。用检测仪蹲下右键汽轮机，再右键感应炉、石墨炉、配电站和捕集塔。设备必须在同一维度，距离小于 129 格且两端已加载。也可直接相邻放置。系统不会强制加载远处区块。
2. 在旧锅炉旁安放配电站。待其蓄电后空手右键，接管 32 格内最近的一座锅炉。接通后能看到绿光与村民庆祝。若刚接好电时储能不足，充电后再按一次可登记个人奖励。每秒消耗 120 FE，储能耗尽并超出短暂供热余量后旧锅炉复燃。
3. 手持原料右键机器投入，空手取成品，蹲下空手退料。输入和输出支持漏斗。感应炉接受通用 FE，燃煤发电机也能带动它，此时碳排放计在发电端。为区分电源，供热、石墨化和 DAC 只用本模组汽轮机的直连电力，不能隔着通用电池冒充核电。
4. 石墨炉处理煤或木炭，每份耗 6,400 FE、80 刻，煤块一次处理十份。超纯石墨可合成慢化剂、TRISO 组件、石墨阴极壳和电极环。感应炉使用普通熔炼配方，每件 1,600 FE、40 刻。单锭粗矿每十次多产一锭。带容器余物的输入不投入。
5. 接通 DAC 并给输出留空间。每轮至少 32,000 FE，常规处理 160 刻，出一块可用于建筑的碳酸盐。监测站每十刻采样。受污后通过 DAC 恢复到 380 ppm 以下即可享受露天作物生长加速。在村民 32 格内可获得村庄英雄折扣。重新超过阈值会失去丰收状态。种树也能帮助浓度回落。

| 便于起步的无序配方 | 工作台材料 |
| --- | --- |
| 检测仪、罗盘、蓝图 | 铜锭＋纸＋红石粉＋玻璃 ／ 指南针＋铜锭＋紫水晶碎片 ／ 纸＋蓝色染料＋铜锭 |
| 燃煤发电机 | 熔炉、铁锭、铜锭、红石粉 |
| 气候监测站 | 时钟、铜锭、玻璃 × 2、红石粉 |
| 感应炉 | 高炉、铜锭 × 2、红石粉、铁锭 |
| 石墨化炉 | 高炉、红砖块、下界石英、铜锭、红石粉 |
| 配电站 | 铁锭 × 2、铜锭 × 2、红石粉、中继器 |
| DAC | 超纯石墨 × 2、蜜脾、桶、玻璃、铜锭、红石粉 |

没有遇到学校也可以合成讲台、实验桌、黑板、锅炉与设备。给无业村民提供科学讲台作为工作站。大型拱廊、玻璃穹顶和蜂窝外壳用于展示，不参加设备联锁，直接合成的单机即可生产。

## 读懂监测屏

初始 360 ppm。低于 380 为清净蓝天，380 至不足 450 为雾霾，450 至 550 为中度变暖，高于 550 为重度告警。按未舍入读数判定。气温是教学换算。PM2.5 只显示测点区块的指数。发电占比累计本模组发电设备，未发电时显示空值。酸雨和热浪提供提示，不扣生命、不拆建筑。玻璃顶可保护下方作物。佩戴头部装备可免呼吸不适提示。

- 查看大气用 `/nucleolab climate status`。管理员演示阶梯用 `/nucleolab climate set 380.1`，范围 315–900，手动设置会重置丰收。接通 DAC 后观察自然跨过阈值。
- 管理员面对空地，先用 `/nucleolab village_school size` 或 `/nucleolab climate_station size` 预览，再去掉 `size` 建造。两处独立选址，别把演示用汽轮机放得太远。
- 服务器配置在 `config/nucleolab-server.toml`，存档内的 `serverconfig/nucleolab-server.toml` 可覆盖它。关闭 `climateEnabled` 或设 `carbonRate = 0` 暂停排放和捕集。倍率范围 0–10，默认 1。关闭 `climateEffects` 可保留监测、停用生态效果。关闭 `meltFreshNaturalPrecipitation` 可完全保留新降雪与新结冰。
- [物理依据与教学简化](PHYSICS.md) · Minecraft Java 1.21.1 · NeoForge 21.1.215 · Java 21 · MIT

## Quick start

Talk to the mentor empty-handed. Observe a track twice, compare the Geiger desk with and without shielding, answer the board and scan the boiler. Sneak to choose the second answer. Return at two and four credits. Sneak-use the analyzer on a turbine, then use it on each load. Activate a charged district substation near the boiler. Visit the mentor again after commissioning. Insert materials by hand, take products empty-handed or sneak empty-handed to recover inputs. Keep both ends loaded. Ordinary FE works for smelting. Direct turbine connections power heat, graphite production and capture. Server settings and commands above apply to both languages.
