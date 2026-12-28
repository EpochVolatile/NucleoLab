package com.nucleolab.physics.nuclide;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * The chart exposes 80 entries. Additional states close the principal chains
 * without pretending, for example, that Po-218 decays directly into Pb-210.
 * See docs/PHYSICS.md for data sources, rounding and omitted weak branches.
 */
public final class NuclideRegistry {
    private static final List<NuclideSpec> CORE = List.of(
            atom("U", 92, 238, "4.468×10⁹ a", 720, alpha("th234", 4.198)),
            atom("Th", 90, 234, "24.10 d", 90, beta("pa234m", 0.0472)),
            atom("Pa", 91, 234, "6.70 h", 48, beta("u234", 0.1994)),
            atom("U", 92, 234, "245500 a", 540, alpha("th230", 4.775)),
            atom("Th", 90, 230, "75400 a", 480, alpha("ra226", 4.687)),
            atom("Ra", 88, 226, "1600 a", 360, alpha("rn222", 4.784, gamma(0.1862, 0.03565))),
            atom("Rn", 86, 222, "3.8235 d", 72, alpha("po218", 5.489)),
            atom("Po", 84, 218, "3.097 min", 22, alpha("pb214", 6.003)),
            atom("Pb", 82, 210, "22.20 a", 200, beta("bi210", 0.00608, gamma(0.04654, 0.0425))),
            stable("Pb", 82, 206),

            atom("U", 92, 235, "7.04×10⁸ a", 660, alpha("th231", 4.396, gamma(0.1857, 0.572))),
            atom("U", 92, 239, "23.45 min", 42, beta("np239", 0.3936)),
            atom("Np", 93, 239, "2.356 d", 65, beta("pu239", 0.1107, gamma(0.1061, 0.2534))),
            atom("Pu", 94, 239, "24110 a", 450, alpha("u235", 5.157)),
            atom("Th", 90, 232, "1.40×10¹⁰ a", 840, alpha("ra228", 4.012)),

            atom("K", 19, 40, "1.248×10⁹ a", 600,
                    branch(DecayMode.BETA_MINUS, "ca40", 0.8928, electron(0.5602)),
                    branch(DecayMode.ELECTRON_CAPTURE, "ar40", 0.10719, gamma(1.46082, 0.1066 / 0.10719)),
                    branch(DecayMode.BETA_PLUS, "ar40", 0.00001,
                            new RadiationEmission(RadiationType.BETA_PLUS, 0.1973, 1))),
            atom("C", 6, 14, "5700 a", 420, beta("n14", 0.04947)),
            atom("Co", 27, 60, "1925.28 d", 160,
                    beta("ni60", 0.0964, gamma(1.17323, 0.9985), gamma(1.33249, 0.999826))),
            atom("Cs", 55, 137, "30.08 a", 220,
                    branch(DecayMode.BETA_MINUS, "ba137m", 0.947, electron(0.17432)),
                    branch(DecayMode.BETA_MINUS, "ba137", 0.053, electron(0.41626))),
            atom("I", 53, 131, "8.0252 d", 80, beta("xe131", 0.1819, gamma(0.36449, 0.815))),
            atom("Xe", 54, 135, "9.14 h", 50, beta("cs135", 0.305, gamma(0.24979, 0.90))),
            atom("Mo", 42, 99, "65.924 h", 120,
                    branch(DecayMode.BETA_MINUS, "tc99m", 0.876, electron(0.3893)),
                    branch(DecayMode.BETA_MINUS, "tc99", 0.124, electron(0.3893))),
            isomer("Tc", 43, 99, "6.0072 h", 30,
                    branch(DecayMode.ISOMERIC_TRANSITION, "tc99", 0.999963, gamma(0.140511, 0.89 / 0.999963)),
                    branch(DecayMode.BETA_MINUS, "ru99", 0.000037, electron(0.1133))),
            atom("Tc", 43, 99, "211100 a", 540, beta("ru99", 0.0846)),

            atom("Pu", 94, 238, "87.7 a", 14400, alpha("u234", 5.49903)),
            atom("Sr", 38, 90, "28.91 a", 7200, beta("y90", 0.1957)),
            atom("F", 9, 18, "109.77 min", 95,
                    branch(DecayMode.BETA_PLUS, "o18", 0.9673, positron(0.2498), gamma(0.511, 2)),
                    branch(DecayMode.ELECTRON_CAPTURE, "o18", 0.0327)),
            atom("Na", 11, 22, "2.6018 a", 720,
                    branch(DecayMode.BETA_PLUS, "ne22", 0.89955, positron(0.21639), gamma(0.511, 2), gamma(1.274537, 0.9994)),
                    branch(DecayMode.ELECTRON_CAPTURE, "ne22", 0.10045, gamma(1.274537, 0.9994))),
            atom("I", 53, 135, "6.58 h", 36, beta("xe135", 0.33517, gamma(1.260409, 0.287))),

            atom("Pa", 91, 233, "26.975 d", 84, beta("u233", 0.063, gamma(0.311904, 0.385))),
            atom("U", 92, 233, "159200 a", 500, alpha("th229", 4.824)),
            atom("N", 7, 16, "7.13 s", 12,
                    beta("o16", 2.69, gamma(6.12863, 0.670), gamma(7.11515, 0.049))),
            atom("H", 1, 3, "12.32 a", 360, beta("he3", 0.00568)),
            atom("Am", 95, 241, "432.2 a", 600, alpha("np237", 5.4856, gamma(0.05954, 0.359))),
            atom("Fe", 26, 55, "2.737 a", 180,
                    branch(DecayMode.ELECTRON_CAPTURE, "mn55", 1, gamma(0.005899, 0.245))),
            atom("Au", 79, 198, "2.694 d", 70, beta("hg198", 0.3147, gamma(0.411802, 0.9562))),
            atom("La", 57, 138, "1.02×10¹¹ a", 900,
                    branch(DecayMode.ELECTRON_CAPTURE, "ba138", 0.664, gamma(1.4358, 0.664)),
                    branch(DecayMode.BETA_MINUS, "ce138", 0.336, electron(0.094), gamma(0.7887, 0.336))),
            atom("Mn", 25, 56, "2.5789 h", 42,
                    beta("fe56", 0.829, gamma(0.84676, 0.9885), gamma(1.81073, 0.269))),
            atom("Cf", 98, 252, "2.645 a", 180,
                    branch(DecayMode.ALPHA, "cm248", 1.0, helium(6.118),
                            new RadiationEmission(RadiationType.NEUTRON, 2.13, 0.116))),
            atom("Eu", 63, 152, "13.517 a", 280,
                    branch(DecayMode.ELECTRON_CAPTURE, "sm152", 0.7208,
                            gamma(0.12178, 0.396), gamma(0.96408, 0.203), gamma(1.40801, 0.291)),
                    branch(DecayMode.BETA_MINUS, "gd152", 0.2792,
                            electron(0.295), gamma(0.34428, 0.952), gamma(0.77890, 0.464))),
            atom("Lu", 71, 177, "6.647 d", 90,
                    beta("hf177", 0.1336, gamma(0.20837, 0.104), gamma(0.11295, 0.062))),
            atom("Ga", 31, 68, "67.71 min", 34,
                    branch(DecayMode.BETA_PLUS, "zn68", 0.8891, positron(0.836), gamma(0.511, 2)),
                    branch(DecayMode.ELECTRON_CAPTURE, "zn68", 0.1109, gamma(1.0773, 0.032))),
            atom("C", 6, 11, "20.364 min", 20,
                    branch(DecayMode.BETA_PLUS, "b11", 0.9976, positron(0.386), gamma(0.511, 2)),
                    branch(DecayMode.ELECTRON_CAPTURE, "b11", 0.0024)),
            atom("At", 85, 211, "7.214 h", 56,
                    branch(DecayMode.ALPHA, "bi207", 0.418, helium(5.870)),
                    branch(DecayMode.ELECTRON_CAPTURE, "po211", 0.582, gamma(0.0793, 0.21))),
            longLived("Xe", 54, 136, "2.165×10²¹ a"),
            atom("Sn", 50, 132, "39.7 s", 24,
                    beta("sb132", 0.72, gamma(0.0855, 0.49), gamma(0.2467, 0.41))),
            stable("Gd", 64, 157),
            atom("Pu", 94, 240, "6561 a", 490, alpha("u236", 5.168)),
            stable("Sm", 62, 149),
            atom("Ni", 28, 56, "6.075 d", 45,
                    branch(DecayMode.ELECTRON_CAPTURE, "co56", 1.0,
                            gamma(0.15838, 0.988), gamma(0.81185, 0.860))),
            atom("Cm", 96, 244, "18.11 a", 190, alpha("pu240", 5.805)),
            atom("Kr", 36, 85, "10.756 a", 160, beta("rb85", 0.251, gamma(0.5140, 0.0043))),
            atom("Ac", 89, 225, "9.920 d", 68, alpha("fr221", 5.830)),
            stable("Gd", 64, 155),
            atom("Be", 4, 10, "1.387×10⁶ a", 840, beta("b10", 0.556)),
            atom("Co", 27, 57, "271.74 d", 145,
                    branch(DecayMode.ELECTRON_CAPTURE, "fe57", 1.0,
                            gamma(0.12206, 0.856), gamma(0.01441, 0.092))),
            longLived("Bi", 83, 209, "2.01×10¹⁹ a"),
            atom("Ar", 18, 39, "268 a", 310, beta("k39", 0.219)),
            atom("Li", 3, 11, "8.75 ms", 6, beta("be11", 10.2)),
            stable("Fe", 26, 56),
            atom("Po", 84, 210, "138.376 d", 110, alpha("pb206", 5.304)),
            atom("Ir", 77, 192, "73.827 d", 105,
                    branch(DecayMode.BETA_MINUS, "pt192", 0.9524, electron(0.181), gamma(0.31651, 0.828), gamma(0.46807, 0.478)),
                    branch(DecayMode.ELECTRON_CAPTURE, "os192", 0.0476, gamma(0.20580, 0.033))),
            stable("Li", 3, 6),
            stable("He", 2, 4),
            atom("Al", 13, 26, "7.17×10⁵ a", 660,
                    branch(DecayMode.BETA_PLUS, "mg26", 0.8173, positron(0.543), gamma(0.511, 2), gamma(1.80865, 0.997)),
                    branch(DecayMode.ELECTRON_CAPTURE, "mg26", 0.1827, gamma(1.80865, 0.997))),
            atom("Pu", 94, 244, "8.08×10⁷ a", 820, alpha("u240", 4.589)),
            stable("Ni", 28, 58),
            stable("B", 5, 10),
            atom("Be", 4, 7, "53.22 d", 76,
                    branch(DecayMode.ELECTRON_CAPTURE, "li7", 1.0, gamma(0.47760, 0.1044))),
            atom("Co", 27, 56, "77.236 d", 120,
                    branch(DecayMode.ELECTRON_CAPTURE, "fe56", 0.803,
                            gamma(0.84677, 0.999), gamma(1.23828, 0.665)),
                    branch(DecayMode.BETA_PLUS, "fe56", 0.197,
                            positron(0.631), gamma(0.511, 2), gamma(0.84677, 0.999))),
            stable("Li", 3, 7),
            stable("W", 74, 184),
            longLived("Ge", 32, 76, "2.022×10²¹ a"),
            stable("Xe", 54, 131),
            longLived("Ca", 20, 48, "2.9×10¹⁹ a"),
            stable("H", 1, 1),
            stable("H", 1, 2),
            stable("He", 2, 3),
            stable("C", 6, 12),
            atom("Th", 90, 229, "7880 a", 420, alpha("ra225", 4.845))
    );

