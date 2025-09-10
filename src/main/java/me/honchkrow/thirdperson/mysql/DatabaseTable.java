package me.honchkrow.thirdperson.mysql;

import lombok.Getter;


public enum DatabaseTable {

    KINGDOMS(
            buildColumn(DatabaseColumn.KINGDOM_ID, "AUTO_INCREMENT", "PRIMARY KEY"),
            buildColumn(DatabaseColumn.KINGDOM_NAME, "NOT NULL", "UNIQUE"),
            buildColumn(DatabaseColumn.OWNER_UUID, "NOT NULL"),
            buildColumn(DatabaseColumn.DESCRIPTION),
            buildColumn(DatabaseColumn.DATE_TIME, "DEFAULT CURRENT_TIMESTAMP")
    ),

    CURRENCIES(
            buildColumn(DatabaseColumn.CURRENCY_NAME, "PRIMARY KEY"),
            buildColumn(DatabaseColumn.KINGDOM_ID, "NOT NULL"),
            buildColumn(DatabaseColumn.AMOUNT, "DEFAULT 0"),
            foreignKey(DatabaseColumn.KINGDOM_ID, KINGDOMS, DatabaseColumn.KINGDOM_ID, "CASCADE")
    ),

    PLAYERS(
            buildColumn(DatabaseColumn.PLAYER_UUID, "NOT NULL", "PRIMARY KEY"),
            buildColumn(DatabaseColumn.KINGDOM_ID),
            buildColumn(DatabaseColumn.INVENTORY)
    ),

    MONSTERS(
            buildColumn(DatabaseColumn.MONSTER_ID, "AUTO_INCREMENT", "PRIMARY KEY"),
            buildColumn(DatabaseColumn.OWNER_UUID, "NOT NULL"),
            buildColumn(DatabaseColumn.SPECIES, "NOT NULL"),
            buildColumn(DatabaseColumn.MONSTER_NAME),
            buildColumn(DatabaseColumn.EXP, "DEFAULT 0"),
            buildColumn(DatabaseColumn.HEALTH, "DEFAULT 1"),
            buildColumn(DatabaseColumn.INVENTORY),
            buildColumn(DatabaseColumn.PERSONALITY),
            buildColumn(DatabaseColumn.SIZE, "DEFAULT 1"),
            buildColumn(DatabaseColumn.TRAINER_BOND_EXP, "DEFAULT 0")
    ),

    PLAYER_MONEY(
            buildColumn(DatabaseColumn.PLAYER_UUID),
            buildColumn(DatabaseColumn.CURRENCY_NAME, "NOT NULL"),
            buildColumn(DatabaseColumn.AMOUNT, "DEFAULT 0"),
            primaryKey("player_uuid", "currency_name"),
            foreignKey(DatabaseColumn.CURRENCY_NAME, CURRENCIES, DatabaseColumn.CURRENCY_NAME, "CASCADE")
    ),

    MONSTER_TEAMS(
            buildColumn(DatabaseColumn.PLAYER_UUID, "PRIMARY KEY"),
            buildColumn(DatabaseColumn.MONSTER_SLOT_1),  // slot_1 INT
            buildColumn(DatabaseColumn.MONSTER_SLOT_2),  // slot_2 INT
            buildColumn(DatabaseColumn.MONSTER_SLOT_3),  // slot_3 INT
            foreignKey(DatabaseColumn.MONSTER_SLOT_1, MONSTERS, DatabaseColumn.MONSTER_ID, "SET NULL"),
            foreignKey(DatabaseColumn.MONSTER_SLOT_2, MONSTERS, DatabaseColumn.MONSTER_ID, "SET NULL"),
            foreignKey(DatabaseColumn.MONSTER_SLOT_3, MONSTERS, DatabaseColumn.MONSTER_ID, "SET NULL")
    ),

    KINGDOM_MEMBERS(
            buildColumn(DatabaseColumn.PLAYER_UUID, "PRIMARY KEY"),
            buildColumn(DatabaseColumn.KINGDOM_ID, "NOT NULL"),
            buildColumn(DatabaseColumn.DATE_TIME, "DEFAULT CURRENT_TIMESTAMP"), // reusing DATE_TIME for join_date
            buildColumn(DatabaseColumn.KINGDOM_RANK, "DEFAULT 'citizen'"),
            foreignKey(DatabaseColumn.KINGDOM_ID, KINGDOMS, DatabaseColumn.KINGDOM_ID, "CASCADE")
    ),

