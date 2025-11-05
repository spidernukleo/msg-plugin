package me.nukleo.msgplugin.commands;

import me.nukleo.msgplugin.MsgPlugin;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SocialSpyCommand implements CommandExecutor {
    private final MsgPlugin plugin;

    public SocialSpyCommand(MsgPlugin plugin) {
        this.plugin = plugin;
    }

    private String color(String message) {
        return ChatColor.translateAlternateColorCodes('&', message);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Comando solo per giocatori");
            return true;
        }
        Player player = (Player) sender;
        if (!player.hasPermission("msgplugin.socialspy")) {
            String message = plugin.getConfig().getString("messaggi.errori.no-perm", "&cNon hai il permesso per questo comando");
            player.sendMessage(color(message));
            return true;
        }

        if (plugin.hasSocialSpy(player.getUniqueId())) {
            plugin.disableSocialSpy(player.getUniqueId());
            String message = plugin.getConfig().getString("messaggi.spy.disabled", "&cHai disabilitato il social spy");
            player.sendMessage(color(message));
        } else {
            plugin.enableSocialSpy(player.getUniqueId());
            String message = plugin.getConfig().getString("messaggi.spy.enabled", "&aHai abilitato il social spy");
            player.sendMessage(color(message));
        }
        return true;
    }
}
