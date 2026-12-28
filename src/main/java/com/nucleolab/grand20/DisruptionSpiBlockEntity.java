package com.nucleolab.grand20;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.grand20.DisruptionMitigationSimulator;
import com.nucleolab.physics.grand20.DisruptionMitigationSimulator.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.grand20.Grand20Content.*;

/** 1:1 11x9x11 ITER Shattered-Pellet Disruption & Runaway-Electron Mitigation Bay (SPI) Console. */
public final class DisruptionSpiBlockEntity extends HallConsole {
    private int methodIdx = 2; // 0=UNMITIGATED, 1=MASSIVE_GAS_MGI, 2=SHATTERED_PELLET_SPI
    private boolean cryoPellet = true;
    private boolean neonD2Mix = true;
    private boolean fastTrigger = true;

    public DisruptionSpiBlockEntity(BlockPos pos, BlockState state) {
        super(DISRUPTION_SPI_ENTITY.get(), pos, state, DISRUPTION_SPI_MENU,
                MonumentalKind.SPI_MITIGATOR_1TO1, 4);
    }

    public InjectionMethod method() {
        var all = InjectionMethod.values();
        return all[Math.floorMod(methodIdx, all.length)];
    }

    public void configure(InjectionMethod m, boolean cryo, boolean neonMix, boolean trigger) {
        methodIdx = m.ordinal();
        cryoPellet = cryo;
        neonD2Mix = neonMix;
        fastTrigger = trigger;
        sync();
        setChanged();
    }

    public DisruptionResult evaluate() {
        return DisruptionMitigationSimulator.evaluate(new DisruptionInput(
                method(), cryoPellet, neonD2Mix, fastTrigger, monumentalScale));
    }

    public boolean fireMitigationTest(ServerPlayer player) {
        return operate(player);
    }

    @Override protected boolean experiment(ServerPlayer player) {
        var res = evaluate();
        sync();
        setChanged();
        if (!res.vesselProtected()) return false;
        if (player != null) {
            GuideProgress.observeGrand20(player, 4);
            if (res.rosenbluthRatio() >= 1.2) GuideProgress.observeGrand20(player, 5);
        }
        return true;
    }

    private void sync() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> methodIdx = Math.floorMod(methodIdx + 1, InjectionMethod.values().length);
            case 1 -> cryoPellet = !cryoPellet;
            case 2 -> neonD2Mix = !neonD2Mix;
            case 3 -> fastTrigger = !fastTrigger;
            default -> { return false; }
        }
        sync();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return i == 0 ? (Math.floorMod(methodIdx, 3) | ((cryoPellet ? 1 : 0) << 2)
                | ((neonD2Mix ? 1 : 0) << 3) | ((fastTrigger ? 1 : 0) << 4)
                | ((monumentalScale ? 1 : 0) << 5)) : 0;
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("Mth", Math.floorMod(methodIdx, InjectionMethod.values().length));
        tag.putBoolean("Cryo", cryoPellet);
        tag.putBoolean("NeD2", neonD2Mix);
        tag.putBoolean("Trg", fastTrigger);
        tag.putBoolean("Mono", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        if (tag.contains("Mth")) methodIdx = Math.floorMod(tag.getInt("Mth"), InjectionMethod.values().length);
        if (tag.contains("Cryo")) cryoPellet = tag.getBoolean("Cryo");
        if (tag.contains("NeD2")) neonD2Mix = tag.getBoolean("NeD2");
        if (tag.contains("Trg")) fastTrigger = tag.getBoolean("Trg");
        monumentalScale = tag.getBoolean("Mono");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        saveAdditional(tag, r);
        saveHallState(tag);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
