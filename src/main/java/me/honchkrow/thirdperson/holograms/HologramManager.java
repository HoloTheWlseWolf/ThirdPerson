package me.honchkrow.thirdperson.holograms;

import com.github.retrooper.packetevents.util.Vector3f;
import lombok.Getter;
import me.honchkrow.thirdperson.ThirdPerson;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.event.entity.EntityDeathEvent;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class HologramManager {

    private final ThirdPerson main = ThirdPerson.getInstance();


    private final AtomicInteger COUNTER = new AtomicInteger(100000000);

    @Getter
    private final HashMap<UUID, Hologram> holograms = new HashMap<>();
    @Getter
    private final HashMap<Entity, UUID> nameTags = new HashMap<>();

    public HologramManager(){

    }

    public int getNextHologramID(){
        return COUNTER.getAndIncrement();
    }

    public void removeOnDeath(EntityDeathEvent e){
        Entity dead = e.getEntity();
        if (nameTags.containsKey(dead)){
            Hologram hologram = holograms.get(nameTags.get(dead));
            removeHologramLater(hologram.getUuid(), 20L);
        }
    }

    public void removeHologram(UUID id){
        holograms.get(id).remove();
    }
    public void removeHologramLater(UUID uuid, long later){
        holograms.get(uuid).removeLater(later);
    }


    public Hologram createNewHologram(Location loc, String... text){
        UUID uuid = UUID.randomUUID();
        Hologram hologram = new Hologram(uuid, loc, .3, new Vector3f(1, 1, 1), null, text);
        holograms.put(uuid, hologram);
        return hologram;
    }
    public Hologram createNewNameTag(Location loc, Entity targetEntity, String... lines){
        UUID uuid = UUID.randomUUID();
        Hologram hologram = new Hologram(uuid, loc, .3, new Vector3f(1, 1, 1), targetEntity.getEntityId(), lines);
        holograms.put(uuid, hologram);
        nameTags.put(targetEntity, uuid);
        return hologram;
    }

}
