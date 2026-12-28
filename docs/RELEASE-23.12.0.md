# 23.12.0 · 十四种核反应堆与远端仪控

## 先选场地

- 单台使用 `/nucleolab scale pwr_plant`，最后一项换成下表的入口。追加 ` size` 可预览所需空间。
- 六堆园区使用 `/nucleolab gif_park full` 或 `/nucleolab scale gif_park`。两排机组分布在入口后方与中庭尽头。保留两翼的 ADS 长直线装置和熔盐化学回路。用 `/nucleolab scale gif_park size` 查看占地，特别留意右侧长翼和身后空间。若视距不足，可让同伴分散站在施工范围外以保持地块加载。
- 仪控园区使用 `/nucleolab ic_campus full` 或 `/nucleolab scale ic_campus`。大堆在主控室右后侧，低散射中子大厅在左翼。可用 `/nucleolab scale ic_campus size` 预览。
- 原有 `/nucleolab gif_park`、`/nucleolab ic_campus` 和小型 `demo` 继续提供紧凑课堂布局。建造指令要求相应权限。大型园区在施工前检查覆盖区域，遇到障碍或未加载区块会拒绝放置，不主动强制加载。

## 识别各机组

| 单台入口 | 堆型 | 观察重点 | 展项传热和冷端 | 原型资料 |
|---|---|---|---|---|
| `pwr_plant` | 压水堆 | 蓝白双侧蒸汽发生器、独立稳压部件、回路桥 | 间接蒸汽，15 格轴系，自然通风湿塔 | [NRC · PWR](https://www.nrc.gov/reactors/power/pwrs) |
| `bwr_plant` | 沸水堆 | 高筒内分离与干燥组件、上部蒸汽管列 | 直接蒸汽，16 格，岸边取水 | [NRC · BWR](https://www.nrc.gov/reactors/power/bwrs) |
| `msr_plant` | 熔盐实验堆 | 低矮盐回路、排盐罐和双风机散热器 | 中间盐回路向空气排热，无汽轮机 | [ORNL · MSRE](https://info.ornl.gov/sites/publications/Files/Pub57673.pdf#page=89) |
| `sfr_plant` | 钠冷快堆 | 大池体、两侧泵井和跨池检修桥 | 中间钠回路再换蒸汽，17 格，自然通风湿塔 | [GIF · SFR](https://prod2.gen-4.org/sites/default/files/2024-09/GenIV%20SFR.final_.pdf#page=22) |
| `phwr_plant` | 重水堆 | 水平压力管、端面换料机和走轨 | 重水传热，16 格蒸汽轴系，岸冷 | [WNA · PHWR](https://world-nuclear.org/information-library/nuclear-power-reactors/overview/nuclear-power-reactors) |
| `vhtr_plant` | 高温气冷堆 | 双模块、侧置换热筒和高位氦气管 | 两模块共用蒸汽机组，14 格，三组风机塔 | [HTR-PM](https://www.world-nuclear-news.org/Articles/Demonstration-HTR-PM-connected-to-grid) |
| `rbmk_plant` | 石墨水冷通道堆 | 通道顶板、左右分离鼓和横梁 | 直接蒸汽，17 格，冷却池 | [WNA · RBMK](https://world-nuclear.org/information-library/appendices/rbmk-reactors) |
| `lfr_plant` | 铅冷快堆 | 池式护筒、加热带与顶部换热组件 | 铅系至蒸汽，14 格，双组风机塔 | [GIF · LFR](https://www.gen-4.org/sites/default/files/2024-09/GenIV-LFR-CFSmith-Final.pdf#page=19) |
| `gfr_plant` | 气冷快堆 | 高位中间换热器、气体导管与压缩端 | 间接气体透平，13 格，低架干冷排 | [GIF · GFR](https://www.gen-4.org/generation-iv-criteria-and-technologies/gas-cooled-fast-reactor-gfr) |
| `scwr_plant` | 超临界水堆 | 深色立筒、橙色顶部出口、双给水泵和蛇形加热列 | 直流入汽轮机，17 格，高架干冷排 | [GIF · SCWR](https://www.gen-4.org/generation-iv-criteria-and-technologies/super-critical-water-reactors-scwr) |
| `naval_reactor` | 民用破冰船动力堆 | 紧凑机舱、肋骨和短轴动力段 | 船用蒸汽动力，11 格，海水换热 | [WNA · 船用动力](https://world-nuclear.org/information-library/non-power-nuclear-applications/transport/nuclear-powered-ships) |
| `magnox_plant` | 镁诺克斯堆 | 外接锅炉、气体管路与上部检修面 | 二氧化碳传热，14 格，自然通风湿塔 | [英国 NDA](https://nda.blog.gov.uk/decommissioning-the-worlds-first-commercial-nuclear-power-station/) |
| `smr_plant` | 一体化小堆 | 池壁剖窗、内置蒸汽发生器和吊架 | 自然循环，12 格，单组风机塔 | [NRC · NuScale](https://www.nrc.gov/facilities-safety/new-reactors/advanced-reactors/who-were-working-with/past-licensing-activities/nuscale) |
| `production_reactor` | 历史生产堆 | 砖墙端面、水集管和取水格栅 | 河水排热，无发电轴系 | [NPS · Hanford B](https://www.nps.gov/articles/000/hanford-b-reactor-panoramic-tour.htm) |

以压水堆和超临界水堆为例，前者的热量通过蒸汽发生器传入二次侧，后者选择直接循环方案，取消独立蒸汽发生器和稳压器。拆除给水泵、轴系叶片或冷端结构会中止运行。压水堆的两侧外壳和管桥共同参加几何检查，回路计算使用聚合换热节点。

表内长度为游戏轴系格数。冷却水、湿塔和空冷的选择取决于场址、用水与环境条件，详见[电站冷却方式](https://world-nuclear.org/information-library/current-and-future-generation/cooling-power-plants)。表中的冷端是有意区分的教学选型。机组延续既有比例参考，管线、轴系、冷端和机舱做过压缩。气冷快堆借用概念堆外形，采用 GIF 间接气体循环示意，只表现主透平段。高温堆借鉴 HTR-PM 双模块。铅冷方案沿用游戏的铅铋材料。MSRE 和 Hanford B 以排热为目标。原型名称不代表整座厂址、燃料、材料或运行参数全部照搬。

## 操作与排故

1. 空手右击堆前面板。标题下显示该机组的传热路线。缺件时按面板给出的方块和世界坐标修复。区块未加载时，先走近设备或让同伴留在机组附近。
2. 补齐实物后按启动。紧停或排盐锁定时先复位。故障停机后棒位可能仍为 100%，需在游戏面板调节棒位并等待机组升温。转速和发电量分别显示。仅排热的展项没有电力输出。
3. GIF 中庭左侧依次为高温气冷、熔盐、钠冷，右侧为铅冷、气冷快堆、超临界水。值班席右上方标明所连堆前面板坐标。远端与本地共用一台机组，产物在堆前领取。目标失联或堆型错误时停止接受远控。
4. 仪控室左侧是保护柜，中间是自动调棒，右侧是 SCADA。三者连接同一座大型压水堆。两台区域监测器默认测量当地游戏辐射场。课堂紧凑版保留强场对照练习。
5. 先到中子大厅使用影锥与探测器完成测量，再回左侧检测台查看快中子参考场。热中子模式需换金箔和镉罩并完成比较。大厅停机、机头损坏或物品不符时，检测台会停用记录功能。补件后在大厅复位并重新测量。检测台可以用仪控信号电缆接到 48 格内的已组装大厅，先点大厅控制台，再点检测台。仅有桌面仪器时保留原有模式。

## 旧存档

早期已运行的大堆仍按原图检查，保留原有电力和冷却配置，旧 MSR 发电机组也能继续工作。新图纸通过控制台底部嵌件识别，控制器保存版本标志。没有自动拆除或迁移。要在同一存档体验新图纸，可在空地另建。历史静态展品的 `upgrade` 只接受可核对原状的展品，不用于替换运行中的旧电站。
