package Implementation;

import implementation.internal.server.GameManager;
import implementation.internal.server.GameSession;
import implementation.internal.server.PlayerManager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class GameManagerTest {
    private final PlayerManager players = new PlayerManager();
    private final GameManager games = new GameManager(players);

    @Test
    public void firstPlayerWaitsUntilSecondPlayerJoins() {
        String alex = players.registerPlayer("Alex");
        String sam = players.registerPlayer("Sam");

        games.joinGame(alex);

        assertTrue(games.isWaiting(alex));
        assertFalse(games.isPaired(alex));
        assertFalse(games.isWaiting(sam));

        games.joinGame(sam);

        assertTrue(games.isPaired(alex));
        assertTrue(games.isPaired(sam));
        assertFalse(games.isWaiting(alex));
        assertFalse(games.isWaiting(sam));
        assertSame(games.getSession(alex), games.getSession(sam));
    }

    @Test
    public void repeatedRequestsDoNotCreateExtraMatches() {
        String alex = players.registerPlayer("Alex");
        String sam = players.registerPlayer("Sam");
        String pat = players.registerPlayer("Pat");

        games.joinGame(alex);
        games.joinGame(alex);

        assertFalse(games.isPaired(alex));
        assertTrue(games.isWaiting(alex));

        games.joinGame(sam);

        GameSession original = games.getSession(alex);

        games.joinGame(pat);
        games.joinGame(alex);

        assertTrue(games.isWaiting(pat));
        assertSame(original, games.getSession(alex));
        assertSame(original, games.getSession(sam));
    }

    @Test
    public void rejectUnregisteredPlayer() {
        boolean rejected = false;

        try {
            games.joinGame("unknown");
        } catch (IllegalArgumentException error) {
            rejected = true;
        }

        assertTrue(rejected);
        assertFalse(games.isWaiting("unknown"));
    }

    @Test
    public void leavingTheQueueFreesTheName() {
        String alex = players.registerPlayer("Alex");

        games.joinGame(alex);

        assertNull(games.disconnectPlayer(alex));
        assertFalse(games.isWaiting(alex));

        String newId = players.registerPlayer("Alex");

        games.joinGame(newId);

        assertTrue(games.isWaiting(newId));
        assertFalse(games.isPaired(newId));
    }

    @Test
    public void disconnectEndsOnlyOneMatch() {
        String alex = players.registerPlayer("Alex");
        String sam = players.registerPlayer("Sam");
        String pat = players.registerPlayer("Pat");
        String lee = players.registerPlayer("Lee");

        games.joinGame(alex);
        games.joinGame(sam);
        games.joinGame(pat);
        games.joinGame(lee);

        GameSession otherMatch = games.getSession(pat);

        assertEquals(sam, games.disconnectPlayer(alex));
        assertNull(players.getPlayerName(alex));
        assertEquals("Sam", players.getPlayerName(sam));
        assertFalse(games.isPaired(alex));
        assertFalse(games.isPaired(sam));

        assertSame(otherMatch, games.getSession(pat));
        assertSame(otherMatch, games.getSession(lee));

        games.joinGame(sam);

        assertTrue(games.isWaiting(sam));
    }
}