package me.honchkrow.thirdperson.events;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.*;
import it.unimi.dsi.fastutil.Pair;
import me.honchkrow.thirdperson.ThirdPerson;
import me.honchkrow.thirdperson.mysql.DB;
import me.honchkrow.thirdperson.mysql.DatabaseCommand;
import me.honchkrow.thirdperson.player.ThirdPersonController;
import me.honchkrow.thirdperson.player.InputDirection;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDismountEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.sql.SQLException;

public class Events implements Listener {

    private final ThirdPerson main = ThirdPerson.getInstance();


    public Events(){
        interceptInputs();
    }

    public void interceptInputs(){
        main.getProtocolManager().addPacketListener(

                new PacketAdapter(main, ListenerPriority.NORMAL, PacketType.Play.Client.STEER_VEHICLE) {
                    @Override
                    public void onPacketReceiving(PacketEvent event) {
                        Player player = event.getPlayer();
                        ThirdPersonController customPlayer = main.getClassManager().getPlayerManager().getCustomPlayer(player);
                        if (customPlayer.isThirdPersonMode()) {
                            PacketContainer packet = event.getPacket();
                            InternalStructure input = packet.getStructures().read(0);
                            boolean forward = input.getBooleans().read(0);
                            boolean backward = input.getBooleans().read(1);
                            boolean left = input.getBooleans().read(2);
                            boolean right = input.getBooleans().read(3);
                            boolean jump = input.getBooleans().read(4);
                            boolean shift = input.getBooleans().read(5);
                            boolean sprint = input.getBooleans().read(6);

                            customPlayer.setLastInput(new InputDirection(forward, backward, left, right));

                            if (jump){
                                customPlayer.toggleLockedCam();
                            }
                            if (sprint){
                                customPlayer.setShouldDodge(true);
                            }
                            if (shift){
                                Bukkit.getScheduler().runTask(main, customPlayer::toggleThirdPersonMode);

                            }
                        }
                    }
                }

        );
    }



    @EventHandler
    public void onJoin(PlayerJoinEvent e){
        Player p = e.getPlayer();
        main.getClassManager().getPlayerManager().addPlayer(p, new ThirdPersonController(p.getUniqueId().toString()));
        try {
            DB.sendDatabaseCommand(DatabaseCommand.CREATE_PLAYER, null, null,
                    Pair.of("uuid", p.getUniqueId().toString()),
                    Pair.of("kingdom", null),
                    Pair.of("inventory", null));
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e){
        Player p = e.getPlayer();
        main.getClassManager().getPlayerManager().removeCustomPlayer(p);
    }


    @EventHandler
    public void onDismount(EntityDismountEvent e){
//        if (e.getEntity() instanceof Player){
//            Player p = (Player) e.getEntity();
//            CustomPlayer customPlayer = main.getClassManager().getPlayerManager().getCustomPlayer(p);
//            if (customPlayer.isThirdPersonMode()) {
//                customPlayer.toggleThirdPersonMode();
//            }
//        }
    }
}
