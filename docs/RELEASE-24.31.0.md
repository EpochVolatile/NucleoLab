# 24.31.0 · 一枚电池的来历 / Following a batch

## 生存路线

从手札的**蓝图 → 第 20 页**开始。点五个步骤可看材料、位置和读数。把镍靶送入教学池堆，带回一枚有批号的靶盒，做成能给仪表供电的微电池。再做一份钴靶，用同一张工作台做一台能辨别不同材料的透射仪。

1. **收发**。把气动收发站放在紧挨控制器左边或右边的池壁顶面，留下控制器操作面。接储能器或其他 FE 电源，放入镍靶或钴靶。池堆要处于教学运行区。120 刻共用 360 FE。停堆和断电暂停，恢复后接续。拿走原料会取消这次进度。对空使用产物查看批号。
2. **核验**。把靶盒和一个空源壳放入核验台，80 刻共用 320 FE。也能使用原有密封镍源，或用核素分析仪先鉴定下表所列的样品。取出的密封源保留原批次的年龄。样品路线在核验时按剩余母核份额建立新批次。
3. **装配**。在压床里放入一份电源用密封源和对应换能件。100 刻共用 600 FE。换能件错误、产物未取走或材料已耗尽都不会继续扣加工费。对空使用电池可查看实际游戏出力。
4. **用电**。电池装入底座后，邻接空储能器就能看到 FE 累积。比较器读相对剩余出力。底座满载时不积攒多余发电量。微电池也可留在背包里带动伽马探矿仪，或安装到同位素监测站。监测站输出 1 表示在线、15 表示告警、0 表示无电。潜行空手右击退回同一枚电池。
5. **测量**。让测量仪和接收头的端面在相同高度相向，中间留两个空格。装入核验过的 Co-60 或 Cs-137，按空程按钮。插入玻璃、木材、水源、石料、金属或屏蔽材料，比对计数、透过率和红石信号。手持普通白纸右击测量仪保存带批号的记录。更换源、接收端离线或方向变化后，要清空通路重新取空程。信号 0 表示缺少有效读数。

`/nucleolab demo isotope_workshop` 可以在空地建一个教学工坊。进门左侧木桶装有手札和材料，台面比走道高一格。左侧加工线从池堆换热器和汽轮机取电。右侧的空储能器只接同位素电源，便于分辨两条线路。控制台或门口已有玩家建筑时，命令会提示阻挡位置。生存制作不需要这条命令。

| 核素 | 教学入口 | 用途 | 满批次教学值 |
|---|---|---|---|
| Ni-63 | 镍靶回收、旧密封镍源 | 金刚石换能片，微电池 | 0.125 FE/t |
| C-14 | 已鉴定样品 | 金刚石换能片，微电池 | 0.25 FE/t |
| H-3 | 已鉴定样品 | 金刚石换能片，微电池 | 0.0625 FE/t |
| Pu-238 | 已鉴定样品 | 温差电堆，热电模块 | 12 FE/t |
| Sr-90 | 已鉴定样品 | 温差电堆，热电模块 | 8 FE/t |
| Am-241 | 已鉴定样品 | 温差电堆，热电模块 | 3 FE/t |
| Co-60 | 钴靶回收、已鉴定样品 | 透射测量 | 空程归一化 |
| Cs-137 | 已鉴定样品 | 透射测量 | 空程归一化 |

这些换能件、时间、配方、相对出力和存量门槛是课堂玩法。FE 与瓦特没有固定换算关系。实际微电池的结构和换能材料因产品而异。上表不能用于推断现实中的功率次序或使用年限。原有镍电池、监测站、放射性同位素热电机及已有进度继续可用。旧世界不自动生成新工坊。

## Survival route

Open **Blueprints → page 20** in the notebook. Use the five steps to follow one batch. Put the parcel station on a pool wall immediately to the left or right of the controller. Supply FE and one nickel or cobalt target. Progress pauses outside the teaching band or without power. Inspect the return in your hand, then pair it with an empty jacket at the assay bench. A legacy nickel source or a supported sample identified in the analyzer also works.

Join a sealed Ni-63, C-14 or H-3 lot to a diamond junction at the press. Pu-238, Sr-90 and Am-241 take the thermopile instead. The three jobs cost 360, 320 and 600 FE per batch. Use a cell in the air for its output. A dock powers adjacent FE loads. Carry a small cell to power the gamma prospector or fit it in a monitor, then crouch and use an empty hand to take that same cell back.

For Co-60 or Cs-137, align the gauge and receiver at the same height, with their measuring ends facing each other across two empty blocks. Record the open path, then insert a material. Stronger attenuation gives a higher redstone signal. Zero indicates an invalid reading. Use plain paper on the gauge for a record. Clear the path and repeat the reference measurement after replacing the source or reconnecting the receiver.

