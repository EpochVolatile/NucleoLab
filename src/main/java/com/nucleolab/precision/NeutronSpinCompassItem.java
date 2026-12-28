package com.nucleolab.precision;

import com.nucleolab.frontier.FrontierContent;
import com.nucleolab.guide.GuideProgress;
import java.util.List;
import net.minecraft.ChatFormatting;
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
 * Survival Portable Magnetic-Field & Neutron-Spin Compass (17.0.0):
 * Right-click anywhere to scan nearby superconducting magnets (Tesla field estimate) & neutron guides
 * and measure Larmor spin-precession frequency!
 */
public final class NeutronSpinCompassItem extends Item {
    public NeutronSpinCompassItem() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            var center = player.blockPosition();
            int magBlocks = 0;
            for (int dx = -6; dx <= 6; dx++) {
                for (int dy = -3; dy <= 5; dy++) {
                    for (int dz = -6; dz <= 6; dz++) {
                        var pos = center.offset(dx, dy, dz);
                        if (!level.isLoaded(pos)) continue;
                        var b = level.getBlockState(pos).getBlock();
                        if (b == PrecisionContent.MUON_STORAGE_MAGNET.get()
                                || b == PrecisionContent.UCN_MAGNETIC_TRAP_COIL.get()
                                || b == FrontierContent.SOLENOID_CRYOSTAT_RING.get()
                                || b == FrontierContent.SUPERCONDUCTING_BENDING_MAGNET.get()) {
                            magBlocks++;
                        }
                    }
                }
            }
            double fieldTesla = magBlocks > 0 ? Math.min(12.0, 0.35 + magBlocks * 0.085) : 0.00005; // Earth's 50 uT baseline!
            double larmorMHz = fieldTesla * 29.1647; // Neutron gyromagnetic ratio = 29.1647 MHz/T!
            if (player instanceof ServerPlayer sp) {
                GuideProgress.observePrecisionFrontier(sp, 6);
            }
            player.displayClientMessage(Component.translatable("p17.nucleolab.compass.read",
                    String.format("%.4f", fieldTesla), String.format("%.2f", larmorMHz), magBlocks), false);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tips, TooltipFlag flag) {
        tips.add(Component.translatable("p17.nucleolab.compass.tip").withStyle(ChatFormatting.AQUA));
    }
}
