# 24.21.0 · 从接诊台到研究机房 / From intake to the research suite

## 在游戏里参观

- `/nucleolab nuclear_medicine_center full` 从接诊台沿青色中轴前进。在热室与井型活度计之间找到 GMP 工作台。往后穿过 SPECT 与质子机架之间的通道，左边是 FLASH 研究室，右边是固定束口的 BNCT 室。
- FLASH 室内有两套独立装置。环形舱和手放版相同，仍可带病历互动。移动电子束研究机配有叉形底座、回转轴、锥形治疗头、体模床和独立操作推车。右击推车的屏幕或下柜可检查整套设备，空手观察模拟脉冲，持相符病历进入教学疗程。缺件提示给出世界坐标。
- BNCT 新席位只允许俘获模式。控制台逐件核对束口与定位椅的朝向。可在游戏里放硼砂做课堂演示，有病历时按患者记录检查载硼状态。原旋转机架仍支持质子、碳离子和原有 BNCT 流程。
- `/nucleolab nuclear_medicine_center` 保留前厅应急演练、两张对照台与原库存位置。进入后院，右侧井型活度计备有 Tc-99m 教学样品。完成复核，将带批次的样品送到左侧实体 SPECT。可切换探头位置。右侧另有整套环形 FLASH 舱。新建需留出宽 27、深 32、高 8 格空地，从前方第 2 格起。
- `/nucleolab demo pet_ct_suite` 从入口向内可见 CT 前环与 PET 后环，沿侧面查看开放扇区和读出板。临床机房保留床移。用 `/nucleolab demo mri_3t_suite` 查看独立的线圈和样品架。附件是静态剖示，原主机与操作仍由机架控制台负责。

## 尺寸和取舍 / Scale and interpretation

每格按 1 m、每像素 6.25 cm 处理。生存玩家站高 1.8 格。下表中的厂家尺寸指指定设备，机房净空、走道、操作位置和内部示意按游戏交互设计。

| 参照 | 取值与画法 |
| --- | --- |
| [IntraOp Mobetron 规格表，第 2 页](https://intraop.com/wp-content/uploads/IntraOp_Mobetron_Data_Sheet.r01.2.pdf#page=2) 和 [电子束 FLASH 研究平台](https://intraop.com/flash-radiotherapy-electrons/) | 移动主机宽 1.085 m，长 2.22 m，工作高度 2.51–2.82 m。模型包络约 1.125 × 2.25 × 2.69 格，另计体模床。控制台 0.71 × 0.66 × 1.22 m，推车按 0.75 × 0.625 × 1.25 格设计。 |
| [NeuCure](https://www.shi.co.jp/industrial/en/product/medical/bnct/neucure.html)、[固定水平束与坐卧定位](https://pmc.ncbi.nlm.nih.gov/articles/PMC12638218/) 和 [束口测量研究](https://aapm.onlinelibrary.wiley.com/doi/full/10.1002/mp.16916) | 采用坐姿方案。15 cm 孔径在中心剖面约 2 像素。环形面板、椅架及机房均为示意。仅还原治疗端，未复刻上游回旋机、屏蔽工程或整座医院。 |
| [四种机架的尺寸出处](RELEASE-24.6.0.md) | 沿用临床 MRI 70 cm 孔径参照、PET/CT 78 cm 孔径及 135 cm 隧道参照。紧凑 PET/CT 取 12 像素孔径和 22 像素隧道。双探头有效面沿用 8 × 6 像素。 |

研究机的移动底盘、床和固定束口均为静态姿态。闪光、游戏脉冲、载硼状态与疗程反馈是教学设定。玩家不可据此推算现实疗效、用药、剂量或屏蔽要求。原有存档不会自动改建。需要完整新布局时请在另一处空地建造。

## English field notes

At the full centre, follow the cyan aisle from consultation past the hot cell, QC bench and activity meter. Beyond SPECT and the rotating gantry, turn left for FLASH or right for the fixed BNCT port. The mobile electron unit and phantom table use a separate meter cart. Click either half of the cart for a simulated pulse, or hold a matching report for the in-game case. Missing parts are reported in world coordinates. The adjacent ring retains the original hand-placed suite's interactions.

The fixed port checks its chair and beam face on each request. The existing shared gantry keeps all three routes. In the compact centre, check the Tc-99m sample in the rear well before moving it to the dual-head SPECT console. The two comparison desks and emergency drill are still in the front court. Reserve 27 × 32 × 8 blocks starting two blocks ahead.

The PET/CT demo exposes a detector sector and separate readout bench. The MRI demo adds a receive coil and sample rack. Accessory cutaways and the mobile chassis are static. The dimensions above refer to individual reference instruments. Room geometry and clinical outcomes are educational game abstractions. Existing worlds retain their original rooms, inventory and control locations.
