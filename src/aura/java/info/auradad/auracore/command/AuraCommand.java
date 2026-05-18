package info.auradad.auracore.command;

import info.auradad.auracore.AuraCorePlugin;
import info.auradad.auracore.gui.AuraMenu;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;

public final class AuraCommand implements CommandExecutor, TabCompleter {
    private final AuraCorePlugin plugin;

    public AuraCommand(AuraCorePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("auracore.admin")) {
            plugin.msg().send(sender, "no-permission");
            return true;
        }
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            plugin.reloadAuraCore();
            plugin.msg().send(sender, "reload");
            return true;
        }
        if (args.length > 0 && args[0].equalsIgnoreCase("maintenance")) {
            plugin.maintenance().toggle();
            plugin.msg().send(sender, plugin.maintenance().enabled() ? "maintenance-on" : "maintenance-off");
            return true;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage(plugin.msg().raw("<gradient:#6d7cff:#9fd7ff><bold>AuraCore</bold></gradient> <dark_gray>»</dark_gray> <gray>/auracore reload <dark_gray>|</dark_gray> /auracore maintenance"));
            return true;
        }
        openPanel(player);
        return true;
    }

    private void openPanel(Player player) {
        AuraMenu menu = new AuraMenu(plugin.msg().raw(plugin.files().get("menus.yml").getString("admin-title", "<dark_gray>AuraCore Panel")), 5);
        menu.fillBorder();

        menu.set(11, AuraMenu.item(
                Material.COMPARATOR,
                plugin.msg().raw("<gradient:#78ffb2:#d6ffe8><bold>Reload Configuration</bold></gradient>"),
                List.of(
                        plugin.msg().raw("<gray>Reloads messages, menus, configs and announcers."),
                        plugin.msg().raw("<dark_gray>Action: <white>Safe live reload")
                ),
                true
        ), e -> {
            plugin.reloadAuraCore();
            player.sendMessage(plugin.msg().get("reload"));
            openPanel(player);
        });

        boolean maintenance = plugin.maintenance().enabled();
        menu.set(13, AuraMenu.item(
                maintenance ? Material.REDSTONE_TORCH : Material.LEVER,
                plugin.msg().raw(maintenance
                        ? "<gradient:#ff4d6d:#ffc2cc><bold>Maintenance Enabled</bold></gradient>"
                        : "<gradient:#7cff8b:#d8ffd8><bold>Maintenance Disabled</bold></gradient>"),
                List.of(
                        plugin.msg().raw("<gray>Blocks joins, commands and chat for regular players."),
                        plugin.msg().raw("<gray>Bypass: <white>auracore.maintenance.bypass"),
                        plugin.msg().raw("<dark_gray>Click to toggle immediately.")
                ),
                maintenance
        ), e -> {
            plugin.maintenance().toggle();
            player.sendMessage(plugin.msg().get(plugin.maintenance().enabled() ? "maintenance-on" : "maintenance-off"));
            openPanel(player);
        });

        long staff = Bukkit.getOnlinePlayers().stream().filter(p -> p.hasPermission("auracore.staff")).count();
        menu.set(15, AuraMenu.item(
                Material.PLAYER_HEAD,
                plugin.msg().raw("<gradient:#9fd7ff:#ffffff><bold>Online Staff</bold></gradient>"),
                List.of(
                        plugin.msg().raw("<gray>Online staff: <white>" + staff),
                        plugin.msg().raw("<gray>Total players: <white>" + Bukkit.getOnlinePlayers().size())
                )
        ), null);

        menu.set(29, AuraMenu.item(
                Material.BELL,
                plugin.msg().raw("<gradient:#ffe27a:#fff6c2><bold>Announcements</bold></gradient>"),
                List.of(
                        plugin.msg().raw("<gray>Supports MiniMessage, legacy colors,"),
                        plugin.msg().raw("<gray>hover text, clicks, titles and actionbars."),
                        plugin.msg().raw("<dark_gray>Use: <white>/announce send welcome")
                ),
                true
        ), null);

        menu.set(31, AuraMenu.item(
                Material.WRITABLE_BOOK,
                plugin.msg().raw("<gradient:#c7a6ff:#ffffff><bold>Staff Notes</bold></gradient>"),
                List.of(
                        plugin.msg().raw("<gray>SQLite-backed player notes."),
                        plugin.msg().raw("<dark_gray>Use: <white>/note view <player>")
                )
        ), null);

        menu.set(33, AuraMenu.item(
                Material.CLOCK,
                plugin.msg().raw("<gradient:#82ffe6:#ffffff><bold>Server Snapshot</bold></gradient>"),
                List.of(
                        plugin.msg().raw("<gray>Minecraft: <white>" + Bukkit.getMinecraftVersion()),
                        plugin.msg().raw("<gray>Bukkit: <white>" + Bukkit.getBukkitVersion())
                )
        ), null);

        menu.open(player);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return List.of("reload", "maintenance");
        return List.of();
    }
}
