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

            // --- USERNAME WITH PARAMETERS --- //
            // Work on Username Length and Uniqueness later
            // Also need to work on the no speacial characters and no spaces conditions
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

            // --- SIMPLE PASSWORD INPUT + CONFIRM --- //
            // Work on password length and special character conditions later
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

            // --- START DELETE EVENT RESERVATION LOGIC (Ann) --- //
            try {
                System.out.println("Type name of event you want to delete.");
                String eventName = scan.nextLine();
                
                // send the message to the server using PrintWriter
                writer.write(eventName);
                writer.println();
                writer.flush(); // CRITICAL: ensure data is sent to the server
                System.out.printf("Sent to server:\n%s\n", eventName);

                // Wait for a response
                String serverOutput = reader.readLine();
                
                // Once the message comes in, print it to see what processing was performed
                System.out.printf("Received from server: \n%s\n", serverOutput);

            } catch (FileNotFoundException e) {
                System.err.println("Err! Reservations.txt file not found.");
            } catch (NoSuchElementException e) {
                System.err.println("Err! Event doesn't exist in Reservations.txt"); 
            } catch (Exception e) {
                System.err.println("Uh oh! Unknown exception occurred. Please debug.");
            }
            // --- END DELETE RESERVATION LOGIC (Ann) --- //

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