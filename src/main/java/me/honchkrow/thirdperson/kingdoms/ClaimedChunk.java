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
    private Structure structure;

    @Getter
    @Setter
    private String kingdom;

    @Getter
    @Setter
    private String chunkOwnerUUID;

    public ClaimedChunk(int x, int y){
        this.x = x;
        this.y = y;
    }

}
