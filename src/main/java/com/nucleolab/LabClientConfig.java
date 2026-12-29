package com.nucleolab;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Configuration declarations are safe on both distributions. Only clients consume the values. */
public final class LabClientConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec.BooleanValue GEIGER = BUILDER.define("geigerEnabled", true);
    public static final ModConfigSpec.DoubleValue CLICK_VOLUME =
            BUILDER.defineInRange("geigerVolume", 0.20, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue MACHINE_VOLUME =
            BUILDER.defineInRange("facilityVolume", 0.35, 0.0, 1.0);
    public record Channel(ModConfigSpec.BooleanValue enabled, ModConfigSpec.DoubleValue volume) {
        private Channel(String key,double gain) {
            this(BUILDER.define(key+"Enabled",true),BUILDER.defineInRange(key+"Volume",gain,0.0,1.0));
        }
        public float gain(){return enabled.get()?(float)(volume.get()*MACHINE_VOLUME.get()):0;}
    }
    public static final Channel TURBINE=new Channel("turbine",.86);
    public static final Channel IGNITION=new Channel("tokamak",.92);
    public static final Channel MOTOR=new Channel("roverMotor",1);
    public static final Channel BRAKE=new Channel("roverBrake",.82);
    public static final Channel MAINS=new Channel("transformer",.55);
    public static final ModConfigSpec.BooleanValue MOTION=BUILDER.define("machineMotion",true);
    public static final ModConfigSpec.BooleanValue TRACKS=BUILDER.define("eventHolograms",true);
    public static final ModConfigSpec.BooleanValue CHAMBERS = BUILDER.define("chamberEffects", true);
    public static final ModConfigSpec.IntValue RANGE = BUILDER.defineInRange("effectDistance", 40, 8, 96);
    public static final ModConfigSpec.IntValue DETAIL = BUILDER.comment("1 = low, 2 = normal, 3 = high")
            .defineInRange("effectDetail", 2, 1, 3);
    public static final ModConfigSpec.BooleanValue PARTICLES = BUILDER.define("ambientParticles", true);
    public enum Dock { TOP, LEFT, RIGHT }
    public static final ModConfigSpec.BooleanValue TELEMETRY = BUILDER
            .comment("Show a live instrument card while looking at a NucleoLab device.")
            .define("lookTelemetry", true);
    public static final ModConfigSpec.EnumValue<Dock> DOCK = BUILDER.defineEnum("telemetryPosition", Dock.TOP);
    public static final ModConfigSpec.BooleanValue DEFER = BUILDER
            .comment("Defer to Jade or WTHIT when present. Turn off to keep the card alongside their HUD.")
            .define("deferToProbeMods", true);
    public static final ModConfigSpec.BooleanValue PROJECTION=BUILDER.define("projectionEnabled",true);
    public static final ModConfigSpec.DoubleValue OPACITY=BUILDER.defineInRange("projectionOpacity",0.51,0.0,1.0);
    public static final ModConfigSpec.IntValue PROJECTION_RANGE=BUILDER.defineInRange("projectionDistance",112,16,192);
    public static final ModConfigSpec SPEC = BUILDER.build();
    private LabClientConfig() {}
}
