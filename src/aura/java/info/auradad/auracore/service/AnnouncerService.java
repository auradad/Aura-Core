package info.auradad.auracore.service;

import info.auradad.auracore.AuraCorePlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class AnnouncerService {
    private final AuraCorePlugin plugin;
    private final List<BukkitTask> tasks = new ArrayList<>();

    public AnnouncerService(AuraCorePlugin plugin) {
        this.plugin = plugin;
    }

    public void start() {
        ConfigurationSection root = plugin.files().get("announcers.yml").getConfigurationSection("announcements");
        if (root == null) return;
        for (String id : root.getKeys(false)) {
            ConfigurationSection section = root.getConfigurationSection(id);
            if (section == null || !section.getBoolean("enabled", true)) continue;
            long seconds = Math.max(30, section.getLong("interval-seconds", 300));
            long delay = Math.max(20, section.getLong("startup-delay-seconds", seconds) * 20L);
            tasks.add(Bukkit.getScheduler().runTaskTimer(plugin, () -> send(id), delay, seconds * 20L));
        }
    }

    public void stop() {
        tasks.forEach(BukkitTask::cancel);
        tasks.clear();
    }

    public void restart() {
        stop();
        start();
    }

    public boolean send(String id) {
        ConfigurationSection section = plugin.files().get("announcers.yml").getConfigurationSection("announcements." + id);
        if (section == null) return false;

        Component component = buildMessage(section);
        String hover = section.getString("hover", "");
        String click = section.getString("click", "");
        if (!hover.isBlank()) component = component.hoverEvent(HoverEvent.showText(plugin.msg().raw(hover)));
        if (!click.isBlank()) component = applyClick(component, click);

        String world = section.getString("world", "*");
        String permission = section.getString("permission", "");
        String type = section.getString("type", "chat").toLowerCase(Locale.ROOT);

        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!"*".equals(world) && !player.getWorld().getName().equalsIgnoreCase(world)) continue;
            if (!permission.isBlank() && !player.hasPermission(permission)) continue;
            deliver(player, type, component, section);
        }
        return true;
    }

    private Component buildMessage(ConfigurationSection section) {
        List<String> lines = section.getStringList("message");
        if (lines.isEmpty()) {
            String single = section.getString("message", "");
            return plugin.msg().raw(single);
        }
        Component result = Component.empty();
        for (int i = 0; i < lines.size(); i++) {
            if (i > 0) result = result.append(Component.newline());
            result = result.append(plugin.msg().raw(lines.get(i)));
        }
        return result;
    }

    private Component applyClick(Component component, String click) {
        if (click.startsWith("suggest:")) return component.clickEvent(ClickEvent.suggestCommand(click.substring("suggest:".length())));
        if (click.startsWith("run:")) return component.clickEvent(ClickEvent.runCommand(click.substring("run:".length())));
        return component.clickEvent(ClickEvent.openUrl(click));
    }

    private void deliver(Player player, String type, Component component, ConfigurationSection section) {
        switch (type) {
            case "actionbar" -> player.sendActionBar(component);
            case "title" -> player.showTitle(net.kyori.adventure.title.Title.title(component, plugin.msg().raw(section.getString("subtitle", ""))));
            default -> player.sendMessage(component);
        }

        if (!section.getBoolean("sound.enabled", true)) return;
        String soundName = section.getString("sound.name", "UI_BUTTON_CLICK");
        float volume = (float) section.getDouble("sound.volume", 0.35D);
        float pitch = (float) section.getDouble("sound.pitch", 1.4D);
        Sound sound = findSound(soundName);
        if (sound == null) sound = Sound.UI_BUTTON_CLICK;
        player.playSound(player.getLocation(), sound, volume, pitch);
    }

    private Sound findSound(String configuredName) {
        if (configuredName == null || configuredName.isBlank()) return null;

        String key = configuredName.toLowerCase(Locale.ROOT).trim().replace(' ', '_');
        if (!key.contains(":")) {
            key = "minecraft:" + key.replace('_', '.');
        }

        NamespacedKey namespacedKey = NamespacedKey.fromString(key);
        if (namespacedKey == null) return null;
        return Registry.SOUNDS.get(namespacedKey);
    }
}
