package info.auradad.auracore.command;

import info.auradad.auracore.AuraCorePlugin;
import info.auradad.auracore.gui.AuraMenu;
import info.auradad.auracore.model.StaffNote;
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
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;

public final class NoteCommand implements CommandExecutor, TabCompleter {
    private final AuraCorePlugin plugin;
    private final SimpleDateFormat format = new SimpleDateFormat("dd MMM yyyy HH:mm");

    public NoteCommand(AuraCorePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player staff)) {
            plugin.msg().send(sender, "player-only");
            return true;
        }
        if (!staff.hasPermission("auracore.notes")) {
            plugin.msg().send(sender, "no-permission");
            return true;
        }
        if (args.length < 1) {
            staff.sendMessage(Component.text("/note add <player> <note> | /note view <player> | /note remove <id>"));
            return true;
        }
        switch (args[0].toLowerCase()) {
            case "add" -> add(staff, args);
            case "view" -> view(staff, args);
            case "remove" -> remove(staff, args);
            default -> staff.sendMessage(Component.text("/note add <player> <note> | /note view <player> | /note remove <id>"));
        }
        return true;
    }

    private void add(Player staff, String[] args) {
        if (args.length < 3) {
            plugin.msg().send(staff, "usage-note-add");
            return;
        }
        OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
        String body = String.join(" ", Arrays.copyOfRange(args, 2, args.length));
        plugin.notes().add(target, staff, body).thenRun(() -> Bukkit.getScheduler().runTask(plugin, () -> {
            plugin.msg().send(staff, "note-added", Map.of("player", args[1]));
            plugin.webhook().send("Staff Note Added", staff.getName() + " added a note for " + args[1] + ": " + body);
        }));
    }

    private void view(Player staff, String[] args) {
        if (args.length < 2) {
            plugin.msg().send(staff, "usage-note-view");
            return;
        }
        OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
        plugin.notes().list(target).thenAccept(notes -> Bukkit.getScheduler().runTask(plugin, () -> openNotes(staff, args[1], notes)));
    }

    private void remove(Player staff, String[] args) {
        if (args.length < 2) {
            plugin.msg().send(staff, "usage-note-remove");
            return;
        }
        if (!staff.hasPermission("auracore.notes.remove")) {
            plugin.msg().send(staff, "no-permission");
            return;
        }
        long id;
        try {
            id = Long.parseLong(args[1]);
        } catch (NumberFormatException exception) {
            plugin.msg().send(staff, "usage-note-remove");
            return;
        }
        plugin.notes().remove(id).thenRun(() -> Bukkit.getScheduler().runTask(plugin, () -> plugin.msg().send(staff, "note-removed")));
    }

    private void openNotes(Player staff, String playerName, List<StaffNote> notes) {
        String title = plugin.files().get("menus.yml").getString("notes-title", "Notes: {player}").replace("{player}", playerName);
        AuraMenu menu = new AuraMenu(plugin.msg().raw(title), 6);
        menu.fillBorder();
        int slot = 10;
        for (StaffNote note : notes) {
            if (slot >= 44) break;
            if (slot % 9 == 8) slot += 2;
            menu.set(slot++, AuraMenu.item(Material.PAPER, Component.text("Note #" + note.id()), List.of(
                    Component.text("By: " + note.staffName()),
                    Component.text("At: " + format.format(new Date(note.createdAt()))),
                    Component.text(note.body())
            )), null);
        }
        menu.open(staff);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return List.of("add", "view", "remove");
        if (args.length == 2 && !args[0].equalsIgnoreCase("remove")) return Bukkit.getOnlinePlayers().stream().map(Player::getName).toList();
        return List.of();
    }
}
