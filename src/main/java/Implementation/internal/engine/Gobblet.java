package implementation.internal.engine;

import implementation.ConsoleInterface;

import implementation.internal.engine.representations.CombinationWins;
import implementation.internal.engine.representations.Group;
import implementation.internal.engine.representations.Piece;
import implementation.internal.engine.representations.PieceClassification;
import implementation.internal.engine.representations.Player;

import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.Arrays;
import java.util.LinkedHashMap;

public class Gobblet {
    private Piece[][] board;
    private boolean completeness; 

    // private Map<String, Player> users; 
    private Player[] players; 
    private int current; 
    
    private Map<String, String> movements; 

    private String outcome = null; 
    
    public Gobblet(String player1, String player2) {
        this.board = new Piece[4][4]; 
        
        this.players = new Player[2]; 
        this.players[0] = new Player(Group.WHITE, player1); this.players[1] = new Player(Group.BLACK, player2);

        this.completeness = false; 
        
        Random generator = new Random(); 

        this.current = generator.nextInt(2);
    }

    private Piece pick(int[] coordinate) {
        Piece selected = this.board[coordinate[0]][coordinate[1]];
        this.board[coordinate[0]][coordinate[1]] = selected.picked();

        return selected; 
    }

    public int[] hasPiece(String selection) {
        for(int y =0; y < this.board.length; y++) {
            for(int x = 0; x < this.board[0].length; x++) {
                if(this.board[y][x] !=null & this.board[y][x].getId().equals((selection))) {
                    return new int[]{y,x}; 
                }
            }
        }

        return null; 
    }

    public boolean isBoardOperationAllowed() {
        return Arrays.stream(this.board).filter(Objects::nonNull).flatMap(Arrays::stream).anyMatch(Objects::nonNull); 
    }

    private boolean place(int[] coordinate, Piece piece) {
        if(this.board[coordinate[0]][coordinate[1]] != null && piece.gobble(this.board[coordinate[0]][coordinate[1]])) {
            this.board[coordinate[0]][coordinate[1]] = piece;  return true; 
        } 

        if(this.board[coordinate[0]][coordinate[1]] == null) {
            this.board[coordinate[0]][coordinate[1]] = piece; return true; 
        }
        
        return false; 
    }

    public boolean attempt(String option, String selection, int[][] coordinateArgs) {
        /* 
        About the 'internal' case: require two coordinates to proceed with the operation -

        A first coordinate to select a presented piece on the board, and a second 
        coordinate to places it on another section of the board, potentially 'gobble' 
        the piece (must be smaller respectively) if the section was already occupied.
        */
        
        switch(option) {

            case "internal": { 
                if(this.isBoardOperationAllowed()) {
                    if(coordinateArgs.length > 1) {
                        int[] previous = coordinateArgs[0]; Piece presented = this.pick(previous); 

                        if(presented != null) {
                            if(this.place(coordinateArgs[1], presented)) {
                                return true; 
                            }
                        }
                    }
                }
            } break;

            case "external": {
                Piece selected = this.players[current].pick(selection);

                if(selected != null) {
                    if(this.place(coordinateArgs[0], selected)) {
                        return true; 
                    }
                }

            } break; 
        }

        return false; 
    }

    public void outcome() {
        Piece[] flatten = new Piece[16];
        int i = 0; 

        for(Piece[] row : this.board) {
            System.arraycopy(row, 0, flatten, i, row.length);
            i += row.length;
        }

        for (int[] validness : CombinationWins.TABLE.lookup()) {
            int[] tracking = {0,0};

            for (int indexs : validness) {
                if(flatten[indexs] != null && flatten[indexs].getGroup() == Group.WHITE) {
                    tracking[0] = tracking[0] + 1; 
                }

                if(flatten[indexs] != null && flatten[indexs].getGroup() == Group.BLACK) {
                    tracking[1] = tracking[1] + 1;
                }

                if(tracking[0] == 4 || tracking[1] == 4 ) {
                    for(int x = 0; x < tracking.length; x++) {
                        if(tracking[x] == 4) {
                            this.outcome = players[x].ID; this.completeness = true;
                        }
                    }
                }
            }
        }
    }

    public Piece[][] getBoard() {
        return this.board; 
    }

