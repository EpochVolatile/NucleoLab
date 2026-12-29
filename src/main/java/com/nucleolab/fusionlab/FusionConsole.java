package com.nucleolab.fusionlab;

import com.nucleolab.fusionlab.FusionInstallation.Drawing;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.machine.MachineMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Keep a damaged installation bound to its drawing even if the inlay is missing on reload. */
public abstract class FusionConsole extends LabMachine {
    public static final int READINGS = 15;
    private FusionInstallation rig;

    protected FusionConsole(BlockEntityType<?> type, BlockPos pos, BlockState state, MachineMenu.Layout layout) {
        super(type, pos, state, layout);
    }
    public abstract Direction front();
    protected boolean partial;
    public final boolean standby() {return partial || rig!=null && rig.standby();}
    public final FusionInstallation installation() { return rig; }

    static FusionInstallation inspectSite(ServerLevel level, BlockPos pos) {
        if (!level.isLoaded(pos) || !(level.getBlockEntity(pos) instanceof FusionConsole console)) return null;
        var direction = console.front();
        if (console.rig == null) {
            var d = FusionInstallation.identify(level, pos, direction, console.getBlockState().getBlock());
            if (d == null) return null; // Original free-form scanner, including compact survival builds
            console.rig = new FusionInstallation(d, pos, direction,FusionInstallation.drawingAt(level,pos,direction));
            console.setChanged();
        }
        if (console.rig.front != direction) console.rig = new FusionInstallation(console.rig.design, pos, direction,console.rig.drawing);
        console.rig.inspect(level);
        return console.rig;
    }
    protected final boolean surveyDue(ServerLevel world) {
        return (world.getGameTime() + worldPosition.asLong()) % (rig == null ? 15 : 5) == 0;
    }
    public final int auxiliaryReading(int index) { return rig == null ? 0 : rig.read(index); }
    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        if (rig != null) {
            tag.putString("FusionDesign", rig.design.id);
            if(rig.scale!=null)tag.putBoolean("ScaleHall",true);
            if(rig.sectional)tag.putBoolean("SectionalHall",true);
            if(rig.drawing==Drawing.LAYERED)tag.putBoolean("LayeredHall",true);
        }
    }
    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        rig = null;
        String id = tag.getString("FusionDesign");
        for (var d : FusionDesign.values()) {
            if (d.id.equals(id) && FusionInstallation.control(d) == getBlockState().getBlock()) {
                Drawing drawing=!tag.getBoolean("ScaleHall")?Drawing.CLASSROOM:
                        !tag.getBoolean("SectionalHall")?Drawing.ENVELOPE:
                        tag.getBoolean("LayeredHall")?Drawing.LAYERED:Drawing.SECTION;
                rig = new FusionInstallation(d, worldPosition, front(),drawing);
                break;
            }
        }
    }
}
