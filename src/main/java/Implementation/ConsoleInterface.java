package implementation;

import java.util.Scanner; 
import java.awt.Desktop; 
import java.io.File;

public class ConsoleInterface {

    private static final File HTMLCLIENT = new File("src/main/java/implementation/internal/client/index.html");

    public static final String RESET = "\u001B[0m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String BLUE = "\u001B[34m";

    public static void main(String[] args) throws Exception{
        Scanner input = new Scanner(System.in); 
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

            System.out.print(GREEN + String.format("\n\n >>>Select an option [1 - %s]: ", options.length)); 
            switch(input.nextLine()) {
                case "1":
                    if(!Desktop.isDesktopSupported() && !system.isSupported(Desktop.Action.OPEN)) {
                        return; 
                    }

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
}