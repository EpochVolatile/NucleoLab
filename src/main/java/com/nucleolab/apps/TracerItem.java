package com.nucleolab.apps;

import com.nucleolab.sample.NuclideSampleItem;
import com.nucleolab.sample.SampleContent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class TracerItem extends Item {
    public TracerItem() { super(new Properties().stacksTo(1)); }

    // Intercept before vanilla trades open on a villager.
    static void scan(PlayerInteractEvent.EntityInteract event) {
        var stack = event.getItemStack();
        if (!event.isCanceled() && stack.is(AppsContent.TRACER.get()) && event.getTarget() instanceof LivingEntity target) {
            var result = AppsContent.TRACER.get().interactLivingEntity(stack, event.getEntity(), target, event.getHand());
            if (result.consumesAction()) {
                event.setCancellationResult(result);
                event.setCanceled(true);
            }
        }
    }

    @Override public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target,
                                                           InteractionHand hand) {
        if (player.isSpectator() || !target.isAlive() || target.isSpectator()) return InteractionResult.PASS;
        if (!player.level().isClientSide) {
            NuclideSampleItem.update(stack, player.level().getGameTime());
            var data = stack.get(SampleContent.COMPONENT.get());
            if (data != null && data.composition().getOrDefault("tc99m", 0.0) < 1) {
                player.displayClientMessage(Component.translatable("apps.nucleolab.expired"), true);
            } else {
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0, false, false));
                target.removeEffect(MobEffects.POISON);
                target.removeEffect(MobEffects.WEAKNESS);
                target.removeEffect(MobEffects.WITHER);
                player.sendSystemMessage(Component.translatable("apps.nucleolab.scan", target.getDisplayName(),
                        Math.round(target.getHealth()), Math.round(target.getMaxHealth())));
            }
            stack.consume(1, player);
        }
        return InteractionResult.sidedSuccess(player.level().isClientSide);
    }
}
