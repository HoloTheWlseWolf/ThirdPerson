package me.honchkrow.thirdperson.menu.custom.admin.editor.spiriteditor;

import me.honchkrow.thirdperson.Monsters.SpiritSpecies;
import me.honchkrow.thirdperson.menu.Menu;
import me.honchkrow.thirdperson.menu.TextInputMenu;
import me.honchkrow.thirdperson.utils.Utils;
import org.bukkit.entity.Player;

public class EditSpiritNameMenu extends TextInputMenu {

    private SpiritSpecies species;

    public EditSpiritNameMenu(Menu parentMenu, Player owner, SpiritSpecies species) {
        super(parentMenu, owner);
        this.species = species;
    }

    @Override
    public void onSignUpdate(String text) {
        species.setName(text);
        main.getClassManager().getMenuManager().openMenu(owner, parentMenu);
        owner.sendMessage(Utils.tcc("&aSuccessfully changed species name to [" + text + "&a]"));
        parentMenu.addItems();
    }
}
