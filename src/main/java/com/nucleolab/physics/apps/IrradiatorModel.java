package com.nucleolab.physics.apps;

import com.nucleolab.physics.nuclide.NuclideRegistry;

/** Game dose in kGy. Interlock retracts the source whenever the shield door opens. */
public final class IrradiatorModel {
    public enum Product {
        FOOD(4.0), SEED(0.4);
        public final double goal;
        Product(double goal) { this.goal = goal; }
    }
    public record Exposure(double dose, double beamRate, double externalGamma, boolean complete) {}
    private IrradiatorModel() {}

    public static Exposure step(double dose, double cobalt, boolean closed, Product product, double seconds) {
        if (!Double.isFinite(dose + cobalt + seconds) || dose < 0 || cobalt < 0 || seconds < 0) {
            throw new IllegalArgumentException("Invalid exposure");
        }
        if (!closed || cobalt == 0 || dose >= product.goal) return new Exposure(dose, 0, 0, dose >= product.goal);
        double lambda = NuclideRegistry.require("co60").decayConstant();
        double rate = cobalt / 10000 * (product == Product.FOOD ? 0.8 : 0.1);
        double updated = dose - rate * StrictMath.expm1(-lambda * seconds) / lambda;
        if (updated >= product.goal) return new Exposure(product.goal, 0, 0, true);
        return new Exposure(updated, rate, rate * 0.015, false);
    }
}
