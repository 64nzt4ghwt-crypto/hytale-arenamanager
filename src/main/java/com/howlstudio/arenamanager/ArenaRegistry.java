package com.howlstudio.arenamanager;
import com.hypixel.hytale.component.Ref; import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import java.nio.file.*; import java.util.*;
public class ArenaRegistry {
    private final Path dataDir;
    private final Map<String,Arena> arenas=new LinkedHashMap<>();
    private final Map<UUID,String> playerArena=new HashMap<>();
    public ArenaRegistry(Path d){this.dataDir=d;try{Files.createDirectories(d);}catch(Exception e){}load();}
    public int getCount(){return arenas.size();}
    public void save(){try{StringBuilder sb=new StringBuilder();for(Arena a:arenas.values())sb.append(a.toConfig()).append("\n");Files.writeString(dataDir.resolve("arenas.txt"),sb.toString());}catch(Exception e){}}
    private void load(){try{Path f=dataDir.resolve("arenas.txt");if(!Files.exists(f))return;for(String l:Files.readAllLines(f)){Arena a=Arena.fromConfig(l);if(a!=null)arenas.put(a.getId(),a);}}catch(Exception e){}}
    public AbstractPlayerCommand getArenaCommand(){
        return new AbstractPlayerCommand("arena","Arena commands. /arena list | join <id> | leave | info <id>"){
            @Override protected void execute(CommandContext ctx,Store<EntityStore> store,Ref<EntityStore> ref,PlayerRef playerRef,World world){
                String[]args=ctx.getInputString().trim().split("\\s+",2);String sub=args.length>0?args[0].toLowerCase():"list";
                switch(sub){
                    case"list",""->{if(arenas.isEmpty()){playerRef.sendMessage(Message.raw("[Arena] No arenas configured."));break;}playerRef.sendMessage(Message.raw("=== Arenas ==="));for(Arena a:arenas.values())playerRef.sendMessage(Message.raw("  §6"+a.getId()+"§r — "+a.getName()+" ["+a.getPlayerCount()+"/"+a.getMaxPlayers()+"] "+(a.isOpen()?"§aOPEN":"§cCLOSED")));}
                    case"join"->{if(args.length<2){playerRef.sendMessage(Message.raw("Usage: /arena join <id>"));break;}Arena a=arenas.get(args[1].toLowerCase());if(a==null){playerRef.sendMessage(Message.raw("[Arena] Not found: "+args[1]));break;}if(a.isFull()){playerRef.sendMessage(Message.raw("[Arena] Full! ("+a.getPlayerCount()+"/"+a.getMaxPlayers()+")"));break;}if(!a.isOpen()){playerRef.sendMessage(Message.raw("[Arena] Closed."));break;}String prev=playerArena.get(playerRef.getUuid());if(prev!=null&&arenas.containsKey(prev))arenas.get(prev).leave(playerRef.getUuid());a.join(playerRef.getUuid());playerArena.put(playerRef.getUuid(),a.getId());playerRef.sendMessage(Message.raw("[Arena] Joined §6"+a.getName()+"§r ("+a.getPlayerCount()+"/"+a.getMaxPlayers()+")"));}
                    case"leave"->{String aid=playerArena.remove(playerRef.getUuid());if(aid==null){playerRef.sendMessage(Message.raw("[Arena] Not in an arena."));break;}Arena a=arenas.get(aid);if(a!=null)a.leave(playerRef.getUuid());playerRef.sendMessage(Message.raw("[Arena] Left arena."));}
                    case"info"->{if(args.length<2)break;Arena a=arenas.get(args[1].toLowerCase());if(a==null){playerRef.sendMessage(Message.raw("[Arena] Not found: "+args[1]));break;}playerRef.sendMessage(Message.raw("[Arena] §6"+a.getName()+"§r: "+a.getPlayerCount()+"/"+a.getMaxPlayers()+" players, "+(a.isOpen()?"§aOPEN":"§cCLOSED")));}
                    default->playerRef.sendMessage(Message.raw("Usage: /arena list|join|leave|info"));
                }
            }
        };
    }
    public AbstractPlayerCommand getArenaAdminCommand(){
        return new AbstractPlayerCommand("arenacreate","[Admin] Create arena. /arenacreate <id> <name> <maxPlayers>"){
            @Override protected void execute(CommandContext ctx,Store<EntityStore> store,Ref<EntityStore> ref,PlayerRef playerRef,World world){
                String[]args=ctx.getInputString().trim().split("\\s+",3);if(args.length<3){playerRef.sendMessage(Message.raw("Usage: /arenacreate <id> <name> <maxPlayers>"));return;}
                try{int max=Integer.parseInt(args[2]);Arena a=new Arena(args[0].toLowerCase(),args[1],max);arenas.put(a.getId(),a);save();playerRef.sendMessage(Message.raw("[Arena] Created §6"+a.getName()+"§r (max "+max+") — ID: "+a.getId()));}
                catch(Exception e){playerRef.sendMessage(Message.raw("[Arena] Invalid maxPlayers value."));}
            }
        };
    }
}
