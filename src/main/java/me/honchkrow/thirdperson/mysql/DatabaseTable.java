package me.honchkrow.thirdperson.mysql;

import it.unimi.dsi.fastutil.Pair;
import lombok.Getter;
import org.checkerframework.checker.units.qual.A;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


public enum DatabaseTable {

    KINGDOMS(
            buildColumn(DatabaseColumn.KINGDOM_ID, ColumnFlag.AUTO_INCREMENT, ColumnFlag.PRIMARY_KEY),
            buildColumn(DatabaseColumn.KINGDOM_NAME, ColumnFlag.NOT_NULL, ColumnFlag.UNIQUE),
            buildColumn(DatabaseColumn.OWNER_UUID, ColumnFlag.NOT_NULL),
            buildColumn(DatabaseColumn.DESCRIPTION),
            buildColumn(DatabaseColumn.DATE_TIME, ColumnFlag.DEFAULT_CURRENT_TIME)
    ),

    CURRENCIES(
            new ForeignKey[]{
                    foreignKey(DatabaseColumn.KINGDOM_ID, KINGDOMS, DatabaseColumn.KINGDOM_ID, ForeignKey.ForeignAction.CASCADE)
            },
            buildColumn(DatabaseColumn.CURRENCY_NAME, ColumnFlag.PRIMARY_KEY),
            buildColumn(DatabaseColumn.KINGDOM_ID, ColumnFlag.NOT_NULL),
            buildColumn(DatabaseColumn.AMOUNT, ColumnFlag.DEFAULT_0)
    ),

    PLAYERS(
            new ForeignKey[]{
                    foreignKey(DatabaseColumn.KINGDOM_ID, KINGDOMS, DatabaseColumn.KINGDOM_ID, ForeignKey.ForeignAction.SET_NULL)
            },
            buildColumn(DatabaseColumn.PLAYER_UUID, ColumnFlag.NOT_NULL, ColumnFlag.PRIMARY_KEY),
            buildColumn(DatabaseColumn.KINGDOM_ID),
            buildColumn(DatabaseColumn.INVENTORY)
    ),

    MONSTERS(new ForeignKey[]{
                foreignKey(DatabaseColumn.OWNER_UUID, PLAYERS, DatabaseColumn.PLAYER_UUID, ForeignKey.ForeignAction.SET_NULL)
            },
            buildColumn(DatabaseColumn.MONSTER_ID, ColumnFlag.PRIMARY_KEY),
            buildColumn(DatabaseColumn.OWNER_UUID),
            buildColumn(DatabaseColumn.SPECIES, ColumnFlag.NOT_NULL),
            buildColumn(DatabaseColumn.MONSTER_NAME),
            buildColumn(DatabaseColumn.LEVEL),
            buildColumn(DatabaseColumn.EXP),
            buildColumn(DatabaseColumn.HEALTH),
            buildColumn(DatabaseColumn.INVENTORY),
            buildColumn(DatabaseColumn.PERSONALITY),
            buildColumn(DatabaseColumn.SIZE),
            buildColumn(DatabaseColumn.TRAINER_BOND_EXP),
            buildColumn(DatabaseColumn.STATS, ColumnFlag.NOT_NULL)
    ),

    PLAYER_MONEY(
            new ForeignKey[]{
                    foreignKey(DatabaseColumn.CURRENCY_NAME, CURRENCIES, DatabaseColumn.CURRENCY_NAME, ForeignKey.ForeignAction.CASCADE),
                    foreignKey(DatabaseColumn.PLAYER_UUID, PLAYERS, DatabaseColumn.PLAYER_UUID, ForeignKey.ForeignAction.CASCADE)
            },
            buildColumn(DatabaseColumn.PLAYER_UUID),
            buildColumn(DatabaseColumn.CURRENCY_NAME, ColumnFlag.NOT_NULL),
            buildColumn(DatabaseColumn.AMOUNT, ColumnFlag.DEFAULT_0)
    ),

