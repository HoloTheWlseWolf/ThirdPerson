package me.honchkrow.thirdperson.kingdoms;

import it.unimi.dsi.fastutil.Pair;
import lombok.Getter;
import me.honchkrow.thirdperson.ThirdPerson;
import me.honchkrow.thirdperson.mysql.DB;
import me.honchkrow.thirdperson.mysql.DatabaseColumn;
import me.honchkrow.thirdperson.mysql.DatabaseTable;
import me.honchkrow.thirdperson.player.KingdomPlayer;
import me.honchkrow.thirdperson.utils.Utils;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.*;

public class KingdomManager {

    private final ThirdPerson main = ThirdPerson.getInstance();

    @Getter
    private final Set<Integer> dirtyKingdoms = new HashSet<>();
    @Getter
    private final Set<KingdomRank> dirtyRanks = new HashSet<>();
    @Getter
    private final Set<KingdomMember> dirtyMembers = new HashSet<>();
    @Getter
    private final Set<ClaimedChunk> dirtyChunks = new HashSet<>();

    @Getter
    private final Set<Integer> cleanedKingdoms = new HashSet<>();
    @Getter
    private final Set<KingdomRank> cleanedRanks = new HashSet<>();
    @Getter
    private final Set<KingdomMember> cleanedMembers = new HashSet<>();
    @Getter
    private final Set<ClaimedChunk> cleanedChunks = new HashSet<>();

    private final int secondsBetweenDatabaseUpdates = 10;

    @Getter
    private final Map<ChunkCoordinates, ClaimedChunk> allClaimedChunksMap = new HashMap<>();
    @Getter
    private final Map<Integer, Kingdom> kingdomMap = new HashMap<>();


    public KingdomManager() {
        loadAllKingdoms();
        loadAllChunks();
        loadAllKingdomRanks();
        loadAllKingdomMembers();

        Bukkit.getScheduler().runTaskTimer(main, run -> {
            asyncDatabaseUpdate();
        }, secondsBetweenDatabaseUpdates * 20, secondsBetweenDatabaseUpdates * 20);
    }

    public String kingdomMessage(String message) {
        return Utils.tcc("&a&lKingdoms &7" + message);
    }

    public void markKingdomDirty(Kingdom kingdom) {
        dirtyKingdoms.remove(kingdom.getKingdomID());
        dirtyKingdoms.add(kingdom.getKingdomID());
    }

    public Kingdom getKingdom(int ID) {
        return kingdomMap.getOrDefault(ID, null);
    }


    public ClaimedChunk getClaimedChunk(ChunkCoordinates chunkCoordinates) {
        return allClaimedChunksMap.getOrDefault(chunkCoordinates, null);
    }

