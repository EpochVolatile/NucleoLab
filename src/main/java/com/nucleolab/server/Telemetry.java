package com.nucleolab.server;

import com.nucleolab.NucleoLab;
import com.nucleolab.climate.*;
import com.nucleolab.expedition.Rover;
import com.nucleolab.ocean.Icebreaker;
import com.nucleolab.field.ProcessUnit;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.fusion.TokamakControllerBlockEntity;
import com.nucleolab.fusionlab.*;
import com.nucleolab.ic.ControlRoomConsoleBlockEntity;
import com.nucleolab.grid.*;
import com.nucleolab.light.Feed;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.oncology.*;
import com.nucleolab.physics.climate.Dispatch;
import com.nucleolab.physics.expedition.Traverse;
import com.nucleolab.plant.*;
import com.nucleolab.power.SteamTurbineBlock;
import com.nucleolab.radiation.RadiationContent;
import com.nucleolab.reactor.PoolReactorControllerBlockEntity;
import com.nucleolab.team.*;
import com.nucleolab.team.AccessPolicy.Right;
import java.util.Locale;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** The probe carries no coordinates. Resolve the player's current line of sight on the
 * server and return public instruments only. Never expose a patient's chart or inventory. */
public final class Telemetry {
    private Telemetry() {}
    public record Probe() implements CustomPacketPayload {
        public static final Type<Probe> TYPE=new Type<>(NucleoLab.id("look"));
        public static final Probe REQUEST=new Probe();
        @Override public Type<Probe> type(){return TYPE;}
    }

    public record Card(BlockPos pos,int entity,Right right,Component name,Component first,
                       Component second,Component access) implements CustomPacketPayload {
        public static final Type<Card> TYPE=new Type<>(NucleoLab.id("instrument"));
        private static final StreamCodec<RegistryFriendlyByteBuf,Component> TEXT=ComponentSerialization.STREAM_CODEC;
        public static final StreamCodec<RegistryFriendlyByteBuf,Card> CODEC=StreamCodec.of((buf,c)->{
            buf.writeBlockPos(c.pos);
            buf.writeVarInt(c.entity);
            buf.writeEnum(c.right);
            TEXT.encode(buf,c.name);
            TEXT.encode(buf,c.first);
            TEXT.encode(buf,c.second);
            TEXT.encode(buf,c.access);
        },buf->new Card(buf.readBlockPos(),buf.readVarInt(),buf.readEnum(Right.class),
                TEXT.decode(buf),TEXT.decode(buf),TEXT.decode(buf),TEXT.decode(buf)));
        @Override public Type<Card> type(){return TYPE;}
    }

    /** Per-connection transient state. No SavedData entries or static player references. */
    public static final class Display {
        private int received, requested;
        private boolean started;
        private Card card;
        private java.lang.ref.WeakReference<BlockEntity> instrument;

        /** Subtract ticks so the normal signed counter wrap neither freezes probes nor extends a reading. */
        public boolean request(int tick, int interval) {
            int elapsed = tick - requested;
            if (started && elapsed >= 0 && elapsed < interval) return false;
            started = true;
            requested = tick;
            return true;
        }

        public Card current(int tick) {
            int age = tick - received;
            return age >= 0 && age < 16 ? card : null;
        }

        public void receive(Level level, int tick, Card reply) {
            received = tick;
            card = reply;
            instrument = null;
            if (reply.entity() != 0) return;
            var base = target(level, reply.pos());
            if (base == null || !reply.name().equals(level.getBlockState(base).getBlock().getName())) {
                card = null;
                return;
            }
            var be = level.getBlockEntity(base);
            if (be != null) instrument = new java.lang.ref.WeakReference<>(be);
        }

