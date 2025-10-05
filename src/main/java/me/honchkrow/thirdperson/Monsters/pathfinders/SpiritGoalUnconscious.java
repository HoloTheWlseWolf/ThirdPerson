package me.honchkrow.thirdperson.Monsters.pathfinders;

import com.destroystokyo.paper.entity.ai.Goal;
import com.destroystokyo.paper.entity.ai.GoalKey;
import com.destroystokyo.paper.entity.ai.GoalType;
import me.honchkrow.thirdperson.Monsters.Spirit;
import me.honchkrow.thirdperson.ThirdPerson;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Mob;
import org.jetbrains.annotations.NotNull;

import java.util.EnumSet;

public class SpiritGoalUnconscious <T extends Mob> implements Goal<T> {

    private final T bukkitEntity;
    private Spirit spirit;

    public SpiritGoalUnconscious(T entity, Spirit spirit, Location loc){
        bukkitEntity = entity;
        this.spirit = spirit;

    }

    @Override
    public boolean shouldActivate() {
        return spirit.isUnconscious();
    }

    @Override
    public void tick() {
        Goal.super.tick();
        bukkitEntity.getPathfinder().stopPathfinding();

    }

    @Override
    public @NotNull GoalKey<T> getKey() {
        return (GoalKey<T>) GoalKey.of(bukkitEntity.getClass(), new NamespacedKey(ThirdPerson.getInstance(), "unconscious"));
    }

    @Override
    public @NotNull EnumSet<GoalType> getTypes() {
        return EnumSet.of(GoalType.UNKNOWN_BEHAVIOR);
    }
}
