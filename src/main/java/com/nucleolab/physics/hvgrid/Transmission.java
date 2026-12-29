package com.nucleolab.physics.hvgrid;

/**
 * Balanced, resistive equivalent at power factor one. All game scaling is explicit:
 * one FE is one model kJ, one loaded tick represents one model second.
 * The long feeder uses total route length and aggregate current, a conservative
 * end-load approximation if some consumers are tapped off along the way.
 */
public final class Transmission {
    private Transmission() {}
    public static final int PERIOD=10, RATING=1024, BATCH=PERIOD*RATING;
    public static final int HIGH=10_000, LOW=400, MIN_SPAN=32, MAX_SPAN=48;
    public static final int MAX_RISE=12, MAX_TOWERS=16;
    public static final double OHMS_PER_METRE=.005, STAGE=.995;

    public record Reading(int volts,double amps,double lossWatts,double efficiency) {
        public double percentLost(){return (1-efficiency)*100;}
    }
    public record Batch(int spent,int delivered,Reading meter) {
        public int lost(){return spent-delivered;}
    }
    private static double positive(double value){
        if(!Double.isFinite(value)||value<0)throw new IllegalArgumentException("Invalid line parameter");
        return value;
    }
    /** A short-span parabola, with an exaggerated classroom sag. */
    public static double sag(double horizontal){
        positive(horizontal);
        return horizontal*horizontal/960.0;
    }
    public static double height(double start,double end,double horizontal,double t){
        if(!Double.isFinite(start)||!Double.isFinite(end)||!Double.isFinite(t)||t<0||t>1)
            throw new IllegalArgumentException("Coordinate outside span");
        return start+(end-start)*t-4*sag(horizontal)*t*(1-t);
    }
    public static double length(double horizontal,double rise){
        if(!Double.isFinite(rise))throw new IllegalArgumentException("Invalid rise");
        double length=0,prev=0;
        for(int i=1;i<=64;i++){
            double y=height(0,rise,horizontal,i/64.0);
            length+=Math.hypot(horizontal/64,y-prev);prev=y;
        }
        return length;
    }
    public static double resistiveLoss(double watts,double ohms,double volts){
        if(positive(volts)==0)throw new IllegalArgumentException("Zero voltage");
        double current=positive(watts)/volts;
        return current*current*positive(ohms);
    }
    public static Reading read(int sent,double metres,boolean high) {
        if(sent<0||sent>BATCH || positive(metres)>MAX_TOWERS*(MAX_SPAN+MAX_RISE))
            throw new IllegalArgumentException("Line outside rating");
        int volts=high?HIGH:LOW;
        double input=sent*1000.0/PERIOD;
        double atLine=input*(high?STAGE:1);
        double copper=resistiveLoss(atLine,metres*OHMS_PER_METRE,volts);
        double output=Math.max(0,atLine-copper)*(high?STAGE:1);
        return new Reading(volts,atLine/volts,copper,input==0?1:output/input);
    }
    private static int output(int sent,double metres,boolean high){
        return (int)Math.floor(sent*read(sent,metres,high).efficiency());
    }
    /**
     * Stop below maximum-power collapse. Round only once for the whole circuit.
     * Send the minimum integral batch for the demand, even on a saturated bus.
     */
    public static Batch dispatch(int available,int demand,double metres,boolean high){
        int volts=high?HIGH:LOW;
        double r=positive(metres)*OHMS_PER_METRE;
        int limit=r==0?BATCH:(int)(.45*volts*volts*PERIOD/(1000*r));
        int hi=Math.min(Math.min(Math.max(available,0),BATCH),limit);
        int target=Math.min(Math.max(demand,0),output(hi,metres,high));
        int lo=0;
        while(lo<hi){
            int mid=(lo+hi)>>>1;
            if(output(mid,metres,high)<target)lo=mid+1;
            else hi=mid;
        }
        return new Batch(lo,target,read(lo,metres,high));
    }

    /** Return the fair share for this tap; the caller carries unused FE forward. */
    public static int[] divide(int supply,int[] demand,int first){
        int[] paid=new int[demand.length];
        int remaining=Math.max(0,supply);
        for(int round=0;remaining>0 && round<=demand.length;round++){
            int open=0;
            for(int i=0;i<paid.length;i++)if(demand[i]>paid[i])open++;
            if(open==0)break;
            int share=Math.ceilDiv(remaining,open);
            for(int i=0;i<paid.length&&remaining>0;i++){
                int k=Math.floorMod(first+i,paid.length);
                if(demand[k]<=paid[k])continue;
                int n=Math.min(Math.min(share,demand[k]-paid[k]),remaining);
                paid[k]+=n;remaining-=n;
            }
        }
        return paid;
    }
}
