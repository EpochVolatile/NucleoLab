package com.nucleolab.plant;

import com.nucleolab.accelerator.*;
import com.nucleolab.field.Field;
import com.nucleolab.frontier.FrontierContent;
import com.nucleolab.fuel.*;
import com.nucleolab.physics.plant.*;
import com.nucleolab.sample.SampleContent;
import com.nucleolab.team.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import static com.nucleolab.physics.plant.IndustrialRoutes.*;

public final class IndustrialService {
    private IndustrialService(){}
    public static IndustrialRoutes route(PlantReactorControllerBlockEntity c){
        return c.classified()==null||!c.classified().operable()?OTHER:IndustrialRoutes.of(c.classified().archetype());
    }
    public static boolean hot(PlantReactorControllerBlockEntity c){
        return Progression.routes.getAsBoolean()&&!c.standby()&&c.isRunning()&&c.liveThermalPowerMW()>0
                &&route(c).industrial(c.reactorState().coolantOutletK());
    }
    public static ItemStack product(IndustrialRoutes route,ItemStack in,long time){
        if(route==MEDICAL){
            if(in.is(Field.YB.get())){
                var item=IrradiatedCapsuleItem.of("lu177","reactor_rabbit",12000);
                item.set(AcceleratorContent.CLINICAL_BATCH.get(),new ClinicalBatch(java.util.UUID.randomUUID(),
                        "lu177",time,12000,com.nucleolab.physics.oncology.Theranostics.Isotope.LU177.minutes,ClinicalBatch.TARGET));
                return item;
            }
            if(in.is(Items.LAPIS_LAZULI))return SampleContent.sample("co60");
            if(in.is(Items.QUARTZ))return SampleContent.sample("mo99");
        }
        if(route==RECYCLE){
            if(in.is(FuelContent.DEPLETED.get()))return PlantContent.FUEL_MOX.toStack(2);
            var sample=in.get(SampleContent.COMPONENT.get());
            if(sample!=null&&sample.primaryNuclideId().equals("th232"))return PlantContent.FUEL_THORIUM_SALT.toStack(2);
            if(in.is(FrontierContent.MINOR_ACTINIDE_TARGET.get())||SpentFuelAssemblyItem.cooled(in))
                return Field.REPAIRED.toStack();
        }
        return ItemStack.EMPTY;
    }
    public static boolean service(PlantReactorControllerBlockEntity c,ServerPlayer p,ItemStack in){
        if(!Progression.routes.getAsBoolean()||!Access.write(p,c)||p.isSpectator()||p.level()!=c.getLevel()
                ||!p.canInteractWithBlock(c.getBlockPos(),1)||c.isRemoved())return false;
        c.inspect();
        var route=route(c);
        var out=product(route,in,p.level().getGameTime());
        if(out.isEmpty())return false;
        if(!c.useBatch()){
            p.sendSystemMessage(Collective.text("batch",c.batchProgress()));return true;
        }
        var feed=in.copyWithCount(1);
        in.shrink(1);
        for(int i=0;i<(route==MEDICAL?2:1);i++){
            if(i!=0)out=product(route,feed,p.level().getGameTime());
            if(!out.isEmpty())ItemHandlerHelper.giveItemToPlayer(p,out);
        }
        Collective.record(p,"standard/"+route.name());
        return true;
    }
}
