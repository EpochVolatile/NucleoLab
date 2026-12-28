package com.nucleolab.apps;

import com.mojang.serialization.Codec;
import java.util.Optional;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;

public final class SelectedSeedsItem extends Item {
    public enum Crop implements StringRepresentable {
        WHEAT("wheat", Items.WHEAT_SEEDS, (CropBlock) Blocks.WHEAT),
        CARROT("carrot", Items.CARROT, (CropBlock) Blocks.CARROTS),
        POTATO("potato", Items.POTATO, (CropBlock) Blocks.POTATOES),
        BEETROOT("beetroot", Items.BEETROOT_SEEDS, (CropBlock) Blocks.BEETROOTS);

        public static final Codec<Crop> CODEC = StringRepresentable.fromEnum(Crop::values);
        private final String id;
        private final Item seed;
        private final CropBlock block;

        Crop(String id, Item seed, CropBlock block) {
            this.id = id;
            this.seed = seed;
            this.block = block;
        }

        @Override public String getSerializedName() { return id; }

        public static Optional<Crop> of(ItemStack stack) {
            for (Crop crop : values()) if (stack.is(crop.seed)) return Optional.of(crop);
            return Optional.empty();
        }
    }

    public SelectedSeedsItem() {
        super(new Properties().component(AppsContent.SEED_CROP.get(), Crop.WHEAT));
    }

    @Override public Component getName(ItemStack stack) {
        var crop = stack.getOrDefault(AppsContent.SEED_CROP.get(), Crop.WHEAT);
        return Component.translatable("apps.nucleolab.cultivar", crop.block.getName());
    }

    @Override public InteractionResult useOn(UseOnContext context) {
        var level = context.getLevel();
        var farmland = context.getClickedPos();
        var pos = farmland.above();
        var stack = context.getItemInHand();
        var player = context.getPlayer();
        var crop = stack.getOrDefault(AppsContent.SEED_CROP.get(), Crop.WHEAT).block;
        if (context.getClickedFace() != Direction.UP || !level.getBlockState(farmland).is(Blocks.FARMLAND)
                || !level.isEmptyBlock(pos) || !level.getWorldBorder().isWithinBounds(pos)
                || player != null && !player.mayUseItemAt(pos, Direction.UP, stack)) return InteractionResult.PASS;
        if (!level.isClientSide && level.setBlockAndUpdate(pos, crop.getStateForAge((crop.getMaxAge() + 1) / 2))) {
            stack.consume(1, player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
