# 24.2.0 · 从矿井到随访 / From the mine to follow-up

核理视界 · WP-198 · Minecraft 1.21.1 · NeoForge 21.1.215 · Java 21 · MIT

## 第一位患者

1. 在工作台无序合成监测仪。材料为铜锭、红石粉、玻璃板和指南针各一。手持右键看本地模拟值。拿着仪器右键村民可选定并引导患者，潜行对空右键切回本人。
2. 矿室内把排氡风机贴墙或顶装，给相邻红石信号或输入 10 FE/秒。合成需要两铁锭、铜锭、活塞和红石粉。观察白线两侧的实测游戏读数。用距离与屏蔽降低外照射，用供热改造替代燃煤。风险分和个人剂量计各自记录。
3. 新建学校的十字标志下有临床会诊台。旧校保留原有方块，可用讲台、纸、红色染料、下界石英合成会诊台，放入预留角让无业村民认领。校医每 30 秒巡视附近，空手找校医或点击会诊台也可免费初筛。黑板轮播委托，右键查坐标。护送距离保持在 32 格以内，检查或治疗时患者需在操作者 12 格以内。跨越河流、台阶或门洞时给村民留路。
4. 手持监测仪操作对应机房。PET/CT 和 SPECT 需把井型活度计核验的存活批次放在扫描台任一输入位。成功出报告才扣一份。MRI 选 3.0 T。右键诊断书查阅，下表列出游戏匹配关系。

| 病例 | 实机确诊 | 治疗 |
| --- | --- | --- |
| 甲状腺 | 双探头 SPECT，⁹⁹ᵐTc | ¹³¹I 胶囊 |
| 肺或深部实体瘤 | PET/CT，¹⁸F-FDG | 质子或碳-12，教学靶深 15 cm |
| 转移性前列腺或神经内分泌病灶 | PET/CT，¹⁸F-FDG | ¹⁷⁷Lu 或 ²²⁵Ac 靶向核药 |
| 浸润性脑胶质瘤 | 3.0 T MRI | 先用 ¹⁰B-BPA，再以 BNCT 超热中子模式治疗 |

诊断书留在副手，主手对空使用对应药品。机架治疗时持书选择束种，完整机房需先闭门，依次完成定位和计划确认再执行。临床 BNCT 读患者载硼状态，原有硼砂模体实验仍独立开放。病程变化需复查。随访证明记录原分期和治疗方式，治愈后恢复生命上限及挖掘速度，获得 10 分钟游戏防护。村民赠送科研手稿、金苹果与可贴墙的锦旗，附近已加载居民通过原版声望系统给予交易优惠。

## 生存产线

- 回旋加速器选 F-18 或 Ac-225。前者可用原有氧-18 靶材或氧-18 样品，后者用镭-226 样品。保持冷却、屏蔽和剥离膜。选反应堆辐照路线时，靶站切到 I-131 或 Lu-177，放入靶料和冷却物。靶站沿用教学中子通量假设。
- 完整产线可自动传管。独立设备取出辐照胶囊后放入热室，使用 HEPA 滤芯和已签发的质控证书，闭合铅玻璃并装柱。带批号的药瓶须在完整井型台核验。碘、镥和锕选对应刻度。⁹⁹ᵐTc 和已有 ¹⁸F 样品也能在井型台建批。
- 从井型控制台坐标起算，向右为 x、向上为 y、向机房内为 z。按下表放好部件，最后放控制台。井口可装卸药瓶，放空白校准证书并留出证书输出位。实际操作时等待读数完成。

| 相对坐标 | 材料 |
| --- | --- |
| (0,−1,0) | 绿色混凝土 |
| (2,0,1)、(2,1,1) | 磨制深板岩、涂蜡铜灯 |
| (1,0,2) 到 (1,0,5) | 平滑石英 |
| (0,0,5)、(0,1,5)、(1,1,5) | 平滑石英、淡灰色混凝土、磨制安山岩台阶 |
| (1,1,3)、(1,2,3) | 井型探头、空气 |

- 用酿造台、炼药锅、玻璃、比较器、铅块制作 GMP 台。主手用核验后的治疗药瓶点击台面可标记放行。主手硼砂矿、副手糖点击台面可得到教学载硼剂。游戏配方不对应实际制药步骤。
- FLASH 舱需要治疗机架控制台、下界之星、信标、钻石块、中继器、避雷针和石英块。留空宽 3、高 3、深 3 格，在前排环体底部中央放置，前方一格伸出卧台，持书点击完整舱体。游戏设定允许四类各期病灶康复，不附加副作用。现实研究边界见[物理说明](PHYSICS.md#clinical-242)。

## 教学和配置

`/nucleolab oncology` 显示提示。管理员在实验存档中可用 `/nucleolab oncology self solid` 或 `/nucleolab oncology villager thyroid`。对象为自己或最近的成年村民，分型可选 `thyroid`、`solid`、`metastatic`、`glioma`。指令生成早期病例和绑定监测仪，不覆盖已有病程。可另在空地使用 `/nucleolab village_school`、`/nucleolab accelerator_isotope_center full` 和 `/nucleolab nuclear_medicine_center full`。

服务端配置文件 `nucleolab-server.toml` 的 `[oncology]` 段中，`enabled=false` 暂停暴露分与病程并解除症状，保留治疗、监测和档案。`spontaneousFindings=false` 关闭低概率自然事件。`riskRate` 与 `progressionRate` 范围 0–10，默认 1，设为 0 分别暂停风险分变化与新发事件、病程计时。暂停后仍可使用管理员教学指令。

## English walkthrough

Use the monitor on a villager to escort them. Sneak-use in air to return to self. Check the school board or physician, keep the patient within 12 blocks and hold the monitor at the scanner. Use checked F-18 for PET/CT, checked Tc-99m for SPECT and 3 T for MRI. Match the well dial after hot-cell release. Use a checked I-131, Lu-177 or Ac-225 vial on the GMP bench. Use borax ore with off-hand sugar for the simulated BPA carrier.

Keep the report in the off hand. Use I-131 for the thyroid case, Lu-177 or Ac-225 for metastatic disease, a proton or carbon plan at 15 cm for a deep target, or BPA then epithermal BNCT for the brain case. Confirm positioning and the plan in an assembled gantry. The FLASH suite is an experimental classroom shortcut. Real clinical outcomes cannot be inferred from the game. After recovery the certificate records the course and the patient receives ten minutes of protection. A new case or stage requires a new report.