        /** A stable coordinate can change its instrument, including to a new instance of the same type. */
        public Card at(Level level, BlockPos hit, int tick) {
            var reply = current(tick);
            if (reply == null || reply.entity()!=0 || !reply.pos().equals(hit)) return null;
            var base = target(level, hit);
            if (base == null) return null;
            if (instrument == null)
                return reply.name().equals(level.getBlockState(base).getBlock().getName()) ? reply : null;
            var be = instrument.get();
            return be != null && !be.isRemoved() && level.getBlockEntity(base) == be ? reply : null;
        }
    }

    /** Mirrors the server's upper-part lookup without loading a neighbouring chunk. */
    public static BlockPos target(Level level, BlockPos hit) {
        if (!level.isLoaded(hit)) return null;
        var state = level.getBlockState(hit);
        if (!BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace().equals(NucleoLab.MODID)) return null;
        var base = Access.base(state, hit);
        return level.isLoaded(base) ? base : null;
    }
    public static final Supplier<AttachmentType<Display>> DISPLAY=NucleoLab.ATTACHMENTS.register(
            "telemetry",()->AttachmentType.builder(Display::new).build());
    public static void register(IEventBus bus){bus.addListener(Telemetry::payloads);}
    private static void payloads(RegisterPayloadHandlersEvent event){
        var net=event.registrar("1");
        net.playToServer(Probe.TYPE,StreamCodec.unit(Probe.REQUEST),(q,context)->{
            if(!(context.player() instanceof ServerPlayer player))return;
            var display=player.getData(DISPLAY);
            if(!player.isAlive() || !display.request(player.tickCount, 4))return;
            var card=read(player);
            if(card!=null)PacketDistributor.sendToPlayer(player,card);
        });
        net.playToClient(Card.TYPE,Card.CODEC,(card,context)->{
            var display=context.player().getData(DISPLAY);
            display.receive(context.player().level(),context.player().tickCount,card);
        });
    }
    private static Component msg(String key,Object... args){return Component.translatable("ops.nucleolab.hud."+key,args);}
    private static Component format(String template,Object... values){return Component.literal(String.format(Locale.ROOT,template,values));}
    private static boolean engineer(net.minecraft.world.entity.Entity e){
        return e instanceof net.minecraft.world.entity.npc.Villager v && com.nucleolab.engineering.Crew.engineer(v);
    }
    private static Component status(boolean active){return msg(active?"live":"idle");}
    private static Component access(Access.View v,Right right){
        // Minecraft normalises nested unstyled literal arguments to plain strings.
        Object name=!v.team().isEmpty()?v.team():v.owner()!=null?v.label():v.who();
        return msg("access",name,right==Right.READ?msg("readonly"):v.name());
    }
    public static Card read(ServerPlayer p){
        var l=p.serverLevel();
        double range=Math.min(6,p.blockInteractionRange());
        var eye=p.getEyePosition();
        var end=eye.add(p.getLookAngle().scale(range));
        if(LoadedArea.missing(l,BlockPos.containing(eye),BlockPos.containing(end))!=null)return null;
        var hit=p.pick(range,1,false);
        var stop=hit.getLocation();
        var entity=ProjectileUtil.getEntityHitResult(p,eye,stop,new AABB(eye,stop).inflate(1),
                e->(Rover.fromHit(e)!=null || Icebreaker.fromHit(e)!=null || engineer(e)) && e.isPickable(),eye.distanceToSqr(stop));
        if(entity!=null && entity.getEntity() instanceof net.minecraft.world.entity.npc.Villager worker
                && engineer(worker) && p.canInteractWithEntity(worker,0)){
            boolean assigned=com.nucleolab.engineering.Crew.assigned(worker);
            boolean user=com.nucleolab.engineering.Crew.allowed(p,worker);
            return new Card(worker.blockPosition(),worker.getId(),user?Right.WRITE:Right.READ,
                    com.nucleolab.engineering.Crew.name(worker),com.nucleolab.engineering.Crew.title(worker),
                    user?com.nucleolab.engineering.Crew.workHint(worker):Component.empty(),
                    com.nucleolab.engineering.Engineering.msg(assigned?user?"contract":"visitor":"free"));
        }
        var ship=entity==null?null:Icebreaker.fromHit(entity.getEntity());
        if(ship!=null && p.canInteractWithEntity(entity.getEntity(),0)){
            var v=Access.inspect(p,ship);
            var right=v.right();
            return new Card(ship.blockPosition(),ship.getId(),right,ship.getName(),right==Right.HIDDEN?msg("locked"):ship.powerLine(),
                    right==Right.HIDDEN?Component.empty():ship.seabed(),access(v,right));
        }
        var r=entity==null?null:Rover.fromHit(entity.getEntity());
        if(r!=null && p.canInteractWithEntity(entity.getEntity(),0)){
            var v=Access.inspect(p,r);
            var right=v.right();
            Component first=right==Right.HIDDEN?msg("locked"):format("%.1f km/h   ·   %d FE",Traverse.kph(r.speed()),r.charge());
            Component second=right==Right.HIDDEN?Component.empty():msg("range",(int)Traverse.nominalRange(r.charge(),r.getPassengers().size()));
            if(right!=Right.HIDDEN&&r.attachmentCount()>0)second=r.kitSummary();
            return new Card(r.blockPosition(),r.getId(),right,r.getName(),first,second,access(v,right));
        }
        if(!(hit instanceof BlockHitResult b) || hit.getType()!=HitResult.Type.BLOCK)return null;
        return block(p,b.getBlockPos());
    }

