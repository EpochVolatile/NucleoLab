[中文首页](../README.md)　·　[English](ENGLISH.md)　·　[实机图册 / Gallery](GALLERY.md#expedition)　·　[25.2.0](https://github.com/EpochVolatile/NucleoLab/releases/tag/v25.2.0)

# 从 24.5.0 到 25.2.0 / What changed since 24.5.0

**安装一份就够了。** 退出游戏并备份世界，用 [`nucleolab-25.2.0.jar`](https://github.com/EpochVolatile/NucleoLab/releases/download/v25.2.0/nucleolab-25.2.0.jar) 替换旧版。客户端和服务端统一使用 Minecraft Java 1.21.1、NeoForge 21.1.215 和 Java 21。原有建筑保留布局。想看重绘的展厅，请在空地新建。

**Install just one version.** Close the game and back up your world. Replace the old JAR with [25.2.0](https://github.com/EpochVolatile/NucleoLab/releases/download/v25.2.0/nucleolab-25.2.0.jar) on the client and server. Use Minecraft Java 1.21.1, NeoForge 21.1.215 and Java 21. Existing builds keep their layouts. Choose a new site to see the updated halls.

## 生存变化 / Changes in survival

**先带上备用灯芯。** 生存玩家新放置的普通火把默认在 12,000 游戏刻后熄灭，正常速度约 10 分钟。空手检查剩余时间和模拟排放。用木炭和线合成灯芯。以前放好的火把、创造放置、灵魂火把、红石火把和灯笼不变。服务器可在 `nucleolab-server.toml` 设置 `finiteTorches = false`，对后续放置生效，已有的限时火把继续计时。

**Pack spare wicks.** An ordinary torch newly placed in survival lasts 12,000 ticks by default, about ten minutes at normal speed. Inspect it empty-handed to read its remaining time and simulated emissions. Make wicks from charcoal and string. Torches already in place, creative placements, soul torches, redstone torches and lanterns keep their behavior. Set `finiteTorches = false` in `nucleolab-server.toml` to disable future conversions. Existing timers keep running.

打开实验手札的蓝图第 20–23 页。下面是四个可以独立试玩的场景。生存自建不需要命令。建造演示场景需要权限和已加载的空地，每次换一块场地。

Open blueprint pages 20–23 in the lab notebook. You can build the equipment in survival without commands. To try the four demos, use a separate, clear, loaded plot for each one with building permissions.

| 蓝图 / Page | 试一试 / Try this | 演示入口 / Demo |
|---|---|---|
| [20 · 同位素工坊 / Isotopes](RELEASE-24.31.0.md) | 从带批号的靶盒做到微电池。六种电池和两种透射源各有用途。<br>Follow a batch from a returned target to a microbattery. Compare six power cells and two transmission sources. | `/nucleolab demo isotope_workshop` |
| [21 · 照明 / Lighting](RELEASE-25.0.0.md) | 三种灯各开一盏，再关掉投光灯，看额定负载由 6 降到 3 FE/t。<br>Run one of each lamp, then switch off the floodlight. Demand drops from 6 to 3 FE/t. | `/nucleolab demo lighting_hall` |
| [22 · 孤网 / Island grid](RELEASE-25.1.0.md) | 给抽屉充电，切断主线，看看红路和黄路哪一路先灭。<br>Charge the drawers and cut the main supply. Which lights go out first, red or yellow? | `/nucleolab demo grid_pavilion` |
| [23 · 远征 / Survey](RELEASE-25.2.0.md) | 给空车装上带电抽屉。停稳后拿板测三次，再回站交板。<br>Fit a charged drawer. Record three stops on a slate and return it to the powered terminal. | `/nucleolab demo lunar_outpost` |

## 哪些地方值得再逛？ / Where to go next

各篇手册列出具体入口、原型资料和尺寸取舍。**站立玩家高约 1.8 格**。真实跨度、放大剖面和课堂缩比会在同一展厅出现。支持 `size` 的大型装置可先预览占地，例如 `/nucleolab scale flash size`。

The guides below list commands, design references and scale choices. **A standing player is 1.8 blocks tall.** A hall can combine full-size spans, enlarged cutaways and compact teaching models. Use the preview where available, for example `/nucleolab scale flash size`.

| 参观路线 / Route | 更新与图纸 / Changes and plans |
|---|---|
| 医学 / Medicine | [MRI、PET/CT、SPECT 与质子机架 / Scanners and gantries](RELEASE-24.6.0.md) · [从接诊台走到医学 FLASH / Clinic and medical FLASH](RELEASE-24.21.0.md) |
| 加速器 / Accelerators | [HEPS、μ 子环与推力舱 / HEPS, muon ring and thruster](RELEASE-24.7.0.md) · [束线剖面 / Beamlines](RELEASE-24.13.0.md) · [FLASH1 自由电子激光、HFRS、LHAASO / Laser and arrays](RELEASE-24.26.0.md) |
| 聚变 / Fusion | [SPARC、KTX、W7-X、NIF 与医用回旋机 / Fusion and cyclotron](RELEASE-24.8.0.md) · [七座展厅 / Seven halls](RELEASE-24.9.0.md) · [碎丸、偏滤器与 FRC / Pellets, divertors and FRC](RELEASE-24.10.0.md) · [NIF 与 CRAFT](RELEASE-24.18.0.md) · [磁体 / Magnets](RELEASE-24.19.0.md) · [J-TEXT 与 GDT](RELEASE-24.20.0.md) · [中性束与射频 / Beam and RF heating](RELEASE-24.27.0.md) |
| 电站 / Power plants | [十四种机组 / Fourteen plants](RELEASE-24.16.0.md) · [课堂堆 / Classroom reactors](RELEASE-24.23.0.md) · [双列汽机与安全壳 / Turbines and containment](RELEASE-24.24.0.md) · [水池与热室 / Pool and hot cell](RELEASE-24.25.0.md) |
| 探测器 / Detectors | [探头与读出 / Probes and readout](RELEASE-24.11.0.md) · [大型探测器内部 / Detector cutaways](RELEASE-24.12.0.md) · [亲手把晶锭带到抛光台 / Carry a crystal to the polishing bench](RELEASE-24.28.0.md) |
| 工程与计量 / Engineering and metrology | [塔体与试验台 / Towers and test stands](RELEASE-24.14.0.md) · [精密仪器 / Precision instruments](RELEASE-24.15.0.md) · [校准室、测距台与厂房 / Calibration rooms and industrial halls](RELEASE-24.29.0.md) |
| 课堂与园区 / Classrooms and campuses | [课堂剖面 / Classroom cutaways](RELEASE-24.17.0.md) · [靶盒转运、测氡与供电 / Transfers, radon and power](RELEASE-24.22.0.md) · [样品与两翼课堂 / Sample handling and classroom wings](RELEASE-24.30.0.md) |

## 联机与光影 / Multiplayer and shaders

- 先上车的人驾驶。换人时停稳再下车。两个人可以各带一张板，但终端只有一个共用槽位，记得取回自己的板。<br>The first rider steers. Stop before switching seats. Both players can bring a slate, but the recorder has one shared slot. Remember to take your slate back.
- 使用 Photon 1.4 时，第三人称近距离可能看到队友名牌被背景遮住。未装本模组时也复现过。临时把文字背景设为适用所有文字并将不透明度调到 0% 可以恢复显示，亮处对比度会下降。<br>With Photon 1.4 in third person, a teammate’s name can be partly obscured at close range. We reproduced this without NucleoLab as well. Applying the text background to all text and setting opacity to 0% helped, at the cost of contrast on bright backgrounds.
- Create 6.0.9 与 Complementary Reimagined r5.10.1 同装时，实测 Flywheel 从实例化渲染切回关闭状态。勘测和终端操作可用，其他机械的渲染表现可能不同。<br>With Create 6.0.9 and Complementary Reimagined r5.10.1, Flywheel switched from instancing to off in our test. The rover and terminal worked. Other machines may render differently.

[开发记录 / Development log](../PROGRESS.md)　·　[游戏数值及边界 / Teaching models](PHYSICS.md)　·　[更早版本 / Earlier releases](ARCHIVE.md)
