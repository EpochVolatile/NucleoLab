package com.nucleolab.fuel;

import com.nucleolab.physics.reactor.CentrifugeCascadeModel;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public final class FuelMaterialItem extends Item {
    private final CentrifugeCascadeModel.Stream stream;

    FuelMaterialItem(CentrifugeCascadeModel.Stream stream) {
        super(new Properties());
        this.stream = stream;
    }

    @Override public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("fuel.nucleolab.stream", String.format(Locale.ROOT, "%.2f%%", 100 * stream.fraction235()),
                String.format(Locale.ROOT, "%.2f%%", 100 * stream.mass())).withStyle(ChatFormatting.AQUA));
        lines.add(Component.translatable(stack.is(FuelContent.PELLET.get()) ? "fuel.nucleolab.use_pellet"
                : "fuel.nucleolab.use_tails").withStyle(ChatFormatting.GRAY));
    }
}
