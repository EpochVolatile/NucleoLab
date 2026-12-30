# 27.8.0 · 看清仪表 / Clear instruments

## 在工地上

* 打开手札后，进度通知暂停计时，合上手札再看。配方、系统提示和其他模组自定义的通知仍由各自处理。小窗口先给堆型与探测器图谱留足高度。探测器按实际列表计数，应用实例随语言切换。
* 手持盖革计数器对准仪器时，若首领血条已将遥测卡推低，投影进度会移向有空位的一侧。特别拥挤时优先显示进度和当前定位信息。核电控制室的辐射监测读数以 µSv/h 显示。空槽的区域监测仪只显示现场读数，装入探头后再判断是否超出耐受范围。
* 应急演练台的高级操纵员执照从左下方领取。物品仍是原输出槽中的同一枚徽章。紧凑按钮保留方向和数值，鼠标移入可查长标题。
* 远端塔架负责绘制的导线按跨度范围判断可见性。仍需客户端收到至少一端的数据。投影只剔除完整实心方块中不可见的面，切层后保留切面。投影不写入世界。晶体长到一半时不会每六分钟跳转一次。施工炮保留每次铆接的音量和音高变化。

## 空间站帧率排查

如果打开和关闭光影都接近 64 FPS，请先记下帧率上限与垂直同步选项。保持相同镜头，短时取消限帧并关闭垂直同步做对照，然后恢复习惯的设置。高帧率会增加耗电。若只有打开光影或靠近空间站才明显变慢，可先降低光影档位，再试投影距离与动态细节。

在本机使用原版 27.3.0 模组、1440×900、相同站外镜头与 80 FPS 上限。仅让独立测试进程忽略高精度计时请求，光影开、关、开三次得到 64.15、64.16、64.10 FPS。此时请求等待 1 ms 的实测中位数为 15.56 ms。解除限帧、关闭垂直同步后，前两段分别为 85.62 和 1020.53 FPS。此实验复现了历史记录的特征。旧记录没有保留当时的系统计时策略，不能反推是哪一个外部事件触发了它。测试所用的 [Windows 进程计时策略](https://learn.microsoft.com/en-us/windows/win32/api/processthreadsapi/nf-processthreadsapi-setprocessinformation) 仅在观察程序中设置。发行版不改变系统计时、玩家的限帧设置或音频设备。

## English

Advancement banners resume when you close a lab screen. Short windows fit both columns of the detector and reactor atlases. The projection panel moves out of the telemetry card's way when boss bars push it down. The emergency drill badge is now at the lower left. Its inventory index is unchanged. The area monitor displays probe status only while a probe is installed.

Transmission lines use the span bounds for distance checks. The hologram skips hidden faces of solid cubes and restores exposed cut surfaces when slicing. The orbiting crystal keeps turning through the six-minute mark. Construction sounds retain the original pitch variation and source gain.

If the station holds near 64 FPS with shaders both on and off, compare one fixed viewpoint briefly without the frame limit or vertical sync. Restore your usual settings afterwards. Coarse timer waits can reproduce this pattern even in a lightly loaded scene. If only the close-up with shaders is slow, try a lighter shader preset. These results apply to one test machine.

## 兼容性

本次调整涉及客户端绘制、本地化与演练台菜单位置。保留原有注册名、配方、物品栏序号、NBT、团队记录和网络字段。可用 `python tools/ui_pixels.py draw-zh.tsv draw-en.tsv` 复查验收包中菜单的文字与控件边界。工具输出的是供复核的候选项。中文与英文对照、驱动源码、计时和混音数据见独立验收包。
