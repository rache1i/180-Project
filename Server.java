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
            BufferedReader reservationsFileReader = new BufferedReader(new FileReader("Reservations.txt"));

            PrintWriter reservationPW = new PrintWriter(socket.getOutputStream(), true); // For reservation-related communication with the client

            // -- Load existing usernames and passwords into ArrayLists -- //
            ArrayList <String> usernames = new ArrayList<>();
            ArrayList <String> passwords = new ArrayList<>();
            ArrayList <String> reservations = new ArrayList<>();

            for (String u = usernameFileReader.readLine(); u != null; u = usernameFileReader.readLine()) {
                usernames.add(u);
            }
            for (String p = passwordFileReader.readLine(); p != null; p = passwordFileReader.readLine()) {
                passwords.add(p);
            }
            for (String r = reservationsFileReader.readLine(); r != null; r = reservationsFileReader.readLine()) {
                reservations.add(r);
            }

            // -- Variables -- //

            // Very Important
            // Index variable to keep track of the position of the username in the list, which will be used to check the corresponding password
            // Use variable index to match the username and password in to the same index in the ArrayLists
            int index = -1;

            String action = reader.readLine(); // Variable to hold the action sent by the client (0 for login, 1 for create account)
            String username = null; // Variable to hold the username sent by the client during login or account creation
            String password; // Variable to hold the password sent by the client during login or account creation
            User u = new User(); // Create a new User object to hold user-specific data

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
                    for (String user : usernames) {
                        if (user.equals(username)) {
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
                        index = usernames.size() - 1; // Update index to the new username's position
                        isUnique = true;
                    }
                }

                // Read the password sent by the client
                password = reader.readLine();
                passWriter.write(password);
                passWriter.println();

                // -- Start of Event Creation Logic (Rachel) -- //
                u.setUsername(username); // to reference username if needed?
                                            // this might be redundant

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
                    System.out.println("SERVER ERROR: IDK.");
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
            }
            // -- End of Login and Account Creation Logic -- //

            // --- MENU LOGIC (Hamza) --- //
            boolean running = true;
            while (running) {

                String choice = reader.readLine();
                if (choice == null) {
                    break; // client disconnected
                }

                if (choice.equals("1")) {
                    // View current reservation line for this user
                    File restFile = new File("Reservations.txt");
                    if (!restFile.exists()) {
                        clientWriter.println("No reservations found.");
                    } else {
                        try (BufferedReader r = new BufferedReader(new FileReader("Reservations.txt"))) {
                            String reservationData = reservations.get(index);
                            String[] rdp = reservationData.split(",");
                            clientWriter.println(
                                "Username: " + rdp[0] + 
                                " Event name: " + rdp[1] + 
                                " Day: " + rdp[2] + 
                                " Time: " + rdp[3] + 
                                " Party Size: " + rdp[4] + 
                                " Special event: " + rdp[5]);
                        } catch (IOException e) {
                            clientWriter.println("Error");
                        }
                    }

                } else if (choice.equals("2")) {
                    // Delete account & reservation line
                    userWriter.close();
                    passWriter.close();
                    usernameFileReader.close();
                    passwordFileReader.close();
                    reservationsFileReader.close();

                    deleteFromFile("Username.txt", index);
                    deleteFromFile("Password.txt", index);
                    deleteFromFile("Reservations.txt", index);

                    clientWriter.println("ACCOUNT_DELETED");
                    running = false; // done with this client

                } else if (choice.equals("3")) {
                    clientWriter.println("Goodbye");
                    running = false;

                } else if (choice.equals("4")) {
                    // --- START DELETE RESERVATION LOGIC (Ann) --- //  
                    reservationsFileReader.close();     
                    
                    String reservationData = reservations.get(index);
                    String[] rdp = reservationData.split(",");

                    File input = new File("Reservations.txt");
                    File temp = new File("temp.txt");
                    try (
                        BufferedReader reservationReader = new BufferedReader(new FileReader(input));
                        PrintWriter writer = new PrintWriter(new FileWriter(temp))
                    ) {
                        String line;
                        int currentIndex = 0;
                        
                        

                        while ((line = reservationReader.readLine()) != null) {
                            if (currentIndex != index) {
                                writer.println(line);
                            } else if (currentIndex == index) {
                                writer.println(rdp[0]);
                            }
                            currentIndex++;
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }

                    input.delete();
                    temp.renameTo(input);

                    clientWriter.println("RESERVATION_DELETED");
                    running = false; // done with this client
                    // --- END DELETE RESERVATION LOGIC (Ann) --- //

                } else {
                    clientWriter.println("Invalid");
                    // you *can* keep looping here if you want, but leaving as is is fine
                }
            }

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
    // --- HELPER METHOD --- //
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
