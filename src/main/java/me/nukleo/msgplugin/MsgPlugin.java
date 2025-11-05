package me.nukleo.msgplugin;

import me.nukleo.msgplugin.commands.MsgCommand;
import me.nukleo.msgplugin.commands.ReloadCommand;
import me.nukleo.msgplugin.commands.ReplyCommand;
import me.nukleo.msgplugin.commands.SocialSpyCommand;
import me.nukleo.msgplugin.listeners.OnLogoutListener;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class MsgPlugin extends JavaPlugin {
    private File playerFile;
    private final Set<UUID> socialSpyPlayers = new HashSet<>();
    @Override
    public void onEnable() {
        playerFile = new File(getDataFolder(), "playerdata.yml");
        if (!playerFile.exists()) {
            saveResource("playerdata.yml", false);
        }
        saveDefaultConfig();
        getCommand("msg").setExecutor(new MsgCommand(this, playerFile));
        getCommand("reply").setExecutor(new ReplyCommand(this, playerFile));
        getCommand("msgreload").setExecutor(new ReloadCommand(this));
        getCommand("socialspy").setExecutor(new SocialSpyCommand(this));
        getServer().getPluginManager().registerEvents(new OnLogoutListener(this, playerFile),this);
    }

    public boolean hasSocialSpy(UUID uuid) {
        return socialSpyPlayers.contains(uuid);
    }

    public void enableSocialSpy(UUID uuid) {
        socialSpyPlayers.add(uuid);
    }

    public void disableSocialSpy(UUID uuid) {
        socialSpyPlayers.remove(uuid);
    }

    public void notifySocialSpy(Player sender, Player target, String message) {
        String spyMessage = getConfig().getString("messaggi.spy.format", "&7[Spy] %player% -> %target%: %message%");
        spyMessage = spyMessage.replace("%player%", sender.getName());
        spyMessage = spyMessage.replace("%target%", target.getName());
        spyMessage = spyMessage.replace("%message%", message);
        String coloredMessage = ChatColor.translateAlternateColorCodes('&', spyMessage);
        for (UUID uuid : socialSpyPlayers) {
            if (uuid.equals(sender.getUniqueId()) || uuid.equals(target.getUniqueId())) {
                continue;
            }
            Player spy = Bukkit.getPlayer(uuid);
            if (spy != null && spy.isOnline()) {
                spy.sendMessage(coloredMessage);
            }
        }
    }
}
