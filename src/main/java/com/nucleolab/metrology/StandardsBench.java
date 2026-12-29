package com.nucleolab.metrology;

import com.nucleolab.physics.metrology.ActivityStandardsSimulator.ClinicalNuclide;
import com.nucleolab.physics.metrology.DosimetryStandardsSimulator.IsoReferenceField;
import com.nucleolab.physics.metrology.DosimetryStandardsSimulator.PrimaryDosimetryMode;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.machine.MachineMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Only installed room consoles have external hardware. Old desks keep their original workflow. */
public abstract class StandardsBench extends LabMachine {
    protected StandardsRoom room;
    protected Direction forward = Direction.NORTH;
    private BlockPos missing;
    private ReferenceStation station;
    private java.util.Map<BlockPos,Block> fixture;
    private boolean docked=true;
    private int remaining;
    private ServerPlayer operator;
    private static final int DURATION=32;

    public final ReferenceStation station() { return station; }
    public final boolean acquiring() { return remaining>0; }
    public final boolean docked() { return docked; }
    private void select(ReferenceStation type) {
        station=type;
        fixture=type==null?null:type.plan();
    }

    public final void installReference(StandardsRoom lab,Direction direction) {
        var type=ReferenceStation.of(lab);
        if (type==null || type.block.get()!=level.getBlockState(StandardsRoom.at(worldPosition,direction,type.head)).getBlock())
            throw new IllegalArgumentException("Reference head missing");
        select(type);
        install(lab,direction);
    }

    private boolean accepts(net.minecraft.world.item.ItemStack s) {
        return switch (station) {
            case BATH -> acceptsSample(s,"cf252") || s.is(MetrologyContent.AMBE_NEUTRON_SOURCE.get());
            case COINCIDENCE -> acceptsSample(s,"co60");
            case TDCR -> acceptsSample(s,"h3","c14","fe55");
            case WELL -> wellSample(s);
            case HPGE -> acceptsSample(s,"eu152","co60");
            default -> false;
        };
    }

    private boolean mounted() {
        return station.probe() ? docked : accepts(stack(0));
    }

