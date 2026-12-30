package com.nucleolab.process;

import java.util.Locale;

/** Machine limits expressed in game units. One batch consumes one item per listed port. */
public record ProcessSpec(String machine, Mode mode, int inputs, int outputs, int fe, int ticks, int water, String nuclide) {
    public enum Mode {
        DIRECT, COOLED, PGNA, WELL, HYDROGEN, SOURCE, SELECTION, CHECKED, CAPTURE, EXHIBIT;
        public String key() {return name().toLowerCase(Locale.ROOT);}
    }

    public String error() {
        if (mode==null || machine==null || nuclide==null || !nuclide.matches("[a-z0-9_]{0,24}")) return "id";
        if (fe<0 || fe>160000 || ticks<1 || ticks>72000 || water<0 || water>4000) return "cost";
        if (inputs<0 || inputs>3 || outputs<1 || outputs>5) return "ports";
        if ((mode==Mode.WELL || mode==Mode.HYDROGEN)!=(water>0)) return "water";
        boolean valid=switch(machine) {
            case "orbital_console" -> mode==Mode.DIRECT && inputs==2 && outputs<=2 && fe>0
                    && fe<=400L*ticks && nuclide.isEmpty();
            case "xfel_console" -> mode==Mode.DIRECT && inputs>0 && inputs<=2 && outputs==2 && fe>0 && nuclide.isEmpty();
            case "holographic_pedestal","museum_exhibit_wall" -> mode==Mode.EXHIBIT && inputs==1 && outputs==1
                    && fe==0 && ticks==1 && nuclide.isEmpty();
            case "vehicle_assembly_dock" -> mode==Mode.DIRECT && inputs==1 && outputs==1 && fe<=64000 && nuclide.isEmpty();
            case "gas_centrifuge" -> mode==Mode.DIRECT && inputs==1 && outputs<=2 && fe<=12000L*ticks;
            case "vitrification_kiln" -> mode==Mode.COOLED && inputs==3 && outputs==1 && fe<=12000L*ticks;
            case "separation_tower", "neutron_chamber", "heps_diffraction", "heps_nano" ->
                    mode==Mode.DIRECT && inputs>0 && inputs<=2 && outputs<=4;
            case "pgna_sorter" -> mode==Mode.PGNA && inputs==1 && outputs==5;
            case "isl_wellhead" -> mode==Mode.WELL && inputs==0 && outputs<=4;
            case "iodine_plant" -> mode==Mode.HYDROGEN && inputs==1 && outputs==1;
            case "breeding_chamber" -> (mode==Mode.SOURCE || mode==Mode.SELECTION) && inputs==1
                    && outputs==1 && nuclide.equals("co60");
            case "radiopharmacy_qc" -> outputs==1 && fe<=12000 &&
                    (mode==Mode.CHECKED && inputs==1 && (nuclide.equals("i131") ||
                    nuclide.equals("lu177") || nuclide.equals("ac225"))
                    || mode==Mode.DIRECT && inputs==2 && nuclide.isEmpty());
            case "graphite_kiln", "induction_furnace" -> mode==Mode.DIRECT && inputs==1 && outputs==1 && fe<=64000;
            case "dac_tower" -> mode==Mode.CAPTURE && inputs==0 && outputs==1 && fe>0 && fe<=64000;
            default -> false;
        };
        return valid?null:"unsupported machine, operation or port arrangement";
    }

    /** Integral per-tick debits sum to the exact batch price, including non-divisible totals. */
    public int debit(int elapsed) {
        return (int)(((long)(elapsed+1)*fe)/ticks-((long)elapsed*fe)/ticks);
    }
}
