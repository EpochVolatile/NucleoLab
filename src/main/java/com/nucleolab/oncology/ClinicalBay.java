package com.nucleolab.oncology;

import com.nucleolab.machine.FieldMeshes;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** One drawing for placement and inspection. Origin at the console, looking into the room. */
public enum ClinicalBay {
    ELECTRON, CAPTURE;

    public Map<BlockPos,BlockState> draw(BlockPos console,Direction f){
        var parts=new LinkedHashMap<BlockPos,BlockState>();
        if(this==ELECTRON){
            mesh(parts,console,f,"pulsemeter",0,0);
            mesh(parts,console,f,"mobilebeam",3,3);
        }else{
            mesh(parts,console,f,"bnctchair",-3,3);
            mesh(parts,console,f,"bnctport",-3,4);
        }
        return parts;
    }

    private static void mesh(Map<BlockPos,BlockState> parts,BlockPos p,Direction f,String id,int x,int z){
        FieldMeshes.draw(id,f,(q,s)->parts.put(p.relative(f,z+q.getZ()).relative(f.getClockWise(),x+q.getX())
                .above(q.getY()),s));
    }

    public boolean ready(Level level,BlockPos console,Direction f,ServerPlayer player){
        for(var e:draw(console,f).entrySet()){
            var p=e.getKey();
            if(!level.isLoaded(p)||level.getBlockState(p)!=e.getValue()){
                if(player!=null)Clinic.say(player,"inspect",p.getX(),p.getY(),p.getZ());
                return false;
            }
        }
        return true;
    }

    public static void measure(ServerPlayer player,BlockPos console,Direction f){
        var level=player.serverLevel();
        if(!ELECTRON.ready(level,console,f,player))return;
        if(Screening.held(player,Clinic.REPORT.get()).isEmpty()){
            Clinic.say(player,"phantom");
        }else if(!Treatment.flash(player))return;
        var point=console.getCenter().relative(f,2.375).relative(f.getClockWise(),3);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD,
                point.x,point.y+.48,point.z,8,.055,.035,.055,0);
    }
}
