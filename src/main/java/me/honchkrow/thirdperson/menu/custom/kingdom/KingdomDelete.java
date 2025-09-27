package me.honchkrow.thirdperson.menu.custom.kingdom;

import me.honchkrow.thirdperson.kingdoms.Kingdom;
import me.honchkrow.thirdperson.menu.Menu;
import me.honchkrow.thirdperson.menu.MenuItem;
import me.honchkrow.thirdperson.utils.Utils;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class KingdomDelete extends Menu {
    private Kingdom kingdom;

    public KingdomDelete(Player owner, Menu parentMenu, Kingdom kingdom) {
        super(owner, 4, parentMenu, "Delete This Kingdom");
        this.kingdom = kingdom;
        addItems();
    }

    public void addItems(){
        addMenuItem(13, deleteKingdom());
        populateInventory();
    }


    public MenuItem deleteKingdom(){
        MenuItem item = new MenuItem(Material.TNT_MINECART);
        item.setDisplayName("&c&lCONFIRM DELETE KINGDOM");
        item.addSimpleLore("&8&o(Left Click)");
        item.setOnClick(e ->{
            main.getClassManager().getKingdomManager().deleteKingdom(kingdom.getKingdomID());
            owner.sendMessage(Utils.tcc("&cSuccessfully deleted kingdom!"));
            owner.closeInventory();
        });
        return item;
    }



}
