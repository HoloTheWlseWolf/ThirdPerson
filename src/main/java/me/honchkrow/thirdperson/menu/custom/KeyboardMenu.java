package me.honchkrow.thirdperson.menu.custom;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.wrappers.WrappedChatComponent;
import me.honchkrow.thirdperson.menu.Menu;
import me.honchkrow.thirdperson.menu.MenuItem;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.InventoryView;

public abstract class KeyboardMenu extends Menu {

    String returnString = "";

    private ProtocolManager protocolManager = main.getProtocolManager();

    public KeyboardMenu(Player owner, int rows, Menu parentMenu) {
        super(owner, rows, parentMenu, "Keyboard Menu");
    }

    @Override
    public void addItems(){
        String characters = "abcdefghijklmnopqrstuvwxyz";

    }


    public MenuItem letterKey(String input){
        MenuItem item = new MenuItem(Material.GREEN_STAINED_GLASS_PANE);
        item.setDisplayName("&a&l" + input.toUpperCase());
        item.setOnClick(e -> {
            if (e.getClick() == ClickType.LEFT){
                returnString = returnString + input;
            } else if (e.getClick() == ClickType.SHIFT_LEFT){
                returnString = returnString + input.toUpperCase();
            }
            owner.closeInventory();
        });
        return item;
    }

}
