package com.nucleolab.advanced;

import com.nucleolab.detector.DetectorContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.advanced.UpstreamProcessSimulator;
import com.nucleolab.physics.advanced.UpstreamProcessSimulator.SiliconGrowthMethod;
import com.nucleolab.physics.advanced.UpstreamProcessSimulator.SiliconPullResult;
import com.nucleolab.physics.advanced.UpstreamProcessSimulator.ZoneRefiningResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.advanced.AdvancedContent.*;

/**
 * Upstream Semiconductor Crystal Purification Furnace:
 *  - Mode 0: 12N Germanium Zone Refining (RF induction passes 1..12 + impure tail crop -> hpge_12n_ingot!)
 *  - Mode 1: Quartz-Crucible Czochralski Silicon (CZ -> oxygen ~1e18 cm^-3, ~15 Ohm*cm -> n_type_silicon_wafer)
 *  - Mode 2: Crucible-Free Float-Zone Silicon (FZ -> ~12,000 Ohm*cm intrinsic -> high_resistivity_silicon_wafer)
 */
public final class ZoneRefiningBlockEntity extends LabMachine {
    private int mode = 0; // 0=Ge Zone Refining, 1=CZ Si, 2=FZ Si
    private int passes = 9;
    private boolean tailCropped = true;
    private int visualMode;
    private boolean visualHot;

    ZoneRefiningBlockEntity(BlockPos pos, BlockState state) {
        super(ZONE_REFINING_ENTITY.get(), pos, state, ZONE_REFINING_MENU);
    }

    public int mode() { return mode; }
    public int passes() { return passes; }
    public boolean tailCropped() { return tailCropped; }
    public int visualMode() { return visualMode; }
    public boolean visualHot() { return visualHot; }

    public void configure(int nextMode, int nextPasses, boolean cropTail) {
        mode = Math.floorMod(nextMode, 3);
        passes = Math.clamp(nextPasses, 1, 12);
        tailCropped = cropTail;
        syncVisuals();
        setChanged();
    }

    public ZoneRefiningResult evaluateGe() {
        return UpstreamProcessSimulator.evaluateZoneRefining(passes, tailCropped);
    }

    public SiliconPullResult evaluateSi() {
        return UpstreamProcessSimulator.evaluateSiliconGrowth(
                mode == 2 ? SiliconGrowthMethod.FZ_CRUCIBLE_FREE : SiliconGrowthMethod.CZ_QUARTZ_CRUCIBLE);
    }

    public boolean runProcess(ServerPlayer player) {
        if (!stack(1).isEmpty()) return false;
        if (mode == 0) {
            if (!stack(0).is(RAW_GE_6N_INGOT.get())) return false;
            var res = evaluateGe();
            if (!res.hpgeGrade12N()) return false;
            items.extractItem(0, 1, false);
            items.setStackInSlot(1, HPGE_12N_INGOT.toStack());
        } else {
            if (!stack(0).is(POLYSILICON_ROD.get())) return false;
            items.extractItem(0, 1, false);
            ItemStack out = mode == 2
                    ? DetectorContent.HIGH_RESISTIVITY_SILICON_WAFER.toStack(2)
                    : DetectorContent.N_TYPE_SILICON_WAFER.toStack(2);
            items.setStackInSlot(1, out);
        }
        GuideProgress.observeZoneRefining(player, true);
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> mode = (mode + 1) % 3;
            case 1 -> passes = Math.max(1, passes - 1);
            case 2 -> passes = Math.min(12, passes + 1);
            case 3 -> tailCropped = !tailCropped;
            case 4 -> { return runProcess(player); }
            default -> { return false; }
        }
        GuideProgress.observeZoneRefining(player, true);
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected int reading(int index) {
        var ge = evaluateGe();
        return switch (index) {
            case 0 -> mode;
            case 1 -> passes;
            case 2 -> tailCropped ? 1 : 0;
            case 3 -> (int) Math.round(ge.purityNines() * 100.0);
            case 4 -> ge.hpgeGrade12N() ? 1 : 0;
            default -> 0;
        };
    }

    private void syncVisuals() {
        visualMode = mode;
        visualHot = !stack(0).isEmpty();
        if (level instanceof ServerLevel server) {
            server.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override protected void slotChanged(int slot) {
        syncVisuals();
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var tag = super.getUpdateTag(registries);
        tag.putInt("vm", visualMode);
        tag.putBoolean("vh", visualHot);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("m", mode);
        tag.putInt("p", passes);
        tag.putBoolean("tc", tailCropped);
        tag.putInt("vm", visualMode);
        tag.putBoolean("vh", visualHot);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        mode = tag.getInt("m");
        if (tag.contains("p")) passes = tag.getInt("p");
        tailCropped = !tag.contains("tc") || tag.getBoolean("tc");
        visualMode = tag.getInt("vm");
        visualHot = tag.getBoolean("vh");
    }
}
