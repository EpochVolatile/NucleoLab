package com.nucleolab.frontier;

import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.guide.NuclearAchievement;
import com.nucleolab.physics.collider.StandardModelParticle;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.nuclide.NuclideRegistry;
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
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * Survival Academician's Mastery Medallion (upgraded in 22.1.0, 100% save-compatible with 10.0.0+):
 *  - Right-Click: Displays your live NucleoLab Mastery Scorecard (Experiments X/128, Core Nuclides Y/80,
 *    Achievements Z/160, Standard Model M/17, Detector Atlas D/22) and points to the next incomplete experiment!
 *  - Shift + Right-Click: Grants 60 s "Academician's Facility Tour Focus" (Speed I + Night Vision) for touring
 *    giant 1:1 underground caverns (JUNO, LEGEND, Borexino) and 31x11x17 monumental campuses!
 */
public final class AcademicianMedallionItem extends Item {
    public AcademicianMedallionItem() {
        super(new Properties().stacksTo(1).rarity(Rarity.EPIC));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            if (player.isShiftKeyDown()) {
                sp.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1200, 0, false, false, true));
                sp.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 1200, 0, false, false, true));
                sp.getCooldowns().addCooldown(this, 100);
                sp.displayClientMessage(Component.translatable("civ22.nucleolab.medallion.focus")
                        .withStyle(ChatFormatting.GOLD), true);
            } else {
                var data = sp.getData(GuideContent.DISCOVERY);
                int achDone = 0;
                var advs = sp.server.getAdvancements();
                for (var ach : NuclearAchievement.values()) {
                    var holder = advs.get(ach.advancementId());
                    if (holder != null && sp.getAdvancements().getOrStartProgress(holder).isDone()) achDone++;
                }
                sp.displayClientMessage(Component.translatable("civ22.nucleolab.medallion.scorecard",
                        data.completedExperiments().size(), Experiment.values().length,
                        data.discoveredNuclides().size(), NuclideRegistry.core().size(),
                        achDone, NuclearAchievement.values().length,
                        data.standardModel().size(), StandardModelParticle.ALL.size(),
                        data.detectorArchetypes().size(), DetectorArchetype.CATALOG.size())
                        .withStyle(ChatFormatting.AQUA), false);

                Experiment next = null;
                for (var exp : Experiment.values()) {
                    if (!data.completed(exp)) { next = exp; break; }
                }
                if (next != null) {
                    sp.displayClientMessage(Component.translatable("civ22.nucleolab.medallion.next",
                            next.ordinal() + 1, Component.translatable("guide.nucleolab." + next.id + ".title"))
                            .withStyle(ChatFormatting.YELLOW), false);
                } else {
                    sp.displayClientMessage(Component.translatable("civ22.nucleolab.medallion.complete")
                            .withStyle(ChatFormatting.GREEN), false);
                }
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tips, TooltipFlag flag) {
        tips.add(Component.translatable("civ22.nucleolab.medallion.tip").withStyle(ChatFormatting.GOLD));
    }
}
