package me.honchkrow.thirdperson.menu.custom.admin.editor.spiriteditor;

import me.honchkrow.thirdperson.monsters.Rarity;
import me.honchkrow.thirdperson.monsters.SpiritSpecies;
import me.honchkrow.thirdperson.menu.Menu;
import me.honchkrow.thirdperson.menu.MenuItem;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;

public class DropsEditSelectorMenu extends Menu {

    private SpiritSpecies species;
    public DropsEditSelectorMenu(Player owner, Menu parentMenu, SpiritSpecies species) {
        super(owner, 6, parentMenu, "Edit Drops");
        this.species = species;
        addItems();
    }

    @Override
    public void addItems(){
        int slot = 0;
        for (Rarity rarity : Rarity.values()){
            addMenuItem(slot, dropRaritySelector(rarity));
            slot++;
        }
        populateInventory();
    }


    public MenuItem dropRaritySelector(Rarity rarity){
        MenuItem item = new MenuItem(Material.DIAMOND);
        item.setDisplayName("&a&l" + rarity.name());
        item.addSimpleLore("&7Click to edit the drops for this rarity");
        item.setOnClick(e ->{
           DropsEditorMenu menu = new DropsEditorMenu(owner, this, species, rarity);
           main.getClassManager().getMenuManager().openMenu(owner, menu);
        });
        return item;
    }

    @Override
    public void onClose(InventoryCloseEvent e){
        Bukkit.getScheduler().runTaskLater(main, run -> {
            main.getClassManager().getMenuManager().openMenu(owner, getParentMenu());
        }, 5L);
    }
}
