package com.nucleolab.command;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

import static net.minecraft.world.level.block.Blocks.*;

/** Authored in the same local frame as the teaching stations. Add fittings to the
 * builder's in-memory plan before its obstruction checks and world placement. */
final class CampusDesign {
    enum Site {
        CLASSROOM(18,2,39,CYAN_CONCRETE), GIF(16,2,43,ORANGE_CONCRETE),
        FUSION(17,2,43,LIGHT_BLUE_CONCRETE), DETECTOR(12,2,21,LIME_TERRACOTTA),
        CONTROL(11,1,22,YELLOW_CONCRETE), CLEANROOM(11,1,18,CYAN_CONCRETE),
        METROLOGY(12,1,18,BLUE_CONCRETE), ACCELERATOR(13,1,18,RED_CONCRETE),
        BIG_SCIENCE(14,1,20,PURPLE_CONCRETE), CITY(15,1,20,ORANGE_TERRACOTTA),
        SPACEPORT(15,1,20,RED_CONCRETE), MEDICINE(13,2,17,CYAN_CONCRETE),
        NOBEL(14,2,17,YELLOW_TERRACOTTA), QUANTUM(13,2,13,LIGHT_BLUE_CONCRETE),
        INDUSTRY(14,2,15,YELLOW_CONCRETE), CENTENNIAL(14,2,15,OXIDIZED_COPPER),
        HISTORY(15,2,16,BRICKS), PRECISION(15,2,16,LIME_TERRACOTTA),
        COSMOS(15,2,16,PURPLE_CONCRETE), ENGINEERING(15,2,16,ORANGE_CONCRETE),
        SANCTUARY(15,2,16,BLUE_TERRACOTTA), BIO(15,2,16,CYAN_CONCRETE),
        CIVILIZATION(15,2,16,PRISMARINE_BRICKS);

        final int half, start, end;
        final Block stripe;
        Site(int half, int start, int end, Block stripe) {
            this.half=half;
            this.start=start;
            this.end=end;
            this.stripe=stripe;
        }
    }

    private static final int[] SIDES = {-1,1};
    private static final Block FRAME = POLISHED_DEEPSLATE, PALE = SMOOTH_QUARTZ;
    private final Map<BlockPos,BlockState> plan;
    private final BlockPos base;
    private final Direction forward, right;
    private final Site site;
    private final Block accent;

    static void decorate(Site site, Map<BlockPos,BlockState> plan, BlockPos base, Direction forward) {
        new CampusDesign(site, plan, base, forward).compose();
    }

    private CampusDesign(Site site, Map<BlockPos,BlockState> plan, BlockPos base, Direction forward) {
        this.site=site;
        this.plan=plan;
        this.base=base;
        this.forward=forward;
        this.right=forward.getClockWise();
        accent=site.stripe;
    }

    private BlockPos at(int x,int y,int z) {
        return base.relative(right,x).relative(forward,z).above(y);
    }

    private void put(int x,int y,int z,Block block) {
        plan.putIfAbsent(at(x,y,z),block.defaultBlockState());
    }

    private void pave(int x,int z,Block block) {
        var pos=at(x,site==Site.FUSION?-1:0,z);
        BlockState old=plan.get(pos);
        if(old==null || old.hasBlockEntity() || old.is(SEA_LANTERN)) return;
        if(old.is(com.nucleolab.radiation.RadiationContent.CONCRETE.get()) || old.is(SMOOTH_STONE)
                || old.is(POLISHED_ANDESITE) || old.is(SMOOTH_QUARTZ) || old.is(WHITE_CONCRETE)
                || old.is(SMOOTH_SANDSTONE) || old.is(POLISHED_DEEPSLATE) || old.is(POLISHED_BLACKSTONE) || old.is(DEEPSLATE_TILES))
            plan.put(pos,block.defaultBlockState());
    }

    private void post(int x,int z,int height,Block finish) {
        for(int y=1;y<=height;y++)put(x,y,z,y==1?FRAME:y==height?SEA_LANTERN:finish);
    }

    private void span(int x1,int x2,int y,int z,Block finish) {
        for(int x=x1;x<=x2;x++)put(x,y,z,finish);
    }

    private void rail(int x,int y,int start,int end,Block finish) {
        for(int z=start;z<=end;z++)put(x,y,z,finish);
    }

