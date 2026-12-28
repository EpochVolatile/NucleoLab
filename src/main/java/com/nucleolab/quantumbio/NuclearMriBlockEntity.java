package com.nucleolab.quantumbio;

import com.nucleolab.LabSounds;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.quantumbio.NuclearMriSimulator;
import com.nucleolab.physics.quantumbio.NuclearMriSimulator.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.quantumbio.QuantumBioContent.*;

/** 1:1 11x9x11 3.0 Tesla Superconducting MRI / NMR Scanner Suite Console (Non-Ionizing 1H Larmor Precession!). */
public final class NuclearMriBlockEntity extends HallConsole {
    private static final double[] FIELDS = {1.5, 3.0, 7.0};
    private int seqIdx = 0;   // 0=T1, 1=T2, 2=PD
    private int fieldIdx = 1; // 1=3.0 T
    private boolean lhe4K = true;
    private boolean rfCage = true;
    private boolean ferroClear = true;

    public NuclearMriBlockEntity(BlockPos pos, BlockState state) {
        super(MRI_NMR_ENTITY.get(), pos, state, MRI_NMR_MENU,
                MonumentalKind.MRI_3T_SUITE_1TO1, 5);
    }

    public PulseSequence sequence() {
        var all = PulseSequence.values();
        return all[Math.floorMod(seqIdx, all.length)];
    }

    public double fieldTesla() {
        return FIELDS[Math.floorMod(fieldIdx, FIELDS.length)];
    }

    public void configure(PulseSequence seq, double tesla, boolean he, boolean cage, boolean ferro) {
        seqIdx = seq.ordinal();
        fieldIdx = tesla < 2.2 ? 0 : (tesla > 5.0 ? 2 : 1);
        lhe4K = he;
        rfCage = cage;
        ferroClear = ferro;
        sync();
        setChanged();
    }

    public int interlock() { return !lhe4K?1:!rfCage?2:!ferroClear?3:0; }

    public MriResult evaluate() {
        return NuclearMriSimulator.evaluate(new MriInput(
                sequence(), fieldTesla(), lhe4K, rfCage, ferroClear, monumentalScale));
    }

    public boolean acquireMriScan(ServerPlayer player) {
        return operate(player);
    }

    @Override protected boolean experiment(ServerPlayer player) {
        var res = evaluate();
        sync();
        setChanged();
        if (!res.scanDiagnostic()) return false;
        LabSounds.play(this, LabSounds.MRI);
        if (player != null) {
            com.nucleolab.oncology.Treatment.image(player,this);
            GuideProgress.discoverNuclide(player, "h1");
            GuideProgress.observeQuantumBio(player, sequence() == PulseSequence.T2_WEIGHTED ? 1 : 0);
        }
        return true;
    }

    private void sync() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> seqIdx = Math.floorMod(seqIdx + 1, PulseSequence.values().length);
            case 1 -> fieldIdx = Math.floorMod(fieldIdx + 1, FIELDS.length);
            case 2 -> lhe4K = !lhe4K;
            case 3 -> rfCage = !rfCage;
            case 4 -> ferroClear = !ferroClear;
            default -> { return false; }
        }
        sync();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return i == 0 ? (Math.floorMod(seqIdx, 3) | (Math.floorMod(fieldIdx, 3) << 2)
                | ((lhe4K ? 1 : 0) << 4) | ((rfCage ? 1 : 0) << 5)
                | ((ferroClear ? 1 : 0) << 6) | ((monumentalScale ? 1 : 0) << 7)) : 0;
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("Seq", Math.floorMod(seqIdx, PulseSequence.values().length));
        tag.putInt("Fld", Math.floorMod(fieldIdx, FIELDS.length));
        tag.putBoolean("LHe", lhe4K);
        tag.putBoolean("Cage", rfCage);
        tag.putBoolean("Ferro", ferroClear);
        tag.putBoolean("Mono", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        if (tag.contains("Seq")) seqIdx = Math.floorMod(tag.getInt("Seq"), PulseSequence.values().length);
        if (tag.contains("Fld")) fieldIdx = Math.floorMod(tag.getInt("Fld"), FIELDS.length);
        if (tag.contains("LHe")) lhe4K = tag.getBoolean("LHe");
        if (tag.contains("Cage")) rfCage = tag.getBoolean("Cage");
        if (tag.contains("Ferro")) ferroClear = tag.getBoolean("Ferro");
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
