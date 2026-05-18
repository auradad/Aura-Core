package info.auradad.auracore.model;

import java.util.UUID;

public record StaffNote(long id, UUID targetUuid, String targetName, UUID staffUuid, String staffName, String body, long createdAt) {}
