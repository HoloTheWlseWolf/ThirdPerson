package me.honchkrow.thirdperson.menu.custom.kingdom;

import me.honchkrow.thirdperson.menu.Menu;
import me.honchkrow.thirdperson.menu.MenuItem;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class KingdomCreate extends Menu {
    public KingdomCreate(Player owner, Menu parent) {
        super(owner,3, parent);
        setupInventory();
    }

    public void setupInventory(){
        addMenuItem(13, createKingdomItem());
        populateInventory();
    }

    public MenuItem createKingdomItem(){
        MenuItem item = new MenuItem(Material.CAMPFIRE);
        item.setDisplayName("&a&lCreate New Kingdom");
        item.addSimpleLore("&7Creation cost for current location:");
        item.addSimpleLore(" &8| &7Forest Soul Affinity: &e&n1000 &mAF");
        item.setOnClick(e -> {
            main.getClassManager().getKingdomManager().createKingdom("test", owner);
        });
        return item;
    }
}
