package me.honchkrow.thirdperson.Monsters.abilities.types;

import me.honchkrow.thirdperson.Monsters.abilities.Ability;
import me.honchkrow.thirdperson.utils.ParticleUtils;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.util.Vector;

public class Dash extends Ability {

    private Location target;
    private float strength;
    public Dash(Entity self, Location target, float strength) {
        super(self);
        this.target = target;
        this.strength = strength;
    }


    @Override
    public void useAbility() {
        Vector direction = target.subtract(self.getLocation()).toVector().normalize();
        self.setVelocity(direction.multiply(strength));
        self.getWorld().playSound(self.getLocation(), Sound.ENTITY_ENDER_DRAGON_FLAP, 2f, 2f);
        ParticleUtils.particleCloud(self.getLocation(), Particle.CAMPFIRE_SIGNAL_SMOKE, 10, 1.5, .5, .01f);
    }
}
