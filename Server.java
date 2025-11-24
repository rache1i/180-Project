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
            int index = -1;

            String action = reader.readLine(); // Variable to hold the action sent by the client (0 for login, 1 for create account)
            String username; // Variable to hold the username sent by the client during login or account creation
            String password; // Variable to hold the password sent by the client during login or account creation
            String currentUser = null; // track which user is logged in / created

            // -- Main Server Logic -- //
            // Read the action from the client (0 for login, 1 for create account)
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
                        clientWriter.println("Correct Password");
                        passwordMatch = true;
                    } else {
                        clientWriter.println("Incorrect Password");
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
            u.setUsername(currentUser); // to reference username if needed?
                                        // this might be redundant
            PrintWriter reservationPW = new PrintWriter(socket.getOutputStream(), true);

            try {
                // 1. Get scheduling details ONLY
                int partySize = Integer.parseInt(reader.readLine());
                int day = Integer.parseInt(reader.readLine());
                int time = Integer.parseInt(reader.readLine());
                
                // 2. Attempt to book 
                // Assuming bookTable returns true if a spot was found and reserved
                boolean isTableAvailable = Application.myRestaurant.bookTable(partySize, day, time);

                if (isTableAvailable) {
                    // 3a. SUCCESS
                    // Tell Client.java it is safe to ask for the name
                    reservationPW.println("AVAILABLE");

                    // NOW the server WAITS for the client to send the name
                    String eventName = reader.readLine();

                    // Finalize the user data
                    u.addEvent(eventName, day, time, partySize, false);

                    // Send final confirm text
                    reservationPW.println("Booking was successful for event: " + eventName);

                } else {
                    // 3b. FAILURE
                    reservationPW.println("Booking was unsuccessful, no available tables for requested time.");
                }

                // -- End of Event Creation Logic (Rachel) -- //
            } catch (NumberFormatException e) {
                System.out.println("SERVER ERROR: Client send non-number data!");
            } catch (NullPointerException e ) {
                System.out.println("SERVER ERROR: The allTables list is probably null.");
            } catch (Exception e) {
                System.out.println("SERVER CRASHED:");
                /**
                 * This is a classic "Index Out of Bounds" error

                    The Array Length is 8: Your restaurant is open from 9:00 to 17:00. That is a duration of 8 hours. Your availability array was created with size 8.

                    The Index is 14: The user entered 14 (2:00 PM).

                    The Crash: You are trying to put "Time 14" directly into the array. But the array only has slots 0 through 7.

                    You forgot to subtract the opening time to convert the "Real Time" into the "Array Index".
                 */
                e.printStackTrace();
            }
            
            // --- MENU LOGIC (Hamza) --- //
            boolean running = true;
            while (running) {

                String choice = reader.readLine();
                if (choice == null) {
                    break; // client disconnected
                }

                if (choice.equals("1")) {
                    // View current reservation line for this user
                    File restFile = new File("restaurant.txt");
                    if (!restFile.exists()) {
                        clientWriter.println("No reservations found.");
                    } else {
                        try (BufferedReader r = new BufferedReader(new FileReader(restFile))) {
                            String line;
                            int i = 0;
                            boolean foundLine = false;
                            while ((line = r.readLine()) != null) {
                                if (i == index) {
                                    clientWriter.println(line);
                                    foundLine = true;
                                    break;
                                }
                                i++;
                            }
                            if (!foundLine) {
                                clientWriter.println("No reservations found.");
                            }
                        } catch (IOException e) {
                            clientWriter.println("Error");
                        }
                    }
                }

                else if (choice.equals("2")) {
                    // Delete account & reservation line
                    deleteFromFile("Username.txt", index);
                    deleteFromFile("Password.txt", index);
                    deleteFromFile("restaurant.txt", index);

                    clientWriter.println("ACCOUNT_DELETED");
                    running = false; // done with this client
                }

                else if (choice.equals("3")) {
                    clientWriter.println("Goodbye");
                    running = false;
                }

                else if (choice.equals("4")) {
                    // --- DELETE RESERVATION LOGIC (Ann) --- //
                    String reservationData = reader.readLine();  // minimal: read ONE line from client

                    // To avoid NullPointer + mismatch, just check non-null.
                    // (Original code expected CSV with username,day,time, etc.
                    //  We'll skip that strict check to "fix the error" but keep structure.)
                    if (reservationData != null && u.getUserEvent() != null) {
                        // Original Ann logic expected: username,eventName,day,time,partySize,isSpecialEvent
                        // But the client is only sending an event name. We can't safely parse all fields,
                        // so we will just remove by eventName to avoid crashes.
                        String eventNameToDelete = reservationData;

                        u.getUserEvent().removeIf(e ->
                            e.getEventName().equals(eventNameToDelete)
                        );
                    }

                    String serverOutput = u.getUserEvent().toString();
                    reservationPW.println(serverOutput);
                    reservationPW.flush();
                    System.out.printf("Sent to client:\n%s\n", serverOutput);

                    running = false; // end after delete reservation
                }

                else {
                    clientWriter.println("Invalid");
                    // you *can* keep looping here if you want, but leaving as is is fine
                }
            /*
            // --- START DELETE RESERVATION LOGIC (Ann) --- //                
                String eventToDelete = reader.readLine();

                ArrayList<String> linesToKeep = new ArrayList<>();

                BufferedReader fr = new BufferedReader(new FileReader("Reservations.txt"));
                String reservationData;

                while ((reservationData = fr.readLine()) != null) {
                    String[] rdp = reservationData.split(",");
                    if (rdp[0].equals(u.getUsername()) && rdp[1].equals(eventToDelete)) {
                        u.removeEvent(
                        rdp[1],                      // eventName
                        Integer.parseInt(rdp[2]),    // day
                        Integer.parseInt(rdp[3]),    // time
                        Integer.parseInt(rdp[4]),    // partySize
                        Boolean.parseBoolean(rdp[5]) // isSpecialEvent
                    );
                    System.out.println("Deleting from Reservations.txt: " + reservationData);
                    } else {
                        linesToKeep.add(reservationData);
                    }
                        
                }
                fr.close();
                PrintWriter fileOverwriter = new PrintWriter(new FileWriter("Reservations.txt"));

                for (String line : linesToKeep) {
                    fileOverwriter.println(line);
                }
                fileOverwriter.close();

                // Send updated list back to client
                String serverOutput = u.getUserEvent().toString();
                reservationPW.println(serverOutput);
                reservationPW.flush(); // CRITICAL: ensures data is sent to client
                reservationPW.close();
                System.out.printf("Sent to client: \n%s\n", serverOutput);
            // --- END DELETE RESERVATION LOGIC (Ann) --- //
            */

            } // end while (running)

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
