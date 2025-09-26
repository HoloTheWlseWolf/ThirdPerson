package me.honchkrow.thirdperson.holograms;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.protocol.entity.type.EntityTypes;
import com.github.retrooper.packetevents.util.Vector3f;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSetPassengers;
import io.github.retrooper.packetevents.util.SpigotConversionUtil;
import lombok.Getter;
import lombok.Setter;
import me.honchkrow.thirdperson.ThirdPerson;
import me.honchkrow.thirdperson.utils.Utils;
import me.tofaa.entitylib.meta.display.AbstractDisplayMeta;
import me.tofaa.entitylib.meta.display.TextDisplayMeta;
import me.tofaa.entitylib.wrapper.WrapperEntity;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.*;

public class HologramLine {

    private final int RENDER_DISTANCE = 10; // IN BLOCKS AWAY
    private double verticalOffset;
    @Getter
    private String text = "";
    @Getter
    private int entityID;
    @Getter
    private Integer parentEntityID;
    @Getter
    private Hologram parentHologram;
    @Getter
    private Location loc;

    private Vector3f scale = new Vector3f(1, 1, 1);

    private WrapperEntity entity;
    private TextDisplayMeta meta;

    public HologramLine(int id, Location loc, String text, double verticalOffset, Integer parentEntityID, Hologram parentHologram) {
        this.text = text;
        this.verticalOffset = verticalOffset;
        this.parentHologram = parentHologram;
        this.parentEntityID = parentEntityID;
        this.entityID = id;
        this.loc = loc;
        createHologram();
    }
    private void createHologram(){
        entity = new WrapperEntity(entityID, EntityTypes.TEXT_DISPLAY);
        meta = (TextDisplayMeta) entity.getEntityMeta();
        entity.spawn(SpigotConversionUtil.fromBukkitLocation(loc));
        meta.setBillboardConstraints(AbstractDisplayMeta.BillboardConstraints.CENTER);
        meta.setScale(scale);
    }

    public void showTo(Player... players) {
        for (Player player : players) {
            entity.addViewer(player.getUniqueId());
            if (parentEntityID != null) {
                sendMountPacket(player);
            }
        }
        meta.setText(Component.text(Utils.tcc(text)));
        meta.setTranslation(new Vector3f(0, (float) verticalOffset, 0));
    }


    public void sendMountPacket(Player player) {
        WrapperPlayServerSetPassengers mountPacket = new WrapperPlayServerSetPassengers(
                parentEntityID,
                new int[]{entityID}
        );
        PacketEvents.getAPI().getPlayerManager().sendPacket(player, mountPacket);
    }
    public void setText(String text){
        this.text = text;
        meta.setText(Component.text(Utils.tcc(text)));
    }


    public void remove(){
        entity.despawn();
        entity.remove();
    }
    public void removeLater(long later){
        Bukkit.getScheduler().runTaskLater(ThirdPerson.getInstance(), run -> {
            remove();
        }, later);
    }
}