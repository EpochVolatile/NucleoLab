<p align="center">
  <img src="docs/images/first-light.svg" width="100%" alt="NucleoLab 核理视界 · First Light — 像素托卡马克剖面">
</p>

<p align="center">
  项目主理与玩法设计　<a href="https://github.com/EpochVolatile"><strong>EpochVolatile</strong></a>
 　×　AI 开发协作　<a href="#contributors"><strong>Codex</strong></a>
</p>

<h3 align="center">从云室里的一道白线，到直径 433 格的光源储存环。</h3>
<p align="center">Trace a particle. Power a village. Walk the beamline.</p>

<p align="center">
  <a href="https://github.com/EpochVolatile/NucleoLab/releases/download/v24.4.1/nucleolab-24.4.1.jar"><strong>↓ 下载 24.4.1 JAR</strong></a>　·　
  <a href="docs/ENGLISH.md">English</a>　·　
  <a href="docs/GALLERY.md">实机图册</a>　·　
  <a href="docs/RELEASE-24.4.0.md">生存指南</a>　·　
  <a href="docs/RELEASE-23.15.0.md">园区地图</a>　·　
  <a href="https://github.com/EpochVolatile/NucleoLab/releases">更新记录</a>
</p>

<p align="center"><code>Minecraft Java 1.21.1</code>　<code>NeoForge 21.1.215</code>　<code>Java 21</code>　<code>中 / EN</code>　<a href="LICENSE">MIT</a></p>

---

<a href="docs/images/nucleolab.png"><img align="left" width="80" height="80" src="docs/images/nucleolab.png" alt="核理视界 · 第一束光像素图标"></a>

**NucleoLab｜核理视界**

村里的锅炉还在冒黑烟。你能用一座池堆、一台换热器和一台汽轮机，让整个村庄换上电网供暖吗？

<br clear="left">

这是一个能从主世界起步的核科学与工程模组。带着寻矿仪下矿，用测井钻机确定矿层，再把第一批材料做成发电设备。喜欢多人协作的话，可以让一名玩家守着主控台，另一名玩家沿检修廊排查故障，修好缺件后一起重启。

<table>
<tr>
<td width="50%"><img src="docs/images/village-school.png" alt="圆顶学校内，导师站在黑板与云室旁"><br><b>01 / 村庄课堂</b><br>空手找导师，借一台仪表。试试把铅板放到射线和探头之间，读数变了多少？</td>
<td width="50%"><img src="docs/images/beamline.png" alt="玩家站在沿束流方向排列的磁铁旁"><br><b>02 / 光源线站</b><br>在遗迹里找到封闭古匣？先用中子照相看内部，再把扫描结果送到 HEPS 衍射线站。</td>
</tr>
<tr>
<td><img src="docs/images/flash-suite.png" alt="玩家身旁的青色环形 FLASH 机架与治疗床"><br><b>03 / 核医学中心</b><br>陪村民完成检查，读懂影像报告，再去机房核对设备状态。每位患者都有自己的随访记录。</td>
<td><img src="docs/images/fusion-gallery.png" alt="聚变园区里贯穿铜色弧形磁体的步廊"><br><b>04 / 聚变科学园</b><br>沿铜色拱廊走进圆厅。绕到 ITER 背面，登上五层检修廊，俯看整圈磁体。</td>
</tr>
</table>

[**看全部 12 张实机图 →**](docs/GALLERY.md)　从同一扇拱门看锅炉改造前后，再站到 ITER 的检修层下，看看玩家和等离子体环相差多大。

## 第一次进世界

1. **装好模组。** 安装 [NeoForge](https://neoforged.net/)，把 [`nucleolab-24.4.1.jar`](https://github.com/EpochVolatile/NucleoLab/releases/download/v24.4.1/nucleolab-24.4.1.jar) 放进实例的 `mods/`。联机时，客户端与服务端使用相同版本。无需其他前置模组。
2. **找玻璃圆顶。** 新生成的村庄有机会出现科学学校。空手右键青色制服的导师，领取手札和检测仪。[完成第一堂课 →](docs/RELEASE-24.0.0.md)
3. **没遇见学校也能先找矿。** 铜锭、紫水晶碎片、指南针、红石粉各一份，合成便携 γ 能谱寻矿仪。主手拿稳，沿计数升高的方向走，再用钻机看矿层深度。[从矿脉到电网 →](docs/RELEASE-24.3.0.md)

> **老玩家升级**　先备份存档，再替换旧 JAR。24.4.1 修复了 [13 台高设备](docs/RELEASE-24.4.1.md) 的上格占用和其中 4 台的点击穿透。旧箱子照常保留，移走遮挡后设备上部自动恢复。

## 想先看一座巨构？

在有建造权限的测试世界里，面向一片已加载的空地。第一行只预览尺寸，确认空间后再运行第二行。

```mcfunction
/nucleolab scale iter_tokamak size
/nucleolab scale iter_tokamak
```

想换个目标，可以把 `iter_tokamak` 换成 `east_tokamak` 或 `heps_ring`。怀柔光源主环直径约 **433 格**，建议先读[场地要求](docs/RELEASE-24.3.0.md)。[尺寸表](docs/RELEASE-24.1.0.md)区分了实物参照和教学缩比。

## 实验手札

| 想做什么 | 从这里开始 |
|---|---|
| 在主世界串起 24 个阶段、128 项引导实验 | [生存路线](docs/RELEASE-24.4.0.md) · [核医学](docs/RELEASE-24.2.0.md) · [历版配方与操作手册](docs/ARCHIVE.md) |
| 参观 23 个园区，搭建 42 套大型装置蓝图 | [园区导览](docs/RELEASE-23.15.0.md) · [反应堆](docs/RELEASE-23.12.0.md) · [聚变大厅](docs/RELEASE-24.1.0.md) |
| 查 80 种核素背后的模型、单位和简化条件 | [物理说明](docs/PHYSICS.md) · [纯 Java 内核](src/main/java/com/nucleolab/physics) |
| 提交问题或参与开发 | [反馈问题](https://github.com/EpochVolatile/NucleoLab/issues) · [构建指南](docs/DEVELOPMENT.md) · [开发记录](PROGRESS.md) |

Create、AE2 和 Tinkers’ Construct 提供可选配方联动。游戏中的测量、医疗与工程参数经过教学简化，仅用于游戏。

## Contributors

| 署名 | 在核理视界做了什么 |
|:---|:---|
| [**EpochVolatile**](https://github.com/EpochVolatile) | 项目主理、玩法设计与美术方向。提出用玩家身高校准装置比例，让玩家能沿着楼梯走进巨构，找到故障并亲手修复。 |
| **Codex** · OpenAI 的生成式 AI 助手 | 协助实现多方块联动、碰撞与交互，编写回归测试，复验旧存档，并参与像素美术、双语文案和发布。 |

[查看 GitHub 贡献记录](https://github.com/EpochVolatile/NucleoLab/graphs/contributors)

<sub><a href="docs/images/nucleolab.png">像素图标</a>与封面为插画，图册使用游戏原始截图，部分画面启用了光影。NucleoLab 以 <a href="LICENSE">MIT</a> 许可发布，与 Mojang 或 Microsoft 无隶属关系。</sub>
