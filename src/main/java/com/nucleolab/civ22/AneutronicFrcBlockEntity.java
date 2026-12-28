package com.nucleolab.civ22;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.physics.civ22.AneutronicFrcSimulator;
import com.nucleolab.physics.civ22.AneutronicFrcSimulator.*;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.civ22.Civ22Content.*;

/** 1:1 11x9x11 Aneutronic D-He3 / p-B11 Field-Reversed Configuration (FRC) & Direct Electrostatic Converter Console. */
public final class AneutronicFrcBlockEntity extends HallConsole {
    private int fuelIdx = 1; // 0=DT, 1=D-He3, 2=p-B11
    private boolean highBetaMerge = true;
    private boolean directConverter = true;
    private boolean hotIonDecoupling = true;

    public AneutronicFrcBlockEntity(BlockPos pos, BlockState state) {
        super(ANEUTRONIC_FRC_ENTITY.get(), pos, state, ANEUTRONIC_FRC_MENU,
                MonumentalKind.ANEUTRONIC_FRC_1TO1, 4);
    }

    public AneutronicFuel fuel() {
        var all = AneutronicFuel.values();
        return all[Math.floorMod(fuelIdx, all.length)];
    }

    public void configure(AneutronicFuel fuel, boolean highBeta, boolean directConv, boolean hotIon) {
        fuelIdx = fuel.ordinal();
        highBetaMerge = highBeta;
        directConverter = directConv;
        hotIonDecoupling = hotIon;
        sync();
        setChanged();
    }

    public FrcResult evaluate() {
        return AneutronicFrcSimulator.evaluate(new FrcInput(
                fuel(), highBetaMerge, directConverter, hotIonDecoupling, monumentalScale));
    }

    public boolean fireFrcPulse(ServerPlayer player) {
        return operate(player);
    }

    @Override protected boolean experiment(ServerPlayer player) {
        var res = evaluate();
        sync();
        setChanged();
        if (!res.cleanDirectNetGain()) return false;
        if (player != null) {
            GuideProgress.discoverNuclide(player, "he3");
            GuideProgress.observeCiv22(player, fuel() == AneutronicFuel.P_B11_FRC ? 3 : 2);
        }
        return true;
    }

    private void sync() {
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected boolean adjust(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> fuelIdx = Math.floorMod(fuelIdx + 1, AneutronicFuel.values().length);
            case 1 -> highBetaMerge = !highBetaMerge;
            case 2 -> directConverter = !directConverter;
            case 3 -> hotIonDecoupling = !hotIonDecoupling;
            default -> { return false; }
        }
        sync();
        setChanged();
        return true;
    }

    @Override protected int reading(int i) {
        return i == 0 ? (Math.floorMod(fuelIdx, 3)
                | ((highBetaMerge ? 1 : 0) << 2) | ((directConverter ? 1 : 0) << 3)
                | ((hotIonDecoupling ? 1 : 0) << 4) | ((monumentalScale ? 1 : 0) << 5)) : 0;
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("Fuel", Math.floorMod(fuelIdx, AneutronicFuel.values().length));
        tag.putBoolean("Beta", highBetaMerge);
        tag.putBoolean("Dir", directConverter);
        tag.putBoolean("HotI", hotIonDecoupling);
        tag.putBoolean("Mono", monumentalScale);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        if (tag.contains("Fuel")) fuelIdx = Math.floorMod(tag.getInt("Fuel"), AneutronicFuel.values().length);
        if (tag.contains("Beta")) highBetaMerge = tag.getBoolean("Beta");
        if (tag.contains("Dir")) directConverter = tag.getBoolean("Dir");
        if (tag.contains("HotI")) hotIonDecoupling = tag.getBoolean("HotI");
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