    public Map<String,Piece[]> getSides() {
        Map<String, Piece[]> sides = new LinkedHashMap<>(); 
        sides.put(this.players[0].ID, this.players[0].getSide());
        sides.put(this.players[1].ID, this.players[1].getSide());

        return sides; 
    }

    public Player[] getPlayers() {
        return this.players; 
    }

    public Player getPlayerById(String id) {
        for(int i = 0; i < this.players.length; i++) {
            if(this.players[i].ID.equals(id)) {
                return this.players[i];
            }
        }

        return null; 
    }

    public boolean getCompleteness() {
        return this.completeness;
    }

    public String getTurn() {
        return this.players[current].ID; 
    }

    public String getWinner() {
        return this.outcome;
    }

    /* Gobblet Class's standalone, console-interactive interface */

    public void standalone() throws Exception {
        String TEMPLATE = """
        \nChoose an operation... 

        1. Internal (pick and move an occupied piece on the board)
        2. External (pick a piece from the side)
        """;

        System.out.print("\033[H\033[2J");

        while(!this.getCompleteness()) {    
            ConsoleInterface.boardGridRenderer(this.getBoard());
            System.out.println(String.format("\n%s\n%s", this.getPlayers()[0], this.getPlayers()[1]));

            System.out.print(TEMPLATE);          
            switch (ConsoleInterface.inputAccepter("Operation selection [1-2]")) {
                case "1": {
                    if(this.isBoardOperationAllowed()) {
                        String selection = ConsoleInterface.inputAccepter(String.format("%s's turn - pick a piece to place on the board [#-#-#, just as shown on the board]: ", this.getPlayers()[this.current].ID));
                        int[] query = this.hasPiece(selection);

                        if(query != null) {     
                            String placement = ConsoleInterface.inputAccepter(String.format("%s's turn - enter a '[row,col]' to place the %s: ", this.getPlayers()[this.current].ID, selection));

                            Pattern extracter = Pattern.compile("\\d+"); Matcher matcher = extracter.matcher(placement);

                            int[][] coordinates = new int[2][2]; int i = 0; 
                            coordinates[0] = query;

                            while (matcher.find()) {
                                coordinates[1][i] = Integer.parseInt(matcher.group()); i++;  
                            };

                            if(i > 0 && this.attempt("internal", selection, coordinates)) {
                                this.current = (this.current == 1) ? 0 : 1; 
                            } else { 
                                System.out.println("\n>> Forbidden Operation! <<\n");
                            }
                        } else {
                            System.out.println("\n>> The piece don't exist! <<\n");
                        }
                    } else {
                        System.out.println("\n>> Forbidden Operation - Piece not available for selection! <<\n");
                    }
                } break;

                case "2": {
                    String selection = ConsoleInterface.inputAccepter(String.format("%s's turn - pick a piece to place on the board [#-#-#, just as shown in the side]: ", this.getPlayers()[this.current].ID));

                    if(players[current].hasPiece(selection)) {     
                        String placement = ConsoleInterface.inputAccepter(String.format("%s's turn - enter a '[row,col]' to place the %s: ", this.getPlayers()[this.current].ID, selection));

                        Pattern extracter = Pattern.compile("\\d+"); Matcher matcher = extracter.matcher(placement);

                        int[][] coordinates = new int[2][2]; int i = 0; 

                        while (matcher.find()) {
                            coordinates[0][i] = Integer.parseInt(matcher.group()); i++;  
                        };

                        if(i > 0 && this.attempt("external", selection, coordinates)) {
                            this.current = (this.current == 1) ? 0 : 1; 
                        } else { 
                            System.out.println("\n>> Foribbiden Operation! <<\n");
                        }
                    } else {
                        System.out.println("\n>> The piece don't exist! <<\n");
                    }
                } break;

                default: { 
                    System.out.println("\n>> Invalid selection! <<\n");
                }
            }

            this.outcome();
        }
    }

    private static String escapeJson(String input) {
    return input.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    /* Quick execution/check for the Gobblet Class */

    public static void main(String[] args) throws Exception { 
        Gobblet instance = new Gobblet("JWE-43", "BWE-73");
        // instance.standalone();

        String jsonArray = Arrays.stream(instance.getPlayers()[0].getSide())
            .map(obj -> obj == null ? "null" : "\"" + escapeJson(obj.toString()) + "\"")
            .collect(Collectors.joining(", ", "[", "]"));

        System.out.println(Arrays.asList(jsonArray)); 
    }
}