    private void arch(int cx,int z,int half,int height,Block material) {
        for(int s:SIDES)post(cx+s*half,z,height-2,material);
        for(int i=-half;i<=half;i++){
            int drop=(int)Math.round(2.0*i*i/(half*half));
            put(cx+i,height-drop,z,Math.abs(i)==1?accent:material);
            if(i!=0 && drop>Math.round(2.0*(Math.abs(i)-1)*(Math.abs(i)-1)/(half*half)))
                put(cx+i,height-drop+1,z,material);
        }
    }

    private void portico(int x,int z1,int z2,int half,int height,Block glass) {
        arch(x,z1,half,height,PALE);
        arch(x,z2,half,height,PALE);
        for(int s:SIDES){
            rail(x+s*half,height-2,z1,z2,accent);
            rail(x+s*(half-1),height-1,z1,z2,glass);
            rail(x+s,height,z1,z2,glass);
        }
        rail(x,height,z1,z2,FRAME);
    }

    private void halo(int cx,int z,int radius,int y,Block material) {
        for(int u=-radius;u<=radius;u++)for(int v=-radius;v<=radius;v++) {
            double r=Math.hypot(u,v);
            if(Math.abs(radius-r)<.57)put(cx+u,y,z+v,u==0 || v==0?SEA_LANTERN:material);
        }
    }

    private void beacon(int x,int z,int h) {
        post(x,z,h,FRAME);
        for(int y=h-2;y<=h;y++)put(x,y,z+1,y==h-1?SEA_LANTERN:accent);
        put(x,h+1,z,accent);
    }

