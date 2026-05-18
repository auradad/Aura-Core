package info.auradad.auracore.util;

import info.auradad.auracore.AuraCorePlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.Map;

public final class Msg {
    private final AuraCorePlugin plugin;
    private FileConfiguration messages;
    private final MiniMessage mini = MiniMessage.miniMessage();

    public Msg(AuraCorePlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        messages = plugin.files().get("messages.yml");
    }

    public Component raw(String input) {
        return mini.deserialize(legacyToMini(input == null ? "" : input));
    }

    public Component get(String path) {
        return raw(messages.getString("prefix", "") + messages.getString(path, "<red>Missing message: " + path));
    }

    public Component get(String path, Map<String, String> replacements) {
        String text = messages.getString("prefix", "") + messages.getString(path, "<red>Missing message: " + path);
        for (Map.Entry<String, String> entry : replacements.entrySet()) {
            text = text.replace("{" + entry.getKey() + "}", entry.getValue());
        }
        return raw(text);
    }

    public String text(String path) {
        return messages.getString(path, "");
    }

    public void send(CommandSender sender, String path) {
        sender.sendMessage(get(path));
    }

    public void send(CommandSender sender, String path, Map<String, String> replacements) {
        sender.sendMessage(get(path, replacements));
    }

    private String legacyToMini(String input) {
        StringBuilder out = new StringBuilder(input.length() + 32);
        for (int i = 0; i < input.length(); i++) {
            char current = input.charAt(i);
            if (current != '&' || i + 1 >= input.length()) {
                out.append(current);
                continue;
            }

            char code = Character.toLowerCase(input.charAt(++i));
            out.append(switch (code) {
                case '0' -> "<black>";
                case '1' -> "<dark_blue>";
                case '2' -> "<dark_green>";
                case '3' -> "<dark_aqua>";
                case '4' -> "<dark_red>";
                case '5' -> "<dark_purple>";
                case '6' -> "<gold>";
                case '7' -> "<gray>";
                case '8' -> "<dark_gray>";
                case '9' -> "<blue>";
                case 'a' -> "<green>";
                case 'b' -> "<aqua>";
                case 'c' -> "<red>";
                case 'd' -> "<light_purple>";
                case 'e' -> "<yellow>";
                case 'f' -> "<white>";
                case 'l' -> "<bold>";
                case 'm' -> "<strikethrough>";
                case 'n' -> "<underlined>";
                case 'o' -> "<italic>";
                case 'r' -> "<reset>";
                case '&' -> "&";
                default -> "&" + code;
            });
        }
        return out.toString();
    }
}
