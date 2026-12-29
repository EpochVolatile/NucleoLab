# 26.0.0 · 把实验室交给一支队伍 / Running a shared lab

**Minecraft Java 1.21.1 · NeoForge 21.1.215 · Java 21 · MIT**

第一次开放课堂，可以请两位玩家各带一张设施权限钥匙卡和一本实验手札。一个人负责堆控，另一个人先参观，再加入课题组。让他们盯住同一个控制棒读数，分别尝试调节。这样可以直接检查权限是否配对。

For a first session, put two players at a research reactor. Give one the controls and let the other watch the rod position before and after joining the team. Both clients and the server need the same release. No extra mod is required.

## 验收范围 / Scope

自动化回归包含 281 项 JUnit 与 388 项 GameTest。另用隔离世界验证 42 座教学版及 42 座大型版装置，逐座中断并恢复区块加载。两套图纸各有 43 个控制台，直线加速器与储存环分开检查。原版漏斗、标准能力接口和 Create、AE2、匠魂的工作台配方分别验收。16 个模拟角色的本机压力记录和两台真实客户端的联机记录分开统计。详见交付包中的验收报告与原始读数。

The local test set includes 281 JUnit cases and 388 GameTests. Separate worlds exercise 43 console positions in each of two 42-site layouts. Hosted player latency, server claims and third-party transport behaviour depend on the actual pack. The local pressure test uses simulated players. The two-client gallery records real graphical clients.

## 升级与恢复 / Upgrade and recovery

1. 停服并备份整个世界和配置。替换旧 JAR，保留原存档、注册 ID、玩家 UUID 与原有气候和临床配置。不要同时放入两版 JAR。
2. 启动后先在旧世界核对手札记录、车载抽屉和正在处理的批次。旧设备默认公开，无主设备默认由服主认领。旧命令无需加后缀。
3. 在团队与加载锚启用后备份时，把世界的 `data`、各维度区块、实体和玩家文件放在同一恢复点。只有权限记录或只有区块副本，都不足以恢复原先的联动关系。回退版本时请用升级前的完整备份。

Stop the server, back up the world and configuration together, replace the mod on both sides and retain player UUIDs. Check progress, samples and vehicle drawers before reopening. For rollback restore the complete pre-upgrade copy. The Overworld holds membership, protected coordinates and anchor registrations across dimensions.

## 施工 / Building

```text
/nucleolab scale heps_ring size
/nucleolab scale heps_ring
/nucleolab gif_park full
/nucleolab build status
/nucleolab build cancel
/nucleolab build cancel 3
/nucleolab demo pool_reactor instant
/nucleolab perf
/nucleolab perf reset
```

- 先按 `size` 预览选址，让施工范围保持加载。433 格光源一圈可能超出单名玩家的模拟距离。队列不会替你申请额外区块票。大工程分步准备图纸，完成方位、世界边界、已加载范围、地面和障碍检查后才写首格。预检被拒时清理提示坐标再试。
- 旧建造命令保留。超过阈值改为排队，聊天框里的受理提示不代表建造完成。等待最终完成消息再操作主控。`instant` 供有权限的管理员同步建造，仍做障碍校验，可能拉长单刻时间。
- `cancel` 停止自己的首个任务，指定编号可选任务，有管理权限可处理他人任务。撤销、施工者离线或离开维度、关服及等待区块超时都会停止未完成的工程。**内存队列不续建、不拆回已放置部分**。施工期间出现新障碍会停止写入，避免覆盖新放置的玩家方块。
- `perf` 按维度列出辐射场、微电网、反应堆及大型控制台、气候与排氡、巡迹号、施工六行。活跃数为最近 200 刻内的不同测点、设备、实体或任务数。均值和 P95 的单位为每次被采样调用的微秒，每行最多保留最近 512 次。不同子系统可能嵌套计时，不能相加当作整服 MSPT。`reset` 只清计数器。

Use `size` where available and keep the site loaded. An accepted job may still be validating the site. Construction shares a server-wide block budget. Cancellation, logout or shutdown leaves placed blocks in place. The queue is in memory. `instant` retains validation but runs synchronously. Performance rows report recent call durations in µs, not whole-server tick time.

## 科研团队与钥匙卡 / Teams and access cards

```text
/nucleolab team create Aurora
/nucleolab team invite LabGuest
/nucleolab team accept Aurora
/nucleolab team info
/nucleolab team transfer LabGuest
/nucleolab team kick LabOwner
/nucleolab team leave
```

上例中，队长 LabOwner 创建并邀请在线的 LabGuest。受邀者亲自接受，队长才可把团队转给他。最后两行演示新队长移除原队长和成员退队两种独立操作。团队名由 1–24 个字母、数字、下划线或连字符组成，支持中文。换队长不转移个人设备产权。

