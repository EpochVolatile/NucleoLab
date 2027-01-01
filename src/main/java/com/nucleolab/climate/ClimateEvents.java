package com.nucleolab.climate;
import com.nucleolab.team.*;

import com.nucleolab.NucleoLab;
import com.nucleolab.mixins.VillageHouses;
import com.nucleolab.physics.climate.Atmosphere;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.*;
import net.minecraft.world.item.trading.*;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.levelgen.structure.pools.*;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.block.CropGrowEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import static com.nucleolab.climate.ClimateContent.*;

@EventBusSubscriber(modid=NucleoLab.MODID)
public final class ClimateEvents {
    public static final List<String> BIOMES=List.of("plains","savanna","taiga","snowy","desert");
    @SubscribeEvent public static void villages(ServerAboutToStartEvent event){
        var registry=event.getServer().registryAccess().registryOrThrow(Registries.TEMPLATE_POOL);
        for(String biome:BIOMES){
            var pool=registry.get(ResourceLocation.withDefaultNamespace("village/"+biome+"/houses"));
            if(pool==null)continue;
            var houses=(VillageHouses)(Object)pool;
            var list=houses.nucleolab$houses();
            if(list.stream().anyMatch(e->e.toString().contains("nucleolab:village/school")))continue;
            boolean small=biome.equals("snowy")||biome.equals("desert");
            var school=StructurePoolElement.single(small?"nucleolab:village/school_court":"nucleolab:village/school").apply(StructureTemplatePool.Projection.RIGID);
            int weight=Math.max(4,pool.size()/6);
            for(int i=0;i<weight;i++)list.add(school);
            houses.nucleolab$resetHeight(Integer.MIN_VALUE);
        }
    }
    @SubscribeEvent public static void market(VillagerTradesEvent e){
        if(e.getType()!=MENTOR.get())return;
        ItemStack[] kit={SCANNER.toStack(),COMPASS.toStack(),PLAN.toStack(),Kind.KILN.block.toStack(),Kind.DAC.block.toStack()};
        for(int i=0;i<kit.length;i++){
            int n=i;
            e.getTrades().get(i+1).add((seller,random)->new MerchantOffer(new ItemCost(Items.EMERALD,4+4*n),n>=3&&Progression.trade.getAsBoolean()?supplies(n):kit[n].copy(),16,10+10*n,.04f));
            e.getTrades().get(i+1).add((seller,random)->new MerchantOffer(new ItemCost(Items.PAPER,20),new ItemStack(Items.EMERALD),12,8+8*n,.02f));
        }
    }
    private static ItemStack supplies(int tier){
        return tier==3?GRAPHITE.toStack(8):new ItemStack(Items.AMETHYST_SHARD,12);
    }
    public static void marketVisit(Villager v,ServerPlayer p){
        if(!(v.level() instanceof ServerLevel l)||v.isBaby()||v.isTrading()||p.isCreative()||p.isSpectator())return;
        boolean mentor=School.mentor(v)&&Progression.trade.getAsBoolean();
        boolean cold=Community.protest(l,v.blockPosition());
        if(!mentor&&!cold)return;
        var offers=v.getOffers();
        for(int i=0;i<offers.size();i++){
            var o=offers.get(i);
            var result=o.getResult();
            if(mentor&&(result.is(Kind.DAC.get().asItem())||result.is(Kind.KILN.get().asItem())))
                {
                var updated=new MerchantOffer(new ItemCost(Items.EMERALD,o.getBaseCostA().getCount()),
                        supplies(result.is(Kind.DAC.get().asItem())?4:3),o.getMaxUses(),o.getXp(),o.getPriceMultiplier());
                for(int used=0;used<o.getUses();used++)updated.increaseUses();
                offers.set(i,updated);o=updated;
            }
            if(cold&&o.getSpecialPriceDiff()<2)o.addToSpecialPriceDiff(2-o.getSpecialPriceDiff());
        }
        if(cold)p.displayClientMessage(Collective.text("cold"),true);
    }
    @SubscribeEvent public static void mentor(PlayerInteractEvent.EntityInteract e){
        if(e.getTarget() instanceof Villager vendor&&e.getEntity() instanceof ServerPlayer customer)
            marketVisit(vendor,customer);
        if(e.getHand()!=InteractionHand.MAIN_HAND || !(e.getTarget() instanceof Villager v) || !School.mentor(v)
                || v.isBaby() || e.getEntity().isShiftKeyDown())return;
        var s=e.getEntity().getMainHandItem();
        if(s.is(com.nucleolab.field.Field.OKLO.asItem())){
            if(e.getEntity() instanceof ServerPlayer user){
                s.shrink(1);
                net.neoforged.neoforge.items.ItemHandlerHelper.giveItemToPlayer(user,com.nucleolab.field.Field.PLAN.toStack());
                com.nucleolab.field.Field.award(user,"nobel");
            }
            e.setCancellationResult(InteractionResult.sidedSuccess(v.level().isClientSide));e.setCanceled(true);return;
        }
        if(!s.isEmpty())return;
        if(e.getEntity() instanceof ServerPlayer p){
            if(SchoolNet.supportsUi(p))SchoolNet.sendOpen(p,SchoolNet.MODE_MENTOR,v.blockPosition(),v.getId(),0,"");
            else School.consult(p);
        }
        e.setCancellationResult(InteractionResult.sidedSuccess(v.level().isClientSide));e.setCanceled(true);
    }
    public static void burn(ServerLevel l,BlockPos p,ItemStack s){
        int n=ClimateUnit.fuel(s);
        if(n==0 || !ClimateData.enabled())return;
        ClimateData.get(l).emit(l,p,Atmosphere.fuel(n,s.is(Items.CHARCOAL)));
        l.sendParticles(ParticleTypes.LARGE_SMOKE,p.getX()+.5,p.getY()+1.15,p.getZ()+.5,6,.2,.12,.2,.025);
    }
    public static List<BlockEntity> nearby(ServerLevel l,BlockPos p,int range){
        List<BlockEntity> found=new ArrayList<>();
        for(int x=(p.getX()-range)>>4;x<=(p.getX()+range)>>4;x++)
            for(int z=(p.getZ()-range)>>4;z<=(p.getZ()+range)>>4;z++){
                var chunk=l.getChunkSource().getChunkNow(x,z);
                if(chunk!=null)for(var be:chunk.getBlockEntities().values())
                    if(!be.isRemoved() && be.getBlockPos().closerThan(p,range+1))found.add(be);
            }
        return found;
    }
    static void celebrate(ServerLevel l,BlockPos p){
        for(Villager v:l.getEntitiesOfClass(Villager.class,new AABB(p).inflate(32))){
            l.broadcastEntityEvent(v,(byte)14);
            v.addEffect(new MobEffectInstance(MobEffects.REGENERATION,200));
        }
        l.sendParticles(ParticleTypes.HAPPY_VILLAGER,p.getX()+.5,p.getY()+2,p.getZ()+.5,48,2,.8,2,0);
    }
    private static boolean open(ServerLevel l,BlockPos p){
        return l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING,p.getX(),p.getZ())<=p.getY()+1;
    }
    @SubscribeEvent public static void crops(CropGrowEvent.Pre e){
        if(!(e.getLevel() instanceof ServerLevel l)|| !(e.getState().getBlock() instanceof CropBlock)
                || e.getState().getBlock() instanceof com.nucleolab.field.HardyCrop
                || !ClimateData.effects() || !open(l,e.getPos()) || e.getResult()!=CropGrowEvent.Pre.Result.DEFAULT)return;
        var d=ClimateData.get(l);
        double bonus=d.harvest()?.22:0;
        if(d.stage()==Atmosphere.Stage.CLEAR&&l.dimension()==net.minecraft.world.level.Level.OVERWORLD)
            bonus=Math.max(bonus,com.nucleolab.town.TownBook.get(l).farmBonus(l,e.getPos()));
        if(bonus>0&&l.random.nextFloat()<bonus)e.setResult(CropGrowEvent.Pre.Result.GROW);
        else if(l.random.nextFloat()<Atmosphere.growthPenalty(d.stage()))e.setResult(CropGrowEvent.Pre.Result.DO_NOT_GROW);
    }
    @SubscribeEvent public static void outdoors(PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p)||p.tickCount%20!=0)return;
        var l=p.serverLevel();
        var d=ClimateData.get(l);
        boolean active=ClimateData.effects() && l.dimension()==net.minecraft.world.level.Level.OVERWORLD;
        int band=active && open(l,p.blockPosition())?d.stage().ordinal():0;
        if(p.getData(SkyReading.BAND)!=band){
            p.setData(SkyReading.BAND,band);
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(p,new SkyReading(band));
        }
        if(!active || p.tickCount%80!=0)return;
        if(d.harvest()){
            if(p.tickCount%240==0 && !l.getEntitiesOfClass(Villager.class,p.getBoundingBox().inflate(32)).isEmpty()){
                p.addEffect(new MobEffectInstance(MobEffects.HERO_OF_THE_VILLAGE,300,0,false,false));
                School.award(p,"blue");
            }
            return;
        }
        int n=d.stage().ordinal();
        if(n==0 || !open(l,p.blockPosition()))return;
        if(n>=2 || d.pm(l,p.blockPosition())>5)
            l.sendParticles(p,ParticleTypes.ASH,false,p.getX(),p.getY()+2,p.getZ(),40*n,5,2,5,.02);
        if(p.tickCount%(n==3?400:n==2?640:1280)!=0)return;
        String warn=n==3?"alarm":l.isRaining()?"acid":n==2?"heat":"haze";
        p.displayClientMessage(School.text(warn),true);
        if(n>=2 && d.pm(l,p.blockPosition())>10 && p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).isEmpty())
            School.say(p,"breath");
    }
}
