# 23.7.0 · 十套可运行的大型多方块装置

## 建造和操作

1. 在空地面对预定方向，运行 `/nucleolab scale linac_ring size` 查看范围。保持原位和朝向执行 `/nucleolab scale linac_ring` 建造。其他装置使用表中的 ID。建造命令需要相应权限。控制台可以用生存角色操作。
2. 在命令回显的坐标右键打开主控台，确认上方显示“就绪”。按原有实验执行按钮。成功后状态变为“运行中”，可用比较器读取 15。修改输入或切换参数后需重新执行。每次成功只结算一次，持续监测期间不会自动发物品、证书或成就。
3. 已绑定的控制台每 5 个游戏刻检查一次主体和配套构件。每次执行前另做即时复查。缺件、材质错误或底座朝向不符时停止输出，故障页显示所需方块、世界 XYZ、相对偏移与朝向。按提示逐件修复，底座按装置朝向还原。若为多个故障，修好一个再看下一个。
4. 修复后点右上角“复位”，再按原实验按钮重启。手动停机也按此步骤恢复。两台加速器控制器共享结构，各自单独复位。复位不重复上次实验，不自动补给耗材。
5. 长直线或环的一部分未加载时，控制台会显示需要加载的位置，输出为 0。请让队友靠近远端，或调整服务器视距。恢复加载后检查状态，再次执行实验。仅加载区块不会解除先前的故障停机。

## 比例与入口

以 1.8 格站立玩家为参照，主体每格约 1 米。圆环按中心线周长换算半径后取格点近似。下列尺寸只描述列出的部件。检修通道、支撑、颜色、切面和配套设备由游戏设计决定。

设施 | 命令 ID | 参考范围 | 内部和操作
---|---|---|---
六层对撞探测器 | `onion_collider` | CMS 桶身直径 15 格、轴长 21 格 | 抽出式端盖、双侧导轨、六层同心探测桶与读出柜。按事件重建按钮。
核电安全壳 | `containment_dome` | 参考 AP1000 钢壳直径 40 格、高 66 格 | 剖开迎面壳体，保留双侧换热模块、回路、检修平台和顶部环行吊车。执行安全演示。
质子放疗机架 | `proton_gantry` | 旋转直径 10 格、筒长 7 格 | 背面引入段绕到机架上方，末端喷头对准治疗床，左右为成像臂。执行游戏内的计划演示。
江门中微子探测器 · JUNO | `juno_sphere` | 内球 35 格、支承架 41 格 | 球面剖窗、光电探测层、池壁下段及顶部径迹探测平面。采集事件。
次临界嬗变装置 · CiADS | `ads_transmuter` | 前端 13 格、超导段 198 格 | 沿长直线设独立机柜、连线和检修支架。末端为教学剖面。执行演示。
研究型回旋加速器与储存环 | `linac_ring` | 回旋磁体 18 格、环中心线名义周长 48 格 | 开放磁极和扇形磁铁连接输运线，另设直线段、射频塔和终止屏蔽。直线段发射与储存环运行分别操作。
燃料循环峡谷 | `fuel_canyon` | 主楼外包约 305 × 19 × 32 格 | 参考历史厂房外形。吊车、驾驶室、玻璃观察廊和封闭展柜为博物馆式剖面。游戏加工成功后需取出成品并补料。
散裂中子源 · CSNS | `csns_hall` | 开敞隧道 240 格、环中心线名义周长 228 格 | 直线段、环、引出段及靶站相接，七条示意导管通向端站。发射脉冲并观察飞行时间结果。
上海同步辐射光源 · SSRF | `ssrf_ring` | 直线段 20 格、两环名义周长 180 和 432 格 | 增强器和储存环之间有转移段，沿切线布置七组光学构件与端站。执行晶体衍射测量。
中子计量大厅 | `metrology_hall` | 低散射室内净宽 17 格、深 23 格、高 18 格 | 高架平台、标定轨道、探头小车、影锥架和侧柜。证书发放另需空白证书与空输出槽。

[既有比例测绘表及逐项资料](RELEASE-23.5.0.md) · [CMS 的外形与分层](https://home.cern/press/media-kits/cms-upgrades-ls2/) · [江门中微子探测器](https://juno.ihep.cas.cn/PPjuno/202412/t20241223_895765.html) · [上海光源环与输运线](https://ssrf.sari.ac.cn/dkxzz/tbfs/jsq_gb/) · [散裂中子源的靶站与谱仪](https://im.csns.ihep.ac.cn/) · [TRIUMF 回旋加速器](https://triumf.ca/facilities-experiments/520-mev-cyclotron/) · [历史厂房](https://www.hanford.gov/page.cfm/purex)

## 已有场地

- 23.4 青色、23.5 和 23.6 蓝色带釉陶瓦底座沿用各自原图纸。进入存档不变动原建筑、物品或进度。旧场地可以直接运行，新增构件只在新建的淡蓝色底座场地生成。控制器记录自己的图纸和朝向，拆掉底座无法解除已绑定控制器的结构检查。
- 旧版研究储存环原来未配终止屏蔽，若提示缺少屏蔽，可在第二槽放入 `nucleolab:beam_dump_shield`。新的比例场地已放置这一实体方块。
- 新建的 `/nucleolab demo` 紧凑演示也检查原图纸的子系统与控制台。旧的完整紧凑演示首次打开或运行时识别。未绑定的独立教学桌继续按原玩法工作。中央园区课堂保留，比例园区两翼共用新场地图纸。
- 设备面板的数值来自游戏模型。比例图主要显示外形和功能分区。所示运行条件不能用于真实工程、放射防护或临床决策。

## English quick start

Use `/nucleolab scale <id> size` to preview a site and `/nucleolab scale <id>` to build it. Open the indicated console and run the original experiment. A successful operation turns the comparator output on. Removing a required part stops the machine. Match the block, world position and plinth orientation shown on the maintenance display. Reset the console and run the experiment again. Reset both panels separately for the shared accelerator. Keep all equipment chunks loaded. The blue and cyan legacy sites retain their previous layouts. For a legacy ring with no dump, insert a beam dump shield into slot two.
