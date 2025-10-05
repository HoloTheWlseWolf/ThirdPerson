package me.honchkrow.thirdperson.items.food;

import org.bukkit.Material;
import org.bukkit.event.player.PlayerInteractEvent;

public class Carrot extends ConsumableItem{
    public Carrot() {
        super(Material.CARROT, "&6Carrot");
    }

    @Override
    public void consume(PlayerInteractEvent e) {

    }
}
