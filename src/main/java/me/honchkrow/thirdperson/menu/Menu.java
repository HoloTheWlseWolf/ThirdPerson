package me.honchkrow.thirdperson.menu;

import lombok.Getter;
import lombok.Setter;
import me.honchkrow.thirdperson.ThirdPerson;
import me.honchkrow.thirdperson.utils.Utils;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;

public abstract class Menu {

    protected final ThirdPerson main = ThirdPerson.getInstance();

    @Getter
    protected Player owner;

    @Getter
    protected Inventory inventory;

    private int backPageSlotsFromEnd = 6;
    private int nextPageSlotsFromEnd = 4;
    private int previousMenuSlotsFromEnd = 5;

    @Getter
    private Menu parentMenu;

    private int size;

    private int numberOfPages = 1;

    private Map<Integer, MenuItem> itemMap = new HashMap<>();

    @Getter
    @Setter
    private int currentPage = 0;


    protected String title = "Menu";


    public void addItems() {

    }

    ;

    public Menu(Player owner, int rows, String title) {
        this.owner = owner;
        this.title = title;
        inventory = Bukkit.getServer().createInventory(null, rows * 9, Component.text(Utils.tcc(title)));

        size = rows * 9;
        addButtons();
    }

    public Menu(Player owner, int rows, Menu parentMenu, String title) {
        this.owner = owner;
        this.parentMenu = parentMenu;
        this.title = title;
        inventory = Bukkit.getServer().createInventory(null, rows * 9, Component.text(Utils.tcc(title)));
        size = rows * 9;
        addButtons();
    }

    public Menu(Player owner, int rows, Menu parentMenu, int pages, String title) {
        this.owner = owner;
        this.numberOfPages = pages;
        this.title = title;
        this.parentMenu = parentMenu;
        inventory = Bukkit.getServer().createInventory(null, rows * 9, Component.text(Utils.tcc(title)));
        size = rows * 9;
        addButtons();
    }

    public Menu(Player owner, int rows, int pages, String title) {
        this.owner = owner;
        this.numberOfPages = pages;
        this.title = title;
        inventory = Bukkit.getServer().createInventory(null, rows * 9, Component.text(Utils.tcc(title)));
        size = rows * 9;
        addButtons();
    }

    public void addButtons() {
        if (hasPages()) {
            if (currentPage > 0) {
                addMenuItem(size - backPageSlotsFromEnd, backPage());
            } else {
                removeMenuItem(size - backPageSlotsFromEnd);
            }
            if (currentPage + 1 < numberOfPages) {
                addMenuItem(size - nextPageSlotsFromEnd, nextPage());
            } else {
                removeMenuItem(size - nextPageSlotsFromEnd);
            }
        }
        if (hasParentMenu()) {
            addMenuItem(size - previousMenuSlotsFromEnd, previousMenu());
        } else {
            removeMenuItem(size - previousMenuSlotsFromEnd);
        }
    }

    public void populateInventory() {
        for (int i = 0; i < size; i++) {
            if (itemMap.get(i) != null) {
                MenuItem menuItem = itemMap.get(i);
                inventory.setItem(i, menuItem.getItem());
            } else {
                inventory.setItem(i, null);
            }
        }
    }

    public void addMenuItem(int slot, MenuItem item) {
        itemMap.put(slot, item);
    }

    public void removeMenuItem(int slot) {
        itemMap.remove(slot);
    }

    public void clearItems(boolean ignoreButtons) {
        if (ignoreButtons) {
            for (int i = 0; i < size - 9; i++) {
                itemMap.remove(i);
            }
        } else {
            itemMap.clear();
        }
    }

    public boolean hasParentMenu() {
        return !(parentMenu == null);
    }

    public boolean hasPages() {
        return numberOfPages != 1;
    }

    public void blinkItem(String message, int slot, long seconds) {
        ItemStack originalItem = inventory.getItem(slot);
        ItemStack blinker = new ItemStack(Material.RED_STAINED_GLASS_PANE);
        ItemMeta itemMeta = blinker.getItemMeta();
        itemMeta.customName(Component.text(Utils.tcc(message, '&')));
        blinker.setItemMeta(itemMeta);
        inventory.setItem(slot, blinker);
        new BukkitRunnable() {
            @Override
            public void run() {
                inventory.setItem(slot, originalItem);
            }
        }.runTaskLater(ThirdPerson.getInstance(), seconds * 20);
    }


    public void onClick(InventoryClickEvent e) {
        if (e.getClickedInventory() == null || e.getClickedInventory() != inventory) return;
        e.setCancelled(true);
        if (itemMap.get(e.getSlot()) != null) {
            MenuItem menuItem = itemMap.get(e.getSlot());
            menuItem.onClick(e);
        }
    }

    public void onClose(InventoryCloseEvent e) {

    }


    public MenuItem backPage() {
        MenuItem item = new MenuItem(Material.PAPER);
        item.setDisplayName("&7<- &aPrevious Page");
        item.addLongLore("&7Current Page: " + (currentPage), "&7 | ", 20);
        item.setOnClick(e -> {
            setCurrentPage(currentPage - 1);
            addButtons();
            addItems();
        });
        return item;
    }

    public MenuItem nextPage() {
        MenuItem item = new MenuItem(Material.PAPER);
        item.setDisplayName("&aNext Page &7->");
        item.addLongLore("&7Current Page: " + (currentPage), "&7 | ", 20);
        item.setOnClick(e -> {
            setCurrentPage(currentPage + 1);
            addButtons();
            addItems();
        });
        return item;
    }

    public MenuItem previousMenu() {
        MenuItem item = new MenuItem(Material.SUNFLOWER);
        item.setDisplayName("&aGo Back");
        item.addLongLore("&7Return to the previous menu", "&7 | ", 20);
        item.setOnClick(e -> {
            if (parentMenu != null) {
                owner.closeInventory();
                main.getClassManager().getMenuManager().openMenu(owner, parentMenu);
                parentMenu.addItems();
            }
        });
        return item;
    }


}
