package me.honchkrow.thirdperson.commands;

import me.honchkrow.thirdperson.ThirdPerson;
import me.honchkrow.thirdperson.menu.custom.MainMenu;
import me.honchkrow.thirdperson.menu.custom.admin.AdminMenu;
import me.honchkrow.thirdperson.player.ThirdPersonController;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class Commands implements CommandExecutor {

    private final ThirdPerson main = ThirdPerson.getInstance();

    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, String @NotNull [] args) {
        if (!(sender instanceof Player)) {
            return false;
        }
        Player p = (Player) sender;
        if (command.getName().equalsIgnoreCase("thirdperson")) {
            ThirdPersonController customPlayer = main.getClassManager().getPlayerManager().getCustomPlayer(p).getThirdPersonController();
            customPlayer.toggleThirdPersonMode();
            return true;
        }
        if (command.getName().equalsIgnoreCase("menu")){
            main.getClassManager().getMenuManager().openMenu(p, new MainMenu(p));
            return true;
        }
        if (command.getName().equalsIgnoreCase("adminmenu") && sender.isOp()){
            main.getClassManager().getMenuManager().openMenu(p, new AdminMenu(p));
            return true;
        }

        return false;

    }


}
