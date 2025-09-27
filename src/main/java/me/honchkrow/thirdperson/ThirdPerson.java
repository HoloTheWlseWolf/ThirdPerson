package me.honchkrow.thirdperson;

import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import io.github.retrooper.packetevents.factory.spigot.SpigotPacketEventsBuilder;
import lombok.Getter;
import me.honchkrow.thirdperson.events.PacketListeners;
import me.honchkrow.thirdperson.player.KingdomPlayer;
import me.honchkrow.thirdperson.player.ThirdPersonController;
import me.honchkrow.thirdperson.utils.Utils;
import me.tofaa.entitylib.APIConfig;
import me.tofaa.entitylib.EntityLib;
import me.tofaa.entitylib.spigot.SpigotEntityLibPlatform;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.logging.Logger;

public final class ThirdPerson extends JavaPlugin {

    @Getter
    private static ThirdPerson instance;

    @Getter
    private ProtocolManager protocolManager;


    @Getter
    private ClassManager classManager;

    @Override
    public void onLoad() {
        // Initialize PacketEvents
        PacketEvents.setAPI(SpigotPacketEventsBuilder.build(this));
        PacketEvents.getAPI().load();
    }

    @Override
    public void onEnable() {
        instance = this;
        PacketEvents.getAPI().getEventManager().registerListener(new PacketListeners(), PacketListenerPriority.NORMAL);
        PacketEvents.getAPI().init();
        protocolManager = ProtocolLibrary.getProtocolManager();
        // Initialize PacketEvents
        SpigotEntityLibPlatform platform = new SpigotEntityLibPlatform(this);
        APIConfig settings = new APIConfig(PacketEvents.getAPI())
                .debugMode()
                .tickTickables()
                .usePlatformLogger();

        EntityLib.init(platform, settings);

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
        if (classManager.getDatabaseManager() != null){
            classManager.getDatabaseManager().shutdown();
        }
        // Terminate PacketEvents
        PacketEvents.getAPI().terminate();
        getLogger().info("ThirdPerson plugin disabled!");
    }



    public void handleReloadEnable(){
        for (Player ps : Bukkit.getOnlinePlayers()){
            getClassManager().getPlayerManager().loadPlayer(ps.getUniqueId().toString());
        }
    }
    public void handleReloadDisable(){

    }

}