    private static final List<NuclideSpec> DAUGHTERS = List.of(
            isomer("Pa", 91, 234, "1.159 min", 18,
                    branch(DecayMode.BETA_MINUS, "u234", 0.9984, electron(0.8137)),
                    branch(DecayMode.ISOMERIC_TRANSITION, "pa234", 0.0016)),
            atom("Pb", 82, 214, "27.06 min", 42, beta("bi214", 0.2244, gamma(0.352, 0.356))),
            atom("Bi", 83, 214, "19.71 min", 38, beta("po214", 0.641, gamma(0.6093, 0.455))),
            atom("Po", 84, 214, "163.46 µs", 6, alpha("pb210", 7.687)),
            atom("Bi", 83, 210, "5.012 d", 78, beta("po210", 0.389)),

            atom("Th", 90, 231, "25.57 h", 60, beta("pa231", 0.0772)),
            atom("Pa", 91, 231, "32570 a", 460, alpha("ac227", 5.014)),
            atom("Ac", 89, 227, "21.772 a", 190,
                    branch(DecayMode.BETA_MINUS, "th227", 0.9862, electron(0.00987)),
                    branch(DecayMode.ALPHA, "fr223", 0.0138, helium(4.95))),
            atom("Fr", 87, 223, "22 min", 39, beta("ra223", 0.4)),
            atom("Th", 90, 227, "18.697 d", 85, alpha("ra223", 6.038)),
            atom("Ra", 88, 223, "11.43 d", 82, alpha("rn219", 5.716)),
            atom("Rn", 86, 219, "3.96 s", 14, alpha("po215", 6.819)),
            atom("Po", 84, 215, "1.781 ms", 8, alpha("pb211", 7.386)),
            atom("Pb", 82, 211, "36.1 min", 44, beta("bi211", 0.4454)),
            atom("Bi", 83, 211, "2.14 min", 21, alpha("tl207", 6.623)),
            atom("Tl", 81, 207, "4.77 min", 25, beta("pb207", 0.4916)),
            stable("Pb", 82, 207),

            atom("Ra", 88, 228, "5.75 a", 162, beta("ac228", 0.00724)),
            atom("Ac", 89, 228, "6.15 h", 46, beta("th228", 0.369)),
            atom("Th", 90, 228, "1.9116 a", 150, alpha("ra224", 5.423)),
            atom("Ra", 88, 224, "3.6316 d", 71, alpha("rn220", 5.685)),
            atom("Rn", 86, 220, "55.6 s", 16, alpha("po216", 6.288)),
            atom("Po", 84, 216, "0.145 s", 10, alpha("pb212", 6.778)),
            atom("Pb", 82, 212, "10.622 h", 52, beta("bi212", 0.1013)),
            atom("Bi", 83, 212, "60.55 min", 45,
                    branch(DecayMode.BETA_MINUS, "po212", 0.6406, electron(0.771)),
                    branch(DecayMode.ALPHA, "tl208", 0.3594, helium(6.051))),
            atom("Po", 84, 212, "294.3 ns", 5, alpha("pb208", 8.785)),
            atom("Tl", 81, 208, "3.053 min", 22, beta("pb208", 0.5595, gamma(2.6145, 0.998))),
            stable("Pb", 82, 208),

            stable("Ca", 20, 40), stable("Ar", 18, 40), stable("N", 7, 14), stable("Ni", 28, 60),
            isomer("Ba", 56, 137, "2.552 min", 21,
                    branch(DecayMode.ISOMERIC_TRANSITION, "ba137", 1, gamma(0.661657, 0.899))),
            stable("Ba", 56, 137),
            atom("Cs", 55, 135, "2.3×10⁶ a", 560, beta("ba135", 0.0757)),
            stable("Ba", 56, 135), stable("Ru", 44, 99),
            atom("Y", 39, 90, "64.05 h", 90, beta("zr90", 0.93231)),
            stable("Zr", 40, 90), stable("O", 8, 18), stable("Ne", 10, 22),
            atom("Th", 90, 233, "21.83 min", 28, beta("pa233", 0.388, gamma(0.0865, 0.027))),
            atom("Ra", 88, 225, "14.9 d", 74, beta("ac225", 0.094)),
            atom("Fr", 87, 221, "4.801 min", 24, alpha("at217", 6.341)),
            atom("At", 85, 217, "32.6 ms", 6, alpha("bi213", 7.067)),
            atom("Bi", 83, 213, "45.59 min", 40,
                    branch(DecayMode.BETA_MINUS, "po213", 0.9791, electron(0.435), gamma(0.44045, 0.259)),
                    branch(DecayMode.ALPHA, "tl209", 0.0209, helium(5.869))),
            atom("Po", 84, 213, "3.705 µs", 5, alpha("pb209", 8.376)),
            atom("Tl", 81, 209, "2.162 min", 20, beta("pb209", 0.659, gamma(1.567, 0.998))),
            atom("Pb", 82, 209, "3.235 h", 46, beta("bi209", 0.197)),
            stable("O", 8, 16),
            atom("Np", 93, 237, "2.144×10⁶ a", 900, alpha("pa233", 4.788)),
            stable("Mn", 25, 55), stable("Hg", 80, 198),
            stable("Ba", 56, 138), stable("Ce", 58, 138),
            atom("Cm", 96, 248, "3.48×10⁵ a", 620, alpha("pu244", 5.078)),
            stable("Mg", 12, 26),
            atom("U", 92, 240, "14.1 h", 54, beta("np240", 0.095)),
            atom("Np", 93, 240, "61.9 min", 32, beta("pu240", 0.310)),
            atom("U", 92, 236, "2.342×10⁷ a", 760, alpha("th232", 4.494)),
            stable("Sm", 62, 152), stable("Gd", 64, 152),
            stable("Hf", 72, 177), stable("Zn", 30, 68), stable("B", 5, 11),
            atom("Bi", 83, 207, "31.55 a", 260,
                    branch(DecayMode.ELECTRON_CAPTURE, "pb207", 1.0, gamma(0.5697, 0.977), gamma(1.0637, 0.745))),
            atom("Po", 84, 211, "0.516 s", 5, alpha("pb207", 7.450)),
            atom("Sb", 51, 132, "2.79 min", 26, beta("te132", 1.15, gamma(0.9739, 0.99))),
            atom("Te", 52, 132, "3.204 d", 64, beta("i132", 0.062, gamma(0.2282, 0.88))),
            atom("I", 53, 132, "2.295 h", 34, beta("xe132", 0.48, gamma(0.6677, 0.987))),
            stable("Xe", 54, 132),
            stable("Rb", 37, 85),
            stable("Fe", 26, 57),
            stable("K", 19, 39),
            atom("Be", 4, 11, "13.76 s", 14, beta("b11", 5.42, gamma(2.125, 0.355))),
            stable("Pt", 78, 192),
            stable("Os", 76, 192)
    );

