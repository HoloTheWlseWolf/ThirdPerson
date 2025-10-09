package me.honchkrow.thirdperson.items;

import me.honchkrow.thirdperson.ThirdPerson;
import org.bukkit.NamespacedKey;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;
import java.util.Map;

public class ItemManager {

    private final ThirdPerson main = ThirdPerson.getInstance();

    public static Map<Class<?>, PersistentDataType<?, ?>> persistentDataTypeMap = new HashMap<>();

    public static Map<ItemModifier, NamespacedKey> modifierNamespacedKeyMap = new HashMap<>();

    public static final NamespacedKey customItem = new NamespacedKey(ThirdPerson.getInstance(), "CUSTOM-ITEM-ID");

    public ItemManager(){
        persistentDataTypeMap.put(Double.class, PersistentDataType.DOUBLE);
        persistentDataTypeMap.put(double.class, PersistentDataType.DOUBLE);
        persistentDataTypeMap.put(int.class, PersistentDataType.INTEGER);
        persistentDataTypeMap.put(float.class, PersistentDataType.FLOAT);
        persistentDataTypeMap.put(String.class, PersistentDataType.STRING);
        persistentDataTypeMap.put(Boolean.class, PersistentDataType.BOOLEAN);

        for (ItemModifier modifier : ItemModifier.values()){
            NamespacedKey key  = new NamespacedKey(main, modifier.name());
            modifierNamespacedKeyMap.put(modifier, key);
        }

    }





}
