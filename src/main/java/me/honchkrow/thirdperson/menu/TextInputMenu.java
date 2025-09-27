package me.honchkrow.thirdperson.menu;

import lombok.Getter;
import me.honchkrow.thirdperson.ThirdPerson;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.function.Consumer;

public abstract class TextInputMenu {

    @Getter
    protected Menu parentMenu;

    @Getter
    protected Player owner;

    protected ThirdPerson main = ThirdPerson.getInstance();

    public TextInputMenu(Menu parentMenu, Player owner){
        this.parentMenu = parentMenu;
        this.owner = owner;
    }

    public abstract void onSignUpdate(String text);

}
