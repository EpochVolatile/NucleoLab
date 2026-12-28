package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.ic.IcContent;
import com.nucleolab.machine.ArcSection;
import com.nucleolab.machine.FieldMeshes;
import com.nucleolab.machine.MachineMenu;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class PlantPanelGameTests {
    private PlantPanelGameTests() {}

    static void assertEntrance(GameTestHelper h,LabTestPlayer player,BlockPos feet,BlockPos panel){
        var target=h.absolutePos(panel);
        player.setPos(h.absolutePos(feet).getBottomCenter());
        h.assertTrue(h.getLevel().noCollision(player,player.getBoundingBox()),"Blocked approach "+feet);
        var hit=h.getLevel().clip(new net.minecraft.world.level.ClipContext(player.getEyePosition(),target.getCenter(),
                net.minecraft.world.level.ClipContext.Block.OUTLINE,net.minecraft.world.level.ClipContext.Fluid.NONE,player));
        h.assertTrue(hit.getBlockPos().equals(target)&&hit.getType()==net.minecraft.world.phys.HitResult.Type.BLOCK,
                "Control face obscured by "+hit.getBlockPos());
    }

    @GameTest(template="lab",batch="plantPanels",timeoutTicks=240)
    public static void panelInteractions(GameTestHelper h){
        var level=h.getLevel();
        var desk=h.absolutePos(new BlockPos(3,1,3));
        var stations=List.of(IcContent.RPS_VOTING_CABINET.get(),IcContent.AUTO_CRDM_CONTROLLER.get(),
                IcContent.CONTROL_ROOM_CONSOLE.get());
        try(var p=new LabTestPlayer(level)){
            for(var f:Direction.Plane.HORIZONTAL){
                var root=desk.relative(f);
                for(String key:List.of("modularskin","helix","pebbles","kettle","pooldrive","airbank","panel0","panel1","panel2")){
                    FieldMeshes.draw(key,f,(pos,s)->{
                        var shape=s.getShape(level,root);
                        h.assertTrue(!shape.isEmpty()&&!Shapes.joinIsNotEmpty(shape,
                                s.getCollisionShape(level,root),BooleanOp.NOT_SAME),"Shape "+key+" "+f+" "+pos);
                    });
                }
                for(int i=0;i<stations.size();i++){
                    var key="panel"+i;
                    level.setBlock(desk,stations.get(i).defaultBlockState(),18);
                    FieldMeshes.draw(key,f,(pos,s)->level.setBlock(root.above(pos.getY()),s,18));
                    for(int y=0;y<3;y++){
                        var at=root.above(y);
                        var part=level.getBlockState(at);
                        var hit=new BlockHitResult(at.getCenter(),f.getOpposite(),at,false);
                        p.setPos(desk.relative(f,-2).getBottomCenter());
                        p.gameMode.useItemOn(p,level,ItemStack.EMPTY,InteractionHand.MAIN_HAND,hit);
                        h.assertTrue(p.containerMenu instanceof MachineMenu m&&m.pos().equals(desk)&&m.stillValid(p),
                                "Open original desk "+key+" "+f+" "+y);
                        p.closeContainer();
                        level.setBlock(at,part.setValue(ArcSection.FACE,f.getOpposite()),18);
                        h.assertTrue(FieldMeshes.panelDesk(level,root,f,i)==null,"Rotated part "+y);
                        level.setBlock(at,Blocks.AIR.defaultBlockState(),18);
                        h.assertTrue(FieldMeshes.panelDesk(level,root,f,i)==null,"Missing part "+y);
                        level.setBlock(at,part,18);
                        h.assertTrue(desk.equals(FieldMeshes.panelDesk(level,at,f,i)),"Repaired "+y);
                    }
                    level.setBlock(desk,stations.get((i+1)%stations.size()).defaultBlockState(),18);
                    h.assertTrue(FieldMeshes.panelDesk(level,root,f,i)==null,"Swapped console");
                    for(int j=0;j<3;j++)level.setBlock(root.above(j),Blocks.AIR.defaultBlockState(),18);
                    level.setBlock(desk,Blocks.AIR.defaultBlockState(),18);
                }
            }
        }
        h.succeed();
    }
}
