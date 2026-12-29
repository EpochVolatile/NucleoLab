package com.nucleolab.physics.feedback;

import com.nucleolab.physics.megascience.OnionColliderSimulator.PhysicsChannel;
import com.nucleolab.physics.nobel.BubbleChamberSimulator.BubbleEventKind;

/** Normalized event-display sketches. Axial separation and shower multiplicity are
 * illustrative. No fit or measured momentum is inferred from a rendered length. */
public final class EventTrace {
    public record Point(double x,double y,double z) {}
    private EventTrace(){}

    public static int tracks(PhysicsChannel channel) {
        return channel==PhysicsChannel.TOP_JETS_MET ? 7 : 2;
    }

    public static Point collision(PhysicsChannel channel,int branch,double u) {
        double s=Math.clamp(u,0,1);
        int sign=branch==0?1:-1;
        return switch (channel) {
            case HIGGS_DIPHOTON -> new Point(.58*sign*s,.34*sign*s,.08*sign*s);
            case Z_DIMUON -> new Point(sign*.61*s-.21*s*s,sign*.65*s+.20*s*s,-sign*.18*s);
            case TOP_JETS_MET -> {
                // Two clusters of charged fragments and an isolated lepton.
                // Do not draw an incoming neutrino or a visible track for missing energy.
                if (branch==6) yield new Point(-.32*s,.82*s,.22*s);
                double a=(branch<3?.18:3.8)+(branch%3-1)*.14;
                double r=(.65+.12*(branch%3))*s;
                yield new Point(r*Math.cos(a),r*Math.sin(a)+.11*s*s*((branch&1)*2-1),.21*(branch%3-1)*s);
            }
        };
    }

    public static int tracks(BubbleEventKind kind) {
        return kind==BubbleEventKind.GARGAMELLE_NEUTRAL_CURRENT ? 1 : 2;
    }
    /** Opposite charge signs curl apart. A neutral parent leaves no incoming line. */
    public static Point bubble(BubbleEventKind kind,int branch,double field,double u) {
        double s=Math.clamp(u,0,1), sign=branch==0?1:-1;
        double b=Double.isFinite(field)?Math.clamp(field/2.5,-1.5,1.5):0;
        return switch (kind) {
            case PAIR_PRODUCTION_EE -> {
                double a=7*s*b;
                double r=.47*(1-.64*s);
                yield new Point(sign*(.47-r*Math.cos(a)),r*Math.sin(Math.abs(a))+.27*s,sign*.31*s);
            }
            case LAMBDA_NEUTRAL_VEE -> new Point(sign*(branch==0?.44:.75)*s,
                    .72*s-(branch==0?.04:.4)*b*s*s,.26*sign*s);
            case GARGAMELLE_NEUTRAL_CURRENT -> new Point(.74*s,.72*b*s*s-.13*s,-.27*s);
            case CHARGED_CURRENT -> new Point(sign*.78*s,(branch==0?.45*s:.65*b*s*s-.29*s),sign*.23*s);
        };
    }
}
