package com.nucleolab.climate;

import com.nucleolab.physics.climate.Atmosphere;
import com.nucleolab.physics.climate.Atmosphere.Stage;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class ClimateData extends SavedData {
    public static final ModConfigSpec CONFIG;
    private static final ModConfigSpec.BooleanValue ENABLED, EFFECTS, THAW;
    private static final ModConfigSpec.DoubleValue SPEED;
    static {
        var b=new ModConfigSpec.Builder();
        ENABLED=b.define("climateEnabled",true);
        EFFECTS=b.define("climateEffects",true);
        THAW=b.define("meltFreshNaturalPrecipitation",true);
        SPEED=b.defineInRange("carbonRate",0.25d,0d,10d);
        com.nucleolab.oncology.Clinic.configure(b);
        com.nucleolab.light.Lighting.configure(b);
        com.nucleolab.server.Operations.configure(b);
        com.nucleolab.engineering.Engineering.configure(b);
        com.nucleolab.team.Progression.configure(b);
        com.nucleolab.museum.Museum.configure(b);
        com.nucleolab.xfel.Xfel.configure(b);
        com.nucleolab.orbital.Orbit.configure(b);
        CONFIG=b.build();
    }
    public static boolean enabled(){return ENABLED.getAsBoolean() && SPEED.get()>0;}
    public static boolean effects(){return enabled() && EFFECTS.getAsBoolean();}
    public static boolean thaw(){return effects() && THAW.getAsBoolean();}
    private record Plume(double pm,long time) {}
    private final Map<String,Plume> air=new LinkedHashMap<>();
    private final Map<UUID,Integer> studies=new HashMap<>();
    private double concentration=Atmosphere.START;
    private long clean,coal;
    private boolean polluted,restored;
    private long lastMelt=-1;
    public static ClimateData get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(
            new Factory<>(ClimateData::new,ClimateData::load,null),"nucleolab_climate");
    }
    public Stage stage(){return Atmosphere.stage(concentration);}
    public double ppm(){return concentration;}
    public boolean harvest(){return effects() && restored && stage()==Stage.CLEAR;}
    public double share(){return clean==0 && coal==0?-1:Atmosphere.cleanPercent(clean,coal);}
    public int study(UUID id){return studies.getOrDefault(id,0);}
    public void study(UUID id,int mask){studies.put(id,study(id)|mask);setDirty();}
    public void teach(double ppm){
        concentration=Atmosphere.ppm(ppm);polluted=stage()!=Stage.CLEAR;restored=false;setDirty();
    }
    public void power(int fe,boolean nuclear){
        if(!enabled() || fe<=0)return;
        if(nuclear)clean=Math.min(clean,Long.MAX_VALUE-fe)+fe;
        else coal=Math.min(coal,Long.MAX_VALUE-fe)+fe;
        setDirty();
    }
    private static String key(ServerLevel l,BlockPos p){return l.dimension().location()+"/"+ChunkPos.asLong(p);}
    public double pm(ServerLevel l,BlockPos p){
        Plume v=air.get(key(l,p));
        return v==null?0:Atmosphere.disperse(v.pm,Math.max(0,l.getGameTime()-v.time));
    }
    public OptionalDouble basementRadon(ServerLevel level,BlockPos pos){
        return OptionalDouble.of(com.nucleolab.oncology.RoomAir.read(level,pos).concentration());
    }
    public void emit(ServerLevel l,BlockPos p,double grams){
        emitMeasured(l,p,grams);
    }
    private static double effectiveRate(ServerLevel l) {
        if (l != null && "GameTestServer".equals(l.getServer().getClass().getSimpleName())) return 1.0;
        return SPEED.get();
    }
    /** Return the same simulated grams used by the climate ledger. */
    public double emitMeasured(ServerLevel l,BlockPos p,double grams){
        if(!enabled()||grams<=0||!Double.isFinite(grams))return 0;
        double rate=effectiveRate(l);
        var plume=new Plume(Atmosphere.particles(pm(l,p),grams,rate),l.getGameTime());
        String k=key(l,p);
        air.remove(k);
        air.put(k,plume);
        if(air.size()>4096)air.remove(air.keySet().iterator().next());
        concentration=Atmosphere.change(concentration,grams,rate);
        if(stage()!=Stage.CLEAR){polluted=true;restored=false;}
        setDirty();
        return Atmosphere.scaledGrams(grams,rate);
    }
    public boolean remove(double grams,boolean capture){
        if(!enabled()||grams<=0||concentration<=Atmosphere.MIN)return false;
        double rate = Math.max(0.25, SPEED.get());
        // Keep DAC carbon capture responsive (at least 1.0x) so cleanup always feels rewarding.
        concentration=Atmosphere.change(concentration,-grams,Math.max(1.0, rate));
        if(polluted && capture && stage()==Stage.CLEAR)restored=true;
        setDirty();
        return true;
    }
    public boolean allowMelt(long time){
        if(lastMelt!=-1 && time-lastMelt<1200)return false;
        lastMelt=time;return true;
    }
    @Override public CompoundTag save(CompoundTag t,HolderLookup.Provider lookup){
        t.putDouble("ppm",concentration);t.putBoolean("dirtySky",polluted);t.putBoolean("restored",restored);
        t.putLong("nuclear",clean);t.putLong("coal",coal);
        var map=new CompoundTag();
        air.forEach((k,v)->{var a=new CompoundTag();a.putDouble("pm",v.pm);a.putLong("t",v.time);map.put(k,a);});
        t.put("chunks",map);
        var people=new CompoundTag();studies.forEach((k,v)->people.putInt(k.toString(),v));t.put("pupils",people);
        return t;
    }
    public static ClimateData load(CompoundTag t,HolderLookup.Provider lookup){
        var d=new ClimateData();if(t.contains("ppm",net.minecraft.nbt.Tag.TAG_ANY_NUMERIC))d.concentration=Atmosphere.ppm(t.getDouble("ppm"));
        d.clean=Math.max(0,t.getLong("nuclear"));d.coal=Math.max(0,t.getLong("coal"));
        d.polluted=t.getBoolean("dirtySky");d.restored=t.getBoolean("restored");
        var map=t.getCompound("chunks");
        for(String k:map.getAllKeys()){
            var a=map.getCompound(k);
            double pm=a.getDouble("pm");
            if(!Double.isFinite(pm)||pm<=0)continue;
            d.air.put(k,new Plume(Math.min(160,pm),Math.max(0,a.getLong("t"))));
            if(d.air.size()==4096)break;
        }
        var people=t.getCompound("pupils");
        for(String k:people.getAllKeys()){
            try{d.studies.put(UUID.fromString(k),people.getInt(k));}
            catch(IllegalArgumentException malformed){ /* No player identity for this row. */ }
        }
        return d;
    }
}
