package com.nucleolab.physics.cosmos;

/**
 * Pure-Java LIGO/Virgo Laser Interferometer & GW170817 Kilonova r-Process Multimessenger Kernel (Aug 17, 2017):
 *  - Fabry-Perot 4 km arm interferometer detects spacetime strain h = dL / L ~ 10^-21 (<1/10,000 proton width!),
 *    requiring seismic quadruple-pendulum isolation + quantum squeezed light!
 *  - Models Binary Neutron Star inspiral chirp (f sweeping 30 Hz -> 1500 Hz), 1.7-second Gamma-Ray Burst delay,
 *    and lanthanide-rich r-process radioactive kilonova heating (L ~ t^-1.3) synthesizing ~10 Earth masses of Gold & Platinum!
 */
public final class KilonovaMultimessengerSimulator {
    private KilonovaMultimessengerSimulator() {}

    public enum CosmicEvent {
        GW170817_KILONOVA("gw170817_bns", 1.19, 1.74, 42.0), // Binary Neutron Star merger -> GRB + r-process Au/Pt/U!
        SN1987A_CORE_COLLAPSE("sn1987a_cc", 0.0, 0.0, 0.075); // Core-collapse supernova -> Ni-56 -> Co-56 (77.2 d!) -> Fe-56!

        public final String id;
        public final double chirpMassSolar;
        public final double grbDelaySeconds;
        public final double heavyYieldMetric; // Earth masses of Au/Pt (BNS) or Solar masses of Ni-56/Co-56 (SN)

        CosmicEvent(String id, double chirpMassSolar, double grbDelaySeconds, double heavyYieldMetric) {
            this.id = id;
            this.chirpMassSolar = chirpMassSolar;
            this.grbDelaySeconds = grbDelaySeconds;
            this.heavyYieldMetric = heavyYieldMetric;
        }
    }

    public record KilonovaInput(
            CosmicEvent event,
            boolean seismicIsolationOn,  // Quadruple suspension blocking seismic noise < 20 Hz!
            boolean squeezedLightOn,     // Quantum vacuum squeezing reducing shot noise above 100 Hz!
            boolean infraredKilonovaCam, // Optical/IR follow-up measuring lanthanide r-process & Co-56 light curve!
            boolean monumentalOneToOne
    ) {}

    public record KilonovaResult(
            double strainSensitivityLog10, // ~ -22.8 (detects h = 10^-21 cleanly!)
            double snrSigma,
            double rProcessGoldEarthMasses,
            double co56DecaySlopeDays,     // 77.2 d iconic SN1987A exponential tail!
            boolean multimessengerLocked,
            double[] chirpOrLightCurve24,
            String statusCode
    ) {}

    public static KilonovaResult evaluate(KilonovaInput in) {
        boolean quiet = in.seismicIsolationOn() && in.squeezedLightOn();
        boolean locked = quiet && in.infraredKilonovaCam();
        double logStrain = -18.5 - (in.seismicIsolationOn() ? 2.4 : 0.0) - (in.squeezedLightOn() ? 1.5 : 0.0)
                - (in.monumentalOneToOne() ? 0.5 : 0.0);
        double snr = locked ? (in.monumentalOneToOne() ? 32.4 : 24.8) : (quiet ? 14.0 : 2.1);
        double goldMass = (in.event() == CosmicEvent.GW170817_KILONOVA && locked) ? 10.5 : 0.0;
        double co56Days = 77.24;

        double[] wave = new double[24];
        for (int i = 0; i < 24; i++) {
            double u = i / 23.0;
            if (!quiet) {
                wave[i] = 0.45 + 0.35 * Math.sin(i * 2.7); // Seismic chaos drowning signal!
            } else if (in.event() == CosmicEvent.GW170817_KILONOVA) {
                // Iconic inspiral chirp: amplitude AND frequency ramp sharply toward merger at i=20, then ringdown!
                double env = u < 0.85 ? (0.12 + 0.85 * Math.pow(u / 0.85, 2.2)) : 0.10;
                double phase = 14.0 * Math.pow(u, 2.6);
                wave[i] = Math.clamp(0.50 + 0.46 * env * Math.sin(phase), 0.03, 1.0);
            } else {
                // SN 1987A exponential Co-56 (77.2 d) radioactive light curve tail!
                wave[i] = Math.clamp(0.95 * Math.exp(-u * 2.1) + 0.04, 0.03, 1.0);
            }
        }

        String status;
        if (!in.seismicIsolationOn()) {
            status = "c18_gw_seismic_noise_enable_quad_suspension";
        } else if (!in.squeezedLightOn()) {
            status = "c18_gw_shot_noise_enable_quantum_squeezing";
        } else if (!in.infraredKilonovaCam()) {
            status = "c18_gw_enable_ir_spectrograph_for_rprocess";
        } else if (in.event() == CosmicEvent.GW170817_KILONOVA) {
            status = "c18_gw170817_kilonova_rprocess_gold_locked";
        } else {
            status = "c18_sn1987a_co56_77day_lightcurve_locked";
        }

        return new KilonovaResult(logStrain, snr, goldMass, co56Days, locked, wave, status);
    }
}
