package com.nucleolab.detector;

import com.nucleolab.physics.detector.DetectorArchetype;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * Grown scintillation crystal boule / polymerized organic billet.
 * Unsealed NaI(Tl) ingots genuinely absorb atmospheric humidity (rapidly in rain) and deliquesce white!
 */
public final class ScintillatorIngotItem extends Item {
    public ScintillatorIngotItem() {
        super(new Properties().stacksTo(1));
    }

    public static ItemStack of(ScintillatorCrystalComponent data) {
        var stack = DetectorContent.SCINTILLATOR_INGOT.toStack();
        stack.set(DetectorContent.CRYSTAL_DATA.get(), data);
        return stack;
    }

    public static ScintillatorCrystalComponent data(ItemStack stack) {
        return stack.getOrDefault(DetectorContent.CRYSTAL_DATA.get(),
                ScintillatorCrystalComponent.ideal(DetectorArchetype.PLASTIC_SCINTILLATOR));
    }

    // A raw flight boule travels inside its dry growth ampoule. This is a
    // property of the uncut ingot, never a hermetic seal on an assembled probe.
    static boolean inReturnTube(ScintillatorCrystalComponent c) {
        return c.orbital() && !c.polished() && c.archetype() == DetectorArchetype.NAI_TL;
    }

    /** First cut or direct assembly opens the return tube. Preserve any prior
     * damage. Re-polishing an exposed crystal must not restart its moisture clock. */
    public static ScintillatorCrystalComponent unpack(ItemStack stack, long gameTime) {
        var c = data(stack);
        return inReturnTube(c) ? c.withTick(gameTime) : c;
    }

    @Override public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!(level instanceof ServerLevel server) || server.getGameTime() % 40 != 0) return;
        var c = stack.get(DetectorContent.CRYSTAL_DATA.get());
        if (c == null || inReturnTube(c) || c.hermeticSealed() || c.archetype().hygroscopicity <= 0.0) return;
        boolean wet = entity.isInWaterRainOrBubble() || server.isRainingAt(entity.blockPosition().above());
        var next = c.advanceMoisture(server.getGameTime(), wet);
        if (next != c) stack.set(DetectorContent.CRYSTAL_DATA.get(), next);
    }

    @Override public Component getName(ItemStack stack) {
        var c = stack.get(DetectorContent.CRYSTAL_DATA.get());
        if (c == null) return super.getName(stack);
        if (c.deliquescedRuined()) {
            return Component.translatable("detector.nucleolab.ingot_deliquesced",
                    Component.translatable("detector.nucleolab.arch." + c.archetypeId()));
        }
        if (c.cracked()) {
            return Component.translatable("detector.nucleolab.ingot_cracked",
                    Component.translatable("detector.nucleolab.arch." + c.archetypeId()));
        }
        return Component.translatable("detector.nucleolab.ingot_named",
                Component.translatable("detector.nucleolab.arch." + c.archetypeId()));
    }

    @Override public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tips, TooltipFlag flag) {
        var c = stack.get(DetectorContent.CRYSTAL_DATA.get());
        if (c == null) return;
        if(c.orbital())tips.add(com.nucleolab.orbital.Orbit.text("boule").withStyle(ChatFormatting.AQUA));
        var arch = c.archetype();
        tips.add(Component.translatable("detector.nucleolab.tip.quality",
                String.format(Locale.ROOT, "%.0f%%", c.crystalQuality() * 100.0),
                String.format(Locale.ROOT, "%.0f nm", arch.emissionWavelengthNm))
                .withStyle(c.crystalQuality() >= 0.72 ? ChatFormatting.AQUA : ChatFormatting.GOLD));
        if (arch.requiresDopant()) {
            tips.add(Component.translatable("detector.nucleolab.tip.dopant",
                    String.format(Locale.ROOT, "%.0f", c.dopantPpm()),
                    String.format(Locale.ROOT, "%.0f%%", c.dopantEfficiency() * 100.0))
                    .withStyle(c.dopantEfficiency() >= 0.72 ? ChatFormatting.GREEN : ChatFormatting.RED));
        }
        tips.add(Component.translatable(c.polished() ? "detector.nucleolab.tip.polished_yes" : "detector.nucleolab.tip.polished_no")
                .withStyle(c.polished() ? ChatFormatting.GREEN : ChatFormatting.GRAY));
        tips.add(Component.translatable(c.reflectorCoated() ? "detector.nucleolab.tip.reflector_yes" : "detector.nucleolab.tip.reflector_no")
                .withStyle(c.reflectorCoated() ? ChatFormatting.GREEN : ChatFormatting.GRAY));
        if (c.cracked()) {
            tips.add(Component.translatable("detector.nucleolab.fault.crystal_cracked").withStyle(ChatFormatting.RED));
        }
        if (c.oxygenQuenched()) {
            tips.add(Component.translatable("detector.nucleolab.fault.oxygen_quenched").withStyle(ChatFormatting.GOLD));
        }
        if (c.deliquescedRuined()) {
            tips.add(Component.translatable("detector.nucleolab.fault.deliquesced").withStyle(ChatFormatting.RED));
        } else if (inReturnTube(c)) {
            tips.add(com.nucleolab.orbital.Orbit.text("ampoule").withStyle(ChatFormatting.GREEN));
            tips.add(com.nucleolab.orbital.Orbit.text("ampouleOpen").withStyle(ChatFormatting.GOLD));
        } else if (arch.hygroscopicity >= 0.8 && !c.hermeticSealed()) {
            tips.add(Component.translatable("detector.nucleolab.tip.hygroscopic_warn",
                    String.format(Locale.ROOT, "%.0f%%", c.moistureDamage() * 100.0)).withStyle(ChatFormatting.YELLOW));
        }
    }
}
