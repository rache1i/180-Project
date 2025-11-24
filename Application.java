import java.io.*;
import java.util.ArrayList;

public class Application {
    public static Restaurant myRestaurant = new Restaurant(9, 17);

    // Define tables
    public static Table table2A = new Table(2, "2A", myRestaurant);
    public static Table table2B = new Table(2, "2B", myRestaurant);

    public static Table table4A = new Table(4, "4A", myRestaurant);
    public static Table table4B = new Table(4, "4B", myRestaurant);

    public static Table table6A = new Table(6, "6A", myRestaurant);
    public static Table table6B = new Table(6, "6B", myRestaurant);

    public static Table table8A = new Table(8, "8A", myRestaurant);
    public static Table table8B = new Table(8, "8B", myRestaurant);

    private static ArrayList<String> usernames;
    private static ArrayList<String> passwords; 

    // Static block runs automatically when the program starts
    static {
        // add all of the tables into the restaurant;
        myRestaurant.addTable(table2A);
        myRestaurant.addTable(table2B);

        myRestaurant.addTable(table4A);
        myRestaurant.addTable(table4B);

        myRestaurant.addTable(table6A);
        myRestaurant.addTable(table6B);

        myRestaurant.addTable(table8A);
        myRestaurant.addTable(table8B);

        System.out.println("DEBUG: Tables have been added to the restaurant.");
    }


    // Remember that Server.java will not run this main method
    public static void main(String[] args) {
        
        File username = new File("Usernames.txt");
        File password = new File("Passwords.txt");

        try {

            //add all of the usernames from text file into arraylist
            FileReader frU = new FileReader(username);
            BufferedReader brU = new BufferedReader(frU);

            usernames = new ArrayList<String>();
            while (true) {
                String lineU = brU.readLine();
                if (lineU == null) {
                    break;
                }

                usernames.add(lineU);
            }

            // add all of the passwords from text file into arraylist
            FileReader frP = new FileReader(password);
            BufferedReader brP = new BufferedReader(frP);
            passwords = new ArrayList<String>();

            while (true) {
                String lineP = brP.readLine();
                if (lineP == null) {
                    break;
                }

                passwords.add(lineP);
            }

            brP.close();
            brU.close();
            frP.close();
            frU.close();

        } catch (IOException io) {
            io.printStackTrace();
        }

    }
}
