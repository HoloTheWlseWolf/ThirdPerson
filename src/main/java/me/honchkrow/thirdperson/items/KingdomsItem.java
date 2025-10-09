package me.honchkrow.thirdperson.items;

import jdk.jshell.execution.Util;
import lombok.Getter;
import me.honchkrow.thirdperson.ThirdPerson;
import me.honchkrow.thirdperson.utils.Utils;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.checkerframework.checker.units.qual.A;

import java.util.*;

public abstract class KingdomsItem {

    protected Material material;
    protected String name;
    protected List<String> lore = new ArrayList<>();

    protected Map<ItemModifier, Object> modifiers = new HashMap<>();
    @Getter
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

    public Object getModifierValue(ItemModifier modifier){
        return modifiers.get(modifier);
    }
    public Set<ItemModifier> getModifiers(){
        return modifiers.keySet();
    }
    public void setModifier(ItemModifier type, Object value){
        if (value.getClass().equals(type.getRequiredType())){
            modifiers.put(type, value);
            setLore();
        } else {
            throw new IllegalArgumentException("Invalid value type for modifier " + type.name());
        }
    }

    public void setLore(){
        lore.clear();
    }

    public ItemStack getItem(){
        ItemStack item = new ItemStack(material);
        ItemMeta im = item.getItemMeta();
        PersistentDataContainer container = im.getPersistentDataContainer();
        container.set(ItemManager.customItem, PersistentDataType.STRING, itemType.name());
        for (Map.Entry<ItemModifier, Object> entry : modifiers.entrySet()) {
            ItemModifier modifier = entry.getKey();
            NamespacedKey key = ItemManager.modifierNamespacedKeyMap.get(modifier);
            modifier.setValue(item, key, entry.getValue());
        }
        im.customName(Component.text(Utils.tcc(name)));
        List<Component> loreLines = new ArrayList<>();
        for (String line : lore){
            loreLines.add(Component.text(Utils.tcc(line)));
        }
        im.lore(loreLines);
        item.setItemMeta(im);
        return item;
    }



}