The optional `/nucleolab demo isotope_workshop` starts with two separate empty energy buffers. The pool runs the production line. Only the finished cell powers the demonstration load. All recipes, FE output, compressed lifetimes and thresholds are teaching values. Existing batteries, monitors, generators, saves and advancements keep their original routes.

## 外形依据与取舍 / Dimensions and representation

每格按 1 m，模型一个像素为 62.5 mm。1.8 m 玩家站在走道上，视高约 1.62 m。实物尺寸是造型参照，工坊把跨建筑的回路压缩到同一平台。管路、底架、接口和手柄按操作空间取整。

| 设备 | 可核对的原型 | 在游戏中的处理 |
|---|---|---|
| 池堆气动收发站 | [TranspoNet FlapLog 规格表，第 2 页](https://lamson.com.au/wp-content/uploads/Lamson-PTS-TranspoNet-FlapLog.pdf#page=2)的主机高、宽、深为 953 × 537 × 228 mm | 借用医院样品气动站的操作高度，15 px 背板加上盖，总高 1 m。把管口与托篮合在一格内，省略远端回路和长接收架。 |
| 同位素核验台 | [Mirion CRC-55t R/PET 手册](https://assets-mirion.mirion.com/prod-20220822/cms4_mirion/files/capintec/PDF/manuals/Manual-9250-0137-CRC-55t-R-PET-Rev-S.pdf#page=29)列出井室高 438 mm、外径 172 mm | 井室高 7 px，外筒直径 4 px，显示器与样杯架分离。井径、提手和信号调理模块扩大以便点击。仅借用外观。游戏核验读取物品数据，不能替代真实活度测量。 |
| 装配压床 | [Promac 台式压床目录，第 55 页](https://www.promac.fr/wp-content/uploads/2022/02/2022-premiums-eng-euro-promac.pdf#page=55)列出 AP-5 外廓 762 × 381 × 953 mm | 机脚长宽 12 × 7 px，约 750 × 438 mm，含手柄总高 1 m。齿条、模座、侧把与后臂各自有实体轮廓，喉口保留净空。换能件装配是虚构的游戏操作。 |
| 同位素电源底座 | [NASA 毅力号 MMRTG](https://science.nasa.gov/mission/mars-2020-perseverance/rover-components/)约直径 64 cm、长 66 cm | 借用带散热片筒体的轮廓，散热片跨度 10 px，筒体连端盖约 11 px。底托、输出接口及表头是额外的游戏部件。微电池作为插入件使用。 |
| 透射测量仪 | [VEGASOURCE 84 外形图，第 2 页](https://www.vega.com/api/sitecore/DocumentDownload/Handler?documentContainerId=1008747&documentGroupId=1019288&fileExtension=pdf&languageId=2&softwareVersion=&version=05-09-2023#page=2)正视宽高 292 × 470 mm，侧视主体 518 mm | 黄色外壳 6 × 7 px，前端圆口外伸，另设台座、支臂和可辨识的手柄。站在通道上可看到测量轴。 |
| 闪烁接收头 | [Endress+Hauser Gammapilot FMG50 尺寸图](https://bdih-download.endress.com/files/DLA/005056A500261EEE92818D1DFC37C31E/KA01427FEN_0323-00.pdf#page=11)紧凑型总长 430 mm、筒径 85 mm | 水平探头约 8 px 长，芯部直径 2 px，蓝色环口及后壳扩大。横架让两端的轴心都在台面上方 0.5 m。 |

The reference drawings describe equipment envelopes. The parcel station borrows hospital ergonomics. The well and press are visual analogies. The dock includes a separate cradle and reader. The enclosure, detector, material response and two-block span are an educational comparison with no calibrated engineering interpretation.

## 原理阅读 / Further reading

- [NIST 的 Ni-63 计量资料](https://www.nist.gov/programs-projects/basic-metrology-archive-primary-radioactivity-standardization-ni-63)给出约百年的物理半衰期。Ni-63 沿用独立的镍靶物品路径。核心核素图谱仍保留 80 条。
- [布里斯托大学的 C-14 金刚石电池](https://www.bristol.ac.uk/chemistry/news/2024/carbon-battery.html)与 [City Labs 的氚电池](https://citylabs.net/technology-overview/what-is-tritium/)说明小功率长寿命电源的应用。游戏把三条直接换能路线共用一种换能件。
- [NASA 的热电电源](https://science.nasa.gov/mission/mars-2020-perseverance/rover-components/)、[IAEA 的历史 Sr-90 热电机概述](https://www-pub.iaea.org/MTCD/Publications/PDF/Pub1657_web.pdf#page=31)和 [ESA 的镅基空间电源研究](https://sci.esa.int/documents/34923/36148/1567260392320-EPIG_CDF_Study_Summary_Report.pdf#page=24)对应不同研制年代和应用场景。
- [IAEA 的工业核仪表介绍](https://www.iaea.org/sites/default/files/22/06/nuclear-gauges.pdf#page=1)可对照测量原理。课堂记录的是游戏相对计数和透过率，不能据此换算真实厚度或防护参数。
