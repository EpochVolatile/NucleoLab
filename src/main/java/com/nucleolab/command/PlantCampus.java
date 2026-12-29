package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.command.VesselGallery.Exhibit;
import com.nucleolab.ic.NeutronDetectorBenchBlockEntity;
import com.nucleolab.plant.PlantReactorControllerBlockEntity;
import com.nucleolab.plant.WorkingVessel;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Additional plots reserved before the court, either flank or any machine is placed. */
final class PlantCampus {
    private final Map<Exhibit,BlockPos> panels=new EnumMap<>(Exhibit.class);
    private final Map<BlockPos,BlockState> blocks=new LinkedHashMap<>();
    private final ServerPlayer player;
    private final Direction forward;
    private final BlockPos base;
    private final List<ScalePlate> plates=new java.util.ArrayList<>();
    private BlockPos blocked;
    private final boolean gif;

    static int farRow(List<ScaleSites.Hall> wings) {
        return Math.max(49,wings.stream().mapToInt(h->h.plan().depth()).max().orElse(0))+4;
    }
    private record Plot(Exhibit type,int x,boolean rear) {}
    private static final List<Plot> GIF=List.of(new Plot(Exhibit.VHTR,-78,false),
            new Plot(Exhibit.LFR,-14,false),new Plot(Exhibit.GFR,50,false),
            new Plot(Exhibit.SFR,-50,true),new Plot(Exhibit.MSR,14,true),new Plot(Exhibit.SCWR,78,true));

    /** Generate demanding immutable templates on demand, one drawing at a time. */
    static void templates(boolean gif,List<Runnable> steps) {
        if(gif)for(var p:GIF)steps.add(()->WorkingVessel.of(p.type));
        else steps.add(()->WorkingVessel.of(Exhibit.PWR));
    }
    static int galleryHeight() {
        return 1+GIF.stream().flatMap(p->WorkingVessel.of(p.type).construction().keySet().stream())
                .mapToInt(BlockPos::getY).max().orElseThrow();
    }

    PlantCampus(ServerPlayer player,boolean gif,List<ScaleSites.Hall> wings) throws CommandSyntaxException {
        this.player=player;
        this.gif=gif;
        base=PlannedPlacement.origin(player);
        forward=PlannedPlacement.forward(player);
        if(!gif) {
            PlannedPlacement.section(()->{reserve(Exhibit.PWR,14,15,forward);return 1;});
            return;
        }
        int far=farRow(wings);
        for(var p:GIF)PlannedPlacement.section(()->{
            reserve(p.type,p.x,p.rear?far:-6,p.rear?forward:forward.getOpposite());
            return 1;
        });
        PlannedPlacement.section(()->{paths(far);return 1;});
    }

    private void paths(int far){
        for(int x=-79;x<=79;x++)for(int a:new int[]{-6,-5,far,far-1})
            blocks.put(at(x,a),(x%8==0?Blocks.SEA_LANTERN:Blocks.POLISHED_ANDESITE).defaultBlockState());
        for(int z=44;z<far-1;z++)for(int x=-1;x<=1;x++)
            blocks.put(at(x,z),(x==0?Blocks.CYAN_CONCRETE:Blocks.SMOOTH_STONE).defaultBlockState());
    }

    private BlockPos at(int x,int z) { return base.relative(forward.getClockWise(),x).relative(forward,z); }

    private void reserve(Exhibit type,int x,int z,Direction f) {
        if(blocked!=null)return;
        var unit=WorkingVessel.of(type);
        var origin=at(x,z);
        var panel=origin.relative(f,4).above();
        panels.put(type,panel);
        var lo=origin.relative(f).relative(f.getClockWise(),unit.turbineX-19);
        var hi=origin.relative(f,unit.depth()).relative(f.getClockWise(),type.radius())
                .above(unit.construction().keySet().stream().mapToInt(BlockPos::getY).max().orElseThrow());
        blocked=ScaleSites.obstruction(player,lo,hi);
        if(blocked!=null)return;
        for(var key:unit.construction().keySet()) {
            var p=unit.at(panel,f.getOpposite(),key);
            if(blocks.putIfAbsent(p,unit.oriented(key,f))!=null) {blocked=p;return;}
        }
        var plate=ScalePlate.plan(blocks,origin,f,type.displayName(),ScalePlate.vesselSize(unit));
        if(plate!=null)plates.add(plate);
        var shaft=ScalePlate.machine(blocks,origin,f,unit);
        if(shaft!=null)plates.add(shaft);
    }

