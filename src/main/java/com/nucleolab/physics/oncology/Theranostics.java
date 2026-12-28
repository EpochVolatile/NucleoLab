package com.nucleolab.physics.oncology;

import static com.nucleolab.physics.Quantities.requireFinite;

import com.nucleolab.physics.accelerator.RadiotherapySimulator.*;
import com.nucleolab.physics.oncology.Exposure.Lesion;

/** Biokinetics are examples for one compartment, not prescriptions. */
public final class Theranostics {
    private Theranostics() {}
    public enum Isotope {
        F18(109.77,120), TC99M(6.0072*60,360), I131(8.0252*1440,120*60),
        LU177(6.647*1440,72*60), AC225(9.92*1440,96*60);
        public final double minutes, biologicalExample;
        Isotope(double minutes,double example){ this.minutes=minutes; biologicalExample=example; }
        public double effective(double biologicalMinutes) {
            if(!(biologicalMinutes>0))throw new IllegalArgumentException("biological half-life");
            return biologicalMinutes < minutes ? biologicalMinutes/(1+biologicalMinutes/minutes)
                    : minutes/(1+minutes/biologicalMinutes);
        }
        public double retained(double minutesAfterUptake) {
            requireFinite(minutesAfterUptake);
            return Math.pow(.5,Math.max(0,minutesAfterUptake)/effective(biologicalExample));
        }
        public static double vial(double mbq,double physicalMinutes,long ticks) {
            if(!(physicalMinutes>0 && mbq>0) || !Double.isFinite(physicalMinutes) || !Double.isFinite(mbq))return 0;
            return mbq*Math.pow(.5,Math.max(0,ticks)/(1200.0*physicalMinutes));
        }
    }
    public enum Route {
        I131, LU177, AC225, PROTON, CARBON, BNCT, FLASH;
        public boolean indicated(Lesion lesion) {
            return switch(this) {
                case I131 -> lesion==Lesion.THYROID;
                case LU177, AC225 -> lesion==Lesion.METASTATIC;
                case PROTON, CARBON -> lesion==Lesion.SOLID;
                case BNCT -> lesion==Lesion.GLIOMA;
                case FLASH -> lesion!=Lesion.NONE;
            };
        }
    }
    public record Response(double target, double normal, boolean qualified) {
        public boolean clears(int stage) { return qualified && stage>=1 && stage<=3 && target>=.55+.1*stage; }
    }
    public static Response uptake(Isotope nuclide,double relativeActivity) {
        requireFinite(relativeActivity);
        double rbe=nuclide==Isotope.AC225 ? 3 : 1;
        double strength=Math.clamp(relativeActivity,0,1)*nuclide.retained(60);
        return new Response(strength*rbe,.12*strength,nuclide==Isotope.I131 || nuclide==Isotope.LU177 || nuclide==Isotope.AC225);
    }
    public static BraggResult bragg(BraggInput input) {
        return BeamModels.evaluateBraggPeak(input);
    }
    public static Response beam(BraggResult curve, int depth) {
        return new Response(curve.tumorPeakDosePct()/100,curve.entranceDosePct()/100,
                curve.planOptimal() && Math.abs(curve.peakDepthCm()-depth)<=1.8);
    }
    public static Response capture(boolean infused, boolean epithermal, double thermalFraction) {
        requireFinite(thermalFraction);
        // Epithermal incident field slows to thermal energies at depth. Capture follows local fluence.
        var result=BeamModels.evaluateBnct(new BnctInput(epithermal,infused,
                infused ? 42*Math.clamp(thermalFraction,0,1) : 0));
        return new Response(result.tumorCellDoseGyEq()/52,result.healthyTissueDoseGyEq()/52,result.bnctQualified());
    }
    public static Response pulse(double gy,double milliseconds) {
        requireFinite(gy, milliseconds);
        if (gy <= 0 || milliseconds <= 0) return new Response(0,0,false);
        boolean fast=gy>.04*milliseconds && milliseconds<=100;
        return new Response(gy/10,gy/10*(fast?.3:.75),fast);
    }
    public static double contrast(double white,double fluid) {
        requireFinite(white, fluid);
        double scale = Math.max(Math.abs(white),Math.abs(fluid));
        if (scale == 0) return 0;
        double a = Math.abs(white)/scale, b = Math.abs(fluid)/scale;
        return Math.abs(a-b)/(a+b);
    }
    /** Illustrative activity concentration relative to an assumed uniform body distribution. */
    public static double suv(double contrast,int stage) {
        requireFinite(contrast);
        double referencePerGram=.005;
        double roiPerGram=referencePerGram*(1+stage)*Math.sqrt(Math.max(0,contrast));
        return roiPerGram/referencePerGram;
    }
}
