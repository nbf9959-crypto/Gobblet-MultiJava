package Implementation;

import implementation.internal.server.GameManager;
import implementation.internal.server.GameSession;
import implementation.internal.server.PlayerManager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

public class GameSessionTest {
    private final PlayerManager players = new PlayerManager();
    private final GameManager games = new GameManager(players);

    @Test
    public void sessionUsesQueueOrderAndIdentifiesOpponents() {
        String alex = players.registerPlayer("Alex");
        String sam = players.registerPlayer("Sam");

        games.joinGame(sam);
        games.joinGame(alex);

        GameSession session = games.getSession(sam);

        assertEquals(sam, session.getFirstPlayerId());
        assertEquals(alex, session.getSecondPlayerId());

        assertEquals(alex, session.getOpponentId(sam));
        assertEquals(sam, session.getOpponentId(alex));

        assertNull(session.getOpponentId("someoneElse"));
    }

    @Test
    public void fourPlayersGetTwoIndependentSessions() {
        String alex = players.registerPlayer("Alex");
        String sam = players.registerPlayer("Sam");
        String pat = players.registerPlayer("Pat");
        String lee = players.registerPlayer("Lee");

        games.joinGame(alex);
        games.joinGame(sam);
        games.joinGame(pat);
        games.joinGame(lee);

        GameSession first = games.getSession(alex);
        GameSession second = games.getSession(pat);

        assertSame(first, games.getSession(sam));
        assertSame(second, games.getSession(lee));

        assertNotSame(first, second);
        assertNotEquals(first.getGameId(), second.getGameId());

        assertNull(first.getOpponentId(pat));
        assertNull(second.getOpponentId(alex));
    }
}