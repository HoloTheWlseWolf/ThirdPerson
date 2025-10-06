package me.honchkrow.thirdperson.items.food;

import org.bukkit.Material;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public class Carrot extends ConsumableItem{
    public Carrot() {
        super(Material.CARROT, "&6Carrot");
        nutritionMap.put(Nutrition.FIBER, 3);
        nutritionMap.put(Nutrition.SODIUM, 1);
        nutritionMap.put(Nutrition.IRON, 1);
        calories = 10;
    }

    @Override
    public void consume(PlayerInteractEvent e) {

    }

}
