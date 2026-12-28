package com.nucleolab.machine;

import static java.lang.Math.*;

/** Front-opening MITICA section. Local x follows the beam, z is depth into the section. */
final class HeatingSections {
    private HeatingSections() {}
    private static final String V="lab_alloy", D="lab_carbon", C="lab_ceramic", B="lab_cobalt",
            W="lab_winding", Q="lab_signal", K="lab_navy", A="lab_brass";

    static String vessel(double x,double y,double z){
        double s=x+7.5;
        if(s<0||s>=15||abs(z)>=2.5||y>=5)return null;
        double v=y-2.5;
        boolean source=s<4;
        double r=source?2.5:2.25;
        boolean rib=abs(s-4)<.126||s<.25||s>14.75||abs(s-8)<.126||abs(s-12)<.126;
        double side=max(abs(v),abs(z));
        if(side>=r)return null;
        // Keep the end flanges but cut the viewing wall and the near half of the roof.
        boolean cut=z<.125&&y>.64&&(s>.25&&s<14.75);
        if(!cut&&side>=r-(rib?.375:.125)){
            if(abs(z)+abs(v)>2*r-.33)return null;
            return rib?B:z<0?K:V;
        }
        if(y<.68&&abs(z)>1.5)return y<.5?K:A;
        if(y<.61&&abs(z)<1.52)return D;
        if(source){
            if(s<.38&&hypot(z,v)>.96)return V;
            // 3 m long and wide, 4.5 m high. Eight RF drivers feed seven electrode planes.
            if(s<.5||s>=3.5||abs(z)>1.5||abs(v)>2.25)return null;
            if(s<1.62){
                double d=hypot(abs(z)-.625,abs(abs(v)-1)-.5);
                if(d<.44)return d<.23?K:(s<.75||s>1.42?V:W);
                return null;
            }
            if(abs(z)>1.37||abs(v)>2.12)return s<1.87?B:C;
            if(s<1.75)return B;
            int i=(int)((s-1.75)*8);
            if((i&1)==0){
                if(abs(abs(v)-1)<.61&&abs(abs(z)-.625)<.38)return null;
                return switch(i/2){case 0->W;case 1->A;case 6->V;default->B;};
            }
            return null;
        }
        if(s>=4.25&&s<12.25&&abs(v)<1.25&&abs(z)>=1.75&&abs(z)<2.125){
            if(z<0&&abs(v)<1)return null;
            return abs(v)>1||abs(z)>2?B:((int)(8*s)%3==0?C:Q);
        }
        if(s<12.25&&s>=4.25&&abs(v)<1.55&&abs(z)<1.375){
            boolean neutral=s<8;
            if(!neutral&&s<8.5)return null;
            if(abs(v)>1.36)return neutral?V:K;
            if(abs(z-rint(z/.625)*.625)<.075){
                if(z<-.7&&abs(v)<.875)return null;
                return neutral?A:(abs(s-10.5)<.15?V:W);
            }
            if(abs(v)<.125&&z>0)return Q;
        }
        if(s>12.375&&s<14.75&&abs(z)<1.5){
            double delta=abs(v)-(14.75-s)*.68;
            if(abs(delta)<.15)return (int)floor(8*z)%2==0?W:A;
            if(abs(v)>1.6&&s<12.9)return K;
        }
        if(s>=14.75){
            double bore=hypot(z,v);
            if(bore>.92&&bore<1.38)return bore>1.2?A:B;
            if(bore>1.37&&z>=0)return V;
        }
        return null;
    }

    // One open antenna, four columns and six rows. Connections and bars are exaggerated.
    static String antenna(double x,double y,double z){
        double u=abs(x);
        if(y>=5||u>2||z< -1.25||z>=1.5)return null;
        if(y<.25||y>=4.75||u>=1.75)return z<-.85?B:z>.875?K:V;
        if(u<.13&&z<.251)return C;
        double dx=abs((u-.125)%.8125-.40625),dy=abs((y-.25)%.75-.375);
        if(z<-.94){
            if(x>0&&abs((y*8)%2-1)<.52)return V;
            return null;
        }
        if(z<-.5){
            if(dy<.26&&dx<.22)return dy>.15?A:W;
            return null;
        }
        if(z<0&&dx<.19&&dy<.125)return C;
        if(z>=0&&z<.25)return dy>.27?V:K;
        if(z>=.25&&hypot(dx,abs(abs(y-2.5)-1.125))<.25)return z>1.25?A:B;
        return null;
    }
}
