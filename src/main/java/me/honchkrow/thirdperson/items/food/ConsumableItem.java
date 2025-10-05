package me.honchkrow.thirdperson.items.food;

import me.honchkrow.thirdperson.items.KingdomsItem;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;

public abstract class ConsumableItem extends KingdomsItem {


    public ConsumableItem(Material material, String name) {
        super(material, name);
    }

    public abstract void consume(PlayerInteractEvent e);

    @Override
    public void onInteract(PlayerInteractEvent e) {
        Player p = e.getPlayer();
        p.getInventory().getItemInMainHand().setAmount(p.getInventory().getItemInMainHand().getAmount() - 1);
        consume(e);
    }
}
