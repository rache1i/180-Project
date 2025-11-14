import java.util.*;
import java.io.*;
import java.net.*;

public class Client {
    public static void main(String[] args) {
        try {
            Scanner scan = new Scanner(System.in);
            Socket socket = new Socket("localhost", 4242);
            BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);

            //Username with Parameters
            //Work on Username Length and Uniqueness later
            //Also need to work on the no speacial characters and no spaces conditions
            String username;

            do {
                System.out.println("Enter your username:");
                username = scan.nextLine();
                if (username.isEmpty()) {
                    System.out.println("Username cannot be empty. Please try again.");
                } else {
                    writer.write(username);
                    writer.println();
                    break;
                }
            } while (true);
            writer.write(username);
            writer.println();
            
            //simple Password input + confirmation
            //Work on password length and special character conditions later
            // Also need to work on the no spaces condition
            System.out.println("Enter your password:");
            String password = scan.nextLine();
            System.out.println("Confirm your password:");
            String confirmPassword = scan.nextLine();

            do {
                if (!password.equals(confirmPassword)) {
                    System.out.println("Passwords do not match. Please try again.");
                    System.out.println("Enter your password:");
                    password = scan.nextLine();
                    System.out.println("Confirm your password:");
                    confirmPassword = scan.nextLine();
                }
            } while (!password.equals(confirmPassword));

            writer.write(password);
            writer.println();
            password = null;
            confirmPassword = null;

            scan.close();
            socket.close();
            writer.close();
            reader.close();

        } catch (IOException e) {
            System.err.println("Error in Client: " + e.getMessage());
            e.printStackTrace();
        }
    }
}