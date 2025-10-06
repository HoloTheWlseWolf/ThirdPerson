package me.honchkrow.thirdperson.player;

import com.github.retrooper.packetevents.protocol.world.states.type.StateTypes;
import lombok.Getter;
import me.honchkrow.thirdperson.Monsters.Element;
import me.honchkrow.thirdperson.Monsters.Spirit;
import me.honchkrow.thirdperson.Monsters.StatType;
import me.honchkrow.thirdperson.ThirdPerson;
import me.honchkrow.thirdperson.items.food.Nutrition;
import me.honchkrow.thirdperson.kingdoms.Kingdom;
import me.honchkrow.thirdperson.utils.Utils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class KingdomPlayer {

    private final ThirdPerson main = ThirdPerson.getInstance();
    @Getter
    private final String uuid;

    @Getter
    private Integer kingdomID;


    private final Map<Nutrition, Integer> nutritionMap = new HashMap<>();

    @Getter
    private boolean usingSpyglass =  false;

    private Spirit targetSpirit = null;

    @Getter
    private final ThirdPersonController thirdPersonController;

    private final Map<Element, Integer> spiritualAffinityMap = new HashMap<>();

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

    public boolean hasKingdom(){
        return !(kingdomID == null);
    }
    public Kingdom getKingdom(){
        return hasKingdom() ? main.getClassManager().getKingdomManager().getKingdom(kingdomID) : null;
    }

    public void setKingdomID(Integer id){
        this.kingdomID = id;
        main.getClassManager().getPlayerManager().makePlayerDirty(this);
    }

    public void startUsingSpyglass(){
        if (!usingSpyglass) {
            usingSpyglass = true;
            Bukkit.getScheduler().runTaskTimer(main, run -> {
                if (!usingSpyglass) {
                    run.cancel();
                }
                Entity target = getPlayer().getTargetEntity(30);
                if (target != null) {
                    if (main.getClassManager().getSpiritManager().isSpirit(target)) {
                        Spirit spirit = main.getClassManager().getSpiritManager().getSpirit(target);
                        if (spirit != targetSpirit){
                            targetSpirit = spirit;
                            getPlayer().playSound(getPlayer().getLocation(), Sound.ENTITY_CHICKEN_STEP, .2F, 1F);
                            String statString = "Stats: ";

                            int stat = spirit.getStats().getCurrentStat(StatType.FORTITUDE);
                            int statMax = spirit.getStats().getMaxStat(StatType.FORTITUDE);
                                statString = Utils.tcc("&aFortitude: " + stat + "/" + statMax);
                            getPlayer().showTitle(Title.title(
                                    Component.text("Level: " + spirit.getLevel()),
                                    Component.text(statString),
                                    0, 100000000, 0
                            ));
                        }

                    }
                } else {
                    targetSpirit = null;
                }
                if (targetSpirit == null){
                    getPlayer().clearTitle();
                }
            }, 0, 1L);
        }
    }

    public void stopUsingSpyglass(){
        getPlayer().clearTitle();
        usingSpyglass = false;
    }

    public void addNutrition(Nutrition nutrition, int amount){
        if (nutritionMap.containsKey(nutrition)){
            int currentAmount = nutritionMap.get(nutrition);
            nutritionMap.put(nutrition, currentAmount + amount);
        } else {
            nutritionMap.put(nutrition, amount);
        }
    }

    public void removeNutrition(Nutrition nutrition, int amount){
        if (nutritionMap.containsKey(nutrition)){
            int currentAmount = nutritionMap.get(nutrition);
            nutritionMap.put(nutrition, currentAmount - amount);
        } else {
            nutritionMap.put(nutrition, -amount);
        }
    }

    public void clearNutrition(){
        for (Nutrition nutrition : nutritionMap.keySet()){
            nutritionMap.put(nutrition, 0);
        }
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
