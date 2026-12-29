package com.nucleolab.detector;

import com.nucleolab.machine.LabMachine;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

import static com.nucleolab.detector.DetectorContent.*;

/** One sample in the operator's main hand. The ordinary machine inventory owns it at all other times. */
public final class SampleHandoff {
    private SampleHandoff() {}

    public static boolean accepts(LabMachine bench, ItemStack sample) {
        if (bench instanceof SemiconductorFabBenchBlockEntity)
            return sample.is(SC_CVD_DIAMOND_WAFER.get()) || sample.is(POLY_CVD_DIAMOND_WAFER.get());
        return (bench instanceof OpticalPolishingBenchBlockEntity || bench instanceof GloveboxAssemblyBenchBlockEntity)
                && sample.is(SCINTILLATOR_INGOT.get());
    }

    public static boolean reachable(ServerPlayer player, LabMachine bench) {
        var level = player.serverLevel();
        BlockPos pos = bench.getBlockPos();
        return player.mayBuild() && !player.isSpectator() && level==bench.getLevel() && !bench.isRemoved()
                && player.canInteractWithBlock(pos,0) && level.isLoaded(pos) && level.mayInteract(player,pos)
                && level.getBlockEntity(pos)==bench;
    }

    /** Called only on the logical server. Never insert past a filled or filtered port. */
    public static void load(ServerPlayer user, LabMachine bench) {
        var held=user.getMainHandItem();
        if (!accepts(bench,held) || !reachable(user,bench)) return;
        var inventory=bench.inventory();
        if (!inventory.getStackInSlot(0).isEmpty() || !inventory.insertItem(0,held.copyWithCount(1),false).isEmpty()) {
            status(user,"occupied");
            return;
        }
        held.shrink(1);
        user.getInventory().setChanged();
        status(user,"loaded");
    }

    /** Empty-handed crouch-click. Inputs and other machine types retain their existing behavior. */
    public static boolean collect(ServerPlayer user, LabMachine bench) {
        if (!user.isShiftKeyDown() || !user.getMainHandItem().isEmpty() || !user.getOffhandItem().isEmpty()) return false;
        int slot = switch (bench) {
            case CrystalFurnaceControllerBlockEntity c -> 3;
            case CvdReactorBlockEntity c -> 2;
            case OpticalPolishingBenchBlockEntity p -> 2;
            default -> -1;
        };
        if (slot<0) return false;
        if (!reachable(user,bench)) return true;
        var out=bench.inventory().extractItem(slot,1,false);
        if(out.isEmpty()) {
            status(user,"waiting");
            return true;
        }
        user.setItemInHand(InteractionHand.MAIN_HAND,out);
        user.getInventory().setChanged();
        status(user,bench instanceof CrystalFurnaceControllerBlockEntity?"polish":
                bench instanceof OpticalPolishingBenchBlockEntity?"seal":"fab");
        return true;
    }

    private static void status(ServerPlayer player,String key) {
        player.displayClientMessage(Component.translatable("detector.nucleolab.carry."+key),true);
    }
}
