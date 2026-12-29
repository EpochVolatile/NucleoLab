package com.nucleolab.machine;

import com.nucleolab.machine.ArcSection.Strip;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import static java.lang.Math.*;

/** Pixel sections, in metres relative to the magnetic axis or sphere centre.
 * The magnet drawings are cutaways. Widths of individual windings are exaggerated. */
public final class FieldMeshes {
    private FieldMeshes() {}
    private static final String SHELL="lab_alloy", COIL="lab_winding", AZURE="lab_cobalt",
            INK="lab_carbon", COLD="lab_teal", RIM="lab_brass", LAMP="lab_signal",
            TILE="lab_ceramic", NAVY="lab_navy";
    private static final Map<String,Map<BlockPos,Integer>> CELLS=new LinkedHashMap<>();
    static final Map<String,List<Strip>> PROFILES;
    // The last 24.9 page contains unused slots which already resolve to the first profile.
    static final List<String> SLOTS=new ArrayList<>();
    static {
        var out=new LinkedHashMap<String,List<Strip>>();
        register(out);
        PROFILES=Collections.unmodifiableMap(out);
    }
    public static void draw(String id,Direction forward,java.util.function.BiConsumer<BlockPos,BlockState> out) {
        CELLS.get(id).forEach((pos,name)->out.accept(pos,ArcSection.Field.cell(name,forward)));
    }
    /** Return the first missing or rotated cell without fetching unloaded chunks. */
    public static BlockPos missing(net.minecraft.world.level.Level level,BlockPos root,Direction f,String id) {
        for(var entry:CELLS.get(id).entrySet()){
            var p=entry.getKey();
            var at=root.relative(f.getClockWise(),p.getX()).above(p.getY()).relative(f,p.getZ());
            if(!level.isLoaded(at)||level.getBlockState(at)!=ArcSection.Field.cell(entry.getValue(),f))return at;
        }
        return null;
    }
    public static BlockPos massDesk(net.minecraft.world.level.Level level,BlockPos clicked,Direction f){
        for(var offset:CELLS.get("mass").keySet()){
            var origin=clicked.relative(f.getClockWise(),-offset.getX()).below(offset.getY());
            if(missing(level,origin,f,"mass")==null)return origin.relative(f,-2);
        }
        return null;
    }
    public static BlockPos panelDesk(net.minecraft.world.level.Level level,BlockPos click,Direction f,int unit){
        String id="panel"+unit;
        for(var offset:CELLS.get(id).keySet()){
            var foot=click.below(offset.getY());
            if(missing(level,foot,f,id)!=null)continue;
            var desk=foot.relative(f,-1);
            if(!level.isLoaded(desk))return null;
            var state=level.getBlockState(desk);
            var expected=switch(unit){
                case 0 -> com.nucleolab.ic.IcContent.RPS_VOTING_CABINET.get();
                case 1 -> com.nucleolab.ic.IcContent.AUTO_CRDM_CONTROLLER.get();
                default -> com.nucleolab.ic.IcContent.CONTROL_ROOM_CONSOLE.get();
            };
            if(state.is(expected))return desk;
        }
        return null;
    }
    private interface Paint {String at(double x,double y,double z);}
    private static void register(Map<String,List<Strip>> out) {
        raster(out,"sparc",4,4,0,8,FieldMeshes::sparc);
        raster(out,"ktx",2,3,0,3,FieldMeshes::ktx);
        raster(out,"w7x",4,8,2,7,FieldMeshes::w7);
        raster(out,"nif",4,5,6,17,FieldMeshes::sphere);
        raster(out,"pettrace",1,1,0,2,FieldMeshes::cyclotron);
        raster(out,"iter",8,14,0,29,FieldMeshes::iter);
        raster(out,"east",4,4,0,11,FieldMeshes::east);
        raster(out,"jtext",2,2,0,4,FieldMeshes::jtext);
        raster(out,"mast",2,3,0,6,FieldMeshes::mast);
        raster(out,"gdt",2,7,0,4,FieldMeshes::gdt);
        raster(out,"pulse",8,16,0,6,FieldMeshes::pulse);
        raster(out,"craft",4,11,0,20,FieldMeshes::craft);
        while(SLOTS.size()%16!=0)SLOTS.add(SLOTS.getFirst());
        raster(out,"spi",2,5,0,3,FieldMeshes::injector);
        raster(out,"cassette",1,2,0,3,FieldMeshes::cassette);
        raster(out,"norman",2,12,0,7,FieldMeshes::norman);
        while(SLOTS.size()%16!=0)SLOTS.add(SLOTS.getFirst());
        raster(out,"fz",1,2,0,12,LabSections::silicon);
        raster(out,"germanium",1,1,0,2,LabSections::germanium);
        raster(out,"gem",1,2,0,3,LabSections::gem);
        for(int i=1;i<=6;i++){
            int id=i;
            raster(out,"readout"+id,1,0,0,2,(x,y,z)->LabSections.readout(id,x,y,z));
            if(i<=3)raster(out,"optics"+id,1,1,0,2,(x,y,z)->LabSections.optics(id,x,y,z));
        }
        while(SLOTS.size()%16!=0)SLOTS.add(SLOTS.getFirst());
        for(int style=0;style<3;style++)for(int i=-1;i<=1;i++)for(int j=-1;j<=1;j++)for(int k=-1;k<=1;k++){
            if(i==0&&j==0&&k==0 || style==1 && j!=0 && (i!=0||k!=0)) continue;
            int type=style,u=i,v=j,w=k;
            raster(out,eyeId(style,i,j,k),2,0,0,1,(x,y,z)->ParticleSections.eye(type,u,v,w,x,y,z));
        }
        for(int i=0;i<3;i++){
            int mode=i;
            raster(out,"barrel"+mode,2,7,0,15,(x,y,z)->ParticleSections.barrel(mode,x,y,z));
        }
        raster(out,"strings",1,1,0,4,ParticleSections::strings);
        raster(out,"balloon",4,6,0,12,ParticleSections::balloon);
        while(SLOTS.size()%16!=0)SLOTS.add(SLOTS.getFirst());
        raster(out,"src",4,9,0,8,BeamlineSections::src);
        raster(out,"tandem",2,7,0,4,BeamlineSections::tandem);
        raster(out,"turn",2,1,0,3,BeamlineSections::turn);
        raster(out,"wheel",2,2,0,5,BeamlineSections::wheel);
        raster(out,"shield",4,4,0,13,BeamlineSections::shield);
        raster(out,"insertion",2,1,0,3,(x,y,z)->abs(x)<.5?BeamlineSections.insertion(x,y,z):null);
        raster(out,"insertion_z",2,1,0,3,(x,y,z)->abs(z)<.5?BeamlineSections.insertion(z,y,x):null);
        for(int i=0;i<4;i++){
            int mode=i;
            raster(out,"station"+mode,1,1,0,3,(x,y,z)->BeamlineSections.station(mode,x,y,z));
            raster(out,"cold"+mode,2,1,0,3,(x,y,z)->abs(x)<.5?BeamlineSections.cold(mode,x,y,z):null);
        }
        while(SLOTS.size()%16!=0)SLOTS.add(SLOTS.getFirst());
        raster(out,"med9",4,4,0,39,(x,y,z)->IndustrialSections.evaporator(4.5,x,y,z));
        raster(out,"med11",4,5,0,39,(x,y,z)->IndustrialSections.evaporator(5.5,x,y,z));
        raster(out,"slim",2,2,0,37,(x,y,z)->IndustrialSections.historical(false,x,y,z));
        raster(out,"wide",2,2,0,37,(x,y,z)->IndustrialSections.historical(true,x,y,z));
        raster(out,"jacket",2,1,0,7,IndustrialSections::column);
        raster(out,"engine",1,1,0,7,IndustrialSections::engine);
        raster(out,"deflector",2,3,0,2,IndustrialSections::duct);
        raster(out,"condenser",2,3,0,3,IndustrialSections::exchanger);
        raster(out,"hoist",2,1,0,4,IndustrialSections::cask);
        raster(out,"balance",1,1,0,1,IndustrialSections::balance);
        for(int i=0;i<4;i++){
            int mode=i;
            raster(out,"sample"+mode,1,1,0,3,(x,y,z)->IndustrialSections.sample(mode,x,y,z));
        }
        while(SLOTS.size()%16!=0)SLOTS.add(SLOTS.getFirst());
        raster(out,"excamera",1,1,0,3,ArchiveSections::camera);
        raster(out,"exvessel",2,2,0,4,ArchiveSections::vessel);
        raster(out,"exlower",1,1,0,2,(x,y,z)->ArchiveSections.gravity(false,x,y,z));
        raster(out,"exupper",1,1,0,2,(x,y,z)->ArchiveSections.gravity(true,x,y,z));
        raster(out,"extrap",1,1,0,3,ArchiveSections::trap);
        raster(out,"exdewar",1,1,0,3,ArchiveSections::dewar);
        raster(out,"exgenerator",1,1,0,2,ArchiveSections::generator);
        raster(out,"extelescope",1,1,0,3,ArchiveSections::telescope);
        raster(out,"exstrata",2,1,0,2,ArchiveSections::strata);
        raster(out,"exdesk",1,1,0,2,ArchiveSections::desk);
        raster(out,"exbowl",1,1,0,3,ArchiveSections::bowl);
        raster(out,"exguide",1,1,0,2,ArchiveSections::guide);
        raster(out,"exdetector",1,1,0,3,ArchiveSections::detector);
        raster(out,"exmicroscope",1,1,0,3,ArchiveSections::microscope);
        raster(out,"excomb",1,1,0,2,(x,y,z)->ArchiveSections.optics(true,x,y,z));
        raster(out,"exoptics",1,1,0,2,(x,y,z)->ArchiveSections.optics(false,x,y,z));
        raster(out,"exmirror",1,1,0,3,ArchiveSections::mirror);
        raster(out,"exselector",1,1,0,2,ArchiveSections::selector);
        while(SLOTS.size()%16!=0)SLOTS.add(SLOTS.getFirst());
        for(int j=0;j<4;j++){
            int style=j;
            raster(out,"rotor"+j,2,2,0,5,(x,y,z)->StationSections.stage(style,x,y,z));
            raster(out,"bundle"+j,2,2,0,9,(x,y,z)->StationSections.exchanger(style,x,y,z));
        }
        raster(out,"waterbox",2,2,0,5,StationSections::condenser);
        raster(out,"endplate",2,2,0,5,StationSections::face);
        raster(out,"motor",2,1,0,5,StationSections::pump);
        raster(out,"recovery",2,2,0,5,StationSections::recuperator);
        raster(out,"drive",2,2,0,3,StationSections::marine);
        raster(out,"hoistwheel",2,2,0,3,StationSections::drum);
        raster(out,"axialfan",2,2,0,1,StationSections::fan);
        while(SLOTS.size()%16!=0)SLOTS.add(SLOTS.getFirst());
        raster(out,"cmri",1,3,0,3,ClassroomSections::mri);
        raster(out,"csphere",2,2,0,5,ClassroomSections::sphere);
        raster(out,"ctorus",2,3,0,3,ClassroomSections::torus);
        raster(out,"cgun",1,0,0,3,ClassroomSections::gun);
        raster(out,"ccolumn",2,1,0,5,ClassroomSections::column);
        raster(out,"ctvac",2,3,0,4,(x,y,z)->ClassroomSections.vessel(x,y,z,true));
        raster(out,"cfrc",2,3,0,4,(x,y,z)->ClassroomSections.vessel(x,y,z,false));
        raster(out,"cneck",1,0,0,2,ClassroomSections::neck);
        raster(out,"criser",2,0,0,4,ClassroomSections::riser);
        while(SLOTS.size()%16!=0)SLOTS.add(SLOTS.getFirst());
        raster(out,"duct",1,0,0,2,(x,y,z)->WorkshopSections.bundle(x,y,z,0));
        raster(out,"lensbank",1,0,0,2,(x,y,z)->WorkshopSections.bundle(x,y,z,1));
        raster(out,"slabs",1,0,0,2,(x,y,z)->WorkshopSections.bundle(x,y,z,2));
        raster(out,"tfcase",2,10,0,4,WorkshopSections::winding);
        raster(out,"supplyreel",2,2,0,5,WorkshopSections::reel);
        raster(out,"straightener",1,1,0,3,WorkshopSections::rollers);
        raster(out,"bogie",1,1,0,1,WorkshopSections::bogie);
        while(SLOTS.size()%16!=0)SLOTS.add(SLOTS.getFirst());
        raster(out,"eastshield",2,4,0,11,MagnetSections::east);
        raster(out,"superx",1,3,0,6,MagnetSections::mast);
        raster(out,"windingpack",2,8,2,7,MagnetSections::wendelstein);
        while(SLOTS.size()%16!=0)SLOTS.add(SLOTS.getFirst());
        raster(out,"ironcore",1,2,0,4,MagnetSections::jtext);
        raster(out,"expander",1,7,0,4,MagnetSections::gdt);
        while(SLOTS.size()%16!=0)SLOTS.add(SLOTS.getFirst());
        raster(out,"mobilebeam",1,2,0,3,ClinicalSections::mobile);
        raster(out,"pulsemeter",1,0,0,2,ClinicalSections::meter);
        raster(out,"bnctport",1,1,0,3,ClinicalSections::port);
        raster(out,"bnctchair",1,0,0,2,ClinicalSections::chair);
        raster(out,"rfbench",1,0,0,2,(x,y,z)->ClinicalSections.rack(x,y,z,true));
        raster(out,"petbench",1,0,0,2,(x,y,z)->ClinicalSections.rack(x,y,z,false));
        raster(out,"compactpet",1,2,0,3,ClinicalSections::pet);
        while(SLOTS.size()%16!=0)SLOTS.add(SLOTS.getFirst());
        raster(out,"lunar",2,2,0,4,CampusSections::lunar);
        raster(out,"cart",1,0,0,2,CampusSections::cart);
        raster(out,"target",1,1,0,3,CampusSections::target);
        raster(out,"mass",1,1,0,2,CampusSections::mass);
        raster(out,"antitrap",2,1,0,5,CampusSections::trap);
        raster(out,"shortarms",2,4,0,3,CampusSections::arms);
        while(SLOTS.size()%16!=0)SLOTS.add(SLOTS.getFirst());
        raster(out,"modularskin",2,2,0,1,PlantDetails::skin);
        raster(out,"helix",2,2,0,1,PlantDetails::helix);
        raster(out,"pebbles",2,1,0,1,PlantDetails::pebbles);
        raster(out,"kettle",2,1,0,12,PlantDetails::kettle);
        raster(out,"pooldrive",2,1,0,3,PlantDetails::fins);
        raster(out,"airbank",2,2,0,4,PlantDetails::dry);
        for(int i=0;i<3;i++){
            int mode=i;
            raster(out,"panel"+mode,1,0,0,3,(x,y,z)->PlantDetails.cabinet(mode,x,y,z));
        }
        while(SLOTS.size()%16!=0)SLOTS.add(SLOTS.getFirst());
        raster(out,"separator",2,2,0,3,StationFittings::drum);
        raster(out,"neck",2,2,0,3,StationFittings::condenser);
        raster(out,"equipmentdoor",2,3,0,6,StationFittings::hatch);
        raster(out,"penetration",2,1,0,3,StationFittings::sleeve);
        while(SLOTS.size()%16!=0)SLOTS.add(SLOTS.getFirst());
        raster(out,"dewarchamber",2,1,0,4,EnergySections::dewar);
        raster(out,"ionchamber",2,3,0,4,EnergySections::thruster);
        raster(out,"hotcolumn",2,1,0,5,(x,y,z)->EnergySections.exchangeTower(true,x,y,z));
        raster(out,"coldcolumn",2,1,0,5,(x,y,z)->EnergySections.exchangeTower(false,x,y,z));
        raster(out,"effecttube",2,1,0,5,(x,y,z)->EnergySections.desalination(false,x,y,z));
        raster(out,"effectvessel",2,1,0,5,(x,y,z)->EnergySections.desalination(true,x,y,z));
        raster(out,"bell",2,2,0,3,EnergySections::bell);
        raster(out,"rolllid",4,4,0,2,EnergySections::lid);
        raster(out,"testport",2,1,0,3,EnergySections::port);
        raster(out,"cryopump",2,1,0,3,EnergySections::cryopump);
        raster(out,"bridgecart",2,2,0,2,EnergySections::trolley);
        raster(out,"metrestick",1,0,0,1,EnergySections::gauge);
        raster(out,"transfer",1,1,0,3,EnergySections::transfer);
        raster(out,"contactbed",2,1,0,3,EnergySections::cell);
        raster(out,"ovaldoor",2,1,0,3,EnergySections::hatch);
        // Keep the four unused states at the end of 24.25's page mapped to their old model.
        while(SLOTS.size()%16!=0)SLOTS.add(SLOTS.getFirst());
        for(int i=0;i<14;i++){
            int line=i;
            raster(out,"heps"+i,1,1,0,3,(x,y,z)->BeamInstruments.bench(line,x,y,z));
            raster(out,"scan"+i,1,0,0,3,(x,y,z)->BeamInstruments.upright(line,x,y,z));
        }
        for(int i=0;i<9;i++){
            int slice=i;
            raster(out,"fel"+i,1,1,0,2,(x,y,z)->SpectrometerSections.undulator(slice,x,y,z));
            if(i<8)raster(out,"transport"+i,2,1,0,3,(x,y,z)->SpectrometerSections.transport(slice,x,y,z));
        }
        raster(out,"ed",1,0,0,1,SpectrometerSections::tile);
        raster(out,"md",2,3,0,2,SpectrometerSections::muon);
        raster(out,"wcda",2,2,0,5,SpectrometerSections::waterCell);
        raster(out,"sextant",2,2,0,2,BeamExhibits::sextant);
        raster(out,"amsmodel",2,3,0,3,BeamExhibits::tandem);
        raster(out,"spallmodel",2,2,0,5,BeamExhibits::waterTarget);
        raster(out,"adsmodel",2,2,0,8,BeamExhibits::targetColumn);
        raster(out,"g2model",2,4,0,3,BeamExhibits::g2);
        raster(out,"pendulum",1,0,0,4,BeamExhibits::suspension);
        raster(out,"beamport",1,0,0,3,BeamExhibits::port);
        raster(out,"kicker",1,1,0,3,BeamExhibits::kicker);
        raster(out,"halo",2,2,0,4,BeamExhibits::halo);
        raster(out,"onion",2,2,0,4,BeamExhibits::barrel);
        raster(out,"ruler",1,0,0,6,BeamExhibits::ruler);
        raster(out,"kickcross",1,1,0,3,(x,y,z)->BeamExhibits.kicker(z,y,x*1.75));
        while(SLOTS.size()%16!=0)SLOTS.add(SLOTS.getFirst());
        raster(out,"mitica",2,7,0,5,HeatingSections::vessel);
        raster(out,"icarray",1,2,0,5,HeatingSections::antenna);
        raster(out,"dcase",4,9,1,13,CoilSections::iter);
        raster(out,"shields",4,7,1,10,CoilSections::east);
        raster(out,"clamp",4,5,1,8,CoilSections::sparc);
        raster(out,"return",4,6,1,8,CoilSections::yoke);
        raster(out,"exhaust",4,6,1,11,CoilSections::sphere);
        raster(out,"wirearray",1,1,0,4,CoilSections::load);
        raster(out,"terminal",1,1,0,2,CoilSections::terminal);
        raster(out,"arm",2,2,0,2,CoilSections::bundle);
        raster(out,"returnplate",1,2,0,3,CoilSections::returnPlate);
        raster(out,"saddle",1,0,0,3,CoilSections::jack);
        raster(out,"mirrorcap",1,1,0,3,CoilSections::endCap);
        while(SLOTS.size()%16!=0)SLOTS.add(SLOTS.getFirst());
        raster(out,"gegauge",1,0,0,2,OpticalSections::stringGauge);
        raster(out,"layerwheel",4,5,0,11,OpticalSections::teachingBarrel);
        raster(out,"diameters",1,1,0,1,OpticalSections::diameters);
        raster(out,"muongaps",2,1,0,4,OpticalSections::yoke);
        raster(out,"porthole",2,1,0,3,SampleFixtures::sight);
        raster(out,"pullhead",1,1,0,1,SampleFixtures::pullHead);
        raster(out,"zones",1,1,0,1,SampleFixtures::meltZone);
        raster(out,"waveguide",1,1,0,1,SampleFixtures::waveguide);
        raster(out,"passtray",1,0,0,1,SampleFixtures::tray);
        raster(out,"loadlock",1,0,0,1,SampleFixtures::lock);
        raster(out,"vialrack",1,0,0,2,SampleFixtures::spectrometerRack);
        raster(out,"barrelslice",1,0,0,1,SampleFixtures::slice);
        raster(out,"vetoleft",1,0,0,1,(x,y,z)->SampleFixtures.veto(-1,x,y,z));
        raster(out,"vetoright",1,0,0,1,(x,y,z)->SampleFixtures.veto(1,x,y,z));
        while(SLOTS.size()%16!=0)SLOTS.add(SLOTS.getFirst());
        raster(out,"staggshoe",1,0,0,3,SurveySections::shoe);
        raster(out,"staggdial",1,0,0,2,SurveySections::dial);
        raster(out,"redcounter",1,1,0,2,(x,y,z)->SurveySections.head(false,x,y,z));
        raster(out,"reddriver",1,1,0,2,(x,y,z)->SurveySections.head(true,x,y,z));
        raster(out,"redlow",1,0,0,1,(x,y,z)->SurveySections.gauge(false,x,y,z));
        raster(out,"redhigh",1,0,0,1,(x,y,z)->SurveySections.gauge(true,x,y,z));
        raster(out,"dock4",1,0,0,1,(x,y,z)->SurveySections.stop(4,x,y,z));
        raster(out,"dock8",1,0,0,1,(x,y,z)->SurveySections.stop(8,x,y,z));
        raster(out,"dock12",1,0,0,1,(x,y,z)->SurveySections.stop(12,x,y,z));
        raster(out,"rule",1,0,0,1,SurveySections::rule);
        raster(out,"sanssample",1,0,0,2,SurveySections::cuvette);
        raster(out,"dock1",1,0,0,1,(x,y,z)->SurveySections.stop(1,x,y,z));
        raster(out,"dock2",1,0,0,1,(x,y,z)->SurveySections.stop(2,x,y,z));
        raster(out,"dock3",1,0,0,1,(x,y,z)->SurveySections.stop(3,x,y,z));
        raster(out,"dock5",1,0,0,1,(x,y,z)->SurveySections.stop(5,x,y,z));
        raster(out,"dock6",1,0,0,1,(x,y,z)->SurveySections.stop(6,x,y,z));
        raster(out,"dock7",1,0,0,1,(x,y,z)->SurveySections.stop(7,x,y,z));
        raster(out,"dock9",1,0,0,1,(x,y,z)->SurveySections.stop(9,x,y,z));
        raster(out,"crank",1,0,0,2,SurveySections::crank);
        raster(out,"parcel",1,0,0,2,(x,y,z)->SurveySections.parcel(false,x,y,z));
        raster(out,"parcelframe",1,0,0,2,(x,y,z)->SurveySections.parcel(true,x,y,z));
        raster(out,"viewdesk",1,0,0,2,(x,y,z)->SurveySections.desk(true,x,y,z));
        raster(out,"sampleview",1,0,0,2,(x,y,z)->SurveySections.desk(false,x,y,z));
        raster(out,"saltpot",2,1,0,5,(x,y,z)->SurveySections.flask(false,x,y,z));
        raster(out,"saltcolumn",2,1,0,6,(x,y,z)->SurveySections.flask(true,x,y,z));
        raster(out,"saltread",1,0,0,2,SurveySections::saltRead);
        raster(out,"columnblue",2,2,0,11,(x,y,z)->SurveySections.trays(false,x,y,z));
        raster(out,"columnbrass",2,2,0,11,(x,y,z)->SurveySections.trays(true,x,y,z));
        raster(out,"dialstand",1,0,0,2,SurveySections::dial);
        raster(out,"medpump",2,1,0,2,SurveySections::pump);
        raster(out,"medplan",1,0,0,2,SurveySections::plan);
        raster(out,"cryoport",1,0,0,2,SurveySections::coldPort);
        raster(out,"nzero",1,0,0,1,SurveySections::zero);
        raster(out,"ntick0",1,0,0,1,(x,y,z)->SurveySections.tick(0,x,y,z));
        raster(out,"ntick1",1,0,0,1,(x,y,z)->SurveySections.tick(1,x,y,z));
        raster(out,"ntick2",1,0,0,1,(x,y,z)->SurveySections.tick(2,x,y,z));
        raster(out,"ntick3",1,0,0,1,(x,y,z)->SurveySections.tick(3,x,y,z));
        raster(out,"sandisc",1,0,0,1,(x,y,z)->SurveySections.disc(true,x,y,z));
        raster(out,"sanguard",1,0,0,1,(x,y,z)->SurveySections.disc(false,x,y,z));
        raster(out,"msreblower",2,2,0,5,GallerySections::rotor);
        raster(out,"pipesaddle",2,0,0,1,GallerySections::saddle);
        raster(out,"hanwindow",1,0,0,2,GallerySections::window);
        raster(out,"archivecase",1,0,0,2,GallerySections::lectern);
        raster(out,"cavitycut",1,0,0,2,GallerySections::globe);
        raster(out,"tdcrcut",1,0,0,2,GallerySections::optical);
        raster(out,"vialset",1,0,0,2,GallerySections::tubes);
        raster(out,"surveyport",1,0,0,2,GallerySections::port);
        raster(out,"bathpump",1,0,0,2,GallerySections::bathPump);
        raster(out,"thermostat",1,0,0,2,GallerySections::flaskBath);
        raster(out,"specimenwell",1,0,0,2,GallerySections::leadCastle);
        raster(out,"slabphantom",1,0,0,1,GallerySections::phantom);
        raster(out,"hotlock",1,0,0,2,GallerySections::shield);
        raster(out,"halfmetre",1,0,0,2,GallerySections::magnetic);
        raster(out,"cablepost",1,0,0,2,GallerySections::routes);
        while(SLOTS.size()%16!=0)SLOTS.add(SLOTS.getFirst());
        raster(out,"metricgravity",1,0,0,3,(x,y,z)->ReferenceSections.gravity(x*16,y*16,z*16));
        raster(out,"metricport",1,0,0,4,(x,y,z)->ReferenceSections.port(x*16,y*16,z*16));
        raster(out,"metrictracker",1,1,0,3,(x,y,z)->ReferenceSections.tracker(x*16,y*16,z*16));
        raster(out,"metriclens",1,0,0,2,(x,y,z)->ReferenceSections.lens(x*16,y*16,z*16));
        raster(out,"metricions",1,0,0,2,(x,y,z)->ReferenceSections.ions(x*16,y*16,z*16));
        raster(out,"metricspecimen",1,0,0,2,(x,y,z)->ReferenceSections.specimen(x*16,y*16,z*16));
        raster(out,"metricclock",1,0,0,2,(x,y,z)->ReferenceSections.clock(x*16,y*16,z*16));
        raster(out,"metricbasin",1,1,0,2,(x,y,z)->ReferenceSections.basin(x*16,y*16,z*16));
        raster(out,"metricparity",1,0,0,2,(x,y,z)->ReferenceSections.parity(x*16,y*16,z*16));
        raster(out,"metriceast",1,0,0,2,(x,y,z)->ReferenceSections.east(x*16,y*16,z*16));
        raster(out,"metricreturnyoke",1,0,0,2,(x,y,z)->ReferenceSections.returnYoke(x*16,y*16,z*16));
        raster(out,"metricmirror",1,0,0,2,(x,y,z)->ReferenceSections.mirror(x*16,y*16,z*16));
        raster(out,"metricexhaust",1,0,0,2,(x,y,z)->ReferenceSections.exhaust(x*16,y*16,z*16));
        raster(out,"metricnozzle",1,0,0,2,(x,y,z)->ReferenceSections.nozzle(x*16,y*16,z*16));
        raster(out,"metricseedlings",1,0,0,2,(x,y,z)->ReferenceSections.seedlings(x*16,y*16,z*16));
        raster(out,"metricscreen",1,0,0,2,(x,y,z)->ReferenceSections.screen(x*16,y*16,z*16));
        raster(out,"metricclouds",1,0,0,2,(x,y,z)->ReferenceSections.clouds(x*16,y*16,z*16));
        raster(out,"metricpanels0",1,0,0,2,(x,y,z)->ReferenceSections.panels(0,x*16,y*16,z*16));
        raster(out,"metricpanels1",1,0,0,2,(x,y,z)->ReferenceSections.panels(1,x*16,y*16,z*16));
        raster(out,"metricpanels2",1,0,0,2,(x,y,z)->ReferenceSections.panels(2,x*16,y*16,z*16));
        raster(out,"metrictokamak",1,0,0,2,(x,y,z)->ReferenceSections.tokamak(x*16,y*16,z*16));
        raster(out,"metriccyclotron",1,0,0,2,(x,y,z)->ReferenceSections.cyclotron(x*16,y*16,z*16));
        raster(out,"metricscattering",1,0,0,2,(x,y,z)->ReferenceSections.scattering(x*16,y*16,z*16));
        raster(out,"metriccooling",1,0,0,2,(x,y,z)->ReferenceSections.cooling(x*16,y*16,z*16));
        raster(out,"metriccrossing",1,0,0,2,(x,y,z)->ReferenceSections.crossing(x*16,y*16,z*16));
        raster(out,"metricroutes",1,0,0,2,(x,y,z)->ReferenceSections.routes(x*16,y*16,z*16));
        raster(out,"metriccounter",1,0,0,2,(x,y,z)->ReferenceSections.counter(x*16,y*16,z*16));
        raster(out,"metricsample",1,0,0,2,(x,y,z)->ReferenceSections.sample(x*16,y*16,z*16));
        raster(out,"metricsightglass",1,0,0,2,(x,y,z)->ReferenceSections.sightGlass(x*16,y*16,z*16));
        while(SLOTS.size()%16!=0)SLOTS.add(SLOTS.getFirst());
        raster(out,"analog",2,7,1,9,TraverseSections::habitat);
        raster(out,"reception",2,2,0,5,TraverseSections::dish);
        raster(out,"exposure",2,1,0,3,TraverseSections::cradle);
        for (int i=0;i<3;i++) {
            final int letter=i;
            raster(out,"trail"+i,1,0,0,2,(x,y,z)->TraverseSections.marker(letter,x,y,z));
        }
    }
    private static String eyeId(int style,int i,int j,int k) {
        return "pmt"+style+"_"+(i+1)+(j+1)+(k+1);
    }
    public static double eyeThreshold(int x,int y,int z) {
        return .43*sqrt(x*x+y*y+z*z);
    }
    public static BlockState eye(int style,int x,int y,int z) {
        double threshold=eyeThreshold(x,y,z);
        int i=abs(x)>threshold?-Integer.signum(x):0;
        int j=abs(y)>threshold?-Integer.signum(y):0;
        int k=abs(z)>threshold?-Integer.signum(z):0;
        int id=CELLS.get(eyeId(style,i,j,k)).get(BlockPos.ZERO);
        return ArcSection.Field.cell(id,Direction.SOUTH);
    }
    // Greedily merge adjacent voxels of like material. The resulting boxes feed both
    // model baking and collision, with the depth axis reflected into the north model.
    private static void raster(Map<String,List<Strip>> out,String id,int pitch,int radius,int lo,int hi,Paint paint) {
        int n=16/pitch;
        var cells=new LinkedHashMap<BlockPos,Integer>();
        var names=new HashMap<List<Strip>,Integer>();
        for(int y=lo;y<hi;y++)for(int z=-radius;z<=radius;z++)for(int x=-radius;x<=radius;x++){
            var grid=new String[n][n][n];
            for(int j=0;j<n;j++)for(int k=0;k<n;k++)for(int i=0;i<n;i++)
                grid[j][k][i]=paint.at(x+(i+.5)/n-.5,y+(j+.5)/n,z+(k+.5)/n-.5);
            var pieces=new ArrayList<Strip>();
            for(int j=0;j<n;j++)for(int k=0;k<n;k++)for(int i=0;i<n;i++){
                var face=grid[j][k][i];
                if(face==null)continue;
                int u=i+1,v=k+1,h=j+1;
                while(u<n && face.equals(grid[j][k][u]))u++;
                depth:while(v<n){
                    for(int a=i;a<u;a++)if(!face.equals(grid[j][v][a]))break depth;
                    v++;
                }
                height:while(h<n){
                    for(int b=k;b<v;b++)for(int a=i;a<u;a++)if(!face.equals(grid[h][b][a]))break height;
                    h++;
                }
                for(int c=j;c<h;c++)for(int b=k;b<v;b++)Arrays.fill(grid[c][b],i,u,null);
                pieces.add(new Strip(i*pitch,j*pitch,16-v*pitch,u*pitch,h*pitch,16-k*pitch,face));
            }
            if(!pieces.isEmpty()){
                var strips=List.copyOf(pieces);
                int index=names.computeIfAbsent(strips,s->{
                    int next=SLOTS.size();
                    String key="field_"+id+"_"+names.size();
                    SLOTS.add(key);
                    out.put(key,s);
                    return next;
                });
                cells.put(new BlockPos(x,y,z),index);
            }
        }
        CELLS.put(id,Collections.unmodifiableMap(cells));
    }
    // Append only. Earlier profiles are addressed by page and slot in saved chunks.
    // One exposed equatorial injector rack. Tube spacing and the terminal bends
    // are enlarged for readability. Keep the first row open above the operator.
    private static String injector(double x,double y,double z) {
        if(abs(x)>1.5||y<0||y>2.5||abs(z)>5)return null;
        double t=z+5, v=y-1.25, a=abs(x);
        if(t<2.5){
            if(t<.25||t>2.25)return a>1.25||abs(v)>1?INK:SHELL;
            if(a>1.25||abs(v)>1)return t<.5||t>2?RIM:NAVY;
            if(abs(v)<.125||abs(a-.5)<.125)return COLD;
        }
        if(t>2.5&&t<8.5&&(abs(t-3)<.125||abs(t-7)<.125)
                &&(abs(v)<.125||a>1||abs(v)>.75))return SHELL;
        double dx=min(abs(a-.25),abs(a-.75));
        double dy=abs(abs(v+max(0,t-9)*.44)-.5);
        double tube=hypot(dx,dy);
        if(tube<.16)return t>9?RIM:t<2.5?LAMP:t%1<.25?AZURE:TILE;
        if(tube<.23&&(t<3.1||t>8.7||t%2<.25))return t<2.25?COIL:COLD;
        if(a<1.4&&abs(v)>.94&&abs(v)<1.12&&t<8.5)return INK;
        return null;
    }

