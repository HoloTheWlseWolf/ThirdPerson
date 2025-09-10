package me.honchkrow.thirdperson.menu.custom;

import me.honchkrow.thirdperson.menu.Menu;
import me.honchkrow.thirdperson.menu.MenuItem;
import me.honchkrow.thirdperson.menu.custom.kingdom.KingdomCreate;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class MainMenu extends Menu {

    public MainMenu(Player owner) {
        super(owner, 6);
        setupMenu();
    }

    public void setupMenu(){
        addMenuItem(0, kingdomManager());
        populateInventory();
    }

    public MenuItem kingdomManager(){
        MenuItem item = new MenuItem(Material.LODESTONE);
        item.setDisplayName("&a&lKingdoms");
        item.addLongLore(
                "Click to &a&ncreate&7, &d&nmanage&7, &7or &b&nview &7your current kingdom. If you are having a hard time making &a&nmoney &7or harvesting &e&nresources&7, " +
                        "&7try joining a kingdom! &d&nKingdoms &7allow you to protect you base, farm materials, go to war and much more.",
                "&7", 30);
        item.setOnClick(e -> {
            KingdomCreate menu = new KingdomCreate(owner, this);
            main.getClassManager().getMenuManager().openMenu(owner, menu);
        });
        return item;
    }


    @Override
    public void populateInventory(){
        super.populateInventory();
    }
}