    private static final Map<String, NuclideSpec> ALL = java.util.stream.Stream.concat(CORE.stream(), DAUGHTERS.stream())
            .collect(Collectors.toUnmodifiableMap(NuclideSpec::id, Function.identity()));

    private NuclideRegistry() {}

    public static List<NuclideSpec> core() { return CORE; }
    public static Map<String, NuclideSpec> all() { return ALL; }

    public static NuclideSpec require(String id) {
        var spec = ALL.get(id);
        if (spec == null) throw new IllegalArgumentException("Unknown nuclide " + id);
        return spec;
    }

    private static NuclideSpec atom(String symbol, int z, int a, String halfLife, double seconds, DecayBranch... branches) {
        String id = symbol.toLowerCase(Locale.ROOT) + a;
        return new NuclideSpec(id, z, a, false, symbol, halfLife, seconds, List.of(branches),
                id.equals("u235") || id.equals("pu239") || id.equals("u233"));
    }

    private static NuclideSpec isomer(String symbol, int z, int a, String halfLife, double seconds, DecayBranch... branches) {
        return new NuclideSpec(symbol.toLowerCase(Locale.ROOT) + a + "m", z, a, true, symbol,
                halfLife, seconds, List.of(branches), false);
    }

    private static NuclideSpec stable(String symbol, int z, int a) {
        return longLived(symbol, z, a, "∞");
    }

