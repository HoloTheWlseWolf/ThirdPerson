package me.honchkrow.thirdperson.menu.custom.admin.utility.items;

import me.honchkrow.thirdperson.items.KingdomsItemType;
import me.honchkrow.thirdperson.menu.Menu;
import me.honchkrow.thirdperson.menu.MenuItem;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

public class AllItemsMenu extends Menu {
    public AllItemsMenu(Player owner, Menu parentMenu) {
        super(owner, 6, parentMenu, "Item Selector");
        addItems();
    }

    @Override
    public void addItems() {
        clearItems(true);
        int startIndex = getCurrentPage() * 45;
        int slot = 0;
        KingdomsItemType[] types = KingdomsItemType.values();
        for (int i = 0; i < 45; i++){
            if (startIndex < types.length) {
                addMenuItem(slot, itemItem(types[i]));
                slot++;
                startIndex++;
            }
        }
        populateInventory();
    }


    private MenuItem itemItem(KingdomsItemType type){
        MenuItem item = new MenuItem(type.getItem().getItem().getType());
        item.setDisplayName("&a" + type.name());
        item.setOnClick(e -> {
           ItemEditorMenu menu = new ItemEditorMenu(owner, type);
           main.getClassManager().getMenuManager().openMenu(owner, menu);
        });
        return item;
    }

}
