package me.honchkrow.thirdperson.monsters;

import lombok.Getter;
import lombok.Setter;
import me.honchkrow.thirdperson.ThirdPerson;

import java.util.HashMap;
import java.util.Map;

public class Spirit {


    private final ThirdPerson main = ThirdPerson.getInstance();
    @Getter
    private String spiritSpeciesID;
    @Getter
    private SpiritSpecies spiritSpecies;
    /**
     * This is the ID to correlate with the unique id stored in the database
     */
    @Getter
    private String spiritUUID;
    @Getter
    @Setter
    private String ownerUUID;

    @Getter
    @Setter
    private int currentHealth = 10;

    @Getter
    @Setter
    private SpiritBehavior behavior;

    @Getter
    @Setter
    private int level = 1;

    @Getter
    @Setter
    private int size  = 1;

    @Getter
    @Setter
    private int exp = 0;

    @Getter
    @Setter
    private String name;

    private final Map<StatType, Integer> statMap = new HashMap<>();




    public Spirit(SpiritSpecies spiritSpecies, String spiritID){
        this.spiritSpecies = spiritSpecies;
        this.spiritSpeciesID = spiritSpecies.getId();

        this.spiritUUID = spiritID;
    }

    public void markDirty(){
        main.getClassManager().getSpiritManager().getDirtyMonsters().add(spiritUUID);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Spirit)) return false;
        Spirit spirit = (Spirit) o;
        return spiritUUID.equals(spirit.spiritUUID);
    }

    @Override
    public int hashCode() {
        return spiritUUID.hashCode();
    }

}
