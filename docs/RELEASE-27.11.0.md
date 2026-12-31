# 27.11.0 · 跨维度测井与设备菜单 / Survey bounds and menu lifetime

A log belongs to one operator, one level and one rig. Climate controls also check the viewer, and a dead or removed player loses access to shared machine menus.

## 专服回归

* 在主世界、下界、末地逐层比较钻孔读数，包含主世界 −60 和 315、下界 128 与维度上限、末地 0。核对矿点范围、读数有限性和底层方块未改变。另一项用例验证同坐标换机、远离、换人和死亡。
* journey11b.log 记录建造师、巡迹号、澄海号经原版传送接口进入下界、末地并返回主世界的 9 次迁移。每次都检查原维度查无该 UUID，目标维度可按原 UUID 找到实体。委派板和建造师主管关联均保留。初次尝试在目标区块尚未可用时立即按 UUID 读取失败。复测先加载目标区块，不能据此推断尚未加载的目标也能立即查询。
* 工单进行到 15/30 时，建造师死亡。原主管取消并重派成功。用活塞推动料箱，料箱和炮仍在原位。随后 TNT 摧毁炮和箱，工地仍有 15 块已付面板。掉落实体清单见日志。
* 同轮覆盖原有双座乘员、下车避开传送门、漏斗输入限制、展柜锁、反应堆菜单、活塞及水流回归。

## 尚未实测

实体分开传送，没有实走三种传送门或验证满载跨界。未覆盖所有随身物品的死亡回档、僵尸化及治愈、导师与校医搬迁、漏斗矿车、雷击及所有票据回收场景。极限坐标测试集中在测井与找矿，没有逐一架设整座空间站、线路和每一种设备。菜单检查覆盖上述具体入口。

岩层柱按当前维度的建造高度取样。超出测井列的读数回退为岩石，超出世界的矿点查询返回空。测井结果是打开界面时的快照。重建同坐标钻机须重新打开菜单。

Logging samples the build range of the current dimension. A new rig at the same coordinates requires a new snapshot. Reading a column never extracts ore.
