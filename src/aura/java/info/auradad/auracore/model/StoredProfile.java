package info.auradad.auracore.model;

import java.util.UUID;

public record StoredProfile(UUID uuid, String name, long firstSeen, long lastSeen, long playtimeMs) {}
