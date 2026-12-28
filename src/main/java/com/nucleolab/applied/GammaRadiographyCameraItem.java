package com.nucleolab.applied;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.guide.NuclearAchievement;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.neoforged.neoforge.common.Tags;

/**
 * Survival Portable Industrial Ir-192 (316.5 keV γ) Gamma Radiography Camera (14.0.0):
 * Right-click any solid block face to perform non-destructive internal inspection up to 6 m deep along the line of sight,
 * detecting hidden internal cavities/voids or ore veins without digging a single block, unlocking Ir-192 & IR192_WELD_INSPECTOR!
 */
public final class GammaRadiographyCameraItem extends Item {
    public GammaRadiographyCameraItem() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        var level = ctx.getLevel();
        var player = ctx.getPlayer();
        if (level.isClientSide || player == null) return InteractionResult.sidedSuccess(level.isClientSide);
        var dir = ctx.getClickedFace().getOpposite();
        var start = ctx.getClickedPos();
        int voids = 0, ores = 0, solids = 0;
        for (int step = 1; step <= 6; step++) {
            var pos = start.relative(dir, step);
            if (!level.isLoaded(pos)) break;
            var st = level.getBlockState(pos);
            if (st.isAir()) voids++;
            else if (st.is(Tags.Blocks.ORES)) ores++;
            else solids++;
        }
        if (player instanceof ServerPlayer sp) {
            GuideProgress.discoverNuclide(sp, "ir192");
            GuideProgress.awardAchievement(sp, NuclearAchievement.IR192_WELD_INSPECTOR);
            sp.displayClientMessage(Component.translatable("app14.nucleolab.camera.scan",
                    solids, voids, ores), false);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tips, TooltipFlag flag) {
        tips.add(Component.translatable("app14.nucleolab.camera.tip").withStyle(ChatFormatting.GOLD));
    }
}
