package com.example.customcommands;

import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public class CustomCommands extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        for (String name : new String[]{"discord", "rules", "info", "cc"}) {
            PluginCommand pc = getCommand(name);
            if (pc != null) {
                pc.setExecutor(this);
            }
        }
        getLogger().info("CustomCommands включён!");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        String name = cmd.getName().toLowerCase();

        if (name.equals("cc")) {
            if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
                if (!sender.hasPermission("customcommands.admin")) {
                    sender.sendMessage(ChatColor.RED + "Нет прав.");
                    return true;
                }
                reloadConfig();
                sender.sendMessage(ChatColor.GREEN + "Конфиг перезагружен.");
                return true;
            }
            sender.sendMessage(ChatColor.YELLOW + "Использование: /cc reload");
            return true;
        }

        List<String> messages = getConfig().getStringList("commands." + name + ".messages");
        if (messages.isEmpty()) {
            sender.sendMessage(ChatColor.RED + "Команда не настроена в config.yml");
            return true;
        }

        String playerName = sender.getName();
        String displayName = sender instanceof Player
                ? ((Player) sender).getDisplayName() : sender.getName();
        String world = sender instanceof Player
                ? ((Player) sender).getWorld().getName() : "-";
        String online = String.valueOf(getServer().getOnlinePlayers().size());

        for (String line : messages) {
            String msg = ChatColor.translateAlternateColorCodes('&', line)
                    .replace("%player%", playerName)
                    .replace("%displayname%", displayName)
                    .replace("%world%", world)
                    .replace("%online%", online);
            sender.sendMessage(msg);
        }

        if (sender instanceof Player) {
            String soundName = getConfig().getString("commands." + name + ".sound", "none");
            if (!soundName.equalsIgnoreCase("none")) {
                try {
                    Sound s = Sound.valueOf(soundName.toUpperCase());
                    ((Player) sender).playSound(((Player) sender).getLocation(), s, 1f, 1f);
                } catch (IllegalArgumentException ignored) {}
            }
        }

        return true;
    }
}
