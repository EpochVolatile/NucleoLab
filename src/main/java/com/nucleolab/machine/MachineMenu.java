package com.nucleolab.machine;

import com.nucleolab.team.FacilityMenu;
import com.nucleolab.team.Access;

import com.nucleolab.NucleoLab;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

public final class MachineMenu extends FacilityMenu {
    public record Port(int x, int y, Predicate<ItemStack> accepts, boolean canExtract) {
        public Port(int x, int y, Predicate<ItemStack> accepts) { this(x, y, accepts, false); }
        public static Port output(int x, int y) { return new Port(x, y, stack -> false, true); }
    }

    public static final class Layout {
        private static final java.util.Map<String,List<Port>> INPUTS=new java.util.HashMap<>();
        public static List<Port> portsFor(String block){
            // The two imaging consoles share a menu, but each opens in its own modality.
            return INPUTS.getOrDefault(block.equals("spect_camera_console")?"pet_ct_scanner_console":block,List.of());
        }
        public final Supplier<MenuType<MachineMenu>> type;
        final List<Port> ports;
        final int readings;
        final int inventoryLeft;
        private boolean linkedHall;
        private boolean fusion;

        public Layout fusion() {
            fusion = true;
            return this;
        }

        public static Layout hall(String id, int readings, Port... ports) {
            var layout = sideBySide(id, readings, ports);
            layout.linkedHall = true;
            return layout;
        }

        public Layout(String id, int readings, Port... ports) {
            this(id, readings, 13, ports);
        }

        public static Layout sideBySide(String id, int readings, Port... ports) {
            return new Layout(id, readings, 149, ports);
        }

        public static Layout display(String id, int readings) {
            return new Layout(id, readings, -1);
        }

        private Layout(String id, int readings, int inventoryLeft, Port... ports) {
            this.ports = List.of(ports);
            INPUTS.put(id,this.ports);
            this.readings = readings;
            this.inventoryLeft = inventoryLeft;
            type = NucleoLab.MENUS.register(id, () -> IMenuTypeExtension.create(
                    (window, inv, buf) -> new MachineMenu(this, window, inv, buf.readBlockPos(), null)));
        }
    }

    private final LabMachine machine;
    private final BlockPos pos;
    private final Player viewer;
    private final int ports;
    private final boolean sideBySide;
    private final ContainerData data;
    private final int hallOffset, fusionOffset;
    public int auxiliary(int i) { return fusionOffset < 0 ? 0 : value(fusionOffset + i); }
    public boolean hasHallPanel() { return hallOffset >= 0; }
    public int hall(int index) { return hasHallPanel() ? value(hallOffset + index) : 0; }

    MachineMenu(Layout layout, int id, Inventory inv, BlockPos pos, LabMachine machine) {
        super(layout.type.get(), id);
        this.machine = machine;
        this.pos = pos;
        this.viewer = inv.player;
        ports = layout.ports.size();
        var slots = machine != null ? machine.inventory() : new ItemStackHandler(ports) {
            @Override public int getSlotLimit(int slot) { return 1; }
            @Override public boolean isItemValid(int slot, ItemStack stack) {
                var level=inv.player.level();
                if(level.isLoaded(pos)){
                    var station=level.getBlockState(pos).getBlock();
                    if(station==com.nucleolab.fuel.FuelContent.CENTRIFUGE.get() || station==com.nucleolab.fuel.FuelContent.KILN.get())
                        return com.nucleolab.process.ProcessRecipe.allowed(level,station,slot,stack);
                }
                return layout.ports.get(slot).accepts.test(stack);
            }
        };
        for (int i = 0; i < ports; i++) {
            Port port = layout.ports.get(i);
            addSlot(new SlotItemHandler(slots, i, port.x(), port.y()));
        }
        int left = layout.inventoryLeft;
        sideBySide = left != 13;
        if (left >= 0) {
            for (int i = 0; i < 27; i++) addSlot(new Slot(inv, i + 9, left + 18 * (i % 9), 144 + 18 * (i / 9)));
            for (int i = 0; i < 9; i++) addSlot(new Slot(inv, i, left + 18 * i, 202));
        }
        // Vanilla sends signed 16-bit words. Split counters and FE totals without losing precision.
        hallOffset = layout.linkedHall ? layout.readings : -1;
        fusionOffset = layout.fusion ? layout.readings : -1;
        int words = 2 * (layout.readings + (layout.fusion ? com.nucleolab.fusionlab.FusionConsole.READINGS : 0)
                + (layout.linkedHall ? com.nucleolab.frontier.HallConsole.READINGS : 0));
        data = machine == null ? new SimpleContainerData(words) : new ContainerData() {
            @Override public int get(int i) {
                int reading = i / 2 < layout.readings ? machine.reading(viewer, i / 2)
                        : layout.fusion ? ((com.nucleolab.fusionlab.FusionConsole) machine).auxiliaryReading(i / 2 - fusionOffset)
                        : ((com.nucleolab.frontier.HallConsole) machine).hallReading(i / 2 - hallOffset);
                return (short) (reading >>> (16 * (i % 2)));
            }
            @Override public int getCount() { return words; }
            @Override public void set(int i, int value) {}
        };
        addDataSlots(data);
        watch(viewer,pos);
    }

