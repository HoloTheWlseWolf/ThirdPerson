package me.honchkrow.thirdperson.Monsters.pathfinders;

import com.destroystokyo.paper.entity.ai.Goal;
import com.destroystokyo.paper.entity.ai.GoalKey;
import com.destroystokyo.paper.entity.ai.GoalType;
import me.honchkrow.thirdperson.Monsters.Spirit;
import me.honchkrow.thirdperson.ThirdPerson;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Mob;
import org.jetbrains.annotations.NotNull;

import java.util.EnumSet;
import java.util.concurrent.ThreadLocalRandom;

public class SpiritWanderGoal<T extends Mob> implements Goal<T> {

    private final T bukkitEntity;
    private Spirit spirit;


    private final float secondsBetweenGoalSelection = 10f;
    private final float chanceToWander = .1F;

    private long lastWander = 0;

    private final float maximumWanderDistance = 10;


    public SpiritWanderGoal(T entity, Spirit spirit) {
        bukkitEntity = entity;
        this.spirit = spirit;

    }

    @Override
    public boolean shouldActivate() {
        if (spirit.isUnconscious()) {
            return false;
        }
        return shouldWander();
    }

    @Override
    public void tick() {
        Goal.super.tick();
        Location wanderLoc = chooseWanderLocation();
        if (wanderLoc != null) {
            bukkitEntity.getPathfinder().moveTo(wanderLoc);
        }
    }

    public boolean shouldWander() {
        if (System.currentTimeMillis() - lastWander > secondsBetweenGoalSelection * 1000) {
            float chance = ThreadLocalRandom.current().nextFloat();
            if (chance <= chanceToWander) {
                lastWander = System.currentTimeMillis();
                return true;
            }
        }
        return false;
    }

    public Location chooseWanderLocation() {
        float x = ThreadLocalRandom.current().nextFloat(-maximumWanderDistance, maximumWanderDistance);
        float z = ThreadLocalRandom.current().nextFloat(-maximumWanderDistance, maximumWanderDistance);
        Location testLoc = new Location(bukkitEntity.getWorld(), bukkitEntity.getX() + x, bukkitEntity.getY(), bukkitEntity.getZ() + z);
        return adjustYLevelLocation(testLoc);
    }

    public Location adjustYLevelLocation(Location loc) {
        int verticalChecks = 15;
        if (loc.getBlock().getType().equals(Material.AIR)) {
            for (int i = 0; i < verticalChecks; i++) {
                Location testLoc = loc.clone().subtract(0, i, 0);
                if (testLoc.getBlock().isSolid()) {
                    testLoc.add(0, 1, 0);
                    return testLoc;
                }
            }
        } else {
            for (int i = 0; i < verticalChecks; i++) {
                Location testLoc = loc.clone().add(0, i, 0);
                if (!testLoc.getBlock().isSolid()) {
                    return testLoc;
                }
            }
        }
        return null;
    }

    @Override
    public @NotNull GoalKey<T> getKey() {
        return (GoalKey<T>) GoalKey.of(bukkitEntity.getClass(), new NamespacedKey(ThirdPerson.getInstance(), "spirit-wander"));
    }

    @Override
    public @NotNull EnumSet<GoalType> getTypes() {
        return EnumSet.of(GoalType.MOVE);
    }
}
