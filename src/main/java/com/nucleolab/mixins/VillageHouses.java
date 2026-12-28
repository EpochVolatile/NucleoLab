package com.nucleolab.mixins;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(StructureTemplatePool.class)
public interface VillageHouses {
    @Accessor("templates") ObjectArrayList<StructurePoolElement> nucleolab$houses();
    @Accessor("maxSize") void nucleolab$resetHeight(int value);
}
