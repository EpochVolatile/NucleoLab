package com.nucleolab.quantum;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.guide.NuclearAchievement;
import com.nucleolab.radiation.PlayerRadiation;
import com.nucleolab.radiation.RadiationContent;
import com.nucleolab.radiation.SyncDosePayload;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Survival ALARA Nuclear Emergency Decontamination & KI Medical Kit (13.0.0):
 * Right-click in survival to wash off surface contamination & administer potassium iodide (KI) thyroid blocking,
 * halving accumulated PlayerRadiation dose, granting brief Absorption + Regeneration, and awarding ALARA_EMERGENCY_MEDIC!
 */
public final class NuclearEmergencyKitItem extends Item {
    public NuclearEmergencyKitItem() {
        super(new Properties().stacksTo(16));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            var old = sp.getData(RadiationContent.RADIATION);
            double nextCum = old.cumulative() * 0.5;
            var updated = new PlayerRadiation(old.rate(), nextCum);
            sp.setData(RadiationContent.RADIATION, updated);
            PacketDistributor.sendToPlayer(sp, new SyncDosePayload(updated));
            sp.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 240, 0));
            sp.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 0));
            sp.getCooldowns().addCooldown(this, 400);
            if (!sp.getAbilities().instabuild) stack.shrink(1);
            GuideProgress.awardAchievement(sp, NuclearAchievement.ALARA_EMERGENCY_MEDIC);
            sp.displayClientMessage(Component.translatable("q13.nucleolab.kit.used",
                    String.format("%.2f", nextCum)), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tips, TooltipFlag flag) {
        tips.add(Component.translatable("q13.nucleolab.kit.tip").withStyle(ChatFormatting.GREEN));
    }
}