    // A single ITER cassette, broadside. Two inclined strike plates flank the dome.
    private static String cassette(double x,double y,double z) {
        if(abs(x)>1.75||abs(z)>.405||y>=2.32)return null;
        double a=abs(x), w=abs(z);
        if(y<.25)return a>.94?INK:null;
        if(y<.5)return w>.31?AZURE:SHELL;
        double top=x<0?2.31:1.94;
        if(y>top)return null;
        if(y<.875 && (a>1.05||a<.45))return w<.28?SHELL:COIL;
        double tilt=.88+(y-.5)*(x<0?.31:.52);
        if(a>=tilt && a<tilt+.32){
            if(a>tilt+.21)return w>.28?RIM:SHELL;
            if(y<.89)return INK;
            return (int)(y*5)%2==0?NAVY:INK;
        }
        if(a>=tilt+.32 && w<.24 && (y<1||a<tilt+.44))return COLD;
        if(a<.67&&y<1.32-.73*x*x&&y>.95-.32*x*x)return y>1.17-.65*x*x?INK:TILE;
        if(a<.34&&w<.25&&y<1.1)return COLD;
        if(w<.3&&a<1.48&&y<.65)return COLD;
        if(y<.96&&a>1.39&&w<.33)return SHELL;
        return null;
    }

