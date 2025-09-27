package me.honchkrow.thirdperson.menu.custom.kingdom;

import lombok.Getter;
import lombok.Setter;
import me.honchkrow.thirdperson.kingdoms.ChunkCoordinates;
import me.honchkrow.thirdperson.kingdoms.ClaimedChunk;
import me.honchkrow.thirdperson.kingdoms.Kingdom;
import me.honchkrow.thirdperson.menu.Menu;
import me.honchkrow.thirdperson.menu.MenuItem;
import org.bukkit.*;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public class KingdomMap extends Menu {

    private Kingdom kingdom;
    @Getter
    @Setter
    private Chunk centerChunk;

    private Map<Integer, Chunk> slotMap = new HashMap<>();


    public KingdomMap(Player owner, Menu parent, Kingdom kingdom) {
        super(owner, 6, parent, kingdom.getKingdomName() + "'s Land");
        this.kingdom = kingdom;
        centerChunk = owner.getLocation().getChunk();
        addItems();
    }



    public void addItems(){
        getInventory().clear();
        Bukkit.getScheduler().runTaskAsynchronously(main, run -> {
            Map<Integer, Chunk> chunks = mapChunksToSlots(5);
            slotMap = chunks;
            for (int slot : chunks.keySet()){
                addMenuItem(slot, chunkItem(chunks.get(slot)));
            }
            populateInventory();
        });
    }


    public Map<Integer, Chunk> mapChunksToSlots(int rows) {
        int cols = 9;
        Map<Integer, Chunk> map = new HashMap<>();
        World world = centerChunk.getWorld();


        int centerChunkX = centerChunk.getX();
        int centerChunkZ = centerChunk.getZ();

        int centerRow = rows / 2;
        int centerCol = cols / 2;

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int chunkX = centerChunkX + (c - centerCol);
                int chunkZ = centerChunkZ + (r - centerRow);

                int slot = r * 9 + c;
                map.put(slot, world.getChunkAt(chunkX, chunkZ));
            }
        }

        return map;
    }
    public MenuItem chunkItem(Chunk chunk){
        MenuItem item = new MenuItem(Material.GRAY_STAINED_GLASS_PANE);
        ChunkCoordinates coordinates = new ChunkCoordinates(chunk.getX(), chunk.getZ());
        ClaimedChunk claimedChunk = main.getClassManager().getKingdomManager().getClaimedChunk(coordinates);
        item.setDisplayName("&7Unclaimed Land");
        if (claimedChunk != null){
            if (claimedChunk.getKingdomID() == kingdom.getKingdomID()){
                item.getItem().setType(Material.GREEN_STAINED_GLASS_PANE);
                item.setDisplayName("&a" + kingdom.getKingdomName() + "'s Land");
                item.addSimpleLore("&7&o(Left Click) to Manage this Land.");
                item.setOnClick(e -> {
                    int slot = e.getSlot();
                    Chunk clickedChunk = slotMap.get(slot);
                    kingdom.unClaimChunk(clickedChunk.getX(), clickedChunk.getZ());
                    addItems();
                });
            }else {
                item.getItem().setType(Material.RED_STAINED_GLASS_PANE);
                Kingdom enemyKingdom = main.getClassManager().getKingdomManager().getKingdom(claimedChunk.getKingdomID());
                item.setDisplayName("&c" + enemyKingdom.getKingdomName() + "'s Land");
            }
        } else {
            item.addSimpleLore("&8(Left Click) to claim this land.");
            item.setOnClick(e -> {
                int slot = e.getSlot();
                Chunk clickedChunk = slotMap.get(slot);
                kingdom.claimChunk(clickedChunk.getX(), clickedChunk.getZ());
                addItems();
            });
        }
        return item;
    }






}
