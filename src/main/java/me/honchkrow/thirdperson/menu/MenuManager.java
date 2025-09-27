package me.honchkrow.thirdperson.menu;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.protocol.nbt.*;
import com.github.retrooper.packetevents.protocol.world.blockentity.BlockEntityType;
import com.github.retrooper.packetevents.protocol.world.blockentity.BlockEntityTypes;
import com.github.retrooper.packetevents.protocol.world.states.WrappedBlockState;
import com.github.retrooper.packetevents.protocol.world.states.type.StateType;
import com.github.retrooper.packetevents.protocol.world.states.type.StateTypes;
import com.github.retrooper.packetevents.util.Vector3i;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerBlockChange;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerBlockEntityData;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerOpenSignEditor;
import me.honchkrow.thirdperson.utils.Utils;
import net.kyori.adventure.nbt.CompoundBinaryTag;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;

import java.util.HashMap;
import java.util.Map;

public class MenuManager implements Listener {

    private final Map<Player, Menu> openMenuMap = new HashMap<>();

    private final Map<Player, TextInputMenu> textInputMenuMap = new HashMap<>();

    public MenuManager(){

    }

    public Menu getOpenMenu(Player p){
        return openMenuMap.get(p);
    }

    public void openMenu(Player p, Menu menu){
        openMenuMap.put(p, menu);
        p.openInventory(menu.getInventory());
    }

    public void closeMenu(Player p){
        openMenuMap.remove(p);
    }

    public boolean hasOpenMenu(Player p){
        return openMenuMap.containsKey(p);
    }

    public void sendTextInputRequest(Player p, TextInputMenu menu, String flavor){
        Vector3i blockUpdateLocation = new Vector3i(p.getLocation().getBlockX(), p.getLocation().getBlockY() + 4, p.getLocation().getBlockZ());

        NBTCompound signTag = new NBTCompound();
        signTag.setTag("id", new NBTString("minecraft:sign"));
        signTag.setTag("x", new NBTInt(blockUpdateLocation.getX()));
        signTag.setTag("y", new NBTInt(blockUpdateLocation.getY()));
        signTag.setTag("z", new NBTInt(blockUpdateLocation.getZ()));

        // Create front text with colored/styled messages
        NBTCompound frontText = new NBTCompound();
        NBTList messages = new NBTList(NBTType.STRING);

        // First line empty for user input
        messages.addTag(new NBTString(""));
        messages.addTag(new NBTString(Utils.tcc("&m═══════════")));
        // Decorative lines
        messages.addTag(new NBTString(Utils.tcc(flavor)));
        messages.addTag(new NBTString(Utils.tcc("&m═══════════")));

        frontText.setTag("messages", messages);
        frontText.setTag("color", new NBTString("black"));
        frontText.setTag("has_glowing_text", new NBTByte((byte) 0));
        signTag.setTag("front_text", frontText);

        WrapperPlayServerBlockChange blockUpdate =
                new WrapperPlayServerBlockChange(blockUpdateLocation, WrappedBlockState.getDefaultState(StateTypes.OAK_SIGN));
        WrapperPlayServerOpenSignEditor signEditor = new WrapperPlayServerOpenSignEditor(blockUpdateLocation, true);
        WrapperPlayServerBlockEntityData signData =
                new WrapperPlayServerBlockEntityData(blockUpdateLocation, BlockEntityTypes.SIGN, signTag); // 9 = sign block entity type
        PacketEvents.getAPI().getPlayerManager().sendPacket(p, blockUpdate);
        PacketEvents.getAPI().getPlayerManager().sendPacket(p, signData);
        PacketEvents.getAPI().getPlayerManager().sendPacket(p, signEditor);
        textInputMenuMap.put(p, menu);
    }

    public TextInputMenu getTextInputMenu(Player p){
        return textInputMenuMap.get(p);
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent e){
        Player p = (Player) e.getPlayer();
        if (hasOpenMenu(p) && !e.getReason().equals(InventoryCloseEvent.Reason.OPEN_NEW)){
            Menu menu = getOpenMenu(p);
            menu.onClose(e);
            closeMenu(p);
        }
    }

    @EventHandler
    public void onClick(InventoryClickEvent e){
        if (e.getWhoClicked() instanceof Player p){
            if (hasOpenMenu(p)){
                Menu menu = getOpenMenu(p);
                menu.onClick(e);
            }
        }
    }


}
