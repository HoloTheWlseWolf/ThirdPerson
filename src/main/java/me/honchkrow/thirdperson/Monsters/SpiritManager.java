package me.honchkrow.thirdperson.Monsters;

import com.destroystokyo.paper.entity.ai.VanillaGoal;
import it.unimi.dsi.fastutil.Pair;
import lombok.Getter;
import me.honchkrow.thirdperson.Monsters.pathfinders.SpiritGoalUnconscious;
import me.honchkrow.thirdperson.Monsters.pathfinders.SpiritLookGoal;
import me.honchkrow.thirdperson.Monsters.pathfinders.SpiritWanderGoal;
import me.honchkrow.thirdperson.ThirdPerson;
import me.honchkrow.thirdperson.items.ItemModifier;
import me.honchkrow.thirdperson.items.KingdomsItemType;
import me.honchkrow.thirdperson.mysql.DB;
import me.honchkrow.thirdperson.mysql.DatabaseColumn;
import me.honchkrow.thirdperson.mysql.DatabaseTable;
import me.honchkrow.thirdperson.serialization.Serializers;
import me.honchkrow.thirdperson.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.sql.SQLException;
import java.util.*;
import java.util.jar.JarFile;

public class SpiritManager {

    private final ThirdPerson main = ThirdPerson.getInstance();
    @Getter
    private final Set<String> dirtyMonsters = new HashSet<>();

    @Getter
    private final Map<String, SpiritSpecies> spiritSpeciesMap = new HashMap<>();

    @Getter
    private final Map<String, Spirit> spirits = new HashMap<>();



    private final long DATABASE_UPDATE_INTERVAL = 10; //seconds

    private final NamespacedKey spiritUUIDKey;

    public SpiritManager() {
        spiritUUIDKey = new NamespacedKey(main, "SPIRIT-ID");
        setupSpiritsFolder();
        Bukkit.getScheduler().runTaskTimer(main, run -> {
            asyncCleanDirtySpiritsToDatabase();
        }, DATABASE_UPDATE_INTERVAL * 20, DATABASE_UPDATE_INTERVAL * 20);
    }

    public Spirit getSpirit(Entity entity){
        PersistentDataContainer container = entity.getPersistentDataContainer();
        String spiritID = container.get(spiritUUIDKey, PersistentDataType.STRING);
        return spirits.get(spiritID);
    }

    public boolean isSpirit(Entity entity){
        PersistentDataContainer container = entity.getPersistentDataContainer();
        return container.has(spiritUUIDKey);
    }


    public Entity spawnSpirit(Spirit spirit, Location loc) {
        assert spirit.getSpiritSpecies().getEntityType().getEntityClass() != null;
        Mob spawned = (Mob) loc.getWorld().spawn(loc,
                spirit.getSpiritSpecies().getEntityType().getEntityClass(),
                entity -> {
                    ((Mob)entity).getAttribute(Attribute.SCALE).setBaseValue((double) spirit.getSize());
                }
        );
        Bukkit.getMobGoals().removeAllGoals(spawned);
        Bukkit.getMobGoals().addGoal(spawned, 0, new SpiritGoalUnconscious<>(spawned, spirit, loc));
        Bukkit.getMobGoals().addGoal(spawned, 1, new SpiritWanderGoal<>(spawned, spirit));
        Bukkit.getMobGoals().addGoal(spawned, 1, new SpiritLookGoal<>(spawned, spirit));
        spirit.setBukkitEntity(spawned);
        String speciesName = "&a&l" + spirit.getSpiritSpecies().getName();
        main.getClassManager().getHologramManager().createNewNameTag(loc, spawned, speciesName, "&7Level. " + spirit.getLevel());
        spawned.getPersistentDataContainer().set(spiritUUIDKey, PersistentDataType.STRING, spirit.getSpiritUUID());
        return spawned;
    }

    public Spirit createFreshSpiritData(SpiritSpecies species, int level) {
        String uuid = getRandomMonsterUUID();
        StatWrapper stats = new StatWrapper();
        stats.rollBaseStats(species);
        stats.calculateMaxStats(level);
        stats.resetAllCurrentStats();
        Spirit spirit = new Spirit(species, uuid, stats);
        spirit.setLevel(level);
        spirit.setName(spirit.getName());
        spirits.put(uuid, spirit);
        return spirit;
    }

