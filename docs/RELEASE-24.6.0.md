# NucleoLab 24.6.0 · 从床边看机架 / Inside the scanner room

执行下表命令可在空地新建。核医学中心完整版也采用新图纸。原机房仍保留原址、库存和控制台，升级不会自动拆建。紧凑演示继续使用原方案。

Use the commands below on an open site. New full nuclear medicine centres include all four updated units. Existing rooms keep their original drawings and controls. Compact demos retain their original scale.

## 尺寸依据 / Scale references

1 格代表 1 m，1 像素代表 6.25 cm。床垫高约 81 cm，枕部略高。机身标称孔径按中心剖面计算，圆弧会出现像素台阶。设备外壳、支承、机房和控制台为教学设计。下表列出可核查的尺寸以及取整方法。

| 设备与命令 | 公开参考 | 游戏中的对应部分 |
| --- | --- | --- |
| MRI · `/nucleolab scale mri_3t_suite` | [MAGNETOM Vida](https://www.siemens-healthineers.com/en-us/magnetic-resonance-imaging/3t-mri-scanner/magnetom-vida) 孔径 70 cm，外罩总长 186 cm | 11 像素孔径约 69 cm，主筒长 30 像素约 188 cm。长筒、冷头、排放立管与铜屏蔽室。 |
| PET/CT · `/nucleolab scale pet_ct_suite` | [Biograph mCT](https://www.siemens-healthineers.com/cz/molecular-imaging/pet-ct/biograph-mct) 孔径 78 cm，隧道长 135 cm | 12 像素孔径 75 cm，隧道长 22 像素约 138 cm。前后分段，床板两挡相差 14 像素。 |
| SPECT · `/nucleolab scale spect_suite` | [Symbia Evo](https://www.siemens-healthineers.com/molecular-imaging/spect-ct-scanners/symbia-evo) 探测器有效视野 53.3 × 38.7 cm | 8 × 6 像素即 50 × 37.5 cm 的深色有效面。两个探头可在对置与正交布局之间切换。 |
| 质子治疗 · `/nucleolab scale proton_gantry` | [粒子治疗机架综述](https://pmc.ncbi.nlm.nih.gov/articles/PMC8885994/) 收录旋转直径 10.0 m、长度 6.9 m 的实例 | 保留名义直径 10 格、轴向 7 格的转鼓。外饰另计。上楼到治疗层，可见阶梯式喷嘴、两侧定位器和头托。 |

Manufacturer values refer to specific dimensions only. The field of view is smaller than the detector housing. The support frames, shielding, travel limits and floor heights are educational approximations. The proton nozzle is fixed. The lamps represent gantry angle. There is no continuous mechanical rotation.

## 建筑 / Field sites

| 命令 | 现场辨认 |
| --- | --- |
| `/nucleolab demo mine_lab` | 露天井架、提升轮和独立化验棚 / Headframe and assay shed |
| `/nucleolab demo imaging_lab` | 采样圆厅、铅玻璃与侧翼 / Sample rotunda and shielded wing |
| `/nucleolab demo repository` | 覆土地层、拱券、黏土床与监测井 / Cutaway berm and monitoring wells |
| `/nucleolab demo muon_dome` | 开口基座、三层探测平面与弧形支架 / Three tracking planes |
| `/nucleolab demo field_dome` | 低矮风障、光伏顶棚与风杯桅杆 / Weather mast and solar canopy |

## 换位与维修 / Operation

PET 与 SPECT 保留原控制台的切换按钮。换位前检查当前位置、目的格和实体碰撞。拆下的曲面件携带原分段与朝向，装回对应格后在控制台复位。旧品红与粉色基座沿用旧动作坐标。旧世界已有建筑保持原貌，想并排比较时可在新地块生成新版。

Use the existing selector for PET table travel and SPECT detector indexing. Keep the destination clear. Replace dropped sections at their original coordinates and reset the console. Existing rooms keep their old dimensions. Build on a separate plot to compare editions.
