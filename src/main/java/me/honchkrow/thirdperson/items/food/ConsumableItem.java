package me.honchkrow.thirdperson.items.food;

import me.honchkrow.thirdperson.items.ItemModifier;
import me.honchkrow.thirdperson.items.KingdomsItem;
import me.honchkrow.thirdperson.items.KingdomsItemType;
import me.honchkrow.thirdperson.player.KingdomPlayer;
import me.honchkrow.thirdperson.utils.Utils;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

public abstract class ConsumableItem extends KingdomsItem {


    protected int calories = 0;
    protected FoodType type = FoodType.VEGETABLE;


    public ConsumableItem(Material material, String name, KingdomsItemType type) {
        super(material, name, type);
    }

    public abstract void consume(PlayerInteractEvent e);


    @Override
    public void setLore() {
        super.setLore();
        lore.add("&7&m   &7 " + Utils.formatEnumName(type.name()) + " &7&m   ");
        lore.add("");
        lore.add("&a&lNUTRITION");
        for (ItemModifier modifier : modifiers.keySet()){
            lore.add("&a | &7" + Utils.formatEnumName(modifier.name()) + ": &6+" + Utils.formatEnumName(modifiers.get(modifier).toString()));
        }
        lore.add("");
        lore.add("&8&oConsumable");
    }

    @Override
    public void onInteract(PlayerInteractEvent e) {
        Player p = e.getPlayer();
        p.getInventory().getItemInMainHand().setAmount(p.getInventory().getItemInMainHand().getAmount() - 1);
        KingdomPlayer kingdomPlayer = main.getClassManager().getPlayerManager().getCustomPlayer(p);
        for (ItemModifier modifier : modifiers.keySet()){
            //TODO add nutrition bonuses etc.
        }
        consume(e);
    }

}
