package com.nucleolab.team;

import java.util.UUID;

/** Only the owner or an operator can re-key a device, including while it is public. */
public enum AccessPolicy {
    PUBLIC, TEAM_VISITOR_READONLY, PRIVATE;
    public enum Right { HIDDEN, READ, WRITE }
    public AccessPolicy next() { return values()[(ordinal()+1)%values().length]; }
    public Right right(UUID owner,UUID player,boolean teammates,boolean operator) {
        if(this==PUBLIC || operator || owner.equals(player))return Right.WRITE;
        if(this==PRIVATE)return Right.HIDDEN;
        return teammates?Right.WRITE:Right.READ;
    }
}
