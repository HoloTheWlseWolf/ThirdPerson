package me.honchkrow.thirdperson.menu.custom.admin.editor.spiriteditor;

import it.unimi.dsi.fastutil.Pair;
import me.honchkrow.thirdperson.Monsters.SpiritSpecies;
import me.honchkrow.thirdperson.menu.Menu;
import me.honchkrow.thirdperson.menu.MenuItem;
import me.honchkrow.thirdperson.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MobTypeEditor extends Menu {

    private SpiritSpecies species;

    public MobTypeEditor(Player owner, Menu parentMenu, SpiritSpecies species) {
        super(owner, 6, parentMenu, 99999);
        this.species = species;
        addItems();
    }

    @Override
    public void addItems(){
        clearItems(true);
        List<EntityType> livingEntities = new ArrayList<>();
        List<EntityType> exceptions = Arrays.asList(EntityType.ARMOR_STAND, EntityType.GIANT, EntityType.PLAYER);
        for (EntityType type : EntityType.values()) {
            if (type.isAlive() && !exceptions.contains(type)){
                livingEntities.add(type);
            }
        }
        int index = getCurrentPage() * 45;
        int slot = 0;
        for (int i = 0; i < 45; i++){
            if (index < livingEntities.size()) {
                EntityType type = livingEntities.get(index);
                addMenuItem(slot, mobType(type));

                index++;
                slot++;
            } else {
                break;
            }
        }
        populateInventory();
    }

    public MenuItem mobType(EntityType type){
        MenuItem item = new MenuItem(getMaterialForEntityType(type));
        item.setDisplayName("&a&l" + type.name());
        item.setOnClick(e ->{
            species.setEntityType(type);
           main.getClassManager().getMenuManager().openMenu(owner,getParentMenu());
           getParentMenu().addItems();
        });
        return item;
    }

    public Material getMaterialForEntityType(EntityType type){
        if (type == EntityType.ILLUSIONER){
            return Material.WANDERING_TRADER_SPAWN_EGG;
        }
        try {
            return Material.valueOf(type.name() + "_SPAWN_EGG");
        }catch (IllegalArgumentException e){
            Bukkit.getConsoleSender().sendMessage(Utils.tcc("&cInvalid mob spawn egg type " + type.name() + "_SPAWN_EGG. You may need to add a manual exception for this entity."));
            return null;
        }
    }

}
