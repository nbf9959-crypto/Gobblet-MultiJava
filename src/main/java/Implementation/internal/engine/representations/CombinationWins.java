package implementation.internal.engine.representations;

public enum CombinationWins { // Combination Wins Lookup table, useful for single-loop checking 

    TABLE(new int[][] {
        {0, 1, 2, 3}, {4, 5, 6, 7}, {8, 9, 10, 11}, {12, 13, 14, 15}, //Rows
        {0, 4, 8, 12}, {1, 5, 9, 13}, {2, 6, 10, 14}, {3, 7, 11, 15}, //Columns
        {0, 5, 10, 15}, {3, 6, 9, 12} //Diganols
    });

    private final int[][] initiate;

    CombinationWins(int[][] initiate) {
        this.initiate = initiate;
    }

    public int[][] lookup() {
        int[][] copy = new int[initiate.length][];
        for (int i = 0; i < initiate.length; i++) {
            copy[i] = initiate[i].clone();
        }

        return copy;
    }
}