package me.honchkrow.thirdperson.items;

import jdk.jshell.execution.Util;
import me.honchkrow.thirdperson.ThirdPerson;
import me.honchkrow.thirdperson.utils.Utils;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

public abstract class KingdomsItem {

    protected Material material;
    protected String name;
    protected List<String> lore;

    protected KingdomsItemType itemType;

    protected final ThirdPerson main = ThirdPerson.getInstance();

    public KingdomsItem(Material material, String name, KingdomsItemType itemType){
        this.material = material;
        this.name = name;
        this.itemType = itemType;
    }

    public void onInteract(PlayerInteractEvent e){

    }
    public void onInteractEntity(PlayerInteractEntityEvent e){

    }
    public void onInventoryClick(InventoryClickEvent e){

    }
    public void onDrop(PlayerDropItemEvent e){

    }
    public ItemStack getItem(){
        ItemStack item = new ItemStack(material);
        ItemMeta im = item.getItemMeta();
        PersistentDataContainer container = im.getPersistentDataContainer();
        container.set(ItemManager.customItem, PersistentDataType.STRING, itemType.name());
        im.customName(Component.text(Utils.tcc(name)));
        im.lore();
        return item;
    }


}
