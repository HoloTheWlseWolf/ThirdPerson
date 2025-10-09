package me.honchkrow.thirdperson;

import lombok.Getter;
import me.honchkrow.thirdperson.Monsters.SpiritManager;
import me.honchkrow.thirdperson.commands.Commands;
import me.honchkrow.thirdperson.events.Events;
import me.honchkrow.thirdperson.holograms.HologramManager;
import me.honchkrow.thirdperson.items.ItemManager;
import me.honchkrow.thirdperson.kingdoms.KingdomManager;
import me.honchkrow.thirdperson.menu.MenuManager;
import me.honchkrow.thirdperson.mysql.DatabaseManager;
import me.honchkrow.thirdperson.player.PlayerManager;
import me.honchkrow.thirdperson.yaml.FileManager;
import org.bukkit.Bukkit;

import java.util.Objects;

public class ClassManager {

    private final ThirdPerson main;

    @Getter
    private PlayerManager playerManager;

    private Commands commands;

    @Getter
    private MenuManager menuManager;

    @Getter
    private KingdomManager kingdomManager;

    @Getter
    private DatabaseManager databaseManager;

    @Getter
    private ItemManager itemManager;

    @Getter
    private FileManager fileManager;

    @Getter
    private SpiritManager spiritManager;

    @Getter
    private Events events;

    @Getter
    private HologramManager hologramManager;

    public ClassManager(ThirdPerson main){
        this.main = main;
    }


    public void init(){
        fileManager = new FileManager();
        databaseManager = new DatabaseManager();
        //the above two must come first.
        playerManager = new PlayerManager();
        commands = new Commands();
        menuManager = new MenuManager();
        events = new Events();
        hologramManager = new HologramManager();
        itemManager = new ItemManager();
        kingdomManager = new KingdomManager();
        spiritManager = new SpiritManager();
    }


    public void registerListeners(){
        Bukkit.getPluginManager().registerEvents(events, main);
        Bukkit.getPluginManager().registerEvents(menuManager, main);
    }


    public void registerCommands(){
        Objects.requireNonNull(main.getCommand("thirdperson")).setExecutor(commands);
        Objects.requireNonNull(main.getCommand("menu")).setExecutor(commands);
        Objects.requireNonNull(main.getCommand("adminmenu")).setExecutor(commands);
    }
}
