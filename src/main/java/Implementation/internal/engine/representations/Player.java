package implementation.internal.engine.representations;

import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

public class Player {
    
    public final Group title;
    public final String ID; 

    private Piece[] collection; 

    public Player(Group title, String id) {
        this.title = title; this.ID = id; 
        
        this.collection = new Piece[3]; // Follow the real life characteristic of a Gobblet board, the side of a player is onlu occupied by three external pieces
        this.initiate();
    }

    private void initiate() {
        String[] STRUCTURE = {"TINY", "SMALL", "MEDIUM", "BIG"};
        AtomicInteger counter = new AtomicInteger(1); 

        List<List<Piece>> mapping = new ArrayList<>();
       
        for(String classification : STRUCTURE) {
            List<Piece> pieces = Stream.generate(() -> { // Use stream to quickly generatoe three pieces of each classificatiob -> three piece per four types; translated to about twelve pieces.
                int tracking = counter.get(); 
                String identifying = String.format("%s-%s-%s", this.title.toString().charAt(0), classification.charAt(0), tracking);

                counter.incrementAndGet();

                return new Piece(
                    identifying, 
                    PieceClassification.valueOf(classification), 
                    title
                );
            }).limit(3).toList();

            counter.set(1);
            mapping.add(pieces);
        };

        for(int x = 1; x < STRUCTURE.length; x++) { // Execute the process of enabling a bigger piece's gobbling of its smaller sibling. Ex: BIG.gabble(MEDIUM.gabble(SMALL.gabble(MICRO)))...not literal in implementation context
            for(int y = 0; y < 3; y++) {
                mapping.get(x).get(y).gobble(mapping.get(x - 1).get(y));
                collection[y] = mapping.get(3).get(y);
            }
        }
    }

    public Piece pick(String selection) { // A quick receiving of the piece from the side
        Piece selected=null; 
        for(int i = 0; i < collection.length; i++) {
            if(collection[i].getId().equals((selection))) {
                selected = collection[i]; collection[i] = selected.picked(); break;
            }
        }

        return selected; 
    }

    public boolean hasPiece(String selection) {
        for(int i = 0; i < collection.length; i++) {
            if(collection[i] != null && collection[i].getId().equals((selection))) {
                return true; 
            }
        }

        return false; 
    }

    public Piece[] getSide() {return this.collection;}

    @Override
    public String toString() {
        return String.format("%s's pieces: %s", this.ID, Arrays.asList(collection));
    }

    /* Quick Execution/Check for the Player Class */

    public static void main(String[] args) {  
        Player white = new Player(Group.WHITE, "player-34#");
        System.out.println(white);
    }
}