package com.nucleolab.applied;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.guide.NuclearAchievement;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.physics.applied.GammaSterilizationSimulator;
import com.nucleolab.physics.applied.GammaSterilizationSimulator.*;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.applied.AppliedContent.*;

/** 1:1 Industrial Co-60 Panoramic Gamma Sterilization & Food/Medical Irradiator Console (scales to 11x9x11 Maze Bunker!). */
public final class IndustrialIrradiatorBlockEntity extends HallConsole {
    private ProductBatch batch = ProductBatch.MEDICAL_SYRINGE_STERILE;
    private boolean rackRaised = true;
    private boolean mazeLocked = true;
    private int dwellTenthsHr = 25; // 2.5 h -> 25.0 kGy
    private boolean certified;

    IndustrialIrradiatorBlockEntity(BlockPos pos, BlockState state) {
        super(IRRADIATOR_ENTITY.get(), pos, state, IRRADIATOR_MENU,
                MonumentalKind.GAMMA_BUNKER_1TO1, 4);
    }

    public boolean rackRaised() { return rackRaised && mazeLocked; }
    public boolean certified() { return certified; }

    public void configure(ProductBatch b, boolean raised, boolean locked, double hrs) {
        batch = b;
        rackRaised = raised;
        mazeLocked = locked;
        dwellTenthsHr = (int) Math.round(Math.clamp(hrs, 0.0, 20.0) * 10.0);
        syncVisuals();
        setChanged();
    }

    public PlantResult evaluate() {
        return GammaSterilizationSimulator.evaluate(new PlantInput(
                batch, rackRaised, mazeLocked, dwellTenthsHr / 10.0, monumentalScale));
    }

    public boolean runSterilization(ServerPlayer player) {
        return operate(player);
    }

    @Override protected void clearOperation() { certified = false; }

    @Override protected boolean experiment(ServerPlayer player) {
        var r = evaluate();
        certified = r.batchCertified();
        if (r.batchCertified() && player != null) {
            if (batch == ProductBatch.SPICE_FOOD_SHELF) {
                GuideProgress.observeAppliedPark(player, 0);
                GuideProgress.awardAchievement(player, NuclearAchievement.FOOD_ZERO_INDUCED_BQ);
            } else {
                GuideProgress.observeAppliedPark(player, 1);
                GuideProgress.awardAchievement(player, NuclearAchievement.STERILE_25KGY_MEDICAL);
            }
            if (monumentalScale) GuideProgress.observeMonumental1to1(player);
        }
        syncVisuals();
        setChanged();
        return r.batchCertified();
    }

    private void syncVisuals() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> {
                batch = ProductBatch.values()[(batch.ordinal() + 1) % ProductBatch.values().length];
                dwellTenthsHr = (int) Math.round(batch.targetKGy); // targetKGy / 10 * 10 == targetKGy!
            }
            case 1 -> rackRaised = !rackRaised;
            case 2 -> mazeLocked = !mazeLocked;
            case 3 -> dwellTenthsHr = dwellTenthsHr == 25 ? 4 : (dwellTenthsHr == 4 ? 55 : 25);
            default -> { return false; }
        }
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> batch.ordinal();
            case 1 -> dwellTenthsHr;
            case 2 -> (rackRaised ? 1 : 0) | (mazeLocked ? 2 : 0) | (monumentalScale ? 4 : 0);
            case 3 -> certified ? 1 : 0;
            case 4 -> (int) Math.round(evaluate().absorbedDoseKGy() * 10.0);
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("Bt", batch.ordinal());
        tag.putBoolean("Rk", rackRaised);
        tag.putBoolean("Mz", mazeLocked);
        tag.putInt("Dw", dwellTenthsHr);
        tag.putBoolean("Ok", certified);
        tag.putBoolean("Mon", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        batch = ProductBatch.values()[Math.floorMod(tag.getInt("Bt"), ProductBatch.values().length)];
        rackRaised = !tag.contains("Rk") || tag.getBoolean("Rk");
        mazeLocked = !tag.contains("Mz") || tag.getBoolean("Mz");
        dwellTenthsHr = tag.contains("Dw") ? tag.getInt("Dw") : 25;
        certified = tag.getBoolean("Ok");
        monumentalScale = tag.getBoolean("Mon");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        tag.putBoolean("Rk", rackRaised);
        tag.putBoolean("Mz", mazeLocked);
        tag.putBoolean("Ok", certified);
        savePanel(tag);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
