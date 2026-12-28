package com.nucleolab.fuel;

import com.nucleolab.physics.reactor.DecayHeatModel;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public final class SpentFuelAssemblyItem extends Item {
    SpentFuelAssemblyItem() {
        super(new Properties().stacksTo(1).component(FuelContent.HEAT.get(), DecayHeatModel.INITIAL));
    }

    public static double heat(ItemStack stack) {
        return stack.getOrDefault(FuelContent.HEAT.get(), DecayHeatModel.INITIAL);
    }

    public static boolean cooled(ItemStack stack) {
        return stack.is(FuelContent.SPENT.get()) && DecayHeatModel.stage(heat(stack)) == DecayHeatModel.Stage.COOLED;
    }

    public static Component state(double heat) {
        return Component.translatable("fuel.nucleolab." + DecayHeatModel.stage(heat).name().toLowerCase(Locale.ROOT));
    }

    @Override public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        double heat = heat(stack);
        lines.add(Component.translatable("fuel.nucleolab.heat", state(heat), String.format(Locale.ROOT, "%.2f%%", 100 * heat))
                .withStyle(cooled(stack) ? ChatFormatting.AQUA : ChatFormatting.GOLD));
        lines.add(Component.translatable(cooled(stack) ? "fuel.nucleolab.to_kiln"
                : "fuel.nucleolab.to_rack").withStyle(ChatFormatting.GRAY));
    }
}