    public void loadSpirit(Map<DatabaseColumn, Object> queriedResults) {
        String ownerUUID = (String) queriedResults.get(DatabaseColumn.OWNER_UUID);
        String monsterUUID = (String) queriedResults.get(DatabaseColumn.MONSTER_ID);
        String speciesID = (String) queriedResults.get(DatabaseColumn.SPECIES);
        String name = (String) queriedResults.get(DatabaseColumn.MONSTER_NAME);
        int level = (int) queriedResults.get(DatabaseColumn.LEVEL);
        int exp = (int) queriedResults.get(DatabaseColumn.EXP);
        int health = (int) queriedResults.get(DatabaseColumn.HEALTH);
        String personality = (String) queriedResults.get(DatabaseColumn.PERSONALITY);
        String inventoryBinary = (String) queriedResults.get(DatabaseColumn.INVENTORY);
        ItemStack[] inventoryContents = Serializers.deserializeItems(inventoryBinary);
        int size = (int) queriedResults.get(DatabaseColumn.SIZE);
        String statsCompactString = (String) queriedResults.get(DatabaseColumn.STATS);
        StatWrapper statWrapper = StatWrapper.fromCompactString(statsCompactString);
        int bondExp = (int) queriedResults.get(DatabaseColumn.TRAINER_BOND_EXP);

        Spirit spirit = new Spirit(getSpecies(speciesID), monsterUUID, statWrapper);
        spirit.setOwnerUUID(ownerUUID);
        spirit.setName(name);
        spirit.setLevel(level);
        spirit.setExp(exp);
        spirit.setCurrentHealth(health);
        spirit.setBehavior(SpiritBehavior.valueOf(personality));
        spirit.setSize(size);
        spirit.loadInventory(inventoryContents);

        spirits.put(monsterUUID, spirit);

    }

    public void loadAllSpiritsFromMysql() {
        try {
            List<Map<DatabaseColumn, Object>> allSpiritQueries =
                    DB.sendMultiLineQuery(DatabaseTable.MONSTERS, new DatabaseColumn[]{DatabaseColumn.ALL});
            for (Map<DatabaseColumn, Object> monsterData : allSpiritQueries) {
                loadSpirit(monsterData);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void asyncCleanDirtySpiritsToDatabase() {
        Bukkit.getScheduler().runTaskAsynchronously(main, run -> {
            int amount = 0;
            List<String> cleanedSpirits = new ArrayList<>();
            for (String id : dirtyMonsters) {
                Spirit spirit = spirits.get(id);
                if (spirit != null) {
                    try {
                        saveSpiritInMysql(spirit);
                        cleanedSpirits.add(id);
                        amount++;
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                }
            }
            cleanedSpirits.forEach(dirtyMonsters::remove);
            Bukkit.getConsoleSender().sendMessage(Utils.tcc(
                    "&aSuccessfully saved &7" + amount
                            + " &aspirits to the database with &7" + dirtyMonsters.size() + " &afailures."));
        });
    }

    public String getRandomMonsterUUID() {
        UUID uuid = UUID.randomUUID();
        while (spirits.containsKey(uuid.toString())) {
            uuid = UUID.randomUUID();
        }
        return uuid.toString();
    }

    public boolean isSpiritEntity(Entity ent) {
        PersistentDataContainer container = ent.getPersistentDataContainer();
        assert spiritUUIDKey != null;
        if (container.has(spiritUUIDKey)) {
            return true;
        }
        return false;
    }

    public void saveSpiritInMysql(Spirit spirit) throws SQLException {
        String owner = spirit.getOwnerUUID();
        ItemStack[] inventoryContents = spirit.getInventory().getContents();
        String binaryInventory = Serializers.serializeItems(inventoryContents);
        int monsterID = DB.sendInsert(DatabaseTable.MONSTERS, true,
                spirit.getSpiritUUID(), // Monster ID
                owner, //Owner Uuid
                spirit.getSpiritSpeciesID(), //Species ID
                spirit.getName(), //Custom Name
                spirit.getLevel(), // Spirit Level
                spirit.getExp(), //EXp
                spirit.getCurrentHealth(), //HP
                binaryInventory, // Inventory
                spirit.getBehavior(), // Personality
                spirit.getSize(), // Size
                0,
                spirit.getStats().toCompactString());// Stat values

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
                //Just in case the files needed automatic additions, lets re save the files
                saveSpiritSpecies(species);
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

        try (InputStream in = main.getResource("spirits/do-not-delete.yml")) {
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
        SpiritSpecies spirit = loadSpiritFromFile(targetFile);
        registerSpecies(spirit.getId(), spirit);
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
                spirit.setBaseStat(stat, 5, 10);
                Bukkit.getConsoleSender().sendMessage(Utils.tcc("&cMissing stat type: " + stat.name() + " for spirit " + monsterID + " | writing default values."));
            }
        }
        var dietRestrictions = config.getConfigurationSection("diet");
        if (dietRestrictions != null) {
            for (String food : dietRestrictions.getKeys(false)) {
                KingdomsItemType kingdomsItemType = KingdomsItemType.valueOf(food);
                var conditions = dietRestrictions.getConfigurationSection(food);
                List<Pair<ItemModifier, Object>> foodConditionList = new ArrayList<>();
                for (String modifier : conditions.getKeys(false)) {
                    ItemModifier itemModifier = ItemModifier.valueOf(modifier);
                    Pair<ItemModifier, Object> pair = Pair.of(itemModifier, conditions.get(modifier));
                    foodConditionList.add(pair);
                }
                spirit.getDiet().addFood(kingdomsItemType, foodConditionList.toArray(new Pair[0]));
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

        for (KingdomsItemType dietItem : species.getDiet().getFoodsInDiet()){
            for (Pair<ItemModifier, Object> pair : species.getDiet().getRequirementsForFood(dietItem)){
                config.set("diet." + dietItem.toString() + "." + pair.left().toString(), pair.right());
            }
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
