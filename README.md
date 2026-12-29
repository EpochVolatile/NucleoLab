<p align="center">
  <img src="docs/images/first-light.svg" width="100%" alt="NucleoLab 核理视界 · First Light — 像素托卡马克剖面">
</p>

<h3 align="center">从云室里的一道白线，到直径 433 格的光源储存环。</h3>
<p align="center">Trace a particle. Power a village. Walk the beamline.</p>

<p align="center">
  <a href="https://github.com/EpochVolatile/NucleoLab/releases/download/v25.2.0/nucleolab-25.2.0.jar"><strong>↓ GitHub 公开版 25.2.0</strong></a>　·　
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

你可以在主世界从零起步。跟着手札完成 **128 项实验**，从村庄教室一路走到聚变大厅。喜欢自己摸索？带上寻矿仪，沿着读数升高的方向去找第一条矿脉。

## 26.1.0 · 跨过山谷的电

把电站建在矿区外，沿山脊立塔，用铝绞线卷轴依次点选两塔。远端降压站可以带动微电网，也能把来源可核实的核电送到区域供热配电站。用电低谷时，余电把冷盐加热送入橙色罐。拉下升压端的隔离开关，看热盐回流、灯还能亮多久。

- 输入 `/nucleolab demo hv_corridor` 参观两跨 72 格的运行走廊。纯生存可用工作台制作全部五件装备。
- 潜行空手使用升压站，在 10 kV 和 400 V 之间切换。对准散热片或瓷瓶也能看到电流、损耗和本轮到站电量。

[查看玩法与升级说明](docs/RELEASE-26.1.0.md)

## 26.0.1 · 实验室交接班

一阵水不再冲走仪器的上半部。风机停服再开，接着用剩下的电。参观同学在小屏幕上也能看清只读提示，司机、剂量计和准星读数会给系统通知让位。

[查看玩法与升级说明](docs/RELEASE-26.0.1.md)

## 26.0.0 · 这里有你的位置

**先旁听，再接班。** 把设施权限钥匙卡对准池堆，潜行右键切到团队参观模式。朋友可以看到功率和温度，按下急停也不会改变堆况。邀请他加入课题组后，把值班台交给他。存档里的旧设备保持公开。

**一边看读数，一边排故。** 准星对准储能架检查还剩多少电，移到区块锚查看它能否撑过无人值守的夜晚。想知道下一箱独居石该送去哪里？按 `]` 搜索机台、原料或产物，检查一批能耗与副产物，再把漏斗接到公开机台。

