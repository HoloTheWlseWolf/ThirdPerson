package me.honchkrow.thirdperson.utils;

import org.bukkit.Location;
import org.bukkit.Particle;

import javax.annotation.Nullable;

public class ParticleUtils {

    public static void particleCloud(Location loc, Particle particle, int amount, double width, double height, double speed){
        loc.getWorld().spawnParticle(particle, loc.getX(), loc.getY(), loc.getZ(), amount, width, height, speed);
    }

}
