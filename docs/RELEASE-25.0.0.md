# 25.0.0 · 日落以后 / After sundown

## 先点亮一盏灯

太阳落山时，把手里的一支普通火把插在矿井墙上。空手点它，读余时、亮度和这支灯芯已经产生的模拟 CO₂。刚放下时亮度是 14，8 分钟后降到 10，最后 30 秒降到 5。按每秒 20 刻计，10 分钟燃尽。游戏暂停或关服不会消耗灯芯。远离现场后，区块重载时会按世界经过的刻数补算。

一份木炭和一根线合成四份木炭灯芯。等到熄灭再补一份，主手或副手都可以。中途拆下和失去支撑都会留下空柄，装回地面或墙面后可以重新点燃。两人同时补同一支火把也只消耗一份。

打开实验手札的蓝图第 21 页，按「火把、电源、接线、灯具、排障」五步搭一条回路。以下配方均无序。

| 物品 | 制作材料 | 用法 |
| --- | --- | --- |
| 12 段照明线管 | 铜锭 × 2、黑色染料 | 线管之间可直连、转弯、分支和闭环 |
| 照明配电箱 | 线管、红石粉、铁锭、拉杆 | 紧贴电源，除面板正面外均可接线管 |
| 2 盏线形工作灯 | 玻璃板 × 2、线管、红石粉 | 接在线管下面，亮度 12，每盏 1 FE/t |
| 圆形工矿灯 | 工作灯、铁粒 × 2、铁栏杆 | 接在线管下面，亮度 14，2 FE/t |
| 支架投光灯 | 工作灯 × 2、铁锭、玻璃 | 放在线管上面，亮度 15，3 FE/t |

有了储能器，可以先接一盏工作灯。三种灯各点亮一盏，配电箱会显示 6 FE/t。先空手点一下投光灯，确认读数降到 3 FE/t。把总闸断开，观察电表停止，灯在已付费的供电时段结束后熄灭。再用另一位玩家操作总闸。邻接的红石信号可切断配电，比较器会给出 0 到 15 的点亮比例信号。切断的支路不再算入已连接灯具。

配电箱默认从相邻方块按需取电，优先顺序为汽轮发电机、聚变示范电站、同位素电源底座、通用储能器等 FE 端口、燃料发电机。外部管道主动送电时切到「接受送电」。电表只记已分配给灯具的电量。面板中的电源指上一次分配，通用储能器和外部送电不推测来源，切换取电方式时余电会保留。直连同位素电池时，比较底座的实际 FE/t 和负荷，低功率模块需要时间积累电量。

要提供持续的低碳照明，给教学池堆接上注水换热器和汽轮机。用配电箱贴住汽轮机。让同学一人操作池堆，一人观察照明。燃煤时排放计在发电侧，灯不再重复记账。更换灯芯、查看全亮线路、查看由汽轮机直接供电的全亮线路各有个人成就。也可以在空地执行 `/nucleolab demo lighting_hall`，从拱顶下的双阶上到工作层，左手边木桶里有练习用品。演示厅使用实际池堆、换热与发电回路，初始配电箱没有储能。命令不会改变世界时间。

## 既有世界

只有生存玩家新放置的普通火把默认转换。老地图上的火把、世界生成的照明、库存中的普通火把物品、创造放置、灵魂火把、红石火把和灯笼均保留原行为。库存中的普通火把以后由生存玩家放置时才开始计时。服务器模组配置 `nucleolab-server.toml` 里的 `finiteTorches = false` 可关闭后续转换。已经有时钟的火把继续计时。原气候开关与碳排倍率控制排放，亮度独立于气候开关。

## Build the first circuit

New survival torches start at light level 14. At normal game speed they fall to 10 after eight minutes, to 5 for the last thirty seconds and to zero after ten minutes. Inspect with an empty hand for remaining time and simulated emissions. Craft four wicks from one charcoal and one string. Only a spent torch accepts a wick. Reinstall a recovered handle on the floor or wall, then add fuel. Existing placed torches retain their behavior. Set `finiteTorches` to false in the server config to leave future placements unchanged. Existing timers keep running.

