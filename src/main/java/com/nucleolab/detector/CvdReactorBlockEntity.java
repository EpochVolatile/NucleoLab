package com.nucleolab.detector;

import com.nucleolab.machine.LabMachine;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
 * 3x3x3 Microwave Plasma Chemical Vapor Deposition (MPCVD) Diamond Reactor.
 *  - Slot 0: CH4/H2 Process Gas Cylinder (methane_hydrogen_gas, or FluidHandler methane/hydrogen gas pipe!)
 *  - Slot 1: Optional Single-Crystal Diamond Seed Substrate (diamond_seed_substrate)
 *  - Slot 2: Output wafer -> sc_cvd_diamond_wafer (single-crystal, >98% CCE) if seed + 1-4% CH4 + 800-950 C,
 *                            else poly_cvd_diamond_wafer (polycrystalline grain-boundary traps)!
 */
public final class CvdReactorBlockEntity extends LabMachine {
    public static final int CYCLE_TICKS = 100;
    public static final int ENERGY_PER_TICK = 45;
    public static final List<String> STATUS = List.of(
            "ready", "depositing", "casing", "cavity_blocked", "unloaded",
            "need_gas", "need_power", "output_full"
    );

    private final CvdBattery energy = new CvdBattery();
    private final FluidTank gasTank = new FluidTank(4000, CvdReactorBlockEntity::isCvdGas);
    private CvdReactorScanner.ScanResult scan = new CvdReactorScanner.ScanResult(false, "casing", BlockPos.ZERO);

    private int methanePercent = 2;    // Optimal 1..4% CH4 in H2 plasma; >5% causes graphitic defects / poly!
    private int substrateTempC = 860;  // Optimal 800..950 C
    private boolean running;
    private int progress;

    private boolean visualValid;
    private boolean visualSeed;
    public boolean visualSeed(){return visualSeed;}
    private boolean visualRunning;
    private boolean visualSingleCrystal;

    CvdReactorBlockEntity(BlockPos pos, BlockState state) {
        super(CVD_REACTOR_ENTITY.get(), pos, state, CVD_REACTOR_MENU);
    }

    public Direction front() { return getBlockState().getValue(CvdReactorControllerBlock.FACING); }
    public IEnergyStorage energy() { return energy; }
    public IFluidHandler gasTank() { return gasTank; }
    public CvdReactorScanner.ScanResult inspect() {
        if (level instanceof ServerLevel server) scan = CvdReactorScanner.scan(server, worldPosition, front());
        return scan;
    }

    public boolean visualValid() { return visualValid; }
    public boolean visualRunning() { return visualRunning; }
    public boolean visualSingleCrystal() { return visualSingleCrystal; }

    public int comparatorLevel() {
        if (!scan.valid()) return 0;
        if (!stack(2).isEmpty()) return 15;
        return running ? Math.max(2, progress * 14 / CYCLE_TICKS) : 1;
    }

    public void configure(int ch4Pct, int tempC) {
        methanePercent = Math.max(1, Math.min(10, ch4Pct));
        substrateTempC = Math.max(650, Math.min(1150, tempC));
        setChanged();
    }

    public boolean startDeposition() {
        inspect();
        if (!scan.valid() || !stack(2).isEmpty()) return false;
        boolean hasGas = stack(0).is(METHANE_HYDROGEN_GAS.get()) || gasTank.getFluidAmount() >= 250;
        if (!hasGas || energy.getEnergyStored() < ENERGY_PER_TICK) return false;
        running = true;
        progress = 0;
        syncVisuals();
        setChanged();
        return true;
    }

    public boolean finishImmediately() {
        inspect();
        if (!scan.valid() || !stack(2).isEmpty()) return false;
        boolean hasGas = stack(0).is(METHANE_HYDROGEN_GAS.get()) || gasTank.getFluidAmount() >= 250;
        if (!hasGas) return false;
        completeDeposition();
        return true;
    }

    private boolean firstStructureCheck = true;

    @Override protected void tick(ServerLevel level) {
        // An unfinished instrument may stand idle indefinitely. Manual inspection still refreshes immediately.
        if (firstStructureCheck || level.getGameTime() % 20 == 0) {
            firstStructureCheck = false;
            scan = CvdReactorScanner.scan(level, worldPosition, front());
            if(!running && (scan.valid()!=visualValid || scan.valid() && visualSeed!=stack(1).is(DIAMOND_SEED_SUBSTRATE.get())))
                syncVisuals();
        }
        // Pull FE from adjacent buffers/cables (chunk-safe)
        if (energy.getEnergyStored() < energy.getMaxEnergyStored()) {
            for (var dir : Direction.values()) {
                var adj = worldPosition.relative(dir);
                if (!level.isLoaded(adj)) continue;
                var src = level.getCapability(Capabilities.EnergyStorage.BLOCK, adj, dir.getOpposite());
                if (src != null && src.canExtract()) {
                    int moved = src.extractEnergy(Math.min(512, energy.getMaxEnergyStored() - energy.getEnergyStored()), false);
                    if (moved > 0) energy.receiveEnergy(moved, false);
                }
            }
        }
        if (!running) return;
        if (!scan.valid() || !stack(2).isEmpty()) {
            running = false;
            syncVisuals();
            setChanged();
            return;
        }
        if (energy.getEnergyStored() < ENERGY_PER_TICK) return;
        energy.consume(ENERGY_PER_TICK);
        progress++;
        if (progress >= CYCLE_TICKS) {
            completeDeposition();
        }
        setChanged();
    }

