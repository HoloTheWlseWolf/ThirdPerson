package me.honchkrow.thirdperson.mysql;

import it.unimi.dsi.fastutil.Pair;
import me.honchkrow.thirdperson.utils.Utils;
import org.bukkit.Bukkit;
import org.checkerframework.checker.units.qual.A;

import javax.annotation.Nullable;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.*;

public class DB {


    private static int runUpdate(String query, Object... params) throws SQLException {
        try (PreparedStatement stmt = DatabaseManager.getConnection().prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }

            stmt.executeUpdate();

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1); // You can change this to getInt or getObject if needed
                } else {
                    return 0;
                }
            }
        }

    }

    private static <T> T runQuery(String query, ResultSetMapper<T> mapper, Object... params) throws SQLException {
        try (PreparedStatement stmt = DatabaseManager.getConnection().prepareStatement(query)) {
            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapper.map(rs) : null;
            }
        }
    }

    private static <T> List<T> runMultiRowQuery(String query, ResultSetMapper<T> mapper, Object... params) throws SQLException {
        List<T> results = new ArrayList<>();
        try (PreparedStatement stmt = DatabaseManager.getConnection().prepareStatement(query)) {
            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    results.add(mapper.map(rs));
                }
            }
        }
        return results;
    }

    public interface ResultSetMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    @SafeVarargs
    public static void sendDelete(DatabaseTable table, Pair<DatabaseColumn, Object>... conditions) throws SQLException {
        if (conditions == null || conditions.length == 0) {
            throw new IllegalArgumentException("At least one condition is required for DELETE.");
        }
        List<DatabaseColumn> conditionList = new ArrayList<>();
        List<Object> arguments = new ArrayList<>();
        for (Pair<DatabaseColumn, Object> condition : conditions) {
            conditionList.add(condition.first());
            arguments.add(condition.second());
        }
        String preparedStatement = table.getDeleteStatement(conditionList.toArray(new DatabaseColumn[0]));
        runUpdate(preparedStatement, arguments.toArray(new Object[0]));
    }

    public static int sendInsert(DatabaseTable table, boolean overwriteOnDuplicate, Object... values) throws SQLException {
        String statement = table.getInsertStatement(overwriteOnDuplicate);
        return runUpdate(statement, values);
    }

    @SafeVarargs
    public static int sendUpdate(DatabaseTable table, Pair<DatabaseColumn, Object>[] updates, Pair<DatabaseColumn, Object>... conditions) throws SQLException {


        List<DatabaseColumn> targetColumns = new ArrayList<>();
        List<DatabaseColumn> conditionList = new ArrayList<>();
        List<Object> arguments = new ArrayList<>();
        for (Pair<DatabaseColumn, Object> update : updates) {
            targetColumns.add(update.first());
            arguments.add(update.second());
        }
        for (Pair<DatabaseColumn, Object> condition : conditions) {
            conditionList.add(condition.first());
            arguments.add(condition.second());
        }

        String preparedStatement = table.getUpdateStatement(targetColumns.toArray(new DatabaseColumn[0]), conditionList.toArray(new DatabaseColumn[0]));
        return runUpdate(preparedStatement, arguments.toArray(new Object[0]));
    }

    @SafeVarargs
    public static Map<DatabaseColumn, Object> sendQuery(DatabaseTable table, DatabaseColumn[] queries, Pair<DatabaseColumn, Object>... conditions) throws SQLException {
        List<DatabaseColumn> conditionList = new ArrayList<>();
        List<Object> arguments = new ArrayList<>();
        for (Pair<DatabaseColumn, Object> condition : conditions) {
            conditionList.add(condition.first());
            arguments.add(condition.second());
        }
        String statement = table.getQueryStatement(queries, conditionList.toArray(new DatabaseColumn[0]));

        try {
            return runQuery(statement, rs -> {
                Map<DatabaseColumn, Object> resultMap = new HashMap<>();
                for (DatabaseColumn column : queries) {
                    resultMap.put(column, rs.getObject(column.getName()));
                }
                return resultMap;
            }, arguments.toArray(new Object[0]));
        } catch (SQLException e) {
            return null;
        }
    }

    @SafeVarargs
    public static List<Map<DatabaseColumn, Object>> sendMultiLineQuery(DatabaseTable table, DatabaseColumn[] queries, Pair<DatabaseColumn, Object>... conditions) throws SQLException {
        List<DatabaseColumn> conditionList = new ArrayList<>();
        List<Object> arguments = new ArrayList<>();
        for (Pair<DatabaseColumn, Object> condition : conditions) {
            conditionList.add(condition.first());
            arguments.add(condition.second());
        }
        String statement = table.getQueryStatement(queries, conditionList.toArray(new DatabaseColumn[0]));

        try {
            return runMultiRowQuery(statement, rs -> {
                Map<DatabaseColumn, Object> resultMap = new HashMap<>();
                if (Arrays.stream(queries).toList().contains(DatabaseColumn.ALL)){
                    for (DatabaseTable.Column column : table.getColumns()){
                        resultMap.put(column.getColumnType(), rs.getObject(column.getColumnType().getName()));
                    }
                } else {
                    for (DatabaseColumn column : queries) {
                        resultMap.put(column, rs.getObject(column.getName()));
                    }
                }
                return resultMap;
            }, arguments.toArray(new Object[0]));
        } catch (SQLException e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    public static void createTable(DatabaseTable table) throws SQLException {
        runUpdate(table.getTableCreationStatement());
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
