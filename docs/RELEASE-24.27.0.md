# 核理视界 24.27.0 · 从加热到冷端
## 怎么参观

1. 在开阔、已加载的空地输入 `/nucleolab scale neutral_beam size` 查看占地，再用 `/nucleolab scale neutral_beam` 建造。面向剖窗，左边是负离子源和中性束试验线，右边是离子回旋加热天线。
2. 空手右键彩釉砖上的横置注入器。放下双手中的物品，潜行右键做第二次测量。中性束比较电压，射频端比较磁场。两人可同时读数，各自选择工况。绕到彩釉砖侧面，右键后方的加热头可隔离或复位。隔离和结构缺件对两人都有效。拆下剖面构件或转错方向时，读数改为缺件坐标。展示用剖面没有生存合成配方，复原测试使用原状态回装。
3. `/nucleolab fusion_park` 仍有六台控制台。沿中线，左侧依次是 SPARC、MAST-U、KTX，右侧依次是 NIF、Z、CRAFT。`/nucleolab fusion_park full` 有十一座主机，另有 SPI、偏滤器侧厅和最远一排右侧的加热展台。站在园区入口朝内看，加热展台紧邻 KTX。
4. `/nucleolab scale laser_icf_nif core` 和 `/nucleolab scale craft_platform core` 对应园内核心区。去掉 `core` 可在另一处空地建造扩展版。蓝色聊天链接只填入占地预览命令，回车查看边界。NIF 的双厅在靶室后方，CRAFT 绕制间和转运区在主机旁。
5. 旧存档加载时不改建筑。三种新课堂图使用黄色彩釉底砖，兼容旧浅绿色底砖图和最早的图纸。新版外壳在空地重新建造时生成。原核聚变燃料、试验工况、库存、控制器地址、线圈与诊断联锁保持原样。新支架与机房导览不计入旧联锁。

## 尺度、开窗与支承

一格约一米，玩家站高 1.8 格。下表区分主机、单个部件和等离子体尺寸。`scale` 尽量保留有尺寸依据的部件。`demo` 为可操作教具，局部放大、合并或裁去外层，整座建筑的尺寸不能用来反推真实设备。表内指令均接在 `/nucleolab` 后。

