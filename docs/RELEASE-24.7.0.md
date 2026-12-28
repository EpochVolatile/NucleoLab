# 24.7.0 · 从储存环到村庄锅炉

每格按 1 m 计。站立玩家高 1.8 m，视点高 1.62 m。下列命令用于空地新建，建造前可在命令末尾加 `size` 检查范围。保留旧场地时请另选空地。

## 五座展厅

- **HEPS 纳米探针厅**位于主环一侧的白色切角圆厅。抬头可以看到环形采光顶。另一侧的**相干衍射厅**沿探测器导轨拉长，采用黄色拱肋。**注入厅**沿直线段布置锯齿形天窗。三者由 `/nucleolab scale heps_ring` 一起生成。
- **μ 子储存环大厅**可从跨环桥进入中央读出区。沿内侧看量能器，向上看起重梁。使用 `/nucleolab scale muon_g2_ring` 或 `/nucleolab precision_frontier_wing full`。
- **氙离子推力试验大厅**设有开口端、封头、观察窗和侧廊。登上右侧平台可看到推力头和测力支架。使用 `/nucleolab scale nep_thruster_bay` 或 `/nucleolab frontier_spaceport full`。

新 μ 子环和氙舱用原控制台操作。巡检仪可定位缺件。拆下曲面时请保留原掉落物，它携带分段和朝向。普通合成的护罩不能直接代替指定弧段。按原位装回并复位后再启动。

## 村庄与能源站

- `/nucleolab climate_station` 的发电棚向走道敞开。底座上分开布置炉膛、飞轮、轴和绕组，另一侧仍与感应炉相邻。
- `/nucleolab village_school` 的锅炉有双炉门和上方独立烟管。切到集中供热时，前部换成换热片。单独放置的两个机器物品都只占一格，接好设计中的烟道后从烟囱排烟。

## 比例依据

| 部位 | 资料与游戏尺寸 | 取舍 |
| --- | --- | --- |
| HEPS | [高能所设计参数](https://ihep.cas.cn/dkxzz/HEPS/gdtp/)给出周长 1360.4 m、6 GeV 和首期 14 条公共线站。游戏圆环半径 217 格，保留 48 × 7 个弯转磁体。 | 14 条切向支路复用纳米探针、相干衍射两类仪器，各 7 台。注入区另有原来的两台。最长支线几何长度约 204 格。方位、12 间小型样品间和功能分配采用游戏布局。 |
| μ 子环 | [Fermilab 理想轨道](https://uspas.fnal.gov/materials/19Knoxville/g-2/homework-problems.html)半径 7.112 m，内圈有 [24 个量能器](https://lss.fnal.gov/archive/2020/conf/fermilab-conf-20-760-v.pdf#page=3)。 | 环形磁体由分层像素条构成，读出器位置取整到方格。桥、吊钩和外厅为展示设计。 |
| 氙舱 | [NASA Glenn VF-5](https://www.nasa.gov/glenn/glenn-expertise-labs-and-test-facilities/electric-propulsion-and-power-laboratory/) 直径 4.6 m、长 18.3 m。游戏筒体外径 4.625 格，含封头长 18.3125 格。 | 加强法兰外径 5 格。剖口用于观察内部，实际抽真空时需要密闭。推力头为示意件。 |
| 发电机 | [史密森尼馆藏 1.5 kW 蒸汽机组](https://americanhistory.si.edu/collections/object/nmah_1459244) 外形约 61 × 61 × 70 cm。游戏含炉膛和底架宽 1 格、深 0.875 格、高 1 格。 | 馆藏只作小型机组尺度参照。燃煤热源和轴系是组合教学造型，功率沿用玩法设定。 |
| 锅炉 | [ATMOS C15S 尺寸表](https://www.atmos.eu/en/product/lignite-gasification-boilers/c15s/) A/B/C 为 1185/658/595 mm。游戏主体宽、深各 0.625 格，学校装配到上盖高 1.1875 格。 | 炉门、表头和排烟接管另计，烟道单独占位。 |

## 旧世界 / Existing worlds

保留注册名、库存和原有实验进度。旧存档的浅蓝基座继续使用旧图纸，新建的两座大型装置使用品红基座。既有 HEPS 不会自动增建支线。旧煤机和锅炉原来没有朝向，读取时取北向，建筑不会自动移位或加装配件。

Existing installations remain in place. Generate the new halls on an empty plot. Retain dropped curved parts for repairs because they carry sector and orientation data. The steam plant is a compact instructional assembly. Reference dimensions apply to the components listed above.
