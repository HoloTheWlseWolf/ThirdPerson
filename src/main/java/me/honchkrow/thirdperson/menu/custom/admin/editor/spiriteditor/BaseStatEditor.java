package me.honchkrow.thirdperson.menu.custom.admin.editor.spiriteditor;

import it.unimi.dsi.fastutil.Pair;
import me.honchkrow.thirdperson.Monsters.SpiritSpecies;
import me.honchkrow.thirdperson.Monsters.StatType;
import me.honchkrow.thirdperson.menu.Menu;
import me.honchkrow.thirdperson.menu.MenuItem;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryCloseEvent;

public class BaseStatEditor extends Menu {

    private SpiritSpecies species;

    public BaseStatEditor(Player owner, Menu parentMenu, SpiritSpecies species) {
        super(owner, 6, parentMenu);
        this.species = species;
        addItems();
    }

    @Override
    public void addItems() {
        int slot = 0;
        for (StatType type : StatType.values()){
            addMenuItem(slot, statItem(type));
            slot++;
        }
        populateInventory();
    }


    public MenuItem statItem(StatType type) {
        MenuItem item = new MenuItem(Material.REDSTONE);
        item.setDisplayName("&a&l" + type.toString());
        item.addSimpleLore("&7Current Minimum: &c" + species.getStatRange(type).first());
        item.addSimpleLore("&7Current Maximum: &a" + species.getStatRange(type).second());
        item.addSimpleLore("&8Left Click: Increase");
        item.addSimpleLore("&8Right Click: Decrease");
        item.addSimpleLore("&8Shift: Edit Maximum");
        item.setOnClick(e -> {
            ClickType action = e.getClick();
            int currentMin = species.getStatRange(type).first();
            int currentMax = species.getStatRange(type).second();
            if (action.equals(ClickType.LEFT)) {
                currentMin++;
            } else if (action.equals(ClickType.RIGHT)) {
                currentMin--;
            } else if (action.equals(ClickType.SHIFT_LEFT)) {
                currentMax++;
            } else if (action.equals(ClickType.SHIFT_RIGHT)) {
                currentMax--;
            }
            species.setStatRange(type, Pair.of(currentMin, currentMax));
            addItems();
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
