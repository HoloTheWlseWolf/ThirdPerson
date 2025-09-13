package me.honchkrow.thirdperson.kingdoms;

import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

public class KingdomRank {
    @Getter
    @Setter
    private int rankLevel = 0;

    private final Map<KingdomPermission, Integer> permissions = new HashMap<>();

    @Getter
    @Setter
    private String rankName;

    @Getter
    @Setter
    private int kingdomID;


    @Getter
    @Setter private String color = "&e";

    public KingdomRank(String name, int kingdomID){
        this.rankName = name;
        this.kingdomID = kingdomID;
        for (KingdomPermission permission : KingdomPermission.values()){
            permissions.put(permission, permission.getDefaultLevel());
        }
    }

    public int getPermissionLevel(KingdomPermission permission){
        return permissions.getOrDefault(permission, 0);
    }

    public void setPermissionLevel(KingdomPermission permission, int level){
        permissions.put(permission, level);
    }

}
