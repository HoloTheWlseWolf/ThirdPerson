package me.honchkrow.thirdperson.kingdoms;

import it.unimi.dsi.fastutil.Pair;
import me.honchkrow.thirdperson.ThirdPerson;
import me.honchkrow.thirdperson.mysql.DB;
import me.honchkrow.thirdperson.mysql.DatabaseColumn;
import me.honchkrow.thirdperson.mysql.DatabaseTable;
import me.honchkrow.thirdperson.utils.Utils;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import javax.annotation.Nullable;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class KingdomManager {

    private final ThirdPerson main = ThirdPerson.getInstance();


    public Map<ChunkCoordinates, ClaimedChunk> allClaimedChunksMap = new HashMap<>();
    public Map<Integer, Kingdom> kingdomMap = new HashMap<>();


    public KingdomManager(){
        loadAllKingdoms();
        loadAllChunks();
        loadAllKingdomRanks();
        loadAllKingdomMembers();
    }
    public String kingdomMessage(String message){
        return Utils.tcc("&a&lKingdoms &7" + message);
    }

    public void createKingdom(String kingdomName, Player owner) {
        try {
            int kingdomID = DB.sendInsert(DatabaseTable.KINGDOMS, true, kingdomName, owner.getUniqueId().toString(), "Super cool kingdom.");
            Kingdom kingdom = new Kingdom(owner, kingdomID, true);
            kingdomMap.put(kingdomID, kingdom);
            main.getClassManager().getKingdomManager().setPlayerKingdom(owner.getUniqueId().toString(), kingdomID, "King");
            owner.sendMessage(Component.text(kingdomMessage("Successfully created kingdom &e" + kingdomName)));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void deleteKingdom(int kingdomId) {
        try {
            DB.sendDelete(DatabaseTable.KINGDOMS, Pair.of(DatabaseColumn.KINGDOM_ID, kingdomId));
            Kingdom kingdom = kingdomMap.get(kingdomId);
            //Update all the players kingdoms on deletion
            for (String uuid : kingdom.getMembers()){
                setPlayerKingdom(uuid, null, null);
            }
            kingdomMap.remove(kingdomId);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Kingdom getKingdom(int ID) {
        return kingdomMap.getOrDefault(ID, null);
    }

    /**
     * Will overwrite previous line if there is one
     * Set to null when leaving kingdom
     */
    public void setPlayerKingdom(String playerUUID, @Nullable Integer kingdomID, String rank) {
        try {
            //update the player table kingdom id
            DB.sendUpdate(DatabaseTable.PLAYERS, new Pair[]{Pair.of(DatabaseColumn.KINGDOM_ID, kingdomID)}, Pair.of(DatabaseColumn.PLAYER_UUID, playerUUID));

            //update the kingdom members id place
            DB.sendInsert(DatabaseTable.KINGDOM_MEMBERS, true, playerUUID, kingdomID, rank);
            //sets the player profile
            main.getClassManager().getPlayerManager().getCustomPlayer(playerUUID).setKingdomID(kingdomID);
            //adds the member if needed
            if (kingdomID != null) {
                getKingdom(kingdomID).addMember(playerUUID, rank);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * This will not overwrite any existing ranks so if a duplicate rank name is somehow created it will
     * just ignore it hopefully probably. This will return the unique rank id for the rank
     */
    public void createKingdomRank(String name, int kingdomID, int permissionLevel) {
        Bukkit.getScheduler().runTaskAsynchronously(main, () -> {
            // Collect default permission levels from enum
            List<Object> allValues = new ArrayList<>();
            allValues.add(kingdomID);
            allValues.add(name);
            allValues.add(permissionLevel);

            for (KingdomPermission permission : KingdomPermission.values()) {
                allValues.add(permission.getDefaultLevel());
            }

            try {
                // Pass all parameters flattened as varargs
                DB.sendInsert(DatabaseTable.KINGDOM_RANKS, false, allValues.toArray());

                KingdomRank rank = new KingdomRank(name);
                getKingdom(kingdomID).addRank(rank);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        });
    }

    public void loadKingdom(int id, String name, String ownerUUID, String description, LocalDateTime creationDateTime) {
        Kingdom kingdom = new Kingdom(ownerUUID, id, false);
        kingdom.setKingdomName(name);
        kingdom.setDescription(description);
        kingdom.setCreationDateTime(creationDateTime);
        kingdomMap.put(id, kingdom);
    }

    public void claimChunk(int x, int y, int kingdomID, String ownerUUID, int structureID) {
        if (getKingdom(kingdomID) == null) {
            throw new RuntimeException("Tried to load in a chunk to a non existent kingdom. Maybe the load order is wrong or maybe not idek bro.");
        }
        Kingdom kingdom = getKingdom(kingdomID);
        ClaimedChunk chunk = new ClaimedChunk(x, y, kingdomID);
        chunk.setChunkOwnerUUID(ownerUUID);
        chunk.setStructureID(structureID);
        ChunkCoordinates coordinates = new ChunkCoordinates(x, y);
        //Add the chunk to the chunk map
        allClaimedChunksMap.put(coordinates, chunk);

        //Add the chunk to the kingdom's claimed chunks
        kingdom.loadClaimedChunk(coordinates, chunk);
    }

    public void loadStructure() {

    }

    public void loadAllKingdoms() {
        try {
            List<Map<DatabaseColumn, Object>> allKingdomQueries =
                    DB.sendMultiLineQuery(DatabaseTable.KINGDOMS, new DatabaseColumn[]{DatabaseColumn.ALL});
            int number = 0;
            for (Map<DatabaseColumn, Object> kingdomData : allKingdomQueries) {
                int kingdomID = (int) kingdomData.get(DatabaseColumn.KINGDOM_ID);
                String kingdomName = (String) kingdomData.get(DatabaseColumn.KINGDOM_NAME);
                String ownerUUID = (String) kingdomData.get(DatabaseColumn.OWNER_UUID);
                String description = (String) kingdomData.get(DatabaseColumn.DESCRIPTION);
                LocalDateTime creationDateTime = (LocalDateTime) kingdomData.get(DatabaseColumn.DATE_TIME);
                loadKingdom(kingdomID, kingdomName, ownerUUID, description, creationDateTime);
                number++;
            }
            Bukkit.getConsoleSender().sendMessage(Utils.tcc("&aSuccessfully loaded &7(" + number + ") &aKingdoms."));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void loadAllChunks() {
        try {
            List<Map<DatabaseColumn, Object>> allChunkQueries =
                    DB.sendMultiLineQuery(DatabaseTable.CLAIMED_CHUNKS, new DatabaseColumn[]{DatabaseColumn.ALL});
            int number = 0;
            for (Map<DatabaseColumn, Object> chunkData : allChunkQueries) {
                int locX = (int) chunkData.get(DatabaseColumn.CHUNK_X);
                int locY = (int) chunkData.get(DatabaseColumn.CHUNK_Y);
                int kingdomID = (int) chunkData.get(DatabaseColumn.KINGDOM_ID);
                int structureID = (int) chunkData.get(DatabaseColumn.STRUCTURE_ID);
                String ownerUUID = (String) chunkData.get(DatabaseColumn.OWNER_UUID);
                claimChunk(locX, locY, kingdomID, ownerUUID, structureID);
                number++;

            }
            Bukkit.getConsoleSender().sendMessage(Utils.tcc("&aSuccessfully loaded &7(" + number + ") &aClaimed Chunks."));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void loadAllKingdomRanks(){
        try {
            List<Map<DatabaseColumn, Object>> allRankQueries =
                    DB.sendMultiLineQuery(DatabaseTable.KINGDOM_RANKS, new DatabaseColumn[]{DatabaseColumn.ALL});
            int number = 0;
            for (Map<DatabaseColumn, Object> rankData : allRankQueries) {
                int kingdomID = (int) rankData.get(DatabaseColumn.KINGDOM_ID);
                String rankName = (String) rankData.get(DatabaseColumn.KINGDOM_RANK);
                int permissionLevel = (int) rankData.get(DatabaseColumn.PERMISSION_LEVEL);
                int openChests = (int) rankData.get(DatabaseColumn.OPEN_CHEST_PERMISSION);
                int breakBlocks = (int) rankData.get(DatabaseColumn.BREAK_BLOCK_PERMISSION);
                int accessStructure = (int) rankData.get(DatabaseColumn.ACCESS_STRUCTURE_PERMISSION);
                int manageWorker = (int) rankData.get(DatabaseColumn.MANAGE_WORKER_PERMISSION);
                int manageStructureInventory = (int) rankData.get(DatabaseColumn.MANAGE_STRUCTURE_INVENTORY_PERMISSION);
                int manageStructureSettings = (int) rankData.get(DatabaseColumn.MANAGE_STRUCTURE_SETTINGS_PERMISSION);
                int placeStructure = (int) rankData.get(DatabaseColumn.PLACE_STRUCTURE_PERMISSION);
                int pickupStructure = (int) rankData.get(DatabaseColumn.PICKUP_STRUCTURE_PERMISSION);
                int promote = (int) rankData.get(DatabaseColumn.PROMOTE_PERMISSION);
                int manageRanks = (int) rankData.get(DatabaseColumn.MANAGE_RANKS_PERMISSION);
                int sellLand = (int) rankData.get(DatabaseColumn.SELL_LAND_PERMISSION);
                int purchaseLand = (int) rankData.get(DatabaseColumn.PURCHASE_LAND_PERMISSION);
                int claimChunks = (int) rankData.get(DatabaseColumn.CLAIM_CHUNKS_PERMISSION);

                KingdomRank rank = new KingdomRank(rankName);
                rank.setRankLevel(permissionLevel);
                rank.setPermissionLevel(KingdomPermission.OPEN_CHEST, openChests);
                rank.setPermissionLevel(KingdomPermission.PLACE_BLOCKS, breakBlocks);
                rank.setPermissionLevel(KingdomPermission.ACCESS_STRUCTURE, accessStructure);
                rank.setPermissionLevel(KingdomPermission.MANAGE_WORKER, manageWorker);
                rank.setPermissionLevel(KingdomPermission.MANAGE_STRUCTURE_INVENTORY, manageStructureInventory);
                rank.setPermissionLevel(KingdomPermission.MANAGE_STRUCTURE_SETTINGS, manageStructureSettings);
                rank.setPermissionLevel(KingdomPermission.PLACE_STRUCTURE, placeStructure);
                rank.setPermissionLevel(KingdomPermission.PICKUP_STRUCTURE, pickupStructure);
                rank.setPermissionLevel(KingdomPermission.PROMOTE, promote);
                rank.setPermissionLevel(KingdomPermission.MANAGE_RANKS, manageRanks);
                rank.setPermissionLevel(KingdomPermission.SELL_LAND, sellLand);
                rank.setPermissionLevel(KingdomPermission.PURCHASE_LAND, purchaseLand);
                rank.setPermissionLevel(KingdomPermission.CLAIM_CHUNKS, claimChunks);

                Kingdom kingdom = getKingdom(kingdomID);
                kingdom.addRank(rank);
                number++;
            }
            Bukkit.getConsoleSender().sendMessage(Utils.tcc("&aSuccessfully loaded &7(" + number + ") &aKingdom Ranks."));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void loadAllKingdomMembers(){
        List<Map<DatabaseColumn, Object>> allKingdomMembers =
                null;
        int number = 0;
        try {
            allKingdomMembers = DB.sendMultiLineQuery(DatabaseTable.KINGDOM_MEMBERS, new DatabaseColumn[]{DatabaseColumn.ALL});
            for (Map<DatabaseColumn, Object> memberData : allKingdomMembers) {
                String playerID = (String) memberData.get(DatabaseColumn.PLAYER_UUID);
                int kingdomID = (int) memberData.get(DatabaseColumn.KINGDOM_ID);
                LocalDateTime timeJoined = (LocalDateTime) memberData.get(DatabaseColumn.DATE_TIME);
                String rank = (String) memberData.get(DatabaseColumn.KINGDOM_RANK);

                Kingdom kingdom = getKingdom(kingdomID);
                kingdom.addMember(playerID, rank);
                number++;
            }
            Bukkit.getConsoleSender().sendMessage(Utils.tcc("&aSuccessfully loaded &7(" + number + ") &aKingdom Members."));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

}
