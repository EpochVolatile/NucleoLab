# 26.5.0 · 听一座电厂 / Inside a running plant

## 五分钟的参观路线

1. **从排氡风机开始。** 看铜色的叶尖。接通红石，观察风机加速。断开红石后，风机仍可用 10 FE 运转 20 刻，耗尽才停。旁边的离心机需要原料、电力和可用的输出位置。只有加工实际推进，驱动头才会转。
2. **沿着电走。** 跟着汽轮机转子找到发电端。走到升压站旁，听工频声出现的时刻。走进塔底，抬头看雨帘与辅助扇，再从高处观察排热形成的白雾。普通自然通风塔可以靠浮力运转。这里把两种通风方式放在一起演示。
3. **回到实验室。** 给云室降温并放入样品。看新事件从窗面抬起。到气泡室切换四种事例，再试回放。洋葱探测器看台可以分辨金色光子方向引线、两支弯曲的 μ 子径迹和成簇的喷注。每次成功事件显示约五秒。关掉投影不会改动仪器的记录。
4. **听三个瞬间。** 手持盖革计数器逐步远离校准源，留意计数的随机空隙。托卡马克点火听短促的低频扫音。开动巡迹号，行驶后按跳跃键制动。停车后一直踩着刹车不会反复触发刹车音。

有指令权限的测试世界可用 `/nucleolab demo magnox_plant`、`/nucleolab demo hv_corridor`、`/nucleolab scale onion_collider`、`/nucleolab scale bubble_chamber` 和 `/nucleolab demo tokamak`。生存存档沿用原机器、图纸和操作。旧档建议先备份，再同步升级客户端与服务端。保留原音效 ID，使用替换包的玩家可以暂时关闭资源包对照原声。

## A short tour

Start with the copper tip of the exhaust impeller. A redstone signal runs it directly. Disconnect the signal and it can run for 20 ticks per 10 FE until the buffer runs dry. The centrifuge head needs actual processing work, including output space. Walk from a running turbine to a live transformer and listen for the handover. Look up from the rain deck. This teaching tower adds mechanical assistance to the familiar natural-draft silhouette.

Cool a cloud chamber and supply a sample. Compare the lifted traces with the surface tracks. Trigger four bubble events and replay a record. Watch the collider from the public gallery. Gold dashes point to photon clusters, two bent paths suggest a muon pair, and clustered sprays mark a jet event. Events fade after about five seconds. Turning off the display leaves the measurement intact.

Hold a Geiger counter and walk away from a calibration source. Listen for the random gaps. Start a tokamak, then ride the rover and press Jump to brake after moving. Holding the brake at rest does not retrigger the latch. The commands above are optional test scenes. Keep your existing builds. Back up the save and update both sides. Disable resource pack overrides to compare the original mix.

## 本机设置 / Per-client controls

在 `config/nucleolab-client.toml` 调整。音量范围 0–1。Each switch affects this client only. Gains range from zero to one.

| 功能 / Source | 开关 / Switch | 音量或范围 / Gain or range |
| --- | --- | --- |
| 设备总音量 / Machinery master | 设为零静音 / Zero mutes | `facilityVolume` 0.35 |
| 盖革 / Counter | `geigerEnabled` | `geigerVolume` 0.20 |
| 汽轮机 / Shaft | `turbineEnabled` | `turbineVolume` 0.86 |
| 点火 / Ignition | `tokamakEnabled` | `tokamakVolume` 0.92 |
| 电机 / Drive | `roverMotorEnabled` | `roverMotorVolume` 1.00 |
| 制动 / Brake | `roverBrakeEnabled` | `roverBrakeVolume` 0.82 |
| 升降压 / Transformer | `transformerEnabled` | `transformerVolume` 0.55 |
| 转动 / Rotation | `machineMotion` | `effectDistance` 8–96 |
| 三维径迹 / Event tracks | `eventHolograms` 与 / and `chamberEffects` | `effectDetail` 1–3 |
| 雾滴 / Mist | `ambientParticles` | 默认距离 40 格 / 40 blocks |

三维事件每帧共用几何预算，低于 36 FPS 降到低细节。16 格内的固定机组按距离选最近六个循环声源。盖革独立于设备总音量。The nearest six fixed loops share a 16-block listening radius. Below 36 FPS, the shared event and mist budgets switch to low detail. The counter has its own gain.

## 离线复现 / Reproduction

最终的 11 个单声道 Ogg Vorbis 文件随源码提供。运行游戏或 Gradle 不需要音频工具。维护者可在有 NumPy 和 SoundFile 0.13.1（libsndfile 1.2.2）的 Python 环境运行 `python tools/generate_sounds.py --compare --wav-dir build/wav`。从振荡器、包络和确定性噪声重制 44.1 kHz、16 位 PCM WAV 母带，再复核编码输出。Vorbis 是有损格式，16 位指 PCM 母带。

The eleven mono Vorbis assets ship with the tree. Gradle and the mod need no encoder. The optional command above regenerates 44.1 kHz PCM16 masters offline and compares encoded files with the supplied versions. See [模型说明 / Model notes](PHYSICS.md) for the difference between simulated measurements and display cues.
