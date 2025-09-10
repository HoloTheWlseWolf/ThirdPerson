package me.honchkrow.thirdperson.mysql;

import me.honchkrow.thirdperson.ThirdPerson;
import me.honchkrow.thirdperson.utils.Utils;
import me.honchkrow.thirdperson.yaml.FileManager;
import org.bukkit.Bukkit;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseManager {

    private static Connection connection;
    private final ThirdPerson main = ThirdPerson.getInstance();


    public DatabaseManager() {
        FileManager fileManager = main.getClassManager().getFileManager();
        String host = fileManager.getMysqlString("host");
        int port = fileManager.getMysqlInt("port");
        String username = fileManager.getMysqlString("username");
        String password = fileManager.getMysqlString("password");
        String database = fileManager.getMysqlString("database");
        try {
            connect(host, port, database, username, password);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        createTables();
    }


    public void createTables() {
        for (DatabaseTable table : DatabaseTable.values()) {
            String[] statements = table.getStrings();
            try {
                DB.createTable(table.toString(), statements);
                Bukkit.getConsoleSender().sendMessage(Utils.tcc("&aSuccessfully created/loaded " + table.toString() + " table."));
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
//            for (String s : statements){
//                DB.addColumnIfNotExists(table.toString(), s);
//            }
        }
    }

    public void connect(String host, int port, String database, String username, String password) throws SQLException {
        if (connection != null && !connection.isClosed()) return;

        String url = "jdbc:mysql://" + host + ":" + port + "/" + database + "?useSSL=false&autoReconnect=true";

        connection = DriverManager.getConnection(url, username, password);
        Bukkit.getConsoleSender().sendMessage(Utils.tcc("&aSuccessfully connected mysql!", '&'));
    }

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            throw new SQLException("Connection is not initialized.");
        }
        return connection;
    }

    public static void disconnect() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                Bukkit.getConsoleSender().sendMessage(Utils.tcc("&cSuccessfully disconnected mysql!", '&'));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

}
