package com.nucleolab.server;

import java.util.*;
import java.util.function.LongSupplier;

/** Server-thread round robin. A stalled project cannot spend another project's allowance. */
public final class WorkQueue<J extends WorkQueue.Job> {
    public interface Job {
        UUID owner();
        int id();
        int advance(int maxWrites, long deadline);
        boolean finished();
    }
    private final Deque<J> jobs=new ArrayDeque<>();
    public List<J> snapshot() { return List.copyOf(jobs); }
    public boolean any(java.util.function.Predicate<J> test){
        for(var job:jobs)if(test.test(job))return true;
        return false;
    }
    public boolean empty() { return jobs.isEmpty(); }
    public boolean offer(J job,int personal,int global) {
        if(jobs.size()>=global || jobs.stream().filter(j->j.owner().equals(job.owner())).count()>=personal) return false;
        jobs.addLast(job);
        return true;
    }
    public boolean cancel(int id,UUID who,boolean admin) {
        return jobs.removeIf(j->j.id()==id && (admin || j.owner().equals(who)));
    }
    public int run(int allowance,long deadline,LongSupplier now) {
        int n=jobs.size(),writes=0;
        while(n>0 && writes<allowance && now.getAsLong()-deadline<0) {
            J job=jobs.removeFirst();
            int slice=(allowance-writes+n-1)/n--;
            writes+=job.advance(slice,deadline);
            if(!job.finished())jobs.addLast(job);
        }
        return writes;
    }
}
