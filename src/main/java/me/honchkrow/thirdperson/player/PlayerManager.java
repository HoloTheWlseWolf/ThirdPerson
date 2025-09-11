package me.honchkrow.thirdperson.player;

import me.honchkrow.thirdperson.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class PlayerManager {

    private Map<String, KingdomPlayer> playerMap = new HashMap<>();


    private Set<KingdomPlayer> dirtyPlayers = new HashSet<>();


    public PlayerManager(){

    }

    public void addPlayer(Player p, KingdomPlayer customPlayer){
        playerMap.put(p.getUniqueId().toString(), customPlayer);
        Bukkit.getConsoleSender().sendMessage(Utils.tcc("&aSuccessfully created player for " + p.getName(), '&'));
    }

    public KingdomPlayer getCustomPlayer(Player p){
       return playerMap.get(p.getUniqueId().toString());
    }
    public KingdomPlayer getCustomPlayer(String uuid){
        return playerMap.get(uuid);
    }
    public void removeCustomPlayer(Player p){
        playerMap.remove(p.getUniqueId().toString());
        Bukkit.getConsoleSender().sendMessage(Utils.tcc("&6Successfully unloaded player for " + p.getName(), '&'));
    }
    public void removeCustomPlayer(String uuid){
        playerMap.remove(uuid);
        Bukkit.getConsoleSender().sendMessage(Utils.tcc("&6Successfully unloaded player for " + uuid, '&'));
    }

}
