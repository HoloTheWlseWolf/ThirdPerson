package me.honchkrow.thirdperson.Monsters;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.wrappers.WrappedChatComponent;
import com.comphenix.protocol.wrappers.WrappedDataValue;
import com.comphenix.protocol.wrappers.WrappedDataWatcher;
import it.unimi.dsi.fastutil.Pair;
import lombok.Getter;
import me.honchkrow.thirdperson.ThirdPerson;
import me.honchkrow.thirdperson.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.checkerframework.checker.units.qual.A;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.util.*;
import java.util.jar.JarFile;

public class SpiritManager {

    private final ThirdPerson main = ThirdPerson.getInstance();
    @Getter
    private final Set<Spirit> dirtyMonsters = new HashSet<>();


    private final Map<Entity, Spirit> liveMonsters = new HashMap<>();

    @Getter
    private final Map<String, SpiritSpecies> spiritSpeciesMap = new HashMap<>();

    public SpiritManager() {
        setupSpiritsFolder();
    }


    public Entity spawnSpirit(Spirit spirit, Location loc) {
        assert spirit.getSpiritSpecies().getEntityType().getEntityClass() != null;
        Entity spawned = loc.getWorld().spawn(loc,
                spirit.getSpiritSpecies().getEntityType().getEntityClass(),
                entity -> {

                }
        );
        liveMonsters.put(spawned, spirit);

        return spawned;
    }


    public void setupSpiritsFolder() {
        // Ensure plugin data folder exists
        if (!main.getDataFolder().exists()) main.getDataFolder().mkdirs();

        // Spirits folder
        File spiritsFolder = new File(main.getDataFolder(), "spirits");
        if (!spiritsFolder.exists()) spiritsFolder.mkdirs();

        //Copy Defualt files
        copyDefaultSpiritFiles(new File(main.getDataFolder(), "spirits"));

        // Load all spirit files
        loadAllSpirits(spiritsFolder);
    }


