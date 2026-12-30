package com.nucleolab.metrology;

import com.nucleolab.climate.ClimateContent;
import com.nucleolab.detector.*;
import com.nucleolab.field.Field;
import com.nucleolab.physics.progression.InstrumentCheck;
import com.nucleolab.radiation.RadiationContent;
import com.nucleolab.sample.NuclideAnalyzerBlockEntity;
import com.nucleolab.team.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

import static com.nucleolab.engineering.Engineering.CHECKED_AT;

public final class InstrumentService {
    private InstrumentService(){}
    private static final String KEY="nucleolab:instrument_check";
    public static boolean current(ItemStack s,long now){
        return !Progression.calibration.getAsBoolean()||InstrumentCheck.valid(s.getOrDefault(CHECKED_AT.get(),-1L),now);
    }
    public static boolean current(BlockEntity b){
        var data=b.getPersistentData();
        return !Progression.calibration.getAsBoolean()||data.contains(KEY)&&InstrumentCheck.valid(data.getLong(KEY),b.getLevel().getGameTime());
    }
    public static boolean calibrate(ServerPlayer p,BlockPos pos,ItemStack s){
        var l=p.serverLevel();
        if(!Progression.calibration.getAsBoolean()||p.isSpectator()||!l.isLoaded(pos)||!p.canInteractWithBlock(pos,1)
                ||Access.right(p,pos)!=com.nucleolab.team.AccessPolicy.Right.WRITE||!l.mayInteract(p,pos))return false;
        var b=l.getBlockEntity(pos);
        String model;
        if(s.is(RadiationContent.GAMMA.asItem())&&b instanceof NuclideAnalyzerBlockEntity){
            b.getPersistentData().putLong(KEY,l.getGameTime());b.setChanged();model="analyzer";
        }else{
            if(!s.is(ClimateContent.COMPASS.get())&&!s.is(Field.PROBE.get())&&!s.is(DetectorContent.HANDHELD_SPECTROMETER.get()))return false;
            if(!l.getBlockState(pos).is(RadiationContent.GAMMA.get())&&!(b instanceof ClinicalCalibratorBlockEntity well&&well.ready(p)))return false;
            if(s.is(DetectorContent.HANDHELD_SPECTROMETER.get())){
                var probe=HandheldGammaSpectrometerItem.installedProbe(s);
                if(probe==null||!probe.calibrated()){p.sendSystemMessage(Collective.text("mca"));return true;}
            }
            s.set(CHECKED_AT.get(),l.getGameTime());
            model=BuiltInRegistries.ITEM.getKey(s.getItem()).getPath();
        }
        Collective.record(p,"metrology/"+model);
        p.displayClientMessage(Collective.text("checked"),true);return true;
    }
    public static BlockPos reading(ItemStack s,long now,BlockPos q){
        if(current(s,now))return q;
        return new BlockPos(InstrumentCheck.coordinate(q.getX(),false),InstrumentCheck.coordinate(q.getY(),false),
                            InstrumentCheck.coordinate(q.getZ(),false));
    }
}
