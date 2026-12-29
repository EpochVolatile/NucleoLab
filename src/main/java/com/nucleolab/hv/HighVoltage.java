package com.nucleolab.hv;

import com.nucleolab.hv.LineShape.Kind;
import java.util.function.Supplier;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.*;
import net.neoforged.neoforge.registries.*;
import static com.nucleolab.NucleoLab.*;

public final class HighVoltage {
    private HighVoltage(){}
    public static final DeferredBlock<LineBlock> PYLON=com.nucleolab.NucleoLab.block("lattice_pylon",()->new LineBlock(Kind.PYLON));
    public static final DeferredBlock<LineBlock> BOOST=com.nucleolab.NucleoLab.block("step_up_station",()->new LineBlock(Kind.BOOST));
    public static final DeferredBlock<LineBlock> DROP=com.nucleolab.NucleoLab.block("step_down_station",()->new LineBlock(Kind.DROP));
    public static final DeferredBlock<LineBlock> STORE=com.nucleolab.NucleoLab.block("salt_accumulator",()->new LineBlock(Kind.STORE));
    public static final DeferredBlock<LineSection> SECTION=BLOCKS.register("transmission_section",LineSection::new);
    public static final DeferredItem<Conductor> SPOOL=ITEMS.register("conductor_spool",Conductor::new);
    public static final Supplier<DataComponentType<GlobalPos>> END=COMPONENTS.register("wire_start",()->
            DataComponentType.<GlobalPos>builder().persistent(GlobalPos.CODEC)
                    .networkSynchronized(GlobalPos.STREAM_CODEC).build());
    public static final Supplier<BlockEntityType<LineEntity>> UNIT=ENTITIES.register("transmission",()->
            BlockEntityType.Builder.of(LineEntity::new,PYLON.get(),BOOST.get(),DROP.get(),STORE.get()).build(null));
    public static void register(IEventBus bus){bus.addListener(HighVoltage::ports);}
    private static void ports(RegisterCapabilitiesEvent event){
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK,UNIT.get(),LineEntity::port);
    }
    public static LineBlock block(Kind k){
        return switch(k){
            case PYLON->PYLON.get();case BOOST->BOOST.get();case DROP->DROP.get();case STORE->STORE.get();
        };
    }
    public static MutableComponent msg(String key,Object...args){return Component.translatable("hv.nucleolab."+key,args);}
    public static void award(ServerPlayer p,String key){
        var entry=p.server.getAdvancements().get(id("hv/"+key));
        if(entry!=null)p.getAdvancements().award(entry,"done");
    }
}
