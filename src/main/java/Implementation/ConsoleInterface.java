package implementation;

import java.util.Scanner; 

/**
 * Hello world!
 */
public class ConsoleInterface {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in); 
        System.out.println("\n##> This is the console interface for the management of the Gobblet-MultiJava Program/Game. <##\n\n>Select any options to proceed.");

        boolean execution = true; 

        String[] options = {
            "Start the game (server & client execution)", 
            "Execute the Gabbit Module (no server & client execution)",
            "View the log",
            "Clear the log",
            "Exit"
        }; 

        while(execution) {
            for(int x = 0; x < options.length; x++) {
                int labeling = x + 1; 
                System.out.println(x == 0 ? String.format("\n%s. %s", labeling, options[x]) : String.format("%s. %s", labeling, options[x]));
            }

            System.out.print(String.format("\n\n>>>Select an option [1 - %s]: ", options.length)); 
            switch(input.nextLine()) {
                case "1":

                break; 

                case "2":

                break; 

                case "3":
                    execution = false; 
                break; 
            }
        }

        System.out.println("\nCaio!");
        input.close(); 
    }
}
