# 核理视界 24.28.0 · 从晶锭到光信号

## 先试两条生产线

- 在开阔空地建造 `/nucleolab detector_park full`。中间热区并排放着布里奇曼炉和提拉炉，前边是光学加工区，右后方蓝色设备是微波 CVD。小园区可以用 `/nucleolab detector_park`，两台炉在后排左边，CVD 在后排右边。
- 打开晶体炉，启动生长。成品出现后，**双手空置，潜行右键炉底控制器**，取出一份晶锭。拿着它直接右键抛光台主机送样。打开面板完成抛光，再潜行空手取出，送入手套箱装配。样品原有的晶体质量与缺陷随物品保留。
- CVD 的两类金刚石晶圆都可以用相同方式取出，送至半导体加工台。晶圆不进手套箱。旧菜单仍可用于手工取放。展位有预装的对照样品，先将接收台第一个槽位的对照品取出，或先完成原有样品。占位时不交换或覆盖。
- `/nucleolab demo detector_lab` 在前窗露出两种炉体内部的不同支承方式。供电在炉底，操作者可以站在面板前两格。旧图中的正面储能块没有自动搬迁，旧教室双手空置点储能块面向走廊的正面开炉，潜行点同一面取件，点侧面或顶面仍读储能。转运靠玩家携带，展示架和管线没有隐藏库存。

## 原型、尺寸与取舍

一格约一米，站立玩家高 1.8 格。下表中单建入口均可加在 `/nucleolab scale` 或 `/nucleolab demo` 后。大装置保留原有联锁坐标，教具通过剖口、拆层和放大说明内部关系。外廊、展馆及工艺演示区域按游戏通行设计。

| 入口 | 实物参照 | 还原范围 |
|---|---|---|
| `juno_sphere` | [高能所早期方案](https://english.ihep.cas.cn/nw/han/y17/201702/t20170227_296751.html)给出水池直径约 43.5 m、深 44 m、亚克力球内径 35.4 m。[中央探测器](https://link.springer.com/article/10.1140/epjp/s13360-024-05830-8) | 水池按半径 22 格、深 44 格做干式剖面，补后壁、上圈、悬挂路径及连接件示意。保留前阶。小球右侧开观察窗，可辨内层、外架、朝内光电管。未复刻全部连接节点。 |
| `super_k_tank` | [东京大学](https://www-sk.icrr.u-tokyo.ac.jp/en/sk/about/detector/)外罐直径 39.3 m，高 41.4 m。[内外分区](https://www-sk.icrr.u-tokyo.ac.jp/sk/_pdf/articles/51429101-fulltext.pdf#page=37)的大管约 50 cm，外侧为 8 英寸等级的小管和边长 60 cm 的移波板。 | 上盖两侧剖开，内筒保留约 34 × 36 格的受光区。外侧模块朝外，方板约 0.625 格，厚度放大。两条标尺每五格一短刻，便于比较干式展示的相对高度。小罐补顶阵列和侧壁。 |
| `solar_core_lab` | [Borexino 总图](https://web.sites.lngs.infn.it/lngs_infn/contents/lngs_en/research/experiments_scientific_info/library_publications/preprint_reports/report99/borex.pdf#page=3)标出直径约 18 m 的水罐、13.7 m 钢球和 8.5 m 内球。[尼龙容器](https://borex.lngs.infn.it/Thesis/A.Pocar_PhD_Thesis.pdf#page=170) | 外围加入圆形屏蔽边界、上部收口和上下约束绳示意。小台前方比较尺按 1 格比 5 m 画出 8.5、11.5、13.7 m 三段。仅采样展示光电管，不能用于推算覆盖率。 |
| `onion_collider` | [CMS](https://cms.cern/news/cms-publishes-700th-research-paper/)约长 21.6 m、直径 14.6 m。[桶体轮组](https://cds.cern.ch/record/1196120/files/NOTE2009_008.pdf#page=4) | 增加抽出端磁轭截面、分层桥架和转接立柱。教具更换为不同半径及轴向长度的六层剖面。GEM 按原跨实验课程保留。 |
| `legend_ge76` | [LEGEND-200](https://legend-exp.org/science/legend-pathway/legend-200)的文字和图注分别给出 12、14 串。[早期布置](https://arxiv.org/pdf/1709.01980#page=5)外径约 0.5 至 0.55 m。 | 保留图注对应的放大串列，旁边增设直径 8 像素即约 0.5 m 的对照件，供比较横径。高度、分节和吊具仅供示意。 |
| 晶体炉 | [提拉装置示意](https://www.mdpi.com/2073-4352/13/10/1440)、[LYSO 试样](https://www.sciencedirect.com/science/article/pii/S0022024813000857)中的 17 mm 是样品边长。 | 旧 3 × 5 × 3 炉壳、燃料和控制地址不变。两种炉顶、空闲安瓿和提拉轴可分别辨认。未找到与游戏两种炉腔完全对应的整机图纸，未将试样尺寸当作炉径。 |
| 微波 CVD | [剖面](https://pure.tue.nl/ws/portalfiles/portal/46971918/601361-1.pdf#page=15)给出矩形波导、石英窗和冷却台。[研究腔](https://research-information.bris.ac.uk/files/127175850/What_diamond_can_shine_like_flame_final.pdf#page=7)采用约 30 mm 基片，表面距石英窗下侧约 5.7 cm。 | 保留 3 × 3 × 3 旧壳，增加波导、侧装卸口和观察窗。微小基片和腔内间距按可见性放大。 |

## 参观路径

`demo collider_lab` 的束管与截面样件分置两侧。 `demo imaging_lab` 中，暗室和屏蔽后读出区分开。 `advanced_lab` 沿后侧服务管线可顺次找到提纯、加工和表征，`advanced_lab full` 在光谱区后方设进样间，阱和低温实验两侧各有接收架。 `nobel_hall full` 从大罐上盖走到气泡室摄影暗间，再到红蓝标识的两层红移塔。阱、低温导光管、气泡室与红移塔沿用[仪器参照](RELEASE-24.15.0.md)。外廊灯光不模拟真实实验背景。

## Carry a sample

Use both empty hands and crouch-right-click a finished growth furnace, polishing bench or CVD reactor to take one sample. Right-click the accepting bench with it in your main hand. Take out the preset example first. Polish scintillator ingots before glovebox assembly. Take diamond wafers to semiconductor fabrication instead. Existing saves keep their layouts. Where a buffer covers a furnace controller, use its outward face with both hands empty to open the furnace or crouch to take the sample. Other faces show stored energy. New cutaways, dry tanks, teaching models and enlarged components are intended for visual comparison. Service wings have illustrative dimensions.
