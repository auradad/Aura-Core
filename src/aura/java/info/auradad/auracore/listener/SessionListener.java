package info.auradad.auracore.listener;

import info.auradad.auracore.data.ProfileRepository;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class SessionListener implements Listener {
    private final ProfileRepository profiles;
    private final Map<UUID, Long> joinedAt = new ConcurrentHashMap<>();

    public SessionListener(ProfileRepository profiles) {
        this.profiles = profiles;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        joinedAt.put(event.getPlayer().getUniqueId(), System.currentTimeMillis());
        profiles.touchJoin(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Long start = joinedAt.remove(event.getPlayer().getUniqueId());
        if (start == null) return;
        profiles.addPlaytime(event.getPlayer().getUniqueId(), Math.max(0, System.currentTimeMillis() - start));
    }
}
