package com.nucleolab.expedition;

import com.mojang.serialization.Codec;
import com.nucleolab.NucleoLab;
import com.nucleolab.physics.expedition.RadiantBus;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.*;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.*;
import static com.nucleolab.NucleoLab.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;

public final class Polar {
    private Polar(){}
    public enum Gear {
        ARM("rover_drill"), SHELL("titanium_shell"), DISH("survey_dish"), JET("island_drive");
        public final String id;
        public final DeferredItem<Item> item;
        Gear(String id) {
            this.id=id;
            item=ITEMS.register(id,()->new Item(new Item.Properties().stacksTo(1)){
                @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag f){
                    lines.add(msg("fit"));
                    lines.add(msg(id));
                }
            });
        }
        public int bit(){return 1<<ordinal();}
        public static Gear of(ItemStack stack){
            for(var g:values())if(stack.is(g.item.get()))return g;
            return null;
        }
    }
    public static final DeferredItem<Item> CHIP=ITEMS.registerSimpleItem("surface_core");
    public static final DeferredBlock<BayBlock.Plant> PLANT=block("stirling_dock",BayBlock.Plant::new);
    public static final DeferredBlock<BayBlock> TRUSS=block("radiator_truss",()->new BayBlock(BayBlock.Form.TRUSS));
    public static final DeferredBlock<BayBlock> RELAY=block("polar_relay",()->new BayBlock(BayBlock.Form.RELAY));
    public static final DeferredBlock<BayBlock> FIN=block("vacuum_wing",()->new BayBlock(BayBlock.Form.FIN));
    public static final DeferredBlock<BayBlock> CORE=block("alloy_core_case",()->new BayBlock(BayBlock.Form.CORE));
    public static final DeferredBlock<BayBlock> PLATE=block("cosmic_plate_case",()->new BayBlock(BayBlock.Form.PLATE));
    static final Supplier<BlockEntityType<KiloDock>> STATION=ENTITIES.register("stirling_dock",()->
            BlockEntityType.Builder.of(KiloDock::new,PLANT.get()).build(null));
    // One actual collection per dimension and chunk, shared by every team. Never create tickets.
    static final Supplier<AttachmentType<Boolean>> SAMPLED=ATTACHMENTS.register("drill_transect",()->
            AttachmentType.builder(()->false).serialize(Codec.BOOL).build());
    public static void register(){Gear.values();}
    public static MutableComponent msg(String key,Object... args){
        return Component.translatable("polar.nucleolab."+key,args);
    }
    public static RadiantBus.Site climate(Level l){
        if(l.dimension()==Level.NETHER)return RadiantBus.Site.HOT;
        if(l.dimension()==Level.END)return RadiantBus.Site.DARK;
        return RadiantBus.Site.EARTH;
    }
    public static boolean full(ItemStack stack){
        return Boolean.TRUE.equals(stack.getOrDefault(DataComponents.BLOCK_STATE,BlockItemStateProperties.EMPTY).get(LIT));
    }
    static ItemStack seal(ItemStack sample){
        sample.set(DataComponents.BLOCK_STATE,sample.getOrDefault(DataComponents.BLOCK_STATE,
                BlockItemStateProperties.EMPTY).with(LIT,true));
        return sample;
    }
    /** The two filled cases must both be in the controller's eight-cell belt. */
    public static boolean paired(Level level,BlockPos p){
        if(!(level instanceof ServerLevel world))return false;
        boolean core=false,plate=false;
        for(int i=-1;i<=1;i++)for(int k=-1;k<=1;k++){
            if(i==0&&k==0)continue;
            var pos=p.offset(i,0,k);
            if(!world.isLoaded(pos))continue;
            var s=world.getBlockState(pos);
            if(s.is(CORE.get())&&s.getValue(LIT))core=true;
            if(s.is(PLATE.get())&&s.getValue(LIT))plate=true;
            if(core&&plate)return true;
        }
        return false;
    }
    public static int cost(BlockEntity be,int nominal){
        return nominal>0&&paired(be.getLevel(),be.getBlockPos())?RadiantBus.demand(nominal):nominal;
    }
}
