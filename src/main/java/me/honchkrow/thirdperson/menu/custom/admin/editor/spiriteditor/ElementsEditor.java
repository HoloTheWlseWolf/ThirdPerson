package me.honchkrow.thirdperson.menu.custom.admin.editor.spiriteditor;

import me.honchkrow.thirdperson.Monsters.Element;
import me.honchkrow.thirdperson.Monsters.SpawnCondition;
import me.honchkrow.thirdperson.Monsters.SpiritSpecies;
import me.honchkrow.thirdperson.menu.Menu;
import me.honchkrow.thirdperson.menu.MenuItem;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class ElementsEditor extends Menu {

    private SpiritSpecies species;

    public ElementsEditor(Player owner, Menu parentMenu, SpiritSpecies species) {
        super(owner, 6, parentMenu, 99999);
        this.species = species;
        addItems();
    }

    @Override
    public void addItems(){
        clearItems(true);
        int slot = 0;
        for (Element element : Element.values()){
            addMenuItem(slot, elementItem(element));
            slot++;
        }
        populateInventory();
    }

    public MenuItem elementItem(Element element){
        MenuItem item = new MenuItem(Material.BLAZE_POWDER);
        item.setDisplayName("&a&l" + element.name());
        if (species.getElements().contains(element)){
            item.addSimpleLore("&a&lEnabled");
        } else {
            item.addSimpleLore("&c&lDisabled");
        }
        item.setOnClick(e ->{
            if (species.getElements().contains(element)){
                species.getElements().remove(element);
            } else {
                species.getElements().add(element);
            }
            addItems();
        });
        return item;
    }
}
