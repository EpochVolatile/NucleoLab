package com.nucleolab.physics.nuclide;

import java.util.List;

/** The displayed half-life is physical. Simulation time is independently scaled for each isotope. */
public record NuclideSpec(String id, int atomicNumberZ, int massNumberA, boolean metastable,
                          String symbol, String realHalfLifeDisplay, double gameHalfLifeSeconds,
                          List<DecayBranch> branches, boolean fissile) {
    public NuclideSpec {
        branches = List.copyOf(branches);
        if (id.isBlank() || symbol.isBlank() || realHalfLifeDisplay.isBlank() || atomicNumberZ < 1 ||
                massNumberA < atomicNumberZ || !(gameHalfLifeSeconds > 0) ||
                Math.abs(branches.stream().mapToDouble(DecayBranch::branchingRatio).sum() - 1) > 1e-12) {
            throw new IllegalArgumentException("Invalid nuclide " + id);
        }
        for (var branch : branches) {
            if ((branch.mode() == DecayMode.STABLE) != Double.isInfinite(gameHalfLifeSeconds) ||
                    (branch.mode() == DecayMode.STABLE && !branch.daughterId().equals(id))) {
                throw new IllegalArgumentException("Inconsistent stable state " + id);
            }
        }
    }

    public int neutronNumber() {
        return massNumberA - atomicNumberZ;
    }

    public boolean stable() {
        return Double.isInfinite(gameHalfLifeSeconds);
    }

    public String label() {
        return symbol + "-" + massNumberA + (metastable ? "m" : "");
    }

    public double decayConstant() {
        return Math.log(2.0) / gameHalfLifeSeconds;
    }
}
