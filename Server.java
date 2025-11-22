import java.io.*;
import java.net.*;
import java.util.ArrayList;

public class Server {
    public static void main(String[] args) {
        try {
            ServerSocket serverSocket = new ServerSocket(4242);
            // Wait for a client to connect
            System.out.println("Waiting for the client to connect...");
            Socket socket = serverSocket.accept();
            System.out.println("Client connected!");

            // FIXME (Question?)
            // Why do you need a PrintWriter if you already have a FileWriter?
            BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            FileWriter unfw = new FileWriter("Username.txt", true);
            FileWriter pwfw = new FileWriter("Password.txt", true);
            PrintWriter userWriter = new PrintWriter(unfw, true);
            PrintWriter passWriter = new PrintWriter(pwfw, true);

            // Read the username sent by the client
            String username = reader.readLine();
            userWriter.write(username);
            userWriter.println();

            // Read the password sent by the client
            String password = reader.readLine();
            passWriter.write(password);
            passWriter.println();

            // --- START DELETE RESERVATION LOGIC (Ann) --- //
                PrintWriter reservationPW = new PrintWriter("Reservation.txt");
                User u = new User();
                Event e = new Event();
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
        } catch (IOException e) {
             System.err.println("Error in Server: " + e.getMessage());
             e.printStackTrace();
        } 
    }
}
