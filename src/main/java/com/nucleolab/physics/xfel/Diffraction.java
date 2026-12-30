package com.nucleolab.physics.xfel;

import java.util.*;
import static java.lang.Math.*;
import com.nucleolab.physics.xfel.FreeElectronLaser.Sample;

/** A schematic two-dimensional scatterer, in reduced coordinates.
 * The reciprocal plane is calculated from each delayed configuration.
 * This is a forward model, not a reconstruction from measured data. */
public final class Diffraction {
    private Diffraction(){}
    public static final int FRAMES=35;
    public static int delay(int frame){return (frame-4)*15;}
    public record Atom(double x,double y,int species){}

    public static List<Atom> atoms(Sample kind,int frame,int fs){
        double m=FreeElectronLaser.displacement(kind,delay(frame),fs);
        List<Atom> points=new ArrayList<>();
        if(kind==Sample.TARGET){
            for(int i=0;i<6;i++){
                double angle=(i+.5)*PI/3;
                points.add(new Atom(-.98+1.04*cos(angle),1.04*sin(angle),i==2?1:0));
            }
            points.add(new Atom(.63+m*.38,0,1));
            points.add(new Atom(1.36+m*.28,.86+m*.52,2));
            points.add(new Atom(1.5+m*.27,-.86+m*.46,0));
            points.add(new Atom(2.24+m*.04,-.34+m*.33,2));
        }else if(kind==Sample.CLADDING){
            for(int i=-2;i<=2;i++)for(int h=-2;h<=2;h++){
                if(i==1 && h==0)continue;
                double wave=exp(-.5*(i*i+h*h))*m;
                points.add(new Atom(i*.95+.25*(h%2)+wave*.5,h*.77+wave*.29,i==0 && h==0?1:2));
            }
        }else{
            for(int i=-2;i<=2;i++)for(int h=-2;h<=2;h++){
                double stagger=abs(h)%2==0?.13:-.23;
                points.add(new Atom(i*.9+stagger+stagger*m,h*.69+(i%2==0?.22:-.22)*m,abs(h)%3));
            }
        }
        return List.copyOf(points);
    }
    /** A square detector at fixed distance. At small angles the scattering vector
     * sampled by a given pixel grows with photon energy. Coordinates are reduced. */
    public static double pixel(List<Atom> frame,int x,int y,double keV){
        if(!(keV>0 && Double.isFinite(keV)))throw new IllegalArgumentException("Energy");
        double q=.62*keV/13.5;
        return intensity(frame,x*q,y*q);
    }
    public static double intensity(List<Atom> frame,double qx,double qy){
        double re=0,im=0,total=0;
        for(var p:frame){
            double factor=1+.25*p.species();
            double phase=qx*p.x()+qy*p.y();
            re+=factor*cos(phase);im+=factor*sin(phase);total+=factor;
        }
        return total>0?clamp((re*re+im*im)/(total*total),0,1):0;
    }
}
