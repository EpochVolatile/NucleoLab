# 24.4.0 · 主世界生存路线 / Overworld routes

从原版主世界开局，允许村民交易、村庄建筑和自然生成的奇遇。下界、末地和第三方模组均可选。配方图回答「有无路径」，不估计找齐稀有地形需要走多远，或给定一份库存要消耗多少材料。

1. **村庄与气候**　向科学导师报到，完成云雾、仪表、黑板和锅炉调查。把池堆的换热器与汽轮机接好，向区域电网、感应电炉、石墨化炉和 DAC 送电。改用电网供暖后，再比较烟霾和产量。石英块可以从石匠处交易，酿造台也能在村庄中找到。
2. **矿洞与校医**　在同一地点比较排风前后的读数。到会诊台筛查，按影像报告选治疗路线。核药要核对批次、刻度和有效期，放疗要先完成设备检查。这里的指标只解释游戏状态。[核医学指南](RELEASE-24.2.0.md)
3. **矿脉与分离**　循 γ 谱窗确定方向，在钻机上查看深度。独居石线产出稀土和镱靶，锆线供包壳和铪棒，萤石接光学材料，锂矿供包层和熔盐。地浸产黄饼，尾矿仍可进 PGNA。新生成的方铅矿、硼砂矿、独居石、萤石和锂矿至少用石镐，铀矿和锆英石至少用铁镐。
4. **育种与探伤**　用钴源选择耐旱品系。去观测亭或奥克洛遗迹找封闭古匣，先照相再衍射，取出蓝图和核心。受损组件在 HEPS 检查后用锆包壳修复。碳监测站的损坏仪表可用中子探伤修复。
5. **供能与处置**　DEMO 需要氘和锂包层。高温氦冷堆的工艺热可供制氢。镍源微电池适用于指定的低功耗仪表。乏燃料先湿贮再固化，深地库要保留两层屏障和监测井。[设备与场地详解](RELEASE-24.3.0.md)

## 工作台替代配方 / Alternate shapeless recipes

这些配方保留原路线。表中原版材料写资源路径，配方 ID 均带 `nucleolab:overworld/` 前缀。核素样品配方表示游戏中的材料交换，不能用来解释核反应。高阶设备仍要求奇遇产物和生产线材料。

| 产物 | 配方路径末段 | 原料 |
|---|---|---|
| 碳化铀锆 (UC/ZrC) 核火箭燃料元件 ×2 | `carbide_ntr_fuel_rod` | 浓缩铀芯块、石墨慢化剂、锆合金包壳 |
| 微量铈激活剂 (Ce · ppm) ×4 | `cerium_dopant` | Ce/La稀土精矿、`lapis_lazuli`、`quartz` |
| 铅铋防凝固电伴热机组 | `coolant_heater_unit` | 铅块、`blast_furnace`、`copper_block` |
| DEMO聚变并网单元 | `demo_grid` | 7BA二极磁铁 ×2、⁶Li产氚包层、稀有元素核心、锆合金包壳、高温超导高场线圈 (REBCO)、`diamond_block` |
| FLASH 超高剂量率毫秒放疗舱 | `flash_suite` | 质子/碳离子布拉格峰机架与 BNCT 治疗室、稀有元素核心、7BA二极磁铁、`diamond_block`、`repeater`、`lightning_rod`、`quartz_block` |
| 钍基液态熔盐燃料通道 ×4 | `fuel_column_thorium_salt` | 晶质铀矿石、硼砂矿石、⁷Li盐 |
| 热负荷电子束试验头 | `fusion_aux_eb` | `copper_block`、`repeater`、`iron_ingot`、极细阳极钨丝 (10–50 µm) |
| 航天通用 ²³⁸Pu 放射性同位素热源块 (GPHS) ×2 | `gphs_pu238_module` | 放射性同位素温差发电机、石墨慢化剂、锆合金包壳 |
| 氦-3 燃料盒 ×2 | `helium3_cell` | `glass_bottle`、氘燃料盒、`cyan_dye` |
| 金黑腔靶丸定位臂 | `hohlraum_target_pedestal` | `gold_block`、`iron_bars`、`lightning_rod` |
| 高温堆硫碘制氢厂 | `iodine_plant` | `brewing_stand`、`cauldron`、铪控制棒、7BA二极磁铁、铅铋防凝固电伴热机组 |
| 次锕系核素 (Np/Am/Cm) 嬗变靶件 ×2 | `minor_actinide_target` | 晶质铀矿石、铅块、Ce/La稀土精矿、`iron_nugget` |
| 压水堆稳压器核心 | `pressurizer_unit` | 反应堆压力容器外壳、铅铋防凝固电伴热机组、`glass` |
| 下界石英 ×3 | `quartz` | `quartz_block` |
| PUREX 后处理再生 MOX 燃料芯块 ×2 | `recycled_mox_pellet` | 浓缩铀芯块、贫铀锭、`iron_nugget` |
| GW170817 千新星 r-过程金铂重元素锭 ×2 | `rprocess_kilonova_ingot` | `gold_ingot`、铪控制棒、`amethyst_shard` |
| 待鉴定样品 at211 | `sample_at211` | 铅块、Ce/La稀土精矿、`glass_bottle` |
| 待鉴定样品 co60 | `sample_co60` | 钴-59 靶材、Ce/La稀土精矿、`glass_bottle` |
| 待鉴定样品 ni56 | `sample_ni56` | `iron_block`、Ce/La稀土精矿、`glass_bottle` |
| 钨偏滤器高热流靶板 ×4 | `tungsten_divertor_block` | 铪控制棒、`iron_block`、`deepslate_bricks` |
| 1:1 ITER 钨-184 单块偏滤器第一壁装甲 ×8 | `tungsten_monoblock_tile` | 铪控制棒、`iron_block`、`gray_dye` ×2 |

## 存档与验证 / Saves and verification

- 沿用既有注册名、配方与进度。旧区块未记录矿石来源，加载时保留单份回收。只有新生成且带有天然标记的矿石能获得时运奖励。精准采集保留矿石，重新放下不会复制天然标记。
- [图审计](../src/test/java/com/nucleolab/SurvivalGraphTest.java)逐个读取配方、样品组件、标签和矿脉配置。机器工序单独列出前提，迭代到没有新产物。可选配方不参与独立路径。310 个方块中，`instrument_section` 是设备附属结构，跟随主机回收。
- [生存长链](../src/main/java/com/nucleolab/gametest/SurvivalJourneyGameTests.java)使用预置设备、原料和可控时钟验证生产行为。[交互与掉落](../src/main/java/com/nucleolab/gametest/EquipmentAuditGameTests.java)从站姿眼高发射射线。二者都无法替代对任意种子、模组包和历史存档的实测。
- [物理索引](PHYSICS.md#audit-244)区分文献数据、近似计算、方格比例和游戏时间。

All 21 new routes are shapeless workbench recipes. Vanilla ingredients use their resource paths in the table. Village trades and naturally generated caches are available to standalone players. Fortune applies to freshly generated deposits. Existing ores and placed blocks retain one recoverable item. The registry IDs stay unchanged. The reachability test checks possible routes, while the dedicated-server journey uses prepared equipment and a controlled clock.
