package com.nucleolab.particle;

import com.nucleolab.physics.particle.CyclotronModel.Target;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public final class TargetItem extends Item {
    public final Target target;

    public TargetItem(Target target) {
        super(new Item.Properties());
        this.target = target;
    }

    @Override public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.literal(target.reaction).withStyle(ChatFormatting.AQUA));
        lines.add(Component.translatable("cyclotron.nucleolab.minimum", target.gameMinimumMeV)
                .withStyle(ChatFormatting.GRAY));
    }
}
