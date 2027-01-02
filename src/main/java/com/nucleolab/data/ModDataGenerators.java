package com.nucleolab.data;

import com.nucleolab.NucleoLab;
import com.nucleolab.machine.FloorInstrumentBlock;
import com.nucleolab.machine.ArcSection;
import com.nucleolab.machine.InstrumentSection;
import com.nucleolab.machine.InstrumentLayout;
import com.nucleolab.accelerator.AcceleratorContent;
import com.nucleolab.advanced.AdvancedContent;
import com.nucleolab.advancedeng.AdvancedEngContent;
import com.nucleolab.applied.AppliedContent;
import com.nucleolab.centennial.CentennialContent;
import com.nucleolab.apps.AppsContent;
import com.nucleolab.detector.DetectorContent;
import com.nucleolab.frontier.FrontierContent;
import com.nucleolab.fuel.FuelContent;
import com.nucleolab.fusion.FusionContent;
import com.nucleolab.fusionlab.FusionLabContent;
import com.nucleolab.ic.IcContent;
import com.nucleolab.medicine.MedicineContent;
import com.nucleolab.megascience.MegascienceContent;
import com.nucleolab.metrology.MetrologyContent;
import com.nucleolab.nobel.NobelContent;
import com.nucleolab.quantum.QuantumContent;
import com.nucleolab.collider.ColliderContent;
import com.nucleolab.particle.ElectromagnetCoilBlock;
import com.nucleolab.particle.ParticleContent;
import com.nucleolab.plant.PlantContent;
import com.google.gson.JsonObject;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.history.HistoryContent;
import com.nucleolab.precision.PrecisionContent;
import com.nucleolab.cosmos.CosmosContent;
import com.nucleolab.engfrontier.EngFrontierContent;
import com.nucleolab.grand20.Grand20Content;
import com.nucleolab.quantumbio.QuantumBioContent;
import com.nucleolab.civ22.Civ22Content;
import com.nucleolab.guide.NuclearAchievement;
import com.nucleolab.power.PowerContent;
import com.nucleolab.sample.SampleContent;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.network.chat.Component;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.critereon.ImpossibleTrigger;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import com.nucleolab.radiation.RadiationContent;
import com.nucleolab.reactor.ReactorContent;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.List;
import java.util.Set;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.structures.SnbtToNbt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.LanguageProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;

public final class ModDataGenerators {
    private ModDataGenerators() {}

    public static void gather(GatherDataEvent event) {
        var generator = event.getGenerator();
        var output = generator.getPackOutput();
        generator.addProvider(event.includeClient(), new Translations(output, false));
        generator.addProvider(event.includeClient(), new Translations(output, true));
        generator.addProvider(event.includeClient(),
                new BlockStateProvider(output, NucleoLab.MODID, event.getExistingFileHelper()) {
                    private static <T extends Comparable<T>> String term(BlockState state,Property<T> property) {
                        return property.getName()+"="+property.getName(state.getValue(property));
                    }

                    // Arc sections have a model for every complete property tuple. NeoForge's
                    // general builder checks every partial assignment against all states, which
                    // is quadratic for this large table. Full tuples overlap only if equal.
                    private void segmentModels(ArcSection block,
                            java.util.function.Function<BlockState,ConfiguredModel[]> models) {
                        if(registeredBlocks.containsKey(block))throw new IllegalStateException("Duplicate block "+block);
                        registeredBlocks.put(block,()->{
                            var states=block.getStateDefinition();
                            var variants=new JsonObject();
                            for(var state:states.getPossibleStates()){
                                var key=new java.util.StringJoiner(",");
                                for(var prop:states.getProperties())key.add(term(state,prop));
                                String name=key.toString();
                                if(variants.has(name))throw new IllegalStateException("Duplicate variant "+name);
                                variants.add(name,new ConfiguredModelList(models.apply(state)).toJSON());
                            }
                            if(variants.size()!=states.getPossibleStates().size())
                                throw new IllegalStateException("Incomplete variants for "+block);
                            var root=new JsonObject();
                            root.add("variants",variants);
                            return root;
                        });
                    }

                    private net.neoforged.neoforge.client.model.generators.ModelFile scienceModel(
                            com.nucleolab.climate.ScienceBlock science,boolean clean){
                        var m=models().getBuilder(clean?"district_boiler":science.kind.id)
                                .texture("shell",clean?NucleoLab.id("block/lab_ceramic"):blockTexture(science))
                                .texture("particle",blockTexture(science))
                                .texture("trim",NucleoLab.id(clean?"block/lab_teal":"block/lab_brass"))
                                .texture("dial",NucleoLab.id("block/lab_signal"));
                        if(science instanceof com.nucleolab.climate.ScienceBlock.Power)
                            m.texture("dark",NucleoLab.id("block/lab_carbon")).texture("metal",NucleoLab.id("block/lab_alloy"))
                                    .texture("amber",NucleoLab.id("block/lab_amber")).texture("winding",NucleoLab.id("block/lab_winding"));
                        String[] faces={"#shell","#trim","#dial","#dark","#metal","#amber","#winding"};
                        for(int[] box:VoxelClean.clean(com.nucleolab.climate.ScienceBlock.parts(science.kind,clean)))
                            m.element().from(box[0],box[1],box[2]).to(box[3],box[4],box[5])
                                    .allFaces((face,b)->b.texture(faces[box[6]])).end();
                        return m;
                    }
                    @Override
                    protected void registerStatesAndModels() {
                        var instruments = new InstrumentModels(models());
                        var illumination = new LightModels(models());
                        var microgrid = new GridModels(models());
                        for (var holder : NucleoLab.BLOCKS.getEntries()) {
                            var block = holder.get();
                            if(block instanceof com.nucleolab.engineering.WorksBlock site){
                                String key=holder.getId().getPath();
                                for(boolean lit:new boolean[]{false,true}){
                                    var model=models().getBuilder(key+(lit?"_lit":""))
                                            .parent(models().getExistingFile(mcLoc("block/block")));
                                    String[] paints={"lab_navy","lab_alloy","lab_ceramic","lab_winding","lab_teal",
                                            "lab_amber",lit?"abyss_lens":"lab_signal","works_paper"};
                                    model.texture("particle",NucleoLab.id("block/lab_teal"));
                                    for(int i=0;i<paints.length;i++)model.texture("mat"+i,NucleoLab.id("block/"+paints[i]));
                                    for(var b:VoxelClean.clean(site.members))
                                        model.element().from(b[0],b[1],b[2]).to(b[3],b[4],b[5])
                                                .allFaces((face,v)->v.texture("#mat"+b[6])).end();
                                    for(var d:net.minecraft.core.Direction.Plane.HORIZONTAL){
                                        getVariantBuilder(site).partialState()
                                                .with(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING,d)
                                                .with(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT,lit)
                                                .modelForState().modelFile(model).rotationY(((int)d.toYRot()+180)%360).addModel();
                                    }
                                    if(!lit && site!=com.nucleolab.engineering.Engineering.CANNON.get())simpleBlockItem(site,model);
                                }
                                if(site==com.nucleolab.engineering.Engineering.CANNON.get())
                                    itemModels().getBuilder(key).parent(itemModels().getExistingFile(mcLoc("item/generated")))
                                            .texture("layer0",NucleoLab.id("item/"+key));
                                continue;
                            }
                            if(block instanceof com.nucleolab.ocean.Mooring || block instanceof com.nucleolab.ocean.Mooring.Riser){
                                var key=holder.getId().getPath();
                                getVariantBuilder(block).forAllStates(state->{
                                    int h=block instanceof com.nucleolab.ocean.Mooring?0:state.getValue(com.nucleolab.ocean.Mooring.HEIGHT);
                                    boolean live=state.getValue(com.nucleolab.ocean.Mooring.LIVE);
                                    var model=models().getBuilder(key+"_"+h+(live?"_live":"")).parent(models().getExistingFile(mcLoc("block/block")));
                                    String[] paints={"abyss_keel","abyss_brace","abyss_glass",!live?"abyss_glass":"abyss_lens","abyss_foam"};
                                    model.texture("particle",NucleoLab.id("block/"+paints[0]));
                                    for(int i=0;i<paints.length;i++)model.texture("mat"+i,NucleoLab.id("block/"+paints[i]));
                                    for(var b:VoxelClean.clean(com.nucleolab.ocean.Mooring.pieces(h)))
                                        model.element().from(b[0],b[1],b[2]).to(b[3],b[4],b[5])
                                                .allFaces((face,v)->v.texture("#mat"+b[6])).end();
                                    return ConfiguredModel.builder().modelFile(model).build();
                                });
                                if(block instanceof com.nucleolab.ocean.Mooring)
                                    itemModels().getBuilder(key).parent(itemModels().getExistingFile(mcLoc("item/generated")))
                                            .texture("layer0",NucleoLab.id("item/"+key));
                                continue;
                            }
                            if(block instanceof com.nucleolab.ocean.DiveLight){
                                simpleBlock(block,models().getBuilder("dive_light").texture("particle",NucleoLab.id("block/abyss_lens")));
                                continue;
                            }
                            if (LightModels.has(block)) {
                                var key = holder.getId().getPath();
                                getVariantBuilder(block).forAllStates(s -> ConfiguredModel.builder()
                                        .modelFile(illumination.model(key, s)).rotationY(illumination.rotation(s)).build());
                                var view = block.defaultBlockState();
                                if (block instanceof com.nucleolab.light.HandTorch)
                                    view = view.setValue(com.nucleolab.light.HandTorch.FIRE, 0);
                                if (block instanceof com.nucleolab.light.Wire)
                                    view = view.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WEST,true)
                                            .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.EAST,true);
                                if(block==com.nucleolab.expedition.Polar.CORE.get()||block==com.nucleolab.expedition.Polar.PLATE.get()){
                                    var loaded=view.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT,true);
                                    itemModels().getBuilder(key).parent(illumination.model(key,view)).override()
                                            .predicate(NucleoLab.id("field_sample"),1).model(illumination.model(key,loaded)).end();
                                }else simpleBlockItem(block, illumination.model(key, view));
                                continue;
                            }
                            if (GridModels.has(block)) {
                                var key = holder.getId().getPath();
                                getVariantBuilder(block).forAllStates(s -> ConfiguredModel.builder()
                                        .modelFile(microgrid.model(key, s)).rotationY(microgrid.rotation(s)).build());
                                var view = block.defaultBlockState();
                                if (block instanceof com.nucleolab.grid.Bus)
                                    view = view.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WEST,true)
                                            .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.EAST,true);
                                if(block instanceof com.nucleolab.hv.LineBlock line)
                                    simpleBlockItem(block,microgrid.miniature(key,line.kind));
                                else if(!(block instanceof com.nucleolab.hv.LineSection))simpleBlockItem(block,microgrid.model(key,view));
                                continue;
                            }
                            if (block == NucleoLab.STATION_TOP.get()) {
                                // The lower model already draws every part, including the overhang.
                                simpleBlock(block, models().getBuilder("station_top")
                                        .texture("particle", NucleoLab.id("block/lab_brass")));
                                continue;
                            }
                            if(block instanceof com.nucleolab.field.HardyCrop crop){
                                String key=holder.getId().getPath();
                                getVariantBuilder(crop).forAllStates(s->{
                                    int age=s.getValue(net.minecraft.world.level.block.CropBlock.AGE);
                                    String stage=key+"_"+(age==7?3:age*3/7);
                                    var plant=models().crop(stage,NucleoLab.id("block/"+stage)).renderType("minecraft:cutout");
                                    return ConfiguredModel.builder().modelFile(plant).build();
                                });
                                itemModels().basicItem(crop.asItem());
                                continue;
                            }
                            if(block instanceof com.nucleolab.oncology.Station || block instanceof com.nucleolab.oncology.FlashSuite){
                                String key=holder.getId().getPath();
                                if(block instanceof com.nucleolab.oncology.FlashSuite){
                                    var models=new java.util.ArrayList<net.neoforged.neoforge.client.model.generators.BlockModelBuilder>();
                                    for(int i=0;i<=18;i++)models.add(ClinicModels.build(models().getBuilder(key+"_"+i),
                                        com.nucleolab.oncology.ClinicGeometry.ring(i)));
                                    getVariantBuilder(block).forAllStates(s->ConfiguredModel.builder()
                                        .modelFile(models.get(s.getValue(com.nucleolab.oncology.FlashSuite.PART)))
                                        .rotationY(((int)s.getValue(com.nucleolab.oncology.FlashSuite.FACE).toYRot()+180)%360).build());
                                    simpleBlockItem(block,models.get(7));
                                }else{
                                    var model=ClinicModels.build(models().getBuilder(key),com.nucleolab.oncology.Station.parts(key));
                                    getVariantBuilder(block).forAllStates(s->{
                                        var facing=s.getValue(com.nucleolab.oncology.Station.FACE);
                                        return ConfiguredModel.builder().modelFile(model)
                                            .rotationX(facing==net.minecraft.core.Direction.UP?270:facing==net.minecraft.core.Direction.DOWN?90:0)
                                            .rotationY(facing.getAxis().isVertical()?0:((int)facing.toYRot()+180)%360).build();
                                    });
                                    simpleBlockItem(block,model);
                                }
                                continue;
                            }
                            if(block instanceof com.nucleolab.climate.ScienceBlock science){
                                var m=scienceModel(science,false);
                                if(science instanceof com.nucleolab.climate.ScienceBlock.Power){
                                    var clean=science instanceof com.nucleolab.climate.ScienceBlock.Boiler?
                                            scienceModel(science,true):m;
                                    getVariantBuilder(block).forAllStates(state->ConfiguredModel.builder()
                                            .modelFile(state.hasProperty(com.nucleolab.climate.ScienceBlock.Boiler.CLEAN)
                                                    &&state.getValue(com.nucleolab.climate.ScienceBlock.Boiler.CLEAN)?clean:m)
                                            .rotationY(((int)state.getValue(com.nucleolab.climate.ScienceBlock.AXIS).toYRot()+180)%360).build());
                                    simpleBlockItem(block,m);
                                }else simpleBlockWithItem(block,m);
                                continue;
                            }
                            if (block instanceof com.nucleolab.fusionlab.FusionAuxiliary aux) {
                                String name = holder.getId().getPath();
                                var on = instruments.auxiliary(name, aux, true);
                                var off = instruments.auxiliary(name + "_off", aux, false);
                                getVariantBuilder(block).forAllStates(s -> ConfiguredModel.builder()
                                        .modelFile(s.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.ENABLED) ? on : off)
                                        .rotationY(((int)s.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING)
                                                .toYRot()+180)%360).build());
                                simpleBlockItem(block, on);
                                continue;
                            }
                            if (block instanceof com.nucleolab.metrology.ReferenceHeadBlock head) {
                                var model=instruments.reference(holder.getId().getPath(),head.frame);
                                getVariantBuilder(block).forAllStates(s -> ConfiguredModel.builder().modelFile(model)
                                        .rotationY(((int)s.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING)
                                                .toYRot()+180)%360).build());
                                simpleBlockItem(block,model);
                                continue;
                            }
                            if (block instanceof ArcSection section) {
                                var cells = new java.util.HashMap<String,net.neoforged.neoforge.client.model.generators.ModelFile>();
                                section.profiles().forEach((name,strips)->{
                                    var model=models().getBuilder("rim/"+name).texture("particle","nucleolab:block/lab_ceramic");
                                    if(name.startsWith("canopy_") || name.startsWith("field_analog_")
                                            && strips.stream().anyMatch(part->"lab_pane".equals(part.surface())))
                                        model.renderType("minecraft:translucent");
                                    if(section instanceof ArcSection.Field) {
                                        for(var strip:strips)model.texture(strip.surface(),"nucleolab:block/"+strip.surface());
                                        model.customLoader((builder,files)->new net.neoforged.neoforge.client.model.generators.CustomLoaderBuilder<>(
                                                NucleoLab.id("field"),builder,files,false) {
                                            @Override public JsonObject toJson(JsonObject json) {
                                                var result=super.toJson(json);
                                                result.addProperty("profile",name);
                                                return result;
                                            }
                                        });
                                    } else {
                                        var raw=new java.util.ArrayList<VoxelClean.FloatBox>(strips.size());
                                        for(var strip:strips) raw.add(new VoxelClean.FloatBox(strip.x(),strip.y(),strip.z(),strip.x2(),strip.y2(),strip.z2(),strip.surface()));
                                        for(var strip:VoxelClean.deZFight(raw)) {
                                            String face=strip.material();
                                            model.texture(face,"nucleolab:block/"+face);
                                            model.element().from(strip.x0(),strip.y0(),strip.z0())
                                                    .to(strip.x1(),strip.y1(),strip.z1()).textureAll("#"+face).end();
                                        }
                                    }
                                    cells.put(name,model);
                                });
                                segmentModels(section,s->ConfiguredModel.builder()
                                        .modelFile(cells.get(ArcSection.key(s)))
                                        .rotationY(((int)s.getValue(ArcSection.FACE).toYRot()+180)%360).build());
                                simpleBlockItem(block,cells.get(ArcSection.key(block.defaultBlockState())));
                                continue;
                            }
                            if (block instanceof com.nucleolab.isotope.SourceStation
                                    || block instanceof com.nucleolab.isotope.SourceStation.Receiver) {
                                var name = holder.getId().getPath();
                                var model = instruments.station(name, blockTexture(block), blockTexture(block));
                                if (block instanceof com.nucleolab.isotope.SourceStation) {
                                    var live = models().getBuilder(name + "_live").parent(model)
                                            .texture("dial", modLoc("block/" + name + "_live"));
                                    getVariantBuilder(block).forAllStates(s -> ConfiguredModel.builder()
                                            .modelFile(s.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT)
                                                    ? live : model)
                                            .rotationY(((int)s.getValue(com.nucleolab.isotope.SourceStation.FACE).toYRot() + 180) % 360)
                                            .build());
                                } else horizontalBlock(block, model);
                                simpleBlockItem(block, model);
                                continue;
                            }
                            if (block instanceof InstrumentSection) {
                                var sections = new java.util.HashMap<String, net.neoforged.neoforge.client.model.generators.ModelFile>();
                                InstrumentLayout.sections().forEach((name,cell) -> sections.put(name,instruments.cell(cell)));
                                getVariantBuilder(block).forAllStates(state -> ConfiguredModel.builder()
                                        .modelFile(sections.get(state.getValue(InstrumentSection.PART)))
                                        .rotationY(((int)state.getValue(InstrumentSection.FACE).toYRot()+180)%360)
                                        .build());
                                continue;
                            }
                            if (block.defaultBlockState().hasProperty(com.nucleolab.machine.LabFixtures.HEAD)
                                    || block == DetectorContent.MCA_SPECTROMETER.get()) {
                                String id=holder.getId().getPath();
                                boolean mca=block==DetectorContent.MCA_SPECTROMETER.get();
                                var head=mca?com.nucleolab.machine.LabFixtures.ASSAY:com.nucleolab.machine.LabFixtures.HEAD;
                                var face=mca?com.nucleolab.detector.McaSpectrometerBlock.FACING:com.nucleolab.machine.LabFixtures.FRONT;
                                var variants=new net.neoforged.neoforge.client.model.generators.ModelFile[mca?5:4];
                                for(int i=0;i<variants.length;i++){
                                    var key=com.nucleolab.machine.LabFixtures.model(id,i);
                                    variants[i]=mca?instruments.controller(key,blockTexture(DetectorContent.MCA_LEAD_CASTLE.get()),
                                            blockTexture(block),blockTexture(block)):instruments.station(key,blockTexture(block),blockTexture(block));
                                }
                                var full=block instanceof FloorInstrumentBlock?
                                        instruments.cell(InstrumentLayout.of(id).get(net.minecraft.core.BlockPos.ZERO)):null;
                                getVariantBuilder(block).forAllStates(s->{
                                    var dir=full==null?null:s.getValue(FloorInstrumentBlock.MODE).front;
                                    return ConfiguredModel.builder().modelFile(dir==null?variants[s.getValue(head)]:full)
                                            .rotationY(((int)(dir==null?s.getValue(face):dir).toYRot()+180)%360).build();
                                });
                                simpleBlockItem(block,variants[0]);
                                continue;
                            }
                            if (block instanceof com.nucleolab.machine.SpectrometerBench) {
                                var heads=new net.neoforged.neoforge.client.model.generators.ModelFile[4];
                                for(int i=0;i<heads.length;i++)
                                    heads[i]=instruments.station(com.nucleolab.machine.SpectrometerBench.model(i),
                                            blockTexture(block),blockTexture(block));
                                var full=instruments.cell(InstrumentLayout.of(holder.getId().getPath()).get(net.minecraft.core.BlockPos.ZERO));
                                getVariantBuilder(block).forAllStates(state -> {
                                    var front=state.getValue(FloorInstrumentBlock.MODE).front;
                                    int head=state.getValue(com.nucleolab.machine.SpectrometerBench.HEAD);
                                    return ConfiguredModel.builder().modelFile(front!=null&&head==0?full:heads[head])
                                            .rotationY(front==null?0:((int)front.toYRot()+180)%360).build();
                                });
                                simpleBlockItem(block,heads[0]);
                                continue;
                            }
                            if (block instanceof FloorInstrumentBlock) {
                                var name = holder.getId().getPath();
                                var compact = instruments.station(name,blockTexture(block),blockTexture(block));
                                var full = instruments.cell(InstrumentLayout.of(name).get(net.minecraft.core.BlockPos.ZERO));
                                getVariantBuilder(block).forAllStates(state -> {
                                    var front = state.getValue(FloorInstrumentBlock.MODE).front;
                                    if (front == null) return ConfiguredModel.builder().modelFile(compact).build();
                                    return ConfiguredModel.builder().modelFile(full)
                                            .rotationY(((int)front.toYRot()+180)%360).build();
                                });
                                simpleBlockItem(block,compact);
                                continue;
                            }
                            if (block instanceof com.nucleolab.machine.EquipmentBlock part) {
                                var id=part.model;
                                var m=instruments.equipment(id,id,blockTexture(block));
                                if (block == ParticleContent.COIL.get()) {
                                    var reverse=instruments.equipment(id,id+"_reverse",blockTexture(block).withSuffix("_reverse"));
                                    getVariantBuilder(block).forAllStates(s -> new ConfiguredModel[]{
                                            new ConfiguredModel(s.getValue(ElectromagnetCoilBlock.REVERSED)?reverse:m)});
                                } else if (block instanceof com.nucleolab.machine.EquipmentBlock.Line) {
                                    getVariantBuilder(block).forAllStates(s -> {
                                        var axis=s.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS);
                                        return ConfiguredModel.builder().modelFile(m)
                                                .rotationX(axis.isVertical()?90:0)
                                                .rotationY(axis==net.minecraft.core.Direction.Axis.X?270:0).build();
                                    });
                                } else simpleBlock(block,m);
                                simpleBlockItem(block,m);
                                continue;
                            }
                            if (block == ParticleContent.CHAMBER.get()) {
                                var side = blockTexture(block);
                                var chamber = models().getBuilder(holder.getId().getPath())
                                        .parent(models().getExistingFile(mcLoc("block/block")))
                                        .texture("particle", side).texture("side", side)
                                        .texture("bottom", side.withSuffix("_base")).texture("top", side.withSuffix("_top"));
                                InstrumentModels.geometry(chamber, holder.getId().getPath());
                                simpleBlockWithItem(block, chamber);
                                continue;
                            }
                            if (block == FuelContent.RACK.get()) {
                                var side = blockTexture(block);
                                var rack = models().getBuilder(holder.getId().getPath())
                                        .parent(models().getExistingFile(mcLoc("block/block")))
                                        .texture("particle", side).texture("side", side).texture("top", side.withSuffix("_top"));
                                InstrumentModels.geometry(rack, holder.getId().getPath());
                                simpleBlockWithItem(block, rack);
                                continue;
                            }
                            if (block == ColliderContent.CONTROLLER.get()) {
                                var model = instruments.controller(holder.getId().getPath(), blockTexture(ColliderContent.PIPE.get()),
                                        blockTexture(block), blockTexture(ColliderContent.PIPE.get()).withSuffix("_top"));
                                horizontalBlock(block, model);
                                simpleBlockItem(block, model);
                                continue;
                            }
                            if (block == FusionContent.CONTROLLER.get()) {
                                var model = instruments.controller(holder.getId().getPath(), blockTexture(FusionContent.BLANKET.get()),
                                        blockTexture(block), blockTexture(FusionContent.BLANKET.get()).withSuffix("_top"));
                                horizontalBlock(block, model);
                                simpleBlockItem(block, model);
                                continue;
                            }
                            if (block == FusionLabContent.CONTROLLER.get()) {
                                var side = blockTexture(FusionLabContent.CRYOSTAT_WALL.get());
                                var model = instruments.controller(holder.getId().getPath(), side, blockTexture(block), side);
                                horizontalBlock(block, model);
                                simpleBlockItem(block, model);
                                continue;
                            }
                            if (block == FusionLabContent.LASER_ICF_CONTROLLER.get()) {
                                var side = blockTexture(FusionLabContent.TARGET_CHAMBER_HULL.get());
                                var model = instruments.controller(holder.getId().getPath(), side, blockTexture(block), side);
                                horizontalBlock(block, model);
                                simpleBlockItem(block, model);
                                continue;
                            }
                            if (block == FusionLabContent.Z_PINCH_CONTROLLER.get()
                                    || block == FusionLabContent.CRAFT_CONTROLLER.get()) {
                                var side = blockTexture(FusionLabContent.CRYOSTAT_WALL.get());
                                var model = instruments.controller(holder.getId().getPath(), side, blockTexture(block), side);
                                horizontalBlock(block, model);
                                simpleBlockItem(block, model);
                                continue;
                            }
                            if (block == DetectorContent.CRYSTAL_FURNACE_CONTROLLER.get()) {
                                var side = blockTexture(DetectorContent.CRYSTAL_FURNACE_CASING.get());
                                var model = instruments.controller(holder.getId().getPath(), side, blockTexture(block), side);
                                horizontalBlock(block, model);
                                simpleBlockItem(block, model);
                                continue;
                            }
                            if (block == DetectorContent.CVD_REACTOR_CONTROLLER.get()) {
                                var side = blockTexture(DetectorContent.CVD_CHAMBER_CASING.get());
                                var model = instruments.controller(holder.getId().getPath(), side, blockTexture(block), side);
                                horizontalBlock(block, model);
                                simpleBlockItem(block, model);
                                continue;
                            }
                            if (block == DetectorContent.HPGE_CRYOSTAT.get()) {
                                var side = blockTexture(DetectorContent.MCA_LEAD_CASTLE.get());
                                var model = instruments.controller(holder.getId().getPath(), side, blockTexture(block), side);
                                horizontalBlock(block, model);
                                simpleBlockItem(block, model);
                                continue;
                            }
                            if (block == PlantContent.REACTOR_CONTROLLER.get()) {
                                var hull = blockTexture(PlantContent.VESSEL_HULL.get());
                                var model = instruments.controller(holder.getId().getPath(), hull, blockTexture(block), hull);
                                horizontalBlock(block, model);
                                simpleBlockItem(block, model);
                                continue;
                            }
                            if (block == PlantContent.TURBINE_CONTROLLER.get()) {
                                var side = blockTexture(PlantContent.TURBINE_CASING.get());
                                var model = instruments.controller(holder.getId().getPath(), side, blockTexture(block), side);
                                horizontalBlock(block, model);
                                simpleBlockItem(block, model);
                                continue;
                            }
                            if (block == PlantContent.CONDENSER_BASIN.get()
                                    || block == PlantContent.PROCESS_HEAT_REFORMER.get()
                                    || block == PlantContent.ONLINE_REFUEL_MACHINE.get()
                                    || block == PlantContent.COOLANT_HEATER.get()
                                    || block == PlantContent.CRDM_DRIVE.get() || block == PlantContent.COOLANT_PUMP.get()
                                    || block == PlantContent.PRESSURIZER.get() || block == PlantContent.STEAM_GENERATOR.get()
                                    || block == PlantContent.INTERMEDIATE_HX.get() || block == PlantContent.SALT_DRAIN_TANK.get()
                                    || block == FusionLabContent.TOROIDAL_COIL.get() || block == FusionLabContent.HTS_COIL.get()
                                    || block == FusionLabContent.COPPER_COIL.get() || block == FusionLabContent.STELLARATOR_COIL.get()
                                    || block == FusionLabContent.CENTRAL_SOLENOID.get() || block == FusionLabContent.TUNGSTEN_DIVERTOR.get()
                                    || block == FusionLabContent.NBI_INJECTOR.get() || block == FusionLabContent.CRYO_PLANT.get()
                                    || block == FusionLabContent.LASER_BEAMLINE_PORT.get()
                                    || block == FusionLabContent.HOHLRAUM_PEDESTAL.get()
                                    || block == FusionLabContent.CAPACITOR_BANK.get()
                                    || block == FusionLabContent.MARX_TRANSMISSION_LINE.get()
                                    || block == FusionLabContent.Z_PINCH_WIRE_ARRAY.get()
                                    || block == FusionLabContent.MAGNET_QUENCH_BAY.get()
                                    || block == FusionLabContent.DIVERTOR_HEAT_TESTBED.get()
                                    || block == FusionLabContent.BLANKET_BREEDING_RIG.get()
                                    || block == DetectorContent.CRYSTAL_PULLER_HEAD.get()
                                    || block == DetectorContent.POLYMERIZATION_BENCH.get()
                                    || block == DetectorContent.OPTICAL_POLISHING_BENCH.get()
                                    || block == DetectorContent.GLOVEBOX_ASSEMBLY_BENCH.get()
                                    || block == DetectorContent.MCA_LEAD_CASTLE.get()
                                    || block == DetectorContent.GAS_TUBE_FABRICATOR.get()
                                    || block == DetectorContent.GAS_DETECTOR_TEST_BENCH.get()
                                    || block == DetectorContent.LN2_DEWAR_TANK.get()
                                    || block == DetectorContent.HPGE_DETECTOR_HEAD.get()
                                    || block == DetectorContent.SEMICONDUCTOR_FAB_BENCH.get()
                                    || block == DetectorContent.SEMICONDUCTOR_TEST_BENCH.get()
                                    || block == IcContent.NEUTRON_DETECTOR_BENCH.get()
                                    || block == IcContent.NIM_ELECTRONICS_CRATE.get()
                                    || block == IcContent.RPS_VOTING_CABINET.get()
                                    || block == IcContent.AUTO_CRDM_CONTROLLER.get()
                                    || block == IcContent.AREA_RADIATION_MONITOR.get()
                                    || block == IcContent.CONTROL_ROOM_CONSOLE.get()
                                    || block == AdvancedContent.ZONE_REFINING_FURNACE.get()
                                    || block == AdvancedContent.OPTOELECTRONICS_FAB_BENCH.get()
                                    || block == AdvancedContent.METROLOGY_BENCH.get()
                                    || block == AdvancedContent.MODERN_SPECTROMETER_BENCH.get()
                                    || block == AdvancedContent.DOSIMETRY_READER_OVEN.get()
                                    || block == AdvancedContent.BEAM_PROFILER_2D.get()
                                    || block == MetrologyContent.DOSIMETRY_PRIMARY_STANDARD.get()
                                    || block == MetrologyContent.ISO_DOSIMETRY_RAIL.get()
                                    || block == MetrologyContent.ABSOLUTE_ACTIVITY_BENCH.get()
                                    || block == MetrologyContent.CLINICAL_CALIBRATOR_BENCH.get()
                                    || block == MetrologyContent.MANGANESE_BATH_TANK.get()
                                    || block == MetrologyContent.NEUTRON_CALIBRATION_HALL.get()
                                    || block == AcceleratorContent.TANDEM_LINAC_INJECTOR.get()
                                    || block == AcceleratorContent.RING_ACCELERATOR_CONSOLE.get()
                                    || block == AcceleratorContent.ISOTOPE_TARGET_STATION.get()
                                    || block == AcceleratorContent.HOT_CELL_WORKSTATION.get()
                                    || block == AcceleratorContent.RADIOTHERAPY_GANTRY.get()
                                    || block == MegascienceContent.SPALLATION_NEUTRON_SOURCE.get()
                                    || block == MegascienceContent.SYNCHROTRON_LIGHT_SOURCE.get()
                                    || block == MegascienceContent.ONION_COLLIDER_HALL.get()
                                    || block == MegascienceContent.DEEP_UNDERGROUND_LAB.get()
                                    || block == MegascienceContent.COSMIC_RIB_OBSERVATORY.get()
                                    || block == AdvancedEngContent.FUEL_CASCADE_PUREX_BENCH.get()
                                    || block == AdvancedEngContent.CONTAINMENT_SAFETY_CONSOLE.get()
                                    || block == AdvancedEngContent.MATERIALS_PIE_HOTCELL.get()
                                    || block == AdvancedEngContent.NUCLEAR_FORENSICS_BENCH.get()
                                    || block == AdvancedEngContent.DATING_ASTROPHYSICS_LAB.get()
                                    || block == AdvancedEngContent.AEROSPACE_NDT_BENCH.get()
                                    || block == FrontierContent.NUCLEAR_ROCKET_TEST_STAND.get()
                                    || block == FrontierContent.KILOPOWER_SPACE_REACTOR.get()
                                    || block == FrontierContent.ADS_TRANSMUTATION_CONSOLE.get()
                                    || block == FrontierContent.NUCLEAR_QUIZ_TERMINAL.get()
                                    || block == FrontierContent.NUCLEAR_TROPHY_PEDESTAL.get()
                                    || block == MedicineContent.SPECT.get()
                                    || block == MedicineContent.PET_CT_SCANNER_CONSOLE.get()
                                    || block == MedicineContent.NEUTRON_CROSS_SECTION_BENCH.get()
                                    || block == MedicineContent.EMERGENCY_DRILL_CONSOLE.get()
                                    || block == NobelContent.BUBBLE_CHAMBER_CONSOLE.get()
                                    || block == NobelContent.SOLAR_NEUTRINO_OBSERVATORY.get()
                                    || block == NobelContent.MOSSBAUER_GRAVITY_TOWER.get()
                                    || block == QuantumContent.BINDING_ENERGY_BENCH.get()
                                    || block == QuantumContent.PENNING_TRAP_SPECTROMETER.get()
                                    || block == QuantumContent.WU_PARITY_CRYOSTAT.get()
                                    || block == AppliedContent.INDUSTRIAL_IRRADIATOR_CONSOLE.get()
                                    || block == AppliedContent.RADON_MITIGATION_BENCH.get()
                                    || block == AppliedContent.SPACE_RTG_BAY_CONSOLE.get()
                                    || block == CentennialContent.MUOGRAPHY_SCANNER_CONSOLE.get()
                                    || block == CentennialContent.TRITIUM_FUEL_PLANT_CONSOLE.get()
                                    || block == HistoryContent.OKLO_REACTOR_CONSOLE.get()
                                    || block == HistoryContent.CP1_PILE_CONSOLE.get()
                                    || block == HistoryContent.AMS_SPECTROMETER_CONSOLE.get()
                                    || block == PrecisionContent.NEUTRON_DIFFRACTOMETER_CONSOLE.get()
                                    || block == PrecisionContent.UCN_LIFETIME_BOTTLE_CONSOLE.get()
                                    || block == PrecisionContent.MUON_G2_RING_CONSOLE.get()
                                    || block == CosmosContent.ANTIMATTER_TRAP_CONSOLE.get()
                                    || block == CosmosContent.GW_KILONOVA_CONSOLE.get()
                                    || block == CosmosContent.SOLAR_CORE_CONSOLE.get()
                                    || block == EngFrontierContent.MEDICAL_CYCLOTRON_CONSOLE.get()
                                    || block == EngFrontierContent.MSR_CHEMISTRY_CONSOLE.get()
                                    || block == EngFrontierContent.DIVERTOR_PLASMA_CONSOLE.get()
                                    || block == Grand20Content.DOUBLE_BETA_CONSOLE.get()
                                    || block == Grand20Content.NEP_THRUSTER_CONSOLE.get()
                                    || block == Grand20Content.DISRUPTION_SPI_CONSOLE.get()
                                    || block == QuantumBioContent.MRI_NMR_CONSOLE.get()
                                    || block == QuantumBioContent.RADIOBIOLOGY_LAB_CONSOLE.get()
                                    || block == QuantumBioContent.NUCLEAR_CLOCK_CONSOLE.get()
                                    || block == Civ22Content.HEAVY_WATER_TOWER_CONSOLE.get()
                                    || block == Civ22Content.ANEUTRONIC_FRC_CONSOLE.get()
                                    || block == Civ22Content.NUCLEAR_COGENERATION_CONSOLE.get()
                                    || block == FusionContent.COIL.get() || block == FusionContent.BLANKET.get()
                                    || block == ColliderContent.PIPE.get() || block == ColliderContent.DISPLAY.get()
                                    || block == ColliderContent.DETECTOR.get()
                                    || block == FuelContent.CENTRIFUGE.get() || block == FuelContent.KILN.get()
                                    || block == FuelContent.WASTE.get() || block == AppsContent.MEDICAL.get() || block == AppsContent.IRRADIATOR.get()
                                    || block == AppsContent.RTG.get() || block == ParticleContent.CYCLOTRON.get()
                                    || block == ParticleContent.BENCH.get()) {
                                var top = blockTexture(block).withSuffix("_top");
                                var name = holder.getId().getPath();
                                simpleBlockWithItem(block, block instanceof com.nucleolab.machine.MachineBlock
                                        ? instruments.station(name, blockTexture(block), top)
                                        : models().cubeBottomTop(name, blockTexture(block), top, top));
                                continue;
                            }
                            if (block == ReactorContent.CONTROLLER.get()) {
                                var side = blockTexture(ReactorContent.WALL.get());
                                // The exchanger can cover the front. Keep the console visible from the pool rim.
                                var model = instruments.controller(holder.getId().getPath(), side, blockTexture(block), blockTexture(block));
                                horizontalBlock(block, model);
                                simpleBlockItem(block, model);
                                continue;
                            }
                            if (block instanceof com.nucleolab.sample.NuclideAnalyzerBlock) {
                                simpleBlockWithItem(block, instruments.station(holder.getId().getPath(),
                                        blockTexture(block), blockTexture(block)));
                                continue;
                            }
                            var model = models().cubeAll(holder.getId().getPath(), blockTexture(block));
                            if (block == RadiationContent.LEAD_GLASS.get() || block == FusionContent.WINDOW.get()
                                    || block == PlantContent.VESSEL_WINDOW.get() || block == PlantContent.COOLANT_PIPE.get()
                                    || block == PlantContent.TURBINE_WINDOW.get()
                                    || block == FrontierContent.ACRYLIC_VESSEL_SHELL.get()
                                    || block == NobelContent.BUBBLE_CHAMBER_WINDOW.get()
                                    || block == CosmosContent.BOREXINO_SCINTILLATOR_DOME.get()
                                    || block == QuantumBioContent.MICROBEAM_CELL_CHAMBER.get())
                                model.renderType("minecraft:translucent");
                            simpleBlockWithItem(block, model);
                        }
                    }
                });
        generator.addProvider(event.includeClient(),
                new ItemModelProvider(output, NucleoLab.MODID, event.getExistingFileHelper()) {
                    @Override
                    protected void registerModels() {
                        NucleoLab.ITEMS.getEntries().forEach(holder -> {
                            if(holder.get()==com.nucleolab.field.Field.PROBE.get()){
                                var model=getBuilder("gamma_prospector").parent(getExistingFile(mcLoc("block/block")));
                                ClinicModels.build(model,com.nucleolab.field.FieldModels.parts("gamma_prospector"));
                            }else if(holder.get()==com.nucleolab.oncology.Clinic.MONITOR.get()){
                                var model=getBuilder("radon_monitor").parent(getExistingFile(mcLoc("block/block")));
                                ClinicModels.build(model,com.nucleolab.oncology.ClinicGeometry.parts("radon_monitor"));
                            }else if (!(holder.get() instanceof BlockItem)) basicItem(holder.get());
                        });
                    }
                });
        generator.addProvider(event.includeServer(), new SnbtToNbt(output,
                List.of(Path.of(System.getProperty("nucleolab.templates", "../src/main/templates")))).addFilter(com.nucleolab.command.VillageSchool::template));
        var lookup = event.getLookupProvider();
        generator.addProvider(event.includeServer(), new DatapackBuiltinEntriesProvider(output, lookup,
                LabWorldgen.registries(), Set.of(NucleoLab.MODID)));
        generator.addProvider(event.includeServer(),new net.minecraft.data.tags.TagsProvider<net.minecraft.world.entity.ai.village.poi.PoiType>(
            output,net.minecraft.core.registries.Registries.POINT_OF_INTEREST_TYPE,lookup,NucleoLab.MODID,event.getExistingFileHelper()){
            @Override protected void addTags(net.minecraft.core.HolderLookup.Provider registries){
                tag(net.minecraft.tags.PoiTypeTags.ACQUIRABLE_JOB_SITE).add(com.nucleolab.climate.ClimateContent.SCHOOL.getKey(),com.nucleolab.oncology.Clinic.SITE.getKey(),com.nucleolab.engineering.Engineering.DESK.getKey());
            }
        });
        generator.addProvider(event.includeServer(), new LabRecipes(output, lookup));
        generator.addProvider(event.includeServer(), new AdvancementProvider(output, lookup, event.getExistingFileHelper(),
                List.of((registries, save, files) -> {
            for (var spec : NuclideRegistry.core()) {
                new Advancement.Builder()
                        .addCriterion("identified", CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                        .save(save, NucleoLab.id("discovery/" + spec.id()), files);
            }
            // Keep paths at most two steps deep so all goals stay visible after a reset.
            var notebook = new Advancement.Builder()
                    .display(GuideContent.NOTEBOOK.toStack(), Component.translatable("itemGroup.nucleolab"),
                            Component.translatable("guide.nucleolab.intro"), NucleoLab.id("textures/block/reactor_pool_wall.png"),
                            AdvancementType.TASK, false, false, false)
                    .addCriterion("started", CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                    .save(save, GuideContent.FIELD_NOTES, files);
            for(String id:List.of("scholar","smelt","graphite","district","capture","blue")){
                var icon=switch(id){
                    case "scholar"->com.nucleolab.climate.ClimateContent.COMPASS.toStack();
                    case "graphite"->com.nucleolab.climate.ClimateContent.GRAPHITE.toStack();
                    case "smelt"->com.nucleolab.climate.ClimateContent.Kind.FURNACE.block.toStack();
                    case "district"->com.nucleolab.climate.ClimateContent.Kind.GRID.block.toStack();
                    case "capture"->com.nucleolab.climate.ClimateContent.STONE.toStack();
                    default->new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.WHEAT);
                };
                new Advancement.Builder().parent(notebook).display(icon,com.nucleolab.climate.School.text("ach."+id),
                    com.nucleolab.climate.School.text("goal."+id),null,AdvancementType.TASK,true,false,false)
                    .addCriterion("done",CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                    .save(save,NucleoLab.id("climate/"+id),files);
            }
            for (String id : List.of("rekindle", "powered", "turbine")) {
                var icon = switch (id) {
                    case "rekindle" -> com.nucleolab.light.Lighting.WICK.toStack();
                    case "powered" -> com.nucleolab.light.Lighting.STRIP.toStack();
                    default -> com.nucleolab.light.Lighting.BAY.toStack();
                };
                new Advancement.Builder().parent(notebook)
                        .display(icon, com.nucleolab.light.Lighting.say("ach." + id),
                                com.nucleolab.light.Lighting.say("goal." + id), null,
                                AdvancementType.GOAL, true, false, false)
                        .addCriterion("done",CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                        .save(save, NucleoLab.id("lighting/" + id), files);
            }
            for (String key : List.of("drive","survey","archive","continuity","refit","uplink","alloy","cosmic")) {
                var icon=switch (key) {
                    case "drive" -> com.nucleolab.expedition.Expedition.KIT.toStack();
                    case "refit" -> com.nucleolab.expedition.Polar.PLANT.toStack();
                    case "uplink" -> com.nucleolab.expedition.Polar.Gear.DISH.item.toStack();
                    case "alloy" -> com.nucleolab.expedition.Polar.CORE.toStack();
                    case "cosmic" -> com.nucleolab.expedition.Polar.PLATE.toStack();
                    case "survey","archive" -> com.nucleolab.expedition.Expedition.SLATE.toStack();
                    default -> com.nucleolab.expedition.Expedition.HUB.toStack();
                };
                new Advancement.Builder().parent(notebook)
                        .display(icon,com.nucleolab.expedition.Expedition.say("ach."+key),
                                com.nucleolab.expedition.Expedition.say("goal."+key),null,
                                AdvancementType.GOAL,true,false,false)
                        .addCriterion("done",CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                        .save(save,NucleoLab.id("expedition/"+key),files);
            }
            for(String key:List.of("steward","five","curator")){
                var icon=switch(key){
                    case "steward"->com.nucleolab.museum.Museum.JOURNAL.toStack();
                    case "five"->com.nucleolab.museum.Museum.MEDAL.toStack();
                    default->com.nucleolab.museum.Museum.PEDESTAL.toStack();
                };
                new Advancement.Builder().parent(notebook)
                        .display(icon,com.nucleolab.museum.Museum.text("ach."+key),com.nucleolab.museum.Museum.text("goal."+key),
                                null,key.equals("five")?AdvancementType.CHALLENGE:AdvancementType.GOAL,true,false,false)
                        .addCriterion("done",CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                        .save(save,NucleoLab.id("museum/"+key),files);
            }
            for(String key:List.of("apprentice","commission","escort","master")){
                var icon=switch(key){
                    case "apprentice"->com.nucleolab.engineering.Engineering.TABLE.toStack();
                    case "commission"->com.nucleolab.engineering.Engineering.PROOF.toStack();
                    case "escort"->com.nucleolab.expedition.Expedition.KIT.toStack();
                    default->com.nucleolab.engineering.Engineering.CANNON.toStack();
                };
                new Advancement.Builder().parent(notebook)
                        .display(icon,com.nucleolab.engineering.Engineering.msg("ach."+key),com.nucleolab.engineering.Engineering.msg("goal."+key),
                                null,AdvancementType.GOAL,true,false,false)
                        .addCriterion("done",CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                        .save(save,NucleoLab.id("engineering/"+key),files);
            }
            for(String key:List.of("floe","line","sample","track")){
                var icon=switch(key){
                    case "floe"->com.nucleolab.ocean.SeaLab.HULL.toStack();
                    case "line"->com.nucleolab.ocean.SeaLab.LINE.toStack();
                    case "track"->com.nucleolab.ocean.SeaLab.TRACE.toStack();
                    default ->com.nucleolab.ocean.SeaLab.NODULE.toStack();
                };
                new Advancement.Builder().parent(notebook)
                        .display(icon,com.nucleolab.ocean.SeaLab.msg("ach."+key),com.nucleolab.ocean.SeaLab.msg("goal."+key),
                                null,AdvancementType.GOAL,true,false,false)
                        .addCriterion("done",CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                        .save(save,NucleoLab.id("ocean/"+key),files);
            }
            for(String key:List.of("village","science","monument","exchange")){
                var icon=switch(key){
                    case "village"->com.nucleolab.light.Lighting.LANTERN.toStack();
                    case "science"->com.nucleolab.town.Town.PLINTH.toStack();
                    case "monument"->com.nucleolab.town.Town.ORBIT.toStack();
                    default->com.nucleolab.town.Town.PLAN.toStack();
                };
                new Advancement.Builder().parent(notebook)
                        .display(icon,com.nucleolab.town.Town.text("ach."+key),
                                com.nucleolab.town.Town.text("goal."+key),null,AdvancementType.GOAL,true,false,false)
                        .addCriterion("done",CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                        .save(save,NucleoLab.id("town/"+key),files);
            }
            for(String key:List.of("span","power","backup")){
                var icon=switch(key){
                    case "span"->com.nucleolab.hv.HighVoltage.SPOOL.toStack();
                    case "power"->com.nucleolab.hv.HighVoltage.BOOST.toStack();
                    default->com.nucleolab.hv.HighVoltage.STORE.toStack();
                };
                new Advancement.Builder().parent(notebook)
                        .display(icon,com.nucleolab.hv.HighVoltage.msg("ach."+key),
                                com.nucleolab.hv.HighVoltage.msg("goal."+key),null,AdvancementType.GOAL,true,false,false)
                        .addCriterion("done",CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                        .save(save,NucleoLab.id("hv/"+key),files);
            }
            for (String id : List.of("drawer", "island", "return")) {
                var icon = switch (id) {
                    case "drawer" -> com.nucleolab.grid.Grid.PACK.toStack();
                    case "island" -> com.nucleolab.grid.Grid.TAP.toStack();
                    default -> com.nucleolab.grid.Grid.HUB.toStack();
                };
                new Advancement.Builder().parent(notebook)
                        .display(icon, com.nucleolab.grid.Grid.say("ach." + id),
                                com.nucleolab.grid.Grid.say("goal." + id), null,
                                AdvancementType.GOAL, true, false, false)
                        .addCriterion("done",CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                        .save(save, NucleoLab.id("grid/" + id), files);
            }
            for (String id : List.of("trace", "cell", "measure")) {
                var icon = switch (id) {
                    case "trace" -> com.nucleolab.isotope.Isotopes.RABBIT.toStack();
                    case "cell" -> com.nucleolab.isotope.Isotopes.DOCK.toStack();
                    default -> com.nucleolab.isotope.Isotopes.GAUGE.toStack();
                };
                new Advancement.Builder().parent(notebook)
                        .display(icon, com.nucleolab.isotope.Isotopes.text("ach." + id),
                                com.nucleolab.isotope.Isotopes.text("goal." + id), null,
                                AdvancementType.GOAL, true, false, false)
                        .addCriterion("done",CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                        .save(save,NucleoLab.id("isotope/" + id),files);
            }
            for(String id:List.of("nobel","keeper")){
                var icon=id.equals("nobel")?com.nucleolab.field.Field.OKLO.toStack():com.nucleolab.field.Field.CAN.toStack();
                new Advancement.Builder().parent(notebook)
                    .display(icon,com.nucleolab.field.Field.msg(id),com.nucleolab.field.Field.msg("goal."+id),
                        null,AdvancementType.CHALLENGE,true,true,id.equals("nobel"))
                    .addCriterion("done",CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                    .save(save,NucleoLab.id("field/"+id),files);
            }
            var branch=notebook;
            for(String id:List.of("air","early","i131","lu177","ac225","proton","carbon","bnct","flash","village")){
                var icon=switch(id){
                    case "air" -> com.nucleolab.oncology.Clinic.FAN.toStack();
                    case "early" -> com.nucleolab.oncology.Clinic.REPORT.toStack();
                    case "i131" -> com.nucleolab.oncology.Clinic.IODINE.toStack();
                    case "lu177" -> com.nucleolab.oncology.Clinic.LUTETIUM.toStack();
                    case "ac225" -> com.nucleolab.oncology.Clinic.ACTINIUM.toStack();
                    case "bnct" -> com.nucleolab.oncology.Clinic.BPA.toStack();
                    case "village" -> com.nucleolab.oncology.Clinic.PENNANT.toStack();
                    case "flash" -> com.nucleolab.oncology.Clinic.FLASH.toStack();
                    default -> com.nucleolab.accelerator.AcceleratorContent.RADIOTHERAPY_GANTRY.toStack();
                };
                var a=new Advancement.Builder().parent(id.equals("air")||id.equals("early")?notebook:branch)
                    .display(icon,com.nucleolab.oncology.Clinic.msg("ach."+id),com.nucleolab.oncology.Clinic.msg("goal."+id),
                        null,AdvancementType.TASK,true,false,false)
                    .addCriterion("done",CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                    .save(save,NucleoLab.id("oncology/"+id),files);
                if(id.equals("early"))branch=a;
            }
            var goals = new EnumMap<Experiment, AdvancementHolder>(Experiment.class);
            for (var exp : Experiment.values()) {
                var parent = switch (exp) {
                    case BACKGROUND, CHART, CRITICALITY, MEDICAL, IRRADIATION, RTG -> notebook;
                    case SHIELDING -> goals.get(Experiment.BACKGROUND);
                    case HALF_LIFE -> goals.get(Experiment.CHART);
                    case POWER -> goals.get(Experiment.CRITICALITY);
                    case TRACKS -> notebook;
                    case POSITRON -> goals.get(Experiment.TRACKS);
                    case RUTHERFORD -> notebook;
                    case CYCLOTRON -> goals.get(Experiment.RUTHERFORD);
                    case FUEL_CYCLE -> goals.get(Experiment.CRITICALITY);
                    case TOKAMAK, DETECTORS, PWR_LOOP, MSR_DRAIN, SFR_BREED,
                            PHWR_NATURAL_U, VHTR_HYDROGEN, RBMK_VOID_SAFETY, MAGNOX_AGR_CO2,
                            GRAND_TOKAMAK, PLASTIC_AND_LSC -> notebook;
                    case HIGGS -> goals.get(Experiment.DETECTORS);
                    case BWR_DIRECT, SMR_AND_PRODUCTION -> goals.get(Experiment.PWR_LOOP);
                    case GEN_IV_MASTERY -> goals.get(Experiment.SFR_BREED);
                    case STELLARATOR_AND_ST, RFP_AND_MIRROR,
                            LASER_ICF_IGNITION, Z_PINCH_PRESSURE, CRAFT_QUALIFICATION -> goals.get(Experiment.GRAND_TOKAMAK);
                    case CRYSTAL_AND_OPTICS, MCA_CALIBRATION_ID, HIGH_Z_LYSO_BGO,
                            GAS_DETECTORS_PLATEAU, HPGE_CRYO_DOUBLET, THREE_GEN_MASTERY,
                            SEMICONDUCTOR_TRIAD, SEMICONDUCTOR_MASTERY,
                            NEUTRON_BONNER_PSD, NIM_SHAPING_PET_VETO, RPS_PID_CONTROL,
                            IC_FACILITY_MASTERY, UPSTREAM_REFINING_QA, MODERN_SPECS_CZT_SDD,
                            TLD_OSL_DOSIMETRY, MWPC_GEM_MASTERY,
                            DOSIMETRY_PRIMARY_STANDARDS, ISO_PHANTOM_CALIBRATION,
                            ACTIVITY_ABSOLUTE_METROLOGY, CLINICAL_WELL_AND_TCS,
                            NEUTRON_METROLOGY_STANDARDS,
                            TANDEM_AND_SRF_LINAC, ISOCHRONOUS_CYCLOTRON, SYNCHROTRON_FODO_RING,
                            DUAL_ROUTE_ISOTOPES, HOT_CELL_RADIOPHARMA,
                            PROTON_BRAGG_GANTRY, BNCT_CELLULAR_THERAPY,
                            CSNS_SPALLATION_TOF, SSRF_UNDULATOR_BRAGG, ONION_COLLIDER_LAYERS,
                            JUNO_REACTOR_NEUTRINOS, PANDAX_XENON_DARK_MATTER,
                            LHAASO_PEV_COSMIC, HIAF_RIB_SUPERHEAVY,
                            CLOSED_FUEL_PUREX_REPO, CONTAINMENT_AND_CORE_FQ, MATERIALS_DPA_PIE,
                            IAEA_NUCLEAR_FORENSICS, RADIOMETRIC_DATING_CLOCKS,
                            NUCLEAR_ASTROPHYSICS_NI56, AEROSPACE_SEE_AND_NDT,
                            NERVA_NUCLEAR_ROCKET, KILOPOWER_SPACE_REACTOR,
                            ADS_SUBCRITICAL_TRANSMUTATION, MONUMENTAL_AND_QUIZ_MASTERY,
                            PET_CT_AND_SPECT, NEUTRON_CROSS_SECTION_DOPPLER,
                            CONTROL_ROOM_EMERGENCY_DRILLS, CLINICAL_AND_SRO_MASTERY,
                            BUBBLE_CHAMBER_TRACKS, SUPER_K_AND_SNO,
                            POUND_REBKA_MOSSBAUER, NOBEL_HALL_MASTERY,
                            SEMF_BINDING_CURVE, PENNING_TRAP_WEIGHING,
                            WU_PARITY_VIOLATION, QUANTUM_NUCLEAR_MASTERY,
                            GAMMA_STERILIZATION_PLANT, RADON_HOME_MITIGATION,
                            DEEP_SPACE_MMRTG_BAY, APPLIED_NUCLEAR_MASTERY,
                            COSMIC_MUOGRAPHY, TRITIUM_CRYO_DISTILLATION,
                            FIELD_INSTRUMENTS_AND_SCALE, CENTENNIAL_NUCLEAR_MASTERY,
                            OKLO_NATURAL_REACTOR, CHICAGO_PILE_1942,
                            AMS_ULTRATRACE_ISOBARS, NUCLEAR_HISTORY_MASTERY,
                            NEUTRON_SANS_OPTICS, UCN_LIFETIME_PUZZLE,
                            MUON_G2_MAGIC_RING, PRECISION_FRONTIER_MASTERY,
                            ALPHA_G_ANTIMATTER_GRAVITY, GW170817_KILONOVA_RPROCESS,
                            SOLAR_CORE_PP_AND_CNO, COSMOS_SUPREME_MASTERY,
                            MEDICAL_CYCLOTRON_HMINUS, MSR_FLIBE_REDOX_SPARGING,
                            DIVERTOR_DETACHMENT_ELM, ENGINEERING_FRONTIER_MASTERY,
                            LEGEND_GE76_DOUBLE_BETA, NEP_XENON_ION_PROPULSION,
                            ITER_SPI_DISRUPTION_SHIELD, GRAND_SANCTUARY_MASTERY,
                            NUCLEAR_MRI_LARMOR_ZERO_DOSE, RADIOBIOLOGY_LET_RBE_HYPOXIA,
                            TH229_NUCLEAR_OPTICAL_CLOCK, QUANTUM_BIO_LAUREATE_124,
                            HEAVY_WATER_GIRDLER_SULFIDE, ANEUTRONIC_FRC_DIRECT_POWER,
                            NUCLEAR_DESALINATION_CHP, NUCLEAR_CIVILIZATION_CROWN_128 -> goals.get(Experiment.PLASTIC_AND_LSC);
                };
                var icon = switch (exp) {
                    case BACKGROUND -> RadiationContent.GEIGER.toStack();
                    case SHIELDING -> RadiationContent.LEAD_GLASS.toStack();
                    case CHART -> SampleContent.ANALYZER.toStack();
                    case HALF_LIFE -> SampleContent.sample("k40");
                    case CRITICALITY -> ReactorContent.CONTROLLER.toStack();
                    case POWER -> PowerContent.TURBINE.toStack();
                    case MEDICAL -> AppsContent.MEDICAL.toStack();
                    case IRRADIATION -> AppsContent.IRRADIATOR.toStack();
                    case RTG -> AppsContent.RTG.toStack();
                    case TRACKS -> ParticleContent.CHAMBER.toStack();
                    case POSITRON -> ParticleContent.COIL.toStack();
                    case RUTHERFORD -> ParticleContent.BENCH.toStack();
                    case CYCLOTRON -> ParticleContent.CYCLOTRON.toStack();
                    case FUEL_CYCLE -> FuelContent.RACK.toStack();
                    case TOKAMAK -> FusionContent.CONTROLLER.toStack();
                    case DETECTORS -> ColliderContent.CONTROLLER.toStack();
                    case HIGGS -> ColliderContent.DISPLAY.toStack();
                    case PWR_LOOP -> PlantContent.REACTOR_CONTROLLER.toStack();
                    case BWR_DIRECT -> PlantContent.TURBINE_CONTROLLER.toStack();
                    case MSR_DRAIN -> PlantContent.FREEZE_PLUG.toStack();
                    case SFR_BREED -> PlantContent.INTERMEDIATE_HX.toStack();
                    case PHWR_NATURAL_U -> PlantContent.ONLINE_REFUEL_MACHINE.toStack();
                    case VHTR_HYDROGEN -> PlantContent.HYDROGEN_CELL.toStack();
                    case RBMK_VOID_SAFETY -> PlantContent.MOD_GRAPHITE.toStack();
                    case GEN_IV_MASTERY -> PlantContent.COOLANT_HEATER.toStack();
                    case MAGNOX_AGR_CO2 -> PlantContent.FUEL_NATURAL_U.toStack();
                    case SMR_AND_PRODUCTION -> PlantContent.FERTILE_BLANKET.toStack();
                    case GRAND_TOKAMAK -> FusionLabContent.CONTROLLER.toStack();
                    case STELLARATOR_AND_ST -> FusionLabContent.STELLARATOR_COIL.toStack();
                    case RFP_AND_MIRROR -> FusionLabContent.COPPER_COIL.toStack();
                    case LASER_ICF_IGNITION -> FusionLabContent.LASER_ICF_CONTROLLER.toStack();
                    case Z_PINCH_PRESSURE -> FusionLabContent.Z_PINCH_CONTROLLER.toStack();
                    case CRAFT_QUALIFICATION -> FusionLabContent.CRAFT_CONTROLLER.toStack();
                    case PLASTIC_AND_LSC -> DetectorContent.LSC_VIAL.toStack();
                    case CRYSTAL_AND_OPTICS -> DetectorContent.CRYSTAL_FURNACE_CONTROLLER.toStack();
                    case MCA_CALIBRATION_ID -> DetectorContent.MCA_SPECTROMETER.toStack();
                    case HIGH_Z_LYSO_BGO -> DetectorContent.CRYSTAL_PULLER_HEAD.toStack();
                    case GAS_DETECTORS_PLATEAU -> DetectorContent.GAS_DETECTOR_TEST_BENCH.toStack();
                    case HPGE_CRYO_DOUBLET -> DetectorContent.HPGE_CRYOSTAT.toStack();
                    case THREE_GEN_MASTERY -> DetectorContent.DETECTOR_PROBE.toStack();
                    case SEMICONDUCTOR_TRIAD -> DetectorContent.SEMICONDUCTOR_TEST_BENCH.toStack();
                    case SEMICONDUCTOR_MASTERY -> DetectorContent.CVD_REACTOR_CONTROLLER.toStack();
                    case NEUTRON_BONNER_PSD -> IcContent.NEUTRON_DETECTOR_BENCH.toStack();
                    case NIM_SHAPING_PET_VETO -> IcContent.NIM_ELECTRONICS_CRATE.toStack();
                    case RPS_PID_CONTROL -> IcContent.RPS_VOTING_CABINET.toStack();
                    case IC_FACILITY_MASTERY -> IcContent.CONTROL_ROOM_CONSOLE.toStack();
                    case UPSTREAM_REFINING_QA -> AdvancedContent.ZONE_REFINING_FURNACE.toStack();
                    case MODERN_SPECS_CZT_SDD -> AdvancedContent.MODERN_SPECTROMETER_BENCH.toStack();
                    case TLD_OSL_DOSIMETRY -> AdvancedContent.DOSIMETRY_READER_OVEN.toStack();
                    case MWPC_GEM_MASTERY -> AdvancedContent.BEAM_PROFILER_2D.toStack();
                    case DOSIMETRY_PRIMARY_STANDARDS -> MetrologyContent.DOSIMETRY_PRIMARY_STANDARD.toStack();
                    case ISO_PHANTOM_CALIBRATION -> MetrologyContent.ISO_WATER_PHANTOM.toStack();
                    case ACTIVITY_ABSOLUTE_METROLOGY -> MetrologyContent.ABSOLUTE_ACTIVITY_BENCH.toStack();
                    case CLINICAL_WELL_AND_TCS -> MetrologyContent.CLINICAL_CALIBRATOR_BENCH.toStack();
                    case NEUTRON_METROLOGY_STANDARDS -> MetrologyContent.MANGANESE_BATH_TANK.toStack();
                    case TANDEM_AND_SRF_LINAC -> AcceleratorContent.TANDEM_LINAC_INJECTOR.toStack();
                    case ISOCHRONOUS_CYCLOTRON -> AcceleratorContent.RING_ACCELERATOR_CONSOLE.toStack();
                    case SYNCHROTRON_FODO_RING -> AcceleratorContent.FODO_QUADRUPOLE_MAGNET.toStack();
                    case DUAL_ROUTE_ISOTOPES -> AcceleratorContent.ISOTOPE_TARGET_STATION.toStack();
                    case HOT_CELL_RADIOPHARMA -> AcceleratorContent.HOT_CELL_WORKSTATION.toStack();
                    case PROTON_BRAGG_GANTRY -> AcceleratorContent.RADIOTHERAPY_GANTRY.toStack();
                    case BNCT_CELLULAR_THERAPY -> AcceleratorContent.LU177_PSMA_VIAL.toStack();
                    case CSNS_SPALLATION_TOF -> MegascienceContent.SPALLATION_NEUTRON_SOURCE.toStack();
                    case SSRF_UNDULATOR_BRAGG -> MegascienceContent.SYNCHROTRON_LIGHT_SOURCE.toStack();
                    case ONION_COLLIDER_LAYERS -> MegascienceContent.ONION_COLLIDER_HALL.toStack();
                    case JUNO_REACTOR_NEUTRINOS -> MegascienceContent.DEEP_UNDERGROUND_LAB.toStack();
                    case PANDAX_XENON_DARK_MATTER -> MegascienceContent.LIQUID_XENON_BOTTLE.toStack();
                    case LHAASO_PEV_COSMIC -> MegascienceContent.LHAASO_SCINTILLATOR_TILE.toStack();
                    case HIAF_RIB_SUPERHEAVY -> MegascienceContent.COSMIC_RIB_OBSERVATORY.toStack();
                    case CLOSED_FUEL_PUREX_REPO -> AdvancedEngContent.FUEL_CASCADE_PUREX_BENCH.toStack();
                    case CONTAINMENT_AND_CORE_FQ -> AdvancedEngContent.CONTAINMENT_SAFETY_CONSOLE.toStack();
                    case MATERIALS_DPA_PIE -> AdvancedEngContent.MATERIALS_PIE_HOTCELL.toStack();
                    case IAEA_NUCLEAR_FORENSICS -> AdvancedEngContent.NUCLEAR_FORENSICS_BENCH.toStack();
                    case RADIOMETRIC_DATING_CLOCKS -> AdvancedEngContent.ANCIENT_FOSSIL_SPECIMEN.toStack();
                    case NUCLEAR_ASTROPHYSICS_NI56 -> AdvancedEngContent.DATING_ASTROPHYSICS_LAB.toStack();
                    case AEROSPACE_SEE_AND_NDT -> AdvancedEngContent.AEROSPACE_NDT_BENCH.toStack();
                    case NERVA_NUCLEAR_ROCKET -> FrontierContent.NUCLEAR_ROCKET_TEST_STAND.toStack();
                    case KILOPOWER_SPACE_REACTOR -> FrontierContent.KILOPOWER_SPACE_REACTOR.toStack();
                    case ADS_SUBCRITICAL_TRANSMUTATION -> FrontierContent.ADS_TRANSMUTATION_CONSOLE.toStack();
                    case MONUMENTAL_AND_QUIZ_MASTERY -> FrontierContent.NUCLEAR_TROPHY_PEDESTAL.toStack();
                    case PET_CT_AND_SPECT -> MedicineContent.PET_CT_SCANNER_CONSOLE.toStack();
                    case NEUTRON_CROSS_SECTION_DOPPLER -> MedicineContent.NEUTRON_CROSS_SECTION_BENCH.toStack();
                    case CONTROL_ROOM_EMERGENCY_DRILLS -> MedicineContent.EMERGENCY_DRILL_CONSOLE.toStack();
                    case CLINICAL_AND_SRO_MASTERY -> MedicineContent.OPERATOR_LICENSE_BADGE.toStack();
                    case BUBBLE_CHAMBER_TRACKS -> NobelContent.BUBBLE_CHAMBER_CONSOLE.toStack();
                    case SUPER_K_AND_SNO -> NobelContent.SOLAR_NEUTRINO_OBSERVATORY.toStack();
                    case POUND_REBKA_MOSSBAUER -> NobelContent.MOSSBAUER_GRAVITY_TOWER.toStack();
                    case NOBEL_HALL_MASTERY -> NobelContent.BLUEPRINT_SCALE_INSPECTOR.toStack();
                    case SEMF_BINDING_CURVE -> QuantumContent.BINDING_ENERGY_BENCH.toStack();
                    case PENNING_TRAP_WEIGHING -> QuantumContent.PENNING_TRAP_SPECTROMETER.toStack();
                    case WU_PARITY_VIOLATION -> QuantumContent.WU_PARITY_CRYOSTAT.toStack();
                    case QUANTUM_NUCLEAR_MASTERY -> QuantumContent.NUCLEAR_EMERGENCY_KIT.toStack();
                    case GAMMA_STERILIZATION_PLANT -> AppliedContent.INDUSTRIAL_IRRADIATOR_CONSOLE.toStack();
                    case RADON_HOME_MITIGATION -> AppliedContent.RADON_MITIGATION_BENCH.toStack();
                    case DEEP_SPACE_MMRTG_BAY -> AppliedContent.SPACE_RTG_BAY_CONSOLE.toStack();
                    case APPLIED_NUCLEAR_MASTERY -> AppliedContent.GAMMA_RADIOGRAPHY_CAMERA.toStack();
                    case COSMIC_MUOGRAPHY -> CentennialContent.MUOGRAPHY_SCANNER_CONSOLE.toStack();
                    case TRITIUM_CRYO_DISTILLATION -> CentennialContent.TRITIUM_FUEL_PLANT_CONSOLE.toStack();
                    case FIELD_INSTRUMENTS_AND_SCALE -> CentennialContent.MUON_POCKET_SCANNER.toStack();
                    case CENTENNIAL_NUCLEAR_MASTERY -> FrontierContent.ACADEMICIAN_MEDALLION.toStack();
                    case OKLO_NATURAL_REACTOR -> HistoryContent.OKLO_REACTOR_CONSOLE.toStack();
                    case CHICAGO_PILE_1942 -> HistoryContent.CP1_PILE_CONSOLE.toStack();
                    case AMS_ULTRATRACE_ISOBARS -> HistoryContent.AMS_SPECTROMETER_CONSOLE.toStack();
                    case NUCLEAR_HISTORY_MASTERY -> HistoryContent.OKLO_GEOCHRON_HAMMER.toStack();
                    case NEUTRON_SANS_OPTICS -> PrecisionContent.NEUTRON_DIFFRACTOMETER_CONSOLE.toStack();
                    case UCN_LIFETIME_PUZZLE -> PrecisionContent.UCN_LIFETIME_BOTTLE_CONSOLE.toStack();
                    case MUON_G2_MAGIC_RING -> PrecisionContent.MUON_G2_RING_CONSOLE.toStack();
                    case PRECISION_FRONTIER_MASTERY -> PrecisionContent.NEUTRON_SPIN_COMPASS.toStack();
                    case ALPHA_G_ANTIMATTER_GRAVITY -> CosmosContent.ANTIMATTER_TRAP_CONSOLE.toStack();
                    case GW170817_KILONOVA_RPROCESS -> CosmosContent.GW_KILONOVA_CONSOLE.toStack();
                    case SOLAR_CORE_PP_AND_CNO -> CosmosContent.SOLAR_CORE_CONSOLE.toStack();
                    case COSMOS_SUPREME_MASTERY -> CosmosContent.ANTIMATTER_CONTAINMENT_FLASK.toStack();
                    case MEDICAL_CYCLOTRON_HMINUS -> EngFrontierContent.MEDICAL_CYCLOTRON_CONSOLE.toStack();
                    case MSR_FLIBE_REDOX_SPARGING -> EngFrontierContent.MSR_CHEMISTRY_CONSOLE.toStack();
                    case DIVERTOR_DETACHMENT_ELM -> EngFrontierContent.DIVERTOR_PLASMA_CONSOLE.toStack();
                    case ENGINEERING_FRONTIER_MASTERY -> EngFrontierContent.RAD_DOSIMETER_WATCH.toStack();
                    case LEGEND_GE76_DOUBLE_BETA -> Grand20Content.DOUBLE_BETA_CONSOLE.toStack();
                    case NEP_XENON_ION_PROPULSION -> Grand20Content.NEP_THRUSTER_CONSOLE.toStack();
                    case ITER_SPI_DISRUPTION_SHIELD -> Grand20Content.DISRUPTION_SPI_CONSOLE.toStack();
                    case GRAND_SANCTUARY_MASTERY -> Grand20Content.RADIATION_SURVEY_TABLET.toStack();
                    case NUCLEAR_MRI_LARMOR_ZERO_DOSE -> QuantumBioContent.MRI_NMR_CONSOLE.toStack();
                    case RADIOBIOLOGY_LET_RBE_HYPOXIA -> QuantumBioContent.RADIOBIOLOGY_LAB_CONSOLE.toStack();
                    case TH229_NUCLEAR_OPTICAL_CLOCK -> QuantumBioContent.NUCLEAR_CLOCK_CONSOLE.toStack();
                    case QUANTUM_BIO_LAUREATE_124 -> QuantumBioContent.GAUSS_MAGNETOMETER_WAND.toStack();
                    case HEAVY_WATER_GIRDLER_SULFIDE -> Civ22Content.HEAVY_WATER_TOWER_CONSOLE.toStack();
                    case ANEUTRONIC_FRC_DIRECT_POWER -> Civ22Content.ANEUTRONIC_FRC_CONSOLE.toStack();
                    case NUCLEAR_DESALINATION_CHP -> Civ22Content.NUCLEAR_COGENERATION_CONSOLE.toStack();
                    case NUCLEAR_CIVILIZATION_CROWN_128 -> Civ22Content.TRITIUM_WATER_TESTER.toStack();
                };
                String key = "guide.nucleolab." + exp.id;
                var builder = new Advancement.Builder().parent(parent).display(icon, Component.translatable(key + ".title"),
                        Component.translatable(key + ".goal"), null, AdvancementType.TASK, true, false, false);
                for (var criterion : exp.criteria) {
                    builder.addCriterion(criterion, CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()));
                }
                goals.put(exp, builder.save(save, exp.advancement(), files));
            }
            // Dedicated 10.0.0 Vanilla-Visible Achievement Hall ("L" key tab with Toasts, Challenge Banners & Real XP!)
            var achRoot = new Advancement.Builder()
                    .display(FrontierContent.ACADEMICIAN_MEDALLION.toStack(),
                            Component.translatable("ach.nucleolab.root.title"),
                            Component.translatable("ach.nucleolab.root.desc"),
                            NucleoLab.id("textures/block/containment_concrete_dome.png"),
                            AdvancementType.TASK, false, false, false)
                    .addCriterion("started", CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                    .save(save, NuclearAchievement.ROOT, files);
            var achMap = new EnumMap<NuclearAchievement, AdvancementHolder>(NuclearAchievement.class);
            for (var ach : NuclearAchievement.values()) {
                var parentAch = ach.parent == null ? achRoot : achMap.get(ach.parent);
                var achIcon = switch (ach) {
                    case ALARA_INITIATE -> RadiationContent.GEIGER.toStack();
                    case THREE_CHANNEL_SHIELD -> RadiationContent.LEAD.toStack();
                    case NUCLIDE_EXPLORER_25 -> SampleContent.ANALYZER.toStack();
                    case NUCLIDE_CARTOGRAPHER_52 -> SampleContent.sample("ni56");
                    case EXOSUIT_GUARDIAN -> FrontierContent.EXOSUIT_CHESTPLATE.toStack();
                    case BLUE_CHERENKOV -> ReactorContent.CONTROLLER.toStack();
                    case MONUMENTAL_PWR_ENGINEER -> PlantContent.REACTOR_CONTROLLER.toStack();
                    case GEN_IV_INNOVATOR -> PlantContent.FREEZE_PLUG.toStack();
                    case FISSION_FLEET_ADMIRAL -> PlantContent.TURBINE_CONTROLLER.toStack();
                    case ZERO_AC_SBO_SURVIVOR -> AdvancedEngContent.CONTAINMENT_SAFETY_CONSOLE.toStack();
                    case CLOSED_CYCLE_PUREX -> AdvancedEngContent.RECYCLED_MOX_PELLET.toStack();
                    case LAWSON_BREAKEVEN -> FusionContent.CONTROLLER.toStack();
                    case GRAND_FUSION_PIONEER -> FusionLabContent.CONTROLLER.toStack();
                    case MARS_IN_115_DAYS -> FrontierContent.NUCLEAR_ROCKET_TEST_STAND.toStack();
                    case LUNAR_NIGHT_KILOPOWER -> FrontierContent.KILOPOWER_SPACE_REACTOR.toStack();
                    case WASTE_TO_300_YEARS_ADS -> FrontierContent.ADS_TRANSMUTATION_CONSOLE.toStack();
                    case GAMMA_SPECTROSCOPIST -> DetectorContent.MCA_SPECTROMETER.toStack();
                    case SPLIT_U235_RA226_DOUBLET -> DetectorContent.HPGE_CRYOSTAT.toStack();
                    case SAFETY_RPS_VOTER -> IcContent.RPS_VOTING_CABINET.toStack();
                    case ALL_22_DETECTOR_MASTER -> AdvancedContent.MODERN_SPECTROMETER_BENCH.toStack();
                    case NATIONAL_METROLOGIST -> MetrologyContent.CALIBRATION_CERTIFICATE.toStack();
                    case BRAGG_ZERO_EXIT_SURGEON -> AcceleratorContent.RADIOTHERAPY_GANTRY.toStack();
                    case STANDARD_MODEL_17 -> ColliderContent.DISPLAY.toStack();
                    case ISLAND_OF_STABILITY -> MegascienceContent.CALCIUM48_ION_CAPSULE.toStack();
                    case DEEP_UNDERGROUND_HUNTER -> MegascienceContent.DEEP_UNDERGROUND_LAB.toStack();
                    case IAEA_CHIEF_INSPECTOR -> AdvancedEngContent.NUCLEAR_FORENSICS_BENCH.toStack();
                    case FOUR_POINT_FIVE_GYR -> AdvancedEngContent.ANCIENT_FOSSIL_SPECIMEN.toStack();
                    case MONUMENTAL_ONE_TO_ONE -> FrontierContent.NUCLEAR_TROPHY_PEDESTAL.toStack();
                    case PHYSICS_QUIZ_CHAMPION -> FrontierContent.NUCLEAR_QUIZ_TERMINAL.toStack();
                    case NUCLEOLAB_ACADEMICIAN_80 -> FrontierContent.ACADEMICIAN_MEDALLION.toStack();
                    case COSMOGENIC_ICE_CORE_CLOCK -> SampleContent.sample("be10");
                    case TARGETED_ALPHA_THERAPY -> MedicineContent.AC225_TAT_VIAL.toStack();
                    case DOPPLER_NEGATIVE_FEEDBACK -> MedicineContent.NEUTRON_CROSS_SECTION_BENCH.toStack();
                    case XENON_POISON_SPECTRUM -> SampleContent.sample("xe135");
                    case MATERIALS_100_DPA_SURVIVOR -> AdvancedEngContent.MATERIALS_PIE_HOTCELL.toStack();
                    case SENIOR_REACTOR_OPERATOR -> MedicineContent.OPERATOR_LICENSE_BADGE.toStack();
                    case ZERO_ERROR_EOP_COMMANDER -> MedicineContent.EMERGENCY_DRILL_CONSOLE.toStack();
                    case TMR_RAD_HARD_ENGINEER -> AdvancedEngContent.TMR_RADHARD_CHIP.toStack();
                    case PET_CT_TOF_RADIOLOGIST -> MedicineContent.PET_CT_SCANNER_CONSOLE.toStack();
                    case SPECT_VS_PET_SENSITIVITY -> MedicineContent.PET_LYSO_DETECTOR_RING.toStack();
                    case DUAL_BEAM_NDT_INSPECTOR -> AdvancedEngContent.AEROSPACE_NDT_BENCH.toStack();
                    case CSNS_SPALLATION_DIRECTOR -> MegascienceContent.SPALLATION_NEUTRON_SOURCE.toStack();
                    case SSRF_XFEL_PHOTON_MASTER -> MegascienceContent.SYNCHROTRON_LIGHT_SOURCE.toStack();
                    case LHAASO_PEVATRON_HUNTER -> MegascienceContent.LHAASO_SCINTILLATOR_TILE.toStack();
                    case GRAND_LAUREATE_84 -> MedicineContent.OPERATOR_LICENSE_BADGE.toStack();
                    case BUBBLE_PAIR_SPIRALS -> NobelContent.BUBBLE_CHAMBER_CONSOLE.toStack();
                    case GARGAMELLE_NEUTRAL_CURRENT -> NobelContent.BUBBLE_CHAMBER_WINDOW.toStack();
                    case SUPER_K_CHERENKOV_RING -> NobelContent.SOLAR_NEUTRINO_OBSERVATORY.toStack();
                    case SNO_SOLAR_NEUTRINO_SOLVED -> NobelContent.HEAVY_WATER_D2O_DRUM.toStack();
                    case MOSSBAUER_RECOILLESS_FE57 -> NobelContent.CO57_MOSSBAUER_FOIL.toStack();
                    case POUND_REBKA_GRAVITY_SHIFT -> NobelContent.MOSSBAUER_GRAVITY_TOWER.toStack();
                    case QUASISTABLE_BISMUTH_209 -> SampleContent.sample("bi209");
                    case DEEP_OCEAN_ARGON_39 -> SampleContent.sample("ar39");
                    case ARCHITECT_SCALE_INSPECTOR -> NobelContent.BLUEPRINT_SCALE_INSPECTOR.toStack();
                    case NOBEL_LAUREATE_88 -> FrontierContent.ACADEMICIAN_MEDALLION.toStack();
                    case SEMF_BINDING_CURVE_MASTER -> QuantumContent.BINDING_ENERGY_BENCH.toStack();
                    case IRON_PEAK_SUPERNOVA_WALL -> SampleContent.sample("fe56");
                    case PENNING_TRAP_PPB -> QuantumContent.PENNING_TRAP_SPECTROMETER.toStack();
                    case LI11_NEUTRON_HALO -> SampleContent.sample("li11");
                    case DOUBLY_MAGIC_SN132 -> SampleContent.sample("sn132");
                    case ANTIPROTON_CPT_SYMMETRY -> QuantumContent.PENNING_ELECTRODE_RING.toStack();
                    case WU_CRYO_10MK_SPIN -> QuantumContent.CMN_CRYO_CRYSTAL.toStack();
                    case WU_PARITY_BROKEN_1957 -> QuantumContent.WU_PARITY_CRYOSTAT.toStack();
                    case ALARA_EMERGENCY_MEDIC -> QuantumContent.NUCLEAR_EMERGENCY_KIT.toStack();
                    case QUANTUM_LAUREATE_92 -> FrontierContent.ACADEMICIAN_MEDALLION.toStack();
                    case FOOD_ZERO_INDUCED_BQ -> AppliedContent.INDUSTRIAL_IRRADIATOR_CONSOLE.toStack();
                    case STERILE_25KGY_MEDICAL -> AppliedContent.IRRADIATOR_MAZE_CONCRETE.toStack();
                    case RADON_BASEMENT_DETECTIVE -> AppliedContent.RADON_MITIGATION_BENCH.toStack();
                    case SUBSLAB_RADON_GUARDIAN -> SampleContent.sample("rn222");
                    case PO210_ALPHA_PROGENY -> SampleContent.sample("po210");
                    case VOYAGER_45YR_MMRTG -> AppliedContent.SPACE_RTG_BAY_CONSOLE.toStack();
                    case STIRLING_26PCT_RTG -> AppliedContent.GPHS_PU238_MODULE.toStack();
                    case AM241_CENTURY_BATTERY -> SampleContent.sample("am241");
                    case IR192_WELD_INSPECTOR -> AppliedContent.GAMMA_RADIOGRAPHY_CAMERA.toStack();
                    case APPLIED_LAUREATE_96 -> FrontierContent.ACADEMICIAN_MEDALLION.toStack();
                    case SCANPYRAMIDS_BIG_VOID -> CentennialContent.MUOGRAPHY_SCANNER_CONSOLE.toStack();
                    case VOLCANO_CORIUM_MUOGRAPHY -> CentennialContent.MUON_HODOSCOPE_PLANE.toStack();
                    case COSMIC_MUON_SURVEYOR -> CentennialContent.MUON_POCKET_SCANNER.toStack();
                    case LI6_TRITIUM_BREEDER -> CentennialContent.LI6_BREEDER_PEBBLE.toStack();
                    case CRYO_24K_DISTILLATION -> CentennialContent.TRITIUM_FUEL_PLANT_CONSOLE.toStack();
                    case DOUBLY_MAGIC_HE4_ASH -> SampleContent.sample("he4");
                    case ZRCO_HYDRIDE_SAFETY -> CentennialContent.CRYO_DISTILLATION_COLUMN.toStack();
                    case NUCLIDE_CARTOGRAPHER_64 -> SampleContent.sample("li6");
                    case MONUMENTAL_21_ARCHITECT -> FrontierContent.NUCLEAR_TROPHY_PEDESTAL.toStack();
                    case CENTENNIAL_100_LAUREATE -> FrontierContent.ACADEMICIAN_MEDALLION.toStack();
                    case OKLO_1_7GA_CRITICALITY -> HistoryContent.OKLO_REACTOR_CONSOLE.toStack();
                    case OKLO_GEYSER_SELF_REGULATION -> HistoryContent.OKLO_SANDSTONE_MATRIX.toStack();
                    case OKLO_CLAY_CONTAINMENT -> HistoryContent.GABON_URANINITE_CORE.toStack();
                    case GEOCHRON_FIELD_HAMMER -> HistoryContent.OKLO_GEOCHRON_HAMMER.toStack();
                    case CP1_AGOT_PURE_GRAPHITE -> HistoryContent.CP1_GRAPHITE_BRICK.toStack();
                    case CP1_FIRST_CHAIN_REACTION -> HistoryContent.CP1_PILE_CONSOLE.toStack();
                    case CP1_SCRAM_AXE_MAN -> PlantContent.CRDM_DRIVE.toStack();
                    case AMS_NEGATIVE_ION_N14_KILL -> HistoryContent.AMS_SPECTROMETER_CONSOLE.toStack();
                    case AMS_5MV_MOLECULAR_SHATTER -> HistoryContent.AMS_MAGNET_YOKE.toStack();
                    case AMS_AL26_EARLY_SOLAR_HEAT -> SampleContent.sample("al26");
                    case AMS_PU244_KILONOVA_TRACER -> SampleContent.sample("pu244");
                    case NUCLIDE_CARTOGRAPHER_66 -> SampleContent.sample("pu244");
                    case MONUMENTAL_24_ARCHITECT -> FrontierContent.NUCLEAR_TROPHY_PEDESTAL.toStack();
                    case QUIZ_90_SCHOLAR -> FrontierContent.NUCLEAR_QUIZ_TERMINAL.toStack();
                    case GRAND_HISTORIAN_104 -> FrontierContent.ACADEMICIAN_MEDALLION.toStack();
                    case COLD_NEUTRON_SANS_HYDROGEN -> PrecisionContent.NEUTRON_DIFFRACTOMETER_CONSOLE.toStack();
                    case POLARIZED_SPIN_VORTEX -> PrecisionContent.NEUTRON_SUPERMIRROR_GUIDE.toStack();
                    case UCN_BOTTLE_877S -> PrecisionContent.UCN_LIFETIME_BOTTLE_CONSOLE.toStack();
                    case NEUTRON_LIFETIME_10S_PUZZLE -> PrecisionContent.UCN_MAGNETIC_TRAP_COIL.toStack();
                    case MUON_G2_MAGIC_MOMENTUM -> PrecisionContent.MUON_G2_RING_CONSOLE.toStack();
                    case NEUTRON_SPIN_NAVIGATOR -> PrecisionContent.NEUTRON_SPIN_COMPASS.toStack();
                    case NUCLIDE_CARTOGRAPHER_68 -> SampleContent.sample("ni58");
                    case MONUMENTAL_27_ARCHITECT -> FrontierContent.NUCLEAR_TROPHY_PEDESTAL.toStack();
                    case QUIZ_100_CENTURION -> FrontierContent.NUCLEAR_QUIZ_TERMINAL.toStack();
                    case PRECISION_LAUREATE_108 -> FrontierContent.ACADEMICIAN_MEDALLION.toStack();
                    case ALPHA_G_ANTIMATTER_FALLS_DOWN -> CosmosContent.ANTIMATTER_TRAP_CONSOLE.toStack();
                    case ANTIHYDROGEN_1S2S_CPT -> CosmosContent.ANTIPROTON_DECELERATOR_RING.toStack();
                    case ANTIMATTER_FLASK_GUARDIAN -> CosmosContent.ANTIMATTER_CONTAINMENT_FLASK.toStack();
                    case GW170817_KILONOVA_GOLD -> CosmosContent.RPROCESS_KILONOVA_INGOT.toStack();
                    case SN1987A_CO56_LIGHTCURVE -> SampleContent.sample("co56");
                    case BOREXINO_BE7_SOLAR_PP -> SampleContent.sample("be7");
                    case MASSIVE_STAR_CNO_T17 -> CosmosContent.SOLAR_CORE_CONSOLE.toStack();
                    case NUCLIDE_CARTOGRAPHER_70 -> SampleContent.sample("be7");
                    case MONUMENTAL_30_ARCHITECT -> FrontierContent.NUCLEAR_TROPHY_PEDESTAL.toStack();
                    case COSMOS_SUPREME_LAUREATE_112 -> FrontierContent.ACADEMICIAN_MEDALLION.toStack();
                    case HMINUS_STRIPPER_CYCLOTRON -> EngFrontierContent.MEDICAL_CYCLOTRON_CONSOLE.toStack();
                    case AC225_ALPHA_CYCLOTRON -> EngFrontierContent.CYCLOTRON_SELF_SHIELD_WALL.toStack();
                    case MSR_FLIBE_REDOX_MASTER -> EngFrontierContent.FLIBE_ENRICHED_SALT.toStack();
                    case MSR_XENON_SPARGING_ZERO_PIT -> EngFrontierContent.MSR_CHEMISTRY_CONSOLE.toStack();
                    case DIVERTOR_RADIATIVE_DETACHMENT -> EngFrontierContent.TUNGSTEN_MONOBLOCK_TILE.toStack();
                    case RMP_ELM_SUPPRESSION_MASTER -> EngFrontierContent.DIVERTOR_PLASMA_CONSOLE.toStack();
                    case ALARA_WRIST_DOSIMETER -> EngFrontierContent.RAD_DOSIMETER_WATCH.toStack();
                    case NUCLIDE_CARTOGRAPHER_72 -> SampleContent.sample("w184");
                    case MONUMENTAL_33_ARCHITECT -> FrontierContent.NUCLEAR_TROPHY_PEDESTAL.toStack();
                    case ENGINEERING_SUPREME_116 -> FrontierContent.ACADEMICIAN_MEDALLION.toStack();
                    case LEGEND_GE76_MAJORANA -> Grand20Content.DOUBLE_BETA_CONSOLE.toStack();
                    case CDEX_LAR_PSD_ZERO_BG -> Grand20Content.ENRICHED_GE76_BOULE.toStack();
                    case NEP_JUPITER_1MWE_HALL -> Grand20Content.NEP_THRUSTER_CONSOLE.toStack();
                    case NEP_GRIDDED_ION_5600S -> Grand20Content.XENON_HALL_THRUSTER_RING.toStack();
                    case ITER_SPI_DISRUPTION_SHIELD -> Grand20Content.DISRUPTION_SPI_CONSOLE.toStack();
                    case ROSENBLUTH_RUNAWAY_KILLER -> Grand20Content.SHATTERED_PELLET_GUN_WALL.toStack();
                    case FACILITY_SURVEY_TABLET_AUDITOR -> Grand20Content.RADIATION_SURVEY_TABLET.toStack();
                    case NUCLIDE_CARTOGRAPHER_75 -> SampleContent.sample("ge76");
                    case MONUMENTAL_36_ARCHITECT -> FrontierContent.NUCLEAR_TROPHY_PEDESTAL.toStack();
                    case GRAND_SANCTUARY_120_LAUREATE -> FrontierContent.ACADEMICIAN_MEDALLION.toStack();
                    case MRI_ZERO_IONIZING_LARMOR -> QuantumBioContent.MRI_NMR_CONSOLE.toStack();
                    case MRI_T2_FLUID_CONTRAST -> QuantumBioContent.SUPERCONDUCTING_MRI_BORE.toStack();
                    case RADIOBIOLOGY_LQ_FRACTIONATION -> QuantumBioContent.RADIOBIOLOGY_LAB_CONSOLE.toStack();
                    case HIGH_LET_HYPOXIA_CONQUEROR -> QuantumBioContent.MICROBEAM_CELL_CHAMBER.toStack();
                    case TH229_VUV_NUCLEAR_CLOCK -> QuantumBioContent.NUCLEAR_CLOCK_CONSOLE.toStack();
                    case SUB_MILLIMETER_GRAVITY_CLOCK -> QuantumBioContent.TH229_CAF2_CRYSTAL.toStack();
                    case FIVE_GAUSS_MAGNET_SENTINEL -> QuantumBioContent.GAUSS_MAGNETOMETER_WAND.toStack();
                    case NUCLIDE_CARTOGRAPHER_78 -> SampleContent.sample("th229");
                    case MONUMENTAL_39_ARCHITECT -> FrontierContent.NUCLEAR_TROPHY_PEDESTAL.toStack();
                    case QUANTUM_BIO_150_LAUREATE -> FrontierContent.ACADEMICIAN_MEDALLION.toStack();
                    case GIRDLER_SULFIDE_D2O_9975 -> Civ22Content.HEAVY_WATER_TOWER_CONSOLE.toStack();
                    case CANDU_HEAVY_WATER_TOWER -> Civ22Content.GIRDLER_SULFIDE_COLUMN.toStack();
                    case DHE3_ANEUTRONIC_DIRECT -> Civ22Content.ANEUTRONIC_FRC_CONSOLE.toStack();
                    case PB11_BREMSSTRAHLUNG_SLAYER -> Civ22Content.FRC_DIRECT_CONVERTER_RING.toStack();
                    case MED_ZERO_BQ_DESALINATION -> Civ22Content.NUCLEAR_COGENERATION_CONSOLE.toStack();
                    case WARM_NUCLEAR_CITY_CHP -> Civ22Content.MED_DESALINATION_EVAPORATOR.toStack();
                    case WHO_TRITIUM_WATER_GUARDIAN -> Civ22Content.TRITIUM_WATER_TESTER.toStack();
                    case NUCLIDE_CARTOGRAPHER_80 -> SampleContent.sample("h2");
                    case MONUMENTAL_42_ARCHITECT -> FrontierContent.NUCLEAR_TROPHY_PEDESTAL.toStack();
                    case NUCLEAR_CIVILIZATION_160_CROWN -> FrontierContent.ACADEMICIAN_MEDALLION.toStack();
                };
                boolean chatAnnounce = ach.frame == AdvancementType.CHALLENGE;
                var ab = new Advancement.Builder()
                        .parent(parentAch)
                        .display(achIcon,
                                Component.translatable("ach.nucleolab." + ach.id + ".title"),
                                Component.translatable("ach.nucleolab." + ach.id + ".desc"),
                                null, ach.frame, true, chatAnnounce, false)
                        .rewards(AdvancementRewards.Builder.experience(ach.xpReward))
                        .addCriterion("earned", CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()));
                achMap.put(ach, ab.save(save, ach.advancementId(), files));
            }
        })));
        var blockTags = new LabBlockTags(output, lookup, event.getExistingFileHelper());
        generator.addProvider(event.includeServer(), blockTags);
        generator.addProvider(event.includeServer(), new LabItemTags(output, lookup, blockTags.contentsGetter(), event.getExistingFileHelper()));
        generator.addProvider(event.includeServer(), new LootTableProvider(output, Set.of(), List.of(
                new LootTableProvider.SubProviderEntry(LabBlockLoot::new, LootContextParamSets.BLOCK)), lookup));
    }

    private static final class Translations extends LanguageProvider {
        private final boolean chinese;

        Translations(PackOutput output, boolean chinese) {
            super(output, NucleoLab.MODID, chinese ? "zh_cn" : "en_us");
            this.chinese = chinese;
        }

        @Override
        protected void addTranslations() {
            pair("progression.nucleolab.rank", "School %s/4 · %s honour · Tier %s", "实践 %s/4 · 荣誉 %s · 资质 %s 级");
            pair("progression.nucleolab.tally", "Quiz %s · Collection %s · Care %s · Builds %s · Drill steps %s", "答题 %s · 馆藏 %s · 救治 %s · 工程 %s · 演练 %s");
            pair("progression.nucleolab.research", "Shared research · %s/128 experiments · %s/80 nuclides", "共享研究 · %s/128 项实验 · %s/80 种核素");
            pair("progression.nucleolab.member", "%s · %s pts · Lab %s / Care %s / Build %s / Quiz %s", "%s · %s 分 · 实验 %s / 医疗 %s / 工程 %s / 答题 %s");
            pair("progression.nucleolab.gain", "%s · Team honour %s · Tier %s", "%s 贡献 · 集体荣誉 %s · 资质 %s 级");
            pair("progression.nucleolab.wing1", "%s Particle & track · Faster diagnostics", "%s 粒子与径迹 · 诊断提速");
            pair("progression.nucleolab.wing2", "%s Medal & Oklo · Fuel and training", "%s 勋章与奥克洛 · 节燃与培训");
            pair("progression.nucleolab.wing4", "%s Pennant & follow-up · Pharmacy and storage", "%s 锦旗与随访 · 核药增产与保鲜");
            pair("progression.nucleolab.wing8", "%s SSRF, HEPS & film · Build and growth", "%s 三光源 · 施工与长晶提速");
            pair("progression.nucleolab.wing16", "%s Polar, abyss & sky · Resource yield", "%s 极境、深海与星海 · 采集增产");
            pair("progression.nucleolab.repair", "Repair only. Select a full project for first installation.", "仅限原址缺件维修，首次安装请选择完整工程。");
            pair("progression.nucleolab.cell", "Commissioning bay · %s", "联锁工位 · %s");
            pair("progression.nucleolab.service", "Repair · %s", "原址维修 · %s");
            pair("progression.nucleolab.cold", "Heating outage · Trades cost more. Connect firm power to the rebuilt boiler.", "断暖抗议 · 交易加价。请给复建锅炉接入主力核电。");
            pair("progression.nucleolab.weak", "Firm supply needed · Connect a live power island, DEMO or a high-voltage step-down station.", "需持续主力电网 · 接运行中的常规岛、DEMO 或高压降压站。");
            pair("progression.nucleolab.case", "Overdue consultation · Town benefits paused. Crews slow down until care is complete.", "加急会诊逾期 · 小镇增益暂停，工地减速。请完成诊疗。");
            pair("progression.nucleolab.distance", "Residential setback · Move fission outside 24 blocks. Use pylons and thermal storage.", "居民区防护距 · 裂变堆请移至 24 格外，用高压铁塔和熔盐蓄热送电。");
            pair("progression.nucleolab.batch", "Batch %s/100 · Keep the reactor online and retry.", "工艺进度 %s/100 · 请保持反应堆运行，完成后再投料。");
            pair("progression.nucleolab.plant.GRID", "Base load · +35% FE at the same shaft power (game bonus).", "主力基荷 · 相同轴功率下游戏发电量提高 35%。");
            pair("progression.nucleolab.plant.HEAT", "Industrial heat · 850 °C outlet unlocks faster DAC and hydrogen.", "工业热 · 出口达 850 °C 可加速碳捕集与制氢。");
            pair("progression.nucleolab.plant.MEDICAL", "Online %s/100 · Use lapis, quartz or Yb targets for Co-60, Mo-99 or Lu-177 respectively.", "在线辐照 %s/100 · 青金石、石英、镱靶分别兑换钴-60、钼-99、镥-177（游戏配方）。");
            pair("progression.nucleolab.plant.RECYCLE", "Recycle %s/100 · Depleted uranium or Th-232 yields fuel. Return cooled spent fuel or minor actinide targets.", "循环工艺 %s/100 · 贫铀或钍-232 换燃料，冷却乏燃料或次锕系靶可回收。");
            pair("progression.nucleolab.plant.OTHER", "Inspect the plant before choosing an industrial service.", "请先巡检，确认堆型与工艺路线。");
            pair("progression.nucleolab.checked", "Calibration valid · 72,000 ticks from inspection", "校准有效 · 有效期为校准后 72,000 刻");
            pair("progression.nucleolab.drift", "Estimated reading · Use on a γ standard or well calibrator", "估读 · 请手持仪器右击 γ 标准源或井型活度计");
            pair("progression.nucleolab.analyzer", "Estimate · Use a γ standard on this analyzer", "估读 · 手持 γ 标准源右击分析仪");
            pair("progression.nucleolab.analysis", "%s · Parent reading %s%%", "%s · 母核读数 %s%%");
            pair("progression.nucleolab.mca", "Install a probe with a two-point MCA calibration first.", "请先装入经过 MCA 双点能量标定的探头。");
            pair("progression.nucleolab.tier", "Tier %s · Save %s emeralds on research spools · Crew support %s", "资质 %s 级 · 科研线盘减免 %s 颗绿宝石 · 工地支援 %s");
            ClinicText.add(this::pair);
            FieldText.add(this::pair);
            IsotopeText.add(this::pair);
            LightingText.add(this::pair);
            GridText.add(this::pair);
            ExpeditionText.add(this::pair);
            PolarText.add(this::pair);
            OceanText.add(this::pair);
            WorksText.add(this::pair);
            MuseumText.add(this::pair);
            BenchText.add(this::pair);
            XfelText.add(this::pair);
            OrbitText.add(this::pair);
            OperationsText.add(this::pair);
            LineText.add(this::pair);
            TownText.add(this::pair);
            DrawingText.add(this::pair);
            pair("block.nucleolab.plant_reactor_controller", "Modular Reactor Vessel Controller", "巨型反应堆容器主控台");
            pair("block.nucleolab.vessel_hull", "Reactor Pressure Vessel Hull", "反应堆压力容器外壳");
            pair("block.nucleolab.vessel_window", "Armored Vessel Observation Window", "压力容器装甲观察窗");
            pair("block.nucleolab.coolant_port", "Coolant Manifold Port", "冷却剂主管道接口");
            pair("block.nucleolab.fuel_column_leu", "LEU Oxide Fuel Column", "低浓铀氧化物燃料柱");
            pair("block.nucleolab.fuel_column_mox", "MOX Fast-Spectrum Fuel Column", "MOX 钚铀混合快谱燃料柱");
            pair("block.nucleolab.fuel_column_thorium_salt", "Thorium Molten-Salt Channel", "钍基液态熔盐燃料通道");
            pair("block.nucleolab.fuel_column_natural_u", "Natural Uranium Pressure-Tube Bundle", "天然铀压力管燃料柱 (CANDU)");
            pair("block.nucleolab.fuel_column_triso", "TRISO Ceramic Pebble-Bed Column", "TRISO 陶瓷球床燃料柱");
            pair("block.nucleolab.fuel_column_naval_compact", "Compact Naval Propulsion Core Column", "紧凑型舰船核动力燃料柱");
            pair("block.nucleolab.fertile_blanket_column", "Fertile Breeding Blanket Column", "易转换核素增殖包层柱");
            pair("block.nucleolab.coolant_heater_unit", "Lead-Bismuth Freeze-Protection Heater", "铅铋防凝固电伴热机组");
            pair("plant.nucleolab.purpose.power_commercial", "Commercial Power", "商用发电动力堆");
            pair("plant.nucleolab.purpose.power_naval_compact", "Naval Propulsion", "紧凑型舰船核动力");
            pair("plant.nucleolab.purpose.research_test", "Research / Test", "研究试验堆");
            pair("plant.nucleolab.purpose.production_breeder", "Breeder / Production", "核燃料增殖/生产堆");
            pair("plant.nucleolab.status.lfr_needs_heater", "LFR requires a Lead-Bismuth Freeze-Protection Heater on the primary loop!", "铅冷快堆需在一回路安装铅铋防凝固电伴热机组防止金属凝固！");
            pair("plant.nucleolab.status.scwr_needs_pressurizer", "Compact SCWR needs the legacy pressure unit. Scale model uses feed pumps.", "小型教学堆沿用稳压器。大型直流堆请检查给水泵。");
            pair("block.nucleolab.moderator_water_column", "Light-Water Moderator Channel", "轻水慢化通道");
            pair("block.nucleolab.moderator_heavy_water_column", "Heavy-Water (D₂O) Moderator Channel", "重水 (D₂O) 慢化排管");
            pair("block.nucleolab.moderator_graphite_column", "Nuclear Graphite Moderator Column", "核级石墨慢化柱");
            pair("block.nucleolab.process_heat_reformer", "High-Temp Process Heat Hydrogen Reformer", "高温工艺供热制氢重整塔");
            pair("block.nucleolab.online_refuel_machine", "CANDU Online Refueling Gantry", "重水堆在线换料机接口");
            pair("item.nucleolab.hydrogen_cell", "Clean Industrial Hydrogen Cell (H₂)", "核能高温制氢燃料罐 (H₂)");
            pair("plant.nucleolab.online_refuel", "Online Refuel", "在线换料");
            pair("plant.nucleolab.reformer_status", "Reformer %s K · %s MWth process heat · H₂ %s%% (stored: %s)", "高温重整塔 %s K · 工艺供热 %s MWth · 制氢 %s%%（库存：%s）");
            pair("plant.nucleolab.refueler_status", "CANDU Online Refueler · Cycles: %s · Fuel freshness: %s%%", "重水堆在线换料机 · 已在线换料 %s 次 · 燃料新鲜度 %s%%");
            pair("block.nucleolab.crdm_drive", "CRDM Control Rod Drive Tower", "堆顶控制棒驱动机构 (CRDM)");
            pair("block.nucleolab.coolant_pipe", "Transparent Industrial Coolant Pipe", "透明工业主冷却管道");
            pair("block.nucleolab.coolant_pump", "Centrifugal Primary Coolant Pump", "离心式主循环泵机组");
            pair("block.nucleolab.pressurizer_unit", "PWR Pressurizer Telemetry Core", "压水堆稳压器核心");
            pair("block.nucleolab.steam_generator_unit", "U-Tube Steam Generator Tower", "U型管蒸汽发生器塔");
            pair("block.nucleolab.intermediate_hx_unit", "Intermediate Sodium Heat Exchanger", "钠冷中间热交换器");
            pair("block.nucleolab.freeze_plug_block", "MSR Cryogenic Freeze Plug", "熔盐堆冷冻塞安全喉管");
            pair("block.nucleolab.salt_drain_tank", "Passive Salt Drain Basin Block", "应急排盐池散热衬块");
            pair("block.nucleolab.turbine_controller", "Giant Multi-Stage Turbine Controller", "巨型多级汽轮机主控台");
            pair("block.nucleolab.turbine_casing", "Industrial Turbine Casing", "巨型汽轮机装甲机壳");
            pair("block.nucleolab.turbine_window", "Turbine Rotor Observation Window", "汽轮机转子观察窗");
            pair("block.nucleolab.turbine_shaft", "Forged Steel Turbine Main Shaft", "锻钢汽轮机主传动轴");
            pair("block.nucleolab.turbine_blade_rotor", "Multi-Stage Turbine Blade Rotor", "多级汽轮机叶片转子");
            pair("block.nucleolab.generator_coil_block", "Electromagnetic Generator Stator Coil", "巨型发电机铜绕组定子");
            pair("block.nucleolab.cooling_tower_shell", "Hyperbolic Cooling Tower Concrete", "双曲线冷却塔混凝土壳体");
            pair("block.nucleolab.condenser_basin", "Cooling Tower Condenser Basin", "冷却塔凝汽集水池核心");
            pair("plant.nucleolab.tower_ready", "Hyperbolic cooling tower active (%s m tall, %s shell blocks) · Clean water vapor only!", "双曲线冷却塔已就绪（高 %s 米，%s 块壳体）· 排出的白雾为洁净水蒸气！");
            pair("plant.nucleolab.tower_incomplete", "Build a hollow hyperbolic tower (≥15 m tall, ≥220 shell blocks, open sky crown). Current: %s m / %s blocks.", "请建造中空双曲线冷却塔（≥15 米高、≥220 块壳体、顶部露空）。当前：%s 米 / %s 块。");
            pair("plant.nucleolab.turbine.tachometer", "Rotor Speed", "转子转速");
            pair("plant.nucleolab.turbine.invalid", "Need 5x5x11..7x7x21 shell, ≥3 blades, ≥1 coil", "需 5×5×11 至 7×7×21 机壳、≥3 叶片与 ≥1 定子");
            pair("plant.nucleolab.turbine.output", "Generator Export", "发电机输出");
            pair("plant.nucleolab.turbine.tower_on", "Heat sink connected", "冷端已接通");
            pair("plant.nucleolab.turbine.tower_off", "Heat sink offline", "冷端未接通");
            pair("plant.nucleolab.turbine.n16_bwr", "Direct · N-16 %s µSv/h", "直接循环 N-16 %s µSv/h");
            pair("plant.nucleolab.turbine.n16_clean", "Indirect · N-16 %s µSv/h", "间接循环 N-16 %s µSv/h");
            pair("plant.nucleolab.turbine.note_bwr", "Direct BWR steam carries 7-second N-16 gamma into the turbine hall, clearing quickly after SCRAM.", "沸水堆蒸汽直接进汽轮机，携带半衰期 7 秒的 N-16 γ 射线；停堆后数分钟即衰减归零。");
            pair("plant.nucleolab.turbine.note_clean", "Steam generator isolates radioactive primary coolant. Both the turbine and cooling tower vapor stay clean!", "蒸汽发生器彻底隔离放射性一回路，汽轮机与冷却塔白雾均保持洁净无放射！");
            pair("plant.nucleolab.start", "Start", "启动");
            pair("plant.nucleolab.stop", "Stop", "停机");
            pair("plant.nucleolab.scram", "SCRAM", "紧急停堆");
            pair("plant.nucleolab.reset", "Reset", "复位");
            pair("plant.nucleolab.interlock_on", "Interlock ON", "安全联锁开");
            pair("plant.nucleolab.interlock_off", "Interlock OFF", "安全联锁关");
            pair("plant.nucleolab.drain_test", "Freeze Drain", "冷冻塞排盐");
            pair("plant.nucleolab.pump_hi", "Pump 100%", "主泵 100%");
            pair("plant.nucleolab.pump_lo", "Pump 30%", "主泵 30%");
            pair("plant.nucleolab.bred_slot", "Bred sample", "增殖核素槽");
            pair("plant.nucleolab.spectrum.thermal", "Thermal", "热中子谱");
            pair("plant.nucleolab.spectrum.fast", "Fast", "快中子谱");
            pair("plant.nucleolab.coolant.pressurized_water", "PWR Water", "加压轻水");
            pair("plant.nucleolab.coolant.boiling_water", "BWR Boiling", "沸腾轻水");
            pair("plant.nucleolab.coolant.heavy_water", "Heavy Water", "重水");
            pair("plant.nucleolab.coolant.carbon_dioxide", "CO₂ Gas", "高压二氧化碳");
            pair("plant.nucleolab.coolant.helium_gas", "Helium Gas", "高压氦气");
            pair("plant.nucleolab.coolant.liquid_sodium", "Liquid Na", "液态金属钠");
            pair("plant.nucleolab.coolant.lead_bismuth", "Lead-Bismuth", "液态铅铋");
            pair("plant.nucleolab.coolant.molten_salt", "Molten Salt", "液态氟化熔盐");
            pair("plant.nucleolab.coolant.supercritical_water", "SCW", "超临界水");
            pair("plant.nucleolab.fuel.natural_uranium", "Natural Uranium", "天然铀燃料");
            pair("plant.nucleolab.fuel.leu_oxide", "LEU Oxide (UO₂)", "低浓铀氧化物 (LEU)");
            pair("plant.nucleolab.fuel.mox_plutonium", "MOX (U–Pu)", "MOX 钚铀混合燃料");
            pair("plant.nucleolab.fuel.triso_pebble", "TRISO Pebble Bed", "TRISO 球床燃料");
            pair("plant.nucleolab.fuel.thorium_molten_salt", "Thorium Salt (Th–U)", "钍基熔盐 (Th-232/U-233)");
            pair("plant.nucleolab.fuel.heu_compact", "Compact Naval Core", "紧凑型舰船堆芯");
            pair("plant.nucleolab.arch.pwr", "PWR · Pressurized Water", "压水堆 (PWR)");
            pair("plant.nucleolab.arch.smr_integral", "SMR · Integral Pressurized", "一体化小堆 (SMR)");
            pair("plant.nucleolab.arch.bwr", "BWR · Boiling Water", "沸水堆 (BWR)");
            pair("plant.nucleolab.arch.phwr", "PHWR · CANDU Heavy Water", "重水堆 (PHWR/CANDU)");
            pair("plant.nucleolab.arch.magnox_agr", "Magnox / AGR · CO₂ Graphite", "英式气冷石墨堆 (Magnox/AGR)");
            pair("plant.nucleolab.arch.vhtr", "HTGR / VHTR · Gas Cooled", "超高温气冷堆 (VHTR)");
            pair("plant.nucleolab.arch.rbmk", "RBMK · Graphite-Water", "石墨水冷堆 (RBMK)");
            pair("plant.nucleolab.arch.msr_thermal", "TMSR · Thermal Molten Salt", "热谱钍基熔盐堆 (MSR)");
            pair("plant.nucleolab.arch.msr_fast", "MSFR · Fast Molten Salt", "快谱熔盐堆 (MSFR)");
            pair("plant.nucleolab.arch.sfr", "SFR · Sodium Fast Breeder", "钠冷快堆 (SFR)");
            pair("plant.nucleolab.arch.lfr", "LFR · Lead-Bismuth Fast", "铅冷快堆 (LFR)");
            pair("plant.nucleolab.arch.gfr", "GFR · Gas-Cooled Fast", "气冷快堆 (GFR)");
            pair("plant.nucleolab.arch.scwr", "SCWR · Supercritical Water", "超临界水冷堆 (SCWR)");
            pair("plant.nucleolab.arch.custom", "Experimental Core", "实验组合堆型");
            pair("plant.nucleolab.status.idle", "Ready. Withdraw CRDM rods to ~20% and start.", "就绪。提棒至约 20% 后即可启动。");
            pair("plant.nucleolab.status.subcritical", "Subcritical (k < 1). Withdraw rods gradually.", "次临界 (k < 1)，逐步提升控制棒。");
            pair("plant.nucleolab.status.operating", "Steady critical power operation.", "稳态临界发电运行中。");
            pair("plant.nucleolab.status.rising", "Supercritical power ramp.", "超临界功率上升中。");
            pair("plant.nucleolab.status.scram", "SCRAM latched. Reset rods before restart.", "紧急停堆已锁定，复位后再启动。");
            pair("plant.nucleolab.status.drained", "Freeze plug melted! Salt drained safely to subcritical tank.", "冷冻塞已融化！熔盐安全排入地下次临界排盐池。");
            pair("plant.nucleolab.status.vessel_open", "Vessel unsealed (requires 5x7x5..13x17x13 enclosure).", "压力容器未闭合（需 5×7×5 至 13×17×13 封闭外壳）。");
            pair("plant.nucleolab.status.no_fuel", "No fuel columns detected inside the vessel.", "容器内未检测到燃料柱。");
            pair("plant.nucleolab.status.no_crdm", "Place roof CRDM drive towers above the vessel lid.", "请在容器顶部安装控制棒驱动机构 (CRDM)。");
            pair("plant.nucleolab.status.no_pump", "Connect a centrifugal primary coolant pump via pipes.", "请通过主冷却管道接入离心式主循环泵。");
            pair("plant.nucleolab.status.sodium_water_hazard", "HAZARD: Liquid sodium needs an Intermediate HX before water SG!", "安全联锁：液态钠必须先经中间热交换器隔离，严禁直通水蒸汽发生器！");
            pair("plant.nucleolab.status.pwr_needs_pressurizer", "PWR requires a connected Pressurizer to prevent boiling.", "压水堆必须接入稳压器维持高压防沸腾。");
            pair("plant.nucleolab.status.pwr_needs_sg", "PWR requires a Steam Generator separating primary & secondary loops.", "压水堆必须接入蒸汽发生器隔离一二回路。");
            pair("plant.nucleolab.status.msr_needs_salt_fuel", "Molten salt coolant requires Thorium Molten-Salt fuel channels.", "熔盐工质需搭配钍基熔盐燃料通道。");
            pair("plant.nucleolab.status.fast_needs_mox_or_salt", "Fast spectrum (no moderator) requires MOX or Molten-Salt fuel.", "快中子谱（无慢化剂）需使用 MOX 或熔盐高浓缩燃料。");
            pair("plant.nucleolab.status.natural_u_needs_heavy_water", "Natural uranium requires Heavy Water or Graphite moderation.", "天然铀需重水或石墨慢化才能临界。");
            pair("command.nucleolab.pwr_plant", "Monumental PWR station built at %s, %s, %s. Inspect the 7x11x7 vessel, 5x5x15 turbine and 15x21x15 cooling tower.", "巨型压水堆电站已建于 %s，%s，%s。请参观 7×11×7 容器、5×5×15 汽轮机与 15×21×15 双曲线冷却塔。");
            pair("command.nucleolab.bwr_plant", "Direct-cycle BWR station built at %s, %s, %s. Check N-16 gamma beside the giant turbine!", "直接循环沸水堆电站已建于 %s，%s，%s。请用盖革计数器在巨型汽轮机旁检测 N-16 γ 射线！");
            pair("command.nucleolab.msr_plant", "Thorium MSR station built at %s, %s, %s. Test Freeze Drain and watch glowing salt pour into the underground tank!", "钍基熔盐堆电站已建于 %s，%s，%s。点击“冷冻塞排盐”可观看熔盐靠重力排入地下排盐池！");
            pair("command.nucleolab.sfr_plant", "Fast-spectrum SFR breeder built at %s, %s, %s. Inspect the Intermediate Sodium HX and Pu-239 breeding ratio!", "钠冷快堆电站已建于 %s，%s，%s。请查看钠冷中间热交换器与钚-239 增殖比！");
            pair("command.nucleolab.phwr_plant", "Monumental PHWR/CANDU station built at %s, %s, %s. Click Online Refuel at full power to refresh natural uranium!", "巨型重水堆 (CANDU) 电站已建于 %s，%s，%s。运行中直接点击“在线换料”即可不停堆补充天然铀！");
            pair("command.nucleolab.vhtr_plant", "HTGR/VHTR TRISO pebble-bed station built at %s, %s, %s. Inspect the Process Heat Reformer for clean H₂ cells!", "超高温气冷堆 (VHTR) 电站已建于 %s，%s，%s。右击高温重整塔可收取核能高温制氢罐 (H₂)！");
            pair("command.nucleolab.rbmk_plant", "RBMK positive-void teaching station built at %s, %s, %s. Lower pump flow to 30%% to see the interlock catch positive void feedback!", "RBMK 正空泡教学电站已建于 %s，%s，%s。切至主泵 30%% 即可观察正空泡系数被安全联锁停堆截停！");
            pair("command.nucleolab.lfr_plant", "Lead-Bismuth Fast Reactor (LFR) built at %s, %s, %s. Notice the direct 2-loop SG and freeze-protection heater!", "铅冷快堆 (LFR) 电站已建于 %s，%s，%s。注意惰性铅铋可直接两回路接蒸汽发生器，并配有防凝固电伴热！");
            pair("command.nucleolab.gfr_plant", "Gas-Cooled Fast Reactor (GFR) built at %s, %s, %s. Combines fast Pu-239 breeding with >950 K helium process heat!", "气冷快堆 (GFR) 电站已建于 %s，%s，%s。兼顾快谱钚增殖与 >950 K 高温氦气工艺供热！");
            pair("command.nucleolab.scwr_plant", "Supercritical Water Reactor (SCWR) built at %s, %s, %s. Runs at 25 MPa with zero boiling phase boundary!", "超临界水冷堆 (SCWR) 电站已建于 %s，%s，%s。在 25 MPa 超临界高压下无沸腾相变直驱高效率汽轮机！");
            pair("command.nucleolab.naval_reactor", "Compact 5x7x5 Naval Propulsion Reactor built at %s, %s, %s. Compare its compact compartment against commercial 7x11x7 power plants!", "紧凑型 5×7×5 舰船核动力舱已建于 %s，%s，%s。可与 7×11×7 商用电站对比尺寸与用途分类！");
            pair("command.nucleolab.magnox_plant", "Monumental 9x13x9 Magnox/AGR CO₂ Graphite station built at %s, %s, %s. Notice its huge prestressed vessel, CO₂ loop and online refueler!", "巨型 9×13×9 英式 CO₂ 气冷石墨堆 (Magnox/AGR) 已建于 %s，%s，%s。注意庞大石墨堆芯、二氧化碳回路与在线换料机！");
            pair("command.nucleolab.smr_plant", "Slender 5x13x5 Integral SMR module built at %s, %s, %s. Look through the upper windows to see the internal Steam Generator & Pressurizer—zero primary pipes!", "修长型 5×13×5 一体化小堆 (SMR) 模块已建于 %s，%s，%s。透过上层观察窗即可看到内置蒸汽发生器与稳压器，零外部主管道！");
            pair("command.nucleolab.production_reactor", "Monumental 9x11x9 Breeder Production Pile built at %s, %s, %s. Rejects heat straight to the cooling tower while breeding Pu-239 samples!", "巨型 9×11×9 专用增殖生产堆已建于 %s，%s，%s。不接汽轮机直接向冷却塔排热，专注在输出槽增殖 Pu-239 样品！");
            pair("command.nucleolab.gif_park", "GIF Generation-IV Exhibition Park ready! Starter chest at %s, %s, %s — all 6 Gen-IV systems (VHTR, MSR, SFR, LFR, GFR, SCWR) are running live!", "第四代核能系统 (GIF) 工业展园已就绪！入口补给箱位于 %s，%s，%s，六大四代堆（VHTR/MSR/SFR/LFR/GFR/SCWR）已全部带电运行！");
            pair("command.nucleolab.classroom", "Seven stations ready. Start at the supply chest at %s, %s, %s. Follow the numbered signs.", "七站教学园区已就绪。请从 %s，%s，%s 的补给箱领取用品，沿编号路牌参观。");
            pair("block.nucleolab.collider_controller", "Micro Collider Controller", "微型对撞机控制器");
            pair("block.nucleolab.beam_pipe", "Beam Pipe", "束流管道");
            pair("block.nucleolab.detector_chamber", "Detector Chamber", "探测室");
            pair("block.nucleolab.standard_model_display", "Standard Model Display", "标准模型展示墙");
            pair("command.nucleolab.collider_lab", "Collider at %s, %s, %s. Power is ready. Select a tier and collide.", "对撞机位于 %s，%s，%s。已供电，选择能档后对撞。");
            pair("collider.nucleolab.collide", "Collide", "对撞");
            pair("collider.nucleolab.identify", "Identify", "指认粒子");
            pair("collider.nucleolab.ok", "Correct", "指认正确");
            pair("collider.nucleolab.miss", "Answer", "正确答案");
            pair("collider.nucleolab.ready", "Choose a beam energy. Each shot draws FE.", "选择束流能档。每次对撞消耗 FE。");
            pair("collider.nucleolab.empty", "Compare the hits, then choose a particle.", "对照各层信号，从三个选项中选出粒子。");
            pair("collider.nucleolab.unsealed", "Ring open. Check all six pipes and the opposite chamber.", "环路未闭合。检查六块管道和对面的探测室。");
            pair("collider.nucleolab.low", "Connect a charged buffer below the controller.", "请在控制器下方接入已充电的储能箱。");
            pair("collider.nucleolab.firing", "Beams in flight", "束流运行中");
            pair("collider.nucleolab.pulse", "Watch the beams meet in the far chamber.", "观察两束粒子在对面的探测室相遇。");
            pair("collider.nucleolab.view", "Transverse view", "横截面");
            pair("collider.nucleolab.tracker", "Tracker", "径迹室");
            pair("collider.nucleolab.ecal", "ECAL", "电磁量能器");
            pair("collider.nucleolab.hcal", "HCAL", "强子量能器");
            pair("collider.nucleolab.muon", "Muon", "缪子室");
            pair("collider.nucleolab.met", "Missing Eₜ", "缺失横能");
            pair("collider.nucleolab.mass", "Mass", "不变质量");
            pair("collider.nucleolab.energy", "Energy", "能量");
            pair("collider.nucleolab.mt", "Transverse mass", "横质量");
            pair("collider.nucleolab.tier", "√s in GeV. Each tier shuffles its accessible particles without repeats until the set is complete.", "质心能量，单位 GeV。同档每轮洗牌一次，一轮内粒子不重复。");
            pair("collider.nucleolab.tag.track_match", "Matched tracks and ECAL peaks.", "径迹对准电磁量能器峰。");
            pair("collider.nucleolab.tag.untracked", "Two ECAL peaks, no tracks.", "电磁量能器双峰，无径迹。");
            pair("collider.nucleolab.tag.penetrating", "Two tracks penetrate all layers.", "两条径迹贯穿各层。");
            pair("collider.nucleolab.tag.short_decay", "Narrow charged decay and missing energy.", "窄束带电衰变产物，伴有缺失能量。");
            pair("collider.nucleolab.tag.positive_jet", "Light jet. Teaching tag +2/3.", "轻喷注，教学电荷标签 +2/3。");
            pair("collider.nucleolab.tag.negative_jet", "Light jet. Teaching tag −1/3.", "轻喷注，教学电荷标签 −1/3。");
            pair("collider.nucleolab.tag.kaon", "Jet rich in kaons. Tag S ≠ 0.", "含多个 K 介子的喷注。标签 S ≠ 0。");
            pair("collider.nucleolab.tag.charm_vertex", "Displaced D meson decay.", "D 介子衰变，顶点偏离碰撞点。");
            pair("collider.nucleolab.tag.bottom_vertex", "Displaced B meson decay.", "B 介子衰变，顶点偏离碰撞点。");
            pair("collider.nucleolab.tag.broad_jet", "Wide jets with many hadrons.", "宽喷注，强子数多。");
            pair("collider.nucleolab.tag.w_and_b", "Three jets. W daughters plus a b tag.", "三束喷注，W 衰变产物和 b 标签。");
            pair("collider.nucleolab.tag.electron_tag", "Invisible recoil. Partner tag e.", "不可见反冲，伴随轻子标签 e。");
            pair("collider.nucleolab.tag.muon_tag", "Invisible recoil. Partner tag μ.", "不可见反冲，伴随轻子标签 μ。");
            pair("collider.nucleolab.tag.tau_tag", "Invisible recoil. Partner tag τ.", "不可见反冲，伴随轻子标签 τ。");
            pair("collider.nucleolab.tag.transverse_edge", "Charged lepton and opposite missing momentum.", "一个带电轻子，反向有缺失动量。");
            pair("collider.nucleolab.tag.two_muons", "Two opposite charges cross all layers.", "两条异号径迹贯穿各层。");
            pair("collider.nucleolab.tag.two_photons", "Photon pair. Compare its mass.", "双光子事例。对照不变质量。");
            pair("fusion.nucleolab.tip.pause", "Blue = remaining fuel. D–³He pauses tritium breeding.", "蓝条表示剩余燃料。使用氘氦-3 时暂停增殖氚。");
            pair("fusion.nucleolab.bus", "Controller storage  %s / 64000 FE", "控制器储能  %s / 64000 FE");
            pair("block.nucleolab.tokamak_controller", "Tokamak Controller", "托卡马克控制器");
            pair("block.nucleolab.superconducting_coil", "Superconducting Coil", "超导线圈");
            pair("block.nucleolab.tritium_blanket", "Lithium Breeding Blanket", "锂增殖包层");
            pair("block.nucleolab.vacuum_vessel_window", "Vacuum Vessel Window", "真空室观察窗");
            pair("item.nucleolab.deuterium_cell", "Deuterium Cell", "氘燃料盒");
            pair("item.nucleolab.tritium_cell", "Tritium Cell", "氚燃料盒");
            pair("item.nucleolab.helium3_cell", "Helium-3 Cell", "氦-3 燃料盒");
            pair("command.nucleolab.tokamak", "Tokamak at %s, %s, %s. Start the D–T pulse and follow the white dot.", "托卡马克位于 %s，%s，%s。启动氘氚实验，观察白点。");
            pair("fusion.nucleolab.start", "Start", "启动");
            pair("fusion.nucleolab.stop", "Stop", "停机");
            pair("fusion.nucleolab.reset", "Reset", "复位");
            pair("fusion.nucleolab.switch", "Stop before switching fuel. Each pair powers 60 game seconds.", "停机后切换燃料。每对燃料盒可运行 60 游戏秒。");
            pair("fusion.nucleolab.limit", "β limit", "β 限值");
            pair("fusion.nucleolab.idle", "Ready", "准备就绪");
            pair("fusion.nucleolab.heat", "Heating", "正在加热");
            pair("fusion.nucleolab.gain", "Breakeven", "达到平衡");
            pair("fusion.nucleolab.burn", "Burning plasma", "燃烧等离子体");
            pair("fusion.nucleolab.vacuum", "Vessel open", "真空室不完整");
            pair("fusion.nucleolab.cryo", "Coils too warm", "线圈失冷");
            pair("fusion.nucleolab.field", "No field", "无磁场");
            pair("fusion.nucleolab.beta", "Pressure trip", "压强越限停机");
            pair("fusion.nucleolab.fuel", "Load both cells", "装入两种燃料");
            pair("fusion.nucleolab.power", "Needs FE", "供电不足");
            pair("fusion.nucleolab.latched", "Trip latched", "停机锁定");
            pair("fusion.nucleolab.idle.dt", "Start at 5 T and 20 MW. The gold line marks Q = 1.", "试试 5 T、20 MW。金线表示 Q = 1。");
            pair("fusion.nucleolab.idle.he", "Try 10 T and 55 MW. D–³He needs hotter plasma.", "试试 10 T、55 MW。氘氦-3 需要更高温度。");
            pair("fusion.nucleolab.tip.heat", "Follow the white dot. Raise B before adding more heat.", "观察白点。先增强磁场，再提高加热功率。");
            pair("fusion.nucleolab.tip.gain", "Fusion covers auxiliary heating. Hold Q ≥ 1 for 5 s.", "聚变已抵消外部加热。维持 Q ≥ 1 满 5 秒。");
            pair("fusion.nucleolab.tip.burn", "At Q ≈ 5, D–T alpha heating matches auxiliary heat.", "Q 约为 5 时，氘氚聚变的 α 自加热与外部加热相当。");
            pair("fusion.nucleolab.tip.he", "Fewer neutrons. D–D side reactions still emit some.", "中子显著减少。氘氘副反应仍会产生少量中子。");
            pair("fusion.nucleolab.tip.vacuum", "Check the shell and leave eight empty spaces around the post.", "检查外壳和线圈，中心柱周围八格要留空。");
            pair("fusion.nucleolab.tip.cryo", "Cool every coil. Check the four ice corners and the center.", "检查底层四角和中心的冰。每块线圈都要紧贴冰。");
            pair("fusion.nucleolab.tip.field", "Restore the field before restarting.", "先恢复磁场，再重新启动。");
            pair("fusion.nucleolab.tip.beta", "Magnetic pressure lost the balance. Raise B or reduce heat, then reset.", "压强超过约束能力。提高磁场或减少加热，然后复位。");
            pair("fusion.nucleolab.tip.fuel", "Load D plus T or ³He for the selected reaction. The right slot collects bred T.", "左槽放氘，中槽按选择放氚或氦-3。右槽收集增殖的氚。");
            pair("fusion.nucleolab.tip.power", "Charge the buffer under the console and start again.", "给控制器下方的储能箱充电，再次启动。");
            pair("fusion.nucleolab.tip.reset", "Repairs complete. Reset before the next pulse.", "结构已修复。复位后可以再次启动。");
            pair("fusion.nucleolab.tip.bar", "Blue bar = fuel remaining. Gold bar = tritium breeding.", "蓝条表示剩余燃料，金条表示氚增殖进度。");
            pair("itemGroup.nucleolab", "NucleoLab", "核理视界");
            pair("pool.nucleolab.xenon_off", "Xe lesson  ·  Off", "氙教学  ·  关");
            pair("pool.nucleolab.xenon_on", "Xe lesson  ·  On", "氙教学  ·  开");
            pair("pool.nucleolab.exchange", "Exchange", "换料");
            pair("pool.nucleolab.exposure", "Fuel  %s", "照射进度  %s");
            pair("pool.nucleolab.fresh", "Keep a fresh LEU assembly and room for the spent one.", "背包需有一份新低浓铀组件，并预留乏燃料空间。");
            pair("pool.nucleolab.exchanged", "Spent fuel collected. The pool is still shut down.", "已取出乏燃料，反应堆保持停机。");
            pair("pool.nucleolab.xenon_tip", "Plot relative I and Xe. Turning this off clears the lesson and its fuel progress.", "显示碘和氙的相对量。关闭后清除本次曲线及照射进度。");
            pair("pool.nucleolab.exchange_tip", "At full fuel exposure, SCRAM and swap a fresh LEU assembly for spent fuel. This clears the Xe history.", "照射进度满后停堆，用一份新低浓铀组件换出乏燃料。换料会清空氙记录。");
            pair("pool.nucleolab.buildup", "Accumulating", "积累中");
            pair("pool.nucleolab.idle", "After shutdown", "停堆后");
            pair("pool.nucleolab.transient", "After power drop", "功率下降后");
            pair("pool.nucleolab.peak", "Xe peak  %s", "氙峰  %s");
            pair("pool.nucleolab.optional", "Optional  ·  iodine pit", "选修实验  ·  碘坑");
            pair("pool.nucleolab.no_xenon", "Xe feedback is off. Enable it to plot I-135 and Xe-135.", "氙反馈已关闭。开启后可观察碘-135 和氙-135 的变化。");
            pair("pool.nucleolab.insufficient", "SCRAM latched. Build up I-135 before the next trial.", "已停堆。下次先运行一段时间，让碘-135 积累。");
            pair("pool.nucleolab.pit", "SCRAM  ·  I feeds Xe while neutron capture slows.", "已停堆  ·  碘仍生成氙，氙俘获中子的速率降低。");
            pair("pool.nucleolab.falling", "SCRAM  ·  Past peak. Xe decays and poisoning eases.", "已停堆  ·  氙峰已过，氙逐渐衰变，中毒效应减弱。");
            pair("fuel.nucleolab.stream", "%s U-235  ·  %s of batch", "铀-235 占 %s  ·  占整批质量的 %s");
            pair("fuel.nucleolab.use_pellet", "Combine with iron bars for an LEU assembly.", "和铁栏杆合成低浓铀燃料组件。");
            pair("fuel.nucleolab.use_tails", "Make a heavy shield or a U-238 sample.", "可制作重屏蔽块或铀-238 样品。");
            pair("fuel.nucleolab.heat", "%s  ·  heat %s", "%s  ·  剩余热负荷 %s");
            pair("fuel.nucleolab.hot", "Hot", "高温");
            pair("fuel.nucleolab.cooling", "Cooling", "冷却中");
            pair("fuel.nucleolab.cooled", "Cooled", "已冷却");
            pair("fuel.nucleolab.to_kiln", "Add glass and borax ore in a powered kiln.", "送入通电的固化炉，加入玻璃和硼砂矿石。");
            pair("fuel.nucleolab.to_rack", "Place in a submerged rack to remove heat.", "放入浸没的乏燃料架中冷却。");
            pair("fuel.nucleolab.feed", "Uraninite", "晶质铀矿石");
            pair("fuel.nucleolab.pellet", "Pellet", "芯块");
            pair("fuel.nucleolab.tails", "Tails", "尾料");
            pair("fuel.nucleolab.share", "%s of feed", "占进料质量的 %s");
            pair("fuel.nucleolab.collect", "Collect", "取出产物");
            pair("fuel.nucleolab.load", "Load inputs", "等待原料");
            pair("fuel.nucleolab.active", "Running", "运行中");
            pair("fuel.nucleolab.no_power", "Needs FE", "电量不足");
            pair("fuel.nucleolab.balance", "Mass balance", "质量守恒");
            pair("fuel.nucleolab.mass_note", "Read U-235 above each mass bar. The pellet and tails share one batch.", "上方百分数为铀-235 丰度。两条质量条之和等于一批进料。");
            pair("fuel.nucleolab.wet", "Submerged", "已浸没");
            pair("fuel.nucleolab.dry", "Dry · paused", "未浸没 · 暂停");
            pair("fuel.nucleolab.time", "Wet time  %s / %s s", "浸水时间  %s / %s 秒");
            pair("fuel.nucleolab.residual", "Decay heat", "衰变余热");
            pair("fuel.nucleolab.to_water", "Waterlog the rack and place a water source directly above it.", "让架子含水，正上方再放一格水源。");
            pair("fuel.nucleolab.rack_note", "Water shields the gamma rays and carries heat away. The dot tracks this load.", "水屏蔽 γ 射线并带走热量。白圈标出当前热负荷。");
            pair("fuel.nucleolab.glass", "Glass", "玻璃");
            pair("fuel.nucleolab.borax", "Borax", "硼砂矿石");
            pair("fuel.nucleolab.sealed", "Sealed", "固化体");
            pair("fuel.nucleolab.retains", "Sealed glass still contains radioactive material.", "固化体仍含放射性物质。");
            pair("fuel.nucleolab.kiln_input", "Only cooled assemblies fit the left slot.", "左槽只接收已经冷却的组件。");
            pair("fuel.nucleolab.disposal", "Deep disposal", "深地质处置");
            pair("fuel.nucleolab.kiln_note", "Glass holds the waste. Containers and rock provide further barriers.", "玻璃固定废物，容器和岩层提供进一步隔离。");
            pair("item.nucleolab.enriched_uranium_pellet", "Enriched Uranium Pellet", "浓缩铀芯块");
            pair("item.nucleolab.depleted_uranium_ingot", "Depleted Uranium Ingot", "贫铀锭");
            pair("item.nucleolab.spent_fuel_assembly", "Spent Fuel Assembly", "乏燃料组件");
            pair("block.nucleolab.gas_centrifuge", "Gas Centrifuge", "气体离心机");
            pair("block.nucleolab.spent_fuel_rack", "Spent Fuel Rack", "乏燃料冷却架");
            pair("block.nucleolab.vitrification_kiln", "Vitrification Kiln", "玻璃固化炉");
            pair("block.nucleolab.depleted_uranium_block", "Depleted Uranium Shield", "贫铀屏蔽块");
            pair("block.nucleolab.vitrified_waste_block", "Vitrified Waste Block", "玻璃固化废物块");
            pair("command.nucleolab.fuel_cycle", "Inspect the centrifuge, submerged rack and kiln. Xe mode is optional at the pool. Supplies at %s, %s, %s.", "依次查看离心机、水下冷却架和固化炉。池式堆可选氙教学。补给桶位于 %s，%s，%s。");
            pair("rutherford.nucleolab.spent", "Alpha source depleted. Replace the sample.", "α 源已耗尽，请更换样品。");
            pair("rutherford.nucleolab.gold", "Gold foil", "金箔");
            pair("rutherford.nucleolab.copper", "Copper foil", "铜箔");
            pair("rutherford.nucleolab.iron", "Iron foil", "铁箔");
            pair("rutherford.nucleolab.none", "No foil", "空靶");
            pair("rutherford.nucleolab.aluminum", "Aluminum foil", "铝箔");
            pair("rutherford.nucleolab.forward", "Forward  0°", "前向  0°");
            pair("rutherford.nucleolab.back", "Back  >90°", "背散射  >90°");
            pair("rutherford.nucleolab.source", "Place an alpha source on the left and foil on the right.", "左侧放 α 源，右侧放金属锭作薄箔。");
            pair("rutherford.nucleolab.control", "No foil. All hits stay in the forward beam.", "空靶对照。全部粒子沿入射方向前进。");
            pair("rutherford.nucleolab.nucleus", "Rare returns reveal a tiny, positively charged nucleus.", "少数粒子大角度折返，揭示微小的带正电原子核。");
            pair("rutherford.nucleolab.watch", "Fire a pulse. Watch for a flash past 90°.", "发射一束 α 粒子，寻找超过 90° 的闪光。");
            pair("rutherford.nucleolab.fire", "Fire 8,192 α", "发射 8,192 α");
            pair("rutherford.nucleolab.clear", "Reset", "清零");
            pair("cyclotron.nucleolab.minimum", "Game minimum  ·  %s MeV", "游戏最低能量  ·  %s MeV");
            pair("cyclotron.nucleolab.cycle", "Cycle beam ion", "切换束流离子");
            pair("cyclotron.nucleolab.proton", "Proton", "质子");
            pair("cyclotron.nucleolab.deuteron", "Deuteron", "氘核");
            pair("cyclotron.nucleolab.alpha", "Alpha", "α 粒子");
            pair("cyclotron.nucleolab.collect", "Product", "产物");
            pair("cyclotron.nucleolab.insert", "Insert target", "放入靶材");
            pair("cyclotron.nucleolab.finished", "Sample ready  ·  collect →", "样品就绪  ·  从右槽取出");
            pair("cyclotron.nucleolab.power", "Connect an FE source", "请连接 FE 电源");
            pair("cyclotron.nucleolab.wrong", "Change ion to match target", "请切换与反应匹配的离子");
            pair("cyclotron.nucleolab.detuned", "Tune RF to f_c or raise B", "将射频调至共振或增大磁场");
            pair("cyclotron.nucleolab.running", "Beam on  ·  synthesis", "束流开启  ·  合成中");
            pair("cyclotron.nucleolab.resonance", "Resonance", "共振效率");
            pair("block.nucleolab.cyclotron", "Teaching Cyclotron", "教学回旋加速器");
            pair("block.nucleolab.rutherford_bench", "Rutherford Scattering Bench", "卢瑟福散射实验台");
            pair("item.nucleolab.o18_target", "Oxygen-18 Target", "氧-18 靶材");
            pair("item.nucleolab.ne22_target", "Neon-22 Target", "氖-22 靶材");
            pair("item.nucleolab.mo98_target", "Molybdenum-98 Target", "钼-98 靶材");
            pair("item.nucleolab.co59_target", "Cobalt-59 Target", "钴-59 靶材");
            pair("command.nucleolab.particle_lab", "Powered cyclotron and gold foil ready. Targets at %s, %s, %s.", "加速器已供电，金箔已装好，靶材桶位于 %s，%s，%s。");
            pair("cloud.nucleolab.flip", "Coil  %s  ·  %s", "线圈  %s  ·  %s");
            pair("cloud.nucleolab.on", "Powered", "已通电");
            pair("cloud.nucleolab.off", "Unpowered", "未通电");
            pair("cloud.nucleolab.warm", "Cooling required", "需要冷却");
            pair("cloud.nucleolab.active", "Supersaturated", "蒸气过饱和");
            pair("cloud.nucleolab.waiting", "Chamber warm", "云室未冷却");
            pair("cloud.nucleolab.ice", "Ice or snow block below", "下方放冰或雪块");
            pair("cloud.nucleolab.sky", "Open sky  ·  cosmic rays", "露天  ·  宇宙线");
            pair("cloud.nucleolab.covered", "Cover attenuates muons", "上方遮挡  ·  μ 子减少");
            pair("cloud.nucleolab.cool", "Cooling plate", "冷却底板");
            pair("cloud.nucleolab.cool_note", "Place ice, packed ice, blue ice or a snow block directly below.", "在云室正下方放冰、浮冰、蓝冰或雪块。");
            pair("cloud.nucleolab.source", "Source slot", "放入样品");
            pair("cloud.nucleolab.source_note", "Try U-238, Sr-90 or Na-22. Leave it empty to watch for muons.", "试用铀-238、锶-90 或钠-22。留空可等待宇宙线 μ 子。");
            pair("cloud.nucleolab.alpha", "Alpha", "α 粒子");
            pair("cloud.nucleolab.alpha_note", "Heavy, doubly charged. Dense droplets form a short, thick trail.", "质量大，带两个正电荷。沿途电离密集，径迹短而粗。");
            pair("cloud.nucleolab.electron", "Electron", "电子");
            pair("cloud.nucleolab.electron_note", "Light and negative. Scattering roughens this thin arc. Flip B to turn it over.", "质量小，带负电。散射使细弧轻微抖动。反转磁场，弯曲方向随之反转。");
            pair("cloud.nucleolab.positron", "Positron", "正电子");
            pair("cloud.nucleolab.positron_note", "Same mass as an electron, opposite charge. Compare the bends at the same B.", "与电子等质量，电荷相反。沿相同方向入射，在同一磁场中反向弯曲。");
            pair("cloud.nucleolab.cosmic_muon", "Cosmic muon", "宇宙线 μ 子");
            pair("cloud.nucleolab.cosmic_muon_note", "High momentum keeps this long track nearly straight, even with B on.", "动量很大。即使打开磁场，长径迹依然近乎笔直，常贯穿整个云室。");
            pair("block.nucleolab.cloud_chamber", "Dry-Ice Cloud Chamber", "干冰云室");
            pair("block.nucleolab.electromagnet_coil", "Electromagnet Coil", "电磁线圈");
            pair("command.nucleolab.cloud_chamber", "Cloud chamber ready. Samples at %s, %s, %s. Use the lever for power and the copper coil to flip B.", "云室已就绪，样品桶位于 %s，%s，%s。拉杆控制电源，右击铜线圈反转磁场。");
            pair("apps.nucleolab.sterilized", "Gamma photons sterilize food. +2 saturation", "γ 光子灭菌，饱和度 +2");
            pair("apps.nucleolab.zero", "Added radioactivity in food: ZERO", "食品因辐照新增的放射性为零");
            pair("apps.nucleolab.plant", "Plant on farmland for a head start.", "种在耕地上，幼苗提前生长。");
            pair("apps.nucleolab.use", "Use on a villager or animal for a scan.", "右击村民或动物进行示踪检查。");
            pair("apps.nucleolab.cultivar", "Selected seed · %s", "选育良种 · %s");
            pair("apps.nucleolab.expired", "Tc-99m has decayed. Elute a fresh vial.", "锝-99m 已衰变，请重新洗脱。");
            pair("apps.nucleolab.scan", "Tc-99m scan  ·  %s  ·  %s/%s HP  ·  Poison, weakness and wither cleared", "锝-99m 扫描  ·  %s  ·  生命 %s/%s  ·  已清除中毒、虚弱与凋零");
            pair("apps.nucleolab.elute", "Elute", "洗脱");
            pair("apps.nucleolab.forecast", "Tc-99m   /   projected count", "锝-99m   /   预计子体数");
            pair("apps.nucleolab.now", "Now", "现在");
            pair("apps.nucleolab.take", "Collect the product on the right.", "取出右侧产物。");
            pair("apps.nucleolab.load_mo", "Insert Mo-99 in the left slot.", "在左槽装入钼-99 样品。");
            pair("apps.nucleolab.ready", "Tc-99m is ready for collection.", "锝-99m 已达到洗脱量。");
            pair("apps.nucleolab.growing", "Waiting for 100 daughter nuclei…", "等待子体数达到 100…");
            pair("apps.nucleolab.column", "Parent column", "母体柱");
            pair("apps.nucleolab.column_note", "Only Tc-99m leaves the column. Mo-99 keeps producing more after elution.", "洗脱只带走锝-99m。钼-99 留在柱上，继续生成新的子体。");
            pair("apps.nucleolab.close", "Close door", "关门启动");
            pair("apps.nucleolab.open", "Open door", "开门停束");
            pair("apps.nucleolab.load", "Load", "待处理");
            pair("apps.nucleolab.out", "Output", "产物");
            pair("apps.nucleolab.dose", "Absorbed dose", "吸收剂量");
            pair("apps.nucleolab.finished", "Cycle complete", "辐照完成");
            pair("apps.nucleolab.shielded", "Lead shield", "铅屏蔽中");
            pair("apps.nucleolab.retracted", "Retracted", "源已收回");
            pair("apps.nucleolab.interlock", "Opening stops the beam instantly.", "开门立即收回源，束流归零。");
            pair("apps.nucleolab.load_co", "Load Co-60 with food or seeds.", "装入钴-60 与食品或种子。");
            pair("apps.nucleolab.photon", "Gamma photons", "γ 光子");
            pair("apps.nucleolab.food_note", "Food absorbs energy. No radioactivity is added. Seeds model mutation and selection.", "食品吸收光子能量，新增放射性为零。种子演示诱变与选育。");
            pair("apps.nucleolab.core", "Core", "热源");
            pair("apps.nucleolab.heat", "Heat · game units", "热功率 · 游戏单位");
            pair("apps.nucleolab.electric", "Electric output", "电功率");
            pair("apps.nucleolab.external", "External γ + X-rays", "外部 γ 与 X 射线");
            pair("apps.nucleolab.contrast", "Thermoelectric", "温差发电");
            pair("apps.nucleolab.load_core", "Insert a Pu-238 or Sr-90 core. Put a buffer alongside to store FE.", "插入钚-238 或锶-90 热源芯。在旁边放能量缓冲器储存电能。");
            pair("apps.nucleolab.pu_note", "The casing stops alpha particles. Pu-238 supplies steady heat for spacecraft.", "外壳挡住 α 粒子。钚-238 可为航天器持续提供热量。");
            pair("apps.nucleolab.sr_note", "Sr-90 and Y-90 emit electrons. Slowing them creates extra X-rays.", "锶-90 和钇-90 发射电子。电子减速时产生额外的 X 射线。");
            pair("command.nucleolab.nuclear_apps", "Four stations ready. Supplies at %s, %s, %s.", "四台装置已就绪，物资桶位于 %s，%s，%s。");
            pair("block.nucleolab.medical_isotope_generator", "Medical Isotope Generator", "医用同位素发生器");
            pair("block.nucleolab.gamma_irradiator", "Gamma Irradiator", "γ 辐照装置");
            pair("block.nucleolab.rtg_generator", "Radioisotope Thermoelectric Generator", "放射性同位素温差发电机");
            pair("item.nucleolab.tc99m_tracer", "Tc-99m Tracer", "锝-99m 示踪剂");
            pair("item.nucleolab.selected_seeds", "Selected Seeds", "选育良种");
            pair("item.nucleolab.pu238_cartridge", "Pu-238 RTG Cartridge", "钚-238 温差发电热源芯");
            pair("item.nucleolab.sr90_cartridge", "Sr-90 RTG Cartridge", "锶-90 温差发电热源芯");
            pair("command.nucleolab.transfer", "Mo-99 → Tc-99m · Elute at the generator, collect the tracer from its output, then use the tracer on a mob. The transfer shield is a cutaway exhibit.", "Mo-99 → Tc-99m · 在发生器洗脱，从输出槽取出示踪剂，对生物使用。转运屏蔽柜为剖面展品。");
            pair("command.nucleolab.pool", "Operating pool at %s, %s, %s. Take the stairs and use the controller from above.", "池式堆已运行。控制器位于 %s，%s，%s。沿台阶登高，从上方右键操作。");
            pair("command.nucleolab.shielding", "Shielding lab ready. Take the instruments and samples from the barrel at %s, %s, %s.", "屏蔽实验区已搭好。请从 %s，%s，%s 处的木桶里取出仪表、手札和样品。");
            pair("command.nucleolab.blocked", "Demo space blocked at %s, %s, %s. Face an open area and try again.", "%s，%s，%s 处无法搭建。请面向空旷区域再试。");
            pair("command.nucleolab.unlocked", "Unlocked all nuclides, particle cards, experiments and field notes.", "已解锁全部核素、粒子卡片、实验与观察笔记。");
            pair("command.nucleolab.reset", "Cleared your NucleoLab discoveries, particle cards and experiments.", "已重置核素、粒子卡片和实验进度。");
            pair("block.nucleolab.energy_buffer", "Energy Buffer", "储能箱");
            pair("item.nucleolab.lab_notebook", "NucleoLab Field Notes", "核理实验手札");
            new GuideTranslations(this::pair).generate();
            ReadoutTranslations.generate(this::pair);
            ButtonTranslations.generate(this::pair);
            pair("scale.nucleolab.metricgravity", "ALPHA-g · The shaft spans about 3 m. The detector is 2.5 m long. The gap between the bright collars marks the 25.6 cm release region. The tall frame is enlarged.", "ALPHA-g · 竖井约 3 米，探测筒长 2.5 米。两端之间的 4 像素对应 25.6 厘米释放区，旁边的高塔放大展示。");
            pair("scale.nucleolab.metricport", "BEBC · The vessel measured 3.7 m across and 4 m high. Compare this four-metre rod with the enlarged viewing port and camera heads.", "BEBC · 容器直径 3.7 米、高 4 米。立尺高 4 格，可与放大的观察窗和摄影头比对。");
            pair("scale.nucleolab.metrictracker", "Field telescope · Three 80 cm square planes at 60 cm intervals. Outer strips are finer than the middle ones. Here the width and spacing round to 13 and 10 pixels. Tilt is illustrative.", "野外 μ 子望远镜 · 三个 80 厘米见方的探测面，间隔 60 厘米，外密内疏。图中约 13 像素宽、间隔 10 像素，倾角为示意。");
            pair("scale.nucleolab.metriclens", "Oklo · A lens about 10 m across can be only 10–50 cm thick. Compare the two to eight pixel band with the enlarged rock cut. The full ore body extends beyond this view.", "奥克洛 · 约 10 米宽的透镜状反应带，厚度可能只有 10–50 厘米。对照尺用 2 至 8 像素表示层厚，旁边的露头只截取局部。");
            pair("scale.nucleolab.metricions", "PENTATRAP · The electrode stack is 120.605 mm long. Compare the two-pixel brass insert on the left with the enlarged five-stage cutaway.", "PENTATRAP · 电极塔长 120.605 毫米。左侧夹具内的黄铜件约 2 像素，右侧五段电极为放大剖面。");
            pair("scale.nucleolab.metricspecimen", "Microbeam stage · A 3 mm RARAF sample disc appears here at roughly 125×. The cross slide and objective show alignment, not beam width.", "微束载物台 · 这里将 RARAF 的 3 毫米样品圆片放大约 125 倍。十字滑台和物镜用于展示对准，不能据此读出束宽。");
            pair("scale.nucleolab.metricclock", "Nuclear clock · 1.8 × 0.7 × 1.4 mm crystal, illuminated spot about 0.2 mm. The sample is enlarged about 350×. Follow the brass path from the frequency comb.", "钍核钟 · 晶体约 1.8 × 0.7 × 1.4 毫米，光斑直径约 0.2 毫米。样品放大约 350 倍，沿黄铜色折线找频梳端。");
            pair("scale.nucleolab.metricbasin", "UCNτ · The asymmetric trap is about 50 cm deep. Follow the eight-pixel mark from the lowest point to the lip. The dipper and magnetic tiles are exaggerated.", "UCNτ · 非对称磁阱深约 50 厘米。由最低点到碗沿对照 8 像素刻度，悬臂探头和磁片放大展示。");
            pair("scale.nucleolab.metricparity", "Wu experiment · A 4 ft light pipe spans about 1.22 m. The roughly 2 cm gap at the cold end is enlarged. The lateral counter faces the lower sample.", "吴实验 · 4 英尺导光管长约 1.22 米，冷端约 2 厘米的间隔经过放大。侧向计数头对准下端样品。");
            pair("scale.nucleolab.metriceast", "EAST · Compare the outer and inner cold shields (about Ø7 × 5.6 m and Ø6 × 3.3 m). The cut port shows their order. Supports are illustrative.", "EAST · 对照外、内两层冷屏，直径和高度分别约为 7 × 5.6 米和 6 × 3.3 米。剖口展示嵌套关系，支脚为示意。");
            pair("scale.nucleolab.metricreturnyoke", "J-TEXT · The plasma major radius is 1.05 m. Trace the copper lead between the two return limbs. The yoke, insulation and leads are schematic.", "J-TEXT · 等离子体大半径 1.05 米。沿铜色引线查看双回磁柱。磁轭、绝缘层与引线外形为示意。");
            pair("scale.nucleolab.metricmirror", "GDT · The mirror throats are 7 m apart. The two ends compare a 2006 coaxial electrode experiment with a 2019 west-end study. They show different configurations.", "GDT · 镜喉相距 7 米。两端对比 2006 年同轴电极实验和 2019 年西端研究，分属不同实验配置。");
            pair("scale.nucleolab.metricexhaust", "MAST Upgrade · The reused vacuum vessel is about 4 m across and 4.38 m high. Follow the extended lower path to the Super-X region. Windows and floor stands are schematic.", "MAST-U · 沿用的真空室直径约 4 米、高约 4.38 米。沿下方延伸的排热路径查看 Super-X 区。观察窗和支脚为示意。");
            pair("scale.nucleolab.metricnozzle", "W7-X · 50 non-planar coils, 20 planar coils and 254 ports. This cut fitting shows a representative nozzle. Five repeating sectors run around the hall.", "W7-X · 50 个非平面线圈、20 个平面线圈和 254 个端口。剖件展示典型接管，主机可见五重周期，端口作了选取。");
            pair("scale.nucleolab.metricseedlings", "Growth trial · Compare the sample rack, planting rows and breeding chamber. The teaching dome is smaller than a 300 m² reference greenhouse.", "育种温室 · 比较样架、栽培行与后方育种舱的大小。教学穹顶小于参照的 300 平方米温室，植株和样本为示意。");
            pair("scale.nucleolab.metricscreen", "Field station · The red sensor is 1.25 m above the deck, matching a UK thermometer screen. The isotope sampler is under the canopy. The wind mast is shortened.", "野外站 · 红色测温点距台面 1.25 米，参照英国百叶箱。棚下独立端口用于同位素监测，测风杆缩短展示。");
            pair("scale.nucleolab.metricclouds", "Cloud chamber · Compare the dark plate with a 45 cm square demonstration plate. Track lengths and the side coil are enlarged for the lesson.", "云室 · 黑色底盘参照边长 45 厘米的演示板。上方径迹与外侧线圈作教学放大。");
            pair("scale.nucleolab.metricpanels0", "Alpha · The wooden screen and source stand are teaching props. Compare all three lanes with a meter.", "α · 木质屏和校准源台座为教学放大。拿探测器比较三个通道。");
            pair("scale.nucleolab.metricpanels1", "Beta · The glass screen and source stand are teaching props. Compare all three lanes with a meter.", "β · 玻璃屏和校准源台座为教学放大。拿探测器比较三个通道。");
            pair("scale.nucleolab.metricpanels2", "Gamma · The lead screen and source stand are teaching props. Compare all three lanes with a meter.", "γ · 铅屏和校准源台座为教学放大。拿探测器比较三个通道。");
            pair("scale.nucleolab.metrictokamak", "Mini tokamak · The classroom machine occupies 5 × 3 × 5 blocks. ITER has a plasma major radius of 6.2 m. Compare it in /nucleolab scale iter_tokamak.", "教学托卡马克 · 课堂机保留 5 × 3 × 5 格。ITER 仅等离子体大半径就有 6.2 米，可用 /nucleolab scale iter_tokamak 对照。");
            pair("scale.nucleolab.metriccyclotron", "Cyclotron · Look between the D electrodes for the extraction path. Visit /nucleolab scale medical_cyclotron for the larger vault.", "回旋机 · 从两块 D 形电极间看向引出端。大机房见 /nucleolab scale medical_cyclotron。");
            pair("scale.nucleolab.metricscattering", "Scattering · Follow the incident path to the central foil, then look for the curved screen. The foil and the scattering angles are enlarged.", "散射台 · 从入射端找到中央薄箔，再看弧形接收屏。薄箔与偏转角作教学放大。");
            pair("scale.nucleolab.metriccooling", "Pool reactor · Follow the hot pipe and cool return to the exchanger. The teaching pool is a cutaway. Look for the turbine next to the service side.", "池堆 · 顺着热管与回水管找到换热器。教学水池为剖面，汽轮机位于检修侧。");
            pair("scale.nucleolab.metriccrossing", "Collider · Opposing paths meet between the magnets. The centre marks the collision point. Visit /nucleolab scale onion_collider for the detector layers.", "对撞机 · 两条路径在磁体之间相遇，中央为碰撞点。探测器各层见 /nucleolab scale onion_collider。");
            pair("scale.nucleolab.metricroutes", "Seven stations · In /nucleolab scale classroom start the linac before the ring. Check F-18 in the well chamber beside the isotope benches and take the sample to PET/CT.", "中庭七站 · 两翼版 /nucleolab scale classroom 先开直线注入器，再开环。到同位素台旁的井型活度计核验氟-18，再把样品送去 PET/CT。");
            pair("scale.nucleolab.metriccounter", "Super-K · The tank is 39.3 m across and 41.4 m high. This open section shows a single enlarged light sensor and the water side.", "超级神冈 · 水箱直径 39.3 米、高 41.4 米。此处从切口查看放大的光电探头和水侧。");
            pair("scale.nucleolab.metricsample", "Small-angle scattering · Sight across the sample holder along the guide. The short teaching bench folds a much longer instrument into one bay.", "小角散射 · 沿导管侧看样品座。教学台把长仪器压缩到一个展位。");
            pair("scale.nucleolab.metricsightglass", "Molten-salt loop · Look through the divided window to see the sample interface and the external return. The flange and liquid level are enlarged for the lesson.", "熔盐回路 · 透过分格观察窗查看样品界面和外侧回管。法兰和液面为教学放大。");
            pair("subtitles.nucleolab.rover_brake", "Rover brakes engage", "巡迹号制动器咬合");
            pair("subtitles.nucleolab.substation_hum", "Transformer hums", "变压器低鸣");
            pair("subtitles.nucleolab.geiger_click", "Geiger counter clicks", "盖革计数器咔嗒声");
            pair("subtitles.nucleolab.reactor_scram_alarm", "Reactor trips", "反应堆紧急停堆");
            pair("subtitles.nucleolab.mri_larmor_pulse", "MRI emits pulses", "磁共振脉冲");
            pair("subtitles.nucleolab.turbine_hum", "Turbine spins", "汽轮机运转");
            pair("subtitles.nucleolab.tokamak_ignite", "Plasma ignites", "等离子体点火");
            pair("subtitles.nucleolab.cryo_ln2_hiss", "Dewar hisses", "杜瓦瓶冷气逸出");
            pair("subtitles.nucleolab.beam_pulse", "Beam fires", "束流脉冲");
            pair("subtitles.nucleolab.calibration_chime", "Calibration complete", "仪器校准完成");
            pair("block.nucleolab.heat_exchanger", "Heat Exchanger", "换热器");
            pair("block.nucleolab.steam_turbine", "Steam Turbine", "蒸汽轮机");
            pair("power.nucleolab.water", "Loop water  %s / %s mB · Fill with one bucket", "循环水  %s / %s mB · 加入一桶水启动");
            pair("power.nucleolab.stored", "Stored energy  %s / %s FE", "储能  %s / %s FE");
            pair("pool.nucleolab.withdraw", "− Rods", "− 提棒");
            pair("pool.nucleolab.insert", "+ Rods", "+ 插棒");
            pair("pool.nucleolab.reset", "Reset with rods in", "全插棒复位");
            pair("pool.nucleolab.interlock_on", "Interlock ON", "联锁开启");
            pair("pool.nucleolab.interlock_off", "Interlock OFF", "联锁关闭");
            pair("pool.nucleolab.scram", "SCRAM", "紧急停堆");
            pair("pool.nucleolab.waiting", "Waiting for telemetry", "正在接收运行数据");
            pair("pool.nucleolab.map", "Core  %s × %s", "堆芯  %s × %s");
            pair("pool.nucleolab.temperature", "Core temperature", "堆芯温度");
            pair("pool.nucleolab.power", "Thermal power", "热功率");
            pair("pool.nucleolab.electric", "Electrical output", "发电功率");
            pair("pool.nucleolab.insertion", "Rod insertion", "控制棒插入深度");
            pair("pool.nucleolab.state.incomplete", "Check structure", "检查结构");
            pair("pool.nucleolab.state.subcritical", "Subcritical", "次临界");
            pair("pool.nucleolab.state.critical", "Near critical", "接近临界");
            pair("pool.nucleolab.state.rising", "Supercritical", "超临界");
            pair("pool.nucleolab.state.scram", "SCRAM latched", "停堆已锁定");
            pair("pool.nucleolab.state.high_k", "High k trip", "高增殖因子停堆");
            pair("pool.nucleolab.state.overheat", "Temperature trip", "超温停堆");
            pair("pool.nucleolab.state.lost_water", "Pool trip", "池体保护停堆");
            pair("pool.nucleolab.explain.subcritical", "Rods absorb neutrons. Withdraw slowly to raise k.", "控制棒吸收中子。逐步提棒可提高有效增殖因子。");
            pair("pool.nucleolab.explain.critical", "Near k = 1, successive neutron generations balance.", "k 接近 1 时，相邻两代的中子数大致相等。");
            pair("pool.nucleolab.explain.rising", "Flux rises above k = 1. Heating adds negative feedback.", "k 大于 1，通量上升。升温会引入负反馈。");
            pair("pool.nucleolab.explain.scram", "Rods are in. Delayed neutrons fade after shutdown.", "控制棒已插到底。停堆后缓发中子逐渐减少。");
            pair("pool.nucleolab.explain.high_k", "k exceeded 1.015. Reset, then withdraw less.", "k 超过 1.015，已自动停堆。复位后减小提棒幅度。");
            pair("pool.nucleolab.explain.overheat", "Over 520 K. Cool the core before resetting.", "堆芯曾超过 520 K，请冷却后再复位。");
            pair("pool.nucleolab.explain.lost_water", "Pool restored. Check the water before resetting.", "池体已恢复，请确认水层完整后再复位。");
            pair("item.nucleolab.lab_badge", "Laboratory Badge", "实验室徽章");
            pair("block.nucleolab.galena_ore", "Galena Ore", "方铅矿石");
            pair("block.nucleolab.uraninite_ore", "Uraninite Ore", "晶质铀矿石");
            pair("block.nucleolab.borax_ore", "Borax Ore", "硼砂矿石");
            pair("block.nucleolab.lead_block", "Lead Block", "铅块");
            pair("block.nucleolab.lead_glass", "Lead Glass", "铅玻璃");
            pair("block.nucleolab.heavy_concrete", "Heavy Concrete", "重混凝土");
            pair("block.nucleolab.paraffin_block", "Paraffin Block", "石蜡块");
            pair("block.nucleolab.calibration_source_alpha", "Alpha Calibration Source", "α 校准源");
            pair("block.nucleolab.calibration_source_beta", "Beta Calibration Source", "β 校准源");
            pair("block.nucleolab.calibration_source_gamma", "Gamma Calibration Source", "γ 校准源");
            pair("item.nucleolab.geiger_counter", "Geiger Counter", "盖革计数器");
            pair("item.nucleolab.personal_dosimeter", "Personal Dosimeter", "个人剂量计");
            pair("item.nucleolab.lab_helmet", "Lab Face Shield", "实验防护面罩");
            pair("item.nucleolab.lab_chestplate", "Lab Coat", "实验防护服");
            pair("item.nucleolab.lab_leggings", "Lab Trousers", "实验防护裤");
            pair("item.nucleolab.lab_boots", "Lab Boots", "实验防护靴");
            pair("meter.nucleolab.reset", "Dosimeter reset", "个人剂量计已归零");
            pair("meter.nucleolab.reset_hint", "Sneak and use to reset", "潜行时右键使用可归零");
            pair("meter.nucleolab.dose", "Recorded  %s µSv", "累计剂量  %s µSv");
            pair("meter.nucleolab.rate", "Sim. %s µSv/h  ·  %s", "模拟 %s µSv/h  ·  %s");
            pair("meter.nucleolab.background", "Background", "本底");
            pair("meter.nucleolab.elevated", "Elevated", "偏高");
            pair("meter.nucleolab.caution", "Caution", "注意");
            pair("meter.nucleolab.hazard", "Hazard", "危险");
            pair("meter.nucleolab.critical", "Critical", "极高");
            pair("block.nucleolab.nuclide_analyzer", "Nuclide Analyzer", "核素分析仪");
            pair("item.nucleolab.nuclide_sample", "Unidentified Sample", "待鉴定样品");
            pair("sample.nucleolab.unknown", "Insert into a Nuclide Analyzer", "请放入核素分析仪鉴定");
            pair("sample.nucleolab.named", "%s Sample", "%s 样品");
            pair("sample.nucleolab.numbers", "Protons %s · Neutrons %s · A %s", "质子 %s · 中子 %s · 质量数 %s");
            pair("sample.nucleolab.real", "Physical half-life  %s", "真实半衰期  %s");
            pair("sample.nucleolab.game", "Game half-life  %s s", "游戏半衰期  %s 秒");
            pair("sample.nucleolab.path", "Main branch  %s → %s", "主要分支  %s → %s");
            pair("sample.nucleolab.fraction", "Parent left  %s%%", "母体剩余  %s%%");
            pair("sample.nucleolab.daughter", "Main product  %s", "主要子体  %s");
            pair("sample.nucleolab.refresh", "Use to update the reading", "右键使用可刷新读数");
            pair("analyzer.nucleolab.scan", "Identify", "鉴定");
            pair("analyzer.nucleolab.insert", "Insert a sample in the slot. Select Identify to record it.", "将样品放入左侧槽位，点击鉴定并记录核素。");
            pair("analyzer.nucleolab.unknown", "Unknown", "待鉴定");
            pair("analyzer.nucleolab.rate", "Counts/s", "模拟计数/秒");
            pair("analyzer.nucleolab.identified", "Identified %s", "已鉴定 %s");
            pair("decay.nucleolab.stable", "Stable", "稳定核素");
            pair("decay.nucleolab.alpha", "α decay", "α 衰变");
            pair("decay.nucleolab.beta_minus", "β⁻ decay", "β⁻ 衰变");
            pair("decay.nucleolab.beta_plus", "β⁺ decay", "β⁺ 衰变");
            pair("decay.nucleolab.electron_capture", "Electron capture", "电子俘获");
            pair("decay.nucleolab.isomeric_transition", "Isomeric transition", "同核异能跃迁");
            pair("decay.nucleolab.spontaneous_fission", "Spontaneous fission", "自发裂变");
            pair("block.nucleolab.fusion_facility_controller", "Fusion Facility Controller", "聚变实验装置主控台");
            pair("block.nucleolab.fusion_cryostat_wall", "Cryostat Vacuum Hull", "低温恒温器真空外壳");
            pair("block.nucleolab.fusion_toroidal_coil", "LTS Superconducting TF Coil", "低温超导纵场线圈 (NbTi/Nb3Sn)");
            pair("block.nucleolab.hts_rebco_coil", "HTS REBCO High-Field Coil", "高温超导高场线圈 (REBCO)");
            pair("block.nucleolab.copper_tf_coil", "Copper Pulsed TF Coil", "常规铜线圈 (脉冲实验)");
            pair("block.nucleolab.twisted_stellarator_coil", "Non-Planar Twisted Stellarator Coil", "三维扭曲仿星器线圈");
            pair("block.nucleolab.central_solenoid_block", "Central Solenoid Column", "中央螺线管感应柱");
            pair("block.nucleolab.tungsten_divertor_block", "Tungsten Monoblock Divertor", "钨偏滤器高热流靶板");
            pair("block.nucleolab.nbi_heating_injector", "Neutral Beam / RF Heating Injector", "中性束/射频辅助加热注入器");
            pair("block.nucleolab.cryo_plant_unit", "4.2 K Liquid-Helium Cryo Plant", "4.2 K 液氦低温制冷机组");
            pair("fusionlab.nucleolab.start", "Pulse ON", "启动放电");
            pair("fusionlab.nucleolab.stop", "Pulse OFF", "停止放电");
            pair("fusionlab.nucleolab.reset", "Reset", "复位");
            pair("fusionlab.nucleolab.exp_badge", "RESEARCH", "实验装置");
            pair("fusionlab.nucleolab.zero_ip_badge", "Ip = 0 MA · Disruption-Free", "零等离子体电流 · 无大破裂");
            pair("fusionlab.nucleolab.arch.tokamak_superconducting", "Superconducting Tokamak (ITER/EAST)", "超导托卡马克 (ITER/EAST/HL-3)");
            pair("fusionlab.nucleolab.arch.tokamak_hts_compact", "HTS High-Field Tokamak (SPARC)", "高温超导紧凑高场托卡马克 (SPARC)");
            pair("fusionlab.nucleolab.arch.tokamak_copper", "Copper-Coil Tokamak (J-TEXT)", "常规铜线圈托卡马克 (J-TEXT)");
            pair("fusionlab.nucleolab.arch.stellarator", "Twisted Stellarator (W7-X/LHD)", "仿星器 (W7-X / LHD)");
            pair("fusionlab.nucleolab.arch.spherical_tokamak", "Spherical Tokamak (NSTX-U/MAST-U)", "球形环 / 球形托卡马克 (ST)");
            pair("fusionlab.nucleolab.arch.reversed_field_pinch", "Reversed-Field Pinch (KTX/RFX)", "反场箍缩 (RFP · KTX)");
            pair("fusionlab.nucleolab.arch.magnetic_mirror", "Tandem Magnetic Mirror (GDT/WHAM)", "串级磁镜 (开放磁瓶)");
            pair("fusionlab.nucleolab.arch.laser_icf", "Laser ICF Target Chamber (NIF/SG)", "激光惯性约束靶室 (NIF/神光)");
            pair("fusionlab.nucleolab.arch.z_pinch", "Z-Pinch Pulsed Power (Sandia Z)", "Z-箍缩电磁驱动脉冲装置");
            pair("fusionlab.nucleolab.arch.craft_engineering", "CRAFT Engineering Platform", "CRAFT 夸父聚变工程平台");
            pair("fusionlab.nucleolab.status.idle", "Standby", "待机就绪");
            pair("fusionlab.nucleolab.status.experimental_pulse", "Experimental Pulse", "实验放电中");
            pair("fusionlab.nucleolab.status.h_mode_steady", "Steady H-Mode", "高约束稳态 H 模");
            pair("fusionlab.nucleolab.status.burning_plasma", "Burning Plasma (Q>=5)", "燃烧等离子体 (Q≥5)");
            pair("fusionlab.nucleolab.status.field_reversed", "Edge Bφ Reversed (F<0)", "边界反场自组织 (F<0)");
            pair("fusionlab.nucleolab.status.mirror_trapped", "Mirror Trapped", "磁镜约束中");
            pair("fusionlab.nucleolab.status.beta_clamped", "Soft β Clamp (No Trip)", "软 β 饱和 (无破裂)");
            pair("fusionlab.nucleolab.status.vacuum", "Seal Vacuum Shell", "真空室未封闭");
            pair("fusionlab.nucleolab.status.coils", "Install Magnet Coils", "缺少约束磁体线圈");
            pair("fusionlab.nucleolab.status.cryo", "Attach 4.2 K Cryo Plant", "超导磁体需接液氦制冷机");
            pair("fusionlab.nucleolab.status.field", "Raise Magnetic Field", "请提升约束磁场 B");
            pair("fusionlab.nucleolab.status.no_heating", "Attach NBI/RF Injector", "零电流装置需装加热注入器");
            pair("fusionlab.nucleolab.status.copper_overheat", "Copper Joule Limit", "铜线圈焦耳温升达上限");
            pair("fusionlab.nucleolab.status.disruption_beta", "Beta Disruption Latched", "超 β 大破裂停机锁定");
            pair("fusionlab.nucleolab.status.fuel", "Load Plasma Fuel", "请装入等离子体燃料盒");
            pair("fusionlab.nucleolab.status.power", "Grid FE Insufficient", "外部实验电网供电不足");
            for (var port : com.nucleolab.fusionlab.FusionAuxiliary.Port.values())
                pair(port.block.get().getDescriptionId(), port.en, port.zh);
            for (String prefix : new String[]{"fusionlab","icf","zpinch"})
                pair(prefix + ".nucleolab.status.interlock", "Site interlock", "现场联锁停机");
            pair("craft.nucleolab.handling", "3. Remote handling · TBM", "三、遥操作与试验包层");
            pair("fusionlab.nucleolab.design.ITER", "D–T · 1 MeV NBI · 4.5 K · TBM · neutron diagnostics", "D–T · 1 MeV 负离子中性束 · 4.5 K · 试验包层与中子诊断");
            pair("fusionlab.nucleolab.design.EAST", "D–D · 16 NbTi packs · LHCD / ECRH · twin W divertors", "D–D · 16 组 NbTi · 低杂波与电子回旋 · 上下水冷钨偏滤器");
            pair("fusionlab.nucleolab.design.SPARC", "REBCO · 12 T class · 20 K · ICRF", "REBCO · 12 T 级 · 20 K · 离子回旋天线");
            pair("fusionlab.nucleolab.design.JTEXT", "Copper busbars · pulsed banks · optical bench", "常温铜母排 · 脉冲电容组 · 光学诊断台");
            pair("fusionlab.nucleolab.design.W7X", "Five periods · 140 GHz ECRH · ten island divertors", "五周期线圈 · 140 GHz 电子回旋 · 十组岛偏滤器");
            pair("fusionlab.nucleolab.design.ST", "Narrow copper column · tangential NBI · Super-X", "细铜中心柱 · 切向中性束 · Super-X 偏滤器");
            pair("fusionlab.nucleolab.design.RFP", "Reversed edge field · probe array · copper shell", "边界反场 · 磁探针阵列 · 铜壳");
            pair("fusionlab.nucleolab.design.MIRROR", "End plugs · expanders · collectors", "两端磁塞 · 膨胀器 · 收集室");
            pair("fusionlab.nucleolab.design.NIF", "Final optics · target arm · values from last shot", "末级光学口 · 黑腔定位臂 · 保留上次发次读数");
            pair("fusionlab.nucleolab.design.Z", "Radial transmission lines · values from last pulse", "放射状传输线 · 保留上次脉冲读数");
            pair("fusionlab.nucleolab.design.CRAFT", "Cold magnet · heat load · remote handling · engineering tests only", "磁体低温 · 高热负荷 · 遥操作 · 仅作工程试验");
            pair("fusionlab.nucleolab.aux.on", "%s connected", "%s 已接通");
            pair("fusionlab.nucleolab.aux.off", "%s isolated", "%s 已隔离");
            pair("fusionlab.nucleolab.aux.count", "%s   Aux %s/%s fitted   %s online", "%s   辅机已装 %s/%s   在线 %s");
            pair("fusionlab.nucleolab.aux.live", "Heat %s  Cold %s  Diag %s  Tools %s  %s %s", "加热 %s  低温 %s  诊断 %s  工具 %s  %s %s");
            pair("fusionlab.nucleolab.aux.ports", "Ports", "束口");
            pair("fusionlab.nucleolab.aux.banks", "Banks", "电容");
            pair("fusionlab.nucleolab.aux.bays", "Bays", "工位");
            pair("fusionlab.nucleolab.aux.tiles", "W tiles", "钨瓦");
            pair("fusionlab.nucleolab.aux.1", "Missing %s", "缺少 %s");
            pair("fusionlab.nucleolab.aux.2", "Isolated %s", "已断开 %s");
            pair("fusionlab.nucleolab.aux.3", "No FE at %s", "无供电 %s");
            pair("fusionlab.nucleolab.aux.4", "Unloaded %s", "区块未加载 %s");
            pair("fusionlab.nucleolab.aux.5", "Rotate %s", "朝向错误 %s");
            pair("fusionlab.nucleolab.aux.help", "Use an empty hand to switch a unit. Supply FE at the front. Face %s.", "空手右键切换辅机，正面缓冲器需有电。安装朝向 %s。");
            pair("fusionlab.nucleolab.aux.empty", "empty", "空");
            pair("fusionlab.nucleolab.aux.tile", "Tile slot %s · Simulated heat", "试片槽 %s · 热流为演示值");
            pair("fusionlab.nucleolab.aux.pellet", "Pellet slot %s · Simulated pulse", "弹丸槽 %s · 脉冲为演示值");
            pair("command.nucleolab.iter_tokamak", "Superconducting Burning-Plasma Tokamak (ITER/BEST/HL-3) ready at %s, %s, %s.", "超导燃烧等离子体托卡马克（ITER/BEST/HL-3）已就绪，主控台位于 %s，%s，%s。");
            pair("command.nucleolab.east_tokamak", "Long-Pulse H-Mode Tokamak (EAST/KSTAR) ready at %s, %s, %s.", "全超导长脉冲 H 模托卡马克（EAST/KSTAR）已就绪，主控台位于 %s，%s，%s。");
            pair("command.nucleolab.sparc_tokamak", "Compact 12 T HTS REBCO Tokamak (SPARC) ready at %s, %s, %s.", "高温超导紧凑高场托卡马克（SPARC 12 T）已就绪，主控台位于 %s，%s，%s。");
            pair("command.nucleolab.jtext_tokamak", "Copper-Coil Pulsed Tokamak (J-TEXT) ready at %s, %s, %s.", "常规铜线圈脉冲托卡马克（J-TEXT）已就绪，主控台位于 %s，%s，%s。");
            pair("command.nucleolab.stellarator_w7x",
                "Stellarator at %s, %s, %s. External coils twist the field without requiring a large toroidal plasma current.",
                "仿星器主控位于 %s，%s，%s。外部线圈形成扭转磁场，无需依赖大的环向等离子体电流。");
            pair("command.nucleolab.spherical_tokamak", "Cored-Apple High-Beta Spherical Tokamak (NSTX-U/MAST-U) ready at %s, %s, %s.", "苹果核高 β 球形托卡马克（NSTX-U/MAST-U）已就绪，主控台位于 %s，%s，%s。");
            pair("command.nucleolab.rfp_ktx", "Reversed-Field Pinch (KTX/RFX/MST) ready at %s, %s, %s.", "反场箍缩装置（KTX 科大一环/RFX）已就绪，主控台位于 %s，%s，%s。");
            pair("command.nucleolab.magnetic_mirror", "Tandem Magnetic Mirror (GDT/WHAM) ready at %s, %s, %s.", "开放式串级磁镜装置（GDT/WHAM）已就绪，主控台位于 %s，%s，%s。");
            pair("command.nucleolab.laser_icf_nif", "Laser ICF Target Chamber (NIF/SG-III) ready at %s, %s, %s.", "激光惯性约束靶室球壳（NIF/神光）已就绪，主控台位于 %s，%s，%s。");
            pair("command.nucleolab.z_pinch", "Sandia Z-Pinch Pulsed-Power Deck ready at %s, %s, %s.", "Sandia Z-箍缩脉冲功率圆盘已就绪，主控台位于 %s，%s，%s。");
            pair("command.nucleolab.craft_platform", "CRAFT (KuaFu) Fusion Engineering Hall ready at %s, %s, %s.", "CRAFT 夸父关键系统试验平台已就绪，主控台位于 %s，%s，%s。");
            pair("command.nucleolab.fusion_park", "Fusion Science Exhibition Park ready at %s, %s, %s — walk the central boulevard to inspect MCF, ICF, and CRAFT facilities. For both wings use /nucleolab scale fusion_park.", "聚变大科学综合展园已在 %s，%s，%s 就绪——沿中央步道漫游磁约束、惯性约束与 CRAFT 工程平台。带两翼的完整园区请用 /nucleolab scale fusion_park。");
            pair("block.nucleolab.laser_icf_controller", "Laser ICF Target Controller", "激光惯性约束聚变主控台");
            pair("block.nucleolab.target_chamber_hull", "10m Target Chamber Sphere Hull", "10 米球形靶室防护壳");
            pair("block.nucleolab.laser_beamline_port", "351 nm UV Laser Beamline Port", "351 nm 紫外高能激光束线口");
            pair("block.nucleolab.hohlraum_target_pedestal", "Gold Hohlraum Target Positioner", "金黑腔靶丸定位臂");
            pair("block.nucleolab.pulsed_capacitor_bank", "High-Voltage Pulsed Capacitor Bank", "高压脉冲储能电容器阵列");
            pair("icf.nucleolab.mode.indirect", "Gold Hohlraum ↻", "金黑腔间接驱动 ↻");
            pair("icf.nucleolab.mode.direct", "Direct Drive ↻", "激光直接驱动 ↻");
            pair("icf.nucleolab.fire", "Fire Shot", "点火打靶");
            pair("icf.nucleolab.shots", "Shots %s", "打靶 %s 发");
            pair("icf.nucleolab.beams_caps", "Beams %s  ·  Caps %s", "激光束线 %s 路 · 电容 %s 组");
            pair("icf.nucleolab.symmetry", "Implosion Symmetry %s", "内爆对称性 %s");
            pair("icf.nucleolab.charge", "Cap Bank", "储能充能");
            pair("icf.nucleolab.title_chamber", "10m ICF Sphere · NIF/SG", "10 米靶室 · NIF / 神光");
            pair("icf.nucleolab.capsule", "Cryo Fuel Capsule", "低温聚变靶丸装填");
            pair("icf.nucleolab.hohlraum_active", "X-Ray Bath (High Sym.)", "黑腔 X 射线匀化（高对称）");
            pair("icf.nucleolab.direct_active", "Direct Laser (Lower Sym.)", "激光直照（对称性较低）");
            pair("icf.nucleolab.note_wall", "Q_target > 1 ≠ net electricity", "靶增益 > 1 ≠ 电网净发电");
            pair("icf.nucleolab.status.ready", "Charged · Ready", "充能就绪可打靶");
            pair("icf.nucleolab.status.charging", "Charging Capacitors…", "电容阵列充能中…");
            pair("icf.nucleolab.status.fired_ignition", "Target Ignition Q>1!", "达成靶点火增益 Q>1!");
            pair("icf.nucleolab.status.fired_subignition", "Sub-Ignition Pulse", "次点火物理实验发次");
            pair("icf.nucleolab.status.sphere", "Build 11x11x11 Sphere", "请搭建 11×11×11 靶室球壳");
            pair("icf.nucleolab.status.hohlraum", "Place Center Hohlraum", "请在球心放置黑腔定位臂");
            pair("icf.nucleolab.status.beams", "Mount 4+ Laser Ports", "球壳至少安装 4 路激光束线");
            pair("icf.nucleolab.status.capacitors", "Add 4+ Capacitor Banks", "外围需配 4 组以上电容阵列");
            pair("icf.nucleolab.status.fuel", "Load D+T Target Fuel", "请装入靶丸燃料盒");
            pair("icf.nucleolab.status.unloaded", "Chamber Unloaded", "靶室区块未加载");
            pair("block.nucleolab.z_pinch_controller", "Z-Pinch Pulsed-Power Controller", "Z-箍缩电磁驱动主控台");
            pair("block.nucleolab.marx_transmission_line", "Radial Marx Transmission Line", "放射状马克思脉冲传输线");
            pair("block.nucleolab.z_pinch_wire_array", "Tungsten Wire-Array Pinch Target", "钨丝阵 / MagLIF 箍缩柱靶");
            pair("block.nucleolab.craft_platform_controller", "CRAFT Engineering Platform Console", "CRAFT 夸父工程研究平台主控台");
            pair("block.nucleolab.magnet_quench_bay", "Superconducting Magnet Quench Bay", "超导磁体失超测试台");
            pair("block.nucleolab.divertor_heat_testbed", "Divertor High-Heat-Flux Stand", "偏滤器高热流电子束测试台");
            pair("block.nucleolab.blanket_breeding_rig", "Tritium Blanket Qualification Rig", "产氚包层模块工程验证台");
            pair("zpinch.nucleolab.fire", "Discharge Pulse", "释放巨脉冲");
            pair("zpinch.nucleolab.shots", "Shots %s", "脉冲 %s 发");
            pair("zpinch.nucleolab.spokes_caps", "Marx Lines %s · Caps %s", "传输线 %s · 电容 %s");
            pair("zpinch.nucleolab.charge", "Marx Bank", "马克思充能");
            pair("zpinch.nucleolab.title_deck", "13m Radial Z-Pinch · Sandia Z", "13 米放射圆盘 · Sandia Z");
            pair("zpinch.nucleolab.liner", "Wire-Array / MagLIF Load", "丝阵 / 磁化套筒靶负载");
            pair("zpinch.nucleolab.formula", "P_B = Bθ² / 2μ₀ ∝ I² / r²", "磁箍缩压 P_B ∝ I² / r²");
            pair("zpinch.nucleolab.note_scaling", "Pulse pressure and X-rays from the last shot.", "显示上次脉冲的磁压与 X 射线能量。");
            pair("zpinch.nucleolab.status.ready", "Marx Charged · Ready", "充能就绪可放电");
            pair("zpinch.nucleolab.status.charging", "Charging Marx Bank…", "马克思银行充能中…");
            pair("zpinch.nucleolab.status.fired", "Pinch Discharged!", "强磁箍缩脉冲释放！");
            pair("zpinch.nucleolab.status.wire_array", "Mount Center Wire Array", "中心需立 3 格高钨丝阵柱");
            pair("zpinch.nucleolab.status.spokes", "Add 12+ Marx Lines", "圆盘需铺 12 格以上传输线");
            pair("zpinch.nucleolab.status.capacitors", "Add 8+ Capacitor Banks", "外缘需配 8 组以上电容阵列");
            pair("zpinch.nucleolab.status.fuel", "Load Target Fuel", "请装入靶负载燃料盒");
            pair("zpinch.nucleolab.status.unloaded", "Deck Unloaded", "平台区块未加载");
            pair("craft.nucleolab.non_burning_banner", "CRAFT Engineering Platform — Component Qualification (No Plasma Ignition)", "CRAFT 夸父工程研究设施 — 关键部件综合验证（不直接聚变点火）");
            pair("craft.nucleolab.toggle_on", "Start Tests", "启动工程测试");
            pair("craft.nucleolab.toggle_off", "Pause Tests", "暂停测试台");
            pair("craft.nucleolab.lbl_current", "Coil Test Current", "超导磁体测试电流");
            pair("craft.nucleolab.lbl_flux", "Divertor Heat Load", "偏滤器热负荷");
            pair("craft.nucleolab.lbl_flow", "Coolant Flow", "冷却循环流量");
            pair("craft.nucleolab.pillar_magnet", "1. Superconducting Magnet", "一、超导磁体失超裕度");
            pair("craft.nucleolab.pillar_divertor", "2. Tungsten Divertor (10-20 MW/m²)", "二、偏滤器高热流耐受");
            pair("craft.nucleolab.pillar_blanket", "3. Tritium Breeding (TBR ≥ 1.05)", "三、产氚包层自持验证");
            pair("craft.nucleolab.pass", "PASS", "通过");
            pair("craft.nucleolab.pending", "TEST", "待检");
            pair("craft.nucleolab.need_cryo", "Attach 4.2 K Cryo Plant!", "缺少 4.2 K 液氦制冷机！");
            pair("craft.nucleolab.need_mag_bay", "Place Magnet Quench Bay", "请布置超导磁体失超测试台");
            pair("craft.nucleolab.need_div_bay", "Place Divertor Stand + Tiles", "请布置偏滤器测试台与钨靶板");
            pair("craft.nucleolab.need_blk_rig", "Place Blanket Rig + Modules", "请布置产氚包层台与锂包层块");
            pair("craft.nucleolab.all_pass", "ALL 3 ENGINEERING PILLARS QUALIFIED", "三大聚变主机关键系统全部通过验证！");
            pair("craft.nucleolab.testing", "Qualification In Progress…", "关键部件工程验证运行中…");
            pair("craft.nucleolab.standby", "Test Hall Standby", "工程大厅待机");
            pair("block.nucleolab.pool_reactor_controller", "Pool Reactor Controller", "池式研究堆控制器");
            pair("block.nucleolab.reactor_pool_wall", "Reactor Pool Wall", "反应堆池壁");
            pair("block.nucleolab.reactor_core_grid", "Reactor Core Grid", "堆芯格架");
            pair("block.nucleolab.leu_fuel_assembly", "LEU Fuel Assembly", "低浓铀燃料组件");
            pair("block.nucleolab.graphite_moderator", "Graphite Moderator", "石墨慢化剂");
            pair("block.nucleolab.control_rod_assembly", "Control Rod Assembly", "控制棒组件");
            pair("pool.nucleolab.fault.none", "Pool assembled. Water covers the core.", "池体结构完整，水层覆盖堆芯。");
            pair("pool.nucleolab.fault.front", "Center the controller on the front rim (%s, %s, %s).", "将控制器置于前沿中央，面朝池外（%s, %s, %s）。");
            pair("pool.nucleolab.fault.unloaded", "Pool chunk unavailable at %s, %s, %s.", "池体区块未加载（%s, %s, %s）。");
            pair("pool.nucleolab.fault.floor", "Place a core grid at %s, %s, %s.", "此处需要堆芯格架（%s, %s, %s）。");
            pair("pool.nucleolab.fault.core", "Check the core layer at %s, %s, %s. Seal the edge.", "检查堆芯层材料与边缘密封（%s, %s, %s）。");
            pair("pool.nucleolab.fault.rim", "Repair the pool wall at %s, %s, %s.", "请补齐池壁（%s, %s, %s）。");
            pair("pool.nucleolab.fault.missing_fuel", "Place fuel inside the core layer.", "在堆芯层内部放入燃料组件。");
            pair("pool.nucleolab.fault.missing_rod", "Fit a control rod in the core layer.", "在堆芯层安装控制棒组件。");
            pair("pool.nucleolab.fault.water", "Add source water at %s, %s, %s.", "此处需要静止水源（%s, %s, %s）。");
            pair("pool.nucleolab.fault.open_top", "Clear the opening at %s, %s, %s.", "移除水面上方的方块（%s, %s, %s）。");

            // WP-32 Scintillation Fabrication, Optical Chain & Cleanroom Translations
            pair("item.nucleolab.purified_styrene", "Purified Styrene Monomer", "高纯苯乙烯单体");
            pair("item.nucleolab.organic_fluor_powder", "Organic Fluor Solute (PPO/POPOP)", "有机荧光溶质 (PPO/POPOP)");
            pair("item.nucleolab.purified_halide_salt", "High-Purity Halide Salt (NaI/CsI)", "高纯卤化物盐原料 (NaI/CsI)");
            pair("item.nucleolab.rare_earth_oxide", "High-Purity Rare-Earth / Bi Oxide", "高纯稀土/氧化铋原料");
            pair("item.nucleolab.thallium_dopant", "Trace Thallium Activator (Tl)", "微量铊激活剂 (Tl · ppm)");
            pair("item.nucleolab.cerium_dopant", "Trace Cerium Activator (Ce)", "微量铈激活剂 (Ce · ppm)");
            pair("item.nucleolab.inert_gas_cylinder", "Inert Gas Cylinder (Ar / N₂)", "高纯惰性保护气瓶 (Ar / N₂)");
            pair("item.nucleolab.barium_sulfate_coating", "BaSO₄ Diffuse Reflector Coating", "硫酸钡光学反射涂层 (BaSO₄)");
            pair("item.nucleolab.optical_silicone_grease", "Optical Silicone Coupling Grease", "光学耦合硅油 (n = 1.47)");
            pair("item.nucleolab.hermetic_window_seal", "Hermetic Al/Be Window Seal", "铝/铍透光窗气密焊封件");
            pair("item.nucleolab.pmt_tube", "Bialkali Photomultiplier Tube (PMT)", "双碱真空光电倍增管 (PMT)");
            pair("item.nucleolab.sipm_sensor", "Silicon Photomultiplier Array (SiPM)", "硅光电倍增管阵列 (SiPM)");
            pair("item.nucleolab.light_tight_housing", "Light-Tight Shielded Housing", "避光屏蔽暗盒外壳");
            pair("item.nucleolab.scintillator_ingot", "Scintillator Crystal Billet", "闪烁体晶坯");
            pair("item.nucleolab.lsc_vial", "Liquid Scintillation Vial (LSC)", "低本底液闪测量瓶 (LSC)");
            pair("item.nucleolab.detector_probe", "Scintillation Detector Probe", "闪烁体探测器探头");
            pair("item.nucleolab.spectrum_data_card", "MCA Spectrum & Calibration Card", "MCA 能谱与校准报告数据卡");
            pair("block.nucleolab.crystal_furnace_controller", "Single-Crystal Growth Furnace Controller", "单晶生长炉主控台");
            pair("block.nucleolab.crystal_furnace_casing", "Thermal-Gradient Furnace Casing", "精密温控单晶炉壁");
            pair("block.nucleolab.crystal_puller_head", "Czochralski Rotary Puller Head", "提拉法精密旋转拉晶头");
            pair("block.nucleolab.polymerization_bench", "Deoxygenation Polymerization & LSC Bench", "除氧聚合与液闪配制台");
            pair("block.nucleolab.optical_polishing_bench", "Optical Polishing & Reflector Bench", "晶体切割抛光与反射涂覆台");
            pair("block.nucleolab.glovebox_assembly_bench", "Inert Glovebox & Optoelectronic Bench", "干燥惰性手套箱光电装配台");
            pair("detector.nucleolab.arch.ionization_chamber", "Ionization Chamber", "电离室");
            pair("detector.nucleolab.arch.proportional_counter", "Proportional Counter", "气体正比计数管");
            pair("detector.nucleolab.arch.geiger_muller", "Geiger-Müller Tube", "盖革-米勒计数管");
            pair("detector.nucleolab.arch.plastic_scintillator", "Plastic Scintillator (EJ-200)", "有机塑料闪烁体 (EJ-200)");
            pair("detector.nucleolab.arch.liquid_scintillator", "Liquid Scintillator (LSC)", "液体闪烁体 (LSC)");
            pair("detector.nucleolab.arch.csi_tl", "CsI(Tl) Crystal", "碘化铯铊 CsI(Tl)");
            pair("detector.nucleolab.arch.nai_tl", "NaI(Tl) Crystal", "碘化钠铊 NaI(Tl)");
            pair("detector.nucleolab.arch.bgo", "BGO (Bi₄Ge₃O₁₂)", "锗酸铋 BGO");
            pair("detector.nucleolab.arch.lyso_ce", "LYSO(Ce) Crystal", "硅酸钇镥铈 LYSO(Ce)");
            pair("detector.nucleolab.arch.sbd_silicon", "Au-Si Surface Barrier (SBD)", "金硅面垒探测器 (SBD)");
            pair("detector.nucleolab.arch.si_pin", "Silicon PIN Diode", "硅 PIN 半导体探测器");
            pair("detector.nucleolab.arch.cvd_diamond", "CVD Diamond Detector", "CVD 人工金刚石探测器");
            pair("detector.nucleolab.arch.hpge_semiconductor", "HPGe Semiconductor (77 K)", "高纯锗半导体 HPGe (77 K)");
            pair("detector.nucleolab.arch.he3_proportional", "He-3 / BF₃ Neutron Tube", "氦-3 / 三氟化硼中子管");
            pair("detector.nucleolab.arch.fission_chamber", "U-235 Fission Chamber", "裂变电离室 (U-235)");
            pair("detector.nucleolab.arch.clyc_psd", "CLYC Dual-Mode (PSD)", "CLYC 中子/γ 双模闪烁体");
            pair("detector.nucleolab.arch.activation_foil", "Au-197 Foil / CR-39", "金箔活化 / CR-39 径迹");
            pair("detector.nucleolab.arch.labr3_ce", "LaBr₃(Ce) Scintillator (2.8%)", "溴化镧闪烁体 LaBr₃(Ce)");
            pair("detector.nucleolab.arch.czt_semiconductor", "CdZnTe (CZT) Room-Temp", "常温碲锌镉探测器 (CZT)");
            pair("detector.nucleolab.arch.sdd_xrf", "Silicon Drift Detector (SDD)", "硅漂移 XRF 探测器 (SDD)");
            pair("detector.nucleolab.arch.tld_osl_dosimeter", "TLD / OSL Personal Badge", "TLD / OSL 个人剂量工牌");
            pair("detector.nucleolab.arch.mwpc_gem_tracker", "MWPC / Triple-GEM 2D Tracker", "多丝室 / Triple-GEM 成像器");
            pair("detector.nucleolab.sensor.none", "No Photodetector", "未装光电器件");
            pair("detector.nucleolab.sensor.pmt_bialkali", "Bialkali PMT (415 nm)", "双碱 PMT (415 nm)");
            pair("detector.nucleolab.sensor.sipm_array", "SiPM Array (420–550 nm)", "SiPM 阵列 (420–550 nm)");
            pair("detector.nucleolab.ingot_named", "%s Billet", "%s 晶坯");
            pair("detector.nucleolab.ingot_cracked", "Cracked Polycrystal (%s)", "开裂多晶废锭 (%s)");
            pair("detector.nucleolab.ingot_deliquesced", "Deliquesced Ruined (%s)", "吸潮发白报废 (%s)");
            pair("detector.nucleolab.probe_named", "%s + %s Probe", "%s + %s 探头");
            pair("detector.nucleolab.tip.quality", "Crystal Quality %s  ·  Peak %s", "晶体质量 %s  ·  发射峰 %s");
            pair("detector.nucleolab.tip.dopant", "Dopant %s ppm  ·  Luminescence Eff. %s", "掺杂浓度 %s ppm  ·  发光效率 %s");
            pair("detector.nucleolab.tip.polished_yes", "Optical Polish: Mirror Finish", "光学抛光：已完成镜面抛光");
            pair("detector.nucleolab.tip.polished_no", "Optical Polish: Rough (Cut & Polish Needed)", "光学抛光：未抛光（请上抛光台）");
            pair("detector.nucleolab.tip.reflector_yes", "Reflector: BaSO₄ Diffuse Coating", "反射层：已涂覆硫酸钡反射层");
            pair("detector.nucleolab.tip.reflector_no", "Reflector: Bare (High Side Light Loss)", "反射层：未涂覆（侧面严重漏光）");
            pair("detector.nucleolab.tip.hygroscopic_warn", "Hygroscopic! Unsealed Moisture: %s", "极易潮解！未密封吸潮度：%s");
            pair("detector.nucleolab.tip.lsc_use", "4π Low-Energy β (H-3 18.6 keV, C-14 156 keV)", "4π 几何低能 β 专用（氚 H-3 / 碳-14）");
            pair("detector.nucleolab.tip.lsc_purged", "Deoxygenated with Inert Gas", "已完成惰性气体除氧");
            pair("detector.nucleolab.tip.fwhm", "FWHM @ 662 keV: %s  ·  Light Coll. %s", "662 keV 分辨率 FWHM: %s  ·  收光率 %s");
            pair("detector.nucleolab.tip.cal_yes", "MCA Calibrated (Cs-137 & Co-60)", "已完成标准源能量刻度");
            pair("detector.nucleolab.tip.cal_no", "Calibrate with Cs-137 + Co-60", "到铅室用 Cs-137、Co-60 刻度");
            pair("detector.nucleolab.tip.lu176_self", "Contains Natural Lu-176 Intrinsic Background (202/307 keV)", "含天然 Lu-176 晶体自本底 (202/307 keV)");
            pair("detector.nucleolab.tip.card_blank", "Blank MCA Report Card", "空白 MCA 能谱数据卡");
            pair("detector.nucleolab.tip.card_probe", "Probe: %s + %s", "探头：%s + %s");
            pair("detector.nucleolab.tip.card_cal", "Calibrated FWHM @ 662 keV: %s", "标定 662 keV FWHM：%s");
            pair("detector.nucleolab.tip.card_id", "Identified: %s  (Peak %s)", "指认核素：%s（主峰 %s）");
            pair("detector.nucleolab.fault.ready", "Optical Chain Ready", "光学与电子链路良好");
            pair("detector.nucleolab.fault.crystal_cracked", "Fault: Thermal Gradient / Pull Speed Cracked Crystal", "故障：温梯/拉速失控致多晶开裂");
            pair("detector.nucleolab.fault.dopant_mismatch", "Fault: Dopant ppm Mismatch / Concentration Quenching", "故障：激活剂 ppm 配比错误或浓度淬灭");
            pair("detector.nucleolab.fault.oxygen_quenched", "Fault: Oxygen Quenching (Missing Ar/N₂ Purge)", "故障：未除氧触发氧淬灭，发光减半");
            pair("detector.nucleolab.fault.unannealed_stress", "Warning: Unannealed Internal Stress", "警告：未退火存在内应力");
            pair("detector.nucleolab.fault.unpolished_surface", "Warning: Rough Surface Scatters Photons", "警告：晶体未光学抛光");
            pair("detector.nucleolab.fault.missing_reflector", "Warning: No BaSO₄ Reflector (>60% Side Loss)", "警告：缺少硫酸钡反射层（侧面漏光）");
            pair("detector.nucleolab.fault.missing_optical_coupling", "Fault: Air Gap TIR — Add Optical Silicone Grease!", "故障：缺光学硅油全反射丢光，分辨率恶化！");
            pair("detector.nucleolab.fault.unsealed_hygroscopic", "Warning: Unsealed NaI Absorbs Air Moisture!", "警告：未气密封装，NaI 暴露空气将潮解！");
            pair("detector.nucleolab.fault.deliquesced", "RUINED: NaI(Tl) Deliquesced White & Opaque!", "已报废：NaI(Tl) 吸潮发白完全失效！");
            pair("detector.nucleolab.fault.ambient_light_flood", "Fault: No Light-Tight Housing — Ambient Flood!", "故障：缺少避光暗盒，环境光淹没信号！");
            pair("detector.nucleolab.fault.missing_photodetector", "Insert PMT Tube or SiPM Array", "请装入 PMT 或 SiPM 光电器件");
            pair("detector.nucleolab.fault.hv_drift", "Fault: PMT HV Unstable — Spectral Peak Drift!", "故障：PMT 高压不稳导致增益与谱线漂移！");
            pair("detector.nucleolab.fault.no_photopeak_compton_only", "Low-Z Organic: Compton Edge Only (No γ Photopeak)", "低 Z 有机塑料：仅见康普顿边，无 γ 全能峰");
            pair("detector.nucleolab.fault.needs_cryo_77k", "Requires 77 K Liquid Nitrogen Cryostat", "需 77 K 液氮持续制冷");
            pair("detector.nucleolab.route.bridgman", "Bridgman Crucible Lowering", "布里奇曼坩埚下降法");
            pair("detector.nucleolab.route.czochralski", "Czochralski Rotary Pulling", "切克劳斯基高温提拉法");
            pair("detector.nucleolab.undoped", "Undoped (Intrinsic)", "无需掺杂 (本征发光)");
            pair("detector.nucleolab.bridgman_zone", "Dual-Zone 680 °C", "双温区 680 °C");
            pair("detector.nucleolab.btn.grow", "Grow", "开始拉晶");
            pair("detector.nucleolab.btn.anneal_on", "Anneal: ON", "退火：开");
            pair("detector.nucleolab.btn.anneal_off", "Anneal: OFF", "退火：关");
            pair("detector.nucleolab.btn.polymerize", "Start Synthesis", "启动聚合 / 配液");
            pair("detector.nucleolab.btn.polish", "Polish & Coat", "抛光并涂反射层");
            pair("detector.nucleolab.btn.assemble", "Assemble Probe", "手套箱装配探头");
            pair("detector.nucleolab.mode.plastic", "Route: Plastic EJ-200 ↻", "路线：塑料闪烁体 ↻");
            pair("detector.nucleolab.mode.lsc", "Route: Liquid LSC Vial ↻", "路线：液闪测量瓶 ↻");
            pair("detector.nucleolab.lsc_ambient", "Ambient LSC Mix", "常温低本底配液");
            pair("detector.nucleolab.slot.raw", "Raw", "原料");
            pair("detector.nucleolab.slot.dopant", "Dop.", "掺杂");
            pair("detector.nucleolab.slot.gas", "Ar/N₂", "惰气");
            pair("detector.nucleolab.slot.out", "Out", "产物");
            pair("detector.nucleolab.slot.styrene", "Styr", "单体");
            pair("detector.nucleolab.slot.fluor", "Flr", "荧光");
            pair("detector.nucleolab.slot.ingot", "Billet", "晶坯");
            pair("detector.nucleolab.slot.baso4", "BaSO₄", "反射层");
            pair("detector.nucleolab.furnace.status.ready", "3×5×3 Furnace Ready", "3×5×3 单晶炉就绪");
            pair("detector.nucleolab.furnace.status.growing", "Growing Single Crystal…", "单晶生长与退火中…");
            pair("detector.nucleolab.furnace.status.casing", "Build 3×5×3 Furnace Casing", "请搭建 3×5×3 单晶炉体");
            pair("detector.nucleolab.furnace.status.hollow", "Keep Center Shaft Air", "炉膛中心轴请保持中空");
            pair("detector.nucleolab.furnace.status.cap", "Seal Top Cap (y+4)", "请封好顶层炉盖");
            pair("detector.nucleolab.furnace.status.unloaded", "Furnace Chunk Unloaded", "炉体区块未加载");
            pair("detector.nucleolab.furnace.status.need_puller", "Mount Czochralski Puller Head!", "提拉法需在炉顶装旋转拉晶头！");
            pair("detector.nucleolab.furnace.status.need_raw", "Load Halide Salt / Rare-Earth Oxide", "请放入高纯卤盐或稀土氧化物");
            pair("detector.nucleolab.furnace.status.output_full", "Remove Finished Crystal", "请先取出成品晶坯");
            pair("detector.nucleolab.furnace.status.need_power", "Attach FE Power Buffer", "请旁接 FE 储能箱供电");
            pair("detector.nucleolab.furnace.puller_ok", "Top Head: Czochralski Puller Ready", "炉顶：已装提拉法旋转拉晶头");
            pair("detector.nucleolab.furnace.puller_none", "Top Head: Bridgman Cap Only", "炉顶：仅支持布里奇曼下降法");
            pair("detector.nucleolab.furnace.tip", "Keep inert Ar/N₂ & matching ppm dopant.", "保持惰性保护气与准确 ppm 掺杂。");
            pair("detector.nucleolab.poly.inert_ok", "Ar/N₂ Purge Active (Oxygen-Free)", "惰性气体除氧就绪（无氧淬灭）");
            pair("detector.nucleolab.poly.oxygen_warn", "NO Ar/N₂! Oxygen Will Quench Light!", "缺惰性气！溶解氧将导致荧光淬灭！");
            pair("detector.nucleolab.poly.desc_plastic", "Polymerizes styrene + fluors at 70–100 °C and anneals stress. Fast 2.1 ns timing, Compton-only for γ.", "70–100 °C 热聚合苯乙烯与荧光溶质并退火释放应力。2.1 ns 极快定时，对 γ 仅现康普顿边。");
            pair("detector.nucleolab.poly.desc_lsc", "Prepares a 4π liquid scintillation vial that dissolves low-energy β emitters like H-3 (18.6 keV) and C-14.", "配制 4π 低本底液闪瓶，直接测穿不透实体探测窗的极低能 β（如氚 H-3 与碳-14）。");
            pair("detector.nucleolab.opt.header", "Crystal Inspection", "晶坯光学检查");
            pair("detector.nucleolab.opt.empty", "Insert a grown billet or plastic ingot on the left, plus optional BaSO₄ coating.", "左侧放入晶坯或塑料块，中槽放硫酸钡反射涂层。");
            pair("detector.nucleolab.opt.physics", "Optical mirror polishing removes surface scatter, and BaSO₄ coats the 5 non-exit faces to reflect photons toward the PMT/SiPM.", "光学抛光消除表面散射；5 个非出光面涂覆硫酸钡反射层，将闪烁光子导回出光面。");
            pair("detector.nucleolab.opt.done_full", "Polished + BaSO₄ Reflector Complete", "已完成光学抛光与反射层涂覆");
            pair("detector.nucleolab.opt.done_bare", "Polished Without Reflector (Test Mode)", "已抛光但未涂反射层（对比测试）");
            pair("detector.nucleolab.glove.title", "Inert Dry Glovebox", "干燥惰性手套箱");
            pair("detector.nucleolab.glove.grease_ok", "Silicone Grease: Coupled", "光学硅油：已耦合消除空气隙");
            pair("detector.nucleolab.glove.grease_no", "No Grease: Air-Gap TIR!", "缺硅油：空气隙全反射丢光！");
            pair("detector.nucleolab.glove.seal_ok", "Al/Be Window: Hermetic", "透光窗：已气密焊封防潮");
            pair("detector.nucleolab.glove.seal_no", "Unsealed: Hygroscopic Risk!", "未焊封：NaI 暴露将潮解！");
            pair("detector.nucleolab.glove.dark_ok", "Housing: Light-Tight", "避光壳：暗盒完全遮光");
            pair("detector.nucleolab.glove.dark_no", "Open: Ambient Light Flood!", "无暗盒：环境光将淹没信号！");
            pair("detector.nucleolab.glove.slot_hint", "Slots: Billet | PMT/SiPM | Grease | Seal | Dark Box", "槽位：晶坯 | 光电器件 | 硅油 | 焊封 | 暗盒");
            pair("detector.nucleolab.glove.preview", "Optical Chain Prediction", "光学链路实时预测");
            pair("detector.nucleolab.glove.tip", "Omit grease, seal, or dark box to test real failure physics in the MCA!", "可故意省去硅油/焊封/暗盒，在 MCA 里亲眼对比失效物理！");
            pair("detector.nucleolab.glove.empty", "Insert a crystal billet and a PMT (415 nm best for NaI) or SiPM (best for CsI/LYSO) to preview resolution.", "装入晶坯与 PMT（匹配 NaI 415 nm）或 SiPM（匹配 CsI/LYSO）即可实时预测能量分辨率。");

            // WP-33 Low-Background Lead Castle MCA & Handheld RIID Translations
            pair("block.nucleolab.mca_spectrometer_controller", "MCA Gamma Spectrometer Console", "多道分析仪 MCA γ 能谱主控台");
            pair("block.nucleolab.mca_lead_castle", "Low-Background Lead Castle Block", "低本底铅屏蔽室构件");
            pair("item.nucleolab.handheld_gamma_spectrometer", "Handheld Gamma Spectrometer (RIID)", "便携式 γ 能谱仪 (RIID)");
            pair("detector.nucleolab.mca.cal1", "Cal Cs-137", "刻度 Cs137");
            pair("detector.nucleolab.mca.cal2", "Cal Co-60", "刻度 Co60");
            pair("detector.nucleolab.mca.identify", "Identify & Export Card", "核素识别并导出报告卡");
            pair("detector.nucleolab.mca.slot_probe", "Probe", "探头");
            pair("detector.nucleolab.mca.slot_src", "Src", "样品");
            pair("detector.nucleolab.mca.slot_card", "Card", "空卡");
            pair("detector.nucleolab.mca.slot_out", "Log", "报告");
            pair("detector.nucleolab.mca.shield_ok", "3×3×3 Lead Castle: Low-BG (94%↓)", "3×3×3 铅室完整：低本底屏蔽 (↓94%)");
            pair("detector.nucleolab.mca.shield_open", "Unshielded: High K-40 Room BG", "未装铅室：环境钾-40本底较高");
            pair("detector.nucleolab.mca.cal1_wait_co60", "Cs-137 Locked! Now Load Co-60", "已锁 Cs-137！请换 Co-60 完成刻度");
            pair("detector.nucleolab.mca.insert_probe", "Insert a Detector Probe or LSC Vial in slot 1, and a Nuclide Sample in slot 2.", "槽1放闪烁体探头或液闪瓶，槽2放标准源或待测核素样品。");
            pair("detector.nucleolab.mca.no_signal", "Insert Probe to Acquire Spectrum", "装入探头即可实时采集能谱");
            pair("detector.nucleolab.riid.swapped", "Detector probe installed in Handheld Gamma Spectrometer.", "已将闪烁体探头装入便携式 γ 能谱仪。");
            pair("detector.nucleolab.riid.no_probe", "No probe installed! Sneak + Right-Click with a Detector Probe in offhand.", "未装探头！副手持探测器探头并潜行右键即可装入。");
            pair("detector.nucleolab.riid.uncalibrated", "Probe uncalibrated! Calibrate with Cs-137 & Co-60 in the MCA first.", "探头未刻度！请先在 MCA 铅室用 Cs-137 与 Co-60 完成能量刻度。");
            pair("detector.nucleolab.riid.identified", "RIID Match: %s  (Peak %s keV · FWHM %s)", "便携谱仪指认：%s（主峰 %s keV · FWHM %s）");
            pair("detector.nucleolab.riid.no_gamma_peak", "No distinct γ photopeak resolved for this sample.", "未从该样品中解析出明确 γ 全能峰。");
            pair("detector.nucleolab.riid.field_gamma", "Live γ Field: %s µSv/h  (FWHM %s — Hold Sample in Offhand for Peak ID)", "实时 γ 场：%s µSv/h（FWHM %s · 副手持样品可直辨核素）");
            pair("detector.nucleolab.riid.background", "Ambient Background: %s µSv/h (Calibrated RIID Ready)", "环境天然本底：%s µSv/h（便携 γ 谱仪已刻度就绪）");
            pair("detector.nucleolab.riid.empty_tip", "Empty RIID — Sneak+Use with Probe in offhand", "空壳便携谱仪 — 副手持探头潜行右键安装");
            pair("detector.nucleolab.riid.usage", "Use: Scan γ field or Offhand Sample · Sneak+Use: Swap Probe", "右键：扫描 γ 场或副手样品 · 潜行右键：更换探头");
            pair("command.nucleolab.detector_lab", "Scintillation Detector Cleanroom & MCA Spectroscopy Lab ready at %s, %s, %s.", "闪烁体探测器洁净产线与低本底 γ 能谱实验室已在 %s，%s，%s 就绪。");

            // WP-35 Gas-Filled Detectors (Ionization Chamber, Proportional Counter, Crafted G-M Tube)
            pair("item.nucleolab.graphite_cathode_shell", "High-Purity Graphite Ion-Chamber Shell", "高纯石墨电离室阴极外壳");
            pair("item.nucleolab.polished_metal_cylinder", "Polished Metal Cathode Cylinder", "内壁抛光金属阴极圆筒");
            pair("item.nucleolab.tungsten_anode_wire", "Fine Tungsten Anode Wire (25 µm)", "极细阳极钨丝 (10–50 µm)");
            pair("item.nucleolab.ceramic_feedthrough", "Alumina Ceramic-Metal HV Feedthrough", "氧化铝陶瓷-金属高压真空馈通");
            pair("item.nucleolab.guard_ring_assembly", "Equipotential Guard Ring (fA Metrology)", "等电位保护环 (Guard Ring · 防漏电)");
            pair("item.nucleolab.mica_entrance_window", "Thin Mica / Al Radiation Window", "薄云母 / 薄铝辐射入射窗");
            pair("item.nucleolab.p10_gas_cylinder", "P-10 Counting Gas Cylinder (90% Ar / 10% CH₄)", "P-10 正比计数混合气瓶 (90% Ar / 10% CH₄)");
            pair("item.nucleolab.halogen_quench_gas", "Halogen Quench Gas Fill (Long-Life G-M)", "卤素淬灭气体瓶（长寿命 G-M 管）");
            pair("item.nucleolab.organic_quench_gas", "Organic Vapor Quench Fill (Finite-Life G-M)", "有机蒸汽淬灭瓶（有限寿命 G-M 管）");
            pair("item.nucleolab.coaxial_signal_cable", "Low-Noise Shielded Coaxial Cable", "低噪声屏蔽同轴信号电缆");
            pair("item.nucleolab.gas_detector_assembly", "Gas-Filled Detector Tube", "气体辐射探测器管");
            pair("block.nucleolab.gas_tube_fabricator", "Gas Detector Fabrication & Bakeout Bench", "气体探测器装配、烘烤除气与充气台");
            pair("block.nucleolab.gas_detector_test_bench", "Gas Detector Wiring, Dark-Current & HV Plateau Bench", "气体探测器接线、暗电流与高压坪曲线测试台");
            pair("detector.nucleolab.gas_named", "%s Tube", "%s 实测管");
            pair("detector.nucleolab.gas.tip_fill", "Gas: %s  ·  Anode Centering %s", "工作气：%s  ·  阳极居中度 %s");
            pair("detector.nucleolab.gas.fill.dry_air_argon", "Dry Air / Ar", "干燥空气 / 氩气");
            pair("detector.nucleolab.gas.fill.p10_ar_ch4", "P-10 (90% Ar / 10% CH₄)", "P-10 (90% Ar / 10% CH₄)");
            pair("detector.nucleolab.gas.fill.ar_halogen", "Ar + Halogen Quench", "氩气 + 卤素淬灭");
            pair("detector.nucleolab.gas.fill.ar_organic", "Ar + Organic Vapor", "氩气 + 有机蒸汽淬灭");
            pair("detector.nucleolab.gas.guard_ok", "Guard Ring: Installed (fA Shunt)", "保护环：已安装（分流表面漏电流）");
            pair("detector.nucleolab.gas.guard_missing", "Guard Ring: MISSING (High Leakage!)", "保护环：缺失（表面漏电流超标！）");
            pair("detector.nucleolab.gas.vac_ok", "Vacuum Bakeout & Leak Check: PASS", "高真空烘烤除气与检漏：合格");
            pair("detector.nucleolab.gas.vac_bad", "Vacuum / Leak Check: FAILED", "真空除气或气密检漏：不合格");
            pair("detector.nucleolab.gas.cal_ok", "Calibrated @ %s  ·  Dark %s", "已校准 @ %s  ·  暗电流 %s");
            pair("detector.nucleolab.gas.cal_needed", "Uncalibrated — Wire & Test Plateau", "未标定 — 请上接线与坪曲线测试台");
            pair("detector.nucleolab.gas.btn_build", "Seal & Fill", "真空封装充气");
            pair("detector.nucleolab.gas.btn_cal", "Calibrate & Export", "标定并导出报告");
            pair("detector.nucleolab.gas.fab_slots", "Shell | Wire/Win | Ceramic | Guard | Gas", "壳体 | 钨丝/窗 | 陶瓷 | 保护环 | 气瓶");
            pair("detector.nucleolab.gas.ins_ok", "Insulator: Al₂O₃ Ceramic Seal OK", "绝缘馈通：高纯氧化铝密封良好");
            pair("detector.nucleolab.gas.ins_no", "No Ceramic Feedthrough (Creepage!)", "缺陶瓷绝缘馈通（高压爬电漏电！）");
            pair("detector.nucleolab.gas.fill_ok", "Working Gas Supply Ready", "工作气体供应就绪");
            pair("detector.nucleolab.gas.fill_none", "No Gas Cylinder (Unsealed Air)", "未装气瓶（无法完成气体置换）");
            pair("detector.nucleolab.gas.hint_ion", "Ion Chamber: Graphite shell + Guard Ring + Ceramic + Dry Ar/Air. DC electrometer, 100–300 V, no avalanche.", "电离室：石墨外壳 + 保护环 + 陶瓷绝缘 + 干燥氩气。100–300 V 饱和坪区，直流静电计测 fA/pA，无雪崩。");
            pair("detector.nucleolab.gas.hint_prop", "Proportional: Metal cylinder + centered 25 µm W wire + Vacuum Bakeout + P-10 (10% CH₄). Narrow 360–750 V window.", "正比计数管：抛光金属筒 + 居中细钨丝 + 烘烤除气 + P-10 (10% CH₄)。360–750 V 正比放大，可区分 α/β。");
            pair("detector.nucleolab.gas.hint_gm", "G-M Tube: Metal cylinder + W wire + Bakeout + Halogen/Organic quench gas. 920–1220 V plateau; dead time loses high cps.", "G-M 管：金属筒 + 钨丝 + 烘烤 + 卤素/有机淬灭气封口。920–1220 V 宽坪区，仅计数不分能量，高计数有死时间损失。");
            pair("detector.nucleolab.gas.wire.electrometer_dc", "DC Electrometer + Guard ↻", "直流静电计 + 保护环 ↻");
            pair("detector.nucleolab.gas.wire.scheme_a_anode_pos", "Scheme A: Anode +HV ↻", "方案A：阳极正高压 ↻");
            pair("detector.nucleolab.gas.wire.scheme_b_cathode_neg", "Scheme B: Cathode -HV ↻", "方案B：阴极负高压 ↻");
            pair("detector.nucleolab.gas.flux_normal", "Source Flux: Normal (1.2k cps) ↻", "源活度：常规 (1.2k cps) ↻");
            pair("detector.nucleolab.gas.flux_high", "Source Flux: High (15k cps!) ↻", "源活度：高通量 (15k cps!) ↻");
            pair("detector.nucleolab.gas.slot_tube", "Tube", "气室");
            pair("detector.nucleolab.gas.insert_tube", "Insert a Gas Detector Tube (Slot 1) and Standard Source (Slot 2) to sweep HV plateau.", "槽1放气体探测器，槽2放标准源即可扫描暗电流与高压坪曲线。");
            pair("detector.nucleolab.gas.no_curve", "Insert Gas Tube to Sweep 0–1500 V", "装入气体探测器扫描 0–1500 V 坪曲线");
            pair("detector.nucleolab.gas.region.recombination", "Region I: Recombination", "I 区：复合区（电压偏低）");
            pair("detector.nucleolab.gas.region.ionization_saturation", "Region II: Ion Saturation", "II 区：电离饱和坪区 (M=1)");
            pair("detector.nucleolab.gas.region.proportional", "Region III: Proportional", "III 区：正比放大区");
            pair("detector.nucleolab.gas.region.limited_proportional", "Region IV: Limited Prop.", "IV 区：有限正比区");
            pair("detector.nucleolab.gas.region.geiger_muller", "Region V: G-M Plateau", "V 区：盖革-米勒雪崩坪区");
            pair("detector.nucleolab.gas.region.continuous_discharge", "Region VI: Breakdown!", "VI 区：连续击穿放电！");
            pair("detector.nucleolab.gas.fault.ready", "Wiring, Dark Current & Plateau PASS", "接线、暗电流与坪曲线全部合格");
            pair("detector.nucleolab.gas.fault.electrode_burr", "Fault: Electrode Burr Micro-Discharge!", "故障：电极毛刺尖端放电与漏电！");
            pair("detector.nucleolab.gas.fault.anode_eccentric", "Fault: Eccentric Anode Wire Gain Spread!", "故障：阳极钨丝偏心致增益不均！");
            pair("detector.nucleolab.gas.fault.missing_guard_ring", "Fault: No Guard Ring (>800 fA Leakage!)", "故障：缺保护环致表面漏电流超标！");
            pair("detector.nucleolab.gas.fault.insulation_creepage", "Fault: Insulator Creepage Leakage!", "故障：缺少高纯陶瓷绝缘导致爬电！");
            pair("detector.nucleolab.gas.fault.no_vacuum_bakeout", "Fault: Unbaked H₂O/O₂ Outgassing!", "故障：未高温烘烤除气残留水氧杂质！");
            pair("detector.nucleolab.gas.fault.seal_leak", "Fault: Vacuum Leak — Gas Drifting!", "故障：气密检漏未过导致漏气漂移！");
            pair("detector.nucleolab.gas.fault.wrong_gas_mix", "Fault: Wrong Gas / P-10 CH₄ Ratio!", "故障：工作气种类或 P-10 比例错误！");
            pair("detector.nucleolab.gas.fault.no_quench_gas", "Fault: No Quench Gas — Self-Breakdown!", "故障：缺淬灭气体引发连续自持放电！");
            pair("detector.nucleolab.gas.fault.wrong_wiring", "Fault: Wrong Wiring / DC Blocking Cap!", "故障：接线方案错误（电离室禁隔直电容）！");
            pair("detector.nucleolab.gas.fault.missing_coupling_cap", "Fault: Scheme A Needs Coupling Cap!", "故障：方案A阳极正高压须接隔直电容！");
            pair("detector.nucleolab.gas.fault.ungrounded_shield", "Fault: Shield Floating — EMI Noise!", "故障：外部屏蔽壳未接地引入电磁干扰！");
            pair("detector.nucleolab.gas.fault.hv_out_of_region", "Fault: HV Outside Target Region!", "故障：所加高压未落入该探测器工作区！");
            pair("detector.nucleolab.gas.fault.continuous_breakdown", "FAULT: Continuous HV Breakdown!", "严重故障：高压击穿连续放电损坏！");
            pair("detector.nucleolab.gas.fault.quench_depleted", "Fault: Organic Quench Vapor Depleted!", "故障：有机淬灭蒸汽耗尽寿命终结！");

            // WP-36 77 K LN2-Cooled HPGe Semiconductor Spectrometer
            pair("item.nucleolab.liquid_nitrogen_canister", "Liquid Nitrogen Refill Canister (77 K LN₂)", "77 K 液氮补充罐 (LN₂)");
            pair("item.nucleolab.hpge_crystal_core", "12N Zone-Refined HPGe Germanium Core", "12N 区熔高纯锗单晶芯");
            pair("block.nucleolab.hpge_cryostat_controller", "HPGe Cryogenic Gamma Spectrometer Console", "77 K 高纯锗 HPGe 半导体 γ 谱仪主控台");
            pair("block.nucleolab.ln2_dewar_tank", "Liquid Nitrogen Cryostat Dewar Tank", "77 K 液氮低温杜瓦储罐");
            pair("block.nucleolab.hpge_detector_head", "Coaxial HPGe Cryostat Detector Head", "同轴高纯锗冷指探头");
            pair("detector.nucleolab.hpge.slot_ln2", "LN₂", "液氮");
            pair("detector.nucleolab.hpge.hv_on", "+3500 V HV Bias: ON", "+3500 V 偏压：已接通");
            pair("detector.nucleolab.hpge.hv_off", "Engage +3500 V HV Bias", "接通 +3500 V 反偏高压");
            pair("detector.nucleolab.hpge.hv_locked", "HV locked · ≤105 K", "高压联锁 · 需≤105 K");
            pair("detector.nucleolab.hpge.status.ready_77k", "HPGe · cold", "高纯锗 · 深冷就绪");
            pair("detector.nucleolab.hpge.status.cooling", "Cooling crystal", "锗晶体降温中");
            pair("detector.nucleolab.hpge.status.warm_interlock", "Start cooling", "请启用制冷");
            pair("detector.nucleolab.hpge.status.vacuum_lost", "Restore vacuum", "请恢复杜瓦真空");
            pair("detector.nucleolab.hpge.status.need_dewar", "Dewar behind console", "在主控后安装杜瓦");
            pair("detector.nucleolab.hpge.status.need_head", "Fit head atop Dewar", "在杜瓦上安装探头");
            pair("detector.nucleolab.hpge.status.cavity_blocked", "Clear sample cavity", "清空探头上方样品腔");
            pair("detector.nucleolab.hpge.status.unloaded", "Chunk asleep", "低温铅室区块休眠");
            pair("detector.nucleolab.hpge.engage_hv", "Enable +3500 V bias", "请接通 +3500 V 偏压");
            pair("detector.nucleolab.hpge.cool_first", "Cool to ≤105 K", "冷却至 105 K 或以下");
            pair("command.nucleolab.detector_park",
                    "Three-Generation Detector Park (13/13 Live) built! Explore Gas Hall (left), Scintillation Foundry (back), Semiconductor SBD/PIN/CVD Vault (back-right) and NaI vs 77 K HPGe at %s, %s, %s.",
                    "三代辐射探测器科普展厅（13/13 全实装）已建成！左翼气体厅、后厅闪烁体洁净线、右后方半导体 SBD/PIN/CVD 展区，右翼 %s，%s，%s 处直面对比 NaI 与 77 K 高纯锗 HPGe！");

            // WP-39 Semiconductor Detector Tech Branch (SBD, Si PIN, CVD Diamond & CSPA)
            pair("item.nucleolab.n_type_silicon_wafer", "n-Type Polished Silicon Wafer (SBD)", "n 型镜面抛光硅衬底晶圆 (SBD)");
            pair("item.nucleolab.high_resistivity_silicon_wafer", "High-Resistivity Intrinsic Silicon Wafer (PIN)", "高阻本征硅单晶圆 (PIN I 层)");
            pair("item.nucleolab.gold_evaporation_target", "Ultra-Pure Au/Pt Evaporation Target", "高纯金/铂真空蒸镀靶材");
            pair("item.nucleolab.sio2_passivation_film", "Thermal SiO₂ Surface Passivation Layer", "二氧化硅表面钝化膜 (SiO₂)");
            pair("item.nucleolab.dopant_implant_kit", "p⁺/n⁺ Ion-Implantation Dopant Kit", "p⁺/n⁺ 离子注入掺杂包");
            pair("item.nucleolab.methane_hydrogen_gas", "Ultra-Pure CH₄/H₂ CVD Process Gas", "高纯甲烷/氢气 CVD 气瓶 (CH₄/H₂)");
            pair("item.nucleolab.diamond_seed_substrate", "Single-Crystal Diamond Seed Substrate", "单晶金刚石籽晶片 (scCVD)");
            pair("item.nucleolab.sc_cvd_diamond_wafer", "Single-Crystal CVD Diamond Wafer (scCVD)", "单晶 CVD 金刚石晶圆 (高 CCE)");
            pair("item.nucleolab.poly_cvd_diamond_wafer", "Polycrystalline CVD Diamond Wafer (pCVD)", "多晶 CVD 金刚石晶圆 (含晶界陷阱)");
            pair("item.nucleolab.charge_sensitive_preamp", "Charge-Sensitive Preamplifier (CSPA)", "电荷灵敏前置放大器 (CSPA)");
            pair("item.nucleolab.semiconductor_detector_assembly", "Semiconductor Radiation Detector", "半导体辐射探测器芯片");
            pair("block.nucleolab.cvd_reactor_controller", "Microwave Plasma CVD Diamond Reactor", "微波等离子体 CVD 金刚石反应腔主控台");
            pair("block.nucleolab.cvd_chamber_casing", "MPCVD Quartz-Steel Reactor Casing", "MPCVD 微波反应腔不锈钢外壳");
            pair("block.nucleolab.semiconductor_fab_bench", "Semiconductor Cleanroom Lithography & Fab Bench", "半导体洁净室光刻、蒸镀与封装台");
            pair("block.nucleolab.semiconductor_test_bench", "Semiconductor Bias, I-V Leakage & CSPA Bench", "半导体反偏压、I-V 漏电流与电荷前放测试台");
            pair("detector.nucleolab.semi_named", "%s Module", "%s 探测模块");
            pair("detector.nucleolab.semi.sbd_touched", "Surface barrier contaminated by bare touch! Leakage current ruined!", "警告：裸手触碰污染金硅面垒表面，漏电流将飙升失效！");
            pair("detector.nucleolab.semi.tip_sbd", "Au Barrier: %s  ·  Surface: %s", "金面垒厚：%s  ·  表面：%s");
            pair("detector.nucleolab.semi.tip_pin", "I-Layer: %s  ·  Passivation: %s", "本征 I 层：%s  ·  钝化层：%s");
            pair("detector.nucleolab.semi.tip_diamond", "Lattice: %s  ·  Purity: %s", "晶格：%s  ·  完整度：%s");
            pair("detector.nucleolab.semi.cal_ok", "Calibrated @ -%s  ·  I=%s  ·  CCE %s", "已标定 @ -%s  ·  漏电 %s  ·  CCE %s");
            pair("detector.nucleolab.semi.cal_needed", "Uncalibrated — Wire to CSPA & Test I-V", "未标定 — 请上反偏压与 I-V 测试台");
            pair("detector.nucleolab.cvd.btn_grow", "Ignite Plasma", "启辉微波沉积");
            pair("detector.nucleolab.cvd.slot_gas", "CH₄/H₂", "反应气");
            pair("detector.nucleolab.cvd.slot_seed", "Seed", "籽晶");
            pair("detector.nucleolab.cvd.header", "2.45 GHz MPCVD Plasma", "2.45 GHz 微波等离子体沉积");
            pair("detector.nucleolab.cvd.predict_sc", "Output: Single-Crystal scCVD (>98% CCE)", "预计产出：单晶 scCVD（电荷收集 >98%）");
            pair("detector.nucleolab.cvd.predict_poly", "Output: Polycrystalline pCVD (Traps!)", "预计产出：多晶 pCVD（晶界俘获载流子！）");
            pair("detector.nucleolab.cvd.physics", "1–4% CH₄ in H₂ at 800–950 °C on a single-crystal seed grows optical-grade scCVD diamond (5.47 eV). Omitting the seed or excess CH₄ creates polycrystalline defects!", "在 800–950 °C、1–4% 甲烷/氢等离子体与单晶籽晶上可长出 5.47 eV 级单晶金刚石；缺籽晶或甲烷过量会形成多晶缺陷。");
            pair("detector.nucleolab.cvd.status.ready", "3×3×3 MPCVD Ready", "3×3×3 CVD 腔体就绪");
            pair("detector.nucleolab.cvd.status.depositing", "Plasma CVD Growing…", "微波等离子体沉积中…");
            pair("detector.nucleolab.cvd.status.casing", "Build 3×3×3 CVD Casing", "请搭建 3×3×3 MPCVD 外壳");
            pair("detector.nucleolab.cvd.status.cavity_blocked", "Keep Center Plasma Dome Air", "腔体中心格请保持中空");
            pair("detector.nucleolab.cvd.status.unloaded", "Reactor Chunk Unloaded", "反应腔区块未加载");
            pair("detector.nucleolab.cvd.status.need_gas", "Load CH₄/H₂ Gas Cylinder", "请装入甲烷/氢气混合气瓶");
            pair("detector.nucleolab.cvd.status.need_power", "Attach FE Power Buffer", "请旁接 FE 储能箱供电");
            pair("detector.nucleolab.cvd.status.output_full", "Remove Finished Diamond Wafer", "请先取出成品金刚石晶圆");
            pair("detector.nucleolab.semi.btn_fab", "Litho & Package", "光刻封装成品");
            pair("detector.nucleolab.semi.fab_slots", "Wafer | Au/Imp | SiO₂ | Guard | Cer", "晶圆 | 电极/注 | 钝化 | 保护环 | 陶瓷");
            pair("detector.nucleolab.semi.fab_header", "Cleanroom Lithography", "超净间半导体工艺");
            pair("detector.nucleolab.semi.pass_ok", "SiO₂ Passivation: Loaded", "SiO₂ 表面钝化膜：已就绪");
            pair("detector.nucleolab.semi.pass_no", "No SiO₂ Passivation (PIN Risk!)", "未放 SiO₂ 钝化膜（PIN 表面漏电！）");
            pair("detector.nucleolab.semi.hint_empty", "Load n-Si Wafer + Au Target (SBD), Hi-Rho Si + Dopant + SiO₂ (PIN), or CVD Diamond Wafer + Au Target (Diamond). Guard Ring & Ceramic Feedthrough cut leakage!", "按工艺放晶圆与电极：n-Si + 金靶=金硅面垒 SBD；高阻 Si + 掺杂 + SiO₂=硅 PIN；CVD 金刚石 + 金靶=金刚石探测器。加保护环与陶瓷馈通压低漏电！");
            pair("detector.nucleolab.semi.hint_sbd", "SBD Tier 1: Ultra-thin 30 nm Au barrier on clean n-Si + Guard Ring. Ideal for Am-241 5.49 MeV alpha. Dirty surface or 95 nm thick Au ruins performance!", "金硅面垒 SBD：超净 n 型硅蒸镀 30 nm 极薄金层 + 保护环，专测 Am-241 α 粒子。手触污染或 95 nm 过厚金膜都会劣化！");
            pair("detector.nucleolab.semi.hint_pin", "Si PIN Tier 2: High-resistivity I-layer + p⁺/n⁺ implant + SiO₂ passivation + Guard Ring. Resolves Fe-55 5.9 keV X-rays & beta cleanly!", "硅 PIN 探测器：高阻 I 层 + p⁺/n⁺ 离子注入 + SiO₂ 钝化 + 保护环，稳定测 Fe-55 5.9 keV X 射线与 β 粒子！");
            pair("detector.nucleolab.semi.hint_diamond", "CVD Diamond Tier 3: Wide 5.47 eV bandgap + Au/Pt contacts + Guard Ring. Needs zero cryogenics and survives 450 K & intense accelerator beams!", "CVD 金刚石探测器：5.47 eV 宽禁带 + 金/铂电极 + 保护环，免低温且耐受 450 K 高温与强束流辐照！");
            pair("detector.nucleolab.semi.slot_chip", "Chip", "芯片");
            pair("detector.nucleolab.semi.insert_chip", "Insert SBD, Si PIN, or CVD Diamond in slot 1, plus Am-241 / Fe-55 source in slot 2.", "槽1放半导体芯片（SBD/PIN/金刚石），槽2放 Am-241 或 Fe-55 标准源。");
            pair("detector.nucleolab.semi.no_plot", "Insert Chip to Sweep I-V Curve", "装入芯片扫描 I-V 漏电流曲线");
            pair("detector.nucleolab.semi.amp.cspa", "Frontend: Charge Preamp (CSPA) ↻", "读出：电荷灵敏前放 (CSPA) ↻");
            pair("detector.nucleolab.semi.amp.dc_electrometer", "Frontend: DC Electrometer (Wrong!) ↻", "读出：直流静电计 (错配!) ↻");
            pair("detector.nucleolab.semi.amp.raw_counter", "Frontend: Raw Counter (No Preamp!) ↻", "读出：直接计数器 (无前放!) ↻");
            pair("detector.nucleolab.semi.env.room_295k", "Env: Lab Room 295 K ↻", "环境：常规室温 295 K ↻");
            pair("detector.nucleolab.semi.env.high_temp_450k", "Env: High Temp 450 K! ↻", "环境：450 K 高温考验！↻");
            pair("detector.nucleolab.semi.env.high_fluence_beam", "Env: 120× Accel. Beam! ↻", "环境：120× 强束流辐照！↻");
            pair("detector.nucleolab.semi.fault.ready", "I-V Leakage, CCE & CSPA PASS", "漏电流、电荷收集与前放全部合格");
            pair("detector.nucleolab.semi.fault.surface_contaminated", "Fault: SBD Surface Contaminated!", "故障：金硅面垒表面污染致漏电飙升！");
            pair("detector.nucleolab.semi.fault.gold_barrier_too_thick", "Fault: Au Barrier Too Thick (>65 nm)!", "故障：蒸镀金膜过厚挡住 α 粒子！");
            pair("detector.nucleolab.semi.fault.passivation_damaged", "Fault: SiO₂ Passivation Missing/Damaged!", "故障：缺 SiO₂ 钝化层致表面漏电超标！");
            pair("detector.nucleolab.semi.fault.low_resistivity_i_layer", "Fault: Low-Resistivity I-Layer!", "故障：本征硅阻值过低无法充分耗尽！");
            pair("detector.nucleolab.semi.fault.cvd_crystal_defects", "Fault: Polycrystalline CVD Traps (Low CCE)!", "故障：多晶 CVD 缺陷俘获电荷，CCE 骤降！");
            pair("detector.nucleolab.semi.fault.missing_guard_ring", "Fault: Guard Ring Missing / Floating!", "故障：缺保护环或悬空致表面漏电！");
            pair("detector.nucleolab.semi.fault.insulation_creepage", "Fault: Missing Ceramic HV Feedthrough!", "故障：缺陶瓷绝缘馈通导致高压爬电！");
            pair("detector.nucleolab.semi.fault.seal_leak", "Fault: Hermetic Seal Leak Check Failed!", "故障：封装气密检漏未通过！");
            pair("detector.nucleolab.semi.fault.wrong_preamp", "Fault: Needs Charge-Sensitive Preamp (CSPA)!", "故障：半导体脉冲须接电荷灵敏前放 (CSPA)！");
            pair("detector.nucleolab.semi.fault.ungrounded_shield", "Fault: Shield Floating — EMI Noise!", "故障：金属屏蔽壳未接地引入噪声！");
            pair("detector.nucleolab.semi.fault.bias_too_low", "Fault: Reverse Bias Too Low (Undepleted)!", "故障：反偏压偏低，耗尽区未展开！");
            pair("detector.nucleolab.semi.fault.bias_breakdown", "FAULT: Reverse Avalanche Breakdown!", "严重故障：反偏压超限引发雪崩击穿！");
            pair("detector.nucleolab.semi.fault.thermal_leakage_collapse", "FAULT: Si Thermal Leakage Collapse @ 450 K!", "热崩盘：1.12 eV 硅在 450 K 热漏电失效！");
            pair("detector.nucleolab.semi.fault.radiation_damage", "FAULT: Si Lattice Radiation Damage in Beam!", "辐照损伤：硅芯片在强束流中晶格受损！");
            pair("detector.nucleolab.semi.fault.source_out_of_domain", "Mismatch: Source Unsuitable for This Chip!", "不匹配：该核素射线超出此探测器灵敏区间！");

            // WP-42 Neutron Detectors, Bonner Spheres, NIM Electronics & I&C Cable
            pair("item.nucleolab.he3_neutron_tube", "High-Pressure ³He Neutron Proportional Tube", "高压氦-3 热中子正比计数管 (³He)");
            pair("item.nucleolab.bf3_neutron_tube", "BF₃ Boron-Trifluoride Neutron Tube", "三氟化硼中子正比管 (BF₃)");
            pair("item.nucleolab.fission_chamber_probe", "U-235 Lined Fission Ionization Chamber", "涂铀-235 裂变电离室探头");
            pair("item.nucleolab.clyc_psd_probe", "CLYC Dual-Mode Neutron/γ PSD Scintillator", "CLYC 中子/γ 双模脉冲甄别闪烁体");
            pair("item.nucleolab.gold_activation_foil", "Au-197 Gold Neutron Activation Foil", "金-197 中子活化探测箔");
            pair("item.nucleolab.bonner_sphere_pe", "Polyethylene Bonner Moderator Sphere Kit", "聚乙烯邦纳球慢化体套件 (2–12\")");
            pair("item.nucleolab.nim_hv_module", "NIM Programmable HV Supply Module", "NIM 程控高压电源与过流跳闸模块");
            pair("item.nucleolab.nim_shaping_amp_module", "NIM Shaping Main Amplifier Module", "NIM 可调成形主放大器模块");
            pair("item.nucleolab.nim_coincidence_module", "NIM Coincidence & Cosmic Veto Module", "NIM 符合成像与反符合否决模块");
            pair("item.nucleolab.ic_signal_cable", "Shielded Nuclear I&C Signal Cable", "核仪控屏蔽信号与联锁绑定线");
            pair("block.nucleolab.neutron_detector_bench", "Neutron Spectroscopy, Bonner & PSD Bench", "中子能谱、邦纳球慢化与活化测量台");
            pair("block.nucleolab.nim_electronics_crate", "Modular NIM Nuclear Electronics Crate", "NIM 模块化核电子学标准机箱");
            pair("ic.nucleolab.cable.empty", "Right-click a Reactor, Fusion Facility, or Sensor first!", "请先右键反应堆、聚变装置、加速器或监测探头记录坐标！");
            pair("ic.nucleolab.cable.recorded", "Recorded %s link at (%s, %s, %s). Right-click an I&C cabinet to bind.", "已记录 %s 节点 (%s, %s, %s)，请右键仪控机柜或主控屏绑定。");
            pair("ic.nucleolab.cable.bound", "Bound I&C signal channel to (%s, %s, %s).", "已成功接入 (%s, %s, %s) 核仪控信号链路。");
            pair("ic.nucleolab.cable.too_far", "Target (%s, %s, %s) is beyond 48-block shielded cable reach!", "目标 (%s, %s, %s) 超出 48 格屏蔽信号线最大距离！");
            pair("ic.nucleolab.cable.tip_empty", "Unbound — Right-click Reactor/Fusion/Sensor, then I&C Cabinet", "未绑定 — 先右键核装置/探头，再右键仪控机柜或主控大屏");
            pair("ic.nucleolab.cable.tip_linked", "Linked: %s @ (%s, %s, %s)", "已记录：%s @ (%s, %s, %s)");
            pair("ic.nucleolab.neutron.btn_log", "Measure / Extract Au-198", "记录中子数据 / 取出 Au-198");
            pair("ic.nucleolab.neutron.slot_det", "Det", "探头");
            pair("ic.nucleolab.neutron.slot_pe", "PE", "邦纳");
            pair("ic.nucleolab.neutron.insert", "Insert He-3, BF₃, Fission Chamber, CLYC, or Au-197 Foil + optional Bonner PE Sphere.", "槽1放中子探测器或金箔，槽2可放聚乙烯邦纳球，测试中子慢化、γ抑制、PSD 或金箔活化！");
            pair("ic.nucleolab.neutron.no_det", "Insert Neutron Detector", "请装入中子探测器或金活化箔");
            pair("nucleolab.scale.offline", "Plant offline at %s %s %s", "机组离线，检查 %s %s %s");
            pair("nucleolab.ref.off", "Hall offline", "中子大厅未就绪");
            pair("nucleolab.ref.fast", "Hall · fast flux", "中子大厅 · 快中子");
            pair("nucleolab.ref.thermal", "Hall · thermal", "中子大厅 · 热中子");
            pair("nucleolab.ref.help", "Run the hall calibration first. Check the detector, cone or Cd cover and reset after repairs.", "请先到侧翼中子大厅运行标定。检查探头和影锥或镉片，修复后复位重测。");
            pair("nucleolab.cycle.river","Once-through","直流水冷");
            pair("nucleolab.cycle.heat", "Heat rejection only", "仅排热 · 无汽轮机");
            pair("nucleolab.cycle.pwr_plant", "Indirect steam · wet tower", "压水双回路 · 蒸汽轮机 · 湿塔");
            pair("nucleolab.cycle.scwr_plant", "Once-through · dry cooling", "超临界直流 · 汽轮机 · 空冷排");
            pair("nucleolab.cycle.bwr_plant", "Direct steam · intake", "直接蒸汽 · 汽轮机 · 岸边取水");
            pair("nucleolab.cycle.msr_plant", "Salt loop · air radiator", "盐中间回路 · 风冷散热器");
            pair("nucleolab.cycle.sfr_plant", "Na / Na / steam · wet tower", "钠中间回路 · 蒸汽轮机 · 湿塔");
            pair("nucleolab.cycle.phwr_plant", "Heavy water / steam · shore", "重水传热 · 蒸汽轮机 · 岸冷");
            pair("nucleolab.cycle.vhtr_plant", "Twin He / steam · fans", "双氦气模块 · 蒸汽轮机 · 风机塔");
            pair("nucleolab.cycle.rbmk_plant", "Direct steam · pond", "直接蒸汽 · 汽轮机 · 冷却池");
            pair("nucleolab.cycle.lfr_plant", "Lead / steam · fans", "铅系冷却剂 · 蒸汽轮机 · 风机塔");
            pair("nucleolab.cycle.gfr_plant", "He / gas turbine · dry", "氦气中间换热 · 气体透平 · 干冷");
            pair("nucleolab.cycle.naval_reactor", "Marine steam · seawater", "船用蒸汽轮机 · 海水冷凝");
            pair("nucleolab.cycle.magnox_plant", "CO₂ / steam · wet tower", "二氧化碳换热 · 蒸汽轮机 · 湿塔");
            pair("nucleolab.cycle.smr_plant", "Integral steam · fans", "内置蒸汽发生器 · 风机塔");
            pair("nucleolab.cycle.production_reactor", "Water cooling · river", "水冷排热 · 河水取排水");
            pair("ic.nucleolab.neutron.field_0", "Field: Live World Radiation ↻", "中子场：实测周围真实辐射场 ↻");
            pair("ic.nucleolab.neutron.field_1", "Field: Thermal (0.025 eV) ↻", "中子场：热中子参考场 (0.025 eV) ↻");
            pair("ic.nucleolab.neutron.field_2", "Field: Fission (2.0 MeV) ↻", "中子场：裂变快中子场 (2.0 MeV) ↻");
            pair("ic.nucleolab.neutron.field_3", "Field: D-T Fusion (14.1 MeV) ↻", "中子场：氘氚聚变场 (14.1 MeV) ↻");
            pair("ic.nucleolab.neutron.field_4", "Field: 25k µSv/h Core γ+n! ↻", "中子场：25k µSv/h 堆芯强γ+n! ↻");
            pair("ic.nucleolab.neutron.status.ready", "Neutron Measurement Valid", "中子探测读数合格有效");
            pair("ic.nucleolab.neutron.status.no_neutron_field", "No Neutron Flux Detected", "未检测到有效中子通量");
            pair("ic.nucleolab.neutron.status.needs_bonner_moderator", "Fast Neutrons! Add 5–12\" Bonner PE!", "快中子盲区！请装 5–12\" 聚乙烯邦纳球！");
            pair("ic.nucleolab.neutron.status.gamma_pileup_use_fission_chamber", "γ Saturated! Use U-235 Fission Chamber!", "强 γ 饱和！请改用裂变电离室！");
            pair("ic.nucleolab.neutron.status.psd_gamma_overlap", "PSD Overlap — Extreme γ Pile-up!", "γ 堆积过强导致 PSD 峰重叠！");
            pair("ic.nucleolab.neutron.status.activated_count_in_hpge", "Au-198 Ready! Click Extract -> HPGe", "金箔已活化！点击取出 Au-198 入 HPGe 计数");
            pair("ic.nucleolab.neutron.status.irradiate_in_neutron_field", "Place Foil in Active Neutron Field", "请将金箔置于运行中子场内辐照");
            pair("ic.nucleolab.nim.slots", "HV | Amp | Coinc | Det1 | Det2", "高压 | 主放 | 符合 | 探头1 | 探头2");
            pair("ic.nucleolab.nim.mode.shaping_single", "Mode: Shaping Amplifier ↻", "模式：成形主放大器 (τ 优化) ↻");
            pair("ic.nucleolab.nim.mode.pet_coincidence", "Mode: PET 511 keV Coinc. ↻", "模式：PET 511 keV 双光子符合 ↻");
            pair("ic.nucleolab.nim.mode.cosmic_veto", "Mode: Cosmic Muon Veto ↻", "模式：宇宙线反符合否决 ↻");
            pair("ic.nucleolab.nim.status.need_hv_module", "Install NIM HV Supply (Slot 1)", "请在槽1插入 NIM 高压电源模块");
            pair("ic.nucleolab.nim.status.hv_overcurrent_trip", "HV OVERCURRENT TRIP! Lower HV!", "高压过流跳闸保护！请调低高压！");
            pair("ic.nucleolab.nim.status.need_shaping_amp", "Install Shaping Amplifier (Slot 2)", "请在槽2插入成形主放大器模块");
            pair("ic.nucleolab.nim.status.shaping_optimal", "Optimal τ: Low Noise & Low Pile-Up!", "成形时间 τ 最优：低噪声且低堆积！");
            pair("ic.nucleolab.nim.status.high_pileup_reduce_tau", "High Pile-Up (>25%)! Reduce τ!", "高计数脉冲堆积 (>25%)！请减小 τ！");
            pair("ic.nucleolab.nim.status.high_noise_adjust_tau", "High Electronic Noise! Tune τ ~2–4 µs", "电子噪声偏高！请调 τ 至 2–4 µs");
            pair("ic.nucleolab.nim.status.need_coincidence_module", "Install Coincidence Module (Slot 3)", "请在槽3插入符合/反符合模块");
            pair("ic.nucleolab.nim.status.pet_needs_two_gamma_detectors", "PET Needs 2 Opposing γ Probes (LYSO)", "PET 符合需两台对置 γ 探头（推荐 LYSO）");
            pair("ic.nucleolab.nim.status.pet_needs_f18_or_na22", "Load F-18 or Na-22 Positron Source!", "请装入 F-18 或 Na-22 正电子源！");
            pair("ic.nucleolab.nim.status.pet_coincidence_locked", "PET 511 keV True Coincidence LOCKED!", "511 keV 背靠背正电子符合锁定！");
            pair("ic.nucleolab.nim.status.pet_window_too_wide_or_slow", "High Randoms! Use Fast LYSO + 4 ns Win", "偶然符合偏高！请换快衰减 LYSO 与窄窗");
            pair("ic.nucleolab.nim.status.veto_needs_plastic_and_gamma", "Veto Needs HPGe/NaI + Plastic Paddle", "反符合需主 γ 谱仪 + 顶盖塑料闪烁体");
            pair("ic.nucleolab.nim.status.cosmic_veto_active", "Cosmic Muon Veto Active (>85%↓ BG)!", "宇宙线主动反符合生效（本底压降 >85%！）");
            pair("ic.nucleolab.nim.status.veto_window_too_narrow", "Widen Veto Gate (>= 20 ns)!", "请加宽反符合门宽（≥ 20 ns）！");

            // WP-43 Safety-Grade Nuclear I&C Modules & Live Facility Coupling
            pair("block.nucleolab.rps_voting_cabinet", "RPS 2-out-of-3 Safety Voting Cabinet", "反应堆保护系统 RPS 三取二表决机柜");
            pair("block.nucleolab.auto_crdm_controller", "Auto-CRDM PID & Ex-Core NIS Controller", "核测 NIS 与控制棒 PID 自动功率控制器");
            pair("block.nucleolab.area_radiation_monitor", "Area Radiation Monitor (ARM) Beacon", "区域辐射在线监测与声光报警站 (ARM)");
            pair("block.nucleolab.control_room_console", "Main Control Room SCADA Console", "核电站主控室集成仪控大屏 (SCADA)");
            pair("ic.nucleolab.rps.fault3", "Fault Ch3", "模拟Ch3故障");
            pair("ic.nucleolab.rps.clear", "Re-Arm", "复位重武装");
            pair("ic.nucleolab.rps.scan", "Auto-Link", "搜寻核设施");
            pair("ic.nucleolab.rps.unlinked", "Unlinked — Use I&C Cable or Auto-Link", "未绑定核装置 — 用仪控线或搜寻按钮绑定");
            pair("ic.nucleolab.rps.state.normal", "3/3 Normal — Protection Armed", "3/3 通道正常 — 保护系统待命");
            pair("ic.nucleolab.rps.state.alarm", "1/3 Single Trip — ALARM Only (No SCRAM!)", "1/3 单通道触发 — 仅报警，绝不误停堆！");
            pair("ic.nucleolab.rps.state.scram", "2/3 VOTED — HARDWIRED SCRAM SENT!", "2/3 表决成立 — 已下发硬接线紧急停堆！");
            pair("ic.nucleolab.rps.hint", "Mount 3 detectors. 1-of-3 avoids spurious trips; 2-of-3 SCRAMs live reactors even if Ch3 fails!", "装入3支探测器：1/3仅告警防误停，2/3哪怕第3通道故障也立即触发实机停堆！");
            pair("ic.nucleolab.rps.panel_title", "Safety-Grade 2-of-3 Voting Bus", "核安全级三取二逻辑表决母线");
            pair("ic.nucleolab.pid.btn_on", "Auto-CRDM PID: ACTIVE", "控制棒 PID 自动稳功率：运行中");
            pair("ic.nucleolab.pid.btn_off", "Auto-CRDM PID: MANUAL", "控制棒 PID 自动稳功率：手动待机");
            pair("ic.nucleolab.pid.slot_nis", "Ex-Core NIS Probe", "堆外核测探头");
            pair("ic.nucleolab.pid.unlinked", "Unlinked — Bind to Modular Reactor", "未绑定 — 请用仪控线连接大型反应堆");
            pair("ic.nucleolab.pid.need_det", "Mount Ex-Core He-3 / Fission / Ion Probe", "请装入堆外中子/电离室核测探头");
            pair("ic.nucleolab.pid.tracking", "Closed-Loop PID Tracking Power + RWP", "闭环 PID 正在平滑微调控制棒（含 RWP 限速）");
            pair("ic.nucleolab.pid.standby", "NIS Monitoring — Toggle PID to Engage", "核测在线监测中 — 开启 PID 接管控制棒");
            pair("ic.nucleolab.pid.hint", "Tracks 10 decades (Source->Interm.->Power) and steers live CRDM rods with Rod Withdrawal Prohibit.", "覆盖10量级堆外核测（源/中间/功率量程），带提棒禁止 RWP 闭环驱动实机控制棒。");
            pair("ic.nucleolab.arm.mode_live", "Field: Live World Radiation ↻", "模式：实测周围真实三维辐射场 ↻");
            pair("ic.nucleolab.arm.mode_harsh", "Field: Harsh Beam Stress (260 µSv/h) ↻", "模式：260 µSv/h 强辐照束流耐受测试 ↻");
            pair("ic.nucleolab.arm.slot_probe", "Field Sensor", "现场监测探头");
            pair("ic.nucleolab.arm.no_probe", "Mount Sensor (Test CVD Diamond vs Si!)", "装入探头（对比金刚石与硅芯片抗辐照！）");
            pair("ic.nucleolab.arm.probe_ok", "Probe active", "现场探头已接入");
            pair("ic.nucleolab.arm.probe_damaged", "Probe overloaded", "现场探头超限");
            pair("ic.nucleolab.arm.hint", "Emits live 0–15 Redstone alarm when dose exceeds threshold. CVD Diamond & Fission Chamber survive harsh beams!", "超阈自动输出 0–15 级红石报警！对比测试 CVD 金刚石/裂变室耐辐照，而硅芯片受损。");
            pair("ic.nucleolab.scada.btn_scram", "REMOTE HARDWIRED SCRAM", "主控室远程紧急停堆 SCRAM");
            pair("ic.nucleolab.scada.btn_wire", "Auto-Wire", "一键组网");
            pair("ic.nucleolab.scada.btn_log", "Export SCADA Report Card", "导出主控室 SCADA 运行日志卡");
            pair("ic.nucleolab.scada.no_facility", "No Facility — Use I&C Cable or Auto-Wire", "未接入核设施 — 用仪控线或一键组网");
            pair("ic.nucleolab.scada.wall_title", "Main Control Room SCADA Wall", "主控室综合 SCADA 监控大屏");
            pair("command.nucleolab.ic_campus",
                    "Integrated Nuclear Control Room & Diagnostics Campus built! Live PWR wired to Main Control Room SCADA / RPS 2-of-3 / Auto-CRDM PID / ARMs (center), Neutron + 77 K HPGe Au-198 Bay (left), and 3-Bench NIM Lab (right) at %s, %s, %s.",
                    "核电主控室与综合核测仪控园区已建成！后中运行中 7×11×7 压水堆直连主控室 SCADA / RPS 三取二 / Auto-CRDM PID 与双 ARM 报警站，左翼中子邦纳球+金箔活化+77 K HPGe，右翼三台 NIM 核电子学机箱，主控台位于 %s，%s，%s！");

            // WP-47 Upstream Semiconductor Purification, Optoelectronics & Precision Metrology
            pair("item.nucleolab.raw_ge_6n_ingot", "Industrial 6N Germanium Bar", "工业 6N 粗锗锭原料");
            pair("item.nucleolab.hpge_12n_ingot", "Zone-Refined 12N HPGe Ingot", "区域熔炼 12N 高纯锗锭");
            pair("item.nucleolab.polysilicon_rod", "Electronic-Grade Polysilicon Rod", "电子级多晶硅棒原料");
            pair("item.nucleolab.dynode_chain_assembly", "10-Stage PMT Dynode Chain", "十级光电倍增管打拿极链");
            pair("item.nucleolab.spad_microcell_wafer", "SPAD Microcell Lithography Wafer", "SiPM 微元雪崩阵列晶圆");
            pair("block.nucleolab.zone_refining_furnace", "12N Ge Zone Refining & CZ/FZ Silicon Furnace", "12N 锗区域熔炼与 CZ/FZ 硅单晶炉");
            pair("block.nucleolab.optoelectronics_fab_bench", "Vacuum PMT & SPAD SiPM Fabrication Bench", "真空光电倍增管与 SiPM 光电器件产线台");
            pair("block.nucleolab.metrology_characterization_bench", "C-V Depletion, 4-Point & He-Leak Metrology Bench", "C-V 耗尽曲线、四探针与氦质谱检漏台");
            pair("adv.nucleolab.zone.mode_0", "Mode: 12N Ge Zone Refining ↻", "模式：12N 高纯锗区域熔炼 ↻");
            pair("adv.nucleolab.zone.mode_1", "Mode: CZ Quartz-Crucible Si ↻", "模式：直拉法 CZ 硅 (SBD 级) ↻");
            pair("adv.nucleolab.zone.mode_2", "Mode: Crucible-Free FZ Si ↻", "模式：无坩埚浮区 FZ 高阻硅 ↻");
            pair("adv.nucleolab.zone.btn_run", "Refine / Pull Crystal", "启动区熔 / 拉晶");
            pair("adv.nucleolab.zone.slot_in", "Feed", "原料");
            pair("adv.nucleolab.zone.status.zone_need_more_passes", "Need >= 8 RF Sweeps for 12N!", "需 ≥8 次高频扫熔才能达 12N！");
            pair("adv.nucleolab.zone.status.zone_crop_impure_tail", "Crop Impure Segregated Tail!", "请开启切除锭尾富集杂质段！");
            pair("adv.nucleolab.zone.status.zone_12n_hpge_ready", "12N HPGe Purity Achieved!", "已达 12N（≤10¹⁰）高纯锗级！");
            pair("adv.nucleolab.zone.hint_ge", "RF induction sweeps push impurities to the ingot tail (Pfann segregation). >=8 passes + tail crop yields 12N HPGe!", "高频感应圈反复扫熔把杂质赶向锭尾；≥8 遍扫熔并切尾即可将 6N 粗锗提纯至 12N HPGe 级！");
            pair("adv.nucleolab.zone.hint_cz", "Quartz crucible adds ~10¹⁸ cm⁻³ oxygen, limiting CZ silicon to ~15 Ω·cm (suitable for SBD, too conductive for PIN).", "直拉法石英坩埚引入氧杂质，将硅阻值限制在 ~15 Ω·cm（可做面垒 SBD，但 PIN 难以全耗尽）。");
            pair("adv.nucleolab.zone.hint_fz", "Crucible-free Float-Zone melting eliminates oxygen, yielding ~12,000 Ω·cm intrinsic silicon for PIN & SDD!", "无坩埚浮区法（FZ）杜绝石英氧污染，产出 ~12,000 Ω·cm 高阻本征硅用于 PIN 与 SDD！");
            pair("adv.nucleolab.opto.mode_pmt", "Line: Vacuum 10-Stage PMT ↻", "产线：真空 10 级打拿极 PMT ↻");
            pair("adv.nucleolab.opto.mode_sipm", "Line: SPAD Array SiPM ↻", "产线：SPAD 微元光刻 SiPM ↻");
            pair("adv.nucleolab.opto.btn_fab", "Fabricate", "制造器件");
            pair("adv.nucleolab.opto.status.pmt_1e6_gain_ready", "UHV Sealed · Gain > 10⁶ OK", "超高真空封接 · 增益 >10⁶ 合格");
            pair("adv.nucleolab.opto.status.pmt_cathode_poisoned_leak", "FAIL: Air Leak Poisoned Cathode!", "失败：漏气致碱金属阴极中毒！");
            pair("adv.nucleolab.opto.status.pmt_need_uhv_exhaust", "Engage UHV Exhaust First!", "请先开启超高真空排气！");
            pair("adv.nucleolab.opto.status.pmt_low_dynode_gain", "Need >= 10 Dynode Stages!", "请装足 ≥10 级打拿极倍增链！");
            pair("adv.nucleolab.opto.hint_pmt", "Load Dynode Chain + Glass Bottle. Air leak instantly poisons the bialkali photocathode!", "放入打拿极链与玻璃瓶。超高真空封接稍有漏气，双碱光电阴极即刻氧化中毒！");
            pair("adv.nucleolab.opto.hint_sipm", "Load SPAD Wafer. Raising overvoltage boosts PDE, but >4.5 V spikes optical crosstalk & heat doubles DCR every +8 °C!", "放入 SPAD 晶圆：提高过偏压提升 PDE，但 >4.5 V 光学串扰飙升且温度每升 8 °C 暗计数率翻倍！");
            pair("adv.nucleolab.qa.mode_0", "C–V sweep ↻", "C–V 耗尽曲线 ↻");
            pair("adv.nucleolab.qa.mode_1", "Four-point ρ ↻", "四探针电阻率 ↻");
            pair("adv.nucleolab.qa.mode_2", "Helium leak ↻", "氦质谱检漏 ↻");
            pair("adv.nucleolab.qa.btn_export", "Run QA & Export Card", "质检并导出 QA 数据卡");
            pair("adv.nucleolab.qa.insert", "Insert Silicon Wafer (CZ vs FZ), 12N Ge Ingot, or Vacuum Seal/PMT/Gas Tube to characterize.", "放入硅片（对比 CZ 与 FZ）、12N 锗锭或真空封接管件进行 C-V、四探针或氦质谱检漏！");
            pair("adv.nucleolab.qa.hint_cv", "1/C² rises linearly with reverse bias until full depletion knee V_fd, then flattens cleanly!", "1/C² 随反偏压线性上升，到达全耗尽电压拐点 V_fd 后立即拉平进入饱和平台！");

            // WP-48 Modern Spectrometers (CZT, LaBr3, SDD), Wearable TLD/OSL Dosimetry & 2D MWPC/GEM Trackers
            pair("item.nucleolab.czt_detector_probe", "CdZnTe (CZT) Room-Temp Spectrometer Probe", "常温碲锌镉 γ 能谱探头 (CZT)");
            pair("item.nucleolab.labr3_detector_probe", "LaBr₃(Ce) Ultra-Fast Scintillator Probe", "溴化镧高分辨快闪探头 LaBr₃(Ce)");
            pair("item.nucleolab.sdd_xrf_probe", "Silicon Drift Detector (SDD) XRF Probe", "硅漂移 XRF 元素分析探头 (SDD)");
            pair("item.nucleolab.tld_badge", "Wearable TLD-100 Personal Dosimeter (LiF:Mg,Ti)", "可佩戴热释光个人剂量工牌 (TLD-100)");
            pair("item.nucleolab.osl_badge", "Wearable OSL Personal Dosimeter (Al₂O₃:C)", "可佩戴光释光个人剂量工牌 (OSL)");
            pair("item.nucleolab.mwpc_wire_plane", "MWPC Multi-Wire Proportional Plane (20 µm)", "多丝正比室丝网平面 (MWPC)");
            pair("item.nucleolab.gem_triple_foil", "Triple-GEM 70 µm Micro-Hole Foil Stack", "三层 70 µm 微孔倍增膜组件 (Triple-GEM)");
            pair("block.nucleolab.modern_spectrometer_bench", "Modern High-Res Spectrometer & XRF Bench", "现代常温高分辨谱仪与 SDD XRF 测量台");
            pair("block.nucleolab.dosimetry_reader_oven", "TLD/OSL Glow-Curve Reader & Annealing Oven", "TLD/OSL 剂量读出仪与高温退火清零炉");
            pair("block.nucleolab.beam_profiler_2d", "2D Accelerator Beam Profiler (MWPC / GEM)", "二维束流剖面成像仪 (MWPC / Triple-GEM)");
            pair("adv.nucleolab.badge.fresh", "Annealed Ready (Reuse Cycle %s) — Carry Near Radiation", "已退火清零（循环 %s 次）— 佩戴巡检核设施以累积剂量");
            pair("adv.nucleolab.badge.exposed", "EXPOSED — Insert into TLD/OSL Reader for Glow Curve!", "已受照累积 — 请放入 TLD/OSL 读出仪读取曲线！");
            pair("adv.nucleolab.badge.residual", "Warning: Residual Trap Bias (%s) — Anneal @ 350 °C!", "警告：退火不全残留本底 (%s) — 请 350 °C 退火！");
            pair("adv.nucleolab.badge.ruined", "RUINED: Overheated (>420 °C) Luminescence Destroyed!", "已报废：退火超温 (>420 °C) 烧毁发光中心！");
            pair("adv.nucleolab.mspec.btn_acq", "Acquire Spectrum & Export", "采集高分辨谱并导出报告");
            pair("adv.nucleolab.mspec.insert", "Insert CZT, LaBr₃(Ce), or SDD in Slot 1, and a γ Source or Iron/Copper/Gold/Lead metal target in Slot 2.", "槽1放 CZT、溴化镧或 SDD 探头，槽2放放射源或铁/铜/金/铅金属靶测 XRF 特征荧光！");
            pair("adv.nucleolab.mspec.status.czt_room_temp_1_4pct_ok", "Room-Temp Frisch CZT 1.45% FWHM OK!", "常温 Frisch 栅 CZT 达 1.45% FWHM！");
            pair("adv.nucleolab.mspec.status.czt_planar_hole_tailing_use_frisch", "Planar Hole-Tailing! Switch to Frisch Grid!", "平面电极空穴拖尾严重！请切换 Frisch 栅！");
            pair("adv.nucleolab.mspec.status.czt_te_inclusions_anneal_needed", "THM Te Inclusions! Enable Annealing!", "存在碲夹杂陷阱！请开启 THM 退火消除！");
            pair("adv.nucleolab.mspec.status.czt_bias_too_low", "Bias Too Low — Raise >= 400 V", "偏压偏低 — 请升至 ≥400 V");
            pair("adv.nucleolab.mspec.status.insert_gamma_source", "Insert Gamma Source (Cs-137/Co-60)", "请装入 γ 放射源（如 Cs-137 / Co-60）");
            pair("adv.nucleolab.mspec.status.labr3_2_8pct_16ns_optimal", "LaBr₃(Ce) 2.8% / 16 ns Optimal!", "溴化镧 2.8% FWHM / 16 ns 极佳！");
            pair("adv.nucleolab.mspec.status.labr3_la138_self_background_detected", "Intrinsic La-138 Self-BG (789/1436 keV)!", "检出天然 La-138 晶体自本底双峰！");
            pair("adv.nucleolab.mspec.status.labr3_unsealed_rapid_deliquescence", "WARNING: Unsealed LaBr₃ Ruining Rapidly!", "警告：未气密封装，溴化镧极速潮解！");
            pair("adv.nucleolab.mspec.status.labr3_hyper_hygroscopic_ruined", "RUINED: LaBr₃ Deliquesced & Destroyed!", "已报废：溴化镧吸潮完全损坏！");
            pair("adv.nucleolab.mspec.status.sdd_125ev_xrf_resolved", "SDD 125 eV XRF Element Resolved!", "SDD -30 °C 125 eV 精准解析 XRF 元素！");
            pair("adv.nucleolab.mspec.status.sdd_peltier_off_warm_noise", "Peltier OFF (+22 °C) — High Noise!", "帕尔贴未制冷（+22 °C）噪声严重恶化！");
            pair("adv.nucleolab.mspec.status.sdd_drift_ring_fault", "FAULT: Drift-Ring Divider Broken!", "故障：同心漂移环分压梯失效！");
            pair("adv.nucleolab.mspec.status.sdd_insert_xrf_target", "Insert Fe/Cu/Au/Pb Ingot or Fe-55", "请放入铁/铜/金/铅金属或 Fe-55 测 XRF");
            pair("adv.nucleolab.dos.btn_read", "Read Glow / OSL Curve", "读取辉光 / 光释光曲线");
            pair("adv.nucleolab.dos.btn_anneal", "Run Thermal Anneal Oven", "启动退火炉清零复用");
            pair("adv.nucleolab.dos.insert", "Carry TLD/OSL Badge near radiation sources, then read out here & anneal at 350 °C for reuse!", "随身佩戴 TLD/OSL 工牌巡检核设施，再放此读取辉光/激光曲线并 350 °C 退火清零！");
            pair("adv.nucleolab.dos.hint", "260–420 °C zeroes traps cleanly; <260 °C leaves residual bias; >420 °C burns centers!", "260–420 °C 彻底清零；<260 °C 留虚假残余本底；>420 °C 永久烧毁发光中心！");
            pair("adv.nucleolab.dos.status.dosimeter_readout_valid", "Personal Dose Readout Valid!", "个人累积剂量曲线读出合格！");
            pair("adv.nucleolab.dos.status.dosimeter_zero_background", "Zero Dose — Carry Badge Near Radiation!", "读数为零 — 请佩戴工牌靠近辐射源巡检！");
            pair("adv.nucleolab.dos.status.dosimeter_incomplete_anneal_bias", "BIAS: Incomplete Anneal Residual Traps!", "读数偏差：退火不全残留深陷阱虚假本底！");
            pair("adv.nucleolab.dos.status.dosimeter_overheated_ruined", "RUINED: Luminescence Centers Destroyed!", "已报废：过热退火永久烧毁发光中心！");
            pair("adv.nucleolab.beam.btn_acq", "Lock 2D Beam Profile", "锁定并导出二维束流剖面");
            pair("adv.nucleolab.beam.insert", "Insert MWPC Wire Plane or Triple-GEM Foil. Bind to a Cyclotron or test MHz beam rates!", "槽1放多丝室 MWPC 或三层 GEM 膜，对比丝张力短路、MHz 高计数饱和与微孔打火！");
            pair("adv.nucleolab.beam.hint", "MWPC saturates >350 kHz & shorts on sag; Triple-GEM runs MHz @ 70 µm (spark >450 V)!", "MWPC 超 350 kHz 空间电荷饱和且怕丝松短路；Triple-GEM 抗 MHz 高通量（单层 >450 V 打火）！");
            pair("adv.nucleolab.beam.status.gem_70um_2d_profile_locked", "Triple-GEM 70 µm MHz Profile LOCKED!", "Triple-GEM 70 µm 高通量二维束斑锁定！");
            pair("adv.nucleolab.beam.status.mwpc_2d_profile_locked", "MWPC 2D Beam Profile LOCKED!", "MWPC 多丝室二维束流剖面锁定！");
            pair("adv.nucleolab.beam.status.mwpc_wire_tension_short", "FAULT: Uneven Wire Tension Short!", "故障：多丝张力不均引发丝间高压短路！");
            pair("adv.nucleolab.beam.status.mwpc_anode_arc_discharge", "FAULT: MWPC Anode HV Arc!", "故障：阳极高压过高引发电弧放电！");
            pair("adv.nucleolab.beam.status.gem_microhole_spark_burn", "FAULT: GEM >450 V Micro-Hole Spark!", "故障：GEM 单层超 450 V 引发微孔打火！");
            pair("adv.nucleolab.beam.status.mwpc_space_charge_use_gem", "MWPC Space-Charge Saturated! Use GEM!", "MHz 强流下 MWPC 空间电荷饱和！请换 GEM！");
            pair("adv.nucleolab.beam.status.beam_off_axis_resteer", "Beam Off-Axis — Re-Steer Quadrupoles!", "束流偏轴 — 请校正偏转磁铁回正！");
            pair("adv.nucleolab.beam.status.tracker_hv_too_low", "HV Too Low — Raise Avalanche Voltage", "高压不足 — 请提升气体倍增电压");
            pair("command.nucleolab.advanced_lab",
                    "Modern Spectroscopy, Dosimetry & Semiconductor Metrology Pavilion built! Explore 12N Ge Zone Refining / FZ Si / PMT / C-V QA (left), Room-Temp CZT / LaBr₃ / SDD XRF (center), and Wearable TLD/OSL + 2D Triple-GEM Cyclotron Beamline (right) at %s, %s, %s.",
                    "现代谱仪、个人剂量与半导体表征综合馆已建成！左翼 12N 锗区熔 / FZ 硅 / PMT / C-V 质检、中区常温 CZT / 溴化镧 LaBr₃ / SDD XRF、右翼可佩戴 TLD/OSL 退火炉与回旋加速器 2D Triple-GEM 束流剖面仪，中心位于 %s，%s，%s！");

            // 6.0.0 Ionizing Radiation Metrology & Primary Standards (WP-52..WP-55)
            pair("item.nucleolab.calibration_certificate", "ISO/IEC 17025 Calibration Certificate", "ISO/IEC 17025 溯源校准证书");
            pair("item.nucleolab.iso_water_phantom", "ISO 4037 Water Slab Phantom (30×30×15 cm)", "ISO 4037 标准水板体模 (30×30×15 cm)");
            pair("item.nucleolab.shadow_cone_assembly", "ISO 8529 Fe/Borated-PE Shadow Cone", "ISO 8529 铁/含硼聚乙烯中子影锥");
            pair("item.nucleolab.cadmium_foil_cover", "1 mm Cadmium Thermal-Cutoff Cover", "1 mm 镉热中子截止盒");
            pair("item.nucleolab.mnso4_bath_solution", "High-Purity MnSO₄ Bath Solution", "高纯硫酸锰浴液 (MnSO₄)");
            pair("item.nucleolab.ambe_neutron_source", "²⁴¹Am-Be Reference Neutron Source", "镅-铍标准中子源 (²⁴¹Am-Be)");
            pair("block.nucleolab.dosimetry_primary_standard", "Dosimetry Primary Standard (FAIC / Cavity / Calorimeter)", "剂量原级基准装置（自由空气/空腔/水热计）");
            pair("block.nucleolab.iso_dosimetry_rail", "ISO 4037 Laser Calibration Rail & Phantom", "ISO 4037 精密激光导轨与体模校准台");
            pair("block.nucleolab.absolute_activity_bench", "4πβ–γ Coincidence & 3-PMT TDCR Primary Counter", "4πβ–γ 符合与三管 TDCR 活度绝对基准台");
            pair("block.nucleolab.clinical_calibrator_tcs_bench", "4πγ Well Dose Calibrator & HPGe Eu-152/TCS Bench", "4πγ 井型活度计与 HPGe 效率/TCS 修正台");
            pair("block.nucleolab.manganese_bath_tank", "1 m Manganese Sulphate Bath (MnSO₄)", "1 米球形硫酸锰浴池中子基准");
            pair("block.nucleolab.neutron_calibration_hall_bench", "ISO 8529 Shadow Cone & Thermal Graphite Pile", "ISO 8529 低散射影锥大厅与热中子石墨堆");
            pair("met.nucleolab.cert.blank", "Blank ISO/IEC 17025 Form — Insert in Metrology Bench to Certify", "空白校准证书 — 放入计量基准台签发溯源量值");
            pair("met.nucleolab.cert.header", "ISO/IEC 17025 [%s] · Std: %s", "ISO/IEC 17025 [%s] · 基准：%s");
            pair("met.nucleolab.cert.factor", "Subject: %s · N=%s · U(k=2)=±%s", "被校对象：%s · 因子 N=%s · U(k=2)=±%s");
            pair("met.nucleolab.cert.traceable", "Traceable to Primary BIPM / NIM Standards", "量值溯源至国际/国家电离辐射原级基准");
            pair("met.nucleolab.btn_certify", "Run Standard & Sign Cert", "运行基准并签发校准证书");
            pair("met.nucleolab.dos.mode_0", "Primary: Free-Air FAIC ↻", "基准：自由空气电离室 FAIC ↻");
            pair("met.nucleolab.dos.mode_1", "Primary: Graphite Cavity ↻", "基准：石墨空腔电离室 ↻");
            pair("met.nucleolab.dos.mode_2", "Primary: Water Calorimeter ↻", "基准：水吸收剂量量热计 ↻");
            pair("met.nucleolab.dos.hint", "FAIC/Cavity require k_TP air-density, k_pol, k_s & CPE; Water Calorimeter measures mK ΔT with H₂ saturation!", "FAIC 与空腔室须做温压 k_TP/极性/复合修正并满足 CPE；水热计在 H₂ 饱和下直测毫开尔文温升！");
            pair("met.nucleolab.iso.btn_cal", "Calibrate Hp(10) & Sign", "校准 Hp(10) 并签发证书");
            for (var ref:com.nucleolab.metrology.ReferenceStation.values())
                pair(ref.block.get().getDescriptionId(),ref.english,ref.mandarin);
            pair("met.nucleolab.head.offline","Check the linked console","请检查对应的控制台和区块");
            pair("met.nucleolab.station.dock","Probe in measuring position","测头已就位");
            pair("met.nucleolab.station.out","Probe withdrawn","测头已退出测量位");
            pair("met.nucleolab.station.empty","Use the instrument with an empty hand","请空手右击仪器本体使测头就位");
            pair("met.nucleolab.station.load","Insert a compatible sample at the instrument","请在仪器上装入匹配的样品");
            pair("met.nucleolab.station.collect","Acquiring signal","采集中");
            pair("met.nucleolab.station.abort","Measurement interrupted","本次测量中止，未消耗证书");
            pair("met.nucleolab.station.loaded","Sample mounted","已装样");
            pair("met.nucleolab.station.return","Sample returned","已取回样品");
            pair("met.nucleolab.station.invalid","Check the instrument settings","请检查仪器设置和校正项");
            pair("met.nucleolab.station.part", "Check %s at %s, %s, %s (also check chunk availability)", "检查 %s，坐标 %s, %s, %s（请确认区块可用）");
            pair("met.nucleolab.station.paper", "Insert a blank certificate and clear the output", "请装入空白证书并清空输出槽");
            pair("met.nucleolab.station.fixed", "Dedicated instrument. Select another room for other modes.", "专用工位，请前往对应实验室切换装置");
            pair("met.nucleolab.station.mode", "Check the sample and instrument type", "请核对样品和工位类型");
            pair("met.nucleolab.station.instrument", "Mount a dosimeter", "请装入待校仪器");
            pair("met.nucleolab.station.park", "Parked · change distance", "停放位，请切换距离");
            pair("met.nucleolab.station.busy", "Carriage travelling", "滑台移动中");
            pair("met.nucleolab.station.fault", "Check hardware", "请检查装置");
            pair("met.nucleolab.station.ready", "At position", "滑台已到位");
            pair("met.nucleolab.station.rail", "Tube %s · %s cm", "管位 %s · %s cm");
            pair("met.nucleolab.station.hall", "%s · console at %s, %s, %s", "%s · 控制台 %s, %s, %s");
            pair("campus.nucleolab.mass", "Selected reaction model · Q = %s MeV · Δm = %s × 10⁻³ u", "当前反应模型 · Q = %s MeV · Δm = %s × 10⁻³ u");
            pair("campus.nucleolab.no_mass", "Check the reference, electrodes and binding energy console.", "请检查参照件、放大电极及结合能台。");
            pair("campus.nucleolab.moved", "One target transferred. Run QC at the hot cell.", "已转运一枚靶盒，请在热室完成质控。");
            pair("campus.nucleolab.blocked", "Check the target output, cart, hot cell input and containment.", "请检查靶站产物、推车、热室输入槽和防护状态。");
            pair("campus.nucleolab.lunar", "Check the lunar power assembly at %s, %s, %s.", "请检查月面电源组件，位置 %s，%s，%s。");
            pair("campus.nucleolab.sample", "Keep the air above the cyan tile clear and loaded.", "请加载青色地砖所在区块并清空砖上测点。");
            pair("campus.nucleolab.fan", "Room model · %s Bq/m³ · exhaust on. The panel shows a separate scenario.", "房间模拟 · %s Bq/m³ · 排风开启。面板另算假设情景。");
            pair("campus.nucleolab.still", "Room model · %s Bq/m³ · exhaust off. Use the switch on the right wall.", "房间模拟 · %s Bq/m³ · 排风关闭。右墙拉杆控制风机。");
            pair("met.nucleolab.station.clear", "Clear the moving table before operation", "请先离开定位台行程范围");
            pair("met.nucleolab.iso.hint", "Personal Hp(10) MUST be calibrated on the 30×30×15 cm Water Slab Phantom — free-in-air misses human backscatter!", "个人剂量当量 Hp(10) 必须贴在 30×30×15 cm 水板体模上校准——悬空校准缺少人体背散射会严重偏低！");
            pair("met.nucleolab.act.hint", "4πβ–γ cancels detector efficiency (N0 = Nβ·Nγ/Nc)! 3-PMT TDCR uses T/D ratio to measure H-3 Bq with zero standards!", "4πβ–γ 利用 N0 = Nβ·Nγ/Nc 完美消去效率！三管 TDCR 利用三重/二重比无源绝对测出氚 H-3 活度！");
            pair("met.nucleolab.clin.btn_run", "Calibrate / Measure & Sign", "刻度 / 实测并签发证书");
            pair("met.nucleolab.clin.hint", "Hospital Well Calibrator fails on wrong nuclide dial or glass vial self-absorption; HPGe needs Eu-152 ε(E) + Co-60 TCS!", "井型活度计选错核素系数或玻璃瓶自吸收都会致临床剂量误差；HPGe 贴近测 Co-60 须修正 2505 keV 真符合相加！");
            pair("met.nucleolab.mnb.btn_run", "Activate Mn-56 & Certify", "活化 Mn-56 并标定发射率");
            pair("met.nucleolab.mnb.hint", "Cf-252/Am-Be neutrons activate Mn-55 → Mn-56 (846.8 keV) in MnSO₄; pump + O/S escape correction gives absolute s⁻¹!", "中子源在硫酸锰浴池活化 Mn-55→Mn-56（846.8 keV）；开启循环泵并修正氧硫快损与逃逸即得绝对发射率！");
            pair("met.nucleolab.ncal.measure", "Subtract", "相减测量");
            pair("met.nucleolab.ncal.distance", "%s cm ›", "%s cm ›");
            pair("met.nucleolab.ncal.foil", "Au", "金箔");
            pair("met.nucleolab.ncal.detector", "Probe", "探头");
            pair("met.nucleolab.ncal.cone", "Cone", "影锥");
            pair("met.nucleolab.ncal.cover", "Cd", "镉罩");
            pair("met.nucleolab.ncal.raw", "Open beam  %s cps", "无遮蔽  %s cps");
            pair("met.nucleolab.ncal.shielded", "Cone  %s cps (%s%%)", "影锥散射  %s cps (%s%%)");
            pair("met.nucleolab.ncal.direct", "Direct  %s cps", "净直射  %s cps");
            pair("met.nucleolab.ncal.bias", "Bias  %s%%", "偏差  %s%%");
            pair("met.nucleolab.ncal.pending", "Awaiting subtraction", "待相减后显示净直射");
            pair("met.nucleolab.ncal.bare", "Bare Au  %s Bq", "裸金箔  %s Bq");
            pair("met.nucleolab.ncal.cadmium", "Cd cover  %s Bq (%s%%)", "镉罩金箔  %s Bq (%s%%)");
            pair("met.nucleolab.ncal.fluence", "Thermal  %s n/(cm²·s)", "热中子  %s n/(cm²·s)");
            pair("met.nucleolab.ncal.pending_cd", "Awaiting comparison", "待比对后显示热中子注量率");
            pair("met.nucleolab.ncal.compare", "Compare gold foils", "比对裸箔与镉罩金箔");
            pair("met.nucleolab.ncal.caption", "Game model. Subtract the shadow cone count from the open reading. A move or a new probe clears the comparison.", "游戏模拟。无遮蔽计数率减去影锥散射计数率，得到净直射计数率。移动探头或换样后须重新测量。");
            pair("met.nucleolab.ncal.thermal_caption", "Game model. Compare bare and Cd-covered gold foils. R_Cd is their activity ratio. Insert a gold foil and Cd cover.", "游戏模拟。镉比是裸金箔与镉罩金箔活度之比。放入金箔与镉罩后点击比对，查看热中子注量率。");
            pair("met.nucleolab.ncal.btn_run", "Run Subtraction / R_Cd", "执行影锥相减 / 镉差法");
            pair("met.nucleolab.ncal.hint", "ISO 8529 subtracts Shadow Cone scatter from raw reading; Thermal Graphite Pile uses Bare vs Cd-covered Au-197 for R_Cd!", "ISO 8529 用“裸测减去影锥散射”还原纯净直射中子场；石墨热中子堆用裸/镉盒金箔镉比 R_Cd 分离纯热中子！");
            pair("met.nucleolab.status.primary_faic_qualified", "FAIC Primary Air Kerma QUALIFIED!", "自由空气电离室原级基准合格！");
            pair("met.nucleolab.status.primary_graphite_cavity_qualified", "Bragg-Gray Graphite Cavity QUALIFIED!", "石墨空腔电离室原级基准合格！");
            pair("met.nucleolab.status.primary_water_calorimeter_qualified", "Water Calorimeter mK D_w QUALIFIED!", "水吸收剂量量热计原级基准合格！");
            pair("met.nucleolab.status.faic_cpe_broken_plate_loss", "FAULT: Plate Spacing Breaks CPE!", "误差：极板间距不足破坏电子平衡！");
            pair("met.nucleolab.status.guard_ring_leakage_bias", "FAULT: Guard Ring Leakage Bias!", "误差：未启保护环引入表面漏电偏差！");
            pair("met.nucleolab.status.missing_ktp_air_density_bias", "BIAS: Missing k_TP Air Density Corr!", "偏差：未做温压 k_TP 空气密度修正！");
            pair("met.nucleolab.status.missing_kpol_ks_correction", "BIAS: Missing k_pol / k_s Correction!", "偏差：未做极性与离子复合修正！");
            pair("met.nucleolab.status.water_calorimeter_o2_heat_defect", "BIAS: O₂ Radiolytic Heat Defect!", "偏差：水中溶氧引发辐射化学热缺陷！");
            pair("met.nucleolab.status.thermal_guard_bridge_drift", "BIAS: Thermal Bridge Drift!", "偏差：热保护罩未启致电桥漂移！");
            pair("met.nucleolab.status.iso_hp10_phantom_qualified", "ISO 4037 Hp(10) Phantom QUALIFIED!", "ISO 4037 水体模 Hp(10) 校准合格！");
            pair("met.nucleolab.status.free_in_air_missing_phantom_backscatter", "BIAS: Free-in-Air Missing Phantom!", "偏差：悬空缺水体模背散射严重偏低！");
            pair("met.nucleolab.status.iso_rail_laser_misaligned", "FAULT: Laser Track Misaligned!", "误差：激光校准导轨未对准光轴！");
            pair("met.nucleolab.status.uncollimated_room_scatter", "BIAS: Uncollimated Room Scatter!", "偏差：未加窄束准直引入墙面散射！");
            pair("met.nucleolab.status.primary_4pi_beta_gamma_qualified", "4πβ–γ Efficiency-Free Bq QUALIFIED!", "4πβ–γ 无效率依赖绝对活度合格！");
            pair("met.nucleolab.status.coinc_uncorrected_deadtime_accidental_bias", "BIAS: Uncorrected DeadTime/Accid!", "偏差：未做死时间与偶然符合修正！");
            pair("met.nucleolab.status.primary_tdcr_absolute_qualified", "3-PMT TDCR Standard-Free QUALIFIED!", "三管 TDCR 无标准源绝对测量合格！");
            pair("met.nucleolab.status.tdcr_pmt_gain_imbalance", "FAULT: 3-PMT Gain Imbalance!", "故障：三路光电倍增管增益失衡！");
            pair("met.nucleolab.status.tdcr_severe_chemical_quench", "BIAS: Severe Chemical Quenching!", "偏差：化学淬灭过重导致效率崩降！");
            pair("met.nucleolab.status.clinical_well_calibrator_pass", "4πγ Hospital Calibrator PASS!", "4πγ 核医学井型活度计核验通过！");
            pair("met.nucleolab.status.well_calibrator_wrong_nuclide_dial", "ERROR: Wrong Nuclide Dial Setting!", "严重错误：选错核素刻度系数表盘！");
            pair("met.nucleolab.status.well_calibrator_vial_self_absorption", "BIAS: Glass Vial Self-Absorption!", "偏差：厚玻璃瓶低能自吸收未校正！");
            pair("met.nucleolab.status.hpge_efficiency_tcs_qualified", "HPGe Eu-152 ε(E) + TCS QUALIFIED!", "HPGe 效率曲线与 TCS 修正合格！");
            pair("met.nucleolab.status.hpge_missing_eu152_efficiency_curve", "Calibrate Efficiency With Eu-152 First!", "请先用 Eu-152 标定全能峰效率曲线！");
            pair("met.nucleolab.status.hpge_co60_tcs_2505kev_summing_loss", "BIAS: Co-60 2505 keV TCS Summing Loss!", "偏差：近距离 Co-60 级联真符合相加丢峰！");
            pair("met.nucleolab.status.primary_mnbath_qualified", "MnSO₄ Bath Emission Rate QUALIFIED!", "硫酸锰浴池中子绝对发射率合格！");
            pair("met.nucleolab.status.mnbath_circulation_stopped", "FAULT: MnSO₄ Stir Pump Stopped!", "故障：硫酸锰溶液循环搅拌泵停机！");
            pair("met.nucleolab.status.mnbath_excessive_neutron_leakage", "BIAS: Small Sphere Neutron Leakage!", "偏差：浴球半径过小导致快中子逃逸！");
            pair("met.nucleolab.status.mnbath_missing_fast_escape_correction", "BIAS: Missing O/S Fast Capture Corr!", "偏差：未修正氧硫快吸收与球壳逃逸！");
            pair("met.nucleolab.status.iso8529_shadow_cone_qualified", "ISO 8529 Shadow Cone H*(10) QUALIFIED!", "ISO 8529 影锥相减直射 H*(10) 合格！");
            pair("met.nucleolab.status.neutron_hall_heavy_floor_scatter", "BIAS: Concrete Floor Heavy Scatter!", "偏差：混凝土地面散射过重，需架空网！");
            pair("met.nucleolab.status.shadow_cone_measuring_scatter_only", "Shadow Cone Inserted — Run Subtraction!", "已插影锥测散射——点击执行相减！");
            pair("met.nucleolab.status.unshadowed_room_scatter_bias", "BIAS: Room Scatter Unsubtracted!", "偏差：未插影锥扣除房间散射本底！");
            pair("met.nucleolab.status.thermal_pile_cadmium_ratio_qualified", "Thermal Pile R_Cd Pure Fluence OK!", "石墨热中子堆镉比 R_Cd 标定合格！");
            pair("met.nucleolab.status.cadmium_covered_epithermal_only", "Cd Cover Blocks <0.5 eV — Compare Bare!", "镉盒屏蔽热中子——请对比裸金箔！");
            pair("met.nucleolab.status.bare_foil_epithermal_contamination", "BIAS: Bare Foil Includes Epithermal!", "偏差：裸金箔混入超热中子共振活化！");
            pair("met.nucleolab.status.thermal_pile_unmoderated", "FAULT: Graphite Column Missing!", "故障：缺少石墨热中子慢化柱！");
            pair("command.nucleolab.metrology_institute",
                    "National Ionizing Radiation Metrology Institute built! Explore Dosimetry Standards & ISO 4037 Phantom Rail (left), 4πβ–γ / TDCR / Well & HPGe TCS Hall (center), and MnSO₄ Bath & ISO 8529 Shadow Cone Neutron Hall (right) at %s, %s, %s.",
                    "国家电离辐射计量基准院已建成！左翼剂量原级基准与 ISO 4037 水体模长廊、中区 4πβ–γ / TDCR / 井型活度计与 HPGe TCS 厅、右翼硫酸锰浴池与 ISO 8529 影锥中子厅，中心位于 %s，%s，%s！");

            // 7.0.0 Realistic Accelerators, Isotope Production & Nuclear Medicine (WP-56..WP-61)
            pair("item.nucleolab.carbon_stripper_foil", "Carbon Charge-Stripper Foil (Tandem)", "串列加速器碳剥离膜");
            pair("item.nucleolab.niobium_srf_cavity", "2 K Superconducting Niobium SRF Cavity", "2 K 液氦超导铌射频腔 (SRF)");
            pair("item.nucleolab.fodo_quadrupole_magnet", "FODO Beam-Focusing Quadrupole Magnet", "FODO 强聚焦四极磁铁组件");
            pair("item.nucleolab.irradiated_target_capsule", "Irradiated Isotope Target Capsule", "辐照同位素靶盒");
            pair("item.nucleolab.hepa_filter_cartridge", "Hot-Cell Negative-Pressure HEPA Cartridge", "热室负压高效 HEPA 过滤芯");
            pair("item.nucleolab.fdg_f18_vial", "¹⁸F-FDG PET Radiopharmaceutical Vial", "氟代脱氧葡萄糖 ¹⁸F-FDG PET 显像剂");
            pair("item.nucleolab.lu177_psma_vial", "¹⁷⁷Lu-PSMA Theranostic Therapy Vial", "镥-177 靶向肿瘤治疗核药 (¹⁷⁷Lu-PSMA)");
            pair("item.nucleolab.at211_tat_vial", "²¹¹At Targeted Alpha Therapy Vial (TAT)", "砹-211 靶向 α 治疗核药 (TAT)");
            pair("block.nucleolab.tandem_linac_injector", "Tandem Van de Graaff & 2 K Nb SRF LINAC", "串列静电与 2 K 超导直线加速器 (LINAC)");
            pair("block.nucleolab.ring_accelerator_console", "Isochronous Cyclotron, Synchrotron Ring & LWFA", "等时性回旋、同步储存环与激光尾波台");
            pair("block.nucleolab.isotope_target_station", "Reactor Rabbit & High-Flux Accelerator Target Station", "反应堆跑兔与高流强加速器打靶站");
            pair("block.nucleolab.hot_cell_workstation", "Lead-Glass Negative-Pressure HEPA Hot Cell", "铅玻璃负压 HEPA 遥控机械手热室");
            pair("block.nucleolab.radiotherapy_gantry_console", "Proton/Carbon-12 Bragg-Peak Gantry & BNCT Clinic", "质子/碳离子布拉格峰机架与 BNCT 治疗室");
            pair("block.nucleolab.beam_dump_shield", "Water-Cooled Tungsten Beam Dump Block", "水冷钨铜束流垃圾桶 (Beam Dump)");
            pair("acc.nucleolab.capsule.blank", "Unirradiated Target Capsule — Load in Isotope Target Station", "未辐照靶盒 — 放入双路线同位素打靶站辐照");
            pair("acc.nucleolab.capsule.info", "Irradiated %s · %s (%s)", "已辐照 %s · 活度 %s（%s）");
            pair("acc.nucleolab.capsule.hotcell", "Process inside Lead-Glass HEPA Hot Cell with QC Cert!", "请送入铅屏蔽负压 HEPA 热室完成分离与质控！");
            pair("acc.nucleolab.btn_fire", "Extract Linear Beam", "引出直线加速束流");
            pair("acc.nucleolab.linac.hint", "Tandem strips H⁻ → +q for (1+q)V MeV (needs SF₆); SRF LINAC reaches 25 MV/m CW at 2 K!", "串列靠碳剥离膜倍增能量（需 SF₆ 防拉弧）；超导铌腔在 2 K 液氦下实现 25 MV/m 连续波加速！");
            pair("acc.nucleolab.ring.mode_0", "Ring: Isochronous Cyclotron ↻", "环形：等时性螺旋扇回旋 ↻");
            pair("acc.nucleolab.ring.mode_1", "Ring: FODO Synchrotron ↻", "环形：FODO 同步储存环 ↻");
            pair("acc.nucleolab.ring.mode_2", "Frontier: LWFA Wakefield ↻", "前沿：激光尾波场加速 LWFA ↻");
            pair("acc.nucleolab.ring.btn_run", "Ramp & Store Beam", "同步斜坡并储存束流");
            pair("acc.nucleolab.ring.hint", "Isochronous B(r) fixes relativistic slip; Synchrotron Tune Q=4.50 trips Beam Dump; LWFA hits >50 GeV/m!", "等时性磁场克服相对论失步；同步环工作点 Q=4.50 触发共振卸束；LWFA 等离子体梯度超 50 GeV/m！");
            pair("acc.nucleolab.tgt.btn_run", "Irradiate Target Capsule", "启动靶盒辐照");
            pair("acc.nucleolab.tgt.hint", "Reactor rabbits make n-rich Mo-99/Lu-177; Accelerators make p-rich F-18/At-211 (cool Havar window or it burns!)", "反应堆跑兔产富中子 Mo-99/Lu-177；加速器打靶产缺中子 F-18/At-211（失冷即烧穿靶窗！）");
            pair("acc.nucleolab.cell.btn_run", "Separate & QC Release", "热室分离并放行核药");
            pair("acc.nucleolab.cell.hint", "Requires negative-pressure HEPA + closed Lead Glass + Column + signed 6.0.0 QC Certificate!", "必须开启负压 HEPA、闭合铅玻璃、装层析柱并放入已签发的 6.0.0 校准质控证书！");
            pair("acc.nucleolab.med.btn_run", "Deliver Clinical Plan", "执行放疗临床计划");
            pair("acc.nucleolab.med.hint", "Model depth dose · carbon has a fragmentation tail. Hold a report and load BPA before clinical BNCT.", "教学深度剂量 · 碳离子峰后有碎裂尾。临床 BNCT 先给 BPA，持诊断书确认计划。");
            pair("acc.nucleolab.status.tandem_stripped_beam_ready", "Tandem (1+q)V Beam EXTRACTED!", "串列剥离倍增束流引出成功！");
            pair("acc.nucleolab.status.tandem_hv_arc_need_sf6", "HV ARC FAULT: Need SF₆ Gas!", "高压拉弧故障：请注入 SF₆ 绝缘气！");
            pair("acc.nucleolab.status.tandem_missing_carbon_stripper_foil", "Missing Carbon Stripper Foil!", "缺少高压端碳剥离膜！");
            pair("acc.nucleolab.status.linac_2k_srf_cw_locked", "2 K Nb SRF LINAC CW LOCKED!", "2 K 液氦超导铌腔 LINAC 锁相运行！");
            pair("acc.nucleolab.status.linac_copper_pulsed_locked", "Warm Copper LINAC Pulsed OK", "常温铜腔脉冲直线加速运行");
            pair("acc.nucleolab.status.linac_srf_2k_cryo_quench", "QUENCH: 2 K Liquid-He Required!", "超导失超：须开启 2 K 液氦制冷！");
            pair("acc.nucleolab.status.linac_srf_surface_field_quench", "QUENCH: Exceeded 35 MV/m SRF Limit!", "失超：超过超导铌腔 35 MV/m 极限！");
            pair("acc.nucleolab.status.linac_copper_rf_thermal_breakdown", "FAULT: Copper RF Breakdown >15 MV/m!", "击穿：铜腔超过 15 MV/m 热极限！");
            pair("acc.nucleolab.status.linac_rf_phase_unsynchronized", "RF Phase Unsynchronized!", "射频加速相位未同步！");
            pair("acc.nucleolab.status.isochronous_avf_cyclotron_locked", "Isochronous AVF 120+ MeV LOCKED!", "等时性螺旋扇回旋束流锁定！");
            pair("acc.nucleolab.status.cyclotron_relativistic_phase_slip_use_isochronous", "Relativistic Slip! Enable Iso B(r)!", "相对论增重失步！请启用等时性 B(r)！");
            pair("acc.nucleolab.status.cyclotron_vertical_defocus_need_spiral_sectors", "Axial Defocus! Enable Spiral AVF!", "轴向散焦！请启用螺旋扇聚焦！");
            pair("acc.nucleolab.status.synchrotron_fodo_ring_stored", "FODO Synchrotron Ring STORED!", "FODO 同步储存环束流稳定储存！");
            pair("acc.nucleolab.status.synchrotron_dipole_rf_ramp_desync", "TRIP: Dipole B(t) – RF Desync!", "跳闸：二极磁场与射频斜坡失步！");
            pair("acc.nucleolab.status.synchrotron_tune_resonance_beam_dump_abort", "RESONANCE Q=4.5! BLM → BEAM DUMP!", "工作点共振！BLM 触发束流紧急卸束！");
            pair("acc.nucleolab.status.synchrotron_tune_resonance_wall_quench", "CRITICAL: Resonance Wall Quench!", "严重：共振失束且未部署束流垃圾桶！");
            pair("acc.nucleolab.status.synchrotron_dipole_field_exceeds_magnet_limit", "Dipole > 10.5 T Magnet Limit!", "所需弯转磁场超过 10.5 T 磁体极限！");
            pair("acc.nucleolab.status.synchrotron_chromaticity_loss_enable_sextupoles", "Chromatic Loss — Enable Sextupoles!", "色品失束 — 请开启六极校正磁铁！");
            pair("acc.nucleolab.status.synchrotron_arm_beam_dump_interlock", "Place Beam Dump Shield Nearby!", "请在周边或槽2部署束流垃圾桶联锁！");
            pair("acc.nucleolab.status.lwfa_plasma_wakefield_locked", "LWFA >50 GeV/m Wakefield LOCKED!", "激光尾波场 >50 GeV/m 加速锁定！");
            pair("acc.nucleolab.status.lwfa_raise_petawatt_laser", "Raise Petawatt Laser Power!", "请提升拍瓦飞秒激光功率！");
            pair("acc.nucleolab.status.reactor_rabbit_target_ready", "Reactor Rabbit Capsule READY!", "反应堆气动跑兔靶盒辐照完成！");
            pair("acc.nucleolab.status.accel_target_irradiated_ready", "Accelerator Target Capsule READY!", "高流强加速器靶盒辐照完成！");
            pair("acc.nucleolab.status.rabbit_need_neutron_flux", "Needs Thermal Neutron Flux!", "缺少反应堆热中子辐照通量！");
            pair("acc.nucleolab.status.target_overheat_cooling_required", "OVERHEAT: Target Cooling Off!", "靶体过热：请开启水/氦冷却！");
            pair("acc.nucleolab.status.accel_target_window_burnthrough_no_cooling", "BURN-THROUGH: Havar Window Melted!", "靶窗烧穿！高流强打靶必须通水冷却！");
            pair("acc.nucleolab.status.accel_target_current_too_high_burnthrough", "BURN-THROUGH: Heat Flux > 2200 W/cm²!", "烧穿：束流热通量超过 2200 W/cm²！");
            pair("acc.nucleolab.status.accel_beam_below_reaction_threshold", "Beam Energy Below Threshold!", "束流能量低于核反应阈值！");
            pair("acc.nucleolab.status.hotcell_clinical_radiopharm_released", "Clinical Radiopharmaceutical RELEASED!", "质控合格！临床核药已安全放行！");
            pair("acc.nucleolab.status.hotcell_positive_pressure_aerosol_lockout", "LOCKOUT: Negative-Pressure HEPA OFF!", "安全锁死：负压 HEPA 停机防气溶胶外泄！");
            pair("acc.nucleolab.status.hotcell_lead_shield_interlock_open", "LOCKOUT: Lead Glass Shield Open!", "安全锁死：请先闭合铅玻璃观察窗！");
            pair("acc.nucleolab.status.hotcell_missing_ion_exchange_column", "Install Ion-Exchange Separation Column!", "请装入离子交换层析分离柱！");
            pair("acc.nucleolab.status.hotcell_awaiting_qc_release", "Awaiting Signed 6.0.0 QC Certificate!", "等待签发 6.0.0 活度/核纯度质控证书！");
            pair("acc.nucleolab.status.proton_bragg_peak_zero_exit_locked", "Proton Bragg Peak (~0% Exit) LOCKED!", "质子布拉格峰（后端零出射）锁定！");
            pair("acc.nucleolab.status.carbon12_high_rbe_bragg_locked", "Carbon-12 High-RBE Bragg LOCKED!", "碳-12 高 RBE 重离子布拉格峰锁定！");
            pair("acc.nucleolab.status.xray_high_entrance_and_exit_dose", "6 MV X-Ray: High Entrance & Exit Dose!", "6 MV X 射线：入射与后端出射剂量偏高！");
            pair("acc.nucleolab.status.bragg_peak_depth_mismatch_tune_energy", "Tune Energy to Match Tumor Depth!", "请调节束流能量对准病灶深度！");
            pair("acc.nucleolab.status.bnct_10b_cellular_kill_qualified", "BNCT ¹⁰B(n,α)⁷Li Cellular Kill OK!", "BNCT 硼中子俘获单细胞杀伤合格！");
            pair("acc.nucleolab.status.bnct_missing_b10_tumor_uptake", "Insert Borax (¹⁰B BPA Drug) First!", "请先装入硼砂（¹⁰B 含硼药物）！");
            pair("acc.nucleolab.status.bnct_fast_neutron_healthy_overdose", "FAST NEUTRON OVERDOSE! Filter Epithermal!", "快中子致正常组织过量！须加超热过滤！");
            pair("acc.nucleolab.status.bnct_low_boron_concentration", "Insufficient ¹⁰B Concentration!", "病灶 ¹⁰B 富集浓度不足！");
            pair("command.nucleolab.accelerator_isotope_center",
                    "Accelerator, Isotope Production & Nuclear Medicine Center built! Explore Tandem/SRF LINAC & Synchrotron Ring (left), Dual-Route Target Station & Lead HEPA Hot Cell (center), and Proton Bragg-Peak Gantry & BNCT Clinic (right) at %s, %s, %s.",
                    "大型加速器、同位素生产与核医学中心已建成！左翼串列/超导 LINAC 与同步储存环、中区双路线打靶站与铅玻璃 HEPA 热室、右翼质子布拉格峰旋转机架与 BNCT 治疗室，中心位于 %s，%s，%s！");

            // 8.0.0 Five Non-Fusion Megascience Facilities (WP-62..WP-67)
            pair("item.nucleolab.tungsten_spallation_target", "Water-Cooled Tungsten Spallation Target", "散裂中子源水冷钨金属靶");
            pair("item.nucleolab.undulator_magnet_array", "Periodic Halbach Undulator Magnet Array", "同步辐射周期永磁波荡器阵列");
            pair("item.nucleolab.onion_solenoid_coil", "4 T Superconducting Onion Solenoid Coil", "对撞机 4 T 超导螺线管线圈");
            pair("item.nucleolab.liquid_xenon_bottle", "Ultra-Pure Liquid Xenon-136 Bottle (178 K)", "超高纯液氙-136 低温瓶 (PandaX)");
            pair("item.nucleolab.lhaaso_scintillator_tile", "LHAASO Plastic Scintillator Array Tile", "拉索 LHAASO 塑料闪烁体阵列模块");
            pair("item.nucleolab.calcium48_ion_capsule", "Doubly-Magic ⁴⁸Ca Heavy-Ion Beam Capsule", "双幻数 ⁴⁸Ca 超重元素轰击束流源");
            pair("block.nucleolab.spallation_neutron_source", "Spallation Neutron Source (CSNS / SNS / ESS)", "散裂中子源靶站与飞行时间谱仪 (CSNS)");
            pair("block.nucleolab.synchrotron_light_source", "Synchrotron Light Source & XFEL (SSRF / HEPS)", "同步辐射光源与自由电子激光束线 (SSRF/HEPS)");
            pair("block.nucleolab.field_section","Instrument shell segment","仪器壳体分段");
            pair("block.nucleolab.arc_section","Segmented instrument fairing","仪器弧形护罩");
            pair("block.nucleolab.instrument_section", "Instrument housing", "仪器外壳");
            pair("block.nucleolab.station_top", "Equipment upper section", "设备上部");
            pair("block.nucleolab.onion_collider_hall", "6-Layer Onion Collider Hall (BEPC-II / LHC)", "1:1 六层洋葱对撞机探测器大厅 (LHC/BEPC)");
            pair("block.nucleolab.deep_underground_lab", "Deep Underground Lab (CJPL / JUNO & PandaX)", "锦屏/江门深地极低本底实验室 (JUNO/PandaX)");
            pair("block.nucleolab.cosmic_rib_observatory", "LHAASO PeV Array & HIAF/FRIB RIB Separator", "拉索 LHAASO 宇宙线阵列与 HIAF 放射性束流站");
            pair("mega.nucleolab.csns.btn_fire", "Pulse 1.6 GeV Spallation", "脉冲散裂打靶与 TOF 衍射");
            pair("mega.nucleolab.csns.hint", "1.6 GeV protons shatter Tungsten (~28 n/p) with k_eff = 0 (NO chain reaction!). 20 K Liquid-H₂ yields cold TOF diffraction!", "1.6 GeV 质子轰击钨靶单质子产 ~28 中子且 k_eff=0（无链式裂变风险！），20 K 液氢慢化器输出冷中子 TOF 晶格衍射！");
            pair("beam.nucleolab.heps0", "ID19 · Hard X-ray nanoprobe · scan stage and opposing mirrors", "ID19 · 硬 X 射线纳米探针 · 对置镜组与微动样品台");
            pair("beam.nucleolab.heps1", "ID31 · High pressure · opposed anvils and load frame", "ID31 · 高压 · 对顶砧与加载架");
            pair("beam.nucleolab.heps2", "ID21 · Hard X-ray imaging · rotation table and scintillator screen", "ID21 · 硬 X 射线成像 · 旋转台与闪烁屏");
            pair("beam.nucleolab.heps3", "ID02 · Microcrystal diffraction · cryostream and goniometer", "ID02 · 生物大分子微晶衍射 · 冷流喷嘴与测角头");
            pair("beam.nucleolab.heps4", "ID30 · X-ray microscopy · vertical optics and sample lift", "ID30 · X 射线显微成像 · 立式镜筒与样品升降台");
            pair("beam.nucleolab.heps5", "ID07 · Engineering materials · tensile specimen under load", "ID07 · 工程材料 · 双柱拉伸架与试件");
            pair("beam.nucleolab.heps6", "ID05 · Low-dimensional structures · tilted sample and analyzer", "ID05 · 低维结构探针 · 倾斜样品与分析臂");
            pair("beam.nucleolab.heps7", "ID09 · Coherent scattering · aperture and area detector", "ID09 · 硬 X 射线相干散射 · 限束孔与面阵探测器");
            pair("beam.nucleolab.heps8", "ID41 · Electronic structure · hemispherical analyzer", "ID41 · 纳米电子结构 · 半球能量分析器");
            pair("beam.nucleolab.heps9", "ID08 · SAXS · sample and evacuated flight tube", "ID08 · 粉光小角散射 · 样品与真空飞行管");
            pair("beam.nucleolab.heps10", "BM44 · Environmental spectroscopy · flow cell and ports", "BM44 · 环境谱学 · 流通池与进出管");
            pair("beam.nucleolab.heps11", "ID33 · High resolution · curved analyzer bank", "ID33 · 高分辨谱学 · 弧形分析晶体阵列");
            pair("beam.nucleolab.heps12", "ID46 · Absorption · ion chambers before and after the sample", "ID46 · 吸收谱学 · 样品前后两级电离室");
            pair("beam.nucleolab.heps13", "ID23 · Structural dynamics · pump and probe paths", "ID23 · 结构动力学 · 泵浦与探测双光路");
            pair("beam.nucleolab.scan0", "BL08U1-A · Soft X-ray microscope · vacuum stack", "BL08U1-A · 软 X 射线显微 · 真空镜柱");
            pair("beam.nucleolab.scan1", "BL13W1 · Imaging · camera and conversion screen", "BL13W1 · 成像 · 相机与转换屏");
            pair("beam.nucleolab.scan2", "BL14W1 · XAFS · stacked chamber readout", "BL14W1 · 吸收精细结构 · 多通道电离室读出");
            pair("beam.nucleolab.scan3", "BL14B1 · Diffraction · goniometer arm", "BL14B1 · 衍射 · 测角臂");
            pair("beam.nucleolab.scan4", "BL15U1 · Microfocus · mirror stages", "BL15U1 · 微聚焦 · 双镜调节架");
            pair("beam.nucleolab.scan5", "BL16B1 · SAXS · downstream aperture", "BL16B1 · 小角散射 · 末端光阑");
            pair("beam.nucleolab.scan6", "BL17U1 · Macromolecules · cold sample carousel", "BL17U1 · 大分子晶体学 · 低温样品转盘");
            pair("beam.nucleolab.scan7", "BL18 · Powder diffraction · tube bank", "BL18 · 通用粉末衍射 · 管阵列");
            pair("beam.nucleolab.scan8", "BL02 · Reflectometry · inclined detector arm", "BL02 · 多功能反射 · 斜置探测臂");
            pair("beam.nucleolab.scan9", "BL16 · Multiple physics · sample cryostat", "BL16 · 多物理谱仪 · 样品恒温器");
            pair("beam.nucleolab.scan10", "BL01 · SANS · segmented detector and axial beam stop", "BL01 · 小角中子散射 · 分区探测器与轴向挡束块");
            pair("beam.nucleolab.scan11", "BL05 · Inelastic scattering · disc chopper", "BL05 · 非弹性散射 · 圆盘斩波器");
            pair("beam.nucleolab.scan12", "BL13 · Neutron imaging · pixel screen", "BL13 · 能谱分辨中子成像 · 像素屏");
            pair("beam.nucleolab.scan13", "BL15 · High pressure · compact press", "BL15 · 高压中子衍射 · 多砧压力机");
            pair("beam.nucleolab.missing", "Check the missing or rotated section at %s, %s, %s.", "请检查坐标 %s、%s、%s 的缺件或朝向。");
            pair("beam.nucleolab.unloaded", "Section at %s, %s, %s is outside loaded chunks.", "坐标 %s、%s、%s 所在区块尚未加载。");
            pair("detector.nucleolab.carry.waiting", "No finished sample. Open the panel to check the run.", "暂无成品，请打开控制台检查进度。");
            pair("detector.nucleolab.carry.occupied", "Input occupied. The sample is still in your hand.", "进样位已占用，样品仍在手中。");
            pair("detector.nucleolab.carry.loaded", "Sample loaded. Open the panel to continue.", "已放入一份样品，请打开面板继续。");
            pair("detector.nucleolab.carry.polish", "Crystal collected. Right-click the optical polishing bench.", "晶锭已取出。手持晶锭右键光学抛光台。");
            pair("detector.nucleolab.carry.seal", "Polished sample collected. Right-click the glovebox.", "抛光件已取出。手持样品右键手套箱。");
            pair("detector.nucleolab.carry.fab", "Diamond wafer collected. Right-click the semiconductor fabrication bench.", "金刚石晶圆已取出。手持晶圆右键半导体加工台。");
            pair("command.nucleolab.neutral_beam", "Heating benches at %s, %s, %s. Use the injectors above the glazed tiles with an empty hand. The heads behind them are isolators.", "辅助加热展位已建于 %s，%s，%s。空手右键彩釉台上的注入器。后面的加热头可以隔离检修。");
            pair("nucleolab.heat.unloaded", "Load the section at %s before testing.", "请先加载 %s 处的展台区块。");
            pair("nucleolab.heat.isolated", "Heating head isolated at %s. Reset at the head.", "加热头已隔离，请到 %s 复位。");
            pair("nucleolab.heat.missing", "Missing or misaligned component at %s.", "%s 处缺件或朝向有误。");
            pair("nucleolab.heat.beam", "NBI • %s MV × 40 A = %s MW. At 50%% neutralization in this example, %s MW remains neutral and %s MW goes to the ion dump. ITER targets 16.5 MW per beam into plasma after losses. Crouch for 0.5 MV.", "中性束 • %s MV × 40 A = %s MW。教学示例取 50%% 中性化，得到中性束 %s MW，剩余离子收集器接收 %s MW。ITER 设计目标为计入损耗后每束入等离子体 16.5 MW。潜行试用 0.5 MV。");
            pair("nucleolab.heat.visit.laser_icf_nif", "NIF • The campus shows the target area. Preview the separate twin laser bays with %s", "NIF · 园内保留靶室。点击预览另址建造的双激光厅占地 %s");
            pair("nucleolab.heat.visit.craft_platform", "CRAFT • The campus shows test stations. Preview the separate winding and transfer shop with %s", "CRAFT · 园内保留试验台。点击预览另址建造的绕制与转运车间占地 %s");
            pair("nucleolab.heat.rf", "ICRH • Fully stripped helium-3 at %s T resonates at %s MHz. The antenna has four columns of six straps. ITER band 40–55 MHz. Crouch for 4.2 T.", "离子回旋 • 在 %s T 下，氦-3 裸核的回旋基频为 %s MHz。天线有 4 列，每列 6 条辐射带。ITER 工作频带为 40–55 MHz。潜行试用 4.2 T。");
            pair("beam.nucleolab.flash", "Measure resonance", "测量共振波长");
            pair("beam.nucleolab.aligned", "Orbit OK", "轨道对准");
            pair("beam.nucleolab.steer", "Realign", "重新对准");
            pair("beam.nucleolab.ready", "Predicted", "理论值");
            pair("beam.nucleolab.live", "Measured", "测量完成");
            pair("beam.nucleolab.fault", "Check assembly", "检查缺件");
            pair("beam.nucleolab.flash_tip", "Set total electron energy and align the orbit. The fixed-gap FLASH1 line uses the magnet array in slot 1. No Bragg crystal is needed.", "调整电子总能量并对准轨道。历史版 FLASH1 固定间隙波荡器使用首格磁阵列，无需布拉格晶体。");
            pair("beam.nucleolab.hfrs_tip", "Place a U-238 sample in the middle slot. Tune the rigidity to separate Sn-132. Empty the output before the next shot.", "将铀-238 样品放入中间槽，调节磁刚度分离锡-132。取出产物后才能再次实验。");
            pair("beam.nucleolab.array_tip", "Install the tile. Compare gamma and proton showers using the muon veto. Check the ED, MD and WCDA cross-section on site.", "装入闪烁片，开启 μ 子反符合，比较伽马与质子簇射。检查现场电磁探测器、μ 子探测器及水池剖面。");
            pair("beam.nucleolab.u_feed", "Insert U-238", "装入铀-238");
            pair("beam.nucleolab.take", "Collect Sn-132", "取出锡-132");
            pair("beam.nucleolab.reset", "Sn-132 · Reset Bρ", "锡-132 · 复位磁刚度");
            pair("beam.nucleolab.need_array", "Fit magnet array", "放入波荡器磁阵列");
            pair("beam.nucleolab.reading", "Measurement", "测量结果");
            pair("beam.nucleolab.preview", "Prediction", "理论预览");
            pair("beam.nucleolab.particle", "Tabletop cyclotron and scattering bench. Explore the vault with /nucleolab scale medical_cyclotron or the sector magnet with /nucleolab scale linac_ring.", "桌面回旋机与散射台。医用机房见 /nucleolab scale medical_cyclotron，分离扇形磁体见 /nucleolab scale linac_ring。");
            pair("mega.nucleolab.ssrf.btn_run", "Run Bragg Beamline", "启动波荡器单色光束线");
            pair("mega.nucleolab.ssrf.hint", "Undulators (K~1.2) emit coherent sharp harmonics 1000× brighter than Wigglers; XFEL SASE reaches 10³³ femtosecond brilliance!", "周期波荡器（K≈1.2）相干谐波亮度超扭摆器千倍；XFEL 自放大自发辐射更达 10³³ 飞秒级相干 X 射线！");
            pair("mega.nucleolab.onion.btn_run", "Reconstruct 6-Layer Event", "重建六层洋葱对撞事例");
            pair("mega.nucleolab.onion.hint", "Install Vertex SDD, GEM Tracker, Crystal ECAL, HCAL, 4 T Solenoid & Muon Chambers — missing any layer blinds its physics channel!", "装齐硅顶点、GEM 径迹、晶体 ECAL、强子 HCAL、4 T 超导螺线管与外层 μ 室——缺任一层都会令对应物理道失明！");
            pair("mega.nucleolab.deep.btn_run", "Acquire Deep Underground", "采集深地极低本底事例");
            pair("mega.nucleolab.deep.hint", "2400 m Jinping rock suppresses muons >10⁶×! JUNO uses 53 km baseline + Gd-157 IBD; PandaX uses low log10(S2/S1) to isolate WIMPs!", "2400 米岩层将宇宙线 μ 子压降百万倍！JUNO 借 53 km 基线与 Gd-157 捕捉反中微子；PandaX 靠低 S2/S1 区分暗物质核反冲！");
            pair("mega.nucleolab.rib.btn_run", "Trigger LHAASO / Separate RIB", "触发拉索事例 / 磁刚度分选");
            pair("mega.nucleolab.rib.hint", "LHAASO rejects >99.95% cosmic protons via muon-poor PeV gamma veto; HIAF tunes Bρ to isolate ¹³²Sn & fuse Fl-114 / Og-118!", "拉索 LHAASO 靠水切伦科夫贫 μ 否决剔除 99.95% 质子发现拍电子伏源；HIAF 精确调 Bρ 磁刚度分离双幻 ¹³²Sn 与超重 114/118 号元素！");
            pair("mega.nucleolab.status.csns_spallation_tof_diffraction_locked", "CSNS 20 K TOF Diffraction LOCKED!", "散裂中子源 20 K 冷中子 TOF 衍射锁定！");
            pair("mega.nucleolab.status.csns_missing_tungsten_target", "Mount Tungsten Spallation Target!", "请先装入水冷钨金属散裂靶！");
            pair("mega.nucleolab.status.csns_warm_unmoderated_fast_neutrons", "Moderator WARM — Load Cryo 20 K H₂!", "慢化器过热 — 请装入液氮/蓝冰启 20 K 液氢！");
            pair("mega.nucleolab.status.csns_raise_rcs_energy_1_6gev", "Raise RCS Proton Energy ≥ 1.0 GeV!", "请将快循环同步环能量调至 ≥ 1.0 GeV！");
            pair("mega.nucleolab.status.ssrf_heps_undulator_bragg_locked", "SSRF/HEPS Undulator Bragg LOCKED!", "同步辐射波荡器 Si(111) 布拉格衍射锁定！");
            pair("mega.nucleolab.status.xfel_sase_femtosecond_coherent_locked", "XFEL SASE 10³³ Femtosecond LOCKED!", "XFEL 自由电子激光 10³³ 飞秒相干光锁定！");
            pair("mega.nucleolab.status.ssrf_missing_undulator_array", "Install Undulator Magnet Array!", "请装入同步辐射永磁波荡器阵列！");
            pair("mega.nucleolab.status.ssrf_si111_monochromator_misaligned", "Align Si(111) Bragg Monochromator!", "请校准双晶 Si(111) 布拉格单色器！");
            pair("mega.nucleolab.status.ssrf_wiggler_broad_continuum_switch_undulator", "Wiggler Broad Spectrum — Switch Undulator!", "扭摆器连续谱偏宽 — 切换波荡器获高亮度！");
            pair("mega.nucleolab.status.onion_all_6_layers_heremetically_reconstructed", "All 6 Onion Layers RECONSTRUCTED!", "六层洋葱探测器全密封精确重建成功！");
            pair("mega.nucleolab.status.onion_partial_channel_reconstructed", "Partial Layers — Install All 6 for Full σ/m!", "部分通道重建 — 补齐全部六层达最佳分辨！");
            pair("mega.nucleolab.status.onion_missing_4t_solenoid_no_momentum", "MISSING 4 T Solenoid — No p_T Curvature!", "缺 4 T 超导螺线管 — 无法测带电粒子动量！");
            pair("mega.nucleolab.status.onion_missing_crystal_ecal_blind_to_photons", "MISSING Crystal ECAL — Blind to H→γγ!", "缺闪烁晶体电磁量能器 — 无法测希格斯双光子！");
            pair("mega.nucleolab.status.onion_missing_muon_or_tracker_for_z0", "MISSING Muon / GEM Tracker for Z⁰→μμ!", "缺外层 μ 室或 GEM 径迹层 — 无法测 Z⁰ 双 μ！");
            pair("mega.nucleolab.status.onion_missing_hcal_or_btag_vertex", "MISSING HCAL / Silicon Vertex for Top!", "缺强子量能器或硅顶点层 — 无法测顶夸克！");
            pair("mega.nucleolab.status.juno_reactor_neutrino_oscillation_locked", "JUNO 53 km ν̄_e Oscillation LOCKED!", "江门 JUNO 53 km 反应堆反中微子振荡锁定！");
            pair("mega.nucleolab.status.juno_empty_20kt_acrylic_sphere", "Fill 20-kt Sphere with LSC Vial!", "请装入液闪瓶注满 20,000 吨有机玻璃球！");
            pair("mega.nucleolab.status.underground_too_shallow_cosmic_muon_flood", "TOO SHALLOW! Cosmic Muon Flood — Dig Deeper!", "岩层太浅！宇宙线 μ 子淹没信号，请加深覆盖！");
            pair("mega.nucleolab.status.juno_add_gd157_for_delayed_neutron_tag", "Load Gd-157 Sample for Delayed IBD Tag!", "请装入 Gd-157 样品捕获延迟中子信号！");
            pair("mega.nucleolab.status.juno_set_53km_oscillation_minimum", "Tune Baseline to ~53 km Oscillation Min!", "请将反应堆基线调至 ~53 km 振荡极小点！");
            pair("mega.nucleolab.status.pandax_wimp_nr_band_separated", "PandaX WIMP Nuclear Recoil SEPARATED!", "锦屏 PandaX 成功分离低 S2/S1 核反冲暗物质带！");
            pair("mega.nucleolab.status.pandax_electronic_recoil_background_rejected", "ER γ/β Background Rejected (>99.5%)!", "高 S2/S1 电子反冲本底已剔除 (>99.5%)！");
            pair("mega.nucleolab.status.pandax_fill_liquid_xe136_tpc", "Load Liquid Xe-136 Bottle into TPC!", "请向双相时间投影室注入超高纯液氙-136！");
            pair("mega.nucleolab.status.pandax_drift_extraction_field_off", "Enable Dual-Phase S2 Extraction Field!", "请开启气液双相 S2 电致发光漂移电场！");
            pair("mega.nucleolab.status.lhaaso_pevatron_gamma_source_locked", "LHAASO PeVatron Gamma LOCKED!", "拉索 LHAASO 锁定银河系拍电子伏 γ 源！");
            pair("mega.nucleolab.status.lhaaso_need_more_scintillator_tiles", "Load ≥4 LHAASO Scintillator Tiles!", "请装入至少 4 块拉索塑料闪烁体阵列模块！");
            pair("mega.nucleolab.status.lhaaso_enable_muon_veto_to_reject_protons", "Enable Water Cherenkov Muon Veto!", "请开启地下缪子水切伦科夫否决剔除质子！");
            pair("mega.nucleolab.status.lhaaso_hadronic_proton_shower_rejected", "Muon-Rich Proton Shower REJECTED!", "富 μ 子宇宙线质子簇射已成功剔除！");
            pair("mega.nucleolab.status.hiaf_doubly_magic_sn132_isolated", "Doubly-Magic ¹³²Sn (Z=50,N=82) ISOLATED!", "磁刚度分选出双幻数奇异核 ¹³²Sn (Z=50,N=82)！");
            pair("mega.nucleolab.status.hiaf_flerovium_114_synthesized", "Flerovium Fl-289 (Z=114) SYNTHESIZED!", "成功合成稳定岛 114 号超重元素鈇 Fl-289！");
            pair("mega.nucleolab.status.hiaf_oganesson_118_synthesized", "Oganesson Og-294 (Z=118) SYNTHESIZED!", "成功合成元素周期表 118 号超重元素鿫 Og-294！");
            pair("mega.nucleolab.status.hiaf_load_doubly_magic_ca48_beam", "Load Doubly-Magic ⁴⁸Ca Ion Capsule!", "合成超重元素须装入双幻数 ⁴⁸Ca 离子束源！");
            pair("mega.nucleolab.status.hiaf_tune_magnetic_rigidity_brho", "Tune Magnetic Rigidity Bρ to Match A/Z!", "请微调磁刚度 Bρ 对准目标奇异核质荷比！");
            pair("command.nucleolab.megascience_park",
                    "Five Non-Fusion Megascience Facilities Park built! Explore CSNS Spallation Source & SSRF/HEPS XFEL (left), 1:1 6-Layer Onion Collider Hall (center), and CJPL JUNO/PandaX Deep Lab & LHAASO/HIAF Observatory (right) at %s, %s, %s.",
                    "五大非聚变大科学装置园区已建成！左翼 CSNS 散裂中子源与 SSRF/HEPS 同步辐射光源、中区 1:1 六层洋葱对撞机探测器大厅、右翼锦屏/江门 JUNO & PandaX 深地实验室与拉索 LHAASO/HIAF 观测站，中心位于 %s，%s，%s！");

            // 9.0.0 Ultimate Edition: Closed Fuel Cycle, Containment, Materials PIE, Forensics & Interdisciplinary Nuclear Science (WP-68..WP-73)
            pair("item.nucleolab.uf6_cylinder", "Uranium Hexafluoride (UF₆) Feed Cylinder", "六氟化铀 (UF₆) 离心级联钢瓶");
            pair("item.nucleolab.tbp_solvent_reagent", "30% TBP / Kerosene PUREX Extractant", "30% 磷酸三丁酯 (TBP) PUREX 萃取剂");
            pair("item.nucleolab.recycled_mox_pellet", "PUREX-Recycled MOX Fuel Pellet", "PUREX 后处理再生 MOX 燃料芯块");
            pair("item.nucleolab.ki_iodide_tablet", "Potassium Iodide (KI) Thyroid Blocking Tablet", "碘化钾 (KI) 甲状腺稳定性碘防护片");
            pair("item.nucleolab.irradiated_alloy_coupon", "Irradiated Nuclear Structural Alloy Coupon", "反应堆辐照结构合金试样 (dpa)");
            pair("item.nucleolab.forensic_seized_sample", "IAEA Sealed Nuclear Forensic Sample", "IAEA 核保障查获取证未知样品");
            pair("item.nucleolab.ancient_fossil_specimen", "Ancient Zircon / Basalt / Archaeological Specimen", "古锆石 / 火山岩 / 考古碳测年标本");
            pair("item.nucleolab.tmr_radhard_chip", "Aerospace TMR Radiation-Hardened Chip", "航天三模冗余抗辐照加固芯片 (TMR)");
            pair("block.nucleolab.fuel_cascade_purex_bench", "UF₆ Cascade, PUREX MOX & Geological Vault Station", "UF₆ 离心级联、PUREX 闭环与深地处置站");
            pair("block.nucleolab.containment_safety_console", "Double Containment Safety & 3×3 Core Loading Console", "双层安全壳纵深防御与堆芯换料优化台");
            pair("block.nucleolab.materials_pie_hotcell", "Nuclear Materials dpa & PIE Inspection Hot Cell", "核材料辐照损伤 (dpa) 与 PIE 检验热室");
            pair("block.nucleolab.nuclear_forensics_bench", "IAEA Nuclear Forensics & Safeguards Bench", "IAEA 核取证与核保障溯源分析台");
            pair("block.nucleolab.dating_astrophysics_lab", "Radiometric Dating & Nuclear Astrophysics Lab", "同位素地质测年与核天体物理实验室");
            pair("block.nucleolab.aerospace_ndt_bench", "Aerospace Heavy-Ion SEE & Dual-Beam X/n NDT Bench", "航天单粒子抗辐照 (SEE) 与双束工业无损检测台");
            pair("ult.nucleolab.fuel.mode_0", "Stage: UF₆ SWU Cascade ↻", "阶段：UF₆ 离心级联 SWU ↻");
            pair("ult.nucleolab.fuel.mode_1", "Stage: PUREX TBP → MOX ↻", "阶段：PUREX 闭环提 MOX ↻");
            pair("ult.nucleolab.fuel.mode_2", "Stage: 100-kyr Granite Vault ↻", "阶段：万年深地花岗岩库 ↻");
            pair("ult.nucleolab.fuel.btn_run", "Execute Fuel Cycle Step", "执行闭合核燃料循环步骤");
            pair("ult.nucleolab.fuel.hint", "UF₆ cascades conserve F·x_f = P·x_p + W·x_w; PUREX TBP recovers >99.5% U/Pu into MOX; 500 m Granite + Cu + Bentonite isolates HLW for 100 kyr!", "UF₆ 级联严格守恒并计算分离功 SWU；PUREX 回收 >99.5% U/Pu 制 MOX；500 m 深地花岗岩+铜罐+膨润土万年剂量 <0.01 mSv/a！");
            pair("ult.nucleolab.safe.btn_run", "Run Safety / Core Drill", "执行安全演练 / 堆芯优化");
            pair("ult.nucleolab.safe.hint", "PAR catalytic recombiners burn H₂ with ZERO AC power; KI blocks >95% I-131 thyroid uptake; Low-Leakage + Gd-157 flattens F_q < 1.32!", "非能动氢复合器 PAR 零断电消氢；碘片 KI 阻断 >95% I-131；低泄漏换料 + Gd-157 可燃毒物将功率峰因子压至 F_q < 1.32！");
            pair("ult.nucleolab.pie.btn_run", "Inspect Irradiated Alloy", "执行热室材料 PIE 检验");
            pair("ult.nucleolab.pie.hint", "Neutron displacements (dpa) embrittle Carbon Steel & swell 316SS — only nano-oxide ODS Steel & SiC/SiC survive >90 dpa fast/fusion walls!", "中子离位损伤（dpa）令碳钢脆变、316 钢空洞肿胀——唯有纳米氧化物 ODS 钢与 SiC/SiC 复合材料能扛住 >90 dpa 快堆/聚变第一壁！");
            pair("ult.nucleolab.for.btn_run", "Submit IAEA Forensic Report", "提交 IAEA 核保障溯源报告");
            pair("ult.nucleolab.for.hint", "Combine HPGe enrichment, Th-230/U-234 purification age & Pu-240 neutron multiplicity to verify peaceful vs illicit nuclear materials!", "综合 HPGe 丰度、Th-230/U-234 放射年代与 Pu-240 中子多重性计数，精准溯源查获核材料来源与年龄！");
            pair("ult.nucleolab.astro.btn_run", "Measure Clock / Stellar Origin", "测定同位素年龄 / 恒星起源");
            pair("ult.nucleolab.astro.hint", "C-14 dates archaeology (~3.8 ka), K-Ar dates volcanoes (~145 Ma), U-Pb zircon dates Earth (~4.46 Ga); Supernova Ni-56 & r-process forged heavy elements!", "¹⁴C 测考古、K-Ar 测火山、U-Pb 锆石测地球 44.6 亿年；超新星 ⁵⁶Ni 与中子星并合 r-过程锻造宇宙重元素！");
            pair("ult.nucleolab.ndt.btn_run", "Fire SEE Ion / Dual-Beam NDT", "发射重离子 SEE / 双束无损照相");
            pair("ult.nucleolab.ndt.hint", "Commercial CMOS latches up (SEL) under cosmic ions while TMR Rad-Hard survives; X-rays see steel cracks while Thermal Neutrons see WATER inside thick steel!", "普通芯片在宇宙重离子下翻转闩锁，航天三模冗余 TMR 稳健存活；X 射线看钢焊缝裂纹，热中子照相则穿透厚钢清晰看到内部水道！");
            pair("ult.nucleolab.status.fuel9_uf6_cascade_swu_balanced", "UF₆ Cascade SWU BALANCED!", "UF₆ 离心级联物料与 SWU 平衡通过！");
            pair("ult.nucleolab.status.fuel9_load_uf6_feed_cylinder", "Load UF₆ Feed Cylinder in Slot 1!", "请向槽 1 装入 UF₆ 离心级联钢瓶！");
            pair("ult.nucleolab.status.fuel9_invalid_cascade_assays", "Invalid Product/Tails Assay!", "产品/贫料丰度参数无效！");
            pair("ult.nucleolab.status.fuel9_purex_mox_closed_cycle_complete", "PUREX >99.5% U/Pu → MOX RECOVERED!", "PUREX 回收 >99.5% 铀钚产出 MOX 闭环成功！");
            pair("ult.nucleolab.status.fuel9_load_spent_fuel_for_purex", "Load Cooled Spent Fuel in Slot 1!", "请向槽 1 装入已冷却乏燃料组件！");
            pair("ult.nucleolab.status.fuel9_load_tbp_extractant", "Load 30% TBP Reagent in Slot 2!", "请向槽 2 装入 30% TBP 萃取剂！");
            pair("ult.nucleolab.status.fuel9_start_pulse_extraction_column", "Enable PUREX Pulse Extraction Column!", "请启动 PUREX 脉冲萃取塔！");
            pair("ult.nucleolab.status.fuel9_tune_hno3_acidity_3_5m", "Tune HNO₃ Acidity to 3.5 M!", "请将硝酸酸度调至 3.5 M 窗口！");
            pair("ult.nucleolab.status.fuel9_100kyr_geological_repository_safe", "100-kyr Deep Granite Vault SAFE (<0.01 mSv/a)!", "500 米深地花岗岩库 10 万年剂量安全合格！");
            pair("ult.nucleolab.status.fuel9_vitrify_hlw_first", "Vitrify HLW into Borosilicate Glass First!", "须先将高放废液玻璃固化！");
            pair("ult.nucleolab.status.fuel9_seal_cu_canister_and_bentonite", "Seal Copper Canister + Bentonite Clay!", "须加装耐蚀铜罐与膨润土缓冲层！");
            pair("ult.nucleolab.status.fuel9_dig_500m_deep_granite", "Too Shallow! Need ≥450 m Deep Granite!", "埋深过浅！需 ≥450 米稳定深地花岗岩！");
            pair("ult.nucleolab.status.safe9_defense_in_depth_passive_safe", "Defense-in-Depth SBO SAFE (H₂ < 4%)!", "断电纵深防御演练通过（氢气 < 4%）！");
            pair("ult.nucleolab.status.safe9_h2_deflagration_risk_enable_par", "H₂ > 10% HAZARD! Enable Passive PAR!", "氢气超 10% 爆燃风险！请启用非能动消氢 PAR！");
            pair("ult.nucleolab.status.safe9_overpressure_enable_passive_prhr", "Containment Overpressure! Enable PRHR!", "安全壳超压！请启用非能动余热排出 PRHR！");
            pair("ult.nucleolab.status.safe9_arm_molten_core_catcher", "Arm Passive Core Catcher!", "请启用堆芯熔融物捕集器！");
            pair("ult.nucleolab.status.safe9_issue_ki_thyroid_blocking", "Load KI Iodide Tablets for Thyroid Block!", "请装入碘化钾 (KI) 甲状腺防护片！");
            pair("ult.nucleolab.status.safe9_core_loading_fq_flattened", "Core Loading Flattened (F_q = 1.24 < 1.35)!", "3×3 堆芯功率展平合格（F_q = 1.24）！");
            pair("ult.nucleolab.status.safe9_fq_hot_spot_too_high", "HOT SPOT F_q = 1.74! Switch Pattern!", "中心热点超标（F_q = 1.74）！请切低泄漏方案！");
            pair("ult.nucleolab.status.safe9_add_gd157_burnable_poison", "Add Gd₂O₃ Burnable Poison Pattern!", "请切换含 Gd₂O₃ 可燃毒物换料方案！");
            pair("ult.nucleolab.status.safe9_insert_gd157_sample_for_poison", "Load Gd-157 Sample in Slot 2!", "请在槽 2 装入 Gd-157 样品作为可燃毒物！");
            pair("ult.nucleolab.status.pie9_gen4_fusion_alloy_survived_high_dpa", "ODS / SiC SURVIVED >80 dpa Exposure!", "ODS 钢 / SiC 复合材料扛住 >80 dpa 强辐照！");
            pair("ult.nucleolab.status.pie9_material_integrity_qualified", "Alloy Integrity Qualified at Moderate dpa", "合金在当前中子离位剂量下保持完整");
            pair("ult.nucleolab.status.pie9_zircaloy_steam_oxidation_h2_burst", "ZIRCALOY >1150 K Zr-H₂O Oxidation!", "锆合金超 1150 K 发生剧烈水蒸气产氢氧化！");
            pair("ult.nucleolab.status.pie9_dbtt_brittle_fracture_failed", "FAILED: Severe DBTT Brittle Fracture!", "失效：中子辐照致韧脆转变温度飙升脆断！");
            pair("ult.nucleolab.status.pie9_severe_void_swelling_failed", "FAILED: >10% Void Swelling Distortion!", "失效：空洞肿胀超 10% 引发构件畸变！");
            pair("ult.nucleolab.status.pie9_exceeded_alloy_dpa_limit", "FAILED: Exceeded Alloy dpa Lifetime!", "失效：超过该核级合金的 dpa 辐照寿命！");
            pair("ult.nucleolab.status.for9_iaea_safeguards_case_solved", "IAEA Safeguards Forensic Case SOLVED!", "IAEA 核保障取证溯源案件告破！");
            pair("ult.nucleolab.status.for9_forensic_origin_mismatch", "Mismatch — Re-check U-235/Pu-240/Age!", "判定不符 — 请核对丰度、年龄与中子多重性！");
            pair("ult.nucleolab.status.for9_run_hpge_enrichment_first", "Run HPGe Enrichment Analysis First!", "请先完成 HPGe 同位素丰度分析！");
            pair("ult.nucleolab.status.for9_run_pu240_neutron_multiplicity", "Run Pu-240 Passive Neutron Multiplicity!", "请启用 Pu-240 被动中子多重性计数！");
            pair("ult.nucleolab.status.for9_measure_th230_u234_age", "Measure Th-230/U-234 Purification Age!", "请测定 Th-230/U-234 纯化放射年代！");
            pair("ult.nucleolab.status.astro9_radiometric_age_locked", "Radiometric Clock Age LOCKED!", "放射性同位素绝对年龄测定锁定！");
            pair("ult.nucleolab.status.astro9_load_ancient_specimen", "Load Ancient Fossil / Zircon Specimen!", "请装入古锆石 / 火山岩 / 考古标本！");
            pair("ult.nucleolab.status.astro9_stellar_origin_verified", "Stellar Nucleosynthesis Origin VERIFIED!", "宇宙元素恒星核合成路径验证完成！");
            pair("ult.nucleolab.status.ndt9_tmr_radhard_mission_survived", "TMR Rad-Hard Chip SURVIVED Cosmic Ions!", "三模冗余 TMR 抗辐照芯片扛住重离子轰击！");
            pair("ult.nucleolab.status.ndt9_commercial_chip_sel_latchup_burnout", "SEL LATCHUP BURNOUT! Install TMR Chip!", "单粒子闩锁烧毁！请换装 TMR 抗辐照芯片！");
            pair("ult.nucleolab.status.ndt9_commercial_chip_seu_bitflip", "SEU Bit-Flip Error! Install TMR Chip!", "单粒子位翻转故障！请换装 TMR 抗辐照芯片！");
            pair("ult.nucleolab.status.ndt9_xray_steel_weld_crack_resolved", "X/γ Ray Resolved Steel Weld Crack!", "X/γ 射线清晰成像厚钢焊缝内部裂纹！");
            pair("ult.nucleolab.status.ndt9_neutron_low_steel_contrast_use_xray", "Switch to X/γ Ray for Steel Weld Cracks!", "钢焊缝裂纹请切换 X/γ 射线获得高对比度！");
            pair("ult.nucleolab.status.ndt9_neutron_sees_water_inside_steel", "Thermal Neutron Imaged WATER in Thick Steel!", "热中子照相穿透厚钢清晰成像内部水道！");
            pair("ult.nucleolab.status.ndt9_xray_blind_to_water_inside_steel", "X-Ray BLIND to Water Inside Steel — Use Neutron!", "X 射线被厚钢遮挡看不见水 — 请切热中子束！");
            pair("command.nucleolab.nuclear_city",
                    "NucleoLab 9.0.0 Ultimate Nuclear Science City built! Explore Closed Fuel Cycle & Double Containment (left), PIE Materials Hot Cell & IAEA Forensics (center), and Radiometric Dating / Astrophysics & Aerospace SEE / Dual-Beam NDT (right) at %s, %s, %s.",
                    "《核理视界 9.0.0 终极版》综合核科学城已建成！左翼闭合燃料循环与纵深防御安全壳、中区核材料 dpa PIE 热室与 IAEA 核取证、右翼地质测年/核天体物理与航天 SEE/双束工业无损检测，中心位于 %s，%s，%s！");
            new FrontierTranslations(chinese, this::add).addAll();
            new ScreenUiTranslations(chinese, this::add).addAll();
            new ScreenControlsTranslations(chinese, this::add).addAll();
            new MedicineTranslations(chinese, this::add).addAll();
            new NobelTranslations(chinese, this::add).addAll();
            new QuantumTranslations(chinese, this::add).addAll();
            new AppliedTranslations(chinese, this::add).addAll();
            new CentennialTranslations(chinese, this::add).addAll();
            new HistoryTranslations(chinese, this::add).addAll();
            new PrecisionTranslations(chinese, this::add).addAll();
            new CosmosTranslations(chinese, this::add).addAll();
            new EngFrontierTranslations(chinese, this::add).addAll();
            new Grand20Translations(chinese, this::add).addAll();
            new QuantumBioTranslations(chinese, this::add).addAll();
            new Civ22Translations(chinese, this::add).addAll();
            pair("block.nucleolab.science_lectern", "Nuclear Science Lectern", "核理科学讲台");
            pair("block.nucleolab.mist_lab", "Dry Ice Track Lab", "干冰云室 · 径迹辨认");
            pair("block.nucleolab.geiger_desk", "Geiger Shielding Desk", "盖革屏蔽演示桌");
            pair("block.nucleolab.science_board", "Nuclear Science Blackboard", "核理问答黑板");
            pair("block.nucleolab.village_boiler", "Old Village Coal Boiler", "老旧村庄燃煤锅炉");
            pair("block.nucleolab.coal_generator", "Coal-Fired Thermal Generator", "燃煤火力发电机");
            pair("block.nucleolab.climate_observatory", "Carbon & Climate Observatory", "大气碳与气候监测站");
            pair("block.nucleolab.induction_furnace", "Clean Induction Furnace", "清洁感应电炉");
            pair("block.nucleolab.graphite_kiln", "Nuclear Graphitization Kiln", "核电高温石墨化炉");
            pair("block.nucleolab.district_grid", "District Heat Substation", "核能区域供热配电站");
            pair("block.nucleolab.dac_tower", "Nuclear DAC Tower", "核能直接空气碳捕集塔");
            pair("block.nucleolab.stored_carbonate", "Sequestered Carbonate", "碳酸盐碳封存块");
            pair("item.nucleolab.carbon_analyzer", "Carbon & PM2.5 Analyzer", "碳足迹与 PM2.5 检测仪");
            pair("item.nucleolab.nuclear_graphite", "Nuclear-Grade Graphite", "核级超纯石墨");
            pair("item.nucleolab.ore_compass", "Nuclear Ore Compass", "核矿脉定位罗盘");
            pair("item.nucleolab.power_blueprint", "Shielding & Power Blueprint", "屏蔽与核电蓝图卷轴");
            pair("entity.minecraft.villager.nucleolab.mentor", "Nuclear Science Mentor", "核科学导师");
            pair("guide.nucleolab.tab.climate", "Climate", "气候");
            pair("climate.nucleolab.size", "Site %s × %s × %s · X/Z (%s, %s) to (%s, %s)", "占地 %s × %s × %s · X/Z 从 (%s, %s) 至 (%s, %s)");
            pair("climate.nucleolab.welcome", "Use the cloud lab, Geiger desk and board. Scan the boiler. Return empty-handed at 2 and 4 credits. Hold an emerald to trade.", "依次操作云室、盖革桌、问答黑板，用检测仪扫描锅炉。满 2、4 分空手找导师领奖，手持绿宝石交易。");
            pair("climate.nucleolab.rank0", "Research Intern", "实习研究员");
            pair("climate.nucleolab.rank1", "Junior Researcher", "初级研究员");
            pair("climate.nucleolab.rank2", "Senior Researcher", "高级研究员");
            pair("climate.nucleolab.credits", "%s · %s / 4 research credits", "%s · 研究学分 %s / 4");
            pair("climate.nucleolab.track_q", "Short, thick, straight track. Right-click for alpha or sneak-click for beta.", "云室里有短粗直迹。右键选 α，潜行右键选 β。");
            pair("climate.nucleolab.track_ok", "Alpha particles ionize densely and usually leave short, thick tracks.", "α 粒子电离密集，常留下短粗径迹。");
            pair("climate.nucleolab.quiz_q", "Which reactor part slows fast neutrons? Click for a control rod or sneak-click for a moderator.", "哪种堆件使快中子减速？右键选控制棒，潜行右键选慢化剂。");
            pair("climate.nucleolab.quiz_ok", "Moderators slow neutrons. Control rods mainly absorb them.", "慢化剂减慢中子，控制棒主要吸收中子。");
            pair("climate.nucleolab.meter_q", "Use the desk without shielding first.", "请先普通右键记录无遮挡读数。");
            pair("climate.nucleolab.unshielded", "Model count 100. Sneak-click the desk empty-handed or holding the counter to insert lead. Clear your offhand.", "γ 教学计数 100。副手留空，主手空手或拿计数器，潜行右键桌面插入铅板。");
            pair("climate.nucleolab.shielded", "With lead · %s of 100 counts remain. Model values only.", "加铅屏蔽后，100 个计数剩 %s 个。此为教学示值。");
            pair("climate.nucleolab.gift", "Village award · industrial supplies and 12 emeralds.", "村庄改造奖 · 工业补给和 12 颗绿宝石。");
            pair("climate.nucleolab.status", "%s ppm · +%s °C · %s (model)", "%s ppm · +%s °C · %s（教学模型）");
            pair("climate.nucleolab.report", "%s ppm · local PM2.5 index %s · %s · %s hot sources nearby", "%s ppm · 本区块 PM2.5 指数 %s · %s · 附近 %s 处热源");
            pair("climate.nucleolab.source", "%s at %s", "%s 位于 %s");
            pair("climate.nucleolab.scan", "Use the carbon analyzer here. A nearby powered substation can replace coal heat.", "用碳足迹检测仪扫描。附近的核能配电站可替代燃煤供暖。");
            pair("climate.nucleolab.boiler", "Old boiler · 50 g per second in the model. Connect district heat within 32 blocks.", "旧锅炉教学排放每秒 50 克。在 32 格内接入核能配电站。");
            pair("climate.nucleolab.power", "Sneak-use the analyzer on a nuclear turbine, then use it on this machine within 128 blocks. Both chunks must be loaded.", "潜行用检测仪点核电汽轮机，再点 128 格内的本机。两端区块都需加载，汽轮机需有余电。");
            pair("climate.nucleolab.wired", "Turbine selected at %s. Use the analyzer on a consumer.", "已选汽轮机 %s，用检测仪点击用电设备。");
            pair("climate.nucleolab.linked", "Linked. The turbine supplies spare FE while loaded.", "接线成功。汽轮机加载时向此设备输送余电。");
            pair("climate.nucleolab.unit", "%s FE · In %s · Out %s · %s ticks. Empty hand collects. Sneak to return inputs.", "%s FE · 输入 %s · 输出 %s · 已加工 %s 刻。空手取成品，潜行空手退料。");
            pair("climate.nucleolab.district", "District heat is on. Visit the mentor for your reward and check the lectern for village services.", "核能供热已启动。回访导师领奖，到讲台查看村庄其他服务。");
            pair("climate.nucleolab.no_boiler", "No loaded village boiler within 32 blocks.", "32 格内没有已加载的村庄锅炉。");
            pair("climate.nucleolab.select", "Seeking %s. Right-click to scan.", "切换至 %s，右键扫描矿脉。");
            pair("climate.nucleolab.missing_salt", "No natural %s within 96 loaded blocks. Scan near the surface in a desert or badlands.", "已加载的 96 格内未找到天然%s。去沙漠或恶地，在地表附近扫描。");
            pair("climate.nucleolab.missing_shore", "No natural %s within 96 loaded blocks. Scan the shallow beds of rivers or beaches.", "已加载的 96 格内未找到天然%s。到河道或海滩浅层扫描。");
            pair("climate.nucleolab.missing", "No natural %s within 96 loaded blocks. Dig deeper or sneak-use to cycle seven ores.", "已加载的 96 格内未找到天然%s。向下探索，潜行右键切换七类矿。");
            pair("climate.nucleolab.ore", "%s · %s · %s blocks · turn %s° (+ right, − left)", "%s · %s · 距离 %s 格 · 转向 %s°（正右负左）");
            pair("climate.nucleolab.plan", "Shield the dry side with lead. See Notebook → Plans for the pool layers. On its heat exchanger place a steam turbine, then the furnace.", "干侧用铅屏蔽。在手札蓝图页对照池式堆分层图。换热器旁接蒸汽轮机，轮机旁放感应炉。");
            pair("climate.nucleolab.stage0", "Clear sky", "清净蓝天");
            pair("climate.nucleolab.stage1", "Light haze", "轻度雾霾");
            pair("schoolui.nucleolab.mentor.title", "Nuclear Science Mentor", "核科学导师 · 研究指导");
            pair("schoolui.nucleolab.podium.title", "Village Science Lectern", "村庄科学讲台");
            pair("schoolui.nucleolab.track.title", "Classroom Cloud Lab", "教学云室 · 径迹观察");
            pair("schoolui.nucleolab.meter.title", "Geiger Shielding Desk", "盖革屏蔽实验桌");
            pair("schoolui.nucleolab.board.title", "Nuclear Q&A Blackboard", "核理启蒙问答黑板");
            pair("schoolui.nucleolab.close", "Close", "关闭");
            pair("schoolui.nucleolab.team_tag", "Team · %s", "团队 · %s");
            pair("schoolui.nucleolab.task.track", "1. Cloud Chamber Track", "1. 云室径迹识别");
            pair("schoolui.nucleolab.task.meter", "2. Geiger Lead Shielding", "2. 盖革铅板屏蔽");
            pair("schoolui.nucleolab.task.board", "3. Reactor Moderator Quiz", "3. 反应堆慢化剂问答");
            pair("schoolui.nucleolab.task.boiler", "4. Scan Coal Boiler", "4. 扫描村庄燃煤锅炉");
            pair("schoolui.nucleolab.mentor.syllabus", "Research Credits (4 Tasks)", "研究学分进度（四项必修）");
            pair("schoolui.nucleolab.mentor.guide_head", "Mentor Guidance", "导师指引");
            pair("schoolui.nucleolab.mentor.guide_body", "Complete the 4 classroom tasks to earn research credits, claim starter tools & nuclear blueprints at 0 / 2 / 4 credits, or trade with emeralds.", "完成左侧四项核科学入门实验即可累积研究学分，在 0 / 2 / 4 学分时点击下方按钮领取工具与核电蓝图，也可直接开启绿宝石交易。");
            pair("schoolui.nucleolab.mentor.claim", "Claim Stage Supplies", "领取当前阶段物资");
            pair("schoolui.nucleolab.mentor.trade", "Open Emerald Trade", "打开绿宝石交易");
            pair("schoolui.nucleolab.podium.overview", "Campus Curriculum & Village Progress", "校园课程总览与村庄科学等级");
            pair("schoolui.nucleolab.podium.hint", "Use the Cloud Lab, Geiger Desk, and Q&A Board around the classroom, then scan the village coal boiler with the Carbon Analyzer.", "依次体验教室里的教学云室、盖革屏蔽桌与问答黑板，并用碳足迹检测仪扫描村庄燃煤锅炉即可拿满 4 学分。");
            pair("schoolui.nucleolab.track.legend", "Gold: short & thick  |  Cyan: thin & curved  |  Dashed: weakly ionizing", "金线：短粗直迹 ｜ 青线：细长弯曲 ｜ 虚线：穿透强电离弱");
            pair("schoolui.nucleolab.track.question_head", "Track Identification", "径迹识别问题");
            pair("schoolui.nucleolab.track.question_body", "Which particle ionizes most densely and leaves a short, thick, straight track?", "哪种粒子电离最密集，在云室中留下短而粗的直线径迹？");
            pair("schoolui.nucleolab.track.opt_alpha", "α  Alpha Particle", "α  阿尔法粒子");
            pair("schoolui.nucleolab.track.opt_beta", "β  Beta Particle", "β  贝塔粒子");
            pair("schoolui.nucleolab.track.opt_gamma", "γ  Gamma Photon", "γ  伽马光子");
            pair("schoolui.nucleolab.meter.reading", "Gamma Count: %s / 100", "γ 教学计数：%s / 100");
            pair("schoolui.nucleolab.meter.note", "Lead (high Z) strongly attenuates gamma rays via photoelectric & Compton effects.", "高原子序数的铅板可显著衰减 γ 射线（光电效应与康普顿散射）。");
            pair("schoolui.nucleolab.meter.step_head", "Shielding Experiment", "屏蔽对照步骤");
            pair("schoolui.nucleolab.meter.step_body", "First record the unshielded count (also grants a Geiger Counter), then insert the lead plate to observe attenuation.", "先测量无屏蔽本底读数（首次附赠盖革计数器），再点击插入铅板观察计数骤降。");
            pair("schoolui.nucleolab.meter.btn_raw", "Measure Unshielded (100)", "无屏蔽测量（领盖革仪）");
            pair("schoolui.nucleolab.meter.btn_lead", "Insert Lead Shield (Pb)", "插入铅板屏蔽对照");
            pair("schoolui.nucleolab.board.screening", "Health Screening Risk: %s  (Model Simulation)", "健康初筛游戏风险分：%s（科普教学模拟）");
            pair("schoolui.nucleolab.board.quiz_head", "Reactor Physics Quiz", "反应堆物理问答");
            pair("schoolui.nucleolab.board.quiz_body", "Which reactor component slows fast neutrons down to thermal energies?", "哪种反应堆核心部件用于将快中子减速为热中子？");
            pair("schoolui.nucleolab.board.opt_rod", "Control Rod", "控制棒");
            pair("schoolui.nucleolab.board.opt_mod", "Moderator", "慢化剂");
            pair("schoolui.nucleolab.board.btn_screen", "Health Screening", "执行健康初筛");
            pair("schoolui.nucleolab.fb.ready", "Click a button to interact.", "点击按钮即可直接互动。");
            pair("schoolui.nucleolab.fb.claimed", "Stage supplies delivered to your inventory!", "当前阶段的科研物资已发放至背包！");
            pair("schoolui.nucleolab.fb.nothing_new", "All supplies for your current credit tier are already claimed.", "当前学分阶段的物资已全部领取，继续完成实验可解锁下一阶段。");
            pair("schoolui.nucleolab.fb.track_wrong", "Not quite — look for the short, thick, straight track caused by heavy, doubly-charged particles.", "再想想：质量大、带双电荷、电离最密集的粒子才会留下短粗直迹。");
            pair("schoolui.nucleolab.fb.unshielded", "Unshielded count recorded: 100. Now insert the lead shield!", "已记录无屏蔽计数 100（首次已发放盖革仪），请点击插入铅板对照。");
            pair("schoolui.nucleolab.fb.quiz_wrong", "Control rods absorb neutrons to regulate power. Which part slows them down?", "控制棒主要用于吸收中子控制功率，让快中子减速的是另一种部件哦。");
            pair("schoolui.nucleolab.fb.screened", "Health screening updated! Check your risk score above.", "已完成健康初筛，上方风险分已刷新。");
            pair("schoolui.nucleolab.meter.energy", "Stored Energy", "当前储能");
            pair("stationui.nucleolab.progress", "Process Progress", "加工 / 施工进度");
            pair("stationui.nucleolab.water", "Coolant / Water", "冷却水 / 液位");
            pair("stationui.nucleolab.fuel", "Fuel Reserve", "燃料余量");
            pair("stationui.nucleolab.enclosure", "Enclosure Integrity", "舱体完整性");
            pair("stationui.nucleolab.peak", "Gamma Photopeak", "γ 全能峰位");
            pair("stationui.nucleolab.gamma_dose", "Ambient Gamma Rate", "环境 γ 剂量率");
            pair("stationui.nucleolab.take_out", "Collect Output", "取出成品");
            pair("stationui.nucleolab.return_in", "Return Input", "退回原料");
            pair("stationui.nucleolab.eject_source", "Eject Source", "取出放射源");
            pair("stationui.nucleolab.link_boiler", "Link Boiler", "接入锅炉供热");
            pair("stationui.nucleolab.arm_anchor", "Arm Anchor", "布防区块锚");
            pair("stationui.nucleolab.cancel_job", "Cancel Build", "撤销施工");
            pair("stationui.nucleolab.flash_fire", "Fire FLASH Pulse", "发射 FLASH 脉冲");
            pair("stationui.nucleolab.rescan", "Rescan", "重新采样");
            pair("stationui.nucleolab.refresh", "Refresh", "刷新状态");
            pair("item.nucleolab.quest_book", "NucleoLab Quest Book", "《核理视界》任务书");
            pair("quest.nucleolab.key", "Open NucleoLab Quest Book", "打开核理任务书");
            pair("quest.nucleolab.short", "Quests", "任务书");
            pair("quest.nucleolab.title", "NucleoLab Guided Quests", "核理视界 · 新手与科技任务书");
            pair("quest.nucleolab.book.tip1", "Step-by-step survival guide: what to build next & why (Hotkey: J)", "一步步引导你现在该做什么、先造哪台机器（快捷键：J）");
            pair("quest.nucleolab.book.tip2", "Click any target item inside to open its 3×3 crafting recipe (Hotkey: R)", "书内可直接点击目标物品查看 3×3 合成表（快捷键：R）");
            pair("quest.nucleolab.overall", "Progress %s / %s", "总进度 %s / %s");
            pair("quest.nucleolab.btn_recipes", "Recipes (R)", "合成表 (R)");
            pair("quest.nucleolab.btn_scan", "Check Bag", "检测背包");
            pair("quest.nucleolab.btn_view_craft", "View 3×3 Crafting Recipe", "查看 3×3 合成表与配方");
            pair("quest.nucleolab.btn_claim", "Claim Quest Reward", "领取任务奖励");
            pair("quest.nucleolab.btn_claimed", "Reward Claimed", "奖励已领取");
            pair("quest.nucleolab.btn_check", "Check Inventory / Complete", "检测背包并提交完成");
            pair("quest.nucleolab.sec_do", "What To Do Now", "现在该做什么");
            pair("quest.nucleolab.sec_why", "Why Build This", "为什么要做它");
            pair("quest.nucleolab.sec_reward", "Reward", "任务奖励");
            pair("quest.nucleolab.state.done", "Completed", "已完成");
            pair("quest.nucleolab.state.claim", "Claim Reward!", "可领奖励");
            pair("quest.nucleolab.state.next", "Next Step", "推荐下一步");
            pair("quest.nucleolab.state.todo", "Upcoming", "待解锁");
            pair("quest.nucleolab.ch.ch1", "Detection", "启蒙与探测");
            pair("quest.nucleolab.ch.ch2", "First Power", "核电入门");
            pair("quest.nucleolab.ch.ch3", "Zero Carbon", "零碳工业");
            pair("quest.nucleolab.ch.ch4", "Mega Plants", "建造师与核电");
            pair("quest.nucleolab.ch.ch5", "Med & Specs", "谱仪与核医学");
            pair("quest.nucleolab.ch.ch6", "Accelerators", "加速器与科考");
            pair("quest.nucleolab.ch.ch7", "Fusion & Space", "聚变与空间站");
            pair("quest.nucleolab.q_notebook.title", "Open Your Field Guide", "启程：翻开手札与任务书");
            pair("quest.nucleolab.q_notebook.do", "Press J anytime to open this Quest Book, or press R to browse every 3×3 crafting recipe. Visit a Village Nuclear School to meet your Mentor!", "随时按 J 打开本任务书，按 R 随时查所有 3×3 合成表。顺路找一座村庄核能学校拜访核科学导师吧！");
            pair("quest.nucleolab.q_notebook.why", "Follow the gold 'Next Step' nodes chapter by chapter—you will never feel lost about which machine to build next.", "跟着金色「推荐下一步」节点逐章推进，每一步都有明确目标、合成表直达和实用物资奖励。");
            pair("quest.nucleolab.q_geiger.title", "Craft a Geiger Counter", "制作盖革计数器");
            pair("quest.nucleolab.q_geiger.do", "Click 'View 3×3 Crafting Recipe' below to craft a Geiger Counter, or claim one free at the Village School Geiger Desk.", "点击下方「查看 3×3 合成表」合成盖革计数器，或在村庄学校的盖革屏蔽实验桌免费领取一支。");
            pair("quest.nucleolab.q_geiger.why", "Radiation is invisible—holding a Geiger Counter displays live µSv/h dose rate and warns you before approaching hot sources.", "辐射看不见摸不着，手持盖革计数器能实时读出剂量率并滴答报警，是接触一切核装置的必备护身工具。");
            pair("quest.nucleolab.q_lead.title", "Smelt Lead Shielding", "准备铅屏蔽块");
            pair("quest.nucleolab.q_lead.do", "Mine Galena ore underground, smelt it into Lead Blocks, and keep several on hand for radiation shielding.", "去地下开采方铅矿并冶炼成铅块，留存几块用于搭建屏蔽墙和后续核装置防护。");
            pair("quest.nucleolab.q_lead.why", "High-atomic-number lead dramatically attenuates gamma rays and is required around reactors, hot cells, and medical bays.", "铅的原子序数高，是阻挡 γ 射线的核心屏蔽材料，反应堆干侧、热室与放疗舱都离不开它。");
            pair("quest.nucleolab.q_cloud.title", "Build a Cloud Chamber", "搭建实验云室");
            pair("quest.nucleolab.q_cloud.do", "Craft and place a Cloud Chamber, cool it with ice/snow beneath, and watch real α, β, and cosmic-ray muon tracks appear!", "合成并放置云室，在下方放冰/雪制冷后即可亲眼看见 α、β 和宇宙线 μ 子留下的实时三维径迹。");
            pair("quest.nucleolab.q_cloud.why", "Seeing ionizing tracks teaches particle charge & mass intuitively and unlocks early experimental credits.", "直观认识带电粒子径迹特征，并完成第一批核物理核心实验学分。");
            pair("quest.nucleolab.q_fuel.title", "Prepare LEU Fuel & Rods", "制备低浓铀燃料柱");
            pair("quest.nucleolab.q_fuel.do", "Craft Low-Enriched Uranium (LEU) Fuel Columns and Control Rod Assemblies for your first research reactor core.", "查看合成表制作低浓铀燃料柱（LEU）与控制棒组件，为你的第一座研究堆准备堆芯。");
            pair("quest.nucleolab.q_fuel.why", "Fuel columns supply fission neutrons while control rods absorb excess neutrons to keep k_eff safely at 1.000.", "燃料柱提供裂变热源，控制棒吸收多余中子把 k_eff 稳在 1.000 临界点。");
            pair("quest.nucleolab.q_pool.title", "Build a Pool Research Reactor", "建造池式研究堆");
            pair("quest.nucleolab.q_pool.do", "Craft the Pool Reactor Controller, assemble the water-filled pool around your fuel & control rods, and gently withdraw rods to go critical!", "合成池式研究堆主控，按手札蓝图砌好水池并放入燃料与控制棒，缓慢提棒即可点亮切伦科夫蓝光！");
            pair("quest.nucleolab.q_pool.why", "Your first real nuclear heat source—completely zero-carbon, with visible blue Cherenkov glow and SCRAM safety interlocks.", "这是你第一座真正零碳运行的核反应堆，自带切伦科夫蓝光与紧急停堆保护。");
            pair("quest.nucleolab.q_exchanger.title", "Connect a Heat Exchanger", "接入热交换器");
            pair("quest.nucleolab.q_exchanger.do", "Craft a Heat Exchanger, place it next to your Pool Reactor Controller, and fill it with a Water Bucket.", "合成热交换器贴着池式堆主控摆放，并右键倒入水桶作为二回路工质。");
            pair("quest.nucleolab.q_exchanger.why", "Transfers thermal MW from the reactor core into steam without letting radioactive primary water enter your turbine.", "将堆芯热功率安全导出为蒸汽，同时隔离一回路水，是核电发电的必经桥梁。");
            pair("quest.nucleolab.q_turbine.title", "Generate Clean Nuclear FE", "接入蒸汽轮机发电");
            pair("quest.nucleolab.q_turbine.do", "Place a Steam Turbine adjacent to the Heat Exchanger to convert steam into steady FE/t clean electricity!", "把蒸汽轮机贴着热交换器摆放，即可持续输出清洁稳定的 FE/t 核电，告别烧煤发电！");
            pair("quest.nucleolab.q_turbine.why", "Powers your entire zero-carbon industrial workshop, village district heating, and advanced scientific instruments.", "为你后续的感应炉、碳捕集塔、村庄零碳供暖与精密仪器提供源源不断的清洁电力。");
            pair("quest.nucleolab.q_analyzer.title", "Wire Clean Power with Analyzer", "使用碳足迹检测仪接线");
            pair("quest.nucleolab.q_analyzer.do", "Craft or claim the Carbon Analyzer. Sneak-click a running Steam Turbine, then click any zero-carbon consumer within 128 blocks to link power.", "使用碳足迹检测仪：潜行右键运行中的蒸汽轮机，再右键 128 格内的用电机器即可远程接线供电；还能扫描燃煤锅炉。");
            pair("quest.nucleolab.q_analyzer.why", "Measures local CO₂/PM2.5 emissions and distributes clean nuclear surplus power cleanly across your base.", "既能排查高污染燃煤热源，又能把核电余电直接配送给工业机器与村庄配电站。");
            pair("quest.nucleolab.q_furnace.title", "Build a Zero-Carbon Furnace", "建造零碳感应炉");
            pair("quest.nucleolab.q_furnace.do", "Craft an Induction Furnace and wire it to nuclear power—smelts ores faster than coal with 0 CO₂ and bonus clean-refining yield!", "合成感应炉并接入核电——烧矿速度比煤炭快得多，零碳排放且有 10% 清洁精炼额外产出概率！");
            pair("quest.nucleolab.q_furnace.why", "Replaces smoky coal furnaces so your world stays clear-sky and your villagers stay healthy.", "彻底替代冒烟的煤炭熔炉，让世界保持清净蓝天、降低气候恶化与雾霾风险。");
            pair("quest.nucleolab.q_grid.title", "Convert Village Coal Heating", "建造核能区域配电站");
            pair("quest.nucleolab.q_grid.do", "Place a District Heating Substation within 32 blocks of a village Coal Boiler, supply clean power, and click 'Link Boiler' in its GUI.", "在村庄燃煤锅炉 32 格内放置核能配电站并供电，点开界面点击「接入锅炉供热」即可改造成零碳供暖！");
            pair("quest.nucleolab.q_grid.why", "Turns a smoky coal village into a thriving Zero-Carbon Science Town with upgraded villager trades and bonuses.", "把旧燃煤村升级为零碳科学小镇，解锁更优村民交易与小镇科学荣誉。");
            pair("quest.nucleolab.q_dac.title", "Capture Atmospheric CO₂ (DAC)", "建造直接空气碳捕集塔");
            pair("quest.nucleolab.q_dac.do", "Craft a Direct Air Capture (DAC) Tower and power it with clean nuclear FE (or HTGR heat for 3× speed) to mineralize CO₂ into carbonate.", "合成直接空气碳捕集塔（DAC）并接入核电（靠近高温气冷堆可享 3 倍加速），将大气 CO₂ 矿化封存！");
            pair("quest.nucleolab.q_dac.why", "Actively lowers global atmospheric CO₂ ppm and reverses warming from earlier coal burning.", "主动降低大气 CO₂ 浓度，逆转前期烧煤造成的温室升温与生态惩罚。");
            pair("quest.nucleolab.q_table.title", "Train Villager Engineers", "制作核工程绘图台");
            pair("quest.nucleolab.q_table.do", "Craft an Engineering Drafting Table & Work Order, place it near an unemployed villager to train a Nuclear Construction Engineer!", "合成核工程绘图台并放在无业成年村民旁，即可将村民转职为「核工程建造师」，再配合委派板指派施工。");
            pair("quest.nucleolab.q_table.why", "Large 1:1 nuclear facilities are built by trained Villager Engineers—keeping them healthy and protected becomes vital!", "大型真实比例核装置由建造师村民负责建造，他们也是你基地最重要的科研伙伴。");
            pair("quest.nucleolab.q_cannon.title", "Deploy a Blueprint Cannon", "建造蓝图施工炮");
            pair("quest.nucleolab.q_cannon.do", "Craft a Blueprint Cannon, select a hologram blueprint in your Field Notebook, assign a Villager Engineer, and supply materials & FE.", "合成蓝图施工炮，用手札选好全息蓝图并委派建造师、补足材料与电力，就能自动逐层施工建出宏伟核设施！");
            pair("quest.nucleolab.q_cannon.why", "Automates multi-thousand-block 1:1 nuclear megastructures without placing every single block by hand.", "告别手动一块块搭几千格建筑，轻松建出机械动力级别的巨型核工程装置。");
            pair("quest.nucleolab.q_plant.title", "Commission a Gen-III/IV Plant", "建造大型主力核电站");
            pair("quest.nucleolab.q_plant.do", "Craft the Plant Reactor Controller and construct a PWR, BWR, CANDU, HTGR, MSR, or Sodium Fast Reactor for industrial-scale power.", "合成大型反应堆主控，按蓝图建造压水堆、沸水堆、重水堆、高温气冷堆、钍基熔盐堆或钠冷快堆！");
            pair("quest.nucleolab.q_plant.why", "Unlocks massive clean FE/t output, high-temperature hydrogen production, online isotope breeding, and closed fuel cycles.", "支撑主力电网、高温制氢、在线生产医用同位素与快堆增殖闭式燃料循环。");
            pair("quest.nucleolab.q_pylon.title", "Build High-Voltage Transmission", "架设高压输电铁塔");
            pair("quest.nucleolab.q_pylon.do", "Craft Lattice HV Pylons & Substations to string catenary power lines across long distances to your mines and science towns.", "合成高压输电铁塔与升降压变电站，架设带自然弧垂的架空高压线，把核电送往远方矿区与科学小镇。");
            pair("quest.nucleolab.q_pylon.why", "Delivers firm main-grid power across chunks with minimal transmission loss and molten-salt peak shaving.", "实现跨区块远距离低损耗输电与熔盐双罐调峰，构建真正的核能电网。");
            pair("quest.nucleolab.q_hpge.title", "Build an HPGe Gamma Spectrometer", "搭建高纯锗 HPGe 谱仪");
            pair("quest.nucleolab.q_hpge.do", "Craft the HPGe Cryostat Controller and cool the ultra-pure germanium crystal to cryogenic temperatures for razor-sharp gamma spectra.", "合成高纯锗液氮杜瓦主控并深度制冷，获得能量分辨率最高的顶级 γ 能谱探测能力。");
            pair("quest.nucleolab.q_hpge.why", "Identifies trace isotopes accurately and signs calibration certificates needed for clinical radiopharmaceuticals.", "能精准区分复杂混合核素，并完成核药放行和计量校准所需的高精度能谱标定。");
            pair("quest.nucleolab.q_riid.title", "Craft a Handheld RIID Spectrometer", "制作手持 γ 能谱仪");
            pair("quest.nucleolab.q_riid.do", "Craft the Handheld Gamma Spectrometer, install a calibrated scintillation probe, and right-click to open its portable spectrum GUI!", "合成便携式手持 γ 能谱仪（RIID），装入校准好的闪烁体探头后右键即可弹出便携能谱界面，随时识别野外核素。");
            pair("quest.nucleolab.q_riid.why", "Far beyond a Geiger counter—identifies exact isotopes and keV peaks in the field during exploration or emergencies.", "比普通盖革管强得多：不仅报剂量，还能在野外直接报出核素名称与 γ 全能峰位。");
            pair("quest.nucleolab.q_radon.title", "Install Radon Exhaust Ventilation", "安装主动排氡通风机组");
            pair("quest.nucleolab.q_radon.do", "Craft an Active Sub-Slab Radon Exhaust Fan and power it inside basements, mines, and villager homes to keep radon well below 100 Bq/m³.", "合成主动排氡通风机组并通电装在地下室、矿洞或村民住宅内，把室内氡气浓度压低到安全线以下。");
            pair("quest.nucleolab.q_radon.why", "Prevents lung cancer risk for both players and valuable Villager Engineers working underground.", "从源头预防氡气致癌风险，保护你自己和宝贵的核工程建造师村民不生病停工。");
            pair("quest.nucleolab.q_flash.title", "Build a FLASH Radiotherapy Suite", "搭建 FLASH 毫秒放疗舱");
            pair("quest.nucleolab.q_flash.do", "Craft and assemble the 19-block FLASH Therapy Suite (plus Clinic Desk & PET/CT). Right-click its GUI to fire millisecond pulses & cure patients!", "合成并摆放 19 格一体成型的 FLASH 超高剂量率放疗舱（配合诊桌与 PET/CT），点开控制台即可发射毫秒脉冲治愈病灶！");
            pair("quest.nucleolab.q_flash.why", "Protects and cures sick villagers & players—turning nuclear medicine into a life-saving pillar of your survival world.", "让核医学在生存里真正救死扶伤，把患病停工的建造师治好并护送返岗。");
            pair("quest.nucleolab.q_cyclotron.title", "Build a Particle Cyclotron", "搭建回旋加速器");
            pair("quest.nucleolab.q_cyclotron.do", "Craft the Cyclotron and accelerate charged beams onto target capsules to produce short-lived medical isotopes like F-18 and Ac-225.", "合成回旋加速器并轰击靶盒，亲手生产 F-18、Ac-225 等半衰期极短的临床核医学同位素。");
            pair("quest.nucleolab.q_cyclotron.why", "Supplies the raw radioactive targets needed by your Hot Cell and Clinical Nuclear Medicine Center.", "为热室化学分离与核医学肿瘤诊疗提供不可或缺的医用同位素源头。");
            pair("quest.nucleolab.q_hotcell.title", "Process Isotopes in a Hot Cell", "建造负压铅玻璃热室");
            pair("quest.nucleolab.q_hotcell.do", "Craft the Hot Cell Workstation, maintain negative-pressure HEPA & closed lead glass, and safely release QC-verified radiopharmaceuticals.", "合成铅玻璃热室工作站，保持负压 HEPA 通风与铅玻璃闭合，远程机械手安全分离并放行临床核药。");
            pair("quest.nucleolab.q_hotcell.why", "Demonstrates real ALARA radiation protection while turning raw irradiated targets into usable medical vials.", "还原真实核药房 ALARA 辐射防护规范，将辐照靶件安全转化为合格核药。");
            pair("quest.nucleolab.q_rover.title", "Assemble the Nuclear Survey Rover", "组装「巡迹号」核能科考车");
            pair("quest.nucleolab.q_rover.do", "Craft the Rover Kit (and Sounder Icebreaker Kit for oceans), load an RTG power cell, and drive smoothly across extreme biomes!", "合成「巡迹号」双座科考车套件（海洋探索可做「澄海号」破冰艇），装上核电池模块即可丝滑驰骋冰原、沙漠与深海！");
            pair("quest.nucleolab.q_rover.why", "Carries both you and Villager Engineers safely across dangerous terrain—and supports mobile transect surveys & core drilling.", "双座载具既能带你野外勘探钻孔，又能安全护送患病建造师往返核医学中心。");
            pair("quest.nucleolab.q_xfel.title", "Commission SHINE Free-Electron Laser", "建造 SHINE 飞秒自由电子激光");
            pair("quest.nucleolab.q_xfel.do", "Craft the XFEL Console and assemble the superconducting undulator beamline to record femtosecond molecular movies & upgrade materials.", "合成 XFEL 控制台并搭建超导波荡器束线，拍摄飞秒级分子电影并完成尖端核药与材料升级。");
            pair("quest.nucleolab.q_xfel.why", "Represents fourth-generation light source megascience and grants powerful late-game scientific upgrades.", "体验第四代光源大科学装置，产出高阶科研成果与博物馆珍藏展品。");
            pair("quest.nucleolab.q_tokamak.title", "Ignite a Teaching Tokamak", "点亮教学托卡马克");
            pair("quest.nucleolab.q_tokamak.do", "Craft the Tokamak Controller, supply deuterium-tritium fuel and strong toroidal magnetic fields, and climb the Lawson triple-product curve!", "合成托卡马克主控，注入氘氚燃料并拉升环形约束磁场，沿劳森判据曲线突破聚变点火门槛！");
            pair("quest.nucleolab.q_tokamak.why", "Teaches magnetic confinement fusion physics and prepares you for full-scale ITER/EAST/W7-X megaprojects.", "掌握磁约束聚变物理核心，为下一代人造太阳大装置打好基础。");
            pair("quest.nucleolab.q_fusion.title", "Build a Full-Scale Fusion Facility", "建造大尺度聚变科学装置");
            pair("quest.nucleolab.q_fusion.do", "Craft the Fusion Facility Controller and assemble ITER, EAST, SPARC, or W7-X stellarator magnetic confinement halls.", "合成聚变大科学装置主控，依托建造师建成 ITER、EAST、SPARC 或 W7-X 仿星器等真实比例磁约束实验堆！");
            pair("quest.nucleolab.q_fusion.why", "Delivers immense clean fusion energy and anchors the pinnacle of terrestrial nuclear engineering.", "解锁人类终极清洁能源——可控核聚变发电与稳态长脉冲等离子体控制。");
            pair("quest.nucleolab.q_drill.title", "Pass IAEA Defense-in-Depth Drills", "通过纵深防御核安全演练");
            pair("quest.nucleolab.q_drill.do", "Craft the Emergency Drill Console and complete all 5 nuclear safety drill scenarios (LOCA, station blackout, etc.) to earn S-rank medals!", "合成核安全演练主控，顺利处置断电、失水等五大纵深防御应急工况，赢取 S 级荣誉勋章陈列进科学博物馆！");
            pair("quest.nucleolab.q_drill.why", "Museum honor wings grant real permanent team bonuses—including +8% power output and enhanced research efficiency.", "博物馆荣誉展区会为全团队提供实打实的永久增益（如发电收益提升与科研效率加成）。");
            pair("quest.nucleolab.q_orbital.title", "Launch the Nuclear Orbital Station", "建成星海核舟空间站");
            pair("quest.nucleolab.q_orbital.do", "Craft the Orbital Station Console and construct the rotating nuclear-powered ring station for microgravity crystal growth & GRB astronomy!", "合成空间站主控，建成配备核动力舱、散热翼与离子推进器的圆环空间站，开展微重力单晶生长与伽马暴深空观测！");
            pair("quest.nucleolab.q_orbital.why", "The grand finale of NucleoLab—combining space nuclear power, aerospace crystals, and astrophysics.", "《核理视界》的终极里程碑：以核能点亮星海，生长出地面无法企及的完美航天单晶！");
            pair("recipeui.nucleolab.key", "Open Crafting & Recipe Browser", "打开核理合成表图鉴");
            pair("recipeui.nucleolab.short", "Recipes", "合成表");
            pair("recipeui.nucleolab.title", "NucleoLab 3×3 Recipe & Process Browser", "核理合成表 · 3×3 合成与机器工序图鉴");
            pair("recipeui.nucleolab.search", "Search item...", "搜索物品名...");
            pair("recipeui.nucleolab.scope.mod", "NucleoLab", "仅核理视界");
            pair("recipeui.nucleolab.scope.all", "All Items", "全部物品");
            pair("recipeui.nucleolab.count", "%s craftable items", "共 %s 项可查配方");
            pair("recipeui.nucleolab.back", "← Back", "← 返回");
            pair("recipeui.nucleolab.mode.craft", "Recipe", "查看合成");
            pair("recipeui.nucleolab.mode.uses", "Uses", "查看用途");
            pair("recipeui.nucleolab.shaped", "3×3 Shaped Crafting", "工作台有序合成");
            pair("recipeui.nucleolab.shapeless", "Shapeless Crafting", "工作台无序合成");
            pair("recipeui.nucleolab.cooking", "Smelting · %s s", "熔炉 / 高炉冶炼 · %s 秒");
            pair("recipeui.nucleolab.stonecut", "Stonecutting", "切石机加工");
            pair("recipeui.nucleolab.process_meta", "Machine Process · %s FE · %s ticks", "核理机器工序 · %s FE · %s 刻");
            pair("recipeui.nucleolab.no_recipe", "No direct crafting recipe found. Try obtaining it from mining, village school mentors, or checking Uses.", "暂无直接合成配方：可通过挖矿、村庄学校导师领取/交易，或点上方「查看用途」了解关联工艺。");
            pair("recipeui.nucleolab.no_uses", "This item is a final equipment or trophy with no downstream crafting uses.", "该物品为成品仪器或荣誉展品，暂不作为其他配方的原料。");
            pair("recipeui.nucleolab.click_tip", "Tip: Click any ingredient in the 3×3 grid to view its recipe! Scroll to flip pages.", "提示：点击 3×3 格子里的任意原料即可继续套娃查它的合成表！滚轮可翻页。");
            pair("quest.nucleolab.btn_list", "← List", "← 目录");
            pair("quest.nucleolab.btn_detail", "Detail →", "详情 →");
            pair("recipeui.nucleolab.tab_catalog", "← Items", "← 目录");
            pair("recipeui.nucleolab.tab_recipe", "Recipe →", "配方 →");
            pair("schoolui.nucleolab.meter.tab_std", "Standard", "标准实验");
            pair("schoolui.nucleolab.meter.tab_chal", "Lead Mystery", "谁动了铅板");
            pair("schoolui.nucleolab.meter.tab_chal_armed", "Mystery ●", "挑战待破 ●");
            pair("schoolui.nucleolab.meter.standby", "Gamma Count: Standby", "γ 教学计数：待测");
            pair("schoolui.nucleolab.fb.shielded_first", "Lead count %s recorded! Now measure Unshielded (100) to finish the baseline comparison for credit.", "已测得铅屏蔽读数 %s！请再点一次「无屏蔽测量」完成对照即可获学分。");
            pair("schoolui.nucleolab.fb.unshielded_credited", "Unshielded baseline 100 recorded! Both measurements complete — shielding credit awarded!", "已测得无屏蔽本底 100！两组对照齐全，铅板屏蔽学分已授予！");
            pair("schoolui.nucleolab.chal.title", "Challenge: Who Moved the Lead?", "高阶挑战：谁动了铅板？");
            pair("schoolui.nucleolab.chal.desc", "Chamber veiled, reading dropped to 7. Lead plate inserted or source lowered? One retest only!", "遮罩下读数降为 7：是插了铅板，还是调低了源强？仅限清空复测一次！");
            pair("schoolui.nucleolab.chal.rule", "Clear the shield slot once: back to 100 = Lead; still 7 = Weak Source.", "控制变量法：清空屏蔽槽测一次——回 100 为铅板，仍是 7 为降源。");
            pair("schoolui.nucleolab.chal.shroud", "? HIDDEN ?", "? 遮罩隐藏 ?");
            pair("schoolui.nucleolab.chal.slot_empty", "Empty", "槽已空");
            pair("schoolui.nucleolab.chal.low_src", "Source 7%", "源强 7%");
            pair("schoolui.nucleolab.chal.wins", "Solved Rounds: %s", "累计破案：%s 局");
            pair("schoolui.nucleolab.chal.btn_solo", "Start Solo Mystery", "单人随机出题");
            pair("schoolui.nucleolab.chal.btn_set_lead", "Co-op: Lead", "暗设：铅板");
            pair("schoolui.nucleolab.chal.btn_set_src", "Co-op: Low γ", "暗设：降源");
            pair("schoolui.nucleolab.chal.btn_retest", "Clear Slot & Retest (1×)", "清空屏蔽槽复测（仅 1 次）");
            pair("schoolui.nucleolab.chal.btn_guess_lead", "Verdict: Lead", "判断：铅板");
            pair("schoolui.nucleolab.chal.btn_guess_src", "Verdict: Source", "判断：降源");
            pair("schoolui.nucleolab.fb.chal_ready", "Start a Solo Mystery, or let a teammate secretly set Lead or Low Source!", "点击「单人随机出题」，或请队友暗中二选一设题来考考你！");
            pair("schoolui.nucleolab.fb.chal_armed", "Chamber veiled — reading is 7! Clear the shield slot once to test your hypothesis.", "遮罩已合上，读数跌至 7！点击「清空屏蔽槽复测」执行唯一一次对照。");
            pair("schoolui.nucleolab.fb.chal_coop_set", "Secret setup armed! Let your teammate open this desk and solve it.", "已暗中布好机关！现在让队友打开这张实验桌来破案吧。");
            pair("schoolui.nucleolab.fb.chal_retest_high", "Slot cleared → reading jumped back to 100! Now submit your verdict.", "清空屏蔽槽后读数跳回 100！现在提交你的物理判断吧。");
            pair("schoolui.nucleolab.fb.chal_retest_low", "Slot cleared → reading stayed at %s! Now submit your verdict.", "清空屏蔽槽后读数仍停留在 %s！现在提交你的物理判断吧。");
            pair("schoolui.nucleolab.fb.chal_win_lead", "Correct! Clearing the slot restored 100 — proving lead shielding attenuated the beam (+15 XP).", "破案成功！清空槽位后读数恢复 100，确证刚才插入了铅板（+15 经验）。");
            pair("schoolui.nucleolab.fb.chal_win_source", "Correct! Empty slot stayed at 7 — proving source intensity was lowered (+15 XP).", "破案成功！空槽仍读 7，排除了屏蔽干扰，确证是源强被调低了（+15 经验）。");
            pair("schoolui.nucleolab.fb.chal_miss_lead", "Missed! The hidden cause was Lead Shielding — emptying the slot restores 100.", "答错啦！真相是插入了铅板——清空屏蔽槽就能让读数回到 100。");
            pair("schoolui.nucleolab.fb.chal_miss_source", "Missed! The hidden cause was Lowered Source — emptying the slot still reads 7.", "答错啦！真相是源强被调低——即使清空屏蔽槽读数依然是 7。");
            pair("westui.nucleolab.entry_btn", "WEST 60s", "WEST 挑战");
            pair("westui.nucleolab.title", "Know When to Stop · WEST 2,322 s Challenge", "破纪录的那次停机 · WEST 60 秒挑战");
            pair("westui.nucleolab.best", "Best: %s", "纪录：%s");
            pair("westui.nucleolab.role.solo", "Solo Split", "单人同屏");
            pair("westui.nucleolab.role.duration", "Watch Pulse", "盯稳态时长");
            pair("westui.nucleolab.role.cooling", "Watch Cooling", "看冷却余量");
            pair("westui.nucleolab.btn_start", "Start 60 s WEST Deuterium Discharge", "启动 60 秒 WEST 氘等离子体挑战");
            pair("westui.nucleolab.btn_stop", "Controlled Stop (Preserve Record)", "主动停机（保住本次时长）");
            pair("westui.nucleolab.btn_stop_now", "STOP NOW! Hold 2 s More or Save?", "冷却预警！再撑两秒，还是现在停？");
            pair("westui.nucleolab.btn_jump_warn", "Jump to Warn", "跳至预警点");
            pair("westui.nucleolab.btn_retry", "Run Again", "再来一轮");
            pair("westui.nucleolab.card_duration", "Steady Deuterium Plasma Pulse", "氘等离子体稳态时长");
            pair("westui.nucleolab.west_eq", "WEST 2026 Eq.: %s / 2,322 s", "等效 WEST 脉宽：%s / 2,322 秒");
            pair("westui.nucleolab.rf_heat", "RF Heating: %s MW (≥1.8 steady)", "射频加热：%s MW（≥1.8 稳态）");
            pair("westui.nucleolab.pfus_wall", "P_fus %s MW  |  Wall %s MW", "聚变 %s MW ｜ 壁插耗电 %s MW");
            pair("westui.nucleolab.pnet", "Net Electrical: %s MW", "净电功率：%s MW");
            pair("westui.nucleolab.idle_brief", "CEA WEST (2026-12-10) held D plasma for 2,322 s and stopped deliberately as cooling neared its limit. Tune RF MW (−0.5/+0.5) and hit Stop before 0%!", "2026 年 12 月 10 日法国 WEST 维持氘等离子体 2,322 秒并在冷却逼近极限时主动停机。调节加热功率，赶在冷却归零前果断停机！");
            pair("westui.nucleolab.steady_ok", "Steady discharge active! Lower MW saves cooling; higher MW lifts P_fus faster.", "稳态维持中！降功率可省冷却余量，升功率提高聚变但散热压力剧增。");
            pair("westui.nucleolab.steady_paused", "RF < 1.8 MW: steady clock paused while cooling load eases.", "功率低于 1.8 MW：稳态计时暂停，偏滤器热负荷暂缓。");
            pair("westui.nucleolab.card_cooling", "Active Divertor Cooling Margin", "偏滤器主动冷却余量");
            pair("westui.nucleolab.margin_val", "Margin: %s%%", "冷却余量：%s%%");
            pair("westui.nucleolab.divertor_temp", "Water-Cooled PFC: %s °C / 260 °C", "主动水冷靶板：%s °C / 260 °C");
            pair("westui.nucleolab.alarm_standby", "Status: Ready for Discharge", "状态：待命就绪");
            pair("westui.nucleolab.alarm_nominal", "Cooling Nominal — Hold Steady", "冷却充裕 — 保持稳态运行");
            pair("westui.nucleolab.alarm_amber", "AMBER WARN (<35%): Thermal Drift Rising!", "黄色预警（<35%）：冷却余量加速下降！");
            pair("westui.nucleolab.alarm_red", "CRITICAL (<18%): Stop Soon or Trip!", "红色临界（<18%）：随时触发保护急停！");
            pair("westui.nucleolab.dilemma", "Co-op: one watches Duration, partner watches Cooling — either Stop key works!", "双人可分工盯时长与冷却，任一端（含主控停机键）均可主动停机！");
            pair("westui.nucleolab.verdict_stop", "Grade %s · Controlled Stop! Preserved %s s (≈ %s s WEST)", "评级 %s · 主动停机保住 %s 秒（等效 WEST %s 秒）");
            pair("westui.nucleolab.verdict_trip", "PROTECTION TRIP at %s s — Record Lost! Scrub Replay Below", "触发热保护急停（运行 %s 秒）— 未保住纪录，回放查找错过预警");
            pair("westui.nucleolab.lesson_headline", "Compare the curves: Long Steady Pulse ≠ Net Electricity Generation", "对比双曲线：稳态维持得久，不等于净发电多");
            pair("westui.nucleolab.legend_steady", "— Cyan: Steady (0–60 s)", "— 青线：稳态时长");
            pair("westui.nucleolab.legend_cool", "— Gold/Red: Cooling %", "— 金/红线：冷却余量");
            pair("westui.nucleolab.legend_net", "— Magenta: Net Power (MW)", "— 紫线：净电功率");
            pair("westui.nucleolab.replay_row", "t=%ss | Steady %ss | Cool %s%% | P_fus %s MW | Net %s MW", "t=%s秒 ｜ 稳态 %s秒 ｜ 冷却 %s%% ｜ 聚变 %s MW ｜ 净电 %s MW");
            pair("westui.nucleolab.missed_warn", "Missed alerts: Amber (<35%%) at t=%ss, Critical (<18%%) at t=%ss. Click plot or 'Jump to Warn'!", "回放提示：黄色预警出现在第 %s 秒，红色临界在第 %s 秒。点击曲线或「跳至预警点」复盘最佳停机时机！");
            pair("westui.nucleolab.lesson_body", "Even as deuterium steady duration climbs toward 2,322 s, wall-plug RF & cryo power stay far above D-D fusion output (Net < 0 MW). Click the plot to replay!", "即使氘等离子体稳态时长一路攀升至等效 2,322 秒，射频加热与低温壁插耗电仍远高于聚变产出（净电恒负）。点击曲线任意处可逐秒回放！");
            pair("climate.nucleolab.stage2", "Warming", "中度变暖");
            pair("climate.nucleolab.stage3", "Climate alert", "重度气候告警");
            pair("climate.nucleolab.haze", "Haze · outdoor crops grow more slowly. Replace coal.", "轻度雾霾 · 露天作物减速，请替代燃煤。");
            pair("climate.nucleolab.acid", "Acid rain warning · shelter your crops. Buildings are safe.", "酸雨提示 · 为农田加盖保护棚，建筑不会受损。");
            pair("climate.nucleolab.heat", "Heat wave · outdoor growth is slowing. Check your local air.", "热浪来袭 · 露天作物生长受抑，请检查空气质量。");
            pair("climate.nucleolab.alarm", "Climate emergency · replace boilers and start nuclear DAC.", "气候告警 · 请改造村庄锅炉并启动核能碳捕集。");
            pair("climate.nucleolab.breath", "Breathing discomfort · go inside or wear head protection.", "呼吸不适提示 · 进入室内或佩戴头部防护。");
            pair("climate.nucleolab.metric0", "Atmospheric CO₂", "大气 CO₂");
            pair("climate.nucleolab.metric1", "Warming", "教学温升");
            pair("climate.nucleolab.metric2", "PM2.5 index", "PM2.5 指数");
            pair("climate.nucleolab.plaque","CLEAN DISTRICT HEAT","核能区域供热");
            pair("climate.nucleolab.idle","No generation recorded yet","尚未记录发电量");
            pair("climate.nucleolab.mix", "Electricity generated · Nuclear %s%%   Coal %s%%", "累计发电占比 · 核电 %s%%   煤电 %s%%");
            pair("climate.nucleolab.action0", "FIELD NOTES   /   classroom climate model", "减碳行动指南   /   教学气候模型");
            pair("climate.nucleolab.action1", "RECOVERY   /   accelerated crops and village discounts", "零碳生态丰收   /   露天作物加速、村庄交易优惠");
            pair("climate.nucleolab.action2", "Climate simulation paused in server config", "服务器已暂停气候模拟");
            pair("climate.nucleolab.clue0", "Connect an induction furnace to a nuclear turbine. Turn leftover coal into graphite. DAC restores harvest bonuses after pollution.", "汽轮机接感应炉，余煤送石墨化炉。污染后用核电 DAC 降回蓝天可激活丰收。");
            pair("climate.nucleolab.clue1", "Exposed crops slow down. Replace coal furnaces. Use the analyzer to locate active hot sources within 24 blocks.", "露天作物生长变慢。用检测仪查找 24 格内热源，以感应炉替代烧煤。");
            pair("climate.nucleolab.clue2", "Retrofit the village boiler. Use a nuclear turbine to power DAC. Plant saplings and cover exposed crops.", "改造村庄锅炉，核电驱动 DAC，植树并给露天作物加盖保护棚。");
            pair("climate.nucleolab.clue3", "Carbon emergency. Stop coal generation and supply district heat. Empty the DAC carbonate output to keep it running.", "碳排告警。停煤电，转核能供热。及时取出 DAC 的碳酸盐块，避免满仓停机。");
            pair("climate.nucleolab.title0", "01   /   Village fieldwork", "01   /   村庄研究课");
            pair("climate.nucleolab.title1", "02   /   Follow the smoke", "02   /   追踪黑烟");
            pair("climate.nucleolab.title2", "03   /   Nuclear heat and power", "03   /   清洁核电");
            pair("climate.nucleolab.title3", "04   /   Bring the sky back", "04   /   让蓝天回来");
            pair("climate.nucleolab.chapter0", "Meet a mentor empty-handed for an analyzer. Study tracks, compare shielded counts, answer the board and scan a boiler. At 2 credits claim a compass. Sneak-use to switch ore. At 4 claim a furnace.", "空手找导师领检测仪。辨认径迹、比较屏蔽计数、回答黑板问题、扫描锅炉。2 学分领罗盘，潜行右键切矿种。4 学分领电炉和蓝图。");
            pair("climate.nucleolab.chapter1", "Coal, charcoal and coal blocks count on ignition. The coal generator can power the induction furnace, but emissions stay upstream. Scan the air. Outdoor crop losses start at 380 ppm.", "煤、木炭、煤炭块点火即计排放。燃煤发电机也能带动感应炉，但上游仍排碳。用检测仪查热源。380 ppm 起露天作物减速。");
            pair("climate.nucleolab.chapter2", "Connect a pool or plant turbine to an adjacent load, or sneak-scan it and link a loaded machine within 128 blocks. Feed raw ore to the furnace or coal to the kiln. Collect with an empty hand.", "池式堆或核电机组的汽轮机可给相邻设备供电。潜行扫描轮机后点击 128 格内已加载的设备也可接线。感应炉投粗矿，石墨炉投煤，空手取产物。");
            pair("climate.nucleolab.chapter3", "Connect a grid station to a running power island or DEMO within 32 blocks of the boiler. Build a DAC tower. Remove carbonate blocks regularly. After pollution, run DAC below 380 ppm to earn faster crops and village discounts.", "锅炉 32 格内的配电站要接主力核电或降压站。建成 DAC 后，定期取碳酸盐。污染后让 DAC 降至 380 ppm 以下，作物加速，村民给折扣。");
            pair("climate.nucleolab.ach.scholar", "First Field Study", "启蒙研究员");
            pair("climate.nucleolab.goal.scholar", "Complete all four practical lessons.", "完成四项学校启蒙实践。");
            pair("climate.nucleolab.ach.smelt", "A Cold Chimney", "不冒烟的烟囱");
            pair("climate.nucleolab.goal.smelt", "Collect a batch from the electric furnace.", "取出一批感应炉产物。");
            pair("climate.nucleolab.ach.graphite", "A New Life for Coal", "煤的新生");
            pair("climate.nucleolab.goal.graphite", "Collect nuclear-grade graphite from the kiln.", "从石墨化炉取出核级超纯石墨。");
            pair("climate.nucleolab.ach.district", "A Warmer Village", "暖意进村");
            pair("climate.nucleolab.goal.district", "Replace a coal boiler with nuclear district heat.", "以核能供热替代村庄旧锅炉。");
            pair("climate.nucleolab.ach.capture", "Carbon in Stone", "化碳为石");
            pair("climate.nucleolab.goal.capture", "Collect a solid carbonate block from DAC.", "取出一块 DAC 碳酸盐封存块。");
            pair("climate.nucleolab.ach.blue", "Blue Harvest", "蓝天丰收");
            pair("climate.nucleolab.goal.blue", "Restore clear skies with DAC and visit a villager.", "用核能碳捕集恢复蓝天并拜访村民。");
        }

        private void pair(String key, String english, String mandarin) {
            add(key, chinese ? mandarin : english);
        }
    }
}
