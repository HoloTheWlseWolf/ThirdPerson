package me.honchkrow.thirdperson.menu.custom.admin.editor.spiriteditor;

import me.honchkrow.thirdperson.monsters.Rarity;
import me.honchkrow.thirdperson.monsters.Spirit;
import me.honchkrow.thirdperson.monsters.SpiritSpecies;
import me.honchkrow.thirdperson.menu.Menu;
import me.honchkrow.thirdperson.menu.MenuItem;
import me.honchkrow.thirdperson.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryCloseEvent;

import java.util.Arrays;
import java.util.List;

public class SpeciesEditorMenu extends Menu {

    private final SpiritSpecies species;

    public SpeciesEditorMenu(Player owner, Menu parentMenu, SpiritSpecies species) {
        super(owner, 6, parentMenu, species.getName());
        this.species = species;
        addItems();
    }
    @Override
    public void addItems(){
        addMenuItem(0, editBaseStats());
        addMenuItem(1, editBaseSkills());
        addMenuItem(2, editDrops());
        addMenuItem(3, editMobType());
        addMenuItem(4, editSize());
        addMenuItem(5, editName());
        addMenuItem(6, editSpawnConditions());
        addMenuItem(7, editElements());
        addMenuItem(8, editBehaviors());
        addMenuItem(9, editRarity());
        addMenuItem(31, spawnEntity());
        populateInventory();
    }

    public MenuItem editBaseStats(){
        MenuItem item = new MenuItem(Material.IRON_SWORD);
        item.setDisplayName("&a&lEdit Base Stats");
        item.setOnClick(e -> {
            BaseStatEditor menu = new BaseStatEditor(owner, this, species);
            main.getClassManager().getMenuManager().openMenu(owner, menu);
        });
        return item;
    }
    public MenuItem editBaseSkills(){
        MenuItem item = new MenuItem(Material.BOOK);
        item.setDisplayName("&a&lEdit Skills");
        item.setOnClick(e -> {
            BaseSkillEditor menu = new BaseSkillEditor(owner, this, species);
            main.getClassManager().getMenuManager().openMenu(owner, menu);
        });
        return item;
    }
    public MenuItem editDrops(){
        MenuItem item = new MenuItem(Material.CHEST);
        item.setDisplayName("&a&lEdit Drops");
        item.setOnClick(e -> {
            DropsEditSelectorMenu menu = new DropsEditSelectorMenu(owner, this, species);
            main.getClassManager().getMenuManager().openMenu(owner, menu);
        });
        return item;
    }
    public MenuItem editMobType(){
        MenuItem item = new MenuItem(getMaterialForEntityType(species.getEntityType()));
        item.setDisplayName("&a&lEdit Mob Type");
        item.setOnClick(e -> {
            MobTypeEditor menu = new MobTypeEditor(owner, this, species);
            main.getClassManager().getMenuManager().openMenu(owner, menu);
        });
        return item;
    }
    public MenuItem editSize(){
        MenuItem item = new MenuItem(Material.HEAVY_CORE);
        item.setDisplayName("&a&lEdit Size");
        item.addSimpleLore("&7Current Size: &f" + species.getSize());
        item.addSimpleLore("&7Left click: &a+0.1");
        item.addSimpleLore("&7Right Click: &c-0.1");
        item.setOnClick(e -> {
           if (e.getAction().equals(InventoryAction.PICKUP_ALL)){
               species.setSize(species.getSize() + .1F);
           } else if (e.getAction().equals(InventoryAction.PICKUP_HALF)){
               species.setSize(species.getSize() - .1F);
           }
            addItems();
        });
        return item;
    }
    public MenuItem editName(){
        MenuItem item = new MenuItem(Material.NAME_TAG);
        item.setDisplayName("&a&lEdit Name");
        item.setOnClick(e ->{
           main.getClassManager().getMenuManager().sendTextInputRequest(owner, new EditSpiritNameMenu(this, owner, species), "Edit Name");
        });
        return item;
    }
    public MenuItem editSpawnConditions(){
        MenuItem item = new MenuItem(Material.SPAWNER);
        item.setDisplayName("&a&lEdit Spawn Conditions");
        item.setOnClick(e -> {
            SpawnConditionsEditor menu = new SpawnConditionsEditor(owner, this, species);
            main.getClassManager().getMenuManager().openMenu(owner, menu);
        });
        return item;
    }
    public MenuItem editElements(){
        MenuItem item = new MenuItem(Material.BLAZE_POWDER);
        item.setDisplayName("&a&lEdit Elements");
        item.setOnClick(e -> {
            ElementsEditor menu = new ElementsEditor(owner, this, species);
            main.getClassManager().getMenuManager().openMenu(owner, menu);
        });
        return item;
    }
    public MenuItem editBehaviors(){
        MenuItem item = new MenuItem(Material.NETHER_STAR);
        item.setDisplayName("&a&lEdit Behaviors");
        item.setOnClick(e -> {
            BehaviorsEditor menu = new BehaviorsEditor(owner, this, species);
            main.getClassManager().getMenuManager().openMenu(owner, menu);
        });
        return item;
    }
    public MenuItem editRarity(){
        MenuItem item = new MenuItem(Material.DIAMOND);
        item.setDisplayName("&a&lEdit Rarity");
        item.addSimpleLore("&7Current rarity: &f" + species.getRarity().toString());
        item.addSimpleLore("&7Left Click To Increase");
        item.addSimpleLore("&7Right Click To Decrease");
        List<Rarity> rarities = Arrays.stream(Rarity.values()).toList();
        item.setOnClick(e -> {
            int currentIndex = rarities.indexOf(species.getRarity());
            int max = rarities.size();
            if (e.getAction().equals(InventoryAction.PICKUP_ALL)){
                if (currentIndex < max) {
                    currentIndex++;
                }
            } else if (e.getAction().equals(InventoryAction.PICKUP_HALF)){
                if (currentIndex > 0) {
                    currentIndex--;
                }
            }
            species.setRarity(rarities.get(currentIndex));
            addItems();
        });
        return item;
    }

    public MenuItem spawnEntity(){
        MenuItem item = new MenuItem(getMaterialForEntityType(species.getEntityType()));
        item.setDisplayName("&aSpawn Entity");
        item.setOnClick(e ->{
            Spirit spirit = main.getClassManager().getSpiritManager().createFreshSpiritData(species, 50);
            main.getClassManager().getSpiritManager().spawnSpirit(spirit, owner.getLocation());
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

    @Override
    public void onClose(InventoryCloseEvent e){
        main.getClassManager().getSpiritManager().saveSpiritSpecies(species);
    }


}
