package me.honchkrow.thirdperson.kingdoms;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.*;

public class Kingdom {

    @Getter
    @Setter
    private String ownerUUID;


    private Map<ChunkCoordinates, ClaimedChunk> claimedChunks = new HashMap<>();

    public Kingdom(Player owner){
        ownerUUID = owner.getUniqueId().toString();

    }

    public Player getOwner(){
        return Bukkit.getPlayer(UUID.fromString(ownerUUID));
    }
}
