package com.nucleolab.gametest;

import com.nucleolab.climate.ClimateData;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Exercise the actual server setting in a single synchronous GameTest step.
 * Restore it even if an assertion fails. Do not save the change to disk. */
final class PlacementRules implements AutoCloseable {
    private final ModConfigSpec.BooleanValue option = ClimateData.CONFIG.getValues()
            .get("engineering.requireEngineerForPrecisionBuilds");
    private final boolean original = option.getAsBoolean();
    PlacementRules(boolean enabled){option.set(enabled);}
    @Override public void close(){option.set(original);}
}
