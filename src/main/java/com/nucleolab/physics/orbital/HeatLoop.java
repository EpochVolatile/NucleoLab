package com.nucleolab.physics.orbital;

import com.nucleolab.physics.expedition.RadiantBus;
import com.nucleolab.physics.climate.Dispatch;

/** Station secondary bus. W, J, K and seconds. A 1 MWth design exercise,
 * not a rating of flown hardware. Electrical work in the lab returns as heat.
 * Only stored energy and escaping ion kinetic energy bypass the radiator. */
public final class HeatLoop {
    private HeatLoop(){}
    public static final int PANELS=448, FACES=2*PANELS;
    public static final int WE_PER_FE_T=500, THERMAL_W=1_000_000;
    public static final int CAPACITY=(int)(THERMAL_W*RadiantBus.EFFICIENCY/WE_PER_FE_T);
    public static final int HOTEL_FE=24;
    public static final int JET_FE=Math.ceilDiv(StationKeeping.ENGINES*StationKeeping.WATTS,WE_PER_FE_T);
    public static final double C_J_K=36000, TRIP_K=RadiantBus.LIMIT_K, RESET_K=420;
    public enum Site {
        AIR(290,9), ORBIT(235,0), DEEP(55,0);
        public final int sink, film;
        Site(int sink,int film){this.sink=sink;this.film=film;}
    }
    public record Loss(double radiationW,double convectionW){
        public double total(){return radiationW+convectionW;}
    }
    public static Loss cooling(Site site,double kelvin,int faces){
        if(faces<0||faces>FACES)throw new IllegalArgumentException("Panel count");
        return new Loss(RadiantBus.exchange(kelvin,site.sink,faces,RadiantBus.EMISSIVITY),
                site.film*faces*(kelvin-site.sink));
    }
    /** Standby sleep tolerance only. The integrator itself never rounds a heat exchange. */
    public static boolean equilibrated(Site site,double kelvin){
        return Math.abs(kelvin-site.sink)<.001;
    }
    public record Flow(int stored,int fuelUsed,int load,boolean powered,double thermalW,double generatedW,
                       double heatW,Loss sink,double nextK){
        public boolean hot(){return nextK>=TRIP_K;}
    }
    /** A failed bid commits no part of a science tick. Reserve supplies the
     * shortfall first. A throttled reactor cannot export unmetered work. */
    public static Flow step(Site site,double kelvin,int faces,int stored,int fuel,
                            boolean online,boolean thrust,int labFE){
        if(stored<0 || stored>Dispatch.STORAGE || fuel<0 || labFE<0 || labFE>CAPACITY ||
                !Double.isFinite(kelvin) || kelvin<0 || kelvin>1200 || !online && (thrust || labFE>0))
            throw new IllegalArgumentException("Secondary circuit");
        int load=online?HOTEL_FE+labFE+(thrust?JET_FE:0):0;
        int make=online?Math.min(Math.min(CAPACITY,fuel),Dispatch.STORAGE-stored+load):0;
        boolean supplied=online && make+stored>=load;
        if(!supplied){load=0;make=0;}
        double electrical=make*WE_PER_FE_T;
        double nuclear=electrical/RadiantBus.EFFICIENCY;
        double heat=nuclear-electrical+load*WE_PER_FE_T-(supplied && thrust?StationKeeping.beamWatts():0);
        Loss loss=cooling(site,kelvin,faces);
        double next=kelvin+(heat-loss.total())/(StationKeeping.TICKS*C_J_K);
        return new Flow(stored+make-load,make,load,supplied,nuclear,electrical,heat,loss,next);
    }
}
