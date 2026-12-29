package com.nucleolab.ocean;

import java.util.List;
import java.util.function.Supplier;
import com.mojang.serialization.Codec;
import com.nucleolab.NucleoLab;
import com.nucleolab.physics.ocean.OceanModel;
import com.nucleolab.team.Access;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.*;
import static com.nucleolab.NucleoLab.*;

public final class SeaLab {
    private SeaLab(){}
    private static final DeferredRegister<EntityType<?>> SHIPS=DeferredRegister.create(Registries.ENTITY_TYPE,MODID);
    public static final Supplier<EntityType<Icebreaker>> SHIP=SHIPS.register("sounder",()->
            EntityType.Builder.<Icebreaker>of(Icebreaker::new,MobCategory.MISC).sized(1.94f,1.02f)
                    .clientTrackingRange(12).updateInterval(2).build(id("sounder").toString()));
    public static final Supplier<DataComponentType<Integer>> HEAT=COMPONENTS.register("marine_reserve",()->
            DataComponentType.<Integer>builder().persistent(Codec.intRange(0,OceanModel.BURN))
                    .networkSynchronized(ByteBufCodecs.VAR_INT).build());
    static final Supplier<AttachmentType<Integer>> SITES=ATTACHMENTS.register("seabed_transects",()->
            AttachmentType.builder(()->0).serialize(Codec.intRange(0,65535)).build());
    public static final DeferredBlock<Mooring> BASE=BLOCKS.register("abyss_array",Mooring::new);
    public static final DeferredBlock<Mooring.Riser> CABLE=BLOCKS.register("abyss_riser",Mooring.Riser::new);
    public static final DeferredBlock<DiveLight> LIGHT=BLOCKS.register("dive_light",DiveLight::new);
    public static final Supplier<BlockEntityType<OpticalLine>> SENSOR=ENTITIES.register("abyss_array",()->
            BlockEntityType.Builder.of(OpticalLine::new,BASE.get()).build(null));
    public static final DeferredItem<Item> HULL=ITEMS.register("sounder_kit",Launch::new);
    public static final DeferredItem<Item> PING=ITEMS.register("echo_sounder",Sounder::new);
    public static final DeferredItem<BlockItem> LINE=ITEMS.register("abyss_array",Winch::new);
    public static final DeferredItem<Item> NODULE=sample("manganese_nodule");
    public static final DeferredItem<Item> BRINE=sample("abyss_water");
    public static final DeferredItem<Item> TRACE=sample("coincidence_film");
    private static DeferredItem<Item> sample(String key){
        return ITEMS.register(key,()->new Item(new Item.Properties()){
            @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag flag){
                lines.add(msg(key));
            }
        });
    }
    public static Component msg(String key,Object... args){return Component.translatable("ocean.nucleolab."+key,args);}
    public static void register(IEventBus bus){
        SHIPS.register(bus);
        Seafloor.register();
    }
    static void award(ServerPlayer p,String key){
        var a=p.server.getAdvancements().get(NucleoLab.id("ocean/"+key));
        if(a!=null)p.getAdvancements().award(a,"done");
    }
    static boolean active(ServerPlayer p){
        return p.isAlive() && !p.isSpectator() && p.mayBuild() && p.containerMenu==p.inventoryMenu;
    }
    static void give(Player p,ItemStack s){
        if(!s.isEmpty()&&!p.addItem(s))p.drop(s,false);
    }
    private static InteractionResult cast(Player p,InteractionHand hand,boolean line){
        if(p==null||p.isSpectator()||hand!=InteractionHand.MAIN_HAND)return InteractionResult.PASS;
        if(!(p.getVehicle() instanceof Icebreaker ship)){
            if(!p.level().isClientSide)p.displayClientMessage(msg("board"),true);
            return InteractionResult.FAIL;
        }
        if(p instanceof ServerPlayer user && active(user) && Access.ride(user,ship,true))
            ship.winch(user,line);
        return InteractionResult.sidedSuccess(p.level().isClientSide);
    }
    private static final class Sounder extends Item{
        Sounder(){super(new Properties().stacksTo(1));}
        @Override public InteractionResultHolder<ItemStack> use(Level l,Player p,InteractionHand h){
            return new InteractionResultHolder<>(cast(p,h,false),p.getItemInHand(h));
        }
        @Override public InteractionResult useOn(UseOnContext c){return InteractionResult.PASS;}
        @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag f){
            lines.add(msg("probe"));lines.add(msg("probe2"));lines.add(msg("probe3"));lines.add(msg("locate"));
        }
    }
    private static final class Winch extends BlockItem{
        Winch(){super(BASE.get(),new Properties());}
        @Override public InteractionResultHolder<ItemStack> use(Level l,Player p,InteractionHand h){
            return new InteractionResultHolder<>(cast(p,h,true),p.getItemInHand(h));
        }
        @Override public InteractionResult useOn(UseOnContext c){return InteractionResult.PASS;}
        @Override public InteractionResult place(net.minecraft.world.item.context.BlockPlaceContext c){
            return InteractionResult.FAIL;
        }
        @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag f){
            lines.add(msg("line"));lines.add(msg("line2"));lines.add(msg("locate"));
        }
    }
    private static final class Launch extends Item{
        Launch(){super(new Properties().stacksTo(1));}
        @Override public InteractionResultHolder<ItemStack> use(Level level,Player p,InteractionHand hand){
            var stack=p.getItemInHand(hand);
            var hit=getPlayerPOVHitResult(level,p,net.minecraft.world.level.ClipContext.Fluid.SOURCE_ONLY);
            if(hit.getType()!=HitResult.Type.BLOCK || p.isPassenger() || !p.mayBuild() || p.isSpectator())
                return InteractionResultHolder.pass(stack);
            if(p instanceof ServerPlayer user){
                if(!active(user)||Icebreaker.launch(user,hit.getBlockPos(),p.getDirection().toYRot(),stack)==null){
                    p.displayClientMessage(msg("clear"),true);
                    return InteractionResultHolder.fail(stack);
                }
                p.displayClientMessage(msg("fuel"),true);
            }
            return InteractionResultHolder.sidedSuccess(stack,level.isClientSide);
        }
        @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag f){
            lines.add(msg("launch",s.getOrDefault(HEAT.get(),0)));lines.add(msg("fuel"));lines.add(msg("controls"));
        }
    }
}
