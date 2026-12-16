package Implementation;
import implementation.internal.server.PlayerManager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class PlayerManagerTest {
    private final PlayerManager manager = new PlayerManager();

    @Test
    public void registerTwoPlayers() {
        String firstId = manager.registerPlayer("  Alex  ");
        String secondId = manager.registerPlayer("Sam");

        assertEquals("Alex", manager.getPlayerName(firstId));
        assertEquals("Sam", manager.getPlayerName(secondId));
    }

    @Test
    public void rejectMissingNames() {
        checkRejected(null, "Please enter a name.");
        checkRejected("", "Please enter a name.");
        checkRejected("   ", "Please enter a name.");
    }

    @Test
    public void rejectDuplicateNames() {
        String firstId = manager.registerPlayer("Alex");

        checkRejected("Alex", "That name is already in use.");
        checkRejected(" alex ", "That name is already in use.");
        assertEquals("Alex", manager.getPlayerName(firstId));
    }

    @Test
    public void reuseNameAfterLeaving() {
        String oldId = manager.registerPlayer("Alex");
        manager.removePlayer(oldId);
        String newId = manager.registerPlayer("Alex");

        assertTrue(!oldId.equals(newId));
        assertEquals(null, manager.getPlayerName(oldId));
        assertEquals("Alex", manager.getPlayerName(newId));
    }

    private void checkRejected(String name, String expectedMessage) {
        String message = null;
        try {
            manager.registerPlayer(name);
        } catch (IllegalArgumentException error) {
            message = error.getMessage();
        }
        assertEquals(expectedMessage, message);
    }
}