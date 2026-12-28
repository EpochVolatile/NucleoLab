package com.nucleolab.detector;

import com.nucleolab.physics.detector.DetectorArchetype;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Low-background Liquid Scintillation Counting (LSC) cocktail vial for 4pi H-3 and C-14 beta counting. */
public final class LscVialItem extends Item {
    public LscVialItem() {
        super(new Properties().stacksTo(1));
    }

    public static ItemStack of(ScintillatorCrystalComponent data) {
        var stack = DetectorContent.LSC_VIAL.toStack();
        stack.set(DetectorContent.CRYSTAL_DATA.get(), data);
        return stack;
    }

    public static ScintillatorCrystalComponent data(ItemStack stack) {
        return stack.getOrDefault(DetectorContent.CRYSTAL_DATA.get(),
                ScintillatorCrystalComponent.ideal(DetectorArchetype.LIQUID_SCINTILLATOR));
    }

    @Override public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tips, TooltipFlag flag) {
        var c = data(stack);
        tips.add(Component.translatable("detector.nucleolab.tip.lsc_use").withStyle(ChatFormatting.AQUA));
        if (c.oxygenQuenched()) {
            tips.add(Component.translatable("detector.nucleolab.fault.oxygen_quenched").withStyle(ChatFormatting.RED));
        } else {
            tips.add(Component.translatable("detector.nucleolab.tip.lsc_purged").withStyle(ChatFormatting.GREEN));
        }
    }
}
