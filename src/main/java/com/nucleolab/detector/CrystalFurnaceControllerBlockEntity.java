package com.nucleolab.detector;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.detector.CrystalGrowthSimulator;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.detector.GrowthRoute;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

import static com.nucleolab.detector.DetectorContent.*;

/**
 * Controls the 3x5x3 vertical Single-Crystal Growth Furnace.
 * Supports Bridgman-Stockbarger crucible lowering (NaI(Tl), CsI(Tl)) and high-temperature
 * Czochralski crystal pulling (BGO, LYSO(Ce); requires crystal_puller_head on top cap).
 */
public final class CrystalFurnaceControllerBlockEntity extends LabMachine {
    public static final int GROW_TICKS = 100;
    public static final int GROW_FE_PER_TICK = 40;
    public static final List<DetectorArchetype> TARGETS = List.of(
            DetectorArchetype.CSI_TL,
            DetectorArchetype.NAI_TL,
            DetectorArchetype.BGO,
            DetectorArchetype.LYSO_CE
    );
    public static final List<String> STATUS = List.of(
            "ready", "growing", "casing", "hollow", "cap", "unloaded",
            "need_puller", "need_raw", "output_full", "need_power"
    );

    private final FurnaceBattery battery = new FurnaceBattery();
    private final FluidTank inertGasTank = new FluidTank(4000, CrystalFurnaceControllerBlockEntity::isInertGasFluid);
    private CrystalFurnaceScanner.ScanResult scan = new CrystalFurnaceScanner.ScanResult(
            false, false, "casing", BlockPos.ZERO, BlockPos.ZERO);

    private int targetIndex = 1; // NaI(Tl) default
    private int gradientKPerCm = 16;
    private int speedDeciMmPerHour = 20; // 2.0 mm/h
    private int dopantPpm = 1000;
    private int meltTempC = 2010;
    private int rotationRpm = 18;
    private boolean annealEnabled = true;

    private boolean growing;
    private int progressTicks;
    private int lastFaultOrdinal;

    // Client-synced visual state
    private float visualProgress;
    private boolean visualGrowing;
    private boolean visualVessel;
    private boolean visualPuller;
    public boolean visualVessel(){return visualVessel;}
    public boolean visualPuller(){return visualPuller;}
    private boolean visualCzochralski;
    private int visualEmissionRgb = DetectorArchetype.NAI_TL.emissionRgb;

    CrystalFurnaceControllerBlockEntity(BlockPos pos, BlockState state) {
        super(FURNACE_ENTITY.get(), pos, state, FURNACE_MENU);
    }

    public Direction front() { return getBlockState().getValue(CrystalFurnaceControllerBlock.FACING); }
    public IEnergyStorage energy() { return battery; }
    public IFluidHandler gasTank() { return inertGasTank; }
    public DetectorArchetype target() { return TARGETS.get(Math.floorMod(targetIndex, TARGETS.size())); }
    public CrystalFurnaceScanner.ScanResult scanResult() { return scan; }
    public boolean isGrowing() { return growing; }
    public float visualProgress() { return visualProgress; }
    public boolean visualGrowing() { return visualGrowing; }
    public boolean visualCzochralski() { return visualCzochralski; }
    public int visualEmissionRgb() { return visualEmissionRgb; }

    public int comparatorLevel() {
        if (!scan.valid()) return 0;
        if (growing) return 1 + (progressTicks * 14 / GROW_TICKS);
        return stack(3).isEmpty() ? 1 : 15;
    }

    public CrystalFurnaceScanner.ScanResult inspect() {
        if (level instanceof ServerLevel server) {
            scan = CrystalFurnaceScanner.scan(server, worldPosition, front());
        }
        return scan;
    }

    public void configure(DetectorArchetype arch, int gradient, int deciSpeed, int ppm, int meltC, int rpm, boolean anneal) {
        int idx = TARGETS.indexOf(arch);
        if (idx >= 0) targetIndex = idx;
        gradientKPerCm = clamp(gradient, 4, 48);
        speedDeciMmPerHour = clamp(deciSpeed, 2, 80);
        dopantPpm = clamp(ppm, 0, 8000);
        meltTempC = clamp(meltC, 800, 2200);
        rotationRpm = clamp(rpm, 0, 50);
        annealEnabled = anneal;
        setChanged();
    }

