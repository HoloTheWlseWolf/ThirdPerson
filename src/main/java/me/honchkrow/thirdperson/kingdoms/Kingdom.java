package me.honchkrow.thirdperson.kingdoms;

import lombok.Getter;
import lombok.Setter;
import me.honchkrow.thirdperson.ThirdPerson;
import me.honchkrow.thirdperson.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.*;

public class Kingdom {


    private final ThirdPerson main = ThirdPerson.getInstance();

    @Getter
    @Setter
    private String ownerUUID;

    @Getter
    private final int kingdomID;

    @Getter
    @Setter
    private String description;

    @Getter
    @Setter
    private String kingdomName;

    @Getter
    @Setter
    private LocalDateTime creationDateTime;

    private final Map<String, String> memberRanks = new HashMap<>();
    private final Map<String, KingdomRank> kingdomRanks = new HashMap<>();
    private final Map<ChunkCoordinates, ClaimedChunk> claimedChunks = new HashMap<>();

    public Kingdom(Player owner, int ID, boolean creation){
        ownerUUID = owner.getUniqueId().toString();
        this.kingdomID = ID;
        kingdomName = owner.getName() + "'s Kingdom";
        if (creation) {
            setupRanks();
        }
    }
    public Kingdom(String ownerUUID, int ID, boolean creation){
        this.ownerUUID = ownerUUID;
        this.kingdomID = ID;
        kingdomName = Bukkit.getOfflinePlayer(UUID.fromString(ownerUUID)).getName() + "'s Kingdom";
        if (creation) {
            setupRanks();
        }
    }

    /**
     * None of the below ranks should be deletable, however they can be edited. Hopefully...
     */
    public void setupRanks(){
        main.getClassManager().getKingdomManager().createKingdomRank("King", kingdomID, -1);
        main.getClassManager().getKingdomManager().createKingdomRank("Outsider", kingdomID, 0);
        main.getClassManager().getKingdomManager().createKingdomRank("Citizen", kingdomID, 1);
        Bukkit.getConsoleSender().sendMessage(Utils.tcc("&aFirst time kingdom creation, setting up default ranks."));
    }

    public Player getOwner(){
        return Bukkit.getPlayer(UUID.fromString(ownerUUID));
    }


    public void addStructure(){

    }

    public void removeStructure(){

    }

    public void invitePlayer(){

    }

    public void addMember(Player p, String rank){
        String uuid = p.getUniqueId().toString();
        memberRanks.put(uuid, rank);
    }
    public void addMember(String uuid, String rank){
        memberRanks.put(uuid, rank);
    }
    public void loadMember(String playerID, String rank){

    }

    public void kickMember(String uuid){

    }

    public void addRank(KingdomRank rank){
        kingdomRanks.put(rank.getName(), rank);
    }

    public void removeRank(String name){
        kingdomRanks.remove(name);
    }

    public Set<String> getMembers(){
        return memberRanks.keySet();
    }

    public int getPermissionLevelForPlayer(Player p, KingdomPermission permission){
        return kingdomRanks.get(memberRanks.get(p.getUniqueId().toString())).getPermissionLevel(permission);
    }

    public boolean isChunkClaimed(ChunkCoordinates coordinates){
        return claimedChunks.containsKey(coordinates);
    }

    public ClaimedChunk getClaimedChunk(ChunkCoordinates coordinates){
        return claimedChunks.getOrDefault(coordinates, null);
    }

    /**
     * Chunk claim logic should be handled in the kingdom manager, but it's nice to have a reference here.
     */
    public void claimChunk(int x, int y, String ownerUUID, int structureID){
        main.getClassManager().getKingdomManager().claimChunk(x, y, kingdomID, ownerUUID, structureID);
    }
    public void loadClaimedChunk(ChunkCoordinates coordinates, ClaimedChunk chunk){
        claimedChunks.put(coordinates, chunk);

    }
    public void unClaimChunk(ChunkCoordinates coordinates){

    }

}
