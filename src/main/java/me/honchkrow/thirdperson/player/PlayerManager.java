package me.honchkrow.thirdperson.player;

import it.unimi.dsi.fastutil.Pair;
import me.honchkrow.thirdperson.ThirdPerson;
import me.honchkrow.thirdperson.mysql.DB;
import me.honchkrow.thirdperson.mysql.DatabaseColumn;
import me.honchkrow.thirdperson.mysql.DatabaseTable;
import me.honchkrow.thirdperson.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class PlayerManager {

    private Map<String, KingdomPlayer> playerMap = new HashMap<>();


    private Set<KingdomPlayer> dirtyPlayers = new HashSet<>();

    private Set<KingdomPlayer> cleanedPlayers = new HashSet<>();

    private final int databaseSyncIntervalSeconds = 10;


    public PlayerManager(){
        Bukkit.getScheduler().runTaskTimer(ThirdPerson.getInstance(), run -> {
            asyncUpdateDirtyPlayers();
        }, databaseSyncIntervalSeconds * 20, databaseSyncIntervalSeconds * 20);
    }

    public void addPlayer(Player p, KingdomPlayer customPlayer){
        playerMap.put(p.getUniqueId().toString(), customPlayer);
        makePlayerDirty(customPlayer);

    }
    public void addPlayer(String uuid, KingdomPlayer customPlayer){
        playerMap.put(uuid, customPlayer);
        makePlayerDirty(customPlayer);
    }

    public void makePlayerDirty(KingdomPlayer player){
        dirtyPlayers.add(player);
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

    public void asyncUpdateDirtyPlayers(){
        Bukkit.getScheduler().runTaskAsynchronously(ThirdPerson.getInstance(), run -> {
            int numberOfDirtyPlayers = dirtyPlayers.size();
            for (KingdomPlayer player : dirtyPlayers){
                updatePlayer(player);
            }
            dirtyPlayers.removeAll(cleanedPlayers);
            Bukkit.getConsoleSender().sendMessage(Utils.tcc("&aSuccessfully cleaned &7(" + numberOfDirtyPlayers + " Cleaned/ " + dirtyPlayers.size() + " Remaining) &aplayers to the database."));
        });
    }

    public void updatePlayer(KingdomPlayer player){
        try {
            DB.sendInsert(DatabaseTable.PLAYERS, true,
                    player.getUuid(),
                    player.getKingdomID(), null);
            cleanedPlayers.add(player);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void loadPlayer(String uuid){
        KingdomPlayer player = new KingdomPlayer(uuid);
        try {
            Map<DatabaseColumn, Object> results = DB.sendQuery(DatabaseTable.PLAYERS,
                    new DatabaseColumn[]{DatabaseColumn.KINGDOM_ID}, Pair.of(DatabaseColumn.PLAYER_UUID, uuid));
            if (results != null) {
                Integer kingdomID = (Integer) results.get(DatabaseColumn.KINGDOM_ID);
                player.setKingdomID(kingdomID);
                Bukkit.getConsoleSender().sendMessage(Utils.tcc("&aSuccessfully loaded player with uuid " + uuid + " and Kingdom ID: " + kingdomID));
            }
        } catch (SQLException e) {
            Bukkit.getConsoleSender().sendMessage(Utils.tcc("&eDidn't find any player data for player with uuid " +
                    uuid + " it's probably their first time joining but it could be an error... (sql error)"));
        }
        addPlayer(uuid, player);
    }

}
