package com.nucleolab.server;

import com.nucleolab.grid.AnchorPolicy;
import com.nucleolab.team.AccessPolicy;
import com.nucleolab.team.Roster;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static com.nucleolab.grid.AnchorPolicy.State.*;
import static com.nucleolab.team.AccessPolicy.Right.*;
import static org.junit.jupiter.api.Assertions.*;

class OperationsTest {
    static final UUID A=new UUID(1,1), B=new UUID(2,2), C=new UUID(3,3);
    static class Site implements WorkQueue.Job {
        final int id;
        final UUID owner;
        int left=900;
        Site(int id,UUID owner){this.id=id;this.owner=owner;}
        public int id(){return id;}
        public UUID owner(){return owner;}
        public int advance(int max,long deadline){int n=Math.min(max,left);left-=n;return n;}
        public boolean finished(){return left==0;}
    }
    @Test void oneBudgetAcrossAllJobsAndNoWritesAfterCancellation(){
        var q=new WorkQueue<Site>();
        var a=new Site(1,A);
        var b=new Site(2,B);
        assertTrue(q.offer(a,1,2));
        assertFalse(q.offer(new Site(3,A),1,2));
        assertTrue(q.offer(b,1,2));
        assertFalse(q.offer(new Site(4,C),1,2));
        assertEquals(0,q.run(512,50,()->50));
        assertEquals(512,q.run(512,50,()->1));
        assertEquals(644,a.left);
        assertEquals(644,b.left);
        assertFalse(q.cancel(2,A,false));
        assertTrue(q.cancel(2,B,false));
        assertEquals(512,q.run(512,50,()->2));
        assertEquals(132,q.run(512,50,()->2));
        assertTrue(q.empty());
        assertEquals(644,b.left);
    }
    @Test void readOnlyAndPrivateAreDifferentForVisitorsAndTeammates(){
        for(var mode:AccessPolicy.values()){
            assertEquals(WRITE,mode.right(A,A,false,false));
            assertEquals(WRITE,mode.right(A,B,false,true));
        }
        assertEquals(WRITE,AccessPolicy.PUBLIC.right(null,B,false,false));
        assertEquals(WRITE,AccessPolicy.TEAM_VISITOR_READONLY.right(A,B,true,false));
        assertEquals(READ,AccessPolicy.TEAM_VISITOR_READONLY.right(A,B,false,false));
        assertEquals(HIDDEN,AccessPolicy.PRIVATE.right(A,B,true,false));
        assertEquals(HIDDEN,AccessPolicy.PRIVATE.right(A,B,false,false));
        assertEquals(AccessPolicy.PUBLIC,AccessPolicy.PRIVATE.next());
    }
    @Test void transferInvalidatesOldInvitationsAndNamesCannotConferMembership(){
        var r=new Roster();
        assertEquals(Roster.Result.OK,r.create(A,"Lead","北站_A"));
        assertEquals(Roster.Result.TAKEN,r.create(B,"Beta","北站_a"));
        assertEquals(Roster.Result.INVITATION,r.accept(C,"Lead","北站_A"));
        assertFalse(r.together(B,C));
        r.invite(A,B);r.invite(A,C);
        assertEquals(Roster.Result.OK,r.accept(B,"Beta","北站_A"));
        assertTrue(r.together(A,B));
        assertEquals(Roster.Result.TRANSFER,r.leave(A));
        assertEquals(Roster.Result.OK,r.manage(A,B,true));
        assertEquals(Roster.Result.INVITATION,r.accept(C,"Gamma","北站_A"));
        assertEquals(Roster.Result.LEADER,r.manage(A,B,false));
        assertEquals(Roster.Result.OK,r.manage(B,A,false));
        assertFalse(r.together(A,B));
        assertEquals(Roster.Result.OK,r.leave(B));
        assertEquals(Roster.Result.OK,r.create(C,"Gamma","北站_A"));
    }
    @Test void ticketsRespectBothQuotasAndOfflineBoundary(){
        assertEquals(1,AnchorPolicy.count(0));
        assertEquals(25,AnchorPolicy.count(2));
        assertEquals(0,AnchorPolicy.count(-1));
        assertEquals(DISABLED,AnchorPolicy.evaluate(false,2,6,0,0,true,0,0,5));
        assertEquals(LIMIT,AnchorPolicy.evaluate(true,2,6,2,4,true,0,0,5));
        assertEquals(LIMIT,AnchorPolicy.evaluate(true,2,6,1,6,true,0,0,5));
        assertEquals(ACTIVE,AnchorPolicy.evaluate(true,2,0,0,-1,false,15,300014,5));
        assertEquals(OFFLINE,AnchorPolicy.evaluate(true,2,6,1,4,false,15,300015,5));
        assertEquals(OFFLINE,AnchorPolicy.evaluate(true,2,6,1,4,false,20,20,0));
        assertEquals(ACTIVE,AnchorPolicy.evaluate(true,2,6,1,4,true,15,400000,5));
    }
}
