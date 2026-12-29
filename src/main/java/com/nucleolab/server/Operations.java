package com.nucleolab.server;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.IntValue;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;

/** World settings. Stored in the same server file as the climate and lighting options. */
public final class Operations {
    private Operations() {}
    public static final int DEFAULT_THRESHOLD=2000;
    public static IntValue threshold, blocks, micros, perBuilder, perServer, pauseSeconds;
    public static IntValue samples, sources, topologyTicks, operator;
    public static BooleanValue anchors, claimUnowned;
    public static IntValue personal, group, radius, consumption, minutes;

    public static void configure(ModConfigSpec.Builder b) {
        b.push("construction");
        threshold=b.comment("Plans above this size are built over multiple server ticks.")
                .defineInRange("stagedThreshold",DEFAULT_THRESHOLD,0,2_000_000);
        blocks=b.comment("Total block writes shared by all dimensions per server tick.")
                .defineInRange("blocksPerTick",512,1,8192);
        micros=b.comment("Also yield after this many microseconds of construction work.")
                .defineInRange("workMicrosPerTick",4000,100,40000);
        perBuilder=b.defineInRange("maxJobsPerPlayer",1,1,8);
        perServer=b.defineInRange("maxJobs",4,1,32);
        pauseSeconds=b.comment("Stop an unfinished job if a necessary chunk stays unavailable.")
                .defineInRange("unloadedTimeoutSeconds",60,5,600);
        b.pop().push("performance");
        samples=b.comment("Time one query in N. Activity counts are always recorded.")
                .defineInRange("sampleInterval",4,1,256);
        sources=b.comment("Maximum nearby sources used per radiation reading. Nearest first.")
                .defineInRange("maxRadiationSources",256,1,8192);
        topologyTicks=b.comment("Maximum lifetime of a clean grid topology in ticks.")
                .defineInRange("gridRefreshTicks",40,1,200);
        b.pop().push("permissions");
        operator=b.comment("Minimum operator level for facility overrides and server diagnostics.")
                .defineInRange("operatorLevel",2,2,4);
        claimUnowned=b.comment("Let non-operators claim legacy unowned machines. New equipment records its placer.")
                .define("claimUnowned",false);
        b.pop().push("chunkloading");
        anchors=b.define("chunkloadingEnabled",true);
        personal=b.defineInRange("maxAnchorsPerPlayer",2,0,128);
        group=b.defineInRange("maxAnchorsPerTeam",6,0,512);
        radius=b.comment("Loaded square around each powered anchor. 0 is the anchor chunk.")
                .defineInRange("maxAnchorRadius",0,0,2);
        consumption=b.defineInRange("anchorFePerTick",8,1,4096);
        minutes=b.comment("Real minutes after the last member leaves, including time the server is stopped. 0 pauses immediately.")
                .defineInRange("offlineUnloadMinutes",10,0,10080);
        b.pop();
    }
}
