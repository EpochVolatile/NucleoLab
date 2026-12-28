package com.nucleolab.cosmos;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.physics.cosmos.SolarCoreFusionSimulator;
import com.nucleolab.physics.cosmos.SolarCoreFusionSimulator.*;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.cosmos.CosmosContent.*;

/** 1:1 11x9x11 Borexino Solar Core pp-Chain & CNO Catalytic Fusion Observatory Console. */
public final class SolarCoreBlockEntity extends HallConsole {
    private int coreTempMK = 16;
    private boolean ultraPureScint = true;
    private boolean carbonCatalyst = true;

    public SolarCoreBlockEntity(BlockPos pos, BlockState state) {
        super(SOLAR_CORE_ENTITY.get(), pos, state, SOLAR_CORE_MENU,
                MonumentalKind.SOLAR_CORE_1TO1, 3);
    }

    public void configure(int tempMK, boolean pureScint, boolean cnoCatalyst) {
        coreTempMK = Math.clamp(tempMK, 8, 35);
        ultraPureScint = pureScint;
        carbonCatalyst = cnoCatalyst;
        sync();
        setChanged();
    }

    public SolarResult evaluate() {
        return SolarCoreFusionSimulator.evaluate(new SolarInput(coreTempMK, ultraPureScint, carbonCatalyst, monumentalScale));
    }

    public boolean measureSolarNeutrinos(ServerPlayer player) {
        return operate(player);
    }

    @Override protected boolean experiment(ServerPlayer player) {
        var res = evaluate();
        sync();
        setChanged();
        if (!res.ppChainVerified() && !res.cnoCycleVerified()) return false;
        if (player != null) {
            GuideProgress.discoverNuclide(player, "be7");
            if (res.ppChainVerified()) GuideProgress.observeCosmosDome(player, 4);
            if (res.cnoCycleVerified() && res.cnoPowerFractionPct() > 50.0) GuideProgress.observeCosmosDome(player, 5);
        }
        return true;
    }

    private void sync() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> coreTempMK = coreTempMK >= 22 ? 16 : 24;
            case 1 -> ultraPureScint = !ultraPureScint;
            case 2 -> carbonCatalyst = !carbonCatalyst;
            default -> { return false; }
        }
        sync();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> (ultraPureScint ? 1 : 0) | (carbonCatalyst ? 2 : 0) | (monumentalScale ? 4 : 0);
            case 1 -> coreTempMK;
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("Tmp", coreTempMK);
        tag.putBoolean("Pur", ultraPureScint);
        tag.putBoolean("Cno", carbonCatalyst);
        tag.putBoolean("Mono", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        if (tag.contains("Tmp")) coreTempMK = Math.clamp(tag.getInt("Tmp"), 8, 35);
        if (tag.contains("Pur")) ultraPureScint = tag.getBoolean("Pur");
        if (tag.contains("Cno")) carbonCatalyst = tag.getBoolean("Cno");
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
