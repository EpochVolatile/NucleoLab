package com.nucleolab.physics.orbital;

/** A deterministic synthetic survey. The burst and the positively charged
 * track are independent observations within the same watch, not an association. */
public final class SkySurvey {
    private SkySurvey(){}
    public static final int BINS=64, CHANNELS=6;
    public record Direction(double raDeg,double decDeg){}
    public record Track(double rigidityGV,double bendRadiusM,boolean incoming,boolean shower,boolean transition){
        /** Signed departure from an incoming tangent in a uniform field.
         * Rationalise R - sqrt(R² - x²) for nearly straight paths. */
        public double offsetM(double xM){
            if(!(xM>=0 && xM<=bendRadiusM))throw new IllegalArgumentException("Tracker length");
            double x2=xM*xM;
            return StrictMath.copySign(x2/(bendRadiusM+StrictMath.sqrt(bendRadiusM*bendRadiusM-x2)),rigidityGV);
        }
        public boolean positron(){return incoming && rigidityGV>0 && shower && transition;}
    }
    public record Watch(int number,boolean deep) {
        public Watch{
            if(number<0 || number>1_000_000)throw new IllegalArgumentException("Watch number");
        }
        public boolean fast(){return (number&1)==0;}
        public double binSeconds(){return fast()?.016:.512;}
        private int pattern(){return (number*37+(deep?17:0))%47;}
        private double pulse(int bin,int start,double decay){
            if(bin<start)return 0;
            double t=bin-start+.5;
            return (1-StrictMath.exp(-t/.83))*StrictMath.exp(-t/decay);
        }
        /** Net counts after background subtraction, in two broad detector bands. */
        public int count(int bin,boolean hard){
            if(bin<0||bin>=BINS)throw new IllegalArgumentException("Time bin");
            int shape=pattern(), onset=5+shape%6;
            double head=pulse(bin,onset,3+shape%4);
            double tail=pulse(bin,onset+6+shape%18,4+shape%5);
            return (int)Math.round((110+shape*2)*(hard? (fast()?1.4:.55)*head+.24*tail : head+.82*tail));
        }
        public int count(int bin){return count(bin,true)+count(bin,false);}
        public int total(boolean hard){
            int n=0;
            for(int i=0;i<BINS;i++)n+=count(i,hard);
            return n;
        }
        /** Piecewise constant rate within a bin, duration from 5 to 95 percent. */
        public double timeAt(double fraction){
            if(!(fraction>=0 && fraction<=1))throw new IllegalArgumentException("Fraction");
            double goal=fraction*(total(true)+total(false));
            for(int i=0;i<BINS;i++){
                int n=count(i);
                if(n>0 && n>=goal)return (i+goal/n)*binSeconds();
                goal-=n;
            }
            return BINS*binSeconds();
        }
        public double t90(){return timeAt(.95)-timeAt(.05);}
        public double hardness(){return (double)total(true)/total(false);}
        private int pair(int i){
            int p=pattern();
            double ra=StrictMath.toRadians((number*137+(deep?270:38))%360);
            double dec=StrictMath.toRadians((p*23)%129-64);
            double axis=switch(i){
                case 0->StrictMath.cos(dec)*StrictMath.cos(ra);
                case 1->StrictMath.cos(dec)*StrictMath.sin(ra);
                case 2->StrictMath.sin(dec);
                default->throw new IllegalArgumentException("Axis");
            };
            return (int)Math.round(axis*(420+p));
        }
        /** +X,-X,+Y,-Y,+Z,-Z with equal diffuse background on each head. */
        public int head(int i){
            if(i<0||i>=CHANNELS)throw new IllegalArgumentException("Head");
            return 33+Math.max(0,(i%2==0?1:-1)*pair(i/2));
        }
        public Direction point(){
            int x=head(0)-head(1), y=head(2)-head(3), z=head(4)-head(5);
            double ra=StrictMath.toDegrees(StrictMath.atan2(y,x));
            return new Direction(ra<0?ra+360:ra,StrictMath.toDegrees(StrictMath.atan2(z,StrictMath.hypot(x,y))));
        }
        /** Illustrative perpendicular track in 0.14 T. Sign requires an arrival direction.
         * The other three tracks are a proton-like shower, e- and upward-going control. */
        public Track track(int i){
            if(i<0||i>=4)throw new IllegalArgumentException("Candidate");
            int kind=(i+pattern())%4;
            double rigidity=(kind==1?-1:1)*(3+(pattern()*7+i*11)%80);
            return new Track(rigidity,Math.abs(rigidity)/(.299792458*.14),kind!=3,kind!=2,kind!=2);
        }
        public int selected(){
            for(int i=0;i<4;i++)if(track(i).positron())return i;
            return -1;
        }
    }
}
