package me.honchkrow.thirdperson.player;

import com.destroystokyo.paper.entity.ai.MobGoals;
import lombok.Getter;
import lombok.Setter;
import me.honchkrow.thirdperson.ThirdPerson;
import me.honchkrow.thirdperson.utils.Utils;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.Random;

public class ThirdPersonController {

    //Controlling Settings
    private float moveSpeed = .25F;

    private int offsetX = -4;
    private int offsetY = 7;
    private int offsetZ = -4;


    private int yawAngle = -45;
    private int pitchAngle = 55;


    @Getter
    private String UUID;

    @Getter
    @Setter
    private boolean thirdPersonMode = false;

    @Getter
    @Setter
    private InputDirection lastInput = null;


    private Location targetLocation = null;

    @Getter
    @Setter
    private boolean shouldDodge = false;

    @Setter
    @Getter
    private boolean lockedCam = true;

    @Getter
    @Setter
    private Pig controlling = null;

    @Getter
    private Pig chair = null;

    @Getter
    private Player player;

    public ThirdPersonController(String uuid) {
        this.UUID = uuid;
        moveTheThing();
        player = Bukkit.getPlayer(java.util.UUID.fromString(uuid));
    }

    public void toggleThirdPersonMode() {
        if (player == null) return;
        if (!thirdPersonMode) {
            targetLocation = player.getLocation();
            animateParticleSphere(targetLocation.clone().add(0, .5, 0), 1,  Particle.END_ROD, 30, 1);
            player.sendMessage(Utils.tcc("&aEntering 3rd Person Mode", '&'));
            //spawn the controlled entity
            Pig pig = player.getWorld().spawn(player.getLocation(), Pig.class, entity -> {
                entity.setSilent(true);
                entity.setInvulnerable(true);
                entity.setGravity(false);
                entity.setCollidable(false);
                entity.setRemoveWhenFarAway(false);
            });
            MobGoals goals = Bukkit.getMobGoals();
            goals.removeAllGoals(pig);
            controlling = pig;
            //spawn the player's mount
            lockedCam = true;
            Location spawnLoc = player.getLocation().add(offsetX, offsetY, offsetZ);
            Pig playerChair = spawnPlayerChair(spawnLoc);
            chair = playerChair;
            player.setGameMode(GameMode.SPECTATOR);
            player.setSpectatorTarget(chair);
            //set the player's look direction
            player.setInvisible(true);

            player.sendMessage(player.getLocation().getDirection().normalize().toString());

        } else {
            animateParticleSphere(targetLocation.clone().add(0, 1, 0), 1.5,  Particle.END_ROD, 30, 1);
            player.teleport(targetLocation);
            targetLocation = null;
            controlling.remove();
            chair.remove();
            player.setGameMode(GameMode.CREATIVE);
            player.setInvisible(false);
            controlling = null;
            chair = null;
            player.sendMessage(Utils.tcc("&cLeaving 3rd Person Mode", '&'));
        }
        thirdPersonMode = !thirdPersonMode;

    }


    public void toggleLockedCam() {
        if (lockedCam) {
            Bukkit.getScheduler().runTask(ThirdPerson.getInstance(), () -> {
                player.setGameMode(GameMode.SURVIVAL);
                chair.addPassenger(player);
                chair.setVelocity(new Vector(0, 0, 0));
            });

        } else {
            Bukkit.getScheduler().runTask(ThirdPerson.getInstance(), () -> {
                player.setGameMode(GameMode.SPECTATOR);
                player.setSpectatorTarget(chair);
            });
        }

        lockedCam = !lockedCam;
    }

    //Anchor is what look direction the vector should be calculated upon. Usually the way the player is looking
    public Vector getInputDirection(Vector anchor, boolean forward, boolean backward, boolean left, boolean right) {
        anchor = anchor.normalize();
        Vector strafe = new Vector(anchor.getZ(), 0, -anchor.getX()); // Left vector

        Vector move = new Vector();

        if (forward) move.add(anchor);
        if (backward) move.subtract(anchor);
        if (left) move.add(strafe);
        if (right) move.subtract(strafe);

        if (move.lengthSquared() > 0) {
            move.normalize();
        }

        return move;
    }

    public float getYawFromVector(Vector vec) {
        return (float) Math.toDegrees(Math.atan2(-vec.getX(), vec.getZ()));
    }

    public Pig spawnPlayerChair(Location loc) {
        Pig pig = (Pig) loc.getWorld().spawnEntity(loc, EntityType.PIG);
        pig.setInvisible(true);
        pig.setSilent(true);
        pig.setGravity(false);
        MobGoals goals = Bukkit.getMobGoals();
        goals.removeAllGoals(pig);
        return pig;

    }

