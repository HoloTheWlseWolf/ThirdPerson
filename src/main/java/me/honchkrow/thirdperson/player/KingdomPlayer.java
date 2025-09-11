package me.honchkrow.thirdperson.player;

import lombok.Getter;
import lombok.Setter;
import me.honchkrow.thirdperson.Monsters.Spirit;
import me.honchkrow.thirdperson.ThirdPerson;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class KingdomPlayer {

    private final ThirdPerson main = ThirdPerson.getInstance();
    @Getter
    private final String uuid;

    @Getter
    @Setter
    private Integer kingdomID;

    @Getter
    private final ThirdPersonController thirdPersonController;

    private final Map<Spirit, Integer> spiritualAffinityMap = new HashMap<>();

    public KingdomPlayer(String uuid){
        this.uuid = uuid;
        thirdPersonController = new ThirdPersonController(uuid);
    }

    public Player getPlayer(){
        if (Bukkit.getOfflinePlayer(UUID.fromString(uuid)).isOnline()) {
            return Bukkit.getPlayer(UUID.fromString(uuid));
        }
        return null;
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof KingdomPlayer)) return false;
        KingdomPlayer kingdomPlayer = (KingdomPlayer) o;
        return uuid.equals(kingdomPlayer.uuid);
    }

    @Override
    public int hashCode() {
        return uuid.hashCode();
    }

}
