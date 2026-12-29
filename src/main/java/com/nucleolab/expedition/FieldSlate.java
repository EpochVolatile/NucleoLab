package com.nucleolab.expedition;

import com.nucleolab.team.Access;

import com.nucleolab.physics.expedition.FieldPower;
import com.nucleolab.physics.radiation.Vec3d;
import com.nucleolab.radiation.RadiationField;
import java.util.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import static com.nucleolab.expedition.Expedition.*;

public final class FieldSlate extends Item {
    FieldSlate() { super(new Properties().stacksTo(1)); }

    static Component observe(ServerPlayer user,ItemStack stack) {
        if (!(user.getVehicle() instanceof Rover car) || user.isSpectator()) return say("needRide");
        if(!Access.ride(user,car,true))return Component.translatable("ops.nucleolab.access.read");
        if (!car.stationary()) return say("stop");
        var world=user.serverLevel();
        var line=Transect.read(stack);
        if (line==null) line=new Transect(world.dimension().location(),List.of());
        if (line.full()) return say("full");
        if (!world.dimension().location().equals(line.dimension())) return say("sameWorld");
        var at=car.blockPosition();
        if (!line.spaced(at)) return say("farther",FieldPower.SPACING);
        if (!car.observe()) return say("needPower",FieldPower.READING);
        // The shared model sees the installed generator as well as the environment.
        var probe=new Vec3d(car.getX(),car.getY()+1.5,car.getZ());
        double rate=RadiationField.at(world,probe).total();
        var observation=new Transect.Point(at,world.getGameTime(),rate);
        line=line.add(observation);
        car.transmit(user,observation);
        stack.set(LINE.get(),line);
        if (line.full()) award(user,"survey");
        return say("reading",line.points().size(),at.getX(),at.getY(),at.getZ(),format(rate));
    }
    public static String format(double rate) { return String.format(Locale.ROOT,"%.3f",rate); }

    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand) {
        var stack=player.getItemInHand(hand);
        if (player instanceof ServerPlayer user && !player.isSpectator())
            user.displayClientMessage(observe(user,stack),true);
        return InteractionResultHolder.sidedSuccess(stack,level.isClientSide);
    }
    @Override public void appendHoverText(ItemStack stack,TooltipContext context,List<Component> lines,TooltipFlag flag) {
        var line=Transect.read(stack);
        if (line!=null) {
            lines.add(Component.literal(line.dimension().toString()));
            int n=0;
            for (var point:line.points()) {
                var at=point.pos();
                lines.add(say("reading",++n,at.getX(),at.getY(),at.getZ(),format(point.rate())));
            }
        }
        lines.add(say(line!=null && line.full() ? "full" : "tip.slate"));
    }
}
