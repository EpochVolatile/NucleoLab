package com.nucleolab.detector;

import com.nucleolab.machine.LabMachine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.detector.DetectorContent.*;

/**
 * Optical Cutting, Grinding, Polishing & BaSO4 Reflector Coating Bench.
 * Transforms rough grown crystal ingots or plastic billets into optically polished elements with
 * diffuse BaSO4 reflection on non-exit faces. (Omitting BaSO4 is permitted to test light loss!)
 */
public final class OpticalPolishingBenchBlockEntity extends LabMachine {
    private int lastStatus; // 0=idle, 1=done_full, 2=done_no_reflector, 3=cracked_warn

    OpticalPolishingBenchBlockEntity(BlockPos pos, BlockState state) {
        super(OPTICAL_ENTITY.get(), pos, state, OPTICAL_MENU);
    }

    public boolean processNow() {
        var in = stack(0);
        if (!in.is(SCINTILLATOR_INGOT.get()) || !stack(2).isEmpty()) return false;
        var data = ScintillatorIngotItem.unpack(in, level.getGameTime());
        boolean coat = stack(1).is(BARIUM_SULFATE_COATING.get());
        items.extractItem(0, 1, false);
        if (coat) items.extractItem(1, 1, false);
        var finished = data.withOpticalFinish(true, coat);
        items.setStackInSlot(2, ScintillatorIngotItem.of(finished));
        lastStatus = finished.cracked() ? 3 : (coat ? 1 : 2);
        setChanged();
        return true;
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        return button == 0 && processNow();
    }

    @Override protected int reading(int index) {
        var in = stack(0);
        boolean hasIngot = in.is(SCINTILLATOR_INGOT.get());
        var data = hasIngot ? ScintillatorIngotItem.data(in) : null;
        return switch (index) {
            case 0 -> hasIngot ? 1 : 0;
            case 1 -> data != null ? (int) Math.round(data.crystalQuality() * 100.0) : 0;
            case 2 -> data != null && data.cracked() ? 1 : 0;
            case 3 -> data != null && data.polished() ? 1 : 0;
            case 4 -> data != null && data.reflectorCoated() ? 1 : 0;
            case 5 -> stack(1).is(BARIUM_SULFATE_COATING.get()) ? 1 : 0;
            case 6 -> lastStatus;
            default -> 0;
        };
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        lastStatus = tag.getInt("lastStatus");
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("lastStatus", lastStatus);
    }
}
