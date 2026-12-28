package com.nucleolab.physics.precision;

/** SI geometry with wavelength in angstroms. Detector radii and form factors
 * are teaching examples. The age model assumes a closed, single-decay system. */
public final class SpecimenReadings {
    private SpecimenReadings() {}
    public static double q(double lambda,double distance,double radius) {
        if(!(lambda>0 && distance>0 && radius>=0))return 0;
        return 4*Math.PI*Math.sin(Math.atan2(radius,distance)/2)/lambda;
    }
    public static double[] scattering(int sample,double lambda,int distance) {
        double[] result=new double[24];
        if(distance<=0)return result;
        for(int i=0;i<24;i++) {
            double q=q(lambda,distance,.035+.46*i/23);
            result[i]=switch(sample) {
                case 0 -> Math.exp(-Math.pow(42*q,2)/3);
                case 1 -> .18+.77*Math.exp(-Math.pow((q-.052)/.012,2));
                default -> .08+.87*Math.exp(-Math.pow((q-.019)/.005,2));
            };
        }
        return result;
    }
    public static int ageYears(double halfLife,double fraction) {
        if(!(halfLife>0 && fraction>0 && fraction<=1))throw new IllegalArgumentException("Decay sample");
        return (int)Math.round(-halfLife*Math.log(fraction)/Math.log(2));
    }
    public static int pulseDamage(double temperatureC, double flux) {
        return (int)Math.clamp(Math.round(1+Math.pow(Math.max(0,temperatureC-400)/400,2)+flux/4),1,100);
    }
}
