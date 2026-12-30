package com.nucleolab.physics.xfel;

import com.nucleolab.physics.Quantities;
import static java.lang.Math.*;

/**
 * On-axis fundamental of a planar undulator. Electron energy is TOTAL in GeV.
 * The hard-line example uses 16 mm periods, 4 m magnetic segments and 2 K RF.
 * The 1-D envelope, cryoplant ramp and acceptance bands are teaching parameters.
 */
public final class FreeElectronLaser {
    private FreeElectronLaser(){}
    public static final int MODULES=75, SEGMENTS=12, COLD_TICKS=60;
    public static final double PERIOD_MM=16, SEGMENT_M=4, LENGTH_M=SEGMENTS*SEGMENT_M;
    public static final double REST_GEV=.00051099895, HC_KEV_PM=1239.841984332;
    private static final double JOULES_PER_KEV=1.602176634e-16;
    private static final double GAUSSIAN=sqrt(PI/(4*log(2)));
    private static final int[] DURATIONS={10,15,20,25,30,35,40,50,60,80};
    public static int nextDuration(int fs,int step){
        int i=java.util.Arrays.binarySearch(DURATIONS,fs);
        return DURATIONS[floorMod((i<0?4:i)+step,DURATIONS.length)];
    }

    public enum Sample {
        TARGET(12,15,35,190,30), CLADDING(18,22,50,140,40), TAPE(10,12,25,225,15);
        public final int minKeV,maxKeV,maxFs,tune,fs;
        Sample(int minKeV,int maxKeV,int maxFs,int tune,int fs){
            this.minKeV=minKeV;this.maxKeV=maxKeV;this.maxFs=maxFs;this.tune=tune;this.fs=fs;
        }
        public boolean inBand(Spectrum b){return b.keV>=minKeV && b.keV<=maxKeV;}
        public boolean resolved(Spectrum b){return b.fs<=maxFs;}
        public boolean accepts(Spectrum b){return b.saturated() && inBand(b) && resolved(b);}
    }

    public static double kelvin(int coldTicks){return 2+2.2*(1-clamp(coldTicks,0,COLD_TICKS)/(double)COLD_TICKS);}
    /** The representative hall compresses 75 RF modules into three strings of eight cavities. Input injector is 100 MeV. */
    public static double linacGeV(int installed,double bathK){
        Quantities.requireFinite(bathK);
        if(installed<0 || installed>MODULES || bathK<=0)throw new IllegalArgumentException("RF station");
        // Deliberately inhibit RF outside the demonstration cryoplant's ready range.
        return bathK>2.05?0:.1+7.9*installed/MODULES;
    }
    public static double resonancePm(double GeV,double periodMm,double k){
        Quantities.requireFinite(GeV,periodMm,k);
        if(GeV<.001 || GeV>1e4 || periodMm<=0 || periodMm>1e4 || k<0 || k>100)
            throw new IllegalArgumentException("Undulator");
        double gamma=GeV/REST_GEV;
        return periodMm*1e9*(1+.5*k*k)/(2*gamma*gamma);
    }
    /** Gaussian transverse phase space, RMS source and angular sizes. Top-hat spectrum.
     * Returns peak photons / s / mm² / mrad² in 0.1 percent relative bandwidth. */
    public static double peakBrightness(double photons,double fs,double sizeUm,double divergenceUrad,double bandwidth){
        Quantities.requireFinite(photons,fs,sizeUm,divergenceUrad,bandwidth);
        if(photons<0 || fs<=0 || sizeUm<=0 || divergenceUrad<=0 || bandwidth<=0)
            throw new IllegalArgumentException("Pulse parameters");
        double phase=2*PI*sizeUm*1e-3*divergenceUrad*1e-3;
        return Quantities.nonnegative(photons*min(1,.001/bandwidth)/(GAUSSIAN*fs*1e-15*phase*phase));
    }
    public record Spectrum(double GeV,double k,int fs,double pm,double keV,double rho,
                           double gainM,double saturationGW,double peakGW,double photons,double brightness) {
        public double fraction(){return saturationGW>0?peakGW/saturationGW:0;}
        public boolean saturated(){return fraction()>=.95;}
        public double powerAt(double m){return envelope(m,gainM,saturationGW);}
    }
    // Startup from shot noise, followed by gain depletion. 95% at twenty power gain lengths.
    public static double envelope(double m,double gainM,double limitGW){
        Quantities.requireFinite(m,gainM,limitGW);
        if(m<0 || gainM<=0 || limitGW<0)throw new IllegalArgumentException("Gain parameters");
        return limitGW/(1+exp(20-m/gainM)/19);
    }
    public static Spectrum predict(int hundredths,int pulseFs){
        return spectrum(linacGeV(MODULES,2),hundredths*.01,pulseFs,1500,LENGTH_M);
    }
    public static Spectrum spectrum(double GeV,double k,int fs,double peakAmps,double lengthM){
        Quantities.requireFinite(GeV,k,peakAmps,lengthM);
        if(GeV<1 || GeV>15 || k<=0 || k>4 || fs<=0 || fs>1000 || peakAmps<=0 || peakAmps>1e5 || lengthM<0)
            throw new IllegalArgumentException("Outside model range");
        double pm=resonancePm(GeV,PERIOD_MM,k), keV=HC_KEV_PM/pm;
        // Fixed beam size. Effective 1-D Pierce scaling, omitting the planar Bessel correction.
        double rho=.00046*(8/GeV)*cbrt((peakAmps/1500)*pow(k/1.6,2));
        double gain=1.23*PERIOD_MM*.001/(4*PI*sqrt(3)*rho);
        double sat=(GeV-REST_GEV)*peakAmps*rho;
        double peak=envelope(lengthM,gain,sat);
        double photons=peak*1e9*fs*1e-15*GAUSSIAN/(keV*JOULES_PER_KEV);
        return new Spectrum(GeV,k,fs,pm,keV,rho,gain,sat,peak,photons,peakBrightness(photons,fs,26,2,2*rho));
    }

    /** Negative delays sample the reference. A damped mode shifts the peaks after the pump. */
    public static double displacement(Sample material,double delayFs,int pulseFs){
        Quantities.requireFinite(delayFs);
        if(pulseFs<1 || pulseFs>1000)throw new IllegalArgumentException("Duration");
        if(delayFs<=0)return 0;
        double period=switch(material){case TARGET->155;case CLADDING->215;case TAPE->105;};
        double omega=2*PI/period;
        return exp(-delayFs/(3*period)-pow(pulseFs*omega,2)/(16*log(2)))*sin(delayFs*omega);
    }
}
