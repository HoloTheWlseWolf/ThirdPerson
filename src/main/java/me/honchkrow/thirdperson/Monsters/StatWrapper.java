package me.honchkrow.thirdperson.Monsters;

import it.unimi.dsi.fastutil.Pair;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class StatWrapper {


    public Map<StatType, Integer> maxStats = new HashMap<>();
    public Map<StatType, Integer> currentStats = new HashMap<>();
    public Map<StatType, Integer> statRolls = new HashMap<>();
    public Map<StatType, Integer> baseStats = new HashMap<>();

    public StatWrapper(){

    }
    public void rollBaseStats(SpiritSpecies species){
        for (StatType stat : StatType.values()){
            Pair<Integer, Integer> statRange = species.getStatRange(stat);
            int roll = ThreadLocalRandom.current().nextInt(statRange.left(), statRange.right() + 1);
            baseStats.put(stat, roll);
        }
    }
    public void calculateMaxStats(int level){
        int timesToApplyBaseStats = (int) Math.floor((double) level / 10) + 1;
        for (StatType stat : StatType.values()){
            int rollsIntoStat = statRolls.getOrDefault(stat, 0);
            int statBonus = stat.getUpgradeAmount() * rollsIntoStat;
            int baseStatTotal = baseStats.get(stat) * timesToApplyBaseStats;
            int statTotal = baseStatTotal + statBonus;
            maxStats.put(stat, statTotal);
        }
    }
    public void resetAllCurrentStats(){
        for (StatType type : StatType.values()){
            currentStats.put(type, maxStats.get(type));

        }
        currentStats.put(StatType.FORTITUDE, 0);
    }

    public void addStatRoll(StatType type, int amount){
        statRolls.put(type, statRolls.get(type) + amount);
    }
    public void addCurrentStat(StatType type, int amount){
        currentStats.put(type, currentStats.get(type) + amount);
    }
    public void setCurrentStat(StatType type, int amount){
        currentStats.put(type, amount);
    }
    public void removeCurrentStat(StatType type, int amount){
        currentStats.put(type, currentStats.get(type) - amount);
    }

    public int getBaseStat(StatType type){
        return baseStats.get(type);
    }
    public int getMaxStat(StatType type){
        return maxStats.get(type);
    }
    public int getCurrentStat(StatType type){
        return currentStats.get(type);
    }
    public int getStatRolls(StatType type){
        return statRolls.get(type);
    }

    public String toCompactString() {
        StringBuilder sb = new StringBuilder();

        sb.append("maxStats:");
        appendMap(sb, maxStats);
        sb.append("|currentStats:");
        appendMap(sb, currentStats);
        sb.append("|statRolls:");
        appendMap(sb, statRolls);
        sb.append("|baseStats:");
        appendMap(sb, baseStats);

        return sb.toString();
    }

    private void appendMap(StringBuilder sb, Map<StatType, Integer> map) {
        boolean first = true;
        for (Map.Entry<StatType, Integer> entry : map.entrySet()) {
            if (!first) sb.append(",");
            sb.append(entry.getKey().name()).append("=").append(entry.getValue());
            first = false;
        }
    }

    public static StatWrapper fromCompactString(String data) {
        StatWrapper wrapper = new StatWrapper();

        String[] sections = data.split("\\|");
        for (String section : sections) {
            String[] parts = section.split(":", 2);
            if (parts.length != 2) continue;

            String mapName = parts[0];
            String mapData = parts[1];

            Map<StatType, Integer> targetMap;
            switch (mapName) {
                case "maxStats": targetMap = wrapper.maxStats; break;
                case "currentStats": targetMap = wrapper.currentStats; break;
                case "statRolls": targetMap = wrapper.statRolls; break;
                case "baseStats": targetMap = wrapper.baseStats; break;
                default: continue;
            }

            if (!mapData.isEmpty()) {
                String[] entries = mapData.split(",");
                for (String entry : entries) {
                    String[] kv = entry.split("=");
                    if (kv.length == 2) {
                        targetMap.put(StatType.valueOf(kv[0]), Integer.parseInt(kv[1]));
                    }
                }
            }
        }

        return wrapper;
    }


}
