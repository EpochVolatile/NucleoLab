package com.nucleolab.physics.xfel;

import com.nucleolab.physics.oncology.Theranostics.Response;
import com.nucleolab.physics.Quantities;

/** Gameplay benefits of screening and selection. Never change isotope counts, dose or elapsed time. */
public final class Materials {
    private Materials(){}
    public static int optimized(int cost){return cost-cost/2;}
    public static Response mapped(Response original){
        // Refine the game's target-to-background ratio without overriding modality or batch checks.
        return new Response(original.target()*1.12,original.normal()*.60,original.qualified());
    }
    public static double cladWear(double used){
        return .7*Quantities.nonnegative(used);
    }
    public static int coilLoad(int fe){
        // Limited reduction of the simulated refrigeration overhead.
        return fe-Math.max(fe,0)/8;
    }
}
