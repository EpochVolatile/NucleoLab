package com.nucleolab.advancedeng;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.advancedeng.MaterialsPieSimulator;
import com.nucleolab.physics.advancedeng.MaterialsPieSimulator.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.advancedeng.AdvancedEngContent.*;

/** Nuclear Materials Irradiation Damage (dpa) & Post-Irradiation Examination (PIE) Hot Cell. */
public final class MaterialsPieBlockEntity extends LabMachine {
    private NuclearAlloy alloy = NuclearAlloy.ODS_STEEL;
    private int doseDpa = 95;
    private int tempK = 750;
    private boolean visualSurvived;

    MaterialsPieBlockEntity(BlockPos pos, BlockState state) {
        super(MATERIALS_PIE_ENTITY.get(), pos, state, MATERIALS_PIE_MENU);
    }

    public boolean visualSurvived() { return visualSurvived; }

    public void configure(NuclearAlloy al, int dpa, int tK) {
        alloy = al;
        doseDpa = Math.clamp(dpa, 0, 160);
        tempK = Math.clamp(tK, 400, 1400);
        setChanged();
    }

    public boolean examineCoupon(ServerPlayer player) {
        if (!sampleReady(stack(0).is(IRRADIATED_ALLOY_COUPON.get()),player,"pie") || !stack(0).is(IRRADIATED_ALLOY_COUPON.get())) return false;
        var r = MaterialsPieSimulator.evaluate(new PieInput(alloy, doseDpa, tempK));
        visualSurvived = r.survivedExposure();
        reportSample("pie",alloy+" · "+doseDpa+" dpa · "+(visualSurvived?"✓":"×"));
        if (r.survivedExposure() && doseDpa >= 80 && (alloy == NuclearAlloy.ODS_STEEL || alloy == NuclearAlloy.SIC_COMPOSITE) && player != null) {
            GuideProgress.observeUltimate(player, 5);
        }
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        setChanged();
        return r.survivedExposure();
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> alloy = NuclearAlloy.values()[(alloy.ordinal() + 1) % NuclearAlloy.values().length];
            case 1 -> doseDpa = doseDpa >= 120 ? 15 : doseDpa + 35;
            case 2 -> examineCoupon(player);
            default -> { return false; }
        }
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> alloy.ordinal();
            case 1 -> doseDpa;
            case 2 -> tempK;
            case 3 -> stack(0).is(IRRADIATED_ALLOY_COUPON.get()) ? 1 : 0;
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("Alloy", alloy.ordinal());
        tag.putInt("Dpa", doseDpa);
        tag.putInt("Temp", tempK);
        tag.putBoolean("Vis", visualSurvived);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        alloy = NuclearAlloy.values()[Math.floorMod(tag.getInt("Alloy"), NuclearAlloy.values().length)];
        doseDpa = tag.contains("Dpa") ? tag.getInt("Dpa") : 95;
        tempK = tag.contains("Temp") ? tag.getInt("Temp") : 750;
        visualSurvived = tag.getBoolean("Vis");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        tag.putBoolean("Vis", visualSurvived);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