    MONSTER_TEAMS(
            new ForeignKey[]{
                    foreignKey(DatabaseColumn.PLAYER_UUID, PLAYERS, DatabaseColumn.PLAYER_UUID, ForeignKey.ForeignAction.CASCADE),
                    foreignKey(DatabaseColumn.MONSTER_SLOT_1, MONSTERS, DatabaseColumn.MONSTER_ID, ForeignKey.ForeignAction.SET_NULL),
                    foreignKey(DatabaseColumn.MONSTER_SLOT_2, MONSTERS, DatabaseColumn.MONSTER_ID, ForeignKey.ForeignAction.SET_NULL),
                    foreignKey(DatabaseColumn.MONSTER_SLOT_3, MONSTERS, DatabaseColumn.MONSTER_ID, ForeignKey.ForeignAction.SET_NULL)
            },
            buildColumn(DatabaseColumn.PLAYER_UUID, ColumnFlag.PRIMARY_KEY),
            buildColumn(DatabaseColumn.MONSTER_SLOT_1),
            buildColumn(DatabaseColumn.MONSTER_SLOT_2),
            buildColumn(DatabaseColumn.MONSTER_SLOT_3)
    ),

    KINGDOM_MEMBERS(
            new ForeignKey[]{
                    foreignKey(DatabaseColumn.KINGDOM_ID, KINGDOMS, DatabaseColumn.KINGDOM_ID, ForeignKey.ForeignAction.CASCADE),
                    foreignKey(DatabaseColumn.PLAYER_UUID, PLAYERS, DatabaseColumn.PLAYER_UUID, ForeignKey.ForeignAction.CASCADE)

            },
            buildColumn(DatabaseColumn.PLAYER_UUID, ColumnFlag.PRIMARY_KEY),
            buildColumn(DatabaseColumn.KINGDOM_ID),
            buildColumn(DatabaseColumn.DATE_TIME, ColumnFlag.DEFAULT_CURRENT_TIME),
            buildColumn(DatabaseColumn.KINGDOM_RANK)
    ),
    STRUCTURES(
            new ForeignKey[]{
                    foreignKey(DatabaseColumn.MONSTER_ID, MONSTERS, DatabaseColumn.MONSTER_ID, ForeignKey.ForeignAction.SET_NULL)
            },
            buildColumn(DatabaseColumn.STRUCTURE_ID, ColumnFlag.AUTO_INCREMENT, ColumnFlag.PRIMARY_KEY),
            buildColumn(DatabaseColumn.KINGDOM_ID),
            buildColumn(DatabaseColumn.STRUCTURE_TYPE),
            buildColumn(DatabaseColumn.LEVEL, ColumnFlag.DEFAULT_1),
            buildColumn(DatabaseColumn.MONSTER_ID),
            buildColumn(DatabaseColumn.INVENTORY)
    ),
    CLAIMED_CHUNKS(
            new ForeignKey[]{
                    foreignKey(DatabaseColumn.KINGDOM_ID, KINGDOMS, DatabaseColumn.KINGDOM_ID, ForeignKey.ForeignAction.CASCADE),
                    foreignKey(DatabaseColumn.STRUCTURE_ID, STRUCTURES, DatabaseColumn.STRUCTURE_ID, ForeignKey.ForeignAction.SET_NULL),
                    foreignKey(DatabaseColumn.OWNER_UUID, PLAYERS, DatabaseColumn.PLAYER_UUID, ForeignKey.ForeignAction.SET_NULL)
            },
            buildColumn(DatabaseColumn.CHUNK_X, ColumnFlag.NOT_NULL, ColumnFlag.PRIMARY_KEY),
            buildColumn(DatabaseColumn.CHUNK_Y, ColumnFlag.NOT_NULL, ColumnFlag.PRIMARY_KEY),
            buildColumn(DatabaseColumn.KINGDOM_ID, ColumnFlag.NOT_NULL),
            buildColumn(DatabaseColumn.STRUCTURE_ID),
            buildColumn(DatabaseColumn.OWNER_UUID)
    ),

