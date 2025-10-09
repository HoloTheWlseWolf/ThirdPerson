package me.honchkrow.thirdperson.Monsters;

import it.unimi.dsi.fastutil.Pair;
import me.honchkrow.thirdperson.items.ItemModifier;
import me.honchkrow.thirdperson.items.KingdomsItem;
import me.honchkrow.thirdperson.items.KingdomsItemType;
import org.checkerframework.checker.units.qual.A;

import java.util.*;

public class SpiritDiet {


    private final Map<KingdomsItemType, List<Pair<ItemModifier, Object>>> dietMap = new HashMap<>();

    public SpiritDiet(){

    }


    public Set<KingdomsItemType> getFoodsInDiet(){
        return dietMap.keySet();
    }
    public List<Pair<ItemModifier, Object>> getRequirementsForFood(KingdomsItemType type){
        return dietMap.get(type);
    }

    public void addFood(KingdomsItemType type, Pair<ItemModifier, Object>... nutritionalConditions){
        dietMap.computeIfAbsent(type, k -> new ArrayList<>());
        for (Pair<ItemModifier, Object> pair : nutritionalConditions){
            dietMap.get(type).add(pair);
        }
    }

    public boolean isInDiet(KingdomsItemType type){
        return dietMap.containsKey(type);
    }
    public boolean meetsNutritionRequirements(KingdomsItem item){
        if (isInDiet(item.getItemType())){
            boolean meetsRequirements = true;
            for (Pair<ItemModifier, Object> condition : dietMap.get(item.getItemType())){
                Object value = condition.right();
                if (value instanceof Float || value instanceof Integer || value instanceof Double){
                    double conditionValue = (double) value;
                    if ((double) item.getModifierValue(condition.left()) < conditionValue){
                        meetsRequirements = false;
                        break;
                    }
                }
            }
            return meetsRequirements;
        } else {
            return false;
        }
    }


}
