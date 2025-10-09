package me.honchkrow.thirdperson.Monsters;

import lombok.Getter;
import lombok.Setter;
import me.honchkrow.thirdperson.ThirdPerson;
import me.honchkrow.thirdperson.menu.custom.monster.MonsterInventory;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

public class Spirit {


    private final ThirdPerson main = ThirdPerson.getInstance();
    @Getter
    private String spiritSpeciesID;
    @Getter
    private SpiritSpecies spiritSpecies;
    /**
     * This is the ID to correlate with the unique id stored in the database
     */
    @Getter
    private String spiritUUID;
    @Getter
    @Setter
    private String ownerUUID;

    @Getter
    @Setter
    private int currentHealth = 10;



    @Getter
    @Setter
    private SpiritBehavior behavior;


    @Getter
    @Setter
    private int level = 1;

    @Getter
    @Setter
    private double size  = 1;
    @Getter
    private MonsterInventory inventory = new MonsterInventory(this);

    @Getter
    @Setter
    private int exp = 0;

    @Getter
    @Setter
    private String name;

    @Getter
    @Setter
    private Mob bukkitEntity;

    @Getter
    boolean unconscious = false;


    @Getter
    private StatWrapper stats;



    public Spirit(SpiritSpecies spiritSpecies, String spiritID, StatWrapper stats){
        this.spiritSpecies = spiritSpecies;
        this.spiritSpeciesID = spiritSpecies.getId();
        this.stats = stats;
        size = spiritSpecies.getSize();
        this.spiritUUID = spiritID;
    }

    public void setUnconscious(boolean unconscious){
        bukkitEntity.setCustomNameVisible(false);
        if (unconscious) {
            bukkitEntity.customName(Component.text("Grumm"));
            bukkitEntity.getPathfinder().stopPathfinding();
        } else {
            bukkitEntity.customName(Component.text(""));
        }
        this.unconscious = unconscious;
    }




    public void markDirty(){
        main.getClassManager().getSpiritManager().getDirtyMonsters().add(spiritUUID);
    }

    public void loadInventory(ItemStack[] contents){
        inventory.loadContents(contents);
    }
    public void openInventory(Player player){
        main.getClassManager().getMenuManager().openMenu(player, inventory);
    }

    public void addTorpor(int amount){
        stats.addCurrentStat(StatType.FORTITUDE, amount);
        int currentAmount = stats.getCurrentStat(StatType.FORTITUDE);
        if (currentAmount >= stats.getMaxStat(StatType.FORTITUDE)) {
            setUnconscious(true);
        }
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Spirit)) return false;
        Spirit spirit = (Spirit) o;
        return spiritUUID.equals(spirit.spiritUUID);
    }

    @Override
    public int hashCode() {
        return spiritUUID.hashCode();
    }

}
