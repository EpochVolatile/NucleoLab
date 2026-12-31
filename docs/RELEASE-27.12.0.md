# 27.12.0 · 长期模拟、存档回读与体征同步 / Long runs, recovery and monitor traffic

Fixed-size inventories retain their slot layout when older saves omit the size. A malformed team entry no longer prevents the next one from loading. An unknown access policy falls back to private.

## 一百个游戏日

纯 Java 逐刻推进 2,400,000 刻。累计供电 2,457,600,000 FE，交付 2,403,120,000 FE，线路损耗 54,480,000 FE。供电累计超过有符号 32 位整数上限。熔盐期末余热为零，进出能量账相符。轨道推进剂计数 184,572,000，建造师完成 4,000 次项目结算。每刻核对停放载具，每秒核对一次空气、气候与临床状态。见 LongRunTest.xml。

## 修复与回归

* 在 184 种默认状态设备上分别运行空标签、原样、负数、极大值、极小值和异常字段等六组回读。首轮 418 项失败，修补后余 50 项，再修后为零。成品包 GameTest 再次执行 1,104 例，检查读取、重存和数值有限性。
* 固定槽位由设备定义。异常读数沿用缺字段时的默认值。气候、房间和团队数据分别测试无效标识、非有限值和缺失身份。未知权限退回私有。损坏记录可能被跳过，维护存档前仍应保留备份。
* 16 名内存连接玩家各采样 60 次，中途一次风机切换。按旧逻辑计算为 960 包、32,640 字节。实测 112 包、3,808 字节，减少 88.33%。每人 6 次定期更新和 1 次风机变化。编码统计不含协议头、压缩及其他模组流量，连续变化时仍会按采样频率发送。

## 证据边界

一百日测试覆盖上述内核和计数器。没有让完整 Minecraft 世界运行一百天，也没有给每个火把、团队、车位、工单和持久化表逐刻做读写。默认方块实体测试不能代表所有装有物品的机器或所有物品组件、附件、旧版数据格式。数据包测试使用受控读数，不能推算密集服务器的总带宽。

气候累计电量和病程序号达到 long 上限后保持上限。气候和房间读档分别最多接受 4,096 条局地记录。体征按原频率采样，有变化时发送，静止时每 200 刻刷新一次。模拟中的病程与环境读数仅用于游戏。

Energy counters and episode numbers saturate at the long limit. Monitor sampling stays independent of network traffic. Unchanged readings refresh every ten seconds at 20 TPS.
