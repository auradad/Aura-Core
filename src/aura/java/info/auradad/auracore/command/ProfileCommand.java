package info.auradad.auracore.command;

import info.auradad.auracore.AuraCorePlugin;
import info.auradad.auracore.gui.AuraMenu;
import info.auradad.auracore.model.StoredProfile;
import info.auradad.auracore.util.TimeText;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public final class ProfileCommand implements CommandExecutor, TabCompleter {
    private final AuraCorePlugin plugin;
    private final SimpleDateFormat format = new SimpleDateFormat("dd MMM yyyy, HH:mm");

    public ProfileCommand(AuraCorePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player viewer)) {
            plugin.msg().send(sender, "player-only");
            return true;
        }
        OfflinePlayer target = args.length == 0 ? viewer : Bukkit.getOfflinePlayer(args[0]);
        plugin.profiles().find(target).thenAccept(optional -> Bukkit.getScheduler().runTask(plugin, () -> {
            if (optional.isEmpty()) {
                plugin.msg().send(viewer, "unknown-player");
                return;
            }
            open(viewer, optional.get(), target.getPlayer());
        }));
        return true;
    }

    private void open(Player viewer, StoredProfile profile, Player online) {
        String title = plugin.files().get("menus.yml").getString("profile-title", "Profile: {player}").replace("{player}", profile.name());
        AuraMenu menu = new AuraMenu(plugin.msg().raw(title), 3);
        menu.fillBorder();
        menu.set(13, AuraMenu.item(Material.PLAYER_HEAD, Component.text(profile.name()), List.of(
                Component.text("Online: " + (online != null ? "Yes" : "No")),
                Component.text("First Seen: " + format.format(new Date(profile.firstSeen()))),
                Component.text("Last Seen: " + format.format(new Date(profile.lastSeen()))),
                Component.text("Tracked Playtime: " + TimeText.compact(profile.playtimeMs())),
                Component.text(online == null ? "World: Offline" : "World: " + online.getWorld().getName()),
                Component.text(online == null ? "Ping: Offline" : "Ping: " + online.getPing() + "ms")
        )), null);
        menu.open(viewer);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return Bukkit.getOnlinePlayers().stream().map(Player::getName).toList();
        return List.of();
    }
}
