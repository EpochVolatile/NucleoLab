# 23.2.0 · 碰撞与选取 / Contact and picking

Minecraft Java 1.21.1 · NeoForge 21.1.215 · Java 21

## 在实验室里操作

准星对准显示屏、机身或控制台后右键操作。103 种机器的选取框和碰撞箱都随模型变化。斜键盘用四分之一像素宽的条带近似。有方向的控制台会随朝向旋转。支撑面保留原有规则，避免旧存档中的拉杆和标牌脱落。

42 种完整 1:1 装置的固定金属件按每格 8 × 8 × 8 的网格计算接触范围。环心、开口和舱内通道保留空隙。曲面边缘有细小台阶。PET/CT 的床和底环为操作台让出空间，气泡室的观察环也已抬高。光束、粒子、读数和运动示意不阻挡玩家。

瞄准固定件时可看到局部轮廓。视线能直接到达的控制器或箱子优先响应。按住潜行可略过外壳选择后面的方块，实体墙壁仍会阻挡操作。关闭 `chamberEffects` 后近处的固定件仍会显示。外壳不提供额外材料、掉落或辐射屏蔽。

## 升级世界

联机时请同步更新客户端和服务端。保留原有方块 ID、方块状态、库存和成就。加载旧世界时根据已建结构重新计算碰撞，无需重建或转换存档。固定件只在空气格中生效，已摆放的方块优先。拆掉关键构件后，下一次结构刷新会移除对应外壳。若升级前玩家正站在原来的演示外壳内部，建议先移到装置旁的空地再退出旧版。

## Operating the equipment

Aim at the screen, chassis or console and right-click. All 103 workstations share model geometry with collision and picking. Sloped keyboards use quarter-pixel strips. Directional panels rotate with the block. Existing fixtures such as levers retain their supporting faces.

Fixed hardware on all 42 complete installations uses an 8 × 8 × 8 grid per block. Open sectors and bores retain their clearances. Curves have small steps. The PET/CT bed and lower ring and the bubble chamber viewing ring now clear the controls. Beams, labels, particles and animated demonstrations remain passable.

Directly visible consoles and inventories take priority. Sneak to aim past a fitting at another block. Solid walls still obstruct the ray. Disabling `chamberEffects` leaves nearby fixed hardware visible. Fittings add no shielding, drops or material counts.

## Upgrading a world

Update both client and server. Existing IDs, states, inventories and advancements are preserved. Contacts are reconstructed from loaded structures without save conversion. Existing blocks take priority over virtual fittings. Removing a required component clears the shell on the next structure refresh. If you are standing inside a decorative shell in the old version, step into open space before logging out to upgrade.
