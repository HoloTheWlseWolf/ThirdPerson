package me.honchkrow.thirdperson.kingdoms;

import lombok.Getter;
import lombok.Setter;

public class KingdomMember {

    @Getter
    private final String uuid;
    @Getter
    @Setter
    private int kingdomID;
    @Getter
    @Setter
    private String rank = "Citizen";

    public KingdomMember(String uuid, int id){
        this.uuid = uuid;
        this.kingdomID = id;
    }
    public KingdomMember(String uuid, int id, String rank){
        this.uuid = uuid;
        this.rank = rank;
        this.kingdomID = id;
    }

}