    // Preserve the terminal game state while displaying a measured lifetime where available.
    private static NuclideSpec longLived(String symbol, int z, int a, String physical) {
        return atom(symbol, z, a, physical, Double.POSITIVE_INFINITY,
                branch(DecayMode.STABLE, symbol.toLowerCase(Locale.ROOT) + a, 1));
    }

    private static DecayBranch branch(DecayMode mode, String daughter, double probability, RadiationEmission... lines) {
        return new DecayBranch(mode, daughter, probability, List.of(lines));
    }

    private static DecayBranch beta(String daughter, double energy, RadiationEmission... photons) {
        return single(DecayMode.BETA_MINUS, daughter, electron(energy), photons);
    }

    private static DecayBranch alpha(String daughter, double energy, RadiationEmission... photons) {
        return single(DecayMode.ALPHA, daughter, helium(energy), photons);
    }

    private static DecayBranch single(DecayMode mode, String daughter, RadiationEmission particle, RadiationEmission[] photons) {
        var emissions = new java.util.ArrayList<RadiationEmission>();
        emissions.add(particle);
        emissions.addAll(List.of(photons));
        return new DecayBranch(mode, daughter, 1, emissions);
    }

    private static RadiationEmission electron(double mev) { return new RadiationEmission(RadiationType.BETA_MINUS, mev, 1); }
    private static RadiationEmission positron(double mev) { return new RadiationEmission(RadiationType.BETA_PLUS, mev, 1); }
    private static RadiationEmission helium(double mev) { return new RadiationEmission(RadiationType.ALPHA, mev, 1); }
    private static RadiationEmission gamma(double mev, double yield) { return new RadiationEmission(RadiationType.GAMMA, mev, yield); }
}
