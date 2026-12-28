[← 中文首页](../README.md)

![NucleoLab — First Light](images/first-light.svg)

<p align="center">
  Project lead and game design · <a href="https://github.com/EpochVolatile"><strong>EpochVolatile</strong></a>
 　×　AI development partner · <a href="#contributors"><strong>Codex</strong></a>
</p>

# NucleoLab

<a href="images/nucleolab.png"><img align="left" width="80" height="80" src="images/nucleolab.png" alt="NucleoLab · First Light pixel icon"></a>

**Trace a particle. Power a village. Walk the beamline.**<br>
A nuclear science and engineering mod for Minecraft.

<br clear="left">

Smoke still curls out of the village boiler. Can you replace its coal supply with a pool reactor, a heat exchanger and a turbine?

Start in the Overworld with a cloud chamber in a village school. Follow a rising gamma signal into the hills, log the layers beneath your feet and turn your first haul into electricity. Playing with friends? Keep one player at the controls while another walks the service decks to find a missing component. Repair it and restart the machine together.

**[Download 24.4.1 for NeoForge](https://github.com/EpochVolatile/NucleoLab/releases/download/v24.4.1/nucleolab-24.4.1.jar)** · [Release notes](https://github.com/EpochVolatile/NucleoLab/releases) · [Issues](https://github.com/EpochVolatile/NucleoLab/issues)

## Install

Use Minecraft Java **1.21.1**, [NeoForge **21.1.215**](https://neoforged.net/) and **Java 21**. Put the JAR in your instance’s `mods/` folder. Use the same version on clients and servers. Create, AE2 and Tinkers’ Construct are optional. Both English and Simplified Chinese are built in.

Back up existing worlds before replacing the old JAR. [24.4.1](RELEASE-24.4.1.md) fixes placement above 13 tall machines and click-through on four of them. Existing blocks above a machine stay in place. Clear the obstruction and the upper section returns automatically.

## Your first expedition

| [Village school](RELEASE-24.0.0.md) | [Beamline](RELEASE-24.3.0.md#english-walkthrough) |
|:---|:---|
| ![A teacher and a cloud chamber](images/village-school.png) | ![A player beside the magnets](images/beamline.png) |
| Look for a glazed dome in newly generated villages. Talk to the teacher empty-handed to get your notebook and meter. | Found a sealed case? Take a neutron image first, then inspect the scan at the HEPS diffraction station. |
| [Nuclear medicine](RELEASE-24.2.0.md#english-walkthrough) | [Fusion park](RELEASE-24.1.0.md) |
| ![The FLASH treatment gantry](images/flash-suite.png) | ![Copper arches along the gallery](images/fusion-gallery.png) |
| Escort a villager to the clinic. Read the scan report and check the treatment room before starting the next step. | Walk through the copper arches and climb the stairs behind ITER to reach its five service levels. |

[**See all 12 in-game captures →**](GALLERY.md) Compare the boiler room before and after electrification, then stand under ITER’s plasma ring.

No school nearby? Craft a portable gamma spectrometer with one copper ingot, an amethyst shard, a compass and redstone dust. Hold it in your main hand and follow the stronger signal. A logging rig will show you how far down to dig.

## Visit a large build

In a test world with building permissions, face a clear, loaded site. Run the first command to preview the footprint. The second builds the machine.

```mcfunction
/nucleolab scale iter_tokamak size
/nucleolab scale iter_tokamak
```

There are 42 monumental blueprints and [23 campuses](RELEASE-23.15.0.md). Check the [dimensions](RELEASE-24.1.0.md) before picking a site. The HEPS main ring alone spans roughly 433 blocks.

## Under the hood

The notebook covers 128 experiments across 24 stages. The [physics guide](PHYSICS.md) explains the models and their limits. Measurements, engineering and patient care are simplified for gameplay.

The icon and banner are illustrations. The gallery uses unedited game screenshots, some captured with shaders.

[Build locally](DEVELOPMENT.md) · [Java physics](../src/main/java/com/nucleolab/physics) · [Historical guide](ARCHIVE.md) · [MIT](../LICENSE)

## Contributors

| Credit | Contribution |
|:---|:---|
| [**EpochVolatile**](https://github.com/EpochVolatile) | Project lead, game design and art direction. Set the player as the reference for scale and pushed for facilities that players could enter, inspect and repair. |
| **Codex** · AI assistant by OpenAI | Helped implement multiblock controls, collision and interaction, wrote regression tests, checked existing worlds and contributed pixel art, bilingual documentation and release support. |

[View GitHub contribution history](https://github.com/EpochVolatile/NucleoLab/graphs/contributors)

An independent Minecraft mod. Unaffiliated with Mojang or Microsoft.
