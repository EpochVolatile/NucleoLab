# 24.10.0 · 从碎丸到靶板 / Fusion cutaways

以生存玩家站高 1.8 格为参照，1 格对应约 1 米。尺寸按分段模型实体量取，外围厂房、支座之外的操作台和运输空间单列。下列指令在有权限的空地使用。

## 三座装置

### 碎丸注入 SPI　`/nucleolab scale spi_mitigator`

从控制台左边登梯到赤道层，站在玻璃栏后顺着八根导管看末端弯段。启动后能看到沿管道推进、散开的碎片和环形等离子体。

- [ITER 低温恒温器](https://www.iter.org/machine/cryostat)外廓约 30 米见方。沿用[上一版 ITER](RELEASE-24.9.0.md)的开面剖体，保留环向场线圈、高位口和内部中心柱。通道朝玩家敞开。
- [IAEA 会议资料中的 DMS 布置](https://nucleus-qa.iaea.org/sites/fusionportal/Pages/DPWS-6/Presentations/Day%201/4.%20Lehnen.pdf#page=20)将 24 路分在三个赤道端口，另有三路上端口。取其中一组，展示制丸端、双排管束、夹架、折弯与喷散。四列两排的间距和宽 3、高 2.5、长 10 格的架体是游戏布局。其余端口省略。
- [2025 年 SPI 报告](https://conferences.iaea.org/event/392/papers/35757/files/13766-IAEA2025-paper_sjach_v1.2.pdf#page=2)给出直径 28.5 mm、长 57 mm 的丸体。直径小于一个标准像素，故放大碎片和管径。架体总尺寸、飞行时间与喷散角均为示意。

### 偏滤器试验台　`/nucleolab scale divertor_testbed`

从两台之间看薄侧面，再正对靶板看左右不等高的两组斜面、中间穹顶和下方盒体。三台共用后方母管。运行时，靶前指示线随脱靶和 ELM 抑制判据变色。

[ITER 部件图第 11 页](https://indico.iter.org/event/35/attachments/309/514/1.1_Technical_-_HCF_overview.pdf#page=11)标注单盒长 3.5、高 2.3、宽 0.8 米。以此图的尺寸口径建模，实测长 3.5、高 2.3125、宽 0.75 格。新台架中心间距 5 格，盒间留 1.5 格供玩家穿行。旧台架仍按 4 格间距驱动指示灯。三个并列试验工位、弧顶棚和吊轨为教学布置，未复刻整个环或真实试验厂房。

### 场反位形 FRC　`/nucleolab scale aneutronic_frc`

从端部膨胀室沿线圈、形成段、束管走到中央开窗，观察[两个等离子体团对向汇合](https://tae.com/wp-content/uploads/norm/TAE_Norm_Announcement_FAQs.pdf#page=4)的示意动画。

[TAE 的 Norman 说明](https://power-solutions.tae.com/faq/)给出约长 24 米、高 7 米、轴高 3 米，两端容器直径约 3.4 米。[哥伦比亚大学 C-2W 资料](https://www.columbia.edu/~tq2115/src/13-C2W-Photo.pdf#page=1)标长 25 米、中央室直径 1.6 米。采用 TAE 的整机长度和后者的中央室口径。游戏主体长 24、高 7、含侧管宽 7.25 格，轴高 3 格。线圈、开窗和束管数量取舍以剖视为准。两端附加的直接转换演示和原有 p–¹¹B 教学计算与原型实绩分开。

## 六处旧侧厅

| 新建入口（接在 `/nucleolab` 后） | 对齐的单建图纸 | 参考尺度与内部布置 |
|---|---|---|
| `fusion_park full` | `divertor_testbed` | 三个偏滤器盒体和背管，见上 |
| `gif_park full` | `msr_chemistry_loop` | [MSRE 容器和换热器参照](RELEASE-23.5.0.md)，2 × 2.5 格容器、3 格换热段与副控制位 |
| `ic_campus full` | `containment_dome` | [AP1000 钢壳](https://aris.iaea.org/api/DSR/Download?DSRRequestId=4#page=21)约 39.6 × 65.6 米，取直径 40、高 66 格的开面壳体 |
| `metrology_institute full` | `neutron_sans` | [NIST 30 米 SANS](https://www.nist.gov/ncnr/ngb-30m-sans-small-angle-neutron-scattering)，准直段、样品站与探测筒 |
| `scale classroom` | `pet_ct_suite` | [Biograph mCT](RELEASE-24.6.0.md) 孔径 78 cm，隧道长 135 cm，取 12 和 22 像素，保留分段环与床板 |
| `scale classroom` | `linac_ring` | [TRIUMF 回旋加速器](https://triumf.ca/facilities-experiments/520-mev-cyclotron/)直径 18 米，另接直线段与[MLS 参照环](https://www.helmholtz-berlin.de/pubbin/oai_publication?ID=110098&VT=1#page=2)名义周长 48 米，组合展陈 |

`scale classroom` 是两翼版。七站课堂入口仍为 `classroom full`。另将聚变园和二十期殿堂的 SPI、工程前沿厅的偏滤器、文明馆的 FRC 一并对齐。新建时场地预留、摆放、装料和控制位联接共用现行图纸。

## 存档与验收 / Compatibility

旧世界保持原样，已有机组按原图纸检修。要参观新版可另找空地生成。保留 24.9.0 全部 17,728 个分段状态及其模型映射，新增 385 个独立模型。四向测试覆盖拆件掉落、页码、槽位、朝向错误、缺件定位、拒绝带病复位和维修后重新启动。

Existing installations keep their original drawings. Build on a new site for the new layouts. The SPI rack shows one enlarged bank. The divertor is a comparison stand and the FRC uses Norman as a geometric reference. Animations illustrate the existing teaching model.
