package com.nucleolab.accelerator;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.accelerator.IsotopeProductionSimulator;
import com.nucleolab.physics.accelerator.IsotopeProductionSimulator.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.accelerator.AcceleratorContent.*;

/**
 * Dual-Route Isotope Production Target Station:
 *  - Reactor Pneumatic Rabbit Port (Mo-99, I-131, Lu-177, Pu-238)
 *  - High-Current Accelerator Target Station (F-18, C-11, Ga-68, At-211) with Havar Window Burn-Through protection!
 */
public final class IsotopeTargetBlockEntity extends LabMachine {
    private int recipeOrdinal = 4; // Default F-18 O-18(p,n)
    private int beamEnergyMeV = 30;
    private int beamCurrentMicroA = 50;
    private boolean coolingOn = true;
    private boolean visualHot;

    IsotopeTargetBlockEntity(BlockPos pos, BlockState state) {
        super(ISOTOPE_TARGET_ENTITY.get(), pos, state, ISOTOPE_TARGET_MENU);
    }

    public boolean visualHot() { return visualHot; }

    public void configure(TargetRecipe recipe, int eMeV, int currentUa, boolean cool) {
        recipeOrdinal = recipe.ordinal();
        beamEnergyMeV = Math.clamp(eMeV, 5, 100);
        beamCurrentMicroA = Math.clamp(currentUa, 10, 200);
        coolingOn = cool;
        setChanged();
    }

    public TargetRecipe selectedRecipe() {
        var vals = TargetRecipe.values();
        return vals[Math.floorMod(recipeOrdinal, vals.length)];
    }

    public TargetIrradiationResult evaluate() {
        boolean hasCooling = coolingOn && !stack(1).isEmpty();
        return IsotopeProductionSimulator.evaluateIrradiation(new TargetIrradiationInput(
                selectedRecipe(), beamEnergyMeV, beamCurrentMicroA, hasCooling, true));
    }

    public boolean irradiateTarget(ServerPlayer player) {
        if (stack(0).isEmpty() || !stack(2).isEmpty()) return false;
        if(stack(0).is(com.nucleolab.field.Field.YB.get()) && selectedRecipe()!=TargetRecipe.LU177_YB)return false;
        var r = evaluate();
        visualHot = r.windowBurnThroughFault();
        if (!r.irradiationSuccess()) {
            syncVisuals();
            return false;
        }
        var rec = selectedRecipe();
        items.extractItem(0, 1, false);
        double yieldMbq=r.producedActivityMBq()*(com.nucleolab.team.Collective.benefit(player,1)?1.1:1);
        var product=IrradiatedCapsuleItem.of(rec.nuclideId,
                rec.route == ProductionRoute.REACTOR_NEUTRON ? "reactor_rabbit" : "accel_target",
                yieldMbq);
        if(rec==TargetRecipe.I131_TE || rec==TargetRecipe.LU177_YB) {
            var isotope=com.nucleolab.physics.oncology.Theranostics.Isotope.valueOf(rec.nuclideId.toUpperCase(java.util.Locale.ROOT));
            product.set(AcceleratorContent.CLINICAL_BATCH.get(),new ClinicalBatch(java.util.UUID.randomUUID(),
                    rec.nuclideId,level.getGameTime(),yieldMbq,isotope.minutes,ClinicalBatch.TARGET));
        }
        items.setStackInSlot(2,product);
        if (player != null) {
            GuideProgress.observeIsotopeIrradiation(player, rec.route == ProductionRoute.REACTOR_NEUTRON);
        }
        syncVisuals();
        setChanged();
        return true;
    }

    private void syncVisuals() {
        if (level instanceof ServerLevel sl) {
            sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> recipeOrdinal = (recipeOrdinal + 1) % TargetRecipe.values().length;
            case 1 -> beamEnergyMeV = beamEnergyMeV >= 40 ? 12 : beamEnergyMeV + 6;
            case 2 -> beamCurrentMicroA = beamCurrentMicroA >= 140 ? 30 : beamCurrentMicroA + 30;
            case 3 -> coolingOn = !coolingOn;
            case 4 -> irradiateTarget(player);
            default -> { return false; }
        }
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> recipeOrdinal;
            case 1 -> beamEnergyMeV;
            case 2 -> beamCurrentMicroA;
            case 3 -> (coolingOn ? 1 : 0) | (!stack(1).isEmpty() ? 2 : 0) | (!stack(0).isEmpty() ? 4 : 0);
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("Rec", recipeOrdinal);
        tag.putInt("E", beamEnergyMeV);
        tag.putInt("I", beamCurrentMicroA);
        tag.putBoolean("Cool", coolingOn);
        tag.putBoolean("Hot", visualHot);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        recipeOrdinal = tag.contains("Rec") ? tag.getInt("Rec") : 4;
        beamEnergyMeV = tag.contains("E") ? tag.getInt("E") : 30;
        beamCurrentMicroA = tag.contains("I") ? tag.getInt("I") : 50;
        coolingOn = !tag.contains("Cool") || tag.getBoolean("Cool");
        visualHot = tag.getBoolean("Hot");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        tag.putBoolean("Hot", visualHot);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
