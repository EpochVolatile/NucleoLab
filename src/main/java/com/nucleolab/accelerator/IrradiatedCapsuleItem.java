package com.nucleolab.accelerator;

import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Sealed irradiated target capsule produced by a Reactor Rabbit Port or High-Flux Accelerator Target Station. */
public final class IrradiatedCapsuleItem extends Item {
    IrradiatedCapsuleItem() {
        super(new Properties().stacksTo(16));
    }

    public static ItemStack of(String nuclideId, String routeId, double mbq) {
        var stack = new ItemStack(AcceleratorContent.IRRADIATED_TARGET_CAPSULE.get());
        stack.set(AcceleratorContent.TARGET_DATA.get(), new IsotopeTargetComponent(nuclideId, routeId, mbq));
        return stack;
    }

    public static IsotopeTargetComponent get(ItemStack stack) {
        return stack.getOrDefault(AcceleratorContent.TARGET_DATA.get(), IsotopeTargetComponent.empty());
    }

    @Override public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> lines, TooltipFlag flag) {
        var c = get(stack);
        if (!c.isIrradiated()) {
            lines.add(Component.translatable("acc.nucleolab.capsule.blank").withStyle(ChatFormatting.GRAY));
            return;
        }
        lines.add(Component.translatable("acc.nucleolab.capsule.info",
                c.nuclideId().toUpperCase(Locale.ROOT), String.format(Locale.ROOT, "%.0f MBq", c.activityMBq()), c.routeId())
                .withStyle(ChatFormatting.GOLD));
        lines.add(Component.translatable("acc.nucleolab.capsule.hotcell").withStyle(ChatFormatting.AQUA));
    }
}
