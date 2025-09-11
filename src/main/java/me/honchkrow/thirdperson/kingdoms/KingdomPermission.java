package me.honchkrow.thirdperson.kingdoms;

import lombok.Getter;

public enum KingdomPermission {


    //0 RESTRICTED, 1 PERSONAL LAND, 2 PUBLIC LAND, 3 ALL LAND

    OPEN_CHEST(2),
    PLACE_BLOCKS(1),
    ACCESS_STRUCTURE(2),
    MANAGE_WORKER(1),
    MANAGE_STRUCTURE_INVENTORY(1),
    MANAGE_STRUCTURE_SETTINGS(1),
    PLACE_STRUCTURE(1),
    PICKUP_STRUCTURE(1),
    PROMOTE(0),
    MANAGE_RANKS(0),
    SELL_LAND(1),
    PURCHASE_LAND(1),
    CLAIM_CHUNKS(0)
    ;

    @Getter
    private final int defaultLevel;

    KingdomPermission(int defaultLevel) {
        this.defaultLevel = defaultLevel;
    }

}
