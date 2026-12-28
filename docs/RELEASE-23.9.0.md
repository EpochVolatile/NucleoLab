# 23.9.0 · 电离辐射国家计量基准院

## 到访与操作

在平坦空地朝向预定正门执行 `/nucleolab scale metrology_institute`。沿中央连廊入院，左侧青色是 X 射线，右侧橙色是 γ。备品间在 X 厅外侧，三只桶分别放剂量、活度和中子器材。两排支路通向 03 至 10 室。另有低散射中子厅与小角中子散射束线。大厅内的真人比例参照为站立玩家约 1.8 格。

1. 在观察窗前打开控制台。依次检查仪器、板体模、空白证书和输出槽。取出前两件物品时可从窗后看到滑台上的对应部件消失。
2. 点击距离改变纵向位置。X 厅还可用下方管位键切换四个横向位置。滑台移动时禁止测量。到达 X 厅的 4.60 m 停放位后，再按一次距离回到 0.60 m。γ 厅只作纵向移动。
3. 让所有玩家和生物离开台面，确认对准和准直，再发证。输出被占用时不能再次签发。灯亮代表装置完整、停稳且输出槽中有签发结果。光线为教学用的可见对准线。
4. 拆掉轨道或主机部件后，面板显示预期方块及世界坐标。提示空气时请移走障碍，也要确认该处区块已加载。复原后滑台继续未完成的行程，需再次手动测量。控制台本身损坏时，先恢复周边和带色底座，再按住潜行键原位放置同型控制台。新台不会补发耗材，重装的 HPGe 台需用 Eu-152 重新建立效率曲线。

旧园区原地保留。小型版指令 `/nucleolab metrology_institute` 保持原布局。新建筑需要在另一块空地生成。旧桌没有房间标记时继续使用原来的多模式菜单和原距离档位。联机双方均更新到相同版本。

## 尺寸和布局依据

一格按一米处理。下表对应多家机构公开的设施或仪器，未取得某一座国家计量院的整套竣工图。01 的尺寸指校准区，02 指含隔墙的控制区和照射区总长。03 至 10 的房间统一采用 7 × 8 m 教学开间，公开资料可核对到仪器的部分尺寸。表中标明示意或放大的部件不可据图反推原机尺寸。

| 编号 | 公开资料 | 本版落地与简化 |
|---|---|---|
| 01 X 射线 | [NIST 空气比释动能校准设施](https://www.nist.gov/programs-projects/calibration-services-new-calibration-facility-x-ray-air-kerma)的校准区为 11 × 7 m，有观察窗、独立设备间、四管和 4 × 4 m 双轴定位系统，测量距离为 0.60 至 4 m | 校准区内墙间 11 × 7 格，另设控制间和备品间。横向四站跨度 4 m，纵向 0.60 至 4 m 可测，额外 4.60 m 为游戏停放位。管位与两档谱质分开选择 |
| 02 γ 射线 | [UPC / INTE 的 LCD 实验室研究，第 25 至 28 页，表 13](https://upcommons.upc.edu/bitstreams/30bbecdf-e683-4ce5-8f73-672446ccba57/download#page=25)记录的房间为 17.80 × 5.9 × 4.5 m，铝制电动滑台的总长为 8.40 m，有效行程为 6 m | 内墙间 18 × 6 × 4.5 格。保留控制隔间、观察窗、单轴驱动、8.40 m 轨道和 6 m 行程。1 至 7 m 是游戏取值，轨台支座和照射头外形经过简化 |
| 03 自由空气电离室 | [NIST SP 250-58 表 6-2](https://nvlpubs.nist.gov/nistpubs/Legacy/SP/nistspecialpublication250-58.pdf#page=26)列出 Wyckoff–Attix 室极板间距 200 mm、高度 268 mm | 平行电极和保护结构以放大剖面示意，检查温压、极性等修正 |
| 04 石墨空腔室 | [NBS 石墨空腔基准](https://nvlpubs.nist.gov/nistpubs/jres/78A/jresv78An4p465_A1b.pdf#page=3)包含 50 cm³ 级空腔 | 石墨壳体、采集极和支撑件放大展示，独立校核保护环 |
| 05 水量热计 | [NIST 水量热计剖面，第 2 页](https://nvlpubs.nist.gov/nistpubs/jres/099/jresv99n2p121_A1b.pdf#page=2)标有边长 30 cm 的水箱 | 箱芯边长 0.30 格，外部恒温护罩和测温引线放大，面板显示温升和热缺陷修正 |
| 06 锰浴 | [NPL 报告，第 7 页](https://eprintspublications.npl.co.uk/3330/1/DQL_RN13.pdf#page=7)为直径 98 cm 的球形浴槽，接两座储液器 | 分层球壳直径约 0.98 格。两储液器移到同室，原教学计算半径取整为 50 cm。检查溶液、泵、源与修正 |
| 07 4π β–γ 符合 | [EML 仪器说明](https://www.wipp.energy.gov/namp/emllegacy/procman/Sect4/4_5-2.pdf#page=12)将计数室夹在两块 7.6 × 12.7 cm 的 NaI(Tl) 晶体之间 | 上下探头和中间样品层以放大剖面呈现，使用 Co-60 |
| 08 TDCR | [NIST 三双符合比系统](https://www.nist.gov/programs-projects/basic-metrology-advancing-triple-double-coincidence-ratio-liquid-scintillation)采用三个探测通道 | 顶部按 120° 布置，中央样品瓶放大，检查三管平衡与淬灭 |
| 09 井型活度计 | [CRC-712MX 手册，第 14 页](https://assets-mirion.mirion.com/prod-20220822/cms4_mirion/files/capintec/PDF/manuals/crc-712mx-dose-calibrator-manual-revision-c.pdf#page=14)列出井径 6.1 cm、井深 25.4 cm | 样品插入件参考井尺寸取 0.06 × 0.25 格。外井和吊架放大，核素档位与样品匹配后测量 |
| 10 HPGe | [Mirion 747 屏蔽体](https://www.mirion.com/products/technologies/spectroscopy-scientific-analysis/gamma-spectroscopy/detectors/hpge-shields-accessories/747-747e-lead-shield)底座冷指孔径 12.1 cm | 可视剖面示意冷指、探头和屏蔽体。0 / 15 cm 两个样品架位置联动符合相加修正，预建台已有 Eu-152 曲线 |
| 11 低散射中子厅 | [NPL 低散射厅](https://eprintspublications.npl.co.uk/417/1/cira4.pdf#page=5)约 17 × 23 × 18 m | 沿用既有大型中子厅和影锥、热柱双模式，复验控制台与缺件停机 |
| 12 小角中子散射 | [NIST 30 m SANS](https://www.nist.gov/ncnr/ngb-30m-sans-small-angle-neutron-scattering) | 沿用既有 30 m 级教学束线，作为院内相邻科研装置单独复验 |

两厅共用的 [ISO 水板体模外形](https://upcommons.upc.edu/bitstreams/30bbecdf-e683-4ce5-8f73-672446ccba57/download#page=20)取 30 × 30 × 15 cm。仪器在朝向照射头的一侧，支持在控制台装卸。轨床和机架是可拆的世界方块，移动桥架、仪器和细部由控制台渲染，不能在台面上逐件拾取。所有计算、发证和占位联锁都在服务端进行。时间、材料、透明观察面、检测器响应和不确定度均为教学简化，游戏证书仅供模组内使用。
