package com.nucleolab.quantumbio;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.quantumbio.RadiobiologyLetSimulator;
import com.nucleolab.physics.quantumbio.RadiobiologyLetSimulator.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.quantumbio.QuantumBioContent.*;

/** 1:1 11x9x11 Heavy-Ion Radiobiology & DNA LET/RBE/OER Microbeam Chamber Console. */
public final class RadiobiologyLabBlockEntity extends HallConsole {
    private int beamIdx = 2; // 0=GAMMA, 1=PROTON, 2=CARBON12, 3=ALPHA
    private boolean hypoxic = true;
    private boolean fractionated = true;
    private boolean repair24h = true;

    public RadiobiologyLabBlockEntity(BlockPos pos, BlockState state) {
        super(RADIOBIOLOGY_ENTITY.get(), pos, state, RADIOBIOLOGY_MENU,
                MonumentalKind.RADIOBIOLOGY_LAB_1TO1, 4);
    }

    public RadiationBeam beam() {
        var all = RadiationBeam.values();
        return all[Math.floorMod(beamIdx, all.length)];
    }

    public void configure(RadiationBeam b, boolean hyp, boolean frac, boolean rep) {
        beamIdx = b.ordinal();
        hypoxic = hyp;
        fractionated = frac;
        repair24h = rep;
        sync();
        setChanged();
    }

    public BioResult evaluate() {
        return RadiobiologyLetSimulator.evaluate(new BioInput(
                beam(), hypoxic, fractionated, repair24h, monumentalScale));
    }

    public boolean runSurvivalAssay(ServerPlayer player) {
        return operate(player);
    }

    @Override protected boolean experiment(ServerPlayer player) {
        var res = evaluate();
        sync();
        setChanged();
        if (!res.therapeuticWindowPassed()) return false;
        if (player != null) {
            GuideProgress.discoverNuclide(player, "c12");
            GuideProgress.observeQuantumBio(player, 2);
            if (hypoxic && (beam() == RadiationBeam.CARBON12_ION || beam() == RadiationBeam.ALPHA_225AC)) {
                GuideProgress.observeQuantumBio(player, 3);
            }
        }
        return true;
    }

    private void sync() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> beamIdx = Math.floorMod(beamIdx + 1, RadiationBeam.values().length);
            case 1 -> hypoxic = !hypoxic;
            case 2 -> fractionated = !fractionated;
            case 3 -> repair24h = !repair24h;
            default -> { return false; }
        }
        sync();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return i == 0 ? (Math.floorMod(beamIdx, 4) | ((hypoxic ? 1 : 0) << 2)
                | ((fractionated ? 1 : 0) << 3) | ((repair24h ? 1 : 0) << 4)
                | ((monumentalScale ? 1 : 0) << 5)) : 0;
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("Bm", Math.floorMod(beamIdx, RadiationBeam.values().length));
        tag.putBoolean("Hyp", hypoxic);
        tag.putBoolean("Frc", fractionated);
        tag.putBoolean("Rep", repair24h);
        tag.putBoolean("Mono", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        if (tag.contains("Bm")) beamIdx = Math.floorMod(tag.getInt("Bm"), RadiationBeam.values().length);
        if (tag.contains("Hyp")) hypoxic = tag.getBoolean("Hyp");
        if (tag.contains("Frc")) fractionated = tag.getBoolean("Frc");
        if (tag.contains("Rep")) repair24h = tag.getBoolean("Rep");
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