    BlockPos obstruction() {
        if(blocked!=null)return blocked;
        // The queued path checks every cell in joinSheets, including borders,
        // ownership and clearance, after all plots are known and before any write.
        if(!PlannedPlacement.stagingCampus())for(var p:blocks.keySet()) {
            var level=player.serverLevel();
            if(!level.isInWorldBounds(p)||!level.getWorldBorder().isWithinBounds(p)||!level.isLoaded(p)
                    ||!level.isEmptyBlock(p)||!level.mayInteract(player,p))return p;
        }
        if(gif) {
            var hit=ScaleSites.obstruction(player,at(-79,-6),at(79,-5).above(2));
            if(hit!=null)return hit;
            int end=panels.get(Exhibit.MSR).subtract(base).get(forward.getAxis())*forward.getAxisDirection().getStep()-4;
            hit=ScaleSites.obstruction(player,at(-79,end-1),at(79,end).above(2));
            if(hit!=null)return hit;
            return ScaleSites.obstruction(player,at(-1,44),at(1,end-2).above(2));
        }
        return null;
    }
    BlockPos panel(Exhibit type) {return panels.get(type);}
    boolean place(CommandSourceStack source) {
        var level=player.serverLevel();
        if(!PlannedPlacement.place(source,level,blocks))return false;
        PlannedPlacement.finish(()->{plates.forEach(p->p.write(level));return 1;});
        // Yield between commissioning steps on a live server. Keep the original
        // 48 quarter-second steps, the plate order and the synchronous demo path.
        for(var e:panels.entrySet()) {
            var console=e.getValue();
            if(!PlannedPlacement.finishCheck(()->{
                if(!(level.getBlockEntity(console) instanceof PlantReactorControllerBlockEntity core))return false;
                core.bind(e.getKey());
                core.configure(WorkingVessel.of(e.getKey()).coolant,e.getKey()==Exhibit.MSR?.32:.22,true);
                return true;
            }))return false;
            for(int batch=0;batch<12;batch++){
                boolean report=batch==11;
                if(!PlannedPlacement.finishCheck(()->{
                    if(!(level.getBlockEntity(console) instanceof PlantReactorControllerBlockEntity core))return false;
                    for(int i=0;i<4 && core.isRunning();i++)core.advance(.25);
                    if(report)core.reportFault(player);
                    return true;
                }))return false;
            }
        }
        return true;
    }

    void linkHall(List<ScaleSites.Hall> wings) {
        if(gif)return;
        var wing=wings.getLast();
        for(var part:wing.plan().hardware().keySet()) {
            var p=at(wing.x()+part.getX(),part.getZ()).above(part.getY());
            if(player.serverLevel().getBlockEntity(p) instanceof com.nucleolab.metrology.NeutronCalibrationBlockEntity hall) {
                if(hall.inventory().getStackInSlot(0).isEmpty()) {
                    hall.configureShadowCone(com.nucleolab.physics.metrology.NeutronStandardsSimulator.NeutronStandardSource.CF252,150,true,false);
                    hall.inventory().setStackInSlot(0,com.nucleolab.ic.IcContent.HE3_NEUTRON_TUBE.toStack());
                    hall.inventory().setStackInSlot(1,com.nucleolab.metrology.MetrologyContent.SHADOW_CONE_ASSEMBLY.toStack());
                    hall.inventory().setStackInSlot(2,com.nucleolab.metrology.MetrologyContent.CALIBRATION_CERTIFICATE.toStack());
                }
                for(int x:new int[]{-9,-7})
                    if(player.serverLevel().getBlockEntity(at(x,6).above()) instanceof NeutronDetectorBenchBlockEntity bench)
                        bench.bindHall(p);
                return;
            }
        }
    }
}
