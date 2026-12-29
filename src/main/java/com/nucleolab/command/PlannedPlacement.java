package com.nucleolab.command;

import com.nucleolab.team.Access;
import com.nucleolab.oncology.StationTop;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.tree.CommandNode;
import com.nucleolab.machine.EquipmentBlock;
import com.nucleolab.server.Operations;
import com.nucleolab.server.Performance;
import com.nucleolab.server.WorkQueue;
import java.util.*;
import java.util.function.*;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import static net.minecraft.commands.Commands.*;
import static com.mojang.brigadier.arguments.IntegerArgumentType.*;

/** One invocation may contain a court, several wings, a utility plant and a walkway.
 * Collect them all before the first write. Commission only after the last write. */
public final class PlannedPlacement {
    private PlannedPlacement() {}
    private static final ThreadLocal<Plan> DRAWING=new ThreadLocal<>();
    private static final Map<MinecraftServer,WorkQueue<Plan>> QUEUES=new IdentityHashMap<>();
    private static int serial;

    public static void register() {
        NeoForge.EVENT_BUS.addListener(PlannedPlacement::tick);
        NeoForge.EVENT_BUS.addListener(PlannedPlacement::stop);
    }
    private static void stop(ServerStoppingEvent e) {
        QUEUES.remove(e.getServer()); // jobs hold world references and are deliberately session-local
    }
    private static void tick(ServerTickEvent.Post event) {
        var q=QUEUES.get(event.getServer());
        if(q!=null && !q.empty())
            q.run(Operations.blocks.getAsInt(),System.nanoTime()+Operations.micros.getAsInt()*1000L,System::nanoTime);
    }
    private static WorkQueue<Plan> queue(MinecraftServer server) {
        return QUEUES.computeIfAbsent(server,x->new WorkQueue<>());
    }
    private static Component text(String key,Object... args){
        return Component.translatable("ops.nucleolab.build."+key,args);
    }
    static void commands(CommandNode<CommandSourceStack> root) {
        var excluded=Set.of("status","handbook","discovery","climate","oncology","clinic","team","anchors","perf","build");
        for(var node:List.copyOf(root.getChildren())) if(!excluded.contains(node.getName())) decorate(root,node);
        root.addChild(literal("build").requires(s->s.hasPermission(2))
                .then(literal("status").executes(c->status(c.getSource())))
                .then(literal("cancel").executes(c->cancel(c.getSource(),-1))
                    .then(argument("job",integer(1)).executes(c->cancel(c.getSource(),getInteger(c,"job"))))).build());
    }
    private static void decorate(CommandNode<CommandSourceStack> parent,CommandNode<CommandSourceStack> node) {
        if(node.getName().equals("size")||node.getName().equals("upgrade"))return;
        for(var child:List.copyOf(node.getChildren()))decorate(node,child);
        var original=node.getCommand();
        if(original==null)return;
        // Brigadier merges matching nodes, retaining permissions, redirects, arguments and suggestions.
        parent.addChild(node.createBuilder().executes(c->run(c,original,false)).build());
        node.addChild(literal("instant").requires(s->s.hasPermission(2))
                .executes(c->run(c,original,true)).build());
    }
    private static int run(CommandContext<CommandSourceStack> context,Command<CommandSourceStack> cmd,boolean instant)
            throws CommandSyntaxException {
        var source=context.getSource();
        if(!(source.getEntity() instanceof ServerPlayer player))return cmd.run(context);
        boolean synchronous=instant || source.getServer() instanceof net.minecraft.gametest.framework.GameTestServer;
        return collect(source,player,synchronous,()->cmd.run(context));
    }
    @FunctionalInterface interface Action { int run() throws CommandSyntaxException; }
    static int collect(CommandSourceStack source,ServerPlayer player,boolean instant,Action draw) throws CommandSyntaxException {
        var plan=new Plan(source,player,instant);
        var outer=DRAWING.get();
        int result;
        DRAWING.set(plan);
        try {result=draw.run();}
        finally { if(outer==null)DRAWING.remove();else DRAWING.set(outer); }
        if(result==0 || plan.states.isEmpty() && !plan.preparing())return result;
        if(instant || !plan.preparing() && plan.states.size()<=Operations.threshold.getAsInt()) {
            if(!plan.ready(Long.MAX_VALUE))return 0;
            plan.states.forEach((pos,state)->{
                plan.level.setBlock(pos,state,Block.UPDATE_ALL);
                if(state.hasBlockEntity())Access.placed(plan.level.getBlockEntity(pos),player);
            });
            return plan.commission()?result:0;
        }
        var q=queue(source.getServer());
        if(!q.offer(plan,Operations.perBuilder.getAsInt(),Operations.perServer.getAsInt())) {
            source.sendFailure(text("limit"));return 0;
        }
        source.sendSuccess(()->plan.preparing()?plan.progress():text("queued",plan.id,plan.states.size()),false);
        return result;
    }
    private static int status(CommandSourceStack source) {
        var plans=queue(source.getServer()).snapshot();
        for(var job:plans)source.sendSuccess(job::progress,false);
        if(plans.isEmpty())source.sendSuccess(()->text("empty"),false);
        return 1;
    }
    private static int cancel(CommandSourceStack source,int id) {
        var q=queue(source.getServer());
        var who=source.getEntity()==null?null:source.getEntity().getUUID();
        boolean admin=source.hasPermission(Operations.operator.getAsInt());
        for(var job:q.snapshot()) if((id<0?job.owner().equals(who):id==job.id)
                && q.cancel(job.id,who,admin)) {
            source.sendSuccess(()->text("cancel",job.id,job.written),true);
            if(!job.owner().equals(who))job.notify("cancel",job.id,job.written);
            return 1;
        }
        source.sendFailure(text("missing"));return 0;
    }
    public static boolean reserved(ServerLevel level,BlockPos p) {
        var q=QUEUES.get(level.getServer());
        if(q==null||q.empty())return false;
        return q.any(job->job.level==level && job.contains(p));
    }

