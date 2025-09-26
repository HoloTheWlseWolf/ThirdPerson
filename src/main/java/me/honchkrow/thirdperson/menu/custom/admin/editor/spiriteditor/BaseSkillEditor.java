package me.honchkrow.thirdperson.menu.custom.admin.editor.spiriteditor;

import it.unimi.dsi.fastutil.Pair;
import me.honchkrow.thirdperson.Monsters.SkillType;
import me.honchkrow.thirdperson.Monsters.SpiritSpecies;
import me.honchkrow.thirdperson.Monsters.StatType;
import me.honchkrow.thirdperson.menu.Menu;
import me.honchkrow.thirdperson.menu.MenuItem;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryCloseEvent;

public class BaseSkillEditor extends Menu {

    private SpiritSpecies species;

    public BaseSkillEditor(Player owner, Menu parentMenu, SpiritSpecies species) {
        super(owner, 6, parentMenu);
        this.species = species;
        addItems();
    }

    @Override
    public void addItems() {
        int slot = 0;
        for (SkillType type : SkillType.values()){
            addMenuItem(slot, skillItem(type));
            slot++;
        }
        populateInventory();
    }


    public MenuItem skillItem(SkillType type) {
        MenuItem item = new MenuItem(Material.BOOK);
        Pair<Integer, Integer> range = species.getSkillRange(type);
        if (range == null){
            range = Pair.of(0, 0);
        }
        item.setDisplayName("&a&l" + type.toString());
        item.addSimpleLore("&7Current Minimum: &c" + range.first());
        item.addSimpleLore("&7Current Maximum: &a" + range.second());
        item.addSimpleLore("&8Left Click: Increase");
        item.addSimpleLore("&8Right Click: Decrease");
        item.addSimpleLore("&8Shift: Edit Maximum");
        Pair<Integer, Integer> finalRange = range;
        item.setOnClick(e -> {
            ClickType action = e.getClick();
            int currentMin = finalRange.first();
            int currentMax = finalRange.second();
            if (action.equals(ClickType.LEFT)) {
                currentMin++;
            } else if (action.equals(ClickType.RIGHT) && currentMin > 0) {
                currentMin--;
            } else if (action.equals(ClickType.SHIFT_LEFT)) {
                currentMax++;
            } else if (action.equals(ClickType.SHIFT_RIGHT) && currentMax > 0) {
                currentMax--;
            }
            species.setSkillRange(type, Pair.of(currentMin, currentMax));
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
