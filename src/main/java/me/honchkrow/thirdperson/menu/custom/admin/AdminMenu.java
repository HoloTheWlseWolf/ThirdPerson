package me.honchkrow.thirdperson.menu.custom.admin;

import me.honchkrow.thirdperson.menu.Menu;
import me.honchkrow.thirdperson.menu.MenuItem;
import me.honchkrow.thirdperson.menu.custom.admin.editor.spiriteditor.SpeciesListMenu;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Pig;
import org.bukkit.entity.Player;

public class AdminMenu extends Menu {
    public AdminMenu(Player owner) {
        super(owner, 6);
        addItems();
    }

    @Override
    public void addItems(){
        addMenuItem(0, editSpecies());
        addMenuItem(44, debugButton());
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

    public MenuItem debugButton(){
        MenuItem item = new MenuItem(Material.RED_DYE);
        item.setDisplayName("&cDebug Button");
        item.setOnClick(e -> {
           debugFunction();
        });
        return item;
    }

    public void debugFunction(){
        Entity ent = owner.getLocation().getWorld().spawn(owner.getLocation(), Pig.class);

        main.getClassManager().getHologramManager().createNewNameTag(owner.getLocation(), ent, "&a&lBig Pig", "&710/10 &c&lHP", "&7&oLevel 2");
    }
}
