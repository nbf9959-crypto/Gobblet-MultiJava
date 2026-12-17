package implementation.internal.engine.representations;

public class Piece {
    private String id; 

    private PieceClassification classification; 
    private Group group; 

    private Piece gobbled = null; 

    public Piece(String id, PieceClassification classification, Group group) {
        this.classification = classification; this.group = group; 
        this.id = id; 
    }

    public PieceClassification getClassification() {return this.classification;}

    public Group getGroup() {return this.group;}

    public String getId() {
        return this.id;
    }

    public boolean gobble(Piece piece) {
        if(this.gobbled == null && Piece.toWeight(piece.getClassification()) < Piece.toWeight(this.classification) ) { //Use the target piece's weight to determine if it can be gobbled or bot.
            this.gobbled = piece;
            return true;
        }

        return false; 
    }

    public String getGobbled() {
        return this.gobbled.toString();
    }

    public Piece picked() { //Once picked, the nested piece is exposed and detached from the bigger piece
        Piece discarded = this.gobbled; 
        this.gobbled = null; 

        return discarded;
    }

    public static double toWeight(PieceClassification classification) {
        String[] REFERENCES = {"BIG:1", "MEDIUM:0.75", "SMALL:0.5", "TINY:0.25"}; 
    
        for(String item : REFERENCES) {

            String[] reference = item.split(":");

            if(reference[0].equals(classification.toString())) {
                return Double.parseDouble(reference[1]); 
            }
        }

        return 0;
    }

    @Override
    public String toString() {
        return this.id;
    }

    /* Quick Execution/Check for the Piece Class */

    public static void main() { 
        Piece piece = new Piece("5", PieceClassification.BIG, Group.WHITE);
        System.out.println(piece);
    }
}
