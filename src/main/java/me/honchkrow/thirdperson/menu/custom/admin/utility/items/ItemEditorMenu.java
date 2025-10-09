package me.honchkrow.thirdperson.menu.custom.admin.utility.items;

import me.honchkrow.thirdperson.items.ItemModifier;
import me.honchkrow.thirdperson.items.KingdomsItem;
import me.honchkrow.thirdperson.items.KingdomsItemType;
import me.honchkrow.thirdperson.menu.Menu;
import me.honchkrow.thirdperson.menu.MenuItem;
import me.honchkrow.thirdperson.utils.Utils;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

public class ItemEditorMenu extends Menu {

    private final KingdomsItem item;

    private int amount = 1;


    public ItemEditorMenu(Player owner, KingdomsItemType type) {
        super(owner, 6, "Item Options");
        this.item = type.getItem();
        addItems();
    }


    @Override
    public void addItems() {
        int slot = 0;
        for (ItemModifier modifier : item.getModifiers()){
            Object currentValue = item.getModifierValue(modifier);
            addMenuItem(slot, modifierItem(modifier, currentValue));
            slot++;
        }
        addMenuItem(49, amountItem());
        addMenuItem(50, getItemItem());
        populateInventory();
    }


    private MenuItem modifierItem(ItemModifier modifier, Object currentValue){
        MenuItem item = new MenuItem(Material.BOOK);
        item.setDisplayName("&aSet " + modifier.name());
        item.addSimpleLore("&7Current Value: &f" + currentValue.toString());
        item.setOnClick(e -> onModifierClick(e, modifier, currentValue));
        return item;
    }

    private void onModifierClick(InventoryClickEvent e, ItemModifier modifier, Object currentValue){
        if (modifier.getRequiredType().isEnum()){
            //If enum lets open the enum editor menu
            EnumSelectorMenu menu = new EnumSelectorMenu(owner, item, modifier, (Class<? extends Enum<?>>) currentValue, this);
            main.getClassManager().getMenuManager().openMenu(owner, menu);
        } else if (modifier.getRequiredType().equals(Double.class)) {
            double currentAmount = (double) currentValue;
            switch (e.getClick()){
                case LEFT -> currentAmount = currentAmount + .1;
                case SHIFT_LEFT -> currentAmount = currentAmount + 1;
                case RIGHT -> currentAmount = currentAmount - .1;
                case SHIFT_RIGHT ->  currentAmount = currentAmount - 1;
            }
            item.setModifier(modifier, Utils.round(currentAmount, 2));
            addItems();
        } else if (modifier.getRequiredType().equals(Integer.class)) {
            double currentAmount = (int) currentValue;
            switch (e.getClick()){
                case LEFT -> currentAmount = currentAmount + 1;
                case SHIFT_LEFT -> currentAmount = currentAmount + 10;
                case RIGHT -> currentAmount = currentAmount - 1;
                case SHIFT_RIGHT ->  currentAmount = currentAmount - 10;
            }
            item.setModifier(modifier, currentAmount);
            addItems();
        }
    }


    private MenuItem amountItem(){
        MenuItem item = new MenuItem(Material.CHEST);
        item.setDisplayName("&aSet Amount");
        item.addSimpleLore("&7Current Amount: &f" + amount);
        item.setOnClick(e -> {
            switch (e.getClick()){
                case LEFT -> amount = amount + 1;
                case SHIFT_LEFT -> amount = amount + 10;
                case RIGHT -> amount = amount - 1;
                case SHIFT_RIGHT ->  amount = amount - 10;
            }
            addItems();
        });
        return item;
    }
    private MenuItem getItemItem(){
        MenuItem item = new MenuItem(Material.EMERALD);
        item.setDisplayName("&aGet Item");
        item.setOnClick(e -> {
            ItemStack itemStack = this.item.getItem();
            itemStack.setAmount(amount);
            owner.getInventory().addItem(itemStack);
            owner.closeInventory();
        });
        return item;
    }




}
