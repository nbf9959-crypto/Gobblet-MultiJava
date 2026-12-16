package implementation;

import java.util.Scanner; 
import java.awt.Desktop; 
import java.io.File;

public class ConsoleInterface {

    private static Scanner input = new Scanner(System.in); 
    private static final File HTMLCLIENT = new File("src/main/java/implementation/internal/client/index.html");
    public static void main(String[] args) throws Exception{
        Desktop system = Desktop.getDesktop(); 

        System.out.println("\n##> This is the console interface for the management of the Gobblet-MultiJava Program/Game. <##\n\n>Select any options to proceed.");

        boolean execution = true; 

        String[] options = {
            "Start the game (server & client execution)", 
            "Execute the Gobblet Module (no server & client execution)",
            "View the log",
            "Clear the log",
            "Exit"
        }; 

        while(execution) {
            for(int x = 0; x < options.length; x++) {
                int labeling = x + 1; 
                System.out.println(x == 0 ? String.format("\n%s. %s", labeling, options[x]) : String.format("%s. %s", labeling, options[x]));
            }

            System.out.print(String.format("\n\n >>>Select an option [1 - %s]: ", options.length)); 
            switch(input.nextLine()) {
                case "1":
                    if(!Desktop.isDesktopSupported() && !system.isSupported(Desktop.Action.OPEN)) {
                        return; 
                    }

                    system.open(HTMLCLIENT); 
                    system.open(HTMLCLIENT); 
                break; 

                case "2":

                break; 

                case "3":
                    
                break; 

                case "4":
                   
                break;

                case "5":
                    execution = false; 
                break;
            }
        }

        System.out.println("\nCaio!");
        input.close(); 
    }

    public static String inputAccepter(String prompt) { /*A static helper, assists with input accepting*/
        System.out.print("\n" + String.format(">>> %s: ", prompt));
        return input.nextLine(); 
    }

    public static void boardGridRenderer(Object[][] board) {  /*A static helper, assists with text-based grid rendering - imported from model*/
        if (board == null || board.length == 0) return;

        // 1. Find the maximum number of columns across all rows
        int maxCols = 0;
        for (Object[] row : board) {
            if (row != null && row.length > maxCols) {
                maxCols = row.length;
            }
        }
        if (maxCols == 0) return;

        // 2. Calculate the widest string in each column
        int[] colWidths = new int[maxCols];
        for (Object[] row : board) {
            if (row == null) continue;
            for (int c = 0; c < row.length; c++) {
                String val = (row[c] == null) ? "null" : row[c].toString();
                if (val.length() > colWidths[c]) {
                    colWidths[c] = val.length();
                }
            }
        }

        // 3. Build the horizontal border (e.g., +-----+---------+)
        StringBuilder borderBuilder = new StringBuilder("+");
        for (int width : colWidths) {
            borderBuilder.append("-".repeat(width + 2)).append("+");
        }
        String border = borderBuilder.toString();

        System.out.println("\n");
        // 4. Print the grid row by row
        System.out.println(border);
        for (Object[] row : board) {
            System.out.print("|");
            for (int c = 0; c < maxCols; c++) {
                String val = (row != null && c < row.length && row[c] != null) 
                             ? row[c].toString() 
                             : "";
                // Left-align text with 1 space of padding on each side
                System.out.printf(" %-" + colWidths[c] + "s |", val);
            }
            System.out.println();
            System.out.println(border);
        }
    }
}