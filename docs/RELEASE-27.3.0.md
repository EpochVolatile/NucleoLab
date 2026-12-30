# 27.3.0 · 星海核舟 / Asteria

Minecraft Java 1.21.1 · NeoForge 21.1.215 · Java 21 · MIT

## 从泊位到第一张星图

在主世界搭一小段高空平台，给施工炮留出操作席和物料箱的位置。也可以从末地外岛出发。在手札里选 **星海核舟**，把图钉放在泊位入口的中线上。按朝向预留宽 77、高 18、深 73 格。主控在前方第 26 格，比图钉高 2 格。主世界要求主控 Y ≥ 180。末地请让整站远离 X=0、Z=0 上方，原版返程门可能生成在这条轴线的最高处。

用工程委派板请 3 级总师就位。空场共需安装 5,883 份材料，施工与校准合计消耗 188,416 FE。物料与电力可边施工边补。另有 978 格需要留空，包括散热板两面的净空。可以先在手札中切到对应高度检查。初次用施工炮可参考[建造师手册](RELEASE-27.0.0.md)。

1. 从泊位沿黑色中线走进玻璃穹顶。主手依次拿微电网储能抽屉、碳化物燃料棒、液氙瓶右击飞行主控。再装入档案玻片和紫水晶碎片。空手打开面板，选「开始」。运行中的站会持续消耗维生电量。结束值班时记得断电。
2. 等观测完成，对照四条径迹。找从上方入射、刚度为正、有电磁簇射和过渡辐射信号的候选。选错可重看数据。答对后取出原始星图和两份隔振蓝图。
3. 手持星图右击。金色为硬能段，青色为软能段。用「六路计数」查看三对探头的原始读数，正负方向相减得到定位向量。拖动计数曲线定位到一帧，空格切换播放，左右键单步。两条虚线夹住累计净计数的 5% 到 95% 区间。T90 表示这段时长。下方独立的带电粒子轨迹按刚度绘制，横向偏移放大 30 倍。
4. 把原件放入[荣誉馆](RELEASE-27.1.0.md)的展柜或陈列墙。访客从展签可以回放同一次观测，不能取物或据此获得发现进度。教学复制件只陈列展签。观测计入光子与电子两个馆藏类别，正电子是电子的反粒子。对撞机的收集进度仍须本人实验完成。

## 用两份蓝图安排一次返回任务

在飞行主控放料。自动化接口的 0、1 槽依次对应下表两种投入，2、3 槽只出料。费用是实验本身的用电。维生另用 24 FE/刻，双机推进再加 28 FE/刻。系统以 600 刻为一个周期，前 80 刻推进，随后 24 刻等待振动衰减，剩余 496 刻适合长晶。暂停时保留生长位置，期间不会重复支付实验费用。

| 工序 | 投入 0 和投入 1 | 实验用电 | 有效刻数 | 产物 |
| --- | --- | ---: | ---: | --- |
| 轨道观测 | 档案玻片、紫水晶碎片 | 21,600 FE | 180 | 原始星图、隔振蓝图 ×2 |
| LYSO:Ce | 稀土氧化物、铈掺杂剂 | 43,200 FE | 240 | 航天级闪烁晶锭 |
| NaI(Tl) | 提纯卤化盐、铊掺杂剂 | 28,800 FE | 200 | 干燥返回管中的航天级晶锭 |
| 12N 锗再生长 | 常规 12N 锗锭、惰性气瓶 | 61,600 FE | 280 | 航天锗单晶 |
| 展览单晶 | 航天锗单晶、隔振蓝图 | 38,400 FE | 240 | 带出炉记录的展品 |

**做两批锗。** 一份锗和一张蓝图可以在轨道炉中制备展品。另一份锗和蓝图带回地面，配合陶瓷馈通件、电荷灵敏前置放大器、同轴信号电缆在工作台合成航天探头。关闭高纯锗谱仪偏压后替换探头，检查杜瓦、真空和温度，再接通偏压采谱。比较同一条件下的 662 keV 峰宽。拆头会撤销偏压，仪器重新完整后仍需手动接通。

**带回两种闪烁体。** 在光学抛光台加工毛坯，再用手套箱装配。NaI(Tl) 在第一次切磨时开管，之后要尽快密封。再次抛光不能清除潮解损伤。用相同的双碱光电倍增管、铯‑137 与钴‑60 做可比标定，再试着识别钾‑40。闪烁体报告给出相对半高宽，锗谱仪的峰宽单位是 keV。

## 对接、补给、故障与升级

- 只让一台已改装的巡迹号停在入口内第 4 格附近。制动停稳，有车和站操作权的乘员可空手使用身旁接头。每次最多充 6,000 FE，站里至少留下 2,400 FE。车辆需自行驶入，泊位不提供跨维度传送。
- 补给口的第 4、5、6 槽分别装抽屉、燃料元件、氙瓶。FE 口只接收。抽屉可带电量退回。「退补给」返还未启用的元件和氙瓶。已打开的存量留在动力舱。自动批次自行分类，产物无玩家署名。只读参观可查数据，不能开机、调取物资或绕过科研团队的锁。
- 散热板上下都要空。按准星提示找到故障坐标，检查缺件、朝向和遮挡。损坏会停机，即使此时还没有达到 450 K。过热后降到 420 K 或以下才能复位。断电后仍可辐射散热。值班时抽走电池会触发维生告警。装回抽屉，补足当前实验与母线用电，在主控复位。若已手动断电，还要重新启动。
- 机组所在区块未全部加载时，会冻结热计算、用电、推力和实验进度，不会为运行而强制加载。可等同伴返回远端翼面再继续。演练册或值班屏可发起散热翼和供电演练，前者先卸载、后备用电，后者顺序相反。随后都要巡检并复位。真实故障优先，演练不发放发电堆勋章。
- 管理员用 `/nucleolab scale orbital_station size` 查看当前朝向的场地，去掉 `size` 后分批施工。演示站带半电抽屉、四个元件、两瓶氙和一份观测材料。主世界低空演示保留空气对流，方便与高空比较。生存新站空仓交接。
- 原有存档无需手工修改。旧晶锭、探头和谱卡沿用地面参数。原荣誉馆不自动改造，可手动加两台展柜。客户端和服务器请同步升级。没有新增必装模组。改造旧建筑前请先备份世界。

