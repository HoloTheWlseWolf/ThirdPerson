package me.honchkrow.thirdperson.events;

import com.github.retrooper.packetevents.event.PacketListener;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.packettype.PacketTypeCommon;
import com.github.retrooper.packetevents.protocol.player.User;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientUpdateSign;
import me.honchkrow.thirdperson.Monsters.Spirit;
import me.honchkrow.thirdperson.ThirdPerson;
import me.honchkrow.thirdperson.menu.TextInputMenu;
import me.honchkrow.thirdperson.player.KingdomPlayer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.TitlePart;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

public class PacketListeners implements PacketListener {


    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        User user = event.getUser();
//        if (event.getPacketType() != PacketType.Play.Client.CLIENT_TICK_END) {
//            System.out.println(event.getPacketType());
//        }
        if (event.getPacketType().equals(PacketType.Play.Client.USE_ITEM)){
            Player player = event.getPlayer();
            if (player.getInventory().getItemInMainHand().getType().equals(Material.SPYGLASS)){
                ThirdPerson.getInstance().getClassManager().getPlayerManager().getCustomPlayer(player).startUsingSpyglass();

            }
        }
        if (event.getPacketType().equals(PacketType.Play.Client.PLAYER_DIGGING)){
            Player player = event.getPlayer();
            KingdomPlayer kingdomPlayer =  ThirdPerson.getInstance().getClassManager().getPlayerManager().getCustomPlayer(player);
            if (kingdomPlayer.isUsingSpyglass()){
                kingdomPlayer.stopUsingSpyglass();
            }
        }
        if (event.getPacketType().equals(PacketType.Play.Client.UPDATE_SIGN)){
            Bukkit.getConsoleSender().sendMessage("Successfully received sign update packet");

            // Extract ALL data from the packet BEFORE scheduling the task
            WrapperPlayClientUpdateSign update = new WrapperPlayClientUpdateSign(event);
            String[] textLines = update.getTextLines(); // Get the data now!
            Object player = event.getPlayer(); // Store player reference

            // Cancel the event to prevent default sign behavior
            event.setCancelled(true);

            // Now schedule the task with the extracted data
            Bukkit.getScheduler().runTask(ThirdPerson.getInstance(), () -> {
                TextInputMenu menu = ThirdPerson.getInstance().getClassManager().getMenuManager().getTextInputMenu(event.getPlayer());
                if (menu != null && textLines.length > 0){
                    menu.onSignUpdate(textLines[0]);
                }
            });
        }
    }
}
