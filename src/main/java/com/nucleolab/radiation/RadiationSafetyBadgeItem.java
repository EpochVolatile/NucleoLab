package com.nucleolab.radiation;

import com.nucleolab.physics.radiation.DoseBreakdown;
import com.nucleolab.physics.radiation.Vec3d;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Personal in-game projection using the same rate and armor as RadiationField.tick. */
public final class RadiationSafetyBadgeItem extends Item {
    public RadiationSafetyBadgeItem() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (!level.isClientSide && level instanceof ServerLevel sl && player instanceof ServerPlayer sp) {
            var armor = RadiationField.armor(sp);
            if (player.isShiftKeyDown()) {
                var transmission = armor.apply(new DoseBreakdown(0, 0, 1, 1));
                player.displayClientMessage(Component.translatable("civ22.nucleolab.badge.alara_rules",
                        armor.exoPieces(), blocked(transmission.gamma()), blocked(transmission.neutron()))
                        .withStyle(ChatFormatting.YELLOW), false);
            } else {
                var pos = new Vec3d(player.getX(), player.getY() + 1, player.getZ());
                var d = armor.apply(RadiationField.at(sl, pos));
                double total = d.total();
                double today = sp.getData(RadiationContent.DAILY_DOSE).on(RadiationField.day(sp));
                double hours = d.hoursToTarget(today, 100);
                String stayStr = hours > 600 ? "> 600 h" : String.format(Locale.ROOT, "%.2f h", hours);
                player.displayClientMessage(Component.translatable("civ22.nucleolab.badge.reading",
                        String.format(Locale.ROOT, "%.2f", total),
                        String.format(Locale.ROOT, "%.2f", d.alpha()),
                        String.format(Locale.ROOT, "%.2f", d.beta()),
                        String.format(Locale.ROOT, "%.2f", d.gamma()),
                        String.format(Locale.ROOT, "%.2f", d.neutron()),
                        String.format(Locale.ROOT, "%.2f", today), stayStr).withStyle(today >= 100 || total > 20.0 ? ChatFormatting.RED : ChatFormatting.AQUA), false);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static String blocked(double transmission) {
        return String.format(Locale.ROOT, "%.2f", (1 - transmission) * 100);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tips, TooltipFlag flag) {
        tips.add(Component.translatable("civ22.nucleolab.badge.tip").withStyle(ChatFormatting.AQUA));
    }
}
