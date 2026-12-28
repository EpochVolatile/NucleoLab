# 23.14.0 · 圆形机架、精密实验室与探测器馆

先到空地，面向计划的纵深方向执行 `/nucleolab scale quantum_nuclear_lab size`。确认占地和区块加载后，用 `/nucleolab quantum_nuclear_lab full` 建造。下表中的名字均可替换示例园区名。单体使用 `/nucleolab scale penning_trap`。建造指令要求管理员权限。无后缀入口仍建造原教学场地，旧存档中的建筑不会原地扩建。

## 去哪座馆

| 园区 | 从入口向前看的工位顺序 |
|---|---|
| `quantum_nuclear_lab` | 彭宁阱、吴氏杜瓦、ALPHA-g |
| `precision_frontier_wing` | SANS、超冷中子双工位、缪子储存环 |
| `quantum_bio_wing` | 3 T MRI、微束载台、钍核光钟 |
| `nuclear_history_museum` | 奥克洛、AMS、芝加哥一号堆 |
| `nobel_hall` | 水切伦科夫探测器、液氢气泡室、引力红移塔 |
| `engineering_frontier_hall` | 医用回旋、偏滤器、熔盐化学回路 |
| `advanced_lab` | 锗和硅区熔、三类谱仪、二维束斑与表征。后方接彭宁阱和低温杜瓦 |
| `detector_park` | 气体、闪烁体、半导体。后方接对撞谱仪和缪子成像 |

另外六个园区也能通过 `full` 进入实建翼楼。工业辐照和同位素电池在 `applied_nuclear_park`，锗阵列和碎丸注入在 `grand_20_sanctuary`，缪子成像和氚循环在 `centennial_pavilion`，重水、海淡和场反位形在 `civilization_pavilion`，核热与核电推进在 `frontier_spaceport`，引力波与恒星实验在 `cosmos_antimatter_dome`。聚变园区也支持 `fusion_park full`。

## 操作与回读

中庭和实体机台使用同一份物品栏。玩家换样后，另一端也会看到变化。拆掉必要部件会显示位置，修好后按重启并重新测量。可拆弧面外饰与必要硬件分开。弧面分段共用像素轮廓生成网格和碰撞。放回掉落的分段时保留原扇区。

* 彭宁阱识别锂-11、锡-132 样品或反物质约束瓶。模型按一价锂、十价锡或反质子计算频率。杜瓦分别装钴-60 源和 CMN 晶体。
* UCN 左台计储存中子，右台计束流衰变质子。两组教学参考值相差 9.95 秒。ALPHA-g 下落计数与光谱模式分开。
* 微束室用玻璃瓶或碳-12 代表培养样，选择 A、B 载台。实验记录附在原件上，含 LET、RBE 和 OER。核光钟先装入 ²²⁹Th 掺杂氟化钙晶体，选择核跃迁并调好光路。空台只能预调。
* AMS 先选靶位 W01 至 W08。碳-14 用木炭或化石，铍-10 和铝-26 用石英，钚-244 用地质岩芯。也可以用匹配核素样。换位后原记录仍可在样件提示中读取，当前靶位清空旧读数。核素、靶位和样件编号共同标识报告。
* 气泡室保留上次曝光的温度、磁场和事件。操作膨胀与曝光后，用“回看”区分单电子反冲与带电轻子轨迹。实验菜单能切换四种示例。
* SANS 左槽为镍超镜，右槽为蜂蜜瓶、铜锭或紫水晶碎片。滑座在 4、8、12 米间移动，导轨被阻挡时保持原位，散射曲线随样品和距离重算。
* γ 掩体按食品、医疗或材料模式放入苹果、玻璃瓶或纸。取回载架上的原批次，悬浮提示可读 kGy。已完成批次不会再签发同批结果。
* 钨装甲试片保留每次脉冲前后的教学损伤指标。熔盐侧台回读同一份 FLiBe 的价态比和氙中毒指标。锗晶体需先点“装串”，四组接口各代表四个通道。拆除反符合组件时查看停机告警，复原后重启。
* 谱仪馆先用同一铯-137 标准源比较 CZT 和 LaBr₃。SDD 超出能段时换铁-55 或铜锭。FWHM 的两个参考能量分别为 662 keV 与 5.9 keV。
* 探测器馆从制备机取出实物，用测试台完成标定，再把正比管、芯片或闪烁探头送入本室 MCA。正比管示例测铀-238 薄源，金硅面垒示例测镅-241。闪烁探头先以铯-137、钴-60 做两点标定，再测钾-40。测量前在卡槽放入空白谱卡。G-M 管不保留能量信息，电离室读电流。

## 参考与边界

室内结构以玩家视角、检修通道和设备剖面为重。原尺度设施编号连续保留。可见电极、微束、分段磁体、锗串和样件架按游戏网格放大。环梁与围廊为原创设计，未按实址施工图复刻。指标用于对比游戏工况，不用于设备操作、医学或辐射安全决策。

* [CERN 的 ALPHA-g 实验介绍](https://home.cern/alpha-experiment-at-cern-observes-the-influence-of-gravity-on-antimatter/)和 [NIST 的固体核钟实验介绍](https://www.nist.gov/news-events/news/2024/09/major-leap-nuclear-clock-paves-way-ultraprecise-timekeeping)用于核对探测与读出方式。
* [Mirion GR1](https://assets-mirion.mirion.com/prod-20220822/cms4_mirion/files/pdf/spec-sheets/gr1-spectrometer-data-sheet.pdf#page=2)、[Luxium LaBr₃](https://luxiumsolutions.com/sites/default/files/2021-06/LaBr-Performance-Summary-2021.pdf#page=6) 和 [Amptek SDD](https://www.amptek.com/internal-products/obsolete-products/sdd-x-ray-detectors-for-xrf/sdd-silicon-drift-detector)用于核对能区与分辨率量级。游戏保留原模拟器的代表值，具体探头的出厂值会有差异。
* [ORNL EQ-SANS](https://neutrons.ornl.gov/sites/default/files/18-G00166A%20BL-6%20EQ-SANS.pdf#page=1)与 [LEGEND 探测器](https://legend-exp.org/science/neutrinoless-bb-decay/legend-detectors)用于核对可变距离和液氩反符合概念。游戏采用离散档位和代表通道。
* [NIST CODATA 常数表](https://physics.nist.gov/cuu/Constants/Table/allascii.txt)提供元电荷与统一原子质量单位的 SI 换算。寿命、谱线、形状因子和测年标准样取教学数据，详见[物理说明](PHYSICS.md)。

## 离线复建

使用 JDK 21 和已准备的 NeoForge 21.1.215、Minecraft 1.21.1 与 Gradle 缓存。在项目根目录按顺序分次执行以下命令。数据生成结束后再启动打包进程，让新生成的方块状态和模型进入资源目录。

```powershell
python -X utf8 -B tools/generate_textures.py
.\gradlew.bat --offline clean runData
.\gradlew.bat --offline test runGameTestServer build
```

源码包不包含第三方依赖缓存、游戏本体和光影包。新版使用原有注册名、档案和成就。旧 SANS 物品栏原槽不动，增加一个空的样品槽。旧展台保留演示逻辑。新联动和可携带实验记录由新版实建设施提供。