[**开设一间共享实验室 →**](docs/RELEASE-26.0.0.md)　·　[**给整合包改配方 →**](docs/RELEASE-26.0.0.md#整合包与数据包--pack-authors)

## 25.2.0 · 巡迹号与长夜值守

![驾驶员坐在巡迹号上，身后是双层圆顶和拱形入口](docs/images/traverse-rover.png)

**车里有两把椅子，木桶里有两块记录板。** 从 A 点出发，沿白色停车带开到 B 和 C。车停稳后，两个人都能测量。回到圆顶，把记录板交给终端，看看哪一站的读数最高。一个人也能跑完全程。

| ![两名玩家分坐驾驶席和观测席](docs/images/traverse-crew.png) | ![恶地里的双层圆顶、电源和三处停车带](docs/images/traverse-line.png) |
|:---|:---|
| **换人开车。** 空手点击上车，先上车的人驾驶。用移动键开车，跳跃键刹车，潜行下车。驾驶员离座后，搭档可以接手。 | **再留一晚。** 试着切断终端对外供电。屋里的灯会陆续熄灭，记录仪还能靠满电抽屉独立工作 50 个游戏日。 |

想直接试车？在有命令权限的世界里，找一片开阔平地。面向测线方向，前方留 45 格，左侧 16 格，右侧 6 格，圆顶上方留 9 格。

```mcfunction
/nucleolab demo lunar_outpost
```

生存自建从手札蓝图第 20–23 页开始。把[同位素工坊](docs/RELEASE-24.31.0.md)产出的密封电池装在车尾，给车头的储能抽屉慢慢回充。给[照明线路](docs/RELEASE-25.0.0.md)接上[孤网储能架](docs/RELEASE-25.1.0.md)，抽屉充好就能带上车。

[**勘测车配方与测点规则 →**](docs/RELEASE-25.2.0.md)　·　[**看两名玩家的实测结果 →**](docs/GALLERY.md#expedition)　·　[**从 24.5.0 升级**](docs/WHATS-NEW.md)

## 四个地方，四件能上手的事

<table>
<tr>
<td width="50%"><img src="docs/images/village-school.png" alt="圆顶学校内，导师站在黑板与云室旁"><br><b>01 / 村庄课堂</b><br>在盖革桌上先读本底，再空手蹲下右键。加上铅屏蔽后，计数变了多少？</td>
<td width="50%"><img src="docs/images/beamline.png" alt="玩家站在沿束流方向排列的磁铁旁"><br><b>02 / 光源线站</b><br>把受损的燃料组件送到 HEPS 检查。找到裂纹后，副手拿锆包壳，再操作一次就能修复。</td>
</tr>
<tr>
<td><img src="docs/images/flash-suite.png" alt="玩家身旁的青色环形 FLASH 机架与治疗床"><br><b>03 / 核医学中心</b><br>陪村民完成检查，读懂影像报告，再去机房核对设备状态。每位患者都有自己的随访记录。</td>
<td><img src="docs/images/fusion-gallery.png" alt="聚变园区里贯穿铜色弧形磁体的步廊"><br><b>04 / 聚变科学园</b><br>沿铜色拱廊走进圆厅。绕到 ITER 背面，登上五层检修廊，俯看整圈磁体。</td>
</tr>
</table>

[**看全部 30 张实机图 →**](docs/GALLERY.md)　从同一扇拱门看锅炉改造前后，站到 ITER 的检修层下比较人和磁体的高度。还可以对照[两种线圈与四件仪器](docs/GALLERY.md#instruments)。

## 第一次进世界

1. **装好模组。** 安装 [NeoForge](https://neoforged.net/)，把所选版本的 JAR 放进实例的 `mods/`。联机时，客户端与服务端使用相同版本。无需其他前置模组。
2. **找玻璃圆顶。** 新生成的村庄有机会出现科学学校。空手右键青色制服的导师，领取手札和检测仪。[完成第一堂课 →](docs/RELEASE-24.0.0.md)
3. **没遇见学校也能先找矿。** 铜锭、紫水晶碎片、指南针、红石粉各一份，合成便携 γ 能谱寻矿仪。主手拿稳，沿计数升高的方向走，再用钻机看矿层深度。[从矿脉到电网 →](docs/RELEASE-24.3.0.md)

> **老玩家升级**　先备份存档，再替换旧 JAR。原有建筑保留布局。想看新版展厅，请另找空地。**新放置的普通火把**在生存模式下默认燃烧 12,000 刻（正常速度约 10 分钟），并计入模拟排放。原来放好的火把不受影响。服务器可用 [`finiteTorches = false`](docs/RELEASE-25.0.0.md) 关闭后续转换。

## 第一座电站，先给谁供电？

| 还在烧煤 | 接入电网以后 |
|:---:|:---:|
| ![从拱门看向冒烟的燃煤锅炉](docs/images/boiler.png) | ![从同一扇拱门看向接入电网的供热设备](docs/images/district-heat.png) |

1. **留下改造前的读数。** 用碳足迹检测仪右键扫描锅炉，走出门，对着空气右键记下区块的 PM2.5。等村庄改用电网供暖后，回到同一个位置再测。
2. **接管锅炉。** 照手札搭好池堆、换热器和汽轮机。在锅炉旁放配电站，拿检测仪蹲下右键汽轮机，再右键配电站。等它蓄上电，空手右键接管锅炉。留意村民的反应。
3. **给下一台机器留够电。** 供暖每秒消耗 120 FE。把余电送进感应炉熔矿，或接上空气碳捕集塔，把捕集的碳变成能盖房子的碳酸盐方块。如果锅炉又冒烟了，先查配电站还有多少电。

[接线距离、供电方式与课堂奖励 →](docs/RELEASE-24.0.0.md)

## 带上朋友，挑一项任务

**给矿井留一盏灯。** 一个木炭加一根线能做四份灯芯，等火把熄灭再换。想一直照亮井口，就在汽轮机旁安装照明配电箱，沿线管挂一盏工作灯。加装孤网逆变器和储能架后，让搭档在逆变器上断开主线，看看哪条支路还能用抽屉供电。[灯具配方](docs/RELEASE-25.0.0.md) · [分级备电](docs/RELEASE-25.1.0.md)

**开一只古匣。** 去高地观测亭或深洞里的奥克洛遗迹找封闭古匣。带到中子照相室或 HEPS 任一线站，第一次定位暗锁，再拿着已定位的古匣操作一次。里面有蓝图、稀有元素核心和两颗钻石。一路找到的损坏监测仪也值得带回去，中子照相室能修好它。[野外发现与探伤 →](docs/RELEASE-24.3.0.md)

**接一趟校医委托。** 在学校黑板上查坐标，拿着监测仪右键选中村民。过河和上楼时别甩开患者，检查时要让他留在你身边 12 格内。拿到影像报告后，右键翻开诊断书，按游戏中的提示选择下一间机房。[从会诊到随访 →](docs/RELEASE-24.2.0.md)

**两人抢修一座停机的电站。** 一人留在控制台，读出缺件名称和世界坐标。另一人带着备件沿检修廊找位置。如果面板提示区块未加载，先让同伴走近机组。补齐后检查是否需要复位，再启动，分头盯住转速和发电量。[14 种堆型与控制台操作 →](docs/RELEASE-23.12.0.md)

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
| 在主世界串起 24 个阶段、128 项引导实验 | [生存路线](docs/RELEASE-24.4.0.md) · [核医学](docs/RELEASE-24.2.0.md) · [新版设施与配方](docs/WHATS-NEW.md) · [历史手册](docs/ARCHIVE.md) |
| 参观 23 个园区，搭建 42 套大型装置蓝图 | [园区导览](docs/RELEASE-23.15.0.md) · [反应堆](docs/RELEASE-23.12.0.md) · [聚变大厅](docs/RELEASE-24.1.0.md) |
| 查 80 种核素背后的模型、单位和简化条件 | [物理说明](docs/PHYSICS.md) · [纯 Java 内核](src/main/java/com/nucleolab/physics) |
| 提交问题或参与开发 | [反馈问题](https://github.com/EpochVolatile/NucleoLab/issues) · [构建指南](docs/DEVELOPMENT.md) · [开发记录](PROGRESS.md) |

Create、AE2 和 Tinkers’ Construct 提供可选配方联动。游戏中的测量、医疗与工程参数经过教学简化，仅用于游戏。

<sub>代码、美术与文案有生成式 AI 参与。<a href="docs/images/nucleolab.png">像素图标</a>与封面为插画，图册使用游戏原始截图，部分画面启用了光影。NucleoLab 以 <a href="LICENSE">MIT</a> 许可发布，与 Mojang 或 Microsoft 无隶属关系。</sub>
