package me.honchkrow.thirdperson.events;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.*;
import it.unimi.dsi.fastutil.Pair;
import me.honchkrow.thirdperson.Monsters.Spirit;
import me.honchkrow.thirdperson.ThirdPerson;
import me.honchkrow.thirdperson.kingdoms.ChunkCoordinates;
import me.honchkrow.thirdperson.kingdoms.ClaimedChunk;
import me.honchkrow.thirdperson.kingdoms.Kingdom;
import me.honchkrow.thirdperson.mysql.DB;
import me.honchkrow.thirdperson.mysql.DatabaseColumn;
import me.honchkrow.thirdperson.mysql.DatabaseTable;
import me.honchkrow.thirdperson.player.KingdomPlayer;
import me.honchkrow.thirdperson.player.ThirdPersonController;
import me.honchkrow.thirdperson.player.InputDirection;
import me.honchkrow.thirdperson.utils.Utils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import net.kyori.adventure.title.TitlePart;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityDismountEvent;
import org.bukkit.event.entity.EntityInteractEvent;
import org.bukkit.event.player.*;

import java.lang.reflect.Field;
import java.sql.SQLException;
import java.time.Duration;
import java.util.List;

public class Events implements Listener {

    private final ThirdPerson main = ThirdPerson.getInstance();


    public Events() {
        interceptInputs();
    }

    public void interceptInputs() {
        main.getProtocolManager().addPacketListener(
                new PacketAdapter(main, ListenerPriority.NORMAL, PacketType.Play.Server.ENTITY_METADATA) {
                    @Override
                    public void onPacketSending(PacketEvent event){

                    }
                }
        );
        main.getProtocolManager().addPacketListener(

                new PacketAdapter(main, ListenerPriority.NORMAL, PacketType.Play.Client.STEER_VEHICLE) {
                    @Override
                    public void onPacketReceiving(PacketEvent event) {
                        Player player = event.getPlayer();
                        ThirdPersonController customPlayer = main.getClassManager().getPlayerManager().getCustomPlayer(player).getThirdPersonController();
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

                            if (jump) {
                                customPlayer.toggleLockedCam();
                            }
                            if (sprint) {
                                customPlayer.setShouldDodge(true);
                            }
                            if (shift) {
                                Bukkit.getScheduler().runTask(main, customPlayer::toggleThirdPersonMode);

                            }
                        }
                    }
                }

        );
    }

    @EventHandler
    public void onDeath(EntityDeathEvent e){
        main.getClassManager().getHologramManager().removeOnDeath(e);
    }

    @EventHandler
    public void onEntityInteract(PlayerInteractEntityEvent e){
        if (main.getClassManager().getSpiritManager().isSpirit(e.getRightClicked())){
            Spirit spirit = main.getClassManager().getSpiritManager().getSpirit(e.getRightClicked());
            spirit.openInventory(e.getPlayer());
        }
    }

    @EventHandler
    public void onEntityDamage(EntityDamageByEntityEvent e){
        if (e.getDamager() instanceof Player){
            if (main.getClassManager().getSpiritManager().isSpirit(e.getEntity())){
                Spirit spirit = main.getClassManager().getSpiritManager().getSpirit(e.getEntity());
                spirit.addTorpor(1);
            }
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        if (e.getFrom().getX() == e.getTo().getX() && e.getFrom().getZ() == e.getTo().getZ()) {
            return;
        }
        if (e.getFrom().getChunk().getX() != e.getTo().getChunk().getX() || e.getFrom().getChunk().getZ() != e.getTo().getChunk().getZ()) {
            ChunkCoordinates coordinates = new ChunkCoordinates(e.getTo().getChunk().getX(), e.getTo().getChunk().getZ());
            ChunkCoordinates coordinatesOld = new ChunkCoordinates(e.getFrom().getChunk().getX(), e.getFrom().getChunk().getZ());
            ClaimedChunk newChunk =  main.getClassManager().getKingdomManager().getClaimedChunk(coordinates);
            ClaimedChunk oldChunk =  main.getClassManager().getKingdomManager().getClaimedChunk(coordinatesOld);
            if (newChunk != null){
                if (oldChunk == null || !oldChunk.getKingdomID().equals(newChunk.getKingdomID())){
                    e.getPlayer().playSound(e.getPlayer(), Sound.BLOCK_NOTE_BLOCK_BASS, 100, 3F);

                    Kingdom newKingdom = main.getClassManager().getKingdomManager().getKingdom(newChunk.getKingdomID());
                    e.getPlayer().showTitle(Title.title(
                            Component.text(Utils.tcc("&a&lNow Entering")),
                            Component.text(Utils.tcc("&7&n" + newKingdom.getKingdomName())),
                            Title.Times.times(
                                    Duration.ofMillis(500),
                                    Duration.ofMillis(1000),
                                    Duration.ofMillis(500)

                            )));
                }
            } else {
                if (oldChunk != null) {
                    e.getPlayer().playSound(e.getPlayer(), Sound.BLOCK_NOTE_BLOCK_BASS, 100, 1F);
                    Kingdom oldKingdom = main.getClassManager().getKingdomManager().getKingdom(oldChunk.getKingdomID());
                    e.getPlayer().showTitle(Title.title(
                            Component.text(Utils.tcc("&e&lNow Leaving")),
                            Component.text(Utils.tcc(Utils.tcc("&7&n" + oldKingdom.getKingdomName()))),
                            Title.Times.times(
                                    Duration.ofMillis(500),
                                    Duration.ofMillis(1000),
                                    Duration.ofMillis(500)

                            )));
                }
            }
        }
    }


    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        //Should create if they havent joined before.
        main.getClassManager().getPlayerManager().loadPlayer(p.getUniqueId().toString());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        Player p = e.getPlayer();
        main.getClassManager().getPlayerManager().removeCustomPlayer(p);
    }


    @EventHandler
    public void onDismount(EntityDismountEvent e) {

    }
}
