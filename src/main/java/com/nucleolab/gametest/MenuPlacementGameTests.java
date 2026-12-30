package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.machine.LabMachine;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class MenuPlacementGameTests {
    @GameTest(template="lab")
    public static void instrumentPortsDoNotCoverInventoryOrOtherPorts(GameTestHelper h) {
        var level = h.getLevel();
        var pos = h.absolutePos(new BlockPos(4, 2, 4));
        boolean drill = false;
        try (var visitor = new LabTestPlayer(level)) {
            for (var holder : NucleoLab.BLOCKS.getEntries()) {
                if (!holder.get().defaultBlockState().hasBlockEntity()) continue;
                level.setBlock(pos, holder.get().defaultBlockState(), 18);
                if (level.getBlockEntity(pos) instanceof LabMachine station) {
                    var menu = visitor.inspect(station);
                    if (station instanceof com.nucleolab.medicine.EmergencyDrillBlockEntity) {
                        h.assertTrue(menu.portCount() == 1, "Missing licence output");
                        drill = true;
                    }
                    for (int i = 0; i < menu.portCount(); ++i) {
                        var slot = menu.getSlot(i);
                        for (int j = i + 1; j < menu.slots.size(); ++j) {
                            var other = menu.getSlot(j);
                            h.assertTrue(Math.abs(slot.x - other.x) >= 18 || Math.abs(slot.y - other.y) >= 18,
                                    holder.getId() + " port " + i + " overlaps slot " + j);
                        }
                    }
                }
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 18);
            }
        }
        h.assertTrue(drill, "No emergency console");
        h.succeed();
    }
}
