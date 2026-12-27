package net.scorevi.tacz_innovations_kbhelper.core;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class AnvilHintStore {

    private static final int MAX_REASON_KEY_LENGTH = 64;
    private static final int MAX_DETAIL_LENGTH = 128;

    private static final ConcurrentHashMap<UUID, Hint> HINTS = new ConcurrentHashMap<>();

    private AnvilHintStore() {
    }

    public static void setHint(String playerUuid, int containerId, String reasonKey, String detail) {
        UUID uuid = parseUuid(playerUuid);
        if (uuid == null || reasonKey == null) {
            return;
        }
        String trimmedReason = reasonKey.trim();
        if (trimmedReason.isEmpty()) {
            return;
        }
        String normalizedDetail = detail == null ? "" : detail.trim();
        HINTS.put(uuid, new Hint(
                containerId,
                cap(trimmedReason, MAX_REASON_KEY_LENGTH),
                cap(normalizedDetail, MAX_DETAIL_LENGTH)));
    }

    public static void clearHint(String playerUuid, int containerId) {
        UUID uuid = parseUuid(playerUuid);
        if (uuid == null) {
            return;
        }
        HINTS.computeIfPresent(uuid, (key, hint) -> hint.containerId() == containerId ? null : hint);
    }

    public static void clearPlayer(UUID playerUuid) {
        if (playerUuid == null) {
            return;
        }
        HINTS.remove(playerUuid);
    }

    public static void clearAll() {
        HINTS.clear();
    }

    public static Hint getHint(UUID playerUuid, int containerId) {
        if (playerUuid == null) {
            return null;
        }
        Hint hint = HINTS.get(playerUuid);
        if (hint == null || hint.containerId() != containerId) {
            return null;
        }
        return hint;
    }

    private static UUID parseUuid(String playerUuid) {
        if (playerUuid == null) {
            return null;
        }
        try {
            return UUID.fromString(playerUuid);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static String cap(String value, int maxLength) {
        if (value.length() <= maxLength) {
            return value;
        }
        int end = maxLength;
        if (Character.isHighSurrogate(value.charAt(end - 1))) {
            end--;
        }
        return value.substring(0, end);
    }

    public record Hint(int containerId, String reasonKey, String detail) {
    }
}