钥匙卡用纸、金粒、铜锭、红石粉各一份无序合成。右键查询，潜行右键轮换。新放置设备归放置者所有，卡片本身不存权限。游客请**空主手、非潜行**打开参观面板。钥匙卡也能用于巡迹号。

| 访问状态 | 所有者和获授权 OP | 同队成员 | 其他玩家 |
| --- | --- | --- | --- |
| `PUBLIC` 公开 | 操作 | 操作 | 操作 |
| `TEAM_VISITOR_READONLY` 团队参观 | 操作 | 操作 | 只读仪表，不能投取、停堆、拆联锁或乘车 |
| `PRIVATE` 私有 | 操作 | 无权查看面板 | 无权查看面板 |

只有所有者和获授权的管理员能切换已有归属的锁。服务端按当前成员关系复查操作，退队不必等到面板重开。匿名自动化端口无玩家身份，锁定后会限制对外物品取放和能源、液体抽取。内部供电请让设备所有者或同队人员配套放置，在配电后实测用电和负载。对外加工可使用单独的公开机台。钥匙卡只管设备、登记的联锁和相关操作，园区其余建筑请由领地系统保护。原版交互规则和已经拒绝的事件仍生效。

Right-click to inspect. Sneak-use cycles access. A card does not grant the holder the owner's rights. An empty main hand opens a visitor panel. Leaving a team revokes write access even with the menu open. Private panels admit the owner and authorised operators. Automation has no player identity. Protect the rest of the site with your server's usual claims.

## 区块锚 / Anchor operations

1. 工作台无序合成核能电网区块锚需要配电干线、指南针、比较器、紫水晶碎片、末影珍珠各一份，另加两块铜锭、两个铁栏杆。放在微电网支线接头正下方，或邻接汽轮机供电。建议把供电、储能、控制台及锚尽量放在同一常驻区块。高优先级支线有利于停堆换料时继续供电。
2. 空手右键看状态，信标亮起表示正在持票，比较器输出 15。默认每刻 8 FE。电网按 10 刻结算，已付费的剩余额度与下一次结算分开记录。付不起下一刻即撤票，拆除也撤票。关闭电源后若还有已经支付的能量，读数会反映余额。
3. `/nucleolab anchors list` 核对所有者、维度、坐标、状态与票数。半径 0、1、2 分别覆盖 1、9、25 个区块。多锚实际覆盖可能重合。限额按登记数统计，休眠中的锚仍占配额。
4. 全队超过宽限期无人在线时撤票。任一队员登录后，系统尝试唤醒已登记的锚并按原供电规则结算。若远处电源也已卸载，应先返回现场恢复供电。`/nucleolab anchors clear LabOwner` 或 `/nucleolab anchors clear all` 注销登记并撤票，保留实体方块。所有者可潜行空手右键重新登记。
5. 邻接区块休眠会保留原批次和已付电量。先恢复周边加载，等设备重新校验。真实缺件仍按原联锁规则维修、复位、重启。

Place the beacon beneath a powered tap or next to a turbine. Keep restart power within reach of its own chunk. A lit beacon holds ticking tickets. Offline expiry suspends a registration, while `clear` unregisters it. Sneak-use with an empty hand to register it again as its owner. Restore missing chunks before treating a standby indication as physical damage.

## 服务端参数 / Server settings

首次启动后编辑生效的 `nucleolab-server.toml`。本次独立服在 `config/` 生成配置。使用世界覆盖配置的服主也应检查对应世界的 `serverconfig/`。以下均为新增参数。停服修改后重启，并用 `perf` 和 `anchors list` 复查。

