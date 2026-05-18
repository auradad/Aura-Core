package info.auradad.auracore.listener;

import info.auradad.auracore.AuraCorePlugin;
import info.auradad.auracore.service.MaintenanceService;
import io.papermc.paper.event.player.AsyncChatEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerLoginEvent;

import java.util.List;

public final class MaintenanceListener implements Listener {
    private final AuraCorePlugin plugin;
    private final MaintenanceService maintenance;

    public MaintenanceListener(AuraCorePlugin plugin, MaintenanceService maintenance) {
        this.plugin = plugin;
        this.maintenance = maintenance;
    }

    @SuppressWarnings("deprecation") // PlayerLoginEvent is kept here so permission-based bypass checks work before the player fully joins.
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onLogin(PlayerLoginEvent event) {
        if (!maintenance.enabled()) return;
        if (maintenance.canBypass(event.getPlayer())) return;

        String message = plugin.getConfig().getString("maintenance.kick-message", "<red>The server is currently under maintenance.");
        event.disallow(PlayerLoginEvent.Result.KICK_OTHER, plugin.msg().raw(message));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        if (!maintenance.enabled() || !maintenance.blockCommands()) return;
        if (maintenance.canBypass(event.getPlayer())) return;

        String root = event.getMessage().split(" ")[0].toLowerCase();
        List<String> allowed = plugin.getConfig().getStringList("maintenance.allowed-commands");
        if (allowed.stream().map(command -> command.startsWith("/") ? command.toLowerCase() : "/" + command.toLowerCase()).anyMatch(root::equals)) return;

        event.setCancelled(true);
        event.getPlayer().sendMessage(plugin.msg().raw(plugin.getConfig().getString("maintenance.command-blocked", "<red>Commands are disabled during maintenance.")));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onChat(AsyncChatEvent event) {
        if (!maintenance.enabled() || !maintenance.blockChat()) return;
        if (maintenance.canBypass(event.getPlayer())) return;

        event.setCancelled(true);
        event.getPlayer().sendMessage(plugin.msg().raw(plugin.getConfig().getString("maintenance.chat-blocked", "<red>Chat is disabled during maintenance.")));
    }
}