    private void completeDeposition() {
        if (gasTank.getFluidAmount() >= 250) {
            gasTank.drain(250, IFluidHandler.FluidAction.EXECUTE);
        } else if (stack(0).is(METHANE_HYDROGEN_GAS.get())) {
            items.extractItem(0, 1, false);
        }
        boolean hasSeed = stack(1).is(DIAMOND_SEED_SUBSTRATE.get());
        if (hasSeed) items.extractItem(1, 1, false);
        boolean idealPlasma = hasSeed && methanePercent >= 1 && methanePercent <= 4
                && substrateTempC >= 800 && substrateTempC <= 950;
        items.setStackInSlot(2, (idealPlasma ? SC_CVD_DIAMOND_WAFER : POLY_CVD_DIAMOND_WAFER).toStack());
        running = false;
        progress = 0;
        syncVisuals();
        setChanged();
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> { return startDeposition(); }
            case 1 -> methanePercent = Math.max(1, methanePercent - 1);
            case 2 -> methanePercent = Math.min(10, methanePercent + 1);
            case 3 -> substrateTempC = Math.max(650, substrateTempC - 30);
            case 4 -> substrateTempC = Math.min(1150, substrateTempC + 30);
            default -> { return false; }
        }
        setChanged();
        return true;
    }

    private String statusCode() {
        if (!scan.valid()) return scan.fault();
        if (running) return "depositing";
        if (!stack(2).isEmpty()) return "output_full";
        if (!stack(0).is(METHANE_HYDROGEN_GAS.get()) && gasTank.getFluidAmount() < 250) return "need_gas";
        if (energy.getEnergyStored() < ENERGY_PER_TICK) return "need_power";
        return "ready";
    }

    @Override protected int reading(int index) {
        return switch (index) {
            case 0 -> methanePercent;
            case 1 -> substrateTempC;
            case 2 -> running ? 1 : 0;
            case 3 -> progress * 100 / CYCLE_TICKS;
            case 4 -> energy.getEnergyStored();
            case 5 -> scan.valid() ? 1 : 0;
            case 6 -> STATUS.indexOf(statusCode());
            case 7 -> (stack(1).is(DIAMOND_SEED_SUBSTRATE.get()) && methanePercent <= 4
                    && substrateTempC >= 800 && substrateTempC <= 950) ? 1 : 0;
            default -> 0;
        };
    }

    private void syncVisuals() {
        visualValid = scan.valid();
        visualSeed = stack(1).is(DIAMOND_SEED_SUBSTRATE.get());
        visualRunning = running;
        visualSingleCrystal = stack(1).is(DIAMOND_SEED_SUBSTRATE.get()) && methanePercent <= 4;
        if (level instanceof ServerLevel server) {
            server.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var tag = super.getUpdateTag(registries);
        tag.putBoolean("vv", visualValid);
        tag.putBoolean("vr", visualRunning);
        tag.putBoolean("vs", visualSingleCrystal);
        tag.putBoolean("vseed",visualSeed);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("ch4")) methanePercent = tag.getInt("ch4");
        if (tag.contains("tempC")) substrateTempC = tag.getInt("tempC");
        running = tag.getBoolean("run");
        progress = tag.getInt("prog");
        if (tag.contains("fe")) energy.set(tag.getInt("fe"));
        if (tag.contains("tank")) gasTank.readFromNBT(registries, tag.getCompound("tank"));
        visualValid = tag.getBoolean("vv");
        visualSeed = tag.getBoolean("vseed");
        visualRunning = tag.getBoolean("vr");
        visualSingleCrystal = tag.getBoolean("vs");
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("ch4", methanePercent);
        tag.putInt("tempC", substrateTempC);
        tag.putBoolean("run", running);
        tag.putInt("prog", progress);
        tag.putInt("fe", energy.getEnergyStored());
        tag.put("tank", gasTank.writeToNBT(registries, new CompoundTag()));
        tag.putBoolean("vv", visualValid);
        tag.putBoolean("vr", visualRunning);
        tag.putBoolean("vs", visualSingleCrystal);
    }

    private static boolean isCvdGas(FluidStack stack) {
        if (stack.isEmpty()) return false;
        String path = BuiltInRegistries.FLUID.getKey(stack.getFluid()).getPath();
        return path.contains("methane") || path.contains("hydrogen") || path.contains("gas");
    }

    private final class CvdBattery extends EnergyStorage {
        CvdBattery() { super(24_000, 2_000, 0); }

        void set(int value) { energy = Math.clamp(value, 0, capacity); }

        void consume(int amount) { energy = Math.max(0, energy - Math.max(0, amount)); }
    }
}
