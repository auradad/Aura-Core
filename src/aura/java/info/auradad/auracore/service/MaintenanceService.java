package info.auradad.auracore.service;

import info.auradad.auracore.AuraCorePlugin;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public final class MaintenanceService {
    private final AuraCorePlugin plugin;
    private boolean enabled;
    private String bypassPermission;
    private boolean kickOnlinePlayers;
    private boolean blockChat;
    private boolean blockCommands;

    public MaintenanceService(AuraCorePlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        enabled = plugin.getConfig().getBoolean("maintenance.enabled", false);
        bypassPermission = plugin.getConfig().getString("maintenance.bypass-permission", "auracore.maintenance.bypass");
        kickOnlinePlayers = plugin.getConfig().getBoolean("maintenance.kick-online-players", true);
        blockChat = plugin.getConfig().getBoolean("maintenance.block-chat", true);
        blockCommands = plugin.getConfig().getBoolean("maintenance.block-commands", true);
    }

    public boolean enabled() { return enabled; }
    public String bypassPermission() { return bypassPermission; }
    public boolean blockChat() { return blockChat; }
    public boolean blockCommands() { return blockCommands; }

    public void toggle() {
        setEnabled(!enabled, true);
    }

    public void setEnabled(boolean state, boolean announce) {
        enabled = state;
        plugin.getConfig().set("maintenance.enabled", enabled);
        plugin.saveConfig();

        if (announce) {
            var message = plugin.msg().raw(enabled
                    ? plugin.getConfig().getString("maintenance.broadcast-enabled", "<yellow>Maintenance mode is now enabled.")
                    : plugin.getConfig().getString("maintenance.broadcast-disabled", "<green>Maintenance mode is now disabled."));
            Bukkit.getOnlinePlayers().forEach(player -> player.sendMessage(message));
            Bukkit.getConsoleSender().sendMessage(message);
        }

        if (enabled && kickOnlinePlayers) {
            String kickMessage = plugin.getConfig().getString("maintenance.kick-message", "<red>The server is currently under maintenance.");
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (!canBypass(player)) player.kick(plugin.msg().raw(kickMessage));
            }
        }
    }

    public boolean canBypass(Player player) {
        return player.hasPermission(bypassPermission) || player.hasPermission("auracore.admin");
    }
}