    static Card block(ServerPlayer p,BlockPos hit){
        var level=p.serverLevel();
        var pos=Access.base(level,hit);
        if(!level.isLoaded(pos))return null;
        var state=level.getBlockState(pos);
        if(!BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace().equals(NucleoLab.MODID))return null;
        var be=level.getBlockEntity(pos);
        var view=Access.inspect(p,pos);
        Right right=Access.right(p,pos);
        Component first=msg("locked"),second=Component.empty();
        if(right!=Right.HIDDEN){
            var lines=lines(p,pos,be);
            if(lines==null)return null;
            first=lines.first;
            second=lines.second;
        }
        return new Card(hit.immutable(),0,right,state.getBlock().getName(),first,second,access(view,right));
    }
    private record Lines(Component first,Component second){}
    private static Lines lines(ServerPlayer player,BlockPos pos,BlockEntity be){
        if(be instanceof com.nucleolab.oncology.Station.Unit bench && bench.getBlockState().is(com.nucleolab.oncology.Clinic.BENCH.get()))
            return new Lines(com.nucleolab.xfel.Xfel.text("charts",bench.charts()),com.nucleolab.xfel.Xfel.text("qc"));
        if(be instanceof com.nucleolab.facility.Instrument lab)return new Lines(lab.first(),lab.second());
        if(be instanceof com.nucleolab.ocean.OpticalLine sensor)return new Lines(sensor.status(),sensor.detail());
        var level=player.serverLevel();
        var block=level.getBlockState(pos);
        var standby=Component.translatable("ops.nucleolab.standby");
        var dose=msg("dose",format("%.2f",player.getData(RadiationContent.RADIATION).rate().total()));
        if(be instanceof com.nucleolab.sample.NuclideAnalyzerBlockEntity analyzer){
            var sample=analyzer.samples().getStackInSlot(0).get(com.nucleolab.sample.SampleContent.COMPONENT.get());
            var first=msg(sample==null?"load_sample":sample.identified()?"identified":"assay");
            return new Lines(first,com.nucleolab.team.Progression.calibration.getAsBoolean()
                    ?Collective.text(com.nucleolab.metrology.InstrumentService.current(analyzer)?"checked":"analyzer"):dose);
        }
        if(be instanceof com.nucleolab.light.HandTorch.Clock clock)
            return new Lines(format("%d s",clock.secondsLeft()),msg(clock.secondsLeft()>0?"wick":"out"));
        if(be instanceof com.nucleolab.orbital.Beacon b)return new Lines(status(b.active()),msg("bridge"));
        if(be instanceof com.nucleolab.xfel.Stage s)return new Lines(status(s.recent()),s.recent()?format("%d fs",s.fs()):msg("pulse"));
        if(be instanceof com.nucleolab.expedition.Outpost o)return new Lines(status(o.active()),format("%d FE",o.charge()));
        if(be instanceof com.nucleolab.power.EnergyBufferBlock.Entity buffer){
            var storage=buffer.storage();
            return new Lines(format("%d / %d FE",storage.getEnergyStored(),storage.getMaxEnergyStored()),msg("buffer"));
        }
        if(be instanceof com.nucleolab.power.HeatExchangerBlock.Entity exchanger){
            var tank=exchanger.tank();
            return new Lines(format("%d / %d mB",tank.getFluidAmount(),tank.getCapacity()),msg(tank.isEmpty()?"fill":"steam"));
        }
        if(be instanceof com.nucleolab.particle.ElectromagnetCoilBlock.Entity coil)
            return new Lines(msg("field",coil.signedPower()),msg("coil"));
        if(be instanceof com.nucleolab.frontier.NuclearTrophyBlockEntity trophy)
            return new Lines(msg("display",trophy.hologramMode()),msg("cycle"));
        if(be instanceof com.nucleolab.radiation.CalibrationSourceBlock.Emitter)
            return new Lines(dose,msg(block.is(RadiationContent.GAMMA.get())?"standard":"attenuate"));
        if(be instanceof com.nucleolab.fuel.VitrifiedWasteBlock.Sealed)return new Lines(dose,msg("waste"));
        if(be instanceof PressurizerBlockEntity pr)return new Lines(format("%.2f MPa",pr.pressureMPa()),msg("level",Math.round(pr.levelFraction()*100)));
        if(be instanceof CrdmDriveBlockEntity drive)return new Lines(msg("rods",Math.round(drive.insertion()*100)),drive.scrammed()?msg("scram"):dose);
        if(be instanceof ProcessHeatReformerBlockEntity heat)return new Lines(format("%.0f K · %.1f MW",heat.outletK(),heat.processHeatMW()),
                heat.storedHydrogen()>=heat.inventory().getSlotLimit(0)?msg("collect"):format("H₂ × %d",heat.storedHydrogen()));
        if(be instanceof CoolantPipeBlockEntity pipe)return new Lines(status(pipe.flowSpeed()>0),msg("flow_index",format("%.2f",pipe.flowSpeed())));
        if(be instanceof CoolantPumpBlockEntity pump)return new Lines(status(pump.rpm()>0),format("%.0f rpm",pump.rpm()));
        if(be instanceof OnlineRefuelMachineBlockEntity fuel)return new Lines(msg("reload",fuel.refuelCount()),msg("spent",Math.round(fuel.fuelDepletion()*100)));
        if(be instanceof FreezePlugBlockEntity plug)return new Lines(msg(plug.melted()?"melted":"solid"),msg("level",Math.round(plug.drainFill()*100)));
        if(be instanceof CondenserBasinBlockEntity basin)return new Lines(status(basin.plumeIntensity()>0),msg("plume",Math.round(basin.plumeIntensity()*100)));
        if(be instanceof ClimateUnit unit&&unit.kind==com.nucleolab.climate.ClimateContent.Kind.PODIUM){
            var observation=com.nucleolab.town.TownBook.get(level).reading(level,pos);
            return new Lines(observation.first(),observation.second());
        }
        if(be instanceof com.nucleolab.light.LightPoint lamp){
            var now=level.getGameTime();
            return new Lines(com.nucleolab.town.Town.text(lamp.certified(now)?"verified":"ordinary"),
                    com.nucleolab.town.Town.text(lamp.street()&&!lamp.requested()?"wait":"credit",lamp.remaining(now)));
        }
        if(be instanceof com.nucleolab.museum.Cabinet c){
            var h=com.nucleolab.team.Collective.ledger(level,player.getUUID());
            int wing=1<<(int)((level.getGameTime()/60)%5);
            return new Lines(c.first(),level.getGameTime()%60<20?c.second():com.nucleolab.team.Collective.text("wing"+wing,
                    (h.wings()&wing)!=0&&com.nucleolab.team.Progression.exhibits.getAsBoolean()?"◆":"◇"));
        }
        if(be instanceof com.nucleolab.engineering.Works works)return new Lines(works.first(),works.second());
        if(be instanceof com.nucleolab.expedition.KiloDock dock)return new Lines(dock.first(),dock.second());
        if(be instanceof com.nucleolab.hv.LineEntity line)return new Lines(line.first(),line.second());
        if(be instanceof PoolReactorControllerBlockEntity core){
            var s=core.state();
            var heat=format("%.2f MW   ·   %.1f K",s.thermalPowerMW(),s.coreTempKelvin());
            if(core.screened())heat=heat.copy().append(com.nucleolab.xfel.Xfel.text("clad"));
            return new Lines(heat,
                    core.standby()?standby:!core.assembled() && core.structure()!=null?core.structure().diagnosis():
                            s.scramActive()?msg("scram"):format("k_eff  %.4f",s.keff()));
        }
        if(be instanceof PlantReactorControllerBlockEntity plant){
            if(plant.standby())return new Lines(standby,dose);
            var fault=plant.fault();
            return new Lines(format("%.2f MW   ·   %.1f K",plant.liveThermalPowerMW(),plant.liveCoreTempK()),
                    fault!=null?msg("missing",fault.pos().toShortString()):
                    plant.isScramLatched()?msg("scram"):
                            format("k_eff  %.4f   ·   %.2f MPa",plant.liveKeff(),plant.livePressureMPa()));
        }
        if(be instanceof TokamakControllerBlockEntity c){
            var s=c.state();
            return new Lines(format("%.2f MW   ·   %.1f keV",s.fusionPowerMW(),s.temperatureKeV()),
                    c.standby()?standby:format("Q   %.2f",s.gainQ()));
        }
        if(be instanceof FusionConsole panel){
            if(panel.standby())return new Lines(standby,dose);
            var rig=panel.installation();
            if(rig!=null && !rig.ready()){
                var location=new BlockPos(rig.read(9),rig.read(10),rig.read(11));
                String code=switch(rig.read(8)){
                    case 2->"disabled";
                    case 3->"supply";
                    case 5->"facing";
                    default->"missing";
                };
                return new Lines(msg(code,location.toShortString()),dose);
            }
            if(panel instanceof FusionFacilityControllerBlockEntity magnetic){
                var s=magnetic.state();
                var plasma=format("%.2f MW   ·   %.1f keV",s.fusionPowerMW(),s.temperatureKeV());
                if(magnetic.screenedTicks()>0)plasma=plasma.copy().append(com.nucleolab.xfel.Xfel.text("hts",(magnetic.screenedTicks()+19)/20));
                return new Lines(plasma,
                        format("Q plasma %.2f   ·   Q wall %.2f",s.qPlasma(),s.qWall()));
            }
            if(panel instanceof LaserIcfControllerBlockEntity laser){
                var shot=laser.lastShot();
                return new Lines(format("%.2f MJ  →  %.2f MJ",shot.laserEnergyMJ(),shot.fusionYieldMJ()),
                        format("Q target %.2f   ·   Q wall %.2f",shot.qTarget(),shot.qWall()));
            }
            if(panel instanceof ZPinchControllerBlockEntity pinch){
                var shot=pinch.lastShot();
                return new Lines(format("%.1f MA   ·   %.2f MJ",shot.peakCurrentMA(),shot.fusionYieldMJ()),
                        format("Q wall %.2f   ·   %d FE",shot.qWall(),pinch.energy().getEnergyStored()));
            }
            if(panel instanceof CraftPlatformControllerBlockEntity platform){
                var s=platform.result();
                return new Lines(format("%.1f MW/m²   ·   %.0f K",s.divertorHeatFluxMWm2(),s.divertorPeakTempK()),
                        format("TBR  %.2f",s.tritiumBreedingRatio()));
            }
        }
        if(be instanceof ControlRoomConsoleBlockEntity room){
            if(room.standby())return new Lines(standby,dose);
            return new Lines(format("%.2f MW   ·   %.2f µSv/h",room.facilityPowerMW(),room.maxArmMicroSvH()),
                    room.facilityTripped() || room.rpsScram()?msg("scram"):status(room.facilityRunning()));
        }
        if(be instanceof Inverter i){
            return new Lines(format("%d / %d FE   ·   %.1f FE/t",i.bankCharge(),i.bankCapacity(),i.lastDelivery()/(double)Dispatch.PERIOD),
                    i.standby()?standby:Grid.say("state."+i.state().ordinal()));
        }
        if(be instanceof Frame f)return new Lines(format("%d / %d FE",f.stored(),f.capacity()),msg("drawers",f.count()));
        if(be instanceof Branch tap)return new Lines(msg("flow",tap.meter()),tap.loadBank()?Grid.say("test",Dispatch.testRate(tap.setting())):Grid.say("lane."+tap.setting()));
        if(be instanceof AnchorEntity a){
            var mode=Component.translatable("ops.nucleolab.anchor."+a.state().name().toLowerCase(Locale.ROOT));
            int count=AnchorBook.get(level.getServer()).tickets(level,pos);
            return new Lines(mode,msg("ticket",Operations.consumption.getAsInt(),count));
        }
        if(be instanceof Feed f)return new Lines(format("%d FE",f.input(null).getEnergyStored()),
                f.standby()?standby:msg("lamps",f.demand()));
        if(be instanceof SteamTurbineBlock.Entity t)return new Lines(format("%d FE",t.output().getEnergyStored()),dose);
        if(be instanceof ClimateUnit c)return new Lines(format("CO₂   %.1f ppm",ClimateData.get(level).ppm()),
                c.standby()?standby:c.automationEnergy()!=null?format("%d FE",c.energy()):dose);
        if(be instanceof Station.Unit u && block.is(Clinic.FAN.get())){
            var air=RoomAir.read(level,player.blockPosition());
            return new Lines(format("Rn   %.1f Bq/m³",air.concentration()),msg(u.powered()?"fan":"fan_off"));
        }
        if(be instanceof ProcessUnit m){
            var power=m.port();
            return new Lines(power==null?dose:format("%d FE",power.getEnergyStored()),
                    m.fluid()!=null?msg("water",m.water()):msg("signal",m.comparator()));
        }
        if(be instanceof HallConsole desk){
            if(desk.standby())return new Lines(standby,dose);
            var c=desk.linkedFacility()==null?desk:desk.remoteMachine(player);
            if(c==null)return new Lines(msg("unlinked"),dose);
            if(c.hallReading(0)==HallConsole.MISSING)return new Lines(msg("missing",new BlockPos(c.hallReading(1),
                    c.hallReading(2),c.hallReading(3)).toShortString()),dose);
            if(c.hallReading(0)==HallConsole.STOPPED)return new Lines(msg("halted"),dose);
            if(c.hallReading(0)==HallConsole.INCOMPLETE)return new Lines(msg("incomplete"),dose);
            return new Lines(status(c.running()),dose);
        }
        if(be instanceof LabMachine || be instanceof Station.Unit || block.is(Clinic.DESK.get()) || block.is(Clinic.FLASH.get())){
            int filled=0;
            if(be instanceof LabMachine m && m.inventory().getSlots()>0){
                var slots=m.inventory();
                for(int i=0;i<slots.getSlots();i++)if(!slots.getStackInSlot(i).isEmpty())filled++;
                return new Lines(msg("trays",filled,slots.getSlots()),msg("guide"));
            }
            return new Lines(dose,msg("guide"));
        }
        if(block.is(Grid.BUS.get()))return new Lines(msg("bus"),dose);
        return null;
    }
}
