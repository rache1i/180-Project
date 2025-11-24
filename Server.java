import java.io.*;
import java.net.*;
import java.util.ArrayList;

public class Server {
    public static void main(String[] args) {
        try {
            // -- Login and Account Creation (Vincent) -- //
            // -- Server Socket Setup -- //
            ServerSocket serverSocket = new ServerSocket(4242);
            // Wait for a client to connect
            System.out.println("Waiting for the client to connect...");
            Socket socket = serverSocket.accept();
            System.out.println("Client connected!");

            // -- File Writers and Readers Setup -- //
            BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            FileWriter unfw = new FileWriter("Username.txt", true); 
            FileWriter pwfw = new FileWriter("Password.txt", true); 
            PrintWriter userWriter = new PrintWriter(unfw, true); // Writes to the Username.txt file with auto-flush enabled
            PrintWriter passWriter = new PrintWriter(pwfw, true); // Writes to the Password.txt file with auto-flush enabled
            
            PrintWriter clientWriter = new PrintWriter(socket.getOutputStream(), true); // Writes to the client with auto-flush enabled

            BufferedReader usernameFileReader = new BufferedReader(new FileReader("Username.txt")); // Reads from the Username.txt file
            BufferedReader passwordFileReader = new BufferedReader(new FileReader("Password.txt")); // Reads from the Password.txt file

            // -- Load existing usernames and passwords into ArrayLists -- //
            ArrayList <String> usernames = new ArrayList<>();
            ArrayList <String> passwords = new ArrayList<>();

            for (String u = usernameFileReader.readLine(); u != null; u = usernameFileReader.readLine()) {
                usernames.add(u);
            }
            for (String p = passwordFileReader.readLine(); p != null; p = passwordFileReader.readLine()) {
                passwords.add(p);
            }

            // -- Variables -- //

            // Very Important
            // Index variable to keep track of the position of the username in the list, which will be used to check the corresponding password
            // Use variable index to match the username and password in to the same index in the ArrayLists
            int index;

            String action; // Variable to hold the action sent by the client (0 for login, 1 for create account)
            String username; // Variable to hold the username sent by the client during login or account creation
            String password; // Variable to hold the password sent by the client during login or account creation

            // -- Main Server Logic -- //
            // Read the action from the client (0 for login, 1 for create account)
            action = reader.readLine(); 
            if (action.equals("0")) {

                // Read the username sent by the client
                // Check if the username exists in the list of usernames
                // If it exists, send "Username Found" to the client, otherwise send "Username Not Found"
                boolean found = false;
                index = -1;
                while (!found) {
                    username = reader.readLine();

                    boolean exist = false;
                    for (int i = 0; i < usernames.size(); i++) {
                        if (usernames.get(i).equals(username)) {
                            exist = true;
                            index = i;
                            break;
                        }
                    }
                    System.out.println("Username received: " + username);
                    System.out.println("Index: " + index);
                    System.out.println("Exist: " + exist);

                    if (exist) {
                        clientWriter.write("Username Found");
                        clientWriter.println();
                        found = true;
                    } else {
                        clientWriter.write("Username Not Found");
                        clientWriter.println();
                    }
                }
                
                // Read the password sent by the client
                // matches it to the index of the username
                // checks if it matches the password in the same index of the password list
                boolean passwordMatch = false;
                while (!passwordMatch) {
                    password = reader.readLine();
                    if (passwords.get(index).equals(password)) {
                        clientWriter.write("Correct Password");
                        clientWriter.println();
                        passwordMatch = true;
                    } else {
                        clientWriter.write("Incorrect Password");
                        clientWriter.println();
                    }
                }

                
            } else if (action.equals("1")) {
                // Read the username sent by the client
                // Checks if the username already exists in the list of usernames
                // Sends error to client
                boolean isUnique = false;

                while (!isUnique) {
                    username = reader.readLine();
                    if (username == null) {
                        return;  // client disconnected
                    }

                    boolean taken = false;
                    for (String u : usernames) {
                        if (u.equals(username)) {
                            taken = true;
                            break;
                        }
                    }

                    if (taken) {
                        clientWriter.println("User Taken");
                    } else {
                        clientWriter.println("Username Accepted");
                        userWriter.println(username);
                        usernames.add(username);
                        isUnique = true;
                    }
                }

                // Read the password sent by the client
                password = reader.readLine();
                passWriter.write(password);
                passWriter.println();
            }
            // -- End of Login and Account Creation Logic -- //

            // -- Start of Event Creation Logic (Rachel) -- //
            User u = new User();
            PrintWriter reservationPW = new PrintWriter(socket.getOutputStream(), true);

            // get booking details from the client
            int partySize = Integer.parseInt(reader.readLine());
            int day = Integer.parseInt(reader.readLine());
            int time = Integer.parseInt(reader.readLine());
            String eventName = reader.readLine();

            // check for available tables and book if possible
            if (Application.myRestaurant.bookTable(partySize, day, time)) {
                u.addEvent(eventName, day, time, partySize, false);
                reservationPW.println("Booking was successful for event: " + eventName);
            } else {
                reservationPW.println("Booking was unsuccessful, no available tables for requested time.");
            }

            // -- End of Event Creation Logic (Rachel) -- //

            // -- Start of View Reservations and delete Account Logic (Hamza) -- //

            String choice = reader.readLine(); 
            if (choice.equals("1")) {
               
                try (BufferedReader r = new BufferedReader(new FileReader("restraunt.txt"))) {
                    String line;
                    int i = 0;
                    while ((line = r.readLine()) != null) {
                        if (i == index) {
                            clientWriter.println(line);
                            break;
                        }
                        i++;
                    }
                } catch (IOException e) {
                    clientWriter.println("Error");
                }
            }

            else if (choice.equals("2")) {
                
                deleteFromFile("Username.txt", index);
                deleteFromFile("Password.txt", index);
                deleteFromFile("restaurant.txt", index);

                clientWriter.println("ACCOUNT_DELETED");
            }

            else if (choice.equals("3")) {
                clientWriter.println("Goodbye");
                return; 
            }

            else {
                clientWriter.println("Invalid");
            }

            // -- End of View Reservations and delete Account Logic (Hamza) -- //

            // --- START DELETE RESERVATION LOGIC (Ann) --- //                
                String reservationData; // each line in Reservation.txt
                while ((reservationData = reader.readLine()) != null) {
                    if (reservationData.contains(u.getUsername())) {
                        // rdp stands for reservationDataParts
                        String[] rdp = reservationData.split(",");
                        u.removeEvent(
                            rdp[1],                      // eventName
                            Integer.parseInt(rdp[2]),    // day
                            Integer.parseInt(rdp[3]),    // time
                            Integer.parseInt(rdp[4]),    // partySize
                            Boolean.parseBoolean(rdp[5]) // isSpecialEvent
                        );
                    }
                }
                String serverOutput = u.getUserEvent().toString();
                reservationPW.println(serverOutput);
                reservationPW.flush(); // CRITICAL: ensures data is sent to client
                reservationPW.close();
                System.out.printf("Sent to client: \n%s\n", serverOutput);
            // --- END DELETE RESERVATION LOGIC (Ann) --- //

            serverSocket.close();
            reader.close();
            userWriter.close();
            passWriter.close();
            usernameFileReader.close();
            passwordFileReader.close();
        } catch (IOException e) {
             System.err.println("Error in Server: " + e.getMessage());
             e.printStackTrace();
        } 
    }
    // Helper Methods 

    private static void deleteFromFile(String file, int index) {
        File input = new File(file);
        File temp = new File("temp.txt");

        try (
            BufferedReader reader = new BufferedReader(new FileReader(input));
            PrintWriter writer = new PrintWriter(new FileWriter(temp))
        ) {
            String line;
            int currentIndex = 0;

            while ((line = reader.readLine()) != null) {
                if (currentIndex != index) {
                    writer.println(line);
                }
                currentIndex++;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        input.delete();
        temp.renameTo(input);
    }

}
