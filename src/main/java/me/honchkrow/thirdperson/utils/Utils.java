package me.honchkrow.thirdperson.utils;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;

public class Utils {


    public static String tcc(String string, char character){
        return ChatColor.translateAlternateColorCodes(character, string);
    }
    public static String tcc(String string){
        return ChatColor.translateAlternateColorCodes('&', string);
    }

}
