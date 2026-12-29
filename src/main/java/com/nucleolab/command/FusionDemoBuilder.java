package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.fusion.FusionContent;
import com.nucleolab.fusionlab.*;
import java.util.ArrayList;
import java.util.List;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.physics.fusionlab.FusionPlasmaFuel;
import com.nucleolab.physics.fusionlab.IcfPulseSimulator.LaserDriveMode;
import com.nucleolab.power.EnergyBufferBlock;
import com.nucleolab.power.PowerContent;
import com.nucleolab.radiation.RadiationContent;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.phys.AABB;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

/** Single source of geometry for the individual demonstrations and the park. */
final class FusionDemoBuilder {
    private final CommandSourceStack source;
    private final ServerPlayer player;
    private final ServerLevel level;
    final Direction forward;
    final Direction right;
    private final BlockPos origin;
    final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();

    FusionDemoBuilder(CommandSourceStack source) throws CommandSyntaxException {
        this.source = source;
        this.player = source.getPlayerOrException();
        this.level = player.serverLevel();
        this.forward = player.getDirection();
        this.right = forward.getClockWise();
        this.origin = player.blockPosition();
    }

    final List<FusionInstallation> stations = new ArrayList<>();
    private record Plaque(BlockPos position, String name, String chinese, String size) {}
    private final List<Plaque> signs = new ArrayList<>();

    static int iter(CommandSourceStack source) throws CommandSyntaxException {
        return new FusionDemoBuilder(source).demo(FusionDesign.ITER);
    }

    static int east(CommandSourceStack source) throws CommandSyntaxException {
        return new FusionDemoBuilder(source).demo(FusionDesign.EAST);
    }

    static int sparc(CommandSourceStack source) throws CommandSyntaxException {
        return new FusionDemoBuilder(source).demo(FusionDesign.SPARC);
    }

    static int jtext(CommandSourceStack source) throws CommandSyntaxException {
        return new FusionDemoBuilder(source).demo(FusionDesign.JTEXT);
    }

    static int stellarator(CommandSourceStack source) throws CommandSyntaxException {
        return new FusionDemoBuilder(source).demo(FusionDesign.W7X);
    }

    static int spherical(CommandSourceStack source) throws CommandSyntaxException {
        return new FusionDemoBuilder(source).demo(FusionDesign.ST);
    }

    static int rfp(CommandSourceStack source) throws CommandSyntaxException {
        return new FusionDemoBuilder(source).demo(FusionDesign.RFP);
    }

    static int mirror(CommandSourceStack source) throws CommandSyntaxException {
        return new FusionDemoBuilder(source).demo(FusionDesign.MIRROR);
    }

    static int laserIcf(CommandSourceStack source) throws CommandSyntaxException {
        return new FusionDemoBuilder(source).demo(FusionDesign.NIF);
    }

    static int zPinch(CommandSourceStack source) throws CommandSyntaxException {
        return new FusionDemoBuilder(source).demo(FusionDesign.Z);
    }

    static int craft(CommandSourceStack source) throws CommandSyntaxException {
        return new FusionDemoBuilder(source).demo(FusionDesign.CRAFT);
    }

    BlockPos at(int x, int y, int z) { return origin.relative(right, x).relative(forward, z).above(y); }
    void put(int x, int y, int z, Block block) { blocks.put(at(x,y,z), block.defaultBlockState()); }

    private int demo(FusionDesign design) {
        var site = new FusionInstallation(design, at(0,1,5), forward.getOpposite());
        var extent = bounds(design,true);
        int half = Math.max(design.width / 2 + 2, Math.max(-extent[0], extent[1]));
        int end = 5 + Math.max(design.depth, extent[2]);
        for (int z=2; z<=end; z++) for (int x=-half; x<=half; x++) {
            double edge=Math.hypot(Math.max(0,Math.abs(x)-half+4),Math.max(0,Math.max(6-z,z-end+4)));
            if(edge>4.5)continue;
            put(x,-1,z,edge>3.5?Blocks.POLISHED_DEEPSLATE:edge>2.5?Blocks.WAXED_CUT_COPPER:Blocks.SMOOTH_STONE);
        }
        station(site,right,false);
        return finish(design.id, site.controller, at(-2,1,3), half, end, extent[3]);
    }

