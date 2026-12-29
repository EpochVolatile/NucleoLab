package com.nucleolab.isotope;

import com.nucleolab.field.FieldItem;
import com.nucleolab.physics.apps.SourceModel;
import com.nucleolab.physics.apps.SourceModel.Family;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import static com.nucleolab.isotope.Isotopes.*;

public final class LotItem extends FieldItem {
    LotItem() { super(new Properties().stacksTo(1)); }

    @Override public Component getName(ItemStack stack) {
        var lot = SourceLot.read(stack);
        if (lot != null && !module(stack))
            return Component.literal(lot.isotope().label() + " · ").append(super.getName(stack));
        return super.getName(stack);
    }

    @Override public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        var lot = SourceLot.read(stack);
        if (lot == null) {
            lines.add(text("invalid").withStyle(ChatFormatting.RED));
            return;
        }
        var isotope = lot.isotope();
        lines.add(text("batch", lot.tag(), isotope.label()).withStyle(ChatFormatting.AQUA));
        lines.add(text("life", isotope.physicalHalfLife(), (int) isotope.gameSeconds()));
        String usage;
        if (stack.is(RETURN.get())) usage = "seal";
        else if (module(stack)) usage = isotope.family == Family.DIRECT ? "portable" : "dock";
        else usage = switch (isotope.family) {
            case DIRECT -> "junction";
            case THERMAL -> "couple";
            case TRANSMISSION -> "gauge";
        };
        lines.add(text("route." + usage).withStyle(ChatFormatting.GOLD));
        lines.add(text("inspect").withStyle(ChatFormatting.GRAY));
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        var lot = SourceLot.read(stack);
        if (lot == null) return InteractionResultHolder.fail(stack);
        if (!level.isClientSide) {
            double f = lot.remaining(level.getGameTime());
            if (player instanceof net.minecraft.server.level.ServerPlayer user && !user.isSpectator()) {
                if (stack.is(RETURN.get())) award(user, "trace");
                if (module(stack) && f >= SourceModel.MINIMUM) award(user, "cell");
            }
            player.sendSystemMessage(text("reading", lot.tag(), lot.isotope().label(),
                    String.format(Locale.ROOT, "%.2f", 100 * f)));
            if (f < SourceModel.MINIMUM) player.sendSystemMessage(text("state.low"));
            else if (module(stack)) {
                player.sendSystemMessage(text("output", String.format(Locale.ROOT, "%.4f", lot.isotope().fe(f))));
                if (lot.isotope().family == Family.DIRECT)
                    player.sendSystemMessage(text(portable(stack, level.getGameTime()) ? "field.on" : "field.off"));
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
