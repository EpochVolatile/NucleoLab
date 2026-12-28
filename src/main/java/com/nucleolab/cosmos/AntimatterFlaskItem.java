package com.nucleolab.cosmos;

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
 * Survival Portable Magnetic Penning Antimatter Containment Flask (18.0.0):
 * Right-click to inspect cryogenic 4 K Penning-Malmberg magnetic bottle vacuum health (~10^-14 mbar),
 * trapped antihydrogen count, and Einstein E=mc^2 annihilation safety margin!
 */
public final class AntimatterFlaskItem extends Item {
    public AntimatterFlaskItem() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            if (player instanceof ServerPlayer sp) {
                GuideProgress.observeCosmosDome(sp, 6);
            }
            player.displayClientMessage(Component.translatable("c18.nucleolab.flask.read"), false);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tips, TooltipFlag flag) {
        tips.add(Component.translatable("c18.nucleolab.flask.tip").withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
