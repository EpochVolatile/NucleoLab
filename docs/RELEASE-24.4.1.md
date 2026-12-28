# 24.4.1 · 高设备交互修复 / Tall equipment

在同一列留出上下两格。上方已有方块或液体时，放置会被拒绝，不消耗设备。放好后，别的方块不能再占用上格，选取轮廓只覆盖实际部件。对准上半部和底座都能操作主机。生存模式使用合适的工具拆除任一端，只回收一台设备，内部物品随主机释放。

Leave two clear cells in the same column. A blocked upper cell prevents installation without consuming the item. The upper cell reserves space while its hit area follows the model. Use either section to operate the machine. Mining either end with a suitable tool in survival returns the machine once and releases its contents.

| 设备 | Registry path |
|---|---|
| 中子测井钻机 | `neutron_logging_rig` |
| 核化工分离塔 | `separation_tower` |
| 地浸抽液井 | `isl_wellhead` |
| 地浸注液井 | `injection_well` |
| HEPS 纳米成像线站 | `heps_nano` |
| HEPS 相干衍射线站 | `heps_diffraction` |
| 中子照相室 | `neutron_chamber` |
| 钴源辐射育种舱 | `breeding_chamber` |
| DEMO 聚变并网单元 | `demo_grid` |
| 高温堆硫碘制氢厂 | `iodine_plant` |
| 深地处置库 | `deep_repository` |
| 地下水监测井 | `monitoring_well` |
| 同位素供电监测站 | `isotope_monitor` |

## 旧档 / Existing worlds

退出游戏并备份存档，在 mods 文件夹中用 24.4.1 替换旧版。联机时双方使用同一版本。原主机 ID、朝向和方块实体数据沿用旧格式。区块开始运行时只给空闲的上格补入 `nucleolab:station_top`。若那里已有建筑或箱子，可先操作底座。移开上方方块后，上部在后续游戏刻恢复。新辅助方块没有独立物品、菜单或战利品。

Back up the world and replace the previous JAR on the client and server. Existing base IDs, facing and block entity data are retained. Ticking chunks restore missing upper sections only in air. If an existing build occupies that space, use the base until the obstruction is removed. The auxiliary block has no separate item, menu or loot.