    public int value(int index) { return (data.get(index * 2) & 65535) | data.get(index * 2 + 1) << 16; }
    public int portCount() { return ports; }
    public boolean sideBySide() { return sideBySide; }
    public BlockPos pos() { return pos; }
    public boolean belongsTo(Player player, LabMachine unit) {
        return player==viewer && machine==unit && unit!=null && !unit.isRemoved() && unit.getLevel()==player.level();
    }

    @Override public boolean stillValid(Player player) {
        return machine == null ? player.level().isClientSide :
                player == viewer && Access.view(player,machine) && (!(player instanceof ServerPlayer s)
                        || Access.right(s,pos)!=com.nucleolab.team.AccessPolicy.Right.HIDDEN) && !machine.isRemoved() && machine.getLevel() == player.level()
                        && player.level().isLoaded(pos) && (player.level().getBlockEntity(pos) == machine
                        || player.level().getBlockEntity(pos) instanceof com.nucleolab.frontier.HallConsole desk
                        && desk.remoteMachine(player)==machine)
                        && player.canInteractWithBlock(pos, 4);
    }

    @Override public boolean clickMenuButton(Player player, int button) {
        if (!(player instanceof ServerPlayer server) || machine == null || player.containerMenu != this
                || !stillValid(player) || !player.mayBuild() || player.isSpectator()
                || !player.level().mayInteract(player, pos) || !Access.write(server,pos) || !Access.write(server,machine)
                || !machine.press(server, button)) return false;
        machine.setChanged();
        broadcastChanges();
        return true;
    }

    @Override public void broadcastChanges() {
        if (machine != null && viewer instanceof ServerPlayer server && viewer.containerMenu == this
                && !viewer.isSpectator() && stillValid(viewer) && Access.right(server,pos)==com.nucleolab.team.AccessPolicy.Right.WRITE
                && Access.right(server,machine.getBlockPos())==com.nucleolab.team.AccessPolicy.Right.WRITE) machine.observe(server);
        super.broadcastChanges();
    }

    private boolean writable(Player p) {
        if(!(p instanceof ServerPlayer user))return true;
        return p==viewer && !p.isSpectator() && stillValid(p) && Access.write(user,machine) && Access.write(user,pos);
    }

    @Override public void clicked(int index,int button,net.minecraft.world.inventory.ClickType kind,Player p) {
        if(writable(p))super.clicked(index,button,kind,p);
        else sendAllDataToRemote();
    }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        if(!writable(player))return ItemStack.EMPTY;
        if (index < 0 || index >= slots.size() || !stillValid(player)) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem() || !slot.mayPickup(player)) return ItemStack.EMPTY;
        var stack = slot.getItem();
        var before = stack.copy();
        boolean moved = index < ports ? moveItemStackTo(stack, ports, slots.size(), true)
                : moveItemStackTo(stack, 0, ports, false);
        if (!moved) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, stack);
        return before;
    }
}
