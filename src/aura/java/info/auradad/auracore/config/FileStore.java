package info.auradad.auracore.config;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class FileStore {
    private final JavaPlugin plugin;
    private final Map<String, FileConfiguration> loaded = new ConcurrentHashMap<>();

    public FileStore(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void loadAll() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        load("messages.yml");
        load("announcers.yml");
        load("menus.yml");
    }

    public FileConfiguration config() {
        return plugin.getConfig();
    }

    public FileConfiguration get(String name) {
        return loaded.computeIfAbsent(name, this::load);
    }

    public FileConfiguration load(String name) {
        File file = new File(plugin.getDataFolder(), name);
        if (!file.exists()) plugin.saveResource(name, false);
        FileConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        loaded.put(name, yaml);
        return yaml;
    }
}
