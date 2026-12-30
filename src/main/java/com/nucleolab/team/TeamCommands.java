package com.nucleolab.team;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;

import java.util.Locale;
import static net.minecraft.commands.Commands.*;
import static com.mojang.brigadier.arguments.StringArgumentType.*;

public final class TeamCommands {
    private TeamCommands() {}
    public static LiteralArgumentBuilder<CommandSourceStack> commands(){
        return literal("team").executes(c->info(c.getSource()))
                .then(literal("info").executes(c->info(c.getSource())))
                .then(literal("create").then(argument("name",greedyString())
                        .executes(c->edit(c.getSource(),"create",getString(c,"name").strip(),null))))
                .then(literal("accept").then(argument("name",greedyString())
                        .executes(c->edit(c.getSource(),"accept",getString(c,"name").strip(),null))))
                .then(literal("invite").then(argument("player",EntityArgument.player())
                        .executes(c->edit(c.getSource(),"invite","",EntityArgument.getPlayer(c,"player")))))
                .then(literal("kick").then(argument("player",word())
                        .executes(c->edit(c.getSource(),"kick",getString(c,"player"),null))))
                .then(literal("transfer").then(argument("player",word())
                        .executes(c->edit(c.getSource(),"transfer",getString(c,"player"),null))))
                .then(literal("leave").executes(c->edit(c.getSource(),"leave","",null)));
    }
    private static int deny(CommandSourceStack source,Roster.Result r){
        source.sendFailure(Access.text("team."+r.name().toLowerCase(Locale.ROOT)));return 0;
    }
    private static int info(CommandSourceStack source)throws CommandSyntaxException{
        var player=source.getPlayerOrException();
        var t=ResearchData.get(player.serverLevel()).roster.team(player.getUUID());
        Collective.info(player);
        if(t==null)return 1;
        source.sendSuccess(()->Access.text("team.info",t.name(),t.members().get(t.lead()),String.join(", ",t.members().values())),false);
        return 1;
    }
    private static int edit(CommandSourceStack source,String action,String value,ServerPlayer target)throws CommandSyntaxException{
        var p=source.getPlayerOrException();
        var d=ResearchData.get(p.serverLevel());
        var r=d.roster;
        var id=p.getUUID();
        var name=p.getGameProfile().getName();
        var t=r.team(id);
        var selected=t==null?null:t.named(value);
        var result=switch(action) {
            case "create" -> r.create(id,name,value);
            case "accept" -> r.accept(id,name,value);
            case "leave" -> r.leave(id);
            case "invite" -> r.invite(id,target.getUUID());
            default -> r.manage(id,selected,action.equals("transfer"));
        };
        if(result!=Roster.Result.OK)return deny(source,result);
        d.setDirty();
        if(target==null)Collective.rosterChanged(p,t,selected);
        if(target!=null) {
            target.sendSystemMessage(Access.text("team.offer",name,t.name()));
            source.sendSuccess(()->Access.text("team.sent",target.getDisplayName()),false);
        }else if(action.equals("leave")) source.sendSuccess(()->Access.text("team.left",t.name()),false);
        else {
            if(selected!=null) {
                var changed=p.server.getPlayerList().getPlayer(selected);
                if(changed!=null)changed.sendSystemMessage(Access.text(action.equals("transfer")?"team.transferLeader":"team.kick",t.name()));
            }
            info(source);
        }
        return 1;
    }
}
