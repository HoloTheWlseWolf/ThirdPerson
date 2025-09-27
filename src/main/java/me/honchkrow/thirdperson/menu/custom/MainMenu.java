package me.honchkrow.thirdperson.menu.custom;

import me.honchkrow.thirdperson.kingdoms.KingdomMember;
import me.honchkrow.thirdperson.menu.Menu;
import me.honchkrow.thirdperson.menu.MenuItem;
import me.honchkrow.thirdperson.menu.custom.kingdom.KingdomCreate;
import me.honchkrow.thirdperson.menu.custom.kingdom.KingdomManage;
import me.honchkrow.thirdperson.player.KingdomPlayer;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class MainMenu extends Menu {

    public MainMenu(Player owner) {
        super(owner, 6, "Guide");
        setupMenu();
    }

    public void setupMenu() {
        addMenuItem(0, kingdomManager());
        populateInventory();
    }

    public MenuItem kingdomManager() {
        MenuItem item = new MenuItem(Material.LODESTONE);
        item.setDisplayName("&a&lKingdoms");
        item.addLongLore(
                "Click to &a&ncreate&7, &d&nmanage&7, &7or &b&nview &7your current kingdom. If you are having a hard time making &a&nmoney &7or harvesting &e&nresources&7, " +
                        "&7try joining a kingdom! &d&nKingdoms &7allow you to protect you base, farm materials, go to war and much more.",
                "&7", 30);
        item.setOnClick(e -> {
            KingdomPlayer kingdomPlayer = main.getClassManager().getPlayerManager().getCustomPlayer(owner);
            if (kingdomPlayer.getKingdomID() != null) {
                KingdomManage menu = new KingdomManage(owner, this, kingdomPlayer.getKingdom());
                main.getClassManager().getMenuManager().openMenu(owner, menu);
            } else {
                //If they arent in a kingdom lets bring them to the kingdom create menu
                //TODO: Add a kingdom join option as well where you can search for kingdoms to join
                KingdomCreate menu = new KingdomCreate(owner, this);
                main.getClassManager().getMenuManager().openMenu(owner, menu);
            }
        });
        return item;
    }


    @Override
    public void populateInventory() {
        super.populateInventory();
    }
}
