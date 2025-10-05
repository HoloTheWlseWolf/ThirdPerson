package me.honchkrow.thirdperson.Monsters.pathfinders;

import com.destroystokyo.paper.entity.ai.Goal;
import com.destroystokyo.paper.entity.ai.GoalKey;
import com.destroystokyo.paper.entity.ai.GoalType;
import me.honchkrow.thirdperson.Monsters.Spirit;
import me.honchkrow.thirdperson.ThirdPerson;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.EnumSet;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class SpiritLookGoal<T extends Mob> implements Goal<T> {

    private final T bukkitEntity;
    private Spirit spirit;

    private float secondsInBetweenLooks = 5F;
    private float chanceToLook = .05F;

    private float chanceToTargetNearbyPlayer = .7F;

    private long lastLook = 0;

    private float lookDurationSeconds = 2;

    private final float minimumLookDuration = 2F;
    private final float maximumLookDuration = 5F;
    private final float entityTargetRadius = 7;

    private Entity targetEntity;

    private Location targetLocation;

    public SpiritLookGoal(T entity, Spirit spirit){
        bukkitEntity = entity;
        this.spirit = spirit;

    }

    @Override
    public boolean shouldActivate() {
        if (spirit.isUnconscious()){
            return false;
        }
        if (System.currentTimeMillis() - lastLook < lookDurationSeconds * 1000){
            //If they are still within the looking duration keep looking at the target
            return true;
        }
        if (System.currentTimeMillis() - lastLook > secondsInBetweenLooks * 1000){
            //if its been long enough since the last look lets try and look around with a chance
            float chance = ThreadLocalRandom.current().nextFloat();
            if (chance <= chanceToLook){
                //if we pass the look chance lets get a new look target and new duration
                lastLook = System.currentTimeMillis();
                chooseLookTarget();
                lookDurationSeconds = ThreadLocalRandom.current().nextFloat(minimumLookDuration, maximumLookDuration);
                return true;
            }
        }
        //If we shouldnt look around lets reset our look targets
        targetEntity = null;
        targetLocation = null;
        return false;
    }

    @Override
    public void tick() {
        Goal.super.tick();
        if (targetEntity != null){
            bukkitEntity.lookAt(targetEntity);
        } else if (targetLocation != null){
            bukkitEntity.lookAt(targetLocation);
        }
    }

    public void chooseLookTarget(){
        List<Entity> nearby = bukkitEntity.getNearbyEntities(entityTargetRadius, entityTargetRadius, entityTargetRadius);
        if (nearby.isEmpty()){
            targetLocation = getRandomLocationNearby();
        } else {
            Player lookPlayer = null;
            for (Entity ent : nearby){
                if (ent instanceof Player){
                    lookPlayer = (Player) ent;
                    break;
                }
            }
            if (lookPlayer != null){
                float chance = ThreadLocalRandom.current().nextFloat();
                if (chance < chanceToTargetNearbyPlayer){
                    targetEntity = lookPlayer;
                } else {
                    targetLocation = getRandomLocationNearby();
                }
            } else {
                targetLocation = getRandomLocationNearby();
            }
        }
    }

    public Location getRandomLocationNearby(){
        int x = ThreadLocalRandom.current().nextInt(6) - 3;
        int z = ThreadLocalRandom.current().nextInt(6) - 3;
        return new Location(bukkitEntity.getWorld(), bukkitEntity.getX() + x, bukkitEntity.getY() + bukkitEntity.getEyeHeight(), bukkitEntity.getZ() + z);
    }

    @Override
    public @NotNull GoalKey<T> getKey() {
        return (GoalKey<T>) GoalKey.of(bukkitEntity.getClass(), new NamespacedKey(ThirdPerson.getInstance(), "spirit-look"));
    }

    @Override
    public @NotNull EnumSet<GoalType> getTypes() {
        return EnumSet.of(GoalType.LOOK);
    }
}
