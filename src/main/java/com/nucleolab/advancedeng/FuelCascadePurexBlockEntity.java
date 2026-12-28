package com.nucleolab.advancedeng;

import com.nucleolab.frontier.HallConsole;
import com.nucleolab.fuel.FuelContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.physics.advancedeng.FuelCascadePurexSimulator;
import com.nucleolab.physics.advancedeng.FuelCascadePurexSimulator.*;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.advancedeng.AdvancedEngContent.*;

/** Closed Fuel Cycle Station: UF6 Centrifuge Cascade (SWU) + PUREX TBP MOX Extraction + 100-kyr Geological Repository. */
public final class FuelCascadePurexBlockEntity extends HallConsole {
    private FuelCycleMode mode = FuelCycleMode.UF6_CENTRIFUGE_CASCADE;
    private int assayTenthsPct = 45; // 4.5% LEU
    private int depthMeters = 500;
    private boolean pulseColumnOn = true;
    private boolean multiBarrierSealed = true;
    private boolean visualActive;


    FuelCascadePurexBlockEntity(BlockPos pos, BlockState state) {
        super(FUEL_CASCADE_ENTITY.get(), pos, state, FUEL_CASCADE_MENU, MonumentalKind.FUEL_CASCADE_1TO1, 2);
    }

    public boolean visualActive() { return visualActive; }
    public FuelCycleMode mode() { return mode; }

    public void configureCascade(double assayPct) {
        mode = FuelCycleMode.UF6_CENTRIFUGE_CASCADE;
        assayTenthsPct = (int) Math.round(Math.clamp(assayPct, 2.0, 19.7) * 10.0);
        syncVisuals();
        setChanged();
    }

    public void configurePurex(boolean columnOn) {
        mode = FuelCycleMode.PUREX_MOX_REPROCESSING;
        pulseColumnOn = columnOn;
        syncVisuals();
        setChanged();
    }

    public void configureRepository(int depthM, boolean barriersSealed) {
        mode = FuelCycleMode.GEOLOGICAL_REPOSITORY;
        depthMeters = Math.clamp(depthM, 20, 800);
        multiBarrierSealed = barriersSealed;
        syncVisuals();
        setChanged();
    }

    public boolean runProcess(ServerPlayer player) {
        return operate(player);
    }

    @Override protected void clearOperation() { visualActive = false; }

    @Override protected boolean experiment(ServerPlayer player) {
        boolean ok = false;
        if (mode == FuelCycleMode.UF6_CENTRIFUGE_CASCADE) {
            var r = FuelCascadePurexSimulator.evaluateCascade(new CascadeInput(
                    10.0, assayTenthsPct / 1000.0, 0.0025, stack(0).is(UF6_CYLINDER.get())));
            ok = r.cascadeBalanced();
            if (ok) {
                if (!stack(2).isEmpty()) return false;
                items.extractItem(0, 1, false);
                inventory().setStackInSlot(2, new ItemStack(FuelContent.PELLET.get()));
                if (player != null) GuideProgress.observeUltimate(player, 0);
            }
        } else if (mode == FuelCycleMode.PUREX_MOX_REPROCESSING) {
            boolean spent = stack(0).is(FuelContent.SPENT.get());
            var r = FuelCascadePurexSimulator.evaluatePurex(new PurexInput(
                    spent, stack(1).is(TBP_SOLVENT_REAGENT.get()), 3.5, pulseColumnOn));
            ok = r.moxFuelRecovered();
            if (ok) {
                if (!stack(2).isEmpty()) return false;
                items.extractItem(0, 1, false);
                items.extractItem(1, 1, false);
                inventory().setStackInSlot(2, new ItemStack(RECYCLED_MOX_PELLET.get()));
                if (player != null) GuideProgress.observeUltimate(player, 1);
            }
        } else {
            boolean vit = stack(0).is(FuelContent.WASTE.asItem()) || multiBarrierSealed;
            var r = FuelCascadePurexSimulator.evaluateRepository(new RepositoryInput(
                    depthMeters, multiBarrierSealed, multiBarrierSealed, vit));
            ok = r.longTermSafe();
            if (ok && player != null) GuideProgress.observeUltimate(player, 2);
        }
        visualActive = ok;
        if (ok && monumentalScale && player != null) GuideProgress.observeMonumental1to1(player);
        syncVisuals();
        setChanged();
        return ok;
    }

    private void syncVisuals() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> mode = FuelCycleMode.values()[(mode.ordinal() + 1) % 3];
            case 1 -> {
                if (mode == FuelCycleMode.UF6_CENTRIFUGE_CASCADE) assayTenthsPct = assayTenthsPct >= 190 ? 45 : 195;
                else if (mode == FuelCycleMode.PUREX_MOX_REPROCESSING) pulseColumnOn = !pulseColumnOn;
                else depthMeters = depthMeters >= 450 ? 50 : 500;
            }
            default -> { return false; }
        }
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        boolean spent = stack(0).is(FuelContent.SPENT.get());
        return switch (i) {
            case 0 -> mode.ordinal();
            case 1 -> assayTenthsPct;
            case 2 -> depthMeters;
            case 3 -> (pulseColumnOn ? 1 : 0) | (multiBarrierSealed ? 2 : 0)
                    | (stack(0).is(UF6_CYLINDER.get()) ? 4 : 0)
                    | (spent ? 8 : 0)
                    | (stack(1).is(TBP_SOLVENT_REAGENT.get()) ? 16 : 0);
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("Mode", mode.ordinal());
        tag.putInt("Assay", assayTenthsPct);
        tag.putInt("Depth", depthMeters);
        tag.putBoolean("Col", pulseColumnOn);
        tag.putBoolean("Bar", multiBarrierSealed);
        tag.putBoolean("Vis", visualActive);
        tag.putBoolean("Mon", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        mode = FuelCycleMode.values()[Math.floorMod(tag.getInt("Mode"), 3)];
        assayTenthsPct = tag.contains("Assay") ? tag.getInt("Assay") : 45;
        depthMeters = tag.contains("Depth") ? tag.getInt("Depth") : 500;
        pulseColumnOn = !tag.contains("Col") || tag.getBoolean("Col");
        multiBarrierSealed = !tag.contains("Bar") || tag.getBoolean("Bar");
        visualActive = tag.getBoolean("Vis");
        monumentalScale = tag.getBoolean("Mon");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        tag.putBoolean("Vis", visualActive);
        tag.putInt("Mode", mode.ordinal());
        savePanel(tag);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
