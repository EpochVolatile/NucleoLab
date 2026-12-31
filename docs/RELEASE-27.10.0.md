# 27.10.0 · 新手施工节奏与跨代存档 / Starter construction and save migration

A small supply now keeps an apprentice moving sooner. Training requirements, upper power tiers and safety stops are unchanged.

## 生存与迁移核查

* 单元测试按每刻输入 5 FE 完成 30 块面板，逐步核对供电量等于已消费电量与余额之和。首次晋级仍需 4 点经验、两个项目与两次安全记录。1,200 FE 档仍为 6 刻。
* 生存路径表列出 1,075 项产物及其来源。矿物来源、气候与氡气、临床阶段和展区奖励保留既有参数。路径可达性和数值回归无法回答真实玩家每小时进度，本轮没有新增 30 小时真人试玩记录。
* 同一份 25.2.0 世界依次经 26.6.0、27.3.0、27.4.0 和 27.10.0 保存。各站第 80 刻的 3,123,881 个占用位置与原始方块状态表逐字节相同。371 条进度键均保留，初读背包和附件相同，巡迹号保留原 UUID。旧方块实体键无缺失，升级后新增校医方块实体。冷却管转速等运行字段随时间变化。
* 另用上一版存档回读 13,513 个占用位置、220 个方块实体、两辆载具与病历。团队荣誉、建造师和展柜有单独的中途停服用例。历史大世界样本没有覆盖全部后续版本新增内容。

核查文件包括 survival-routes.tsv、migration-*.log、step10.log、fullWP10.log 和 chain.txt。

一级建造师在 32–1,199 FE 档的常规施工间隔由 8 刻改为 7 刻。30 块面板仍消耗 960 FE。轻症下间隔为 14 刻。医疗停工和避险停工均不扣电。这些参数仅用于游戏节奏。

A first-grade engineer takes seven ticks per volley on starter power. The cost remains 32 FE per panel. Medical and shelter stops draw no construction power.
