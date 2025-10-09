package me.honchkrow.thirdperson.menu.custom.admin.utility.items;

import me.honchkrow.thirdperson.items.ItemModifier;
import me.honchkrow.thirdperson.items.KingdomsItem;
import me.honchkrow.thirdperson.items.KingdomsItemType;
import me.honchkrow.thirdperson.menu.Menu;
import me.honchkrow.thirdperson.menu.MenuItem;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class EnumSelectorMenu extends Menu {

    private Class<? extends Enum<?>> enumClass;
    private KingdomsItem item;
    private ItemModifier modifier;
    public EnumSelectorMenu(Player owner, KingdomsItem item, ItemModifier modifier, Class<? extends Enum<?>> enumClass, Menu parentMenu) {
        super(owner, 6, parentMenu, "Select Enum Value");
        this.enumClass = enumClass;
        this.item = item;
        this.modifier = modifier;
        addItems();
    }

    @Override
    public void addItems() {
        clearItems(true);
        int startIndex = getCurrentPage() * 45;
        int slot = 0;
        Enum<?>[] types = enumClass.getEnumConstants();
        for (int i = 0; i < 45; i++){
            if (startIndex < types.length) {
                addMenuItem(slot, enumItem(types[i]));
                slot++;
                startIndex++;
            }
        }
        populateInventory();
    }

    public MenuItem enumItem(Enum<?> value){
        MenuItem item = new MenuItem(Material.PAPER);
        item.setDisplayName("&a" + value.name());
        item.setOnClick(e -> {
            this.item.setModifier(modifier, value);
            main.getClassManager().getMenuManager().openMenu(owner, getParentMenu());
            getParentMenu().addItems();
        });
        return item;
    }
}