    final void handleHead(ServerPlayer user) {
        var hand=user.getMainHandItem();
        if (station.probe()) {
            if (!hand.isEmpty()) { report(user,"empty"); return; }
            abort();
            docked=!docked;
            report(user,docked?"dock":"out");
        } else if (hand.isEmpty() && !stack(0).isEmpty()) {
            user.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,items.extractItem(0,1,false));
            report(user,"return");
        } else if (!hand.isEmpty() && stack(0).isEmpty() && accepts(hand)) {
            // One inventory, one transfer. Never create a second stack in the instrument.
            items.setStackInSlot(0,hand.split(1));
            report(user,"loaded");
        } else {
            report(user,"mode");
            return;
        }
        setChanged();
        refresh();
    }

    protected final boolean begin(ServerPlayer user) {
        if (!ready(user) || acquiring()) return false;
        boolean curve=station==ReferenceStation.HPGE && acceptsSample(stack(0),"eu152");
        int output=items.getSlots()-1;
        if (!curve && !paper(user,output-1,output)) return false;
        if (station==ReferenceStation.BATH && !stack(1).is(MetrologyContent.MNSO4_BATH_SOLUTION.get()))
            return report(user,"mode");
        operator=user;
        remaining=DURATION;
        refresh();
        return true;
    }

    private void abort() {
        if (operator!=null) report(operator,"abort");
        operator=null;
        remaining=0;
    }

    private void advance(ServerLevel server) {
        var user=operator;
        if (user==null || user.level()!=server || user.isRemoved() || !user.mayBuild() || user.isSpectator()
                || !user.canInteractWithBlock(worldPosition,4) || !server.mayInteract(user,worldPosition)
                || problem()!=null || !mounted()) {
            abort();
            refresh();
            return;
        }
        if (--remaining>0) return;
        operator=null;
        boolean ok=switch (station) {
            case FREE_AIR,GRAPHITE,WATER -> ((DosimetryStandardBlockEntity)this).runStandardAndCertify(user);
            case BATH -> ((ManganeseBathBlockEntity)this).activateAndCertify(user);
            case COINCIDENCE,TDCR -> ((AbsoluteActivityBlockEntity)this).certifyAbsolute(user);
            case WELL,HPGE -> ((ClinicalCalibratorBlockEntity)this).runAndCertify(user);
        };
        if (!ok) report(user,"invalid");
        refresh();
    }

    @Override protected void slotChanged(int slot) {
        if (station!=null) {
            abort();
            refresh();
        }
    }

    @Override public void setRemoved() {
        operator=null;
        remaining=0;
        super.setRemoved();
    }


    protected StandardsBench(BlockEntityType<?> type, BlockPos pos, BlockState state, MachineMenu.Layout layout) {
        super(type,pos,state,layout);
    }

    public final StandardsRoom room() { return room; }
    public final Direction forward() { return forward; }
    public final BlockPos part(BlockPos offset) { return StandardsRoom.at(worldPosition,forward,offset); }

    // Called only on new placement. Loading a legacy desk never changes its mode.
    final void reconnect() {
        for (var lab:StandardsRoom.values()) {
            if (lab.console()!=getBlockState().getBlock() || !level.getBlockState(worldPosition.below()).is(lab.accent)) continue;
            for (var direction:Direction.Plane.HORIZONTAL) {
                var type=ReferenceStation.of(lab);
                if (type!=null && problem(type.plan(),direction)==null) {
                    installReference(lab,direction);
                    return;
                }
                if (problem(lab.parts(),direction)==null) {
                    install(lab,direction);
                    return;
                }
            }
        }
    }

    public final void install(StandardsRoom lab, Direction direction) {
        if (lab.console()!=getBlockState().getBlock() || direction.getAxis().isVertical())
            throw new IllegalArgumentException("Wrong station");
        room=lab;
        forward=direction;
        switch(lab) {
            case XRAY,GAMMA -> {
                var rail=(IsoDosimetryRailBlockEntity) this;
                rail.configure(lab==StandardsRoom.XRAY?IsoReferenceField.N120_XRAY:IsoReferenceField.CS137_GAMMA,200,true,true);
            }
            case FREE_AIR,GRAPHITE,WATER -> ((DosimetryStandardBlockEntity) this).configure(
                    lab==StandardsRoom.FREE_AIR ? PrimaryDosimetryMode.FREE_AIR_CHAMBER :
                    lab==StandardsRoom.GRAPHITE ? PrimaryDosimetryMode.GRAPHITE_CAVITY : PrimaryDosimetryMode.WATER_CALORIMETER,
                    25,98,true,true,true,true);
            case BATH -> {
                ((ManganeseBathBlockEntity)this).configure(true,true,station==null?50:49);
            }
            case COINCIDENCE,TDCR -> {
                var absolute=(AbsoluteActivityBlockEntity)this;
                if(lab==StandardsRoom.TDCR) absolute.configureTdcr(true,18);
                else absolute.configure4Pi(82,18,true);
            }
            case WELL,HPGE -> {
                var clinical=(ClinicalCalibratorBlockEntity)this;
                if(lab==StandardsRoom.WELL) clinical.configureWell(ClinicalNuclide.TC99M,true,true);
                else clinical.configureHpgeTcs(15,false,true);
            }
        }
        setChanged();
        refresh();
    }

    /** A scan reads loaded cells only. Empty travel space is part of the plan. */
    public final BlockPos problem() {
        return room==null ? null : problem(station==null?room.parts():fixture,forward);
    }

    private BlockPos problem(java.util.Map<BlockPos,Block> parts,Direction direction) {
        for (var e : parts.entrySet()) {
            var p=StandardsRoom.at(worldPosition,direction,e.getKey());
            if (!level.isLoaded(p)) return p;
            var state=level.getBlockState(p);
            if (!state.is(e.getValue()) || (e.getValue() instanceof ReferenceHeadBlock
                    && state.getValue(BlockStateProperties.HORIZONTAL_FACING)!=direction)) return p;
        }
        return null;
    }

    protected final boolean report(ServerPlayer user,String key,Object... values) {
        if (user!=null) user.displayClientMessage(Component.translatable("met.nucleolab.station."+key,values),true);
        return false;
    }

    private Block expected() {
        return (station==null?room.parts():fixture).entrySet().stream().filter(e->part(e.getKey()).equals(missing))
                .findFirst().orElseThrow().getValue();
    }

    static boolean wellSample(net.minecraft.world.item.ItemStack stack){
        return acceptsSample(stack,"tc99m","f18","i131","mo99","co60","lu177","ac225") ||
            stack.is(com.nucleolab.accelerator.AcceleratorContent.LU177_PSMA_VIAL.get())
            && com.nucleolab.accelerator.ClinicalBatch.read(stack)!=null;
    }

    protected final boolean ready(ServerPlayer user) {
        if (room==null) return true;
        refresh();
        if (missing==null) {
            if (station!=null && !mounted()) return report(user,station.probe()?"empty":"load");
            return !acquiring();
        }
        var expected=expected();
        return report(user, "part",expected.getName(),missing.getX(),missing.getY(),missing.getZ());
    }

    protected final boolean paper(ServerPlayer user,int input,int output) {
        if (room==null) return true;
        return stack(input).is(MetrologyContent.CALIBRATION_CERTIFICATE.get())
                && !stack(input).has(MetrologyContent.CERT_DATA.get()) && stack(output).isEmpty()
                || report(user,"paper");
    }

    protected boolean moving() { return false; }

    @Override protected int reading(Player viewer,int index) {
        if (station!=null && missing==null) {
            if (index==5) return acquiring()?6:mounted()?4:5;
            if (index==6) return acquiring()?(DURATION-remaining)*100/DURATION:0;
            if (index==7) return station.probe()?1:0;
        }
        if (index==5 && room!=null) return missing!=null ? 2 : moving() ? 3 : 1;
        if (missing!=null) {
            if (index==6) return missing.getX();
            if (index==7) return missing.getY();
            if (index==8) return missing.getZ();
            if (index==9) return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getId(expected());
        }
        return super.reading(viewer,index);
    }

    protected final void refresh() {
        if (room==null || !(level instanceof ServerLevel server)) return;
        missing=problem();
        int display=snapshot();
        if (lastDisplay!=display) {
            lastDisplay=display;
            server.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),Block.UPDATE_CLIENTS);
        }
        BlockPos pilot=part(StandardsRoom.PILOT);
        if (!server.isLoaded(pilot)) return;
        var state=server.getBlockState(pilot);
        boolean on=missing==null && !moving() && stack(inventory().getSlots()-1).has(MetrologyContent.CERT_DATA.get());
        if (state.is(net.minecraft.world.level.block.Blocks.WAXED_COPPER_BULB)
                && state.getValue(BlockStateProperties.LIT)!=on)
            server.setBlock(pilot,state.setValue(BlockStateProperties.LIT,on),Block.UPDATE_CLIENTS);
    }

    @Override protected void tick(ServerLevel server) {
        if (acquiring()) { advance(server); return; }
        if (room!=null && ((server.getGameTime()+worldPosition.asLong())&15)==0) refresh();
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag,r);
        writeRoom(tag);
    }

    private int sampleDisplay, lastDisplay = -1;
    public int display() { return level instanceof ServerLevel ? snapshot() : sampleDisplay; }

    private int snapshot() {
        if (room==null) return 0;
        return (station!=null ? (mounted()?1:0) : stack(0).isEmpty()?0:1)
                | (acquiring()?8:0)
                | (stack(items.getSlots()-1).has(MetrologyContent.CERT_DATA.get())?2:0)
                | (missing==null?0:4)
                | (room==StandardsRoom.HPGE?reading(2)<<4:0)
                | (station!=null ? (reading(station.probe()?1:0)&255)<<12 : 0);
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag=new CompoundTag();
        writeRoom(tag);
        return tag;
    }

    @Override public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }

    protected final void writeRoom(CompoundTag tag) {
        if (room!=null) {
            tag.putInt("Mounted",snapshot());
            if (station!=null) {
                tag.putBoolean("ReferenceHead",true);
                tag.putBoolean("ProbeIn",docked);
            }
            tag.putString("StandardsRoom",room.name());
            tag.putString("LabForward",forward.getName());
        }
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag,r);
        sampleDisplay=tag.getInt("Mounted");
        room=null;
        operator=null;
        remaining=0;
        missing=null;
        lastDisplay=-1;
        select(null);
        docked=!tag.contains("ProbeIn") || tag.getBoolean("ProbeIn");
        if (!tag.contains("StandardsRoom")) return;
        var dir=Direction.byName(tag.getString("LabForward"));
        for (var lab:StandardsRoom.values()) {
            if (lab.name().equals(tag.getString("StandardsRoom")) && lab.console()==getBlockState().getBlock()
                    && dir!=null && dir.getAxis().isHorizontal()) {
                room=lab;
                if (tag.getBoolean("ReferenceHead")) select(ReferenceStation.of(lab));
                forward=dir;
            }
        }
    }
}
