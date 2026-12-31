package com.nucleolab.gametest;

import com.nucleolab.oncology.Vitals;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class SteadyGameTests {
    @GameTest(template="lab",batch="machine_recovery",timeoutTicks=240)
    public static void fixedMachineLayoutsSurviveIncompleteTags(GameTestHelper h) {
        var level=h.getLevel();
        var pos=h.absolutePos(new net.minecraft.core.BlockPos(5,5,5));
        var registry=net.minecraft.core.registries.BuiltInRegistries.BLOCK;
        int checked=0;
        for(var block:registry){
            var id=registry.getKey(block);
            var state=block.defaultBlockState();
            if(!id.getNamespace().equals("nucleolab")||!state.hasBlockEntity())continue;
            level.setBlock(pos,state,18);
            var original=level.getBlockEntity(pos);
            h.assertTrue(original!=null,"Missing entity for "+id);
            var saved=original.saveWithoutMetadata(level.registryAccess());
            for(int scenario=0;scenario<6;scenario++){
                var input=scenario==0?new net.minecraft.nbt.CompoundTag():saved.copy();
                if(scenario>=2)damage(input,scenario);
                var restored=original.getType().create(pos,state);
                restored.setLevel(level);
                restored.loadWithComponents(input,level.registryAccess());
                var output=restored.saveWithoutMetadata(level.registryAccess());
                h.assertTrue(finite(output),"Invalid reading for "+id+" case "+scenario);
                checked++;
            }
            level.setBlock(pos,net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),18);
        }
        h.assertTrue(checked>0,"No machines checked");
        System.out.println("Block entity recovery cases "+checked);
        h.succeed();
    }

    private static boolean finite(net.minecraft.nbt.Tag value) {
        if(value instanceof net.minecraft.nbt.NumericTag n)return Double.isFinite(n.getAsDouble());
        if(value instanceof net.minecraft.nbt.CompoundTag tag)
            for(String key:tag.getAllKeys())if(!finite(tag.get(key)))return false;
        if(value instanceof net.minecraft.nbt.ListTag list)
            for(var child:list)if(!finite(child))return false;
        return true;
    }

    private static void damage(net.minecraft.nbt.CompoundTag tag,int scenario){
        for(String key:java.util.List.copyOf(tag.getAllKeys())){
            var value=tag.get(key);
            if(value instanceof net.minecraft.nbt.CompoundTag child)damage(child,scenario);
            if(value instanceof net.minecraft.nbt.DoubleTag)
                tag.putDouble(key,switch(scenario){case 2->-1;case 3->Double.POSITIVE_INFINITY;case 4->Double.NaN;default->0;});
            if(value instanceof net.minecraft.nbt.FloatTag)
                tag.putFloat(key,switch(scenario){case 2->-1;case 3->Float.POSITIVE_INFINITY;case 4->Float.NaN;default->0;});
            if(value instanceof net.minecraft.nbt.LongTag)
                tag.putLong(key,switch(scenario){case 2->-1;case 3->Long.MAX_VALUE;case 4->Long.MIN_VALUE;default->0;});
            if(value instanceof net.minecraft.nbt.IntTag)
                tag.putInt(key,switch(scenario){case 2->-1;case 3->Integer.MAX_VALUE;case 4->Integer.MIN_VALUE;default->0;});
            if(value instanceof net.minecraft.nbt.StringTag && scenario==5)tag.putString(key,"old_unknown");
        }
    }

    @GameTest(template="lab")
    public static void sixteenMonitorsKeepChangesAndRefreshQuietReadings(GameTestHelper h){
        int packets=0,bytes=0;
        var users=new java.util.ArrayList<LabTestPlayer>();
        try{
            for(int i=0;i<16;i++)users.add(new LabTestPlayer(h.getLevel()));
            for(int s=0;s<60;s++){
                for(var user:users){
                    user.tickCount=2000+s*20-user.getId();
                    new Vitals(12,0,.1,0,0,s>=25).publish(user);
                    if(s==25)h.assertTrue(user.vitalTraffic()[0]==4,"Fan transition delayed");
                }
            }
            for(var user:users){
                var counts=user.vitalTraffic();
                h.assertTrue(counts[0]==7 && counts[1]==238,"First sample, refresh and fan event");
                packets+=counts[0];
                bytes+=counts[1];
            }
        }finally{users.forEach(LabTestPlayer::close);}
        System.out.printf("Vitals 16 players 60 samples each: %d packets %d payload bytes%n",packets,bytes);
        h.succeed();
    }
}
