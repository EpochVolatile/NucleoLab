# 核理视界 26.0.1 · 实验室交接班
Minecraft 1.21.1 · NeoForge 21.1.215 · Java 21 · MIT

## 给值班同学

- **园区施工**　GIF 和仪控园区在勘察期间分开画堆区、步道和侧厅，逐批检查施工位置。勘察阶段会多花一些游戏刻。用 `/nucleolab build status` 查看进度。动工后遇到新障碍仍会停止，已建部分会保留。
- **参观与控制**　进入别人的实验室，先看机台旁的只读标记。通知弹出时，剂量、车辆和设备读数会挪开。角色死亡后留在途中的反应堆操作会被拒绝。
- **教学托卡马克**　检查已有锁时补上属于该结构的线圈与真空室。相邻的独立设备保留自己的归属。若边界一侧正在休眠，先让整座设备进入加载范围再换锁。
- **风机与送样**　已付电的排氡时段可以跨重启延续。睡觉不会让药瓶在一瞬间过期。损坏的活度和采样时间不能用于送样。
- **水与检修**　13 种原本可能被液体替换的设备方块保留精细轮廓，也能抵御水流。双格设备仍可从上半部正常拆除。普通火把仍怕水。

## 服主升级

备份世界，停服后同时更换服务端和客户端模组，保留原有配置和数据包。旧团队、成就、工序和物品标识保持不变。缺少风机截止刻的旧记录会按原先的首次供电逻辑启动。升级不会自动重建过去已被水冲走的部件。

本次回归覆盖专服类引用、跨区块与重启、联机权限和掉落、管道输入、游戏时钟、客户端重载和模型、并发压力、双语小屏布局。16 个模拟连接用于服务端负载测量，真实客户端另测界面与光影。

## On shift

GIF and I&C parks now prepare their reactors, paths and halls independently and survey the combined plans in batches. Allow extra ticks before the first placement. Check `/nucleolab build status`. An obstacle added during construction still stops the job and leaves completed work in place.

Look for the read-only badge when visiting another lab. Telemetry makes room for notifications. A control request arriving after its operator dies cannot change the reactor.

Checking a protected teaching tokamak picks up its coil and vacuum cells without claiming unrelated equipment. Bring the entire installation into loaded chunks before changing ownership. Fans retain paid ventilation time over restarts. A night in bed does not charge a night of vial decay. Invalid timestamps and non-finite activity cannot pass sample intake.

Flowing water leaves thirteen previously vulnerable device blocks intact, including the top of a two-block station. They retain their shaped collision. You can still dismantle the top. Ordinary torches still wash away.

## Upgrade

Back up the world, shut down and replace the mod on both sides. Keep existing configs and packs. Team, advancement, process and item IDs remain valid. Old fans without an expiry use their previous startup behavior. Rebuild parts already lost to water by hand.

The test set covers server linkage, chunk and restart continuity, multiplayer access and drops, automation, clocks, reloads and geometry, simulated server load and bilingual layouts. The 16 simulated connections measure server load. Graphics and interaction checks use a separate game client.
