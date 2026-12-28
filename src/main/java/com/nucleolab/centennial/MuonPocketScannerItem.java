package com.nucleolab.centennial;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.guide.NuclearAchievement;
import java.util.List;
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
 * Survival Portable Cosmic-Ray Muon Pocket Hodoscope (15.0.0):
 * Right-click anywhere in the world to count solid rock overburden straight overhead up to build limit,
 * computing authentic meters-water-equivalent (m.w.e.) shielding & attenuated vertical cosmic muon flux (~167 -> <1 µ/m²·s),
 * awarding COSMIC_MUON_SURVEYOR & Exp 99 field-tool progress!
 */
public final class MuonPocketScannerItem extends Item {
    public MuonPocketScannerItem() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            var pos = sp.blockPosition().above(2);
            int solidBlocks = 0;
            int maxY = Math.min(level.getMaxBuildHeight() - 1, pos.getY() + 180);
            for (int y = pos.getY(); y <= maxY; y++) {
                var p = new BlockPos(pos.getX(), y, pos.getZ());
                if (!level.isLoaded(p)) break;
                if (level.getBlockState(p).canOcclude()) solidBlocks++;
            }
            double mwe = solidBlocks * 2.5;
            double flux = 167.0 * Math.exp(-mwe / 65.0);
            GuideProgress.awardAchievement(sp, NuclearAchievement.COSMIC_MUON_SURVEYOR);
            GuideProgress.observeCentennial(sp, 4);
            sp.displayClientMessage(Component.translatable("c15.nucleolab.muon_pocket.read",
                    solidBlocks, String.format("%.0f", mwe), String.format("%.1f", flux)), false);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tips, TooltipFlag flag) {
        tips.add(Component.translatable("c15.nucleolab.muon_pocket.tip").withStyle(ChatFormatting.AQUA));
    }
}
