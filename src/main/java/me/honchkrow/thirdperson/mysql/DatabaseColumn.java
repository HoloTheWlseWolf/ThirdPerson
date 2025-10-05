package me.honchkrow.thirdperson.mysql;

import lombok.Getter;

public enum DatabaseColumn {

    ALL("*", null),
    CHUNK_X("x", "INT"),
    CHUNK_Y("y", "INT"),
    KINGDOM_ID("kingdom_id", "INT"),
    STRUCTURE_ID("structure_id", "INT"),
    CURRENCY_NAME("currency_name", "VARCHAR(36)"),
    AMOUNT("amount", "INT"),
    KINGDOM_NAME("kingdom_name", "VARCHAR(36)"),
    OWNER_UUID("owner_uuid", "VARCHAR(36)"),
    DESCRIPTION("description", "TEXT"),
    DATE_TIME("associated_date", "DATETIME"),
    PLAYER_UUID("player_uuid", "VARCHAR(36)"),
    KINGDOM_RANK("kingdom_rank", "VARCHAR(36)"),
    MONSTER_ID("monster_id", "VARCHAR(36)"),
    SPECIES("species", "VARCHAR(36)"),
    MONSTER_NAME("monster_name", "VARCHAR(36)"),
    STATS("stats", "MEDIUMTEXT"),
    EXP("exp", "INT"),
    HEALTH("health", "INT"),
    INVENTORY("inventory", "MEDIUMTEXT"),
    PERSONALITY("personality", "VARCHAR(36)"),
    SIZE("size", "INT"),
    MONSTER_SLOT_1("slot_1", "VARCHAR(36)"),
    MONSTER_SLOT_2("slot_2", "VARCHAR(36)"),
    MONSTER_SLOT_3("slot_3", "VARCHAR(36)"),
    STRUCTURE_TYPE("structure_type", "VARCHAR(36)"),
    LEVEL("level", "INT"),
    TRAINER_BOND_EXP("trainer_bond_exp", "INT"),
    PERMISSION_LEVEL("permission_level", "INT"),
    OPEN_CHEST_PERMISSION("open_chest", "INT"),
    BREAK_BLOCK_PERMISSION("break_blocks", "INT"),
    ACCESS_STRUCTURE_PERMISSION("access_structure", "INT"),
    MANAGE_WORKER_PERMISSION("manage_workers", "INT"),
    MANAGE_STRUCTURE_INVENTORY_PERMISSION("manage_inventory", "INT"),
    MANAGE_STRUCTURE_SETTINGS_PERMISSION("manage_settings", "INT"),
    PLACE_STRUCTURE_PERMISSION("place_structure", "INT"),
    PICKUP_STRUCTURE_PERMISSION("pickup_structure", "INT"),
    PROMOTE_PERMISSION("promote", "INT"),
    MANAGE_RANKS_PERMISSION("manage_ranks", "INT"),
    SELL_LAND_PERMISSION("sell_land", "INT"),
    PURCHASE_LAND_PERMISSION("purchase_land", "INT"),
    CLAIM_CHUNKS_PERMISSION("claim_chunks", "INT"),
    COLOR("color", "VARCHAR(36)");

    @Getter
    private final String name;

    @Getter
    private final String dataType;

    DatabaseColumn(String name, String dataType) {
        this.name = name;
        this.dataType = dataType;
    }


    public String getColumnText(){
        return name + " " + dataType;
    }

}
