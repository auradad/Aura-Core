package info.auradad.auracore.data;

import info.auradad.auracore.model.StoredProfile;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public final class ProfileRepository {
    private final Database database;

    public ProfileRepository(Database database) {
        this.database = database;
    }

    public CompletableFuture<Void> touchJoin(Player player) {
        return CompletableFuture.runAsync(() -> {
            long now = System.currentTimeMillis();
            try (var connection = database.getConnection();
                 PreparedStatement statement = connection.prepareStatement("INSERT INTO player_profiles(uuid,name,first_seen,last_seen,playtime_ms) VALUES(?,?,?,?,0) ON CONFLICT(uuid) DO UPDATE SET name=excluded.name,last_seen=excluded.last_seen")) {
                statement.setString(1, player.getUniqueId().toString());
                statement.setString(2, player.getName());
                statement.setLong(3, now);
                statement.setLong(4, now);
                statement.executeUpdate();
            } catch (SQLException exception) {
                throw new RuntimeException(exception);
            }
        }, database.executor());
    }

    public CompletableFuture<Void> addPlaytime(UUID uuid, long millis) {
        return CompletableFuture.runAsync(() -> {
            try (var connection = database.getConnection();
                 PreparedStatement statement = connection.prepareStatement("UPDATE player_profiles SET playtime_ms=playtime_ms+?, last_seen=? WHERE uuid=?")) {
                statement.setLong(1, millis);
                statement.setLong(2, System.currentTimeMillis());
                statement.setString(3, uuid.toString());
                statement.executeUpdate();
            } catch (SQLException exception) {
                throw new RuntimeException(exception);
            }
        }, database.executor());
    }

    public CompletableFuture<Optional<StoredProfile>> find(OfflinePlayer player) {
        return CompletableFuture.supplyAsync(() -> {
            try (var connection = database.getConnection();
                 PreparedStatement statement = connection.prepareStatement("SELECT * FROM player_profiles WHERE uuid=?")) {
                statement.setString(1, player.getUniqueId().toString());
                try (ResultSet rs = statement.executeQuery()) {
                    if (!rs.next()) return Optional.empty();
                    return Optional.of(read(rs));
                }
            } catch (SQLException exception) {
                throw new RuntimeException(exception);
            }
        }, database.executor());
    }

    private StoredProfile read(ResultSet rs) throws SQLException {
        return new StoredProfile(UUID.fromString(rs.getString("uuid")), rs.getString("name"), rs.getLong("first_seen"), rs.getLong("last_seen"), rs.getLong("playtime_ms"));
    }
}
