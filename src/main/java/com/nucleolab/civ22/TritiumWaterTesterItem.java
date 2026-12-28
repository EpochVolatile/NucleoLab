package com.nucleolab.civ22;

import com.nucleolab.guide.GuideProgress;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Reports the nearby teaching model. An evaporator block alone cannot certify a working barrier. */
public final class TritiumWaterTesterItem extends Item {
    public TritiumWaterTesterItem() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            BlockPos origin = player.blockPosition();
            int medUnits = 0, waterBlocks = 0;
            boolean blocked = false, evaporator = false;
            var cursor = new BlockPos.MutableBlockPos();
            for (int dx = -10; dx <= 10; dx++) {
                for (int dy = -4; dy <= 6; dy++) {
                    for (int dz = -10; dz <= 10; dz++) {
                        cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                        if (!level.isLoaded(cursor)) continue;
                        var st = level.getBlockState(cursor);
                        if (st.is(Civ22Content.NUCLEAR_COGENERATION_CONSOLE.get())) {
                            if (level.getBlockEntity(cursor) instanceof NuclearCogenerationBlockEntity plant
                                    && plant.evaluate().safeZeroBqDelivery()) medUnits++;
                            else blocked = true;
                        } else if (st.is(Civ22Content.MED_DESALINATION_EVAPORATOR.get())) {
                            evaporator = true;
                        } else if (st.getFluidState().is(FluidTags.WATER)) {
                            waterBlocks++;
                        }
                    }
                }
            }
            if (blocked || (medUnits == 0 && evaporator)) {
                player.displayClientMessage(Component.translatable("civ22.nucleolab.tester.hold"), false);
            } else if (medUnits > 0 || waterBlocks > 0) {
                if (player instanceof ServerPlayer sp) GuideProgress.observeCiv22(sp, 6);
                player.displayClientMessage(medUnits > 0
                        ? Component.translatable("civ22.nucleolab.tester.med_zero", medUnits)
                        : Component.translatable("civ22.nucleolab.tester.natural_bg", "1.20"), false);
            } else {
                player.displayClientMessage(Component.translatable("civ22.nucleolab.tester.no_water"), false);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tips, TooltipFlag flag) {
        tips.add(Component.translatable("civ22.nucleolab.tester.tip").withStyle(ChatFormatting.AQUA));
    }
}
