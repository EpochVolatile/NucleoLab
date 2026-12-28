package com.nucleolab.quantumbio;

import com.nucleolab.frontier.FrontierContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.precision.PrecisionContent;
import com.nucleolab.quantum.QuantumContent;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * Survival 5-Gauss Superconducting Stray-Field Magnetometer Wand (21.0.0):
 * Chunk-safe +-12 m dipole stray-field scanner computing realistic 1/r^3 magnetic field (Gauss)
 * around MRI bores, superconducting tokamak solenoids, Penning traps, and Muon g-2 magnets,
 * alerting players when inside the real 5-Gauss (0.5 mT) ferromagnetic missile exclusion zone!
 */
public final class GaussMagnetometerItem extends Item {
    public GaussMagnetometerItem() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            BlockPos origin = player.blockPosition();
            double gauss = 0.50; // Earth geomagnetic background ~0.5 Gauss!
            var cursor = new BlockPos.MutableBlockPos();
            for (int dx = -12; dx <= 12; dx++) {
                for (int dy = -6; dy <= 8; dy++) {
                    for (int dz = -12; dz <= 12; dz++) {
                        cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                        if (!level.isLoaded(cursor)) continue;
                        var b = level.getBlockState(cursor).getBlock();
                        if (b == QuantumBioContent.SUPERCONDUCTING_MRI_BORE.get()
                                || b == FrontierContent.SOLENOID_CRYOSTAT_RING.get()
                                || b == QuantumContent.PENNING_ELECTRODE_RING.get()
                                || b == PrecisionContent.MUON_STORAGE_MAGNET.get()) {
                            double r = Math.max(1.2, Math.sqrt(dx * dx + dy * dy + dz * dz));
                            gauss += 180.0 / (r * r * r);
                        }
                    }
                }
            }
            if (player instanceof ServerPlayer sp) {
                GuideProgress.observeQuantumBio(sp, 6);
            }
            boolean over5G = gauss >= 5.0;
            player.displayClientMessage(Component.translatable(
                    over5G ? "q21.nucleolab.mag.warn_5g" : "q21.nucleolab.mag.safe",
                    String.format(Locale.ROOT, "%.2f", gauss)), false);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tips, TooltipFlag flag) {
        tips.add(Component.translatable("q21.nucleolab.mag.tip").withStyle(ChatFormatting.AQUA));
    }
}
