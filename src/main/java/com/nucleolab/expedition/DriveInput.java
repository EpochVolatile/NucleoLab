package com.nucleolab.expedition;

import com.nucleolab.team.Access;

import com.nucleolab.NucleoLab;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/** A short-lived command from the driver. Never carries coordinates, speed, FE or a passenger index. */
public record DriveInput(int vehicle, int forward, int left, boolean brake) implements CustomPacketPayload {
    public static final Type<DriveInput> TYPE = new Type<>(NucleoLab.id("rover_control"));
    public static final StreamCodec<FriendlyByteBuf,DriveInput> CODEC=StreamCodec.of(
            (buf,v)->buf.writeVarInt(v.vehicle).writeByte(v.forward).writeByte(v.left).writeBoolean(v.brake),
            buf->new DriveInput(buf.readVarInt(),buf.readByte(),buf.readByte(),buf.readBoolean()));

    @Override public Type<DriveInput> type() { return TYPE; }
    public boolean apply(ServerPlayer user) {
        if(user.getVehicle() instanceof com.nucleolab.ocean.Icebreaker boat)return boat.command(user,this);
        if (!(user.getVehicle() instanceof Rover car) || car.getId()!=vehicle || car.isRemoved()
                || car.getFirstPassenger()!=user || !user.isAlive() || user.isSpectator()
                || !Access.ride(user,car,true) || user.level()!=car.level() || user.containerMenu!=user.inventoryMenu
                || forward < -1 || forward > 1 || left < -1 || left > 1) return false;
        car.drive(user,this);
        return true;
    }
}
