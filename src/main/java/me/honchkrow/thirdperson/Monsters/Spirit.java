package me.honchkrow.thirdperson.Monsters;

import lombok.Getter;
import lombok.Setter;
import me.honchkrow.thirdperson.ThirdPerson;
import me.honchkrow.thirdperson.player.KingdomPlayer;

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
    private Integer spiritUUID;
    @Getter
    private String ownerUUID;

    @Getter
    private int level = 1;

    @Getter
    private int exp = 0;


    private final Map<StatType, Integer> statMap = new HashMap<>();




    public Spirit(String spiritSpeciesID, int spiritID){
        this.spiritSpeciesID = spiritSpeciesID;
        this.spiritUUID = spiritID;
        spiritSpecies = main.getClassManager().getSpiritManager().getSpecies(spiritSpeciesID);
    }
    public Spirit(String spiritSpeciesID){
        this.spiritSpeciesID = spiritSpeciesID;
        this.spiritUUID = 0;
        spiritSpecies = main.getClassManager().getSpiritManager().getSpecies(spiritSpeciesID);
    }

    public void setOwnerUUID(String uuid){
        ownerUUID = uuid;
        markDirty();
    }



    public void markDirty(){
        main.getClassManager().getSpiritManager().getDirtyMonsters().remove(this);
        main.getClassManager().getSpiritManager().getDirtyMonsters().add(this);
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