    private void applyDefaultsForTarget(DetectorArchetype arch) {
        if (arch == DetectorArchetype.NAI_TL || arch == DetectorArchetype.CSI_TL) {
            gradientKPerCm = 16;
            speedDeciMmPerHour = 20;
            dopantPpm = 1000;
        } else if (arch == DetectorArchetype.BGO) {
            meltTempC = 1055;
            gradientKPerCm = 22;
            speedDeciMmPerHour = 16;
            dopantPpm = 0;
            rotationRpm = 18;
        } else {
            meltTempC = 2015;
            gradientKPerCm = 30;
            speedDeciMmPerHour = 14;
            dopantPpm = 1500;
            rotationRpm = 18;
        }
    }

    private boolean hasMatchingRawMaterial() {
        var arch = target();
        if (arch.route == GrowthRoute.BRIDGMAN) {
            return stack(0).is(PURIFIED_HALIDE_SALT.get());
        }
        return stack(0).is(RARE_EARTH_OXIDE.get());
    }

    private boolean hasMatchingDopantItem() {
        var arch = target();
        if (!arch.requiresDopant()) return true;
        return arch.route == GrowthRoute.BRIDGMAN
                ? stack(1).is(THALLIUM_DOPANT.get())
                : stack(1).is(CERIUM_DOPANT.get());
    }

    private boolean hasInertAtmosphere() {
        return stack(2).is(INERT_GAS_CYLINDER.get()) || inertGasTank.getFluidAmount() >= 500;
    }

    public boolean startGrowth() {
        var s = inspect();
        if (!s.valid() || growing) return false;
        var arch = target();
        if (arch.route == GrowthRoute.CZOCHRALSKI && !s.hasPullerHead()) return false;
        if (!hasMatchingRawMaterial() || !stack(3).isEmpty()) return false;
        if (battery.getEnergyStored() < GROW_FE_PER_TICK * 20) return false;
        growing = true;
        progressTicks = 0;
        syncVisuals();
        setChanged();
        return true;
    }

    private boolean firstStructureCheck = true;

    @Override protected void tick(ServerLevel level) {
        pullAdjacentPower(level);
        // An unfinished instrument may stand idle indefinitely. Manual inspection still refreshes immediately.
        if (firstStructureCheck || level.getGameTime() % 20 == 0) {
            firstStructureCheck = false;
            scan = CrystalFurnaceScanner.scan(level, worldPosition, front());
            if(!growing && (visualVessel!=scan.valid() || visualPuller!=scan.hasPullerHead()))syncVisuals();
        }
        if (growing) {
            if (!scan.valid() || !hasMatchingRawMaterial() || !stack(3).isEmpty()
                    || (target().route == GrowthRoute.CZOCHRALSKI && !scan.hasPullerHead())) {
                growing = false;
                progressTicks = 0;
                syncVisuals();
                setChanged();
                return;
            }
            if (battery.consume(GROW_FE_PER_TICK)) {
                progressTicks+=com.nucleolab.team.Collective.benefit(this,8)?2:1;
                if (progressTicks % 5 == 0) syncVisuals();
                if (progressTicks >= GROW_TICKS) {
                    finishGrowth(level);
                }
            }
        }
    }

