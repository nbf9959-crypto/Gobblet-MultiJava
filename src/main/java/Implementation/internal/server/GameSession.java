package implementation.internal.server;

import implementation.internal.engine.Gobblet;
import implementation.internal.engine.GobbletState;

import java.util.Arrays;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

public class GameSession {
    private final String gameId;
    private final String firstPlayerId;
    private final String secondPlayerId;
    private final Gobblet game;

    JsonObject update;

    public GameSession(String gameId, String firstPlayerId, String secondPlayerId) {
        if (firstPlayerId == null || secondPlayerId == null || firstPlayerId.equals(secondPlayerId)) {
            throw new IllegalArgumentException("A game needs two different players.");
        }

        this.gameId = gameId;
        this.firstPlayerId = firstPlayerId;
        this.secondPlayerId = secondPlayerId;

        this.game = new Gobblet(this.firstPlayerId, this.secondPlayerId);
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

    public String getUpdate() {
       return new Gson().toJson(new GobbletState(game));
    }

    public String interaction(String id, String piece, int[] coordinate, String option) {
        if(!game.getCompleteness()) {
            if(game.getTurn().equals(id)) {
                switch(option) {
                    case "internal": {
                        if(game.isBoardOperationAllowed()) {
                            int[] query = game.hasPiece(piece);

                            if(query != null) {
                                int[][] coordinates = new int[2][2]; 

                                coordinates[0] = query; 
                                coordinates[1] = coordinate; 

                                if(game.attempt(option, piece, coordinates)) {
                                    return "{\"attempt\":true}";
                                } else { 
                                    return "{\"attempt\":false,\"reason\":\"Illegal Operation!\"}";
                                }
                            }
                        } else {
                            return "{\"attempt\":false,\"reason\":\"Illegal Operation!\"}";
                        }
                    } break; 

                    case "external": {
                        if(game.getPlayerById(id).hasPiece(piece)) {

                            int[][] coordinates = new int[2][2]; 

                            coordinates[0] = coordinate;

                            if(game.attempt(option, piece, coordinates)) {
                                    return "{\"attempt\":true}";
                            } else { 
                                return "{\"attempt\":false,\"reason\":\"Illegal Operation!\"}";
                            }
                        } else {
                            return "{\"attempt\":false,\"reason\":\"The piece do not exist!\"}";
                        }
                    } 
                }
            } else {
                return "{\"attempt\":false,\"reason\":\"You can't assume the oppenent's turn!\"}";
            }
        } else {
            return String.format("{\"outcome\":true,\"id\":\"%s\"}", game.getWinner());
        }

        return null;
    }
}