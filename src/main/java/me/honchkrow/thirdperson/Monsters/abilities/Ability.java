package me.honchkrow.thirdperson.Monsters.abilities;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;
import org.bukkit.entity.Entity;

import javax.annotation.Nullable;

public abstract class Ability {


    protected final Entity self;



    public Ability(Entity self){
        this.self = self;
    }

    public void useAbility(){

    }



}
