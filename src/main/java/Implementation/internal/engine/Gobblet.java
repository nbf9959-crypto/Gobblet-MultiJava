package implementation.internal.engine;

import implementation.internal.engine.representations.Piece;
import implementation.internal.engine.representations.Player;

import java.util.Map; 

import java.util.Stack;

public class Gobblet {
    private Piece[][] board;
    private Map<String, Player> users; 

    public Gobblet() {
        this.board = new Piece[4][4];
    }

    public boolean place(int[] coordinate, Piece piece) {
        if(this.board[coordinate[0]][coordinate[1]] != null && piece.gobble(this.board[coordinate[0]][coordinate[1]])) {
            this.board[coordinate[0]][coordinate[1]] = piece; return true; 
        } 

        if(this.board[coordinate[0]][coordinate[1]] == null) {
            this.board[coordinate[0]][coordinate[1]] = piece; return true; 
        }
        
        return false; 
    }

    public void rendering() {
        
    }
}
