package com.nucleolab.frontier;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.physics.frontier.AdsTransmutationSimulator;
import com.nucleolab.physics.frontier.AdsTransmutationSimulator.*;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.sample.SampleContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.frontier.FrontierContent.*;

/** 1:1 Accelerator-Driven Subcritical System (ADS — CiADS / MYRRHA) Minor-Actinide Transmuter BlockEntity. */
public final class AdsTransmutationBlockEntity extends HallConsole {
    private int beamTenthsMa = 50; // 5.0 mA @ 1.0 GeV
    private int keffThousandths = 970; // 0.970 subcritical!
    private boolean beamTrip = false;
    private boolean visualActive;


    AdsTransmutationBlockEntity(BlockPos pos, BlockState state) {
        super(ADS_ENTITY.get(), pos, state, ADS_MENU, MonumentalKind.ADS_CORE_1TO1, 2);
    }

    public boolean visualActive() { return visualActive; }

    public void configure(double beamMa, double keff, boolean trip) {
        beamTenthsMa = (int) Math.round(Math.clamp(beamMa, 0.0, 15.0) * 10.0);
        keffThousandths = (int) Math.round(Math.clamp(keff, 0.85, 1.00) * 1000.0);
        beamTrip = trip;
        syncVisuals();
        setChanged();
    }

    public boolean runTransmutation(ServerPlayer player) {
        return operate(player);
    }

    @Override protected void clearOperation() { visualActive = false; }

    @Override protected boolean experiment(ServerPlayer player) {
        boolean hasActinide = stack(0).is(MINOR_ACTINIDE_TARGET.get()) || !stack(0).isEmpty();
        var r = AdsTransmutationSimulator.evaluate(new AdsInput(
                beamTenthsMa / 10.0, keffThousandths / 1000.0, true, hasActinide, beamTrip));
        visualActive = r.transmutationQualified();
        if (r.transmutationQualified() && player != null) {
            var cm = SampleContent.sample("cm244").get(SampleContent.COMPONENT.get());
            if (cm != null) GuideProgress.identified(player, cm.identify());
            var kr = SampleContent.sample("kr85").get(SampleContent.COMPONENT.get());
            if (kr != null) GuideProgress.identified(player, kr.identify());
            GuideProgress.observeFrontier(player, 2);
            if (monumentalScale) GuideProgress.observeMonumental1to1(player);
        }
        syncVisuals();
        setChanged();
        return r.transmutationQualified();
    }

    private void syncVisuals() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> beamTrip = !beamTrip;
            case 1 -> keffThousandths = keffThousandths >= 995 ? 950 : (keffThousandths == 970 ? 995 : 970);
            default -> { return false; }
        }
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> beamTenthsMa;
            case 1 -> keffThousandths;
            case 2 -> (beamTrip ? 1 : 0) | (!stack(0).isEmpty() ? 2 : 0) | (monumentalScale ? 4 : 0);
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("Beam", beamTenthsMa);
        tag.putInt("Keff", keffThousandths);
        tag.putBoolean("Trip", beamTrip);
        tag.putBoolean("Vis", visualActive);
        tag.putBoolean("Mon", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        beamTenthsMa = tag.contains("Beam") ? tag.getInt("Beam") : 50;
        keffThousandths = tag.contains("Keff") ? tag.getInt("Keff") : 970;
        beamTrip = tag.getBoolean("Trip");
        visualActive = tag.getBoolean("Vis");
        monumentalScale = tag.getBoolean("Mon");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        tag.putBoolean("Vis", visualActive);
        savePanel(tag);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
