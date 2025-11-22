import java.io.*;
import java.util.ArrayList;

public class Application {
    public static Restaurant myRestaurant = new Restaurant(9, 17);
    public static Table table4A = new Table(4, "4A", myRestaurant);
    public static Table table4B = new Table(4, "4B", myRestaurant);
    public static Table table4C = new Table(4, "4C", myRestaurant);

    private static ArrayList<String> usernames;
    private static ArrayList<String> passwords; 

    public static void main(String[] args) {
        //add all of the tables into the restaurant;
        myRestaurant.addTable(table4A);
        myRestaurant.addTable(table4B);
        myRestaurant.addTable(table4C);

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

            //add all of the passwords from text file into arraylist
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
