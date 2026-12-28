package com.nucleolab.sample;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import static com.nucleolab.sample.SampleContent.COMPONENT;

public final class NuclideSampleItem extends Item {
    public NuclideSampleItem() {
        super(new Properties().stacksTo(1).component(COMPONENT.get(), NuclideSampleComponent.fresh("u238")));
    }

    @Override
    public void onCraftedPostProcess(ItemStack stack, Level level) {
        if (!level.isClientSide) update(stack, level.getGameTime());
    }

    public static void update(ItemStack stack, long now) {
        var sample = stack.get(COMPONENT.get());
        if (sample != null && now > sample.lastUpdatedGameTime()) stack.set(COMPONENT.get(), sample.atTime(now));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            update(stack, level.getGameTime());
            var sample = stack.get(COMPONENT.get());
            if (player instanceof ServerPlayer server) GuideProgress.observeSample(server, sample);
            if (sample != null) player.displayClientMessage(sample.identified() ? fraction(sample)
                    : Component.translatable("sample.nucleolab.unknown"), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public Component getName(ItemStack stack) {
        var sample = stack.get(COMPONENT.get());
        if (sample == null || !sample.identified()) return super.getName(stack);
        return Component.translatable("sample.nucleolab.named", NuclideRegistry.require(sample.primaryNuclideId()).label());
    }

    public static Component fraction(NuclideSampleComponent sample) {
        return Component.translatable("sample.nucleolab.fraction",
                String.format(Locale.ROOT, "%.2f", sample.remainingFraction() * 100));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        var sample = stack.get(COMPONENT.get());
        if (sample == null || !sample.identified()) {
            lines.add(Component.translatable("sample.nucleolab.unknown").withStyle(ChatFormatting.GRAY));
            return;
        }
        var spec = NuclideRegistry.require(sample.primaryNuclideId());
        var branch = spec.branches().getFirst();
        lines.add(Component.translatable("sample.nucleolab.numbers", spec.atomicNumberZ(), spec.neutronNumber(),
                spec.massNumberA()).withStyle(ChatFormatting.AQUA));
        lines.add(Component.translatable("sample.nucleolab.real", spec.realHalfLifeDisplay()));
        if (!spec.stable()) {
            lines.add(Component.translatable("sample.nucleolab.game", (int) spec.gameHalfLifeSeconds()));
            lines.add(Component.translatable("sample.nucleolab.path",
                    Component.translatable("decay.nucleolab." + branch.mode().name().toLowerCase(Locale.ROOT)),
                    NuclideRegistry.require(branch.daughterId()).label()).withStyle(ChatFormatting.GOLD));
        } else lines.add(Component.translatable("decay.nucleolab.stable"));
        lines.add(fraction(sample));
        sample.leadingDaughter().ifPresent(id -> lines.add(Component.translatable("sample.nucleolab.daughter",
                NuclideRegistry.require(id).label())));
        lines.add(Component.translatable("sample.nucleolab.refresh").withStyle(ChatFormatting.GRAY));
    }
}
