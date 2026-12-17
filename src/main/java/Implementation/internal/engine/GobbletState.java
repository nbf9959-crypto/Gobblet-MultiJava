package implementation.internal.engine;

import java.util.LinkedHashMap;
import java.util.Map;

import com.google.gson.Gson;

public class GobbletState {

    private String[][] board = new String[4][4];

    private Map<String,String[]> sides = new LinkedHashMap<>();

    private String turn = null; 

    public GobbletState(Gobblet instance) {
        this.turn = instance.getTurn(); formatter(instance);
    }

    private void formatter(Gobblet instance) { // Format the object and map content of the Gobblet instance into string format, esay for JSON Serialization 

        String[][] formatted = new String[2][3];

        for (int y = 0; y < instance.getBoard()[0].length; y++) {
            for (int x = 0; x < instance.getBoard()[0].length; x++) {
                board[y][x] = instance.getBoard()[y][x] != null ? instance.getBoard()[y][x].toString() : null;
            }
        }

        for(int i = 0; i < 2; i++) {
            for(int x = 0; x < instance.getSides().get(instance.getPlayers()[i].ID).length; x++) {
                formatted[i][x] = instance.getSides().get(instance.getPlayers()[i].ID)[x].toString(); 
            }
        }
        
        sides.put(instance.getPlayers()[0].ID, formatted[0]);
        sides.put(instance.getPlayers()[1].ID, formatted[1]);
    }

    /* Quick execution/check for the GobbletState Class */
    public static void main(String[] args) {
        Gson gson = new Gson(); GobbletState instance = new GobbletState(new Gobblet("Imperial-Japan", "Soviet-Union"));

        String update = gson.toJson(instance); //A full JSON representation, highly usable for web communication / API 
        System.out.println(update);
    }
}
