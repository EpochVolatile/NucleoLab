package com.nucleolab.engfrontier;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.radiation.RadiationContent;
import java.util.List;
import java.util.Locale;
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
 * Survival Digital ALARA Wristwatch Dosimeter (19.0.0):
 * Right-click anywhere to read live ambient dose rate (uSv/h), cumulative absorbed dose (mSv),
 * and remaining ICRP annual public (1.0 mSv) / occupational (20.0 mSv) ALARA safety margin!
 */
public final class RadDosimeterWatchItem extends Item {
    public RadDosimeterWatchItem() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            var rad = player.getData(RadiationContent.RADIATION);
            double rateUSvH = rad.rate().total();
            double cumMSv = rad.cumulative();
            double pubRemPct = Math.clamp((1.0 - cumMSv / 1.0) * 100.0, 0.0, 100.0);
            double occRemPct = Math.clamp((1.0 - cumMSv / 20.0) * 100.0, 0.0, 100.0);
            if (player instanceof ServerPlayer sp) {
                GuideProgress.observeEngFrontier(sp, 6);
            }
            player.displayClientMessage(Component.translatable("e19.nucleolab.watch.read",
                    String.format(Locale.ROOT, "%.2f", rateUSvH),
                    String.format(Locale.ROOT, "%.4f", cumMSv),
                    String.format(Locale.ROOT, "%.1f", pubRemPct),
                    String.format(Locale.ROOT, "%.1f", occRemPct)), false);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tips, TooltipFlag flag) {
        tips.add(Component.translatable("e19.nucleolab.watch.tip").withStyle(ChatFormatting.AQUA));
    }
}
