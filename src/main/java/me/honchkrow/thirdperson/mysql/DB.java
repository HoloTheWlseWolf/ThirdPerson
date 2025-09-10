package me.honchkrow.thirdperson.mysql;

import it.unimi.dsi.fastutil.Pair;
import me.honchkrow.thirdperson.utils.Utils;
import org.bukkit.Bukkit;
import org.checkerframework.checker.units.qual.A;

import javax.annotation.Nullable;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DB {


    public static void runUpdate(String query, Object... params) throws SQLException {
        PreparedStatement stmt = DatabaseManager.getConnection().prepareStatement(query);
        for (int i = 0; i < params.length; i++) {
            stmt.setObject(i + 1, params[i]);
        }
        stmt.executeUpdate();

    }

    public static <T> T runQuery(String query, ResultSetMapper<T> mapper, Object... params) throws SQLException {
        PreparedStatement stmt = DatabaseManager.getConnection().prepareStatement(query);
        for (int i = 0; i < params.length; i++) {
            stmt.setObject(i + 1, params[i]);
        }
        ResultSet rs = stmt.executeQuery();
        return rs.next() ? mapper.map(rs) : null;

    }

    public interface ResultSetMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    @SafeVarargs
    public static void sendDatabaseCommand(DatabaseCommand command, @Nullable DatabaseColumn column, @Nullable Object columnValue, Pair<String, Object>... conditions) throws SQLException {

        if (command.getCommandType().equals(DatabaseCommand.CommandType.INSERT)){
            if (conditions.length != command.getArguments()) {
                throw new IllegalArgumentException("Invalid number of arguments");
            }
            List<Object> args = new ArrayList<>();

            for (Pair<String, Object> cond : conditions) {
                args.add(cond.second());
            }

            runUpdate(command.getCommand(), args.toArray());
        } else if (command.getCommandType().equals(DatabaseCommand.CommandType.UPDATE)) {
            if (column == null || columnValue == null) {
                throw new IllegalArgumentException("columnName and columnValue cannot be null for UPDATE commands.");
            }
            List<String> conditionStrings = new ArrayList<>();
            List<Object> args = new ArrayList<>();
            // Build the WHERE clause
            for (Pair<String, Object> cond : conditions) {
                conditionStrings.add(cond.first() + " = ?");
                args.add(cond.second());
            }
            String conditionString = String.join(" AND ", conditionStrings);


            // Build the final SQL by injecting columnName and conditionString into the command template
            String sql = String.format(command.getCommand(), column.getName(), conditionString);

            // Add the column value to update as the first parameter
            args.add(0, columnValue);

            runUpdate(sql, args.toArray()); // assuming runUpdate accepts sql and args count or args themselves
        } else if (command.getCommandType().equals(DatabaseCommand.CommandType.DELETE)){
            List<String> conditionStrings = new ArrayList<>();
            List<Object> args = new ArrayList<>();
            // Build the WHERE clause
            for (Pair<String, Object> cond : conditions) {
                conditionStrings.add(cond.first() + " = ?");
                args.add(cond.second());
            }
            String conditionString = String.join(" AND ", conditionStrings);

            String sql = String.format(command.getCommand(), conditionString);

            runUpdate(sql, args);
        }

        Bukkit.getConsoleSender().sendMessage(Utils.tcc("&aSuccessfully sent MySQL command " + command.name()));
    }




    public static void createTable(String name, String... args) throws SQLException {
        String update = "CREATE TABLE IF NOT EXISTS " + name + "(";
        boolean last = false;
        int index = 0;
        for (String s : args){
            if (index + 1 == args.length){
                last = true;
            }
            update = update + s;
            if (!last){
                update = update + ", ";
            }
            index++;
        }
        update = update + ");";
        runUpdate(update);
    }
    public static void addColumnIfNotExists(String name, String statement){
        String update = "ALTER TABLE " + name + " ADD COLUMN IF NOT EXISTS " + statement;
        try {
            runUpdate(update);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


}
