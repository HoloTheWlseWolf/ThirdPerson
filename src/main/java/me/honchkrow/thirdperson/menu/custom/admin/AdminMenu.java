package me.honchkrow.thirdperson.menu.custom.admin;

import me.honchkrow.thirdperson.menu.Menu;
import me.honchkrow.thirdperson.menu.MenuItem;
import me.honchkrow.thirdperson.menu.custom.admin.editor.spiriteditor.SpeciesListMenu;
import me.honchkrow.thirdperson.menu.custom.admin.utility.items.AllItemsMenu;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class AdminMenu extends Menu {
    public AdminMenu(Player owner) {
        super(owner, 6, "Admin Menu");
        addItems();
    }

    @Override
    public void addItems(){
        addMenuItem(0, editSpecies());
        addMenuItem(44, debugButton());
        addMenuItem(1, getItems());
        populateInventory();
    }

    public MenuItem editSpecies(){
        MenuItem item  = new MenuItem(Material.ENDER_DRAGON_SPAWN_EGG);
        item.setDisplayName("&a&lEdit Spirit Species");
        item.addSimpleLore("&7Left Click to View Species List");
        item.setOnClick(e -> {
            SpeciesListMenu menu = new SpeciesListMenu(owner, this);
            main.getClassManager().getMenuManager().openMenu(owner, menu);
        });
        return item;
    }
    public MenuItem getItems(){
        MenuItem item  = new MenuItem(Material.CHEST);
        item.setDisplayName("&a&lOpen Admin Item Selector");
        item.addSimpleLore("&7Left Click to View Item List");
        item.setOnClick(e -> {
            AllItemsMenu menu = new AllItemsMenu(owner, this);
            main.getClassManager().getMenuManager().openMenu(owner, menu);
        });
        return item;
    }

    public MenuItem debugButton(){
        MenuItem item = new MenuItem(Material.RED_DYE);
        item.setDisplayName("&cDebug Button");
        item.setOnClick(e -> {
           debugFunction();
        });
        return item;
    }

    public void debugFunction(){

    }
}
