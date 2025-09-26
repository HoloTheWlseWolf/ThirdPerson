package me.honchkrow.thirdperson.kingdoms;

import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

public class ClaimedChunk {
    @Getter
    private final int x;
    @Getter
    private final int y;

    @Getter
    @Setter
    private Integer structureID;

    @Getter
    @Setter
    private Integer kingdomID;

    @Getter
    @Setter
    private String chunkOwnerUUID;

    public ClaimedChunk(int x, int y, int kingdomID){
        this.x = x;
        this.y = y;
        this.kingdomID = kingdomID;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;                       // same reference
        if (!(o instanceof ClaimedChunk)) return false;   // not same type
        ClaimedChunk other = (ClaimedChunk) o;
        return this.x == other.x && this.y == other.y;    // compare only coordinates
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);                        // hash only coordinates
    }

}
