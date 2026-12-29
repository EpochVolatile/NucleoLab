package com.nucleolab.server;

import java.util.*;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import static net.minecraft.commands.Commands.literal;

/** Per-level measurements. No world or block reference is retained by a counter. */
public final class Performance {
    public enum Part { FIELD, GRID, REACTOR, CLIMATE, ROVER, BUILD }
    private static final int WINDOW=200;
    private static final Map<ServerLevel,Counter[]> LEVELS=new WeakHashMap<>();
    private Performance() {}

    private static final class Counter {
        private final Long2IntOpenHashMap sites=new Long2IntOpenHashMap();
        private final long[] ns=new long[512];
        private final int[] when=new int[ns.length];
        int head,size,nextCleanup,calls;
        long begin(long site,int now) {
            if (now-nextCleanup>=0) {
                prune(now);
                nextCleanup=now+WINDOW;
            }
            sites.put(site,now);
            return calls++ % Operations.samples.getAsInt()==0 ? System.nanoTime() : 0L;
        }
        void prune(int now) {
            var it=sites.values().iterator();
            while(it.hasNext()) if(now-it.nextInt()>=WINDOW) it.remove();
        }
        void add(long start,int now) {
            ns[head]=Math.max(0L,System.nanoTime()-start);
            when[head]=now;
            head=(head+1)%ns.length;
            size=Math.min(size+1,ns.length);
        }
        boolean active(int now){prune(now);return !sites.isEmpty();}
        Component line(Part part,int now) {
            prune(now);
            long[] active=new long[size];
            long total=0;
            int n=0;
            for(int i=0;i<size;i++) if(now-when[i]<WINDOW) {
                total+=ns[i];
                active[n++]=ns[i];
            }
            Arrays.sort(active,0,n);
            var key=Component.translatable("ops.nucleolab.perf."+part.name().toLowerCase(Locale.ROOT));
            return Component.translatable("ops.nucleolab.perf.row",key,sites.size(),n,
                    n==0?"–":String.format(Locale.ROOT,"%.1f",total/(1000.0*n)),
                    n==0?"–":String.format(Locale.ROOT,"%.1f",active[(95*n-1)/100]/1000.0));
        }
    }
    private static Counter[] level(ServerLevel world) {
        return LEVELS.computeIfAbsent(world,l->Arrays.stream(Part.values()).map(x->new Counter()).toArray(Counter[]::new));
    }
    public static long begin(ServerLevel world,Part part,long identity) {
        if(!world.getServer().isSameThread()) return 0L;
        return level(world)[part.ordinal()].begin(identity,world.getServer().getTickCount());
    }
    public static void end(ServerLevel world,Part part,long start) {
        if(start!=0L)level(world)[part.ordinal()].add(start,world.getServer().getTickCount());
    }
    public static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> command() {
        return literal("perf").requires(s->s.hasPermission(Operations.operator.getAsInt()))
                .executes(c->report(c.getSource(),false))
                .then(literal("reset").executes(c->report(c.getSource(),true)));
    }
    static int report(CommandSourceStack source,boolean reset) {
        for(var l:source.getServer().getAllLevels()){
            if(reset) { LEVELS.remove(l); continue; }
            var counters=level(l);
            if(l!=source.getLevel() && Arrays.stream(counters).noneMatch(c->c.active(l.getServer().getTickCount())))continue;
            source.sendSuccess(()->Component.translatable("ops.nucleolab.perf.header",l.dimension().location().toString(),WINDOW),false);
            for(var p:Part.values()){
                var line=counters[p.ordinal()].line(p,l.getServer().getTickCount());
                source.sendSuccess(()->line,false);
            }
        }
        if(reset)source.sendSuccess(()->Component.translatable("ops.nucleolab.perf.reset"),true);
        return 1;
    }
}