    /** Natural ground can stay in place. Containers and fluids cannot count as ground. */
    static boolean existingGround(ServerLevel level, BlockPos pos) {
        if (!available(level,pos)) return false;
        var state = level.getBlockState(pos);
        return !state.hasBlockEntity() && state.getFluidState().isEmpty()
                && state.isCollisionShapeFullBlock(level, pos);
    }
    private static boolean available(ServerLevel l,BlockPos p) {
        return l.isInWorldBounds(p) && l.getWorldBorder().isWithinBounds(p) && l.isLoaded(p);
    }
    private static Component blocked(BlockPos p) {
        return Component.translatable("command.nucleolab.blocked",p.getX(),p.getY(),p.getZ());
    }
    static boolean place(CommandSourceStack source,ServerLevel level,Map<BlockPos,BlockState> plan) {
        return add(source,level,plan,false);
    }
    /** Compact demos have always permitted replaceable dry vegetation. */
    static boolean replaceable(CommandSourceStack source,ServerLevel level,Map<BlockPos,BlockState> plan) {
        return add(source,level,plan,true);
    }
    private static boolean add(CommandSourceStack source,ServerLevel level,Map<BlockPos,BlockState> plan,boolean dry) {
        var batch=DRAWING.get();
        if(batch!=null && batch.level!=level)return false;
        if(batch!=null && batch.campus && !dry) {
            // A submitted sheet is complete. The queue reads it in order and checks every
            // position (including overlaps), with the same preconditions as synchronous builds.
            batch.sheets.addLast(new Sheet(plan,plan.entrySet().iterator()));
            return true;
        }
        for (var pos:plan.keySet()) {
            if(!available(level,pos)||reserved(level,pos)
                    || source.getEntity() instanceof ServerPlayer sp && !level.mayInteract(sp,pos)) {
                source.sendFailure(blocked(pos));return false;
            }
            var current=level.getBlockState(pos);
            if(!current.isAir()){
                if(!dry || !current.canBeReplaced() || current.hasBlockEntity() || !current.getFluidState().isEmpty()) {
                    source.sendFailure(blocked(pos));return false;
                }
                if(batch!=null)batch.replaced.put(pos,current);
            }
        }
        if (plan.values().stream().anyMatch(s -> s.getBlock() instanceof EquipmentBlock.Line))EquipmentBlock.orient(plan);
        if(batch==null)plan.forEach((pos,state)->level.setBlock(pos,state,Block.UPDATE_ALL));
        else for(var e:plan.entrySet()){
            var p=e.getKey().immutable();
            var previous=batch.states.putIfAbsent(p,e.getValue());
            if(previous!=null && !previous.equals(e.getValue())){
                source.sendFailure(blocked(p));return false;
            }
            batch.chunks.putIfAbsent(ChunkPos.asLong(p),p);
        }
        return true;
    }
    static int finish(IntSupplier action){
        var batch=DRAWING.get();
        if(batch==null)return action.getAsInt();
        batch.setup.add(action);
        return 1;
    }
    static boolean finishCheck(BooleanSupplier action){return finish(()->action.getAsBoolean()?1:0)>0;}

