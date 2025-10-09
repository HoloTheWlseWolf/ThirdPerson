package me.honchkrow.thirdperson.items.food;

import me.honchkrow.thirdperson.items.ItemModifier;
import me.honchkrow.thirdperson.items.KingdomsItemType;
import me.honchkrow.thirdperson.utils.Utils;
import org.bukkit.Material;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public class Carrot extends ConsumableItem{

    private final double FIBER = 3D;
    private final double SODIUM = 1D;
    private final double SUGAR = 1D;

    public Carrot() {
        super(Material.CARROT, "&6Carrot", KingdomsItemType.CARROT);
        calories = 10;
        name = "&6Carrot";
        modifiers.put(ItemModifier.FIBER, FIBER);
        modifiers.put(ItemModifier.SODIUM, SODIUM);
        modifiers.put(ItemModifier.SUGAR, SUGAR);
        setLore();
    }

    @Override
    public void consume(PlayerInteractEvent e) {

    }

}
