package com.nucleolab.oncology;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.nucleolab.physics.oncology.Exposure.Lesion;
import java.util.Locale;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.Villager;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import static net.minecraft.commands.Commands.literal;
import static com.nucleolab.oncology.Clinic.*;

public final class OncologyCommands {
    public static LiteralArgumentBuilder<CommandSourceStack> commands(){
        var root=literal("oncology").executes(c->{say(c.getSource().getPlayerOrException(),"tutorial");return 1;});
        for(String target:new String[]{"self","villager"}){
            var group=literal(target).requires(s->s.hasPermission(2));
            for(var type:Lesion.values())if(type!=Lesion.NONE)
                group.then(literal(type.name().toLowerCase(Locale.ROOT)).executes(c->{
                    var p=c.getSource().getPlayerOrException();
                    LivingEntity patient=p;
                    if(target.equals("villager")){
                        patient=p.serverLevel().getEntitiesOfClass(Villager.class,p.getBoundingBox().inflate(10))
                                .stream().filter(v->!v.isBaby()).min(java.util.Comparator.comparingDouble(p::distanceTo)).orElse(null);
                        if(patient==null){say(p,"absent");return 0;}
                    }
                    var state=patient.getData(HEALTH);
                    if(state.stage()!=0){say(p,"busy");return 0;}
                    patient.setData(HEALTH,state.onset(type));
                    var tool=MONITOR.toStack();
                    if(patient!=p)tool.set(PATIENT.get(),patient.getUUID());
                    ItemHandlerHelper.giveItemToPlayer(p,tool);
                    Screening.screen(patient,p);
                    return 1;
                }));
            root.then(group);
        }
        return root;
    }
}
