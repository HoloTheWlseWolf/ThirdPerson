package me.honchkrow.thirdperson.items;

import lombok.Getter;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

public enum ItemModifier {

    PROTEIN(Double.class),
    FIBER(Double.class),
    FAT(Double.class),
    SUGAR(Double.class),
    SODIUM(Double.class),
    CALCIUM(Double.class),
    IRON(Double.class);

    @Getter
    private final Class<?> requiredType;

    ItemModifier(Class<?> requiredType){
        this.requiredType = requiredType;
    }


    public PersistentDataType<?, ?> getPersistentDataType(){
        return ItemManager.persistentDataTypeMap.get(requiredType);
    }

    // Add this method
    @SuppressWarnings("unchecked")
    public <T, Z> void setValue(ItemStack item, NamespacedKey key, Object value) {
        PersistentDataType<T, Z> dataType = (PersistentDataType<T, Z>) getPersistentDataType();
        PersistentDataContainer container = item.getItemMeta().getPersistentDataContainer();
        container.set(key, dataType, (Z) value);
    }

    // Also useful for reading values back
    @SuppressWarnings("unchecked")
    public <T, Z> Z getValue(PersistentDataContainer container, NamespacedKey key) {
        PersistentDataType<T, Z> dataType = (PersistentDataType<T, Z>) getPersistentDataType();
        return container.get(key, dataType);
    }

}
