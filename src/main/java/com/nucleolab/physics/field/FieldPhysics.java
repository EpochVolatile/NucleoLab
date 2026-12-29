package com.nucleolab.physics.field;

import static com.nucleolab.physics.Quantities.requireFinite;

/** Reference machine parameters and dimensionless teaching models. No process setpoints. */
public final class FieldPhysics {
    private FieldPhysics() {}
    public record Ring(double gev,double circumference,int cells,int bends,double horizontalPm) {
        public Ring {
            requireFinite(gev, circumference, horizontalPm);
            if (gev <= 0 || circumference <= 0 || cells <= 0 || bends <= 0 || horizontalPm <= 0)
                throw new IllegalArgumentException("Ring parameters");
        }
        public double brightnessIndex(double wavelengthPm){
            return coherentIndex(wavelengthPm)/horizontalPm;
        }
        public double radius(){return circumference/(2*Math.PI);}
        // Equal current and vertical optics. Only the horizontal coherence penalty is varied.
        public double coherentIndex(double wavelengthPm){
            if (!(wavelengthPm > 0) || !Double.isFinite(wavelengthPm)) throw new IllegalArgumentException("Wavelength");
            double diffraction=wavelengthPm/(4*Math.PI);
            return diffraction/(diffraction+horizontalPm);
        }
    }
    public static final Ring HEPS=new Ring(6,1360.4,48,7,58);
    public static final Ring SSRF=new Ring(3.5,432,20,2,3900);
    public enum Layer {
        ROCK(0,0,0), URANIUM(82,320,0), MONAZITE(64,0,250), FLUORITE(49,0,0),
        ZIRCON(72,0,0), BORAX(95,0,0), GALENA(53,0,0), COAL(32,0,0),
        WATER(88,0,0), OKLO(100,990,0), LITHIUM(66,0,0);
        public final int response,bi,tl;
        Layer(int response,int bi,int tl){this.response=response;this.bi=bi;this.tl=tl;}
    }
    public record Spectrum(double bi,double tl,double x,double y,double z){
        public static final Spectrum BACKGROUND=new Spectrum(2,1,0,0,0);
        public Spectrum add(Layer layer,int dx,int dy,int dz){
            double w=1./(1+(double)dx*dx+(double)dy*dy+(double)dz*dz);
            double slope=2*(layer.bi+layer.tl)*w*w;
            return new Spectrum(bi+w*layer.bi,tl+w*layer.tl,x+dx*slope,y+dy*slope,z+dz*slope);
        }
        public String bearing(){
            double m=Math.max(Math.abs(x),Math.max(Math.abs(y),Math.abs(z)));
            if(m<.01)return "·";
            if(m==Math.abs(y))return y>0?"↑ Y":"↓ Y";
            if(m==Math.abs(x))return x>0?"+X E":"−X W";
            return z>0?"+Z S":"−Z N";
        }
    }
    public record Separation(int zirconium,int hafnium){}
    public static Separation separate(int batches){
        if(batches<0)throw new IllegalArgumentException();
        return new Separation(Math.multiplyExact(3,batches),batches);
    }
    public static double insertion(double fraction,boolean hafnium){
        requireFinite(fraction);
        fraction = Math.clamp(fraction, 0, 1);
        return hafnium?fraction+.24*fraction*(1-fraction):fraction;
    }
    public static double exposure(double before,double increment,boolean clad){
        requireFinite(before, increment);
        return com.nucleolab.physics.Quantities.nonnegative(Math.max(0,before) + Math.max(0,increment)*(clad?.55:1));
    }
    public enum Product { RARE_EARTH, GERMANIUM, URANIUM, GOLD, GANGUE }
    // Cumulative game yields shared by the sorter and the in-game recipe viewer.
    private static final int[] SORT_END={10,13,21,25,100};
    public static int pgnaPercent(int lane,boolean tailings){
        int factor=tailings?2:1;
        return Math.min(100,SORT_END[lane]*factor)-(lane==0?0:SORT_END[lane-1]*factor);
    }
    public static Product pgna(double roll,boolean tailings){
        if(!(roll>=0 && roll<1))throw new IllegalArgumentException();
        double r=roll/(tailings?2:1);
        for(int i=0;i<SORT_END.length;i++)if(r<SORT_END[i]/100.)return Product.values()[i];
        throw new IllegalStateException();
    }
    public static double selection(double relativeDose){
        requireFinite(relativeDose);
        return .65*Math.max(0,1-Math.pow((relativeDose-1)/.75,2));
    }
    public static double transmission(boolean neutron,double lead,double water){
        requireFinite(lead, water);
        if (lead < 0 || water < 0) throw new IllegalArgumentException("Shield thickness");
        return Math.exp(-((neutron?.08:2.4)*lead+(neutron?1.8:.09)*water));
    }
    public static double breedingRatio(double coverage){
        requireFinite(coverage);
        return 1.14*Math.clamp(coverage,0,1);
    }
    public static final int FUSION_FE=800_000, PULSE_FE=8000;
    public static double hydrogenEfficiency(double kelvin){
        requireFinite(kelvin);
        return kelvin<950?0:.52*(1-300/kelvin);
    }
    public static double leakage(boolean canister,int buffer,int rock){
        if (buffer < 0 || rock < 0) throw new IllegalArgumentException("Shield layers");
        return Math.exp(-(canister?4:0)-.75*buffer-1.2*rock);
    }
    public static boolean contained(int y,int buffer,int rock,boolean monitored){
        return y<=-20 && monitored && buffer==9 && rock==9 && leakage(true,buffer,rock)<1e-6;
    }
}
