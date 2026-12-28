package com.nucleolab.reactor;

import com.nucleolab.NucleoLab;
import com.nucleolab.physics.reactor.ReactorCellType;
import com.nucleolab.physics.reactor.ReactorGrid;
import com.nucleolab.physics.reactor.ReactorState;
import com.nucleolab.physics.reactor.XenonPoisonModel;
import com.nucleolab.physics.reactor.XenonPoisonModel.Lesson;
import io.netty.handler.codec.DecoderException;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SyncReactorTelemetryPayload(BlockPos pos, ReactorState state, PoolStructure structure,
                                          double insertion, boolean interlock, double fePerTick,
                                          boolean xenonEnabled, Lesson xenon)
        implements CustomPacketPayload {
    public static final Type<SyncReactorTelemetryPayload> TYPE = new Type<>(NucleoLab.id("reactor_telemetry"));
    public static final StreamCodec<FriendlyByteBuf, SyncReactorTelemetryPayload> CODEC =
            StreamCodec.of(SyncReactorTelemetryPayload::write, SyncReactorTelemetryPayload::read);

    @Override public Type<SyncReactorTelemetryPayload> type() { return TYPE; }

    private static void write(FriendlyByteBuf buf, SyncReactorTelemetryPayload p) {
        buf.writeBlockPos(p.pos);
        var s = p.state;
        buf.writeDouble(s.neutronFlux()).writeDouble(s.delayedPrecursor()).writeDouble(s.keff())
                .writeDouble(s.coreTempKelvin()).writeDouble(s.thermalPowerMW()).writeDouble(s.cherenkovIntensity())
                .writeBoolean(s.scramActive()).writeBoolean(s.waterCovered());
        buf.writeUtf(s.statusCode(), 32);
        buf.writeByte(p.structure.size());
        p.structure.grid().cells().forEach(buf::writeEnum);
        buf.writeEnum(p.structure.fault()).writeBlockPos(p.structure.location());
        buf.writeDouble(p.insertion).writeBoolean(p.interlock).writeDouble(p.fePerTick);
        buf.writeBoolean(p.xenonEnabled);
        if (p.xenonEnabled) {
            var lesson = p.xenon;
            buf.writeDouble(lesson.state().iodine()).writeDouble(lesson.state().xenon()).writeEnum(lesson.phase());
            buf.writeDouble(lesson.highFlux()).writeDouble(lesson.atDrop()).writeDouble(lesson.peak()).writeDouble(lesson.exposure());
        }
    }

    private static SyncReactorTelemetryPayload read(FriendlyByteBuf buf) {
        var pos = buf.readBlockPos();
        var state = new ReactorState(buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readDouble(), buf.readDouble(), buf.readBoolean(), buf.readBoolean(), buf.readUtf(32));
        int size = buf.readUnsignedByte();
        if (size < 3 || size > 5) throw new DecoderException("Invalid pool size");
        var cells = new ArrayList<ReactorCellType>(size * size);
        for (int i = 0; i < size * size; i++) cells.add(buf.readEnum(ReactorCellType.class));
        var structure = new PoolStructure(size, new ReactorGrid(size, cells), buf.readEnum(PoolStructure.Fault.class), buf.readBlockPos());
        double insertion = buf.readDouble();
        boolean interlock = buf.readBoolean();
        double fe = buf.readDouble();
        boolean enabled = buf.readBoolean();
        var lesson = enabled ? new Lesson(new XenonPoisonModel.State(buf.readDouble(), buf.readDouble()),
                buf.readEnum(XenonPoisonModel.Phase.class), buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readDouble()) : Lesson.EMPTY;
        return new SyncReactorTelemetryPayload(pos, state, structure, insertion, interlock, fe, enabled, lesson);
    }
}
