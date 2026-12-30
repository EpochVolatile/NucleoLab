package com.nucleolab.team;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.minecraft.server.level.ServerPlayer;

public final class Progression {
    public static ModConfigSpec.BooleanValue share, repair, heating, grid, distance, trade, care, exhibits, calibration, routes, pool;
    public static ModConfigSpec.DoubleValue refining;
    public static void configure(ModConfigSpec.Builder b){
        b.push("progression");
        share=b.comment("Pool study records and qualifications. Physical prizes stay personal.").define("collectiveHonours",true);
        repair=b.comment("Require an original site to replace a missing controller. Repairs never grant project XP.").define("repairOnly",true);
        heating=b.comment("Broken village heating creates a service obligation.").define("restoreVillageHeating",true);
        grid=b.comment("Require live utility power for new regional loads and science town services.").define("firmPower",true);
        distance=b.comment("Keep high-power fission sites outside the 24 block residential zone.").define("residentialSetback",true);
        trade=b.comment("Replace ready-made mentor machines with supplies.").define("mentorSupplies",true);
        care=b.comment("Suspend town benefits and slow crews near overdue clinical cases.").define("communityCare",true);
        exhibits=b.comment("Unlock permanent research bonuses from verified exhibits.").define("museumBenefits",true);
        calibration=b.comment("Enable optional metrology service and instrument drift.").define("metrology",true);
        routes=b.comment("Enable technology-specific co-products and industrial heat.").define("plantSpecialties",true);
        pool=b.comment("Limit teaching turbine output.").define("starterTurbine",true);
        refining=b.comment("Chance of a second ingot from one clean primary smelt. Zero disables.").defineInRange("refiningChance",0.10,0.0,1.0);
        b.pop();
    }
    private Progression(){}
}
