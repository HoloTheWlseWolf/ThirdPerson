package me.honchkrow.thirdperson;

import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import lombok.Getter;
import me.honchkrow.thirdperson.player.KingdomPlayer;
import me.honchkrow.thirdperson.player.ThirdPersonController;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class ThirdPerson extends JavaPlugin {

    @Getter
    private static ThirdPerson instance;

    @Getter
    private ProtocolManager protocolManager;


    @Getter
    private ClassManager classManager;

    @Override
    public void onEnable() {
        instance = this;
        protocolManager = ProtocolLibrary.getProtocolManager();

        classManager = new ClassManager(this);
        //Load All the classes/managers
        classManager.init();
        //register event listeners
        classManager.registerListeners();
        //register commands
        classManager.registerCommands();
        //setup loading correctly if the plugin is manually reloaded
        handleReloadEnable();
    }


    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }



    public void handleReloadEnable(){
        for (Player ps : Bukkit.getOnlinePlayers()){
            getClassManager().getPlayerManager().addPlayer(ps, new KingdomPlayer(ps.getUniqueId().toString()));
        }
    }
    public void handleReloadDisable(){

    }

}