    /**
     * Will overwrite previous line if there is one
     * Set to null when leaving kingdom
     */
    public void updateKingdomMember(KingdomMember member) {
        try {
            //update the kingdom members id place
            DB.sendInsert(DatabaseTable.KINGDOM_MEMBERS, true, member.getUuid(), member.getKingdomID(), member.getRank());
            cleanedMembers.add(member);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void deleteKingdomMember(KingdomMember member) {
        try {
            //update the kingdom members id place
            String uuid = member.getUuid();
            KingdomPlayer kingdomPlayer = main.getClassManager().getPlayerManager().getCustomPlayer(uuid);
            kingdomPlayer.setKingdomID(null);
            DB.sendDelete(DatabaseTable.KINGDOM_MEMBERS, Pair.of(DatabaseColumn.PLAYER_UUID, member.getUuid()));
            cleanedMembers.add(member);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void updateKingdomRank(KingdomRank rank) {
        try {
            List<Object> allValues = new ArrayList<>();
            allValues.add(rank.getKingdomID());
            allValues.add(rank.getRankName());
            allValues.add(rank.getColor());
            allValues.add(rank.getRankLevel());

            for (KingdomPermission permission : KingdomPermission.values()) {
                allValues.add(rank.getPermissionLevel(permission));
            }
            DB.sendInsert(DatabaseTable.KINGDOM_RANKS, true, allValues.toArray());
            cleanedRanks.add(rank);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void deleteKingdomRank(KingdomRank rank) {
        try {
            //update the kingdom members id place
            DB.sendDelete(DatabaseTable.KINGDOM_RANKS, Pair.of(DatabaseColumn.KINGDOM_ID, rank.getKingdomID()), Pair.of(DatabaseColumn.KINGDOM_RANK, rank.getRankName()));
            cleanedRanks.add(rank);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void updateClaimedChunk(ClaimedChunk chunk) {
        try {
            //update the kingdom members id place
            if (chunk.getKingdomID() == null) {
                deleteClaimedChunk(chunk);
            } else {
                DB.sendInsert(DatabaseTable.CLAIMED_CHUNKS, true, chunk.getX(), chunk.getY(), chunk.getKingdomID(), chunk.getStructureID(), chunk.getChunkOwnerUUID());

            }
            cleanedChunks.add(chunk);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void deleteClaimedChunk(ClaimedChunk chunk) {
        try {
            //update the kingdom members id place
            allClaimedChunksMap.remove(new ChunkCoordinates(chunk.getX(), chunk.getY()));
            DB.sendDelete(DatabaseTable.CLAIMED_CHUNKS, Pair.of(DatabaseColumn.CHUNK_X, chunk.getX()), Pair.of(DatabaseColumn.CHUNK_Y, chunk.getY()));
            cleanedChunks.add(chunk);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void updateKingdom(Kingdom kingdom) {
        try {
            //update the kingdom members id place
            DB.sendInsert(DatabaseTable.KINGDOMS, true, kingdom.getKingdomName(), kingdom.getOwnerUUID(), kingdom.getDescription());
            cleanedKingdoms.add(kingdom.getKingdomID());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void createKingdom(String kingdomName, Player owner, Location loc) {
        owner.sendMessage(Component.text(kingdomMessage("Creating kingdom...")));
        Bukkit.getScheduler().runTaskAsynchronously(main, run -> {
            try {
                int kingdomID = DB.sendInsert(DatabaseTable.KINGDOMS, true, kingdomName, owner.getUniqueId().toString(), "Super cool kingdom.");
                Kingdom kingdom = new Kingdom(owner, kingdomID, true);
                kingdom.claimChunk(loc.getChunk().getX(), loc.getChunk().getZ());
                kingdomMap.put(kingdomID, kingdom);
                main.getClassManager().getPlayerManager().getCustomPlayer(owner).setKingdomID(kingdomID);
                owner.sendMessage(Component.text(kingdomMessage("Successfully created kingdom &e" + kingdomName)));
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        });
    }

    public void deleteKingdom(int kingdomId) {
        Bukkit.getScheduler().runTaskAsynchronously(main, run -> {
            try {
                DB.sendDelete(DatabaseTable.KINGDOMS, Pair.of(DatabaseColumn.KINGDOM_ID, kingdomId));
                Kingdom kingdom = kingdomMap.get(kingdomId);
                //Update all the players kingdoms on deletion
                for (KingdomMember member : kingdom.getMembers().values()) {
                    deleteKingdomMember(member);
                }
                for (ClaimedChunk chunk : kingdom.getClaimedChunks().values()) {
                    deleteClaimedChunk(chunk);
                }
                for (KingdomRank rank : kingdom.getKingdomRanks().values()) {
                    deleteKingdomRank(rank);
                }
                cleanedKingdoms.add(kingdomId);
                kingdomMap.remove(kingdomId);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        });
    }


    public void asyncDatabaseUpdate() {
        int originalChunkAmount = dirtyChunks.size();
        int originalRankAmount = dirtyRanks.size();
        int originalMemberAmount = dirtyMembers.size();
        int originalKingdomAmount = dirtyKingdoms.size();
        Bukkit.getScheduler().runTaskAsynchronously(main, run -> {
            if (!dirtyChunks.isEmpty()) {
                for (ClaimedChunk chunk : dirtyChunks) {
                    updateClaimedChunk(chunk);
                }
            }
            if (!dirtyRanks.isEmpty()) {
                for (KingdomRank rank : dirtyRanks) {
                    updateKingdomRank(rank);
                }
            }
            if (!dirtyMembers.isEmpty()) {
                for (KingdomMember member : dirtyMembers) {
                    updateKingdomMember(member);
                }
            }
            if (!dirtyKingdoms.isEmpty()) {
                for (int kingdomID : dirtyKingdoms) {
                    Kingdom kingdom = getKingdom(kingdomID);
                    updateKingdom(kingdom);
                }
            }
            dirtyChunks.removeAll(cleanedChunks);
            dirtyRanks.removeAll(cleanedRanks);
            dirtyMembers.removeAll(cleanedMembers);
            dirtyKingdoms.removeAll(cleanedKingdoms);
            Bukkit.getConsoleSender().sendMessage(Utils.tcc("&aSuccessfully synced " +
                    "&7(" + originalChunkAmount + " Sent / " + dirtyChunks.size() + " Remaining) &aChunks, " +
                    "&7(" + originalRankAmount + " Sent / " + dirtyRanks.size() + " Remaining) &aRanks, " +
                    "&7(" + originalMemberAmount + " Sent / " + dirtyMembers.size() + " Remaining) &aMembers, and" +
                    "&7(" + originalKingdomAmount + " Sent / " + dirtyKingdoms.size() + " Remaining) &AKingdoms."));
        });
    }


    public void loadKingdom(int id, String name, String ownerUUID, String description, LocalDateTime creationDateTime) {
        Kingdom kingdom = new Kingdom(ownerUUID, id, false);
        kingdom.setKingdomName(name);
        kingdom.setDescription(description);
        kingdom.setCreationDateTime(creationDateTime);
        kingdomMap.put(id, kingdom);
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
                Integer structureID = (Integer) chunkData.get(DatabaseColumn.STRUCTURE_ID);
                String ownerUUID = (String) chunkData.get(DatabaseColumn.OWNER_UUID);
                Kingdom kingdom = getKingdom(kingdomID);
                ClaimedChunk chunk = new ClaimedChunk(locX, locY, kingdomID);
                chunk.setStructureID(structureID);
                chunk.setChunkOwnerUUID(ownerUUID);
                kingdom.loadClaimedChunk(chunk);
                allClaimedChunksMap.put(new ChunkCoordinates(chunk.getX(), chunk.getY()), chunk);
                number++;

            }
            Bukkit.getConsoleSender().sendMessage(Utils.tcc("&aSuccessfully loaded &7(" + number + ") &aClaimed Chunks."));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void loadAllKingdomRanks() {
        try {
            List<Map<DatabaseColumn, Object>> allRankQueries =
                    DB.sendMultiLineQuery(DatabaseTable.KINGDOM_RANKS, new DatabaseColumn[]{DatabaseColumn.ALL});
            int number = 0;
            for (Map<DatabaseColumn, Object> rankData : allRankQueries) {
                int kingdomID = (int) rankData.get(DatabaseColumn.KINGDOM_ID);
                String rankName = (String) rankData.get(DatabaseColumn.KINGDOM_RANK);
                String color = (String) rankData.get(DatabaseColumn.COLOR);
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

                KingdomRank rank = new KingdomRank(rankName, kingdomID);
                rank.setRankLevel(permissionLevel);
                rank.setColor(color);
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
                kingdom.loadRank(rank);
                number++;
            }
            Bukkit.getConsoleSender().sendMessage(Utils.tcc("&aSuccessfully loaded &7(" + number + ") &aKingdom Ranks."));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void loadAllKingdomMembers() {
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
                kingdom.loadMember(playerID, rank);
                number++;
            }
            Bukkit.getConsoleSender().sendMessage(Utils.tcc("&aSuccessfully loaded &7(" + number + ") &aKingdom Members."));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

}
