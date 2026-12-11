package implementation.internal.engine.representations;

import java.util.List;
import java.sql.Struct;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

public class Player {
    
    private Group title;
    private Piece[] collection; 

    private int score; 

    public Player(Group title, String id) {
        this.title = title; this.collection = new Piece[3];
        this.initiate();
    }

    public void initiate() {
        String[] STRUCTURE = {"MICRO", "SMALL", "MEDIUM", "BIG"};

        List<List<Piece>> mapping = new ArrayList<>();
       
        for(String classification : STRUCTURE) {
            List<Piece> pieces = Stream.generate(() -> new Piece("8", PieceClassification.valueOf(classification), title)).limit(3).toList();
            mapping.add(pieces);
        };

        for(int x = 1; x < STRUCTURE.length; x++) { /* Execute the process of enabling a bigger piece's gobbling of its smaller sibling. Ex: BIG.gabble(MEDIUM.gabble(SMALL.gabble(MICRO)))...not literal in implementation context*/
            for(int y = 0; y < 3; y++) {
                mapping.get(x).get(y).gobble(mapping.get(x - 1).get(y));
                collection[y] = mapping.get(3).get(y);
            }
        }
    }

    @Override
    public String toString() {
        return String.format("Player's pieces: %s", Arrays.asList(collection));
    }

    // public static String assigner() {

    // }

    public static void main(String[] args) {
        Player white = new Player(Group.WHITE, "e");
        System.out.println(white);
    }
}