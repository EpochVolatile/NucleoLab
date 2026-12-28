package com.nucleolab.physics.detector;

/** Educational fault and diagnostic codes for detector growth, optical assembly and readout electronics. */
public enum DetectorFault {
    READY("ready"),
    CRYSTAL_CRACKED("crystal_cracked"),
    DOPANT_MISMATCH("dopant_mismatch"),
    OXYGEN_QUENCHED("oxygen_quenched"),
    UNANNEALED_STRESS("unannealed_stress"),
    UNPOLISHED_SURFACE("unpolished_surface"),
    MISSING_REFLECTOR("missing_reflector"),
    MISSING_OPTICAL_COUPLING("missing_optical_coupling"),
    UNSEALED_HYGROSCOPIC("unsealed_hygroscopic"),
    DELIQUESCED("deliquesced"),
    AMBIENT_LIGHT_FLOOD("ambient_light_flood"),
    MISSING_PHOTODETECTOR("missing_photodetector"),
    HV_DRIFT("hv_drift"),
    NO_PHOTOPEAK_COMPTON_ONLY("no_photopeak_compton_only"),
    NEEDS_CRYO_77K("needs_cryo_77k");

    public final String id;

    DetectorFault(String id) {
        this.id = id;
    }
}
