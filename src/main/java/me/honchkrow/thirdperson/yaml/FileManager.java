package me.honchkrow.thirdperson.yaml;

import me.honchkrow.thirdperson.ThirdPerson;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;

public class FileManager {


    private File mysql;

    private FileConfiguration mysqlConfig;

    private final ThirdPerson main = ThirdPerson.getInstance();

    public FileManager(){
        File dataFolder = main.getDataFolder();
        if (!dataFolder.exists()) {
            dataFolder.mkdirs(); // ✅ Create plugin folder if it doesn't exist
        }
        loadMysql();
        setUpDefaults();
    }


    public void loadMysql(){
        mysql = new File(main.getDataFolder().getAbsolutePath() + "//mysql.yml");
        try {
            if (!mysql.exists()) {
                mysql.createNewFile();
            }
            mysqlConfig = YamlConfiguration.loadConfiguration(mysql);
        } catch (IOException e){
            e.printStackTrace();
            System.out.println("Maze Runner | File initialization failed [mysql].");
        }
    }

    public FileConfiguration getMySQLConfig(){
        return mysqlConfig;
    }

    public void saveMySQLConfig(){
        try {
            getMySQLConfig().save(mysql);
        } catch (Exception e){
            System.out.println("Failed in saving MYSQL file");
        }
        main.saveConfig();
    }

    public String getMysqlString(String info){
        return getMySQLConfig().getString("database." + info);
    }
    public int getMysqlInt(String info){
        return getMySQLConfig().getInt("database." + info);
    }

    public void setUpDefaults(){
        if (getMySQLConfig().get("database.host") == null) {
            getMySQLConfig().set("database.host", "fill_in");
        }
        if (getMySQLConfig().get("database.username") == null) {
            getMySQLConfig().set("database.username", "fill_in");
        }
        if (getMySQLConfig().get("database.password") == null) {
            getMySQLConfig().set("database.password", "fill_in");
        }
        if (getMySQLConfig().get("database.port") == null) {
            getMySQLConfig().set("database.port", "fill_in");
        }
        if (getMySQLConfig().get("database.database") == null) {
            getMySQLConfig().set("database.database", "fill_in");
        }

        saveMySQLConfig();
    }

}
