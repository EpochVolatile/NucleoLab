# 24.1.0 · 走上检修层 / On the service deck

在已加载的平坦空地面向施工方向，先看 `/nucleolab scale iter_tokamak size`，再用 `/nucleolab scale iter_tokamak`。入口控制器正面是操作位，到背面可以沿双列楼梯登上检修层。大型园区用 `/nucleolab scale fusion_park size` 预览，`/nucleolab fusion_park full` 建造。遇到未加载区块、边界或障碍时换一片空地。旧 `demo` 和无后缀园区入口保留原布局，载入旧档不会触发施工。

Face a clear, loaded site. Preview with `/nucleolab scale <id> size` and build with `/nucleolab scale <id>`. The console faces the entrance. Take the two-wide stairs behind the machine to the service decks. Preview the campus with `/nucleolab scale fusion_park size`, then use `/nucleolab fusion_park full`. Compact demos and unsuffixed campuses keep their original layouts. Loading a save does not rebuild structures.

## 聚变设备 / Fusion machines

一格按一米读数。站立玩家的碰撞高度为 1.8 格，眼高 1.62 格。下表给出设计包络，单位为格，按宽×高×深排列。吊车、地台、楼梯和诊断端口可伸出包络。符号 ≈ 表示用于对比的教学尺寸。

Read one block as one metre. The standing player spans 1.8 blocks with the eye at 1.62. The table lists design envelopes in blocks, width × height × depth. Cranes, supports, stairs and ports may project beyond them. ≈ marks an illustrative size.

| ID | 主体 / Body | 观察点 / Look for |
| --- | --- | --- |
| `iter_tokamak` | 29 × 29 × 29 | 18 组弧肋、五层平台与环吊 / 18 ribs, five decks and overhead crane |
| `east_tokamak` | 8 × 11 × 8 | 16 组纵场线圈与侧向加热口 / 16 winding groups and heating ports |
| `sparc_tokamak` | ≈ 8 × 8 × 8 | 高场绕组 / high-field windings |
| `jtext_tokamak` | ≈ 6 × 6 × 6 | 铜线圈与电容组 / copper and capacitor bank |
| `spherical_tokamak` | ≈ 10 × 10 × 10 | 球形低纵横比截面 / low aspect ratio |
| `rfp_ktx` | ≈ 9 × 5 × 9 | 反场箍缩 / reversed-field pinch |
| `stellarator_w7x` | 16 × 5 × 16 | 五周期、20 组示意线圈 / five periods, 20 grouped ribs |
| `magnetic_mirror` | ≈ 7 × 7 × 23 | 端部磁镜 / mirror throats |
| `laser_icf_nif` | Ø 10 | 四排入射端口、三层大厅 / four port levels, three decks, roof at 22 |
| `z_pinch` | Ø 33 | 36 条辐射路径与中心丝阵 / 36 radial paths and central wire array |
| `craft_platform` | ≈ 23 × 18 × 19 | 失超、热流与包层三工位 / quench, heat flux and blanket stations |

尺寸参考 [ITER 低温恒温器](https://www.iter.org/machine/cryostat)、[ITER 真空室工程介绍](https://www.iter.org/node/20687/designing-worlds-largest-high-vacuum-chamber)、[等离子体所 EAST 介绍](https://www.ipp.cas.cn/dakexuegongcheng/east/)、[IPP W7-X 技术资料](https://www.ipp.mpg.de/3766317/W7X_en.pdf#page=2) 和 [LLNL 靶室介绍](https://lasers.llnl.gov/news/virtual-worlds-augmented-reality)。ITER 用项目指定的 Ø28.6 × 29.3 m 目标取整。EAST 按主机直径 8 m，连两侧附件约 11 格。原有 11 个原型中没有独立 KSTAR。Z 盘面参考 [Sandia 对前身 PBFA-II 的 108 英尺描述](https://www.sandia.gov/labnews/2005/12/30/051209/)，用作尺度参照。线圈分组、端口数及悬吊方式均有示意成分。

ITER rounds the requested cryostat envelope. EAST uses its 8 m machine diameter, with a larger footprint across the two auxiliary heads. The existing eleven-machine roster has no separate KSTAR. Z uses the predecessor's 108 ft span as a scale reference. Winding groups, ports and suspension details are schematic.

## 动力岛与大装置 / Plants and experimental halls

- 用 `/nucleolab scale pwr_plant` 从控制台走向动力岛。14 种堆型保留各自的冷端和联锁。自然通风塔、轴系端盖和多层观察窗属于展示结构。The fourteen power stations retain their own heat sinks and interlocks. Tower extensions, generator covers and observation decks are visual structures.
- `bubble_chamber` 可从侧廊观察双目相机与分片顶罩。其余重点入口为 `linac_ring`、`ssrf_ring`、`csns_hall`、`juno_sphere`、`super_k_tank`、`containment_dome`、`fuel_canyon` 和 `onion_collider`。Use the same scale command for these nine halls. Read the prototype reference separately from the hall footprint.
- 部分标牌给出原型参照，例如 [JUNO](https://juno.ihep.cas.cn/PPjuno/202208/t20220822_665640.html) 的中心容器直径和 [CSNS](https://www.ihep.cas.cn/kxcb/cmsm/2019/202210/t20221014_6529336.html) 的环周长。部分园区仍采用折叠束线、剖面和代表性探测通道。Some campus installations use folded beamlines, sections or representative detector channels.
- 58 个清单部件以及钨偏滤器和产氚包层共用模型与触碰轮廓。12 种可沿轴安装的部件随放置面转向。客户端沿用粒子、细节和距离设置。The 58 listed fittings plus the tungsten divertor and breeding blanket share their drawings with collision and selection. Twelve axial parts follow the placement face. Existing client settings control particle detail and range. Shader mods are optional.
