# 27.9.0 · 仪器权限与联机读数 / Instrument access and telemetry

A reference head now checks the desk's permissions before moving a sample. Machine sections inherit the controller's access policy and resist fluid replacement. Field panels build their faces on first use in the current resource generation.

计量探头和落地仪器的副部件沿用主机权限。探头允许所有者在主机菜单中操作，其他设备的菜单无法代替该主机。成型提示在计数器跨越有符号整数边界时仍只持续两刻。手持仪器不会沿用同坐标旧设备的读数。

## 实测范围

* 对非客户端的 1,672 个编译类检查了 Minecraft 客户端、Blaze3D、LWJGL 和本模组客户端包引用。命中数为零。NeoForge 数据生成器仍使用 NeoForge 模型生成 API。788 张贴图均为 16×16。
* 服务端有五种自定义入站消息。工单与成型只暂存选择，实际交互时重新核对。载具使用当前驾驶席，反应堆使用原菜单和主机，遥测由服务端视线确定目标。博物馆、XFEL、空间站和团队操作也有原版交互或菜单路径。
* 在同一刻交替操作井型仪器，样品只归还一次。团队成员连续退出并重入 32 次仍只领取一次启动包。专服分别验证了访客权限和水流接触仪器外壳。施工炮在 15/30 时停服，回读比较了工单、物料箱、展柜、建造师关联及团队展区和点数。
* 同轮候选包的五类电站重新开服后 NBT 相同，实际缺块时待机 100 刻无漂移，恢复后无故障。三类带批次进度的机组存盘时分别为 50、49、48。XFEL 在 100/200、空间站在 90/180 重启，卸载期间分别观察 85 和 200 刻。两处都完成了后半程并释放测试票据。
* 候选专服遍历了 184 种带方块实体的默认状态、六面和无方向访问。共发现 1,239 个接口，执行 2,485 项检查，85 种比较器输出在 0–15 之间。精确输出另测了离心机堵塞与供料。物料箱可以退还空桶。Create、AE2 和 Tinkers 实装共核对 176 条配方、202 种组合及 80 项工艺。另测溜槽、AE2 接口和浇注口。
* 项目中先前的客户端实测覆盖 74,432 个模型状态、4,856,232 个四边形及资源重载。高压线路跨区块、光影和客户端重载记录来自先前候选包。本轮没有将这些结果计作最终包复测。没有逐机穷举全部红石时序、睡眠、跨维度、同刻抽屉交互和半程停服组合。16 人 GameTest 使用内存连接。


遥测每四刻最多请求一次，读数保留十六刻。拆换主机后，旧读数立即失效。显示计时不会推进物理模拟。教学设备的 FE 是游戏单位。

Telemetry requests are spaced by four ticks. Readings expire after sixteen ticks or on instrument replacement. Display timing does not advance the simulation.
