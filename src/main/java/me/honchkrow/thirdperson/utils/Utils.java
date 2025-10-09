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

    public static String formatEnumName(String input) {
        if (input == null || input.isEmpty()) return input;

        String[] words = input.toLowerCase().replace('_', ' ').split(" ");
        StringBuilder result = new StringBuilder();

        for (String word : words) {
            if (!word.isEmpty()) {
                result.append(Character.toUpperCase(word.charAt(0)))
                        .append(word.substring(1))
                        .append(' ');
            }
        }

        return result.toString().trim();
    }
    public static double round(double value, int places) {
        if (places < 0) throw new IllegalArgumentException();
        double scale = Math.pow(10, places);
        return Math.round(value * scale) / scale;
    }

}
