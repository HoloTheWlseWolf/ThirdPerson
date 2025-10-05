package me.honchkrow.thirdperson.items;

import org.bukkit.Material;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;

import java.util.List;

public abstract class KingdomsItem {

    protected Material material;
    protected String name;
    protected List<String> lore;



    public KingdomsItem(Material material, String name){
        this.material = material;
        this.name = name;
    }

    public void onInteract(PlayerInteractEvent e){

    }
    public void onInteractEntity(PlayerInteractEntityEvent e){

    }
    public void onInventoryClick(InventoryClickEvent e){

    }
    public void onDrop(PlayerDropItemEvent e){

    }


}
