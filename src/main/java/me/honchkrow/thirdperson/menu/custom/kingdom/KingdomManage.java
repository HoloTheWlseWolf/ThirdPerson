package me.honchkrow.thirdperson.menu.custom.kingdom;

import me.honchkrow.thirdperson.kingdoms.Kingdom;
import me.honchkrow.thirdperson.kingdoms.KingdomRank;
import me.honchkrow.thirdperson.menu.Menu;
import me.honchkrow.thirdperson.menu.MenuItem;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class KingdomManage extends Menu {

    private final Kingdom kingdom;

    public KingdomManage(Player owner, Menu parent, Kingdom kingdom) {
        super(owner, 6, parent, kingdom.getKingdomName());
        this.kingdom = kingdom;

        setupInventory();

    }

    public void setupInventory() {
        addMenuItem(10, members());
        addMenuItem(13, stats());
        addMenuItem(16, map());
        addMenuItem(28, ranks());
        addMenuItem(31, vault());
        addMenuItem(34, upgrades());
        populateInventory();
    }

    public MenuItem members() {
        MenuItem item = new MenuItem(Material.PLAYER_HEAD);
        item.setDisplayName("&a"+ kingdom.getKingdomName() + "'s Members");
        item.addSimpleLore("&7Current Members:");
        for (KingdomRank rank : kingdom.getKingdomRanks().values()){
            item.addSimpleLore(" &8| " + rank.getColor() + rank.getRankName() + " &7- " + kingdom.getMembersForRank(rank).size());
        }
            item.addLongLore("&8&o(Left Click) View/Manage this Kingdom's members.", "&8&o", 35);

        return item;
    }

    public MenuItem stats() {
        MenuItem item = new MenuItem(Material.NETHER_STAR);
        item.setDisplayName("&a&l" + kingdom.getKingdomName());
        item.addSimpleLore("&7Stats");
        //TODO add kingdom stats
        item.addLongLore("&8&o(Left Click) View/Manage this Kingdom's settings.", "&8&o", 35);
        item.setOnClick(e -> {
            KingdomDelete menu = new KingdomDelete(owner, this, kingdom);
            main.getClassManager().getMenuManager().openMenu(owner, menu);
        });
        return item;
    }

    public MenuItem map() {
        MenuItem item = new MenuItem(Material.FILLED_MAP);
        item.setDisplayName("&aKingdom Map");
        item.addSimpleLore("&7Currently owned chunks: &e" + kingdom.getClaimedChunks().size());
        item.addLongLore("&8&o(Left Click) View/Manage this Kingdom's land.", "&8&o", 35);
        item.setOnClick(e -> {
           KingdomMap menu = new KingdomMap(owner, this, kingdom);
           main.getClassManager().getMenuManager().openMenu(owner, menu);
        });
        return item;
    }

    public MenuItem ranks() {
        MenuItem item = new MenuItem(Material.NAME_TAG);
        item.setDisplayName("&a" + kingdom.getKingdomName() + "'s Ranks");
        item.addSimpleLore("&7Current Ranks in this Kingdom");
        for (KingdomRank rank : kingdom.getKingdomRanks().values()){
            item.addSimpleLore("&8 | " + rank.getColor() + rank.getRankName() + ": &7Importance Level " + rank.getRankLevel());
        }
        item.addLongLore("&8&o(Left Click) View/Manage this Kingdom's ranks.", "&8&o", 35);

        return item;
    }
    //TODO: Make the settings viewable in the lore.
    public MenuItem vault() {
        MenuItem item = new MenuItem(Material.VAULT);
        item.setDisplayName("&aKingdom Vault");
        item.addLongLore("&8&o(Left Click) View/Manage this Kingdom's vault.", "&8&o", 35);

        return item;
    }

    public MenuItem upgrades() {
        MenuItem item = new MenuItem(Material.NETHERITE_UPGRADE_SMITHING_TEMPLATE);
        item.setDisplayName("&aKingdom Upgrades");
        //TODO: Add upgrade lore
        item.addLongLore("&8&o(Left Click) View/Manage this Kingdom's upgrades.", "&8&o", 35);

        return item;
    }

}
