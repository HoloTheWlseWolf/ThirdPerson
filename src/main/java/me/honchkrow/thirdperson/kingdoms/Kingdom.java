package me.honchkrow.thirdperson.kingdoms;

import lombok.Getter;
import lombok.Setter;
import me.honchkrow.thirdperson.ThirdPerson;
import me.honchkrow.thirdperson.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.checkerframework.checker.units.qual.A;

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


    @Getter
    private final Map<String, KingdomMember> members = new HashMap<>();
    @Getter
    private final Map<String, KingdomRank> kingdomRanks = new HashMap<>();
    @Getter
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
        KingdomRank outsider = new KingdomRank("Outsider", kingdomID);
        outsider.setRankLevel(0);
        KingdomRank king = new KingdomRank("King", kingdomID);
        king.setRankLevel(-1);
        KingdomRank citizen = new KingdomRank("Citizen", kingdomID);
        citizen.setRankLevel(1);
        for (KingdomPermission permission : KingdomPermission.values()){
            outsider.setPermissionLevel(permission, 0);
            king.setPermissionLevel(permission, 3);
            citizen.setPermissionLevel(permission, permission.getDefaultLevel());
        }
        kingdomRanks.put(outsider.getRankName(), outsider);
        kingdomRanks.put(king.getRankName(), king);
        kingdomRanks.put(citizen.getRankName(), citizen);

        markRankDirty(outsider, king, citizen);
        addMember(ownerUUID, king.getRankName());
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
        KingdomMember member = new KingdomMember(uuid, kingdomID, rank);
        members.put(uuid, member);
        markMemberDirty(member);
    }
    public void addMember(String uuid, String rank){
        KingdomMember member = new KingdomMember(uuid, kingdomID, rank);
        members.put(uuid, member);
        markMemberDirty(member);
    }

    public void loadMember(String uuid, String rank){
        KingdomMember member = new KingdomMember(uuid, kingdomID, rank);
        members.put(uuid, member);
    }

    public void kickMember(String uuid){

    }

    public void addRank(KingdomRank rank){
        kingdomRanks.put(rank.getRankName(), rank);
        markRankDirty(rank);
    }

    public void loadRank(KingdomRank rank){
        kingdomRanks.put(rank.getRankName(), rank);
    }

    public void removeRank(String name){
    }

    public Set<String> getMemberUUIDS(){
        return members.keySet();
    }

    public List<KingdomMember> getMembersForRank(KingdomRank rank){
        List<KingdomMember> list = new ArrayList<>();

        for (KingdomMember member : members.values()){
            if (member.getRank().equalsIgnoreCase(rank.getRankName())){
                list.add(member);
            }
        }
        return list;
    }

    public int getNumberOfMembers(){
        return members.size();
    }

    public int getPermissionLevelForPlayer(Player p, KingdomPermission permission){
        return kingdomRanks.get(members.get(p.getUniqueId().toString()).getRank()).getPermissionLevel(permission);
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
    public void claimChunk(int x, int y){
        ClaimedChunk chunk = new ClaimedChunk(x, y, kingdomID);
        ChunkCoordinates coordinates = new ChunkCoordinates(x, y);
        claimedChunks.put(coordinates, chunk);
        main.getClassManager().getKingdomManager().getAllClaimedChunksMap().put(coordinates, chunk);
        markChunkDirty(chunk);
    }

    /**
     * Should only be called when the kingdom/chunks are loading from the database.
     */
    public void loadClaimedChunk(ClaimedChunk chunk){
        ChunkCoordinates coordinates = new ChunkCoordinates(chunk.getX(), chunk.getY());
        claimedChunks.put(coordinates, chunk);
    }

    public void loadClaimedChunk(ChunkCoordinates coordinates, ClaimedChunk chunk){
        claimedChunks.put(coordinates, chunk);
    }
    public void unClaimChunk(int x, int y){
        ChunkCoordinates coordinates = new ChunkCoordinates(x, y);
        ClaimedChunk chunk = claimedChunks.get(coordinates);
        if (chunk != null){
            chunk.setKingdomID(null);
            main.getClassManager().getKingdomManager().getAllClaimedChunksMap().remove(coordinates);
            claimedChunks.remove(coordinates);
            markChunkDirty(chunk);
        }
    }


    public void markChunkDirty(ClaimedChunk... chunk){
        List.of(chunk).forEach(main.getClassManager().getKingdomManager().getDirtyChunks()::remove);
        main.getClassManager().getKingdomManager().getDirtyChunks().addAll(List.of(chunk));
    }

    public void markMemberDirty(KingdomMember... member){
        List.of(member).forEach(main.getClassManager().getKingdomManager().getDirtyMembers()::remove);
        main.getClassManager().getKingdomManager().getDirtyMembers().addAll(List.of(member));
    }

    public void markRankDirty(KingdomRank... rank){
        List.of(rank).forEach(main.getClassManager().getKingdomManager().getDirtyRanks()::remove);
        main.getClassManager().getKingdomManager().getDirtyRanks().addAll(List.of(rank));
    }

    public void markKingdomDirty(){
        main.getClassManager().getKingdomManager().markKingdomDirty(this);
    }
}
