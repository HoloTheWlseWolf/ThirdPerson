package me.honchkrow.thirdperson.menu;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;

import java.util.HashMap;
import java.util.Map;

public class MenuManager implements Listener {

    private final Map<Player, Menu> openMenuMap = new HashMap<>();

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