    // Norman: opposed formation sections, flared end vessels and a central
    // confinement vessel. The cut opens towards the visitor along negative Z.
    private static String norman(double x,double y,double z) {
        double a=abs(x), v=y-3, b=abs(z), r=hypot(v,z);
        if(a>=12||b>3.75)return null;
        if(y<2.9 && ((abs(a-10.5)<.44 && b<1.32)||
                ((abs(a-6)<.31||abs(a-2)<.38)&&b<.92))){
            if(y<.25)return INK;
            if(y<.5||y>1.94||b<.24||b>(a>9?1:.61))return y>1.94?SHELL:NAVY;
        }
        if(a>=9.25){
            double outer=a>=11.4?1.7-(a-11.4)*.66:a<9.86?1.1+(a-9.25):1.7;
            if(r<=outer&&(r>outer-.25||a>11.8||a<9.5))
                return a>11.8&&r<.6?INK:abs(a-10)<.14||abs(a-11.25)<.14?COLD:SHELL;
            if(y>4.5&&y<5.35&&abs(a-10.6)<.31&&b<.31)return y>5?RIM:INK;
            return null;
        }
        if(a>3.25){
            if(a<4.5||a>8.43){
                if(r<1.18&&r>.31)return a%1<.25?INK:a<5?AZURE:COLD;
            }else{
                if(r<.55&&r>.31)return TILE;
                if(r<.81&&r>.46&&a%.625<.32)return COIL;
            }
            return null;
        }
        // Angled beam ducts and service flanges on two sides of the vessel.
        if(b>.6 && b<3.65){
            double t=abs(a-.64-b*.47);
            double duct=hypot(t,v);
            if(duct<(b>2.8?.56:.32))return b>3.46?INK:b>2.8?AZURE:b%1<.26?RIM:SHELL;
            if(b>3&&b<3.4&&t<.27&&y<2.65)return NAVY;
        }
        if(b<.34&&a<.34&&v>.65&&y<7)return y>6.6?LAMP:y%1<.2?RIM:COLD;
        if(a<.49&&b<.51&&y>3.72&&y<4.4)return SHELL;
        if(r<.81&&r>.56 && !(z<0&&abs(v)<.47&&a<2.7))return SHELL;
        if(r<1.08&&r>.75&&(a>2.85||abs(a-1.98)<.16||abs(a-.75)<.14))
            return a>2.85?INK:COIL;
        return null;
    }
    private static double rib(double x,double z,int n){
        return abs(IEEEremainder(atan2(z,x),2*PI/n))*hypot(x,z);
    }
    private static String iter(double x,double y,double z){
        double r=hypot(x,z),h=y-14.5,u=abs(h),gap=rib(x,z,18);
        boolean front=z<0 && abs(x)<-z*1.38;
        // Open the cryostat and the central pair of coil legs on the viewing side.
        if(r>14.4)return null;
        if(y<1.5 || y>28)return r>13?SHELL:r<2?RIM:NAVY;
        if(r>=13.6 && !front)return abs(u-8)<.6||u<.6?RIM:gap<.6?INK:SHELL;
        if(r<2)return u>10.5?SHELL:r<1?INK:u%3.5<.5?RIM:AZURE;
        if(u>8.5 && r<3.25)return u>11?INK:COIL;
        if(!front&&abs(u-6)<.56&&r>8.4&&gap<.62)return SHELL;
        if(!front && u>8 && r<11 && gap<.71)return u>10?SHELL:INK;
        if(front && abs(x)<4.6 && u<7.6)return null;
        // Six PF rings surrounding a set of upright D-shaped winding packs.
        if((abs(u-6)<.6&&abs(r-11.95)<.8)||(abs(u-9)<.6&&abs(r-8.3)<1)
                ||(abs(u-10.5)<.6&&abs(r-5)<1))return COIL;
        double d=hypot(max(0,r-5.25)/6.1,h/8.5);
        if(r>2&&d<1.03 && gap<.72 && (d>.85||r<3.25||u>7.4))
            return gap<.34?COLD:AZURE;
        double shell=hypot((r-6.2+.8*pow(h/5,2))/3.65,h/5.8);
        if(shell>.76 && shell<1.1)return u>4.2?INK:shell<.92?RIM:SHELL;
        if(!front&&abs(h)<.7 && r>=9&&gap<.82)return TILE;
        return null;
    }
    private static String east(double x,double y,double z){
        double r=hypot(x,z),h=y-5.5,u=abs(h),gap=rib(x,z,16);
        if(r>4)return null;
        if(u>4.85)return r<2?NAVY:r<3.5?TILE:null;
        if(r<.59)return u%1<.24?SHELL:COIL;
        if(r>=3.55&&z>-.4)return u>4.4||u<.33||abs(u-3.2)<.25?COLD:TILE;
        if(abs(x)<1.25&&z<-.9&&u<1.65)return null;
        if(u>3.75 && r<2.65)return r<2.1?SHELL:COLD;
        if((abs(u-2.7)<.34||abs(u-3.6)<.32)&&r>1.35&&r<3.34)return u<3.1?COLD:COIL;
        double d=hypot(max(0,r-1.28)/2.06,h/3.8);
        if(gap<.29&&d<1.06&&(r<1.1||d>.76))return u<.25?RIM:gap<.16?AZURE:SHELL;
        double chamber=hypot((r-1.7+.35*pow(h/2,2))/1.06,h/2.1);
        if(chamber>.73&&chamber<1.12)return u>1.44?INK:TILE;
        if(u<.32&&r>2.4&&gap<.34)return COLD;
        return null;
    }
    private static String jtext(double x,double y,double z){
        double r=hypot(x,z),u=abs(y-1.75);
        if(y>3.5)return null;
        if(r<.26)return u>1.5?RIM:INK;
        if(y<.5&&r<1.58&&r>.6)return y<.25?INK:SHELL;
        if(u>1.26&&u<1.56&&r<1.48)return SHELL;
        double d=hypot(r-1.05,u);
        if(z<-.92&&abs(x)<.46&&u<.33)return null;
        if(rib(x,z,16)<.136&&d<.86&&d>.56)return u>.64?RIM:COIL;
        if(abs(u-.83)<.14&&r<1.47&&r>.61)return INK;
        if(abs(u-1.09)<.22&&r<1.12)return COIL;
        if(d>.31&&d<.52)return u<.09?COLD:SHELL;
        if(u<.15&&rib(x,z,8)<.16&&r>1.45&&r<2.07)return r>1.83?LAMP:NAVY;
        return null;
    }
    private static String mast(double x,double y,double z){
        double r=hypot(x,z),u=abs(y-3),groove=rib(x,z,12);
        if(r<.2)return u>2.2?COIL:INK;
        if(u>2.19&&r<1.95)return u>2.7?INK:r<1?COIL:SHELL;
        if(z<0&&abs(x)<1.18 && u<1.7)return null;
        if(u<2.2&&r<2&&r>1.76)return u>1.9?COLD:abs(u-.94)<.12||u<.09?RIM:TILE;
        if(r>1.93&&r<2.35&&groove<.14&&u<2.3)return NAVY;
        // Upper and lower Super-X legs flare away from the centre column.
        if(u>1.2&&u<2.25&&r>.5&&r<1.86){
            if(abs(u-1.42-.48*(r-.55))<.16)return COLD;
            if(u>1.94||r>1.48)return u>1.8?COIL:INK;
        }
        if(u<.19&&groove<.19&&r>1.95&&r<2.56)return LAMP;
        return null;
    }
    private static String gdt(double x,double y,double z){
        double r=hypot(x,y-2),a=abs(z);
        if(a>6.52)return null;
        if(y<1.14&&abs(x)<.72&&abs(a-5.5)<.38)return y<.25?INK:SHELL;
        if(a>4.08){
            if(r>1.30)return null;
            if(a<4.32||a>6.2||abs(a-5.5)<.11)return r<.4&&a<6?null:INK;
            if(r>1.04)return a<4.7?COLD:TILE;
        }else{
            if(a>=3.06 && r<1.19&&r>.22)return abs(a-3.5)<.27?COIL:NAVY;
            if(abs(y-2)<.19&&x<0&&a<2.8)return null;
            if(r<.55&&r>.3)return SHELL;
            if(r>.46&&r<.83&&abs(IEEEremainder(z,.75))<.17)return COIL;
        }
        return null;
    }
    private static String pulse(double x,double y,double z){
        double r=hypot(x,z),gap=rib(x,z,36);
        if(r>16.48)return null;
        if(y<.52)return INK;
        if(r>15.76)return y>5.5||y<1?SHELL:gap<.43?NAVY:AZURE;
        if(r<2.6)return r<1?INK:y>5?RIM:SHELL;
        if(r<3.35)return y>4.8?TILE:INK;
        if(y<1.15)return NAVY;
        if(r>12.1)return gap<.82?(y>5.6?RIM:y>4.6?COIL:SHELL):y<5.18?NAVY:null;
        if(r>11.53||abs(r-6.2)<.35)return y<5.25?SHELL:null;
        if(gap<.36 && y<5.02 && y>3.65)return y>4.46?RIM:INK;
        return y<4.04?(r>6?COLD:AZURE):null;
    }
    private static String craft(double x,double y,double z){
        // Separate magnet test dewar and a 45-degree vessel mock-up on its support tower.
        double r=hypot(x+7,z);
        if(r<3.26&&y<9.23){
            if(y<.5||y>8.75)return r>2.72?COLD:SHELL;
            if(r<1.43)return y%1<.25?INK:COIL;
            if(r>2.7&&!(z<0&&abs(x+7)<1.93&&y<7.3&&y>1.02))
                return abs(y-7.5)<.26||y<1?COLD:TILE;
        }
        double a=hypot(x,z+1),h=y-10.5;
        if(z<=0||abs(x)>(z+1)*.414214||a>9.75||a<2.85)return null;
        double d=hypot(max(0,a-5)/4.75,h/5.5);
        if(d<=1 && (d>.86||a<3.64))return d>.95||a<3.15?SHELL:NAVY;
        if(abs(x)<1.32&&a>4&&a<6.5&&(y<5.5||y>=15.62))return y%4<.5?RIM:INK;
        return null;
    }
    private static String sparc(double x,double y,double z){
        double r=hypot(x,z),a=atan2(z,x),h=y-4;
        if(z< -1.48&&abs(x)<.97&&abs(h)<1.19)return null;
        if(r<.68)return abs(h)>3.45?INK:abs(h%1)<.22?RIM:COIL;
        // 18 tall return legs, keyed into the upper and lower compression rings.
        double shell=hypot((r-1.85+.37*pow(h/3.35,2))/1.75,h/3.35);
        double leg=abs(IEEEremainder(a,PI/9))*r;
        if(abs(h)>3.25 && r<=2.3 && abs(h)<3.8)return abs(h)>3.55?SHELL:INK;
        if(abs(h)>3.7 && r<=1.1)return RIM;
        if(shell<=1.04 && (shell>.76 || r<1.1) && leg<.40)
            return leg>.25?SHELL:abs(h)<.3?RIM:abs(h)>2.65?NAVY:AZURE;
        if(abs(abs(h)-2.45)<.2 && r>2.5 && r<3.2)return COIL;
        if(abs(h)<.38&&r>2.6&&r<3.72&&abs(IEEEremainder(a+PI/18,PI/9))*r<.32)
            return r>3.34?COLD:INK;
        double vessel=hypot((r-1.85+.18*h*h)/.94,h/1.65);
        if(vessel>.8&&vessel<1.15 && !(z<0&&abs(x)<1.7&&abs(h)<1.35))
            return abs(h)>1.3?INK:TILE;
        if(y<1.25&&r<2.6&&r>1.3)return y<.35?INK:SHELL;
        return null;
    }
    private static String ktx(double x,double y,double z){
        double r=hypot(x,z),h=y-1.5,a=atan2(z,x),q=hypot(r-1.4,h);
        if(y<.25&&r>1.2&&r<1.8)return INK;
        if(y<1 && abs(r-1.5)<.17 && abs(IEEEremainder(a,PI/3))<.11)return SHELL;
        if(q>.42&&q<.62 && !(z<0&&abs(x)<.45&&abs(h)<.3))return q<.5?SHELL:COIL;
        if(q>=.58&&q<.83&&abs(IEEEremainder(a,PI/12))*r<.102)return q<.72?INK:RIM;
        if(abs(abs(h)-.48)<.1&&r>1.94&&r<2.16)return COLD;
        if(abs(h)<.16&&r>1.97&&r<2.39&&abs(IEEEremainder(a+PI/24,PI/4))<.063)
            return r>2.2?LAMP:NAVY;
        return null;
    }
    private static String w7(double x,double y,double z){
        double a=atan2(z,x),r=hypot(x,z);
        double dr=r-5.5-.38*cos(5*a),h=y-4.5-.24*sin(5*a);
        double t=atan2(h,dr),q=hypot(dr,h);
        // Five repeating modules. Each has ten warped bands and four planar straps.
        double twist=.085*sin(t+5*a)+.028*sin(2*t-5*a);
        double band=abs(IEEEremainder(a-twist,PI/25))*r;
        if(q>1.14&&q<1.78+.12*cos(2*t+5*a)&&band<.23)
            return q>1.57?COLD:band<.10?COIL:INK;
        if(q>1.64&&q<2.08&&abs(IEEEremainder(a+PI/20,PI/10))*r<.23)
            return abs(h)<.28?LAMP:AZURE;
        if(abs(q-1.13)<.19 && !(z<0&&abs(h)<.5))return abs(h)<.19?RIM:SHELL;
        if(q<1.16&&q>.8&&abs(IEEEremainder(a,2*PI/5))*r<.32)return TILE;
        // Retain five equatorial shell sections and ten support/handling shoes.
        if(abs(y-4.5)<.25&&r>=7.25&&r<=8&&abs(IEEEremainder(a,2*PI/5))<.14)
            return r>7.75?TILE:NAVY;
        double rise=abs(y-4.5);
        if(abs(IEEEremainder(a,PI/5))*r<.5){
            if(r>4.75&&r<6.25&&rise>=1.25)return rise>2.25?SHELL:NAVY;
            if(r>4.6&&r<6.7&&rise>1.75&&rise<2.25)return RIM;
        }
        return null;
    }
    private static String sphere(double x,double y,double z){
        double h=y-11.5,r=hypot(h,hypot(x,z));
        if(r<4.76||r>5.25 || z<0 && abs(x)<2 && abs(h)<1.5)return null;
        if(abs(h)<.24)return RIM;
        if(abs(abs(h)-2.5)<.16 || abs(IEEEremainder(atan2(x,z),PI/6))*hypot(x,z)<.14)return SHELL;
        return r<5?NAVY:AZURE;
    }
    private static String cyclotron(double x,double y,double z){
        // PETtrace-type upright magnet. 19 x 21 x 31 pixels, including skid.
        int i=(int)floor(16*x),j=(int)floor(16*y),k=(int)floor(16*z);
        // The side adapter runs from the return yoke into the external target skid.
        if(i>8&&j>=17&&j<22&&abs(k)<=2)return i==11||i==19?RIM:SHELL;
        if(i< -9||i>9||k< -10||k>10||j>=31)return null;
        if(j<3)return j==2?SHELL:INK;
        if(j<7&&abs(i)<8&&abs(k)<8)return NAVY;
        if(j==30&&abs(i)<=4&&abs(k)<7)return SHELL;
        double r=hypot(i,(j-17)*.78);
        if(k>=-7&&k<=9&&r<=10.6){
            if(k==-1||k==0)return r<9?INK:RIM;
            if(r>9.4)return abs(k)==6?COLD:TILE;
            return k==-7?SHELL:NAVY;
        }
        if(k< -7 && r<=8.8){
            if(r>7.1)return k==-10?COLD:INK;
            if(r<2.8)return r<1.4?LAMP:RIM;
            if(abs(hypot(i,(j-17))-5.3)<1.35&&abs(sin(3*atan2(j-17,i)))<.54)return INK;
            return TILE;
        }
        if(abs(i)>7&&abs(k)<4&&j>7&&j<26)return j%6==0?RIM:SHELL;
        return null;
    }
}
