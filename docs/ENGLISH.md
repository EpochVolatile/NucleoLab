[← 中文首页](../README.md)

![NucleoLab — First Light](images/first-light.svg)

# NucleoLab

<a href="images/nucleolab.png"><img align="left" width="80" height="80" src="images/nucleolab.png" alt="NucleoLab · First Light pixel icon"></a>

**Trace a particle. Power a village. Walk the beamline.**<br>
A nuclear science and engineering mod for Minecraft.

<br clear="left">

Smoke still curls out of the village boiler. Can you replace its coal supply with a pool reactor, a heat exchanger and a turbine?

Start from scratch in the Overworld. Follow the notebook through **128 experiments**, from a village classroom to a fusion hall. Prefer to explore? Follow a rising gamma signal into the hills, log the layers beneath your feet and turn your first haul into electricity.

**[Download 24.4.1 for NeoForge](https://github.com/EpochVolatile/NucleoLab/releases/download/v24.4.1/nucleolab-24.4.1.jar)** · [Release notes](https://github.com/EpochVolatile/NucleoLab/releases) · [Issues](https://github.com/EpochVolatile/NucleoLab/issues)

## Install

Use Minecraft Java **1.21.1**, [NeoForge **21.1.215**](https://neoforged.net/) and **Java 21**. Put the JAR in your instance’s `mods/` folder. Use the same version on clients and servers. Create, AE2 and Tinkers’ Construct are optional. Both English and Simplified Chinese are built in.

Back up existing worlds before replacing the old JAR. [24.4.1](RELEASE-24.4.1.md) fixes placement above 13 tall machines and click-through on four of them. Existing blocks above a machine stay in place. Clear the obstruction and the upper section returns automatically.

## Your first expedition

| [Village school](RELEASE-24.0.0.md) | [Beamline](RELEASE-24.3.0.md#english-walkthrough) |
|:---|:---|
| ![A teacher and a cloud chamber](images/village-school.png) | ![A player beside the magnets](images/beamline.png) |
| Look for a glazed dome in newly generated villages. Talk to the teacher empty-handed to get your notebook and meter. | Scan a damaged fuel assembly at HEPS. Once the crack is mapped, use the assembly again with zirconium cladding in your off hand to repair it. |
| [Nuclear medicine](RELEASE-24.2.0.md#english-walkthrough) | [Fusion park](RELEASE-24.1.0.md) |
| ![The FLASH treatment gantry](images/flash-suite.png) | ![Copper arches along the gallery](images/fusion-gallery.png) |
| Escort a villager to the clinic. Read the scan report and check the treatment room before starting the next step. | Walk through the copper arches and climb the stairs behind ITER to reach its five service levels. |

[**See all 12 in-game captures →**](GALLERY.md) Compare the boiler room before and after electrification, then stand under ITER’s plasma ring.

No school nearby? Craft a portable gamma spectrometer with one copper ingot, an amethyst shard, a compass and redstone dust. Hold it in your main hand and follow the stronger signal. A logging rig will show you how far down to dig.

## What will you power first?

| Coal heat | District heat |
|:---:|:---:|
| ![Smoke in the boiler room](images/boiler.png) | ![The same doorway after switching to grid heat](images/district-heat.png) |

1. **Take a reading.** Right-click the boiler with the carbon footprint meter. Step outside and use it in the air to check local PM2.5. Come back to the same spot after the switch and compare.
2. **Connect the village.** Follow the notebook to build a pool reactor, heat exchanger and turbine. Place a substation beside the boiler. Sneak-right-click the turbine with the meter, then right-click the substation. Once it has charged, right-click it empty-handed. Watch the villagers.
3. **Spend the surplus.** Heating draws 120 FE per second. Run an induction furnace to smelt ore, or power a direct air capture tower to produce carbonate building blocks. If the boiler starts smoking again, check the substation’s reserves.

[Wiring, power sources and classroom rewards →](RELEASE-24.0.0.md)

## Pick a mission with friends

**Open a sealed case.** Look in a hilltop observatory or the underground Oklo ruins. Use the case at a neutron imaging chamber or either HEPS station to locate the lock. Use the marked case again to recover a blueprint, a rare element core and two diamonds. Bring broken monitors home, too. The neutron chamber can repair them. [Field guide →](RELEASE-24.3.0.md#english-walkthrough)

**Escort a patient.** Check the school blackboard for coordinates, then right-click a villager with the monitor. Leave a clear path across rivers and up stairs. Keep the villager within 12 blocks during the exam. Right-click the report to see which room to visit next. [Clinic walkthrough →](RELEASE-24.2.0.md#english-walkthrough)

**Restart a power plant.** One player reads the missing part and its coordinates from the console. The other takes a spare onto the service deck. If a chunk is unloaded, send your teammate closer to the machine. Once the part is back in place, clear any lockout, restart and compare turbine speed with electrical output. [Reactor controls →](RELEASE-23.12.0.md)

## Visit a large build

In a test world with building permissions, face a clear, loaded site. Run the first command to preview the footprint. The second builds the machine.

```mcfunction
/nucleolab scale iter_tokamak size
/nucleolab scale iter_tokamak
```

There are 42 monumental blueprints and [23 campuses](RELEASE-23.15.0.md). Check the [dimensions](RELEASE-24.1.0.md) before picking a site. The HEPS main ring alone spans roughly 433 blocks.

## Under the hood

The notebook covers 128 experiments across 24 stages. The [physics guide](PHYSICS.md) explains the models and their limits. Measurements, engineering and patient care are simplified for gameplay.

Generative AI assisted with code, art and writing. The icon and banner are illustrations. The gallery uses unedited game screenshots, some captured with shaders.

[Build locally](DEVELOPMENT.md) · [Java physics](../src/main/java/com/nucleolab/physics) · [Historical guide](ARCHIVE.md) · [MIT](../LICENSE)

An independent Minecraft mod. Unaffiliated with Mojang or Microsoft.
