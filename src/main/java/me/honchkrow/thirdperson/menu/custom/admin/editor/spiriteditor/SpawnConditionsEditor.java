package me.honchkrow.thirdperson.menu.custom.admin.editor.spiriteditor;

import me.honchkrow.thirdperson.Monsters.SpawnCondition;
import me.honchkrow.thirdperson.Monsters.SpiritSpecies;
import me.honchkrow.thirdperson.menu.Menu;
import me.honchkrow.thirdperson.menu.MenuItem;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class SpawnConditionsEditor extends Menu {

    private SpiritSpecies species;

    public SpawnConditionsEditor(Player owner, Menu parentMenu, SpiritSpecies species) {
        super(owner, 6, parentMenu, 99999, "Edit Spawn Conditions");
        this.species = species;
        addItems();
    }

    @Override
    public void addItems(){
        clearItems(true);
        int slot = 0;
        for (SpawnCondition condition : SpawnCondition.values()){
            addMenuItem(slot, spawnConditionItem(condition));
            slot++;
        }
        populateInventory();
    }

    public MenuItem spawnConditionItem(SpawnCondition condition){
        MenuItem item = new MenuItem(Material.SPAWNER);
        item.setDisplayName("&a&l" + condition.name());
        if (species.getSpawnConditions().contains(condition)){
            item.addSimpleLore("&a&lEnabled");
        } else {
            item.addSimpleLore("&c&lDisabled");
        }
        item.setOnClick(e ->{
           if (species.getSpawnConditions().contains(condition)){
               species.getSpawnConditions().remove(condition);
           } else {
               species.getSpawnConditions().add(condition);
           }
           addItems();
        });
        return item;
    }

}
