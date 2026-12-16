package implementation.internal.server;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class GameManager {
    private final PlayerManager playerManager;
    private final Queue<String> waitingPlayers = new LinkedList<>();
    private final Map<String, GameSession> sessionsByPlayer = new HashMap<>();
    private final Lock lock = new ReentrantLock();
    private int nextGameId = 1;

    public GameManager(PlayerManager playerManager) {
        this.playerManager = playerManager;
    }

    //Add a registered player to the waiting queue
    public void joinGame(String playerId) {
        
        lock.lock();

        try 
        {
            //Check if the player is registered
            if (playerManager.getPlayerName(playerId) == null) {
                throw new IllegalArgumentException("Register before joining a game.");
            }

            // Prevent duplicate entries and multiple active games
            if (waitingPlayers.contains(playerId) || sessionsByPlayer.containsKey(playerId)) {
                return;
            }

            waitingPlayers.offer(playerId);

            // Wait until two players are available
            if (waitingPlayers.size() < 2) {
                return;
            }

            // Remove the first two players from the queue
            String firstId = waitingPlayers.poll();
            String secondId = waitingPlayers.poll();

            //Generate a unique game ID
            String gameId = "game" + nextGameId;
            nextGameId++;

            // Create a game session for both players
            GameSession session = new GameSession(gameId, firstId, secondId);

            sessionsByPlayer.put(firstId, session);
            sessionsByPlayer.put(secondId, session);
        } 
        finally 
        {
            lock.unlock();
        }
    }

    // public GameSession sessionInteraction(String playerId) {
    //     GameSession session = getSession(playerId); 

    //     lock.lock();

    //     try {
           
    //     } 
    //     finally 
    //     {
    //         lock.unlock();
    //     }
    // }

    //Check if a player is waiting for an opponent
    public boolean isWaiting(String playerId) {
        lock.lock();

        try {
            return waitingPlayers.contains(playerId);
        } 
        finally 
        {
            lock.unlock();
        }
    }

    // Check if a player has been matched
    public boolean isPaired(String playerId) {
        return getSession(playerId) != null;
    }

    // Retrieve the player's current game session
    public GameSession getSession(String playerId) {
        lock.lock();

        try 
        {
            return sessionsByPlayer.get(playerId);
        } 
        finally 
        {
            lock.unlock();
        }
    }

    // Remove a disconnected player
    public String disconnectPlayer(String playerId) {
        lock.lock();

        try 
        {
            waitingPlayers.remove(playerId);

            GameSession session = sessionsByPlayer.remove(playerId);

            playerManager.removePlayer(playerId);

            //Player was not participating in a game
            if (session == null) {
                return null;
            }

            // Remove the opponent from the ended session
            String opponentId = session.getOpponentId(playerId);
            sessionsByPlayer.remove(opponentId);

            return opponentId;
        } 
        finally 
        {
            lock.unlock();
        }
    }
}