| 设施与入口 | 实物对照 | 游戏中的处理 |
|---|---|---|
| `scale neutral_beam` 左 | [MITICA 剖面](https://www.igi.cnr.it/en/discover-mitica-in-detail/)、[RFX 部件表](https://www.igi.cnr.it/en/research/negative-ion-neutral-beam-injection/mitica/components-of-mitica/)给出 15 × 5 × 5 m 总包络，后段真空箱长 11 m，截面 4.5 × 4.5 m，侧泵 8 × 2.5 × 0.4 m。 | 纵剖沿束流轴展开，离子源、栅极、气体中性化段、残余离子收集器、V 形量热器依次排列。侧泵厚度约 0.375 格。切去近侧壁和部分泵体以便观察。外部电源、长距离高压传输线、试验厅未纳入。 |
| 同一入口右 | [ITER 天线阵列图](https://indico.ictp.it/event/a10172/session/8/contribution/5/material/0/0.pdf#page=43)、[辅助加热](https://www.iter.org/machine/supporting-systems/external-heating-systems) | 4 列 × 6 行共 24 条辐射带，一半露出、一半覆屏。教学支架宽 4 格、高 5 格。没有将支架尺寸当作真实端口标准。 |
| `scale iter_tokamak`、`demo iter_tokamak` | [ITER 低温容器](https://www.iter.org/machine/cryostat)约 29 m 级，[线圈图](https://www.iter.org/node/20687/japan-delivers-d-shaped-coil)与[结构分层](https://www.iter.org/sites/default/files/education/1.IIS2015_Status_of_the_ITER_Project_A_Loarte.pdf#page=5) | 大厅有分层框口、斜撑和后侧观察廊。小机按 18 个方位绘制 D 形承力壳，六道外环和中央柱顶部可辨。开窗和原工作件会截断部分表面。 |
| `scale sparc_tokamak`、`demo sparc_tokamak` | [SPARC 设计综述](https://www.cambridge.org/core/journals/journal-of-plasma-physics/article/overview-of-the-sparc-tokamak/DD3C44ECD26F5EACC554811764EF9FF0)给出等离子体主半径 1.85 m、小半径 0.57 m。 | 全尺寸主机两侧设分体抱架和上承环，保留正面视线。小机用深蓝色紧凑绕组与上下夹环。支承断面和楼梯按玩家净空设计。 |
| `scale rfp_ktx`、`demo rfp_ktx` | [KTX 设计](https://iopscience.iop.org/article/10.1088/0741-3335/56/9/094009)的主次半径为 1.4 和 0.4 m，[IAEA 设备表](https://www-pub.iaea.org/MTCD/publications/PDF/CRCP-FUS-001webRev.pdf#page=127)列出毫米级导电壳。 | 以低环为主，放大绝缘端子、回流母排和固定带。毫米级铜层用材质分区辨认。 |
| `demo east_tokamak` | [EAST 主机论文](https://www.nst.sinap.ac.cn/article/doi/10.1007/s41365-019-0549-7?tab=2)所述主机直径约 8 m，高约 11 m。 | 用 16 个方位的筋条和错开的屏面显示冷屏间隙，双壳间距放大。 |
| `demo jtext_tokamak` | [IAEA 设备调查](https://www-pub.iaea.org/MTCD/Publications/PDF/CRCP-FUS-001webRev.pdf#page=46)与[J-TEXT 资料](https://conferences.iaea.org/event/392/papers/35980/files/13445-IAEA2025_Liang_paper.pdf#page=2)给出常规铁芯、主半径 1.05 m。 | 教具放大铜绕组、回磁柱和跨顶部的铁轭，保留脉冲电源。 |
| `demo spherical_tokamak` | [UKAEA 改造说明](https://scientific-publications.ukaea.uk/wp-content/uploads/Preprints/CCFE-PR1722.pdf#page=2)与[原真空室资料](https://www.sciencedirect.com/science/article/abs/pii/S0920379699000319)给出直径 4 m、高 4.4 m 的容器口径。 | 细中柱、近球形外侧弧线及向外展开的排热通道。 |
| `demo stellarator_w7x` | [IPP 总装说明](https://www.ipp.mpg.de/ippcms/eng/presse/pi/15_11_pi)列出五模块和直径 16 m 的外壳。 | 五处承座沿扭曲绕组外侧重复，支承脚向中心汇入。保留原有非平面线圈示意。 |
| `demo magnetic_mirror` | [GDT 综述](https://ufn.ru/ufn17/ufn17_5/ufn175d.pdf#page=10)、[IAEA 实验报告](https://nucleus.iaea.org/sites/fusionportal/Shared%20Documents/FEC%202018/fec2018-preprints/preprint0215.pdf#page=2)说明镜间距约 7 m、端罐直径约 2.6 m。 | 大小同心镜喉与异色端板标出两个实验端，教具的镜间距和筒径都作过放大。 |
| `scale z_pinch`、`demo z_pinch` | [DOE 设施尺寸](https://www.energy.gov/sites/default/files/nepapub/nepa_documents/RedDont/EIS-0281-SA-02-2002.pdf#page=3)约 32.92 m × 6.10 m，[Sandia 原理图](https://www.sandia.gov/z-machine/about-z/how-z-works/) | 大厅保留 36 支路、三圈和横跨桥，在桥后缘放置放大丝阵。教学台用辐射状支路。示意丝数与颜色不代表实际负载或放电状态。 |
| `scale laser_icf_nif`、`core`、`demo laser_icf_nif` | [LLNL](https://lasers.llnl.gov/sites/lasers/files/2024-07/llnl-mi-769577_03_nif-0210-18390r9_what_is_nif.pdf#page=1)的靶室直径约 10 m，共有 192 束。 | 核心区与单独扩建版给靶室补上下导向段，小机侧面放单束剖样。仅扩建版有完整 192 路截面。 |
| `scale craft_platform`、`core`、`demo craft_platform` | [合肥物质院](https://www.cas.cn/yx/202503/t20250311_5049586.shtml)的 1/8 真空室平台高 20 m、D 形截面高 11 m。[磁体试验容器](https://www.cas.cn/cm/202501/t20250102_5044000.shtml)直径 6.5 m、高 9.2 m。 | 增加容器颈部、试验架斜撑。小机把卧放绕制件和立式试验台分开。独立扩建版提供绕制和转运车间。[双厅与车间边界](RELEASE-24.18.0.md)。 |
| `scale` 与 `demo spi_mitigator` | [SPI 报告](https://conferences.iaea.org/event/392/papers/35757/files/13766-IAEA2025-paper_sjach_v1.2.pdf#page=2)所述丸体直径 28.5 mm、长 57 mm。 | 高位试验架增加支脚、侧桁架与升降支座。小机保留横向注入，放大丸体和管径。 |
| `scale` 与 `demo divertor_testbed` | [ITER 盒体图](https://indico.iter.org/event/35/attachments/309/514/1.1_Technical_-_HCF_overview.pdf#page=11)标注 3.5 × 2.3 × 0.8 m，[组件图](https://www.iter.org/sites/default/files/media/a1_iter_divertor.pdf#page=1)展示靶板与穹顶。 | 主体保留单盒尺度，后方增设倾斜支架和成对回水口。大台并排三盒，课堂前后陈列。背板角度和回水路径为示意。 |
| `scale` 与 `demo aneutronic_frc` | [TAE 的 Norman 资料](https://power-solutions.tae.com/faq/)给出约 24 m 长、7 m 高，中心轴距地约 3 m。 | 大厅在两侧形成段下补支座和外侧读出端。课堂用短轴和两段开孔端盖。沿用游戏中的直接发电假设，不能由实物照片推断其发电表现。 |

## Controls and limits

Use `/nucleolab scale neutral_beam` for the two working benches. Right-click a horizontal injector with empty hands. Crouch to compare a second voltage or field. The head directly behind the injector is a shared isolator. A missing or rotated section stops the readout. The left cutaway follows the MITICA envelope. The right display shows the antenna strap layout on an illustrative frame. The park contains compact target and qualification areas. Preview the extended NIF and CRAFT sites with the command links in chat. New decorations leave saved installations intact. The 1.8-block standing player sets the scale for access. Small teaching rigs, tiny components and service buildings vary in scale.