    /** Large clearance envelopes include empty space between spars and over the walkways.
     * Check each cell before writing anything, retaining the original interaction checks. */
    private record Volume(AABB bounds, Iterator<BlockPos> cells) {}
    static boolean survey(ServerPlayer player,BlockPos low,BlockPos high){
        var plan=DRAWING.get();
        if(plan==null || plan.instant || player!=plan.player)return false;
        var area=AABB.encapsulatingFullBlocks(low,high);
        if(area.getXsize()*area.getYsize()*area.getZsize()<4096)return false;
        plan.volumes.add(new Volume(area,BlockPos.betweenClosed(low.immutable(),high.immutable()).iterator()));
        return true;
    }
    /** A single, very large standalone drawing. Work is performed only on the server
     * thread. The site captures the original origin and orientation before enqueueing. */
    static boolean drawInStages(Map<BlockPos,BlockState> cells,List<Runnable> sections,
                                int minimumSize,Supplier<BlockPos> occupant){
        var plan=DRAWING.get();
        if(plan==null || plan.instant || !plan.states.isEmpty()
                || Operations.threshold.getAsInt()>=minimumSize)return false;
        plan.states=cells;
        plan.drafting=true;
        plan.paper.addAll(sections);
        plan.occupant=occupant;
        return true;
    }

    static BlockPos origin(ServerPlayer player) {
        var plan=DRAWING.get();
        return plan!=null && plan.player==player?plan.origin:player.blockPosition();
    }
    static net.minecraft.core.Direction forward(ServerPlayer player) {
        var plan=DRAWING.get();
        return plan!=null && plan.player==player?plan.forward:player.getDirection();
    }

    static boolean campus(List<Runnable> drawings,Action assemble){
        var plan=DRAWING.get();
        // These campus variants always exceed the default threshold. For higher
        // operator settings collect the exact block count before choosing a path.
        if(plan==null || plan.instant || Operations.threshold.getAsInt()>Operations.DEFAULT_THRESHOLD)return false;
        plan.paper.addAll(drawings);
        plan.campus=true;
        plan.sections.add(assemble);
        return true;
    }

    /** Delimit natural units such as a vessel or a whole annex. The instant command
     * executes the very same callbacks, in the same order, before returning. */
    static int section(Action action) throws CommandSyntaxException {
        var plan=DRAWING.get();
        if(plan==null || !plan.campus)return action.run();
        plan.sections.addLast(action);
        return 1;
    }
    static boolean stagingCampus(){
        var plan=DRAWING.get();
        return plan!=null && plan.campus;
    }
    private record Sheet(Map<BlockPos,BlockState> drawing, Iterator<Map.Entry<BlockPos,BlockState>> rows) {}

