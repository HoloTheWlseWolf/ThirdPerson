package me.honchkrow.thirdperson.menu;

import lombok.Getter;
import lombok.Setter;
import me.honchkrow.thirdperson.utils.Utils;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public class MenuItem {
    @Getter
    @Setter
    private ItemStack item;
    @Getter
    private ItemMeta im;
    private Consumer<InventoryClickEvent> clickAction;


    public MenuItem(Material material){
        item = new ItemStack(material);
        im = item.getItemMeta();
    }


    public MenuItem setDisplayName(String name){
        im.customName(Component.text(Utils.tcc(name, '&')));
        item.setItemMeta(im);

        return this;
    }

    public MenuItem addSimpleLore(String text){
        List<Component> localLore = new ArrayList<>();
        if (im.lore() != null) {
            localLore = im.lore();
        }
        assert localLore != null;
        localLore.add(Component.text(Utils.tcc(text, '&')));
        im.lore(localLore);
        item.setItemMeta(im);
        return this;
    }

    public MenuItem addLongLore(String text, String prefix, int maxLength){
        List<Component> lore = new ArrayList<>();
        if (im.lore() != null){
            lore.addAll(Objects.requireNonNull(im.lore()));
        }
        List<String> lines = new ArrayList<>();
        String[] words = text.split(" ");
        StringBuilder currentLine = new StringBuilder();
        for (String word : words) {
            // If adding the next word exceeds the max length, start a new line
            if (currentLine.length() + word.length() + (currentLine.length() == 0 ? 0 : 1) > maxLength) {
                lines.add(currentLine.toString());
                currentLine = new StringBuilder();
            }

            // Add space if it's not the first word in the line
            if (currentLine.length() != 0) {
                currentLine.append(" ");
            }
            currentLine.append(word);
        }
        // Add last line if it's not empty
        if (currentLine.length() > 0) {
            lines.add(currentLine.toString());
        }


        for (String string : lines){
            lore.add(Component.text(Utils.tcc(prefix + string, '&')));
        }

        im.lore(lore);
        item.setItemMeta(im);
        return this;

    }

    public MenuItem setOnClick(Consumer<InventoryClickEvent> action) {
        this.clickAction = action;
        return this;
    }

    public void onClick(InventoryClickEvent e){
        if (clickAction != null){
            clickAction.accept(e);
        }
    }



}
