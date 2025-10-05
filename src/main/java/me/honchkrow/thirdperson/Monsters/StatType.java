package me.honchkrow.thirdperson.Monsters;

import it.unimi.dsi.fastutil.Pair;
import lombok.Getter;

public enum StatType {

    HEALTH(13, "&aHP"),
    ATTACK(4, "&6ATK"),
    DEFENCE(3, "&eDEF"),
    SPEED(2, "&fSPD"),
    ABILITY_POWER(4, "&3AP"),
    MAGIC_RESIST(3, "&bMR"),
    CRIT_CHANCE(1, "&cCR"),
    CRIT_DAMAGE(5, "&cCD"),
    FORTITUDE(10, "&2FT");

    @Getter
    private int upgradeAmount;
    @Getter
    private String icon;

    StatType(int upgradeAmount, String icon){
        this.upgradeAmount = upgradeAmount;
        this.icon = icon;
    }


}