    KINGDOM_RANKS(
            new ForeignKey[]{
                    foreignKey(DatabaseColumn.KINGDOM_ID, KINGDOMS, DatabaseColumn.KINGDOM_ID, ForeignKey.ForeignAction.CASCADE)
            },
            buildColumn(DatabaseColumn.KINGDOM_ID, ColumnFlag.NOT_NULL, ColumnFlag.PRIMARY_KEY),
            buildColumn(DatabaseColumn.KINGDOM_RANK, ColumnFlag.NOT_NULL, ColumnFlag.PRIMARY_KEY),
            buildColumn(DatabaseColumn.COLOR),
            buildColumn(DatabaseColumn.PERMISSION_LEVEL),
            buildColumn(DatabaseColumn.OPEN_CHEST_PERMISSION),
            buildColumn(DatabaseColumn.BREAK_BLOCK_PERMISSION),
            buildColumn(DatabaseColumn.ACCESS_STRUCTURE_PERMISSION),
            buildColumn(DatabaseColumn.MANAGE_WORKER_PERMISSION),
            buildColumn(DatabaseColumn.MANAGE_STRUCTURE_INVENTORY_PERMISSION),
            buildColumn(DatabaseColumn.MANAGE_STRUCTURE_SETTINGS_PERMISSION),
            buildColumn(DatabaseColumn.PLACE_STRUCTURE_PERMISSION),
            buildColumn(DatabaseColumn.PICKUP_STRUCTURE_PERMISSION),
            buildColumn(DatabaseColumn.PROMOTE_PERMISSION),
            buildColumn(DatabaseColumn.MANAGE_RANKS_PERMISSION),
            buildColumn(DatabaseColumn.SELL_LAND_PERMISSION),
            buildColumn(DatabaseColumn.PURCHASE_LAND_PERMISSION),
            buildColumn(DatabaseColumn.CLAIM_CHUNKS_PERMISSION)
    );

    @Getter
    private final Column[] columns;
    @Getter
    private final ForeignKey[] foreignKeys;

    DatabaseTable(Column... columns) {
        this.foreignKeys = new ForeignKey[0];
        this.columns = columns;
    }

    DatabaseTable(ForeignKey[] foreignKeys, Column... columns) {
        this.foreignKeys = foreignKeys;
        this.columns = columns;
    }

    // --- Helpers ---

    @Getter
    public static class Column{
        DatabaseColumn columnType;
        ColumnFlag[] flags = {};
        boolean defaultValue = false;

        public Column(DatabaseColumn type, ColumnFlag... flags){
            this.columnType = type;
            this.flags = flags;
            for (ColumnFlag flag : flags){
                if (flag.isDefaultValue()) {
                    defaultValue = true;
                    break;
                }
            }
        }

        public String getStatement(){
            String base = columnType.getColumnText();
            List<String> flagStrings = new ArrayList<>();
            for (ColumnFlag flag : flags){
                if (flag != ColumnFlag.PRIMARY_KEY) {
                    flagStrings.add(flag.getString());
                }
            }
            return flags.length > 0 ? base + " " + String.join(" ", flagStrings) : base;
        }
        public String getColumnName(){
            return columnType.getName();
        }
        public boolean hasDefaultValue(){
            return defaultValue;
        }
    }
    @Getter
    public static class ForeignKey{
        DatabaseColumn localValue;
        DatabaseTable targetTable;
        DatabaseColumn targetValue;
        ForeignAction action;

        public ForeignKey(DatabaseColumn localValue, DatabaseTable targetTable, DatabaseColumn targetValue, ForeignAction action){
            this.localValue = localValue;
            this.targetTable = targetTable;
            this.targetValue = targetValue;
            this.action = action;
        }

        @Getter
        public enum ForeignAction{
            CASCADE("CASCADE"), SET_NULL("SET NULL");

            private final String string;
            ForeignAction(String string){
                this.string = string;
            }
        }

        public String getStatement(){
            return String.format("FOREIGN KEY (%s) REFERENCES %s(%s) ON DELETE %s", localValue.getName(), targetTable.name(), targetValue.getName(), action.getString());
        }
    }

    private static Column buildColumn(DatabaseColumn column, ColumnFlag... flags) {
        return new Column(column, flags);
    }

    private static ForeignKey foreignKey(DatabaseColumn column, DatabaseTable refTable, DatabaseColumn refColumn, ForeignKey.ForeignAction onDelete) {
       return new ForeignKey(column, refTable, refColumn, onDelete);
    }