    private void finishGrowth(ServerLevel level) {
        var arch = target();
        boolean inert = hasInertAtmosphere();
        double effectivePpm = hasMatchingDopantItem() ? dopantPpm : 0.0;
        CrystalGrowthSimulator.GrowthOutcome outcome = arch.route == GrowthRoute.BRIDGMAN
                ? CrystalGrowthSimulator.growBridgman(arch, gradientKPerCm, speedDeciMmPerHour / 10.0,
                        effectivePpm, inert, annealEnabled)
                : CrystalGrowthSimulator.growCzochralski(arch, meltTempC, gradientKPerCm,
                        speedDeciMmPerHour / 10.0, rotationRpm, effectivePpm, inert, annealEnabled);

        items.extractItem(0, 1, false);
        if (arch.requiresDopant() && hasMatchingDopantItem()) {
            items.extractItem(1, 1, false);
        }
        if (stack(2).is(INERT_GAS_CYLINDER.get())) {
            items.extractItem(2, 1, false);
        } else if (inertGasTank.getFluidAmount() >= 500) {
            inertGasTank.drain(500, IFluidHandler.FluidAction.EXECUTE);
        }

        var crystal = ScintillatorCrystalComponent.fromGrowth(outcome, level.getGameTime());
        items.setStackInSlot(3, ScintillatorIngotItem.of(crystal));
        lastFaultOrdinal = outcome.primaryFault().ordinal();
        growing = false;
        progressTicks = 0;
        syncVisuals();
        setChanged();
    }

    private void pullAdjacentPower(ServerLevel level) {
        int needed = battery.getMaxEnergyStored() - battery.getEnergyStored();
        if (needed <= 0) return;
        for (Direction d : Direction.values()) {
            BlockPos neighbor = worldPosition.relative(d);
            if (!level.isLoaded(neighbor)) continue;
            IEnergyStorage ext = level.getCapability(Capabilities.EnergyStorage.BLOCK, neighbor, d.getOpposite());
            if (ext != null && ext.canExtract()) {
                int pulled = ext.extractEnergy(Math.min(needed, 2000), false);
                if (pulled > 0) {
                    battery.receiveEnergy(pulled, false);
                    needed -= pulled;
                    if (needed <= 0) return;
                }
            }
        }
    }

    private String statusCode() {
        if (!scan.valid()) return scan.fault();
        if (growing) return "growing";
        var arch = target();
        if (arch.route == GrowthRoute.CZOCHRALSKI && !scan.hasPullerHead()) return "need_puller";
        if (!stack(3).isEmpty()) return "output_full";
        if (!hasMatchingRawMaterial()) return "need_raw";
        if (battery.getEnergyStored() < GROW_FE_PER_TICK * 20) return "need_power";
        return "ready";
    }

