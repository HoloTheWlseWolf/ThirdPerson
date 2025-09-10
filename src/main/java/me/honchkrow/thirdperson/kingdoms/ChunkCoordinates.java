package me.honchkrow.thirdperson.kingdoms;

import lombok.EqualsAndHashCode;
import lombok.Getter;
@Getter
@EqualsAndHashCode
public class ChunkCoordinates {
    @Getter
    private final int x;
    @Getter
    private final int y;

    public ChunkCoordinates(int x, int y){
        this.x = x;
        this.y = y;
    }


}
