# 27.7.0 · 从台架到矿洞 / Instruments in the field

## 怎样查一台机器

准星对准设备按默认键 `]`，或在菜单点“工序查询”。机器名、物品名、注册 ID 都可用于搜索。184 种带方块实体的设备有操作笔记。蓝色工序页沿用服务端配方。金色笔记给出用途、操作建议，以及可用时的槽位示例和一种工作台制作方案的用料。装配方向、合成格位置和完整替代配方请查看蓝图或原版配方书。带批次、活度或证书要求的设备仍需合格实物。槽位举例不会生成配方。

* 将在台架校准的探头放在副手，主手拿 γ 寻矿仪。气体管显示当地剂量率，闪烁体显示三轴梯度，洁净半导体探头近查三格内的可见矿石。主机仍需独立校准。
* 轨道返回的 12N 锗可与地面区熔锗在材料表征台做四探针对比，空白数据卡可导出结果。一个回收 MOX 芯块配一件铁栏杆可合成两根 MOX 燃料柱。
* 在 SPECT 任一槽放镥-177 示踪瓶，另一槽可放砹-211 治疗对照瓶。仅在独立示踪剂使扫描合格后记录对照发现。游戏不提供临床处方。
* 在展柜陈列操纵员执照、竣工单、高山 μ 子记录或科学家野外日志。取回原件可读原有物品说明。原件不产生额外复制品、评级或研究奖励。
* 巡检平板只统计已加载、当前可查看的台架和大型主控。检查区域水平各 ±16 格，向下 6 格，向上 10 格。已放置的台架即使闲置也计入数量。私有设备对无权访客隐藏。

* 表征台显示锗的完整参考电阻率，剂量计和仪控面板保留高读数。已存的数据卡按实验类型显示单位。老卡中已经写入的分类原样保留。

## English

Aim at equipment and press the default `]` key. The viewer lists operating notes separately from the server's recipes. Slot examples show possible inputs. A material list helps you make the machine itself. Check the recipe book for the exact pattern and variants.

Hold a calibrated gas tube, scintillation probe or clean semiconductor detector in your off hand while using the gamma prospector. Compare local dose rate, the three gradient components or the exposed ore within three blocks. Check the main instrument separately.

Use the characterization bench to compare orbital and terrestrial germanium. Pair a recovered MOX pellet with iron bars for two fuel columns. Use either SPECT tray for a lutetium vial and compare the result with an astatine reference. Mount an original licence, commissioning record or expedition journal without creating extra archive awards.

The bench distinguishes germanium from silicon. High readings retain their full value. Stored cards display units for the recorded measurement, including resistivity, voltage, dose and dose rate.

The survey tablet counts accessible benches, including idle ones, and visible large controllers. It respects locks without loading distant chunks. No existing items, construction drawings or save fields are removed.

## 复核入口

交付包内的普查表列出 632 项物品、375 个方块、184 个设备入口、80 道工序、243 张蓝图、42 座大型设施与 120 份界面源码。各表有交集。源码引用列供追踪，空白不代表失效。将交付包的 evidence 目录、其中的 survival-routes.tsv、成品 JAR 和输出目录依次传给 tools/usage_survey.py 可重建 TSV。专服观察器只用于隔离测试，不随成品加载。
