package com.nucleolab.quantumbio;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.quantumbio.ThoriumNuclearClockSimulator;
import com.nucleolab.physics.quantumbio.ThoriumNuclearClockSimulator.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.quantumbio.QuantumBioContent.*;

/** 1:1 11x9x11 Thorium-229 (8.3557 eV, 148.38 nm) VUV Solid-State Nuclear Optical Clock Console. */
public final class ThoriumClockBlockEntity extends HallConsole {
    private int refIdx = 2; // 0=CESIUM, 1=STRONTIUM, 2=THORIUM229
    private boolean vuvComb = true;
    private boolean uhvChamber = true;
    private boolean caf2Host = true;
    private boolean cryo150K = true;

    public ThoriumClockBlockEntity(BlockPos pos, BlockState state) {
        super(NUCLEAR_CLOCK_ENTITY.get(), pos, state, NUCLEAR_CLOCK_MENU,
                MonumentalKind.TH229_NUCLEAR_CLOCK_1TO1, 5);
    }

    public ClockReference reference() {
        var all = ClockReference.values();
        return all[Math.floorMod(refIdx, all.length)];
    }

    public void configure(ClockReference ref, boolean comb, boolean uhv, boolean caf2, boolean cryo) {
        refIdx = ref.ordinal();
        vuvComb = comb;
        uhvChamber = uhv;
        caf2Host = caf2;
        cryo150K = cryo;
        sync();
        setChanged();
    }

    public ClockResult evaluate() {
        return ThoriumNuclearClockSimulator.evaluate(new ClockInput(
                reference(), vuvComb, uhvChamber, caf2Host && mounted() && stack(0).is(QuantumBioContent.TH229_CAF2_CRYSTAL.get()), cryo150K, monumentalScale));
    }

    public boolean lockNuclearComb(ServerPlayer player) {
        return operate(player);
    }

    @Override protected boolean experiment(ServerPlayer player) {
        var res = evaluate();
        sync();
        setChanged();
        if (!res.nuclearLockAchieved()) return false;
        if (player != null) {
            GuideProgress.discoverNuclide(player, "th229");
            GuideProgress.observeQuantumBio(player, 4);
            if (res.gravityHeightMm() < 1.0) GuideProgress.observeQuantumBio(player, 5);
        }
        return true;
    }

    private void sync() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> refIdx = Math.floorMod(refIdx + 1, ClockReference.values().length);
            case 1 -> vuvComb = !vuvComb;
            case 2 -> uhvChamber = !uhvChamber;
            case 3 -> caf2Host = !caf2Host;
            case 4 -> cryo150K = !cryo150K;
            default -> { return false; }
        }
        sync();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return i == 0 ? (Math.floorMod(refIdx, 3) | ((vuvComb ? 1 : 0) << 2)
                | ((uhvChamber ? 1 : 0) << 3) | ((caf2Host ? 1 : 0) << 4)
                | ((cryo150K ? 1 : 0) << 5) | ((monumentalScale ? 1 : 0) << 6)) : 0;
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("Ref", Math.floorMod(refIdx, ClockReference.values().length));
        tag.putBoolean("Comb", vuvComb);
        tag.putBoolean("Uhv", uhvChamber);
        tag.putBoolean("Caf2", caf2Host);
        tag.putBoolean("Cryo", cryo150K);
        tag.putBoolean("Mono", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        if (tag.contains("Ref")) refIdx = Math.floorMod(tag.getInt("Ref"), ClockReference.values().length);
        if (tag.contains("Comb")) vuvComb = tag.getBoolean("Comb");
        if (tag.contains("Uhv")) uhvChamber = tag.getBoolean("Uhv");
        if (tag.contains("Caf2")) caf2Host = tag.getBoolean("Caf2");
        if (tag.contains("Cryo")) cryo150K = tag.getBoolean("Cryo");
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
