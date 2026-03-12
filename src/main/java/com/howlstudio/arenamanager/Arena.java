package com.howlstudio.arenamanager;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
public class Arena {
    private final String id, name; private final int maxPlayers;
    private boolean open=true;
    private final Set<UUID> players=ConcurrentHashMap.newKeySet();
    public Arena(String id,String name,int max){this.id=id;this.name=name;this.maxPlayers=max;}
    public String getId(){return id;} public String getName(){return name;} public int getMaxPlayers(){return maxPlayers;}
    public boolean isOpen(){return open;} public void setOpen(boolean o){open=o;}
    public Set<UUID> getPlayers(){return players;} public int getPlayerCount(){return players.size();}
    public boolean isFull(){return players.size()>=maxPlayers;}
    public boolean join(UUID uid){if(!open||isFull()||players.contains(uid))return false;players.add(uid);return true;}
    public boolean leave(UUID uid){return players.remove(uid);}
    public String toConfig(){return id+"|"+name+"|"+maxPlayers+"|"+(open?"1":"0");}
    public static Arena fromConfig(String s){String[]p=s.split("\\|",4);if(p.length<4)return null;Arena a=new Arena(p[0],p[1],Integer.parseInt(p[2]));a.open="1".equals(p[3]);return a;}
}
