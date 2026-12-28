package com.nucleolab.fuel;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.radiation.DoseBreakdown;
import com.nucleolab.physics.radiation.PointRadiationSource;
import com.nucleolab.physics.reactor.DecayHeatModel;
import com.nucleolab.radiation.RadiationEmitter;
import com.nucleolab.radiation.RadiationField;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public final class SpentFuelRackBlockEntity extends LabMachine implements RadiationEmitter {
    private boolean cooledHere;
    private boolean glowing;

    public boolean glowing() { return glowing; }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider lookup) {
        var tag=new CompoundTag();
        tag.putBoolean("glow",glowing);
        return tag;
    }
    @Override public void handleUpdateTag(CompoundTag tag,HolderLookup.Provider lookup) {
        glowing=tag.getBoolean("glow");
    }
    @Override public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }

    SpentFuelRackBlockEntity(BlockPos pos, BlockState state) {
        super(FuelContent.RACK_ENTITY.get(), pos, state, FuelContent.RACK_MENU);
    }

    public boolean submerged() {
        if (level == null || !getBlockState().getValue(BlockStateProperties.WATERLOGGED)) return false;
        var water = level.getFluidState(worldPosition.above());
        return water.is(FluidTags.WATER) && water.isSource();
    }

    @Override protected void slotChanged(int slot) { cooledHere = false; }

    @Override protected void tick(ServerLevel world) {
        var fuel = stack(0);
        boolean active=fuel.is(FuelContent.SPENT.get()) && !SpentFuelAssemblyItem.cooled(fuel) && submerged();
        if(active!=glowing){
            glowing=active;
            world.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),2);
        }
        if(!active)return;
        double heat = DecayHeatModel.step(SpentFuelAssemblyItem.heat(fuel), true, .05);
        fuel.set(FuelContent.HEAT.get(), heat);
        cooledHere = SpentFuelAssemblyItem.cooled(fuel);
        setChanged();
    }

    @Override protected void observe(ServerPlayer player) {
        if (cooledHere && SpentFuelAssemblyItem.cooled(stack(0))) GuideProgress.observeFuel(player, 1);
    }

    private DoseBreakdown field() {
        return stack(0).isEmpty() ? DoseBreakdown.ZERO : DecayHeatModel.field(SpentFuelAssemblyItem.heat(stack(0)), submerged());
    }

    @Override public Optional<PointRadiationSource> emission() {
        return stack(0).isEmpty() ? Optional.empty()
                : Optional.of(new PointRadiationSource(RadiationField.center(worldPosition), field()));
    }

    @Override protected int reading(int index) {
        return index == 0 ? (submerged() ? 1 : 0) : (int) Math.round(field().gamma() * 1000);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        tag.putBoolean("cooledHere", cooledHere);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        cooledHere = tag.getBoolean("cooledHere");
    }
}
