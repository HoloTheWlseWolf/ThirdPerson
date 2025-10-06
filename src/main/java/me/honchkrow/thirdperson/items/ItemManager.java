package me.honchkrow.thirdperson.items;

import me.honchkrow.thirdperson.ThirdPerson;
import org.bukkit.NamespacedKey;

public class ItemManager {

    private final ThirdPerson main = ThirdPerson.getInstance();


    public static final NamespacedKey customItem = new NamespacedKey(ThirdPerson.getInstance(), "CUSTOM-ITEM-ID");

    public ItemManager(){

    }

}
