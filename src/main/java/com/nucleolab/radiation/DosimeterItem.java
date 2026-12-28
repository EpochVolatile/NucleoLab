package com.nucleolab.radiation;

import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import static com.nucleolab.radiation.RadiationContent.*;

public final class DosimeterItem extends Item {
    public DosimeterItem() {
        super(new Properties().stacksTo(1).component(DOSE.get(), 0.0));
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean selected) {
        if (!level.isClientSide && entity instanceof Player player && player.tickCount % RadiationField.INTERVAL == 0) {
            var rate = player.getData(RADIATION).rate();
            stack.set(DOSE.get(), stack.getOrDefault(DOSE.get(), 0.0) + rate.doseForSeconds(RadiationField.INTERVAL / 20.0));
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            if (player.isShiftKeyDown()) {
                stack.set(DOSE.get(), 0.0);
                player.displayClientMessage(Component.translatable("meter.nucleolab.reset"), true);
            } else player.displayClientMessage(reading(stack), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    public static Component reading(ItemStack stack) {
        return Component.translatable("meter.nucleolab.dose",
                String.format(Locale.ROOT, "%.5f", stack.getOrDefault(DOSE.get(), 0.0)));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(reading(stack));
        lines.add(Component.translatable("meter.nucleolab.reset_hint"));
    }
}
