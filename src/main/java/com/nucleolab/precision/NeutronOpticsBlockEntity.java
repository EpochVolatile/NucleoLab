package com.nucleolab.precision;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.precision.NeutronOpticsSimulator;
import com.nucleolab.physics.precision.NeutronOpticsSimulator.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.precision.PrecisionContent.*;

/** 1:1 11x7x11 Cold-Neutron Scattering & Ni-58 Supermirror SANS Diffractometer Console. */
public final class NeutronOpticsBlockEntity extends HallConsole {
    private int sampleOrdinal = 0;
    private int moderatorTempK = 20;
    private boolean ni58Supermirror = true;
    private boolean spinPolarizer = true;

    public NeutronOpticsBlockEntity(BlockPos pos, BlockState state) {
        super(SANS_ENTITY.get(), pos, state, SANS_MENU,
                MonumentalKind.NEUTRON_SANS_1TO1, 4);
    }

    public void configure(SampleTarget tgt, int tempK, boolean supermirror, boolean spinPol) {
        sampleOrdinal = tgt.ordinal();
        moderatorTempK = Math.clamp(tempK, 15, 400);
        ni58Supermirror = supermirror;
        spinPolarizer = spinPol;
        sync();
        setChanged();
    }

    public SampleTarget holder() {
        var s=stack(1);
        if(s.is(net.minecraft.world.item.Items.HONEY_BOTTLE))return SampleTarget.HYDROGEN_ENZYME;
        if(s.is(net.minecraft.world.item.Items.COPPER_INGOT)||acceptsSample(s,"li7"))return SampleTarget.LI_ION_BATTERY;
        if(s.is(net.minecraft.world.item.Items.AMETHYST_SHARD)||acceptsSample(s,"ni58"))return SampleTarget.SUPERCONDUCTOR_SPIN;
        return null;
    }
    private int sampleIndex(){
        return measuredHall()&&holder()!=null?holder().ordinal():Math.floorMod(sampleOrdinal, SampleTarget.values().length);
    }
    public OpticsResult evaluate() {
        var tgt = SampleTarget.values()[sampleIndex()];
        return NeutronOpticsSimulator.evaluate(new OpticsInput(tgt, moderatorTempK, ni58Supermirror, spinPolarizer, monumentalScale));
    }

    public boolean acquireDiffraction(ServerPlayer player) {
        return operate(player);
    }

    @Override protected boolean experiment(ServerPlayer player) {
        var tgt = SampleTarget.values()[sampleIndex()];
        var res = evaluate();
        sync();
        setChanged();
        if (!res.braggPeakResolved()) return false;
        if (player != null) {
            GuideProgress.discoverNuclide(player, "ni58");
            GuideProgress.discoverNuclide(player, "b10");
            GuideProgress.observePrecisionFrontier(player, 0);
            if (tgt == SampleTarget.SUPERCONDUCTOR_SPIN && res.spinContrastLocked()) {
                GuideProgress.observePrecisionFrontier(player, 1);
            }
        }
        return true;
    }

    private void sync() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> sampleOrdinal = (sampleOrdinal + 1) % SampleTarget.values().length;
            case 1 -> moderatorTempK = moderatorTempK <= 35 ? 300 : 20;
            case 2 -> ni58Supermirror = !ni58Supermirror;
            case 3 -> spinPolarizer = !spinPolarizer;
            default -> { return false; }
        }
        sync();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> (ni58Supermirror ? 1 : 0) | (spinPolarizer ? 2 : 0) | (monumentalScale ? 4 : 0);
            case 1 -> sampleIndex();
            case 2 -> moderatorTempK;
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("Smp", sampleOrdinal);
        tag.putInt("Tmp", moderatorTempK);
        tag.putBoolean("Ni", ni58Supermirror);
        tag.putBoolean("Pol", spinPolarizer);
        tag.putBoolean("Mono", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        if (tag.contains("Smp")) sampleOrdinal = Math.floorMod(tag.getInt("Smp"), SampleTarget.values().length);
        if (tag.contains("Tmp")) moderatorTempK = Math.clamp(tag.getInt("Tmp"), 15, 400);
        if (tag.contains("Ni")) ni58Supermirror = tag.getBoolean("Ni");
        if (tag.contains("Pol")) spinPolarizer = tag.getBoolean("Pol");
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
