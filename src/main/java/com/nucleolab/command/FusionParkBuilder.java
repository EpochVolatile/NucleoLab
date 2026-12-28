package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.fusionlab.FusionDesign;
import com.nucleolab.fusionlab.FusionInstallation;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.world.level.block.Blocks;

/** Twin galleries with the original six console positions and a clear central approach. */
final class FusionParkBuilder {
    private FusionParkBuilder() {}

    static int full(CommandSourceStack source) throws CommandSyntaxException {
        var park=new FusionDemoBuilder(source);
        var v=park.overlook();
        var steel=com.nucleolab.machine.Vault.MAGNET;
        for(int x=-17;x<=17;x++)for(int z=2;z<=43;z++){
            double r=Math.hypot(x,z-21);
            if(Math.hypot(Math.max(0,Math.abs(x)-12),Math.max(0,Math.abs(z-22)-16))>5.45)continue;
            park.put(x,-1,z,Math.abs(r-6)<.55?Blocks.WAXED_CUT_COPPER:
                    Math.abs(x)==3?Blocks.CYAN_CONCRETE:Math.abs(x)<3?Blocks.DEEPSLATE_TILES:Blocks.POLISHED_ANDESITE);
        }
        var left=park.right.getOpposite();
        park.station(new FusionInstallation(FusionDesign.SPARC,park.at(-5,1,8),park.right),park.forward,true);
        park.station(new FusionInstallation(FusionDesign.ST,park.at(-5,1,21),park.right),park.forward,true);
        park.station(new FusionInstallation(FusionDesign.RFP,park.at(-5,1,36),park.right),park.forward,true);
        park.station(new FusionInstallation(FusionDesign.NIF,park.at(5,1,9),left),park.forward,true);
        park.station(new FusionInstallation(FusionDesign.Z,park.at(5,1,22),left),park.forward,true);
        park.station(new FusionInstallation(FusionDesign.CRAFT,park.at(5,1,36),left),park.forward,true);
        for(int z:new int[]{2,6,11,15,27,31,39,43}){
            for(int s:new int[]{-1,1})v.column(s*4,z,0,4,steel);
            v.bow(0,4,z,4,4,false,false);
        }
        for(int s:new int[]{-1,1}){
            for(int z=2;z<=43;z++)
                v.set(s*4,4,z,z%5==0?Blocks.SEA_LANTERN:Blocks.WAXED_CUT_COPPER);
            for(int z:new int[]{15,27})v.column(s*4,z,5,8,steel);
        }
        v.lantern(0,8,21,7,7,4,3,10,0,steel);
        v.ring(0,8,21,7.5,7.5);
        v.ring(0,7,21,6.4,6.4);
        v.rim(com.nucleolab.machine.ArcSection.Rim.CRYO,0,13,21);
        park.plaque(park.at(2,1,2),park.forward.getOpposite(),"Fusion Park","聚变科学园","35×42×14");
        return park.finish("fusion_park",park.at(0,0,2),park.at(-2,0,2),17,43,13);
    }

    static int build(CommandSourceStack source) throws CommandSyntaxException {
        var park = new FusionDemoBuilder(source);
        for (int z=2; z<=43; z++) for (int x=-17; x<=17; x++) {
            int a=Math.abs(x);
            park.put(x,-1,z, a==4 ? (x<0 ? Blocks.CYAN_CONCRETE : Blocks.ORANGE_CONCRETE)
                    : a<=3 ? Blocks.POLISHED_ANDESITE : Blocks.SMOOTH_STONE);
        }
        // Raised, split-colour trusses leave open sightlines across the foyer and between the bays.
        for (int z : new int[]{2,15,29,43}) {
            for (int side : new int[]{-1,1}) {
                var color = side<0 ? Blocks.CYAN_CONCRETE : Blocks.ORANGE_CONCRETE;
                for (int y=0; y<=5; y++) park.put(4*side,y,z,y==3 ? Blocks.SEA_LANTERN : color);
                park.put(3*side,5,z,Blocks.SMOOTH_QUARTZ);
                for (int x=1; x<=3; x++) park.put(x*side,6,z,x==2 ? Blocks.SEA_LANTERN : color);
            }
            park.put(0,6,z,Blocks.SMOOTH_QUARTZ);
        }
        for (int side : new int[]{-1,1}) {
            for (int z=2; z<=43; z++) park.put(4*side,6,z,
                    z%7==0 ? Blocks.SEA_LANTERN : Blocks.WAXED_EXPOSED_COPPER_GRATE);
        }
        // Each observation bay has its own edge colour. Leave both side approaches at eye level open.
        int[] stops = {8,21,36,9,22,36};
        var colours = new net.minecraft.world.level.block.Block[]{Blocks.LIGHT_BLUE_CONCRETE,Blocks.CYAN_CONCRETE,
                Blocks.WAXED_CUT_COPPER,Blocks.PURPLE_CONCRETE,Blocks.ORANGE_CONCRETE,Blocks.LIME_CONCRETE};
        for (int i=0; i<stops.length; i++) {
            int side = i<3 ? -1 : 1;
            for (int dz=-3; dz<=3; dz++) {
                park.put(3*side,-1,stops[i]+dz,Math.abs(dz)==3 ? Blocks.SEA_LANTERN : colours[i]);
                park.put(4*side,6,stops[i]+dz,dz==0 ? Blocks.SEA_LANTERN : colours[i]);
            }
        }
        var left = park.right.getOpposite();
        park.station(new FusionInstallation(FusionDesign.SPARC,park.at(-5,1,8),park.right),park.forward);
        park.station(new FusionInstallation(FusionDesign.ST,park.at(-5,1,21),park.right),park.forward);
        park.station(new FusionInstallation(FusionDesign.RFP,park.at(-5,1,36),park.right),park.forward);
        park.station(new FusionInstallation(FusionDesign.NIF,park.at(5,1,9),left),park.forward);
        park.station(new FusionInstallation(FusionDesign.Z,park.at(5,1,22),left),park.forward);
        park.station(new FusionInstallation(FusionDesign.CRAFT,park.at(5,1,36),left),park.forward);
        park.plaque(park.at(2,1,2),park.forward.getOpposite(),"Fusion Park","聚变科学园","35×42×11");
        return park.finish("fusion_park",park.at(0,0,2),park.at(-2,0,2),17,43,10);
    }
}
