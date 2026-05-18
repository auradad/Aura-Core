package info.auradad.auracore.data;

import info.auradad.auracore.model.StaffNote;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public final class NotesRepository {
    private final Database database;

    public NotesRepository(Database database) {
        this.database = database;
    }

    public CompletableFuture<Void> add(OfflinePlayer target, Player staff, String body) {
        return CompletableFuture.runAsync(() -> {
            try (var connection = database.getConnection();
                 PreparedStatement ps = connection.prepareStatement("INSERT INTO staff_notes(target_uuid,target_name,staff_uuid,staff_name,body,created_at) VALUES(?,?,?,?,?,?)")) {
                ps.setString(1, target.getUniqueId().toString());
                ps.setString(2, target.getName() == null ? target.getUniqueId().toString() : target.getName());
                ps.setString(3, staff.getUniqueId().toString());
                ps.setString(4, staff.getName());
                ps.setString(5, body);
                ps.setLong(6, System.currentTimeMillis());
                ps.executeUpdate();
            } catch (SQLException exception) {
                throw new RuntimeException(exception);
            }
        }, database.executor());
    }

    public CompletableFuture<List<StaffNote>> list(OfflinePlayer target) {
        return CompletableFuture.supplyAsync(() -> {
            List<StaffNote> notes = new ArrayList<>();
            try (var connection = database.getConnection();
                 PreparedStatement ps = connection.prepareStatement("SELECT * FROM staff_notes WHERE target_uuid=? ORDER BY created_at DESC LIMIT 45")) {
                ps.setString(1, target.getUniqueId().toString());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) notes.add(read(rs));
                }
                return notes;
            } catch (SQLException exception) {
                throw new RuntimeException(exception);
            }
        }, database.executor());
    }

    public CompletableFuture<Boolean> remove(long id) {
        return CompletableFuture.supplyAsync(() -> {
            try (var connection = database.getConnection();
                 PreparedStatement ps = connection.prepareStatement("DELETE FROM staff_notes WHERE id=?")) {
                ps.setLong(1, id);
                return ps.executeUpdate() > 0;
            } catch (SQLException exception) {
                throw new RuntimeException(exception);
            }
        }, database.executor());
    }

    private StaffNote read(ResultSet rs) throws SQLException {
        return new StaffNote(
                rs.getLong("id"),
                UUID.fromString(rs.getString("target_uuid")),
                rs.getString("target_name"),
                UUID.fromString(rs.getString("staff_uuid")),
                rs.getString("staff_name"),
                rs.getString("body"),
                rs.getLong("created_at")
        );
    }
}
