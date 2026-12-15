package implementation.internal.server;

import implementation.internal.engine.Gobblet;

public class GameSession {
    private final String gameId;
    private final String firstPlayerId;
    private final String secondPlayerId;
    private final Gobblet game;

    public GameSession(String gameId, String firstPlayerId, String secondPlayerId) {
        
        if (firstPlayerId == null || secondPlayerId == null || firstPlayerId.equals(secondPlayerId)) {
            throw new IllegalArgumentException("A game needs two different players.");
        }

        this.gameId = gameId;
        this.firstPlayerId = firstPlayerId;
        this.secondPlayerId = secondPlayerId;
        this.game = new Gobblet();
    }

    public String getGameId() {
        return gameId;
    }

    public String getFirstPlayerId() {
        return firstPlayerId;
    }

    public String getSecondPlayerId() {
        return secondPlayerId;
    }

    // Find the opponent of the specified player
    public String getOpponentId(String playerId) {
        if (firstPlayerId.equals(playerId)) {
            return secondPlayerId;
        }

        if (secondPlayerId.equals(playerId)) {
            return firstPlayerId;
        }

        return null;
    }

    Gobblet getGame() {
        return game;
    }
}