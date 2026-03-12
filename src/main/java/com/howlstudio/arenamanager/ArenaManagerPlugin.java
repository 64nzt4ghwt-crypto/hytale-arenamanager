package com.howlstudio.arenamanager;
import com.hypixel.hytale.server.core.command.system.CommandManager;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
/** ArenaManager — Create and manage named PvP arenas. Players queue and join arenas. */
public final class ArenaManagerPlugin extends JavaPlugin {
    private ArenaRegistry reg;
    public ArenaManagerPlugin(JavaPluginInit init){super(init);}
    @Override protected void setup(){
        System.out.println("[ArenaManager] Loading...");
        reg=new ArenaRegistry(getDataDirectory());
        CommandManager.get().register(reg.getArenaCommand());
        CommandManager.get().register(reg.getArenaAdminCommand());
        System.out.println("[ArenaManager] Ready. "+reg.getCount()+" arenas.");
    }
    @Override protected void shutdown(){if(reg!=null)reg.save();System.out.println("[ArenaManager] Stopped.");}
}
