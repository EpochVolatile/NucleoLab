package com.nucleolab.oncology;

import com.mojang.serialization.Codec;
import com.nucleolab.physics.oncology.Exposure.Health;
import com.nucleolab.physics.oncology.Exposure.Lesion;
import com.nucleolab.physics.xfel.FreeElectronLaser.Sample;
import com.nucleolab.radiation.DailyDose;
import com.nucleolab.radiation.PlayerRadiation;
import com.nucleolab.xfel.Movie;
import java.util.List;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PersistentReadingsTest {
    private static <T> CompoundTag saved(Codec<T> codec,T value) {
        var tag=codec.encodeStart(NbtOps.INSTANCE,value).getOrThrow();
        assertEquals(value,codec.parse(NbtOps.INSTANCE,tag).getOrThrow());
        return (CompoundTag)tag;
    }

    @Test void obsoleteNamesDoNotThrowOrIssueNewEvidence() {
        var exam=saved(Clinic.CODEC,new Health(14.25,Lesion.GLIOMA,710,true,true,8,10));
        exam.putString("lesion","retired");
        var restored=Clinic.CODEC.parse(NbtOps.INSTANCE,exam).getOrThrow();
        assertEquals(Lesion.NONE,restored.lesion());
        assertEquals(8,restored.episode());
        assertEquals(14.25,restored.score());
        assertEquals(Health.CLEAR,Clinic.CODEC.parse(NbtOps.INSTANCE,new CompoundTag()).getOrThrow());
        assertEquals(7,saved(Clinic.CODEC,Health.CLEAR).size());

        var report=saved(Report.CODEC,new Report(UUID.randomUUID(),"test",8,Lesion.GLIOMA,1,"mri",.5,.7,""));
        report.putString("lesion","retired");
        assertTrue(Report.CODEC.parse(NbtOps.INSTANCE,report).error().isPresent());
        var film=saved(Movie.Shot.CODEC,new Movie.Shot(Sample.values()[0],120,30));
        film.putString("material","retired");
        assertTrue(Movie.Shot.CODEC.parse(NbtOps.INSTANCE,film).error().isPresent());
    }

    @Test void damagedNumericFieldsRetainOtherReadings() {
        for(double d:new double[]{-1,Double.NaN,Double.NEGATIVE_INFINITY,Double.POSITIVE_INFINITY}) {
            var dose=saved(PlayerRadiation.CODEC,PlayerRadiation.initial());
            dose.putDouble("cumulative",28);
            dose.putDouble("neutron",d);
            var fixed=PlayerRadiation.CODEC.parse(NbtOps.INSTANCE,dose).getOrThrow();
            assertEquals(28,fixed.cumulative());
            assertEquals(0,fixed.rate().neutron());
            assertEquals(.08,fixed.rate().gamma());

            var day=saved(DailyDose.CODEC,new DailyDose(6,32));
            day.putDouble("dose",d);
            assertEquals(new DailyDose(6,0),DailyDose.CODEC.parse(NbtOps.INSTANCE,day).getOrThrow());
            var health=saved(Clinic.CODEC,new Health(4,Lesion.SOLID,240,true,false,5,6));
            for(var field:List.of("risk","time","followup"))health.putDouble(field,d);
            assertEquals(new Health(0,Lesion.SOLID,0,true,false,5,0),Clinic.CODEC.parse(NbtOps.INSTANCE,health).getOrThrow());
            if(!Double.isFinite(d)){
                var paper=saved(Report.CODEC,new Report(UUID.randomUUID(),"test",1,Lesion.SOLID,1,"pet",1,1,""));
                paper.putDouble("contrast",d);
                assertTrue(Report.CODEC.parse(NbtOps.INSTANCE,paper).error().isPresent());
            }
        }
        var extreme=saved(PlayerRadiation.CODEC,PlayerRadiation.initial());
        extreme.putDouble("beta",Double.MAX_VALUE);
        extreme.putDouble("alpha",Double.MAX_VALUE);
        assertEquals(PlayerRadiation.initial(),PlayerRadiation.CODEC.parse(NbtOps.INSTANCE,extreme).getOrThrow());
    }
}