| 组 / Section | 键 / Key | 默认 | 范围 | 含义 |
| --- | --- | ---: | --- | --- |
| construction | stagedThreshold | 2000 | 0–2000000 | 超过该方块数后分帧 |
| construction | blocksPerTick | 512 | 1–8192 | 全服每刻共享的放置预算 |
| construction | workMicrosPerTick | 4000 | 100–40000 | 协作让出时间，单位 µs。单次方块回调可能跨过目标值 |
| construction | maxJobsPerPlayer | 1 | 1–8 | 每个施工者 |
| construction | maxJobs | 4 | 1–32 | 全服并发数 |
| construction | unloadedTimeoutSeconds | 60 | 5–600 | 缺区块时按 20 刻每秒等待 |
| performance | sampleInterval | 4 | 1–256 | 每 N 次调用计时一次 |
| performance | maxRadiationSources | 256 | 1–8192 | 单次读数参与计算的近邻源上限，过低会改变密集源场读数 |
| performance | gridRefreshTicks | 40 | 1–200 | 未变更拓扑的缓存寿命，结构变更会使缓存失效 |
| permissions | operatorLevel | 2 | 2–4 | 设备管理覆盖、性能与区块锚管理所需等级 |
| permissions | claimUnowned | false | 布尔 | 允许普通玩家认领旧无主设备。公网建议关闭 |
| chunkloading | chunkloadingEnabled | true | 布尔 | 加载锚总开关 |
| chunkloading | maxAnchorsPerPlayer | 2 | 0–128 | 个人限额 |
| chunkloading | maxAnchorsPerTeam | 6 | 0–512 | 团队限额 |
| chunkloading | maxAnchorRadius | 0 | 0–2 | 锚周围正方形半径，单位区块 |
| chunkloading | anchorFePerTick | 8 | 1–4096 | 每座锚的每刻费用 |
| chunkloading | offlineUnloadMinutes | 10 | 0–10080 | 现实分钟，含停服时间，0 表示立即暂停 |

原有 `climateEnabled`、`climateEffects`、`meltFreshNaturalPrecipitation`、`carbonRate`、`finiteTorches` 与 `[oncology]` 的 `enabled`、`spontaneousFindings`、`riskRate`、`progressionRate` 仍在原位置。客户端可用 `lookTelemetry` 控制准星卡片，`telemetryPosition` 选 `TOP`、`LEFT` 或 `RIGHT`，`deferToProbeMods` 默认检测到 Jade 或 WTHIT 即让位。手札与机器界面的工序按钮可检索物料，也可在世界中按默认键 `]`。

## 整合包与数据包 / Pack authors

- 通用物品与方块标签分别放在 `data/c/tags/item` 和 `data/c/tags/block`。`ores` 与 `raw_materials` 有 `lead`、`uranium`、`borax`、`fluorite`、`zircon`、`monazite`、`lithium` 七类。`ingots`、`plates`、`dusts` 覆盖铅、铀、锆、铪、钍，另有萤石宝石、萤石粉、锂粉、硼砂粉及原有存储块。只有真实对应的材料才能共享标签。样品、活度、堆芯组件、合格核药及探头仍校验自身数据。
- 基础加工包含 14 类机台共 59 条 `nucleolab:process`，另可检索加载的冶炼路线。联动包或数据包会改变可见数量。工序查询按当前世界已加载配方构建。自动化按输入顺序供料，产物槽只出不进。地浸与制氢接受水，冷却接口遵循各机器的专用规则。能量单位是游戏 FE，`simulate=true` 用于试探容量。
- 覆盖一条工序时，使用**同一命名空间与相对文件名**。下例路径为 `data/nucleolab/recipe/process/induction_furnace/zirconium.json`。保持所有必要字段，用 `/reload` 刷新，重新打开图鉴检查原料、产物及开销，再送入一件试料。

```json
{
  "type": "nucleolab:process",
  "machine": "nucleolab:induction_furnace",
  "inputs": [{"tag": "c:dusts/zirconium"}],
  "products": [{"id": "nucleolab:zirconium_ingot", "count": 1}],
  "fe": 1600,
  "ticks": 40
}
```

`fe` 是整批能耗，`ticks` 为加工时间。可选 `water_mb` 是每批毫桶数。`nuclide` 用于样品限制。`mode` 默认 `direct`，特殊模式有 `cooled`、`pgna`、`well`、`hydrogen`、`source`、`selection`、`checked`、`capture`。PGNA 的五个结果是候选产物，地浸受矿藏约束，DAC 受气候与供能约束，核药会检查批次及剩余活度。每个配方最多列 3 个输入、5 个产物，单台设备还受 [ProcessSpec](../src/main/java/com/nucleolab/process/ProcessSpec.java) 的槽位和能耗限制。请从 [生成的配方](../src/generated/resources/data/nucleolab/recipe/process) 复制最接近的原例。

The serializer uses the 1.21.1 singular `recipe` directory. Replace a recipe at its original path or add one under your own namespace. Each input consumes one item. `fe` is the batch total, `water_mb` is millibuckets, and `ticks` is the duration. Preserve mode-specific checks for isotope identity, sample cooling and clinical provenance. Use `/reload` and test a batch with stock and output space. The catalogue follows the live recipe manager.

接口参考 [NeoForge 1.21.1 标签](https://docs.neoforged.net/docs/1.21.1/resources/server/tags/) 与 [TicketController](https://github.com/neoforged/NeoForge/blob/1.21.1/src/main/java/net/neoforged/neoforge/common/world/chunk/TicketController.java)。
