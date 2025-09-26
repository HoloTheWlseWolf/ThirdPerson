package me.honchkrow.thirdperson.holograms;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.util.Vector3f;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSetPassengers;
import lombok.Getter;
import lombok.Setter;
import me.honchkrow.thirdperson.ThirdPerson;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.checkerframework.checker.units.qual.A;


import javax.annotation.Nullable;
import java.util.*;

public class Hologram {

    private double VERTICAL_OFFSET_AMOUNT = .3;

    private final List<String> lines = new ArrayList<>();
    private final List<HologramLine> hologramLines = new ArrayList<>();


    @Getter
    private final Set<Player> canBeSeenBy = new HashSet<>();
    private final Set<Player> currentlyViewing = new HashSet<>();

    @Getter
    @Setter
    private boolean globalHologram = true;

    private Location loc;
    @Getter
    private final UUID uuid;

    private Integer ownerID;

    public Hologram(UUID uuid, Location loc, double verticalOffset, Vector3f scale, @Nullable Integer ownerID, String... lines) {
        this.lines.addAll(List.of(lines));
        this.uuid = uuid;
        this.VERTICAL_OFFSET_AMOUNT = verticalOffset;
        this.ownerID = ownerID;
        this.loc = loc;
        createLines();
        for (Player player : loc.getWorld().getPlayers()){
            showToPlayer(player);
        }
    }

    public void createLines() {
        int line = 0;
        Integer parentEntityID = ownerID;
        for (String string : lines) {
            HologramLine hologramLine = createLine(line, string, parentEntityID);
            parentEntityID = hologramLine.getEntityID();
            line++;
        }
    }

    public HologramLine createLine(int line, String text, Integer parentEntityID) {
        int id = ThirdPerson.getInstance().getClassManager().getHologramManager().getNextHologramID();
        if (text != null) {
            HologramLine hologramLine = new HologramLine(id, loc, text, VERTICAL_OFFSET_AMOUNT * (line + 1), parentEntityID,this);
            hologramLines.add(hologramLine);
            return hologramLine;
        }
        return null;
    }

    public void remove(){
        for (HologramLine line : hologramLines) {
            line.remove();
            ThirdPerson.getInstance().getClassManager().getHologramManager().getHolograms().remove(uuid);
        }
    }
    public void removeLater(long later){
        for (HologramLine line : hologramLines) {
            line.removeLater(later);
            ThirdPerson.getInstance().getClassManager().getHologramManager().getHolograms().remove(uuid);
        }
    }

    public void showToPlayer(Player... players) {
        for (HologramLine line : hologramLines) {
            line.showTo(players);
        }
    }


}