    public void moveEntity(Vector direction) {
        Location sampleLocation = targetLocation.clone().add(direction.clone().multiply(moveSpeed));
        if (!sampleLocation.getBlock().isSolid()) {
            if (sampleLocation.clone().subtract(0, 1, 0).getBlock().isSolid()) {
                //the block below is solid so were good
                targetLocation = targetLocation.clone().add(direction.multiply(moveSpeed));
            } else {
                //the block below isnt solid so lets look for the closest block below
                targetLocation = targetLocation.clone().add(direction.multiply(moveSpeed)).subtract(0, findClosestBlockBelow(sampleLocation), 0);
            }
        } else if (!sampleLocation.clone().add(0, 1, 0).getBlock().isSolid()) {
            //if the block above isnt solid we can just step up 1
            targetLocation = targetLocation.clone().add(direction.multiply(moveSpeed)).add(0, 1, 0);
        }
        float rotationSpeed = .6f;
        float targetYaw = getYawFromVector(direction);
        float currentYaw = targetLocation.getYaw();

        float newYaw = lerpYaw(currentYaw, targetYaw, rotationSpeed);

        targetLocation.setYaw(newYaw);
        targetLocation.setPitch(0);

//        Vector currentLoc = new Vector(controlling.getLocation().getX(), controlling.getLocation().getY(), controlling.getLocation().getZ());
//        Vector smoothDirection  =new Vector(targetLocation.getX(), targetLocation.getY(), targetLocation.getZ()).subtract(currentLoc);
//        float correctionSpeed = .5F;
//        controlling.setVelocity(smoothDirection.multiply(correctionSpeed));
    }

    public int findClosestBlockBelow(Location loc) {
        for (int x = 0; x < 1000; x++) {
            Location testLoc = loc.clone().subtract(0, x , 0);
            if (testLoc.getBlock().isSolid()) {
                return x - 1;
            }
        }
        return (int) loc.getY();
    }

    public void moveCamera() {
        Location pivot = targetLocation.clone().add(offsetX, offsetY, offsetZ);
        Vector currentLocation = new Vector(chair.getLocation().getX(), chair.getLocation().getY(), chair.getLocation().getZ());
        Vector smoothDirection = new Vector(pivot.getX(), pivot.getY(), pivot.getZ()).subtract(currentLocation);
        float correctionSpeed = .5F;
        chair.setVelocity(smoothDirection.multiply(correctionSpeed));
    }

    public void moveTheThing() {
        new BukkitRunnable() {
            public void run() {
                if (targetLocation != null) {
                    targetLocation.getWorld().spawnParticle(Particle.ANGRY_VILLAGER, targetLocation, 10);
                    if (thirdPersonMode && lastInput != null && controlling != null) {
                        if (chair != null) {
                            Location lookAt = chair.getLocation();
                            lookAt.setPitch(pitchAngle);
                            lookAt.setYaw(yawAngle);
                            chair.teleport(lookAt);
                            if (lockedCam) {
                                moveCamera();
                            } else {
                                chair.lookAt(controlling);
                            }
                        }
                        Vector moveVector = getInputDirection(player.getLocation().getDirection().setY(0).normalize()
                                , lastInput.isForward(), lastInput.isBackward(), lastInput.isLeft(), lastInput.isRight());

                        float dodgeSpeedMultiplier = 1;
                        if (shouldDodge) {
                            dodgeSpeedMultiplier = 10;
                            shouldDodge = false;
                        }
                        moveEntity(moveVector.multiply(dodgeSpeedMultiplier));

                        controlling.teleport(targetLocation);

                    }
                }
            }
        }.runTaskTimer(ThirdPerson.getInstance(), 0, 1);
    }

    public float lerpYaw(float currentYaw, float targetYaw, float t) {
        float delta = ((targetYaw - currentYaw + 540) % 360) - 180;
        return currentYaw + delta * t;
    }


    public void spawnParticleSphere(Location center, double radius, int particleCount, Particle particle) {
        Random random = new Random();

        for (int i = 0; i < particleCount; i++) {
            // Generate a random point on a unit sphere using spherical coordinates
            double theta = 2 * Math.PI * random.nextDouble();  // angle around the Y-axis
            double phi = Math.acos(2 * random.nextDouble() - 1);  // angle from the Z-axis

            // Convert spherical coordinates to Cartesian (x, y, z)
            double x = radius * Math.sin(phi) * Math.cos(theta);
            double y = radius * Math.sin(phi) * Math.sin(theta);
            double z = radius * Math.cos(phi);

            // Create new location for the particle
            Location particleLoc = center.clone().add(x, y, z);

            // Spawn the particle
            center.getWorld().spawnParticle(particle, particleLoc, 1, 0, 0, 0, 0);
        }
    }

    public void animateParticleSphere(Location center, double radius, Particle particle, int particlesPerLayer, long delayBetweenLayers) {
        World world = center.getWorld();
        int layers = (int) (radius * 2 * 5); // more layers = smoother sphere (10 = resolution multiplier)

        new BukkitRunnable() {
            int currentLayer = 0;

            @Override
            public void run() {
                if (currentLayer >= layers) {
                    this.cancel();
                    return;
                }

                // Calculate height (Y) for current layer
                double normalizedLayer = (double) currentLayer / (layers - 1);  // 0 to 1
                double yOffset = radius - (normalizedLayer * 2 * radius);       // Top to bottom

                // Calculate the radius of the current horizontal circle using Pythagoras
                double circleRadius = Math.sqrt(radius * radius - yOffset * yOffset);

                // Draw particles in a circle at this height
                for (int i = 0; i < particlesPerLayer; i++) {
                    double angle = 2 * Math.PI * i / particlesPerLayer;
                    double x = circleRadius * Math.cos(angle);
                    double z = circleRadius * Math.sin(angle);

                    Location particleLoc = center.clone().add(x, yOffset, z);
                    world.spawnParticle(particle, particleLoc, 1, 0, 0, 0, 0);
                }

                currentLayer++;
            }
        }.runTaskTimer(ThirdPerson.getInstance(), 0L, delayBetweenLayers); // delay in ticks (20 ticks = 1 second)
    }

}
