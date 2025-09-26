package me.honchkrow.thirdperson.Monsters;

import it.unimi.dsi.fastutil.Pair;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.checkerframework.checker.units.qual.A;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class SpiritSpecies {

    private final Map<StatType, Pair<Integer, Integer>> baseStats = new HashMap<>();
    private final Map<SkillType, Pair<Integer, Integer>> baseSkills = new HashMap<>();
    @Getter
    @Setter
    private EntityType entityType;

    @Getter
    @Setter
    private String id;
    @Getter
    @Setter
    private float size;
    @Getter
    @Setter
    private String name;
    @Getter
    @Setter
    private Rarity rarity;
    @Getter
    private final List<Element> elements = new ArrayList<>();
    @Getter
    private final List<SpawnCondition> spawnConditions = new ArrayList<>();
    @Getter
    private final List<SpiritBehavior> behaviors = new ArrayList<>();

    private final Map<Rarity, List<ItemStack>> drops = new HashMap<>();


    public SpiritSpecies(EntityType entityType, float size, String displayName, Rarity rarity){
        this.entityType = entityType;
        this.size = size;
        this.name = displayName;
        this.rarity = rarity;
        for (Rarity type : Rarity.values()){
            drops.put(type, new ArrayList<>());
        }
    }


    public void setBaseStat(StatType type, int lower, int upper){
        baseStats.put(type, Pair.of(lower, upper));
    }

    public void setBaseSkill(SkillType type, int lower, int upper){
        baseSkills.put(type, Pair.of(lower, upper));
    }

    public Pair<Integer, Integer> getStatRange(StatType type){
        return baseStats.get(type);
    }
    public Pair<Integer, Integer> getSkillRange(SkillType type){
        return baseSkills.get(type);
    }

    public int getRandomBaseStateValue(StatType type){
        int lowBound = baseStats.get(type).first();
        int highBound = baseStats.get(type).second();
        return ThreadLocalRandom.current().nextInt(lowBound, highBound);
    }

    public int getRandomBaseSkillValue(SkillType type){
        int lowBound = baseSkills.get(type).first();
        int highBound = baseSkills.get(type).second();
        return ThreadLocalRandom.current().nextInt(lowBound, highBound);
    }

    public void setStatRange(StatType type, Pair<Integer, Integer> range){
        baseStats.put(type, range);
    }
    public void setSkillRange(SkillType type, Pair<Integer, Integer> range){
        if (range.first() == 0 && range.second() == 0){
            baseSkills.remove(type);
            return;
        }
        baseSkills.put(type, range);
    }

    public ItemStack getRandomDrop(Rarity rarity){
        List<ItemStack> possibleItems = drops.get(rarity);
        int selection = ThreadLocalRandom.current().nextInt(possibleItems.size());
        return possibleItems.get(selection);
    }
    public void addSpawnCondition(SpawnCondition condition){
        spawnConditions.add(condition);
    }
    public void addBehavior(SpiritBehavior behavior){
        behaviors.add(behavior);
    }

    public List<ItemStack> getDropsForRarity(Rarity rarity){
        return drops.get(rarity);
    }

    public void addDrop(Rarity rarity, ItemStack item){
        drops.get(rarity).add(item);
    }
    public void removeDrop(Rarity rarity, ItemStack item){
        drops.get(rarity).remove(item);
    }
    public void setDropsForRarity(Rarity rarity, List<ItemStack> items){
        drops.put(rarity, items);
    }



}
