# 23.11.0 · 聚变科学园

## 参观与操作

- `/nucleolab fusion_park` 保留原有六站的坐标。左侧是 SPARC、球形托卡马克、KTX，右侧是 NIF、Z 箍缩、CRAFT。各站上方的彩色导轨标出对应观察区。
- `/nucleolab scale fusion_park` 同时建立中庭、连廊、破裂缓解和偏滤器试验两翼。两翼顶栏区分现场结构状态、样品槽与演示读数。可以取出试片或弹丸观察空槽提示。读数取决于模拟设定，放入物品不会把它变为实测值。
- 单台使用 `/nucleolab demo <下表入口>`。面向设备，站到标牌与备品桶之间。主控首行是装机数、要求数和在线数。第二行是在线设备分类及钨瓦、束口、电容或工位数。悬停可查看原型特征和安装方向。
- 空手右击辅机切换本地隔离开关。青色表示开关接通，红色表示隔离。总供电还取决于主控前下方缓冲器内的 FE。主控报告第一个异常的方块、状态和世界坐标。先恢复供电，加载所需区块，按提示朝向补齐部件并接通。磁约束须重新启动放电，CRAFT 须重开联试。激光与 Z 箍缩保留上次脉冲记录，故障期间不能再次发射。
- 新建工位的主控下方为分色带釉陶瓦，向内一格为涂蜡雕纹铜块。保留两者可以在拆换主控后重新识别设计。识别后，主控会在存档中保留型号。原有矩形、自建及紧凑设施保留旧扫描逻辑。没有自动改建旧世界。

## 工位与实物参照

尺寸按面向主控时的宽 × 深 × 高计算。标牌覆盖主体、外置设备、前方操作位及标牌本身，起建层计入，脚下铺装不计。模块化模型取各装置便于辨认的工程特征。尺寸是游戏占格，不能当作实物测绘数据。表中资料用于核对原型特征，尺寸和设置均为游戏设计。

| 入口 | 整站占格 | 观察重点与参照 |
|---|---|---|
| `iter_tokamak` | 22×17×12 | [ITER 外部加热](https://www.iter.org/machine/supporting-systems/external-heating-systems)。15×11×15 级主机外设 1 MeV 级束箱、4.5 K 阀箱和试验包层口。多层维护窗、顶部环吊和中子诊断架配合 D–T 演示。 |
| `east_tokamak` | 17×15×9 | [EAST 系统综述](https://link.springer.com/article/10.1007/s43673-023-00080-9)。13×9×13 级主体有 16 组磁体、上下两条钨偏滤带、水冷配色、低杂波与电子回旋发射器、双层走道和汤姆逊光学架。D–D 长脉冲，无产氚包层。 |
| `sparc_tokamak` | 11×11×7 | [CFS 高温超导磁体](https://cfs.energy/technology/hts-magnets/)。密排 REBCO 磁体、20 K 冷头、ICRF 馈线及维护架。 |
| `jtext_tokamak` | 12×13×7 | [IAEA 装置调查中的 J-TEXT](https://www-pub.iaea.org/MTCD/Publications/PDF/CRCP-FUS-001webRev.pdf#page=46)。常温铜母排、电容器和开放光学平台。 |
| `stellarator_w7x` | 17×17×8 | [IPP 的 W7-X 装配资料](https://www.ipp.mpg.de/2815674/montage)。五周期扭转骨架、十组岛偏滤板和侧置电子回旋波导。中心留空。 |
| `spherical_tokamak` | 13×13×9 | [MAST Upgrade 与 Super-X](https://scientific-publications.ukaea.uk/papers/developing-understanding-of-spherical-tokamaks-with-mast-upgrade/)。细中心柱、环形观察窗、下部外展排热区与切向束线。 |
| `rfp_ktx` | 13×15×5 | [中科大 KTX](https://www.snst.ustc.edu.cn/2026/0520/c43185a741253/page.htm)。低矮铜环、极向线圈和探针阵列。 |
| `magnetic_mirror` | 9×17×7 | [气体动力学磁镜综述](https://iopscience.iop.org/article/10.1088/0741-3335/55/6/063001)。长轴两端为磁塞、膨胀段及收集室。 |
| `laser_icf_nif` | 13×13×11 | [NIF 发次流程](https://lasers.llnl.gov/news/what-goes-nif-shot)。球形靶室、对射光路、末级光学口、黑腔靶定位臂和激光诊断席。束口读数按缩减模型统计。 |
| `z_pinch` | 13×15×7 | [Sandia Z](https://www.sandia.gov/z-machine/about-z/)。电容环、放射状传输线、中心丝阵与跨台测量架。 |
| `craft_platform` | 13×12×7 | [合肥研究院 CRAFT](https://hf.cas.cn/zhxw/kdwx/202512/t20251205_8022718.html)。左侧磁体低温杜瓦、中间电子束热负荷台、右侧遥操作维护臂。沿用第三工位的包层试验结果，平台只评价工程试验。 |

## 使用边界

同组代表装置采用选定原型的轮廓，例如 ITER 和 W7-X。没有分别测绘 BEST、HL-3、KSTAR 或 LHD。读数由原有教学物理模型计算，现场部件提供计数、供电及运行联锁。环吊、管路、机械臂关节没有独立运动学或流体仿真。没有新增强制联动模组。实验、成就和核素注册名保持不变。