## First flight

Pin the **Asteria** plan at the centre of the berth entrance. Leave 77 blocks across, 18 up and 73 ahead. Put the bridge 26 blocks ahead and two blocks above the pin. In survival the bridge must be at Y ≥ 180 in the Overworld or in the End. Leave the End's central X=0, Z=0 column and the exit fountain clear. A level 3 engineer can assemble a fresh site with 5,883 units and 188,416 FE including calibration. Keep 978 clearance cells empty. The cannon can accept deliveries during construction.

Load a microgrid drawer, carbide element and liquid xenon, one right-click at a time. Insert one archive slide and an amethyst shard. Open the bridge empty-handed, choose **Run** and compare the four charged tracks. Look for an incoming candidate with positive rigidity, an electromagnetic shower and transition radiation. The positron and burst are independent events. Take the chart and two isolation plans.

Use the chart to switch between the Hammer map and the six raw counts. Subtract the opposing channels to obtain a direction vector. Drag across the histogram to seek, use Space to play or pause and the arrow keys for single steps. Cyan and gold denote soft and hard net counts. The dashed lines span 5% to 95% of the cumulative counts. The lower track magnifies the transverse axis by 30. A visitor may replay an original through a museum label. A study print has no raw record. Automatic watches are anonymous. A human observation contributes to the museum's photon and electron categories. Collider tasks remain independent.

| Inputs in ports 0 and 1 | Laboratory cost | Active ticks | Output in ports 2 and 3 |
| --- | ---: | ---: | --- |
| Archive slide and amethyst shard | 21,600 FE | 180 | Chart and two plans |
| Rare earth oxide and Ce dopant | 43,200 FE | 240 | LYSO:Ce |
| Purified halide and Tl dopant | 28,800 FE | 200 | NaI(Tl) in a dry ampoule |
| Existing 12N ingot and inert gas | 61,600 FE | 280 | Regrown flight germanium |
| Flight Ge and one plan | 38,400 FE | 240 | Exhibition boule |

Run the Ge growth twice. Put the first crystal and a plan back into Asteria for a display specimen. Take the other pair home. Add a ceramic feedthrough, a charge-sensitive preamplifier and a coaxial signal cable at the crafting table. Switch off the bias, replace the head on your cold HPGe Dewar, check the vacuum and temperature and enable the bias again. Compare the two spectra under identical conditions. For scintillators, polish and assemble them in the glovebox workflow. The first cut opens the NaI(Tl) ampoule. Fit the seal promptly. Re-polishing cannot undo water damage. Calibrate with Cs-137 and Co-60, then test K-40. Relative scintillator widths and absolute Ge widths have different units.

## Operations and migration

Life support draws 24 FE/t and the two jets add 28 FE/t. A 600-tick cycle begins with 80 thrust ticks and 24 settling ticks. The axial furnace grows during the 496 remaining ticks. Use slots 4–6 for the drawer, fuel and xenon. The energy port is input-only. Return unopened stores and retain charge in the removable drawer. Leave the reserve online during observations. Park a single refitted rover four blocks into the berth and brake. Either authorised rider can click the coupler empty-handed to take up to 6,000 FE while leaving 2,400 FE aboard. The berth does not move vehicles between dimensions.

Keep both panel faces clear. Follow the HUD to the exact position and orientation. A missing part, blackout or overheating interrupts the run. Restore the physical station and enough power for the entire next step before resetting. A thermal trip at 450 K requires cooling to at most 420 K. Radiators keep working after shutdown. A missing chunk freezes the simulation until the vehicle or crew brings it back into view. No operating ticket is issued. In training shed loads first for a radiator incident and select reserve first for a blackout. Complete the other step, inspect and reset. A physical incident interrupts the exercise.

Operators can preview the site with `/nucleolab scale orbital_station size`. Omit `size` for staged construction with a half-full drawer, four elements, two xenon bottles and one observation kit. A ground demonstration uses air convection. Existing crystals and probes use their ground parameters. Old museums keep all original displays and can receive two new pedestals. Upgrade the server and clients together. No mandatory dependency was added.

## 服务器设置 / Server settings

`nucleolab-server.toml` → `[orbital]`。六项默认开启。All six options default to true.

| Key | 关闭后的行为 | When disabled |
| --- | --- | --- |
| `requireOrbitalSite` | 可在地面研究，仍有空气对流 | Accept ground lessons with ambient heat exchange |
| `requireDrawerAndPower` | 授课电源，不能靠它给真车充电 | Simulate power without filling a physical drawer |
| `requireXenon` | 保留推力周期，停止扣氙 | Model thrust without consuming xenon |
| `requireCoast` | 推进和衰振阶段也可长晶 | Allow growth during burns and settling |
| `manualReset` | 排除故障后自动解除闭锁 | Clear the trip on repair. Structural checks remain active |
| `identifyTrack` | 手动观测也自动判读 | Auto-tag candidates on manual runs |

游戏场景用高度模拟轨道环境，站体固定，环廊灯列显示旋转。零缺陷是游戏品级，实物晶体仍有缺陷。See [physics notes and references](PHYSICS.md) for free fall, heat exchange, detector response and the limits of this teaching simulation.