    private void loadAllSpirits(File spiritsFolder) {
        File[] files = spiritsFolder.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files == null) return;
        int amount = 0;
        for (File file : files) {
            String monsterID = file.getName().replace(".yml", "").toUpperCase();
            if (!monsterID.equalsIgnoreCase("do-not-delete")) {
                // Convert YAML section into a SpiritSpecies object
                SpiritSpecies species = loadSpiritFromFile(file);

                // Register it in the manager
                registerSpecies(monsterID, species);
                amount++;
            }

        }
        Bukkit.getConsoleSender().sendMessage(Utils.tcc("&aSuccessfully loaded in &e" + amount + " &aspirit species."));
    }

    private void copyDefaultSpiritFiles(File spiritsFolder) {
        if (!spiritsFolder.exists()) spiritsFolder.mkdirs();

        try {
            // Get the JAR file your plugin is running from
            File jarFile = new File(main.getClass().getProtectionDomain().getCodeSource().getLocation().toURI());
            try (JarFile jar = new JarFile(jarFile)) {
                jar.stream()
                        .filter(entry -> !entry.isDirectory() && entry.getName().startsWith("spirits/") && entry.getName().endsWith(".yml"))
                        .forEach(entry -> {
                            String fileName = entry.getName().substring("spirits/".length());
                            File targetFile = new File(spiritsFolder, fileName);
                            if (!targetFile.exists()) { // Only copy if missing
                                try (InputStream in = main.getResource(entry.getName())) {
                                    if (in != null) {
                                        Files.copy(in, targetFile.toPath());
                                        Bukkit.getLogger().info("Copied default spirit: " + fileName);
                                    }
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public SpiritSpecies getSpecies(String id) {
        return spiritSpeciesMap.getOrDefault(id, null);
    }

    public void createSpiritConfig(String spiritName) {
        File spiritsFolder = new File(main.getDataFolder(), "spirits");
        if (!spiritsFolder.exists()) {
            spiritsFolder.mkdirs();
        }

        File targetFile = new File(spiritsFolder, spiritName.toLowerCase() + ".yml");

        if (targetFile.exists()) {
            Bukkit.getLogger().info("Spirit config " + spiritName + " already exists, skipping creation.");
            return;
        }

        try (InputStream in = main.getResource("do-not-delete.yml")) {
            if (in == null) {
                Bukkit.getLogger().severe("Template file do-not-delete.yml is missing from resources!");
                return;
            }

            Files.copy(in, targetFile.toPath());
            Bukkit.getLogger().info("Created new spirit config: " + targetFile.getName());
        } catch (IOException e) {
            Bukkit.getLogger().severe("Failed to create spirit config for " + spiritName);
            e.printStackTrace();
        }
    }

    public void registerSpecies(String id, SpiritSpecies species) {
        spiritSpeciesMap.put(id.toUpperCase(), species);
    }


    public static SpiritSpecies loadSpiritFromFile(File file) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);

        // The root key is the monster ID / name
        String monsterID = file.getName().replace(".yml", "").toLowerCase();

        // --- Spawn info ---
        var spawnSection = config.getConfigurationSection("spawn");
        String mobTypeStr = spawnSection.getString("mob-type", "ZOMBIE");
        EntityType entityType = EntityType.valueOf(mobTypeStr.toUpperCase());

        float size = (float) spawnSection.getDouble("size", 1);
        String displayName = spawnSection.getString("name", monsterID);

        String rarityStr = spawnSection.getString("rarity", "COMMON");
        Rarity rarity = Rarity.valueOf(rarityStr.replace("-", "_").toUpperCase());

        SpiritSpecies spirit = new SpiritSpecies(entityType, size, displayName, rarity);
        spirit.setId(file.getName().replace(".yml", ""));

        // --- Base stats ---
        var baseStats = config.getConfigurationSection("base-stats");
        for (StatType stat : StatType.values()) {
            String key = stat.name().replace("_", "-").toLowerCase();
            if (baseStats.contains(key)) {
                String value = baseStats.getString(key);
                if (value.contains("-")) {
                    String[] split = value.split("-");
                    int min = Integer.parseInt(split[0].trim());
                    int max = Integer.parseInt(split[1].trim());
                    spirit.setBaseStat(stat, min, max);
                } else {
                    int v = Integer.parseInt(value.trim());
                    spirit.setBaseStat(stat, v, v);
                }
            } else {
                Bukkit.getConsoleSender().sendMessage(Utils.tcc("&cMissing stat type: " + stat.name() + " for spirit " + monsterID));
            }
        }

        // --- Skills ---
        var skillsSection = config.getConfigurationSection("skills");
        if (skillsSection != null) {
            for (SkillType skill : SkillType.values()) {
                String key = skill.name().replace("_", "-").toLowerCase();
                if (skillsSection.contains(key)) {
                    String value = skillsSection.getString(key);
                    if (value.contains("-")) {
                        String[] split = value.split("-");
                        int min = Integer.parseInt(split[0].trim());
                        int max = Integer.parseInt(split[1].trim());
                        spirit.setBaseSkill(skill, min, max);
                    } else {
                        int v = Integer.parseInt(value.trim());
                        spirit.setBaseSkill(skill, v, v);
                    }
                }
            }
        }

        // --- Elements ---
        List<String> elementsList = spawnSection.getStringList("elements");
        for (String elementName : elementsList) {
            try {
                Element element = Element.valueOf(elementName.replace("-", "_").toUpperCase());
                spirit.getElements().add(element);
            } catch (IllegalArgumentException ignored) {
                Bukkit.getConsoleSender().sendMessage("Unknown element '" + elementName + "' in " + monsterID);
            }
        }

        // --- Spawn Conditions ---
        List<String> conditionsList = spawnSection.getStringList("conditions");
        for (String condName : conditionsList) {
            try {
                SpawnCondition condition = SpawnCondition.valueOf(condName.replace("-", "_").toUpperCase());
                spirit.addSpawnCondition(condition);
            } catch (IllegalArgumentException ignored) {
                Bukkit.getConsoleSender().sendMessage("Unknown spawn condition '" + condName + "' in " + monsterID);
            }
        }

        // --- Behaviors ---
        List<String> behaviorsList = spawnSection.getStringList("behaviors");
        for (String behaviorName : behaviorsList) {
            try {
                SpiritBehavior behavior = SpiritBehavior.valueOf(behaviorName.replace("-", "_").toUpperCase());
                spirit.addBehavior(behavior);
            } catch (IllegalArgumentException ignored) {
                Bukkit.getConsoleSender().sendMessage("Unknown behavior '" + behaviorName + "' in " + monsterID);
            }
        }

        // --- TODO: Drops ---
        // Can be added here later.
        ConfigurationSection drops = config.getConfigurationSection("drops");
        for (String keys : drops.getKeys(false)) {
            String rarityString = keys.toUpperCase();
            try {
                Rarity rarityLevel = Rarity.valueOf(rarityString);
                List<ItemStack> items = (List<ItemStack>) drops.getList(keys);
                if (items == null) {
                    items = new ArrayList<>();
                }
                spirit.setDropsForRarity(rarityLevel, items);
            } catch (IllegalArgumentException ignored) {
                Bukkit.getConsoleSender().sendMessage("Unknown rarity '" + rarityString + "' in " + monsterID);
            }
        }

        return spirit;
    }

    public void saveSpiritSpecies(SpiritSpecies species) {
        File spiritsFolder = new File(main.getDataFolder(), "spirits");
        if (!spiritsFolder.exists()) spiritsFolder.mkdirs();

        File file = new File(spiritsFolder, species.getId() + ".yml");
        FileConfiguration config = YamlConfiguration.loadConfiguration(file);

        // Base stats
        for (StatType stat : StatType.values()) {
            Pair<Integer, Integer> range = species.getStatRange(stat);
            if (range != null) {
                String key = stat.name().replace("_", "-").toLowerCase();
                if (range.first().equals(range.second())) {
                    config.set("base-stats." + key, range.first());
                } else {
                    config.set("base-stats." + key, range.first() + "-" + range.second());
                }
            }
        }

        // Skills
        for (SkillType skill : SkillType.values()) {
            Pair<Integer, Integer> range = species.getSkillRange(skill);
            String key = skill.name().replace("_", "-").toLowerCase();
            if (range != null) {
                if (range.first().equals(0) && range.second().equals(0)) {
                    if (config.get("skills." + key) != null) {
                        Bukkit.getConsoleSender().sendMessage(Utils.tcc("&eSkill default range was 0 so removing it..."));
                        config.set("skills." + key, null);
                    }
                } else {
                    if (range.first().equals(range.second())) {
                        config.set("skills." + key, range.first());
                    } else {
                        config.set("skills." + key, range.first() + "-" + range.second());
                    }
                }
            } else {
                if (config.get("skills." + key) != null) {
                    Bukkit.getConsoleSender().sendMessage(Utils.tcc("&eSkill default range was 0 so removing it..."));
                    config.set("skills." + key, null);
                }
            }
        }

        // Spawn info
        config.set("spawn.mob-type", species.getEntityType().name());
        config.set("spawn.size", species.getSize());
        config.set("spawn.name", species.getName());
        if (!species.getElements().isEmpty()) {
            List<String> elementStrings = species.getElements().stream()
                    .map(e -> e.name().replace("_", "-"))
                    .toList();
            config.set("spawn.elements", elementStrings);
        }

        config.set("spawn.rarity", species.getRarity().name().replace("_", "-"));

        // Spawn conditions
        if (!species.getSpawnConditions().isEmpty()) {
            List<String> conditions = species.getSpawnConditions().stream()
                    .map(c -> c.name().replace("_", "-"))
                    .toList();
            config.set("spawn.conditions", conditions);
        }

        // Behaviors
        if (!species.getBehaviors().isEmpty()) {
            List<String> behaviors = species.getBehaviors().stream()
                    .map(b -> b.name().replace("_", "-"))
                    .toList();
            config.set("spawn.behaviors", behaviors);
        }

        // Drops
        for (Rarity rarity : Rarity.values()) {
            List<ItemStack> items = species.getDropsForRarity(rarity);
            if (items != null && !items.isEmpty()) {
                config.set("drops." + rarity.name().replace("_", "-").toLowerCase(), items);
            } else {
                config.set("drops." + rarity.name().replace("_", "-").toLowerCase(), new HashMap<>());
            }

        }

        // Save the file
        try {
            config.save(file);
            Bukkit.getLogger().info("Saved spirit species: " + species.getId());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


}
