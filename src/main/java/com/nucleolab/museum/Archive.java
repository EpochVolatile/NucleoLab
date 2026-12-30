package com.nucleolab.museum;

import com.nucleolab.engineering.Crew;
import com.nucleolab.engineering.Engineering;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.physics.collider.StandardModelParticle;
import com.nucleolab.physics.safety.Defence;
import com.nucleolab.plant.PlantReactorControllerBlockEntity;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import static com.nucleolab.museum.Museum.*;

/** Private player archive. The first measured record is kept, even after a copy is lent or lost. */
public final class Archive {
    private Archive(){}
    public static Stamp measured(ServerPlayer p, Piece kind, String source, double first, double second,int mode){
        return new Stamp(kind.id(),source,p.getGameProfile().getName(),p.server.overworld().getGameTime(),first,second,mode);
    }
    public static void observe(ServerPlayer p,Piece piece,String source,double first,double second,int mode){
        if(p==null || p.isSpectator() || !p.isAlive() || !collect.getAsBoolean())return;
        var file=p.getData(ARCHIVE);
        if(file.getCompound("measurements").contains(piece.id())){
            var previous=entry(p,piece);
            if(previous!=null && !(source.equals("collider")
                    && (previous.source().equals("cyclotron") || previous.source().equals("ring"))))return;
        }
        var value=measured(p,piece,source,first,second,mode);
        if(!value.valid())return;
        var records=file.getCompound("measurements");
        records.put(piece.id(),Stamp.CODEC.encodeStart(NbtOps.INSTANCE,value).getOrThrow());
        file.put("measurements",records);
        p.setData(ARCHIVE,file);
        com.nucleolab.team.Collective.refresh(p);
        p.displayClientMessage(text("recorded",piece.title()),true);
    }
    /** New single awards may carry their own provenance. Stackable process inputs keep their old identity. */
    public static ItemStack signed(ServerPlayer p,ItemStack item,Piece kind,String source,double first,double second){
        if(p!=null && collect.getAsBoolean() && !p.isSpectator() && p.isAlive()){
            observe(p,kind,source,first,second,0);
            item.set(STAMP.get(),measured(p,kind,source,first,second,0));
        }
        return item;
    }
    public static void particle(ServerPlayer p,StandardModelParticle kind,String source,double first,double second) {
        if(p==null || p.isSpectator() || !p.isAlive() || !collect.getAsBoolean())return;
        // A display model is not a correct answer at the collider. Leave its legacy progression alone.
        observe(p,Piece.valueOf(kind.name()),source,first,second,0);
    }
    public static Stamp entry(ServerPlayer p, Piece kind){
        var tag=p.getData(ARCHIVE).getCompound("measurements");
        if(tag.contains(kind.id())){
            var item=Stamp.CODEC.parse(NbtOps.INSTANCE,tag.get(kind.id())).result().orElse(null);
            if(item!=null && item.valid() && item.piece()==kind)return item;
        }
        var shared=com.nucleolab.team.Collective.exhibit(p,kind);
        if(shared!=null){
            var recorded=Stamp.CODEC.parse(NbtOps.INSTANCE,shared).result().orElse(null);
            if(recorded!=null&&recorded.valid()&&recorded.piece()==kind)return recorded;
        }
        if(kind.particle() && p.getData(GuideContent.DISCOVERY).standardModel().contains(kind.id()))
            return Stamp.relic(kind);
        return null;
    }
    static List<Stamp> list(ServerPlayer p){
        var items=new ArrayList<Stamp>();
        for(var kind:Piece.ALL){
            var s=entry(p,kind);
            if(s!=null && kind!=Piece.HONOUR)items.add(s);
        }
        return List.copyOf(items);
    }
    public static int balance(ServerPlayer p){return Math.clamp(p.getData(ARCHIVE).getInt("credits"),0,30000);}
    static boolean spend(ServerPlayer p,int price){
        int n=balance(p);
        if(price<1 || n<price)return false;
        var tag=p.getData(ARCHIVE);
        tag.putInt("credits",n-price);
        p.setData(ARCHIVE,tag);
        return true;
    }
    private static String rank(Defence.Case c){return "best_"+c.id();}
    public static int best(ServerPlayer p, Defence.Case c){return Math.clamp(p.getData(ARCHIVE).getInt(rank(c)),0,3);}
    public static void award(ServerPlayer p,String key){
        var goal=p.server.getAdvancements().get(com.nucleolab.NucleoLab.id("museum/"+key));
        if(goal!=null)p.getAdvancements().award(goal,"done");
    }

    static int score(ServerPlayer p, PlantReactorControllerBlockEntity plant, Defence.Trial trial){
        if(!trial.done() || !trial.restored() || !awards.getAsBoolean() || p.isSpectator())return 0;
        var grade=trial.grade();
        if(grade==Defence.Grade.S)commend(p,plant,trial.event());
        int before=best(p,trial.event());
        if(before>grade.ordinal())return 0;
        int delta=grade.credits()-(before>0?Defence.Grade.values()[before-1].credits():0);
        var tag=p.getData(ARCHIVE);
        tag.putInt(rank(trial.event()),grade.ordinal()+1);
        tag.putInt("credits",Math.min(30000,balance(p)+delta));
        p.setData(ARCHIVE,tag);
        com.nucleolab.team.Collective.refresh(p);
        p.giveExperiencePoints(delta);
        if(grade==Defence.Grade.S){
            var stamp=measured(p,Piece.HONOUR,"drill",trial.margin()*100,trial.turn(),trial.event().ordinal());
            ItemHandlerHelper.giveItemToPlayer(p,stamp.item());
            p.playNotifySound(SoundEvents.PLAYER_LEVELUP,net.minecraft.sounds.SoundSource.PLAYERS,.45f,1.13f);
            award(p,"steward");
            if(Defence.CASES.stream().allMatch(c->best(p,c)==3))award(p,"five");
        }
        return delta;
    }
    private static void commend(ServerPlayer p,PlantReactorControllerBlockEntity plant, Defence.Case scenario) {
        var data=plant.getPersistentData();
        // Legacy plants have no signature. An assigned engineer may attend with their own board.
        var off=p.getOffhandItem();
        UUID id=data.hasUUID("nucleolab:calibrated_by")?data.getUUID("nucleolab:calibrated_by"):
                off.is(Engineering.BOARD.get())?off.get(Engineering.EMPLOYEE.get()):null;
        if(id==null || !(p.serverLevel().getEntity(id) instanceof Villager v)
                || !v.isAlive() || !Crew.engineer(v) || !Crew.assigned(v) || !Crew.allowed(p,v)
                || !v.blockPosition().closerThan(plant.getBlockPos(),96))return;
        var file=v.getData(Engineering.SERVICE);
        String key="passed_"+scenario.id();
        if(file.getBoolean(key))return;
        file.putBoolean(key,true);
        v.setData(Engineering.SERVICE,file);
        Crew.commend(v);
        p.sendSystemMessage(text("commend",Crew.name(v),Crew.service(v).safeRun()));
    }
}
