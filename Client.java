import java.util.*;
import java.io.*;
import java.net.*;

public class Client {
    public static void main(String[] args) {
        try {
            // -- Login and Account Creation (Vincent) -- //
            // -- Utility Variables -- //
            Scanner scan = new Scanner(System.in);
            Socket socket = new Socket("localhost", 4242);
            BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);

            // -- Account Creation Variables -- //
            String createUsername; // Variable to hold the username during account creation
            String createPassword; // Variable to hold the password during account creation
            String username; // Variable to hold the username during login
            String password; // Variable to hold the password during login
            String hasAccount;
            String userExist;
            String passExist;
            String uniqueUsername;
            String confirmPassword;

            // -- Account Creation/Login Logic -- //
            // Couldn't figure out how to loop account creation question.
            // problem may be from server and client arent synced correctly after the first loop
            System.out.println("Do you already have an account? (yes/no)");
            hasAccount = scan.nextLine().trim().toLowerCase();
            
            // -- Login Logic -- //
            if (hasAccount.equals("yes")) {
                writer.write("0"); // Send a signal to the server that we want to log in
                writer.println();

                while (true) {
                    System.out.println("Please enter your username:");
                    username = scan.nextLine();
                    writer.write(username);
                    writer.println();

                    // Its not reading the file right after the first fail test
                    userExist = reader.readLine(); // Read the response from the server regarding username existence
                    if (userExist.equals("Username Found")) {

                        // Password input
                        System.out.println("Username found.");
                        while (true) {
                            System.out.println("Please enter your password:");
                            password = scan.nextLine();
                            writer.write(password);
                            writer.println();
                            passExist = reader.readLine(); // Read the response from the server regarding password correctness
                            if (passExist.equals("Correct Password")) {
                                System.out.println("Login successful! Welcome, " + username + "!");
                                break;
                            } else {
                                System.out.println("Incorrect password. Please try again.");
                            }
                        }

                        break; // Exit the loop after successful login
                        

                    } else if (userExist.equals("Username Not Found")) {
                        System.out.println("Username not found. Please try again.");
                        System.out.println(userExist);
                    }
                }
                
            // -- Account Creation Logic -- //
            } else if (hasAccount.equals("no")) {
                // Creates Username with parameters and checks for uniqueness
                // Loop until a valid username is entered and accepted by the server
                // Current parameters: 3-15 characters, no spaces, only letters and numbers
                // no null or empty usernames allowed
                writer.write("1"); // Send a signal to the server that we want to create an account
                writer.println();
                do {
                    System.out.println("Create your Username:");
                    createUsername = scan.nextLine();


                    if (createUsername.isEmpty()) {
                        System.out.println("Username cannot be empty. Please try again.");
                    } else if (createUsername.length() < 3 || createUsername.length() > 15) {
                        System.out.println("Username must be between 3 and 15 characters long. Please try again.");
                    } else if (createUsername.contains(" ")) {
                        System.out.println("Username cannot contain spaces. Please try again.");
                    } else if (!createUsername.matches("[a-zA-Z0-9]+")) {
                        System.out.println("Username can only contain letters and numbers. Please try again.");
                    } else if (createUsername.equals(null)) {
                        System.out.println("Username cannot be empty. Please try again.");
                    } else { 
                        writer.write(createUsername);
                        writer.println();
                        uniqueUsername = reader.readLine(); // Read the response from the server regarding username uniqueness

                        if (uniqueUsername.equals("User Taken")) {
                            System.out.println("Username already exists. Please choose a different username.");
                        } else {
                            System.out.println(uniqueUsername); // This should print "Username Accepted"
                            createUsername = null; // Clear the username variable for security
                            break;
                        }
                    }
                } while (true);

                // Password creation with parameters and confirmation
                // Loop until a valid password is entered and confirmed
                // Current parameters: 6-15 characters, no spaces, only letters and numbers
                // no null or empty passwords allowed
                do {
                    System.out.println("Create your Password:");
                    createPassword = scan.nextLine();

                    if (createPassword.isEmpty()) {
                        System.out.println("Password cannot be empty. Please try again.");
                        continue;
                    } else if (createPassword.length() < 6 || createPassword.length() > 15) {
                        System.out.println("Password must be between 6 and 15 characters long. Please try again.");
                        continue;
                    } else if (createPassword.contains(" ")) {
                        System.out.println("Password cannot contain spaces. Please try again.");
                        continue;
                    }else if (!createPassword.matches("[a-zA-Z0-9]+")) {
                        System.out.println("Password can only contain letters and numbers. Please try again.");
                        continue;
                    }

                    System.out.println("Confirm your password:"); // Ask the user to confirm their password
                    confirmPassword = scan.nextLine();

                    // Check if the password and confirmation match
                    if (!createPassword.equals(confirmPassword)) {
                        System.out.println("Passwords do not match. Please try again.");
                    } else {
                        writer.write(createPassword);
                        writer.println();
                        createPassword = null;
                        confirmPassword = null;
                        break; // Exit the loop after successful password creation
                    }
                } while (true);
                
                // After successful account creation, print a welcome message
                System.out.println("Account created successfully! Welcome.");
            } else {
                System.out.println("Invalid input. Please enter 'yes' or 'no'.");
            }
            
        // -- End of Login and Account Creation Logic -- //

        // -- Start of Event Creation Logic (Rachel) -- // 
            // prompt user for party size, day, time, and event name. Send each of those to server
            // fixByAnn(Event Creation Logic): Split into two requests: 1. Check Availability, 2. Send Name.
            try {
                // must vars declare outside loop first
                int partySize;
                do {
                    System.out.println("What is your party size?");
                    try {
                        partySize = Integer.parseInt(scan.nextLine());/*scan.nextInt();*/
                    } catch (NumberFormatException e) {
                        partySize = -1; // invalid, force loop to repeat
                    }
                } while (partySize <= 0 || partySize > 40);
                //writer.println(partySize);
    

                int day;
                do {
                    System.out.println("What day is your event on? (0 is today, 7 is a week from today)");
                    day = scan.nextInt();
                } while (day < 0 || day > 7);
                //writer.println(day);

                int time;
                do {
                    System.out.println("What hour is your event? " +
                                       "(24-hour format, accepts integers 9-17 )");
                    time = scan.nextInt();
                        // OPEN                  // CLOSE 
                } while (time < 9 /*0*/ || time > 17 /*23*/);
                //writer.println(time);

                // STEP 1: Send data to check availability
                writer.println(partySize);
                writer.println(day);
                writer.println(time);

                // STEP 2: Read immediate response from server
                String serverStep1Response = reader.readLine();
                
                // STEP 3. ONLY ask for name if server send success path 3a
                if (serverStep1Response.equals("AVAILABLE")) {
                    System.out.println("What is the name of your event?");
                    // Consume leftover newline from nextInt
                    scan.nextLine();
                    String eventName = scan.nextLine();
                    writer.println(eventName);

                    //read response from server and print it out
                    String bookingResult = reader.readLine();
                    System.out.println(bookingResult);
                } else {
                    // Not available
                    System.out.println(serverStep1Response);
                }
            } catch (InputMismatchException ime) {
                System.out.println("Invalid input. Please enter in numeric values for party size, day, and time.");
            } catch (Exception e) {
                System.out.println("Unknown exception");
                e.printStackTrace();
            }

        // -- End of Event Creation Logic (Rachel) -- //
            
        // -- Start of View Account or Delete User Logic (Hamza) -- // 
            //prompt user to check current reservations and delete account 

            while (true) {
                System.out.println("Current reservations (1)");
                System.out.println("Delete account (2)");
                System.out.println("Exit (3)");
                System.out.println("Delete reservation (4)");

                int choice = scan.nextInt();
                scan.nextLine();

                writer.println(choice); 

                if (choice == 4) {
                    System.out.println("Enter the name of the event you want to delete:");
                    String eventNameToDelete = scan.nextLine();
                    writer.println(eventNameToDelete);
                }
            
                String serverResponse = reader.readLine();
                System.out.println("Server: " + serverResponse);

                if (serverResponse == null) {
                    break;
                }

                if (serverResponse.equals("ACCOUNT_DELETED")) {
                    System.out.println("Your account has been deleted. Goodbye!");
                    socket.close();
                    return;    
                }
                if (serverResponse.equals("Goodbye")) {
                    break;
                }
                
            }
            // -- End of View Account or Delete User Logic (Hamza) -- // 

            // --- START DELETE EVENT RESERVATION LOGIC (Ann) ---
            // (Handled via option 4 above)
            // --- END DELETE RESERVATION LOGIC (Ann) --- //

            /* 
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
            */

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