    CLAIMED_CHUNKS(
            buildColumn(DatabaseColumn.CHUNK_X, "NOT NULL"),
            buildColumn(DatabaseColumn.CHUNK_Y, "NOT NULL"),
            buildColumn(DatabaseColumn.KINGDOM_ID, "NOT NULL"),
            buildColumn(DatabaseColumn.STRUCTURE_TYPE), // Using STRUCTURE_TYPE for "structure VARCHAR(36)"
            primaryKey("x", "y"),
            foreignKey(DatabaseColumn.KINGDOM_ID, KINGDOMS, DatabaseColumn.KINGDOM_ID, "CASCADE")
    ),

    STRUCTURES(
            buildColumn(DatabaseColumn.STRUCTURE_ID, "AUTO_INCREMENT", "PRIMARY KEY"),
            buildColumn(DatabaseColumn.KINGDOM_ID),
            buildColumn(DatabaseColumn.STRUCTURE_TYPE),
            buildColumn(DatabaseColumn.LEVEL, "DEFAULT 1"),
            buildColumn(DatabaseColumn.MONSTER_ID), // For current_monster_id
            buildColumn(DatabaseColumn.INVENTORY),
            foreignKey(DatabaseColumn.MONSTER_ID, MONSTERS, DatabaseColumn.MONSTER_ID, "SET NULL")
    ),

    KINGDOM_RANKS(
            buildColumn(DatabaseColumn.KINGDOM_ID, "NOT NULL"),
            buildColumn(DatabaseColumn.KINGDOM_RANK, "NOT NULL"), // For rank_name
            buildColumn(DatabaseColumn.PERMISSION_LEVEL, "DEFAULT 1"),
            buildColumn(DatabaseColumn.OPEN_CHEST_PERMISSION, "DEFAULT 0"),
            buildColumn(DatabaseColumn.BREAK_BLOCK_PERMISSION, "DEFAULT 0"),
            buildColumn(DatabaseColumn.ACCESS_STRUCTURE_PERMISSION, "DEFAULT 0"),
            buildColumn(DatabaseColumn.MANAGE_WORKER_PERMISSION, "DEFAULT 0"),
            buildColumn(DatabaseColumn.MANAGE_STRUCTURE_INVENTORY_PERMISSION, "DEFAULT 0"),
            buildColumn(DatabaseColumn.MANAGE_STRUCTURE_SETTINGS_PERMISSION, "DEFAULT 0"),
            buildColumn(DatabaseColumn.PLACE_STRUCTURE_PERMISSION, "DEFAULT 0"),
            buildColumn(DatabaseColumn.PICKUP_STRUCTURE_PERMISSION, "DEFAULT 0"),
            buildColumn(DatabaseColumn.PROMOTE_PERMISSION, "DEFAULT 0"),
            buildColumn(DatabaseColumn.MANAGE_RANKS_PERMISSION, "DEFAULT 0"),
            buildColumn(DatabaseColumn.SELL_LAND_PERMISSION, "DEFAULT 0"),
            buildColumn(DatabaseColumn.PURCHASE_LAND_PERMISSION, "DEFAULT 0"),
            buildColumn(DatabaseColumn.CLAIM_CHUNKS_PERMISSION, "DEFAULT 0"),
            primaryKey("kingdom_id", "kingdom_rank"),
            foreignKey(DatabaseColumn.KINGDOM_ID, KINGDOMS, DatabaseColumn.KINGDOM_ID, "CASCADE")
    );

    @Getter
    private final String[] strings;

    DatabaseTable(String... strings) {
        this.strings = strings;
    }

    // --- Helpers ---

    private static String buildColumn(DatabaseColumn column, String... flags) {
        String base = column.getColumnText();
        return flags.length > 0 ? base + " " + String.join(" ", flags) : base;
    }

    private static String primaryKey(String... columns) {
        return "PRIMARY KEY(" + String.join(", ", columns) + ")";
    }

    private static String foreignKey(DatabaseColumn column, DatabaseTable refTable, DatabaseColumn refColumn, String onDelete) {
        return String.format("FOREIGN KEY (%s) REFERENCES %s(%s) ON DELETE %s", column.getName(), refTable.name(), refColumn.getName(), onDelete);
    }
}