    // Local min/max X, rear Z, top Y. The plaque and supply stand are at Z = -2.
    private static int[] bounds(FusionDesign design,boolean dressed) {
        int[] b = {-2,2,0,1};
        for (var p : design.draw().keySet()) {
            b[0]=Math.min(b[0],p.x());
            b[1]=Math.max(b[1],p.x());
            b[2]=Math.max(b[2],p.z());
            b[3]=Math.max(b[3],p.y());
        }
        if(dressed)CoilJackets.draw(design,new com.nucleolab.machine.Vault(Direction.NORTH,(x,y,z,state)->{
            if(y<1||z< -1)return;
            b[0]=Math.min(b[0],x);b[1]=Math.max(b[1],x);
            b[2]=Math.max(b[2],z);b[3]=Math.max(b[3],y);
        }));
        return b;
    }

    com.nucleolab.machine.Vault overlook(){
        return new com.nucleolab.machine.Vault(forward,(x,y,z,s)->{
            if(Math.abs(x)<=17&&z>=2&&z<=43)blocks.putIfAbsent(at(x,y,z),s);
        });
    }

    void station(FusionInstallation site, Direction side) {
        station(site,side,true);
    }

    void station(FusionInstallation site,Direction side,boolean park){
        for (var part : site.parts()) blocks.put(part.pos(), part.state());
        // Labels include the actual jacket in this bay. Larger teaching models
        // can extend further in standalone mode than in the two compact rows.
        var b=bounds(site.design,false);
        CoilJackets.draw(site.design,new com.nucleolab.machine.Vault(site.front.getOpposite(),(x,y,z,state)->{
            if(y<1||z< -1||z<1&&y<4)return;
            var pos=site.at(x,y,z);
            if(park){
                var delta=pos.subtract(origin);
                int a=delta.get(forward.getAxis())*forward.getAxisDirection().getStep();
                int u=Math.abs(delta.get(right.getAxis()));
                if(a<2||a>43||u<5||u>17||y>10)return;
                // Keep the decorative jackets within their own gallery bay.
                int bay=site.controller.subtract(origin).get(forward.getAxis())*forward.getAxisDirection().getStep();
                if((a<15?0:a<29?1:2)!=(bay<15?0:bay<29?1:2))return;
            }
            if(blocks.putIfAbsent(pos,state)==null){
                b[0]=Math.min(b[0],x);
                b[1]=Math.max(b[1],x);
                b[2]=Math.max(b[2],z);
                b[3]=Math.max(b[3],y);
            }
        }));
        blocks.put(site.controller, FusionInstallation.control(site.design).defaultBlockState()
                .setValue(HORIZONTAL_FACING, site.front));
        blocks.put(site.at(0,0,-1), PowerContent.BUFFER.get().defaultBlockState());
        plaque(site.controller.relative(site.front,2).relative(side,2),site.front,
                site.design.label,site.design.zh,(b[1]-b[0]+1)+"×"+(b[2]+3)+"×"+(b[3]+1));
        stations.add(site);
    }

    void plaque(BlockPos pos, Direction face, String label, String cn, String dimensions) {
        blocks.put(pos.below(), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
        blocks.put(pos, Blocks.OAK_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION,
                RotationSegment.convertToSegment(face)));
        signs.add(new Plaque(pos,label,cn,dimensions));
    }

    int finish(String id, BlockPos marker, BlockPos barrel, int half, int end, int top) {
        return finish(id,marker,barrel,half,half,end,top);
    }

