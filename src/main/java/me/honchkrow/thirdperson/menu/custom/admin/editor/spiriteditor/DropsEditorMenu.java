package me.honchkrow.thirdperson.menu.custom.admin.editor.spiriteditor;

import me.honchkrow.thirdperson.Monsters.Rarity;
import me.honchkrow.thirdperson.Monsters.SpiritSpecies;
import me.honchkrow.thirdperson.menu.Menu;
import me.honchkrow.thirdperson.menu.MenuItem;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class DropsEditorMenu extends Menu {

    private SpiritSpecies species;
    private Rarity rarity;

    public DropsEditorMenu(Player owner, Menu parentMenu, SpiritSpecies species, Rarity rarity) {
        super(owner, 6, parentMenu);
        this.species = species;
        this.rarity = rarity;
        addItems();
    }

    @Override
    public void addItems() {
        int slot = 0;
        clearItems(true);
        List<ItemStack> drops = species.getDropsForRarity(rarity);
        if (drops != null) {
            for (ItemStack item : drops) {
                addMenuItem(slot, dropItem(item));
                slot++;
            }
        }
        populateInventory();
    }

    public MenuItem dropItem(ItemStack item){
        MenuItem menuItem = new MenuItem(item.getType());
        menuItem.setItem(item);
        menuItem.setOnClick(e ->{
            owner.sendMessage("dbug");
            species.removeDrop(rarity, item);
            owner.getInventory().addItem(item);
            addItems();
        });
        return menuItem;
    }

    @Override
    public void onClick(InventoryClickEvent e) {
        super.onClick(e);
        e.setCancelled(true);
        if (e.getClickedInventory() == owner.getInventory()){
            if (e.getCurrentItem() != null){
                ItemStack item = e.getCurrentItem();
                species.addDrop(rarity, item.clone());
                item.setAmount(0);
                addItems();
            }
        }
    }


    @Override
    public void onClose(InventoryCloseEvent e) {
        Bukkit.getScheduler().runTaskLater(main, run -> {
            main.getClassManager().getMenuManager().openMenu(owner, getParentMenu());
        }, 5L);
    }
}
