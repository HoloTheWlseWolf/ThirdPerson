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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DB {


    public static void runUpdate(String query, Object... params) throws SQLException {
        try (PreparedStatement stmt = DatabaseManager.getConnection().prepareStatement(query)) {
            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }
            stmt.executeUpdate();
        }
    }

    public static <T> T runQuery(String query, ResultSetMapper<T> mapper, Object... params) throws SQLException {
        try (PreparedStatement stmt = DatabaseManager.getConnection().prepareStatement(query)) {
            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapper.map(rs) : null;
            }
        }
    }

    public interface ResultSetMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    /**
     * Usage is like this
     * @param command A Database Command value that specifies what type of command you want to send
     * @param columns Which columns do you want to target for queries or updates, in a query the right side of a pair is not used so its okay to make it null
     * @param conditions What are the conditions for the command should be like Pair.of(
     * @return will only return a value on a query. Otherwise, its null
     */
    @SafeVarargs
    public static Map<DatabaseColumn, Object> sendDatabaseCommand(DatabaseCommand command, @Nullable Pair<DatabaseColumn, Object>[] columns, Pair<String, Object>... conditions) throws SQLException {

        if (command.getCommandType().equals(DatabaseCommand.CommandType.INSERT)) {
            if (conditions.length != command.getArguments()) {
                throw new IllegalArgumentException("Invalid number of arguments");
            }
            List<Object> args = new ArrayList<>();

            for (Pair<String, Object> cond : conditions) {
                args.add(cond.second());
            }

            runUpdate(command.getCommand(), args.toArray());
        } else if (command.getCommandType().equals(DatabaseCommand.CommandType.UPDATE)) {
            if (columns == null || columns.length == 0) {
                throw new IllegalArgumentException("columnName and columnValue cannot be null for UPDATE commands.");
            }
            List<String> conditionStrings = new ArrayList<>();
            List<Object> conditionArgs = new ArrayList<>();

            List<String> targetColumns = new ArrayList<>();
            List<Object> columnValues = new ArrayList<>();
            // Build the WHERE clause
            for (Pair<String, Object> cond : conditions) {
                conditionStrings.add(cond.first() + " = ?");
                conditionArgs.add(cond.second());
            }

            for (Pair<DatabaseColumn, Object> column : columns) {
                targetColumns.add(column.first().getName() + " = ?");
                columnValues.add(column.second());
            }
            String conditionString = String.join(" AND ", conditionStrings);
            String columnString = String.join(", ", targetColumns);

            // Build the final SQL by injecting columnName and conditionString into the command template
            String sql = String.format(command.getCommand(), columnString, conditionString);

            // Add the column value to update as the first parameter
            columnValues.addAll(conditionArgs);

            runUpdate(sql, columnValues.toArray()); // assuming runUpdate accepts sql and args count or args themselves
        } else if (command.getCommandType().equals(DatabaseCommand.CommandType.DELETE)) {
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
        } else if (command.getCommandType().equals(DatabaseCommand.CommandType.QUERY)) {
            List<String> conditionStrings = new ArrayList<>();
            List<Object> conditionArgs = new ArrayList<>();

            List<String> targetColumns = new ArrayList<>();
            for (Pair<String, Object> cond : conditions) {
                conditionStrings.add(cond.first() + " = ?");
                conditionArgs.add(cond.second());
            }
            for (Pair<DatabaseColumn, Object> column : columns) {
                targetColumns.add(column.first().getName());
            }
            String conditionString = String.join(" AND ", conditionStrings);
            String columnString = String.join(", ", targetColumns);

            String sql = String.format(command.getCommand(), columnString, conditionString);

            return runQuery(sql, rs -> {
                Map<DatabaseColumn, Object> resultMap = new HashMap<>();
                for (Pair<DatabaseColumn, Object> column : columns){
                    DatabaseColumn queryColumn = column.first();
                    resultMap.put(queryColumn, rs.getObject(queryColumn.getName()));
                }
                return resultMap;
            }, conditionArgs);
        }

        Bukkit.getConsoleSender().sendMessage(Utils.tcc("&aSuccessfully sent MySQL command " + command.name()));
        return null;
    }


    public static void createTable(String name, String... args) throws SQLException {
        String update = "CREATE TABLE IF NOT EXISTS " + name + "(";
        boolean last = false;
        int index = 0;
        for (String s : args) {
            if (index + 1 == args.length) {
                last = true;
            }
            update = update + s;
            if (!last) {
                update = update + ", ";
            }
            index++;
        }
        update = update + ");";
        runUpdate(update);
    }

    public static void addColumnIfNotExists(String name, String statement) {
        String update = "ALTER TABLE " + name + " ADD COLUMN IF NOT EXISTS " + statement;
        try {
            runUpdate(update);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }


}
