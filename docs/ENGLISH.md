[← 中文首页](../README.md)

![NucleoLab — First Light](images/first-light.svg)

# NucleoLab

<a href="images/nucleolab.png"><img align="left" width="80" height="80" src="images/nucleolab.png" alt="NucleoLab · First Light pixel icon"></a>

**Trace a particle. Power a village. Walk the beamline.**<br>
A nuclear science and engineering mod for Minecraft.

<br clear="left">

Smoke still curls out of the village boiler. Power your workshop with a teaching pool reactor, then run a line from the power station outside town to take over district heating.

Start from scratch in the Overworld. Follow the notebook through **128 experiments**, from a village classroom to a fusion hall. Prefer to explore? Follow a rising gamma signal into the hills, log the layers beneath your feet and turn your first haul into electricity.

**[Download 27.20.0 for NeoForge](https://github.com/EpochVolatile/NucleoLab/releases/download/v27.20.0/nucleolab-27.20.0.jar)** · [Release notes](https://github.com/EpochVolatile/NucleoLab/releases) · [Issues](https://github.com/EpochVolatile/NucleoLab/issues)

## 27.20.0 · Know When to Stop, Who Moved the Lead & Full QA Overhaul

![The orbital station above a bank of clouds at sunset](images/dusk-27.png)

- **Fusion Hall Challenge — *Know When to Stop* (WEST 2,322 s)**: Inspired by CEA WEST's 2026-12-10 2,322-second deuterium plasma record terminated deliberately as active cooling neared its limit. Open **`WEST 60s`** from any Fusion Facility or Tokamak console (or run `/nucleolab west`) for a 60-second solo/co-op run (Watch Pulse vs. Watch Cooling, shared Stop key, thermal-trip warning replay, and a post-run dual-curve comparison showing why **long steady pulse ≠ net electricity**).
- **Geiger Desk Fix + *Who Moved the Lead?* Challenge**: Decoupled live measurement readout/buttons from permanent credits (0/510 mismatches, standby on reopen) and added a solo/co-op control-variable mystery challenge: reading drops to 7 under a shroud — use your single clear-slot retest to tell Lead Shielding from a Lowered Source.
- **All 11 QA Findings Resolved**: Fixed all 9 Quest Book experiment ID links, prevented unplaced-item handoff reward farming, synced dynamic visible-row Recipe Book pagination & search button states, rendered multi-output recipes with target highlight (e.g., *Molecular Movie*), credited powered Rover coasting distance, pre-settled read-only Outpost simulated FE, hardened `Locale.ROOT` quiz keys, updated exp 80 totals dynamically, and made Quest & Recipe screens responsive across all 38,841 viewports from `320×240` to `640×360`.
- **130-Question Quiz Rebalanced**: Removed length-leaking hints from all 130 bilingual questions (keeping rich explanations in post-answer feedback), slashing blind longest-choice accuracy from **92%–93%** down to **16%–35%**.

[In-game gallery](GALLERY.md#field-trip) · [Readability and save upgrades](RELEASE-27.14.0.md) · [Blueprints and audio](RELEASE-27.13.0.md) · [Long runs and data recovery](RELEASE-27.12.0.md) · [Version history](../PROGRESS.md)

This page describes the 27.20.0 release. Back up your world before updating, then match the mod version on the server and all clients (Minecraft 1.21.1, NeoForge 21.1.215, Java 21).

## 27.19.0 · Guided Quest Book, Station GUIs & Worldgen Polish

- **Quest Book & Built-in Recipe Browser**: New worlds automatically grant the **NucleoLab Quest Book** (**J** or `/nucleolab quests`) featuring **7 chapters and 28 connected quests** with milestone rewards and recipe jumps. Press **R** anytime for the zero-dependency 3×3 Crafting & Process Recipe browser, or pair with official **JEI** (`19.27.0.340` for NeoForge 1.21.1).
- **Zero-Ghosting Models & Smooth Vehicle Steering**: Voxel deduplication and coplanar face anti-Z-fighting remove visual ghosting across 3D instruments (including the FLASH therapy suite). Pathfinder rovers and R/V Sounder icebreakers now use 20 Hz floating-point heading sync and per-frame camera interpolation for buttery-smooth turns.
- **Interactive GUIs Everywhere**: Village mentors, school lecterns, cloud labs, Geiger desks, Q&A boards, carbon analyzers, and 15+ industrial and clinical stations now open clean interactive panels with live meters and action buttons instead of flooding chat.
- **Worldgen & Survival Pacing**: Surface atmospheric/muon domes now use spaced 16×16-chunk regional anchors; school lecterns gently keep mentors and clinic doctors nearby; spawn bonus, village, and dungeon/temple/mineshaft chests now include starter NucleoLab gear and ores; default `carbonRate` is lowered to `0.25` with 5× slower passive village boiler emissions.

## 27.14.0 · Read a plan against snow or lava

Browse **243 plans** in the field notebook. Project a teaching pool reactor, then put a stone block in the front row. A red frame marks the mistake. The gold frame shows where to place the next part. Open the list to compare your inventory with the remaining bill.

Look at a sample analyzer to see its readings and your access level. A linked instrument uses the permissions of its controller. After a teammate replaces a logging rig, reopen the log to take a fresh reading. A new apprentice works a little faster at starter power, at the same 32 FE per panel.

### From fieldwork to the grid · 27.5–27.8

Craft a notebook with charcoal, switch the compass between seven deposits and take a calibrated probe underground. Aim at a machine and press **]** for operating notes. At the power station, link the transformer to a pair of pylons and carry electricity to the village. For wiring and instrument details, see the [grid notes](RELEASE-27.6.0.md) and [field instruments](RELEASE-27.7.0.md).

## 27.4.0 · One laboratory

Share a field notebook with your team. One student can test wood, another glass and a third lead. The three observations complete a single shielding experiment. Hover over the notebook heading to see who worked on the experiments, treated patients or commissioned a project.

A cold village needs a working power station. While the crew raises the pylons, check the school clinic for overdue consultations. When you return, mount a measured particle and a track at the museum to shorten your next neutron imaging run.

[Team play, commissioning, calibration and server options](RELEASE-27.4.0.md#english)

## 27.3.0 · Asteria · a laboratory above the clouds

**Bring a new detector home from an observing run.** Watch the two broad gamma bands under the cupola. Pick an incoming positron candidate from a separate cosmic-ray event. Take the vibration-isolation plans to your germanium lab or install the original sky chart on a museum wall. Visitors can replay the original, inspect the six count channels and scrub the light curve.

1. Select **Asteria** in the notebook. Commission a level 3 chief engineer and reserve a site 77 blocks wide, 18 high and 73 long. Put the bridge at Y ≥ 180 in the Overworld, or clear of the vertical axis of the exit fountain in the End. Operators can preview the site with `/nucleolab scale orbital_station size`.
2. Follow the spine 26 blocks from the berth. Right-click the bridge with a reserve drawer, a carbide fuel element and a liquid xenon bottle in turn. Feed an archive slide and an amethyst shard, then open the panel empty-handed and choose **Run**. Compare track direction, signed rigidity, shower and transition radiation. Collect a sky chart and two isolation plans.
3. Grow crystals between ion burns. The raw NaI(Tl) travels inside a dry ampoule. Fit a window seal in the glovebox promptly after polishing. The flight Ge head fits the existing cold Dewar, so you can compare widths at 662 keV in the same instrument.
4. Park a refitted rover between the side couplers. Either authorised rider can use a coupler empty-handed. Before restarting a damaged station, follow the bridge to the reported cell, restore the indicated orientation and clear both radiator faces.

[Commissioning, recipes and recovery](RELEASE-27.3.0.md) · [Thermal control, propulsion and observations](PHYSICS.md)

## 27.2.0 · Inside the pulse

**Take opposite ends of a single exposure.** Tune the beam at the aisle console while a second player watches the pump and detector in the dome. Use the film to step through delays with the arrow keys. Compare the lattice of a tape coupon with a vacancy in cladding, then mount an original in the museum.

- Open the notebook and select **SHINE**. Reserve 33 blocks across, 18 high and 137 along the beam. Assign a level 3 chief engineer to the cannon. The console is 54 blocks in and four to the right. For an operator preview, run `/nucleolab scale xfel_facility size`.
- At the GMP bench, hold archive glass in the main hand and either a reference apple or a current clinical report in the other. Insert the microcrystal at the beam console, open it empty-handed and select the preset. Allow 38,400 FE for a first exposure including cooldown.
- Feed one of the three maps into the pharmacy before a compatible batch. Other exposures qualify upgraded cladding and REBCO tape for a stopped teaching pool reactor or an idle high-field HTS fusion plant.

[Operators’ guide and presets](RELEASE-27.2.0.md) · [Science and scaling](PHYSICS.md)

## 27.1.0 · A hall of discovery

Two operators can practise at the same working plant and compare their pressure traces. Power still reaches the village. A better recovery earns the difference in research credits. Each of the five scenarios has one S medal per player.

Mount a bubble-chamber print on the wall or put a medal in the centre of the rotunda. Look up to see it enlarged inside three moving arcs. With visitor access enabled, friends can read the label, the collector’s name and the recorded measurements while your team keeps custody of the original.

[Start a drill, collect 25 subjects and build the orbital projector](RELEASE-27.1.0.md#field-notes)

## 27.0.0 · The construction crew

Recruit a villager at a drafting table, pin a plan and put a powered blueprint cannon next to a stocked site chest. Watch the head turn and follow the gold pulse to each new section. An occupied block or an unloaded chunk pauses the job and gives you a location to check.

Start with a hand-built pool reactor. Finish a separation tower and a PGNA sorter safely to qualify for the vehicle assembly dock. Take the engineer to the next site in the rover or aboard Sounder. A medical alert sends you back to the school noticeboard. Once your colleague recovers, bring them back to finish the work.

[Working with 229 drawings, service records and old saves](RELEASE-27.0.0.md)

## 26.6.0 · Sounder and the deep-sea observatory

Launch the two-seat **R/V Sounder** in a frozen ocean. Put one player at the helm and one on the sounder. Stop in at least 16 blocks of water, lower three battery-powered optical strings and return above a cyan marker with paper to recover a coincidence record.

- **Under way** · A compact naval fuel column charges a removable energy drawer. Jump brakes. Sprint with Forward opens eligible single-layer floes.
- **On station** · Hold the sounder to check depth and illuminate the water. The north-up plot shows the bow in white and range rings at 4 and 14 blocks. Compare the muon background index at two depths.
- **Back ashore** · Feed seawater and nodules into a separation tower for the scintillator, nuclear medicine and fusion routes. The 6.8-block launch fits two players. The array, depth scale and power supply are classroom models.

[Play guide and upgrade notes](RELEASE-26.6.0.md)

## 26.5.0 · Inside a running plant

Listen to a turbine spin up and follow the line to the transformer. Look up through the cooling tower’s rain deck. Cut power to an exhaust fan and follow the copper tip as the rotor slows. From the collider gallery, try to tell a diphoton event from a muon pair or a spray of jets before the display fades. Each player can adjust motion and the mix independently.

[Play guide and upgrade notes](RELEASE-26.5.0.md)

## 26.4.0 · Pathfinder among the islands

Park Pathfinder on the yellow pad inside the copper arch. Fit a core arm, protect both riders in the Nether and use ion assist to cross short gaps in the End. Send a reading back to the dock from the field. Mount both finds beside a HEPS station and watch the same core scan drop from **160 to 120 FE**.

- Select **3D Plans → Campus → Extreme outpost** in the notebook. Build the 449 cells layer by layer. Check the dock for missing parts and try covering the two-sided radiator panels.
- Existing rovers accept the same four attachments. Both riders dismount for service. In the field the driver stops to drill while either seat can log a reading.
- With permission, try `/nucleolab demo extreme_outpost` in a test world. Take the modules and both empty mounts from the supply barrel before visiting the console.

[Play guide and upgrade notes](RELEASE-26.4.0.md)

## 26.3.0 · Field Notes 2.0 · Draw on the ground

Combine a book and blue dye. Choose **3D Plans → Teaching pool**, then use the field guide on the ground. Press `Page Up` to lay the nine floor grids. Advance to the core and watch the blue ghosts clear as you build. Red marks a mismatch. Press `J` for the coordinates, materials left to place and stock on hand.

Choose among 206 drawings, including 14 power plant designs, 11 fusion halls, 42 large halls with classroom variants, 83 machines, starter projects and campus modules. `V` rotates, `Home` reveals the whole drawing and `End` clears it.

[Play guide and upgrade notes](RELEASE-26.3.0.md)

## 26.2.0 · When the lamps come on

Start at the boiler outside the school. Bring power down from the transmission line, switch on district heat, wire a work light and arrange a clinic visit or a powered exhaust. Give the smoke time to clear. Craft **Community plans** with a book, paper, copper and cyan dye. Get the plans endorsed at the science lectern to reveal street wiring and the memorial assembly.

- **Zero-carbon village** powers opal street lights. Lay the lines below the path and use a flush cover at each riser.
- **Science Town** opens research trades with the teacher and physician. Build a three-ring memorial, then dispatch water from a full desalination plant to irrigate the farms. Old villages upgrade in place. The school evaluates what you have built.

[Play guide and upgrade notes](RELEASE-26.2.0.md)

## 26.1.0 · Across the valley

Build your power station outside town. Connect two masts with a conductor reel and feed a microgrid or a district heat substation. Surplus electricity heats the salt. Open the breaker and watch the amber tank run down while the lamps stay on.

Craft all five parts in survival or visit the two-span, 72-block `/nucleolab demo hv_corridor`. Sneak-use the step-up station with an empty hand to compare 10 kV with a 400 V bypass. Aim at the fins or insulators to read current, losses and deliveries.

[Play guide and upgrade notes](RELEASE-26.1.0.md)

## 26.0.1 · Handing over the lab

Flowing water leaves the top of a tall instrument intact. Fans remember the time they have already paid for. A read-only badge fits small displays, and the rover, radiation and inspection displays make room for notifications.

[Play guide and upgrade notes](RELEASE-26.0.1.md)

## 26.0.0 · The shared lab

**Let a visitor shadow your shift.** Sneak-use a facility card on the pool reactor. Visitors can watch temperature and power, even as the server blocks changes to the controls. Invite a friend to the team and hand over the next shift. Existing equipment starts in public mode.

**Follow a shipment from ore to product.** Press `]` to look up monazite. Check the batch cost and every output, then feed a public separation tower with a hopper. Aim at a storage rack to see how much energy remains, or at the grid anchor to check whether the lab can keep running.

[**Run a shared lab, configure anchors or edit a recipe →**](RELEASE-26.0.0.md)

## 25.2.0 · Traverse and the night shift

![A driver aboard Traverse with the arched entrance and two-storey dome behind the rover](images/traverse-rover.png)

**Two seats, two slates, three stops.** Take a slate from the barrel and record a reading at A. Follow the white parking strips to B and C. Both riders can sample the field while the rover is stationary. Bring the slates back to the dome and see which stop gave the highest reading. You can also do the entire trip solo.

| ![The driver and observer riding together](images/traverse-crew.png) | ![A dome, a power station and three parking strips in the badlands](images/traverse-line.png) |
|:---|:---|
| **Swap drivers.** Board empty-handed. The first rider steers. Use the movement keys to drive, jump to brake and sneak to get out. When the driver leaves, the observer can take over. | **Stay another night.** Turn off power export at the terminal. The lights go out as their prepaid time expires. A full drawer alone can keep the recorder running for 50 game days. |

To try the rover with command permissions, face a stretch of flat, open ground. Leave 45 blocks ahead, 16 to your left, 6 to your right and 9 blocks of vertical clearance.

```mcfunction
/nucleolab demo lunar_outpost
```

For a survival build, open blueprint pages 20–23 in the notebook. Fit a sealed cell from the [isotope workshop](RELEASE-24.31.0.md) at the rear to recharge the drawer up front. Connect the [lights](RELEASE-25.0.0.md) to an [island grid](RELEASE-25.1.0.md) and take a charged drawer from its storage rack when you leave.

[**Rover recipes and survey rules →**](RELEASE-25.2.0.md) · [**Compare two players’ results →**](GALLERY.md#expedition) · [**Upgrading from 24.5.0**](WHATS-NEW.md)

## Install

Use Minecraft Java **1.21.1**, [NeoForge **21.1.215**](https://neoforged.net/) and **Java 21**. Put the JAR for your chosen release in your instance’s `mods/` folder. Use the same version on clients and servers. Create, AE2 and Tinkers’ Construct are optional. Both English and Simplified Chinese are built in.

Back up existing worlds before replacing the old JAR. Existing builds keep their layouts. Use a new site for the redesigned halls. **New ordinary torches placed in survival** burn for 12,000 ticks by default (about 10 minutes at normal speed) and count towards simulated emissions. Torches already in place are unaffected. Server owners can set [`finiteTorches = false`](RELEASE-25.0.0.md) to leave future placements unchanged.

## Your first expedition

| [Village school](RELEASE-24.0.0.md) | [Beamline](RELEASE-24.3.0.md#english-walkthrough) |
|:---|:---|
| ![A teacher and a cloud chamber](images/village-school.png) | ![A player beside the magnets](images/beamline.png) |
| Look for a glazed dome in newly generated villages. Talk to the teacher empty-handed to get your notebook and meter. | Scan a damaged fuel assembly at HEPS. Once the crack is mapped, use the assembly again with zirconium cladding in your off hand to repair it. |
| [Nuclear medicine](RELEASE-24.2.0.md#english-walkthrough) | [Fusion park](RELEASE-24.1.0.md) |
| ![The FLASH treatment gantry](images/flash-suite.png) | ![Copper arches along the gallery](images/fusion-gallery.png) |
| Escort a villager to the clinic. Read the scan report and check the treatment room before starting the next step. | Walk through the copper arches and climb the stairs behind ITER to reach its five service levels. |

[**See all 30 in-game captures →**](GALLERY.md) Compare the boiler room before and after electrification, stand under ITER’s plasma ring and [compare two coils and four instruments](GALLERY.md#instruments).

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

**Keep the mine lit.** One charcoal and one string make four wicks. Relight a spent torch, then try a longer shift. Place a lighting panel next to the turbine and hang a task light under a conduit. Add the island inverter and rack, then ask a friend to disconnect the main supply at the inverter. Which circuit stays on using the storage drawers? [Lamp recipes](RELEASE-25.0.0.md) · [Backup priorities](RELEASE-25.1.0.md)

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

[Build locally](DEVELOPMENT.md) · [Java physics](../src/main/java/com/nucleolab/physics) · [New facilities and recipes](WHATS-NEW.md) · [Historical guide](ARCHIVE.md) · [MIT](../LICENSE)

An independent Minecraft mod. Unaffiliated with Mojang or Microsoft.
