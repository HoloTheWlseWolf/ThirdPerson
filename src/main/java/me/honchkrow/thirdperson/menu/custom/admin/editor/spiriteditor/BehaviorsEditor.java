package me.honchkrow.thirdperson.menu.custom.admin.editor.spiriteditor;

import me.honchkrow.thirdperson.Monsters.Element;
import me.honchkrow.thirdperson.Monsters.SpiritBehavior;
import me.honchkrow.thirdperson.Monsters.SpiritSpecies;
import me.honchkrow.thirdperson.menu.Menu;
import me.honchkrow.thirdperson.menu.MenuItem;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class BehaviorsEditor extends Menu {

    private SpiritSpecies species;

    public BehaviorsEditor(Player owner, Menu parentMenu, SpiritSpecies species) {
        super(owner, 6, parentMenu, 99999);
        this.species = species;
        addItems();
    }

    @Override
    public void addItems(){
        clearItems(true);
        int slot = 0;
        for (SpiritBehavior behavior : SpiritBehavior.values()){
            addMenuItem(slot, behaviorItem(behavior));
            slot++;
        }
        populateInventory();
    }

    public MenuItem behaviorItem(SpiritBehavior behavior){
        MenuItem item = new MenuItem(Material.NETHER_STAR);
        item.setDisplayName("&a&l" + behavior.name());
        if (species.getBehaviors().contains(behavior)){
            item.addSimpleLore("&a&lEnabled");
        } else {
            item.addSimpleLore("&c&lDisabled");
        }
        item.setOnClick(e ->{
            if (species.getBehaviors().contains(behavior)){
                species.getBehaviors().remove(behavior);
            } else {
                species.getBehaviors().add(behavior);
            }
            addItems();
        });
        return item;
    }
}
