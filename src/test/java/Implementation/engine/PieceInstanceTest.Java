package Implementation.engine;

import implementation.internal.engine.representations.Piece;

public class PieceInstanceTest {

    @Test
    public void tryingToGobbleABiggerPiece() {
        Piece small = new Piece("W-S-1", PieceClassification.SMALL, Group.WHITE); 
        Piece big = new Piece("B-B-1", PieceClassification.SMALL, Group.BLACK); 

        assertFalse(small.gobble());
    }
}
