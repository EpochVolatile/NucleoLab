package com.nucleolab.oncology;

import com.nucleolab.climate.ClimateData;
import com.nucleolab.team.ResearchData;
import com.nucleolab.physics.climate.Atmosphere;
import com.nucleolab.physics.oncology.Exposure;
import java.util.UUID;
import net.minecraft.nbt.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RecoveryTest {
    @Test void retainValidRowsAndKeepUnknownLocksPrivate(){
        var input=new CompoundTag();
        var people=new CompoundTag();
        var owner=UUID.randomUUID();
        people.putInt("old name",42);
        people.putInt(owner.toString(),7);
        input.put("pupils",people);
        input.putDouble("ppm",Double.NaN);
        input.putLong("coal",-1);
        input.putLong("nuclear",Long.MAX_VALUE);
        var climate=ClimateData.load(input,null);
        assertEquals(Atmosphere.START,climate.ppm());
        assertEquals(Atmosphere.START,ClimateData.load(new CompoundTag(),null).ppm());
        assertEquals(7,climate.study(owner));
        var saved=climate.save(new CompoundTag(),null);
        assertEquals(0,saved.getLong("coal"));
        assertEquals(Long.MAX_VALUE,saved.getLong("nuclear"));

        var locks=new ListTag();
        var lock=new CompoundTag();
        lock.putLong("host",123);
        lock.putString("world","minecraft:overworld");
        lock.putString("policy","obsolete");
        lock.putUUID("owner",owner);
        locks.add(lock);
        input.put("facilities",locks);
        input.put("personal",people);
        var teams=new ListTag();
        teams.add(new CompoundTag());
        input.put("teams",teams);
        var restored=ResearchData.load(input,null).save(new CompoundTag(),null);
        var entry=restored.getList("facilities",Tag.TAG_COMPOUND).getCompound(0);
        assertEquals("PRIVATE",entry.getString("policy"));
        assertEquals(owner,entry.getUUID("owner"));
    }

    @Test void roomHistoryRejectsInvalidCoordinatesAndKeepsFiniteValues(){
        var tag=new CompoundTag();
        tag.putLongArray("bad",new long[]{0,0});
        tag.putLongArray("42",new long[]{-1,Double.doubleToLongBits(Double.POSITIVE_INFINITY)});
        tag.putLongArray("43",new long[]{-10,Double.doubleToLongBits(12.5)});
        var saved=RoomAir.load(tag,null).save(new CompoundTag(),null);
        assertEquals(1,saved.size());
        assertArrayEquals(new long[]{0,Double.doubleToLongBits(12.5)},saved.getLongArray("43"));
        var h=new Exposure.Health(0,Exposure.Lesion.NONE,0,false,false,Long.MAX_VALUE,0);
        assertEquals(Long.MAX_VALUE,h.onset(Exposure.Lesion.GLIOMA).episode());
    }
}