    public String getTableCreationStatement(){
        String statement = "CREATE TABLE IF NOT EXISTS " + this.name() + "(";
        List<String> elements = new ArrayList<>();
        List<String> primaryKeys = new ArrayList<>();
        // Add columns
        for (Column column : this.columns){
            elements.add(column.getStatement());
            for (ColumnFlag flag : column.getFlags()) {
                if (flag == ColumnFlag.PRIMARY_KEY) {
                    primaryKeys.add(column.getColumnName());
                    break;
                }
            }
        }

        // Add foreign keys
        for (ForeignKey fk : this.foreignKeys){
            elements.add(fk.getStatement());
        }
        if (!primaryKeys.isEmpty()){
            elements.add("PRIMARY KEY (" + String.join(", ", primaryKeys) + ")");
        }
        statement = statement + String.join(", ", elements) + ");";
        return statement;
    }

    public String getInsertStatement(boolean overwriteOnDuplicate) {
        List<String> columnsToInsert = new ArrayList<>();
        List<String> questionMarks = new ArrayList<>();
        List<String> updateAssignments = new ArrayList<>();

        for (Column column : this.columns) {
            if (!column.hasDefaultValue()) {
                String columnName = column.getColumnName();
                columnsToInsert.add(columnName);
                questionMarks.add("?");
                // Don't update the primary key in the update clause
                boolean isPrimaryKey = Arrays.asList(column.getFlags()).contains(ColumnFlag.PRIMARY_KEY);
                if (!isPrimaryKey) {
                    updateAssignments.add(columnName + " = VALUES(" + columnName + ")");
                }
            } else if (overwriteOnDuplicate){

            }
        }

        StringBuilder sb = new StringBuilder("INSERT INTO ");
        if (!overwriteOnDuplicate){
            sb = new StringBuilder("INSERT IGNORE INTO ");
        }
        sb.append(this.name())
                .append(" (").append(String.join(", ", columnsToInsert)).append(")")
                .append(" VALUES (").append(String.join(", ", questionMarks)).append(")");

        if (overwriteOnDuplicate && !updateAssignments.isEmpty()) {
            sb.append(" ON DUPLICATE KEY UPDATE ").append(String.join(", ", updateAssignments));
        }

        sb.append(";");
        return sb.toString();
    }

    public String getUpdateStatement(DatabaseColumn[] columnsToUpdate, DatabaseColumn... conditions){

        List<String> columnStrings = new ArrayList<>();
        List<String> conditionStrings = new ArrayList<>();

        for (DatabaseColumn column : columnsToUpdate){
            columnStrings.add(column.getName() + " = ?");
        }

        for (DatabaseColumn condition : conditions){
            conditionStrings.add(condition.getName() + " = ?");
        }

        return "UPDATE " + this.name()
                + " SET " + String.join(", ", columnStrings)
                + " WHERE " + String.join(" AND ", conditionStrings) + ";";
    }


    public String getDeleteStatement(DatabaseColumn... conditions){
        List<String> conditionStrings = new ArrayList<>();
        for (DatabaseColumn condition : conditions){
            conditionStrings.add(condition.getName() + " = ?");
        }
        return "DELETE FROM " + this.name() + " WHERE " + String.join(" AND ", conditionStrings) + ";";
    }


    public String getQueryStatement(DatabaseColumn[] queries, DatabaseColumn... conditions){
        List<String> queryStrings = new ArrayList<>();
        List<String> conditionStrings = new ArrayList<>();

        for (DatabaseColumn column : queries){
            queryStrings.add(column.getName());
        }

        for (DatabaseColumn condition : conditions){
            conditionStrings.add(condition.getName() + " = ?");
        }


        String query = "SELECT " + String.join(", ", queryStrings) + " FROM " + this.name();
        if (!conditionStrings.isEmpty()) {
            query += " WHERE " + String.join(" AND ", conditionStrings);
        }
        return query + ";";
    }

    public int getInsertColumnCount() {
        int count = 0;
        for (Column column : this.columns) {
            if (!column.hasDefaultValue()) {
                count++;
            }
        }
        return count;
    }
}
