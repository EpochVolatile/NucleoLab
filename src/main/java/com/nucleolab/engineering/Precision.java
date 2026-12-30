package com.nucleolab.engineering;

import com.nucleolab.NucleoLab;
import com.nucleolab.guide.*;
import com.nucleolab.team.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import com.nucleolab.hv.*;
import com.nucleolab.machine.FloorInstrumentBlock;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

/** A crafted precision part is a kit. Only the final on-site calibration installs
 * a working controller. Never reinterpret an already placed pre-27 machine. */
public final class Precision {
    private Precision() {}
    private static final Map<String,Integer> TIERS = new LinkedHashMap<>();
    static {
        require(1,"district_grid","dac_tower","separation_tower","gas_centrifuge","pgna_sorter",
                "fuel_cascade_purex_bench","lattice_pylon","step_up_station","step_down_station","salt_accumulator",
                "pet_ct_scanner_console","mri_nmr_console","spect_camera_console");
        require(2,"plant_reactor_controller","radiotherapy_gantry_console","flash_suite","medical_cyclotron_vault_console",
                "cyclotron","neutron_chamber","industrial_irradiator_console","gamma_irradiator","breeding_chamber","neutron_diffractometer_console",
                "stirling_dock","kilopower_space_reactor","vehicle_assembly_dock","ads_transmutation_console","containment_safety_console");
        require(3,"fusion_facility_controller","laser_icf_controller","z_pinch_controller","craft_platform_controller",
                "aneutronic_frc_console","demo_grid","heps_nano","heps_diffraction","spallation_neutron_source",
                "deep_underground_lab","solar_neutrino_observatory","onion_collider_hall","collider_controller","xfel_console","orbital_console");
    }
    private static void require(int tier, String... ids) {
        for (String id:ids) TIERS.put(id,tier);
    }
    public static Map<String,Integer> kits(){return Collections.unmodifiableMap(TIERS);}
    public static int tier(Block block) {
        var key=BuiltInRegistries.BLOCK.getKey(block);
        return key.getNamespace().equals(NucleoLab.MODID)?TIERS.getOrDefault(key.getPath(),0):0;
    }
    public static int tier(ItemStack stack) {
        return stack.getItem() instanceof BlockItem item?tier(item.getBlock()):0;
    }
    public static int tier(ConstructionBook.Sheet sheet, Survey plan) {
        int tier = switch(sheet.shelf()) {
            case PLANT -> 2;
            case FUSION -> 3;
            default -> 0;
        };
        for (var cell:plan.cells) if(cell.quantity()>0) {
            tier=Math.max(tier,tier(cell.state().getBlock()));
            if(tier==3)break;
        }
        return tier;
    }
    public static List<Block> hosts() {
        return TIERS.keySet().stream().map(key -> BuiltInRegistries.BLOCK.get(NucleoLab.id(key))).toList();
    }
    public static void drawings(List<ConstructionBook.Sheet> book) {
        var shelf = ConstructionBook.Shelf.SITE;
        book.add(new ConstructionBook.Sheet("heps_ring",shelf,Engineering.msg("heps"),"works",(d,out)->{
            var ring=new com.nucleolab.command.FieldSites(BlockPos.ZERO,d);
            ring.draw("heps_ring");
            out.putAll(ring.blocks);
        }));
        for(String id:List.of("demo_grid","imaging_lab")){
            book.add(new ConstructionBook.Sheet(id,shelf,Engineering.msg(id),"works",(d,out)->{
                var site=new com.nucleolab.command.FieldSites(BlockPos.ZERO,d);
                site.draw(id);
                out.putAll(site.blocks);
            }));
        }
        book.add(new ConstructionBook.Sheet("builders_yard",shelf,Engineering.msg("yard"),"yard",Yard::draw));
        book.add(new ConstructionBook.Sheet("pylon",shelf,HighVoltage.PYLON.get().getName(),"foot",
                (d,out)->LineShape.draw(BlockPos.ZERO,LineShape.Kind.PYLON,d.getOpposite(),out::put)));
        // A small commissioning drawing is also useful when repairing a single lost
        // controller. Installed machines still perform their own geometry checks.
        for (var b:hosts()) {
            if (b instanceof FloorInstrumentBlock || b instanceof LineBlock || b instanceof com.nucleolab.oncology.FlashSuite) continue;
            String name=BuiltInRegistries.BLOCK.getKey(b).getPath();
            if(!Set.of("xfel_console","orbital_console","fusion_facility_controller","plant_reactor_controller",
                    "heps_nano","heps_diffraction","demo_grid","craft_platform_controller","laser_icf_controller","z_pinch_controller").contains(name)){
                book.add(new ConstructionBook.Sheet("commission_"+name,shelf,Collective.text("cell",b.getName()),"works",(d,out)->{
                    var rear=BlockPos.ZERO.relative(d);
                    var side=d.getClockWise();
                    out.put(rear,com.nucleolab.grid.Grid.BUS.get().defaultBlockState());
                    out.put(rear.relative(side),com.nucleolab.grid.Grid.TAP.get().defaultBlockState());
                    out.put(rear.relative(side.getOpposite()),Engineering.STORES.get().defaultBlockState());
                    out.put(BlockPos.ZERO.relative(side),Blocks.COPPER_BLOCK.defaultBlockState());
                    out.put(BlockPos.ZERO.relative(side.getOpposite()),Blocks.IRON_BLOCK.defaultBlockState());
                    out.put(BlockPos.ZERO,face(b.defaultBlockState(),d.getOpposite()));
                }));
            }
            book.add(new ConstructionBook.Sheet("install_"+name,ConstructionBook.Shelf.BENCH,Collective.text("service",b.getName()),"works",
                    (d,out)->out.put(BlockPos.ZERO,face(b.defaultBlockState(),d.getOpposite()))));
        }
    }
    private static String address(ServerLevel l,BlockPos pos){
        return "site/"+l.dimension().location()+"/"+pos.asLong();
    }
    public static void remember(ServerLevel l,BlockPos pos,Block block){
        if(tier(block)==0)return;
        var d=ResearchData.get(l);
        d.services.putString(address(l,pos),BuiltInRegistries.BLOCK.getKey(block).getPath());
        d.setDirty();
    }
    static boolean permitted(ServerPlayer p,Project order){
        if(!order.drawing.startsWith("install_")||!Progression.repair.getAsBoolean()||p.isCreative()||!Engineering.required())return true;
        var l=p.serverLevel();
        return order.drawing.substring(8).equals(ResearchData.get(l).services.getString(address(l,order.origin)));
    }
    static BlockState face(BlockState state,Direction f) {
        return state.hasProperty(HORIZONTAL_FACING)?state.setValue(HORIZONTAL_FACING,f):state;
    }
    // Let the clicked machine handle inputs first. Stop only vanilla placement,
    // before it can fold a chassis, consume the item or play a placement sound.
    public static void beforePlacement(net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent e) {
        if(e.getUsePhase()!=net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent.UsePhase.ITEM_AFTER_BLOCK
                || e.getPlayer()!=null && e.getPlayer().isCreative())return;
        int need=tier(e.getItemStack());
        if(need==0 || !Engineering.required())return;
        if(e.getPlayer() instanceof ServerPlayer p)p.displayClientMessage(Engineering.msg("sealed",need),true);
        e.setCancellationResult(net.minecraft.world.ItemInteractionResult.FAIL);
        e.setCanceled(true);
    }
    public static boolean reject(ServerPlayer player, net.neoforged.neoforge.common.util.BlockSnapshot change, BlockState state) {
        int tier=tier(state.getBlock());
        if (tier==0 || Installation.signed(player,change) || !Engineering.required() || player!=null && player.isCreative()) return false;
        if (player!=null) player.displayClientMessage(Engineering.msg("sealed",tier),true);
        return true;
    }
    public static boolean hull(ServerPlayer player, ItemStack kit) {
        if(!kit.getOrDefault(Engineering.PACKED.get(),false) || player.isCreative() || !Engineering.required())return true;
        player.displayClientMessage(Engineering.msg("dock_required"),true);
        return false;
    }
}
