package me.honchkrow.thirdperson.mysql;

import lombok.Getter;

import java.util.Collections;

public enum DatabaseCommand {

    CREATE_PLAYER(CommandType.INSERT,
            insertIgnore(DatabaseTable.PLAYERS,
                    DatabaseColumn.PLAYER_UUID.getName(),
                    DatabaseColumn.KINGDOM_ID.getName(),
                    DatabaseColumn.INVENTORY.getName())
            , 3),
    UPDATE_PLAYER(CommandType.UPDATE, update(DatabaseTable.PLAYERS), 0),
    DELETE_PLAYER(CommandType.DELETE, delete(DatabaseTable.PLAYERS), 0)
    ;

    @Getter
    private final String command;
    @Getter
    private final int arguments;
    @Getter
    private final CommandType commandType;
    DatabaseCommand(CommandType commandType, String command, int arguments){
        this.command = command;
        this.arguments = arguments;
        this.commandType =commandType;
    }


    public enum CommandType{
        DELETE, UPDATE, INSERT, QUERY;
    }


    private static String insertIgnore(DatabaseTable table, String... keys) {
        String columns = String.join(", ", keys);
        String placeholders = String.join(", ", Collections.nCopies(keys.length, "?"));

        return String.format("INSERT IGNORE INTO %s (%s) VALUES (%s);", table.name(), columns, placeholders);
    }

    private static String update(DatabaseTable table){

        return String.format("UPDATE %s SET %%s = ? WHERE %%s;", table.name());
    }

    private static String delete(DatabaseTable table){

        return String.format("DELETE FROM %s WHERE %%s;", table.name());
    }

}
