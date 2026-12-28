package com.nucleolab.centennial;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.guide.NuclearAchievement;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.physics.centennial.TritiumFuelCycleSimulator;
import com.nucleolab.physics.centennial.TritiumFuelCycleSimulator.*;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.centennial.CentennialContent.*;

/** 1:1 9x13x9 Fusion Tritium Breeding (6Li(n,α)T) & 24 K Cryogenic Isotope Distillation Tower Console (15.0.0). */
public final class TritiumFuelPlantBlockEntity extends HallConsole {
    private int li6EnrichmentPct = 80;
    private boolean pdAgOn = true;
    private int columnTempK = 24;
    private boolean zrcoSafeOn = true;
    private boolean cycleClosed;

    TritiumFuelPlantBlockEntity(BlockPos pos, BlockState state) {
        super(TRITIUM_PLANT_ENTITY.get(), pos, state, TRITIUM_PLANT_MENU,
                MonumentalKind.TRITIUM_TOWER_1TO1, 4);
    }

    public boolean cycleClosed() { return cycleClosed; }

    public void configure(int enrPct, boolean pdAg, int tempK, boolean zrco) {
        li6EnrichmentPct = Math.clamp(enrPct, 7, 95);
        pdAgOn = pdAg;
        columnTempK = Math.clamp(tempK, 15, 300);
        zrcoSafeOn = zrco;
        syncVisuals();
        setChanged();
    }

    public FuelPlantResult evaluate() {
        return TritiumFuelCycleSimulator.evaluate(new FuelPlantInput(
                li6EnrichmentPct, pdAgOn, columnTempK, zrcoSafeOn, !stack(0).isEmpty(), monumentalScale));
    }

    public boolean runDistillation(ServerPlayer player) {
        return operate(player);
    }

    @Override protected void clearOperation() { cycleClosed = false; }

    @Override protected boolean experiment(ServerPlayer player) {
        var r = evaluate();
        cycleClosed = r.fuelCycleClosed();
        if (r.fuelCycleClosed() && player != null) {
            GuideProgress.discoverNuclide(player, "li6");
            GuideProgress.discoverNuclide(player, "he4");
            GuideProgress.observeCentennial(player, 2);
            GuideProgress.observeCentennial(player, 3);
            GuideProgress.awardAchievement(player, NuclearAchievement.LI6_TRITIUM_BREEDER);
            GuideProgress.awardAchievement(player, NuclearAchievement.CRYO_24K_DISTILLATION);
            GuideProgress.awardAchievement(player, NuclearAchievement.DOUBLY_MAGIC_HE4_ASH);
            GuideProgress.awardAchievement(player, NuclearAchievement.ZRCO_HYDRIDE_SAFETY);
            if (monumentalScale) GuideProgress.observeMonumental1to1(player);
        }
        syncVisuals();
        setChanged();
        return r.fuelCycleClosed();
    }

    private void syncVisuals() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> li6EnrichmentPct = li6EnrichmentPct >= 60 ? 7 : 80;
            case 1 -> pdAgOn = !pdAgOn;
            case 2 -> columnTempK = columnTempK <= 30 ? 77 : 24;
            case 3 -> zrcoSafeOn = !zrcoSafeOn;
            default -> { return false; }
        }
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> li6EnrichmentPct;
            case 1 -> columnTempK;
            case 2 -> (pdAgOn ? 1 : 0) | (zrcoSafeOn ? 2 : 0) | (!stack(0).isEmpty() ? 4 : 0) | (monumentalScale ? 8 : 0);
            case 3 -> cycleClosed ? 1 : 0;
            case 4 -> (int) Math.round(evaluate().tritiumBreedingRatio() * 100.0);
            case 5 -> (int) Math.round(evaluate().dtPurityPct() * 10.0);
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("Enr", li6EnrichmentPct);
        tag.putBoolean("Pd", pdAgOn);
        tag.putInt("Tk", columnTempK);
        tag.putBoolean("Zr", zrcoSafeOn);
        tag.putBoolean("Cl", cycleClosed);
        tag.putBoolean("Mon", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        li6EnrichmentPct = tag.contains("Enr") ? tag.getInt("Enr") : 80;
        pdAgOn = !tag.contains("Pd") || tag.getBoolean("Pd");
        columnTempK = tag.contains("Tk") ? tag.getInt("Tk") : 24;
        zrcoSafeOn = !tag.contains("Zr") || tag.getBoolean("Zr");
        cycleClosed = tag.getBoolean("Cl");
        monumentalScale = tag.getBoolean("Mon");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        tag.putBoolean("Cl", cycleClosed);
        savePanel(tag);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
