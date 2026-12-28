package com.nucleolab.megascience;

import com.nucleolab.frontier.HallConsole;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.megascience.SpallationSourceSimulator;
import com.nucleolab.physics.megascience.SpallationSourceSimulator.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.megascience.MegascienceContent.*;

/** CSNS / SNS / ESS Spallation Neutron Source (1.6 GeV RCS protons -> Tungsten target -> 20 K H2 TOF Diffraction). */
public final class SpallationSourceBlockEntity extends HallConsole {
    private int energy10GeV = 16; // 1.6 GeV
    private boolean liquidH2On = true;
    private boolean visualPulsing;


    SpallationSourceBlockEntity(BlockPos pos, BlockState state) {
        super(SPALLATION_ENTITY.get(), pos, state, SPALLATION_MENU, MonumentalKind.CSNS_SPALLATION_1TO1, 2);
    }

    public boolean visualPulsing() { return visualPulsing; }

    public void configure(double eGeV, boolean h2Moderator) {
        energy10GeV = (int) Math.round(Math.clamp(eGeV, 0.5, 3.0) * 10.0);
        liquidH2On = h2Moderator;
        setChanged();
    }

    public SpallationResult evaluate() {
        boolean hasTgt = stack(0).is(TUNGSTEN_SPALLATION_TARGET.get());
        boolean hasCryo = liquidH2On && !stack(1).isEmpty();
        return SpallationSourceSimulator.evaluate(new SpallationInput(
                energy10GeV / 10.0, 500.0, hasTgt, hasCryo, facility()==0 ? 20.0 : hallReading(9)));
    }

    public boolean fireSpallation(ServerPlayer player) {
        return operate(player);
    }

    @Override protected void clearOperation() { visualPulsing = false; }

    @Override protected boolean experiment(ServerPlayer player) {
        var r = evaluate();
        visualPulsing = r.tofDiffractionLocked();
        if (r.tofDiffractionLocked() && player != null) {
            GuideProgress.observeMegascience(player, 0);
            if (monumentalScale) GuideProgress.observeMonumental1to1(player);
        }
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        setChanged();
        return r.tofDiffractionLocked();
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> energy10GeV = energy10GeV >= 24 ? 8 : energy10GeV + 4;
            case 1 -> liquidH2On = !liquidH2On;
            default -> { return false; }
        }
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> (liquidH2On ? 1 : 0) | (stack(0).is(TUNGSTEN_SPALLATION_TARGET.get()) ? 2 : 0)
                    | (!stack(1).isEmpty() ? 4 : 0);
            case 1 -> energy10GeV;
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("E10", energy10GeV);
        tag.putBoolean("H2", liquidH2On);
        tag.putBoolean("Vis", visualPulsing);
        tag.putBoolean("Mon", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        energy10GeV = tag.contains("E10") ? tag.getInt("E10") : 16;
        liquidH2On = !tag.contains("H2") || tag.getBoolean("H2");
        visualPulsing = tag.getBoolean("Vis");
        monumentalScale = tag.getBoolean("Mon");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        tag.putBoolean("Vis", visualPulsing);
        savePanel(tag);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