Open blueprint 21 or try `/nucleolab demo lighting_hall`. Two copper ingots and black dye give twelve conduits. Combine one with redstone dust, an iron ingot and a lever for a panel. Put it against a turbine, dock, charged buffer or fuel generator. Keep the front clear. Run conduit from the other five sides. Two glass panes, a conduit and redstone dust yield two task lights. Add two iron nuggets and iron bars to one for a high bay. Combine two task lights with iron and glass for a floodlight.

Hang task lights and high bays under a conduit. Place a flood on top. The three lamps together use 6 FE/t. Switch off the flood with an empty hand to see demand fall to 3 FE/t. Open the breaker, watch the delivered-energy meter stop, then let a second player close it. A comparator reads coverage. Adjacent redstone cuts the feed. Automatic draw prefers a direct turbine, then fusion DEMO, isotope dock, ordinary FE storage and fuel generation. Select receive mode for sources that only push power. Pushed FE and anonymous storage are displayed as unclassified. Charge already in the panel survives a mode change.

## 尺寸依据与取舍 / Dimensions and interpretation

以一格一米、站立玩家 1.8 米为基准。外壳取厂家尺寸，支吊架、操作件与配线按游戏接口单独建模。外观沿用实验室像素配色，没有复制品牌标志。

| 实物资料 | 采用的尺度 | 游戏内可见结构 |
| --- | --- | --- |
| [Signify WT120C G2 L600，尺寸图](https://www.signify.com/api/assets/v1/file/Signify/content/911401836980_EU.en_AA.PROF.FP/WT120C_G2_LED18S_840_PSU_PCO_L600.pdf#page=3) | 665 × 80 × 85 mm | 长条扩散罩、端盖、卡扣及另设吊座 |
| [Philips BY121P，图 5](https://www.assets.signify.com/is/content/PhilipsConsumer/PDFDownloads/Belgium/FR/ODLI20170613_001-UPD-fr_BE-2013-Neutrale-Beschrijving-CoreLine-Highbay-VG-FR.PDF#page=2) | 直径 457 mm，高 150 mm | 阶梯式圆形光学面、散热片、吊杆 |
| [Signify BVP150 G3 GM，产品尺寸](https://www.signify.com/api/assets/v1/file/Signify/content/911401838286_EU.en_SA.PROF.FP/BVP150_LED200_CW_PSU_200W_SWB_G3_GM.pdf#page=2) | 灯体 457 × 335 × 39 mm | 六区光学面、背鳍、独立 U 形支架和枢轴 |
| [nVent HOFFMAN MAS0806030R5](https://www.nvent.com/sites/default/files/acquiadam/assets/MAS0806030R5%20ENGLISH.pdf#page=1) | 宽 600 mm、高 800 mm、深 300 mm | 单门、两锁、铰链。另加教学电表、闸柄、接头与底座 |
| [Legrand Salamandre MGR44](https://www.legrand.co.uk/en/catalog/products/salamandre-1-compartment-pre-galvanised-steel-distribution-trunking-100mm-x-100mm-x-3m-length-mgr44) | 直段截面 100 × 100 mm | 实物每段 3 m，游戏分为 1 m 模块并加宽接箍，便于选择分支 |

手持火把采用游戏比例，拱厅是一座自拟的教学建筑。灯具照亮所在方块，沿用游戏方块光传播。灯具方向用于接线和外观，未模拟真实光束分布或照度。FE、亮度、碳排系数和样品表现均为教学参数。木材燃烧会产生颗粒物，核电运行排放需与全生命周期排放区分。参阅 [美国环保署木烟资料](https://www.epa.gov/indoor-air-quality-iaq/smoke-residential-wood-burning) 和 [美国能源信息署核电环境说明](https://www.eia.gov/energyexplained/nuclear/nuclear-power-and-the-environment.php)。

The equipment bodies follow the published dimensions above at one metre per block. Mounts, controls and couplers are separate game parts. The barrel-vaulted hall and handheld torch are classroom designs. Lamps use ordinary block light. FE/t, brightness, simulated carbon and fuel life are gameplay values, independent of rated watts, photometric distribution and real emissions factors.
