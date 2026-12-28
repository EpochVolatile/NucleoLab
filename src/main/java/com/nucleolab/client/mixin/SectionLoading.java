package com.nucleolab.client.mixin;

import com.nucleolab.machine.SectionVariants;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.block.model.BlockModelDefinition;
import net.minecraft.client.renderer.block.model.MultiVariant;
import net.minecraft.client.renderer.block.model.multipart.MultiPart;
import net.minecraft.client.resources.model.BlockStateModelLoader;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(BlockStateModelLoader.class)
abstract class SectionLoading {
    // 1.21.1 filters the complete state list once per variant. Keep the original
    // predicate and all model loading code. If the loop changes, fall back to vanilla.
    @ModifyVariable(method="lambda$loadBlockStateDefinitions$8",at=@At("HEAD"),
            ordinal=0,argsOnly=true,require=0,remap=false)
    private List<BlockState> nucleolab$sectionCandidates(List<BlockState> candidates,
            List<BlockState> states,StateDefinition<Block,BlockState> definition,Map<?,?> mapping,
            List<?> properties,MultiPart multipart,BlockModelDefinition models,ResourceLocation id,
            BlockStateModelLoader.LoadedJson source,String key,MultiVariant variant){
        return SectionVariants.candidates(candidates,definition,key);
    }
}
