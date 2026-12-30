# 27.2.0 · 飞秒之光 / Inside the pulse

Minecraft Java 1.21.1 · NeoForge 21.1.215 · Java 21 · MIT

## 第一次曝光

1. 在《核理实验手札》中找到 **SHINE 硬 X 射线自由电子激光装置**。场地按面朝方向算，横向 33 格，纵深 137 格，高 18 格。定点在直廊入口的中线上。可用分层显示检查拱顶、准直光学件、分片探测器和样品台。
2. 施工炮需要 **3 级大科学装置总师**。例如依次完成分离塔、PGNA 分选机、载具改装坞、FLASH 舱和中子室这五套不同图纸。交付 9,135 份方块材料和总计 292,480 FE，边施工边补充。图纸还记录了须留空的格子。主控最后校准，成品默认空仓。
3. 从入口向前走 54 格，向右 4 格找到三联屏。输入端接 FE，主手持样品右键逐个装入，空手操作。核药房主手拿档案玻片，副手拿苹果可制备参考微晶，也可用当前有效报告取样。后者只在现场手动完成，原报告和患者信息不随样品流转。
4. 选「样品预设」，也可手动调节 K 和脉宽。在增益图上移动指针查看不同磁长的功率。峰值功率需达到饱和值的 95%，能量和脉宽都要落在样品窗口内。首次启动把 4.2 K 的铌腔降到 2 K，耗时 60 刻、耗电 2,400 FE。随后才按帧曝光。刻数和能源都是游戏值。

| 样品与用途 | 窗口 | K 与脉宽预设 | 预报光子能量 | 预冷后的电耗与时长 |
| --- | --- | --- | --- | --- |
| 临床微晶 → 靶向图谱 ×3 | 12–15 keV，≤35 fs | 1.90，30 fs | 13.542 keV | 36,000 FE · 200 刻 |
| 锆包壳和已检测件 → 改性包壳 | 18–22 keV，≤50 fs | 1.40，40 fs | 19.185 keV | 48,000 FE · 240 刻 |
| REBCO 带材试片 → 改性带材 | 10–12 keV，≤25 fs | 2.25，15 fs | 10.757 keV | 42,000 FE · 220 刻 |

所有路线另出一份飞秒分子电影。手持右键回放，空格切换播放，左右键逐帧看，点时间轴跳转。临床微晶、包壳空位与超导带材的形状不同。把原片放在荣誉馆中央投影台、展柜或陈列墙上。展品轮廓公开，读展签仍要有访问权。自动批次不冒用玩家署名。

## 成果怎么用

- **GMP 核药房**　主手拿图谱右键存一张。镥‑177、锕‑225 或硼‑10 BPA 工序成功时耗一张。自动线耗时从 20 刻降到 10 刻，电耗从 200 FE 降到 100 FE。原有手动工序即时完成，获得相同的靶向标记。未质控、过期或错核素的药物不放行，碘‑131 不吃图谱。药房旧接口 0、1、2 分别为主料、成品和辅料，3 是新增图谱槽。空手潜行使用可退料。
- **池堆**　停堆检查完整结构，再持改性包壳使用主控。它减缓氙中毒课程中的游戏燃耗进度，不能恢复已用尽的燃料。换料时一并更换。检测件可沿用现有纳米探针或相干衍射成像工序。
- **高场聚变**　将改性带材装到已停机、完整的高温超导磁体装置，最多减少 12.5% 的游戏墙端电耗，持续 24,000 个实际通电工作刻。停机与休眠不计时，燃料、冷却和保护条件继续生效。

## 运行、维修与迁移

- 只读游客可以看主控曲线与料盘。团队卡覆盖 163 个关键位置，包括必须保留的通光孔。无关的外围墙体不随主控锁定。调参、收片与退料由服务器重新检查权限。
- 自动化按槽号 0、1 进料，2 取研究成果，3 取电影。两个出口都要清空才能开始下一批。支持工序查询器和 `nucleolab:process` 数据包。自动循环不替你调参。曝光途中暂停保留进度，退料会取消进度。
- 保持束线所跨区块加载。区块卸载后暂停计量，恢复加载会继续。结构缺件或方向错误时，按主控给出的坐标检查并修复，再手动复位。设备不会请求常驻区块。
- 管理员先运行 `/nucleolab scale xfel_facility size`，再运行 `/nucleolab scale xfel_facility` 分帧施工。预览返回场地与主控坐标。演示大楼附带一份微晶和 160,000 FE。只有演示命令提供这份初始物资。
- 服务器配置在 `nucleolab-server.toml` 的 `[xfel]` 段。关闭 `requirePulseTuning` 自动选择样品预设，关闭 `cooldown` 免预冷，关闭 `researchBonuses` 暂停三个应用方向的加成并保留已存图谱。默认均开启。
- 保留已有科学园区、三代光源与 HEPS、核药质控、旧展柜和成就。升级后可从手札新建束线或在旧馆手动增补展柜，旧城区不会自行改建。多人服务器和客户端应同步更新。

## First run

Reserve 33 × 18 × 137 blocks in width, height and depth. Pin the notebook plan at the middle of the entrance. A level 3 engineer and cannon install 9,135 units for 292,480 FE. From the entrance, walk 54 blocks down the aisle and four to the right. A survival console starts empty. Operators can preview the extent with `/nucleolab scale xfel_facility size`, then omit `size` for queued placement with a reference crystal and a full 160,000 FE demonstration buffer.

Use archive glass at the GMP bench with a reference apple or a current report in the other hand. Only the glass is consumed when sampling a current report. The crystal carries no patient data. Insert it by hand, open the console empty-handed and select its preset. Hover over the SASE plot to inspect power along the line. Allow 2,400 FE and 60 ticks for initial cooling. The remaining batch price must be available before the next RF pulse.

| Specimen | Preset and window | Exposure after cooling | Returns alongside the film |
| --- | --- | --- | --- |
| Microcrystal | K 1.90 · 30 fs · 12–15 keV, ≤35 fs | 36,000 FE · 200 ticks | Three target maps |
| Cladding with one inspected part | K 1.40 · 40 fs · 18–22 keV, ≤50 fs | 48,000 FE · 240 ticks | Screened sleeve |
| REBCO coupon | K 2.25 · 15 fs · 10–12 keV, ≤25 fs | 42,000 FE · 220 ticks | Screened tape |

Use the film to play through 35 time delays. Press Space, use Left and Right, or click the timeline. The rotunda, cases and display wall accept originals. A visitor can read the beam console but cannot retune, eject or collect. Use the team card at an assembled console to include the optical path.

- The beam station accepts power and two inputs in slots 0 and 1. Extract the product from 2 and the film from 3. Both must be clear. Unloaded equipment pauses exposure. A damaged or reversed component latches a stop. Repair the reported location and explicitly restart. Ejecting input cancels progress.
- GMP retains input 0, output 1 and secondary input 2. Map slot 3 is optional. One map halves automated FE and duration for Lu-177, Ac-225 and B-10 BPA. Hand preparation still works. Checks on batch, isotope and patient remain in place. Fit a sleeve to an intact scrammed teaching pool unit before its fuel is spent. Fit the tape to an idle high-field HTS plant for up to 12.5% less input power over 24,000 powered ticks.
- `[xfel]` in `nucleolab-server.toml` defaults to manual tuning, cooldown and research bonuses. Disable `requirePulseTuning` for automatic presets, `cooldown` for a cold start or `researchBonuses` to pause downstream bonuses. Existing worlds keep their equipment and progress. New structures are opt-in.

[Design references, scientific assumptions and gameplay limits / 物理依据与教学边界](PHYSICS.md)
