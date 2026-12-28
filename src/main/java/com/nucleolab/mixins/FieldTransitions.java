package com.nucleolab.mixins;

import com.google.common.collect.Table;
import com.nucleolab.machine.SectionNeighbours;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import java.util.Map;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(StateHolder.class)
abstract class FieldTransitions<O,S> {
    @Shadow @Final protected O owner;
    @Shadow @Final private Reference2ObjectArrayMap<Property<?>,Comparable<?>> values;
    @Shadow private Table<Property<?>,Comparable<?>,S> neighbours;

    @Inject(method="populateNeighbours",at=@At("HEAD"),cancellable=true,require=0)
    private void nucleolab$indexSections(Map<Map<Property<?>,Comparable<?>>,S> all,CallbackInfo ci){
        if(owner instanceof SectionNeighbours.Indexed && neighbours==null){
            neighbours=new SectionNeighbours<>(values,all);
            ci.cancel();
        }
    }
}
