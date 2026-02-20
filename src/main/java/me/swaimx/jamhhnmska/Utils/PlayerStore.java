package me.swaimx.jamhhnmska.Utils;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerStore {

    private static final Set<UUID> PLAYERS =
            ConcurrentHashMap.newKeySet();

    public static void add(UUID uuid) {
        PLAYERS.add(uuid);
    }

    public static void remove(UUID uuid) {
        PLAYERS.remove(uuid);
    }

    public static boolean contains(UUID uuid) {
        return PLAYERS.contains(uuid);
    }
}
