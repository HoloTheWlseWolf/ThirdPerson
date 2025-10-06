package me.honchkrow.thirdperson.items.food;

import me.honchkrow.thirdperson.items.KingdomsItem;
import me.honchkrow.thirdperson.player.KingdomPlayer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

public abstract class ConsumableItem extends KingdomsItem {

    protected final Map<Nutrition, Integer> nutritionMap = new HashMap<>();

    protected int calories = 0;


    public ConsumableItem(Material material, String name) {
        super(material, name);
    }

    public abstract void consume(PlayerInteractEvent e);

    @Override
    public void onInteract(PlayerInteractEvent e) {
        Player p = e.getPlayer();
        p.getInventory().getItemInMainHand().setAmount(p.getInventory().getItemInMainHand().getAmount() - 1);
        KingdomPlayer kingdomPlayer = main.getClassManager().getPlayerManager().getCustomPlayer(p);
        for (Nutrition nutrition : nutritionMap.keySet()){
            kingdomPlayer.addNutrition(nutrition, nutritionMap.get(nutrition));
        }
        consume(e);
    }

}
