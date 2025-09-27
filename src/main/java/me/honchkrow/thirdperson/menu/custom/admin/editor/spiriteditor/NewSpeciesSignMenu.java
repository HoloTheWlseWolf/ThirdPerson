package me.honchkrow.thirdperson.menu.custom.admin.editor.spiriteditor;

import me.honchkrow.thirdperson.menu.Menu;
import me.honchkrow.thirdperson.menu.TextInputMenu;
import org.bukkit.entity.Player;

public class NewSpeciesSignMenu extends TextInputMenu {
    public NewSpeciesSignMenu(Menu parentMenu, Player owner) {
        super(parentMenu, owner);
    }

    @Override
    public void onSignUpdate(String text) {
        main.getClassManager().getSpiritManager().createSpiritConfig(text);
        main.getClassManager().getMenuManager().openMenu(owner, parentMenu);
        parentMenu.addItems();
    }
}
