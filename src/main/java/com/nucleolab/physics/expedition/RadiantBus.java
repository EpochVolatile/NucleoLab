package com.nucleolab.physics.expedition;

import com.nucleolab.physics.radiation.DoseBreakdown;

/** Gray-body exchange with a uniform effective sink. No convective term.
 *  Temperatures, efficiency, game energy scale and vehicle responses are teaching settings. */
public final class RadiantBus {
    private RadiantBus(){}
    public static final double SIGMA=5.670374419e-8;
    public static final double EMISSIVITY=.88, LIMIT_K=450, EFFICIENCY=.25;
    public static final int RATED_WE=10_000, FACES=40, INTERVAL=10, ROD_FE=240_000;
    public static final int DRILL_FE=480, DRILL_TICKS=40, AIR_TICKS=48, BOOST_FE=45, LINK_FE=40;
    public enum Site {
        EARTH(290), HOT(395), DARK(55);
        public final int sink;
        Site(int kelvin){sink=kelvin;}
    }

    /** Signed net watts. Each unobstructed side contributes one effective square metre. */
    public static double exchange(double kelvin,double sink,double area,double emissivity){
        if(!Double.isFinite(kelvin+sink+area+emissivity)||kelvin<0||sink<0||area<0
                ||kelvin>1e6||sink>1e6||area>1e9||emissivity<0||emissivity>1)
            throw new IllegalArgumentException("Thermal boundary");
        return SIGMA*emissivity*area*(kelvin-sink)*(kelvin+sink)*(kelvin*kelvin+sink*sink);
    }
    public record Flow(int fe,int watts,double temperature,double rejected){}
    /** Steady operating point over a half-second dispatch, rounded down before billing.
     * Full power maps to 20 game FE/tick. Throttle for a full drawer or a blocked view. */
    public static Flow settle(Site site,int sides,int fuel,int headroom) {
        if(sides<0||sides>FACES||fuel<0||headroom<0)throw new IllegalArgumentException("Outpost budget");
        double sink=site.sink;
        double cooling=exchange(LIMIT_K,sink,sides,EMISSIVITY);
        double watts=Math.min(RATED_WE,cooling*EFFICIENCY/(1-EFFICIENCY));
        int fe=Math.min(Math.min(fuel,headroom),(int)(watts*INTERVAL/500));
        if(fe==0)return new Flow(0,0,sink,0);
        int delivered=fe*500/INTERVAL;
        double waste=delivered*(1-EFFICIENCY)/EFFICIENCY;
        double radiator=StrictMath.sqrt(StrictMath.sqrt(waste/(SIGMA*EMISSIVITY*sides)+sink*sink*sink*sink));
        return new Flow(fe,delivered,radiator,waste);
    }

    public static DoseBreakdown shell(DoseBreakdown rate) {
        // A multilayer vehicle kit. Values are game multipliers, not material attenuation data.
        return new DoseBreakdown(.05*rate.alpha(),.18*rate.beta(),.48*rate.gamma(),.65*rate.neutron());
    }
    public static int coolingLoad(Site site,boolean insulated){
        return site==Site.HOT&&!insulated?6:0;
    }
    public static int demand(int base) {
        if(base<0)throw new IllegalArgumentException("Negative load");
        return base-base/4;
    }

    public record Flight(double lift,double forward,float turn) {}
    /** A short assisted traverse over a gap. Not an aerospace thrust model. */
    public static Flight glide(int spent,int steering){
        if(spent<0||spent>=AIR_TICKS||Math.abs((long)steering)>1)throw new IllegalArgumentException("Flight control");
        return new Flight(spent<8?.21:0,.34,-3.8f*steering);
    }
}
