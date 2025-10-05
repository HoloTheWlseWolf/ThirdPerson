package me.honchkrow.thirdperson.menu.custom.monster;

import me.honchkrow.thirdperson.Monsters.Spirit;
import me.honchkrow.thirdperson.menu.Menu;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;

public class MonsterInventory extends Menu {

    private final Spirit spirit;

    public MonsterInventory(Spirit spirit) {
        super(null, 6, spirit.getName() + "'s Inventory");
        this.spirit = spirit;
        addItems();
    }

    @Override
    public void addItems() {

    }


    public void addItem(ItemStack item){
        inventory.addItem(item);
    }
    public void clear(){
        inventory.clear();
    }

    public void loadContents(ItemStack[] contents){
        inventory.setContents(contents);
    }

    @Override
    public void onClick(InventoryClickEvent e) {
        super.onClick(e);
        e.setCancelled(false);
        spirit.markDirty();
    }

    @Override
    public void onClose(InventoryCloseEvent e) {
        super.onClose(e);
        spirit.markDirty();
    }

    public ItemStack[] getContents(){
        return inventory.getContents();
    }
}
