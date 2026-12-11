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

    public PieceClassification getClassification() {
        return this.classification;
    }

    public boolean gobble(Piece piece) {
        if(Piece.toWeight(piece.getClassification()) < Piece.toWeight(this.classification)) {
            this.gobbled = piece;
            return true;
        }

        return false; 
    }

    public Piece pick() {
        Piece discarded = this.gobbled; 
        this.gobbled = null; 

        return discarded;
    }

    public static double toWeight(PieceClassification classification) {
        String[] REFERENCES = {"BIG:1", "MEDIUM:0.75", "SMALL:0.5", "MICRO:0.25"}; 
    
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
        return String.format("%s's %s piece - gobbled: %s", this.group, this.classification, this.gobbled == null ? null : this.gobbled);
    }

    public static void main() {
        Piece piece = new Piece("5", PieceClassification.BIG, Group.WHITE);
        System.out.println(piece);
    }
}
