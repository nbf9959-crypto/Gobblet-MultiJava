package implementation.internal.server;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class PlayerManager {
    private final Map<String, String> namesById = new HashMap<>();
    private final Set<String> activeNames = new HashSet<>();
    private final Lock lock = new ReentrantLock();
    private int nextId = 1;

    public String registerPlayer(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter a name.");
        }

        String playerName = name.trim();
        String nameKey = playerName.toLowerCase();

        // Only one request at a time can check and reserve a name.
        lock.lock();
        try {
            if (activeNames.contains(nameKey)) {
                throw new IllegalArgumentException("That name is already in use.");
            }

            String playerId = "player" + nextId + "#";
            nextId++;

            activeNames.add(nameKey);
            namesById.put(playerId, playerName);
            return playerId;
        } 
        finally {
            lock.unlock();
        }
    }

    public String getPlayerName(String playerId) {
        lock.lock();
        try {
            return namesById.get(playerId);
        } 
        finally {
            lock.unlock();
        }
    }

    public void removePlayer(String playerId) {
        lock.lock();
        try {
            String name = namesById.remove(playerId);
            if (name != null) {
                activeNames.remove(name.toLowerCase());
            }
        } 
        finally {
            lock.unlock();
        }
    }
}