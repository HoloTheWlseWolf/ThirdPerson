package me.honchkrow.thirdperson.serialization;

import org.bukkit.inventory.ItemStack;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;
import org.yaml.snakeyaml.external.biz.base64Coder.Base64Coder;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;

public class Serializers {


    /**
     * Converts an ItemStack array to a Base64-encoded string for MySQL storage
     * Uses Paper's modern serialization API (1.21+)
     * @param items The ItemStack array to serialize
     * @return Base64-encoded string, or null if serialization fails
     */
    public static String serializeItems(ItemStack[] items) {
        try {
            // Serialize each ItemStack to bytes
            byte[][] serializedItems = new byte[items.length][];

            for (int i = 0; i < items.length; i++) {
                if (items[i] != null) {
                    serializedItems[i] = items[i].serializeAsBytes();
                } else {
                    serializedItems[i] = null;
                }
            }

            // Create a wrapper to store array length and all items
            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
            java.io.DataOutputStream dos = new java.io.DataOutputStream(baos);

            // Write array length
            dos.writeInt(items.length);

            // Write each item
            for (byte[] itemBytes : serializedItems) {
                if (itemBytes != null) {
                    dos.writeInt(itemBytes.length);
                    dos.write(itemBytes);
                } else {
                    dos.writeInt(-1); // -1 indicates null item
                }
            }

            // Convert to Base64
            return Base64.getEncoder().encodeToString(baos.toByteArray());

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Converts a Base64-encoded string back to an ItemStack array
     * Uses Paper's modern deserialization API (1.21+)
     * @param data The Base64-encoded string from MySQL
     * @return The deserialized ItemStack array, or empty array if deserialization fails
     */
    public static ItemStack[] deserializeItems(String data) {
        if (data == null || data.isEmpty()) {
            return new ItemStack[0];
        }

        try {
            byte[] bytes = Base64.getDecoder().decode(data);
            java.io.ByteArrayInputStream bais = new java.io.ByteArrayInputStream(bytes);
            java.io.DataInputStream dis = new java.io.DataInputStream(bais);

            // Read array length
            int length = dis.readInt();
            ItemStack[] items = new ItemStack[length];

            // Read each item
            for (int i = 0; i < length; i++) {
                int itemLength = dis.readInt();

                if (itemLength == -1) {
                    items[i] = null;
                } else {
                    byte[] itemBytes = new byte[itemLength];
                    dis.readFully(itemBytes);
                    items[i] = ItemStack.deserializeBytes(itemBytes);
                }
            }

            return items;

        } catch (Exception e) {
            e.printStackTrace();
            return new ItemStack[0];
        }
    }

}
