package com.nucleolab.town;
import com.nucleolab.team.*;

import com.nucleolab.climate.School;
import com.nucleolab.field.Field;
import com.nucleolab.grid.Grid;
import com.nucleolab.hv.HighVoltage;
import com.nucleolab.light.Lighting;
import com.nucleolab.oncology.*;
import com.nucleolab.physics.climate.TownEvolution;
import com.nucleolab.team.Access;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.trading.*;
import net.minecraft.world.level.ItemLike;

/**
 * Vanilla MerchantMenu calls Entity methods when shift-clicking. Use a private
 * entity-backed offer sheet for that menu only, never added to the world.
 * The actual villager retains its own offers, gossip, XP and normal restocking.
 */
public final class Exchange extends Villager {
    private final MerchantOffers catalog=new MerchantOffers();
    private final Villager vendor;
    private final ServerPlayer buyer;
    private final BlockPos school;
    private final boolean clinical;
    private Exchange(ServerPlayer player,Villager npc,BlockPos origin){
        super(EntityType.VILLAGER,player.level());
        buyer=player;vendor=npc;school=origin;clinical=Screening.doctor(vendor);
        setPos(npc.position());
        if(clinical){
            add(6,Items.COPPER_INGOT,4,Clinic.FAN.toStack(2));
            add(9,Items.AMETHYST_SHARD,2,Clinic.MONITOR.toStack());
            add(15,Field.BRINE,2,Progression.trade.getAsBoolean()?new ItemStack(Items.AMETHYST_SHARD,12):Clinic.BENCH.toStack());
        }else{
            add(5,Items.IRON_INGOT,2,Lighting.LANTERN.toStack(3));
            add(9,Items.QUARTZ,3,HighVoltage.SPOOL.toStack(6));
            add(12,Items.AMETHYST_SHARD,3,Grid.ANCHOR.toStack());
            int tier=Collective.refresh(player).rank();
            add(16-tier*2,Field.BRINE,2,Progression.trade.getAsBoolean()?HighVoltage.SPOOL.toStack(10+tier*2):Field.PGNA.toStack());
        }
    }
    private void add(int coins,ItemLike item,int qty,ItemStack result){
        catalog.add(new MerchantOffer(new ItemCost(Items.EMERALD,coins),Optional.of(new ItemCost(item,qty)),result,8,0,0));
    }
    public static boolean open(ServerPlayer user,Villager npc){
        if(npc==null||user.isSpectator()||!user.isAlive()||!npc.isAlive()||npc.isBaby()||npc.isTrading()||npc.isSleeping()
                ||user.level()!=npc.level()||!(Screening.doctor(npc)||School.mentor(npc))
                ||!user.canInteractWithEntity(npc,0)||!user.hasLineOfSight(npc)
                ||!user.getMainHandItem().is(Town.PLAN.get()))return false;
        var book=TownBook.get(user.serverLevel());
        var center=book.center(user.serverLevel(),npc.blockPosition());
        if(Town.stamp(user.getMainHandItem())!=2||center==null
                ||book.reading(user.serverLevel(),center).active()!=TownEvolution.Grade.SCIENCE){
            user.sendSystemMessage(Town.text("locked"));return false;
        }
        if(!Access.write(user,center))return false;
        var market=new Exchange(user,npc,center);
        npc.setTradingPlayer(user);
        try{
            market.openTradingScreen(user,Town.text(market.clinical?"clinic":"research"),1);
            if(user.containerMenu instanceof net.minecraft.world.inventory.MerchantMenu&&market.getTradingPlayer()==user)return true;
        }catch(RuntimeException failure){
            market.setTradingPlayer(null);
            throw failure;
        }
        market.setTradingPlayer(null);return false;
    }
    @Override public MerchantOffers getOffers(){return catalog;}
    @Override public boolean canRestock(){return false;}
    @Override public boolean showProgressBar(){return false;}
    @Override public Player getTradingPlayer(){
        if(vendor==null||buyer==null||vendor.getTradingPlayer()!=buyer||!buyer.isAlive()||buyer.isSpectator()
                ||!vendor.isAlive()||vendor.isBaby()||vendor.isSleeping()||buyer.level()!=vendor.level()
                ||!(clinical?Screening.doctor(vendor):School.mentor(vendor))||!buyer.canInteractWithEntity(vendor,0)
                ||!vendor.blockPosition().closerThan(school,TownEvolution.RADIUS+1)
                ||!Access.write(buyer,school)
                ||TownBook.get(buyer.serverLevel()).reading(buyer.serverLevel(),school).active()!=TownEvolution.Grade.SCIENCE)
            return null;
        return buyer;
    }
    @Override public void setTradingPlayer(Player p){
        if(vendor!=null&&vendor.getTradingPlayer()==buyer&&p==null)vendor.setTradingPlayer(null);
    }
    @Override public void notifyTrade(MerchantOffer offer){
        offer.increaseUses();
        Town.award(buyer,"exchange");
    }
}
