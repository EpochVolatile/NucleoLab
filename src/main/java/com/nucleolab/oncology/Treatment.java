package com.nucleolab.oncology;

import com.nucleolab.accelerator.*;
import com.nucleolab.medicine.PetCtScannerBlockEntity;
import com.nucleolab.physics.medicine.PetSpectTomographSimulator.ImagingModality;
import com.nucleolab.physics.oncology.Exposure.Lesion;
import com.nucleolab.physics.oncology.Theranostics;
import com.nucleolab.physics.oncology.Theranostics.*;
import com.nucleolab.quantumbio.NuclearMriBlockEntity;
import com.nucleolab.radiation.RadiationContent;
import java.util.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.gossip.GossipType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import static com.nucleolab.oncology.Clinic.*;

public final class Treatment {
    private Treatment(){}
    private static LivingEntity patient(ServerPlayer p,UUID id){
        if(id==null || id.equals(p.getUUID()))return p;
        if(p.serverLevel().getEntity(id) instanceof Villager v && v.isAlive() && v.distanceTo(p)<=12
                && com.nucleolab.engineering.Crew.allowed(p,v))return v;
        say(p,"absent");
        return null;
    }
    public static void image(ServerPlayer p,PetCtScannerBlockEntity scanner){
        if(Screening.held(p,MONITOR.get()).isEmpty())return;
        boolean pet=scanner.modality()==ImagingModality.TOF_PET_CT;
        for(int i=0;i<2;i++){
            var stack=scanner.inventory().getStackInSlot(i);
            var lot=ClinicalBatch.read(stack);
            if(lot!=null && lot.stage()==ClinicalBatch.CHECKED && lot.matches(stack)
                    && lot.isotope().equals(pet?"f18":"tc99m") && lot.activity(p.level().getGameTime())>=.01){
                if(issue(p,pet?"pet":"spect",scanner.evaluate().tumorContrastRatio()))
                    scanner.inventory().extractItem(i,1,false);
                return;
            }
        }
        say(p,"tracer");
    }
    public static void image(ServerPlayer p,NuclearMriBlockEntity scanner){
        if(Screening.held(p,MONITOR.get()).isEmpty())return;
        if(scanner.fieldTesla()!=3){say(p,"field");return;}
        var r=scanner.evaluate();
        issue(p,"mri",Theranostics.contrast(r.whiteMatterSignal(),r.csfFluidSignal()));
    }
    private static boolean issue(ServerPlayer p,String modality,double contrast){
        var tool=Screening.held(p,MONITOR.get());
        var e=patient(p,tool.get(PATIENT.get()));
        if(e==null)return false;
        var h=e.getData(HEALTH);
        if(h.stage()==0){Screening.screen(e,p);return false;}
        if(!modality.equals(h.lesion().imaging())){say(p,"need",msg(h.lesion().imaging()));return false;}
        var paper=REPORT.toStack();
        var report=new Report(e.getUUID(),Screening.name(e),h.episode(),h.lesion(),h.stage(),modality,
                modality.equals("pet")?Theranostics.suv(contrast,h.stage()):contrast,contrast,"");
        paper.set(RECORD.get(),report);
        e.setData(HEALTH,h.screen());
        ItemHandlerHelper.giveItemToPlayer(p,paper);
        say(p,"finding",msg(h.lesion().name()),msg("stage"+h.stage()));
        if(h.stage()==1)award(p,"early");
        return true;
    }
    public static boolean synthesize(ServerPlayer p,ItemStack input){
        return synthesize(p,input,null);
    }
    static boolean synthesize(ServerPlayer p,ItemStack input,com.nucleolab.process.BatchLine bench){
        // Copy an anonymised slide from a current finding. The medical report never leaves its owner.
        if(bench!=null && input.is(com.nucleolab.museum.Museum.BLANK.get()) && p.getOffhandItem().is(REPORT.get())){
            var record=p.getOffhandItem().get(RECORD.get());
            if(record==null)return false;
            var patient=patient(p,record.patient());
            if(patient==null || !record.current(patient)){say(p,"stale");return false;}
            input.shrink(1);
            ItemHandlerHelper.giveItemToPlayer(p,com.nucleolab.xfel.Xfel.SPECIMEN.toStack());
            p.displayClientMessage(com.nucleolab.xfel.Xfel.text("aliquot"),true);
            return true;
        }
        var recipe=com.nucleolab.process.ProcessRecipe.find(p.level(),BENCH.get(),input,p.getOffhandItem());
        if(recipe==null){say(p,"qc");return false;}
        var drug=recipe.produce(input,0,1).getFirst();
        if(bench!=null)bench.stamp(p,recipe,drug);
        if(recipe.inputs().size()==2)p.getOffhandItem().shrink(1);
        input.shrink(1);
        ItemHandlerHelper.giveItemToPlayer(p,drug);
        if(drug.getOrDefault(com.nucleolab.xfel.Xfel.GUIDED.get(),false))
            p.displayClientMessage(com.nucleolab.xfel.Xfel.text("targeted"),true);
        else say(p,"release",drug.getHoverName());
        return true;
    }
    private record Case(LivingEntity entity,Report report) {}
    private static Case match(ServerPlayer p,Route route){
        var report=Screening.held(p,REPORT.get()).get(RECORD.get());
        if(report==null){say(p,"use");return null;}
        var e=patient(p,report.patient());
        if(e==null)return null;
        if(!report.current(e)){say(p,"stale");return null;}
        if(!route.indicated(report.lesion())){say(p,"path."+report.lesion().name());return null;}
        return new Case(e,report);
    }
    public static boolean medicate(ServerPlayer p,ItemStack stack){
        Route route=stack.is(BPA.get())?Route.BNCT:stack.is(IODINE.get())?Route.I131:
                stack.is(LUTETIUM.get())?Route.LU177:stack.is(ACTINIUM.get())?Route.AC225:null;
        if(route==null)return false;
        var c=match(p,route);
        if(c==null)return false;
        if(route==Route.BNCT){
            var h=c.entity.getData(HEALTH);
            if(!h.boron()){
                if(guided(stack))c.entity.setData(com.nucleolab.xfel.Xfel.INFUSION,h.episode());
                else c.entity.removeData(com.nucleolab.xfel.Xfel.INFUSION);
                c.entity.setData(HEALTH,h.infuse());stack.shrink(1);
            }
            say(p,"infused");return true;
        }
        var lot=ClinicalBatch.read(stack);
        if(lot==null || lot.stage()!=ClinicalBatch.CHECKED || !lot.isotope().equalsIgnoreCase(route.name())
                || !(lot.activity(p.level().getGameTime())>=1)){say(p,"expired");return false;}
        var response=Theranostics.uptake(Isotope.valueOf(route.name()),lot.activity(p.level().getGameTime())/lot.mbq());
        if(route!=Route.I131 && guided(stack))response=com.nucleolab.physics.xfel.Materials.mapped(response);
        if(!complete(p,c,route,response))return false;
        stack.shrink(1);
        if(route==Route.I131)say(p,"distance");
        return true;
    }
    private static boolean guided(ItemStack stack){
        return stack.getOrDefault(com.nucleolab.xfel.Xfel.GUIDED.get(),false)
                && com.nucleolab.xfel.Xfel.benefits.getAsBoolean();
    }
    public static boolean loadedBoron(ServerPlayer p,ItemStack reportStack){
        var report=reportStack.get(RECORD.get());
        if(report==null || report.lesion()!=Lesion.GLIOMA)return false;
        var e=report.patient().equals(p.getUUID())?p:p.serverLevel().getEntity(report.patient());
        return e instanceof LivingEntity patient && patient.isAlive() && patient.distanceTo(p)<=12
            && report.current(patient) && patient.getData(HEALTH).boron();
    }
    public static boolean gantry(ServerPlayer p,RadiotherapyBlockEntity gantry,boolean epithermal){
        Route route=gantry.bnctMode()?Route.BNCT:gantry.modalityOrdinal()==2?Route.CARBON:Route.PROTON;
        var c=match(p,route);
        if(c==null)return false;
        if(route==Route.BNCT){
            var h=c.entity.getData(HEALTH);
            if(!h.boron()){say(p,"need_bpa");return false;}
            var capture=Theranostics.capture(true,epithermal,1);
            if(c.entity.hasData(com.nucleolab.xfel.Xfel.INFUSION)
                    && c.entity.getData(com.nucleolab.xfel.Xfel.INFUSION)==h.episode()
                    && com.nucleolab.xfel.Xfel.benefits.getAsBoolean())capture=com.nucleolab.physics.xfel.Materials.mapped(capture);
            return complete(p,c,route,capture);
        }
        return complete(p,c,route,Theranostics.beam(gantry.evaluateBragg(),15));
    }
    public static boolean flash(ServerPlayer p){
        var c=match(p,Route.FLASH);
        if(c==null || !complete(p,c,Route.FLASH,Theranostics.pulse(10,80)))return false;
        say(p,"pulse");
        return true;
    }
    private static boolean complete(ServerPlayer p,Case c,Route route,Response response){
        var e=c.entity;
        var h=e.getData(HEALTH);
        if(!response.clears(h.stage())){say(p,"weak");return false;}
        e.removeData(com.nucleolab.xfel.Xfel.INFUSION);
        e.setData(HEALTH,h.recover());
        Screening.symptoms(e,0);
        if(e instanceof net.minecraft.world.entity.npc.Villager v)com.nucleolab.team.Community.patient(v,false);
        com.nucleolab.team.Collective.record(p,"care/"+e.getUUID());
        var cert=FOLLOWUP.toStack();
        cert.set(RECORD.get(),c.report.completed(route.name()));
        ItemHandlerHelper.giveItemToPlayer(p,cert);
        say(p,"recovery",c.report.name(),msg(route.name()));
        award(p,route.name().toLowerCase(Locale.ROOT));
        var level=p.serverLevel();
        level.sendParticles(ParticleTypes.HEART,e.getX(),e.getY()+2,e.getZ(),14,.48,.26,.48,.02);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER,e.getX(),e.getY()+1,e.getZ(),48,.7,.7,.7,.04);
        level.playSound(null,e.blockPosition(),SoundEvents.PLAYER_LEVELUP,SoundSource.PLAYERS,.5f,1.24f);
        if(e instanceof Villager v){
            com.nucleolab.engineering.Referrals.health(v);
            boolean healthy=true;
            var community=new LinkedHashSet<>(level.getEntitiesOfClass(Villager.class,v.getBoundingBox().inflate(64)));
            // Include loaded residents at the original meeting place after an escort to a distant clinic.
            v.getBrain().getMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.MEETING_POINT)
                    .filter(home->home.dimension().equals(level.dimension()))
                    .ifPresent(home->community.addAll(level.getEntitiesOfClass(Villager.class,
                            new net.minecraft.world.phys.AABB(home.pos()).inflate(64))));
            for(var neighbor:community){
                neighbor.getGossips().add(p.getUUID(),GossipType.MAJOR_POSITIVE,20);
                if(neighbor.getData(HEALTH).stage()!=0)healthy=false;
            }
            ItemHandlerHelper.giveItemToPlayer(p,com.nucleolab.museum.Archive.signed(p,PENNANT.toStack(),
                    com.nucleolab.museum.Piece.HEALER,"clinic",community.size(),
                    community.stream().filter(n->n.getData(HEALTH).stage()==0).count()));
            ItemHandlerHelper.giveItemToPlayer(p,new ItemStack(Items.GOLDEN_APPLE,2));
            var notes=new ItemStack(Items.BOOK);
            notes.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,msg("paper"));
            notes.set(net.minecraft.core.component.DataComponents.LORE,new net.minecraft.world.item.component.ItemLore(
                    List.of(msg(route.name()),msg("after"))));
            ItemHandlerHelper.giveItemToPlayer(p,notes);
            if(healthy)award(p,"village");
        }
        return true;
    }
}
