package com.nucleolab.grid;

import com.nucleolab.physics.climate.Dispatch;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;

/** A drawer always travels with its stored FE. A new drawer starts empty. */
public final class Pack extends Item {
    Pack() { super(new Properties().stacksTo(1)); }

    public static int charge(ItemStack stack) {
        return stack.is(Grid.PACK.get()) ? Math.clamp(stack.getOrDefault(Grid.CHARGE.get(),0),0,Dispatch.STORAGE) : 0;
    }
    public static void set(ItemStack stack, int charge) {
        if (!stack.is(Grid.PACK.get()) || charge < 0 || charge > Dispatch.STORAGE)
            throw new IllegalArgumentException("Invalid drawer");
        if (charge == 0) stack.remove(Grid.CHARGE.get());
        else stack.set(Grid.CHARGE.get(),charge);
    }
    @Override public boolean isBarVisible(ItemStack stack) { return true; }
    @Override public int getBarWidth(ItemStack stack) { return Math.ceilDiv(charge(stack)*13,Dispatch.STORAGE); }
    @Override public int getBarColor(ItemStack stack) { return charge(stack)<Dispatch.STORAGE/5 ? 0xEBA743 : 0x5AC9BF; }
    @Override public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Grid.say("pack",charge(stack),Dispatch.STORAGE));
        lines.add(Grid.say("tip.pack"));
    }
}
