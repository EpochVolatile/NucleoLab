package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.climate.ClimateContent;
import com.nucleolab.engineering.Engineering;
import com.nucleolab.field.Field;
import com.nucleolab.orbital.Orbit;
import com.nucleolab.plant.PlantContent;
import com.nucleolab.power.PowerContent;
import com.nucleolab.team.Access;
import com.nucleolab.xfel.Xfel;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class UtilityWiringGameTests {
    private static void click(LabTestPlayer p, BlockPos pos) {
        p.setPos(pos.south(2).getBottomCenter());
        var hit = new BlockHitResult(pos.getCenter(), Direction.SOUTH, pos, false);
        p.gameMode.useItemOn(p,p.serverLevel(),p.getMainHandItem(),InteractionHand.MAIN_HAND,hit);
    }

    @GameTest(template="campus",batch="dispatch")
    public static void scannerRespectsVisitorLockAndCannonUpperShell(GameTestHelper h) {
        var level=h.getLevel();
        var source=h.absolutePos(new BlockPos(9,4,9));
        var sink=source.east(6);
        try(var owner=new LabTestPlayer(level);var visitor=new LabTestPlayer(level)){
            level.setBlockAndUpdate(source,Field.DEMO.get().defaultBlockState());
            level.setBlockAndUpdate(sink,Engineering.CANNON.get().defaultBlockState());
            com.nucleolab.oncology.StationTop.attach(level,sink,level.getBlockState(sink));
            var cannon=level.getBlockEntity(sink);
            Access.placed(cannon,owner);
            owner.setShiftKeyDown(true);
            h.assertTrue(Access.key(owner,sink),"Protect the cannon");
            owner.setShiftKeyDown(false);
            for(var p:List.of(visitor,owner)){
                p.setGameMode(GameType.SURVIVAL);
                p.setItemInHand(InteractionHand.MAIN_HAND,ClimateContent.SCANNER.toStack());
                click(p,source);
                click(p,sink.above());
                long wire=cannon.getPersistentData().getLong("nucleolab:regional_feed");
                if(p==visitor)h.assertFalse(cannon.getPersistentData().contains("nucleolab:regional_feed"),"Visitor connected a private load");
                else h.assertTrue(wire==source.asLong(),"Aim at upper shell to wire cannon");
            }
        }
        h.succeed();
    }

    @GameTest(template="campus",batch="dispatch")
    public static void ordinaryScannerClickPrecedesEquipmentMenus(GameTestHelper h) {
        var level = h.getLevel();
        var source = h.absolutePos(new BlockPos(9,4,9));
        var sink = source.east(6);
        var missed = new ArrayList<String>();
        try (var p = new LabTestPlayer(level)) {
            p.setGameMode(GameType.SURVIVAL);
            for (Block plant : List.of(PowerContent.TURBINE.get(),PlantContent.TURBINE_CONTROLLER.get(),Field.DEMO.get())) {
                level.setBlockAndUpdate(source,plant.defaultBlockState());
                Access.placed(level.getBlockEntity(source),p);
                p.setItemInHand(InteractionHand.MAIN_HAND,ClimateContent.SCANNER.toStack());
                click(p,source);
                var data = p.getMainHandItem().getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();
                if (data.getLong("source") != source.asLong() || p.containerMenu != p.inventoryMenu)
                    missed.add(plant.getDescriptionId());
                p.closeContainer();
            }
            for (Block target : List.of(Engineering.CANNON.get(),Xfel.CONSOLE.get(),Orbit.BRIDGE.get(),
                    Field.NANO.get(),Field.CDI.get(),ClimateContent.Kind.GRID.get())) {
                level.setBlockAndUpdate(sink,target.defaultBlockState());
                var unit = level.getBlockEntity(sink);
                Access.placed(unit,p);
                if (target != Engineering.CANNON.get() && target != ClimateContent.Kind.GRID.get())
                    unit.getPersistentData().putBoolean("nucleolab:requires_utility",true);
                click(p,sink);
                long linked = target == ClimateContent.Kind.GRID.get()
                        ? unit.saveWithoutMetadata(level.registryAccess()).getLong("cable")
                        : unit.getPersistentData().getLong("nucleolab:regional_feed");
                if (linked != source.asLong() || p.containerMenu != p.inventoryMenu)
                    missed.add(target.getDescriptionId());
                p.closeContainer();
                level.setBlockAndUpdate(sink,Blocks.AIR.defaultBlockState());
            }
            h.assertTrue(missed.isEmpty(),"Scanner interaction intercepted by "+missed);
        }
        h.succeed();
    }
}
