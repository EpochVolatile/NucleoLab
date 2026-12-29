# 25.1.0 · 孤网试验亭 / Island pavilion

## 第一次断电

在手札里翻到蓝图第 22 页。生存建造可以沿用 25.0.0 的池堆、换热器和汽轮机。也可以到空地试用 `/nucleolab demo grid_pavilion`。椭圆顶下有一套独立电路，正门右侧的木桶放了备件。电池从空电开始充，地面和分配器的同色标记指向同一组负载。

1. 站在有屏幕的那面，打开孤网逆变器。金色干线从顶部引出。汽轮机在下方，两个抽屉在你右手边的架子里。任选一块空抽屉装进架子。最多四层，单层 24,000 FE。潜行空手取走最上层，电量会跟着抽屉走。
2. 等充电条越过黄色保留线。红路是两盏工矿灯和一盏工作灯，额定合计 5 FE/t。蓝路风冷负载箱为 12 FE/t，黄路负载箱和投光灯合计 7 FE/t。照明按时段付费，面板上的瞬时请求会跳变。查看各路累计量时，潜行空手点负载箱，直接点会换档。
3. 在面板断开主线。等已经购买的照明时段结束，黄路投光灯熄灭。蓝路可花掉保留线以上的电量。红路排在最前，可以继续用保留电量。把保留量调为 75%，比较蓝路和红路。主线输入缓冲在断开期间封存。留在面板前等到一次红路电池供电，再恢复主线，观察回充。三项进度按玩家分别记录。
4. 要制造过载，可把蓝色负载箱调到 96 FE/t。在停电状态下，即使抽屉有电，每轮也只能放出 480 FE。将它调回 12 FE/t。局部检修时，潜行空手使用分配器可暂时断开，再用一次恢复先前优先级。给单个分配器接红石信号只断开这条支路，逆变器收到红石信号会切断主线。

## 自建清单

| 无序合成产物 | 原料 |
| --- | --- |
| 配电干线 ×10 | 照明导管 ×2、铜锭、金粒 |
| 储能电池抽屉 | 铁锭、铜锭、红石粉 ×2、木炭 |
| 抽屉储能架 | 铁栏杆 ×2、铁锭、配电干线 |
| 孤网逆变器 | 照明配电箱、配电干线、红石比较器、铜锭、金锭 |
| 优先级分配器 ×3 | 配电干线、红石比较器、拉杆、铁粒 |
| 风冷负载箱 | 铁栏杆、铜锭、指南针、配电干线、铁锭 |

面向逆变器，左、后、底面可以取电。对方主动送电时，先切到「外部送电」。右侧放同向储能架，顶面接干线。分配器挂在干线下方，每个只向正下方的一个负载送电。照明配电箱先调为「外部送电」，侧面接照明导管。分配器空手轮换红、蓝、黄三档，负载箱有 0、4、12、36、96 FE/t 五档。比较器从逆变器读取架上剩余电量。

一条干线最多 96 段、16 个分配器。一条线上出现两个逆变器、超过规模、已有连接通向未加载区块、或相邻双向储能器同时接到同一台逆变器的自动取电口和输出分配器时，暂停调度。按提示拆分、回到区块或改接即可。不会为电网申请区块常加载。外部管网中的多级环路需由建造者自行分开。

## 实物参照

以一格一米、玩家站高约 1.8 米为尺度。下表列出机身外包络。立柱、底架、接线和交互标记按方块网格延伸。配电亭、线序、灯色和教学电路为原创。外壳打开后的内部电气构造没有建模。

| 部位 | 厂商资料与游戏中的取舍 |
| --- | --- |
| 逆变器 | [SMA Sunny Island](https://manuals.sma.de/SI-13/de-DE/391507723.html) 宽 467、高 612、深 242 mm。保留分段外壳、控制窗和背部散热翅，另加支座与顶端接线柱。 |
| 储能抽屉 | [Pylontech US5000](https://en.pylontech.com.cn/products/c23/134.html) 机身宽 442、深 420、高 161 mm。[安装图](https://en.pylontech.com.cn/profile/upload/2024/09/25/RESS-Installation%20Manual-US5000%20US5000-B%205PMPA08-00219_V1.0_20240925124144A058.pdf#page=10) 耳板跨宽 482.6 mm，面板至拉手前缘 30 mm。四层滑轨分开建模，每装一层才增加该层的模型与碰撞。 |
| 分配器 | [Victron Lynx Distributor 外壳](https://www.victronenergy.com/media/pg/Lynx_Distributor/en/technical-specifications-lynx-distributor.html) 三边 290、170、80 mm，长边横置。四个观察窗参考[实物布局](https://www.victronenergy.com/media/pg/Lynx_Distributor/en/introduction.html)。游戏每个分配器接一个负载。 |
| 风冷负载箱 | [Avtron 2500 尺寸表](https://avtronpower.com/wp-content/uploads/2022/10/AVTRON-2500-pub5507-revD.pdf#page=2) 长 579、宽 278、高 638 mm。包络计入机脚、双提手和风道。正面阶梯圆护网、侧面通风缝与拨档条供玩家辨识。 |

## Field notes

Try `/nucleolab demo grid_pavilion` or follow blueprint 22 in survival. Face the inverter. Supply the left, rear or bottom. For external cables, select **Receive FE**. Place a matching rack on your right. Start the gold trunk at the top, hang one tap below it and fit one load under that tap. A lighting panel needs **Receive FE** and a free side for its conduit. Insert up to four new empty drawers. Sneak with empty hands to take the top drawer out with its charge intact.

Let the rack charge above its reserve, then disconnect the line. Red serves two high bays and one work strip. Blue draws 12 FE/t until the reserve is reached. Amber powers a 4 FE/t load and a floodlight only while line power is available. Paid light may linger for up to 50 ticks. Stay at the panel to witness a red demand served by storage alone and then reconnect to see charging resume. A 96 FE/t test load can exceed the 48 FE/t discharge budget. Sneak to read a bank or toggle a tap. Redstone opens the respective circuit. A tap cycles through the three priorities on a normal click.

Keep one inverter per trunk, up to 96 segments and 16 taps. Fix a double feed, direct return loop, disconnected chunk or oversized trunk before retrying. The panel and meter share server state. Each observer earns their own progress. The housings use the manufacturer dimensions linked above. Mounts, game connections and the hall are original. FE, control logic, storage losses and the estimate of critical runtime are teaching values. See [Dispatch](PHYSICS.md) for the accounting model.
