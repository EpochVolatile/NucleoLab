package com.nucleolab.orbital;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.nucleolab.facility.*;
import com.nucleolab.physics.orbital.SkySurvey.Watch;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.*;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.registries.*;
import static com.nucleolab.NucleoLab.*;

/** No client classes, dimension registration, or per-world caches. */
public final class Orbit {
    private Orbit(){}
    public static final DeferredBlock<ResearchConsole> BRIDGE=block("orbital_console",()->
            new ResearchConsole(OrbitalModels.helm(),()->Orbit.UNIT.get()));
    public static final DeferredBlock<Sculpture> PANEL=block("titanium_leaf",()->new Sculpture(OrbitalModels.panel()));
    public static final DeferredBlock<Sculpture> SPAR=block("radiator_spar",()->new Sculpture(OrbitalModels.spar()));
    public static final DeferredBlock<Sculpture> REACTOR=block("orbital_heat_pipe",()->new Sculpture(OrbitalModels.pipe()));
    public static final DeferredBlock<Sculpture> BEARING=block("docking_bearing",()->new Sculpture(OrbitalModels.bearing(),10));
    public static final DeferredBlock<Sculpture> MANIFOLD=block("radiator_manifold",()->new Sculpture(OrbitalModels.manifold(),13));
    public static final DeferredBlock<Sculpture> HEAD=block("orbital_hpge_head",()->new Sculpture(OrbitalModels.hpge()));
    public static final DeferredBlock<Beacon.Block> GROWER=block("orbital_crucible",()->new Beacon.Block(OrbitalModels.grower()));
    public static final DeferredBlock<Beacon.Block> SENSOR=block("burst_monitor",()->new Beacon.Block(OrbitalModels.sensor()));
    public static final DeferredBlock<Beacon.Block> DRIVE=block("xenon_ion_optics",()->new Beacon.Block(OrbitalModels.drive()));
    public static final DeferredBlock<Beacon.Block> DOCK=block("rover_coupler",()->new Beacon.Block(OrbitalModels.dock()));
    public static final DeferredBlock<Beacon.Block> HUB=block("spin_hub",()->new Beacon.Block(OrbitalModels.hub()));
    public static final Supplier<BlockEntityType<Helm>> UNIT=ENTITIES.register("orbital_console",()->
            BlockEntityType.Builder.of(Helm::new,BRIDGE.get()).build(null));
    public static final Supplier<BlockEntityType<Beacon>> SIGNAL=ENTITIES.register("orbital_optics",()->
            BlockEntityType.Builder.of(Beacon::new,GROWER.get(),SENSOR.get(),DRIVE.get(),DOCK.get(),HUB.get()).build(null));
    public static final Supplier<MenuType<BridgeMenu>> MENU=MENUS.register("orbital_console",()->
            new MenuType<>(BridgeMenu::new,FeatureFlags.VANILLA_SET));
    public static final DeferredItem<Item> GE=sample("orbital_germanium");
    public static final DeferredItem<Item> DRAWING=sample("isolation_blueprint");
    public static final DeferredItem<Item> GEM=sample("flight_specimen");
    public static final DeferredItem<StarChart> CHART=ITEMS.register("orbital_sky_chart",StarChart::new);
    private static final Codec<Watch> RECORD=RecordCodecBuilder.create(i->i.group(
            Codec.intRange(0,1_000_000).fieldOf("watch").forGetter(Watch::number),
            Codec.BOOL.fieldOf("deep").forGetter(Watch::deep)
    ).apply(i,Watch::new));
    public static final Supplier<DataComponentType<Watch>> SKY=COMPONENTS.register("sky_watch",()->
            DataComponentType.<Watch>builder().persistent(RECORD).networkSynchronized(ByteBufCodecs.fromCodec(RECORD)).build());
    private static DeferredItem<Item> sample(String key){
        return ITEMS.register(key,()->new Item(new Item.Properties()){
            @Override public void appendHoverText(ItemStack s,TooltipContext c,java.util.List<Component> lines,TooltipFlag f){
                lines.add(text("tip."+key).withStyle(net.minecraft.ChatFormatting.AQUA));
                var label=s.get(com.nucleolab.museum.Museum.STAMP.get());
                if(label!=null && label.valid()){lines.add(label.values());lines.add(label.credit());}
            }
        });
    }
    public static ModConfigSpec.BooleanValue altitude, fuel, propellant, settling, lockout, identification;
    public static void configure(ModConfigSpec.Builder b){
        b.push("orbital");
        altitude=b.comment("Require an Overworld bridge at Y >= 180 or any End site for survival research.")
                .define("requireOrbitalSite",true);
        fuel=b.comment("Debit a real microgrid drawer and carbide rods. Off supplies classroom power.")
                .define("requireDrawerAndPower",true);
        propellant=b.comment("Consume liquid xenon bottles in metered ion burns.")
                .define("requireXenon",true);
        settling=b.comment("Pause crystal work during station keeping and vibration decay.")
                .define("requireCoast",true);
        lockout=b.comment("Require a manual restart after repair. Off still prevents operation with missing parts.")
                .define("manualReset",true);
        identification=b.comment("Manual observations require identification of an incoming positron candidate. Automation tags it automatically.")
                .define("identifyTrack",true);
        b.pop();
    }
    public static void register(IEventBus bus){bus.addListener(Helm::ports);}
    public static MutableComponent text(String key,Object... args){return Component.translatable("orbit.nucleolab."+key,args);}
}