    private static final class Plan implements WorkQueue.Job {
        final ServerLevel level;
        final ServerPlayer player;
        final CommandSourceStack source;
        final int id=++serial;
        final boolean instant;
        final BlockPos origin;
        final net.minecraft.core.Direction forward;
        boolean campus;
        final Deque<Action> sections=new ArrayDeque<>();
        final Deque<Sheet> sheets=new ArrayDeque<>();
        Map<BlockPos,BlockState> states=new LinkedHashMap<>();
        final Map<BlockPos,BlockState> replaced=new HashMap<>();
        final List<Volume> volumes=new ArrayList<>();
        final Deque<Runnable> paper=new ArrayDeque<>();
        Supplier<BlockPos> occupant;
        Iterator<BlockPos> survey;
        int volume;
        boolean drafting;
        final Map<Long,BlockPos> chunks=new LinkedHashMap<>();
        final List<IntSupplier> setup=new ArrayList<>();
        Iterator<Map.Entry<BlockPos,BlockState>> iterator;
        Map.Entry<BlockPos,BlockState> current;
        int written,paused,lastReport,started;
        boolean done;
        Plan(CommandSourceStack source,ServerPlayer p,boolean instant) {
            this.source=source;player=p;level=p.serverLevel();this.instant=instant;
            origin=p.blockPosition().immutable();forward=p.getDirection();
        }
        boolean contains(BlockPos p){
            if(states.containsKey(p))return true;
            for(var area:volumes)if(area.bounds.contains(p.getX()+.5,p.getY()+.5,p.getZ()+.5))return true;
            return false;
        }
        private boolean reject(BlockPos p){
            done=true;
            source.sendFailure(blocked(p));
            if(!instant)notify("cancel",id,written);
            return false;
        }
        private boolean clear(BlockPos p){
            return available(level,p) && level.mayInteract(player,p)
                    && level.getBlockState(p).isAir() && !reserved(level,p);
        }
        boolean preparing(){return drafting || campus;}
        private boolean assemble(){
            var previous=DRAWING.get();
            DRAWING.set(this);
            try{return sections.removeFirst().run()>0;}
            catch(CommandSyntaxException ex){source.sendFailure(Component.literal(ex.getMessage()));return false;}
            finally{
                if(previous==null)DRAWING.remove();else DRAWING.set(previous);
            }
        }
        /** Merge the campus incrementally. Newly seen coordinates enter the reservation
         * map immediately. Nothing can be written until every sheet and volume is clear. */
        private boolean joinSheets(long deadline) {
            int count=0;
            while(!sheets.isEmpty()) {
                var sheet=sheets.getFirst();
                while(sheet.rows.hasNext()) {
                    if((count&127)==0 && (count>=2048 || System.nanoTime()>=deadline))return false;
                    count++;
                    var entry=sheet.rows.next();
                    var pos=entry.getKey().immutable();
                    if(!clear(pos))return reject(pos);
                    var state=EquipmentBlock.oriented(sheet.drawing,pos,entry.getValue());
                    var previous=states.putIfAbsent(pos,state);
                    if(previous!=null && !previous.equals(state))return reject(pos);
                    chunks.putIfAbsent(ChunkPos.asLong(pos),pos);
                }
                sheets.removeFirst();
            }
            if(states.isEmpty()){done=true;notify("cancel",id,written);return false;}
            campus=false;
            source.sendSuccess(()->text("queued",id,states.size()),false);
            return true;
        }
        boolean ready(long deadline){
            while(!paper.isEmpty()){
                if(System.nanoTime()>=deadline)return false;
                paper.removeFirst().run();
                if(campus)return false;
            }
            if(!sections.isEmpty()){
                if(System.nanoTime()>=deadline)return false;
                if(!assemble()){
                    done=true;notify("cancel",id,written);
                }
                return false;
            }
            if(campus && !joinSheets(deadline))return false;
            if(drafting){
                if(survey==null)survey=states.keySet().iterator();
                int n=0;
                while(survey.hasNext()){
                    if((n++&127)==0 && System.nanoTime()>=deadline)return false;
                    var p=survey.next();
                    if(!clear(p))return reject(p);
                    chunks.putIfAbsent(ChunkPos.asLong(p),p);
                }
                var conflict=occupant.get();
                if(conflict!=null)return reject(conflict);
                // All positions are now known, including adjoining lines from other sections.
                if(states.values().stream().anyMatch(s->s.getBlock() instanceof EquipmentBlock.Line))
                    EquipmentBlock.orient(states);
                drafting=false;
                source.sendSuccess(()->text("queued",id,states.size()),false);
            }
            while(volume<volumes.size()){
                var area=volumes.get(volume);
                int n=0;
                while(area.cells.hasNext()){
                    if((n++&127)==0 && System.nanoTime()>=deadline)return false;
                    var p=area.cells.next();
                    if(!clear(p))return reject(p.immutable());
                }
                for(var e:level.getEntitiesOfClass(LivingEntity.class,area.bounds,c->!c.isSpectator()))
                    return reject(e.blockPosition());
                volume++;
            }
            return true;
        }
        @Override public int id(){return id;}
        @Override public UUID owner(){return player.getUUID();}
        @Override public boolean finished(){return done;}
        boolean commission(){
            for(var initializer:setup)if(initializer.getAsInt()==0)return false;
            return true;
        }
        void notify(String key,Object... args){player.sendSystemMessage(text(key,args));}
        Component progress() {
            if(preparing() || volume<volumes.size())return text("survey",id,player.getName(),states.size());
            return text(paused!=0?"paused":"progress",id,player.getName(),written,states.size(),
                    100L*written/states.size(),level.dimension().location().toString());
        }
        void waitForChunk() {
            int t=level.getServer().getTickCount();
            if(paused==0){paused=t;player.sendSystemMessage(progress());}
            else if(t-paused>=20*Operations.pauseSeconds.getAsInt()){
                done=true;notify("cancel",id,written);
            }
        }
        @Override public int advance(int allowance,long deadline) {
            long start=Performance.begin(level,Performance.Part.BUILD,id);
            int before=written;
            try {
                if(player.isRemoved() || player.serverLevel()!=level) {
                    done=true;notify("cancel",id,written);
                } else step(allowance,deadline);
            } catch(RuntimeException ex) {
                done=true; notify("failed",id,written);
                com.mojang.logging.LogUtils.getLogger().error("Construction {} stopped at block {}",id,written,ex);
            } finally {Performance.end(level,Performance.Part.BUILD,start);}
            return written-before;
        }
        void step(int allowance,long deadline) {
            if(iterator==null){
                if(!ready(deadline))return;
                iterator=states.entrySet().iterator();
            }
            while(written<states.size() && allowance-->0 && System.nanoTime()-deadline<0) {
                if(current==null)current=iterator.next();
                var pos=current.getKey();
                if(!level.isLoaded(pos)){waitForChunk();return;}
                paused=0;
                var old=level.getBlockState(pos);
                // A station may have installed its own non-item upper cell in onPlace.
                // Only the exact planned pair is a successful no-op. Ordinary late blocks
                // (even a matching chest) and changed bases must still stop construction.
                var target=current.getValue();
                boolean attached=old==target && old.getBlock() instanceof StationTop
                        && states.containsKey(pos.below()) && StationTop.needed(states.get(pos.below()))
                        && level.getBlockState(pos.below())==states.get(pos.below());
                if(!level.isInWorldBounds(pos)||!level.getWorldBorder().isWithinBounds(pos)||!level.mayInteract(player,pos)
                        || (!attached && !old.isAir() && old!=replaced.get(pos))
                        || !level.getEntitiesOfClass(LivingEntity.class,new AABB(pos),e->!e.isSpectator()).isEmpty()
                        || old!=target && !level.setBlock(pos,target,Block.UPDATE_ALL)) {
                    reject(pos);return;
                }
                if(current.getValue().hasBlockEntity())Access.placed(level.getBlockEntity(pos),player);
                written++;
                current=null;
            }
            int now=level.getServer().getTickCount();
            if(written==states.size()){
                for(var p:chunks.values())if(!level.isLoaded(p)){waitForChunk();return;}
                paused=0;
                while(started<setup.size()){
                    if(System.nanoTime()-deadline>=0)return;
                    if(setup.get(started++).getAsInt()==0){
                        done=true;notify("failed",id,written);return;
                    }
                }
                done=true;
                notify("complete",id,written);
            } else if(now-lastReport>=40) {
                lastReport=now;player.displayClientMessage(progress(),true);
            }
        }
    }
}