    int finish(String id, BlockPos marker, BlockPos barrel, int left, int right, int end, int top) {
        if (barrel.getY()>origin.getY()) blocks.put(barrel.below(), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
        blocks.put(barrel, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        var hit = ScaleSites.obstruction(player, at(-left,0,2), at(right,top,end));
        if (hit != null) return blocked(hit);
        // Include foundations and overhangs in the preflight. Keep continuous solid ground.
        for (var it = blocks.keySet().iterator(); it.hasNext();) {
            var pos = it.next();
            if (pos.getY()<origin.getY() && PlannedPlacement.existingGround(level,pos)) {
                it.remove();
                continue;
            }
            if (!level.isInWorldBounds(pos) || !level.getWorldBorder().isWithinBounds(pos)
                    || !level.isLoaded(pos) || !level.mayInteract(player,pos)
                    || !level.getEntitiesOfClass(LivingEntity.class, new AABB(pos)).isEmpty()) return blocked(pos);
        }
        if (!PlannedPlacement.place(source,level,blocks)) return 0;
        return PlannedPlacement.finish(() -> {
            if (level.getBlockEntity(barrel) instanceof BarrelBlockEntity box) {
                box.setItem(0, GuideContent.NOTEBOOK.toStack());
                box.setItem(1, RadiationContent.GEIGER.toStack());
                box.setItem(2, new ItemStack(FusionContent.DEUTERIUM.get(), 16));
                box.setItem(3, new ItemStack(FusionContent.TRITIUM.get(), 16));
                box.setItem(4, new ItemStack(FusionContent.HELIUM3.get(), 16));
            }
            for (var sign : signs) {
                if (level.getBlockEntity(sign.position) instanceof SignBlockEntity board) {
                    var text = new SignText().setMessage(0, Component.literal(sign.name))
                            .setMessage(1, Component.literal(sign.chinese))
                            .setMessage(2, Component.literal(sign.size))
                            .setMessage(3, Component.literal(sign.chinese.equals("原型 / Ref.")?"Steve 1.8 m":"W/D/H 宽深高"))
                            .setColor(DyeColor.WHITE).setHasGlowingText(true);
                    board.setText(text,true);
                    board.setText(text,false);
                    board.setChanged();
                }
            }
            for (var station : stations) start(station);
            source.sendSuccess(() -> Component.translatable("command.nucleolab." + id,
                    marker.getX(), marker.getY(), marker.getZ()), false);
            if(id.equals("fusion_park")||id.equals("laser_icf_nif")||id.equals("craft_platform")){
                for(var d:new FusionDesign[]{FusionDesign.NIF,FusionDesign.CRAFT}){
                    if(!id.equals("fusion_park")&&!id.equals(d.id))continue;
                    var command="/nucleolab scale "+d.id+" size";
                    var link=Component.literal(command).withStyle(style->style
                            .withColor(net.minecraft.ChatFormatting.AQUA)
                            .withUnderlined(true)
                            .withClickEvent(new net.minecraft.network.chat.ClickEvent(
                                    net.minecraft.network.chat.ClickEvent.Action.SUGGEST_COMMAND,command)));
                    source.sendSuccess(()->Component.translatable("nucleolab.heat.visit."+d.id,link),false);
                }
            }
            return 1;
        });
    }

    private int blocked(BlockPos pos) {
        source.sendFailure(Component.translatable("command.nucleolab.blocked", pos.getX(), pos.getY(), pos.getZ()));
        return 0;
    }

    private void start(FusionInstallation site) {
        if (level.getBlockEntity(site.at(0,0,-1)) instanceof EnergyBufferBlock.Entity buffer) {
            var store = buffer.storage();
            while (store.receiveEnergy(store.getMaxEnergyStored(), false) > 0) { /* capped per transfer */ }
        }
        switch (level.getBlockEntity(site.controller)) {
            case LaserIcfControllerBlockEntity l -> l.triggerShot(LaserDriveMode.INDIRECT_HOHLRAUM, FusionPlasmaFuel.DT, 2.05, true);
            case ZPinchControllerBlockEntity z -> z.triggerPulse(24.0, 1.0, FusionPlasmaFuel.DT, true);
            case CraftPlatformControllerBlockEntity c -> c.configureAndEvaluate(52,15,1.2,true);
            case FusionFacilityControllerBlockEntity m -> {
                switch (site.design) {
                    case ITER -> m.configureForOperation(FusionPlasmaFuel.DT,5.3,50,1,1,40);
                    case EAST -> m.configureForOperation(FusionPlasmaFuel.DD,3.5,25,.7,1,1050);
                    case SPARC -> m.configureForOperation(FusionPlasmaFuel.DT,11.8,25,1.8,1,35);
                    case JTEXT -> m.configureForOperation(FusionPlasmaFuel.DD,3,12,.5,1,8);
                    case ST -> m.configureForOperation(FusionPlasmaFuel.DD,1.15,18,1.1,1,10);
                    case W7X -> m.configureForOperation(FusionPlasmaFuel.DD,3,35,1,1,30);
                    case RFP -> m.configureForOperation(FusionPlasmaFuel.DD,.8,10,.5,1,10);
                    case MIRROR -> m.configureForOperation(FusionPlasmaFuel.DD,2,15,.6,6,20);
                    default -> throw new IllegalArgumentException(site.design.id);
                }
            }
            default -> throw new IllegalStateException(site.design.id);
        }
    }
}
