# 26.3.0 · 在地面上展开图纸 / Draw on the ground

Minecraft 1.21.1 · NeoForge 21.1.215 · Java 21 · MIT

## 第一座池堆

用书和蓝色染料无序合成核理实验手札。右键打开，点「立体投影」。选择「教学池堆」，点「选定并放样」，主手拿手札右键地面。放样点是底部前缘的参考格，方向沿图纸纵深。留出足够的施工空间。

| 默认操作 | 用途 |
| --- | --- |
| `J` 或手持手札点击投影按钮 | 查看图纸、材料和首个冲突坐标 |
| `V` | 绕放样点顺时针转 90° |
| `Page Up` / `Page Down` | 从底层或顶层开始切片，再按翻层 |
| `Home` | 恢复全层和全套用料 |
| `End` | 只撤掉投影，保留实际施工 |
| 滚轮 | 左栏翻图纸，右栏翻用料 |
| 重新放样 | 手持手札重新指定地面 |

1. 从第一层开始，铺 9 块堆芯格架。第二层四角用池壁，中间放燃料，后侧中央放控制棒，其余用石墨。
2. 第三层正面中央放控制器，其余边缘用池壁。最后一桶水倒入中心，水面上方一格保持畅通。第四张切片检查这格净空。
3. 红格代表位置或朝向不符合要求。按 `J` 查坐标，拆错件、补件，靠近未加载的区块再读数。核对层号与世界 Y 值。几何齐全后仍须检查主控。需要供电回路时选「池堆与发电回路」。
4. 物料数字依次为待放、持有、尚缺。每份水源按一桶计，可用同一空桶往返取水。套件只在基座层计料，照着金色落点放下套件即可。完整投影中未加载部分仍预留材料，属于保守估计。
5. 仪器独立安装时站立放下。大型厅内的紧凑台需潜行放置。弧形护罩用铁锭、石英和青色染料合成，壳体分段将染料改成蓝色，每批 8 件。投影开启时在可见层的目标格使用对应空白件，放置时自动成形。拆下的成品保留原有轮廓和朝向，可原位复用。
6. `FLASH` 舱只需一个套件。净空 3×3×3，近环下方正中是落点，床头还会伸出一格。输电档在两处落点各放一座塔，另备卷轴连接。电炉或锚支路在架内插入已充电抽屉，区块锚需实际注册。聚变机组须给面板前方下层的缓冲器充电。

## 范围和配置

| 目录 | 图纸数 | 内容 |
| --- | ---: | --- |
| 入门 | 7 | 池堆、发电、FLASH、区块锚、感应炉、DAC、教学托卡马克 |
| 园区 | 7 | 大池堆、气候园、村校、输电档、升压站、降压站、储热罐 |
| 反应堆 | 14 | 按堆型区分的堆岛与配套 |
| 聚变 | 11 | 含廊架、供电、识别砖和服务设备的主厅 |
| 大型厅与课堂版 | 84 | 42 种设施各两套 |
| 仪器 | 83 | 站立安装的原尺寸占位 |

材料表核对当前选层的直接放置物，包括水源份数。它不代购耗材、反应物、充电抽屉、跨档导线或施工脚手架。方向标识表示目标方块状态，部分机器正面朝向放置者。游离的透明几何没有选取箱，实际点击的仍是原世界。长距离结构采用分区显示，先靠近相应区块进行本地检查。完成提示仅说明图纸吻合。

客户端 `projectionEnabled` 负责总开关，`projectionOpacity` 为 0 到 1，默认 0.51。设为零会关闭投影。`projectionDistance` 默认为 112 格，可在 16 到 192 格间调整。`effectDetail` 控制近处细节预算。键位可重绑。切换世界、维度或断线后重选。服务器没有常驻投影状态。旧手札、旧建筑、掉落规则与进度保留。

## Build in survival

Craft Field Notes with a book and blue dye. Select **3D Plans**, pick a drawing, choose **Mark on ground** and use your main-hand book on a block's top face. The datum is on the near edge. `J` opens the bill with the first conflict, `V` turns clockwise, `Page Up` and `Page Down` isolate floors, `Home` restores all layers and `End` clears the overlay. Scroll either pane to page through it.

Start with the nine floor grids of a teaching pool. Build the core, enclose the rim, face the panel outward and pour a water source in the centre. Keep the space above it clear. Blue ghosts vanish when matched. Red marks wrong material, direction or blocked space. Walk closer to check unloaded areas. The numbers mean remaining, held and short for the chosen slice. Water is counted by fill. Keep the empty bucket.

Use the gold socket for a kit. A single FLASH bay occupies 19 cells. Stand to place a floor machine, sneak to place a compact console. Craft eight blank fairings with iron, quartz and cyan dye. Use blue dye for instrument sections. Place the right blank in a visible target cell to form it. Recovered sections retain their original profile and facing. Provide a charged drawer for a branch, a spool for the pylon span and power for the buffer in front of the fusion panel. Inspect the controls before operating the equipment.

The client options are `projectionEnabled`, `projectionOpacity` (0–1, default 0.51), `projectionDistance` (16–192, default 112) and `effectDetail`. At zero opacity the overlay closes. Keys can be rebound. A projection never generates blocks or claims chunks. Re-select after disconnecting or changing dimension. The only new request to the server accompanies manual placement of a matching blank. Existing saves and progression require no conversion.