    @Override protected void observe(ServerPlayer player) {
        if (stack(3).is(SCINTILLATOR_INGOT.get())) {
            var data = ScintillatorIngotItem.data(stack(3));
            if (!data.cracked()) GuideProgress.observeDetectorGrowth(player, data.archetype());
        }
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        if (growing && button != 0) return false;
        switch (button) {
            case 0 -> { return startGrowth(); }
            case 1 -> {
                targetIndex = (targetIndex + 1) % TARGETS.size();
                applyDefaultsForTarget(target());
            }
            case 2 -> gradientKPerCm = clamp(gradientKPerCm - 2, 4, 48);
            case 3 -> gradientKPerCm = clamp(gradientKPerCm + 2, 4, 48);
            case 4 -> speedDeciMmPerHour = clamp(speedDeciMmPerHour - 4, 2, 80);
            case 5 -> speedDeciMmPerHour = clamp(speedDeciMmPerHour + 4, 2, 80);
            case 6 -> dopantPpm = clamp(dopantPpm - 250, 0, 8000);
            case 7 -> dopantPpm = clamp(dopantPpm + 250, 0, 8000);
            case 8 -> meltTempC = clamp(meltTempC - 50, 800, 2200);
            case 9 -> meltTempC = clamp(meltTempC + 50, 800, 2200);
            case 10 -> annealEnabled = !annealEnabled;
            default -> { return false; }
        }
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected int reading(int index) {
        return switch (index) {
            case 0 -> targetIndex;
            case 1 -> gradientKPerCm;
            case 2 -> speedDeciMmPerHour;
            case 3 -> dopantPpm;
            case 4 -> meltTempC;
            case 5 -> rotationRpm;
            case 6 -> annealEnabled ? 1 : 0;
            case 7 -> growing ? 1 : 0;
            case 8 -> progressTicks;
            case 9 -> battery.getEnergyStored();
            case 10 -> hasInertAtmosphere() ? 1 : 0;
            case 11 -> scan.hasPullerHead() ? 1 : 0;
            case 12 -> STATUS.indexOf(statusCode());
            case 13 -> lastFaultOrdinal;
            case 14 -> scan.valid() ? 1 : 0;
            case 15 -> hasMatchingDopantItem() ? 1 : 0;
            default -> 0;
        };
    }

    private void syncVisuals() {
        visualProgress = growing ? progressTicks / (float) GROW_TICKS : 0.0f;
        visualVessel = scan.valid();
        visualPuller = scan.hasPullerHead();
        visualGrowing = growing;
        visualCzochralski = target().route == GrowthRoute.CZOCHRALSKI;
        visualEmissionRgb = target().emissionRgb;
        if (level instanceof ServerLevel server) {
            server.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var tag = super.getUpdateTag(registries);
        tag.putFloat("vp", visualProgress);
        tag.putBoolean("vg", visualGrowing);
        tag.putBoolean("vcz", visualCzochralski);
        tag.putInt("vrgb", visualEmissionRgb);
        tag.putBoolean("vessel",visualVessel);
        tag.putBoolean("puller",visualPuller);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        tag=com.nucleolab.server.SavedValues.finiteReadings(tag);
        super.loadAdditional(tag, registries);
        targetIndex = tag.getInt("target");
        if (tag.contains("grad")) gradientKPerCm = tag.getInt("grad");
        if (tag.contains("spd")) speedDeciMmPerHour = tag.getInt("spd");
        if (tag.contains("ppm")) dopantPpm = tag.getInt("ppm");
        if (tag.contains("melt")) meltTempC = tag.getInt("melt");
        if (tag.contains("rpm")) rotationRpm = tag.getInt("rpm");
        if (tag.contains("anneal")) annealEnabled = tag.getBoolean("anneal");
        growing = tag.getBoolean("growing");
        progressTicks = tag.getInt("progress");
        lastFaultOrdinal = tag.getInt("lastFault");
        battery.set(tag.getInt("fe"));
        if (tag.contains("gas")) inertGasTank.readFromNBT(registries, tag.getCompound("gas"));
        visualProgress = tag.getFloat("vp");
        visualVessel = tag.getBoolean("vessel");
        visualPuller = tag.getBoolean("puller");
        visualGrowing = tag.getBoolean("vg");
        visualCzochralski = tag.getBoolean("vcz");
        if (tag.contains("vrgb")) visualEmissionRgb = tag.getInt("vrgb");
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("target", targetIndex);
        tag.putInt("grad", gradientKPerCm);
        tag.putInt("spd", speedDeciMmPerHour);
        tag.putInt("ppm", dopantPpm);
        tag.putInt("melt", meltTempC);
        tag.putInt("rpm", rotationRpm);
        tag.putBoolean("anneal", annealEnabled);
        tag.putBoolean("growing", growing);
        tag.putInt("progress", progressTicks);
        tag.putInt("lastFault", lastFaultOrdinal);
        tag.putInt("fe", battery.getEnergyStored());
        tag.put("gas", inertGasTank.writeToNBT(registries, new CompoundTag()));
        tag.putFloat("vp", visualProgress);
        tag.putBoolean("vg", visualGrowing);
        tag.putBoolean("vcz", visualCzochralski);
        tag.putInt("vrgb", visualEmissionRgb);
    }

    private static boolean isInertGasFluid(FluidStack stack) {
        if (stack.isEmpty()) return false;
        String path = BuiltInRegistries.FLUID.getKey(stack.getFluid()).getPath();
        return path.contains("argon") || path.contains("nitrogen") || path.contains("inert");
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    private static final class FurnaceBattery extends EnergyStorage {
        FurnaceBattery() { super(80_000, 4_000, 0); }
        void set(int value) { energy = Math.max(0, Math.min(capacity, value)); }
        boolean consume(int amount) {
            if (energy < amount) return false;
            energy -= amount;
            return true;
        }
    }
}
