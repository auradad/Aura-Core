package info.auradad.auracore.command;

import info.auradad.auracore.AuraCorePlugin;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public final class AnnounceCommand implements CommandExecutor, TabCompleter {
    private final AuraCorePlugin plugin;

    public AnnounceCommand(AuraCorePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("auracore.announce")) {
            plugin.msg().send(sender, "no-permission");
            return true;
        }
        if (args.length == 0) {
            sender.sendMessage("/announce send <id> | /announce create <id> <message> | /announce delete <id>");
            return true;
        }
        switch (args[0].toLowerCase()) {
            case "send" -> {
                if (args.length < 2) return usage(sender);
                if (plugin.announcers().send(args[1])) plugin.msg().send(sender, "announce-sent");
                else sender.sendMessage("Unknown announcement: " + args[1]);
            }
            case "create" -> create(sender, args);
            case "delete" -> delete(sender, args);
            case "list" -> sender.sendMessage("Announcements: " + String.join(", ", ids()));
            default -> usage(sender);
        }
        return true;
    }

    private boolean usage(CommandSender sender) {
        sender.sendMessage("/announce send <id> | /announce create <id> <message> | /announce delete <id>");
        return true;
    }

    private void create(CommandSender sender, String[] args) {
        if (args.length < 3) {
            usage(sender);
            return;
        }
        YamlConfiguration yaml = (YamlConfiguration) plugin.files().get("announcers.yml");
        String base = "announcements." + args[1] + ".";
        yaml.set(base + "enabled", true);
        yaml.set(base + "interval-seconds", 300);
        yaml.set(base + "world", "*");
        yaml.set(base + "permission", "");
        yaml.set(base + "type", "chat");
        yaml.set(base + "message", String.join(" ", Arrays.copyOfRange(args, 2, args.length)));
        yaml.set(base + "hover", "");
        yaml.set(base + "click", "");
        save(yaml);
        plugin.announcers().restart();
        plugin.msg().send(sender, "announce-created", Map.of("id", args[1]));
    }

    private void delete(CommandSender sender, String[] args) {
        if (args.length < 2) {
            usage(sender);
            return;
        }
        YamlConfiguration yaml = (YamlConfiguration) plugin.files().get("announcers.yml");
        yaml.set("announcements." + args[1], null);
        save(yaml);
        plugin.announcers().restart();
        plugin.msg().send(sender, "announce-deleted");
    }

    private void save(YamlConfiguration yaml) {
        try {
            yaml.save(new File(plugin.getDataFolder(), "announcers.yml"));
        } catch (IOException exception) {
            throw new RuntimeException("Failed to save announcers.yml", exception);
        }
    }

    private List<String> ids() {
        var section = plugin.files().get("announcers.yml").getConfigurationSection("announcements");
        if (section == null) return List.of();
        return section.getKeys(false).stream().toList();
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return List.of("send", "create", "delete", "list");
        if (args.length == 2 && (args[0].equalsIgnoreCase("send") || args[0].equalsIgnoreCase("delete"))) return ids();
        return List.of();
    }
}
