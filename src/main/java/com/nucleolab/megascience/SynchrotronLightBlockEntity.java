package com.nucleolab.megascience;

import com.nucleolab.frontier.HallConsole;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.megascience.SynchrotronLightSimulator;
import com.nucleolab.physics.megascience.SynchrotronLightSimulator.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.megascience.MegascienceContent.*;

/** SSRF / HEPS Synchrotron Light Source & XFEL Beamline Station (Undulator/Wiggler + Si(111) Bragg Monochromator). */
public final class SynchrotronLightBlockEntity extends HallConsole {
    private int deviceOrdinal = 0; // 0=UNDULATOR, 1=WIGGLER, 2=XFEL_SASE
    private int braggAngleDeg = 12;
    private boolean monoAligned = true;
    private boolean visualShining;


    SynchrotronLightBlockEntity(BlockPos pos, BlockState state) {
        super(LIGHT_SOURCE_ENTITY.get(), pos, state, LIGHT_SOURCE_MENU, MonumentalKind.SSRF_UNDULATOR_1TO1, 3);
    }

    public boolean visualShining() { return visualShining; }

    public void configure(InsertionDevice dev, int angleDeg, boolean aligned) {
        deviceOrdinal = dev.ordinal();
        braggAngleDeg = Math.clamp(angleDeg, 5, 45);
        monoAligned = aligned;
        setChanged();
    }

    public LightSourceResult evaluate() {
        var devs = InsertionDevice.values();
        var dev = devs[Math.floorMod(deviceOrdinal, devs.length)];
        double eGeV = dev == InsertionDevice.XFEL_SASE ? 8.0 : 3.5;
        return SynchrotronLightSimulator.evaluate(new LightSourceInput(
                eGeV, dev, stack(0).is(UNDULATOR_MAGNET_ARRAY.get()), braggAngleDeg, monoAligned));
    }

    public boolean resolveCrystal(ServerPlayer player) {
        return operate(player);
    }

    @Override protected void clearOperation() { visualShining = false; }

    @Override protected boolean experiment(ServerPlayer player) {
        var r = evaluate();
        visualShining = r.crystalStructureResolved();
        if (r.crystalStructureResolved() && player != null) {
            GuideProgress.observeMegascience(player, 1);
            if (monumentalScale) GuideProgress.observeMonumental1to1(player);
        }
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        setChanged();
        return r.crystalStructureResolved();
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> deviceOrdinal = (deviceOrdinal + 1) % 3;
            case 1 -> braggAngleDeg = braggAngleDeg >= 30 ? 8 : braggAngleDeg + 4;
            case 2 -> monoAligned = !monoAligned;
            default -> { return false; }
        }
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> deviceOrdinal;
            case 1 -> braggAngleDeg;
            case 2 -> (monoAligned ? 1 : 0) | (stack(0).is(UNDULATOR_MAGNET_ARRAY.get()) ? 2 : 0);
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("Dev", deviceOrdinal);
        tag.putInt("Ang", braggAngleDeg);
        tag.putBoolean("Mono", monoAligned);
        tag.putBoolean("Vis", visualShining);
        tag.putBoolean("Mon", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        deviceOrdinal = tag.getInt("Dev");
        braggAngleDeg = tag.contains("Ang") ? tag.getInt("Ang") : 12;
        monoAligned = !tag.contains("Mono") || tag.getBoolean("Mono");
        visualShining = tag.getBoolean("Vis");
        monumentalScale = tag.getBoolean("Mon");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        tag.putBoolean("Vis", visualShining);
        savePanel(tag);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
