package info.auradad.auracore.data;

import info.auradad.auracore.AuraCorePlugin;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class Database {
    private final AuraCorePlugin plugin;
    private final ExecutorService executor = Executors.newFixedThreadPool(2, task -> {
        Thread thread = new Thread(task, "AuraCore-Storage");
        thread.setDaemon(true);
        return thread;
    });
    private String jdbcUrl;

    public Database(AuraCorePlugin plugin) {
        this.plugin = plugin;
    }

    public void open() {
        File file = new File(plugin.getDataFolder(), plugin.getConfig().getString("storage.file", "auracore.db"));
        this.jdbcUrl = "jdbc:sqlite:" + file.getAbsolutePath();
        try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA journal_mode=WAL");
            statement.execute("PRAGMA foreign_keys=ON");
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not open SQLite database", exception);
        }
    }

    public void createTables() {
        try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS player_profiles (uuid TEXT PRIMARY KEY, name TEXT NOT NULL, first_seen INTEGER NOT NULL, last_seen INTEGER NOT NULL, playtime_ms INTEGER NOT NULL DEFAULT 0)");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS staff_notes (id INTEGER PRIMARY KEY AUTOINCREMENT, target_uuid TEXT NOT NULL, target_name TEXT NOT NULL, staff_uuid TEXT NOT NULL, staff_name TEXT NOT NULL, body TEXT NOT NULL, created_at INTEGER NOT NULL)");
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not create database tables", exception);
        }
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(jdbcUrl);
    }

    public ExecutorService executor() {
        return executor;
    }

    public void close() {
        executor.shutdownNow();
    }
}
