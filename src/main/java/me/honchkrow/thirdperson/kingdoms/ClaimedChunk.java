package me.honchkrow.thirdperson.kingdoms;

import lombok.Getter;
import lombok.Setter;

public class ClaimedChunk {
    @Getter
    private final int x;
    @Getter
    private final int y;

    @Getter
    @Setter
    private int structureID;

    @Getter
    @Setter
    private int kingdomID;

    @Getter
    @Setter
    private String chunkOwnerUUID;

    public ClaimedChunk(int x, int y, int kingdomID){
        this.x = x;
        this.y = y;
        this.kingdomID = kingdomID;
    }

}
