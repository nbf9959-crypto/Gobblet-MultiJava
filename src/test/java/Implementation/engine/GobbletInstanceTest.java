package Implementation.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import implementation.internal.engine.Gobblet;
import implementation.internal.engine.representations.Group;
import implementation.internal.engine.representations.Piece;
import implementation.internal.engine.representations.PieceClassification;
import implementation.internal.engine.representations.Player;
import implementation.internal.server.GameManager;
import implementation.internal.server.GameSession;
import implementation.internal.server.PlayerManager;


public class GobbletInstanceTest {
    private final Gobblet game = new Gobblet("Ava", "Bob");

    @Test
    public void placeNonExistingPiece() {
        Boolean result = game.attempt("external", "B-D-8", new int[][] {{0,0}}); 

        assertEquals(false, result);
    }

    @Test
    public void internalBoardOperationPrevention() {;
        Boolean result = game.attempt("internal", "W-B-1", new int[][] {{0,0}}); 

        assertEquals(false, result);
    }

    @Test
    public void getPlayerbyIdTest() {;
        Player player = game.getPlayerById("Ava");

        assertEquals(player.ID, "Ava");
    }

}
