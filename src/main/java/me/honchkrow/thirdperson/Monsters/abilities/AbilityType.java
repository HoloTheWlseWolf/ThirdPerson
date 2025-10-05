package me.honchkrow.thirdperson.Monsters.abilities;

import lombok.Getter;
import me.honchkrow.thirdperson.Monsters.abilities.types.Dash;

public enum AbilityType {

    DASH(Dash.class);

    @Getter
    private Class<? extends Ability> clazz;

    AbilityType(Class<? extends Ability> clazz){
        this.clazz = clazz;
    }




}
