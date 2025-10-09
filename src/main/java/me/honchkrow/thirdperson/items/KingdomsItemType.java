package me.honchkrow.thirdperson.items;

import me.honchkrow.thirdperson.items.food.Carrot;

import java.lang.reflect.Constructor;
import java.util.Arrays;

public enum KingdomsItemType {

    CARROT(Carrot.class);

    private Class<? extends KingdomsItem> clazz;

    KingdomsItemType(Class<? extends KingdomsItem> clazz){
        this.clazz = clazz;
    }

    public KingdomsItem getItem(Object... parameters){
        try {
            // Find constructor that matches the parameter types
            Class<?>[] paramTypes = new Class<?>[parameters.length];
            for (int i = 0; i < parameters.length; i++) {
                paramTypes[i] = parameters[i].getClass();

                // Handle primitives (int, double, etc.)
                if (parameters[i] instanceof Integer) paramTypes[i] = int.class;
                else if (parameters[i] instanceof Double) paramTypes[i] = double.class;
                else if (parameters[i] instanceof Boolean) paramTypes[i] = boolean.class;
                else if (parameters[i] instanceof Long) paramTypes[i] = long.class;
                // Add more if needed
            }

            Constructor<? extends KingdomsItem> constructor = clazz.getDeclaredConstructor(paramTypes);
            constructor.setAccessible(true); // Allow private constructors
            return constructor.newInstance(parameters);

        } catch (NoSuchMethodException e) {
            // No matching constructor found
            throw new RuntimeException("No constructor found for " + clazz.getName() +
                    " with parameters: " + Arrays.toString(parameters), e);
        } catch (Exception e) {
            // Other reflection errors
            throw new RuntimeException("Failed to instantiate " + clazz.getName(), e);
        }
    }
}
