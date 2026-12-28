package com.nucleolab.detector;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.detector.CrystalGrowthSimulator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

import static com.nucleolab.detector.DetectorContent.*;

/**
 * Organic Scintillator Polymerization & Liquid Scintillation Counting (LSC) Prep Bench.
 * Purges styrene + PPO/POPOP fluors with inert Ar/N2 to prevent oxygen quenching, then either
 * thermally cures & anneals an EJ-200/BC-408 plastic billet or fills a low-background LSC vial.
 */
public final class PolymerizationBenchBlockEntity extends LabMachine {
    public static final int PROCESS_TICKS = 40;

    private final FluidTank gasTank = new FluidTank(4000, PolymerizationBenchBlockEntity::isInertGasFluid);
    private boolean lscMode;
    private int cureTempC = 82;
    private boolean annealEnabled = true;
    private boolean running;
    private int progressTicks;
    private int lastFaultOrdinal;

    PolymerizationBenchBlockEntity(BlockPos pos, BlockState state) {
        super(POLYMER_ENTITY.get(), pos, state, POLYMER_MENU);
    }

    public IFluidHandler gasTank() { return gasTank; }
    public boolean lscMode() { return lscMode; }

    public void configure(boolean lsc, int tempC, boolean anneal) {
        lscMode = lsc;
        cureTempC = Math.max(50, Math.min(145, tempC));
        annealEnabled = anneal;
        setChanged();
    }

    private boolean hasInertGas() {
        return stack(2).is(INERT_GAS_CYLINDER.get()) || gasTank.getFluidAmount() >= 250;
    }

    public boolean startProcess() {
        if (running) return false;
        if (!stack(0).is(PURIFIED_STYRENE.get()) || !stack(1).is(ORGANIC_FLUOR_POWDER.get())) return false;
        if (!stack(3).isEmpty()) return false;
        running = true;
        progressTicks = 0;
        setChanged();
        return true;
    }

    @Override protected void tick(ServerLevel level) {
        if (!running) return;
        if (!stack(0).is(PURIFIED_STYRENE.get()) || !stack(1).is(ORGANIC_FLUOR_POWDER.get()) || !stack(3).isEmpty()) {
            running = false;
            progressTicks = 0;
            setChanged();
            return;
        }
        progressTicks++;
        if (progressTicks >= PROCESS_TICKS) {
            boolean inert = hasInertGas();
            var outcome = lscMode
                    ? CrystalGrowthSimulator.prepareLiquidScintillator(inert)
                    : CrystalGrowthSimulator.growOrganicPlastic(inert, cureTempC, annealEnabled);
            items.extractItem(0, 1, false);
            items.extractItem(1, 1, false);
            if (stack(2).is(INERT_GAS_CYLINDER.get())) {
                items.extractItem(2, 1, false);
            } else if (gasTank.getFluidAmount() >= 250) {
                gasTank.drain(250, IFluidHandler.FluidAction.EXECUTE);
            }
            var comp = ScintillatorCrystalComponent.fromGrowth(outcome, level.getGameTime());
            items.setStackInSlot(3, lscMode ? LscVialItem.of(comp) : ScintillatorIngotItem.of(comp));
            lastFaultOrdinal = outcome.primaryFault().ordinal();
            running = false;
            progressTicks = 0;
            setChanged();
        }
    }

    @Override protected void observe(ServerPlayer player) {
        if (stack(3).is(SCINTILLATOR_INGOT.get())) {
            GuideProgress.observeDetectorGrowth(player, ScintillatorIngotItem.data(stack(3)).archetype());
        } else if (stack(3).is(LSC_VIAL.get())) {
            GuideProgress.recordDetectorAtlas(player, LscVialItem.data(stack(3)).archetype());
        }
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        if (running) return false;
        switch (button) {
            case 0 -> { return startProcess(); }
            case 1 -> lscMode = !lscMode;
            case 2 -> cureTempC = Math.max(50, cureTempC - 6);
            case 3 -> cureTempC = Math.min(145, cureTempC + 6);
            case 4 -> annealEnabled = !annealEnabled;
            default -> { return false; }
        }
        setChanged();
        return true;
    }

    @Override protected int reading(int index) {
        return switch (index) {
            case 0 -> lscMode ? 1 : 0;
            case 1 -> cureTempC;
            case 2 -> annealEnabled ? 1 : 0;
            case 3 -> running ? 1 : 0;
            case 4 -> progressTicks;
            case 5 -> hasInertGas() ? 1 : 0;
            case 6 -> lastFaultOrdinal;
            default -> 0;
        };
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        lscMode = tag.getBoolean("lsc");
        if (tag.contains("temp")) cureTempC = tag.getInt("temp");
        if (tag.contains("anneal")) annealEnabled = tag.getBoolean("anneal");
        running = tag.getBoolean("running");
        progressTicks = tag.getInt("progress");
        lastFaultOrdinal = tag.getInt("lastFault");
        if (tag.contains("gas")) gasTank.readFromNBT(registries, tag.getCompound("gas"));
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("lsc", lscMode);
        tag.putInt("temp", cureTempC);
        tag.putBoolean("anneal", annealEnabled);
        tag.putBoolean("running", running);
        tag.putInt("progress", progressTicks);
        tag.putInt("lastFault", lastFaultOrdinal);
        tag.put("gas", gasTank.writeToNBT(registries, new CompoundTag()));
    }

    private static boolean isInertGasFluid(FluidStack stack) {
        if (stack.isEmpty()) return false;
        String path = BuiltInRegistries.FLUID.getKey(stack.getFluid()).getPath();
        return path.contains("argon") || path.contains("nitrogen") || path.contains("inert");
    }
}