    private void compose() {
        // Surface inlays only. Leave machinery, signs, openings, stairs and lighting intact.
        int w=site.half, a=site.start, b=site.end;
        for(int s:SIDES){
            for(int z=a;z<=b;z++) {
                pave(w*s,z,FRAME);
                pave((w-1)*s,z,z%6==0?SEA_LANTERN:accent);
                pave(2*s,z,z%4==0?SEA_LANTERN:FRAME);
            }
            for(int x=3;x<w;x++){
                pave(x*s,a,FRAME);
                pave(x*s,a+1,x%6==0?SEA_LANTERN:accent);
                pave(x*s,b,FRAME);
            }
        }
        switch(site) {
            case CLASSROOM -> classroom();
            case GIF -> generationPark();
            case FUSION -> fusion();
            case DETECTOR -> detector();
            case CONTROL -> dispatch();
            case CLEANROOM -> cleanroom();
            case METROLOGY -> standards();
            case ACCELERATOR -> isotopeCentre();
            case BIG_SCIENCE -> science();
            case CITY -> city();
            case SPACEPORT -> spaceport();
            case MEDICINE -> medicine();
            case NOBEL -> nobel();
            case QUANTUM -> quantum();
            case INDUSTRY -> industry();
            case CENTENNIAL -> centennial();
            case HISTORY -> museum();
            case PRECISION -> precision();
            case COSMOS -> cosmos();
            case ENGINEERING -> engineering();
            case SANCTUARY -> sanctuary();
            case BIO -> biology();
            case CIVILIZATION -> waterfront();
        }
        // Convert only the planned paving. Fusion is flush with the ground
        // and the classroom already has a wide quartz staircase.
        if (site != Site.CLASSROOM && site != Site.FUSION) {
            var stairs = POLISHED_DEEPSLATE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, forward);
            for (int x = -1; x <= 1; x++) {
                var pos = at(x, 0, a);
                var floor = plan.get(pos);
                if (floor != null && (floor.is(FRAME) || floor.is(site.stripe) || floor.is(BLACK_CONCRETE)
                        || floor.is(com.nucleolab.radiation.RadiationContent.CONCRETE.get()))) plan.put(pos, stairs);
            }
        }
    }

    private void classroom() {
        for(int z=5;z<=29;z+=8){
            arch(0,z,3,6,SMOOTH_QUARTZ);
            for(int s:SIDES)span(s<0?-6:4,s<0?-4:6,4,z,z<15?ORANGE_CONCRETE:CYAN_CONCRETE);
        }
        rail(0,6,5,29,LIGHT_BLUE_STAINED_GLASS);
        for(int s:SIDES)rail(3*s,4,5,29,FRAME);
    }

    private void generationPark() {
        for(int s:SIDES)for(int z:new int[]{10,24,38}){
            var direction=s==1?right:right.getOpposite();
            var origin=at(8*s,0,z);
            var frame=new com.nucleolab.machine.Vault(direction,(u,y,d,state)->{
                // Local d increases away from the promenade. Keep the MSR
                // approach, the live 5 x 7 vessel and rear coolant route open.
                if(d< -2||d>7||Math.abs(u)>5||y<0||y>12
                        ||Math.abs(u)<=2&&Math.abs(d)<=2&&y<=(s<0&&z==24?10:6)
                        ||d>2&&y>=1&&y<=3&&Math.abs(u)<=1)return;
                var p=origin.relative(direction,d).relative(direction.getClockWise(),u).above(y);
                plan.putIfAbsent(p,state);
            });
            PlantArchitecture.pavilion(frame,s,z);
            for(int i=-5;i<=5;i++){
                var p=at(5*s,0,z+i);
                plan.putIfAbsent(p,(i==0?SEA_LANTERN:SMOOTH_STONE).defaultBlockState());
            }
        }
        for(int s:SIDES){
            for(int z=4;z<=43;z+=13)post(3*s,z,6,FRAME);
            rail(3*s,6,4,43,accent);
            rail(3*s,7,4,43,IRON_BARS);
        }
        for(int z=5;z<43;z+=13) {
            span(-3,3,6,z,FRAME);
            span(-1,1,7,z,SEA_LANTERN);
        }
    }

    private void fusion() {
        for(int z=3;z<=42;z+=13){
            arch(0,z,3,8,BLACK_CONCRETE);
            span(-2,2,8,z+1,accent);
            for(int s:SIDES) {
                put(3*s,0,z,FRAME);
                rail(s*2,7,z,Math.min(43,z+4),CYAN_STAINED_GLASS);
            }
        }
        rail(0,8,3,42,WHITE_CONCRETE);
    }

    private void detector() {
        portico(-7,4,10,5,6,LIME_STAINED_GLASS);
        for(int x:new int[]{-11,-2,11})post(x,20,5,FRAME);
        span(-11,11,5,20,accent);
        for(int i=0;i<5;i++) {
            int x=i*2-10;
            put(x,4,20,SEA_LANTERN);
            put(x,3,20,LIME_STAINED_GLASS);
        }
        rail(11,5,12,20,FRAME);
        post(11,12,5,FRAME);
    }

    private void dispatch() {
        // Physical panels behind the three desks share the original menu and
        // monitor state. Keep both aisles clear up to the observation window.
        var shell=new com.nucleolab.machine.Vault(forward,(x,y,z,s)->{
            if(Math.abs(x)>11||z<1||z>22||y>12||y<0)return;
            if(z>=14&&z<=20&&Math.abs(x)<=3&&y<12)return;
            plan.putIfAbsent(at(x,y,z),s);
        });
        for(int i=0;i<3;i++){
            int x=2*i-2;
            CampusStations.mesh(plan,at(x,1,8),forward,"panel"+i);
            Block b=i==0?CYAN_CONCRETE:i==1?ORANGE_TERRACOTTA:LIGHT_BLUE_CONCRETE;
            shell.strut(x,4,8,x,4,11,b);
            shell.strut(x,4,11,x,6,14,b);
            shell.set(x,4,7,SEA_LANTERN);
        }
        shell.barrel(0,5,5,4,3,6,3,false,com.nucleolab.machine.Vault.STEEL);
        for(int x:new int[]{-4,4}){
            for(int z:new int[]{5,11})shell.column(x,z,0,5,com.nucleolab.machine.Vault.STEEL);
            shell.strut(x,5,5,x,5,11,POLISHED_ANDESITE);
        }
        for(int y:new int[]{4,9,12})shell.ring(0,y,17,4.37,4.37);
        for(int x:new int[]{-4,4})for(int z:new int[]{15,19})
            shell.column(x,z,1,12,com.nucleolab.machine.Vault.STEEL);
        // Control room with a suspended mimic panel and three separate status lamps.
        for(int x:new int[]{-10,-4,4,10})post(x,3,5,FRAME);
        span(-10,10,5,3,PALE);
        for(int s:SIDES) {
            rail(10*s,5,3,11,accent);
            post(s*10,11,5,FRAME);
            for(int x=5;x<=9;x++)rail(s*x,5,3,5,TINTED_GLASS);
        }
        for(int x=-2;x<=2;x+=2){
            put(x,4,3,SEA_LANTERN);
            put(x,4,2,x<0?LIME_STAINED_GLASS:x==0?YELLOW_STAINED_GLASS:RED_STAINED_GLASS);
        }
    }

    private void cleanroom() {
        // Separate saw-tooth clerestories above the fabrication and measurement benches.
        for(int c:new int[]{-8,0,8}){
            for(int s:SIDES)for(int z:new int[]{3,17})post(c+s*3,z,4,PALE);
            for(int z=3;z<=17;z++){
                put(c-3,4,z,accent);
                put(c-2,4,z,LIGHT_BLUE_STAINED_GLASS);
                put(c-1,5,z,WHITE_STAINED_GLASS);
                put(c,5,z,z%4==0?SEA_LANTERN:PALE);
                put(c+3,4,z,FRAME);
            }
            for(int z:new int[]{3,10,17})span(c-3,c+3,4,z,PALE);
        }
    }

    private void standards() {
        // Black and white stadia and a ruler running the full length of the comparator.
        for(int x:new int[]{-11,11}) {
            post(x,5,5,PALE);
            post(x,16,5,PALE);
            rail(x,5,5,16,accent);
        }
        for(int i=-11;i<=11;i++){
            put(i,5,16,Math.floorMod(i,2)==0?WHITE_CONCRETE:BLACK_CONCRETE);
            put(i,6,16,i%5==0?SEA_LANTERN:accent);
            if(i%5==0)put(i,4,16,FRAME);
            pave(i,11,i%2==0?WHITE_CONCRETE:BLACK_CONCRETE);
        }
        for(int z:new int[]{5,10,15})arch(0,z,4,5,FRAME);
        for(int s:SIDES)rail(s*3,4,5,15,LIGHT_BLUE_STAINED_GLASS);
    }

    private void exhibit(String name,int x,int z) {
        com.nucleolab.machine.FieldMeshes.draw(name,forward,(p,s)->
                plan.putIfAbsent(at(x+p.getX(),1+p.getY(),z+p.getZ()),s));
    }

    private void isotopeCentre() {
        for(int z=6;z<=11;z++)exhibit(z%4==2?"transport3":"transport2",-11,z);
        exhibit("sextant",-9,15);
        exhibit("beamport",-2,10);
        exhibit("scan6",2,10);
        exhibit("heps10",0,15);
        exhibit("pettrace",9,12);
        for(int s:SIDES){
            halo(9*s,11,4,4,s<0?BLUE_CONCRETE:PALE);
            for(int z:new int[]{7,15})post(9*s+3*s,z,4,FRAME);
            for(int i=-1;i<=1;i++)span(9*s-3,9*s+3,4,11+i*4,i==0?LIGHT_BLUE_STAINED_GLASS:accent);
        }
        span(-8,8,5,11,SMOOTH_STONE);
        span(-6,6,5,10,RED_STAINED_GLASS);
        for(int x=-5;x<=5;x+=2)put(x,6,11,accent);
    }

    private void science() {
        exhibit("halo",-10,11);
        exhibit("scan7",-12,8);
        exhibit("scan10",-8,8);
        exhibit("heps9",-10,17);
        for(int i=0;i<4;i++)exhibit("fel"+i,-12,14+i);
        exhibit("onion",0,15);
        exhibit("halo",10,11);
        exhibit("scan9",12,9);
        for(int x:new int[]{8,10,12})exhibit("ed",x,17);
        exhibit("transport4",12,15);
        for(int x:new int[]{-10,10}){
            for(int z:new int[]{6,16})arch(x,z,4,7,FRAME);
            for(int s:SIDES)rail(x+3*s,6,6,16,x<0?accent:CYAN_CONCRETE);
        }
        halo(0,11,5,4,accent);
        halo(0,11,4,5,WHITE_STAINED_GLASS);
        halo(0,11,3,6,PALE);
        halo(0,11,2,7,PURPLE_STAINED_GLASS);
        for(int s:SIDES){
            post(5*s,11,4,FRAME);
            for(int i=2;i<=4;i++)put(i*s,8-i,11,PALE);
        }
    }

    private void city() {
        for(int s:SIDES) {
            for(int z:new int[]{6,10,14}){
                post(s*14,z,5,BRICKS);
                span(s<0?-14:8,s<0?-8:14,5,z,IRON_BLOCK);
                post(8*s,z,5,FRAME);
            }
            rail(s*14,5,6,18,accent);
            rail(s*8,5,6,18,accent);
            for(int i=0;i<3;i++){
                post((9+2*i)*s,18,5+i,WHITE_CONCRETE);
                put((9+2*i)*s,4+i,17,RED_CONCRETE);
            }
        }
        arch(0,17,5,6,STONE_BRICKS);
        arch(0,6,5,6,STONE_BRICKS);
        for(int s:SIDES)rail(4*s,5,6,17,OXIDIZED_CUT_COPPER);
    }

    private void spaceport() {
        for(int x:new int[]{-15,-5}){
            for(int z:new int[]{10,16})post(x,z,12,FRAME);
            for(int h=3;h<=12;h+=3)rail(x,h,10,16,accent);
        }
        span(-15,-5,12,16,accent);
        span(-15,-5,13,16,IRON_BARS);
        for(int x=6;x<=14;x++)for(int z=6;z<=16;z++) {
            double r=Math.hypot(x-10,z-11);
            if(Math.abs(r-4)<.52)pave(x,z,WHITE_CONCRETE);
            else if(r<3.4)pave(x,z,GRAY_CONCRETE);
        }
        for(int s:SIDES)beacon(10+4*s,17,5);
        for(int z=9;z<=13;z++) {
            pave(9,z,PALE);
            pave(11,z,PALE);
        }
        pave(10,11,PALE);
        for(int z=3;z<=19;z+=2)pave(5,z,SEA_LANTERN);
    }

    private void medicine() {
        // Covered patient route between the scanner, hot lab and diagnostic room.
        for(int x:new int[]{-4,4,12}){
            post(x,5,4,PALE);
            post(x,16,4,PALE);
            rail(x,4,5,16,accent);
        }
        for(int z:new int[]{5,10,16}){
            span(-4,12,4,z,PALE);
            span(-3,11,5,z,WHITE_STAINED_GLASS);
        }
        for(int x=0;x<=8;x++)rail(x,5,5,16,x%4==0?PALE:LIGHT_BLUE_STAINED_GLASS);
        span(2,6,6,5,accent);
        put(4,7,5,accent);
        put(4,5,4,accent);
        for(int x=-12;x<=12;x++)pave(x,3,accent);
    }

    private void nobel() {
        // Gold colonnade with an open central approach to the water tank.
        for(int s:SIDES){
            for(int i=0;i<3;i++)post(s*(6+4*i),3,4,CHISELED_QUARTZ_BLOCK);
            span(s<0?-14:6,s<0?-6:14,5,3,accent);
            span(s<0?-14:6,s<0?-6:14,5,4,SMOOTH_QUARTZ);
        }
        for(int x=-4;x<=4;x++)pave(x,3,Math.abs(x)%2==0?accent:FRAME);
    }

    private void quantum() {
        for(int z:new int[]{4,11})arch(-8,z,5,8,WHITE_CONCRETE);
        rail(-8,8,4,11,accent);
        for(int s:SIDES){
            rail(-8+4*s,7,4,11,LIGHT_BLUE_STAINED_GLASS);
            rail(-8+5*s,6,4,11,BLUE_CONCRETE);
        }
        for(int x=-10;x<=11;x++)pave(x,4,x%3==0?SEA_LANTERN:BLUE_CONCRETE);
    }

    private void industry() {
        for(int s:SIDES){
            for(int z:new int[]{3,14})post(4*s,z,6,FRAME);
            rail(4*s,6,3,14,accent);
            rail(4*s,7,3,14,IRON_BARS);
        }
        for(int z:new int[]{4,11}){
            span(-4,4,7,z,accent);
            span(-3,3,7,z+1,FRAME);
        }
        for(int x=-13;x<=13;x++)pave(x,2,x%2==0?accent:BLACK_CONCRETE);
    }

    private void centennial() {
        for(int s:SIDES){
            post(4*s,5,5,STONE_BRICKS);
            post(4*s,13,5,STONE_BRICKS);
            rail(4*s,5,5,13,accent);
        }
        halo(0,9,4,6,accent);
        halo(0,9,3,7,WHITE_STAINED_GLASS);
        for(int x=-4;x<=4;x++) {
            put(x,6,9,PALE);
            pave(x,4,accent);
        }
    }

    private void museum() {
        for(int x:new int[]{-15,-5,5,15}) {
            post(x,4,5,BRICKS);
            post(x,15,5,BRICKS);
            rail(x,6,4,15,DARK_OAK_PLANKS);
            rail(x,5,4,15,STRIPPED_SPRUCE_LOG);
        }
        for(int x:new int[]{-10,0,10}){
            for(int i=-5;i<=5;i++) {
                int y=8-Math.abs(i)/2;
                put(x+i,y,15,BRICKS);
                put(x+i,y,4,DARK_OAK_PLANKS);
                if(i%2==0)rail(x+i,y,5,14,i==0?BRICKS:BROWN_STAINED_GLASS);
            }
        }
        for(int x=-14;x<=14;x++)pave(x,3,x%4==0?SEA_LANTERN:SPRUCE_PLANKS);
    }

    private void precision() {
        // Graduated survey line and three gauge arches of increasing span.
        for(int x=-13;x<=13;x++){
            pave(x,3,x%2==0?BLACK_CONCRETE:WHITE_CONCRETE);
            if(x%5==0)pave(x,4,accent);
        }
        for(int z:new int[]{5,9,13}) {
            int h=4+(z-5)/4;
            arch(-10,z,4,h+2,FRAME);
            span(-12,-8,h+2,z,accent);
        }
        for(int x:new int[]{-5,5,15})beacon(x,14,5);
    }

    private void cosmos() {
        for(int s:SIDES)beacon(14*s,14,8);
        for(int x=-14;x<=14;x++) {
            int h=7+(int)Math.round(2*Math.cos(x*.38));
            put(x,h,15,x%4==0?SEA_LANTERN:accent);
            put(x,h-1,15,PURPLE_STAINED_GLASS);
            pave(x,3,x%3==0?LIGHT_BLUE_CONCRETE:BLACK_CONCRETE);
        }
        for(int x:new int[]{-5,5})post(x,15,6,FRAME);
        for(int i=0;i<6;i++){
            pave(i-4,4,SEA_LANTERN);
            pave(-4,4+i,SEA_LANTERN);
        }
    }

    private void engineering() {
        for(int x:new int[]{-15,-5,5,15}){
            for(int z:new int[]{5,15})post(x,z,9,FRAME);
            rail(x,9,5,15,accent);
            rail(x,10,5,15,IRON_BARS);
        }
        for(int s:SIDES){
            span(-15,15,9,14+s,accent);
            span(-15,15,10,14+s,IRON_BARS);
        }
        span(-2,2,10,14,FRAME);
        for(int x:new int[]{-13,-7,7,13})pave(x,4,accent);
    }

    private void sanctuary() {
        for(int x:new int[]{-15,-5,5,15}){
            post(x,4,5,DEEPSLATE_BRICKS);
            for(int z=4;z<=15;z++){
                int y=5+(z-4)/3;
                put(x,y,z,accent);
                put(x,y+1,z,BLUE_STAINED_GLASS);
            }
            post(x,15,8,DEEPSLATE_BRICKS);
        }
        for(int i=-14;i<=14;i++){
            put(i,8,15,i%5==0?SEA_LANTERN:FRAME);
            pave(i,3,i%2==0?accent:GRAY_CONCRETE);
        }
    }

    private void biology() {
        // Offset glass bands, like a paired ladder, lead from imaging to the optical clock.
        for(int x:new int[]{-15,-5,5,15})post(x,15,7,WHITE_CONCRETE);
        for(int x=-15;x<=15;x++){
            int a=(int)Math.round(1.48*Math.sin(x*.61));
            put(x,8+a,15,accent);
            put(x,8-a,15,WHITE_CONCRETE);
            if(x%2==0)for(int i=1-Math.abs(a);i<Math.abs(a);i++)put(x,8+i,15,LIGHT_BLUE_STAINED_GLASS);
        }
        for(int s:SIDES){
            post(s*5,3,4,PALE);
            rail(s*5,4,3,14,WHITE_STAINED_GLASS);
            span(s*5-1,s*5+1,5,3,accent);
            put(s*5,6,3,accent);
        }
    }

    private void waterfront() {
        for(int s:SIDES){
            for(int z:new int[]{5,15})post(5*s,z,5,PALE);
            rail(5*s,5,5,15,accent);
            rail(5*s,6,5,15,CYAN_STAINED_GLASS);
        }
        for(int i=-14;i<=14;i++){
            int z=3+(int)Math.round(Math.sin(i*.52));
            pave(i,z,CYAN_CONCRETE);
            pave(i,z+1,i%4==0?SEA_LANTERN:BLUE_CONCRETE);
        }
        for(int i=0;i<4;i++){
            int x=6+i*2;
            post(x,4,3+i%2,PRISMARINE_BRICKS);
            span(x,x+1,4+i%2,4,CYAN_STAINED_GLASS);
        }
        span(-5,5,6,15,accent);
    }
}
