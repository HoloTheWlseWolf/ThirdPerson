package me.honchkrow.thirdperson.menu.custom.admin.editor.spiriteditor;

import me.honchkrow.thirdperson.monsters.SpiritSpecies;
import me.honchkrow.thirdperson.menu.Menu;
import me.honchkrow.thirdperson.menu.MenuItem;
import me.honchkrow.thirdperson.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import java.util.List;

public class SpeciesListMenu extends Menu {



    public SpeciesListMenu(Player owner, Menu parentMenu) {
        super(owner, 6, parentMenu, 9999,"Edit Species");
        addItems();
    }

    @Override
    public void addItems(){

            clearItems(true);
            List<SpiritSpecies> species = main.getClassManager().getSpiritManager().getSpiritSpeciesMap().values().stream().toList();
            int startIndex = getCurrentPage() * 45;
            int slot = 0;
            for (int i = 0; i < 45; i++){
                if (startIndex < species.size()) {
                    addMenuItem(slot, speciesItem(species.get(startIndex)));
                    slot++;
                    startIndex++;
                } else {
                    addMenuItem(slot, newSpecies());
                    break;
                }
            }

        populateInventory();
    }


    public MenuItem speciesItem(SpiritSpecies species){
        MenuItem item = new MenuItem(getMaterialForEntityType(species.getEntityType()));

        item.setDisplayName(species.getName());
        item.addSimpleLore("&7ID: " + species.getId());
        item.addSimpleLore("Left Click To Edit");
        item.setOnClick(e -> {
           SpeciesEditorMenu menu = new SpeciesEditorMenu(owner, this, species);
           main.getClassManager().getMenuManager().openMenu(owner, menu);
        });
        return item;
    }


    public MenuItem newSpecies(){
        MenuItem item = new MenuItem(Material.PAPER);
        item.setDisplayName("&a&lCreate New Species");
        item.setOnClick(e -> {
           main.getClassManager().getMenuManager().sendTextInputRequest(owner, new NewSpeciesSignMenu(this, owner), "&a&lSpecies Name?");
        });
        return item;
    }

    public Material getMaterialForEntityType(EntityType type){
        try {
            return Material.valueOf(type.name() + "_SPAWN_EGG");
        }catch (IllegalArgumentException e){
            Bukkit.getConsoleSender().sendMessage(Utils.tcc("&cInvalid mob spawn egg type " + type.name() + "_SPAWN_EGG. You may need to add a manual exception for this entity."));
            return null;
        }
    }
}
