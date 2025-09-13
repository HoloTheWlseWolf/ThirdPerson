package me.honchkrow.thirdperson.mysql;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import me.honchkrow.thirdperson.ThirdPerson;
import me.honchkrow.thirdperson.utils.Utils;
import me.honchkrow.thirdperson.yaml.FileManager;
import org.bukkit.Bukkit;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseManager {

    private final ThirdPerson main = ThirdPerson.getInstance();
    private static HikariDataSource dataSource;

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
            try {
                DB.createTable(table);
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
        HikariConfig config  = new HikariConfig();
        config.setJdbcUrl("jdbc:mysql://" + host + ":" + port + "/" + database + "?useSSL=false&autoReconnect=true");
        config.setUsername(username);
        config.setPassword(password);

        // Optional tuning parameters
        config.setMaximumPoolSize(10);      // max concurrent connections
        config.setMinimumIdle(2);           // minimum idle connections
        config.setIdleTimeout(600000);      // 10 minutes
        config.setMaxLifetime(1800000);     // 30 minutes
        config.setConnectionTimeout(30000); // 30 seconds

        dataSource = new HikariDataSource(config);
        Bukkit.getConsoleSender().sendMessage(Utils.tcc("&aDatabase connected successfully!"));
    }

    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    public void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
        Bukkit.getConsoleSender().sendMessage(Utils.tcc("&aDatabase connection successfully shut down!"));
    }


}
