# 27.13.0 · 施工清单、拆除与设备混音 / Construction, dismantling and sound

Every drawing now checks its bill and final balance in four orientations. A bank of transformers can no longer occupy every continuous plant voice.

## 施工与拆除

当前 ConstructionBook.ALL 共 243 张，四个方向各验算一次，共 972 组。另用隔离专服向南实际施工两轮，逐张记录在 bills.tsv 和 actual-drops.tsv 中。

| 内容 | 结果 |
| --- | --- |
| 完工且结构匹配 | 243 / 243，470,749 个目标位置，错配 0 |
| 清单与逐项投入 | 469,299 / 469,299 件，空桶 299 个 |
| 实耗电量 | 15,105,888 FE |
| 方块实体原始掉落表 | 1,244 / 1,244 |
| 实际拆除后生成的物品 | 1,245 件，含 FLASH 主体，逐图比对一致 |

第二轮运行了 14 个堆型、11 个聚变场馆、1 个小型托卡马克、3 张池堆图纸的专用检查。另 214 张检查施工完成状态及逐格结构。实际拆除统计付费方块实体与 FLASH 主体，未把普通装饰方块计为核心。施工使用创造权限的测试员绕过人员资格，实际经过工单、物料箱与 FE 扣账。未证明每种设施均在纯生存中通电运行。逐项记录见 actual-drops.log 中的 LIVE 行。

## 声音与资源

* 注册了 12 种音效，12 个本地 OGG 全有引用。2、8、14、22 格各测 12 次，16 位峰值最大分别为 3,772、2,156、539、1。叠加 16 个声音实例，在 1.6 秒测试窗内峰值为 8,018，没有削波。见 sound13.tsv 和 mix.txt。测试使用 OpenAL 文件输出，背景音乐静音。覆盖事件播放和衰减，未证明所有运行设备或第三方音乐同时播放时的混音效果。
* 632 个注册物品，创造栏含变体共 740 栈。连续两次生成顺序相同，9 种需有效数据的物品省去空白版本，其余无漏项。配方管理器加载 80 项工艺，未遍历查询器的每个筛选组合。
* 7,914 对翻译的格式参数匹配。788 张贴图中，模型直接引用了 650 张，引用目标全部存在。未直接引用的 138 张仍可能用于渲染器、界面或资源包，保留以免破坏兼容性。
* 检查了数据生成、专服、客户端的警告。在所查日志中没有识别到来自核理视界的警告。原版山羊音效、原版着色器、开发环境资源路径、指令歧义与启动耗时等记录保留在 warnings.txt。

在 16 格内按距离选择连续运转的设备音。变电站和汽轮机各最多三路，每类 n 路平分该类线性目标增益。音量渐变仍由客户端处理，发电量和转速模拟保持原样。

The nearest three substations and three turbines share two separate gain budgets. The client fades each loop towards its target. Audio controls never alter energy output.
